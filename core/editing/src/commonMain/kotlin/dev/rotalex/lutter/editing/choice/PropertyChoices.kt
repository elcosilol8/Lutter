package dev.rotalex.lutter.editing.choice

import dev.rotalex.lutter.model.doc.Node
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.ResourceId
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TokenKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.SchemaView
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.PropertyRule
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.kind.ValueKinds
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.presentation.friendlyLabel
import dev.rotalex.lutter.schema.presentation.friendlyName
import dev.rotalex.lutter.schema.presentation.label
import dev.rotalex.lutter.schema.types.EnumTypeSpec
import dev.rotalex.lutter.schema.types.TypeSpec

/**
 * The friendly property-editing model, derived from the schema in the core.
 *
 * A surface that edits a property needs the same answers everywhere: what the property is
 * called in plain words, which control edits it, which options that control offers, what
 * state the document currently holds for it, what a fresh edit seeds from, and whether
 * clearing is allowed. Those answers are facts about the [PropertySpec], the schema
 * registries and the document — not about any one pane — so they are resolved here, once,
 * and a composable only draws the result. Nothing here is a catalog of known component or
 * property names: labels derive from spellings, options derive from the type registry, the
 * document's own declarations and the installed icon sets, and the control derives from the
 * declared hint checked against the declared type.
 *
 * The JSON document stays the source of truth. A choice writes nothing; [PropertyChoice]
 * carries the exact [PropertyValue] a commit would write, and the caller dispatches it
 * through the ordinary commands (`SetProperty`, whole-chain `SetModifiers`), so the typed
 * path and the text path produce the same document and the same generated code.

 *
 One option a choice control offers: the value a commit writes, and the words it shows. */
public class ValueOption(
    /** The exact literal selecting this option writes; its variant matches the declared type. */
    public val value: Value,
    /** The plain-words label the control shows. */
    public val label: String,
    /** Where the option came from, when that matters (`Theme`, an icon set name); else empty. */
    public val source: String = "",
)

/**
 * Which control edits one property, resolved from its hint and type.
 *
 * A hint refines presentation only. When the declared hint cannot edit the declared type,
 * the answer is [Expression] with a note naming the mismatch — never a throw and never a
 * silently dropped property, because the document still holds a value somebody wrote.
 */
public sealed interface PropertyControl {
    /** An on/off switch over a `Bool`. */
    public data object Toggle : PropertyControl

    /** A one-of picker; [options] are derived from the schema or the document, never listed here. */
    public data class Choice(
        /** Every option the picker offers, in declaration order. */
        public val options: List<ValueOption>,
        /** How the picker presents them, from the declared hint. */
        public val presentation: EditorHints.Choice.Presentation =
            EditorHints.Choice.Presentation.Dropdown,
    ) : PropertyControl

    /** A numeric field, with the declared hint's range, step and unit. */
    public data class Numeric(
        /** The declared numeric presentation, ranges included. */
        public val hint: EditorHints.Numeric,
    ) : PropertyControl

    /** A colour picker. */
    public data class Colour(
        /** Whether the picker offers an alpha channel. */
        public val allowAlpha: Boolean = true,
    ) : PropertyControl

    /** A text field. */
    public data class Text(
        /** Whether the field takes more than one line. */
        public val multiline: Boolean = false,
        /** The declared length limit, or null for none. */
        public val maxLength: Int? = null,
    ) : PropertyControl

    /** A picker over the document's declared resources of one kind. */
    public data class Resource(
        /** Every resource the picker offers, in declaration order. */
        public val options: List<ValueOption>,
    ) : PropertyControl

    /** A searchable picker over the registered icon sets. */
    public data class Icon(
        /** Every icon the picker offers, grouped by set in registry order. */
        public val options: List<ValueOption>,
    ) : PropertyControl

    /** A picker over the theme values the document declares for one token kind. */
    public data class ThemeValue(
        /** The token kind the options belong to, from the declared type. */
        public val kind: TokenKind,
        /** Every theme value the picker offers, in declaration order. */
        public val options: List<ValueOption>,
    ) : PropertyControl

    /** A row editor for a list of text. */
    public data object TextList : PropertyControl

    /**
     * The labelled expression editor: the honest fallback for a type with no typed control,
     * a hint that cannot edit its type, or a spec that asks for expressions outright.
     */
    public data class Expression(
        /** Why this property edits as an expression, in plain words; empty when it is by design. */
        public val note: String = "",
    ) : PropertyControl
}

/**
 * What the document currently holds for one property key.
 *
 * The states stay distinct because collapsing any two is how defaults get written by
 * display and expressions get eaten: absent-with-default is shown ghosted and writes
 * nothing, explicit null is a value somebody chose, and a computed expression converts to a
 * literal only on an explicit commit.
 */
public sealed interface ChoiceValueState {
    /** Absent, but the spec carries a default the control shows ghosted. */
    public data class AbsentDefault(
        /** The spec default, shown but not written. */
        public val value: Value,
    ) : ChoiceValueState

    /** Absent and defaultless. A nullable type adds a Set affordance; a required one is an error. */
    public data object Absent : ChoiceValueState

    /** Present and null; distinct from absent in model and in words. */
    public data object ExplicitNull : ChoiceValueState

    /** A literal value is written. */
    public data class Literal(
        /** The written literal. */
        public val value: Value,
    ) : ChoiceValueState

    /** A computed expression is written; the typed control stays disabled until replaced. */
    public data class Computed(
        /** The written expression. */
        public val expr: Expr,
    ) : ChoiceValueState

    /** A resource reference is written. */
    public data class ResourceRef(
        /** The declaration the reference names. */
        public val id: ResourceId,
    ) : ChoiceValueState
}

/**
 * One editable property as a surface draws it: the spec's facts, the resolved control and
 * the document's current state, with the commit rules already decided.
 */
public class PropertyChoice(
    /** The declared property this choice edits. */
    public val spec: PropertySpec<*>,
    /** The plain-words label, derived from the key. */
    public val label: String,
    /** What the declared type is called in plain words. */
    public val typeLabel: String,
    /** The control that edits it, resolved from hint and type. */
    public val control: PropertyControl,
    /** What the document currently holds for this key. */
    public val state: ChoiceValueState,
    /** Mutually exclusive siblings currently present beside this property, by key. */
    public val presentConflicts: List<PropertyKey> = emptyList(),
) {
    /** Whether the document must carry this property; a required choice cannot be cleared. */
    public val required: Boolean get() = spec.required

    /** Whether a computed expression may bind here; false removes the expression actions. */
    public val bindable: Boolean get() = spec.bindable

    /** The spec's help text, empty when it says nothing. */
    public val doc: String get() = spec.doc

    /** Whether clearing back to absent is allowed: never for a required property. */
    public val canClear: Boolean get() = !spec.required && state !is ChoiceValueState.Absent

    /** Whether resetting to the spec default is allowed, under the same required rule. */
    public val canResetToDefault: Boolean
        get() =
            spec.default != null && state !is ChoiceValueState.AbsentDefault &&
                !(spec.required && state is ChoiceValueState.Absent)

    /**
     * The value a fresh edit seeds from, shown in the control and written only on commit:
     * the current literal when there is one, else the spec default, else the type's plain
     * starting value. Null when no honest seed exists (a token, icon or resource nobody
     * picked yet), which is the control's cue to keep Apply disabled.
     */
    public val seed: Value?
        get() {
            val current = state
            return when (current) {
                is ChoiceValueState.Literal -> current.value
                is ChoiceValueState.AbsentDefault -> current.value
                else -> spec.default ?: seedFor(spec.type, control)
            }
        }

    /**
     * The exact value committing [value] writes, or null when the commit is refused: a
     * literal whose variant does not match the declared type, or a number outside a hard
     * editor range. A refusal writes nothing and the caller keeps the draft beside the
     * control. Committing the same value as the default still writes the explicit literal;
     * the no-op question is the caller's, against the existing literal only.
     */
    public fun commitValue(value: Value): PropertyValue? {
        if (!acceptsLiteral(spec.type, value)) return null
        val numeric: EditorHints.Numeric? = (control as? PropertyControl.Numeric)?.hint
        if (numeric != null && numeric.hardRange) {
            val amount: Double = numericAmount(value) ?: return null
            val min: Double? = numeric.min
            val max: Double? = numeric.max
            if (min != null && amount < min) return null
            if (max != null && amount > max) return null
        }
        return PropertyValue.Const(value)
    }
}

/** One modifier on a node, as friendly choices: its label, description and argument choices. */
public class ModifierChoice(
    /** The modifier type, as the node's chain names it. */
    public val type: ModifierType,
    /** The plain-words label: the declared display name, or one derived from the type. */
    public val label: String,
    /** The spec's description, empty when it says nothing or the type is unknown. */
    public val description: String,
    /** Position in the node's chain; reorder and duplicate are index-addressed edits. */
    public val index: Int,
    /** The argument choices, in the spec's declaration order; empty when no spec describes it. */
    public val args: List<PropertyChoice>,
    /** Whether the installed schema describes this type; an unknown entry stays visible. */
    public val known: Boolean,
)

/**
 * Every modifier the schema offers, as a friendly choice a catalog can list: label and
 * description from the spec, argument choices seeded from their defaults, and the group
 * derived from the type's namespace. Legality for one node — policy, scopes — stays the
 * caller's question; this answers what each modifier is called and what it asks for.
 */
public class ModifierOffer(
    /** The modifier type a commit would write. */
    public val type: ModifierType,
    /** The plain-words label. */
    public val label: String,
    /** The spec's description, in plain words. */
    public val description: String,
    /** The group heading, derived from the type's namespace. */
    public val group: String,
    /** The argument choices the add form edits before anything is written. */
    public val args: List<PropertyChoice>,
    /** One scannable line naming the arguments in plain words, or `No settings`. */
    public val summary: String,
)

/**
 * The property choices for [node], in the component spec's declaration order, or null when
 * the document or the schema cannot describe the node. Null says "nothing to edit here";
 * analysis is where the unknown component is reported.
 */
public fun <A : Any, F : Any> propertyChoices(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    node: NodeId,
): List<PropertyChoice>? {
    val row: Node = document.nodes[node] ?: return null
    val spec: ComponentSpec = schema.components[row.type] ?: return null
    return spec.properties.map { property: PropertySpec<*> ->
        val conflicts: List<PropertyKey> =
            spec.rules
                .filterIsInstance<PropertyRule.MutuallyExclusive>()
                .filter { property.key in it.keys }
                .flatMap { it.keys - property.key }
                .filter { it in row.props }
        propertyChoice(document, schema, property, row.props[property.key], conflicts)
    }
}

/** The modifier choices for [node]'s chain, in chain order; empty for an unknown node. */
public fun <A : Any, F : Any> modifierChoices(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    node: NodeId,
): List<ModifierChoice> {
    val row: Node = document.nodes[node] ?: return emptyList()
    return row.modifiers.mapIndexed { index: Int, entry ->
        val spec: ModifierSpec? = schema.modifiers[entry.type]
        ModifierChoice(
            type = entry.type,
            label = spec?.label ?: friendlyLabel(entry.type.value.substringAfterLast('.')),
            description = spec?.metadata?.description ?: "",
            index = index,
            args =
                spec?.params?.map { param: PropertySpec<*> ->
                    propertyChoice(document, schema, param, entry.args[param.key])
                } ?: emptyList(),
            known = spec != null,
        )
    }
}

/** Every modifier the schema declares, as friendly offers in registry order. */
public fun <A : Any, F : Any> modifierOffers(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
): List<ModifierOffer> =
    schema.modifiers.all().map { spec: ModifierSpec ->
        val args: List<PropertyChoice> =
            spec.params.map { param: PropertySpec<*> ->
                propertyChoice(document, schema, param, null)
            }
        ModifierOffer(
            type = spec.type,
            label = spec.label,
            description = spec.metadata.description,
            group =
                friendlyLabel(
                    spec.type.value.substringBefore('.', "general"),
                ),
            args = args,
            summary =
                if (args.isEmpty()) {
                    "No settings"
                } else {
                    args.joinToString(", ") { it.label + ": " + it.typeLabel }
                },
        )
    }

/**
 * One property choice from its spec and the value currently written for it, or null when
 * absent. This is the single derivation property rows, modifier arguments and action
 * arguments all share, so the three can never disagree about a control or a variant.
 */
public fun <A : Any, F : Any> propertyChoice(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    spec: PropertySpec<*>,
    current: PropertyValue?,
    presentConflicts: List<PropertyKey> = emptyList(),
): PropertyChoice =
    PropertyChoice(
        spec = spec,
        label = spec.label,
        typeLabel = spec.type.friendlyName,
        control = controlFor(document, schema, spec),
        state = stateFor(spec, current),
        presentConflicts = presentConflicts,
    )

private fun stateFor(
    spec: PropertySpec<*>,
    current: PropertyValue?,
): ChoiceValueState =
    when (current) {
        null -> {
            spec.default?.let { ChoiceValueState.AbsentDefault(it) }
                ?: ChoiceValueState.Absent
        }

        is PropertyValue.Computed -> {
            ChoiceValueState.Computed(current.expr)
        }

        is PropertyValue.Const -> {
            val value = current.value
            when (value) {
                Value.Null -> {
                    ChoiceValueState.ExplicitNull
                }

                is Value.Ref -> {
                    if (value.kind == RefKind.Resource) {
                        ChoiceValueState.ResourceRef(ResourceId(value.id))
                    } else {
                        ChoiceValueState.Literal(value)
                    }
                }

                else -> {
                    ChoiceValueState.Literal(value)
                }
            }
        }
    }

private fun <A : Any, F : Any> controlFor(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    spec: PropertySpec<*>,
): PropertyControl {
    val type: TypeRef = unwrapNullable(spec.type)
    val hint = spec.editor
    return when (hint) {
        EditorHints.None -> {
            derivedControl(document, schema, spec, type)
        }

        EditorHints.Toggle -> {
            if (type == TypeRef.Bool) PropertyControl.Toggle else mismatch(spec, "an on/off switch")
        }

        is EditorHints.Choice -> {
            if (type is TypeRef.Enum) {
                PropertyControl.Choice(enumOptions(document, schema, type), hint.presentation)
            } else {
                mismatch(spec, "a one-of picker")
            }
        }

        is EditorHints.Numeric -> {
            if (isNumeric(declared)) PropertyControl.Numeric(hint) else mismatch(spec, "a number field")
        }

        is EditorHints.Color -> {
            if (type == TypeRef.Color) {
                PropertyControl.Colour(hint.allowAlpha)
            } else {
                mismatch(spec, "a colour picker")
            }
        }

        is EditorHints.Text -> {
            if (type == TypeRef.Str || type == TypeRef.Url) {
                PropertyControl.Text(hint.multiline, hint.maxLength)
            } else {
                mismatch(spec, "a text field")
            }
        }

        EditorHints.ResourcePicker -> {
            if (spec.resourceKind != null) {
                PropertyControl.Resource(resourceOptions(document, spec))
            } else {
                mismatch(spec, "a resource picker")
            }
        }

        EditorHints.IconPicker -> {
            if (type is TypeRef.Icon || (type == TypeRef.Str && spec.resourceKind != null)) {
                PropertyControl.Icon(iconOptions(schema, type))
            } else {
                mismatch(spec, "an icon picker")
            }
        }

        EditorHints.TokenPicker -> {
            if (type is TypeRef.Token) {
                PropertyControl.ThemeValue(type.kind, themeOptions(document, type.kind))
            } else {
                mismatch(spec, "a theme picker")
            }
        }

        EditorHints.StringList -> {
            if (type == TypeRef.ListOf(TypeRef.Str)) {
                PropertyControl.TextList
            } else {
                mismatch(spec, "a list of text")
            }
        }

        EditorHints.Expression -> {
            PropertyControl.Expression()
        }
    }
}

private fun <A : Any, F : Any> derivedControl(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    spec: PropertySpec<*>,
    declared: TypeRef,
): PropertyControl =
    when (declared) {
        TypeRef.Bool -> {
            PropertyControl.Toggle
        }

        TypeRef.Str, TypeRef.Url -> {
            PropertyControl.Text()
        }

        TypeRef.Color -> {
            PropertyControl.Colour()
        }

        is TypeRef.Enum -> {
            PropertyControl.Choice(enumOptions(document, schema, declared))
        }

        is TypeRef.Icon -> {
            PropertyControl.Icon(iconOptions(schema, declared))
        }

        is TypeRef.Token -> {
            PropertyControl.ThemeValue(declared.kind, themeOptions(document, declared.kind))
        }

        is TypeRef.Ref -> {
            if (declared.kind == RefKind.Resource && spec.resourceKind != null) {
                PropertyControl.Resource(resourceOptions(document, spec))
            } else {
                PropertyControl.Expression("This reference is edited as an expression.")
            }
        }

        TypeRef.ListOf(TypeRef.Str) -> {
            PropertyControl.TextList
        }

        TypeRef.Dimension -> {
            PropertyControl.Expression("This size kind is not yet supported by a typed control.")
        }

        else -> {
            if (isNumeric(declared)) {
                PropertyControl.Numeric(EditorHints.Numeric())
            } else {
                PropertyControl.Expression("This value is edited as an expression.")
            }
        }
    }

private fun mismatch(
    spec: PropertySpec<*>,
    control: String,
): PropertyControl =
    PropertyControl.Expression(
        "The declared editor ($control) cannot edit a ${spec.type.friendlyName.lowercase()} " +
            "value, so it is edited as an expression.",
    )

private fun <A : Any, F : Any> enumOptions(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    type: TypeRef.Enum,
): List<ValueOption> {
    val fromSchema: List<String> =
        (schema.types[type.id] as? EnumTypeSpec)?.entries?.map { it.name } ?: emptyList()
    val names: List<String> =
        fromSchema.ifEmpty { document.enums[type.id]?.entries?.map { it.name } ?: emptyList() }
    return names.map { name: String -> ValueOption(Value.Enum(name), friendlyLabel(name)) }
}

private fun resourceOptions(
    document: UiDocument,
    spec: PropertySpec<*>,
): List<ValueOption> =
    document.resources.values
        .filter { it.kind == spec.resourceKind }
        .map { resource ->
            ValueOption(
                Value.Ref(RefKind.Resource, resource.id.value),
                resource.name.ifBlank { friendlyLabel(resource.id.value) },
            )
        }

private fun <A : Any, F : Any> iconOptions(
    schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    type: TypeRef,
): List<ValueOption> {
    val onlySet: String? = (type as? TypeRef.Icon)?.set
    return schema.icons
        .all()
        .filter { onlySet == null || it.name == onlySet }
        .flatMap { set ->
            set.icons.keys.sorted().map { name: String ->
                ValueOption(Value.Icon(set.name, name), friendlyLabel(name), set.name)
            }
        }
}

private fun themeOptions(
    document: UiDocument,
    kind: TokenKind,
): List<ValueOption> {
    val names: List<Pair<String, String>> =
        document.themes.values.flatMap { theme ->
            val declared: List<String> =
                when (kind) {
                    TokenKind.Color -> theme.colors.keys.map { it.value }
                    TokenKind.Typography -> theme.typography.keys.map { it.value }
                    TokenKind.Shape -> theme.shapes.keys.map { it.value }
                    TokenKind.Dimension -> theme.dimensions.keys.map { it.value }
                }
            declared.map { it to theme.name } +
                theme.custom.keys.map { it.value to theme.name }
        }
    return names.distinctBy { it.first }.map { (name: String, source: String) ->
        ValueOption(Value.Token(kind, name), friendlyLabel(name.substringAfterLast('.')), source)
    }
}

private fun seedFor(
    type: TypeRef,
    control: PropertyControl,
): Value? {
    val inner = unwrapNullable(type)
    return when (inner) {
        TypeRef.Bool -> {
            Value.Bool(false)
        }

        TypeRef.Int32 -> {
            Value.Int32(numericSeed(control).toInt())
        }

        TypeRef.Int64 -> {
            Value.Int64(numericSeed(control).toLong())
        }

        TypeRef.Float32 -> {
            Value.Float32(numericSeed(control).toFloat())
        }

        TypeRef.Float64 -> {
            Value.Float64(numericSeed(control))
        }

        TypeRef.Str -> {
            Value.Str("")
        }

        TypeRef.Url -> {
            Value.Url("")
        }

        TypeRef.Color -> {
            Value.Color(ColorArgb(0xFF000000.toInt()))
        }

        TypeRef.Dp -> {
            Value.Dp(numericSeed(control).toFloat())
        }

        TypeRef.Sp -> {
            Value.Sp(numericSeed(control).toFloat())
        }

        is TypeRef.Enum -> {
            (control as? PropertyControl.Choice)?.options?.firstOrNull()?.value
        }

        TypeRef.ListOf(TypeRef.Str) -> {
            Value.ListOf(emptyList())
        }

        else -> {
            null
        }
    }
}

private fun numericSeed(control: PropertyControl): Double = (control as? PropertyControl.Numeric)?.hint?.min ?: 0.0

private fun numericAmount(value: Value): Double? =
    when (value) {
        is Value.Int32 -> value.v.toDouble()
        is Value.Int64 -> value.v.toDouble()
        is Value.Float32 -> value.v.toDouble()
        is Value.Float64 -> value.v
        is Value.Dp -> value.v.toDouble()
        is Value.Sp -> value.v.toDouble()
        else -> null
    }

private fun isNumeric(type: TypeRef): Boolean =
    type == TypeRef.Int32 || type == TypeRef.Int64 || type == TypeRef.Float32 ||
        type == TypeRef.Float64 || type == TypeRef.Dp || type == TypeRef.Sp

internal fun unwrapNullable(type: TypeRef): TypeRef = if (type is TypeRef.Nullable) unwrapNullable(type.inner) else type

internal fun acceptsLiteral(
    type: TypeRef,
    value: Value,
): Boolean =
    try {
        ValueKinds.kindFor(type).accepts(value)
    } catch (_: IllegalArgumentException) {
        false
    }
