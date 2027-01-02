package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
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
 * The `m3.DropdownMenu` spec: a menu that drops from its anchor while expanded holds, listing choices.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object DropdownMenuSpec {
    /** Whether the menu is open. Required: a menu without a state is an unconditional menu. */
    public val expanded: PropertySpec<Boolean> =
        prop("expanded", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** The press or dismissal, which a document names in the node's events. */
    public val onDismiss: EventSpec = EventSpec(EventKey("onDismiss"))

    /** The content area; the scope it provides is the receiver Compose opens there. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Column),
        )

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The shadow elevation. */
    public val shadowElevation: PropertySpec<Float?> = dpProp("shadowElevation", max = 24.0)

    /** The tonal elevation. */
    public val tonalElevation: PropertySpec<Float?> = dpProp("tonalElevation", max = 24.0)

    /** Horizontal offset from the anchor. */
    public val offsetX: PropertySpec<Float?> = dpProp("offsetX", min = -128.0, max = 128.0)

    /** Vertical offset from the anchor. */
    public val offsetY: PropertySpec<Float?> = dpProp("offsetY", min = -128.0, max = 128.0)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.DropdownMenu"), version = 1) {
            metadata(
                displayName = "Dropdown menu",
                category = Category.Layout,
                description = "A menu that drops from its anchor while expanded holds, listing choices.",
                keywords = listOf("menu", "dropdown", "choices", "popup"),
            )
            property(expanded)
            property(shadowElevation)
            property(tonalElevation)
            property(offsetX)
            property(offsetY)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            event(onDismiss)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "DropdownMenu")) {
                param("expanded", from = expanded)
                event(onDismiss, "onDismissRequest")
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("containerColor", from = containerColor)
                param("shadowElevation", from = shadowElevation)
                param("tonalElevation", from = tonalElevation)
                param(
                    "offset",
                    from = listOf(offsetX.key, offsetY.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(offsetX.key, offsetY.key),
                                    "DpOffset(x = {offsetX}, y = {offsetY})",
                                    listOf(KotlinSymbol("androidx.compose.ui.unit", "DpOffset")),
                                ),
                            ),
                        ),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}
