package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * JSX emission dispatch for React Native node kinds.
 *
 * Container kinds live in RnContainers, leaf controls in RnControls, and
 * this file owns shared element helpers plus visibility wrapping.
 */
internal object RnJsx {
    /** Indentation prefix for a level. */
    fun pad(level: Int): String = RnFormat.INDENT.repeat(level)

    /** Renders an element with children already rendered as text. */
    fun element(
        tag: String,
        attrs: RnAttrs,
        inner: String,
        level: Int,
    ): String {
        val open = pad(level) + "<" + tag + attrs.render() + ">"
        if (inner.isBlank()) {
            return pad(level) + "<" + tag + attrs.render() + " />"
        }
        return open + "\n" + inner + "\n" + pad(level) + "</" + tag + ">"
    }

    /** Renders a self-closing element. */
    fun selfClosing(
        tag: String,
        attrs: RnAttrs,
        level: Int,
    ): String = pad(level) + "<" + tag + attrs.render() + " />"

    /** Renders an element whose inner content is a single text run. */
    fun textElement(
        tag: String,
        attrs: RnAttrs,
        text: String,
        level: Int,
    ): String {
        if (text.isEmpty()) return selfClosing(tag, attrs, level)
        if (!text.contains("\n") && text.length <= 60) {
            return pad(level) + "<" + tag + attrs.render() + ">" + text + "</" + tag + ">"
        }
        return pad(level) + "<" + tag + attrs.render() + ">\n" +
            pad(level + 1) + text + "\n" + pad(level) + "</" + tag + ">"
    }

    /** Emits children, optionally restricted to one slot. */
    fun children(
        node: MtNode,
        ctx: RnContext,
        level: Int,
        slot: String? = null,
    ): String {
        val selected =
            if (slot == null) {
                node.children
            } else {
                node.children.filter { it.slot == slot }
            }
        return selected.joinToString("\n") { rnEmitNode(it, ctx, level) }
    }

    /** Emits children that carry no slot or one of the given slots. */
    fun childrenExcept(
        node: MtNode,
        ctx: RnContext,
        level: Int,
        slots: Set<String>,
    ): String =
        node.children
            .filter { it.slot == null || it.slot !in slots }
            .joinToString("\n") { rnEmitNode(it, ctx, level) }

    /** True when a node has children in a slot. */
    fun hasSlot(
        node: MtNode,
        slot: String,
    ): Boolean = node.children.any { it.slot == slot }

    /** Wraps rendered JSX in a visibility condition when needed. */
    fun wrapVisible(
        node: MtNode,
        ctx: RnContext,
        rendered: String,
        level: Int,
    ): String {
        val visible = node.prop("visible") ?: return rendered
        val condition =
            when (visible) {
                is MtValue.Binding -> {
                    RnValue.bindingExpr(visible.path, ctx.params)
                }

                is MtValue.Text -> {
                    if (visible.value == "true" || visible.value == "false") {
                        return rendered
                    } else {
                        RnValue.conditionExpr(visible, ctx.params)
                    }
                }

                else -> {
                    return rendered
                }
            }
        val inner = RnFormat.reindent(rendered, level + 1)
        return pad(level) + "{" + condition + " ? (\n" + inner + "\n" +
            pad(level) + ") : null}"
    }

    /** Standard attributes shared by most elements. */
    fun baseAttrs(
        node: MtNode,
        ctx: RnContext,
        withStyle: Boolean = true,
    ): RnAttrs {
        val attrs = RnAttrs()
        if (withStyle) attrs.exprIf("style", ctx.styleExpr(node))
        return attrs
    }

    /** Pressable pressed-state style expression. */
    fun pressedStyleExpr(
        node: MtNode,
        ctx: RnContext,
    ): String? {
        val base = ctx.styleExpr(node) ?: return null
        val pressed =
            ctx.auxStyleExpr(
                node,
                "Pressed",
                listOf(RnStyleEntry("opacity", "0.75")),
            ) ?: return base
        return "({ pressed }) => [" + base + ", pressed && " + pressed + "]"
    }
}

/** Emits one node and its subtree as JSX at the given indentation level. */
internal fun rnEmitNode(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val rendered =
        when (node.kind) {
            "Column" -> rnEmitColumn(node, ctx, level)
            "Row" -> rnEmitRow(node, ctx, level)
            "Box" -> rnEmitBox(node, ctx, level)
            "Text" -> rnEmitText(node, ctx, level)
            "Button" -> rnEmitButton(node, ctx, level)
            "Image" -> rnEmitImage(node, ctx, level)
            "Icon" -> rnEmitIcon(node, ctx, level)
            "TextField" -> rnEmitTextField(node, ctx, level)
            "Switch" -> rnEmitSwitch(node, ctx, level)
            "Checkbox" -> rnEmitCheckbox(node, ctx, level)
            "Slider" -> rnEmitSlider(node, ctx, level)
            "Card" -> rnEmitCard(node, ctx, level)
            "List" -> rnEmitList(node, ctx, level)
            "ListItem" -> rnEmitListItem(node, ctx, level)
            "TopBar" -> rnEmitTopBar(node, ctx, level)
            "BottomBar" -> rnEmitBottomBar(node, ctx, level)
            "Tabs" -> rnEmitTabs(node, ctx, level)
            "Chip" -> rnEmitChip(node, ctx, level)
            "Fab" -> rnEmitFab(node, ctx, level)
            "Dialog" -> rnEmitDialog(node, ctx, level)
            "Spacer" -> rnEmitSpacer(node, ctx, level)
            "Divider" -> rnEmitDivider(node, ctx, level)
            "Progress" -> rnEmitProgress(node, ctx, level)
            "Avatar" -> rnEmitAvatar(node, ctx, level)
            "Badge" -> rnEmitBadge(node, ctx, level)
            "Scaffold" -> rnEmitScaffold(node, ctx, level)
            "Scroll" -> rnEmitScroll(node, ctx, level)
            "Grid" -> rnEmitGrid(node, ctx, level)
            "ComponentInstance" -> rnEmitComponentInstance(node, ctx, level)
            "Conditional" -> rnEmitConditional(node, ctx, level)
            "Repeat" -> rnEmitRepeat(node, ctx, level)
            else -> rnEmitUnknown(node, ctx, level)
        }
    return RnJsx.wrapVisible(node, ctx, rendered, level)
}

/** Placeholder for an unknown kind, keeping children visible. */
internal fun rnEmitUnknown(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    ctx.diagnostic(
        "RN_UNKNOWN_KIND",
        "warning",
        "Unknown node kind '${node.kind}' rendered as a labelled View.",
        node,
    )
    ctx.loss("Unknown kind '${node.kind}' on node ${node.id.value} has no React Native mapping.")
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    val label =
        RnJsx.textElement(
            "Text",
            RnAttrs(),
            RnFormat.escapeJsxText(node.kind),
            level + 1,
        )
    val inner =
        listOf(label, RnJsx.children(node, ctx, level + 1))
            .filter { it.isNotBlank() }
            .joinToString("\n")
    return RnJsx.element("View", attrs, inner, level)
}

/** Emits a fragment wrapping several rendered children. */
internal fun rnEmitFragment(
    children: List<String>,
    level: Int,
): String {
    val inner = children.filter { it.isNotBlank() }.joinToString("\n")
    if (inner.isBlank()) return RnJsx.pad(level) + "<View />"
    return RnJsx.pad(level) + "<>\n" + inner + "\n" + RnJsx.pad(level) + "</>"
}
