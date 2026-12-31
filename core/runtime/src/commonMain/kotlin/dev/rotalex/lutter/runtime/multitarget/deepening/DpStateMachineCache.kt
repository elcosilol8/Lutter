package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * Finite state machine with guarded transitions, entry/exit
 * actions, transition history and reachability analysis. States
 * and events are strings so machines can be defined from document
 * data.
 */
public class DpStateMachine(
    public val name: String,
    initialState: String,
) {
    private data class Transition(
        val from: String,
        val event: String,
        val to: String,
        val guard: (() -> Boolean)?,
        val action: (() -> Unit)?,
    )

    private val transitions = mutableListOf<Transition>()
    private val entryActions = mutableMapOf<String, MutableList<() -> Unit>>()
    private val exitActions = mutableMapOf<String, MutableList<() -> Unit>>()
    private val listeners = mutableListOf<(String, String, String) -> Unit>()

    /**
     * Current state.
     */
    public var state: String = initialState
        private set

    /**
     * Transition history as (from, event, to) triples.
     */
    private val history = mutableListOf<Triple<String, String, String>>()

    /**
     * Defines a transition.
     */
    public fun on(
        from: String,
        event: String,
        to: String,
        guard: (() -> Boolean)? = null,
        action: (() -> Unit)? = null,
    ): DpStateMachine {
        transitions += Transition(from, event, to, guard, action)
        return this
    }

    /**
     * Defines a transition valid from any state (wildcard).
     */
    public fun onAny(
        event: String,
        to: String,
        guard: (() -> Boolean)? = null,
    ): DpStateMachine = on("*", event, to, guard)

    /**
     * Registers an entry action for [state].
     */
    public fun onEnter(
        state: String,
        action: () -> Unit,
    ): DpStateMachine {
        entryActions.getOrPut(state) { mutableListOf() } += action
        return this
    }

    /**
     * Registers an exit action for [state].
     */
    public fun onExit(
        state: String,
        action: () -> Unit,
    ): DpStateMachine {
        exitActions.getOrPut(state) { mutableListOf() } += action
        return this
    }

    /**
     * Subscribes to transitions (from, event, to).
     */
    public fun addListener(listener: (String, String, String) -> Unit): DpSubscription {
        listeners += listener
        return DpSubscription { listeners -= listener }
    }

    /**
     * True when [event] can fire from the current state.
     */
    public fun canFire(event: String): Boolean =
        transitions.any {
            (it.from == state || it.from == "*") &&
                it.event == event &&
                (it.guard?.invoke() ?: true)
        }

    /**
     * Events fireable from the current state.
     */
    public fun availableEvents(): Set<String> =
        transitions
            .filter { it.from == state || it.from == "*" }
            .map { it.event }
            .toSet()

    /**
     * Fires [event]; returns the new state or null when no
     * transition matched (state unchanged).
     */
    public fun fire(event: String): String? {
        val transition =
            transitions.firstOrNull {
                (it.from == state || it.from == "*") &&
                    it.event == event &&
                    (it.guard?.invoke() ?: true)
            } ?: return null
        val from = state
        exitActions[from]?.forEach { it() }
        transition.action?.invoke()
        state = transition.to
        entryActions[state]?.forEach { it() }
        history += Triple(from, event, state)
        for (listener in listeners.toList()) listener(from, event, state)
        return state
    }

    /**
     * All states mentioned by transitions.
     */
    public fun states(): Set<String> {
        val result = mutableSetOf(state)
        for (transition in transitions) {
            if (transition.from != "*") result += transition.from
            result += transition.to
        }
        return result
    }

    /**
     * States reachable from the current state (ignoring guards).
     */
    public fun reachableStates(): Set<String> {
        val seen = mutableSetOf(state)
        val queue = mutableListOf(state)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (transition in transitions) {
                if ((transition.from == current || transition.from == "*") &&
                    transition.to !in seen
                ) {
                    seen += transition.to
                    queue += transition.to
                }
            }
        }
        return seen
    }

    /**
     * States with no outgoing transitions (terminal states).
     */
    public fun terminalStates(): Set<String> =
        states()
            .filter { candidate ->
                transitions.none { it.from == candidate || it.from == "*" }
            }.toSet()

    /**
     * Transition history copy.
     */
    public fun history(): List<Triple<String, String, String>> = history.toList()

    /**
     * Resets to [initialState], clearing history.
     */
    public fun reset(initialState: String) {
        state = initialState
        history.clear()
    }
}

/**
 * LRU cache with optional TTL expiry, size accounting and stats.
 * Time is supplied by the caller for determinism.
 */
public class DpLruCache<K, V>(
    public val capacity: Int = 128,
    public val ttlMs: Long? = null,
) {
    private data class Entry<V>(
        val value: V,
        val storedAtMs: Long,
        val sizeBytes: Long,
    )

    private val entries = mutableMapOf<K, Entry<V>>()
    private val order = mutableListOf<K>()

    /**
     * Cache hits.
     */
    public var hits: Int = 0
        private set

    /**
     * Cache misses (including expired).
     */
    public var misses: Int = 0
        private set

    /**
     * Evictions due to capacity.
     */
    public var evictions: Int = 0
        private set

    /**
     * Entry count.
     */
    public val size: Int get() = entries.size

    /**
     * Total accounted size in bytes.
     */
    public val totalBytes: Long get() = entries.values.sumOf { it.sizeBytes }

    /**
     * Gets a value, promoting it to most-recently-used.
     */
    public fun get(
        key: K,
        nowMs: Long = 0L,
    ): V? {
        val entry = entries[key]
        if (entry == null) {
            misses += 1
            return null
        }
        if (ttlMs != null && nowMs - entry.storedAtMs > ttlMs) {
            remove(key)
            misses += 1
            return null
        }
        hits += 1
        order.remove(key)
        order += key
        return entry.value
    }

    /**
     * Stores a value, evicting least-recently-used beyond capacity.
     */
    public fun put(
        key: K,
        value: V,
        nowMs: Long = 0L,
        sizeBytes: Long = 0L,
    ) {
        entries[key] = Entry(value, nowMs, sizeBytes)
        order.remove(key)
        order += key
        while (order.size > capacity) {
            val evicted = order.removeAt(0)
            entries.remove(evicted)
            evictions += 1
        }
    }

    /**
     * Gets or computes and stores.
     */
    public fun getOrPut(
        key: K,
        nowMs: Long = 0L,
        compute: () -> V,
    ): V {
        get(key, nowMs)?.let { return it }
        val value = compute()
        put(key, value, nowMs)
        return value
    }

    /**
     * Removes one entry.
     */
    public fun remove(key: K): Boolean {
        order.remove(key)
        return entries.remove(key) != null
    }

    /**
     * Removes expired entries; returns how many went.
     */
    public fun purgeExpired(nowMs: Long): Int {
        val ttl = ttlMs ?: return 0
        val expired =
            entries.entries
                .filter { nowMs - it.value.storedAtMs > ttl }
                .map { it.key }
        for (key in expired) remove(key)
        return expired.size
    }

    /**
     * Keys from least to most recently used.
     */
    public fun keysLruFirst(): List<K> = order.toList()

    /**
     * Hit rate in the unit interval.
     */
    public fun hitRate(): Double {
        val total = hits + misses
        return if (total == 0) 0.0 else hits.toDouble() / total
    }

    /**
     * Clears entries (stats kept).
     */
    public fun clear() {
        entries.clear()
        order.clear()
    }
}

/**
 * Memoizer for pure functions with bounded memory.
 */
public class DpMemoizer<A, R>(
    capacity: Int = 256,
    private val function: (A) -> R,
) {
    private val cache = DpLruCache<A, R>(capacity)

    /**
     * Computes or returns the memoized result.
     */
    public operator fun invoke(argument: A): R = cache.getOrPut(argument) { function(argument) }

    /**
     * Hit rate of the underlying cache.
     */
    public fun hitRate(): Double = cache.hitRate()

    /**
     * Clears memoized results.
     */
    public fun clear() {
        cache.clear()
    }
}

/**
 * Rate limiter (token bucket) for protecting downstream work.
 */
public class DpRateLimiter(
    public val capacity: Double,
    public val refillPerSecond: Double,
) {
    private var tokens: Double = capacity
    private var lastRefillMs: Long = 0L

    /**
     * Tries to take [cost] tokens at [nowMs].
     */
    public fun tryAcquire(
        nowMs: Long,
        cost: Double = 1.0,
    ): Boolean {
        refill(nowMs)
        if (tokens >= cost) {
            tokens -= cost
            return true
        }
        return false
    }

    private fun refill(nowMs: Long) {
        val elapsed = (nowMs - lastRefillMs).coerceAtLeast(0L) / 1000.0
        tokens = minOf(capacity, tokens + elapsed * refillPerSecond)
        lastRefillMs = nowMs
    }

    /**
     * Tokens available at [nowMs].
     */
    public fun available(nowMs: Long): Double {
        refill(nowMs)
        return tokens
    }

    /**
     * Milliseconds until [cost] tokens are available.
     */
    public fun waitTimeMs(
        nowMs: Long,
        cost: Double = 1.0,
    ): Long {
        refill(nowMs)
        if (tokens >= cost) return 0L
        if (refillPerSecond <= 0.0) return Long.MAX_VALUE
        return kotlin.math.ceil((cost - tokens) / refillPerSecond * 1000.0).toLong()
    }
}

/**
 * Debounce and throttle timing policies as pure state machines;
 * the host supplies timestamps and executes returned actions.
 */
public class DpDebouncer(
    public val delayMs: Long,
    public val maxWaitMs: Long? = null,
) {
    private var pendingSinceMs: Long? = null
    private var firstPendingMs: Long? = null

    /**
     * Records a call at [nowMs]; returns true when it should run
     * immediately because maxWait was exceeded.
     */
    public fun call(nowMs: Long): Boolean {
        if (firstPendingMs == null) firstPendingMs = nowMs
        pendingSinceMs = nowMs
        val maxWait = maxWaitMs
        if (maxWait != null && nowMs - firstPendingMs!! >= maxWait) {
            reset()
            return true
        }
        return false
    }

    /**
     * True when the debounced action is due at [nowMs].
     */
    public fun isDue(nowMs: Long): Boolean {
        val since = pendingSinceMs ?: return false
        return nowMs - since >= delayMs
    }

    /**
     * Time remaining until due, or null when nothing pending.
     */
    public fun remainingMs(nowMs: Long): Long? {
        val since = pendingSinceMs ?: return null
        return maxOf(0L, delayMs - (nowMs - since))
    }

    /**
     * Consumes the pending action when due.
     */
    public fun consumeIfDue(nowMs: Long): Boolean {
        if (!isDue(nowMs)) return false
        reset()
        return true
    }

    /**
     * Cancels any pending action.
     */
    public fun cancel() {
        reset()
    }

    private fun reset() {
        pendingSinceMs = null
        firstPendingMs = null
    }
}
