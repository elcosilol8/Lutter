package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Scaffold component. */
public object SwKindScaffold {
    /** Static specification of the Scaffold kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Scaffold",
            view = "NavigationStack",
            category = "navigation",
            childrenMode = "slots",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "withTopBar",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "withBottomBar",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "withFab",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "drawer",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "rail",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Scaffold drawer becomes NavigationSplitView in SwiftUI on regular width and a sheet on " +
                        "compact width.",
                    "Scaffold snackbar host is declared lost in static HTML and needs an overlay in SwiftUI.",
                ),
            props =
                listOf(
                    "variant",
                    "topBarTitle",
                    "drawerLabel",
                    "contentPadding",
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
        val contentPadding = SwProps.num(node, "contentPadding", -1.0)
        if (contentPadding >= 0.0) {
            out += SwModifier("padding", SwValues.number(contentPadding), SwModifiers.Rank.PADDING)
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
        val content = node.children.filter { it.slot == null || it.slot == "content" }
        lines += ctx.indent(indent) + "ZStack(alignment: .bottomTrailing) {"
        lines += ctx.indent(indent + 1) + "VStack(spacing: 0) {"
        val topBar = SwRender.slotChildren(node, "topBar", ctx, indent + 2)
        if (topBar.isNotBlank()) lines += topBar
        if (content.isEmpty()) {
            lines += ctx.indent(indent + 2) + "Spacer()"
        } else {
            for (child in content) lines += SwDispatch.render(child, ctx, indent + 2)
        }
        val bottomBar = SwRender.slotChildren(node, "bottomBar", ctx, indent + 2)
        if (bottomBar.isNotBlank()) lines += bottomBar
        lines += ctx.indent(indent + 1) + "}"
        val fab = SwRender.slotChildren(node, "fab", ctx, indent + 1)
        if (fab.isNotBlank()) lines += fab
        lines += ctx.indent(indent) + "}"
        val mods = modifiers(node, ctx).toMutableList()
        val title = SwProps.text(node, "topBarTitle")
        if (title.isNotBlank()) {
            mods +=
                SwModifier(
                    "navigationTitle",
                    SwNames.stringLiteral(title),
                    SwModifiers.Rank.INTERACTION,
                )
        }
        return SwModifiers.chain(lines, mods, ctx.indent(indent))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Scaffold drawer becomes NavigationSplitView in SwiftUI on regular width and a sheet on compact width.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Scaffold snackbar host is declared lost in static HTML and needs an overlay in SwiftUI.",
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
