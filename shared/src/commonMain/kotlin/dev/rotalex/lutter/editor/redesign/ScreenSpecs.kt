package dev.rotalex.lutter.editor.redesign

/**
 * Screen specifications for the eight redesigned editor sections.
 *
 * One idea per screen (Hallmark), one primary action per surface, and
 * every secondary or destructive action routed to overflow. That routing
 * is data, not convention: [RdActionPolicy] audits these specs and the
 * rendered assets are drawn from the same declarations.
 */
public enum class RdActionRole { PRIMARY, OVERFLOW, DESTRUCTIVE, INLINE_AFFORDANCE }

/** One action a surface offers, with its placement role. */
public data class RdActionSpec(
    val label: String,
    val role: RdActionRole,
) {
    /** Whether this action may appear as a labelled button on the surface. */
    public fun mayBeLabelledButton(): Boolean = role == RdActionRole.PRIMARY

    /** Whether this action lives behind the overflow affordance. */
    public fun inOverflow(): Boolean = role == RdActionRole.OVERFLOW || role == RdActionRole.DESTRUCTIVE
}

/** One titled group of rows inside a screen; rows share one alignment. */
public data class RdScreenSection(
    val name: String,
    val rows: List<String>,
) {
    /** Row count, for density and scroll estimates. */
    public fun rowCount(): Int = rows.size
}

/**
 * Full spec of one redesigned screen.
 *
 * [laneNote] declares when the screen's real surface belongs to an
 * in-course lane; the redesign draws around it and modifies nothing there.
 */
public data class RdScreenSpec(
    val id: String,
    val title: String,
    val oneIdea: String,
    val primaryAction: RdActionSpec,
    val overflowActions: List<RdActionSpec>,
    val sections: List<RdScreenSection>,
    val laneNote: String,
) {
    /** All actions, primary first. */
    public fun allActions(): List<RdActionSpec> = listOf(primaryAction) + overflowActions

    /** Total content rows across sections. */
    public fun totalRows(): Int = sections.sumOf { it.rowCount() }

    /** Whether this screen touches an in-course lane surface. */
    public fun touchesInCourseLane(): Boolean = laneNote != "none"

    /** Asset file name for [formFactor], matching assets/redesign. */
    public fun assetFileName(formFactor: RdFormFactor): String = id + "-" + formFactor.name.lowercase() + ".png"

    /** Estimated content height in dp at [density], headers included. */
    public fun contentHeightDp(density: RdDensity): Double =
        sections.sumOf { section ->
            density.rowHeightDp + section.rowCount() * density.rowHeightDp
        }
}

/** The eight redesigned sections, in navigation-rail order. */
public object RdScreens {
    /** All screen specs. */
    public val all: List<RdScreenSpec> =
        listOf(
            RdScreenSpec(
                id = "canvas-inspector",
                title = "Canvas",
                oneIdea = "Edit the selected node where it sits",
                primaryAction = RdActionSpec("Apply to selection", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Duplicate selection", RdActionRole.OVERFLOW),
                        RdActionSpec("Copy as code", RdActionRole.OVERFLOW),
                        RdActionSpec("Lock node", RdActionRole.OVERFLOW),
                        RdActionSpec("Delete selection", RdActionRole.DESTRUCTIVE),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Selection",
                            rows = listOf("Frame · Home / Hero", "Position 24, 96", "Size 320 x 180"),
                        ),
                        RdScreenSection(
                            name = "Layout",
                            rows = listOf("Direction Column", "Gap 12", "Padding 16"),
                        ),
                        RdScreenSection(
                            name = "Appearance",
                            rows = listOf("Fill surfaceRaised", "Radius card", "Opacity 100%"),
                        ),
                    ),
                laneNote = "none",
            ),
            RdScreenSpec(
                id = "layer-tree",
                title = "Layers",
                oneIdea = "Find any node in one scan",
                primaryAction = RdActionSpec("Add layer", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Expand all", RdActionRole.OVERFLOW),
                        RdActionSpec("Collapse all", RdActionRole.OVERFLOW),
                        RdActionSpec("Rename layer", RdActionRole.OVERFLOW),
                        RdActionSpec("Delete layer", RdActionRole.DESTRUCTIVE),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Home",
                            rows = listOf("Hero", "Title", "Subtitle", "Call to action"),
                        ),
                        RdScreenSection(
                            name = "Content",
                            rows = listOf("Feature list", "Feature row", "Footer"),
                        ),
                    ),
                laneNote = "none",
            ),
            RdScreenSpec(
                id = "component-palette",
                title = "Components",
                oneIdea = "Insert one component, then place it",
                primaryAction = RdActionSpec("Insert component", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Import component", RdActionRole.OVERFLOW),
                        RdActionSpec("Manage library", RdActionRole.OVERFLOW),
                        RdActionSpec("Create component", RdActionRole.OVERFLOW),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Layout",
                            rows = listOf("Column", "Row", "Box", "Spacer"),
                        ),
                        RdScreenSection(
                            name = "Content",
                            rows = listOf("Text", "Image", "Icon", "Divider"),
                        ),
                        RdScreenSection(
                            name = "Input",
                            rows = listOf("Button", "Text field", "Switch", "Slider"),
                        ),
                    ),
                laneNote = "none",
            ),
            RdScreenSpec(
                id = "pages",
                title = "Pages",
                oneIdea = "Move between screens without losing place",
                primaryAction = RdActionSpec("New page", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Duplicate page", RdActionRole.OVERFLOW),
                        RdActionSpec("Rename page", RdActionRole.OVERFLOW),
                        RdActionSpec("Delete page", RdActionRole.DESTRUCTIVE),
                        RdActionSpec("Page settings", RdActionRole.OVERFLOW),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Pages",
                            rows = listOf("Home", "Detail", "Settings", "Checkout"),
                        ),
                        RdScreenSection(
                            name = "Flows",
                            rows = listOf("Onboarding", "Purchase"),
                        ),
                    ),
                laneNote = "lanes 15/16 pages/code in course: design only, surface not modified",
            ),
            RdScreenSpec(
                id = "code-view",
                title = "Code",
                oneIdea = "Read the generated code beside the design",
                primaryAction = RdActionSpec("Copy code", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Download file", RdActionRole.OVERFLOW),
                        RdActionSpec("Format code", RdActionRole.OVERFLOW),
                        RdActionSpec("Open in editor", RdActionRole.OVERFLOW),
                        RdActionSpec("Regenerate", RdActionRole.OVERFLOW),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Files",
                            rows = listOf("HomeScreen.kt", "Theme.kt", "Components.kt"),
                        ),
                        RdScreenSection(
                            name = "Output",
                            rows = listOf("Compose", "Flutter", "React Native"),
                        ),
                    ),
                laneNote = "lanes 15/16 pages/code in course: design only, surface not modified",
            ),
            RdScreenSpec(
                id = "theme-tokens",
                title = "Theme",
                oneIdea = "Change one token, see every screen follow",
                primaryAction = RdActionSpec("Apply theme", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Import tokens", RdActionRole.OVERFLOW),
                        RdActionSpec("Export tokens", RdActionRole.OVERFLOW),
                        RdActionSpec("Reset theme", RdActionRole.DESTRUCTIVE),
                        RdActionSpec("Delete token", RdActionRole.DESTRUCTIVE),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Colour",
                            rows = listOf("accent", "surfacePanel", "textPrimary", "hairline"),
                        ),
                        RdScreenSection(
                            name = "Type",
                            rows = listOf("headline", "body", "label", "mono"),
                        ),
                        RdScreenSection(
                            name = "Shape",
                            rows = listOf("radius card", "radius control", "space 16"),
                        ),
                    ),
                laneNote = "lanes 4/5 theme/resources in course: design only, surface not modified",
            ),
            RdScreenSpec(
                id = "export-targets",
                title = "Export",
                oneIdea = "Ship the design to one target at a time",
                primaryAction = RdActionSpec("Export project", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Export settings", RdActionRole.OVERFLOW),
                        RdActionSpec("View loss report", RdActionRole.OVERFLOW),
                        RdActionSpec("Clear cache", RdActionRole.DESTRUCTIVE),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Targets",
                            rows = listOf("Compose Multiplatform", "Flutter", "React Native", "Web"),
                        ),
                        RdScreenSection(
                            name = "Readiness",
                            rows = listOf("All nodes mapped", "Tokens resolved", "No blocking losses"),
                        ),
                    ),
                laneNote = "none",
            ),
            RdScreenSpec(
                id = "history",
                title = "History",
                oneIdea = "Step back without fear of losing work",
                primaryAction = RdActionSpec("Restore version", RdActionRole.PRIMARY),
                overflowActions =
                    listOf(
                        RdActionSpec("Name version", RdActionRole.OVERFLOW),
                        RdActionSpec("Compare versions", RdActionRole.OVERFLOW),
                        RdActionSpec("Delete history", RdActionRole.DESTRUCTIVE),
                    ),
                sections =
                    listOf(
                        RdScreenSection(
                            name = "Today",
                            rows = listOf("Edited Hero", "Added Feature list", "Changed primary token"),
                        ),
                        RdScreenSection(
                            name = "Yesterday",
                            rows = listOf("Created Home", "Imported tokens"),
                        ),
                    ),
                laneNote = "none",
            ),
        )

    /** Screen by id, or null. */
    public fun byId(id: String): RdScreenSpec? = all.firstOrNull { it.id == id }

    /** Screens whose real surface belongs to an in-course lane. */
    public fun touchingInCourseLanes(): List<RdScreenSpec> = all.filter { it.touchesInCourseLane() }

    /** Navigation rail labels, in order. */
    public fun railLabels(): List<String> = all.map { it.title }
}
