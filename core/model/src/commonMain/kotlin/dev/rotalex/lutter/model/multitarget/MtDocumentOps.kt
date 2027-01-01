package dev.rotalex.lutter.model.multitarget

/**
 * Statistics describing one document.
 */
public data class MtDocumentStats(
    val screenCount: Int,
    val componentCount: Int,
    val resourceCount: Int,
    val totalNodes: Int,
    val maxDepth: Int,
    val kindCounts: Map<String, Int>,
    val tokenCount: Int,
    val bindingCount: Int,
    val actionCount: Int,
) {
    /**
     * Average nodes per screen, zero when there are no screens.
     */
    val averageNodesPerScreen: Double
        get() = if (screenCount == 0) 0.0 else totalNodes.toDouble() / screenCount
}

/**
 * Document level queries and immutable editing operations.
 */
public object MtDocumentOps {
    /**
     * Every root in the document: screens first, then components.
     */
    public fun allRoots(document: MtDocument): List<MtNode> =
        document.screens.map { it.root } + document.components.map { it.root }

    /**
     * Every node in every screen and component.
     */
    public fun allNodes(document: MtDocument): List<MtNode> = allRoots(document).flatMap { MtTree.preorder(it) }

    /**
     * Finds a node anywhere in the document.
     */
    public fun findNode(
        document: MtDocument,
        id: MtId,
    ): MtNode? {
        for (root in allRoots(document)) {
            MtTree.find(root, id)?.let { return it }
        }
        return null
    }

    /**
     * Screen containing the node, if the node lives in a screen.
     */
    public fun screenOfNode(
        document: MtDocument,
        id: MtId,
    ): MtScreen? = document.screens.firstOrNull { MtTree.contains(it.root, id) }

    /**
     * Component containing the node, if the node lives in a component.
     */
    public fun componentOfNode(
        document: MtDocument,
        id: MtId,
    ): MtComponent? = document.components.firstOrNull { MtTree.contains(it.root, id) }

    /**
     * All node ids in the document.
     */
    public fun allNodeIds(document: MtDocument): Set<MtId> = allNodes(document).map { it.id }.toSet()

    /**
     * Node ids used more than once across the whole document.
     */
    public fun duplicateNodeIds(document: MtDocument): Set<MtId> {
        val seen = mutableSetOf<MtId>()
        val duplicates = mutableSetOf<MtId>()
        for (node in allNodes(document)) {
            if (!seen.add(node.id)) duplicates.add(node.id)
        }
        return duplicates
    }

    /**
     * Document statistics for reports and editor status bars.
     */
    public fun stats(document: MtDocument): MtDocumentStats {
        val nodes = allNodes(document)
        val kindCounts = LinkedHashMap<String, Int>()
        for (node in nodes) kindCounts[node.kind] = (kindCounts[node.kind] ?: 0) + 1
        val tokens = mutableSetOf<String>()
        val bindings = mutableSetOf<String>()
        var actions = 0
        for (node in nodes) {
            for (prop in node.props) {
                tokens.addAll(prop.value.tokenRefs())
                bindings.addAll(prop.value.bindingPaths())
            }
            if (node.textProp(MtProps.ON_CLICK).isNotEmpty()) actions++
        }
        return MtDocumentStats(
            screenCount = document.screens.size,
            componentCount = document.components.size,
            resourceCount = document.resources.size,
            totalNodes = nodes.size,
            maxDepth = allRoots(document).maxOfOrNull { MtTree.maxDepth(it) } ?: 0,
            kindCounts = kindCounts,
            tokenCount = tokens.size,
            bindingCount = bindings.size,
            actionCount = actions,
        )
    }

    /**
     * Adds or replaces a screen by id.
     */
    public fun upsertScreen(
        document: MtDocument,
        screen: MtScreen,
    ): MtDocument {
        val existing = document.screens.indexOfFirst { it.id == screen.id }
        val screens =
            if (existing >= 0) {
                document.screens.mapIndexed { index, old -> if (index == existing) screen else old }
            } else {
                document.screens + screen
            }
        return document.copy(screens = screens)
    }

    /**
     * Removes a screen by id.
     */
    public fun removeScreen(
        document: MtDocument,
        id: MtId,
    ): MtDocument = document.copy(screens = document.screens.filterNot { it.id == id })

    /**
     * Renames a screen.
     */
    public fun renameScreen(
        document: MtDocument,
        id: MtId,
        name: String,
    ): MtDocument =
        document.copy(
            screens =
                document.screens.map {
                    if (it.id == id) it.copy(name = name) else it
                },
        )

    /**
     * Changes the route of a screen.
     */
    public fun setScreenRoute(
        document: MtDocument,
        id: MtId,
        route: String,
    ): MtDocument =
        document.copy(
            screens =
                document.screens.map {
                    if (it.id == id) it.copy(route = route) else it
                },
        )

    /**
     * Moves a screen to a new position in the screen list.
     */
    public fun moveScreen(
        document: MtDocument,
        id: MtId,
        toIndex: Int,
    ): MtDocument {
        val screen = document.screen(id) ?: return document
        val rest = document.screens.filterNot { it.id == id }.toMutableList()
        rest.add(toIndex.coerceIn(0, rest.size), screen)
        return document.copy(screens = rest)
    }

    /**
     * Adds or replaces a component by id.
     */
    public fun upsertComponent(
        document: MtDocument,
        component: MtComponent,
    ): MtDocument {
        val existing = document.components.indexOfFirst { it.id == component.id }
        val components =
            if (existing >= 0) {
                document.components.mapIndexed { index, old -> if (index == existing) component else old }
            } else {
                document.components + component
            }
        return document.copy(components = components)
    }

    /**
     * Removes a component by id.
     */
    public fun removeComponent(
        document: MtDocument,
        id: MtId,
    ): MtDocument = document.copy(components = document.components.filterNot { it.id == id })

    /**
     * Adds or replaces a resource by id.
     */
    public fun upsertResource(
        document: MtDocument,
        resource: MtResource,
    ): MtDocument {
        val existing = document.resources.indexOfFirst { it.id == resource.id }
        val resources =
            if (existing >= 0) {
                document.resources.mapIndexed { index, old -> if (index == existing) resource else old }
            } else {
                document.resources + resource
            }
        return document.copy(resources = resources)
    }

    /**
     * Removes a resource by id.
     */
    public fun removeResource(
        document: MtDocument,
        id: MtId,
    ): MtDocument = document.copy(resources = document.resources.filterNot { it.id == id })

    /**
     * Transforms the root of one screen.
     */
    public fun mapScreenRoot(
        document: MtDocument,
        screenId: MtId,
        transform: (MtNode) -> MtNode,
    ): MtDocument =
        document.copy(
            screens =
                document.screens.map {
                    if (it.id == screenId) it.copy(root = transform(it.root)) else it
                },
        )

    /**
     * Transforms every root in the document.
     */
    public fun mapAllRoots(
        document: MtDocument,
        transform: (MtNode) -> MtNode,
    ): MtDocument =
        document.copy(
            screens = document.screens.map { it.copy(root = transform(it.root)) },
            components = document.components.map { it.copy(root = transform(it.root)) },
        )

    /**
     * Transforms the node with the id wherever it lives.
     */
    public fun updateNode(
        document: MtDocument,
        id: MtId,
        transform: (MtNode) -> MtNode,
    ): MtDocument = mapAllRoots(document) { root -> MtTree.update(root, id, transform) }

    /**
     * Removes the node with the id; screen and component roots are kept.
     */
    public fun removeNode(
        document: MtDocument,
        id: MtId,
    ): MtDocument =
        mapAllRoots(document) { root ->
            if (root.id == id) root else MtTree.remove(root, id) ?: root
        }

    /**
     * Routes declared by screens, in order.
     */
    public fun routes(document: MtDocument): List<String> = document.screens.map { it.route }.filter { it.isNotEmpty() }

    /**
     * Component names instantiated anywhere in the document.
     */
    public fun instantiatedComponents(document: MtDocument): Set<String> =
        allNodes(document)
            .filter { it.kind == MtNodeKinds.COMPONENT_INSTANCE }
            .map { it.textProp("component") }
            .filter { it.isNotEmpty() }
            .toSet()

    /**
     * Declared components never instantiated.
     */
    public fun unusedComponents(document: MtDocument): List<MtComponent> {
        val used = instantiatedComponents(document)
        return document.components.filter { it.name !in used }
    }

    /**
     * Resource names referenced by src props.
     */
    public fun referencedResources(document: MtDocument): Set<String> =
        allNodes(document).map { it.textProp(MtProps.SRC) }.filter { it.isNotEmpty() }.toSet()

    /**
     * Declared resources never referenced by name or value.
     */
    public fun unusedResources(document: MtDocument): List<MtResource> {
        val referenced = referencedResources(document)
        return document.resources.filter { it.name !in referenced && it.value !in referenced }
    }

    /**
     * Every action name referenced by onClick props.
     */
    public fun actions(document: MtDocument): Set<String> =
        allNodes(document)
            .map { it.textProp(MtProps.ON_CLICK) }
            .filter { it.isNotEmpty() }
            .toSet()

    /**
     * Every binding path referenced in the document.
     */
    public fun bindings(document: MtDocument): Set<String> =
        allNodes(document).flatMap { node -> node.props.flatMap { it.value.bindingPaths() } }.toSet()

    /**
     * Every theme token referenced in the document.
     */
    public fun tokenRefs(document: MtDocument): Set<String> =
        allNodes(document).flatMap { node -> node.props.flatMap { it.value.tokenRefs() } }.toSet()
}
