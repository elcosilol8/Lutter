package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Keyboard shortcut catalog for the multi-target editor.
 *
 * Shortcuts are declared with scope and priority so conflict checks, help surfaces and
 * customization share one source instead of scattered key handlers.
 *
 * Category of a keyboard shortcut.
 */
public enum class DeepEditorShortcutCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Moving between screens, targets and panels. */
    NAVIGATION("Navigation"),

    /** Undo, redo and clipboard style operations. */
    EDITING("Editing"),

    /** Preview zoom, device and refresh controls. */
    PREVIEW("Preview"),

    /** Generation and export triggers. */
    EXPORT("Export"),

    /** Find and command palette entry points. */
    SEARCH("Search"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One keyboard shortcut definition.
 */
public data class DeepEditorShortcutEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepEditorShortcutCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Key chord in portable notation. */
    val chord: String,
    /** Conflict priority from 1 low to 5 high. */
    val priority: Int,
    /** True when users may rebind the shortcut. */
    val customizable: Boolean,
    /** Surface where the shortcut is active. */
    val scope: String,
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
 * Aggregate statistics over shortcut definitions.
 */
public data class DeepEditorShortcutStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepEditorShortcutCategory, Int>,
    /** Sum of priority over every entry. */
    val numericTotal: Double,
    /** Average of priority. */
    val numericAverage: Double,
    /** Smallest priority value. */
    val numericMin: Double,
    /** Largest priority value. */
    val numericMax: Double,
    /** Entries where customizable is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of editor shortcuts grouped by scope area.
 */
public object DeepEditorShortcutCatalog {
    /** Every keyboard shortcut entry, in catalog order. */
    public val entries: List<DeepEditorShortcutEntry> =
        listOf(
            DeepEditorShortcutEntry(
                id = "next-target",
                title = "Next Target",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Switch preview to the next available generation target.",
                tags = listOf("target", "next", "switch"),
                chord = "Ctrl+Tab",
                priority = 5,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "previous-target",
                title = "Previous Target",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Switch preview to the previous available generation target.",
                tags = listOf("target", "previous", "switch"),
                chord = "Ctrl+Shift+Tab",
                priority = 5,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "toggle-target-switcher",
                title = "Toggle Target Switcher",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Open or close the target switcher overlay panel.",
                tags = listOf("target", "switcher", "overlay"),
                chord = "Ctrl+T",
                priority = 4,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "next-screen-tab",
                title = "Next Screen Tab",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Move to the next open screen tab in the editor.",
                tags = listOf("screen", "tab", "next"),
                chord = "Alt+Right",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "previous-screen-tab",
                title = "Previous Screen Tab",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Move to the previous open screen tab in the editor.",
                tags = listOf("screen", "tab", "previous"),
                chord = "Alt+Left",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "focus-outline",
                title = "Focus Outline Panel",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Move keyboard focus to the document outline panel.",
                tags = listOf("focus", "outline", "panel"),
                chord = "Ctrl+1",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "focus-preview",
                title = "Focus Preview Panel",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Move keyboard focus to the preview panel surface.",
                tags = listOf("focus", "preview", "panel"),
                chord = "Ctrl+2",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "focus-history",
                title = "Focus History Panel",
                category = DeepEditorShortcutCategory.NAVIGATION,
                summary = "Move keyboard focus to the history panel timeline.",
                tags = listOf("focus", "history", "panel"),
                chord = "Ctrl+3",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "undo",
                title = "Undo",
                category = DeepEditorShortcutCategory.EDITING,
                summary = "Undo the last document edit in the current session.",
                tags = listOf("undo", "history", "edit"),
                chord = "Ctrl+Z",
                priority = 5,
                customizable = false,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "redo",
                title = "Redo",
                category = DeepEditorShortcutCategory.EDITING,
                summary = "Redo the last undone document edit in the session.",
                tags = listOf("redo", "history", "edit"),
                chord = "Ctrl+Shift+Z",
                priority = 5,
                customizable = false,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "copy-selection",
                title = "Copy Selection",
                category = DeepEditorShortcutCategory.EDITING,
                summary = "Copy the current selection to the editor clipboard.",
                tags = listOf("copy", "clipboard", "selection"),
                chord = "Ctrl+C",
                priority = 4,
                customizable = false,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "paste-selection",
                title = "Paste Selection",
                category = DeepEditorShortcutCategory.EDITING,
                summary = "Paste clipboard content into the current document.",
                tags = listOf("paste", "clipboard", "selection"),
                chord = "Ctrl+V",
                priority = 4,
                customizable = false,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "duplicate-selection",
                title = "Duplicate Selection",
                category = DeepEditorShortcutCategory.EDITING,
                summary = "Duplicate the selected nodes beside the originals.",
                tags = listOf("duplicate", "copy", "selection"),
                chord = "Ctrl+D",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "save-document",
                title = "Save Document",
                category = DeepEditorShortcutCategory.EDITING,
                summary = "Save the current document to its project file.",
                tags = listOf("save", "document", "file"),
                chord = "Ctrl+S",
                priority = 5,
                customizable = false,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "zoom-in",
                title = "Preview Zoom In",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Increase preview zoom by one step toward detail.",
                tags = listOf("zoom", "in", "preview"),
                chord = "Ctrl+Plus",
                priority = 3,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "zoom-out",
                title = "Preview Zoom Out",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Decrease preview zoom by one step toward overview.",
                tags = listOf("zoom", "out", "preview"),
                chord = "Ctrl+Minus",
                priority = 3,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "zoom-fit",
                title = "Preview Zoom Fit",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Fit the whole preview device inside the panel.",
                tags = listOf("zoom", "fit", "preview"),
                chord = "Ctrl+0",
                priority = 3,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "toggle-grid",
                title = "Toggle Preview Grid",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Show or hide the alignment grid over the preview.",
                tags = listOf("grid", "toggle", "preview"),
                chord = "Ctrl+G",
                priority = 2,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "rotate-device",
                title = "Rotate Preview Device",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Rotate the preview device between orientations.",
                tags = listOf("rotate", "device", "preview"),
                chord = "Ctrl+R",
                priority = 3,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "refresh-preview",
                title = "Refresh Preview",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Force the preview to re-render the current document.",
                tags = listOf("refresh", "render", "preview"),
                chord = "F5",
                priority = 3,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "toggle-loss-badges",
                title = "Toggle Loss Badges",
                category = DeepEditorShortcutCategory.PREVIEW,
                summary = "Show or hide fidelity loss badges on the preview.",
                tags = listOf("loss", "badges", "preview"),
                chord = "Ctrl+L",
                priority = 2,
                customizable = true,
                scope = "preview",
            ),
            DeepEditorShortcutEntry(
                id = "export-current-target",
                title = "Export Current Target",
                category = DeepEditorShortcutCategory.EXPORT,
                summary = "Export generated code for the active target only.",
                tags = listOf("export", "target", "generate"),
                chord = "Ctrl+E",
                priority = 4,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "export-all-targets",
                title = "Export All Targets",
                category = DeepEditorShortcutCategory.EXPORT,
                summary = "Open the export wizard for every configured target.",
                tags = listOf("export", "all", "wizard"),
                chord = "Ctrl+Shift+E",
                priority = 4,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "validate-document",
                title = "Validate Document",
                category = DeepEditorShortcutCategory.EXPORT,
                summary = "Run document validation and show grouped diagnostics.",
                tags = listOf("validate", "diagnostics", "check"),
                chord = "Ctrl+Shift+V",
                priority = 4,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "open-loss-report",
                title = "Open Loss Report",
                category = DeepEditorShortcutCategory.EXPORT,
                summary = "Open the fidelity loss report for the active target.",
                tags = listOf("loss", "report", "export"),
                chord = "Ctrl+Shift+L",
                priority = 3,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "command-palette",
                title = "Command Palette",
                category = DeepEditorShortcutCategory.SEARCH,
                summary = "Open the command palette to run any editor command.",
                tags = listOf("palette", "command", "search"),
                chord = "Ctrl+K",
                priority = 5,
                customizable = true,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "find-in-document",
                title = "Find In Document",
                category = DeepEditorShortcutCategory.SEARCH,
                summary = "Search node text and names across the document.",
                tags = listOf("find", "search", "document"),
                chord = "Ctrl+F",
                priority = 4,
                customizable = false,
                scope = "editor",
            ),
            DeepEditorShortcutEntry(
                id = "find-next",
                title = "Find Next",
                category = DeepEditorShortcutCategory.SEARCH,
                summary = "Jump to the next search match in the document.",
                tags = listOf("find", "next", "search"),
                chord = "Enter",
                priority = 2,
                customizable = false,
                scope = "search",
            ),
            DeepEditorShortcutEntry(
                id = "find-previous",
                title = "Find Previous",
                category = DeepEditorShortcutCategory.SEARCH,
                summary = "Jump to the previous search match in the document.",
                tags = listOf("find", "previous", "search"),
                chord = "Shift+Enter",
                priority = 2,
                customizable = false,
                scope = "search",
            ),
            DeepEditorShortcutEntry(
                id = "close-overlay",
                title = "Close Overlay",
                category = DeepEditorShortcutCategory.SEARCH,
                summary = "Close the topmost overlay, palette or dialog surface.",
                tags = listOf("close", "overlay", "escape"),
                chord = "Escape",
                priority = 5,
                customizable = false,
                scope = "editor",
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepEditorShortcutEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepEditorShortcutEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown keyboard shortcut id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepEditorShortcutEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepEditorShortcutCategory): List<DeepEditorShortcutEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepEditorShortcutCategory, Int> =
        DeepEditorShortcutCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepEditorShortcutEntry> = entries.filter { it.hasTag(tag) }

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
    ): List<DeepEditorShortcutEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepEditorShortcutEntry, Int>>()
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
            .sortedWith(compareByDescending<Pair<DeepEditorShortcutEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepEditorShortcutEntry> {
        val needle = text.trim().lowercase()
        if (needle.isEmpty() || limit <= 0) return emptyList()
        return entries
            .map { entry ->
                val distance =
                    minOf(
                        DeepEditorText.levenshtein(needle, entry.id),
                        DeepEditorText.levenshtein(needle, entry.title.lowercase()),
                    )
                entry to distance
            }.sortedWith(compareBy<Pair<DeepEditorShortcutEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepEditorShortcutEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by priority; descending by default. */
    public fun sortedByPriority(descending: Boolean = true): List<DeepEditorShortcutEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepEditorShortcutEntry> { it.priority }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepEditorShortcutEntry> { it.priority }.thenBy { it.title })
        }

    /** Highest priority entries, at most limit of them. */
    public fun topByPriority(limit: Int): List<DeepEditorShortcutEntry> =
        if (limit <= 0) emptyList() else sortedByPriority().take(limit)

    /** Entries where customizable is true. */
    public fun customizableShortcuts(): List<DeepEditorShortcutEntry> = entries.filter { it.customizable }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepEditorShortcutEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepEditorShortcutEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepEditorShortcutEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepEditorShortcutStats {
        val values = entries.map { it.priority.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepEditorShortcutStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.customizable },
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
     * summary length and the declared priority range.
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
            val value = entry.priority.toDouble()
            if (value < 1.0 || value > 5.0) {
                problems += "priority out of range for " + entry.id + ": " + value
            }
        }
        for (category in DeepEditorShortcutCategory.entries) {
            if (entries.none { it.category == category }) {
                problems += "Empty category: " + category.label
            }
        }
        return problems
    }

    /** Markdown table of every entry, one row per entry. */
    public fun renderMarkdown(): String {
        val lines = mutableListOf<String>()
        lines += "| Id | Title | Category | Priority | Tags |"
        lines += "| --- | --- | --- | --- | --- |"
        for (entry in entries) {
            lines += "| " + entry.id + " | " + escapeCell(entry.title) + " | " +
                entry.category.label + " | " + entry.priority + " | " +
                entry.tags.joinToString(", ") + " |"
        }
        return lines.joinToString("\n")
    }

    /** Plain text listing grouped by category, for terminal output. */
    public fun renderPlain(): String {
        val lines = mutableListOf<String>()
        for (category in DeepEditorShortcutCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.customizable) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
