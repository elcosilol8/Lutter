package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Checkbox component. */
public object HcKindCheckbox {
    /** Static specification of the Checkbox kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Checkbox",
            element = "input",
            role = "checkbox",
            category = "input",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "plain",
                        classSuffix = "",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "indeterminate",
                        classSuffix = "is-indeterminate",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "compact",
                        classSuffix = "is-compact",
                        css = "transform:scale(0.85)",
                    ),
                    HcVariantSpec(
                        value = "large",
                        classSuffix = "is-large",
                        css = "transform:scale(1.15)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Checkbox indeterminate state needs script on the web and a custom style in SwiftUI.",
                    "Checkbox has no native SwiftUI control and is emitted as a checkbox Toggle style where available.",
                ),
            props =
                listOf(
                    "label",
                    "checked",
                    "enabled",
                    "indeterminate",
                    "onChange",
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
    ): String = "input"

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
        if (HcProps.bool(node, "checked")) out += HcAttr("checked")
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            if (element(node, ctx) in setOf("button", "input", "textarea", "select")) {
                out += HcAttr("disabled")
            }
        }
        if (HcProps.bool(node, "indeterminate")) out += HcAttr("data-indeterminate", "true")
        val onChangeValue = HcProps.text(node, "onChange")
        if (onChangeValue.isNotBlank()) out += HcAttr("data-on-change", onChangeValue)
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
        val controlId = HcNames.idFor(node, ctx.options.classPrefix) + "-input"
        val fieldAttrs = allAttrs.toMutableList()
        fieldAttrs.removeAll { it.name == "id" }
        fieldAttrs += HcAttr("id", controlId)
        fieldAttrs += HcAttr("type", "checkbox")
        if (HcProps.bool(node, "indeterminate")) {
            fieldAttrs += HcAttr("data-indeterminate", "true")
        }
        val control = HcRender.wrap(el, fieldAttrs, "", ctx, indent + 1)
        val label = HcProps.text(node, "label")
        val inner =
            if (label.isBlank()) {
                control
            } else {
                control + "\n" + ctx.indent(indent + 1) + "<label for=\"" +
                    HcEscape.attr(controlId) + "\">" + HcEscape.text(label) + "</label>"
            }
        val wrapperAttrs = listOfNotNull(HcRender.classAttr(classes(node, ctx)))
        return HcRender.wrap("div", wrapperAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Checkbox indeterminate state needs script on the web and a custom style in SwiftUI.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Checkbox has no native SwiftUI control and is emitted as a checkbox Toggle style where available.",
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
                HcCssEngine.parseDecls("accent-color:var(--color-primary);width:20px;height:20px;cursor:pointer"),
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
