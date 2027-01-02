package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.SwipeToDismissBox` spec: swipe the content away to dismiss it.
 *
 * The dismiss state is Material's `SwipeToDismissBoxState`, built by both backends through
 * `rememberSwipeToDismissBoxState()` — the renderer by calling it, the generator through
 * the state parameter's catch-all emission case. The document owns which directions may
 * dismiss and whether gestures run at all. [onDismiss] carries no argument: Material
 * hands back the settled `SwipeToDismissBoxValue`, and no event argument spelling for a
 * Compose enum exists yet, so the handler learns that a dismissal settled, not which way —
 * declared here rather than faked with a string the generated lambda cannot produce. The
 * callee is experimental, so the binding declares the opt-in.
 */
public object SwipeToDismissBoxSpec {
    /** Whether a start-to-end swipe may dismiss. On unless the document turns it off. */
    public val enableDismissFromStartToEnd: PropertySpec<Boolean> =
        prop(
            "enableDismissFromStartToEnd",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether swiping from start to end dismisses.",
        )

    /** Whether an end-to-start swipe may dismiss. On unless the document turns it off. */
    public val enableDismissFromEndToStart: PropertySpec<Boolean> =
        prop(
            "enableDismissFromEndToStart",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether swiping from end to start dismisses.",
        )

    /** Whether swipe gestures run at all. On unless the document turns it off. */
    public val gesturesEnabled: PropertySpec<Boolean> =
        prop(
            "gesturesEnabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether swipe gestures dismiss the content.",
        )

    /** A dismissal settled. No argument: the direction has no event spelling yet. */
    public val onDismiss: EventSpec = EventSpec(EventKey("onDismiss"), emptyList())

    /** What shows behind the content while it swipes; no receiver. */
    public val backgroundContent: SlotSpec =
        SlotSpec(SlotName("backgroundContent"), Cardinality.Many)

    /** The dismissible body; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The colour behind the content while swiping. */
    public val backgroundContentColor: PropertySpec<ColorArgb?> = colorProp("backgroundContentColor")

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SwipeToDismissBox"), version = 1) {
            metadata(
                displayName = "Swipe to dismiss",
                category = Category.Layout,
                description = "Swipe the content sideways to dismiss it, revealing a background.",
                keywords = listOf("swipe", "dismiss", "delete", "gesture"),
            )
            property(enableDismissFromStartToEnd)
            property(backgroundContentColor)
            property(enableDismissFromEndToStart)
            property(gesturesEnabled)
            event(onDismiss)
            slot(backgroundContent)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "SwipeToDismissBox")) {
                param(
                    "state",
                    from = emptyList(),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    emptySet(),
                                    "rememberSwipeToDismissBoxState()",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "rememberSwipeToDismissBoxState",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param("enableDismissFromStartToEnd", from = enableDismissFromStartToEnd)
                param("enableDismissFromEndToStart", from = enableDismissFromEndToStart)
                param("gesturesEnabled", from = gesturesEnabled)
                param("backgroundContentColor", from = backgroundContentColor)
                event(onDismiss, param = "onDismiss", lambdaParams = listOf("value"))
                slot("backgroundContent", LambdaTarget.NamedParam("backgroundContent"))
                slot("content", LambdaTarget.Trailing)
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
