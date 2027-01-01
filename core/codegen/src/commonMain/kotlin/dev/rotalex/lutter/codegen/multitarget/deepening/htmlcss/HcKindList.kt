package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the List component. */
public object HcKindList {
    /** Static specification of the List kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "List",
            element = "ul",
            role = "list",
            category = "collection",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "plain",
                        classSuffix = "is-plain",
                        css = "list-style:none",
                    ),
                    HcVariantSpec(
                        value = "divided",
                        classSuffix = "is-divided",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "inset",
                        classSuffix = "is-inset",
                        css = "margin:16px;border-radius:12px",
                    ),
                    HcVariantSpec(
                        value = "grouped",
                        classSuffix = "is-grouped",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "sidebar",
                        classSuffix = "is-sidebar",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "dense",
                        classSuffix = "is-dense",
                        css = "--row-height:40px",
                    ),
                ),
            lossMessages =
                listOf(
                    "List swipe actions are declared lost on the web and become swipeActions in SwiftUI.",
                    "List sticky headers use position sticky in CSS and pinned section headers in SwiftUI " +
                        "with different behavior.",
                ),
            props =
                listOf(
                    "variant",
                    "divided",
                    "dense",
                    "header",
                    "footer",
                    "selectionMode",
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
    ): String = HcSemantic.listElement(node)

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
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        if (HcProps.bool(node, "divided")) out += HcAttr("data-divided", "true")
        if (HcProps.bool(node, "dense")) out += HcAttr("data-dense", "true")
        val headerValue = HcProps.text(node, "header")
        if (headerValue.isNotBlank()) out += HcAttr("data-header", headerValue)
        val footerValue = HcProps.text(node, "footer")
        if (footerValue.isNotBlank()) out += HcAttr("data-footer", footerValue)
        val selectionModeValue = HcProps.text(node, "selectionMode")
        if (selectionModeValue.isNotBlank()) out += HcAttr("data-selection-mode", selectionModeValue)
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
        val inner = HcRender.children(node, ctx, indent + 1)
        return HcRender.wrap(el, allAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "List swipe actions are declared lost on the web and become swipeActions in SwiftUI.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "List sticky headers use position sticky in CSS and pinned section headers in SwiftUI with " +
                    "different behavior.",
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

    /** True when every child is a list item. */
    public fun hasOnlyItems(node: MtNode): Boolean = node.children.all { it.kind == "ListItem" }

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls("display:flex;flex-direction:column;list-style:none"),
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
