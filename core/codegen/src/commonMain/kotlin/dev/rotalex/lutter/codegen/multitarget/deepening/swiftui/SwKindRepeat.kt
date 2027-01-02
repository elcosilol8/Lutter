package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Repeat component. */
public object SwKindRepeat {
    /** Static specification of the Repeat kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Repeat",
            view = "ForEach",
            category = "logic",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "list",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "grid",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "inline",
                        style = "",
                        note = "display:inline-flex",
                    ),
                    SwVariantSpec(
                        value = "keyed",
                        style = "",
                        note = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Repeat over runtime collections needs script on the web; literal counts are unrolled " +
                        "at generation time.",
                    "Repeat item identity needs a stable key path in SwiftUI; index identity is declared " +
                        "lossy for reordering.",
                ),
            props =
                listOf(
                    "items",
                    "itemName",
                    "count",
                    "key",
                    "variant",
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
        val items = SwProps.text(node, "items")
        val count = SwProps.int(node, "count", 0)
        val key = SwProps.text(node, "key")
        val lines = mutableListOf<String>()
        if (items.isNotBlank()) {
            val idArg = if (key.isNotBlank()) ", id: \\." + SwNames.valueName(key) else ", id: \\.self"
            lines += ctx.indent(indent) + "ForEach(" + SwExpr.reference(items) + idArg + ") { item in"
            val inner = SwRender.children(node, ctx, indent + 1)
            lines += if (inner.isBlank()) ctx.indent(indent + 1) + "EmptyView()" else inner
            lines += ctx.indent(indent) + "}"
        } else if (count > 0) {
            lines += ctx.indent(indent) + "ForEach(0..<" + count + ", id: \\.self) { index in"
            val inner = SwRender.children(node, ctx, indent + 1)
            lines += if (inner.isBlank()) ctx.indent(indent + 1) + "EmptyView()" else inner
            lines += ctx.indent(indent) + "}"
        } else {
            lines += ctx.indent(indent) + "EmptyView()"
        }
        return lines.joinToString("\n")
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Repeat over runtime collections needs script on the web; literal counts are unrolled at " +
                    "generation time.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Repeat item identity needs a stable key path in SwiftUI; index identity is declared lossy " +
                    "for reordering.",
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
