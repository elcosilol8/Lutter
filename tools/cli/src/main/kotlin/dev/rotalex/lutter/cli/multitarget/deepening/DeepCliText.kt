package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Text helpers for multi-target CLI output.
 *
 * Pure functions for slugs, edit distance, wrapping, tables, trees, progress rendering and
 * human readable quantities. Everything here is deterministic and free of terminal state
 * so command output can be snapshot tested.
 *
 * Text helpers shared by deepening CLI commands.
 */
public object DeepCliText {
    /** Lowercase kebab-case slug built from arbitrary text. */
    public fun slugify(text: String): String {
        val lowered = text.trim().lowercase()
        val builder = StringBuilder()
        var lastWasDash = true
        for (char in lowered) {
            when {
                char.isLetterOrDigit() -> {
                    builder.append(char)
                    lastWasDash = false
                }

                !lastWasDash -> {
                    builder.append('-')
                    lastWasDash = true
                }
            }
        }
        return builder.toString().trim('-')
    }

    /** Classic Levenshtein edit distance between two strings. */
    public fun levenshtein(
        first: String,
        second: String,
    ): Int {
        if (first == second) return 0
        if (first.isEmpty()) return second.length
        if (second.isEmpty()) return first.length
        var previous = IntArray(second.length + 1) { it }
        var current = IntArray(second.length + 1)
        for (i in 1..first.length) {
            current[0] = i
            for (j in 1..second.length) {
                val substitution =
                    previous[j - 1] +
                        if (first[i - 1] == second[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, substitution)
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[second.length]
    }

    /** Similarity between 0.0 and 1.0 derived from edit distance. */
    public fun similarity(
        first: String,
        second: String,
    ): Double {
        val longest = maxOf(first.length, second.length)
        if (longest == 0) return 1.0
        return 1.0 - levenshtein(first, second).toDouble() / longest.toDouble()
    }

    /** Converts camelCase or PascalCase to kebab-case. */
    public fun camelToKebab(text: String): String {
        val builder = StringBuilder()
        for ((index, char) in text.withIndex()) {
            if (char.isUpperCase() && index > 0) builder.append('-')
            builder.append(char.lowercaseChar())
        }
        return builder.toString()
    }

    /** Converts kebab-case or snake_case to camelCase. */
    public fun kebabToCamel(text: String): String {
        val parts = text.split('-', '_').filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        return parts.first().lowercase() +
            parts.drop(1).joinToString("") { part ->
                part.lowercase().replaceFirstChar { it.uppercase() }
            }
    }

    /** Title cases each word, preserving already uppercase acronyms. */
    public fun titleCase(text: String): String =
        text.split(' ').joinToString(" ") { word ->
            when {
                word.isEmpty() -> word
                word.length > 1 && word.all { it.isUpperCase() } -> word
                else -> word.lowercase().replaceFirstChar { it.uppercase() }
            }
        }

    /**
     * Word wraps text to a maximum width.
     *
     * Words longer than the width are hard split. Existing newlines are
     * preserved as paragraph breaks and every produced line receives the
     * given indent.
     */
    public fun wrapText(
        text: String,
        width: Int,
        indent: String = "",
    ): String {
        require(width > indent.length) { "Width must exceed indent length" }
        val available = width - indent.length
        val lines = mutableListOf<String>()
        for (paragraph in text.split("\n")) {
            if (paragraph.isBlank()) {
                lines += ""
                continue
            }
            var current = StringBuilder()
            for (rawWord in paragraph.split(' ').filter { it.isNotEmpty() }) {
                var word = rawWord
                while (word.length > available) {
                    if (current.isNotEmpty()) {
                        lines += indent + current.toString()
                        current = StringBuilder()
                    }
                    lines += indent + word.substring(0, available)
                    word = word.substring(available)
                }
                when {
                    current.isEmpty() -> {
                        current.append(word)
                    }

                    current.length + 1 + word.length <= available -> {
                        current.append(' ').append(word)
                    }

                    else -> {
                        lines += indent + current.toString()
                        current = StringBuilder(word)
                    }
                }
            }
            if (current.isNotEmpty()) lines += indent + current.toString()
        }
        return lines.joinToString("\n")
    }

    /** Truncates the middle of long text, keeping both ends visible. */
    public fun truncateMiddle(
        text: String,
        maxLength: Int,
    ): String {
        if (maxLength <= 0) return ""
        if (text.length <= maxLength) return text
        if (maxLength <= 3) return text.substring(0, maxLength)
        val keep = maxLength - 3
        val head = keep / 2 + keep % 2
        val tail = keep / 2
        return text.substring(0, head) + "..." + text.substring(text.length - tail)
    }

    /** Truncates the end of long text with an ellipsis marker. */
    public fun truncateEnd(
        text: String,
        maxLength: Int,
    ): String {
        if (maxLength <= 0) return ""
        if (text.length <= maxLength) return text
        if (maxLength <= 3) return text.substring(0, maxLength)
        return text.substring(0, maxLength - 3) + "..."
    }

    /** Removes ANSI escape sequences from text. */
    public fun stripAnsi(text: String): String = text.replace(Regex("\u001B\\[[0-9;]*m"), "")

    /** Length of text as displayed, ignoring ANSI sequences. */
    public fun visibleLength(text: String): Int = stripAnsi(text).length

    /** Wraps text in an ANSI color code when coloring is enabled. */
    public fun colorize(
        text: String,
        code: Int,
        enabled: Boolean,
    ): String = if (enabled) "\u001B[" + code + "m" + text + "\u001B[0m" else text

    /** Pads text to a visible width, accounting for ANSI sequences. */
    public fun padVisible(
        text: String,
        width: Int,
        rightAlign: Boolean = false,
    ): String {
        val missing = width - visibleLength(text)
        if (missing <= 0) return text
        val padding = " ".repeat(missing)
        return if (rightAlign) padding + text else text + padding
    }

    /** Human readable byte size using binary units. */
    public fun humanBytes(bytes: Long): String {
        if (bytes < 0) return "-" + humanBytes(-bytes)
        if (bytes < 1024) return bytes.toString() + " B"
        val units = listOf("KB", "MB", "GB", "TB", "PB")
        var value = bytes.toDouble()
        var unitIndex = -1
        while (value >= 1024.0 && unitIndex < units.size - 1) {
            value /= 1024.0
            unitIndex++
        }
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        val shown =
            if (rounded % 1.0 == 0.0) {
                rounded.toInt().toString()
            } else {
                rounded.toString()
            }
        return shown + " " + units[unitIndex]
    }

    /** Human readable duration from milliseconds. */
    public fun humanDurationMs(milliseconds: Long): String {
        if (milliseconds < 0) return "-" + humanDurationMs(-milliseconds)
        if (milliseconds < 1000) return milliseconds.toString() + " ms"
        val totalSeconds = milliseconds / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val parts = mutableListOf<String>()
        if (hours > 0) parts += hours.toString() + "h"
        if (minutes > 0) parts += minutes.toString() + "m"
        if (seconds > 0 || parts.isEmpty()) parts += seconds.toString() + "s"
        return parts.joinToString(" ")
    }

    /** Count with a correctly pluralized noun. */
    public fun pluralize(
        count: Int,
        singular: String,
        plural: String = singular + "s",
    ): String = count.toString() + " " + if (count == 1) singular else plural

    /** Percentage label with one decimal, safe for zero totals. */
    public fun percentLabel(
        part: Int,
        total: Int,
    ): String {
        if (total <= 0) return "0.0%"
        val percent = kotlin.math.round(part.toDouble() / total.toDouble() * 1000.0) / 10.0
        return percent.toString() + "%"
    }

    /** Compact count such as 999, 1.2k or 3.4M. */
    public fun formatCount(count: Long): String {
        val absolute = kotlin.math.abs(count)
        return when {
            absolute < 1000 -> count.toString()
            absolute < 1000000 -> compact(count.toDouble() / 1000.0) + "k"
            absolute < 1000000000 -> compact(count.toDouble() / 1000000.0) + "M"
            else -> compact(count.toDouble() / 1000000000.0) + "B"
        }
    }

    private fun compact(value: Double): String {
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    /**
     * Renders a plain text table with a header separator.
     *
     * Column widths adapt to the widest cell; numeric columns can be
     * right aligned through the rightAlign flags.
     */
    public fun table(
        headers: List<String>,
        rows: List<List<String>>,
        rightAlign: List<Boolean> = emptyList(),
    ): String {
        if (headers.isEmpty()) return ""
        val widths =
            headers.indices.map { column ->
                maxOf(
                    visibleLength(headers[column]),
                    rows.maxOfOrNull { row ->
                        if (column < row.size) visibleLength(row[column]) else 0
                    } ?: 0,
                )
            }

        fun renderRow(cells: List<String>): String =
            headers.indices
                .joinToString("  ") { column ->
                    val cell = if (column < cells.size) cells[column] else ""
                    padVisible(cell, widths[column], rightAlign.getOrElse(column) { false })
                }.trimEnd()
        val lines = mutableListOf<String>()
        lines += renderRow(headers)
        lines += widths.joinToString("  ") { "-".repeat(it) }
        for (row in rows) lines += renderRow(row)
        return lines.joinToString("\n")
    }

    /** Aligned key value lines, with keys padded to a common width. */
    public fun keyValues(
        pairs: List<Pair<String, String>>,
        separator: String = ": ",
    ): String {
        if (pairs.isEmpty()) return ""
        val width = pairs.maxOf { it.first.length }
        return pairs.joinToString("\n") { (key, value) ->
            key.padEnd(width) + separator + value
        }
    }

    /** Bullet list with a configurable marker and indent. */
    public fun bulletList(
        items: List<String>,
        marker: String = "-",
        indent: String = "  ",
    ): String = items.joinToString("\n") { indent + marker + " " + it }

    /**
     * Renders depth labelled nodes as an indented tree.
     *
     * Each pair is depth and label; siblings and last-child markers are
     * derived from the following depths.
     */
    public fun treeLines(nodes: List<Pair<Int, String>>): String {
        val lines = mutableListOf<String>()
        for ((index, node) in nodes.withIndex()) {
            val (depth, label) = node
            if (depth <= 0) {
                lines += label
                continue
            }
            val isLast =
                (index + 1 until nodes.size).none { nodes[it].first == depth } ||
                    (index + 1 < nodes.size && nodes[index + 1].first < depth)
            val branch = if (isLast) "└── " else "├── "
            lines += "    ".repeat(depth - 1) + branch + label
        }
        return lines.joinToString("\n")
    }

    /** Text progress bar with a percentage label. */
    public fun progressBar(
        fraction: Double,
        width: Int = 24,
    ): String {
        val clamped = fraction.coerceIn(0.0, 1.0)
        val filled = kotlin.math.round(clamped * width).toInt()
        val percent = kotlin.math.round(clamped * 1000.0) / 10.0
        return "[" + "#".repeat(filled) + "-".repeat(width - filled) + "] " +
            percent.toString() + "%"
    }

    /** Spinner frame for a tick counter, cycling through four frames. */
    public fun spinnerFrame(tick: Int): String {
        val frames = listOf("|", "/", "-", "\\")
        return frames[((tick % frames.size) + frames.size) % frames.size]
    }
}
