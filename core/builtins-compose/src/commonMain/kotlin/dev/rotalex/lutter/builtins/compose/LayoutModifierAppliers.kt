package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.rotalex.lutter.builtins.AlignModifier
import dev.rotalex.lutter.builtins.AspectRatioModifier
import dev.rotalex.lutter.builtins.FillMaxHeightModifier
import dev.rotalex.lutter.builtins.FillMaxSizeModifier
import dev.rotalex.lutter.builtins.FillMaxWidthModifier
import dev.rotalex.lutter.builtins.HeightInModifier
import dev.rotalex.lutter.builtins.HeightModifier
import dev.rotalex.lutter.builtins.OffsetModifier
import dev.rotalex.lutter.builtins.PaddingModifier
import dev.rotalex.lutter.builtins.SizeModifier
import dev.rotalex.lutter.builtins.WeightModifier
import dev.rotalex.lutter.builtins.WidthInModifier
import dev.rotalex.lutter.builtins.WidthModifier
import dev.rotalex.lutter.builtins.WrapContentHeightModifier
import dev.rotalex.lutter.builtins.WrapContentSizeModifier
import dev.rotalex.lutter.builtins.WrapContentWidthModifier
import dev.rotalex.lutter.builtins.ZIndexModifier
import dev.rotalex.lutter.runtime.ModifierApplier
import dev.rotalex.lutter.runtime.ResolvedArgs
import dev.rotalex.lutter.runtime.ScopeBag
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.reader

/**
 * The layout appliers, one per spec.
 *
 * An argument the document did not write leaves the modifier untouched rather than applying
 * a zero: a modifier with nothing to say should not sit in the chain at all.
 */
internal object FillMaxSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.fillMaxSize()
}

internal object FillMaxWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.fillMaxWidth()
}

internal object FillMaxHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.fillMaxHeight()
}

internal object PaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val all = props[PaddingModifier.all]
        if (all != null) return modifier.padding(all.dp)
        val horizontal = props[PaddingModifier.horizontal]
        val vertical = props[PaddingModifier.vertical]
        if (horizontal == null && vertical == null) return modifier
        return modifier.padding(horizontal = (horizontal ?: 0f).dp, vertical = (vertical ?: 0f).dp)
    }
}

internal object SizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val width = props[SizeModifier.width] ?: return modifier
        val height = props[SizeModifier.height] ?: return modifier
        return modifier.size(width.dp, height.dp)
    }
}

internal object WidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val width = args.reader()[WidthModifier.value] ?: return modifier
        return modifier.width(width.dp)
    }
}

internal object HeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val height = args.reader()[HeightModifier.value] ?: return modifier
        return modifier.height(height.dp)
    }
}

internal object OffsetApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val x = props[OffsetModifier.x] ?: return modifier
        val y = props[OffsetModifier.y] ?: return modifier
        return modifier.offset(x.dp, y.dp)
    }
}

/**
 * Applies against the row receiver the enclosing `Row` opened; elsewhere it does nothing.
 *
 * A scope the analyzer proved but no renderer opened is the one case that returns untouched:
 * the gate already reported it, and applying against a receiver nobody has would crash.
 */
internal object WeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val share = args.reader()[WeightModifier.weight] ?: return modifier
        return when (val handle = scopes.handle) {
            is ScopeHandle.Row -> with(handle.scope) { modifier.weight(share) }
            is ScopeHandle.SegmentedRow -> with(handle.scope) { modifier.weight(share) }
            else -> modifier
        }
    }
}

/** The entry projects onto whichever axis the open scope aligns. */
internal object AlignApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[AlignModifier.alignment] ?: return modifier
        val handle = scopes.handle

        return when (handle) {
            is ScopeHandle.Row -> with(handle.scope) { modifier.align(AlignmentMaps.vertical(entry)) }
            is ScopeHandle.Column -> with(handle.scope) { modifier.align(AlignmentMaps.horizontal(entry)) }
            is ScopeHandle.Box -> with(handle.scope) { modifier.align(AlignmentMaps.box(entry)) }
            is ScopeHandle.BoxWithConstraints -> with(handle.scope) { modifier.align(AlignmentMaps.box(entry)) }
            is ScopeHandle.SegmentedRow -> with(handle.scope) { modifier.align(AlignmentMaps.vertical(entry)) }
            null -> modifier
        }
    }
}

/** The proportion is applied only when the document wrote one. */
internal object AspectRatioApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val ratio = args.reader()[AspectRatioModifier.ratio] ?: return modifier
        return modifier.aspectRatio(ratio)
    }
}

/** An unwritten bound is no bound, which is what `Dp.Unspecified` and infinity say. */
internal object WidthInApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val min = props[WidthInModifier.min]
        val max = props[WidthInModifier.max]
        if (min == null && max == null) return modifier
        return modifier.widthIn(min = min?.dp ?: Dp.Unspecified, max = max?.dp ?: Dp.Infinity)
    }
}

/** The vertical counterpart of [WidthInApplier]. */
internal object HeightInApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val min = props[HeightInModifier.min]
        val max = props[HeightInModifier.max]
        if (min == null && max == null) return modifier
        return modifier.heightIn(min = min?.dp ?: Dp.Unspecified, max = max?.dp ?: Dp.Infinity)
    }
}

/** Hugging is unconditional: the spec carries no arguments to read. */
internal object WrapContentSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.wrapContentSize()
}

/** The horizontal hug. */
internal object WrapContentWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.wrapContentWidth()
}

/** The vertical hug. */
internal object WrapContentHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.wrapContentHeight()
}

/** Stacking order applies only when written. */
internal object ZIndexApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val order = args.reader()[ZIndexModifier.zIndex] ?: return modifier
        return modifier.zIndex(order)
    }
}
