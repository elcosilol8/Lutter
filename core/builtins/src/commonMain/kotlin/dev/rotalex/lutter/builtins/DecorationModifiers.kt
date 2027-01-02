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
    public val color: PropertySpec<ColorArgb> =
        prop("color", TypeRef.Color, required = true, editor = EditorHints.Color())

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
            params = listOf(color, shape),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "background"),
                    listOf(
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
    public val width: PropertySpec<Float> =
        prop(
            "width",
            TypeRef.Dp,
            required = true,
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

    public val color: PropertySpec<ColorArgb> =
        prop("color", TypeRef.Color, required = true, editor = EditorHints.Color())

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
            params = listOf(width, color, shape),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "border"),
                    listOf(
                        EmitCase(
                            setOf(width.key, color.key, shape.key),
                            "border(width = {width}, color = {color}, shape = {shape})",
                        ),
                        EmitCase(
                            setOf(width.key, color.key),
                            "border(color = {color}, width = {width})",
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
    /** Horizontal scale. One is natural size. */
    public val scaleX: PropertySpec<Float> =
        prop(
            "scaleX",
            TypeRef.Float32,
            required = true,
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
    public val scaleY: PropertySpec<Float> =
        prop(
            "scaleY",
            TypeRef.Float32,
            required = true,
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
            params = listOf(scaleX, scaleY),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "scale")),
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

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.shadow"),
            metadata = ModifierMetadata("Shadow", "A soft shadow under the node"),
            params = listOf(elevation),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "shadow")),
        )
}

/** `decoration.blur`: the subtree drawn blurred by a radius, layout untouched. */
public object BlurModifier {
    /** The blur radius. */
    public val radius: PropertySpec<Float> =
        prop(
            "radius",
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

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.blur"),
            metadata = ModifierMetadata("Blur", "Draws the subtree blurred"),
            params = listOf(radius),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "blur")),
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
