package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Extended MCP tool definitions for engine operations.
 *
 * Beyond the core document tools, these definitions declare read safety and expected cost
 * so clients can plan calls and the server can budget responses before executing anything.
 *
 * Category of a extended tool.
 */
public enum class DeepMcpToolExtCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Tools that only read document state. */
    READ("Read"),

    /** Tools that check documents and config. */
    VALIDATE("Validate"),

    /** Tools that generate code in memory. */
    GENERATE("Generate"),

    /** Tools that explain fit, losses and health. */
    ANALYZE("Analyze"),

    /** Tools that shape export bundles and reports. */
    EXPORT("Export"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One extended MCP tool definition.
 */
public data class DeepMcpToolExtEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepMcpToolExtCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Tool name as advertised to clients. */
    val toolName: String,
    /** Expected response cost in budget tokens. */
    val costTokens: Int,
    /** True when the tool never mutates state. */
    val readOnly: Boolean,
    /** Shape of the primary result. */
    val resultKind: String,
) {
    /** Searchable lowercase text built from every text field. */
    public fun searchText(): String =
        (
            id + " " + title + " " + summary + " " + tags.joinToString(" ") +
                " " + category.label
        ).lowercase()

    /** True when the entry carries the given tag, ignoring case. */
    public fun hasTag(tag: String): Boolean = tags.any { it.equals(tag, ignoreCase = true) }
}

/**
 * Aggregate statistics over extended tool definitions.
 */
public data class DeepMcpToolExtStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepMcpToolExtCategory, Int>,
    /** Sum of costTokens over every entry. */
    val numericTotal: Double,
    /** Average of costTokens. */
    val numericAverage: Double,
    /** Smallest costTokens value. */
    val numericMin: Double,
    /** Largest costTokens value. */
    val numericMax: Double,
    /** Entries where readOnly is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of extended MCP tools with cost metadata.
 */
public object DeepMcpToolExtCatalog {
    /** Every extended tool entry, in catalog order. */
    public val entries: List<DeepMcpToolExtEntry> =
        listOf(
            DeepMcpToolExtEntry(
                id = "diff-documents",
                title = "Diff Documents",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Compare two document versions and summarize structural changes.",
                tags = listOf("diff", "compare", "changes"),
                toolName = "diff_documents",
                costTokens = 45,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "compare-targets",
                title = "Compare Targets",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Score every target for one document with loss and warning counts.",
                tags = listOf("targets", "compare", "fit"),
                toolName = "compare_targets",
                costTokens = 60,
                readOnly = true,
                resultKind = "table",
            ),
            DeepMcpToolExtEntry(
                id = "explain-loss",
                title = "Explain Loss",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Explain one declared fidelity loss and available workarounds.",
                tags = listOf("loss", "explain", "fidelity"),
                toolName = "explain_loss",
                costTokens = 18,
                readOnly = true,
                resultKind = "text",
            ),
            DeepMcpToolExtEntry(
                id = "loss-report",
                title = "Loss Report",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Full fidelity loss report grouped by target and severity.",
                tags = listOf("loss", "report", "fidelity"),
                toolName = "loss_report",
                costTokens = 80,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "document-health",
                title = "Document Health",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Health summary with validation, coverage and backend availability.",
                tags = listOf("health", "summary", "diagnostics"),
                toolName = "document_health",
                costTokens = 55,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "search-text",
                title = "Search Text",
                category = DeepMcpToolExtCategory.READ,
                summary = "Find nodes whose text values contain a query string.",
                tags = listOf("search", "text", "nodes"),
                toolName = "search_text",
                costTokens = 25,
                readOnly = true,
                resultKind = "list",
            ),
            DeepMcpToolExtEntry(
                id = "list-assets",
                title = "List Assets",
                category = DeepMcpToolExtCategory.READ,
                summary = "List asset references with sizes and target variants.",
                tags = listOf("assets", "list", "media"),
                toolName = "list_assets",
                costTokens = 30,
                readOnly = true,
                resultKind = "list",
            ),
            DeepMcpToolExtEntry(
                id = "read-screen",
                title = "Read Screen",
                category = DeepMcpToolExtCategory.READ,
                summary = "Read one screen subtree without loading the whole document.",
                tags = listOf("screen", "read", "subtree"),
                toolName = "read_screen",
                costTokens = 40,
                readOnly = true,
                resultKind = "json",
            ),
            DeepMcpToolExtEntry(
                id = "list-routes",
                title = "List Routes",
                category = DeepMcpToolExtCategory.READ,
                summary = "List navigation routes and their destination screens.",
                tags = listOf("routes", "navigation", "list"),
                toolName = "list_routes",
                costTokens = 20,
                readOnly = true,
                resultKind = "list",
            ),
            DeepMcpToolExtEntry(
                id = "document-outline",
                title = "Document Outline",
                category = DeepMcpToolExtCategory.READ,
                summary = "Indented outline of screens and node kinds for orientation.",
                tags = listOf("outline", "tree", "structure"),
                toolName = "document_outline",
                costTokens = 35,
                readOnly = true,
                resultKind = "text",
            ),
            DeepMcpToolExtEntry(
                id = "validate-targets",
                title = "Validate All Targets",
                category = DeepMcpToolExtCategory.VALIDATE,
                summary = "Validate target fit for every backend in one call.",
                tags = listOf("validate", "targets", "fit"),
                toolName = "validate_targets",
                costTokens = 70,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "validate-accessibility",
                title = "Validate Accessibility",
                category = DeepMcpToolExtCategory.VALIDATE,
                summary = "Check labels, contrast and touch target sizes across screens.",
                tags = listOf("validate", "accessibility", "labels"),
                toolName = "validate_accessibility",
                costTokens = 50,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "validate-references",
                title = "Validate References",
                category = DeepMcpToolExtCategory.VALIDATE,
                summary = "Check routes, tokens and component references resolve.",
                tags = listOf("validate", "references", "links"),
                toolName = "validate_references",
                costTokens = 40,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "check-config",
                title = "Check Configuration",
                category = DeepMcpToolExtCategory.VALIDATE,
                summary = "Validate project configuration values and report problems.",
                tags = listOf("config", "validate", "project"),
                toolName = "check_config",
                costTokens = 15,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "generate-screen",
                title = "Generate Screen",
                category = DeepMcpToolExtCategory.GENERATE,
                summary = "Generate code for a single screen and target pair.",
                tags = listOf("generate", "screen", "target"),
                toolName = "generate_screen",
                costTokens = 90,
                readOnly = true,
                resultKind = "files",
            ),
            DeepMcpToolExtEntry(
                id = "generate-all-targets",
                title = "Generate All Targets",
                category = DeepMcpToolExtCategory.GENERATE,
                summary = "Generate every target and return a combined file index.",
                tags = listOf("generate", "all", "targets"),
                toolName = "generate_all_targets",
                costTokens = 240,
                readOnly = true,
                resultKind = "files",
            ),
            DeepMcpToolExtEntry(
                id = "preview-export",
                title = "Preview Export",
                category = DeepMcpToolExtCategory.GENERATE,
                summary = "Preview the export file tree and manifest without writing files.",
                tags = listOf("export", "preview", "manifest"),
                toolName = "preview_export",
                costTokens = 65,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "scaffold-plan",
                title = "Scaffold Plan",
                category = DeepMcpToolExtCategory.GENERATE,
                summary = "Plan project scaffolding files for a template and target.",
                tags = listOf("scaffold", "init", "plan"),
                toolName = "scaffold_plan",
                costTokens = 35,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "export-bundle-plan",
                title = "Export Bundle Plan",
                category = DeepMcpToolExtCategory.EXPORT,
                summary = "Plan bundle contents, checksums and archive layout.",
                tags = listOf("export", "bundle", "plan"),
                toolName = "export_bundle_plan",
                costTokens = 75,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "export-report",
                title = "Export Report",
                category = DeepMcpToolExtCategory.EXPORT,
                summary = "Human readable export summary with diagnostics and losses.",
                tags = listOf("export", "report", "summary"),
                toolName = "export_report",
                costTokens = 55,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "handoff-notes",
                title = "Handoff Notes",
                category = DeepMcpToolExtCategory.EXPORT,
                summary = "Generate handoff notes describing screens, targets and losses.",
                tags = listOf("handoff", "notes", "export"),
                toolName = "handoff_notes",
                costTokens = 60,
                readOnly = true,
                resultKind = "markdown",
            ),
            DeepMcpToolExtEntry(
                id = "release-checklist",
                title = "Release Checklist",
                category = DeepMcpToolExtCategory.EXPORT,
                summary = "Checklist of validations and artifacts needed before release.",
                tags = listOf("release", "checklist", "export"),
                toolName = "release_checklist",
                costTokens = 30,
                readOnly = true,
                resultKind = "markdown",
            ),
            DeepMcpToolExtEntry(
                id = "kind-usage",
                title = "Kind Usage",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Count node kind usage across the document by category.",
                tags = listOf("kinds", "usage", "stats"),
                toolName = "kind_usage",
                costTokens = 22,
                readOnly = true,
                resultKind = "table",
            ),
            DeepMcpToolExtEntry(
                id = "screen-complexity",
                title = "Screen Complexity",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Rank screens by node count, depth and interaction density.",
                tags = listOf("screens", "complexity", "stats"),
                toolName = "screen_complexity",
                costTokens = 28,
                readOnly = true,
                resultKind = "table",
            ),
            DeepMcpToolExtEntry(
                id = "target-readiness",
                title = "Target Readiness",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Readiness score per target with blocking issues listed.",
                tags = listOf("targets", "readiness", "score"),
                toolName = "target_readiness",
                costTokens = 48,
                readOnly = true,
                resultKind = "table",
            ),
            DeepMcpToolExtEntry(
                id = "find-unused",
                title = "Find Unused Definitions",
                category = DeepMcpToolExtCategory.ANALYZE,
                summary = "Find components and tokens that nothing references.",
                tags = listOf("unused", "dead", "definitions"),
                toolName = "find_unused",
                costTokens = 26,
                readOnly = true,
                resultKind = "list",
            ),
            DeepMcpToolExtEntry(
                id = "rename-preview",
                title = "Rename Preview",
                category = DeepMcpToolExtCategory.GENERATE,
                summary = "Preview every reference affected by renaming a screen or component.",
                tags = listOf("rename", "preview", "references"),
                toolName = "rename_preview",
                costTokens = 38,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "migration-preview",
                title = "Migration Preview",
                category = DeepMcpToolExtCategory.GENERATE,
                summary = "Preview document migration steps to the current schema version.",
                tags = listOf("migration", "schema", "preview"),
                toolName = "migration_preview",
                costTokens = 44,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "budget-estimate",
                title = "Budget Estimate",
                category = DeepMcpToolExtCategory.READ,
                summary = "Estimate token and time cost of a planned sequence of calls.",
                tags = listOf("budget", "cost", "estimate"),
                toolName = "budget_estimate",
                costTokens = 10,
                readOnly = true,
                resultKind = "report",
            ),
            DeepMcpToolExtEntry(
                id = "session-summary",
                title = "Session Summary",
                category = DeepMcpToolExtCategory.READ,
                summary = "Summarize tools called, budget spent and documents touched.",
                tags = listOf("session", "summary", "budget"),
                toolName = "session_summary",
                costTokens = 12,
                readOnly = true,
                resultKind = "report",
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepMcpToolExtEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepMcpToolExtEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown extended tool id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepMcpToolExtEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepMcpToolExtCategory): List<DeepMcpToolExtEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepMcpToolExtCategory, Int> =
        DeepMcpToolExtCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepMcpToolExtEntry> = entries.filter { it.hasTag(tag) }

    /** Every distinct tag, sorted alphabetically. */
    public fun allTags(): List<String> = entries.flatMap { it.tags }.distinct().sorted()

    /** Tag to entry ids index, with ids in catalog order. */
    public fun tagIndex(): Map<String, List<String>> {
        val index = mutableMapOf<String, MutableList<String>>()
        for (entry in entries) {
            for (tag in entry.tags) {
                index.getOrPut(tag) { mutableListOf() } += entry.id
            }
        }
        return index.mapValues { it.value.toList() }
    }

    /**
     * Ranked full text search over id, title, summary, tags and category.
     *
     * Every query token must match somewhere; title hits weigh most, then
     * id, tags, category and summary. Ties break by title for determinism.
     */
    public fun search(
        query: String,
        limit: Int = 20,
    ): List<DeepMcpToolExtEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepMcpToolExtEntry, Int>>()
        for (entry in entries) {
            var score = 0
            var matched = true
            for (token in tokens) {
                val tokenScore =
                    when {
                        entry.title.lowercase().contains(token) -> 5

                        entry.id.contains(token) -> 4

                        entry.tags.any { it.contains(token) } -> 3

                        entry.category.label
                            .lowercase()
                            .contains(token) -> 2

                        entry.summary.lowercase().contains(token) -> 1

                        else -> 0
                    }
                if (tokenScore == 0) {
                    matched = false
                    break
                }
                score += tokenScore
            }
            if (matched) {
                if (entry.title.equals(query.trim(), ignoreCase = true)) score += 10
                scored += entry to score
            }
        }
        return scored
            .sortedWith(compareByDescending<Pair<DeepMcpToolExtEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepMcpToolExtEntry> {
        val needle = text.trim().lowercase()
        if (needle.isEmpty() || limit <= 0) return emptyList()
        return entries
            .map { entry ->
                val distance =
                    minOf(
                        DeepMcpText.levenshtein(needle, entry.id),
                        DeepMcpText.levenshtein(needle, entry.title.lowercase()),
                    )
                entry to distance
            }.sortedWith(compareBy<Pair<DeepMcpToolExtEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepMcpToolExtEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by costTokens; descending by default. */
    public fun sortedByCostTokens(descending: Boolean = true): List<DeepMcpToolExtEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepMcpToolExtEntry> { it.costTokens }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepMcpToolExtEntry> { it.costTokens }.thenBy { it.title })
        }

    /** Highest costTokens entries, at most limit of them. */
    public fun topByCostTokens(limit: Int): List<DeepMcpToolExtEntry> =
        if (limit <= 0) emptyList() else sortedByCostTokens().take(limit)

    /** Entries where readOnly is true. */
    public fun readOnlyTools(): List<DeepMcpToolExtEntry> = entries.filter { it.readOnly }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepMcpToolExtEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepMcpToolExtEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepMcpToolExtEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepMcpToolExtStats {
        val values = entries.map { it.costTokens.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepMcpToolExtStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.readOnly },
            distinctTags = tagCounts.size,
            topTags =
                tagCounts.entries
                    .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                    .take(8)
                    .map { it.key to it.value },
        )
    }

    /**
     * Integrity problems in the catalog data itself.
     *
     * Checks blank and duplicate ids and titles, id shape, tag hygiene,
     * summary length and the declared costTokens range.
     */
    public fun validate(): List<String> {
        val problems = mutableListOf<String>()
        val idPattern = Regex("^[a-z0-9][a-z0-9-]*$")
        val seenIds = mutableSetOf<String>()
        val seenTitles = mutableSetOf<String>()
        for (entry in entries) {
            if (!idPattern.matches(entry.id)) problems += "Bad id shape: " + entry.id
            if (!seenIds.add(entry.id)) problems += "Duplicate id: " + entry.id
            if (!seenTitles.add(entry.title.lowercase())) {
                problems += "Duplicate title: " + entry.title
            }
            if (entry.summary.length < 24) problems += "Summary too short: " + entry.id
            if (entry.tags.isEmpty()) problems += "No tags: " + entry.id
            if (entry.tags.size != entry.tags.distinct().size) {
                problems += "Duplicate tags: " + entry.id
            }
            if (entry.tags.any { it.isBlank() || it != it.lowercase() }) {
                problems += "Tags must be lowercase and non-blank: " + entry.id
            }
            val value = entry.costTokens.toDouble()
            if (value < 1.0 || value > 500.0) {
                problems += "costTokens out of range for " + entry.id + ": " + value
            }
        }
        for (category in DeepMcpToolExtCategory.entries) {
            if (entries.none { it.category == category }) {
                problems += "Empty category: " + category.label
            }
        }
        return problems
    }

    /** Markdown table of every entry, one row per entry. */
    public fun renderMarkdown(): String {
        val lines = mutableListOf<String>()
        lines += "| Id | Title | Category | CostTokens | Tags |"
        lines += "| --- | --- | --- | --- | --- |"
        for (entry in entries) {
            lines += "| " + entry.id + " | " + escapeCell(entry.title) + " | " +
                entry.category.label + " | " + entry.costTokens + " | " +
                entry.tags.joinToString(", ") + " |"
        }
        return lines.joinToString("\n")
    }

    /** Plain text listing grouped by category, for terminal output. */
    public fun renderPlain(): String {
        val lines = mutableListOf<String>()
        for (category in DeepMcpToolExtCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.readOnly) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
