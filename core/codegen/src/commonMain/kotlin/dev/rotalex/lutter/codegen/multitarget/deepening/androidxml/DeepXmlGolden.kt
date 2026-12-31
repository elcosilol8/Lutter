
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Outcome of comparing generated XML against a golden expectation.
 *
 * @property matches true when actual and expected agree after normalization.
 * @property firstDifferentLine one based line number of the first difference, or -1.
 * @property expectedLine content of the differing expected line, empty when none.
 * @property actualLine content of the differing actual line, empty when none.
 * @property diff unified style diff of the two texts, empty when they match.
 */
public data class DeepXmlGoldenResult(
    val matches: Boolean,
    val firstDifferentLine: Int = -1,
    val expectedLine: String = "",
    val actualLine: String = "",
    val diff: String = "",
) {
    /**
     * Deterministic ordering and golden file comparison for generated Android XML.
     *
     * Human readable summary suitable for a test failure message.
     */
    public fun describe(): String =
        if (matches) {
            "Golden XML matches."
        } else {
            buildString {
                append("Golden XML differs at line ").append(firstDifferentLine).append(".\n")
                append("Expected: ").append(expectedLine).append("\n")
                append("Actual:   ").append(actualLine).append("\n")
                append(diff)
            }
        }
}

/**
 * Normalizes generated XML for golden comparison.
 *
 * When the document parses, it is re-rendered with canonical attribute order and
 * indentation, so attribute order and layout noise do not fail golden tests while real
 * structural changes still do. Unparseable text falls back to blank line normalization.
 */
public fun deepXmlNormalizeForGolden(code: String): String {
    val normalizedLines =
        deepXmlNormalizeBlankLines(
            code.replace("\r\n", "\n").replace('\r', '\n'),
        )
    val root = deepXmlParse(normalizedLines) ?: return normalizedLines
    val rendered = deepXmlRender(root)
    val hasDeclaration = normalizedLines.trimStart().startsWith("<?xml")
    return if (hasDeclaration) {
        "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" + rendered
    } else {
        rendered
    }
}

/** Compares [actual] against [expected] after golden normalization. */
public fun deepXmlCompareGolden(
    expected: String,
    actual: String,
): DeepXmlGoldenResult {
    val normalizedExpected = deepXmlNormalizeForGolden(expected)
    val normalizedActual = deepXmlNormalizeForGolden(actual)
    if (normalizedExpected == normalizedActual) {
        return DeepXmlGoldenResult(matches = true)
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
    return DeepXmlGoldenResult(
        matches = false,
        firstDifferentLine = firstDifferent + 1,
        expectedLine = expectedLines.getOrNull(firstDifferent) ?: "<missing>",
        actualLine = actualLines.getOrNull(firstDifferent) ?: "<missing>",
        diff = deepXmlUnifiedDiff(normalizedExpected, normalizedActual),
    )
}

/** Produces a unified style diff between two XML texts. */
public fun deepXmlUnifiedDiff(
    expected: String,
    actual: String,
    contextLines: Int = 2,
): String {
    val expectedLines = expected.lines()
    val actualLines = actual.lines()
    if (expectedLines.size * actualLines.size > 400_000) {
        return deepXmlCoarseDiff(expectedLines, actualLines)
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
    val builder = StringBuilder("--- expected\n+++ actual\n")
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

internal fun deepXmlCoarseDiff(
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

/** A simple deterministic string hash, stable across runs and platforms. */
public fun deepXmlStableHash(text: String): Int {
    var hash = 0
    for (char in text) {
        hash = hash * 31 + char.code
    }
    return hash
}

/** Renders a stable fingerprint of an XML fragment for change detection. */
public fun deepXmlFragmentFingerprint(code: String): String {
    val normalized = deepXmlNormalizeForGolden(code)
    val hash = deepXmlStableHash(normalized).toUInt().toString(16).padStart(8, '0')
    return "lines=" + normalized.lines().size + " chars=" + normalized.length +
        " hash=" + hash
}

/** Orders diagnostics by severity, then code, then property, for stable reporting. */
public fun deepXmlSortDiagnostics(diagnostics: List<DeepXmlDiagnostic>): List<DeepXmlDiagnostic> =
    diagnostics.sortedWith(
        compareBy<DeepXmlDiagnostic> { it.severity.ordinal }
            .thenBy { it.code }
            .thenBy { it.prop }
            .thenBy { it.message },
    )

/** Removes duplicate diagnostics with identical code, message and property. */
public fun deepXmlDedupeDiagnostics(diagnostics: List<DeepXmlDiagnostic>): List<DeepXmlDiagnostic> =
    diagnostics.distinctBy { Triple(it.code, it.prop, it.message) }

/** Orders generated file paths deterministically, shallower paths first. */
public fun deepXmlSortFilePaths(paths: Collection<String>): List<String> =
    paths.distinct().sortedWith(
        compareBy<String> { path -> path.count { it == '/' } }
            .thenBy { it.lowercase() }
            .thenBy { it },
    )

/** Groups widget names by category, categories and members both sorted. */
public fun deepXmlGroupByCategory(categories: Map<String, String>): Map<String, List<String>> =
    categories.entries
        .groupBy { it.value }
        .mapValues { entry -> entry.value.map { it.key }.sorted() }
        .entries
        .sortedBy { it.key }
        .associate { it.key to it.value }

/** Renders the text that should replace a golden file when output changes intentionally. */
public fun deepXmlRenderGoldenFile(
    name: String,
    code: String,
): String {
    val normalized = deepXmlNormalizeForGolden(code)
    return buildString {
        append("Golden: ").append(name).append("\n")
        append("Fingerprint: ").append(deepXmlFragmentFingerprint(normalized)).append("\n")
        append("---\n")
        append(normalized).append("\n")
    }
}

/** Extracts the XML body from a golden file rendered by [deepXmlRenderGoldenFile]. */
public fun deepXmlParseGoldenFile(content: String): String {
    val separator = content.indexOf("\n---\n")
    if (separator < 0) return deepXmlNormalizeForGolden(content)
    return deepXmlNormalizeForGolden(content.substring(separator + 5))
}
