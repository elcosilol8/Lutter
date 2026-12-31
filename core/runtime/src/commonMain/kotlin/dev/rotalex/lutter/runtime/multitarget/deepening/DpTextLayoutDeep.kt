package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * Font metrics the text layouter needs, supplied by the host's
 * measurer so layout stays deterministic and target-agnostic.
 */
public data class DpFontMetrics(
    public val size: Double = 14.0,
    public val lineHeightFactor: Double = 1.2,
    public val averageCharWidthFactor: Double = 0.52,
    public val letterSpacing: Double = 0.0,
) {
    /**
     * Line height in dp.
     */
    public val lineHeight: Double get() = size * lineHeightFactor

    /**
     * Width of one character, with per-character class factors:
     * narrow letters, wide letters, digits, spaces, capitals.
     */
    public fun charWidth(char: Char): Double {
        val factor =
            when {
                char == ' ' -> 0.28
                char in "iljtf.,:;'!|" -> 0.30
                char in "mwMW" -> 0.86
                char.isDigit() -> 0.56
                char.isUpperCase() -> 0.68
                char in "—–-" -> 0.40
                else -> averageCharWidthFactor
            }
        return size * factor + letterSpacing
    }

    /**
     * Width of a string.
     */
    public fun measure(text: String): Double = text.sumOf { charWidth(it) }

    /**
     * Width of the widest word (min-content contribution).
     */
    public fun minContentWidth(text: String): Double =
        text
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .maxOfOrNull { measure(it) } ?: 0.0

    /**
     * Single-line width (max-content contribution).
     */
    public fun maxContentWidth(text: String): Double = text.lines().maxOfOrNull { measure(it) } ?: 0.0
}

/**
 * Horizontal text alignment.
 */
public enum class DpTextAlign {
    Start,
    Center,
    End,
    Justify,
}

/**
 * One laid-out line.
 */
public data class DpTextLine(
    public val text: String,
    public val width: Double,
    public val startOffset: Double,
    public val wordSpacingExtra: Double,
    public val isLastInParagraph: Boolean,
)

/**
 * Result of text layout.
 */
public data class DpTextLayoutResult(
    public val lines: List<DpTextLine>,
    public val size: MtSize,
    public val baseline: Double,
    public val truncated: Boolean,
    public val totalLinesBeforeTruncation: Int,
) {
    /**
     * Line count.
     */
    public val lineCount: Int get() = lines.size
}

/**
 * Text layout: greedy and balanced (minimum-raggedness) line
 * breaking, alignment including justification spacing, max-lines
 * truncation with ellipsis, and intrinsic size queries.
 */
public object DpTextLayouter {
    /**
     * Lays out [text] within [maxWidth]. When [balanced] holds, a
     * dynamic-programming breaker minimizes raggedness instead of
     * greedily filling lines.
     */
    public fun layout(
        text: String,
        metrics: DpFontMetrics,
        maxWidth: Double,
        align: DpTextAlign = DpTextAlign.Start,
        maxLines: Int = Int.MAX_VALUE,
        balanced: Boolean = false,
        ellipsis: String = "…",
    ): DpTextLayoutResult {
        val paragraphs = text.split("\n")
        val rawLines = mutableListOf<Pair<String, Boolean>>()
        for (paragraph in paragraphs) {
            val broken =
                if (balanced) {
                    breakBalanced(paragraph, metrics, maxWidth)
                } else {
                    breakGreedy(paragraph, metrics, maxWidth)
                }
            broken.forEachIndexed { index, line ->
                rawLines += line to (index == broken.size - 1)
            }
        }
        val totalBefore = rawLines.size
        var truncated = false
        var kept = rawLines
        if (rawLines.size > maxLines) {
            truncated = true
            kept = rawLines.take(maxLines).toMutableList()
            if (kept.isNotEmpty()) {
                val last = kept.last().first
                kept[kept.size - 1] = ellipsize(last, metrics, maxWidth, ellipsis) to true
            }
        }
        val lines =
            kept.map { (lineText, isLast) ->
                val width = metrics.measure(lineText)
                val free = maxOf(0.0, maxWidth - width)
                val words = lineText.split(" ").filter { it.isNotEmpty() }.size
                val startOffset =
                    when (align) {
                        DpTextAlign.Start, DpTextAlign.Justify -> 0.0
                        DpTextAlign.Center -> free / 2.0
                        DpTextAlign.End -> free
                    }
                val extra =
                    if (align == DpTextAlign.Justify && !isLast && words > 1) {
                        free / (words - 1)
                    } else {
                        0.0
                    }
                DpTextLine(lineText, width, startOffset, extra, isLast)
            }
        val width = lines.maxOfOrNull { it.width + it.startOffset } ?: 0.0
        val height = lines.size * metrics.lineHeight
        return DpTextLayoutResult(
            lines = lines,
            size = MtSize(width, height),
            baseline = metrics.size * 0.8,
            truncated = truncated,
            totalLinesBeforeTruncation = totalBefore,
        )
    }

    /**
     * Greedy line breaking: fill each line as much as fits,
     * breaking overlong words by character.
     */
    public fun breakGreedy(
        paragraph: String,
        metrics: DpFontMetrics,
        maxWidth: Double,
    ): List<String> {
        if (paragraph.isEmpty()) return listOf("")
        val words = paragraph.split(" ").filter { it.isNotEmpty() }
        if (words.isEmpty()) return listOf("")
        val lines = mutableListOf<String>()
        var current = StringBuilder()

        fun flush() {
            if (current.isNotEmpty()) {
                lines += current.toString()
                current = StringBuilder()
            }
        }
        for (word in words) {
            val candidate = if (current.isEmpty()) word else current.toString() + " " + word
            if (metrics.measure(candidate) <= maxWidth ||
                current.isEmpty() &&
                metrics.measure(word) <= maxWidth
            ) {
                current = StringBuilder(candidate)
            } else if (metrics.measure(word) > maxWidth) {
                flush()
                var rest = word
                while (metrics.measure(rest) > maxWidth && rest.length > 1) {
                    var fit = 1
                    while (fit < rest.length &&
                        metrics.measure(rest.substring(0, fit + 1)) <= maxWidth
                    ) {
                        fit += 1
                    }
                    lines += rest.substring(0, fit)
                    rest = rest.substring(fit)
                }
                current = StringBuilder(rest)
            } else {
                flush()
                current = StringBuilder(word)
            }
        }
        flush()
        return if (lines.isEmpty()) listOf("") else lines
    }

    /**
     * Balanced breaking via dynamic programming: minimizes the sum
     * of squared slack on all but the last line, which produces
     * even line lengths for headings and short paragraphs.
     */
    public fun breakBalanced(
        paragraph: String,
        metrics: DpFontMetrics,
        maxWidth: Double,
    ): List<String> {
        val words = paragraph.split(" ").filter { it.isNotEmpty() }
        if (words.isEmpty()) return listOf("")
        val n = words.size
        val widths = DoubleArray(n + 1)
        for (i in 0 until n) {
            widths[i + 1] = widths[i] + metrics.measure(words[i]) +
                if (i > 0) metrics.charWidth(' ') else 0.0
        }

        fun lineWidth(
            from: Int,
            to: Int,
        ): Double {
            val space = if (from > 0) metrics.charWidth(' ') else 0.0
            return widths[to] - widths[from] - space
        }
        val cost = DoubleArray(n + 1) { Double.POSITIVE_INFINITY }
        val nextBreak = IntArray(n + 1) { n }
        cost[n] = 0.0
        for (i in n - 1 downTo 0) {
            var j = i + 1
            while (j <= n) {
                val width = lineWidth(i, j)
                if (width > maxWidth && j > i + 1) break
                val slack = maxOf(0.0, maxWidth - width)
                val lineCost = if (j == n) 0.0 else slack * slack
                val total = lineCost + cost[j]
                if (total < cost[i]) {
                    cost[i] = total
                    nextBreak[i] = j
                }
                j += 1
            }
        }
        val lines = mutableListOf<String>()
        var index = 0
        while (index < n) {
            val end = nextBreak[index]
            lines += words.subList(index, end).joinToString(" ")
            index = end
        }
        return lines
    }

    /**
     * Truncates [text] to fit [maxWidth] with an ellipsis.
     */
    public fun ellipsize(
        text: String,
        metrics: DpFontMetrics,
        maxWidth: Double,
        ellipsis: String = "…",
    ): String {
        if (metrics.measure(text) <= maxWidth) return text
        val ellipsisWidth = metrics.measure(ellipsis)
        var result = text
        while (result.isNotEmpty() &&
            metrics.measure(result) + ellipsisWidth > maxWidth
        ) {
            result = result.dropLast(1)
        }
        return result.trimEnd() + ellipsis
    }

    /**
     * Intrinsic sizes for a text node.
     */
    public fun intrinsics(
        text: String,
        metrics: DpFontMetrics,
    ): DpIntrinsics {
        val minWidth = metrics.minContentWidth(text)
        val maxWidth = metrics.maxContentWidth(text)
        val linesAtMin = layout(text, metrics, maxOf(minWidth, 1.0)).lineCount
        return DpIntrinsics(
            minWidth = minWidth,
            maxWidth = maxWidth,
            minHeight = metrics.lineHeight,
            maxHeight = linesAtMin * metrics.lineHeight,
            baseline = metrics.size * 0.8,
        )
    }

    /**
     * Character index nearest to x offset [x] within a line, for
     * caret placement.
     */
    public fun indexAtX(
        line: String,
        metrics: DpFontMetrics,
        x: Double,
    ): Int {
        var cursor = 0.0
        for (index in line.indices) {
            val width = metrics.charWidth(line[index])
            if (x < cursor + width / 2.0) return index
            cursor += width
        }
        return line.length
    }

    /**
     * X offset of character [index] within a line.
     */
    public fun xAtIndex(
        line: String,
        metrics: DpFontMetrics,
        index: Int,
    ): Double = metrics.measure(line.substring(0, index.coerceIn(0, line.length)))

    /**
     * Word range around [index] for double-click selection.
     */
    public fun wordRangeAt(
        text: String,
        index: Int,
    ): IntRange {
        if (text.isEmpty()) return IntRange.EMPTY
        val clamped = index.coerceIn(0, text.length - 1)
        if (text[clamped].isWhitespace()) return clamped..clamped
        var start = clamped
        while (start > 0 && !text[start - 1].isWhitespace()) start -= 1
        var end = clamped
        while (end < text.length - 1 && !text[end + 1].isWhitespace()) end += 1
        return start..end
    }
}

/**
 * Text field editing model: selection, insertion, deletion, word
 * operations and undo, independent of any platform text input.
 */
public class DpTextEditor(
    initial: String = "",
) {
    /**
     * Current text.
     */
    public var text: String = initial
        private set

    /**
     * Selection start (anchor).
     */
    public var selectionStart: Int = initial.length
        private set

    /**
     * Selection end (active edge, the caret).
     */
    public var selectionEnd: Int = initial.length
        private set

    private val undoStack = mutableListOf<Pair<String, Int>>()
    private val redoStack = mutableListOf<Pair<String, Int>>()

    /**
     * Selected text.
     */
    public val selectedText: String
        get() =
            text.substring(
                minOf(selectionStart, selectionEnd),
                maxOf(selectionStart, selectionEnd),
            )

    /**
     * True when the selection is non-empty.
     */
    public val hasSelection: Boolean get() = selectionStart != selectionEnd

    private fun snapshot() {
        undoStack += text to selectionEnd
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
    }

    /**
     * Inserts [insertion], replacing the selection.
     */
    public fun insert(insertion: String) {
        snapshot()
        val start = minOf(selectionStart, selectionEnd)
        val end = maxOf(selectionStart, selectionEnd)
        text = text.substring(0, start) + insertion + text.substring(end)
        selectionStart = start + insertion.length
        selectionEnd = selectionStart
    }

    /**
     * Deletes backward (selection or one character).
     */
    public fun deleteBackward() {
        if (hasSelection) {
            insert("")
            return
        }
        if (selectionEnd == 0) return
        snapshot()
        text = text.removeRange(selectionEnd - 1, selectionEnd)
        selectionStart -= 1
        selectionEnd -= 1
    }

    /**
     * Deletes forward.
     */
    public fun deleteForward() {
        if (hasSelection) {
            insert("")
            return
        }
        if (selectionEnd >= text.length) return
        snapshot()
        text = text.removeRange(selectionEnd, selectionEnd + 1)
    }

    /**
     * Deletes the word before the caret.
     */
    public fun deleteWordBackward() {
        if (hasSelection) {
            insert("")
            return
        }
        var index = selectionEnd
        while (index > 0 && text[index - 1].isWhitespace()) index -= 1
        while (index > 0 && !text[index - 1].isWhitespace()) index -= 1
        if (index == selectionEnd) return
        snapshot()
        text = text.removeRange(index, selectionEnd)
        selectionStart = index
        selectionEnd = index
    }

    /**
     * Moves the caret, optionally extending the selection.
     */
    public fun moveCaret(
        to: Int,
        extendSelection: Boolean = false,
    ) {
        selectionEnd = to.coerceIn(0, text.length)
        if (!extendSelection) selectionStart = selectionEnd
    }

    /**
     * Moves the caret by [delta] characters.
     */
    public fun moveBy(
        delta: Int,
        extendSelection: Boolean = false,
    ) {
        if (!extendSelection && hasSelection && delta != 0) {
            val target =
                if (delta < 0) {
                    minOf(selectionStart, selectionEnd)
                } else {
                    maxOf(selectionStart, selectionEnd)
                }
            moveCaret(target)
            return
        }
        moveCaret(selectionEnd + delta, extendSelection)
    }

    /**
     * Selects all text.
     */
    public fun selectAll() {
        selectionStart = 0
        selectionEnd = text.length
    }

    /**
     * Selects the word at [index].
     */
    public fun selectWordAt(index: Int) {
        val range = DpTextLayouter.wordRangeAt(text, index)
        if (range.isEmpty()) return
        selectionStart = range.first
        selectionEnd = range.last + 1
    }

    /**
     * Undoes the last edit.
     */
    public fun undo(): Boolean {
        if (undoStack.isEmpty()) return false
        redoStack += text to selectionEnd
        val (previousText, previousCaret) = undoStack.removeAt(undoStack.size - 1)
        text = previousText
        selectionStart = previousCaret.coerceIn(0, text.length)
        selectionEnd = selectionStart
        return true
    }

    /**
     * Redoes an undone edit.
     */
    public fun redo(): Boolean {
        if (redoStack.isEmpty()) return false
        undoStack += text to selectionEnd
        val (nextText, nextCaret) = redoStack.removeAt(redoStack.size - 1)
        text = nextText
        selectionStart = nextCaret.coerceIn(0, text.length)
        selectionEnd = selectionStart
        return true
    }
}
