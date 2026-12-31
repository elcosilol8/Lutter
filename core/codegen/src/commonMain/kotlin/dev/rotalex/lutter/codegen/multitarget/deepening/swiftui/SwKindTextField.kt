package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the TextField component. */
public object SwKindTextField {
    /** Static specification of the TextField kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "TextField",
            view = "TextField",
            category = "input",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "outlined",
                        style = ".roundedBorder",
                        note = "border:1px solid var(--color-outline)",
                    ),
                    SwVariantSpec(
                        value = "filled",
                        style = ".plain",
                        note = "background:var(--color-surface-variant)",
                    ),
                    SwVariantSpec(
                        value = "underlined",
                        style = ".plain",
                        note = "border-bottom:1px solid var(--color-outline)",
                    ),
                    SwVariantSpec(
                        value = "search",
                        style = ".roundedBorder",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "password",
                        style = ".roundedBorder",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "multiline",
                        style = ".plain",
                        note = "min-height:96px",
                    ),
                ),
            lossMessages =
                listOf(
                    "TextField supporting text and error text become aria-describedby targets on the web " +
                        "and caption views in SwiftUI.",
                    "Keyboard type and autocapitalization map approximately; return key labels are declared " +
                        "lost on the web.",
                ),
            props =
                listOf(
                    "label",
                    "placeholder",
                    "value",
                    "inputType",
                    "enabled",
                    "readOnly",
                    "required",
                    "maxLength",
                    "errorText",
                    "supportingText",
                    "leadingIcon",
                    "trailingIcon",
                    "multiline",
                    "minLines",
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
        out +=
            SwModifier(
                "keyboardType",
                SwValues.keyboardType(SwProps.text(node, "inputType")),
                SwModifiers.Rank.INTERACTION,
            )
        if (SwProps.text(node, "inputType") in setOf("email", "password", "url")) {
            out += SwModifier("textInputAutocapitalization", ".never", SwModifiers.Rank.INTERACTION)
            out += SwModifier("autocorrectionDisabled", "true", SwModifiers.Rank.INTERACTION)
        }
        val minLines = SwProps.int(node, "minLines", 0)
        if (minLines > 1) {
            out += SwModifier("lineLimit", minLines.toString() + "...", SwModifiers.Rank.FRAME)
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
        val label = SwProps.text(node, "label")
        val placeholder = SwProps.text(node, "placeholder").ifBlank { label }
        val binding = SwState.bindingFor(node, "value", ctx)
        val secure = SwProps.text(node, "inputType") == "password"
        val multiline = SwProps.bool(node, "multiline")
        val expression =
            when {
                secure -> {
                    "SecureField(" + SwNames.stringLiteral(placeholder) + ", text: " + binding + ")"
                }

                multiline -> {
                    "TextField(" + SwNames.stringLiteral(placeholder) + ", text: " +
                        binding + ", axis: .vertical)"
                }

                else -> {
                    "TextField(" + SwNames.stringLiteral(placeholder) + ", text: " + binding + ")"
                }
            }
        val field = SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
        val errorLines = SwListForm.fieldLines(node, ctx.indent(indent))
        return if (errorLines.isEmpty()) field else field + "\n" + errorLines.joinToString("\n")
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "TextField supporting text and error text become aria-describedby targets on the web and " +
                    "caption views in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Keyboard type and autocapitalization map approximately; return key labels are declared " +
                    "lost on the web.",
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
