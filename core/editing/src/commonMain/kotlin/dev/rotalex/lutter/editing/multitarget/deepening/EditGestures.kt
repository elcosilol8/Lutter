package dev.rotalex.lutter.editing.multitarget.deepening

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.sqrt

/**
 * One pointer sample in a gesture stream.
 */
public data class EdPointerSample(
    val pointerId: Int,
    val position: EdPoint,
    val timestampMs: Long,
    val pressure: Double = 1.0,
)

/**
 * Recognized gesture kinds on the editor canvas.
 */
public enum class EdGestureKind {
    TAP,
    DOUBLE_TAP,
    LONG_PRESS,
    DRAG,
    PINCH,
    ROTATE,
    SWIPE,
    MARQUEE,
}

/**
 * A recognized gesture with its geometry.
 */
public data class EdGesture(
    val kind: EdGestureKind,
    val start: EdPoint,
    val end: EdPoint,
    val durationMs: Long,
    val scale: Double = 1.0,
    val rotationDegrees: Double = 0.0,
    val velocity: EdPoint = EdPoint.ZERO,
) {
    /**
     * Travel distance of the gesture.
     */
    val distance: Double get() = start.distanceTo(end)

    /**
     * Dominant direction name for swipes.
     */
    val direction: String
        get() {
            val dx = end.x - start.x
            val dy = end.y - start.y
            return if (abs(dx) >= abs(dy)) {
                if (dx >= 0) "right" else "left"
            } else {
                if (dy >= 0) "down" else "up"
            }
        }
}

/**
 * Gesture recognition over pointer sample streams.
 *
 * Recognition is a pure function of the sample list, so recorded streams
 * replay identically in tests and on every platform.
 */
public object EdGestureRecognizer {
    /**
     * Recognizes a single-pointer gesture from its samples.
     */
    public fun recognizeSingle(
        samples: List<EdPointerSample>,
        tapMaxMs: Long = 250L,
        longPressMs: Long = 500L,
        dragThreshold: Double = 6.0,
        swipeVelocity: Double = 500.0,
    ): EdGesture? {
        if (samples.isEmpty()) return null
        val first = samples.first()
        val last = samples.last()
        val duration = last.timestampMs - first.timestampMs
        val distance = first.position.distanceTo(last.position)
        val velocity =
            EdDragMath.velocity(
                first.position,
                first.timestampMs,
                last.position,
                last.timestampMs,
            )
        val speed = sqrt(velocity.x * velocity.x + velocity.y * velocity.y)
        val kind =
            when {
                distance < dragThreshold && duration >= longPressMs -> {
                    EdGestureKind.LONG_PRESS
                }

                distance < dragThreshold && duration <= tapMaxMs -> {
                    EdGestureKind.TAP
                }

                speed >= swipeVelocity && distance >= 48.0 -> {
                    EdGestureKind.SWIPE
                }

                distance >= dragThreshold -> {
                    EdGestureKind.DRAG
                }

                else -> {
                    EdGestureKind.TAP
                }
            }
        return EdGesture(
            kind = kind,
            start = first.position,
            end = last.position,
            durationMs = duration,
            velocity = velocity,
        )
    }

    /**
     * True when two taps form a double tap: close in time and space.
     */
    public fun isDoubleTap(
        first: EdGesture,
        second: EdGesture,
        firstEndMs: Long,
        secondStartMs: Long,
        maxGapMs: Long = 350L,
        maxDistance: Double = 40.0,
    ): Boolean {
        if (first.kind != EdGestureKind.TAP || second.kind != EdGestureKind.TAP) {
            return false
        }
        return secondStartMs - firstEndMs <= maxGapMs &&
            first.end.distanceTo(second.start) <= maxDistance
    }

    /**
     * Recognizes a two-pointer pinch or rotate from start and end samples
     * of both pointers.
     */
    public fun recognizeTwoPointer(
        firstStart: EdPoint,
        secondStart: EdPoint,
        firstEnd: EdPoint,
        secondEnd: EdPoint,
        durationMs: Long,
    ): EdGesture {
        val startDistance = firstStart.distanceTo(secondStart)
        val endDistance = firstEnd.distanceTo(secondEnd)
        val scale = EdDragMath.pinchScale(startDistance, endDistance)
        val startAngle = angleBetween(firstStart, secondStart)
        val endAngle = angleBetween(firstEnd, secondEnd)
        var rotation = endAngle - startAngle
        while (rotation > 180.0) rotation -= 360.0
        while (rotation < -180.0) rotation += 360.0
        val kind =
            if (abs(rotation) > 12.0 && abs(scale - 1.0) < 0.08) {
                EdGestureKind.ROTATE
            } else {
                EdGestureKind.PINCH
            }
        return EdGesture(
            kind = kind,
            start = firstStart.midpoint(secondStart),
            end = firstEnd.midpoint(secondEnd),
            durationMs = durationMs,
            scale = scale,
            rotationDegrees = rotation,
        )
    }

    private fun angleBetween(
        first: EdPoint,
        second: EdPoint,
    ): Double = atan2(second.y - first.y, second.x - first.x) * 180.0 / 3.141592653589793

    /**
     * Marquee rectangle from a drag gesture.
     */
    public fun marqueeRect(gesture: EdGesture): EdRect = EdRect.fromCorners(gesture.start, gesture.end)

    /**
     * Path length of a sample stream, summing segment distances.
     */
    public fun pathLength(samples: List<EdPointerSample>): Double {
        var total = 0.0
        for (index in 1 until samples.size) {
            total +=
                samples[index - 1]
                    .position
                    .distanceTo(samples[index].position)
        }
        return total
    }

    /**
     * Straightness of a path: endpoint distance over path length.
     * One is a straight line; lower values curve.
     */
    public fun straightness(samples: List<EdPointerSample>): Double {
        if (samples.size < 2) return 1.0
        val length = pathLength(samples)
        if (length == 0.0) return 1.0
        return samples
            .first()
            .position
            .distanceTo(samples.last().position) / length
    }

    /**
     * Simplifies a path with the Ramer-Douglas-Peucker algorithm at
     * [epsilon] tolerance, for freehand annotation strokes.
     */
    public fun simplifyPath(
        points: List<EdPoint>,
        epsilon: Double,
    ): List<EdPoint> {
        if (points.size < 3) return points
        var maxDistance = 0.0
        var splitIndex = 0
        val first = points.first()
        val last = points.last()
        for (index in 1 until points.size - 1) {
            val distance = perpendicularDistance(points[index], first, last)
            if (distance > maxDistance) {
                maxDistance = distance
                splitIndex = index
            }
        }
        return if (maxDistance > epsilon) {
            val left = simplifyPath(points.subList(0, splitIndex + 1), epsilon)
            val right = simplifyPath(points.subList(splitIndex, points.size), epsilon)
            left.dropLast(1) + right
        } else {
            listOf(first, last)
        }
    }

    private fun perpendicularDistance(
        point: EdPoint,
        lineStart: EdPoint,
        lineEnd: EdPoint,
    ): Double {
        val dx = lineEnd.x - lineStart.x
        val dy = lineEnd.y - lineStart.y
        val length = sqrt(dx * dx + dy * dy)
        if (length == 0.0) return point.distanceTo(lineStart)
        val numerator =
            abs(
                dy * point.x - dx * point.y +
                    lineEnd.x * lineStart.y - lineEnd.y * lineStart.x,
            )
        return numerator / length
    }

    /**
     * Resamples a path to evenly spaced points every [spacing] pixels.
     */
    public fun resamplePath(
        points: List<EdPoint>,
        spacing: Double,
    ): List<EdPoint> {
        if (points.size < 2 || spacing <= 0.0) return points
        val result = mutableListOf(points.first())
        var carry = 0.0
        for (index in 1 until points.size) {
            var segmentStart = points[index - 1]
            val segmentEnd = points[index]
            var segmentLength = segmentStart.distanceTo(segmentEnd)
            while (carry + segmentLength >= spacing && segmentLength > 0.0) {
                val fraction = (spacing - carry) / segmentLength
                val next = segmentStart.lerp(segmentEnd, fraction)
                result.add(next)
                segmentStart = next
                segmentLength = segmentStart.distanceTo(segmentEnd)
                carry = 0.0
            }
            carry += segmentLength
        }
        if (result.last() != points.last()) {
            result.add(points.last())
        }
        return result
    }

    /**
     * Bounding box of a gesture path.
     */
    public fun pathBounds(samples: List<EdPointerSample>): EdRect? =
        EdRect.boundingBoxOfPoints(samples.map { it.position })

    /**
     * Peak speed in a sample stream, pixels per second.
     */
    public fun peakSpeed(samples: List<EdPointerSample>): Double {
        var peak = 0.0
        for (index in 1 until samples.size) {
            val velocity =
                EdDragMath.velocity(
                    samples[index - 1].position,
                    samples[index - 1].timestampMs,
                    samples[index].position,
                    samples[index].timestampMs,
                )
            val speed = sqrt(velocity.x * velocity.x + velocity.y * velocity.y)
            peak = max(peak, speed)
        }
        return peak
    }
}
