package dev.rotalex.lutter.runtime.multitarget

/**
 * Geometry primitives for the target-agnostic runtime.
 * All values are in density-independent units unless a density conversion
 * is applied explicitly. Coordinates grow right and down, matching every
 * supported target's screen space.
 */

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Unbounded dimension sentinel used by constraints.
 */
public const val MT_UNBOUNDED: Double = Double.POSITIVE_INFINITY

/**
 * A two-dimensional size in density-independent units.
 * Negative dimensions are clamped to zero by [coerced].
 */
public data class MtSize(
    public val width: Double,
    public val height: Double,
) {
    /**
     * True when either dimension is zero or negative.
     */
    public val isEmpty: Boolean get() = width <= 0.0 || height <= 0.0

    /**
     * Area in square units, zero for empty sizes.
     */
    public val area: Double get() = if (isEmpty) 0.0 else width * height

    /**
     * Width divided by height, or zero when height is not positive.
     */
    public val aspectRatio: Double get() = if (height > 0.0) width / height else 0.0

    /**
     * Returns this size with negative dimensions clamped to zero.
     */
    public fun coerced(): MtSize = MtSize(max(0.0, width), max(0.0, height))

    /**
     * Adds another size component-wise.
     */
    public operator fun plus(other: MtSize): MtSize = MtSize(width + other.width, height + other.height)

    /**
     * Subtracts another size component-wise, clamping at zero.
     */
    public operator fun minus(other: MtSize): MtSize =
        MtSize(max(0.0, width - other.width), max(0.0, height - other.height))

    /**
     * Scales both dimensions by [factor].
     */
    public operator fun times(factor: Double): MtSize = MtSize(width * factor, height * factor)

    /**
     * Divides both dimensions by [divisor]; zero divisor yields [Zero].
     */
    public operator fun div(divisor: Double): MtSize =
        if (divisor == 0.0) Zero else MtSize(width / divisor, height / divisor)

    /**
     * Component-wise maximum of this size and [other].
     */
    public fun maxOf(other: MtSize): MtSize = MtSize(max(width, other.width), max(height, other.height))

    /**
     * Component-wise minimum of this size and [other].
     */
    public fun minOf(other: MtSize): MtSize = MtSize(min(width, other.width), min(height, other.height))

    /**
     * True when this size fits inside [other] on both axes.
     */
    public fun fitsIn(other: MtSize): Boolean = width <= other.width && height <= other.height

    /**
     * Scales this size to fit inside [bounds] keeping the aspect ratio.
     */
    public fun fitInside(bounds: MtSize): MtSize {
        if (isEmpty || bounds.isEmpty) return Zero
        val scale = min(bounds.width / width, bounds.height / height)
        return if (scale >= 1.0) this else MtSize(width * scale, height * scale)
    }

    /**
     * Scales this size to cover [bounds] keeping the aspect ratio.
     */
    public fun cover(bounds: MtSize): MtSize {
        if (isEmpty || bounds.isEmpty) return Zero
        val scale = max(bounds.width / width, bounds.height / height)
        return MtSize(width * scale, height * scale)
    }

    /**
     * Rounds both dimensions up to whole units.
     */
    public fun ceil(): MtSize = MtSize(kotlin.math.ceil(width), kotlin.math.ceil(height))

    /**
     * Rounds both dimensions down to whole units.
     */
    public fun floor(): MtSize = MtSize(kotlin.math.floor(width), kotlin.math.floor(height))

    /**
     * Swaps width and height, as when the viewport rotates.
     */
    public fun transposed(): MtSize = MtSize(height, width)

    public companion object {
        /**
         * The zero size.
         */
        public val Zero: MtSize = MtSize(0.0, 0.0)

        /**
         * A one by one size.
         */
        public val One: MtSize = MtSize(1.0, 1.0)
    }
}

/**
 * A two-dimensional offset or point in density-independent units.
 */
public data class MtOffset(
    public val x: Double,
    public val y: Double,
) {
    public operator fun plus(other: MtOffset): MtOffset = MtOffset(x + other.x, y + other.y)

    public operator fun minus(other: MtOffset): MtOffset = MtOffset(x - other.x, y - other.y)

    public operator fun times(factor: Double): MtOffset = MtOffset(x * factor, y * factor)

    public operator fun unaryMinus(): MtOffset = MtOffset(-x, -y)

    /**
     * Euclidean distance to [other].
     */
    public fun distanceTo(other: MtOffset): Double {
        val dx = x - other.x
        val dy = y - other.y
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Squared distance to [other], cheaper for comparisons.
     */
    public fun distanceSquaredTo(other: MtOffset): Double {
        val dx = x - other.x
        val dy = y - other.y
        return dx * dx + dy * dy
    }

    /**
     * Manhattan distance to [other].
     */
    public fun manhattanTo(other: MtOffset): Double = abs(x - other.x) + abs(y - other.y)

    /**
     * Linear interpolation towards [other] by [fraction] in zero to one.
     */
    public fun lerpTo(
        other: MtOffset,
        fraction: Double,
    ): MtOffset {
        val t = fraction.coerceIn(0.0, 1.0)
        return MtOffset(x + (other.x - x) * t, y + (other.y - y) * t)
    }

    /**
     * Clamps this point inside [rect].
     */
    public fun coerceIn(rect: MtRect): MtOffset =
        MtOffset(x.coerceIn(rect.left, rect.right), y.coerceIn(rect.top, rect.bottom))

    public companion object {
        /**
         * The origin point.
         */
        public val Zero: MtOffset = MtOffset(0.0, 0.0)
    }
}

/**
 * An axis-aligned rectangle. Right and bottom are exclusive for
 * hit testing, matching platform conventions.
 */
public data class MtRect(
    public val left: Double,
    public val top: Double,
    public val right: Double,
    public val bottom: Double,
) {
    public val width: Double get() = max(0.0, right - left)
    public val height: Double get() = max(0.0, bottom - top)
    public val size: MtSize get() = MtSize(width, height)
    public val topLeft: MtOffset get() = MtOffset(left, top)
    public val center: MtOffset get() = MtOffset((left + right) / 2.0, (top + bottom) / 2.0)
    public val isEmpty: Boolean get() = width <= 0.0 || height <= 0.0
    public val area: Double get() = width * height

    /**
     * True when [point] lies inside, right and bottom exclusive.
     */
    public fun contains(point: MtOffset): Boolean =
        point.x >= left && point.x < right && point.y >= top && point.y < bottom

    /**
     * True when [other] is fully inside this rectangle.
     */
    public fun contains(other: MtRect): Boolean =
        other.left >= left && other.top >= top && other.right <= right && other.bottom <= bottom

    /**
     * True when this rectangle overlaps [other] with positive area.
     */
    public fun overlaps(other: MtRect): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top

    /**
     * Intersection with [other], or [Zero] when disjoint.
     */
    public fun intersect(other: MtRect): MtRect {
        val l = max(left, other.left)
        val t = max(top, other.top)
        val r = min(right, other.right)
        val b = min(bottom, other.bottom)
        return if (r <= l || b <= t) Zero else MtRect(l, t, r, b)
    }

    /**
     * Smallest rectangle containing both this and [other].
     */
    public fun union(other: MtRect): MtRect =
        MtRect(
            min(left, other.left),
            min(top, other.top),
            max(right, other.right),
            max(bottom, other.bottom),
        )

    /**
     * Moves the rectangle by [offset].
     */
    public fun translate(offset: MtOffset): MtRect =
        MtRect(left + offset.x, top + offset.y, right + offset.x, bottom + offset.y)

    /**
     * Grows the rectangle by [amount] on every side.
     */
    public fun inflate(amount: Double): MtRect =
        MtRect(
            left - amount,
            top - amount,
            right + amount,
            bottom + amount,
        )

    /**
     * Shrinks the rectangle by [insets], never below zero size.
     */
    public fun deflate(insets: MtInsets): MtRect {
        val l = left + insets.left
        val t = top + insets.top
        val r = max(l, right - insets.right)
        val b = max(t, bottom - insets.bottom)
        return MtRect(l, t, r, b)
    }

    /**
     * Grows the rectangle by [insets].
     */
    public fun expand(insets: MtInsets): MtRect =
        MtRect(
            left - insets.left,
            top - insets.top,
            right + insets.right,
            bottom + insets.bottom,
        )

    /**
     * Returns a rectangle of [size] centered inside this one.
     */
    public fun centered(size: MtSize): MtRect {
        val l = left + (width - size.width) / 2.0
        val t = top + (height - size.height) / 2.0
        return MtRect(l, t, l + size.width, t + size.height)
    }

    /**
     * Aligns [size] inside this rectangle using bias values in minus one to one.
     */
    public fun aligned(
        size: MtSize,
        horizontalBias: Double,
        verticalBias: Double,
    ): MtRect {
        val hb = horizontalBias.coerceIn(-1.0, 1.0)
        val vb = verticalBias.coerceIn(-1.0, 1.0)
        val l = left + (width - size.width) * (hb + 1.0) / 2.0
        val t = top + (height - size.height) * (vb + 1.0) / 2.0
        return MtRect(l, t, l + size.width, t + size.height)
    }

    /**
     * Fraction of this rectangle covered by [other], zero to one.
     */
    public fun visibleFractionWithin(other: MtRect): Double {
        if (area <= 0.0) return 0.0
        return (intersect(other).area / area).coerceIn(0.0, 1.0)
    }

    public companion object {
        /**
         * The empty rectangle at the origin.
         */
        public val Zero: MtRect = MtRect(0.0, 0.0, 0.0, 0.0)

        /**
         * Builds a rectangle from an offset and a size.
         */
        public fun fromOffsetSize(
            offset: MtOffset,
            size: MtSize,
        ): MtRect = MtRect(offset.x, offset.y, offset.x + size.width, offset.y + size.height)

        /**
         * Builds a rectangle from a center point and a size.
         */
        public fun fromCenter(
            center: MtOffset,
            size: MtSize,
        ): MtRect =
            MtRect(
                center.x - size.width / 2.0,
                center.y - size.height / 2.0,
                center.x + size.width / 2.0,
                center.y + size.height / 2.0,
            )
    }
}

/**
 * Padding or margin amounts for the four sides.
 */
public data class MtInsets(
    public val left: Double = 0.0,
    public val top: Double = 0.0,
    public val right: Double = 0.0,
    public val bottom: Double = 0.0,
) {
    public val horizontal: Double get() = left + right
    public val vertical: Double get() = top + bottom
    public val isZero: Boolean get() = left == 0.0 && top == 0.0 && right == 0.0 && bottom == 0.0

    public operator fun plus(other: MtInsets): MtInsets =
        MtInsets(
            left + other.left,
            top + other.top,
            right + other.right,
            bottom + other.bottom,
        )

    public operator fun times(factor: Double): MtInsets =
        MtInsets(left * factor, top * factor, right * factor, bottom * factor)

    /**
     * Mirrors left and right for right-to-left layout.
     */
    public fun mirrored(): MtInsets = MtInsets(right, top, left, bottom)

    /**
     * Clamps every side to at least zero.
     */
    public fun coerced(): MtInsets = MtInsets(max(0.0, left), max(0.0, top), max(0.0, right), max(0.0, bottom))

    /**
     * Largest side value.
     */
    public fun maxSide(): Double = max(max(left, right), max(top, bottom))

    public companion object {
        /**
         * No insets.
         */
        public val Zero: MtInsets = MtInsets()

        /**
         * Same inset on every side.
         */
        public fun all(value: Double): MtInsets = MtInsets(value, value, value, value)

        /**
         * Symmetric horizontal and vertical insets.
         */
        public fun symmetric(
            horizontal: Double,
            vertical: Double,
        ): MtInsets = MtInsets(horizontal, vertical, horizontal, vertical)

        /**
         * Only left and right insets.
         */
        public fun horizontal(value: Double): MtInsets = MtInsets(left = value, right = value)

        /**
         * Only top and bottom insets.
         */
        public fun vertical(value: Double): MtInsets = MtInsets(top = value, bottom = value)
    }
}

/**
 * Main axis of a linear container or scroll view.
 */
public enum class MtAxis {
    Horizontal,
    Vertical,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtAxis,
        ): MtAxis {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Reading direction used to mirror start and end.
 */
public enum class MtLayoutDirection {
    Ltr,
    Rtl,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtLayoutDirection,
        ): MtLayoutDirection {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Horizontal placement of a child inside its parent.
 */
public enum class MtHorizontalAlignment {
    Start,
    Center,
    End,
    Stretch,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtHorizontalAlignment,
        ): MtHorizontalAlignment {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Vertical placement of a child inside its parent.
 */
public enum class MtVerticalAlignment {
    Top,
    Center,
    Bottom,
    Stretch,
    Baseline,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtVerticalAlignment,
        ): MtVerticalAlignment {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Distribution of leftover main-axis space between children.
 */
public enum class MtArrangement {
    Start,
    Center,
    End,
    SpaceBetween,
    SpaceAround,
    SpaceEvenly,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtArrangement,
        ): MtArrangement {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * How image content fills its bounds.
 */
public enum class MtContentScale {
    Fit,
    Crop,
    FillBounds,
    Inside,
    None,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtContentScale,
        ): MtContentScale {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Horizontal alignment of text lines.
 */
public enum class MtTextAlign {
    Start,
    Center,
    End,
    Justify,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtTextAlign,
        ): MtTextAlign {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * What happens when content exceeds its bounds.
 */
public enum class MtOverflow {
    Clip,
    Visible,
    Ellipsis,
    Scroll,
    ;

    public companion object {
/**
         * Parses a prop string, case and separator insensitive, or returns [fallback].
         */
        public fun parse(
            raw: String?,
            fallback: MtOverflow,
        ): MtOverflow {
            if (raw == null) return fallback
            val key = raw.lowercase().filter { it.isLetterOrDigit() }
            return entries.firstOrNull { it.name.lowercase() == key } ?: fallback
        }
    }
}

/**
 * Nine-point alignment expressed as horizontal and vertical bias.
 * Bias minus one is start or top, zero is center, one is end or bottom.
 */
public data class MtAlignment(
    public val horizontalBias: Double,
    public val verticalBias: Double,
) {
    /**
     * Places [size] inside [bounds] at this alignment.
     */
    public fun place(
        size: MtSize,
        bounds: MtRect,
    ): MtRect = bounds.aligned(size, horizontalBias, verticalBias)

    public companion object {
/**
         * Alignment TopStart.
         */
        public val TopStart: MtAlignment = MtAlignment(-1.0, -1.0)

/**
         * Alignment TopCenter.
         */
        public val TopCenter: MtAlignment = MtAlignment(0.0, -1.0)

/**
         * Alignment TopEnd.
         */
        public val TopEnd: MtAlignment = MtAlignment(1.0, -1.0)

/**
         * Alignment CenterStart.
         */
        public val CenterStart: MtAlignment = MtAlignment(-1.0, 0.0)

/**
         * Alignment Center.
         */
        public val Center: MtAlignment = MtAlignment(0.0, 0.0)

/**
         * Alignment CenterEnd.
         */
        public val CenterEnd: MtAlignment = MtAlignment(1.0, 0.0)

/**
         * Alignment BottomStart.
         */
        public val BottomStart: MtAlignment = MtAlignment(-1.0, 1.0)

/**
         * Alignment BottomCenter.
         */
        public val BottomCenter: MtAlignment = MtAlignment(0.0, 1.0)

/**
         * Alignment BottomEnd.
         */
        public val BottomEnd: MtAlignment = MtAlignment(1.0, 1.0)

/**
         * Parses names like center, topStart, bottom-end; defaults to center.
         */
        public fun parse(raw: String?): MtAlignment {
            if (raw == null) return Center
            val key = raw.lowercase().filter { it.isLetter() }
            return when (key) {
                "topstart" -> TopStart
                "topcenter" -> TopCenter
                "topend" -> TopEnd
                "centerstart" -> CenterStart
                "center" -> Center
                "centerend" -> CenterEnd
                "bottomstart" -> BottomStart
                "bottomcenter" -> BottomCenter
                "bottomend" -> BottomEnd
                "start" -> CenterStart
                "end" -> CenterEnd
                "top" -> TopCenter
                "bottom" -> BottomCenter
                else -> Center
            }
        }
    }
}

/**
 * Measure constraints passed from a parent to a child.
 * A max of [MT_UNBOUNDED] means the axis is unconstrained, which happens
 * inside scroll containers. Min values force an exact size when they
 * equal the max.
 */
public data class MtConstraints(
    public val minWidth: Double = 0.0,
    public val maxWidth: Double = MT_UNBOUNDED,
    public val minHeight: Double = 0.0,
    public val maxHeight: Double = MT_UNBOUNDED,
) {
    public val hasBoundedWidth: Boolean get() = maxWidth != MT_UNBOUNDED
    public val hasBoundedHeight: Boolean get() = maxHeight != MT_UNBOUNDED
    public val hasFixedWidth: Boolean get() = minWidth == maxWidth
    public val hasFixedHeight: Boolean get() = minHeight == maxHeight
    public val isTight: Boolean get() = hasFixedWidth && hasFixedHeight
    public val maxSize: MtSize get() = MtSize(maxWidth, maxHeight)
    public val minSize: MtSize get() = MtSize(minWidth, minHeight)

    /**
     * Clamps [size] into these constraints.
     */
    public fun constrain(size: MtSize): MtSize =
        MtSize(
            size.width.coerceIn(minWidth, maxWidth),
            size.height.coerceIn(minHeight, maxHeight),
        )

    /**
     * Clamps a width into the horizontal range.
     */
    public fun constrainWidth(width: Double): Double = width.coerceIn(minWidth, maxWidth)

    /**
     * Clamps a height into the vertical range.
     */
    public fun constrainHeight(height: Double): Double = height.coerceIn(minHeight, maxHeight)

    /**
     * Drops minimums so the child may be smaller than the parent.
     */
    public fun loosen(): MtConstraints = copy(minWidth = 0.0, minHeight = 0.0)

    /**
     * Forces an exact width when bounded.
     */
    public fun tightenWidth(width: Double): MtConstraints {
        val w = constrainWidth(width)
        return copy(minWidth = w, maxWidth = w)
    }

    /**
     * Forces an exact height when bounded.
     */
    public fun tightenHeight(height: Double): MtConstraints {
        val h = constrainHeight(height)
        return copy(minHeight = h, maxHeight = h)
    }

    /**
     * Forces an exact size, clamped into the current ranges.
     */
    public fun tighten(size: MtSize): MtConstraints {
        val s = constrain(size)
        return MtConstraints(s.width, s.width, s.height, s.height)
    }

    /**
     * Shrinks the available space by [insets], as padding does.
     */
    public fun deflate(insets: MtInsets): MtConstraints {
        val h = insets.horizontal
        val v = insets.vertical
        return MtConstraints(
            minWidth = max(0.0, minWidth - h),
            maxWidth = if (hasBoundedWidth) max(0.0, maxWidth - h) else MT_UNBOUNDED,
            minHeight = max(0.0, minHeight - v),
            maxHeight = if (hasBoundedHeight) max(0.0, maxHeight - v) else MT_UNBOUNDED,
        )
    }

    /**
     * Makes the vertical axis unbounded, for vertical scrolling.
     */
    public fun unboundedHeight(): MtConstraints = copy(minHeight = 0.0, maxHeight = MT_UNBOUNDED)

    /**
     * Makes the horizontal axis unbounded, for horizontal scrolling.
     */
    public fun unboundedWidth(): MtConstraints = copy(minWidth = 0.0, maxWidth = MT_UNBOUNDED)

    /**
     * Intersects with [other] ranges; result may be empty when disjoint.
     */
    public fun intersect(other: MtConstraints): MtConstraints {
        val loW = max(minWidth, other.minWidth)
        val hiW = min(maxWidth, other.maxWidth)
        val loH = max(minHeight, other.minHeight)
        val hiH = min(maxHeight, other.maxHeight)
        return MtConstraints(loW, max(loW, hiW), loH, max(loH, hiH))
    }

    /**
     * True when [size] satisfies every bound.
     */
    public fun satisfiedBy(size: MtSize): Boolean =
        size.width in minWidth..maxWidth && size.height in minHeight..maxHeight

    public companion object {
        /**
         * No constraint on either axis.
         */
        public val Unbounded: MtConstraints = MtConstraints()

        /**
         * Exact size constraints.
         */
        public fun fixed(size: MtSize): MtConstraints =
            MtConstraints(
                size.width,
                size.width,
                size.height,
                size.height,
            )

        /**
         * At most [size], at least zero.
         */
        public fun atMost(size: MtSize): MtConstraints = MtConstraints(0.0, size.width, 0.0, size.height)

        /**
         * At least [size], unbounded above.
         */
        public fun atLeast(size: MtSize): MtConstraints =
            MtConstraints(size.width, MT_UNBOUNDED, size.height, MT_UNBOUNDED)
    }
}

/**
 * Density conversion between density-independent units, pixels
 * and scaled text units. Font scale multiplies text sizes only.
 */
public data class MtDensity(
    public val density: Double = 1.0,
    public val fontScale: Double = 1.0,
) {
    public fun dpToPx(dp: Double): Double = dp * density

    public fun pxToDp(px: Double): Double = if (density == 0.0) 0.0 else px / density

    public fun spToPx(sp: Double): Double = sp * density * fontScale

    public fun pxToSp(px: Double): Double = if (density == 0.0 || fontScale == 0.0) 0.0 else px / density / fontScale

    public fun dpToSp(dp: Double): Double = if (fontScale == 0.0) dp else dp / fontScale

    public fun sizeToPx(size: MtSize): MtSize = MtSize(dpToPx(size.width), dpToPx(size.height))

    public fun rectToPx(rect: MtRect): MtRect =
        MtRect(
            dpToPx(rect.left),
            dpToPx(rect.top),
            dpToPx(rect.right),
            dpToPx(rect.bottom),
        )

    public companion object {
        /**
         * One unit equals one pixel, font scale one.
         */
        public val Default: MtDensity = MtDensity()
    }
}

/**
 * Width size classes used for adaptive layout decisions.
 */
public enum class MtWindowWidthClass { Compact, Medium, Expanded, Large, ExtraLarge }

/**
 * Height size classes used for adaptive layout decisions.
 */
public enum class MtWindowHeightClass { Compact, Medium, Expanded }

/**
 * Classifies a viewport into window size classes using the
 * breakpoints shared by the supported targets.
 */
public object MtWindowClasses {
    /**
     * Width class for a viewport [width] in density-independent units.
     */
    public fun widthClass(width: Double): MtWindowWidthClass =
        when {
            width < 600.0 -> MtWindowWidthClass.Compact
            width < 840.0 -> MtWindowWidthClass.Medium
            width < 1200.0 -> MtWindowWidthClass.Expanded
            width < 1600.0 -> MtWindowWidthClass.Large
            else -> MtWindowWidthClass.ExtraLarge
        }

    /**
     * Height class for a viewport [height] in density-independent units.
     */
    public fun heightClass(height: Double): MtWindowHeightClass =
        when {
            height < 480.0 -> MtWindowHeightClass.Compact
            height < 900.0 -> MtWindowHeightClass.Medium
            else -> MtWindowHeightClass.Expanded
        }

    /**
     * Suggested column count for a grid in a viewport of [width].
     */
    public fun suggestedColumns(width: Double): Int =
        when (widthClass(width)) {
            MtWindowWidthClass.Compact -> 2
            MtWindowWidthClass.Medium -> 3
            MtWindowWidthClass.Expanded -> 4
            MtWindowWidthClass.Large -> 6
            MtWindowWidthClass.ExtraLarge -> 8
        }

    /**
     * True when a navigation rail fits better than a bottom bar.
     */
    public fun prefersRail(width: Double): Boolean = width >= 600.0

    /**
     * True when master and detail panes can sit side by side.
     */
    public fun prefersTwoPane(width: Double): Boolean = width >= 840.0
}
