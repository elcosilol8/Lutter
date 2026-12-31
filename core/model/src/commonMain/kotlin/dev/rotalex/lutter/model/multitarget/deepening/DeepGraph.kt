package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.mapValues

/**
 * Directed graph over string keys with classic algorithms.
 */
public class DeepGraph {
    private val adjacency = mutableMapOf<String, MutableSet<String>>()
    private val weights = mutableMapOf<Pair<String, String>, Double>()

    /**
     * Adds a vertex if absent.
     */
    public fun addVertex(vertex: String): DeepGraph {
        adjacency.getOrPut(vertex) { mutableSetOf() }
        return this
    }

    /**
     * Adds a directed edge, creating endpoints as needed.
     */
    public fun addEdge(
        from: String,
        to: String,
        weight: Double = 1.0,
    ): DeepGraph {
        addVertex(from)
        addVertex(to)
        adjacency.getValue(from).add(to)
        weights[from to to] = weight
        return this
    }

    /**
     * All vertices in insertion order.
     */
    public fun vertices(): Set<String> = adjacency.keys.toSet()

    /**
     * Outgoing neighbors of a vertex.
     */
    public fun neighbors(vertex: String): Set<String> = adjacency[vertex]?.toSet() ?: emptySet()

    /**
     * Weight of an edge, defaulting to one.
     */
    public fun weight(
        from: String,
        to: String,
    ): Double = weights[from to to] ?: 1.0

    /**
     * Number of vertices.
     */
    public val vertexCount: Int get() = adjacency.size

    /**
     * Number of directed edges.
     */
    public val edgeCount: Int get() = adjacency.values.sumOf { it.size }

    /**
     * In-degree of every vertex.
     */
    public fun inDegrees(): Map<String, Int> {
        val degrees = adjacency.keys.associateWith { 0 }.toMutableMap()
        for ((_, targets) in adjacency) {
            for (target in targets) {
                degrees[target] = (degrees[target] ?: 0) + 1
            }
        }
        return degrees
    }

    /**
     * Out-degree of every vertex.
     */
    public fun outDegrees(): Map<String, Int> = adjacency.mapValues { it.value.size }

    /**
     * Vertices with no outgoing edges.
     */
    public fun sinks(): Set<String> = adjacency.filter { it.value.isEmpty() }.keys

    /**
     * Vertices with no incoming edges.
     */
    public fun sources(): Set<String> = inDegrees().filter { it.value == 0 }.keys

    /**
     * Topological order, or null when the graph has a cycle.
     */
    public fun topologicalOrder(): List<String>? {
        val degrees = inDegrees().toMutableMap()
        val ready = ArrayDeque<String>()
        ready.addAll(degrees.filter { it.value == 0 }.keys.sorted())
        val order = mutableListOf<String>()
        while (ready.isNotEmpty()) {
            val vertex = ready.removeFirst()
            order.add(vertex)
            for (next in neighbors(vertex).sorted()) {
                degrees[next] = degrees.getValue(next) - 1
                if (degrees[next] == 0) ready.add(next)
            }
        }
        return if (order.size == adjacency.size) order else null
    }

    /**
     * True when the graph contains a directed cycle.
     */
    public fun hasCycle(): Boolean = topologicalOrder() == null

    /**
     * One concrete cycle as a vertex path, or null when acyclic.
     */
    public fun findCycle(): List<String>? {
        val state = mutableMapOf<String, Int>()
        val stack = mutableListOf<String>()

        fun visit(vertex: String): List<String>? {
            state[vertex] = 1
            stack.add(vertex)
            for (next in neighbors(vertex).sorted()) {
                when (state[next] ?: 0) {
                    1 -> {
                        val start = stack.indexOf(next)
                        return stack.subList(start, stack.size).toList() + next
                    }

                    0 -> {
                        visit(next)?.let { return it }
                    }
                }
            }
            stack.removeAt(stack.lastIndex)
            state[vertex] = 2
            return null
        }
        for (vertex in adjacency.keys.sorted()) {
            if ((state[vertex] ?: 0) == 0) visit(vertex)?.let { return it }
        }
        return null
    }

    /**
     * Strongly connected components via Tarjan, largest first.
     */
    public fun stronglyConnectedComponents(): List<Set<String>> {
        val index = mutableMapOf<String, Int>()
        val lowLink = mutableMapOf<String, Int>()
        val onStack = mutableSetOf<String>()
        val stack = mutableListOf<String>()
        val components = mutableListOf<Set<String>>()
        var counter = 0

        fun strongConnect(vertex: String) {
            index[vertex] = counter
            lowLink[vertex] = counter
            counter++
            stack.add(vertex)
            onStack.add(vertex)
            for (next in neighbors(vertex)) {
                if (next !in index) {
                    strongConnect(next)
                    lowLink[vertex] = minOf(lowLink.getValue(vertex), lowLink.getValue(next))
                } else if (next in onStack) {
                    lowLink[vertex] = minOf(lowLink.getValue(vertex), index.getValue(next))
                }
            }
            if (lowLink[vertex] == index[vertex]) {
                val component = mutableSetOf<String>()
                while (true) {
                    val member = stack.removeAt(stack.lastIndex)
                    onStack.remove(member)
                    component.add(member)
                    if (member == vertex) break
                }
                components.add(component)
            }
        }
        for (vertex in adjacency.keys) if (vertex !in index) strongConnect(vertex)
        return components.sortedByDescending { it.size }
    }

    /**
     * Vertices reachable from a start vertex, including itself.
     */
    public fun reachableFrom(start: String): Set<String> {
        val seen = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val vertex = queue.removeFirst()
            if (!seen.add(vertex)) continue
            queue.addAll(neighbors(vertex))
        }
        return seen
    }

    /**
     * Vertices that can reach the target, including itself.
     */
    public fun canReach(target: String): Set<String> = reversed().reachableFrom(target)

    /**
     * Graph with every edge flipped.
     */
    public fun reversed(): DeepGraph {
        val graph = DeepGraph()
        for (vertex in adjacency.keys) graph.addVertex(vertex)
        for ((from, targets) in adjacency) {
            for (to in targets) {
                graph.addEdge(to, from, weight(from, to))
            }
        }
        return graph
    }

    /**
     * Shortest unweighted path, or null when unreachable.
     */
    public fun shortestPath(
        from: String,
        to: String,
    ): List<String>? {
        if (from !in adjacency || to !in adjacency) return null
        val previous = mutableMapOf<String, String?>()
        val queue = ArrayDeque<String>()
        previous[from] = null
        queue.add(from)
        while (queue.isNotEmpty()) {
            val vertex = queue.removeFirst()
            if (vertex == to) break
            for (next in neighbors(vertex).sorted()) {
                if (next !in previous) {
                    previous[next] = vertex
                    queue.add(next)
                }
            }
        }
        if (to !in previous) return null
        val path = mutableListOf<String>()
        var current: String? = to
        while (current != null) {
            path.add(current)
            current = previous[current]
        }
        return path.reversed()
    }

    /**
     * Dijkstra distances from a source over edge weights.
     */
    public fun dijkstra(source: String): Map<String, Double> {
        val distances = adjacency.keys.associateWith { Double.POSITIVE_INFINITY }.toMutableMap()
        if (source !in adjacency) return distances
        distances[source] = 0.0
        val visited = mutableSetOf<String>()
        while (visited.size < adjacency.size) {
            val current =
                distances.entries
                    .filter { it.key !in visited }
                    .minByOrNull { it.value } ?: break
            if (current.value.isInfinite()) break
            visited.add(current.key)
            for (next in neighbors(current.key)) {
                val candidate = current.value + weight(current.key, next)
                if (candidate < distances.getValue(next)) distances[next] = candidate
            }
        }
        return distances
    }

    /**
     * Longest path length in edges for a DAG, or null when cyclic.
     */
    public fun longestPathLength(): Int? {
        val order = topologicalOrder() ?: return null
        val distance = adjacency.keys.associateWith { 0 }.toMutableMap()
        for (vertex in order) {
            for (next in neighbors(vertex)) {
                if (distance.getValue(next) < distance.getValue(vertex) + 1) {
                    distance[next] = distance.getValue(vertex) + 1
                }
            }
        }
        return distance.values.maxOrNull() ?: 0
    }

    /**
     * Critical path vertices for a DAG using edge weights as durations.
     */
    public fun criticalPath(): List<String>? {
        val order = topologicalOrder() ?: return null
        val distance = adjacency.keys.associateWith { 0.0 }.toMutableMap()
        val previous = mutableMapOf<String, String>()
        for (vertex in order) {
            for (next in neighbors(vertex)) {
                val candidate = distance.getValue(vertex) + weight(vertex, next)
                if (candidate > distance.getValue(next)) {
                    distance[next] = candidate
                    previous[next] = vertex
                }
            }
        }
        var end = distance.entries.maxByOrNull { it.value }?.key ?: return emptyList()
        val path = mutableListOf<String>()
        while (true) {
            path.add(end)
            end = previous[end] ?: break
        }
        return path.reversed()
    }

    /**
     * PageRank scores with the given damping factor and iteration count.
     */
    public fun pageRank(
        damping: Double = 0.85,
        iterations: Int = 50,
    ): Map<String, Double> {
        if (adjacency.isEmpty()) return emptyMap()
        val count = adjacency.size.toDouble()
        var ranks = adjacency.keys.associateWith { 1.0 / count }
        repeat(iterations) {
            val next = adjacency.keys.associateWith { (1.0 - damping) / count }.toMutableMap()
            val dangling = sinks().sumOf { ranks.getValue(it) }
            for (vertex in adjacency.keys) {
                next[vertex] = next.getValue(vertex) + damping * dangling / count
            }
            for ((from, targets) in adjacency) {
                if (targets.isEmpty()) continue
                val share = damping * ranks.getValue(from) / targets.size
                for (to in targets) next[to] = next.getValue(to) + share
            }
            ranks = next
        }
        return ranks
    }

    /**
     * Transitive reduction: edges implied by a longer path are removed.
     */
    public fun transitiveReduction(): DeepGraph {
        val reduced = DeepGraph()
        for (vertex in adjacency.keys) reduced.addVertex(vertex)
        for ((from, targets) in adjacency) {
            for (to in targets) {
                val alternative =
                    targets.any { other ->
                        other != to && to in reachableFrom(other)
                    }
                if (!alternative) reduced.addEdge(from, to, weight(from, to))
            }
        }
        return reduced
    }

    /**
     * Weakly connected components treating edges as undirected.
     */
    public fun weaklyConnectedComponents(): List<Set<String>> {
        val undirected = DeepGraph()
        for ((from, targets) in adjacency) {
            undirected.addVertex(from)
            for (to in targets) {
                undirected.addEdge(from, to)
                undirected.addEdge(to, from)
            }
        }
        val seen = mutableSetOf<String>()
        val components = mutableListOf<Set<String>>()
        for (vertex in adjacency.keys) {
            if (vertex in seen) continue
            val component = undirected.reachableFrom(vertex)
            seen.addAll(component)
            components.add(component)
        }
        return components.sortedByDescending { it.size }
    }

    /**
     * Vertices whose removal increases the weakly connected component count.
     */
    public fun articulationPoints(): Set<String> {
        val baseline = weaklyConnectedComponents().size
        val result = mutableSetOf<String>()
        for (vertex in adjacency.keys) {
            val without = DeepGraph()
            for ((from, targets) in adjacency) {
                if (from == vertex) continue
                without.addVertex(from)
                for (to in targets) if (to != vertex) without.addEdge(from, to)
            }
            if (without.weaklyConnectedComponents().size > baseline) result.add(vertex)
        }
        return result
    }
}

/**
 * Dependency analysis over a document: components, tokens, bindings, routes.
 */
public object DeepDependencies {
    /**
     * Component usage graph: component name to components it instantiates.
     */
    public fun componentGraph(document: MtDocument): DeepGraph {
        val graph = DeepGraph()
        for (component in document.components) {
            graph.addVertex(component.name)
            for (node in DeepTree.preorder(component.root)) {
                if (node.kind == "ComponentInstance") {
                    val target = DeepCheck.text(node, "component") ?: continue
                    graph.addEdge(component.name, target)
                }
            }
        }
        for (screen in document.screens) {
            graph.addVertex("screen:" + screen.name)
            for (node in DeepTree.preorder(screen.root)) {
                if (node.kind == "ComponentInstance") {
                    val target = DeepCheck.text(node, "component") ?: continue
                    graph.addEdge("screen:" + screen.name, target)
                }
            }
        }
        return graph
    }

    /**
     * Token reference graph inside the theme.
     */
    public fun tokenGraph(document: MtDocument): DeepGraph {
        val graph = DeepGraph()
        for ((name, value) in document.theme.tokens) {
            graph.addVertex(name)
            collectTokenRefs(value).forEach { graph.addEdge(name, it) }
        }
        return graph
    }

    /**
     * Token names referenced anywhere inside a value.
     */
    public fun collectTokenRefs(value: MtValue): Set<String> =
        when (value) {
            is MtValue.TokenRef -> {
                setOf(value.name)
            }

            is MtValue.ListValue -> {
                value.items.flatMap { collectTokenRefs(it) }.toSet()
            }

            is MtValue.MapValue -> {
                value.entries.values
                    .flatMap { collectTokenRefs(it) }
                    .toSet()
            }

            else -> {
                emptySet()
            }
        }

    /**
     * Binding paths referenced anywhere inside a value.
     */
    public fun collectBindingPaths(value: MtValue): Set<String> =
        when (value) {
            is MtValue.Binding -> {
                setOf(value.path)
            }

            is MtValue.ListValue -> {
                value.items.flatMap { collectBindingPaths(it) }.toSet()
            }

            is MtValue.MapValue -> {
                value.entries.values
                    .flatMap { collectBindingPaths(it) }
                    .toSet()
            }

            else -> {
                emptySet()
            }
        }

    /**
     * All token names referenced by nodes but missing from the theme.
     */
    public fun missingTokens(document: MtDocument): Set<String> {
        val used =
            DeepTree
                .documentContexts(document)
                .flatMap { ctx -> ctx.node.props.flatMap { collectTokenRefs(it.value) } }
                .toSet()
        return used - document.theme.tokens.keys
    }

    /**
     * Theme tokens never referenced by nodes or other tokens.
     */
    public fun unusedTokens(document: MtDocument): Set<String> {
        val usedByNodes =
            DeepTree
                .documentContexts(document)
                .flatMap { ctx -> ctx.node.props.flatMap { collectTokenRefs(it.value) } }
                .toSet()
        val usedByTokens =
            document.theme.tokens.values
                .flatMap { collectTokenRefs(it) }
                .toSet()
        return document.theme.tokens.keys - usedByNodes - usedByTokens
    }

    /**
     * Components never instantiated anywhere.
     */
    public fun unusedComponents(document: MtDocument): Set<String> {
        val graph = componentGraph(document)
        val used = graph.vertices().flatMap { graph.neighbors(it) }.toSet()
        return document.components.map { it.name }.toSet() - used
    }

    /**
     * Instantiated component names with no definition.
     */
    public fun missingComponents(document: MtDocument): Set<String> {
        val graph = componentGraph(document)
        val used = graph.vertices().flatMap { graph.neighbors(it) }.toSet()
        return used - document.components.map { it.name }.toSet()
    }

    /**
     * Cyclic component dependencies as strongly connected groups.
     */
    public fun componentCycles(document: MtDocument): List<Set<String>> =
        componentGraph(document).stronglyConnectedComponents().filter { it.size > 1 }

    /**
     * Cyclic token references as strongly connected groups.
     */
    public fun tokenCycles(document: MtDocument): List<Set<String>> =
        tokenGraph(document).stronglyConnectedComponents().filter { it.size > 1 }

    /**
     * Safe expansion order for components, dependencies first, null on cycles.
     */
    public fun componentExpansionOrder(document: MtDocument): List<String>? {
        val graph = componentGraph(document)
        val order = graph.topologicalOrder() ?: return null
        return order.filter { name -> document.components.any { it.name == name } }.reversed()
    }

    /**
     * Route navigation graph from onClick route actions.
     */
    public fun routeGraph(document: MtDocument): DeepGraph {
        val graph = DeepGraph()
        for (screen in document.screens) {
            graph.addVertex(screen.route.ifEmpty { screen.id.value })
            for (node in DeepTree.preorder(screen.root)) {
                val action = DeepCheck.text(node, "onClick") ?: continue
                if (action.startsWith("route:")) {
                    graph.addEdge(screen.route.ifEmpty { screen.id.value }, action.removePrefix("route:"))
                }
            }
        }
        return graph
    }

    /**
     * Routes targeted by navigation but owned by no screen.
     */
    public fun danglingRoutes(document: MtDocument): Set<String> {
        val graph = routeGraph(document)
        val owned = document.screens.map { it.route }.toSet()
        val targeted = graph.vertices().flatMap { graph.neighbors(it) }.toSet()
        return targeted - owned
    }

    /**
     * Screens unreachable from the first screen through route actions.
     */
    public fun unreachableScreens(document: MtDocument): List<MtScreen> {
        if (document.screens.isEmpty()) return emptyList()
        val graph = routeGraph(document)
        val start =
            document.screens
                .first()
                .route
                .ifEmpty {
                    document.screens
                        .first()
                        .id.value
                }
        val reachable = graph.reachableFrom(start)
        return document.screens.filter {
            val key = it.route.ifEmpty { it.id.value }
            key !in reachable
        }
    }

    /**
     * Binding root names used across the document with usage counts.
     */
    public fun bindingRoots(document: MtDocument): Map<String, Int> =
        DeepTree
            .documentContexts(document)
            .flatMap { ctx -> ctx.node.props.flatMap { collectBindingPaths(it.value) } }
            .map { it.substringBefore('.') }
            .groupingBy { it }
            .eachCount()
}
