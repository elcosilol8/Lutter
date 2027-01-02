package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.Badge` spec: the little dot or count that flags something new.
 *
 * Material declares the content as a trailing lambda with an empty default, so an empty slot
 * is the plain dot and a filled one carries the count; the slot is optional for exactly that
 * reason, and the binding spells it trailing so generated code reads the way a person writes
 * it. Container and content colours stay with the theme, the same call [CardSpec] makes. A
 * badge is not tappable, so it declares no event and no role of its own; the spoken label is
 * there because a bare count means nothing read aloud. Pinning the badge onto another
 * element's corner is `BadgedBox`'s job in Material and is not bound here: this spec is the
 * badge itself, placed wherever the document puts it.
 */
public object BadgeSpec {
    /** What the badge says, usually a small count. Empty draws the plain dot. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ZeroOrOne)

    /** The badge container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The badge content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.Badge"), version = 1) {
            metadata(
                displayName = "Badge",
                category = Category.Basic,
                description =
                    "A little dot or count that flags something new, like unread " +
                        "messages. Leave it empty for a plain dot.",
                keywords = listOf("badge", "dot", "count", "unread", "notification"),
            )
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role(null))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            property(containerColor)
            property(contentColor)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "Badge")) {
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                slot("content", LambdaTarget.Trailing)
            }
        }
}
