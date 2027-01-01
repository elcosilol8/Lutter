package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Image component. */
public object HcKindImage {
    /** Static specification of the Image kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Image",
            element = "img",
            role = "img",
            category = "content",
            childrenMode = "none",
            textProp = "alt",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "cover",
                        classSuffix = "is-cover",
                        css = "object-fit:cover",
                    ),
                    HcVariantSpec(
                        value = "contain",
                        classSuffix = "is-contain",
                        css = "object-fit:contain",
                    ),
                    HcVariantSpec(
                        value = "fill",
                        classSuffix = "is-fill",
                        css = "object-fit:fill",
                    ),
                    HcVariantSpec(
                        value = "circle",
                        classSuffix = "is-circle",
                        css = "border-radius:50%",
                    ),
                    HcVariantSpec(
                        value = "rounded",
                        classSuffix = "is-rounded",
                        css = "border-radius:12px",
                    ),
                    HcVariantSpec(
                        value = "thumbnail",
                        classSuffix = "is-thumbnail",
                        css = "width:96px;height:96px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Image placeholder and error states need picture fallbacks on the web and AsyncImage " +
                        "phases in SwiftUI.",
                    "Content scale crop alignment is approximated; focal point metadata is declared lost.",
                ),
            props =
                listOf(
                    "src",
                    "alt",
                    "contentScale",
                    "aspectRatio",
                    "lazy",
                    "placeholder",
                    "cornerRadius",
                    "padding",
                    "margin",
                    "width",
                    "height",
                    "fillMaxWidth",
                    "fillMaxHeight",
                    "background",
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
    ): String = "img"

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
        val src = HcProps.text(node, "src")
        if (src.isNotBlank()) out += HcAttr("src", HcEscape.safeUrl(src, ""))
        val altValue = HcProps.text(node, "alt")
        if (altValue.isNotBlank()) out += HcAttr("alt", altValue)
        val contentScaleValue = HcProps.text(node, "contentScale")
        if (contentScaleValue.isNotBlank()) out += HcAttr("data-content-scale", contentScaleValue)
        if (HcProps.has(node, "aspectRatio")) {
            out += HcAttr("data-aspect-ratio", HcValues.number(HcProps.num(node, "aspectRatio")))
        }
        out += HcAttr("loading", if (HcProps.bool(node, "lazy", true)) "lazy" else "eager")
        out += HcAttr("decoding", "async")
        val placeholderValue = HcProps.text(node, "placeholder")
        if (placeholderValue.isNotBlank()) out += HcAttr("placeholder", placeholderValue)
        if (HcProps.has(node, "cornerRadius")) {
            out += HcAttr("data-corner-radius", HcValues.number(HcProps.num(node, "cornerRadius")))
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
        val aspectRatio = HcProps.num(node, "aspectRatio", 0.0)
        if (aspectRatio > 0.0) out += HcDecl("aspect-ratio", HcValues.number(aspectRatio) + " / 1")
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
                "Image placeholder and error states need picture fallbacks on the web and AsyncImage phases " +
                    "in SwiftUI.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Content scale crop alignment is approximated; focal point metadata is declared lost.",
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
                HcCssEngine.parseDecls("object-fit:cover"),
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
