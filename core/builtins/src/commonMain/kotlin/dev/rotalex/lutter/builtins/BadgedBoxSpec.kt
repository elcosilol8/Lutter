package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.BadgedBox` spec: pins a badge onto the corner of the content it wraps, like a count on an icon.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object BadgedBoxSpec {
    /** The badge area, receiverless as Compose declares it. */
    public val badge: SlotSpec = SlotSpec(SlotName("badge"), Cardinality.ExactlyOne)

    /** The content area, receiverless as Compose declares it. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.BadgedBox"), version = 1) {
            metadata(
                displayName = "Badged box",
                category = Category.Layout,
                description = "Pins a badge onto the corner of the content it wraps, like a count on an icon.",
                keywords = listOf("badge", "box", "count", "notification", "corner"),
            )
            slot(badge)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "BadgedBox")) {
                slot("badge", LambdaTarget.NamedParam("badge"))
                slot("content", LambdaTarget.Trailing)
            }
        }
}
