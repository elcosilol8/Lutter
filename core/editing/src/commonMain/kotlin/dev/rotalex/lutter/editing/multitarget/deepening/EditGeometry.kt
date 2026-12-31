package dev.rotalex.lutter.editing.multitarget.deepening

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A point in canvas coordinates, density-independent pixels.
 */
public data class EdPoint(
    val x: Double,
    val y: Double,
) {
    /**
     * Vector sum with [other].
     */
    public operator fun plus(other: EdPoint): EdPoint = EdPoint(x + other.x, y + other.y)

    /**
     * Vector difference from [other] to this point.
     */
    public operator fun minus(other: EdPoint): EdPoint = EdPoint(x - other.x, y - other.y)

    /**
     * Point scaled by [factor] from the origin.
     */
    public operator fun times(factor: Double): EdPoint = EdPoint(x * factor, y * factor)

    /**
     * Euclidean distance to [other].
     */
    public fun distanceTo(other: EdPoint): Double {
        val dx = x - other.x
        val dy = y - other.y
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Manhattan distance to [other], the metric grid snapping uses.
     */
    public fun manhattanTo(other: EdPoint): Double = abs(x - other.x) + abs(y - other.y)

    /**
     * Midpoint between this point and [other].
     */
    public fun midpoint(other: EdPoint): EdPoint = EdPoint((x + other.x) / 2.0, (y + other.y) / 2.0)

    /**
     * Linear interpolation toward [other] by [fraction] zero to one.
     */
    public fun lerp(
        other: EdPoint,
        fraction: Double,
    ): EdPoint {
        val t = fraction.coerceIn(0.0, 1.0)
        return EdPoint(x + (other.x - x) * t, y + (other.y - y) * t)
    }

    /**
     * Point rotated around [center] by [degrees], clockwise in canvas space.
     */
    public fun rotatedAround(
        center: EdPoint,
        degrees: Double,
    ): EdPoint {
        val radians = degrees * PI / 180.0
        val dx = x - center.x
        val dy = y - center.y
        return EdPoint(
            center.x + dx * cos(radians) - dy * sin(radians),
            center.y + dx * sin(radians) + dy * cos(radians),
        )
    }

    /**
     * Angle in degrees from [center] to this point, zero pointing right.
     */
    public fun angleFrom(center: EdPoint): Double {
        val degrees = atan2(y - center.y, x - center.x) * 180.0 / PI
        return if (degrees < 0.0) degrees + 360.0 else degrees
    }

    /**
     * Point rounded to whole pixels.
     */
    public fun rounded(): EdPoint = EdPoint(round(x), round(y))

    /**
     * Point snapped to a square grid of [gridSize].
     */
    public fun snappedToGrid(gridSize: Double): EdPoint {
        if (gridSize <= 0.0) return this
        return EdPoint(round(x / gridSize) * gridSize, round(y / gridSize) * gridSize)
    }

    public companion object {
        /**
         * The canvas origin.
         */
        public val ZERO: EdPoint = EdPoint(0.0, 0.0)
    }
}

private const val PI: Double = 3.141592653589793

/**
 * A width and height pair in density-independent pixels.
 */
public data class EdSize(
    val width: Double,
    val height: Double,
) {
    init {
        require(width >= 0.0 && height >= 0.0) { "size must not be negative" }
    }

    /**
     * Area in square pixels.
     */
    val area: Double get() = width * height

    /**
     * Width over height, zero for a degenerate height.
     */
    val aspectRatio: Double get() = if (height == 0.0) 0.0 else width / height

    /**
     * True when either dimension is zero.
     */
    val isEmpty: Boolean get() = width == 0.0 || height == 0.0

    /**
     * Size scaled by [factor], clamped at zero.
     */
    public operator fun times(factor: Double): EdSize = EdSize(max(0.0, width * factor), max(0.0, height * factor))

    /**
     * Size grown by [amount] on every side, clamped at zero.
     */
    public fun inflated(amount: Double): EdSize = EdSize(max(0.0, width + amount * 2), max(0.0, height + amount * 2))

    /**
     * Largest size with this aspect ratio fitting inside [bounds].
     */
    public fun fitInside(bounds: EdSize): EdSize {
        if (isEmpty || bounds.isEmpty) return EdSize(0.0, 0.0)
        val scale = min(bounds.width / width, bounds.height / height)
        return this * scale
    }

    /**
     * Smallest size with this aspect ratio covering [bounds].
     */
    public fun cover(bounds: EdSize): EdSize {
        if (isEmpty || bounds.isEmpty) return EdSize(0.0, 0.0)
        val scale = max(bounds.width / width, bounds.height / height)
        return this * scale
    }

    /**
     * Size with width and height exchanged.
     */
    public fun transposed(): EdSize = EdSize(height, width)

    /**
     * Component-wise maximum with [other].
     */
    public fun maxWith(other: EdSize): EdSize = EdSize(max(width, other.width), max(height, other.height))

    /**
     * Component-wise minimum with [other].
     */
    public fun minWith(other: EdSize): EdSize = EdSize(min(width, other.width), min(height, other.height))

    /**
     * Size clamped between [minSize] and [maxSize] component-wise.
     */
    public fun clamped(
        minSize: EdSize,
        maxSize: EdSize,
    ): EdSize =
        EdSize(
            width.coerceIn(minSize.width, max(maxSize.width, minSize.width)),
            height.coerceIn(minSize.height, max(maxSize.height, minSize.height)),
        )

    public companion object {
        /**
         * The empty size.
         */
        public val ZERO: EdSize = EdSize(0.0, 0.0)
    }
}

/**
 * An axis-aligned rectangle in canvas coordinates.
 */
public data class EdRect(
    val left: Double,
    val top: Double,
    val width: Double,
    val height: Double,
) {
    init {
        require(width >= 0.0 && height >= 0.0) { "rect size must not be negative" }
    }

    /**
     * Right edge coordinate.
     */
    val right: Double get() = left + width

    /**
     * Bottom edge coordinate.
     */
    val bottom: Double get() = top + height

    /**
     * Horizontal center.
     */
    val centerX: Double get() = left + width / 2.0

    /**
     * Vertical center.
     */
    val centerY: Double get() = top + height / 2.0

    /**
     * Center point.
     */
    val center: EdPoint get() = EdPoint(centerX, centerY)

    /**
     * Top-left corner.
     */
    val topLeft: EdPoint get() = EdPoint(left, top)

    /**
     * Bottom-right corner.
     */
    val bottomRight: EdPoint get() = EdPoint(right, bottom)

    /**
     * Size of the rectangle.
     */
    val size: EdSize get() = EdSize(width, height)

    /**
     * Area in square pixels.
     */
    val area: Double get() = width * height

    /**
     * True when the rectangle has no area.
     */
    val isEmpty: Boolean get() = width == 0.0 || height == 0.0

    /**
     * True when [point] lies inside, edges inclusive.
     */
    public fun contains(point: EdPoint): Boolean =
        point.x >= left && point.x <= right && point.y >= top && point.y <= bottom

    /**
     * True when [other] lies fully inside this rectangle.
     */
    public fun contains(other: EdRect): Boolean =
        other.left >= left &&
            other.right <= right &&
            other.top >= top &&
            other.bottom <= bottom

    /**
     * True when the rectangles overlap with positive area.
     */
    public fun intersects(other: EdRect): Boolean =
        left < other.right &&
            other.left < right &&
            top < other.bottom &&
            other.top < bottom

    /**
     * Overlapping region, or null when the rectangles do not intersect.
     */
    public fun intersection(other: EdRect): EdRect? {
        val newLeft = max(left, other.left)
        val newTop = max(top, other.top)
        val newRight = min(right, other.right)
        val newBottom = min(bottom, other.bottom)
        if (newRight <= newLeft || newBottom <= newTop) return null
        return EdRect(newLeft, newTop, newRight - newLeft, newBottom - newTop)
    }

    /**
     * Smallest rectangle containing both rectangles.
     */
    public fun union(other: EdRect): EdRect {
        val newLeft = min(left, other.left)
        val newTop = min(top, other.top)
        val newRight = max(right, other.right)
        val newBottom = max(bottom, other.bottom)
        return EdRect(newLeft, newTop, newRight - newLeft, newBottom - newTop)
    }

    /**
     * Intersection area over union area, zero to one.
     */
    public fun iou(other: EdRect): Double {
        val overlap = intersection(other)?.area ?: 0.0
        val unionArea = area + other.area - overlap
        return if (unionArea == 0.0) 0.0 else overlap / unionArea
    }

    /**
     * Rectangle moved by [dx] and [dy].
     */
    public fun translated(
        dx: Double,
        dy: Double,
    ): EdRect = EdRect(left + dx, top + dy, width, height)

    /**
     * Rectangle moved so its top-left is [point].
     */
    public fun movedTo(point: EdPoint): EdRect = EdRect(point.x, point.y, width, height)

    /**
     * Rectangle grown by [amount] on every side.
     */
    public fun inflated(amount: Double): EdRect =
        EdRect(
            left - amount,
            top - amount,
            max(0.0, width + amount * 2),
            max(0.0, height + amount * 2),
        )

    /**
     * Rectangle with a new size, anchored at the top-left.
     */
    public fun resized(newSize: EdSize): EdRect = EdRect(left, top, newSize.width, newSize.height)

    /**
     * Rectangle with a new size, anchored at the center.
     */
    public fun resizedAroundCenter(newSize: EdSize): EdRect =
        EdRect(
            centerX - newSize.width / 2.0,
            centerY - newSize.height / 2.0,
            newSize.width,
            newSize.height,
        )

    /**
     * Closest point inside the rectangle to [point].
     */
    public fun clampPoint(point: EdPoint): EdPoint =
        EdPoint(
            point.x.coerceIn(left, right),
            point.y.coerceIn(top, bottom),
        )

    /**
     * Distance from [point] to the rectangle, zero when inside.
     */
    public fun distanceTo(point: EdPoint): Double = clampPoint(point).distanceTo(point)

    /**
     * The eight resize-handle anchor points in clockwise order from top-left.
     */
    public fun handlePoints(): List<EdPoint> =
        listOf(
            EdPoint(left, top),
            EdPoint(centerX, top),
            EdPoint(right, top),
            EdPoint(right, centerY),
            EdPoint(right, bottom),
            EdPoint(centerX, bottom),
            EdPoint(left, bottom),
            EdPoint(left, centerY),
        )

    /**
     * Corner points clockwise from top-left.
     */
    public fun corners(): List<EdPoint> =
        listOf(
            EdPoint(left, top),
            EdPoint(right, top),
            EdPoint(right, bottom),
            EdPoint(left, bottom),
        )

    public companion object {
        /**
         * Rectangle from two opposite corners in any order.
         */
        public fun fromCorners(
            first: EdPoint,
            second: EdPoint,
        ): EdRect {
            val newLeft = min(first.x, second.x)
            val newTop = min(first.y, second.y)
            return EdRect(
                newLeft,
                newTop,
                abs(first.x - second.x),
                abs(first.y - second.y),
            )
        }

        /**
         * Rectangle centered at [center] with [size].
         */
        public fun centered(
            center: EdPoint,
            size: EdSize,
        ): EdRect =
            EdRect(
                center.x - size.width / 2.0,
                center.y - size.height / 2.0,
                size.width,
                size.height,
            )

        /**
         * Bounding box of [rects], or null for an empty list.
         */
        public fun boundingBox(rects: List<EdRect>): EdRect? = rects.reduceOrNull { acc, rect -> acc.union(rect) }

        /**
         * Bounding box of [points], or null for an empty list.
         */
        public fun boundingBoxOfPoints(points: List<EdPoint>): EdRect? {
            if (points.isEmpty()) return null
            val minX = points.minOf { it.x }
            val maxX = points.maxOf { it.x }
            val minY = points.minOf { it.y }
            val maxY = points.maxOf { it.y }
            return EdRect(minX, minY, maxX - minX, maxY - minY)
        }
    }
}

/**
 * Edge insets: padding or margin on four sides.
 */
public data class EdInsets(
    val left: Double = 0.0,
    val top: Double = 0.0,
    val right: Double = 0.0,
    val bottom: Double = 0.0,
) {
    /**
     * Total horizontal inset.
     */
    val horizontal: Double get() = left + right

    /**
     * Total vertical inset.
     */
    val vertical: Double get() = top + bottom

    /**
     * Rectangle shrunk by these insets, clamped at zero size.
     */
    public fun applyTo(rect: EdRect): EdRect =
        EdRect(
            rect.left + left,
            rect.top + top,
            max(0.0, rect.width - horizontal),
            max(0.0, rect.height - vertical),
        )

    /**
     * Rectangle grown by these insets.
     */
    public fun expand(rect: EdRect): EdRect =
        EdRect(
            rect.left - left,
            rect.top - top,
            rect.width + horizontal,
            rect.height + vertical,
        )

    /**
     * Insets scaled by [factor].
     */
    public operator fun times(factor: Double): EdInsets =
        EdInsets(left * factor, top * factor, right * factor, bottom * factor)

    /**
     * Sum of two inset sets.
     */
    public operator fun plus(other: EdInsets): EdInsets =
        EdInsets(
            left + other.left,
            top + other.top,
            right + other.right,
            bottom + other.bottom,
        )

    public companion object {
        /**
         * Equal insets on every side.
         */
        public fun all(amount: Double): EdInsets = EdInsets(amount, amount, amount, amount)

        /**
         * Symmetric horizontal and vertical insets.
         */
        public fun symmetric(
            horizontal: Double,
            vertical: Double,
        ): EdInsets = EdInsets(horizontal, vertical, horizontal, vertical)

        /**
         * No insets.
         */
        public val ZERO: EdInsets = EdInsets()
    }
}

/**
 * Two-dimensional affine transform: scale, rotation, shear and translation
 * in the six coefficients canvas APIs use.
 */
public data class EdTransform(
    val a: Double = 1.0,
    val b: Double = 0.0,
    val c: Double = 0.0,
    val d: Double = 1.0,
    val tx: Double = 0.0,
    val ty: Double = 0.0,
) {
    /**
     * Applies the transform to [point].
     */
    public fun apply(point: EdPoint): EdPoint =
        EdPoint(
            a * point.x + c * point.y + tx,
            b * point.x + d * point.y + ty,
        )

    /**
     * Composition: this transform after [other].
     */
    public operator fun times(other: EdTransform): EdTransform =
        EdTransform(
            a = a * other.a + c * other.b,
            b = b * other.a + d * other.b,
            c = a * other.c + c * other.d,
            d = b * other.c + d * other.d,
            tx = a * other.tx + c * other.ty + tx,
            ty = b * other.tx + d * other.ty + ty,
        )

    /**
     * Determinant; zero means the transform collapses space.
     */
    val determinant: Double get() = a * d - b * c

    /**
     * Inverse transform, or null when singular.
     */
    public fun inverse(): EdTransform? {
        val det = determinant
        if (abs(det) < 1e-12) return null
        val invA = d / det
        val invB = -b / det
        val invC = -c / det
        val invD = a / det
        return EdTransform(
            a = invA,
            b = invB,
            c = invC,
            d = invD,
            tx = -(invA * tx + invC * ty),
            ty = -(invB * tx + invD * ty),
        )
    }

    /**
     * Axis-aligned bounds of [rect] after transformation.
     */
    public fun applyToRect(rect: EdRect): EdRect {
        val points = rect.corners().map { apply(it) }
        return EdRect.boundingBoxOfPoints(points) ?: rect
    }

    /**
     * Horizontal scale factor magnitude.
     */
    val scaleX: Double get() = sqrt(a * a + b * b)

    /**
     * Vertical scale factor magnitude.
     */
    val scaleY: Double get() = sqrt(c * c + d * d)

    /**
     * Rotation in degrees extracted from the matrix.
     */
    val rotationDegrees: Double
        get() {
            val degrees = atan2(b, a) * 180.0 / PI
            return if (degrees < 0.0) degrees + 360.0 else degrees
        }

    public companion object {
        /**
         * Identity transform.
         */
        public val IDENTITY: EdTransform = EdTransform()

        /**
         * Translation transform.
         */
        public fun translation(
            dx: Double,
            dy: Double,
        ): EdTransform = EdTransform(tx = dx, ty = dy)

        /**
         * Uniform or per-axis scale transform.
         */
        public fun scale(
            sx: Double,
            sy: Double = sx,
        ): EdTransform = EdTransform(a = sx, d = sy)

        /**
         * Rotation around the origin by [degrees].
         */
        public fun rotation(degrees: Double): EdTransform {
            val radians = degrees * PI / 180.0
            return EdTransform(
                a = cos(radians),
                b = sin(radians),
                c = -sin(radians),
                d = cos(radians),
            )
        }

        /**
         * Rotation around [center] by [degrees].
         */
        public fun rotationAround(
            center: EdPoint,
            degrees: Double,
        ): EdTransform =
            translation(center.x, center.y) * rotation(degrees) *
                translation(-center.x, -center.y)

        /**
         * Viewport transform: pan then zoom around a focal point, the
         * composition pinch gestures produce.
         */
        public fun viewport(
            pan: EdPoint,
            zoom: Double,
            focal: EdPoint,
        ): EdTransform =
            translation(pan.x, pan.y) *
                translation(focal.x, focal.y) *
                scale(zoom) *
                translation(-focal.x, -focal.y)
    }
}

/**
 * Hit testing over rectangle stacks in z-order.
 */
public object EdHitTesting {
    /**
     * Index of the topmost rectangle containing [point], or null.
     * Later rectangles are on top.
     */
    public fun topmostAt(
        rects: List<EdRect>,
        point: EdPoint,
    ): Int? {
        for (index in rects.indices.reversed()) {
            if (rects[index].contains(point)) return index
        }
        return null
    }

    /**
     * All indices containing [point], topmost first.
     */
    public fun allAt(
        rects: List<EdRect>,
        point: EdPoint,
    ): List<Int> = rects.indices.reversed().filter { rects[it].contains(point) }

    /**
     * Indices intersecting a marquee rectangle; [fullyContained] switches
     * from touch selection to enclosure selection.
     */
    public fun inMarquee(
        rects: List<EdRect>,
        marquee: EdRect,
        fullyContained: Boolean,
    ): List<Int> =
        rects.indices.filter { index ->
            if (fullyContained) {
                marquee.contains(rects[index])
            } else {
                marquee.intersects(rects[index])
            }
        }

    /**
     * Nearest rectangle to [point] by edge distance, with its distance.
     */
    public fun nearest(
        rects: List<EdRect>,
        point: EdPoint,
    ): Pair<Int, Double>? {
        var bestIndex = -1
        var bestDistance = Double.MAX_VALUE
        rects.forEachIndexed { index, rect ->
            val distance = rect.distanceTo(point)
            if (distance < bestDistance) {
                bestDistance = distance
                bestIndex = index
            }
        }
        return if (bestIndex < 0) null else bestIndex to bestDistance
    }

    /**
     * True when [point] is within [tolerance] of any edge of [rect].
     */
    public fun nearEdge(
        rect: EdRect,
        point: EdPoint,
        tolerance: Double,
    ): Boolean {
        if (!rect.inflated(tolerance).contains(point)) return false
        val inner =
            EdRect(
                rect.left + tolerance,
                rect.top + tolerance,
                max(0.0, rect.width - tolerance * 2),
                max(0.0, rect.height - tolerance * 2),
            )
        return !inner.contains(point)
    }
}
