package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MT_UNBOUNDED
import dev.rotalex.lutter.runtime.multitarget.MtAxis
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * A measurable layout node for the deepening measure/arrange pass.
 * Leaves report intrinsic sizes; containers combine children through
 * their [kind]. The tree is immutable data; passes produce placed
 * results without mutating it.
 */
public data class DpLayoutNode(
    public val id: String,
    public val kind: DpLayoutKind = DpLayoutKind.Leaf,
    public val children: List<DpLayoutNode> = emptyList(),
    public val intrinsics: DpIntrinsics = DpIntrinsics(),
    public val padding: MtInsets = MtInsets.Zero,
    public val gap: Double = 0.0,
    public val widthSpec: DpDimension = DpDimension.Auto,
    public val heightSpec: DpDimension = DpDimension.Auto,
    public val flexGrow: Double = 0.0,
    public val flexShrink: Double = 1.0,
    public val crossAlign: DpCrossAlign = DpCrossAlign.Start,
    public val anchor: DpAnchor = DpAnchor.TopStart,
    public val relayoutBoundary: Boolean = false,
)

/**
 * Container kinds understood by the measure pass.
 */
public enum class DpLayoutKind {
    Leaf,
    Row,
    Column,
    Stack,
    WrapRow,
    WrapColumn,
}

/**
 * Measured node: chosen size, baseline and measured children.
 */
public data class DpMeasuredNode(
    public val node: DpLayoutNode,
    public val size: MtSize,
    public val baseline: Double?,
    public val children: List<DpMeasuredNode>,
    public val overflow: MtSize,
)

/**
 * Placed node: final rect plus placed children.
 */
public data class DpPlacedNode2(
    public val id: String,
    public val rect: MtRect,
    public val baseline: Double?,
    public val children: List<DpPlacedNode2>,
) {
    /**
     * Finds a descendant (or self) by id.
     */
    public fun find(id: String): DpPlacedNode2? {
        if (this.id == id) return this
        for (child in children) child.find(id)?.let { return it }
        return null
    }

    /**
     * All nodes in preorder.
     */
    public fun flatten(): List<DpPlacedNode2> = listOf(this) + children.flatMap { it.flatten() }

    /**
     * Depth of the subtree; a leaf is one.
     */
    public val depth: Int
        get() = 1 + (children.maxOfOrNull { it.depth } ?: 0)

    /**
     * Node count of the subtree.
     */
    public val nodeCount: Int
        get() = 1 + children.sumOf { it.nodeCount }
}

/**
 * Measure and arrange passes over [DpLayoutNode] trees.
 *
 * Measure walks bottom-up: children are measured with deflated
 * constraints, containers combine intrinsics, flex children share
 * leftover main space, wrap containers break lines. Arrange walks
 * top-down assigning rects, honoring cross alignment and baselines.
 * Both passes are pure functions of the tree and constraints.
 */
public object DpMeasurePass {
    /**
     * Measures [node] under [constraints].
     */
    public fun measure(
        node: DpLayoutNode,
        constraints: DpConstraints2,
    ): DpMeasuredNode {
        val inner = constraints.deflate(node.padding)
        val measuredChildren: List<DpMeasuredNode>
        val contentSize: MtSize
        val baseline: Double?
        when (node.kind) {
            DpLayoutKind.Leaf -> {
                measuredChildren = emptyList()
                contentSize = leafSize(node, inner)
                baseline = node.intrinsics.baseline
            }

            DpLayoutKind.Row, DpLayoutKind.Column -> {
                val horizontal = node.kind == DpLayoutKind.Row
                measuredChildren = measureLinear(node, inner, horizontal)
                contentSize = linearContentSize(node, measuredChildren, horizontal)
                baseline = linearBaseline(node, measuredChildren, horizontal)
            }

            DpLayoutKind.WrapRow, DpLayoutKind.WrapColumn -> {
                val horizontal = node.kind == DpLayoutKind.WrapRow
                measuredChildren = measureWrap(node, inner, horizontal)
                contentSize = wrapContentSize(node, measuredChildren, inner, horizontal)
                baseline = measuredChildren.firstOrNull()?.baseline
            }

            DpLayoutKind.Stack -> {
                measuredChildren = node.children.map { measure(it, inner.loosen()) }
                contentSize =
                    MtSize(
                        measuredChildren.maxOfOrNull { it.size.width } ?: 0.0,
                        measuredChildren.maxOfOrNull { it.size.height } ?: 0.0,
                    )
                baseline = measuredChildren.mapNotNull { it.baseline }.maxOrNull()
            }
        }
        val wanted =
            MtSize(
                contentSize.width + node.padding.horizontal,
                contentSize.height + node.padding.vertical,
            )
        val specSize = applySpecs(node, wanted, constraints)
        val size = constraints.clamp(specSize)
        val overflow =
            MtSize(
                maxOf(0.0, wanted.width - size.width),
                maxOf(0.0, wanted.height - size.height),
            )
        return DpMeasuredNode(
            node = node,
            size = size,
            baseline = baseline?.plus(node.padding.top),
            children = measuredChildren,
            overflow = overflow,
        )
    }

    private fun leafSize(
        node: DpLayoutNode,
        constraints: DpConstraints2,
    ): MtSize {
        val width =
            DpDimensionResolver.resolve(
                node.widthSpec,
                DpDimensionContext(
                    parentSize = constraints.width.max,
                    available = constraints.width.max,
                    minContent = node.intrinsics.minWidth,
                    maxContent = node.intrinsics.maxWidth,
                    isHorizontal = true,
                ),
            )
        val height =
            DpDimensionResolver.resolve(
                node.heightSpec,
                DpDimensionContext(
                    parentSize = constraints.height.max,
                    available = constraints.height.max,
                    minContent = node.intrinsics.minHeight,
                    maxContent = node.intrinsics.maxHeight,
                    otherAxisSize = width,
                    isHorizontal = false,
                ),
            )
        return constraints.clamp(MtSize(width, height))
    }

    private fun applySpecs(
        node: DpLayoutNode,
        wanted: MtSize,
        constraints: DpConstraints2,
    ): MtSize {
        if (node.kind == DpLayoutKind.Leaf) return wanted
        var width = wanted.width
        var height = wanted.height
        if (node.widthSpec !is DpDimension.Auto) {
            width =
                DpDimensionResolver.resolve(
                    node.widthSpec,
                    DpDimensionContext(
                        parentSize = constraints.width.max,
                        available = constraints.width.max,
                        minContent = node.intrinsics.minWidth,
                        maxContent = maxOf(node.intrinsics.maxWidth, wanted.width),
                        isHorizontal = true,
                    ),
                )
        }
        if (node.heightSpec !is DpDimension.Auto) {
            height =
                DpDimensionResolver.resolve(
                    node.heightSpec,
                    DpDimensionContext(
                        parentSize = constraints.height.max,
                        available = constraints.height.max,
                        minContent = node.intrinsics.minHeight,
                        maxContent = maxOf(node.intrinsics.maxHeight, wanted.height),
                        otherAxisSize = width,
                        isHorizontal = false,
                    ),
                )
        }
        return MtSize(width, height)
    }

    private fun measureLinear(
        node: DpLayoutNode,
        constraints: DpConstraints2,
        horizontal: Boolean,
    ): List<DpMeasuredNode> {
        val mainAxis = if (horizontal) MtAxis.Horizontal else MtAxis.Vertical
        val crossConstraints = constraints.unbound(mainAxis).loosen()
        val measured =
            node.children
                .map { child ->
                    if (child.flexGrow > 0.0) null else measure(child, crossConstraints)
                }.toMutableList()
        val mainAvailable = constraints.axis(mainAxis).max
        val gaps = node.gap * maxOf(0, node.children.size - 1)
        if (mainAvailable != MT_UNBOUNDED) {
            val fixedMain =
                measured.filterNotNull().sumOf {
                    if (horizontal) it.size.width else it.size.height
                }
            val free = maxOf(0.0, mainAvailable - fixedMain - gaps)
            val totalGrow = node.children.sumOf { maxOf(0.0, it.flexGrow) }
            node.children.forEachIndexed { index, child ->
                if (measured[index] == null) {
                    val share =
                        if (totalGrow > 0.0) {
                            free * maxOf(0.0, child.flexGrow) / totalGrow
                        } else {
                            0.0
                        }
                    val childConstraints =
                        if (horizontal) {
                            crossConstraints.copy(
                                width = DpAxisConstraint.exact(share),
                            )
                        } else {
                            crossConstraints.copy(
                                height = DpAxisConstraint.exact(share),
                            )
                        }
                    measured[index] = measure(child, childConstraints)
                }
            }
        } else {
            node.children.forEachIndexed { index, child ->
                if (measured[index] == null) {
                    measured[index] = measure(child, crossConstraints)
                }
            }
        }
        return measured.filterNotNull()
    }

    private fun linearContentSize(
        node: DpLayoutNode,
        children: List<DpMeasuredNode>,
        horizontal: Boolean,
    ): MtSize {
        if (children.isEmpty()) return MtSize.Zero
        val gaps = node.gap * (children.size - 1)
        return if (horizontal) {
            val ascent = children.mapNotNull { it.baseline }.maxOrNull()
            val descent =
                children
                    .mapNotNull { child ->
                        child.baseline?.let { child.size.height - it }
                    }.maxOrNull()
            val baselineHeight =
                if (ascent != null && descent != null) {
                    ascent + descent
                } else {
                    0.0
                }
            MtSize(
                children.sumOf { it.size.width } + gaps,
                maxOf(children.maxOf { it.size.height }, baselineHeight),
            )
        } else {
            MtSize(
                children.maxOf { it.size.width },
                children.sumOf { it.size.height } + gaps,
            )
        }
    }

    private fun linearBaseline(
        node: DpLayoutNode,
        children: List<DpMeasuredNode>,
        horizontal: Boolean,
    ): Double? =
        if (horizontal) {
            children.mapNotNull { it.baseline }.maxOrNull()
        } else {
            children.firstOrNull()?.baseline
        }

    private fun measureWrap(
        node: DpLayoutNode,
        constraints: DpConstraints2,
        horizontal: Boolean,
    ): List<DpMeasuredNode> {
        val mainAxis = if (horizontal) MtAxis.Horizontal else MtAxis.Vertical
        val childConstraints = constraints.unbound(mainAxis).loosen()
        return node.children.map { measure(it, childConstraints) }
    }

    private fun wrapLines(
        node: DpLayoutNode,
        children: List<DpMeasuredNode>,
        constraints: DpConstraints2,
        horizontal: Boolean,
    ): List<List<DpMeasuredNode>> {
        val mainAvailable =
            if (horizontal) {
                constraints.width.max
            } else {
                constraints.height.max
            }
        if (children.isEmpty()) return emptyList()
        if (mainAvailable == MT_UNBOUNDED) return listOf(children)
        val lines = mutableListOf<MutableList<DpMeasuredNode>>()
        var current = mutableListOf<DpMeasuredNode>()
        var used = 0.0
        for (child in children) {
            val main = if (horizontal) child.size.width else child.size.height
            val gap = if (current.isEmpty()) 0.0 else node.gap
            if (current.isNotEmpty() && used + gap + main > mainAvailable + 1.0e-9) {
                lines += current
                current = mutableListOf()
                used = 0.0
            }
            val addGap = if (current.isEmpty()) 0.0 else node.gap
            current += child
            used += addGap + main
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }

    private fun wrapContentSize(
        node: DpLayoutNode,
        children: List<DpMeasuredNode>,
        constraints: DpConstraints2,
        horizontal: Boolean,
    ): MtSize {
        val lines = wrapLines(node, children, constraints, horizontal)
        if (lines.isEmpty()) return MtSize.Zero
        val lineMains =
            lines.map { line ->
                line.sumOf { if (horizontal) it.size.width else it.size.height } +
                    node.gap * maxOf(0, line.size - 1)
            }
        val lineCrosses =
            lines.map { line ->
                line.maxOf { if (horizontal) it.size.height else it.size.width }
            }
        val crossTotal = lineCrosses.sum() + node.gap * maxOf(0, lines.size - 1)
        return if (horizontal) {
            MtSize(lineMains.max(), crossTotal)
        } else {
            MtSize(crossTotal, lineMains.max())
        }
    }

    /**
     * Arranges a measured tree at [origin], assigning final rects.
     */
    public fun arrange(
        measured: DpMeasuredNode,
        origin: MtOffset,
    ): DpPlacedNode2 {
        val rect = MtRect.fromOffsetSize(origin, measured.size)
        val node = measured.node
        val content = rect.deflate(node.padding)
        val placedChildren = mutableListOf<DpPlacedNode2>()
        when (node.kind) {
            DpLayoutKind.Leaf -> {
                Unit
            }

            DpLayoutKind.Row, DpLayoutKind.Column -> {
                val horizontal = node.kind == DpLayoutKind.Row
                var cursor = if (horizontal) content.left else content.top
                val lineBaseline = measured.children.mapNotNull { it.baseline }.maxOrNull()
                for (child in measured.children) {
                    val crossExtent = if (horizontal) content.height else content.width
                    val childCross = if (horizontal) child.size.height else child.size.width
                    val align = child.node.crossAlign
                    val crossOffset =
                        when (align) {
                            DpCrossAlign.Start, DpCrossAlign.Stretch -> {
                                0.0
                            }

                            DpCrossAlign.Center -> {
                                (crossExtent - childCross) / 2.0
                            }

                            DpCrossAlign.End -> {
                                crossExtent - childCross
                            }

                            DpCrossAlign.Baseline -> {
                                val target = lineBaseline ?: childCross
                                target - (child.baseline ?: childCross)
                            }
                        }
                    val childOrigin =
                        if (horizontal) {
                            MtOffset(cursor, content.top + crossOffset)
                        } else {
                            MtOffset(content.left + crossOffset, cursor)
                        }
                    placedChildren += arrange(child, childOrigin)
                    cursor += (if (horizontal) child.size.width else child.size.height) + node.gap
                }
            }

            DpLayoutKind.WrapRow, DpLayoutKind.WrapColumn -> {
                val horizontal = node.kind == DpLayoutKind.WrapRow
                val constraints = DpConstraints2.atMost(content.size)
                val lines = wrapLines(node, measured.children, constraints, horizontal)
                var crossCursor = if (horizontal) content.top else content.left
                for (line in lines) {
                    var mainCursor = if (horizontal) content.left else content.top
                    val lineCross =
                        line.maxOf {
                            if (horizontal) it.size.height else it.size.width
                        }
                    for (child in line) {
                        val childCross = if (horizontal) child.size.height else child.size.width
                        val crossOffset =
                            when (child.node.crossAlign) {
                                DpCrossAlign.Center -> (lineCross - childCross) / 2.0
                                DpCrossAlign.End -> lineCross - childCross
                                else -> 0.0
                            }
                        val childOrigin =
                            if (horizontal) {
                                MtOffset(mainCursor, crossCursor + crossOffset)
                            } else {
                                MtOffset(crossCursor + crossOffset, mainCursor)
                            }
                        placedChildren += arrange(child, childOrigin)
                        mainCursor +=
                            (if (horizontal) child.size.width else child.size.height) + node.gap
                    }
                    crossCursor += lineCross + node.gap
                }
            }

            DpLayoutKind.Stack -> {
                for (child in measured.children) {
                    val childRect = child.node.anchor.place(content, child.size)
                    placedChildren += arrange(child, childRect.topLeft)
                }
            }
        }
        return DpPlacedNode2(node.id, rect, measured.baseline, placedChildren)
    }

    /**
     * Full layout: measure under [constraints] then arrange at origin.
     */
    public fun layout(
        node: DpLayoutNode,
        constraints: DpConstraints2,
        origin: MtOffset = MtOffset.Zero,
    ): DpPlacedNode2 = arrange(measure(node, constraints), origin)

    /**
     * Intrinsic size of a subtree without full measure, combining
     * child intrinsics per container kind.
     */
    public fun intrinsicsOf(node: DpLayoutNode): DpIntrinsics {
        if (node.kind == DpLayoutKind.Leaf) {
            return node.intrinsics.inflate(node.padding)
        }
        val childIntrinsics = node.children.map { intrinsicsOf(it) }
        val combined =
            when (node.kind) {
                DpLayoutKind.Row -> {
                    DpIntrinsics.combineLinear(
                        childIntrinsics,
                        MtAxis.Horizontal,
                        node.gap,
                        alignBaseline = node.children.any { it.crossAlign == DpCrossAlign.Baseline },
                    )
                }

                DpLayoutKind.Column -> {
                    DpIntrinsics.combineLinear(
                        childIntrinsics,
                        MtAxis.Vertical,
                        node.gap,
                    )
                }

                DpLayoutKind.Stack -> {
                    DpIntrinsics.combineStack(childIntrinsics)
                }

                DpLayoutKind.WrapRow -> {
                    DpIntrinsics(
                        minWidth = childIntrinsics.maxOfOrNull { it.minWidth } ?: 0.0,
                        maxWidth =
                            childIntrinsics.sumOf { it.maxWidth } +
                                node.gap * maxOf(0, childIntrinsics.size - 1),
                        minHeight = childIntrinsics.maxOfOrNull { it.minHeight } ?: 0.0,
                        maxHeight =
                            childIntrinsics.sumOf { it.maxHeight } +
                                node.gap * maxOf(0, childIntrinsics.size - 1),
                    )
                }

                DpLayoutKind.WrapColumn -> {
                    DpIntrinsics(
                        minWidth = childIntrinsics.maxOfOrNull { it.minWidth } ?: 0.0,
                        maxWidth =
                            childIntrinsics.sumOf { it.maxWidth } +
                                node.gap * maxOf(0, childIntrinsics.size - 1),
                        minHeight = childIntrinsics.maxOfOrNull { it.minHeight } ?: 0.0,
                        maxHeight =
                            childIntrinsics.sumOf { it.maxHeight } +
                                node.gap * maxOf(0, childIntrinsics.size - 1),
                    )
                }

                DpLayoutKind.Leaf -> {
                    node.intrinsics
                }
            }
        return combined.inflate(node.padding).normalized()
    }
}

/**
 * Incremental relayout: tracks dirty nodes, propagates dirtiness to
 * ancestors until a relayout boundary, and reports the minimal set
 * of subtrees that must re-measure.
 */
public class DpRelayoutTracker {
    private val parents = mutableMapOf<String, String?>()
    private val boundaries = mutableSetOf<String>()
    private val dirty = mutableSetOf<String>()
    private val measureCounts = mutableMapOf<String, Int>()

    /**
     * Registers a tree shape for dirty propagation.
     */
    public fun register(root: DpLayoutNode) {
        fun walk(
            node: DpLayoutNode,
            parent: String?,
        ) {
            parents[node.id] = parent
            if (node.relayoutBoundary) boundaries += node.id
            for (child in node.children) walk(child, node.id)
        }
        walk(root, null)
    }

    /**
     * Marks [id] dirty and propagates to ancestors, stopping above
     * the first relayout boundary (the boundary itself re-measures,
     * its parent does not).
     */
    public fun markDirty(id: String) {
        var current: String? = id
        while (current != null) {
            dirty += current
            if (current in boundaries && current != id) break
            if (current in boundaries) break
            current = parents[current]
        }
    }

    /**
     * True when [id] needs re-measure.
     */
    public fun isDirty(id: String): Boolean = id in dirty

    /**
     * Dirty ids in registration order of first marking.
     */
    public fun dirtyIds(): Set<String> = dirty.toSet()

    /**
     * Minimal re-measure roots: dirty nodes whose parent is clean or
     * is a boundary above them.
     */
    public fun relayoutRoots(): List<String> =
        dirty.filter { id ->
            val parent = parents[id]
            parent == null || parent !in dirty
        }

    /**
     * Records that [id] was measured, clearing its dirty flag.
     */
    public fun recordMeasured(id: String) {
        dirty -= id
        measureCounts[id] = (measureCounts[id] ?: 0) + 1
    }

    /**
     * How many times [id] has been measured through this tracker.
     */
    public fun measureCount(id: String): Int = measureCounts[id] ?: 0

    /**
     * Clears all dirty flags.
     */
    public fun clear() {
        dirty.clear()
    }
}

/**
 * Measure cache keyed by node id plus a constraints fingerprint.
 * Entries invalidate when the fingerprint changes, which is how
 * resize and density changes flush stale measurements.
 */
public class DpMeasureCache(
    public val capacity: Int = 256,
) {
    private data class Entry(
        val fingerprint: Int,
        val measured: DpMeasuredNode,
    )

    private val entries = mutableMapOf<String, Entry>()
    private val order = mutableListOf<String>()

    /**
     * Cache hits since creation.
     */
    public var hits: Int = 0
        private set

    /**
     * Cache misses since creation.
     */
    public var misses: Int = 0
        private set

    /**
     * Fingerprint of constraints and density for cache keys.
     */
    public fun fingerprint(
        constraints: DpConstraints2,
        density: Double = 1.0,
    ): Int {
        var hash = 17
        hash = hash * 31 + constraints.width.min.hashCode()
        hash = hash * 31 + constraints.width.max.hashCode()
        hash = hash * 31 + constraints.height.min.hashCode()
        hash = hash * 31 + constraints.height.max.hashCode()
        hash = hash * 31 + density.hashCode()
        return hash
    }

    /**
     * Returns the cached measurement or computes and stores it,
     * evicting least-recently-used entries beyond [capacity].
     */
    public fun getOrMeasure(
        node: DpLayoutNode,
        constraints: DpConstraints2,
        density: Double = 1.0,
    ): DpMeasuredNode {
        val print = fingerprint(constraints, density)
        val existing = entries[node.id]
        if (existing != null && existing.fingerprint == print) {
            hits += 1
            order.remove(node.id)
            order += node.id
            return existing.measured
        }
        misses += 1
        val measured = DpMeasurePass.measure(node, constraints)
        entries[node.id] = Entry(print, measured)
        order.remove(node.id)
        order += node.id
        while (order.size > capacity) {
            val evicted = order.removeAt(0)
            entries.remove(evicted)
        }
        return measured
    }

    /**
     * Drops one entry, as when its content changes.
     */
    public fun invalidate(id: String) {
        entries.remove(id)
        order.remove(id)
    }

    /**
     * Drops every entry.
     */
    public fun invalidateAll() {
        entries.clear()
        order.clear()
    }

    /**
     * Current entry count.
     */
    public val size: Int get() = entries.size
}
