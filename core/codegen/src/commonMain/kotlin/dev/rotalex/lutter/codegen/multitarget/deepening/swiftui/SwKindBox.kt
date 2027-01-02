package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Box component. */
public object SwKindBox {
    /** Static specification of the Box kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Box",
            view = "ZStack",
            category = "layout",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "centered",
                        style = "alignment: .center",
                        note = "place-items:center",
                    ),
                    SwVariantSpec(
                        value = "topStart",
                        style = "alignment: .topLeading",
                        note = "place-items:start",
                    ),
                    SwVariantSpec(
                        value = "bottomEnd",
                        style = "alignment: .bottomTrailing",
                        note = "place-items:end",
                    ),
                    SwVariantSpec(
                        value = "fill",
                        style = "",
                        note = "width:100%;height:100%",
                    ),
                    SwVariantSpec(
                        value = "overlay",
                        style = "",
                        note = "position:relative",
                    ),
                ),
            lossMessages =
                listOf(
                    "Box content alignment per child becomes frame alignment in SwiftUI and justify-self in CSS.",
                ),
            props =
                listOf(
                    "contentAlignment",
                    "clip",
                    "aspectRatio",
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
        val declared = SwProps.text(node, "contentAlignment")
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
        val aspectRatio = SwProps.num(node, "aspectRatio", 0.0)
        if (aspectRatio > 0.0) {
            out +=
                SwModifier("aspectRatio", SwValues.number(aspectRatio) + ", contentMode: .fit", SwModifiers.Rank.FRAME)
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
        val alignment = SwValues.alignment(SwProps.text(node, "contentAlignment", "center"))
        val header = "ZStack(alignment: " + alignment + ")"
        return SwRender.container(header, node, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Box content alignment per child becomes frame alignment in SwiftUI and justify-self in CSS.",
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
