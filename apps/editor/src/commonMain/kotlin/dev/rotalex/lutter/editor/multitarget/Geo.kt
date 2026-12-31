package dev.rotalex.lutter.editor.multitarget

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Immutable 2D point in canvas coordinates (density-independent units).
 *
 * Canvas coordinates are the document space: origin at the top-left of the
 * edited screen, x growing right, y growing down. All editor logic in this
 * package works in canvas coordinates unless a type says otherwise.
 */
public data class MtPoint(
    val x: Double,
    val y: Double,
) {
    public operator fun plus(other: MtPoint): MtPoint = MtPoint(x + other.x, y + other.y)

    public operator fun minus(other: MtPoint): MtPoint = MtPoint(x - other.x, y - other.y)

    public operator fun times(factor: Double): MtPoint = MtPoint(x * factor, y * factor)

    public operator fun div(factor: Double): MtPoint = MtPoint(x / factor, y / factor)

    public operator fun unaryMinus(): MtPoint = MtPoint(-x, -y)

    public fun distanceTo(other: MtPoint): Double {
        val dx = x - other.x
        val dy = y - other.y
        return sqrt(dx * dx + dy * dy)
    }

    public fun manhattanTo(other: MtPoint): Double = abs(x - other.x) + abs(y - other.y)

    public fun midpoint(other: MtPoint): MtPoint = MtPoint((x + other.x) / 2.0, (y + other.y) / 2.0)

    public fun lerp(
        other: MtPoint,
        fraction: Double,
    ): MtPoint {
        val t = fraction.coerceIn(0.0, 1.0)
        return MtPoint(x + (other.x - x) * t, y + (other.y - y) * t)
    }

    public fun isFinite(): Boolean = x.isFinite() && y.isFinite()

    public fun rounded(step: Double = 1.0): MtPoint {
        require(step > 0.0) { "step must be positive" }
        return MtPoint(round(x / step) * step, round(y / step) * step)
    }

    public companion object {
        public val ZERO: MtPoint = MtPoint(0.0, 0.0)
    }
}

/** Immutable size in canvas units. Width and height are never negative here. */
public data class MtSize(
    val width: Double,
    val height: Double,
) {
    init {
        require(width >= 0.0 && height >= 0.0) { "size must not be negative: $width x $height" }
    }

    val area: Double get() = width * height
    val aspectRatio: Double get() = if (height == 0.0) 0.0 else width / height
    val isEmpty: Boolean get() = width <= 0.0 || height <= 0.0
    val longestSide: Double get() = max(width, height)
    val shortestSide: Double get() = min(width, height)
    val diagonal: Double get() = sqrt(width * width + height * height)

    public operator fun plus(other: MtSize): MtSize = MtSize(width + other.width, height + other.height)

    public operator fun times(factor: Double): MtSize = MtSize(width * factor, height * factor)

    public fun coerceIn(
        minSize: MtSize,
        maxSize: MtSize,
    ): MtSize =
        MtSize(
            width.coerceIn(minSize.width, maxSize.width),
            height.coerceIn(minSize.height, maxSize.height),
        )

    public fun coerceAtLeast(minSize: MtSize): MtSize = MtSize(max(width, minSize.width), max(height, minSize.height))

    public fun coerceAtMost(maxSize: MtSize): MtSize = MtSize(min(width, maxSize.width), min(height, maxSize.height))

    public fun insetBy(insets: MtInsets): MtSize =
        MtSize(
            max(0.0, width - insets.horizontal),
            max(0.0, height - insets.vertical),
        )

    public fun outsetBy(insets: MtInsets): MtSize = MtSize(width + insets.horizontal, height + insets.vertical)

    public fun swapped(): MtSize = MtSize(height, width)

    public fun fitsInside(container: MtSize): Boolean = width <= container.width && height <= container.height

    public fun scaleToFit(container: MtSize): Double {
        if (isEmpty) return 1.0
        return min(container.width / width, container.height / height)
    }

    public fun scaleToFill(container: MtSize): Double {
        if (isEmpty) return 1.0
        return max(container.width / width, container.height / height)
    }

    public companion object {
        public val ZERO: MtSize = MtSize(0.0, 0.0)
    }
}

/** Edge insets (padding or margin) in canvas units. */
public data class MtInsets(
    val left: Double = 0.0,
    val top: Double = 0.0,
    val right: Double = 0.0,
    val bottom: Double = 0.0,
) {
    val horizontal: Double get() = left + right
    val vertical: Double get() = top + bottom
    val isZero: Boolean get() = left == 0.0 && top == 0.0 && right == 0.0 && bottom == 0.0

    public operator fun plus(other: MtInsets): MtInsets =
        MtInsets(
            left + other.left,
            top + other.top,
            right + other.right,
            bottom + other.bottom,
        )

    public fun coerceAtLeastZero(): MtInsets =
        MtInsets(
            max(0.0, left),
            max(0.0, top),
            max(0.0, right),
            max(0.0, bottom),
        )

    public companion object {
        public val ZERO: MtInsets = MtInsets()

        public fun all(value: Double): MtInsets = MtInsets(value, value, value, value)

        public fun symmetric(
            horizontal: Double,
            vertical: Double,
        ): MtInsets = MtInsets(horizontal, vertical, horizontal, vertical)
    }
}

/** Axis-aligned rectangle in canvas coordinates. */
public data class MtRect(
    val left: Double,
    val top: Double,
    val width: Double,
    val height: Double,
) {
    init {
        require(width >= 0.0 && height >= 0.0) { "rect size must not be negative" }
    }

    val right: Double get() = left + width
    val bottom: Double get() = top + height
    val centerX: Double get() = left + width / 2.0
    val centerY: Double get() = top + height / 2.0
    val center: MtPoint get() = MtPoint(centerX, centerY)
    val topLeft: MtPoint get() = MtPoint(left, top)
    val topRight: MtPoint get() = MtPoint(right, top)
    val bottomLeft: MtPoint get() = MtPoint(left, bottom)
    val bottomRight: MtPoint get() = MtPoint(right, bottom)
    val size: MtSize get() = MtSize(width, height)
    val area: Double get() = width * height
    val isEmpty: Boolean get() = width <= 0.0 || height <= 0.0
    val perimeter: Double get() = 2.0 * (width + height)

    public fun contains(point: MtPoint): Boolean =
        point.x >= left && point.x <= right && point.y >= top && point.y <= bottom

    public fun contains(rect: MtRect): Boolean =
        rect.left >= left && rect.top >= top && rect.right <= right && rect.bottom <= bottom

    public fun intersects(other: MtRect): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top

    public fun intersection(other: MtRect): MtRect? {
        val l = max(left, other.left)
        val t = max(top, other.top)
        val r = min(right, other.right)
        val b = min(bottom, other.bottom)
        if (r <= l || b <= t) return null
        return MtRect(l, t, r - l, b - t)
    }

    public fun union(other: MtRect): MtRect {
        val l = min(left, other.left)
        val t = min(top, other.top)
        val r = max(right, other.right)
        val b = max(bottom, other.bottom)
        return MtRect(l, t, r - l, b - t)
    }

    public fun translate(
        dx: Double,
        dy: Double,
    ): MtRect = MtRect(left + dx, top + dy, width, height)

    public fun translate(delta: MtPoint): MtRect = translate(delta.x, delta.y)

    public fun inflate(amount: Double): MtRect =
        MtRect(left - amount, top - amount, width + 2.0 * amount, height + 2.0 * amount)

    public fun inflate(insets: MtInsets): MtRect =
        MtRect(
            left - insets.left,
            top - insets.top,
            width + insets.horizontal,
            height + insets.vertical,
        )

    public fun deflate(insets: MtInsets): MtRect =
        MtRect(
            left + insets.left,
            top + insets.top,
            max(0.0, width - insets.horizontal),
            max(0.0, height - insets.vertical),
        )

    public fun withSize(newSize: MtSize): MtRect = MtRect(left, top, newSize.width, newSize.height)

    public fun withCenter(center: MtPoint): MtRect =
        MtRect(center.x - width / 2.0, center.y - height / 2.0, width, height)

    public fun scaledAround(
        anchor: MtPoint,
        factor: Double,
    ): MtRect =
        MtRect(
            anchor.x + (left - anchor.x) * factor,
            anchor.y + (top - anchor.y) * factor,
            width * factor,
            height * factor,
        )

    public fun distanceTo(point: MtPoint): Double {
        val dx = max(max(left - point.x, 0.0), point.x - right)
        val dy = max(max(top - point.y, 0.0), point.y - bottom)
        return sqrt(dx * dx + dy * dy)
    }

    public fun clampPoint(point: MtPoint): MtPoint =
        MtPoint(point.x.coerceIn(left, right), point.y.coerceIn(top, bottom))

    public fun overlapArea(other: MtRect): Double = intersection(other)?.area ?: 0.0

    public fun overlapFractionOf(other: MtRect): Double {
        if (area <= 0.0) return 0.0
        return overlapArea(other) / area
    }

    public fun edges(): List<MtEdge> =
        listOf(
            MtEdge(MtAxis.HORIZONTAL, top, left, right),
            MtEdge(MtAxis.HORIZONTAL, bottom, left, right),
            MtEdge(MtAxis.VERTICAL, left, top, bottom),
            MtEdge(MtAxis.VERTICAL, right, top, bottom),
        )

    public companion object {
        public fun fromCorners(
            a: MtPoint,
            b: MtPoint,
        ): MtRect {
            val l = min(a.x, b.x)
            val t = min(a.y, b.y)
            return MtRect(l, t, abs(a.x - b.x), abs(a.y - b.y))
        }

        public fun centered(
            center: MtPoint,
            size: MtSize,
        ): MtRect = MtRect(center.x - size.width / 2.0, center.y - size.height / 2.0, size.width, size.height)

        public fun boundingOf(rects: List<MtRect>): MtRect? {
            if (rects.isEmpty()) return null
            return rects.reduce { acc, rect -> acc.union(rect) }
        }

        public fun boundingOfPoints(points: List<MtPoint>): MtRect? {
            if (points.isEmpty()) return null
            var l = points[0].x
            var t = points[0].y
            var r = points[0].x
            var b = points[0].y
            for (p in points) {
                l = min(l, p.x)
                t = min(t, p.y)
                r = max(r, p.x)
                b = max(b, p.y)
            }
            return MtRect(l, t, r - l, b - t)
        }
    }
}

/** Orientation of a line, edge, guide or ruler. */
public enum class MtAxis { HORIZONTAL, VERTICAL }

/** One straight edge segment of a rectangle, used by snapping and guides. */
public data class MtEdge(
    val axis: MtAxis,
    val position: Double,
    val start: Double,
    val end: Double,
) {
    val length: Double get() = end - start
    val midpoint: Double get() = (start + end) / 2.0
}

/** Cardinal and intercardinal direction, used by handles and nudging. */
public enum class MtDirection(
    public val dx: Int,
    public val dy: Int,
) {
    NORTH(0, -1),
    NORTH_EAST(1, -1),
    EAST(1, 0),
    SOUTH_EAST(1, 1),
    SOUTH(0, 1),
    SOUTH_WEST(-1, 1),
    WEST(-1, 0),
    NORTH_WEST(-1, -1),
    ;

    public val isDiagonal: Boolean get() = dx != 0 && dy != 0
    public val isHorizontal: Boolean get() = dy == 0
    public val isVertical: Boolean get() = dx == 0

    public fun opposite(): MtDirection = entries.first { it.dx == -dx && it.dy == -dy }

    public fun clockwise(): MtDirection = entries[(ordinal + 1) % entries.size]

    public fun counterClockwise(): MtDirection = entries[(ordinal + entries.size - 1) % entries.size]

    public fun toPoint(step: Double): MtPoint = MtPoint(dx * step, dy * step)
}

/** Horizontal alignment of a child inside its parent or of text in a box. */
public enum class MtAlignH { START, CENTER, END, STRETCH, BASELINE }

/** Vertical alignment of a child inside its parent. */
public enum class MtAlignV { TOP, CENTER, BOTTOM, STRETCH, BASELINE }

/** Distribution of free space along a container main axis. */
public enum class MtArrangement {
    START,
    CENTER,
    END,
    SPACE_BETWEEN,
    SPACE_AROUND,
    SPACE_EVENLY,
    STRETCH,
}

/** Clamps [value] into the range, tolerating a reversed range. */
public fun mtClamp(
    value: Double,
    minValue: Double,
    maxValue: Double,
): Double {
    val lo = min(minValue, maxValue)
    val hi = max(minValue, maxValue)
    return value.coerceIn(lo, hi)
}

/** True when two doubles are equal within [epsilon]. */
public fun mtNearlyEqual(
    a: Double,
    b: Double,
    epsilon: Double = 0.001,
): Boolean = abs(a - b) <= epsilon

/** Linear interpolation between [a] and [b]. */
public fun mtLerp(
    a: Double,
    b: Double,
    fraction: Double,
): Double = a + (b - a) * fraction.coerceIn(0.0, 1.0)

/** Snaps [value] to the nearest multiple of [step]; step must be positive. */
public fun mtSnapValue(
    value: Double,
    step: Double,
): Double {
    require(step > 0.0) { "step must be positive" }
    return round(value / step) * step
}

/** Rounds [value] to [decimals] decimal places for display and encoding. */
public fun mtRoundTo(
    value: Double,
    decimals: Int,
): Double {
    var factor = 1.0
    repeat(decimals.coerceAtLeast(0)) { factor *= 10.0 }
    return round(value * factor) / factor
}

/**
 * Formats a canvas number for labels: integers without decimals, otherwise
 * up to two decimals with trailing zeros removed. Locale independent.
 */
public fun mtFormatNumber(value: Double): String {
    if (!value.isFinite()) return "0"
    val rounded = mtRoundTo(value, 2)
    if (rounded == round(rounded)) return round(rounded).toLong().toString()
    val text = rounded.toString()
    return text.trimEnd('0').trimEnd('.')
}

/** Formats a size as "360 x 640" for preview labels. */
public fun mtFormatSize(size: MtSize): String = mtFormatNumber(size.width) + " x " + mtFormatNumber(size.height)

/** Formats a zoom factor as a percentage label such as "150%". */
public fun mtFormatZoom(scale: Double): String = mtFormatNumber(scale * 100.0) + "%"
