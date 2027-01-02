package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.prop
import dev.rotalex.lutter.schema.modifier.ModifierEmit
import dev.rotalex.lutter.schema.modifier.ModifierMetadata
import dev.rotalex.lutter.schema.modifier.ModifierSpec

/** `decoration.background`: a colour painted behind the content, square unless a shape is named. */
public object BackgroundModifier {
    public val color: PropertySpec<ColorArgb?> =
        prop("color", TypeRef.Nullable(TypeRef.Color), editor = EditorHints.Color())

    /** Gradient start colour; with [gradientEnd] it paints a brush instead of a flat colour. */
    public val gradientStart: PropertySpec<ColorArgb?> = colorProp("gradientStart")

    /** Gradient end colour. */
    public val gradientEnd: PropertySpec<ColorArgb?> = colorProp("gradientEnd")

    /** Opacity of the brush painting. */
    public val alpha: PropertySpec<Float?> =
        prop(
            "alpha",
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

    /** The shape the colour is painted in. Absent is the square Compose defaults to. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.background"),
            metadata = ModifierMetadata("Background", "A colour painted behind the content"),
            params = listOf(color, shape, gradientStart, gradientEnd, alpha),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "background"),
                    listOf(
                        EmitCase(
                            setOf(gradientStart.key, gradientEnd.key, shape.key, alpha.key),
                            "background(brush = Brush.horizontalGradient(" +
                                "listOf({gradientStart}, {gradientEnd})), " +
                                "shape = {shape}, alpha = {alpha})",
                            listOf(KotlinSymbol("androidx.compose.ui.graphics", "Brush")),
                        ),
                        EmitCase(
                            setOf(gradientStart.key, gradientEnd.key, shape.key),
                            "background(brush = Brush.horizontalGradient(" +
                                "listOf({gradientStart}, {gradientEnd})), shape = {shape})",
                            listOf(KotlinSymbol("androidx.compose.ui.graphics", "Brush")),
                        ),
                        EmitCase(
                            setOf(gradientStart.key, gradientEnd.key, alpha.key),
                            "background(brush = Brush.horizontalGradient(" +
                                "listOf({gradientStart}, {gradientEnd})), alpha = {alpha})",
                            listOf(KotlinSymbol("androidx.compose.ui.graphics", "Brush")),
                        ),
                        EmitCase(
                            setOf(gradientStart.key, gradientEnd.key),
                            "background(brush = Brush.horizontalGradient(" +
                                "listOf({gradientStart}, {gradientEnd})))",
                            listOf(KotlinSymbol("androidx.compose.ui.graphics", "Brush")),
                        ),
                        EmitCase(
                            setOf(color.key, shape.key),
                            "background(color = {color}, shape = {shape})",
                        ),
                        EmitCase(setOf(color.key), "background(color = {color})"),
                    ),
                ),
        )
}

/** `decoration.clip`: the shape the content is cut to. */
public object ClipModifier {
    /** One of the entries of `Shape`. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            required = true,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.clip"),
            metadata = ModifierMetadata("Clip", "Cuts the content to a shape"),
            params = listOf(shape),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "clip")),
        )
}

/** `decoration.border`: a stroke drawn on the edge, square like a background without a shape. */
public object BorderModifier {
    public val width: PropertySpec<Float?> =
        prop(
            "width",
            TypeRef.Nullable(TypeRef.Dp),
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

    public val color: PropertySpec<ColorArgb?> =
        prop("color", TypeRef.Nullable(TypeRef.Color), editor = EditorHints.Color())

    /** Gradient start colour; with [gradientEnd] the stroke is a brush. */
    public val gradientStart: PropertySpec<ColorArgb?> = colorProp("gradientStart")

    /** Gradient end colour. */
    public val gradientEnd: PropertySpec<ColorArgb?> = colorProp("gradientEnd")

    /** Spell width and colour as one border-stroke argument instead of two. */
    public val asBorderStroke: PropertySpec<Boolean> = boolProp("asBorderStroke", default = false)

    /** The shape the stroke follows. Absent is the square Compose defaults to. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.border"),
            metadata = ModifierMetadata("Border", "A stroke drawn on the edge"),
            params = listOf(width, color, shape, gradientStart, gradientEnd, asBorderStroke),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "border"),
                    listOf(
                        EmitCase(
                            setOf(width.key, gradientStart.key, gradientEnd.key, shape.key),
                            "border(width = {width}, brush = Brush.horizontalGradient(" +
                                "listOf({gradientStart}, {gradientEnd})), shape = {shape})",
                            listOf(KotlinSymbol("androidx.compose.ui.graphics", "Brush")),
                        ),
                        EmitCase(
                            setOf(width.key, gradientStart.key, gradientEnd.key),
                            "border(width = {width}, brush = Brush.horizontalGradient(" +
                                "listOf({gradientStart}, {gradientEnd})), shape = RectangleShape)",
                            listOf(
                                KotlinSymbol("androidx.compose.ui.graphics", "Brush"),
                                KotlinSymbol("androidx.compose.ui.graphics", "RectangleShape"),
                            ),
                        ),
                        EmitCase(
                            setOf(width.key, color.key, shape.key, asBorderStroke.key),
                            "border(border = BorderStroke(width = {width}, color = {color}), " +
                                "shape = {shape})",
                            listOf(KotlinSymbol("androidx.compose.foundation", "BorderStroke")),
                        ),
                        EmitCase(
                            setOf(width.key, color.key, asBorderStroke.key),
                            "border(border = BorderStroke(width = {width}, color = {color}))",
                            listOf(KotlinSymbol("androidx.compose.foundation", "BorderStroke")),
                        ),
                        EmitCase(
                            setOf(width.key, color.key, shape.key),
                            "border(width = {width}, color = {color}, shape = {shape})",
                        ),
                        EmitCase(
                            setOf(width.key, color.key),
                            "border(width = {width}, color = {color})",
                        ),
                    ),
                ),
        )
}

/** `decoration.alpha`: the whole subtree drawn at a fraction of its opacity. */
public object AlphaModifier {
    public val alpha: PropertySpec<Float> =
        prop(
            "alpha",
            TypeRef.Float32,
            required = true,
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

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.alpha"),
            metadata = ModifierMetadata("Alpha", "Draws the subtree at a fraction of its opacity"),
            params = listOf(alpha),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "alpha")),
        )
}

/** `decoration.rotate`: turns the whole subtree by an angle, layout untouched. */
public object RotateModifier {
    /** The angle in degrees, clockwise. */
    public val degrees: PropertySpec<Float> =
        prop(
            "degrees",
            TypeRef.Float32,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = -360.0,
                    max = 360.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Plain,
                    hardRange = false,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.rotate"),
            metadata = ModifierMetadata("Rotate", "Turns the subtree by an angle"),
            params = listOf(degrees),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "rotate")),
        )
}

/** `decoration.scale`: grows or shrinks the drawn subtree, layout untouched. */
public object ScaleModifier {
    /** One scale for both axes; wins over the per-axis pair. */
    public val scale: PropertySpec<Float?> =
        prop(
            "scale",
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 4.0,
                    step = 0.01,
                    slider = true,
                    hardRange = false,
                ),
        )

    /** Horizontal scale. One is natural size. */
    public val scaleX: PropertySpec<Float?> =
        prop(
            "scaleX",
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 4.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Plain,
                    hardRange = false,
                ),
        )

    /** Vertical scale. One is natural size. */
    public val scaleY: PropertySpec<Float?> =
        prop(
            "scaleY",
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 4.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Plain,
                    hardRange = false,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.scale"),
            metadata = ModifierMetadata("Scale", "Grows or shrinks the drawn subtree"),
            params = listOf(scale, scaleX, scaleY),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.draw", "scale"),
                    listOf(
                        EmitCase(
                            setOf(scaleX.key, scaleY.key),
                            "scale(scaleX = {scaleX}, scaleY = {scaleY})",
                        ),
                        EmitCase(setOf(scale.key), "scale(scale = {scale})"),
                    ),
                ),
        )
}

/** `decoration.shadow`: a soft shadow under the node, as if lifted off the page. */
public object ShadowModifier {
    /** How high the node floats; higher casts a larger, softer shadow. */
    public val elevation: PropertySpec<Float> =
        prop(
            "elevation",
            TypeRef.Dp,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 64.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The shape casting the shadow. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    /** Whether the content clips to the shadow shape. */
    public val clip: PropertySpec<Boolean> = boolProp("clip", default = false)

    /** The ambient shadow colour. */
    public val ambientColor: PropertySpec<ColorArgb?> = colorProp("ambientColor")

    /** The spot shadow colour. */
    public val spotColor: PropertySpec<ColorArgb?> = colorProp("spotColor")

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.shadow"),
            metadata = ModifierMetadata("Shadow", "A soft shadow under the node"),
            params = listOf(elevation, shape, clip, ambientColor, spotColor),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.draw", "shadow"),
                    shadowEmitCases(elevation, shape, clip, ambientColor, spotColor),
                ),
        )
}

/** `decoration.blur`: the subtree drawn blurred by a radius, layout untouched. */
public object BlurModifier {
    /** The blur radius. */
    public val radius: PropertySpec<Float?> =
        prop(
            "radius",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 64.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** Horizontal blur radius, for the two-axis spelling. */
    public val radiusX: PropertySpec<Float?> = dpProp("radiusX", max = 64.0)

    /** Vertical blur radius, for the two-axis spelling. */
    public val radiusY: PropertySpec<Float?> = dpProp("radiusY", max = 64.0)

    /** How the blur treats the node's edge. */
    public val edgeTreatment: PropertySpec<String> =
        choiceProp("edgeTreatment", BlurredEdgeTreatmentSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.blur"),
            metadata = ModifierMetadata("Blur", "Draws the subtree blurred"),
            params = listOf(radius, radiusX, radiusY, edgeTreatment),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.draw", "blur"),
                    listOf(
                        EmitCase(
                            setOf(radiusX.key, radiusY.key, edgeTreatment.key),
                            "blur(radiusX = {radiusX}, radiusY = {radiusY}, " +
                                "edgeTreatment = {edgeTreatment})",
                        ),
                        EmitCase(
                            setOf(radiusX.key, radiusY.key),
                            "blur(radiusX = {radiusX}, radiusY = {radiusY})",
                        ),
                        EmitCase(
                            setOf(radius.key, edgeTreatment.key),
                            "blur(radius = {radius}, edgeTreatment = {edgeTreatment})",
                        ),
                        EmitCase(setOf(radius.key), "blur(radius = {radius})"),
                    ),
                ),
        )
}

/**
 * `decoration.graphicsLayer`: scale, fade, turn and shift the subtree as one layer.
 *
 * The scalar half of Compose's `graphicsLayer`: every parameter is optional and absent
 * reads as Compose's own default, so the emission cases derive one shape per written
 * subset, as `layout.sizeIn`'s do. The shape, clip and shadow-colour parameters stay
 * unbound — the decoration family already spells clip and shadow on their own — and the
 * lambda form of `graphicsLayer` has no document spelling, so this is the parameter form
 * both backends share.
 */
public object GraphicsLayerModifier {
    /** Horizontal scale. One is natural size. */
    public val scaleX: PropertySpec<Float?> = factor("scaleX")

    /** Vertical scale. One is natural size. */
    public val scaleY: PropertySpec<Float?> = factor("scaleY")

    /** Opacity of the whole layer. One is opaque. */
    public val alpha: PropertySpec<Float?> =
        prop(
            "alpha",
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

    /** Rotation around the horizontal axis, in degrees. */
    public val rotationX: PropertySpec<Float?> = degrees("rotationX")

    /** Rotation around the vertical axis, in degrees. */
    public val rotationY: PropertySpec<Float?> = degrees("rotationY")

    /** Rotation in the plane of the screen, in degrees. */
    public val rotationZ: PropertySpec<Float?> = degrees("rotationZ")

    /** Horizontal shift of the layer, in pixels. */
    public val translationX: PropertySpec<Float?> = pixels("translationX")

    /** Vertical shift of the layer, in pixels. */
    public val translationY: PropertySpec<Float?> = pixels("translationY")

    /** Shadow elevation of the layer, in pixels. */
    public val shadowElevation: PropertySpec<Float?> = pixels("shadowElevation")

    /** Distance of the camera for 3D rotation, in pixels. */
    public val cameraDistance: PropertySpec<Float?> = pixels("cameraDistance")

    /** Horizontal pivot of the transform, as a fraction. */
    public val transformOriginX: PropertySpec<Float?> = factor("transformOriginX")

    /** Vertical pivot of the transform, as a fraction. */
    public val transformOriginY: PropertySpec<Float?> = factor("transformOriginY")

    /** The shape the layer clips and shadows with. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    /** Whether the layer clips to its shape. */
    public val clip: PropertySpec<Boolean> = boolProp("clip", default = false)

    /** The ambient shadow colour of the layer. */
    public val ambientShadowColor: PropertySpec<ColorArgb?> = colorProp("ambientShadowColor")

    /** The spot shadow colour of the layer. */
    public val spotShadowColor: PropertySpec<ColorArgb?> = colorProp("spotShadowColor")

    private fun factor(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 4.0,
                    step = 0.01,
                    slider = true,
                    hardRange = false,
                ),
        )

    private fun degrees(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = -360.0,
                    max = 360.0,
                    step = 1.0,
                    slider = true,
                    hardRange = false,
                ),
        )

    private fun pixels(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = -512.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    hardRange = false,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.graphicsLayer"),
            metadata =
                ModifierMetadata(
                    "Graphics layer",
                    "Scales, fades, turns and shifts the subtree as one layer",
                ),
            params =
                listOf(
                    scaleX,
                    scaleY,
                    alpha,
                    rotationX,
                    rotationY,
                    rotationZ,
                    translationX,
                    translationY,
                    shadowElevation,
                    cameraDistance,
                    transformOriginX,
                    transformOriginY,
                    shape,
                    clip,
                    ambientShadowColor,
                    spotShadowColor,
                ),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.graphics", "graphicsLayer"),
                    subsetCases(
                        "graphicsLayer",
                        listOf(
                            scaleX,
                            scaleY,
                            alpha,
                            rotationX,
                            rotationY,
                            rotationZ,
                            translationX,
                            translationY,
                            shadowElevation,
                            cameraDistance,
                            shape,
                            clip,
                            ambientShadowColor,
                            spotShadowColor,
                        ),
                    ) +
                        listOf(
                            EmitCase(
                                setOf(transformOriginX.key, transformOriginY.key),
                                "graphicsLayer(transformOrigin = " +
                                    "TransformOrigin({transformOriginX}, {transformOriginY}))",
                                listOf(
                                    KotlinSymbol(
                                        "androidx.compose.ui.graphics",
                                        "TransformOrigin",
                                    ),
                                ),
                            ),
                        ),
                ),
        )
}

/** The decoration family, in registration order. */
public object DecorationModifiers {
    public val all: List<ModifierSpec> =
        listOf(
            BackgroundModifier.spec,
            ClipModifier.spec,
            BorderModifier.spec,
            AlphaModifier.spec,
            RotateModifier.spec,
            ScaleModifier.spec,
            ShadowModifier.spec,
            BlurModifier.spec,
            GraphicsLayerModifier.spec,
        )
}

/** Emission cases for `shadow`: every shape carries the elevation Compose requires. */
internal fun shadowEmitCases(
    elevation: PropertySpec<Float>,
    shape: PropertySpec<String>,
    clip: PropertySpec<Boolean>,
    ambientColor: PropertySpec<ColorArgb?>,
    spotColor: PropertySpec<ColorArgb?>,
): List<EmitCase> {
    val rest = listOf(shape, clip, ambientColor, spotColor)
    val subsets =
        (0 until (1 shl rest.size))
            .map { mask -> rest.filterIndexed { index, _ -> mask and (1 shl index) != 0 } }
            .sortedByDescending { it.size }
    return subsets.map { subset ->
        val args =
            listOf("elevation = {elevation}") +
                subset.map { "${it.key.value} = {${it.key.value}}" }
        EmitCase(
            subset.map { it.key }.toSet() + elevation.key,
            "shadow(" + args.joinToString(", ") + ")",
        )
    }
}
