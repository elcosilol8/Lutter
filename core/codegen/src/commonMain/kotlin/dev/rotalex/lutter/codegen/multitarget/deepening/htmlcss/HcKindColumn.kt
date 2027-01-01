package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Column component. */
public object HcKindColumn {
    /** Static specification of the Column kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Column",
            element = "div",
            role = "",
            category = "layout",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "plain",
                        classSuffix = "",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "centered",
                        classSuffix = "is-centered",
                        css = "align-items:center",
                    ),
                    HcVariantSpec(
                        value = "leading",
                        classSuffix = "is-leading",
                        css = "align-items:flex-start",
                    ),
                    HcVariantSpec(
                        value = "trailing",
                        classSuffix = "is-trailing",
                        css = "align-items:flex-end",
                    ),
                    HcVariantSpec(
                        value = "stretch",
                        classSuffix = "is-stretch",
                        css = "align-items:stretch",
                    ),
                    HcVariantSpec(
                        value = "scrollable",
                        classSuffix = "is-scrollable",
                        css = "overflow-y:auto",
                    ),
                ),
            lossMessages =
                listOf(
                    "Column reverse arrangement has no direct VStack equivalent and is emitted in source " +
                        "order with a declared loss.",
                    "Baseline alignment of children is approximated by firstTextBaseline in SwiftUI and " +
                        "align-items:baseline in CSS.",
                ),
            props =
                listOf(
                    "arrangement",
                    "alignment",
                    "gap",
                    "reverse",
                    "scrollable",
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
        val declared = HcProps.text(node, "alignment")
        if (declared.isNotBlank()) return spec.variant(declared)
        if (HcProps.bool(node, "scrollable")) return spec.variant("scrollable")
        return spec.variants.first()
    }

    /** Semantic element chosen for this node in context. */
    public fun element(
        node: MtNode,
        ctx: HcContext,
    ): String = HcSemantic.landmarkElement(node) ?: if (HcSemantic.isForm(node)) "form" else "div"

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
        val arrangementValue = HcProps.text(node, "arrangement")
        if (arrangementValue.isNotBlank()) out += HcAttr("data-arrangement", arrangementValue)
        val alignmentValue = HcProps.text(node, "alignment")
        if (alignmentValue.isNotBlank()) out += HcAttr("data-alignment", alignmentValue)
        if (HcProps.has(node, "gap")) {
            out += HcAttr("data-gap", HcValues.number(HcProps.num(node, "gap")))
        }
        if (HcProps.bool(node, "reverse")) out += HcAttr("data-reverse", "true")
        if (HcProps.bool(node, "scrollable")) out += HcAttr("data-scrollable", "true")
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
        out += HcCssLayout.flexDecls(node)
        out += HcCssLayout.logicalDecls(node)
        out += HcCssLayout.positionDecls(node)
        out += HcCssLayout.gridItemDecls(node)
        if (HcProps.has(node, "gap")) {
            out += HcDecl("gap", HcValues.px(HcProps.num(node, "gap")))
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
                "Column reverse arrangement has no direct VStack equivalent and is emitted in source order " +
                    "with a declared loss.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Baseline alignment of children is approximated by firstTextBaseline in SwiftUI and " +
                    "align-items:baseline in CSS.",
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
