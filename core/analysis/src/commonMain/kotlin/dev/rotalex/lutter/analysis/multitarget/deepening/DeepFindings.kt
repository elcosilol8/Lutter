package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/**
 * Severity of a deep static-analysis finding, ordered from advisory to blocking.
 */
public enum class DeepSeverity {
    INFO,
    WARNING,
    ERROR,
    CRITICAL,
    ;

    /**
     * Numeric weight used when a report is reduced to a single health score.
     */
    public val weight: Double
        get() =
            when (this) {
                INFO -> 1.0
                WARNING -> 4.0
                ERROR -> 12.0
                CRITICAL -> 30.0
            }

    /**
     * Stable lowercase slug used in serialized reports and suppressions.
     */
    public val slug: String get() = name.lowercase()

    /**
     * True when this severity should fail a continuous-integration gate.
     */
    public val blocksGate: Boolean get() = this == ERROR || this == CRITICAL

    public companion object {
        /**
         * Parses a slug or enum name, returning null for unknown input.
         */
        public fun parse(raw: String): DeepSeverity? =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }

        /**
         * The more severe of two severities.
         */
        public fun maxOf(
            first: DeepSeverity,
            second: DeepSeverity,
        ): DeepSeverity = if (first.ordinal >= second.ordinal) first else second
    }
}

/**
 * Family a deep finding belongs to; drives grouping and per-family budgets.
 */
public enum class DeepCategory {
    DEAD_CODE,
    REACHABILITY,
    DUPLICATION,
    COMPLEXITY,
    ACCESSIBILITY,
    PERFORMANCE,
    REFERENCES,
    INCREMENTAL,
    ;

    /**
     * Stable lowercase slug used in serialized reports.
     */
    public val slug: String get() = name.lowercase().replace('_', '-')

    /**
     * Human readable label for report headings.
     */
    public val label: String
        get() =
            when (this) {
                DEAD_CODE -> "Dead code"
                REACHABILITY -> "Reachability"
                DUPLICATION -> "Duplication"
                COMPLEXITY -> "Complexity"
                ACCESSIBILITY -> "Accessibility"
                PERFORMANCE -> "Performance"
                REFERENCES -> "References"
                INCREMENTAL -> "Incremental recomputation"
            }
}

/**
 * One static-analysis finding over the intermediate representation.
 *
 * [evidence] carries the measured values that justify the finding so a
 * reader never has to trust the message alone, and [score] is a
 * rule-specific magnitude in the closed range zero to one hundred.
 */
public data class DeepFinding(
    val ruleId: String,
    val category: DeepCategory,
    val severity: DeepSeverity,
    val message: String,
    val nodeId: MtId? = null,
    val screenId: MtId? = null,
    val componentId: MtId? = null,
    val path: String = "",
    val evidence: Map<String, String> = emptyMap(),
    val remediation: String = "",
    val score: Double = 0.0,
) {
    init {
        require(ruleId.isNotBlank()) { "ruleId must not be blank" }
        require(message.isNotBlank()) { "message must not be blank" }
    }

    /**
     * Score clamped to the documented zero to one hundred range.
     */
    val clampedScore: Double get() = min(100.0, max(0.0, score))

    /**
     * Weighted contribution of this finding to a report health deduction.
     */
    val weightedScore: Double get() = severity.weight * (0.25 + clampedScore / 100.0)

    /**
     * Identity used for baseline comparison: rule plus location, not message.
     */
    val baselineKey: String
        get() =
            ruleId + "|" + (screenId?.value ?: "-") + "|" +
                (componentId?.value ?: "-") + "|" + (nodeId?.value ?: "-") + "|" + path

    /**
     * One-line rendering suitable for terminal and continuous-integration logs.
     */
    public fun renderLine(): String {
        val location =
            when {
                path.isNotEmpty() -> path
                nodeId != null -> nodeId.value
                screenId != null -> screenId.value
                componentId != null -> componentId.value
                else -> "document"
            }
        return "[" + severity.slug + "] " + ruleId + " " + location + ": " + message
    }

    /**
     * Copy escalated to at least [floor] severity.
     */
    public fun escalatedTo(floor: DeepSeverity): DeepFinding = copy(severity = DeepSeverity.maxOf(severity, floor))

    /**
     * Copy with one evidence entry added or replaced.
     */
    public fun withEvidence(
        key: String,
        value: String,
    ): DeepFinding = copy(evidence = evidence + (key to value))
}

/**
 * A suppression rule silencing findings by rule, location or message fragment.
 *
 * A null field matches everything; a suppression with an expiry in the past
 * relative to the supplied clock no longer applies, so stale suppressions
 * resurface instead of hiding findings forever.
 */
public data class DeepSuppression(
    val ruleId: String? = null,
    val nodeId: MtId? = null,
    val screenId: MtId? = null,
    val pathPrefix: String? = null,
    val messageContains: String? = null,
    val reason: String = "",
    val expiresAtMs: Long = Long.MAX_VALUE,
) {
    /**
     * True when this suppression silences [finding] at [nowMs].
     */
    public fun matches(
        finding: DeepFinding,
        nowMs: Long,
    ): Boolean {
        if (nowMs > expiresAtMs) return false
        if (ruleId != null && ruleId != finding.ruleId) return false
        if (nodeId != null && nodeId != finding.nodeId) return false
        if (screenId != null && screenId != finding.screenId) return false
        if (pathPrefix != null && !finding.path.startsWith(pathPrefix)) return false
        if (messageContains != null &&
            !finding.message.contains(messageContains, ignoreCase = true)
        ) {
            return false
        }
        return true
    }

    /**
     * True when every matcher is empty, which would silence the whole report.
     */
    val isBlanket: Boolean
        get() =
            ruleId == null &&
                nodeId == null &&
                screenId == null &&
                pathPrefix == null &&
                messageContains == null
}

/**
 * Per-category allowance: findings beyond the budget fail the gate even when
 * each one individually is only a warning.
 */
public data class DeepBudget(
    val category: DeepCategory,
    val maxFindings: Int,
    val maxWeightedScore: Double = Double.MAX_VALUE,
) {
    init {
        require(maxFindings >= 0) { "maxFindings must not be negative" }
        require(maxWeightedScore >= 0.0) { "maxWeightedScore must not be negative" }
    }

    /**
     * True when [findings] of this category exceed either allowance.
     */
    public fun isExceededBy(findings: List<DeepFinding>): Boolean {
        val mine = findings.filter { it.category == category }
        if (mine.size > maxFindings) return true
        return mine.sumOf { it.weightedScore } > maxWeightedScore
    }

    /**
     * How many findings of this category remain within the count allowance.
     */
    public fun remaining(findings: List<DeepFinding>): Int =
        max(0, maxFindings - findings.count { it.category == category })
}

/**
 * Immutable collection of findings with grouping, scoring and rendering.
 */
public data class DeepReport(
    val findings: List<DeepFinding> = emptyList(),
    val suppressed: List<DeepFinding> = emptyList(),
    val analyzedNodes: Int = 0,
    val analyzedScreens: Int = 0,
) {
    /**
     * Findings at or above [severity].
     */
    public fun atLeast(severity: DeepSeverity): List<DeepFinding> =
        findings.filter { it.severity.ordinal >= severity.ordinal }

    /**
     * Findings of one category, in report order.
     */
    public fun ofCategory(category: DeepCategory): List<DeepFinding> = findings.filter { it.category == category }

    /**
     * Findings attached to one node.
     */
    public fun forNode(nodeId: MtId): List<DeepFinding> = findings.filter { it.nodeId == nodeId }

    /**
     * Findings attached to one screen.
     */
    public fun forScreen(screenId: MtId): List<DeepFinding> = findings.filter { it.screenId == screenId }

    /**
     * Count of findings per severity, including zero counts.
     */
    public fun countBySeverity(): Map<DeepSeverity, Int> =
        DeepSeverity.entries.associateWith { severity ->
            findings.count { it.severity == severity }
        }

    /**
     * Count of findings per category, including zero counts.
     */
    public fun countByCategory(): Map<DeepCategory, Int> =
        DeepCategory.entries.associateWith { category ->
            findings.count { it.category == category }
        }

    /**
     * Count of findings per rule identifier, most frequent first.
     */
    public fun countByRule(): List<Pair<String, Int>> =
        findings
            .groupingBy { it.ruleId }
            .eachCount()
            .entries
            .map { it.key to it.value }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })

    /**
     * Most severe finding present, or null for an empty report.
     */
    val worstSeverity: DeepSeverity?
        get() = findings.maxByOrNull { it.severity.ordinal }?.severity

    /**
     * True when any finding blocks a continuous-integration gate.
     */
    val blocksGate: Boolean get() = findings.any { it.severity.blocksGate }

    /**
     * Sum of weighted scores across all findings.
     */
    val totalWeightedScore: Double get() = findings.sumOf { it.weightedScore }

    /**
     * Health score from zero to one hundred; one hundred means no findings.
     *
     * The deduction is normalized by analyzed node count so a large document
     * is not punished merely for being large, with a floor denominator so a
     * tiny document with one critical finding still scores poorly.
     */
    val healthScore: Double
        get() {
            if (findings.isEmpty()) return 100.0
            val denominator = max(25.0, analyzedNodes.toDouble())
            val deduction = totalWeightedScore * 100.0 / denominator
            return min(100.0, max(0.0, 100.0 - deduction))
        }

    /**
     * Letter grade derived from [healthScore].
     */
    val grade: String
        get() =
            when {
                healthScore >= 95.0 -> "A"
                healthScore >= 85.0 -> "B"
                healthScore >= 70.0 -> "C"
                healthScore >= 50.0 -> "D"
                else -> "F"
            }

    /**
     * Findings sorted worst first: severity, then score, then rule and path.
     */
    public fun ranked(): List<DeepFinding> =
        findings.sortedWith(
            compareByDescending<DeepFinding> { it.severity.ordinal }
                .thenByDescending { it.clampedScore }
                .thenBy { it.ruleId }
                .thenBy { it.path },
        )

    /**
     * The [limit] worst findings, for summaries that must stay short.
     */
    public fun top(limit: Int): List<DeepFinding> = ranked().take(max(0, limit))

    /**
     * Report with suppressions applied; silenced findings move to [suppressed].
     *
     * Blanket suppressions are ignored unless [allowBlanket] is set, because
     * silencing everything is almost always a configuration mistake.
     */
    public fun applyingSuppressions(
        suppressions: List<DeepSuppression>,
        nowMs: Long,
        allowBlanket: Boolean = false,
    ): DeepReport {
        val active = suppressions.filter { allowBlanket || !it.isBlanket }
        val kept = mutableListOf<DeepFinding>()
        val silenced = suppressed.toMutableList()
        for (finding in findings) {
            if (active.any { it.matches(finding, nowMs) }) {
                silenced.add(finding)
            } else {
                kept.add(finding)
            }
        }
        return copy(findings = kept, suppressed = silenced)
    }

    /**
     * Categories whose budget is exceeded by this report.
     */
    public fun exceededBudgets(budgets: List<DeepBudget>): List<DeepBudget> =
        budgets.filter { it.isExceededBy(findings) }

    /**
     * True when the report passes severity and budget gates together.
     */
    public fun passesGate(budgets: List<DeepBudget> = emptyList()): Boolean =
        !blocksGate && exceededBudgets(budgets).isEmpty()

    /**
     * Merged report; analyzed counts take the maximum to avoid double counting
     * when several analyzers ran over the same document.
     */
    public operator fun plus(other: DeepReport): DeepReport =
        DeepReport(
            findings = findings + other.findings,
            suppressed = suppressed + other.suppressed,
            analyzedNodes = max(analyzedNodes, other.analyzedNodes),
            analyzedScreens = max(analyzedScreens, other.analyzedScreens),
        )

    /**
     * Report with duplicate baseline keys collapsed, keeping the worst copy.
     */
    public fun deduplicated(): DeepReport {
        val byKey = LinkedHashMap<String, DeepFinding>()
        for (finding in ranked()) {
            if (finding.baselineKey !in byKey) {
                byKey[finding.baselineKey] = finding
            }
        }
        return copy(findings = byKey.values.toList())
    }

    /**
     * Markdown rendering grouped by category, worst findings first.
     */
    public fun renderMarkdown(title: String = "Static analysis report"): String {
        val builder = StringBuilder()
        builder
            .append("# ")
            .append(title)
            .append('\n')
            .append('\n')
        builder.append("Health: ").append(formatOneDecimal(healthScore))
        builder.append(" (").append(grade).append("), ")
        builder.append(findings.size).append(" findings over ")
        builder.append(analyzedNodes).append(" nodes in ")
        builder.append(analyzedScreens).append(" screens.")
        if (suppressed.isNotEmpty()) {
            builder.append(' ').append(suppressed.size).append(" suppressed.")
        }
        builder.append('\n')
        for (category in DeepCategory.entries) {
            val mine = ranked().filter { it.category == category }
            if (mine.isEmpty()) continue
            builder.append('\n').append("## ").append(category.label)
            builder.append(" (").append(mine.size).append(")\n\n")
            for (finding in mine) {
                builder.append("- `").append(finding.ruleId).append("` ")
                builder.append(finding.renderLine().substringAfter(": "))
                if (finding.path.isNotEmpty()) {
                    builder.append(" at `").append(finding.path).append('`')
                }
                builder.append('\n')
                if (finding.evidence.isNotEmpty()) {
                    builder.append("  - Evidence: ")
                    builder.append(
                        finding.evidence.entries.joinToString(", ") { it.key + "=" + it.value },
                    )
                    builder.append('\n')
                }
                if (finding.remediation.isNotEmpty()) {
                    builder.append("  - Fix: ").append(finding.remediation).append('\n')
                }
            }
        }
        return builder.toString()
    }

    /**
     * JSON rendering with deterministic key order and escaped strings.
     */
    public fun renderJson(): String {
        val builder = StringBuilder()
        builder.append("{\"healthScore\":").append(formatOneDecimal(healthScore))
        builder.append(",\"grade\":\"").append(grade).append('"')
        builder.append(",\"analyzedNodes\":").append(analyzedNodes)
        builder.append(",\"analyzedScreens\":").append(analyzedScreens)
        builder.append(",\"findings\":[")
        ranked().forEachIndexed { index, finding ->
            if (index > 0) builder.append(',')
            builder.append("{\"ruleId\":\"").append(escapeJson(finding.ruleId)).append('"')
            builder.append(",\"category\":\"").append(finding.category.slug).append('"')
            builder.append(",\"severity\":\"").append(finding.severity.slug).append('"')
            builder.append(",\"message\":\"").append(escapeJson(finding.message)).append('"')
            builder.append(",\"path\":\"").append(escapeJson(finding.path)).append('"')
            builder.append(",\"score\":").append(formatOneDecimal(finding.clampedScore))
            builder.append(",\"evidence\":{")
            finding.evidence.entries.sortedBy { it.key }.forEachIndexed { entryIndex, entry ->
                if (entryIndex > 0) builder.append(',')
                builder.append('"').append(escapeJson(entry.key)).append("\":\"")
                builder.append(escapeJson(entry.value)).append('"')
            }
            builder.append("}}")
        }
        builder.append("]}")
        return builder.toString()
    }

    public companion object {
        /**
         * Empty report for a document of the given size.
         */
        public fun empty(
            analyzedNodes: Int = 0,
            analyzedScreens: Int = 0,
        ): DeepReport = DeepReport(analyzedNodes = analyzedNodes, analyzedScreens = analyzedScreens)
    }
}

/**
 * Difference between a baseline report and a current report.
 */
public data class DeepReportDiff(
    val added: List<DeepFinding>,
    val resolved: List<DeepFinding>,
    val unchanged: List<DeepFinding>,
    val healthDelta: Double,
) {
    /**
     * True when the current report introduced a gate-blocking finding.
     */
    val introducedBlocker: Boolean get() = added.any { it.severity.blocksGate }

    /**
     * True when nothing was added and health did not regress.
     */
    val isImprovementOrEqual: Boolean get() = added.isEmpty() && healthDelta >= 0.0

    /**
     * One-line summary of the movement between the two reports.
     */
    public fun summary(): String =
        "+" + added.size + " new, -" + resolved.size + " resolved, " +
            unchanged.size + " unchanged, health " +
            (if (healthDelta >= 0.0) "+" else "") + formatOneDecimal(healthDelta)
}

/**
 * Baseline comparison and trend helpers for deep reports.
 */
public object DeepReportComparison {
    /**
     * Compares [current] against [baseline] by baseline key.
     */
    public fun diff(
        baseline: DeepReport,
        current: DeepReport,
    ): DeepReportDiff {
        val baselineKeys = baseline.findings.map { it.baselineKey }.toSet()
        val currentKeys = current.findings.map { it.baselineKey }.toSet()
        return DeepReportDiff(
            added = current.findings.filter { it.baselineKey !in baselineKeys },
            resolved = baseline.findings.filter { it.baselineKey !in currentKeys },
            unchanged = current.findings.filter { it.baselineKey in baselineKeys },
            healthDelta = current.healthScore - baseline.healthScore,
        )
    }

    /**
     * Findings present in every report of [reports], by baseline key.
     */
    public fun persistent(reports: List<DeepReport>): List<DeepFinding> {
        if (reports.isEmpty()) return emptyList()
        var common =
            reports
                .first()
                .findings
                .map { it.baselineKey }
                .toSet()
        for (report in reports.drop(1)) {
            common = common intersect report.findings.map { it.baselineKey }.toSet()
        }
        return reports.last().findings.filter { it.baselineKey in common }
    }

    /**
     * Least-squares slope of health scores over report index; positive improves.
     */
    public fun healthTrend(reports: List<DeepReport>): Double {
        if (reports.size < 2) return 0.0
        val count = reports.size.toDouble()
        val meanX = (reports.size - 1) / 2.0
        val meanY = reports.sumOf { it.healthScore } / count
        var numerator = 0.0
        var denominator = 0.0
        reports.forEachIndexed { index, report ->
            val dx = index - meanX
            numerator += dx * (report.healthScore - meanY)
            denominator += dx * dx
        }
        return if (denominator == 0.0) 0.0 else numerator / denominator
    }

    /**
     * Rule identifiers whose finding count grew between two reports.
     */
    public fun growingRules(
        baseline: DeepReport,
        current: DeepReport,
    ): List<String> {
        val before = baseline.findings.groupingBy { it.ruleId }.eachCount()
        val after = current.findings.groupingBy { it.ruleId }.eachCount()
        return after.entries
            .filter { it.value > (before[it.key] ?: 0) }
            .sortedByDescending { it.value - (before[it.key] ?: 0) }
            .map { it.key }
    }
}

/**
 * Formats a number with one decimal place, locale independent.
 */
public fun formatOneDecimal(value: Double): String {
    val rounded = round(value * 10.0) / 10.0
    val whole = rounded.toLong()
    val fraction = round((rounded - whole) * 10.0).toLong()
    val sign = if (rounded < 0.0 && whole == 0L) "-" else ""
    return sign + whole.toString() + "." + fraction.toString().trimStart('-')
}

/**
 * Escapes a string for inclusion in JSON output.
 */
public fun escapeJson(raw: String): String {
    val builder = StringBuilder(raw.length)
    for (ch in raw) {
        when (ch) {
            '"' -> {
                builder.append("\\\"")
            }

            '\\' -> {
                builder.append("\\\\")
            }

            '\n' -> {
                builder.append("\\n")
            }

            '\r' -> {
                builder.append("\\r")
            }

            '\t' -> {
                builder.append("\\t")
            }

            else -> {
                if (ch.code < 0x20) {
                    builder.append("\\u")
                    builder.append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    builder.append(ch)
                }
            }
        }
    }
    return builder.toString()
}
