package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.builtins.AlphaModifier
import dev.rotalex.lutter.builtins.BackgroundModifier
import dev.rotalex.lutter.builtins.BlurModifier
import dev.rotalex.lutter.builtins.BorderModifier
import dev.rotalex.lutter.builtins.ClipModifier
import dev.rotalex.lutter.builtins.GraphicsLayerModifier
import dev.rotalex.lutter.builtins.RotateModifier
import dev.rotalex.lutter.builtins.ScaleModifier
import dev.rotalex.lutter.builtins.ShadowModifier
import dev.rotalex.lutter.runtime.ModifierApplier
import dev.rotalex.lutter.runtime.ResolvedArgs
import dev.rotalex.lutter.runtime.ScopeBag
import dev.rotalex.lutter.runtime.reader
import dev.rotalex.lutter.runtime.toCompose

/** The decoration appliers. A colour is reinterpreted, never recomputed: see `ColorArgb`. */
internal object BackgroundApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val shape = props[BackgroundModifier.shape]
        val gradientStart = props[BackgroundModifier.gradientStart]
        val gradientEnd = props[BackgroundModifier.gradientEnd]
        if (gradientStart != null && gradientEnd != null) {
            return modifier.background(
                brush =
                    Brush.horizontalGradient(
                        listOf(gradientStart.toCompose(), gradientEnd.toCompose()),
                    ),
                shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
                alpha = props[BackgroundModifier.alpha] ?: 1f,
            )
        }
        val color = props[BackgroundModifier.color] ?: return modifier
        return if (shape == null) {
            modifier.background(color.toCompose())
        } else {
            modifier.background(color.toCompose(), ShapeMaps.of(shape))
        }
    }
}

internal object ClipApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[ClipModifier.shape] ?: return modifier
        return modifier.clip(ShapeMaps.of(entry))
    }
}

internal object BorderApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val width = props[BorderModifier.width] ?: return modifier
        val shape = props[BorderModifier.shape]
        val gradientStart = props[BorderModifier.gradientStart]
        val gradientEnd = props[BorderModifier.gradientEnd]
        if (gradientStart != null && gradientEnd != null) {
            return modifier.border(
                width = width.dp,
                brush =
                    Brush.horizontalGradient(
                        listOf(gradientStart.toCompose(), gradientEnd.toCompose()),
                    ),
                shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
            )
        }
        val color = props[BorderModifier.color] ?: return modifier
        if (props[BorderModifier.asBorderStroke] == true) {
            return modifier.border(
                border = BorderStroke(width.dp, color.toCompose()),
                shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
            )
        }
        return if (shape == null) {
            modifier.border(width.dp, color.toCompose())
        } else {
            modifier.border(width.dp, color.toCompose(), ShapeMaps.of(shape))
        }
    }
}

internal object AlphaApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val alpha = args.reader()[AlphaModifier.alpha] ?: return modifier
        return modifier.alpha(alpha)
    }
}

/** Rotation applies only when the document wrote an angle. */
internal object RotateApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val degrees = args.reader()[RotateModifier.degrees] ?: return modifier
        return modifier.rotate(degrees)
    }
}

/** Both axes are required by the spec, so a missing one leaves the modifier untouched. */
internal object ScaleApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val scaleX = props[ScaleModifier.scaleX]
        val scaleY = props[ScaleModifier.scaleY]
        if (scaleX != null && scaleY != null) return modifier.scale(scaleX, scaleY)
        val scale = props[ScaleModifier.scale] ?: return modifier
        return modifier.scale(scale)
    }
}

/** Elevation applies only when written. */
internal object ShadowApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val elevation = props[ShadowModifier.elevation] ?: return modifier
        val shape = props[ShadowModifier.shape]
        if (shape == null &&
            props[ShadowModifier.clip] == null &&
            props[ShadowModifier.ambientColor] == null &&
            props[ShadowModifier.spotColor] == null
        ) {
            return modifier.shadow(elevation = elevation.dp)
        }
        return modifier.shadow(
            elevation = elevation.dp,
            shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
            clip = props[ShadowModifier.clip] ?: (elevation > 0f),
            ambientColor =
                props[ShadowModifier.ambientColor]?.toCompose() ?: androidx.compose.ui.graphics.DefaultShadowColor,
            spotColor = props[ShadowModifier.spotColor]?.toCompose() ?: androidx.compose.ui.graphics.DefaultShadowColor,
        )
    }
}

/** Blur applies only when the document wrote a radius. */
internal object BlurApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val edge =
            when (props[BlurModifier.edgeTreatment]) {
                "Unbounded" -> BlurredEdgeTreatment.Unbounded
                else -> BlurredEdgeTreatment.Rectangle
            }
        val radiusX = props[BlurModifier.radiusX]
        val radiusY = props[BlurModifier.radiusY]
        if (radiusX != null && radiusY != null) {
            return modifier.blur(radiusX.dp, radiusY.dp, edge)
        }
        val radius = props[BlurModifier.radius] ?: return modifier
        return modifier.blur(radius.dp, edge)
    }
}

/**
 * The layer transform: an unwritten parameter is Compose's own default, and a layer with
 * nothing written leaves the modifier untouched, as the generated chain drops the entry.
 */
internal object GraphicsLayerApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val scaleX = props[GraphicsLayerModifier.scaleX]
        val scaleY = props[GraphicsLayerModifier.scaleY]
        val alpha = props[GraphicsLayerModifier.alpha]
        val rotationX = props[GraphicsLayerModifier.rotationX]
        val rotationY = props[GraphicsLayerModifier.rotationY]
        val rotationZ = props[GraphicsLayerModifier.rotationZ]
        val translationX = props[GraphicsLayerModifier.translationX]
        val translationY = props[GraphicsLayerModifier.translationY]
        val shadowElevation = props[GraphicsLayerModifier.shadowElevation]
        val cameraDistance = props[GraphicsLayerModifier.cameraDistance]
        val originX = props[GraphicsLayerModifier.transformOriginX]
        val originY = props[GraphicsLayerModifier.transformOriginY]
        val shape = props[GraphicsLayerModifier.shape]
        val clip = props[GraphicsLayerModifier.clip]
        val ambient = props[GraphicsLayerModifier.ambientShadowColor]
        val spot = props[GraphicsLayerModifier.spotShadowColor]
        if (
            scaleX == null &&
            scaleY == null &&
            alpha == null &&
            rotationX == null &&
            rotationY == null &&
            rotationZ == null &&
            translationX == null &&
            translationY == null &&
            shadowElevation == null &&
            cameraDistance == null &&
            originX == null &&
            originY == null &&
            shape == null &&
            clip == null &&
            ambient == null &&
            spot == null
        ) {
            return modifier
        }
        return modifier.graphicsLayer(
            scaleX = scaleX ?: 1f,
            scaleY = scaleY ?: 1f,
            alpha = alpha ?: 1f,
            shadowElevation = shadowElevation ?: 0f,
            cameraDistance = cameraDistance ?: 8f,
            rotationX = rotationX ?: 0f,
            rotationY = rotationY ?: 0f,
            rotationZ = rotationZ ?: 0f,
            translationX = translationX ?: 0f,
            translationY = translationY ?: 0f,
            transformOrigin =
                if (originX != null && originY != null) {
                    TransformOrigin(originX, originY)
                } else {
                    TransformOrigin.Center
                },
            shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
            clip = clip ?: false,
            ambientShadowColor = ambient?.toCompose() ?: androidx.compose.ui.graphics.DefaultShadowColor,
            spotShadowColor = spot?.toCompose() ?: androidx.compose.ui.graphics.DefaultShadowColor,
        )
    }
}
