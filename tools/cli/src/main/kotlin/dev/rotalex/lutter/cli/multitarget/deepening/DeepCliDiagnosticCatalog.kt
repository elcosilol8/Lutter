package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Extended diagnostic catalog for CLI reporting.
 *
 * Every diagnostic the deepening commands can emit is declared with severity rank, area
 * and whether an automatic fix exists, so text, JSON and annotation formatters share one
 * source.
 *
 * Category of a diagnostic.
 */
public enum class DeepCliDiagnosticCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Document tree shape problems. */
    STRUCTURE("Structure"),

    /** Invalid or missing values. */
    VALUES("Values"),

    /** Features a target cannot express. */
    TARGET_FIT("Target fit"),

    /** Labels, contrast and touch targets. */
    ACCESSIBILITY("Accessibility"),

    /** Sizes and counts that hurt rendering. */
    PERFORMANCE("Performance"),

    /** Broken links between document parts. */
    REFERENCES("References"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One diagnostic definition.
 */
public data class DeepCliDiagnosticEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepCliDiagnosticCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Stable diagnostic code. */
    val code: String,
    /** Severity from 1 info to 5 error. */
    val severityRank: Int,
    /** True when a safe automatic fix exists. */
    val autoFixable: Boolean,
    /** Subsystem that emits the diagnostic. */
    val area: String,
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
 * Aggregate statistics over diagnostic definitions.
 */
public data class DeepCliDiagnosticStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepCliDiagnosticCategory, Int>,
    /** Sum of severityRank over every entry. */
    val numericTotal: Double,
    /** Average of severityRank. */
    val numericAverage: Double,
    /** Smallest severityRank value. */
    val numericMin: Double,
    /** Largest severityRank value. */
    val numericMax: Double,
    /** Entries where autoFixable is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of diagnostics with severity and fix metadata.
 */
public object DeepCliDiagnosticCatalog {
    /** Every diagnostic entry, in catalog order. */
    public val entries: List<DeepCliDiagnosticEntry> =
        listOf(
            DeepCliDiagnosticEntry(
                id = "duplicate-node-id",
                title = "Duplicate Node Id",
                category = DeepCliDiagnosticCategory.STRUCTURE,
                summary = "Two nodes share one id, so references and diffs become ambiguous.",
                tags = listOf("id", "duplicate", "tree"),
                code = "MT-D001",
                severityRank = 5,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "orphan-node",
                title = "Orphan Node",
                category = DeepCliDiagnosticCategory.STRUCTURE,
                summary = "A node exists outside every screen tree and never renders.",
                tags = listOf("orphan", "tree", "unreachable"),
                code = "MT-D002",
                severityRank = 4,
                autoFixable = true,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "empty-screen",
                title = "Empty Screen",
                category = DeepCliDiagnosticCategory.STRUCTURE,
                summary = "A screen has no root content and would generate a blank page.",
                tags = listOf("screen", "empty", "root"),
                code = "MT-D003",
                severityRank = 4,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "nesting-too-deep",
                title = "Nesting Too Deep",
                category = DeepCliDiagnosticCategory.STRUCTURE,
                summary = "Layout nesting exceeds the depth budget for readable generated code.",
                tags = listOf("nesting", "depth", "layout"),
                code = "MT-D004",
                severityRank = 2,
                autoFixable = false,
                area = "analyzer",
            ),
            DeepCliDiagnosticEntry(
                id = "single-child-wrapper",
                title = "Single Child Wrapper",
                category = DeepCliDiagnosticCategory.STRUCTURE,
                summary = "A wrapper node with one child adds depth without layout effect.",
                tags = listOf("wrapper", "redundant", "layout"),
                code = "MT-D005",
                severityRank = 1,
                autoFixable = true,
                area = "analyzer",
            ),
            DeepCliDiagnosticEntry(
                id = "missing-required-value",
                title = "Missing Required Value",
                category = DeepCliDiagnosticCategory.VALUES,
                summary = "A node is missing a value its kind requires to generate code.",
                tags = listOf("required", "missing", "value"),
                code = "MT-D101",
                severityRank = 5,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "value-out-of-range",
                title = "Value Out Of Range",
                category = DeepCliDiagnosticCategory.VALUES,
                summary = "A numeric value falls outside the range its kind accepts.",
                tags = listOf("range", "numeric", "value"),
                code = "MT-D102",
                severityRank = 4,
                autoFixable = true,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "unknown-enum-value",
                title = "Unknown Enum Value",
                category = DeepCliDiagnosticCategory.VALUES,
                summary = "An enum value is not one of the choices the kind declares.",
                tags = listOf("enum", "choice", "value"),
                code = "MT-D103",
                severityRank = 5,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "malformed-color",
                title = "Malformed Color",
                category = DeepCliDiagnosticCategory.VALUES,
                summary = "A color value cannot be parsed as hex, rgb or a named token.",
                tags = listOf("color", "parse", "value"),
                code = "MT-D104",
                severityRank = 4,
                autoFixable = true,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "negative-size",
                title = "Negative Size",
                category = DeepCliDiagnosticCategory.VALUES,
                summary = "A width, height or spacing value is negative where sizes must be positive.",
                tags = listOf("size", "negative", "layout"),
                code = "MT-D105",
                severityRank = 4,
                autoFixable = true,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "unsupported-kind",
                title = "Unsupported Kind For Target",
                category = DeepCliDiagnosticCategory.TARGET_FIT,
                summary = "The target backend has no mapping for this node kind and will drop it.",
                tags = listOf("kind", "target", "loss"),
                code = "MT-D201",
                severityRank = 4,
                autoFixable = false,
                area = "backend",
            ),
            DeepCliDiagnosticEntry(
                id = "unsupported-gesture",
                title = "Unsupported Gesture For Target",
                category = DeepCliDiagnosticCategory.TARGET_FIT,
                summary = "A gesture recognizer cannot be expressed on the selected target.",
                tags = listOf("gesture", "target", "loss"),
                code = "MT-D202",
                severityRank = 3,
                autoFixable = false,
                area = "backend",
            ),
            DeepCliDiagnosticEntry(
                id = "approximated-layout",
                title = "Approximated Layout",
                category = DeepCliDiagnosticCategory.TARGET_FIT,
                summary = "Layout constraints are approximated and may shift on the target.",
                tags = listOf("layout", "target", "approximation"),
                code = "MT-D203",
                severityRank = 2,
                autoFixable = false,
                area = "backend",
            ),
            DeepCliDiagnosticEntry(
                id = "missing-platform-asset",
                title = "Missing Platform Asset",
                category = DeepCliDiagnosticCategory.TARGET_FIT,
                summary = "An asset variant required by the target platform is absent.",
                tags = listOf("asset", "platform", "target"),
                code = "MT-D204",
                severityRank = 3,
                autoFixable = false,
                area = "backend",
            ),
            DeepCliDiagnosticEntry(
                id = "font-fallback",
                title = "Font Fallback Applied",
                category = DeepCliDiagnosticCategory.TARGET_FIT,
                summary = "The requested font is unavailable on the target and a fallback is used.",
                tags = listOf("font", "fallback", "target"),
                code = "MT-D205",
                severityRank = 2,
                autoFixable = false,
                area = "backend",
            ),
            DeepCliDiagnosticEntry(
                id = "missing-content-label",
                title = "Missing Content Label",
                category = DeepCliDiagnosticCategory.ACCESSIBILITY,
                summary = "An interactive or image node has no label for assistive technology.",
                tags = listOf("label", "screen-reader", "a11y"),
                code = "MT-D301",
                severityRank = 3,
                autoFixable = false,
                area = "accessibility",
            ),
            DeepCliDiagnosticEntry(
                id = "low-contrast-text",
                title = "Low Contrast Text",
                category = DeepCliDiagnosticCategory.ACCESSIBILITY,
                summary = "Text contrast against its background is below the readable threshold.",
                tags = listOf("contrast", "text", "a11y"),
                code = "MT-D302",
                severityRank = 3,
                autoFixable = false,
                area = "accessibility",
            ),
            DeepCliDiagnosticEntry(
                id = "small-touch-target",
                title = "Small Touch Target",
                category = DeepCliDiagnosticCategory.ACCESSIBILITY,
                summary = "An interactive node is smaller than the minimum touch target size.",
                tags = listOf("touch", "target-size", "a11y"),
                code = "MT-D303",
                severityRank = 2,
                autoFixable = true,
                area = "accessibility",
            ),
            DeepCliDiagnosticEntry(
                id = "color-only-meaning",
                title = "Color Only Meaning",
                category = DeepCliDiagnosticCategory.ACCESSIBILITY,
                summary = "State is communicated by color alone without text or icon support.",
                tags = listOf("color", "meaning", "a11y"),
                code = "MT-D304",
                severityRank = 2,
                autoFixable = false,
                area = "accessibility",
            ),
            DeepCliDiagnosticEntry(
                id = "missing-focus-order",
                title = "Missing Focus Order",
                category = DeepCliDiagnosticCategory.ACCESSIBILITY,
                summary = "Keyboard focus order cannot be derived for a group of controls.",
                tags = listOf("focus", "keyboard", "a11y"),
                code = "MT-D305",
                severityRank = 2,
                autoFixable = false,
                area = "accessibility",
            ),
            DeepCliDiagnosticEntry(
                id = "huge-list-inline",
                title = "Huge Inline List",
                category = DeepCliDiagnosticCategory.PERFORMANCE,
                summary = "A list inlines hundreds of children instead of using a lazy container.",
                tags = listOf("list", "lazy", "rendering"),
                code = "MT-D401",
                severityRank = 3,
                autoFixable = false,
                area = "performance",
            ),
            DeepCliDiagnosticEntry(
                id = "oversized-image",
                title = "Oversized Image Asset",
                category = DeepCliDiagnosticCategory.PERFORMANCE,
                summary = "An image asset is far larger than its displayed size requires.",
                tags = listOf("image", "asset", "size"),
                code = "MT-D402",
                severityRank = 2,
                autoFixable = true,
                area = "performance",
            ),
            DeepCliDiagnosticEntry(
                id = "deep-shadow-stack",
                title = "Deep Shadow Stack",
                category = DeepCliDiagnosticCategory.PERFORMANCE,
                summary = "Stacked shadows and blurs force expensive offscreen rendering.",
                tags = listOf("shadow", "blur", "rendering"),
                code = "MT-D403",
                severityRank = 2,
                autoFixable = false,
                area = "performance",
            ),
            DeepCliDiagnosticEntry(
                id = "animation-layout-thrash",
                title = "Animation Layout Thrash",
                category = DeepCliDiagnosticCategory.PERFORMANCE,
                summary = "An animation mutates layout properties on every frame.",
                tags = listOf("animation", "layout", "frames"),
                code = "MT-D404",
                severityRank = 3,
                autoFixable = false,
                area = "performance",
            ),
            DeepCliDiagnosticEntry(
                id = "unbounded-text",
                title = "Unbounded Text",
                category = DeepCliDiagnosticCategory.PERFORMANCE,
                summary = "Text without line limits can grow layout cost on long content.",
                tags = listOf("text", "layout", "growth"),
                code = "MT-D405",
                severityRank = 1,
                autoFixable = true,
                area = "performance",
            ),
            DeepCliDiagnosticEntry(
                id = "broken-route-target",
                title = "Broken Route Target",
                category = DeepCliDiagnosticCategory.REFERENCES,
                summary = "A navigation action points at a screen that does not exist.",
                tags = listOf("route", "navigation", "missing"),
                code = "MT-D501",
                severityRank = 5,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "unknown-token-reference",
                title = "Unknown Token Reference",
                category = DeepCliDiagnosticCategory.REFERENCES,
                summary = "A value references a design token that is not defined.",
                tags = listOf("token", "reference", "missing"),
                code = "MT-D502",
                severityRank = 4,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "unknown-component-reference",
                title = "Unknown Component Reference",
                category = DeepCliDiagnosticCategory.REFERENCES,
                summary = "A component instance references a component that is not defined.",
                tags = listOf("component", "reference", "missing"),
                code = "MT-D503",
                severityRank = 5,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "cyclic-component-reference",
                title = "Cyclic Component Reference",
                category = DeepCliDiagnosticCategory.REFERENCES,
                summary = "Components reference each other in a cycle and cannot expand.",
                tags = listOf("component", "cycle", "expansion"),
                code = "MT-D504",
                severityRank = 5,
                autoFixable = false,
                area = "validator",
            ),
            DeepCliDiagnosticEntry(
                id = "unused-definition",
                title = "Unused Definition",
                category = DeepCliDiagnosticCategory.REFERENCES,
                summary = "A defined component or token is never referenced anywhere.",
                tags = listOf("unused", "dead", "definition"),
                code = "MT-D505",
                severityRank = 1,
                autoFixable = true,
                area = "analyzer",
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepCliDiagnosticEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepCliDiagnosticEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown diagnostic id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepCliDiagnosticEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepCliDiagnosticCategory): List<DeepCliDiagnosticEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepCliDiagnosticCategory, Int> =
        DeepCliDiagnosticCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepCliDiagnosticEntry> = entries.filter { it.hasTag(tag) }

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
    ): List<DeepCliDiagnosticEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepCliDiagnosticEntry, Int>>()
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
            .sortedWith(compareByDescending<Pair<DeepCliDiagnosticEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepCliDiagnosticEntry> {
        val needle = text.trim().lowercase()
        if (needle.isEmpty() || limit <= 0) return emptyList()
        return entries
            .map { entry ->
                val distance =
                    minOf(
                        DeepCliText.levenshtein(needle, entry.id),
                        DeepCliText.levenshtein(needle, entry.title.lowercase()),
                    )
                entry to distance
            }.sortedWith(compareBy<Pair<DeepCliDiagnosticEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepCliDiagnosticEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by severityRank; descending by default. */
    public fun sortedBySeverityRank(descending: Boolean = true): List<DeepCliDiagnosticEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepCliDiagnosticEntry> { it.severityRank }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepCliDiagnosticEntry> { it.severityRank }.thenBy { it.title })
        }

    /** Highest severityRank entries, at most limit of them. */
    public fun topBySeverityRank(limit: Int): List<DeepCliDiagnosticEntry> =
        if (limit <= 0) emptyList() else sortedBySeverityRank().take(limit)

    /** Entries where autoFixable is true. */
    public fun autoFixableEntries(): List<DeepCliDiagnosticEntry> = entries.filter { it.autoFixable }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepCliDiagnosticEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepCliDiagnosticEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepCliDiagnosticEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepCliDiagnosticStats {
        val values = entries.map { it.severityRank.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepCliDiagnosticStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.autoFixable },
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
     * summary length and the declared severityRank range.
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
            val value = entry.severityRank.toDouble()
            if (value < 1.0 || value > 5.0) {
                problems += "severityRank out of range for " + entry.id + ": " + value
            }
        }
        for (category in DeepCliDiagnosticCategory.entries) {
            if (entries.none { it.category == category }) {
                problems += "Empty category: " + category.label
            }
        }
        return problems
    }

    /** Markdown table of every entry, one row per entry. */
    public fun renderMarkdown(): String {
        val lines = mutableListOf<String>()
        lines += "| Id | Title | Category | SeverityRank | Tags |"
        lines += "| --- | --- | --- | --- | --- |"
        for (entry in entries) {
            lines += "| " + entry.id + " | " + escapeCell(entry.title) + " | " +
                entry.category.label + " | " + entry.severityRank + " | " +
                entry.tags.joinToString(", ") + " |"
        }
        return lines.joinToString("\n")
    }

    /** Plain text listing grouped by category, for terminal output. */
    public fun renderPlain(): String {
        val lines = mutableListOf<String>()
        for (category in DeepCliDiagnosticCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.autoFixable) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
