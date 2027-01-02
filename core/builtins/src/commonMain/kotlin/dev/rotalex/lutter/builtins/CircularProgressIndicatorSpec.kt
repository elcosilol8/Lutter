package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.CircularProgressIndicator` spec: a spinning ring that says work is happening and its end is not known.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object CircularProgressIndicatorSpec {
    /** How thick the ring is; absent reads Material’s default. */
    public val strokeWidth: PropertySpec<Float> =
        prop(
            "strokeWidth",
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

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.CircularProgressIndicator"), version = 1) {
            metadata(
                displayName = "Circular progress indicator",
                category = Category.Basic,
                description = "A spinning ring that says work is happening and its end is not known.",
                keywords = listOf("progress", "spinner", "loading", "circular"),
            )
            property(strokeWidth)
            composeCall(KotlinSymbol("androidx.compose.material3", "CircularProgressIndicator")) {
                param("strokeWidth", from = strokeWidth)
            }
        }
}
