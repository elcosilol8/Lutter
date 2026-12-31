package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Divider component. */
public object HcKindDivider {
    /** Static specification of the Divider kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Divider",
            element = "hr",
            role = "separator",
            category = "content",
            childrenMode = "none",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "full",
                        classSuffix = "is-full",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "inset",
                        classSuffix = "is-inset",
                        css = "margin-left:16px",
                    ),
                    HcVariantSpec(
                        value = "middleInset",
                        classSuffix = "is-middle-inset",
                        css = "margin:0 16px",
                    ),
                    HcVariantSpec(
                        value = "vertical",
                        classSuffix = "is-vertical",
                        css = "width:1px;height:auto",
                    ),
                    HcVariantSpec(
                        value = "thick",
                        classSuffix = "is-thick",
                        css = "height:4px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Divider thickness and indent are approximated; SwiftUI Divider has fixed hairline rendering.",
                ),
            props =
                listOf(
                    "thickness",
                    "indent",
                    "endIndent",
                    "color",
                    "vertical",
                    "variant",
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
    ): String = "hr"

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
        if (HcProps.has(node, "thickness")) {
            out += HcAttr("data-thickness", HcValues.number(HcProps.num(node, "thickness")))
        }
        if (HcProps.has(node, "indent")) {
            out += HcAttr("data-indent", HcValues.number(HcProps.num(node, "indent")))
        }
        if (HcProps.has(node, "endIndent")) {
            out += HcAttr("data-end-indent", HcValues.number(HcProps.num(node, "endIndent")))
        }
        HcProps.colorCss(node, "color")?.let { out += HcAttr("data-color", it) }
        if (HcProps.bool(node, "vertical")) out += HcAttr("data-vertical", "true")
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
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
        if (HcProps.has(node, "thickness")) {
            out += HcDecl("border-top-width", HcValues.px(HcProps.num(node, "thickness")))
        }
        if (HcProps.has(node, "indent")) {
            out += HcDecl("margin-left", HcValues.px(HcProps.num(node, "indent")))
        }
        if (HcProps.has(node, "endIndent")) {
            out += HcDecl("margin-right", HcValues.px(HcProps.num(node, "endIndent")))
        }
        HcProps.colorCss(node, "color")?.let { out += HcDecl("color", it) }
        if (HcProps.bool(node, "vertical")) {
            out += HcDecl("border-top", "none")
            out += HcDecl("border-left", "1px solid var(--color-outline-variant)")
            out += HcDecl("width", "1px")
            out += HcDecl("align-self", "stretch")
        }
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
        return HcRender.wrap(el, allAttrs, "", ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Divider thickness and indent are approximated; SwiftUI Divider has fixed hairline rendering.",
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
                HcCssEngine.parseDecls("border:none;border-top:1px solid var(--color-outline-variant);margin:0"),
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
