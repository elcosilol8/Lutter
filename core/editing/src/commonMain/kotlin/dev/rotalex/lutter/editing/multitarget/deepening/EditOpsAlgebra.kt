package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Result of applying an edit operation: the new tree, or a rejection with a
 * machine-readable code. Operations never throw for ordinary conflicts, so
 * collaboration and undo code can branch on values.
 */
public sealed interface EdOpResult {
    /**
     * Operation applied; [tree] is the new root.
     */
    public data class Applied(
        val tree: MtNode,
    ) : EdOpResult

    /**
     * Operation rejected; the tree is unchanged.
     */
    public data class Rejected(
        val code: String,
        val message: String,
    ) : EdOpResult
}

/**
 * One invertible edit operation over a node tree.
 *
 * Every operation carries enough information to invert itself against the
 * tree it was applied to: removals remember the removed subtree and its
 * index, property writes remember the previous value. That property is
 * what makes undo, redo and operational transform possible without
 * snapshots.
 */
public sealed interface EdOp {
    /**
     * Short stable name of the operation kind.
     */
    public val kindName: String

    /**
     * Node identifiers this operation touches directly.
     */
    public val touchedIds: Set<MtId>

    /**
     * Inserts [node] under [parentId] at [index], clamped to range.
     */
    public data class InsertNode(
        val parentId: MtId,
        val index: Int,
        val node: MtNode,
    ) : EdOp {
        override val kindName: String get() = "insert"
        override val touchedIds: Set<MtId> get() = setOf(parentId, node.id)
    }

    /**
     * Removes the subtree at [nodeId]; [removed] and [parentId] and [index]
     * are filled by capture before application so the op can invert.
     */
    public data class RemoveNode(
        val nodeId: MtId,
        val parentId: MtId? = null,
        val index: Int = -1,
        val removed: MtNode? = null,
    ) : EdOp {
        override val kindName: String get() = "remove"
        override val touchedIds: Set<MtId> get() = setOf(nodeId)
    }

    /**
     * Moves [nodeId] to [newParentId] at [newIndex]. Source coordinates are
     * captured before application for inversion.
     */
    public data class MoveNode(
        val nodeId: MtId,
        val newParentId: MtId,
        val newIndex: Int,
        val oldParentId: MtId? = null,
        val oldIndex: Int = -1,
    ) : EdOp {
        override val kindName: String get() = "move"
        override val touchedIds: Set<MtId> get() = setOf(nodeId, newParentId)
    }

    /**
     * Sets property [name] on [nodeId]; a null [value] removes it.
     * [previous] records the overwritten value for inversion.
     */
    public data class SetProp(
        val nodeId: MtId,
        val name: String,
        val value: MtValue?,
        val previous: MtValue? = null,
        val hadPrevious: Boolean = false,
    ) : EdOp {
        override val kindName: String get() = "set-prop"
        override val touchedIds: Set<MtId> get() = setOf(nodeId)
    }

    /**
     * Changes the kind of [nodeId], remembering the previous kind.
     */
    public data class SetKind(
        val nodeId: MtId,
        val kind: String,
        val previousKind: String = "",
    ) : EdOp {
        override val kindName: String get() = "set-kind"
        override val touchedIds: Set<MtId> get() = setOf(nodeId)
    }

    /**
     * Assigns [nodeId] to a slot, remembering the previous slot.
     */
    public data class SetSlot(
        val nodeId: MtId,
        val slot: String?,
        val previousSlot: String? = null,
    ) : EdOp {
        override val kindName: String get() = "set-slot"
        override val touchedIds: Set<MtId> get() = setOf(nodeId)
    }

    /**
     * Replaces the whole subtree at [nodeId]; [previous] enables inversion.
     */
    public data class ReplaceSubtree(
        val nodeId: MtId,
        val replacement: MtNode,
        val previous: MtNode? = null,
    ) : EdOp {
        override val kindName: String get() = "replace"
        override val touchedIds: Set<MtId> get() = setOf(nodeId, replacement.id)
    }

    /**
     * Reorders children of [parentId] to the given identifier order.
     * Children missing from [order] keep their relative order at the end.
     */
    public data class ReorderChildren(
        val parentId: MtId,
        val order: List<MtId>,
        val previousOrder: List<MtId> = emptyList(),
    ) : EdOp {
        override val kindName: String get() = "reorder"
        override val touchedIds: Set<MtId> get() = setOf(parentId)
    }

    /**
     * A sequence applied atomically; inverts to the reversed inverses.
     */
    public data class Batch(
        val ops: List<EdOp>,
    ) : EdOp {
        override val kindName: String get() = "batch"
        override val touchedIds: Set<MtId> get() = ops.flatMap { it.touchedIds }.toSet()
    }

    /**
     * The identity operation; the neutral element of composition.
     */
    public data object NoOp : EdOp {
        override val kindName: String get() = "noop"
        override val touchedIds: Set<MtId> get() = emptySet()
    }
}

/**
 * Tree navigation helpers local to the editing lane.
 */
public object EdTree {
    /**
     * Tree helper: find.
     */
    public fun find(
        root: MtNode,
        nodeId: MtId,
    ): MtNode? {
        if (root.id == nodeId) return root
        for (child in root.children) {
            find(child, nodeId)?.let { return it }
        }
        return null
    }

    /**
     * Tree helper: parentOf.
     */
    public fun parentOf(
        root: MtNode,
        nodeId: MtId,
    ): MtNode? {
        for (child in root.children) {
            if (child.id == nodeId) return root
            parentOf(child, nodeId)?.let { return it }
        }
        return null
    }

    /**
     * Tree helper: pathTo.
     */
    public fun pathTo(
        root: MtNode,
        nodeId: MtId,
    ): List<MtNode> {
        if (root.id == nodeId) return listOf(root)
        for (child in root.children) {
            val sub = pathTo(child, nodeId)
            if (sub.isNotEmpty()) return listOf(root) + sub
        }
        return emptyList()
    }

    /**
     * Tree helper: contains.
     */
    public fun contains(
        root: MtNode,
        nodeId: MtId,
    ): Boolean = find(root, nodeId) != null

    /**
     * Tree helper: preorder.
     */
    public fun preorder(root: MtNode): List<MtNode> {
        val result = mutableListOf<MtNode>()

        fun walk(node: MtNode) {
            result.add(node)
            node.children.forEach { walk(it) }
        }
        walk(root)
        return result
    }

    /**
     * Tree helper: size.
     */
    public fun size(root: MtNode): Int = 1 + root.children.sumOf { size(it) }

    /**
     * Tree helper: update.
     */
    public fun update(
        root: MtNode,
        nodeId: MtId,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        if (root.id == nodeId) return transform(root)
        return root.copy(children = root.children.map { update(it, nodeId, transform) })
    }

    /**
     * Tree helper: remove.
     */
    public fun remove(
        root: MtNode,
        nodeId: MtId,
    ): MtNode =
        root.copy(
            children =
                root.children
                    .filterNot { it.id == nodeId }
                    .map { remove(it, nodeId) },
        )

    /**
     * Tree helper: allIds.
     */
    public fun allIds(root: MtNode): Set<MtId> = preorder(root).map { it.id }.toSet()
}

/**
 * Application, capture, inversion and composition of edit operations.
 */
public object EdOps {
    /**
     * Fills the inverse-information fields of [op] from [tree], so the
     * returned operation can be inverted after application.
     */
    public fun capture(
        tree: MtNode,
        op: EdOp,
    ): EdOp =
        when (op) {
            is EdOp.RemoveNode -> {
                val parent = EdTree.parentOf(tree, op.nodeId)
                op.copy(
                    parentId = parent?.id,
                    index = parent?.children?.indexOfFirst { it.id == op.nodeId } ?: -1,
                    removed = EdTree.find(tree, op.nodeId),
                )
            }

            is EdOp.MoveNode -> {
                val parent = EdTree.parentOf(tree, op.nodeId)
                op.copy(
                    oldParentId = parent?.id,
                    oldIndex = parent?.children?.indexOfFirst { it.id == op.nodeId } ?: -1,
                )
            }

            is EdOp.SetProp -> {
                val node = EdTree.find(tree, op.nodeId)
                op.copy(
                    previous = node?.prop(op.name),
                    hadPrevious = node?.hasProp(op.name) == true,
                )
            }

            is EdOp.SetKind -> {
                op.copy(
                    previousKind = EdTree.find(tree, op.nodeId)?.kind ?: "",
                )
            }

            is EdOp.SetSlot -> {
                op.copy(
                    previousSlot = EdTree.find(tree, op.nodeId)?.slot,
                )
            }

            is EdOp.ReplaceSubtree -> {
                op.copy(
                    previous = EdTree.find(tree, op.nodeId),
                )
            }

            is EdOp.ReorderChildren -> {
                op.copy(
                    previousOrder =
                        EdTree
                            .find(tree, op.parentId)
                            ?.children
                            ?.map { it.id } ?: emptyList(),
                )
            }

            is EdOp.Batch -> {
                EdOp.Batch(captureBatch(tree, op.ops))
            }

            is EdOp.InsertNode -> {
                op
            }

            EdOp.NoOp -> {
                op
            }
        }

    private fun captureBatch(
        tree: MtNode,
        ops: List<EdOp>,
    ): List<EdOp> {
        val captured = mutableListOf<EdOp>()
        var current = tree
        for (op in ops) {
            val withCapture = capture(current, op)
            captured.add(withCapture)
            val result = apply(current, withCapture)
            if (result is EdOpResult.Applied) {
                current = result.tree
            }
        }
        return captured
    }

    /**
     * Applies [op] to [tree], validating targets and structural rules:
     * no duplicate identifiers on insert, no moving a node into its own
     * subtree, no removing or moving the root.
     */
    public fun apply(
        tree: MtNode,
        op: EdOp,
    ): EdOpResult =
        when (op) {
            EdOp.NoOp -> {
                EdOpResult.Applied(tree)
            }

            is EdOp.InsertNode -> {
                applyInsert(tree, op)
            }

            is EdOp.RemoveNode -> {
                applyRemove(tree, op)
            }

            is EdOp.MoveNode -> {
                applyMove(tree, op)
            }

            is EdOp.SetProp -> {
                if (!EdTree.contains(tree, op.nodeId)) {
                    rejected("node-not-found", "No node " + op.nodeId.value)
                } else {
                    EdOpResult.Applied(
                        EdTree.update(tree, op.nodeId) { node ->
                            if (op.value == null) {
                                node.withoutProp(op.name)
                            } else {
                                node.withProp(op.name, op.value)
                            }
                        },
                    )
                }
            }

            is EdOp.SetKind -> {
                if (op.kind.isBlank()) {
                    rejected("blank-kind", "Kind must not be blank")
                } else if (!EdTree.contains(tree, op.nodeId)) {
                    rejected("node-not-found", "No node " + op.nodeId.value)
                } else {
                    EdOpResult.Applied(
                        EdTree.update(tree, op.nodeId) { it.copy(kind = op.kind) },
                    )
                }
            }

            is EdOp.SetSlot -> {
                if (!EdTree.contains(tree, op.nodeId)) {
                    rejected("node-not-found", "No node " + op.nodeId.value)
                } else {
                    EdOpResult.Applied(
                        EdTree.update(tree, op.nodeId) { it.copy(slot = op.slot) },
                    )
                }
            }

            is EdOp.ReplaceSubtree -> {
                if (!EdTree.contains(tree, op.nodeId)) {
                    rejected("node-not-found", "No node " + op.nodeId.value)
                } else {
                    val outsideIds =
                        EdTree.allIds(tree) -
                            EdTree.allIds(EdTree.find(tree, op.nodeId)!!)
                    val clash = EdTree.allIds(op.replacement) intersect outsideIds
                    if (clash.isNotEmpty()) {
                        rejected(
                            "duplicate-id",
                            "Replacement reuses identifiers: " +
                                clash.joinToString(",") { it.value },
                        )
                    } else {
                        EdOpResult.Applied(
                            EdTree.update(tree, op.nodeId) { op.replacement },
                        )
                    }
                }
            }

            is EdOp.ReorderChildren -> {
                val parent =
                    EdTree.find(tree, op.parentId)
                        ?: return rejected("node-not-found", "No node " + op.parentId.value)
                val byId = parent.children.associateBy { it.id }
                val ordered = op.order.mapNotNull { byId[it] }
                val rest = parent.children.filter { it.id !in op.order.toSet() }
                EdOpResult.Applied(
                    EdTree.update(tree, op.parentId) {
                        it.copy(children = ordered + rest)
                    },
                )
            }

            is EdOp.Batch -> {
                applyBatch(tree, op.ops)
            }
        }

    private fun rejected(
        code: String,
        message: String,
    ): EdOpResult = EdOpResult.Rejected(code, message)

    private fun applyInsert(
        tree: MtNode,
        op: EdOp.InsertNode,
    ): EdOpResult {
        val parent =
            EdTree.find(tree, op.parentId)
                ?: return rejected("parent-not-found", "No node " + op.parentId.value)
        val clash = EdTree.allIds(op.node) intersect EdTree.allIds(tree)
        if (clash.isNotEmpty()) {
            return rejected(
                "duplicate-id",
                "Insert reuses identifiers: " + clash.joinToString(",") { it.value },
            )
        }
        val index = op.index.coerceIn(0, parent.children.size)
        return EdOpResult.Applied(
            EdTree.update(tree, op.parentId) { node ->
                val next = node.children.toMutableList()
                next.add(index, op.node)
                node.copy(children = next)
            },
        )
    }

    private fun applyRemove(
        tree: MtNode,
        op: EdOp.RemoveNode,
    ): EdOpResult {
        if (tree.id == op.nodeId) {
            return rejected("cannot-remove-root", "The root cannot be removed")
        }
        if (!EdTree.contains(tree, op.nodeId)) {
            return rejected("node-not-found", "No node " + op.nodeId.value)
        }
        return EdOpResult.Applied(EdTree.remove(tree, op.nodeId))
    }

    private fun applyMove(
        tree: MtNode,
        op: EdOp.MoveNode,
    ): EdOpResult {
        if (tree.id == op.nodeId) {
            return rejected("cannot-move-root", "The root cannot be moved")
        }
        val node =
            EdTree.find(tree, op.nodeId)
                ?: return rejected("node-not-found", "No node " + op.nodeId.value)
        val newParent =
            EdTree.find(tree, op.newParentId)
                ?: return rejected("parent-not-found", "No node " + op.newParentId.value)
        if (EdTree.contains(node, op.newParentId)) {
            return rejected(
                "move-into-descendant",
                "A node cannot move into its own subtree",
            )
        }
        val without = EdTree.remove(tree, op.nodeId)
        val targetParent = EdTree.find(without, op.newParentId) ?: newParent
        val index = op.newIndex.coerceIn(0, targetParent.children.size)
        return EdOpResult.Applied(
            EdTree.update(without, op.newParentId) { parent ->
                val next = parent.children.toMutableList()
                next.add(index, node)
                parent.copy(children = next)
            },
        )
    }

    private fun applyBatch(
        tree: MtNode,
        ops: List<EdOp>,
    ): EdOpResult {
        var current = tree
        for ((position, op) in ops.withIndex()) {
            when (val result = apply(current, op)) {
                is EdOpResult.Applied -> current = result.tree

                is EdOpResult.Rejected -> return EdOpResult.Rejected(
                    result.code,
                    "Batch step " + position + " (" + op.kindName + "): " +
                        result.message,
                )
            }
        }
        return EdOpResult.Applied(current)
    }

    /**
     * Inverse of a captured operation. Applying an operation and then its
     * inverse restores the original tree exactly.
     */
    public fun invert(op: EdOp): EdOp =
        when (op) {
            EdOp.NoOp -> {
                EdOp.NoOp
            }

            is EdOp.InsertNode -> {
                EdOp.RemoveNode(
                    nodeId = op.node.id,
                    parentId = op.parentId,
                    index = op.index,
                    removed = op.node,
                )
            }

            is EdOp.RemoveNode -> {
                val removed = op.removed
                val parentId = op.parentId
                if (removed == null || parentId == null) {
                    EdOp.NoOp
                } else {
                    EdOp.InsertNode(parentId, op.index, removed)
                }
            }

            is EdOp.MoveNode -> {
                val oldParent = op.oldParentId
                if (oldParent == null) {
                    EdOp.NoOp
                } else {
                    EdOp.MoveNode(
                        nodeId = op.nodeId,
                        newParentId = oldParent,
                        newIndex = op.oldIndex,
                        oldParentId = op.newParentId,
                        oldIndex = op.newIndex,
                    )
                }
            }

            is EdOp.SetProp -> {
                EdOp.SetProp(
                    nodeId = op.nodeId,
                    name = op.name,
                    value = if (op.hadPrevious) op.previous else null,
                    previous = op.value,
                    hadPrevious = op.value != null,
                )
            }

            is EdOp.SetKind -> {
                EdOp.SetKind(op.nodeId, op.previousKind, op.kind)
            }

            is EdOp.SetSlot -> {
                EdOp.SetSlot(op.nodeId, op.previousSlot, op.slot)
            }

            is EdOp.ReplaceSubtree -> {
                val previous = op.previous
                if (previous == null) {
                    EdOp.NoOp
                } else {
                    EdOp.ReplaceSubtree(previous.id, previous, op.replacement)
                }
            }

            is EdOp.ReorderChildren -> {
                EdOp.ReorderChildren(
                    op.parentId,
                    op.previousOrder,
                    op.order,
                )
            }

            is EdOp.Batch -> {
                EdOp.Batch(op.ops.asReversed().map { invert(it) })
            }
        }

    /**
     * Composition of two operations into one, simplifying where the algebra
     * allows: identity absorption, batch flattening, and cancellation of a
     * property write overwritten by the next write to the same property.
     */
    public fun compose(
        first: EdOp,
        second: EdOp,
    ): EdOp {
        if (first is EdOp.NoOp) return second
        if (second is EdOp.NoOp) return first
        if (first is EdOp.SetProp &&
            second is EdOp.SetProp &&
            first.nodeId == second.nodeId &&
            first.name == second.name
        ) {
            return second.copy(
                previous = first.previous,
                hadPrevious = first.hadPrevious,
            )
        }
        if (first is EdOp.InsertNode &&
            second is EdOp.RemoveNode &&
            first.node.id == second.nodeId
        ) {
            return EdOp.NoOp
        }
        val left = if (first is EdOp.Batch) first.ops else listOf(first)
        val right = if (second is EdOp.Batch) second.ops else listOf(second)
        return EdOp.Batch(left + right)
    }

    /**
     * Flattens nested batches and drops no-ops.
     */
    public fun normalize(op: EdOp): EdOp =
        when (op) {
            is EdOp.Batch -> {
                val flat = mutableListOf<EdOp>()
                for (child in op.ops) {
                    when (val normalized = normalize(child)) {
                        is EdOp.Batch -> flat.addAll(normalized.ops)
                        EdOp.NoOp -> Unit
                        else -> flat.add(normalized)
                    }
                }
                when (flat.size) {
                    0 -> EdOp.NoOp
                    1 -> flat.first()
                    else -> EdOp.Batch(flat)
                }
            }

            else -> {
                op
            }
        }

    /**
     * True when two operations touch disjoint nodes and can be reordered
     * freely, the precondition for parallel application.
     */
    public fun commutes(
        first: EdOp,
        second: EdOp,
    ): Boolean = (first.touchedIds intersect second.touchedIds).isEmpty()

    /**
     * Human readable one-line description for history panels.
     */
    public fun describe(op: EdOp): String =
        when (op) {
            EdOp.NoOp -> "No change"
            is EdOp.InsertNode -> "Insert " + op.node.kind + " under " + op.parentId.value
            is EdOp.RemoveNode -> "Remove " + (op.removed?.kind ?: "node") + " " + op.nodeId.value
            is EdOp.MoveNode -> "Move " + op.nodeId.value + " to " + op.newParentId.value
            is EdOp.SetProp -> "Set " + op.name + " on " + op.nodeId.value
            is EdOp.SetKind -> "Change kind of " + op.nodeId.value + " to " + op.kind
            is EdOp.SetSlot -> "Assign " + op.nodeId.value + " to slot " + (op.slot ?: "none")
            is EdOp.ReplaceSubtree -> "Replace subtree " + op.nodeId.value
            is EdOp.ReorderChildren -> "Reorder children of " + op.parentId.value
            is EdOp.Batch -> op.ops.size.toString() + " changes"
        }

    /**
     * Convenience builder for a property write from a text value.
     */
    public fun setText(
        nodeId: MtId,
        name: String,
        text: String,
    ): EdOp = EdOp.SetProp(nodeId, name, MtValue.Text(text))

    /**
     * Convenience builder for a property write from a numeric value.
     */
    public fun setNumber(
        nodeId: MtId,
        name: String,
        number: Double,
    ): EdOp = EdOp.SetProp(nodeId, name, MtValue.Number(number))

    /**
     * Property assignments as a single batch operation.
     */
    public fun setProps(
        nodeId: MtId,
        props: List<MtProp>,
    ): EdOp = normalize(EdOp.Batch(props.map { EdOp.SetProp(nodeId, it.name, it.value) }))
}

/**
 * Linear undo history over edit operations with redo invalidation.
 *
 * Applying a new operation after undoing discards the redo branch, the
 * standard editor contract; branching history lives in its own model.
 */
public class EdHistory(
    initial: MtNode,
    private val capacity: Int = 200,
) {
    private var tree: MtNode = initial
    private val undoStack = mutableListOf<EdOp>()
    private val redoStack = mutableListOf<EdOp>()

    /**
     * Current tree.
     */
    public val current: MtNode get() = tree

    /**
     * True when an undo step is available.
     */
    public val canUndo: Boolean get() = undoStack.isNotEmpty()

    /**
     * True when a redo step is available.
     */
    public val canRedo: Boolean get() = redoStack.isNotEmpty()

    /**
     * Number of undoable steps.
     */
    public val undoDepth: Int get() = undoStack.size

    /**
     * Number of redoable steps.
     */
    public val redoDepth: Int get() = redoStack.size

    /**
     * Captures, applies and records [op]; rejections change nothing.
     */
    public fun apply(op: EdOp): EdOpResult {
        val captured = EdOps.capture(tree, op)
        val result = EdOps.apply(tree, captured)
        if (result is EdOpResult.Applied) {
            tree = result.tree
            undoStack.add(captured)
            while (undoStack.size > capacity) {
                undoStack.removeAt(0)
            }
            redoStack.clear()
        }
        return result
    }

    /**
     * Undoes the most recent operation, returning its description.
     */
    public fun undo(): String? {
        val op = undoStack.removeLastOrNull() ?: return null
        val result = EdOps.apply(tree, EdOps.invert(op))
        if (result is EdOpResult.Applied) {
            tree = result.tree
            redoStack.add(op)
            return EdOps.describe(op)
        }
        undoStack.add(op)
        return null
    }

    /**
     * Redoes the most recently undone operation.
     */
    public fun redo(): String? {
        val op = redoStack.removeLastOrNull() ?: return null
        val result = EdOps.apply(tree, op)
        if (result is EdOpResult.Applied) {
            tree = result.tree
            undoStack.add(op)
            return EdOps.describe(op)
        }
        redoStack.add(op)
        return null
    }

    /**
     * Descriptions of undoable steps, oldest first.
     */
    public fun undoDescriptions(): List<String> = undoStack.map { EdOps.describe(it) }

    /**
     * Clears history, keeping the current tree.
     */
    public fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
