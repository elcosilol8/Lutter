package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Collections and structural kinds: List and ListItem as ul or ol with
 * rich rows, Grid as a CSS grid with responsive columns, Conditional as a
 * data-condition wrapper the script evaluates, Repeat expanded for literal
 * items or templated for bound items, and ComponentInstance expanded
 * inline with parameter substitution.
 */
public object HtmlCollectionRenderer {
    /** Dispatches collection kinds. */
    public fun render(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        when (node.kind) {
            "List" -> renderList(node, ctx, writer)
            "ListItem" -> renderListItem(node, ctx, writer)
            "Grid" -> renderGrid(node, ctx, writer)
            "Conditional" -> renderConditional(node, ctx, writer)
            "Repeat" -> renderRepeat(node, ctx, writer)
            "ComponentInstance" -> renderComponentInstance(node, ctx, writer)
            else -> HtmlNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** Unordered or ordered list; non-item children are wrapped in li. */
    public fun renderList(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val ordered = HtmlValues.bool(node, "ordered")
        val tag = if (ordered) "ol" else "ul"
        val extra = if (HtmlValues.bool(node, "divided", true)) listOf("mt-list--divided") else emptyList()
        val attrs = HtmlLayout.commonAttrs(node, ctx, extra)
        HtmlA11y.labelFor(node)?.let { attrs["aria-label"] = it }
        writer.open(tag, attrs)
        if (node.children.isEmpty()) {
            renderEmptyState(node, writer)
        }
        for (child in node.children) {
            if (child.kind == "ListItem") {
                HtmlNodeRenderer.render(child, ctx, writer)
            } else if (child.kind in setOf("Divider", "Spacer")) {
                writer.open("li", htmlAttrs("class" to "mt-list__separator", "aria-hidden" to "true"))
                HtmlNodeRenderer.render(child, ctx, writer)
                writer.close("li")
            } else {
                writer.open("li", htmlAttrs("class" to "mt-list__row"))
                HtmlNodeRenderer.render(child, ctx, writer)
                writer.close("li")
            }
        }
        writer.close(tag)
        ctx.loss(HtmlLosses.SCROLL_PHYSICS)
    }

    /**
     * Rich list row: leading slot, headline and supporting text, trailing
     * slot. Rows with a route or action become links or buttons inside the
     * li so list semantics survive.
     */
    public fun renderListItem(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val route = HtmlValues.string(node, "route")
        val action = HtmlValues.string(node, "onClick")
        val interactive = route.isNotEmpty() || action.isNotEmpty()
        writer.open("li", htmlAttrs("class" to "mt-list__entry"))
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val tag =
            when {
                route.isNotEmpty() -> {
                    attrs["href"] = ctx.hrefForRoute(route)
                    if (ctx.screen != null &&
                        HtmlRenderContext.normaliseRoute(route) ==
                        HtmlRenderContext.normaliseRoute(ctx.screen?.route ?: "")
                    ) {
                        attrs["aria-current"] = "page"
                    }
                    "a"
                }

                action.isNotEmpty() -> {
                    attrs["type"] = "button"
                    if (!HtmlValues.bool(node, "enabled", true)) attrs["disabled"] = null
                    "button"
                }

                else -> {
                    "div"
                }
            }
        if (HtmlValues.bool(node, "selected")) attrs["aria-selected"] = "true"
        writer.open(tag, attrs)
        val leading = node.children.filter { it.slot == "leading" || it.kind in setOf("Avatar", "Icon", "Image") }
        val trailing = node.children.filter { it.slot == "trailing" || it.kind in setOf("Badge", "Switch", "Checkbox") }
        val middle = node.children.filter { it !in leading && it !in trailing }
        for (child in leading) HtmlNodeRenderer.render(child, ctx, writer)
        val headline = HtmlValues.firstString(node, "text", "label", "title")
        val supporting = HtmlValues.firstString(node, "supportingText", "subtitle", "description")
        if (headline.isNotEmpty() || supporting.isNotEmpty() || middle.isNotEmpty()) {
            writer.open("span", htmlAttrs("class" to "mt-list-item__text"))
            if (headline.isNotEmpty() && middle.none { it.kind == "Text" }) {
                val binding = HtmlValues.binding(node, "text")
                if (binding != null) {
                    writer.element("span", htmlAttrs("data-bind" to binding), headline)
                } else {
                    writer.element("span", htmlAttrs("class" to "mt-list-item__headline"), headline)
                }
            }
            if (supporting.isNotEmpty()) {
                writer.element("span", htmlAttrs("class" to "mt-list-item__supporting"), supporting)
            }
            for (child in middle) HtmlNodeRenderer.render(child, ctx, writer)
            writer.close("span")
        }
        if (trailing.isNotEmpty() || HtmlValues.string(node, "trailingText").isNotEmpty()) {
            writer.open("span", htmlAttrs("class" to "mt-list-item__trailing"))
            val trailingText = HtmlValues.string(node, "trailingText")
            if (trailingText.isNotEmpty()) writer.line(HtmlEscaping.text(trailingText))
            for (child in trailing) HtmlNodeRenderer.render(child, ctx, writer)
            if (interactive && route.isNotEmpty() && trailing.isEmpty()) {
                writer.raw(HtmlIcons.svg("chevron-right", 20.0))
            }
            writer.close("span")
        }
        writer.close(tag)
        writer.close("li")
    }

    /** CSS grid with explicit or auto-fill columns and responsive collapse. */
    public fun renderGrid(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val attrs = HtmlLayout.commonAttrs(node, ctx, listOf("mt-container"))
        val style = attrs["style"]
        val columns = HtmlLayout.gridTemplateColumns(node)
        val gap = HtmlValues.lengthCss(node.prop("gap")) ?: "var(--spacing-md)"
        attrs["style"] =
            listOfNotNull(
                style,
                "grid-template-columns: $columns",
                "gap: $gap",
            ).joinToString("; ")
        HtmlA11y.labelFor(node)?.let {
            attrs["role"] = "region"
            attrs["aria-label"] = it
        }
        writer.open("div", attrs)
        if (node.children.isEmpty()) renderEmptyState(node, writer)
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close("div")
    }

    /**
     * Conditional block. A literal false condition renders hidden, a
     * binding renders with data-condition for the script, and an else slot
     * renders as the inverse branch.
     */
    public fun renderConditional(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val binding = HtmlValues.binding(node, "condition")
        val literal = node.prop("condition")
        val visibleProp = node.prop("visible")
        val initiallyVisible =
            when {
                literal is MtValue.Bool -> literal.value
                visibleProp is MtValue.Bool -> visibleProp.value
                else -> true
            }
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        if (binding != null) {
            attrs["data-condition"] = binding
            ctx.loss(HtmlLosses.CONDITIONAL_CLIENT)
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        if (!initiallyVisible) attrs["hidden"] = null
        val thenChildren = node.children.filter { it.slot != "else" }
        val elseChildren = node.children.filter { it.slot == "else" }
        writer.open("div", attrs)
        for (child in thenChildren) HtmlNodeRenderer.render(child, ctx, writer)
        writer.close("div")
        if (elseChildren.isNotEmpty()) {
            val elseAttrs =
                htmlAttrs(
                    "class" to "mt-conditional mt-conditional--else",
                    "data-kind" to "Conditional",
                )
            if (binding != null) elseAttrs["data-condition-inverse"] = binding
            if (initiallyVisible) elseAttrs["hidden"] = null
            writer.open("div", elseAttrs)
            for (child in elseChildren) HtmlNodeRenderer.render(child, ctx, writer)
            writer.close("div")
        }
    }

    /**
     * Repeat block. Literal item lists expand at generation time with the
     * item variable substituted; bound items render one template row plus
     * data-repeat metadata for the script to clone.
     */
    public fun renderRepeat(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val itemVar = HtmlValues.string(node, "itemVar", "item").ifEmpty { "item" }
        val literalItems = (node.prop("items") as? MtValue.ListValue)?.items
        val binding = HtmlValues.binding(node, "items")
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        if (binding != null) {
            attrs["data-repeat"] = binding
            attrs["data-repeat-var"] = itemVar
            ctx.loss(HtmlLosses.REPEAT_CLIENT)
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        writer.open("div", attrs)
        when {
            literalItems != null -> {
                val previous = ctx.substitutions
                literalItems.forEachIndexed { index, item ->
                    ctx.substitutions = previous +
                        mapOf(
                            itemVar to item,
                            "$itemVar.index" to MtValue.Number(index.toDouble()),
                        )
                    ctx.itemVariables += itemVar
                    HtmlNodeRenderer.renderChildren(node, ctx, writer)
                    ctx.itemVariables.removeAt(ctx.itemVariables.lastIndex)
                }
                ctx.substitutions = previous
                if (literalItems.isEmpty()) renderEmptyState(node, writer)
            }

            binding != null -> {
                val templateAttrs = htmlAttrs("data-repeat-template" to binding)
                writer.open("template", templateAttrs)
                ctx.itemVariables += itemVar
                HtmlNodeRenderer.renderChildren(node, ctx, writer)
                ctx.itemVariables.removeAt(ctx.itemVariables.lastIndex)
                writer.close("template")
                HtmlNodeRenderer.renderChildren(node, ctx, writer)
            }

            else -> {
                HtmlNodeRenderer.renderChildren(node, ctx, writer)
            }
        }
        writer.close("div")
    }

    /**
     * Component instance expanded inline. Instance props become parameter
     * substitutions, defaults fill the rest, recursion is capped, and slot
     * children replace a slot placeholder child in the component root.
     */
    public fun renderComponentInstance(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val component = ctx.componentFor(node)
        if (component == null) {
            ctx.diagnostic(
                "html.component-unknown",
                "error",
                "ComponentInstance references an unknown component; placeholder rendered.",
                node.id,
            )
            val attrs = HtmlLayout.commonAttrs(node, ctx, listOf("mt-unknown"))
            writer.element("div", attrs, "Unknown component")
            return
        }
        if (ctx.componentDepth >= HtmlRenderContext.MAX_COMPONENT_DEPTH) {
            ctx.diagnostic(
                "html.component-cycle",
                "error",
                "Component '${component.name}' expands recursively; expansion stopped.",
                node.id,
            )
            val attrs = HtmlLayout.commonAttrs(node, ctx, listOf("mt-unknown"))
            writer.element("div", attrs, component.name)
            return
        }
        ctx.loss(HtmlLosses.COMPONENT_INLINED)
        val substitutions = LinkedHashMap<String, MtValue>()
        for (param in component.params) {
            val supplied = node.prop(param.name)
            val defaultValue = param.default
            when {
                supplied != null -> {
                    substitutions[param.name] = supplied
                }

                defaultValue != null -> {
                    substitutions[param.name] = defaultValue
                }

                param.required -> {
                    ctx.diagnostic(
                        "html.component-missing-param",
                        "error",
                        "Component '${component.name}' requires param '${param.name}'.",
                        node.id,
                    )
                }
            }
        }
        for (prop in node.props) {
            if (prop.name !in setOf("component", "name", "ref")) substitutions[prop.name] = prop.value
        }
        val previousSubstitutions = ctx.substitutions
        val previousDepth = ctx.componentDepth
        ctx.substitutions = previousSubstitutions + substitutions
        ctx.componentDepth = previousDepth + 1
        val root = injectSlotChildren(component.root, node.children)
        HtmlNodeRenderer.render(root, ctx, writer)
        ctx.substitutions = previousSubstitutions
        ctx.componentDepth = previousDepth
    }

    /**
     * Replaces a child whose slot is content or whose kind is Slot with the
     * instance children; appends them when no placeholder exists.
     */
    public fun injectSlotChildren(
        root: MtNode,
        slotChildren: List<MtNode>,
    ): MtNode {
        if (slotChildren.isEmpty()) return root
        var replaced = false

        fun visit(node: MtNode): MtNode {
            if (node.slot == "content" || node.kind == "Slot") {
                replaced = true
                return node.copy(kind = "Column", children = slotChildren, slot = null)
            }
            return node.copy(children = node.children.map(::visit))
        }
        val result = visit(root)
        return if (replaced) result else result.copy(children = result.children + slotChildren)
    }

    /** Empty-state block for collections without children. */
    public fun renderEmptyState(
        node: MtNode,
        writer: HtmlWriter,
    ) {
        val message =
            HtmlValues
                .firstString(node, "emptyText", "emptyLabel")
                .ifEmpty { "Nothing here yet" }
        writer.open("div", htmlAttrs("class" to "mt-empty-state"))
        writer.raw(HtmlIcons.svg("inbox".takeIf { HtmlIcons.has(it) } ?: "list", 32.0))
        writer.element("p", htmlAttrs("class" to "mt-text"), message)
        writer.close("div")
    }

    /** Props of an instance that map onto component parameters. */
    public fun instanceParams(node: MtNode): List<MtProp> =
        node.props.filter { it.name !in setOf("component", "name", "ref") }
}
