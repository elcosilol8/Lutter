package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Events and actions. Pointer, key and value events dispatch
 * through the placed tree in capture and bubble phases. Activation
 * runs an action string from the onClick prop: a small verb language
 * covering navigation, state writes and host effects, plus custom
 * handlers registered by the host.
 *
 * Pointer phases reported by hosts.
 */
public enum class MtPointerPhase { Down, Move, Up, Cancel, Enter, Exit, Hover }

/**
 * Pointer device kinds.
 */
public enum class MtPointerType { Touch, Mouse, Pen, Unknown }

/**
 * Keyboard modifier state.
 */
public data class MtModifiers(
    public val shift: Boolean = false,
    public val control: Boolean = false,
    public val alt: Boolean = false,
    public val meta: Boolean = false,
) {
    /**
     * True when any modifier is held.
     */
    public val any: Boolean get() = shift || control || alt || meta

    /**
     * True for the platform command modifier combination.
     */
    public val command: Boolean get() = control || meta
}

/**
 * Base type for every runtime event.
 */
public sealed interface MtEvent {
    /**
     * Event time in milliseconds, monotonic per host.
     */
    public val timeMs: Long
}

/**
 * Raw pointer event from the host surface.
 */
public data class MtPointerEvent(
    public val phase: MtPointerPhase,
    public val position: MtOffset,
    public val pointerId: Int = 0,
    public val pointerType: MtPointerType = MtPointerType.Touch,
    public val pressure: Double = 1.0,
    public val buttons: Int = 0,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Recognized tap at a position, with repeat count.
 */
public data class MtTapEvent(
    public val position: MtOffset,
    public val count: Int = 1,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Long press recognized at a position.
 */
public data class MtLongPressEvent(
    public val position: MtOffset,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Drag movement with delta since the previous drag event.
 */
public data class MtDragEvent(
    public val position: MtOffset,
    public val delta: MtOffset,
    public val totalDelta: MtOffset,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Swipe directions.
 */
public enum class MtSwipeDirection { Left, Right, Up, Down }

/**
 * Fast fling swipe with velocity in units per second.
 */
public data class MtSwipeEvent(
    public val direction: MtSwipeDirection,
    public val velocity: Double,
    public val position: MtOffset,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Two-pointer pinch with scale factor relative to gesture start.
 */
public data class MtPinchEvent(
    public val center: MtOffset,
    public val scale: Double,
    public val rotationDegrees: Double = 0.0,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Keyboard event. Key names follow the web key vocabulary.
 */
public data class MtKeyEvent(
    public val key: String,
    public val pressed: Boolean = true,
    public val modifiers: MtModifiers = MtModifiers(),
    override val timeMs: Long = 0L,
) : MtEvent {
    /**
     * True for keys that insert text.
     */
    public val isTextKey: Boolean get() = key.length == 1 && !modifiers.command

    /**
     * True for Enter and Space activation keys.
     */
    public val isActivation: Boolean get() = key == "Enter" || key == " "
}

/**
 * Scroll request in units, positive scrolls content up or left.
 */
public data class MtScrollEvent(
    public val delta: MtOffset,
    public val position: MtOffset,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Value change from a control such as switch, slider or field.
 */
public data class MtValueChangeEvent(
    public val nodeId: MtId,
    public val value: MtValue,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Focus gained or lost by a node.
 */
public data class MtFocusEvent(
    public val nodeId: MtId,
    public val focused: Boolean,
    override val timeMs: Long = 0L,
) : MtEvent

/**
 * Side effects the host must perform: toasts, dialogs,
 * external links, haptics and custom named effects.
 */
public sealed interface MtEffect {
    /**
     * Show a transient message.
     */
    public data class Toast(
        public val text: String,
    ) : MtEffect

    /**
     * Show a dialog node by id.
     */
    public data class ShowDialog(
        public val nodeId: String,
    ) : MtEffect

    /**
     * Hide the current dialog.
     */
    public data object HideDialog : MtEffect

    /**
     * Open an external URL in the host browser.
     */
    public data class OpenUrl(
        public val url: String,
    ) : MtEffect

    /**
     * Request haptic feedback of a named strength.
     */
    public data class Haptic(
        public val strength: String,
    ) : MtEffect

    /**
     * Copy text to the clipboard.
     */
    public data class CopyText(
        public val text: String,
    ) : MtEffect

    /**
     * Announce text to assistive technology.
     */
    public data class Announce(
        public val text: String,
    ) : MtEffect

    /**
     * Custom effect for host-registered handlers.
     */
    public data class Custom(
        public val name: String,
        public val args: List<MtValue> = emptyList(),
    ) : MtEffect
}

/**
 * Parsed action: a verb plus raw argument strings. Action
 * strings use verb, verb:arg or verb:arg:arg form; arguments may be
 * quoted to contain colons.
 */
public data class MtAction(
    public val verb: String,
    public val args: List<String> = emptyList(),
    public val raw: String = verb,
) {
    /**
     * Argument at [index] or empty text.
     */
    public fun arg(index: Int): String = args.getOrNull(index) ?: ""

    public companion object {
        /**
         * Parses one action string.
         */
        public fun parse(raw: String): MtAction {
            val text = raw.trim()
            if (text.isEmpty()) return MtAction("", emptyList(), raw)
            val parts = mutableListOf<String>()
            val current = StringBuilder()
            var quoted = false
            var i = 0
            while (i < text.length) {
                val c = text[i]
                when {
                    c == '"' -> {
                        quoted = !quoted
                        i++
                    }

                    c == ':' && !quoted -> {
                        parts += current.toString().trim()
                        current.clear()
                        i++
                    }

                    c == '\\' && i + 1 < text.length -> {
                        current.append(text[i + 1])
                        i += 2
                    }

                    else -> {
                        current.append(c)
                        i++
                    }
                }
            }
            parts += current.toString().trim()
            return MtAction(parts.first(), parts.drop(1), raw)
        }

        /**
         * Parses a semicolon-separated action chain.
         */
        public fun parseChain(raw: String): List<MtAction> =
            raw
                .split(';')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { parse(it) }
    }
}

/**
 * Everything an action may touch: state, navigator, effect
 * sink, the node that fired and event locals such as item and index.
 */
public class MtActionContext(
    public val state: MtStateStore,
    public val navigator: MtNavigator? = null,
    public val effects: MutableList<MtEffect> = mutableListOf(),
    public val sourceNode: MtResolvedNode? = null,
    public val locals: Map<String, MtValue> = emptyMap(),
    public val diagnostics: MutableList<String> = mutableListOf(),
) {
    /**
     * Evaluates an argument that may be an expression.
     */
    public fun evaluateArg(raw: String): MtValue {
        val text = raw.trim()
        if (text.startsWith("=")) {
            val expr = MtExpressionParser.parseOrNull(text.substring(1).trim())
            if (expr == null) {
                diagnostics += "Bad action argument expression: " + raw
                return MtValue.Null
            }
            return expr.evaluate(MtEvalEnv({ state.get(it) }, locals, diagnostics))
        }
        if (text.startsWith("$")) {
            return MtEvalEnv({ state.get(it) }, locals, diagnostics).resolve(text.substring(1))
        }
        return parseMtLiteral(text)
    }
}

/**
 * Executes action strings against an [MtActionContext].
 * Unknown verbs fall through to host-registered custom handlers, then
 * to a Custom effect, so generated documents never crash the host.
 */
public class MtActionExecutor {
    private val customHandlers = mutableMapOf<String, (MtAction, MtActionContext) -> Boolean>()

    /**
     * Registers a host handler for a custom verb.
     */
    public fun register(
        verb: String,
        handler: (MtAction, MtActionContext) -> Boolean,
    ) {
        customHandlers[verb] = handler
    }

    /**
     * True when [verb] is built in or registered.
     */
    public fun isKnown(verb: String): Boolean = verb in BUILTIN_VERBS || verb in customHandlers

    /**
     * Executes one action string; returns true when handled.
     */
    public fun execute(
        raw: String,
        context: MtActionContext,
    ): Boolean {
        var handled = true
        for (action in MtAction.parseChain(raw)) {
            if (!execute(action, context)) handled = false
        }
        return handled
    }

    /**
     * Executes one parsed action.
     */
    public fun execute(
        action: MtAction,
        context: MtActionContext,
    ): Boolean {
        if (action.verb.isEmpty()) return true
        customHandlers[action.verb]?.let { return it(action, context) }
        val state = context.state
        val navigator = context.navigator
        return when (action.verb) {
            "navigate" -> {
                navigator
                    ?.navigate(
                        action.arg(0),
                        parseKeyValues(action.args.drop(1), context),
                    )?.success ?: false
            }

            "push" -> {
                navigator
                    ?.navigate(
                        action.arg(0),
                        parseKeyValues(action.args.drop(1), context),
                    )?.success ?: false
            }

            "replace" -> {
                navigator
                    ?.navigate(
                        action.arg(0),
                        parseKeyValues(action.args.drop(1), context),
                        MtNavOptions(replace = true),
                    )?.success ?: false
            }

            "back" -> {
                navigator
                    ?.back(
                        if (action.args.isEmpty()) MtValue.Null else context.evaluateArg(action.arg(0)),
                    )?.success ?: false
            }

            "pop" -> {
                navigator?.back()?.success ?: false
            }

            "popToRoot" -> {
                run {
                    navigator?.popToRoot()
                    navigator != null
                }
            }

            "popUpTo" -> {
                run {
                    navigator?.popUpTo(action.arg(0), action.arg(1) == "inclusive")
                    navigator != null
                }
            }

            "tab" -> {
                navigator?.selectTab(action.arg(0))?.success ?: false
            }

            "deepLink" -> {
                navigator?.handleDeepLink(action.args.joinToString(":"))?.success ?: false
            }

            "set" -> {
                run {
                    state.set(
                        action.arg(0),
                        context.evaluateArg(action.args.drop(1).joinToString(":")),
                        "action",
                    )
                    ; true
                }
            }

            "toggle" -> {
                run {
                    state.toggle(action.arg(0), "action")
                    true
                }
            }

            "increment" -> {
                run {
                    state.increment(action.arg(0), action.arg(1).toDoubleOrNull() ?: 1.0, "action")
                    true
                }
            }

            "decrement" -> {
                run {
                    state.increment(
                        action.arg(0),
                        -(action.arg(1).toDoubleOrNull() ?: 1.0),
                        "action",
                    )
                    ; true
                }
            }

            "append" -> {
                run {
                    state.append(
                        action.arg(0),
                        context.evaluateArg(action.args.drop(1).joinToString(":")),
                        "action",
                    )
                    ; true
                }
            }

            "prepend" -> {
                run {
                    state.insert(
                        action.arg(0),
                        0,
                        context.evaluateArg(action.args.drop(1).joinToString(":")),
                        "action",
                    )
                    ; true
                }
            }

            "removeAt" -> {
                run {
                    state.removeAt(action.arg(0), action.arg(1).toIntOrNull() ?: -1, "action")
                    true
                }
            }

            "remove" -> {
                run {
                    state.remove(action.arg(0), "action")
                    true
                }
            }

            "clear" -> {
                run {
                    val current = state.get(action.arg(0))
                    val empty =
                        when (current) {
                            is MtValue.Number -> MtValue.Number(0.0)
                            is MtValue.Bool -> MtValue.Bool(false)
                            is MtValue.ListValue -> MtValue.ListValue(emptyList())
                            is MtValue.MapValue -> MtValue.MapValue(emptyMap())
                            else -> MtValue.Text("")
                        }
                    state.set(action.arg(0), empty, "action")
                    true
                }
            }

            "merge" -> {
                run {
                    state.merge(action.arg(0), parseKeyValues(action.args.drop(1), context), "action")
                    true
                }
            }

            "toast" -> {
                run {
                    context.effects +=
                        MtEffect.Toast(
                            interpolateArg(
                                action.args.joinToString(":"),
                                context,
                            ),
                        )
                    ; true
                }
            }

            "dialog" -> {
                run {
                    context.effects += MtEffect.ShowDialog(action.arg(0))
                    true
                }
            }

            "hideDialog" -> {
                run {
                    context.effects += MtEffect.HideDialog
                    true
                }
            }

            "openUrl" -> {
                run {
                    context.effects += MtEffect.OpenUrl(action.args.joinToString(":"))
                    true
                }
            }

            "haptic" -> {
                run {
                    context.effects += MtEffect.Haptic(action.arg(0).ifEmpty { "light" })
                    true
                }
            }

            "copy" -> {
                run {
                    context.effects +=
                        MtEffect.CopyText(
                            interpolateArg(
                                action.args.joinToString(":"),
                                context,
                            ),
                        )
                    ; true
                }
            }

            "announce" -> {
                run {
                    context.effects +=
                        MtEffect.Announce(
                            interpolateArg(
                                action.args
                                    .joinToString(":"),
                                context,
                            ),
                        )
                    ; true
                }
            }

            "submit" -> {
                run {
                    val path = action.arg(0).ifEmpty { "form" }
                    state.set(path + ".submitted", MtValue.Bool(true), "action")
                    state.increment(path + ".submitCount", 1.0, "action")
                    true
                }
            }

            "reset" -> {
                run {
                    state.set(action.arg(0).ifEmpty { "form" }, MtValue.MapValue(emptyMap()), "action")
                    true
                }
            }

            "select" -> {
                run {
                    state.set(
                        action.arg(0),
                        MtValue.Number(action.arg(1).toDoubleOrNull() ?: 0.0),
                        "action",
                    )
                    ; true
                }
            }

            "open" -> {
                run {
                    state.set(action.arg(0), MtValue.Bool(true), "action")
                    true
                }
            }

            "close" -> {
                run {
                    state.set(action.arg(0), MtValue.Bool(false), "action")
                    true
                }
            }

            "noop" -> {
                true
            }

            else -> {
                context.effects +=
                    MtEffect.Custom(
                        action.verb,
                        action.args.map { context.evaluateArg(it) },
                    )
                context.diagnostics += "Unknown action verb: " + action.verb
                false
            }
        }
    }

    private fun parseKeyValues(
        parts: List<String>,
        context: MtActionContext,
    ): Map<String, MtValue> {
        val out = mutableMapOf<String, MtValue>()
        for (part in parts) {
            val equals = part.indexOf('=')
            if (equals > 0) {
                out[part.substring(0, equals).trim()] =
                    context.evaluateArg(part.substring(equals + 1))
            }
        }
        return out
    }

    private fun interpolateArg(
        raw: String,
        context: MtActionContext,
    ): String =
        interpolateMtText(
            raw,
            MtEvalEnv({ context.state.get(it) }, context.locals, context.diagnostics),
        )

    public companion object {
        /**
         * Built-in action verbs.
         */
        public val BUILTIN_VERBS: Set<String> =
            setOf(
                "navigate",
                "push",
                "replace",
                "back",
                "pop",
                "popToRoot",
                "popUpTo",
                "tab",
                "deepLink",
                "set",
                "toggle",
                "increment",
                "decrement",
                "append",
                "prepend",
                "removeAt",
                "remove",
                "clear",
                "merge",
                "toast",
                "dialog",
                "hideDialog",
                "openUrl",
                "haptic",
                "copy",
                "announce",
                "submit",
                "reset",
                "select",
                "open",
                "close",
                "noop",
            )

        /**
         * Human description per built-in verb, for editor help.
         */
        public val VERB_DOCS: Map<String, String> =
            mapOf(
                "navigate" to "Pushes a route: navigate:route or navigate:route:key=value.",
                "push" to "Alias of navigate.",
                "replace" to "Replaces the current screen: replace:route.",
                "back" to "Pops the back stack, optional result argument.",
                "pop" to "Alias of back.",
                "popToRoot" to "Pops to the start destination.",
                "popUpTo" to "Pops until a route: popUpTo:route or popUpTo:route:inclusive.",
                "tab" to "Selects a tab route: tab:route.",
                "deepLink" to "Handles a deep link URI argument.",
                "set" to "Writes state: set:path:value, value may be an expression.",
                "toggle" to "Flips a boolean path: toggle:path.",
                "increment" to "Adds to a number: increment:path or increment:path:by.",
                "decrement" to "Subtracts from a number: decrement:path or decrement:path:by.",
                "append" to "Appends to a list: append:path:value.",
                "prepend" to "Inserts at list start: prepend:path:value.",
                "removeAt" to "Removes a list element: removeAt:path:index.",
                "remove" to "Removes a state path: remove:path.",
                "clear" to "Clears a value to empty text, zero or empty list by type.",
                "merge" to "Merges key=value pairs into a map path.",
                "toast" to "Shows a toast: toast:text, expressions interpolated.",
                "dialog" to "Shows a dialog: dialog:nodeId.",
                "hideDialog" to "Hides the current dialog.",
                "openUrl" to "Opens an external URL.",
                "haptic" to "Requests haptics: haptic:light, medium or heavy.",
                "copy" to "Copies text to the clipboard.",
                "announce" to "Announces text to assistive technology.",
                "submit" to "Marks a form path submitted and announces it.",
                "reset" to "Resets a form path to an empty map.",
                "select" to "Sets a selected index path: select:path:index.",
                "open" to "Sets an open flag path to true.",
                "close" to "Sets an open flag path to false.",
                "noop" to "Does nothing; useful as a placeholder in previews.",
            )
    }
}

/**
 * Dispatches events through a placed tree. Capture runs root
 * to target, bubble runs target to root; a handler returning true
 * consumes the event and stops further phases.
 */
public class MtEventDispatcher(
    private val handlers: MutableMap<MtId, MutableList<(MtEvent, MtPlacedNode) -> Boolean>> =
        mutableMapOf(),
) {
    /**
     * Registers a handler for one node id.
     */
    public fun on(
        nodeId: MtId,
        handler: (MtEvent, MtPlacedNode) -> Boolean,
    ) {
        handlers.getOrPut(nodeId) { mutableListOf() } += handler
    }

    /**
     * Removes every handler for one node id.
     */
    public fun clear(nodeId: MtId) {
        handlers.remove(nodeId)
    }

    /**
     * Dispatches [event] to the hit path of [root] at
     *     [position]. Returns the deepest node that consumed it.
     */
    public fun dispatch(
        root: MtPlacedNode,
        event: MtEvent,
        position: MtOffset,
    ): MtPlacedNode? {
        val path = root.hitPath(position)
        if (path.isEmpty()) return null
        val captureOrder = path.asReversed()
        for (placed in captureOrder) {
            if (!placed.node.enabled) continue
            val nodeHandlers = handlers[placed.id] ?: continue
            for (handler in nodeHandlers) {
                if (handler(event, placed)) return placed
            }
        }
        return path.first()
    }

    /**
     * Finds the activation target for a tap: the deepest
     *     enabled interactive node on the hit path, or the deepest node
     *     with an onClick action.
     */
    public fun activationTarget(
        root: MtPlacedNode,
        position: MtOffset,
    ): MtPlacedNode? {
        val path = root.hitPath(position)
        return path.firstOrNull { placed ->
            placed.node.enabled &&
                (placed.node.onClick.isNotEmpty() || placed.node.spec.interactive)
        }
    }
}

/**
 * Gesture recognizer turning raw pointer events into tap,
 * double tap, long press, drag and swipe. Feed every pointer event;
 * recognized gestures come back as events. Thresholds follow common
 * platform values and are constructor-tunable.
 */
public class MtGestureRecognizer(
    public val touchSlop: Double = 18.0,
    public val longPressMs: Long = 500L,
    public val doubleTapMs: Long = 300L,
    public val swipeVelocity: Double = 500.0,
) {
    private var downPosition: MtOffset? = null
    private var downTimeMs: Long = 0L
    private var lastPosition: MtOffset = MtOffset.Zero
    private var dragging: Boolean = false
    private var longPressFired: Boolean = false
    private var lastTapTimeMs: Long = -1L
    private var lastTapPosition: MtOffset = MtOffset.Zero
    private val activePointers = mutableMapOf<Int, MtOffset>()
    private var pinchStartDistance: Double = 0.0

    /**
     * True while a pointer is down.
     */
    public val isPressed: Boolean get() = downPosition != null

    /**
     * Feeds one pointer event, returning recognized gestures.
     */
    public fun onPointer(event: MtPointerEvent): List<MtEvent> {
        val out = mutableListOf<MtEvent>()
        when (event.phase) {
            MtPointerPhase.Down -> {
                activePointers[event.pointerId] = event.position
                if (activePointers.size == 2) {
                    val points = activePointers.values.toList()
                    pinchStartDistance = points[0].distanceTo(points[1])
                    dragging = false
                } else {
                    downPosition = event.position
                    downTimeMs = event.timeMs
                    lastPosition = event.position
                    dragging = false
                    longPressFired = false
                }
            }

            MtPointerPhase.Move -> {
                activePointers[event.pointerId] = event.position
                if (activePointers.size == 2 && pinchStartDistance > 0.0) {
                    val points = activePointers.values.toList()
                    val distance = points[0].distanceTo(points[1])
                    val center =
                        MtOffset(
                            (points[0].x + points[1].x) / 2.0,
                            (points[0].y + points[1].y) / 2.0,
                        )
                    out += MtPinchEvent(center, distance / pinchStartDistance, timeMs = event.timeMs)
                } else {
                    val start = downPosition
                    if (start != null) {
                        val total = event.position - start
                        if (!dragging && total.distanceTo(MtOffset.Zero) > touchSlop) {
                            dragging = true
                        }
                        if (dragging) {
                            out +=
                                MtDragEvent(
                                    position = event.position,
                                    delta = event.position - lastPosition,
                                    totalDelta = total,
                                    timeMs = event.timeMs,
                                )
                        }
                        lastPosition = event.position
                    }
                }
            }

            MtPointerPhase.Up -> {
                activePointers.remove(event.pointerId)
                val start = downPosition
                if (start != null && activePointers.isEmpty()) {
                    val total = event.position - start
                    val duration = event.timeMs - downTimeMs
                    val distance = total.distanceTo(MtOffset.Zero)
                    when {
                        dragging && duration > 0 -> {
                            val velocity = distance / duration * 1000.0
                            if (velocity >= swipeVelocity) {
                                out +=
                                    MtSwipeEvent(
                                        direction = swipeDirection(total),
                                        velocity = velocity,
                                        position = event.position,
                                        timeMs = event.timeMs,
                                    )
                            }
                        }

                        longPressFired -> {
                            Unit
                        }

                        distance <= touchSlop -> {
                            val isDouble =
                                lastTapTimeMs >= 0 &&
                                    event.timeMs - lastTapTimeMs <= doubleTapMs &&
                                    event.position.distanceTo(lastTapPosition) <= touchSlop * 2
                            out +=
                                MtTapEvent(
                                    position = event.position,
                                    count = if (isDouble) 2 else 1,
                                    timeMs = event.timeMs,
                                )
                            lastTapTimeMs = if (isDouble) -1L else event.timeMs
                            lastTapPosition = event.position
                        }
                    }
                    downPosition = null
                    dragging = false
                }
            }

            MtPointerPhase.Cancel -> {
                activePointers.remove(event.pointerId)
                downPosition = null
                dragging = false
            }

            else -> {
                Unit
            }
        }
        return out
    }

    /**
     * Checks for a long press at [timeMs]; hosts call this on
     *     a timer while a pointer is held still.
     */
    public fun checkLongPress(timeMs: Long): MtLongPressEvent? {
        val start = downPosition ?: return null
        if (dragging || longPressFired) return null
        if (timeMs - downTimeMs < longPressMs) return null
        if (lastPosition.distanceTo(start) > touchSlop) return null
        longPressFired = true
        return MtLongPressEvent(start, timeMs)
    }

    private fun swipeDirection(total: MtOffset): MtSwipeDirection {
        val absX = kotlin.math.abs(total.x)
        val absY = kotlin.math.abs(total.y)
        return if (absX >= absY) {
            if (total.x >= 0) MtSwipeDirection.Right else MtSwipeDirection.Left
        } else {
            if (total.y >= 0) MtSwipeDirection.Down else MtSwipeDirection.Up
        }
    }

    /**
     * Resets all gesture state, for example on screen change.
     */
    public fun reset() {
        downPosition = null
        dragging = false
        longPressFired = false
        activePointers.clear()
        pinchStartDistance = 0.0
    }
}
