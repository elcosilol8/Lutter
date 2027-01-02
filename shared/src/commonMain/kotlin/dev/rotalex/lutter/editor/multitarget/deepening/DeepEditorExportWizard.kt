package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Export wizard state machine for the editor.
 *
 * Target selection, options, review and generation are explicit steps with back navigation
 * and guards, so an export never starts from unreviewed options.
 *
 * State of the export wizard. States are listed in phase order.
 */
public enum class DeepEditorWizardState(
    /** Human readable state label. */
    public val label: String,
    /** True when no event leaves this state. */
    public val terminal: Boolean,
) {
    /** Wizard not started. */
    START("Start", false),

    /** Selecting export targets. */
    TARGETS("Choose targets", false),

    /** Selecting export options. */
    OPTIONS("Choose options", false),

    /** Reviewing the export plan. */
    REVIEW("Review", false),

    /** Export generation running. */
    GENERATING("Generating", false),

    /** Export generation failed. */
    FAILED("Failed", false),

    /** Export completed. */
    DONE("Done", true),

    /** Export cancelled by the user. */
    CANCELLED("Cancelled", true),

    ;

    /** Lowercase hyphenated state identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/** Event that can move the export wizard between states. */
public enum class DeepEditorWizardEvent(
    /** Human readable event label. */
    public val label: String,
) {
    /** Wizard opened. */
    BEGIN("Begin"),

    /** Target selection confirmed. */
    TARGETS_CONFIRMED("Targets confirmed"),

    /** Option selection confirmed. */
    OPTIONS_CONFIRMED("Options confirmed"),

    /** Return to the previous step. */
    BACK("Back"),

    /** Jump back to target selection. */
    EDIT_TARGETS("Edit targets"),

    /** Jump back to option selection. */
    EDIT_OPTIONS("Edit options"),

    /** Export confirmed from review. */
    CONFIRM("Confirm export"),

    /** Generation finished. */
    GENERATION_DONE("Generation done"),

    /** Generation failed. */
    GENERATION_FAILED("Generation failed"),

    /** Retry generation. */
    RETRY("Retry"),

    /** Wizard cancelled. */
    CANCEL("Cancel"),

    /** Wizard reset to start. */
    RESET("Reset"),

    ;

    /** Lowercase hyphenated event identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One allowed transition of the export wizard.
 *
 * Effects named set:flag and clear:flag mutate machine flags; every other effect is
 * recorded for the caller to perform.
 */
public data class DeepEditorWizardTransition(
    /** State the transition leaves. */
    val from: DeepEditorWizardState,
    /** Event that triggers the transition. */
    val event: DeepEditorWizardEvent,
    /** State the transition enters. */
    val to: DeepEditorWizardState,
    /** Flag that must be set, or null for no guard. */
    val requiredFlag: String?,
    /** Effects to perform, in order. */
    val effects: List<String>,
    /** Why this transition exists. */
    val note: String,
)

/** One accepted transition recorded in machine history. */
public data class DeepEditorWizardHistoryEntry(
    /** Zero based position in history. */
    val sequence: Int,
    /** State before the transition. */
    val from: DeepEditorWizardState,
    /** Event that fired. */
    val event: DeepEditorWizardEvent,
    /** State after the transition. */
    val to: DeepEditorWizardState,
    /** Effects the transition declared. */
    val effects: List<String>,
)

/** Outcome of firing one event at the machine. */
public data class DeepEditorWizardFireResult(
    /** True when the transition was taken. */
    val accepted: Boolean,
    /** State before firing. */
    val from: DeepEditorWizardState,
    /** State after firing; equal to from when rejected. */
    val to: DeepEditorWizardState,
    /** Event that was fired. */
    val event: DeepEditorWizardEvent,
    /** Explanation, especially for rejections. */
    val reason: String,
    /** Effects to perform; empty when rejected. */
    val effects: List<String>,
)

/**
 * Export wizard transition table.
 */
public object DeepEditorWizardTable {
    /** State a fresh machine starts in. */
    public val initial: DeepEditorWizardState = DeepEditorWizardState.START

    /** Every allowed transition, in declaration order. */
    public val transitions: List<DeepEditorWizardTransition> =
        listOf(
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.START,
                event = DeepEditorWizardEvent.BEGIN,
                to = DeepEditorWizardState.TARGETS,
                requiredFlag = null,
                effects = listOf("load-targets"),
                note = "Wizard opens on targets",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.START,
                event = DeepEditorWizardEvent.CANCEL,
                to = DeepEditorWizardState.CANCELLED,
                requiredFlag = null,
                effects = listOf("close-wizard"),
                note = "Cancel before starting",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.TARGETS,
                event = DeepEditorWizardEvent.TARGETS_CONFIRMED,
                to = DeepEditorWizardState.OPTIONS,
                requiredFlag = null,
                effects = listOf("set:targets", "load-options"),
                note = "Targets chosen",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.TARGETS,
                event = DeepEditorWizardEvent.BACK,
                to = DeepEditorWizardState.START,
                requiredFlag = null,
                effects = listOf("show-start"),
                note = "Back to start",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.TARGETS,
                event = DeepEditorWizardEvent.CANCEL,
                to = DeepEditorWizardState.CANCELLED,
                requiredFlag = null,
                effects = listOf("close-wizard"),
                note = "Cancel at targets",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.OPTIONS,
                event = DeepEditorWizardEvent.OPTIONS_CONFIRMED,
                to = DeepEditorWizardState.REVIEW,
                requiredFlag = "targets",
                effects = listOf("set:reviewed", "build-plan"),
                note = "Options chosen and plan built",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.OPTIONS,
                event = DeepEditorWizardEvent.BACK,
                to = DeepEditorWizardState.TARGETS,
                requiredFlag = null,
                effects = listOf("show-targets"),
                note = "Back to targets",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.OPTIONS,
                event = DeepEditorWizardEvent.CANCEL,
                to = DeepEditorWizardState.CANCELLED,
                requiredFlag = null,
                effects = listOf("close-wizard"),
                note = "Cancel at options",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.REVIEW,
                event = DeepEditorWizardEvent.CONFIRM,
                to = DeepEditorWizardState.GENERATING,
                requiredFlag = "reviewed",
                effects = listOf("run-export"),
                note = "Reviewed plan starts",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.REVIEW,
                event = DeepEditorWizardEvent.EDIT_TARGETS,
                to = DeepEditorWizardState.TARGETS,
                requiredFlag = null,
                effects = listOf("clear:reviewed", "show-targets"),
                note = "Edit targets invalidates review",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.REVIEW,
                event = DeepEditorWizardEvent.EDIT_OPTIONS,
                to = DeepEditorWizardState.OPTIONS,
                requiredFlag = null,
                effects = listOf("clear:reviewed", "show-options"),
                note = "Edit options invalidates review",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.REVIEW,
                event = DeepEditorWizardEvent.BACK,
                to = DeepEditorWizardState.OPTIONS,
                requiredFlag = null,
                effects = listOf("show-options"),
                note = "Back to options",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.REVIEW,
                event = DeepEditorWizardEvent.CANCEL,
                to = DeepEditorWizardState.CANCELLED,
                requiredFlag = null,
                effects = listOf("close-wizard"),
                note = "Cancel at review",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.GENERATING,
                event = DeepEditorWizardEvent.GENERATION_DONE,
                to = DeepEditorWizardState.DONE,
                requiredFlag = null,
                effects = listOf("show-summary"),
                note = "Export finished",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.GENERATING,
                event = DeepEditorWizardEvent.GENERATION_FAILED,
                to = DeepEditorWizardState.FAILED,
                requiredFlag = null,
                effects = listOf("show-error"),
                note = "Export failed",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.GENERATING,
                event = DeepEditorWizardEvent.CANCEL,
                to = DeepEditorWizardState.CANCELLED,
                requiredFlag = null,
                effects = listOf("abort-export", "close-wizard"),
                note = "Cancel aborts generation",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.FAILED,
                event = DeepEditorWizardEvent.RETRY,
                to = DeepEditorWizardState.GENERATING,
                requiredFlag = "reviewed",
                effects = listOf("run-export"),
                note = "Retry the reviewed plan",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.FAILED,
                event = DeepEditorWizardEvent.EDIT_OPTIONS,
                to = DeepEditorWizardState.OPTIONS,
                requiredFlag = null,
                effects = listOf("clear:reviewed", "show-options"),
                note = "Fix options after failure",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.FAILED,
                event = DeepEditorWizardEvent.RESET,
                to = DeepEditorWizardState.START,
                requiredFlag = null,
                effects = listOf("clear:targets", "clear:reviewed"),
                note = "Reset the wizard",
            ),
            DeepEditorWizardTransition(
                from = DeepEditorWizardState.FAILED,
                event = DeepEditorWizardEvent.CANCEL,
                to = DeepEditorWizardState.CANCELLED,
                requiredFlag = null,
                effects = listOf("close-wizard"),
                note = "Cancel after failure",
            ),
        )

    /** Transitions leaving the given state. */
    public fun transitionsFrom(state: DeepEditorWizardState): List<DeepEditorWizardTransition> =
        transitions.filter { it.from == state }

    /** Transitions entering the given state. */
    public fun transitionsTo(state: DeepEditorWizardState): List<DeepEditorWizardTransition> =
        transitions.filter { it.to == state }

    /** Events accepted in the given state, ignoring flag guards. */
    public fun allowedEvents(state: DeepEditorWizardState): List<DeepEditorWizardEvent> =
        transitionsFrom(state).map { it.event }.distinct()

    /** Transition for a state and event pair, or null when not allowed. */
    public fun transitionFor(
        state: DeepEditorWizardState,
        event: DeepEditorWizardEvent,
    ): DeepEditorWizardTransition? = transitions.firstOrNull { it.from == state && it.event == event }

    /** States reachable from the given state, including itself. */
    public fun reachableFrom(start: DeepEditorWizardState): Set<DeepEditorWizardState> {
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
    public fun unreachableStates(): List<DeepEditorWizardState> {
        val reachable = reachableFrom(initial)
        return DeepEditorWizardState.entries.filter { it !in reachable }
    }

    /** Non-terminal states with no outgoing transition. */
    public fun deadEndStates(): List<DeepEditorWizardState> =
        DeepEditorWizardState.entries.filter { !it.terminal && transitionsFrom(it).isEmpty() }

    /** Terminal states. */
    public fun terminalStates(): List<DeepEditorWizardState> = DeepEditorWizardState.entries.filter { it.terminal }

    /**
     * Shortest event sequence moving from one state to another.
     *
     * Breadth first over the transition table, ignoring flag guards.
     * Returns an empty list when both states are equal and null when the
     * target cannot be reached at all.
     */
    public fun shortestPath(
        from: DeepEditorWizardState,
        to: DeepEditorWizardState,
    ): List<DeepEditorWizardEvent>? {
        if (from == to) return emptyList()
        val previous = mutableMapOf<DeepEditorWizardState, Pair<DeepEditorWizardState, DeepEditorWizardEvent>>()
        val seen = mutableSetOf(from)
        val queue = mutableListOf(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (transition in transitionsFrom(current)) {
                if (!seen.add(transition.to)) continue
                previous[transition.to] = current to transition.event
                if (transition.to == to) {
                    val path = mutableListOf<DeepEditorWizardEvent>()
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
    public fun progressOf(state: DeepEditorWizardState): Double {
        val last = DeepEditorWizardState.entries.size - 1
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
        val seenPairs = mutableSetOf<Pair<DeepEditorWizardState, DeepEditorWizardEvent>>()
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
 * Stateful export wizard machine with flag guards.
 */
public class DeepEditorWizardMachine(
    /** State the machine starts in. */
    start: DeepEditorWizardState = DeepEditorWizardTable.initial,
) {
    /** Current state. */
    public var state: DeepEditorWizardState = start
        private set

    private val mutableHistory = mutableListOf<DeepEditorWizardHistoryEntry>()

    /** Accepted transitions so far, in order. */
    public val history: List<DeepEditorWizardHistoryEntry> get() = mutableHistory.toList()

    private val mutableFlags = mutableSetOf<String>()

    /** Flags currently set on the machine. */
    public val flags: Set<String> get() = mutableFlags.toSet()

    /** True when the current state is terminal. */
    public fun isTerminal(): Boolean = state.terminal

    /** Phase progress of the current state between 0.0 and 1.0. */
    public fun progress(): Double = DeepEditorWizardTable.progressOf(state)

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
    public fun allowedEvents(): List<DeepEditorWizardEvent> =
        DeepEditorWizardTable
            .transitionsFrom(state)
            .filter { it.requiredFlag == null || it.requiredFlag in mutableFlags }
            .map { it.event }
            .distinct()

    /** True when firing the event now would be accepted. */
    public fun canFire(event: DeepEditorWizardEvent): Boolean {
        val transition = DeepEditorWizardTable.transitionFor(state, event) ?: return false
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
    public fun fire(event: DeepEditorWizardEvent): DeepEditorWizardFireResult {
        val from = state
        val transition =
            DeepEditorWizardTable.transitionFor(from, event)
                ?: return DeepEditorWizardFireResult(
                    accepted = false,
                    from = from,
                    to = from,
                    event = event,
                    reason = "Event " + event.label + " is not allowed in state " + from.label,
                    effects = emptyList(),
                )
        val flag = transition.requiredFlag
        if (flag != null && flag !in mutableFlags) {
            return DeepEditorWizardFireResult(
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
            DeepEditorWizardHistoryEntry(
                sequence = mutableHistory.size,
                from = from,
                event = event,
                to = transition.to,
                effects = transition.effects,
            )
        return DeepEditorWizardFireResult(
            accepted = true,
            from = from,
            to = transition.to,
            event = event,
            reason = transition.note,
            effects = transition.effects,
        )
    }

    /** Fires events in order, stopping after the first rejection. */
    public fun fireAll(events: List<DeepEditorWizardEvent>): List<DeepEditorWizardFireResult> {
        val results = mutableListOf<DeepEditorWizardFireResult>()
        for (event in events) {
            val result = fire(event)
            results += result
            if (!result.accepted) break
        }
        return results
    }

    /** Returns the machine to the initial state with no flags or history. */
    public fun reset() {
        state = DeepEditorWizardTable.initial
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
        val target = DeepEditorWizardState.entries.firstOrNull { it.name == parts[0] } ?: return false
        val recordedFlags = parts[1].split(",").filter { it.isNotEmpty() }.toSet()
        val eventNames = parts[2].split(",").filter { it.isNotEmpty() }
        val events = mutableListOf<DeepEditorWizardEvent>()
        for (name in eventNames) {
            events += DeepEditorWizardEvent.entries.firstOrNull { it.name == name } ?: return false
        }
        var cursor = DeepEditorWizardTable.initial
        val rebuilt = mutableListOf<DeepEditorWizardHistoryEntry>()
        for (event in events) {
            val transition = DeepEditorWizardTable.transitionFor(cursor, event) ?: return false
            rebuilt +=
                DeepEditorWizardHistoryEntry(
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
