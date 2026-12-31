package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Project scaffolding templates for the multi-target CLI.
 *
 * The init command plans a project from one of these templates: target, expected file
 * count, difficulty and whether tests are included. Plans stay pure data until the caller
 * writes files.
 *
 * Category of a scaffold template.
 */
public enum class DeepCliScaffoldCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Phone and tablet application templates. */
    MOBILE("Mobile"),

    /** Browser application and site templates. */
    WEB("Web"),

    /** Desktop application templates. */
    DESKTOP("Desktop"),

    /** Reusable component library templates. */
    LIBRARY("Library"),

    /** Demo and gallery templates. */
    SHOWCASE("Showcase"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One project scaffolding template.
 */
public data class DeepCliScaffoldEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepCliScaffoldCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Primary generation target slug. */
    val target: String,
    /** Files the scaffold plan creates. */
    val fileCount: Int,
    /** True when starter tests are included. */
    val includesTests: Boolean,
    /** Starter difficulty label. */
    val difficulty: String,
    /** Estimated minutes to first run. */
    val setupMinutes: Int,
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
 * Aggregate statistics over scaffold templates.
 */
public data class DeepCliScaffoldStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepCliScaffoldCategory, Int>,
    /** Sum of fileCount over every entry. */
    val numericTotal: Double,
    /** Average of fileCount. */
    val numericAverage: Double,
    /** Smallest fileCount value. */
    val numericMin: Double,
    /** Largest fileCount value. */
    val numericMax: Double,
    /** Entries where includesTests is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of scaffold templates the init command can plan.
 */
public object DeepCliScaffoldCatalog {
    /** Every scaffold template entry, in catalog order. */
    public val entries: List<DeepCliScaffoldEntry> =
        listOf(
            DeepCliScaffoldEntry(
                id = "compose-phone-starter",
                title = "Compose Phone Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Single activity Compose Multiplatform phone app with navigation and starter screens.",
                tags = listOf("compose", "kotlin", "phone", "navigation"),
                target = "compose-mp",
                fileCount = 24,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 10,
            ),
            DeepCliScaffoldEntry(
                id = "compose-tablet-starter",
                title = "Compose Tablet Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Adaptive two pane Compose layout that reacts to window size classes.",
                tags = listOf("compose", "kotlin", "tablet", "adaptive"),
                target = "compose-mp",
                fileCount = 31,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 15,
            ),
            DeepCliScaffoldEntry(
                id = "compose-desktop-starter",
                title = "Compose Desktop Starter",
                category = DeepCliScaffoldCategory.DESKTOP,
                summary = "Desktop window shell with menu bar, tray hooks and packaged distribution setup.",
                tags = listOf("compose", "kotlin", "desktop", "window"),
                target = "compose-mp",
                fileCount = 27,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 15,
            ),
            DeepCliScaffoldEntry(
                id = "compose-library",
                title = "Compose Component Library",
                category = DeepCliScaffoldCategory.LIBRARY,
                summary = "Publishable Compose component library with catalog screens and API checks.",
                tags = listOf("compose", "kotlin", "library", "components"),
                target = "compose-mp",
                fileCount = 38,
                includesTests = true,
                difficulty = "advanced",
                setupMinutes = 25,
            ),
            DeepCliScaffoldEntry(
                id = "flutter-phone-starter",
                title = "Flutter Phone Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Material Flutter phone app with routing, state holder and widget tests.",
                tags = listOf("flutter", "dart", "phone", "material"),
                target = "flutter",
                fileCount = 22,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 10,
            ),
            DeepCliScaffoldEntry(
                id = "flutter-cupertino-starter",
                title = "Flutter Cupertino Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Cupertino styled Flutter app with tab scaffold and platform adaptive widgets.",
                tags = listOf("flutter", "dart", "ios", "cupertino"),
                target = "flutter",
                fileCount = 21,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 12,
            ),
            DeepCliScaffoldEntry(
                id = "flutter-web-starter",
                title = "Flutter Web Starter",
                category = DeepCliScaffoldCategory.WEB,
                summary = "Flutter web build with responsive breakpoints and deferred loading notes.",
                tags = listOf("flutter", "dart", "web", "responsive"),
                target = "flutter",
                fileCount = 19,
                includesTests = false,
                difficulty = "intermediate",
                setupMinutes = 15,
            ),
            DeepCliScaffoldEntry(
                id = "flutter-desktop-starter",
                title = "Flutter Desktop Starter",
                category = DeepCliScaffoldCategory.DESKTOP,
                summary = "Flutter desktop shell with window sizing, shortcuts and native menus.",
                tags = listOf("flutter", "dart", "desktop", "window"),
                target = "flutter",
                fileCount = 26,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 18,
            ),
            DeepCliScaffoldEntry(
                id = "react-native-starter",
                title = "React Native Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "TypeScript React Native app with navigation stack and typed screen props.",
                tags = listOf("react-native", "typescript", "phone", "navigation"),
                target = "react-native",
                fileCount = 25,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 12,
            ),
            DeepCliScaffoldEntry(
                id = "react-native-tablet",
                title = "React Native Tablet",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Tablet first React Native layout with split view and master detail flow.",
                tags = listOf("react-native", "typescript", "tablet", "split"),
                target = "react-native",
                fileCount = 29,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 18,
            ),
            DeepCliScaffoldEntry(
                id = "react-web-starter",
                title = "React Web Starter",
                category = DeepCliScaffoldCategory.WEB,
                summary = "React web app with routing, data loading boundaries and component tests.",
                tags = listOf("react", "typescript", "web", "routing"),
                target = "react-web",
                fileCount = 23,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 10,
            ),
            DeepCliScaffoldEntry(
                id = "react-web-dashboard",
                title = "React Web Dashboard",
                category = DeepCliScaffoldCategory.WEB,
                summary = "Dashboard shell with sidebar navigation, tables and chart placeholders.",
                tags = listOf("react", "typescript", "web", "dashboard"),
                target = "react-web",
                fileCount = 34,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 20,
            ),
            DeepCliScaffoldEntry(
                id = "react-library",
                title = "React Component Library",
                category = DeepCliScaffoldCategory.LIBRARY,
                summary = "React component library with story pages, tokens and type exports.",
                tags = listOf("react", "typescript", "library", "components"),
                target = "react-web",
                fileCount = 36,
                includesTests = true,
                difficulty = "advanced",
                setupMinutes = 25,
            ),
            DeepCliScaffoldEntry(
                id = "html-landing",
                title = "HTML Landing Page",
                category = DeepCliScaffoldCategory.WEB,
                summary = "Static landing page with hero, features, pricing and footer sections.",
                tags = listOf("html", "css", "landing", "static"),
                target = "html-css",
                fileCount = 9,
                includesTests = false,
                difficulty = "beginner",
                setupMinutes = 5,
            ),
            DeepCliScaffoldEntry(
                id = "html-docs-site",
                title = "HTML Documentation Site",
                category = DeepCliScaffoldCategory.WEB,
                summary = "Documentation site with sidebar navigation, search index and code samples.",
                tags = listOf("html", "css", "docs", "static"),
                target = "html-css",
                fileCount = 18,
                includesTests = false,
                difficulty = "intermediate",
                setupMinutes = 15,
            ),
            DeepCliScaffoldEntry(
                id = "html-email",
                title = "HTML Email Template",
                category = DeepCliScaffoldCategory.WEB,
                summary = "Table based email template that survives strict mail client rendering.",
                tags = listOf("html", "css", "email", "table"),
                target = "html-css",
                fileCount = 6,
                includesTests = false,
                difficulty = "intermediate",
                setupMinutes = 8,
            ),
            DeepCliScaffoldEntry(
                id = "swiftui-phone-starter",
                title = "SwiftUI Phone Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "SwiftUI phone app with tab navigation, lists and preview providers.",
                tags = listOf("swiftui", "swift", "ios", "phone"),
                target = "swiftui",
                fileCount = 20,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 12,
            ),
            DeepCliScaffoldEntry(
                id = "swiftui-tablet-starter",
                title = "SwiftUI Tablet Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "SwiftUI split view app tuned for iPad multitasking and sidebars.",
                tags = listOf("swiftui", "swift", "ipad", "split"),
                target = "swiftui",
                fileCount = 24,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 16,
            ),
            DeepCliScaffoldEntry(
                id = "swiftui-mac-starter",
                title = "SwiftUI Mac Starter",
                category = DeepCliScaffoldCategory.DESKTOP,
                summary = "macOS SwiftUI app with toolbar, settings scene and menu commands.",
                tags = listOf("swiftui", "swift", "macos", "desktop"),
                target = "swiftui",
                fileCount = 22,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 16,
            ),
            DeepCliScaffoldEntry(
                id = "android-xml-starter",
                title = "Android XML Starter",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Classic Android views app with XML layouts, drawables and view binding.",
                tags = listOf("android", "xml", "views", "phone"),
                target = "android-xml",
                fileCount = 28,
                includesTests = true,
                difficulty = "beginner",
                setupMinutes = 12,
            ),
            DeepCliScaffoldEntry(
                id = "android-xml-tablet",
                title = "Android XML Tablet",
                category = DeepCliScaffoldCategory.MOBILE,
                summary = "Android XML tablet layout with qualified resources and fragment panes.",
                tags = listOf("android", "xml", "tablet", "fragments"),
                target = "android-xml",
                fileCount = 33,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 18,
            ),
            DeepCliScaffoldEntry(
                id = "multi-target-blank",
                title = "Multi Target Blank",
                category = DeepCliScaffoldCategory.SHOWCASE,
                summary = "Empty document wired for every target, ready for a first screen.",
                tags = listOf("blank", "all-targets", "minimal"),
                target = "compose-mp",
                fileCount = 12,
                includesTests = false,
                difficulty = "beginner",
                setupMinutes = 5,
            ),
            DeepCliScaffoldEntry(
                id = "multi-target-showcase",
                title = "Multi Target Showcase",
                category = DeepCliScaffoldCategory.SHOWCASE,
                summary = "Gallery document exercising lists, forms, media and navigation on all targets.",
                tags = listOf("showcase", "gallery", "all-targets"),
                target = "compose-mp",
                fileCount = 44,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 20,
            ),
            DeepCliScaffoldEntry(
                id = "commerce-showcase",
                title = "Commerce Showcase",
                category = DeepCliScaffoldCategory.SHOWCASE,
                summary = "Storefront flow with catalog, cart and checkout screens for every target.",
                tags = listOf("commerce", "shop", "checkout", "showcase"),
                target = "flutter",
                fileCount = 47,
                includesTests = true,
                difficulty = "advanced",
                setupMinutes = 30,
            ),
            DeepCliScaffoldEntry(
                id = "social-showcase",
                title = "Social Showcase",
                category = DeepCliScaffoldCategory.SHOWCASE,
                summary = "Feed, profile and messaging screens demonstrating dense list layouts.",
                tags = listOf("social", "feed", "profile", "showcase"),
                target = "react-native",
                fileCount = 42,
                includesTests = true,
                difficulty = "advanced",
                setupMinutes = 28,
            ),
            DeepCliScaffoldEntry(
                id = "productivity-showcase",
                title = "Productivity Showcase",
                category = DeepCliScaffoldCategory.SHOWCASE,
                summary = "Tasks, calendar and notes screens with offline friendly data shapes.",
                tags = listOf("productivity", "tasks", "calendar", "showcase"),
                target = "react-web",
                fileCount = 40,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 24,
            ),
            DeepCliScaffoldEntry(
                id = "media-showcase",
                title = "Media Showcase",
                category = DeepCliScaffoldCategory.SHOWCASE,
                summary = "Photo grid, player and detail screens for media heavy documents.",
                tags = listOf("media", "photos", "player", "showcase"),
                target = "swiftui",
                fileCount = 35,
                includesTests = false,
                difficulty = "intermediate",
                setupMinutes = 20,
            ),
            DeepCliScaffoldEntry(
                id = "design-system-library",
                title = "Design System Library",
                category = DeepCliScaffoldCategory.LIBRARY,
                summary = "Cross target design system with tokens, primitives and usage examples.",
                tags = listOf("design-system", "tokens", "library", "all-targets"),
                target = "html-css",
                fileCount = 52,
                includesTests = true,
                difficulty = "advanced",
                setupMinutes = 35,
            ),
            DeepCliScaffoldEntry(
                id = "widget-library",
                title = "Widget Library",
                category = DeepCliScaffoldCategory.LIBRARY,
                summary = "Small focused widget pack with per target rendering notes and tests.",
                tags = listOf("widgets", "library", "components"),
                target = "android-xml",
                fileCount = 30,
                includesTests = true,
                difficulty = "intermediate",
                setupMinutes = 18,
            ),
            DeepCliScaffoldEntry(
                id = "kiosk-desktop",
                title = "Kiosk Desktop",
                category = DeepCliScaffoldCategory.DESKTOP,
                summary = "Full screen kiosk shell with attract loop and locked navigation flow.",
                tags = listOf("desktop", "kiosk", "fullscreen"),
                target = "compose-mp",
                fileCount = 26,
                includesTests = false,
                difficulty = "intermediate",
                setupMinutes = 18,
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepCliScaffoldEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepCliScaffoldEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown scaffold template id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepCliScaffoldEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepCliScaffoldCategory): List<DeepCliScaffoldEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepCliScaffoldCategory, Int> =
        DeepCliScaffoldCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepCliScaffoldEntry> = entries.filter { it.hasTag(tag) }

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
    ): List<DeepCliScaffoldEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepCliScaffoldEntry, Int>>()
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
            .sortedWith(compareByDescending<Pair<DeepCliScaffoldEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepCliScaffoldEntry> {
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
            }.sortedWith(compareBy<Pair<DeepCliScaffoldEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepCliScaffoldEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by fileCount; descending by default. */
    public fun sortedByFileCount(descending: Boolean = true): List<DeepCliScaffoldEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepCliScaffoldEntry> { it.fileCount }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepCliScaffoldEntry> { it.fileCount }.thenBy { it.title })
        }

    /** Highest fileCount entries, at most limit of them. */
    public fun topByFileCount(limit: Int): List<DeepCliScaffoldEntry> =
        if (limit <= 0) emptyList() else sortedByFileCount().take(limit)

    /** Entries where includesTests is true. */
    public fun includesTestsEntries(): List<DeepCliScaffoldEntry> = entries.filter { it.includesTests }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepCliScaffoldEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepCliScaffoldEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepCliScaffoldEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepCliScaffoldStats {
        val values = entries.map { it.fileCount.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepCliScaffoldStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.includesTests },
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
     * summary length and the declared fileCount range.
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
            val value = entry.fileCount.toDouble()
            if (value < 1.0 || value > 200.0) {
                problems += "fileCount out of range for " + entry.id + ": " + value
            }
        }
        for (category in DeepCliScaffoldCategory.entries) {
            if (entries.none { it.category == category }) {
                problems += "Empty category: " + category.label
            }
        }
        return problems
    }

    /** Markdown table of every entry, one row per entry. */
    public fun renderMarkdown(): String {
        val lines = mutableListOf<String>()
        lines += "| Id | Title | Category | FileCount | Tags |"
        lines += "| --- | --- | --- | --- | --- |"
        for (entry in entries) {
            lines += "| " + entry.id + " | " + escapeCell(entry.title) + " | " +
                entry.category.label + " | " + entry.fileCount + " | " +
                entry.tags.joinToString(", ") + " |"
        }
        return lines.joinToString("\n")
    }

    /** Plain text listing grouped by category, for terminal output. */
    public fun renderPlain(): String {
        val lines = mutableListOf<String>()
        for (category in DeepCliScaffoldCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.includesTests) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
