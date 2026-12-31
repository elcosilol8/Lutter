package dev.rotalex.lutter.runtime.multitarget

/**
 * Placed node tree produced by the layout solver. Rectangles
 * are absolute in viewport coordinates. Scroll containers keep their
 * content size and offset so hosts can clip and hit-test correctly.
 */

import dev.rotalex.lutter.model.multitarget.MtId

/**
 * One node after layout, with absolute bounds and placed children.
 */
public data class MtPlacedNode(
    public val node: MtResolvedNode,
    public val rect: MtRect,
    public val children: List<MtPlacedNode> = emptyList(),
    public val baseline: Double = 0.0,
    public val contentSize: MtSize = rect.size,
    public val scrollOffset: MtOffset = MtOffset.Zero,
    public val overflowX: Boolean = false,
    public val overflowY: Boolean = false,
) {
    /**
     * Node id shortcut.
     */
    public val id: MtId get() = node.id

    /**
     * Kind shortcut.
     */
    public val kind: String get() = node.kind

    /**
     * True when content exceeds the viewport on either axis.
     */
    public val hasOverflow: Boolean get() = overflowX || overflowY

    /**
     * True when this node can scroll further down.
     */
    public val canScrollDown: Boolean
        get() = scrollOffset.y + rect.height < contentSize.height - 0.5

    /**
     * True when this node can scroll further right.
     */
    public val canScrollRight: Boolean
        get() = scrollOffset.x + rect.width < contentSize.width - 0.5

    /**
     * Depth-first walk including this node.
     */
    public fun walk(visit: (MtPlacedNode) -> Unit) {
        visit(this)
        for (child in children) child.walk(visit)
    }

    /**
     * All placed nodes depth-first.
     */
    public fun flatten(): List<MtPlacedNode> {
        val out = mutableListOf<MtPlacedNode>()
        walk { out += it }
        return out
    }

    /**
     * Finds a placed node by id.
     */
    public fun findById(target: MtId): MtPlacedNode? {
        if (id == target) return this
        for (child in children) {
            val found = child.findById(target)
            if (found != null) return found
        }
        return null
    }

    /**
     * Path from this node down to [target], inclusive, or empty.
     */
    public fun pathTo(target: MtId): List<MtPlacedNode> {
        if (id == target) return listOf(this)
        for (child in children) {
            val sub = child.pathTo(target)
            if (sub.isNotEmpty()) return listOf(this) + sub
        }
        return emptyList()
    }

    /**
     * Deepest visible node containing [point]. Later siblings
     *     win, matching paint order. Disabled nodes still hit so parents
     *     can explain why nothing happened; callers filter as needed.
     */
    public fun hitTest(point: MtOffset): MtPlacedNode? {
        if (!node.visible || !rect.contains(point)) return null
        for (child in children.asReversed()) {
            val hit = child.hitTest(point)
            if (hit != null) return hit
        }
        return this
    }

    /**
     * All nodes containing [point], deepest first. Used by
     *     event dispatch to build the capture and bubble path.
     */
    public fun hitPath(point: MtOffset): List<MtPlacedNode> {
        if (!node.visible || !rect.contains(point)) return emptyList()
        for (child in children.asReversed()) {
            val sub = child.hitPath(point)
            if (sub.isNotEmpty()) return sub + this
        }
        return listOf(this)
    }

    /**
     * Nodes intersecting [area], for rubber-band selection
     *     and visibility tracking.
     */
    public fun intersecting(area: MtRect): List<MtPlacedNode> =
        flatten().filter { it.node.visible && it.rect.overlaps(area) }

    /**
     * Interactive nodes in reading order: top to bottom,
     *     then left to right within a row band.
     */
    public fun interactiveInReadingOrder(): List<MtPlacedNode> =
        flatten()
            .filter { it.node.visible && it.node.enabled && it.node.spec.interactive }
            .sortedWith(compareBy({ it.rect.top / 24.0 }, { it.rect.left }))

    /**
     * Total placed node count.
     */
    public fun nodeCount(): Int = 1 + children.sumOf { it.nodeCount() }

    /**
     * Text rendering of the placed tree for golden tests
     *     and layout debugging. One node per line, indented by depth.
     */
    public fun dump(): String {
        val out = StringBuilder()

        fun render(
            placed: MtPlacedNode,
            depth: Int,
        ) {
            repeat(depth) { out.append("  ") }
            out.append(placed.kind)
            out.append(" #").append(placed.id.value)
            out.append(" [")
            out.append(formatMtNumber(placed.rect.left)).append(",")
            out.append(formatMtNumber(placed.rect.top)).append(" ")
            out.append(formatMtNumber(placed.rect.width)).append("x")
            out.append(formatMtNumber(placed.rect.height)).append("]")
            if (placed.hasOverflow) out.append(" overflow")
            out.append('\n')
            for (child in placed.children) render(child, depth + 1)
        }
        render(this, 0)
        return out.toString().trimEnd()
    }
}

/**
 * Layout output: placed tree plus non-fatal diagnostics.
 */
public data class MtLayoutResult(
    public val root: MtPlacedNode,
    public val diagnostics: List<String> = emptyList(),
    public val viewport: MtSize = root.rect.size,
) {
    /**
     * True when any node overflowed its bounds.
     */
    public val hasOverflow: Boolean get() = root.flatten().any { it.hasOverflow }
}

/**
 * One difference between two placed trees.
 */
public data class MtLayoutChange(
    public val id: MtId,
    public val kind: String,
    public val oldRect: MtRect?,
    public val newRect: MtRect?,
) {
    /**
     * True when the node only appeared in the new tree.
     */
    public val added: Boolean get() = oldRect == null

    /**
     * True when the node only existed in the old tree.
     */
    public val removed: Boolean get() = newRect == null

    /**
     * True when position changed but size did not.
     */
    public val moved: Boolean
        get() =
            oldRect != null &&
                newRect != null &&
                oldRect.size == newRect.size &&
                oldRect.topLeft != newRect.topLeft

    /**
     * True when size changed.
     */
    public val resized: Boolean
        get() = oldRect != null && newRect != null && oldRect.size != newRect.size
}

/**
 * Diffs two placed trees by node id. The runtime uses this
 * to animate layout changes and to report what a state change moved.
 */
public fun diffPlacedTrees(
    old: MtPlacedNode,
    new: MtPlacedNode,
): List<MtLayoutChange> {
    val oldById = old.flatten().associateBy { it.id }
    val newById = new.flatten().associateBy { it.id }
    val changes = mutableListOf<MtLayoutChange>()
    for ((id, placed) in newById) {
        val before = oldById[id]
        if (before == null) {
            changes += MtLayoutChange(id, placed.kind, null, placed.rect)
        } else if (before.rect != placed.rect) {
            changes += MtLayoutChange(id, placed.kind, before.rect, placed.rect)
        }
    }
    for ((id, placed) in oldById) {
        if (id !in newById) {
            changes += MtLayoutChange(id, placed.kind, placed.rect, null)
        }
    }
    return changes
}

/**
 * Fraction of a node visible inside a viewport, accounting
 * for clipping by scroll ancestors is the caller's job; this is the
 * plain rectangle intersection.
 */
public fun MtPlacedNode.visibleFraction(viewport: MtRect): Double = rect.visibleFractionWithin(viewport)

/**
 * Nearest interactive node to [point] within [maxDistance],
 * for forgiving touch targets. Returns null when none is close.
 */
public fun MtPlacedNode.nearestInteractive(
    point: MtOffset,
    maxDistance: Double = 24.0,
): MtPlacedNode? {
    hitTest(point)?.let { hit ->
        if (hit.node.spec.interactive && hit.node.enabled) return hit
    }
    var best: MtPlacedNode? = null
    var bestDistance = maxDistance
    for (placed in flatten()) {
        if (!placed.node.spec.interactive || !placed.node.enabled || !placed.node.visible) continue
        val clamped = point.coerceIn(placed.rect)
        val distance = point.distanceTo(clamped)
        if (distance < bestDistance) {
            bestDistance = distance
            best = placed
        }
    }
    return best
}
