package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * How a cell decides whether a write is a change worth notifying.
 */
public enum class DpEqualityPolicy {
    Structural,
    Referential,
    NeverEqual,
    AlwaysEqual,
}

/**
 * Handle for cancelling a subscription. Closing twice is harmless.
 */
public class DpSubscription(
    private val onClose: () -> Unit,
) {
    private var closed = false

    /**
     * True after [close] ran.
     */
    public val isClosed: Boolean get() = closed

    /**
     * Cancels the subscription.
     */
    public fun close() {
        if (!closed) {
            closed = true
            onClose()
        }
    }
}

/**
 * Observable cell: the atom of the binding engine. Writes notify
 * listeners synchronously unless a batch is open on the owning
 * [DpReactiveScope], in which case notifications coalesce.
 *
 * Cells participate in dependency tracking: reading [value] inside a
 * computed or effect registers the cell as a dependency of the
 * currently tracking observer.
 */
public class DpCell<T>(
    initial: T,
    public val name: String = "",
    public val policy: DpEqualityPolicy = DpEqualityPolicy.Structural,
    public val scope: DpReactiveScope = DpReactiveScope.Default,
) {
    private var current: T = initial
    private val listeners = mutableListOf<(T, T) -> Unit>()
    private val observers = mutableSetOf<DpObserver>()

    /**
     * Version stamp incremented on every effective change; computed
     * nodes compare stamps to decide whether to re-evaluate.
     */
    public var version: Long = 0L
        private set

    /**
     * Current value. Reading registers a dependency when tracking.
     */
    public var value: T
        get() {
            scope.trackRead(this)
            return current
        }
        set(newValue) {
            write(newValue)
        }

    /**
     * Reads without registering a dependency.
     */
    public fun peek(): T = current

    /**
     * Writes [newValue]; returns true when it counted as a change.
     */
    public fun write(newValue: T): Boolean {
        if (!isChange(current, newValue)) return false
        val old = current
        current = newValue
        version += 1
        scope.onCellChanged(this, old, newValue)
        return true
    }

    private fun isChange(
        old: T,
        new: T,
    ): Boolean =
        when (policy) {
            DpEqualityPolicy.Structural -> old != new
            DpEqualityPolicy.Referential -> old !== new
            DpEqualityPolicy.NeverEqual -> true
            DpEqualityPolicy.AlwaysEqual -> false
        }

    /**
     * Transforms the value in place.
     */
    public fun update(transform: (T) -> T): Boolean = write(transform(current))

    /**
     * Subscribes to changes with old and new values.
     */
    public fun subscribe(listener: (T, T) -> Unit): DpSubscription {
        listeners += listener
        return DpSubscription { listeners -= listener }
    }

    internal fun notifyListeners(
        old: T,
        new: T,
    ) {
        for (listener in listeners.toList()) listener(old, new)
    }

    internal fun addObserver(observer: DpObserver) {
        observers += observer
    }

    internal fun removeObserver(observer: DpObserver) {
        observers -= observer
    }

    internal fun observerSnapshot(): List<DpObserver> = observers.toList()

    /**
     * Number of direct listeners (diagnostics).
     */
    public val listenerCount: Int get() = listeners.size

    /**
     * Number of tracked observers (diagnostics).
     */
    public val observerCount: Int get() = observers.size
}

/**
 * Anything that tracks cell reads: computed values and effects.
 */
public interface DpObserver {
    /**
     * Called when a dependency may have changed. Implementations
     * decide whether to re-evaluate eagerly or mark dirty.
     */
    public fun onDependencyChanged(source: DpCell<*>)

    /**
     * Scheduling priority; lower runs earlier within a flush.
     */
    public val priority: Int get() = 0

    /**
     * Human-readable name for diagnostics and cycle reports.
     */
    public val observerName: String get() = "observer"
}

/**
 * The reactive scope: owns tracking state, batching and the effect
 * flush queue. One default scope exists for simple use; tests and
 * isolated documents create their own so state never leaks.
 *
 * Propagation is glitch-free: when a cell changes, computed nodes
 * are marked dirty transitively first, and effects run only after
 * marking completes, so an effect reading two computeds derived
 * from the same cell always sees a consistent pair.
 */
public class DpReactiveScope(
    public val name: String = "scope",
) {
    private val trackingStack = mutableListOf<DpObserver>()
    private var batchDepth = 0
    private val pendingEffects = mutableListOf<DpEffect>()
    private val pendingNotifications = mutableListOf<() -> Unit>()
    private var flushing = false
    private var propagationDepth = 0

    /**
     * Total flushes performed (diagnostics).
     */
    public var flushCount: Int = 0
        private set

    /**
     * True while a batch is open.
     */
    public val isBatching: Boolean get() = batchDepth > 0

    internal fun currentObserver(): DpObserver? = trackingStack.lastOrNull()

    internal fun trackRead(cell: DpCell<*>) {
        val observer = trackingStack.lastOrNull() ?: return
        cell.addObserver(observer)
        if (observer is DpComputed<*>) observer.recordDependency(cell)
        if (observer is DpEffect) observer.recordDependency(cell)
    }

    internal fun <T> track(
        observer: DpObserver,
        block: () -> T,
    ): T {
        trackingStack += observer
        try {
            return block()
        } finally {
            trackingStack.removeAt(trackingStack.size - 1)
        }
    }

    /**
     * Runs [block] without dependency tracking.
     */
    public fun <T> untracked(block: () -> T): T {
        val saved = trackingStack.toList()
        trackingStack.clear()
        try {
            return block()
        } finally {
            trackingStack.clear()
            trackingStack += saved
        }
    }

    internal fun onCellChanged(
        cell: DpCell<*>,
        old: Any?,
        new: Any?,
    ) {
        @Suppress("UNCHECKED_CAST")
        val typed = cell as DpCell<Any?>
        pendingNotifications += { typed.notifyListeners(old, new) }
        val observers = cell.observerSnapshot()
        propagationDepth += 1
        try {
            for (observer in observers) observer.onDependencyChanged(cell)
        } finally {
            propagationDepth -= 1
        }
        if (batchDepth == 0 && propagationDepth == 0) flush()
    }

    internal fun scheduleEffect(effect: DpEffect) {
        if (effect !in pendingEffects) pendingEffects += effect
        if (batchDepth == 0 && !flushing && propagationDepth == 0) flush()
    }

    /**
     * Opens a batch: notifications and effects coalesce until the
     * outermost batch closes, then one flush runs. Batches nest.
     */
    public fun <T> batch(block: () -> T): T {
        batchDepth += 1
        try {
            return block()
        } finally {
            batchDepth -= 1
            if (batchDepth == 0) flush()
        }
    }

    /**
     * Runs pending notifications and effects in priority order.
     * Effects scheduled during the flush run in the same flush,
     * bounded by [maxRounds] to catch feedback loops.
     */
    public fun flush(maxRounds: Int = 100) {
        if (flushing) return
        flushing = true
        try {
            var rounds = 0
            while (pendingNotifications.isNotEmpty() || pendingEffects.isNotEmpty()) {
                rounds += 1
                if (rounds > maxRounds) {
                    pendingNotifications.clear()
                    pendingEffects.clear()
                    throw IllegalStateException(
                        "Reactive flush exceeded $maxRounds rounds in scope $name; " +
                            "an effect is probably writing to its own dependency",
                    )
                }
                val notifications = pendingNotifications.toList()
                pendingNotifications.clear()
                for (notify in notifications) notify()
                val effects = pendingEffects.sortedBy { it.priority }
                pendingEffects.clear()
                for (effect in effects) effect.runIfDirty()
            }
            flushCount += 1
        } finally {
            flushing = false
        }
    }

    /**
     * Number of effects waiting for the next flush.
     */
    public val pendingEffectCount: Int get() = pendingEffects.size

    public companion object {
        /**
         * Shared default scope.
         */
        public val Default: DpReactiveScope = DpReactiveScope("default")
    }
}

/**
 * Lazily evaluated derived value with dynamic dependency tracking.
 * Dependencies are re-recorded on every evaluation, so conditional
 * reads subscribe only to the branch actually taken. A computed
 * re-evaluates only when a dependency version advanced, and
 * downstream observers are notified only when the result changed
 * under the equality policy.
 */
public class DpComputed<T>(
    public val name: String = "",
    public val scope: DpReactiveScope = DpReactiveScope.Default,
    public val policy: DpEqualityPolicy = DpEqualityPolicy.Structural,
    private val compute: () -> T,
) : DpObserver {
    private var cached: T? = null
    private var hasValue = false
    private var dirty = true
    private val dependencies = mutableSetOf<DpCell<*>>()
    private val dependencyVersions = mutableMapOf<DpCell<*>, Long>()
    private val downstream = mutableSetOf<DpObserver>()
    private var evaluating = false

    /**
     * How many times the compute function actually ran.
     */
    public var evaluationCount: Int = 0
        private set

    override val observerName: String get() = if (name.isEmpty()) "computed" else name

    internal fun recordDependency(cell: DpCell<*>) {
        dependencies += cell
        dependencyVersions[cell] = cell.version
    }

    override fun onDependencyChanged(source: DpCell<*>) {
        if (!dirty) {
            dirty = true
            for (observer in downstream.toList()) observer.onDependencyChanged(source)
        }
    }

    /**
     * Current value, re-evaluating when a dependency changed.
     * Reading inside another observer registers this computed's
     * dependencies transitively through version checking on read.
     */
    public val value: T
        @Suppress("UNCHECKED_CAST")
        get() {
            if (evaluating) {
                throw IllegalStateException("Cycle detected in computed '$observerName'")
            }
            if (dirty || !hasValue) reevaluate()
            scope.currentObserver()?.let { observer ->
                if (observer !== this) downstream += observer
            }
            return cached as T
        }

    /**
     * Reads the cached value without forcing evaluation; null when
     * never evaluated.
     */
    public fun peek(): T? = if (hasValue) cached else null

    /**
     * True when a dependency changed since the last evaluation.
     */
    public val isDirty: Boolean get() = dirty

    /**
     * Dependency names recorded at the last evaluation.
     */
    public fun dependencyNames(): Set<String> = dependencies.map { it.name }.toSet()

    private fun reevaluate() {
        for (dependency in dependencies) dependency.removeObserver(this)
        dependencies.clear()
        dependencyVersions.clear()
        evaluating = true
        val newValue: T
        try {
            newValue = scope.track(this) { compute() }
        } finally {
            evaluating = false
        }
        evaluationCount += 1
        val changed =
            !hasValue ||
                when (policy) {
                    DpEqualityPolicy.Structural -> cached != newValue
                    DpEqualityPolicy.Referential -> cached !== newValue
                    DpEqualityPolicy.NeverEqual -> true
                    DpEqualityPolicy.AlwaysEqual -> false
                }
        cached = newValue
        hasValue = true
        dirty = false
        if (changed) {
            for (observer in downstream.toList()) {
                if (observer is DpEffect) scope.scheduleEffect(observer)
            }
        }
    }

    /**
     * Registers a downstream observer notified on change.
     */
    public fun addDownstream(observer: DpObserver) {
        downstream += observer
    }

    /**
     * Removes a downstream observer.
     */
    public fun removeDownstream(observer: DpObserver) {
        downstream -= observer
    }

    /**
     * Forces re-evaluation on next read.
     */
    public fun invalidate() {
        if (!dirty) {
            dirty = true
            for (observer in downstream.toList()) {
                if (observer is DpEffect) scope.scheduleEffect(observer)
            }
        }
    }
}

/**
 * Side-effecting observer: runs once on creation, then re-runs when
 * a tracked dependency changes. Cleanups registered during a run
 * execute before the next run and on disposal, in reverse order.
 */
public class DpEffect(
    public val name: String = "",
    public val scope: DpReactiveScope = DpReactiveScope.Default,
    override val priority: Int = 0,
    private val body: DpEffectScope.() -> Unit,
) : DpObserver {
    private val dependencies = mutableSetOf<DpCell<*>>()
    private val cleanups = mutableListOf<() -> Unit>()
    private var dirty = false
    private var disposed = false

    /**
     * How many times the effect body ran.
     */
    public var runCount: Int = 0
        private set

    override val observerName: String get() = if (name.isEmpty()) "effect" else name

    init {
        run()
    }

    internal fun recordDependency(cell: DpCell<*>) {
        dependencies += cell
    }

    override fun onDependencyChanged(source: DpCell<*>) {
        if (disposed) return
        dirty = true
        scope.scheduleEffect(this)
    }

    internal fun runIfDirty() {
        if (dirty && !disposed) run()
    }

    private fun run() {
        dirty = false
        for (cleanup in cleanups.asReversed()) cleanup()
        cleanups.clear()
        for (dependency in dependencies) dependency.removeObserver(this)
        dependencies.clear()
        runCount += 1
        val effectScope = DpEffectScope { cleanups += it }
        scope.track(this) { effectScope.body() }
    }

    /**
     * Stops the effect and runs cleanups.
     */
    public fun dispose() {
        if (disposed) return
        disposed = true
        for (cleanup in cleanups.asReversed()) cleanup()
        cleanups.clear()
        for (dependency in dependencies) dependency.removeObserver(this)
        dependencies.clear()
    }

    /**
     * True after disposal.
     */
    public val isDisposed: Boolean get() = disposed
}

/**
 * Receiver available inside an effect body.
 */
public class DpEffectScope internal constructor(
    private val registerCleanup: (() -> Unit) -> Unit,
) {
    /**
     * Registers [cleanup] to run before the next effect run.
     */
    public fun onCleanup(cleanup: () -> Unit) {
        registerCleanup(cleanup)
    }
}

/**
 * Factories for common derived values, built on [DpComputed] so
 * dependency tracking stays uniform.
 */
public object DpDerived {
    /**
     * Maps a cell through [transform].
     */
    public fun <A, B> map(
        cell: DpCell<A>,
        name: String = "",
        transform: (A) -> B,
    ): DpComputed<B> = DpComputed(name, cell.scope) { transform(cell.value) }

    /**
     * Combines two cells.
     */
    public fun <A, B, C> combine(
        first: DpCell<A>,
        second: DpCell<B>,
        name: String = "",
        combine: (A, B) -> C,
    ): DpComputed<C> =
        DpComputed(name, first.scope) {
            combine(first.value, second.value)
        }

    /**
     * Combines three cells.
     */
    public fun <A, B, C, D> combine3(
        first: DpCell<A>,
        second: DpCell<B>,
        third: DpCell<C>,
        name: String = "",
        combine: (A, B, C) -> D,
    ): DpComputed<D> =
        DpComputed(name, first.scope) {
            combine(first.value, second.value, third.value)
        }

    /**
     * Boolean negation of a cell.
     */
    public fun not(
        cell: DpCell<Boolean>,
        name: String = "",
    ): DpComputed<Boolean> = map(cell, name) { !it }

    /**
     * Logical and of two boolean cells.
     */
    public fun and(
        first: DpCell<Boolean>,
        second: DpCell<Boolean>,
        name: String = "",
    ): DpComputed<Boolean> = combine(first, second, name) { a, b -> a && b }

    /**
     * Logical or of two boolean cells.
     */
    public fun or(
        first: DpCell<Boolean>,
        second: DpCell<Boolean>,
        name: String = "",
    ): DpComputed<Boolean> = combine(first, second, name) { a, b -> a || b }

    /**
     * Sum of numeric cells.
     */
    public fun sum(
        cells: List<DpCell<Double>>,
        name: String = "",
    ): DpComputed<Double> {
        val scope = cells.firstOrNull()?.scope ?: DpReactiveScope.Default
        return DpComputed(name, scope) { cells.sumOf { it.value } }
    }

    /**
     * Clamped view of a numeric cell.
     */
    public fun clamped(
        cell: DpCell<Double>,
        min: Double,
        max: Double,
        name: String = "",
    ): DpComputed<Double> = map(cell, name) { it.coerceIn(min, max) }

    /**
     * Debounced-by-value view: only changes when the source moves by
     * at least [epsilon] from the last emitted value.
     */
    public fun quantized(
        cell: DpCell<Double>,
        epsilon: Double,
        name: String = "",
    ): DpComputed<Double> {
        var last = cell.peek()
        return DpComputed(name, cell.scope, DpEqualityPolicy.AlwaysEqual) {
            val current = cell.value
            if (kotlin.math.abs(current - last) >= epsilon) last = current
            last
        }
    }
}
