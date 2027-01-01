package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Progress component. */
public object HcKindProgress {
    /** Static specification of the Progress kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Progress",
            element = "progress",
            role = "progressbar",
            category = "feedback",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "linear",
                        classSuffix = "is-linear",
                        css = "height:4px",
                    ),
                    HcVariantSpec(
                        value = "circular",
                        classSuffix = "is-circular",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "indeterminate",
                        classSuffix = "is-indeterminate",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "buffer",
                        classSuffix = "is-buffer",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "thick",
                        classSuffix = "is-thick",
                        css = "height:8px",
                    ),
                ),
            lossMessages =
                listOf(
                    "Progress buffer value is declared lost in both targets.",
                    "Circular progress sizing uses controlSize in SwiftUI and SVG stroke geometry on the web.",
                ),
            props =
                listOf(
                    "value",
                    "min",
                    "max",
                    "label",
                    "variant",
                    "color",
                    "indeterminate",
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
    ): String = if (HcProps.text(node, "variant") == "circular") "div" else "progress"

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
        if (HcProps.has(node, "min")) {
            out += HcAttr("min", HcValues.number(HcProps.num(node, "min")))
        }
        if (HcProps.has(node, "max")) {
            out += HcAttr("max", HcValues.number(HcProps.num(node, "max")))
        }
        val labelValue = HcProps.text(node, "label")
        if (labelValue.isNotBlank()) out += HcAttr("data-label", labelValue)
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        HcProps.colorCss(node, "color")?.let { out += HcAttr("data-color", it) }
        if (HcProps.bool(node, "indeterminate")) out += HcAttr("data-indeterminate", "true")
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
        if (el == "div") {
            val fraction = progressFraction(node)
            val barAttrs =
                listOfNotNull(
                    HcRender.classAttr(listOf(ctx.options.classPrefix + "-progress__bar")),
                    HcRender.styleAttr(listOf(HcDecl("width", HcValues.percent(fraction)))),
                )
            val inner = HcRender.wrap("div", barAttrs, "", ctx, indent + 1)
            return HcRender.wrap(el, allAttrs, inner, ctx, indent)
        }
        val label = HcProps.text(node, "label")
        val inner = if (label.isBlank()) "" else HcEscape.text(label)
        return HcRender.wrap(el, allAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Progress buffer value is declared lost in both targets.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Circular progress sizing uses controlSize in SwiftUI and SVG stroke geometry on the web.",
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

    /** Completion fraction between zero and one. */
    public fun progressFraction(node: MtNode): Double {
        if (HcProps.bool(node, "indeterminate")) return 0.0
        val min = HcProps.num(node, "min", 0.0)
        val max = HcProps.num(node, "max", 1.0)
        if (max <= min) return 0.0
        return ((HcProps.num(node, "value", min) - min) / (max - min)).coerceIn(0.0, 1.0)
    }

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls("width:100%;accent-color:var(--color-primary)"),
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
