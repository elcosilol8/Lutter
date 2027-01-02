package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Scaffold component. */
public object HcKindScaffold {
    /** Static specification of the Scaffold kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Scaffold",
            element = "div",
            role = "",
            category = "navigation",
            childrenMode = "slots",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "plain",
                        classSuffix = "is-plain",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "withTopBar",
                        classSuffix = "is-with-top-bar",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "withBottomBar",
                        classSuffix = "is-with-bottom-bar",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "withFab",
                        classSuffix = "is-with-fab",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "drawer",
                        classSuffix = "is-drawer",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "rail",
                        classSuffix = "is-rail",
                        css = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Scaffold drawer becomes NavigationSplitView in SwiftUI on regular width and a sheet on " +
                        "compact width.",
                    "Scaffold snackbar host is declared lost in static HTML and needs an overlay in SwiftUI.",
                ),
            props =
                listOf(
                    "variant",
                    "topBarTitle",
                    "drawerLabel",
                    "contentPadding",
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
        val variantValue = HcProps.text(node, "variant")
        if (variantValue.isNotBlank()) out += HcAttr("data-variant", variantValue)
        val topBarTitleValue = HcProps.text(node, "topBarTitle")
        if (topBarTitleValue.isNotBlank()) out += HcAttr("data-top-bar-title", topBarTitleValue)
        val drawerLabelValue = HcProps.text(node, "drawerLabel")
        if (drawerLabelValue.isNotBlank()) out += HcAttr("data-drawer-label", drawerLabelValue)
        if (HcProps.has(node, "contentPadding")) {
            out += HcAttr("data-content-padding", HcValues.number(HcProps.num(node, "contentPadding")))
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
        if (HcProps.has(node, "contentPadding")) {
            out += HcDecl("padding", HcValues.px(HcProps.num(node, "contentPadding")))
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
        val topBar = HcRender.slotChildren(node, "topBar", ctx, indent + 1)
        if (topBar.isNotBlank()) parts += topBar
        val drawer = HcRender.slotChildren(node, "drawer", ctx, indent + 1)
        if (drawer.isNotBlank()) {
            parts +=
                HcRender.wrap(
                    "aside",
                    listOfNotNull(
                        HcRender.classAttr(
                            listOf(ctx.options.classPrefix + "-scaffold__drawer"),
                        ),
                    ),
                    drawer,
                    ctx,
                    indent + 1,
                )
        }
        val content =
            node.children
                .filter { it.slot == null || it.slot == "content" }
                .joinToString("\n") { HcDispatch.render(it, ctx, indent + 2) }
        val mainAttrs =
            listOfNotNull(
                HcAttr("id", "main"),
                HcRender.classAttr(listOf(ctx.options.classPrefix + "-scaffold__content")),
            )
        parts += HcRender.wrap("main", mainAttrs, content, ctx, indent + 1)
        val fab = HcRender.slotChildren(node, "fab", ctx, indent + 1)
        if (fab.isNotBlank()) parts += fab
        val bottomBar = HcRender.slotChildren(node, "bottomBar", ctx, indent + 1)
        if (bottomBar.isNotBlank()) parts += bottomBar
        val footer = HcRender.slotChildren(node, "footer", ctx, indent + 1)
        if (footer.isNotBlank()) parts += footer
        return HcRender.wrap(el, allAttrs, parts.joinToString("\n"), ctx, indent)
    }

    /** Declared losses triggered by this node. */
    public fun losses(node: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-1"),
                spec.kind,
                "Scaffold drawer becomes NavigationSplitView in SwiftUI on regular width and a sheet on compact width.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Scaffold snackbar host is declared lost in static HTML and needs an overlay in SwiftUI.",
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

    /** Slot names present on a scaffold node. */
    public fun presentSlots(node: MtNode): List<String> = node.childSlots()

    /** Stylesheet rules for the base class and every variant. */
    public fun cssRules(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        val base =
            HcCssEngine.Rule(
                "." + HcNames.className(spec.kind, prefix),
                HcCssEngine.parseDecls(
                    "display:flex;flex-direction:column;min-height:100dvh;" +
                        "background:var(--color-background);color:var(--color-on-background)",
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
