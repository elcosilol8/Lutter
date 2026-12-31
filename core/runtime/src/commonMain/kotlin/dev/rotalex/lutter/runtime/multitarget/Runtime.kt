package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Runtime facade tying everything together: document, state,
 * navigator, theme, layout, painting, accessibility and input. A
 * host mounts a document, forwards pointer and key events, and draws
 * the display list from each frame snapshot.
 *
 * One rendered frame: resolved tree, layout, display list,
 * accessibility tree, effects produced since the last frame and
 * diagnostics. Hosts draw commands and expose the a11y tree.
 */
public data class MtFrame(
    public val screenId: String,
    public val resolved: MtResolvedNode,
    public val layout: MtLayoutResult,
    public val displayList: MtDisplayList,
    public val accessibility: MtA11yNode,
    public val effects: List<MtEffect> = emptyList(),
    public val diagnostics: List<String> = emptyList(),
    public val frameNumber: Long = 0L,
)

/**
 * The target-agnostic runtime. State changes, navigation and
 * theme switches mark the frame dirty; [frame] rebuilds only when
 * dirty, and reports whether layout actually reran.
 */
public class MtRuntime(
    public val document: MtDocument,
    initialState: Map<String, MtValue> = emptyMap(),
    themeOverride: MtTheme? = null,
    initialViewport: MtSize = MtSize(390.0, 844.0),
) {
    /**
     * Observable state store.
     */
    public val state: MtStateStore = MtStateStore(initialState)

    /**
     * Screen navigator.
     */
    public val navigator: MtNavigator = MtNavigator(document, state)

    /**
     * Layout solver.
     */
    public val layoutEngine: MtLayoutEngine = MtLayoutEngine()

    /**
     * Action executor with host-customizable verbs.
     */
    public val actions: MtActionExecutor = MtActionExecutor()

    /**
     * Gesture recognizer for pointer input.
     */
    public val gestures: MtGestureRecognizer = MtGestureRecognizer()

    /**
     * Focus manager for keyboard navigation.
     */
    public val focus: MtFocusManager = MtFocusManager()

    /**
     * Animator advanced by [advanceTime].
     */
    public val animator: MtAnimator = MtAnimator()

    /**
     * Accessibility announcer.
     */
    public val announcer: MtAnnouncer = MtAnnouncer()

    /**
     * Shortcut registry.
     */
    public val shortcuts: MtShortcutRegistry = MtShortcutRegistry()

    /**
     * Active theme; setting it repaints without relayout.
     */
    public var theme: MtTheme = themeOverride ?: document.theme
        private set

    /**
     * Current viewport size.
     */
    public var viewport: MtSize = initialViewport
        private set

    /**
     * Layout direction for mirroring.
     */
    public var direction: MtLayoutDirection = MtLayoutDirection.Ltr
        private set

    private var dirty: Boolean = true
    private var layoutDirty: Boolean = true
    private var cachedFrame: MtFrame? = null
    private var frameCounter: Long = 0L
    private val pendingEffects = mutableListOf<MtEffect>()
    private val diagnostics = mutableListOf<String>()
    private var readPaths: Set<String> = emptySet()
    private var interaction = MtInteractionState()
    private val scrollStates = mutableMapOf<String, MtScrollState>()
    private val textFields = mutableMapOf<String, MtTextFieldModel>()
    private var clockMs: Long = 0L
    private var activeFling: MtFling? = null
    private var flingNodeId: String? = null

    init {
        state.subscribe("") { changes ->
            val affects =
                changes.any { change ->
                    change.path.isEmpty() ||
                        readPaths.any { read ->
                            changeAffectsRead(change.path, read)
                        }
                }
            if (affects || readPaths.isEmpty()) {
                dirty = true
                layoutDirty = true
            }
        }
        navigator.addListener { _, _ ->
            dirty = true
            layoutDirty = true
            gestures.reset()
        }
    }

    /**
     * True when the next frame rebuilds.
     */
    public val isDirty: Boolean get() = dirty

    /**
     * Current screen id, or empty for an empty document.
     */
    public val currentScreenId: String get() = navigator.current?.screenId ?: ""

    /**
     * Switches theme; repaint only, layout is kept.
     */
    public fun setTheme(newTheme: MtTheme) {
        theme = newTheme
        dirty = true
    }

    /**
     * Toggles between light and dark derivation of the theme.
     */
    public fun toggleDarkMode() {
        setTheme(MtThemeFactory.flipped(theme))
    }

    /**
     * Resizes the viewport, relayouting on the next frame.
     */
    public fun resize(newViewport: MtSize) {
        if (newViewport != viewport) {
            viewport = newViewport
            dirty = true
            layoutDirty = true
        }
    }

    /**
     * Sets layout direction, relayouting on the next frame.
     */
    public fun setDirection(newDirection: MtLayoutDirection) {
        if (newDirection != direction) {
            direction = newDirection
            dirty = true
            layoutDirty = true
        }
    }

    /**
     * Builds or returns the current frame. Expansion reads
     *     state, layout places nodes, the painter emits commands and the
     *     accessibility builder derives the semantic tree.
     */
    public fun frame(): MtFrame {
        val cached = cachedFrame
        if (!dirty && cached != null) return cached
        val screen = navigator.currentScreen
        val frameDiagnostics = mutableListOf<String>()
        val resolved: MtResolvedNode
        if (screen == null) {
            resolved = MtResolvedNode(MtId("empty"), "Column")
            frameDiagnostics += "Document has no screens"
        } else {
            val context = MtExpansionContext.of(document, state)
            val args = navigator.current?.args ?: emptyMap()
            val locals = mapOf("route" to MtValue.MapValue(args)) + args
            val expanded = MtExpander.expand(screen.root, context, locals)
            resolved =
                when (expanded.size) {
                    0 -> {
                        MtResolvedNode(screen.root.id, "Column", sourceId = screen.root.id)
                    }

                    1 -> {
                        expanded[0]
                    }

                    else -> {
                        MtResolvedNode(
                            screen.root.id,
                            "Column",
                            children = expanded,
                            sourceId = screen.root.id,
                        )
                    }
                }
            readPaths = context.readPaths.toSet()
            frameDiagnostics += context.diagnostics
        }
        val layout =
            if (layoutDirty || cached == null) {
                layoutEngine.layoutIn(resolved, viewport, direction)
            } else {
                cached.layout
            }
        frameDiagnostics += layout.diagnostics
        syncScrollStates(layout.root)
        val themeResolver = MtThemeResolver(theme, diagnostics = frameDiagnostics)
        val painter = MtPainter(themeResolver, interaction = interaction)
        val displayList = painter.paint(layout.root)
        val accessibility = MtA11yBuilder(focus.focusedId).buildOrEmpty(layout.root)
        frameCounter++
        val effects = pendingEffects.toList()
        pendingEffects.clear()
        val built =
            MtFrame(
                screenId = currentScreenId,
                resolved = resolved,
                layout = layout,
                displayList = displayList,
                accessibility = accessibility,
                effects = effects,
                diagnostics = frameDiagnostics + diagnostics,
                frameNumber = frameCounter,
            )
        diagnostics.clear()
        cachedFrame = built
        dirty = false
        layoutDirty = false
        return built
    }

    private fun syncScrollStates(root: MtPlacedNode) {
        for (placed in root.flatten()) {
            if (placed.kind == "Scroll" || placed.kind == "List") {
                val vertical = placed.node.text("axis") != "horizontal"
                val stateForNode = scrollStates.getOrPut(placed.id.value) { MtScrollState() }
                stateForNode.updateSizes(
                    viewport = if (vertical) placed.rect.height else placed.rect.width,
                    content = if (vertical) placed.contentSize.height else placed.contentSize.width,
                )
                if (kotlin.math.abs(
                        stateForNode.offset -
                            (if (vertical) placed.scrollOffset.y else placed.scrollOffset.x),
                    ) > 0.5
                ) {
                    stateForNode.scrollTo(
                        if (vertical) placed.scrollOffset.y else placed.scrollOffset.x,
                    )
                }
            }
        }
    }

    /**
     * Scroll state for a node id, created on demand.
     */
    public fun scrollState(nodeId: String): MtScrollState = scrollStates.getOrPut(nodeId) { MtScrollState() }

    /**
     * Text field model for a node id, seeded from its value prop.
     */
    public fun textField(nodeId: String): MtTextFieldModel =
        textFields.getOrPut(nodeId) {
            val node = frame().resolved.findById(MtId(nodeId))
            MtTextFieldModel(
                initialText = node?.text("value") ?: "",
                maxLength =
                    node?.number("maxLength", Int.MAX_VALUE.toDouble())?.toInt()
                        ?: Int.MAX_VALUE,
                singleLine = (node?.number("maxLines", 1.0) ?: 1.0) <= 1.0,
            )
        }

    /**
     * Runs an action string in this runtime, collecting
     *     effects for the next frame.
     */
    public fun performAction(
        raw: String,
        source: MtResolvedNode? = null,
        locals: Map<String, MtValue> = emptyMap(),
    ): Boolean {
        val context =
            MtActionContext(
                state = state,
                navigator = navigator,
                effects = pendingEffects,
                sourceNode = source,
                locals = locals,
                diagnostics = diagnostics,
            )
        val handled = actions.execute(raw, context)
        for (effect in pendingEffects) {
            if (effect is MtEffect.Announce) announcer.announce(effect.text)
        }
        dirty = true
        return handled
    }

    /**
     * Navigates to a route through the navigator.
     */
    public fun navigate(
        route: String,
        args: Map<String, MtValue> = emptyMap(),
        options: MtNavOptions = MtNavOptions(),
    ): MtNavResult = navigator.navigate(route, args, options)

    /**
     * Goes back one screen.
     */
    public fun back(): MtNavResult = navigator.back()

    /**
     * Handles a tap: finds the activation target, applies
     *     control semantics such as toggling a switch or selecting a
     *     chip, then runs its onClick action.
     */
    public fun tap(position: MtOffset): MtPlacedNode? {
        val current = frame()
        val dispatcher = MtEventDispatcher()
        val target =
            dispatcher.activationTarget(current.layout.root, position)
                ?: return null
        activate(target)
        return target
    }

    /**
     * Activates a placed node as if tapped or pressed with Enter.
     */
    public fun activate(target: MtPlacedNode) {
        val node = target.node
        if (!node.enabled) return
        focus.focus(frame().layout.root, target.id)
        applyControlSemantics(target)
        val action = node.onClick
        if (action.isNotEmpty()) {
            performAction(action, node)
        } else if (node.hasProp("route")) {
            navigator.navigate(node.text("route"))
        }
        dirty = true
        layoutDirty = true
    }

    private fun applyControlSemantics(target: MtPlacedNode) {
        val node = target.node
        val binding = node.text("bind")
        when (node.kind) {
            "Switch", "Checkbox" -> {
                val next = !node.bool("checked")
                if (binding.isNotEmpty()) {
                    state.set(binding, MtValue.Bool(next), "control")
                }
                node.text("onChange").takeIf { it.isNotEmpty() }?.let {
                    performAction(it, node, mapOf("value" to MtValue.Bool(next)))
                }
            }

            "Chip" -> {
                if (binding.isNotEmpty()) {
                    state.set(binding, MtValue.Bool(!node.bool("selected")), "control")
                }
            }

            "Tabs", "BottomBar" -> {
                Unit
            }

            "ListItem" -> {
                if (binding.isNotEmpty()) {
                    state.set(binding, MtValue.Text(node.text("text")), "control")
                }
            }
        }
    }

    /**
     * Forwards a pointer event: gesture recognition, pressed
     *     state, tap activation, drag scrolling and fling on release.
     */
    public fun onPointer(event: MtPointerEvent): List<MtEvent> {
        val recognized = gestures.onPointer(event)
        when (event.phase) {
            MtPointerPhase.Down -> {
                val target =
                    MtEventDispatcher()
                        .activationTarget(frame().layout.root, event.position)
                interaction = interaction.copy(pressedId = target?.id?.value)
                dirty = true
                activeFling = null
            }

            MtPointerPhase.Up, MtPointerPhase.Cancel -> {
                interaction = interaction.copy(pressedId = null)
                dirty = true
            }

            MtPointerPhase.Hover, MtPointerPhase.Enter -> {
                val target =
                    MtEventDispatcher()
                        .activationTarget(frame().layout.root, event.position)
                if (interaction.hoveredId != target?.id?.value) {
                    interaction = interaction.copy(hoveredId = target?.id?.value)
                    dirty = true
                }
            }

            else -> {
                Unit
            }
        }
        for (gesture in recognized) {
            when (gesture) {
                is MtTapEvent -> tap(gesture.position)
                is MtLongPressEvent -> longPress(gesture.position)
                is MtDragEvent -> dragScroll(gesture)
                is MtSwipeEvent -> startFling(gesture)
                else -> Unit
            }
        }
        return recognized
    }

    /**
     * Long press: runs onLongPress action of the hit node.
     */
    public fun longPress(position: MtOffset): Boolean {
        val hit =
            frame()
                .layout.root
                .hitPath(position)
                .firstOrNull { it.node.hasProp("onLongPress") && it.node.enabled }
                ?: return false
        performAction(hit.node.text("onLongPress"), hit.node)
        return true
    }

    private fun dragScroll(event: MtDragEvent) {
        val scrollable =
            frame()
                .layout.root
                .hitPath(event.position)
                .firstOrNull { it.kind == "Scroll" || it.kind == "List" }
                ?: return
        val vertical = scrollable.node.text("axis") != "horizontal"
        val stateForNode = scrollState(scrollable.id.value)
        val delta = if (vertical) -event.delta.y else -event.delta.x
        stateForNode.scrollBy(delta)
        applyScrollOffset(scrollable, stateForNode.offset)
    }

    private fun applyScrollOffset(
        placed: MtPlacedNode,
        offset: Double,
    ) {
        val vertical = placed.node.text("axis") != "horizontal"
        val prop = if (vertical) "scrollY" else "scrollX"
        val binding = placed.node.text("scrollBind")
        if (binding.isNotEmpty()) {
            state.set(binding, MtValue.Number(offset), "scroll")
        } else {
            diagnostics += "Scroll offset for " + placed.id.value +
                " kept in runtime state; bind " + prop + " to persist"
            dirty = true
            layoutDirty = true
        }
    }

    private fun startFling(event: MtSwipeEvent) {
        val scrollable =
            frame()
                .layout.root
                .hitPath(event.position)
                .firstOrNull { it.kind == "Scroll" || it.kind == "List" }
                ?: return
        val vertical = scrollable.node.text("axis") != "horizontal"
        val signedVelocity =
            when (event.direction) {
                MtSwipeDirection.Up, MtSwipeDirection.Left -> event.velocity
                MtSwipeDirection.Down, MtSwipeDirection.Right -> -event.velocity
            }
        if (vertical &&
            (
                event.direction == MtSwipeDirection.Left ||
                    event.direction == MtSwipeDirection.Right
            )
        ) {
            return
        }
        flingNodeId = scrollable.id.value
        activeFling = MtFling(scrollState(scrollable.id.value), signedVelocity)
    }

    /**
     * Advances animations, fling physics and indeterminate
     *     progress by [dtMs]. Returns true while anything still moves,
     *     so hosts know to schedule another frame.
     */
    public fun advanceTime(dtMs: Long): Boolean {
        clockMs += dtMs
        animator.advance(dtMs)
        interaction = interaction.copy(timeMs = clockMs)
        var moving = animator.isAnimating
        val fling = activeFling
        if (fling != null) {
            val nodeId = flingNodeId
            if (fling.advance(dtMs)) {
                moving = true
            } else {
                activeFling = null
            }
            if (nodeId != null) {
                val placed = frame().layout.root.findById(MtId(nodeId))
                if (placed != null) applyScrollOffset(placed, fling.state.offset)
            }
            dirty = true
            layoutDirty = true
        }
        if (hasIndeterminateProgress()) {
            moving = true
            dirty = true
        }
        return moving
    }

    private fun hasIndeterminateProgress(): Boolean =
        frame().resolved.flatten().any {
            it.kind == "Progress" && (!it.hasProp("value") || it.bool("indeterminate"))
        }

    /**
     * Forwards a key event: shortcuts first, then the focused
     *     text field, then focus traversal, then activation.
     */
    public fun onKey(event: MtKeyEvent): Boolean {
        shortcuts.actionFor(event)?.let { action ->
            performAction(action)
            return true
        }
        val root = frame().layout.root
        val focused = focus.focusedId?.let { root.findById(it) }
        if (focused != null && focused.kind == "TextField") {
            val model = textField(focused.id.value)
            if (model.onKey(event)) {
                val binding = focused.node.text("bind")
                if (binding.isNotEmpty()) {
                    state.set(binding, MtValue.Text(model.text), "field")
                }
                dirty = true
                layoutDirty = true
                return true
            }
            if (event.key == "Enter" && event.pressed) {
                val submit = focused.node.text("onSubmit")
                if (submit.isNotEmpty()) {
                    performAction(submit, focused.node)
                    return true
                }
            }
        }
        if (focus.onKey(root, event)) {
            interaction = interaction.copy(focusedId = focus.focusedId?.value)
            dirty = true
            return true
        }
        if (event.pressed && event.isActivation && focused != null) {
            activate(focused)
            return true
        }
        if (event.pressed && event.key == "Escape") {
            if (navigator.canGoBack) {
                navigator.back()
                return true
            }
        }
        return false
    }

    /**
     * Sets a slider or switch value from host input, writing
     *     through its binding and onChange action.
     */
    public fun setControlValue(
        nodeId: String,
        value: MtValue,
    ): Boolean {
        val placed = frame().layout.root.findById(MtId(nodeId)) ?: return false
        val node = placed.node
        val binding = node.text("bind")
        if (binding.isNotEmpty()) {
            state.set(binding, value, "control")
        }
        val onChange = node.text("onChange")
        if (onChange.isNotEmpty()) {
            performAction(onChange, node, mapOf("value" to value))
        }
        dirty = true
        layoutDirty = true
        return true
    }

    /**
     * Slider value for a pointer x inside the slider track,
     *     snapped to steps when configured.
     */
    public fun sliderValueAt(
        nodeId: String,
        x: Double,
    ): Double? {
        val placed = frame().layout.root.findById(MtId(nodeId)) ?: return null
        if (placed.kind != "Slider") return null
        val node = placed.node
        val min = node.number("min", 0.0)
        val max = node.number("max", 1.0)
        val fraction =
            if (placed.rect.width > 0.0) {
                ((x - placed.rect.left) / placed.rect.width).coerceIn(0.0, 1.0)
            } else {
                0.0
            }
        var value = min + fraction * (max - min)
        val steps = node.number("steps", 0.0).toInt()
        if (steps > 0) {
            val stepSize = (max - min) / steps
            value = min + kotlin.math.round((value - min) / stepSize) * stepSize
        }
        return value.coerceIn(min, max)
    }

    /**
     * Accessibility problems in the current frame.
     */
    public fun accessibilityProblems(): List<MtA11yProblem> = MtA11yChecker.check(frame().layout.root)

    /**
     * Theme contrast problems for the active theme.
     */
    public fun themeProblems(): List<String> = MtThemeResolver(theme).contrastProblems()
}
