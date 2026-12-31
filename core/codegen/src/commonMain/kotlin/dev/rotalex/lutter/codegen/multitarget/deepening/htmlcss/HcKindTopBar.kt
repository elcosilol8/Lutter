package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the TopBar component. */
public object HcKindTopBar {
    /** Static specification of the TopBar kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "TopBar",
            element = "header",
            role = "banner",
            category = "navigation",
            childrenMode = "slots",
            textProp = "title",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "small",
                        classSuffix = "is-small",
                        css = "min-height:56px",
                    ),
                    HcVariantSpec(
                        value = "medium",
                        classSuffix = "is-medium",
                        css = "min-height:112px",
                    ),
                    HcVariantSpec(
                        value = "large",
                        classSuffix = "is-large",
                        css = "min-height:152px",
                    ),
                    HcVariantSpec(
                        value = "centered",
                        classSuffix = "is-centered",
                        css = "justify-content:center",
                    ),
                    HcVariantSpec(
                        value = "transparent",
                        classSuffix = "is-transparent",
                        css = "background:transparent",
                    ),
                    HcVariantSpec(
                        value = "elevated",
                        classSuffix = "is-elevated",
                        css = "box-shadow:0 2px 8px rgb(0 0 0 / 0.16)",
                    ),
                ),
            lossMessages =
                listOf(
                    "TopBar collapsing behavior on scroll is declared lost in static HTML and approximated " +
                        "with navigationBarTitleDisplayMode in SwiftUI.",
                    "TopBar becomes a toolbar in SwiftUI; custom backgrounds need toolbarBackground.",
                ),
            props =
                listOf(
                    "title",
                    "subtitle",
                    "navigationIcon",
                    "centered",
                    "elevated",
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
    ): String = "header"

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
        val subtitleValue = HcProps.text(node, "subtitle")
        if (subtitleValue.isNotBlank()) out += HcAttr("data-subtitle", subtitleValue)
        val navigationIconValue = HcProps.text(node, "navigationIcon")
        if (navigationIconValue.isNotBlank()) out += HcAttr("data-navigation-icon", navigationIconValue)
        if (HcProps.bool(node, "centered")) out += HcAttr("data-centered", "true")
        if (HcProps.bool(node, "elevated")) out += HcAttr("data-elevated", "true")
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
        val parts = mutableListOf<String>()
        val navigationIcon = HcProps.text(node, "navigationIcon")
        if (navigationIcon.isNotBlank()) {
            parts += ctx.indent(indent + 1) + "<button type=\"button\" data-action=\"navigate\" aria-label=\"Back\">" +
                HcRender.iconMarkup(navigationIcon, ctx, decorative = true) + "</button>"
        }
        val title = HcProps.text(node, "title")
        if (title.isNotBlank()) {
            val level = ctx.headingDepth.coerceIn(1, 6)
            parts += ctx.indent(indent + 1) + "<h" + level + " class=\"" +
                ctx.options.classPrefix + "-top-bar__title\">" + HcEscape.text(title) + "</h" + level + ">"
        }
        val subtitle = HcProps.text(node, "subtitle")
        if (subtitle.isNotBlank()) {
            parts += ctx.indent(indent + 1) + "<p class=\"" + ctx.options.classPrefix +
                "-top-bar__subtitle\">" + HcEscape.text(subtitle) + "</p>"
        }
        val actions = HcRender.slotChildren(node, "actions", ctx, indent + 1)
        if (actions.isNotBlank()) parts += actions
        val rest =
            node.children
                .filter { it.slot != "actions" }
                .joinToString("\n") { HcDispatch.render(it, ctx, indent + 1) }
        if (rest.isNotBlank()) parts += rest
        return HcRender.wrap(el, allAttrs, parts.joinToString("\n"), ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "TopBar collapsing behavior on scroll is declared lost in static HTML and approximated with " +
                    "navigationBarTitleDisplayMode in SwiftUI.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "TopBar becomes a toolbar in SwiftUI; custom backgrounds need toolbarBackground.",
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
                    "display:flex;align-items:center;gap:16px;min-height:64px;padding:0 " +
                        "16px;background:var(--color-surface);color:var(--color-on-surface)",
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
