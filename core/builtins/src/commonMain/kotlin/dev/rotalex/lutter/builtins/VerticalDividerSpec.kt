package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.VerticalDivider` spec: a thin vertical separator line between side-by-side content.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object VerticalDividerSpec {
    /** How thick the line is; absent reads Material’s default. */
    public val thickness: PropertySpec<Float> =
        prop(
            "thickness",
            TypeRef.Dp,
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 32.0,
                    step = 0.5,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The line colour; absent reads Material’s divider colour. */
    public val color: PropertySpec<ColorArgb> =
        prop("color", TypeRef.Color, editor = EditorHints.Color())

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.VerticalDivider"), version = 1) {
            metadata(
                displayName = "Vertical divider",
                category = Category.Layout,
                description = "A thin vertical separator line between side-by-side content.",
                keywords = listOf("divider", "vertical", "separator", "line"),
            )
            property(thickness)
            property(color)
            composeCall(KotlinSymbol("androidx.compose.material3", "VerticalDivider")) {
                param("thickness", from = thickness)
                param("color", from = color)
            }
        }
}
