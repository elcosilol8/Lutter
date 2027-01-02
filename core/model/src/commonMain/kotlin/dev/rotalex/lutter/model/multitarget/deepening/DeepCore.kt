package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.depth

/**
 * A node together with its position inside a document tree.
 */
public data class DeepNodeContext(
    val node: MtNode,
    val parent: MtNode?,
    val ancestors: List<MtNode>,
    val depth: Int,
    val indexInParent: Int,
    val screenId: MtId?,
    val componentId: MtId?,
) {
    /**
     * Slash separated id path from the tree root to this node.
     */
    val path: String get() = (ancestors.map { it.id.value } + node.id.value).joinToString("/")

    /**
     * Kind path from the tree root to this node.
     */
    val kindPath: String get() = (ancestors.map { it.kind } + node.kind).joinToString("/")

    /**
     * True when this node is a tree root.
     */
    val isRoot: Boolean get() = parent == null

    /**
     * True when this node has no children.
     */
    val isLeaf: Boolean get() = node.children.isEmpty()

    /**
     * Nearest ancestor of the given kind, or null.
     */
    public fun ancestorOfKind(kind: String): MtNode? = ancestors.lastOrNull { it.kind == kind }

    /**
     * True when any ancestor has the given kind.
     */
    public fun hasAncestor(kind: String): Boolean = ancestors.any { it.kind == kind }

    /**
     * Siblings of this node excluding itself, empty for roots.
     */
    public fun siblings(): List<MtNode> = parent?.children?.filter { it.id != node.id } ?: emptyList()
}

/**
 * Traversal and immutable rewriting primitives shared by the deepening lane.
 */
public object DeepTree {
    /**
     * Every node context in a tree, preorder, parents before children.
     */
    public fun contexts(
        root: MtNode,
        screenId: MtId? = null,
        componentId: MtId? = null,
    ): List<DeepNodeContext> {
        val out = mutableListOf<DeepNodeContext>()
        val stack = mutableListOf(Triple(root, emptyList<MtNode>(), 0))
        val parents = mutableListOf<MtNode?>(null)
        while (stack.isNotEmpty()) {
            val (node, ancestors, index) = stack.removeAt(stack.lastIndex)
            val parent = parents.removeAt(parents.lastIndex)
            out.add(DeepNodeContext(node, parent, ancestors, ancestors.size, index, screenId, componentId))
            for (i in node.children.indices.reversed()) {
                stack.add(Triple(node.children[i], ancestors + node, i))
                parents.add(node)
            }
        }
        return out
    }

    /**
     * Every node context in every screen and component of a document.
     */
    public fun documentContexts(document: MtDocument): List<DeepNodeContext> {
        val out = mutableListOf<DeepNodeContext>()
        for (screen in document.screens) out.addAll(contexts(screen.root, screenId = screen.id))
        for (component in document.components) out.addAll(contexts(component.root, componentId = component.id))
        return out
    }

    /**
     * All nodes of a tree in preorder.
     */
    public fun preorder(root: MtNode): List<MtNode> = contexts(root).map { it.node }

    /**
     * All nodes of a tree in postorder.
     */
    public fun postorder(root: MtNode): List<MtNode> {
        val out = mutableListOf<MtNode>()

        fun walk(node: MtNode) {
            node.children.forEach { walk(it) }
            out.add(node)
        }
        walk(root)
        return out
    }

    /**
     * All nodes of a tree level by level.
     */
    public fun breadthFirst(root: MtNode): List<MtNode> {
        val out = mutableListOf<MtNode>()
        val queue = ArrayDeque<MtNode>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            out.add(node)
            queue.addAll(node.children)
        }
        return out
    }

    /**
     * Nodes grouped by depth, shallowest first.
     */
    public fun levels(root: MtNode): List<List<MtNode>> =
        contexts(root)
            .groupBy { it.depth }
            .entries
            .sortedBy { it.key }
            .map { it.value.map { c -> c.node } }

    /**
     * First node with the given id in a tree, or null.
     */
    public fun find(
        root: MtNode,
        id: MtId,
    ): MtNode? = preorder(root).firstOrNull { it.id == id }

    /**
     * Context of the node with the given id, or null.
     */
    public fun findContext(
        root: MtNode,
        id: MtId,
    ): DeepNodeContext? = contexts(root).firstOrNull { it.node.id == id }

    /**
     * Ancestor chain of a node, root first, empty when absent or root.
     */
    public fun ancestorsOf(
        root: MtNode,
        id: MtId,
    ): List<MtNode> = findContext(root, id)?.ancestors ?: emptyList()

    /**
     * Lowest common ancestor of two nodes, or null when either is absent.
     */
    public fun lowestCommonAncestor(
        root: MtNode,
        a: MtId,
        b: MtId,
    ): MtNode? {
        val ca = findContext(root, a) ?: return null
        val cb = findContext(root, b) ?: return null
        val chainA = ca.ancestors + ca.node
        val chainB = cb.ancestors + cb.node
        var result: MtNode? = null
        for (i in 0 until minOf(chainA.size, chainB.size)) {
            if (chainA[i].id == chainB[i].id) result = chainA[i] else break
        }
        return result
    }

    /**
     * Edge distance between two nodes through their common ancestor.
     */
    public fun distance(
        root: MtNode,
        a: MtId,
        b: MtId,
    ): Int? {
        val ca = findContext(root, a) ?: return null
        val cb = findContext(root, b) ?: return null
        val lca = lowestCommonAncestor(root, a, b) ?: return null
        val lcaDepth = findContext(root, lca.id)?.depth ?: return null
        return (ca.depth - lcaDepth) + (cb.depth - lcaDepth)
    }

    /**
     * Subtree rooted at the given id, or null.
     */
    public fun subtree(
        root: MtNode,
        id: MtId,
    ): MtNode? = find(root, id)

    /**
     * Number of nodes in a tree.
     */
    public fun size(root: MtNode): Int = preorder(root).size

    /**
     * Height of a tree; a lone root has height zero.
     */
    public fun height(root: MtNode): Int = if (root.children.isEmpty()) 0 else 1 + root.children.maxOf { height(it) }

    /**
     * Leaf nodes of a tree in preorder.
     */
    public fun leaves(root: MtNode): List<MtNode> = preorder(root).filter { it.children.isEmpty() }

    /**
     * Internal nodes of a tree in preorder.
     */
    public fun internalNodes(root: MtNode): List<MtNode> = preorder(root).filter { it.children.isNotEmpty() }

    /**
     * Widest level size of a tree.
     */
    public fun maxWidth(root: MtNode): Int = levels(root).maxOfOrNull { it.size } ?: 0

    /**
     * Applies a transform to every node bottom-up, children first.
     */
    public fun mapBottomUp(
        root: MtNode,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        val mappedChildren = root.children.map { mapBottomUp(it, transform) }
        return transform(root.copy(children = mappedChildren))
    }

    /**
     * Applies a transform to every node top-down; the transform sees rewritten parents.
     */
    public fun mapTopDown(
        root: MtNode,
        transform: (MtNode, List<MtNode>) -> MtNode,
    ): MtNode {
        fun walk(
            node: MtNode,
            ancestors: List<MtNode>,
        ): MtNode {
            val rewritten = transform(node, ancestors)
            return rewritten.copy(children = rewritten.children.map { walk(it, ancestors + rewritten) })
        }
        return walk(root, emptyList())
    }

    /**
     * Rewrites every screen and component tree of a document bottom-up.
     */
    public fun mapDocument(
        document: MtDocument,
        transform: (MtNode) -> MtNode,
    ): MtDocument =
        document.copy(
            screens = document.screens.map { it.copy(root = mapBottomUp(it.root, transform)) },
            components = document.components.map { it.copy(root = mapBottomUp(it.root, transform)) },
        )

    /**
     * Replaces the node with the given id, returning the original tree when absent.
     */
    public fun replace(
        root: MtNode,
        id: MtId,
        replacement: MtNode,
    ): MtNode = mapBottomUp(root) { if (it.id == id) replacement else it }

    /**
     * Removes the node with the given id; removing the root returns null.
     */
    public fun remove(
        root: MtNode,
        id: MtId,
    ): MtNode? {
        if (root.id == id) return null
        return root.copy(children = root.children.mapNotNull { remove(it, id) })
    }

    /**
     * Inserts a child under the given parent at the clamped index.
     */
    public fun insertChild(
        root: MtNode,
        parentId: MtId,
        child: MtNode,
        index: Int = Int.MAX_VALUE,
    ): MtNode =
        mapBottomUp(root) { node ->
            if (node.id != parentId) {
                node
            } else {
                val at = index.coerceIn(0, node.children.size)
                node.copy(children = node.children.toMutableList().apply { add(at, child) })
            }
        }

    /**
     * Moves a node under a new parent, refusing cycles and missing ids.
     */
    public fun move(
        root: MtNode,
        id: MtId,
        newParentId: MtId,
        index: Int = Int.MAX_VALUE,
    ): MtNode? {
        val moving = find(root, id) ?: return null
        if (find(root, newParentId) == null) return null
        if (preorder(moving).any { it.id == newParentId }) return null
        val without = remove(root, id) ?: return null
        return insertChild(without, newParentId, moving, index)
    }

    /**
     * Duplicates a subtree with fresh ids derived by the given suffix.
     */
    public fun duplicate(
        root: MtNode,
        id: MtId,
        suffix: String,
    ): MtNode? {
        val source = find(root, id) ?: return null

        fun clone(node: MtNode): MtNode =
            node.copy(id = MtId(node.id.value + suffix), children = node.children.map { clone(it) })
        return clone(source)
    }

    /**
     * True when the tree contains the given id more than once.
     */
    public fun hasDuplicateIds(root: MtNode): Boolean {
        val seen = mutableSetOf<MtId>()
        return preorder(root).any { !seen.add(it.id) }
    }

    /**
     * Ids occurring more than once in a document, with their counts.
     */
    public fun duplicateIds(document: MtDocument): Map<MtId, Int> =
        documentContexts(document).groupingBy { it.node.id }.eachCount().filter { it.value > 1 }

    /**
     * Folds a tree bottom-up combining child results.
     */
    public fun <T> fold(
        root: MtNode,
        leaf: (MtNode) -> T,
        combine: (MtNode, List<T>) -> T,
    ): T {
        if (root.children.isEmpty()) return leaf(root)
        return combine(root, root.children.map { fold(it, leaf, combine) })
    }

    /**
     * Collects values from every node matching a predicate.
     */
    public fun <T> collect(
        root: MtNode,
        extract: (DeepNodeContext) -> T?,
    ): List<T> = contexts(root).mapNotNull(extract)

    /**
     * First context matching a predicate in preorder.
     */
    public fun first(
        root: MtNode,
        predicate: (DeepNodeContext) -> Boolean,
    ): DeepNodeContext? = contexts(root).firstOrNull(predicate)

    /**
     * All contexts matching a predicate in preorder.
     */
    public fun filter(
        root: MtNode,
        predicate: (DeepNodeContext) -> Boolean,
    ): List<DeepNodeContext> = contexts(root).filter(predicate)

    /**
     * Zipper-style cursor over a tree for focused editing.
     */
    public class Cursor(
        public val root: MtNode,
        public val focusId: MtId,
    ) {
        /**
         * Focused node, or null when the id vanished.
         */
        public val focus: MtNode? get() = find(root, focusId)

        /**
         * Moves focus to the parent, staying put at the root.
         */
        public fun up(): Cursor {
            val parent = findContext(root, focusId)?.parent ?: return this
            return Cursor(root, parent.id)
        }

        /**
         * Moves focus to the child at the index when it exists.
         */
        public fun down(index: Int = 0): Cursor {
            val child = focus?.children?.getOrNull(index) ?: return this
            return Cursor(root, child.id)
        }

        /**
         * Moves focus to the next sibling when it exists.
         */
        public fun nextSibling(): Cursor {
            val ctx = findContext(root, focusId) ?: return this
            val next = ctx.parent?.children?.getOrNull(ctx.indexInParent + 1) ?: return this
            return Cursor(root, next.id)
        }

        /**
         * Moves focus to the previous sibling when it exists.
         */
        public fun previousSibling(): Cursor {
            val ctx = findContext(root, focusId) ?: return this
            val prev = ctx.parent?.children?.getOrNull(ctx.indexInParent - 1) ?: return this
            return Cursor(root, prev.id)
        }

        /**
         * Rewrites the focused node and returns a cursor over the new tree.
         */
        public fun edit(transform: (MtNode) -> MtNode): Cursor {
            val current = focus ?: return this
            return Cursor(replace(root, focusId, transform(current)), focusId)
        }

        /**
         * Breadcrumb of kinds from root to focus.
         */
        public fun breadcrumb(): List<String> {
            val ctx = findContext(root, focusId) ?: return emptyList()
            return ctx.ancestors.map { it.kind } + ctx.node.kind
        }
    }
}

/**
 * Small constructors used across the deepening lane and its tests.
 */
public object DeepFixtures {
    /**
     * Builds a node from compact prop pairs.
     */
    public fun node(
        id: String,
        kind: String,
        vararg props: Pair<String, MtValue>,
        children: List<MtNode> = emptyList(),
        slot: String? = null,
    ): MtNode = MtNode(MtId(id), kind, props.map { MtProp(it.first, it.second) }, children, slot)

    /**
     * Text value shorthand.
     */
    public fun text(value: String): MtValue = MtValue.Text(value)

    /**
     * Number value shorthand.
     */
    public fun num(value: Double): MtValue = MtValue.Number(value)

    /**
     * Boolean value shorthand.
     */
    public fun bool(value: Boolean): MtValue = MtValue.Bool(value)

    /**
     * Color value shorthand from an ARGB long.
     */
    public fun color(argb: Long): MtValue = MtValue.Color(argb)

    /**
     * Wraps a root node into a one-screen document.
     */
    public fun document(
        root: MtNode,
        name: String = "Doc",
        schemaVersion: Int = 1,
    ): MtDocument = MtDocument(MtId("doc"), name, schemaVersion, listOf(MtScreen(MtId("main"), "Main", root, "/main")))

    /**
     * A representative login-like document used by several subsystems.
     */
    public fun sampleDocument(): MtDocument {
        val root =
            node(
                "root",
                "Scaffold",
                children =
                    listOf(
                        node("bar", "TopBar", "title" to text("Sign in"), slot = "topBar"),
                        node(
                            "body",
                            "Column",
                            "padding" to num(16.0),
                            "gap" to num(12.0),
                            children =
                                listOf(
                                    node("title", "Text", "text" to text("Welcome back"), "fontSize" to num(24.0)),
                                    node(
                                        "email",
                                        "TextField",
                                        "label" to text("Email"),
                                        "placeholder" to text("you@example.com"),
                                    ),
                                    node("password", "TextField", "label" to text("Password")),
                                    node(
                                        "remember",
                                        "Row",
                                        children =
                                            listOf(
                                                node(
                                                    "rememberSwitch",
                                                    "Switch",
                                                    "checked" to bool(true),
                                                    "contentDescription" to text("Remember me"),
                                                ),
                                                node("rememberLabel", "Text", "text" to text("Remember me")),
                                            ),
                                    ),
                                    node(
                                        "submit",
                                        "Button",
                                        "label" to text("Sign in"),
                                        "onClick" to text("submit"),
                                        "height" to num(48.0),
                                    ),
                                    node(
                                        "forgot",
                                        "Button",
                                        "label" to text("Forgot password"),
                                        "onClick" to text("route:/recover"),
                                    ),
                                ),
                            slot = "content",
                        ),
                    ),
            )
        return MtDocument(
            MtId("sample"),
            "Sample",
            1,
            listOf(MtScreen(MtId("login"), "Login", root, "/login")),
            MtTheme("default", mapOf("color.primary" to color(0xFF3366FF), "spacing.md" to num(16.0))),
        )
    }
}
