package dev.rotalex.lutter.model.multitarget

/**
 * One node together with its depth and parent id during traversal.
 */
public data class MtNodeVisit(
    val node: MtNode,
    val depth: Int,
    val parentId: MtId?,
    val indexInParent: Int,
)

/**
 * Tree traversal, search and immutable editing operations over nodes.
 */
public object MtTree {
    /**
     * Preorder traversal, parents before children.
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
     * Postorder traversal, children before parents.
     */
    public fun postorder(root: MtNode): List<MtNode> {
        val result = mutableListOf<MtNode>()

        fun walk(node: MtNode) {
            node.children.forEach { walk(it) }
            result.add(node)
        }
        walk(root)
        return result
    }

    /**
     * Breadth first traversal by depth level.
     */
    public fun breadthFirst(root: MtNode): List<MtNode> {
        val result = mutableListOf<MtNode>()
        val queue = ArrayDeque<MtNode>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            result.add(node)
            queue.addAll(node.children)
        }
        return result
    }

    /**
     * Preorder visits carrying depth and parent information.
     */
    public fun visits(root: MtNode): List<MtNodeVisit> {
        val result = mutableListOf<MtNodeVisit>()

        fun walk(
            node: MtNode,
            depth: Int,
            parentId: MtId?,
            index: Int,
        ) {
            result.add(MtNodeVisit(node, depth, parentId, index))
            node.children.forEachIndexed { childIndex, child ->
                walk(child, depth + 1, node.id, childIndex)
            }
        }
        walk(root, 0, null, 0)
        return result
    }

    /**
     * Total node count including the root.
     */
    public fun count(root: MtNode): Int = 1 + root.children.sumOf { count(it) }

    /**
     * Maximum depth; a lone root has depth zero.
     */
    public fun maxDepth(root: MtNode): Int =
        if (root.children.isEmpty()) 0 else 1 + root.children.maxOf { maxDepth(it) }

    /**
     * Number of leaf nodes.
     */
    public fun leafCount(root: MtNode): Int = if (root.children.isEmpty()) 1 else root.children.sumOf { leafCount(it) }

    /**
     * Node with the given id, or null.
     */
    public fun find(
        root: MtNode,
        id: MtId,
    ): MtNode? {
        if (root.id == id) return root
        for (child in root.children) {
            val found = find(child, id)
            if (found != null) return found
        }
        return null
    }

    /**
     * True when the tree contains the id.
     */
    public fun contains(
        root: MtNode,
        id: MtId,
    ): Boolean = find(root, id) != null

    /**
     * All nodes of one kind, preorder.
     */
    public fun findByKind(
        root: MtNode,
        kind: String,
    ): List<MtNode> = preorder(root).filter { it.kind == kind }

    /**
     * All nodes satisfying the predicate, preorder.
     */
    public fun filter(
        root: MtNode,
        predicate: (MtNode) -> Boolean,
    ): List<MtNode> = preorder(root).filter(predicate)

    /**
     * First node satisfying the predicate, preorder.
     */
    public fun first(
        root: MtNode,
        predicate: (MtNode) -> Boolean,
    ): MtNode? = preorder(root).firstOrNull(predicate)

    /**
     * Path from the root to the node with the id, inclusive, or empty.
     */
    public fun pathTo(
        root: MtNode,
        id: MtId,
    ): List<MtNode> {
        if (root.id == id) return listOf(root)
        for (child in root.children) {
            val sub = pathTo(child, id)
            if (sub.isNotEmpty()) return listOf(root) + sub
        }
        return emptyList()
    }

    /**
     * Parent of the node with the id, or null for the root and missing ids.
     */
    public fun parentOf(
        root: MtNode,
        id: MtId,
    ): MtNode? {
        val path = pathTo(root, id)
        return if (path.size >= 2) path[path.size - 2] else null
    }

    /**
     * Ancestors of the node, root first, excluding the node itself.
     */
    public fun ancestorsOf(
        root: MtNode,
        id: MtId,
    ): List<MtNode> {
        val path = pathTo(root, id)
        return if (path.isEmpty()) emptyList() else path.dropLast(1)
    }

    /**
     * Siblings of the node, excluding itself, in order.
     */
    public fun siblingsOf(
        root: MtNode,
        id: MtId,
    ): List<MtNode> = parentOf(root, id)?.children?.filter { it.id != id } ?: emptyList()

    /**
     * Depth of the node, or minus one when absent.
     */
    public fun depthOf(
        root: MtNode,
        id: MtId,
    ): Int {
        val path = pathTo(root, id)
        return if (path.isEmpty()) -1 else path.size - 1
    }

    /**
     * Map from node id to parent id for the whole tree.
     */
    public fun parentMap(root: MtNode): Map<MtId, MtId?> = visits(root).associate { it.node.id to it.parentId }

    /**
     * Map from node id to node for the whole tree; later duplicates win.
     */
    public fun indexById(root: MtNode): Map<MtId, MtNode> = preorder(root).associateBy { it.id }

    /**
     * Ids appearing more than once in the tree.
     */
    public fun duplicateIds(root: MtNode): Set<MtId> {
        val seen = mutableSetOf<MtId>()
        val duplicates = mutableSetOf<MtId>()
        for (node in preorder(root)) {
            if (!seen.add(node.id)) duplicates.add(node.id)
        }
        return duplicates
    }

    /**
     * Counts per kind, in first appearance order.
     */
    public fun kindCounts(root: MtNode): Map<String, Int> {
        val counts = LinkedHashMap<String, Int>()
        for (node in preorder(root)) counts[node.kind] = (counts[node.kind] ?: 0) + 1
        return counts
    }

    /**
     * Maps every node bottom-up, children transformed first.
     */
    public fun map(
        root: MtNode,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        val mappedChildren = root.children.map { map(it, transform) }
        return transform(root.copy(children = mappedChildren))
    }

    /**
     * Maps every node top-down; the transform sees original children.
     */
    public fun mapTopDown(
        root: MtNode,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        val transformed = transform(root)
        return transformed.copy(children = transformed.children.map { mapTopDown(it, transform) })
    }

    /**
     * Replaces the node with the id; returns the tree unchanged when absent.
     */
    public fun replace(
        root: MtNode,
        id: MtId,
        replacement: MtNode,
    ): MtNode {
        if (root.id == id) return replacement
        return root.copy(children = root.children.map { replace(it, id, replacement) })
    }

    /**
     * Transforms the node with the id in place.
     */
    public fun update(
        root: MtNode,
        id: MtId,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        val target = find(root, id) ?: return root
        return replace(root, id, transform(target))
    }

    /**
     * Removes the node with the id. Removing the root returns null.
     */
    public fun remove(
        root: MtNode,
        id: MtId,
    ): MtNode? {
        if (root.id == id) return null
        return root.copy(children = root.children.mapNotNull { remove(it, id) })
    }

    /**
     * Inserts a child under the parent id at the clamped index.
     */
    public fun insert(
        root: MtNode,
        parentId: MtId,
        child: MtNode,
        index: Int = Int.MAX_VALUE,
    ): MtNode {
        if (root.id == parentId) {
            val at = index.coerceIn(0, root.children.size)
            val children = root.children.toMutableList()
            children.add(at, child)
            return root.copy(children = children)
        }
        return root.copy(children = root.children.map { insert(it, parentId, child, index) })
    }

    /**
     * Moves a node under a new parent. Moving the root or into itself is a no-op.
     */
    public fun move(
        root: MtNode,
        id: MtId,
        newParentId: MtId,
        index: Int = Int.MAX_VALUE,
    ): MtNode {
        if (root.id == id || id == newParentId) return root
        val node = find(root, id) ?: return root
        if (contains(node, newParentId)) return root
        val without = remove(root, id) ?: return root
        if (!contains(without, newParentId)) return root
        return insert(without, newParentId, node, index)
    }

    /**
     * Duplicates a subtree with fresh ids derived from the given prefix.
     */
    public fun duplicate(
        root: MtNode,
        id: MtId,
        idPrefix: String,
    ): MtNode {
        val source = find(root, id) ?: return root
        var counter = 0
        val copy =
            mapTopDown(source) { node ->
                counter++
                node.copy(id = MtId(idPrefix + "-" + counter + "-" + node.id.value))
            }
        val parent = parentOf(root, id) ?: return root
        val at = parent.children.indexOfFirst { it.id == id } + 1
        return insert(root, parent.id, copy, at)
    }

    /**
     * Reassigns every id through the mapping, keeping unmapped ids.
     */
    public fun remapIds(
        root: MtNode,
        mapping: Map<MtId, MtId>,
    ): MtNode = mapTopDown(root) { node -> mapping[node.id]?.let { node.copy(id = it) } ?: node }

    /**
     * Deep copy with deterministic fresh ids based on traversal order.
     */
    public fun cloneWithFreshIds(
        root: MtNode,
        prefix: String,
    ): MtNode {
        var counter = 0
        return mapTopDown(root) { node ->
            counter++
            node.copy(id = MtId(prefix + "-" + counter))
        }
    }

    /**
     * Sets a property on the node with the id.
     */
    public fun setProp(
        root: MtNode,
        id: MtId,
        name: String,
        value: MtValue,
    ): MtNode = update(root, id) { it.withProp(name, value) }

    /**
     * Removes a property from the node with the id.
     */
    public fun removeProp(
        root: MtNode,
        id: MtId,
        name: String,
    ): MtNode = update(root, id) { it.withoutProp(name) }

    /**
     * Wraps the node with the id in a new parent of the given kind.
     */
    public fun wrap(
        root: MtNode,
        id: MtId,
        wrapperKind: String,
        wrapperId: MtId,
    ): MtNode {
        val target = find(root, id) ?: return root
        val wrapper = MtNode(id = wrapperId, kind = wrapperKind, children = listOf(target.copy(slot = null)))
        return replace(root, id, wrapper)
    }

    /**
     * Replaces a container node by its children inside its parent.
     */
    public fun unwrap(
        root: MtNode,
        id: MtId,
    ): MtNode {
        if (root.id == id) return root

        fun walk(node: MtNode): MtNode {
            val children = mutableListOf<MtNode>()
            for (child in node.children) {
                if (child.id == id) {
                    children.addAll(child.children)
                } else {
                    children.add(walk(child))
                }
            }
            return node.copy(children = children)
        }
        return walk(root)
    }

    /**
     * Sorts children recursively by kind then id.
     */
    public fun sortChildren(root: MtNode): MtNode =
        map(root) { node ->
            node.copy(children = node.children.sortedWith(compareBy({ it.kind }, { it.id.value })))
        }

    /**
     * Removes invisible subtrees, keeping the root even when invisible.
     */
    public fun pruneInvisible(root: MtNode): MtNode =
        root.copy(
            children =
                root.children
                    .filter { it.boolProp(MtProps.VISIBLE, true) }
                    .map { pruneInvisible(it) },
        )

    /**
     * Indented outline of kinds and ids, for logs and golden files.
     */
    public fun outline(root: MtNode): String {
        val builder = StringBuilder()
        for (visit in visits(root)) {
            repeat(visit.depth) { builder.append("  ") }
            builder.append(visit.node.kind).append(" #").append(visit.node.id.value)
            val label =
                visit.node
                    .textProp(MtProps.LABEL)
                    .ifEmpty { visit.node.textProp(MtProps.TEXT) }
            if (label.isNotEmpty()) builder.append(" \"").append(label).append('"')
            visit.node.slot?.let { builder.append(" [").append(it).append(']') }
            builder.append('\n')
        }
        return builder.toString().trimEnd('\n')
    }
}
