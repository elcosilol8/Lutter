package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * One form field: value cell, validators, touched/dirty tracking
 * and error state. Validation runs on change once touched, or on
 * demand; cross-field rules live on the form.
 */
public class DpFormField<T>(
    public val name: String,
    initial: T,
    public val validators: List<DpValidator<T>> = emptyList(),
    scope: DpReactiveScope = DpReactiveScope.Default,
) {
    /**
     * Value cell.
     */
    public val cell: DpCell<T> = DpCell(initial, name = name, scope = scope)

    private val initialValue: T = initial

    /**
     * True after the field loses focus or is validated explicitly.
     */
    public var touched: Boolean = false
        private set

    /**
     * Current validation errors.
     */
    public var errors: List<String> = emptyList()
        private set

    /**
     * True when the value differs from the initial value.
     */
    public val dirty: Boolean get() = cell.peek() != initialValue

    /**
     * True when there are no errors.
     */
    public val valid: Boolean get() = errors.isEmpty()

    /**
     * Error to show in UI: only after touched.
     */
    public val visibleError: String?
        get() = if (touched) errors.firstOrNull() else null

    /**
     * Sets the value and revalidates when touched.
     */
    public fun set(value: T) {
        cell.write(value)
        if (touched) validate()
    }

    /**
     * Marks touched and validates.
     */
    public fun markTouched() {
        touched = true
        validate()
    }

    /**
     * Runs validators; returns validity.
     */
    public fun validate(): Boolean {
        errors = DpValidators.validateAll(cell.peek(), validators)
        return valid
    }

    /**
     * Resets to the initial value and clears state.
     */
    public fun reset() {
        cell.write(initialValue)
        touched = false
        errors = emptyList()
    }
}

/**
 * Form aggregate: named fields, cross-field rules, submit gating
 * and dirty tracking for unsaved-changes guards.
 */
public class DpForm(
    public val name: String = "form",
) {
    private val fields = mutableMapOf<String, DpFormField<*>>()
    private val crossRules = mutableListOf<Pair<String, () -> String?>>()

    /**
     * Registers a field.
     */
    public fun <T> add(field: DpFormField<T>): DpFormField<T> {
        fields[field.name] = field
        return field
    }

    /**
     * Adds a cross-field rule returning an error message or null.
     */
    public fun addRule(
        name: String,
        rule: () -> String?,
    ) {
        crossRules += name to rule
    }

    /**
     * Field by name.
     */
    public fun field(name: String): DpFormField<*>? = fields[name]

    /**
     * True when any field is dirty.
     */
    public val dirty: Boolean get() = fields.values.any { it.dirty }

    /**
     * Validates every field and cross rule; returns all errors.
     */
    public fun validateAll(): List<String> {
        val errors = mutableListOf<String>()
        for (field in fields.values) {
            field.markTouched()
            errors += field.errors.map { field.name + ": " + it }
        }
        for ((ruleName, rule) in crossRules) {
            rule()?.let { errors += ruleName + ": " + it }
        }
        return errors
    }

    /**
     * True when the form can submit (validates without touching).
     */
    public fun canSubmit(): Boolean {
        for (field in fields.values) {
            if (!field.validate()) return false
        }
        return crossRules.all { it.second() == null }
    }

    /**
     * Submits when valid; returns errors when not.
     */
    public fun submit(onSubmit: () -> Unit): List<String> {
        val errors = validateAll()
        if (errors.isEmpty()) onSubmit()
        return errors
    }

    /**
     * Resets every field.
     */
    public fun reset() {
        for (field in fields.values) field.reset()
    }

    /**
     * Names of dirty fields.
     */
    public fun dirtyFields(): List<String> =
        fields.values
            .filter { it.dirty }
            .map { it.name }
            .sorted()

    /**
     * Field count.
     */
    public val fieldCount: Int get() = fields.size
}

/**
 * Generic undo history with transaction grouping: edits inside a
 * transaction collapse into one undo step, and rapid edits within
 * a coalescing window merge (typing).
 */
public class DpHistory<T>(
    initial: T,
    public val limit: Int = 100,
    public val coalesceWindowMs: Long = 800L,
) {
    private val undoStack = mutableListOf<T>()
    private val redoStack = mutableListOf<T>()
    private var transactionDepth = 0
    private var transactionSnapshot: T? = null
    private var lastPushMs = Long.MIN_VALUE
    private var lastLabel: String? = null

    /**
     * Current state.
     */
    public var current: T = initial
        private set

    /**
     * True when undo is available.
     */
    public val canUndo: Boolean get() = undoStack.isNotEmpty()

    /**
     * True when redo is available.
     */
    public val canRedo: Boolean get() = redoStack.isNotEmpty()

    /**
     * Undo depth.
     */
    public val undoDepth: Int get() = undoStack.size

    /**
     * Pushes a new state. Same-label pushes inside the coalescing
     * window merge into the previous step.
     */
    public fun push(
        state: T,
        label: String? = null,
        timestampMs: Long = 0L,
    ) {
        if (state == current) return
        if (transactionDepth > 0) {
            current = state
            return
        }
        val coalesce =
            label != null &&
                label == lastLabel &&
                timestampMs - lastPushMs < coalesceWindowMs &&
                undoStack.isNotEmpty()
        if (!coalesce) {
            undoStack += current
            while (undoStack.size > limit) undoStack.removeAt(0)
        }
        redoStack.clear()
        current = state
        lastLabel = label
        lastPushMs = timestampMs
    }

    /**
     * Runs [block] as one undo step.
     */
    public fun transaction(block: () -> Unit) {
        if (transactionDepth == 0) transactionSnapshot = current
        transactionDepth += 1
        try {
            block()
        } finally {
            transactionDepth -= 1
            if (transactionDepth == 0) {
                val snapshot = transactionSnapshot
                transactionSnapshot = null
                if (snapshot != null && snapshot != current) {
                    undoStack += snapshot
                    while (undoStack.size > limit) undoStack.removeAt(0)
                    redoStack.clear()
                    lastLabel = null
                }
            }
        }
    }

    /**
     * Undoes one step; returns the restored state or null.
     */
    public fun undo(): T? {
        if (undoStack.isEmpty()) return null
        redoStack += current
        current = undoStack.removeAt(undoStack.size - 1)
        lastLabel = null
        return current
    }

    /**
     * Redoes one step.
     */
    public fun redo(): T? {
        if (redoStack.isEmpty()) return null
        undoStack += current
        current = redoStack.removeAt(redoStack.size - 1)
        lastLabel = null
        return current
    }

    /**
     * Clears history, keeping the current state.
     */
    public fun clear() {
        undoStack.clear()
        redoStack.clear()
        lastLabel = null
    }
}

/**
 * Selection model for lists and grids: single, multiple with
 * range extension, and toggle semantics, keyed by stable ids.
 */
public class DpSelectionModel(
    public val multiple: Boolean = true,
) {
    private val selected = mutableSetOf<String>()
    private var anchor: String? = null

    /**
     * Selected ids.
     */
    public fun selectedIds(): Set<String> = selected.toSet()

    /**
     * Selection size.
     */
    public val size: Int get() = selected.size

    /**
     * True when [id] is selected.
     */
    public fun isSelected(id: String): Boolean = id in selected

    /**
     * Selects only [id] (plain click).
     */
    public fun selectOnly(id: String) {
        selected.clear()
        selected += id
        anchor = id
    }

    /**
     * Toggles [id] (ctrl/cmd click); single mode replaces.
     */
    public fun toggle(id: String) {
        if (!multiple) {
            if (id in selected) selected.clear() else selectOnly(id)
            return
        }
        if (id in selected) selected -= id else selected += id
        anchor = id
    }

    /**
     * Range-selects from the anchor to [id] within [orderedIds]
     * (shift click).
     */
    public fun selectRange(
        id: String,
        orderedIds: List<String>,
    ) {
        val anchorId = anchor
        if (!multiple || anchorId == null) {
            selectOnly(id)
            return
        }
        val from = orderedIds.indexOf(anchorId)
        val to = orderedIds.indexOf(id)
        if (from < 0 || to < 0) {
            selectOnly(id)
            return
        }
        selected.clear()
        val range = if (from <= to) from..to else to..from
        for (index in range) selected += orderedIds[index]
    }

    /**
     * Selects everything in [orderedIds].
     */
    public fun selectAll(orderedIds: List<String>) {
        if (!multiple) {
            orderedIds.firstOrNull()?.let { selectOnly(it) }
            return
        }
        selected.clear()
        selected += orderedIds
        anchor = orderedIds.firstOrNull()
    }

    /**
     * Clears the selection.
     */
    public fun clear() {
        selected.clear()
        anchor = null
    }

    /**
     * Drops ids no longer present (after data changes).
     */
    public fun retainOnly(ids: Set<String>) {
        selected.retainAll(ids)
        if (anchor !in ids) anchor = selected.firstOrNull()
    }

    /**
     * Inverts the selection within [orderedIds].
     */
    public fun invert(orderedIds: List<String>) {
        if (!multiple) return
        val inverted = orderedIds.filter { it !in selected }.toSet()
        selected.clear()
        selected += inverted
    }
}

/**
 * Drag-and-drop session state: payload, hover target resolution
 * with insertion index for reorderable lists, and drop validity.
 */
public class DpDragDropSession(
    public val payloadId: String,
    public val payloadKind: String = "item",
) {
    /**
     * Current pointer position.
     */
    public var position: MtOffset = MtOffset.Zero
        private set

    /**
     * Drop target currently hovered.
     */
    public var hoverTargetId: String? = null
        private set

    /**
     * Insertion index within the hovered list target.
     */
    public var insertionIndex: Int? = null
        private set

    /**
     * True once the drag passed the activation distance.
     */
    public var active: Boolean = false
        private set

    private var startPosition: MtOffset? = null

    /**
     * Feeds pointer movement; activates after [activationDistance].
     */
    public fun onMove(
        position: MtOffset,
        activationDistance: Double = 8.0,
    ) {
        if (startPosition == null) startPosition = position
        this.position = position
        if (!active && position.distanceTo(startPosition!!) >= activationDistance) {
            active = true
        }
    }

    /**
     * Updates hover from candidate targets: the first rect
     * containing the pointer wins; insertion index derives from
     * item midpoints along [vertical] axis.
     */
    public fun updateHover(
        targets: List<Pair<String, MtRect>>,
        itemRects: List<MtRect> = emptyList(),
        vertical: Boolean = true,
    ) {
        val hit = targets.firstOrNull { it.second.contains(position) }
        hoverTargetId = hit?.first
        insertionIndex =
            if (hit == null || itemRects.isEmpty()) {
                null
            } else {
                var index = itemRects.size
                for ((itemIndex, rect) in itemRects.withIndex()) {
                    val midpoint = if (vertical) rect.center.y else rect.center.x
                    val pointer = if (vertical) position.y else position.x
                    if (pointer <= midpoint) {
                        index = itemIndex
                        break
                    }
                }
                index
            }
    }

    /**
     * Drop outcome for the current hover state.
     */
    public fun drop(acceptedKinds: Map<String, Set<String>>): DropResult {
        val target =
            hoverTargetId
                ?: return DropResult(false, null, null, "No target")
        val accepted = acceptedKinds[target]
        if (accepted != null && payloadKind !in accepted) {
            return DropResult(false, target, insertionIndex, "Kind not accepted")
        }
        return DropResult(true, target, insertionIndex, "")
    }

    /**
     * Drop outcome.
     */
    public data class DropResult(
        public val accepted: Boolean,
        public val targetId: String?,
        public val insertionIndex: Int?,
        public val reason: String,
    )

    /**
     * Reorders [items] by moving [fromIndex] to [toIndex] (the
     * insertion index semantics of [updateHover]).
     */
    public fun <T> reorder(
        items: List<T>,
        fromIndex: Int,
        toIndex: Int,
    ): List<T> {
        if (fromIndex !in items.indices) return items
        val result = items.toMutableList()
        val item = result.removeAt(fromIndex)
        val adjusted = if (toIndex > fromIndex) toIndex - 1 else toIndex
        result.add(adjusted.coerceIn(0, result.size), item)
        return result
    }
}

/**
 * Frame scheduler: deterministic vsync-aligned task queue with
 * priorities and a frame budget. Tasks that exceed the budget are
 * deferred to the next frame; time is supplied by the host.
 */
public class DpFrameScheduler(
    public val frameDurationMs: Double = 16.666,
    public val budgetMs: Double = 8.0,
) {
    private data class Task(
        val id: String,
        val priority: Int,
        val estimatedCostMs: Double,
        val run: () -> Unit,
    )

    private val queue = mutableListOf<Task>()
    private var frameStartMs = 0.0

    /**
     * Frames executed.
     */
    public var frameCount: Long = 0L
        private set

    /**
     * Tasks deferred due to budget.
     */
    public var deferredCount: Int = 0
        private set

    /**
     * Schedules [run] for the next frame. Lower priority runs first.
     */
    public fun schedule(
        id: String,
        priority: Int = 0,
        estimatedCostMs: Double = 1.0,
        run: () -> Unit,
    ) {
        queue.removeAll { it.id == id }
        queue += Task(id, priority, estimatedCostMs, run)
    }

    /**
     * Cancels a scheduled task.
     */
    public fun cancel(id: String): Boolean = queue.removeAll { it.id == id }

    /**
     * Pending task count.
     */
    public val pendingCount: Int get() = queue.size

    /**
     * Runs one frame at [timestampMs]: executes tasks in priority
     * order while the estimated budget lasts. Returns tasks run.
     */
    public fun runFrame(timestampMs: Double): Int {
        frameStartMs = timestampMs
        frameCount += 1
        val ordered = queue.sortedBy { it.priority }
        var spent = 0.0
        var ran = 0
        for (task in ordered) {
            if (ran > 0 && spent + task.estimatedCostMs > budgetMs) {
                deferredCount += 1
                continue
            }
            queue.remove(task)
            spent += task.estimatedCostMs
            ran += 1
            task.run()
        }
        return ran
    }

    /**
     * Next vsync boundary after [timestampMs].
     */
    public fun nextVsync(timestampMs: Double): Double {
        val frames = kotlin.math.floor(timestampMs / frameDurationMs)
        return (frames + 1.0) * frameDurationMs
    }

    /**
     * Frames elapsed between two timestamps.
     */
    public fun framesBetween(
        fromMs: Double,
        toMs: Double,
    ): Long =
        kotlin.math
            .floor((toMs - fromMs) / frameDurationMs)
            .toLong()
            .coerceAtLeast(0L)

    /**
     * True when [timestampMs] is within the current frame budget.
     */
    public fun withinBudget(timestampMs: Double): Boolean = timestampMs - frameStartMs <= budgetMs
}
