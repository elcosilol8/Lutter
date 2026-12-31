package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Dialog component. */
public object HcKindDialog {
    /** Static specification of the Dialog kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Dialog",
            element = "dialog",
            role = "dialog",
            category = "overlay",
            childrenMode = "slots",
            textProp = "title",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "basic",
                        classSuffix = "is-basic",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "alert",
                        classSuffix = "is-alert",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "fullscreen",
                        classSuffix = "is-fullscreen",
                        css = "width:100vw;height:100dvh",
                    ),
                    HcVariantSpec(
                        value = "bottomSheet",
                        classSuffix = "is-bottom-sheet",
                        css = "margin-top:auto",
                    ),
                    HcVariantSpec(
                        value = "sideSheet",
                        classSuffix = "is-side-sheet",
                        css = "margin-left:auto",
                    ),
                ),
            lossMessages =
                listOf(
                    "Dialog becomes an alert or sheet presentation in SwiftUI depending on variant; custom " +
                        "content needs sheet.",
                    "Dialog backdrop dismissal and focus trapping need script on the web beyond the native " +
                        "dialog element.",
                ),
            props =
                listOf(
                    "title",
                    "text",
                    "triggerLabel",
                    "confirmLabel",
                    "dismissLabel",
                    "variant",
                    "dismissible",
                    "open",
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
    ): String = "dialog"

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
        val titleValue = HcProps.text(node, "title")
        if (titleValue.isNotBlank()) out += HcAttr("data-title", titleValue)
        val textValue = HcProps.text(node, "text")
        if (textValue.isNotBlank()) out += HcAttr("data-text", textValue)
        val triggerLabelValue = HcProps.text(node, "triggerLabel")
        if (triggerLabelValue.isNotBlank()) out += HcAttr("data-trigger-label", triggerLabelValue)
        val confirmLabelValue = HcProps.text(node, "confirmLabel")
        if (confirmLabelValue.isNotBlank()) out += HcAttr("data-confirm-label", confirmLabelValue)
        val dismissLabelValue = HcProps.text(node, "dismissLabel")
        if (dismissLabelValue.isNotBlank()) out += HcAttr("data-dismiss-label", dismissLabelValue)
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        out += HcAttr("data-dismissible", HcProps.bool(node, "dismissible", true).toString())
        if (HcProps.bool(node, "open")) out += HcAttr("open")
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
        val dialogId = HcNames.idFor(node, ctx.options.classPrefix) + "-dialog"
        val parts = mutableListOf<String>()
        val trigger = HcProps.text(node, "triggerLabel")
        if (trigger.isNotBlank()) {
            parts += ctx.indent(indent) + "<button type=\"button\" data-dialog-trigger=\"" +
                HcEscape.attr(dialogId) + "\">" + HcEscape.text(trigger) + "</button>"
        }
        val dialogAttrs = allAttrs.toMutableList()
        dialogAttrs.removeAll { it.name == "id" }
        dialogAttrs += HcAttr("id", dialogId)
        dialogAttrs += HcAttr("data-dialog", "true")
        dialogAttrs += HcAttr("aria-labelledby", dialogId + "-title")
        val innerParts = mutableListOf<String>()
        val title = HcProps.text(node, "title")
        if (title.isNotBlank()) {
            innerParts += ctx.indent(indent + 1) + "<h2 id=\"" + HcEscape.attr(dialogId) +
                "-title\">" + HcEscape.text(title) + "</h2>"
        }
        val text = HcProps.text(node, "text")
        if (text.isNotBlank()) {
            innerParts += ctx.indent(indent + 1) + "<p>" + HcEscape.text(text) + "</p>"
        }
        val renderedChildren = HcRender.children(node, ctx, indent + 1)
        if (renderedChildren.isNotBlank()) innerParts += renderedChildren
        val confirm = HcProps.text(node, "confirmLabel")
        val dismiss = HcProps.text(node, "dismissLabel")
        if (confirm.isNotBlank() || dismiss.isNotBlank()) {
            val actions = mutableListOf<String>()
            if (dismiss.isNotBlank()) {
                actions += "<button type=\"button\" data-action=\"dismiss\" formmethod=\"dialog\">" +
                    HcEscape.text(dismiss) + "</button>"
            }
            if (confirm.isNotBlank()) {
                actions += "<button type=\"button\" data-action=\"confirm\">" +
                    HcEscape.text(confirm) + "</button>"
            }
            innerParts += ctx.indent(indent + 1) + "<form method=\"dialog\" class=\"" +
                ctx.options.classPrefix + "-dialog__actions\">" + actions.joinToString("") + "</form>"
        }
        parts += HcRender.wrap(el, dialogAttrs, innerParts.joinToString("\n"), ctx, indent)
        return parts.joinToString("\n")
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Dialog becomes an alert or sheet presentation in SwiftUI depending on variant; custom " +
                    "content needs sheet.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Dialog backdrop dismissal and focus trapping need script on the web beyond the native dialog element.",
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
                    "border:none;border-radius:28px;padding:24px;background:var(--color-surface);" +
                        "color:var(--color-on-surface);max-width:min(560px,92vw)",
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
