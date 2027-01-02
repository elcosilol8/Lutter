package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Scroll component. */
public object SwKindScroll {
    /** Static specification of the Scroll kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Scroll",
            view = "ScrollView",
            category = "layout",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "vertical",
                        style = ".vertical",
                        note = "overflow-y:auto",
                    ),
                    SwVariantSpec(
                        value = "horizontal",
                        style = ".horizontal",
                        note = "overflow-x:auto",
                    ),
                    SwVariantSpec(
                        value = "both",
                        style = ".both",
                        note = "overflow:auto",
                    ),
                    SwVariantSpec(
                        value = "paged",
                        style = "",
                        note = "scroll-snap-type:x mandatory",
                    ),
                    SwVariantSpec(
                        value = "nested",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Scroll fling physics and overscroll effects are platform native and not reproduced.",
                    "Scroll indicators visibility maps to scrollbar-width in CSS and scrollIndicators in " +
                        "SwiftUI approximately.",
                ),
            props =
                listOf(
                    "axis",
                    "variant",
                    "showIndicators",
                    "reverse",
                    "snap",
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
        val axis = SwProps.text(node, "axis", "vertical")
        val axisArg =
            when (axis) {
                "horizontal" -> ".horizontal"
                "both" -> "[.horizontal, .vertical]"
                else -> ".vertical"
            }
        val header =
            "ScrollView(" + axisArg + ", showsIndicators: " +
                SwProps.bool(node, "showIndicators", true) + ")"
        return SwRender.container(header, node, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Scroll fling physics and overscroll effects are platform native and not reproduced.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Scroll indicators visibility maps to scrollbar-width in CSS and scrollIndicators in " +
                    "SwiftUI approximately.",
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
