package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Icon component. */
public object HcKindIcon {
    /** Static specification of the Icon kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Icon",
            element = "span",
            role = "img",
            category = "content",
            childrenMode = "none",
            textProp = "contentDescription",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "small",
                        classSuffix = "is-small",
                        css = "width:16px;height:16px",
                    ),
                    HcVariantSpec(
                        value = "medium",
                        classSuffix = "is-medium",
                        css = "width:24px;height:24px",
                    ),
                    HcVariantSpec(
                        value = "large",
                        classSuffix = "is-large",
                        css = "width:32px;height:32px",
                    ),
                    HcVariantSpec(
                        value = "filled",
                        classSuffix = "is-filled",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "outlined",
                        classSuffix = "is-outlined",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "tinted",
                        classSuffix = "is-tinted",
                        css = "color:var(--color-primary)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Icon names map to SF Symbols in SwiftUI and inline SVG symbols on the web; unmapped " +
                        "names are declared losses.",
                    "Two-tone and animated icons degrade to a single glyph in both targets.",
                ),
            props =
                listOf(
                    "icon",
                    "size",
                    "tint",
                    "decorative",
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
    ): String = "span"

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
        val iconValue = HcProps.text(node, "icon")
        if (iconValue.isNotBlank()) out += HcAttr("data-icon", iconValue)
        if (HcProps.has(node, "size")) {
            out += HcAttr("data-size", HcValues.number(HcProps.num(node, "size")))
        }
        HcProps.colorCss(node, "tint")?.let { out += HcAttr("data-tint", it) }
        if (HcProps.bool(node, "decorative")) out += HcAttr("data-decorative", "true")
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
        val size = HcProps.num(node, "size", 0.0)
        if (size > 0.0) {
            out += HcDecl("width", HcValues.px(size))
            out += HcDecl("height", HcValues.px(size))
        }
        HcProps.colorCss(node, "tint")?.let { out += HcDecl("color", it) }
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
        val icon = HcProps.text(node, "icon", "info")
        val decorative = HcA11y.accessibleName(node).isBlank()
        val inner = HcRender.iconMarkup(icon, ctx, decorative)
        return HcRender.wrap(el, allAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Icon names map to SF Symbols in SwiftUI and inline SVG symbols on the web; unmapped names " +
                    "are declared losses.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Two-tone and animated icons degrade to a single glyph in both targets.",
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
                HcCssEngine.parseDecls("display:inline-flex;flex:none"),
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
