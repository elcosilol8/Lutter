package dev.rotalex.lutter.runtime.multitarget

/**
 * Observable state store for the runtime. State is one nested
 * IR value tree addressed by dotted paths. Listeners subscribe to a
 * path prefix and fire when a change touches that subtree or an
 * ancestor of it. Transactions batch notifications.
 */

import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One state change: path, previous value, new value, origin tag.
 */
public data class MtStateChange(
    public val path: String,
    public val oldValue: MtValue,
    public val newValue: MtValue,
    public val origin: String = "",
)

/**
 * Listener invoked with every change in a notification batch.
 */
public fun interface MtStateListener {
    public fun onChanges(changes: List<MtStateChange>)
}

/**
 * Handle that unsubscribes a state listener when closed.
 */
public class MtSubscription(
    private val onClose: () -> Unit,
) {
    private var closed: Boolean = false

    /**
     * True after [close] ran.
     */
    public val isClosed: Boolean get() = closed

    /**
     * Unsubscribes; safe to call more than once.
     */
    public fun close() {
        if (!closed) {
            closed = true
            onClose()
        }
    }
}

/**
 * The runtime state store. Derived values are expressions
 * evaluated on read against the base tree, so they are always fresh
 * and never stored. History keeps bounded undo snapshots.
 */
public class MtStateStore(
    initial: Map<String, MtValue> = emptyMap(),
    private val historyLimit: Int = 50,
) {
    private var root: MtValue = MtValue.MapValue(initial.toMap())
    private val listeners = mutableListOf<Pair<String, MtStateListener>>()
    private val derived = mutableMapOf<String, MtExpr>()
    private var transactionDepth: Int = 0
    private val pending = mutableListOf<MtStateChange>()
    private val undoStack = mutableListOf<MtValue>()
    private val redoStack = mutableListOf<MtValue>()

    /**
     * Whole state tree as a map value snapshot.
     */
    public fun snapshot(): MtValue = root.deepCopy()

    /**
     * Top-level keys currently present, including derived names.
     */
    public fun keys(): Set<String> = ((root as? MtValue.MapValue)?.entries?.keys ?: emptySet()) + derived.keys

    /**
     * Reads [path]. Derived names shadow stored values; a
     *     derived expression may itself read other derived values.
     */
    public fun get(path: String): MtValue {
        val head = parseMtPath(path).firstOrNull() as? MtPathSegment.Key
        if (head != null) {
            val expr = derived[head.name]
            if (expr != null) {
                val base = expr.evaluate(MtEvalEnv({ p -> getBase(p) }))
                val rest = parseMtPath(path).drop(1)
                return if (rest.isEmpty()) base else base.readPath(renderMtPath(rest))
            }
        }
        return root.readPath(path)
    }

    private fun getBase(path: String): MtValue {
        val head = parseMtPath(path).firstOrNull() as? MtPathSegment.Key
        if (head != null && derived.containsKey(head.name)) return get(path)
        return root.readPath(path)
    }

    /**
     * True when [path] resolves to a non-null value.
     */
    public fun has(path: String): Boolean = get(path) != MtValue.Null

    /**
     * Writes [value] at [path], records history and notifies
     *     listeners whose prefix overlaps the changed path.
     */
    public fun set(
        path: String,
        value: MtValue,
        origin: String = "",
    ) {
        val old = root.readPath(path)
        if (mtValuesEqual(old, value)) return
        pushHistory()
        root = root.writePath(path, value)
        record(MtStateChange(path, old, value, origin))
    }

    /**
     * Writes several paths as one transaction and one history entry.
     */
    public fun setAll(
        values: Map<String, MtValue>,
        origin: String = "",
    ) {
        transaction {
            for ((path, value) in values) set(path, value, origin)
        }
    }

    /**
     * Removes [path] from the tree and notifies listeners.
     */
    public fun remove(
        path: String,
        origin: String = "",
    ) {
        val old = root.readPath(path)
        if (old == MtValue.Null) return
        pushHistory()
        root = root.removePath(path)
        record(MtStateChange(path, old, MtValue.Null, origin))
    }

    /**
     * Flips a boolean path; missing values count as false.
     */
    public fun toggle(
        path: String,
        origin: String = "",
    ): Boolean {
        val next = !get(path).asBool()
        set(path, MtValue.Bool(next), origin)
        return next
    }

    /**
     * Adds [by] to a numeric path, starting from zero.
     */
    public fun increment(
        path: String,
        by: Double = 1.0,
        origin: String = "",
    ): Double {
        val next = get(path).asDouble() + by
        set(path, MtValue.Number(next), origin)
        return next
    }

    /**
     * Appends [value] to the list at [path], creating it if needed.
     */
    public fun append(
        path: String,
        value: MtValue,
        origin: String = "",
    ) {
        val current = (get(path) as? MtValue.ListValue)?.items ?: emptyList()
        set(path, MtValue.ListValue(current + value), origin)
    }

    /**
     * Inserts [value] into the list at [path] at [index], clamped.
     */
    public fun insert(
        path: String,
        index: Int,
        value: MtValue,
        origin: String = "",
    ) {
        val current = ((get(path) as? MtValue.ListValue)?.items ?: emptyList()).toMutableList()
        current.add(index.coerceIn(0, current.size), value)
        set(path, MtValue.ListValue(current), origin)
    }

    /**
     * Removes the list element at [index]; returns it or null.
     */
    public fun removeAt(
        path: String,
        index: Int,
        origin: String = "",
    ): MtValue {
        val current = ((get(path) as? MtValue.ListValue)?.items ?: emptyList()).toMutableList()
        if (index !in current.indices) return MtValue.Null
        val removed = current.removeAt(index)
        set(path, MtValue.ListValue(current), origin)
        return removed
    }

    /**
     * Merges [values] into the map at [path], shallowly.
     */
    public fun merge(
        path: String,
        values: Map<String, MtValue>,
        origin: String = "",
    ) {
        val current = (get(path) as? MtValue.MapValue)?.entries ?: emptyMap()
        set(path, MtValue.MapValue(current + values), origin)
    }

    /**
     * Registers a derived value: reading [name] evaluates the
     *     expression. Re-registering replaces the previous expression.
     */
    public fun defineDerived(
        name: String,
        expression: String,
    ): Boolean {
        val expr = MtExpressionParser.parseOrNull(expression) ?: return false
        derived[name] = expr
        record(MtStateChange(name, MtValue.Null, get(name), "derived"))
        return true
    }

    /**
     * Removes a derived value definition.
     */
    public fun removeDerived(name: String) {
        if (derived.remove(name) != null) {
            record(MtStateChange(name, MtValue.Null, get(name), "derived"))
        }
    }

    /**
     * Names of registered derived values.
     */
    public fun derivedNames(): Set<String> = derived.keys.toSet()

    /**
     * Subscribes [listener] to changes overlapping [prefix].
     *     Empty prefix receives every change.
     */
    public fun subscribe(
        prefix: String,
        listener: MtStateListener,
    ): MtSubscription {
        val entry = prefix to listener
        listeners += entry
        return MtSubscription { listeners.remove(entry) }
    }

    /**
     * Runs [block] batching notifications into one delivery
     *     and history into one undo entry. Transactions may nest.
     */
    public fun transaction(block: () -> Unit) {
        if (transactionDepth == 0) pushHistoryOnce()
        transactionDepth++
        try {
            block()
        } finally {
            transactionDepth--
            if (transactionDepth == 0) flush()
        }
    }

    private var historyPushedInTransaction: Boolean = false

    private fun pushHistoryOnce() {
        historyPushedInTransaction = false
    }

    private fun pushHistory() {
        if (historyLimit <= 0) return
        if (transactionDepth > 0) {
            if (historyPushedInTransaction) return
            historyPushedInTransaction = true
        }
        undoStack += root.deepCopy()
        while (undoStack.size > historyLimit) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun record(change: MtStateChange) {
        pending += change
        if (transactionDepth == 0) flush()
    }

    private fun flush() {
        if (pending.isEmpty()) return
        val batch = pending.toList()
        pending.clear()
        for ((prefix, listener) in listeners.toList()) {
            val relevant = batch.filter { pathsOverlap(prefix, it.path) }
            if (relevant.isNotEmpty()) listener.onChanges(relevant)
        }
    }

    /**
     * True when an undo snapshot exists.
     */
    public val canUndo: Boolean get() = undoStack.isNotEmpty()

    /**
     * True when a redo snapshot exists.
     */
    public val canRedo: Boolean get() = redoStack.isNotEmpty()

    /**
     * Restores the previous snapshot and notifies with a root change.
     */
    public fun undo(): Boolean {
        if (undoStack.isEmpty()) return false
        redoStack += root.deepCopy()
        root = undoStack.removeAt(undoStack.size - 1)
        record(MtStateChange("", MtValue.Null, root, "undo"))
        return true
    }

    /**
     * Reapplies the last undone snapshot.
     */
    public fun redo(): Boolean {
        if (redoStack.isEmpty()) return false
        undoStack += root.deepCopy()
        root = redoStack.removeAt(redoStack.size - 1)
        record(MtStateChange("", MtValue.Null, root, "redo"))
        return true
    }

    /**
     * Replaces the whole tree, for snapshot restore. Derived
     *     definitions are kept; history is cleared.
     */
    public fun restore(
        snapshot: MtValue,
        origin: String = "restore",
    ) {
        root =
            if (snapshot is MtValue.MapValue) {
                snapshot.deepCopy()
            } else {
                MtValue.MapValue(mapOf("value" to snapshot))
            }
        undoStack.clear()
        redoStack.clear()
        record(MtStateChange("", MtValue.Null, root, origin))
    }

    /**
     * Clears all stored values, keeping derived definitions.
     */
    public fun clear(origin: String = "clear") {
        restore(MtValue.MapValue(emptyMap()), origin)
    }

    /**
     * Number of active subscriptions, for leak checks in tests.
     */
    public fun listenerCount(): Int = listeners.size
}

/**
 * True when two paths overlap: equal, one an ancestor of the
 * other, or either is the root path.
 */
public fun pathsOverlap(
    left: String,
    right: String,
): Boolean {
    if (left.isEmpty() || right.isEmpty()) return true
    if (left == right) return true
    return right.startsWith(left + ".") ||
        right.startsWith(left + "[") ||
        left.startsWith(right + ".") ||
        left.startsWith(right + "[")
}

/**
 * True when a change at [changedPath] can affect a binding
 * that read [readPath]. Same overlap rule as subscriptions.
 */
public fun changeAffectsRead(
    changedPath: String,
    readPath: String,
): Boolean = pathsOverlap(changedPath, readPath)
