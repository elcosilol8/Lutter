package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deepened HTML and CSS emitter for the Conditional component. */
public object HcKindConditional {
    /** Static specification of the Conditional kind. */
    public val spec: HcKindSpec =
        HcKindSpec(
            kind = "Conditional",
            element = "div",
            role = "",
            category = "logic",
            childrenMode = "flow",
            textProp = "",
            variants =
                listOf(
                    HcVariantSpec(
                        value = "if",
                        classSuffix = "is-if",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "ifElse",
                        classSuffix = "is-if-else",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "when",
                        classSuffix = "is-when",
                        css = "",
                    ),
                    HcVariantSpec(
                        value = "visibility",
                        classSuffix = "is-visibility",
                        css = "",
                    ),
                ),
            lossMessages =
                listOf(
                    "Conditional branches need script on the web unless the condition is a literal; the " +
                        "else branch is emitted hidden.",
                    "Conditional view identity changes in SwiftUI can reset state; stable ids are emitted " +
                        "where possible.",
                ),
            props =
                listOf(
                    "condition",
                    "negated",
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
        val conditionValue = HcProps.text(node, "condition")
        if (conditionValue.isNotBlank()) out += HcAttr("data-condition", conditionValue)
        if (HcProps.bool(node, "negated")) out += HcAttr("data-negated", "true")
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
        val condition = HcProps.text(node, "condition")
        val js = HcExpr.transpile(condition)
        val attrs = allAttrs.toMutableList()
        if (js != null) attrs += HcAttr("data-if", js)
        val thenChildren = node.children.filter { it.slot != "else" }
        val elseChildren = node.children.filter { it.slot == "else" }
        val parts = mutableListOf<String>()
        val thenInner = thenChildren.joinToString("\n") { HcDispatch.render(it, ctx, indent + 1) }
        if (thenInner.isNotBlank()) parts += thenInner
        if (elseChildren.isNotEmpty()) {
            val elseInner = elseChildren.joinToString("\n") { HcDispatch.render(it, ctx, indent + 2) }
            parts +=
                HcRender.wrap(
                    "div",
                    listOf(HcAttr("data-else", "true"), HcAttr("hidden")),
                    elseInner,
                    ctx,
                    indent + 1,
                )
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
                "Conditional branches need script on the web unless the condition is a literal; the else " +
                    "branch is emitted hidden.",
            )
        out +=
            HcLoss(
                HcLosses.code(spec.kind, "loss-2"),
                spec.kind,
                "Conditional view identity changes in SwiftUI can reset state; stable ids are emitted where possible.",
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
