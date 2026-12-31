package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max

/**
 * One node occurrence inside a document, with its full location context.
 *
 * The same node identifier may appear in a screen and a component; entries
 * distinguish occurrences by owner, so analyzers never conflate them.
 */
public data class DeepNodeEntry(
    val node: MtNode,
    val screenId: MtId?,
    val componentId: MtId?,
    val parentId: MtId?,
    val depth: Int,
    val indexInParent: Int,
    val pathIds: List<MtId>,
    val pathKinds: List<String>,
) {
    /**
     * Slash-joined kind path from the tree root to this node.
     */
    val path: String get() = pathKinds.joinToString("/")

    /**
     * Slash-joined identifier path from the tree root to this node.
     */
    val idPath: String get() = pathIds.joinToString("/") { it.value }

    /**
     * Owner key distinguishing screen trees from component trees.
     */
    val ownerKey: String
        get() =
            when {
                screenId != null -> "screen:" + screenId.value
                componentId != null -> "component:" + componentId.value
                else -> "document"
            }

    /**
     * True when this entry is the root of its screen or component tree.
     */
    val isRoot: Boolean get() = parentId == null

    /**
     * Kind profile of this node.
     */
    val profile: DeepKindProfile get() = DeepKindProfiles.profile(node.kind)
}

/**
 * References extracted from one node property value, recursively.
 */
public data class DeepValueReferences(
    val tokenNames: Set<String> = emptySet(),
    val bindingPaths: Set<String> = emptySet(),
    val textValues: List<String> = emptyList(),
) {
    /**
     * True when the value references nothing external.
     */
    val isSelfContained: Boolean get() = tokenNames.isEmpty() && bindingPaths.isEmpty()

    /**
     * Union of two reference sets, preserving text order.
     */
    public operator fun plus(other: DeepValueReferences): DeepValueReferences =
        DeepValueReferences(
            tokenNames = tokenNames + other.tokenNames,
            bindingPaths = bindingPaths + other.bindingPaths,
            textValues = textValues + other.textValues,
        )
}

/**
 * Reference extraction from neutral values, shared by every analyzer.
 */
public object DeepReferences {
    /**
     * All token references, binding paths and text leaves inside [value].
     */
    public fun ofValue(value: MtValue): DeepValueReferences =
        when (value) {
            is MtValue.Text -> {
                DeepValueReferences(textValues = listOf(value.value))
            }

            is MtValue.TokenRef -> {
                DeepValueReferences(tokenNames = setOf(value.name))
            }

            is MtValue.Binding -> {
                DeepValueReferences(bindingPaths = setOf(value.path))
            }

            is MtValue.ListValue -> {
                value.items.fold(DeepValueReferences()) { acc, item -> acc + ofValue(item) }
            }

            is MtValue.MapValue -> {
                value.entries.values.fold(DeepValueReferences()) { acc, item -> acc + ofValue(item) }
            }

            is MtValue.Number -> {
                DeepValueReferences()
            }

            is MtValue.Bool -> {
                DeepValueReferences()
            }

            is MtValue.Color -> {
                DeepValueReferences()
            }

            MtValue.Null -> {
                DeepValueReferences()
            }
        }

    /**
     * References carried by every property of [node], not its children.
     */
    public fun ofNode(node: MtNode): DeepValueReferences =
        node.props.fold(DeepValueReferences()) { acc, prop -> acc + ofValue(prop.value) }

    /**
     * Token names referenced anywhere in the subtree rooted at [root].
     */
    public fun tokensInSubtree(root: MtNode): Set<String> {
        val result = mutableSetOf<String>()

        fun walk(node: MtNode) {
            result.addAll(ofNode(node).tokenNames)
            node.children.forEach { walk(it) }
        }
        walk(root)
        return result
    }

    /**
     * Binding paths referenced anywhere in the subtree rooted at [root].
     */
    public fun bindingsInSubtree(root: MtNode): Set<String> {
        val result = mutableSetOf<String>()

        fun walk(node: MtNode) {
            result.addAll(ofNode(node).bindingPaths)
            node.children.forEach { walk(it) }
        }
        walk(root)
        return result
    }

    /**
     * Component names instantiated anywhere in the subtree rooted at [root].
     */
    public fun componentNamesInSubtree(root: MtNode): Set<String> {
        val result = mutableSetOf<String>()

        fun walk(node: MtNode) {
            if (node.kind == "ComponentInstance") {
                val name = node.textProp("component")
                if (name.isNotEmpty()) result.add(name)
            }
            node.children.forEach { walk(it) }
        }
        walk(root)
        return result
    }

    /**
     * Routes targeted by navigation properties in the subtree.
     *
     * A route target is read from `route`, `onClick` values of the form
     * `navigate:/path`, and `targetRoute`, covering the conventions the
     * backends already emit.
     */
    public fun routesInSubtree(root: MtNode): Set<String> {
        val result = mutableSetOf<String>()

        fun walk(node: MtNode) {
            for (prop in node.props) {
                val text = (prop.value as? MtValue.Text)?.value ?: continue
                when (prop.name) {
                    "route", "targetRoute" -> {
                        if (text.isNotEmpty()) result.add(text)
                    }

                    "onClick" -> {
                        if (text.startsWith("navigate:")) {
                            result.add(text.removePrefix("navigate:"))
                        }
                    }
                }
            }
            node.children.forEach { walk(it) }
        }
        walk(root)
        return result
    }

    /**
     * Resource names referenced through `src`, `icon` and `resource` props.
     */
    public fun resourcesInSubtree(root: MtNode): Set<String> {
        val result = mutableSetOf<String>()

        fun walk(node: MtNode) {
            for (name in listOf("src", "icon", "resource")) {
                val text = node.textProp(name)
                if (text.isNotEmpty()) result.add(text)
            }
            node.children.forEach { walk(it) }
        }
        walk(root)
        return result
    }

    /**
     * Root segment of a dotted binding path, the state field it reads.
     */
    public fun bindingRoot(path: String): String = path.substringBefore('.').substringBefore('[')
}

/**
 * Precomputed index over a whole document for static analysis.
 *
 * Building the index once and sharing it keeps every analyzer linear in the
 * document size instead of each one re-walking trees and rebuilding parent
 * maps.
 */
public class DeepIrIndex private constructor(
    /**
     * The indexed document.
     */
    public val document: MtDocument,
    /**
     * Every node occurrence, screens first then components, preorder.
     */
    public val entries: List<DeepNodeEntry>,
) {
    private val byOwnerAndId: Map<String, DeepNodeEntry> =
        entries.associateBy { it.ownerKey + "|" + it.node.id.value }

    private val childrenByOwnerAndId: Map<String, List<DeepNodeEntry>> =
        entries
            .filter { it.parentId != null }
            .groupBy { it.ownerKey + "|" + it.parentId!!.value }

    private val subtreeSizes: Map<String, Int> = computeSubtreeSizes()

    private fun computeSubtreeSizes(): Map<String, Int> {
        val sizes = mutableMapOf<String, Int>()
        for (entry in entries.asReversed()) {
            val key = entry.ownerKey + "|" + entry.node.id.value
            var size = 1
            for (child in entry.node.children) {
                size += sizes[entry.ownerKey + "|" + child.id.value] ?: 1
            }
            sizes[key] = size
        }
        return sizes
    }

    /**
     * Total node occurrences across screens and components.
     */
    public val nodeCount: Int get() = entries.size

    /**
     * Node occurrences inside screens only.
     */
    public val screenNodeCount: Int get() = entries.count { it.screenId != null }

    /**
     * Node occurrences inside component definitions only.
     */
    public val componentNodeCount: Int get() = entries.count { it.componentId != null }

    /**
     * Entry for [nodeId] within the given owner, or null.
     */
    public fun entry(
        ownerKey: String,
        nodeId: MtId,
    ): DeepNodeEntry? = byOwnerAndId[ownerKey + "|" + nodeId.value]

    /**
     * First entry with [nodeId] anywhere, screens before components.
     */
    public fun firstEntry(nodeId: MtId): DeepNodeEntry? = entries.firstOrNull { it.node.id == nodeId }

    /**
     * Every occurrence of [nodeId] across owners.
     */
    public fun occurrences(nodeId: MtId): List<DeepNodeEntry> = entries.filter { it.node.id == nodeId }

    /**
     * Entries belonging to one screen, preorder.
     */
    public fun entriesOfScreen(screenId: MtId): List<DeepNodeEntry> = entries.filter { it.screenId == screenId }

    /**
     * Entries belonging to one component definition, preorder.
     */
    public fun entriesOfComponent(componentId: MtId): List<DeepNodeEntry> =
        entries.filter { it.componentId == componentId }

    /**
     * Direct child entries of [entry], in document order.
     */
    public fun childrenOf(entry: DeepNodeEntry): List<DeepNodeEntry> =
        childrenByOwnerAndId[entry.ownerKey + "|" + entry.node.id.value] ?: emptyList()

    /**
     * Parent entry of [entry], or null at a tree root.
     */
    public fun parentOf(entry: DeepNodeEntry): DeepNodeEntry? = entry.parentId?.let { this.entry(entry.ownerKey, it) }

    /**
     * Ancestor entries from the tree root down to the parent of [entry].
     */
    public fun ancestorsOf(entry: DeepNodeEntry): List<DeepNodeEntry> {
        val result = mutableListOf<DeepNodeEntry>()
        var current = parentOf(entry)
        while (current != null) {
            result.add(current)
            current = parentOf(current)
        }
        return result.asReversed()
    }

    /**
     * Descendant entries of [entry], preorder, excluding the entry itself.
     */
    public fun descendantsOf(entry: DeepNodeEntry): List<DeepNodeEntry> {
        val prefix = entry.idPath + "/"
        return entries.filter {
            it.ownerKey == entry.ownerKey && it.idPath.startsWith(prefix)
        }
    }

    /**
     * Sibling entries of [entry] including itself, in document order.
     */
    public fun siblingsOf(entry: DeepNodeEntry): List<DeepNodeEntry> {
        val parent = parentOf(entry) ?: return listOf(entry)
        return childrenOf(parent)
    }

    /**
     * Number of nodes in the subtree rooted at [entry], including itself.
     */
    public fun subtreeSize(entry: DeepNodeEntry): Int = subtreeSizes[entry.ownerKey + "|" + entry.node.id.value] ?: 1

    /**
     * Deepest depth reached anywhere in the document; roots are depth zero.
     */
    public fun maxDepth(): Int = entries.maxOfOrNull { it.depth } ?: 0

    /**
     * Deepest depth reached inside one screen.
     */
    public fun maxDepthOfScreen(screenId: MtId): Int = entriesOfScreen(screenId).maxOfOrNull { it.depth } ?: 0

    /**
     * Count of nodes per kind, most frequent first.
     */
    public fun kindHistogram(): List<Pair<String, Int>> =
        entries
            .groupingBy { it.node.kind }
            .eachCount()
            .entries
            .map { it.key to it.value }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })

    /**
     * Count of nodes per kind inside one screen.
     */
    public fun kindHistogramOfScreen(screenId: MtId): Map<String, Int> =
        entriesOfScreen(screenId).groupingBy { it.node.kind }.eachCount()

    /**
     * Entries of one kind across the document.
     */
    public fun entriesOfKind(kind: String): List<DeepNodeEntry> = entries.filter { it.node.kind == kind }

    /**
     * Count of property assignments per property name, most frequent first.
     */
    public fun propHistogram(): List<Pair<String, Int>> {
        val counts = mutableMapOf<String, Int>()
        for (entry in entries) {
            for (prop in entry.node.props) {
                counts[prop.name] = (counts[prop.name] ?: 0) + 1
            }
        }
        return counts.entries
            .map { it.key to it.value }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
    }

    /**
     * Entries carrying a property named [name].
     */
    public fun entriesWithProp(name: String): List<DeepNodeEntry> = entries.filter { it.node.hasProp(name) }

    /**
     * Token names referenced by any node, excluding theme-internal aliases.
     */
    public fun referencedTokens(): Set<String> {
        val result = mutableSetOf<String>()
        for (entry in entries) {
            result.addAll(DeepReferences.ofNode(entry.node).tokenNames)
        }
        return result
    }

    /**
     * Entries referencing token [name] directly.
     */
    public fun entriesReferencingToken(name: String): List<DeepNodeEntry> =
        entries.filter { name in DeepReferences.ofNode(it.node).tokenNames }

    /**
     * Binding roots read by any node.
     */
    public fun referencedBindingRoots(): Set<String> {
        val result = mutableSetOf<String>()
        for (entry in entries) {
            for (path in DeepReferences.ofNode(entry.node).bindingPaths) {
                result.add(DeepReferences.bindingRoot(path))
            }
        }
        return result
    }

    /**
     * Component names instantiated anywhere in the document.
     */
    public fun instantiatedComponentNames(): Set<String> {
        val result = mutableSetOf<String>()
        for (screen in document.screens) {
            result.addAll(DeepReferences.componentNamesInSubtree(screen.root))
        }
        for (component in document.components) {
            result.addAll(DeepReferences.componentNamesInSubtree(component.root))
        }
        return result
    }

    /**
     * Routes targeted from anywhere in the document.
     */
    public fun targetedRoutes(): Set<String> {
        val result = mutableSetOf<String>()
        for (screen in document.screens) {
            result.addAll(DeepReferences.routesInSubtree(screen.root))
        }
        for (component in document.components) {
            result.addAll(DeepReferences.routesInSubtree(component.root))
        }
        return result
    }

    /**
     * Resource names referenced anywhere in the document.
     */
    public fun referencedResources(): Set<String> {
        val result = mutableSetOf<String>()
        for (screen in document.screens) {
            result.addAll(DeepReferences.resourcesInSubtree(screen.root))
        }
        for (component in document.components) {
            result.addAll(DeepReferences.resourcesInSubtree(component.root))
        }
        return result
    }

    /**
     * Screen whose route matches [route], if any.
     */
    public fun screenForRoute(route: String): MtScreen? = document.screenByRoute(route)

    /**
     * Duplicate node identifiers within a single owner tree.
     *
     * Duplicates across different screens are legal; duplicates inside one
     * tree break every id-addressed operation and are reported here.
     */
    public fun duplicateIdsWithinOwners(): Map<String, List<MtId>> {
        val result = mutableMapOf<String, List<MtId>>()
        val grouped = entries.groupBy { it.ownerKey }
        for ((owner, ownerEntries) in grouped) {
            val duplicates =
                ownerEntries
                    .groupingBy { it.node.id }
                    .eachCount()
                    .filter { it.value > 1 }
                    .keys
                    .toList()
            if (duplicates.isNotEmpty()) {
                result[owner] = duplicates
            }
        }
        return result
    }

    /**
     * Entries whose kind is not in the canonical catalog.
     */
    public fun unknownKindEntries(): List<DeepNodeEntry> = entries.filter { !DeepKindProfiles.isKnown(it.node.kind) }

    /**
     * Entries carrying a property name outside the semantics catalog.
     */
    public fun entriesWithUnknownProps(): List<Pair<DeepNodeEntry, String>> {
        val result = mutableListOf<Pair<DeepNodeEntry, String>>()
        for (entry in entries) {
            for (prop in entry.node.props) {
                if (!DeepPropSemantics.isKnown(prop.name)) {
                    result.add(entry to prop.name)
                }
            }
        }
        return result
    }

    /**
     * Largest subtrees in the document, descending by node count.
     */
    public fun largestSubtrees(limit: Int): List<Pair<DeepNodeEntry, Int>> =
        entries
            .map { it to subtreeSize(it) }
            .sortedWith(
                compareByDescending<Pair<DeepNodeEntry, Int>> { it.second }
                    .thenBy { it.first.path },
            ).take(max(0, limit))

    /**
     * Estimated relative rendering cost of one screen tree.
     */
    public fun screenCost(screenId: MtId): Int = entriesOfScreen(screenId).sumOf { it.profile.totalCost }

    /**
     * Estimated relative rendering cost of the whole document.
     */
    public fun documentCost(): Int = entries.sumOf { it.profile.totalCost }

    public companion object {
        /**
         * Builds the index for [document] in one preorder pass per tree.
         */
        public fun of(document: MtDocument): DeepIrIndex {
            val entries = mutableListOf<DeepNodeEntry>()
            for (screen in document.screens) {
                collect(screen.root, screen.id, null, null, 0, 0, emptyList(), emptyList(), entries)
            }
            for (component in document.components) {
                collect(component.root, null, component.id, null, 0, 0, emptyList(), emptyList(), entries)
            }
            return DeepIrIndex(document, entries)
        }

        /**
         * Builds an index over a single screen treated as a document.
         */
        public fun ofScreen(
            document: MtDocument,
            screen: MtScreen,
        ): DeepIrIndex {
            val entries = mutableListOf<DeepNodeEntry>()
            collect(screen.root, screen.id, null, null, 0, 0, emptyList(), emptyList(), entries)
            return DeepIrIndex(document, entries)
        }

        /**
         * Builds an index over a single component treated as a document.
         */
        public fun ofComponent(
            document: MtDocument,
            component: MtComponent,
        ): DeepIrIndex {
            val entries = mutableListOf<DeepNodeEntry>()
            collect(component.root, null, component.id, null, 0, 0, emptyList(), emptyList(), entries)
            return DeepIrIndex(document, entries)
        }

        private fun collect(
            node: MtNode,
            screenId: MtId?,
            componentId: MtId?,
            parentId: MtId?,
            depth: Int,
            indexInParent: Int,
            pathIds: List<MtId>,
            pathKinds: List<String>,
            out: MutableList<DeepNodeEntry>,
        ) {
            val ownIds = pathIds + node.id
            val ownKinds = pathKinds + node.kind
            out.add(
                DeepNodeEntry(
                    node = node,
                    screenId = screenId,
                    componentId = componentId,
                    parentId = parentId,
                    depth = depth,
                    indexInParent = indexInParent,
                    pathIds = ownIds,
                    pathKinds = ownKinds,
                ),
            )
            node.children.forEachIndexed { index, child ->
                collect(child, screenId, componentId, node.id, depth + 1, index, ownIds, ownKinds, out)
            }
        }
    }
}

/**
 * Pure tree transforms over [MtNode] shared by analyzers that propose fixes.
 */
public object DeepTreeTransforms {
    /**
     * Node with [nodeId] in the subtree, or null.
     */
    public fun find(
        root: MtNode,
        nodeId: MtId,
    ): MtNode? {
        if (root.id == nodeId) return root
        for (child in root.children) {
            val found = find(child, nodeId)
            if (found != null) return found
        }
        return null
    }

    /**
     * True when [nodeId] occurs in the subtree.
     */
    public fun contains(
        root: MtNode,
        nodeId: MtId,
    ): Boolean = find(root, nodeId) != null

    /**
     * Path of nodes from [root] down to [nodeId], empty when absent.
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
     * Copy of the tree with the node [nodeId] replaced by [replacement].
     */
    public fun replace(
        root: MtNode,
        nodeId: MtId,
        replacement: MtNode,
    ): MtNode {
        if (root.id == nodeId) return replacement
        return root.copy(children = root.children.map { replace(it, nodeId, replacement) })
    }

    /**
     * Copy of the tree with [transform] applied to the node [nodeId].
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
     * Copy of the tree with [transform] applied to every node, bottom-up.
     */
    public fun mapAll(
        root: MtNode,
        transform: (MtNode) -> MtNode,
    ): MtNode {
        val mappedChildren = root.children.map { mapAll(it, transform) }
        return transform(root.copy(children = mappedChildren))
    }

    /**
     * Copy of the tree with the subtree at [nodeId] removed.
     *
     * Removing the root returns the root unchanged; callers that need an
     * empty tree model it at the screen level instead.
     */
    public fun remove(
        root: MtNode,
        nodeId: MtId,
    ): MtNode {
        if (root.id == nodeId) return root
        return root.copy(
            children =
                root.children
                    .filterNot { it.id == nodeId }
                    .map { remove(it, nodeId) },
        )
    }

    /**
     * Copy of the tree with [child] inserted under [parentId] at [index],
     * clamped to the valid range.
     */
    public fun insert(
        root: MtNode,
        parentId: MtId,
        child: MtNode,
        index: Int,
    ): MtNode {
        if (root.id == parentId) {
            val clamped = index.coerceIn(0, root.children.size)
            val next = root.children.toMutableList()
            next.add(clamped, child)
            return root.copy(children = next)
        }
        return root.copy(children = root.children.map { insert(it, parentId, child, index) })
    }

    /**
     * All nodes in preorder.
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
     * All nodes in postorder.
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
     * Node count of the subtree including the root.
     */
    public fun size(root: MtNode): Int = 1 + root.children.sumOf { size(it) }

    /**
     * Height of the subtree; a leaf has height one.
     */
    public fun height(root: MtNode): Int = if (root.children.isEmpty()) 1 else 1 + root.children.maxOf { height(it) }

    /**
     * Leaf nodes of the subtree, in document order.
     */
    public fun leaves(root: MtNode): List<MtNode> = preorder(root).filter { it.children.isEmpty() }
}
