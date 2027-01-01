package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Button component. */
public object HcKindButton {
    /** Static specification of the Button kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Button",
            element = "button",
            role = "button",
            category = "input",
            childrenMode = "text",
            textProp = "text",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "filled",
                        classSuffix = "is-filled",
                        css = "background:var(--color-primary);color:var(--color-on-primary)",
                    ),
                    HcVariantSpec(
                        value = "tonal",
                        classSuffix = "is-tonal",
                        css = "background:var(--color-secondary-container)",
                    ),
                    HcVariantSpec(
                        value = "outlined",
                        classSuffix = "is-outlined",
                        css = "border:1px solid var(--color-outline);background:transparent",
                    ),
                    HcVariantSpec(
                        value = "text",
                        classSuffix = "is-text",
                        css = "background:transparent;color:var(--color-primary)",
                    ),
                    HcVariantSpec(
                        value = "elevated",
                        classSuffix = "is-elevated",
                        css = "box-shadow:0 2px 8px rgb(0 0 0 / 0.2)",
                    ),
                    HcVariantSpec(
                        value = "destructive",
                        classSuffix = "is-destructive",
                        css = "background:var(--color-error);color:var(--color-on-error)",
                    ),
                ),
            lossMessages =
                listOf(
                    "Button loading state has no native HTML or SwiftUI equivalent and is emitted as " +
                        "disabled plus aria-busy and a ProgressView label.",
                    "Long-press actions are declared lost in HTML and become contextMenu or " +
                        "longPressGesture in SwiftUI.",
                ),
            props =
                listOf(
                    "variant",
                    "enabled",
                    "onClick",
                    "route",
                    "icon",
                    "loading",
                    "fullWidth",
                    "destructive",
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
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            if (element(node, ctx) in setOf("button", "input", "textarea", "select")) {
                out += HcAttr("disabled")
            }
        }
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
        val iconValue = HcProps.text(node, "icon")
        if (iconValue.isNotBlank()) out += HcAttr("data-icon", iconValue)
        if (HcProps.bool(node, "loading")) {
            out += HcAttr("aria-busy", "true")
            out += HcAttr("disabled")
        }
        if (HcProps.bool(node, "fullWidth")) out += HcAttr("data-full-width", "true")
        if (HcProps.bool(node, "destructive")) out += HcAttr("data-destructive", "true")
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
        if (HcProps.bool(node, "fullWidth")) out += HcDecl("width", "100%")
        if (HcProps.bool(node, "destructive")) {
            out += HcDecl("background", "var(--color-error)")
            out += HcDecl("color", "var(--color-on-error)")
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
        val parts = mutableListOf<String>()
        val icon = HcProps.text(node, "icon")
        if (icon.isNotBlank()) parts += HcRender.iconMarkup(icon, ctx, decorative = true)
        if (HcProps.bool(node, "loading")) {
            parts += "<span class=\"" + ctx.options.classPrefix + "-progress is-circular\" aria-hidden=\"true\"></span>"
        }
        val label = HcRender.textContent(node, "text").ifBlank { HcEscape.text(HcProps.text(node, "label")) }
        if (label.isNotBlank()) parts += "<span>" + label + "</span>"
        val renderedChildren = HcRender.children(node, ctx, indent + 1)
        val inner = if (renderedChildren.isNotBlank()) renderedChildren else parts.joinToString("")
        return HcRender.wrap(el, allAttrs, inner, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Button loading state has no native HTML or SwiftUI equivalent and is emitted as disabled " +
                    "plus aria-busy and a ProgressView label.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Long-press actions are declared lost in HTML and become contextMenu or longPressGesture in SwiftUI.",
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
                    "display:inline-flex;align-items:center;justify-content:center;gap:8px;" +
                        "min-height:40px;padding:0 24px;border:none;border-radius:20px;font-weight:500;cursor:pointer",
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
