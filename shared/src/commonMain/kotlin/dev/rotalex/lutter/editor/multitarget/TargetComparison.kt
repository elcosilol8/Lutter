package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Side-by-side target comparison for one document (idea 41): predicted
 * losses, fidelity, coverage and preview kind per target, ranked so the
 * user can pick a primary target with evidence instead of guessing.
 */
public data class MtTargetComparisonRow(
    val target: MtTarget,
    val label: String,
    val predictedLosses: Int,
    val unsupportedCount: Int,
    val fidelity: Double,
    val kindCoverage: Double,
    val propCoverage: Double,
    val previewKind: MtPreviewKind,
    val hasLivePreview: Boolean,
) {
    /** Overall score 0 to 1 weighting fidelity most. */
    val score: Double
        get() = fidelity * 0.6 + kindCoverage * 0.25 + propCoverage * 0.15

    public fun describe(): String =
        label + ": " + predictedLosses.toString() + " losses, fidelity " +
            mtFormatNumber(fidelity * 100.0) + "%"
}

/** Comparison table across targets for a document. */
public data class MtTargetComparison(
    val rows: List<MtTargetComparisonRow>,
) {
    /** Rows ranked by score, best first. */
    val ranked: List<MtTargetComparisonRow>
        get() = rows.sortedByDescending { it.score }

    val best: MtTargetComparisonRow? get() = ranked.firstOrNull()
    val worst: MtTargetComparisonRow? get() = ranked.lastOrNull()

    public fun rowFor(target: MtTarget): MtTargetComparisonRow? = rows.firstOrNull { it.target == target }

    /** Targets with zero predicted losses for this document. */
    public fun losslessTargets(): List<MtTarget> = rows.filter { it.predictedLosses == 0 }.map { it.target }

    /** Targets that cannot render some node at all. */
    public fun blockingTargets(): List<MtTarget> = rows.filter { it.unsupportedCount > 0 }.map { it.target }

    public companion object {
        /** Builds the comparison from predicted losses. */
        public fun of(
            document: MtDocument,
            targets: List<MtTarget> = MtTarget.entries,
        ): MtTargetComparison {
            val scan = mtScanDocument(document)
            val board = MtLossBoard().refreshPredictions(document, targets)
            val rows =
                targets.map { target ->
                    val losses = board.lossesFor(target)
                    MtTargetComparisonRow(
                        target = target,
                        label = MtTargetCatalog.label(target),
                        predictedLosses = losses.size,
                        unsupportedCount =
                            losses.count {
                                it.category == MtLossCategory.UNSUPPORTED_KIND
                            },
                        fidelity = board.fidelity(target, scan.nodeCount),
                        kindCoverage = MtCapabilityMatrix.coverage(target),
                        propCoverage = MtPropMatrix.coverage(target),
                        previewKind = MtTargetCatalog.profile(target).previewKind,
                        hasLivePreview =
                            MtTargetCatalog
                                .profile(target)
                                .hasLivePreview,
                    )
                }
            return MtTargetComparison(rows)
        }
    }
}

/**
 * Recommendation logic: given document usage and whether live preview is
 * required, suggests a primary target and explains the trade-off.
 */
public data class MtTargetRecommendation(
    val target: MtTarget,
    val reason: String,
    val alternatives: List<MtTarget>,
)

public fun mtRecommendTarget(
    document: MtDocument,
    requireLivePreview: Boolean = false,
    preferred: MtTarget? = null,
): MtTargetRecommendation {
    val comparison = MtTargetComparison.of(document)
    val candidates =
        comparison.ranked.filter {
            !requireLivePreview || it.hasLivePreview
        }
    val best = candidates.firstOrNull() ?: comparison.ranked.first()
    val chosen =
        if (preferred != null &&
            comparison.rowFor(preferred)?.unsupportedCount == 0
        ) {
            comparison.rowFor(preferred) ?: best
        } else {
            best
        }
    val reason =
        when {
            chosen.predictedLosses == 0 -> {
                chosen.label + " renders this document without losses"
            }

            chosen.unsupportedCount == 0 -> {
                chosen.label + " renders every node, with " +
                    chosen.predictedLosses.toString() + " approximations"
            }

            else -> {
                chosen.label + " has the fewest losses but " +
                    chosen.unsupportedCount.toString() +
                    " nodes cannot render"
            }
        }
    return MtTargetRecommendation(
        target = chosen.target,
        reason = reason,
        alternatives =
            candidates
                .filter { it.target != chosen.target }
                .take(2)
                .map { it.target },
    )
}

/**
 * Migration estimate between two targets: nodes and props that change
 * support level, grouped by direction, for planning a target switch.
 */
public data class MtMigrationEstimate(
    val from: MtTarget,
    val to: MtTarget,
    val improvedKinds: List<String>,
    val regressedKinds: List<String>,
    val unchangedKinds: Int,
    val regressedProps: List<String>,
) {
    val isUpgrade: Boolean
        get() = regressedKinds.isEmpty() && improvedKinds.isNotEmpty()
    val isDowngrade: Boolean
        get() = improvedKinds.isEmpty() && regressedKinds.isNotEmpty()

    public fun describe(): String =
        MtTargetCatalog.shortLabel(from) + " to " +
            MtTargetCatalog.shortLabel(to) + ": " +
            improvedKinds.size.toString() + " kinds improve, " +
            regressedKinds.size.toString() + " regress"
}

/** Estimates migration impact using only kinds and props the document uses. */
public fun mtMigrationEstimate(
    document: MtDocument,
    from: MtTarget,
    to: MtTarget,
): MtMigrationEstimate {
    val scan = mtScanDocument(document)
    val improved = mutableListOf<String>()
    val regressed = mutableListOf<String>()
    var unchanged = 0
    for (kind in scan.usedKinds) {
        val before = MtCapabilityMatrix.support(from, kind).lossRank
        val after = MtCapabilityMatrix.support(to, kind).lossRank
        when {
            after < before -> improved.add(kind)
            after > before -> regressed.add(kind)
            else -> unchanged++
        }
    }
    val regressedProps =
        scan.usedProps
            .filter { prop ->
                MtPropMatrix.support(to, prop).lossRank >
                    MtPropMatrix.support(from, prop).lossRank
            }.sorted()
    return MtMigrationEstimate(
        from = from,
        to = to,
        improvedKinds = improved.sorted(),
        regressedKinds = regressed.sorted(),
        unchangedKinds = unchanged,
        regressedProps = regressedProps,
    )
}
