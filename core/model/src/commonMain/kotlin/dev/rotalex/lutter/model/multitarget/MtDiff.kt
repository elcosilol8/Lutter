package dev.rotalex.lutter.model.multitarget

/**
 * One property level change between two node versions.
 */
public data class MtPropChange(
    val nodeId: MtId,
    val propName: String,
    val oldValue: MtValue?,
    val newValue: MtValue?,
) {
    /**
     * Change kind: added, removed or changed.
     */
    val kind: String
        get() =
            when {
                oldValue == null -> "added"
                newValue == null -> "removed"
                else -> "changed"
            }
}

/**
 * Structural difference between two trees or documents.
 */
public data class MtDiff(
    val addedNodes: List<MtNode> = emptyList(),
    val removedNodes: List<MtNode> = emptyList(),
    val propChanges: List<MtPropChange> = emptyList(),
    val kindChanges: List<Pair<MtId, Pair<String, String>>> = emptyList(),
    val movedNodes: List<Triple<MtId, MtId?, MtId?>> = emptyList(),
    val addedScreens: List<MtId> = emptyList(),
    val removedScreens: List<MtId> = emptyList(),
    val changedScreens: List<MtId> = emptyList(),
) {
    /**
     * True when nothing changed.
     */
    val isEmpty: Boolean
        get() =
            addedNodes.isEmpty() &&
                removedNodes.isEmpty() &&
                propChanges.isEmpty() &&
                kindChanges.isEmpty() &&
                movedNodes.isEmpty() &&
                addedScreens.isEmpty() &&
                removedScreens.isEmpty() &&
                changedScreens.isEmpty()

    /**
     * Total number of individual changes.
     */
    val changeCount: Int
        get() =
            addedNodes.size + removedNodes.size + propChanges.size +
                kindChanges.size + movedNodes.size + addedScreens.size +
                removedScreens.size + changedScreens.size

    /**
     * Human readable summary lines.
     */
    public fun describe(): List<String> {
        val lines = mutableListOf<String>()
        for (node in addedNodes) lines.add("Added " + node.kind + " #" + node.id)
        for (node in removedNodes) lines.add("Removed " + node.kind + " #" + node.id)
        for (change in propChanges) {
            lines.add(
                "Prop " + change.propName + " on #" + change.nodeId + " " + change.kind +
                    ": " + (change.oldValue?.display() ?: "-") +
                    " -> " + (change.newValue?.display() ?: "-"),
            )
        }
        for ((id, kinds) in kindChanges) {
            lines.add("Kind of #" + id + " changed " + kinds.first + " -> " + kinds.second)
        }
        for ((id, from, to) in movedNodes) {
            lines.add("Moved #" + id + " from " + (from?.value ?: "root") + " to " + (to?.value ?: "root"))
        }
        for (id in addedScreens) lines.add("Added screen #" + id)
        for (id in removedScreens) lines.add("Removed screen #" + id)
        for (id in changedScreens) lines.add("Changed screen #" + id)
        return lines
    }
}

/**
 * Diff computation keyed by stable node ids.
 */
public object MtDiffer {
    /**
     * Diffs two trees.
     */
    public fun diffTrees(
        oldRoot: MtNode,
        newRoot: MtNode,
    ): MtDiff {
        val oldNodes = MtTree.indexById(oldRoot)
        val newNodes = MtTree.indexById(newRoot)
        val oldParents = MtTree.parentMap(oldRoot)
        val newParents = MtTree.parentMap(newRoot)
        val added = newNodes.values.filter { it.id !in oldNodes }
        val removed = oldNodes.values.filter { it.id !in newNodes }
        val propChanges = mutableListOf<MtPropChange>()
        val kindChanges = mutableListOf<Pair<MtId, Pair<String, String>>>()
        val moved = mutableListOf<Triple<MtId, MtId?, MtId?>>()
        for ((id, newNode) in newNodes) {
            val oldNode = oldNodes[id] ?: continue
            if (oldNode.kind != newNode.kind) {
                kindChanges.add(id to (oldNode.kind to newNode.kind))
            }
            if (oldNode.slot != newNode.slot) {
                propChanges.add(
                    MtPropChange(
                        id,
                        "slot",
                        oldNode.slot?.let { MtValue.Text(it) },
                        newNode.slot?.let { MtValue.Text(it) },
                    ),
                )
            }
            val oldProps = oldNode.props.associate { it.name to it.value }
            val newProps = newNode.props.associate { it.name to it.value }
            for (name in (oldProps.keys + newProps.keys).sorted()) {
                val oldValue = oldProps[name]
                val newValue = newProps[name]
                if (oldValue != newValue) {
                    propChanges.add(MtPropChange(id, name, oldValue, newValue))
                }
            }
            if (oldParents[id] != newParents[id]) {
                moved.add(Triple(id, oldParents[id], newParents[id]))
            }
        }
        return MtDiff(
            addedNodes = added,
            removedNodes = removed,
            propChanges = propChanges,
            kindChanges = kindChanges,
            movedNodes = moved,
        )
    }

    /**
     * Diffs two documents, including screen level changes.
     */
    public fun diffDocuments(
        old: MtDocument,
        new: MtDocument,
    ): MtDiff {
        val oldScreens = old.screens.associateBy { it.id }
        val newScreens = new.screens.associateBy { it.id }
        val addedScreens = newScreens.keys.filter { it !in oldScreens }
        val removedScreens = oldScreens.keys.filter { it !in newScreens }
        val changedScreens = mutableListOf<MtId>()
        var combined = MtDiff()
        for ((id, newScreen) in newScreens) {
            val oldScreen = oldScreens[id] ?: continue
            val treeDiff = diffTrees(oldScreen.root, newScreen.root)
            val metaChanged = oldScreen.name != newScreen.name || oldScreen.route != newScreen.route
            if (!treeDiff.isEmpty || metaChanged) changedScreens.add(id)
            combined = merge(combined, treeDiff)
        }
        val oldComponents = old.components.associateBy { it.id }
        for (component in new.components) {
            val oldComponent = oldComponents[component.id] ?: continue
            combined = merge(combined, diffTrees(oldComponent.root, component.root))
        }
        return combined.copy(
            addedScreens = addedScreens,
            removedScreens = removedScreens,
            changedScreens = changedScreens,
        )
    }

    private fun merge(
        a: MtDiff,
        b: MtDiff,
    ): MtDiff =
        MtDiff(
            addedNodes = a.addedNodes + b.addedNodes,
            removedNodes = a.removedNodes + b.removedNodes,
            propChanges = a.propChanges + b.propChanges,
            kindChanges = a.kindChanges + b.kindChanges,
            movedNodes = a.movedNodes + b.movedNodes,
            addedScreens = a.addedScreens + b.addedScreens,
            removedScreens = a.removedScreens + b.removedScreens,
            changedScreens = a.changedScreens + b.changedScreens,
        )

    /**
     * Similarity from zero to one based on shared node ids and props.
     */
    public fun similarity(
        oldRoot: MtNode,
        newRoot: MtNode,
    ): Double {
        val oldIds = MtTree.preorder(oldRoot).map { it.id }.toSet()
        val newIds = MtTree.preorder(newRoot).map { it.id }.toSet()
        val union = oldIds union newIds
        if (union.isEmpty()) return 1.0
        val shared = (oldIds intersect newIds).size.toDouble() / union.size
        val diff = diffTrees(oldRoot, newRoot)
        val penalty = diff.propChanges.size.toDouble() / maxOf(1, union.size)
        return MtNumbers.clamp(shared - penalty * 0.25, 0.0, 1.0)
    }
}

/**
 * One reversible patch operation on a tree.
 */
public sealed interface MtPatchOp {
    /**
     * Sets or replaces a property; null new value removes it.
     */
    public data class SetProp(
        val nodeId: MtId,
        val name: String,
        val value: MtValue?,
    ) : MtPatchOp

    /**
     * Changes the kind of a node.
     */
    public data class SetKind(
        val nodeId: MtId,
        val kind: String,
    ) : MtPatchOp

    /**
     * Inserts a subtree under a parent.
     */
    public data class InsertNode(
        val parentId: MtId,
        val index: Int,
        val node: MtNode,
    ) : MtPatchOp

    /**
     * Removes a subtree.
     */
    public data class RemoveNode(
        val nodeId: MtId,
    ) : MtPatchOp

    /**
     * Moves a node to a new parent and index.
     */
    public data class MoveNode(
        val nodeId: MtId,
        val newParentId: MtId,
        val index: Int,
    ) : MtPatchOp

    /**
     * Changes the slot of a node.
     */
    public data class SetSlot(
        val nodeId: MtId,
        val slot: String?,
    ) : MtPatchOp
}

/**
 * Ordered patch that transforms one tree into another.
 */
public data class MtPatch(
    val ops: List<MtPatchOp>,
) {
    /**
     * True when the patch changes nothing.
     */
    val isEmpty: Boolean get() = ops.isEmpty()
}

/**
 * Patch creation, application and inversion.
 */
public object MtPatcher {
    /**
     * Applies a patch; unknown ids are skipped rather than failing.
     */
    public fun apply(
        root: MtNode,
        patch: MtPatch,
    ): MtNode {
        var current = root
        for (op in patch.ops) {
            current =
                when (op) {
                    is MtPatchOp.SetProp -> {
                        MtTree.update(current, op.nodeId) { node ->
                            if (op.value == null) {
                                node.withoutProp(op.name)
                            } else {
                                node.withProp(op.name, op.value)
                            }
                        }
                    }

                    is MtPatchOp.SetKind -> {
                        MtTree.update(current, op.nodeId) {
                            it.copy(kind = op.kind)
                        }
                    }

                    is MtPatchOp.InsertNode -> {
                        MtTree.insert(current, op.parentId, op.node, op.index)
                    }

                    is MtPatchOp.RemoveNode -> {
                        if (current.id == op.nodeId) {
                            current
                        } else {
                            MtTree.remove(current, op.nodeId) ?: current
                        }
                    }

                    is MtPatchOp.MoveNode -> {
                        MtTree.move(current, op.nodeId, op.newParentId, op.index)
                    }

                    is MtPatchOp.SetSlot -> {
                        MtTree.update(current, op.nodeId) {
                            it.copy(slot = op.slot)
                        }
                    }
                }
        }
        return current
    }

    /**
     * Builds a patch from a diff plus the trees it came from.
     */
    public fun fromDiff(
        oldRoot: MtNode,
        newRoot: MtNode,
    ): MtPatch {
        val diff = MtDiffer.diffTrees(oldRoot, newRoot)
        val ops = mutableListOf<MtPatchOp>()
        val newParents = MtTree.parentMap(newRoot)
        val newIndex = MtTree.visits(newRoot).associate { it.node.id to it.indexInParent }
        for (change in diff.propChanges) {
            if (change.propName == "slot") {
                ops.add(
                    MtPatchOp.SetSlot(
                        change.nodeId,
                        (change.newValue as? MtValue.Text)?.value,
                    ),
                )
            } else {
                ops.add(MtPatchOp.SetProp(change.nodeId, change.propName, change.newValue))
            }
        }
        for ((id, kinds) in diff.kindChanges) {
            ops.add(MtPatchOp.SetKind(id, kinds.second))
        }
        val addedIds = diff.addedNodes.map { it.id }.toSet()
        for (node in diff.addedNodes) {
            val parentId = newParents[node.id]
            if (parentId != null && parentId !in addedIds) {
                ops.add(MtPatchOp.InsertNode(parentId, newIndex[node.id] ?: 0, node))
            }
        }
        val removedIds = diff.removedNodes.map { it.id }.toSet()
        val oldParents = MtTree.parentMap(oldRoot)
        for (node in diff.removedNodes) {
            val parentId = oldParents[node.id]
            if (parentId == null || parentId !in removedIds) {
                ops.add(MtPatchOp.RemoveNode(node.id))
            }
        }
        for ((id, _, to) in diff.movedNodes) {
            if (to != null && id !in addedIds) {
                ops.add(MtPatchOp.MoveNode(id, to, newIndex[id] ?: 0))
            }
        }
        return MtPatch(ops)
    }

    /**
     * Inverts a patch against the tree it was applied to.
     */
    public fun invert(
        rootBefore: MtNode,
        patch: MtPatch,
    ): MtPatch {
        val inverse = mutableListOf<MtPatchOp>()
        var current = rootBefore
        for (op in patch.ops) {
            when (op) {
                is MtPatchOp.SetProp -> {
                    val old = MtTree.find(current, op.nodeId)?.prop(op.name)
                    inverse.add(0, MtPatchOp.SetProp(op.nodeId, op.name, old))
                }

                is MtPatchOp.SetKind -> {
                    val old = MtTree.find(current, op.nodeId)?.kind ?: op.kind
                    inverse.add(0, MtPatchOp.SetKind(op.nodeId, old))
                }

                is MtPatchOp.InsertNode -> {
                    inverse.add(0, MtPatchOp.RemoveNode(op.node.id))
                }

                is MtPatchOp.RemoveNode -> {
                    val node = MtTree.find(current, op.nodeId)
                    val parent = MtTree.parentOf(current, op.nodeId)
                    if (node != null && parent != null) {
                        val index = parent.children.indexOfFirst { it.id == op.nodeId }
                        inverse.add(0, MtPatchOp.InsertNode(parent.id, index, node))
                    }
                }

                is MtPatchOp.MoveNode -> {
                    val parent = MtTree.parentOf(current, op.nodeId)
                    if (parent != null) {
                        val index = parent.children.indexOfFirst { it.id == op.nodeId }
                        inverse.add(0, MtPatchOp.MoveNode(op.nodeId, parent.id, index))
                    }
                }

                is MtPatchOp.SetSlot -> {
                    val old = MtTree.find(current, op.nodeId)?.slot
                    inverse.add(0, MtPatchOp.SetSlot(op.nodeId, old))
                }
            }
            current = apply(current, MtPatch(listOf(op)))
        }
        return MtPatch(inverse)
    }
}
