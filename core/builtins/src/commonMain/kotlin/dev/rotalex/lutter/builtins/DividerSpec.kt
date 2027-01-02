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
 * The `m3.Divider` spec: a thin horizontal separator line.
 *
 * Thickness and colour are properties because Compose spells them as parameters; absent, each
 * reads Material's divider default, the same call the generated code omits.
 * The emitted symbol is `HorizontalDivider` because Material 3 renamed the call; the component
 * type keeps the plan's `m3.Divider` name.
 */
public object DividerSpec {
    /** How thick the line is; absent reads Material's default. */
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

    /** The line colour; absent reads Material's divider colour. */
    public val color: PropertySpec<ColorArgb> =
        prop("color", TypeRef.Color, editor = EditorHints.Color())

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.Divider"), version = 1) {
            metadata(displayName = "Divider", category = Category.Layout)
            property(thickness)
            property(color)
            composeCall(KotlinSymbol("androidx.compose.material3", "HorizontalDivider")) {
                param("thickness", from = thickness)
                param("color", from = color)
            }
        }
}
