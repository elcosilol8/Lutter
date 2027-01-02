package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the ComponentInstance component. */
public object SwKindComponentInstance {
    /** Static specification of the ComponentInstance kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "ComponentInstance",
            view = "VStack",
            category = "composition",
            childrenMode = "slots",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "card",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "inline",
                        style = "",
                        note = "display:inline-flex",
                    ),
                ),
            lossMessages =
                listOf(
                    "ComponentInstance slot content is inlined on the web and becomes ViewBuilder " +
                        "parameters in SwiftUI.",
                    "Component parameter defaults are resolved at generation time for literals.",
                ),
            props =
                listOf(
                    "component",
                    "title",
                    "subtitle",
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
        val component = SwProps.text(node, "component", "GeneratedView")
        val viewName = SwNames.componentName(component)
        val args = mutableListOf<String>()
        val title = SwProps.text(node, "title")
        if (title.isNotBlank()) args += "title: " + SwNames.stringLiteral(title)
        val subtitle = SwProps.text(node, "subtitle")
        if (subtitle.isNotBlank()) args += "subtitle: " + SwNames.stringLiteral(subtitle)
        val expression = viewName + "(" + args.joinToString(", ") + ")"
        val renderedChildren = SwRender.children(node, ctx, indent)
        val base = SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
        return if (renderedChildren.isBlank()) base else base + "\n" + renderedChildren
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "ComponentInstance slot content is inlined on the web and becomes ViewBuilder parameters in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Component parameter defaults are resolved at generation time for literals.",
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
