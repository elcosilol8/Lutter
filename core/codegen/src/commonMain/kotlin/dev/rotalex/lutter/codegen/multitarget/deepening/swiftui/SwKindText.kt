package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Text component. */
public object SwKindText {
    /** Static specification of the Text kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Text",
            view = "Text",
            category = "content",
            childrenMode = "text",
            textProp = "text",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "body",
                        style = ".body",
                        note = "font-size:1rem;line-height:1.5",
                    ),
                    SwVariantSpec(
                        value = "title",
                        style = ".title",
                        note = "font-size:1.75rem;font-weight:700",
                    ),
                    SwVariantSpec(
                        value = "headline",
                        style = ".headline",
                        note = "font-size:1.25rem;font-weight:600",
                    ),
                    SwVariantSpec(
                        value = "caption",
                        style = ".caption",
                        note = "font-size:0.75rem",
                    ),
                    SwVariantSpec(
                        value = "label",
                        style = ".subheadline",
                        note = "font-size:0.875rem;font-weight:500",
                    ),
                    SwVariantSpec(
                        value = "display",
                        style = ".largeTitle",
                        note = "font-size:2.5rem;font-weight:800",
                    ),
                    SwVariantSpec(
                        value = "mono",
                        style = ".body.monospaced()",
                        note = "font-family:ui-monospace,monospace",
                    ),
                    SwVariantSpec(
                        value = "quote",
                        style = ".body.italic()",
                        note = "font-style:italic",
                    ),
                ),
            lossMessages =
                listOf(
                    "Text overflow ellipsis needs line-clamp in CSS and lineLimit plus truncationMode in " +
                        "SwiftUI; middle truncation is declared lost on the web.",
                    "Selectable text uses user-select in CSS and textSelection in SwiftUI with different granularity.",
                ),
            props =
                listOf(
                    "style",
                    "fontSize",
                    "fontWeight",
                    "color",
                    "maxLines",
                    "align",
                    "selectable",
                    "italic",
                    "underline",
                    "letterSpacing",
                    "lineHeight",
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
        val declared = SwProps.text(node, "style")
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
        out += SwModifier("font", SwValues.textStyle(SwProps.text(node, "style", "body")), SwModifiers.Rank.PAINT)
        val fontSize = SwProps.num(node, "fontSize", 0.0)
        if (fontSize > 0.0) {
            out += SwModifier("font", ".system(size: " + SwValues.number(fontSize) + ")", SwModifiers.Rank.PAINT)
        }
        val fontWeight = SwProps.text(node, "fontWeight")
        if (fontWeight.isNotBlank()) {
            out += SwModifier("fontWeight", SwValues.fontWeight(fontWeight), SwModifiers.Rank.PAINT)
        }
        SwProps.colorExpr(node, "color")?.let {
            out += SwModifier("foregroundStyle", it, SwModifiers.Rank.PAINT)
        }
        val maxLines = SwProps.int(node, "maxLines", 0)
        if (maxLines > 0) {
            out += SwModifier("lineLimit", maxLines.toString(), SwModifiers.Rank.FRAME)
            out += SwModifier("truncationMode", ".tail", SwModifiers.Rank.FRAME)
        }
        val align = SwProps.text(node, "align")
        if (align.isNotBlank()) {
            val alignment =
                when (align) {
                    "center" -> ".center"
                    "end", "trailing" -> ".trailing"
                    else -> ".leading"
                }
            out += SwModifier("multilineTextAlignment", alignment, SwModifiers.Rank.PAINT)
        }
        if (SwProps.bool(node, "selectable")) {
            out += SwModifier("textSelection", ".enabled", SwModifiers.Rank.INTERACTION)
        }
        if (SwProps.bool(node, "italic")) out += SwModifier("italic", "", SwModifiers.Rank.PAINT)
        if (SwProps.bool(node, "underline")) out += SwModifier("underline", "", SwModifiers.Rank.PAINT)
        val letterSpacing = SwProps.num(node, "letterSpacing", 0.0)
        if (letterSpacing != 0.0) {
            out += SwModifier("tracking", SwValues.number(letterSpacing), SwModifiers.Rank.PAINT)
        }
        val lineHeight = SwProps.num(node, "lineHeight", 0.0)
        if (lineHeight > 0.0) {
            out += SwModifier("lineSpacing", SwValues.number(lineHeight), SwModifiers.Rank.PAINT)
        }
        if (!SwProps.has(node, "fontSize") && SwProps.text(node, "style").isBlank()) {
            out += SwModifier("font", ".body", SwModifiers.Rank.PAINT)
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
        val bound = SwProps.bindingPath(node, "text")
        val expression =
            if (bound != null) {
                "Text(" + SwExpr.reference(bound) + ")"
            } else {
                "Text(" + SwNames.stringLiteral(SwProps.text(node, "text")) + ")"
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
                "Text overflow ellipsis needs line-clamp in CSS and lineLimit plus truncationMode in " +
                    "SwiftUI; middle truncation is declared lost on the web.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Selectable text uses user-select in CSS and textSelection in SwiftUI with different granularity.",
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
