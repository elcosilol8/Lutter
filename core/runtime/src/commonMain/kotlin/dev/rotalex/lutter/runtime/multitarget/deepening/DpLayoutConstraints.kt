package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MT_UNBOUNDED
import dev.rotalex.lutter.runtime.multitarget.MtAxis
import dev.rotalex.lutter.runtime.multitarget.MtConstraints
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * One axis of a sizing constraint: a minimum, a maximum and the
 * preferred size a node asks for before negotiation. The solver
 * resolves preferred against min/max and the space actually offered.
 */
public data class DpAxisConstraint(
    public val min: Double = 0.0,
    public val max: Double = MT_UNBOUNDED,
    public val preferred: Double? = null,
) {
    /**
     * True when min equals max, forcing one exact size.
     */
    public val isTight: Boolean get() = min == max

    /**
     * True when the maximum is finite.
     */
    public val isBounded: Boolean get() = max != MT_UNBOUNDED

    /**
     * True when the range is contradictory (min above max).
     */
    public val isContradictory: Boolean get() = min > max

    /**
     * Clamps [value] into this axis range.
     */
    public fun clamp(value: Double): Double = if (isContradictory) min else value.coerceIn(min, max)

    /**
     * Resolves the final size given [available] space: preferred wins
     * when present, otherwise the node fills bounded space up to max,
     * then the result is clamped into the range.
     */
    public fun resolve(available: Double): Double {
        val wanted = preferred ?: minOf(available, max)
        return clamp(minOf(wanted, maxOf(min, available)))
    }

    /**
     * Intersection with [other]; preferred values merge by taking the
     * tighter (smaller) preference when both are present.
     */
    public fun intersect(other: DpAxisConstraint): DpAxisConstraint =
        DpAxisConstraint(
            min = maxOf(min, other.min),
            max = minOf(max, other.max),
            preferred =
                when {
                    preferred == null -> other.preferred
                    other.preferred == null -> preferred
                    else -> minOf(preferred, other.preferred)
                },
        )

    /**
     * Union covering both ranges; preferred merges by the larger ask.
     */
    public fun union(other: DpAxisConstraint): DpAxisConstraint =
        DpAxisConstraint(
            min = minOf(min, other.min),
            max = maxOf(max, other.max),
            preferred =
                when {
                    preferred == null -> other.preferred
                    other.preferred == null -> preferred
                    else -> maxOf(preferred, other.preferred)
                },
        )

    /**
     * Shrinks the range by [amount], as padding or borders do.
     */
    public fun deflate(amount: Double): DpAxisConstraint =
        DpAxisConstraint(
            min = maxOf(0.0, min - amount),
            max = if (isBounded) maxOf(0.0, max - amount) else MT_UNBOUNDED,
            preferred = preferred?.let { maxOf(0.0, it - amount) },
        )

    /**
     * Grows the range by [amount].
     */
    public fun inflate(amount: Double): DpAxisConstraint =
        DpAxisConstraint(
            min = min + amount,
            max = if (isBounded) max + amount else MT_UNBOUNDED,
            preferred = preferred?.plus(amount),
        )

    /**
     * Drops the minimum so the node may shrink below its ask.
     */
    public fun loosen(): DpAxisConstraint = copy(min = 0.0)

    /**
     * Forces an exact size, clamped into the current range.
     */
    public fun tighten(size: Double): DpAxisConstraint {
        val exact = clamp(size)
        return DpAxisConstraint(exact, exact, exact)
    }

    /**
     * Removes the upper bound, as scroll containers do.
     */
    public fun unbound(): DpAxisConstraint = copy(max = MT_UNBOUNDED)

    /**
     * Scales every bound by [factor] (density or font scale).
     */
    public fun scale(factor: Double): DpAxisConstraint =
        DpAxisConstraint(
            min = min * factor,
            max = if (isBounded) max * factor else MT_UNBOUNDED,
            preferred = preferred?.times(factor),
        )

    /**
     * Overflow amount when [size] exceeds the maximum, else zero.
     */
    public fun overflow(size: Double): Double = maxOf(0.0, size - max)

    /**
     * Shortfall when [size] is below the minimum, else zero.
     */
    public fun shortfall(size: Double): Double = maxOf(0.0, min - size)

    public companion object {
        /**
         * Exact size constraint.
         */
        public fun exact(size: Double): DpAxisConstraint = DpAxisConstraint(size, size, size)

        /**
         * At most [max], preferring to fill.
         */
        public fun atMost(max: Double): DpAxisConstraint = DpAxisConstraint(0.0, max, null)

        /**
         * At least [min], unbounded above.
         */
        public fun atLeast(min: Double): DpAxisConstraint = DpAxisConstraint(min, MT_UNBOUNDED, null)

        /**
         * Preferred size with no hard bounds.
         */
        public fun wrap(preferred: Double): DpAxisConstraint = DpAxisConstraint(0.0, MT_UNBOUNDED, preferred)
    }
}

/**
 * How a dimension is specified before solving: absolute, percentage of
 * the parent, fraction of the remaining space, aspect-derived, or
 * intrinsic to the content. Resolution needs a context because
 * percentages and aspect ratios refer to other quantities.
 */
public sealed interface DpDimension {
    /**
     * Fixed size in density-independent units.
     */
    public data class Fixed(
        public val value: Double,
    ) : DpDimension

    /**
     * Fraction of the parent's size on the same axis.
     */
    public data class Percent(
        public val fraction: Double,
    ) : DpDimension

    /**
     * Fraction of the space remaining after siblings are placed.
     */
    public data class FractionOfRemaining(
        public val fraction: Double,
    ) : DpDimension

    /**
     * Derived from the other axis through an aspect ratio (w/h).
     */
    public data class Aspect(
        public val ratio: Double,
    ) : DpDimension

    /**
     * Smallest size the content can take without clipping.
     */
    public data object MinContent : DpDimension

    /**
     * Size the content takes with no wrapping.
     */
    public data object MaxContent : DpDimension

    /**
     * Fit content, clamped between min-content and available space.
     */
    public data object FitContent : DpDimension

    /**
     * Fill all offered space.
     */
    public data object Fill : DpDimension

    /**
     * Automatic: the layout algorithm decides.
     */
    public data object Auto : DpDimension

    /**
     * Clamped dimension: [inner] resolved then bounded by min/max,
     * where the bounds themselves may be dimensions.
     */
    public data class Clamped(
        public val inner: DpDimension,
        public val min: DpDimension? = null,
        public val max: DpDimension? = null,
    ) : DpDimension

    /**
     * Sum of two dimensions, for calc-like expressions.
     */
    public data class Sum(
        public val first: DpDimension,
        public val second: DpDimension,
    ) : DpDimension

    /**
     * Difference of two dimensions, floored at zero.
     */
    public data class Difference(
        public val first: DpDimension,
        public val second: DpDimension,
    ) : DpDimension

    /**
     * Scaled dimension.
     */
    public data class Scaled(
        public val inner: DpDimension,
        public val factor: Double,
    ) : DpDimension
}

/**
 * Quantities a [DpDimension] may refer to while resolving.
 */
public data class DpDimensionContext(
    public val parentSize: Double = MT_UNBOUNDED,
    public val remaining: Double = MT_UNBOUNDED,
    public val otherAxisSize: Double = 0.0,
    public val minContent: Double = 0.0,
    public val maxContent: Double = 0.0,
    public val available: Double = MT_UNBOUNDED,
    public val isHorizontal: Boolean = true,
)

/**
 * Resolves [DpDimension] specifications into concrete sizes.
 */
public object DpDimensionResolver {
    /**
     * Resolves [dimension] against [context]. Unbounded references
     * fall back to max-content so results stay finite.
     */
    public fun resolve(
        dimension: DpDimension,
        context: DpDimensionContext,
    ): Double =
        when (dimension) {
            is DpDimension.Fixed -> {
                maxOf(0.0, dimension.value)
            }

            is DpDimension.Percent -> {
                finiteBase(context.parentSize, context) * dimension.fraction
            }

            is DpDimension.FractionOfRemaining -> {
                finiteBase(context.remaining, context) * dimension.fraction
            }

            is DpDimension.Aspect -> {
                if (dimension.ratio <= 0.0) {
                    context.maxContent
                } else if (context.isHorizontal) {
                    context.otherAxisSize * dimension.ratio
                } else {
                    context.otherAxisSize / dimension.ratio
                }
            }

            DpDimension.MinContent -> {
                context.minContent
            }

            DpDimension.MaxContent -> {
                context.maxContent
            }

            DpDimension.FitContent -> {
                fitContent(context)
            }

            DpDimension.Fill -> {
                finiteBase(context.available, context)
            }

            DpDimension.Auto -> {
                context.maxContent
            }

            is DpDimension.Clamped -> {
                var value = resolve(dimension.inner, context)
                dimension.min?.let { value = maxOf(value, resolve(it, context)) }
                dimension.max?.let { value = minOf(value, resolve(it, context)) }
                maxOf(0.0, value)
            }

            is DpDimension.Sum -> {
                resolve(dimension.first, context) + resolve(dimension.second, context)
            }

            is DpDimension.Difference -> {
                maxOf(
                    0.0,
                    resolve(dimension.first, context) - resolve(dimension.second, context),
                )
            }

            is DpDimension.Scaled -> {
                maxOf(0.0, resolve(dimension.inner, context) * dimension.factor)
            }
        }

    private fun finiteBase(
        value: Double,
        context: DpDimensionContext,
    ): Double = if (value == MT_UNBOUNDED) context.maxContent else value

    /**
     * CSS fit-content: min(max-content, max(min-content, available)).
     */
    public fun fitContent(context: DpDimensionContext): Double {
        val available =
            if (context.available == MT_UNBOUNDED) {
                context.maxContent
            } else {
                context.available
            }
        return minOf(context.maxContent, maxOf(context.minContent, available))
    }

    /**
     * True when resolution needs the parent size (percentages).
     */
    public fun dependsOnParent(dimension: DpDimension): Boolean =
        when (dimension) {
            is DpDimension.Percent -> {
                true
            }

            is DpDimension.Clamped -> {
                dependsOnParent(dimension.inner) ||
                    (dimension.min?.let { dependsOnParent(it) } ?: false) ||
                    (dimension.max?.let { dependsOnParent(it) } ?: false)
            }

            is DpDimension.Sum -> {
                dependsOnParent(dimension.first) || dependsOnParent(dimension.second)
            }

            is DpDimension.Difference -> {
                dependsOnParent(dimension.first) || dependsOnParent(dimension.second)
            }

            is DpDimension.Scaled -> {
                dependsOnParent(dimension.inner)
            }

            else -> {
                false
            }
        }

    /**
     * True when resolution needs intrinsic content measurements.
     */
    public fun dependsOnContent(dimension: DpDimension): Boolean =
        when (dimension) {
            DpDimension.MinContent, DpDimension.MaxContent, DpDimension.FitContent,
            DpDimension.Auto,
            -> {
                true
            }

            is DpDimension.Clamped -> {
                dependsOnContent(dimension.inner)
            }

            is DpDimension.Sum -> {
                dependsOnContent(dimension.first) || dependsOnContent(dimension.second)
            }

            is DpDimension.Difference -> {
                dependsOnContent(dimension.first) || dependsOnContent(dimension.second)
            }

            is DpDimension.Scaled -> {
                dependsOnContent(dimension.inner)
            }

            else -> {
                false
            }
        }

    /**
     * Parses a dimension spec such as "120", "50%", "1fr", "auto",
     * "min-content", "max-content", "fit-content", "fill" or "16/9".
     * Returns null for unrecognized input.
     */
    public fun parse(raw: String): DpDimension? {
        val text = raw.trim().lowercase()
        if (text.isEmpty()) return null
        return when {
            text == "auto" -> {
                DpDimension.Auto
            }

            text == "min-content" -> {
                DpDimension.MinContent
            }

            text == "max-content" -> {
                DpDimension.MaxContent
            }

            text == "fit-content" -> {
                DpDimension.FitContent
            }

            text == "fill" -> {
                DpDimension.Fill
            }

            text.endsWith("%") -> {
                text
                    .dropLast(1)
                    .toDoubleOrNull()
                    ?.let { DpDimension.Percent(it / 100.0) }
            }

            text.endsWith("fr") -> {
                text
                    .dropLast(2)
                    .toDoubleOrNull()
                    ?.let { DpDimension.FractionOfRemaining(it) }
            }

            text.contains("/") -> {
                val parts = text.split("/")
                val w = parts.getOrNull(0)?.trim()?.toDoubleOrNull()
                val h = parts.getOrNull(1)?.trim()?.toDoubleOrNull()
                if (w != null && h != null && h != 0.0) DpDimension.Aspect(w / h) else null
            }

            text.endsWith("dp") -> {
                text
                    .dropLast(2)
                    .toDoubleOrNull()
                    ?.let { DpDimension.Fixed(it) }
            }

            else -> {
                text.toDoubleOrNull()?.let { DpDimension.Fixed(it) }
            }
        }
    }

    /**
     * Renders a dimension back to its spec string.
     */
    public fun render(dimension: DpDimension): String =
        when (dimension) {
            is DpDimension.Fixed -> trimNumber(dimension.value)
            is DpDimension.Percent -> trimNumber(dimension.fraction * 100.0) + "%"
            is DpDimension.FractionOfRemaining -> trimNumber(dimension.fraction) + "fr"
            is DpDimension.Aspect -> trimNumber(dimension.ratio) + "/1"
            DpDimension.MinContent -> "min-content"
            DpDimension.MaxContent -> "max-content"
            DpDimension.FitContent -> "fit-content"
            DpDimension.Fill -> "fill"
            DpDimension.Auto -> "auto"
            is DpDimension.Clamped -> "clamp(" + render(dimension.inner) + ")"
            is DpDimension.Sum -> render(dimension.first) + " + " + render(dimension.second)
            is DpDimension.Difference -> render(dimension.first) + " - " + render(dimension.second)
            is DpDimension.Scaled -> render(dimension.inner) + " * " + trimNumber(dimension.factor)
        }

    private fun trimNumber(value: Double): String =
        if (value == kotlin.math.floor(value)) value.toLong().toString() else value.toString()
}

/**
 * Two-axis constraint set used by the deepening solvers, convertible
 * to and from the runtime [MtConstraints].
 */
public data class DpConstraints2(
    public val width: DpAxisConstraint = DpAxisConstraint(),
    public val height: DpAxisConstraint = DpAxisConstraint(),
) {
    /**
     * Axis constraint for [axis].
     */
    public fun axis(axis: MtAxis): DpAxisConstraint = if (axis == MtAxis.Horizontal) width else height

    /**
     * Copy with one axis replaced.
     */
    public fun withAxis(
        axis: MtAxis,
        value: DpAxisConstraint,
    ): DpConstraints2 = if (axis == MtAxis.Horizontal) copy(width = value) else copy(height = value)

    /**
     * Clamps a size into both axes.
     */
    public fun clamp(size: MtSize): MtSize = MtSize(width.clamp(size.width), height.clamp(size.height))

    /**
     * Resolves a size given the offered space on both axes.
     */
    public fun resolve(available: MtSize): MtSize =
        MtSize(
            width.resolve(available.width),
            height.resolve(available.height),
        )

    /**
     * Intersection with [other] on both axes.
     */
    public fun intersect(other: DpConstraints2): DpConstraints2 =
        DpConstraints2(
            width.intersect(other.width),
            height.intersect(other.height),
        )

    /**
     * Shrinks by [insets], as padding does before measuring children.
     */
    public fun deflate(insets: MtInsets): DpConstraints2 =
        DpConstraints2(
            width.deflate(insets.horizontal),
            height.deflate(insets.vertical),
        )

    /**
     * Grows by [insets].
     */
    public fun inflate(insets: MtInsets): DpConstraints2 =
        DpConstraints2(
            width.inflate(insets.horizontal),
            height.inflate(insets.vertical),
        )

    /**
     * Drops both minimums.
     */
    public fun loosen(): DpConstraints2 = DpConstraints2(width.loosen(), height.loosen())

    /**
     * Forces an exact size clamped into the current ranges.
     */
    public fun tighten(size: MtSize): DpConstraints2 =
        DpConstraints2(
            width.tighten(size.width),
            height.tighten(size.height),
        )

    /**
     * Makes one axis unbounded (scroll direction).
     */
    public fun unbound(axis: MtAxis): DpConstraints2 = withAxis(axis, axis(axis).unbound())

    /**
     * Swaps axes, as when the viewport rotates.
     */
    public fun transposed(): DpConstraints2 = DpConstraints2(height, width)

    /**
     * True when both axes force exact sizes.
     */
    public val isTight: Boolean get() = width.isTight && height.isTight

    /**
     * True when either axis is contradictory.
     */
    public val isContradictory: Boolean
        get() = width.isContradictory || height.isContradictory

    /**
     * Overflow of [size] beyond the maximums, per axis.
     */
    public fun overflow(size: MtSize): MtSize =
        MtSize(
            width.overflow(size.width),
            height.overflow(size.height),
        )

    /**
     * Converts to runtime constraints, dropping preferences.
     */
    public fun toMt(): MtConstraints =
        MtConstraints(
            minWidth = width.min,
            maxWidth = width.max,
            minHeight = height.min,
            maxHeight = height.max,
        )

    public companion object {
        /**
         * Builds from runtime constraints.
         */
        public fun fromMt(constraints: MtConstraints): DpConstraints2 =
            DpConstraints2(
                DpAxisConstraint(constraints.minWidth, constraints.maxWidth),
                DpAxisConstraint(constraints.minHeight, constraints.maxHeight),
            )

        /**
         * Exact size on both axes.
         */
        public fun exact(size: MtSize): DpConstraints2 =
            DpConstraints2(
                DpAxisConstraint.exact(size.width),
                DpAxisConstraint.exact(size.height),
            )

        /**
         * At most [size], preferring to fill.
         */
        public fun atMost(size: MtSize): DpConstraints2 =
            DpConstraints2(
                DpAxisConstraint.atMost(size.width),
                DpAxisConstraint.atMost(size.height),
            )
    }
}

/**
 * Intrinsic sizes of a node: what it needs at minimum and what it
 * wants with unlimited space, per axis, plus baseline distances.
 * Containers combine child intrinsics; leaves report their content.
 */
public data class DpIntrinsics(
    public val minWidth: Double = 0.0,
    public val maxWidth: Double = 0.0,
    public val minHeight: Double = 0.0,
    public val maxHeight: Double = 0.0,
    public val baseline: Double? = null,
) {
    /**
     * Min-content size.
     */
    public val minSize: MtSize get() = MtSize(minWidth, minHeight)

    /**
     * Max-content size.
     */
    public val maxSize: MtSize get() = MtSize(maxWidth, maxHeight)

    /**
     * Distance from the baseline to the bottom at max height.
     */
    public val descent: Double? get() = baseline?.let { maxHeight - it }

    /**
     * Grows every intrinsic by [insets] (padding and borders).
     */
    public fun inflate(insets: MtInsets): DpIntrinsics =
        DpIntrinsics(
            minWidth = minWidth + insets.horizontal,
            maxWidth = maxWidth + insets.horizontal,
            minHeight = minHeight + insets.vertical,
            maxHeight = maxHeight + insets.vertical,
            baseline = baseline?.plus(insets.top),
        )

    /**
     * Clamps intrinsics into [constraints].
     */
    public fun clampTo(constraints: DpConstraints2): DpIntrinsics =
        DpIntrinsics(
            minWidth = constraints.width.clamp(minWidth),
            maxWidth = constraints.width.clamp(maxWidth),
            minHeight = constraints.height.clamp(minHeight),
            maxHeight = constraints.height.clamp(maxHeight),
            baseline = baseline,
        )

    /**
     * Ensures max is never below min on either axis.
     */
    public fun normalized(): DpIntrinsics =
        copy(
            maxWidth = maxOf(maxWidth, minWidth),
            maxHeight = maxOf(maxHeight, minHeight),
        )

    public companion object {
        /**
         * Combines children laid out along [axis] with [gap] between
         * them: main axis sums, cross axis takes the maximum. Baseline
         * alignment uses the largest ascent when [alignBaseline] holds.
         */
        public fun combineLinear(
            children: List<DpIntrinsics>,
            axis: MtAxis,
            gap: Double,
            alignBaseline: Boolean = false,
        ): DpIntrinsics {
            if (children.isEmpty()) return DpIntrinsics()
            val gaps = gap * (children.size - 1)
            return if (axis == MtAxis.Horizontal) {
                val ascent = children.mapNotNull { it.baseline }.maxOrNull()
                val descent = children.mapNotNull { it.descent }.maxOrNull()
                DpIntrinsics(
                    minWidth = children.sumOf { it.minWidth } + gaps,
                    maxWidth = children.sumOf { it.maxWidth } + gaps,
                    minHeight = children.maxOf { it.minHeight },
                    maxHeight =
                        if (alignBaseline && ascent != null && descent != null) {
                            maxOf(children.maxOf { it.maxHeight }, ascent + descent)
                        } else {
                            children.maxOf { it.maxHeight }
                        },
                    baseline = ascent,
                )
            } else {
                DpIntrinsics(
                    minWidth = children.maxOf { it.minWidth },
                    maxWidth = children.maxOf { it.maxWidth },
                    minHeight = children.sumOf { it.minHeight } + gaps,
                    maxHeight = children.sumOf { it.maxHeight } + gaps,
                    baseline = children.firstOrNull()?.baseline,
                )
            }
        }

        /**
         * Combines stacked children: maximum on both axes.
         */
        public fun combineStack(children: List<DpIntrinsics>): DpIntrinsics {
            if (children.isEmpty()) return DpIntrinsics()
            return DpIntrinsics(
                minWidth = children.maxOf { it.minWidth },
                maxWidth = children.maxOf { it.maxWidth },
                minHeight = children.maxOf { it.minHeight },
                maxHeight = children.maxOf { it.maxHeight },
                baseline = children.mapNotNull { it.baseline }.maxOrNull(),
            )
        }

        /**
         * Leaf intrinsics from a fixed content size.
         */
        public fun leaf(
            size: MtSize,
            baseline: Double? = null,
        ): DpIntrinsics = DpIntrinsics(size.width, size.width, size.height, size.height, baseline)
    }
}

/**
 * Aspect-ratio solving: given one axis and constraints on both,
 * derives the other axis and reports which bound decided the result.
 */
public object DpAspectSolver {
    /**
     * Outcome of an aspect solve.
     */
    public data class Result(
        public val size: MtSize,
        public val limitedByWidth: Boolean,
        public val limitedByHeight: Boolean,
        public val ratioPreserved: Boolean,
    )

    /**
     * Largest size with aspect [ratio] (w/h) fitting [constraints],
     * preferring to fill the width when both axes are unbounded.
     */
    public fun fit(
        ratio: Double,
        constraints: DpConstraints2,
    ): Result {
        if (ratio <= 0.0) {
            return Result(constraints.resolve(MtSize(0.0, 0.0)), false, false, false)
        }
        val maxW = if (constraints.width.isBounded) constraints.width.max else null
        val maxH = if (constraints.height.isBounded) constraints.height.max else null
        var w: Double
        var h: Double
        when {
            maxW != null && maxH != null -> {
                if (maxW / ratio <= maxH) {
                    w = maxW
                    h = maxW / ratio
                } else {
                    h = maxH
                    w = maxH * ratio
                }
            }

            maxW != null -> {
                w = maxW
                h = maxW / ratio
            }

            maxH != null -> {
                h = maxH
                w = maxH * ratio
            }

            else -> {
                w = constraints.width.preferred ?: constraints.width.min
                h = w / ratio
            }
        }
        val clamped = constraints.clamp(MtSize(w, h))
        return Result(
            size = clamped,
            limitedByWidth = maxW != null && DpMath.approx(clamped.width, maxW, 1.0e-6),
            limitedByHeight = maxH != null && DpMath.approx(clamped.height, maxH, 1.0e-6),
            ratioPreserved =
                clamped.height > 0.0 &&
                    DpMath.approx(clamped.width / clamped.height, ratio, 1.0e-6),
        )
    }

    /**
     * Smallest size with aspect [ratio] covering [target].
     */
    public fun cover(
        ratio: Double,
        target: MtSize,
    ): MtSize {
        if (ratio <= 0.0 || target.isEmpty) return target
        return if (target.width / target.height < ratio) {
            MtSize(target.height * ratio, target.height)
        } else {
            MtSize(target.width, target.width / ratio)
        }
    }

    /**
     * Height for [width] at [ratio], clamped by [axis].
     */
    public fun heightForWidth(
        width: Double,
        ratio: Double,
        axis: DpAxisConstraint,
    ): Double = if (ratio <= 0.0) axis.clamp(0.0) else axis.clamp(width / ratio)

    /**
     * Width for [height] at [ratio], clamped by [axis].
     */
    public fun widthForHeight(
        height: Double,
        ratio: Double,
        axis: DpAxisConstraint,
    ): Double = axis.clamp(height * ratio)
}
