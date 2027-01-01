package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Card component. */
public object SwKindCard {
    /** Static specification of the Card kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Card",
            view = "VStack",
            category = "surface",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "elevated",
                        style = "",
                        note = "box-shadow:0 4px 16px rgb(0 0 0 / 0.14)",
                    ),
                    SwVariantSpec(
                        value = "filled",
                        style = "",
                        note = "background:var(--color-surface-variant)",
                    ),
                    SwVariantSpec(
                        value = "outlined",
                        style = "",
                        note = "border:1px solid var(--color-outline-variant)",
                    ),
                    SwVariantSpec(
                        value = "clickable",
                        style = "",
                        note = "cursor:pointer",
                    ),
                    SwVariantSpec(
                        value = "media",
                        style = "",
                        note = "overflow:hidden",
                    ),
                    SwVariantSpec(
                        value = "compact",
                        style = "",
                        note = "padding:12px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Card elevation shadows are approximated with box-shadow in CSS and shadow modifiers in SwiftUI.",
                    "Whole-card click targets need a stretched link on the web and a Button wrapper in SwiftUI.",
                ),
            props =
                listOf(
                    "variant",
                    "elevation",
                    "cornerRadius",
                    "onClick",
                    "route",
                    "padding",
                    "margin",
                    "width",
                    "height",
                    "fillMaxWidth",
                    "fillMaxHeight",
                    "background",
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
        out +=
            SwModifier(
                "background",
                "LutterTheme.colorSurface, in: RoundedRectangle(cornerRadius: 12)",
                SwModifiers.Rank.PAINT,
            )
        out += SwModifier("padding", "16", SwModifiers.Rank.PADDING)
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
        lines += ctx.indent(indent) + "VStack(alignment: .leading, spacing: 12) {"
        val inner = SwRender.children(node, ctx, indent + 1)
        lines += if (inner.isBlank()) ctx.indent(indent + 1) + "EmptyView()" else inner
        lines += ctx.indent(indent) + "}"
        val route = SwProps.text(node, "route")
        val chained = SwModifiers.chain(lines, modifiers(node, ctx), ctx.indent(indent))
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
                "Card elevation shadows are approximated with box-shadow in CSS and shadow modifiers in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Whole-card click targets need a stretched link on the web and a Button wrapper in SwiftUI.",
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
