package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Text helpers for multi-target MCP responses.
 *
 * Pure functions for JSON escaping, token estimation, truncation, pagination cursors and
 * secret redaction. Response shaping uses these to keep tool output bounded and safe for
 * model consumption.
 *
 * Text helpers shared by deepening MCP tools.
 */
public object DeepMcpText {
    /** Lowercase kebab-case slug built from arbitrary text. */
    public fun slugify(text: String): String =
        text
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')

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

    /** Escapes text for inclusion inside a JSON string literal. */
    public fun jsonEscape(text: String): String {
        val builder = StringBuilder()
        for (char in text) {
            when (char) {
                '"' -> {
                    builder.append("\\\"")
                }

                '\\' -> {
                    builder.append("\\\\")
                }

                '\n' -> {
                    builder.append("\\n")
                }

                '\r' -> {
                    builder.append("\\r")
                }

                '\t' -> {
                    builder.append("\\t")
                }

                '\b' -> {
                    builder.append("\\b")
                }

                '\u000C' -> {
                    builder.append("\\f")
                }

                else -> {
                    if (char.code < 0x20) {
                        builder.append("\\u")
                        builder.append(char.code.toString(16).padStart(4, '0'))
                    } else {
                        builder.append(char)
                    }
                }
            }
        }
        return builder.toString()
    }

    /** Wraps escaped text as a quoted JSON string literal. */
    public fun jsonString(text: String): String = "\"" + jsonEscape(text) + "\""

    /**
     * Estimates token count for budget checks.
     *
     * Uses the larger of a four-characters-per-token estimate and a
     * word based estimate, which tracks code heavy payloads better than
     * either alone. The result is a planning bound, not a tokenizer.
     */
    public fun estimateTokens(text: String): Int {
        if (text.isEmpty()) return 0
        val byChars = (text.length + 3) / 4
        val words = text.split(Regex("\\s+")).count { it.isNotEmpty() }
        val byWords = (words * 4 + 2) / 3
        return maxOf(byChars, byWords)
    }

    /** Truncates the middle of long text with an omission marker. */
    public fun truncateMiddle(
        text: String,
        maxLength: Int,
    ): String {
        if (maxLength <= 0) return ""
        if (text.length <= maxLength) return text
        val marker = "\n... [truncated " + (text.length - maxLength) + " chars] ...\n"
        if (maxLength <= marker.length + 2) {
            return text.substring(0, maxLength)
        }
        val keep = maxLength - marker.length
        val head = keep / 2 + keep % 2
        val tail = keep / 2
        return text.substring(0, head) + marker + text.substring(text.length - tail)
    }

    /** Keeps the head of long text and marks the omitted tail. */
    public fun truncateTail(
        text: String,
        maxLength: Int,
    ): String {
        if (maxLength <= 0) return ""
        if (text.length <= maxLength) return text
        val marker = "\n... [truncated " + (text.length - maxLength) + " chars]"
        if (maxLength <= marker.length) return text.substring(0, maxLength)
        return text.substring(0, maxLength - marker.length) + marker
    }

    /**
     * Summarizes many lines as head, omission marker and tail.
     *
     * Line oriented truncation keeps generated code readable because cut
     * points never land inside a line.
     */
    public fun summarizeLines(
        text: String,
        maxLines: Int,
    ): String {
        if (maxLines <= 0) return ""
        val lines = text.lines()
        if (lines.size <= maxLines) return text
        if (maxLines == 1) return lines.first()
        val headCount = (maxLines - 1) / 2 + (maxLines - 1) % 2
        val tailCount = (maxLines - 1) / 2
        val omitted = lines.size - headCount - tailCount
        val kept = mutableListOf<String>()
        kept += lines.take(headCount)
        kept += "... [" + omitted + " lines omitted] ..."
        kept += lines.takeLast(tailCount)
        return kept.joinToString("\n")
    }

    /**
     * Encodes a pagination cursor for an offset.
     *
     * The cursor is opaque to clients: a version prefix, the offset in
     * base 36 and a checksum digit so stale or hand edited cursors are
     * rejected instead of silently paging from a wrong position.
     */
    public fun cursorEncode(offset: Int): String {
        require(offset >= 0) { "Offset must not be negative" }
        val body = offset.toString(36)
        return "v1." + body + "." + checksum(body)
    }

    /** Decodes a cursor offset, or null when the cursor is invalid. */
    public fun cursorDecode(cursor: String): Int? {
        val parts = cursor.trim().split('.')
        if (parts.size != 3 || parts[0] != "v1") return null
        if (checksum(parts[1]) != parts[2]) return null
        val offset = parts[1].toIntOrNull(36) ?: return null
        return if (offset >= 0) offset else null
    }

    private fun checksum(body: String): String {
        var hash = 7
        for (char in body) hash = (hash * 31 + char.code) % 1296
        return hash.toString(36).padStart(2, '0')
    }

    /**
     * Redacts common secret shapes from text before it leaves the server.
     *
     * Covers key value pairs for token, password, secret and api key
     * names, bearer credentials and long hexadecimal strings.
     */
    public fun redactSecrets(text: String): String {
        var result = text
        result =
            result.replace(
                Regex("(?i)(token|password|passwd|secret|api[_-]?key)(\\s*[:=]\\s*)\\S+"),
            ) { match -> match.groupValues[1] + match.groupValues[2] + "***" }
        result = result.replace(Regex("(?i)bearer\\s+[A-Za-z0-9._-]+"), "Bearer ***")
        result = result.replace(Regex("\\b[0-9a-fA-F]{40,}\\b"), "***")
        return result
    }

    /** True when text appears to contain a secret shape. */
    public fun containsSecret(text: String): Boolean = redactSecrets(text) != text

    /** Percentage label with one decimal, safe for zero totals. */
    public fun percentLabel(
        part: Int,
        total: Int,
    ): String {
        if (total <= 0) return "0.0%"
        val percent = kotlin.math.round(part.toDouble() / total.toDouble() * 1000.0) / 10.0
        return percent.toString() + "%"
    }

    /** Human readable byte size using binary units. */
    public fun humanBytes(bytes: Long): String {
        if (bytes < 0) return "-" + humanBytes(-bytes)
        if (bytes < 1024) return bytes.toString() + " B"
        val units = listOf("KB", "MB", "GB", "TB")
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

    /** Word wraps text to a maximum width without splitting long words. */
    public fun wrapText(
        text: String,
        width: Int,
    ): String {
        require(width > 0) { "Width must be positive" }
        val lines = mutableListOf<String>()
        for (paragraph in text.split("\n")) {
            var current = StringBuilder()
            for (word in paragraph.split(' ').filter { it.isNotEmpty() }) {
                when {
                    current.isEmpty() -> {
                        current.append(word)
                    }

                    current.length + 1 + word.length <= width -> {
                        current.append(' ').append(word)
                    }

                    else -> {
                        lines += current.toString()
                        current = StringBuilder(word)
                    }
                }
            }
            lines += current.toString()
        }
        return lines.joinToString("\n")
    }

    /** Bullet list with a configurable marker. */
    public fun bulletList(
        items: List<String>,
        marker: String = "-",
    ): String = items.joinToString("\n") { marker + " " + it }

    /** Aligned key value lines, with keys padded to a common width. */
    public fun keyValues(pairs: List<Pair<String, String>>): String {
        if (pairs.isEmpty()) return ""
        val width = pairs.maxOf { it.first.length }
        return pairs.joinToString("\n") { (key, value) ->
            key.padEnd(width) + ": " + value
        }
    }

    /** Score formatted with one decimal place. */
    public fun formatScore(value: Double): String = (kotlin.math.round(value * 10.0) / 10.0).toString()
}
