package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Per target summary inside a consistency report.
 */
public data class MtTargetSummary(
    val target: MtTarget,
    val succeeded: Boolean,
    val failure: String?,
    val fileCount: Int,
    val totalLines: Int,
    val totalChars: Int,
    val extensions: Map<String, Int>,
    val diagnosticCount: Int,
    val errorCount: Int,
    val warningCount: Int,
    val infoCount: Int,
    val lossCount: Int,
    val duplicatePaths: List<String>,
    val emptyFiles: List<String>,
    val largestFile: String?,
    val largestFileChars: Int,
) {
    /**
     * Average characters per file, zero when nothing was generated.
     */
    val averageFileChars: Double
        get() = if (fileCount == 0) 0.0 else totalChars.toDouble() / fileCount.toDouble()

    /**
     * Deterministic one line summary.
     */
    public fun summaryLine(): String =
        target.slug + " files=" + fileCount + " lines=" + totalLines +
            " chars=" + totalChars + " errors=" + errorCount +
            " warnings=" + warningCount + " losses=" + lossCount +
            if (succeeded) " ok" else " FAILED"
}

/**
 * One declared loss and the targets that declared it.
 */
public data class MtLossEntry(
    val loss: String,
    val targets: List<MtTarget>,
) {
    /**
     * True when every compared target declared this exact loss.
     */
    public fun isUniversal(comparedTargets: Int): Boolean = targets.size == comparedTargets

    /**
     * True when exactly one target declared this loss.
     */
    val isUnique: Boolean get() = targets.size == 1
}

/**
 * Losses grouped by a shared theme keyword.
 *
 * Backends phrase losses in their own words, so exact text comparison alone
 * understates overlap. Themes bucket losses by the concern they mention,
 * which is the level at which cross-target fidelity decisions are made.
 */
public data class MtLossTheme(
    val theme: String,
    val lossesByTarget: Map<MtTarget, List<String>>,
) {
    /**
     * Targets with at least one loss in this theme.
     */
    val affectedTargets: List<MtTarget> get() = lossesByTarget.keys.toList()

    /**
     * Total losses in this theme across targets.
     */
    val totalLosses: Int get() = lossesByTarget.values.sumOf { it.size }
}

/**
 * Diagnostics sharing one code, aggregated across targets.
 */
public data class MtDiagnosticGroup(
    val code: String,
    val severity: String,
    val count: Int,
    val targets: List<MtTarget>,
    val nodeIds: List<String>,
    val sampleMessage: String,
)

/**
 * Coverage verdict for one kind or screen on one target.
 */
public enum class MtCoverageStatus {
    /**
     * A name variant of the item appears in generated paths or content.
     */
    EVIDENCED,

    /**
     * No marker found, but a loss or diagnostic mentions the item, so the
     * backend knows about it and declared a fidelity gap.
     */
    DECLARED_GAP,

    /**
     * Neither marker nor mention: the item left no trace in the output.
     */
    NOT_EVIDENCED,

    /**
     * The target failed before generating, so coverage cannot be judged.
     */
    TARGET_FAILED,
}

/**
 * Coverage of one document item across targets.
 */
public data class MtItemCoverage(
    val item: String,
    val occurrences: Int,
    val statusByTarget: Map<MtTarget, MtCoverageStatus>,
) {
    /**
     * Targets where the item is evidenced in output.
     */
    val evidencedTargets: List<MtTarget>
        get() = statusByTarget.filterValues { it == MtCoverageStatus.EVIDENCED }.keys.toList()

    /**
     * Targets where the item is a declared gap.
     */
    val gapTargets: List<MtTarget>
        get() = statusByTarget.filterValues { it == MtCoverageStatus.DECLARED_GAP }.keys.toList()

    /**
     * Targets where the item left no trace.
     */
    val missingTargets: List<MtTarget>
        get() = statusByTarget.filterValues { it == MtCoverageStatus.NOT_EVIDENCED }.keys.toList()

    /**
     * Fraction of judged targets where the item is evidenced, 0.0 to 1.0.
     */
    val evidencedRatio: Double
        get() {
            val judged = statusByTarget.values.count { it != MtCoverageStatus.TARGET_FAILED }
            return if (judged == 0) 0.0 else evidencedTargets.size.toDouble() / judged.toDouble()
        }

    /**
     * True when every judged target evidences the item.
     */
    val isFullyCovered: Boolean get() = evidencedRatio == 1.0
}

/**
 * Cross-target consistency report for one multi-target generation run.
 *
 * The report answers four questions from the real outputs alone: what each
 * target produced, which fidelity losses are shared or unique, which
 * diagnostics aggregate across targets, and whether every screen and node
 * kind of the document left evidence in each target output. Coverage is a
 * textual evidence check over generated paths and content using name
 * variants, documented as such; it detects silent drops, it does not prove
 * visual equivalence.
 */
public data class MtConsistencyReport(
    val documentName: String,
    val inventory: MtDocumentInventory,
    val summaries: List<MtTargetSummary>,
    val losses: List<MtLossEntry>,
    val lossThemes: List<MtLossTheme>,
    val diagnosticGroups: List<MtDiagnosticGroup>,
    val screenCoverage: List<MtItemCoverage>,
    val kindCoverage: List<MtItemCoverage>,
    val componentCoverage: List<MtItemCoverage>,
) {
    /**
     * Targets compared in this report, in canonical order.
     */
    val targets: List<MtTarget> get() = summaries.map { it.target }

    /**
     * Summary for [target], or null when not compared.
     */
    public fun summary(target: MtTarget): MtTargetSummary? = summaries.firstOrNull { it.target == target }

    /**
     * Losses declared by every compared target, exact text match.
     */
    val universalLosses: List<MtLossEntry>
        get() = losses.filter { it.isUniversal(targets.size) }

    /**
     * Losses declared by exactly one target.
     */
    val uniqueLosses: List<MtLossEntry> get() = losses.filter { it.isUnique }

    /**
     * Losses unique to [target].
     */
    public fun uniqueLossesOf(target: MtTarget): List<String> =
        uniqueLosses.filter { it.targets == listOf(target) }.map { it.loss }

    /**
     * Target with the fewest declared losses among completed targets.
     */
    val lowestLossTarget: MtTarget?
        get() = summaries.filter { it.failure == null }.minByOrNull { it.lossCount }?.target

    /**
     * Target with the most declared losses among completed targets.
     */
    val highestLossTarget: MtTarget?
        get() = summaries.filter { it.failure == null }.maxByOrNull { it.lossCount }?.target

    /**
     * Total error diagnostics across targets.
     */
    val totalErrors: Int get() = summaries.sumOf { it.errorCount }

    /**
     * Total warning diagnostics across targets.
     */
    val totalWarnings: Int get() = summaries.sumOf { it.warningCount }

    /**
     * Screens not evidenced on at least one judged target.
     */
    val uncoveredScreens: List<MtItemCoverage>
        get() = screenCoverage.filter { !it.isFullyCovered }

    /**
     * Kinds not evidenced on at least one judged target.
     */
    val uncoveredKinds: List<MtItemCoverage>
        get() = kindCoverage.filter { !it.isFullyCovered }

    /**
     * Mean evidenced ratio across screens, 1.0 when there are none.
     */
    val screenCoverageRatio: Double
        get() =
            if (screenCoverage.isEmpty()) {
                1.0
            } else {
                screenCoverage.sumOf { it.evidencedRatio } / screenCoverage.size
            }

    /**
     * Mean evidenced ratio across used kinds, 1.0 when there are none.
     */
    val kindCoverageRatio: Double
        get() =
            if (kindCoverage.isEmpty()) {
                1.0
            } else {
                kindCoverage.sumOf { it.evidencedRatio } / kindCoverage.size
            }

    /**
     * True when every target succeeded, no screen or kind is silently
     * missing anywhere, and no error diagnostics were reported.
     */
    val isConsistent: Boolean
        get() =
            summaries.all { it.succeeded } &&
                totalErrors == 0 &&
                uncoveredScreens.all { it.missingTargets.isEmpty() } &&
                uncoveredKinds.all { it.missingTargets.isEmpty() }

    /**
     * Deterministic one line summary.
     */
    public fun summaryLine(): String =
        "document=" + documentName +
            " targets=" + targets.size +
            " consistent=" + isConsistent +
            " errors=" + totalErrors +
            " warnings=" + totalWarnings +
            " losses=" + losses.size +
            " universalLosses=" + universalLosses.size +
            " screenCoverage=" + percent(screenCoverageRatio) +
            " kindCoverage=" + percent(kindCoverageRatio)

    public companion object {
        /**
         * Formats a 0.0 to 1.0 ratio as a whole percent, locale independent.
         */
        public fun percent(ratio: Double): String {
            val clamped = ratio.coerceIn(0.0, 1.0)
            return (clamped * 100.0 + 0.5).toInt().toString() + "%"
        }
    }
}

/**
 * Builds [MtConsistencyReport] values from generation bundles.
 */
public object MtConsistencyReports {
    private val themeKeywords: List<Pair<String, List<String>>> =
        listOf(
            "navigation" to listOf("navigation", "route", "back stack", "tab bar", "deep link"),
            "theme" to listOf("theme", "colour", "color", "dark", "palette", "token"),
            "state" to listOf("state", "binding", "restore", "persist"),
            "image" to listOf("image", "placeholder", "asset", "avatar"),
            "dialog" to listOf("dialog", "sheet", "overlay", "popup"),
            "accessibility" to listOf("accessibility", "semantics", "label", "dynamic type"),
            "component" to listOf("component", "instance", "placeholder"),
            "icon" to listOf("icon", "symbol"),
            "typography" to listOf("font", "typography", "text style", "line breaking"),
            "layout" to listOf("layout", "scroll", "grid", "responsive", "breakpoint"),
            "animation" to listOf("animation", "transition", "motion"),
            "input" to listOf("keyboard", "focus", "validation", "form"),
        )

    /**
     * Builds the report for [bundle], inventorying its document on the way.
     */
    public fun of(bundle: MtMultiTargetResult): MtConsistencyReport =
        of(bundle, MtDocumentInventories.of(bundle.document))

    /**
     * Builds the report for [bundle] against a precomputed [inventory].
     */
    public fun of(
        bundle: MtMultiTargetResult,
        inventory: MtDocumentInventory,
    ): MtConsistencyReport {
        val summaries = bundle.outcomes.map { summarize(it) }
        return MtConsistencyReport(
            documentName = bundle.document.name,
            inventory = inventory,
            summaries = summaries,
            losses = compareLosses(bundle),
            lossThemes = themeLosses(bundle),
            diagnosticGroups = aggregateDiagnostics(bundle),
            screenCoverage = coverage(bundle, inventory.screenNames) { 1 },
            kindCoverage = coverage(bundle, inventory.usedKinds) { inventory.countOf(it) },
            componentCoverage = coverage(bundle, inventory.componentNames) { 1 },
        )
    }

    private fun summarize(outcome: MtTargetOutcome): MtTargetSummary {
        val files = outcome.files
        val pathCounts = files.groupingBy { it.path }.eachCount()
        val largest = files.maxByOrNull { it.content.length }
        return MtTargetSummary(
            target = outcome.target,
            succeeded = outcome.succeeded,
            failure =
                (outcome as? MtTargetOutcome.Failed)
                    ?.let { it.errorType + ": " + it.errorMessage },
            fileCount = files.size,
            totalLines = files.sumOf { it.lineCount },
            totalChars = files.sumOf { it.content.length },
            extensions =
                files
                    .groupingBy { it.extension.lowercase() }
                    .eachCount()
                    .toSortedMap(),
            diagnosticCount = outcome.diagnostics.size,
            errorCount = outcome.diagnostics.count { it.severity == MtDiagnostic.SEVERITY_ERROR },
            warningCount = outcome.diagnostics.count { it.severity == MtDiagnostic.SEVERITY_WARNING },
            infoCount = outcome.diagnostics.count { it.severity == MtDiagnostic.SEVERITY_INFO },
            lossCount = outcome.losses.size,
            duplicatePaths = pathCounts.filterValues { it > 1 }.keys.sorted(),
            emptyFiles = files.filter { it.content.isEmpty() }.map { it.path }.sorted(),
            largestFile = largest?.path,
            largestFileChars = largest?.content?.length ?: 0,
        )
    }

    private fun compareLosses(bundle: MtMultiTargetResult): List<MtLossEntry> {
        val byLoss = linkedMapOf<String, MutableList<MtTarget>>()
        for (outcome in bundle.outcomes) {
            for (loss in outcome.losses.distinct()) {
                byLoss.getOrPut(loss) { mutableListOf() }.add(outcome.target)
            }
        }
        return byLoss.entries
            .map { (loss, targets) -> MtLossEntry(loss, targets) }
            .sortedWith(compareByDescending<MtLossEntry> { it.targets.size }.thenBy { it.loss })
    }

    private fun themeLosses(bundle: MtMultiTargetResult): List<MtLossTheme> {
        val themes = mutableListOf<MtLossTheme>()
        for ((theme, keywords) in themeKeywords) {
            val byTarget = linkedMapOf<MtTarget, List<String>>()
            for (outcome in bundle.outcomes) {
                val matching =
                    outcome.losses.distinct().filter { loss ->
                        val lower = loss.lowercase()
                        keywords.any { keyword -> keyword in lower }
                    }
                if (matching.isNotEmpty()) byTarget[outcome.target] = matching
            }
            if (byTarget.isNotEmpty()) themes.add(MtLossTheme(theme, byTarget))
        }
        return themes.sortedWith(
            compareByDescending<MtLossTheme> { it.affectedTargets.size }
                .thenByDescending { it.totalLosses }
                .thenBy { it.theme },
        )
    }

    private fun aggregateDiagnostics(bundle: MtMultiTargetResult): List<MtDiagnosticGroup> {
        data class Key(
            val code: String,
            val severity: String,
        )
        val groups = linkedMapOf<Key, MutableList<Pair<MtTarget, MtDiagnostic>>>()
        for ((target, diagnostic) in bundle.allDiagnostics()) {
            groups
                .getOrPut(Key(diagnostic.code, diagnostic.severity)) { mutableListOf() }
                .add(target to diagnostic)
        }
        return groups.entries
            .map { (key, entries) ->
                MtDiagnosticGroup(
                    code = key.code,
                    severity = key.severity,
                    count = entries.size,
                    targets = MtTarget.entries.filter { target -> entries.any { it.first == target } },
                    nodeIds = entries.mapNotNull { it.second.nodeId?.value }.distinct().sorted(),
                    sampleMessage = entries.first().second.message,
                )
            }.sortedWith(
                compareBy<MtDiagnosticGroup> { severityRank(it.severity) }
                    .thenByDescending { it.count }
                    .thenBy { it.code },
            )
    }

    private fun severityRank(severity: String): Int =
        when (severity) {
            MtDiagnostic.SEVERITY_ERROR -> 0
            MtDiagnostic.SEVERITY_WARNING -> 1
            MtDiagnostic.SEVERITY_INFO -> 2
            else -> 3
        }

    private fun coverage(
        bundle: MtMultiTargetResult,
        items: List<String>,
        occurrences: (String) -> Int,
    ): List<MtItemCoverage> {
        val haystacks =
            bundle.outcomes.associate { outcome ->
                outcome.target to
                    Haystack(
                        text = outcome.files.joinToString("\n") { it.path + "\n" + it.content },
                        mentions =
                            (outcome.losses + outcome.diagnostics.map { it.message })
                                .joinToString("\n"),
                    )
            }
        return items.map { item ->
            val variants = nameVariants(item)
            val status = linkedMapOf<MtTarget, MtCoverageStatus>()
            for (outcome in bundle.outcomes) {
                status[outcome.target] =
                    when {
                        outcome is MtTargetOutcome.Failed -> {
                            MtCoverageStatus.TARGET_FAILED
                        }

                        variants.any { variant -> variant in haystacks.getValue(outcome.target).text } -> {
                            MtCoverageStatus.EVIDENCED
                        }

                        variants.any { variant ->
                            variant.lowercase() in haystacks.getValue(outcome.target).mentions.lowercase()
                        } -> {
                            MtCoverageStatus.DECLARED_GAP
                        }

                        else -> {
                            MtCoverageStatus.NOT_EVIDENCED
                        }
                    }
            }
            MtItemCoverage(item = item, occurrences = occurrences(item), statusByTarget = status)
        }
    }

    private data class Haystack(
        val text: String,
        val mentions: String,
    )

    /**
     * Name spellings a backend may use for [name]: as written, PascalCase,
     * camelCase, snake_case, kebab-case and lowercase. Short variants under
     * three characters are dropped because they match everywhere.
     */
    public fun nameVariants(name: String): List<String> {
        val words = splitWords(name)
        if (words.isEmpty()) return listOf(name)
        val pascal =
            words.joinToString("") { word ->
                word.replaceFirstChar { it.uppercaseChar() }
            }
        val camel = pascal.replaceFirstChar { it.lowercaseChar() }
        val variants =
            listOf(
                name,
                pascal,
                camel,
                words.joinToString("_"),
                words.joinToString("-"),
                words.joinToString(""),
                name.lowercase(),
            )
        return variants.filter { it.length >= 3 }.distinct()
    }

    private fun splitWords(name: String): List<String> {
        val words = mutableListOf<String>()
        val current = StringBuilder()
        for (index in name.indices) {
            val ch = name[index]
            when {
                ch.isLetterOrDigit() -> {
                    val previous = name.getOrNull(index - 1)
                    if (ch.isUpperCase() &&
                        previous != null &&
                        previous.isLowerCase() &&
                        current.isNotEmpty()
                    ) {
                        words.add(current.toString().lowercase())
                        current.clear()
                    }
                    current.append(ch)
                }

                current.isNotEmpty() -> {
                    words.add(current.toString().lowercase())
                    current.clear()
                }
            }
        }
        if (current.isNotEmpty()) words.add(current.toString().lowercase())
        return words
    }
}
