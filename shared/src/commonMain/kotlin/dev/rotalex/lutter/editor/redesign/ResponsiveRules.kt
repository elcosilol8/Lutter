package dev.rotalex.lutter.editor.redesign

/**
 * Responsive rules as a table, checked against [RdBreakpoints].
 *
 * The table is the contract a reviewer reads; the breakpoint functions
 * are the implementation. Tests assert they agree at every boundary, so
 * the documented behaviour cannot drift from the computed one.
 *
 * Layout behaviour for one width range.
 */
public data class RdResponsiveRule(
    val minWidthDp: Double,
    val maxWidthDp: Double,
    val arrangement: RdPaneArrangement,
    val density: RdDensity,
    val navigation: RdNavigationKind,
) {
    /** Whether [widthDp] falls in this range. */
    public fun contains(widthDp: Double): Boolean = widthDp in minWidthDp..maxWidthDp
}

/** The responsive table. */
public object RdResponsiveRules {
    /** Rules in ascending width order. */
    public val rules: List<RdResponsiveRule> =
        listOf(
            RdResponsiveRule(
                minWidthDp = 0.0,
                maxWidthDp = 599.0,
                arrangement = RdPaneArrangement.SINGLE_PANE,
                density = RdDensity.TOUCH,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdResponsiveRule(
                minWidthDp = 600.0,
                maxWidthDp = 899.0,
                arrangement = RdPaneArrangement.SINGLE_PANE_WITH_SHEET,
                density = RdDensity.TOUCH,
                navigation = RdNavigationKind.BOTTOM_BAR,
            ),
            RdResponsiveRule(
                minWidthDp = 900.0,
                maxWidthDp = 1239.0,
                arrangement = RdPaneArrangement.TWO_PANE,
                density = RdDensity.COMPACT,
                navigation = RdNavigationKind.RAIL,
            ),
            RdResponsiveRule(
                minWidthDp = 1240.0,
                maxWidthDp = 100000.0,
                arrangement = RdPaneArrangement.THREE_PANE,
                density = RdDensity.COMPACT,
                navigation = RdNavigationKind.RAIL,
            ),
        )

    /** Rule for [widthDp], or null outside every range. */
    public fun ruleFor(widthDp: Double): RdResponsiveRule? = rules.firstOrNull { it.contains(widthDp) }

    /** Whether the table agrees with the breakpoint functions at [widthDp]. */
    public fun agreesAt(widthDp: Double): Boolean {
        val rule = ruleFor(widthDp) ?: return false
        val factor = RdBreakpoints.formFactor(widthDp)
        return rule.arrangement == RdBreakpoints.arrangement(widthDp) &&
            rule.density == RdBreakpoints.density(factor)
    }

    /** Boundary widths where behaviour changes. */
    public fun boundaries(): List<Double> = rules.map { it.minWidthDp }.filter { it > 0.0 }
}
