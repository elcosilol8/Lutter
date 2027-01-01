package dev.rotalex.lutter.editor.redesign

/**
 * Component palette model.
 *
 * Tiles, not buttons: tapping a tile arms insertion, the screen's one
 * primary action inserts. Search ranks exact prefix over substring over
 * category match, so the common component is first without a favourites
 * row of extra buttons.
 *
 * One insertable component.
 */
public data class RdPaletteItem(
    val id: String,
    val name: String,
    val category: String,
) {
    /** Search score against [query]; higher is better, 0 means no match. */
    public fun score(query: String): Int {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return 1
        val nameLower = name.lowercase()
        return when {
            nameLower == q -> 100
            nameLower.startsWith(q) -> 80
            nameLower.contains(q) -> 50
            category.lowercase().contains(q) -> 20
            else -> 0
        }
    }
}

/** A palette category with its items. */
public data class RdPaletteCategory(
    val name: String,
    val items: List<RdPaletteItem>,
)

/** The palette catalogue and search. */
public object RdPalette {
    /** All categories. */
    public val categories: List<RdPaletteCategory> =
        listOf(
            RdPaletteCategory(
                name = "Layout",
                items =
                    listOf(
                        RdPaletteItem(
                            id = "column",
                            name = "Column",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "row",
                            name = "Row",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "box",
                            name = "Box",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "spacer",
                            name = "Spacer",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "grid",
                            name = "Grid",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "stack",
                            name = "Stack",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "scroll-column",
                            name = "Scroll column",
                            category = "Layout",
                        ),
                        RdPaletteItem(
                            id = "scroll-row",
                            name = "Scroll row",
                            category = "Layout",
                        ),
                    ),
            ),
            RdPaletteCategory(
                name = "Content",
                items =
                    listOf(
                        RdPaletteItem(
                            id = "text",
                            name = "Text",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "image",
                            name = "Image",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "icon",
                            name = "Icon",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "divider",
                            name = "Divider",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "badge",
                            name = "Badge",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "avatar",
                            name = "Avatar",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "progress",
                            name = "Progress",
                            category = "Content",
                        ),
                        RdPaletteItem(
                            id = "chart",
                            name = "Chart",
                            category = "Content",
                        ),
                    ),
            ),
            RdPaletteCategory(
                name = "Input",
                items =
                    listOf(
                        RdPaletteItem(
                            id = "button",
                            name = "Button",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "text-field",
                            name = "Text field",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "switch",
                            name = "Switch",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "slider",
                            name = "Slider",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "checkbox",
                            name = "Checkbox",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "radio-group",
                            name = "Radio group",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "dropdown",
                            name = "Dropdown",
                            category = "Input",
                        ),
                        RdPaletteItem(
                            id = "date-field",
                            name = "Date field",
                            category = "Input",
                        ),
                    ),
            ),
            RdPaletteCategory(
                name = "Navigation",
                items =
                    listOf(
                        RdPaletteItem(
                            id = "top-bar",
                            name = "Top bar",
                            category = "Navigation",
                        ),
                        RdPaletteItem(
                            id = "bottom-bar",
                            name = "Bottom bar",
                            category = "Navigation",
                        ),
                        RdPaletteItem(
                            id = "tab-row",
                            name = "Tab row",
                            category = "Navigation",
                        ),
                        RdPaletteItem(
                            id = "drawer",
                            name = "Drawer",
                            category = "Navigation",
                        ),
                        RdPaletteItem(
                            id = "breadcrumb",
                            name = "Breadcrumb",
                            category = "Navigation",
                        ),
                        RdPaletteItem(
                            id = "pagination",
                            name = "Pagination",
                            category = "Navigation",
                        ),
                    ),
            ),
            RdPaletteCategory(
                name = "Feedback",
                items =
                    listOf(
                        RdPaletteItem(
                            id = "dialog",
                            name = "Dialog",
                            category = "Feedback",
                        ),
                        RdPaletteItem(
                            id = "sheet",
                            name = "Sheet",
                            category = "Feedback",
                        ),
                        RdPaletteItem(
                            id = "toast",
                            name = "Toast",
                            category = "Feedback",
                        ),
                        RdPaletteItem(
                            id = "tooltip",
                            name = "Tooltip",
                            category = "Feedback",
                        ),
                        RdPaletteItem(
                            id = "empty-state",
                            name = "Empty state",
                            category = "Feedback",
                        ),
                        RdPaletteItem(
                            id = "skeleton",
                            name = "Skeleton",
                            category = "Feedback",
                        ),
                    ),
            ),
            RdPaletteCategory(
                name = "Media",
                items =
                    listOf(
                        RdPaletteItem(
                            id = "video",
                            name = "Video",
                            category = "Media",
                        ),
                        RdPaletteItem(
                            id = "audio-player",
                            name = "Audio player",
                            category = "Media",
                        ),
                        RdPaletteItem(
                            id = "map",
                            name = "Map",
                            category = "Media",
                        ),
                        RdPaletteItem(
                            id = "web-view",
                            name = "Web view",
                            category = "Media",
                        ),
                        RdPaletteItem(
                            id = "canvas",
                            name = "Canvas",
                            category = "Media",
                        ),
                    ),
            ),
        )

    /** Every item, flattened. */
    public fun allItems(): List<RdPaletteItem> = categories.flatMap { it.items }

    /** Items matching [query], best first, name as tie-break. */
    public fun search(query: String): List<RdPaletteItem> =
        allItems()
            .map { it to it.score(query) }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<RdPaletteItem, Int>> { it.second }.thenBy { it.first.name })
            .map { it.first }

    /** Tile columns that fit [paneWidthDp] at a 76dp minimum tile. */
    public fun columnsFor(paneWidthDp: Double): Int = maxOf(2, ((paneWidthDp - 32.0) / 84.0).toInt())

    /** Recents first, deduplicated, capped; recents are rows, not buttons. */
    public fun withRecents(
        recentIds: List<String>,
        cap: Int = 6,
    ): List<RdPaletteItem> {
        val byId = allItems().associateBy { it.id }
        return recentIds.distinct().mapNotNull { byId[it] }.take(cap)
    }
}
