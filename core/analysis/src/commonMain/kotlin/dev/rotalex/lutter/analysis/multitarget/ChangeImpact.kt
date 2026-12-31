package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Impact of a document change on one target.
 */
public data class TargetImpact(
    val target: MtTarget,
    val screensToRegenerate: Set<String>,
    val categories: Set<ChangeCategory>,
    val estimatedMillis: Double,
) {
    /**
     * Returns true when the target output is unaffected.
     */
    public fun isUnaffected(): Boolean = screensToRegenerate.isEmpty()
}

/**
 * Full change impact across targets.
 */
public data class ChangeImpact(
    val diff: FingerprintDiff,
    val plan: RebuildPlan,
    val perTarget: List<TargetImpact>,
) {
    /**
     * Targets needing any regeneration.
     */
    public fun affectedTargets(): List<MtTarget> = perTarget.filter { !it.isUnaffected() }.map { it.target }

    /**
     * Markdown impact summary.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("## Change impact\n\n")
        for (line in diff.summary()) builder.append("- ").append(line).append('\n')
        builder.append('\n')
        for (impact in perTarget) {
            builder
                .append("- ")
                .append(impact.target.name)
                .append(": ")
                .append(impact.screensToRegenerate.size)
                .append(" screens, ")
                .append(formatMillis(impact.estimatedMillis))
                .append('\n')
        }
        return builder.toString()
    }
}

/**
 * Analyzes impact of moving from one document version to another.
 */
public fun analyzeChangeImpact(
    oldDocument: MtDocument,
    newDocument: MtDocument,
    targets: List<MtTarget>,
    perScreenMillis: Double = 40.0,
): ChangeImpact {
    val oldFingerprint = Fingerprinter.fingerprint(oldDocument)
    val newFingerprint = Fingerprinter.fingerprint(newDocument)
    val diff = diffFingerprints(oldFingerprint, newFingerprint)
    val plan = planRebuild(oldFingerprint, newFingerprint)
    val dirtyScreens =
        plan.steps
            .filter { it.kind == UnitKind.SCREEN }
            .map { it.unitId.removePrefix("screen:") }
            .toSet()
    val categories = mutableSetOf<ChangeCategory>()
    val oldScreens = oldDocument.screens.associateBy { it.id.value }
    for (screen in newDocument.screens) {
        val before = oldScreens[screen.id.value] ?: continue
        categories += diffNodes(before.root, screen.root).categories
        if (before.route != screen.route) categories += ChangeCategory.ROUTE
    }
    if (oldDocument.theme.contentHash() != newDocument.theme.contentHash()) {
        categories += ChangeCategory.THEME_TOKEN
    }
    if (oldDocument.schemaVersion != newDocument.schemaVersion) {
        categories += ChangeCategory.SCHEMA
    }
    val perTarget =
        targets.map { target ->
            val regenerates =
                categories.any { categoryForcesRegeneration(it, target) } ||
                    (dirtyScreens.isNotEmpty() && categories.isEmpty())
            TargetImpact(
                target = target,
                screensToRegenerate = if (regenerates) dirtyScreens else emptySet(),
                categories = categories,
                estimatedMillis = if (regenerates) dirtyScreens.size * perScreenMillis else 0.0,
            )
        }
    return ChangeImpact(diff, plan, perTarget)
}

/**
 * Line level diff summary between two generated outputs.
 */
public data class OutputDiff(
    val path: String,
    val addedLines: Int,
    val removedLines: Int,
    val unchangedLines: Int,
) {
    /**
     * Returns true when outputs are identical.
     */
    public fun isIdentical(): Boolean = addedLines == 0 && removedLines == 0

    /**
     * Churn ratio between zero and one.
     */
    public fun churnRatio(): Double {
        val total = addedLines + removedLines + unchangedLines
        return if (total == 0) 0.0 else (addedLines + removedLines).toDouble() / total
    }
}

/**
 * Computes a longest common subsequence based line diff summary.
 *
 * Quadratic in line count; intended for generated files of moderate size,
 * with a multiset fallback for very large inputs.
 */
public fun diffGeneratedFile(
    old: MtGeneratedFile,
    new: MtGeneratedFile,
): OutputDiff {
    val oldLines = old.content.lines()
    val newLines = new.content.lines()
    if (oldLines.size.toLong() * newLines.size > 4_000_000L) {
        val oldCounts = oldLines.groupingBy { it }.eachCount()
        val newCounts = newLines.groupingBy { it }.eachCount()
        var unchanged = 0
        for ((line, count) in oldCounts) {
            unchanged += minOf(count, newCounts[line] ?: 0)
        }
        return OutputDiff(
            path = new.path,
            addedLines = newLines.size - unchanged,
            removedLines = oldLines.size - unchanged,
            unchangedLines = unchanged,
        )
    }
    val table = Array(oldLines.size + 1) { IntArray(newLines.size + 1) }
    for (i in oldLines.indices.reversed()) {
        for (j in newLines.indices.reversed()) {
            table[i][j] =
                if (oldLines[i] == newLines[j]) {
                    table[i + 1][j + 1] + 1
                } else {
                    maxOf(table[i + 1][j], table[i][j + 1])
                }
        }
    }
    val unchanged = table[0][0]
    return OutputDiff(
        path = new.path,
        addedLines = newLines.size - unchanged,
        removedLines = oldLines.size - unchanged,
        unchangedLines = unchanged,
    )
}

/**
 * Diffs two generated file sets by path.
 */
public fun diffGeneratedSets(
    oldFiles: List<MtGeneratedFile>,
    newFiles: List<MtGeneratedFile>,
): List<OutputDiff> {
    val oldByPath = oldFiles.associateBy { it.path }
    val newByPath = newFiles.associateBy { it.path }
    val result = mutableListOf<OutputDiff>()
    for (path in (oldByPath.keys + newByPath.keys).sorted()) {
        val before = oldByPath[path]
        val after = newByPath[path]
        when {
            before == null && after != null -> {
                result += OutputDiff(path, after.content.lines().size, 0, 0)
            }

            before != null && after == null -> {
                result += OutputDiff(path, 0, before.content.lines().size, 0)
            }

            before != null && after != null -> {
                result += diffGeneratedFile(before, after)
            }
        }
    }
    return result
}

/**
 * Golden file check outcome.
 */
public data class GoldenCheck(
    val path: String,
    val matches: Boolean,
    val diff: OutputDiff?,
)

/**
 * Compares generated output against golden expectations.
 */
public fun checkGolden(
    generated: List<MtGeneratedFile>,
    golden: Map<String, String>,
): List<GoldenCheck> {
    val byPath = generated.associateBy { it.path }
    return golden.entries.sortedBy { it.key }.map { (path, expected) ->
        val actual = byPath[path]
        if (actual == null) {
            GoldenCheck(path, matches = false, diff = null)
        } else {
            val diff = diffGeneratedFile(MtGeneratedFile(path, expected), actual)
            GoldenCheck(path, matches = diff.isIdentical(), diff = diff)
        }
    }
}
