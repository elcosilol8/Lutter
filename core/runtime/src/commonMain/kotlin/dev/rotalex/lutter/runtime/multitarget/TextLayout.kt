package dev.rotalex.lutter.runtime.multitarget

import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic text measurement and line layout. The runtime
 * cannot ask a platform for glyph metrics and stay target-agnostic,
 * so it measures with a character-class width model calibrated to a
 * typical sans font. Hosts may inject a real measurer through
 * [MtTextMeasurer] without changing layout code.
 *
 * Font weight buckets that affect advance width.
 */
public enum class MtFontWeight {
    Thin,
    Light,
    Regular,
    Medium,
    SemiBold,
    Bold,
    ExtraBold,
    Black,
    ;

    public companion object {
        /**
         * Bucket for a numeric weight from 100 to 900.
         */
        public fun fromNumeric(weight: Double): MtFontWeight =
            when {
                weight < 200.0 -> Thin
                weight < 350.0 -> Light
                weight < 450.0 -> Regular
                weight < 550.0 -> Medium
                weight < 650.0 -> SemiBold
                weight < 750.0 -> Bold
                weight < 850.0 -> ExtraBold
                else -> Black
            }
    }
}

/**
 * Text style inputs to measurement: size, weight, letter
 * spacing and line height multiplier.
 */
public data class MtTextStyle(
    public val fontSize: Double = 16.0,
    public val weight: MtFontWeight = MtFontWeight.Regular,
    public val letterSpacing: Double = 0.0,
    public val lineHeightMultiplier: Double = 1.25,
    public val fontFamily: String = "",
) {
    /**
     * Height of one line.
     */
    public val lineHeight: Double get() = fontSize * lineHeightMultiplier

    /**
     * Distance from line top to baseline, approximated.
     */
    public val baseline: Double get() = fontSize * 0.8 + (lineHeight - fontSize) / 2.0

    public companion object {
        /**
         * Builds a style from resolved node props.
         */
        public fun fromNode(
            node: MtResolvedNode,
            defaultSize: Double = 16.0,
        ): MtTextStyle =
            MtTextStyle(
                fontSize = node.number("fontSize", defaultSize).coerceAtLeast(1.0),
                weight = MtFontWeight.fromNumeric(node.number("fontWeight", 400.0)),
                letterSpacing = node.number("letterSpacing", 0.0),
                lineHeightMultiplier = node.number("lineHeight", 1.25).coerceAtLeast(0.5),
                fontFamily = node.text("fontFamily"),
            )
    }
}

/**
 * Measures text widths for a style. Implementations must be pure.
 */
public interface MtTextMeasurer {
    /**
     * Advance width of [text] in [style], single line.
     */
    public fun measureWidth(
        text: String,
        style: MtTextStyle,
    ): Double

    /**
     * Advance width of one character in [style].
     */
    public fun measureChar(
        char: Char,
        style: MtTextStyle,
    ): Double = measureWidth(char.toString(), style)
}

/**
 * Character-class width model. Widths are fractions of the
 * font size for a regular weight sans; heavier weights widen slightly
 * and monospace families use a fixed advance.
 */
public class MtDeterministicTextMeasurer : MtTextMeasurer {
    override fun measureWidth(
        text: String,
        style: MtTextStyle,
    ): Double {
        if (text.isEmpty()) return 0.0
        val weightFactor =
            when (style.weight) {
                MtFontWeight.Thin -> 0.96
                MtFontWeight.Light -> 0.98
                MtFontWeight.Regular -> 1.0
                MtFontWeight.Medium -> 1.01
                MtFontWeight.SemiBold -> 1.02
                MtFontWeight.Bold -> 1.035
                MtFontWeight.ExtraBold -> 1.05
                MtFontWeight.Black -> 1.065
            }
        val monospace =
            style.fontFamily.contains("mono", ignoreCase = true) ||
                style.fontFamily.contains("courier", ignoreCase = true)
        var width = 0.0
        for (char in text) {
            width += if (monospace) 0.6 else charWidthFactor(char)
        }
        val spacing = style.letterSpacing * text.length
        return width * style.fontSize * weightFactor + spacing
    }

    /**
     * Width factor of one character relative to font size.
     */
    public fun charWidthFactor(char: Char): Double =
        when {
            char == ' ' -> 0.28

            char == '\t' -> 1.12

            char in NARROW -> 0.30

            char in SLIM -> 0.38

            char in WIDE -> 0.92

            char in EXTRA_WIDE -> 1.05

            char.isDigit() -> 0.56

            char.isUpperCase() -> 0.72

            char.code in 0x1100..0x115F ||
                char.code in 0x2E80..0x9FFF ||
                char.code in 0xAC00..0xD7A3 ||
                char.code in 0xF900..0xFAFF -> 1.0

            char.code in 0x1F300..0x1FAFF || char.code in 0x2600..0x27BF -> 1.0

            char.code in 0x0590..0x05FF || char.code in 0x0600..0x06FF -> 0.55

            char.code in 0x0400..0x04FF -> 0.58

            char.isLetter() -> 0.54

            else -> 0.50
        }

    private companion object {
        private const val NARROW: String = "ilj.,:;'!|"
        private const val SLIM: String = "ftr()[]{}-"
        private const val WIDE: String = "mwMW"
        private const val EXTRA_WIDE: String = "@%"
    }
}

/**
 * One laid-out line of text.
 */
public data class MtTextLine(
    public val text: String,
    public val width: Double,
    public val startIndex: Int,
    public val endIndex: Int,
    public val ellipsized: Boolean = false,
)

/**
 * Result of laying out a text block: lines, total size and
 * whether content was truncated.
 */
public data class MtTextLayout(
    public val lines: List<MtTextLine>,
    public val style: MtTextStyle,
    public val truncated: Boolean = false,
) {
    /**
     * Widest line width.
     */
    public val width: Double get() = lines.maxOfOrNull { it.width } ?: 0.0

    /**
     * Total height of all lines.
     */
    public val height: Double get() = lines.size * style.lineHeight

    /**
     * Size of the whole block.
     */
    public val size: MtSize get() = MtSize(width, height)

    /**
     * Baseline of the first line from the block top.
     */
    public val firstBaseline: Double get() = if (lines.isEmpty()) 0.0 else style.baseline

    /**
     * Baseline of the last line from the block top.
     */
    public val lastBaseline: Double
        get() = if (lines.isEmpty()) 0.0 else (lines.size - 1) * style.lineHeight + style.baseline

    /**
     * Horizontal offset of a line inside [blockWidth] for an
     *     alignment, honoring layout direction for start and end.
     */
    public fun lineOffset(
        line: MtTextLine,
        blockWidth: Double,
        align: MtTextAlign,
        direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    ): Double {
        val free = max(0.0, blockWidth - line.width)
        val effective =
            when (align) {
                MtTextAlign.Start -> if (direction == MtLayoutDirection.Rtl) MtTextAlign.End else MtTextAlign.Start
                MtTextAlign.End -> if (direction == MtLayoutDirection.Rtl) MtTextAlign.Start else MtTextAlign.End
                else -> align
            }
        return when (effective) {
            MtTextAlign.Start, MtTextAlign.Justify -> 0.0
            MtTextAlign.Center -> free / 2.0
            MtTextAlign.End -> free
        }
    }
}

/**
 * Word wrapping line breaker. Breaks on spaces, hard-breaks
 * words longer than the line, honors explicit newlines and applies
 * max-lines ellipsis.
 */
public class MtTextLayouter(
    public val measurer: MtTextMeasurer = MtDeterministicTextMeasurer(),
) {
    /**
     * Lays out [text] within [maxWidth]. An unbounded width
     *     keeps explicit lines only.
     */
    public fun layout(
        text: String,
        style: MtTextStyle,
        maxWidth: Double = MT_UNBOUNDED,
        maxLines: Int = Int.MAX_VALUE,
        softWrap: Boolean = true,
    ): MtTextLayout {
        if (text.isEmpty()) {
            return MtTextLayout(
                listOf(MtTextLine("", 0.0, 0, 0)),
                style,
            )
        }
        val lines = mutableListOf<MtTextLine>()
        var offset = 0
        for (paragraph in text.split('\n')) {
            val paragraphStart = offset
            offset += paragraph.length + 1
            if (paragraph.isEmpty()) {
                lines += MtTextLine("", 0.0, paragraphStart, paragraphStart)
                continue
            }
            if (!softWrap || maxWidth == MT_UNBOUNDED) {
                lines +=
                    MtTextLine(
                        paragraph,
                        measurer.measureWidth(paragraph, style),
                        paragraphStart,
                        paragraphStart + paragraph.length,
                    )
                continue
            }
            wrapParagraph(paragraph, paragraphStart, style, maxWidth, lines)
        }
        var truncated = false
        var result = lines
        if (lines.size > maxLines && maxLines > 0) {
            truncated = true
            result = lines.take(maxLines).toMutableList()
            val last = result[result.size - 1]
            result[result.size - 1] = ellipsize(last, style, maxWidth)
        } else if (maxLines == 1 &&
            lines.size == 1 &&
            maxWidth != MT_UNBOUNDED &&
            lines[0].width > maxWidth
        ) {
            truncated = true
            result = mutableListOf(ellipsize(lines[0], style, maxWidth))
        }
        return MtTextLayout(result, style, truncated)
    }

    private fun wrapParagraph(
        paragraph: String,
        paragraphStart: Int,
        style: MtTextStyle,
        maxWidth: Double,
        out: MutableList<MtTextLine>,
    ) {
        val words = splitWords(paragraph)
        var lineStart = 0
        var lineText = StringBuilder()
        var lineIndex = paragraphStart

        fun flush(endIndex: Int) {
            val text = lineText.toString().trimEnd()
            out += MtTextLine(text, measurer.measureWidth(text, style), lineIndex, endIndex)
            lineText = StringBuilder()
        }
        for ((word, wordStart) in words) {
            val candidate = if (lineText.isEmpty()) word else lineText.toString() + " " + word
            if (measurer.measureWidth(candidate, style) <= maxWidth || lineText.isEmpty()) {
                if (lineText.isEmpty()) {
                    lineIndex = paragraphStart + wordStart
                    lineStart = wordStart
                }
                if (measurer.measureWidth(word, style) > maxWidth && lineText.isEmpty()) {
                    var rest = word
                    var restStart = wordStart
                    while (measurer.measureWidth(rest, style) > maxWidth && rest.length > 1) {
                        val fit = fitPrefix(rest, style, maxWidth)
                        out +=
                            MtTextLine(
                                rest.substring(0, fit),
                                measurer.measureWidth(rest.substring(0, fit), style),
                                paragraphStart + restStart,
                                paragraphStart + restStart + fit,
                            )
                        rest = rest.substring(fit)
                        restStart += fit
                    }
                    lineText = StringBuilder(rest)
                    lineIndex = paragraphStart + restStart
                    lineStart = restStart
                } else {
                    lineText = StringBuilder(candidate)
                }
            } else {
                flush(paragraphStart + wordStart - 1)
                lineIndex = paragraphStart + wordStart
                lineStart = wordStart
                if (measurer.measureWidth(word, style) > maxWidth) {
                    var rest = word
                    var restStart = wordStart
                    while (measurer.measureWidth(rest, style) > maxWidth && rest.length > 1) {
                        val fit = fitPrefix(rest, style, maxWidth)
                        out +=
                            MtTextLine(
                                rest.substring(0, fit),
                                measurer.measureWidth(rest.substring(0, fit), style),
                                paragraphStart + restStart,
                                paragraphStart + restStart + fit,
                            )
                        rest = rest.substring(fit)
                        restStart += fit
                    }
                    lineText = StringBuilder(rest)
                    lineIndex = paragraphStart + restStart
                } else {
                    lineText = StringBuilder(word)
                }
            }
        }
        if (lineText.isNotEmpty() || out.isEmpty()) {
            flush(paragraphStart + paragraph.length)
        }
    }

    private fun splitWords(paragraph: String): List<Pair<String, Int>> {
        val words = mutableListOf<Pair<String, Int>>()
        var i = 0
        while (i < paragraph.length) {
            while (i < paragraph.length && paragraph[i] == ' ') i++
            if (i >= paragraph.length) break
            var j = i
            while (j < paragraph.length && paragraph[j] != ' ') j++
            words += paragraph.substring(i, j) to i
            i = j
        }
        return words
    }

    /**
     * Longest prefix of [text] fitting [maxWidth], at least one char.
     */
    public fun fitPrefix(
        text: String,
        style: MtTextStyle,
        maxWidth: Double,
    ): Int {
        var low = 1
        var high = text.length
        var best = 1
        while (low <= high) {
            val mid = (low + high) / 2
            if (measurer.measureWidth(text.substring(0, mid), style) <= maxWidth) {
                best = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return best
    }

    private fun ellipsize(
        line: MtTextLine,
        style: MtTextStyle,
        maxWidth: Double,
    ): MtTextLine {
        val ellipsis = "\u2026"
        if (maxWidth == MT_UNBOUNDED) {
            val text = line.text + ellipsis
            return line.copy(text = text, width = measurer.measureWidth(text, style), ellipsized = true)
        }
        var text = line.text
        while (text.isNotEmpty() &&
            measurer.measureWidth(text + ellipsis, style) > maxWidth
        ) {
            text = text.dropLast(1)
        }
        val result = text.trimEnd() + ellipsis
        return MtTextLine(
            result,
            measurer.measureWidth(result, style),
            line.startIndex,
            line.startIndex + text.length,
            ellipsized = true,
        )
    }

    /**
     * Minimum width without breaking words: the longest word.
     *     Used as min-intrinsic width by the layout solver.
     */
    public fun minIntrinsicWidth(
        text: String,
        style: MtTextStyle,
    ): Double {
        var widest = 0.0
        for (paragraph in text.split('\n')) {
            for ((word, _) in splitWords(paragraph)) {
                widest = max(widest, measurer.measureWidth(word, style))
            }
        }
        return widest
    }

    /**
     * Width with no wrapping: the longest explicit line.
     */
    public fun maxIntrinsicWidth(
        text: String,
        style: MtTextStyle,
    ): Double = text.split('\n').maxOfOrNull { measurer.measureWidth(it, style) } ?: 0.0

    /**
     * Character index nearest to horizontal [x] inside a line,
     *     for caret placement from pointer input.
     */
    public fun indexAtX(
        line: MtTextLine,
        style: MtTextStyle,
        x: Double,
    ): Int {
        if (x <= 0.0) return line.startIndex
        var width = 0.0
        for (i in line.text.indices) {
            val charWidth = measurer.measureChar(line.text[i], style)
            if (x < width + charWidth / 2.0) return line.startIndex + i
            width += charWidth
        }
        return line.endIndex
    }

    /**
     * Horizontal caret position for a character [index] in a line.
     */
    public fun xAtIndex(
        line: MtTextLine,
        style: MtTextStyle,
        index: Int,
    ): Double {
        val local = (index - line.startIndex).coerceIn(0, line.text.length)
        return measurer.measureWidth(line.text.substring(0, local), style)
    }

    /**
     * Selection rectangles for the range [start] to [end]
     *     inside a laid-out block at [origin].
     */
    public fun selectionRects(
        layout: MtTextLayout,
        start: Int,
        end: Int,
        origin: MtOffset,
        blockWidth: Double,
        align: MtTextAlign = MtTextAlign.Start,
    ): List<MtRect> {
        val from = min(start, end)
        val to = max(start, end)
        val rects = mutableListOf<MtRect>()
        layout.lines.forEachIndexed { lineNumber, line ->
            val overlapStart = max(from, line.startIndex)
            val overlapEnd = min(to, line.endIndex)
            if (overlapStart < overlapEnd || (from == to && overlapStart == from)) {
                val lineX = origin.x + layout.lineOffset(line, blockWidth, align)
                val x1 = lineX + xAtIndex(line, layout.style, overlapStart)
                val x2 = lineX + xAtIndex(line, layout.style, overlapEnd)
                val top = origin.y + lineNumber * layout.style.lineHeight
                rects += MtRect(x1, top, max(x2, x1 + 1.0), top + layout.style.lineHeight)
            }
        }
        return rects
    }
}
