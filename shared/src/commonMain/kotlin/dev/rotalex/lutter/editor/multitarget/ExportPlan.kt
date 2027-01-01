package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/** One file an export will write, with its origin screen when known. */
public data class MtExportFile(
    val target: MtTarget,
    val path: String,
    val screenName: String = "",
    val sizeBytes: Int = 0,
    val overwritesExisting: Boolean = false,
) {
    val fileName: String get() = path.substringAfterLast('/')
    val directory: String get() = path.substringBeforeLast('/', "")
    val extension: String get() = fileName.substringAfterLast('.', "")
}

/** Export step for one target: files, blockers and warnings. */
public data class MtTargetExportStep(
    val target: MtTarget,
    val files: List<MtExportFile>,
    val blockers: List<String> = emptyList(),
    val warnings: List<String> = emptyList(),
) {
    val canRun: Boolean get() = blockers.isEmpty()
    val totalBytes: Int get() = files.sumOf { it.sizeBytes }
    val overwriteCount: Int get() = files.count { it.overwritesExisting }
}

/**
 * Export plan across enabled targets (idea 41): what will be written
 * where, which targets are blocked by errors or unacknowledged losses,
 * and path conflicts between targets writing into the same tree.
 */
public data class MtExportPlan(
    val steps: List<MtTargetExportStep>,
) {
    val totalFiles: Int get() = steps.sumOf { it.files.size }
    val totalBytes: Int get() = steps.sumOf { it.totalBytes }
    val runnableSteps: List<MtTargetExportStep> get() = steps.filter { it.canRun }
    val blockedSteps: List<MtTargetExportStep> get() = steps.filter { !it.canRun }
    val canExportAny: Boolean get() = runnableSteps.isNotEmpty()
    val canExportAll: Boolean get() = blockedSteps.isEmpty() && steps.isNotEmpty()

    /** Paths written by more than one target, a real conflict risk. */
    public fun pathConflicts(): List<String> =
        steps
            .flatMap { it.files }
            .groupBy { it.path }
            .filter { entry ->
                entry.value
                    .map { it.target }
                    .distinct()
                    .size > 1
            }.keys
            .sorted()

    /** Duplicate paths inside a single target step. */
    public fun duplicatePaths(target: MtTarget): List<String> {
        val step = steps.firstOrNull { it.target == target } ?: return emptyList()
        return step.files
            .groupBy { it.path }
            .filter { it.value.size > 1 }
            .keys
            .sorted()
    }

    public fun summary(): String =
        totalFiles.toString() + " files for " + steps.size.toString() +
            " targets, " + blockedSteps.size.toString() + " blocked"

    public companion object {
        /**
         * Builds a plan from generation results plus editor gates. Files
         * come from the results; blockers come from diagnostics and loss
         * acknowledgement state.
         */
        public fun build(
            results: List<MtGenerationResult>,
            diagnostics: MtDiagnosticBoard,
            losses: MtLossBoard,
            existingPaths: Set<String> = emptySet(),
        ): MtExportPlan {
            val steps =
                results.map { result ->
                    val files =
                        result.files.map { file ->
                            MtExportFile(
                                target = result.target,
                                path = file.path,
                                sizeBytes = file.content.length,
                                overwritesExisting = file.path in existingPaths,
                            )
                        }
                    val blockers = mutableListOf<String>()
                    val errors = diagnostics.errorsFor(result.target)
                    if (errors > 0) {
                        blockers.add(errors.toString() + " diagnostic errors")
                    }
                    if (losses.blocksExport(result.target)) {
                        blockers.add("Unacknowledged unsupported nodes")
                    }
                    val warnings = mutableListOf<String>()
                    val overwrites = files.count { it.overwritesExisting }
                    if (overwrites > 0) {
                        warnings.add(overwrites.toString() + " files will be overwritten")
                    }
                    val unack = losses.unacknowledgedFor(result.target)
                    if (unack > 0 && !losses.blocksExport(result.target)) {
                        warnings.add(unack.toString() + " unacknowledged losses")
                    }
                    MtTargetExportStep(result.target, files, blockers, warnings)
                }
            return MtExportPlan(steps)
        }

        /**
         * Predicts the file list for a document before generation, using
         * target naming conventions: one file per screen plus theme and
         * entry files.
         */
        public fun predictFiles(
            document: MtDocument,
            targets: List<MtTarget>,
        ): List<MtExportFile> {
            val files = mutableListOf<MtExportFile>()
            for (target in targets) {
                val profile = MtTargetCatalog.profile(target)
                for (screen in document.screens) {
                    files.add(
                        MtExportFile(
                            target = target,
                            path =
                                profile.exportDirectory + "/" +
                                    profile.screenFileName(screen.name),
                            screenName = screen.name,
                        ),
                    )
                }
                files.add(
                    MtExportFile(
                        target = target,
                        path = profile.exportDirectory + "/" + profile.entryFile,
                    ),
                )
                if (document.theme.tokens.isNotEmpty()) {
                    files.add(
                        MtExportFile(
                            target = target,
                            path =
                                profile.exportDirectory + "/" +
                                    themeFileName(target),
                        ),
                    )
                }
                for (component in document.components) {
                    files.add(
                        MtExportFile(
                            target = target,
                            path =
                                profile.exportDirectory + "/components/" +
                                    profile.screenFileName(component.name),
                            screenName = component.name,
                        ),
                    )
                }
            }
            return files
        }

        private fun themeFileName(target: MtTarget): String =
            when (target) {
                MtTarget.COMPOSE_MP -> "Theme.kt"
                MtTarget.FLUTTER -> "theme.dart"
                MtTarget.REACT_NATIVE -> "theme.ts"
                MtTarget.REACT_WEB -> "theme.css"
                MtTarget.HTML_CSS -> "theme.css"
                MtTarget.SWIFTUI -> "Theme.swift"
                MtTarget.ANDROID_XML -> "themes.xml"
            }
    }
}

/** Per-target readiness checklist shown before export. */
public data class MtTargetReadiness(
    val target: MtTarget,
    val diagnosticsClean: Boolean,
    val lossesAcknowledged: Boolean,
    val previewFresh: Boolean,
    val hasLivePreview: Boolean,
) {
    val ready: Boolean get() = diagnosticsClean && lossesAcknowledged
    val score: Double
        get() =
            listOf(diagnosticsClean, lossesAcknowledged, previewFresh)
                .count { it } / 3.0

    public fun describe(): String {
        val parts = mutableListOf<String>()
        parts.add(if (diagnosticsClean) "diagnostics clean" else "diagnostic errors")
        parts.add(if (lossesAcknowledged) "losses acknowledged" else "losses pending")
        parts.add(if (previewFresh) "preview fresh" else "preview stale")
        return MtTargetCatalog.label(target) + ": " + parts.joinToString(", ")
    }
}

/** Computes readiness for every enabled target from editor state. */
public fun mtReadiness(state: MtEditorState): List<MtTargetReadiness> =
    state.enabledTargets.map { target ->
        val configs = state.previews.configs.filter { it.target == target }
        MtTargetReadiness(
            target = target,
            diagnosticsClean = state.diagnostics.errorsFor(target) == 0,
            lossesAcknowledged = !state.losses.blocksExport(target),
            previewFresh =
                configs.isNotEmpty() &&
                    configs.none { state.previews.isStale(it) },
            hasLivePreview = MtTargetCatalog.profile(target).hasLivePreview,
        )
    }

/**
 * Screenshot naming and visual-diff statistics for preview comparison.
 * Pixel data arrives as ARGB ints from whichever renderer produced it;
 * the comparison itself is pure.
 */
public object MtPreviewDiff {
    /** Stable screenshot file name for a configuration and screen. */
    public fun screenshotName(
        config: MtPreviewConfig,
        screenName: String,
    ): String {
        val screen = screenName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        return config.id + "-" + screen.ifEmpty { "screen" } + ".png"
    }

    /** Result of comparing two same-sized pixel buffers. */
    public data class DiffStats(
        val totalPixels: Int,
        val changedPixels: Int,
        val maxChannelDelta: Int,
        val meanChannelDelta: Double,
    ) {
        val changedFraction: Double
            get() = if (totalPixels == 0) 0.0 else changedPixels.toDouble() / totalPixels
        val isIdentical: Boolean get() = changedPixels == 0

        /** True when the change is big enough to flag in compare mode. */
        public fun isSignificant(threshold: Double = 0.001): Boolean = changedFraction > threshold
    }

    /**
     * Compares two ARGB buffers. A pixel counts as changed when any
     * channel differs by more than [channelTolerance], which absorbs
     * antialiasing noise between renderers.
     */
    public fun compare(
        before: IntArray,
        after: IntArray,
        channelTolerance: Int = 8,
    ): DiffStats {
        require(before.size == after.size) { "buffers must have the same size" }
        var changed = 0
        var maxDelta = 0
        var deltaSum = 0L
        for (i in before.indices) {
            val a = before[i]
            val b = after[i]
            if (a == b) continue
            var pixelMax = 0
            for (shift in intArrayOf(24, 16, 8, 0)) {
                val delta =
                    kotlin.math.abs(
                        ((a shr shift) and 0xFF) - ((b shr shift) and 0xFF),
                    )
                if (delta > pixelMax) pixelMax = delta
            }
            if (pixelMax > channelTolerance) changed++
            if (pixelMax > maxDelta) maxDelta = pixelMax
            deltaSum += pixelMax
        }
        val mean = if (before.isEmpty()) 0.0 else deltaSum.toDouble() / before.size
        return DiffStats(before.size, changed, maxDelta, mean)
    }

    /** Bounding box of changed pixels in a row-major buffer. */
    public fun changedBounds(
        before: IntArray,
        after: IntArray,
        width: Int,
        channelTolerance: Int = 8,
    ): MtRect? {
        require(width > 0) { "width must be positive" }
        var minX = Int.MAX_VALUE
        var minY = Int.MAX_VALUE
        var maxX = -1
        var maxY = -1
        for (i in before.indices) {
            if (before[i] == after[i]) continue
            var pixelMax = 0
            for (shift in intArrayOf(24, 16, 8, 0)) {
                val delta =
                    kotlin.math.abs(
                        ((before[i] shr shift) and 0xFF) - ((after[i] shr shift) and 0xFF),
                    )
                if (delta > pixelMax) pixelMax = delta
            }
            if (pixelMax <= channelTolerance) continue
            val x = i % width
            val y = i / width
            if (x < minX) minX = x
            if (y < minY) minY = y
            if (x > maxX) maxX = x
            if (y > maxY) maxY = y
        }
        if (maxX < 0) return null
        return MtRect(
            minX.toDouble(),
            minY.toDouble(),
            (maxX - minX + 1).toDouble(),
            (maxY - minY + 1).toDouble(),
        )
    }
}
