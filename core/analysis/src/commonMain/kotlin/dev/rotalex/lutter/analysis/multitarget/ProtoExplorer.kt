package dev.rotalex.lutter.analysis.multitarget

/**
 * Explored preview configuration: screen plus variable signature.
 */
public data class ProtoConfiguration(
    val screenId: String,
    val variables: Map<String, ProtoValue>,
    val stackDepth: Int,
) {
    /**
     * Stable key for visited set membership.
     */
    public fun key(): String =
        screenId + "|" + stackDepth + "|" +
            variables.entries.sortedBy { it.key }.joinToString(",") { it.key + "=" + encodeProtoValue(it.value) }
}

/**
 * Result of bounded state space exploration.
 */
public data class ExplorationResult(
    val configurations: List<ProtoConfiguration>,
    val reachedScreens: Set<String>,
    val unreachedScreens: Set<String>,
    val deadConfigurations: List<ProtoConfiguration>,
    val truncated: Boolean,
    val scriptsByScreen: Map<String, List<ProtoEvent>>,
) {
    /**
     * Fraction of screens reached.
     */
    public fun screenCoverage(totalScreens: Int): Double =
        if (totalScreens == 0) 1.0 else reachedScreens.size.toDouble() / totalScreens
}

/**
 * Bounded breadth first exploration of a preview state space.
 *
 * From each configuration every guard passing edge is fired, plus back when
 * the stack allows it. Exploration stops at a configuration budget so guard
 * variables with large domains cannot explode the search.
 */
public object ProtoExplorer {
    /**
     * Explores from the initial state.
     */
    public fun explore(
        preview: ProtoPreview,
        maxConfigurations: Int = 500,
        maxDepth: Int = 12,
    ): ExplorationResult {
        val initial = preview.initialState()

        data class Frontier(
            val state: ProtoState,
            val script: List<ProtoEvent>,
        )
        val visited = LinkedHashSet<String>()
        val configurations = mutableListOf<ProtoConfiguration>()
        val dead = mutableListOf<ProtoConfiguration>()
        val scripts = LinkedHashMap<String, List<ProtoEvent>>()
        val queue = ArrayDeque<Frontier>()
        queue.addLast(Frontier(initial, emptyList()))
        var truncated = false
        while (queue.isNotEmpty()) {
            if (configurations.size >= maxConfigurations) {
                truncated = true
                break
            }
            val frontier = queue.removeFirst()
            val state = frontier.state
            val screenId = state.currentScreenId() ?: continue
            val configuration = ProtoConfiguration(screenId, state.variables, state.depth())
            if (!visited.add(configuration.key())) continue
            configurations += configuration
            if (screenId !in scripts) scripts[screenId] = frontier.script
            if (frontier.script.size >= maxDepth) continue
            val edges = preview.availableEdges(state)
            var progressed = false
            for (edge in edges) {
                val event = ProtoEvent.FireEdge(edge.id)
                val result = preview.step(state, event)
                if (!result.wasRejected()) {
                    progressed = true
                    queue.addLast(Frontier(result.state, frontier.script + event))
                }
            }
            if (state.canGoBack()) {
                val result = preview.step(state, ProtoEvent.Back)
                if (!result.wasRejected()) {
                    progressed = true
                    queue.addLast(Frontier(result.state, frontier.script + ProtoEvent.Back))
                }
            }
            val screen = preview.graph.screen(screenId)
            if (!progressed && screen != null && !screen.isTerminal) {
                dead += configuration
            }
        }
        val reached = configurations.map { it.screenId }.toSet()
        val all =
            preview.graph.screens
                .map { it.screenId }
                .toSet()
        return ExplorationResult(
            configurations = configurations,
            reachedScreens = reached,
            unreachedScreens = all - reached,
            deadConfigurations = dead,
            truncated = truncated,
            scriptsByScreen = scripts,
        )
    }

    /**
     * Shortest event script reaching a screen, or null when unreachable.
     */
    public fun scriptTo(
        preview: ProtoPreview,
        screenId: String,
        maxConfigurations: Int = 2000,
    ): List<ProtoEvent>? {
        val result = explore(preview, maxConfigurations = maxConfigurations)
        return result.scriptsByScreen[screenId]
    }

    /**
     * Screens reachable only through guarded edges from the entry.
     */
    public fun guardGatedScreens(graph: ProtoGraph): Set<String> {
        val entry = graph.entry() ?: return emptySet()
        val unguarded =
            ProtoGraph(
                documentId = graph.documentId,
                name = graph.name,
                screens = graph.screens,
                edges = graph.edges.filter { !it.isGuarded() },
                variables = graph.variables,
                entryScreenId = graph.entryScreenId,
            )
        val withoutGuards = ProtoGraphAnalysis.reachableFrom(unguarded, entry.screenId)
        val withGuards = ProtoGraphAnalysis.reachableFrom(graph, entry.screenId)
        return withGuards - withoutGuards
    }

    /**
     * Minimum number of taps from entry to every reachable screen.
     */
    public fun tapDistances(graph: ProtoGraph): Map<String, Int> = ProtoGraphAnalysis.depthsFromEntry(graph)

    /**
     * Screens exceeding a tap budget from the entry.
     */
    public fun screensBeyondTapBudget(
        graph: ProtoGraph,
        maxTaps: Int,
    ): List<String> = tapDistances(graph).filter { it.value > maxTaps }.keys.sorted()

    /**
     * Flow funnel: screens ordered by depth with their incoming edge counts.
     */
    public fun funnel(graph: ProtoGraph): List<Pair<String, Int>> {
        val depths = tapDistances(graph)
        return graph.screens
            .map { it.screenId }
            .sortedWith(compareBy({ depths[it] ?: Int.MAX_VALUE }, { it }))
            .map { it to graph.incoming(it).size }
    }
}

/**
 * Named user flow: an ordered expectation of screens.
 */
public data class ProtoFlow(
    val name: String,
    val expectedScreens: List<String>,
    val required: Boolean = true,
)

/**
 * Verification of a flow against a graph.
 */
public data class FlowVerification(
    val flow: ProtoFlow,
    val feasible: Boolean,
    val missingLinks: List<Pair<String, String>>,
    val script: List<ProtoEvent>,
)

/**
 * Verifies that consecutive flow screens are connected by paths.
 */
public fun verifyFlow(
    preview: ProtoPreview,
    flow: ProtoFlow,
): FlowVerification {
    val graph = preview.graph
    val missing = mutableListOf<Pair<String, String>>()
    val script = mutableListOf<ProtoEvent>()
    for (index in 0 until flow.expectedScreens.size - 1) {
        val from = flow.expectedScreens[index]
        val to = flow.expectedScreens[index + 1]
        val edges = ProtoGraphAnalysis.shortestEdgePath(graph, from, to)
        if (edges.isEmpty() && from != to) {
            missing += from to to
        } else {
            script += edges.map { ProtoEvent.FireEdge(it.id) }
        }
    }
    return FlowVerification(flow, missing.isEmpty(), missing, script)
}

/**
 * Heat map of edge usage across recorded sessions.
 */
public fun edgeHeat(
    graph: ProtoGraph,
    sessions: List<List<ProtoHistoryEntry>>,
): Map<String, Int> {
    val counts = LinkedHashMap<String, Int>()
    for (edge in graph.edges) counts[edge.id] = 0
    for (session in sessions) {
        for (entry in session) {
            val edge =
                graph.edges.firstOrNull {
                    it.fromScreenId == entry.fromScreenId && it.toScreenId == entry.toScreenId
                }
            if (edge != null) counts[edge.id] = (counts[edge.id] ?: 0) + 1
        }
    }
    return counts
}

/**
 * Edges never exercised by any session.
 */
public fun unexercisedEdges(
    graph: ProtoGraph,
    sessions: List<List<ProtoHistoryEntry>>,
): List<String> = edgeHeat(graph, sessions).filter { it.value == 0 }.keys.sorted()
