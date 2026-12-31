package dev.rotalex.lutter.runtime.multitarget.deepening
import dev.rotalex.lutter.runtime.multitarget.MtColor
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize
import kotlin.math.pow

/**
 * Interpolates between two values of a type. Implementations exist
 * for every animatable runtime type.
 */
public fun interface DpInterpolator<T> {
    /**
     * Value at [fraction] between [from] and [to]; fraction may
     * overshoot for anticipating/overshooting curves.
     */
    public fun interpolate(
        from: T,
        to: T,
        fraction: Double,
    ): T
}

/**
 * Repeat behavior of a tween.
 */
public enum class DpRepeatMode {
    Once,
    Restart,
    Reverse,
    Infinite,
    InfiniteReverse,
}

/**
 * A tween as data: endpoints, timing, curve and repeat behavior.
 * Sampling is a pure function of elapsed time, which makes the
 * whole animation system deterministic and testable.
 */
public data class DpTween<T>(
    public val from: T,
    public val to: T,
    public val durationMs: Long = 300L,
    public val delayMs: Long = 0L,
    public val curve: DpCurve = DpCurve.FastOutSlowIn,
    public val repeatMode: DpRepeatMode = DpRepeatMode.Once,
    public val repeatCount: Int = 1,
    public val interpolator: DpInterpolator<T>,
) {
    /**
     * Total duration including delay and repeats; null when infinite.
     */
    public val totalDurationMs: Long?
        get() =
            when (repeatMode) {
                DpRepeatMode.Infinite, DpRepeatMode.InfiniteReverse -> null
                DpRepeatMode.Once -> delayMs + durationMs
                else -> delayMs + durationMs * maxOf(1, repeatCount)
            }

    /**
     * Raw (uneased) progress at [elapsedMs], accounting for delay
     * and repeat direction. Returns null before the delay elapses
     * when [beforeDelay] handling matters to the caller; here it
     * clamps to zero progress.
     */
    public fun progressAt(elapsedMs: Long): Double {
        val local = elapsedMs - delayMs
        if (local <= 0L) return 0.0
        if (durationMs <= 0L) return 1.0
        val cycle = local / durationMs
        val within = (local % durationMs).toDouble() / durationMs
        return when (repeatMode) {
            DpRepeatMode.Once -> {
                minOf(1.0, local.toDouble() / durationMs)
            }

            DpRepeatMode.Restart -> {
                if (cycle >= repeatCount) 1.0 else within
            }

            DpRepeatMode.Reverse -> {
                if (cycle >= repeatCount) {
                    if (repeatCount % 2 == 0) 0.0 else 1.0
                } else if (cycle % 2L == 0L) {
                    within
                } else {
                    1.0 - within
                }
            }

            DpRepeatMode.Infinite -> {
                within
            }

            DpRepeatMode.InfiniteReverse -> {
                if (cycle % 2L == 0L) within else 1.0 - within
            }
        }
    }

    /**
     * Value at [elapsedMs].
     */
    public fun valueAt(elapsedMs: Long): T = interpolator.interpolate(from, to, curve.transform(progressAt(elapsedMs)))

    /**
     * True when a finite tween has finished by [elapsedMs].
     */
    public fun isFinished(elapsedMs: Long): Boolean {
        val total = totalDurationMs ?: return false
        return elapsedMs >= total
    }

    /**
     * Velocity estimate at [elapsedMs] for numeric tweens via the
     * curve derivative; null for non-numeric interpolators is the
     * caller's concern, this returns units per second of progress.
     */
    public fun progressVelocityAt(elapsedMs: Long): Double {
        if (durationMs <= 0L) return 0.0
        val progress = progressAt(elapsedMs)
        val direction =
            when (repeatMode) {
                DpRepeatMode.Reverse, DpRepeatMode.InfiniteReverse -> {
                    val local = maxOf(0L, elapsedMs - delayMs)
                    if ((local / durationMs) % 2L == 0L) 1.0 else -1.0
                }

                else -> {
                    1.0
                }
            }
        return curve.derivative(progress) * direction * 1000.0 / durationMs
    }
}

/**
 * Interpolators for animatable types.
 */
public object DpInterpolators {
    /**
     * Interpolator for Double.
     */
    public val double: DpInterpolator<Double> =
        DpInterpolator { from, to, fraction -> DpMath.lerp(from, to, fraction) }

    /**
     * Interpolator for Float.
     */
    public val float: DpInterpolator<Float> =
        DpInterpolator { from, to, fraction -> (from + (to - from) * fraction).toFloat() }

    /**
     * Interpolator for Int.
     */
    public val int: DpInterpolator<Int> =
        DpInterpolator { from, to, fraction ->
            kotlin.math
                .round(
                    DpMath.lerp(
                        from.toDouble(),
                        to.toDouble(),
                        fraction,
                    ),
                ).toInt()
        }

    /**
     * Interpolator for Long.
     */
    public val long: DpInterpolator<Long> =
        DpInterpolator { from, to, fraction ->
            kotlin.math
                .round(
                    DpMath.lerp(
                        from.toDouble(),
                        to.toDouble(),
                        fraction,
                    ),
                ).toLong()
        }

    /**
     * Interpolator for MtOffset.
     */
    public val offset: DpInterpolator<MtOffset> =
        DpInterpolator { from, to, fraction ->
            MtOffset(
                DpMath.lerp(from.x, to.x, fraction),
                DpMath.lerp(
                    from.y,
                    to.y,
                    fraction,
                ),
            )
        }

    /**
     * Interpolator for MtSize.
     */
    public val size: DpInterpolator<MtSize> =
        DpInterpolator { from, to, fraction ->
            MtSize(
                DpMath.lerp(from.width, to.width, fraction),
                DpMath.lerp(from.height, to.height, fraction),
            )
        }

    /**
     * Interpolator for MtRect.
     */
    public val rect: DpInterpolator<MtRect> =
        DpInterpolator { from, to, fraction ->
            MtRect(
                DpMath.lerp(from.left, to.left, fraction),
                DpMath.lerp(from.top, to.top, fraction),
                DpMath.lerp(from.right, to.right, fraction),
                DpMath.lerp(from.bottom, to.bottom, fraction),
            )
        }

    /**
     * Interpolator for MtInsets.
     */
    public val insets: DpInterpolator<MtInsets> =
        DpInterpolator { from, to, fraction ->
            MtInsets(
                DpMath.lerp(from.left, to.left, fraction),
                DpMath.lerp(from.top, to.top, fraction),
                DpMath.lerp(from.right, to.right, fraction),
                DpMath.lerp(from.bottom, to.bottom, fraction),
            )
        }

    /**
     * Interpolator for MtColor.
     */
    public val color: DpInterpolator<MtColor> =
        DpInterpolator { from, to, fraction -> from.blend(to, DpMath.clamp01(fraction)) }

    /**
     * Interpolator for Double.
     */
    public val angle: DpInterpolator<Double> =
        DpInterpolator { from, to, fraction -> DpMath.lerpAngle(from, to, fraction) }

    /**
     * Interpolator for DpAnchor.
     */
    public val anchor: DpInterpolator<DpAnchor> =
        DpInterpolator { from, to, fraction -> from.lerpTo(to, fraction) }

    /**
     * Interpolator for DpRange.
     */
    public val range: DpInterpolator<DpRange> =
        DpInterpolator { from, to, fraction ->
            DpRange(
                DpMath.lerp(from.low, to.low, fraction),
                DpMath.lerp(from.high, to.high, fraction),
            )
        }

    /**
     * Interpolator for Boolean.
     */
    public val boolStep: DpInterpolator<Boolean> =
        DpInterpolator { from, to, fraction -> if (fraction < 0.5) from else to }

    /**
     * Interpolator for List<Double>.
     */
    public val doubleList: DpInterpolator<List<Double>> =
        DpInterpolator { from, to, fraction ->
            from.indices.map { index ->
                DpMath.lerp(
                    from[index],
                    to.getOrElse(index) { from[index] },
                    fraction,
                )
            }
        }

    /**
     * Interpolator for List<MtOffset>.
     */
    public val offsetList: DpInterpolator<List<MtOffset>> =
        DpInterpolator { from, to, fraction ->
            from.indices.map { index ->
                val target =
                    to
                        .getOrElse(index) { from[index] }
                ; MtOffset(
                    DpMath.lerp(from[index].x, target.x, fraction),
                    DpMath.lerp(from[index].y, target.y, fraction),
                )
            }
        }

    /**
     * Discrete interpolation switching at [threshold].
     */
    public fun <T> discrete(threshold: Double = 0.5): DpInterpolator<T> =
        DpInterpolator { from, to, fraction -> if (fraction < threshold) from else to }

    /**
     * Color interpolation in linear-light space for perceptually
     * even fades (gamma-decoded channel mixing).
     */
    public val colorLinear: DpInterpolator<MtColor> =
        DpInterpolator { from, to, fraction ->
            fun mix(
                a: Int,
                b: Int,
            ): Int {
                val la = (a / 255.0).pow(2.2)
                val lb = (b / 255.0).pow(2.2)
                val mixed = DpMath.lerp(la, lb, DpMath.clamp01(fraction))
                return kotlin.math
                    .round(mixed.pow(1.0 / 2.2) * 255.0)
                    .toInt()
                    .coerceIn(0, 255)
            }
            MtColor(
                alpha = mix(from.alpha, to.alpha),
                red = mix(from.red, to.red),
                green = mix(from.green, to.green),
                blue = mix(from.blue, to.blue),
            )
        }

    /**
     * Spring-flavored interpolation is handled by [DpSpring]; this
     * exponential approach never quite arrives, for ambient motion.
     */
    public val doubleExponential: DpInterpolator<Double> =
        DpInterpolator { from, to, fraction ->
            val t = DpMath.clamp01(fraction)
            from + (to - from) * (1.0 - kotlin.math.exp(-4.0 * t)) /
                (1.0 - kotlin.math.exp(-4.0))
        }
}
