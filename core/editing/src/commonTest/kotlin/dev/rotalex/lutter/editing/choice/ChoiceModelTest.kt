package dev.rotalex.lutter.editing.choice

import dev.rotalex.lutter.editing.command.Command
import dev.rotalex.lutter.editing.command.CommandPlanner
import dev.rotalex.lutter.editing.command.CommandResult
import dev.rotalex.lutter.editing.patch.PatchApplier
import dev.rotalex.lutter.model.action.ActionSequence
import dev.rotalex.lutter.model.action.ActionStep
import dev.rotalex.lutter.model.doc.AppSpec
import dev.rotalex.lutter.model.doc.DocumentMeta
import dev.rotalex.lutter.model.doc.HostFunctionDecl
import dev.rotalex.lutter.model.doc.ModifierEntry
import dev.rotalex.lutter.model.doc.Node
import dev.rotalex.lutter.model.doc.NodeTable
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.ParamDecl
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.expr.RefTarget
import dev.rotalex.lutter.model.ids.ActionId
import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.IdGenerator
import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PageId
import dev.rotalex.lutter.model.ids.ParamName
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.ids.TypeId
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.Schema
import dev.rotalex.lutter.schema.action.ActionEmit
import dev.rotalex.lutter.schema.action.ActionMetadata
import dev.rotalex.lutter.schema.action.ActionSpec
import dev.rotalex.lutter.schema.action.ArgRule
import dev.rotalex.lutter.schema.action.ArgShape
import dev.rotalex.lutter.schema.action.action
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.component
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop
import dev.rotalex.lutter.schema.modifier.ModifierEmit
import dev.rotalex.lutter.schema.modifier.ModifierMetadata
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.modifier.modifier
import dev.rotalex.lutter.schema.types.EnumEntrySpec
import dev.rotalex.lutter.schema.types.EnumTypeSpec
import dev.rotalex.lutter.schema.types.IconSet
import dev.rotalex.lutter.schema.types.TypeSpec
import dev.rotalex.lutter.schema.types.type
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The friendly choice model, proven against a schema and document built here: labels and
 * options derive from the specs, a dialog node links to a button through ordinary state
 * writes, and every document the model produces round-trips through JSON unchanged —
 * the document, not the choice, is the source of truth.
 */
class ChoiceModelTest {
    private val home: PageId = PageId("p_home")
    private val root: NodeId = NodeId("n_root")
    private val button: NodeId = NodeId("n_button")
    private val dialog: NodeId = NodeId("n_dialog")
    private val shown: StateId = StateId("s_dialogShown")

    private fun schema(): Schema<ComponentSpec, ModifierSpec, ActionSpec, String, TypeSpec> =
        Schema.build {
            component(
                componentSpec(ComponentType("core.Column"), 1) {
                    metadata("Column", Category.Layout)
                    slot(SlotSpec(SlotName("children"), Cardinality.Many))
                    intrinsic()
                },
            )
            component(
                componentSpec(ComponentType("m3.Button"), 1) {
                    metadata("Button", Category.Basic)
                    property(prop<String>("text", TypeRef.Str, required = true))
                    property(
                        prop<String>(
                            "contentScale",
                            TypeRef.Enum(TypeId("ContentScale")),
                            default = Value.Enum("Crop"),
                            editor = EditorHints.Choice(),
                        ),
                    )
                    property(
                        prop<Float>(
                            "alpha",
                            TypeRef.Float32,
                            default = Value.Float32(1f),
                            editor =
                                EditorHints.Numeric(
                                    min = 0.0,
                                    max = 1.0,
                                    step = 0.01,
                                    slider = true,
                                    unit = EditorHints.Numeric.Unit.Percent,
                                    hardRange = true,
                                ),
                        ),
                    )
                    property(
                        prop<Int>(
                            "containerColor",
                            TypeRef.Color,
                            editor = EditorHints.Toggle,
                        ),
                    )
                    event("onClick")
                    intrinsic()
                },
            )
            component(
                componentSpec(ComponentType("m3.Dialog"), 1) {
                    metadata("Dialog", Category.Layout)
                    property(
                        prop<Boolean>(
                            "visible",
                            TypeRef.Bool,
                            required = true,
                            editor = EditorHints.Toggle,
                        ),
                    )
                    event("onDismiss")
                    slot(SlotSpec(SlotName("content"), Cardinality.Many))
                    composeCall(
                        KotlinSymbol("androidx.compose.ui.window", "Dialog"),
                        modifierParam = null,
                    ) {
                        event(EventKey("onDismiss"), param = "onDismissRequest")
                        slot("content", LambdaTarget.Trailing)
                        guard(PropertyKey("visible"))
                    }
                },
            )
            modifier(
                ModifierSpec(
                    type = ModifierType("layout.padding"),
                    metadata = ModifierMetadata("Padding", "Inner spacing"),
                    params =
                        listOf(
                            prop<Float>(
                                "all",
                                TypeRef.Dp,
                                default = Value.Dp(0f),
                                editor =
                                    EditorHints.Numeric(
                                        min = 0.0,
                                        max = 128.0,
                                        unit = EditorHints.Numeric.Unit.Dp,
                                        hardRange = true,
                                    ),
                            ),
                        ),
                    emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "padding")),
                ),
            )
            action(stateWrite())
            action(
                ActionSpec(
                    id = ActionId("state.toggle"),
                    metadata = ActionMetadata("Toggle state"),
                    params = emptyList(),
                    argRules =
                        listOf(
                            ArgRule(PropertyKey("target"), ArgShape.StateRef, required = true),
                        ),
                    emit = ActionEmit.Intrinsic,
                ),
            )
            action(
                ActionSpec(
                    id = ActionId("nav.navigate"),
                    metadata = ActionMetadata("Navigate"),
                    params =
                        listOf(
                            prop<Nothing>("page", TypeRef.Ref(RefKind.Page), required = true),
                        ),
                    emit = ActionEmit.Intrinsic,
                ),
            )
            type(
                EnumTypeSpec(
                    TypeId("ContentScale"),
                    listOf("Crop", "Fit", "FillBounds").map { name: String ->
                        EnumEntrySpec(
                            name,
                            KotlinSymbol("androidx.compose.ui.layout", "ContentScale.$name"),
                        )
                    },
                ),
            )
            iconSet(
                IconSet(
                    "filled",
                    mapOf("Home" to KotlinSymbol("androidx.compose.material.icons.filled", "Home")),
                ),
            )
        }

    private fun stateWrite(): ActionSpec =
        ActionSpec(
            id = ActionId("state.set"),
            metadata = ActionMetadata("Set state"),
            params = emptyList(),
            argRules =
                listOf(
                    ArgRule(PropertyKey("target"), ArgShape.StateRef, required = true),
                    ArgRule(PropertyKey("value"), ArgShape.TargetValue, required = true),
                ),
            emit = ActionEmit.Intrinsic,
        )

    private fun document(bound: Boolean): UiDocument {
        var table: NodeTable = NodeTable.EMPTY
        table =
            table.with(
                Node(
                    id = root,
                    type = ComponentType("core.Column"),
                    slots = mapOf(SlotName("children") to listOf(button, dialog)),
                ),
            )
        table =
            table.with(
                Node(
                    id = button,
                    type = ComponentType("m3.Button"),
                    props = mapOf(PropertyKey("text") to PropertyValue.Const(Value.Str("Delete"))),
                    modifiers =
                        listOf(
                            ModifierEntry(
                                ModifierType("layout.padding"),
                                mapOf(PropertyKey("all") to PropertyValue.Const(Value.Dp(16f))),
                            ),
                        ),
                ),
            )
        table =
            table.with(
                Node(
                    id = dialog,
                    type = ComponentType("m3.Dialog"),
                    name = "Delete account",
                    props =
                        mapOf(
                            PropertyKey("visible") to
                                if (bound) {
                                    PropertyValue.Computed(Expr.Ref(RefTarget.State(shown)))
                                } else {
                                    PropertyValue.Const(Value.Bool(false))
                                },
                        ),
                ),
            )
        return UiDocument(
            meta = DocumentMeta("Demo"),
            app = AppSpec("com.example.demo", home),
            pages =
                mapOf(
                    home to
                        Page(
                            id = home,
                            name = "Home",
                            route = "/home",
                            params = listOf(ParamDecl(ParamName("userName"), TypeRef.Str)),
                            state =
                                if (bound) {
                                    listOf(
                                        StateDecl(shown, "dialogShown", TypeRef.Bool, Value.Bool(false)),
                                        StateDecl(
                                            StateId("s_count"),
                                            "count",
                                            TypeRef.Int32,
                                            Value.Int32(0),
                                        ),
                                        StateDecl(
                                            StateId("s_label"),
                                            "label",
                                            TypeRef.Str,
                                            derived = Expr.Const(Value.Str("Hi")),
                                        ),
                                    )
                                } else {
                                    emptyList()
                                },
                            root = root,
                        ),
                ),
            components = emptyMap(),
            nodes = table,
            hostFunctions =
                listOf(
                    HostFunctionDecl("app.currentUserName", emptyList(), TypeRef.Str),
                    HostFunctionDecl(
                        "app.save",
                        listOf(ParamDecl(ParamName("id"), TypeRef.Str)),
                        null,
                    ),
                ),
        )
    }

    @Test
    fun `property choices derive labels controls options and states from the schema`() {
        val choices: List<PropertyChoice> =
            assertNotNull(propertyChoices(document(bound = true), schema(), button))
        val byKey: Map<String, PropertyChoice> = choices.associateBy { it.spec.key.value }

        val text: PropertyChoice = byKey.getValue("text")
        assertEquals("Text", text.label)
        assertIs<PropertyControl.Text>(text.control)
        assertEquals(ChoiceValueState.Literal(Value.Str("Delete")), text.state)
        assertFalse(text.canClear, "a required property cannot be cleared")

        val scale: PropertyChoice = byKey.getValue("contentScale")
        assertEquals("Content scale", scale.label)
        val choice: PropertyControl.Choice = assertIs(scale.control)
        assertEquals(listOf("Crop", "Fit", "Fill bounds"), choice.options.map { it.label })
        assertEquals(
            listOf(Value.Enum("Crop"), Value.Enum("Fit"), Value.Enum("FillBounds")),
            choice.options.map { it.value },
            "a choice writes the enum variant, never a string",
        )
        assertEquals(ChoiceValueState.AbsentDefault(Value.Enum("Crop")), scale.state)
        assertEquals(
            PropertyValue.Const(Value.Enum("Crop")),
            scale.commitValue(Value.Enum("Crop")),
            "committing the default still writes the explicit literal",
        )
        assertNull(scale.commitValue(Value.Str("Crop")), "the wrong variant is refused")

        val alpha: PropertyChoice = byKey.getValue("alpha")
        assertIs<PropertyControl.Numeric>(alpha.control)
        assertNull(
            alpha.commitValue(Value.Float32(1.5f)),
            "a hard editor range refuses the commit and writes nothing",
        )
        assertEquals(
            PropertyValue.Const(Value.Float32(0.5f)),
            alpha.commitValue(Value.Float32(0.5f)),
        )

        val colour: PropertyChoice = byKey.getValue("containerColor")
        assertEquals("Container color", colour.label)
        val expression: PropertyControl.Expression = assertIs(colour.control)
        assertTrue(
            expression.note.contains("on/off switch"),
            "a hint that cannot edit its type degrades with a note, got: ${expression.note}",
        )
        assertEquals(
            PropertyValue.Const(Value.Color(ColorArgb(0xFF112233.toInt()))),
            colour.commitValue(Value.Color(ColorArgb(0xFF112233.toInt()))),
        )
    }

    @Test
    fun `modifier choices and offers speak plain words`() {
        val document: UiDocument = document(bound = true)
        val chain: List<ModifierChoice> = modifierChoices(document, schema(), button)
        assertEquals(1, chain.size)
        assertEquals("Padding", chain.single().label)
        assertEquals(
            "All",
            chain
                .single()
                .args
                .single()
                .label,
        )
        assertEquals(
            ChoiceValueState.Literal(Value.Dp(16f)),
            chain
                .single()
                .args
                .single()
                .state,
        )

        val offer: ModifierOffer = modifierOffers(document, schema()).single()
        assertEquals("Padding", offer.label)
        assertEquals("Layout", offer.group)
        assertEquals("All: Size", offer.summary)
    }

    @Test
    fun `binding choices offer only fitting values and mark writability`() {
        val document: UiDocument = document(bound = true)
        val textBindings: List<BindingChoice> =
            bindingChoices(document, button, TypeRef.Str)
        assertEquals(
            listOf("Label", "User name", "Current user name"),
            textBindings.map { it.label },
        )
        assertTrue(textBindings.none { it.writable }, "derived, input and host values are read-only")
        assertEquals(
            listOf(BindingSource.State, BindingSource.Input, BindingSource.FromApp),
            textBindings.map { it.source },
        )

        val boolBindings: List<BindingChoice> =
            bindingChoices(document, button, TypeRef.Nullable(TypeRef.Bool))
        assertEquals(listOf("Dialog shown"), boolBindings.map { it.label })
        assertTrue(boolBindings.single().writable)
        assertEquals(StateScope.Page, boolBindings.single().scope)

        val states: List<StateChoice> = stateChoices(document, button)
        assertEquals(
            listOf(StateSource.Held, StateSource.Held, StateSource.Derived),
            states.map { it.source },
        )
    }

    @Test
    fun `a bound dialog yields show dismiss and toggle steps`() {
        val document: UiDocument = document(bound = true)
        val windows: List<WindowChoice> = windowChoices(document, schema())
        assertEquals(1, windows.size)
        val window: WindowChoice = windows.single()
        assertEquals("Delete account", window.label)
        assertEquals(shown, window.boundState)
        assertEquals(EventKey("onDismiss"), window.dismissEvent)
        assertFalse(window.dismissWired)

        val actions: List<WindowActionChoice> = windowActionChoices(document, schema())
        assertEquals(
            listOf("Show delete account", "Dismiss delete account", "Show or dismiss delete account"),
            actions.map { it.label },
        )
        val reference: PropertyValue =
            PropertyValue.Computed(Expr.Ref(RefTarget.State(shown)))
        assertEquals(
            ActionStep(
                ActionId("state.set"),
                mapOf(
                    PropertyKey("target") to reference,
                    PropertyKey("value") to PropertyValue.Const(Value.Bool(true)),
                ),
            ),
            actions.first { it.action == WindowAction.Show }.step,
        )
        assertEquals(
            ActionStep(
                ActionId("state.toggle"),
                mapOf(PropertyKey("target") to reference),
            ),
            actions.first { it.action == WindowAction.Toggle }.step,
        )
    }

    @Test
    fun `binding an unbound dialog plans state guard and dismissal in one link`() {
        val document: UiDocument = document(bound = false)
        val window: WindowChoice = windowChoices(document, schema()).single()
        assertFalse(window.linked)
        assertEquals(false, window.literalShown)

        val commands: List<Command> = bindWindowCommands(document, schema(), window)
        assertEquals(3, commands.size)
        val put: Command.PutState = assertIs(commands[0])
        assertEquals("deleteAccountShown", put.state.name)
        assertEquals(TypeRef.Bool, put.state.type)
        assertEquals(Value.Bool(false), put.state.initial)
        val set: Command.SetProperty = assertIs(commands[1])
        assertEquals(PropertyKey("visible"), set.key)
        val handler: Command.SetEventHandler = assertIs(commands[2])
        assertEquals(EventKey("onDismiss"), handler.event)

        var linked: UiDocument = document
        for (command: Command in commands) {
            val result: CommandResult =
                CommandPlanner.plan(command, linked, schema(), IdGenerator { NodeId("n_minted") })
            val ok: CommandResult.Ok = assertIs(result, "planning $command refused: $result")
            linked = PatchApplier.apply(ok.patch, linked)
        }
        val after: WindowChoice = windowChoices(linked, schema()).single()
        assertTrue(after.linked)
        assertTrue(after.dismissWired)
        assertEquals(put.state.id, after.boundState)

        val json: String = Json.encodeToString(UiDocument.serializer(), linked)
        assertEquals(
            linked,
            Json.decodeFromString(UiDocument.serializer(), json),
            "the linked document round-trips through JSON unchanged",
        )
        assertTrue(json.contains("\"state.set\""), "dismissal is an ordinary state write: $json")
    }

    @Test
    fun `action choices resolve fields and seed steps from the schema`() {
        val document: UiDocument = document(bound = true)
        val choices: List<ActionChoice> = actionChoices(document, schema(), button)
        val byId: Map<String, ActionChoice> = choices.associateBy { it.id.value }

        val navigate: ActionChoice = byId.getValue("nav.navigate")
        val pageField: ActionFieldChoice = navigate.fields.single()
        assertEquals(ActionFieldKind.Page, pageField.kind)
        assertEquals(listOf("Home (needs extra info)"), pageField.options.map { it.label })
        assertEquals(
            mapOf(
                PropertyKey("page") to
                    PropertyValue.Const(Value.Ref(RefKind.Page, home.value)),
            ),
            navigate.seedStep.args,
        )

        val set: ActionChoice = byId.getValue("state.set")
        assertEquals(
            listOf(ActionFieldKind.RememberedValue, ActionFieldKind.NewValue),
            set.fields.map { it.kind },
        )
        assertEquals(
            listOf("Dialog shown (On / off)", "Count (Whole number)"),
            set.fields
                .first()
                .options
                .map { it.label },
            "only writable remembered values are offered",
        )
        assertEquals(
            PropertyValue.Computed(Expr.Ref(RefTarget.State(shown))),
            rememberedValueArg(
                set.fields.first(),
                set.fields
                    .first()
                    .options
                    .first(),
            ),
        )
    }

    @Test
    fun `the bound document round-trips through JSON unchanged`() {
        val document: UiDocument = document(bound = true)
        val json: String = Json.encodeToString(UiDocument.serializer(), document)
        assertEquals(document, Json.decodeFromString(UiDocument.serializer(), json))
        val withHandler: UiDocument =
            document.copy(
                nodes =
                    document.nodes.with(
                        document.nodes.require(button).copy(
                            events =
                                mapOf(
                                    EventKey("onClick") to
                                        ActionSequence(
                                            listOf(
                                                assertNotNull(
                                                    windowStep(
                                                        schema(),
                                                        windowChoices(document, schema()).single(),
                                                        WindowAction.Show,
                                                    ),
                                                ),
                                            ),
                                        ),
                                ),
                        ),
                    ),
            )
        val handlerJson: String = Json.encodeToString(UiDocument.serializer(), withHandler)
        assertEquals(withHandler, Json.decodeFromString(UiDocument.serializer(), handlerJson))
    }
}
