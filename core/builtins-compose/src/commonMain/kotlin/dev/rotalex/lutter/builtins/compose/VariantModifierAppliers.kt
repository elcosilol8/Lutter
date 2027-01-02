package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clipScrollableContainer
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.captionBarPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeGestures
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.waterfall
import androidx.compose.foundation.layout.waterfallPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsEndWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsStartWidth
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.rotalex.lutter.builtins.AbsoluteOffsetModifier
import dev.rotalex.lutter.builtins.AbsolutePaddingModifier
import dev.rotalex.lutter.builtins.BasicMarqueeModifier
import dev.rotalex.lutter.builtins.ClipScrollableContainerModifier
import dev.rotalex.lutter.builtins.CombinedClickableModifier
import dev.rotalex.lutter.builtins.ConsumeWindowInsetsModifier
import dev.rotalex.lutter.builtins.DropShadowModifier
import dev.rotalex.lutter.builtins.InnerShadowModifier
import dev.rotalex.lutter.builtins.LayoutIdModifier
import dev.rotalex.lutter.builtins.PaddingFromBaselineModifier
import dev.rotalex.lutter.builtins.PaddingFromBaselineSpModifier
import dev.rotalex.lutter.builtins.PointerHoverIconModifier
import dev.rotalex.lutter.builtins.ProgressSemanticsModifier
import dev.rotalex.lutter.builtins.TriStateToggleableModifier
import dev.rotalex.lutter.builtins.VisibleModifier
import dev.rotalex.lutter.builtins.WindowInsetsBottomHeightModifier
import dev.rotalex.lutter.builtins.WindowInsetsEndWidthModifier
import dev.rotalex.lutter.builtins.WindowInsetsPaddingModifier
import dev.rotalex.lutter.builtins.WindowInsetsStartWidthModifier
import dev.rotalex.lutter.builtins.WindowInsetsTopHeightModifier
import dev.rotalex.lutter.runtime.ModifierApplier
import dev.rotalex.lutter.runtime.ResolvedArgs
import dev.rotalex.lutter.runtime.ScopeBag
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.reader
import dev.rotalex.lutter.runtime.toCompose

/** Entry-to-value maps for the shared variant vocabularies. */
internal object VariantMaps {
    fun role(entry: String?): Role? =
        when (entry) {
            "Button" -> Role.Button
            "Checkbox" -> Role.Checkbox
            "Switch" -> Role.Switch
            "RadioButton" -> Role.RadioButton
            "Tab" -> Role.Tab
            "Image" -> Role.Image
            "DropdownList" -> Role.DropdownList
            "ValuePicker" -> Role.ValuePicker
            "Carousel" -> Role.Carousel
            else -> null
        }

    fun orientation(entry: String?): Orientation =
        if (entry == "Horizontal") Orientation.Horizontal else Orientation.Vertical

    @Composable
    fun insets(entry: String?): WindowInsets =
        when (entry) {
            "navigationBars" -> WindowInsets.navigationBars
            "systemBars" -> WindowInsets.systemBars
            "ime" -> WindowInsets.ime
            "displayCutout" -> WindowInsets.displayCutout
            "safeDrawing" -> WindowInsets.safeDrawing
            "safeContent" -> WindowInsets.safeContent
            "safeGestures" -> WindowInsets.safeGestures
            "systemGestures" -> WindowInsets.systemGestures
            "mandatorySystemGestures" -> WindowInsets.mandatorySystemGestures
            "captionBar" -> WindowInsets.captionBar
            "waterfall" -> WindowInsets.waterfall
            "tappableElement" -> WindowInsets.tappableElement
            else -> WindowInsets.statusBars
        }

    fun pointerIcon(entry: String?): PointerIcon =
        when (entry) {
            "Crosshair" -> PointerIcon.Crosshair
            "Text" -> PointerIcon.Text
            "Hand" -> PointerIcon.Hand
            else -> PointerIcon.Default
        }
}

internal object AbsoluteOffsetApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val x = props[AbsoluteOffsetModifier.x]
        val y = props[AbsoluteOffsetModifier.y]
        if (x == null && y == null) return modifier
        return modifier.absoluteOffset(x = (x ?: 0f).dp, y = (y ?: 0f).dp)
    }
}

internal object AbsolutePaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val left = props[AbsolutePaddingModifier.left]
        val top = props[AbsolutePaddingModifier.top]
        val right = props[AbsolutePaddingModifier.right]
        val bottom = props[AbsolutePaddingModifier.bottom]
        if (left == null && top == null && right == null && bottom == null) return modifier
        return modifier.absolutePadding(
            left = (left ?: 0f).dp,
            top = (top ?: 0f).dp,
            right = (right ?: 0f).dp,
            bottom = (bottom ?: 0f).dp,
        )
    }
}

internal object AlignByBaselineApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier =
        when (val handle = scopes.handle) {
            is ScopeHandle.Row -> with(handle.scope) { modifier.alignByBaseline() }
            else -> modifier
        }
}

internal object CaptionBarPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.captionBarPadding()
}

internal object WaterfallPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.waterfallPadding()
}

internal object ClipToBoundsApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.clipToBounds()
}

internal object ClipScrollableContainerApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[ClipScrollableContainerModifier.orientation] ?: return modifier
        return modifier.clipScrollableContainer(VariantMaps.orientation(entry))
    }
}

internal object FocusGroupApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.focusGroup()
}

internal object FocusTargetApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.focusTarget()
}

internal object VisibleApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.visible(args.reader()[VisibleModifier.visible] ?: true)
}

internal object LayoutIdApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val id = args.reader()[LayoutIdModifier.layoutId] ?: return modifier
        return modifier.layoutId(id)
    }
}

internal object MinimumInteractiveComponentSizeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.minimumInteractiveComponentSize()
}

internal object PointerHoverIconApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val icon = props[PointerHoverIconModifier.icon] ?: return modifier
        val override = props[PointerHoverIconModifier.overrideDescendants] ?: false
        return modifier.pointerHoverIcon(VariantMaps.pointerIcon(icon), override)
    }
}

internal object CombinedClickableApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        return modifier.combinedClickable(
            enabled = props[CombinedClickableModifier.enabled] ?: true,
            onClickLabel = props[CombinedClickableModifier.onClickLabel],
            role = VariantMaps.role(props[CombinedClickableModifier.role]),
            onLongClickLabel = props[CombinedClickableModifier.onLongClickLabel],
            onLongClick = {},
            onDoubleClick = {},
            hapticFeedbackEnabled = props[CombinedClickableModifier.hapticFeedbackEnabled] ?: true,
        ) {}
    }
}

internal object TriStateToggleableApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val state = props[TriStateToggleableModifier.state] ?: return modifier
        return modifier.triStateToggleable(
            state = ToggleableStateMaps.of(state),
            enabled = props[TriStateToggleableModifier.enabled] ?: true,
            role = VariantMaps.role(props[TriStateToggleableModifier.role]),
        ) {}
    }
}

internal object DropShadowApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val shape = props[DropShadowModifier.shape]
        val color = props[DropShadowModifier.color]
        val offsetX = props[DropShadowModifier.offsetX]
        val offsetY = props[DropShadowModifier.offsetY]
        val blur = props[DropShadowModifier.blurRadius]
        val spread = props[DropShadowModifier.spread]
        val alpha = props[DropShadowModifier.alpha]
        return modifier.dropShadow(
            shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
            shadow =
                Shadow(
                    radius = (blur ?: 0f).dp,
                    spread = (spread ?: 0f).dp,
                    offset =
                        androidx.compose.ui.unit
                            .DpOffset(x = (offsetX ?: 0f).dp, y = (offsetY ?: 0f).dp),
                    color = color?.toCompose() ?: androidx.compose.ui.graphics.Color.Black,
                    brush = null,
                    alpha = alpha ?: 1f,
                    blendMode = androidx.compose.ui.graphics.BlendMode.SrcOver,
                ),
        )
    }
}

internal object InnerShadowApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val shape = props[InnerShadowModifier.shape]
        val color = props[InnerShadowModifier.color]
        val offsetX = props[InnerShadowModifier.offsetX]
        val offsetY = props[InnerShadowModifier.offsetY]
        val blur = props[InnerShadowModifier.blurRadius]
        val spread = props[InnerShadowModifier.spread]
        val alpha = props[InnerShadowModifier.alpha]
        return modifier.innerShadow(
            shape = shape?.let { ShapeMaps.of(it) } ?: RectangleShape,
            shadow =
                Shadow(
                    radius = (blur ?: 0f).dp,
                    spread = (spread ?: 0f).dp,
                    offset =
                        androidx.compose.ui.unit
                            .DpOffset(x = (offsetX ?: 0f).dp, y = (offsetY ?: 0f).dp),
                    color = color?.toCompose() ?: androidx.compose.ui.graphics.Color.Black,
                    brush = null,
                    alpha = alpha ?: 1f,
                    blendMode = androidx.compose.ui.graphics.BlendMode.SrcOver,
                ),
        )
    }
}

internal object PaddingFromBaselineApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val top = props[PaddingFromBaselineModifier.top]
        val bottom = props[PaddingFromBaselineModifier.bottom]
        if (top == null && bottom == null) return modifier
        return modifier.paddingFromBaseline(
            top = (top ?: 0f).dp,
            bottom = bottom?.dp ?: androidx.compose.ui.unit.Dp.Unspecified,
        )
    }
}

internal object PaddingFromBaselineSpApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val top = props[PaddingFromBaselineSpModifier.top]
        val bottom = props[PaddingFromBaselineSpModifier.bottom]
        if (top == null && bottom == null) return modifier
        return modifier.paddingFromBaseline(
            top = (top ?: 0f).sp,
            bottom = bottom?.sp ?: androidx.compose.ui.unit.TextUnit.Unspecified,
        )
    }
}

internal object ProgressSemanticsApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val value = props[ProgressSemanticsModifier.value] ?: return modifier.progressSemantics()
        val min = props[ProgressSemanticsModifier.rangeMin] ?: 0f
        val max = props[ProgressSemanticsModifier.rangeMax] ?: 1f
        val steps = props[ProgressSemanticsModifier.steps] ?: 0
        return modifier.progressSemantics(value = value, valueRange = min..max, steps = steps)
    }
}

internal object BasicMarqueeApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val mode = props[BasicMarqueeModifier.animationMode]
        return modifier.basicMarquee(
            iterations = props[BasicMarqueeModifier.iterations] ?: Int.MAX_VALUE,
            animationMode =
                if (mode == "WhileFocused") {
                    androidx.compose.foundation.MarqueeAnimationMode.WhileFocused
                } else {
                    androidx.compose.foundation.MarqueeAnimationMode.Immediately
                },
            repeatDelayMillis = props[BasicMarqueeModifier.repeatDelayMillis] ?: 1200,
            initialDelayMillis = props[BasicMarqueeModifier.initialDelayMillis] ?: 0,
            velocity = (props[BasicMarqueeModifier.velocity] ?: 30f).dp,
        )
    }
}

internal object WindowInsetsPaddingApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[WindowInsetsPaddingModifier.insets] ?: return modifier
        return modifier.composed { Modifier.windowInsetsPadding(VariantMaps.insets(entry)) }
    }
}

internal object WindowInsetsTopHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[WindowInsetsTopHeightModifier.insets] ?: return modifier
        return modifier.composed { Modifier.windowInsetsTopHeight(VariantMaps.insets(entry)) }
    }
}

internal object WindowInsetsBottomHeightApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[WindowInsetsBottomHeightModifier.insets] ?: return modifier
        return modifier.composed { Modifier.windowInsetsBottomHeight(VariantMaps.insets(entry)) }
    }
}

internal object WindowInsetsStartWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[WindowInsetsStartWidthModifier.insets] ?: return modifier
        return modifier.composed { Modifier.windowInsetsStartWidth(VariantMaps.insets(entry)) }
    }
}

internal object WindowInsetsEndWidthApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val entry = args.reader()[WindowInsetsEndWidthModifier.insets] ?: return modifier
        return modifier.composed { Modifier.windowInsetsEndWidth(VariantMaps.insets(entry)) }
    }
}

internal object ConsumeWindowInsetsApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val props = args.reader()
        val start = props[ConsumeWindowInsetsModifier.start]
        val top = props[ConsumeWindowInsetsModifier.top]
        val end = props[ConsumeWindowInsetsModifier.end]
        val bottom = props[ConsumeWindowInsetsModifier.bottom]
        if (start != null && top != null && end != null && bottom != null) {
            return modifier.consumeWindowInsets(
                PaddingValues(
                    start = start.dp,
                    top = top.dp,
                    end = end.dp,
                    bottom = bottom.dp,
                ),
            )
        }
        val entry = props[ConsumeWindowInsetsModifier.insets] ?: return modifier
        return modifier.composed { Modifier.consumeWindowInsets(VariantMaps.insets(entry)) }
    }
}
