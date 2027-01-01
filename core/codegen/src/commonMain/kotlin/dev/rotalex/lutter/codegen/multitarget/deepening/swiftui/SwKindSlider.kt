package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Slider component. */
public object SwKindSlider {
    /** Static specification of the Slider kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Slider",
            view = "Slider",
            category = "input",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "continuous",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "discrete",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "withValue",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "vertical",
                        style = "",
                        note = "writing-mode:vertical-lr",
                    ),
                ),
            lossMessages =
                listOf(
                    "Slider value indicator bubble is declared lost in both targets.",
                    "Vertical sliders need rotation in SwiftUI and writing-mode in CSS with inconsistent " +
                        "thumb rendering.",
                ),
            props =
                listOf(
                    "label",
                    "value",
                    "min",
                    "max",
                    "step",
                    "enabled",
                    "showValue",
                    "onChange",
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
        val binding = SwState.bindingFor(node, "value", ctx)
        val min = SwProps.num(node, "min", 0.0)
        val max = SwProps.num(node, "max", 100.0)
        val step = SwProps.num(node, "step", 0.0)
        val label = SwProps.text(node, "label")
        val stepArg = if (step > 0.0) ", step: " + SwValues.number(step) else ""
        val expression =
            "Slider(value: " + binding + ", in: " + SwValues.number(min) +
                "..." + SwValues.number(max) + stepArg + ") { Text(" +
                SwNames.stringLiteral(label) + ") }"
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Slider value indicator bubble is declared lost in both targets.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Vertical sliders need rotation in SwiftUI and writing-mode in CSS with inconsistent thumb rendering.",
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
