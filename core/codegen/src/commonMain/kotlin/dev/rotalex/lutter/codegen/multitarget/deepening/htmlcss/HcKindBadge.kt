package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Badge component. */
public object HcKindBadge {
    /** Static specification of the Badge kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Badge",
            element = "span",
            role = "",
            category = "feedback",
            childrenMode = "text",
            textProp = "text",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "dot",
                        classSuffix = "is-dot",
                        css = "width:8px;height:8px;border-radius:50%",
                    ),
                    HcVariantSpec(
                        value = "count",
                        classSuffix = "is-count",
                        css = "min-width:16px;border-radius:8px",
                    ),
                    HcVariantSpec(
                        value = "label",
                        classSuffix = "is-label",
                        css = "border-radius:8px;padding:2px 6px",
                    ),
                    HcVariantSpec(
                        value = "error",
                        classSuffix = "is-error",
                        css = "background:var(--color-error)",
                    ),
                    HcVariantSpec(
                        value = "success",
                        classSuffix = "is-success",
                        css = "background:var(--color-success)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Badge overflow cap such as 99 plus is computed at generation time for literals and " +
                        "declared lost for bindings without script.",
                ),
            props =
                listOf(
                    "value",
                    "text",
                    "maxCount",
                    "variant",
                    "color",
                    "visible",
                    "padding",
                    "margin",
                    "width",
                    "height",
                    "fillMaxWidth",
                    "fillMaxHeight",
                    "background",
                    "cornerRadius",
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
        if (HcProps.has(node, "value")) {
            out += HcAttr("value", HcValues.number(HcProps.num(node, "value")))
        }
        val textValue = HcProps.text(node, "text")
        if (textValue.isNotBlank()) out += HcAttr("data-text", textValue)
        if (HcProps.has(node, "maxCount")) {
            out += HcAttr("data-max-count", HcValues.number(HcProps.num(node, "maxCount")))
        }
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        HcProps.colorCss(node, "color")?.let { out += HcAttr("data-color", it) }
        if (HcProps.bool(node, "visible")) out += HcAttr("data-visible", "true")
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
        HcProps.colorCss(node, "color")?.let { out += HcDecl("color", it) }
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
        val text = badgeText(node)
        if (text.isEmpty() && !HcProps.bool(node, "visible", true)) return ""
        return HcRender.wrap(el, allAttrs, HcEscape.text(text), ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Badge overflow cap such as 99 plus is computed at generation time for literals and " +
                    "declared lost for bindings without script.",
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

    /** Badge text with overflow cap applied. */
    public fun badgeText(node: MtNode): String {
        val text = HcProps.text(node, "text")
        if (text.isNotBlank()) return text
        if (!HcProps.has(node, "value")) return ""
        val value = HcProps.int(node, "value", 0)
        val cap = HcProps.int(node, "maxCount", 99)
        return if (value > cap) cap.toString() + "+" else value.toString()
    }

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls(
                    "display:inline-flex;align-items:center;justify-content:center;" +
                        "background:var(--color-error);color:var(--color-on-error);font-size:11px;font-weight:600",
                ),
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
