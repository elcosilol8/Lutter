package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Layout containers: Column as VStack, Row as HStack, Box as ZStack, Card
 * as a padded rounded surface or GroupBox, Scroll as ScrollView with a
 * lazy stack, Spacer and Divider as their native views.
 */
public object SwiftContainerRenderer {
    /** Dispatches container kinds. */
    public fun render(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        when (node.kind) {
            "Column" -> renderColumn(node, ctx, writer)
            "Row" -> renderRow(node, ctx, writer)
            "Box" -> renderBox(node, ctx, writer)
            "Card" -> renderCard(node, ctx, writer)
            "Scroll" -> renderScroll(node, ctx, writer)
            "Spacer" -> renderSpacer(node, ctx, writer)
            "Divider" -> renderDivider(node, ctx, writer)
            else -> SwiftNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** VStack with alignment and spacing from props. */
    public fun renderColumn(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val args = mutableListOf<String>()
        SwiftValues
            .horizontalAlignmentExpr(SwiftValues.string(node, "alignment"))
            ?.let { args += "alignment: $it" }
        SwiftLayout.spacingArg(node)?.let { args += it }
        val header = "VStack(" + args.joinToString(", ") + ")"
        if (node.children.isEmpty()) {
            writer.line("VStack { EmptyView() }")
        } else {
            writer.block(header) {
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
        }
        SwiftLayout.writeModifiers(node, ctx, writer)
    }

    /** HStack, or a wrapping layout when the wrap prop is set. */
    public fun renderRow(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        if (SwiftValues.bool(node, "wrap")) {
            writer.block("FlowLayout(spacing: " + (SwiftValues.lengthExpr(node.prop("gap")) ?: "8") + ")") {
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
            SwiftLayout.writeModifiers(node, ctx, writer)
            return
        }
        val args = mutableListOf<String>()
        SwiftValues
            .verticalAlignmentExpr(SwiftValues.string(node, "alignment"))
            ?.let { args += "alignment: $it" }
        SwiftLayout.spacingArg(node)?.let { args += it }
        val header = "HStack(" + args.joinToString(", ") + ")"
        if (node.children.isEmpty()) {
            writer.line("HStack { EmptyView() }")
        } else {
            writer.block(header) {
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
        }
        SwiftLayout.writeModifiers(node, ctx, writer)
    }

    /** ZStack with badge-slot children overlaid at the top trailing corner. */
    public fun renderBox(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val alignment = SwiftValues.alignmentExpr(SwiftValues.string(node, "alignment"))
        val header = if (alignment != null) "ZStack(alignment: $alignment)" else "ZStack"
        val badgeChildren = node.children.filter { it.slot == "badge" }
        val normalChildren = node.children.filter { it.slot != "badge" }
        if (normalChildren.isEmpty()) {
            writer.line("ZStack { EmptyView() }")
        } else {
            writer.block(header) {
                for (child in normalChildren) SwiftNodeRenderer.render(child, ctx, writer)
            }
        }
        SwiftLayout.writeModifiers(node, ctx, writer)
        for (badge in badgeChildren) {
            writer.block("overlay(alignment: .topTrailing)") {
                SwiftNodeRenderer.render(badge, ctx, writer)
            }
            ctx.loss(SwiftLosses.BADGE_ANCHOR)
        }
    }

    /**
     * Card surface: GroupBox when labelled, otherwise a VStack with padding,
     * themed background, corner radius and optional shadow. Actionable
     * cards wrap in a Button with plain style.
     */
    public fun renderCard(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val label = SwiftValues.string(node, "label")
        val action = SwiftLayout.actionClosure(node, ctx)
        val routeCase = SwiftLayout.routeCaseExpr(node, ctx)
        val renderBody: () -> Unit = {
            if (label.isNotEmpty()) {
                writer.block("GroupBox(label: Text(" + SwiftNames.stringLiteral(label) + "))") {
                    if (node.children.isEmpty()) {
                        writer.line("EmptyView()")
                    } else {
                        SwiftNodeRenderer.renderChildren(node, ctx, writer)
                    }
                }
                SwiftLayout.writeModifiers(node, ctx, writer)
            } else {
                val spacing = SwiftLayout.spacingArg(node)
                val header =
                    if (spacing != null) {
                        "VStack(alignment: .leading, $spacing)"
                    } else {
                        "VStack(alignment: .leading)"
                    }
                writer.block(header) {
                    if (node.children.isEmpty()) {
                        writer.line("EmptyView()")
                    } else {
                        SwiftNodeRenderer.renderChildren(node, ctx, writer)
                    }
                }
                val modifiers = mutableListOf<String>()
                if (!SwiftValues.has(node, "padding")) modifiers += "padding(Theme.spacingMd)"
                SwiftLayout.modifiers(node, ctx).forEach { modifiers += it }
                if (!SwiftValues.has(node, "background")) {
                    val radius = SwiftValues.lengthExpr(node.prop("cornerRadius")) ?: "Theme.radiusLarge"
                    modifiers += "background(theme.surface, in: RoundedRectangle(cornerRadius: $radius))"
                    modifiers +=
                        "overlay(RoundedRectangle(cornerRadius: $radius).stroke(theme.outlineVariant, lineWidth: 1))"
                }
                writer.modifiers(modifiers)
            }
        }
        when {
            routeCase != null && SwiftLayout.hasRoute(node, ctx) -> {
                writer.block("NavigationLink(value: $routeCase)") {
                    renderBody()
                }
                writer.line(".buttonStyle(.plain)")
            }

            action.isNotEmpty() -> {
                writer.block("Button") {
                    writer.line(action)
                }
                writer.block("label:") {
                    renderBody()
                }
                writer.line(".buttonStyle(.plain)")
            }

            else -> {
                renderBody()
            }
        }
    }

    /** ScrollView with a lazy stack along the scroll axis. */
    public fun renderScroll(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val horizontal =
            SwiftValues.string(node, "orientation", "vertical").lowercase() in
                setOf("horizontal", "row")
        val axis = if (horizontal) ".horizontal" else ".vertical"
        val showsIndicators = SwiftValues.bool(node, "showsIndicators", true)
        val header = "ScrollView($axis, showsIndicators: $showsIndicators)"
        writer.block(header) {
            val stack = if (horizontal) "LazyHStack" else "LazyVStack"
            val args = mutableListOf<String>()
            if (!horizontal) {
                SwiftValues
                    .horizontalAlignmentExpr(SwiftValues.string(node, "alignment"))
                    ?.let { args += "alignment: $it" }
            }
            SwiftLayout.spacingArg(node)?.let { args += it }
            val stackHeader = stack + "(" + args.joinToString(", ") + ")"
            writer.block(stackHeader) {
                if (node.children.isEmpty()) {
                    writer.line("EmptyView()")
                } else {
                    SwiftNodeRenderer.renderChildren(node, ctx, writer)
                }
            }
            if (SwiftValues.has(node, "padding")) {
                SwiftLayout.paddingModifier(node)?.let { writer.line(".$it") }
            }
        }
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("padding(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.SCROLL_INDICATORS)
    }

    /** Spacer with optional minimum length or fixed size. */
    public fun renderSpacer(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val size = SwiftValues.lengthExpr(node.prop("size"))
        val width = SwiftValues.lengthExpr(node.prop("width"))
        val height = SwiftValues.lengthExpr(node.prop("height"))
        when {
            width != null || height != null || size != null -> {
                writer.line("Spacer()")
                val frameArgs = mutableListOf<String>()
                (width ?: size)?.let { frameArgs += "width: $it" }
                (height ?: size)?.let { frameArgs += "height: $it" }
                writer.line(".frame(" + frameArgs.joinToString(", ") + ")")
            }

            else -> {
                val minLength = SwiftValues.lengthExpr(node.prop("minLength"))
                if (minLength != null) {
                    writer.line("Spacer(minLength: $minLength)")
                } else {
                    writer.line("Spacer()")
                }
            }
        }
        writer.line(".accessibilityHidden(true)")
    }

    /** Divider, vertical inside rows through a fixed-width frame. */
    public fun renderDivider(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        writer.line("Divider()")
        val color = SwiftValues.colorExpr(node.prop("color"))
        if (color != null) writer.line(".overlay($color)")
        if (SwiftValues.string(node, "orientation") == "vertical") {
            writer.line(".frame(width: 1)")
        }
        val indent = SwiftValues.lengthExpr(node.prop("indent"))
        if (indent != null) writer.line(".padding(.leading, $indent)")
        writer.line(".accessibilityHidden(true)")
    }
}
