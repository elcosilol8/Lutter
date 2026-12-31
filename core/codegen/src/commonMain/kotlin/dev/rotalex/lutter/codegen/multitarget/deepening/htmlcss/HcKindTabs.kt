package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Tabs component. */
public object HcKindTabs {
    /** Static specification of the Tabs kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Tabs",
            element = "div",
            role = "tablist",
            category = "navigation",
            childrenMode = "panels",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "primary",
                        classSuffix = "is-primary",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "secondary",
                        classSuffix = "is-secondary",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "scrollable",
                        classSuffix = "is-scrollable",
                        css = "overflow-x:auto",
                    ),
                    HcVariantSpec(
                        value = "fixed",
                        classSuffix = "is-fixed",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "iconOnly",
                        classSuffix = "is-icon-only",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "paged",
                        classSuffix = "is-paged",
                        css = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Tabs indicator animation is declared lost in static HTML.",
                    "Tabs become TabView in SwiftUI; secondary tab rows need a custom segmented control.",
                ),
            props =
                listOf(
                    "selectedIndex",
                    "variant",
                    "scrollable",
                    "onSelect",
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
    public fun variantOf(node: MtNode): HcVariantSpec {
        val declared = HcProps.text(node, "variant")
        if (declared.isNotBlank()) return spec.variant(declared)
        return spec.variants.first()
    }

    /** Semantic element chosen for this node in context. */
    public fun element(
        node: MtNode,
        ctx: HcContext,
    ): String = "div"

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
        if (HcProps.has(node, "selectedIndex")) {
            out += HcAttr("data-selected-index", HcValues.number(HcProps.num(node, "selectedIndex")))
        }
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        if (HcProps.bool(node, "scrollable")) out += HcAttr("data-scrollable", "true")
        val onSelectValue = HcProps.text(node, "onSelect")
        if (onSelectValue.isNotBlank()) out += HcAttr("data-on-select", onSelectValue)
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
        val selected = HcProps.int(node, "selectedIndex", 0)
        val tabParts = mutableListOf<String>()
        val panelParts = mutableListOf<String>()
        for ((index, child) in node.children.withIndex()) {
            val tabId = HcNames.idFor(node, ctx.options.classPrefix) + "-tab-" + index
            val panelId = HcNames.idFor(node, ctx.options.classPrefix) + "-panel-" + index
            val label = HcProps.firstText(child, "label", "text", "title").ifBlank { "Tab " + (index + 1) }
            val isSelected = index == selected
            tabParts += ctx.indent(indent + 2) + "<button type=\"button\" role=\"tab\" id=\"" +
                tabId + "\" aria-controls=\"" + panelId + "\" aria-selected=\"" + isSelected +
                "\" tabindex=\"" +
                if (isSelected) {
                    "0"
                } else {
                    "-1" + "\">" +
                        HcEscape.text(label) + "</button>"
                }
            val panelInner = HcDispatch.render(child, ctx, indent + 2)
            val hidden = if (isSelected) "" else " hidden"
            panelParts += ctx.indent(indent + 1) + "<div role=\"tabpanel\" id=\"" + panelId +
                "\" aria-labelledby=\"" + tabId + "\"" + hidden + ">\n" + panelInner + "\n" +
                ctx.indent(indent + 1) + "</div>"
        }
        val tabList =
            ctx.indent(indent + 1) + "<div role=\"tablist\" class=\"" +
                ctx.options.classPrefix + "-tabs__list\">\n" + tabParts.joinToString("\n") +
                "\n" + ctx.indent(indent + 1) + "</div>"
        val inner = (listOf(tabList) + panelParts).joinToString("\n")
        return HcRender.wrap(el, allAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Tabs indicator animation is declared lost in static HTML.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Tabs become TabView in SwiftUI; secondary tab rows need a custom segmented control.",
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

    /** Tab labels derived from child nodes. */
    public fun tabLabels(node: MtNode): List<String> =
        node.children.mapIndexed { index, child ->
            HcProps.firstText(child, "label", "text", "title").ifBlank { "Tab " + (index + 1) }
        }

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls("display:flex;flex-direction:column"),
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
