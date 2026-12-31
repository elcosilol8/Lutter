package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Accessibility audit over the document before generation.
 *
 * The audit checks the problems generated Flutter cannot fix by itself:
 * icon-only controls without a semantic label, images without a
 * description, tap targets smaller than the Material minimum, text below
 * a readable size, and text/background colour pairs that fail WCAG AA
 * contrast. Findings are warnings, never blockers, and each one names the
 * node so the editor can jump to it.
 */
public object FlutterAccessibility {
    /** Diagnostic code for a missing semantic label. */
    public const val MISSING_LABEL: String = "flutter.a11y_missing_label"

    /** Diagnostic code for a small tap target. */
    public const val SMALL_TAP_TARGET: String = "flutter.a11y_small_tap_target"

    /** Diagnostic code for small text. */
    public const val SMALL_TEXT: String = "flutter.a11y_small_text"

    /** Diagnostic code for low contrast text. */
    public const val LOW_CONTRAST: String = "flutter.a11y_low_contrast"

    /**
     * Material minimum tap target size in logical pixels.
     */
    public const val MIN_TAP_TARGET: Double = 48.0

    /**
     * Smallest readable text size the audit accepts without a warning.
     */
    public const val MIN_TEXT_SIZE: Double = 11.0

    /**
     * WCAG AA contrast ratio for normal text.
     */
    public const val MIN_CONTRAST: Double = 4.5

    /**
     * Audits every screen and component in [document].
     */
    public fun audit(
        document: MtDocument,
        report: FlutterReport,
    ) {
        val surface = themeSurface(document)
        for (screen in document.screens) {
            auditTree(screen.root, surface, document, report)
        }
        for (component in document.components) {
            auditTree(component.root, surface, document, report)
        }
    }

    /**
     * The theme surface colour used as the default text background, or
     * white for light themes and near black for dark themes.
     */
    public fun themeSurface(document: MtDocument): Long {
        for ((name, value) in document.theme.tokens) {
            val slot = FlutterColors.colorSchemeSlot(name)
            if (slot == "surface") {
                FlutterThemeGenerator.colorArgb(value)?.let { return it }
            }
        }
        return if (document.theme.dark) 0xFF121212L else 0xFFFFFFFFL
    }

    private fun auditTree(
        root: MtNode,
        surface: Long,
        document: MtDocument,
        report: FlutterReport,
    ) {
        fun visit(
            node: MtNode,
            background: Long,
        ) {
            val ownBackground =
                node
                    .prop("background")
                    ?.let { FlutterThemeGenerator.colorArgb(it) } ?: background
            auditNode(node, ownBackground, document, report)
            for (child in node.children) visit(child, ownBackground)
        }
        visit(root, surface)
    }

    private fun auditNode(
        node: MtNode,
        background: Long,
        document: MtDocument,
        report: FlutterReport,
    ) {
        when (node.kind) {
            "Icon" -> {
                if (node.textOrNull("contentDescription") == null &&
                    node.textOrNull("semanticsLabel") == null &&
                    node.textOrNull("tooltip") == null &&
                    node.textOrNull("onClick") != null
                ) {
                    report.warning(
                        MISSING_LABEL,
                        "tappable icon '${node.id.value}' has no contentDescription; " +
                            "screen readers will announce nothing",
                        node.id,
                    )
                }
            }

            "Image" -> {
                if (node.textOrNull("contentDescription") == null &&
                    node.boolPropOrNull("excludeSemantics") != true
                ) {
                    report.warning(
                        MISSING_LABEL,
                        "image '${node.id.value}' has no contentDescription; " +
                            "add one or mark it decorative with excludeSemantics",
                        node.id,
                    )
                }
            }

            "Button", "Fab", "Chip" -> {
                val hasLabel =
                    node.textOrNull("text") != null ||
                        node.textOrNull("label") != null ||
                        node.textOrNull("tooltip") != null ||
                        node.textOrNull("contentDescription") != null
                if (!hasLabel) {
                    report.warning(
                        MISSING_LABEL,
                        "${node.kind.lowercase()} '${node.id.value}' has no label, " +
                            "tooltip or contentDescription",
                        node.id,
                    )
                }
            }

            "TextField" -> {
                if (node.textOrNull("label") == null &&
                    node.textOrNull("placeholder") == null
                ) {
                    report.warning(
                        MISSING_LABEL,
                        "text field '${node.id.value}' has no label or placeholder",
                        node.id,
                    )
                }
            }

            "Text" -> {
                val size = node.numberPropOrNull("fontSize")
                if (size != null && size < MIN_TEXT_SIZE) {
                    report.warning(
                        SMALL_TEXT,
                        "text '${node.id.value}' is ${size}sp, below the " +
                            "${MIN_TEXT_SIZE}sp readable minimum",
                        node.id,
                    )
                }
                val foreground =
                    node
                        .prop("color")
                        ?.let { resolveColor(it, document) }
                if (foreground != null) {
                    val ratio = FlutterColors.contrastRatio(foreground, background)
                    if (ratio < MIN_CONTRAST) {
                        report.warning(
                            LOW_CONTRAST,
                            "text '${node.id.value}' contrast " +
                                "${formatRatio(ratio)}:1 against its background is " +
                                "below the WCAG AA ${MIN_CONTRAST}:1 minimum",
                            node.id,
                        )
                    }
                }
            }

            else -> {
                Unit
            }
        }
        if (isTappable(node)) {
            val width = node.numberPropOrNull("width")
            val height = node.numberPropOrNull("height")
            if ((width != null && width < MIN_TAP_TARGET) ||
                (height != null && height < MIN_TAP_TARGET)
            ) {
                report.warning(
                    SMALL_TAP_TARGET,
                    "tap target '${node.id.value}' is smaller than the " +
                        "${MIN_TAP_TARGET.toInt()}dp Material minimum",
                    node.id,
                )
            }
        }
    }

    /**
     * True when the node responds to taps.
     */
    public fun isTappable(node: MtNode): Boolean =
        node.kind in setOf("Button", "Fab", "Chip", "ListItem", "Switch", "Checkbox") ||
            node.textOrNull("onClick") != null

    /**
     * Resolves a colour value including theme token references, or null
     * when the colour is dynamic.
     */
    public fun resolveColor(
        value: MtValue,
        document: MtDocument,
    ): Long? =
        when (value) {
            is MtValue.TokenRef -> {
                document.theme.tokens.entries
                    .firstOrNull {
                        FlutterColors.normalizeTokenName(it.key) ==
                            FlutterColors.normalizeTokenName(value.name)
                    }?.let { FlutterThemeGenerator.colorArgb(it.value) }
            }

            else -> {
                FlutterThemeGenerator.colorArgb(value)
            }
        }

    /**
     * Formats a contrast ratio with one decimal, locale independent.
     */
    public fun formatRatio(ratio: Double): String {
        val rounded = (ratio * 10).toInt() / 10.0
        val whole = rounded.toInt()
        val tenth = ((rounded - whole) * 10).toInt()
        return "$whole.$tenth"
    }

    /**
     * Counts audit findings by code for a document, for editor summaries.
     */
    public fun summarize(document: MtDocument): Map<String, Int> {
        val report = FlutterReport()
        audit(document, report)
        return report.diagnostics().groupingBy { it.code }.eachCount()
    }
}
