package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Icon component. */
public object SwKindIcon {
    /** Static specification of the Icon kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Icon",
            view = "Image",
            category = "content",
            childrenMode = "none",
            textProp = "contentDescription",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "small",
                        style = ".caption",
                        note = "width:16px;height:16px",
                    ),
                    SwVariantSpec(
                        value = "medium",
                        style = ".body",
                        note = "width:24px;height:24px",
                    ),
                    SwVariantSpec(
                        value = "large",
                        style = ".title2",
                        note = "width:32px;height:32px",
                    ),
                    SwVariantSpec(
                        value = "filled",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "outlined",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "tinted",
                        style = "",
                        note = "color:var(--color-primary)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Icon names map to SF Symbols in SwiftUI and inline SVG symbols on the web; unmapped " +
                        "names are declared losses.",
                    "Two-tone and animated icons degrade to a single glyph in both targets.",
                ),
            props =
                listOf(
                    "icon",
                    "size",
                    "tint",
                    "decorative",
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
    public fun variantOf(node: MtNode): SwVariantSpec = spec.variants.first()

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
        val size = SwProps.num(node, "size", 0.0)
        if (size > 0.0) {
            out +=
                SwModifier(
                    "frame",
                    "width: " + SwValues.number(size) + ", height: " + SwValues.number(size),
                    SwModifiers.Rank.FRAME,
                )
        }
        SwProps.colorExpr(node, "tint")?.let {
            out += SwModifier("tint", it, SwModifiers.Rank.PAINT)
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
        val icon = SwProps.text(node, "icon", "info")
        val symbol = SwNames.symbolName(icon)
        if (symbol == null) {
            ctx.loss(
                "swiftui.icon.unmapped",
                "Icon",
                "Icon " + icon + " has no SF Symbol mapping and renders as a placeholder.",
            )
        }
        val expression =
            "Image(systemName: " +
                SwNames.stringLiteral(symbol ?: "questionmark.circle") + ")"
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Icon names map to SF Symbols in SwiftUI and inline SVG symbols on the web; unmapped names " +
                    "are declared losses.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Two-tone and animated icons degrade to a single glyph in both targets.",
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
        val icon = SwProps.text(node, "icon")
        if (icon.isNotBlank() && !SwSymbols.isMapped(icon)) {
            out +=
                SwLoss(
                    SwLosses.code(spec.kind, "unmapped-symbol"),
                    spec.kind,
                    "Icon " + icon + " has no SF Symbol mapping.",
                )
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
