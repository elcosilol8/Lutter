package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.ProgressIndicator` spec: a linear progress bar.
 *
 * A written [progress] is the determinate reading; unwritten, the bar is the
 * indeterminate one. The two are separate Compose overloads, so the binding
 * spells the progress as the lambda the determinate overload takes and the
 * renderer branches the same way.
 */
public object ProgressIndicatorSpec {
    /** How far along, from nothing to done; unwritten is indeterminate. */
    public val progress: PropertySpec<Float?> =
        prop(
            "progress",
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Percent,
                    hardRange = true,
                ),
        )

    /** The bar colour. */
    public val color: PropertySpec<ColorArgb?> = colorProp("color")

    /** The track colour behind the bar. */
    public val trackColor: PropertySpec<ColorArgb?> = colorProp("trackColor")

    /** How the bar end is capped. */
    public val strokeCap: PropertySpec<String> = choiceProp("strokeCap", StrokeCapSpec.Type)

    /** The gap between bar and track. */
    public val gapSize: PropertySpec<Float?> = dpProp("gapSize", max = 16.0)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.ProgressIndicator"), version = 1) {
            metadata(displayName = "Progress Indicator", category = Category.Basic)
            property(progress)
            property(color)
            property(trackColor)
            property(strokeCap)
            property(gapSize)
            composeCall(KotlinSymbol("androidx.compose.material3", "LinearProgressIndicator")) {
                param(
                    "progress",
                    from = listOf(progress.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(EmitCase(setOf(progress.key), "{{ {progress} }}")),
                        ),
                )
                param("color", from = color)
                param("trackColor", from = trackColor)
                param("strokeCap", from = strokeCap)
                param("gapSize", from = gapSize)
            }
        }
}
