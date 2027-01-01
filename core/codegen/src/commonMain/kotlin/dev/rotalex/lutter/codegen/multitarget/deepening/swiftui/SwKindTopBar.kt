package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the TopBar component. */
public object SwKindTopBar {
    /** Static specification of the TopBar kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "TopBar",
            view = "HStack",
            category = "navigation",
            childrenMode = "slots",
            textProp = "title",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "small",
                        style = "",
                        note = "min-height:56px",
                    ),
                    SwVariantSpec(
                        value = "medium",
                        style = "",
                        note = "min-height:112px",
                    ),
                    SwVariantSpec(
                        value = "large",
                        style = "",
                        note = "min-height:152px",
                    ),
                    SwVariantSpec(
                        value = "centered",
                        style = "",
                        note = "justify-content:center",
                    ),
                    SwVariantSpec(
                        value = "transparent",
                        style = "",
                        note = "background:transparent",
                    ),
                    SwVariantSpec(
                        value = "elevated",
                        style = "",
                        note = "box-shadow:0 2px 8px rgb(0 0 0 / 0.16)",
                    ),
                ),
            lossMessages =
                listOf(
                    "TopBar collapsing behavior on scroll is declared lost in static HTML and approximated " +
                        "with navigationBarTitleDisplayMode in SwiftUI.",
                    "TopBar becomes a toolbar in SwiftUI; custom backgrounds need toolbarBackground.",
                ),
            props =
                listOf(
                    "title",
                    "subtitle",
                    "navigationIcon",
                    "centered",
                    "elevated",
                    "variant",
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
        if (SwProps.bool(node, "centered")) {
            out += SwModifier("navigationBarTitleDisplayMode", ".inline", SwModifiers.Rank.INTERACTION)
        }
        val variantStyle = variantOf(node).style
        if (variantStyle.startsWith(".")) {
            out += SwModifier(variantStyleName(kindForVariant), variantStyle, SwModifiers.Rank.PAINT)
        }
        out += SwNavigation.toolbarModifiers(node)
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
        lines += ctx.indent(indent) + "HStack(spacing: 16) {"
        val navigationIcon = SwProps.text(node, "navigationIcon")
        if (navigationIcon.isNotBlank()) {
            val symbol = SwNames.symbolName(navigationIcon) ?: "chevron.left"
            lines += ctx.indent(indent + 1) + "Button(action: { }) {"
            lines += ctx.indent(indent + 2) + "Image(systemName: " +
                SwNames.stringLiteral(symbol) + ")"
            lines += ctx.indent(indent + 1) + "}"
        }
        val title = SwProps.text(node, "title")
        if (title.isNotBlank()) {
            lines += ctx.indent(indent + 1) + "Text(" + SwNames.stringLiteral(title) +
                ").font(.headline)"
        }
        lines += ctx.indent(indent + 1) + "Spacer()"
        val actions = SwRender.slotChildren(node, "actions", ctx, indent + 1)
        if (actions.isNotBlank()) lines += actions
        val rest =
            node.children
                .filter { it.slot != "actions" }
                .joinToString("\n") { SwDispatch.render(it, ctx, indent + 1) }
        if (rest.isNotBlank()) lines += rest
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
                "TopBar collapsing behavior on scroll is declared lost in static HTML and approximated with " +
                    "navigationBarTitleDisplayMode in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "TopBar becomes a toolbar in SwiftUI; custom backgrounds need toolbarBackground.",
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
