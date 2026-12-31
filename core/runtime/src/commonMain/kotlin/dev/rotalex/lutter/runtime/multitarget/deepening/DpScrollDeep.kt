package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * Scroll state for one axis: offset clamped to content bounds,
 * overscroll tracking, and edge detection.
 */
public class DpScrollAxis(
    public val viewportSize: Double,
    public val contentSize: Double,
) {
    /**
     * Current scroll offset.
     */
    public var offset: Double = 0.0
        private set

    /**
     * Maximum offset (content minus viewport, floored at zero).
     */
    public val maxOffset: Double get() = maxOf(0.0, contentSize - viewportSize)

    /**
     * True when content exceeds the viewport.
     */
    public val canScroll: Boolean get() = maxOffset > 0.0

    /**
     * Fraction scrolled in the unit interval.
     */
    public val fraction: Double
        get() = if (maxOffset == 0.0) 0.0 else offset / maxOffset

    /**
     * True at the start edge.
     */
    public val atStart: Boolean get() = offset <= 0.0

    /**
     * True at the end edge.
     */
    public val atEnd: Boolean get() = offset >= maxOffset

    /**
     * Scrolls by [delta]; returns the amount actually consumed
     * (the rest is available for nested-scroll parents).
     */
    public fun scrollBy(delta: Double): Double {
        val target = (offset + delta).coerceIn(0.0, maxOffset)
        val consumed = target - offset
        offset = target
        return consumed
    }

    /**
     * Scrolls to an absolute offset, clamped.
     */
    public fun scrollTo(value: Double) {
        offset = value.coerceIn(0.0, maxOffset)
    }

    /**
     * Offset needed to reveal the range [start, end] with minimal
     * movement, honoring [padding].
     */
    public fun offsetToReveal(
        start: Double,
        end: Double,
        padding: Double = 0.0,
    ): Double {
        val visibleStart = offset
        val visibleEnd = offset + viewportSize
        return when {
            start - padding < visibleStart -> {
                (start - padding).coerceIn(0.0, maxOffset)
            }

            end + padding > visibleEnd -> {
                (end + padding - viewportSize).coerceIn(0.0, maxOffset)
            }

            else -> {
                offset
            }
        }
    }

    /**
     * True when [position] is inside the viewport.
     */
    public fun isVisible(position: Double): Boolean = position >= offset && position <= offset + viewportSize

    /**
     * Visible fraction of an item spanning [start]..[end].
     */
    public fun visibleFraction(
        start: Double,
        end: Double,
    ): Double {
        val length = end - start
        if (length <= 0.0) return 0.0
        val visible = minOf(end, offset + viewportSize) - maxOf(start, offset)
        return (visible / length).coerceIn(0.0, 1.0)
    }
}

/**
 * Nested scroll distribution: a delta is offered to the child
 * first (or parent first for pre-scroll), leftovers propagate.
 */
public object DpNestedScroll {
    /**
     * Distribution result.
     */
    public data class Result(
        public val childConsumed: Double,
        public val parentConsumed: Double,
        public val leftover: Double,
    )

    /**
     * Child-first distribution (post-scroll chaining).
     */
    public fun childFirst(
        delta: Double,
        child: DpScrollAxis,
        parent: DpScrollAxis,
    ): Result {
        val childConsumed = child.scrollBy(delta)
        val remaining = delta - childConsumed
        val parentConsumed = parent.scrollBy(remaining)
        return Result(childConsumed, parentConsumed, remaining - parentConsumed)
    }

    /**
     * Parent-first distribution (pre-scroll, collapsing headers).
     * The parent only pre-consumes when scrolling toward the end
     * or when the child is at its start, matching app-bar behavior.
     */
    public fun parentFirst(
        delta: Double,
        child: DpScrollAxis,
        parent: DpScrollAxis,
    ): Result {
        val parentMayConsume = delta > 0.0 || child.atStart
        val parentConsumed = if (parentMayConsume) parent.scrollBy(delta) else 0.0
        val remaining = delta - parentConsumed
        val childConsumed = child.scrollBy(remaining)
        return Result(childConsumed, parentConsumed, remaining - childConsumed)
    }
}

/**
 * Snap behavior for paged or item-aligned scrolling.
 */
public object DpSnapper {
    /**
     * Nearest snap point to [offset] considering fling velocity:
     * fast flings advance one page in the fling direction.
     */
    public fun snapTarget(
        offset: Double,
        velocity: Double,
        snapPoints: List<Double>,
        velocityThreshold: Double = 400.0,
    ): Double? {
        if (snapPoints.isEmpty()) return null
        val sorted = snapPoints.sorted()
        val nearest = sorted.minByOrNull { kotlin.math.abs(it - offset) } ?: return null
        if (kotlin.math.abs(velocity) < velocityThreshold) return nearest
        val index = sorted.indexOf(nearest)
        val directed =
            if (velocity > 0.0) {
                sorted.getOrElse(index + 1) { nearest }
            } else {
                sorted.getOrElse(index - 1) { nearest }
            }
        return if (velocity > 0.0 && directed <= offset && index + 1 < sorted.size) {
            sorted[index + 1]
        } else if (velocity < 0.0 && directed >= offset && index - 1 >= 0) {
            sorted[index - 1]
        } else {
            directed
        }
    }

    /**
     * Page snap points for [pageCount] pages of [pageSize].
     */
    public fun pagePoints(
        pageCount: Int,
        pageSize: Double,
        gap: Double = 0.0,
    ): List<Double> = (0 until pageCount).map { it * (pageSize + gap) }

    /**
     * Current page index for [offset].
     */
    public fun pageIndex(
        offset: Double,
        pageSize: Double,
        gap: Double = 0.0,
    ): Int {
        val stride = pageSize + gap
        if (stride <= 0.0) return 0
        return kotlin.math
            .round(offset / stride)
            .toInt()
            .coerceAtLeast(0)
    }

    /**
     * Item snap points aligning each item start to the viewport
     * start, clamped to max offset.
     */
    public fun itemPoints(
        itemStarts: List<Double>,
        maxOffset: Double,
    ): List<Double> = itemStarts.map { it.coerceIn(0.0, maxOffset) }.distinct().sorted()
}

/**
 * Scrollbar geometry.
 */
public object DpScrollbar {
    /**
     * Thumb rect along a track: proportional size with a minimum,
     * positioned by scroll fraction.
     */
    public fun thumb(
        trackLength: Double,
        viewportSize: Double,
        contentSize: Double,
        offset: Double,
        minThumb: Double = 24.0,
    ): Pair<Double, Double> {
        if (contentSize <= viewportSize || trackLength <= 0.0) {
            return 0.0 to trackLength
        }
        val thumbLength =
            maxOf(
                minThumb,
                trackLength * viewportSize / contentSize,
            ).coerceAtMost(trackLength)
        val maxOffset = contentSize - viewportSize
        val fraction = if (maxOffset <= 0.0) 0.0 else offset / maxOffset
        val start = (trackLength - thumbLength) * fraction.coerceIn(0.0, 1.0)
        return start to thumbLength
    }

    /**
     * Scroll offset for a thumb dragged to [thumbStart].
     */
    public fun offsetForThumb(
        thumbStart: Double,
        trackLength: Double,
        viewportSize: Double,
        contentSize: Double,
        minThumb: Double = 24.0,
    ): Double {
        val (_, thumbLength) =
            thumb(
                trackLength,
                viewportSize,
                contentSize,
                0.0,
                minThumb,
            )
        val travel = trackLength - thumbLength
        if (travel <= 0.0) return 0.0
        val fraction = (thumbStart / travel).coerceIn(0.0, 1.0)
        return fraction * maxOf(0.0, contentSize - viewportSize)
    }

    /**
     * True when a scrollbar should show at all.
     */
    public fun shouldShow(
        viewportSize: Double,
        contentSize: Double,
    ): Boolean = contentSize > viewportSize
}

/**
 * Pull-to-refresh state machine.
 */
public class DpPullToRefresh(
    public val threshold: Double = 80.0,
) {
    /**
     * Current pull distance (after resistance).
     */
    public var pullDistance: Double = 0.0
        private set

    /**
     * True while a refresh is running.
     */
    public var refreshing: Boolean = false
        private set

    /**
     * Pull progress toward the threshold.
     */
    public val progress: Double
        get() = (pullDistance / threshold).coerceIn(0.0, 1.0)

    /**
     * True when release would trigger refresh.
     */
    public val armed: Boolean get() = pullDistance >= threshold && !refreshing

    /**
     * Feeds raw overscroll; resistance is applied internally.
     */
    public fun onPull(
        rawOverscroll: Double,
        viewportHeight: Double,
    ) {
        if (refreshing) return
        pullDistance =
            DpRubberBand
                .apply(
                    maxOf(0.0, rawOverscroll),
                    viewportHeight,
                ).coerceAtMost(threshold * 1.5)
    }

    /**
     * Release: starts refreshing when armed. Returns whether a
     * refresh was triggered.
     */
    public fun onRelease(): Boolean {
        val triggered = armed
        if (triggered) {
            refreshing = true
            pullDistance = threshold
        } else {
            pullDistance = 0.0
        }
        return triggered
    }

    /**
     * Completes the refresh and resets.
     */
    public fun complete() {
        refreshing = false
        pullDistance = 0.0
    }
}

/**
 * Virtualized list windowing: which items to compose for a scroll
 * offset, with variable item sizes via prefix sums and binary
 * search, plus overscan.
 */
public class DpVirtualList(
    itemSizes: List<Double>,
    public val gap: Double = 0.0,
) {
    private val sizes: List<Double> = itemSizes
    private val prefix: DoubleArray = DoubleArray(itemSizes.size + 1)

    init {
        for (i in itemSizes.indices) {
            prefix[i + 1] = prefix[i] + itemSizes[i] + gap
        }
    }

    /**
     * Total content size including gaps.
     */
    public val totalSize: Double
        get() = if (sizes.isEmpty()) 0.0 else prefix[sizes.size] - gap

    /**
     * Item count.
     */
    public val itemCount: Int get() = sizes.size

    /**
     * Start offset of item [index].
     */
    public fun itemStart(index: Int): Double = if (index in sizes.indices) prefix[index] else totalSize

    /**
     * Size of item [index].
     */
    public fun itemSize(index: Int): Double = sizes.getOrElse(index) { 0.0 }

    /**
     * Index of the item containing [offset] (binary search).
     */
    public fun indexAt(offset: Double): Int {
        if (sizes.isEmpty()) return -1
        var low = 0
        var high = sizes.size - 1
        var result = sizes.size - 1
        while (low <= high) {
            val mid = (low + high) / 2
            if (prefix[mid + 1] - gap > offset) {
                result = mid
                high = mid - 1
            } else {
                low = mid + 1
            }
        }
        return result.coerceIn(0, sizes.size - 1)
    }

    /**
     * Visible window for [offset] and [viewportSize], expanded by
     * [overscan] items on each side.
     */
    public fun window(
        offset: Double,
        viewportSize: Double,
        overscan: Int = 2,
    ): IntRange {
        if (sizes.isEmpty()) return IntRange.EMPTY
        val first = indexAt(offset)
        val last = indexAt(offset + viewportSize)
        val start = maxOf(0, first - overscan)
        val end = minOf(sizes.size - 1, last + overscan)
        return start..end
    }

    /**
     * Offset that scrolls item [index] to the viewport start,
     * clamped to the scrollable range.
     */
    public fun offsetForIndex(
        index: Int,
        viewportSize: Double,
    ): Double {
        val maxOffset = maxOf(0.0, totalSize - viewportSize)
        return itemStart(index).coerceIn(0.0, maxOffset)
    }

    /**
     * First fully visible index at [offset], or -1.
     */
    public fun firstFullyVisible(
        offset: Double,
        viewportSize: Double,
    ): Int {
        for (index in sizes.indices) {
            val start = prefix[index]
            val end = start + sizes[index]
            if (start >= offset && end <= offset + viewportSize) return index
        }
        return -1
    }

    /**
     * Last fully visible index at [offset], or -1.
     */
    public fun lastFullyVisible(
        offset: Double,
        viewportSize: Double,
    ): Int {
        var result = -1
        for (index in sizes.indices) {
            val start = prefix[index]
            val end = start + sizes[index]
            if (start >= offset && end <= offset + viewportSize) result = index
        }
        return result
    }
}

/**
 * Sticky header computation for sectioned lists.
 */
public object DpStickyHeaders {
    /**
     * One section: header height and total section height.
     */
    public data class Section(
        public val id: String,
        public val headerHeight: Double,
        public val height: Double,
    )

    /**
     * Which header is stuck at [offset] and how far it is pushed
     * up by the incoming next header.
     */
    public fun stuckAt(
        sections: List<Section>,
        offset: Double,
    ): Pair<String, Double>? {
        var cursor = 0.0
        var stuck: Pair<String, Double>? = null
        for (section in sections) {
            val sectionEnd = cursor + section.height
            if (offset >= cursor && offset < sectionEnd) {
                val push =
                    minOf(
                        0.0,
                        sectionEnd - section.headerHeight - offset,
                    )
                stuck = section.id to push
            }
            cursor = sectionEnd
        }
        return stuck
    }

    /**
     * Section index containing [offset].
     */
    public fun sectionAt(
        sections: List<Section>,
        offset: Double,
    ): Int {
        var cursor = 0.0
        sections.forEachIndexed { index, section ->
            if (offset < cursor + section.height) return index
            cursor += section.height
        }
        return sections.size - 1
    }
}
