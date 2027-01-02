package dev.rotalex.lutter.builtins.compose

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.mandatorySystemGesturesPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredSizeIn
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.safeGesturesPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.systemGesturesPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.rotalex.lutter.builtins.AlignModifier
import dev.rotalex.lutter.builtins.AspectRatioModifier
import dev.rotalex.lutter.builtins.DefaultMinSizeModifier
import dev.rotalex.lutter.builtins.FillMaxHeightModifier
import dev.rotalex.lutter.builtins.FillMaxSizeModifier
import dev.rotalex.lutter.builtins.FillMaxWidthModifier
import dev.rotalex.lutter.builtins.HeightInModifier
import dev.rotalex.lutter.builtins.HeightModifier
import dev.rotalex.lutter.builtins.OffsetModifier
import dev.rotalex.lutter.builtins.PaddingModifier
import dev.rotalex.lutter.builtins.RequiredHeightInModifier
import dev.rotalex.lutter.builtins.RequiredHeightModifier
import dev.rotalex.lutter.builtins.RequiredSizeInModifier
import dev.rotalex.lutter.builtins.RequiredSizeModifier
import dev.rotalex.lutter.builtins.RequiredWidthInModifier
import dev.rotalex.lutter.builtins.RequiredWidthModifier
import dev.rotalex.lutter.builtins.SizeInModifier
import dev.rotalex.lutter.builtins.SizeModifier
import dev.rotalex.lutter.builtins.WeightModifier
import dev.rotalex.lutter.builtins.WidthInModifier
import dev.rotalex.lutter.builtins.WidthModifier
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
    ): Modifier = modifier.fillMaxSize(args.reader()[FillMaxSizeModifier.fraction] ?: 1f)
}

internal object FillMaxWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.fillMaxWidth(args.reader()[FillMaxWidthModifier.fraction] ?: 1f)
}

internal object FillMaxHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.fillMaxHeight(args.reader()[FillMaxHeightModifier.fraction] ?: 1f)
}

internal object PaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val start = props[PaddingModifier.start]
        val top = props[PaddingModifier.top]
        val end = props[PaddingModifier.end]
        val bottom = props[PaddingModifier.bottom]
        if (start != null && top != null && end != null && bottom != null) {
            return if (props[PaddingModifier.asPaddingValues] == true) {
                modifier.padding(
                    PaddingValues(
                        start = start.dp,
                        top = top.dp,
                        end = end.dp,
                        bottom = bottom.dp,
                    ),
                )
            } else {
                modifier.padding(
                    start = start.dp,
                    top = top.dp,
                    end = end.dp,
                    bottom = bottom.dp,
                )
            }
        }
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
        val width = props[SizeModifier.width]
        val height = props[SizeModifier.height]
        if (width != null && height != null) {
            return if (props[SizeModifier.asDpSize] == true) {
                modifier.size(DpSize(width.dp, height.dp))
            } else {
                modifier.size(width.dp, height.dp)
            }
        }
        val size = props[SizeModifier.size] ?: return modifier
        return modifier.size(size.dp)
    }
}

internal object WidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val intrinsic = props[WidthModifier.intrinsicSize]
        if (intrinsic != null) {
            return modifier.width(
                if (intrinsic == "Max") IntrinsicSize.Max else IntrinsicSize.Min,
            )
        }
        val width = props[WidthModifier.value] ?: return modifier
        return modifier.width(width.dp)
    }
}

internal object HeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val intrinsic = props[HeightModifier.intrinsicSize]
        if (intrinsic != null) {
            return modifier.height(
                if (intrinsic == "Max") IntrinsicSize.Max else IntrinsicSize.Min,
            )
        }
        val height = props[HeightModifier.value] ?: return modifier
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
        val props = args.reader()
        val share = props[WeightModifier.weight] ?: return modifier
        val fill = props[WeightModifier.fill] ?: true
        return when (val handle = scopes.handle) {
            is ScopeHandle.Row -> with(handle.scope) { modifier.weight(share, fill) }
            is ScopeHandle.Column -> with(handle.scope) { modifier.weight(share, fill) }
            is ScopeHandle.SegmentedRow -> with(handle.scope) { modifier.weight(share, fill) }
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
        val props = args.reader()
        val ratio = props[AspectRatioModifier.ratio] ?: return modifier
        val matchHeight = props[AspectRatioModifier.matchHeightConstraintsFirst] ?: false
        return modifier.aspectRatio(ratio, matchHeight)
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
    ): Modifier {
        val props = args.reader()
        val align = props[dev.rotalex.lutter.builtins.WrapContentSizeModifier.align]
        val unbounded = props[dev.rotalex.lutter.builtins.WrapContentSizeModifier.unbounded] ?: false
        return modifier.wrapContentSize(
            align = align?.let { AlignmentMaps.box(it) } ?: androidx.compose.ui.Alignment.Center,
            unbounded = unbounded,
        )
    }
}

/** The horizontal hug. */
internal object WrapContentWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val align = props[dev.rotalex.lutter.builtins.WrapContentWidthModifier.align]
        val unbounded =
            props[dev.rotalex.lutter.builtins.WrapContentWidthModifier.unbounded] ?: false
        return modifier.wrapContentWidth(
            align =
                when (align) {
                    "Start" -> androidx.compose.ui.Alignment.Start
                    "End" -> androidx.compose.ui.Alignment.End
                    else -> androidx.compose.ui.Alignment.CenterHorizontally
                },
            unbounded = unbounded,
        )
    }
}

/** The vertical hug. */
internal object WrapContentHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val align = props[dev.rotalex.lutter.builtins.WrapContentHeightModifier.align]
        val unbounded =
            props[dev.rotalex.lutter.builtins.WrapContentHeightModifier.unbounded] ?: false
        return modifier.wrapContentHeight(
            align =
                when (align) {
                    "Top" -> androidx.compose.ui.Alignment.Top
                    "Bottom" -> androidx.compose.ui.Alignment.Bottom
                    else -> androidx.compose.ui.Alignment.CenterVertically
                },
            unbounded = unbounded,
        )
    }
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

/** An exact width applies only when written; the parent's offer does not shrink it. */
internal object RequiredWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val intrinsic = props[RequiredWidthModifier.intrinsicSize]
        if (intrinsic != null) {
            return modifier.requiredWidth(
                if (intrinsic == "Max") IntrinsicSize.Max else IntrinsicSize.Min,
            )
        }
        val width = props[RequiredWidthModifier.width] ?: return modifier
        return modifier.requiredWidth(width.dp)
    }
}

/** The vertical counterpart of [RequiredWidthApplier]. */
internal object RequiredHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val intrinsic = props[RequiredHeightModifier.intrinsicSize]
        if (intrinsic != null) {
            return modifier.requiredHeight(
                if (intrinsic == "Max") IntrinsicSize.Max else IntrinsicSize.Min,
            )
        }
        val height = props[RequiredHeightModifier.height] ?: return modifier
        return modifier.requiredHeight(height.dp)
    }
}

/** Both axes are required by the spec, so a missing one leaves the modifier untouched. */
internal object RequiredSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val width = props[RequiredSizeModifier.width]
        val height = props[RequiredSizeModifier.height]
        if (width != null && height != null) {
            return if (props[RequiredSizeModifier.asDpSize] == true) {
                modifier.requiredSize(DpSize(width.dp, height.dp))
            } else {
                modifier.requiredSize(width.dp, height.dp)
            }
        }
        val size = props[RequiredSizeModifier.size] ?: return modifier
        return modifier.requiredSize(size.dp)
    }
}

/** An unwritten bound is no bound, which is what `Dp.Unspecified` and infinity say. */
internal object SizeInApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val minWidth = props[SizeInModifier.minWidth]
        val maxWidth = props[SizeInModifier.maxWidth]
        val minHeight = props[SizeInModifier.minHeight]
        val maxHeight = props[SizeInModifier.maxHeight]
        if (minWidth == null && maxWidth == null && minHeight == null && maxHeight == null) {
            return modifier
        }
        return modifier.sizeIn(
            minWidth = minWidth?.dp ?: Dp.Unspecified,
            maxWidth = maxWidth?.dp ?: Dp.Infinity,
            minHeight = minHeight?.dp ?: Dp.Unspecified,
            maxHeight = maxHeight?.dp ?: Dp.Infinity,
        )
    }
}

/** An unwritten floor is no floor, which is what `Dp.Unspecified` says. */
internal object DefaultMinSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val minWidth = props[DefaultMinSizeModifier.minWidth]
        val minHeight = props[DefaultMinSizeModifier.minHeight]
        if (minWidth == null && minHeight == null) return modifier
        return modifier.defaultMinSize(
            minWidth = minWidth?.dp ?: Dp.Unspecified,
            minHeight = minHeight?.dp ?: Dp.Unspecified,
        )
    }
}

/**
 * Applies against the box receiver the enclosing `Box` opened; elsewhere it does nothing.
 *
 * The same scope rule [WeightApplier] follows: a scope the analyzer proved but no renderer
 * opened returns the modifier untouched rather than crashing on a receiver nobody has.
 */
internal object MatchParentSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier =
        when (val handle = scopes.handle) {
            is ScopeHandle.Box -> with(handle.scope) { modifier.matchParentSize() }
            else -> modifier
        }
}

/** The status-bar inset is unconditional: the spec carries no arguments to read. */
internal object StatusBarsPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.statusBarsPadding()
}

/** The navigation-bar inset, unconditional like [StatusBarsPaddingApplier]. */
internal object NavigationBarsPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.navigationBarsPadding()
}

/** The keyboard inset, unconditional like [StatusBarsPaddingApplier]. */
internal object ImePaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.imePadding()
}

/** Both system-bar insets, unconditional like [StatusBarsPaddingApplier]. */
internal object SystemBarsPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.systemBarsPadding()
}

/** Every safe-drawing inset, unconditional like [StatusBarsPaddingApplier]. */
internal object SafeDrawingPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.safeDrawingPadding()
}

/** Size animation is unconditional: the spec carries no arguments to read. */
internal object AnimateContentSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val align =
            args.reader()[dev.rotalex.lutter.builtins.AnimateContentSizeModifier.alignment]
        return if (align == null) {
            modifier.animateContentSize()
        } else {
            modifier.animateContentSize(alignment = AlignmentMaps.box(align))
        }
    }
}

/** An unwritten bound is no bound, as [SizeInApplier] reads; the parent's offer is ignored. */
internal object RequiredWidthInApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val min = props[RequiredWidthInModifier.min]
        val max = props[RequiredWidthInModifier.max]
        if (min == null && max == null) return modifier
        return modifier.requiredWidthIn(
            min = min?.dp ?: Dp.Unspecified,
            max = max?.dp ?: Dp.Infinity,
        )
    }
}

/** The vertical counterpart of [RequiredWidthInApplier]. */
internal object RequiredHeightInApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val min = props[RequiredHeightInModifier.min]
        val max = props[RequiredHeightInModifier.max]
        if (min == null && max == null) return modifier
        return modifier.requiredHeightIn(
            min = min?.dp ?: Dp.Unspecified,
            max = max?.dp ?: Dp.Infinity,
        )
    }
}

/** Four bounds, unwritten ones unbounded, the parent's offer ignored on both axes. */
internal object RequiredSizeInApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val minWidth = props[RequiredSizeInModifier.minWidth]
        val maxWidth = props[RequiredSizeInModifier.maxWidth]
        val minHeight = props[RequiredSizeInModifier.minHeight]
        val maxHeight = props[RequiredSizeInModifier.maxHeight]
        if (minWidth == null && maxWidth == null && minHeight == null && maxHeight == null) {
            return modifier
        }
        return modifier.requiredSizeIn(
            minWidth = minWidth?.dp ?: Dp.Unspecified,
            maxWidth = maxWidth?.dp ?: Dp.Infinity,
            minHeight = minHeight?.dp ?: Dp.Unspecified,
            maxHeight = maxHeight?.dp ?: Dp.Infinity,
        )
    }
}

/** The cutout inset is unconditional: the spec carries no arguments to read. */
internal object DisplayCutoutPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.displayCutoutPadding()
}

/** Every safe-content inset, unconditional like [DisplayCutoutPaddingApplier]. */
internal object SafeContentPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.safeContentPadding()
}

/** The safe gesture insets, unconditional like [DisplayCutoutPaddingApplier]. */
internal object SafeGesturesPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.safeGesturesPadding()
}

/** The system gesture insets, unconditional like [DisplayCutoutPaddingApplier]. */
internal object SystemGesturesPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.systemGesturesPadding()
}

/** The mandatory gesture insets, unconditional like [DisplayCutoutPaddingApplier]. */
internal object MandatorySystemGesturesPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.mandatorySystemGesturesPadding()
}
