package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * Which analyzers a pipeline run executes, and at what strictness.
 */
public data class DeepPipelineConfig(
    val deadCode: Boolean = true,
    val reachability: Boolean = true,
    val unusedDeclarations: Boolean = true,
    val duplicates: Boolean = true,
    val shapeDuplicates: Boolean = true,
    val complexity: Boolean = true,
    val accessibility: Boolean = true,
    val accessibilityLevels: Set<String> = setOf("A", "AA"),
    val performance: Boolean = true,
    val tokenGraph: Boolean = true,
    val componentGraph: Boolean = true,
    val incremental: Boolean = true,
    val suppressions: List<DeepSuppression> = emptyList(),
    val budgets: List<DeepBudget> = emptyList(),
    val nowMs: Long = 0L,
) {
    /**
     * Names of enabled analyzers, in execution order.
     */
    public fun enabledAnalyzers(): List<String> {
        val names = mutableListOf<String>()
        if (deadCode) names.add("dead-code")
        if (reachability) names.add("reachability")
        if (unusedDeclarations) names.add("unused-declarations")
        if (duplicates) names.add("duplicates")
        if (complexity) names.add("complexity")
        if (accessibility) names.add("accessibility")
        if (performance) names.add("performance")
        if (tokenGraph) names.add("token-graph")
        if (componentGraph) names.add("component-graph")
        if (incremental) names.add("incremental")
        return names
    }

    public companion object {
        /**
         * Fast configuration for editor keystrokes: structural checks only.
         */
        public fun editorFast(): DeepPipelineConfig =
            DeepPipelineConfig(
                duplicates = false,
                shapeDuplicates = false,
                accessibility = false,
                performance = false,
                incremental = false,
            )

        /**
         * Strict configuration for continuous integration, including AAA.
         */
        public fun ciStrict(): DeepPipelineConfig =
            DeepPipelineConfig(
                accessibilityLevels = setOf("A", "AA", "AAA"),
            )

        /**
         * Accessibility-only configuration for design review.
         */
        public fun accessibilityOnly(): DeepPipelineConfig =
            DeepPipelineConfig(
                deadCode = false,
                reachability = false,
                unusedDeclarations = false,
                duplicates = false,
                complexity = false,
                performance = false,
                tokenGraph = false,
                componentGraph = false,
                incremental = false,
            )
    }
}

/**
 * Result of one pipeline run: merged report plus per-analyzer breakdown.
 */
public data class DeepPipelineResult(
    val report: DeepReport,
    val perAnalyzer: Map<String, DeepReport>,
    val documentHash: Long,
    val config: DeepPipelineConfig,
) {
    /**
     * True when the merged report passes its gates.
     */
    val passesGate: Boolean get() = report.passesGate(config.budgets)

    /**
     * Analyzer that produced the most findings, or null when clean.
     */
    public fun noisiestAnalyzer(): String? =
        perAnalyzer.entries
            .maxByOrNull { it.value.findings.size }
            ?.takeIf { it.value.findings.isNotEmpty() }
            ?.key

    /**
     * One-line run summary.
     */
    public fun summary(): String =
        report.findings.size.toString() + " findings, health " +
            formatOneDecimal(report.healthScore) + " (" + report.grade + "), " +
            if (passesGate) "gate passes" else "gate fails"
}

/**
 * Orchestrates every deep analyzer over one shared index.
 *
 * The index is built once; each analyzer is linear over it, so a full run
 * stays proportional to document size times analyzer count rather than
 * re-walking trees per rule.
 */
public object DeepPipeline {
    /**
     * Structural hash of a whole document, for result caching.
     */
    public fun documentHash(document: MtDocument): Long {
        var hash = DeepStructuralHash.fnv1a(document.name)
        for (screen in document.screens) {
            hash = DeepStructuralHash.mix(hash, DeepStructuralHash.fnv1a(screen.route))
            hash =
                DeepStructuralHash.mix(
                    hash,
                    DeepStructuralHash.merkleHash(screen.root),
                )
        }
        for (component in document.components) {
            hash = DeepStructuralHash.mix(hash, DeepStructuralHash.fnv1a(component.name))
            hash =
                DeepStructuralHash.mix(
                    hash,
                    DeepStructuralHash.merkleHash(component.root),
                )
        }
        for ((name, value) in document.theme.tokens.entries
            .sortedBy { it.key }) {
            hash = DeepStructuralHash.mix(hash, DeepStructuralHash.fnv1a(name))
            hash =
                DeepStructuralHash.mix(
                    hash,
                    DeepStructuralHash.fnv1a(DeepStructuralHash.canonicalValue(value)),
                )
        }
        for (resource in document.resources) {
            hash =
                DeepStructuralHash.mix(
                    hash,
                    DeepStructuralHash.fnv1a(resource.name + "=" + resource.value),
                )
        }
        return hash
    }

    /**
     * Runs the configured analyzers over [document].
     */
    public fun run(
        document: MtDocument,
        config: DeepPipelineConfig = DeepPipelineConfig(),
    ): DeepPipelineResult {
        val index = DeepIrIndex.of(document)
        val perAnalyzer = LinkedHashMap<String, DeepReport>()
        if (config.deadCode) {
            perAnalyzer["dead-code"] = DeepDeadNodes.analyze(index)
        }
        if (config.reachability) {
            perAnalyzer["reachability"] = DeepReachability.analyze(index)
        }
        if (config.unusedDeclarations) {
            perAnalyzer["unused-declarations"] = DeepUnusedDeclarations.analyze(index)
        }
        if (config.duplicates) {
            perAnalyzer["duplicates"] =
                DeepDuplicates.analyze(index, config.shapeDuplicates)
        }
        if (config.complexity) {
            perAnalyzer["complexity"] = DeepComplexity.analyze(index)
        }
        if (config.accessibility) {
            perAnalyzer["accessibility"] =
                DeepAccessibilityAudit.audit(index, config.accessibilityLevels)
        }
        if (config.performance) {
            perAnalyzer["performance"] = DeepPerformanceLint.lint(index)
        }
        if (config.tokenGraph) {
            perAnalyzer["token-graph"] = DeepTokenGraph.analyze(index)
        }
        if (config.componentGraph) {
            perAnalyzer["component-graph"] = DeepComponentGraph.analyze(index)
        }
        if (config.incremental) {
            perAnalyzer["incremental"] = DeepIncrementalPlanner.analyze(document)
        }
        var merged =
            DeepReport(
                analyzedNodes = index.nodeCount,
                analyzedScreens = document.screens.size,
            )
        for (report in perAnalyzer.values) {
            merged += report
        }
        merged = merged.deduplicated()
        if (config.suppressions.isNotEmpty()) {
            merged = merged.applyingSuppressions(config.suppressions, config.nowMs)
        }
        return DeepPipelineResult(
            report = merged,
            perAnalyzer = perAnalyzer,
            documentHash = documentHash(document),
            config = config,
        )
    }
}

/**
 * Caching pipeline wrapper keyed by document structural hash.
 *
 * Editor integrations re-run analysis on every keystroke; when the document
 * hash is unchanged the previous result is returned untouched.
 */
public class DeepPipelineCache(
    private val config: DeepPipelineConfig = DeepPipelineConfig(),
) {
    private var lastHash: Long? = null
    private var lastResult: DeepPipelineResult? = null

    /**
     * Runs served from cache.
     */
    public var cacheHits: Int = 0
        private set

    /**
     * Runs that executed the analyzers.
     */
    public var cacheMisses: Int = 0
        private set

    /**
     * Analyzes [document], reusing the previous result when unchanged.
     */
    public fun analyze(document: MtDocument): DeepPipelineResult {
        val hash = DeepPipeline.documentHash(document)
        val cached = lastResult
        if (cached != null && lastHash == hash) {
            cacheHits += 1
            return cached
        }
        cacheMisses += 1
        val result = DeepPipeline.run(document, config)
        lastHash = hash
        lastResult = result
        return result
    }

    /**
     * Drops the cached result.
     */
    public fun invalidate() {
        lastHash = null
        lastResult = null
    }
}

/**
 * Quick-fix suggestions derived from findings, for editor code actions.
 */
public data class DeepQuickFix(
    val ruleId: String,
    val title: String,
    val description: String,
    val automatic: Boolean,
)

/**
 * Maps finding rules to editor quick fixes.
 */
public object DeepQuickFixes {
    private val fixes =
        mapOf(
            "dead-node-invisible" to
                DeepQuickFix(
                    "dead-node-invisible",
                    "Remove invisible node",
                    "Delete the statically invisible subtree",
                    true,
                ),
            "dead-node-empty-container" to
                DeepQuickFix(
                    "dead-node-empty-container",
                    "Remove empty container",
                    "Delete the container that paints nothing",
                    true,
                ),
            "unused-token" to
                DeepQuickFix(
                    "unused-token",
                    "Remove unused token",
                    "Delete the theme token nothing references",
                    true,
                ),
            "unused-resource" to
                DeepQuickFix(
                    "unused-resource",
                    "Remove unused resource",
                    "Delete the resource nothing references",
                    true,
                ),
            "unused-component" to
                DeepQuickFix(
                    "unused-component",
                    "Remove unused component",
                    "Delete the component no screen instantiates",
                    false,
                ),
            "duplicate-subtree" to
                DeepQuickFix(
                    "duplicate-subtree",
                    "Extract component",
                    "Replace copies with instances of a new component",
                    false,
                ),
            "repeated-siblings" to
                DeepQuickFix(
                    "repeated-siblings",
                    "Convert to Repeat",
                    "Bind the repeated siblings to an item list",
                    false,
                ),
            "a11y-button-label" to
                DeepQuickFix(
                    "a11y-button-label",
                    "Add accessible name",
                    "Prompt for a label describing the action",
                    false,
                ),
            "a11y-image-alt" to
                DeepQuickFix(
                    "a11y-image-alt",
                    "Add alternative text",
                    "Prompt for a description or mark decorative",
                    false,
                ),
            "perf-deep-nesting" to
                DeepQuickFix(
                    "perf-deep-nesting",
                    "Flatten wrappers",
                    "Collapse single-child containers on the path",
                    false,
                ),
            "perf-list-not-virtualized" to
                DeepQuickFix(
                    "perf-list-not-virtualized",
                    "Virtualize list",
                    "Convert the eager container to a lazy List",
                    false,
                ),
            "missing-token" to
                DeepQuickFix(
                    "missing-token",
                    "Declare token",
                    "Add the referenced token to the theme",
                    true,
                ),
            "dangling-route" to
                DeepQuickFix(
                    "dangling-route",
                    "Create screen for route",
                    "Add an empty screen declaring the targeted route",
                    true,
                ),
        )

    /**
     * Quick fix for a finding, or null when none is known.
     */
    public fun forFinding(finding: DeepFinding): DeepQuickFix? = fixes[finding.ruleId]

    /**
     * Findings in [report] that have an automatic quick fix.
     */
    public fun automaticallyFixable(report: DeepReport): List<DeepFinding> =
        report.findings.filter { fixes[it.ruleId]?.automatic == true }

    /**
     * Every rule identifier with a known quick fix.
     */
    public fun knownRules(): List<String> = fixes.keys.sorted()
}
