package dev.rotalex.lutter.editor.redesign

/**
 * Navigation model: rail on desktop, bottom bar on mobile.
 *
 * Same eight destinations, same order, same labels. Mobile shows the
 * first four in the bottom bar and the rest behind the overflow item,
 * because eight labelled destinations at touch size is the many-buttons
 * problem wearing a navigation costume.
 *
 * One navigation destination.
 */
public data class RdNavItem(
    val screenId: String,
    val label: String,
    val iconId: String,
) {
    /** Whether the icon exists in the icon catalogue. */
    public fun iconDeclared(): Boolean = RdIcons.byId(iconId) != null
}

/** Navigation rules. */
public object RdNavigation {
    /** Destinations shown directly in the mobile bottom bar. */
    public const val MOBILE_VISIBLE: Int = 4

    /** All destinations, rail order. */
    public val items: List<RdNavItem> =
        listOf(
            RdNavItem(
                screenId = "canvas-inspector",
                label = "Canvas",
                iconId = "canvas",
            ),
            RdNavItem(
                screenId = "layer-tree",
                label = "Layers",
                iconId = "layers",
            ),
            RdNavItem(
                screenId = "component-palette",
                label = "Components",
                iconId = "components",
            ),
            RdNavItem(
                screenId = "pages",
                label = "Pages",
                iconId = "pages",
            ),
            RdNavItem(
                screenId = "code-view",
                label = "Code",
                iconId = "code",
            ),
            RdNavItem(
                screenId = "theme-tokens",
                label = "Theme",
                iconId = "theme",
            ),
            RdNavItem(
                screenId = "export-targets",
                label = "Export",
                iconId = "export",
            ),
            RdNavItem(
                screenId = "history",
                label = "History",
                iconId = "history",
            ),
        )

    /** Destinations shown directly for [formFactor]. */
    public fun visibleItems(formFactor: RdFormFactor): List<RdNavItem> =
        if (formFactor == RdFormFactor.DESKTOP) items else items.take(MOBILE_VISIBLE)

    /** Destinations behind the mobile overflow item. */
    public fun overflowItems(formFactor: RdFormFactor): List<RdNavItem> =
        if (formFactor == RdFormFactor.DESKTOP) emptyList() else items.drop(MOBILE_VISIBLE)

    /** Whether every destination maps to a real screen. */
    public fun allResolve(): Boolean = items.all { RdScreens.byId(it.screenId) != null }

    /** Whether every icon is declared. */
    public fun allIconsDeclared(): Boolean = items.all { it.iconDeclared() }

    /** Selected index for [screenId], or -1. */
    public fun indexOf(screenId: String): Int = items.indexOfFirst { it.screenId == screenId }
}
