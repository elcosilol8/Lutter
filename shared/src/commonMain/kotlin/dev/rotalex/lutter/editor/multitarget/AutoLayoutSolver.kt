package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.max
import kotlin.math.min

/** Constraints passed down during measurement; infinity means unbounded. */
public data class MtConstraints(
    val minWidth: Double = 0.0,
    val maxWidth: Double = Double.POSITIVE_INFINITY,
    val minHeight: Double = 0.0,
    val maxHeight: Double = Double.POSITIVE_INFINITY,
) {
    public fun clamp(size: MtSize): MtSize =
        MtSize(
            size.width.coerceIn(minWidth, maxWidth),
            size.height.coerceIn(minHeight, maxHeight),
        )

    public fun deflate(insets: MtInsets): MtConstraints =
        MtConstraints(
            minWidth = max(0.0, minWidth - insets.horizontal),
            maxWidth = max(0.0, maxWidth - insets.horizontal),
            minHeight = max(0.0, minHeight - insets.vertical),
            maxHeight = max(0.0, maxHeight - insets.vertical),
        )

    val hasBoundedWidth: Boolean get() = maxWidth.isFinite()
    val hasBoundedHeight: Boolean get() = maxHeight.isFinite()

    public companion object {
        public fun tight(size: MtSize): MtConstraints = MtConstraints(size.width, size.width, size.height, size.height)

        public fun loose(size: MtSize): MtConstraints = MtConstraints(0.0, size.width, 0.0, size.height)

        public val UNBOUNDED: MtConstraints = MtConstraints()
    }
}

/** One placed node: final rect plus the measured content size. */
public data class MtPlacedNode(
    val id: MtId,
    val kind: String,
    val rect: MtRect,
    val depth: Int,
    val parentId: MtId?,
    val paintOrder: Int,
) {
    public fun toHitNode(): MtHitNode =
        MtHitNode(
            id = id,
            kind = kind,
            bounds = rect,
            depth = depth,
            paintOrder = paintOrder,
            parentId = parentId,
            interactive = kind != "Spacer" && kind != "Divider",
        )
}

/** Layout problem found while solving, tied to a node. */
public data class MtLayoutIssue(
    val code: String,
    val nodeId: MtId,
    val message: String,
    val overflow: Double = 0.0,
)

/** Complete solver output: placements, issues and the root size. */
public data class MtLayoutResult(
    val placed: List<MtPlacedNode>,
    val issues: List<MtLayoutIssue>,
    val rootSize: MtSize,
) {
    private val byId: Map<MtId, MtPlacedNode> = placed.associateBy { it.id }

    public fun rectOf(id: MtId): MtRect? = byId[id]?.rect

    public fun placedOf(id: MtId): MtPlacedNode? = byId[id]

    val hasOverflow: Boolean get() = issues.any { it.overflow > 0.0 }
    val totalOverflow: Double get() = issues.sumOf { it.overflow }

    /** Hit nodes for selection, in paint order. */
    public fun hitNodes(): List<MtHitNode> = placed.map { it.toHitNode() }

    /** Issues for one node. */
    public fun issuesFor(id: MtId): List<MtLayoutIssue> = issues.filter { it.nodeId == id }
}

/**
 * Auto-layout solver (pending idea 12).
 *
 * Two passes: measure bottom-up under constraints, then place top-down.
 * Supports vertical and horizontal stacks with gap, padding, arrangement,
 * cross alignment, fill weights with min and max clamps, wrapping rows,
 * stacks (Box) with per-child alignment, and grids with equal columns.
 * Overflow, fill-in-scroll and touch-target problems are reported as
 * issues instead of silently clipping.
 */
public object MtAutoLayoutSolver {
    /** Solves [root] inside [available] and returns placements. */
    public fun solve(
        root: MtLayoutNode,
        available: MtSize,
    ): MtLayoutResult {
        val issues = mutableListOf<MtLayoutIssue>()
        val measured = measure(root, MtConstraints.loose(available), issues)
        val rootSize =
            MtSize(
                when (root.widthSizing.mode) {
                    MtSizeMode.FILL -> available.width
                    else -> min(measured.width, available.width)
                },
                when (root.heightSizing.mode) {
                    MtSizeMode.FILL -> available.height
                    else -> min(measured.height, available.height)
                },
            )
        val placed = mutableListOf<MtPlacedNode>()
        var paintOrder = 0

        fun place(
            node: MtLayoutNode,
            rect: MtRect,
            depth: Int,
            parentId: MtId?,
        ) {
            placed.add(MtPlacedNode(node.id, node.kind, rect, depth, parentId, paintOrder))
            paintOrder++
            val layout = node.layout ?: return
            val content = rect.deflate(layout.padding)
            val childRects = arrangeChildren(node, layout, content, issues)
            val children = orderedChildren(node, layout)
            for ((child, childRect) in children.zip(childRects)) {
                place(child, childRect, depth + 1, node.id)
            }
        }
        place(root, MtRect(0.0, 0.0, rootSize.width, rootSize.height), 0, null)
        checkTouchTargets(root, placed, issues)
        return MtLayoutResult(placed, issues, rootSize)
    }

    private fun orderedChildren(
        node: MtLayoutNode,
        layout: MtAutoLayout,
    ): List<MtLayoutNode> {
        val visible = node.visibleChildren
        return if (layout.reverse) visible.reversed() else visible
    }

    private fun checkTouchTargets(
        root: MtLayoutNode,
        placed: List<MtPlacedNode>,
        issues: MutableList<MtLayoutIssue>,
    ) {
        for (node in placed) {
            if (node.kind in MT_INTERACTIVE_KINDS && mtBelowTouchTarget(node.rect.size)) {
                issues.add(
                    MtLayoutIssue(
                        "MT010",
                        node.id,
                        node.kind + " touch target " + mtFormatSize(node.rect.size) +
                            " is below 48 x 48",
                    ),
                )
            }
        }
    }

    /**
     * Measures [node] under [constraints]. Containers measure children
     * first; leaves use text measurement or intrinsic sizes. Sizing modes
     * and clamps apply after content measurement.
     */
    public fun measure(
        node: MtLayoutNode,
        constraints: MtConstraints,
        issues: MutableList<MtLayoutIssue> = mutableListOf(),
    ): MtSize {
        val layout = node.layout
        val content: MtSize =
            if (layout == null || node.visibleChildren.isEmpty()) {
                leafContentSize(node, constraints)
            } else {
                containerContentSize(node, layout, constraints, issues)
            }
        var width = node.widthSizing.baseSize(content.width)
        var height = node.heightSizing.baseSize(content.height)
        if (node.aspectRatio > 0.0) {
            val adjusted = mtApplyAspect(MtSize(width, height), node.aspectRatio)
            width = adjusted.width
            height = adjusted.height
        }
        return constraints.clamp(MtSize(width, height))
    }

    private fun leafContentSize(
        node: MtLayoutNode,
        constraints: MtConstraints,
    ): MtSize {
        if (node.text.isNotEmpty()) {
            val maxWidth =
                if (constraints.hasBoundedWidth) {
                    constraints.maxWidth
                } else {
                    Double.POSITIVE_INFINITY
                }
            val textSize = MtTextMeasure.measure(node.text, node.fontSize, maxWidth)
            val intrinsic = MtIntrinsicSizes.forKind(node.kind)
            return when (node.kind) {
                "Text" -> {
                    textSize
                }

                "Button", "Chip" -> {
                    MtSize(
                        max(intrinsic.width, textSize.width + 32.0),
                        max(intrinsic.height, textSize.height + 16.0),
                    )
                }

                "TextField" -> {
                    MtSize(
                        max(intrinsic.width, textSize.width + 24.0),
                        intrinsic.height,
                    )
                }

                else -> {
                    MtSize(
                        max(intrinsic.width, textSize.width),
                        max(intrinsic.height, textSize.height),
                    )
                }
            }
        }
        return node.intrinsic ?: MtIntrinsicSizes.forKind(node.kind)
    }

    private fun containerContentSize(
        node: MtLayoutNode,
        layout: MtAutoLayout,
        constraints: MtConstraints,
        issues: MutableList<MtLayoutIssue>,
    ): MtSize {
        val inner = constraints.deflate(layout.padding)
        val children = orderedChildren(node, layout)
        val childSizes =
            children.map { child ->
                val size = measure(child, inner, issues)
                MtSize(
                    size.width + child.margin.horizontal,
                    size.height + child.margin.vertical,
                )
            }
        val content =
            when (layout.direction) {
                MtLayoutDirection.VERTICAL -> {
                    MtSize(
                        childSizes.maxOfOrNull { it.width } ?: 0.0,
                        mtStackExtent(childSizes.map { it.height }, layout.gap),
                    )
                }

                MtLayoutDirection.HORIZONTAL -> {
                    if (layout.wrap && inner.hasBoundedWidth) {
                        wrappedSize(childSizes, layout.gap, inner.maxWidth)
                    } else {
                        MtSize(
                            mtStackExtent(childSizes.map { it.width }, layout.gap),
                            childSizes.maxOfOrNull { it.height } ?: 0.0,
                        )
                    }
                }

                MtLayoutDirection.STACK -> {
                    mtMaxSize(childSizes)
                }

                MtLayoutDirection.GRID -> {
                    val columns = layout.gridColumns
                    val rows = mtGridRows(childSizes.size, columns)
                    val cellWidth = childSizes.maxOfOrNull { it.width } ?: 0.0
                    val cellHeight = childSizes.maxOfOrNull { it.height } ?: 0.0
                    MtSize(
                        cellWidth * columns + layout.gap * (columns - 1),
                        cellHeight * rows + layout.gap * max(0, rows - 1),
                    )
                }
            }
        return content.outsetBy(layout.padding)
    }

    private fun wrappedSize(
        childSizes: List<MtSize>,
        gap: Double,
        maxWidth: Double,
    ): MtSize {
        var lineWidth = 0.0
        var lineHeight = 0.0
        var totalHeight = 0.0
        var widest = 0.0
        for (size in childSizes) {
            val needed = if (lineWidth == 0.0) size.width else lineWidth + gap + size.width
            if (needed > maxWidth && lineWidth > 0.0) {
                widest = max(widest, lineWidth)
                totalHeight += lineHeight + gap
                lineWidth = size.width
                lineHeight = size.height
            } else {
                lineWidth = needed
                lineHeight = max(lineHeight, size.height)
            }
        }
        widest = max(widest, lineWidth)
        totalHeight += lineHeight
        return MtSize(widest, totalHeight)
    }

    /**
     * Computes child rects inside [content] for one container. Fill
     * children share leftover main-axis space by weight after fixed and
     * hug children are measured; arrangement distributes any remaining
     * space when nothing fills.
     */
    public fun arrangeChildren(
        node: MtLayoutNode,
        layout: MtAutoLayout,
        content: MtRect,
        issues: MutableList<MtLayoutIssue> = mutableListOf(),
    ): List<MtRect> {
        val children = orderedChildren(node, layout)
        if (children.isEmpty()) return emptyList()
        return when (layout.direction) {
            MtLayoutDirection.VERTICAL -> {
                arrangeLinear(node, layout, content, children, true, issues)
            }

            MtLayoutDirection.HORIZONTAL -> {
                if (layout.wrap) {
                    arrangeWrapped(node, layout, content, children, issues)
                } else {
                    arrangeLinear(node, layout, content, children, false, issues)
                }
            }

            MtLayoutDirection.STACK -> {
                arrangeStack(layout, content, children)
            }

            MtLayoutDirection.GRID -> {
                arrangeGrid(layout, content, children)
            }
        }
    }

    private fun arrangeLinear(
        node: MtLayoutNode,
        layout: MtAutoLayout,
        content: MtRect,
        children: List<MtLayoutNode>,
        vertical: Boolean,
        issues: MutableList<MtLayoutIssue>,
    ): List<MtRect> {
        val mainAvailable = if (vertical) content.height else content.width
        val crossAvailable = if (vertical) content.width else content.height
        val measured =
            children.map { child ->
                measure(
                    child,
                    MtConstraints(
                        maxWidth = if (vertical) crossAvailable else Double.POSITIVE_INFINITY,
                        maxHeight = if (vertical) Double.POSITIVE_INFINITY else crossAvailable,
                    ),
                    issues,
                )
            }
        val mainSizes = DoubleArray(children.size)
        val crossSizes = DoubleArray(children.size)
        var usedMain = layout.gap * (children.size - 1)
        var fillWeight = 0.0
        for (i in children.indices) {
            val child = children[i]
            val marginMain = if (vertical) child.margin.vertical else child.margin.horizontal
            val sizing = if (vertical) child.heightSizing else child.widthSizing
            val contentMain = if (vertical) measured[i].height else measured[i].width
            if (sizing.mode == MtSizeMode.FILL) {
                fillWeight += sizing.weight
                mainSizes[i] = sizing.clamp(sizing.min)
            } else {
                mainSizes[i] = sizing.baseSize(contentMain)
            }
            usedMain += mainSizes[i] + marginMain
            val crossSizing = if (vertical) child.widthSizing else child.heightSizing
            val contentCross = if (vertical) measured[i].width else measured[i].height
            crossSizes[i] =
                when {
                    crossSizing.mode == MtSizeMode.FILL -> {
                        crossAvailable -
                            if (vertical) child.margin.horizontal else child.margin.vertical
                    }

                    vertical && layout.alignH == MtAlignH.STRETCH -> {
                        crossAvailable - child.margin.horizontal
                    }

                    !vertical && layout.alignV == MtAlignV.STRETCH -> {
                        crossAvailable - child.margin.vertical
                    }

                    else -> {
                        crossSizing.baseSize(contentCross)
                    }
                }.coerceAtLeast(0.0)
        }
        var free = mainAvailable - usedMain
        if (free > 0.0 && fillWeight > 0.0) {
            for (i in children.indices) {
                val sizing =
                    if (vertical) {
                        children[i].heightSizing
                    } else {
                        children[i].widthSizing
                    }
                if (sizing.mode == MtSizeMode.FILL) {
                    val share = free * sizing.weight / fillWeight
                    mainSizes[i] = sizing.clamp(mainSizes[i] + share)
                }
            }
            free = mainAvailable - layout.gap * (children.size - 1) -
                children.indices.sumOf { i ->
                    mainSizes[i] +
                        if (vertical) {
                            children[i].margin.vertical
                        } else {
                            children[i].margin.horizontal
                        }
                }
        }
        if (free < -0.5) {
            issues.add(
                MtLayoutIssue(
                    "MT008",
                    node.id,
                    "Content overflows " + node.kind + " by " +
                        mtFormatNumber(-free) + " units",
                    overflow = -free,
                ),
            )
        }
        val spacing = arrangementSpacing(layout.arrangement, free, children.size, layout.gap)
        var cursor = (if (vertical) content.top else content.left) + spacing.leading
        val rects = mutableListOf<MtRect>()
        for (i in children.indices) {
            val child = children[i]
            val marginMainStart = if (vertical) child.margin.top else child.margin.left
            val marginMainEnd = if (vertical) child.margin.bottom else child.margin.right
            val mainPos = cursor + marginMainStart
            val crossPos =
                crossPosition(
                    layout,
                    vertical,
                    content,
                    crossSizes[i],
                    child,
                )
            rects.add(
                if (vertical) {
                    MtRect(crossPos, mainPos, crossSizes[i], mainSizes[i])
                } else {
                    MtRect(mainPos, crossPos, mainSizes[i], crossSizes[i])
                },
            )
            cursor = mainPos + mainSizes[i] + marginMainEnd + spacing.between
        }
        return rects
    }

    private fun crossPosition(
        layout: MtAutoLayout,
        vertical: Boolean,
        content: MtRect,
        crossSize: Double,
        child: MtLayoutNode,
    ): Double =
        if (vertical) {
            val available = content.width - child.margin.horizontal
            val offset =
                when (layout.alignH) {
                    MtAlignH.START, MtAlignH.STRETCH -> 0.0
                    MtAlignH.CENTER, MtAlignH.BASELINE -> (available - crossSize) / 2.0
                    MtAlignH.END -> available - crossSize
                }
            content.left + child.margin.left + max(0.0, offset)
        } else {
            val available = content.height - child.margin.vertical
            val offset =
                when (layout.alignV) {
                    MtAlignV.TOP, MtAlignV.STRETCH -> 0.0
                    MtAlignV.CENTER, MtAlignV.BASELINE -> (available - crossSize) / 2.0
                    MtAlignV.BOTTOM -> available - crossSize
                }
            content.top + child.margin.top + max(0.0, offset)
        }

    /** Leading offset and between-spacing for an arrangement. */
    public data class MtSpacing(
        val leading: Double,
        val between: Double,
    )

    public fun arrangementSpacing(
        arrangement: MtArrangement,
        free: Double,
        count: Int,
        gap: Double,
    ): MtSpacing {
        if (count <= 0) return MtSpacing(0.0, gap)
        val usable = max(0.0, free)
        return when (arrangement) {
            MtArrangement.START, MtArrangement.STRETCH -> {
                MtSpacing(0.0, gap)
            }

            MtArrangement.CENTER -> {
                MtSpacing(usable / 2.0, gap)
            }

            MtArrangement.END -> {
                MtSpacing(usable, gap)
            }

            MtArrangement.SPACE_BETWEEN -> {
                if (count > 1) {
                    MtSpacing(0.0, gap + usable / (count - 1))
                } else {
                    MtSpacing(0.0, gap)
                }
            }

            MtArrangement.SPACE_AROUND -> {
                val unit = usable / count
                MtSpacing(unit / 2.0, gap + unit)
            }

            MtArrangement.SPACE_EVENLY -> {
                val unit = usable / (count + 1)
                MtSpacing(unit, gap + unit)
            }
        }
    }

    private fun arrangeWrapped(
        node: MtLayoutNode,
        layout: MtAutoLayout,
        content: MtRect,
        children: List<MtLayoutNode>,
        issues: MutableList<MtLayoutIssue>,
    ): List<MtRect> {
        val measured = children.map { measure(it, MtConstraints.loose(content.size), issues) }
        val rects = mutableListOf<MtRect>()
        var x = content.left
        var y = content.top
        var lineHeight = 0.0
        for (i in children.indices) {
            val size = measured[i]
            if (x > content.left && x + size.width > content.right) {
                x = content.left
                y += lineHeight + layout.gap
                lineHeight = 0.0
            }
            rects.add(MtRect(x, y, min(size.width, content.width), size.height))
            x += size.width + layout.gap
            lineHeight = max(lineHeight, size.height)
        }
        val overflow = y + lineHeight - content.bottom
        if (overflow > 0.5) {
            issues.add(
                MtLayoutIssue(
                    "MT008",
                    node.id,
                    "Wrapped content overflows by " + mtFormatNumber(overflow) + " units",
                    overflow = overflow,
                ),
            )
        }
        return rects
    }

    private fun arrangeStack(
        layout: MtAutoLayout,
        content: MtRect,
        children: List<MtLayoutNode>,
    ): List<MtRect> =
        children.map { child ->
            val measured = measure(child, MtConstraints.loose(content.size))
            val width =
                when (child.widthSizing.mode) {
                    MtSizeMode.FILL -> content.width - child.margin.horizontal
                    else -> min(measured.width, content.width - child.margin.horizontal)
                }.coerceAtLeast(0.0)
            val height =
                when (child.heightSizing.mode) {
                    MtSizeMode.FILL -> content.height - child.margin.vertical
                    else -> min(measured.height, content.height - child.margin.vertical)
                }.coerceAtLeast(0.0)
            val x =
                content.left + child.margin.left +
                    when (layout.alignH) {
                        MtAlignH.START, MtAlignH.STRETCH -> {
                            0.0
                        }

                        MtAlignH.CENTER, MtAlignH.BASELINE -> {
                            max(0.0, (content.width - child.margin.horizontal - width) / 2.0)
                        }

                        MtAlignH.END -> {
                            max(0.0, content.width - child.margin.horizontal - width)
                        }
                    }
            val y =
                content.top + child.margin.top +
                    when (layout.alignV) {
                        MtAlignV.TOP, MtAlignV.STRETCH -> {
                            0.0
                        }

                        MtAlignV.CENTER, MtAlignV.BASELINE -> {
                            max(0.0, (content.height - child.margin.vertical - height) / 2.0)
                        }

                        MtAlignV.BOTTOM -> {
                            max(0.0, content.height - child.margin.vertical - height)
                        }
                    }
            MtRect(x, y, width, height)
        }

    private fun arrangeGrid(
        layout: MtAutoLayout,
        content: MtRect,
        children: List<MtLayoutNode>,
    ): List<MtRect> {
        val columns = layout.gridColumns
        val rows = mtGridRows(children.size, columns)
        val cellWidth = (content.width - layout.gap * (columns - 1)) / columns
        val cellHeight =
            if (rows > 0) {
                (content.height - layout.gap * (rows - 1)) / rows
            } else {
                0.0
            }
        return children.mapIndexed { index, child ->
            val column = index % columns
            val row = index / columns
            val cellX = content.left + column * (cellWidth + layout.gap)
            val cellY = content.top + row * (cellHeight + layout.gap)
            val measured =
                measure(
                    child,
                    MtConstraints(maxWidth = cellWidth, maxHeight = cellHeight),
                )
            val width =
                if (child.widthSizing.mode == MtSizeMode.FILL) {
                    cellWidth
                } else {
                    min(measured.width, cellWidth)
                }
            val height =
                if (child.heightSizing.mode == MtSizeMode.FILL) {
                    cellHeight
                } else {
                    min(measured.height, cellHeight)
                }
            val x =
                cellX +
                    when (layout.alignH) {
                        MtAlignH.CENTER, MtAlignH.BASELINE -> (cellWidth - width) / 2.0
                        MtAlignH.END -> cellWidth - width
                        else -> 0.0
                    }
            val y =
                cellY +
                    when (layout.alignV) {
                        MtAlignV.CENTER, MtAlignV.BASELINE -> (cellHeight - height) / 2.0
                        MtAlignV.BOTTOM -> cellHeight - height
                        else -> 0.0
                    }
            MtRect(x, y, width, height)
        }
    }

    /**
     * Detects fill sizing inside a scrollable ancestor, which collapses to
     * zero on most targets, and reports MT033 for each occurrence.
     */
    public fun fillInScrollIssues(root: MtLayoutNode): List<MtLayoutIssue> {
        val issues = mutableListOf<MtLayoutIssue>()

        fun walk(
            node: MtLayoutNode,
            insideScroll: Boolean,
        ) {
            val scrollHere = insideScroll || node.kind == "Scroll" || node.kind == "List"
            if (insideScroll &&
                (
                    node.widthSizing.mode == MtSizeMode.FILL ||
                        node.heightSizing.mode == MtSizeMode.FILL
                )
            ) {
                issues.add(
                    MtLayoutIssue(
                        "MT033",
                        node.id,
                        node.kind + " fills inside a scrollable parent and may collapse",
                    ),
                )
            }
            for (child in node.children) walk(child, scrollHere)
        }
        walk(root, false)
        return issues
    }
}

/**
 * Converts a freeform container into auto-layout by inferring direction,
 * gap and alignment from current child positions. Used by the
 * apply-auto-layout action so existing designs keep their look.
 */
public object MtAutoLayoutInference {
    /** Infers layout from child rects; null when fewer than two children. */
    public fun infer(childRects: List<MtRect>): MtAutoLayout? {
        if (childRects.size < 2) return null
        val sortedByTop = childRects.sortedBy { it.top }
        val sortedByLeft = childRects.sortedBy { it.left }
        val verticalSpread = sortedByTop.last().top - sortedByTop.first().top
        val horizontalSpread = sortedByLeft.last().left - sortedByLeft.first().left
        return if (verticalSpread >= horizontalSpread) {
            val gaps =
                (0 until sortedByTop.size - 1).map { i ->
                    sortedByTop[i + 1].top - sortedByTop[i].bottom
                }
            MtAutoLayout(
                direction = MtLayoutDirection.VERTICAL,
                gap = medianGap(gaps),
                alignH = inferAlignH(childRects),
            )
        } else {
            val gaps =
                (0 until sortedByLeft.size - 1).map { i ->
                    sortedByLeft[i + 1].left - sortedByLeft[i].right
                }
            MtAutoLayout(
                direction = MtLayoutDirection.HORIZONTAL,
                gap = medianGap(gaps),
                alignV = inferAlignV(childRects),
            )
        }
    }

    private fun medianGap(gaps: List<Double>): Double {
        val positive = gaps.filter { it >= 0.0 }.sorted()
        if (positive.isEmpty()) return 0.0
        val median = positive[positive.size / 2]
        return mtSnapValue(median, 4.0).coerceAtLeast(0.0)
    }

    private fun inferAlignH(rects: List<MtRect>): MtAlignH {
        val lefts = rects.map { it.left }
        val centers = rects.map { it.centerX }
        val rights = rects.map { it.right }

        fun spread(values: List<Double>): Double = (values.maxOrNull() ?: 0.0) - (values.minOrNull() ?: 0.0)
        return when {
            spread(lefts) <= 1.0 -> {
                MtAlignH.START
            }

            spread(centers) <= 1.0 -> {
                MtAlignH.CENTER
            }

            spread(rights) <= 1.0 -> {
                MtAlignH.END
            }

            spread(lefts) <= spread(centers) && spread(lefts) <= spread(rights) -> {
                MtAlignH.START
            }

            spread(centers) <= spread(rights) -> {
                MtAlignH.CENTER
            }

            else -> {
                MtAlignH.END
            }
        }
    }

    private fun inferAlignV(rects: List<MtRect>): MtAlignV {
        val tops = rects.map { it.top }
        val centers = rects.map { it.centerY }
        val bottoms = rects.map { it.bottom }

        fun spread(values: List<Double>): Double = (values.maxOrNull() ?: 0.0) - (values.minOrNull() ?: 0.0)
        return when {
            spread(tops) <= 1.0 -> {
                MtAlignV.TOP
            }

            spread(centers) <= 1.0 -> {
                MtAlignV.CENTER
            }

            spread(bottoms) <= 1.0 -> {
                MtAlignV.BOTTOM
            }

            spread(tops) <= spread(centers) && spread(tops) <= spread(bottoms) -> {
                MtAlignV.TOP
            }

            spread(centers) <= spread(bottoms) -> {
                MtAlignV.CENTER
            }

            else -> {
                MtAlignV.BOTTOM
            }
        }
    }

    /** Padding inferred from the distance of children to container edges. */
    public fun inferPadding(
        container: MtRect,
        childRects: List<MtRect>,
    ): MtInsets {
        if (childRects.isEmpty()) return MtInsets.ZERO
        val bounds = MtRect.boundingOf(childRects) ?: return MtInsets.ZERO
        return MtInsets(
            left = max(0.0, bounds.left - container.left),
            top = max(0.0, bounds.top - container.top),
            right = max(0.0, container.right - bounds.right),
            bottom = max(0.0, container.bottom - bounds.bottom),
        )
    }
}
