package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * JSX dispatch for React web node kinds with semantic HTML elements.
 *
 * Containers live in RwContainers and leaf controls in RwControls; this
 * file owns element helpers, void elements and visibility wrapping.
 */
internal object RwJsx {
    /** Indentation prefix. */
    fun pad(level: Int): String = RwFormat.INDENT.repeat(level)

    /** HTML void elements rendered self-closing in JSX. */
    val voidElements: Set<String> =
        setOf(
            "img",
            "input",
            "hr",
            "br",
            "meta",
            "link",
            "source",
        )

    /** Renders an element with rendered children. */
    fun element(
        tag: String,
        attrs: RwAttrs,
        inner: String,
        level: Int,
    ): String {
        if (tag in voidElements) return selfClosing(tag, attrs, level)
        if (inner.isBlank()) {
            return pad(level) + "<" + tag + attrs.render() + " />"
        }
        return pad(level) + "<" + tag + attrs.render() + ">\n" + inner +
            "\n" + pad(level) + "</" + tag + ">"
    }

    /** Renders a self-closing element. */
    fun selfClosing(
        tag: String,
        attrs: RwAttrs,
        level: Int,
    ): String = pad(level) + "<" + tag + attrs.render() + " />"

    /** Renders an element with a single text run. */
    fun textElement(
        tag: String,
        attrs: RwAttrs,
        text: String,
        level: Int,
    ): String {
        if (text.isEmpty()) return selfClosing(tag, attrs, level)
        if (!text.contains("\n") && text.length <= 60) {
            return pad(level) + "<" + tag + attrs.render() + ">" + text +
                "</" + tag + ">"
        }
        return pad(level) + "<" + tag + attrs.render() + ">\n" +
            pad(level + 1) + text + "\n" + pad(level) + "</" + tag + ">"
    }

    /** Emits children, optionally one slot only. */
    fun children(
        node: MtNode,
        ctx: RwContext,
        level: Int,
        slot: String? = null,
    ): String {
        val selected =
            if (slot == null) {
                node.children
            } else {
                node.children.filter { it.slot == slot }
            }
        return selected.joinToString("\n") { rwEmitNode(it, ctx, level) }
    }

    /** Emits children outside the given slots. */
    fun childrenExcept(
        node: MtNode,
        ctx: RwContext,
        level: Int,
        slots: Set<String>,
    ): String =
        node.children
            .filter { it.slot == null || it.slot !in slots }
            .joinToString("\n") { rwEmitNode(it, ctx, level) }

    /** True when a slot has children. */
    fun hasSlot(
        node: MtNode,
        slot: String,
    ): Boolean = node.children.any { it.slot == slot }

    /** Wraps JSX in a bound visibility condition. */
    fun wrapVisible(
        node: MtNode,
        ctx: RwContext,
        rendered: String,
        level: Int,
    ): String {
        val visible = node.prop("visible") ?: return rendered
        val condition =
            when (visible) {
                is MtValue.Binding -> {
                    RwValue.bindingExpr(visible.path, ctx.params)
                }

                is MtValue.Text -> {
                    if (visible.value == "true" || visible.value == "false") {
                        return rendered
                    } else {
                        RwValue.conditionExpr(visible, ctx.params)
                    }
                }

                else -> {
                    return rendered
                }
            }
        val inner = RwFormat.reindent(rendered, level + 1)
        return pad(level) + "{" + condition + " ? (\n" + inner + "\n" +
            pad(level) + ") : null}"
    }

    /** Attributes with the node's CSS module class. */
    fun baseAttrs(
        node: MtNode,
        ctx: RwContext,
    ): RwAttrs {
        val attrs = RwAttrs()
        attrs.expr("className", ctx.classExpr(node))
        return attrs
    }
}

/** Emits one node subtree as JSX. */
internal fun rwEmitNode(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val rendered =
        when (node.kind) {
            "Column" -> rwEmitColumn(node, ctx, level)
            "Row" -> rwEmitRow(node, ctx, level)
            "Box" -> rwEmitBox(node, ctx, level)
            "Text" -> rwEmitText(node, ctx, level)
            "Button" -> rwEmitButton(node, ctx, level)
            "Image" -> rwEmitImage(node, ctx, level)
            "Icon" -> rwEmitIcon(node, ctx, level)
            "TextField" -> rwEmitTextField(node, ctx, level)
            "Switch" -> rwEmitSwitch(node, ctx, level)
            "Checkbox" -> rwEmitCheckbox(node, ctx, level)
            "Slider" -> rwEmitSlider(node, ctx, level)
            "Card" -> rwEmitCard(node, ctx, level)
            "List" -> rwEmitList(node, ctx, level)
            "ListItem" -> rwEmitListItem(node, ctx, level)
            "TopBar" -> rwEmitTopBar(node, ctx, level)
            "BottomBar" -> rwEmitBottomBar(node, ctx, level)
            "Tabs" -> rwEmitTabs(node, ctx, level)
            "Chip" -> rwEmitChip(node, ctx, level)
            "Fab" -> rwEmitFab(node, ctx, level)
            "Dialog" -> rwEmitDialog(node, ctx, level)
            "Spacer" -> rwEmitSpacer(node, ctx, level)
            "Divider" -> rwEmitDivider(node, ctx, level)
            "Progress" -> rwEmitProgress(node, ctx, level)
            "Avatar" -> rwEmitAvatar(node, ctx, level)
            "Badge" -> rwEmitBadge(node, ctx, level)
            "Scaffold" -> rwEmitScaffold(node, ctx, level)
            "Scroll" -> rwEmitScroll(node, ctx, level)
            "Grid" -> rwEmitGrid(node, ctx, level)
            "ComponentInstance" -> rwEmitComponentInstance(node, ctx, level)
            "Conditional" -> rwEmitConditional(node, ctx, level)
            "Repeat" -> rwEmitRepeat(node, ctx, level)
            else -> rwEmitUnknown(node, ctx, level)
        }
    return RwJsx.wrapVisible(node, ctx, rendered, level)
}

/** Placeholder section for an unknown kind, keeping children. */
internal fun rwEmitUnknown(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    ctx.diagnostic(
        "RW_UNKNOWN_KIND",
        "warning",
        "Unknown node kind '${node.kind}' rendered as a section.",
        node,
    )
    ctx.loss("Unknown kind '${node.kind}' on node ${node.id.value} has no React web mapping.")
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("data-kind", node.kind)
    RwAccessibility.apply(attrs, node)
    val label =
        RwJsx.textElement(
            "p",
            RwAttrs(),
            RwFormat.escapeJsxText(node.kind),
            level + 1,
        )
    val inner =
        listOf(label, RwJsx.children(node, ctx, level + 1))
            .filter { it.isNotBlank() }
            .joinToString("\n")
    return RwJsx.element("section", attrs, inner, level)
}
