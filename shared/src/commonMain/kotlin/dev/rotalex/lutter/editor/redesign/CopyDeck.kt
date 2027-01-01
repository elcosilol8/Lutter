package dev.rotalex.lutter.editor.redesign

/**
 * Copy deck: every string a redesigned screen shows, in one place.
 *
 * Sentence case, no tracked-capital eyebrows, no middle-dot meta strings
 * in headings, no invented metrics. Empty states say what is missing and
 * what to do, in that order, and offer the screen's primary action rather
 * than a second button.
 *
 * Copy for one screen.
 */
public data class RdScreenCopy(
    val screenId: String,
    val title: String,
    val oneIdea: String,
    val primaryLabel: String,
    val emptyTitle: String,
    val emptyHint: String,
) {
    /** Word count of the one-idea line; Hallmark caps it near twelve. */
    public fun oneIdeaWords(): Int = oneIdea.split(" ").count { it.isNotBlank() }

    /** Whether any string shouts: all-caps words longer than three letters. */
    public fun shouts(): Boolean =
        listOf(title, oneIdea, primaryLabel, emptyTitle, emptyHint).any { text ->
            text.split(" ").any { word ->
                word.length > 3 && word.all { it.isUpperCase() }
            }
        }
}

/** The copy deck. */
public object RdCopyDeck {
    /** Copy per screen, rail order. */
    public val all: List<RdScreenCopy> =
        listOf(
            RdScreenCopy(
                screenId = "canvas-inspector",
                title = "Canvas",
                oneIdea = "Edit the selected node where it sits",
                primaryLabel = "Apply to selection",
                emptyTitle = "Nothing selected",
                emptyHint = "Select a node on the canvas to edit it here.",
            ),
            RdScreenCopy(
                screenId = "layer-tree",
                title = "Layers",
                oneIdea = "Find any node in one scan",
                primaryLabel = "Add layer",
                emptyTitle = "No layers yet",
                emptyHint = "Add a layer or insert a component to start.",
            ),
            RdScreenCopy(
                screenId = "component-palette",
                title = "Components",
                oneIdea = "Insert one component, then place it",
                primaryLabel = "Insert component",
                emptyTitle = "No components match",
                emptyHint = "Try a shorter search.",
            ),
            RdScreenCopy(
                screenId = "pages",
                title = "Pages",
                oneIdea = "Move between screens without losing place",
                primaryLabel = "New page",
                emptyTitle = "One page so far",
                emptyHint = "Create a page to start a flow.",
            ),
            RdScreenCopy(
                screenId = "code-view",
                title = "Code",
                oneIdea = "Read the generated code beside the design",
                primaryLabel = "Copy code",
                emptyTitle = "Nothing generated yet",
                emptyHint = "Design something and the code appears here.",
            ),
            RdScreenCopy(
                screenId = "theme-tokens",
                title = "Theme",
                oneIdea = "Change one token, see every screen follow",
                primaryLabel = "Apply theme",
                emptyTitle = "No tokens match",
                emptyHint = "Clear the search to see every token.",
            ),
            RdScreenCopy(
                screenId = "export-targets",
                title = "Export",
                oneIdea = "Ship the design to one target at a time",
                primaryLabel = "Export project",
                emptyTitle = "No target selected",
                emptyHint = "Select a target to see its readiness.",
            ),
            RdScreenCopy(
                screenId = "history",
                title = "History",
                oneIdea = "Step back without fear of losing work",
                primaryLabel = "Restore version",
                emptyTitle = "No history yet",
                emptyHint = "Edits you make will appear here.",
            ),
        )

    /** Copy for [screenId], or null. */
    public fun forScreen(screenId: String): RdScreenCopy? = all.firstOrNull { it.screenId == screenId }

    /** Screens whose copy breaks the deck rules. */
    public fun ruleBreakers(): List<RdScreenCopy> = all.filter { it.shouts() || it.oneIdeaWords() > 12 }

    /** Copy whose primary label disagrees with the screen spec. */
    public fun primaryMismatches(): List<String> =
        all.mapNotNull { copy ->
            val screen = RdScreens.byId(copy.screenId)
            if (screen == null || screen.primaryAction.label != copy.primaryLabel) {
                copy.screenId
            } else {
                null
            }
        }
}
