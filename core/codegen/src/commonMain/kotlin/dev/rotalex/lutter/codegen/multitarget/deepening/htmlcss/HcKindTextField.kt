package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the TextField component. */
public object HcKindTextField {
    /** Static specification of the TextField kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "TextField",
            element = "input",
            role = "",
            category = "input",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "outlined",
                        classSuffix = "is-outlined",
                        css = "border:1px solid var(--color-outline)",
                    ),
                    HcVariantSpec(
                        value = "filled",
                        classSuffix = "is-filled",
                        css = "background:var(--color-surface-variant)",
                    ),
                    HcVariantSpec(
                        value = "underlined",
                        classSuffix = "is-underlined",
                        css = "border-bottom:1px solid var(--color-outline)",
                    ),
                    HcVariantSpec(
                        value = "search",
                        classSuffix = "is-search",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "password",
                        classSuffix = "is-password",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "multiline",
                        classSuffix = "is-multiline",
                        css = "min-height:96px",
                    ),
                ),
            lossMessages =
                listOf(
                    "TextField supporting text and error text become aria-describedby targets on the web " +
                        "and caption views in SwiftUI.",
                    "Keyboard type and autocapitalization map approximately; return key labels are declared " +
                        "lost on the web.",
                ),
            props =
                listOf(
                    "label",
                    "placeholder",
                    "value",
                    "inputType",
                    "enabled",
                    "readOnly",
                    "required",
                    "maxLength",
                    "errorText",
                    "supportingText",
                    "leadingIcon",
                    "trailingIcon",
                    "multiline",
                    "minLines",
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
    ): String = if (HcSemantic.inputType(node) == "textarea") "textarea" else "input"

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
        val placeholderValue = HcProps.text(node, "placeholder")
        if (placeholderValue.isNotBlank()) out += HcAttr("placeholder", placeholderValue)
        val valueValue = HcProps.text(node, "value")
        if (valueValue.isNotBlank()) out += HcAttr("data-value", valueValue)
        val inputTypeValue = HcProps.text(node, "inputType")
        if (inputTypeValue.isNotBlank()) out += HcAttr("data-input-type", inputTypeValue)
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            if (element(node, ctx) in setOf("button", "input", "textarea", "select")) {
                out += HcAttr("disabled")
            }
        }
        if (HcProps.bool(node, "readOnly")) out += HcAttr("readonly")
        if (HcProps.bool(node, "required")) out += HcAttr("required")
        val maxLength = HcProps.int(node, "maxLength", 0)
        if (maxLength > 0) out += HcAttr("maxlength", maxLength.toString())
        val errorTextValue = HcProps.text(node, "errorText")
        if (errorTextValue.isNotBlank()) out += HcAttr("data-error-text", errorTextValue)
        val supportingTextValue = HcProps.text(node, "supportingText")
        if (supportingTextValue.isNotBlank()) out += HcAttr("data-supporting-text", supportingTextValue)
        val leadingIconValue = HcProps.text(node, "leadingIcon")
        if (leadingIconValue.isNotBlank()) out += HcAttr("data-leading-icon", leadingIconValue)
        val trailingIconValue = HcProps.text(node, "trailingIcon")
        if (trailingIconValue.isNotBlank()) out += HcAttr("data-trailing-icon", trailingIconValue)
        if (HcProps.bool(node, "multiline")) out += HcAttr("data-multiline", "true")
        if (HcProps.has(node, "minLines")) {
            out += HcAttr("data-min-lines", HcValues.number(HcProps.num(node, "minLines")))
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
        val inputType = HcSemantic.inputType(node)
        if (inputType != "textarea") fieldAttrs += HcAttr("type", inputType)
        HcSemantic.autocomplete(node)?.let { fieldAttrs += HcAttr("autocomplete", it) }
        HcSemantic.inputMode(node)?.let { fieldAttrs += HcAttr("inputmode", it) }
        HcRender.describedBy(node, controlId)?.let { fieldAttrs += HcAttr("aria-describedby", it) }
        val value = HcProps.text(node, "value")
        val control =
            if (inputType == "textarea") {
                val rows = HcProps.int(node, "minLines", 3).coerceAtLeast(1)
                HcRender.wrap(el, fieldAttrs + HcAttr("rows", rows.toString()), HcEscape.text(value), ctx, indent + 1)
            } else {
                val withValue = if (value.isNotBlank()) fieldAttrs + HcAttr("value", value) else fieldAttrs
                HcRender.wrap(el, withValue, "", ctx, indent + 1)
            }
        val labelled = HcRender.labelledControl(node, control, ctx, indent + 1, controlId)
        val wrapperAttrs = listOfNotNull(HcRender.classAttr(listOf(ctx.options.classPrefix + "-field")))
        return HcRender.wrap("div", wrapperAttrs, labelled, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "TextField supporting text and error text become aria-describedby targets on the web and " +
                    "caption views in SwiftUI.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Keyboard type and autocapitalization map approximately; return key labels are declared " +
                    "lost on the web.",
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
                    "min-height:56px;padding:8px 16px;border-radius:4px;" +
                        "background:var(--color-surface-variant);color:var(--color-on-surface)",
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
