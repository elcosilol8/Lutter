package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Spacer component. */
public object SwKindSpacer {
    /** Static specification of the Spacer kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Spacer",
            view = "Spacer",
            category = "layout",
            childrenMode = "none",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "fixed",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "flexible",
                        style = "",
                        note = "flex:1 1 auto",
                    ),
                    SwVariantSpec(
                        value = "horizontal",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "vertical",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Spacer minimum length maps to minLength in SwiftUI and flex-basis in CSS.",
                ),
            props =
                listOf(
                    "size",
                    "width",
                    "height",
                    "flexible",
                    "padding",
                    "margin",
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
        val size = SwProps.num(node, "size", 0.0)
        val expression =
            if (size > 0.0) {
                "Spacer(minLength: " + SwValues.number(size) + ")"
            } else {
                "Spacer()"
            }
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Spacer minimum length maps to minLength in SwiftUI and flex-basis in CSS.",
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
