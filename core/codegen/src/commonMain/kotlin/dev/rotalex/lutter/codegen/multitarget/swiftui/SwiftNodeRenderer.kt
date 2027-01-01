package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Entry point for rendering one IR node to a SwiftUI view expression.
 * Dispatches to the container, form, media, collection and navigation
 * renderers, enforces the depth cap and renders unknown kinds as labelled
 * empty views so generated code always compiles.
 */
public object SwiftNodeRenderer {
    /** Renders a node and its subtree. */
    public fun render(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        if (ctx.depth > ctx.options.maxDepth) {
            ctx.diagnostic(
                "swiftui.max-depth",
                "error",
                "Node tree exceeds the maximum render depth; subtree truncated.",
                node.id,
            )
            writer.line("EmptyView()")
            return
        }
        ctx.depth++
        try {
            when (node.kind) {
                "Column", "Row", "Box", "Card", "Scroll", "Spacer", "Divider" -> {
                    SwiftContainerRenderer.render(node, ctx, writer)
                }

                "Text", "Image", "Icon", "Avatar", "Badge", "Progress" -> {
                    SwiftMediaRenderer.render(node, ctx, writer)
                }

                "Button", "TextField", "Switch", "Checkbox", "Slider", "Chip", "Fab" -> {
                    SwiftFormRenderer.render(node, ctx, writer)
                }

                "List", "ListItem", "Grid", "Conditional", "Repeat", "ComponentInstance" -> {
                    SwiftCollectionRenderer.render(node, ctx, writer)
                }

                "TopBar", "BottomBar", "Tabs", "Dialog", "Scaffold" -> {
                    SwiftNavigationRenderer.render(node, ctx, writer)
                }

                else -> {
                    renderUnknown(node, ctx, writer)
                }
            }
        } finally {
            ctx.depth--
        }
    }

    /** Renders every child in order. */
    public fun renderChildren(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        for (child in node.children) render(child, ctx, writer)
    }

    /** Fallback for unknown kinds: a labelled empty view. */
    public fun renderUnknown(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        ctx.diagnostic(
            "swiftui.unknown-kind",
            "warning",
            "Unknown node kind '${node.kind}' renders as an empty view.",
            node.id,
        )
        val text = SwiftValues.string(node, "text")
        if (text.isNotEmpty()) {
            writer.line("Text(" + SwiftNames.stringLiteral(text) + ")")
        } else {
            writer.line("EmptyView()")
        }
        SwiftLayout.writeModifiers(node, ctx, writer)
        renderChildren(node, ctx, writer)
    }

    /** Initials for an avatar from a display name. */
    public fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().first().toString() + parts.last().first()).uppercase()
        }
    }

    /** True when a subtree contains a stateful control. */
    public fun hasStateful(node: MtNode): Boolean =
        node.kind in setOf("TextField", "Switch", "Checkbox", "Slider", "Tabs", "Dialog") ||
            node.children.any(::hasStateful)
}
