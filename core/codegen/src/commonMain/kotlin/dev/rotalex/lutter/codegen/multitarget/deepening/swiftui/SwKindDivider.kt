package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Divider component. */
public object SwKindDivider {
    /** Static specification of the Divider kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Divider",
            view = "Divider",
            category = "content",
            childrenMode = "none",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "full",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "inset",
                        style = "",
                        note = "margin-left:16px",
                    ),
                    SwVariantSpec(
                        value = "middleInset",
                        style = "",
                        note = "margin:0 16px",
                    ),
                    SwVariantSpec(
                        value = "vertical",
                        style = "",
                        note = "width:1px;height:auto",
                    ),
                    SwVariantSpec(
                        value = "thick",
                        style = "",
                        note = "height:4px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Divider thickness and indent are approximated; SwiftUI Divider has fixed hairline rendering.",
                ),
            props =
                listOf(
                    "thickness",
                    "indent",
                    "endIndent",
                    "color",
                    "vertical",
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
        val thickness = SwProps.num(node, "thickness", 0.0)
        if (thickness > 1.0) {
            out += SwModifier("frame", "height: " + SwValues.number(thickness), SwModifiers.Rank.FRAME)
        }
        val indentValue = SwProps.num(node, "indent", 0.0)
        if (indentValue > 0.0) {
            out += SwModifier("padding", ".leading, " + SwValues.number(indentValue), SwModifiers.Rank.PADDING)
        }
        SwProps.colorExpr(node, "color")?.let {
            out += SwModifier("foregroundStyle", it, SwModifiers.Rank.PAINT)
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
    ): String = SwRender.leaf("Divider()", ctx, indent, modifiers(node, ctx))

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Divider thickness and indent are approximated; SwiftUI Divider has fixed hairline rendering.",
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
