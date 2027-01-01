package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Grid component. */
public object SwKindGrid {
    /** Static specification of the Grid kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Grid",
            view = "LazyVGrid",
            category = "layout",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "fixed",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "adaptive",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "staggered",
                        style = "",
                        note = "columns:2",
                    ),
                    SwVariantSpec(
                        value = "dense",
                        style = "",
                        note = "grid-auto-flow:dense",
                    ),
                    SwVariantSpec(
                        value = "masonry",
                        style = "",
                        note = "columns:3",
                    ),
                ),
            lossMessages =
                listOf(
                    "Grid staggered and masonry layouts degrade to CSS columns on the web and are declared " +
                        "lost in SwiftUI grids.",
                    "Grid item spans need gridColumnSpan equivalents that SwiftUI lazy grids do not provide.",
                ),
            props =
                listOf(
                    "columns",
                    "minCellWidth",
                    "gap",
                    "variant",
                    "dense",
                    "rowHeight",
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
        if (SwProps.bool(node, "dense")) {
            out += SwModifier("environment", "\\.defaultMinListRowHeight, 40", SwModifiers.Rank.FRAME)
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
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "LazyVGrid(columns: " + SwListForm.gridColumns(node) +
            ", spacing: " + SwValues.number(SwProps.num(node, "gap", 12.0)) + ") {"
        val inner = SwRender.children(node, ctx, indent + 1)
        lines += if (inner.isBlank()) ctx.indent(indent + 1) + "EmptyView()" else inner
        lines += ctx.indent(indent) + "}"
        return SwModifiers.chain(lines, modifiers(node, ctx), ctx.indent(indent))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Grid staggered and masonry layouts degrade to CSS columns on the web and are declared lost " +
                    "in SwiftUI grids.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Grid item spans need gridColumnSpan equivalents that SwiftUI lazy grids do not provide.",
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

    /** Column count after applying the adaptive minimum cell width. */
    public fun effectiveColumns(
        node: MtNode,
        containerWidthPx: Int,
    ): Int {
        val fixed = SwProps.int(node, "columns", 0)
        if (fixed > 0) return fixed
        val minCell = SwProps.num(node, "minCellWidth", 160.0).coerceAtLeast(1.0)
        val gap = SwProps.num(node, "gap", 12.0)
        val count = ((containerWidthPx + gap) / (minCell + gap)).toInt()
        return count.coerceAtLeast(1)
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
