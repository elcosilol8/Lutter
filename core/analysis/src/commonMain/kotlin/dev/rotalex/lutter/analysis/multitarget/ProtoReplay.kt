package dev.rotalex.lutter.analysis.multitarget

/**
 * Deterministic seeded random source for prototype fuzz walks.
 */
public class SeededRandom(
    seed: Long,
) {
    private var state: Long = if (seed == 0L) 0x2545F4914F6CDD1DL else seed

    /**
     * Next 64 bit value from a xorshift generator.
     */
    public fun nextLong(): Long {
        var value = state
        value = value xor (value shl 13)
        value = value xor (value ushr 7)
        value = value xor (value shl 17)
        state = value
        return value
    }

    /**
     * Next integer in a bound, exclusive.
     */
    public fun nextInt(bound: Int): Int {
        if (bound <= 0) return 0
        return ((nextLong() ushr 1) % bound).toInt()
    }

    /**
     * Picks an element, or null for an empty list.
     */
    public fun <T> pick(items: List<T>): T? = if (items.isEmpty()) null else items[nextInt(items.size)]
}

/**
 * Result of a random fuzz walk over a prototype.
 */
public data class FuzzWalkResult(
    val events: List<ProtoEvent>,
    val visitedScreens: Set<String>,
    val finalState: ProtoState,
    val rejectedSteps: Int,
    val guardBlockedSteps: Int,
)

/**
 * Random walk that fires available edges and occasional back events.
 *
 * The walk is fully determined by the seed, so a failing walk replays
 * exactly from its event list.
 */
public fun fuzzWalk(
    preview: ProtoPreview,
    seed: Long,
    steps: Int = 100,
): FuzzWalkResult {
    val random = SeededRandom(seed)
    var state = preview.initialState()
    val events = mutableListOf<ProtoEvent>()
    val visited = mutableSetOf<String>()
    state.currentScreenId()?.let { visited += it }
    var rejected = 0
    var blocked = 0
    repeat(steps.coerceAtLeast(0)) {
        val edges = preview.availableEdges(state)
        val event: ProtoEvent =
            when {
                edges.isEmpty() && state.canGoBack() -> ProtoEvent.Back
                edges.isEmpty() -> ProtoEvent.Restart
                random.nextInt(10) == 0 && state.canGoBack() -> ProtoEvent.Back
                else -> ProtoEvent.FireEdge(random.pick(edges)!!.id)
            }
        val result = preview.step(state, event)
        events += event
        if (result.wasRejected()) rejected++
        if (result.effects.any { it is ProtoEffect.GuardBlocked }) blocked++
        state = result.state
        state.currentScreenId()?.let { visited += it }
    }
    return FuzzWalkResult(events, visited, state, rejected, blocked)
}

/**
 * Serializes an event script to one event per line.
 */
public fun serializeEvents(events: List<ProtoEvent>): String =
    events.joinToString("\n") { event ->
        when (event) {
            is ProtoEvent.ActivateNode -> "activate " + urlEncode(event.nodeId)
            is ProtoEvent.FireEdge -> "edge " + urlEncode(event.edgeId)
            is ProtoEvent.GoTo -> "goto " + urlEncode(event.screenId) + " " + event.mode.name
            is ProtoEvent.OpenRoute -> "route " + urlEncode(event.route)
            ProtoEvent.Back -> "back"
            is ProtoEvent.SetVariable -> "set " + urlEncode(event.name) + " " + encodeProtoValue(event.value)
            is ProtoEvent.AdvanceTime -> "time " + event.millis
            ProtoEvent.Restart -> "restart"
            is ProtoEvent.RunActions -> "actions " + event.actions.size
        }
    }

/**
 * Parses an event script; action lists and malformed lines are skipped.
 */
public fun parseEvents(text: String): List<ProtoEvent> {
    val events = mutableListOf<ProtoEvent>()
    for (line in text.lines()) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) continue
        val parts = trimmed.split(' ')
        when (parts[0]) {
            "activate" -> {
                parts.getOrNull(1)?.let { events += ProtoEvent.ActivateNode(urlDecode(it)) }
            }

            "edge" -> {
                parts.getOrNull(1)?.let { events += ProtoEvent.FireEdge(urlDecode(it)) }
            }

            "goto" -> {
                val screen = parts.getOrNull(1)?.let { urlDecode(it) }
                val mode =
                    ProtoNavMode.entries.firstOrNull { it.name == parts.getOrNull(2) }
                        ?: ProtoNavMode.PUSH
                if (screen != null) events += ProtoEvent.GoTo(screen, mode)
            }

            "route" -> {
                parts.getOrNull(1)?.let { events += ProtoEvent.OpenRoute(urlDecode(it)) }
            }

            "back" -> {
                events += ProtoEvent.Back
            }

            "set" -> {
                val name = parts.getOrNull(1)?.let { urlDecode(it) }
                val value = parts.getOrNull(2)?.let { decodeProtoValue(it) }
                if (name != null && value != null) events += ProtoEvent.SetVariable(name, value)
            }

            "time" -> {
                parts.getOrNull(1)?.toLongOrNull()?.let { events += ProtoEvent.AdvanceTime(it) }
            }

            "restart" -> {
                events += ProtoEvent.Restart
            }
        }
    }
    return events
}

/**
 * Replays an event script and returns the final state.
 */
public fun replayEvents(
    preview: ProtoPreview,
    events: List<ProtoEvent>,
): ProtoState {
    var state = preview.initialState()
    for (event in events) {
        state = preview.step(state, event).state
    }
    return state
}

/**
 * Divergence between two sessions replayed on the same graph.
 */
public data class SessionDivergence(
    val firstDivergingStep: Int,
    val screenA: String?,
    val screenB: String?,
) {
    /**
     * Returns true when sessions never diverged.
     */
    public fun identical(): Boolean = firstDivergingStep < 0
}

/**
 * Finds the first step where two event scripts visit different screens.
 */
public fun compareScripts(
    preview: ProtoPreview,
    scriptA: List<ProtoEvent>,
    scriptB: List<ProtoEvent>,
): SessionDivergence {
    var stateA = preview.initialState()
    var stateB = preview.initialState()
    val limit = maxOf(scriptA.size, scriptB.size)
    for (index in 0 until limit) {
        scriptA.getOrNull(index)?.let { stateA = preview.step(stateA, it).state }
        scriptB.getOrNull(index)?.let { stateB = preview.step(stateB, it).state }
        if (stateA.currentScreenId() != stateB.currentScreenId()) {
            return SessionDivergence(index, stateA.currentScreenId(), stateB.currentScreenId())
        }
    }
    return SessionDivergence(-1, stateA.currentScreenId(), stateB.currentScreenId())
}

/**
 * Minimizes a failing script by dropping events while a predicate holds.
 *
 * Classic delta debugging over the event list: try removing chunks, then
 * single events, keeping removals that preserve the failure.
 */
public fun minimizeScript(
    script: List<ProtoEvent>,
    stillFails: (List<ProtoEvent>) -> Boolean,
): List<ProtoEvent> {
    if (!stillFails(script)) return script
    var current = script
    var chunk = maxOf(1, current.size / 2)
    while (chunk >= 1) {
        var index = 0
        var progressed = false
        while (index < current.size) {
            val candidate =
                current.filterIndexed { position, _ ->
                    position < index || position >= index + chunk
                }
            if (candidate.isNotEmpty() && stillFails(candidate)) {
                current = candidate
                progressed = true
            } else {
                index += chunk
            }
        }
        if (!progressed) {
            if (chunk == 1) break
            chunk = maxOf(1, chunk / 2)
        }
    }
    return current
}
