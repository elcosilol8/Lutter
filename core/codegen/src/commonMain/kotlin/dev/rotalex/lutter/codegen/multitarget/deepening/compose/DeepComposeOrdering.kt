
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Deterministic ordering of properties, components and emitted fragments.
 *
 * Canonical property emission order shared by every component emitter.
 */
public val deepCanonicalPropOrder: List<String> =
    listOf(
        "value",
        "checked",
        "selected",
        "text",
        "label",
        "title",
        "subtitle",
        "headline",
        "supportingText",
        "placeholder",
        "contentDescription",
        "onValueChange",
        "onCheckedChange",
        "onClick",
        "onDismissRequest",
        "enabled",
        "readOnly",
        "isError",
        "singleLine",
        "maxLines",
        "minLines",
        "leadingIcon",
        "trailingIcon",
        "icon",
        "image",
        "colors",
        "shape",
        "border",
        "elevation",
        "contentPadding",
        "modifier",
        "content",
    )

/** Rank of a property in the canonical order; unknown properties sort after known ones. */
public fun deepPropRank(name: String): Int {
    val index = deepCanonicalPropOrder.indexOf(name)
    return if (index >= 0) index else deepCanonicalPropOrder.size
}

/**
 * Sorts named arguments into canonical property order.
 *
 * Arguments are `name = value` strings; the sort is stable, so arguments with equal rank
 * keep their relative order and output stays deterministic.
 */
public fun deepSortNamedArguments(args: List<String>): List<String> =
    args
        .withIndex()
        .sortedWith(
            compareBy<IndexedValue<String>> { entry ->
                deepPropRank(entry.value.substringBefore(" =").trim())
            }.thenBy { entry ->
                entry.value.substringBefore(" =").trim()
            }.thenBy { it.index },
        ).map { it.value }

/** Sorts property names into canonical order, breaking ties alphabetically. */
public fun deepSortPropNames(names: Collection<String>): List<String> =
    names.sortedWith(compareBy<String> { deepPropRank(it) }.thenBy { it })

/**
 * Topologically sorts component names so dependencies are emitted before dependents.
 *
 * [dependencies] maps a component to the components it uses. Cycles are broken by falling
 * back to alphabetical order for the remaining nodes, and unknown dependency names are
 * ignored, so the result is always a permutation of the input keys plus dependency names.
 */
public fun deepTopologicalOrder(dependencies: Map<String, Set<String>>): List<String> {
    val nodes = (dependencies.keys + dependencies.values.flatten()).toSet()
    val remaining = nodes.toMutableSet()
    val result = mutableListOf<String>()
    while (remaining.isNotEmpty()) {
        val ready =
            remaining
                .filter { node ->
                    (dependencies[node] ?: emptySet()).none { it in remaining && it != node }
                }.sorted()
        if (ready.isEmpty()) {
            result += remaining.sorted()
            break
        }
        result += ready
        remaining -= ready.toSet()
    }
    return result
}

/** Groups component names by category, categories and members both sorted. */
public fun deepGroupByCategory(categories: Map<String, String>): Map<String, List<String>> =
    categories.entries
        .groupBy { it.value }
        .mapValues { entry -> entry.value.map { it.key }.sorted() }
        .entries
        .sortedBy { it.key }
        .associate { it.key to it.value }

/** Stable sort of snippets by their first line, for deterministic file assembly. */
public fun deepSortSnippets(snippets: List<DeepSnippet>): List<DeepSnippet> =
    snippets
        .withIndex()
        .sortedWith(
            compareBy<IndexedValue<DeepSnippet>> {
                it.value.code
                    .lineSequence()
                    .firstOrNull() ?: ""
            }.thenBy { it.index },
        ).map { it.value }

/** Removes duplicate snippets keeping the first occurrence of each distinct code text. */
public fun deepDedupeSnippets(snippets: List<DeepSnippet>): List<DeepSnippet> {
    val seen = mutableSetOf<String>()
    return snippets.filter { snippet -> seen.add(snippet.code) }
}

/** Orders diagnostics by severity, then code, then property, for stable reporting. */
public fun deepSortDiagnostics(diagnostics: List<DeepDiagnostic>): List<DeepDiagnostic> =
    diagnostics.sortedWith(
        compareBy<DeepDiagnostic> { it.severity.ordinal }
            .thenBy { it.code }
            .thenBy { it.prop }
            .thenBy { it.message },
    )

/** Removes duplicate diagnostics with identical code, message and property. */
public fun deepDedupeDiagnostics(diagnostics: List<DeepDiagnostic>): List<DeepDiagnostic> =
    diagnostics.distinctBy { Triple(it.code, it.prop, it.message) }

/** A simple deterministic string hash, stable across runs and platforms. */
public fun deepStableHash(text: String): Int {
    var hash = 0
    for (char in text) {
        hash = hash * 31 + char.code
    }
    return hash
}

/** Renders a stable fingerprint of a fragment for change detection in golden files. */
public fun deepFragmentFingerprint(code: String): String {
    val normalized = deepNormalizeBlankLines(code)
    val hash = deepStableHash(normalized).toUInt().toString(16).padStart(8, '0')
    return "lines=" + normalized.lines().size + " chars=" + normalized.length + " hash=" + hash
}

/** Orders file paths so shallower paths and alphabetical order win, deterministically. */
public fun deepSortFilePaths(paths: Collection<String>): List<String> =
    paths.distinct().sortedWith(
        compareBy<String> { path -> path.count { it == '/' } }
            .thenBy { it.lowercase() }
            .thenBy { it },
    )

/** Interleaves two ordered lists deterministically, preserving each list order. */
public fun <T> deepStableMerge(
    first: List<T>,
    second: List<T>,
    key: (T) -> String,
): List<T> {
    val result = mutableListOf<T>()
    var left = 0
    var right = 0
    while (left < first.size && right < second.size) {
        if (key(first[left]) <= key(second[right])) {
            result += first[left]
            left += 1
        } else {
            result += second[right]
            right += 1
        }
    }
    while (left < first.size) {
        result += first[left]
        left += 1
    }
    while (right < second.size) {
        result += second[right]
        right += 1
    }
    return result
}
