package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.SuggestionChip` spec: a small tappable pill that offers one ready-made choice.
 *
 * The shape follows [AssistChipSpec] — a press with no argument, one label, an `enabled`
 * switch — with Material's own narrower surface: this chip takes a single optional `icon`,
 * spelled `icon` rather than `leadingIcon` because that is the parameter Compose declares,
 * and no trailing icon at all. Shape, colours and border stay with the theme; Material's
 * `interactionSource` is not document data and is left unbound. The icon slot is
 * receiverless, as Compose declares it, and optional: the renderer passes no icon at all for
 * an empty slot, while generated code still spells an empty lambda there, which reserves the
 * icon's padding — a generator limit this spec cannot express away, recorded here rather than
 * faked around.
 */
public object SuggestionChipSpec {
    /** Whether the chip answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
        )

    /** The press. No argument: which suggestion was taken is the handler's own decision. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The chip's words. Exactly one: a chip without a label says nothing. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ExactlyOne)

    /** An optional icon before the label. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ZeroOrOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SuggestionChip"), version = 1) {
            metadata(
                displayName = "Suggestion chip",
                category = Category.Basic,
                description =
                    "A small pill offering one ready-made choice, like a suggested " +
                        "reply. Tap it to take the suggestion.",
                keywords = listOf("chip", "pill", "suggestion", "reply", "choice"),
            )
            property(enabled)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(label)
            slot(icon)
            composeCall(KotlinSymbol("androidx.compose.material3", "SuggestionChip")) {
                event(onClick, "onClick")
                slot("label", LambdaTarget.NamedParam("label"))
                param("enabled", from = enabled)
                slot("icon", LambdaTarget.NamedParam("icon"))
            }
        }
}
