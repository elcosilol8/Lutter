package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Text and measure helpers for multi-target editor logic.
 *
 * Pure functions for fuzzy matching, relative time, pixel and zoom formatting and small
 * numeric helpers shared by preview, switcher, history and presentation models. No Compose
 * types are used so the logic stays testable in common code.
 *
 * Text and measure helpers shared by deepening editor logic.
 */
public object DeepEditorText {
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

    /**
     * Fuzzy subsequence score of a query against text, or null on no match.
     *
     * Consecutive matches and matches at word starts earn bonuses, gaps
     * cost points and earlier first matches rank higher. The score is
     * only meaningful relative to other results for the same query.
     */
    public fun fuzzyScore(
        query: String,
        text: String,
    ): Int? {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return 0
        val haystack = text.lowercase()
        var score = 0
        var searchFrom = 0
        var previousMatch = -2
        for (char in needle) {
            val foundAt = haystack.indexOf(char, searchFrom)
            if (foundAt < 0) return null
            score += 10
            if (foundAt == previousMatch + 1) score += 15
            if (foundAt == 0 || !haystack[foundAt - 1].isLetterOrDigit()) score += 12
            score -= (foundAt - searchFrom).coerceAtMost(10)
            previousMatch = foundAt
            searchFrom = foundAt + 1
        }
        if (haystack.startsWith(needle)) score += 25
        if (haystack == needle) score += 50
        return score
    }

    /** True when the query fuzzy matches the text. */
    public fun fuzzyMatches(
        query: String,
        text: String,
    ): Boolean = fuzzyScore(query, text) != null

    /** Ranks texts by fuzzy score for a query, best first. */
    public fun fuzzyRank(
        query: String,
        texts: List<String>,
        limit: Int = 20,
    ): List<String> {
        if (limit <= 0) return emptyList()
        return texts
            .mapNotNull { text -> fuzzyScore(query, text)?.let { text to it } }
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }
                    .thenBy { it.first.length }
                    .thenBy { it.first },
            ).take(limit)
            .map { it.first }
    }

    /** Initials of a display name, at most two letters. */
    public fun initials(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return "?"
        val letters =
            when {
                words.size == 1 -> words.first().take(2)
                else -> words.first().take(1) + words.last().take(1)
            }
        return letters.uppercase()
    }

    /** Relative time label for an age in milliseconds. */
    public fun relativeTimeLabel(ageMs: Long): String {
        if (ageMs < 0) return "in the future"
        val seconds = ageMs / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        return when {
            seconds < 5 -> "just now"
            seconds < 60 -> plural(seconds, "second") + " ago"
            minutes < 60 -> plural(minutes, "minute") + " ago"
            hours < 24 -> plural(hours, "hour") + " ago"
            days < 7 -> plural(days, "day") + " ago"
            days < 30 -> plural(days / 7, "week") + " ago"
            days < 365 -> plural(days / 30, "month") + " ago"
            else -> plural(days / 365, "year") + " ago"
        }
    }

    private fun plural(
        count: Long,
        noun: String,
    ): String = count.toString() + " " + noun + if (count == 1L) "" else "s"

    /** Pixel measure label, trimming a trailing .0. */
    public fun formatPx(value: Double): String {
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        val shown =
            if (rounded % 1.0 == 0.0) {
                rounded.toInt().toString()
            } else {
                rounded.toString()
            }
        return shown + " px"
    }

    /** Percentage label with one decimal, safe for zero totals. */
    public fun formatPercent(
        part: Double,
        total: Double,
    ): String {
        if (total <= 0.0) return "0.0%"
        val percent = kotlin.math.round(part / total * 1000.0) / 10.0
        return percent.toString() + "%"
    }

    /** Zoom factor label such as 50%, 100% or 2.5x. */
    public fun formatZoom(factor: Double): String {
        if (factor <= 0.0) return "0%"
        if (factor < 2.0) {
            val percent = kotlin.math.round(factor * 1000.0) / 10.0
            val shown =
                if (percent % 1.0 == 0.0) {
                    percent.toInt().toString()
                } else {
                    percent.toString()
                }
            return shown + "%"
        }
        val rounded = kotlin.math.round(factor * 10.0) / 10.0
        val shown =
            if (rounded % 1.0 == 0.0) {
                rounded.toInt().toString()
            } else {
                rounded.toString()
            }
        return shown + "x"
    }

    /** Clamps a value into a range, tolerating inverted bounds. */
    public fun clamp(
        value: Double,
        min: Double,
        max: Double,
    ): Double {
        val low = minOf(min, max)
        val high = maxOf(min, max)
        return value.coerceIn(low, high)
    }

    /** Linear interpolation between two values. */
    public fun lerp(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double = from + (to - from) * fraction.coerceIn(0.0, 1.0)

    /** Snaps a value to the nearest multiple of a step. */
    public fun snapToStep(
        value: Double,
        step: Double,
    ): Double {
        if (step <= 0.0) return value
        return kotlin.math.round(value / step) * step
    }

    /** Normalizes an angle in degrees into the 0 to 360 range. */
    public fun normalizeAngle(degrees: Double): Double {
        var result = degrees % 360.0
        if (result < 0.0) result += 360.0
        return result
    }

    /** Reduced aspect ratio label such as 16:9 for a size. */
    public fun aspectRatioLabel(
        width: Int,
        height: Int,
    ): String {
        if (width <= 0 || height <= 0) return "0:0"
        val divisor = gcd(width, height)
        return (width / divisor).toString() + ":" + (height / divisor).toString()
    }

    private fun gcd(
        first: Int,
        second: Int,
    ): Int {
        var a = kotlin.math.abs(first)
        var b = kotlin.math.abs(second)
        while (b != 0) {
            val remainder = a % b
            a = b
            b = remainder
        }
        return if (a == 0) 1 else a
    }

    /** Human readable file size using binary units. */
    public fun fileSizeLabel(bytes: Long): String {
        if (bytes < 0) return "-" + fileSizeLabel(-bytes)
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

    /** Ordinal label such as 1st, 2nd, 3rd or 11th. */
    public fun ordinal(number: Int): String {
        val suffix =
            when {
                number % 100 in 11..13 -> "th"
                number % 10 == 1 -> "st"
                number % 10 == 2 -> "nd"
                number % 10 == 3 -> "rd"
                else -> "th"
            }
        return number.toString() + suffix
    }

    /** Count with a correctly pluralized noun. */
    public fun pluralize(
        count: Int,
        singular: String,
        plural: String = singular + "s",
    ): String = count.toString() + " " + if (count == 1) singular else plural
}
