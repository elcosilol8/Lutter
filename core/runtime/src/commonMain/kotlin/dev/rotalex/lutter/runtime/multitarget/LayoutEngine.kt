package dev.rotalex.lutter.runtime.multitarget

import kotlin.math.max
import kotlin.math.min

/**
 * Layout solver. Measures a resolved tree under constraints
 * and places every node, implementing column, row, box, grid, scroll,
 * list and scaffold semantics plus leaf intrinsics for every contract
 * kind. The algorithm is two-phase per node: measure children, then
 * assign offsets. Flex weights distribute leftover main-axis space;
 * arrangement distributes what remains after that.
 *
 * Measured child with its offset relative to the parent origin.
 */
public data class MtMeasuredChild(
    public val node: MtResolvedNode,
    public val measured: MtMeasured,
    public val offset: MtOffset,
)

/**
 * Measure result for one node before absolute placement.
 * Content size exceeds size for scroll containers.
 */
public data class MtMeasured(
    public val size: MtSize,
    public val children: List<MtMeasuredChild> = emptyList(),
    public val baseline: Double = 0.0,
    public val contentSize: MtSize = size,
    public val scrollOffset: MtOffset = MtOffset.Zero,
    public val overflowX: Boolean = false,
    public val overflowY: Boolean = false,
)

/**
 * The solver. One instance may lay out many trees; diagnostics
 * reset on each top-level [layout] call. Text measurement is injected
 * so hosts with real font metrics can match their platform.
 */
public class MtLayoutEngine(
    public val textLayouter: MtTextLayouter = MtTextLayouter(),
    public val density: MtDensity = MtDensity.Default,
) {
    private val diagnostics = mutableListOf<String>()

    /**
     * Lays out [root] under [constraints] and returns absolute
     *     placement. The root sits at the origin.
     */
    public fun layout(
        root: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    ): MtLayoutResult {
        diagnostics.clear()
        val measured = measure(root, constraints, direction)
        val placed = place(root, measured, MtOffset.Zero)
        return MtLayoutResult(
            root = placed,
            diagnostics = diagnostics.toList(),
            viewport =
                MtSize(
                    if (constraints.hasBoundedWidth) constraints.maxWidth else measured.size.width,
                    if (constraints.hasBoundedHeight) constraints.maxHeight else measured.size.height,
                ),
        )
    }

    /**
     * Convenience layout into an exact viewport size.
     */
    public fun layoutIn(
        root: MtResolvedNode,
        viewport: MtSize,
        direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    ): MtLayoutResult = layout(root, MtConstraints.atMost(viewport), direction)

    private fun place(
        node: MtResolvedNode,
        measured: MtMeasured,
        origin: MtOffset,
    ): MtPlacedNode {
        val rect = MtRect.fromOffsetSize(origin, measured.size)
        val children =
            measured.children.map { child ->
                place(child.node, child.measured, origin + child.offset)
            }
        return MtPlacedNode(
            node = node,
            rect = rect,
            children = children,
            baseline = measured.baseline,
            contentSize = measured.contentSize,
            scrollOffset = measured.scrollOffset,
            overflowX = measured.overflowX,
            overflowY = measured.overflowY,
        )
    }

    /**
     * Measures [node] under [constraints]. Public so hosts can
     *     ask intrinsic sizes with unbounded constraints.
     */
    public fun measure(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    ): MtMeasured {
        if (!node.visible) return MtMeasured(MtSize.Zero)
        val inner = applySizeProps(node, constraints)
        val measured =
            when (node.kind) {
                "Column", "List" -> {
                    measureLinear(node, inner, MtAxis.Vertical, direction)
                }

                "Row", "TopBar", "BottomBar", "Tabs" -> {
                    measureLinear(node, inner, MtAxis.Horizontal, direction)
                }

                "Box", "Badge" -> {
                    measureBox(node, inner, direction)
                }

                "Grid" -> {
                    measureGrid(node, inner, direction)
                }

                "Scroll" -> {
                    measureScroll(node, inner, direction)
                }

                "Card", "Dialog" -> {
                    measurePaddedColumn(node, inner, direction)
                }

                "Scaffold" -> {
                    measureScaffold(node, inner, direction)
                }

                "Text" -> {
                    measureText(node, inner)
                }

                "Button", "Chip", "Fab", "ListItem" -> {
                    measureControl(node, inner, direction)
                }

                else -> {
                    measureLeaf(node, inner, direction)
                }
            }
        val sized = finalizeSize(node, inner, measured)
        if (sized.size.width > constraints.maxWidth + 0.5 && constraints.hasBoundedWidth) {
            diagnostics += "Node " + node.id.value + " (" + node.kind + ") overflows width"
        }
        if (sized.size.height > constraints.maxHeight + 0.5 &&
            constraints.hasBoundedHeight &&
            node.kind != "Scroll"
        ) {
            diagnostics += "Node " + node.id.value + " (" + node.kind + ") overflows height"
        }
        return sized
    }

    /**
     * Applies width, height, fill and min-max props to the
     *     incoming constraints before content measurement.
     */
    public fun applySizeProps(
        node: MtResolvedNode,
        constraints: MtConstraints,
    ): MtConstraints {
        var result = constraints
        if (node.hasProp("width")) result = result.tightenWidth(node.number("width"))
        if (node.hasProp("height")) result = result.tightenHeight(node.number("height"))
        if (node.bool("fillMaxWidth") && result.hasBoundedWidth) {
            result = result.tightenWidth(result.maxWidth * node.number("fillWidthFraction", 1.0))
        }
        if (node.bool("fillMaxHeight") && result.hasBoundedHeight) {
            result = result.tightenHeight(result.maxHeight * node.number("fillHeightFraction", 1.0))
        }
        if (node.hasProp("minWidth")) {
            result = result.copy(minWidth = max(result.minWidth, node.number("minWidth")))
        }
        if (node.hasProp("maxWidth")) {
            result = result.copy(maxWidth = min(result.maxWidth, node.number("maxWidth")))
        }
        if (node.hasProp("minHeight")) {
            result = result.copy(minHeight = max(result.minHeight, node.number("minHeight")))
        }
        if (node.hasProp("maxHeight")) {
            result = result.copy(maxHeight = min(result.maxHeight, node.number("maxHeight")))
        }
        if (result.minWidth > result.maxWidth) {
            result = result.copy(minWidth = result.maxWidth)
        }
        if (result.minHeight > result.maxHeight) {
            result = result.copy(minHeight = result.maxHeight)
        }
        return result
    }

    private fun finalizeSize(
        node: MtResolvedNode,
        constraints: MtConstraints,
        measured: MtMeasured,
    ): MtMeasured {
        var size = measured.size
        val aspect = node.number("aspectRatio", 0.0)
        if (aspect > 0.0) {
            size =
                when {
                    node.hasProp("width") || node.bool("fillMaxWidth") -> {
                        MtSize(size.width, size.width / aspect)
                    }

                    node.hasProp("height") || node.bool("fillMaxHeight") -> {
                        MtSize(size.height * aspect, size.height)
                    }

                    else -> {
                        size
                    }
                }
        }
        val constrained = constraints.constrain(size)
        val explicitOverflowX =
            node.hasProp("width") &&
                node.number("width") > constraints.maxWidth + 0.5
        val explicitOverflowY =
            node.hasProp("height") &&
                node.number("height") > constraints.maxHeight + 0.5
        val overflowX =
            measured.overflowX ||
                explicitOverflowX ||
                size.width > constrained.width + 0.5
        val overflowY =
            measured.overflowY ||
                explicitOverflowY ||
                (size.height > constrained.height + 0.5 && node.kind != "Scroll")
        return measured.copy(
            size = constrained,
            overflowX = overflowX,
            overflowY = overflowY,
        )
    }

    private fun childConstraints(
        node: MtResolvedNode,
        constraints: MtConstraints,
    ): MtConstraints {
        val padding = node.padding()
        return constraints.deflate(padding).loosen()
    }

    private fun measureLinear(
        node: MtResolvedNode,
        constraints: MtConstraints,
        axis: MtAxis,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val padding = effectivePadding(node)
        val inner = constraints.deflate(padding)
        val children = node.visibleChildren()
        if (children.isEmpty()) {
            val empty = leafIntrinsic(node, constraints)
            return MtMeasured(constraints.constrain(empty))
        }
        if (axis == MtAxis.Horizontal && node.bool("wrap")) {
            return measureFlow(node, constraints, direction)
        }
        val gap = node.number("gap", defaultGap(node))
        val vertical = axis == MtAxis.Vertical
        val maxMain = if (vertical) inner.maxHeight else inner.maxWidth
        val maxCross = if (vertical) inner.maxWidth else inner.maxHeight
        val crossAlignment = crossAlignmentOf(node, axis)
        val measuredChildren = arrayOfNulls<MtMeasured>(children.size)
        var fixedMain = 0.0
        var totalWeight = 0.0
        children.forEachIndexed { index, child ->
            if (child.weight > 0.0 && maxMain != MT_UNBOUNDED) {
                totalWeight += child.weight
            } else {
                val childConstraints =
                    linearChildConstraints(
                        child,
                        inner,
                        axis,
                        crossAlignment,
                        mainLimit = maxMain,
                    )
                val measured = measure(child, childConstraints, direction)
                measuredChildren[index] = measured
                fixedMain += mainOf(measured.size, axis) + mainMargin(child, axis)
            }
        }
        val gapsTotal = gap * max(0, children.size - 1)
        if (totalWeight > 0.0) {
            val remaining = max(0.0, maxMain - fixedMain - gapsTotal)
            children.forEachIndexed { index, child ->
                if (measuredChildren[index] == null) {
                    val share = remaining * child.weight / totalWeight
                    val base =
                        linearChildConstraints(
                            child,
                            inner,
                            axis,
                            crossAlignment,
                            mainLimit = share,
                        )
                    val tight =
                        if (child.bool("fillWeight", true)) {
                            if (vertical) base.tightenHeight(share) else base.tightenWidth(share)
                        } else {
                            base
                        }
                    measuredChildren[index] = measure(child, tight, direction)
                }
            }
        }
        var contentMain = gapsTotal
        var contentCross = 0.0
        children.forEachIndexed { index, child ->
            val measured = measuredChildren[index]!!
            contentMain += mainOf(measured.size, axis) + mainMargin(child, axis)
            contentCross = max(contentCross, crossOf(measured.size, axis) + crossMargin(child, axis))
        }
        val arrangement = MtArrangement.parse(node.text("arrangement"), MtArrangement.Start)
        val fillMain =
            (vertical && node.bool("fillMaxHeight")) ||
                (!vertical && node.bool("fillMaxWidth")) ||
                (
                    (
                        arrangement == MtArrangement.SpaceBetween ||
                            arrangement == MtArrangement.SpaceAround ||
                            arrangement == MtArrangement.SpaceEvenly
                    ) && maxMain != MT_UNBOUNDED
                ) ||
                node.kind in setOf("TopBar", "BottomBar", "Tabs", "List")
        val mainSize =
            when {
                fillMain && maxMain != MT_UNBOUNDED -> maxMain
                else -> contentMain
            }
        val fillCross =
            (vertical && node.bool("fillMaxWidth")) ||
                (!vertical && node.bool("fillMaxHeight")) ||
                (crossAlignment == "Stretch" && maxCross != MT_UNBOUNDED) ||
                node.kind in setOf("TopBar", "BottomBar", "Tabs", "List")
        val crossSize =
            when {
                fillCross && maxCross != MT_UNBOUNDED -> maxCross
                else -> contentCross
            }
        val leftover = max(0.0, mainSize - contentMain)
        val offsets = arrangementOffsets(arrangement, children.size, gap, leftover)
        val placedChildren = mutableListOf<MtMeasuredChild>()
        var cursor = 0.0
        var baseline = 0.0
        children.forEachIndexed { index, child ->
            val measured = measuredChildren[index]!!
            val margin = child.margin()
            val mainOffset =
                offsets[index] + cursor +
                    if (vertical) margin.top else margin.left
            val childCross = crossOf(measured.size, axis) + crossMargin(child, axis)
            val crossFree = max(0.0, crossSize - childCross)
            val childAlign = child.text("alignment").ifEmpty { crossAlignment }
            val crossOffset =
                when (childAlign) {
                    "Center" -> crossFree / 2.0
                    "End", "Bottom" -> crossFree
                    else -> 0.0
                } + if (vertical) margin.left else margin.top
            val offset =
                if (vertical) {
                    MtOffset(padding.left + crossOffset, padding.top + mainOffset)
                } else {
                    val x =
                        if (direction == MtLayoutDirection.Rtl) {
                            padding.left + max(0.0, mainSize - mainOffset - measured.size.width - margin.horizontal)
                        } else {
                            padding.left + mainOffset
                        }
                    MtOffset(x, padding.top + crossOffset)
                }
            placedChildren += MtMeasuredChild(child, measured, offset)
            cursor += mainOf(measured.size, axis) + mainMargin(child, axis)
            if (measured.baseline > 0.0) {
                baseline = max(baseline, (if (vertical) offset.y else offset.x) + measured.baseline)
            }
        }
        val size =
            if (vertical) {
                MtSize(crossSize + padding.horizontal, mainSize + padding.vertical)
            } else {
                MtSize(mainSize + padding.horizontal, crossSize + padding.vertical)
            }
        return MtMeasured(
            size = constraints.constrain(size),
            children = placedChildren,
            baseline = baseline,
            contentSize = size,
            overflowX = !vertical && contentMain > mainSize + 0.5,
            overflowY = vertical && contentMain > mainSize + 0.5,
        )
    }

    private fun measureFlow(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val padding = effectivePadding(node)
        val inner = constraints.deflate(padding)
        val gap = node.number("gap", 8.0)
        val rowGap = node.number("rowGap", gap)
        val maxWidth = if (inner.hasBoundedWidth) inner.maxWidth else MT_UNBOUNDED
        val placed = mutableListOf<MtMeasuredChild>()
        var x = 0.0
        var y = 0.0
        var rowHeight = 0.0
        var widest = 0.0
        for (child in node.visibleChildren()) {
            val measured =
                measure(
                    child,
                    MtConstraints(maxWidth = maxWidth, maxHeight = inner.maxHeight).loosen(),
                    direction,
                )
            val outerWidth = measured.size.width + child.margin().horizontal
            if (x > 0.0 && x + outerWidth > maxWidth) {
                widest = max(widest, x - gap)
                x = 0.0
                y += rowHeight + rowGap
                rowHeight = 0.0
            }
            placed +=
                MtMeasuredChild(
                    child,
                    measured,
                    MtOffset(padding.left + x + child.margin().left, padding.top + y + child.margin().top),
                )
            x += outerWidth + gap
            rowHeight = max(rowHeight, measured.size.height + child.margin().vertical)
        }
        widest = max(widest, if (x > 0.0) x - gap else 0.0)
        val size =
            MtSize(
                widest + padding.horizontal,
                y + rowHeight + padding.vertical,
            )
        return MtMeasured(constraints.constrain(size), placed, contentSize = size)
    }

    private fun linearChildConstraints(
        child: MtResolvedNode,
        inner: MtConstraints,
        axis: MtAxis,
        crossAlignment: String,
        mainLimit: Double,
    ): MtConstraints {
        val vertical = axis == MtAxis.Vertical
        var result =
            if (vertical) {
                MtConstraints(
                    maxWidth = inner.maxWidth,
                    maxHeight = mainLimit,
                )
            } else {
                MtConstraints(
                    maxWidth = mainLimit,
                    maxHeight = inner.maxHeight,
                )
            }
        val stretchCross = child.text("alignment") == "Stretch" || crossAlignment == "Stretch"
        if (stretchCross) {
            result =
                if (vertical && inner.hasBoundedWidth) {
                    result.tightenWidth(max(0.0, inner.maxWidth - child.margin().horizontal))
                } else if (!vertical && inner.hasBoundedHeight) {
                    result.tightenHeight(max(0.0, inner.maxHeight - child.margin().vertical))
                } else {
                    result
                }
        }
        return result.loosen().let {
            if (stretchCross) {
                if (vertical && inner.hasBoundedWidth) {
                    it.copy(minWidth = result.minWidth, maxWidth = result.maxWidth)
                } else if (!vertical && inner.hasBoundedHeight) {
                    it.copy(minHeight = result.minHeight, maxHeight = result.maxHeight)
                } else {
                    it
                }
            } else {
                it
            }
        }
    }

    private fun arrangementOffsets(
        arrangement: MtArrangement,
        count: Int,
        gap: Double,
        leftover: Double,
    ): List<Double> {
        if (count == 0) return emptyList()
        return when (arrangement) {
            MtArrangement.Start -> {
                List(count) { it * gap }
            }

            MtArrangement.Center -> {
                List(count) { leftover / 2.0 + it * gap }
            }

            MtArrangement.End -> {
                List(count) { leftover + it * gap }
            }

            MtArrangement.SpaceBetween -> {
                if (count == 1) {
                    listOf(0.0)
                } else {
                    List(count) { it * (gap + leftover / (count - 1)) }
                }
            }

            MtArrangement.SpaceAround -> {
                val unit = leftover / count
                List(count) { unit / 2.0 + it * (gap + unit) }
            }

            MtArrangement.SpaceEvenly -> {
                val unit = leftover / (count + 1)
                List(count) { unit + it * (gap + unit) }
            }
        }
    }

    private fun measureBox(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val padding = effectivePadding(node)
        val inner = constraints.deflate(padding).loosen()
        val children = node.visibleChildren()
        val measuredChildren =
            children.map { child ->
                val childConstraints =
                    if (child.bool("matchParent") ||
                        (child.bool("fillMaxWidth") && child.bool("fillMaxHeight"))
                    ) {
                        constraints.deflate(padding)
                    } else {
                        inner
                    }
                measure(child, childConstraints, direction)
            }
        var contentWidth = 0.0
        var contentHeight = 0.0
        children.forEachIndexed { index, child ->
            contentWidth =
                max(
                    contentWidth,
                    measuredChildren[index].size.width + child.margin().horizontal,
                )
            contentHeight =
                max(
                    contentHeight,
                    measuredChildren[index].size.height + child.margin().vertical,
                )
        }
        val width =
            when {
                node.bool("fillMaxWidth") && constraints.hasBoundedWidth -> constraints.maxWidth
                constraints.hasFixedWidth -> constraints.maxWidth
                else -> contentWidth + padding.horizontal
            }
        val height =
            when {
                node.bool("fillMaxHeight") && constraints.hasBoundedHeight -> constraints.maxHeight
                constraints.hasFixedHeight -> constraints.maxHeight
                else -> contentHeight + padding.vertical
            }
        val size = constraints.constrain(MtSize(width, height))
        val innerWidth = max(0.0, size.width - padding.horizontal)
        val innerHeight = max(0.0, size.height - padding.vertical)
        val defaultAlignment = MtAlignment.parse(node.text("alignment", "TopStart"))
        val placed =
            children.mapIndexed { index, child ->
                val measured = measuredChildren[index]
                val alignment =
                    if (child.hasProp("alignment")) {
                        MtAlignment.parse(child.text("alignment"))
                    } else {
                        defaultAlignment
                    }
                val bounds =
                    MtRect(
                        padding.left + child.margin().left,
                        padding.top + child.margin().top,
                        padding.left + innerWidth - child.margin().right,
                        padding.top + innerHeight - child.margin().bottom,
                    )
                val rect = alignment.place(measured.size, bounds)
                MtMeasuredChild(child, measured, rect.topLeft)
            }
        return MtMeasured(size, placed, contentSize = size)
    }

    private fun measureGrid(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val padding = effectivePadding(node)
        val inner = constraints.deflate(padding)
        val gap = node.number("gap", 8.0)
        val rowGap = node.number("rowGap", gap)
        val children = node.visibleChildren()
        val minCell = node.number("minCellWidth", 0.0)
        val columns =
            when {
                node.hasProp("columns") -> {
                    node.number("columns").toInt().coerceAtLeast(1)
                }

                minCell > 0.0 && inner.hasBoundedWidth -> {
                    max(1, ((inner.maxWidth + gap) / (minCell + gap)).toInt())
                }

                inner.hasBoundedWidth -> {
                    MtWindowClasses.suggestedColumns(inner.maxWidth)
                }

                else -> {
                    max(1, children.size)
                }
            }
        val cellWidth =
            if (inner.hasBoundedWidth) {
                max(0.0, (inner.maxWidth - gap * (columns - 1)) / columns)
            } else {
                children.maxOfOrNull {
                    measure(it, MtConstraints.Unbounded, direction).size.width
                } ?: 0.0
            }
        val placed = mutableListOf<MtMeasuredChild>()
        var column = 0
        var y = 0.0
        var rowHeight = 0.0
        var widestRow = 0.0
        for (child in children) {
            val span = child.number("span", 1.0).toInt().coerceIn(1, columns)
            if (column + span > columns) {
                widestRow = max(widestRow, column * (cellWidth + gap) - gap)
                column = 0
                y += rowHeight + rowGap
                rowHeight = 0.0
            }
            val width = cellWidth * span + gap * (span - 1)
            val childConstraints =
                if (node.bool("fillCells", true)) {
                    MtConstraints(
                        minWidth = width,
                        maxWidth = width,
                        maxHeight = inner.maxHeight,
                    )
                } else {
                    MtConstraints(maxWidth = width, maxHeight = inner.maxHeight)
                }
            val measured = measure(child, childConstraints, direction)
            val x = padding.left + column * (cellWidth + gap) + child.margin().left
            placed +=
                MtMeasuredChild(
                    child,
                    measured,
                    MtOffset(x, padding.top + y + child.margin().top),
                )
            rowHeight = max(rowHeight, measured.size.height + child.margin().vertical)
            column += span
            if (column >= columns) {
                widestRow = max(widestRow, columns * (cellWidth + gap) - gap)
                column = 0
                y += rowHeight + rowGap
                rowHeight = 0.0
            }
        }
        val contentHeight = if (rowHeight > 0.0) y + rowHeight else max(0.0, y - rowGap)
        val contentWidth = if (inner.hasBoundedWidth) inner.maxWidth else max(widestRow, cellWidth)
        val size =
            MtSize(
                contentWidth + padding.horizontal,
                contentHeight + padding.vertical,
            )
        return MtMeasured(
            size = constraints.constrain(size),
            children = placed,
            contentSize = size,
            overflowY = inner.hasBoundedHeight && contentHeight > inner.maxHeight + 0.5,
        )
    }

    private fun measureScroll(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val axis = if (node.text("axis") == "horizontal") MtAxis.Horizontal else MtAxis.Vertical
        val padding = effectivePadding(node)
        val inner = constraints.deflate(padding)
        val childConstraints =
            if (axis == MtAxis.Vertical) {
                inner.unboundedHeight()
            } else {
                inner.unboundedWidth()
            }
        val children = node.visibleChildren()
        val contentNode =
            if (children.size == 1) {
                children[0]
            } else {
                node.copy(kind = if (axis == MtAxis.Vertical) "Column" else "Row")
            }
        val content =
            if (children.size == 1) {
                measure(contentNode, childConstraints, direction)
            } else {
                measureLinear(contentNode, childConstraints, axis, direction)
            }
        val viewportWidth =
            when {
                constraints.hasBoundedWidth -> constraints.maxWidth
                else -> content.size.width + padding.horizontal
            }
        val viewportHeight =
            when {
                constraints.hasBoundedHeight -> constraints.maxHeight
                else -> content.size.height + padding.vertical
            }
        val size = constraints.constrain(MtSize(viewportWidth, viewportHeight))
        val contentSize =
            MtSize(
                content.size.width + padding.horizontal,
                content.size.height + padding.vertical,
            )
        val maxOffsetX = max(0.0, contentSize.width - size.width)
        val maxOffsetY = max(0.0, contentSize.height - size.height)
        val offset =
            MtOffset(
                node.number("scrollX", 0.0).coerceIn(0.0, maxOffsetX),
                node.number("scrollY", 0.0).coerceIn(0.0, maxOffsetY),
            )
        val placed =
            if (children.size == 1) {
                listOf(
                    MtMeasuredChild(
                        contentNode,
                        content,
                        MtOffset(padding.left - offset.x, padding.top - offset.y),
                    ),
                )
            } else {
                content.children.map { child ->
                    child.copy(
                        offset =
                            MtOffset(
                                child.offset.x + padding.left - offset.x,
                                child.offset.y + padding.top - offset.y,
                            ),
                    )
                }
            }
        return MtMeasured(
            size = size,
            children = placed,
            contentSize = contentSize,
            scrollOffset = offset,
            overflowX = contentSize.width > size.width + 0.5,
            overflowY = contentSize.height > size.height + 0.5,
        )
    }

    private fun measurePaddedColumn(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val withDefaultPadding =
            if (node.hasProp("padding")) {
                node
            } else {
                node.withProp(
                    "padding",
                    dev.rotalex.lutter.model.multitarget.MtValue.Number(
                        if (node.kind == "Dialog") 24.0 else 16.0,
                    ),
                )
            }
        val dialogConstraints =
            if (node.kind == "Dialog" && constraints.hasBoundedWidth) {
                constraints.copy(maxWidth = min(constraints.maxWidth, node.number("maxWidth", 560.0)))
            } else {
                constraints
            }
        return measureLinear(withDefaultPadding, dialogConstraints, MtAxis.Vertical, direction)
    }

    private fun measureScaffold(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else 0.0
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else 0.0
        val topBar =
            node.childInSlot("topBar")
                ?: node.visibleChildren().firstOrNull { it.kind == "TopBar" }
        val bottomBar =
            node.childInSlot("bottomBar")
                ?: node.visibleChildren().firstOrNull { it.kind == "BottomBar" || it.kind == "Tabs" }
        val fab =
            node.childInSlot("fab")
                ?: node.visibleChildren().firstOrNull { it.kind == "Fab" }
        val content =
            node.childInSlot("content")
                ?: node.visibleChildren().firstOrNull {
                    it !== topBar && it !== bottomBar && it !== fab
                }
        val placed = mutableListOf<MtMeasuredChild>()
        var topHeight = 0.0
        var bottomHeight = 0.0
        if (topBar != null) {
            val measured =
                measure(
                    topBar,
                    MtConstraints(maxWidth = width, maxHeight = height),
                    direction,
                )
            topHeight = measured.size.height
            placed += MtMeasuredChild(topBar, measured, MtOffset.Zero)
        }
        if (bottomBar != null) {
            val measured =
                measure(
                    bottomBar,
                    MtConstraints(maxWidth = width, maxHeight = height),
                    direction,
                )
            bottomHeight = measured.size.height
            placed +=
                MtMeasuredChild(
                    bottomBar,
                    measured,
                    MtOffset(0.0, max(0.0, height - bottomHeight)),
                )
        }
        var contentWidth = width
        var contentHeight = max(0.0, height - topHeight - bottomHeight)
        if (content != null) {
            val measured =
                measure(
                    content,
                    MtConstraints(maxWidth = width, maxHeight = contentHeight),
                    direction,
                )
            contentWidth = max(contentWidth, measured.size.width)
            if (!constraints.hasBoundedHeight) {
                contentHeight = measured.size.height
            }
            placed += MtMeasuredChild(content, measured, MtOffset(0.0, topHeight))
        }
        val totalHeight =
            if (constraints.hasBoundedHeight) {
                height
            } else {
                topHeight + contentHeight + bottomHeight
            }
        if (fab != null) {
            val measured = measure(fab, MtConstraints(maxWidth = width, maxHeight = totalHeight), direction)
            val margin = node.number("fabMargin", 16.0)
            val fabAlignment = MtAlignment.parse(node.text("fabAlignment", "BottomEnd"))
            val bounds =
                MtRect(
                    margin,
                    topHeight + margin,
                    max(margin, contentWidth - margin),
                    max(topHeight + margin, totalHeight - bottomHeight - margin),
                )
            val rect = fabAlignment.place(measured.size, bounds)
            placed += MtMeasuredChild(fab, measured, rect.topLeft)
        }
        val size = MtSize(max(width, contentWidth), totalHeight)
        return MtMeasured(constraints.constrain(size), placed, contentSize = size)
    }

    private fun measureText(
        node: MtResolvedNode,
        constraints: MtConstraints,
    ): MtMeasured {
        val style = MtTextStyle.fromNode(node, node.spec.defaultFontSize.takeIf { it > 0 } ?: 16.0)
        val padding = node.padding()
        val maxWidth =
            if (constraints.hasBoundedWidth) {
                max(0.0, constraints.maxWidth - padding.horizontal)
            } else {
                MT_UNBOUNDED
            }
        val layout =
            textLayouter.layout(
                text = node.text("text"),
                style = style,
                maxWidth = maxWidth,
                maxLines =
                    node
                        .number("maxLines", Int.MAX_VALUE.toDouble())
                        .toInt()
                        .coerceAtLeast(1),
                softWrap = node.bool("softWrap", true),
            )
        val width =
            if (node.bool("fillMaxWidth") && constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else {
                layout.width + padding.horizontal
            }
        val size = MtSize(width, layout.height + padding.vertical)
        return MtMeasured(
            size = constraints.constrain(size),
            baseline = layout.firstBaseline + padding.top,
            contentSize = size,
            overflowX = layout.truncated,
        )
    }

    private fun measureControl(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val children = node.visibleChildren()
        if (children.isNotEmpty() && node.kind != "ListItem") {
            return measureLinear(node, constraints, MtAxis.Horizontal, direction)
        }
        val padding = effectivePadding(node)
        val style = MtTextStyle.fromNode(node, node.spec.defaultFontSize.takeIf { it > 0 } ?: 14.0)
        val label = node.text("text").ifEmpty { node.text("label") }
        val labelWidth = if (label.isEmpty()) 0.0 else textLayouter.measurer.measureWidth(label, style)
        val iconWidth = if (node.hasProp("icon")) 24.0 + if (label.isEmpty()) 0.0 else 8.0 else 0.0
        val subtitle = node.text("subtitle")
        val textHeight =
            if (subtitle.isEmpty()) {
                style.lineHeight
            } else {
                style.lineHeight + MtTextStyle.fromNode(node, 14.0).lineHeight
            }
        val intrinsic =
            when (node.kind) {
                "Fab" -> {
                    MtSize(
                        max(node.spec.intrinsicWidth, labelWidth + iconWidth + padding.horizontal),
                        node.spec.intrinsicHeight,
                    )
                }

                "Chip" -> {
                    MtSize(
                        labelWidth + iconWidth + padding.horizontal,
                        max(node.spec.intrinsicHeight, textHeight + padding.vertical),
                    )
                }

                "ListItem" -> {
                    MtSize(
                        if (constraints.hasBoundedWidth) constraints.maxWidth else labelWidth + 72.0,
                        max(node.spec.intrinsicHeight, textHeight + padding.vertical),
                    )
                }

                else -> {
                    MtSize(
                        labelWidth + iconWidth + padding.horizontal,
                        max(node.spec.intrinsicHeight, textHeight + padding.vertical),
                    )
                }
            }
        val placedChildren =
            if (node.kind == "ListItem" && children.isNotEmpty()) {
                val inner = constraints.deflate(padding).loosen()
                var x = padding.left
                children.map { child ->
                    val measured = measure(child, inner, direction)
                    val offset = MtOffset(x, padding.top)
                    x += measured.size.width + 8.0
                    MtMeasuredChild(child, measured, offset)
                }
            } else {
                emptyList()
            }
        return MtMeasured(
            size = constraints.constrain(intrinsic),
            children = placedChildren,
            baseline = padding.top + style.baseline,
            contentSize = intrinsic,
        )
    }

    private fun measureLeaf(
        node: MtResolvedNode,
        constraints: MtConstraints,
        direction: MtLayoutDirection,
    ): MtMeasured {
        val children = node.visibleChildren()
        if (children.isNotEmpty() && node.spec.container) {
            return measureBox(node, constraints, direction)
        }
        val intrinsic = leafIntrinsic(node, constraints)
        return MtMeasured(
            size = constraints.constrain(intrinsic),
            contentSize = intrinsic,
        )
    }

    /**
     * Intrinsic size of a leaf kind before constraints, from
     *     the kind spec refined by props such as text length and value.
     */
    public fun leafIntrinsic(
        node: MtResolvedNode,
        constraints: MtConstraints,
    ): MtSize {
        val spec = node.spec
        return when (node.kind) {
            "Spacer" -> {
                MtSize(
                    node.number("width", spec.intrinsicWidth),
                    node.number("height", spec.intrinsicHeight),
                )
            }

            "Divider" -> {
                if (node.text("axis") == "vertical") {
                    MtSize(node.number("thickness", 1.0), constraints.maxHeight.takeIf { it != MT_UNBOUNDED } ?: 0.0)
                } else {
                    MtSize(
                        constraints.maxWidth.takeIf { it != MT_UNBOUNDED } ?: 0.0,
                        node.number("thickness", 1.0),
                    )
                }
            }

            "Image" -> {
                val aspect = node.number("aspectRatio", 4.0 / 3.0)
                val width = node.number("width", spec.intrinsicWidth)
                MtSize(width, node.number("height", width / aspect))
            }

            "Icon" -> {
                val size = node.number("size", spec.intrinsicWidth)
                MtSize(size, size)
            }

            "Avatar" -> {
                val size = node.number("size", spec.intrinsicWidth)
                MtSize(size, size)
            }

            "Switch" -> {
                MtSize(spec.intrinsicWidth, spec.intrinsicHeight)
            }

            "Checkbox" -> {
                MtSize(spec.intrinsicWidth, spec.intrinsicHeight)
            }

            "Slider" -> {
                MtSize(
                    if (constraints.hasBoundedWidth) constraints.maxWidth else spec.intrinsicWidth,
                    spec.intrinsicHeight,
                )
            }

            "Progress" -> {
                if (node.text("variant") == "circular") {
                    val size = node.number("size", 40.0)
                    MtSize(size, size)
                } else {
                    MtSize(
                        if (constraints.hasBoundedWidth) constraints.maxWidth else spec.intrinsicWidth,
                        node.number("thickness", spec.intrinsicHeight),
                    )
                }
            }

            "TextField" -> {
                MtSize(
                    if (node.bool("fillMaxWidth") && constraints.hasBoundedWidth) {
                        constraints.maxWidth
                    } else {
                        node.number("width", spec.intrinsicWidth)
                    },
                    if (node.number("maxLines", 1.0) > 1.0) {
                        56.0 + (node.number("maxLines") - 1.0) * 20.0
                    } else {
                        spec.intrinsicHeight
                    },
                )
            }

            "Badge" -> {
                val style = MtTextStyle.fromNode(node, 11.0)
                val textWidth = textLayouter.measurer.measureWidth(node.text("text"), style)
                MtSize(max(spec.intrinsicWidth, textWidth + 8.0), spec.intrinsicHeight)
            }

            else -> {
                MtSize(spec.intrinsicWidth, spec.intrinsicHeight)
            }
        }
    }

    /**
     * Min intrinsic width: narrowest without breaking content.
     */
    public fun minIntrinsicWidth(node: MtResolvedNode): Double {
        if (node.kind == "Text") {
            val style = MtTextStyle.fromNode(node, 16.0)
            return textLayouter.minIntrinsicWidth(node.text("text"), style) +
                node.padding().horizontal
        }
        return measure(node, MtConstraints(maxHeight = MT_UNBOUNDED)).size.width
    }

    /**
     * Max intrinsic width: widest content without wrapping.
     */
    public fun maxIntrinsicWidth(node: MtResolvedNode): Double {
        if (node.kind == "Text") {
            val style = MtTextStyle.fromNode(node, 16.0)
            return textLayouter.maxIntrinsicWidth(node.text("text"), style) +
                node.padding().horizontal
        }
        return measure(node, MtConstraints.Unbounded).size.width
    }

    /**
     * Min intrinsic height at a given width.
     */
    public fun minIntrinsicHeight(
        node: MtResolvedNode,
        width: Double,
    ): Double = measure(node, MtConstraints(maxWidth = width)).size.height

    /**
     * Max intrinsic height at a given width.
     */
    public fun maxIntrinsicHeight(
        node: MtResolvedNode,
        width: Double,
    ): Double = measure(node, MtConstraints(maxWidth = width)).size.height

    private fun effectivePadding(node: MtResolvedNode): MtInsets {
        if (node.hasProp("padding") ||
            node.hasProp("paddingHorizontal") ||
            node.hasProp("paddingVertical") ||
            node.hasProp("paddingLeft")
        ) {
            return node.padding()
        }
        return when (node.kind) {
            "Button" -> MtInsets.symmetric(horizontal = 24.0, vertical = 10.0)
            "Chip" -> MtInsets.symmetric(horizontal = 12.0, vertical = 6.0)
            "Fab" -> MtInsets.all(16.0)
            "Card" -> MtInsets.all(16.0)
            "Dialog" -> MtInsets.all(24.0)
            "TopBar" -> MtInsets.symmetric(horizontal = 16.0, vertical = 8.0)
            "BottomBar", "Tabs" -> MtInsets.symmetric(horizontal = 8.0, vertical = 4.0)
            "ListItem" -> MtInsets.symmetric(horizontal = 16.0, vertical = 8.0)
            "Badge" -> MtInsets.symmetric(horizontal = 6.0, vertical = 2.0)
            else -> MtInsets.Zero
        }
    }

    private fun defaultGap(node: MtResolvedNode): Double =
        when (node.kind) {
            "List" -> node.number("dividerHeight", 0.0)
            "BottomBar", "Tabs" -> 0.0
            "TopBar" -> 8.0
            else -> 0.0
        }

    private fun crossAlignmentOf(
        node: MtResolvedNode,
        axis: MtAxis,
    ): String {
        val raw = node.text("alignment")
        if (raw.isEmpty()) {
            return when (node.kind) {
                "TopBar", "BottomBar", "Tabs", "ListItem" -> "Center"
                "List" -> "Stretch"
                else -> "Start"
            }
        }
        return when (raw) {
            "Center", "center" -> "Center"
            "End", "end", "Bottom", "bottom" -> "End"
            "Stretch", "stretch" -> "Stretch"
            else -> "Start"
        }
    }

    private fun mainOf(
        size: MtSize,
        axis: MtAxis,
    ): Double = if (axis == MtAxis.Vertical) size.height else size.width

    private fun crossOf(
        size: MtSize,
        axis: MtAxis,
    ): Double = if (axis == MtAxis.Vertical) size.width else size.height

    private fun mainMargin(
        node: MtResolvedNode,
        axis: MtAxis,
    ): Double = if (axis == MtAxis.Vertical) node.margin().vertical else node.margin().horizontal

    private fun crossMargin(
        node: MtResolvedNode,
        axis: MtAxis,
    ): Double = if (axis == MtAxis.Vertical) node.margin().horizontal else node.margin().vertical
}
