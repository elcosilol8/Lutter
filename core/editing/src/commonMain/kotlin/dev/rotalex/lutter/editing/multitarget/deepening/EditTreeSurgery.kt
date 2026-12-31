package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Structural tree surgery expressed as invertible operations: wrap, unwrap,
 * group, ungroup, promote, demote and batch property edits. Each function
 * returns an [EdOp] the caller applies through history, so every surgery
 * is undoable and transformable for collaboration.
 */
public object EdTreeSurgery {
    /**
     * Wraps [nodeId] in a new container of [wrapperKind] with [wrapperId].
     */
    public fun wrap(
        tree: MtNode,
        nodeId: MtId,
        wrapperKind: String,
        wrapperId: MtId,
        wrapperProps: List<MtProp> = emptyList(),
    ): EdOp? {
        val node = EdTree.find(tree, nodeId) ?: return null
        if (wrapperId in EdTree.allIds(tree)) return null
        val wrapper = MtNode(wrapperId, wrapperKind, wrapperProps, listOf(node))
        return EdOp.ReplaceSubtree(nodeId, wrapper)
    }

    /**
     * Wraps several sibling nodes in one container, preserving order.
     * Nodes must share a parent; otherwise returns null.
     */
    public fun wrapSiblings(
        tree: MtNode,
        nodeIds: List<MtId>,
        wrapperKind: String,
        wrapperId: MtId,
    ): EdOp? {
        if (nodeIds.isEmpty()) return null
        val parents = nodeIds.map { EdTree.parentOf(tree, it)?.id }.toSet()
        if (parents.size != 1 || parents.first() == null) return null
        val parent = EdTree.find(tree, parents.first()!!) ?: return null
        val selected = parent.children.filter { it.id in nodeIds.toSet() }
        if (selected.size != nodeIds.size) return null
        val firstIndex = parent.children.indexOfFirst { it.id in nodeIds.toSet() }
        val wrapper = MtNode(wrapperId, wrapperKind, emptyList(), selected)
        val ops = mutableListOf<EdOp>()
        for (node in selected) {
            ops.add(EdOp.RemoveNode(node.id))
        }
        ops.add(EdOp.InsertNode(parent.id, firstIndex, wrapper))
        return EdOp.Batch(ops)
    }

    /**
     * Removes a container, lifting its children into its place.
     */
    public fun unwrap(
        tree: MtNode,
        nodeId: MtId,
    ): EdOp? {
        val node = EdTree.find(tree, nodeId) ?: return null
        val parent = EdTree.parentOf(tree, nodeId) ?: return null
        val index = parent.children.indexOfFirst { it.id == nodeId }
        val ops = mutableListOf<EdOp>()
        ops.add(EdOp.RemoveNode(nodeId))
        node.children.forEachIndexed { offset, child ->
            ops.add(EdOp.InsertNode(parent.id, index + offset, child))
        }
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Groups the top-level selection under a new Box, when all selected
     * nodes share a parent.
     */
    public fun group(
        tree: MtNode,
        selection: EdSelection,
        groupId: MtId,
        kind: String = "Box",
    ): EdOp? {
        val topLevel = selection.topLevelIn(tree)
        if (topLevel.size < 2) return null
        return wrapSiblings(tree, topLevel.map { it.id }, kind, groupId)
    }

    /**
     * Ungroups a container node: alias of [unwrap] with group semantics,
     * refusing to ungroup leaf kinds.
     */
    public fun ungroup(
        tree: MtNode,
        nodeId: MtId,
    ): EdOp? {
        val node = EdTree.find(tree, nodeId) ?: return null
        if (node.children.isEmpty()) return null
        return unwrap(tree, nodeId)
    }

    /**
     * Promotes [nodeId] to be a sibling of its parent, inserted after it.
     */
    public fun promote(
        tree: MtNode,
        nodeId: MtId,
    ): EdOp? {
        val parent = EdTree.parentOf(tree, nodeId) ?: return null
        val grandParent = EdTree.parentOf(tree, parent.id) ?: return null
        val parentIndex = grandParent.children.indexOfFirst { it.id == parent.id }
        return EdOp.MoveNode(nodeId, grandParent.id, parentIndex + 1)
    }

    /**
     * Demotes [nodeId] into its previous sibling, as its last child.
     */
    public fun demote(
        tree: MtNode,
        nodeId: MtId,
    ): EdOp? {
        val parent = EdTree.parentOf(tree, nodeId) ?: return null
        val index = parent.children.indexOfFirst { it.id == nodeId }
        if (index <= 0) return null
        val previousSibling = parent.children[index - 1]
        return EdOp.MoveNode(
            nodeId,
            previousSibling.id,
            previousSibling.children.size,
        )
    }

    /**
     * Moves [nodeId] one position earlier among its siblings.
     */
    public fun moveEarlier(
        tree: MtNode,
        nodeId: MtId,
    ): EdOp? {
        val parent = EdTree.parentOf(tree, nodeId) ?: return null
        val index = parent.children.indexOfFirst { it.id == nodeId }
        if (index <= 0) return null
        val order = parent.children.map { it.id }.toMutableList()
        order[index] = order[index - 1]
        order[index - 1] = nodeId
        return EdOp.ReorderChildren(parent.id, order)
    }

    /**
     * Moves [nodeId] one position later among its siblings.
     */
    public fun moveLater(
        tree: MtNode,
        nodeId: MtId,
    ): EdOp? {
        val parent = EdTree.parentOf(tree, nodeId) ?: return null
        val index = parent.children.indexOfFirst { it.id == nodeId }
        if (index < 0 || index >= parent.children.size - 1) return null
        val order = parent.children.map { it.id }.toMutableList()
        order[index] = order[index + 1]
        order[index + 1] = nodeId
        return EdOp.ReorderChildren(parent.id, order)
    }

    /**
     * Sorts children of [parentId] by kind, then identifier.
     */
    public fun sortChildrenByKind(
        tree: MtNode,
        parentId: MtId,
    ): EdOp? {
        val parent = EdTree.find(tree, parentId) ?: return null
        val order =
            parent.children
                .sortedWith(compareBy<MtNode> { it.kind }.thenBy { it.id.value })
                .map { it.id }
        return EdOp.ReorderChildren(parentId, order)
    }

    /**
     * Reverses children of [parentId].
     */
    public fun reverseChildren(
        tree: MtNode,
        parentId: MtId,
    ): EdOp? {
        val parent = EdTree.find(tree, parentId) ?: return null
        return EdOp.ReorderChildren(parentId, parent.children.map { it.id }.asReversed())
    }

    /**
     * Sets one property on every selected node as a single batch.
     */
    public fun setPropOnSelection(
        selection: EdSelection,
        name: String,
        value: MtValue?,
    ): EdOp =
        EdOps.normalize(
            EdOp.Batch(selection.ids.map { EdOp.SetProp(it, name, value) }),
        )

    /**
     * Removes one property from every node in the tree that carries it.
     */
    public fun removePropEverywhere(
        tree: MtNode,
        name: String,
    ): EdOp {
        val ops =
            EdTree
                .preorder(tree)
                .filter { it.hasProp(name) }
                .map { EdOp.SetProp(it.id, name, null) }
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Renames a property everywhere, preserving values.
     */
    public fun renamePropEverywhere(
        tree: MtNode,
        from: String,
        to: String,
    ): EdOp {
        val ops = mutableListOf<EdOp>()
        for (node in EdTree.preorder(tree)) {
            val value = node.prop(from) ?: continue
            ops.add(EdOp.SetProp(node.id, to, value))
            ops.add(EdOp.SetProp(node.id, from, null))
        }
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Replaces a token reference everywhere with another token.
     */
    public fun replaceTokenEverywhere(
        tree: MtNode,
        from: String,
        to: String,
    ): EdOp {
        val ops = mutableListOf<EdOp>()
        for (node in EdTree.preorder(tree)) {
            for (prop in node.props) {
                val value = prop.value
                if (value is MtValue.TokenRef && value.name == from) {
                    ops.add(EdOp.SetProp(node.id, prop.name, MtValue.TokenRef(to)))
                }
            }
        }
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Replaces literal text occurrences across text-bearing properties.
     * Returns the operation and the number of replacements.
     */
    public fun replaceTextEverywhere(
        tree: MtNode,
        from: String,
        to: String,
    ): Pair<EdOp, Int> {
        if (from.isEmpty()) return EdOp.NoOp to 0
        val ops = mutableListOf<EdOp>()
        var replacements = 0
        for (node in EdTree.preorder(tree)) {
            for (prop in node.props) {
                val value = prop.value
                if (value is MtValue.Text && value.value.contains(from)) {
                    replacements += value.value.split(from).size - 1
                    ops.add(
                        EdOp.SetProp(
                            node.id,
                            prop.name,
                            MtValue.Text(value.value.replace(from, to)),
                        ),
                    )
                }
            }
        }
        return EdOps.normalize(EdOp.Batch(ops)) to replacements
    }

    /**
     * Converts every node of kind [from] to kind [to].
     */
    public fun convertKindEverywhere(
        tree: MtNode,
        from: String,
        to: String,
    ): EdOp {
        val ops =
            EdTree
                .preorder(tree)
                .filter { it.kind == from }
                .map { EdOp.SetKind(it.id, to) }
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Deletes every node matching [predicate], top-level matches only so
     * nested matches are removed with their ancestor once.
     */
    public fun deleteMatching(
        tree: MtNode,
        predicate: (MtNode) -> Boolean,
    ): EdOp {
        val ops = mutableListOf<EdOp>()

        fun walk(
            node: MtNode,
            isRoot: Boolean,
        ) {
            if (!isRoot && predicate(node)) {
                ops.add(EdOp.RemoveNode(node.id))
                return
            }
            node.children.forEach { walk(it, false) }
        }
        walk(tree, true)
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Extracts a subtree into a component instance placeholder: replaces
     * the subtree with a ComponentInstance referencing [componentName].
     * The caller registers the extracted definition separately.
     */
    public fun extractComponent(
        tree: MtNode,
        nodeId: MtId,
        componentName: String,
        instanceId: MtId,
    ): Pair<EdOp, MtNode>? {
        val node = EdTree.find(tree, nodeId) ?: return null
        val instance =
            MtNode(
                instanceId,
                "ComponentInstance",
                listOf(MtProp("component", MtValue.Text(componentName))),
            )
        return EdOp.ReplaceSubtree(nodeId, instance) to node
    }

    /**
     * Inlines a component instance by replacing it with a copy of the
     * component tree, identifiers remapped to stay unique.
     */
    public fun inlineComponent(
        tree: MtNode,
        instanceId: MtId,
        componentRoot: MtNode,
    ): EdOp? {
        val instance = EdTree.find(tree, instanceId) ?: return null
        if (instance.kind != "ComponentInstance") return null
        val (remapped, _) =
            EdClipboardOps.remapIds(
                listOf(componentRoot),
                EdTree.allIds(tree),
                "inline",
            )
        return EdOp.ReplaceSubtree(instanceId, remapped.first())
    }
}

/**
 * A validated transaction: operations checked against a tree before any
 * of them apply, so a batch never half-applies.
 */
public class EdTransaction(
    private val tree: MtNode,
) {
    private val ops = mutableListOf<EdOp>()

    /**
     * Adds an operation to the transaction.
     */
    public fun add(op: EdOp): EdTransaction {
        ops.add(op)
        return this
    }

    /**
     * Number of staged operations.
     */
    public val size: Int get() = ops.size

    /**
     * Dry-runs the transaction, returning the first rejection or null.
     */
    public fun validate(): EdOpResult.Rejected? {
        var current = tree
        for (op in ops) {
            when (val result = EdOps.apply(current, EdOps.capture(current, op))) {
                is EdOpResult.Applied -> current = result.tree
                is EdOpResult.Rejected -> return result
            }
        }
        return null
    }

    /**
     * The transaction as one batch operation, or null when invalid.
     */
    public fun build(): EdOp? =
        if (validate() == null) {
            EdOps.normalize(EdOp.Batch(ops.toList()))
        } else {
            null
        }

    /**
     * Applies the transaction directly, returning the result.
     */
    public fun commit(): EdOpResult {
        val batch =
            build()
                ?: return validate() ?: EdOpResult.Rejected("invalid", "Transaction invalid")
        return EdOps.apply(tree, EdOps.capture(tree, batch))
    }
}

/**
 * Find and replace over the tree with structured queries.
 */
public object EdFindReplace {
    /**
     * Nodes whose text-bearing properties contain [query], case-insensitive
     * unless [caseSensitive].
     */
    public fun findText(
        tree: MtNode,
        query: String,
        caseSensitive: Boolean = false,
    ): List<MtNode> {
        if (query.isEmpty()) return emptyList()
        return EdTree.preorder(tree).filter { node ->
            node.props.any { prop ->
                val value = prop.value
                value is MtValue.Text &&
                    value.value.contains(query, ignoreCase = !caseSensitive)
            }
        }
    }

    /**
     * Nodes of one kind.
     */
    public fun findKind(
        tree: MtNode,
        kind: String,
    ): List<MtNode> = EdTree.preorder(tree).filter { it.kind == kind }

    /**
     * Nodes carrying a property, optionally with an exact value.
     */
    public fun findProp(
        tree: MtNode,
        name: String,
        value: MtValue? = null,
    ): List<MtNode> =
        EdTree.preorder(tree).filter { node ->
            if (value == null) node.hasProp(name) else node.prop(name) == value
        }

    /**
     * Nodes referencing a theme token.
     */
    public fun findToken(
        tree: MtNode,
        token: String,
    ): List<MtNode> =
        EdTree.preorder(tree).filter { node ->
            node.props.any { prop ->
                val value = prop.value
                value is MtValue.TokenRef && value.name == token
            }
        }

    /**
     * Nodes reading a binding root.
     */
    public fun findBinding(
        tree: MtNode,
        root: String,
    ): List<MtNode> =
        EdTree.preorder(tree).filter { node ->
            node.props.any { prop ->
                val value = prop.value
                value is MtValue.Binding &&
                    value.path.substringBefore('.') == root
            }
        }

    /**
     * Selection of every node matching a text query, for replace-all flows.
     */
    public fun selectionForText(
        tree: MtNode,
        query: String,
    ): EdSelection {
        val ids = findText(tree, query).map { it.id }.toSet()
        return EdSelection(ids, ids.firstOrNull(), ids.firstOrNull())
    }
}
