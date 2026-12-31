package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Target fit scoring for CLI recommendations.
 *
 * When a project has not chosen targets yet, the CLI scores delivery profiles against
 * reach, performance, reuse and cost criteria and explains the ranking instead of
 * guessing.
 *
 * One weighted criterion used to score target fit candidates.
 */
public data class DeepCliTargetFitCriterion(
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
public data class DeepCliTargetFitCandidate(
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
public data class DeepCliTargetFitContribution(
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
public data class DeepCliTargetFitScored(
    /** Scored candidate. */
    val candidate: DeepCliTargetFitCandidate,
    /** Total score between 0.0 and 100.0. */
    val score: Double,
    /** Letter grade derived from the score. */
    val grade: String,
    /** Per criterion contributions. */
    val contributions: List<DeepCliTargetFitContribution>,
) {
    /** Strongest contribution, or null when there are none. */
    public fun strongest(): DeepCliTargetFitContribution? = contributions.maxByOrNull { it.points }

    /** Weakest normalized criterion, or null when there are none. */
    public fun weakest(): DeepCliTargetFitContribution? = contributions.minByOrNull { it.normalized }
}

/**
 * Weighted scoring of target delivery profiles.
 */
public object DeepCliTargetFitScorer {
    /** Scoring criteria, in declaration order. */
    public val criteria: List<DeepCliTargetFitCriterion> =
        listOf(
            DeepCliTargetFitCriterion(
                id = "platform-reach",
                label = "Platform reach",
                description = "Platforms served by one codebase.",
                weight = 3.0,
                minValue = 1.0,
                maxValue = 6.0,
                higherIsBetter = true,
                unit = "platforms",
            ),
            DeepCliTargetFitCriterion(
                id = "performance",
                label = "Performance",
                description = "Runtime performance headroom score.",
                weight = 2.5,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepCliTargetFitCriterion(
                id = "native-feel",
                label = "Native feel",
                description = "How native the result feels per platform.",
                weight = 2.0,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepCliTargetFitCriterion(
                id = "code-reuse",
                label = "Code reuse",
                description = "Share of UI code reused across platforms.",
                weight = 2.5,
                minValue = 0.0,
                maxValue = 100.0,
                higherIsBetter = true,
                unit = "percent",
            ),
            DeepCliTargetFitCriterion(
                id = "hiring-pool",
                label = "Hiring pool",
                description = "Availability of developers for the stack.",
                weight = 1.5,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepCliTargetFitCriterion(
                id = "bundle-size",
                label = "Bundle size",
                description = "Typical added bundle size.",
                weight = 1.5,
                minValue = 1.0,
                maxValue = 80.0,
                higherIsBetter = false,
                unit = "MB",
            ),
            DeepCliTargetFitCriterion(
                id = "build-time",
                label = "Build time",
                description = "Typical clean build time.",
                weight = 1.0,
                minValue = 5.0,
                maxValue = 300.0,
                higherIsBetter = false,
                unit = "seconds",
            ),
            DeepCliTargetFitCriterion(
                id = "maturity",
                label = "Maturity",
                description = "Ecosystem maturity and tooling stability.",
                weight = 2.0,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
        )

    /** Candidates, in declaration order. */
    public val candidates: List<DeepCliTargetFitCandidate> =
        listOf(
            DeepCliTargetFitCandidate(
                id = "compose-mp",
                title = "Compose Multiplatform",
                summary = "Shared Kotlin UI across Android, iOS, desktop and web.",
                tags = listOf("kotlin", "shared", "native"),
                values =
                    mapOf(
                        "platform-reach" to 5.0,
                        "performance" to 9.0,
                        "native-feel" to 8.0,
                        "code-reuse" to 90.0,
                        "hiring-pool" to 6.0,
                        "bundle-size" to 18.0,
                        "build-time" to 120.0,
                        "maturity" to 7.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "flutter",
                title = "Flutter",
                summary = "Dart widget tree with its own rendering engine everywhere.",
                tags = listOf("dart", "shared", "material"),
                values =
                    mapOf(
                        "platform-reach" to 6.0,
                        "performance" to 8.0,
                        "native-feel" to 7.0,
                        "code-reuse" to 95.0,
                        "hiring-pool" to 7.0,
                        "bundle-size" to 22.0,
                        "build-time" to 90.0,
                        "maturity" to 9.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "react-native",
                title = "React Native",
                summary = "TypeScript components rendered through native views.",
                tags = listOf("typescript", "shared", "native"),
                values =
                    mapOf(
                        "platform-reach" to 4.0,
                        "performance" to 7.0,
                        "native-feel" to 8.0,
                        "code-reuse" to 85.0,
                        "hiring-pool" to 9.0,
                        "bundle-size" to 28.0,
                        "build-time" to 100.0,
                        "maturity" to 8.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "react-web",
                title = "React Web",
                summary = "Browser first React application with web tooling.",
                tags = listOf("typescript", "web", "browser"),
                values =
                    mapOf(
                        "platform-reach" to 2.0,
                        "performance" to 6.0,
                        "native-feel" to 4.0,
                        "code-reuse" to 70.0,
                        "hiring-pool" to 10.0,
                        "bundle-size" to 6.0,
                        "build-time" to 45.0,
                        "maturity" to 10.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "html-css",
                title = "HTML and CSS",
                summary = "Static markup and styles with no runtime framework.",
                tags = listOf("html", "css", "static"),
                values =
                    mapOf(
                        "platform-reach" to 2.0,
                        "performance" to 9.0,
                        "native-feel" to 3.0,
                        "code-reuse" to 60.0,
                        "hiring-pool" to 10.0,
                        "bundle-size" to 1.0,
                        "build-time" to 5.0,
                        "maturity" to 10.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "swiftui",
                title = "SwiftUI",
                summary = "Native Apple UI with declarative Swift views.",
                tags = listOf("swift", "apple", "native"),
                values =
                    mapOf(
                        "platform-reach" to 2.0,
                        "performance" to 10.0,
                        "native-feel" to 10.0,
                        "code-reuse" to 55.0,
                        "hiring-pool" to 6.0,
                        "bundle-size" to 4.0,
                        "build-time" to 80.0,
                        "maturity" to 8.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "android-xml",
                title = "Android XML",
                summary = "Classic Android views and XML layouts.",
                tags = listOf("android", "xml", "native"),
                values =
                    mapOf(
                        "platform-reach" to 1.0,
                        "performance" to 9.0,
                        "native-feel" to 9.0,
                        "code-reuse" to 40.0,
                        "hiring-pool" to 7.0,
                        "bundle-size" to 3.0,
                        "build-time" to 70.0,
                        "maturity" to 10.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "compose-flutter-dual",
                title = "Compose plus Flutter",
                summary = "Two shared stacks split by team familiarity per surface.",
                tags = listOf("kotlin", "dart", "dual"),
                values =
                    mapOf(
                        "platform-reach" to 6.0,
                        "performance" to 8.0,
                        "native-feel" to 8.0,
                        "code-reuse" to 75.0,
                        "hiring-pool" to 7.0,
                        "bundle-size" to 30.0,
                        "build-time" to 180.0,
                        "maturity" to 8.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "web-first-pwa",
                title = "Web First PWA",
                summary = "Installable web app wrapping the React web output.",
                tags = listOf("web", "pwa", "installable"),
                values =
                    mapOf(
                        "platform-reach" to 3.0,
                        "performance" to 6.0,
                        "native-feel" to 5.0,
                        "code-reuse" to 80.0,
                        "hiring-pool" to 9.0,
                        "bundle-size" to 8.0,
                        "build-time" to 50.0,
                        "maturity" to 8.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "native-pair",
                title = "Native Pair",
                summary = "Separate SwiftUI and Compose apps sharing only the document.",
                tags = listOf("swift", "kotlin", "native"),
                values =
                    mapOf(
                        "platform-reach" to 3.0,
                        "performance" to 10.0,
                        "native-feel" to 10.0,
                        "code-reuse" to 45.0,
                        "hiring-pool" to 6.0,
                        "bundle-size" to 7.0,
                        "build-time" to 160.0,
                        "maturity" to 9.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "html-plus-native-shell",
                title = "HTML plus Native Shell",
                summary = "Static web UI inside thin native shells per platform.",
                tags = listOf("html", "shell", "hybrid"),
                values =
                    mapOf(
                        "platform-reach" to 4.0,
                        "performance" to 6.0,
                        "native-feel" to 5.0,
                        "code-reuse" to 85.0,
                        "hiring-pool" to 9.0,
                        "bundle-size" to 12.0,
                        "build-time" to 60.0,
                        "maturity" to 7.0,
                    ),
            ),
            DeepCliTargetFitCandidate(
                id = "all-targets",
                title = "All Targets",
                summary = "Generate every target and ship per platform from one document.",
                tags = listOf("all", "shared", "maximal"),
                values =
                    mapOf(
                        "platform-reach" to 6.0,
                        "performance" to 8.0,
                        "native-feel" to 8.0,
                        "code-reuse" to 92.0,
                        "hiring-pool" to 5.0,
                        "bundle-size" to 40.0,
                        "build-time" to 300.0,
                        "maturity" to 6.0,
                    ),
            ),
        )

    /** Candidate with the given id, or null when unknown. */
    public fun candidateById(id: String): DeepCliTargetFitCandidate? = candidates.firstOrNull { it.id == id }

    /** Criterion with the given id, or null when unknown. */
    public fun criterionById(id: String): DeepCliTargetFitCriterion? = criteria.firstOrNull { it.id == id }

    /**
     * Normalizes a raw value to 0.0 through 1.0.
     *
     * Values outside the declared range clamp to the ends, and criteria
     * where lower is better are inverted after clamping.
     */
    public fun normalized(
        criterion: DeepCliTargetFitCriterion,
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
        candidate: DeepCliTargetFitCandidate,
        weightOverrides: Map<String, Double> = emptyMap(),
    ): DeepCliTargetFitScored {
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
                DeepCliTargetFitContribution(
                    criterionId = criterion.id,
                    rawValue = raw ?: criterion.minValue,
                    normalized = normalized,
                    weight = weight,
                    points = points,
                )
            }
        val total = contributions.sumOf { it.points }
        return DeepCliTargetFitScored(candidate, total, gradeFor(total), contributions)
    }

    /** Every candidate scored and ranked, best first, ties by title. */
    public fun rank(
        weightOverrides: Map<String, Double> = emptyMap(),
        minScore: Double = 0.0,
    ): List<DeepCliTargetFitScored> =
        candidates
            .map { score(it, weightOverrides) }
            .filter { it.score >= minScore }
            .sortedWith(
                compareByDescending<DeepCliTargetFitScored> { it.score }
                    .thenBy { it.candidate.title },
            )

    /** Best candidates, at most limit of them. */
    public fun top(limit: Int): List<DeepCliTargetFitScored> = if (limit <= 0) emptyList() else rank().take(limit)

    /** Ranked candidates carrying the given tag. */
    public fun rankedWithTag(tag: String): List<DeepCliTargetFitScored> = rank().filter { it.candidate.hasTag(tag) }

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
    public fun paretoFrontier(): List<DeepCliTargetFitCandidate> =
        candidates.filter { candidate ->
            candidates.none { other ->
                other.id != candidate.id && dominates(other, candidate)
            }
        }

    /** True when the first candidate dominates the second on all criteria. */
    public fun dominates(
        first: DeepCliTargetFitCandidate,
        second: DeepCliTargetFitCandidate,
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
