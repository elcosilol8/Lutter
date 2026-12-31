package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Avatar component. */
public object SwKindAvatar {
    /** Static specification of the Avatar kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Avatar",
            view = "ZStack",
            category = "content",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "small",
                        style = "",
                        note = "width:32px;height:32px",
                    ),
                    SwVariantSpec(
                        value = "medium",
                        style = "",
                        note = "width:48px;height:48px",
                    ),
                    SwVariantSpec(
                        value = "large",
                        style = "",
                        note = "width:72px;height:72px",
                    ),
                    SwVariantSpec(
                        value = "square",
                        style = "",
                        note = "border-radius:12px",
                    ),
                    SwVariantSpec(
                        value = "withBadge",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "initials",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Avatar presence badge positioning is approximated in both targets.",
                    "Avatar image fallback to initials needs script on the web and conditional views in SwiftUI.",
                ),
            props =
                listOf(
                    "label",
                    "src",
                    "size",
                    "variant",
                    "badge",
                    "color",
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
        val size = SwProps.num(node, "size", 0.0)
        if (size > 0.0) {
            out +=
                SwModifier(
                    "frame",
                    "width: " + SwValues.number(size) + ", height: " + SwValues.number(size),
                    SwModifiers.Rank.FRAME,
                )
        }
        val variantStyle = variantOf(node).style
        if (variantStyle.startsWith(".")) {
            out += SwModifier(variantStyleName(kindForVariant), variantStyle, SwModifiers.Rank.PAINT)
        }
        SwProps.colorExpr(node, "color")?.let {
            out += SwModifier("foregroundStyle", it, SwModifiers.Rank.PAINT)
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
        val size = SwProps.num(node, "size", 48.0)
        val inner =
            if (src.isNotBlank() && src.startsWith("http")) {
                "AsyncImage(url: URL(string: " + SwNames.stringLiteral(src) + ")) { image in\n" +
                    ctx.indent(indent + 2) + "image.resizable().scaledToFill()\n" +
                    ctx.indent(indent + 1) + "} placeholder: {\n" +
                    ctx.indent(indent + 2) + "Text(" +
                    SwNames.stringLiteral(initials(SwProps.text(node, "label"))) + ")\n" +
                    ctx.indent(indent + 1) + "}"
            } else {
                "Text(" + SwNames.stringLiteral(initials(SwProps.text(node, "label"))) + ")" +
                    ".font(.headline)"
            }
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "ZStack {"
        lines += ctx.indent(indent + 1) + "Circle().fill(LutterTheme.colorPrimaryContainer)"
        lines += ctx.indent(indent + 1) + inner
        val badge = SwProps.text(node, "badge")
        if (badge.isNotBlank()) {
            lines += ctx.indent(indent + 1) + "Text(" + SwNames.stringLiteral(badge) + ")" +
                ".font(.caption2).padding(4).background(Color.red, in: Capsule())" +
                ".offset(x: " + SwValues.number(size / 3.0) + ", y: -" +
                SwValues.number(size / 3.0) + ")"
        }
        lines += ctx.indent(indent) + "}"
        return SwModifiers.chain(lines, modifiers(node, ctx), ctx.indent(indent))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Avatar presence badge positioning is approximated in both targets.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Avatar image fallback to initials needs script on the web and conditional views in SwiftUI.",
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

    /** Initials derived from a display name for avatar fallback. */
    public fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().first().toString() + parts.last().first()).uppercase()
        }
    }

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
