package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Checkbox component. */
public object SwKindCheckbox {
    /** Static specification of the Checkbox kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Checkbox",
            view = "Toggle",
            category = "input",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = ".checkbox",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "indeterminate",
                        style = ".checkbox",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "compact",
                        style = ".mini",
                        note = "transform:scale(0.85)",
                    ),
                    SwVariantSpec(
                        value = "large",
                        style = ".large",
                        note = "transform:scale(1.15)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Checkbox indeterminate state needs script on the web and a custom style in SwiftUI.",
                    "Checkbox has no native SwiftUI control and is emitted as a checkbox Toggle style where available.",
                ),
            props =
                listOf(
                    "label",
                    "checked",
                    "enabled",
                    "indeterminate",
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
        val label = SwProps.text(node, "label")
        val binding = SwState.bindingFor(node, "checked", ctx)
        val expression = "Toggle(" + SwNames.stringLiteral(label) + ", isOn: " + binding + ")"
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Checkbox indeterminate state needs script on the web and a custom style in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Checkbox has no native SwiftUI control and is emitted as a checkbox Toggle style where available.",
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
