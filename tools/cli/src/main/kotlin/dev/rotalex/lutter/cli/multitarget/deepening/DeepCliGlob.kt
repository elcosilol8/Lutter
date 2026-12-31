package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Glob matching and ignore rules for CLI file selection.
 *
 * Watch mode, export file filtering and project scanning all need the same pattern
 * language: star, question mark, character classes, brace expansion, double star segments
 * and negation with last match wins, as in ignore files.
 *
 * One parsed ignore style glob pattern.
 */
public data class DeepCliGlobPattern(
    /** Original pattern text. */
    val raw: String,
    /** Pattern without negation and trailing slash markers. */
    val pattern: String,
    /** True when the pattern re-includes previously ignored paths. */
    val negated: Boolean,
    /** True when the pattern only matches directories. */
    val directoryOnly: Boolean,
    /** True when the pattern is anchored to the root. */
    val anchored: Boolean,
)

/** Glob matching, brace expansion and ignore rule evaluation. */
public object DeepCliGlob {
    /** Maximum brace expansions produced for one pattern. */
    public const val MAX_BRACE_EXPANSIONS: Int = 256

    /** Normalizes a path to forward slashes without dot segments. */
    public fun normalizePath(path: String): String {
        val unified = path.replace('\\', '/')
        val absolute = unified.startsWith("/")
        val segments = mutableListOf<String>()
        for (segment in unified.split('/')) {
            when (segment) {
                "", "." -> {
                    Unit
                }

                ".." -> {
                    if (segments.isNotEmpty() && segments.last() != "..") {
                        segments.removeAt(segments.size - 1)
                    } else if (!absolute) {
                        segments += segment
                    }
                }

                else -> {
                    segments += segment
                }
            }
        }
        val joined = segments.joinToString("/")
        return if (absolute) "/" + joined else joined
    }

    /** Parses one ignore style pattern line, or null for blanks and comments. */
    public fun parsePattern(line: String): DeepCliGlobPattern? {
        var text = line.trim()
        if (text.isEmpty() || text.startsWith("#")) return null
        var negated = false
        if (text.startsWith("!")) {
            negated = true
            text = text.substring(1)
        } else if (text.startsWith("\\!") || text.startsWith("\\#")) {
            text = text.substring(1)
        }
        var directoryOnly = false
        if (text.endsWith("/") && text.length > 1) {
            directoryOnly = true
            text = text.dropLast(1)
        }
        var anchored = false
        if (text.startsWith("/")) {
            anchored = true
            text = text.substring(1)
        } else if ('/' in text.dropLastWhile { it == '/' }) {
            anchored = true
        }
        return DeepCliGlobPattern(line.trim(), text, negated, directoryOnly, anchored)
    }

    /**
     * Expands brace alternations such as src/{a,b}.kt.
     *
     * Nested braces expand recursively and the result is capped so a
     * hostile pattern cannot explode combinatorially.
     */
    public fun expandBraces(pattern: String): List<String> {
        val open = findBraceOpen(pattern) ?: return listOf(pattern)
        val close = findBraceClose(pattern, open) ?: return listOf(pattern)
        val prefix = pattern.substring(0, open)
        val suffix = pattern.substring(close + 1)
        val alternatives = splitAlternatives(pattern.substring(open + 1, close))
        if (alternatives.size < 2) return listOf(pattern)
        val results = mutableListOf<String>()
        for (alternative in alternatives) {
            for (expanded in expandBraces(prefix + alternative + suffix)) {
                if (results.size >= MAX_BRACE_EXPANSIONS) return results
                results += expanded
            }
        }
        return results
    }

    private fun findBraceOpen(pattern: String): Int? {
        var index = 0
        while (index < pattern.length) {
            when (pattern[index]) {
                '\\' -> index++
                '{' -> return index
            }
            index++
        }
        return null
    }

    private fun findBraceClose(
        pattern: String,
        open: Int,
    ): Int? {
        var depth = 0
        var index = open
        while (index < pattern.length) {
            when (pattern[index]) {
                '\\' -> {
                    index++
                }

                '{' -> {
                    depth++
                }

                '}' -> {
                    depth--
                    if (depth == 0) return index
                }
            }
            index++
        }
        return null
    }

    private fun splitAlternatives(text: String): List<String> {
        val parts = mutableListOf<String>()
        var depth = 0
        var start = 0
        var index = 0
        while (index < text.length) {
            when (text[index]) {
                '\\' -> {
                    index++
                }

                '{' -> {
                    depth++
                }

                '}' -> {
                    depth--
                }

                ',' -> {
                    if (depth == 0) {
                        parts += text.substring(start, index)
                        start = index + 1
                    }
                }
            }
            index++
        }
        parts += text.substring(start)
        return parts
    }

    /** True when a path matches a glob pattern, braces included. */
    public fun matches(
        pattern: String,
        path: String,
    ): Boolean {
        val normalized = normalizePath(path)
        return expandBraces(pattern).any { expanded ->
            matchExpanded(expanded, normalized)
        }
    }

    private fun matchExpanded(
        pattern: String,
        path: String,
    ): Boolean {
        val cleanPattern = pattern.removePrefix("/")
        val patternSegments = cleanPattern.split('/').filter { it.isNotEmpty() }
        val pathSegments = path.split('/').filter { it.isNotEmpty() }
        if (patternSegments.isEmpty()) return pathSegments.isEmpty()
        if (patternSegments.size == 1 && "**" !in patternSegments[0]) {
            return pathSegments.any { segmentMatches(patternSegments[0], it) }
        }
        return matchSegments(patternSegments, 0, pathSegments, 0)
    }

    private fun matchSegments(
        pattern: List<String>,
        patternIndex: Int,
        path: List<String>,
        pathIndex: Int,
    ): Boolean {
        if (patternIndex == pattern.size) return pathIndex == path.size
        val segment = pattern[patternIndex]
        if (segment == "**") {
            for (skip in pathIndex..path.size) {
                if (matchSegments(pattern, patternIndex + 1, path, skip)) return true
            }
            return false
        }
        if (pathIndex >= path.size) return false
        if (!segmentMatches(segment, path[pathIndex])) return false
        return matchSegments(pattern, patternIndex + 1, path, pathIndex + 1)
    }

    /**
     * Matches one path segment against a pattern segment.
     *
     * Supports star, question mark, character classes with ranges and
     * negation, and backslash escaping. Matching is a memoized dynamic
     * program so adversarial patterns stay polynomial.
     */
    public fun segmentMatches(
        pattern: String,
        segment: String,
    ): Boolean {
        val memo = mutableMapOf<Pair<Int, Int>, Boolean>()

        fun match(
            patternIndex: Int,
            segmentIndex: Int,
        ): Boolean {
            val key = patternIndex to segmentIndex
            memo[key]?.let { return it }
            val result = computeMatch(pattern, patternIndex, segment, segmentIndex, ::match)
            memo[key] = result
            return result
        }
        return match(0, 0)
    }

    private fun computeMatch(
        pattern: String,
        patternIndex: Int,
        segment: String,
        segmentIndex: Int,
        recurse: (Int, Int) -> Boolean,
    ): Boolean {
        if (patternIndex >= pattern.length) return segmentIndex >= segment.length
        return when (val char = pattern[patternIndex]) {
            '*' -> {
                var next = patternIndex
                while (next < pattern.length && pattern[next] == '*') next++
                (segmentIndex..segment.length).any { recurse(next, it) }
            }

            '?' -> {
                segmentIndex < segment.length &&
                    recurse(patternIndex + 1, segmentIndex + 1)
            }

            '\\' -> {
                if (patternIndex + 1 >= pattern.length) {
                    segmentIndex < segment.length && segment[segmentIndex] == '\\' &&
                        recurse(patternIndex + 1, segmentIndex + 1)
                } else {
                    segmentIndex < segment.length &&
                        segment[segmentIndex] == pattern[patternIndex + 1] &&
                        recurse(patternIndex + 2, segmentIndex + 1)
                }
            }

            '[' -> {
                val close = classClose(pattern, patternIndex)
                if (close < 0 || segmentIndex >= segment.length) {
                    segmentIndex < segment.length && segment[segmentIndex] == '[' &&
                        recurse(patternIndex + 1, segmentIndex + 1)
                } else {
                    val body = pattern.substring(patternIndex + 1, close)
                    classMatches(body, segment[segmentIndex]) &&
                        recurse(close + 1, segmentIndex + 1)
                }
            }

            else -> {
                segmentIndex < segment.length && segment[segmentIndex] == char &&
                    recurse(patternIndex + 1, segmentIndex + 1)
            }
        }
    }

    private fun classClose(
        pattern: String,
        open: Int,
    ): Int {
        var index = open + 1
        if (index < pattern.length && (pattern[index] == '!' || pattern[index] == '^')) {
            index++
        }
        if (index < pattern.length && pattern[index] == ']') index++
        while (index < pattern.length) {
            if (pattern[index] == ']') return index
            index++
        }
        return -1
    }

    private fun classMatches(
        body: String,
        char: Char,
    ): Boolean {
        var text = body
        var negated = false
        if (text.startsWith("!") || text.startsWith("^")) {
            negated = true
            text = text.substring(1)
        }
        var matched = false
        var index = 0
        while (index < text.length) {
            when {
                text[index] == '\\' && index + 1 < text.length -> {
                    if (char == text[index + 1]) matched = true
                    index += 2
                }

                index + 2 < text.length && text[index + 1] == '-' -> {
                    if (char in text[index]..text[index + 2]) matched = true
                    index += 3
                }

                else -> {
                    if (char == text[index]) matched = true
                    index++
                }
            }
        }
        return matched != negated
    }

    /** True when any pattern matches the path. */
    public fun matchesAny(
        patterns: List<String>,
        path: String,
    ): Boolean = patterns.any { matches(it, path) }

    /**
     * Evaluates ignore rules with last match wins semantics.
     *
     * Unanchored patterns match at any depth, directory patterns match
     * everything below the directory, and negated patterns re-include.
     */
    public fun isIgnored(
        patternLines: List<String>,
        path: String,
        isDirectory: Boolean,
    ): Boolean {
        val normalized = normalizePath(path)
        var ignored = false
        for (line in patternLines) {
            val parsed = parsePattern(line) ?: continue
            if (parsed.directoryOnly && !isDirectory) {
                val directory = normalized.substringBeforeLast('/', "")
                if (directory.isEmpty()) continue
                if (matchesRule(parsed, directory)) ignored = !parsed.negated
                continue
            }
            if (matchesRule(parsed, normalized)) ignored = !parsed.negated
        }
        return ignored
    }

    private fun matchesRule(
        parsed: DeepCliGlobPattern,
        path: String,
    ): Boolean {
        if (matches(parsed.pattern, path)) return true
        if (!parsed.anchored) {
            val segments = path.split('/')
            for (start in 1 until segments.size) {
                if (matches(parsed.pattern, segments.drop(start).joinToString("/"))) {
                    return true
                }
            }
        }
        if (parsed.directoryOnly) {
            val segments = path.split('/')
            for (end in 1 until segments.size) {
                if (matches(parsed.pattern, segments.take(end).joinToString("/"))) {
                    return true
                }
            }
        }
        return false
    }

    /** Paths that survive the ignore rules, in input order. */
    public fun filterIgnored(
        patternLines: List<String>,
        paths: List<String>,
        directories: Set<String> = emptySet(),
    ): List<String> =
        paths.filter { path ->
            !isIgnored(patternLines, path, path in directories)
        }

    /** Static directory prefix before the first magic segment. */
    public fun staticPrefix(pattern: String): String {
        val segments = pattern.removePrefix("/").split('/')
        val kept = mutableListOf<String>()
        for (segment in segments) {
            if (segment.any { it in "*?[{" }) break
            kept += segment
        }
        if (kept.size == segments.size && kept.isNotEmpty()) {
            kept.removeAt(kept.size - 1)
        }
        return kept.joinToString("/")
    }

    /** Specificity score; literal patterns outrank wildcard patterns. */
    public fun specificity(pattern: String): Int {
        var score = 0
        for (char in pattern) {
            score +=
                when (char) {
                    '*' -> -4
                    '?' -> -2
                    '[', '{' -> -1
                    '/' -> 2
                    else -> 1
                }
        }
        return score
    }

    /** Patterns sorted from most to least specific. */
    public fun sortBySpecificity(patterns: List<String>): List<String> =
        patterns.sortedWith(
            compareByDescending<String> { specificity(it) }.thenBy { it },
        )

    /** Problems that make a pattern invalid or suspicious. */
    public fun validate(pattern: String): List<String> {
        val problems = mutableListOf<String>()
        if (pattern.isBlank()) problems += "Pattern is blank"
        if (pattern.contains("***")) problems += "Triple star is not meaningful"
        var index = 0
        while (index < pattern.length) {
            when (pattern[index]) {
                '\\' -> {
                    index++
                }

                '[' -> {
                    if (classClose(pattern, index) < 0) {
                        problems += "Unclosed character class at " + index
                    }
                }

                '{' -> {
                    val close = findBraceClose(pattern, index)
                    if (close == null) {
                        problems += "Unclosed brace at " + index
                    } else if (splitAlternatives(
                            pattern.substring(index + 1, close),
                        ).size < 2
                    ) {
                        problems += "Brace group without alternatives at " + index
                    }
                }
            }
            index++
        }
        if (expandBraces(pattern).size >= MAX_BRACE_EXPANSIONS) {
            problems += "Brace expansion reaches the safety cap"
        }
        return problems
    }
}
