package dev.rotalex.lutter.runtime.multitarget

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Scroll physics and lazy windowing: offset state with
 * clamping, fling friction, overscroll resistance, snap points,
 * scrollbar geometry and visible-range computation for lists and
 * grids. All simulation steps are explicit and deterministic.
 *
 * Scroll position for one axis. Offset is clamped to the
 * content unless overscroll is being simulated.
 */
public class MtScrollState(
    public var viewportSize: Double = 0.0,
    public var contentSize: Double = 0.0,
    initialOffset: Double = 0.0,
) {
    /**
     * Current scroll offset, zero at the start.
     */
    public var offset: Double = initialOffset
        private set

    /**
     * Maximum offset that still shows content end.
     */
    public val maxOffset: Double get() = max(0.0, contentSize - viewportSize)

    /**
     * True when content exceeds the viewport.
     */
    public val canScroll: Boolean get() = maxOffset > 0.0

    /**
     * True when scrolled to the very start.
     */
    public val atStart: Boolean get() = offset <= 0.0

    /**
     * True when scrolled to the very end.
     */
    public val atEnd: Boolean get() = offset >= maxOffset

    /**
     * Progress through the scrollable range, zero to one.
     */
    public val fraction: Double
        get() = if (maxOffset == 0.0) 0.0 else (offset / maxOffset).coerceIn(0.0, 1.0)

    /**
     * Scrolls by [delta], clamped. Returns the amount
     *     actually consumed, which nested scrolling uses to decide
     *     whether the parent should take the rest.
     */
    public fun scrollBy(delta: Double): Double {
        val target = (offset + delta).coerceIn(0.0, maxOffset)
        val consumed = target - offset
        offset = target
        return consumed
    }

    /**
     * Jumps to an offset, clamped.
     */
    public fun scrollTo(value: Double) {
        offset = value.coerceIn(0.0, maxOffset)
    }

    /**
     * Scrolls so [fraction] of the range is covered.
     */
    public fun scrollToFraction(fraction: Double) {
        scrollTo(maxOffset * fraction.coerceIn(0.0, 1.0))
    }

    /**
     * Updates viewport and content sizes after layout,
     *     keeping the offset valid.
     */
    public fun updateSizes(
        viewport: Double,
        content: Double,
    ) {
        viewportSize = viewport
        contentSize = content
        offset = offset.coerceIn(0.0, maxOffset)
    }

    /**
     * Overscroll amount when dragging past an edge with
     *     rubber-band resistance: movement shrinks as it grows.
     */
    public fun overscrollFor(dragDelta: Double): Double {
        val beyond =
            when {
                offset + dragDelta < 0.0 -> offset + dragDelta
                offset + dragDelta > maxOffset -> offset + dragDelta - maxOffset
                else -> return 0.0
            }
        val resistance = 0.55
        return beyond * resistance / (1.0 + abs(beyond) / max(1.0, viewportSize))
    }
}

/**
 * Fling simulation with exponential friction. Advance in
 * frame steps; velocity decays until it falls below the stop
 * threshold or the offset hits an edge.
 */
public class MtFling(
    public val state: MtScrollState,
    initialVelocity: Double,
    public val friction: Double = 2.2,
) {
    /**
     * Current velocity in units per second.
     */
    public var velocity: Double = initialVelocity
        private set

    /**
     * True while the fling still moves.
     */
    public val isActive: Boolean get() = abs(velocity) > 12.0

    /**
     * Advances by [dtMs]. Returns false when the fling ended,
     *     including hitting an edge.
     */
    public fun advance(dtMs: Long): Boolean {
        if (!isActive) return false
        val dt = dtMs / 1000.0
        val delta = velocity * dt
        val consumed = state.scrollBy(delta)
        if (abs(consumed) < abs(delta) - 0.001) {
            velocity = 0.0
            return false
        }
        velocity *= kotlin.math.exp(-friction * dt)
        return isActive
    }

    /**
     * Predicted resting offset if friction ran to completion,
     *     ignoring edges. Used for snap decisions.
     */
    public fun predictedRestOffset(): Double = state.offset + velocity / friction

    public companion object {
        /**
         * Minimum release velocity that starts a fling.
         */
        public const val MIN_FLING_VELOCITY: Double = 120.0
    }
}

/**
 * Snap behavior for paged or item-aligned scrolling: given
 * the current offset and velocity, pick the resting snap point.
 */
public object MtSnap {
    /**
     * Nearest snap point to [offset].
     */
    public fun nearest(
        offset: Double,
        snapPoints: List<Double>,
    ): Double = snapPoints.minByOrNull { abs(it - offset) } ?: offset

    /**
     * Snap point after a fling: project the resting offset,
     *     then take the nearest point, biased by fling direction.
     */
    public fun afterFling(
        offset: Double,
        velocity: Double,
        snapPoints: List<Double>,
        friction: Double = 2.2,
    ): Double {
        if (snapPoints.isEmpty()) return offset
        val projected = offset + velocity / friction
        return nearest(projected, snapPoints)
    }

    /**
     * Page snap points for a viewport of [pageSize].
     */
    public fun pagePoints(
        contentSize: Double,
        pageSize: Double,
    ): List<Double> {
        if (pageSize <= 0.0) return listOf(0.0)
        val maxOffset = max(0.0, contentSize - pageSize)
        val points = mutableListOf<Double>()
        var point = 0.0
        while (point < maxOffset) {
            points += point
            point += pageSize
        }
        points += maxOffset
        return points.distinct()
    }

    /**
     * Item snap points for uniform items of [itemExtent].
     */
    public fun itemPoints(
        itemCount: Int,
        itemExtent: Double,
        gap: Double = 0.0,
    ): List<Double> = (0 until itemCount).map { it * (itemExtent + gap) }
}

/**
 * Scrollbar thumb geometry for one axis.
 */
public data class MtScrollbarThumb(
    public val start: Double,
    public val length: Double,
    public val visible: Boolean,
)

/**
 * Computes scrollbar thumbs from scroll state.
 */
public object MtScrollbar {
    /**
     * Thumb start and length along a track of [trackLength],
     *     with a minimum thumb size.
     */
    public fun thumb(
        state: MtScrollState,
        trackLength: Double,
        minThumb: Double = 24.0,
    ): MtScrollbarThumb {
        if (!state.canScroll || trackLength <= 0.0 || state.contentSize <= 0.0) {
            return MtScrollbarThumb(0.0, trackLength, visible = false)
        }
        val length =
            max(minThumb, trackLength * state.viewportSize / state.contentSize)
                .coerceAtMost(trackLength)
        val travel = trackLength - length
        val start = travel * state.fraction
        return MtScrollbarThumb(start, length, visible = true)
    }

    /**
     * Offset implied by dragging the thumb to [thumbStart].
     */
    public fun offsetForThumbStart(
        state: MtScrollState,
        trackLength: Double,
        thumbStart: Double,
        minThumb: Double = 24.0,
    ): Double {
        val thumb = thumb(state, trackLength, minThumb)
        val travel = trackLength - thumb.length
        if (travel <= 0.0) return 0.0
        return state.maxOffset * (thumbStart / travel).coerceIn(0.0, 1.0)
    }
}

/**
 * Visible index range for lazy lists and grids, including
 * prefetch margin. Hosts compose only these items.
 */
public data class MtVisibleRange(
    public val firstIndex: Int,
    public val lastIndex: Int,
    public val firstItemOffset: Double,
) {
    /**
     * Number of indices in the range.
     */
    public val count: Int get() = max(0, lastIndex - firstIndex + 1)

    /**
     * True when the range is empty.
     */
    public val isEmpty: Boolean get() = count == 0

    /**
     * Indices as a range for iteration.
     */
    public fun indices(): IntRange = firstIndex..lastIndex
}

/**
 * Windowing math for uniform and variable item extents.
 */
public object MtLazyWindow {
    /**
     * Visible range for uniform items. [prefetch] extra items
     *     are included on both sides.
     */
    public fun uniform(
        itemCount: Int,
        itemExtent: Double,
        gap: Double,
        offset: Double,
        viewportSize: Double,
        prefetch: Int = 2,
    ): MtVisibleRange {
        if (itemCount == 0 || itemExtent + gap <= 0.0) {
            return MtVisibleRange(0, -1, 0.0)
        }
        val stride = itemExtent + gap
        val first = (offset / stride).toInt().coerceIn(0, itemCount - 1)
        val last = ((offset + viewportSize) / stride).toInt().coerceIn(first, itemCount - 1)
        return MtVisibleRange(
            firstIndex = max(0, first - prefetch),
            lastIndex = min(itemCount - 1, last + prefetch),
            firstItemOffset = first * stride - offset,
        )
    }

    /**
     * Visible range for variable extents, using prefix sums
     *     and binary search.
     */
    public fun variable(
        extents: List<Double>,
        gap: Double,
        offset: Double,
        viewportSize: Double,
        prefetch: Int = 2,
    ): MtVisibleRange {
        if (extents.isEmpty()) return MtVisibleRange(0, -1, 0.0)
        val starts = DoubleArray(extents.size)
        var cursor = 0.0
        for (i in extents.indices) {
            starts[i] = cursor
            cursor += extents[i] + gap
        }
        var first = extents.size - 1
        for (i in extents.indices) {
            if (starts[i] + extents[i] > offset) {
                first = i
                break
            }
        }
        var last = first
        for (i in first until extents.size) {
            if (starts[i] < offset + viewportSize) last = i else break
        }
        return MtVisibleRange(
            firstIndex = max(0, first - prefetch),
            lastIndex = min(extents.size - 1, last + prefetch),
            firstItemOffset = starts[first] - offset,
        )
    }

    /**
     * Total content extent for uniform items.
     */
    public fun uniformContentSize(
        itemCount: Int,
        itemExtent: Double,
        gap: Double,
    ): Double = if (itemCount == 0) 0.0 else itemCount * itemExtent + (itemCount - 1) * gap

    /**
     * Total content extent for variable items.
     */
    public fun variableContentSize(
        extents: List<Double>,
        gap: Double,
    ): Double = if (extents.isEmpty()) 0.0 else extents.sum() + (extents.size - 1) * gap

    /**
     * Offset that brings [index] into view with the least
     *     scrolling, aligning to start, center or end.
     */
    public fun offsetToReveal(
        index: Int,
        itemExtent: Double,
        gap: Double,
        currentOffset: Double,
        viewportSize: Double,
        alignment: String = "start",
    ): Double {
        val itemStart = index * (itemExtent + gap)
        val itemEnd = itemStart + itemExtent
        return when (alignment) {
            "center" -> {
                itemStart - (viewportSize - itemExtent) / 2.0
            }

            "end" -> {
                itemEnd - viewportSize
            }

            "nearest" -> {
                when {
                    itemStart < currentOffset -> itemStart
                    itemEnd > currentOffset + viewportSize -> itemEnd - viewportSize
                    else -> currentOffset
                }
            }

            else -> {
                itemStart
            }
        }.coerceAtLeast(0.0)
    }
}

/**
 * Nested scroll consumption: the child takes what it can,
 * the parent takes the rest, in the order platforms use for
 * collapsing headers and inner lists.
 */
public class MtNestedScroll(
    public val child: MtScrollState,
    public val parent: MtScrollState,
    public val parentFirstWhenExpanding: Boolean = true,
) {
    /**
     * Distributes [delta] between child and parent. Positive
     *     delta scrolls content up. Returns the unconsumed remainder.
     */
    public fun consume(delta: Double): Double {
        var remaining = delta
        if (delta > 0.0) {
            remaining -= child.scrollBy(remaining)
            remaining -= parent.scrollBy(remaining)
        } else if (parentFirstWhenExpanding) {
            remaining -= parent.scrollBy(remaining)
            remaining -= child.scrollBy(remaining)
        } else {
            remaining -= child.scrollBy(remaining)
            remaining -= parent.scrollBy(remaining)
        }
        return remaining
    }
}

/**
 * Pull-to-refresh state machine driven by overscroll amount
 * and release events.
 */
public class MtPullToRefresh(
    public val threshold: Double = 72.0,
) {
    /**
     * Current pull amount in units.
     */
    public var pullAmount: Double = 0.0
        private set

    /**
     * True while a refresh is running.
     */
    public var refreshing: Boolean = false
        private set

    /**
     * Progress towards the trigger threshold, zero to one.
     */
    public val progress: Double
        get() = (pullAmount / threshold).coerceIn(0.0, 1.0)

    /**
     * Feeds overscroll drag; returns true when armed.
     */
    public fun onPull(amount: Double): Boolean {
        if (refreshing) return false
        pullAmount = max(0.0, amount)
        return pullAmount >= threshold
    }

    /**
     * Release: starts refreshing when past threshold.
     *     Returns true when a refresh began.
     */
    public fun onRelease(): Boolean {
        val shouldRefresh = pullAmount >= threshold && !refreshing
        pullAmount = 0.0
        if (shouldRefresh) refreshing = true
        return shouldRefresh
    }

    /**
     * Marks the refresh finished.
     */
    public fun finish() {
        refreshing = false
        pullAmount = 0.0
    }
}
