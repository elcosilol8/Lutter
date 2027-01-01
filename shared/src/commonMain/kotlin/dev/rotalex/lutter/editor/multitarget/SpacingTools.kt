package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.abs
import kotlin.math.max

/**
 * Spacing tools (pending ideas 9 and 12 companion): equalize gaps between
 * siblings, set an exact gap, and measure distances from a selection to
 * its container and neighbours for the measurement overlay.
 */
public object MtSpacingTools {
    /**
     * Moves rects so gaps along [axis] are all equal to the average gap,
     * keeping the first rect fixed. Returns new rects in input order.
     */
    public fun equalizeGaps(
        rects: List<MtRect>,
        axis: MtAxis,
    ): List<MtRect> {
        if (rects.size < 3) return rects
        val indexed = rects.withIndex().toList()
        val sorted =
            if (axis == MtAxis.HORIZONTAL) {
                indexed.sortedBy { it.value.left }
            } else {
                indexed.sortedBy { it.value.top }
            }
        val gaps =
            (0 until sorted.size - 1).map { i ->
                if (axis == MtAxis.HORIZONTAL) {
                    sorted[i + 1].value.left - sorted[i].value.right
                } else {
                    sorted[i + 1].value.top - sorted[i].value.bottom
                }
            }
        val average = gaps.average()
        val placed = mutableMapOf<Int, MtRect>()
        var cursor =
            if (axis == MtAxis.HORIZONTAL) {
                sorted.first().value.left
            } else {
                sorted.first().value.top
            }
        for ((index, rect) in sorted) {
            placed[index] =
                if (axis == MtAxis.HORIZONTAL) {
                    rect.copy(left = cursor)
                } else {
                    rect.copy(top = cursor)
                }
            cursor += (if (axis == MtAxis.HORIZONTAL) rect.width else rect.height) +
                average
        }
        return rects.indices.map { placed.getValue(it) }
    }

    /**
     * Sets every gap along [axis] to exactly [gap], first rect fixed.
     * Negative gaps overlap deliberately and are allowed.
     */
    public fun setGap(
        rects: List<MtRect>,
        axis: MtAxis,
        gap: Double,
    ): List<MtRect> {
        if (rects.size < 2) return rects
        val indexed = rects.withIndex().toList()
        val sorted =
            if (axis == MtAxis.HORIZONTAL) {
                indexed.sortedBy { it.value.left }
            } else {
                indexed.sortedBy { it.value.top }
            }
        val placed = mutableMapOf<Int, MtRect>()
        var cursor =
            if (axis == MtAxis.HORIZONTAL) {
                sorted.first().value.left
            } else {
                sorted.first().value.top
            }
        for ((index, rect) in sorted) {
            placed[index] =
                if (axis == MtAxis.HORIZONTAL) {
                    rect.copy(left = cursor)
                } else {
                    rect.copy(top = cursor)
                }
            cursor += (if (axis == MtAxis.HORIZONTAL) rect.width else rect.height) + gap
        }
        return rects.indices.map { placed.getValue(it) }
    }

    /** Gaps between consecutive rects along [axis], in sorted order. */
    public fun gaps(
        rects: List<MtRect>,
        axis: MtAxis,
    ): List<Double> {
        if (rects.size < 2) return emptyList()
        val sorted =
            if (axis == MtAxis.HORIZONTAL) {
                rects.sortedBy { it.left }
            } else {
                rects.sortedBy { it.top }
            }
        return (0 until sorted.size - 1).map { i ->
            if (axis == MtAxis.HORIZONTAL) {
                sorted[i + 1].left - sorted[i].right
            } else {
                sorted[i + 1].top - sorted[i].bottom
            }
        }
    }

    /** True when all gaps along [axis] match within [tolerance]. */
    public fun gapsAreEqual(
        rects: List<MtRect>,
        axis: MtAxis,
        tolerance: Double = 0.5,
    ): Boolean {
        val values = gaps(rects, axis)
        if (values.size < 2) return true
        val first = values.first()
        return values.all { abs(it - first) <= tolerance }
    }
}

/** One measurement line for the overlay: distance plus endpoints. */
public data class MtMeasurement(
    val label: String,
    val distance: Double,
    val from: MtPoint,
    val to: MtPoint,
    val axis: MtAxis,
)

/**
 * Measurement overlay logic: distances from the selection bounds to the
 * container edges and to the nearest neighbour on each side.
 */
public object MtMeasureOverlay {
    /** Measurements from [selection] inside [container]. */
    public fun toContainer(
        selection: MtRect,
        container: MtRect,
    ): List<MtMeasurement> =
        listOf(
            MtMeasurement(
                "left",
                selection.left - container.left,
                MtPoint(container.left, selection.centerY),
                MtPoint(selection.left, selection.centerY),
                MtAxis.HORIZONTAL,
            ),
            MtMeasurement(
                "right",
                container.right - selection.right,
                MtPoint(selection.right, selection.centerY),
                MtPoint(container.right, selection.centerY),
                MtAxis.HORIZONTAL,
            ),
            MtMeasurement(
                "top",
                selection.top - container.top,
                MtPoint(selection.centerX, container.top),
                MtPoint(selection.centerX, selection.top),
                MtAxis.VERTICAL,
            ),
            MtMeasurement(
                "bottom",
                container.bottom - selection.bottom,
                MtPoint(selection.centerX, selection.bottom),
                MtPoint(selection.centerX, container.bottom),
                MtAxis.VERTICAL,
            ),
        ).filter { it.distance > 0.5 }

    /** Measurements to the nearest neighbour rect on each side. */
    public fun toNeighbours(
        selection: MtRect,
        neighbours: List<MtRect>,
    ): List<MtMeasurement> {
        val result = mutableListOf<MtMeasurement>()
        val left =
            neighbours
                .filter { it.right <= selection.left && overlapsY(it, selection) }
                .maxByOrNull { it.right }
        if (left != null) {
            result.add(
                MtMeasurement(
                    "gap-left",
                    selection.left - left.right,
                    MtPoint(left.right, selection.centerY),
                    MtPoint(selection.left, selection.centerY),
                    MtAxis.HORIZONTAL,
                ),
            )
        }
        val right =
            neighbours
                .filter { it.left >= selection.right && overlapsY(it, selection) }
                .minByOrNull { it.left }
        if (right != null) {
            result.add(
                MtMeasurement(
                    "gap-right",
                    right.left - selection.right,
                    MtPoint(selection.right, selection.centerY),
                    MtPoint(right.left, selection.centerY),
                    MtAxis.HORIZONTAL,
                ),
            )
        }
        val top =
            neighbours
                .filter { it.bottom <= selection.top && overlapsX(it, selection) }
                .maxByOrNull { it.bottom }
        if (top != null) {
            result.add(
                MtMeasurement(
                    "gap-top",
                    selection.top - top.bottom,
                    MtPoint(selection.centerX, top.bottom),
                    MtPoint(selection.centerX, selection.top),
                    MtAxis.VERTICAL,
                ),
            )
        }
        val bottom =
            neighbours
                .filter { it.top >= selection.bottom && overlapsX(it, selection) }
                .minByOrNull { it.top }
        if (bottom != null) {
            result.add(
                MtMeasurement(
                    "gap-bottom",
                    bottom.top - selection.bottom,
                    MtPoint(selection.centerX, selection.bottom),
                    MtPoint(selection.centerX, bottom.top),
                    MtAxis.VERTICAL,
                ),
            )
        }
        return result
    }

    private fun overlapsY(
        a: MtRect,
        b: MtRect,
    ): Boolean = a.top < b.bottom && a.bottom > b.top

    private fun overlapsX(
        a: MtRect,
        b: MtRect,
    ): Boolean = a.left < b.right && a.right > b.left

    /** Size label measurement for the selection itself. */
    public fun sizeLabel(selection: MtRect): String = mtFormatSize(selection.size)
}

/**
 * Alignment operations over hit nodes producing per-node deltas, so the
 * caller can apply them as prop edits or layout changes. Aligning to the
 * key object uses the primary selection as the reference instead of the
 * combined bounds.
 */
public object MtAlignOps {
    /** Deltas to align [nodes] horizontally to bounds or key object. */
    public fun alignDeltas(
        nodes: List<MtHitNode>,
        alignment: MtAlignH,
        keyId: MtId? = null,
    ): Map<MtId, MtPoint> {
        if (nodes.isEmpty()) return emptyMap()
        val reference =
            keyId?.let { id -> nodes.firstOrNull { it.id == id }?.bounds }
                ?: MtRect.boundingOf(nodes.map { it.bounds })
                ?: return emptyMap()
        return nodes.associate { node ->
            val dx =
                when (alignment) {
                    MtAlignH.START -> reference.left - node.bounds.left
                    MtAlignH.CENTER -> reference.centerX - node.bounds.centerX
                    MtAlignH.END -> reference.right - node.bounds.right
                    MtAlignH.STRETCH, MtAlignH.BASELINE -> 0.0
                }
            node.id to MtPoint(dx, 0.0)
        }
    }

    /** Deltas to align [nodes] vertically to bounds or key object. */
    public fun alignVerticalDeltas(
        nodes: List<MtHitNode>,
        alignment: MtAlignV,
        keyId: MtId? = null,
    ): Map<MtId, MtPoint> {
        if (nodes.isEmpty()) return emptyMap()
        val reference =
            keyId?.let { id -> nodes.firstOrNull { it.id == id }?.bounds }
                ?: MtRect.boundingOf(nodes.map { it.bounds })
                ?: return emptyMap()
        return nodes.associate { node ->
            val dy =
                when (alignment) {
                    MtAlignV.TOP -> reference.top - node.bounds.top
                    MtAlignV.CENTER -> reference.centerY - node.bounds.centerY
                    MtAlignV.BOTTOM -> reference.bottom - node.bounds.bottom
                    MtAlignV.STRETCH, MtAlignV.BASELINE -> 0.0
                }
            node.id to MtPoint(0.0, dy)
        }
    }

    /** Deltas to distribute [nodes] evenly along [axis]. */
    public fun distributeDeltas(
        nodes: List<MtHitNode>,
        axis: MtAxis,
    ): Map<MtId, MtPoint> {
        if (nodes.size < 3) return nodes.associate { it.id to MtPoint.ZERO }
        val rects = nodes.map { it.bounds }
        val distributed = MtGroupTransform.distribute(rects, axis)
        return nodes.indices.associate { i ->
            nodes[i].id to
                MtPoint(
                    distributed[i].left - rects[i].left,
                    distributed[i].top - rects[i].top,
                )
        }
    }

    /** Largest delta magnitude, to skip no-op alignment commands. */
    public fun maxDelta(deltas: Map<MtId, MtPoint>): Double =
        deltas.values.maxOfOrNull { max(abs(it.x), abs(it.y)) } ?: 0.0
}
