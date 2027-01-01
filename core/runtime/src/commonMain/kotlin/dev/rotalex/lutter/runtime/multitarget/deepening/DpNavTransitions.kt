package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * Transition description as data: the host interprets it with its
 * own animation system, and [DpTransitionSampler] can sample it
 * deterministically for previews and tests.
 */
public data class DpNavTransitionSpec(
    public val name: String,
    public val durationMs: Long = 300L,
    public val curve: DpCurve = DpCurve.FastOutSlowIn,
    public val enterFromX: Double = 0.0,
    public val enterFromY: Double = 0.0,
    public val enterFromAlpha: Double = 1.0,
    public val enterFromScale: Double = 1.0,
    public val exitToX: Double = 0.0,
    public val exitToY: Double = 0.0,
    public val exitToAlpha: Double = 1.0,
    public val exitToScale: Double = 1.0,
    public val dimAmount: Double = 0.0,
    public val parallaxFactor: Double = 0.0,
) {
    /**
     * Reversed spec for pop navigation.
     */
    public fun reversed(): DpNavTransitionSpec =
        copy(
            name = name + "Reverse",
            enterFromX = -exitToX,
            enterFromY = -exitToY,
            enterFromAlpha = exitToAlpha,
            enterFromScale = exitToScale,
            exitToX = -enterFromX,
            exitToY = -enterFromY,
            exitToAlpha = enterFromAlpha,
            exitToScale = enterFromScale,
        )

    /**
     * Same spec with a different duration.
     */
    public fun withDuration(durationMs: Long): DpNavTransitionSpec = copy(durationMs = durationMs)

    public companion object {
        /**
         * No animation.
         */
        public val None: DpNavTransitionSpec = DpNavTransitionSpec("none", 0L)
    }
}

/**
 * Sampled transform for one side of a transition.
 */
public data class DpTransitionFrame(
    public val offsetXFraction: Double,
    public val offsetYFraction: Double,
    public val alpha: Double,
    public val scale: Double,
    public val dim: Double,
    public val progress: Double,
)

/**
 * Samples transition specs at arbitrary times.
 */
public object DpTransitionSampler {
    /**
     * Entering screen frame at [elapsedMs].
     */
    public fun enterFrame(
        spec: DpNavTransitionSpec,
        elapsedMs: Long,
    ): DpTransitionFrame {
        val progress = progress(spec, elapsedMs)
        val eased = spec.curve.transform(progress)
        return DpTransitionFrame(
            offsetXFraction = DpMath.lerp(spec.enterFromX, 0.0, eased),
            offsetYFraction = DpMath.lerp(spec.enterFromY, 0.0, eased),
            alpha = DpMath.lerp(spec.enterFromAlpha, 1.0, eased),
            scale = DpMath.lerp(spec.enterFromScale, 1.0, eased),
            dim = 0.0,
            progress = progress,
        )
    }

    /**
     * Exiting screen frame at [elapsedMs], including parallax and dim.
     */
    public fun exitFrame(
        spec: DpNavTransitionSpec,
        elapsedMs: Long,
    ): DpTransitionFrame {
        val progress = progress(spec, elapsedMs)
        val eased = spec.curve.transform(progress)
        val parallaxX =
            if (spec.parallaxFactor > 0.0) {
                -spec.enterFromX * spec.parallaxFactor * eased
            } else {
                DpMath.lerp(0.0, spec.exitToX, eased)
            }
        val parallaxY =
            if (spec.parallaxFactor > 0.0) {
                -spec.enterFromY * spec.parallaxFactor * eased
            } else {
                DpMath.lerp(0.0, spec.exitToY, eased)
            }
        return DpTransitionFrame(
            offsetXFraction = parallaxX,
            offsetYFraction = parallaxY,
            alpha = DpMath.lerp(1.0, spec.exitToAlpha, eased),
            scale = DpMath.lerp(1.0, spec.exitToScale, eased),
            dim = spec.dimAmount * eased,
            progress = progress,
        )
    }

    private fun progress(
        spec: DpNavTransitionSpec,
        elapsedMs: Long,
    ): Double =
        if (spec.durationMs <= 0L) {
            1.0
        } else {
            (elapsedMs.toDouble() / spec.durationMs).coerceIn(0.0, 1.0)
        }

    /**
     * True when the transition finished by [elapsedMs].
     */
    public fun isFinished(
        spec: DpNavTransitionSpec,
        elapsedMs: Long,
    ): Boolean = elapsedMs >= spec.durationMs

    /**
     * Interpolates between two specs (for gesture-driven transitions
     * blending toward a target spec).
     */
    public fun blend(
        first: DpNavTransitionSpec,
        second: DpNavTransitionSpec,
        fraction: Double,
    ): DpNavTransitionSpec {
        val t = DpMath.clamp01(fraction)

        fun mix(
            a: Double,
            b: Double,
        ): Double = DpMath.lerp(a, b, t)
        return DpNavTransitionSpec(
            name = first.name + "To" + second.name,
            durationMs =
                DpMath
                    .lerp(
                        first.durationMs.toDouble(),
                        second.durationMs.toDouble(),
                        t,
                    ).toLong(),
            curve = if (t < 0.5) first.curve else second.curve,
            enterFromX = mix(first.enterFromX, second.enterFromX),
            enterFromY = mix(first.enterFromY, second.enterFromY),
            enterFromAlpha = mix(first.enterFromAlpha, second.enterFromAlpha),
            enterFromScale = mix(first.enterFromScale, second.enterFromScale),
            exitToX = mix(first.exitToX, second.exitToX),
            exitToY = mix(first.exitToY, second.exitToY),
            exitToAlpha = mix(first.exitToAlpha, second.exitToAlpha),
            exitToScale = mix(first.exitToScale, second.exitToScale),
            dimAmount = mix(first.dimAmount, second.dimAmount),
            parallaxFactor = mix(first.parallaxFactor, second.parallaxFactor),
        )
    }
}

/**
 * Named transition presets. Offsets are fractions of the viewport.
 */
public object DpNavTransitions {
    /**
     * Preset: push.
     */
    public val push: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "push",
            durationMs = 300L,
            curve = DpCurve.FastOutSlowIn,
            enterFromX = 1.0,
            enterFromY = 0.0,
            enterFromAlpha = 1.0,
            enterFromScale = 1.0,
            exitToX = -0.3,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.15,
            parallaxFactor = 0.3,
        )

    /**
     * Preset: pop.
     */
    public val pop: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "pop",
            durationMs = 300L,
            curve = DpCurve.FastOutSlowIn,
            enterFromX = -0.3,
            enterFromY = 0.0,
            enterFromAlpha = 1.0,
            enterFromScale = 1.0,
            exitToX = 1.0,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: fade.
     */
    public val fade: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "fade",
            durationMs = 220L,
            curve = DpCurve.SineInOut,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: fadeThrough.
     */
    public val fadeThrough: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "fadeThrough",
            durationMs = 300L,
            curve = DpCurve.SineInOut,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 0.92,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: sharedAxisX.
     */
    public val sharedAxisX: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "sharedAxisX",
            durationMs = 300L,
            curve = DpCurve.Emphasized,
            enterFromX = 0.12,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 1.0,
            exitToX = -0.12,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: sharedAxisY.
     */
    public val sharedAxisY: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "sharedAxisY",
            durationMs = 300L,
            curve = DpCurve.Emphasized,
            enterFromX = 0.0,
            enterFromY = 0.12,
            enterFromAlpha = 0.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = -0.12,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: sharedAxisZ.
     */
    public val sharedAxisZ: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "sharedAxisZ",
            durationMs = 300L,
            curve = DpCurve.Emphasized,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 0.85,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.1,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: modal.
     */
    public val modal: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "modal",
            durationMs = 350L,
            curve = DpCurve.Decelerated,
            enterFromX = 0.0,
            enterFromY = 1.0,
            enterFromAlpha = 1.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 0.96,
            dimAmount = 0.4,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: modalDismiss.
     */
    public val modalDismiss: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "modalDismiss",
            durationMs = 300L,
            curve = DpCurve.Accelerated,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 1.0,
            enterFromScale = 0.96,
            exitToX = 0.0,
            exitToY = 1.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: tabSwitch.
     */
    public val tabSwitch: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "tabSwitch",
            durationMs = 200L,
            curve = DpCurve.SineInOut,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 0.98,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: slideUp.
     */
    public val slideUp: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "slideUp",
            durationMs = 320L,
            curve = DpCurve.Decelerated,
            enterFromX = 0.0,
            enterFromY = 0.25,
            enterFromAlpha = 0.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = -0.05,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: slideDown.
     */
    public val slideDown: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "slideDown",
            durationMs = 320L,
            curve = DpCurve.Decelerated,
            enterFromX = 0.0,
            enterFromY = -0.25,
            enterFromAlpha = 0.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = 0.05,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: zoomIn.
     */
    public val zoomIn: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "zoomIn",
            durationMs = 280L,
            curve = DpCurve.Emphasized,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 0.8,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.05,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: zoomOut.
     */
    public val zoomOut: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "zoomOut",
            durationMs = 280L,
            curve = DpCurve.Emphasized,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 1.08,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 0.92,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: drawer.
     */
    public val drawer: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "drawer",
            durationMs = 260L,
            curve = DpCurve.Decelerated,
            enterFromX = -1.0,
            enterFromY = 0.0,
            enterFromAlpha = 1.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.5,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: bottomSheet.
     */
    public val bottomSheet: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "bottomSheet",
            durationMs = 380L,
            curve = DpCurve.Decelerated,
            enterFromX = 0.0,
            enterFromY = 1.0,
            enterFromAlpha = 1.0,
            enterFromScale = 1.0,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.45,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: snackbar.
     */
    public val snackbar: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "snackbar",
            durationMs = 240L,
            curve = DpCurve.Decelerated,
            enterFromX = 0.0,
            enterFromY = 0.4,
            enterFromAlpha = 0.0,
            enterFromScale = 0.95,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: dialog.
     */
    public val dialog: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "dialog",
            durationMs = 200L,
            curve = DpCurve.Decelerated,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 0.9,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 1.0,
            exitToScale = 1.0,
            dimAmount = 0.5,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: heroExpand.
     */
    public val heroExpand: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "heroExpand",
            durationMs = 420L,
            curve = DpCurve.Emphasized,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.4,
            enterFromScale = 0.6,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 1.0,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * Preset: cardFlip.
     */
    public val cardFlip: DpNavTransitionSpec =
        DpNavTransitionSpec(
            name = "cardFlip",
            durationMs = 450L,
            curve = DpCurve.SineInOut,
            enterFromX = 0.0,
            enterFromY = 0.0,
            enterFromAlpha = 0.0,
            enterFromScale = 0.9,
            exitToX = 0.0,
            exitToY = 0.0,
            exitToAlpha = 0.0,
            exitToScale = 0.9,
            dimAmount = 0.0,
            parallaxFactor = 0.0,
        )

    /**
     * All presets by name.
     */
    public fun all(): Map<String, DpNavTransitionSpec> =
        mapOf(
            "push" to push,
            "pop" to pop,
            "fade" to fade,
            "fadeThrough" to fadeThrough,
            "sharedAxisX" to sharedAxisX,
            "sharedAxisY" to sharedAxisY,
            "sharedAxisZ" to sharedAxisZ,
            "modal" to modal,
            "modalDismiss" to modalDismiss,
            "tabSwitch" to tabSwitch,
            "slideUp" to slideUp,
            "slideDown" to slideDown,
            "zoomIn" to zoomIn,
            "zoomOut" to zoomOut,
            "drawer" to drawer,
            "bottomSheet" to bottomSheet,
            "snackbar" to snackbar,
            "dialog" to dialog,
            "heroExpand" to heroExpand,
            "cardFlip" to cardFlip,
        )

    /**
     * Preset by name, or null.
     */
    public fun byName(name: String): DpNavTransitionSpec? = all()[name]
}

/**
 * Shared-element transition planning: interpolates a rect (and
 * corner radius, alpha) between its position on the exiting screen
 * and its position on the entering screen.
 */
public data class DpSharedElement(
    public val id: String,
    public val fromRect: MtRect,
    public val toRect: MtRect,
    public val fromCornerRadius: Double = 0.0,
    public val toCornerRadius: Double = 0.0,
    public val fromAlpha: Double = 1.0,
    public val toAlpha: Double = 1.0,
) {
    /**
     * Interpolated rect at eased [fraction].
     */
    public fun rectAt(fraction: Double): MtRect {
        val t = DpMath.clamp01(fraction)
        return MtRect(
            left = DpMath.lerp(fromRect.left, toRect.left, t),
            top = DpMath.lerp(fromRect.top, toRect.top, t),
            right = DpMath.lerp(fromRect.right, toRect.right, t),
            bottom = DpMath.lerp(fromRect.bottom, toRect.bottom, t),
        )
    }

    /**
     * Interpolated corner radius at [fraction].
     */
    public fun cornerRadiusAt(fraction: Double): Double =
        DpMath.lerp(fromCornerRadius, toCornerRadius, DpMath.clamp01(fraction))

    /**
     * Interpolated alpha at [fraction].
     */
    public fun alphaAt(fraction: Double): Double = DpMath.lerp(fromAlpha, toAlpha, DpMath.clamp01(fraction))

    /**
     * Arc path midpoint: shared elements often travel along a slight
     * arc; this returns the rect center offset perpendicular to the
     * travel direction by [arcHeight] scaled by sin(pi * fraction).
     */
    public fun arcCenterAt(
        fraction: Double,
        arcHeight: Double,
    ): MtOffset {
        val t = DpMath.clamp01(fraction)
        val rect = rectAt(t)
        val center = rect.center
        val dx = toRect.center.x - fromRect.center.x
        val dy = toRect.center.y - fromRect.center.y
        val length = kotlin.math.sqrt(dx * dx + dy * dy)
        if (length == 0.0) return center
        val lift = kotlin.math.sin(kotlin.math.PI * t) * arcHeight
        return MtOffset(
            center.x + (-dy / length) * lift,
            center.y + (dx / length) * lift,
        )
    }
}

/**
 * Predictive-back gesture state: maps drag progress to transition
 * sampling and decides commit versus cancel on release.
 */
public class DpPredictiveBack(
    public val spec: DpNavTransitionSpec = DpNavTransitions.pop,
    public val commitThreshold: Double = 0.35,
    public val flingVelocityThreshold: Double = 800.0,
) {
    /**
     * Current drag progress in the unit interval.
     */
    public var progress: Double = 0.0
        private set

    /**
     * Updates progress from drag distance over viewport width.
     */
    public fun onDrag(
        distance: Double,
        viewportWidth: Double,
    ) {
        progress =
            if (viewportWidth <= 0.0) {
                0.0
            } else {
                DpMath.clamp01(distance / viewportWidth)
            }
    }

    /**
     * Frame for the entering (previous) screen at current progress.
     */
    public fun enterFrame(): DpTransitionFrame =
        DpTransitionSampler.enterFrame(
            spec,
            (progress * spec.durationMs).toLong(),
        )

    /**
     * Frame for the exiting (current) screen at current progress.
     */
    public fun exitFrame(): DpTransitionFrame =
        DpTransitionSampler.exitFrame(
            spec,
            (progress * spec.durationMs).toLong(),
        )

    /**
     * True when release should commit the back navigation, by
     * progress or by fling velocity toward commit.
     */
    public fun shouldCommit(releaseVelocity: Double): Boolean =
        progress >= commitThreshold || releaseVelocity >= flingVelocityThreshold

    /**
     * Resets progress.
     */
    public fun reset() {
        progress = 0.0
    }
}
