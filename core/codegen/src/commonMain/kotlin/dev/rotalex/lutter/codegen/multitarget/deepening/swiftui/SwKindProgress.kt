package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Progress component. */
public object SwKindProgress {
    /** Static specification of the Progress kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Progress",
            view = "ProgressView",
            category = "feedback",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "linear",
                        style = ".linear",
                        note = "height:4px",
                    ),
                    SwVariantSpec(
                        value = "circular",
                        style = ".circular",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "indeterminate",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "buffer",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "thick",
                        style = "",
                        note = "height:8px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Progress buffer value is declared lost in both targets.",
                    "Circular progress sizing uses controlSize in SwiftUI and SVG stroke geometry on the web.",
                ),
            props =
                listOf(
                    "value",
                    "min",
                    "max",
                    "label",
                    "variant",
                    "color",
                    "indeterminate",
                    "padding",
                    "margin",
                    "width",
                    "height",
                    "fillMaxWidth",
                    "fillMaxHeight",
                    "background",
                    "cornerRadius",
                    "visible",
                    "contentDescription",
                    "testTag",
                    "opacity",
                ),
        )

    /** Variant selected by the node props. */
    public fun variantOf(node: MtNode): SwVariantSpec {
        val declared = SwProps.text(node, "variant")
        if (declared.isNotBlank()) return spec.variant(declared)
        return spec.variants.first()
    }

    /** Modifier name that applies the variant style for this kind. */
    public fun variantStyleName(kind: String): String =
        when (kind) {
            "Button", "Chip", "Fab" -> "buttonStyle"
            "TextField" -> "textFieldStyle"
            "Switch", "Checkbox" -> "toggleStyle"
            "List" -> "listStyle"
            "Progress" -> "progressViewStyle"
            "Tabs" -> "tabViewStyle"
            else -> "controlSize"
        }

    /** Ordered modifiers for this node, layout before paint before a11y. */
    public fun modifiers(
        node: MtNode,
        ctx: SwContext,
    ): List<SwModifier> {
        val kindForVariant = spec.kind
        val out = mutableListOf<SwModifier>()
        out += SwModifiers.common(node)
        val variantStyle = variantOf(node).style
        if (variantStyle.startsWith(".")) {
            out += SwModifier(variantStyleName(kindForVariant), variantStyle, SwModifiers.Rank.PAINT)
        }
        SwProps.colorExpr(node, "color")?.let {
            out += SwModifier("foregroundStyle", it, SwModifiers.Rank.PAINT)
        }
        out += SwA11y.modifiers(node, ctx.options)
        return SwModifiers.ordered(SwModifiers.dedupe(out))
    }

    /** State declaration this node needs, when it is stateful. */
    public fun stateDecl(node: MtNode): SwStateDecl? = SwState.declFor(node)

    /** Renders the node and its subtree to a SwiftUI view. */
    public fun render(
        node: MtNode,
        ctx: SwContext,
        indent: Int,
    ): String {
        val label = SwProps.text(node, "label")
        val expression =
            if (SwProps.bool(node, "indeterminate")) {
                "ProgressView(" + SwNames.stringLiteral(label) + ")"
            } else {
                val min = SwProps.num(node, "min", 0.0)
                val max = SwProps.num(node, "max", 1.0)
                val value = SwProps.num(node, "value", min)
                "ProgressView(" + SwNames.stringLiteral(label) + ", value: " +
                    SwValues.number(value) + ", total: " + SwValues.number(max - min) + ")"
            }
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Progress buffer value is declared lost in both targets.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Circular progress sizing uses controlSize in SwiftUI and SVG stroke geometry on the web.",
            )
        for (prop in node.props) {
            if (prop.name !in spec.props) {
                out +=
                    SwLoss(
                        SwLosses.code(spec.kind, "unknown-prop"),
                        spec.kind,
                        "Property " + prop.name + " has no SwiftUI mapping on " + spec.kind + ".",
                    )
            }
        }
        return out
    }

    /** Accessibility audit findings for this node. */
    public fun audit(node: MtNode): List<String> = SwA11y.audit(node)

    /** Completion fraction between zero and one. */
    public fun progressFraction(node: MtNode): Double {
        if (SwProps.bool(node, "indeterminate")) return 0.0
        val min = SwProps.num(node, "min", 0.0)
        val max = SwProps.num(node, "max", 1.0)
        if (max <= min) return 0.0
        return ((SwProps.num(node, "value", min) - min) / (max - min)).coerceIn(0.0, 1.0)
    }

    /** Preview snippet exercising this kind in isolation. */
    public fun previewSnippet(node: MtNode): String {
        val ctx = SwContext()
        val rendered = render(node, ctx, 1)
        val lines = mutableListOf<String>()
        lines += "#Preview(" + SwNames.stringLiteral(spec.kind) + ") {"
        lines += rendered
        lines += "    .padding()"
        lines += "}"
        return lines.joinToString("\n")
    }
}
