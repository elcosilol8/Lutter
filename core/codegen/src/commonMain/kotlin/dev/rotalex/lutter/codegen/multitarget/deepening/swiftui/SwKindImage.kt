package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Image component. */
public object SwKindImage {
    /** Static specification of the Image kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Image",
            view = "AsyncImage",
            category = "content",
            childrenMode = "none",
            textProp = "alt",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "cover",
                        style = ".fill",
                        note = "object-fit:cover",
                    ),
                    SwVariantSpec(
                        value = "contain",
                        style = ".fit",
                        note = "object-fit:contain",
                    ),
                    SwVariantSpec(
                        value = "fill",
                        style = ".fill",
                        note = "object-fit:fill",
                    ),
                    SwVariantSpec(
                        value = "circle",
                        style = "",
                        note = "border-radius:50%",
                    ),
                    SwVariantSpec(
                        value = "rounded",
                        style = "",
                        note = "border-radius:12px",
                    ),
                    SwVariantSpec(
                        value = "thumbnail",
                        style = "",
                        note = "width:96px;height:96px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Image placeholder and error states need picture fallbacks on the web and AsyncImage " +
                        "phases in SwiftUI.",
                    "Content scale crop alignment is approximated; focal point metadata is declared lost.",
                ),
            props =
                listOf(
                    "src",
                    "alt",
                    "contentScale",
                    "aspectRatio",
                    "lazy",
                    "placeholder",
                    "cornerRadius",
                    "padding",
                    "margin",
                    "width",
                    "height",
                    "fillMaxWidth",
                    "fillMaxHeight",
                    "background",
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
        val aspectRatio = SwProps.num(node, "aspectRatio", 0.0)
        if (aspectRatio > 0.0) {
            out +=
                SwModifier("aspectRatio", SwValues.number(aspectRatio) + ", contentMode: .fit", SwModifiers.Rank.FRAME)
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
        val src = SwProps.text(node, "src")
        val expression =
            if (src.startsWith("http")) {
                "AsyncImage(url: URL(string: " + SwNames.stringLiteral(src) + ")) { image in\n" +
                    ctx.indent(indent + 1) + "image.resizable().aspectRatio(contentMode: " +
                    SwValues.contentMode(SwProps.text(node, "contentScale")) + ")\n" +
                    ctx.indent(indent) + "} placeholder: {\n" +
                    ctx.indent(indent + 1) + "ProgressView()\n" + ctx.indent(indent) + "}"
            } else {
                "Image(" + SwNames.stringLiteral(src.ifBlank { "placeholder" }) + ")" +
                    ".resizable().aspectRatio(contentMode: " +
                    SwValues.contentMode(SwProps.text(node, "contentScale")) + ")"
            }
        return SwRender.leaf(expression, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Image placeholder and error states need picture fallbacks on the web and AsyncImage phases " +
                    "in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Content scale crop alignment is approximated; focal point metadata is declared lost.",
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
