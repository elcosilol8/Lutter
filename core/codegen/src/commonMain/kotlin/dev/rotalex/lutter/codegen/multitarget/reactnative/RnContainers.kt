package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Container emitters for React Native: stacks, box, card, scaffold,
 * scroll, grid, list, tabs, bars and dialog.
 *
 * Each emitter maps IR layout props onto flexbox through RnStyle and
 * declares approximations such as grid wrapping as losses.
 *
 * Vertical stack.
 */
internal fun rnEmitColumn(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    return RnJsx.element("View", attrs, RnJsx.children(node, ctx, level + 1), level)
}

/** Horizontal stack. */
internal fun rnEmitRow(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    return RnJsx.element("View", attrs, RnJsx.children(node, ctx, level + 1), level)
}

/** Overlapping box; children may position themselves absolutely. */
internal fun rnEmitBox(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    val alignment = RnValue.nodeText(node, "alignment").lowercase()
    if (alignment == "center" && node.prop("alignment") != null) {
        ctx.loss(
            "Box alignment center on ${node.id.value} centers children with " +
                "flexbox; true overlay centering needs absolute positioning per child.",
        )
    }
    return RnJsx.element("View", attrs, RnJsx.children(node, ctx, level + 1), level)
}

/** Card surface, pressable when it carries an action. */
internal fun rnEmitCard(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val press = ctx.state.pressExpr(node)
    val inner = RnJsx.children(node, ctx, level + 1)
    return if (press != null) {
        val attrs = RnAttrs()
        attrs.exprIf("style", RnJsx.pressedStyleExpr(node, ctx))
        attrs.expr("onPress", press)
        if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
        RnAccessibility.apply(attrs, node, ctx.params, forceRole = "button")
        RnJsx.element("Pressable", attrs, inner, level)
    } else {
        val attrs = RnJsx.baseAttrs(node, ctx)
        RnAccessibility.apply(attrs, node, ctx.params)
        RnJsx.element("View", attrs, inner, level)
    }
}

/** Screen scaffold with top bar, content, bottom bar and fab slots. */
internal fun rnEmitScaffold(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    val parts = mutableListOf<String>()
    if (RnJsx.hasSlot(node, "topBar")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "topBar")
    }
    val contentStyle =
        ctx.auxStyleExpr(
            node,
            "Content",
            listOf(RnStyleEntry("flex", "1")),
        )
    val contentChildren =
        if (RnJsx.hasSlot(node, "content")) {
            RnJsx.children(node, ctx, level + 2, slot = "content")
        } else {
            RnJsx.childrenExcept(node, ctx, level + 2, setOf("topBar", "bottomBar", "fab"))
        }
    if (contentChildren.isNotBlank()) {
        val contentAttrs = RnAttrs()
        contentAttrs.exprIf("style", contentStyle)
        parts += RnJsx.element("View", contentAttrs, contentChildren, level + 1)
    }
    if (RnJsx.hasSlot(node, "bottomBar")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "bottomBar")
    }
    if (RnJsx.hasSlot(node, "fab")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "fab")
    }
    val inner = parts.filter { it.isNotBlank() }.joinToString("\n")
    return RnJsx.element("SafeAreaView", attrs, inner, level)
}

/** Scrollable region with optional horizontal direction. */
internal fun rnEmitScroll(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    val horizontal = RnValue.nodeBool(node, "horizontal", false)
    if (horizontal) attrs.bool("horizontal", true)
    val contentEntries = mutableListOf<RnStyleEntry>()
    RnValue.dimensionExpr(RnValue.firstProp(node, "gap", "spacing"), ctx.params)?.let {
        contentEntries += RnStyleEntry("gap", it)
    }
    contentEntries += RnStyle.spacingEntries("padding", node.prop("padding"), ctx.params)
    if (RnValue.nodeBool(node, "fillMaxWidth", false)) {
        contentEntries += RnStyleEntry("flexGrow", "1")
    }
    val contentStyle = ctx.auxStyleExpr(node, "Content", contentEntries)
    attrs.exprIf("contentContainerStyle", contentStyle)
    attrs.bool("showsVerticalScrollIndicator", !horizontal)
    attrs.bool("showsHorizontalScrollIndicator", horizontal)
    if (RnValue.nodeBool(node, "nestedScroll", false)) {
        attrs.bool("nestedScrollEnabled", true)
    }
    RnAccessibility.apply(attrs, node, ctx.params)
    return RnJsx.element("ScrollView", attrs, RnJsx.children(node, ctx, level + 1), level)
}

/** Grid approximated with wrapping flex rows and percentage cells. */
internal fun rnEmitGrid(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val columns = RnValue.nodeNumber(node, "columns", 2.0).toInt().coerceIn(1, 12)
    val gap = RnValue.numberOrNull(RnValue.firstProp(node, "gap", "spacing")) ?: 0.0
    ctx.loss(
        "Grid ${node.id.value} is approximated with flexWrap and percentage " +
            "cell widths; row heights follow the tallest cell in each row.",
    )
    val cellEntries =
        mutableListOf(
            RnStyleEntry("width", RnFormat.stringLiteral(RnFormat.percent(100.0 / columns))),
        )
    if (gap > 0.0) {
        cellEntries += RnStyleEntry("padding", RnFormat.number(gap / 2.0))
    }
    val cellStyle = ctx.auxStyleExpr(node, "Cell", cellEntries)
    val cells =
        node.children.map { child ->
            val cellAttrs = RnAttrs()
            cellAttrs.exprIf("style", cellStyle)
            RnJsx.element("View", cellAttrs, rnEmitNode(child, ctx, level + 2), level + 1)
        }
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    return RnJsx.element("View", attrs, cells.joinToString("\n"), level)
}

/** List: FlatList when data-bound, otherwise a plain stack of rows. */
internal fun rnEmitList(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val dataValue = RnValue.firstProp(node, "items", "data")
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    RnAccessibility.apply(attrs, node, ctx.params)
    if (dataValue == null) {
        return RnJsx.element("View", attrs, RnJsx.children(node, ctx, level + 1), level)
    }
    ctx.loss(
        "Data-driven List ${node.id.value} renders its first child as the " +
            "FlatList row template; additional static children are ignored.",
    )
    val template = node.children.firstOrNull()
    attrs.expr("data", ctx.state.itemsExpr(node))
    attrs.expr(
        "keyExtractor",
        ctx.state.keyExpr(node).let { key ->
            "(_item, index) => " + key.replace("item.", "_item.")
        },
    )
    val rowJsx =
        if (template != null) {
            RnFormat.reindent(rnEmitNode(template, ctx, level + 2), level + 2)
        } else {
            RnJsx.pad(level + 2) + "<View />"
        }
    val renderItem = "({ item, index }) => (\n" + rowJsx + "\n" + RnJsx.pad(level + 1) + ")"
    attrs.expr("renderItem", renderItem)
    val separator = RnValue.numberOrNull(node.prop("separatorHeight"))
    if (separator != null && separator > 0.0) {
        val separatorStyle =
            ctx.auxStyleExpr(
                node,
                "Separator",
                listOf(
                    RnStyleEntry("height", RnFormat.number(separator)),
                    RnStyleEntry("backgroundColor", "theme.colors.outline"),
                ),
            )
        attrs.expr(
            "ItemSeparatorComponent",
            "() => <View style={" + (separatorStyle ?: "undefined") + "} />",
        )
    }
    if (RnValue.nodeBool(node, "horizontal", false)) attrs.bool("horizontal", true)
    return RnJsx.selfClosing("FlatList", attrs, level)
}

/** Top app bar with optional back action and slot content. */
internal fun rnEmitTopBar(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    val parts = mutableListOf<String>()
    if (RnJsx.hasSlot(node, "leading")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "leading")
    } else if (RnValue.nodeBool(node, "showBack", false) || node.prop("onBack") != null) {
        val backAttrs = RnAttrs()
        val backPress =
            ctx.state.pressExpr(node, "onBack")
                ?: "(() => props.navigation?.goBack())"
        backAttrs.expr("onPress", backPress)
        backAttrs.string("accessibilityRole", "button")
        backAttrs.string("accessibilityLabel", "Back")
        val backLabel =
            RnJsx.textElement(
                "Text",
                RnAttrs(),
                RnFormat.escapeJsxText("<"),
                level + 2,
            )
        parts += RnJsx.element("Pressable", backAttrs, backLabel, level + 1)
        ctx.loss(
            "TopBar ${node.id.value} back affordance is a text glyph; " +
                "replace it with a platform icon for production.",
        )
    }
    val title = RnValue.firstProp(node, "title", "text", "label")
    if (title != null) {
        val titleStyle =
            ctx.auxStyleExpr(
                node,
                "Title",
                listOf(
                    RnStyleEntry("fontSize", "18"),
                    RnStyleEntry("fontWeight", "'600'"),
                    RnStyleEntry("color", "theme.colors.onSurface"),
                    RnStyleEntry("flex", "1"),
                ),
            )
        val titleAttrs = RnAttrs()
        titleAttrs.exprIf("style", titleStyle)
        titleAttrs.expr("numberOfLines", "1")
        parts +=
            RnJsx.textElement(
                "Text",
                titleAttrs,
                RnValue.jsxText(title, ctx.params),
                level + 1,
            )
    }
    if (RnJsx.hasSlot(node, "actions")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "actions")
    }
    val unslotted = RnJsx.childrenExcept(node, ctx, level + 1, setOf("leading", "actions"))
    if (unslotted.isNotBlank()) parts += unslotted
    return RnJsx.element("View", attrs, parts.filter { it.isNotBlank() }.joinToString("\n"), level)
}

/** Bottom navigation bar with selectable items. */
internal fun rnEmitBottomBar(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    val items =
        node.children.mapIndexed { index, child ->
            rnEmitBarItem(child, ctx, level + 1, index, variable)
        }
    if (items.isEmpty()) {
        val labels = (node.prop("items") as? MtValue.ListValue)?.items.orEmpty()
        val generated =
            labels.mapIndexed { index, label ->
                rnEmitBarLabel(node, ctx, level + 1, index, RnValue.jsxText(label, ctx.params), variable)
            }
        return RnJsx.element("View", attrs, generated.joinToString("\n"), level)
    }
    return RnJsx.element("View", attrs, items.joinToString("\n"), level)
}

/** One bottom bar item wrapping a child node. */
internal fun rnEmitBarItem(
    child: MtNode,
    ctx: RnContext,
    level: Int,
    index: Int,
    variable: RnStateVar?,
): String {
    if (variable == null) return rnEmitNode(child, ctx, level)
    val itemStyle =
        ctx.auxStyleExpr(
            child,
            "BarItem",
            listOf(
                RnStyleEntry("flex", "1"),
                RnStyleEntry("alignItems", "'center'"),
                RnStyleEntry("paddingVertical", "8"),
            ),
        )
    val attrs = RnAttrs()
    attrs.exprIf("style", itemStyle)
    attrs.expr("onPress", "() => " + variable.setter + "(" + index + ")")
    attrs.string("accessibilityRole", "tab")
    attrs.expr(
        "accessibilityState",
        "{ selected: " + variable.name + " === " + index + " }",
    )
    val label = RnAccessibility.labelFor(child)
    if (label.isNotEmpty()) attrs.string("accessibilityLabel", label)
    return RnJsx.element("Pressable", attrs, rnEmitNode(child, ctx, level + 1), level)
}

/** One bottom bar item generated from a label value. */
internal fun rnEmitBarLabel(
    node: MtNode,
    ctx: RnContext,
    level: Int,
    index: Int,
    label: String,
    variable: RnStateVar?,
): String {
    val attrs = RnAttrs()
    if (variable != null) {
        attrs.expr("onPress", "() => " + variable.setter + "(" + index + ")")
        attrs.expr(
            "accessibilityState",
            "{ selected: " + variable.name + " === " + index + " }",
        )
    }
    attrs.string("accessibilityRole", "tab")
    val textAttrs = RnAttrs()
    textAttrs.exprIf("style", ctx.labelStyleExpr(node))
    val inner = RnJsx.textElement("Text", textAttrs, label, level + 1)
    return RnJsx.element("Pressable", attrs, inner, level)
}

/** Tab strip with panels selected by local state. */
internal fun rnEmitTabs(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val labels =
        (node.prop("tabs") as? MtValue.ListValue)?.items
            ?: (node.prop("items") as? MtValue.ListValue)?.items
            ?: emptyList()
    val panels = node.children.filter { it.slot == "panel" || it.slot == null }
    val tabCount = maxOf(labels.size, panels.size)
    val stripStyle =
        ctx.auxStyleExpr(
            node,
            "Strip",
            listOf(
                RnStyleEntry("flexDirection", "'row'"),
                RnStyleEntry("borderBottomWidth", "1"),
                RnStyleEntry("borderBottomColor", "theme.colors.outline"),
            ),
        )
    val stripAttrs = RnAttrs()
    stripAttrs.exprIf("style", stripStyle)
    stripAttrs.string("accessibilityRole", "tablist")
    val tabs =
        (0 until tabCount).map { index ->
            val labelValue = labels.getOrNull(index)
            val label =
                if (labelValue != null) {
                    RnValue.jsxText(labelValue, ctx.params)
                } else {
                    "Tab " + (index + 1)
                }
            val tabStyle =
                ctx.auxStyleExpr(
                    node,
                    "Tab",
                    listOf(
                        RnStyleEntry("flex", "1"),
                        RnStyleEntry("alignItems", "'center'"),
                        RnStyleEntry("paddingVertical", "12"),
                    ),
                )
            val activeStyle =
                ctx.auxStyleExpr(
                    node,
                    "TabActive",
                    listOf(
                        RnStyleEntry("borderBottomWidth", "2"),
                        RnStyleEntry("borderBottomColor", "theme.colors.primary"),
                    ),
                )
            val tabAttrs = RnAttrs()
            if (variable != null && tabStyle != null && activeStyle != null) {
                tabAttrs.expr(
                    "style",
                    "[" + tabStyle + ", " + variable.name + " === " + index +
                        " && " + activeStyle + "]",
                )
                tabAttrs.expr("onPress", "() => " + variable.setter + "(" + index + ")")
                tabAttrs.expr(
                    "accessibilityState",
                    "{ selected: " + variable.name + " === " + index + " }",
                )
            } else {
                tabAttrs.exprIf("style", tabStyle)
            }
            tabAttrs.string("accessibilityRole", "tab")
            val labelAttrs = RnAttrs()
            labelAttrs.exprIf("style", ctx.labelStyleExpr(node))
            val inner = RnJsx.textElement("Text", labelAttrs, label, level + 3)
            RnJsx.element("Pressable", tabAttrs, inner, level + 2)
        }
    val strip = RnJsx.element("View", stripAttrs, tabs.joinToString("\n"), level + 1)
    val panelParts =
        panels.mapIndexed { index, panel ->
            val rendered = rnEmitNode(panel, ctx, level + 2)
            if (variable == null) {
                rendered
            } else {
                RnJsx.pad(level + 1) + "{" + variable.name + " === " + index + " ? (\n" +
                    RnFormat.reindent(rendered, level + 2) + "\n" +
                    RnJsx.pad(level + 1) + ") : null}"
            }
        }
    val attrs = RnJsx.baseAttrs(node, ctx)
    RnAccessibility.apply(attrs, node, ctx.params)
    val inner = (listOf(strip) + panelParts).filter { it.isNotBlank() }.joinToString("\n")
    return RnJsx.element("View", attrs, inner, level)
}

/** Modal dialog with overlay, title, content and close action. */
internal fun rnEmitDialog(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val modalAttrs = RnAttrs()
    modalAttrs.expr("visible", variable?.name ?: "true")
    modalAttrs.bool("transparent", true)
    modalAttrs.string("animationType", RnValue.nodeText(node, "animation").ifEmpty { "fade" })
    if (variable != null) {
        modalAttrs.expr("onRequestClose", "() => " + variable.setter + "(false)")
    }
    RnAccessibility.apply(modalAttrs, node, ctx.params)
    val overlayAttrs = RnAttrs()
    overlayAttrs.exprIf("style", ctx.styleExpr(node))
    val cardStyle =
        ctx.auxStyleExpr(
            node,
            "Card",
            listOf(
                RnStyleEntry("backgroundColor", "theme.colors.surface"),
                RnStyleEntry("borderRadius", "16"),
                RnStyleEntry("padding", "20"),
                RnStyleEntry("width", "'100%'"),
                RnStyleEntry("maxWidth", "420"),
                RnStyleEntry("gap", "12"),
            ),
        )
    val cardAttrs = RnAttrs()
    cardAttrs.exprIf("style", cardStyle)
    val parts = mutableListOf<String>()
    val title = RnValue.firstProp(node, "title", "label")
    if (title != null) {
        val titleStyle =
            ctx.auxStyleExpr(
                node,
                "Title",
                listOf(
                    RnStyleEntry("fontSize", "18"),
                    RnStyleEntry("fontWeight", "'600'"),
                    RnStyleEntry("color", "theme.colors.onSurface"),
                ),
            )
        val titleAttrs = RnAttrs()
        titleAttrs.exprIf("style", titleStyle)
        parts +=
            RnJsx.textElement(
                "Text",
                titleAttrs,
                RnValue.jsxText(title, ctx.params),
                level + 3,
            )
    }
    val body = RnJsx.children(node, ctx, level + 3)
    if (body.isNotBlank()) parts += body
    val closeAction = ctx.state.pressExpr(node, "onClose")
    if (closeAction != null || variable != null) {
        val closeAttrs = RnAttrs()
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
        closeAttrs.expr("onPress", closeExpr)
        closeAttrs.string("accessibilityRole", "button")
        closeAttrs.string("accessibilityLabel", "Close dialog")
        val closeLabel = RnValue.nodeText(node, "closeLabel").ifEmpty { "Close" }
        val closeTextAttrs = RnAttrs()
        closeTextAttrs.exprIf("style", ctx.labelStyleExpr(node))
        val closeInner =
            RnJsx.textElement(
                "Text",
                closeTextAttrs,
                RnFormat.escapeJsxText(closeLabel),
                level + 4,
            )
        parts += RnJsx.element("Pressable", closeAttrs, closeInner, level + 3)
    }
    val card = RnJsx.element("View", cardAttrs, parts.joinToString("\n"), level + 2)
    val overlay = RnJsx.element("View", overlayAttrs, card, level + 1)
    return RnJsx.element("Modal", modalAttrs, overlay, level)
}
