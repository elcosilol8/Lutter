package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the List component. */
public object SwKindList {
    /** Static specification of the List kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "List",
            view = "List",
            category = "collection",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = ".plain",
                        note = "list-style:none",
                    ),
                    SwVariantSpec(
                        value = "divided",
                        style = ".inset",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "inset",
                        style = ".insetGrouped",
                        note = "margin:16px;border-radius:12px",
                    ),
                    SwVariantSpec(
                        value = "grouped",
                        style = ".grouped",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "sidebar",
                        style = ".sidebar",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "dense",
                        style = "",
                        note = "--row-height:40px",
                    ),
                ),
            lossMessages =
                listOf(
                    "List swipe actions are declared lost on the web and become swipeActions in SwiftUI.",
                    "List sticky headers use position sticky in CSS and pinned section headers in SwiftUI " +
                        "with different behavior.",
                ),
            props =
                listOf(
                    "variant",
                    "divided",
                    "dense",
                    "header",
                    "footer",
                    "selectionMode",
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
        if (!SwProps.bool(node, "divided", true)) {
            out += SwModifier("listRowSeparator", ".hidden", SwModifiers.Rank.PAINT)
        }
        if (SwProps.bool(node, "dense")) {
            out += SwModifier("environment", "\\.defaultMinListRowHeight, 40", SwModifiers.Rank.FRAME)
        }
        out += SwModifier("listStyle", SwListForm.listStyle(SwProps.text(node, "variant")), SwModifiers.Rank.PAINT)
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
        val header = SwListForm.sectionLines(node, ctx.indent(indent + 1))
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "List {"
        if (header.isNotEmpty()) lines += header
        val innerIndent = if (header.isEmpty()) indent + 1 else indent + 2
        val inner = SwRender.children(node, ctx, innerIndent)
        lines += if (inner.isBlank()) ctx.indent(innerIndent) + "EmptyView()" else inner
        if (header.isNotEmpty()) lines += ctx.indent(indent + 1) + "}"
        lines += ctx.indent(indent) + "}"
        val mods = modifiers(node, ctx).toMutableList()
        SwListForm.searchableModifier(node, ctx)?.let { mods += it }
        SwListForm.refreshableModifier(node)?.let { mods += it }
        return SwModifiers.chain(lines, mods, ctx.indent(indent))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "List swipe actions are declared lost on the web and become swipeActions in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "List sticky headers use position sticky in CSS and pinned section headers in SwiftUI with " +
                    "different behavior.",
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
