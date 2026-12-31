package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.max
import kotlin.math.min

/**
 * Alignment targets for a set of rectangles.
 */
public enum class EdAlign {
    LEFT,
    CENTER_HORIZONTAL,
    RIGHT,
    TOP,
    CENTER_VERTICAL,
    BOTTOM,
}

/**
 * Reference frame alignment and distribution compute against.
 */
public enum class EdAlignReference {
    SELECTION_BOUNDS,
    CANVAS,
    FIRST,
    LARGEST,
}

/**
 * Alignment, distribution, packing and equalization over rectangles keyed
 * by node identifier. Every operation returns new rectangles; the caller
 * turns deltas into edit operations.
 */
public object EdAlignDistribute {
    private fun referenceRect(
        rects: Map<MtId, EdRect>,
        reference: EdAlignReference,
        canvas: EdRect?,
    ): EdRect? =
        when (reference) {
            EdAlignReference.SELECTION_BOUNDS -> {
                EdRect.boundingBox(rects.values.toList())
            }

            EdAlignReference.CANVAS -> {
                canvas ?: EdRect.boundingBox(rects.values.toList())
            }

            EdAlignReference.FIRST -> {
                rects.values.firstOrNull()
            }

            EdAlignReference.LARGEST -> {
                rects.values.maxByOrNull { it.area }
            }
        }

    /**
     * Aligns every rectangle to [align] within the reference frame.
     */
    public fun align(
        rects: Map<MtId, EdRect>,
        align: EdAlign,
        reference: EdAlignReference = EdAlignReference.SELECTION_BOUNDS,
        canvas: EdRect? = null,
    ): Map<MtId, EdRect> {
        val frame = referenceRect(rects, reference, canvas) ?: return rects
        return rects.mapValues { (_, rect) ->
            when (align) {
                EdAlign.LEFT -> {
                    rect.translated(frame.left - rect.left, 0.0)
                }

                EdAlign.CENTER_HORIZONTAL -> {
                    rect.translated(frame.centerX - rect.centerX, 0.0)
                }

                EdAlign.RIGHT -> {
                    rect.translated(frame.right - rect.right, 0.0)
                }

                EdAlign.TOP -> {
                    rect.translated(0.0, frame.top - rect.top)
                }

                EdAlign.CENTER_VERTICAL -> {
                    rect.translated(0.0, frame.centerY - rect.centerY)
                }

                EdAlign.BOTTOM -> {
                    rect.translated(0.0, frame.bottom - rect.bottom)
                }
            }
        }
    }

    /**
     * Distributes rectangles horizontally with equal gaps between edges.
     * The outermost rectangles stay fixed unless a canvas frame is given.
     */
    public fun distributeHorizontal(
        rects: Map<MtId, EdRect>,
        canvas: EdRect? = null,
    ): Map<MtId, EdRect> {
        if (rects.size < 3) return rects
        val sorted = rects.entries.sortedBy { it.value.left }
        val totalWidth = sorted.sumOf { it.value.width }
        val spanLeft = canvas?.left ?: sorted.first().value.left
        val spanRight = canvas?.right ?: sorted.last().value.right
        val gap = (spanRight - spanLeft - totalWidth) / (sorted.size - 1)
        val result = mutableMapOf<MtId, EdRect>()
        var cursor = spanLeft
        for ((id, rect) in sorted) {
            result[id] = rect.translated(cursor - rect.left, 0.0)
            cursor += rect.width + gap
        }
        return result
    }

    /**
     * Distributes rectangles vertically with equal gaps between edges.
     */
    public fun distributeVertical(
        rects: Map<MtId, EdRect>,
        canvas: EdRect? = null,
    ): Map<MtId, EdRect> {
        if (rects.size < 3) return rects
        val sorted = rects.entries.sortedBy { it.value.top }
        val totalHeight = sorted.sumOf { it.value.height }
        val spanTop = canvas?.top ?: sorted.first().value.top
        val spanBottom = canvas?.bottom ?: sorted.last().value.bottom
        val gap = (spanBottom - spanTop - totalHeight) / (sorted.size - 1)
        val result = mutableMapOf<MtId, EdRect>()
        var cursor = spanTop
        for ((id, rect) in sorted) {
            result[id] = rect.translated(0.0, cursor - rect.top)
            cursor += rect.height + gap
        }
        return result
    }

    /**
     * Distributes centers horizontally at equal intervals.
     */
    public fun distributeCentersHorizontal(rects: Map<MtId, EdRect>): Map<MtId, EdRect> {
        if (rects.size < 3) return rects
        val sorted = rects.entries.sortedBy { it.value.centerX }
        val first = sorted.first().value.centerX
        val last = sorted.last().value.centerX
        val step = (last - first) / (sorted.size - 1)
        val result = mutableMapOf<MtId, EdRect>()
        sorted.forEachIndexed { index, (id, rect) ->
            val target = first + step * index
            result[id] = rect.translated(target - rect.centerX, 0.0)
        }
        return result
    }

    /**
     * Distributes centers vertically at equal intervals.
     */
    public fun distributeCentersVertical(rects: Map<MtId, EdRect>): Map<MtId, EdRect> {
        if (rects.size < 3) return rects
        val sorted = rects.entries.sortedBy { it.value.centerY }
        val first = sorted.first().value.centerY
        val last = sorted.last().value.centerY
        val step = (last - first) / (sorted.size - 1)
        val result = mutableMapOf<MtId, EdRect>()
        sorted.forEachIndexed { index, (id, rect) ->
            val target = first + step * index
            result[id] = rect.translated(0.0, target - rect.centerY)
        }
        return result
    }

    /**
     * Sets an exact horizontal gap between consecutive rectangles, keeping
     * the leftmost fixed and moving the rest right or left.
     */
    public fun setHorizontalGap(
        rects: Map<MtId, EdRect>,
        gap: Double,
    ): Map<MtId, EdRect> {
        if (rects.size < 2) return rects
        val sorted = rects.entries.sortedBy { it.value.left }
        val result = mutableMapOf<MtId, EdRect>()
        var cursor = sorted.first().value.left
        for ((id, rect) in sorted) {
            result[id] = rect.translated(cursor - rect.left, 0.0)
            cursor += rect.width + gap
        }
        return result
    }

    /**
     * Sets an exact vertical gap between consecutive rectangles.
     */
    public fun setVerticalGap(
        rects: Map<MtId, EdRect>,
        gap: Double,
    ): Map<MtId, EdRect> {
        if (rects.size < 2) return rects
        val sorted = rects.entries.sortedBy { it.value.top }
        val result = mutableMapOf<MtId, EdRect>()
        var cursor = sorted.first().value.top
        for ((id, rect) in sorted) {
            result[id] = rect.translated(0.0, cursor - rect.top)
            cursor += rect.height + gap
        }
        return result
    }

    /**
     * Equalizes widths to the widest, narrowest or mean width.
     */
    public fun equalizeWidths(
        rects: Map<MtId, EdRect>,
        mode: String = "max",
    ): Map<MtId, EdRect> {
        if (rects.isEmpty()) return rects
        val target =
            when (mode) {
                "min" -> rects.values.minOf { it.width }
                "mean" -> rects.values.sumOf { it.width } / rects.size
                else -> rects.values.maxOf { it.width }
            }
        return rects.mapValues { (_, rect) ->
            EdRect(rect.left, rect.top, target, rect.height)
        }
    }

    /**
     * Equalizes heights to the tallest, shortest or mean height.
     */
    public fun equalizeHeights(
        rects: Map<MtId, EdRect>,
        mode: String = "max",
    ): Map<MtId, EdRect> {
        if (rects.isEmpty()) return rects
        val target =
            when (mode) {
                "min" -> rects.values.minOf { it.height }
                "mean" -> rects.values.sumOf { it.height } / rects.size
                else -> rects.values.maxOf { it.height }
            }
        return rects.mapValues { (_, rect) ->
            EdRect(rect.left, rect.top, rect.width, target)
        }
    }

    /**
     * Arranges rectangles into a grid with [columns] columns and [gap],
     * anchored at the selection bounds top-left, preserving input order.
     */
    public fun arrangeGrid(
        rects: Map<MtId, EdRect>,
        columns: Int,
        gap: Double = 8.0,
    ): Map<MtId, EdRect> {
        if (rects.isEmpty() || columns <= 0) return rects
        val bounds = EdRect.boundingBox(rects.values.toList()) ?: return rects
        val cellWidth = rects.values.maxOf { it.width }
        val cellHeight = rects.values.maxOf { it.height }
        val result = mutableMapOf<MtId, EdRect>()
        rects.entries.forEachIndexed { index, (id, rect) ->
            val column = index % columns
            val row = index / columns
            val x = bounds.left + column * (cellWidth + gap)
            val y = bounds.top + row * (cellHeight + gap)
            result[id] = rect.movedTo(EdPoint(x, y))
        }
        return result
    }

    /**
     * Packs rectangles left to right into rows of at most [maxWidth],
     * shelf packing in input order.
     */
    public fun packRows(
        rects: Map<MtId, EdRect>,
        maxWidth: Double,
        gap: Double = 8.0,
    ): Map<MtId, EdRect> {
        if (rects.isEmpty()) return rects
        val bounds = EdRect.boundingBox(rects.values.toList()) ?: return rects
        val result = mutableMapOf<MtId, EdRect>()
        var cursorX = bounds.left
        var cursorY = bounds.top
        var rowHeight = 0.0
        for ((id, rect) in rects) {
            if (cursorX > bounds.left &&
                cursorX + rect.width > bounds.left + maxWidth
            ) {
                cursorX = bounds.left
                cursorY += rowHeight + gap
                rowHeight = 0.0
            }
            result[id] = rect.movedTo(EdPoint(cursorX, cursorY))
            cursorX += rect.width + gap
            rowHeight = max(rowHeight, rect.height)
        }
        return result
    }

    /**
     * Centers the selection bounds inside [canvas] without moving items
     * relative to each other.
     */
    public fun centerInCanvas(
        rects: Map<MtId, EdRect>,
        canvas: EdRect,
    ): Map<MtId, EdRect> {
        val bounds = EdRect.boundingBox(rects.values.toList()) ?: return rects
        val dx = canvas.centerX - bounds.centerX
        val dy = canvas.centerY - bounds.centerY
        return rects.mapValues { (_, rect) -> rect.translated(dx, dy) }
    }

    /**
     * Moves every rectangle by the same delta.
     */
    public fun nudge(
        rects: Map<MtId, EdRect>,
        dx: Double,
        dy: Double,
    ): Map<MtId, EdRect> = rects.mapValues { (_, rect) -> rect.translated(dx, dy) }

    /**
     * Deltas between two rectangle maps, for building move operations.
     */
    public fun deltas(
        before: Map<MtId, EdRect>,
        after: Map<MtId, EdRect>,
    ): Map<MtId, EdPoint> {
        val result = mutableMapOf<MtId, EdPoint>()
        for ((id, rect) in after) {
            val original = before[id] ?: continue
            val dx = rect.left - original.left
            val dy = rect.top - original.top
            if (dx != 0.0 || dy != 0.0) {
                result[id] = EdPoint(dx, dy)
            }
        }
        return result
    }

    /**
     * Current horizontal gaps between consecutive rectangles, left to right.
     */
    public fun horizontalGaps(rects: Map<MtId, EdRect>): List<Double> {
        val sorted = rects.values.sortedBy { it.left }
        return sorted.zipWithNext { first, second -> second.left - first.right }
    }

    /**
     * Current vertical gaps between consecutive rectangles, top to bottom.
     */
    public fun verticalGaps(rects: Map<MtId, EdRect>): List<Double> {
        val sorted = rects.values.sortedBy { it.top }
        return sorted.zipWithNext { first, second -> second.top - first.bottom }
    }

    /**
     * True when horizontal gaps are already equal within [tolerance].
     */
    public fun isEvenlyDistributedHorizontal(
        rects: Map<MtId, EdRect>,
        tolerance: Double = 0.5,
    ): Boolean {
        val gaps = horizontalGaps(rects)
        if (gaps.size < 2) return true
        return gaps.max() - gaps.min() <= tolerance
    }
}

/**
 * Z-order operations over an ordered identifier list; later is on top.
 */
public object EdZOrder {
    /**
     * Moves [id] one step toward the front.
     */
    public fun bringForward(
        order: List<MtId>,
        id: MtId,
    ): List<MtId> {
        val index = order.indexOf(id)
        if (index < 0 || index >= order.size - 1) return order
        val next = order.toMutableList()
        next[index] = next[index + 1]
        next[index + 1] = id
        return next
    }

    /**
     * Moves [id] one step toward the back.
     */
    public fun sendBackward(
        order: List<MtId>,
        id: MtId,
    ): List<MtId> {
        val index = order.indexOf(id)
        if (index <= 0) return order
        val next = order.toMutableList()
        next[index] = next[index - 1]
        next[index - 1] = id
        return next
    }

    /**
     * Moves [id] to the very front.
     */
    public fun bringToFront(
        order: List<MtId>,
        id: MtId,
    ): List<MtId> = if (id in order) order.filter { it != id } + id else order

    /**
     * Moves [id] to the very back.
     */
    public fun sendToBack(
        order: List<MtId>,
        id: MtId,
    ): List<MtId> = if (id in order) listOf(id) + order.filter { it != id } else order

    /**
     * Moves a set of identifiers to the front preserving relative order.
     */
    public fun bringSetToFront(
        order: List<MtId>,
        ids: Set<MtId>,
    ): List<MtId> = order.filter { it !in ids } + order.filter { it in ids }

    /**
     * Moves a set of identifiers to the back preserving relative order.
     */
    public fun sendSetToBack(
        order: List<MtId>,
        ids: Set<MtId>,
    ): List<MtId> = order.filter { it in ids } + order.filter { it !in ids }

    /**
     * Reverses the stacking order.
     */
    public fun reversed(order: List<MtId>): List<MtId> = order.asReversed()

    /**
     * Sorts identifiers by rectangle top then left, reading order.
     */
    public fun readingOrder(rects: Map<MtId, EdRect>): List<MtId> =
        rects.entries
            .sortedWith(
                compareBy<Map.Entry<MtId, EdRect>> { it.value.top }
                    .thenBy { it.value.left },
            ).map { it.key }

    /**
     * Overlap pairs in stacking order: upper identifier to lower ones it
     * covers, the pairs a layers panel warns about.
     */
    public fun overlapPairs(
        rects: Map<MtId, EdRect>,
        order: List<MtId>,
    ): List<Pair<MtId, MtId>> {
        val result = mutableListOf<Pair<MtId, MtId>>()
        for (upper in order.indices) {
            for (lower in 0 until upper) {
                val upperRect = rects[order[upper]] ?: continue
                val lowerRect = rects[order[lower]] ?: continue
                if (upperRect.intersects(lowerRect)) {
                    result.add(order[upper] to order[lower])
                }
            }
        }
        return result
    }

    /**
     * Fraction of [id] covered by rectangles above it, sampled on a grid.
     */
    public fun coveredFraction(
        rects: Map<MtId, EdRect>,
        order: List<MtId>,
        id: MtId,
        samplesPerAxis: Int = 10,
    ): Double {
        val target = rects[id] ?: return 0.0
        val index = order.indexOf(id)
        if (index < 0 || target.isEmpty) return 0.0
        val above = order.drop(index + 1).mapNotNull { rects[it] }
        if (above.isEmpty()) return 0.0
        var covered = 0
        var total = 0
        for (row in 0 until samplesPerAxis) {
            for (column in 0 until samplesPerAxis) {
                val point =
                    EdPoint(
                        target.left + target.width * (column + 0.5) / samplesPerAxis,
                        target.top + target.height * (row + 0.5) / samplesPerAxis,
                    )
                total += 1
                if (above.any { it.contains(point) }) covered += 1
            }
        }
        return if (total == 0) 0.0 else covered.toDouble() / total.toDouble()
    }

    /**
     * Clamps a proposed z-index into the valid range for [count] items.
     */
    public fun clampIndex(
        index: Int,
        count: Int,
    ): Int = index.coerceIn(0, max(0, count - 1))

    /**
     * Inserts [id] at [index] in the order, removing any previous position.
     */
    public fun insertAt(
        order: List<MtId>,
        id: MtId,
        index: Int,
    ): List<MtId> {
        val without = order.filter { it != id }
        val clamped = index.coerceIn(0, without.size)
        val next = without.toMutableList()
        next.add(clamped, id)
        return next
    }

    /**
     * Minimum rectangle width among [rects], helper for grid sizing.
     */
    public fun minWidth(rects: Map<MtId, EdRect>): Double = rects.values.minOfOrNull { it.width } ?: 0.0

    /**
     * Maximum rectangle height among [rects].
     */
    public fun maxHeight(rects: Map<MtId, EdRect>): Double = rects.values.maxOfOrNull { it.height } ?: 0.0

    /**
     * Total area of all rectangles, counting overlaps repeatedly.
     */
    public fun totalArea(rects: Map<MtId, EdRect>): Double = rects.values.sumOf { it.area }

    /**
     * Bounds area minus summed area: negative when overlaps dominate.
     */
    public fun whitespace(rects: Map<MtId, EdRect>): Double {
        val bounds = EdRect.boundingBox(rects.values.toList()) ?: return 0.0
        return bounds.area - totalArea(rects)
    }

    /**
     * Smallest gap between any two rectangles horizontally.
     */
    public fun minHorizontalGap(rects: Map<MtId, EdRect>): Double =
        EdAlignDistribute.horizontalGaps(rects).minOrNull() ?: 0.0

    /**
     * Largest gap between any two rectangles vertically.
     */
    public fun maxVerticalGap(rects: Map<MtId, EdRect>): Double =
        EdAlignDistribute.verticalGaps(rects).maxOrNull() ?: 0.0

    /**
     * True when any two rectangles overlap.
     */
    public fun hasOverlaps(rects: Map<MtId, EdRect>): Boolean {
        val values = rects.values.toList()
        for (i in values.indices) {
            for (j in i + 1 until values.size) {
                if (values[i].intersects(values[j])) return true
            }
        }
        return false
    }

    /**
     * Identifiers sorted by area descending.
     */
    public fun byAreaDescending(rects: Map<MtId, EdRect>): List<MtId> =
        rects.entries.sortedByDescending { it.value.area }.map { it.key }

    /**
     * Identifiers whose rectangles fit inside [frame].
     */
    public fun insideFrame(
        rects: Map<MtId, EdRect>,
        frame: EdRect,
    ): List<MtId> = rects.entries.filter { frame.contains(it.value) }.map { it.key }

    /**
     * Identifiers whose rectangles escape [frame] on any side.
     */
    public fun outsideFrame(
        rects: Map<MtId, EdRect>,
        frame: EdRect,
    ): List<MtId> = rects.entries.filter { !frame.contains(it.value) }.map { it.key }

    /**
     * Clamps every rectangle inside [frame], preserving size when possible.
     */
    public fun clampInside(
        rects: Map<MtId, EdRect>,
        frame: EdRect,
    ): Map<MtId, EdRect> =
        rects.mapValues { (_, rect) ->
            val width = min(rect.width, frame.width)
            val height = min(rect.height, frame.height)
            EdRect(
                rect.left.coerceIn(frame.left, frame.right - width),
                rect.top.coerceIn(frame.top, frame.bottom - height),
                width,
                height,
            )
        }
}
