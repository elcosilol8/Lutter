
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Import collection, sorting, conflict resolution and unused import removal.
 *
 * One parsed import directive with an optional alias.
 */
public data class DeepImport(
    val path: String,
    val alias: String = "",
) {
    /** Simple name brought into scope by this import. */
    val simpleName: String
        get() = alias.ifEmpty { path.substringAfterLast('.') }

    /** True for wildcard imports ending in `.*`. */
    val isWildcard: Boolean
        get() = path.endsWith(".*")

    /** Renders the import as it appears after the `import` keyword. */
    public fun render(): String = if (alias.isEmpty()) path else "$path as $alias"
}

/** Parses one import directive text, with or without the leading `import` keyword. */
public fun deepParseImport(text: String): DeepImport {
    val cleaned = text.trim().removePrefix("import").trim()
    val aliasParts = cleaned.split(" as ")
    return if (aliasParts.size == 2) {
        DeepImport(aliasParts[0].trim(), aliasParts[1].trim())
    } else {
        DeepImport(cleaned)
    }
}

/** Extracts every import directive from a Kotlin source text. */
public fun deepExtractImports(source: String): List<DeepImport> =
    source
        .lines()
        .map { it.trim() }
        .filter { it.startsWith("import ") }
        .map { deepParseImport(it) }

/** Removes import directives and the package line from a Kotlin source text. */
public fun deepStripPackageAndImports(source: String): String =
    source
        .lines()
        .filterNot { line ->
            val trimmed = line.trim()
            trimmed.startsWith("import ") || trimmed.startsWith("package ")
        }.joinToString("\n")
        .trim('\n')

/** Sort group of an import path; lower groups are emitted first. */
public fun deepImportGroup(path: String): Int =
    when {
        path.startsWith("androidx.compose.") -> 0
        path.startsWith("androidx.") -> 1
        path.startsWith("kotlinx.") -> 2
        path.startsWith("kotlin.") -> 3
        path.startsWith("java.") || path.startsWith("javax.") -> 4
        else -> 5
    }

/**
 * Sorts imports deterministically: by group, then lexicographically by path and alias.
 *
 * Duplicates and blank entries are removed. The same input set always yields the same order.
 */
public fun deepSortImports(imports: Collection<String>): List<String> =
    imports
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .sortedWith(
            compareBy<String> { deepImportGroup(deepParseImport(it).path) }
                .thenBy { deepParseImport(it).path }
                .thenBy { deepParseImport(it).alias },
        )

/** Sorts parsed imports with the same deterministic ordering as [deepSortImports]. */
public fun deepSortParsedImports(imports: Collection<DeepImport>): List<DeepImport> =
    imports.distinct().sortedWith(
        compareBy<DeepImport> { deepImportGroup(it.path) }
            .thenBy { it.path }
            .thenBy { it.alias },
    )

/** Finds simple name collisions between distinct import paths. */
public fun deepFindImportConflicts(imports: Collection<String>): Map<String, List<String>> =
    imports
        .map { deepParseImport(it) }
        .filter { !it.isWildcard && it.alias.isEmpty() }
        .groupBy { it.simpleName }
        .filterValues { group -> group.map { it.path }.distinct().size > 1 }
        .mapValues { entry ->
            entry.value
                .map { it.path }
                .distinct()
                .sorted()
        }

/**
 * Resolves simple name collisions by aliasing all but the first import of each name.
 *
 * The alias is built from the last two path segments, for example
 * `androidx.compose.material3.Text` colliding with another `Text` becomes `Material3Text`.
 * Input order after sorting decides which import keeps the plain name, so the result is
 * deterministic.
 */
public fun deepResolveImportConflicts(imports: Collection<String>): List<DeepImport> {
    val sorted = deepSortParsedImports(imports.map { deepParseImport(it) })
    val taken = mutableSetOf<String>()
    val result = mutableListOf<DeepImport>()
    for (import in sorted) {
        if (import.isWildcard || import.alias.isNotEmpty()) {
            result += import
            taken += import.simpleName
            continue
        }
        if (import.simpleName !in taken) {
            result += import
            taken += import.simpleName
        } else {
            val segments = import.path.split('.')
            val qualifier =
                if (segments.size >= 2) {
                    deepToPascalCase(segments[segments.size - 2])
                } else {
                    "Imported"
                }
            var alias = qualifier + import.simpleName
            var counter = 2
            while (alias in taken) {
                alias = qualifier + import.simpleName + counter
                counter += 1
            }
            result += import.copy(alias = alias)
            taken += alias
        }
    }
    return result
}

/** True when [simpleName] appears as a whole word in [code] outside string literals. */
public fun deepSymbolUsedInCode(
    simpleName: String,
    code: String,
): Boolean {
    if (simpleName.isEmpty() || simpleName == "*") return true
    var index = 0
    var inString = false
    var escaped = false
    while (index < code.length) {
        val char = code[index]
        when {
            escaped -> {
                escaped = false
            }

            char == '\\' && inString -> {
                escaped = true
            }

            char == '"' -> {
                inString = !inString
            }

            !inString && (char.isLetter() || char == '_') -> {
                var end = index
                while (end < code.length && (code[end].isLetterOrDigit() || code[end] == '_')) {
                    end += 1
                }
                if (code.substring(index, end) == simpleName) return true
                index = end - 1
            }
        }
        index += 1
    }
    return false
}

/**
 * Removes imports whose simple name never appears in [code].
 *
 * Wildcard imports are always kept because their members cannot be enumerated from the
 * fragment alone, and imports listed in [keep] are preserved unconditionally.
 */
public fun deepRemoveUnusedImports(
    imports: Collection<String>,
    code: String,
    keep: Set<String> = emptySet(),
): List<String> =
    deepSortImports(imports).filter { text ->
        val import = deepParseImport(text)
        import.isWildcard ||
            text in keep ||
            import.path in keep ||
            deepSymbolUsedInCode(import.simpleName, code)
    }

/** Expands known wildcard imports into the explicit members used by [code]. */
public fun deepExpandWildcardImports(
    imports: Collection<String>,
    code: String,
): List<String> {
    val knownMembers: Map<String, List<String>> =
        mapOf(
            "androidx.compose.material3" to
                listOf(
                    "Button",
                    "Card",
                    "Checkbox",
                    "Icon",
                    "MaterialTheme",
                    "OutlinedTextField",
                    "Scaffold",
                    "Slider",
                    "Surface",
                    "Switch",
                    "Text",
                    "TopAppBar",
                ),
            "androidx.compose.foundation.layout" to
                listOf(
                    "Arrangement",
                    "Box",
                    "Column",
                    "Row",
                    "Spacer",
                    "fillMaxSize",
                    "fillMaxWidth",
                    "height",
                    "padding",
                    "size",
                    "width",
                ),
            "androidx.compose.runtime" to
                listOf(
                    "Composable",
                    "LaunchedEffect",
                    "derivedStateOf",
                    "getValue",
                    "mutableStateOf",
                    "remember",
                    "rememberSaveable",
                    "setValue",
                ),
            "androidx.compose.ui" to
                listOf(
                    "Alignment",
                    "Modifier",
                    "draw",
                    "graphicsLayer",
                ),
        )
    val result = mutableListOf<String>()
    for (text in imports) {
        val import = deepParseImport(text)
        if (!import.isWildcard) {
            result += text
            continue
        }
        val basePackage = import.path.removeSuffix(".*")
        val members = knownMembers[basePackage]
        if (members == null) {
            result += text
        } else {
            for (member in members) {
                if (deepSymbolUsedInCode(member, code)) {
                    result += "$basePackage.$member"
                }
            }
        }
    }
    return deepSortImports(result)
}

/**
 * Full import optimization pipeline: expand wildcards, drop unused, resolve conflicts, sort.
 *
 * Returns rendered import directives ready to place after the package line.
 */
public fun deepOptimizeImports(
    imports: Collection<String>,
    code: String,
    keep: Set<String> = emptySet(),
): List<String> {
    val expanded = deepExpandWildcardImports(imports, code)
    val used = deepRemoveUnusedImports(expanded, code, keep)
    return deepResolveImportConflicts(used).map { it.render() }
}

/** Infers imports implied by well known symbols appearing in [code]. */
public fun deepInferImports(code: String): Set<String> {
    val symbolImports: Map<String, String> =
        mapOf(
            "Composable" to "androidx.compose.runtime.Composable",
            "remember" to "androidx.compose.runtime.remember",
            "rememberSaveable" to "androidx.compose.runtime.saveable.rememberSaveable",
            "mutableStateOf" to "androidx.compose.runtime.mutableStateOf",
            "mutableIntStateOf" to "androidx.compose.runtime.mutableIntStateOf",
            "mutableFloatStateOf" to "androidx.compose.runtime.mutableFloatStateOf",
            "derivedStateOf" to "androidx.compose.runtime.derivedStateOf",
            "LaunchedEffect" to "androidx.compose.runtime.LaunchedEffect",
            "DisposableEffect" to "androidx.compose.runtime.DisposableEffect",
            "Modifier" to "androidx.compose.ui.Modifier",
            "Alignment" to "androidx.compose.ui.Alignment",
            "Color" to "androidx.compose.ui.graphics.Color",
            "dp" to "androidx.compose.ui.unit.dp",
            "sp" to "androidx.compose.ui.unit.sp",
            "MaterialTheme" to "androidx.compose.material3.MaterialTheme",
            "Icons" to "androidx.compose.material.icons.Icons",
            "Preview" to "androidx.compose.ui.tooling.preview.Preview",
            "semantics" to "androidx.compose.ui.semantics.semantics",
            "Role" to "androidx.compose.ui.semantics.Role",
            "testTag" to "androidx.compose.ui.platform.testTag",
            "clickable" to "androidx.compose.foundation.clickable",
            "background" to "androidx.compose.foundation.background",
            "border" to "androidx.compose.foundation.border",
            "padding" to "androidx.compose.foundation.layout.padding",
            "fillMaxWidth" to "androidx.compose.foundation.layout.fillMaxWidth",
            "fillMaxSize" to "androidx.compose.foundation.layout.fillMaxSize",
            "fillMaxHeight" to "androidx.compose.foundation.layout.fillMaxHeight",
            "size" to "androidx.compose.foundation.layout.size",
            "width" to "androidx.compose.foundation.layout.width",
            "height" to "androidx.compose.foundation.layout.height",
            "Arrangement" to "androidx.compose.foundation.layout.Arrangement",
            "LazyColumn" to "androidx.compose.foundation.lazy.LazyColumn",
            "items" to "androidx.compose.foundation.lazy.items",
            "rememberLazyListState" to "androidx.compose.foundation.lazy.rememberLazyListState",
            "NavController" to "androidx.navigation.NavController",
            "stringResource" to "androidx.compose.ui.res.stringResource",
            "painterResource" to "androidx.compose.ui.res.painterResource",
            "colorResource" to "androidx.compose.ui.res.colorResource",
            "dimensionResource" to "androidx.compose.ui.res.dimensionResource",
        )
    val result = mutableSetOf<String>()
    for ((symbol, path) in symbolImports) {
        if (deepSymbolUsedInCode(symbol, code)) result += path
    }
    if (deepSymbolUsedInCode("by", code) && code.contains("mutableStateOf")) {
        result += "androidx.compose.runtime.getValue"
        result += "androidx.compose.runtime.setValue"
    }
    return result
}

/** Merges import sets from several snippets and optimizes them against the combined code. */
public fun deepMergeSnippetImports(snippets: List<DeepSnippet>): List<String> {
    val allImports = snippets.flatMap { it.imports }
    val allCode = snippets.joinToString("\n") { it.code }
    return deepOptimizeImports(allImports + deepInferImports(allCode), allCode)
}

/** Candidate imports considered by component emitters before unused import removal. */
internal val deepComposeImportPool: Set<String> =
    setOf(
        "androidx.compose.foundation.BorderStroke",
        "androidx.compose.foundation.Image",
        "androidx.compose.foundation.background",
        "androidx.compose.foundation.border",
        "androidx.compose.foundation.clickable",
        "androidx.compose.foundation.horizontalScroll",
        "androidx.compose.foundation.layout.Arrangement",
        "androidx.compose.foundation.layout.Box",
        "androidx.compose.foundation.layout.Column",
        "androidx.compose.foundation.layout.PaddingValues",
        "androidx.compose.foundation.layout.Row",
        "androidx.compose.foundation.layout.Spacer",
        "androidx.compose.foundation.layout.fillMaxHeight",
        "androidx.compose.foundation.layout.fillMaxSize",
        "androidx.compose.foundation.layout.fillMaxWidth",
        "androidx.compose.foundation.layout.height",
        "androidx.compose.foundation.layout.padding",
        "androidx.compose.foundation.layout.size",
        "androidx.compose.foundation.layout.width",
        "androidx.compose.foundation.rememberScrollState",
        "androidx.compose.foundation.shape.CircleShape",
        "androidx.compose.foundation.verticalScroll",
        "androidx.compose.material.icons.Icons",
        "androidx.compose.material3.Badge",
        "androidx.compose.material3.ButtonDefaults",
        "androidx.compose.material3.CardDefaults",
        "androidx.compose.material3.Icon",
        "androidx.compose.material3.IconButton",
        "androidx.compose.material3.MaterialTheme",
        "androidx.compose.material3.Text",
        "androidx.compose.material3.TextButton",
        "androidx.compose.ui.Alignment",
        "androidx.compose.ui.Modifier",
        "androidx.compose.ui.draw.alpha",
        "androidx.compose.ui.draw.clip",
        "androidx.compose.ui.draw.shadow",
        "androidx.compose.ui.graphics.Color",
        "androidx.compose.ui.layout.ContentScale",
        "androidx.compose.ui.platform.testTag",
        "androidx.compose.ui.semantics.Role",
        "androidx.compose.ui.semantics.contentDescription",
        "androidx.compose.ui.semantics.heading",
        "androidx.compose.ui.semantics.liveRegion",
        "androidx.compose.ui.semantics.semantics",
        "androidx.compose.ui.semantics.stateDescription",
        "androidx.compose.ui.unit.dp",
        "androidx.compose.ui.unit.sp",
    )
