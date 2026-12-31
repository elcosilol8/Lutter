package dev.rotalex.lutter.analysis.multitarget

/**
 * One textual usage of an API name in consumer source.
 */
public data class ApiUsageSite(
    val qualifiedName: String,
    val file: String,
    val line: Int,
    val snippet: String,
)

/**
 * Scans consumer source text for usages of known API declarations.
 *
 * Matching is lexical: qualified names and imported simple names count,
 * occurrences inside line comments and string literals are skipped.
 */
public object ApiUsageScanner {
    /**
     * Finds usage sites of surface declarations in one source file.
     */
    public fun scan(
        file: String,
        source: String,
        surface: ApiSurface,
    ): List<ApiUsageSite> {
        val declarations = surface.publicDeclarations()
        val bySimpleName = declarations.groupBy { it.simpleName() }
        val imported = importedNames(source)
        val sites = mutableListOf<ApiUsageSite>()
        val lines = source.lines()
        for ((index, rawLine) in lines.withIndex()) {
            val code = stripStringsAndComments(rawLine)
            if (code.isBlank()) continue
            if (code.trimStart().startsWith("import ")) continue
            for (declaration in declarations) {
                val qualified = declaration.qualifiedName
                val simple = declaration.simpleName()
                val usesQualified = code.contains(qualified)
                val usesImported = qualified in imported && containsWord(code, simple)
                val usesUniqueSimple =
                    bySimpleName[simple]?.size == 1 &&
                        imported.any { it.substringBeforeLast('.') == declaration.container() } &&
                        containsWord(code, simple)
                if (usesQualified || usesImported || usesUniqueSimple) {
                    sites += ApiUsageSite(qualified, file, index + 1, rawLine.trim())
                }
            }
        }
        return sites
    }

    /**
     * Imported qualified names declared in source.
     */
    public fun importedNames(source: String): Set<String> =
        source
            .lines()
            .map { it.trim() }
            .filter { it.startsWith("import ") }
            .map { it.removePrefix("import ").substringBefore(" as ").trim() }
            .toSet()

    /**
     * Removes string literal contents and trailing line comments.
     */
    public fun stripStringsAndComments(line: String): String {
        val builder = StringBuilder()
        var index = 0
        var inString = false
        while (index < line.length) {
            val current = line[index]
            when {
                inString && current == '\\' -> {
                    index += 2
                }

                current == '"' -> {
                    inString = !inString
                    index++
                }

                !inString && current == '/' && line.getOrNull(index + 1) == '/' -> {
                    return builder.toString()
                }

                inString -> {
                    index++
                }

                else -> {
                    builder.append(current)
                    index++
                }
            }
        }
        return builder.toString()
    }

    private fun containsWord(
        text: String,
        word: String,
    ): Boolean {
        var start = 0
        while (true) {
            val found = text.indexOf(word, start)
            if (found < 0) return false
            val before = text.getOrNull(found - 1)
            val after = text.getOrNull(found + word.length)
            val beforeOk = before == null || !(before.isLetterOrDigit() || before == '_')
            val afterOk = after == null || !(after.isLetterOrDigit() || after == '_')
            if (beforeOk && afterOk) return true
            start = found + 1
        }
    }
}

/**
 * Impact of an API diff on scanned consumer usages.
 */
public data class UsageImpact(
    val affectedSites: List<ApiUsageSite>,
    val deprecatedSites: List<ApiUsageSite>,
    val totalSites: Int,
) {
    /**
     * Returns true when the upgrade breaks scanned code.
     */
    public fun isBreaking(): Boolean = affectedSites.isNotEmpty()

    /**
     * Markdown impact summary.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("## Consumer impact\n\n")
        builder.append("- usages scanned: ").append(totalSites).append('\n')
        builder.append("- breaking sites: ").append(affectedSites.size).append('\n')
        builder.append("- deprecated sites: ").append(deprecatedSites.size).append("\n\n")
        for (site in affectedSites) {
            builder
                .append("- `")
                .append(site.qualifiedName)
                .append("` at ")
                .append(site.file)
                .append(':')
                .append(site.line)
                .append('\n')
        }
        return builder.toString()
    }
}

/**
 * Computes consumer impact from usage sites and an API diff.
 */
public fun usageImpact(
    sites: List<ApiUsageSite>,
    diff: ApiDiff,
): UsageImpact {
    val breaking = diff.breakingChanges().map { it.qualifiedName }.toSet()
    val deprecated =
        diff.changes
            .filter { it.kind == ApiChangeKind.DEPRECATED }
            .map { it.qualifiedName }
            .toSet()
    return UsageImpact(
        affectedSites = sites.filter { it.qualifiedName in breaking },
        deprecatedSites = sites.filter { it.qualifiedName in deprecated },
        totalSites = sites.size,
    )
}

/**
 * Release notes assembled from changelog, API diff and consumer impact.
 */
public data class ReleaseNotes(
    val version: SemVer,
    val changelog: Changelog,
    val apiDiff: ApiDiff?,
    val impact: UsageImpact?,
) {
    /**
     * Full markdown release notes.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("# Release ").append(version).append("\n\n")
        builder.append(changelog.toMarkdown())
        if (apiDiff != null) builder.append(apiDiff.toMarkdown()).append('\n')
        if (impact != null) builder.append(impact.toMarkdown())
        return builder.toString()
    }
}

/**
 * Version catalog entry for ecosystem consumers.
 */
public data class CatalogEntry(
    val name: String,
    val version: SemVer,
    val channel: ReleaseChannel,
)

/**
 * Renders a version catalog in TOML style for build tooling.
 */
public fun renderVersionCatalog(entries: List<CatalogEntry>): String {
    val builder = StringBuilder()
    builder.append("[versions]\n")
    for (entry in entries.sortedBy { it.name }) {
        builder
            .append(entry.name)
            .append(" = \"")
            .append(entry.version)
            .append("\"\n")
    }
    return builder.toString()
}

/**
 * Parses a version catalog rendered by renderVersionCatalog.
 */
public fun parseVersionCatalog(text: String): List<CatalogEntry> {
    val entries = mutableListOf<CatalogEntry>()
    for (line in text.lines()) {
        val trimmed = line.trim()
        if (!trimmed.contains('=')) continue
        val name = trimmed.substringBefore('=').trim()
        val rawVersion = trimmed.substringAfter('=').trim().trim('"')
        val version = SemVer.parse(rawVersion) ?: continue
        entries += CatalogEntry(name, version, channelOf(version))
    }
    return entries
}
