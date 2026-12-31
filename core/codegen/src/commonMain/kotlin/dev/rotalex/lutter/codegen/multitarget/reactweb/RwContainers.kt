package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Semantic container emitters for React web: stacks, sectioning
 * elements, scaffold landmarks, lists, tabs with the ARIA tabs pattern,
 * navigation bars and the native dialog element.
 *
 * Vertical stack, a section when labelled.
 */
internal fun rwEmitColumn(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val tag =
        if (node.prop("label") != null || node.prop("title") != null) {
            attrs.string("aria-label", RwAccessibility.labelFor(node))
            "section"
        } else {
            "div"
        }
    return RwJsx.element(tag, attrs, RwJsx.children(node, ctx, level + 1), level)
}

/** Horizontal stack. */
internal fun rwEmitRow(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    return RwJsx.element("div", attrs, RwJsx.children(node, ctx, level + 1), level)
}

/** Box; a figure when it wraps an image with a caption slot. */
internal fun rwEmitBox(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    if (RwJsx.hasSlot(node, "caption")) {
        val parts = mutableListOf<String>()
        parts += RwJsx.childrenExcept(node, ctx, level + 1, setOf("caption"))
        val captionAttrs = RwAttrs()
        captionAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "caption",
                listOf(
                    RwCssDecl("font-size", "13px"),
                    RwCssDecl("color", "var(--on-surface-variant)"),
                    RwCssDecl("margin-top", "8px"),
                ),
            ),
        )
        val captionInner = RwJsx.children(node, ctx, level + 2, slot = "caption")
        parts += RwJsx.element("figcaption", captionAttrs, captionInner, level + 1)
        return RwJsx.element(
            "figure",
            attrs,
            parts.filter { it.isNotBlank() }.joinToString("\n"),
            level,
        )
    }
    return RwJsx.element("div", attrs, RwJsx.children(node, ctx, level + 1), level)
}

/** Card as an article, interactive through a stretched button. */
internal fun rwEmitCard(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val parts = mutableListOf<String>()
    val title = RwValue.firstProp(node, "title", "label")
    if (title != null && node.children.none { it.kind == "Text" }) {
        val titleAttrs = RwAttrs()
        titleAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "title",
                listOf(
                    RwCssDecl("font-size", "18px"),
                    RwCssDecl("font-weight", "600"),
                    RwCssDecl("margin", "0"),
                ),
            ),
        )
        parts +=
            RwJsx.textElement(
                "h3",
                titleAttrs,
                RwValue.jsxText(title, ctx.params),
                level + 1,
            )
    }
    val children = RwJsx.children(node, ctx, level + 1)
    if (children.isNotBlank()) parts += children
    val press = ctx.state.pressExpr(node)
    if (press != null) {
        val buttonAttrs = RwAttrs()
        buttonAttrs.string("type", "button")
        buttonAttrs.expr("onClick", press)
        if (!RwValue.nodeBool(node, "enabled", true)) buttonAttrs.bool("disabled", true)
        buttonAttrs.string(
            "aria-label",
            RwAccessibility.labelFor(node).ifEmpty { "Open card" },
        )
        buttonAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "action",
                listOf(
                    RwCssDecl("align-self", "flex-start"),
                    RwCssDecl("background", "none"),
                    RwCssDecl("border", "none"),
                    RwCssDecl("color", "var(--primary)"),
                    RwCssDecl("cursor", "pointer"),
                    RwCssDecl("font", "inherit"),
                    RwCssDecl("padding", "0"),
                    RwCssDecl("font-weight", "600"),
                ),
            ),
        )
        val actionLabel = RwValue.nodeText(node, "actionLabel").ifEmpty { "Open" }
        parts +=
            RwJsx.textElement(
                "button",
                buttonAttrs,
                RwFormat.escapeJsxText(actionLabel),
                level + 1,
            )
        ctx.loss(
            "Card ${node.id.value} click handling is an explicit action " +
                "button, not a whole-card click target, to keep nested " +
                "interactive content valid HTML.",
        )
    }
    return RwJsx.element("article", attrs, parts.joinToString("\n"), level)
}

/** Scaffold with header, main and footer landmarks. */
internal fun rwEmitScaffold(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val parts = mutableListOf<String>()
    if (RwJsx.hasSlot(node, "topBar")) {
        parts += RwJsx.children(node, ctx, level + 1, slot = "topBar")
    }
    val mainAttrs = RwAttrs()
    mainAttrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "main",
            listOf(
                RwCssDecl("flex", "1 1 auto"),
                RwCssDecl("display", "flex"),
                RwCssDecl("flex-direction", "column"),
                RwCssDecl("min-height", "0"),
            ),
        ),
    )
    val content =
        if (RwJsx.hasSlot(node, "content")) {
            RwJsx.children(node, ctx, level + 2, slot = "content")
        } else {
            RwJsx.childrenExcept(node, ctx, level + 2, setOf("topBar", "bottomBar", "fab"))
        }
    if (content.isNotBlank()) {
        parts += RwJsx.element("main", mainAttrs, content, level + 1)
    }
    if (RwJsx.hasSlot(node, "bottomBar")) {
        parts += RwJsx.children(node, ctx, level + 1, slot = "bottomBar")
    }
    if (RwJsx.hasSlot(node, "fab")) {
        parts += RwJsx.children(node, ctx, level + 1, slot = "fab")
    }
    return RwJsx.element(
        "div",
        attrs,
        parts.filter { it.isNotBlank() }.joinToString("\n"),
        level,
    )
}

/** Scroll region with keyboard focusability. */
internal fun rwEmitScroll(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.expr("tabIndex", "0")
    val label = RwAccessibility.labelFor(node)
    if (label.isNotEmpty()) attrs.string("aria-label", label)
    RwAccessibility.apply(attrs, node)
    return RwJsx.element("div", attrs, RwJsx.children(node, ctx, level + 1), level)
}

/** CSS grid container. */
internal fun rwEmitGrid(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val dataValue = RwValue.firstProp(node, "items", "data")
    if (dataValue != null && node.children.isNotEmpty()) {
        val template = node.children.first()
        val item = ctx.state.itemName(node)
        val key = ctx.state.keyExpr(node)
        val templateJsx = RwFormat.reindent(rwEmitNode(template, ctx, level + 2), level + 2)
        val inner =
            RwJsx.pad(level + 1) + "{" + ctx.state.itemsExpr(node) +
                ".map((" + item + ", index) => (\n" +
                RwJsx.pad(level + 2) + "<Fragment key={" + key + "}>\n" +
                RwFormat.reindent(templateJsx, level + 3) + "\n" +
                RwJsx.pad(level + 2) + "</Fragment>\n" +
                RwJsx.pad(level + 1) + "))}"
        ctx.imports.add("react", "Fragment")
        return RwJsx.element("div", attrs, inner, level)
    }
    return RwJsx.element("div", attrs, RwJsx.children(node, ctx, level + 1), level)
}

/** Unordered list, or a data-driven list of row templates. */
internal fun rwEmitList(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val dataValue = RwValue.firstProp(node, "items", "data")
    if (dataValue != null && node.children.isNotEmpty()) {
        val template = node.children.first()
        val item = ctx.state.itemName(node)
        val key = ctx.state.keyExpr(node)
        val rowAttrs = RwAttrs()
        rowAttrs.expr(
            "className",
            ctx.auxClassExpr(node, "row", listOf(RwCssDecl("display", "contents"))),
        )
        val templateJsx = rwEmitNode(template, ctx, level + 3)
        val row = RwJsx.element("li", rowAttrs, templateJsx, level + 2)
        val inner =
            RwJsx.pad(level + 1) + "{" + ctx.state.itemsExpr(node) +
                ".map((" + item + ", index) => (\n" +
                RwFormat.reindent(row.replace("<li", "<li key={" + key + "}"), level + 2) +
                "\n" + RwJsx.pad(level + 1) + "))}"
        ctx.loss(
            "Data-driven List ${node.id.value} renders its first child as " +
                "the row template; windowing for large lists is not generated.",
        )
        return RwJsx.element("ul", attrs, inner, level)
    }
    val ordered = RwValue.nodeBool(node, "ordered", false)
    return RwJsx.element(
        if (ordered) "ol" else "ul",
        attrs,
        RwJsx.children(node, ctx, level + 1),
        level,
    )
}

/** Header landmark with title and navigation actions. */
internal fun rwEmitTopBar(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val parts = mutableListOf<String>()
    if (RwJsx.hasSlot(node, "leading")) {
        parts += RwJsx.children(node, ctx, level + 1, slot = "leading")
    }
    val title = RwValue.firstProp(node, "title", "text", "label")
    if (title != null) {
        val titleAttrs = RwAttrs()
        titleAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "title",
                listOf(
                    RwCssDecl("font-size", "18px"),
                    RwCssDecl("font-weight", "600"),
                    RwCssDecl("margin", "0"),
                    RwCssDecl("flex", "1 1 auto"),
                ),
            ),
        )
        parts +=
            RwJsx.textElement(
                "h1",
                titleAttrs,
                RwValue.jsxText(title, ctx.params),
                level + 1,
            )
    }
    if (RwJsx.hasSlot(node, "actions")) {
        val navAttrs = RwAttrs()
        navAttrs.string("aria-label", "Actions")
        navAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "actions",
                listOf(
                    RwCssDecl("display", "flex"),
                    RwCssDecl("gap", "8px"),
                    RwCssDecl("align-items", "center"),
                ),
            ),
        )
        val actions = RwJsx.children(node, ctx, level + 2, slot = "actions")
        parts += RwJsx.element("nav", navAttrs, actions, level + 1)
    }
    val unslotted = RwJsx.childrenExcept(node, ctx, level + 1, setOf("leading", "actions"))
    if (unslotted.isNotBlank()) parts += unslotted
    return RwJsx.element(
        "header",
        attrs,
        parts.filter { it.isNotBlank() }.joinToString("\n"),
        level,
    )
}

/** Bottom navigation landmark with selectable items. */
internal fun rwEmitBottomBar(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("aria-label", RwAccessibility.labelFor(node).ifEmpty { "Primary" })
    RwAccessibility.apply(attrs, node)
    val items =
        node.children.mapIndexed { index, child ->
            rwEmitBarItem(child, ctx, level + 1, index, variable)
        }
    if (items.isEmpty()) {
        val labels = (node.prop("items") as? MtValue.ListValue)?.items.orEmpty()
        val generated =
            labels.mapIndexed { index, label ->
                rwEmitBarLabel(node, ctx, level + 1, index, label, variable)
            }
        return RwJsx.element("nav", attrs, generated.joinToString("\n"), level)
    }
    return RwJsx.element("nav", attrs, items.joinToString("\n"), level)
}

/** One bottom bar item as a button wrapping child content. */
internal fun rwEmitBarItem(
    child: MtNode,
    ctx: RwContext,
    level: Int,
    index: Int,
    variable: RwStateVar?,
): String {
    if (variable == null) return rwEmitNode(child, ctx, level)
    val attrs = RwAttrs()
    attrs.string("type", "button")
    attrs.expr("onClick", "() => " + variable.setter + "(" + index + ")")
    attrs.expr(
        "aria-current",
        variable.name + " === " + index + " ? 'page' : undefined",
    )
    attrs.expr(
        "className",
        ctx.auxClassExpr(
            child,
            "bar-item",
            listOf(
                RwCssDecl("flex", "1 1 0%"),
                RwCssDecl("display", "flex"),
                RwCssDecl("flex-direction", "column"),
                RwCssDecl("align-items", "center"),
                RwCssDecl("gap", "4px"),
                RwCssDecl("padding", "8px 4px"),
                RwCssDecl("background", "none"),
                RwCssDecl("border", "none"),
                RwCssDecl("cursor", "pointer"),
                RwCssDecl("font", "inherit"),
                RwCssDecl("color", "inherit"),
            ),
        ),
    )
    val label = RwAccessibility.labelFor(child)
    if (label.isNotEmpty()) attrs.string("aria-label", label)
    return RwJsx.element("button", attrs, rwEmitNode(child, ctx, level + 1), level)
}

/** One bottom bar item generated from a label. */
internal fun rwEmitBarLabel(
    node: MtNode,
    ctx: RwContext,
    level: Int,
    index: Int,
    label: MtValue,
    variable: RwStateVar?,
): String {
    val attrs = RwAttrs()
    attrs.string("type", "button")
    if (variable != null) {
        attrs.expr("onClick", "() => " + variable.setter + "(" + index + ")")
        attrs.expr(
            "aria-current",
            variable.name + " === " + index + " ? 'page' : undefined",
        )
    }
    attrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "bar-item",
            listOf(
                RwCssDecl("flex", "1 1 0%"),
                RwCssDecl("padding", "8px 4px"),
                RwCssDecl("background", "none"),
                RwCssDecl("border", "none"),
                RwCssDecl("cursor", "pointer"),
                RwCssDecl("font", "inherit"),
                RwCssDecl("color", "inherit"),
            ),
        ),
    )
    return RwJsx.textElement(
        "button",
        attrs,
        RwValue.jsxText(label, ctx.params),
        level,
    )
}

/** Tabs following the ARIA tabs pattern with tab panels. */
internal fun rwEmitTabs(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val labels =
        (node.prop("tabs") as? MtValue.ListValue)?.items
            ?: (node.prop("items") as? MtValue.ListValue)?.items
            ?: emptyList()
    val panels = node.children.filter { it.slot == "panel" || it.slot == null }
    val tabCount = maxOf(labels.size, panels.size)
    val baseId = RwNames.domId(node.id.value)
    val stripAttrs = RwAttrs()
    stripAttrs.string("role", "tablist")
    stripAttrs.string("aria-label", RwAccessibility.labelFor(node).ifEmpty { "Tabs" })
    stripAttrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "tablist",
            listOf(
                RwCssDecl("display", "flex"),
                RwCssDecl("border-bottom", "1px solid var(--outline-variant)"),
            ),
        ),
    )
    val tabs =
        (0 until tabCount).map { index ->
            val labelValue = labels.getOrNull(index)
            val label =
                if (labelValue != null) {
                    RwValue.jsxText(labelValue, ctx.params)
                } else {
                    "Tab " + (index + 1)
                }
            val tabAttrs = RwAttrs()
            tabAttrs.string("type", "button")
            tabAttrs.string("role", "tab")
            tabAttrs.string("id", baseId + "-tab-" + index)
            tabAttrs.string("aria-controls", baseId + "-panel-" + index)
            if (variable != null) {
                tabAttrs.expr(
                    "aria-selected",
                    variable.name + " === " + index,
                )
                tabAttrs.expr(
                    "tabIndex",
                    variable.name + " === " + index + " ? 0 : -1",
                )
                tabAttrs.expr("onClick", "() => " + variable.setter + "(" + index + ")")
            } else {
                tabAttrs.expr("aria-selected", (index == 0).toString())
            }
            tabAttrs.expr(
                "className",
                ctx.auxClassExpr(
                    node,
                    "tab",
                    listOf(
                        RwCssDecl("flex", "1 1 0%"),
                        RwCssDecl("padding", "12px 16px"),
                        RwCssDecl("background", "none"),
                        RwCssDecl("border", "none"),
                        RwCssDecl("border-bottom", "2px solid transparent"),
                        RwCssDecl("cursor", "pointer"),
                        RwCssDecl("font", "inherit"),
                        RwCssDecl("color", "inherit"),
                    ),
                ),
            )
            RwJsx.textElement("button", tabAttrs, label, level + 2)
        }
    val strip = RwJsx.element("div", stripAttrs, tabs.joinToString("\n"), level + 1)
    val panelParts =
        panels.mapIndexed { index, panel ->
            val panelAttrs = RwAttrs()
            panelAttrs.string("role", "tabpanel")
            panelAttrs.string("id", baseId + "-panel-" + index)
            panelAttrs.string("aria-labelledby", baseId + "-tab-" + index)
            if (variable != null) {
                panelAttrs.bool("hidden", false)
                val inner = rwEmitNode(panel, ctx, level + 2)
                val rendered = RwJsx.element("div", panelAttrs, inner, level + 1)
                RwJsx.pad(level + 1) + "{" + variable.name + " === " + index +
                    " ? (\n" + RwFormat.reindent(rendered, level + 2) + "\n" +
                    RwJsx.pad(level + 1) + ") : null}"
            } else {
                RwJsx.element(
                    "div",
                    panelAttrs,
                    rwEmitNode(panel, ctx, level + 2),
                    level + 1,
                )
            }
        }
    ctx.loss(
        "Tabs ${node.id.value} implement click selection and roving " +
            "tabindex; arrow-key navigation between tabs is not generated.",
    )
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val inner = (listOf(strip) + panelParts).joinToString("\n")
    return RwJsx.element("div", attrs, inner, level)
}

/** Native dialog element synced through a ref and effect. */
internal fun rwEmitDialog(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.expr("ref", ctx.state.dialogRefName(node))
    val title = RwValue.firstProp(node, "title", "label")
    val titleId = RwNames.domId(node.id.value) + "-title"
    if (title != null) attrs.string("aria-labelledby", titleId)
    if (variable != null) {
        attrs.expr(
            "onClose",
            "() => " + variable.setter + "(false)",
        )
        attrs.expr(
            "onCancel",
            "() => " + variable.setter + "(false)",
        )
    }
    RwAccessibility.apply(attrs, node)
    val parts = mutableListOf<String>()
    if (title != null) {
        val titleAttrs = RwAttrs()
        titleAttrs.string("id", titleId)
        titleAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "title",
                listOf(
                    RwCssDecl("font-size", "18px"),
                    RwCssDecl("font-weight", "600"),
                    RwCssDecl("margin", "0 0 12px"),
                ),
            ),
        )
        parts +=
            RwJsx.textElement(
                "h2",
                titleAttrs,
                RwValue.jsxText(title, ctx.params),
                level + 1,
            )
    }
    val body = RwJsx.children(node, ctx, level + 1)
    if (body.isNotBlank()) parts += body
    val closeAction = ctx.state.pressExpr(node, "onClose")
    if (closeAction != null || variable != null) {
        val closeAttrs = RwAttrs()
        closeAttrs.string("type", "button")
        val closeExpr =
            when {
                closeAction != null && variable != null -> {
                    "() => { " + variable.setter + "(false); " + closeAction + "(); }"
                }

                variable != null -> {
                    "() => " + variable.setter + "(false)"
                }

                else -> {
                    closeAction ?: ""
                }
            }
        closeAttrs.expr("onClick", closeExpr)
        closeAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "close",
                listOf(
                    RwCssDecl("margin-top", "16px"),
                    RwCssDecl("background", "none"),
                    RwCssDecl("border", "none"),
                    RwCssDecl("color", "var(--primary)"),
                    RwCssDecl("cursor", "pointer"),
                    RwCssDecl("font", "inherit"),
                    RwCssDecl("font-weight", "600"),
                    RwCssDecl("padding", "8px 0"),
                ),
            ),
        )
        val closeLabel = RwValue.nodeText(node, "closeLabel").ifEmpty { "Close" }
        parts +=
            RwJsx.textElement(
                "button",
                closeAttrs,
                RwFormat.escapeJsxText(closeLabel),
                level + 1,
            )
    }
    return RwJsx.element("dialog", attrs, parts.joinToString("\n"), level)
}
