package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the ListItem component. */
public object SwKindListItem {
    /** Static specification of the ListItem kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "ListItem",
            view = "HStack",
            category = "collection",
            childrenMode = "flow",
            textProp = "text",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "oneLine",
                        style = "",
                        note = "min-height:48px",
                    ),
                    SwVariantSpec(
                        value = "twoLine",
                        style = "",
                        note = "min-height:64px",
                    ),
                    SwVariantSpec(
                        value = "threeLine",
                        style = "",
                        note = "min-height:88px",
                    ),
                    SwVariantSpec(
                        value = "withAvatar",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "withCheckbox",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "navigable",
                        style = "",
                        note = "cursor:pointer",
                    ),
                ),
            lossMessages =
                listOf(
                    "ListItem trailing metadata layout is approximated in both targets.",
                    "ListItem swipe and long-press menus are declared lost on the web.",
                ),
            props =
                listOf(
                    "text",
                    "supportingText",
                    "overline",
                    "route",
                    "onClick",
                    "leadingIcon",
                    "trailingText",
                    "selected",
                    "enabled",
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
        val leadingIcon = SwProps.text(node, "leadingIcon")
        if (leadingIcon.isNotBlank()) {
            val symbol = SwNames.symbolName(leadingIcon) ?: "circle"
            lines += ctx.indent(indent + 1) + "Image(systemName: " +
                SwNames.stringLiteral(symbol) + ")"
        }
        lines += ctx.indent(indent + 1) + "VStack(alignment: .leading, spacing: 2) {"
        val overline = SwProps.text(node, "overline")
        if (overline.isNotBlank()) {
            lines += ctx.indent(indent + 2) + "Text(" + SwNames.stringLiteral(overline) +
                ").font(.caption).foregroundStyle(.secondary)"
        }
        val text = SwProps.text(node, "text")
        if (text.isNotBlank()) {
            lines += ctx.indent(indent + 2) + "Text(" + SwNames.stringLiteral(text) + ")"
        }
        val supporting = SwProps.text(node, "supportingText")
        if (supporting.isNotBlank()) {
            lines += ctx.indent(indent + 2) + "Text(" + SwNames.stringLiteral(supporting) +
                ").font(.subheadline).foregroundStyle(.secondary)"
        }
        lines += ctx.indent(indent + 1) + "}"
        lines += ctx.indent(indent + 1) + "Spacer()"
        val trailing = SwProps.text(node, "trailingText")
        if (trailing.isNotBlank()) {
            lines += ctx.indent(indent + 1) + "Text(" + SwNames.stringLiteral(trailing) +
                ").foregroundStyle(.secondary)"
        }
        val renderedChildren = SwRender.children(node, ctx, indent + 1)
        if (renderedChildren.isNotBlank()) lines += renderedChildren
        lines += ctx.indent(indent) + "}"
        val route = SwProps.text(node, "route")
        val mods = modifiers(node, ctx) + SwListForm.swipeModifiers(node)
        val chained = SwModifiers.chain(lines, mods, ctx.indent(indent))
        return if (route.isBlank()) {
            chained
        } else {
            ctx.indent(indent) + "NavigationLink(value: LutterRoute." +
                SwNames.valueName(route, "home") + ") {\n" + chained + "\n" +
                ctx.indent(indent) + "}"
        }
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "ListItem trailing metadata layout is approximated in both targets.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "ListItem swipe and long-press menus are declared lost on the web.",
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
