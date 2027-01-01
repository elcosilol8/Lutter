package dev.rotalex.lutter.editor.redesign

/**
 * One alignment for every surface.
 *
 * Labels start on one left edge, values share one column, row heights come
 * from density alone. Nothing centres itself inside a panel, nothing
 * right-aligns except numeric values in their column. The grid is computed
 * here so desktop and mobile cannot drift apart.
 */
public data class RdGridSpec(
    val gutterDp: Double,
    val labelColumnDp: Double,
    val valueColumnDp: Double,
    val columnGapDp: Double,
) {
    /** Total width the two columns plus gutters need. */
    public fun requiredWidthDp(): Double = gutterDp * 2 + labelColumnDp + columnGapDp + valueColumnDp

    /** Whether the grid fits [widthDp] without shrinking the value column. */
    public fun fits(widthDp: Double): Boolean = requiredWidthDp() <= widthDp

    /** Value column x offset from the surface left edge. */
    public fun valueColumnX(): Double = gutterDp + labelColumnDp + columnGapDp
}

/** Grid construction per form factor and pane width. */
public object RdAlignmentGrid {
    /** Baseline unit every row height and padding is a multiple of. */
    public const val BASELINE_DP: Double = 4.0

    /** Grid for a pane [paneWidthDp] wide at [density]. */
    public fun gridFor(
        paneWidthDp: Double,
        density: RdDensity,
    ): RdGridSpec {
        val gutter = density.gutterDp
        val label =
            when {
                paneWidthDp >= 320.0 -> 112.0
                paneWidthDp >= 260.0 -> 96.0
                else -> 80.0
            }
        val gap = 12.0
        val value = maxOf(72.0, paneWidthDp - gutter * 2 - label - gap)
        return RdGridSpec(gutter, label, value, gap)
    }

    /** Snaps [dp] to the baseline grid. */
    public fun snapToBaseline(dp: Double): Double = kotlin.math.round(dp / BASELINE_DP) * BASELINE_DP

    /** Whether [dp] already sits on the baseline grid. */
    public fun onBaseline(dp: Double): Boolean = kotlin.math.abs(dp - snapToBaseline(dp)) < 0.001

    /** Row top offset for the [index]-th row at [density], headers excluded. */
    public fun rowTopDp(
        index: Int,
        density: RdDensity,
    ): Double = index * density.rowHeightDp

    /** Indent for a tree row at [depth]; one step, capped so deep trees stay readable. */
    public fun treeIndentDp(depth: Int): Double = minOf(depth, 8) * 16.0

    /** Section header height at [density]; same rhythm as a row. */
    public fun sectionHeaderHeightDp(density: RdDensity): Double = density.rowHeightDp

    /** Hairline inset: dividers align with labels, never full-bleed inside panels. */
    public fun dividerInsetDp(density: RdDensity): Double = density.gutterDp
}
