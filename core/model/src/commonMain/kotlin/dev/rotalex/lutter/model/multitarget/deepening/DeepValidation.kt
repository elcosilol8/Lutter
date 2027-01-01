package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId

/**
 * Options controlling a validation run.
 */
public data class DeepValidationOptions(
    val minSeverity: DeepSeverity = DeepSeverity.INFO,
    val categories: Set<DeepRuleCategory> = DeepRuleCategory.entries.toSet(),
    val disabledCodes: Set<String> = emptySet(),
    val suppressedPaths: Set<String> = emptySet(),
    val maxFindings: Int = Int.MAX_VALUE,
)

/**
 * Aggregated outcome of a validation run.
 */
public data class DeepValidationReport(
    val findings: List<DeepFinding>,
    val rulesRun: Int,
    val nodesChecked: Int,
) {
    /**
     * Error findings only.
     */
    val errors: List<DeepFinding> get() = findings.filter { it.severity == DeepSeverity.ERROR }

    /**
     * Warning findings only.
     */
    val warnings: List<DeepFinding> get() = findings.filter { it.severity == DeepSeverity.WARNING }

    /**
     * True when no error findings exist.
     */
    val passed: Boolean get() = errors.isEmpty()

    /**
     * Findings grouped by rule code.
     */
    public fun byCode(): Map<String, List<DeepFinding>> = findings.groupBy { it.code }

    /**
     * Findings grouped by category.
     */
    public fun byCategory(): Map<DeepRuleCategory, Int> = findings.groupingBy { it.category }.eachCount()

    /**
     * Findings anchored at one node.
     */
    public fun forNode(id: MtId): List<DeepFinding> = findings.filter { it.nodeId == id }

    /**
     * Score from 0 to 100 deducting for findings by severity.
     */
    public fun score(): Int {
        val penalty =
            errors.size * 10 + warnings.size * 3 +
                findings.count { it.severity == DeepSeverity.INFO }
        return (100 - penalty).coerceIn(0, 100)
    }

    /**
     * Multi-line plain text report, errors first.
     */
    public fun render(): String {
        val sorted = findings.sortedWith(compareBy({ it.severity.ordinal }, { it.code }, { it.path }))
        val header =
            "validation: " + errors.size + " errors, " + warnings.size +
                " warnings, score " + score() + " (" + rulesRun + " rules, " + nodesChecked + " nodes)"
        return (listOf(header) + sorted.map { it.render() }).joinToString("\n")
    }

    /**
     * Converts findings to the shared diagnostic type.
     */
    public fun toDiagnostics(): List<MtDiagnostic> =
        findings.map {
            MtDiagnostic(
                it.code,
                when (it.severity) {
                    DeepSeverity.ERROR -> MtDiagnostic.SEVERITY_ERROR
                    DeepSeverity.WARNING -> MtDiagnostic.SEVERITY_WARNING
                    DeepSeverity.INFO -> MtDiagnostic.SEVERITY_INFO
                },
                it.message,
                it.nodeId,
            )
        }
}

/**
 * Runs rule sets over documents with filtering, suppression and profiles.
 */
public object DeepValidator {
    /**
     * Every built-in rule from all rule catalogs.
     */
    public fun allRules(): List<DeepRule> =
        DeepStructuralRules.all + DeepPropRules.all + DeepCrossNodeRules.all + DeepAccessibilityRules.all

    /**
     * Runs the given rules honoring the options.
     */
    public fun run(
        document: MtDocument,
        rules: List<DeepRule> = allRules(),
        options: DeepValidationOptions = DeepValidationOptions(),
    ): DeepValidationReport {
        val active = rules.filter { it.category in options.categories && it.code !in options.disabledCodes }
        val findings = mutableListOf<DeepFinding>()
        for (rule in active) {
            val produced =
                try {
                    rule.check(document)
                } catch (failure: Exception) {
                    listOf(
                        DeepFinding(
                            "deep.rule-crash",
                            DeepSeverity.ERROR,
                            rule.category,
                            "Rule " + rule.code + " crashed: " + (failure.message ?: failure.toString()),
                        ),
                    )
                }
            findings.addAll(
                produced.filter {
                    it.severity.ordinal <= options.minSeverity.ordinal && it.path !in options.suppressedPaths
                },
            )
            if (findings.size >= options.maxFindings) break
        }
        return DeepValidationReport(
            findings.take(options.maxFindings),
            active.size,
            DeepTree.documentContexts(document).size,
        )
    }

    /**
     * Strict profile: every rule, errors and warnings surfaced.
     */
    public fun strict(document: MtDocument): DeepValidationReport =
        run(document, options = DeepValidationOptions(minSeverity = DeepSeverity.WARNING))

    /**
     * Release profile: only errors block.
     */
    public fun release(document: MtDocument): DeepValidationReport =
        run(document, options = DeepValidationOptions(minSeverity = DeepSeverity.ERROR))

    /**
     * Accessibility-only audit.
     */
    public fun accessibilityAudit(document: MtDocument): DeepValidationReport =
        run(document, options = DeepValidationOptions(categories = setOf(DeepRuleCategory.ACCESSIBILITY)))

    /**
     * Rules whose code starts with the given prefix.
     */
    public fun rulesWithPrefix(prefix: String): List<DeepRule> = allRules().filter { it.code.startsWith(prefix) }

    /**
     * Looks up one rule by code.
     */
    public fun rule(code: String): DeepRule? = allRules().firstOrNull { it.code == code }

    /**
     * Difference between two reports: codes appearing or disappearing.
     */
    public fun diffReports(
        before: DeepValidationReport,
        after: DeepValidationReport,
    ): Pair<Set<String>, Set<String>> {
        val beforeCodes = before.findings.map { it.code + "@" + it.path }.toSet()
        val afterCodes = after.findings.map { it.code + "@" + it.path }.toSet()
        return (afterCodes - beforeCodes) to (beforeCodes - afterCodes)
    }
}

/**
 * A rule defined by a lambda, for ad-hoc project rules.
 */
public class DeepLambdaRule(
    override val code: String,
    override val title: String,
    override val severity: DeepSeverity = DeepSeverity.WARNING,
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL,
    override val rationale: String = "",
    private val body: (MtDocument) -> List<DeepFinding>,
) : DeepRule {
    override fun check(document: MtDocument): List<DeepFinding> = body(document)
}

/**
 * Builder for composing custom rule sets with enable and disable lists.
 */
public class DeepRuleSetBuilder {
    private val rules = mutableListOf<DeepRule>()
    private val disabled = mutableSetOf<String>()

    /**
     * Adds rules to the set.
     */
    public fun add(vararg toAdd: DeepRule): DeepRuleSetBuilder {
        rules.addAll(toAdd)
        return this
    }

    /**
     * Adds every built-in rule.
     */
    public fun addBuiltIns(): DeepRuleSetBuilder = add(*DeepValidator.allRules().toTypedArray())

    /**
     * Disables a rule code in the built set.
     */
    public fun disable(code: String): DeepRuleSetBuilder {
        disabled.add(code)
        return this
    }

    /**
     * Builds the final rule list, duplicates by code removed.
     */
    public fun build(): List<DeepRule> = rules.filter { it.code !in disabled }.distinctBy { it.code }
}
