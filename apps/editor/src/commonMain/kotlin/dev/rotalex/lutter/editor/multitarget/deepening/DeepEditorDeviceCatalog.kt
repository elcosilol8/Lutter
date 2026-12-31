package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Preview device catalog for multi-target editor panes.
 *
 * Device sizes drive preview pane layout, breakpoint checks and fit calculations. Sizes
 * are logical pixels with density and touch capability declared per device class.
 *
 * Category of a preview device.
 */
public enum class DeepEditorDeviceCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Handheld phone sizes. */
    PHONE("Phone"),

    /** Tablet and foldable sizes. */
    TABLET("Tablet"),

    /** Desktop and laptop window sizes. */
    DESKTOP("Desktop"),

    /** Wearable watch sizes. */
    WATCH("Watch"),

    /** Television and large display sizes. */
    TV("TV"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One preview device size.
 */
public data class DeepEditorDeviceEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepEditorDeviceCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Logical width in pixels. */
    val widthPx: Int,
    /** Logical height in pixels. */
    val heightPx: Int,
    /** True when the device is touch first. */
    val touch: Boolean,
    /** Pixel density factor. */
    val density: Double,
    /** Primary platform label. */
    val platform: String,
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
 * Aggregate statistics over preview devices.
 */
public data class DeepEditorDeviceStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepEditorDeviceCategory, Int>,
    /** Sum of widthPx over every entry. */
    val numericTotal: Double,
    /** Average of widthPx. */
    val numericAverage: Double,
    /** Smallest widthPx value. */
    val numericMin: Double,
    /** Largest widthPx value. */
    val numericMax: Double,
    /** Entries where touch is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of preview device sizes by form factor.
 */
public object DeepEditorDeviceCatalog {
    /** Every preview device entry, in catalog order. */
    public val entries: List<DeepEditorDeviceEntry> =
        listOf(
            DeepEditorDeviceEntry(
                id = "phone-compact",
                title = "Phone Compact",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Small phone viewport for dense layout checks.",
                tags = listOf("phone", "small", "compact"),
                widthPx = 320,
                heightPx = 640,
                touch = true,
                density = 2.0,
                platform = "Android",
            ),
            DeepEditorDeviceEntry(
                id = "phone-standard",
                title = "Phone Standard",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Common phone viewport used as the default preview size.",
                tags = listOf("phone", "standard", "default"),
                widthPx = 390,
                heightPx = 844,
                touch = true,
                density = 3.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "phone-large",
                title = "Phone Large",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Large phone viewport with generous vertical space.",
                tags = listOf("phone", "large", "tall"),
                widthPx = 430,
                heightPx = 932,
                touch = true,
                density = 3.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "phone-android-standard",
                title = "Phone Android Standard",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Typical Android phone viewport at medium density.",
                tags = listOf("phone", "android", "standard"),
                widthPx = 412,
                heightPx = 915,
                touch = true,
                density = 2.6,
                platform = "Android",
            ),
            DeepEditorDeviceEntry(
                id = "phone-fold-closed",
                title = "Foldable Closed",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Foldable phone cover screen in its closed state.",
                tags = listOf("phone", "foldable", "closed"),
                widthPx = 344,
                heightPx = 882,
                touch = true,
                density = 2.6,
                platform = "Android",
            ),
            DeepEditorDeviceEntry(
                id = "phone-landscape",
                title = "Phone Landscape",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Phone rotated to landscape for media layouts.",
                tags = listOf("phone", "landscape", "media"),
                widthPx = 844,
                heightPx = 390,
                touch = true,
                density = 3.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "tablet-small",
                title = "Tablet Small",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Small tablet portrait viewport for split layouts.",
                tags = listOf("tablet", "small", "portrait"),
                widthPx = 768,
                heightPx = 1024,
                touch = true,
                density = 2.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "tablet-standard",
                title = "Tablet Standard",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Standard tablet portrait viewport with sidebar room.",
                tags = listOf("tablet", "standard", "sidebar"),
                widthPx = 820,
                heightPx = 1180,
                touch = true,
                density = 2.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "tablet-large",
                title = "Tablet Large",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Large tablet viewport approaching laptop density.",
                tags = listOf("tablet", "large", "pro"),
                widthPx = 1024,
                heightPx = 1366,
                touch = true,
                density = 2.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "tablet-android",
                title = "Tablet Android",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Android tablet viewport with navigation rail space.",
                tags = listOf("tablet", "android", "rail"),
                widthPx = 800,
                heightPx = 1280,
                touch = true,
                density = 2.0,
                platform = "Android",
            ),
            DeepEditorDeviceEntry(
                id = "fold-open",
                title = "Foldable Open",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Foldable device opened to its inner display size.",
                tags = listOf("foldable", "open", "inner"),
                widthPx = 884,
                heightPx = 1104,
                touch = true,
                density = 2.6,
                platform = "Android",
            ),
            DeepEditorDeviceEntry(
                id = "tablet-landscape",
                title = "Tablet Landscape",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Tablet landscape viewport for two pane layouts.",
                tags = listOf("tablet", "landscape", "panes"),
                widthPx = 1180,
                heightPx = 820,
                touch = true,
                density = 2.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "desktop-small",
                title = "Desktop Small",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "Small laptop window for constrained desktop layouts.",
                tags = listOf("desktop", "laptop", "small"),
                widthPx = 1280,
                heightPx = 800,
                touch = false,
                density = 1.0,
                platform = "Web",
            ),
            DeepEditorDeviceEntry(
                id = "desktop-standard",
                title = "Desktop Standard",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "Standard desktop window used for web previews.",
                tags = listOf("desktop", "standard", "web"),
                widthPx = 1440,
                heightPx = 900,
                touch = false,
                density = 1.0,
                platform = "Web",
            ),
            DeepEditorDeviceEntry(
                id = "desktop-large",
                title = "Desktop Large",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "Large desktop monitor viewport for dense dashboards.",
                tags = listOf("desktop", "large", "monitor"),
                widthPx = 1920,
                heightPx = 1080,
                touch = false,
                density = 1.0,
                platform = "Web",
            ),
            DeepEditorDeviceEntry(
                id = "desktop-ultrawide",
                title = "Desktop Ultrawide",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "Ultrawide monitor viewport for wide table layouts.",
                tags = listOf("desktop", "ultrawide", "wide"),
                widthPx = 2560,
                heightPx = 1080,
                touch = false,
                density = 1.0,
                platform = "Web",
            ),
            DeepEditorDeviceEntry(
                id = "desktop-retina",
                title = "Desktop Retina",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "High density laptop viewport with logical scaling.",
                tags = listOf("desktop", "retina", "laptop"),
                widthPx = 1512,
                heightPx = 982,
                touch = false,
                density = 2.0,
                platform = "macOS",
            ),
            DeepEditorDeviceEntry(
                id = "browser-embedded",
                title = "Browser Embedded",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "Embedded web view inside a desktop application shell.",
                tags = listOf("browser", "embedded", "webview"),
                widthPx = 1024,
                heightPx = 768,
                touch = false,
                density = 1.0,
                platform = "Web",
            ),
            DeepEditorDeviceEntry(
                id = "watch-small",
                title = "Watch Small",
                category = DeepEditorDeviceCategory.WATCH,
                summary = "Small watch face for glanceable layouts.",
                tags = listOf("watch", "small", "glance"),
                widthPx = 162,
                heightPx = 197,
                touch = true,
                density = 2.0,
                platform = "watchOS",
            ),
            DeepEditorDeviceEntry(
                id = "watch-standard",
                title = "Watch Standard",
                category = DeepEditorDeviceCategory.WATCH,
                summary = "Standard watch face with complication corners.",
                tags = listOf("watch", "standard", "face"),
                widthPx = 184,
                heightPx = 224,
                touch = true,
                density = 2.0,
                platform = "watchOS",
            ),
            DeepEditorDeviceEntry(
                id = "watch-large",
                title = "Watch Large",
                category = DeepEditorDeviceCategory.WATCH,
                summary = "Large watch face with extra vertical room.",
                tags = listOf("watch", "large", "face"),
                widthPx = 205,
                heightPx = 251,
                touch = true,
                density = 2.0,
                platform = "watchOS",
            ),
            DeepEditorDeviceEntry(
                id = "watch-round",
                title = "Watch Round",
                category = DeepEditorDeviceCategory.WATCH,
                summary = "Round watch display with safe area insets.",
                tags = listOf("watch", "round", "android"),
                widthPx = 192,
                heightPx = 192,
                touch = true,
                density = 2.0,
                platform = "Wear OS",
            ),
            DeepEditorDeviceEntry(
                id = "tv-hd",
                title = "TV HD",
                category = DeepEditorDeviceCategory.TV,
                summary = "HD television viewport with focus based navigation.",
                tags = listOf("tv", "hd", "focus"),
                widthPx = 1280,
                heightPx = 720,
                touch = false,
                density = 1.0,
                platform = "TV",
            ),
            DeepEditorDeviceEntry(
                id = "tv-full-hd",
                title = "TV Full HD",
                category = DeepEditorDeviceCategory.TV,
                summary = "Full HD television viewport for living room layouts.",
                tags = listOf("tv", "full-hd", "focus"),
                widthPx = 1920,
                heightPx = 1080,
                touch = false,
                density = 1.0,
                platform = "TV",
            ),
            DeepEditorDeviceEntry(
                id = "tv-4k",
                title = "TV 4K",
                category = DeepEditorDeviceCategory.TV,
                summary = "4K television viewport scaled for ten foot viewing.",
                tags = listOf("tv", "4k", "large"),
                widthPx = 3840,
                heightPx = 2160,
                touch = false,
                density = 2.0,
                platform = "TV",
            ),
            DeepEditorDeviceEntry(
                id = "kiosk-portrait",
                title = "Kiosk Portrait",
                category = DeepEditorDeviceCategory.TV,
                summary = "Portrait kiosk display for public installations.",
                tags = listOf("kiosk", "portrait", "public"),
                widthPx = 1080,
                heightPx = 1920,
                touch = true,
                density = 1.0,
                platform = "Kiosk",
            ),
            DeepEditorDeviceEntry(
                id = "car-display",
                title = "Car Display",
                category = DeepEditorDeviceCategory.TV,
                summary = "Automotive center display with large touch targets.",
                tags = listOf("car", "automotive", "display"),
                widthPx = 1280,
                heightPx = 720,
                touch = true,
                density = 1.5,
                platform = "Automotive",
            ),
            DeepEditorDeviceEntry(
                id = "phone-accessibility-zoom",
                title = "Phone Accessibility Zoom",
                category = DeepEditorDeviceCategory.PHONE,
                summary = "Phone viewport with large text accessibility scaling.",
                tags = listOf("phone", "accessibility", "zoom"),
                widthPx = 390,
                heightPx = 844,
                touch = true,
                density = 3.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "tablet-split-half",
                title = "Tablet Split Half",
                category = DeepEditorDeviceCategory.TABLET,
                summary = "Half of a tablet screen in split view multitasking.",
                tags = listOf("tablet", "split", "half"),
                widthPx = 507,
                heightPx = 1180,
                touch = true,
                density = 2.0,
                platform = "iOS",
            ),
            DeepEditorDeviceEntry(
                id = "desktop-narrow-window",
                title = "Desktop Narrow Window",
                category = DeepEditorDeviceCategory.DESKTOP,
                summary = "Narrow desktop window beside other applications.",
                tags = listOf("desktop", "narrow", "window"),
                widthPx = 800,
                heightPx = 900,
                touch = false,
                density = 1.0,
                platform = "Web",
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepEditorDeviceEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepEditorDeviceEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown preview device id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepEditorDeviceEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepEditorDeviceCategory): List<DeepEditorDeviceEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepEditorDeviceCategory, Int> =
        DeepEditorDeviceCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepEditorDeviceEntry> = entries.filter { it.hasTag(tag) }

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
    ): List<DeepEditorDeviceEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepEditorDeviceEntry, Int>>()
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
            .sortedWith(compareByDescending<Pair<DeepEditorDeviceEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepEditorDeviceEntry> {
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
            }.sortedWith(compareBy<Pair<DeepEditorDeviceEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepEditorDeviceEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by widthPx; descending by default. */
    public fun sortedByWidthPx(descending: Boolean = true): List<DeepEditorDeviceEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepEditorDeviceEntry> { it.widthPx }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepEditorDeviceEntry> { it.widthPx }.thenBy { it.title })
        }

    /** Highest widthPx entries, at most limit of them. */
    public fun topByWidthPx(limit: Int): List<DeepEditorDeviceEntry> =
        if (limit <= 0) emptyList() else sortedByWidthPx().take(limit)

    /** Entries where touch is true. */
    public fun touchDevices(): List<DeepEditorDeviceEntry> = entries.filter { it.touch }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepEditorDeviceEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepEditorDeviceEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepEditorDeviceEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepEditorDeviceStats {
        val values = entries.map { it.widthPx.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepEditorDeviceStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.touch },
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
     * summary length and the declared widthPx range.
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
            val value = entry.widthPx.toDouble()
            if (value < 100.0 || value > 4000.0) {
                problems += "widthPx out of range for " + entry.id + ": " + value
            }
        }
        for (category in DeepEditorDeviceCategory.entries) {
            if (entries.none { it.category == category }) {
                problems += "Empty category: " + category.label
            }
        }
        return problems
    }

    /** Markdown table of every entry, one row per entry. */
    public fun renderMarkdown(): String {
        val lines = mutableListOf<String>()
        lines += "| Id | Title | Category | WidthPx | Tags |"
        lines += "| --- | --- | --- | --- | --- |"
        for (entry in entries) {
            lines += "| " + entry.id + " | " + escapeCell(entry.title) + " | " +
                entry.category.label + " | " + entry.widthPx + " | " +
                entry.tags.joinToString(", ") + " |"
        }
        return lines.joinToString("\n")
    }

    /** Plain text listing grouped by category, for terminal output. */
    public fun renderPlain(): String {
        val lines = mutableListOf<String>()
        for (category in DeepEditorDeviceCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.touch) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
