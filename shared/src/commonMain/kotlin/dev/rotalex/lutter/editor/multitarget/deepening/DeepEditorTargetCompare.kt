package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Target comparison scoring for editor presentation.
 *
 * The compare view ranks targets for the current document by fidelity, preview speed,
 * losses, warnings and reach, with contributions the panel can explain line by line.
 *
 * One weighted criterion used to score target comparison candidates.
 */
public data class DeepEditorCompareCriterion(
    /** Stable kebab-case criterion identifier. */
    val id: String,
    /** Display label. */
    val label: String,
    /** What the criterion measures. */
    val description: String,
    /** Relative weight; larger means more influence. */
    val weight: Double,
    /** Worst expected raw value. */
    val minValue: Double,
    /** Best expected raw value before direction. */
    val maxValue: Double,
    /** True when larger raw values score higher. */
    val higherIsBetter: Boolean,
    /** Unit of the raw value. */
    val unit: String,
)

/** One candidate scored against every criterion. */
public data class DeepEditorCompareCandidate(
    /** Stable kebab-case candidate identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** Raw value per criterion id. */
    val values: Map<String, Double>,
) {
    /** Raw value for a criterion, or null when missing. */
    public fun value(criterionId: String): Double? = values[criterionId]

    /** True when the candidate carries the given tag. */
    public fun hasTag(tag: String): Boolean = tags.any { it.equals(tag, ignoreCase = true) }
}

/** Score contribution of one criterion for one candidate. */
public data class DeepEditorCompareContribution(
    /** Criterion that contributed. */
    val criterionId: String,
    /** Raw candidate value. */
    val rawValue: Double,
    /** Normalized value between 0.0 and 1.0. */
    val normalized: Double,
    /** Weight applied. */
    val weight: Double,
    /** Points contributed to the 0 to 100 score. */
    val points: Double,
)

/** Candidate with its total score, grade and contributions. */
public data class DeepEditorCompareScored(
    /** Scored candidate. */
    val candidate: DeepEditorCompareCandidate,
    /** Total score between 0.0 and 100.0. */
    val score: Double,
    /** Letter grade derived from the score. */
    val grade: String,
    /** Per criterion contributions. */
    val contributions: List<DeepEditorCompareContribution>,
) {
    /** Strongest contribution, or null when there are none. */
    public fun strongest(): DeepEditorCompareContribution? = contributions.maxByOrNull { it.points }

    /** Weakest normalized criterion, or null when there are none. */
    public fun weakest(): DeepEditorCompareContribution? = contributions.minByOrNull { it.normalized }
}

/**
 * Weighted scoring of targets for the current document.
 */
public object DeepEditorCompareScorer {
    /** Scoring criteria, in declaration order. */
    public val criteria: List<DeepEditorCompareCriterion> =
        listOf(
            DeepEditorCompareCriterion(
                id = "fidelity",
                label = "Fidelity",
                description = "Visual fidelity to the designed document.",
                weight = 3.0,
                minValue = 0.0,
                maxValue = 100.0,
                higherIsBetter = true,
                unit = "percent",
            ),
            DeepEditorCompareCriterion(
                id = "preview-speed",
                label = "Preview speed",
                description = "How fast the preview re-renders.",
                weight = 1.5,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepEditorCompareCriterion(
                id = "loss-count",
                label = "Loss count",
                description = "Declared fidelity losses for this document.",
                weight = 2.5,
                minValue = 0.0,
                maxValue = 40.0,
                higherIsBetter = false,
                unit = "losses",
            ),
            DeepEditorCompareCriterion(
                id = "warning-count",
                label = "Warning count",
                description = "Warnings raised for this document.",
                weight = 1.5,
                minValue = 0.0,
                maxValue = 60.0,
                higherIsBetter = false,
                unit = "warnings",
            ),
            DeepEditorCompareCriterion(
                id = "platform-reach",
                label = "Platform reach",
                description = "Platforms served by this target.",
                weight = 2.0,
                minValue = 1.0,
                maxValue = 6.0,
                higherIsBetter = true,
                unit = "platforms",
            ),
            DeepEditorCompareCriterion(
                id = "output-size",
                label = "Output size",
                description = "Typical generated output size.",
                weight = 1.0,
                minValue = 10.0,
                maxValue = 2000.0,
                higherIsBetter = false,
                unit = "KB",
            ),
        )

    /** Candidates, in declaration order. */
    public val candidates: List<DeepEditorCompareCandidate> =
        listOf(
            DeepEditorCompareCandidate(
                id = "compose-mp",
                title = "Compose Multiplatform",
                summary = "Shared Kotlin UI with live canvas preview.",
                tags = listOf("kotlin", "live", "shared"),
                values =
                    mapOf(
                        "fidelity" to 96.0,
                        "preview-speed" to 9.0,
                        "loss-count" to 2.0,
                        "warning-count" to 3.0,
                        "platform-reach" to 5.0,
                        "output-size" to 420.0,
                    ),
            ),
            DeepEditorCompareCandidate(
                id = "flutter",
                title = "Flutter",
                summary = "Dart widget tree with emulated material rendering.",
                tags = listOf("dart", "material", "shared"),
                values =
                    mapOf(
                        "fidelity" to 93.0,
                        "preview-speed" to 8.0,
                        "loss-count" to 4.0,
                        "warning-count" to 5.0,
                        "platform-reach" to 6.0,
                        "output-size" to 380.0,
                    ),
            ),
            DeepEditorCompareCandidate(
                id = "react-native",
                title = "React Native",
                summary = "TypeScript components through native views.",
                tags = listOf("typescript", "native", "shared"),
                values =
                    mapOf(
                        "fidelity" to 90.0,
                        "preview-speed" to 7.0,
                        "loss-count" to 6.0,
                        "warning-count" to 8.0,
                        "platform-reach" to 4.0,
                        "output-size" to 350.0,
                    ),
            ),
            DeepEditorCompareCandidate(
                id = "react-web",
                title = "React Web",
                summary = "Browser React rendering with DOM preview.",
                tags = listOf("typescript", "web", "dom"),
                values =
                    mapOf(
                        "fidelity" to 92.0,
                        "preview-speed" to 9.0,
                        "loss-count" to 5.0,
                        "warning-count" to 4.0,
                        "platform-reach" to 2.0,
                        "output-size" to 300.0,
                    ),
            ),
            DeepEditorCompareCandidate(
                id = "html-css",
                title = "HTML and CSS",
                summary = "Static markup with exact DOM preview.",
                tags = listOf("html", "css", "static"),
                values =
                    mapOf(
                        "fidelity" to 94.0,
                        "preview-speed" to 10.0,
                        "loss-count" to 7.0,
                        "warning-count" to 2.0,
                        "platform-reach" to 2.0,
                        "output-size" to 120.0,
                    ),
            ),
            DeepEditorCompareCandidate(
                id = "swiftui",
                title = "SwiftUI",
                summary = "Native Apple rendering with static approximation.",
                tags = listOf("swift", "apple", "native"),
                values =
                    mapOf(
                        "fidelity" to 95.0,
                        "preview-speed" to 5.0,
                        "loss-count" to 3.0,
                        "warning-count" to 4.0,
                        "platform-reach" to 2.0,
                        "output-size" to 310.0,
                    ),
            ),
            DeepEditorCompareCandidate(
                id = "android-xml",
                title = "Android XML",
                summary = "Classic Android views with static approximation.",
                tags = listOf("android", "xml", "native"),
                values =
                    mapOf(
                        "fidelity" to 88.0,
                        "preview-speed" to 5.0,
                        "loss-count" to 8.0,
                        "warning-count" to 9.0,
                        "platform-reach" to 1.0,
                        "output-size" to 460.0,
                    ),
            ),
        )

    /** Candidate with the given id, or null when unknown. */
    public fun candidateById(id: String): DeepEditorCompareCandidate? = candidates.firstOrNull { it.id == id }

    /** Criterion with the given id, or null when unknown. */
    public fun criterionById(id: String): DeepEditorCompareCriterion? = criteria.firstOrNull { it.id == id }

    /**
     * Normalizes a raw value to 0.0 through 1.0.
     *
     * Values outside the declared range clamp to the ends, and criteria
     * where lower is better are inverted after clamping.
     */
    public fun normalized(
        criterion: DeepEditorCompareCriterion,
        value: Double,
    ): Double {
        val span = criterion.maxValue - criterion.minValue
        if (span <= 0.0) return 0.0
        val ratio = ((value - criterion.minValue) / span).coerceIn(0.0, 1.0)
        return if (criterion.higherIsBetter) ratio else 1.0 - ratio
    }

    /** Letter grade for a 0 to 100 score. */
    public fun gradeFor(score: Double): String =
        when {
            score >= 85.0 -> "A"
            score >= 70.0 -> "B"
            score >= 55.0 -> "C"
            score >= 40.0 -> "D"
            else -> "E"
        }

    /**
     * Scores one candidate, optionally overriding criterion weights.
     *
     * Missing values count as the worst normalized result so incomplete
     * candidates cannot win by omission. Contributions always sum to the
     * total score.
     */
    public fun score(
        candidate: DeepEditorCompareCandidate,
        weightOverrides: Map<String, Double> = emptyMap(),
    ): DeepEditorCompareScored {
        val weights =
            criteria.associate { criterion ->
                criterion.id to
                    (weightOverrides[criterion.id] ?: criterion.weight)
                        .coerceAtLeast(0.0)
            }
        val totalWeight = weights.values.sum()
        val contributions =
            criteria.map { criterion ->
                val raw = candidate.values[criterion.id]
                val normalized = if (raw == null) 0.0 else normalized(criterion, raw)
                val weight = weights[criterion.id] ?: 0.0
                val points =
                    if (totalWeight <= 0.0) {
                        0.0
                    } else {
                        normalized * weight / totalWeight * 100.0
                    }
                DeepEditorCompareContribution(
                    criterionId = criterion.id,
                    rawValue = raw ?: criterion.minValue,
                    normalized = normalized,
                    weight = weight,
                    points = points,
                )
            }
        val total = contributions.sumOf { it.points }
        return DeepEditorCompareScored(candidate, total, gradeFor(total), contributions)
    }

    /** Every candidate scored and ranked, best first, ties by title. */
    public fun rank(
        weightOverrides: Map<String, Double> = emptyMap(),
        minScore: Double = 0.0,
    ): List<DeepEditorCompareScored> =
        candidates
            .map { score(it, weightOverrides) }
            .filter { it.score >= minScore }
            .sortedWith(
                compareByDescending<DeepEditorCompareScored> { it.score }
                    .thenBy { it.candidate.title },
            )

    /** Best candidates, at most limit of them. */
    public fun top(limit: Int): List<DeepEditorCompareScored> = if (limit <= 0) emptyList() else rank().take(limit)

    /** Ranked candidates carrying the given tag. */
    public fun rankedWithTag(tag: String): List<DeepEditorCompareScored> = rank().filter { it.candidate.hasTag(tag) }

    /** Human readable explanation of one candidate score. */
    public fun explain(candidateId: String): String {
        val candidate =
            candidateById(candidateId)
                ?: return "Unknown candidate: " + candidateId
        val scored = score(candidate)
        val lines = mutableListOf<String>()
        lines += candidate.title + ": " + formatScore(scored.score) +
            " (" + scored.grade + ")"
        lines += candidate.summary
        for (contribution in scored.contributions.sortedByDescending { it.points }) {
            val criterion = criterionById(contribution.criterionId)
            val label = criterion?.label ?: contribution.criterionId
            val unit = criterion?.unit ?: ""
            lines += "  " + label + ": " + contribution.rawValue + " " + unit +
                " -> " + formatScore(contribution.points) + " points"
        }
        scored.weakest()?.let { weakest ->
            lines += "Weakest: " + (
                criterionById(weakest.criterionId)?.label
                    ?: weakest.criterionId
            )
        }
        return lines.joinToString("\n")
    }

    /**
     * Candidates that no other candidate beats on every criterion.
     *
     * Comparison uses normalized values, so direction is already applied.
     */
    public fun paretoFrontier(): List<DeepEditorCompareCandidate> =
        candidates.filter { candidate ->
            candidates.none { other ->
                other.id != candidate.id && dominates(other, candidate)
            }
        }

    /** True when the first candidate dominates the second on all criteria. */
    public fun dominates(
        first: DeepEditorCompareCandidate,
        second: DeepEditorCompareCandidate,
    ): Boolean {
        var strictlyBetter = false
        for (criterion in criteria) {
            val firstValue = first.values[criterion.id]?.let { normalized(criterion, it) } ?: 0.0
            val secondValue = second.values[criterion.id]?.let { normalized(criterion, it) } ?: 0.0
            if (firstValue < secondValue) return false
            if (firstValue > secondValue) strictlyBetter = true
        }
        return strictlyBetter
    }

    /** Per criterion comparison lines between two candidates. */
    public fun compare(
        firstId: String,
        secondId: String,
    ): List<String> {
        val first = candidateById(firstId) ?: return listOf("Unknown candidate: " + firstId)
        val second = candidateById(secondId) ?: return listOf("Unknown candidate: " + secondId)
        val lines = mutableListOf<String>()
        lines += first.title + " vs " + second.title
        for (criterion in criteria) {
            val firstRaw = first.values[criterion.id]
            val secondRaw = second.values[criterion.id]
            val firstNorm = firstRaw?.let { normalized(criterion, it) } ?: 0.0
            val secondNorm = secondRaw?.let { normalized(criterion, it) } ?: 0.0
            val winner =
                when {
                    firstNorm > secondNorm -> first.title
                    secondNorm > firstNorm -> second.title
                    else -> "tie"
                }
            lines += criterion.label + ": " + firstRaw + " vs " + secondRaw +
                " " + criterion.unit + " -> " + winner
        }
        lines += "Score: " + formatScore(score(first).score) + " vs " +
            formatScore(score(second).score)
        return lines
    }

    /**
     * Rank changes caused by scaling one criterion weight.
     *
     * Returns one line per candidate whose rank moves, which shows how
     * sensitive the ranking is to that criterion.
     */
    public fun sensitivity(
        criterionId: String,
        factor: Double,
    ): List<String> {
        val criterion =
            criterionById(criterionId)
                ?: return listOf("Unknown criterion: " + criterionId)
        val baseRanks =
            rank()
                .withIndex()
                .associate { it.value.candidate.id to it.index + 1 }
        val adjusted = rank(mapOf(criterionId to criterion.weight * factor))
        val lines = mutableListOf<String>()
        for ((index, scored) in adjusted.withIndex()) {
            val baseRank = baseRanks[scored.candidate.id] ?: continue
            val newRank = index + 1
            if (baseRank != newRank) {
                lines += scored.candidate.id + ": rank " + baseRank + " -> " + newRank
            }
        }
        return lines
    }

    /** Average normalized value per criterion across candidates. */
    public fun criterionAverages(): Map<String, Double> =
        criteria.associate { criterion ->
            val values =
                candidates.mapNotNull { candidate ->
                    candidate.values[criterion.id]?.let { normalized(criterion, it) }
                }
            criterion.id to if (values.isEmpty()) 0.0 else values.average()
        }

    /**
     * Structural problems in criteria and candidate data.
     *
     * Checks duplicate ids, positive weights, sane ranges, complete
     * candidate values and values inside declared ranges.
     */
    public fun validate(): List<String> {
        val problems = mutableListOf<String>()
        val criterionIds = mutableSetOf<String>()
        for (criterion in criteria) {
            if (!criterionIds.add(criterion.id)) {
                problems += "Duplicate criterion: " + criterion.id
            }
            if (criterion.weight <= 0.0) problems += "Non positive weight: " + criterion.id
            if (criterion.minValue >= criterion.maxValue) {
                problems += "Inverted range: " + criterion.id
            }
            if (criterion.description.isBlank()) {
                problems += "Criterion without description: " + criterion.id
            }
        }
        val candidateIds = mutableSetOf<String>()
        for (candidate in candidates) {
            if (!candidateIds.add(candidate.id)) {
                problems += "Duplicate candidate: " + candidate.id
            }
            if (candidate.summary.length < 16) {
                problems += "Summary too short: " + candidate.id
            }
            for (criterion in criteria) {
                val value = candidate.values[criterion.id]
                if (value == null) {
                    problems += "Missing " + criterion.id + " for " + candidate.id
                } else if (value < criterion.minValue || value > criterion.maxValue) {
                    problems += "Value out of range for " + candidate.id +
                        " on " + criterion.id + ": " + value
                }
            }
            for (key in candidate.values.keys) {
                if (key !in criterionIds) {
                    problems += "Unknown criterion " + key + " for " + candidate.id
                }
            }
        }
        return problems
    }

    private fun formatScore(value: Double): String {
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        return rounded.toString()
    }
}
