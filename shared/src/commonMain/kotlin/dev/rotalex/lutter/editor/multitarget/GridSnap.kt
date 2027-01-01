package dev.rotalex.lutter.editor.multitarget

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/** Grid style drawn on the canvas. */
public enum class MtGridStyle { DOTS, LINES, NONE }

/**
 * Grid configuration (pending idea 9): spacing, subdivision, visibility
 * and whether dragging snaps to it. Spacing is in canvas units and adapts
 * its drawn density to zoom so lines never merge into noise.
 */
public data class MtGridConfig(
    val spacing: Double = 8.0,
    val subdivisions: Int = 1,
    val style: MtGridStyle = MtGridStyle.DOTS,
    val snapEnabled: Boolean = true,
    val showRulers: Boolean = true,
    val originX: Double = 0.0,
    val originY: Double = 0.0,
) {
    init {
        require(spacing > 0.0) { "grid spacing must be positive" }
        require(subdivisions >= 1) { "subdivisions must be at least 1" }
    }

    val minorSpacing: Double get() = spacing / subdivisions

    /**
     * Effective drawn spacing at [scale]: multiplies spacing by powers of
     * two until lines are at least [minScreenGap] pixels apart, and divides
     * when zoomed far in so detail appears.
     */
    public fun drawnSpacing(
        scale: Double,
        minScreenGap: Double = 12.0,
    ): Double {
        var drawn = minorSpacing
        while (drawn * scale < minScreenGap) drawn *= 2.0
        while (drawn * scale > minScreenGap * 8.0 && drawn / 2.0 >= minorSpacing) {
            drawn /= 2.0
        }
        return drawn
    }

    /** Grid line positions along one axis covering [from] to [to]. */
    public fun lines(
        from: Double,
        to: Double,
        scale: Double,
        origin: Double,
    ): List<Double> {
        val step = drawnSpacing(scale)
        val first = origin + floor((from - origin) / step) * step
        val result = mutableListOf<Double>()
        var value = first
        var guard = 0
        while (value <= to && guard < MAX_LINES) {
            result.add(value)
            value += step
            guard++
        }
        return result
    }

    public fun verticalLines(
        visible: MtRect,
        scale: Double,
    ): List<Double> = lines(visible.left, visible.right, scale, originX)

    public fun horizontalLines(
        visible: MtRect,
        scale: Double,
    ): List<Double> = lines(visible.top, visible.bottom, scale, originY)

    /** Snaps one coordinate to the minor grid when snapping is enabled. */
    public fun snap(
        value: Double,
        origin: Double,
    ): Double = if (!snapEnabled) value else origin + mtSnapValue(value - origin, minorSpacing)

    public fun snapPoint(point: MtPoint): MtPoint = MtPoint(snap(point.x, originX), snap(point.y, originY))

    public fun snapRect(rect: MtRect): MtRect {
        if (!snapEnabled) return rect
        val left = snap(rect.left, originX)
        val top = snap(rect.top, originY)
        val right = snap(rect.right, originX)
        val bottom = snap(rect.bottom, originY)
        return MtRect(left, top, max(0.0, right - left), max(0.0, bottom - top))
    }

    public companion object {
        public const val MAX_LINES: Int = 400
        public val DEFAULT: MtGridConfig = MtGridConfig()
        public val PRESETS: List<Double> = listOf(4.0, 8.0, 10.0, 16.0, 20.0, 24.0, 32.0)
    }
}

/** One ruler tick: canvas position, screen position and optional label. */
public data class MtRulerTick(
    val canvasValue: Double,
    val screenPosition: Double,
    val major: Boolean,
    val label: String,
)

/**
 * Ruler tick generation with adaptive intervals (pending idea 9).
 *
 * Chooses a 1-2-5 interval so major ticks land roughly every 80 screen
 * pixels at any zoom, with four minor ticks between majors.
 */
public object MtRuler {
    private val INTERVALS: List<Double> =
        listOf(
            0.5,
            1.0,
            2.0,
            5.0,
            10.0,
            20.0,
            25.0,
            50.0,
            100.0,
            200.0,
            250.0,
            500.0,
            1000.0,
        )

    /** Major tick interval in canvas units for [scale]. */
    public fun majorInterval(
        scale: Double,
        targetScreenGap: Double = 80.0,
    ): Double {
        val ideal = targetScreenGap / scale
        return INTERVALS.firstOrNull { it >= ideal } ?: INTERVALS.last()
    }

    /**
     * Ticks along one axis. [offset] is the viewport offset for that axis,
     * [viewLength] the ruler length in screen pixels.
     */
    public fun ticks(
        scale: Double,
        offset: Double,
        viewLength: Double,
    ): List<MtRulerTick> {
        val major = majorInterval(scale)
        val minor = major / 5.0
        val canvasStart = -offset / scale
        val canvasEnd = (viewLength - offset) / scale
        val first = floor(canvasStart / minor) * minor
        val result = mutableListOf<MtRulerTick>()
        var value = first
        var guard = 0
        while (value <= canvasEnd && guard < 2000) {
            val ratio = value / major
            val isMajor = abs(ratio - round(ratio)) < 0.001
            result.add(
                MtRulerTick(
                    canvasValue = value,
                    screenPosition = value * scale + offset,
                    major = isMajor,
                    label = if (isMajor) mtFormatNumber(value) else "",
                ),
            )
            value += minor
            guard++
        }
        return result
    }

    /** Screen position of the origin marker on a ruler. */
    public fun originScreenPosition(offset: Double): Double = offset
}

/** A user guide line dragged from a ruler. */
public data class MtGuide(
    val id: String,
    val axis: MtAxis,
    val position: Double,
    val locked: Boolean = false,
) {
    /** Snapping line this guide contributes. */
    public fun toSnapLine(): MtSnapLine =
        MtSnapLine(
            axis = axis,
            position = position,
            kind = MtSnapKind.GUIDE,
            sourceId = id,
        )
}

/** Collection of guides with add, move and remove transitions. */
public data class MtGuideSet(
    val guides: List<MtGuide> = emptyList(),
) {
    public fun add(guide: MtGuide): MtGuideSet =
        if (guides.any { it.id == guide.id }) this else copy(guides = guides + guide)

    public fun remove(id: String): MtGuideSet = copy(guides = guides.filter { it.id != id })

    public fun move(
        id: String,
        newPosition: Double,
    ): MtGuideSet =
        copy(
            guides =
                guides.map {
                    if (it.id == id && !it.locked) it.copy(position = newPosition) else it
                },
        )

    public fun toggleLock(id: String): MtGuideSet =
        copy(
            guides = guides.map { if (it.id == id) it.copy(locked = !it.locked) else it },
        )

    public fun clear(axis: MtAxis? = null): MtGuideSet =
        if (axis == null) MtGuideSet() else copy(guides = guides.filter { it.axis != axis })

    public fun ofAxis(axis: MtAxis): List<MtGuide> = guides.filter { it.axis == axis }

    /** Guide nearest to [position] on [axis] within [tolerance], for grabbing. */
    public fun nearest(
        axis: MtAxis,
        position: Double,
        tolerance: Double,
    ): MtGuide? =
        ofAxis(axis)
            .filter { abs(it.position - position) <= tolerance }
            .minByOrNull { abs(it.position - position) }

    public fun snapLines(): List<MtSnapLine> = guides.map { it.toSnapLine() }
}

/** What a snap line represents, in priority order for equal distances. */
public enum class MtSnapKind(
    public val priority: Int,
) {
    GUIDE(0),
    EDGE(1),
    CENTER(2),
    SPACING(3),
    GRID(4),
    CANVAS_EDGE(5),
}

/**
 * One candidate snap line. For a vertical line, [position] is an x
 * coordinate; [extentStart] and [extentEnd] bound the drawn indicator.
 */
public data class MtSnapLine(
    val axis: MtAxis,
    val position: Double,
    val kind: MtSnapKind,
    val sourceId: String = "",
    val extentStart: Double = Double.NEGATIVE_INFINITY,
    val extentEnd: Double = Double.POSITIVE_INFINITY,
)

/** A snap that was applied while dragging, for drawing the indicator. */
public data class MtAppliedSnap(
    val line: MtSnapLine,
    val snappedEdge: String,
    val delta: Double,
)

/** Result of snapping a dragged rect: adjusted rect plus applied snaps. */
public data class MtSnapResult(
    val rect: MtRect,
    val snaps: List<MtAppliedSnap>,
) {
    val snappedX: Boolean get() = snaps.any { it.line.axis == MtAxis.VERTICAL }
    val snappedY: Boolean get() = snaps.any { it.line.axis == MtAxis.HORIZONTAL }
    val didSnap: Boolean get() = snaps.isNotEmpty()
}

/**
 * Snap engine (pending idea 9).
 *
 * While dragging, the moving rect left, center and right (and top, center,
 * bottom) are matched against guide, sibling edge, sibling center, equal
 * spacing, grid and canvas lines within a screen-space threshold converted
 * to canvas units, so snapping feels constant at every zoom.
 */
public object MtSnapEngine {
    /** Default snap threshold in screen pixels. */
    public const val DEFAULT_THRESHOLD_SCREEN: Double = 6.0

    /** Builds snap lines from sibling rects: edges and centers. */
    public fun linesFromRects(rects: List<Pair<String, MtRect>>): List<MtSnapLine> {
        val lines = mutableListOf<MtSnapLine>()
        for ((id, rect) in rects) {
            lines.add(MtSnapLine(MtAxis.VERTICAL, rect.left, MtSnapKind.EDGE, id, rect.top, rect.bottom))
            lines.add(MtSnapLine(MtAxis.VERTICAL, rect.right, MtSnapKind.EDGE, id, rect.top, rect.bottom))
            lines.add(MtSnapLine(MtAxis.VERTICAL, rect.centerX, MtSnapKind.CENTER, id, rect.top, rect.bottom))
            lines.add(MtSnapLine(MtAxis.HORIZONTAL, rect.top, MtSnapKind.EDGE, id, rect.left, rect.right))
            lines.add(MtSnapLine(MtAxis.HORIZONTAL, rect.bottom, MtSnapKind.EDGE, id, rect.left, rect.right))
            lines.add(MtSnapLine(MtAxis.HORIZONTAL, rect.centerY, MtSnapKind.CENTER, id, rect.left, rect.right))
        }
        return lines
    }

    /** Canvas boundary and center lines. */
    public fun canvasLines(canvas: MtRect): List<MtSnapLine> =
        listOf(
            MtSnapLine(MtAxis.VERTICAL, canvas.left, MtSnapKind.CANVAS_EDGE, "canvas"),
            MtSnapLine(MtAxis.VERTICAL, canvas.right, MtSnapKind.CANVAS_EDGE, "canvas"),
            MtSnapLine(MtAxis.VERTICAL, canvas.centerX, MtSnapKind.CENTER, "canvas"),
            MtSnapLine(MtAxis.HORIZONTAL, canvas.top, MtSnapKind.CANVAS_EDGE, "canvas"),
            MtSnapLine(MtAxis.HORIZONTAL, canvas.bottom, MtSnapKind.CANVAS_EDGE, "canvas"),
            MtSnapLine(MtAxis.HORIZONTAL, canvas.centerY, MtSnapKind.CENTER, "canvas"),
        )

    /**
     * Equal-spacing lines: positions where the moving rect would sit with
     * the same gap as an existing sibling pair. For each sibling, the gaps
     * to its neighbours generate candidate positions on both sides.
     */
    public fun spacingLines(
        moving: MtRect,
        siblings: List<MtRect>,
    ): List<MtSnapLine> {
        val lines = mutableListOf<MtSnapLine>()
        val sortedX = siblings.sortedBy { it.left }
        for (i in 0 until sortedX.size - 1) {
            val gap = sortedX[i + 1].left - sortedX[i].right
            if (gap <= 0.0) continue
            val afterLast = sortedX.last().right + gap
            lines.add(MtSnapLine(MtAxis.VERTICAL, afterLast, MtSnapKind.SPACING, "spacing"))
            lines.add(
                MtSnapLine(
                    MtAxis.VERTICAL,
                    afterLast + moving.width,
                    MtSnapKind.SPACING,
                    "spacing",
                ),
            )
            val beforeFirst = sortedX.first().left - gap - moving.width
            lines.add(MtSnapLine(MtAxis.VERTICAL, beforeFirst, MtSnapKind.SPACING, "spacing"))
            lines.add(
                MtSnapLine(
                    MtAxis.VERTICAL,
                    beforeFirst + moving.width,
                    MtSnapKind.SPACING,
                    "spacing",
                ),
            )
        }
        val sortedY = siblings.sortedBy { it.top }
        for (i in 0 until sortedY.size - 1) {
            val gap = sortedY[i + 1].top - sortedY[i].bottom
            if (gap <= 0.0) continue
            val afterLast = sortedY.last().bottom + gap
            lines.add(MtSnapLine(MtAxis.HORIZONTAL, afterLast, MtSnapKind.SPACING, "spacing"))
            lines.add(
                MtSnapLine(
                    MtAxis.HORIZONTAL,
                    afterLast + moving.height,
                    MtSnapKind.SPACING,
                    "spacing",
                ),
            )
            val beforeFirst = sortedY.first().top - gap - moving.height
            lines.add(MtSnapLine(MtAxis.HORIZONTAL, beforeFirst, MtSnapKind.SPACING, "spacing"))
            lines.add(
                MtSnapLine(
                    MtAxis.HORIZONTAL,
                    beforeFirst + moving.height,
                    MtSnapKind.SPACING,
                    "spacing",
                ),
            )
        }
        return lines
    }

    /**
     * Snaps [moving] against [lines] and the grid. The closest match per
     * axis within [thresholdCanvas] wins; ties go to the higher priority
     * kind. Returns the adjusted rect and the snaps to draw.
     */
    public fun snapRect(
        moving: MtRect,
        lines: List<MtSnapLine>,
        grid: MtGridConfig?,
        thresholdCanvas: Double,
    ): MtSnapResult {
        val xEdges =
            listOf(
                "left" to moving.left,
                "centerX" to moving.centerX,
                "right" to moving.right,
            )
        val yEdges =
            listOf(
                "top" to moving.top,
                "centerY" to moving.centerY,
                "bottom" to moving.bottom,
            )
        val bestX = bestSnap(xEdges, lines.filter { it.axis == MtAxis.VERTICAL }, thresholdCanvas)
        val bestY = bestSnap(yEdges, lines.filter { it.axis == MtAxis.HORIZONTAL }, thresholdCanvas)
        var dx = bestX?.delta ?: 0.0
        var dy = bestY?.delta ?: 0.0
        val snaps = mutableListOf<MtAppliedSnap>()
        if (bestX != null) snaps.add(bestX)
        if (bestY != null) snaps.add(bestY)
        if (grid != null && grid.snapEnabled) {
            if (bestX == null) {
                val snappedLeft = grid.snap(moving.left, grid.originX)
                if (abs(snappedLeft - moving.left) <= thresholdCanvas) {
                    dx = snappedLeft - moving.left
                    snaps.add(
                        MtAppliedSnap(
                            MtSnapLine(MtAxis.VERTICAL, snappedLeft, MtSnapKind.GRID, "grid"),
                            "left",
                            dx,
                        ),
                    )
                }
            }
            if (bestY == null) {
                val snappedTop = grid.snap(moving.top, grid.originY)
                if (abs(snappedTop - moving.top) <= thresholdCanvas) {
                    dy = snappedTop - moving.top
                    snaps.add(
                        MtAppliedSnap(
                            MtSnapLine(MtAxis.HORIZONTAL, snappedTop, MtSnapKind.GRID, "grid"),
                            "top",
                            dy,
                        ),
                    )
                }
            }
        }
        return MtSnapResult(moving.translate(dx, dy), snaps)
    }

    private fun bestSnap(
        edges: List<Pair<String, Double>>,
        lines: List<MtSnapLine>,
        threshold: Double,
    ): MtAppliedSnap? {
        var best: MtAppliedSnap? = null
        for ((edgeName, edgeValue) in edges) {
            for (line in lines) {
                val delta = line.position - edgeValue
                if (abs(delta) > threshold) continue
                val candidate = MtAppliedSnap(line, edgeName, delta)
                val current = best
                if (current == null ||
                    abs(delta) < abs(current.delta) - 0.0001 ||
                    (
                        abs(abs(delta) - abs(current.delta)) <= 0.0001 &&
                            line.kind.priority < current.line.kind.priority
                    )
                ) {
                    best = candidate
                }
            }
        }
        return best
    }

    /**
     * Snaps a single dragged edge (resize) to lines on its axis, returning
     * the snapped coordinate and the applied snap if any.
     */
    public fun snapEdge(
        value: Double,
        axis: MtAxis,
        lines: List<MtSnapLine>,
        grid: MtGridConfig?,
        thresholdCanvas: Double,
    ): Pair<Double, MtAppliedSnap?> {
        val edgeName = if (axis == MtAxis.VERTICAL) "edgeX" else "edgeY"
        val best =
            bestSnap(
                listOf(edgeName to value),
                lines.filter { it.axis == axis },
                thresholdCanvas,
            )
        if (best != null) return (value + best.delta) to best
        if (grid != null && grid.snapEnabled) {
            val origin = if (axis == MtAxis.VERTICAL) grid.originX else grid.originY
            val snapped = grid.snap(value, origin)
            if (abs(snapped - value) <= thresholdCanvas) {
                return snapped to
                    MtAppliedSnap(
                        MtSnapLine(axis, snapped, MtSnapKind.GRID, "grid"),
                        edgeName,
                        snapped - value,
                    )
            }
        }
        return value to null
    }

    /** Threshold in canvas units for a screen threshold at [scale]. */
    public fun thresholdForScale(
        scale: Double,
        screenThreshold: Double = DEFAULT_THRESHOLD_SCREEN,
    ): Double = screenThreshold / scale
}

/** Distance label shown between two rects while spacing-snapping. */
public data class MtSpacingLabel(
    val axis: MtAxis,
    val gap: Double,
    val from: Double,
    val to: Double,
    val crossPosition: Double,
) {
    val label: String get() = mtFormatNumber(gap)
    val midpoint: Double get() = (from + to) / 2.0
}

/** Computes gap labels between [moving] and its nearest siblings per axis. */
public fun mtSpacingLabels(
    moving: MtRect,
    siblings: List<MtRect>,
): List<MtSpacingLabel> {
    val labels = mutableListOf<MtSpacingLabel>()
    val leftNeighbour =
        siblings
            .filter { it.right <= moving.left && it.top < moving.bottom && it.bottom > moving.top }
            .maxByOrNull { it.right }
    if (leftNeighbour != null) {
        labels.add(
            MtSpacingLabel(
                MtAxis.VERTICAL,
                moving.left - leftNeighbour.right,
                leftNeighbour.right,
                moving.left,
                moving.centerY,
            ),
        )
    }
    val rightNeighbour =
        siblings
            .filter { it.left >= moving.right && it.top < moving.bottom && it.bottom > moving.top }
            .minByOrNull { it.left }
    if (rightNeighbour != null) {
        labels.add(
            MtSpacingLabel(
                MtAxis.VERTICAL,
                rightNeighbour.left - moving.right,
                moving.right,
                rightNeighbour.left,
                moving.centerY,
            ),
        )
    }
    val topNeighbour =
        siblings
            .filter { it.bottom <= moving.top && it.left < moving.right && it.right > moving.left }
            .maxByOrNull { it.bottom }
    if (topNeighbour != null) {
        labels.add(
            MtSpacingLabel(
                MtAxis.HORIZONTAL,
                moving.top - topNeighbour.bottom,
                topNeighbour.bottom,
                moving.top,
                moving.centerX,
            ),
        )
    }
    val bottomNeighbour =
        siblings
            .filter { it.top >= moving.bottom && it.left < moving.right && it.right > moving.left }
            .minByOrNull { it.top }
    if (bottomNeighbour != null) {
        labels.add(
            MtSpacingLabel(
                MtAxis.HORIZONTAL,
                bottomNeighbour.top - moving.bottom,
                moving.bottom,
                bottomNeighbour.top,
                moving.centerX,
            ),
        )
    }
    return labels
}

/** Ceil helper kept for ruler and grid callers. */
public fun mtCeilTo(
    value: Double,
    step: Double,
): Double = ceil(value / step) * step

/** Floor helper kept for ruler and grid callers. */
public fun mtFloorTo(
    value: Double,
    step: Double,
): Double = floor(value / step) * step

/** Clamps a guide position into the canvas extent. */
public fun mtClampGuide(
    position: Double,
    canvas: MtRect,
    axis: MtAxis,
): Double =
    if (axis == MtAxis.VERTICAL) {
        position.coerceIn(canvas.left, canvas.right)
    } else {
        position.coerceIn(canvas.top, canvas.bottom)
    }

/** Smallest spacing that keeps [count] lines under the draw cap. */
public fun mtAdaptiveSpacing(
    base: Double,
    extent: Double,
): Double {
    var spacing = base
    while (extent / spacing > MtGridConfig.MAX_LINES) spacing *= 2.0
    return max(spacing, min(base, extent))
}
