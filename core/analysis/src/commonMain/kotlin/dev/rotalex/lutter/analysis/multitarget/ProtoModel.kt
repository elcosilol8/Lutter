package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Kind of visual transition used when a prototype moves between screens.
 */
public enum class ProtoTransitionKind {
    NONE,
    FADE,
    SLIDE_LEFT,
    SLIDE_RIGHT,
    SLIDE_UP,
    SLIDE_DOWN,
    SCALE,
    SHARED_ELEMENT,
    MODAL_SHEET,
    DIALOG,
    FLIP,
    CROSS_FADE_THROUGH,
}

/**
 * Direction of travel implied by a navigation operation.
 */
public enum class ProtoDirection {
    FORWARD,
    BACKWARD,
    LATERAL,
    UPWARD,
    NONE,
}

/**
 * User gesture or system event that can fire a prototype edge.
 */
public enum class ProtoTrigger {
    TAP,
    LONG_PRESS,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    SWIPE_UP,
    SWIPE_DOWN,
    SUBMIT,
    CHANGE,
    TIMER,
    DEEP_LINK,
    BACK,
    SYSTEM,
    CUSTOM,
}

/**
 * How a navigation action mutates the back stack.
 */
public enum class ProtoNavMode {
    PUSH,
    REPLACE,
    POP,
    POP_TO,
    RESET_TO,
    SINGLE_TOP,
    MODAL,
    TAB,
}

/**
 * Severity of a prototype diagnostic.
 */
public enum class ProtoSeverity {
    INFO,
    WARNING,
    ERROR,
}

/**
 * Runtime value held by a prototype variable.
 */
public sealed interface ProtoValue {
    /**
     * Text value.
     */
    public data class Text(
        val value: String,
    ) : ProtoValue

    /**
     * Numeric value.
     */
    public data class Number(
        val value: Double,
    ) : ProtoValue

    /**
     * Boolean value.
     */
    public data class Bool(
        val value: Boolean,
    ) : ProtoValue

    /**
     * Absent value.
     */
    public data object Null : ProtoValue

    /**
     * Converts this value to a display string.
     */
    public fun display(): String =
        when (this) {
            is Text -> value
            is Number -> if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
            is Bool -> value.toString()
            Null -> ""
        }

    /**
     * Returns true when this value is considered truthy by guards.
     */
    public fun truthy(): Boolean =
        when (this) {
            is Bool -> value
            is Number -> value != 0.0
            is Text -> value.isNotEmpty() && value != "false"
            Null -> false
        }

    /**
     * Returns the numeric view of this value, or null when not numeric.
     */
    public fun asNumber(): Double? =
        when (this) {
            is Number -> value
            is Text -> value.toDoubleOrNull()
            is Bool -> if (value) 1.0 else 0.0
            Null -> null
        }
}

/**
 * Converts an IR value into a prototype runtime value.
 */
public fun MtValue.toProtoValue(): ProtoValue =
    when (this) {
        is MtValue.Text -> {
            ProtoValue.Text(value)
        }

        is MtValue.Number -> {
            ProtoValue.Number(value)
        }

        is MtValue.Bool -> {
            ProtoValue.Bool(value)
        }

        is MtValue.Color -> {
            ProtoValue.Number(argb.toDouble())
        }

        is MtValue.TokenRef -> {
            ProtoValue.Text(name)
        }

        is MtValue.Binding -> {
            ProtoValue.Text(path)
        }

        is MtValue.ListValue -> {
            ProtoValue.Text(items.joinToString(",") { it.toProtoValue().display() })
        }

        is MtValue.MapValue -> {
            ProtoValue.Text(
                entries.entries.sortedBy { it.key }.joinToString(",") {
                    it.key + "=" +
                        it.value.toProtoValue().display()
                },
            )
        }

        MtValue.Null -> {
            ProtoValue.Null
        }
    }

/**
 * Declaration of a mutable prototype variable.
 */
public data class ProtoVariable(
    val name: String,
    val initial: ProtoValue = ProtoValue.Null,
    val persistent: Boolean = false,
    val description: String = "",
) {
    /**
     * Returns true when the name is a valid guard identifier.
     */
    public fun hasValidName(): Boolean =
        name.isNotEmpty() && name.all { it.isLetterOrDigit() || it == '_' } && !name.first().isDigit()
}

/**
 * Action executed when a prototype edge fires or a node is activated.
 */
public sealed interface ProtoAction {
    /**
     * Navigates to a screen using the given stack mode.
     */
    public data class Navigate(
        val screenId: String,
        val mode: ProtoNavMode = ProtoNavMode.PUSH,
        val transition: ProtoTransitionKind = ProtoTransitionKind.SLIDE_LEFT,
        val arguments: Map<String, ProtoValue> = emptyMap(),
    ) : ProtoAction

    /**
     * Pops the current screen, optionally returning a result value.
     */
    public data class Back(
        val result: ProtoValue = ProtoValue.Null,
    ) : ProtoAction

    /**
     * Assigns a variable.
     */
    public data class SetVariable(
        val name: String,
        val value: ProtoValue,
    ) : ProtoAction

    /**
     * Toggles a boolean variable.
     */
    public data class ToggleVariable(
        val name: String,
    ) : ProtoAction

    /**
     * Adds a delta to a numeric variable, clamped when bounds are present.
     */
    public data class IncrementVariable(
        val name: String,
        val delta: Double = 1.0,
        val min: Double? = null,
        val max: Double? = null,
    ) : ProtoAction

    /**
     * Appends text to a text variable, optionally with a separator.
     */
    public data class AppendText(
        val name: String,
        val text: String,
        val separator: String = "",
    ) : ProtoAction

    /**
     * Shows a transient message in the preview.
     */
    public data class ShowMessage(
        val text: String,
    ) : ProtoAction

    /**
     * Opens an external destination identified by name, never fetched by the preview.
     */
    public data class OpenExternal(
        val destination: String,
    ) : ProtoAction

    /**
     * Opens a dialog node hosted by the current screen.
     */
    public data class OpenDialog(
        val nodeId: String,
    ) : ProtoAction

    /**
     * Closes the topmost dialog.
     */
    public data object CloseDialog : ProtoAction

    /**
     * Selects a tab identified by screen id without growing the stack.
     */
    public data class SelectTab(
        val screenId: String,
    ) : ProtoAction

    /**
     * Runs several actions in order as one step.
     */
    public data class Sequence(
        val actions: List<ProtoAction>,
    ) : ProtoAction

    /**
     * Runs one branch depending on a guard expression.
     */
    public data class Conditional(
        val guard: String,
        val thenActions: List<ProtoAction>,
        val elseActions: List<ProtoAction> = emptyList(),
    ) : ProtoAction

    /**
     * Waits in simulated time before the following actions in a sequence.
     */
    public data class Delay(
        val millis: Long,
    ) : ProtoAction

    /**
     * Resets variables to their declared initial values.
     */
    public data object ResetVariables : ProtoAction

    /**
     * Returns every screen id this action can navigate to, recursively.
     */
    public fun navigationTargets(): List<String> =
        when (this) {
            is Navigate -> {
                listOf(screenId)
            }

            is SelectTab -> {
                listOf(screenId)
            }

            is Sequence -> {
                actions.flatMap { it.navigationTargets() }
            }

            is Conditional -> {
                thenActions.flatMap { it.navigationTargets() } +
                    elseActions.flatMap { it.navigationTargets() }
            }

            else -> {
                emptyList()
            }
        }

    /**
     * Returns every variable name this action reads or writes, recursively.
     */
    public fun touchedVariables(): Set<String> =
        when (this) {
            is SetVariable -> {
                setOf(name)
            }

            is ToggleVariable -> {
                setOf(name)
            }

            is IncrementVariable -> {
                setOf(name)
            }

            is AppendText -> {
                setOf(name)
            }

            is Sequence -> {
                actions.flatMap { it.touchedVariables() }.toSet()
            }

            is Conditional -> {
                thenActions.flatMap { it.touchedVariables() }.toSet() +
                    elseActions.flatMap { it.touchedVariables() }.toSet()
            }

            else -> {
                emptySet()
            }
        }
}

/**
 * One screen as a vertex of the prototype graph.
 */
public data class ProtoScreenNode(
    val screenId: String,
    val name: String,
    val route: String = "",
    val isEntry: Boolean = false,
    val isTerminal: Boolean = false,
    val tags: Set<String> = emptySet(),
    val nodeIds: List<String> = emptyList(),
) {
    /**
     * Route pattern segments, ignoring empty segments.
     */
    public fun routeSegments(): List<String> = route.split('/').filter { it.isNotEmpty() }

    /**
     * Names of path parameters declared by the route pattern.
     */
    public fun routeParameters(): List<String> =
        routeSegments()
            .filter { it.startsWith("{") && it.endsWith("}") }
            .map { it.drop(1).dropLast(1).substringBefore(':') }
}

/**
 * Directed edge between two prototype screens.
 */
public data class ProtoEdge(
    val id: String,
    val fromScreenId: String,
    val toScreenId: String,
    val trigger: ProtoTrigger = ProtoTrigger.TAP,
    val sourceNodeId: String? = null,
    val actionName: String = "",
    val guard: String = "",
    val transition: ProtoTransitionKind = ProtoTransitionKind.SLIDE_LEFT,
    val mode: ProtoNavMode = ProtoNavMode.PUSH,
    val label: String = "",
    val actions: List<ProtoAction> = emptyList(),
) {
    /**
     * Returns true when the edge loops back to its own screen.
     */
    public fun isSelfLoop(): Boolean = fromScreenId == toScreenId

    /**
     * Returns true when a guard must pass before this edge can fire.
     */
    public fun isGuarded(): Boolean = guard.isNotBlank()
}

/**
 * Complete prototype: screens, edges, variables and entry point.
 */
public data class ProtoGraph(
    val documentId: String,
    val name: String,
    val screens: List<ProtoScreenNode> = emptyList(),
    val edges: List<ProtoEdge> = emptyList(),
    val variables: List<ProtoVariable> = emptyList(),
    val entryScreenId: String = "",
) {
    /**
     * Looks up a screen by id.
     */
    public fun screen(id: String): ProtoScreenNode? = screens.firstOrNull { it.screenId == id }

    /**
     * Outgoing edges of a screen in declaration order.
     */
    public fun outgoing(screenId: String): List<ProtoEdge> = edges.filter { it.fromScreenId == screenId }

    /**
     * Incoming edges of a screen in declaration order.
     */
    public fun incoming(screenId: String): List<ProtoEdge> = edges.filter { it.toScreenId == screenId }

    /**
     * Effective entry screen: explicit entry, flagged entry, then first screen.
     */
    public fun entry(): ProtoScreenNode? =
        screen(entryScreenId)
            ?: screens.firstOrNull { it.isEntry }
            ?: screens.firstOrNull()

    /**
     * Initial variable values keyed by name.
     */
    public fun initialVariables(): Map<String, ProtoValue> = variables.associate { it.name to it.initial }

    /**
     * Returns a copy with an edge appended, replacing any edge with the same id.
     */
    public fun withEdge(edge: ProtoEdge): ProtoGraph = copy(edges = edges.filter { it.id != edge.id } + edge)

    /**
     * Returns a copy without the given edge.
     */
    public fun withoutEdge(edgeId: String): ProtoGraph = copy(edges = edges.filter { it.id != edgeId })

    /**
     * Returns a copy without a screen and every edge touching it.
     */
    public fun withoutScreen(screenId: String): ProtoGraph =
        copy(
            screens = screens.filter { it.screenId != screenId },
            edges = edges.filter { it.fromScreenId != screenId && it.toScreenId != screenId },
        )
}

/**
 * Finding produced by prototype validation or simulation.
 */
public data class ProtoDiagnostic(
    val code: String,
    val severity: ProtoSeverity,
    val message: String,
    val screenId: String? = null,
    val edgeId: String? = null,
    val nodeId: MtId? = null,
) {
    /**
     * Returns true when this diagnostic blocks a trustworthy preview.
     */
    public fun isBlocking(): Boolean = severity == ProtoSeverity.ERROR
}

/**
 * One entry of the preview back stack.
 */
public data class ProtoStackEntry(
    val screenId: String,
    val arguments: Map<String, ProtoValue> = emptyMap(),
    val enteredAtStep: Int = 0,
    val viaEdgeId: String? = null,
    val modal: Boolean = false,
)

/**
 * Immutable state of an interactive preview session.
 */
public data class ProtoState(
    val stack: List<ProtoStackEntry> = emptyList(),
    val variables: Map<String, ProtoValue> = emptyMap(),
    val dialogs: List<String> = emptyList(),
    val selectedTab: String? = null,
    val step: Int = 0,
    val simulatedMillis: Long = 0,
    val lastMessage: String = "",
    val lastResult: ProtoValue = ProtoValue.Null,
    val finished: Boolean = false,
) {
    /**
     * Current screen id, or null when the stack is empty.
     */
    public fun currentScreenId(): String? = stack.lastOrNull()?.screenId

    /**
     * Depth of the back stack.
     */
    public fun depth(): Int = stack.size

    /**
     * Returns true when a back operation would pop a screen.
     */
    public fun canGoBack(): Boolean = dialogs.isNotEmpty() || stack.size > 1

    /**
     * Reads a variable, defaulting to null value.
     */
    public fun variable(name: String): ProtoValue = variables[name] ?: ProtoValue.Null
}

/**
 * Event fed into the preview state machine.
 */
public sealed interface ProtoEvent {
    /**
     * Activates a node on the current screen.
     */
    public data class ActivateNode(
        val nodeId: String,
    ) : ProtoEvent

    /**
     * Fires a specific edge by id.
     */
    public data class FireEdge(
        val edgeId: String,
    ) : ProtoEvent

    /**
     * Navigates directly to a screen, as a deep link or tab bar would.
     */
    public data class GoTo(
        val screenId: String,
        val mode: ProtoNavMode = ProtoNavMode.PUSH,
    ) : ProtoEvent

    /**
     * Opens a route string, matching path parameters and query values.
     */
    public data class OpenRoute(
        val route: String,
    ) : ProtoEvent

    /**
     * System back gesture.
     */
    public data object Back : ProtoEvent

    /**
     * Runs an ad hoc action list.
     */
    public data class RunActions(
        val actions: List<ProtoAction>,
    ) : ProtoEvent

    /**
     * Sets a variable from an external control such as a form field.
     */
    public data class SetVariable(
        val name: String,
        val value: ProtoValue,
    ) : ProtoEvent

    /**
     * Advances simulated time, firing due timer edges.
     */
    public data class AdvanceTime(
        val millis: Long,
    ) : ProtoEvent

    /**
     * Restarts the preview at the entry screen.
     */
    public data object Restart : ProtoEvent
}

/**
 * Side effect emitted by a preview step for the host to render or log.
 */
public sealed interface ProtoEffect {
    /**
     * Screen changed with the given transition.
     */
    public data class Navigated(
        val fromScreenId: String?,
        val toScreenId: String,
        val transition: ProtoTransitionKind,
        val direction: ProtoDirection,
    ) : ProtoEffect

    /**
     * Variable changed value.
     */
    public data class VariableChanged(
        val name: String,
        val oldValue: ProtoValue,
        val newValue: ProtoValue,
    ) : ProtoEffect

    /**
     * Transient message requested.
     */
    public data class Message(
        val text: String,
    ) : ProtoEffect

    /**
     * External destination requested; the preview never opens it itself.
     */
    public data class External(
        val destination: String,
    ) : ProtoEffect

    /**
     * Dialog opened or closed.
     */
    public data class DialogChanged(
        val nodeId: String,
        val opened: Boolean,
    ) : ProtoEffect

    /**
     * Edge was blocked by its guard.
     */
    public data class GuardBlocked(
        val edgeId: String,
        val guard: String,
    ) : ProtoEffect

    /**
     * Event could not be applied; carries the reason.
     */
    public data class Rejected(
        val reason: String,
    ) : ProtoEffect

    /**
     * Preview reached a terminal screen or emptied its stack.
     */
    public data class Finished(
        val screenId: String?,
    ) : ProtoEffect
}

/**
 * Result of one preview step: new state plus emitted effects.
 */
public data class ProtoStepResult(
    val state: ProtoState,
    val effects: List<ProtoEffect> = emptyList(),
    val diagnostics: List<ProtoDiagnostic> = emptyList(),
) {
    /**
     * Returns true when the step was rejected without changing screens.
     */
    public fun wasRejected(): Boolean = effects.any { it is ProtoEffect.Rejected }
}

/**
 * Recorded step in a preview session history.
 */
public data class ProtoHistoryEntry(
    val step: Int,
    val eventDescription: String,
    val fromScreenId: String?,
    val toScreenId: String?,
    val effects: List<ProtoEffect> = emptyList(),
)

/**
 * Human readable description of an event, used in history and replay logs.
 */
public fun ProtoEvent.describe(): String =
    when (this) {
        is ProtoEvent.ActivateNode -> "activate:" + nodeId
        is ProtoEvent.FireEdge -> "edge:" + edgeId
        is ProtoEvent.GoTo -> "goto:" + screenId + ":" + mode.name
        is ProtoEvent.OpenRoute -> "route:" + route
        ProtoEvent.Back -> "back"
        is ProtoEvent.RunActions -> "actions:" + actions.size
        is ProtoEvent.SetVariable -> "set:" + name + "=" + value.display()
        is ProtoEvent.AdvanceTime -> "time:" + millis
        ProtoEvent.Restart -> "restart"
    }
