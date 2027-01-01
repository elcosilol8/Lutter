package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Multi-target preview session state machine.
 *
 * Live, emulated and static previews share one lifecycle so target switches, document
 * edits and render failures never leave a stale frame presented as current.
 *
 * State of the preview session. States are listed in phase order.
 */
public enum class DeepEditorPreviewState(
    /** Human readable state label. */
    public val label: String,
    /** True when no event leaves this state. */
    public val terminal: Boolean,
) {
    /** No document open in the preview. */
    EMPTY("Empty", false),

    /** Document or backend loading. */
    LOADING("Loading", false),

    /** Live preview rendering current document. */
    LIVE("Live", false),

    /** Emulated target look rendering. */
    EMULATED("Emulated", false),

    /** Static approximation until export. */
    STATIC("Static", false),

    /** Document changed since last render. */
    STALE("Stale", false),

    /** Preview failed to render. */
    ERROR("Error", false),

    /** Preview session closed. */
    CLOSED("Closed", true),

    ;

    /** Lowercase hyphenated state identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/** Event that can move the preview session between states. */
public enum class DeepEditorPreviewEvent(
    /** Human readable event label. */
    public val label: String,
) {
    /** Document opened in preview. */
    OPEN("Open"),

    /** Loading finished. */
    LOAD_DONE("Load done"),

    /** Loading failed. */
    LOAD_FAILED("Load failed"),

    /** Active target switched. */
    TARGET_CHANGED("Target changed"),

    /** Document edited. */
    DOCUMENT_CHANGED("Document changed"),

    /** Re-render requested. */
    REFRESH("Refresh"),

    /** Render finished. */
    RENDER_DONE("Render done"),

    /** Render failed. */
    RENDER_FAILED("Render failed"),

    /** Switch to emulated rendering. */
    MODE_EMULATED("Mode emulated"),

    /** Switch to static rendering. */
    MODE_STATIC("Mode static"),

    /** Retry after failure. */
    RETRY("Retry"),

    /** Preview closed. */
    CLOSE("Close"),

    ;

    /** Lowercase hyphenated event identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One allowed transition of the preview session.
 *
 * Effects named set:flag and clear:flag mutate machine flags; every other effect is
 * recorded for the caller to perform.
 */
public data class DeepEditorPreviewTransition(
    /** State the transition leaves. */
    val from: DeepEditorPreviewState,
    /** Event that triggers the transition. */
    val event: DeepEditorPreviewEvent,
    /** State the transition enters. */
    val to: DeepEditorPreviewState,
    /** Flag that must be set, or null for no guard. */
    val requiredFlag: String?,
    /** Effects to perform, in order. */
    val effects: List<String>,
    /** Why this transition exists. */
    val note: String,
)

/** One accepted transition recorded in machine history. */
public data class DeepEditorPreviewHistoryEntry(
    /** Zero based position in history. */
    val sequence: Int,
    /** State before the transition. */
    val from: DeepEditorPreviewState,
    /** Event that fired. */
    val event: DeepEditorPreviewEvent,
    /** State after the transition. */
    val to: DeepEditorPreviewState,
    /** Effects the transition declared. */
    val effects: List<String>,
)

/** Outcome of firing one event at the machine. */
public data class DeepEditorPreviewFireResult(
    /** True when the transition was taken. */
    val accepted: Boolean,
    /** State before firing. */
    val from: DeepEditorPreviewState,
    /** State after firing; equal to from when rejected. */
    val to: DeepEditorPreviewState,
    /** Event that was fired. */
    val event: DeepEditorPreviewEvent,
    /** Explanation, especially for rejections. */
    val reason: String,
    /** Effects to perform; empty when rejected. */
    val effects: List<String>,
)

/**
 * Preview session transition table.
 */
public object DeepEditorPreviewTable {
    /** State a fresh machine starts in. */
    public val initial: DeepEditorPreviewState = DeepEditorPreviewState.EMPTY

    /** Every allowed transition, in declaration order. */
    public val transitions: List<DeepEditorPreviewTransition> =
        listOf(
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.EMPTY,
                event = DeepEditorPreviewEvent.OPEN,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("set:document", "load-backend"),
                note = "Opening loads the backend",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.EMPTY,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close empty preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LOADING,
                event = DeepEditorPreviewEvent.LOAD_DONE,
                to = DeepEditorPreviewState.LIVE,
                requiredFlag = "document",
                effects = listOf("set:rendered", "render-frame"),
                note = "Load completes into live preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LOADING,
                event = DeepEditorPreviewEvent.LOAD_FAILED,
                to = DeepEditorPreviewState.ERROR,
                requiredFlag = null,
                effects = listOf("report-error"),
                note = "Load failure surfaces",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LOADING,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close while loading",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LIVE,
                event = DeepEditorPreviewEvent.DOCUMENT_CHANGED,
                to = DeepEditorPreviewState.STALE,
                requiredFlag = null,
                effects = listOf("mark-stale"),
                note = "Edits mark the frame stale",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LIVE,
                event = DeepEditorPreviewEvent.TARGET_CHANGED,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Target switch reloads",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LIVE,
                event = DeepEditorPreviewEvent.MODE_EMULATED,
                to = DeepEditorPreviewState.EMULATED,
                requiredFlag = null,
                effects = listOf("render-frame"),
                note = "Switch to emulation",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LIVE,
                event = DeepEditorPreviewEvent.MODE_STATIC,
                to = DeepEditorPreviewState.STATIC,
                requiredFlag = null,
                effects = listOf("render-frame"),
                note = "Switch to static",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LIVE,
                event = DeepEditorPreviewEvent.RENDER_FAILED,
                to = DeepEditorPreviewState.ERROR,
                requiredFlag = null,
                effects = listOf("report-error"),
                note = "Render failure surfaces",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.LIVE,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close live preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.EMULATED,
                event = DeepEditorPreviewEvent.DOCUMENT_CHANGED,
                to = DeepEditorPreviewState.STALE,
                requiredFlag = null,
                effects = listOf("mark-stale"),
                note = "Edits mark emulation stale",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.EMULATED,
                event = DeepEditorPreviewEvent.TARGET_CHANGED,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Target switch reloads",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.EMULATED,
                event = DeepEditorPreviewEvent.REFRESH,
                to = DeepEditorPreviewState.LIVE,
                requiredFlag = null,
                effects = listOf("render-frame"),
                note = "Refresh returns to live",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.EMULATED,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close emulated preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STATIC,
                event = DeepEditorPreviewEvent.DOCUMENT_CHANGED,
                to = DeepEditorPreviewState.STALE,
                requiredFlag = null,
                effects = listOf("mark-stale"),
                note = "Edits mark static frame stale",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STATIC,
                event = DeepEditorPreviewEvent.REFRESH,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Refresh reloads static preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STATIC,
                event = DeepEditorPreviewEvent.TARGET_CHANGED,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Target switch reloads",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STATIC,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close static preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STALE,
                event = DeepEditorPreviewEvent.REFRESH,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend", "render-frame"),
                note = "Refresh re-renders",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STALE,
                event = DeepEditorPreviewEvent.RENDER_DONE,
                to = DeepEditorPreviewState.LIVE,
                requiredFlag = null,
                effects = listOf("set:rendered"),
                note = "Background render caught up",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STALE,
                event = DeepEditorPreviewEvent.TARGET_CHANGED,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Target switch reloads",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.STALE,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close stale preview",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.ERROR,
                event = DeepEditorPreviewEvent.RETRY,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Retry reloads",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.ERROR,
                event = DeepEditorPreviewEvent.TARGET_CHANGED,
                to = DeepEditorPreviewState.LOADING,
                requiredFlag = null,
                effects = listOf("load-backend"),
                note = "Switching target may recover",
            ),
            DeepEditorPreviewTransition(
                from = DeepEditorPreviewState.ERROR,
                event = DeepEditorPreviewEvent.CLOSE,
                to = DeepEditorPreviewState.CLOSED,
                requiredFlag = null,
                effects = listOf("release-preview"),
                note = "Close failed preview",
            ),
        )

    /** Transitions leaving the given state. */
    public fun transitionsFrom(state: DeepEditorPreviewState): List<DeepEditorPreviewTransition> =
        transitions.filter { it.from == state }

    /** Transitions entering the given state. */
    public fun transitionsTo(state: DeepEditorPreviewState): List<DeepEditorPreviewTransition> =
        transitions.filter { it.to == state }

    /** Events accepted in the given state, ignoring flag guards. */
    public fun allowedEvents(state: DeepEditorPreviewState): List<DeepEditorPreviewEvent> =
        transitionsFrom(state).map { it.event }.distinct()

    /** Transition for a state and event pair, or null when not allowed. */
    public fun transitionFor(
        state: DeepEditorPreviewState,
        event: DeepEditorPreviewEvent,
    ): DeepEditorPreviewTransition? = transitions.firstOrNull { it.from == state && it.event == event }

    /** States reachable from the given state, including itself. */
    public fun reachableFrom(start: DeepEditorPreviewState): Set<DeepEditorPreviewState> {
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
    public fun unreachableStates(): List<DeepEditorPreviewState> {
        val reachable = reachableFrom(initial)
        return DeepEditorPreviewState.entries.filter { it !in reachable }
    }

    /** Non-terminal states with no outgoing transition. */
    public fun deadEndStates(): List<DeepEditorPreviewState> =
        DeepEditorPreviewState.entries.filter { !it.terminal && transitionsFrom(it).isEmpty() }

    /** Terminal states. */
    public fun terminalStates(): List<DeepEditorPreviewState> = DeepEditorPreviewState.entries.filter { it.terminal }

    /**
     * Shortest event sequence moving from one state to another.
     *
     * Breadth first over the transition table, ignoring flag guards.
     * Returns an empty list when both states are equal and null when the
     * target cannot be reached at all.
     */
    public fun shortestPath(
        from: DeepEditorPreviewState,
        to: DeepEditorPreviewState,
    ): List<DeepEditorPreviewEvent>? {
        if (from == to) return emptyList()
        val previous = mutableMapOf<DeepEditorPreviewState, Pair<DeepEditorPreviewState, DeepEditorPreviewEvent>>()
        val seen = mutableSetOf(from)
        val queue = mutableListOf(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (transition in transitionsFrom(current)) {
                if (!seen.add(transition.to)) continue
                previous[transition.to] = current to transition.event
                if (transition.to == to) {
                    val path = mutableListOf<DeepEditorPreviewEvent>()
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
    public fun progressOf(state: DeepEditorPreviewState): Double {
        val last = DeepEditorPreviewState.entries.size - 1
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
        val seenPairs = mutableSetOf<Pair<DeepEditorPreviewState, DeepEditorPreviewEvent>>()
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
 * Stateful preview session machine with flag guards.
 */
public class DeepEditorPreviewMachine(
    /** State the machine starts in. */
    start: DeepEditorPreviewState = DeepEditorPreviewTable.initial,
) {
    /** Current state. */
    public var state: DeepEditorPreviewState = start
        private set

    private val mutableHistory = mutableListOf<DeepEditorPreviewHistoryEntry>()

    /** Accepted transitions so far, in order. */
    public val history: List<DeepEditorPreviewHistoryEntry> get() = mutableHistory.toList()

    private val mutableFlags = mutableSetOf<String>()

    /** Flags currently set on the machine. */
    public val flags: Set<String> get() = mutableFlags.toSet()

    /** True when the current state is terminal. */
    public fun isTerminal(): Boolean = state.terminal

    /** Phase progress of the current state between 0.0 and 1.0. */
    public fun progress(): Double = DeepEditorPreviewTable.progressOf(state)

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
    public fun allowedEvents(): List<DeepEditorPreviewEvent> =
        DeepEditorPreviewTable
            .transitionsFrom(state)
            .filter { it.requiredFlag == null || it.requiredFlag in mutableFlags }
            .map { it.event }
            .distinct()

    /** True when firing the event now would be accepted. */
    public fun canFire(event: DeepEditorPreviewEvent): Boolean {
        val transition = DeepEditorPreviewTable.transitionFor(state, event) ?: return false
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
    public fun fire(event: DeepEditorPreviewEvent): DeepEditorPreviewFireResult {
        val from = state
        val transition =
            DeepEditorPreviewTable.transitionFor(from, event)
                ?: return DeepEditorPreviewFireResult(
                    accepted = false,
                    from = from,
                    to = from,
                    event = event,
                    reason = "Event " + event.label + " is not allowed in state " + from.label,
                    effects = emptyList(),
                )
        val flag = transition.requiredFlag
        if (flag != null && flag !in mutableFlags) {
            return DeepEditorPreviewFireResult(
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
            DeepEditorPreviewHistoryEntry(
                sequence = mutableHistory.size,
                from = from,
                event = event,
                to = transition.to,
                effects = transition.effects,
            )
        return DeepEditorPreviewFireResult(
            accepted = true,
            from = from,
            to = transition.to,
            event = event,
            reason = transition.note,
            effects = transition.effects,
        )
    }

    /** Fires events in order, stopping after the first rejection. */
    public fun fireAll(events: List<DeepEditorPreviewEvent>): List<DeepEditorPreviewFireResult> {
        val results = mutableListOf<DeepEditorPreviewFireResult>()
        for (event in events) {
            val result = fire(event)
            results += result
            if (!result.accepted) break
        }
        return results
    }

    /** Returns the machine to the initial state with no flags or history. */
    public fun reset() {
        state = DeepEditorPreviewTable.initial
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
        val target = DeepEditorPreviewState.entries.firstOrNull { it.name == parts[0] } ?: return false
        val recordedFlags = parts[1].split(",").filter { it.isNotEmpty() }.toSet()
        val eventNames = parts[2].split(",").filter { it.isNotEmpty() }
        val events = mutableListOf<DeepEditorPreviewEvent>()
        for (name in eventNames) {
            events += DeepEditorPreviewEvent.entries.firstOrNull { it.name == name } ?: return false
        }
        var cursor = DeepEditorPreviewTable.initial
        val rebuilt = mutableListOf<DeepEditorPreviewHistoryEntry>()
        for (event in events) {
            val transition = DeepEditorPreviewTable.transitionFor(cursor, event) ?: return false
            rebuilt +=
                DeepEditorPreviewHistoryEntry(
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
