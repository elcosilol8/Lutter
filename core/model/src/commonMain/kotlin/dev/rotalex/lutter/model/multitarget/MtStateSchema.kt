package dev.rotalex.lutter.model.multitarget

/**
 * Inferred shape of the runtime state a document binds against.
 */
public data class MtStateField(
    val path: String,
    val inferredType: String,
    val usedBy: List<MtId>,
    val writtenByActions: Boolean,
)

/**
 * Infers state fields, types and sample data from bindings and actions.
 * Editors use this to scaffold view models; runtimes use it to seed state.
 */
public object MtStateSchema {
    /**
     * Infers every state field referenced by the document.
     */
    public fun infer(document: MtDocument): List<MtStateField> {
        val usage = LinkedHashMap<String, MutableList<MtId>>()
        val types = LinkedHashMap<String, String>()
        for (node in MtDocumentOps.allNodes(document)) {
            for (prop in node.props) {
                for (path in prop.value.bindingPaths()) {
                    usage.getOrPut(path) { mutableListOf() }.add(node.id)
                    val inferred = inferType(node, prop.name)
                    val existing = types[path]
                    if (existing == null || existing == "any") {
                        types[path] = inferred
                    }
                }
            }
            if (node.kind == MtNodeKinds.REPEAT) {
                val items = node.textProp("items")
                if (items.isNotBlank()) {
                    usage.getOrPut(items) { mutableListOf() }.add(node.id)
                    types[items] = "list"
                }
            }
            if (node.kind == MtNodeKinds.CONDITIONAL) {
                val condition = node.textProp("condition")
                val expr = MtExpressions.parseOrNull(condition)
                if (expr != null) {
                    for (path in MtExpressions.references(expr)) {
                        usage.getOrPut(path) { mutableListOf() }.add(node.id)
                        if (path !in types) types[path] = "any"
                    }
                }
            }
        }
        val mutated = MtActions.mutatedPaths(document)
        return usage.entries.sortedBy { it.key }.map { (path, users) ->
            MtStateField(
                path = path,
                inferredType = types[path] ?: "any",
                usedBy = users.distinct(),
                writtenByActions = path in mutated,
            )
        }
    }

    private fun inferType(
        node: MtNode,
        propName: String,
    ): String {
        if (propName == "value" || propName == "checked") {
            when (node.kind) {
                MtNodeKinds.SWITCH, MtNodeKinds.CHECKBOX -> return "bool"
                MtNodeKinds.SLIDER, MtNodeKinds.PROGRESS -> return "number"
                MtNodeKinds.TEXT_FIELD -> return "text"
            }
        }
        val spec = MtPropCatalog.spec(propName)
        if (spec != null) return spec.valueType
        return when (node.kind) {
            MtNodeKinds.SWITCH, MtNodeKinds.CHECKBOX -> "bool"
            MtNodeKinds.SLIDER, MtNodeKinds.PROGRESS -> "number"
            MtNodeKinds.TEXT_FIELD -> "text"
            else -> "any"
        }
    }

    /**
     * Builds a sample state context with plausible values per field.
     */
    public fun sampleContext(document: MtDocument): Map<String, MtValue> {
        var context: Map<String, MtValue> = emptyMap()
        for (field in infer(document)) {
            context = MtBindings.assign(context, field.path, sampleValue(field))
        }
        return context
    }

    private fun sampleValue(field: MtStateField): MtValue =
        when (field.inferredType) {
            "bool" -> {
                MtValue.Bool(false)
            }

            "number" -> {
                MtValue.Number(0.0)
            }

            "color" -> {
                MtValue.Color(MtColors.BLACK)
            }

            "list" -> {
                MtValue.ListValue(
                    listOf(
                        MtValue.MapValue(mapOf("name" to MtValue.Text("Item 1"))),
                        MtValue.MapValue(mapOf("name" to MtValue.Text("Item 2"))),
                    ),
                )
            }

            "text" -> {
                MtValue.Text(sampleText(field.path))
            }

            else -> {
                MtValue.Text("")
            }
        }

    private fun sampleText(path: String): String {
        val leaf = path.substringAfterLast('.').lowercase()
        return when {
            "email" in leaf -> "you@example.com"
            "name" in leaf -> "Ana"
            "title" in leaf -> "Title"
            "password" in leaf -> ""
            "query" in leaf || "search" in leaf -> ""
            else -> ""
        }
    }

    /**
     * Kotlin data class sketch for the inferred top level state.
     */
    public fun kotlinSketch(
        document: MtDocument,
        className: String = "ScreenState",
    ): String {
        val fields = infer(document)
        val roots = fields.mapNotNull { MtBindings.rootOf(it.path) }.distinct()
        val builder = StringBuilder()
        builder.append("data class ").append(className).append("(\n")
        roots.forEachIndexed { index, root ->
            val rootFields = fields.filter { MtBindings.rootOf(it.path) == root }
            val type =
                if (rootFields.size == 1 && rootFields[0].path == root) {
                    kotlinType(rootFields[0].inferredType)
                } else {
                    MtIds.pascalCase(root) + "State"
                }
            builder
                .append("    val ")
                .append(MtIds.camelCase(root))
                .append(": ")
                .append(type)
            if (index < roots.size - 1) builder.append(',')
            builder.append('\n')
        }
        builder.append(")\n")
        return builder.toString()
    }

    private fun kotlinType(inferred: String): String =
        when (inferred) {
            "text" -> "String"
            "number" -> "Double"
            "bool" -> "Boolean"
            "list" -> "List<Any>"
            "map" -> "Map<String, " + "Any>"
            "color" -> "Long"
            else -> "Any?"
        }

    /**
     * Fields read but never written by any action.
     */
    public fun readOnlyFields(document: MtDocument): List<MtStateField> =
        infer(document).filter { !it.writtenByActions }

    /**
     * Fields written by actions but never read through bindings.
     */
    public fun writeOnlyPaths(document: MtDocument): Set<String> {
        val read = infer(document).map { it.path }.toSet()
        return MtActions.mutatedPaths(document) - read
    }
}

/**
 * Navigation graph analysis over screens and actions.
 */
public object MtNavigation {
    /**
     * One navigation edge between screens.
     */
    public data class Edge(
        val fromRoute: String,
        val toRoute: String,
        val nodeId: MtId,
    )

    /**
     * All navigation edges declared in the document.
     */
    public fun edges(document: MtDocument): List<Edge> {
        val result = mutableListOf<Edge>()
        for (screen in document.screens) {
            for (node in MtTree.preorder(screen.root)) {
                val action = MtActions.parse(node.textProp(MtProps.ON_CLICK))
                if (action != null && action.isNavigation) {
                    result.add(
                        Edge(
                            fromRoute = MtNormalization.normalizeRoute(screen.route),
                            toRoute = MtNormalization.normalizeRoute(action.argument),
                            nodeId = node.id,
                        ),
                    )
                }
                val route = node.textProp(MtProps.ROUTE)
                if (route.isNotBlank()) {
                    result.add(
                        Edge(
                            fromRoute = MtNormalization.normalizeRoute(screen.route),
                            toRoute = MtNormalization.normalizeRoute(route),
                            nodeId = node.id,
                        ),
                    )
                }
            }
        }
        return result
    }

    /**
     * Routes reachable from the entry route following edges.
     */
    public fun reachableRoutes(
        document: MtDocument,
        entryRoute: String = "/",
    ): Set<String> {
        val graph = edges(document).groupBy { it.fromRoute }
        val visited = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        queue.add(MtNormalization.normalizeRoute(entryRoute))
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (!visited.add(current)) continue
            for (edge in graph[current].orEmpty()) queue.add(edge.toRoute)
        }
        return visited
    }

    /**
     * Screens not reachable from the entry route.
     */
    public fun unreachableScreens(
        document: MtDocument,
        entryRoute: String = "/",
    ): List<MtScreen> {
        val reachable = reachableRoutes(document, entryRoute)
        return document.screens.filter { screen ->
            val route = MtNormalization.normalizeRoute(screen.route)
            route.isNotEmpty() && route !in reachable
        }
    }

    /**
     * Edges pointing at routes with no screen.
     */
    public fun danglingEdges(document: MtDocument): List<Edge> {
        val routes =
            document.screens
                .map { MtNormalization.normalizeRoute(it.route) }
                .toSet()
        return edges(document).filter { it.toRoute !in routes }
    }

    /**
     * Shortest route path between two routes, empty when unreachable.
     */
    public fun shortestPath(
        document: MtDocument,
        from: String,
        to: String,
    ): List<String> {
        val start = MtNormalization.normalizeRoute(from)
        val goal = MtNormalization.normalizeRoute(to)
        if (start == goal) return listOf(start)
        val graph = edges(document).groupBy { it.fromRoute }
        val previous = mutableMapOf<String, String>()
        val queue = ArrayDeque<String>()
        queue.add(start)
        previous[start] = start
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in graph[current].orEmpty()) {
                if (edge.toRoute !in previous) {
                    previous[edge.toRoute] = current
                    if (edge.toRoute == goal) {
                        val path = mutableListOf(goal)
                        var step = goal
                        while (step != start) {
                            step = previous.getValue(step)
                            path.add(0, step)
                        }
                        return path
                    }
                    queue.add(edge.toRoute)
                }
            }
        }
        return emptyList()
    }
}
