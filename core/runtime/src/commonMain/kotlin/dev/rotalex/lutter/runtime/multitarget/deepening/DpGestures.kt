package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtAxis
import dev.rotalex.lutter.runtime.multitarget.MtOffset

/**
 * Velocity estimation from pointer samples using least-squares
 * linear regression over a sliding window, the same approach as
 * platform velocity trackers. Robust to jittery timestamps.
 */
public class DpVelocityTracker(
    public val windowMs: Long = 100L,
    public val maxSamples: Int = 20,
) {
    private val samples = mutableListOf<DpPointerSample>()

    /**
     * Adds a sample, pruning outside the window.
     */
    public fun add(sample: DpPointerSample) {
        samples += sample
        val cutoff = sample.timestampMs - windowMs
        samples.removeAll { it.timestampMs < cutoff }
        while (samples.size > maxSamples) samples.removeAt(0)
    }

    /**
     * Estimated velocity in units per second at the latest sample.
     */
    public fun velocity(): MtOffset {
        if (samples.size < 2) return MtOffset.Zero
        val origin = samples.last().timestampMs
        var sumT = 0.0
        var sumT2 = 0.0
        var sumX = 0.0
        var sumY = 0.0
        var sumTX = 0.0
        var sumTY = 0.0
        for (sample in samples) {
            val t = (sample.timestampMs - origin) / 1000.0
            sumT += t
            sumT2 += t * t
            sumX += sample.position.x
            sumY += sample.position.y
            sumTX += t * sample.position.x
            sumTY += t * sample.position.y
        }
        val n = samples.size.toDouble()
        val denominator = n * sumT2 - sumT * sumT
        if (kotlin.math.abs(denominator) < 1.0e-12) return MtOffset.Zero
        val vx = (n * sumTX - sumT * sumX) / denominator
        val vy = (n * sumTY - sumT * sumY) / denominator
        return MtOffset(vx, vy)
    }

    /**
     * Speed magnitude in units per second.
     */
    public fun speed(): Double {
        val v = velocity()
        return kotlin.math.sqrt(v.x * v.x + v.y * v.y)
    }

    /**
     * Clears all samples.
     */
    public fun clear() {
        samples.clear()
    }

    /**
     * Sample count currently in the window.
     */
    public val sampleCount: Int get() = samples.size
}

/**
 * Drag/pan recognizer with touch slop, optional axis locking and
 * velocity reporting for fling handoff.
 */
public class DpDragRecognizer(
    public val slop: Double = 18.0,
    public val axisLock: MtAxis? = null,
    public val lockRatio: Double = 1.5,
) : DpGestureRecognizer("drag") {
    private var downSample: DpPointerSample? = null
    private var lastPosition: MtOffset = MtOffset.Zero
    private val tracker = DpVelocityTracker()
    private var lockedAxis: MtAxis? = null

    /**
     * Total translation since the gesture began.
     */
    public var translation: MtOffset = MtOffset.Zero
        private set

    /**
     * Translation since the previous sample.
     */
    public var delta: MtOffset = MtOffset.Zero
        private set

    /**
     * Current velocity in units per second.
     */
    public var velocity: MtOffset = MtOffset.Zero
        private set

    /**
     * Axis the drag locked to, when locking is enabled.
     */
    public val activeAxis: MtAxis? get() = lockedAxis

    override fun onSample(sample: DpPointerSample) {
        when (sample.phase) {
            DpPointerPhase.Down -> {
                downSample = sample
                lastPosition = sample.position
                translation = MtOffset.Zero
                delta = MtOffset.Zero
                velocity = MtOffset.Zero
                lockedAxis = null
                tracker.clear()
                tracker.add(sample)
                if (isTerminal) state = DpGestureState.Possible
            }

            DpPointerPhase.Move -> {
                val down = downSample ?: return
                tracker.add(sample)
                velocity = tracker.velocity()
                val total = sample.position - down.position
                if (state == DpGestureState.Possible) {
                    val distance = kotlin.math.sqrt(total.x * total.x + total.y * total.y)
                    if (distance < slop) return
                    if (axisLock != null) {
                        val main =
                            if (axisLock == MtAxis.Horizontal) {
                                kotlin.math.abs(total.x)
                            } else {
                                kotlin.math.abs(total.y)
                            }
                        val cross =
                            if (axisLock == MtAxis.Horizontal) {
                                kotlin.math.abs(total.y)
                            } else {
                                kotlin.math.abs(total.x)
                            }
                        if (cross > main * lockRatio) {
                            transition(DpGestureState.Failed)
                            downSample = null
                            return
                        }
                        lockedAxis = axisLock
                    }
                    transition(DpGestureState.Began)
                } else {
                    transition(DpGestureState.Changed)
                }
                var step = sample.position - lastPosition
                if (lockedAxis == MtAxis.Horizontal) step = MtOffset(step.x, 0.0)
                if (lockedAxis == MtAxis.Vertical) step = MtOffset(0.0, step.y)
                delta = step
                translation =
                    if (lockedAxis == MtAxis.Horizontal) {
                        MtOffset(total.x, 0.0)
                    } else if (lockedAxis == MtAxis.Vertical) {
                        MtOffset(0.0, total.y)
                    } else {
                        total
                    }
                lastPosition = sample.position
            }

            DpPointerPhase.Up -> {
                tracker.add(sample)
                velocity = tracker.velocity()
                downSample = null
                if (state == DpGestureState.Began || state == DpGestureState.Changed) {
                    transition(DpGestureState.Ended)
                } else {
                    transition(DpGestureState.Failed)
                }
            }

            DpPointerPhase.Cancel -> {
                downSample = null
                transition(DpGestureState.Cancelled)
            }
        }
    }

    override fun reset() {
        super.reset()
        downSample = null
        translation = MtOffset.Zero
        delta = MtOffset.Zero
        velocity = MtOffset.Zero
        lockedAxis = null
        tracker.clear()
    }
}

/**
 * Swipe direction classification.
 */
public enum class DpSwipeDirection {
    Left,
    Right,
    Up,
    Down,
}

/**
 * Swipe recognizer: fast drag ending with velocity and distance
 * thresholds, classified to a cardinal direction.
 */
public class DpSwipeRecognizer(
    public val minDistance: Double = 60.0,
    public val minVelocity: Double = 300.0,
    public val maxDurationMs: Long = 500L,
) : DpGestureRecognizer("swipe") {
    private val drag = DpDragRecognizer(slop = 8.0)
    private var downTimestamp = 0L

    /**
     * Classified direction after a successful swipe.
     */
    public var direction: DpSwipeDirection? = null
        private set

    /**
     * Final velocity of the swipe.
     */
    public var velocity: MtOffset = MtOffset.Zero
        private set

    override fun onSample(sample: DpPointerSample) {
        if (sample.phase == DpPointerPhase.Down) {
            downTimestamp = sample.timestampMs
            direction = null
            if (isTerminal) state = DpGestureState.Possible
        }
        drag.onSample(sample)
        when (sample.phase) {
            DpPointerPhase.Move -> {
                if (drag.state == DpGestureState.Began) transition(DpGestureState.Began)
                if (drag.state == DpGestureState.Changed) transition(DpGestureState.Changed)
            }

            DpPointerPhase.Up -> {
                velocity = drag.velocity
                val translation = drag.translation
                val distance =
                    kotlin.math.sqrt(
                        translation.x * translation.x + translation.y * translation.y,
                    )
                val speed = kotlin.math.sqrt(velocity.x * velocity.x + velocity.y * velocity.y)
                val duration = sample.timestampMs - downTimestamp
                if (distance >= minDistance &&
                    speed >= minVelocity &&
                    duration <= maxDurationMs
                ) {
                    direction = classify(translation)
                    transition(DpGestureState.Ended)
                } else {
                    transition(DpGestureState.Failed)
                }
            }

            DpPointerPhase.Cancel -> {
                transition(DpGestureState.Cancelled)
            }

            DpPointerPhase.Down -> {
                Unit
            }
        }
    }

    /**
     * Cardinal direction of a translation vector.
     */
    public fun classify(translation: MtOffset): DpSwipeDirection =
        if (kotlin.math.abs(translation.x) >= kotlin.math.abs(translation.y)) {
            if (translation.x >= 0.0) DpSwipeDirection.Right else DpSwipeDirection.Left
        } else {
            if (translation.y >= 0.0) DpSwipeDirection.Down else DpSwipeDirection.Up
        }

    override fun reset() {
        super.reset()
        drag.reset()
        direction = null
        velocity = MtOffset.Zero
    }
}

/**
 * Pinch and rotate recognizer over two pointers: scale factor,
 * rotation delta, centroid movement, with cumulative transforms.
 */
public class DpPinchRecognizer(
    public val minSpanChange: Double = 4.0,
) : DpGestureRecognizer("pinch") {
    private val pointers = mutableMapOf<Int, MtOffset>()
    private var initialSpan = 0.0
    private var initialAngle = 0.0
    private var lastSpan = 0.0
    private var lastAngle = 0.0
    private var lastCentroid = MtOffset.Zero

    /**
     * Cumulative scale since the gesture began.
     */
    public var scale: Double = 1.0
        private set

    /**
     * Scale change since the previous sample.
     */
    public var scaleDelta: Double = 1.0
        private set

    /**
     * Cumulative rotation in radians since the gesture began.
     */
    public var rotation: Double = 0.0
        private set

    /**
     * Rotation change since the previous sample, in radians.
     */
    public var rotationDelta: Double = 0.0
        private set

    /**
     * Current centroid of the two pointers.
     */
    public var centroid: MtOffset = MtOffset.Zero
        private set

    /**
     * Centroid movement since the previous sample.
     */
    public var centroidDelta: MtOffset = MtOffset.Zero
        private set

    override fun onSample(sample: DpPointerSample) {
        when (sample.phase) {
            DpPointerPhase.Down -> {
                pointers[sample.pointerId] = sample.position
                if (pointers.size == 2) {
                    val points = pointers.values.toList()
                    initialSpan = points[0].distanceTo(points[1])
                    lastSpan = initialSpan
                    initialAngle = angleBetween(points[0], points[1])
                    lastAngle = initialAngle
                    centroid = midpoint(points[0], points[1])
                    lastCentroid = centroid
                    scale = 1.0
                    rotation = 0.0
                    if (isTerminal) state = DpGestureState.Possible
                } else if (pointers.size > 2) {
                    transition(DpGestureState.Failed)
                }
            }

            DpPointerPhase.Move -> {
                if (sample.pointerId !in pointers) return
                pointers[sample.pointerId] = sample.position
                if (pointers.size != 2) return
                val points = pointers.values.toList()
                val span = points[0].distanceTo(points[1])
                val angle = angleBetween(points[0], points[1])
                centroid = midpoint(points[0], points[1])
                centroidDelta = centroid - lastCentroid
                lastCentroid = centroid
                if (state == DpGestureState.Possible) {
                    if (kotlin.math.abs(span - initialSpan) < minSpanChange &&
                        kotlin.math.abs(DpMath.angleDelta(initialAngle, angle)) < 0.02
                    ) {
                        return
                    }
                    transition(DpGestureState.Began)
                } else {
                    transition(DpGestureState.Changed)
                }
                scaleDelta = if (lastSpan > 0.0) span / lastSpan else 1.0
                scale = if (initialSpan > 0.0) span / initialSpan else 1.0
                rotationDelta = DpMath.angleDelta(lastAngle, angle)
                rotation = DpMath.angleDelta(initialAngle, angle)
                lastSpan = span
                lastAngle = angle
            }

            DpPointerPhase.Up -> {
                pointers.remove(sample.pointerId)
                if (pointers.size < 2 &&
                    (state == DpGestureState.Began || state == DpGestureState.Changed)
                ) {
                    transition(DpGestureState.Ended)
                } else if (pointers.isEmpty() && state == DpGestureState.Possible) {
                    transition(DpGestureState.Failed)
                }
            }

            DpPointerPhase.Cancel -> {
                pointers.clear()
                transition(DpGestureState.Cancelled)
            }
        }
    }

    private fun angleBetween(
        first: MtOffset,
        second: MtOffset,
    ): Double = kotlin.math.atan2(second.y - first.y, second.x - first.x)

    private fun midpoint(
        first: MtOffset,
        second: MtOffset,
    ): MtOffset = MtOffset((first.x + second.x) / 2.0, (first.y + second.y) / 2.0)

    override fun reset() {
        super.reset()
        pointers.clear()
        scale = 1.0
        scaleDelta = 1.0
        rotation = 0.0
        rotationDelta = 0.0
        centroidDelta = MtOffset.Zero
    }
}

/**
 * Gesture arena: recognizers compete for a pointer sequence. The
 * first to reach Began/Ended wins unless simultaneous recognition
 * is allowed for the pair; losers are cancelled. When every
 * recognizer fails, the arena reports no winner.
 */
public class DpGestureArena {
    private val recognizers = mutableListOf<DpGestureRecognizer>()
    private val simultaneous = mutableSetOf<Set<String>>()

    /**
     * Winning recognizer name, once decided.
     */
    public var winner: String? = null
        private set

    /**
     * Registers a recognizer in priority order.
     */
    public fun add(recognizer: DpGestureRecognizer) {
        recognizers += recognizer
    }

    /**
     * Allows two recognizers to win together.
     */
    public fun allowSimultaneous(
        first: String,
        second: String,
    ) {
        simultaneous += setOf(first, second)
    }

    /**
     * Feeds a sample to every recognizer still in contention and
     * resolves wins.
     */
    public fun onSample(sample: DpPointerSample) {
        for (recognizer in recognizers) {
            if (recognizer.state == DpGestureState.Cancelled) continue
            if (winner != null &&
                recognizer.name != winner &&
                !canCoexist(winner!!, recognizer.name)
            ) {
                continue
            }
            recognizer.onSample(sample)
        }
        resolve()
    }

    /**
     * Advances timers on all recognizers.
     */
    public fun onTick(timestampMs: Long) {
        for (recognizer in recognizers) recognizer.onTick(timestampMs)
        resolve()
    }

    private fun canCoexist(
        first: String,
        second: String,
    ): Boolean = setOf(first, second) in simultaneous

    private fun resolve() {
        if (winner != null) return
        val claimed =
            recognizers.firstOrNull {
                it.state == DpGestureState.Began ||
                    it.state == DpGestureState.Changed ||
                    it.state == DpGestureState.Ended
            }
        if (claimed != null) {
            winner = claimed.name
            for (recognizer in recognizers) {
                if (recognizer.name != winner &&
                    !canCoexist(winner!!, recognizer.name) &&
                    !recognizer.isTerminal
                ) {
                    recognizer.onSample(
                        DpPointerSample(-1, MtOffset.Zero, 0L, DpPointerPhase.Cancel),
                    )
                }
            }
        }
    }

    /**
     * True when every recognizer failed or cancelled.
     */
    public val allFailed: Boolean
        get() =
            recognizers.all {
                it.state == DpGestureState.Failed || it.state == DpGestureState.Cancelled
            }

    /**
     * Resets the arena and its recognizers for the next sequence.
     */
    public fun reset() {
        winner = null
        for (recognizer in recognizers) recognizer.reset()
    }

    /**
     * Recognizer by name.
     */
    public fun byName(name: String): DpGestureRecognizer? = recognizers.firstOrNull { it.name == name }
}

/**
 * Fling physics: exponential friction decay with analytic position
 * and velocity, plus boundary bounce and rest detection. The model
 * is closed-form so any frame time can be sampled directly.
 */
public class DpFlingPhysics(
    public val friction: Double = 2.2,
    public val minVelocity: Double = 12.0,
) {
    /**
     * Velocity at [elapsedSeconds] from [initialVelocity].
     */
    public fun velocityAt(
        initialVelocity: Double,
        elapsedSeconds: Double,
    ): Double = initialVelocity * kotlin.math.exp(-friction * elapsedSeconds)

    /**
     * Distance travelled by [elapsedSeconds].
     */
    public fun distanceAt(
        initialVelocity: Double,
        elapsedSeconds: Double,
    ): Double = initialVelocity / friction * (1.0 - kotlin.math.exp(-friction * elapsedSeconds))

    /**
     * Total distance until rest.
     */
    public fun totalDistance(initialVelocity: Double): Double = initialVelocity / friction

    /**
     * Time until velocity drops to [minVelocity].
     */
    public fun duration(initialVelocity: Double): Double {
        val speed = kotlin.math.abs(initialVelocity)
        if (speed <= minVelocity) return 0.0
        return kotlin.math.ln(speed / minVelocity) / friction
    }

    /**
     * True when the fling has effectively stopped.
     */
    public fun isResting(
        initialVelocity: Double,
        elapsedSeconds: Double,
    ): Boolean = kotlin.math.abs(velocityAt(initialVelocity, elapsedSeconds)) <= minVelocity

    /**
     * Position of a fling starting at [start] clamped to [bounds];
     * when the trajectory would cross a bound, the position sticks
     * there and [FlingSample.hitBound] reports which side.
     */
    public fun sample(
        start: Double,
        initialVelocity: Double,
        elapsedSeconds: Double,
        bounds: DpRange,
    ): FlingSample {
        val raw = start + distanceAt(initialVelocity, elapsedSeconds)
        val clamped = bounds.clamp(raw)
        return FlingSample(
            position = clamped,
            velocity = if (clamped != raw) 0.0 else velocityAt(initialVelocity, elapsedSeconds),
            hitBound =
                when {
                    raw < bounds.low -> -1
                    raw > bounds.high -> 1
                    else -> 0
                },
            resting = isResting(initialVelocity, elapsedSeconds) || clamped != raw,
        )
    }

    /**
     * One sampled fling state.
     */
    public data class FlingSample(
        public val position: Double,
        public val velocity: Double,
        public val hitBound: Int,
        public val resting: Boolean,
    )

    /**
     * Velocity needed to travel [distance] before resting.
     */
    public fun velocityForDistance(distance: Double): Double = distance * friction

    /**
     * Nearest snap point the fling will settle near, given snap
     * targets and the predicted rest position.
     */
    public fun snapTarget(
        start: Double,
        initialVelocity: Double,
        snapPoints: List<Double>,
    ): Double? {
        if (snapPoints.isEmpty()) return null
        val rest = start + totalDistance(initialVelocity)
        return snapPoints.minByOrNull { kotlin.math.abs(it - rest) }
    }
}

/**
 * Rubber-band overscroll transform: resistance grows with distance
 * past the edge, approaching an asymptote.
 */
public object DpRubberBand {
    /**
     * Applies rubber-band resistance to [overscroll] within a
     * viewport of [dimension]. [coefficient] tunes stiffness.
     */
    public fun apply(
        overscroll: Double,
        dimension: Double,
        coefficient: Double = 0.55,
    ): Double {
        if (dimension <= 0.0) return 0.0
        val sign = if (overscroll < 0.0) -1.0 else 1.0
        val distance = kotlin.math.abs(overscroll)
        val resisted = (1.0 - 1.0 / (distance * coefficient / dimension + 1.0)) * dimension
        return sign * resisted
    }

    /**
     * Inverse: raw overscroll for a resisted value.
     */
    public fun invert(
        resisted: Double,
        dimension: Double,
        coefficient: Double = 0.55,
    ): Double {
        if (dimension <= 0.0) return 0.0
        val sign = if (resisted < 0.0) -1.0 else 1.0
        val value = kotlin.math.abs(resisted).coerceAtMost(dimension * 0.999)
        val ratio = value / dimension
        return sign * dimension * ratio / (coefficient * (1.0 - ratio))
    }
}
