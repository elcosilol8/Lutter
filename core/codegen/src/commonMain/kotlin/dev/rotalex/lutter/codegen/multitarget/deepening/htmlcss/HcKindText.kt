package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Text component. */
public object HcKindText {
    /** Static specification of the Text kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Text",
            element = "p",
            role = "",
            category = "content",
            childrenMode = "text",
            textProp = "text",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "body",
                        classSuffix = "is-body",
                        css = "font-size:1rem;line-height:1.5",
                    ),
                    HcVariantSpec(
                        value = "title",
                        classSuffix = "is-title",
                        css = "font-size:1.75rem;font-weight:700",
                    ),
                    HcVariantSpec(
                        value = "headline",
                        classSuffix = "is-headline",
                        css = "font-size:1.25rem;font-weight:600",
                    ),
                    HcVariantSpec(
                        value = "caption",
                        classSuffix = "is-caption",
                        css = "font-size:0.75rem",
                    ),
                    HcVariantSpec(
                        value = "label",
                        classSuffix = "is-label",
                        css = "font-size:0.875rem;font-weight:500",
                    ),
                    HcVariantSpec(
                        value = "display",
                        classSuffix = "is-display",
                        css = "font-size:2.5rem;font-weight:800",
                    ),
                    HcVariantSpec(
                        value = "mono",
                        classSuffix = "is-mono",
                        css = "font-family:ui-monospace,monospace",
                    ),
                    HcVariantSpec(
                        value = "quote",
                        classSuffix = "is-quote",
                        css = "font-style:italic",
                    ),
                ),
            lossMessages =
                listOf(
                    "Text overflow ellipsis needs line-clamp in CSS and lineLimit plus truncationMode in " +
                        "SwiftUI; middle truncation is declared lost on the web.",
                    "Selectable text uses user-select in CSS and textSelection in SwiftUI with different granularity.",
                ),
            props =
                listOf(
                    "style",
                    "fontSize",
                    "fontWeight",
                    "color",
                    "maxLines",
                    "align",
                    "selectable",
                    "italic",
                    "underline",
                    "letterSpacing",
                    "lineHeight",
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
        val declared = HcProps.text(node, "style")
        if (declared.isNotBlank()) return spec.variant(declared)
        return spec.variants.first()
    }

    /** Semantic element chosen for this node in context. */
    public fun element(
        node: MtNode,
        ctx: HcContext,
    ): String {
        val style = HcProps.text(node, "style", "body")
        if (HcProps.text(node, "dateTime").isNotBlank()) return "time"
        return HcSemantic.textElement(node, ctx.headingDepth)
    }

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
        val styleValue = HcProps.text(node, "style")
        if (styleValue.isNotBlank()) out += HcAttr("data-text-style", styleValue)
        if (HcProps.has(node, "fontSize")) {
            out += HcAttr("data-font-size", HcValues.number(HcProps.num(node, "fontSize")))
        }
        val fontWeightValue = HcProps.text(node, "fontWeight")
        if (fontWeightValue.isNotBlank()) out += HcAttr("data-font-weight", fontWeightValue)
        HcProps.colorCss(node, "color")?.let { out += HcAttr("data-color", it) }
        if (HcProps.has(node, "maxLines")) {
            out += HcAttr("data-max-lines", HcValues.number(HcProps.num(node, "maxLines")))
        }
        val alignValue = HcProps.text(node, "align")
        if (alignValue.isNotBlank()) out += HcAttr("data-align", alignValue)
        if (HcProps.bool(node, "selectable")) out += HcAttr("data-selectable", "true")
        if (HcProps.bool(node, "italic")) out += HcAttr("data-italic", "true")
        if (HcProps.bool(node, "underline")) out += HcAttr("data-underline", "true")
        if (HcProps.has(node, "letterSpacing")) {
            out += HcAttr("data-letter-spacing", HcValues.number(HcProps.num(node, "letterSpacing")))
        }
        if (HcProps.has(node, "lineHeight")) {
            out += HcAttr("data-line-height", HcValues.number(HcProps.num(node, "lineHeight")))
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
        if (HcProps.has(node, "fontSize")) {
            out += HcDecl("font-size", HcValues.px(HcProps.num(node, "fontSize")))
        }
        val fontWeight = HcProps.text(node, "fontWeight")
        if (fontWeight.isNotBlank()) out += HcDecl("font-weight", HcValues.fontWeight(fontWeight))
        HcProps.colorCss(node, "color")?.let { out += HcDecl("color", it) }
        val maxLines = HcProps.int(node, "maxLines", 0)
        if (maxLines > 0) {
            out += HcDecl("display", "-webkit-box")
            out += HcDecl("-webkit-line-clamp", maxLines.toString())
            out += HcDecl("-webkit-box-orient", "vertical")
            out += HcDecl("overflow", "hidden")
        }
        val align = HcProps.text(node, "align")
        if (align in setOf("start", "end", "center", "justify")) {
            out += HcDecl("text-align", align)
        }
        out += HcDecl("user-select", if (HcProps.bool(node, "selectable")) "text" else "none")
        if (HcProps.bool(node, "italic")) out += HcDecl("font-style", "italic")
        if (HcProps.bool(node, "underline")) out += HcDecl("text-decoration", "underline")
        if (HcProps.has(node, "letterSpacing")) {
            out += HcDecl("letter-spacing", HcValues.px(HcProps.num(node, "letterSpacing")))
        }
        val lineHeight = HcProps.num(node, "lineHeight", 0.0)
        if (lineHeight > 0.0) out += HcDecl("line-height", HcValues.number(lineHeight))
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
        val inner = HcRender.textContent(node, "text")
        val extra = if (el == "time") HcSemantic.timeAttrs(node) else emptyList()
        return HcRender.wrap(el, allAttrs + extra, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Text overflow ellipsis needs line-clamp in CSS and lineLimit plus truncationMode in " +
                    "SwiftUI; middle truncation is declared lost on the web.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Selectable text uses user-select in CSS and textSelection in SwiftUI with different granularity.",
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

    /** True when the text style renders as a heading. */
    public fun isHeading(node: MtNode): Boolean =
        HcSemantic.headingElement(HcProps.text(node, "style", "body"), 1) != null

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls("overflow-wrap:break-word"),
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
