package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Fab component. */
public object SwKindFab {
    /** Static specification of the Fab kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Fab",
            view = "Button",
            category = "input",
            childrenMode = "text",
            textProp = "label",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "small",
                        style = ".borderedProminent",
                        note = "width:40px;height:40px",
                    ),
                    SwVariantSpec(
                        value = "medium",
                        style = ".borderedProminent",
                        note = "width:56px;height:56px",
                    ),
                    SwVariantSpec(
                        value = "large",
                        style = ".borderedProminent",
                        note = "width:96px;height:96px",
                    ),
                    SwVariantSpec(
                        value = "extended",
                        style = ".borderedProminent",
                        note = "width:auto;padding:0 20px",
                    ),
                    SwVariantSpec(
                        value = "lowered",
                        style = ".bordered",
                        note = "box-shadow:none",
                    ),
                ),
            lossMessages =
                listOf(
                    "Fab placement over scrollable content uses fixed positioning in CSS and overlay " +
                        "alignment in SwiftUI.",
                    "Fab morphing into a sheet is declared lost in both targets.",
                ),
            props =
                listOf(
                    "icon",
                    "label",
                    "variant",
                    "onClick",
                    "route",
                    "extended",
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
        if (SwProps.bool(node, "extended")) return spec.variant("extended")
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
        out += SwModifier("padding", "16", SwModifiers.Rank.PADDING)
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
        val label = SwRender.labelExpression(node, "label")
        val route = SwProps.text(node, "route")
        val expression =
            if (route.isNotBlank()) {
                SwNavigation.linkExpression(route, label)
            } else {
                SwRender.buttonExpression(node, label)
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
                "Fab placement over scrollable content uses fixed positioning in CSS and overlay alignment in SwiftUI.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Fab morphing into a sheet is declared lost in both targets.",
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
