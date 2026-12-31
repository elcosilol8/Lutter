package dev.rotalex.lutter.runtime.multitarget

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Deterministic animation: easing curves, tweens, spring
 * physics and keyframe tracks advanced by an explicit clock. No wall
 * time is read, so previews and tests reproduce frame for frame.
 *
 * Easing curves mapping linear progress to eased progress.
 */
public enum class MtEasing {
    Linear,
    QuadIn,
    QuadOut,
    QuadInOut,
    CubicIn,
    CubicOut,
    CubicInOut,
    QuartIn,
    QuartOut,
    QuartInOut,
    QuintIn,
    QuintOut,
    QuintInOut,
    SineIn,
    SineOut,
    SineInOut,
    ExpoIn,
    ExpoOut,
    ExpoInOut,
    CircIn,
    CircOut,
    CircInOut,
    BackIn,
    BackOut,
    BackInOut,
    ElasticOut,
    ElasticIn,
    BounceOut,
    BounceIn,
    BounceInOut,
    Decelerate,
    Accelerate,
    FastOutSlowIn,
    LinearOutSlowIn,
    FastOutLinearIn,
    ;

    /**
     * Eased value for progress [t] clamped to zero to one.
     */
    public fun transform(t: Double): Double {
        val clamped = t.coerceIn(0.0, 1.0)
        return when (this) {
            Linear -> {
                t
            }

            QuadIn -> {
                t * t
            }

            QuadOut -> {
                1.0 - (1.0 - t) * (1.0 - t)
            }

            QuadInOut -> {
                if (t < 0.5) 2.0 * t * t else 1.0 - (-2.0 * t + 2.0).pow(2) / 2.0
            }

            CubicIn -> {
                t * t * t
            }

            CubicOut -> {
                1.0 - (1.0 - t).pow(3)
            }

            CubicInOut -> {
                if (t < 0.5) 4.0 * t * t * t else 1.0 - (-2.0 * t + 2.0).pow(3) / 2.0
            }

            QuartIn -> {
                t.pow(4)
            }

            QuartOut -> {
                1.0 - (1.0 - t).pow(4)
            }

            QuartInOut -> {
                if (t < 0.5) 8.0 * t.pow(4) else 1.0 - (-2.0 * t + 2.0).pow(4) / 2.0
            }

            QuintIn -> {
                t.pow(5)
            }

            QuintOut -> {
                1.0 - (1.0 - t).pow(5)
            }

            QuintInOut -> {
                if (t < 0.5) 16.0 * t.pow(5) else 1.0 - (-2.0 * t + 2.0).pow(5) / 2.0
            }

            SineIn -> {
                1.0 - cos(t * PI / 2.0)
            }

            SineOut -> {
                sin(t * PI / 2.0)
            }

            SineInOut -> {
                -(cos(PI * t) - 1.0) / 2.0
            }

            ExpoIn -> {
                if (t == 0.0) 0.0 else 2.0.pow(10.0 * t - 10.0)
            }

            ExpoOut -> {
                if (t == 1.0) 1.0 else 1.0 - 2.0.pow(-10.0 * t)
            }

            ExpoInOut -> {
                when {
                    t == 0.0 -> {
                        0.0
                    }

                    t == 1.0 -> {
                        1.0
                    }

                    t < 0.5 -> {
                        2.0
                            .pow(20.0 * t - 10.0) / 2.0
                    }

                    else -> {
                        (2.0 - 2.0.pow(-20.0 * t + 10.0)) / 2.0
                    }
                }
            }

            CircIn -> {
                1.0 - sqrt(1.0 - t * t)
            }

            CircOut -> {
                sqrt(1.0 - (t - 1.0) * (t - 1.0))
            }

            CircInOut -> {
                if (t < 0.5) {
                    (1.0 - sqrt(1.0 - (2.0 * t).pow(2))) / 2.0
                } else {
                    (
                        sqrt(
                            1.0 -
                                (
                                    -2.0 * t +
                                        2.0
                                ).pow(2),
                        ) + 1.0
                    ) / 2.0
                }
            }

            BackIn -> {
                2.70158 * t * t * t - 1.70158 * t * t
            }

            BackOut -> {
                1.0 + 2.70158 * (t - 1.0).pow(3) + 1.70158 * (t - 1.0).pow(2)
            }

            BackInOut -> {
                if (t < 0.5) {
                    ((2.0 * t).pow(2) * (3.59491 * 2.0 * t - 2.59491)) / 2.0
                } else {
                    ((2.0 * t - 2.0).pow(2) * (3.59491 * (t * 2.0 - 2.0) + 2.59491) + 2.0) / 2.0
                }
            }

            ElasticOut -> {
                if (t == 0.0 || t == 1.0) {
                    t
                } else {
                    2.0
                        .pow(-10.0 * t) * sin((t * 10.0 - 0.75) * (2.0 * PI / 3.0)) + 1.0
                }
            }

            ElasticIn -> {
                if (t == 0.0 || t == 1.0) {
                    t
                } else {
                    -2.0
                        .pow(10.0 * t - 10.0) * sin((t * 10.0 - 10.75) * (2.0 * PI / 3.0))
                }
            }

            BounceOut -> {
                bounceOut(t)
            }

            BounceIn -> {
                1.0 - bounceOut(1.0 - t)
            }

            BounceInOut -> {
                if (t < 0.5) {
                    (1.0 - bounceOut(1.0 - 2.0 * t)) / 2.0
                } else {
                    (
                        1.0 +
                            bounceOut(2.0 * t - 1.0)
                    ) / 2.0
                }
            }

            Decelerate -> {
                1.0 - (1.0 - t).pow(2)
            }

            Accelerate -> {
                t * t
            }

            FastOutSlowIn -> {
                cubicBezier(t, 0.4, 0.0, 0.2, 1.0)
            }

            LinearOutSlowIn -> {
                cubicBezier(t, 0.0, 0.0, 0.2, 1.0)
            }

            FastOutLinearIn -> {
                cubicBezier(t, 0.4, 0.0, 1.0, 1.0)
            }
        }
    }

    public companion object {
        /**
         * Parses an easing name from a prop, case insensitive.
         */
        public fun parse(
            raw: String?,
            fallback: MtEasing = FastOutSlowIn,
        ): MtEasing {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetter() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Bounce-out helper shared by the bounce easings.
 */
private fun bounceOut(t: Double): Double {
    val n1 = 7.5625
    val d1 = 2.75
    return when {
        t < 1.0 / d1 -> {
            n1 * t * t
        }

        t < 2.0 / d1 -> {
            val u = t - 1.5 / d1
            n1 * u * u + 0.75
        }

        t < 2.5 / d1 -> {
            val u = t - 2.25 / d1
            n1 * u * u + 0.9375
        }

        else -> {
            val u = t - 2.625 / d1
            n1 * u * u + 0.984375
        }
    }
}

/**
 * Cubic bezier easing evaluation. Solves the bezier x curve
 * for the parameter with Newton iterations and a bisection fallback,
 * then returns the y value.
 */
public fun cubicBezier(
    t: Double,
    x1: Double,
    y1: Double,
    x2: Double,
    y2: Double,
): Double {
    if (t <= 0.0) return 0.0
    if (t >= 1.0) return 1.0

    fun sampleX(u: Double): Double {
        val inv = 1.0 - u
        return 3.0 * inv * inv * u * x1 + 3.0 * inv * u * u * x2 + u * u * u
    }

    fun sampleY(u: Double): Double {
        val inv = 1.0 - u
        return 3.0 * inv * inv * u * y1 + 3.0 * inv * u * u * y2 + u * u * u
    }

    fun sampleDerivativeX(u: Double): Double {
        val inv = 1.0 - u
        return 3.0 * inv * inv * x1 + 6.0 * inv * u * (x2 - x1) + 3.0 * u * u * (1.0 - x2)
    }
    var u = t
    repeat(8) {
        val error = sampleX(u) - t
        if (abs(error) < 1.0e-6) return sampleY(u)
        val derivative = sampleDerivativeX(u)
        if (abs(derivative) < 1.0e-6) return@repeat
        u -= error / derivative
    }
    var low = 0.0
    var high = 1.0
    u = t
    repeat(24) {
        val x = sampleX(u)
        if (abs(x - t) < 1.0e-6) return sampleY(u)
        if (x < t) low = u else high = u
        u = (low + high) / 2.0
    }
    return sampleY(u)
}

/**
 * How an animation repeats after finishing.
 */
public enum class MtRepeatMode { Once, Restart, Reverse, Infinite, InfiniteReverse }

/**
 * A tween between two doubles over a duration, with delay,
 * easing and repeat behavior. Value is a pure function of elapsed
 * time.
 */
public data class MtTween(
    public val from: Double,
    public val to: Double,
    public val durationMs: Long = 300L,
    public val delayMs: Long = 0L,
    public val easing: MtEasing = MtEasing.FastOutSlowIn,
    public val repeatMode: MtRepeatMode = MtRepeatMode.Once,
    public val repeatCount: Int = 1,
) {
    /**
     * Total duration including delay and repeats.
     */
    public val totalDurationMs: Long
        get() =
            when (repeatMode) {
                MtRepeatMode.Infinite, MtRepeatMode.InfiniteReverse -> Long.MAX_VALUE
                else -> delayMs + durationMs * repeatCount.coerceAtLeast(1)
            }

    /**
     * True when [elapsedMs] is past the final frame.
     */
    public fun isFinished(elapsedMs: Long): Boolean =
        repeatMode != MtRepeatMode.Infinite &&
            repeatMode != MtRepeatMode.InfiniteReverse &&
            elapsedMs >= totalDurationMs

    /**
     * Progress zero to one at [elapsedMs], before easing.
     */
    public fun progressAt(elapsedMs: Long): Double {
        if (elapsedMs < delayMs) return 0.0
        if (durationMs <= 0L) return 1.0
        val active = elapsedMs - delayMs
        val cycle = active / durationMs
        val within = (active % durationMs).toDouble() / durationMs
        return when (repeatMode) {
            MtRepeatMode.Once -> {
                if (active >= durationMs) 1.0 else within
            }

            MtRepeatMode.Restart, MtRepeatMode.Infinite -> {
                if (repeatMode == MtRepeatMode.Restart && cycle >= repeatCount) 1.0 else within
            }

            MtRepeatMode.Reverse, MtRepeatMode.InfiniteReverse -> {
                if (repeatMode == MtRepeatMode.Reverse && cycle >= repeatCount) {
                    if (repeatCount % 2 == 0) 0.0 else 1.0
                } else if (cycle % 2L == 0L) {
                    within
                } else {
                    1.0 - within
                }
            }
        }
    }

    /**
     * Animated value at [elapsedMs].
     */
    public fun valueAt(elapsedMs: Long): Double {
        val eased = easing.transform(progressAt(elapsedMs))
        return from + (to - from) * eased
    }
}

/**
 * Spring simulation with stiffness and damping ratio,
 * integrated semi-implicitly in fixed substeps so results are
 * stable and reproducible at any frame rate.
 */
public class MtSpring(
    public var value: Double,
    public var target: Double,
    public val stiffness: Double = 200.0,
    public val dampingRatio: Double = 0.8,
    public val mass: Double = 1.0,
) {
    /**
     * Current velocity in units per second.
     */
    public var velocity: Double = 0.0
        private set

    /**
     * True when close to target and nearly still.
     */
    public val isSettled: Boolean
        get() = abs(value - target) < 0.001 && abs(velocity) < 0.01

    /**
     * Advances the spring by [dtMs] milliseconds.
     */
    public fun advance(dtMs: Long): Double {
        if (dtMs <= 0L) return value
        val damping = 2.0 * dampingRatio * sqrt(stiffness * mass)
        var remaining = dtMs / 1000.0
        val step = 1.0 / 480.0
        while (remaining > 0.0) {
            val dt = minOf(step, remaining)
            val force = -stiffness * (value - target) - damping * velocity
            velocity += force / mass * dt
            value += velocity * dt
            remaining -= dt
        }
        if (isSettled) {
            value = target
            velocity = 0.0
        }
        return value
    }

    /**
     * Jumps to a value and zeroes velocity.
     */
    public fun snapTo(newValue: Double) {
        value = newValue
        velocity = 0.0
    }

    public companion object {
        /**
         * Bouncy spring preset.
         */
        public fun bouncy(
            value: Double,
            target: Double,
        ): MtSpring = MtSpring(value, target, stiffness = 300.0, dampingRatio = 0.45)

        /**
         * Gentle spring preset.
         */
        public fun gentle(
            value: Double,
            target: Double,
        ): MtSpring = MtSpring(value, target, stiffness = 120.0, dampingRatio = 1.0)

        /**
         * Snappy spring preset.
         */
        public fun snappy(
            value: Double,
            target: Double,
        ): MtSpring = MtSpring(value, target, stiffness = 500.0, dampingRatio = 0.9)
    }
}

/**
 * One keyframe: time, value and easing into the next frame.
 */
public data class MtKeyframe(
    public val timeMs: Long,
    public val value: Double,
    public val easing: MtEasing = MtEasing.Linear,
)

/**
 * Keyframe track interpolating between sorted keyframes.
 * Before the first and after the last frame the value holds.
 */
public class MtKeyframeTrack(
    keyframes: List<MtKeyframe>,
) {
    /**
     * Keyframes sorted by time.
     */
    public val keyframes: List<MtKeyframe> = keyframes.sortedBy { it.timeMs }

    /**
     * Track duration, the last keyframe time.
     */
    public val durationMs: Long get() = keyframes.lastOrNull()?.timeMs ?: 0L

    /**
     * Value at [timeMs].
     */
    public fun valueAt(timeMs: Long): Double {
        if (keyframes.isEmpty()) return 0.0
        if (timeMs <= keyframes.first().timeMs) return keyframes.first().value
        if (timeMs >= keyframes.last().timeMs) return keyframes.last().value
        for (i in 0 until keyframes.size - 1) {
            val a = keyframes[i]
            val b = keyframes[i + 1]
            if (timeMs in a.timeMs..b.timeMs) {
                val span = (b.timeMs - a.timeMs).toDouble()
                val t = if (span == 0.0) 1.0 else (timeMs - a.timeMs) / span
                val eased = a.easing.transform(t)
                return a.value + (b.value - a.value) * eased
            }
        }
        return keyframes.last().value
    }
}

/**
 * Color tween between two colors using the same timing
 * model as [MtTween].
 */
public data class MtColorTween(
    public val from: MtColor,
    public val to: MtColor,
    public val durationMs: Long = 300L,
    public val easing: MtEasing = MtEasing.FastOutSlowIn,
) {
    /**
     * Color at [elapsedMs].
     */
    public fun valueAt(elapsedMs: Long): MtColor {
        val t =
            if (durationMs <= 0L) {
                1.0
            } else {
                (elapsedMs.toDouble() / durationMs).coerceIn(0.0, 1.0)
            }
        return from.blend(to, easing.transform(t))
    }
}

/**
 * Offset tween for layout change animation between an old
 * and a new rectangle corner.
 */
public data class MtOffsetTween(
    public val from: MtOffset,
    public val to: MtOffset,
    public val durationMs: Long = 300L,
    public val easing: MtEasing = MtEasing.FastOutSlowIn,
) {
    /**
     * Offset at [elapsedMs].
     */
    public fun valueAt(elapsedMs: Long): MtOffset {
        val t =
            if (durationMs <= 0L) {
                1.0
            } else {
                (elapsedMs.toDouble() / durationMs).coerceIn(0.0, 1.0)
            }
        return from.lerpTo(to, easing.transform(t))
    }
}

/**
 * Animator owning named tweens and springs, advanced by an
 * explicit clock. The runtime calls [advance] once per frame.
 */
public class MtAnimator {
    private val tweens = mutableMapOf<String, Pair<MtTween, Long>>()
    private val springs = mutableMapOf<String, MtSpring>()
    private var clockMs: Long = 0L

    /**
     * Current animator clock.
     */
    public val nowMs: Long get() = clockMs

    /**
     * Starts or replaces a named tween at the current clock.
     */
    public fun start(
        name: String,
        tween: MtTween,
    ) {
        tweens[name] = tween to clockMs
    }

    /**
     * Registers a spring under a name.
     */
    public fun spring(
        name: String,
        spring: MtSpring,
    ) {
        springs[name] = spring
    }

    /**
     * Cancels a tween or spring by name.
     */
    public fun cancel(name: String) {
        tweens.remove(name)
        springs.remove(name)
    }

    /**
     * True while any tween runs or spring is unsettled.
     */
    public val isAnimating: Boolean
        get() =
            tweens.values.any { (tween, started) -> !tween.isFinished(clockMs - started) } ||
                springs.values.any { !it.isSettled }

    /**
     * Advances the clock and every spring by [dtMs].
     */
    public fun advance(dtMs: Long) {
        clockMs += dtMs
        for (spring in springs.values) spring.advance(dtMs)
        val finished =
            tweens.entries
                .filter { (_, pair) -> pair.first.isFinished(clockMs - pair.second) }
                .map { it.key }
        for (name in finished) tweens.remove(name)
    }

    /**
     * Current value of a named tween or spring, or null.
     */
    public fun value(name: String): Double? {
        tweens[name]?.let { (tween, started) -> return tween.valueAt(clockMs - started) }
        return springs[name]?.value
    }

    /**
     * Names of active animations.
     */
    public fun activeNames(): Set<String> = tweens.keys + springs.keys
}

/**
 * Animated value that retargets smoothly: setting a new
 * target starts a tween from the current value, so interruptions
 * never jump.
 */
public class MtAnimatedValue(
    initial: Double,
    public val durationMs: Long = 300L,
    public val easing: MtEasing = MtEasing.FastOutSlowIn,
) {
    private var tween: MtTween = MtTween(initial, initial, 0L)
    private var startedAtMs: Long = 0L

    /**
     * Value at [timeMs].
     */
    public fun valueAt(timeMs: Long): Double = tween.valueAt(timeMs - startedAtMs)

    /**
     * Target the value is heading to.
     */
    public val target: Double get() = tween.to

    /**
     * Retargets from the current value at [timeMs].
     */
    public fun animateTo(
        newTarget: Double,
        timeMs: Long,
    ) {
        val current = valueAt(timeMs)
        tween = MtTween(current, newTarget, durationMs, easing = easing)
        startedAtMs = timeMs
    }

    /**
     * Jumps instantly to [newValue].
     */
    public fun snapTo(
        newValue: Double,
        timeMs: Long,
    ) {
        tween = MtTween(newValue, newValue, 0L)
        startedAtMs = timeMs
    }

    /**
     * True when settled at the target by [timeMs].
     */
    public fun isSettled(timeMs: Long): Boolean = tween.isFinished(timeMs - startedAtMs)
}
