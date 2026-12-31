package dev.rotalex.lutter.editor.redesign

/**
 * Layer tree model.
 *
 * One row per node, one indent step, visibility and lock as quiet inline
 * affordances at the row's trailing edge. Renaming, duplicating and
 * deleting live in overflow; the row itself selects.
 *
 * One node in the layer tree.
 */
public data class RdLayerNode(
    val id: String,
    val name: String,
    val kind: String,
    val children: List<RdLayerNode> = emptyList(),
    val visible: Boolean = true,
    val locked: Boolean = false,
) {
    /** Whether this node has children. */
    public fun isBranch(): Boolean = children.isNotEmpty()

    /** Total node count in this subtree, self included. */
    public fun subtreeCount(): Int = 1 + children.sumOf { it.subtreeCount() }

    /** Deepest nesting below this node. */
    public fun maxDepth(): Int = if (children.isEmpty()) 0 else 1 + children.maxOf { it.maxDepth() }
}

/** A flattened, render-ready tree row. */
public data class RdLayerRow(
    val node: RdLayerNode,
    val depth: Int,
    val expanded: Boolean,
) {
    /** Indent in dp for this row. */
    public fun indentDp(): Double = RdAlignmentGrid.treeIndentDp(depth)
}

/** Tree flattening, filtering and selection helpers. */
public object RdLayerTree {
    /** Flattens [roots], descending only into [expandedIds]. */
    public fun flatten(
        roots: List<RdLayerNode>,
        expandedIds: Set<String>,
    ): List<RdLayerRow> {
        val rows = mutableListOf<RdLayerRow>()

        fun visit(
            node: RdLayerNode,
            depth: Int,
        ) {
            val expanded = node.id in expandedIds
            rows += RdLayerRow(node, depth, expanded)
            if (expanded) node.children.forEach { visit(it, depth + 1) }
        }
        roots.forEach { visit(it, 0) }
        return rows
    }

    /** Ids of every branch, for expand-all. */
    public fun allBranchIds(roots: List<RdLayerNode>): Set<String> {
        val ids = mutableSetOf<String>()

        fun visit(node: RdLayerNode) {
            if (node.isBranch()) ids += node.id
            node.children.forEach { visit(it) }
        }
        roots.forEach { visit(it) }
        return ids
    }

    /** Nodes whose name contains [query], case-insensitive, with ancestors kept. */
    public fun filter(
        roots: List<RdLayerNode>,
        query: String,
    ): List<RdLayerNode> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return roots

        fun prune(node: RdLayerNode): RdLayerNode? {
            val keptChildren = node.children.mapNotNull { prune(it) }
            return if (node.name.lowercase().contains(q) || keptChildren.isNotEmpty()) {
                node.copy(children = keptChildren)
            } else {
                null
            }
        }
        return roots.mapNotNull { prune(it) }
    }

    /** Path of names from a root down to [id], or empty when absent. */
    public fun pathTo(
        roots: List<RdLayerNode>,
        id: String,
    ): List<String> {
        fun visit(
            node: RdLayerNode,
            trail: List<String>,
        ): List<String>? {
            val next = trail + node.name
            if (node.id == id) return next
            for (child in node.children) {
                val found = visit(child, next)
                if (found != null) return found
            }
            return null
        }
        for (root in roots) {
            val found = visit(root, emptyList())
            if (found != null) return found
        }
        return emptyList()
    }

    /** Sample tree used by the rendered assets and tests. */
    public fun sampleTree(): List<RdLayerNode> =
        listOf(
            RdLayerNode(
                "home",
                "Home",
                "Frame",
                children =
                    listOf(
                        RdLayerNode(
                            "hero",
                            "Hero",
                            "Column",
                            children =
                                listOf(
                                    RdLayerNode("hero-title", "Title", "Text"),
                                    RdLayerNode("hero-subtitle", "Subtitle", "Text"),
                                    RdLayerNode("hero-cta", "Call to action", "Button"),
                                ),
                        ),
                        RdLayerNode(
                            "features",
                            "Feature list",
                            "Column",
                            children =
                                listOf(
                                    RdLayerNode("feature-1", "Feature row", "Row"),
                                    RdLayerNode("feature-2", "Feature row", "Row"),
                                ),
                        ),
                        RdLayerNode("footer", "Footer", "Row", visible = true),
                    ),
            ),
        )
}
