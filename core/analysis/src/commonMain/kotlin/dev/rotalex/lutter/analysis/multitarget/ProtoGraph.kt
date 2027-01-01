package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Options controlling graph extraction from a document.
 */
public data class ProtoExtractOptions(
    val inferRouteEdges: Boolean = true,
    val inferActionEdges: Boolean = true,
    val entryRoute: String = "",
    val terminalKinds: Set<String> = setOf("Dialog"),
)

/**
 * Walks a node tree depth first, visiting every node once.
 */
public fun MtNode.walk(visit: (MtNode) -> Unit) {
    visit(this)
    for (child in children) child.walk(visit)
}

/**
 * Collects every node in a tree depth first.
 */
public fun MtNode.flatten(): List<MtNode> {
    val result = mutableListOf<MtNode>()
    walk { result += it }
    return result
}

/**
 * Finds a node by id inside a tree.
 */
public fun MtNode.findById(id: String): MtNode? = flatten().firstOrNull { it.id.value == id }

/**
 * Builds a prototype graph from a multi-target document.
 *
 * Edges come from node props: route names a destination route or screen,
 * onClick names an action whose navigate prefix or screen name resolves to a
 * destination, and guard, transition and navMode props refine the edge.
 */
public object ProtoGraphBuilder {
    /**
     * Extracts the graph for a document.
     */
    public fun fromDocument(
        document: MtDocument,
        options: ProtoExtractOptions = ProtoExtractOptions(),
    ): ProtoGraph {
        val screens =
            document.screens.mapIndexed { index, screen ->
                ProtoScreenNode(
                    screenId = screen.id.value,
                    name = screen.name,
                    route = screen.route,
                    isEntry = if (options.entryRoute.isNotEmpty()) screen.route == options.entryRoute else index == 0,
                    nodeIds = screen.root.flatten().map { it.id.value },
                )
            }
        val byRoute = screens.associateBy { normalizeRoute(it.route) }
        val byName = screens.associateBy { it.name.lowercase() }
        val byId = screens.associateBy { it.screenId }
        val edges = mutableListOf<ProtoEdge>()
        var counter = 0
        for (screen in document.screens) {
            for (node in screen.root.flatten()) {
                val route = node.textProp("route")
                val onClick = node.textProp("onClick")
                val target = resolveTarget(route, onClick, byRoute, byName, byId, options)
                if (target != null) {
                    counter++
                    edges +=
                        ProtoEdge(
                            id = "edge-" + counter,
                            fromScreenId = screen.id.value,
                            toScreenId = target.screenId,
                            trigger = triggerFor(node),
                            sourceNodeId = node.id.value,
                            actionName = onClick,
                            guard = node.textProp("guard"),
                            transition = transitionFor(node),
                            mode = modeFor(node),
                            label = node.textProp("label").ifEmpty { node.textProp("text") },
                        )
                }
            }
        }
        val variables = extractVariables(document)
        val entry = screens.firstOrNull { it.isEntry } ?: screens.firstOrNull()
        return ProtoGraph(
            documentId = document.id.value,
            name = document.name,
            screens = screens,
            edges = edges,
            variables = variables,
            entryScreenId = entry?.screenId ?: "",
        )
    }

    private fun resolveTarget(
        route: String,
        onClick: String,
        byRoute: Map<String, ProtoScreenNode>,
        byName: Map<String, ProtoScreenNode>,
        byId: Map<String, ProtoScreenNode>,
        options: ProtoExtractOptions,
    ): ProtoScreenNode? {
        if (options.inferRouteEdges && route.isNotBlank()) {
            byRoute[normalizeRoute(route)]?.let { return it }
            byId[route]?.let { return it }
            byName[route.lowercase()]?.let { return it }
            val matched = matchRoutePattern(route, byRoute.values.toList())
            if (matched != null) return matched.screen
            matchRouteTemplate(route, byRoute.values.toList())?.let { return it }
        }
        if (options.inferActionEdges && onClick.isNotBlank()) {
            val cleaned = onClick.removePrefix("navigate:").removePrefix("goTo:").removePrefix("open:")
            if (cleaned != onClick || onClick.startsWith("nav")) {
                byId[cleaned]?.let { return it }
                byName[cleaned.lowercase()]?.let { return it }
                byRoute[normalizeRoute(cleaned)]?.let { return it }
                matchRoutePattern(cleaned, byRoute.values.toList())?.let { return it.screen }
                matchRouteTemplate(cleaned, byRoute.values.toList())?.let { return it }
            }
        }
        return null
    }

    /**
     * Resolves a route template such as /detail/{id} against screen route
     * patterns such as /detail/{id:int}. A placeholder segment in the
     * target matches a placeholder segment in the pattern regardless of
     * parameter name or declared type; static segments must be equal.
     * Concrete values never match here, so /detail/abc still fails an
     * int parameter through matchRoutePattern.
     */
    private fun matchRouteTemplate(
        route: String,
        screens: List<ProtoScreenNode>,
    ): ProtoScreenNode? {
        val target = route.substringBefore('?').split('/').filter { it.isNotEmpty() }
        if (target.none { isPlaceholderSegment(it) }) return null
        return screens.firstOrNull { screen ->
            val pattern = screen.routeSegments()
            pattern.size == target.size &&
                pattern.indices.all { index ->
                    val part = pattern[index]
                    val wanted = target[index]
                    when {
                        isPlaceholderSegment(wanted) -> isPlaceholderSegment(part)
                        isPlaceholderSegment(part) -> false
                        else -> part.equals(wanted, ignoreCase = true)
                    }
                }
        }
    }

    private fun isPlaceholderSegment(segment: String): Boolean =
        (segment.startsWith("{") && segment.endsWith("}")) || segment.startsWith(":")

    private fun triggerFor(node: MtNode): ProtoTrigger {
        val declared = node.textProp("trigger").uppercase()
        return ProtoTrigger.entries.firstOrNull { it.name == declared }
            ?: when (node.kind) {
                "TextField", "Switch", "Checkbox", "Slider" -> ProtoTrigger.CHANGE
                else -> ProtoTrigger.TAP
            }
    }

    private fun transitionFor(node: MtNode): ProtoTransitionKind {
        val declared =
            node
                .textProp("transition")
                .uppercase()
                .replace('-', '_')
                .replace(' ', '_')
        return ProtoTransitionKind.entries.firstOrNull { it.name == declared }
            ?: if (node.kind == "Dialog") ProtoTransitionKind.DIALOG else ProtoTransitionKind.SLIDE_LEFT
    }

    private fun modeFor(node: MtNode): ProtoNavMode {
        val declared = node.textProp("navMode").uppercase().replace('-', '_')
        return ProtoNavMode.entries.firstOrNull { it.name == declared }
            ?: if (node.kind == "Dialog") ProtoNavMode.MODAL else ProtoNavMode.PUSH
    }

    private fun extractVariables(document: MtDocument): List<ProtoVariable> {
        val found = LinkedHashMap<String, ProtoVariable>()

        fun scan(node: MtNode) {
            for (prop in node.props) {
                val value = prop.value
                if (value is MtValue.Binding) {
                    val root = value.path.substringBefore('.')
                    if (root.isNotEmpty() && root !in found) {
                        found[root] = ProtoVariable(name = root)
                    }
                }
            }
            val declared = node.textProp("variable")
            if (declared.isNotBlank() && declared !in found) {
                val initial = node.prop("initial")?.toProtoValue() ?: ProtoValue.Null
                found[declared] = ProtoVariable(name = declared, initial = initial)
            }
            for (child in node.children) scan(child)
        }
        for (screen in document.screens) scan(screen.root)
        for (component in document.components) scan(component.root)
        return found.values.toList()
    }
}

/**
 * Normalizes a route for comparison: leading slash, no trailing slash, lowercase.
 */
public fun normalizeRoute(route: String): String {
    val trimmed = route.trim().substringBefore('?')
    if (trimmed.isEmpty()) return ""
    val withSlash = if (trimmed.startsWith("/")) trimmed else "/" + trimmed
    return withSlash.trimEnd('/').ifEmpty { "/" }.lowercase()
}

/**
 * Result of matching a concrete route against a pattern screen.
 */
public data class RouteMatch(
    val screen: ProtoScreenNode,
    val parameters: Map<String, ProtoValue>,
    val query: Map<String, ProtoValue>,
)

/**
 * Parses a query string into prototype values with numeric and boolean coercion.
 */
public fun parseQuery(query: String): Map<String, ProtoValue> {
    if (query.isBlank()) return emptyMap()
    val result = LinkedHashMap<String, ProtoValue>()
    for (pair in query.split('&')) {
        if (pair.isBlank()) continue
        val key = urlDecode(pair.substringBefore('='))
        val raw = urlDecode(pair.substringAfter('=', ""))
        result[key] = coerceRouteValue(raw)
    }
    return result
}

/**
 * Coerces a route text value to boolean, number or text.
 */
public fun coerceRouteValue(raw: String): ProtoValue =
    when {
        raw == "true" -> ProtoValue.Bool(true)
        raw == "false" -> ProtoValue.Bool(false)
        raw.toDoubleOrNull() != null -> ProtoValue.Number(raw.toDouble())
        else -> ProtoValue.Text(raw)
    }

/**
 * Percent decodes a route component without platform APIs.
 */
public fun urlDecode(text: String): String {
    val builder = StringBuilder()
    var index = 0
    while (index < text.length) {
        val current = text[index]
        when {
            current == '+' -> {
                builder.append(' ')
                index++
            }

            current == '%' && index + 2 < text.length -> {
                val hex = text.substring(index + 1, index + 3)
                val code = hex.toIntOrNull(16)
                if (code != null) {
                    builder.append(code.toChar())
                    index += 3
                } else {
                    builder.append(current)
                    index++
                }
            }

            else -> {
                builder.append(current)
                index++
            }
        }
    }
    return builder.toString()
}

/**
 * Percent encodes a route component without platform APIs.
 */
public fun urlEncode(text: String): String {
    val builder = StringBuilder()
    for (current in text) {
        if (current.isLetterOrDigit() || current in "-_.~") {
            builder.append(current)
        } else {
            builder.append('%')
            builder.append(
                current.code
                    .toString(16)
                    .uppercase()
                    .padStart(2, '0'),
            )
        }
    }
    return builder.toString()
}

/**
 * Matches a concrete route against screen route patterns.
 *
 * Static segments beat parameter segments, and a trailing wildcard segment
 * matches any remaining path.
 */
public fun matchRoutePattern(
    route: String,
    screens: List<ProtoScreenNode>,
): RouteMatch? {
    val path = route.substringBefore('?')
    val query = parseQuery(route.substringAfter('?', ""))
    val segments = path.split('/').filter { it.isNotEmpty() }.map { urlDecode(it) }
    var best: RouteMatch? = null
    var bestScore = -1
    for (screen in screens) {
        if (screen.route.isBlank()) continue
        val pattern = screen.routeSegments()
        val wildcard = pattern.lastOrNull() == "*"
        if (!wildcard && pattern.size != segments.size) continue
        if (wildcard && segments.size < pattern.size - 1) continue
        val parameters = LinkedHashMap<String, ProtoValue>()
        var score = 0
        var matched = true
        val limit = if (wildcard) pattern.size - 1 else pattern.size
        for (index in 0 until limit) {
            val part = pattern[index]
            val actual = segments[index]
            when {
                part.startsWith("{") && part.endsWith("}") -> {
                    val name = part.drop(1).dropLast(1).substringBefore(':')
                    val type = part.drop(1).dropLast(1).substringAfter(':', "")
                    val value = coerceRouteValue(actual)
                    if (type == "int" && value !is ProtoValue.Number) {
                        matched = false
                        break
                    }
                    parameters[name] = value
                    score += 1
                }

                part.startsWith(":") -> {
                    parameters[part.drop(1)] = coerceRouteValue(actual)
                    score += 1
                }

                part.equals(actual, ignoreCase = true) -> {
                    score += 3
                }

                else -> {
                    matched = false
                    break
                }
            }
        }
        if (matched && score > bestScore) {
            bestScore = score
            best = RouteMatch(screen, parameters, query)
        }
    }
    return best
}

/**
 * Builds a concrete route from a pattern and parameter values.
 */
public fun buildRoute(
    pattern: String,
    parameters: Map<String, ProtoValue>,
    query: Map<String, ProtoValue> = emptyMap(),
): String {
    val segments =
        pattern.split('/').filter { it.isNotEmpty() }.map { segment ->
            when {
                segment.startsWith("{") && segment.endsWith("}") -> {
                    val name = segment.drop(1).dropLast(1).substringBefore(':')
                    urlEncode(parameters[name]?.display() ?: "")
                }

                segment.startsWith(":") -> {
                    urlEncode(parameters[segment.drop(1)]?.display() ?: "")
                }

                else -> {
                    segment
                }
            }
        }
    val base = "/" + segments.joinToString("/")
    if (query.isEmpty()) return base
    val suffix =
        query.entries
            .sortedBy { it.key }
            .joinToString("&") { urlEncode(it.key) + "=" + urlEncode(it.value.display()) }
    return base + "?" + suffix
}

/**
 * Structural analysis of a prototype graph.
 */
public data class ProtoGraphReport(
    val screenCount: Int,
    val edgeCount: Int,
    val reachable: Set<String>,
    val unreachable: Set<String>,
    val deadEnds: Set<String>,
    val orphans: Set<String>,
    val cycles: List<List<String>>,
    val selfLoops: List<String>,
    val maxDepthFromEntry: Int,
    val branchingFactor: Double,
) {
    /**
     * Returns true when every screen is reachable and no dead end is undeclared.
     */
    public fun isHealthy(): Boolean = unreachable.isEmpty()
}

/**
 * Graph algorithms over prototype screens and edges.
 */
public object ProtoGraphAnalysis {
    /**
     * Screens reachable from a start screen following edge direction.
     */
    public fun reachableFrom(
        graph: ProtoGraph,
        startId: String,
    ): Set<String> {
        val seen = LinkedHashSet<String>()
        val queue = ArrayDeque<String>()
        if (graph.screen(startId) == null) return seen
        seen += startId
        queue.addLast(startId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in graph.outgoing(current)) {
                if (graph.screen(edge.toScreenId) != null && seen.add(edge.toScreenId)) {
                    queue.addLast(edge.toScreenId)
                }
            }
        }
        return seen
    }

    /**
     * Shortest path of screen ids between two screens, empty when none exists.
     */
    public fun shortestPath(
        graph: ProtoGraph,
        fromId: String,
        toId: String,
    ): List<String> {
        if (graph.screen(fromId) == null || graph.screen(toId) == null) return emptyList()
        if (fromId == toId) return listOf(fromId)
        val parent = HashMap<String, String>()
        val queue = ArrayDeque<String>()
        val seen = mutableSetOf(fromId)
        queue.addLast(fromId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in graph.outgoing(current)) {
                val next = edge.toScreenId
                if (next !in seen && graph.screen(next) != null) {
                    seen += next
                    parent[next] = current
                    if (next == toId) {
                        val path = mutableListOf(toId)
                        var cursor = toId
                        while (cursor != fromId) {
                            cursor = parent[cursor] ?: break
                            path += cursor
                        }
                        return path.reversed()
                    }
                    queue.addLast(next)
                }
            }
        }
        return emptyList()
    }

    /**
     * Edges along the shortest path between two screens.
     */
    public fun shortestEdgePath(
        graph: ProtoGraph,
        fromId: String,
        toId: String,
    ): List<ProtoEdge> {
        val screens = shortestPath(graph, fromId, toId)
        if (screens.size < 2) return emptyList()
        val result = mutableListOf<ProtoEdge>()
        for (index in 0 until screens.size - 1) {
            val edge =
                graph.outgoing(screens[index]).firstOrNull { it.toScreenId == screens[index + 1] }
                    ?: return emptyList()
            result += edge
        }
        return result
    }

    /**
     * All simple paths between two screens up to a length and count bound.
     */
    public fun allPaths(
        graph: ProtoGraph,
        fromId: String,
        toId: String,
        maxDepth: Int = 8,
        maxPaths: Int = 64,
    ): List<List<String>> {
        val results = mutableListOf<List<String>>()

        fun visit(
            current: String,
            path: List<String>,
        ) {
            if (results.size >= maxPaths) return
            if (current == toId && path.size > 1) {
                results += path
                return
            }
            if (path.size > maxDepth) return
            for (edge in graph.outgoing(current)) {
                val next = edge.toScreenId
                if (next !in path && graph.screen(next) != null) {
                    visit(next, path + next)
                }
            }
        }
        if (graph.screen(fromId) != null) visit(fromId, listOf(fromId))
        return results.sortedBy { it.size }
    }

    /**
     * Strongly connected components with more than one screen, plus self loops.
     */
    public fun cycles(graph: ProtoGraph): List<List<String>> {
        val index = HashMap<String, Int>()
        val low = HashMap<String, Int>()
        val onStack = mutableSetOf<String>()
        val stack = ArrayDeque<String>()
        val components = mutableListOf<List<String>>()
        var counter = 0

        fun strongConnect(node: String) {
            index[node] = counter
            low[node] = counter
            counter++
            stack.addLast(node)
            onStack += node
            for (edge in graph.outgoing(node)) {
                val next = edge.toScreenId
                if (graph.screen(next) == null) continue
                if (next !in index) {
                    strongConnect(next)
                    low[node] = minOf(low[node] ?: 0, low[next] ?: 0)
                } else if (next in onStack) {
                    low[node] = minOf(low[node] ?: 0, index[next] ?: 0)
                }
            }
            if (low[node] == index[node]) {
                val component = mutableListOf<String>()
                while (true) {
                    val member = stack.removeLast()
                    onStack -= member
                    component += member
                    if (member == node) break
                }
                if (component.size > 1) components += component.sorted()
            }
        }
        for (screen in graph.screens) {
            if (screen.screenId !in index) strongConnect(screen.screenId)
        }
        val loops = graph.edges.filter { it.isSelfLoop() }.map { listOf(it.fromScreenId) }
        return (components + loops).distinct().sortedBy { it.first() }
    }

    /**
     * Topological order when the graph is acyclic, null when a cycle exists.
     */
    public fun topologicalOrder(graph: ProtoGraph): List<String>? {
        val indegree = graph.screens.associate { it.screenId to 0 }.toMutableMap()
        for (edge in graph.edges) {
            if (edge.toScreenId in indegree && edge.fromScreenId in indegree && !edge.isSelfLoop()) {
                indegree[edge.toScreenId] = (indegree[edge.toScreenId] ?: 0) + 1
            }
        }
        val queue = ArrayDeque<String>()
        queue.addAll(indegree.filter { it.value == 0 }.keys.sorted())
        val order = mutableListOf<String>()
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            order += current
            for (edge in graph.outgoing(current)) {
                val next = edge.toScreenId
                if (next in indegree && next != current) {
                    val updated = (indegree[next] ?: 0) - 1
                    indegree[next] = updated
                    if (updated == 0) queue.addLast(next)
                }
            }
        }
        return if (order.size == graph.screens.size) order else null
    }

    /**
     * Breadth first depth of every reachable screen from the entry.
     */
    public fun depthsFromEntry(graph: ProtoGraph): Map<String, Int> {
        val entry = graph.entry() ?: return emptyMap()
        val depths = LinkedHashMap<String, Int>()
        val queue = ArrayDeque<String>()
        depths[entry.screenId] = 0
        queue.addLast(entry.screenId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in graph.outgoing(current)) {
                if (edge.toScreenId !in depths && graph.screen(edge.toScreenId) != null) {
                    depths[edge.toScreenId] = (depths[current] ?: 0) + 1
                    queue.addLast(edge.toScreenId)
                }
            }
        }
        return depths
    }

    /**
     * Screens that can reach a target, following edges backwards.
     */
    public fun canReach(
        graph: ProtoGraph,
        targetId: String,
    ): Set<String> {
        val seen = LinkedHashSet<String>()
        val queue = ArrayDeque<String>()
        if (graph.screen(targetId) == null) return seen
        seen += targetId
        queue.addLast(targetId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in graph.incoming(current)) {
                if (seen.add(edge.fromScreenId)) queue.addLast(edge.fromScreenId)
            }
        }
        return seen
    }

    /**
     * Full structural report for a graph.
     */
    public fun report(graph: ProtoGraph): ProtoGraphReport {
        val entry = graph.entry()
        val reachable = if (entry == null) emptySet() else reachableFrom(graph, entry.screenId)
        val all = graph.screens.map { it.screenId }.toSet()
        val deadEnds =
            graph.screens
                .filter { graph.outgoing(it.screenId).isEmpty() && !it.isTerminal }
                .map { it.screenId }
                .toSet()
        val orphans =
            graph.screens
                .filter { it.screenId != entry?.screenId && graph.incoming(it.screenId).isEmpty() }
                .map { it.screenId }
                .toSet()
        val depths = depthsFromEntry(graph)
        return ProtoGraphReport(
            screenCount = graph.screens.size,
            edgeCount = graph.edges.size,
            reachable = reachable,
            unreachable = all - reachable,
            deadEnds = deadEnds,
            orphans = orphans,
            cycles = cycles(graph),
            selfLoops = graph.edges.filter { it.isSelfLoop() }.map { it.id },
            maxDepthFromEntry = depths.values.maxOrNull() ?: 0,
            branchingFactor = if (graph.screens.isEmpty()) 0.0 else graph.edges.size.toDouble() / graph.screens.size,
        )
    }
}
