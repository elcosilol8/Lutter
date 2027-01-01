package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Navigation and chrome kinds: TopBar as a toolbar title and actions,
 * BottomBar as a tab bar or bottom toolbar, Tabs as TabView with selection
 * state and badges, Dialog as a sheet presentation, and Scaffold assembling
 * slots with safe-area insets and a floating action overlay.
 */
public object SwiftNavigationRenderer {
    /** Dispatches navigation kinds. */
    public fun render(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        when (node.kind) {
            "TopBar" -> renderTopBar(node, ctx, writer)
            "BottomBar" -> renderBottomBar(node, ctx, writer)
            "Tabs" -> renderTabs(node, ctx, writer)
            "Dialog" -> renderDialog(node, ctx, writer)
            "Scaffold" -> renderScaffold(node, ctx, writer)
            else -> SwiftNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /**
     * Top bar as an HStack title row. Inside a Scaffold the title also
     * becomes the navigation title through the scaffold renderer.
     */
    public fun renderTopBar(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val title = SwiftValues.firstString(node, "title", "text", "label")
        val navIcon = SwiftValues.string(node, "navigationIcon")
        val backRoute = SwiftValues.string(node, "backRoute")
        writer.block("HStack(spacing: Theme.spacingMd)") {
            if (navIcon.isNotEmpty() || backRoute.isNotEmpty() || SwiftValues.bool(node, "showBack")) {
                writer.block("Button") {
                    if (ctx.usesModel) {
                        writer.line("model.navigateBack()")
                    } else {
                        writer.line("if !path.isEmpty { path.removeLast() }")
                    }
                }
                writer.block("label:") {
                    val symbol = SwiftSymbols.symbolOrFallback(navIcon.ifEmpty { "arrow-left" })
                    writer.line("Image(systemName: " + SwiftNames.stringLiteral(symbol) + ")")
                }
                writer.line(
                    ".accessibilityLabel(" +
                        SwiftNames.stringLiteral(SwiftValues.string(node, "navigationLabel", "Back")) + ")",
                )
            }
            if (title.isNotEmpty() && node.children.none { it.slot == "title" }) {
                writer.line("Text(" + SwiftNames.stringLiteral(title) + ")")
                writer.line(".font(.title3.weight(.semibold))")
                writer.line(".lineLimit(1)")
            }
            SwiftNodeRenderer.renderChildren(node, ctx, writer)
            writer.line("Spacer()")
        }
        writer.line(".padding(.horizontal, Theme.spacingMd)")
        writer.line(".frame(minHeight: Theme.topBarHeight)")
        writer.line(".background(theme.surface)")
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("background(") && !it.startsWith("padding(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.SAFE_AREA)
    }

    /**
     * Bottom bar as a row of destination buttons with selection indicator,
     * used standalone; Scaffold places it in a bottom safe-area inset.
     */
    public fun renderBottomBar(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        writer.block("HStack(spacing: 0)") {
            if (node.children.isEmpty()) {
                for (screen in ctx.document.screens) {
                    val routeCase = SwiftNames.routeCase(screen.route, screen.name)
                    val selected = ctx.screen?.id == screen.id
                    writer.block("Button") {
                        if (ctx.usesModel) {
                            writer.line("model.navigate(to: .$routeCase)")
                        } else {
                            writer.line("path.append(.$routeCase)")
                        }
                    }
                    writer.block("label:") {
                        renderBottomBarLabel("home", screen.name, selected, writer)
                    }
                    writer.line(".frame(maxWidth: .infinity)")
                }
            }
            for (child in node.children) {
                renderBottomBarItem(child, ctx, writer)
            }
        }
        writer.line(".padding(.vertical, Theme.spacingSm)")
        writer.line(".background(theme.surface)")
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("background(") && !it.startsWith("padding(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.SAFE_AREA)
    }

    /** One bottom bar destination. */
    public fun renderBottomBarItem(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val label = SwiftValues.firstString(node, "label", "text", "title")
        val icon = SwiftValues.string(node, "icon").ifEmpty { "home" }
        val routeCase = SwiftLayout.routeCaseExpr(node, ctx)
        val action = SwiftLayout.actionClosure(node, ctx)
        val selected =
            SwiftValues.bool(node, "selected") ||
                (
                    routeCase != null &&
                        ctx.screen != null &&
                        SwiftValues.string(node, "route").trim('/') == ctx.screen?.route?.trim('/')
                )
        writer.block("Button") {
            when {
                action.isNotEmpty() -> writer.line(action)
                routeCase != null && ctx.usesModel -> writer.line("model.navigate(to: $routeCase)")
                routeCase != null -> writer.line("path.append($routeCase)")
            }
        }
        writer.block("label:") {
            renderBottomBarLabel(icon, label, selected, writer)
            SwiftNodeRenderer.renderChildren(node, ctx, writer)
        }
        writer.line(".frame(maxWidth: .infinity)")
        if (selected) writer.line(".accessibilityAddTraits(.isSelected)")
    }

    /** Icon and label stack for a bottom bar destination. */
    public fun renderBottomBarLabel(
        icon: String,
        label: String,
        selected: Boolean,
        writer: SwiftWriter,
    ) {
        val symbol = SwiftSymbols.symbolOrFallback(icon)
        writer.block("VStack(spacing: 2)") {
            writer.line("Image(systemName: " + SwiftNames.stringLiteral(symbol) + ")")
            writer.line(".padding(.horizontal, 16)")
            writer.line(".padding(.vertical, 4)")
            if (selected) {
                writer.line(".background(theme.secondaryContainer, in: Capsule())")
            }
            if (label.isNotEmpty()) {
                writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                writer.line(".font(.caption2)")
            }
        }
        writer.line(
            ".foregroundStyle(" +
                if (selected) "theme.onSecondaryContainer" else "theme.onSurfaceVariant" + ")",
        )
    }

    /**
     * TabView with selection binding, tab items from label and icon, badge
     * counts and panel content from tab children.
     */
    public fun renderTabs(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val binding = SwiftState.controlBinding(node, ctx)
        writer.block("TabView(selection: $binding)") {
            node.children.forEachIndexed { index, child ->
                val label =
                    SwiftValues
                        .firstString(child, "label", "text", "title")
                        .ifEmpty { "Tab " + (index + 1) }
                val icon = SwiftValues.string(child, "icon").ifEmpty { "grid" }
                val symbol = SwiftSymbols.symbolOrFallback(icon)
                writer.block("NavigationStack") {
                    if (child.children.isEmpty()) {
                        val text = SwiftValues.string(child, "content")
                        if (text.isNotEmpty()) {
                            writer.line("Text(" + SwiftNames.stringLiteral(text) + ")")
                        } else {
                            writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                        }
                    } else {
                        writer.block("ScrollView") {
                            writer.block("VStack(alignment: .leading, spacing: Theme.spacingMd)") {
                                SwiftNodeRenderer.renderChildren(child, ctx, writer)
                            }
                            writer.line(".padding(Theme.spacingMd)")
                        }
                    }
                }
                writer.block("tabItem") {
                    writer.line(
                        "Label(" + SwiftNames.stringLiteral(label) +
                            ", systemImage: " + SwiftNames.stringLiteral(symbol) + ")",
                    )
                }
                writer.line(".tag($index)")
                val badge = SwiftValues.number(child, "badge")?.toInt()
                if (badge != null && badge > 0) {
                    writer.line(".badge($badge)")
                }
            }
        }
        val modifiers = SwiftLayout.modifiers(node, ctx)
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.TABS_BADGE)
    }

    /**
     * Dialog as a sheet over an empty anchor view, with an optional trigger
     * button. Title, content and actions compose inside the sheet with
     * presentation detents from props.
     */
    public fun renderDialog(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val field = SwiftState.fieldFor(node, ctx)
        val binding = ctx.bindingExpr(field)
        val valueExpr = ctx.valueExpr(field)
        val triggerLabel = SwiftValues.string(node, "triggerLabel")
        if (triggerLabel.isNotEmpty()) {
            writer.block("Button(" + SwiftNames.stringLiteral(triggerLabel) + ")") {
                writer.line("$valueExpr = true")
            }
            writer.line(".buttonStyle(.borderedProminent)")
        } else {
            writer.line("EmptyView()")
        }
        writer.block("sheet(isPresented: $binding)") {
            val title = SwiftValues.firstString(node, "title", "label")
            writer.block("NavigationStack") {
                writer.block("ScrollView") {
                    writer.block("VStack(alignment: .leading, spacing: Theme.spacingMd)") {
                        val text = SwiftValues.string(node, "text")
                        if (text.isNotEmpty()) {
                            writer.line("Text(" + SwiftNames.stringLiteral(text) + ")")
                        }
                        val actionChildren =
                            node.children.filter {
                                it.slot == "actions" || it.kind == "Button"
                            }
                        val contentChildren = node.children.filter { it !in actionChildren }
                        for (child in contentChildren) SwiftNodeRenderer.render(child, ctx, writer)
                        if (actionChildren.isNotEmpty()) {
                            writer.block("HStack") {
                                writer.line("Spacer()")
                                for (child in actionChildren) SwiftNodeRenderer.render(child, ctx, writer)
                            }
                        }
                    }
                    writer.line(".padding(Theme.spacingLg)")
                }
                if (title.isNotEmpty()) {
                    writer.line(".navigationTitle(" + SwiftNames.stringLiteral(title) + ")")
                    writer.line(".navigationBarTitleDisplayMode(.inline)")
                }
                writer.block("toolbar") {
                    writer.block("ToolbarItem(placement: .cancellationAction)") {
                        writer.block(
                            "Button(" +
                                SwiftNames.stringLiteral(
                                    SwiftValues.string(node, "closeLabel", "Close"),
                                ) + ")",
                        ) {
                            writer.line("$valueExpr = false")
                        }
                    }
                }
            }
            val detent = SwiftValues.string(node, "detent").lowercase()
            when (detent) {
                "medium" -> writer.line(".presentationDetents([.medium])")
                "large" -> writer.line(".presentationDetents([.large])")
                "mediumlarge", "both" -> writer.line(".presentationDetents([.medium, .large])")
            }
            if (SwiftValues.bool(node, "interactiveDismissDisabled")) {
                writer.line(".interactiveDismissDisabled(true)")
            }
        }
        ctx.loss(SwiftLosses.DIALOG_SHEET)
    }

    /**
     * Scaffold assembling slots: top bar content, scrollable or plain
     * content region, bottom bar in a safe-area inset and fab overlaid at
     * the bottom trailing corner.
     */
    public fun renderScaffold(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val topBar = node.children.filter { it.slot == "topBar" || it.kind == "TopBar" }
        val bottomBar = node.children.filter { it.slot == "bottomBar" || it.kind == "BottomBar" }
        val fab = node.children.filter { it.slot == "fab" || it.kind == "Fab" }
        val drawer = node.children.filter { it.slot == "drawer" || it.slot == "navigation" }
        val content =
            node.children.filter {
                it !in topBar && it !in bottomBar && it !in fab && it !in drawer
            }
        writer.block("VStack(spacing: 0)") {
            for (child in topBar) SwiftNodeRenderer.render(child, ctx, writer)
            for (child in drawer) SwiftNodeRenderer.render(child, ctx, writer)
            if (content.isEmpty()) {
                writer.line("Spacer()")
            } else if (content.size == 1) {
                SwiftNodeRenderer.render(content[0], ctx, writer)
            } else {
                writer.block("VStack(spacing: 0)") {
                    for (child in content) SwiftNodeRenderer.render(child, ctx, writer)
                }
            }
        }
        writer.line(".frame(maxWidth: .infinity, maxHeight: .infinity)")
        writer.line(".background(theme.background)")
        for (child in bottomBar) {
            writer.block("safeAreaInset(edge: .bottom)") {
                SwiftNodeRenderer.render(child, ctx, writer)
            }
        }
        for (child in fab) {
            writer.block("overlay(alignment: .bottomTrailing)") {
                SwiftNodeRenderer.render(child, ctx, writer)
                writer.line(".padding(Theme.spacingMd)")
            }
        }
        val title =
            topBar.firstOrNull()?.let {
                SwiftValues.firstString(it, "title", "text", "label")
            } ?: SwiftValues.string(node, "title")
        if (title.isNotEmpty()) {
            writer.line(".navigationTitle(" + SwiftNames.stringLiteral(title) + ")")
        }
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("background(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.SAFE_AREA)
    }
}
