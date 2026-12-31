package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * Cubic Bezier path segment.
 */
public data class DpCubicSegment(
    public val from: MtOffset,
    public val control1: MtOffset,
    public val control2: MtOffset,
    public val to: MtOffset,
) {
    /**
     * Point at parameter [t].
     */
    public fun pointAt(t: Double): MtOffset {
        val u = 1.0 - t
        val a = u * u * u
        val b = 3.0 * u * u * t
        val c = 3.0 * u * t * t
        val d = t * t * t
        return MtOffset(
            a * from.x + b * control1.x + c * control2.x + d * to.x,
            a * from.y + b * control1.y + c * control2.y + d * to.y,
        )
    }

    /**
     * Tangent vector at [t] (not normalized).
     */
    public fun tangentAt(t: Double): MtOffset {
        val u = 1.0 - t
        return MtOffset(
            3.0 * u * u * (control1.x - from.x) +
                6.0 * u * t * (control2.x - control1.x) +
                3.0 * t * t * (to.x - control2.x),
            3.0 * u * u * (control1.y - from.y) +
                6.0 * u * t * (control2.y - control1.y) +
                3.0 * t * t * (to.y - control2.y),
        )
    }

    /**
     * Approximate arc length by subdivision.
     */
    public fun length(samples: Int = 32): Double {
        var total = 0.0
        var previous = pointAt(0.0)
        for (i in 1..samples) {
            val point = pointAt(i.toDouble() / samples)
            total += point.distanceTo(previous)
            previous = point
        }
        return total
    }

    /**
     * Splits at [t] into two segments (de Casteljau).
     */
    public fun split(t: Double): Pair<DpCubicSegment, DpCubicSegment> {
        fun mix(
            a: MtOffset,
            b: MtOffset,
        ): MtOffset = a.lerpTo(b, t)
        val ab = mix(from, control1)
        val bc = mix(control1, control2)
        val cd = mix(control2, to)
        val abc = mix(ab, bc)
        val bcd = mix(bc, cd)
        val mid = mix(abc, bcd)
        return DpCubicSegment(from, ab, abc, mid) to
            DpCubicSegment(mid, bcd, cd, to)
    }

    /**
     * Flattened polyline approximation.
     */
    public fun flatten(samples: Int = 24): List<MtOffset> = (0..samples).map { pointAt(it.toDouble() / samples) }
}

/**
 * Motion along a path at constant speed: arc-length
 * parameterization over cubic segments, with heading angle for
 * orienting the moving element.
 */
public class DpPathMotion(
    public val segments: List<DpCubicSegment>,
) {
    private val segmentLengths: List<Double> = segments.map { it.length(48) }

    /**
     * Total path length.
     */
    public val totalLength: Double get() = segmentLengths.sum()

    /**
     * Point at arc-length [distance] from the start.
     */
    public fun pointAtDistance(distance: Double): MtOffset {
        if (segments.isEmpty()) return MtOffset.Zero
        var remaining = distance.coerceIn(0.0, totalLength)
        for ((index, segment) in segments.withIndex()) {
            val length = segmentLengths[index]
            if (remaining <= length || index == segments.size - 1) {
                val fraction = if (length == 0.0) 0.0 else remaining / length
                return segment.pointAt(parameterForFraction(segment, fraction))
            }
            remaining -= length
        }
        return segments.last().to
    }

    /**
     * Point at normalized [fraction] of total length (constant
     * speed when fraction advances linearly with time).
     */
    public fun pointAtFraction(fraction: Double): MtOffset = pointAtDistance(totalLength * DpMath.clamp01(fraction))

    /**
     * Heading angle in radians at [fraction].
     */
    public fun headingAtFraction(fraction: Double): Double {
        val epsilon = 0.001
        val before = pointAtFraction(maxOf(0.0, fraction - epsilon))
        val after = pointAtFraction(minOf(1.0, fraction + epsilon))
        return kotlin.math.atan2(after.y - before.y, after.x - before.x)
    }

    private fun parameterForFraction(
        segment: DpCubicSegment,
        fraction: Double,
    ): Double {
        val target = segment.length(48) * fraction
        var low = 0.0
        var high = 1.0
        repeat(24) {
            val mid = (low + high) / 2.0
            val partial =
                DpCubicSegment(
                    segment.from,
                    segment.control1,
                    segment.control2,
                    segment.pointAt(mid),
                )
            if (partial.length(16) < target) low = mid else high = mid
        }
        return (low + high) / 2.0
    }

    public companion object {
        /**
         * Smooth path through points using Catmull-Rom to Bezier
         * conversion.
         */
        public fun throughPoints(
            points: List<MtOffset>,
            tension: Double = 0.5,
        ): DpPathMotion {
            if (points.size < 2) return DpPathMotion(emptyList())
            val segments = mutableListOf<DpCubicSegment>()
            for (i in 0 until points.size - 1) {
                val p0 = points.getOrElse(i - 1) { points[i] }
                val p1 = points[i]
                val p2 = points[i + 1]
                val p3 = points.getOrElse(i + 2) { p2 }
                val c1 =
                    MtOffset(
                        p1.x + (p2.x - p0.x) * tension / 3.0,
                        p1.y + (p2.y - p0.y) * tension / 3.0,
                    )
                val c2 =
                    MtOffset(
                        p2.x - (p3.x - p1.x) * tension / 3.0,
                        p2.y - (p3.y - p1.y) * tension / 3.0,
                    )
                segments += DpCubicSegment(p1, c1, c2, p2)
            }
            return DpPathMotion(segments)
        }
    }
}

/**
 * Polygon geometry: area, centroid, containment, clipping against
 * a rect (Sutherland-Hodgman) and simplification.
 */
public object DpPolygon {
    /**
     * Signed area; sign indicates winding.
     */
    public fun signedArea(points: List<MtOffset>): Double {
        var sum = 0.0
        for (i in points.indices) {
            val current = points[i]
            val next = points[(i + 1) % points.size]
            sum += current.x * next.y - next.x * current.y
        }
        return sum / 2.0
    }

    /**
     * Absolute area.
     */
    public fun area(points: List<MtOffset>): Double = kotlin.math.abs(signedArea(points))

    /**
     * Centroid; falls back to the average for degenerate polygons.
     */
    public fun centroid(points: List<MtOffset>): MtOffset {
        if (points.isEmpty()) return MtOffset.Zero
        val area = signedArea(points)
        if (kotlin.math.abs(area) < 1.0e-12) {
            return MtOffset(
                points.map { it.x }.average(),
                points.map { it.y }.average(),
            )
        }
        var cx = 0.0
        var cy = 0.0
        for (i in points.indices) {
            val current = points[i]
            val next = points[(i + 1) % points.size]
            val cross = current.x * next.y - next.x * current.y
            cx += (current.x + next.x) * cross
            cy += (current.y + next.y) * cross
        }
        return MtOffset(cx / (6.0 * area), cy / (6.0 * area))
    }

    /**
     * Point-in-polygon by ray casting.
     */
    public fun contains(
        points: List<MtOffset>,
        point: MtOffset,
    ): Boolean {
        var inside = false
        var j = points.size - 1
        for (i in points.indices) {
            val a = points[i]
            val b = points[j]
            if ((a.y > point.y) != (b.y > point.y)) {
                val xAtY = a.x + (point.y - a.y) / (b.y - a.y) * (b.x - a.x)
                if (point.x < xAtY) inside = !inside
            }
            j = i
        }
        return inside
    }

    /**
     * Clips a polygon against an axis-aligned rect.
     */
    public fun clipToRect(
        points: List<MtOffset>,
        rect: MtRect,
    ): List<MtOffset> {
        var polygon = points
        val edges: List<Pair<(MtOffset) -> Boolean, (MtOffset, MtOffset) -> MtOffset>> =
            listOf(
                ({ p: MtOffset -> p.x >= rect.left }) to { a, b ->
                    val t = (rect.left - a.x) / (b.x - a.x)
                    MtOffset(rect.left, a.y + t * (b.y - a.y))
                },
                ({ p: MtOffset -> p.x <= rect.right }) to { a, b ->
                    val t = (rect.right - a.x) / (b.x - a.x)
                    MtOffset(rect.right, a.y + t * (b.y - a.y))
                },
                ({ p: MtOffset -> p.y >= rect.top }) to { a, b ->
                    val t = (rect.top - a.y) / (b.y - a.y)
                    MtOffset(a.x + t * (b.x - a.x), rect.top)
                },
                ({ p: MtOffset -> p.y <= rect.bottom }) to { a, b ->
                    val t = (rect.bottom - a.y) / (b.y - a.y)
                    MtOffset(a.x + t * (b.x - a.x), rect.bottom)
                },
            )
        for ((isInside, intersect) in edges) {
            if (polygon.isEmpty()) break
            val output = mutableListOf<MtOffset>()
            var previous = polygon.last()
            var previousInside = isInside(previous)
            for (current in polygon) {
                val currentInside = isInside(current)
                when {
                    currentInside && !previousInside -> {
                        output += intersect(previous, current)
                    }

                    !currentInside && previousInside -> {
                        output += intersect(previous, current)
                    }
                }
                if (currentInside) output += current
                previous = current
                previousInside = currentInside
            }
            polygon = output
        }
        return polygon
    }

    /**
     * Douglas-Peucker simplification keeping shape within
     * [tolerance].
     */
    public fun simplify(
        points: List<MtOffset>,
        tolerance: Double,
    ): List<MtOffset> {
        if (points.size <= 2) return points
        val keep = BooleanArray(points.size)
        keep[0] = true
        keep[points.size - 1] = true

        fun recurse(
            from: Int,
            to: Int,
        ) {
            var maxDistance = 0.0
            var maxIndex = -1
            for (i in from + 1 until to) {
                val distance = perpendicularDistance(points[i], points[from], points[to])
                if (distance > maxDistance) {
                    maxDistance = distance
                    maxIndex = i
                }
            }
            if (maxIndex >= 0 && maxDistance > tolerance) {
                keep[maxIndex] = true
                recurse(from, maxIndex)
                recurse(maxIndex, to)
            }
        }
        recurse(0, points.size - 1)
        return points.filterIndexed { index, _ -> keep[index] }
    }

    private fun perpendicularDistance(
        point: MtOffset,
        lineStart: MtOffset,
        lineEnd: MtOffset,
    ): Double {
        val dx = lineEnd.x - lineStart.x
        val dy = lineEnd.y - lineStart.y
        val length = kotlin.math.sqrt(dx * dx + dy * dy)
        if (length == 0.0) return point.distanceTo(lineStart)
        return kotlin.math.abs(
            dy * point.x - dx * point.y +
                lineEnd.x * lineStart.y - lineEnd.y * lineStart.x,
        ) / length
    }
}
