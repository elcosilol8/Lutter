package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
        val color = props[BackgroundModifier.color] ?: return modifier
        val shape = props[BackgroundModifier.shape]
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
        val color = props[BorderModifier.color] ?: return modifier
        val shape = props[BorderModifier.shape]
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
        val scaleX = props[ScaleModifier.scaleX] ?: return modifier
        val scaleY = props[ScaleModifier.scaleY] ?: return modifier
        return modifier.scale(scaleX, scaleY)
    }
}

/** Elevation applies only when written. */
internal object ShadowApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val elevation = args.reader()[ShadowModifier.elevation] ?: return modifier
        return modifier.shadow(elevation.dp)
    }
}

/** Blur applies only when the document wrote a radius. */
internal object BlurApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val radius = args.reader()[BlurModifier.radius] ?: return modifier
        return modifier.blur(radius.dp)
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
        if (
            scaleX == null && scaleY == null && alpha == null && rotationX == null &&
            rotationY == null && rotationZ == null && translationX == null &&
            translationY == null
        ) {
            return modifier
        }
        return modifier.graphicsLayer(
            scaleX = scaleX ?: 1f,
            scaleY = scaleY ?: 1f,
            alpha = alpha ?: 1f,
            rotationX = rotationX ?: 0f,
            rotationY = rotationY ?: 0f,
            rotationZ = rotationZ ?: 0f,
            translationX = translationX ?: 0f,
            translationY = translationY ?: 0f,
        )
    }
}
