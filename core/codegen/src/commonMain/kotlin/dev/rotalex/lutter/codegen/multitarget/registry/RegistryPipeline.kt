package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * Everything the registry layer derives from one document in one pass.
 */
public data class MtRegistryAnalysis(
    val bundle: MtMultiTargetResult,
    val inventory: MtDocumentInventory,
    val consistency: MtConsistencyReport,
    val capabilities: MtCapabilityMatrix,
    val exportPlan: MtExportPlan,
    val fingerprint: String,
) {
    /**
     * True when generation, consistency and export planning all pass.
     */
    val isClean: Boolean
        get() = bundle.allSucceeded && consistency.isConsistent && exportPlan.isExecutable

    /**
     * Every diagnostic from generation and export planning, deduplicated by
     * code and message while keeping first occurrence order.
     */
    public fun allDiagnostics(): List<MtDiagnostic> {
        val seen = mutableSetOf<Pair<String, String>>()
        val out = mutableListOf<MtDiagnostic>()
        val sources = bundle.allDiagnostics().map { it.second } + exportPlan.diagnostics()
        for (diagnostic in sources) {
            if (seen.add(diagnostic.code to diagnostic.message)) out.add(diagnostic)
        }
        return out
    }

    /**
     * Error diagnostics only.
     */
    public fun errors(): List<MtDiagnostic> = allDiagnostics().filter { it.isError }

    /**
     * Deterministic multi line summary of the whole analysis.
     */
    public fun summaryText(): String =
        bundle.summaryLine() + "\n" +
            inventory.summaryLine() + "\n" +
            consistency.summaryLine() + "\n" +
            capabilities.summaryLine() + "\n" +
            exportPlan.summaryLine() + "\n" +
            "fingerprint=" + fingerprint.take(12) + " clean=" + isClean
}

/**
 * One entry point for the whole registry layer.
 *
 * The pipeline is a pure function of registry, document and options: it
 * generates, inventories, compares, judges capabilities, plans the export
 * and fingerprints the bundle, in that order, reusing each intermediate
 * result instead of recomputing it.
 */
public object MtRegistryPipeline {
    /**
     * Analyses [document] through [registry].
     */
    public fun analyze(
        registry: MtBackendRegistry,
        document: MtDocument,
        generationOptions: MtMultiTargetOptions = MtMultiTargetOptions.ALL,
        exportOptions: MtExportOptions = MtExportOptions(),
    ): MtRegistryAnalysis {
        val bundle = MtMultiTargetGenerator.generate(registry, document, generationOptions)
        return analyzeBundle(bundle, exportOptions)
    }

    /**
     * Analyses an already generated [bundle], for callers that generated
     * with custom backends or need to reuse one bundle several times.
     */
    public fun analyzeBundle(
        bundle: MtMultiTargetResult,
        exportOptions: MtExportOptions = MtExportOptions(),
    ): MtRegistryAnalysis {
        val inventory = MtDocumentInventories.of(bundle.document)
        val consistency = MtConsistencyReports.of(bundle, inventory)
        val capabilities = MtCapabilityMatrices.of(bundle, inventory, judgedKinds = null)
        val exportPlan = MtExportPlans.of(bundle, exportOptions)
        return MtRegistryAnalysis(
            bundle = bundle,
            inventory = inventory,
            consistency = consistency,
            capabilities = capabilities,
            exportPlan = exportPlan,
            fingerprint = MtBundleFingerprints.fingerprint(bundle),
        )
    }

    /**
     * Analyses [document] and additionally verifies determinism by
     * generating it [runs] times in total, reusing the first bundle for the
     * analysis so the extra runs cost only the comparison.
     */
    public fun analyzeWithDeterminism(
        registry: MtBackendRegistry,
        document: MtDocument,
        generationOptions: MtMultiTargetOptions = MtMultiTargetOptions.ALL,
        exportOptions: MtExportOptions = MtExportOptions(),
        runs: Int = 3,
    ): Pair<MtRegistryAnalysis, MtDeterminismReport> {
        require(runs >= 2) { "Determinism verification needs at least two runs." }
        val bundles =
            (1..runs).map {
                MtMultiTargetGenerator.generate(registry, document, generationOptions)
            }
        val analysis = analyzeBundle(bundles.first(), exportOptions)
        val determinism = MtDeterminism.compare(bundles)
        return analysis to determinism
    }
}
