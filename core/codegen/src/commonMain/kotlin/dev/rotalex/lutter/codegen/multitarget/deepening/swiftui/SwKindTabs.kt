package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Tabs component. */
public object SwKindTabs {
    /** Static specification of the Tabs kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Tabs",
            view = "TabView",
            category = "navigation",
            childrenMode = "panels",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "primary",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "secondary",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "scrollable",
                        style = "",
                        note = "overflow-x:auto",
                    ),
                    SwVariantSpec(
                        value = "fixed",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "iconOnly",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "paged",
                        style = ".page",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Tabs indicator animation is declared lost in static HTML.",
                    "Tabs become TabView in SwiftUI; secondary tab rows need a custom segmented control.",
                ),
            props =
                listOf(
                    "selectedIndex",
                    "variant",
                    "scrollable",
                    "onSelect",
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
        val binding = SwState.bindingFor(node, "selectedIndex", ctx)
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "TabView(selection: " + binding + ") {"
        for ((index, child) in node.children.withIndex()) {
            val label =
                SwProps
                    .firstText(child, "label", "text", "title")
                    .ifBlank { "Tab " + (index + 1) }
            val icon = SwProps.text(child, "icon")
            val symbol = SwNames.symbolName(icon) ?: "circle"
            lines += SwDispatch.render(child, ctx, indent + 1)
            lines += ctx.indent(indent + 2) + ".tabItem {"
            lines += ctx.indent(indent + 3) + "Label(" + SwNames.stringLiteral(label) +
                ", systemImage: " + SwNames.stringLiteral(symbol) + ")"
            lines += ctx.indent(indent + 2) + "}"
            lines += ctx.indent(indent + 2) + ".tag(" + index + ")"
        }
        if (node.children.isEmpty()) {
            lines += ctx.indent(indent + 1) + "EmptyView()"
        }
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
                "Tabs indicator animation is declared lost in static HTML.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Tabs become TabView in SwiftUI; secondary tab rows need a custom segmented control.",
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

    /** Tab labels derived from child nodes. */
    public fun tabLabels(node: MtNode): List<String> =
        node.children.mapIndexed { index, child ->
            SwProps.firstText(child, "label", "text", "title").ifBlank { "Tab " + (index + 1) }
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
