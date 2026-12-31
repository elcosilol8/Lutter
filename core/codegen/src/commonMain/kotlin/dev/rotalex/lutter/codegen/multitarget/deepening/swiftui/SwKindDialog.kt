package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Dialog component. */
public object SwKindDialog {
    /** Static specification of the Dialog kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Dialog",
            view = "VStack",
            category = "overlay",
            childrenMode = "slots",
            textProp = "title",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "basic",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "alert",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "fullscreen",
                        style = "",
                        note = "width:100vw;height:100dvh",
                    ),
                    SwVariantSpec(
                        value = "bottomSheet",
                        style = "",
                        note = "margin-top:auto",
                    ),
                    SwVariantSpec(
                        value = "sideSheet",
                        style = "",
                        note = "margin-left:auto",
                    ),
                ),
            lossMessages =
                listOf(
                    "Dialog becomes an alert or sheet presentation in SwiftUI depending on variant; custom " +
                        "content needs sheet.",
                    "Dialog backdrop dismissal and focus trapping need script on the web beyond the native " +
                        "dialog element.",
                ),
            props =
                listOf(
                    "title",
                    "text",
                    "triggerLabel",
                    "confirmLabel",
                    "dismissLabel",
                    "variant",
                    "dismissible",
                    "open",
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
        val binding = SwState.bindingFor(node, "open", ctx)
        val trigger = SwProps.text(node, "triggerLabel", "Open")
        val title = SwProps.text(node, "title")
        val variant = SwProps.text(node, "variant", "basic")
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "Button(" + SwNames.stringLiteral(trigger) + ") {"
        lines += ctx.indent(indent + 1) + binding.removePrefix("$") + " = true"
        lines += ctx.indent(indent) + "}"
        val presentation = if (variant == "alert") "alert" else "sheet"
        lines += ctx.indent(indent + 1) + "." + presentation + "(isPresented: " + binding + ") {"
        if (variant == "alert") {
            val confirm = SwProps.text(node, "confirmLabel", "OK")
            val dismiss = SwProps.text(node, "dismissLabel", "Cancel")
            lines += ctx.indent(indent + 2) + "Button(" + SwNames.stringLiteral(confirm) + ") { }"
            lines += ctx.indent(indent + 2) + "Button(" + SwNames.stringLiteral(dismiss) +
                ", role: .cancel) { }"
        } else {
            lines += ctx.indent(indent + 2) + "VStack(spacing: 16) {"
            if (title.isNotBlank()) {
                lines += ctx.indent(indent + 3) + "Text(" + SwNames.stringLiteral(title) +
                    ").font(.headline)"
            }
            val text = SwProps.text(node, "text")
            if (text.isNotBlank()) {
                lines += ctx.indent(indent + 3) + "Text(" + SwNames.stringLiteral(text) + ")"
            }
            val renderedChildren = SwRender.children(node, ctx, indent + 3)
            if (renderedChildren.isNotBlank()) lines += renderedChildren
            lines += ctx.indent(indent + 2) + "}"
            lines += ctx.indent(indent + 2) + ".padding()"
            lines += ctx.indent(indent + 2) + ".presentationDetents([.medium, .large])"
        }
        lines += ctx.indent(indent + 1) + "}"
        return lines.joinToString("\n")
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Dialog becomes an alert or sheet presentation in SwiftUI depending on variant; custom " +
                    "content needs sheet.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Dialog backdrop dismissal and focus trapping need script on the web beyond the native dialog element.",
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
