package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * Layout debugging: ASCII rendering of placed trees, overflow
 * reports and constraint violation summaries. Used by preview
 * tooling and snapshot tests.
 */
public object DpLayoutDebug {
    /**
     * Indented tree dump with rects, one node per line.
     */
    public fun dumpTree(root: DpPlacedNode2): String {
        val lines = mutableListOf<String>()

        fun walk(
            node: DpPlacedNode2,
            depth: Int,
        ) {
            val indent = "  ".repeat(depth)
            val rect = node.rect
            lines += indent + node.id +
                " [" + format(rect.left) + "," + format(rect.top) +
                " " + format(rect.width) + "x" + format(rect.height) + "]"
            for (child in node.children) walk(child, depth + 1)
        }
        walk(root, 0)
        return lines.joinToString("\n")
    }

    private fun format(value: Double): String =
        if (value == kotlin.math.floor(value)) {
            value.toLong().toString()
        } else {
            DpConverters.formatNumber(value)
        }

    /**
     * Nodes extending beyond [bounds], with overflow per edge.
     */
    public fun overflowReport(
        root: DpPlacedNode2,
        bounds: MtRect,
    ): List<Pair<String, MtRect>> {
        val result = mutableListOf<Pair<String, MtRect>>()
        for (node in root.flatten()) {
            val rect = node.rect
            val overflow =
                MtRect(
                    left = maxOf(0.0, bounds.left - rect.left),
                    top = maxOf(0.0, bounds.top - rect.top),
                    right = maxOf(0.0, rect.right - bounds.right),
                    bottom = maxOf(0.0, rect.bottom - bounds.bottom),
                )
            if (overflow.left > 0.0 ||
                overflow.top > 0.0 ||
                overflow.right > 0.0 ||
                overflow.bottom > 0.0
            ) {
                result += node.id to overflow
            }
        }
        return result
    }

    /**
     * Overlapping sibling pairs, a common layout bug signal.
     * Parent-child containment is not reported.
     */
    public fun overlappingSiblings(root: DpPlacedNode2): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()

        fun walk(node: DpPlacedNode2) {
            for (i in node.children.indices) {
                for (j in i + 1 until node.children.size) {
                    val first = node.children[i]
                    val second = node.children[j]
                    if (first.rect.overlaps(second.rect)) {
                        result += first.id to second.id
                    }
                }
            }
            for (child in node.children) walk(child)
        }
        walk(root)
        return result
    }

    /**
     * ASCII canvas rendering: each node drawn as a labeled box
     * scaled into a character grid. Later nodes paint over earlier.
     */
    public fun asciiRender(
        root: DpPlacedNode2,
        columns: Int = 60,
        rows: Int = 24,
    ): String {
        val bounds = root.rect
        if (bounds.isEmpty || columns <= 0 || rows <= 0) return ""
        val grid = Array(rows) { CharArray(columns) { ' ' } }
        val nodes = root.flatten().drop(1)
        for (node in nodes) {
            val rect = node.rect
            val x0 =
                ((rect.left - bounds.left) / bounds.width * columns)
                    .toInt()
                    .coerceIn(0, columns - 1)
            val x1 =
                ((rect.right - bounds.left) / bounds.width * columns)
                    .toInt()
                    .coerceIn(x0, columns - 1)
            val y0 =
                ((rect.top - bounds.top) / bounds.height * rows)
                    .toInt()
                    .coerceIn(0, rows - 1)
            val y1 =
                ((rect.bottom - bounds.top) / bounds.height * rows)
                    .toInt()
                    .coerceIn(y0, rows - 1)
            for (x in x0..x1) {
                grid[y0][x] = '-'
                grid[y1][x] = '-'
            }
            for (y in y0..y1) {
                grid[y][x0] = '|'
                grid[y][x1] = '|'
            }
            grid[y0][x0] = '+'
            grid[y0][x1] = '+'
            grid[y1][x0] = '+'
            grid[y1][x1] = '+'
            val label = node.id.take(maxOf(0, x1 - x0 - 1))
            for ((offset, char) in label.withIndex()) {
                if (x0 + 1 + offset < columns && y0 + 1 < rows) {
                    grid[y0 + 1][x0 + 1 + offset] = char
                }
            }
        }
        return grid.joinToString("\n") { String(it).trimEnd() }
    }

    /**
     * Summary statistics of a placed tree.
     */
    public fun stats(root: DpPlacedNode2): Map<String, Double> {
        val nodes = root.flatten()
        return mapOf(
            "nodes" to nodes.size.toDouble(),
            "depth" to root.depth.toDouble(),
            "leaves" to nodes.count { it.children.isEmpty() }.toDouble(),
            "area" to root.rect.area,
            "maxChildren" to (nodes.maxOfOrNull { it.children.size } ?: 0).toDouble(),
        )
    }

    /**
     * Rect changes between two placed trees, by node id: the
     * layout-animation and regression-diff input.
     */
    public fun diffPlaced(
        old: DpPlacedNode2,
        new: DpPlacedNode2,
    ): List<Triple<String, MtRect?, MtRect?>> {
        val oldById = old.flatten().associateBy { it.id }
        val newById = new.flatten().associateBy { it.id }
        val result = mutableListOf<Triple<String, MtRect?, MtRect?>>()
        for (id in (oldById.keys + newById.keys).sorted()) {
            val oldRect = oldById[id]?.rect
            val newRect = newById[id]?.rect
            if (oldRect != newRect) result += Triple(id, oldRect, newRect)
        }
        return result
    }
}
