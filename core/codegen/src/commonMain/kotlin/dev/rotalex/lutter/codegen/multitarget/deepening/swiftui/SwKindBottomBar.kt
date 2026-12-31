package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the BottomBar component. */
public object SwKindBottomBar {
    /** Static specification of the BottomBar kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "BottomBar",
            view = "HStack",
            category = "navigation",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "floating",
                        style = "",
                        note = "margin:16px;border-radius:28px",
                    ),
                    SwVariantSpec(
                        value = "labeled",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "unlabeled",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "badged",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "BottomBar becomes a TabView tab bar in SwiftUI; a standalone bar is an approximation.",
                    "BottomBar safe-area insets use env safe-area-inset-bottom in CSS and are automatic in SwiftUI.",
                ),
            props =
                listOf(
                    "selectedIndex",
                    "showLabels",
                    "onSelect",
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
        if (!SwProps.bool(node, "showLabels", true)) {
            out += SwModifier("labelStyle", ".iconOnly", SwModifiers.Rank.PAINT)
        }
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
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "HStack {"
        val inner = SwRender.children(node, ctx, indent + 1)
        if (inner.isBlank()) {
            lines += ctx.indent(indent + 1) + "Spacer()"
        } else {
            lines += inner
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
                "BottomBar becomes a TabView tab bar in SwiftUI; a standalone bar is an approximation.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "BottomBar safe-area insets use env safe-area-inset-bottom in CSS and are automatic in SwiftUI.",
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
