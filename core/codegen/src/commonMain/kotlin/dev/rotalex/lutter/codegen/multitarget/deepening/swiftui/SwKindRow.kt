package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Row component. */
public object SwKindRow {
    /** Static specification of the Row kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Row",
            view = "HStack",
            category = "layout",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "plain",
                        style = "",
                        note = "",
                    ),
                    SwVariantSpec(
                        value = "centered",
                        style = "alignment: .center",
                        note = "align-items:center",
                    ),
                    SwVariantSpec(
                        value = "top",
                        style = "alignment: .top",
                        note = "align-items:flex-start",
                    ),
                    SwVariantSpec(
                        value = "bottom",
                        style = "alignment: .bottom",
                        note = "align-items:flex-end",
                    ),
                    SwVariantSpec(
                        value = "baseline",
                        style = "alignment: .firstTextBaseline",
                        note = "align-items:baseline",
                    ),
                    SwVariantSpec(
                        value = "wrap",
                        style = "",
                        note = "flex-wrap:wrap",
                    ),
                ),
            lossMessages =
                listOf(
                    "Row wrapping falls back to a single HStack in SwiftUI; wrapping needs a custom Layout.",
                    "Space-between arrangement is emulated with Spacer views in SwiftUI.",
                ),
            props =
                listOf(
                    "arrangement",
                    "alignment",
                    "gap",
                    "wrap",
                    "reverse",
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
        val declared = SwProps.text(node, "alignment")
        if (declared.isNotBlank()) return spec.variant(declared)
        if (SwProps.bool(node, "wrap")) return spec.variant("wrap")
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
        val alignment = SwValues.verticalAlignment(SwProps.text(node, "alignment"))
        val gap = SwProps.num(node, "gap", 8.0)
        val header = "HStack(alignment: " + alignment + ", spacing: " + SwValues.number(gap) + ")"
        return SwRender.container(header, node, ctx, indent, modifiers(node, ctx))
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Row wrapping falls back to a single HStack in SwiftUI; wrapping needs a custom Layout.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Space-between arrangement is emulated with Spacer views in SwiftUI.",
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
