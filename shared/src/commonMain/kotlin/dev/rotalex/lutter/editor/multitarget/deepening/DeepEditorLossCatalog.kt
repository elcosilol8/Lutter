package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Fidelity loss presentation catalog for the editor.
 *
 * Declared losses are grouped, ranked and explained with workaround availability so the
 * loss report panel can sort by severity and filter by target without ad hoc strings.
 *
 * Category of a fidelity loss.
 */
public enum class DeepEditorLossCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Layout constraints approximated on a target. */
    LAYOUT("Layout"),

    /** Gestures and input behavior differences. */
    INTERACTION("Interaction"),

    /** Image, video and canvas rendering differences. */
    MEDIA("Media"),

    /** Routing and transition differences. */
    NAVIGATION("Navigation"),

    /** Text measurement and rendering differences. */
    TEXT("Text"),

    /** Platform service and capability gaps. */
    PLATFORM("Platform"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One declared fidelity loss kind.
 */
public data class DeepEditorLossEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepEditorLossCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Severity from 1 cosmetic to 5 blocking. */
    val severityRank: Int,
    /** True when a documented workaround exists. */
    val hasWorkaround: Boolean,
    /** Target most affected, or all. */
    val target: String,
    /** How the panel should present the loss. */
    val presentationHint: String,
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
 * Aggregate statistics over loss kinds.
 */
public data class DeepEditorLossStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepEditorLossCategory, Int>,
    /** Sum of severityRank over every entry. */
    val numericTotal: Double,
    /** Average of severityRank. */
    val numericAverage: Double,
    /** Smallest severityRank value. */
    val numericMin: Double,
    /** Largest severityRank value. */
    val numericMax: Double,
    /** Entries where hasWorkaround is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of loss kinds with severity and workaround metadata.
 */
public object DeepEditorLossCatalog {
    /** Every fidelity loss entry, in catalog order. */
    public val entries: List<DeepEditorLossEntry> =
        listOf(
            DeepEditorLossEntry(
                id = "grid-approximation",
                title = "Grid Approximation",
                category = DeepEditorLossCategory.LAYOUT,
                summary = "Grid tracks are approximated with flex rows and may wrap differently.",
                tags = listOf("grid", "flex", "wrap"),
                severityRank = 3,
                hasWorkaround = true,
                target = "html-css",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "sticky-header-offset",
                title = "Sticky Header Offset",
                category = DeepEditorLossCategory.LAYOUT,
                summary = "Sticky headers offset by the safe area on some platforms.",
                tags = listOf("sticky", "header", "safe-area"),
                severityRank = 2,
                hasWorkaround = true,
                target = "swiftui",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "aspect-ratio-clamp",
                title = "Aspect Ratio Clamp",
                category = DeepEditorLossCategory.LAYOUT,
                summary = "Extreme aspect ratios clamp to the target supported range.",
                tags = listOf("aspect", "ratio", "clamp"),
                severityRank = 2,
                hasWorkaround = false,
                target = "android-xml",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "baseline-alignment",
                title = "Baseline Alignment",
                category = DeepEditorLossCategory.LAYOUT,
                summary = "Baseline alignment falls back to center alignment on this target.",
                tags = listOf("baseline", "alignment", "text"),
                severityRank = 2,
                hasWorkaround = true,
                target = "flutter",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "wrap-spacing",
                title = "Wrap Spacing Difference",
                category = DeepEditorLossCategory.LAYOUT,
                summary = "Wrapped rows use uniform spacing instead of per row gaps.",
                tags = listOf("wrap", "spacing", "rows"),
                severityRank = 1,
                hasWorkaround = true,
                target = "react-native",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "hover-state",
                title = "Hover State Dropped",
                category = DeepEditorLossCategory.INTERACTION,
                summary = "Hover states have no equivalent on touch first targets.",
                tags = listOf("hover", "touch", "pointer"),
                severityRank = 2,
                hasWorkaround = true,
                target = "flutter",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "drag-threshold",
                title = "Drag Threshold Difference",
                category = DeepEditorLossCategory.INTERACTION,
                summary = "Drag recognition starts after a different movement threshold.",
                tags = listOf("drag", "gesture", "threshold"),
                severityRank = 2,
                hasWorkaround = false,
                target = "react-native",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "pinch-zoom",
                title = "Pinch Zoom Approximated",
                category = DeepEditorLossCategory.INTERACTION,
                summary = "Pinch zoom scales content without focal point tracking.",
                tags = listOf("pinch", "zoom", "gesture"),
                severityRank = 3,
                hasWorkaround = true,
                target = "html-css",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "keyboard-shortcut",
                title = "Keyboard Shortcut Missing",
                category = DeepEditorLossCategory.INTERACTION,
                summary = "Keyboard shortcuts are unavailable on this target surface.",
                tags = listOf("keyboard", "shortcut", "input"),
                severityRank = 2,
                hasWorkaround = true,
                target = "android-xml",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "swipe-to-dismiss",
                title = "Swipe To Dismiss Missing",
                category = DeepEditorLossCategory.INTERACTION,
                summary = "Swipe to dismiss falls back to an explicit close button.",
                tags = listOf("swipe", "dismiss", "gesture"),
                severityRank = 3,
                hasWorkaround = true,
                target = "swiftui",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "long-press-menu",
                title = "Long Press Menu Simplified",
                category = DeepEditorLossCategory.INTERACTION,
                summary = "Long press menus lose nested actions on this target.",
                tags = listOf("long-press", "menu", "actions"),
                severityRank = 2,
                hasWorkaround = true,
                target = "compose-mp",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "blur-backdrop",
                title = "Backdrop Blur Dropped",
                category = DeepEditorLossCategory.MEDIA,
                summary = "Backdrop blur renders as a translucent solid on this target.",
                tags = listOf("blur", "backdrop", "effect"),
                severityRank = 2,
                hasWorkaround = true,
                target = "android-xml",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "shadow-spread",
                title = "Shadow Spread Ignored",
                category = DeepEditorLossCategory.MEDIA,
                summary = "Shadow spread is ignored; only offset and blur are honored.",
                tags = listOf("shadow", "spread", "effect"),
                severityRank = 1,
                hasWorkaround = false,
                target = "flutter",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "video-autoplay",
                title = "Video Autoplay Blocked",
                category = DeepEditorLossCategory.MEDIA,
                summary = "Autoplay requires user interaction on this platform.",
                tags = listOf("video", "autoplay", "media"),
                severityRank = 3,
                hasWorkaround = true,
                target = "react-web",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "image-filter",
                title = "Image Filter Approximated",
                category = DeepEditorLossCategory.MEDIA,
                summary = "Image filters map to the closest built in effect preset.",
                tags = listOf("image", "filter", "effect"),
                severityRank = 2,
                hasWorkaround = true,
                target = "swiftui",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "canvas-blend-mode",
                title = "Blend Mode Unsupported",
                category = DeepEditorLossCategory.MEDIA,
                summary = "Canvas blend modes fall back to normal compositing.",
                tags = listOf("canvas", "blend", "compositing"),
                severityRank = 3,
                hasWorkaround = false,
                target = "react-native",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "shared-element-transition",
                title = "Shared Element Transition",
                category = DeepEditorLossCategory.NAVIGATION,
                summary = "Shared element transitions become cross fades on this target.",
                tags = listOf("transition", "shared", "animation"),
                severityRank = 3,
                hasWorkaround = true,
                target = "html-css",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "modal-sheet-detents",
                title = "Modal Sheet Detents",
                category = DeepEditorLossCategory.NAVIGATION,
                summary = "Modal sheets support fewer detent heights on this target.",
                tags = listOf("modal", "sheet", "detents"),
                severityRank = 2,
                hasWorkaround = true,
                target = "compose-mp",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "deep-link-params",
                title = "Deep Link Parameters",
                category = DeepEditorLossCategory.NAVIGATION,
                summary = "Deep link parameters are limited to string values here.",
                tags = listOf("deep-link", "route", "params"),
                severityRank = 2,
                hasWorkaround = true,
                target = "flutter",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "back-gesture",
                title = "Back Gesture Difference",
                category = DeepEditorLossCategory.NAVIGATION,
                summary = "System back gesture behavior differs from the designed flow.",
                tags = listOf("back", "gesture", "navigation"),
                severityRank = 2,
                hasWorkaround = false,
                target = "react-web",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "tab-badge-count",
                title = "Tab Badge Count Cap",
                category = DeepEditorLossCategory.NAVIGATION,
                summary = "Tab badge counts cap at ninety nine on this platform.",
                tags = listOf("tab", "badge", "count"),
                severityRank = 1,
                hasWorkaround = true,
                target = "swiftui",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "text-truncation",
                title = "Text Truncation Difference",
                category = DeepEditorLossCategory.TEXT,
                summary = "Ellipsis truncation measures differently and may cut earlier.",
                tags = listOf("text", "truncation", "ellipsis"),
                severityRank = 2,
                hasWorkaround = true,
                target = "android-xml",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "line-height-rounding",
                title = "Line Height Rounding",
                category = DeepEditorLossCategory.TEXT,
                summary = "Line heights round to whole pixels and shift baselines.",
                tags = listOf("text", "line-height", "rounding"),
                severityRank = 1,
                hasWorkaround = false,
                target = "html-css",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "hyphenation",
                title = "Hyphenation Unavailable",
                category = DeepEditorLossCategory.TEXT,
                summary = "Automatic hyphenation is unavailable for this language here.",
                tags = listOf("text", "hyphenation", "language"),
                severityRank = 2,
                hasWorkaround = true,
                target = "react-native",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "text-selection",
                title = "Text Selection Limited",
                category = DeepEditorLossCategory.TEXT,
                summary = "Text selection handles differ and copy actions are reduced.",
                tags = listOf("text", "selection", "copy"),
                severityRank = 2,
                hasWorkaround = true,
                target = "compose-mp",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "haptics",
                title = "Haptics Unavailable",
                category = DeepEditorLossCategory.PLATFORM,
                summary = "Haptic feedback patterns have no equivalent on this target.",
                tags = listOf("haptics", "feedback", "platform"),
                severityRank = 1,
                hasWorkaround = true,
                target = "html-css",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "biometric-prompt",
                title = "Biometric Prompt Fallback",
                category = DeepEditorLossCategory.PLATFORM,
                summary = "Biometric prompts fall back to device credential entry.",
                tags = listOf("biometric", "auth", "platform"),
                severityRank = 3,
                hasWorkaround = true,
                target = "react-web",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "file-picker",
                title = "File Picker Simplified",
                category = DeepEditorLossCategory.PLATFORM,
                summary = "File picking loses multi select and type filtering here.",
                tags = listOf("file", "picker", "platform"),
                severityRank = 3,
                hasWorkaround = true,
                target = "swiftui",
                presentationHint = "badge",
            ),
            DeepEditorLossEntry(
                id = "share-sheet",
                title = "Share Sheet Reduced",
                category = DeepEditorLossCategory.PLATFORM,
                summary = "Share sheet targets are limited by the platform here.",
                tags = listOf("share", "sheet", "platform"),
                severityRank = 2,
                hasWorkaround = false,
                target = "flutter",
                presentationHint = "inline",
            ),
            DeepEditorLossEntry(
                id = "background-refresh",
                title = "Background Refresh Limited",
                category = DeepEditorLossCategory.PLATFORM,
                summary = "Background refresh intervals are system controlled here.",
                tags = listOf("background", "refresh", "platform"),
                severityRank = 3,
                hasWorkaround = false,
                target = "android-xml",
                presentationHint = "badge",
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepEditorLossEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepEditorLossEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown fidelity loss id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepEditorLossEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepEditorLossCategory): List<DeepEditorLossEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepEditorLossCategory, Int> =
        DeepEditorLossCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepEditorLossEntry> = entries.filter { it.hasTag(tag) }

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
    ): List<DeepEditorLossEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepEditorLossEntry, Int>>()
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
            .sortedWith(compareByDescending<Pair<DeepEditorLossEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepEditorLossEntry> {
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
            }.sortedWith(compareBy<Pair<DeepEditorLossEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepEditorLossEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by severityRank; descending by default. */
    public fun sortedBySeverityRank(descending: Boolean = true): List<DeepEditorLossEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepEditorLossEntry> { it.severityRank }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepEditorLossEntry> { it.severityRank }.thenBy { it.title })
        }

    /** Highest severityRank entries, at most limit of them. */
    public fun topBySeverityRank(limit: Int): List<DeepEditorLossEntry> =
        if (limit <= 0) emptyList() else sortedBySeverityRank().take(limit)

    /** Entries where hasWorkaround is true. */
    public fun lossesWithWorkaround(): List<DeepEditorLossEntry> = entries.filter { it.hasWorkaround }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepEditorLossEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepEditorLossEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepEditorLossEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepEditorLossStats {
        val values = entries.map { it.severityRank.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepEditorLossStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.hasWorkaround },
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
        for (category in DeepEditorLossCategory.entries) {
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
        for (category in DeepEditorLossCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.hasWorkaround) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
