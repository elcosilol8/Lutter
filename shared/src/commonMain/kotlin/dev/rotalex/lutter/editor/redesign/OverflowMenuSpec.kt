package dev.rotalex.lutter.editor.redesign

/**
 * Overflow menus per screen.
 *
 * The overflow affordance sits at the trailing edge of the top bar on
 * both form factors, same place, same glyph. Destructive items come last,
 * separated, in the danger token; everything else is a plain row. No
 * screen invents its own menu shape.
 *
 * One overflow menu item.
 */
public data class RdOverflowItem(
    val label: String,
    val shortcut: String,
    val destructive: Boolean,
) {
    /** Content token for the label. */
    public fun contentToken(): String = if (destructive) "danger" else "textPrimary"
}

/** The overflow menu of one screen. */
public data class RdOverflowMenu(
    val screenId: String,
    val items: List<RdOverflowItem>,
) {
    /** Whether destructive items are grouped at the end. */
    public fun destructiveLast(): Boolean {
        val firstDestructive = items.indexOfFirst { it.destructive }
        if (firstDestructive < 0) return true
        return items.drop(firstDestructive).all { it.destructive }
    }

    /** Whether a separator is drawn before the destructive group. */
    public fun needsSeparator(): Boolean = items.any { it.destructive } && items.any { !it.destructive }
}

/** Overflow menus for every screen. */
public object RdOverflowMenus {
    /** All menus. */
    public val all: List<RdOverflowMenu> =
        listOf(
            RdOverflowMenu(
                screenId = "canvas-inspector",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Duplicate selection",
                            shortcut = "Ctrl+D",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Copy as code",
                            shortcut = "Ctrl+Shift+C",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Group layers",
                            shortcut = "Ctrl+G",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Lock node",
                            shortcut = "Ctrl+L",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Delete selection",
                            shortcut = "Delete",
                            destructive = true,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "layer-tree",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Expand all",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Collapse all",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Rename layer",
                            shortcut = "F2",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Duplicate layer",
                            shortcut = "Ctrl+D",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Delete layer",
                            shortcut = "Delete",
                            destructive = true,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "component-palette",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Import component",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Manage library",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Create component",
                            shortcut = "Ctrl+Alt+K",
                            destructive = false,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "pages",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Duplicate page",
                            shortcut = "Ctrl+Shift+D",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Rename page",
                            shortcut = "F2",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Page settings",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Delete page",
                            shortcut = "",
                            destructive = true,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "code-view",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Download file",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Format code",
                            shortcut = "Shift+Alt+F",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Open in editor",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Regenerate code",
                            shortcut = "",
                            destructive = false,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "theme-tokens",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Import tokens",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Export tokens",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Reset theme",
                            shortcut = "",
                            destructive = true,
                        ),
                        RdOverflowItem(
                            label = "Delete token",
                            shortcut = "",
                            destructive = true,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "export-targets",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Export settings",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "View loss report",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Clear cache",
                            shortcut = "",
                            destructive = true,
                        ),
                    ),
            ),
            RdOverflowMenu(
                screenId = "history",
                items =
                    listOf(
                        RdOverflowItem(
                            label = "Name version",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Compare versions",
                            shortcut = "",
                            destructive = false,
                        ),
                        RdOverflowItem(
                            label = "Delete history",
                            shortcut = "",
                            destructive = true,
                        ),
                    ),
            ),
        )

    /** Menu for [screenId], or null. */
    public fun forScreen(screenId: String): RdOverflowMenu? = all.firstOrNull { it.screenId == screenId }

    /** Menus breaking the destructive-last rule. */
    public fun ruleBreakers(): List<RdOverflowMenu> = all.filterNot { it.destructiveLast() }

    /** Menu width in dp: widest label plus shortcut column, capped. */
    public fun menuWidthDp(menu: RdOverflowMenu): Double {
        val widest = menu.items.maxOfOrNull { it.label.length } ?: 0
        return minOf(320.0, maxOf(200.0, 96.0 + widest * 7.0))
    }
}
