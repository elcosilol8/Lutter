package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Badge component. */
public object SwKindBadge {
    /** Static specification of the Badge kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Badge",
            view = "Text",
            category = "feedback",
            childrenMode = "text",
            textProp = "text",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "dot",
                        style = "",
                        note = "width:8px;height:8px;border-radius:50%",
                    ),
                    SwVariantSpec(
                        value = "count",
                        style = "",
                        note = "min-width:16px;border-radius:8px",
                    ),
                    SwVariantSpec(
                        value = "label",
                        style = "",
                        note = "border-radius:8px;padding:2px 6px",
                    ),
                    SwVariantSpec(
                        value = "error",
                        style = "",
                        note = "background:var(--color-error)",
                    ),
                    SwVariantSpec(
                        value = "success",
                        style = "",
                        note = "background:var(--color-success)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Badge overflow cap such as 99 plus is computed at generation time for literals and " +
                        "declared lost for bindings without script.",
                ),
            props =
                listOf(
                    "value",
                    "text",
                    "maxCount",
                    "variant",
                    "color",
                    "visible",
                    "padding",
                    "margin",
                    "width",
                    "height",
                    "fillMaxWidth",
                    "fillMaxHeight",
                    "background",
                    "cornerRadius",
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
        val text = badgeText(node)
        if (text.isEmpty()) return ctx.indent(indent) + "EmptyView()"
        val expression = "Text(" + SwNames.stringLiteral(text) + ")"
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Badge overflow cap such as 99 plus is computed at generation time for literals and " +
                    "declared lost for bindings without script.",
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

    /** Badge text with overflow cap applied. */
    public fun badgeText(node: MtNode): String {
        val text = SwProps.text(node, "text")
        if (text.isNotBlank()) return text
        if (!SwProps.has(node, "value")) return ""
        val value = SwProps.int(node, "value", 0)
        val cap = SwProps.int(node, "maxCount", 99)
        return if (value > cap) cap.toString() + "+" else value.toString()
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
