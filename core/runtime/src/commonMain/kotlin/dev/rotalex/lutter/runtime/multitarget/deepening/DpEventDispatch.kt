package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * Phase of event propagation through the node tree.
 */
public enum class DpEventPhase {
    Capture,
    Target,
    Bubble,
}

/**
 * A dispatched event. Handlers may stop propagation or prevent the
 * default action; both flags are read by the dispatcher and host.
 */
public class DpEvent(
    public val type: String,
    public val targetId: String,
    public val position: MtOffset = MtOffset.Zero,
    public val timestampMs: Long = 0L,
    public val payload: Map<String, String> = emptyMap(),
) {
    /**
     * Phase currently being dispatched.
     */
    public var phase: DpEventPhase = DpEventPhase.Target
        internal set

    /**
     * Node whose handler is running.
     */
    public var currentTargetId: String = targetId
        internal set

    /**
     * True after [stopPropagation] or [stopImmediatePropagation].
     */
    public var propagationStopped: Boolean = false
        private set

    /**
     * True after [stopImmediatePropagation].
     */
    public var immediatePropagationStopped: Boolean = false
        private set

    /**
     * True after [preventDefault].
     */
    public var defaultPrevented: Boolean = false
        private set

    /**
     * Stops further nodes from receiving the event; remaining
     * handlers on the current node still run.
     */
    public fun stopPropagation() {
        propagationStopped = true
    }

    /**
     * Stops everything, including remaining handlers on this node.
     */
    public fun stopImmediatePropagation() {
        propagationStopped = true
        immediatePropagationStopped = true
    }

    /**
     * Marks the default action as prevented.
     */
    public fun preventDefault() {
        defaultPrevented = true
    }

    /**
     * Payload value with fallback.
     */
    public fun payloadValue(
        key: String,
        fallback: String = "",
    ): String = payload[key] ?: fallback
}

/**
 * Handler registration options.
 */
public data class DpListenerOptions(
    public val capture: Boolean = false,
    public val once: Boolean = false,
    public val passive: Boolean = false,
)

/**
 * One node in the dispatch tree.
 */
public class DpEventNode(
    public val id: String,
    public val rect: MtRect = MtRect.Zero,
    public val children: List<DpEventNode> = emptyList(),
    public val hitTestable: Boolean = true,
    public val clipsChildren: Boolean = false,
) {
    private data class Registration(
        val type: String,
        val options: DpListenerOptions,
        val handler: (DpEvent) -> Unit,
    )

    private val registrations = mutableListOf<Registration>()

    /**
     * Adds a handler for [type]; returns a subscription to remove it.
     */
    public fun addEventListener(
        type: String,
        options: DpListenerOptions = DpListenerOptions(),
        handler: (DpEvent) -> Unit,
    ): DpSubscription {
        val registration = Registration(type, options, handler)
        registrations += registration
        return DpSubscription { registrations -= registration }
    }

    /**
     * Removes every handler for [type], or all handlers when null.
     */
    public fun removeEventListeners(type: String? = null) {
        if (type == null) {
            registrations.clear()
        } else {
            registrations.removeAll { it.type == type }
        }
    }

    /**
     * Handler count for [type] (diagnostics).
     */
    public fun listenerCount(type: String): Int = registrations.count { it.type == type }

    internal fun fire(
        event: DpEvent,
        capture: Boolean,
    ) {
        val matching =
            registrations.filter {
                it.type == event.type && it.options.capture == capture
            }
        for (registration in matching) {
            if (event.immediatePropagationStopped) break
            registration.handler(event)
            if (registration.options.once) registrations -= registration
        }
    }

    /**
     * Finds a descendant (or self) by id.
     */
    public fun find(id: String): DpEventNode? {
        if (this.id == id) return this
        for (child in children) child.find(id)?.let { return it }
        return null
    }

    /**
     * Path from this node down to [id], inclusive, or null.
     */
    public fun pathTo(id: String): List<DpEventNode>? {
        if (this.id == id) return listOf(this)
        for (child in children) {
            val sub = child.pathTo(id)
            if (sub != null) return listOf(this) + sub
        }
        return null
    }

    /**
     * Deepest hit-testable node containing [point]. Children are
     * tested in reverse paint order; clipping parents reject points
     * outside their rect for the whole subtree.
     */
    public fun hitTest(point: MtOffset): DpEventNode? {
        if (clipsChildren && !rect.contains(point)) return null
        for (child in children.asReversed()) {
            child.hitTest(point)?.let { return it }
        }
        return if (hitTestable && rect.contains(point)) this else null
    }

    /**
     * All nodes containing [point], deepest first.
     */
    public fun hitPath(point: MtOffset): List<DpEventNode> {
        val target = hitTest(point) ?: return emptyList()
        return pathTo(target.id)?.asReversed() ?: emptyList()
    }
}

/**
 * DOM-style dispatcher: capture from root to target parent, target
 * phase, then bubble back to root. Non-bubbling types skip the
 * bubble phase; capture handlers still run.
 */
public object DpEventDispatcher {
    private val nonBubbling =
        setOf(
            "focus",
            "blur",
            "mouseenter",
            "mouseleave",
            "pointerenter",
            "pointerleave",
            "load",
            "error",
            "scroll",
        )

    /**
     * True when [type] bubbles by default.
     */
    public fun bubbles(type: String): Boolean = type !in nonBubbling

    /**
     * Dispatches [event] to the node named by its target id inside
     * [root]. Returns false when the target does not exist.
     */
    public fun dispatch(
        root: DpEventNode,
        event: DpEvent,
    ): Boolean {
        val path = root.pathTo(event.targetId) ?: return false
        for (node in path.dropLast(1)) {
            if (event.propagationStopped) return true
            event.phase = DpEventPhase.Capture
            event.currentTargetId = node.id
            node.fire(event, capture = true)
        }
        val target = path.last()
        if (!event.propagationStopped) {
            event.phase = DpEventPhase.Target
            event.currentTargetId = target.id
            target.fire(event, capture = true)
            if (!event.immediatePropagationStopped) {
                target.fire(event, capture = false)
            }
        }
        if (bubbles(event.type)) {
            for (node in path.dropLast(1).asReversed()) {
                if (event.propagationStopped) break
                event.phase = DpEventPhase.Bubble
                event.currentTargetId = node.id
                node.fire(event, capture = false)
            }
        }
        return true
    }

    /**
     * Hit-tests [point] and dispatches an event of [type] there.
     * Returns the hit node id, or null when nothing was hit.
     */
    public fun dispatchAtPoint(
        root: DpEventNode,
        type: String,
        point: MtOffset,
        timestampMs: Long = 0L,
        payload: Map<String, String> = emptyMap(),
    ): String? {
        val target = root.hitTest(point) ?: return null
        dispatch(root, DpEvent(type, target.id, point, timestampMs, payload))
        return target.id
    }
}

/**
 * Event delegation: one handler on a container receives events from
 * descendants matching a predicate, with the matched node id.
 */
public class DpDelegation(
    private val root: DpEventNode,
    private val type: String,
    private val matches: (String) -> Boolean,
    private val handler: (DpEvent, String) -> Unit,
) {
    private var subscription: DpSubscription? = null

    /**
     * Starts delegating.
     */
    public fun attach() {
        if (subscription != null) return
        subscription =
            root.addEventListener(type) { event ->
                if (matches(event.targetId)) handler(event, event.targetId)
            }
    }

    /**
     * Stops delegating.
     */
    public fun detach() {
        subscription?.close()
        subscription = null
    }
}

/**
 * Pointer sample fed to gesture recognizers. Time is supplied by
 * the host so recognizers stay deterministic pure state machines.
 */
public data class DpPointerSample(
    public val pointerId: Int,
    public val position: MtOffset,
    public val timestampMs: Long,
    public val phase: DpPointerPhase,
    public val pressure: Double = 1.0,
)

/**
 * Pointer lifecycle phase.
 */
public enum class DpPointerPhase {
    Down,
    Move,
    Up,
    Cancel,
}

/**
 * Gesture recognition state.
 */
public enum class DpGestureState {
    Possible,
    Began,
    Changed,
    Ended,
    Cancelled,
    Failed,
}

/**
 * Base contract for gesture recognizers: feed samples, observe
 * state transitions. Recognizers never read a clock themselves.
 */
public abstract class DpGestureRecognizer(
    public val name: String,
) {
    /**
     * Current state.
     */
    public var state: DpGestureState = DpGestureState.Possible
        protected set

    private val stateListeners = mutableListOf<(DpGestureState, DpGestureState) -> Unit>()

    /**
     * Subscribes to state transitions.
     */
    public fun onStateChanged(listener: (DpGestureState, DpGestureState) -> Unit): DpSubscription {
        stateListeners += listener
        return DpSubscription { stateListeners -= listener }
    }

    protected fun transition(to: DpGestureState) {
        if (state == to) return
        val from = state
        state = to
        for (listener in stateListeners.toList()) listener(from, to)
    }

    /**
     * Feeds one pointer sample.
     */
    public abstract fun onSample(sample: DpPointerSample)

    /**
     * Advances time without a sample (long-press timers, tap expiry).
     */
    public open fun onTick(timestampMs: Long) {}

    /**
     * Resets to Possible for the next gesture.
     */
    public open fun reset() {
        state = DpGestureState.Possible
    }

    /**
     * True in terminal states.
     */
    public val isTerminal: Boolean
        get() =
            state == DpGestureState.Ended ||
                state == DpGestureState.Cancelled ||
                state == DpGestureState.Failed
}

/**
 * Tap recognizer: down/up within duration and slop. Supports
 * multi-tap counting with an inter-tap window.
 */
public class DpTapRecognizer(
    public val maxDurationMs: Long = 300L,
    public val slop: Double = 18.0,
    public val requiredTaps: Int = 1,
    public val interTapWindowMs: Long = 350L,
) : DpGestureRecognizer("tap") {
    private var downSample: DpPointerSample? = null
    private var tapCount = 0
    private var lastTapEndMs = Long.MIN_VALUE

    /**
     * Position of the completed tap.
     */
    public var tapPosition: MtOffset = MtOffset.Zero
        private set

    /**
     * Taps counted in the current sequence.
     */
    public val currentTapCount: Int get() = tapCount

    override fun onSample(sample: DpPointerSample) {
        when (sample.phase) {
            DpPointerPhase.Down -> {
                if (downSample != null) {
                    transition(DpGestureState.Failed)
                    return
                }
                if (sample.timestampMs - lastTapEndMs > interTapWindowMs) tapCount = 0
                downSample = sample
                if (state == DpGestureState.Failed || state == DpGestureState.Ended) {
                    state = DpGestureState.Possible
                }
            }

            DpPointerPhase.Move -> {
                val down = downSample ?: return
                if (sample.position.distanceTo(down.position) > slop) {
                    transition(DpGestureState.Failed)
                    downSample = null
                }
            }

            DpPointerPhase.Up -> {
                val down = downSample ?: return
                downSample = null
                val duration = sample.timestampMs - down.timestampMs
                val distance = sample.position.distanceTo(down.position)
                if (duration > maxDurationMs || distance > slop) {
                    transition(DpGestureState.Failed)
                    tapCount = 0
                    return
                }
                tapCount += 1
                lastTapEndMs = sample.timestampMs
                tapPosition = sample.position
                if (tapCount >= requiredTaps) {
                    transition(DpGestureState.Ended)
                    tapCount = 0
                }
            }

            DpPointerPhase.Cancel -> {
                downSample = null
                tapCount = 0
                transition(DpGestureState.Cancelled)
            }
        }
    }

    override fun onTick(timestampMs: Long) {
        val down = downSample
        if (down != null && timestampMs - down.timestampMs > maxDurationMs) {
            transition(DpGestureState.Failed)
            downSample = null
            tapCount = 0
        }
    }

    override fun reset() {
        super.reset()
        downSample = null
        tapCount = 0
    }
}

/**
 * Long-press recognizer: fires Began once the press duration is
 * reached within slop, Changed on movement, Ended on release.
 */
public class DpLongPressRecognizer(
    public val minDurationMs: Long = 500L,
    public val slop: Double = 18.0,
) : DpGestureRecognizer("longPress") {
    private var downSample: DpPointerSample? = null

    /**
     * Latest press position.
     */
    public var position: MtOffset = MtOffset.Zero
        private set

    /**
     * How long the current press has lasted at the last sample.
     */
    public var pressDurationMs: Long = 0L
        private set

    override fun onSample(sample: DpPointerSample) {
        when (sample.phase) {
            DpPointerPhase.Down -> {
                downSample = sample
                position = sample.position
                pressDurationMs = 0L
                if (isTerminal) state = DpGestureState.Possible
            }

            DpPointerPhase.Move -> {
                val down = downSample ?: return
                position = sample.position
                pressDurationMs = sample.timestampMs - down.timestampMs
                if (state == DpGestureState.Possible &&
                    sample.position.distanceTo(down.position) > slop
                ) {
                    transition(DpGestureState.Failed)
                    downSample = null
                    return
                }
                checkDuration(sample.timestampMs)
                if (state == DpGestureState.Began) transition(DpGestureState.Changed)
            }

            DpPointerPhase.Up -> {
                val down = downSample ?: return
                pressDurationMs = sample.timestampMs - down.timestampMs
                downSample = null
                if (state == DpGestureState.Began || state == DpGestureState.Changed) {
                    transition(DpGestureState.Ended)
                } else {
                    transition(DpGestureState.Failed)
                }
            }

            DpPointerPhase.Cancel -> {
                downSample = null
                transition(DpGestureState.Cancelled)
            }
        }
    }

    override fun onTick(timestampMs: Long) {
        val down = downSample ?: return
        pressDurationMs = timestampMs - down.timestampMs
        checkDuration(timestampMs)
    }

    private fun checkDuration(timestampMs: Long) {
        val down = downSample ?: return
        if (state == DpGestureState.Possible &&
            timestampMs - down.timestampMs >= minDurationMs
        ) {
            transition(DpGestureState.Began)
        }
    }

    override fun reset() {
        super.reset()
        downSample = null
        pressDurationMs = 0L
    }
}
