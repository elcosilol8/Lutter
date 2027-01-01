package dev.rotalex.lutter.editor.redesign

/**
 * Search behaviour per screen.
 *
 * One search field per screen, in the same place under the top bar,
 * filtering rows in place. No filter chips row: chips are buttons, and a
 * second row of them is exactly what the criterion forbids. Scope lives
 * in the placeholder text instead.
 *
 * Search declaration for one screen.
 */
public data class RdSearchSpec(
    val screenId: String,
    val placeholder: String,
) {
    /** Whether the placeholder names its scope. */
    public fun namesScope(): Boolean = placeholder.startsWith("Search ")
}

/** Search declarations and matching. */
public object RdSearch {
    /** Minimum query length before filtering starts. */
    public const val MIN_QUERY_CHARS: Int = 1

    /** Declarations per screen. */
    public val specs: List<RdSearchSpec> =
        listOf(
            RdSearchSpec(
                screenId = "canvas-inspector",
                placeholder = "Search property name",
            ),
            RdSearchSpec(
                screenId = "layer-tree",
                placeholder = "Search layer name",
            ),
            RdSearchSpec(
                screenId = "component-palette",
                placeholder = "Search component name",
            ),
            RdSearchSpec(
                screenId = "pages",
                placeholder = "Search page name or route",
            ),
            RdSearchSpec(
                screenId = "code-view",
                placeholder = "Search text in file",
            ),
            RdSearchSpec(
                screenId = "theme-tokens",
                placeholder = "Search token name",
            ),
            RdSearchSpec(
                screenId = "export-targets",
                placeholder = "Search target name",
            ),
            RdSearchSpec(
                screenId = "history",
                placeholder = "Search entry label",
            ),
        )

    /** Declaration for [screenId], or null. */
    public fun forScreen(screenId: String): RdSearchSpec? = specs.firstOrNull { it.screenId == screenId }

    /** Screens missing a search declaration. */
    public fun missingScreens(): List<String> = RdScreens.all.map { it.id }.filter { forScreen(it) == null }

    /** Row matching: case-insensitive substring over label and subtitle. */
    public fun matches(
        query: String,
        label: String,
        subtitle: String = "",
    ): Boolean {
        val q = query.trim().lowercase()
        if (q.length < MIN_QUERY_CHARS) return true
        return label.lowercase().contains(q) || subtitle.lowercase().contains(q)
    }

    /** Highlights are ranges, not colours invented per screen. */
    public fun highlightRange(
        query: String,
        label: String,
    ): IntRange? {
        val index = label.lowercase().indexOf(query.trim().lowercase())
        if (index < 0 || query.isBlank()) return null
        return index until index + query.trim().length
    }
}
