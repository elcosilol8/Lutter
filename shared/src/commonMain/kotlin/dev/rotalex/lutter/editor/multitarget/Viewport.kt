package dev.rotalex.lutter.editor.multitarget

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Canvas viewport transform: scale plus translation (pending idea 8).
 *
 * Screen point = canvas point * scale + offset. All zoom operations keep
 * the canvas point under the anchor fixed on screen, which is what makes
 * pinch and wheel zoom feel attached to the content.
 */
public data class MtViewport(
    val scale: Double = 1.0,
    val offsetX: Double = 0.0,
    val offsetY: Double = 0.0,
) {
    init {
        require(scale > 0.0) { "scale must be positive" }
    }

    val offset: MtPoint get() = MtPoint(offsetX, offsetY)
    val zoomPercent: Double get() = scale * 100.0

    public fun canvasToScreen(point: MtPoint): MtPoint = MtPoint(point.x * scale + offsetX, point.y * scale + offsetY)

    public fun screenToCanvas(point: MtPoint): MtPoint =
        MtPoint((point.x - offsetX) / scale, (point.y - offsetY) / scale)

    public fun canvasToScreen(rect: MtRect): MtRect =
        MtRect(
            rect.left * scale + offsetX,
            rect.top * scale + offsetY,
            rect.width * scale,
            rect.height * scale,
        )

    public fun screenToCanvas(rect: MtRect): MtRect {
        val topLeft = screenToCanvas(rect.topLeft)
        return MtRect(topLeft.x, topLeft.y, rect.width / scale, rect.height / scale)
    }

    /** Converts a screen-space distance (hit tolerance) to canvas units. */
    public fun screenDistanceToCanvas(distance: Double): Double = distance / scale

    /** Converts a canvas distance to screen pixels. */
    public fun canvasDistanceToScreen(distance: Double): Double = distance * scale

    public fun panBy(
        dxScreen: Double,
        dyScreen: Double,
    ): MtViewport = copy(offsetX = offsetX + dxScreen, offsetY = offsetY + dyScreen)

    public fun panBy(deltaScreen: MtPoint): MtViewport = panBy(deltaScreen.x, deltaScreen.y)

    /**
     * Zooms to [newScale] keeping the canvas point under [anchorScreen]
     * fixed. Scale is clamped to the supported range.
     */
    public fun zoomTo(
        newScale: Double,
        anchorScreen: MtPoint,
    ): MtViewport {
        val clamped = newScale.coerceIn(MIN_SCALE, MAX_SCALE)
        val anchorCanvas = screenToCanvas(anchorScreen)
        return MtViewport(
            scale = clamped,
            offsetX = anchorScreen.x - anchorCanvas.x * clamped,
            offsetY = anchorScreen.y - anchorCanvas.y * clamped,
        )
    }

    /** Multiplies scale by [factor] around [anchorScreen]. */
    public fun zoomBy(
        factor: Double,
        anchorScreen: MtPoint,
    ): MtViewport = zoomTo(scale * factor, anchorScreen)

    /** Zooms one step in or out around [anchorScreen]. */
    public fun zoomStep(
        direction: Int,
        anchorScreen: MtPoint,
    ): MtViewport {
        val factor = if (direction >= 0) STEP_FACTOR else 1.0 / STEP_FACTOR
        return zoomBy(factor, anchorScreen)
    }

    /** Next preset zoom level above the current scale, around the anchor. */
    public fun zoomToNextPreset(anchorScreen: MtPoint): MtViewport {
        val next = PRESET_SCALES.firstOrNull { it > scale + 0.001 } ?: MAX_SCALE
        return zoomTo(next, anchorScreen)
    }

    /** Previous preset zoom level below the current scale. */
    public fun zoomToPreviousPreset(anchorScreen: MtPoint): MtViewport {
        val previous = PRESET_SCALES.lastOrNull { it < scale - 0.001 } ?: MIN_SCALE
        return zoomTo(previous, anchorScreen)
    }

    val isAtMinZoom: Boolean get() = scale <= MIN_SCALE + 0.0001
    val isAtMaxZoom: Boolean get() = scale >= MAX_SCALE - 0.0001
    val isActualSize: Boolean get() = abs(scale - 1.0) < 0.0001

    /**
     * Fits [content] inside [viewSize] with [padding] screen pixels,
     * centering it. Never zooms past actual size unless [allowUpscale].
     */
    public fun zoomToFit(
        content: MtRect,
        viewSize: MtSize,
        padding: Double = 32.0,
        allowUpscale: Boolean = false,
    ): MtViewport {
        if (content.isEmpty || viewSize.isEmpty) return this
        val available =
            MtSize(
                max(1.0, viewSize.width - padding * 2),
                max(1.0, viewSize.height - padding * 2),
            )
        var fitScale = content.size.scaleToFit(available)
        if (!allowUpscale) fitScale = min(fitScale, 1.0)
        fitScale = fitScale.coerceIn(MIN_SCALE, MAX_SCALE)
        val center = content.center
        return MtViewport(
            scale = fitScale,
            offsetX = viewSize.width / 2.0 - center.x * fitScale,
            offsetY = viewSize.height / 2.0 - center.y * fitScale,
        )
    }

    /** Centers [content] at the current scale. */
    public fun centerOn(
        content: MtRect,
        viewSize: MtSize,
    ): MtViewport =
        MtViewport(
            scale = scale,
            offsetX = viewSize.width / 2.0 - content.centerX * scale,
            offsetY = viewSize.height / 2.0 - content.centerY * scale,
        )

    /** Centers a canvas point in the view at the current scale. */
    public fun centerOn(
        point: MtPoint,
        viewSize: MtSize,
    ): MtViewport =
        MtViewport(
            scale = scale,
            offsetX = viewSize.width / 2.0 - point.x * scale,
            offsetY = viewSize.height / 2.0 - point.y * scale,
        )

    /**
     * Ensures [content] is visible, panning the minimum amount. When the
     * content is larger than the view, its top-left is aligned with margin.
     */
    public fun ensureVisible(
        content: MtRect,
        viewSize: MtSize,
        margin: Double = 24.0,
    ): MtViewport {
        val screen = canvasToScreen(content)
        var dx = 0.0
        var dy = 0.0
        if (screen.width + margin * 2 >= viewSize.width) {
            dx = margin - screen.left
        } else if (screen.left < margin) {
            dx = margin - screen.left
        } else if (screen.right > viewSize.width - margin) {
            dx = viewSize.width - margin - screen.right
        }
        if (screen.height + margin * 2 >= viewSize.height) {
            dy = margin - screen.top
        } else if (screen.top < margin) {
            dy = margin - screen.top
        } else if (screen.bottom > viewSize.height - margin) {
            dy = viewSize.height - margin - screen.bottom
        }
        return panBy(dx, dy)
    }

    /** Visible canvas rect for a view of [viewSize] screen pixels. */
    public fun visibleCanvasRect(viewSize: MtSize): MtRect =
        screenToCanvas(MtRect(0.0, 0.0, viewSize.width, viewSize.height))

    /** True when [rect] intersects the visible canvas area. */
    public fun isVisible(
        rect: MtRect,
        viewSize: MtSize,
    ): Boolean = rect.intersects(visibleCanvasRect(viewSize))

    /**
     * Clamps panning so at least [keepVisible] screen pixels of [content]
     * stay in view; prevents losing the canvas entirely.
     */
    public fun clampPan(
        content: MtRect,
        viewSize: MtSize,
        keepVisible: Double = 80.0,
    ): MtViewport {
        val screen = canvasToScreen(content)
        var dx = 0.0
        var dy = 0.0
        if (screen.right < keepVisible) dx = keepVisible - screen.right
        if (screen.left > viewSize.width - keepVisible) {
            dx = viewSize.width - keepVisible - screen.left
        }
        if (screen.bottom < keepVisible) dy = keepVisible - screen.bottom
        if (screen.top > viewSize.height - keepVisible) {
            dy = viewSize.height - keepVisible - screen.top
        }
        return panBy(dx, dy)
    }

    /** Interpolates toward [other] for animated zoom transitions. */
    public fun lerp(
        other: MtViewport,
        fraction: Double,
    ): MtViewport {
        val t = fraction.coerceIn(0.0, 1.0)
        val logScale = ln(scale) + (ln(other.scale) - ln(scale)) * t
        return MtViewport(
            scale = kotlin.math.exp(logScale),
            offsetX = offsetX + (other.offsetX - offsetX) * t,
            offsetY = offsetY + (other.offsetY - offsetY) * t,
        )
    }

    /** Encodes for persistence as "scale,offsetX,offsetY". */
    public fun encode(): String =
        mtRoundTo(scale, 4).toString() + "," +
            mtRoundTo(offsetX, 2).toString() + "," +
            mtRoundTo(offsetY, 2).toString()

    public companion object {
        public const val MIN_SCALE: Double = 0.05
        public const val MAX_SCALE: Double = 16.0
        public const val STEP_FACTOR: Double = 1.25
        public val PRESET_SCALES: List<Double> =
            listOf(0.1, 0.25, 0.5, 0.75, 1.0, 1.5, 2.0, 3.0, 4.0, 6.0, 8.0, 12.0, 16.0)
        public val IDENTITY: MtViewport = MtViewport()

        /** Decodes [encode] output; malformed input yields identity. */
        public fun decode(text: String): MtViewport {
            val parts = text.split(",").map { it.trim().toDoubleOrNull() }
            if (parts.size != 3 || parts.any { it == null }) return IDENTITY
            val scale = parts[0]!!.coerceIn(MIN_SCALE, MAX_SCALE)
            return MtViewport(scale, parts[1]!!, parts[2]!!)
        }
    }
}

/** Phase of a pinch or pan gesture. */
public enum class MtGesturePhase { IDLE, TRACKING, ENDED, CANCELLED }

/**
 * Pinch-zoom gesture state machine (pending idea 8).
 *
 * Feed it the two pointer positions on every move event; it derives scale
 * from the change in pointer distance and pan from the centroid movement,
 * applying both around the centroid so content sticks to the fingers.
 * Single-pointer pan uses the same machine with one pointer.
 */
public data class MtPinchGesture(
    val phase: MtGesturePhase = MtGesturePhase.IDLE,
    val startViewport: MtViewport = MtViewport.IDENTITY,
    val startCentroid: MtPoint = MtPoint.ZERO,
    val startDistance: Double = 0.0,
    val pointerCount: Int = 0,
    val lastCentroid: MtPoint = MtPoint.ZERO,
    val lastDistance: Double = 0.0,
    val movedDistance: Double = 0.0,
) {
    val isTracking: Boolean get() = phase == MtGesturePhase.TRACKING
    val isPinch: Boolean get() = pointerCount >= 2

    /** Starts tracking with one or two pointers at their screen positions. */
    public fun begin(
        viewport: MtViewport,
        pointers: List<MtPoint>,
    ): MtPinchGesture {
        require(pointers.isNotEmpty()) { "gesture needs at least one pointer" }
        val centroid = centroidOf(pointers)
        val distance =
            if (pointers.size >= 2) {
                pointers[0].distanceTo(pointers[1])
            } else {
                0.0
            }
        return MtPinchGesture(
            phase = MtGesturePhase.TRACKING,
            startViewport = viewport,
            startCentroid = centroid,
            startDistance = distance,
            pointerCount = pointers.size,
            lastCentroid = centroid,
            lastDistance = distance,
            movedDistance = 0.0,
        )
    }

    /**
     * Applies the current pointer positions, returning the new gesture and
     * viewport. Scale is computed from the gesture start, not incrementally,
     * so jitter does not accumulate. A pointer count change re-anchors the
     * gesture at the current viewport to avoid a jump.
     */
    public fun update(
        currentViewport: MtViewport,
        pointers: List<MtPoint>,
    ): Pair<MtPinchGesture, MtViewport> {
        if (!isTracking || pointers.isEmpty()) return this to currentViewport
        if (pointers.size != pointerCount) {
            val reanchored = begin(currentViewport, pointers)
            return reanchored.copy(movedDistance = movedDistance) to currentViewport
        }
        val centroid = centroidOf(pointers)
        val distance =
            if (pointers.size >= 2) {
                pointers[0].distanceTo(pointers[1])
            } else {
                0.0
            }
        val scaleFactor =
            if (isPinch && startDistance > 1.0 && distance > 1.0) {
                distance / startDistance
            } else {
                1.0
            }
        val zoomed = startViewport.zoomBy(scaleFactor, startCentroid)
        val panDelta = centroid - startCentroid
        val result = zoomed.panBy(panDelta)
        val next =
            copy(
                lastCentroid = centroid,
                lastDistance = distance,
                movedDistance = movedDistance + centroid.distanceTo(lastCentroid),
            )
        return next to result
    }

    public fun end(): MtPinchGesture = copy(phase = MtGesturePhase.ENDED)

    public fun cancel(): MtPinchGesture = copy(phase = MtGesturePhase.CANCELLED)

    /** Total scale change since the gesture began. */
    val scaleChange: Double
        get() =
            if (startDistance > 1.0 && lastDistance > 1.0) {
                lastDistance / startDistance
            } else {
                1.0
            }

    /** True when the gesture moved enough to suppress a click on release. */
    val suppressesClick: Boolean
        get() =
            movedDistance > CLICK_SLOP ||
                kotlin.math.abs(scaleChange - 1.0) > 0.05

    public companion object {
        public const val CLICK_SLOP: Double = 6.0

        public fun centroidOf(pointers: List<MtPoint>): MtPoint {
            if (pointers.isEmpty()) return MtPoint.ZERO
            var x = 0.0
            var y = 0.0
            for (pointer in pointers) {
                x += pointer.x
                y += pointer.y
            }
            return MtPoint(x / pointers.size, y / pointers.size)
        }
    }
}

/**
 * Wheel zoom interpretation: ctrl or command wheel zooms, plain wheel pans,
 * shift wheel pans horizontally. Trackpad pinch arrives as ctrl wheel with
 * small deltas, so the factor is exponential in delta for smoothness.
 */
public object MtWheelZoom {
    /** Zoom factor for a wheel delta; positive delta zooms out. */
    public fun factorForDelta(
        deltaY: Double,
        lineMode: Boolean = false,
    ): Double {
        val normalized = if (lineMode) deltaY * 16.0 else deltaY
        return 0.998.pow(normalized)
    }

    /** Applies a wheel event to [viewport] at [anchorScreen]. */
    public fun apply(
        viewport: MtViewport,
        anchorScreen: MtPoint,
        deltaX: Double,
        deltaY: Double,
        zoomModifier: Boolean,
        horizontalModifier: Boolean = false,
    ): MtViewport =
        when {
            zoomModifier -> viewport.zoomBy(factorForDelta(deltaY), anchorScreen)
            horizontalModifier -> viewport.panBy(-deltaY, 0.0)
            else -> viewport.panBy(-deltaX, -deltaY)
        }
}

/**
 * Double-tap zoom toggle: first double-tap zooms to [targetScale] around
 * the tap, the next returns to the previous viewport.
 */
public data class MtDoubleTapZoom(
    val savedViewport: MtViewport? = null,
    val targetScale: Double = 2.0,
) {
    public fun toggle(
        current: MtViewport,
        tapScreen: MtPoint,
    ): Pair<MtDoubleTapZoom, MtViewport> {
        val saved = savedViewport
        return if (saved != null && abs(current.scale - targetScale) < 0.01) {
            copy(savedViewport = null) to saved
        } else {
            copy(savedViewport = current) to current.zoomTo(targetScale, tapScreen)
        }
    }
}

/**
 * Kinetic pan inertia: after a fling, velocity decays exponentially and
 * the viewport keeps panning until it falls below a threshold.
 */
public data class MtPanInertia(
    val velocityX: Double = 0.0,
    val velocityY: Double = 0.0,
) {
    val speed: Double get() = kotlin.math.sqrt(velocityX * velocityX + velocityY * velocityY)
    val isMoving: Boolean get() = speed > MIN_SPEED

    /** Advances one frame of [dtSeconds], returning inertia and pan delta. */
    public fun step(dtSeconds: Double): Pair<MtPanInertia, MtPoint> {
        if (!isMoving || dtSeconds <= 0.0) return MtPanInertia() to MtPoint.ZERO
        val decay = DECAY_PER_SECOND.pow(dtSeconds)
        val delta = MtPoint(velocityX * dtSeconds, velocityY * dtSeconds)
        return MtPanInertia(velocityX * decay, velocityY * decay) to delta
    }

    public companion object {
        public const val MIN_SPEED: Double = 12.0
        public const val DECAY_PER_SECOND: Double = 0.02

        /** Builds inertia from recent pointer samples, newest last. */
        public fun fromSamples(samples: List<Pair<MtPoint, Double>>): MtPanInertia {
            if (samples.size < 2) return MtPanInertia()
            val first = samples.first()
            val last = samples.last()
            val dt = last.second - first.second
            if (dt <= 0.001) return MtPanInertia()
            return MtPanInertia(
                velocityX = (last.first.x - first.first.x) / dt,
                velocityY = (last.first.y - first.first.y) / dt,
            )
        }
    }
}
