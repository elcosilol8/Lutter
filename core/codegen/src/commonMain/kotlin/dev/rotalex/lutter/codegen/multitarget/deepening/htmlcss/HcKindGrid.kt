package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Grid component. */
public object HcKindGrid {
    /** Static specification of the Grid kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Grid",
            element = "div",
            role = "grid",
            category = "layout",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "fixed",
                        classSuffix = "is-fixed",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "adaptive",
                        classSuffix = "is-adaptive",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "staggered",
                        classSuffix = "is-staggered",
                        css = "columns:2",
                    ),
                    HcVariantSpec(
                        value = "dense",
                        classSuffix = "is-dense",
                        css = "grid-auto-flow:dense",
                    ),
                    HcVariantSpec(
                        value = "masonry",
                        classSuffix = "is-masonry",
                        css = "columns:3",
                    ),
                ),
            lossMessages =
                listOf(
                    "Grid staggered and masonry layouts degrade to CSS columns on the web and are declared " +
                        "lost in SwiftUI grids.",
                    "Grid item spans need gridColumnSpan equivalents that SwiftUI lazy grids do not provide.",
                ),
            props =
                listOf(
                    "columns",
                    "minCellWidth",
                    "gap",
                    "variant",
                    "dense",
                    "rowHeight",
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
        if (HcProps.has(node, "columns")) {
            out += HcAttr("data-columns", HcValues.number(HcProps.num(node, "columns")))
        }
        if (HcProps.has(node, "minCellWidth")) {
            out += HcAttr("data-min-cell-width", HcValues.number(HcProps.num(node, "minCellWidth")))
        }
        if (HcProps.has(node, "gap")) {
            out += HcAttr("data-gap", HcValues.number(HcProps.num(node, "gap")))
        }
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        if (HcProps.bool(node, "dense")) out += HcAttr("data-dense", "true")
        if (HcProps.has(node, "rowHeight")) {
            out += HcAttr("data-row-height", HcValues.number(HcProps.num(node, "rowHeight")))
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
        out += HcCssLayout.gridDecls(node)
        out += HcCssLayout.logicalDecls(node)
        out += HcCssLayout.positionDecls(node)
        out += HcCssLayout.gridItemDecls(node)
        if (HcProps.has(node, "minCellWidth")) {
            out += HcDecl("--min-cell-width", HcValues.px(HcProps.num(node, "minCellWidth")))
        }
        if (HcProps.has(node, "gap")) {
            out += HcDecl("gap", HcValues.px(HcProps.num(node, "gap")))
        }
        if (HcProps.has(node, "rowHeight")) {
            out += HcDecl("grid-auto-rows", HcValues.px(HcProps.num(node, "rowHeight")))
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
                "Grid staggered and masonry layouts degrade to CSS columns on the web and are declared lost " +
                    "in SwiftUI grids.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Grid item spans need gridColumnSpan equivalents that SwiftUI lazy grids do not provide.",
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

    /** Column count after applying the adaptive minimum cell width. */
    public fun effectiveColumns(
        node: MtNode,
        containerWidthPx: Int,
    ): Int {
        val fixed = HcProps.int(node, "columns", 0)
        if (fixed > 0) return fixed
        val minCell = HcProps.num(node, "minCellWidth", 160.0).coerceAtLeast(1.0)
        val gap = HcProps.num(node, "gap", 12.0)
        val count = ((containerWidthPx + gap) / (minCell + gap)).toInt()
        return count.coerceAtLeast(1)
    }

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls("display:grid;gap:12px"),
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
