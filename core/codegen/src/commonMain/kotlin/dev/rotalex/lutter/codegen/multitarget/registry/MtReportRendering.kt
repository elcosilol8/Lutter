package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Deterministic text, Markdown and JSON renderings of registry reports.
 *
 * Renderings contain no timestamps and no locale dependent formatting, so a
 * report can be committed next to generated code and diffed in review: any
 * change in the text means a change in generation behaviour.
 */
public object MtReportRendering {
    /**
     * Plain text consistency report, suitable for terminals and logs.
     */
    public fun consistencyText(report: MtConsistencyReport): String {
        val builder = StringBuilder()
        builder.append("Multi-target consistency: ").append(report.documentName).append('\n')
        builder.append(report.inventory.summaryLine()).append('\n')
        builder.append(report.summaryLine()).append('\n')
        builder.append('\n')
        builder.append("Targets\n")
        for (summary in report.summaries) {
            builder.append("  ").append(summary.summaryLine()).append('\n')
            if (summary.failure != null) {
                builder.append("    failure: ").append(summary.failure).append('\n')
            }
            if (summary.duplicatePaths.isNotEmpty()) {
                builder
                    .append("    duplicate paths: ")
                    .append(summary.duplicatePaths.joinToString(", "))
                    .append('\n')
            }
            if (summary.emptyFiles.isNotEmpty()) {
                builder
                    .append("    empty files: ")
                    .append(summary.emptyFiles.joinToString(", "))
                    .append('\n')
            }
        }
        builder.append('\n')
        builder.append("Coverage\n")
        builder
            .append("  screens ")
            .append(MtConsistencyReport.percent(report.screenCoverageRatio))
            .append(", kinds ")
            .append(MtConsistencyReport.percent(report.kindCoverageRatio))
            .append('\n')
        for (coverage in report.uncoveredScreens) {
            builder
                .append("  screen ")
                .append(coverage.item)
                .append(" missing on ")
                .append(slugs(coverage.missingTargets))
                .append(", declared gap on ")
                .append(slugs(coverage.gapTargets))
                .append('\n')
        }
        for (coverage in report.uncoveredKinds) {
            builder
                .append("  kind ")
                .append(coverage.item)
                .append(" missing on ")
                .append(slugs(coverage.missingTargets))
                .append(", declared gap on ")
                .append(slugs(coverage.gapTargets))
                .append('\n')
        }
        builder.append('\n')
        builder.append("Losses (").append(report.losses.size).append(" distinct)\n")
        for (entry in report.losses) {
            builder
                .append("  [")
                .append(entry.targets.joinToString(",") { it.slug })
                .append("] ")
                .append(entry.loss)
                .append('\n')
        }
        if (report.lossThemes.isNotEmpty()) {
            builder.append('\n')
            builder.append("Loss themes\n")
            for (theme in report.lossThemes) {
                builder
                    .append("  ")
                    .append(theme.theme)
                    .append(": ")
                    .append(theme.totalLosses)
                    .append(" loss(es) on ")
                    .append(theme.affectedTargets.joinToString(",") { it.slug })
                    .append('\n')
            }
        }
        if (report.diagnosticGroups.isNotEmpty()) {
            builder.append('\n')
            builder.append("Diagnostics\n")
            for (group in report.diagnosticGroups) {
                builder
                    .append("  ")
                    .append(group.severity)
                    .append(' ')
                    .append(group.code)
                    .append(" x")
                    .append(group.count)
                    .append(" on ")
                    .append(group.targets.joinToString(",") { it.slug })
                    .append(": ")
                    .append(group.sampleMessage)
                    .append('\n')
            }
        }
        return builder.toString()
    }

    /**
     * Markdown consistency report with summary and coverage tables.
     */
    public fun consistencyMarkdown(report: MtConsistencyReport): String {
        val builder = StringBuilder()
        builder.append("# Multi-target consistency: ").append(report.documentName).append("\n\n")
        builder.append("`").append(report.summaryLine()).append("`\n\n")
        builder.append("| Target | Files | Lines | Errors | Warnings | Losses | Status |\n")
        builder.append("| --- | ---: | ---: | ---: | ---: | ---: | --- |\n")
        for (summary in report.summaries) {
            builder
                .append("| ")
                .append(summary.target.label)
                .append(" | ")
                .append(summary.fileCount)
                .append(" | ")
                .append(summary.totalLines)
                .append(" | ")
                .append(summary.errorCount)
                .append(" | ")
                .append(summary.warningCount)
                .append(" | ")
                .append(summary.lossCount)
                .append(" | ")
                .append(if (summary.succeeded) "ok" else "FAILED")
                .append(" |\n")
        }
        builder.append("\n## Screen coverage\n\n")
        builder.append(coverageTable(report.screenCoverage, report.targets))
        builder.append("\n## Kind coverage\n\n")
        builder.append(coverageTable(report.kindCoverage, report.targets))
        if (report.losses.isNotEmpty()) {
            builder.append("\n## Declared losses\n\n")
            for (entry in report.losses) {
                builder
                    .append("- **")
                    .append(entry.targets.joinToString(", ") { it.slug })
                    .append("**: ")
                    .append(entry.loss)
                    .append('\n')
            }
        }
        if (report.diagnosticGroups.isNotEmpty()) {
            builder.append("\n## Diagnostics\n\n")
            builder.append("| Severity | Code | Count | Targets |\n")
            builder.append("| --- | --- | ---: | --- |\n")
            for (group in report.diagnosticGroups) {
                builder
                    .append("| ")
                    .append(group.severity)
                    .append(" | `")
                    .append(group.code)
                    .append("`")
                    .append(" | ")
                    .append(group.count)
                    .append(" | ")
                    .append(group.targets.joinToString(", ") { it.slug })
                    .append(" |\n")
            }
        }
        return builder.toString()
    }

    private fun coverageTable(
        coverage: List<MtItemCoverage>,
        targets: List<MtTarget>,
    ): String {
        if (coverage.isEmpty()) return "Nothing to cover.\n"
        val builder = StringBuilder()
        builder.append("| Item |")
        for (target in targets) builder.append(' ').append(target.slug).append(" |")
        builder.append('\n')
        builder.append("| --- |")
        for (target in targets) builder.append(" --- |")
        builder.append('\n')
        for (item in coverage) {
            builder.append("| ").append(item.item).append(" |")
            for (target in targets) {
                builder
                    .append(' ')
                    .append(coverageMark(item.statusByTarget[target]))
                    .append(" |")
            }
            builder.append('\n')
        }
        return builder.toString()
    }

    private fun coverageMark(status: MtCoverageStatus?): String =
        when (status) {
            MtCoverageStatus.EVIDENCED -> "yes"
            MtCoverageStatus.DECLARED_GAP -> "gap"
            MtCoverageStatus.NOT_EVIDENCED -> "missing"
            MtCoverageStatus.TARGET_FAILED -> "failed"
            null -> "-"
        }

    /**
     * Markdown capability matrix with one table for kinds and one for features.
     */
    public fun capabilityMarkdown(matrix: MtCapabilityMatrix): String {
        val builder = StringBuilder()
        builder.append("# Capability matrix: ").append(matrix.documentName).append("\n\n")
        builder.append("`").append(matrix.summaryLine()).append("`\n\n")
        builder.append("## Kinds\n\n")
        builder.append(capabilityTable(matrix.kindRows, matrix.targets))
        builder.append("\n## Features\n\n")
        builder.append(capabilityTable(matrix.featureRows, matrix.targets))
        builder.append("\n## Ranking\n\n")
        builder.append("| Target | Kind score | Feature score | Overall |\n")
        builder.append("| --- | ---: | ---: | ---: |\n")
        for ((target, overall) in matrix.ranking()) {
            builder
                .append("| ")
                .append(target.label)
                .append(" | ")
                .append(MtConsistencyReport.percent(matrix.kindScore(target)))
                .append(" | ")
                .append(MtConsistencyReport.percent(matrix.featureScore(target)))
                .append(" | ")
                .append(MtConsistencyReport.percent(overall))
                .append(" |\n")
        }
        return builder.toString()
    }

    private fun capabilityTable(
        rows: List<MtCapabilityRow>,
        targets: List<MtTarget>,
    ): String {
        if (rows.isEmpty()) return "Nothing judged.\n"
        val builder = StringBuilder()
        builder.append("| Item |")
        for (target in targets) builder.append(' ').append(target.slug).append(" |")
        builder.append('\n')
        builder.append("| --- |")
        for (target in targets) builder.append(" --- |")
        builder.append('\n')
        for (row in rows) {
            builder.append("| ").append(row.item).append(" |")
            for (target in targets) {
                builder
                    .append(' ')
                    .append(capabilityMark(row.capabilityByTarget[target]))
                    .append(" |")
            }
            builder.append('\n')
        }
        return builder.toString()
    }

    private fun capabilityMark(capability: MtCapability?): String =
        when (capability) {
            MtCapability.SUPPORTED -> "supported"
            MtCapability.DEGRADED -> "degraded"
            MtCapability.ABSENT -> "absent"
            MtCapability.NOT_APPLICABLE -> "n/a"
            MtCapability.TARGET_FAILED -> "failed"
            null -> "-"
        }

    /**
     * CSV capability matrix, one row per kind and feature.
     */
    public fun capabilityCsv(matrix: MtCapabilityMatrix): String {
        val builder = StringBuilder()
        builder.append("category,item")
        for (target in matrix.targets) builder.append(',').append(target.slug)
        builder.append('\n')
        for (row in matrix.rows) {
            builder.append(csvField(row.category)).append(',').append(csvField(row.item))
            for (target in matrix.targets) {
                builder.append(',').append(capabilityMark(row.capabilityByTarget[target]))
            }
            builder.append('\n')
        }
        return builder.toString()
    }

    private fun csvField(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    /**
     * JSON consistency report for tooling consumption.
     */
    public fun consistencyJson(report: MtConsistencyReport): String {
        val builder = StringBuilder()
        builder.append("{\n")
        builder.append("  \"document\": ").append(MtJsonText.quote(report.documentName)).append(",\n")
        builder.append("  \"consistent\": ").append(report.isConsistent).append(",\n")
        builder
            .append("  \"screenCoveragePercent\": ")
            .append((report.screenCoverageRatio * 100.0 + 0.5).toInt())
            .append(",\n")
        builder
            .append("  \"kindCoveragePercent\": ")
            .append((report.kindCoverageRatio * 100.0 + 0.5).toInt())
            .append(",\n")
        builder.append("  \"targets\": [\n")
        report.summaries.forEachIndexed { index, summary ->
            builder
                .append("    {\"target\": ")
                .append(MtJsonText.quote(summary.target.slug))
                .append(", \"files\": ")
                .append(summary.fileCount)
                .append(", \"lines\": ")
                .append(summary.totalLines)
                .append(", \"chars\": ")
                .append(summary.totalChars)
                .append(", \"errors\": ")
                .append(summary.errorCount)
                .append(", \"warnings\": ")
                .append(summary.warningCount)
                .append(", \"losses\": ")
                .append(summary.lossCount)
                .append(", \"succeeded\": ")
                .append(summary.succeeded)
                .append("}")
            if (index < report.summaries.lastIndex) builder.append(",")
            builder.append("\n")
        }
        builder.append("  ],\n")
        builder.append("  \"losses\": [\n")
        report.losses.forEachIndexed { index, entry ->
            builder
                .append("    {\"targets\": [")
                .append(entry.targets.joinToString(", ") { MtJsonText.quote(it.slug) })
                .append("], \"loss\": ")
                .append(MtJsonText.quote(entry.loss))
                .append("}")
            if (index < report.losses.lastIndex) builder.append(",")
            builder.append("\n")
        }
        builder.append("  ],\n")
        builder.append("  \"diagnostics\": [\n")
        report.diagnosticGroups.forEachIndexed { index, group ->
            builder
                .append("    {\"code\": ")
                .append(MtJsonText.quote(group.code))
                .append(", \"severity\": ")
                .append(MtJsonText.quote(group.severity))
                .append(", \"count\": ")
                .append(group.count)
                .append(", \"targets\": [")
                .append(group.targets.joinToString(", ") { MtJsonText.quote(it.slug) })
                .append("]}")
            if (index < report.diagnosticGroups.lastIndex) builder.append(",")
            builder.append("\n")
        }
        builder.append("  ]\n")
        builder.append("}\n")
        return builder.toString()
    }

    /**
     * Plain text export plan listing.
     */
    public fun exportPlanText(plan: MtExportPlan): String {
        val builder = StringBuilder()
        builder.append("Export plan: ").append(plan.documentName).append('\n')
        builder.append(plan.summaryLine()).append('\n')
        builder.append("Overwrite policy: ").append(plan.options.overwritePolicy.name).append('\n')
        builder.append('\n')
        for (entry in plan.entries) {
            builder
                .append("  ")
                .append(entry.target.slug)
                .append(' ')
                .append(entry.destinationPath)
                .append(" (")
                .append(entry.chars)
                .append(" chars, sha256 ")
                .append(entry.contentHash.take(12))
                .append(")\n")
        }
        for (diagnostic in plan.diagnostics()) {
            builder
                .append(diagnostic.severity)
                .append(' ')
                .append(diagnostic.code)
                .append(": ")
                .append(diagnostic.message)
                .append('\n')
        }
        return builder.toString()
    }

    /**
     * Plain text determinism verdict.
     */
    public fun determinismText(report: MtDeterminismReport): String {
        val builder = StringBuilder()
        builder.append("Determinism: ").append(report.documentName).append('\n')
        builder.append(report.summaryLine()).append('\n')
        for ((target, fingerprints) in report.targetFingerprints) {
            builder
                .append("  ")
                .append(target.slug)
                .append(' ')
                .append(fingerprints.distinct().joinToString(", ") { it.take(12) })
                .append('\n')
        }
        val difference = report.difference
        if (difference != null) {
            builder.append("First difference: ").append(difference.description).append('\n')
            builder.append("  first:  ").append(difference.firstExcerpt).append('\n')
            builder.append("  second: ").append(difference.secondExcerpt).append('\n')
        }
        return builder.toString()
    }

    /**
     * Plain text registry listing, marking missing targets.
     */
    public fun registryText(registry: MtBackendRegistry): String {
        val builder = StringBuilder()
        builder.append("Registered backends\n")
        for (descriptor in MtBackendCatalog.descriptors) {
            val present = descriptor.target in registry
            builder
                .append(if (present) "  [ok] " else "  [--] ")
                .append(descriptor.describe())
                .append(" - ")
                .append(descriptor.summary)
                .append('\n')
        }
        builder.append(registry.summaryLine()).append('\n')
        return builder.toString()
    }

    private fun slugs(targets: List<MtTarget>): String =
        if (targets.isEmpty()) "none" else targets.joinToString(",") { it.slug }
}
