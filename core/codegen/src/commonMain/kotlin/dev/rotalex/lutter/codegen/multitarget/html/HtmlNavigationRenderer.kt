package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Navigation and chrome kinds: TopBar as a sticky header, BottomBar as a
 * navigation landmark with current-page marking, Tabs with full tablist
 * semantics and panels, Dialog as a native dialog element with a trigger,
 * and Scaffold assembling top bar, content, bottom bar and fab slots into
 * page landmarks.
 */
public object HtmlNavigationRenderer {
    /** Dispatches navigation kinds. */
    public fun render(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        when (node.kind) {
            "TopBar" -> renderTopBar(node, ctx, writer)
            "BottomBar" -> renderBottomBar(node, ctx, writer)
            "Tabs" -> renderTabs(node, ctx, writer)
            "Dialog" -> renderDialog(node, ctx, writer)
            "Scaffold" -> renderScaffold(node, ctx, writer)
            else -> HtmlNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /**
     * Sticky app bar: optional back or navigation icon, title, and action
     * children grouped at the end. The title is the page h1 when the bar is
     * the screen chrome.
     */
    public fun renderTopBar(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        writer.open("header", attrs)
        val navIcon = HtmlValues.string(node, "navigationIcon")
        val backRoute = HtmlValues.string(node, "backRoute")
        if (navIcon.isNotEmpty() || backRoute.isNotEmpty() || HtmlValues.bool(node, "showBack")) {
            val backAttrs =
                htmlAttrs(
                    "class" to "mt-top-bar__nav",
                    "href" to if (backRoute.isNotEmpty()) ctx.hrefForRoute(backRoute) else "#",
                    "aria-label" to HtmlValues.string(node, "navigationLabel", "Back"),
                )
            if (backRoute.isEmpty()) backAttrs["data-action"] = "navigateBack"
            writer.open("a", backAttrs)
            writer.raw(HtmlIcons.svg(navIcon.ifEmpty { "arrow-left" }, 24.0))
            writer.close("a")
        }
        val title = HtmlValues.firstString(node, "title", "text", "label")
        val titleChildren = node.children.filter { it.slot == "title" }
        val actionChildren =
            node.children.filter {
                it.slot == "actions" ||
                    it.kind in setOf("Icon", "Button", "Chip", "Badge", "Avatar")
            }
        val otherChildren = node.children.filter { it !in titleChildren && it !in actionChildren }
        if (title.isNotEmpty() && titleChildren.isEmpty()) {
            writer.element("h1", htmlAttrs("class" to "mt-top-bar__title"), title)
        }
        for (child in titleChildren) HtmlNodeRenderer.render(child, ctx, writer)
        for (child in otherChildren) HtmlNodeRenderer.render(child, ctx, writer)
        if (actionChildren.isNotEmpty()) {
            writer.open("div", htmlAttrs("class" to "mt-top-bar__actions"))
            for (child in actionChildren) HtmlNodeRenderer.render(child, ctx, writer)
            writer.close("div")
        }
        writer.close("header")
        ctx.loss(HtmlLosses.SAFE_AREA)
    }

    /**
     * Bottom navigation landmark. Children with routes become links with
     * aria-current on the active destination; label and icon compose into
     * the standard indicator pill layout.
     */
    public fun renderBottomBar(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        if (attrs["aria-label"] == null) attrs["aria-label"] = "Primary"
        writer.open("nav", attrs)
        for (child in node.children) {
            renderBottomBarItem(child, ctx, writer)
        }
        if (node.children.isEmpty()) {
            for (screen in ctx.document.screens) {
                val itemAttrs =
                    htmlAttrs(
                        "class" to "mt-bottom-bar__item",
                        "href" to ctx.options.basePath + ctx.fileNameFor(screen),
                    )
                if (ctx.screen?.id == screen.id) itemAttrs["aria-current"] = "page"
                writer.open("a", itemAttrs)
                writer.raw(HtmlIcons.svg("home", 24.0))
                writer.element("span", htmlAttrs("class" to "mt-bottom-bar__label"), screen.name)
                writer.close("a")
            }
        }
        writer.close("nav")
        ctx.loss(HtmlLosses.SAFE_AREA)
    }

    /** One bottom bar destination. */
    public fun renderBottomBarItem(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val route = HtmlValues.string(node, "route")
        val label = HtmlValues.firstString(node, "label", "text", "title")
        val icon = HtmlValues.string(node, "icon")
        val selected =
            HtmlValues.bool(node, "selected") ||
                (
                    route.isNotEmpty() &&
                        ctx.screen != null &&
                        HtmlRenderContext.normaliseRoute(route) ==
                        HtmlRenderContext.normaliseRoute(ctx.screen?.route ?: "")
                )
        val classes = mutableListOf("mt-bottom-bar__item")
        if (selected) classes += "mt-selected"
        val attrs =
            htmlAttrs(
                "class" to classes.joinToString(" "),
                "data-kind" to node.kind,
            )
        val tag =
            if (route.isNotEmpty()) {
                attrs["href"] = ctx.hrefForRoute(route)
                "a"
            } else {
                attrs["type"] = "button"
                val action = HtmlValues.string(node, "onClick")
                if (action.isNotEmpty()) attrs["data-action"] = action
                "button"
            }
        if (selected) attrs["aria-current"] = "page"
        writer.open(tag, attrs)
        if (icon.isNotEmpty()) {
            writer.open("span", htmlAttrs("class" to "mt-icon", "aria-hidden" to "true"))
            writer.raw(HtmlIcons.svg(icon, 24.0))
            writer.close("span")
        }
        if (label.isNotEmpty()) {
            writer.element("span", htmlAttrs("class" to "mt-bottom-bar__label"), label)
        }
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close(tag)
    }

    /**
     * Tabs with tablist, tab and tabpanel roles, roving tabindex and
     * aria-controls wiring. Each child is one tab; its children form the
     * panel, or a route turns the tab into a page link.
     */
    public fun renderTabs(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val selectedIndex =
            (HtmlValues.number(node, "selectedIndex")?.toInt() ?: 0)
                .coerceIn(0, maxOf(0, node.children.size - 1))
        val baseId = ctx.uniqueId(node.id.value + "-tabs")
        writer.open("div", attrs)
        val listAttrs =
            htmlAttrs(
                "class" to "mt-tablist",
                "role" to "tablist",
                "aria-orientation" to
                    if (HtmlValues.string(node, "orientation") ==
                        "vertical"
                    ) {
                        "vertical"
                    } else {
                        "horizontal"
                    },
            )
        HtmlA11y.labelFor(node)?.let { listAttrs["aria-label"] = it }
        writer.open("div", listAttrs)
        node.children.forEachIndexed { index, child ->
            val label =
                HtmlValues
                    .firstString(child, "label", "text", "title")
                    .ifEmpty { "Tab " + (index + 1) }
            val icon = HtmlValues.string(child, "icon")
            val route = HtmlValues.string(child, "route")
            val tabAttrs =
                htmlAttrs(
                    "class" to "mt-tab",
                    "role" to "tab",
                    "id" to "$baseId-tab-$index",
                    "aria-selected" to (index == selectedIndex).toString(),
                    "aria-controls" to "$baseId-panel-$index",
                    "tabindex" to if (index == selectedIndex) "0" else "-1",
                    "data-tab-index" to index.toString(),
                )
            val tag =
                if (route.isNotEmpty()) {
                    tabAttrs["href"] = ctx.hrefForRoute(route)
                    "a"
                } else {
                    tabAttrs["type"] = "button"
                    "button"
                }
            writer.open(tag, tabAttrs)
            if (icon.isNotEmpty()) writer.raw(HtmlIcons.svg(icon, 20.0))
            writer.line(HtmlEscaping.text(label))
            writer.close(tag)
        }
        writer.close("div")
        node.children.forEachIndexed { index, child ->
            val panelAttrs =
                htmlAttrs(
                    "class" to "mt-tabpanel",
                    "role" to "tabpanel",
                    "id" to "$baseId-panel-$index",
                    "aria-labelledby" to "$baseId-tab-$index",
                    "tabindex" to "0",
                )
            if (index != selectedIndex) panelAttrs["hidden"] = null
            writer.open("section", panelAttrs)
            if (child.children.isEmpty()) {
                val text = HtmlValues.string(child, "content")
                if (text.isNotEmpty()) writer.element("p", htmlAttrs("class" to "mt-text"), text)
            } else {
                HtmlNodeRenderer.renderChildren(child, ctx, writer)
            }
            writer.close("section")
        }
        writer.close("div")
        ctx.loss(HtmlLosses.TABS_ROUTING)
    }

    /**
     * Native dialog with an optional trigger button. Title, content and
     * action slots map onto the dialog layout; the generated script wires
     * showModal, close on backdrop click and focus return.
     */
    public fun renderDialog(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val dialogId = ctx.uniqueId(node.id.value + "-dialog")
        val triggerLabel = HtmlValues.string(node, "triggerLabel")
        val triggerAction = HtmlValues.string(node, "triggerAction")
        if (triggerLabel.isNotEmpty()) {
            val triggerAttrs =
                htmlAttrs(
                    "class" to "mt-button mt-dialog__trigger",
                    "type" to "button",
                    "data-dialog-open" to dialogId,
                    "aria-haspopup" to "dialog",
                )
            if (triggerAction.isNotEmpty()) triggerAttrs["data-action"] = triggerAction
            writer.element("button", triggerAttrs, triggerLabel)
        }
        val attrs = HtmlLayout.commonAttrs(node, ctx, includeId = false)
        attrs["id"] = dialogId
        val title = HtmlValues.firstString(node, "title", "label")
        if (title.isNotEmpty()) attrs["aria-labelledby"] = dialogId + "-title"
        if (HtmlValues.bool(node, "open")) attrs["open"] = null
        writer.open("dialog", attrs)
        writer.open("div", htmlAttrs("class" to "mt-dialog__content"))
        if (title.isNotEmpty()) {
            writer.element(
                "h2",
                htmlAttrs("class" to "mt-dialog__title", "id" to dialogId + "-title"),
                title,
            )
        }
        val text = HtmlValues.string(node, "text")
        if (text.isNotEmpty()) writer.element("p", htmlAttrs("class" to "mt-text"), text)
        val actionChildren = node.children.filter { it.slot == "actions" || it.kind == "Button" }
        val contentChildren = node.children.filter { it !in actionChildren }
        for (child in contentChildren) HtmlNodeRenderer.render(child, ctx, writer)
        writer.open("div", htmlAttrs("class" to "mt-dialog__actions"))
        for (child in actionChildren) HtmlNodeRenderer.render(child, ctx, writer)
        val closeAttrs =
            htmlAttrs(
                "class" to "mt-button mt-button--text",
                "type" to "button",
                "data-dialog-close" to dialogId,
            )
        writer.element(
            "button",
            closeAttrs,
            HtmlValues.string(node, "closeLabel", "Close"),
        )
        writer.close("div")
        writer.close("div")
        writer.close("dialog")
        ctx.loss(HtmlLosses.DIALOG_FALLBACK)
    }

    /**
     * Page scaffold: top bar slot as header, content slot as main, bottom
     * bar slot as footer navigation and fab slot floating. Unslotted
     * children fall into the content region in order.
     */
    public fun renderScaffold(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        writer.open("div", attrs)
        val topBar = node.children.filter { it.slot == "topBar" || it.kind == "TopBar" }
        val bottomBar = node.children.filter { it.slot == "bottomBar" || it.kind == "BottomBar" }
        val fab = node.children.filter { it.slot == "fab" || it.kind == "Fab" }
        val drawer = node.children.filter { it.slot == "drawer" || it.slot == "navigation" }
        val content =
            node.children.filter {
                it !in topBar && it !in bottomBar && it !in fab && it !in drawer
            }
        for (child in topBar) HtmlNodeRenderer.render(child, ctx, writer)
        for (child in drawer) {
            writer.open("nav", htmlAttrs("class" to "mt-scaffold__drawer", "aria-label" to "Navigation"))
            HtmlNodeRenderer.render(child, ctx, writer)
            writer.close("nav")
        }
        val mainAttrs = htmlAttrs("class" to "mt-scaffold__content", "id" to "main")
        writer.open("main", mainAttrs)
        for (child in content) HtmlNodeRenderer.render(child, ctx, writer)
        writer.close("main")
        for (child in bottomBar) HtmlNodeRenderer.render(child, ctx, writer)
        for (child in fab) HtmlNodeRenderer.render(child, ctx, writer)
        writer.close("div")
        ctx.loss(HtmlLosses.SAFE_AREA)
    }
}
