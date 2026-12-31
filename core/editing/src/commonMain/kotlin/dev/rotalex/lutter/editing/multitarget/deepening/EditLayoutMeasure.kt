package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Constraints passed down during measurement: min and max width and height.
 * Infinite maxima are represented by [UNBOUNDED].
 */
public data class EdConstraints(
    val minWidth: Double = 0.0,
    val maxWidth: Double = UNBOUNDED,
    val minHeight: Double = 0.0,
    val maxHeight: Double = UNBOUNDED,
) {
    /**
     * True when width is bounded above.
     */
    val hasBoundedWidth: Boolean get() = maxWidth < UNBOUNDED

    /**
     * True when height is bounded above.
     */
    val hasBoundedHeight: Boolean get() = maxHeight < UNBOUNDED

    /**
     * Size coerced into these constraints.
     */
    public fun constrain(size: EdSize): EdSize =
        EdSize(
            size.width.coerceIn(minWidth, max(maxWidth, minWidth)),
            size.height.coerceIn(minHeight, max(maxHeight, minHeight)),
        )

    /**
     * Constraints loosened to zero minima, keeping maxima.
     */
    public fun loosened(): EdConstraints = copy(minWidth = 0.0, minHeight = 0.0)

    /**
     * Constraints shrunk by insets, for padded containers.
     */
    public fun deflated(insets: EdInsets): EdConstraints =
        EdConstraints(
            minWidth = max(0.0, minWidth - insets.horizontal),
            maxWidth =
                if (hasBoundedWidth) {
                    max(0.0, maxWidth - insets.horizontal)
                } else {
                    UNBOUNDED
                },
            minHeight = max(0.0, minHeight - insets.vertical),
            maxHeight =
                if (hasBoundedHeight) {
                    max(0.0, maxHeight - insets.vertical)
                } else {
                    UNBOUNDED
                },
        )

    public companion object {
        /**
         * Sentinel for an unbounded maximum.
         */
        public const val UNBOUNDED: Double = 1e9

        /**
         * Tight constraints forcing exactly [size].
         */
        public fun tight(size: EdSize): EdConstraints = EdConstraints(size.width, size.width, size.height, size.height)
    }
}

/**
 * Text measurement estimation without a font engine.
 *
 * Average glyph advance factors per character class approximate real fonts
 * closely enough for editor layout previews and overflow warnings; the
 * estimate is documented as approximate wherever it surfaces.
 */
public object EdTextMeasure {
    private fun advanceFactor(ch: Char): Double =
        when {
            ch == ' ' -> 0.28
            ch in "iljtf.,:;!|'" -> 0.32
            ch in "mwMW" -> 0.92
            ch.isUpperCase() -> 0.72
            ch.isDigit() -> 0.56
            ch.code > 0x2E7F -> 1.0
            else -> 0.52
        }

    /**
     * Estimated single-line width of [text] at [fontSize], with optional
     * letter spacing and bold widening.
     */
    public fun measureWidth(
        text: String,
        fontSize: Double,
        letterSpacing: Double = 0.0,
        bold: Boolean = false,
    ): Double {
        val factor = if (bold) 1.06 else 1.0
        var width = 0.0
        for (ch in text) {
            width += advanceFactor(ch) * fontSize * factor + letterSpacing
        }
        return width
    }

    /**
     * Greedy word wrap of [text] into lines of at most [maxWidth].
     * Words longer than the line are hard-split.
     */
    public fun wrap(
        text: String,
        fontSize: Double,
        maxWidth: Double,
        letterSpacing: Double = 0.0,
        bold: Boolean = false,
    ): List<String> {
        if (text.isEmpty()) return listOf("")
        if (maxWidth <= 0.0) return listOf(text)
        val lines = mutableListOf<String>()
        for (paragraph in text.split("\n")) {
            var current = StringBuilder()
            for (word in paragraph.split(" ")) {
                val candidate =
                    if (current.isEmpty()) {
                        word
                    } else {
                        current.toString() + " " + word
                    }
                if (measureWidth(candidate, fontSize, letterSpacing, bold) <= maxWidth) {
                    current = StringBuilder(candidate)
                } else {
                    if (current.isNotEmpty()) {
                        lines.add(current.toString())
                    }
                    var remaining = word
                    while (measureWidth(remaining, fontSize, letterSpacing, bold) >
                        maxWidth &&
                        remaining.length > 1
                    ) {
                        var cut = remaining.length - 1
                        while (cut > 1 &&
                            measureWidth(
                                remaining.substring(0, cut),
                                fontSize,
                                letterSpacing,
                                bold,
                            ) > maxWidth
                        ) {
                            cut -= 1
                        }
                        lines.add(remaining.substring(0, cut))
                        remaining = remaining.substring(cut)
                    }
                    current = StringBuilder(remaining)
                }
            }
            lines.add(current.toString())
        }
        return lines
    }

    /**
     * Estimated height of wrapped text.
     */
    public fun measureHeight(
        text: String,
        fontSize: Double,
        maxWidth: Double,
        lineHeight: Double = 0.0,
        maxLines: Int = Int.MAX_VALUE,
    ): Double {
        val lines = wrap(text, fontSize, maxWidth).size
        val effectiveLines = min(lines, max(1, maxLines))
        val perLine = if (lineHeight > 0.0) lineHeight else fontSize * 1.25
        return effectiveLines * perLine
    }

    /**
     * True when text overflows [maxLines] at [maxWidth].
     */
    public fun overflows(
        text: String,
        fontSize: Double,
        maxWidth: Double,
        maxLines: Int,
    ): Boolean = wrap(text, fontSize, maxWidth).size > maxLines

    /**
     * Ellipsized text fitting [maxWidth] on one line.
     */
    public fun ellipsize(
        text: String,
        fontSize: Double,
        maxWidth: Double,
    ): String {
        if (measureWidth(text, fontSize) <= maxWidth) return text
        var end = text.length
        while (end > 0 &&
            measureWidth(text.substring(0, end) + "…", fontSize) > maxWidth
        ) {
            end -= 1
        }
        return text.substring(0, end).trimEnd() + "…"
    }
}

/**
 * Flex distribution mathematics shared by row and column measurement.
 */
public object EdFlexMath {
    /**
     * Distributes [available] space among weighted children after fixed
     * sizes are subtracted; returns each child main-axis size.
     */
    public fun distribute(
        available: Double,
        fixedSizes: List<Double>,
        weights: List<Double>,
        gap: Double = 0.0,
    ): List<Double> {
        val count = fixedSizes.size
        if (count == 0) return emptyList()
        val totalGap = gap * max(0, count - 1)
        val fixedTotal = fixedSizes.sum()
        val weightTotal = weights.sum()
        val remaining = max(0.0, available - fixedTotal - totalGap)
        return fixedSizes.mapIndexed { index, fixed ->
            val weight = weights.getOrNull(index) ?: 0.0
            if (weight > 0.0 && weightTotal > 0.0) {
                fixed + remaining * weight / weightTotal
            } else {
                fixed
            }
        }
    }

    /**
     * Main-axis offsets for an arrangement: start, center, end,
     * spaceBetween, spaceAround or spaceEvenly.
     */
    public fun arrangementOffsets(
        containerSize: Double,
        childSizes: List<Double>,
        arrangement: String,
        gap: Double = 0.0,
    ): List<Double> {
        if (childSizes.isEmpty()) return emptyList()
        val totalChildren = childSizes.sum()
        val free = max(0.0, containerSize - totalChildren)
        val count = childSizes.size
        val (leading, between) =
            when (arrangement) {
                "center" -> {
                    (free - gap * (count - 1)) / 2.0 to gap
                }

                "end" -> {
                    (free - gap * (count - 1)) to gap
                }

                "spaceBetween" -> {
                    0.0 to if (count > 1) free / (count - 1) else 0.0
                }

                "spaceAround" -> {
                    val unit = free / count
                    unit / 2.0 to unit
                }

                "spaceEvenly" -> {
                    val unit = free / (count + 1)
                    unit to unit
                }

                else -> {
                    0.0 to gap
                }
            }
        val offsets = mutableListOf<Double>()
        var cursor = max(0.0, leading)
        for (size in childSizes) {
            offsets.add(cursor)
            cursor += size + between
        }
        return offsets
    }

    /**
     * Cross-axis offset for an alignment inside [containerSize].
     */
    public fun alignmentOffset(
        containerSize: Double,
        childSize: Double,
        alignment: String,
    ): Double =
        when (alignment) {
            "center" -> (containerSize - childSize) / 2.0
            "end" -> containerSize - childSize
            else -> 0.0
        }

    /**
     * Number of grid columns fitting [availableWidth] with minimum cell
     * width and gap, the adaptive grid formula.
     */
    public fun adaptiveColumns(
        availableWidth: Double,
        minCellWidth: Double,
        gap: Double = 0.0,
    ): Int {
        if (minCellWidth <= 0.0) return 1
        val columns = ((availableWidth + gap) / (minCellWidth + gap)).toInt()
        return max(1, columns)
    }

    /**
     * Grid cell width for [columns] across [availableWidth].
     */
    public fun gridCellWidth(
        availableWidth: Double,
        columns: Int,
        gap: Double = 0.0,
    ): Double {
        if (columns <= 0) return availableWidth
        return max(0.0, (availableWidth - gap * (columns - 1)) / columns)
    }

    /**
     * Rows needed for [itemCount] items in [columns] columns.
     */
    public fun gridRows(
        itemCount: Int,
        columns: Int,
    ): Int {
        if (columns <= 0 || itemCount <= 0) return 0
        return ceil(itemCount.toDouble() / columns).toInt()
    }
}

/**
 * Estimated layout pass producing a rectangle per node.
 *
 * The estimator understands rows, columns, boxes, padding, gaps, weights,
 * fill flags and text measurement; other kinds take declared sizes or
 * intrinsic defaults. It exists so selection, snapping and alignment have
 * geometry before a real renderer runs.
 */
public object EdLayoutEstimator {
    private fun numberProp(
        node: MtNode,
        name: String,
    ): Double? = (node.prop(name) as? MtValue.Number)?.value

    private fun paddingOf(node: MtNode): EdInsets {
        val padding = numberProp(node, "padding") ?: return EdInsets.ZERO
        return EdInsets.all(padding)
    }

    /**
     * Intrinsic size estimate of a node under [constraints], without
     * placing children.
     */
    public fun measure(
        node: MtNode,
        constraints: EdConstraints,
    ): EdSize {
        val declaredWidth = numberProp(node, "width")
        val declaredHeight = numberProp(node, "height")
        val padding = paddingOf(node)
        val inner = constraints.deflated(padding)
        val content =
            when (node.kind) {
                "Text" -> {
                    val text = node.textProp("text").ifEmpty { node.textProp("label") }
                    val fontSize = numberProp(node, "fontSize") ?: 14.0
                    val maxWidth =
                        if (inner.hasBoundedWidth) {
                            inner.maxWidth
                        } else {
                            EdTextMeasure.measureWidth(text, fontSize)
                        }
                    val width =
                        min(
                            EdTextMeasure.measureWidth(text, fontSize),
                            maxWidth,
                        )
                    EdSize(
                        width,
                        EdTextMeasure.measureHeight(text, fontSize, maxWidth),
                    )
                }

                "Button", "Chip" -> {
                    val label = node.textProp("label").ifEmpty { node.textProp("text") }
                    val fontSize = numberProp(node, "fontSize") ?: 14.0
                    EdSize(
                        EdTextMeasure.measureWidth(label, fontSize) + 32.0,
                        if (node.kind == "Chip") 32.0 else 48.0,
                    )
                }

                "Icon" -> {
                    EdSize(24.0, 24.0)
                }

                "Avatar" -> {
                    EdSize(40.0, 40.0)
                }

                "Image" -> {
                    EdSize(declaredWidth ?: 160.0, declaredHeight ?: 120.0)
                }

                "Spacer" -> {
                    EdSize(declaredWidth ?: 8.0, declaredHeight ?: 8.0)
                }

                "Divider" -> {
                    EdSize(
                        if (inner.hasBoundedWidth) inner.maxWidth else 100.0,
                        declaredHeight ?: 1.0,
                    )
                }

                "TextField" -> {
                    EdSize(
                        if (inner.hasBoundedWidth) inner.maxWidth else 240.0,
                        56.0,
                    )
                }

                "Switch" -> {
                    EdSize(52.0, 32.0)
                }

                "Checkbox" -> {
                    EdSize(40.0, 40.0)
                }

                "Slider" -> {
                    EdSize(
                        if (inner.hasBoundedWidth) inner.maxWidth else 200.0,
                        48.0,
                    )
                }

                "Fab" -> {
                    EdSize(56.0, 56.0)
                }

                "Progress" -> {
                    EdSize(
                        if (inner.hasBoundedWidth) inner.maxWidth else 200.0,
                        4.0,
                    )
                }

                "Badge" -> {
                    EdSize(20.0, 20.0)
                }

                "Column", "List", "Scroll" -> {
                    measureColumn(node, inner)
                }

                "Row", "Tabs" -> {
                    measureRow(node, inner)
                }

                "Grid" -> {
                    measureGrid(node, inner)
                }

                else -> {
                    measureBox(node, inner)
                }
            }
        var width = declaredWidth ?: (content.width + padding.horizontal)
        var height = declaredHeight ?: (content.height + padding.vertical)
        if (node.boolProp("fillMaxWidth") && constraints.hasBoundedWidth) {
            width = constraints.maxWidth
        }
        if (node.boolProp("fillMaxHeight") && constraints.hasBoundedHeight) {
            height = constraints.maxHeight
        }
        val minWidth = numberProp(node, "minWidth") ?: 0.0
        val minHeight = numberProp(node, "minHeight") ?: 0.0
        val maxWidth = numberProp(node, "maxWidth") ?: EdConstraints.UNBOUNDED
        val maxHeight = numberProp(node, "maxHeight") ?: EdConstraints.UNBOUNDED
        width = width.coerceIn(minWidth, max(maxWidth, minWidth))
        height = height.coerceIn(minHeight, max(maxHeight, minHeight))
        return constraints.constrain(EdSize(width, height))
    }

    private fun measureColumn(
        node: MtNode,
        constraints: EdConstraints,
    ): EdSize {
        val gap = numberProp(node, "gap") ?: 0.0
        var width = 0.0
        var height = 0.0
        node.children.forEachIndexed { index, child ->
            val size = measure(child, constraints.loosened())
            width = max(width, size.width)
            height += size.height
            if (index > 0) height += gap
        }
        return EdSize(width, height)
    }

    private fun measureRow(
        node: MtNode,
        constraints: EdConstraints,
    ): EdSize {
        val gap = numberProp(node, "gap") ?: 0.0
        var width = 0.0
        var height = 0.0
        node.children.forEachIndexed { index, child ->
            val size = measure(child, constraints.loosened())
            height = max(height, size.height)
            width += size.width
            if (index > 0) width += gap
        }
        return EdSize(width, height)
    }

    private fun measureGrid(
        node: MtNode,
        constraints: EdConstraints,
    ): EdSize {
        val columns = (numberProp(node, "columns") ?: 2.0).toInt().coerceAtLeast(1)
        val gap = numberProp(node, "gap") ?: 8.0
        val rows = EdFlexMath.gridRows(node.children.size, columns)
        val cellSizes = node.children.map { measure(it, constraints.loosened()) }
        val cellWidth = cellSizes.maxOfOrNull { it.width } ?: 0.0
        val cellHeight = cellSizes.maxOfOrNull { it.height } ?: 0.0
        return EdSize(
            columns * cellWidth + gap * max(0, columns - 1),
            rows * cellHeight + gap * max(0, rows - 1),
        )
    }

    private fun measureBox(
        node: MtNode,
        constraints: EdConstraints,
    ): EdSize {
        var width = 0.0
        var height = 0.0
        for (child in node.children) {
            val size = measure(child, constraints.loosened())
            width = max(width, size.width)
            height = max(height, size.height)
        }
        return EdSize(width, height)
    }

    /**
     * Places the tree inside [bounds], returning a rectangle per node id.
     */
    public fun layout(
        root: MtNode,
        bounds: EdRect,
    ): Map<MtId, EdRect> {
        val result = mutableMapOf<MtId, EdRect>()
        place(root, bounds, result)
        return result
    }

    private fun place(
        node: MtNode,
        rect: EdRect,
        out: MutableMap<MtId, EdRect>,
    ) {
        out[node.id] = rect
        if (node.children.isEmpty()) return
        val padding = paddingOf(node)
        val inner = padding.applyTo(rect)
        val gap = numberProp(node, "gap") ?: 0.0
        when (node.kind) {
            "Column", "List", "Scroll" -> {
                placeColumn(node, inner, gap, out)
            }

            "Row", "Tabs" -> {
                placeRow(node, inner, gap, out)
            }

            "Grid" -> {
                placeGrid(node, inner, gap, out)
            }

            else -> {
                for (child in node.children) {
                    val size =
                        measure(
                            child,
                            EdConstraints(
                                maxWidth = inner.width,
                                maxHeight = inner.height,
                            ),
                        )
                    val offsetX = numberProp(child, "offsetX") ?: 0.0
                    val offsetY = numberProp(child, "offsetY") ?: 0.0
                    place(
                        child,
                        EdRect(
                            inner.left + offsetX,
                            inner.top + offsetY,
                            size.width,
                            size.height,
                        ),
                        out,
                    )
                }
            }
        }
    }

    private fun placeColumn(
        node: MtNode,
        inner: EdRect,
        gap: Double,
        out: MutableMap<MtId, EdRect>,
    ) {
        val constraints =
            EdConstraints(
                maxWidth = inner.width,
                maxHeight = EdConstraints.UNBOUNDED,
            )
        val sizes = node.children.map { measure(it, constraints) }
        val weights = node.children.map { numberProp(it, "weight") ?: 0.0 }
        val heights =
            EdFlexMath.distribute(
                inner.height,
                sizes.mapIndexed { index, size ->
                    if (weights[index] > 0.0) 0.0 else size.height
                },
                weights,
                gap,
            )
        val arrangement = node.textProp("arrangement").ifEmpty { "start" }
        val offsets =
            EdFlexMath.arrangementOffsets(
                inner.height,
                heights,
                arrangement,
                gap,
            )
        val alignment = node.textProp("alignment").ifEmpty { "start" }
        node.children.forEachIndexed { index, child ->
            val width =
                if (child.boolProp("fillMaxWidth")) {
                    inner.width
                } else {
                    min(sizes[index].width, inner.width)
                }
            val x =
                inner.left +
                    EdFlexMath.alignmentOffset(
                        inner.width,
                        width,
                        alignment,
                    )
            place(
                child,
                EdRect(x, inner.top + offsets[index], width, heights[index]),
                out,
            )
        }
    }

    private fun placeRow(
        node: MtNode,
        inner: EdRect,
        gap: Double,
        out: MutableMap<MtId, EdRect>,
    ) {
        val constraints =
            EdConstraints(
                maxWidth = EdConstraints.UNBOUNDED,
                maxHeight = inner.height,
            )
        val sizes = node.children.map { measure(it, constraints) }
        val weights = node.children.map { numberProp(it, "weight") ?: 0.0 }
        val widths =
            EdFlexMath.distribute(
                inner.width,
                sizes.mapIndexed { index, size ->
                    if (weights[index] > 0.0) 0.0 else size.width
                },
                weights,
                gap,
            )
        val arrangement = node.textProp("arrangement").ifEmpty { "start" }
        val offsets =
            EdFlexMath.arrangementOffsets(
                inner.width,
                widths,
                arrangement,
                gap,
            )
        val alignment = node.textProp("alignment").ifEmpty { "start" }
        node.children.forEachIndexed { index, child ->
            val height =
                if (child.boolProp("fillMaxHeight")) {
                    inner.height
                } else {
                    min(sizes[index].height, inner.height)
                }
            val y =
                inner.top +
                    EdFlexMath.alignmentOffset(
                        inner.height,
                        height,
                        alignment,
                    )
            place(
                child,
                EdRect(inner.left + offsets[index], y, widths[index], height),
                out,
            )
        }
    }

    private fun placeGrid(
        node: MtNode,
        inner: EdRect,
        gap: Double,
        out: MutableMap<MtId, EdRect>,
    ) {
        val columns = (numberProp(node, "columns") ?: 2.0).toInt().coerceAtLeast(1)
        val cellWidth = EdFlexMath.gridCellWidth(inner.width, columns, gap)
        val rows = EdFlexMath.gridRows(node.children.size, columns)
        val cellHeight =
            if (rows > 0) {
                max(0.0, (inner.height - gap * (rows - 1)) / rows)
            } else {
                0.0
            }
        node.children.forEachIndexed { index, child ->
            val column = index % columns
            val row = index / columns
            place(
                child,
                EdRect(
                    inner.left + column * (cellWidth + gap),
                    inner.top + row * (cellHeight + gap),
                    cellWidth,
                    cellHeight,
                ),
                out,
            )
        }
    }

    /**
     * Overflow report: nodes whose estimated size exceeds their parent
     * inner bounds, the editor early warning for clipped content.
     */
    public fun overflowNodes(
        root: MtNode,
        bounds: EdRect,
    ): List<MtId> {
        val rects = layout(root, bounds)
        val result = mutableListOf<MtId>()

        fun walk(
            node: MtNode,
            parentRect: EdRect?,
        ) {
            val rect = rects[node.id]
            if (rect != null &&
                parentRect != null &&
                (
                    rect.right > parentRect.right + 0.5 ||
                        rect.bottom > parentRect.bottom + 0.5
                )
            ) {
                result.add(node.id)
            }
            node.children.forEach { walk(it, rect) }
        }
        walk(root, null)
        return result
    }
}
