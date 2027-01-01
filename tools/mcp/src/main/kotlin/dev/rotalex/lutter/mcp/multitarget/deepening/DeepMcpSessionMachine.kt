package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * MCP session lifecycle state machine.
 *
 * Initialize handshake, busy calls, degraded health and orderly shutdown are explicit
 * states so tool calls are never accepted before initialization or after close.
 *
 * State of the MCP session. States are listed in phase order.
 */
public enum class DeepMcpSessionState(
    /** Human readable state label. */
    public val label: String,
    /** True when no event leaves this state. */
    public val terminal: Boolean,
) {
    /** Session created, handshake not started. */
    NEW("New", false),

    /** Initialize handshake in progress. */
    INITIALIZING("Initializing", false),

    /** Session accepts tool calls. */
    READY("Ready", false),

    /** A tool call is executing. */
    BUSY("Busy", false),

    /** Health checks failing but session alive. */
    DEGRADED("Degraded", false),

    /** Shutdown in progress. */
    CLOSING("Closing", false),

    /** Session ended. */
    CLOSED("Closed", true),

    ;

    /** Lowercase hyphenated state identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/** Event that can move the MCP session between states. */
public enum class DeepMcpSessionEvent(
    /** Human readable event label. */
    public val label: String,
) {
    /** Client sent initialize. */
    INITIALIZE("Initialize"),

    /** Handshake completed. */
    INITIALIZED("Initialized"),

    /** Tool call began executing. */
    CALL_STARTED("Call started"),

    /** Tool call completed. */
    CALL_FINISHED("Call finished"),

    /** Tool call failed. */
    CALL_FAILED("Call failed"),

    /** Health check started failing. */
    HEALTH_DEGRADED("Health degraded"),

    /** Health check passing again. */
    HEALTH_RECOVERED("Health recovered"),

    /** Operation timed out. */
    TIMEOUT("Timeout"),

    /** Orderly shutdown requested. */
    SHUTDOWN("Shutdown"),

    /** Transport closed. */
    CLOSE("Close"),

    /** Session reset for reuse. */
    RESET("Reset"),

    ;

    /** Lowercase hyphenated event identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One allowed transition of the MCP session.
 *
 * Effects named set:flag and clear:flag mutate machine flags; every other effect is
 * recorded for the caller to perform.
 */
public data class DeepMcpSessionTransition(
    /** State the transition leaves. */
    val from: DeepMcpSessionState,
    /** Event that triggers the transition. */
    val event: DeepMcpSessionEvent,
    /** State the transition enters. */
    val to: DeepMcpSessionState,
    /** Flag that must be set, or null for no guard. */
    val requiredFlag: String?,
    /** Effects to perform, in order. */
    val effects: List<String>,
    /** Why this transition exists. */
    val note: String,
)

/** One accepted transition recorded in machine history. */
public data class DeepMcpSessionHistoryEntry(
    /** Zero based position in history. */
    val sequence: Int,
    /** State before the transition. */
    val from: DeepMcpSessionState,
    /** Event that fired. */
    val event: DeepMcpSessionEvent,
    /** State after the transition. */
    val to: DeepMcpSessionState,
    /** Effects the transition declared. */
    val effects: List<String>,
)

/** Outcome of firing one event at the machine. */
public data class DeepMcpSessionFireResult(
    /** True when the transition was taken. */
    val accepted: Boolean,
    /** State before firing. */
    val from: DeepMcpSessionState,
    /** State after firing; equal to from when rejected. */
    val to: DeepMcpSessionState,
    /** Event that was fired. */
    val event: DeepMcpSessionEvent,
    /** Explanation, especially for rejections. */
    val reason: String,
    /** Effects to perform; empty when rejected. */
    val effects: List<String>,
)

/**
 * MCP session transition table.
 */
public object DeepMcpSessionTable {
    /** State a fresh machine starts in. */
    public val initial: DeepMcpSessionState = DeepMcpSessionState.NEW

    /** Every allowed transition, in declaration order. */
    public val transitions: List<DeepMcpSessionTransition> =
        listOf(
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.NEW,
                event = DeepMcpSessionEvent.INITIALIZE,
                to = DeepMcpSessionState.INITIALIZING,
                requiredFlag = null,
                effects = listOf("set:client-info", "negotiate-version"),
                note = "Handshake begins",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.NEW,
                event = DeepMcpSessionEvent.CLOSE,
                to = DeepMcpSessionState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-resources"),
                note = "Closed before handshake",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.INITIALIZING,
                event = DeepMcpSessionEvent.INITIALIZED,
                to = DeepMcpSessionState.READY,
                requiredFlag = "client-info",
                effects = listOf("set:ready", "advertise-tools"),
                note = "Handshake completes",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.INITIALIZING,
                event = DeepMcpSessionEvent.TIMEOUT,
                to = DeepMcpSessionState.DEGRADED,
                requiredFlag = null,
                effects = listOf("report-timeout"),
                note = "Handshake timed out",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.INITIALIZING,
                event = DeepMcpSessionEvent.CLOSE,
                to = DeepMcpSessionState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-resources"),
                note = "Closed during handshake",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.READY,
                event = DeepMcpSessionEvent.CALL_STARTED,
                to = DeepMcpSessionState.BUSY,
                requiredFlag = "ready",
                effects = listOf("set:in-flight"),
                note = "Tool call begins",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.READY,
                event = DeepMcpSessionEvent.HEALTH_DEGRADED,
                to = DeepMcpSessionState.DEGRADED,
                requiredFlag = null,
                effects = listOf("report-health"),
                note = "Health degraded while idle",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.READY,
                event = DeepMcpSessionEvent.SHUTDOWN,
                to = DeepMcpSessionState.CLOSING,
                requiredFlag = null,
                effects = listOf("drain-calls"),
                note = "Shutdown from ready",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.READY,
                event = DeepMcpSessionEvent.CLOSE,
                to = DeepMcpSessionState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-resources"),
                note = "Transport closed while ready",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.BUSY,
                event = DeepMcpSessionEvent.CALL_FINISHED,
                to = DeepMcpSessionState.READY,
                requiredFlag = null,
                effects = listOf("clear:in-flight", "record-budget"),
                note = "Call completed",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.BUSY,
                event = DeepMcpSessionEvent.CALL_FAILED,
                to = DeepMcpSessionState.DEGRADED,
                requiredFlag = null,
                effects = listOf("clear:in-flight", "report-failure"),
                note = "Call failure degrades health",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.BUSY,
                event = DeepMcpSessionEvent.TIMEOUT,
                to = DeepMcpSessionState.DEGRADED,
                requiredFlag = null,
                effects = listOf("clear:in-flight", "report-timeout"),
                note = "Call timed out",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.BUSY,
                event = DeepMcpSessionEvent.SHUTDOWN,
                to = DeepMcpSessionState.CLOSING,
                requiredFlag = null,
                effects = listOf("drain-calls"),
                note = "Shutdown waits for the call",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.DEGRADED,
                event = DeepMcpSessionEvent.HEALTH_RECOVERED,
                to = DeepMcpSessionState.READY,
                requiredFlag = null,
                effects = listOf("report-health"),
                note = "Health recovered",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.DEGRADED,
                event = DeepMcpSessionEvent.SHUTDOWN,
                to = DeepMcpSessionState.CLOSING,
                requiredFlag = null,
                effects = listOf("drain-calls"),
                note = "Shutdown from degraded",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.DEGRADED,
                event = DeepMcpSessionEvent.RESET,
                to = DeepMcpSessionState.NEW,
                requiredFlag = null,
                effects = listOf("clear:ready", "clear:client-info"),
                note = "Reset for a fresh handshake",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.DEGRADED,
                event = DeepMcpSessionEvent.CLOSE,
                to = DeepMcpSessionState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-resources"),
                note = "Closed while degraded",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.CLOSING,
                event = DeepMcpSessionEvent.CALL_FINISHED,
                to = DeepMcpSessionState.CLOSING,
                requiredFlag = null,
                effects = listOf("clear:in-flight"),
                note = "In flight call drains",
            ),
            DeepMcpSessionTransition(
                from = DeepMcpSessionState.CLOSING,
                event = DeepMcpSessionEvent.CLOSE,
                to = DeepMcpSessionState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-resources"),
                note = "Shutdown complete",
            ),
        )

    /** Transitions leaving the given state. */
    public fun transitionsFrom(state: DeepMcpSessionState): List<DeepMcpSessionTransition> =
        transitions.filter { it.from == state }

    /** Transitions entering the given state. */
    public fun transitionsTo(state: DeepMcpSessionState): List<DeepMcpSessionTransition> =
        transitions.filter { it.to == state }

    /** Events accepted in the given state, ignoring flag guards. */
    public fun allowedEvents(state: DeepMcpSessionState): List<DeepMcpSessionEvent> =
        transitionsFrom(state).map { it.event }.distinct()

    /** Transition for a state and event pair, or null when not allowed. */
    public fun transitionFor(
        state: DeepMcpSessionState,
        event: DeepMcpSessionEvent,
    ): DeepMcpSessionTransition? = transitions.firstOrNull { it.from == state && it.event == event }

    /** States reachable from the given state, including itself. */
    public fun reachableFrom(start: DeepMcpSessionState): Set<DeepMcpSessionState> {
        val seen = mutableSetOf(start)
        val queue = mutableListOf(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (transition in transitionsFrom(current)) {
                if (seen.add(transition.to)) queue += transition.to
            }
        }
        return seen
    }

    /** States that cannot be reached from the initial state. */
    public fun unreachableStates(): List<DeepMcpSessionState> {
        val reachable = reachableFrom(initial)
        return DeepMcpSessionState.entries.filter { it !in reachable }
    }

    /** Non-terminal states with no outgoing transition. */
    public fun deadEndStates(): List<DeepMcpSessionState> =
        DeepMcpSessionState.entries.filter { !it.terminal && transitionsFrom(it).isEmpty() }

    /** Terminal states. */
    public fun terminalStates(): List<DeepMcpSessionState> = DeepMcpSessionState.entries.filter { it.terminal }

    /**
     * Shortest event sequence moving from one state to another.
     *
     * Breadth first over the transition table, ignoring flag guards.
     * Returns an empty list when both states are equal and null when the
     * target cannot be reached at all.
     */
    public fun shortestPath(
        from: DeepMcpSessionState,
        to: DeepMcpSessionState,
    ): List<DeepMcpSessionEvent>? {
        if (from == to) return emptyList()
        val previous = mutableMapOf<DeepMcpSessionState, Pair<DeepMcpSessionState, DeepMcpSessionEvent>>()
        val seen = mutableSetOf(from)
        val queue = mutableListOf(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (transition in transitionsFrom(current)) {
                if (!seen.add(transition.to)) continue
                previous[transition.to] = current to transition.event
                if (transition.to == to) {
                    val path = mutableListOf<DeepMcpSessionEvent>()
                    var cursor = to
                    while (cursor != from) {
                        val step = previous.getValue(cursor)
                        path.add(0, step.second)
                        cursor = step.first
                    }
                    return path
                }
                queue += transition.to
            }
        }
        return null
    }

    /** Phase progress of a state between 0.0 and 1.0 by declaration order. */
    public fun progressOf(state: DeepMcpSessionState): Double {
        val last = DeepMcpSessionState.entries.size - 1
        return if (last <= 0) 1.0 else state.ordinal.toDouble() / last.toDouble()
    }

    /**
     * Structural problems in the transition table.
     *
     * Checks duplicate state and event pairs, transitions leaving terminal
     * states, unreachable states, dead ends and malformed flag effects.
     */
    public fun validate(): List<String> {
        val problems = mutableListOf<String>()
        val seenPairs = mutableSetOf<Pair<DeepMcpSessionState, DeepMcpSessionEvent>>()
        for (transition in transitions) {
            if (!seenPairs.add(transition.from to transition.event)) {
                problems += "Duplicate transition: " + transition.from.name +
                    " on " + transition.event.name
            }
            if (transition.from.terminal) {
                problems += "Transition leaves terminal state: " + transition.from.name
            }
            if (transition.note.isBlank()) {
                problems += "Transition without note: " + transition.from.name +
                    " on " + transition.event.name
            }
            for (effect in transition.effects) {
                if ((effect.startsWith("set:") || effect.startsWith("clear:")) &&
                    effect.substringAfter(':').isBlank()
                ) {
                    problems += "Malformed flag effect: " + effect
                }
            }
            val flag = transition.requiredFlag
            if (flag != null && flag.isBlank()) {
                problems += "Blank required flag: " + transition.from.name
            }
        }
        for (state in unreachableStates()) {
            problems += "Unreachable state: " + state.name
        }
        for (state in deadEndStates()) {
            problems += "Dead end state: " + state.name
        }
        return problems
    }

    /** Flags referenced by guards or flag effects anywhere in the table. */
    public fun knownFlags(): Set<String> {
        val flags = mutableSetOf<String>()
        for (transition in transitions) {
            transition.requiredFlag?.let { flags += it }
            for (effect in transition.effects) {
                if (effect.startsWith("set:") || effect.startsWith("clear:")) {
                    flags += effect.substringAfter(':')
                }
            }
        }
        return flags
    }
}

/**
 * Stateful MCP session machine with flag guards.
 */
public class DeepMcpSessionMachine(
    /** State the machine starts in. */
    start: DeepMcpSessionState = DeepMcpSessionTable.initial,
) {
    /** Current state. */
    public var state: DeepMcpSessionState = start
        private set

    private val mutableHistory = mutableListOf<DeepMcpSessionHistoryEntry>()

    /** Accepted transitions so far, in order. */
    public val history: List<DeepMcpSessionHistoryEntry> get() = mutableHistory.toList()

    private val mutableFlags = mutableSetOf<String>()

    /** Flags currently set on the machine. */
    public val flags: Set<String> get() = mutableFlags.toSet()

    /** True when the current state is terminal. */
    public fun isTerminal(): Boolean = state.terminal

    /** Phase progress of the current state between 0.0 and 1.0. */
    public fun progress(): Double = DeepMcpSessionTable.progressOf(state)

    /** Sets a flag that guards may require. */
    public fun setFlag(flag: String) {
        if (flag.isNotBlank()) mutableFlags += flag
    }

    /** Clears a flag. */
    public fun clearFlag(flag: String) {
        mutableFlags -= flag
    }

    /** True when the flag is set. */
    public fun hasFlag(flag: String): Boolean = flag in mutableFlags

    /** Events that would be accepted right now, guards included. */
    public fun allowedEvents(): List<DeepMcpSessionEvent> =
        DeepMcpSessionTable
            .transitionsFrom(state)
            .filter { it.requiredFlag == null || it.requiredFlag in mutableFlags }
            .map { it.event }
            .distinct()

    /** True when firing the event now would be accepted. */
    public fun canFire(event: DeepMcpSessionEvent): Boolean {
        val transition = DeepMcpSessionTable.transitionFor(state, event) ?: return false
        val flag = transition.requiredFlag
        return flag == null || flag in mutableFlags
    }

    /**
     * Fires one event.
     *
     * Rejections never mutate state, flags or history and explain whether
     * the event is unknown in this state or a guard flag is missing.
     * Accepted transitions apply set and clear flag effects in order.
     */
    public fun fire(event: DeepMcpSessionEvent): DeepMcpSessionFireResult {
        val from = state
        val transition =
            DeepMcpSessionTable.transitionFor(from, event)
                ?: return DeepMcpSessionFireResult(
                    accepted = false,
                    from = from,
                    to = from,
                    event = event,
                    reason = "Event " + event.label + " is not allowed in state " + from.label,
                    effects = emptyList(),
                )
        val flag = transition.requiredFlag
        if (flag != null && flag !in mutableFlags) {
            return DeepMcpSessionFireResult(
                accepted = false,
                from = from,
                to = from,
                event = event,
                reason = "Event " + event.label + " requires flag " + flag,
                effects = emptyList(),
            )
        }
        for (effect in transition.effects) {
            when {
                effect.startsWith("set:") -> mutableFlags += effect.substringAfter(':')
                effect.startsWith("clear:") -> mutableFlags -= effect.substringAfter(':')
            }
        }
        state = transition.to
        mutableHistory +=
            DeepMcpSessionHistoryEntry(
                sequence = mutableHistory.size,
                from = from,
                event = event,
                to = transition.to,
                effects = transition.effects,
            )
        return DeepMcpSessionFireResult(
            accepted = true,
            from = from,
            to = transition.to,
            event = event,
            reason = transition.note,
            effects = transition.effects,
        )
    }

    /** Fires events in order, stopping after the first rejection. */
    public fun fireAll(events: List<DeepMcpSessionEvent>): List<DeepMcpSessionFireResult> {
        val results = mutableListOf<DeepMcpSessionFireResult>()
        for (event in events) {
            val result = fire(event)
            results += result
            if (!result.accepted) break
        }
        return results
    }

    /** Returns the machine to the initial state with no flags or history. */
    public fun reset() {
        state = DeepMcpSessionTable.initial
        mutableHistory.clear()
        mutableFlags.clear()
    }

    /**
     * Encodes state, flags and accepted events as one line.
     *
     * Format: state name, semicolon, sorted flags, semicolon, event names.
     */
    public fun snapshot(): String =
        state.name + ";" + mutableFlags.sorted().joinToString(",") + ";" +
            mutableHistory.joinToString(",") { it.event.name }

    /**
     * Restores a snapshot produced by snapshot.
     *
     * The event history is checked against the transition table from the
     * initial state; restoration only succeeds when the recorded events
     * form a valid path ending in the recorded state, so a tampered or
     * stale snapshot is rejected without mutating this machine. Flags are
     * restored exactly as recorded.
     */
    public fun restore(snapshot: String): Boolean {
        val parts = snapshot.split(";")
        if (parts.size != 3) return false
        val target = DeepMcpSessionState.entries.firstOrNull { it.name == parts[0] } ?: return false
        val recordedFlags = parts[1].split(",").filter { it.isNotEmpty() }.toSet()
        val eventNames = parts[2].split(",").filter { it.isNotEmpty() }
        val events = mutableListOf<DeepMcpSessionEvent>()
        for (name in eventNames) {
            events += DeepMcpSessionEvent.entries.firstOrNull { it.name == name } ?: return false
        }
        var cursor = DeepMcpSessionTable.initial
        val rebuilt = mutableListOf<DeepMcpSessionHistoryEntry>()
        for (event in events) {
            val transition = DeepMcpSessionTable.transitionFor(cursor, event) ?: return false
            rebuilt +=
                DeepMcpSessionHistoryEntry(
                    sequence = rebuilt.size,
                    from = cursor,
                    event = event,
                    to = transition.to,
                    effects = transition.effects,
                )
            cursor = transition.to
        }
        if (cursor != target) return false
        state = target
        mutableHistory.clear()
        mutableHistory += rebuilt
        mutableFlags.clear()
        mutableFlags += recordedFlags
        return true
    }
}
