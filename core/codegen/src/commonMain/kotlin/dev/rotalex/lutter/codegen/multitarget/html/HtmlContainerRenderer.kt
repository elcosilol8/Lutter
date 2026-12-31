package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Layout containers: Column and Row become flex containers, Box becomes a
 * single-cell grid so children stack, Card becomes an article or section,
 * Scroll becomes an overflow region, and Spacer and Divider map to sized
 * divs and hr elements.
 */
public object HtmlContainerRenderer {
    /** Dispatches container kinds. */
    public fun render(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        when (node.kind) {
            "Column" -> renderColumn(node, ctx, writer)
            "Row" -> renderRow(node, ctx, writer)
            "Box" -> renderBox(node, ctx, writer)
            "Card" -> renderCard(node, ctx, writer)
            "Scroll" -> renderScroll(node, ctx, writer)
            "Spacer" -> renderSpacer(node, ctx, writer)
            "Divider" -> renderDivider(node, ctx, writer)
            else -> HtmlNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** Vertical flex stack; a labelled column becomes a section. */
    public fun renderColumn(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val tag = if (HtmlA11y.labelFor(node) != null) "section" else "div"
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        HtmlA11y.labelFor(node)?.let { attrs["aria-label"] = it }
        writer.open(tag, attrs)
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close(tag)
    }

    /** Horizontal flex stack with optional wrapping from the wrap prop. */
    public fun renderRow(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val tag = if (HtmlA11y.labelFor(node) != null) "section" else "div"
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        HtmlA11y.labelFor(node)?.let { attrs["aria-label"] = it }
        writer.open(tag, attrs)
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close(tag)
    }

    /**
     * Stacking box. Children share one grid cell; a child with a badge slot
     * is positioned at the top end corner, matching anchored badge layout.
     */
    public fun renderBox(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        writer.open("div", attrs)
        for (child in node.children) {
            if (child.slot == "badge") {
                val badgeAttrs =
                    htmlAttrs(
                        "class" to "mt-box__badge",
                        "style" to "position: absolute; top: -4px; inset-inline-end: -4px; z-index: 2",
                    )
                writer.open("span", badgeAttrs)
                HtmlNodeRenderer.render(child, ctx, writer)
                writer.close("span")
                ctx.loss(HtmlLosses.BADGE_POSITION)
            } else {
                HtmlNodeRenderer.render(child, ctx, writer)
            }
        }
        writer.close("div")
    }

    /**
     * Card as article, or as a link or button when it carries a route or
     * click action so the whole surface is activatable and focusable.
     */
    public fun renderCard(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val route = HtmlValues.string(node, "route")
        val action = HtmlValues.string(node, "onClick")
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val tag =
            when {
                route.isNotEmpty() -> {
                    attrs["href"] = ctx.hrefForRoute(route)
                    "a"
                }

                action.isNotEmpty() -> {
                    attrs["type"] = "button"
                    if (!HtmlValues.bool(node, "enabled", true)) attrs["disabled"] = null
                    "button"
                }

                HtmlValues.string(node, "label").isNotEmpty() -> {
                    "article"
                }

                else -> {
                    "section"
                }
            }
        val label = HtmlValues.string(node, "label")
        if (label.isNotEmpty() && tag in setOf("article", "section")) attrs["aria-label"] = label
        writer.open(tag, attrs)
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close(tag)
    }

    /**
     * Scroll region with an inner flex track. A labelled scroll area is
     * focusable so keyboard users can scroll it, per WCAG guidance.
     */
    public fun renderScroll(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val horizontal = HtmlLayout.scrollDirection(node) == "row"
        if (horizontal) {
            val existing = attrs["class"] ?: ""
            attrs["class"] = "$existing mt-scroll--horizontal".trim()
        }
        val (overflowProp, overflowValue) = HtmlLayout.scrollOverflow(node)
        val style = attrs["style"]
        attrs["style"] = listOfNotNull(style, "$overflowProp: $overflowValue").joinToString("; ")
        val label = HtmlA11y.labelFor(node)
        if (label != null) {
            attrs["role"] = "region"
            attrs["aria-label"] = label
            attrs["tabindex"] = "0"
        }
        ctx.loss(HtmlLosses.SCROLL_PHYSICS)
        writer.open("div", attrs)
        val innerAttrs = htmlAttrs("class" to "mt-scroll__inner")
        val gap = HtmlValues.lengthCss(node.prop("gap"))
        if (gap != null) innerAttrs["style"] = "gap: $gap"
        writer.open("div", innerAttrs)
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close("div")
        writer.close("div")
    }

    /** Flexible or fixed spacer, hidden from assistive technology. */
    public fun renderSpacer(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        attrs["aria-hidden"] = "true"
        val weight = HtmlValues.number(node, "weight")
        val width = HtmlValues.lengthCss(node.prop("width"))
        val height = HtmlValues.lengthCss(node.prop("height"))
        val size = HtmlValues.lengthCss(node.prop("size"))
        val declarations = mutableListOf<String>()
        when {
            weight != null && weight > 0.0 -> declarations += "flex: ${HtmlValues.formatNumber(weight)} 1 0"
            width == null && height == null && size == null -> declarations += "flex: 1 1 auto"
        }
        width?.let { declarations += "width: $it" }
        height?.let { declarations += "height: $it" }
        if (size != null && width == null && height == null) {
            declarations += "width: $size"
            declarations += "height: $size"
        }
        val existing = attrs["style"]
        attrs["style"] =
            listOfNotNull(existing, declarations.joinToString("; ").ifEmpty { null })
                .joinToString("; ")
        writer.element("div", attrs, "")
    }

    /** Horizontal rule, or a vertical separator inside a row. */
    public fun renderDivider(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val vertical = HtmlValues.string(node, "orientation") == "vertical"
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        if (vertical) {
            attrs["class"] = ((attrs["class"] ?: "") + " mt-divider--vertical").trim()
            attrs["role"] = "separator"
            attrs["aria-orientation"] = "vertical"
            writer.element("div", attrs, "")
        } else {
            val indent = HtmlValues.lengthCss(node.prop("indent"))
            if (indent != null) {
                val style = attrs["style"]
                attrs["style"] = listOfNotNull(style, "margin-inline-start: $indent").joinToString("; ")
            }
            writer.voidElement("hr", attrs)
        }
    }
}
