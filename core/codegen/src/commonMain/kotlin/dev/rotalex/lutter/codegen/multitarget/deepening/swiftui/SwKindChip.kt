package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Chip component. */
public object SwKindChip {
    /** Static specification of the Chip kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Chip",
            view = "Button",
            category = "input",
            childrenMode = "text",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "assist",
                        style = ".bordered",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "filter",
                        style = ".bordered",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "input",
                        style = ".bordered",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "suggestion",
                        style = ".bordered",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "selected",
                        style = ".borderedProminent",
                        note = "background:var(--color-secondary-container)",
                    ),
                    SwVariantSpec(
                        value = "elevated",
                        style = ".bordered",
                        note = "box-shadow:0 1px 4px rgb(0 0 0 / 0.2)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Chip removable close affordance needs a nested button on the web, which changes the " +
                        "accessibility tree.",
                    "Chip group single-selection semantics are declared lost without script.",
                ),
            props =
                listOf(
                    "label",
                    "variant",
                    "selected",
                    "enabled",
                    "icon",
                    "removable",
                    "onClick",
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
        if (SwProps.bool(node, "selected")) return spec.variant("selected")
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
        if (SwProps.bool(node, "selected")) {
            out +=
                SwModifier("background", "LutterTheme.colorSecondaryContainer, in: Capsule()", SwModifiers.Rank.PAINT)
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
        val label = SwRender.labelExpression(node, "label")
        val expression = SwRender.buttonExpression(node, label)
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Chip removable close affordance needs a nested button on the web, which changes the " +
                    "accessibility tree.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Chip group single-selection semantics are declared lost without script.",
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
