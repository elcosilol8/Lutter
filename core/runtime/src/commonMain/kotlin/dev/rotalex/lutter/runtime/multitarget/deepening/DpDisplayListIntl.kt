package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtColor
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * One recorded draw operation. The display list is data: hosts
 * replay it on their canvas, and the runtime can cull, batch and
 * diff it without touching platform APIs.
 */
public sealed interface DpDrawOp {
    /**
     * Axis-aligned bounds used for culling.
     */
    public val bounds: MtRect

    /**
     * Filled rounded rect.
     */
    public data class FillRect(
        public val rect: MtRect,
        public val color: MtColor,
        public val cornerRadius: Double = 0.0,
    ) : DpDrawOp {
        override val bounds: MtRect get() = rect
    }

    /**
     * Stroked rounded rect.
     */
    public data class StrokeRect(
        public val rect: MtRect,
        public val color: MtColor,
        public val strokeWidth: Double = 1.0,
        public val cornerRadius: Double = 0.0,
    ) : DpDrawOp {
        override val bounds: MtRect get() = rect.inflate(strokeWidth / 2.0)
    }

    /**
     * Filled circle.
     */
    public data class FillCircle(
        public val center: MtOffset,
        public val radius: Double,
        public val color: MtColor,
    ) : DpDrawOp {
        override val bounds: MtRect
            get() = MtRect.fromCenter(center, MtSize(radius * 2.0, radius * 2.0))
    }

    /**
     * Line segment with round caps.
     */
    public data class Line(
        public val from: MtOffset,
        public val to: MtOffset,
        public val color: MtColor,
        public val strokeWidth: Double = 1.0,
    ) : DpDrawOp {
        override val bounds: MtRect
            get() =
                MtRect(
                    minOf(from.x, to.x),
                    minOf(from.y, to.y),
                    maxOf(from.x, to.x),
                    maxOf(from.y, to.y),
                ).inflate(strokeWidth / 2.0)
    }

    /**
     * Text run at a baseline origin.
     */
    public data class Text(
        public val text: String,
        public val origin: MtOffset,
        public val fontSize: Double,
        public val color: MtColor,
        public val measuredWidth: Double,
    ) : DpDrawOp {
        override val bounds: MtRect
            get() =
                MtRect(
                    origin.x,
                    origin.y - fontSize,
                    origin.x + measuredWidth,
                    origin.y + fontSize * 0.25,
                )
    }

    /**
     * Image placeholder identified by asset id.
     */
    public data class Image(
        public val assetId: String,
        public val rect: MtRect,
        public val opacity: Double = 1.0,
    ) : DpDrawOp {
        override val bounds: MtRect get() = rect
    }

    /**
     * Push a clip rect; pairs with [PopClip].
     */
    public data class PushClip(
        public val rect: MtRect,
    ) : DpDrawOp {
        override val bounds: MtRect get() = rect
    }

    /**
     * Pop the current clip.
     */
    public data object PopClip : DpDrawOp {
        override val bounds: MtRect get() = MtRect.Zero
    }

    /**
     * Push a transform; pairs with [PopTransform].
     */
    public data class PushTransform(
        public val matrix: DpMatrix,
    ) : DpDrawOp {
        override val bounds: MtRect get() = MtRect.Zero
    }

    /**
     * Pop the current transform.
     */
    public data object PopTransform : DpDrawOp {
        override val bounds: MtRect get() = MtRect.Zero
    }

    /**
     * Layer with opacity, for compositing groups.
     */
    public data class Layer(
        public val opacity: Double,
        public val ops: List<DpDrawOp>,
    ) : DpDrawOp {
        override val bounds: MtRect
            get() =
                ops.fold(MtRect.Zero) { acc, op ->
                    if (acc.isEmpty) op.bounds else acc.union(op.bounds)
                }
    }
}

/**
 * Records draw operations with a transform/clip stack, then
 * optimizes: viewport culling, opaque-cover elimination and
 * same-color batching statistics.
 */
public class DpDisplayListRecorder {
    private val ops = mutableListOf<DpDrawOp>()
    private var transformStack = mutableListOf(DpMatrix.Identity)
    private var clipStack = mutableListOf<MtRect?>()

    /**
     * Recorded operations in paint order.
     */
    public fun ops(): List<DpDrawOp> = ops.toList()

    /**
     * Current transform.
     */
    public val currentTransform: DpMatrix get() = transformStack.last()

    /**
     * Pushes a transform composed with the current one.
     */
    public fun pushTransform(matrix: DpMatrix) {
        ops += DpDrawOp.PushTransform(matrix)
        transformStack += currentTransform * matrix
    }

    /**
     * Pops the transform stack.
     */
    public fun popTransform() {
        ops += DpDrawOp.PopTransform
        if (transformStack.size > 1) transformStack.removeAt(transformStack.size - 1)
    }

    /**
     * Pushes a clip rect in local coordinates.
     */
    public fun pushClip(rect: MtRect) {
        ops += DpDrawOp.PushClip(rect)
        val world = currentTransform.applyRect(rect)
        val parent = clipStack.lastOrNull()
        clipStack += if (parent == null) world else parent.intersect(world)
    }

    /**
     * Pops the clip stack.
     */
    public fun popClip() {
        ops += DpDrawOp.PopClip
        if (clipStack.isNotEmpty()) clipStack.removeAt(clipStack.size - 1)
    }

    /**
     * Records a filled rect.
     */
    public fun fillRect(
        rect: MtRect,
        color: MtColor,
        cornerRadius: Double = 0.0,
    ) {
        ops += DpDrawOp.FillRect(rect, color, cornerRadius)
    }

    /**
     * Records a text run.
     */
    public fun text(
        text: String,
        origin: MtOffset,
        fontSize: Double,
        color: MtColor,
        measuredWidth: Double,
    ) {
        ops += DpDrawOp.Text(text, origin, fontSize, color, measuredWidth)
    }

    /**
     * Records any operation directly.
     */
    public fun record(op: DpDrawOp) {
        ops += op
    }

    /**
     * Operation count.
     */
    public val opCount: Int get() = ops.size
}

/**
 * Display-list optimization passes.
 */
public object DpDisplayListOptimizer {
    /**
     * Removes ops whose bounds miss the viewport. Stack ops are
     * kept so push/pop balance is preserved; layers recurse.
     */
    public fun cull(
        ops: List<DpDrawOp>,
        viewport: MtRect,
    ): List<DpDrawOp> {
        val result = mutableListOf<DpDrawOp>()
        for (op in ops) {
            when (op) {
                is DpDrawOp.PushClip, DpDrawOp.PopClip,
                is DpDrawOp.PushTransform, DpDrawOp.PopTransform,
                -> {
                    result += op
                }

                is DpDrawOp.Layer -> {
                    val inner = cull(op.ops, viewport)
                    if (inner.isNotEmpty()) result += op.copy(ops = inner)
                }

                else -> {
                    if (op.bounds.overlaps(viewport)) result += op
                }
            }
        }
        return result
    }

    /**
     * Removes ops fully covered by a later opaque fill rect, which
     * cannot contribute to the final image.
     */
    public fun removeCovered(ops: List<DpDrawOp>): List<DpDrawOp> {
        val covered = BooleanArray(ops.size)
        for (i in ops.indices) {
            val op = ops[i]
            if (op is DpDrawOp.PushClip ||
                op is DpDrawOp.PopClip ||
                op is DpDrawOp.PushTransform ||
                op is DpDrawOp.PopTransform
            ) {
                continue
            }
            for (j in i + 1 until ops.size) {
                val later = ops[j]
                if (later is DpDrawOp.FillRect &&
                    later.color.alpha == 255 &&
                    later.cornerRadius == 0.0 &&
                    later.rect.contains(op.bounds)
                ) {
                    covered[i] = true
                    break
                }
            }
        }
        return ops.filterIndexed { index, _ -> !covered[index] }
    }

    /**
     * Total painted area, an overdraw proxy.
     */
    public fun paintedArea(ops: List<DpDrawOp>): Double =
        ops.sumOf { op ->
            when (op) {
                is DpDrawOp.Layer -> paintedArea(op.ops)

                is DpDrawOp.PushClip, DpDrawOp.PopClip,
                is DpDrawOp.PushTransform, DpDrawOp.PopTransform,
                -> 0.0

                else -> op.bounds.area
            }
        }

    /**
     * Overdraw factor relative to the viewport area.
     */
    public fun overdrawFactor(
        ops: List<DpDrawOp>,
        viewport: MtRect,
    ): Double = if (viewport.area == 0.0) 0.0 else paintedArea(ops) / viewport.area

    /**
     * Counts ops by kind name for diagnostics.
     */
    public fun countByKind(ops: List<DpDrawOp>): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()

        fun walk(list: List<DpDrawOp>) {
            for (op in list) {
                val name = op::class.simpleName ?: "Unknown"
                counts[name] = (counts[name] ?: 0) + 1
                if (op is DpDrawOp.Layer) walk(op.ops)
            }
        }
        walk(ops)
        return counts
    }
}

/**
 * Locale-aware formatting without platform APIs: number grouping,
 * compact numbers, plural category selection for common locales,
 * relative time and list joining.
 */
public object DpIntl {
    /**
     * Groups an integer with thousands separators.
     */
    public fun groupInteger(
        value: Long,
        separator: Char = ',',
    ): String {
        val negative = value < 0
        val digits = kotlin.math.abs(value).toString()
        val grouped =
            digits
                .reversed()
                .chunked(3)
                .joinToString(separator.toString())
                .reversed()
        return if (negative) "-" + grouped else grouped
    }

    /**
     * Formats a decimal with fixed places and grouping.
     */
    public fun formatDecimal(
        value: Double,
        decimals: Int = 2,
        decimalSeparator: Char = '.',
        groupSeparator: Char = ',',
    ): String {
        val negative = value < 0
        val absolute = kotlin.math.abs(value)
        val whole = kotlin.math.floor(absolute).toLong()
        val fraction = absolute - whole
        var fractionDigits = kotlin.math.round(fraction * pow10(decimals)).toLong()
        var wholeAdjusted = whole
        if (fractionDigits >= pow10(decimals)) {
            fractionDigits = 0
            wholeAdjusted += 1
        }
        val wholeText = groupInteger(wholeAdjusted, groupSeparator)
        val sign = if (negative) "-" else ""
        return if (decimals == 0) {
            sign + wholeText
        } else {
            sign + wholeText + decimalSeparator +
                fractionDigits.toString().padStart(decimals, '0')
        }
    }

    private fun pow10(exponent: Int): Long {
        var result = 1L
        repeat(exponent) { result *= 10L }
        return result
    }

    /**
     * Compact number: 1.2K, 3.4M, 5B.
     */
    public fun compactNumber(value: Double): String {
        val absolute = kotlin.math.abs(value)
        return when {
            absolute >= 1.0e9 -> trimCompact(value / 1.0e9) + "B"
            absolute >= 1.0e6 -> trimCompact(value / 1.0e6) + "M"
            absolute >= 1.0e3 -> trimCompact(value / 1.0e3) + "K"
            else -> DpConverters.formatNumber(value)
        }
    }

    private fun trimCompact(value: Double): String {
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        return DpConverters.formatNumber(rounded)
    }

    /**
     * Plural category for a count in a locale family.
     */
    public fun pluralCategory(
        count: Double,
        locale: String = "en",
    ): String {
        val n = kotlin.math.abs(count)
        return when (locale.substringBefore("-").lowercase()) {
            "ru", "uk", "pl" -> {
                val mod10 = (n % 10).toInt()
                val mod100 = (n % 100).toInt()
                when {
                    n == 1.0 -> "one"
                    mod10 in 2..4 && mod100 !in 12..14 -> "few"
                    mod10 == 0 || mod10 in 5..9 || mod100 in 11..14 -> "many"
                    else -> "other"
                }
            }

            "ar" -> {
                when {
                    n == 0.0 -> "zero"
                    n == 1.0 -> "one"
                    n == 2.0 -> "two"
                    (n % 100).toInt() in 3..10 -> "few"
                    (n % 100).toInt() in 11..99 -> "many"
                    else -> "other"
                }
            }

            "ja", "zh", "ko", "vi", "th" -> {
                "other"
            }

            else -> {
                if (n == 1.0) "one" else "other"
            }
        }
    }

    /**
     * Picks a plural form by category with fallback to other.
     */
    public fun plural(
        count: Double,
        forms: Map<String, String>,
        locale: String = "en",
    ): String {
        val category = pluralCategory(count, locale)
        val form = forms[category] ?: forms["other"] ?: ""
        return form.replace("{count}", DpConverters.formatNumber(count))
    }

    /**
     * Relative time description from a delta in milliseconds.
     */
    public fun relativeTime(deltaMs: Long): String {
        val future = deltaMs > 0
        val absolute = kotlin.math.abs(deltaMs)
        val seconds = absolute / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        val text =
            when {
                seconds < 45 -> "just now"
                minutes < 2 -> "1 minute"
                minutes < 60 -> "$minutes minutes"
                hours < 2 -> "1 hour"
                hours < 24 -> "$hours hours"
                days < 2 -> "1 day"
                days < 30 -> "$days days"
                days < 365 -> "${days / 30} months"
                else -> "${days / 365} years"
            }
        return when {
            text == "just now" -> text
            future -> "in " + text
            else -> text + " ago"
        }
    }

    /**
     * Joins a list with commas and a final conjunction.
     */
    public fun joinList(
        items: List<String>,
        conjunction: String = "and",
    ): String =
        when (items.size) {
            0 -> {
                ""
            }

            1 -> {
                items[0]
            }

            2 -> {
                items[0] + " " + conjunction + " " + items[1]
            }

            else -> {
                items.dropLast(1).joinToString(", ") +
                    ", " + conjunction + " " + items.last()
            }
        }

    /**
     * Ordinal suffix form: 1st, 2nd, 3rd, 4th.
     */
    public fun ordinal(value: Int): String {
        val mod100 = kotlin.math.abs(value) % 100
        val suffix =
            when {
                mod100 in 11..13 -> "th"
                value % 10 == 1 -> "st"
                value % 10 == 2 -> "nd"
                value % 10 == 3 -> "rd"
                else -> "th"
            }
        return value.toString() + suffix
    }
}
