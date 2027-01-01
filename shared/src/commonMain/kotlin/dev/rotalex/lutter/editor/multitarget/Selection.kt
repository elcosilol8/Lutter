package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.abs

/**
 * One laid-out node as hit testing sees it: identity, kind, bounds, depth
 * in the tree and paint order. The layout engine produces these; selection
 * logic never touches the document tree directly.
 */
public data class MtHitNode(
    val id: MtId,
    val kind: String,
    val bounds: MtRect,
    val depth: Int,
    val paintOrder: Int,
    val parentId: MtId? = null,
    val locked: Boolean = false,
    val hidden: Boolean = false,
    val interactive: Boolean = true,
) {
    val area: Double get() = bounds.area
    val isSelectable: Boolean get() = !locked && !hidden && interactive
}

/** How a click resolves when several nodes overlap at the point. */
public enum class MtPickStrategy {
    /** Deepest node wins; ties broken by smallest area, then paint order. */
    DEEPEST,

    /** Smallest area wins regardless of depth. */
    SMALLEST,

    /** Topmost painted node wins regardless of depth. */
    TOPMOST,

    /** First click selects the container, repeated clicks drill down. */
    DRILL_DOWN,
}

/** Result of hit testing one point. */
public data class MtPickResult(
    val point: MtPoint,
    val candidates: List<MtHitNode>,
    val chosen: MtHitNode?,
    val ambiguous: Boolean,
) {
    val hasHit: Boolean get() = chosen != null
    val candidateCount: Int get() = candidates.size

    /** Candidates other than the chosen one, for the ambiguity menu. */
    val alternatives: List<MtHitNode>
        get() = candidates.filter { it.id != chosen?.id }
}

/**
 * Unambiguous selection engine (pending idea 7).
 *
 * Overlapping nodes are the norm in UI trees: a label inside a button
 * inside a card inside a column all contain the click point. The engine
 * ranks candidates deterministically, reports ambiguity instead of hiding
 * it, and supports cycling through the stack with repeated clicks or Tab,
 * so every node at a point is reachable without the outline panel.
 */
public object MtPicker {
    /** All selectable nodes containing [point], best candidate first. */
    public fun candidatesAt(
        nodes: List<MtHitNode>,
        point: MtPoint,
        tolerance: Double = 0.0,
    ): List<MtHitNode> {
        val probe =
            if (tolerance > 0.0) {
                MtRect(point.x - tolerance, point.y - tolerance, tolerance * 2, tolerance * 2)
            } else {
                null
            }
        return nodes
            .filter { node ->
                node.isSelectable &&
                    (
                        node.bounds.contains(point) ||
                            (probe != null && node.bounds.intersects(probe))
                    )
            }.sortedWith(candidateComparator())
    }

    private fun candidateComparator(): Comparator<MtHitNode> =
        compareByDescending<MtHitNode> { it.depth }
            .thenBy { it.area }
            .thenByDescending { it.paintOrder }

    /**
     * Picks one node at [point]. Ambiguity is reported when the runner-up
     * has the same depth and near-equal area as the winner, meaning the
     * ranking is effectively arbitrary and the UI should offer a menu.
     */
    public fun pick(
        nodes: List<MtHitNode>,
        point: MtPoint,
        strategy: MtPickStrategy = MtPickStrategy.DEEPEST,
        tolerance: Double = 0.0,
    ): MtPickResult {
        val candidates = candidatesAt(nodes, point, tolerance)
        if (candidates.isEmpty()) return MtPickResult(point, emptyList(), null, false)
        val chosen =
            when (strategy) {
                MtPickStrategy.DEEPEST, MtPickStrategy.DRILL_DOWN -> {
                    candidates.first()
                }

                MtPickStrategy.SMALLEST -> {
                    candidates.minByOrNull { it.area } ?: candidates.first()
                }

                MtPickStrategy.TOPMOST -> {
                    candidates.maxByOrNull { it.paintOrder } ?: candidates.first()
                }
            }
        val runnerUp = candidates.firstOrNull { it.id != chosen.id }
        val ambiguous =
            runnerUp != null &&
                runnerUp.depth == chosen.depth &&
                abs(runnerUp.area - chosen.area) <= chosen.area * 0.05 &&
                runnerUp.parentId == chosen.parentId
        return MtPickResult(point, candidates, chosen, ambiguous)
    }

    /**
     * Cycles through the candidate stack at [point]: given the currently
     * selected id, returns the next candidate, wrapping to the first.
     * This is the repeated-click and Tab-through-stack behaviour.
     */
    public fun cycleAt(
        nodes: List<MtHitNode>,
        point: MtPoint,
        currentId: MtId?,
        step: Int = 1,
    ): MtHitNode? {
        val candidates = candidatesAt(nodes, point)
        if (candidates.isEmpty()) return null
        val index = candidates.indexOfFirst { it.id == currentId }
        if (index < 0) return candidates.first()
        val next = ((index + step) % candidates.size + candidates.size) % candidates.size
        return candidates[next]
    }

    /** Ancestor chain of [id] from root to the node itself. */
    public fun ancestry(
        nodes: List<MtHitNode>,
        id: MtId,
    ): List<MtHitNode> {
        val byId = nodes.associateBy { it.id }
        val chain = mutableListOf<MtHitNode>()
        var current = byId[id]
        val guard = mutableSetOf<MtId>()
        while (current != null && guard.add(current.id)) {
            chain.add(current)
            current = current.parentId?.let { byId[it] }
        }
        return chain.reversed()
    }

    /** Direct children of [parentId] in paint order. */
    public fun childrenOf(
        nodes: List<MtHitNode>,
        parentId: MtId?,
    ): List<MtHitNode> = nodes.filter { it.parentId == parentId }.sortedBy { it.paintOrder }

    /** Siblings of [id] including itself, in paint order. */
    public fun siblingsOf(
        nodes: List<MtHitNode>,
        id: MtId,
    ): List<MtHitNode> {
        val node = nodes.firstOrNull { it.id == id } ?: return emptyList()
        return childrenOf(nodes, node.parentId)
    }

    /** Next or previous sibling, wrapping; null when there is none. */
    public fun siblingStep(
        nodes: List<MtHitNode>,
        id: MtId,
        step: Int,
    ): MtHitNode? {
        val siblings = siblingsOf(nodes, id).filter { it.isSelectable }
        if (siblings.size <= 1) return null
        val index = siblings.indexOfFirst { it.id == id }
        if (index < 0) return null
        return siblings[((index + step) % siblings.size + siblings.size) % siblings.size]
    }

    /** Parent of [id], for Escape-to-parent selection. */
    public fun parentOf(
        nodes: List<MtHitNode>,
        id: MtId,
    ): MtHitNode? {
        val node = nodes.firstOrNull { it.id == id } ?: return null
        return node.parentId?.let { parentId -> nodes.firstOrNull { it.id == parentId } }
    }

    /** First selectable child of [id], for Enter-to-drill selection. */
    public fun firstChildOf(
        nodes: List<MtHitNode>,
        id: MtId,
    ): MtHitNode? = childrenOf(nodes, id).firstOrNull { it.isSelectable }

    /**
     * Marquee selection: nodes intersecting [rect]. With [fullyContained]
     * only nodes completely inside count; containers that fully contain the
     * marquee are excluded so dragging inside a card does not select it.
     */
    public fun marquee(
        nodes: List<MtHitNode>,
        rect: MtRect,
        fullyContained: Boolean = false,
    ): List<MtHitNode> =
        nodes
            .filter { node ->
                if (!node.isSelectable) return@filter false
                if (node.bounds.contains(rect) && node.bounds.area > rect.area) return@filter false
                if (fullyContained) rect.contains(node.bounds) else node.bounds.intersects(rect)
            }.sortedBy { it.paintOrder }

    /**
     * Removes descendants of other selected nodes, keeping only the
     * topmost selected roots. Used before move, delete and grouping so an
     * operation never applies twice to a subtree.
     */
    public fun pruneDescendants(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): Set<MtId> {
        val byId = nodes.associateBy { it.id }

        fun hasSelectedAncestor(id: MtId): Boolean {
            var current = byId[id]?.parentId
            val guard = mutableSetOf<MtId>()
            while (current != null && guard.add(current)) {
                if (current in selected) return true
                current = byId[current]?.parentId
            }
            return false
        }
        return selected.filter { !hasSelectedAncestor(it) }.toSet()
    }

    /** True when [ancestor] is a strict ancestor of [id]. */
    public fun isAncestor(
        nodes: List<MtHitNode>,
        ancestor: MtId,
        id: MtId,
    ): Boolean {
        val byId = nodes.associateBy { it.id }
        var current = byId[id]?.parentId
        val guard = mutableSetOf<MtId>()
        while (current != null && guard.add(current)) {
            if (current == ancestor) return true
            current = byId[current]?.parentId
        }
        return false
    }
}

/** How a selection change combines with the existing selection. */
public enum class MtSelectionMode {
    /** Replace the selection with the new ids. */
    REPLACE,

    /** Add ids to the selection (shift-click). */
    ADD,

    /** Toggle each id (command-click). */
    TOGGLE,

    /** Remove ids from the selection. */
    SUBTRACT,
}

/**
 * Immutable selection state with history.
 *
 * Keeps an ordered set (first selected is the primary, used as the anchor
 * for alignment and the inspector), the last pick point for stack cycling,
 * and a bounded undo history of selections separate from document undo.
 */
public data class MtSelectionState(
    val selected: List<MtId> = emptyList(),
    val lastPickPoint: MtPoint? = null,
    val lastCandidates: List<MtId> = emptyList(),
    val history: List<List<MtId>> = emptyList(),
    val historyIndex: Int = -1,
) {
    val primary: MtId? get() = selected.firstOrNull()
    val isEmpty: Boolean get() = selected.isEmpty()
    val isSingle: Boolean get() = selected.size == 1
    val isMultiple: Boolean get() = selected.size > 1
    val count: Int get() = selected.size

    public fun contains(id: MtId): Boolean = id in selected

    public fun containsAll(ids: Collection<MtId>): Boolean = selected.containsAll(ids)

    /** Applies [ids] under [mode], recording history when it changes. */
    public fun apply(
        ids: List<MtId>,
        mode: MtSelectionMode,
    ): MtSelectionState {
        val next =
            when (mode) {
                MtSelectionMode.REPLACE -> {
                    ids.distinct()
                }

                MtSelectionMode.ADD -> {
                    (selected + ids).distinct()
                }

                MtSelectionMode.TOGGLE -> {
                    val result = selected.toMutableList()
                    for (id in ids) {
                        if (id in result) result.remove(id) else result.add(id)
                    }
                    result
                }

                MtSelectionMode.SUBTRACT -> {
                    selected.filter { it !in ids }
                }
            }
        if (next == selected) return this
        return pushHistory(next)
    }

    public fun select(id: MtId): MtSelectionState = apply(listOf(id), MtSelectionMode.REPLACE)

    public fun add(id: MtId): MtSelectionState = apply(listOf(id), MtSelectionMode.ADD)

    public fun toggle(id: MtId): MtSelectionState = apply(listOf(id), MtSelectionMode.TOGGLE)

    public fun deselect(id: MtId): MtSelectionState = apply(listOf(id), MtSelectionMode.SUBTRACT)

    public fun clear(): MtSelectionState = apply(emptyList(), MtSelectionMode.REPLACE)

    public fun selectAll(ids: List<MtId>): MtSelectionState = apply(ids, MtSelectionMode.REPLACE)

    /** Records a pick so repeated clicks at the same point can cycle. */
    public fun withPick(result: MtPickResult): MtSelectionState {
        val chosen =
            result.chosen ?: return clear().copy(
                lastPickPoint = result.point,
                lastCandidates = emptyList(),
            )
        return select(chosen.id).copy(
            lastPickPoint = result.point,
            lastCandidates = result.candidates.map { it.id },
        )
    }

    /**
     * True when a click at [point] should cycle the stack instead of
     * picking fresh: same point within [epsilon] and candidates remain.
     */
    public fun shouldCycle(
        point: MtPoint,
        epsilon: Double = 2.0,
    ): Boolean {
        val last = lastPickPoint ?: return false
        return lastCandidates.size > 1 && last.distanceTo(point) <= epsilon
    }

    /** Next id in the recorded candidate stack after the primary. */
    public fun nextInStack(step: Int = 1): MtId? {
        if (lastCandidates.isEmpty()) return null
        val index = lastCandidates.indexOf(primary)
        if (index < 0) return lastCandidates.first()
        val next =
            ((index + step) % lastCandidates.size + lastCandidates.size) %
                lastCandidates.size
        return lastCandidates[next]
    }

    /** Drops ids that no longer exist after a document edit. */
    public fun retainExisting(existing: Set<MtId>): MtSelectionState {
        val kept = selected.filter { it in existing }
        return if (kept == selected) {
            this
        } else {
            copy(
                selected = kept,
                lastCandidates = lastCandidates.filter { it in existing },
            )
        }
    }

    /** Combined bounds of the selection, null when empty or unknown. */
    public fun bounds(nodes: List<MtHitNode>): MtRect? {
        val rects = nodes.filter { it.id in selected }.map { it.bounds }
        return MtRect.boundingOf(rects)
    }

    private fun pushHistory(next: List<MtId>): MtSelectionState {
        val trimmed = history.take(historyIndex + 1)
        val newHistory = (trimmed + listOf(next)).takeLast(MAX_HISTORY)
        return copy(
            selected = next,
            history = newHistory,
            historyIndex = newHistory.lastIndex,
        )
    }

    val canUndoSelection: Boolean get() = historyIndex > 0
    val canRedoSelection: Boolean get() = historyIndex < history.lastIndex

    public fun undoSelection(): MtSelectionState {
        if (!canUndoSelection) return this
        val index = historyIndex - 1
        return copy(selected = history[index], historyIndex = index)
    }

    public fun redoSelection(): MtSelectionState {
        if (!canRedoSelection) return this
        val index = historyIndex + 1
        return copy(selected = history[index], historyIndex = index)
    }

    public companion object {
        public const val MAX_HISTORY: Int = 50
        public val EMPTY: MtSelectionState = MtSelectionState()
    }
}

/** Breadcrumb entry for the selection ancestry bar. */
public data class MtBreadcrumb(
    val id: MtId,
    val kind: String,
    val label: String,
    val isCurrent: Boolean,
)

/** Builds breadcrumbs root-to-node for [id], labelling by kind and id. */
public fun mtBreadcrumbs(
    nodes: List<MtHitNode>,
    id: MtId,
): List<MtBreadcrumb> {
    val chain = MtPicker.ancestry(nodes, id)
    return chain.mapIndexed { index, node ->
        MtBreadcrumb(
            id = node.id,
            kind = node.kind,
            label = node.kind + " " + node.id.value,
            isCurrent = index == chain.lastIndex,
        )
    }
}

/**
 * Hover state: the node under the pointer and whether it differs from the
 * selection, so the canvas can draw a hover outline without flicker when
 * the pointer moves inside the same node.
 */
public data class MtHoverState(
    val hoveredId: MtId? = null,
    val point: MtPoint? = null,
) {
    public fun update(
        nodes: List<MtHitNode>,
        point: MtPoint,
    ): MtHoverState {
        val hit = MtPicker.pick(nodes, point).chosen
        return MtHoverState(hit?.id, point)
    }

    public fun clear(): MtHoverState = MtHoverState()

    /** True when a hover outline should be drawn over the selection. */
    public fun shouldOutline(selection: MtSelectionState): Boolean =
        hoveredId != null && hoveredId !in selection.selected
}
