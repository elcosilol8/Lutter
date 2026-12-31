
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Outcome of comparing generated output against a golden expectation.
 *
 * @property matches true when actual and expected agree after normalization.
 * @property firstDifferentLine one based line number of the first difference, or -1.
 * @property expectedLine content of the differing expected line, empty when none.
 * @property actualLine content of the differing actual line, empty when none.
 * @property diff unified style diff of the two texts, empty when they match.
 */
public data class DeepGoldenResult(
    val matches: Boolean,
    val firstDifferentLine: Int = -1,
    val expectedLine: String = "",
    val actualLine: String = "",
    val diff: String = "",
) {
    /**
     * Golden file comparison utilities for generated Compose code.
     *
     * Human readable summary suitable for a test failure message.
     */
    public fun describe(): String =
        if (matches) {
            "Golden output matches."
        } else {
            buildString {
                append("Golden output differs at line ").append(firstDifferentLine).append(".\n")
                append("Expected: ").append(expectedLine).append("\n")
                append("Actual:   ").append(actualLine).append("\n")
                append(diff)
            }
        }
}

/**
 * Normalizes generated code for golden comparison.
 *
 * Trailing spaces are stripped, blank line runs collapse, and leading and trailing blank
 * lines are removed, so insignificant layout noise does not fail golden tests while real
 * content changes still do.
 */
public fun deepNormalizeForGolden(code: String): String =
    deepNormalizeBlankLines(code.replace("\r\n", "\n").replace('\r', '\n'), maxBlankLines = 1)

/** Compares [actual] against [expected] after golden normalization. */
public fun deepCompareGolden(
    expected: String,
    actual: String,
): DeepGoldenResult {
    val normalizedExpected = deepNormalizeForGolden(expected)
    val normalizedActual = deepNormalizeForGolden(actual)
    if (normalizedExpected == normalizedActual) {
        return DeepGoldenResult(matches = true)
    }
    val expectedLines = normalizedExpected.lines()
    val actualLines = normalizedActual.lines()
    var firstDifferent = -1
    val limit = maxOf(expectedLines.size, actualLines.size)
    for (index in 0 until limit) {
        if (expectedLines.getOrNull(index) != actualLines.getOrNull(index)) {
            firstDifferent = index
            break
        }
    }
    return DeepGoldenResult(
        matches = false,
        firstDifferentLine = firstDifferent + 1,
        expectedLine = expectedLines.getOrNull(firstDifferent) ?: "<missing>",
        actualLine = actualLines.getOrNull(firstDifferent) ?: "<missing>",
        diff = deepUnifiedDiff(normalizedExpected, normalizedActual),
    )
}

/**
 * Produces a unified style diff between two texts using a longest common subsequence table.
 *
 * Inputs are expected to be component sized fragments; for very large inputs the table is
 * capped and a coarse line by line diff is produced instead.
 */
public fun deepUnifiedDiff(
    expected: String,
    actual: String,
    contextLines: Int = 2,
): String {
    val expectedLines = expected.lines()
    val actualLines = actual.lines()
    if (expectedLines.size * actualLines.size > 400_000) {
        return deepCoarseDiff(expectedLines, actualLines)
    }
    val table = Array(expectedLines.size + 1) { IntArray(actualLines.size + 1) }
    for (i in expectedLines.indices.reversed()) {
        for (j in actualLines.indices.reversed()) {
            table[i][j] =
                if (expectedLines[i] == actualLines[j]) {
                    table[i + 1][j + 1] + 1
                } else {
                    maxOf(table[i + 1][j], table[i][j + 1])
                }
        }
    }
    val operations = mutableListOf<Pair<Char, String>>()
    var i = 0
    var j = 0
    while (i < expectedLines.size && j < actualLines.size) {
        when {
            expectedLines[i] == actualLines[j] -> {
                operations += ' ' to expectedLines[i]
                i += 1
                j += 1
            }

            table[i + 1][j] >= table[i][j + 1] -> {
                operations += '-' to expectedLines[i]
                i += 1
            }

            else -> {
                operations += '+' to actualLines[j]
                j += 1
            }
        }
    }
    while (i < expectedLines.size) {
        operations += '-' to expectedLines[i]
        i += 1
    }
    while (j < actualLines.size) {
        operations += '+' to actualLines[j]
        j += 1
    }
    val keep = BooleanArray(operations.size)
    for (index in operations.indices) {
        if (operations[index].first != ' ') {
            val from = maxOf(0, index - contextLines)
            val to = minOf(operations.lastIndex, index + contextLines)
            for (near in from..to) keep[near] = true
        }
    }
    val builder = StringBuilder()
    builder.append("--- expected\n+++ actual\n")
    var skipping = false
    for (index in operations.indices) {
        if (!keep[index]) {
            if (!skipping) {
                builder.append("@@ ... @@\n")
                skipping = true
            }
            continue
        }
        skipping = false
        builder.append(operations[index].first).append(operations[index].second).append("\n")
    }
    return builder.toString().trimEnd('\n')
}

internal fun deepCoarseDiff(
    expectedLines: List<String>,
    actualLines: List<String>,
): String {
    val builder = StringBuilder("--- expected\n+++ actual\n")
    val limit = maxOf(expectedLines.size, actualLines.size)
    for (index in 0 until limit) {
        val expected = expectedLines.getOrNull(index)
        val actual = actualLines.getOrNull(index)
        if (expected == actual) continue
        if (expected != null) builder.append("-").append(expected).append("\n")
        if (actual != null) builder.append("+").append(actual).append("\n")
    }
    return builder.toString().trimEnd('\n')
}

/** True when [actual] contains every line of [expectedFragment] in order. */
public fun deepContainsInOrder(
    actual: String,
    expectedFragment: String,
): Boolean {
    val actualLines = deepNormalizeForGolden(actual).lines()
    val fragmentLines =
        deepNormalizeForGolden(expectedFragment)
            .lines()
            .filter { it.isNotBlank() }
    var cursor = 0
    for (line in fragmentLines) {
        var found = false
        while (cursor < actualLines.size) {
            val candidate = actualLines[cursor].trim()
            cursor += 1
            if (candidate == line.trim()) {
                found = true
                break
            }
        }
        if (!found) return false
    }
    return true
}

/** Counts how many lines differ between two texts after golden normalization. */
public fun deepGoldenDifferenceCount(
    expected: String,
    actual: String,
): Int {
    val expectedLines = deepNormalizeForGolden(expected).lines()
    val actualLines = deepNormalizeForGolden(actual).lines()
    val limit = maxOf(expectedLines.size, actualLines.size)
    var differences = 0
    for (index in 0 until limit) {
        if (expectedLines.getOrNull(index) != actualLines.getOrNull(index)) {
            differences += 1
        }
    }
    return differences
}

/**
 * Renders the text that should replace a golden file when output changes intentionally.
 *
 * The header records the fragment fingerprint so reviewers can see the size of the change
 * without opening the whole file.
 */
public fun deepRenderGoldenFile(
    name: String,
    code: String,
): String {
    val normalized = deepNormalizeForGolden(code)
    return buildString {
        append("Golden: ").append(name).append("\n")
        append("Fingerprint: ").append(deepFragmentFingerprint(normalized)).append("\n")
        append("---\n")
        append(normalized).append("\n")
    }
}

/** Extracts the code body from a golden file rendered by [deepRenderGoldenFile]. */
public fun deepParseGoldenFile(content: String): String {
    val separator = content.indexOf("\n---\n")
    if (separator < 0) return deepNormalizeForGolden(content)
    return deepNormalizeForGolden(content.substring(separator + 5))
}

/** Compares a snippet against a golden file body, imports included when requested. */
public fun deepCompareSnippetGolden(
    expected: String,
    snippet: DeepSnippet,
    includeImports: Boolean = false,
): DeepGoldenResult {
    val actual =
        if (includeImports && snippet.imports.isNotEmpty()) {
            deepSortImports(snippet.imports).joinToString("\n") { "import $it" } +
                "\n\n" + snippet.code
        } else {
            snippet.code
        }
    return deepCompareGolden(expected, actual)
}
