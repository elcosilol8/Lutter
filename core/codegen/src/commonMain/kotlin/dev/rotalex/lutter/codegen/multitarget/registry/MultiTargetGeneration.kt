package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Options controlling one multi-target generation run.
 *
 * Generation itself is always deterministic: targets run in canonical
 * order, files keep backend order unless [sortFiles] asks for path order,
 * and no clock, random source or environment value enters the output.
 */
public data class MtMultiTargetOptions(
    val targets: List<MtTarget> = MtTarget.entries,
    val continueOnFailure: Boolean = true,
    val sortFiles: Boolean = false,
    val deduplicateLosses: Boolean = true,
) {
    /**
     * Selected targets deduplicated and in canonical order.
     */
    val canonicalTargets: List<MtTarget>
        get() = MtTarget.entries.filter { it in targets }

    /**
     * Options selecting only [selection], keeping the other flags.
     */
    public fun withTargets(selection: Collection<MtTarget>): MtMultiTargetOptions =
        copy(targets = MtTarget.entries.filter { it in selection })

    public companion object {
        /**
         * Every target, failures captured per target, backend file order kept.
         */
        public val ALL: MtMultiTargetOptions = MtMultiTargetOptions()

        /**
         * Every target, aborting the run at the first backend failure.
         */
        public val FAIL_FAST: MtMultiTargetOptions = MtMultiTargetOptions(continueOnFailure = false)
    }
}

/**
 * Outcome of generating one document for one target.
 *
 * A backend that throws does not take the whole run down: the failure is
 * captured as data with the exception type and message, so reports can show
 * exactly which target broke while the others still deliver files.
 */
public sealed interface MtTargetOutcome {
    /**
     * Target this outcome belongs to.
     */
    public val target: MtTarget

    /**
     * True when files were produced.
     */
    public val succeeded: Boolean

    /**
     * Files produced, empty on failure.
     */
    public val files: List<MtGeneratedFile>

    /**
     * Diagnostics reported for this target.
     */
    public val diagnostics: List<MtDiagnostic>

    /**
     * Declared fidelity losses for this target.
     */
    public val losses: List<String>

    /**
     * Backend returned a result, possibly with error diagnostics.
     */
    public data class Completed(
        val result: MtGenerationResult,
    ) : MtTargetOutcome {
        override val target: MtTarget get() = result.target
        override val succeeded: Boolean get() = result.succeeded
        override val files: List<MtGeneratedFile> get() = result.files
        override val diagnostics: List<MtDiagnostic> get() = result.diagnostics
        override val losses: List<String> get() = result.losses
    }

    /**
     * Backend threw, or no backend was registered for the target.
     */
    public data class Failed(
        override val target: MtTarget,
        val errorType: String,
        val errorMessage: String,
    ) : MtTargetOutcome {
        override val succeeded: Boolean get() = false
        override val files: List<MtGeneratedFile> get() = emptyList()
        override val diagnostics: List<MtDiagnostic>
            get() =
                listOf(
                    MtDiagnostic.error(
                        code = "registry.backend-failed",
                        message =
                            "Backend for '" + target.slug + "' failed with " +
                                errorType + ": " + errorMessage,
                    ),
                )
        override val losses: List<String> get() = emptyList()
    }
}

/**
 * Result of generating one document for several targets.
 *
 * Outcomes are stored in canonical target order. Every derived view in this
 * package, from the consistency report to the export plan, consumes this
 * bundle, which keeps the whole pipeline a pure function of the document
 * and the registry.
 */
public data class MtMultiTargetResult(
    val document: MtDocument,
    val outcomes: List<MtTargetOutcome>,
) {
    /**
     * Targets that were attempted, in canonical order.
     */
    val targets: List<MtTarget> get() = outcomes.map { it.target }

    /**
     * Outcomes that produced files.
     */
    val completed: List<MtTargetOutcome.Completed>
        get() = outcomes.filterIsInstance<MtTargetOutcome.Completed>()

    /**
     * Outcomes that failed before producing files.
     */
    val failed: List<MtTargetOutcome.Failed>
        get() = outcomes.filterIsInstance<MtTargetOutcome.Failed>()

    /**
     * True when every attempted target produced files without error diagnostics.
     */
    val allSucceeded: Boolean get() = outcomes.isNotEmpty() && outcomes.all { it.succeeded }

    /**
     * True when at least one target produced files.
     */
    val anySucceeded: Boolean get() = outcomes.any { it.files.isNotEmpty() }

    /**
     * Outcome for [target], or null when it was not attempted.
     */
    public fun outcome(target: MtTarget): MtTargetOutcome? = outcomes.firstOrNull { it.target == target }

    /**
     * Generation result for [target], or null when absent or failed.
     */
    public fun result(target: MtTarget): MtGenerationResult? = (outcome(target) as? MtTargetOutcome.Completed)?.result

    /**
     * Files generated for [target], empty when absent or failed.
     */
    public fun files(target: MtTarget): List<MtGeneratedFile> = outcome(target)?.files ?: emptyList()

    /**
     * Every generated file paired with its target, in canonical target order
     * and backend file order within each target.
     */
    public fun allFiles(): List<Pair<MtTarget, MtGeneratedFile>> =
        outcomes.flatMap { outcome -> outcome.files.map { outcome.target to it } }

    /**
     * Total generated files across targets.
     */
    val totalFiles: Int get() = outcomes.sumOf { it.files.size }

    /**
     * Total generated lines across targets.
     */
    val totalLines: Int get() =
        outcomes.sumOf { outcome ->
            outcome.files.sumOf { it.lineCount }
        }

    /**
     * Total generated characters across targets.
     */
    val totalChars: Int get() =
        outcomes.sumOf { outcome ->
            outcome.files.sumOf { it.content.length }
        }

    /**
     * Every diagnostic across targets, in canonical target order.
     */
    public fun allDiagnostics(): List<Pair<MtTarget, MtDiagnostic>> =
        outcomes.flatMap { outcome -> outcome.diagnostics.map { outcome.target to it } }

    /**
     * Every declared loss across targets, in canonical target order.
     */
    public fun allLosses(): List<Pair<MtTarget, String>> =
        outcomes.flatMap { outcome -> outcome.losses.map { outcome.target to it } }

    /**
     * Deterministic one line summary of the run.
     */
    public fun summaryLine(): String =
        "document=" + document.name +
            " targets=" + outcomes.size +
            " completed=" + completed.size +
            " failed=" + failed.size +
            " files=" + totalFiles +
            " lines=" + totalLines +
            " diagnostics=" + outcomes.sumOf { it.diagnostics.size } +
            " losses=" + outcomes.sumOf { it.losses.size }
}

/**
 * Runs backends from a registry against one document.
 */
public object MtMultiTargetGenerator {
    /**
     * Generates [document] for every target selected in [options].
     *
     * Missing backends and backend exceptions become
     * [MtTargetOutcome.Failed] entries when [MtMultiTargetOptions.continueOnFailure]
     * is set; otherwise the first failure is rethrown as [MtRegistryException]
     * for a missing backend or as the original exception for a backend crash.
     */
    public fun generate(
        registry: MtBackendRegistry,
        document: MtDocument,
        options: MtMultiTargetOptions = MtMultiTargetOptions.ALL,
    ): MtMultiTargetResult {
        val outcomes = mutableListOf<MtTargetOutcome>()
        for (target in options.canonicalTargets) {
            val backend = registry.backend(target)
            if (backend == null) {
                if (!options.continueOnFailure) {
                    throw MtRegistryException(
                        "No backend registered for target '" + target.slug + "'.",
                    )
                }
                outcomes.add(
                    MtTargetOutcome.Failed(
                        target = target,
                        errorType = "MissingBackend",
                        errorMessage = "No backend registered for target '" + target.slug + "'.",
                    ),
                )
                continue
            }
            try {
                val raw = backend.generate(document)
                outcomes.add(MtTargetOutcome.Completed(normalize(raw, target, options)))
            } catch (failure: Throwable) {
                if (!options.continueOnFailure) throw failure
                outcomes.add(
                    MtTargetOutcome.Failed(
                        target = target,
                        errorType = failure::class.simpleName ?: "Throwable",
                        errorMessage = failure.message ?: "no message",
                    ),
                )
            }
        }
        return MtMultiTargetResult(document = document, outcomes = outcomes)
    }

    /**
     * Generates [document] for a single [target] through [registry].
     */
    public fun generateOne(
        registry: MtBackendRegistry,
        document: MtDocument,
        target: MtTarget,
    ): MtTargetOutcome =
        generate(registry, document, MtMultiTargetOptions(targets = listOf(target)))
            .outcomes
            .first()

    /**
     * Generates [document] for the targets named by a selection string such
     * as "flutter, react-web" or "all". Unknown tokens throw with the list
     * of accepted slugs, because a typo must never silently drop a target.
     */
    public fun generateSelection(
        registry: MtBackendRegistry,
        document: MtDocument,
        selection: String,
        options: MtMultiTargetOptions = MtMultiTargetOptions.ALL,
    ): MtMultiTargetResult {
        val parsed = MtBackendCatalog.parseSelection(selection)
        if (!parsed.isValid) {
            val problems = parsed.diagnostics().joinToString(" ") { it.message }
            throw MtRegistryException(
                if (problems.isEmpty()) "Empty target selection." else problems,
            )
        }
        return generate(registry, document, options.withTargets(parsed.targets))
    }

    private fun normalize(
        raw: MtGenerationResult,
        expectedTarget: MtTarget,
        options: MtMultiTargetOptions,
    ): MtGenerationResult {
        val files = if (options.sortFiles) raw.files.sortedBy { it.path } else raw.files
        val losses = if (options.deduplicateLosses) raw.losses.distinct() else raw.losses
        val diagnostics =
            if (raw.target == expectedTarget) {
                raw.diagnostics
            } else {
                raw.diagnostics +
                    MtDiagnostic.error(
                        code = "registry.target-mismatch",
                        message =
                            "Backend registered for '" + expectedTarget.slug +
                                "' reported target '" + raw.target.slug + "'.",
                    )
            }
        return MtGenerationResult(
            target = expectedTarget,
            files = files,
            diagnostics = diagnostics,
            losses = losses,
        )
    }
}
