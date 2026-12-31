package dev.rotalex.lutter.runtime.multitarget.deepening
import kotlin.math.pow

/**
 * Numeric helpers shared by the deepening runtime. Every function is
 * pure and total: non-finite inputs are sanitized at the boundary so
 * layout, gesture and animation math never propagates NaN silently.
 */
public object DpMath {
    /**
     * Returns [value] when finite, otherwise [fallback].
     */
    public fun finiteOr(
        value: Double,
        fallback: Double,
    ): Double = if (value.isFinite()) value else fallback

    /**
     * Clamps [value] into the closed range, tolerating swapped bounds.
     */
    public fun clamp(
        value: Double,
        low: Double,
        high: Double,
    ): Double {
        val lo = minOf(low, high)
        val hi = maxOf(low, high)
        return finiteOr(value, lo).coerceIn(lo, hi)
    }

    /**
     * Clamps [value] into the unit interval.
     */
    public fun clamp01(value: Double): Double = clamp(value, 0.0, 1.0)

    /**
     * Linear interpolation; [fraction] is not clamped.
     */
    public fun lerp(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double = from + (to - from) * fraction

    /**
     * Inverse of [lerp]: fraction at which [value] sits between bounds.
     */
    public fun inverseLerp(
        from: Double,
        to: Double,
        value: Double,
    ): Double {
        val span = to - from
        return if (span == 0.0) 0.0 else (value - from) / span
    }

    /**
     * Remaps [value] from one range into another, optionally clamping.
     */
    public fun remap(
        value: Double,
        fromLow: Double,
        fromHigh: Double,
        toLow: Double,
        toHigh: Double,
        clampResult: Boolean = true,
    ): Double {
        val t = inverseLerp(fromLow, fromHigh, value)
        val mapped = lerp(toLow, toHigh, t)
        return if (clampResult) clamp(mapped, toLow, toHigh) else mapped
    }

    /**
     * True when the two values differ by at most [tolerance].
     */
    public fun approx(
        a: Double,
        b: Double,
        tolerance: Double = 1.0e-9,
    ): Boolean = kotlin.math.abs(a - b) <= tolerance

    /**
     * Sign of [value] as -1, 0 or 1 with a dead zone of [epsilon].
     */
    public fun signEpsilon(
        value: Double,
        epsilon: Double,
    ): Int =
        when {
            value > epsilon -> 1
            value < -epsilon -> -1
            else -> 0
        }

    /**
     * Snaps [value] to the nearest multiple of [step]; step zero is identity.
     */
    public fun snap(
        value: Double,
        step: Double,
    ): Double = if (step == 0.0) value else kotlin.math.round(value / step) * step

    /**
     * Snaps down to a multiple of [step].
     */
    public fun snapDown(
        value: Double,
        step: Double,
    ): Double = if (step == 0.0) value else kotlin.math.floor(value / step) * step

    /**
     * Snaps up to a multiple of [step].
     */
    public fun snapUp(
        value: Double,
        step: Double,
    ): Double = if (step == 0.0) value else kotlin.math.ceil(value / step) * step

    /**
     * Cubic smoothstep between [edge0] and [edge1].
     */
    public fun smoothstep(
        edge0: Double,
        edge1: Double,
        value: Double,
    ): Double {
        val t = clamp01(inverseLerp(edge0, edge1, value))
        return t * t * (3.0 - 2.0 * t)
    }

    /**
     * Quintic smootherstep with zero first and second derivatives.
     */
    public fun smootherstep(
        edge0: Double,
        edge1: Double,
        value: Double,
    ): Double {
        val t = clamp01(inverseLerp(edge0, edge1, value))
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0)
    }

    /**
     * Wraps [value] into the half-open range starting at [low].
     */
    public fun wrap(
        value: Double,
        low: Double,
        high: Double,
    ): Double {
        val span = high - low
        if (span <= 0.0) return low
        var result = (value - low) % span
        if (result < 0.0) result += span
        return low + result
    }

    /**
     * Ping-pong reflection of [value] inside the range.
     */
    public fun pingPong(
        value: Double,
        low: Double,
        high: Double,
    ): Double {
        val span = high - low
        if (span <= 0.0) return low
        val wrapped = wrap(value, low, low + 2.0 * span)
        return if (wrapped <= high) wrapped else low + 2.0 * span - (wrapped - low)
    }

    /**
     * Exponential decay factor for a half-life in the same unit as [dt].
     */
    public fun decayFactor(
        dt: Double,
        halfLife: Double,
    ): Double = if (halfLife <= 0.0) 0.0 else kotlin.math.exp(-0.6931471805599453 * dt / halfLife)

    /**
     * Frame-rate independent exponential smoothing toward [target].
     */
    public fun damp(
        current: Double,
        target: Double,
        halfLife: Double,
        dt: Double,
    ): Double = lerp(target, current, decayFactor(dt, halfLife))

    /**
     * Moves [current] toward [target] by at most [maxDelta].
     */
    public fun moveTowards(
        current: Double,
        target: Double,
        maxDelta: Double,
    ): Double {
        val delta = target - current
        val limit = kotlin.math.abs(maxDelta)
        return when {
            kotlin.math.abs(delta) <= limit -> target
            delta > 0.0 -> current + limit
            else -> current - limit
        }
    }

    /**
     * Angle wrapped to (-pi, pi].
     */
    public fun wrapAngle(radians: Double): Double {
        val pi = kotlin.math.PI
        var result = wrap(radians, -pi, pi)
        if (result == -pi) result = pi
        return result
    }

    /**
     * Shortest signed angular difference from [from] to [to].
     */
    public fun angleDelta(
        from: Double,
        to: Double,
    ): Double = wrapAngle(to - from)

    /**
     * Interpolates angles along the shortest arc.
     */
    public fun lerpAngle(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double = wrapAngle(from + angleDelta(from, to) * fraction)

    /**
     * Degrees to radians.
     */
    public fun degreesToRadians(degrees: Double): Double = degrees * kotlin.math.PI / 180.0

    /**
     * Radians to degrees.
     */
    public fun radiansToDegrees(radians: Double): Double = radians * 180.0 / kotlin.math.PI

    /**
     * Median of a non-empty list; empty yields zero.
     */
    public fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
    }

    /**
     * Percentile with linear interpolation between closest ranks.
     */
    public fun percentile(
        values: List<Double>,
        fraction: Double,
    ): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val rank = clamp01(fraction) * (sorted.size - 1)
        val low = kotlin.math.floor(rank).toInt()
        val high = minOf(low + 1, sorted.size - 1)
        return lerp(sorted[low], sorted[high], rank - low)
    }

    /**
     * Arithmetic mean; empty yields zero.
     */
    public fun mean(values: List<Double>): Double = if (values.isEmpty()) 0.0 else values.sum() / values.size

    /**
     * Population variance; empty yields zero.
     */
    public fun variance(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val m = mean(values)
        return values.sumOf { (it - m) * (it - m) } / values.size
    }

    /**
     * Population standard deviation.
     */
    public fun standardDeviation(values: List<Double>): Double = kotlin.math.sqrt(variance(values))

    /**
     * Weighted average of value/weight pairs; zero total weight yields zero.
     */
    public fun weightedMean(pairs: List<Pair<Double, Double>>): Double {
        var sum = 0.0
        var weight = 0.0
        for ((value, w) in pairs) {
            sum += value * w
            weight += w
        }
        return if (weight == 0.0) 0.0 else sum / weight
    }

    /**
     * Normalizes weights so they sum to one; all-zero input stays zero.
     */
    public fun normalizeWeights(weights: List<Double>): List<Double> {
        val total = weights.sumOf { maxOf(0.0, it) }
        if (total <= 0.0) return weights.map { 0.0 }
        return weights.map { maxOf(0.0, it) / total }
    }

    /**
     * Splits [total] proportionally to [weights], preserving the sum
     * exactly by giving the rounding residue to the largest weight.
     */
    public fun distribute(
        total: Double,
        weights: List<Double>,
    ): List<Double> {
        if (weights.isEmpty()) return emptyList()
        val normalized = normalizeWeights(weights)
        if (normalized.all { it == 0.0 }) {
            val each = total / weights.size
            return weights.map { each }
        }
        val parts = normalized.map { it * total }.toMutableList()
        val residue = total - parts.sum()
        var largest = 0
        for (i in normalized.indices) if (normalized[i] > normalized[largest]) largest = i
        parts[largest] += residue
        return parts
    }

    /**
     * Integer distribution of [total] units by largest remainder, so the
     * parts always sum to [total] exactly. Used for pixel snapping.
     */
    public fun distributeInt(
        total: Int,
        weights: List<Double>,
    ): List<Int> {
        if (weights.isEmpty()) return emptyList()
        val normalized = normalizeWeights(weights)
        val raw =
            if (normalized.all { it == 0.0 }) {
                weights.map { total.toDouble() / weights.size }
            } else {
                normalized.map { it * total }
            }
        val parts = raw.map { kotlin.math.floor(it).toInt() }.toMutableList()
        var remaining = total - parts.sum()
        val order = raw.indices.sortedByDescending { raw[it] - kotlin.math.floor(raw[it]) }
        var cursor = 0
        while (remaining > 0 && order.isNotEmpty()) {
            parts[order[cursor % order.size]] += 1
            remaining -= 1
            cursor += 1
        }
        while (remaining < 0 && order.isNotEmpty()) {
            val index = order[cursor % order.size]
            if (parts[index] > 0) {
                parts[index] -= 1
                remaining += 1
            }
            cursor += 1
            if (cursor > order.size * 4) break
        }
        return parts
    }

    /**
     * Greatest common divisor of two integers, always non-negative.
     */
    public fun gcd(
        a: Int,
        b: Int,
    ): Int {
        var x = kotlin.math.abs(a)
        var y = kotlin.math.abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    /**
     * Least common multiple; zero when either input is zero.
     */
    public fun lcm(
        a: Int,
        b: Int,
    ): Int = if (a == 0 || b == 0) 0 else kotlin.math.abs(a / gcd(a, b) * b)

    /**
     * True when [value] is a power of two (positive).
     */
    public fun isPowerOfTwo(value: Int): Boolean = value > 0 && (value and (value - 1)) == 0

    /**
     * Smallest power of two greater than or equal to [value].
     */
    public fun nextPowerOfTwo(value: Int): Int {
        if (value <= 1) return 1
        var result = 1
        while (result < value && result <= (1 shl 30)) result = result shl 1
        return result
    }
}

/**
 * A closed numeric range with the algebra layout and animation code
 * needs: intersection, union, containment and proportional mapping.
 */
public data class DpRange(
    public val low: Double,
    public val high: Double,
) {
    /**
     * Width of the range, zero when inverted.
     */
    public val span: Double get() = maxOf(0.0, high - low)

    /**
     * Midpoint of the range.
     */
    public val center: Double get() = (low + high) / 2.0

    /**
     * True when the range has no width.
     */
    public val isEmpty: Boolean get() = high <= low

    /**
     * True when [value] lies inside, bounds included.
     */
    public fun contains(value: Double): Boolean = value in low..high

    /**
     * True when [other] lies fully inside this range.
     */
    public fun contains(other: DpRange): Boolean = other.low >= low && other.high <= high

    /**
     * Overlap with [other], or null when disjoint.
     */
    public fun intersect(other: DpRange): DpRange? {
        val lo = maxOf(low, other.low)
        val hi = minOf(high, other.high)
        return if (hi < lo) null else DpRange(lo, hi)
    }

    /**
     * Smallest range covering both ranges.
     */
    public fun union(other: DpRange): DpRange = DpRange(minOf(low, other.low), maxOf(high, other.high))

    /**
     * Clamps [value] into this range.
     */
    public fun clamp(value: Double): Double = DpMath.clamp(value, low, high)

    /**
     * Fraction of [value] across this range.
     */
    public fun fractionOf(value: Double): Double = DpMath.inverseLerp(low, high, value)

    /**
     * Value at [fraction] across this range.
     */
    public fun valueAt(fraction: Double): Double = DpMath.lerp(low, high, fraction)

    /**
     * Maps [value] from this range into [target].
     */
    public fun mapTo(
        value: Double,
        target: DpRange,
    ): Double = target.valueAt(fractionOf(value))

    /**
     * Expands both ends by [amount].
     */
    public fun expand(amount: Double): DpRange = DpRange(low - amount, high + amount)

    /**
     * Shrinks both ends by [amount], collapsing to the center if needed.
     */
    public fun shrink(amount: Double): DpRange {
        val lo = low + amount
        val hi = high - amount
        return if (hi < lo) DpRange(center, center) else DpRange(lo, hi)
    }

    /**
     * Shifts the range by [delta].
     */
    public fun shift(delta: Double): DpRange = DpRange(low + delta, high + delta)

    /**
     * Scales the range around its center.
     */
    public fun scale(factor: Double): DpRange {
        val half = span / 2.0 * factor
        return DpRange(center - half, center + half)
    }

    /**
     * Splits into [parts] equal contiguous subranges.
     */
    public fun split(parts: Int): List<DpRange> {
        if (parts <= 0) return emptyList()
        val step = span / parts
        return (0 until parts).map { DpRange(low + it * step, low + (it + 1) * step) }
    }

    /**
     * Subrange between two fractions of this range.
     */
    public fun subrange(
        fromFraction: Double,
        toFraction: Double,
    ): DpRange = DpRange(valueAt(fromFraction), valueAt(toFraction))

    public companion object {
        /**
         * The unit range.
         */
        public val Unit: DpRange = DpRange(0.0, 1.0)

        /**
         * Range covering [values], or the unit range when empty.
         */
        public fun of(values: List<Double>): DpRange =
            if (values.isEmpty()) Unit else DpRange(values.min(), values.max())
    }
}

/**
 * Named shaping curves for animation and gesture response. Each curve
 * maps the unit interval onto itself with its own formula; endpoints
 * are exact so animations land precisely on their targets.
 */
public enum class DpCurve {
    QuadIn,
    QuadOut,
    CubicIn,
    CubicOut,
    QuartIn,
    SineIn,
    SineOut,
    SineInOut,
    ExpoIn,
    ExpoOut,
    CircIn,
    CircOut,
    BackIn,
    BackOut,
    Sqrt,
    SquareRootInverted,
    Log,
    Smooth,
    Smoother,
    Decelerate,
    AccelerateDecelerate,
    Anticipate,
    Overshoot,
    BounceOut,
    ElasticOut,
    ElasticIn,
    QuintIn,
    QuintOut,
    QuadInOut,
    CubicInOut,
    QuartInOut,
    ExpoInOut,
    CircInOut,
    BackInOut,
    FastOutSlowIn,
    LinearOutSlowIn,
    FastOutLinearIn,
    Emphasized,
    Standard,
    Decelerated,
    Accelerated,
    ;

    /**
     * Shaped value for progress [t] clamped to the unit interval.
     */
    public fun transform(t: Double): Double {
        val x = DpMath.clamp01(t)
        if (x == 0.0 || x == 1.0) return x
        return when (this) {
            QuadIn -> {
                x * x
            }

            QuadOut -> {
                1.0 - (1.0 - x) * (1.0 - x)
            }

            CubicIn -> {
                x * x * x
            }

            CubicOut -> {
                1.0 - (1.0 - x) * (1.0 - x) * (1.0 - x)
            }

            QuartIn -> {
                x * x * x * x
            }

            SineIn -> {
                1.0 - kotlin.math.cos(x * kotlin.math.PI / 2.0)
            }

            SineOut -> {
                kotlin.math.sin(x * kotlin.math.PI / 2.0)
            }

            SineInOut -> {
                -(kotlin.math.cos(kotlin.math.PI * x) - 1.0) / 2.0
            }

            ExpoIn -> {
                if (x == 0.0) 0.0 else (2.0).pow(10.0 * x - 10.0)
            }

            ExpoOut -> {
                if (x == 1.0) 1.0 else 1.0 - (2.0).pow(-10.0 * x)
            }

            CircIn -> {
                1.0 - kotlin.math.sqrt(1.0 - x * x)
            }

            CircOut -> {
                kotlin.math.sqrt(1.0 - (x - 1.0) * (x - 1.0))
            }

            BackIn -> {
                2.70158 * x * x * x - 1.70158 * x * x
            }

            BackOut -> {
                1.0 + 2.70158 * (x - 1.0) * (x - 1.0) * (x - 1.0) + 1.70158 * (x - 1.0) * (x - 1.0)
            }

            Sqrt -> {
                kotlin.math.sqrt(x)
            }

            SquareRootInverted -> {
                1.0 - kotlin.math.sqrt(1.0 - x)
            }

            Log -> {
                kotlin.math.ln(1.0 + x * 9.0) / kotlin.math.ln(10.0)
            }

            Smooth -> {
                x * x * (3.0 - 2.0 * x)
            }

            Smoother -> {
                x * x * x * (x * (x * 6.0 - 15.0) + 10.0)
            }

            Decelerate -> {
                1.0 - (1.0 - x) * (1.0 - x) * (1.0 - x) * (1.0 - x)
            }

            AccelerateDecelerate -> {
                (kotlin.math.cos((x + 1.0) * kotlin.math.PI) / 2.0) + 0.5
            }

            Anticipate -> {
                x * x * (3.0 * x - 2.0)
            }

            Overshoot -> {
                (x - 1.0) * (x - 1.0) * (3.0 * (x - 1.0) + 2.0) + 1.0
            }

            BounceOut -> {
                DpCurves.bounceOut(x)
            }

            ElasticOut -> {
                if (x == 0.0 || x == 1.0) {
                    x
                } else {
                    (2.0).pow(-10.0 * x) *
                        kotlin.math
                            .sin((x * 10.0 - 0.75) * (2.0 * kotlin.math.PI / 3.0)) + 1.0
                }
            }

            ElasticIn -> {
                if (x == 0.0 || x == 1.0) {
                    x
                } else {
                    -(2.0).pow(10.0 * x - 10.0) *
                        kotlin.math
                            .sin((x * 10.0 - 10.75) * (2.0 * kotlin.math.PI / 3.0))
                }
            }

            QuintIn -> {
                x * x * x * x * x
            }

            QuintOut -> {
                1.0 - (1.0 - x) * (1.0 - x) * (1.0 - x) * (1.0 - x) * (1.0 - x)
            }

            QuadInOut -> {
                if (x < 0.5) 2.0 * x * x else 1.0 - (-2.0 * x + 2.0) * (-2.0 * x + 2.0) / 2.0
            }

            CubicInOut -> {
                if (x < 0.5) {
                    4.0 * x * x * x
                } else {
                    1.0 - (-2.0 * x + 2.0) * (
                        -2.0 * x +
                            2.0
                    ) * (-2.0 * x + 2.0) / 2.0
                }
            }

            QuartInOut -> {
                if (x < 0.5) {
                    8.0 * x * x * x * x
                } else {
                    1.0 - (-2.0 * x + 2.0) * (
                        -2.0 * x +
                            2.0
                    ) * (-2.0 * x + 2.0) * (-2.0 * x + 2.0) / 2.0
                }
            }

            ExpoInOut -> {
                when {
                    x == 0.0 -> {
                        0.0
                    }

                    x == 1.0 -> {
                        1.0
                    }

                    x < 0.5 -> {
                        (2.0)
                            .pow(20.0 * x - 10.0) / 2.0
                    }

                    else -> {
                        (2.0 - (2.0).pow(-20.0 * x + 10.0)) / 2.0
                    }
                }
            }

            CircInOut -> {
                if (x < 0.5) {
                    (1.0 - kotlin.math.sqrt(1.0 - 4.0 * x * x)) / 2.0
                } else {
                    (
                        kotlin.math
                            .sqrt(1.0 - (-2.0 * x + 2.0) * (-2.0 * x + 2.0)) + 1.0
                    ) / 2.0
                }
            }

            BackInOut -> {
                if (x < 0.5) {
                    ((2.0 * x) * (2.0 * x) * (3.5949095 * 2.0 * x - 2.5949095)) / 2.0
                } else {
                    (((2.0 * x - 2.0) * (2.0 * x - 2.0) * (3.5949095 * (2.0 * x - 2.0) + 2.5949095)) + 2.0) / 2.0
                }
            }

            FastOutSlowIn -> {
                DpCurves.cubicBezier(0.4, 0.0, 0.2, 1.0, x)
            }

            LinearOutSlowIn -> {
                DpCurves.cubicBezier(0.0, 0.0, 0.2, 1.0, x)
            }

            FastOutLinearIn -> {
                DpCurves.cubicBezier(0.4, 0.0, 1.0, 1.0, x)
            }

            Emphasized -> {
                DpCurves.cubicBezier(0.2, 0.0, 0.0, 1.0, x)
            }

            Standard -> {
                DpCurves.cubicBezier(0.2, 0.0, 0.0, 1.0, x)
            }

            Decelerated -> {
                DpCurves.cubicBezier(0.0, 0.0, 0.2, 1.0, x)
            }

            Accelerated -> {
                DpCurves.cubicBezier(0.3, 0.0, 1.0, 1.0, x)
            }
        }
    }

    /**
     * Numerical derivative at [t], used for velocity handoff.
     */
    public fun derivative(t: Double): Double {
        val h = 0.0001
        val lo = maxOf(0.0, t - h)
        val hi = minOf(1.0, t + h)
        return if (hi == lo) 0.0 else (transform(hi) - transform(lo)) / (hi - lo)
    }

    /**
     * Inverse by bisection; valid for monotonic curves.
     */
    public fun inverse(y: Double): Double {
        var lo = 0.0
        var hi = 1.0
        repeat(40) {
            val mid = (lo + hi) / 2.0
            if (transform(mid) < y) lo = mid else hi = mid
        }
        return (lo + hi) / 2.0
    }

    /**
     * True when sampled values never decrease.
     */
    public fun isMonotonic(samples: Int = 64): Boolean {
        var previous = transform(0.0)
        for (i in 1..samples) {
            val current = transform(i.toDouble() / samples)
            if (current < previous - 1.0e-9) return false
            previous = current
        }
        return true
    }

    /**
     * Peak sampled value; above one for overshooting curves.
     */
    public fun peak(samples: Int = 128): Double = (0..samples).maxOf { transform(it.toDouble() / samples) }

    /**
     * Lowest sampled value; below zero for anticipating curves.
     */
    public fun trough(samples: Int = 128): Double = (0..samples).minOf { transform(it.toDouble() / samples) }
}

/**
 * Curve evaluation primitives: cubic Bezier solving and the piecewise
 * bounce profile, shared by [DpCurve] entries that need them.
 */
public object DpCurves {
    /**
     * Cubic Bezier easing with control points (x1,y1) and (x2,y2),
     * solved for the parameter by Newton iteration with bisection
     * fallback, matching CSS and Compose easing semantics.
     */
    public fun cubicBezier(
        x1: Double,
        y1: Double,
        x2: Double,
        y2: Double,
        t: Double,
    ): Double {
        val x = DpMath.clamp01(t)
        if (x == 0.0 || x == 1.0) return x
        var guess = x
        repeat(8) {
            val error = bezierComponent(x1, x2, guess) - x
            if (kotlin.math.abs(error) < 1.0e-7) return bezierComponent(y1, y2, guess)
            val slope = bezierDerivative(x1, x2, guess)
            if (kotlin.math.abs(slope) < 1.0e-7) return@repeat
            guess -= error / slope
        }
        var lo = 0.0
        var hi = 1.0
        guess = x
        repeat(40) {
            val value = bezierComponent(x1, x2, guess)
            if (kotlin.math.abs(value - x) < 1.0e-7) return bezierComponent(y1, y2, guess)
            if (value < x) lo = guess else hi = guess
            guess = (lo + hi) / 2.0
        }
        return bezierComponent(y1, y2, guess)
    }

    private fun bezierComponent(
        a: Double,
        b: Double,
        t: Double,
    ): Double {
        val u = 1.0 - t
        return 3.0 * u * u * t * a + 3.0 * u * t * t * b + t * t * t
    }

    private fun bezierDerivative(
        a: Double,
        b: Double,
        t: Double,
    ): Double {
        val u = 1.0 - t
        return 3.0 * u * u * a + 6.0 * u * t * (b - a) + 3.0 * t * t * (1.0 - b)
    }

    /**
     * Piecewise parabolic bounce-out profile.
     */
    public fun bounceOut(t: Double): Double {
        val x = DpMath.clamp01(t)
        val n1 = 7.5625
        val d1 = 2.75
        return when {
            x < 1.0 / d1 -> n1 * x * x
            x < 2.0 / d1 -> n1 * (x - 1.5 / d1) * (x - 1.5 / d1) + 0.75
            x < 2.5 / d1 -> n1 * (x - 2.25 / d1) * (x - 2.25 / d1) + 0.9375
            else -> n1 * (x - 2.625 / d1) * (x - 2.625 / d1) + 0.984375
        }
    }

    /**
     * Steps easing: [steps] discrete jumps, optionally jumping at start.
     */
    public fun steps(
        t: Double,
        steps: Int,
        jumpStart: Boolean = false,
    ): Double {
        if (steps <= 0) return DpMath.clamp01(t)
        val x = DpMath.clamp01(t)
        val scaled = x * steps
        val step = if (jumpStart) kotlin.math.ceil(scaled) else kotlin.math.floor(scaled)
        return DpMath.clamp01(step / steps)
    }

    /**
     * Blends two curves by [weight] of the second.
     */
    public fun blend(
        first: DpCurve,
        second: DpCurve,
        weight: Double,
        t: Double,
    ): Double = DpMath.lerp(first.transform(t), second.transform(t), DpMath.clamp01(weight))

    /**
     * Chains two curves: first half runs [first], second half [second].
     */
    public fun chain(
        first: DpCurve,
        second: DpCurve,
        t: Double,
    ): Double {
        val x = DpMath.clamp01(t)
        return if (x < 0.5) {
            first.transform(x * 2.0) / 2.0
        } else {
            0.5 + second.transform((x - 0.5) * 2.0) / 2.0
        }
    }

    /**
     * Reversed curve: runs [curve] backwards with mirrored output.
     */
    public fun reversed(
        curve: DpCurve,
        t: Double,
    ): Double = 1.0 - curve.transform(1.0 - DpMath.clamp01(t))

    /**
     * Parses a curve by name, case-insensitively, or returns null.
     */
    public fun parse(name: String): DpCurve? =
        DpCurve.entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
}
