package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp

/**
 * Pure document tree edit operations behind the contextual actions
 * (pending idea 11): insert, remove, move, reorder, wrap, unwrap and
 * duplicate with id remapping. Every operation returns a new tree and
 * never mutates the input, so undo is just keeping the previous tree.
 */
public object MtNodeTreeOps {
    /** Finds a node by id, or null. */
    public fun find(
        root: MtNode,
        id: MtId,
    ): MtNode? {
        if (root.id == id) return root
        for (child in root.children) {
            find(child, id)?.let { return it }
        }
        return null
    }

    /** Parent of [id], or null for the root and missing nodes. */
    public fun parentOf(
        root: MtNode,
        id: MtId,
    ): MtNode? {
        for (child in root.children) {
            if (child.id == id) return root
            parentOf(child, id)?.let { return it }
        }
        return null
    }

    /** Index of [id] among its siblings, -1 when absent or root. */
    public fun indexOf(
        root: MtNode,
        id: MtId,
    ): Int {
        val parent = parentOf(root, id) ?: return -1
        return parent.children.indexOfFirst { it.id == id }
    }

    /** All ids in the tree. */
    public fun allIds(root: MtNode): Set<MtId> {
        val ids = mutableSetOf<MtId>()

        fun walk(node: MtNode) {
            ids.add(node.id)
            for (child in node.children) walk(child)
        }
        walk(root)
        return ids
    }

    /** Replaces the node [id] with [replacement] everywhere it appears. */
    public fun replace(
        root: MtNode,
        id: MtId,
        replacement: MtNode,
    ): MtNode {
        if (root.id == id) return replacement
        return root.copy(
            children = root.children.map { replace(it, id, replacement) },
        )
    }

    /** Transforms the node [id] with [transform]. */
    public fun update(
        root: MtNode,
        id: MtId,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        val node = find(root, id) ?: return root
        return replace(root, id, transform(node))
    }

    /** Sets or removes one property on a node. Null value removes it. */
    public fun setProp(
        root: MtNode,
        id: MtId,
        name: String,
        value: dev.rotalex.lutter.model.multitarget.MtValue?,
    ): MtNode =
        update(root, id) { node ->
            val without = node.props.filter { it.name != name }
            node.copy(
                props = if (value == null) without else without + MtProp(name, value),
            )
        }

    /** Inserts [child] into [parentId] at [index], clamped to bounds. */
    public fun insert(
        root: MtNode,
        parentId: MtId,
        child: MtNode,
        index: Int = Int.MAX_VALUE,
    ): MtNode =
        update(root, parentId) { parent ->
            val at = index.coerceIn(0, parent.children.size)
            val children = parent.children.toMutableList()
            children.add(at, child)
            parent.copy(children = children)
        }

    /** Inserts [child] as the sibling after [siblingId]. */
    public fun insertAfter(
        root: MtNode,
        siblingId: MtId,
        child: MtNode,
    ): MtNode {
        val parent = parentOf(root, siblingId) ?: return root
        val index = parent.children.indexOfFirst { it.id == siblingId }
        return insert(root, parent.id, child, index + 1)
    }

    /** Inserts [child] as the sibling before [siblingId]. */
    public fun insertBefore(
        root: MtNode,
        siblingId: MtId,
        child: MtNode,
    ): MtNode {
        val parent = parentOf(root, siblingId) ?: return root
        val index = parent.children.indexOfFirst { it.id == siblingId }
        return insert(root, parent.id, child, index)
    }

    /** Removes [id] and its subtree. Removing the root returns it unchanged. */
    public fun remove(
        root: MtNode,
        id: MtId,
    ): MtNode {
        if (root.id == id) return root
        return root.copy(
            children =
                root.children
                    .filter { it.id != id }
                    .map { remove(it, id) },
        )
    }

    /** Removes every id in [ids], pruning descendants automatically. */
    public fun removeAll(
        root: MtNode,
        ids: Set<MtId>,
    ): MtNode {
        var result = root
        for (id in ids) result = remove(result, id)
        return result
    }

    /**
     * Moves [id] into [newParentId] at [index]. Moving a node into its
     * own subtree is rejected by returning the tree unchanged.
     */
    public fun move(
        root: MtNode,
        id: MtId,
        newParentId: MtId,
        index: Int = Int.MAX_VALUE,
    ): MtNode {
        val node = find(root, id) ?: return root
        if (find(node, newParentId) != null) return root
        if (find(root, newParentId) == null) return root
        val without = remove(root, id)
        return insert(without, newParentId, node, index)
    }

    /** Reorders [id] within its parent by [step] positions. */
    public fun reorder(
        root: MtNode,
        id: MtId,
        step: Int,
    ): MtNode {
        val parent = parentOf(root, id) ?: return root
        val from = parent.children.indexOfFirst { it.id == id }
        val to = (from + step).coerceIn(0, parent.children.lastIndex)
        if (from == to) return root
        return update(root, parent.id) { node ->
            val children = node.children.toMutableList()
            val moved = children.removeAt(from)
            children.add(to, moved)
            node.copy(children = children)
        }
    }

    public fun bringForward(
        root: MtNode,
        id: MtId,
    ): MtNode = reorder(root, id, 1)

    public fun sendBackward(
        root: MtNode,
        id: MtId,
    ): MtNode = reorder(root, id, -1)

    public fun bringToFront(
        root: MtNode,
        id: MtId,
    ): MtNode = reorder(root, id, Int.MAX_VALUE / 2)

    public fun sendToBack(
        root: MtNode,
        id: MtId,
    ): MtNode = reorder(root, id, -Int.MAX_VALUE / 2)

    /**
     * Duplicates the subtree at [id] as its next sibling, remapping every
     * id through [idFactory] so the copy never collides with the original.
     * Returns the new tree and the new root id of the copy.
     */
    public fun duplicate(
        root: MtNode,
        id: MtId,
        idFactory: (MtId) -> MtId,
    ): Pair<MtNode, MtId?> {
        val node = find(root, id) ?: return root to null
        val copy = remapIds(node, idFactory)
        val parent = parentOf(root, id)
        val next =
            if (parent == null) {
                root.copy(children = root.children + copy)
            } else {
                insertAfter(root, id, copy)
            }
        return next to copy.id
    }

    /** Deep-copies [node] with fresh ids from [idFactory]. */
    public fun remapIds(
        node: MtNode,
        idFactory: (MtId) -> MtId,
    ): MtNode =
        node.copy(
            id = idFactory(node.id),
            children = node.children.map { remapIds(it, idFactory) },
        )

    /**
     * Wraps [ids] in a new container of [kind]. The wrapper takes the
     * position of the first wrapped node in their common parent; nodes
     * from different parents are gathered into the first parent.
     */
    public fun wrap(
        root: MtNode,
        ids: List<MtId>,
        kind: String,
        wrapperId: MtId,
    ): MtNode {
        val nodes = ids.mapNotNull { find(root, it) }
        if (nodes.isEmpty()) return root
        val firstParent = parentOf(root, ids.first()) ?: return root
        val insertIndex =
            firstParent.children
                .indexOfFirst { it.id == ids.first() }
                .coerceAtLeast(0)
        var result = removeAll(root, ids.toSet())
        val wrapper = MtNode(id = wrapperId, kind = kind, children = nodes)
        result = insert(result, firstParent.id, wrapper, insertIndex)
        return result
    }

    /** Replaces a container with its children in place. */
    public fun unwrap(
        root: MtNode,
        id: MtId,
    ): MtNode {
        val node = find(root, id) ?: return root
        val parent = parentOf(root, id) ?: return root
        val index = parent.children.indexOfFirst { it.id == id }
        var result = remove(root, id)
        for ((offset, child) in node.children.withIndex()) {
            result = insert(result, parent.id, child, index + offset)
        }
        return result
    }

    /** Depth of [id] in the tree, root is 0, -1 when absent. */
    public fun depthOf(
        root: MtNode,
        id: MtId,
    ): Int {
        fun walk(
            node: MtNode,
            depth: Int,
        ): Int {
            if (node.id == id) return depth
            for (child in node.children) {
                val found = walk(child, depth + 1)
                if (found >= 0) return found
            }
            return -1
        }
        return walk(root, 0)
    }

    /** Subtree node count including the node itself. */
    public fun subtreeSize(node: MtNode): Int = 1 + node.children.sumOf { subtreeSize(it) }

    /** True when [ancestor] strictly contains [id]. */
    public fun contains(
        root: MtNode,
        ancestor: MtId,
        id: MtId,
    ): Boolean {
        val node = find(root, ancestor) ?: return false
        return node.id != id && find(node, id) != null
    }
}

/**
 * Undo and redo history over immutable editor snapshots with labels and
 * coalescing: consecutive edits with the same coalesce key within the
 * window collapse into one history entry, so typing does not flood undo.
 */
public data class MtUndoHistory<T>(
    val past: List<Pair<String, T>> = emptyList(),
    val present: T,
    val future: List<Pair<String, T>> = emptyList(),
    val lastCoalesceKey: String = "",
    val lastEditTimeMs: Long = 0L,
    val maxEntries: Int = 100,
) {
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()
    val undoLabel: String? get() = past.lastOrNull()?.first
    val redoLabel: String? get() = future.firstOrNull()?.first
    val depth: Int get() = past.size

    /**
     * Records [next] under [label]. When [coalesceKey] matches the last
     * edit and [nowMs] is within [coalesceWindowMs], the present is
     * replaced without a new past entry.
     */
    public fun push(
        label: String,
        next: T,
        coalesceKey: String = "",
        nowMs: Long = 0L,
        coalesceWindowMs: Long = 800L,
    ): MtUndoHistory<T> {
        if (next == present) return this
        val coalesce =
            coalesceKey.isNotEmpty() &&
                coalesceKey == lastCoalesceKey &&
                nowMs - lastEditTimeMs <= coalesceWindowMs
        return if (coalesce) {
            copy(present = next, future = emptyList(), lastEditTimeMs = nowMs)
        } else {
            copy(
                past = (past + (label to present)).takeLast(maxEntries),
                present = next,
                future = emptyList(),
                lastCoalesceKey = coalesceKey,
                lastEditTimeMs = nowMs,
            )
        }
    }

    public fun undo(): MtUndoHistory<T> {
        val previous = past.lastOrNull() ?: return this
        return copy(
            past = past.dropLast(1),
            present = previous.second,
            future = listOf(previous.first to present) + future,
            lastCoalesceKey = "",
        )
    }

    public fun redo(): MtUndoHistory<T> {
        val next = future.firstOrNull() ?: return this
        return copy(
            past = past + (next.first to present),
            present = next.second,
            future = future.drop(1),
            lastCoalesceKey = "",
        )
    }

    /** Labels of the undo stack, oldest first, for a history panel. */
    public fun historyLabels(): List<String> = past.map { it.first }

    public companion object {
        public fun <T> of(initial: T): MtUndoHistory<T> = MtUndoHistory(present = initial)
    }
}
