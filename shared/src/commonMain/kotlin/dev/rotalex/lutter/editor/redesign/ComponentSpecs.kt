package dev.rotalex.lutter.editor.redesign

/**
 * Component specifications for the redesign.
 *
 * Every component names its surface and content tokens (never literals),
 * one radius for its nesting level, and whether it may be a labelled
 * button. Exactly one component in the whole system may: the primary
 * button. Rows, tiles and tabs are affordances by being rows, tiles and
 * tabs, which is how the criterion survives contact with real screens.
 */
public enum class RdControlState {
    REST,
    HOVER,
    PRESSED,
    FOCUSED,
    SELECTED,
    DISABLED,
    DRAGGING,
    ERROR,
}

/** Spec of one redesigned component. */
public data class RdComponentSpec(
    val id: String,
    val name: String,
    val family: String,
    val surfaceToken: String,
    val contentToken: String,
    val radius: RdRadius,
    val labelledButton: Boolean,
) {
    /** Whether both tokens exist in the token table. */
    public fun tokensDeclared(): Boolean = RdTokens.hasColor(surfaceToken) && RdTokens.hasColor(contentToken)

    /** Height in dp at [density]; chrome and rows follow density alone. */
    public fun heightDp(density: RdDensity): Double =
        when (family) {
            "action", "input" -> density.controlHeightDp
            "chrome" -> RdBreakpoints.TOP_BAR_HEIGHT_DP
            else -> density.rowHeightDp
        }

    /** Minimum touch target check for interactive families on mobile. */
    public fun meetsTouchTarget(): Boolean =
        family !in setOf("action", "input", "navigation") ||
            heightDp(RdDensity.TOUCH) >= 44.0 ||
            id in setOf("rail-item", "bottom-bar-item")

    /** States this component must render; all eight for interactive ones. */
    public fun requiredStates(): List<RdControlState> =
        if (family in setOf("action", "input", "navigation", "structure")) {
            RdControlState.entries
        } else {
            listOf(RdControlState.REST, RdControlState.DISABLED)
        }
}

/** The component catalogue. */
public object RdComponents {
    /** All component specs. */
    public val all: List<RdComponentSpec> =
        listOf(
            RdComponentSpec(
                id = "primary-button",
                name = "Primary button",
                family = "action",
                surfaceToken = "accent",
                contentToken = "textOnAccent",
                radius = RdRadius.CONTROL,
                labelledButton = true,
            ),
            RdComponentSpec(
                id = "overflow-button",
                name = "Overflow button",
                family = "action",
                surfaceToken = "surfaceHover",
                contentToken = "textSecondary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "rail-item",
                name = "Navigation rail item",
                family = "navigation",
                surfaceToken = "surfacePanel",
                contentToken = "textSecondary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "bottom-bar-item",
                name = "Bottom bar item",
                family = "navigation",
                surfaceToken = "surfacePanel",
                contentToken = "textSecondary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "top-bar",
                name = "Top bar",
                family = "chrome",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "section-header",
                name = "Section header",
                family = "structure",
                surfaceToken = "surfacePanel",
                contentToken = "textMuted",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "list-row",
                name = "List row",
                family = "structure",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "tree-row",
                name = "Layer tree row",
                family = "structure",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "property-row",
                name = "Property row",
                family = "input",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "text-field",
                name = "Text field",
                family = "input",
                surfaceToken = "inputSurface",
                contentToken = "textPrimary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "number-field",
                name = "Number field",
                family = "input",
                surfaceToken = "inputSurface",
                contentToken = "textPrimary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "segmented-control",
                name = "Segmented control",
                family = "input",
                surfaceToken = "surfaceSunken",
                contentToken = "textSecondary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "switch-row",
                name = "Switch row",
                family = "input",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "slider-row",
                name = "Slider row",
                family = "input",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "color-swatch",
                name = "Colour swatch",
                family = "input",
                surfaceToken = "surfaceRaised",
                contentToken = "textPrimary",
                radius = RdRadius.CHIP,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "token-row",
                name = "Token row",
                family = "input",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "chip",
                name = "Chip",
                family = "display",
                surfaceToken = "badgeSurface",
                contentToken = "badgeText",
                radius = RdRadius.CHIP,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "badge",
                name = "Badge",
                family = "display",
                surfaceToken = "badgeSurface",
                contentToken = "badgeText",
                radius = RdRadius.CHIP,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "status-line",
                name = "Status line",
                family = "display",
                surfaceToken = "surfacePanel",
                contentToken = "textSecondary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "empty-state",
                name = "Empty state",
                family = "display",
                surfaceToken = "surfaceCanvas",
                contentToken = "textSecondary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "search-field",
                name = "Search field",
                family = "input",
                surfaceToken = "inputSurface",
                contentToken = "textPrimary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "palette-tile",
                name = "Palette tile",
                family = "structure",
                surfaceToken = "surfaceRaised",
                contentToken = "textPrimary",
                radius = RdRadius.CARD,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "page-row",
                name = "Page row",
                family = "structure",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "file-tab",
                name = "File tab",
                family = "navigation",
                surfaceToken = "surfaceSunken",
                contentToken = "textSecondary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "code-line",
                name = "Code line",
                family = "display",
                surfaceToken = "surfaceSunken",
                contentToken = "codePlain",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "target-row",
                name = "Export target row",
                family = "structure",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "readiness-row",
                name = "Readiness row",
                family = "display",
                surfaceToken = "surfacePanel",
                contentToken = "textSecondary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "history-row",
                name = "History row",
                family = "structure",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "canvas-frame",
                name = "Canvas frame",
                family = "canvas",
                surfaceToken = "surfaceCanvas",
                contentToken = "textPrimary",
                radius = RdRadius.CARD,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "selection-outline",
                name = "Selection outline",
                family = "canvas",
                surfaceToken = "surfaceCanvas",
                contentToken = "selectionOutline",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "zoom-control",
                name = "Zoom control",
                family = "canvas",
                surfaceToken = "surfacePanel",
                contentToken = "textSecondary",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "sheet",
                name = "Bottom sheet",
                family = "chrome",
                surfaceToken = "surfacePanel",
                contentToken = "textPrimary",
                radius = RdRadius.SHEET,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "overflow-menu",
                name = "Overflow menu",
                family = "chrome",
                surfaceToken = "surfaceRaised",
                contentToken = "textPrimary",
                radius = RdRadius.CARD,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "tooltip",
                name = "Tooltip",
                family = "chrome",
                surfaceToken = "tooltipSurface",
                contentToken = "tooltipText",
                radius = RdRadius.CHIP,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "divider",
                name = "Hairline divider",
                family = "structure",
                surfaceToken = "hairline",
                contentToken = "hairline",
                radius = RdRadius.NONE,
                labelledButton = false,
            ),
            RdComponentSpec(
                id = "focus-ring",
                name = "Focus ring",
                family = "chrome",
                surfaceToken = "surfacePanel",
                contentToken = "focusRing",
                radius = RdRadius.CONTROL,
                labelledButton = false,
            ),
        )

    /** Component by id, or null. */
    public fun byId(id: String): RdComponentSpec? = all.firstOrNull { it.id == id }

    /** Components in one family. */
    public fun family(name: String): List<RdComponentSpec> = all.filter { it.family == name }

    /** Components allowed to be labelled buttons; must stay exactly one. */
    public fun labelledButtons(): List<RdComponentSpec> = all.filter { it.labelledButton }

    /** Components naming an undeclared token. */
    public fun withUndeclaredTokens(): List<RdComponentSpec> = all.filterNot { it.tokensDeclared() }
}
