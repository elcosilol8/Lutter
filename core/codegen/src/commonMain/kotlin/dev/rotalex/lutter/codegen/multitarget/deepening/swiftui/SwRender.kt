package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Shared view assembly helpers used by every kind emitter. */
public object SwRender {
    /** Renders children through the dispatcher, one block per child. */
    public fun children(
        node: MtNode,
        ctx: SwContext,
        indent: Int,
    ): String = node.children.joinToString("\n") { SwDispatch.render(it, ctx, indent) }

    /** Renders children assigned to one slot. */
    public fun slotChildren(
        node: MtNode,
        slot: String?,
        ctx: SwContext,
        indent: Int,
    ): String = node.childrenInSlot(slot).joinToString("\n") { SwDispatch.render(it, ctx, indent) }

    /** Container view with a view-builder closure. */
    public fun container(
        header: String,
        node: MtNode,
        ctx: SwContext,
        indent: Int,
        modifiers: List<SwModifier>,
    ): String {
        val pad = ctx.indent(indent)
        val inner = children(node, ctx, indent + 1)
        val lines = mutableListOf<String>()
        if (inner.isBlank()) {
            lines += pad + header + " {"
            lines += ctx.indent(indent + 1) + "EmptyView()"
            lines += pad + "}"
        } else {
            lines += pad + header + " {"
            lines += inner
            lines += pad + "}"
        }
        return SwModifiers.chain(lines, modifiers, pad)
    }

    /** Leaf view expression with a modifier chain. */
    public fun leaf(
        expression: String,
        ctx: SwContext,
        indent: Int,
        modifiers: List<SwModifier>,
    ): String {
        val pad = ctx.indent(indent)
        return SwModifiers.chain(listOf(pad + expression), modifiers, pad)
    }

    /** Text view expression for a node text prop. */
    public fun textExpression(
        node: MtNode,
        prop: String,
    ): String {
        val bound = SwProps.bindingPath(node, prop)
        if (bound != null) return "Text(" + SwExpr.reference(bound) + ")"
        return "Text(" + SwNames.stringLiteral(SwProps.text(node, prop)) + ")"
    }

    /** Label expression combining an icon and text when both exist. */
    public fun labelExpression(
        node: MtNode,
        textProp: String,
    ): String {
        val text = SwProps.text(node, textProp)
        val icon = SwProps.text(node, "icon")
        val symbol = if (icon.isBlank()) null else SwNames.symbolName(icon)
        return when {
            text.isNotBlank() && symbol != null -> {
                "Label(" + SwNames.stringLiteral(text) + ", systemImage: " +
                    SwNames.stringLiteral(symbol) + ")"
            }

            text.isNotBlank() -> {
                "Text(" + SwNames.stringLiteral(text) + ")"
            }

            symbol != null -> {
                "Image(systemName: " + SwNames.stringLiteral(symbol) + ")"
            }

            else -> {
                "Text(\"\")"
            }
        }
    }

    /** Button expression with an action closure. */
    public fun buttonExpression(
        node: MtNode,
        label: String,
        role: String? = null,
    ): String {
        val action = SwProps.text(node, "onClick")
        val body = SwExpr.actionBody(action)
        val roleArg = if (role == null) "" else "role: " + role + ", "
        return "Button(" + roleArg + "action: { " + body + " }) { " + label + " }"
    }

    /** Wraps lines in a Group when several sibling views are emitted. */
    public fun group(
        lines: List<String>,
        ctx: SwContext,
        indent: Int,
    ): String {
        if (lines.size <= 1) return lines.joinToString("\n")
        val pad = ctx.indent(indent)
        return pad + "Group {\n" + lines.joinToString("\n") + "\n" + pad + "}"
    }
}
