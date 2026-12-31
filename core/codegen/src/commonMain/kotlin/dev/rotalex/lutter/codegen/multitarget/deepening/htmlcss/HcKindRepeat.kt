package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Repeat component. */
public object HcKindRepeat {
    /** Static specification of the Repeat kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Repeat",
            element = "div",
            role = "",
            category = "logic",
            childrenMode = "items",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "list",
                        classSuffix = "is-list",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "grid",
                        classSuffix = "is-grid",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "inline",
                        classSuffix = "is-inline",
                        css = "display:inline-flex",
                    ),
                    HcVariantSpec(
                        value = "keyed",
                        classSuffix = "is-keyed",
                        css = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Repeat over runtime collections needs script on the web; literal counts are unrolled " +
                        "at generation time.",
                    "Repeat item identity needs a stable key path in SwiftUI; index identity is declared " +
                        "lossy for reordering.",
                ),
            props =
                listOf(
                    "items",
                    "itemName",
                    "count",
                    "key",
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
        val itemsValue = HcProps.text(node, "items")
        if (itemsValue.isNotBlank()) out += HcAttr("data-items", itemsValue)
        val itemNameValue = HcProps.text(node, "itemName")
        if (itemNameValue.isNotBlank()) out += HcAttr("data-item-name", itemNameValue)
        if (HcProps.has(node, "count")) {
            out += HcAttr("data-count", HcValues.number(HcProps.num(node, "count")))
        }
        val keyValue = HcProps.text(node, "key")
        if (keyValue.isNotBlank()) out += HcAttr("data-key", keyValue)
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
        val items = HcProps.text(node, "items")
        val count = HcProps.int(node, "count", 0)
        val attrs = allAttrs.toMutableList()
        if (items.isNotBlank()) attrs += HcAttr("data-for", HcExpr.reference(items))
        val itemName = HcProps.text(node, "itemName", "item")
        attrs += HcAttr("data-item", itemName)
        val templateInner = HcRender.children(node, ctx, indent + 2)
        val parts = mutableListOf<String>()
        if (templateInner.isNotBlank()) {
            parts +=
                HcRender.wrap(
                    "template",
                    listOf(HcAttr("data-repeat-template", "true")),
                    templateInner,
                    ctx,
                    indent + 1,
                )
        }
        if (count > 0 && templateInner.isNotBlank()) {
            repeat(count.coerceAtMost(50)) { parts += templateInner }
        }
        return HcRender.wrap(el, attrs, parts.joinToString("\n"), ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Repeat over runtime collections needs script on the web; literal counts are unrolled at " +
                    "generation time.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Repeat item identity needs a stable key path in SwiftUI; index identity is declared lossy " +
                    "for reordering.",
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
                HcCssEngine.parseDecls("display:contents"),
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
