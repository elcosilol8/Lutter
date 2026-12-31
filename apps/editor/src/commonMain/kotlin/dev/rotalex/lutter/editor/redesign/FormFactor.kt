package dev.rotalex.lutter.editor.redesign

/**
 * Form factors and pane allocation.
 *
 * One structure at different density: desktop and mobile render the same
 * screen spec, the same single alignment and the same primary action. Only
 * pane arrangement and row density change, never the action model. That is
 * the binding design criterion applied to layout.
 */
public enum class RdFormFactor { DESKTOP, MOBILE }

/** Density of rows and controls. */
public enum class RdDensity(
    public val rowHeightDp: Double,
    public val controlHeightDp: Double,
    public val gutterDp: Double,
) {
    COMPACT(32.0, 28.0, 12.0),
    REGULAR(40.0, 34.0, 16.0),
    TOUCH(48.0, 44.0, 16.0),
}

/** How the panes of a screen arrange at a given width. */
public enum class RdPaneArrangement {
    THREE_PANE,
    TWO_PANE,
    SINGLE_PANE_WITH_SHEET,
    SINGLE_PANE,
}

/** A rectangular area in dp. */
public data class RdRect(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
) {
    /** Right edge. */
    val right: Double get() = x + width

    /** Bottom edge. */
    val bottom: Double get() = y + height

    /** Whether the rect has positive area. */
    public fun isUsable(): Boolean = width > 0.0 && height > 0.0

    /** Intersection with [other], or an empty rect when disjoint. */
    public fun intersect(other: RdRect): RdRect {
        val nx = maxOf(x, other.x)
        val ny = maxOf(y, other.y)
        val nr = minOf(right, other.right)
        val nb = minOf(bottom, other.bottom)
        return if (nr <= nx || nb <= ny) {
            RdRect(nx, ny, 0.0, 0.0)
        } else {
            RdRect(nx, ny, nr - nx, nb - ny)
        }
    }

    /** This rect inset by [amount] on every side, clamped at zero size. */
    public fun inset(amount: Double): RdRect =
        RdRect(
            x + amount,
            y + amount,
            maxOf(0.0, width - 2 * amount),
            maxOf(0.0, height - 2 * amount),
        )
}

/** Breakpoints and chrome sizes shared by every redesigned screen. */
public object RdBreakpoints {
    /** Width at or above which the desktop arrangement applies. */
    public const val DESKTOP_MIN_WIDTH_DP: Double = 900.0

    /** Width at or above which three panes fit without crushing the canvas. */
    public const val THREE_PANE_MIN_WIDTH_DP: Double = 1240.0

    /** Minimum canvas width the layout protects before collapsing panes. */
    public const val MIN_CANVAS_WIDTH_DP: Double = 420.0

    /** Left navigation rail width on desktop. */
    public const val RAIL_WIDTH_DP: Double = 56.0

    /** Left navigation rail width on mobile, as a bottom bar height instead. */
    public const val BOTTOM_BAR_HEIGHT_DP: Double = 56.0

    /** Top bar height, both form factors. */
    public const val TOP_BAR_HEIGHT_DP: Double = 48.0

    /** Inspector pane width on desktop. */
    public const val INSPECTOR_WIDTH_DP: Double = 300.0

    /** Outline pane width on desktop. */
    public const val OUTLINE_WIDTH_DP: Double = 260.0

    /** Form factor for a window [widthDp] wide. */
    public fun formFactor(widthDp: Double): RdFormFactor =
        if (widthDp >= DESKTOP_MIN_WIDTH_DP) RdFormFactor.DESKTOP else RdFormFactor.MOBILE

    /** Density for a form factor; touch targets on mobile, compact on desktop. */
    public fun density(formFactor: RdFormFactor): RdDensity =
        if (formFactor == RdFormFactor.MOBILE) RdDensity.TOUCH else RdDensity.COMPACT

    /** Pane arrangement for a window [widthDp] wide. */
    public fun arrangement(widthDp: Double): RdPaneArrangement =
        when {
            widthDp >= THREE_PANE_MIN_WIDTH_DP -> RdPaneArrangement.THREE_PANE
            widthDp >= DESKTOP_MIN_WIDTH_DP -> RdPaneArrangement.TWO_PANE
            widthDp >= 600.0 -> RdPaneArrangement.SINGLE_PANE_WITH_SHEET
            else -> RdPaneArrangement.SINGLE_PANE
        }
}

/** Allocated pane rects for one window size. */
public data class RdPaneLayout(
    val formFactor: RdFormFactor,
    val arrangement: RdPaneArrangement,
    val topBar: RdRect,
    val rail: RdRect?,
    val outline: RdRect?,
    val canvas: RdRect,
    val inspector: RdRect?,
    val bottomBar: RdRect?,
) {
    /** Whether the canvas keeps its protected minimum width. */
    public fun canvasProtected(): Boolean =
        formFactor == RdFormFactor.MOBILE || canvas.width >= RdBreakpoints.MIN_CANVAS_WIDTH_DP
}

/** Pane allocation; the canvas is the flexible pane and never the squeezed one. */
public object RdPaneAllocator {
    /**
     * Allocates panes inside a [widthDp] x [heightDp] window.
     *
     * Desktop: rail, optional outline, canvas, inspector. When the window
     * is too narrow for outline plus inspector plus a protected canvas, the
     * outline collapses first and the inspector becomes the sheet; the
     * primary action stays reachable in the top bar either way.
     */
    public fun allocate(
        widthDp: Double,
        heightDp: Double,
        showOutline: Boolean = true,
    ): RdPaneLayout {
        val factor = RdBreakpoints.formFactor(widthDp)
        val topBar = RdRect(0.0, 0.0, widthDp, RdBreakpoints.TOP_BAR_HEIGHT_DP)
        val bodyY = RdBreakpoints.TOP_BAR_HEIGHT_DP
        val bodyH = maxOf(0.0, heightDp - bodyY)
        if (factor == RdFormFactor.MOBILE) {
            val bottom =
                RdRect(
                    0.0,
                    heightDp - RdBreakpoints.BOTTOM_BAR_HEIGHT_DP,
                    widthDp,
                    RdBreakpoints.BOTTOM_BAR_HEIGHT_DP,
                )
            val canvas = RdRect(0.0, bodyY, widthDp, maxOf(0.0, bodyH - RdBreakpoints.BOTTOM_BAR_HEIGHT_DP))
            return RdPaneLayout(
                factor,
                RdBreakpoints.arrangement(widthDp),
                topBar,
                rail = null,
                outline = null,
                canvas = canvas,
                inspector = null,
                bottomBar = bottom,
            )
        }
        val railW = RdBreakpoints.RAIL_WIDTH_DP
        val inspectorW = RdBreakpoints.INSPECTOR_WIDTH_DP
        val outlineW = if (showOutline) RdBreakpoints.OUTLINE_WIDTH_DP else 0.0
        val fitsOutline = widthDp - railW - outlineW - inspectorW >= RdBreakpoints.MIN_CANVAS_WIDTH_DP
        val usedOutlineW = if (fitsOutline) outlineW else 0.0
        val canvasW = maxOf(0.0, widthDp - railW - usedOutlineW - inspectorW)
        val rail = RdRect(0.0, bodyY, railW, bodyH)
        val outline = if (usedOutlineW > 0.0) RdRect(railW, bodyY, usedOutlineW, bodyH) else null
        val canvas = RdRect(railW + usedOutlineW, bodyY, canvasW, bodyH)
        val inspector = RdRect(railW + usedOutlineW + canvasW, bodyY, inspectorW, bodyH)
        val arrangement = if (usedOutlineW > 0.0) RdPaneArrangement.THREE_PANE else RdPaneArrangement.TWO_PANE
        return RdPaneLayout(factor, arrangement, topBar, rail, outline, canvas, inspector, bottomBar = null)
    }

    /** Sheet height for the mobile inspector, as a fraction of the window. */
    public fun sheetHeightDp(
        heightDp: Double,
        expanded: Boolean,
    ): Double = if (expanded) heightDp * 0.72 else heightDp * 0.42
}
