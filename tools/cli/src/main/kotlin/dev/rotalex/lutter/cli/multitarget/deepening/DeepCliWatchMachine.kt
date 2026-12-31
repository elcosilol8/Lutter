package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Watch session lifecycle state machine for the CLI.
 *
 * Debouncing, planning, generating and reporting are explicit states so pause, failure and
 * queued changes during generation behave predictably instead of racing.
 *
 * State of the watch session. States are listed in phase order.
 */
public enum class DeepCliWatchState(
    /** Human readable state label. */
    public val label: String,
    /** True when no event leaves this state. */
    public val terminal: Boolean,
) {
    /** Waiting for file changes. */
    IDLE("Idle", false),

    /** Collecting a burst of changes. */
    DEBOUNCING("Debouncing", false),

    /** Computing the rebuild plan. */
    PLANNING("Planning", false),

    /** Generating affected targets. */
    GENERATING("Generating", false),

    /** Printing results and diagnostics. */
    REPORTING("Reporting", false),

    /** Watching suspended by the user. */
    PAUSED("Paused", false),

    /** Last cycle failed and awaits retry. */
    FAILED("Failed", false),

    /** Watch session ended. */
    STOPPED("Stopped", true),

    ;

    /** Lowercase hyphenated state identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/** Event that can move the watch session between states. */
public enum class DeepCliWatchEvent(
    /** Human readable event label. */
    public val label: String,
) {
    /** A relevant file changed. */
    CHANGE_DETECTED("Change detected"),

    /** Debounce quiet period elapsed. */
    QUIET_ELAPSED("Quiet elapsed"),

    /** Maximum debounce wait reached. */
    MAX_WAIT_ELAPSED("Max wait elapsed"),

    /** Rebuild plan computed. */
    PLAN_READY("Plan ready"),

    /** Generation finished. */
    GENERATION_DONE("Generation done"),

    /** Reporting finished. */
    REPORT_DONE("Report done"),

    /** User paused watching. */
    PAUSE("Pause"),

    /** User resumed watching. */
    RESUME("Resume"),

    /** Planning or generation failed. */
    FAILURE("Failure"),

    /** User requested a retry. */
    RETRY("Retry"),

    /** Session reset to idle. */
    RESET("Reset"),

    /** User stopped watching. */
    STOP("Stop"),

    ;

    /** Lowercase hyphenated event identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One allowed transition of the watch session.
 *
 * Effects named set:flag and clear:flag mutate machine flags; every other effect is
 * recorded for the caller to perform.
 */
public data class DeepCliWatchTransition(
    /** State the transition leaves. */
    val from: DeepCliWatchState,
    /** Event that triggers the transition. */
    val event: DeepCliWatchEvent,
    /** State the transition enters. */
    val to: DeepCliWatchState,
    /** Flag that must be set, or null for no guard. */
    val requiredFlag: String?,
    /** Effects to perform, in order. */
    val effects: List<String>,
    /** Why this transition exists. */
    val note: String,
)

/** One accepted transition recorded in machine history. */
public data class DeepCliWatchHistoryEntry(
    /** Zero based position in history. */
    val sequence: Int,
    /** State before the transition. */
    val from: DeepCliWatchState,
    /** Event that fired. */
    val event: DeepCliWatchEvent,
    /** State after the transition. */
    val to: DeepCliWatchState,
    /** Effects the transition declared. */
    val effects: List<String>,
)

/** Outcome of firing one event at the machine. */
public data class DeepCliWatchFireResult(
    /** True when the transition was taken. */
    val accepted: Boolean,
    /** State before firing. */
    val from: DeepCliWatchState,
    /** State after firing; equal to from when rejected. */
    val to: DeepCliWatchState,
    /** Event that was fired. */
    val event: DeepCliWatchEvent,
    /** Explanation, especially for rejections. */
    val reason: String,
    /** Effects to perform; empty when rejected. */
    val effects: List<String>,
)

/**
 * Watch session transition table.
 */
public object DeepCliWatchTable {
    /** State a fresh machine starts in. */
    public val initial: DeepCliWatchState = DeepCliWatchState.IDLE

    /** Every allowed transition, in declaration order. */
    public val transitions: List<DeepCliWatchTransition> =
        listOf(
            DeepCliWatchTransition(
                from = DeepCliWatchState.IDLE,
                event = DeepCliWatchEvent.CHANGE_DETECTED,
                to = DeepCliWatchState.DEBOUNCING,
                requiredFlag = null,
                effects = listOf("set:dirty", "start-debounce-timer"),
                note = "First change starts the debounce window",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.IDLE,
                event = DeepCliWatchEvent.PAUSE,
                to = DeepCliWatchState.PAUSED,
                requiredFlag = null,
                effects = listOf("suspend-watcher"),
                note = "Pause from idle",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.IDLE,
                event = DeepCliWatchEvent.RESET,
                to = DeepCliWatchState.IDLE,
                requiredFlag = null,
                effects = listOf("clear:dirty", "clear:planned"),
                note = "Reset clears pending flags",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.IDLE,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop from idle",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.DEBOUNCING,
                event = DeepCliWatchEvent.CHANGE_DETECTED,
                to = DeepCliWatchState.DEBOUNCING,
                requiredFlag = null,
                effects = listOf("set:dirty", "restart-debounce-timer"),
                note = "More changes extend the burst",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.DEBOUNCING,
                event = DeepCliWatchEvent.QUIET_ELAPSED,
                to = DeepCliWatchState.PLANNING,
                requiredFlag = "dirty",
                effects = listOf("set:planned", "snapshot-changes"),
                note = "Quiet period ends the burst",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.DEBOUNCING,
                event = DeepCliWatchEvent.MAX_WAIT_ELAPSED,
                to = DeepCliWatchState.PLANNING,
                requiredFlag = "dirty",
                effects = listOf("set:planned", "snapshot-changes"),
                note = "Maximum wait bounds latency",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.DEBOUNCING,
                event = DeepCliWatchEvent.PAUSE,
                to = DeepCliWatchState.PAUSED,
                requiredFlag = null,
                effects = listOf("suspend-watcher"),
                note = "Pause during a burst keeps changes",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.DEBOUNCING,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop during a burst",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.PLANNING,
                event = DeepCliWatchEvent.PLAN_READY,
                to = DeepCliWatchState.GENERATING,
                requiredFlag = null,
                effects = listOf("clear:dirty", "run-plan"),
                note = "Plan starts generation",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.PLANNING,
                event = DeepCliWatchEvent.FAILURE,
                to = DeepCliWatchState.FAILED,
                requiredFlag = null,
                effects = listOf("report-failure"),
                note = "Planning failure is reported",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.PLANNING,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop while planning",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.GENERATING,
                event = DeepCliWatchEvent.GENERATION_DONE,
                to = DeepCliWatchState.REPORTING,
                requiredFlag = null,
                effects = listOf("collect-results"),
                note = "Generation finished",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.GENERATING,
                event = DeepCliWatchEvent.CHANGE_DETECTED,
                to = DeepCliWatchState.GENERATING,
                requiredFlag = null,
                effects = listOf("set:dirty", "queue-next-cycle"),
                note = "Changes during generation queue up",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.GENERATING,
                event = DeepCliWatchEvent.FAILURE,
                to = DeepCliWatchState.FAILED,
                requiredFlag = null,
                effects = listOf("report-failure"),
                note = "Generation failure is reported",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.GENERATING,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop while generating",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.REPORTING,
                event = DeepCliWatchEvent.REPORT_DONE,
                to = DeepCliWatchState.IDLE,
                requiredFlag = null,
                effects = listOf("clear:planned", "print-summary"),
                note = "Cycle complete",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.REPORTING,
                event = DeepCliWatchEvent.CHANGE_DETECTED,
                to = DeepCliWatchState.DEBOUNCING,
                requiredFlag = null,
                effects = listOf("set:dirty", "start-debounce-timer"),
                note = "Queued changes start a new cycle",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.REPORTING,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop while reporting",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.PAUSED,
                event = DeepCliWatchEvent.RESUME,
                to = DeepCliWatchState.IDLE,
                requiredFlag = null,
                effects = listOf("resume-watcher"),
                note = "Resume returns to idle",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.PAUSED,
                event = DeepCliWatchEvent.CHANGE_DETECTED,
                to = DeepCliWatchState.PAUSED,
                requiredFlag = null,
                effects = listOf("set:dirty"),
                note = "Changes accumulate while paused",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.PAUSED,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop while paused",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.FAILED,
                event = DeepCliWatchEvent.RETRY,
                to = DeepCliWatchState.PLANNING,
                requiredFlag = null,
                effects = listOf("set:planned", "snapshot-changes"),
                note = "Retry replans from pending changes",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.FAILED,
                event = DeepCliWatchEvent.RESET,
                to = DeepCliWatchState.IDLE,
                requiredFlag = null,
                effects = listOf("clear:dirty", "clear:planned"),
                note = "Reset abandons the failed cycle",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.FAILED,
                event = DeepCliWatchEvent.CHANGE_DETECTED,
                to = DeepCliWatchState.DEBOUNCING,
                requiredFlag = null,
                effects = listOf("set:dirty", "start-debounce-timer"),
                note = "New changes restart the cycle",
            ),
            DeepCliWatchTransition(
                from = DeepCliWatchState.FAILED,
                event = DeepCliWatchEvent.STOP,
                to = DeepCliWatchState.STOPPED,
                requiredFlag = null,
                effects = listOf("close-watcher"),
                note = "Stop after failure",
            ),
        )

    /** Transitions leaving the given state. */
    public fun transitionsFrom(state: DeepCliWatchState): List<DeepCliWatchTransition> =
        transitions.filter { it.from == state }

    /** Transitions entering the given state. */
    public fun transitionsTo(state: DeepCliWatchState): List<DeepCliWatchTransition> =
        transitions.filter { it.to == state }

    /** Events accepted in the given state, ignoring flag guards. */
    public fun allowedEvents(state: DeepCliWatchState): List<DeepCliWatchEvent> =
        transitionsFrom(state).map { it.event }.distinct()

    /** Transition for a state and event pair, or null when not allowed. */
    public fun transitionFor(
        state: DeepCliWatchState,
        event: DeepCliWatchEvent,
    ): DeepCliWatchTransition? = transitions.firstOrNull { it.from == state && it.event == event }

    /** States reachable from the given state, including itself. */
    public fun reachableFrom(start: DeepCliWatchState): Set<DeepCliWatchState> {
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
    public fun unreachableStates(): List<DeepCliWatchState> {
        val reachable = reachableFrom(initial)
        return DeepCliWatchState.entries.filter { it !in reachable }
    }

    /** Non-terminal states with no outgoing transition. */
    public fun deadEndStates(): List<DeepCliWatchState> =
        DeepCliWatchState.entries.filter { !it.terminal && transitionsFrom(it).isEmpty() }

    /** Terminal states. */
    public fun terminalStates(): List<DeepCliWatchState> = DeepCliWatchState.entries.filter { it.terminal }

    /**
     * Shortest event sequence moving from one state to another.
     *
     * Breadth first over the transition table, ignoring flag guards.
     * Returns an empty list when both states are equal and null when the
     * target cannot be reached at all.
     */
    public fun shortestPath(
        from: DeepCliWatchState,
        to: DeepCliWatchState,
    ): List<DeepCliWatchEvent>? {
        if (from == to) return emptyList()
        val previous = mutableMapOf<DeepCliWatchState, Pair<DeepCliWatchState, DeepCliWatchEvent>>()
        val seen = mutableSetOf(from)
        val queue = mutableListOf(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (transition in transitionsFrom(current)) {
                if (!seen.add(transition.to)) continue
                previous[transition.to] = current to transition.event
                if (transition.to == to) {
                    val path = mutableListOf<DeepCliWatchEvent>()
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
    public fun progressOf(state: DeepCliWatchState): Double {
        val last = DeepCliWatchState.entries.size - 1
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
        val seenPairs = mutableSetOf<Pair<DeepCliWatchState, DeepCliWatchEvent>>()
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
 * Stateful watch session machine with flag guards.
 */
public class DeepCliWatchMachine(
    /** State the machine starts in. */
    start: DeepCliWatchState = DeepCliWatchTable.initial,
) {
    /** Current state. */
    public var state: DeepCliWatchState = start
        private set

    private val mutableHistory = mutableListOf<DeepCliWatchHistoryEntry>()

    /** Accepted transitions so far, in order. */
    public val history: List<DeepCliWatchHistoryEntry> get() = mutableHistory.toList()

    private val mutableFlags = mutableSetOf<String>()

    /** Flags currently set on the machine. */
    public val flags: Set<String> get() = mutableFlags.toSet()

    /** True when the current state is terminal. */
    public fun isTerminal(): Boolean = state.terminal

    /** Phase progress of the current state between 0.0 and 1.0. */
    public fun progress(): Double = DeepCliWatchTable.progressOf(state)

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
    public fun allowedEvents(): List<DeepCliWatchEvent> =
        DeepCliWatchTable
            .transitionsFrom(state)
            .filter { it.requiredFlag == null || it.requiredFlag in mutableFlags }
            .map { it.event }
            .distinct()

    /** True when firing the event now would be accepted. */
    public fun canFire(event: DeepCliWatchEvent): Boolean {
        val transition = DeepCliWatchTable.transitionFor(state, event) ?: return false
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
    public fun fire(event: DeepCliWatchEvent): DeepCliWatchFireResult {
        val from = state
        val transition =
            DeepCliWatchTable.transitionFor(from, event)
                ?: return DeepCliWatchFireResult(
                    accepted = false,
                    from = from,
                    to = from,
                    event = event,
                    reason = "Event " + event.label + " is not allowed in state " + from.label,
                    effects = emptyList(),
                )
        val flag = transition.requiredFlag
        if (flag != null && flag !in mutableFlags) {
            return DeepCliWatchFireResult(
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
            DeepCliWatchHistoryEntry(
                sequence = mutableHistory.size,
                from = from,
                event = event,
                to = transition.to,
                effects = transition.effects,
            )
        return DeepCliWatchFireResult(
            accepted = true,
            from = from,
            to = transition.to,
            event = event,
            reason = transition.note,
            effects = transition.effects,
        )
    }

    /** Fires events in order, stopping after the first rejection. */
    public fun fireAll(events: List<DeepCliWatchEvent>): List<DeepCliWatchFireResult> {
        val results = mutableListOf<DeepCliWatchFireResult>()
        for (event in events) {
            val result = fire(event)
            results += result
            if (!result.accepted) break
        }
        return results
    }

    /** Returns the machine to the initial state with no flags or history. */
    public fun reset() {
        state = DeepCliWatchTable.initial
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
        val target = DeepCliWatchState.entries.firstOrNull { it.name == parts[0] } ?: return false
        val recordedFlags = parts[1].split(",").filter { it.isNotEmpty() }.toSet()
        val eventNames = parts[2].split(",").filter { it.isNotEmpty() }
        val events = mutableListOf<DeepCliWatchEvent>()
        for (name in eventNames) {
            events += DeepCliWatchEvent.entries.firstOrNull { it.name == name } ?: return false
        }
        var cursor = DeepCliWatchTable.initial
        val rebuilt = mutableListOf<DeepCliWatchHistoryEntry>()
        for (event in events) {
            val transition = DeepCliWatchTable.transitionFor(cursor, event) ?: return false
            rebuilt +=
                DeepCliWatchHistoryEntry(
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
