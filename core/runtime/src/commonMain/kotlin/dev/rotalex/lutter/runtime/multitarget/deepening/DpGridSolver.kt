package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MT_UNBOUNDED
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * One grid track sizing function: fixed, fractional, content-based,
 * percentage, or a minmax combination. Mirrors CSS grid track sizing
 * closely enough for target-agnostic layout.
 */
public sealed interface DpTrack {
    /**
     * Fixed track size.
     */
    public data class Fixed(
        public val size: Double,
    ) : DpTrack

    /**
     * Fractional share of leftover space (the fr unit).
     */
    public data class Fr(
        public val fraction: Double,
    ) : DpTrack

    /**
     * Percentage of the container size on this axis.
     */
    public data class Percent(
        public val fraction: Double,
    ) : DpTrack

    /**
     * Sized to the largest min-content contribution.
     */
    public data object MinContent : DpTrack

    /**
     * Sized to the largest max-content contribution.
     */
    public data object MaxContent : DpTrack

    /**
     * Content-sized, clamped to [limit] when given.
     */
    public data class FitContent(
        public val limit: Double? = null,
    ) : DpTrack

    /**
     * Automatic: max-content, but stretches when it is the only
     * flexible track and space remains (simplified CSS behavior).
     */
    public data object Auto : DpTrack

    /**
     * Bounded track between [min] and [max] sizing functions.
     */
    public data class MinMax(
        public val min: DpTrack,
        public val max: DpTrack,
    ) : DpTrack
}

/**
 * Content contribution of one item to the tracks it spans.
 */
public data class DpGridItem(
    public val id: String,
    public val column: Int? = null,
    public val row: Int? = null,
    public val columnSpan: Int = 1,
    public val rowSpan: Int = 1,
    public val minContentWidth: Double = 0.0,
    public val maxContentWidth: Double = 0.0,
    public val minContentHeight: Double = 0.0,
    public val maxContentHeight: Double = 0.0,
    public val area: String? = null,
    public val order: Int = 0,
)

/**
 * Grid container configuration.
 */
public data class DpGridContainer(
    public val columns: List<DpTrack> = emptyList(),
    public val rows: List<DpTrack> = emptyList(),
    public val columnGap: Double = 0.0,
    public val rowGap: Double = 0.0,
    public val autoFlowRow: Boolean = true,
    public val dense: Boolean = false,
    public val padding: MtInsets = MtInsets.Zero,
    public val areas: List<String> = emptyList(),
)

/**
 * Resolved cell of one grid item.
 */
public data class DpGridPlacement(
    public val id: String,
    public val column: Int,
    public val row: Int,
    public val columnSpan: Int,
    public val rowSpan: Int,
    public val rect: MtRect,
)

/**
 * Result of a grid solve.
 */
public data class DpGridResult(
    public val placements: List<DpGridPlacement>,
    public val columnSizes: List<Double>,
    public val rowSizes: List<Double>,
    public val contentSize: MtSize,
    public val overflowX: Double,
    public val overflowY: Double,
) {
    /**
     * Placement by item id, or null.
     */
    public fun byId(id: String): DpGridPlacement? = placements.firstOrNull { it.id == id }
}

/**
 * Grid solver: named-area resolution, auto-placement (sparse and
 * dense, row or column flow), intrinsic track sizing from content
 * contributions including spanning items, fr distribution with
 * minmax floors via the freeze loop, and final rect computation.
 */
public object DpGridSolver {
    /**
     * Solves [items] in [container] at [containerSize]. Either axis
     * may be unbounded; fr tracks then size to max-content.
     */
    public fun solve(
        items: List<DpGridItem>,
        container: DpGridContainer,
        containerSize: MtSize,
    ): DpGridResult {
        val areaMap = parseAreas(container.areas)
        val placed = placeItems(items, container, areaMap)
        val columnCount =
            maxOf(
                container.columns.size,
                placed.maxOfOrNull { it.column + it.columnSpan } ?: 0,
            )
        val rowCount =
            maxOf(
                container.rows.size,
                placed.maxOfOrNull { it.row + it.rowSpan } ?: 0,
            )
        val columnTracks =
            (0 until columnCount).map {
                container.columns.getOrElse(it) { DpTrack.Auto }
            }
        val rowTracks =
            (0 until rowCount).map {
                container.rows.getOrElse(it) { DpTrack.Auto }
            }
        val availableWidth = containerSize.width - container.padding.horizontal
        val availableHeight = containerSize.height - container.padding.vertical
        val columnSizes =
            sizeTracks(
                columnTracks,
                placed,
                horizontal = true,
                available = availableWidth,
                gap = container.columnGap,
            )
        val rowSizes =
            sizeTracks(
                rowTracks,
                placed,
                horizontal = false,
                available = availableHeight,
                gap = container.rowGap,
            )
        val placements =
            placed.map { cell ->
                val x = container.padding.left + offsetOf(columnSizes, cell.column, container.columnGap)
                val y = container.padding.top + offsetOf(rowSizes, cell.row, container.rowGap)
                val w = spanSize(columnSizes, cell.column, cell.columnSpan, container.columnGap)
                val h = spanSize(rowSizes, cell.row, cell.rowSpan, container.rowGap)
                DpGridPlacement(
                    cell.item.id,
                    cell.column,
                    cell.row,
                    cell.columnSpan,
                    cell.rowSpan,
                    MtRect.fromOffsetSize(MtOffset(x, y), MtSize(w, h)),
                )
            }
        val contentWidth =
            columnSizes.sum() +
                container.columnGap * maxOf(0, columnCount - 1) + container.padding.horizontal
        val contentHeight =
            rowSizes.sum() +
                container.rowGap * maxOf(0, rowCount - 1) + container.padding.vertical
        return DpGridResult(
            placements = placements,
            columnSizes = columnSizes,
            rowSizes = rowSizes,
            contentSize = MtSize(contentWidth, contentHeight),
            overflowX =
                if (containerSize.width == MT_UNBOUNDED) {
                    0.0
                } else {
                    maxOf(0.0, contentWidth - containerSize.width)
                },
            overflowY =
                if (containerSize.height == MT_UNBOUNDED) {
                    0.0
                } else {
                    maxOf(0.0, contentHeight - containerSize.height)
                },
        )
    }

    private data class Cell(
        val item: DpGridItem,
        val column: Int,
        val row: Int,
        val columnSpan: Int,
        val rowSpan: Int,
    )

    /**
     * Parses template area rows such as "header header" / "nav main"
     * into name to (column, row, columnSpan, rowSpan). Dots are empty.
     */
    public fun parseAreas(rows: List<String>): Map<String, List<Int>> {
        val cells = mutableMapOf<String, MutableList<Pair<Int, Int>>>()
        rows.forEachIndexed { row, line ->
            line
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .forEachIndexed { column, name ->
                    if (name != ".") cells.getOrPut(name) { mutableListOf() } += column to row
                }
        }
        return cells.mapValues { (_, positions) ->
            val minColumn = positions.minOf { it.first }
            val maxColumn = positions.maxOf { it.first }
            val minRow = positions.minOf { it.second }
            val maxRow = positions.maxOf { it.second }
            listOf(minColumn, minRow, maxColumn - minColumn + 1, maxRow - minRow + 1)
        }
    }

    /**
     * True when every named area forms a rectangle, as CSS requires.
     */
    public fun areasAreRectangular(rows: List<String>): Boolean {
        val cells = mutableMapOf<String, MutableList<Pair<Int, Int>>>()
        rows.forEachIndexed { row, line ->
            line
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .forEachIndexed { column, name ->
                    if (name != ".") cells.getOrPut(name) { mutableListOf() } += column to row
                }
        }
        return cells.values.all { positions ->
            val width = positions.maxOf { it.first } - positions.minOf { it.first } + 1
            val height = positions.maxOf { it.second } - positions.minOf { it.second } + 1
            positions.size == width * height
        }
    }

    private fun placeItems(
        items: List<DpGridItem>,
        container: DpGridContainer,
        areaMap: Map<String, List<Int>>,
    ): List<Cell> {
        val occupied = mutableSetOf<Pair<Int, Int>>()
        val result = mutableListOf<Cell>()
        val ordered = items.sortedBy { it.order }

        fun occupy(cell: Cell) {
            for (c in cell.column until cell.column + cell.columnSpan) {
                for (r in cell.row until cell.row + cell.rowSpan) occupied += c to r
            }
            result += cell
        }

        fun fits(
            column: Int,
            row: Int,
            columnSpan: Int,
            rowSpan: Int,
        ): Boolean {
            for (c in column until column + columnSpan) {
                for (r in row until row + rowSpan) {
                    if ((c to r) in occupied) return false
                }
            }
            return true
        }
        val autoItems = mutableListOf<DpGridItem>()
        for (item in ordered) {
            val area = item.area?.let { areaMap[it] }
            when {
                area != null -> {
                    occupy(Cell(item, area[0], area[1], area[2], area[3]))
                }

                item.column != null && item.row != null -> {
                    occupy(
                        Cell(item, item.column, item.row, item.columnSpan, item.rowSpan),
                    )
                }

                else -> {
                    autoItems += item
                }
            }
        }
        val columnLimit =
            maxOf(
                container.columns.size,
                areaMap.values.maxOfOrNull { it[0] + it[2] } ?: 0,
                1,
            )
        val rowLimit =
            maxOf(
                container.rows.size,
                areaMap.values.maxOfOrNull { it[1] + it[3] } ?: 0,
                1,
            )
        var cursorColumn = 0
        var cursorRow = 0
        for (item in autoItems) {
            val columnSpan = maxOf(1, item.columnSpan)
            val rowSpan = maxOf(1, item.rowSpan)
            if (item.column != null) {
                var row = 0
                while (!fits(item.column, row, columnSpan, rowSpan)) row += 1
                occupy(Cell(item, item.column, row, columnSpan, rowSpan))
                continue
            }
            if (item.row != null) {
                var column = 0
                while (!fits(column, item.row, columnSpan, rowSpan)) column += 1
                occupy(Cell(item, column, item.row, columnSpan, rowSpan))
                continue
            }
            if (container.dense) {
                cursorColumn = 0
                cursorRow = 0
            }
            var placedCell: Cell? = null
            var guard = 0
            while (placedCell == null && guard < 100000) {
                guard += 1
                if (container.autoFlowRow) {
                    if (cursorColumn + columnSpan > columnLimit && cursorColumn > 0) {
                        cursorColumn = 0
                        cursorRow += 1
                        continue
                    }
                    if (fits(cursorColumn, cursorRow, columnSpan, rowSpan)) {
                        placedCell = Cell(item, cursorColumn, cursorRow, columnSpan, rowSpan)
                        cursorColumn += columnSpan
                    } else {
                        cursorColumn += 1
                    }
                } else {
                    if (cursorRow + rowSpan > rowLimit && cursorRow > 0) {
                        cursorRow = 0
                        cursorColumn += 1
                        continue
                    }
                    if (fits(cursorColumn, cursorRow, columnSpan, rowSpan)) {
                        placedCell = Cell(item, cursorColumn, cursorRow, columnSpan, rowSpan)
                        cursorRow += rowSpan
                    } else {
                        cursorRow += 1
                    }
                }
            }
            placedCell?.let { occupy(it) }
        }
        return result
    }

    private fun offsetOf(
        sizes: List<Double>,
        index: Int,
        gap: Double,
    ): Double = sizes.take(index).sum() + gap * index

    private fun spanSize(
        sizes: List<Double>,
        start: Int,
        span: Int,
        gap: Double,
    ): Double = sizes.subList(start, minOf(start + span, sizes.size)).sum() + gap * (span - 1)

    /**
     * Sizes one axis of tracks. Content contributions come from items
     * placed on this axis; spanning items distribute their deficit
     * over the spanned content-sized tracks.
     */
    private fun sizeTracks(
        tracks: List<DpTrack>,
        cells: List<Cell>,
        horizontal: Boolean,
        available: Double,
        gap: Double,
    ): List<Double> {
        val count = tracks.size
        if (count == 0) return emptyList()
        val minContent = DoubleArray(count)
        val maxContent = DoubleArray(count)

        fun startOf(cell: Cell): Int = if (horizontal) cell.column else cell.row

        fun spanOf(cell: Cell): Int = if (horizontal) cell.columnSpan else cell.rowSpan

        fun minOf(cell: Cell): Double = if (horizontal) cell.item.minContentWidth else cell.item.minContentHeight

        fun maxOf(cell: Cell): Double = if (horizontal) cell.item.maxContentWidth else cell.item.maxContentHeight
        for (cell in cells) {
            if (spanOf(cell) == 1) {
                val index = startOf(cell)
                if (index in 0 until count) {
                    minContent[index] = maxOf(minContent[index], minOf(cell))
                    maxContent[index] = maxOf(maxContent[index], maxOf(cell))
                }
            }
        }
        val sizes = DoubleArray(count)
        val floors = DoubleArray(count)
        val frFactors = DoubleArray(count)
        var hasFr = false
        for (i in 0 until count) {
            val resolved = resolveTrack(tracks[i], minContent[i], maxContent[i], available)
            sizes[i] = resolved.base
            floors[i] = resolved.floor
            frFactors[i] = resolved.fr
            if (resolved.fr > 0.0) hasFr = true
        }
        for (cell in cells.sortedBy { spanOf(it) }) {
            val span = spanOf(cell)
            if (span <= 1) continue
            val start = startOf(cell)
            val indices = (start until minOf(start + span, count)).toList()
            if (indices.isEmpty()) continue
            val current = indices.sumOf { sizes[it] } + gap * (span - 1)
            val deficit = maxOf(cell) - current
            if (deficit > 0.0) {
                val growable = indices.filter { frFactors[it] == 0.0 }
                val targets = if (growable.isEmpty()) indices else growable
                val each = deficit / targets.size
                for (index in targets) sizes[index] += each
            }
        }
        val gaps = gap * maxOf(0, count - 1)
        if (available != MT_UNBOUNDED) {
            if (hasFr) {
                distributeFr(sizes, floors, frFactors, available - gaps)
            } else {
                val autoIndices = tracks.indices.filter { tracks[it] is DpTrack.Auto }
                val free = available - gaps - sizes.sum()
                if (free > 0.0 && autoIndices.isNotEmpty()) {
                    val each = free / autoIndices.size
                    for (index in autoIndices) sizes[index] += each
                }
            }
        }
        return sizes.toList()
    }

    private data class ResolvedTrack(
        val base: Double,
        val floor: Double,
        val fr: Double,
    )

    private fun resolveTrack(
        track: DpTrack,
        minContent: Double,
        maxContent: Double,
        available: Double,
    ): ResolvedTrack =
        when (track) {
            is DpTrack.Fixed -> {
                ResolvedTrack(track.size, track.size, 0.0)
            }

            is DpTrack.Fr -> {
                ResolvedTrack(0.0, 0.0, maxOf(0.0, track.fraction))
            }

            is DpTrack.Percent -> {
                val base =
                    if (available == MT_UNBOUNDED) {
                        maxContent
                    } else {
                        available * track.fraction
                    }
                ResolvedTrack(base, base, 0.0)
            }

            DpTrack.MinContent -> {
                ResolvedTrack(minContent, minContent, 0.0)
            }

            DpTrack.MaxContent -> {
                ResolvedTrack(maxContent, minContent, 0.0)
            }

            is DpTrack.FitContent -> {
                val limit = track.limit ?: MT_UNBOUNDED
                val base = minOf(maxContent, maxOf(minContent, minOf(limit, maxContent)))
                ResolvedTrack(minOf(base, limit), minContent, 0.0)
            }

            DpTrack.Auto -> {
                ResolvedTrack(maxContent, minContent, 0.0)
            }

            is DpTrack.MinMax -> {
                val minResolved = resolveTrack(track.min, minContent, maxContent, available)
                val maxResolved = resolveTrack(track.max, minContent, maxContent, available)
                if (maxResolved.fr > 0.0) {
                    ResolvedTrack(minResolved.base, minResolved.base, maxResolved.fr)
                } else {
                    val base = maxResolved.base.coerceAtLeast(minResolved.base)
                    ResolvedTrack(base, minResolved.base, 0.0)
                }
            }
        }

    /**
     * Distributes leftover space to fr tracks; tracks whose floor
     * exceeds their share freeze at the floor and the rest re-split.
     */
    private fun distributeFr(
        sizes: DoubleArray,
        floors: DoubleArray,
        frFactors: DoubleArray,
        available: Double,
    ) {
        val frozen = BooleanArray(sizes.size)
        var guard = 0
        while (guard <= sizes.size + 2) {
            guard += 1
            var used = 0.0
            var totalFr = 0.0
            for (i in sizes.indices) {
                when {
                    frozen[i] -> used += sizes[i]
                    frFactors[i] > 0.0 -> totalFr += frFactors[i]
                    else -> used += sizes[i]
                }
            }
            if (totalFr <= 0.0) return
            val free = available - used
            var violated = false
            for (i in sizes.indices) {
                if (frozen[i] || frFactors[i] <= 0.0) continue
                val share = free * frFactors[i] / totalFr
                if (share < floors[i]) {
                    sizes[i] = floors[i]
                    frozen[i] = true
                    violated = true
                } else {
                    sizes[i] = share
                }
            }
            if (!violated) return
        }
    }

    /**
     * Parses a track list such as "120 1fr minmax(80, 2fr) auto 25%".
     * Repeat syntax "repeat(3, 1fr)" expands. Unknown tokens become
     * Auto so parsing never fails hard.
     */
    public fun parseTracks(raw: String): List<DpTrack> {
        val tokens = tokenizeTracks(raw)
        val result = mutableListOf<DpTrack>()
        for (token in tokens) {
            val repeat = Regex("repeat\\((\\d+)\\s*,\\s*(.+)\\)").matchEntire(token)
            if (repeat != null) {
                val times = repeat.groupValues[1].toIntOrNull() ?: 1
                val inner = parseTracks(repeat.groupValues[2])
                repeat(times) { result += inner }
            } else {
                result += parseTrack(token)
            }
        }
        return result
    }

    private fun tokenizeTracks(raw: String): List<String> {
        val tokens = mutableListOf<String>()
        var depth = 0
        val current = StringBuilder()
        for (char in raw.trim()) {
            when {
                char == '(' -> {
                    depth += 1
                    current.append(char)
                }

                char == ')' -> {
                    depth -= 1
                    current.append(char)
                }

                char.isWhitespace() && depth == 0 -> {
                    if (current.isNotEmpty()) {
                        tokens += current.toString()
                        current.clear()
                    }
                }

                else -> {
                    current.append(char)
                }
            }
        }
        if (current.isNotEmpty()) tokens += current.toString()
        return tokens
    }

    /**
     * Parses one track token.
     */
    public fun parseTrack(raw: String): DpTrack {
        val text = raw.trim().lowercase()
        return when {
            text == "auto" -> {
                DpTrack.Auto
            }

            text == "min-content" -> {
                DpTrack.MinContent
            }

            text == "max-content" -> {
                DpTrack.MaxContent
            }

            text.startsWith("minmax(") && text.endsWith(")") -> {
                val inner = text.substring(7, text.length - 1)
                val parts = inner.split(",").map { it.trim() }
                if (parts.size == 2) {
                    DpTrack.MinMax(parseTrack(parts[0]), parseTrack(parts[1]))
                } else {
                    DpTrack.Auto
                }
            }

            text.startsWith("fit-content(") && text.endsWith(")") -> {
                val inner = text.substring(12, text.length - 1)
                DpTrack.FitContent(inner.toDoubleOrNull())
            }

            text == "fit-content" -> {
                DpTrack.FitContent()
            }

            text.endsWith("fr") -> {
                DpTrack.Fr(text.dropLast(2).toDoubleOrNull() ?: 1.0)
            }

            text.endsWith("%") -> {
                DpTrack.Percent((text.dropLast(1).toDoubleOrNull() ?: 0.0) / 100.0)
            }

            text.endsWith("dp") -> {
                DpTrack.Fixed(text.dropLast(2).toDoubleOrNull() ?: 0.0)
            }

            else -> {
                text.toDoubleOrNull()?.let { DpTrack.Fixed(it) } ?: DpTrack.Auto
            }
        }
    }

    /**
     * Renders a track back to spec form.
     */
    public fun renderTrack(track: DpTrack): String =
        when (track) {
            is DpTrack.Fixed -> {
                trimNumber(track.size)
            }

            is DpTrack.Fr -> {
                trimNumber(track.fraction) + "fr"
            }

            is DpTrack.Percent -> {
                trimNumber(track.fraction * 100.0) + "%"
            }

            DpTrack.MinContent -> {
                "min-content"
            }

            DpTrack.MaxContent -> {
                "max-content"
            }

            is DpTrack.FitContent -> {
                track.limit?.let { "fit-content(" + trimNumber(it) + ")" }
                    ?: "fit-content"
            }

            DpTrack.Auto -> {
                "auto"
            }

            is DpTrack.MinMax -> {
                "minmax(" + renderTrack(track.min) + ", " + renderTrack(track.max) + ")"
            }
        }

    private fun trimNumber(value: Double): String =
        if (value == kotlin.math.floor(value)) value.toLong().toString() else value.toString()
}
