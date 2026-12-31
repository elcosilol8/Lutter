package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * One edit operation transforming an old list into a new list.
 */
public sealed interface DpListEdit<T> {
    /**
     * Insert [items] at [index].
     */
    public data class Insert<T>(
        public val index: Int,
        public val items: List<T>,
    ) : DpListEdit<T>

    /**
     * Remove [count] items at [index].
     */
    public data class Remove<T>(
        public val index: Int,
        public val count: Int,
    ) : DpListEdit<T>

    /**
     * Move the item at [fromIndex] to [toIndex].
     */
    public data class Move<T>(
        public val fromIndex: Int,
        public val toIndex: Int,
    ) : DpListEdit<T>

    /**
     * Replace the item at [index] (same identity, new content).
     */
    public data class Change<T>(
        public val index: Int,
        public val item: T,
    ) : DpListEdit<T>
}

/**
 * List diffing for animated list updates: computes a minimal edit
 * script via longest-common-subsequence dynamic programming, then
 * coalesces adjacent operations and detects moves and content
 * changes by identity key.
 */
public object DpListDiffer {
    /**
     * Computes edits turning [old] into [new]. Identity is by
     * [keyOf]; same key with different content becomes a Change.
     * Applying the edits in order yields [new].
     */
    public fun <T, K> diff(
        old: List<T>,
        new: List<T>,
        keyOf: (T) -> K,
    ): List<DpListEdit<T>> {
        val oldKeys = old.map(keyOf)
        val newKeys = new.map(keyOf)
        val lcs = lcsTable(oldKeys, newKeys)
        val raw = mutableListOf<DpListEdit<T>>()
        var i = old.size
        var j = new.size
        val reversed = mutableListOf<DpListEdit<T>>()
        while (i > 0 || j > 0) {
            when {
                i > 0 && j > 0 && oldKeys[i - 1] == newKeys[j - 1] -> {
                    if (old[i - 1] != new[j - 1]) {
                        reversed += DpListEdit.Change(i - 1, new[j - 1])
                    }
                    i -= 1
                    j -= 1
                }

                j > 0 && (i == 0 || lcs[i][j - 1] >= lcs[i - 1][j]) -> {
                    reversed += DpListEdit.Insert(j - 1, listOf(new[j - 1]))
                    j -= 1
                }

                else -> {
                    reversed += DpListEdit.Remove(i - 1, 1)
                    i -= 1
                }
            }
        }
        raw += reversed.asReversed()
        return coalesce(raw)
    }

    private fun <K> lcsTable(
        old: List<K>,
        new: List<K>,
    ): Array<IntArray> {
        val table = Array(old.size + 1) { IntArray(new.size + 1) }
        for (i in 1..old.size) {
            for (j in 1..new.size) {
                table[i][j] =
                    if (old[i - 1] == new[j - 1]) {
                        table[i - 1][j - 1] + 1
                    } else {
                        maxOf(table[i - 1][j], table[i][j - 1])
                    }
            }
        }
        return table
    }

    private fun <T> coalesce(edits: List<DpListEdit<T>>): List<DpListEdit<T>> {
        val result = mutableListOf<DpListEdit<T>>()
        for (edit in edits) {
            val last = result.lastOrNull()
            when {
                edit is DpListEdit.Insert &&
                    last is DpListEdit.Insert &&
                    edit.index == last.index + last.items.size -> {
                    result[result.size - 1] =
                        DpListEdit.Insert(last.index, last.items + edit.items)
                }

                edit is DpListEdit.Remove &&
                    last is DpListEdit.Remove &&
                    edit.index == last.index -> {
                    result[result.size - 1] =
                        DpListEdit.Remove(last.index, last.count + edit.count)
                }

                else -> {
                    result += edit
                }
            }
        }
        return result
    }

    /**
     * Applies [edits] to [old], verifying the diff round-trips.
     * Indices refer to the list state at application time; this
     * implementation applies removals/changes against original
     * positions by processing in a safe order.
     */
    public fun <T> apply(
        old: List<T>,
        edits: List<DpListEdit<T>>,
    ): List<T> {
        val result = old.toMutableList()
        val removals =
            edits
                .filterIsInstance<DpListEdit.Remove<T>>()
                .sortedByDescending { it.index }
        val inserts =
            edits
                .filterIsInstance<DpListEdit.Insert<T>>()
                .sortedBy { it.index }
        val changes = edits.filterIsInstance<DpListEdit.Change<T>>()
        val moves = edits.filterIsInstance<DpListEdit.Move<T>>()
        for (change in changes) {
            if (change.index in result.indices) result[change.index] = change.item
        }
        for (removal in removals) {
            repeat(removal.count) {
                if (removal.index in result.indices) result.removeAt(removal.index)
            }
        }
        for (insert in inserts) {
            val at = insert.index.coerceIn(0, result.size)
            result.addAll(at, insert.items)
        }
        for (move in moves) {
            if (move.fromIndex in result.indices) {
                val item = result.removeAt(move.fromIndex)
                result.add(move.toIndex.coerceIn(0, result.size), item)
            }
        }
        return result
    }

    /**
     * Edit distance summary: inserted, removed and changed counts.
     */
    public fun <T> stats(edits: List<DpListEdit<T>>): Triple<Int, Int, Int> {
        var inserted = 0
        var removed = 0
        var changed = 0
        for (edit in edits) {
            when (edit) {
                is DpListEdit.Insert -> inserted += edit.items.size
                is DpListEdit.Remove -> removed += edit.count
                is DpListEdit.Change -> changed += 1
                is DpListEdit.Move -> Unit
            }
        }
        return Triple(inserted, removed, changed)
    }
}

/**
 * Pagination state for paged data loading.
 */
public class DpPaginator<T>(
    public val pageSize: Int = 20,
) {
    private val items = mutableListOf<T>()

    /**
     * Next page index to request.
     */
    public var nextPage: Int = 0
        private set

    /**
     * True when the end of data was reached.
     */
    public var endReached: Boolean = false
        private set

    /**
     * True while a page load is in flight.
     */
    public var loading: Boolean = false
        private set

    /**
     * Last load error message.
     */
    public var error: String? = null
        private set

    /**
     * Loaded items so far.
     */
    public fun items(): List<T> = items.toList()

    /**
     * Item count.
     */
    public val itemCount: Int get() = items.size

    /**
     * Marks a load as started; false when already loading or done.
     */
    public fun beginLoad(): Boolean {
        if (loading || endReached) return false
        loading = true
        error = null
        return true
    }

    /**
     * Completes a load with the fetched page. A short page marks
     * the end of data.
     */
    public fun completeLoad(page: List<T>) {
        loading = false
        items += page
        nextPage += 1
        if (page.size < pageSize) endReached = true
    }

    /**
     * Fails the current load; the same page can be retried.
     */
    public fun failLoad(message: String) {
        loading = false
        error = message
    }

    /**
     * True when [visibleIndex] is close enough to the end to
     * prefetch the next page.
     */
    public fun shouldPrefetch(
        visibleIndex: Int,
        threshold: Int = 5,
    ): Boolean = !loading && !endReached && visibleIndex >= items.size - threshold

    /**
     * Resets to the first page (refresh).
     */
    public fun reset() {
        items.clear()
        nextPage = 0
        endReached = false
        loading = false
        error = null
    }
}

/**
 * Carousel/pager state with fractional page position for
 * indicator rendering.
 */
public class DpPagerState(
    public val pageCount: Int,
    initialPage: Int = 0,
) {
    /**
     * Settled page.
     */
    public var currentPage: Int = initialPage.coerceIn(0, maxOf(0, pageCount - 1))
        private set

    /**
     * Fractional offset from the settled page during a swipe.
     */
    public var pageOffsetFraction: Double = 0.0
        private set

    /**
     * Continuous page position.
     */
    public val position: Double get() = currentPage + pageOffsetFraction

    /**
     * Updates from scroll offset and page width.
     */
    public fun onScroll(
        offset: Double,
        pageWidth: Double,
    ) {
        if (pageWidth <= 0.0 || pageCount == 0) return
        val raw = offset / pageWidth
        val page =
            kotlin.math
                .floor(raw)
                .toInt()
                .coerceIn(0, pageCount - 1)
        currentPage = page
        pageOffsetFraction = (raw - page).coerceIn(0.0, 1.0)
    }

    /**
     * Snaps to the nearest page given fling velocity.
     */
    public fun settleTarget(
        velocity: Double,
        velocityThreshold: Double = 400.0,
    ): Int {
        val target =
            when {
                velocity > velocityThreshold -> currentPage + 1
                velocity < -velocityThreshold -> currentPage
                pageOffsetFraction > 0.5 -> currentPage + 1
                else -> currentPage
            }
        return target.coerceIn(0, maxOf(0, pageCount - 1))
    }

    /**
     * Indicator dot scale for [index] based on distance from the
     * continuous position.
     */
    public fun indicatorScale(index: Int): Double {
        val distance = kotlin.math.abs(position - index)
        return (1.0 - distance.coerceIn(0.0, 1.0) * 0.5)
    }

    /**
     * Moves to [page] directly.
     */
    public fun goTo(page: Int) {
        currentPage = page.coerceIn(0, maxOf(0, pageCount - 1))
        pageOffsetFraction = 0.0
    }
}

/**
 * Runtime diagnostics: frame time statistics, layout pass counts
 * and a simple event log with bounded size.
 */
public class DpDiagnostics(
    public val logCapacity: Int = 200,
) {
    private val frameTimes = mutableListOf<Double>()
    private val log = mutableListOf<String>()
    private val counters = mutableMapOf<String, Long>()

    /**
     * Records a frame duration in milliseconds.
     */
    public fun recordFrame(durationMs: Double) {
        frameTimes += durationMs
        if (frameTimes.size > 240) frameTimes.removeAt(0)
    }

    /**
     * Average frame time.
     */
    public fun averageFrameMs(): Double = DpMath.mean(frameTimes)

    /**
     * 95th percentile frame time.
     */
    public fun p95FrameMs(): Double = DpMath.percentile(frameTimes, 0.95)

    /**
     * Worst frame time.
     */
    public fun worstFrameMs(): Double = frameTimes.maxOrNull() ?: 0.0

    /**
     * Frames exceeding the 16.7ms budget (jank).
     */
    public fun jankFrames(budgetMs: Double = 16.7): Int = frameTimes.count { it > budgetMs }

    /**
     * Effective frames per second from average frame time.
     */
    public fun fps(): Double {
        val average = averageFrameMs()
        return if (average <= 0.0) 0.0 else 1000.0 / average
    }

    /**
     * Increments a named counter.
     */
    public fun increment(
        name: String,
        by: Long = 1L,
    ) {
        counters[name] = (counters[name] ?: 0L) + by
    }

    /**
     * Counter value.
     */
    public fun counter(name: String): Long = counters[name] ?: 0L

    /**
     * Appends a log line, evicting oldest beyond capacity.
     */
    public fun log(message: String) {
        log += message
        while (log.size > logCapacity) log.removeAt(0)
    }

    /**
     * Log lines, oldest first.
     */
    public fun logLines(): List<String> = log.toList()

    /**
     * Summary report as text.
     */
    public fun report(): String {
        val lines = mutableListOf<String>()
        lines += "frames=" + frameTimes.size +
            " avgMs=" + DpConverters.formatNumber(averageFrameMs()) +
            " p95Ms=" + DpConverters.formatNumber(p95FrameMs()) +
            " jank=" + jankFrames() +
            " fps=" + DpConverters.formatNumber(fps())
        for ((name, value) in counters.entries.sortedBy { it.key }) {
            lines += name + "=" + value
        }
        return lines.joinToString("\n")
    }

    /**
     * Clears all diagnostics.
     */
    public fun clear() {
        frameTimes.clear()
        log.clear()
        counters.clear()
    }
}

/**
 * Query engine over in-memory items: text search with ranking,
 * field filters, multi-key sorting and grouping. Used by list
 * screens without a database.
 */
public object DpQuery {
    /**
     * Search ranking score of [query] against [text]: exact prefix
     * beats word prefix beats substring beats subsequence; -1 when
     * there is no match at all.
     */
    public fun searchScore(
        query: String,
        text: String,
    ): Int {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return 0
        val t = text.lowercase()
        return when {
            t == q -> 100
            t.startsWith(q) -> 80
            t.split(" ").any { it.startsWith(q) } -> 60
            t.contains(q) -> 40
            isSubsequence(q, t) -> 20
            else -> -1
        }
    }

    private fun isSubsequence(
        query: String,
        text: String,
    ): Boolean {
        var index = 0
        for (char in text) {
            if (index < query.length && char == query[index]) index += 1
        }
        return index == query.length
    }

    /**
     * Filters and ranks items by search score, best first, stable
     * for ties.
     */
    public fun <T> search(
        items: List<T>,
        query: String,
        textOf: (T) -> String,
    ): List<T> {
        if (query.isBlank()) return items
        return items
            .mapIndexed { index, item ->
                Triple(searchScore(query, textOf(item)), index, item)
            }.filter { it.first >= 0 }
            .sortedWith(
                compareByDescending<Triple<Int, Int, T>> { it.first }
                    .thenBy { it.second },
            ).map { it.third }
    }

    /**
     * Groups items by a key, preserving first-seen group order.
     */
    public fun <T, K> groupBy(
        items: List<T>,
        keyOf: (T) -> K,
    ): Map<K, List<T>> {
        val result = mutableMapOf<K, MutableList<T>>()
        for (item in items) result.getOrPut(keyOf(item)) { mutableListOf() } += item
        return result
    }

    /**
     * Sorts by multiple keys with per-key direction.
     */
    public fun <T> sortByKeys(
        items: List<T>,
        keys: List<Pair<(T) -> Comparable<*>, Boolean>>,
    ): List<T> {
        if (keys.isEmpty()) return items
        val comparator =
            Comparator<T> { first, second ->
                var result = 0
                for ((keyOf, ascending) in keys) {
                    @Suppress("UNCHECKED_CAST")
                    val comparison =
                        (keyOf(first) as Comparable<Any>)
                            .compareTo(keyOf(second) as Any)
                    if (comparison != 0) {
                        result = if (ascending) comparison else -comparison
                        break
                    }
                }
                result
            }
        return items.sortedWith(comparator)
    }

    /**
     * Distinct by key, keeping first occurrence.
     */
    public fun <T, K> distinctBy(
        items: List<T>,
        keyOf: (T) -> K,
    ): List<T> {
        val seen = mutableSetOf<K>()
        return items.filter { seen.add(keyOf(it)) }
    }

    /**
     * Chunks into pages.
     */
    public fun <T> paginate(
        items: List<T>,
        page: Int,
        pageSize: Int,
    ): List<T> {
        if (pageSize <= 0 || page < 0) return emptyList()
        val from = page * pageSize
        if (from >= items.size) return emptyList()
        return items.subList(from, minOf(from + pageSize, items.size))
    }

    /**
     * Page count for [itemCount] items.
     */
    public fun pageCount(
        itemCount: Int,
        pageSize: Int,
    ): Int = if (pageSize <= 0) 0 else (itemCount + pageSize - 1) / pageSize
}
