package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One flattened row of the layers panel.
 */
public data class EdLayerRow(
    val node: MtNode,
    val depth: Int,
    val hasChildren: Boolean,
    val expanded: Boolean,
    val visible: Boolean,
    val locked: Boolean,
    val selected: Boolean,
) {
    /**
     * Display label for the row.
     */
    val label: String get() = EdNaming.displayName(node)

    /**
     * Indentation in pixels for the row depth.
     */
    val indentPx: Double get() = depth * 16.0
}

/**
 * Layers panel state: expansion, visibility and lock overrides kept
 * outside the document so they never pollute generated code.
 */
public class EdLayersState {
    private val expandedIds = mutableSetOf<MtId>()
    private val hiddenIds = mutableSetOf<MtId>()
    private val lockedIds = mutableSetOf<MtId>()

    /**
     * Expands one node.
     */
    public fun expand(id: MtId) {
        expandedIds.add(id)
    }

    /**
     * Collapses one node.
     */
    public fun collapse(id: MtId) {
        expandedIds.remove(id)
    }

    /**
     * Toggles expansion, returning the new state.
     */
    public fun toggleExpanded(id: MtId): Boolean =
        if (id in expandedIds) {
            expandedIds.remove(id)
            false
        } else {
            expandedIds.add(id)
            true
        }

    /**
     * Expands every container in the tree.
     */
    public fun expandAll(tree: MtNode) {
        for (node in EdTree.preorder(tree)) {
            if (node.children.isNotEmpty()) expandedIds.add(node.id)
        }
    }

    /**
     * Collapses everything except the root.
     */
    public fun collapseAll(tree: MtNode) {
        expandedIds.clear()
        expandedIds.add(tree.id)
    }

    /**
     * Expands the path to [nodeId] so it becomes visible in the panel.
     */
    public fun reveal(
        tree: MtNode,
        nodeId: MtId,
    ) {
        for (ancestor in EdTree.pathTo(tree, nodeId)) {
            expandedIds.add(ancestor.id)
        }
    }

    /**
     * True when [id] is expanded.
     */
    public fun isExpanded(id: MtId): Boolean = id in expandedIds

    /**
     * Sets editor-only visibility for a node.
     */
    public fun setHidden(
        id: MtId,
        hidden: Boolean,
    ) {
        if (hidden) hiddenIds.add(id) else hiddenIds.remove(id)
    }

    /**
     * True when a node is hidden in the editor, by override or by its own
     * visible property being false.
     */
    public fun isHidden(node: MtNode): Boolean = node.id in hiddenIds || node.prop("visible") == MtValue.Bool(false)

    /**
     * Sets the lock state of a node; locked nodes refuse edits.
     */
    public fun setLocked(
        id: MtId,
        locked: Boolean,
    ) {
        if (locked) lockedIds.add(id) else lockedIds.remove(id)
    }

    /**
     * True when a node is locked directly or through an ancestor.
     */
    public fun isEffectivelyLocked(
        tree: MtNode,
        nodeId: MtId,
    ): Boolean = EdTree.pathTo(tree, nodeId).any { it.id in lockedIds }

    /**
     * Flattened visible rows for rendering, honoring expansion.
     */
    public fun rows(
        tree: MtNode,
        selection: EdSelection,
    ): List<EdLayerRow> {
        val result = mutableListOf<EdLayerRow>()

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            val expanded = node.id in expandedIds || depth == 0
            result.add(
                EdLayerRow(
                    node = node,
                    depth = depth,
                    hasChildren = node.children.isNotEmpty(),
                    expanded = expanded,
                    visible = !isHidden(node),
                    locked = node.id in lockedIds,
                    selected = node.id in selection.ids,
                ),
            )
            if (expanded) {
                node.children.forEach { walk(it, depth + 1) }
            }
        }
        walk(tree, 0)
        return result
    }

    /**
     * Rows matching a search query, with ancestors included for context.
     */
    public fun searchRows(
        tree: MtNode,
        selection: EdSelection,
        query: String,
    ): List<EdLayerRow> {
        if (query.isBlank()) return rows(tree, selection)
        val needle = query.lowercase()
        val matched =
            EdTree
                .preorder(tree)
                .filter { node ->
                    EdNaming.displayName(node).lowercase().contains(needle) ||
                        node.kind.lowercase().contains(needle) ||
                        node.id.value
                            .lowercase()
                            .contains(needle)
                }.map { it.id }
                .toSet()
        val withAncestors = matched.toMutableSet()
        for (id in matched) {
            for (ancestor in EdTree.pathTo(tree, id)) {
                withAncestors.add(ancestor.id)
            }
        }
        val result = mutableListOf<EdLayerRow>()

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            if (node.id !in withAncestors) return
            result.add(
                EdLayerRow(
                    node = node,
                    depth = depth,
                    hasChildren = node.children.isNotEmpty(),
                    expanded = true,
                    visible = !isHidden(node),
                    locked = node.id in lockedIds,
                    selected = node.id in selection.ids,
                ),
            )
            node.children.forEach { walk(it, depth + 1) }
        }
        walk(tree, 0)
        return result
    }

    /**
     * Drops state for identifiers no longer in the tree.
     */
    public fun prune(tree: MtNode) {
        val present = EdTree.allIds(tree)
        expandedIds.retainAll(present)
        hiddenIds.retainAll(present)
        lockedIds.retainAll(present)
    }

    /**
     * Counts of hidden and locked nodes.
     */
    public fun counts(): Pair<Int, Int> = hiddenIds.size to lockedIds.size
}

/**
 * Drag-and-drop reparenting rules for the layers panel.
 */
public object EdLayerDragDrop {
    /**
     * Drop position relative to a target row.
     */
    public enum class DropPosition {
        BEFORE,
        INSIDE,
        AFTER,
    }

    /**
     * Drop position from the pointer fraction within a row height:
     * top quarter before, middle inside, bottom quarter after.
     */
    public fun positionFor(
        fraction: Double,
        targetIsContainer: Boolean,
    ): DropPosition =
        when {
            fraction < 0.25 -> DropPosition.BEFORE
            fraction > 0.75 -> DropPosition.AFTER
            targetIsContainer -> DropPosition.INSIDE
            fraction < 0.5 -> DropPosition.BEFORE
            else -> DropPosition.AFTER
        }

    /**
     * True when dropping [draggedId] onto [targetId] is legal: not onto
     * itself, not into its own subtree, not the root being dragged.
     */
    public fun canDrop(
        tree: MtNode,
        draggedId: MtId,
        targetId: MtId,
    ): Boolean {
        if (draggedId == targetId) return false
        if (tree.id == draggedId) return false
        val dragged = EdTree.find(tree, draggedId) ?: return false
        if (EdTree.contains(dragged, targetId)) return false
        return EdTree.contains(tree, targetId)
    }

    /**
     * Move operation for a drop, or null when illegal.
     */
    public fun dropOp(
        tree: MtNode,
        draggedId: MtId,
        targetId: MtId,
        position: DropPosition,
    ): EdOp? {
        if (!canDrop(tree, draggedId, targetId)) return null
        return when (position) {
            DropPosition.INSIDE -> {
                val target = EdTree.find(tree, targetId) ?: return null
                EdOp.MoveNode(draggedId, targetId, target.children.size)
            }

            DropPosition.BEFORE, DropPosition.AFTER -> {
                val parent = EdTree.parentOf(tree, targetId) ?: return null
                val targetIndex = parent.children.indexOfFirst { it.id == targetId }
                val draggedParent = EdTree.parentOf(tree, draggedId)
                var index =
                    if (position == DropPosition.BEFORE) {
                        targetIndex
                    } else {
                        targetIndex + 1
                    }
                if (draggedParent?.id == parent.id) {
                    val draggedIndex =
                        parent.children
                            .indexOfFirst { it.id == draggedId }
                    if (draggedIndex < index) index -= 1
                }
                EdOp.MoveNode(draggedId, parent.id, index)
            }
        }
    }
}
