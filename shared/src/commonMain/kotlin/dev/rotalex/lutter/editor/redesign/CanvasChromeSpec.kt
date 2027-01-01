package dev.rotalex.lutter.editor.redesign

/**
 * Canvas chrome: toolbar, zoom, rulers, selection.
 *
 * The canvas is the one place the design gets out of the way. Chrome is a
 * quiet top strip and a zoom affordance; tools are icon affordances with
 * tooltips, never a row of labelled buttons over the work.
 *
 * Canvas tools, in toolbar order.
 */
public enum class RdCanvasTool(
    public val label: String,
    public val shortcut: String,
) {
    SELECT("Select", "V"),
    FRAME("Frame", "F"),
    TEXT("Text", "T"),
    SHAPE("Shape", "R"),
    IMAGE("Image", "I"),
    HAND("Hand", "H"),
}

/** Zoom state and steps. */
public data class RdZoomState(
    val percent: Int = 100,
) {
    /** Next zoom step up, capped. */
    public fun zoomIn(): RdZoomState = RdZoomState(nextStep(percent, up = true))

    /** Next zoom step down, floored. */
    public fun zoomOut(): RdZoomState = RdZoomState(nextStep(percent, up = false))

    /** Scale factor for rendering. */
    public fun scale(): Double = percent / 100.0

    /** Label for the zoom affordance. */
    public fun label(): String = percent.toString() + "%"

    private fun nextStep(
        current: Int,
        up: Boolean,
    ): Int {
        val steps = listOf(25, 50, 75, 100, 125, 150, 200, 300, 400)
        return if (up) {
            steps.firstOrNull { it > current } ?: steps.last()
        } else {
            steps.lastOrNull { it < current } ?: steps.first()
        }
    }
}

/** Canvas chrome rules. */
public object RdCanvasChrome {
    /** Ruler thickness in dp. */
    public const val RULER_DP: Double = 20.0

    /** Selection handle size in dp; larger on touch. */
    public fun handleSizeDp(formFactor: RdFormFactor): Double = if (formFactor == RdFormFactor.MOBILE) 14.0 else 8.0

    /** Whether rulers show: desktop only, they cost mobile its width. */
    public fun showRulers(formFactor: RdFormFactor): Boolean = formFactor == RdFormFactor.DESKTOP

    /** Grid step in dp at [zoom]; denser grids fade out when zoomed far out. */
    public fun gridStepDp(zoom: RdZoomState): Double =
        when {
            zoom.percent < 50 -> 32.0
            zoom.percent < 150 -> 16.0
            else -> 8.0
        }

    /** Snap threshold in screen dp, constant regardless of zoom. */
    public fun snapThresholdDp(): Double = 6.0

    /** Device frame presets offered above the canvas, as rows in a menu. */
    public val devicePresets: List<String> =
        listOf(
            "Phone 360 x 640",
            "Phone 412 x 915",
            "Tablet 800 x 1280",
            "Desktop 1280 x 800",
            "Desktop 1600 x 900",
        )
}
