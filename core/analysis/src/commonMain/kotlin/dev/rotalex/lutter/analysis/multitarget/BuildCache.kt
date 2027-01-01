package dev.rotalex.lutter.analysis.multitarget

/**
 * Cache statistics snapshot.
 */
public data class CacheStats(
    val hits: Long = 0,
    val misses: Long = 0,
    val evictions: Long = 0,
    val expirations: Long = 0,
    val puts: Long = 0,
    val currentEntries: Int = 0,
    val currentBytes: Long = 0,
) {
    /**
     * Hit ratio between zero and one.
     */
    public fun hitRatio(): Double {
        val total = hits + misses
        return if (total == 0L) 0.0 else hits.toDouble() / total
    }
}

/**
 * One cached value with accounting metadata.
 */
public data class CacheEntry<V>(
    val key: String,
    val value: V,
    val sizeBytes: Long,
    val storedAtMillis: Long,
    val lastAccessMillis: Long,
    val accessCount: Long = 0,
)

/**
 * Bounded LRU cache with byte budget and optional time to live.
 *
 * Time is injected so tests and benchmarks stay deterministic.
 */
public class LruCache<V>(
    public val maxEntries: Int = 512,
    public val maxBytes: Long = 32L * 1024 * 1024,
    public val ttlMillis: Long = 0,
    private val clock: () -> Long = { 0L },
) {
    private val entries = LinkedHashMap<String, CacheEntry<V>>()
    private var hits = 0L
    private var misses = 0L
    private var evictions = 0L
    private var expirations = 0L
    private var puts = 0L
    private var bytes = 0L

    /**
     * Looks up a value, refreshing recency on hit.
     */
    public fun get(key: String): V? {
        val entry = entries[key]
        if (entry == null) {
            misses++
            return null
        }
        if (isExpired(entry)) {
            removeInternal(key)
            expirations++
            misses++
            return null
        }
        hits++
        entries.remove(key)
        entries[key] = entry.copy(lastAccessMillis = clock(), accessCount = entry.accessCount + 1)
        return entry.value
    }

    /**
     * Returns a value without touching statistics or recency.
     */
    public fun peek(key: String): V? {
        val entry = entries[key] ?: return null
        return if (isExpired(entry)) null else entry.value
    }

    /**
     * Stores a value, evicting least recently used entries to fit budgets.
     *
     * Values larger than the whole byte budget are not stored.
     */
    public fun put(
        key: String,
        value: V,
        sizeBytes: Long,
    ): Boolean {
        if (sizeBytes > maxBytes) return false
        entries.remove(key)?.let { bytes -= it.sizeBytes }
        val now = clock()
        entries[key] = CacheEntry(key, value, sizeBytes, now, now)
        bytes += sizeBytes
        puts++
        evictToFit()
        return entries.containsKey(key)
    }

    /**
     * Computes and stores a value on miss.
     */
    public fun getOrPut(
        key: String,
        sizeBytes: Long,
        compute: () -> V,
    ): V {
        get(key)?.let { return it }
        val value = compute()
        put(key, value, sizeBytes)
        return value
    }

    /**
     * Removes one entry, returning true when it existed.
     */
    public fun invalidate(key: String): Boolean = removeInternal(key)

    /**
     * Removes every entry whose key starts with a prefix.
     */
    public fun invalidatePrefix(prefix: String): Int {
        val keys = entries.keys.filter { it.startsWith(prefix) }
        for (key in keys) removeInternal(key)
        return keys.size
    }

    /**
     * Removes expired entries, returning how many were dropped.
     */
    public fun purgeExpired(): Int {
        val keys = entries.values.filter { isExpired(it) }.map { it.key }
        for (key in keys) {
            removeInternal(key)
            expirations++
        }
        return keys.size
    }

    /**
     * Clears all entries; statistics are kept.
     */
    public fun clear() {
        entries.clear()
        bytes = 0
    }

    /**
     * Keys from least to most recently used.
     */
    public fun keysLruFirst(): List<String> = entries.keys.toList()

    /**
     * Current statistics.
     */
    public fun stats(): CacheStats =
        CacheStats(
            hits = hits,
            misses = misses,
            evictions = evictions,
            expirations = expirations,
            puts = puts,
            currentEntries = entries.size,
            currentBytes = bytes,
        )

    private fun isExpired(entry: CacheEntry<V>): Boolean = ttlMillis > 0 && clock() - entry.storedAtMillis > ttlMillis

    private fun removeInternal(key: String): Boolean {
        val removed = entries.remove(key) ?: return false
        bytes -= removed.sizeBytes
        return true
    }

    private fun evictToFit() {
        while (entries.size > maxEntries || bytes > maxBytes) {
            val eldest = entries.keys.firstOrNull() ?: break
            removeInternal(eldest)
            evictions++
        }
    }
}

/**
 * Cache key composition for generated output.
 */
public data class OutputCacheKey(
    val unitId: String,
    val unitHash: String,
    val target: String,
    val generatorVersion: String,
    val optionsHash: String = "",
) {
    /**
     * Stable string form used as the cache key.
     */
    public fun encode(): String = listOf(unitId, unitHash, target, generatorVersion, optionsHash).joinToString("|")

    /**
     * Content addressed digest of the key.
     */
    public fun digest(): String = MtHashing.sha256Hex(encode())
}

/**
 * Two level cache: a small hot level in front of a larger cold level.
 */
public class TwoLevelCache<V>(
    private val hot: LruCache<V>,
    private val cold: LruCache<V>,
) {
    /**
     * Looks up hot first, promoting cold hits into the hot level.
     */
    public fun get(
        key: String,
        sizeBytes: Long = 0,
    ): V? {
        hot.get(key)?.let { return it }
        val value = cold.get(key) ?: return null
        hot.put(key, value, sizeBytes)
        return value
    }

    /**
     * Stores into both levels.
     */
    public fun put(
        key: String,
        value: V,
        sizeBytes: Long,
    ) {
        cold.put(key, value, sizeBytes)
        hot.put(key, value, sizeBytes)
    }

    /**
     * Invalidates both levels.
     */
    public fun invalidate(key: String) {
        hot.invalidate(key)
        cold.invalidate(key)
    }

    /**
     * Combined statistics of both levels.
     */
    public fun stats(): Pair<CacheStats, CacheStats> = hot.stats() to cold.stats()
}

/**
 * Content addressed store: values keyed by their own hash, deduplicated.
 */
public class ContentAddressedStore {
    private val blobs = LinkedHashMap<String, String>()
    private var deduplicated = 0L

    /**
     * Stores content, returning its hash. Identical content is stored once.
     */
    public fun put(content: String): String {
        val hash = MtHashing.sha256Hex(content)
        if (hash in blobs) {
            deduplicated++
        } else {
            blobs[hash] = content
        }
        return hash
    }

    /**
     * Retrieves content by hash.
     */
    public fun get(hash: String): String? = blobs[hash]

    /**
     * Returns true when content is present and intact.
     */
    public fun verify(hash: String): Boolean {
        val content = blobs[hash] ?: return false
        return MtHashing.sha256Hex(content) == hash
    }

    /**
     * Number of distinct blobs.
     */
    public fun size(): Int = blobs.size

    /**
     * Total stored bytes across distinct blobs.
     */
    public fun totalBytes(): Long = blobs.values.sumOf { it.length.toLong() }

    /**
     * How many puts were deduplicated.
     */
    public fun deduplicatedCount(): Long = deduplicated

    /**
     * Drops blobs not referenced by the given hash set, returning the count.
     */
    public fun collectGarbage(referenced: Set<String>): Int {
        val dead = blobs.keys.filter { it !in referenced }
        for (hash in dead) blobs.remove(hash)
        return dead.size
    }

    /**
     * Manifest of hash to size, sorted by hash.
     */
    public fun manifest(): Map<String, Int> = blobs.entries.sortedBy { it.key }.associate { it.key to it.value.length }
}

/**
 * Negative cache remembering failures so broken units are not retried blindly.
 */
public class FailureCache(
    public val maxEntries: Int = 128,
    public val cooldownMillis: Long = 60_000,
    private val clock: () -> Long = { 0L },
) {
    private data class Failure(
        val message: String,
        val atMillis: Long,
        val count: Int,
    )

    private val failures = LinkedHashMap<String, Failure>()

    /**
     * Records a failure for a key.
     */
    public fun record(
        key: String,
        message: String,
    ) {
        val previous = failures.remove(key)
        failures[key] = Failure(message, clock(), (previous?.count ?: 0) + 1)
        while (failures.size > maxEntries) {
            failures.remove(failures.keys.first())
        }
    }

    /**
     * Returns true when the key failed recently and should be skipped.
     */
    public fun shouldSkip(key: String): Boolean {
        val failure = failures[key] ?: return false
        return clock() - failure.atMillis < cooldownMillis
    }

    /**
     * Failure count for a key.
     */
    public fun failureCount(key: String): Int = failures[key]?.count ?: 0

    /**
     * Clears a key after a success.
     */
    public fun clear(key: String) {
        failures.remove(key)
    }
}

/**
 * Estimates generated size from canonical size with a per target factor.
 */
public fun estimateOutputBytes(
    canonicalBytes: Int,
    targetName: String,
): Long {
    val factor =
        when (targetName) {
            "COMPOSE_MP" -> 2.4
            "FLUTTER" -> 2.1
            "REACT_NATIVE" -> 2.6
            "REACT_WEB" -> 2.5
            "HTML_CSS" -> 1.8
            "SWIFTUI" -> 2.2
            "ANDROID_XML" -> 1.6
            else -> 2.0
        }
    return (canonicalBytes * factor).toLong().coerceAtLeast(64)
}
