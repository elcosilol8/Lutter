package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * Binary-heap priority queue; smallest priority first, FIFO among
 * equals via an insertion sequence number.
 */
public class DpPriorityQueue<T>(
    private val priorityOf: (T) -> Double,
) {
    private data class Node<T>(
        val item: T,
        val priority: Double,
        val sequence: Long,
    )

    private val heap = mutableListOf<Node<T>>()
    private var nextSequence = 0L

    /**
     * Element count.
     */
    public val size: Int get() = heap.size

    /**
     * True when empty.
     */
    public val isEmpty: Boolean get() = heap.isEmpty()

    /**
     * Inserts an element.
     */
    public fun push(item: T) {
        heap += Node(item, priorityOf(item), nextSequence++)
        bubbleUp(heap.size - 1)
    }

    /**
     * Smallest element without removing it.
     */
    public fun peek(): T? = heap.firstOrNull()?.item

    /**
     * Removes and returns the smallest element.
     */
    public fun pop(): T? {
        if (heap.isEmpty()) return null
        val top = heap[0]
        val last = heap.removeAt(heap.size - 1)
        if (heap.isNotEmpty()) {
            heap[0] = last
            bubbleDown(0)
        }
        return top.item
    }

    private fun less(
        first: Node<T>,
        second: Node<T>,
    ): Boolean =
        first.priority < second.priority ||
            (first.priority == second.priority && first.sequence < second.sequence)

    private fun bubbleUp(index: Int) {
        var current = index
        while (current > 0) {
            val parent = (current - 1) / 2
            if (!less(heap[current], heap[parent])) break
            val tmp = heap[current]
            heap[current] = heap[parent]
            heap[parent] = tmp
            current = parent
        }
    }

    private fun bubbleDown(index: Int) {
        var current = index
        while (true) {
            val left = current * 2 + 1
            val right = left + 1
            var smallest = current
            if (left < heap.size && less(heap[left], heap[smallest])) smallest = left
            if (right < heap.size && less(heap[right], heap[smallest])) smallest = right
            if (smallest == current) break
            val tmp = heap[current]
            heap[current] = heap[smallest]
            heap[smallest] = tmp
            current = smallest
        }
    }

    /**
     * Drains the queue in priority order.
     */
    public fun drain(): List<T> {
        val result = mutableListOf<T>()
        while (true) result += pop() ?: break
        return result
    }
}

/**
 * Fixed-capacity ring buffer overwriting oldest entries, for
 * sample streams and logs.
 */
public class DpRingBuffer<T>(
    public val capacity: Int,
) {
    private val storage = mutableListOf<T?>()
    private var head = 0
    private var count = 0

    init {
        repeat(capacity) { storage += null }
    }

    /**
     * Current element count.
     */
    public val size: Int get() = count

    /**
     * True when full (next add overwrites).
     */
    public val isFull: Boolean get() = count == capacity

    /**
     * Adds an element, overwriting the oldest when full.
     */
    public fun add(item: T) {
        if (capacity == 0) return
        val index = (head + count) % capacity
        storage[index] = item
        if (count < capacity) {
            count += 1
        } else {
            head = (head + 1) % capacity
        }
    }

    /**
     * Element by age index: 0 is oldest.
     */
    public fun get(index: Int): T? {
        if (index !in 0 until count) return null
        return storage[(head + index) % capacity]
    }

    /**
     * Newest element.
     */
    public fun last(): T? = get(count - 1)

    /**
     * Snapshot oldest to newest.
     */
    public fun toList(): List<T> = (0 until count).mapNotNull { get(it) }

    /**
     * Clears the buffer.
     */
    public fun clear() {
        head = 0
        count = 0
        for (i in storage.indices) storage[i] = null
    }
}

/**
 * Trie for prefix search and autocomplete over string keys.
 */
public class DpTrie {
    private class Node {
        val children = mutableMapOf<Char, Node>()
        var isWord = false
        var frequency = 0
    }

    private val root = Node()

    /**
     * Word count.
     */
    public var wordCount: Int = 0
        private set

    /**
     * Inserts a word, bumping its frequency.
     */
    public fun insert(word: String) {
        var node = root
        for (char in word.lowercase()) {
            node = node.children.getOrPut(char) { Node() }
        }
        if (!node.isWord) wordCount += 1
        node.isWord = true
        node.frequency += 1
    }

    /**
     * True when [word] was inserted exactly.
     */
    public fun contains(word: String): Boolean {
        var node = root
        for (char in word.lowercase()) {
            node = node.children[char] ?: return false
        }
        return node.isWord
    }

    /**
     * True when any word starts with [prefix].
     */
    public fun hasPrefix(prefix: String): Boolean {
        var node = root
        for (char in prefix.lowercase()) {
            node = node.children[char] ?: return false
        }
        return true
    }

    /**
     * Completions for [prefix], most frequent first, capped.
     */
    public fun completions(
        prefix: String,
        limit: Int = 10,
    ): List<String> {
        var node = root
        val lower = prefix.lowercase()
        for (char in lower) {
            node = node.children[char] ?: return emptyList()
        }
        val results = mutableListOf<Pair<String, Int>>()

        fun walk(
            current: Node,
            built: String,
        ) {
            if (current.isWord) results += built to current.frequency
            for ((char, child) in current.children) walk(child, built + char)
        }
        walk(node, lower)
        return results
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first },
            ).take(limit)
            .map { it.first }
    }

    /**
     * Removes a word; returns whether it existed.
     */
    public fun remove(word: String): Boolean {
        fun recurse(
            node: Node,
            index: Int,
        ): Boolean {
            if (index == word.length) {
                if (!node.isWord) return false
                node.isWord = false
                wordCount -= 1
                return node.children.isEmpty()
            }
            val char = word.lowercase()[index]
            val child = node.children[char] ?: return false
            if (recurse(child, index + 1)) node.children.remove(char)
            return !node.isWord && node.children.isEmpty()
        }
        val existed = contains(word)
        if (existed) recurse(root, 0)
        return existed
    }
}

/**
 * Union-find with path compression and union by rank, for grouping
 * connected layout regions or selection clusters.
 */
public class DpUnionFind {
    private val parent = mutableMapOf<String, String>()
    private val rank = mutableMapOf<String, Int>()

    /**
     * Registers an element as its own set.
     */
    public fun add(id: String) {
        if (id !in parent) {
            parent[id] = id
            rank[id] = 0
        }
    }

    /**
     * Representative of [id]'s set.
     */
    public fun find(id: String): String {
        add(id)
        var root = id
        while (parent[root] != root) root = parent[root]!!
        var current = id
        while (parent[current] != root) {
            val next = parent[current]!!
            parent[current] = root
            current = next
        }
        return root
    }

    /**
     * Merges the sets containing [first] and [second]; returns
     * whether they were separate.
     */
    public fun union(
        first: String,
        second: String,
    ): Boolean {
        val rootFirst = find(first)
        val rootSecond = find(second)
        if (rootFirst == rootSecond) return false
        val rankFirst = rank[rootFirst] ?: 0
        val rankSecond = rank[rootSecond] ?: 0
        when {
            rankFirst < rankSecond -> {
                parent[rootFirst] = rootSecond
            }

            rankFirst > rankSecond -> {
                parent[rootSecond] = rootFirst
            }

            else -> {
                parent[rootSecond] = rootFirst
                rank[rootFirst] = rankFirst + 1
            }
        }
        return true
    }

    /**
     * True when both ids share a set.
     */
    public fun connected(
        first: String,
        second: String,
    ): Boolean = find(first) == find(second)

    /**
     * All groups keyed by representative.
     */
    public fun groups(): Map<String, List<String>> = parent.keys.groupBy { find(it) }

    /**
     * Number of disjoint sets.
     */
    public fun setCount(): Int =
        parent.keys
            .map { find(it) }
            .toSet()
            .size
}

/**
 * Interval set over doubles: merged ranges with add/remove/query,
 * for visible-region and selection-range bookkeeping.
 */
public class DpIntervalSet {
    private val intervals = mutableListOf<DpRange>()

    /**
     * Adds a range, merging overlaps and adjacencies.
     */
    public fun add(range: DpRange) {
        if (range.isEmpty) return
        var merged = range
        val remaining = mutableListOf<DpRange>()
        for (existing in intervals) {
            if (existing.high < merged.low || existing.low > merged.high) {
                remaining += existing
            } else {
                merged = merged.union(existing)
            }
        }
        remaining += merged
        intervals.clear()
        intervals += remaining.sortedBy { it.low }
    }

    /**
     * Removes a range, splitting intervals as needed.
     */
    public fun remove(range: DpRange) {
        val result = mutableListOf<DpRange>()
        for (existing in intervals) {
            when {
                range.high <= existing.low || range.low >= existing.high -> {
                    result += existing
                }

                range.low <= existing.low && range.high >= existing.high -> {
                    Unit
                }

                range.low > existing.low && range.high < existing.high -> {
                    result += DpRange(existing.low, range.low)
                    result += DpRange(range.high, existing.high)
                }

                range.low <= existing.low -> {
                    result += DpRange(range.high, existing.high)
                }

                else -> {
                    result += DpRange(existing.low, range.low)
                }
            }
        }
        intervals.clear()
        intervals += result.filter { !it.isEmpty }.sortedBy { it.low }
    }

    /**
     * True when [value] is covered.
     */
    public fun contains(value: Double): Boolean = intervals.any { it.contains(value) }

    /**
     * Total covered length.
     */
    public fun coveredLength(): Double = intervals.sumOf { it.span }

    /**
     * Merged intervals in order.
     */
    public fun ranges(): List<DpRange> = intervals.toList()

    /**
     * Gaps inside [bounds] not covered by the set.
     */
    public fun gaps(bounds: DpRange): List<DpRange> {
        val result = mutableListOf<DpRange>()
        var cursor = bounds.low
        for (interval in intervals) {
            if (interval.low > cursor) {
                result += DpRange(cursor, minOf(interval.low, bounds.high))
            }
            cursor = maxOf(cursor, interval.high)
            if (cursor >= bounds.high) break
        }
        if (cursor < bounds.high) result += DpRange(cursor, bounds.high)
        return result.filter { !it.isEmpty }
    }
}
