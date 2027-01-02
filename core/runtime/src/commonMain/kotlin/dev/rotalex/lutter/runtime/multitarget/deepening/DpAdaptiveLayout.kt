package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * Window width classes following adaptive layout guidance.
 */
public enum class DpWidthClass {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge,
}

/**
 * Window height classes.
 */
public enum class DpHeightClass {
    Compact,
    Medium,
    Expanded,
}

/**
 * Device posture for foldables and multi-window.
 */
public enum class DpPosture {
    Flat,
    HalfOpened,
    Tabletop,
    Book,
    Separating,
}

/**
 * Adaptive layout decisions derived from window size and posture:
 * pane count, navigation pattern, content max width and margins.
 */
public data class DpAdaptiveSpec(
    public val widthClass: DpWidthClass,
    public val heightClass: DpHeightClass,
    public val paneCount: Int,
    public val navigationPattern: String,
    public val contentMaxWidth: Double,
    public val horizontalMargin: Double,
    public val gutter: Double,
)

/**
 * Computes adaptive specs and pane geometry.
 */
public object DpAdaptiveLayout {
    /**
     * Width class for a window width in dp.
     */
    public fun widthClass(width: Double): DpWidthClass =
        when {
            width < 600.0 -> DpWidthClass.Compact
            width < 840.0 -> DpWidthClass.Medium
            width < 1200.0 -> DpWidthClass.Expanded
            width < 1600.0 -> DpWidthClass.Large
            else -> DpWidthClass.ExtraLarge
        }

    /**
     * Height class for a window height in dp.
     */
    public fun heightClass(height: Double): DpHeightClass =
        when {
            height < 480.0 -> DpHeightClass.Compact
            height < 900.0 -> DpHeightClass.Medium
            else -> DpHeightClass.Expanded
        }

    /**
     * Full adaptive spec for a window size.
     */
    public fun spec(
        size: MtSize,
        posture: DpPosture = DpPosture.Flat,
    ): DpAdaptiveSpec {
        val width = widthClass(size.width)
        val panes =
            when {
                posture == DpPosture.Book || posture == DpPosture.Separating -> 2
                width == DpWidthClass.Compact -> 1
                width == DpWidthClass.Medium -> 1
                width == DpWidthClass.Expanded -> 2
                else -> 3
            }
        val navigation =
            when (width) {
                DpWidthClass.Compact -> "bottomBar"
                DpWidthClass.Medium -> "rail"
                else -> "drawer"
            }
        val maxWidth =
            when (width) {
                DpWidthClass.Compact -> size.width
                DpWidthClass.Medium -> 720.0
                DpWidthClass.Expanded -> 1080.0
                DpWidthClass.Large -> 1280.0
                DpWidthClass.ExtraLarge -> 1440.0
            }
        val margin =
            when (width) {
                DpWidthClass.Compact -> 16.0
                DpWidthClass.Medium -> 24.0
                else -> 32.0
            }
        return DpAdaptiveSpec(
            widthClass = width,
            heightClass = heightClass(size.height),
            paneCount = panes,
            navigationPattern = navigation,
            contentMaxWidth = maxWidth,
            horizontalMargin = margin,
            gutter = 24.0,
        )
    }

    /**
     * Pane rects for a list-detail layout: fixed list pane when
     * expanded, full-width single pane when compact (detail overlays
     * according to [detailVisible]).
     */
    public fun listDetailPanes(
        size: MtSize,
        listPaneWidth: Double = 360.0,
        detailVisible: Boolean = false,
    ): Pair<MtRect, MtRect?> {
        val spec = spec(size)
        if (spec.paneCount < 2) {
            val full = MtRect.fromOffsetSize(MtOffset.Zero, size)
            return if (detailVisible) full to full else full to null
        }
        val list = MtRect(0.0, 0.0, listPaneWidth, size.height)
        val detail = MtRect(listPaneWidth, 0.0, size.width, size.height)
        return list to detail
    }

    /**
     * Supporting-pane layout: main content plus a side pane taking
     * [supportFraction] when expanded, stacked below when compact.
     */
    public fun supportingPanes(
        size: MtSize,
        supportFraction: Double = 0.35,
    ): Pair<MtRect, MtRect> {
        val spec = spec(size)
        return if (spec.paneCount >= 2) {
            val supportWidth = size.width * supportFraction
            MtRect(0.0, 0.0, size.width - supportWidth, size.height) to
                MtRect(size.width - supportWidth, 0.0, size.width, size.height)
        } else {
            val mainHeight = size.height * (1.0 - supportFraction)
            MtRect(0.0, 0.0, size.width, mainHeight) to
                MtRect(0.0, mainHeight, size.width, size.height)
        }
    }

    /**
     * Centered content rect honoring max width and margins.
     */
    public fun contentRect(size: MtSize): MtRect {
        val spec = spec(size)
        val width =
            minOf(size.width - spec.horizontalMargin * 2.0, spec.contentMaxWidth)
                .coerceAtLeast(0.0)
        val left = (size.width - width) / 2.0
        return MtRect(left, 0.0, left + width, size.height)
    }

    /**
     * Grid column count for cards of at least [minCardWidth].
     */
    public fun gridColumns(
        size: MtSize,
        minCardWidth: Double = 180.0,
    ): Int {
        val spec = spec(size)
        val available = size.width - spec.horizontalMargin * 2.0
        return maxOf(1, ((available + spec.gutter) / (minCardWidth + spec.gutter)).toInt())
    }
}

/**
 * Density conversion between dp, px and sp with font scaling.
 */
public data class DpDensity(
    public val density: Double = 1.0,
    public val fontScale: Double = 1.0,
) {
    /**
     * dp to px, rounded.
     */
    public fun dpToPx(dp: Double): Int = kotlin.math.round(dp * density).toInt()

    /**
     * px to dp.
     */
    public fun pxToDp(px: Int): Double = px / density

    /**
     * sp to px including font scale.
     */
    public fun spToPx(sp: Double): Int = kotlin.math.round(sp * density * fontScale).toInt()

    /**
     * Hairline thickness in dp (one physical pixel).
     */
    public val hairlineDp: Double get() = 1.0 / density

    /**
     * Snaps a dp value to the physical pixel grid.
     */
    public fun snapToPixel(dp: Double): Double = dpToPx(dp) / density

    public companion object {
        /**
         * Standard density buckets by dpi.
         */
        public fun fromDpi(
            dpi: Int,
            fontScale: Double = 1.0,
        ): DpDensity = DpDensity(dpi / 160.0, fontScale)
    }
}

/**
 * Motion preference resolution: combines system reduced-motion,
 * battery saver and in-app settings into effective durations.
 */
public object DpMotionPreferences {
    /**
     * Effective duration given preferences. Reduced motion keeps a
     * short fade instead of full movement when [allowFade] holds.
     */
    public fun effectiveDuration(
        requestedMs: Long,
        reducedMotion: Boolean,
        batterySaver: Boolean = false,
        allowFade: Boolean = true,
    ): Long =
        when {
            reducedMotion && allowFade -> minOf(requestedMs, 80L)
            reducedMotion -> 0L
            batterySaver -> requestedMs / 2
            else -> requestedMs
        }

    /**
     * Whether parallax/large movement should be disabled.
     */
    public fun disableParallax(reducedMotion: Boolean): Boolean = reducedMotion

    /**
     * Stagger delay scaled by preference.
     */
    public fun effectiveStagger(
        staggerMs: Long,
        reducedMotion: Boolean,
    ): Long = if (reducedMotion) 0L else staggerMs
}
