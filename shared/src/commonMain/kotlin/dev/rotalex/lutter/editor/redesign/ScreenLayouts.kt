package dev.rotalex.lutter.editor.redesign

/**
 * Layout of each screen on each form factor.
 *
 * Same structure, different density: the primary action and the overflow
 * affordance keep their roles and their relative places; only pane
 * arrangement, density and navigation chrome change. A screen that needs
 * a different action model on mobile is a spec bug, caught here.
 */
public enum class RdPrimaryPlacement { TOP_BAR_TRAILING, BOTTOM_BAR }

public enum class RdOverflowPlacement { TOP_BAR_TRAILING }

public enum class RdNavigationKind { RAIL, BOTTOM_BAR }

/** Layout declaration for one screen on one form factor. */
public data class RdScreenLayout(
    val screenId: String,
    val formFactor: RdFormFactor,
    val arrangement: RdPaneArrangement,
    val density: RdDensity,
    val primaryPlacement: RdPrimaryPlacement,
    val overflowPlacement: RdOverflowPlacement,
    val navigation: RdNavigationKind,
)

/** Layout declarations for every screen and form factor. */
public object RdScreenLayouts {
    /** All declarations. */
    public val all: List<RdScreenLayout> =
        listOf(
            RdScreenLayout(
                screenId = "canvas-inspector",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "canvas-inspector",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "layer-tree",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "layer-tree",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "component-palette",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "component-palette",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "pages",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "pages",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "code-view",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "code-view",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "theme-tokens",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "theme-tokens",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "export-targets",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "export-targets",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdScreenLayout(
                screenId = "history",
                formFactor = RdFormFactor.DESKTOP,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                primaryPlacement = RdPrimaryPlacement.TOP_BAR_TRAILING,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.RAIL,
            ),
            RdScreenLayout(
                screenId = "history",
                formFactor = RdFormFactor.MOBILE,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                primaryPlacement = RdPrimaryPlacement.BOTTOM_BAR,
                overflowPlacement = RdOverflowPlacement.TOP_BAR_TRAILING,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
        )

    /** Layout for one screen and form factor, or null. */
    public fun forScreen(
        screenId: String,
        formFactor: RdFormFactor,
    ): RdScreenLayout? = all.firstOrNull { it.screenId == screenId && it.formFactor == formFactor }

    /** Screens missing a layout on either form factor. */
    public fun incompleteScreens(): List<String> =
        RdScreens.all.map { it.id }.filter { id ->
            RdFormFactor.entries.any { forScreen(id, it) == null }
        }

    /** Whether overflow placement is identical everywhere. */
    public fun overflowConsistent(): Boolean = all.map { it.overflowPlacement }.distinct().size == 1
}
