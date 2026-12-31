package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened SwiftUI emitter for the Button component. */
public object SwKindButton {
    /** Static specification of the Button kind. */
    public val spec: SwKindSpec =
        SwKindSpec(
            kind = "Button",
            view = "Button",
            category = "input",
            childrenMode = "text",
            textProp = "text",
            variants =
                listOf(
                    SwVariantSpec(
                        value = "filled",
                        style = ".borderedProminent",
                        note = "background:var(--color-primary);color:var(--color-on-primary)",
                    ),
                    SwVariantSpec(
                        value = "tonal",
                        style = ".bordered",
                        note = "background:var(--color-secondary-container)",
                    ),
                    SwVariantSpec(
                        value = "outlined",
                        style = ".bordered",
                        note = "border:1px solid var(--color-outline);background:transparent",
                    ),
                    SwVariantSpec(
                        value = "text",
                        style = ".plain",
                        note = "background:transparent;color:var(--color-primary)",
                    ),
                    SwVariantSpec(
                        value = "elevated",
                        style = ".borderedProminent",
                        note = "box-shadow:0 2px 8px rgb(0 0 0 / 0.2)",
                    ),
                    SwVariantSpec(
                        value = "destructive",
                        style = ".borderedProminent",
                        note = "background:var(--color-error);color:var(--color-on-error)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Button loading state has no native HTML or SwiftUI equivalent and is emitted as " +
                        "disabled plus aria-busy and a ProgressView label.",
                    "Long-press actions are declared lost in HTML and become contextMenu or " +
                        "longPressGesture in SwiftUI.",
                ),
            props =
                listOf(
                    "variant",
                    "enabled",
                    "onClick",
                    "route",
                    "icon",
                    "loading",
                    "fullWidth",
                    "destructive",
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
        if (SwProps.bool(node, "loading")) {
            out += SwModifier("disabled", "true", SwModifiers.Rank.INTERACTION)
        }
        if (SwProps.bool(node, "fullWidth")) {
            out += SwModifier("frame", "maxWidth: .infinity", SwModifiers.Rank.FRAME)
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
        val label = SwRender.labelExpression(node, "text")
        val role =
            if (SwProps.bool(node, "destructive") ||
                SwProps.text(node, "variant") == "destructive"
            ) {
                ".destructive"
            } else {
                null
            }
        val route = SwProps.text(node, "route")
        val expression =
            if (route.isNotBlank()) {
                SwNavigation.linkExpression(route, label)
            } else {
                SwRender.buttonExpression(node, label, role)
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
                "Button loading state has no native HTML or SwiftUI equivalent and is emitted as disabled " +
                    "plus aria-busy and a ProgressView label.",
            )
        out +=
            SwLoss(
                SwLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Long-press actions are declared lost in HTML and become contextMenu or longPressGesture in SwiftUI.",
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
