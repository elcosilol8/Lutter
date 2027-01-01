package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the ListItem component. */
public object HcKindListItem {
    /** Static specification of the ListItem kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "ListItem",
            element = "li",
            role = "listitem",
            category = "collection",
            childrenMode = "flow",
            textProp = "text",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "oneLine",
                        classSuffix = "is-one-line",
                        css = "min-height:48px",
                    ),
                    HcVariantSpec(
                        value = "twoLine",
                        classSuffix = "is-two-line",
                        css = "min-height:64px",
                    ),
                    HcVariantSpec(
                        value = "threeLine",
                        classSuffix = "is-three-line",
                        css = "min-height:88px",
                    ),
                    HcVariantSpec(
                        value = "withAvatar",
                        classSuffix = "is-with-avatar",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "withCheckbox",
                        classSuffix = "is-with-checkbox",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "navigable",
                        classSuffix = "is-navigable",
                        css = "cursor:pointer",
                    ),
                ),
            lossMessages =
                listOf(
                    "ListItem trailing metadata layout is approximated in both targets.",
                    "ListItem swipe and long-press menus are declared lost on the web.",
                ),
            props =
                listOf(
                    "text",
                    "supportingText",
                    "overline",
                    "route",
                    "onClick",
                    "leadingIcon",
                    "trailingText",
                    "selected",
                    "enabled",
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
    public fun variantOf(node: MtNode): HcVariantSpec = spec.variants.first()

    /** Semantic element chosen for this node in context. */
    public fun element(
        node: MtNode,
        ctx: HcContext,
    ): String = "li"

    /** Class names for this node including variant and state. */
    public fun classes(
        node: MtNode,
        ctx: HcContext,
    ): List<String> {
        val prefix = ctx.options.classPrefix
        val variant = variantOf(node)
        val out = mutableListOf(HcNames.className(spec.kind, prefix))
        if (variant.classSuffix.isNotEmpty()) {
            out += HcNames.variantClass(spec.kind, variant.classSuffix, prefix)
        }
        out += HcCommon.stateClasses(node)
        return out.distinct()
    }

    /** HTML attributes derived from node props. */
    public fun attributes(
        node: MtNode,
        ctx: HcContext,
    ): List<HcAttr> {
        val out = mutableListOf<HcAttr>()
        out += HcCommon.attrs(node, ctx)
        val textValue = HcProps.text(node, "text")
        if (textValue.isNotBlank()) out += HcAttr("data-text", textValue)
        val supportingTextValue = HcProps.text(node, "supportingText")
        if (supportingTextValue.isNotBlank()) out += HcAttr("data-supporting-text", supportingTextValue)
        val overlineValue = HcProps.text(node, "overline")
        if (overlineValue.isNotBlank()) out += HcAttr("data-overline", overlineValue)
        val route = HcProps.text(node, "route")
        if (route.isNotBlank()) {
            if (element(node, ctx) == "a") {
                out += HcAttr("href", HcEscape.safeUrl(HcNames.pageFile(route, route)))
            } else {
                out += HcAttr("data-route", route)
            }
        }
        val onClickValue = HcProps.text(node, "onClick")
        if (onClickValue.isNotBlank()) out += HcAttr("data-action", onClickValue)
        val leadingIconValue = HcProps.text(node, "leadingIcon")
        if (leadingIconValue.isNotBlank()) out += HcAttr("data-leading-icon", leadingIconValue)
        val trailingTextValue = HcProps.text(node, "trailingText")
        if (trailingTextValue.isNotBlank()) out += HcAttr("data-trailing-text", trailingTextValue)
        if (HcProps.bool(node, "selected")) out += HcAttr("aria-pressed", "true")
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            if (element(node, ctx) in setOf("button", "input", "textarea", "select")) {
                out += HcAttr("disabled")
            }
        }
        if (HcProps.has(node, "padding")) {
            out += HcAttr("data-padding", HcValues.number(HcProps.num(node, "padding")))
        }
        if (HcProps.has(node, "margin")) {
            out += HcAttr("data-margin", HcValues.number(HcProps.num(node, "margin")))
        }
        if (HcProps.has(node, "width")) {
            out += HcAttr("data-width", HcValues.number(HcProps.num(node, "width")))
        }
        if (HcProps.has(node, "height")) {
            out += HcAttr("data-height", HcValues.number(HcProps.num(node, "height")))
        }
        if (HcProps.bool(node, "fillMaxWidth")) out += HcAttr("data-fill-max-width", "true")
        if (HcProps.bool(node, "fillMaxHeight")) out += HcAttr("data-fill-max-height", "true")
        HcProps.colorCss(node, "background")?.let { out += HcAttr("data-background", it) }
        if (HcProps.has(node, "cornerRadius")) {
            out += HcAttr("data-corner-radius", HcValues.number(HcProps.num(node, "cornerRadius")))
        }
        if (HcProps.bool(node, "visible")) out += HcAttr("data-visible", "true")
        val contentDescriptionValue = HcProps.text(node, "contentDescription")
        if (contentDescriptionValue.isNotBlank()) out += HcAttr("data-content-description", contentDescriptionValue)
        val testTagValue = HcProps.text(node, "testTag")
        if (testTagValue.isNotBlank()) out += HcAttr("data-test-tag", testTagValue)
        if (HcProps.has(node, "opacity")) {
            out += HcAttr("data-opacity", HcValues.number(HcProps.num(node, "opacity")))
        }
        return HcCommon.dedupeAttrs(out)
    }

    /** CSS declarations derived from node props. */
    public fun decls(
        node: MtNode,
        ctx: HcContext,
    ): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        out += HcCssLayout.logicalDecls(node)
        out += HcCssLayout.positionDecls(node)
        out += HcCssLayout.gridItemDecls(node)
        out += HcCommon.decls(node)
        return HcCommon.mergeDecls(out)
    }

    /** Accessibility attributes for this node. */
    public fun aria(
        node: MtNode,
        ctx: HcContext,
    ): List<HcAttr> {
        val effective = spec.copy(element = element(node, ctx))
        return HcA11y.attrs(node, effective)
    }

    /** Renders the node and its subtree to markup. */
    public fun render(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        val el = element(node, ctx)
        val allAttrs =
            attributes(node, ctx) + aria(node, ctx) +
                listOfNotNull(
                    HcRender.classAttr(classes(node, ctx)),
                    HcRender.styleAttr(decls(node, ctx)),
                )
        val parts = mutableListOf<String>()
        val leadingIcon = HcProps.text(node, "leadingIcon")
        if (leadingIcon.isNotBlank()) {
            parts += ctx.indent(indent + 1) + HcRender.iconMarkup(leadingIcon, ctx, decorative = true)
        }
        val textParts = mutableListOf<String>()
        val overline = HcProps.text(node, "overline")
        if (overline.isNotBlank()) {
            textParts += "<span class=\"" + ctx.options.classPrefix + "-list-item__overline\">" +
                HcEscape.text(overline) + "</span>"
        }
        val text = HcProps.text(node, "text")
        if (text.isNotBlank()) {
            textParts += "<span class=\"" + ctx.options.classPrefix + "-list-item__title\">" +
                HcEscape.text(text) + "</span>"
        }
        val supporting = HcProps.text(node, "supportingText")
        if (supporting.isNotBlank()) {
            textParts += "<span class=\"" + ctx.options.classPrefix + "-list-item__supporting\">" +
                HcEscape.text(supporting) + "</span>"
        }
        if (textParts.isNotEmpty()) {
            parts += ctx.indent(indent + 1) + "<span class=\"" + ctx.options.classPrefix +
                "-list-item__text\">" + textParts.joinToString("") + "</span>"
        }
        val trailing = HcProps.text(node, "trailingText")
        if (trailing.isNotBlank()) {
            parts += ctx.indent(indent + 1) + "<span class=\"" + ctx.options.classPrefix +
                "-list-item__trailing\">" + HcEscape.text(trailing) + "</span>"
        }
        val renderedChildren = HcRender.children(node, ctx, indent + 1)
        if (renderedChildren.isNotBlank()) parts += renderedChildren
        val route = HcProps.text(node, "route")
        val inner =
            if (route.isNotBlank()) {
                ctx.indent(indent + 1) + "<a class=\"" + ctx.options.classPrefix +
                    "-list-item__link\" href=\"" +
                    HcEscape.attr(HcEscape.safeUrl(HcNames.pageFile(route, route))) + "\">\n" +
                    parts.joinToString("\n") + "\n" + ctx.indent(indent + 1) + "</a>"
            } else {
                parts.joinToString("\n")
            }
        return HcRender.wrap(el, allAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "ListItem trailing metadata layout is approximated in both targets.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "ListItem swipe and long-press menus are declared lost on the web.",
            )
        for (prop in node.props) {
            if (prop.name !in spec.props) {
                out +=
                    HcLoss(
                        HcLosses.code(spec.kind, "unknown-prop"),
                        spec.kind,
                        "Property " + prop.name + " has no HTML mapping on " + spec.kind + ".",
                    )
            }
        }
        return out
    }

    /** Accessibility audit findings for this node. */
    public fun audit(node: MtNode): List<String> = HcA11y.audit(node)

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls("display:flex;align-items:center;gap:16px;min-height:56px;padding:8px 16px"),
            )
        out.append(base.render())
        for (variant in spec.variants) {
            if (variant.classSuffix.isEmpty() || variant.css.isEmpty()) continue
            val rule =
                HcCssEngine.Rule(
                    "." + HcNames.variantClass(spec.kind, variant.classSuffix, prefix),
                    HcCssEngine.parseDecls(variant.css),
                )
            out.append(rule.render())
        }
        return out.toString()
    }
}
