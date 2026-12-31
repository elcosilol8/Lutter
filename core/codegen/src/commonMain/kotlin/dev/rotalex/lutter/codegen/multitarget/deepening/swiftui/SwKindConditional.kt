package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Conditional component. */
public object SwKindConditional {
    /** Static specification of the Conditional kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Conditional",
            view = "Group",
            category = "logic",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "if",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "ifElse",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "when",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "visibility",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Conditional branches need script on the web unless the condition is a literal; the " +
                        "else branch is emitted hidden.",
                    "Conditional view identity changes in SwiftUI can reset state; stable ids are emitted " +
                        "where possible.",
                ),
            props =
                listOf(
                    "condition",
                    "negated",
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
        val condition = SwProps.text(node, "condition")
        val swiftCondition = SwExpr.transpile(condition) ?: "true"
        val negated = SwProps.bool(node, "negated")
        val effective = if (negated) "!(" + swiftCondition + ")" else swiftCondition
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "if " + effective + " {"
        val thenChildren = node.children.filter { it.slot != "else" }
        if (thenChildren.isEmpty()) {
            lines += ctx.indent(indent + 1) + "EmptyView()"
        } else {
            for (child in thenChildren) lines += SwDispatch.render(child, ctx, indent + 1)
        }
        val elseChildren = node.children.filter { it.slot == "else" }
        if (elseChildren.isNotEmpty()) {
            lines += ctx.indent(indent) + "} else {"
            for (child in elseChildren) lines += SwDispatch.render(child, ctx, indent + 1)
        }
        lines += ctx.indent(indent) + "}"
        return lines.joinToString("\n")
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Conditional branches need script on the web unless the condition is a literal; the else " +
                    "branch is emitted hidden.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Conditional view identity changes in SwiftUI can reset state; stable ids are emitted where possible.",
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
