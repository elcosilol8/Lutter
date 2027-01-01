package dev.rotalex.lutter.editor.redesign

/**
 * Component heights per density.
 *
 * Density is the only thing that changes between desktop and mobile
 * rows: same component, same alignment, taller target. Heights are
 * declared per component so a row cannot quietly shrink below its touch
 * target on mobile.
 *
 * Heights of one component at the three densities.
 */
public data class RdDensityRow(
    val componentId: String,
    val compactDp: Double,
    val regularDp: Double,
    val touchDp: Double,
) {
    /** Height at [density]. */
    public fun heightDp(density: RdDensity): Double =
        when (density) {
            RdDensity.COMPACT -> compactDp
            RdDensity.REGULAR -> regularDp
            RdDensity.TOUCH -> touchDp
        }

    /** Whether heights grow monotonically with density. */
    public fun monotonic(): Boolean = compactDp <= regularDp && regularDp <= touchDp
}

/** The density table. */
public object RdDensityTable {
    /** One row per component. */
    public val rows: List<RdDensityRow> =
        listOf(
            RdDensityRow(
                componentId = "primary-button",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "overflow-button",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "rail-item",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "bottom-bar-item",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "top-bar",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "section-header",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "list-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "tree-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "property-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "text-field",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "number-field",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "segmented-control",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "switch-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "slider-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "color-swatch",
                compactDp = 24.0,
                regularDp = 28.0,
                touchDp = 32.0,
            ),
            RdDensityRow(
                componentId = "token-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "chip",
                compactDp = 24.0,
                regularDp = 28.0,
                touchDp = 32.0,
            ),
            RdDensityRow(
                componentId = "badge",
                compactDp = 24.0,
                regularDp = 28.0,
                touchDp = 32.0,
            ),
            RdDensityRow(
                componentId = "status-line",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "empty-state",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "search-field",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "palette-tile",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "page-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "file-tab",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "code-line",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "target-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "readiness-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "history-row",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "canvas-frame",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "selection-outline",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "zoom-control",
                compactDp = 32.0,
                regularDp = 40.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "sheet",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "overflow-menu",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "tooltip",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "divider",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
            RdDensityRow(
                componentId = "focus-ring",
                compactDp = 48.0,
                regularDp = 48.0,
                touchDp = 48.0,
            ),
        )

    /** Row for [componentId], or null. */
    public fun forComponent(componentId: String): RdDensityRow? = rows.firstOrNull { it.componentId == componentId }

    /** Components missing a density row. */
    public fun missingComponents(): List<String> = RdComponents.all.map { it.id }.filter { forComponent(it) == null }

    /** Rows breaking monotonic growth. */
    public fun nonMonotonic(): List<RdDensityRow> = rows.filterNot { it.monotonic() }
}
