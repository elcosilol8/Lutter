package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.SmallFloatingActionButton` spec: the small round button that floats over a corner for the main action.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object SmallFloatingActionButtonSpec {
    /** The press or dismissal, which a document names in the node's events. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The content area, receiverless as Compose declares it. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The resting elevation. */
    public val elevation: PropertySpec<Float?> = TransversalProps.elevation()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SmallFloatingActionButton"), version = 1) {
            metadata(
                displayName = "Small floating action button",
                category = Category.Basic,
                description = "The small round button that floats over a corner for the main action.",
                keywords = listOf("fab", "floating", "small", "add"),
            )
            property(AccessibilitySpecs.label)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(elevation)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "SmallFloatingActionButton")) {
                event(onClick, "onClick")
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                param(
                    "elevation",
                    from = listOf(elevation.key),
                    emit =
                        elevationEmit(
                            KotlinSymbol("androidx.compose.material3", "FloatingActionButtonDefaults.elevation"),
                            elevation,
                        ),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}
