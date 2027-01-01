package dev.rotalex.lutter.model.multitarget

/**
 * Human readable document reports in Markdown.
 */
public object MtReport {
    /**
     * Full Markdown report: stats, screens, validation, losses, a11y.
     */
    public fun markdown(document: MtDocument): String {
        val builder = StringBuilder()
        val stats = MtDocumentOps.stats(document)
        builder.append("# ").append(document.name).append("\n\n")
        builder.append("- Schema version: ").append(document.schemaVersion).append('\n')
        builder.append("- Screens: ").append(stats.screenCount).append('\n')
        builder.append("- Components: ").append(stats.componentCount).append('\n')
        builder.append("- Resources: ").append(stats.resourceCount).append('\n')
        builder.append("- Nodes: ").append(stats.totalNodes).append('\n')
        builder.append("- Max depth: ").append(stats.maxDepth).append('\n')
        builder.append("- Tokens referenced: ").append(stats.tokenCount).append('\n')
        builder.append("- Bindings referenced: ").append(stats.bindingCount).append('\n')
        builder.append("- Actions: ").append(stats.actionCount).append("\n\n")
        builder.append("## Screens\n\n")
        builder.append("| Screen | Route | Nodes |\n")
        builder.append("| --- | --- | --- |\n")
        for (screen in document.screens) {
            builder
                .append("| ")
                .append(screen.name)
                .append(" | ")
                .append(screen.route.ifEmpty { "-" })
                .append(" | ")
                .append(MtTree.count(screen.root))
                .append(" |\n")
        }
        builder.append("\n## Node kinds\n\n")
        for ((kind, count) in stats.kindCounts.entries.sortedByDescending { it.value }) {
            builder
                .append("- ")
                .append(kind)
                .append(": ")
                .append(count)
                .append('\n')
        }
        val validation = MtValidator.validate(document)
        builder.append("\n## Validation\n\n")
        builder.append(validation.summary()).append("\n\n")
        for (diagnostic in validation.diagnostics) {
            builder
                .append("- [")
                .append(diagnostic.severity)
                .append("] ")
                .append(diagnostic.code)
                .append(": ")
                .append(diagnostic.message)
                .append('\n')
        }
        builder.append("\n## Target losses\n\n")
        builder.append("| Target | Losses | Native coverage |\n")
        builder.append("| --- | --- | --- |\n")
        for (target in MtTarget.entries) {
            builder
                .append("| ")
                .append(target.label)
                .append(" | ")
                .append(MtLosses.analyze(document, target).size)
                .append(" | ")
                .append(MtNumbers.formatFixed(MtCapabilities.coverage(target) * 100, 0))
                .append("% |\n")
        }
        val findings = MtAccessibility.auditDocument(document)
        builder.append("\n## Accessibility\n\n")
        builder.append("Score: ").append(MtAccessibility.score(findings)).append("/100\n\n")
        for (finding in findings) {
            builder
                .append("- [")
                .append(finding.severity)
                .append("] ")
                .append(finding.message)
                .append(" (")
                .append(finding.hint)
                .append(")\n")
        }
        return builder.toString()
    }

    /**
     * Compact one line summary.
     */
    public fun summaryLine(document: MtDocument): String {
        val stats = MtDocumentOps.stats(document)
        val validation = MtValidator.validate(document)
        return document.name + ": " + stats.screenCount + " screens, " +
            stats.totalNodes + " nodes, " + validation.summary()
    }

    /**
     * Outline of every screen tree.
     */
    public fun outlines(document: MtDocument): String {
        val builder = StringBuilder()
        for (screen in document.screens) {
            builder.append(screen.name)
            if (screen.route.isNotEmpty()) {
                builder.append(" (").append(screen.route).append(')')
            }
            builder.append('\n')
            builder.append(MtTree.outline(screen.root)).append("\n\n")
        }
        return builder.toString().trimEnd()
    }
}

/**
 * Clipboard serialization for copy and paste of subtrees.
 */
public object MtClipboard {
    /**
     * Marker identifying clipboard payloads.
     */
    public const val MARKER: String = "lutter-multitarget-node"

    /**
     * Serializes a subtree for the clipboard.
     */
    public fun copy(node: MtNode): String {
        val payload =
            MtJsonBuilder.obj(
                "marker" to MtJson.Str(MARKER),
                "version" to MtJson.Num(MtSchema.CURRENT_VERSION.toDouble()),
                "node" to MtJsonCodec.encodeNode(node),
            )
        return MtJsonWriter.writePretty(payload)
    }

    /**
     * True when text looks like a clipboard payload.
     */
    public fun isPayload(text: String): Boolean {
        val json = MtJsonParser.parseOrNull(text) as? MtJson.Obj ?: return false
        return json.string("marker") == MARKER
    }

    /**
     * Parses a clipboard payload, or null when it is not one.
     */
    public fun paste(text: String): MtNode? {
        val json = MtJsonParser.parseOrNull(text) as? MtJson.Obj ?: return null
        if (json.string("marker") != MARKER) return null
        val nodeJson = json.entries["node"] ?: return null
        return try {
            MtJsonCodec.decodeNode(nodeJson)
        } catch (failure: MtDecodeException) {
            null
        }
    }

    /**
     * Pastes with fresh ids so repeated pastes never collide.
     */
    public fun pasteWithFreshIds(
        text: String,
        prefix: String,
    ): MtNode? {
        val node = paste(text) ?: return null
        return MtTree.cloneWithFreshIds(node, prefix)
    }
}
