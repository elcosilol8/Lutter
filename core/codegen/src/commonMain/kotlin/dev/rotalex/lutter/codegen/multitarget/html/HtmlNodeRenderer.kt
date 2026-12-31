package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Entry point for rendering one IR node to semantic HTML. Dispatches to the
 * container, form, media, collection and navigation renderers, applies
 * parameter substitutions from component expansion, enforces the depth cap
 * and renders unknown kinds as labelled generic containers.
 */
public object HtmlNodeRenderer {
    /** Renders a node and its subtree into the writer. */
    public fun render(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        if (ctx.depth > ctx.options.maxDepth) {
            ctx.diagnostic(
                "html.max-depth",
                "error",
                "Node tree exceeds the maximum render depth; subtree truncated.",
                node.id,
            )
            writer.element("div", htmlAttrs("class" to "mt-unknown", "data-kind" to node.kind), "")
            return
        }
        val substituted = substitute(node, ctx)
        ctx.depth++
        try {
            when (substituted.kind) {
                "Column", "Row", "Box", "Card", "Scroll", "Spacer", "Divider" -> {
                    HtmlContainerRenderer.render(substituted, ctx, writer)
                }

                "Text", "Image", "Icon", "Avatar", "Badge", "Progress" -> {
                    HtmlMediaRenderer.render(substituted, ctx, writer)
                }

                "Button", "TextField", "Switch", "Checkbox", "Slider", "Chip", "Fab" -> {
                    HtmlFormRenderer.render(substituted, ctx, writer)
                }

                "List", "ListItem", "Grid", "Conditional", "Repeat", "ComponentInstance" -> {
                    HtmlCollectionRenderer.render(substituted, ctx, writer)
                }

                "TopBar", "BottomBar", "Tabs", "Dialog", "Scaffold" -> {
                    HtmlNavigationRenderer.render(substituted, ctx, writer)
                }

                else -> {
                    renderUnknown(substituted, ctx, writer)
                }
            }
        } finally {
            ctx.depth--
        }
    }

    /** Renders every child in order. */
    public fun renderChildren(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        for (child in node.children) render(child, ctx, writer)
    }

    /** Renders children filtered to one scaffold slot. */
    public fun renderSlotChildren(
        node: MtNode,
        slot: String,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ): Int {
        var count = 0
        for (child in node.children) {
            if (child.slot == slot) {
                render(child, ctx, writer)
                count++
            }
        }
        return count
    }

    /**
     * Applies component parameter substitutions: a binding whose path is a
     * parameter name is replaced by the value the instance supplied, and a
     * text prop equal to a parameter placeholder is replaced by its plain
     * text form.
     */
    public fun substitute(
        node: MtNode,
        ctx: HtmlRenderContext,
    ): MtNode {
        if (ctx.substitutions.isEmpty()) return node
        val props =
            node.props.map { prop ->
                val replacement =
                    when (val value = prop.value) {
                        is MtValue.Binding -> {
                            ctx.substitutions[value.path]
                        }

                        is MtValue.Text -> {
                            ctx.substitutions[value.value.removeSurrounding("{", "}")]
                                ?.takeIf { value.value.startsWith("{") && value.value.endsWith("}") }
                                ?.let { MtValue.Text(HtmlValues.plainText(it)) }
                        }

                        else -> {
                            null
                        }
                    }
                if (replacement != null) prop.copy(value = replacement) else prop
            }
        return if (props == node.props) node else node.copy(props = props)
    }

    /** Generic fallback for unknown kinds, preserving children and text. */
    public fun renderUnknown(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        ctx.diagnostic(
            "html.unknown-kind",
            "warning",
            "Unknown node kind '${node.kind}' renders as a generic div.",
            node.id,
        )
        val attrs = HtmlLayout.commonAttrs(node, ctx, listOf("mt-unknown"))
        writer.open("div", attrs)
        val text = HtmlValues.string(node, "text")
        if (text.isNotEmpty()) writer.line(HtmlEscaping.text(text))
        renderChildren(node, ctx, writer)
        writer.close("div")
    }

    /**
     * Text content for a node, honouring bindings by emitting a span the
     * generated script can update through its data-bind attribute.
     */
    public fun renderTextContent(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val binding = HtmlValues.binding(node, "text")
        val text = HtmlValues.string(node, "text")
        when {
            binding != null -> {
                ctx.loss(HtmlLosses.BINDING_STATIC)
                val attrs = htmlAttrs("data-bind" to binding)
                writer.element("span", attrs, text)
            }

            text.isNotEmpty() -> {
                writer.line(HtmlEscaping.text(text))
            }
        }
        renderChildren(node, ctx, writer)
    }

    /** True when a node carries visible text or a text binding. */
    public fun hasText(node: MtNode): Boolean =
        HtmlValues.string(node, "text").isNotEmpty() || HtmlValues.binding(node, "text") != null

    /** Initials for an avatar or placeholder, from a display name. */
    public fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().first().toString() + parts.last().first()).uppercase()
        }
    }
}
