package dev.rotalex.lutter.analysis.multitarget

/**
 * Interactive preview as a pure state machine over a prototype graph.
 *
 * Every event maps an immutable state to a new state plus effects, so a
 * session can be replayed, undone and asserted deterministically.
 */
public class ProtoPreview(
    public val graph: ProtoGraph,
) {
    /**
     * Initial state at the entry screen with declared variables.
     */
    public fun initialState(): ProtoState {
        val entry = graph.entry()
        return ProtoState(
            stack = if (entry == null) emptyList() else listOf(ProtoStackEntry(entry.screenId, enteredAtStep = 0)),
            variables = graph.initialVariables(),
            selectedTab = entry?.screenId,
            finished = entry == null,
        )
    }

    /**
     * Applies one event to a state.
     */
    public fun step(
        state: ProtoState,
        event: ProtoEvent,
    ): ProtoStepResult {
        val effects = mutableListOf<ProtoEffect>()
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        var next = state.copy(step = state.step + 1)
        when (event) {
            is ProtoEvent.ActivateNode -> {
                next = activateNode(next, event.nodeId, effects, diagnostics)
            }

            is ProtoEvent.FireEdge -> {
                next = fireEdgeById(next, event.edgeId, effects, diagnostics)
            }

            is ProtoEvent.GoTo -> {
                next =
                    navigate(
                        next,
                        event.screenId,
                        event.mode,
                        ProtoTransitionKind.SLIDE_LEFT,
                        emptyMap(),
                        null,
                        effects,
                        diagnostics,
                    )
            }

            is ProtoEvent.OpenRoute -> {
                next = openRoute(next, event.route, effects, diagnostics)
            }

            ProtoEvent.Back -> {
                next = goBack(next, ProtoValue.Null, effects)
            }

            is ProtoEvent.RunActions -> {
                next = runActions(next, event.actions, effects, diagnostics)
            }

            is ProtoEvent.SetVariable -> {
                next = setVariable(next, event.name, event.value, effects)
            }

            is ProtoEvent.AdvanceTime -> {
                next = advanceTime(next, event.millis, effects, diagnostics)
            }

            ProtoEvent.Restart -> {
                next = initialState().copy(step = state.step + 1)
                graph.entry()?.let {
                    effects +=
                        ProtoEffect.Navigated(
                            state.currentScreenId(),
                            it.screenId,
                            ProtoTransitionKind.FADE,
                            ProtoDirection.NONE,
                        )
                }
            }
        }
        val current = next.currentScreenId()
        val screen = current?.let { graph.screen(it) }
        if ((screen != null && screen.isTerminal) || next.stack.isEmpty()) {
            if (!next.finished) effects += ProtoEffect.Finished(current)
            next = next.copy(finished = true)
        }
        return ProtoStepResult(next, effects, diagnostics)
    }

    /**
     * Runs a whole event script, returning every intermediate result.
     */
    public fun runScript(
        events: List<ProtoEvent>,
        from: ProtoState = initialState(),
    ): List<ProtoStepResult> {
        val results = mutableListOf<ProtoStepResult>()
        var state = from
        for (event in events) {
            val result = step(state, event)
            results += result
            state = result.state
        }
        return results
    }

    /**
     * Edges the user can fire from the current screen right now.
     */
    public fun availableEdges(state: ProtoState): List<ProtoEdge> {
        val current = state.currentScreenId() ?: return emptyList()
        return graph.outgoing(current).filter { evaluateGuard(it.guard, state.variables) }
    }

    /**
     * Edges present on the current screen but blocked by guards.
     */
    public fun blockedEdges(state: ProtoState): List<ProtoEdge> {
        val current = state.currentScreenId() ?: return emptyList()
        return graph.outgoing(current).filter { !evaluateGuard(it.guard, state.variables) }
    }

    private fun activateNode(
        state: ProtoState,
        nodeId: String,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        val current =
            state.currentScreenId()
                ?: return reject(state, effects, "no current screen")
        val candidates = graph.outgoing(current).filter { it.sourceNodeId == nodeId }
        if (candidates.isEmpty()) {
            diagnostics +=
                ProtoDiagnostic(
                    code = "PROTO_NODE_NO_EDGE",
                    severity = ProtoSeverity.WARNING,
                    message = "Node " + nodeId + " has no outgoing edge on screen " + current,
                    screenId = current,
                )
            return reject(state, effects, "node has no navigation edge")
        }
        val edge = candidates.firstOrNull { evaluateGuard(it.guard, state.variables) }
        if (edge == null) {
            for (blocked in candidates) effects += ProtoEffect.GuardBlocked(blocked.id, blocked.guard)
            return state
        }
        return fireEdge(state, edge, effects, diagnostics)
    }

    private fun fireEdgeById(
        state: ProtoState,
        edgeId: String,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        val edge =
            graph.edges.firstOrNull { it.id == edgeId }
                ?: return reject(state, effects, "unknown edge " + edgeId)
        if (edge.fromScreenId != state.currentScreenId()) {
            return reject(state, effects, "edge " + edgeId + " does not start on the current screen")
        }
        if (!evaluateGuard(edge.guard, state.variables)) {
            effects += ProtoEffect.GuardBlocked(edge.id, edge.guard)
            return state
        }
        return fireEdge(state, edge, effects, diagnostics)
    }

    private fun fireEdge(
        state: ProtoState,
        edge: ProtoEdge,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        var next = state
        if (edge.actions.isNotEmpty()) {
            next = runActions(next, edge.actions, effects, diagnostics)
            if (next.currentScreenId() != state.currentScreenId()) return next
        }
        return navigate(next, edge.toScreenId, edge.mode, edge.transition, emptyMap(), edge.id, effects, diagnostics)
    }

    private fun openRoute(
        state: ProtoState,
        route: String,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        val match =
            matchRoutePattern(route, graph.screens)
                ?: return reject(state, effects, "no screen matches route " + route)
        val arguments = match.parameters + match.query
        var next = state
        for ((name, value) in arguments) {
            next = setVariable(next, name, value, effects)
        }
        return navigate(
            next,
            match.screen.screenId,
            ProtoNavMode.PUSH,
            ProtoTransitionKind.FADE,
            arguments,
            null,
            effects,
            diagnostics,
        )
    }

    private fun advanceTime(
        state: ProtoState,
        millis: Long,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        var next = state.copy(simulatedMillis = state.simulatedMillis + millis.coerceAtLeast(0))
        val current = next.currentScreenId() ?: return next
        val timer =
            graph
                .outgoing(current)
                .firstOrNull { it.trigger == ProtoTrigger.TIMER && evaluateGuard(it.guard, next.variables) }
        if (timer != null) {
            next = fireEdge(next, timer, effects, diagnostics)
        }
        return next
    }

    private fun reject(
        state: ProtoState,
        effects: MutableList<ProtoEffect>,
        reason: String,
    ): ProtoState {
        effects += ProtoEffect.Rejected(reason)
        return state
    }

    private fun setVariable(
        state: ProtoState,
        name: String,
        value: ProtoValue,
        effects: MutableList<ProtoEffect>,
    ): ProtoState {
        val old = state.variables[name] ?: ProtoValue.Null
        if (old != value) effects += ProtoEffect.VariableChanged(name, old, value)
        return state.copy(variables = state.variables + (name to value))
    }

    private fun goBack(
        state: ProtoState,
        result: ProtoValue,
        effects: MutableList<ProtoEffect>,
    ): ProtoState {
        if (state.dialogs.isNotEmpty()) {
            val dialog = state.dialogs.last()
            effects += ProtoEffect.DialogChanged(dialog, false)
            return state.copy(dialogs = state.dialogs.dropLast(1), lastResult = result)
        }
        if (state.stack.size <= 1) {
            return reject(state, effects, "back stack is at its root")
        }
        val from = state.currentScreenId()
        val stack = state.stack.dropLast(1)
        val to = stack.last().screenId
        effects += ProtoEffect.Navigated(from, to, ProtoTransitionKind.SLIDE_RIGHT, ProtoDirection.BACKWARD)
        return state.copy(stack = stack, lastResult = result, finished = false)
    }

    private fun navigate(
        state: ProtoState,
        screenId: String,
        mode: ProtoNavMode,
        transition: ProtoTransitionKind,
        arguments: Map<String, ProtoValue>,
        viaEdgeId: String?,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        val target = graph.screen(screenId)
        if (target == null) {
            diagnostics +=
                ProtoDiagnostic(
                    code = "PROTO_UNKNOWN_SCREEN",
                    severity = ProtoSeverity.ERROR,
                    message = "Navigation target " + screenId + " does not exist",
                    screenId = screenId,
                )
            return reject(state, effects, "unknown screen " + screenId)
        }
        val from = state.currentScreenId()
        val entry =
            ProtoStackEntry(
                screenId = screenId,
                arguments = arguments,
                enteredAtStep = state.step,
                viaEdgeId = viaEdgeId,
                modal = mode == ProtoNavMode.MODAL,
            )
        val stack =
            when (mode) {
                ProtoNavMode.PUSH, ProtoNavMode.MODAL -> {
                    state.stack + entry
                }

                ProtoNavMode.REPLACE -> {
                    state.stack.dropLast(1) + entry
                }

                ProtoNavMode.RESET_TO -> {
                    listOf(entry)
                }

                ProtoNavMode.SINGLE_TOP -> {
                    if (from == screenId) state.stack.dropLast(1) + entry else state.stack + entry
                }

                ProtoNavMode.TAB -> {
                    val existing = state.stack.indexOfLast { it.screenId == screenId }
                    if (existing >= 0) state.stack.take(existing + 1) else listOf(entry)
                }

                ProtoNavMode.POP -> {
                    state.stack.dropLast(1).ifEmpty { listOf(entry) }
                }

                ProtoNavMode.POP_TO -> {
                    val existing = state.stack.indexOfLast { it.screenId == screenId }
                    if (existing >= 0) state.stack.take(existing + 1) else state.stack + entry
                }
            }
        val direction =
            when (mode) {
                ProtoNavMode.POP, ProtoNavMode.POP_TO -> ProtoDirection.BACKWARD
                ProtoNavMode.TAB -> ProtoDirection.LATERAL
                ProtoNavMode.MODAL -> ProtoDirection.UPWARD
                ProtoNavMode.RESET_TO -> ProtoDirection.NONE
                else -> ProtoDirection.FORWARD
            }
        effects += ProtoEffect.Navigated(from, screenId, transition, direction)
        return state.copy(
            stack = stack,
            dialogs = emptyList(),
            selectedTab = if (mode == ProtoNavMode.TAB) screenId else state.selectedTab,
            finished = false,
        )
    }

    private fun runActions(
        state: ProtoState,
        actions: List<ProtoAction>,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState {
        var next = state
        for (action in actions) {
            next = runAction(next, action, effects, diagnostics)
        }
        return next
    }

    private fun runAction(
        state: ProtoState,
        action: ProtoAction,
        effects: MutableList<ProtoEffect>,
        diagnostics: MutableList<ProtoDiagnostic>,
    ): ProtoState =
        when (action) {
            is ProtoAction.Navigate -> {
                navigate(
                    state,
                    action.screenId,
                    action.mode,
                    action.transition,
                    action.arguments,
                    null,
                    effects,
                    diagnostics,
                )
            }

            is ProtoAction.Back -> {
                goBack(state, action.result, effects)
            }

            is ProtoAction.SetVariable -> {
                setVariable(state, action.name, action.value, effects)
            }

            is ProtoAction.ToggleVariable -> {
                setVariable(state, action.name, ProtoValue.Bool(!state.variable(action.name).truthy()), effects)
            }

            is ProtoAction.IncrementVariable -> {
                val current = state.variable(action.name).asNumber() ?: 0.0
                var updated = current + action.delta
                action.min?.let { updated = maxOf(updated, it) }
                action.max?.let { updated = minOf(updated, it) }
                setVariable(state, action.name, ProtoValue.Number(updated), effects)
            }

            is ProtoAction.AppendText -> {
                val current = state.variable(action.name).display()
                val joined = if (current.isEmpty()) action.text else current + action.separator + action.text
                setVariable(state, action.name, ProtoValue.Text(joined), effects)
            }

            is ProtoAction.ShowMessage -> {
                effects += ProtoEffect.Message(action.text)
                state.copy(lastMessage = action.text)
            }

            is ProtoAction.OpenExternal -> {
                effects += ProtoEffect.External(action.destination)
                state
            }

            is ProtoAction.OpenDialog -> {
                effects += ProtoEffect.DialogChanged(action.nodeId, true)
                state.copy(dialogs = state.dialogs + action.nodeId)
            }

            ProtoAction.CloseDialog -> {
                val dialog = state.dialogs.lastOrNull()
                if (dialog == null) {
                    reject(state, effects, "no dialog is open")
                } else {
                    effects += ProtoEffect.DialogChanged(dialog, false)
                    state.copy(dialogs = state.dialogs.dropLast(1))
                }
            }

            is ProtoAction.SelectTab -> {
                navigate(
                    state,
                    action.screenId,
                    ProtoNavMode.TAB,
                    ProtoTransitionKind.FADE,
                    emptyMap(),
                    null,
                    effects,
                    diagnostics,
                )
            }

            is ProtoAction.Sequence -> {
                runActions(state, action.actions, effects, diagnostics)
            }

            is ProtoAction.Conditional -> {
                if (evaluateGuard(action.guard, state.variables)) {
                    runActions(state, action.thenActions, effects, diagnostics)
                } else {
                    runActions(state, action.elseActions, effects, diagnostics)
                }
            }

            is ProtoAction.Delay -> {
                state.copy(simulatedMillis = state.simulatedMillis + action.millis.coerceAtLeast(0))
            }

            ProtoAction.ResetVariables -> {
                var next = state
                for ((name, value) in graph.initialVariables()) {
                    next = setVariable(next, name, value, effects)
                }
                next
            }
        }
}

/**
 * Session wrapper keeping history with undo and redo over preview states.
 */
public class ProtoSession(
    public val preview: ProtoPreview,
) {
    private val states = mutableListOf(preview.initialState())
    private val history = mutableListOf<ProtoHistoryEntry>()
    private var cursor: Int = 0

    /**
     * Current state.
     */
    public fun state(): ProtoState = states[cursor]

    /**
     * Recorded history up to the cursor.
     */
    public fun history(): List<ProtoHistoryEntry> = history.take(cursor)

    /**
     * Applies an event, truncating any redo branch.
     */
    public fun apply(event: ProtoEvent): ProtoStepResult {
        val from = state()
        val result = preview.step(from, event)
        while (states.size > cursor + 1) {
            states.removeAt(states.size - 1)
            if (history.isNotEmpty()) history.removeAt(history.size - 1)
        }
        states += result.state
        history +=
            ProtoHistoryEntry(
                step = result.state.step,
                eventDescription = event.describe(),
                fromScreenId = from.currentScreenId(),
                toScreenId = result.state.currentScreenId(),
                effects = result.effects,
            )
        cursor++
        return result
    }

    /**
     * Moves one step back in history when possible.
     */
    public fun undo(): Boolean {
        if (cursor == 0) return false
        cursor--
        return true
    }

    /**
     * Moves one step forward in history when possible.
     */
    public fun redo(): Boolean {
        if (cursor >= states.size - 1) return false
        cursor++
        return true
    }

    /**
     * Returns true when undo is available.
     */
    public fun canUndo(): Boolean = cursor > 0

    /**
     * Returns true when redo is available.
     */
    public fun canRedo(): Boolean = cursor < states.size - 1

    /**
     * Screen ids visited in order, without consecutive duplicates.
     */
    public fun visitedScreens(): List<String> {
        val result = mutableListOf<String>()
        for (state in states.take(cursor + 1)) {
            val screen = state.currentScreenId() ?: continue
            if (result.lastOrNull() != screen) result += screen
        }
        return result
    }

    /**
     * Coverage of graph screens and edges exercised by this session.
     */
    public fun coverage(): ProtoCoverage {
        val visited = visitedScreens().toSet()
        val firedEdges =
            history()
                .flatMap { it.effects }
                .filterIsInstance<ProtoEffect.Navigated>()
                .size
        return ProtoCoverage(
            visitedScreens = visited,
            totalScreens = preview.graph.screens.size,
            navigationCount = firedEdges,
            totalEdges = preview.graph.edges.size,
        )
    }
}

/**
 * How much of a prototype a session exercised.
 */
public data class ProtoCoverage(
    val visitedScreens: Set<String>,
    val totalScreens: Int,
    val navigationCount: Int,
    val totalEdges: Int,
) {
    /**
     * Fraction of screens visited, between zero and one.
     */
    public fun screenRatio(): Double = if (totalScreens == 0) 1.0 else visitedScreens.size.toDouble() / totalScreens
}

/**
 * Assertion over a preview state used by scripted prototype tests.
 */
public sealed interface ProtoAssertion {
    /**
     * Current screen equals the expected id.
     */
    public data class OnScreen(
        val screenId: String,
    ) : ProtoAssertion

    /**
     * Variable equals the expected value.
     */
    public data class VariableEquals(
        val name: String,
        val value: ProtoValue,
    ) : ProtoAssertion

    /**
     * Back stack depth equals the expected value.
     */
    public data class StackDepth(
        val depth: Int,
    ) : ProtoAssertion

    /**
     * Guard expression holds.
     */
    public data class GuardHolds(
        val guard: String,
    ) : ProtoAssertion

    /**
     * Preview has finished.
     */
    public data object Finished : ProtoAssertion

    /**
     * Evaluates this assertion, returning a failure message or null.
     */
    public fun check(state: ProtoState): String? =
        when (this) {
            is OnScreen -> {
                if (state.currentScreenId() ==
                    screenId
                ) {
                    null
                } else {
                    "expected screen " + screenId + " but was " + state.currentScreenId()
                }
            }

            is VariableEquals -> {
                if (valuesEqual(state.variable(name), value)) {
                    null
                } else {
                    "expected " + name + "=" +
                        value.display() +
                        " but was " +
                        state.variable(name).display()
                }
            }

            is StackDepth -> {
                if (state.depth() ==
                    depth
                ) {
                    null
                } else {
                    "expected depth " + depth + " but was " + state.depth()
                }
            }

            is GuardHolds -> {
                if (evaluateGuard(guard, state.variables)) null else "guard did not hold: " + guard
            }

            Finished -> {
                if (state.finished) null else "preview not finished"
            }
        }
}

/**
 * Scripted prototype scenario: events plus assertions after each step index.
 */
public data class ProtoScenario(
    val name: String,
    val events: List<ProtoEvent>,
    val assertionsAfterStep: Map<Int, List<ProtoAssertion>> = emptyMap(),
)

/**
 * Outcome of running a scenario.
 */
public data class ProtoScenarioResult(
    val name: String,
    val passed: Boolean,
    val failures: List<String>,
    val finalState: ProtoState,
    val visitedScreens: List<String>,
)

/**
 * Runs a scenario against a preview and collects assertion failures.
 */
public fun runScenario(
    preview: ProtoPreview,
    scenario: ProtoScenario,
): ProtoScenarioResult {
    val session = ProtoSession(preview)
    val failures = mutableListOf<String>()
    scenario.events.forEachIndexed { index, event ->
        val result = session.apply(event)
        for (diagnostic in result.diagnostics.filter { it.isBlocking() }) {
            failures += "step " + index + ": " + diagnostic.message
        }
        for (assertion in scenario.assertionsAfterStep[index].orEmpty()) {
            assertion.check(result.state)?.let { failures += "step " + index + ": " + it }
        }
    }
    return ProtoScenarioResult(
        name = scenario.name,
        passed = failures.isEmpty(),
        failures = failures,
        finalState = session.state(),
        visitedScreens = session.visitedScreens(),
    )
}

/**
 * Serializes a preview state to a stable line format for save and restore.
 */
public fun ProtoState.serialize(): String {
    val builder = StringBuilder()
    builder.append("step=").append(step).append('\n')
    builder.append("millis=").append(simulatedMillis).append('\n')
    builder.append("tab=").append(selectedTab ?: "").append('\n')
    builder.append("finished=").append(finished).append('\n')
    for (entry in stack) {
        builder
            .append("stack=")
            .append(urlEncode(entry.screenId))
            .append('|')
            .append(entry.enteredAtStep)
            .append('|')
            .append(entry.modal)
            .append('|')
            .append(entry.viaEdgeId ?: "")
        for ((name, value) in entry.arguments.entries.sortedBy { it.key }) {
            builder
                .append('|')
                .append(urlEncode(name))
                .append('=')
                .append(encodeProtoValue(value))
        }
        builder.append('\n')
    }
    for ((name, value) in variables.entries.sortedBy { it.key }) {
        builder
            .append("var=")
            .append(urlEncode(name))
            .append('=')
            .append(encodeProtoValue(value))
            .append('\n')
    }
    for (dialog in dialogs) {
        builder.append("dialog=").append(urlEncode(dialog)).append('\n')
    }
    return builder.toString()
}

/**
 * Encodes a prototype value with a type tag.
 */
public fun encodeProtoValue(value: ProtoValue): String =
    when (value) {
        is ProtoValue.Text -> "t:" + urlEncode(value.value)
        is ProtoValue.Number -> "n:" + value.value.toString()
        is ProtoValue.Bool -> "b:" + value.value.toString()
        ProtoValue.Null -> "z:"
    }

/**
 * Decodes a value written by encodeProtoValue.
 */
public fun decodeProtoValue(text: String): ProtoValue =
    when {
        text.startsWith("t:") -> ProtoValue.Text(urlDecode(text.drop(2)))
        text.startsWith("n:") -> ProtoValue.Number(text.drop(2).toDoubleOrNull() ?: 0.0)
        text.startsWith("b:") -> ProtoValue.Bool(text.drop(2) == "true")
        else -> ProtoValue.Null
    }

/**
 * Restores a preview state written by serialize; malformed lines are ignored.
 */
public fun deserializeProtoState(text: String): ProtoState {
    var step = 0
    var millis = 0L
    var tab: String? = null
    var finished = false
    val stack = mutableListOf<ProtoStackEntry>()
    val variables = LinkedHashMap<String, ProtoValue>()
    val dialogs = mutableListOf<String>()
    for (line in text.lines()) {
        when {
            line.startsWith("step=") -> {
                step = line.drop(5).toIntOrNull() ?: 0
            }

            line.startsWith("millis=") -> {
                millis = line.drop(7).toLongOrNull() ?: 0
            }

            line.startsWith("tab=") -> {
                tab = line.drop(4).ifEmpty { null }
            }

            line.startsWith("finished=") -> {
                finished = line.drop(9) == "true"
            }

            line.startsWith("stack=") -> {
                val parts = line.drop(6).split('|')
                if (parts.isNotEmpty()) {
                    val arguments = LinkedHashMap<String, ProtoValue>()
                    for (part in parts.drop(4)) {
                        val name = urlDecode(part.substringBefore('='))
                        arguments[name] = decodeProtoValue(part.substringAfter('=', "z:"))
                    }
                    stack +=
                        ProtoStackEntry(
                            screenId = urlDecode(parts[0]),
                            arguments = arguments,
                            enteredAtStep = parts.getOrNull(1)?.toIntOrNull() ?: 0,
                            modal = parts.getOrNull(2) == "true",
                            viaEdgeId = parts.getOrNull(3)?.ifEmpty { null },
                        )
                }
            }

            line.startsWith("var=") -> {
                val body = line.drop(4)
                variables[urlDecode(body.substringBefore('='))] = decodeProtoValue(body.substringAfter('=', "z:"))
            }

            line.startsWith("dialog=") -> {
                dialogs += urlDecode(line.drop(7))
            }
        }
    }
    return ProtoState(
        stack = stack,
        variables = variables,
        dialogs = dialogs,
        selectedTab = tab,
        step = step,
        simulatedMillis = millis,
        finished = finished,
    )
}
