package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max

/**
 * One node in the branching undo tree.
 */
public data class EdHistoryNode(
    val id: Int,
    val parentId: Int?,
    val op: EdOp?,
    val label: String,
    val timestampMs: Long,
    val checkpoint: Boolean = false,
)

/**
 * Branching undo history: undoing then editing forks instead of discarding
 * the redo branch, so no explored state is ever lost.
 *
 * The tree stores operations, not snapshots; moving to any node replays
 * inverses up to the common ancestor and operations down to the target.
 * Checkpoints mark states worth returning to and are never pruned.
 */
public class EdBranchingHistory(
    initial: MtNode,
    private val capacity: Int = 500,
) {
    private var tree: MtNode = initial
    private val nodes = mutableMapOf<Int, EdHistoryNode>()
    private val children = mutableMapOf<Int, MutableList<Int>>()
    private var currentId: Int = 0
    private var nextId: Int = 1

    init {
        nodes[0] = EdHistoryNode(0, null, null, "Initial", 0L, checkpoint = true)
        children[0] = mutableListOf()
    }

    /**
     * Current tree.
     */
    public val current: MtNode get() = tree

    /**
     * Current history node identifier.
     */
    public val currentNodeId: Int get() = currentId

    /**
     * Total history nodes including the root.
     */
    public val size: Int get() = nodes.size

    /**
     * Applies and records [op] as a child of the current node.
     */
    public fun apply(
        op: EdOp,
        label: String = "",
        nowMs: Long = 0L,
    ): EdOpResult {
        val captured = EdOps.capture(tree, op)
        val result = EdOps.apply(tree, captured)
        if (result !is EdOpResult.Applied) return result
        tree = result.tree
        val id = nextId
        nextId += 1
        nodes[id] =
            EdHistoryNode(
                id = id,
                parentId = currentId,
                op = captured,
                label = label.ifEmpty { EdOps.describe(captured) },
                timestampMs = nowMs,
            )
        children.getOrPut(currentId) { mutableListOf() }.add(id)
        children[id] = mutableListOf()
        currentId = id
        prune()
        return result
    }

    /**
     * Moves to the parent node, returning false at the root.
     */
    public fun undo(): Boolean {
        val node = nodes[currentId] ?: return false
        val parentId = node.parentId ?: return false
        return moveTo(parentId)
    }

    /**
     * Moves to the most recent child, returning false at a leaf.
     */
    public fun redo(): Boolean {
        val child = children[currentId]?.lastOrNull() ?: return false
        return moveTo(child)
    }

    /**
     * Moves to any history node by undoing to the common ancestor and
     * replaying down. Returns false when the node is unknown.
     */
    public fun moveTo(targetId: Int): Boolean {
        if (targetId !in nodes) return false
        if (targetId == currentId) return true
        val currentPath = pathFromRoot(currentId)
        val targetPath = pathFromRoot(targetId)
        var common = 0
        while (common < currentPath.size &&
            common < targetPath.size &&
            currentPath[common] == targetPath[common]
        ) {
            common += 1
        }
        var working = tree
        for (index in currentPath.size - 1 downTo common) {
            val op = nodes[currentPath[index]]?.op ?: continue
            val result = EdOps.apply(working, EdOps.invert(op))
            if (result is EdOpResult.Applied) {
                working = result.tree
            } else {
                return false
            }
        }
        for (index in common until targetPath.size) {
            val op = nodes[targetPath[index]]?.op ?: continue
            val result = EdOps.apply(working, op)
            if (result is EdOpResult.Applied) {
                working = result.tree
            } else {
                return false
            }
        }
        tree = working
        currentId = targetId
        return true
    }

    private fun pathFromRoot(id: Int): List<Int> {
        val path = mutableListOf<Int>()
        var cursor: Int? = id
        while (cursor != null) {
            path.add(cursor)
            cursor = nodes[cursor]?.parentId
        }
        return path.asReversed()
    }

    /**
     * Marks the current node as a checkpoint with a label.
     */
    public fun checkpoint(label: String) {
        val node = nodes[currentId] ?: return
        nodes[currentId] = node.copy(label = label, checkpoint = true)
    }

    /**
     * Checkpoint nodes in creation order.
     */
    public fun checkpoints(): List<EdHistoryNode> = nodes.values.filter { it.checkpoint }.sortedBy { it.id }

    /**
     * Leaf nodes: branch tips the user can jump between.
     */
    public fun branchTips(): List<EdHistoryNode> =
        nodes.values
            .filter { (children[it.id] ?: emptyList()).isEmpty() }
            .sortedBy { it.id }

    /**
     * Children of a history node, oldest first.
     */
    public fun childrenOf(id: Int): List<EdHistoryNode> = (children[id] ?: emptyList()).mapNotNull { nodes[it] }

    /**
     * Depth of the current node from the root.
     */
    public fun currentDepth(): Int = pathFromRoot(currentId).size - 1

    /**
     * Labels along the path to the current node.
     */
    public fun currentPathLabels(): List<String> = pathFromRoot(currentId).mapNotNull { nodes[it]?.label }

    private fun prune() {
        while (nodes.size > capacity) {
            val victim =
                nodes.values
                    .filter { node ->
                        node.id != 0 &&
                            node.id != currentId &&
                            !node.checkpoint &&
                            (children[node.id] ?: emptyList()).isEmpty()
                    }.minByOrNull { it.id } ?: return
            val parentId = victim.parentId
            if (parentId != null) {
                children[parentId]?.remove(victim.id)
            }
            children.remove(victim.id)
            nodes.remove(victim.id)
        }
    }
}

/**
 * Operation coalescing: rapid-fire edits of the same property, such as
 * slider drags and typing, merge into one undo step.
 */
public object EdCoalescing {
    /**
     * True when [next] should merge into [previous] as one undo step:
     * same node, same property, within the time window.
     */
    public fun shouldCoalesce(
        previous: EdOp,
        next: EdOp,
        previousAtMs: Long,
        nextAtMs: Long,
        windowMs: Long = 800L,
    ): Boolean {
        if (nextAtMs - previousAtMs > windowMs) return false
        if (previous is EdOp.SetProp && next is EdOp.SetProp) {
            return previous.nodeId == next.nodeId && previous.name == next.name
        }
        return false
    }

    /**
     * Merged operation keeping the original previous value, so one undo
     * returns to the state before the whole gesture.
     */
    public fun coalesce(
        previous: EdOp,
        next: EdOp,
    ): EdOp {
        if (previous is EdOp.SetProp &&
            next is EdOp.SetProp &&
            previous.nodeId == next.nodeId &&
            previous.name == next.name
        ) {
            return next.copy(
                previous = previous.previous,
                hadPrevious = previous.hadPrevious,
            )
        }
        return EdOps.compose(previous, next)
    }

    /**
     * Coalesces a timestamped operation stream into undo steps.
     */
    public fun coalesceStream(
        stream: List<Pair<EdOp, Long>>,
        windowMs: Long = 800L,
    ): List<EdOp> {
        val result = mutableListOf<EdOp>()
        var lastAtMs = Long.MIN_VALUE
        for ((op, atMs) in stream) {
            val last = result.lastOrNull()
            if (last != null && shouldCoalesce(last, op, lastAtMs, atMs, windowMs)) {
                result[result.size - 1] = coalesce(last, op)
            } else {
                result.add(op)
            }
            lastAtMs = atMs
        }
        return result
    }
}

/**
 * Named snapshots of a tree with restore operations.
 */
public class EdSnapshots {
    private val snapshots = LinkedHashMap<String, MtNode>()

    /**
     * Stores [tree] under [name], replacing any previous snapshot.
     */
    public fun save(
        name: String,
        tree: MtNode,
    ) {
        snapshots[name] = tree
    }

    /**
     * Snapshot tree by name, or null.
     */
    public fun get(name: String): MtNode? = snapshots[name]

    /**
     * Snapshot names in save order.
     */
    public fun names(): List<String> = snapshots.keys.toList()

    /**
     * Removes a snapshot, returning true when it existed.
     */
    public fun remove(name: String): Boolean = snapshots.remove(name) != null

    /**
     * Operation restoring the named snapshot over [current], or null.
     */
    public fun restoreOp(
        name: String,
        current: MtNode,
    ): EdOp? {
        val snapshot = snapshots[name] ?: return null
        return EdOp.ReplaceSubtree(current.id, snapshot)
    }

    /**
     * Node-count difference between a snapshot and a tree.
     */
    public fun sizeDelta(
        name: String,
        tree: MtNode,
    ): Int? {
        val snapshot = snapshots[name] ?: return null
        return EdTree.size(snapshot) - EdTree.size(tree)
    }
}

/**
 * Autosave policy: when to persist, given edit activity.
 */
public data class EdAutosavePolicy(
    val idleMs: Long = 2000L,
    val maxIntervalMs: Long = 30000L,
    val minOps: Int = 1,
) {
    /**
     * True when an autosave is due: enough operations, and either the user
     * paused or the maximum interval elapsed since the last save.
     */
    public fun isDue(
        pendingOps: Int,
        lastEditMs: Long,
        lastSaveMs: Long,
        nowMs: Long,
    ): Boolean {
        if (pendingOps < minOps) return false
        if (nowMs - lastSaveMs >= maxIntervalMs) return true
        return nowMs - lastEditMs >= idleMs
    }

    /**
     * Milliseconds until the next autosave could become due.
     */
    public fun msUntilDue(
        lastEditMs: Long,
        lastSaveMs: Long,
        nowMs: Long,
    ): Long {
        val idleDue = lastEditMs + idleMs - nowMs
        val intervalDue = lastSaveMs + maxIntervalMs - nowMs
        return max(0L, minOf(idleDue, intervalDue))
    }
}

/**
 * Dirty tracking between a saved tree and the working tree, by structural
 * comparison of node properties.
 */
public object EdDirtyTracking {
    /**
     * Identifiers of nodes whose kind, slot, properties or children differ
     * between [saved] and [working], including added and removed nodes.
     */
    public fun dirtyNodeIds(
        saved: MtNode,
        working: MtNode,
    ): Set<MtId> {
        val savedById = EdTree.preorder(saved).associateBy { it.id }
        val workingById = EdTree.preorder(working).associateBy { it.id }
        val dirty = mutableSetOf<MtId>()
        for ((id, node) in workingById) {
            val before = savedById[id]
            if (before == null) {
                dirty.add(id)
            } else if (before.kind != node.kind ||
                before.slot != node.slot ||
                before.props != node.props ||
                before.children.map { it.id } != node.children.map { it.id }
            ) {
                dirty.add(id)
            }
        }
        for (id in savedById.keys) {
            if (id !in workingById) dirty.add(id)
        }
        return dirty
    }

    /**
     * True when the working tree differs from the saved tree at all.
     */
    public fun isDirty(
        saved: MtNode,
        working: MtNode,
    ): Boolean = dirtyNodeIds(saved, working).isNotEmpty()

    /**
     * Changed property names on one node between two tree versions.
     */
    public fun changedProps(
        saved: MtNode,
        working: MtNode,
        nodeId: MtId,
    ): Set<String> {
        val before = EdTree.find(saved, nodeId) ?: return emptySet()
        val after = EdTree.find(working, nodeId) ?: return emptySet()
        val names = (before.props.map { it.name } + after.props.map { it.name }).toSet()
        return names.filter { before.prop(it) != after.prop(it) }.toSet()
    }

    /**
     * Value summary for a property across a selection: the common value,
     * or null with mixed flag when values differ.
     */
    public fun commonPropValue(
        tree: MtNode,
        selection: EdSelection,
        propName: String,
    ): Pair<MtValue?, Boolean> {
        val values = selection.nodesIn(tree).map { it.prop(propName) }
        if (values.isEmpty()) return null to false
        val first = values.first()
        val mixed = values.any { it != first }
        return (if (mixed) null else first) to mixed
    }
}
