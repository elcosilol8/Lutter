package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * Analytic damped-spring simulation. Position and velocity are
 * closed-form in elapsed time for all three damping regimes, so
 * sampling is exact at any frame time and interruption can hand
 * off velocity losslessly.
 */
public class DpSpring(
    public val stiffness: Double = 200.0,
    public val dampingRatio: Double = 0.8,
    public val mass: Double = 1.0,
) {
    /**
     * Natural angular frequency in radians per second.
     */
    public val omega: Double get() = kotlin.math.sqrt(stiffness / mass)

    /**
     * Damping coefficient.
     */
    public val dampingCoefficient: Double
        get() = 2.0 * dampingRatio * kotlin.math.sqrt(stiffness * mass)

    /**
     * True when the spring overshoots its target.
     */
    public val isUnderdamped: Boolean get() = dampingRatio < 1.0

    /**
     * True at exactly critical damping (within tolerance).
     */
    public val isCriticallyDamped: Boolean
        get() = kotlin.math.abs(dampingRatio - 1.0) < 1.0e-6

    /**
     * Position at [elapsedSeconds] starting at [from] with
     * [initialVelocity] toward [target].
     */
    public fun positionAt(
        from: Double,
        target: Double,
        initialVelocity: Double,
        elapsedSeconds: Double,
    ): Double {
        val displacement = from - target
        return target + displacementAt(displacement, initialVelocity, elapsedSeconds)
    }

    /**
     * Velocity at [elapsedSeconds].
     */
    public fun velocityAt(
        from: Double,
        target: Double,
        initialVelocity: Double,
        elapsedSeconds: Double,
    ): Double {
        val displacement = from - target
        val h = 0.0001
        val ahead = displacementAt(displacement, initialVelocity, elapsedSeconds + h)
        val behind =
            displacementAt(
                displacement,
                initialVelocity,
                maxOf(0.0, elapsedSeconds - h),
            )
        val span = (elapsedSeconds + h) - maxOf(0.0, elapsedSeconds - h)
        return (ahead - behind) / span
    }

    private fun displacementAt(
        displacement: Double,
        velocity: Double,
        t: Double,
    ): Double {
        if (t <= 0.0) return displacement
        val w = omega
        val zeta = dampingRatio
        return when {
            zeta < 1.0 -> {
                val damped = w * kotlin.math.sqrt(1.0 - zeta * zeta)
                val envelope = kotlin.math.exp(-zeta * w * t)
                val a = displacement
                val b = (velocity + zeta * w * displacement) / damped
                envelope * (
                    a * kotlin.math.cos(damped * t) +
                        b * kotlin.math.sin(damped * t)
                )
            }

            isCriticallyDamped -> {
                val envelope = kotlin.math.exp(-w * t)
                envelope * (displacement + (velocity + w * displacement) * t)
            }

            else -> {
                val root = w * kotlin.math.sqrt(zeta * zeta - 1.0)
                val r1 = -zeta * w + root
                val r2 = -zeta * w - root
                val c2 = (velocity - r1 * displacement) / (r2 - r1)
                val c1 = displacement - c2
                c1 * kotlin.math.exp(r1 * t) + c2 * kotlin.math.exp(r2 * t)
            }
        }
    }

    /**
     * True when position and velocity are within rest thresholds.
     */
    public fun isResting(
        from: Double,
        target: Double,
        initialVelocity: Double,
        elapsedSeconds: Double,
        positionThreshold: Double = 0.01,
        velocityThreshold: Double = 0.01,
    ): Boolean {
        val position = positionAt(from, target, initialVelocity, elapsedSeconds)
        val velocity = velocityAt(from, target, initialVelocity, elapsedSeconds)
        return kotlin.math.abs(position - target) <= positionThreshold &&
            kotlin.math.abs(velocity) <= velocityThreshold
    }

    /**
     * Estimated settle time by sampling forward until resting.
     */
    public fun settleTime(
        from: Double,
        target: Double,
        initialVelocity: Double = 0.0,
        maxSeconds: Double = 10.0,
    ): Double {
        var t = 0.0
        val step = 1.0 / 240.0
        while (t < maxSeconds) {
            if (isResting(from, target, initialVelocity, t)) return t
            t += step
        }
        return maxSeconds
    }

    /**
     * Peak overshoot fraction beyond the target for a step input.
     */
    public fun overshootFraction(): Double {
        if (dampingRatio >= 1.0) return 0.0
        val zeta = dampingRatio
        return kotlin.math.exp(
            -kotlin.math.PI * zeta / kotlin.math.sqrt(1.0 - zeta * zeta),
        )
    }

    /**
     * Damped oscillation period in seconds; null when overdamped.
     */
    public fun period(): Double? {
        if (dampingRatio >= 1.0) return null
        val damped = omega * kotlin.math.sqrt(1.0 - dampingRatio * dampingRatio)
        return 2.0 * kotlin.math.PI / damped
    }

    public companion object {
        /**
         * Spring from perceptual duration and bounce, as in modern
         * design systems: duration maps to stiffness, bounce to
         * damping ratio.
         */
        public fun fromDurationAndBounce(
            durationMs: Long,
            bounce: Double,
        ): DpSpring {
            val seconds = maxOf(0.05, durationMs / 1000.0)
            val omega = 2.0 * kotlin.math.PI / seconds
            val stiffness = omega * omega
            val damping = (1.0 - bounce.coerceIn(-1.0, 1.0)).coerceAtLeast(0.05)
            return DpSpring(stiffness = stiffness, dampingRatio = damping)
        }
    }
}

/**
 * Stateful spring animator: retargeting preserves position and
 * velocity, which is what makes interrupted motion feel physical.
 */
public class DpSpringAnimator(
    public val spring: DpSpring,
    initial: Double = 0.0,
) {
    private var startValue = initial
    private var startVelocity = 0.0
    private var startTimeMs = 0L

    /**
     * Current target.
     */
    public var target: Double = initial
        private set

    /**
     * Value at [timestampMs].
     */
    public fun valueAt(timestampMs: Long): Double {
        val elapsed = (timestampMs - startTimeMs) / 1000.0
        if (elapsed <= 0.0) return startValue
        return spring.positionAt(startValue, target, startVelocity, elapsed)
    }

    /**
     * Velocity at [timestampMs] in units per second.
     */
    public fun velocityAt(timestampMs: Long): Double {
        val elapsed = (timestampMs - startTimeMs) / 1000.0
        if (elapsed <= 0.0) return startVelocity
        return spring.velocityAt(startValue, target, startVelocity, elapsed)
    }

    /**
     * Retargets at [timestampMs], carrying current velocity.
     */
    public fun animateTo(
        newTarget: Double,
        timestampMs: Long,
    ) {
        val currentValue = valueAt(timestampMs)
        val currentVelocity = velocityAt(timestampMs)
        startValue = currentValue
        startVelocity = currentVelocity
        startTimeMs = timestampMs
        target = newTarget
    }

    /**
     * Snaps to [value] with no velocity.
     */
    public fun snapTo(
        value: Double,
        timestampMs: Long,
    ) {
        startValue = value
        startVelocity = 0.0
        startTimeMs = timestampMs
        target = value
    }

    /**
     * True when settled at [timestampMs].
     */
    public fun isResting(timestampMs: Long): Boolean {
        val elapsed = (timestampMs - startTimeMs) / 1000.0
        return spring.isResting(startValue, target, startVelocity, maxOf(0.0, elapsed))
    }
}

/**
 * Named spring presets (stiffness, damping ratio).
 */
public object DpSpringPresets {
    /**
     * Preset: gentle.
     */
    public val gentle: DpSpring = DpSpring(stiffness = 120.0, dampingRatio = 0.9)

    /**
     * Preset: wobbly.
     */
    public val wobbly: DpSpring = DpSpring(stiffness = 180.0, dampingRatio = 0.55)

    /**
     * Preset: stiff.
     */
    public val stiff: DpSpring = DpSpring(stiffness = 320.0, dampingRatio = 0.85)

    /**
     * Preset: slow.
     */
    public val slow: DpSpring = DpSpring(stiffness = 60.0, dampingRatio = 1.0)

    /**
     * Preset: molasses.
     */
    public val molasses: DpSpring = DpSpring(stiffness = 40.0, dampingRatio = 1.2)

    /**
     * Preset: snappy.
     */
    public val snappy: DpSpring = DpSpring(stiffness = 500.0, dampingRatio = 0.8)

    /**
     * Preset: bouncy.
     */
    public val bouncy: DpSpring = DpSpring(stiffness = 260.0, dampingRatio = 0.45)

    /**
     * Preset: noBounce.
     */
    public val noBounce: DpSpring = DpSpring(stiffness = 300.0, dampingRatio = 1.0)

    /**
     * Preset: lowBounce.
     */
    public val lowBounce: DpSpring = DpSpring(stiffness = 300.0, dampingRatio = 0.75)

    /**
     * Preset: mediumBounce.
     */
    public val mediumBounce: DpSpring = DpSpring(stiffness = 300.0, dampingRatio = 0.55)

    /**
     * Preset: highBounce.
     */
    public val highBounce: DpSpring = DpSpring(stiffness = 300.0, dampingRatio = 0.35)

    /**
     * Preset: materialStandard.
     */
    public val materialStandard: DpSpring = DpSpring(stiffness = 380.0, dampingRatio = 0.9)

    /**
     * Preset: materialEmphasized.
     */
    public val materialEmphasized: DpSpring = DpSpring(stiffness = 280.0, dampingRatio = 0.82)

    /**
     * Preset: iosDefault.
     */
    public val iosDefault: DpSpring = DpSpring(stiffness = 210.0, dampingRatio = 0.86)

    /**
     * Preset: iosSnappy.
     */
    public val iosSnappy: DpSpring = DpSpring(stiffness = 420.0, dampingRatio = 0.78)

    /**
     * Preset: drawerSpring.
     */
    public val drawerSpring: DpSpring = DpSpring(stiffness = 240.0, dampingRatio = 0.92)

    /**
     * Preset: sheetSpring.
     */
    public val sheetSpring: DpSpring = DpSpring(stiffness = 200.0, dampingRatio = 0.88)

    /**
     * Preset: toggleSpring.
     */
    public val toggleSpring: DpSpring = DpSpring(stiffness = 600.0, dampingRatio = 0.7)

    /**
     * Preset: scrollSpring.
     */
    public val scrollSpring: DpSpring = DpSpring(stiffness = 150.0, dampingRatio = 1.0)

    /**
     * Preset: overshootSoft.
     */
    public val overshootSoft: DpSpring = DpSpring(stiffness = 170.0, dampingRatio = 0.62)

    /**
     * All presets by name.
     */
    public fun all(): Map<String, DpSpring> =
        mapOf(
            "gentle" to gentle,
            "wobbly" to wobbly,
            "stiff" to stiff,
            "slow" to slow,
            "molasses" to molasses,
            "snappy" to snappy,
            "bouncy" to bouncy,
            "noBounce" to noBounce,
            "lowBounce" to lowBounce,
            "mediumBounce" to mediumBounce,
            "highBounce" to highBounce,
            "materialStandard" to materialStandard,
            "materialEmphasized" to materialEmphasized,
            "iosDefault" to iosDefault,
            "iosSnappy" to iosSnappy,
            "drawerSpring" to drawerSpring,
            "sheetSpring" to sheetSpring,
            "toggleSpring" to toggleSpring,
            "scrollSpring" to scrollSpring,
            "overshootSoft" to overshootSoft,
        )

    /**
     * Preset by name, or null.
     */
    public fun byName(name: String): DpSpring? = all()[name]
}
