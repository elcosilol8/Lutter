package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Avatar component. */
public object HcKindAvatar {
    /** Static specification of the Avatar kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Avatar",
            element = "span",
            role = "img",
            category = "content",
            childrenMode = "none",
            textProp = "label",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "small",
                        classSuffix = "is-small",
                        css = "width:32px;height:32px",
                    ),
                    HcVariantSpec(
                        value = "medium",
                        classSuffix = "is-medium",
                        css = "width:48px;height:48px",
                    ),
                    HcVariantSpec(
                        value = "large",
                        classSuffix = "is-large",
                        css = "width:72px;height:72px",
                    ),
                    HcVariantSpec(
                        value = "square",
                        classSuffix = "is-square",
                        css = "border-radius:12px",
                    ),
                    HcVariantSpec(
                        value = "withBadge",
                        classSuffix = "is-with-badge",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "initials",
                        classSuffix = "is-initials",
                        css = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Avatar presence badge positioning is approximated in both targets.",
                    "Avatar image fallback to initials needs script on the web and conditional views in SwiftUI.",
                ),
            props =
                listOf(
                    "label",
                    "src",
                    "size",
                    "variant",
                    "badge",
                    "color",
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
    ): String = if (HcProps.text(node, "src").isNotBlank()) "span" else "span"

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
        val src = HcProps.text(node, "src")
        if (src.isNotBlank()) out += HcAttr("src", HcEscape.safeUrl(src, ""))
        if (HcProps.has(node, "size")) {
            out += HcAttr("data-size", HcValues.number(HcProps.num(node, "size")))
        }
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        val badgeValue = HcProps.text(node, "badge")
        if (badgeValue.isNotBlank()) out += HcAttr("data-badge", badgeValue)
        HcProps.colorCss(node, "color")?.let { out += HcAttr("data-color", it) }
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
        val size = HcProps.num(node, "size", 0.0)
        if (size > 0.0) {
            out += HcDecl("width", HcValues.px(size))
            out += HcDecl("height", HcValues.px(size))
        }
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
        val src = HcProps.text(node, "src")
        val inner =
            if (src.isNotBlank()) {
                val imgAttrs =
                    listOf(
                        HcAttr("src", HcEscape.safeUrl(src, "")),
                        HcAttr("alt", ""),
                        HcAttr("loading", "lazy"),
                    )
                HcRender.wrap("img", imgAttrs, "", ctx, indent + 1)
            } else {
                ctx.indent(indent + 1) + "<span aria-hidden=\"true\">" +
                    HcEscape.text(initials(HcProps.text(node, "label"))) + "</span>"
            }
        val badge = HcProps.text(node, "badge")
        val withBadge =
            if (badge.isBlank()) {
                inner
            } else {
                inner + "\n" + ctx.indent(indent + 1) + "<span class=\"" +
                    ctx.options.classPrefix + "-badge\">" + HcEscape.text(badge) + "</span>"
            }
        return HcRender.wrap(el, allAttrs, withBadge, ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Avatar presence badge positioning is approximated in both targets.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Avatar image fallback to initials needs script on the web and conditional views in SwiftUI.",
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

    /** Initials derived from a display name for avatar fallback. */
    public fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().first().toString() + parts.last().first()).uppercase()
        }
    }

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls(
                    "display:inline-flex;align-items:center;justify-content:center;border-radius:50%;" +
                        "background:var(--color-primary-container);" +
                        "color:var(--color-on-primary-container);font-weight:600;position:relative;overflow:hidden",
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
