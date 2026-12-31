package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Tool routing scores for MCP clients.
 *
 * When a request could be served by several tools, routing scores balance detail, speed,
 * safety and cost so the cheapest sufficient tool is suggested first.
 *
 * One weighted criterion used to score tool routing candidates.
 */
public data class DeepMcpRoutingCriterion(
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
public data class DeepMcpRoutingCandidate(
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
public data class DeepMcpRoutingContribution(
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
public data class DeepMcpRoutingScored(
    /** Scored candidate. */
    val candidate: DeepMcpRoutingCandidate,
    /** Total score between 0.0 and 100.0. */
    val score: Double,
    /** Letter grade derived from the score. */
    val grade: String,
    /** Per criterion contributions. */
    val contributions: List<DeepMcpRoutingContribution>,
) {
    /** Strongest contribution, or null when there are none. */
    public fun strongest(): DeepMcpRoutingContribution? = contributions.maxByOrNull { it.points }

    /** Weakest normalized criterion, or null when there are none. */
    public fun weakest(): DeepMcpRoutingContribution? = contributions.minByOrNull { it.normalized }
}

/**
 * Weighted scoring of candidate tools for a request.
 */
public object DeepMcpRoutingScorer {
    /** Scoring criteria, in declaration order. */
    public val criteria: List<DeepMcpRoutingCriterion> =
        listOf(
            DeepMcpRoutingCriterion(
                id = "detail",
                label = "Detail",
                description = "How much detail the result contains.",
                weight = 2.5,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepMcpRoutingCriterion(
                id = "speed",
                label = "Speed",
                description = "How fast the tool typically answers.",
                weight = 2.0,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepMcpRoutingCriterion(
                id = "safety",
                label = "Safety",
                description = "How safe the tool is to call speculatively.",
                weight = 2.0,
                minValue = 1.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepMcpRoutingCriterion(
                id = "generation-power",
                label = "Generation power",
                description = "Ability to produce generated code.",
                weight = 2.0,
                minValue = 0.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepMcpRoutingCriterion(
                id = "diagnostic-depth",
                label = "Diagnostic depth",
                description = "Depth of diagnostic explanation.",
                weight = 1.5,
                minValue = 0.0,
                maxValue = 10.0,
                higherIsBetter = true,
                unit = "points",
            ),
            DeepMcpRoutingCriterion(
                id = "cost-tokens",
                label = "Cost tokens",
                description = "Expected response cost in budget tokens.",
                weight = 2.0,
                minValue = 5.0,
                maxValue = 300.0,
                higherIsBetter = false,
                unit = "tokens",
            ),
            DeepMcpRoutingCriterion(
                id = "item-capacity",
                label = "Item capacity",
                description = "Items the tool can return in one call.",
                weight = 1.0,
                minValue = 5.0,
                maxValue = 200.0,
                higherIsBetter = true,
                unit = "items",
            ),
        )

    /** Candidates, in declaration order. */
    public val candidates: List<DeepMcpRoutingCandidate> =
        listOf(
            DeepMcpRoutingCandidate(
                id = "list-documents",
                title = "List Documents",
                summary = "Lists documents with screen and node counts.",
                tags = listOf("read", "list", "discovery"),
                values =
                    mapOf(
                        "detail" to 3.0,
                        "speed" to 10.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 1.0,
                        "cost-tokens" to 15.0,
                        "item-capacity" to 100.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "read-document",
                title = "Read Document",
                summary = "Returns the full document JSON and statistics.",
                tags = listOf("read", "document", "full"),
                values =
                    mapOf(
                        "detail" to 10.0,
                        "speed" to 7.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 2.0,
                        "cost-tokens" to 120.0,
                        "item-capacity" to 5.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "validate-document",
                title = "Validate Document",
                summary = "Typed diagnostics for structure, values and target fit.",
                tags = listOf("validate", "diagnostics"),
                values =
                    mapOf(
                        "detail" to 7.0,
                        "speed" to 8.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 8.0,
                        "cost-tokens" to 60.0,
                        "item-capacity" to 50.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "generate-code",
                title = "Generate Code",
                summary = "Generates code for one target and returns files inline.",
                tags = listOf("generate", "code", "target"),
                values =
                    mapOf(
                        "detail" to 9.0,
                        "speed" to 5.0,
                        "safety" to 9.0,
                        "generation-power" to 10.0,
                        "diagnostic-depth" to 3.0,
                        "cost-tokens" to 220.0,
                        "item-capacity" to 50.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "diagnose-document",
                title = "Diagnose Document",
                summary = "Health, backend availability, losses and label coverage.",
                tags = listOf("diagnose", "health", "losses"),
                values =
                    mapOf(
                        "detail" to 8.0,
                        "speed" to 6.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 10.0,
                        "cost-tokens" to 90.0,
                        "item-capacity" to 20.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "list-targets",
                title = "List Targets",
                summary = "Lists targets with language and backend registration.",
                tags = listOf("read", "targets", "discovery"),
                values =
                    mapOf(
                        "detail" to 3.0,
                        "speed" to 10.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 0.0,
                        "cost-tokens" to 10.0,
                        "item-capacity" to 20.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "describe-target",
                title = "Describe Target",
                summary = "Capabilities and limitations of one target.",
                tags = listOf("read", "targets", "detail"),
                values =
                    mapOf(
                        "detail" to 5.0,
                        "speed" to 10.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 2.0,
                        "cost-tokens" to 15.0,
                        "item-capacity" to 5.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "document-stats",
                title = "Document Stats",
                summary = "Node, screen and kind statistics for a document.",
                tags = listOf("read", "stats", "document"),
                values =
                    mapOf(
                        "detail" to 5.0,
                        "speed" to 9.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 2.0,
                        "cost-tokens" to 25.0,
                        "item-capacity" to 20.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "list-screens",
                title = "List Screens",
                summary = "Screens with node counts and route names.",
                tags = listOf("read", "screens", "list"),
                values =
                    mapOf(
                        "detail" to 4.0,
                        "speed" to 10.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 0.0,
                        "cost-tokens" to 20.0,
                        "item-capacity" to 100.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "search-nodes",
                title = "Search Nodes",
                summary = "Finds nodes by kind, text or property presence.",
                tags = listOf("search", "nodes", "find"),
                values =
                    mapOf(
                        "detail" to 6.0,
                        "speed" to 8.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 1.0,
                        "cost-tokens" to 40.0,
                        "item-capacity" to 200.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "list-kinds",
                title = "List Kinds",
                summary = "Node kind catalog by category with prop summaries.",
                tags = listOf("read", "kinds", "catalog"),
                values =
                    mapOf(
                        "detail" to 5.0,
                        "speed" to 10.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 1.0,
                        "cost-tokens" to 30.0,
                        "item-capacity" to 200.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "explain-diagnostic",
                title = "Explain Diagnostic",
                summary = "Explains one diagnostic code with fix guidance.",
                tags = listOf("diagnostics", "explain", "help"),
                values =
                    mapOf(
                        "detail" to 6.0,
                        "speed" to 10.0,
                        "safety" to 10.0,
                        "generation-power" to 0.0,
                        "diagnostic-depth" to 7.0,
                        "cost-tokens" to 18.0,
                        "item-capacity" to 5.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "compare-targets",
                title = "Compare Targets",
                summary = "Scores every target for one document side by side.",
                tags = listOf("analyze", "targets", "compare"),
                values =
                    mapOf(
                        "detail" to 8.0,
                        "speed" to 6.0,
                        "safety" to 10.0,
                        "generation-power" to 2.0,
                        "diagnostic-depth" to 6.0,
                        "cost-tokens" to 80.0,
                        "item-capacity" to 20.0,
                    ),
            ),
            DeepMcpRoutingCandidate(
                id = "export-bundle-plan",
                title = "Export Bundle Plan",
                summary = "Plans bundle contents, checksums and archive layout.",
                tags = listOf("export", "bundle", "plan"),
                values =
                    mapOf(
                        "detail" to 7.0,
                        "speed" to 5.0,
                        "safety" to 9.0,
                        "generation-power" to 6.0,
                        "diagnostic-depth" to 3.0,
                        "cost-tokens" to 100.0,
                        "item-capacity" to 50.0,
                    ),
            ),
        )

    /** Candidate with the given id, or null when unknown. */
    public fun candidateById(id: String): DeepMcpRoutingCandidate? = candidates.firstOrNull { it.id == id }

    /** Criterion with the given id, or null when unknown. */
    public fun criterionById(id: String): DeepMcpRoutingCriterion? = criteria.firstOrNull { it.id == id }

    /**
     * Normalizes a raw value to 0.0 through 1.0.
     *
     * Values outside the declared range clamp to the ends, and criteria
     * where lower is better are inverted after clamping.
     */
    public fun normalized(
        criterion: DeepMcpRoutingCriterion,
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
        candidate: DeepMcpRoutingCandidate,
        weightOverrides: Map<String, Double> = emptyMap(),
    ): DeepMcpRoutingScored {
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
                DeepMcpRoutingContribution(
                    criterionId = criterion.id,
                    rawValue = raw ?: criterion.minValue,
                    normalized = normalized,
                    weight = weight,
                    points = points,
                )
            }
        val total = contributions.sumOf { it.points }
        return DeepMcpRoutingScored(candidate, total, gradeFor(total), contributions)
    }

    /** Every candidate scored and ranked, best first, ties by title. */
    public fun rank(
        weightOverrides: Map<String, Double> = emptyMap(),
        minScore: Double = 0.0,
    ): List<DeepMcpRoutingScored> =
        candidates
            .map { score(it, weightOverrides) }
            .filter { it.score >= minScore }
            .sortedWith(
                compareByDescending<DeepMcpRoutingScored> { it.score }
                    .thenBy { it.candidate.title },
            )

    /** Best candidates, at most limit of them. */
    public fun top(limit: Int): List<DeepMcpRoutingScored> = if (limit <= 0) emptyList() else rank().take(limit)

    /** Ranked candidates carrying the given tag. */
    public fun rankedWithTag(tag: String): List<DeepMcpRoutingScored> = rank().filter { it.candidate.hasTag(tag) }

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
    public fun paretoFrontier(): List<DeepMcpRoutingCandidate> =
        candidates.filter { candidate ->
            candidates.none { other ->
                other.id != candidate.id && dominates(other, candidate)
            }
        }

    /** True when the first candidate dominates the second on all criteria. */
    public fun dominates(
        first: DeepMcpRoutingCandidate,
        second: DeepMcpRoutingCandidate,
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
