package dev.rotalex.lutter.model.multitarget

/**
 * One accessibility finding with a remediation hint.
 */
public data class MtA11yFinding(
    val code: String,
    val severity: String,
    val message: String,
    val nodeId: MtId,
    val hint: String,
)

/**
 * Static accessibility audit over the neutral tree.
 */
public object MtAccessibility {
    /**
     * Minimum recommended touch target size in density independent units.
     */
    public const val MIN_TOUCH_TARGET: Double = 48.0

    /**
     * Effective accessibility label of a node.
     */
    public fun labelOf(node: MtNode): String {
        val description = node.textProp(MtProps.CONTENT_DESCRIPTION)
        if (description.isNotBlank()) return description
        val label = node.textProp(MtProps.LABEL)
        if (label.isNotBlank()) return label
        val text = node.textProp(MtProps.TEXT)
        if (text.isNotBlank()) return text
        return node.textProp("title")
    }

    /**
     * Accessibility role of a node, honoring an explicit override.
     */
    public fun roleOf(node: MtNode): String {
        val explicit = node.textProp("role")
        if (explicit.isNotBlank()) return explicit
        return MtKindCatalog.spec(node.kind)?.accessibilityRole ?: "group"
    }

    /**
     * Nodes reachable by sequential focus navigation, in order.
     */
    public fun focusOrder(root: MtNode): List<MtNode> =
        MtTree.preorder(root).filter { node ->
            val spec = MtKindCatalog.spec(node.kind)
            spec?.interactive == true &&
                node.boolProp(MtProps.ENABLED, true) &&
                node.boolProp(MtProps.VISIBLE, true)
        }

    /**
     * Audits one tree against label, target size and contrast rules.
     */
    public fun audit(
        root: MtNode,
        theme: MtTheme = MtTokens.defaultLight(),
    ): List<MtA11yFinding> {
        val findings = mutableListOf<MtA11yFinding>()
        for (node in MtTree.preorder(root)) {
            val spec = MtKindCatalog.spec(node.kind) ?: continue
            if (!node.boolProp(MtProps.VISIBLE, true)) continue
            if (spec.interactive && labelOf(node).isBlank()) {
                findings.add(
                    MtA11yFinding(
                        code = "a11y.missing-label",
                        severity = MtDiagnostic.SEVERITY_ERROR,
                        message = node.kind + " has no accessible label",
                        nodeId = node.id,
                        hint = "Set label or contentDescription",
                    ),
                )
            }
            if (node.kind in listOf(MtNodeKinds.IMAGE, MtNodeKinds.ICON, MtNodeKinds.AVATAR) &&
                node.textProp(MtProps.CONTENT_DESCRIPTION).isBlank() &&
                node.textProp(MtProps.LABEL).isBlank()
            ) {
                findings.add(
                    MtA11yFinding(
                        code = "a11y.image-unlabeled",
                        severity = MtDiagnostic.SEVERITY_WARNING,
                        message = node.kind + " has no content description",
                        nodeId = node.id,
                        hint = "Describe the image or mark it decorative",
                    ),
                )
            }
            if (spec.interactive) {
                val width = node.numberProp(MtProps.WIDTH, spec.defaultWidth)
                val height = node.numberProp(MtProps.HEIGHT, spec.defaultHeight)
                if ((width in 1.0..<MIN_TOUCH_TARGET) || (height in 1.0..<MIN_TOUCH_TARGET)) {
                    findings.add(
                        MtA11yFinding(
                            code = "a11y.small-target",
                            severity = MtDiagnostic.SEVERITY_WARNING,
                            message = node.kind + " touch target below 48dp",
                            nodeId = node.id,
                            hint = "Increase width and height to at least 48",
                        ),
                    )
                }
            }
            val foreground =
                node.prop(MtProps.COLOR)?.let {
                    MtTokens.resolveValue(theme, it).asColorOrNull()
                }
            val background =
                node.prop(MtProps.BACKGROUND)?.let {
                    MtTokens.resolveValue(theme, it).asColorOrNull()
                }
            if (foreground != null && background != null) {
                val ratio = MtColors.contrastRatio(foreground, background)
                val fontSize = node.numberProp(MtProps.FONT_SIZE, 16.0)
                val threshold = if (fontSize >= 18.0) 3.0 else 4.5
                if (ratio < threshold) {
                    findings.add(
                        MtA11yFinding(
                            code = "a11y.low-contrast",
                            severity = MtDiagnostic.SEVERITY_WARNING,
                            message =
                                "Contrast " + MtNumbers.formatFixed(ratio, 2) +
                                    " below " + MtNumbers.format(threshold),
                            nodeId = node.id,
                            hint = "Darken the foreground or lighten the background",
                        ),
                    )
                }
            }
            if (node.kind == MtNodeKinds.TEXT) {
                val fontSize = node.numberProp(MtProps.FONT_SIZE, 16.0)
                if (fontSize > 0.0 && fontSize < 11.0) {
                    findings.add(
                        MtA11yFinding(
                            code = "a11y.small-text",
                            severity = MtDiagnostic.SEVERITY_WARNING,
                            message = "Text size below 11sp",
                            nodeId = node.id,
                            hint = "Use at least 12sp for body text",
                        ),
                    )
                }
            }
        }
        val labels = focusOrder(root).map { labelOf(it) }.filter { it.isNotBlank() }
        val duplicated = labels.groupBy { it }.filterValues { it.size > 1 }.keys
        for (label in duplicated) {
            val node = focusOrder(root).first { labelOf(it) == label }
            findings.add(
                MtA11yFinding(
                    code = "a11y.duplicate-label",
                    severity = MtDiagnostic.SEVERITY_INFO,
                    message = "Multiple controls share label " + label,
                    nodeId = node.id,
                    hint = "Make control labels distinct",
                ),
            )
        }
        return findings
    }

    /**
     * Audits every screen of a document.
     */
    public fun auditDocument(document: MtDocument): List<MtA11yFinding> =
        document.screens.flatMap { audit(it.root, document.theme) }

    /**
     * Score from zero to one hundred; errors cost more than warnings.
     */
    public fun score(findings: List<MtA11yFinding>): Int {
        var result = 100
        for (finding in findings) {
            result -=
                when (finding.severity) {
                    MtDiagnostic.SEVERITY_ERROR -> 10
                    MtDiagnostic.SEVERITY_WARNING -> 4
                    else -> 1
                }
        }
        return result.coerceIn(0, 100)
    }
}

/**
 * Intrinsic size estimation used by editors before a runtime exists.
 */
public object MtLayoutHints {
    /**
     * Estimated width and height pair.
     */
    public data class Size(
        val width: Double,
        val height: Double,
    )

    /**
     * Estimates the intrinsic size of a subtree.
     */
    public fun estimate(node: MtNode): Size {
        val spec = MtKindCatalog.spec(node.kind)
        val explicitWidth = node.prop(MtProps.WIDTH)?.asNumberOrNull()
        val explicitHeight = node.prop(MtProps.HEIGHT)?.asNumberOrNull()
        val padding = node.numberProp(MtProps.PADDING, 0.0)
        val gap = node.numberProp(MtProps.GAP, 0.0)
        val childSizes =
            node.children
                .filter { it.boolProp(MtProps.VISIBLE, true) }
                .map { estimate(it) }
        val content: Size =
            when (node.kind) {
                MtNodeKinds.COLUMN, MtNodeKinds.LIST, MtNodeKinds.SCROLL -> {
                    Size(
                        width = (childSizes.maxOfOrNull { it.width } ?: 0.0),
                        height =
                            childSizes.sumOf { it.height } +
                                gap * maxOf(0, childSizes.size - 1),
                    )
                }

                MtNodeKinds.ROW, MtNodeKinds.BOTTOM_BAR, MtNodeKinds.TABS -> {
                    Size(
                        width =
                            childSizes.sumOf { it.width } +
                                gap * maxOf(0, childSizes.size - 1),
                        height = (childSizes.maxOfOrNull { it.height } ?: 0.0),
                    )
                }

                MtNodeKinds.GRID -> {
                    val columns = node.numberProp("columns", 2.0).toInt().coerceAtLeast(1)
                    val rows = (childSizes.size + columns - 1) / columns
                    val cellWidth = childSizes.maxOfOrNull { it.width } ?: 0.0
                    val cellHeight = childSizes.maxOfOrNull { it.height } ?: 0.0
                    Size(
                        width = cellWidth * columns + gap * (columns - 1),
                        height = cellHeight * rows + gap * maxOf(0, rows - 1),
                    )
                }

                MtNodeKinds.TEXT -> {
                    val fontSize = node.numberProp(MtProps.FONT_SIZE, 16.0)
                    val text = node.textProp(MtProps.TEXT)
                    Size(width = text.length * fontSize * 0.55, height = fontSize * 1.4)
                }

                MtNodeKinds.BUTTON, MtNodeKinds.CHIP -> {
                    val label = node.textProp(MtProps.LABEL)
                    Size(
                        width = maxOf(spec?.defaultWidth ?: 0.0, label.length * 9.0 + 32.0),
                        height = spec?.defaultHeight ?: 48.0,
                    )
                }

                else -> {
                    Size(
                        width = maxOf(spec?.defaultWidth ?: 0.0, childSizes.maxOfOrNull { it.width } ?: 0.0),
                        height = maxOf(spec?.defaultHeight ?: 0.0, childSizes.maxOfOrNull { it.height } ?: 0.0),
                    )
                }
            }
        return Size(
            width = explicitWidth ?: (content.width + padding * 2),
            height = explicitHeight ?: (content.height + padding * 2),
        )
    }

    /**
     * True when the estimated size fits the given bounds.
     */
    public fun fits(
        node: MtNode,
        maxWidth: Double,
        maxHeight: Double,
    ): Boolean {
        val size = estimate(node)
        return size.width <= maxWidth && size.height <= maxHeight
    }

    /**
     * Nodes whose estimated width exceeds the bound, worst first.
     */
    public fun overflowing(
        root: MtNode,
        maxWidth: Double,
    ): List<Pair<MtNode, Double>> =
        MtTree
            .preorder(root)
            .map { it to estimate(it).width }
            .filter { it.second > maxWidth }
            .sortedByDescending { it.second }
}
