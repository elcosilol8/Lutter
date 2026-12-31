package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Chip component. */
public object HcKindChip {
    /** Static specification of the Chip kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Chip",
            element = "button",
            role = "",
            category = "input",
            childrenMode = "text",
            textProp = "label",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "assist",
                        classSuffix = "is-assist",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "filter",
                        classSuffix = "is-filter",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "input",
                        classSuffix = "is-input",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "suggestion",
                        classSuffix = "is-suggestion",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "selected",
                        classSuffix = "is-selected",
                        css = "background:var(--color-secondary-container)",
                    ),
                    HcVariantSpec(
                        value = "elevated",
                        classSuffix = "is-elevated",
                        css = "box-shadow:0 1px 4px rgb(0 0 0 / 0.2)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Chip removable close affordance needs a nested button on the web, which changes the " +
                        "accessibility tree.",
                    "Chip group single-selection semantics are declared lost without script.",
                ),
            props =
                listOf(
                    "label",
                    "variant",
                    "selected",
                    "enabled",
                    "icon",
                    "removable",
                    "onClick",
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
        if (HcProps.bool(node, "selected")) return spec.variant("selected")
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
        val labelValue = HcProps.text(node, "label")
        if (labelValue.isNotBlank()) out += HcAttr("data-label", labelValue)
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        if (HcProps.bool(node, "selected")) out += HcAttr("aria-pressed", "true")
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            if (element(node, ctx) in setOf("button", "input", "textarea", "select")) {
                out += HcAttr("disabled")
            }
        }
        val iconValue = HcProps.text(node, "icon")
        if (iconValue.isNotBlank()) out += HcAttr("data-icon", iconValue)
        if (HcProps.bool(node, "removable")) out += HcAttr("data-removable", "true")
        val onClickValue = HcProps.text(node, "onClick")
        if (onClickValue.isNotBlank()) out += HcAttr("data-action", onClickValue)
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
        parts += "<span>" + HcEscape.text(HcProps.text(node, "label")) + "</span>"
        if (HcProps.bool(node, "removable")) {
            parts += "<span class=\"" + ctx.options.classPrefix + "-chip__remove\" aria-hidden=\"true\">\u00d7</span>"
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
                "Chip removable close affordance needs a nested button on the web, which changes the " +
                    "accessibility tree.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Chip group single-selection semantics are declared lost without script.",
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
                    "display:inline-flex;align-items:center;gap:8px;min-height:32px;padding:0 " +
                        "16px;border-radius:8px;border:1px solid " +
                        "var(--color-outline);background:transparent;cursor:pointer",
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
