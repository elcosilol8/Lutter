package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Fab component. */
public object HcKindFab {
    /** Static specification of the Fab kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Fab",
            element = "button",
            role = "",
            category = "input",
            childrenMode = "text",
            textProp = "label",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "small",
                        classSuffix = "is-small",
                        css = "width:40px;height:40px",
                    ),
                    HcVariantSpec(
                        value = "medium",
                        classSuffix = "is-medium",
                        css = "width:56px;height:56px",
                    ),
                    HcVariantSpec(
                        value = "large",
                        classSuffix = "is-large",
                        css = "width:96px;height:96px",
                    ),
                    HcVariantSpec(
                        value = "extended",
                        classSuffix = "is-extended",
                        css = "width:auto;padding:0 20px",
                    ),
                    HcVariantSpec(
                        value = "lowered",
                        classSuffix = "is-lowered",
                        css = "box-shadow:none",
                    ),
                ),
            lossMessages =
                listOf(
                    "Fab placement over scrollable content uses fixed positioning in CSS and overlay " +
                        "alignment in SwiftUI.",
                    "Fab morphing into a sheet is declared lost in both targets.",
                ),
            props =
                listOf(
                    "icon",
                    "label",
                    "variant",
                    "onClick",
                    "route",
                    "extended",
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
        if (HcProps.bool(node, "extended")) return spec.variant("extended")
        return spec.variants.first()
    }

    /** Semantic element chosen for this node in context. */
    public fun element(
        node: MtNode,
        ctx: HcContext,
    ): String = HcSemantic.actionElement(node, "button")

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
        val labelValue = HcProps.text(node, "label")
        if (labelValue.isNotBlank()) out += HcAttr("data-label", labelValue)
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        val onClickValue = HcProps.text(node, "onClick")
        if (onClickValue.isNotBlank()) out += HcAttr("data-action", onClickValue)
        val route = HcProps.text(node, "route")
        if (route.isNotBlank()) {
            if (element(node, ctx) == "a") {
                out += HcAttr("href", HcEscape.safeUrl(HcNames.pageFile(route, route)))
            } else {
                out += HcAttr("data-route", route)
            }
        }
        if (HcProps.bool(node, "extended")) out += HcAttr("data-extended", "true")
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
        val parts = mutableListOf<String>()
        val icon = HcProps.text(node, "icon")
        if (icon.isNotBlank()) parts += HcRender.iconMarkup(icon, ctx, decorative = true)
        val label = HcProps.text(node, "label")
        if (label.isNotBlank() && HcProps.bool(node, "extended")) {
            parts += "<span>" + HcEscape.text(label) + "</span>"
        }
        return HcRender.wrap(el, allAttrs, parts.joinToString(""), ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Fab placement over scrollable content uses fixed positioning in CSS and overlay alignment in SwiftUI.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Fab morphing into a sheet is declared lost in both targets.",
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
                HcCssEngine.parseDecls(
                    "position:fixed;right:16px;bottom:16px;display:inline-flex;align-items:center;" +
                        "justify-content:center;gap:8px;border:none;border-radius:16px;" +
                        "background:var(--color-primary-container);" +
                        "color:var(--color-on-primary-container);cursor:pointer;" +
                        "box-shadow:var(--elevation-level2)",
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
