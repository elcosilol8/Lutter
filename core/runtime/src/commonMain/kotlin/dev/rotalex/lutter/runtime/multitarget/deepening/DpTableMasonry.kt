package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MT_UNBOUNDED
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * Table layout: rows and columns sized by content with spanning
 * cells, header repetition info, and column width distribution
 * when the table is wider than its content.
 */
public object DpTableSolver {
    /**
     * One table cell.
     */
    public data class Cell(
        public val id: String,
        public val row: Int,
        public val column: Int,
        public val rowSpan: Int = 1,
        public val columnSpan: Int = 1,
        public val minWidth: Double = 0.0,
        public val maxWidth: Double = 0.0,
        public val minHeight: Double = 0.0,
        public val maxHeight: Double = 0.0,
    )

    /**
     * Solved table geometry.
     */
    public data class Result(
        public val columnWidths: List<Double>,
        public val rowHeights: List<Double>,
        public val rects: Map<String, MtRect>,
        public val size: MtSize,
    )

    /**
     * Solves a table. Column widths start at max-content, shrink
     * toward min-content proportionally when space is tight, and
     * grow proportionally when [stretch] fills extra width.
     */
    public fun solve(
        cells: List<Cell>,
        availableWidth: Double = MT_UNBOUNDED,
        columnGap: Double = 0.0,
        rowGap: Double = 0.0,
        stretch: Boolean = false,
    ): Result {
        if (cells.isEmpty()) {
            return Result(emptyList(), emptyList(), emptyMap(), MtSize.Zero)
        }
        val columnCount = cells.maxOf { it.column + it.columnSpan }
        val rowCount = cells.maxOf { it.row + it.rowSpan }
        val colMin = DoubleArray(columnCount)
        val colMax = DoubleArray(columnCount)
        val rowMin = DoubleArray(rowCount)
        val rowMax = DoubleArray(rowCount)
        for (cell in cells) {
            if (cell.columnSpan == 1) {
                colMin[cell.column] = maxOf(colMin[cell.column], cell.minWidth)
                colMax[cell.column] = maxOf(colMax[cell.column], cell.maxWidth)
            }
            if (cell.rowSpan == 1) {
                rowMin[cell.row] = maxOf(rowMin[cell.row], cell.minHeight)
                rowMax[cell.row] = maxOf(rowMax[cell.row], cell.maxHeight)
            }
        }
        for (cell in cells.filter { it.columnSpan > 1 }.sortedBy { it.columnSpan }) {
            val span = cell.column until cell.column + cell.columnSpan
            val currentMax = span.sumOf { colMax[it] } + columnGap * (cell.columnSpan - 1)
            if (cell.maxWidth > currentMax) {
                val each = (cell.maxWidth - currentMax) / cell.columnSpan
                for (column in span) colMax[column] += each
            }
            val currentMin = span.sumOf { colMin[it] } + columnGap * (cell.columnSpan - 1)
            if (cell.minWidth > currentMin) {
                val each = (cell.minWidth - currentMin) / cell.columnSpan
                for (column in span) colMin[column] += each
            }
        }
        for (cell in cells.filter { it.rowSpan > 1 }.sortedBy { it.rowSpan }) {
            val span = cell.row until cell.row + cell.rowSpan
            val currentMax = span.sumOf { rowMax[it] } + rowGap * (cell.rowSpan - 1)
            if (cell.maxHeight > currentMax) {
                val each = (cell.maxHeight - currentMax) / cell.rowSpan
                for (row in span) rowMax[row] += each
            }
        }
        val gapsWidth = columnGap * maxOf(0, columnCount - 1)
        val columnWidths = fitAxis(colMin, colMax, availableWidth - gapsWidth, stretch)
        val rowHeights = rowMax.toList()
        val rects = mutableMapOf<String, MtRect>()
        for (cell in cells) {
            val x = columnWidths.take(cell.column).sum() + columnGap * cell.column
            val y = rowHeights.take(cell.row).sum() + rowGap * cell.row
            val width =
                columnWidths
                    .subList(cell.column, cell.column + cell.columnSpan)
                    .sum() +
                    columnGap * (cell.columnSpan - 1)
            val height =
                rowHeights
                    .subList(cell.row, cell.row + cell.rowSpan)
                    .sum() +
                    rowGap * (cell.rowSpan - 1)
            rects[cell.id] = MtRect.fromOffsetSize(MtOffset(x, y), MtSize(width, height))
        }
        val size =
            MtSize(
                columnWidths.sum() + gapsWidth,
                rowHeights.sum() + rowGap * maxOf(0, rowCount - 1),
            )
        return Result(columnWidths, rowHeights, rects, size)
    }

    private fun fitAxis(
        mins: DoubleArray,
        maxs: DoubleArray,
        available: Double,
        stretch: Boolean,
    ): List<Double> {
        val widths = maxs.copyOf()
        if (available == MT_UNBOUNDED) return widths.toList()
        val totalMax = widths.sum()
        val totalMin = mins.sum()
        when {
            totalMax > available && totalMax > totalMin -> {
                val excess = totalMax - available
                val shrinkable = totalMax - totalMin
                val ratio = minOf(1.0, excess / shrinkable)
                for (i in widths.indices) {
                    widths[i] -= (maxs[i] - mins[i]) * ratio
                }
            }

            stretch && totalMax < available && totalMax > 0.0 -> {
                val extra = available - totalMax
                for (i in widths.indices) {
                    widths[i] += extra * maxs[i] / totalMax
                }
            }
        }
        return widths.toList()
    }
}

/**
 * Masonry layout: items flow into the currently shortest column,
 * the Pinterest-style arrangement, with optional span-2 items.
 */
public object DpMasonrySolver {
    /**
     * One masonry item with a height (width derives from column).
     */
    public data class Item(
        public val id: String,
        public val height: Double,
        public val columnSpan: Int = 1,
    )

    /**
     * Placement of one item.
     */
    public data class Placement(
        public val id: String,
        public val rect: MtRect,
        public val column: Int,
    )

    /**
     * Lays out [items] in [columnCount] columns within [width].
     */
    public fun solve(
        items: List<Item>,
        columnCount: Int,
        width: Double,
        gap: Double = 8.0,
    ): List<Placement> {
        if (columnCount <= 0 || items.isEmpty()) return emptyList()
        val columnWidth = (width - gap * (columnCount - 1)) / columnCount
        val columnHeights = DoubleArray(columnCount)
        val placements = mutableListOf<Placement>()
        for (item in items) {
            val span = item.columnSpan.coerceIn(1, columnCount)
            var bestColumn = 0
            var bestTop = Double.POSITIVE_INFINITY
            for (start in 0..columnCount - span) {
                val top = (start until start + span).maxOf { columnHeights[it] }
                if (top < bestTop) {
                    bestTop = top
                    bestColumn = start
                }
            }
            val x = bestColumn * (columnWidth + gap)
            val itemWidth = columnWidth * span + gap * (span - 1)
            placements +=
                Placement(
                    item.id,
                    MtRect.fromOffsetSize(MtOffset(x, bestTop), MtSize(itemWidth, item.height)),
                    bestColumn,
                )
            val newHeight = bestTop + item.height + gap
            for (column in bestColumn until bestColumn + span) {
                columnHeights[column] = newHeight
            }
        }
        return placements
    }

    /**
     * Total height of a masonry arrangement.
     */
    public fun totalHeight(placements: List<Placement>): Double = placements.maxOfOrNull { it.rect.bottom } ?: 0.0

    /**
     * Column count for a width given a minimum column width.
     */
    public fun columnsForWidth(
        width: Double,
        minColumnWidth: Double,
        gap: Double = 8.0,
    ): Int {
        if (minColumnWidth <= 0.0) return 1
        return maxOf(1, ((width + gap) / (minColumnWidth + gap)).toInt())
    }
}

/**
 * Circular/radial layout: items placed on a circle or arc, for
 * dials, radial menus and clock-like arrangements.
 */
public object DpRadialSolver {
    /**
     * Centers of [count] items on a circle.
     */
    public fun circleCenters(
        count: Int,
        center: MtOffset,
        radius: Double,
        startAngleRadians: Double = -kotlin.math.PI / 2.0,
        clockwise: Boolean = true,
    ): List<MtOffset> {
        if (count <= 0) return emptyList()
        val direction = if (clockwise) 1.0 else -1.0
        return (0 until count).map { index ->
            val angle =
                startAngleRadians +
                    direction * 2.0 * kotlin.math.PI * index / count
            MtOffset(
                center.x + radius * kotlin.math.cos(angle),
                center.y + radius * kotlin.math.sin(angle),
            )
        }
    }

    /**
     * Centers along an arc from [startAngle] sweeping [sweep].
     */
    public fun arcCenters(
        count: Int,
        center: MtOffset,
        radius: Double,
        startAngleRadians: Double,
        sweepRadians: Double,
    ): List<MtOffset> {
        if (count <= 0) return emptyList()
        if (count == 1) {
            val angle = startAngleRadians + sweepRadians / 2.0
            return listOf(
                MtOffset(
                    center.x + radius * kotlin.math.cos(angle),
                    center.y + radius * kotlin.math.sin(angle),
                ),
            )
        }
        return (0 until count).map { index ->
            val angle = startAngleRadians + sweepRadians * index / (count - 1)
            MtOffset(
                center.x + radius * kotlin.math.cos(angle),
                center.y + radius * kotlin.math.sin(angle),
            )
        }
    }

    /**
     * Item size that fits on the circle without overlap.
     */
    public fun maxItemSize(
        count: Int,
        radius: Double,
    ): Double {
        if (count <= 1) return radius * 2.0
        return 2.0 * radius * kotlin.math.sin(kotlin.math.PI / count)
    }

    /**
     * Index of the item nearest to [angle] on a full circle.
     */
    public fun indexAtAngle(
        count: Int,
        angleRadians: Double,
        startAngleRadians: Double = -kotlin.math.PI / 2.0,
    ): Int {
        if (count <= 0) return -1
        val step = 2.0 * kotlin.math.PI / count
        val relative = DpMath.wrap(angleRadians - startAngleRadians, 0.0, 2.0 * kotlin.math.PI)
        return kotlin.math.round(relative / step).toInt() % count
    }
}
