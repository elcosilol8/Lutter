package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** Declarations, attributes and state classes shared by every kind. */
public object HcCommon {
    /** Common box, sizing and paint declarations from node props. */
    public fun decls(node: MtNode): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        HcProps.lengthCss(node, "padding")?.let { out += HcDecl("padding", it) }
        HcProps.lengthCss(node, "paddingHorizontal")?.let {
            out += HcDecl("padding-left", it)
            out += HcDecl("padding-right", it)
        }
        HcProps.lengthCss(node, "paddingVertical")?.let {
            out += HcDecl("padding-top", it)
            out += HcDecl("padding-bottom", it)
        }
        HcProps.lengthCss(node, "margin")?.let { out += HcDecl("margin", it) }
        HcProps.lengthCss(node, "width")?.let { out += HcDecl("width", it) }
        HcProps.lengthCss(node, "height")?.let { out += HcDecl("height", it) }
        HcProps.lengthCss(node, "minWidth")?.let { out += HcDecl("min-width", it) }
        HcProps.lengthCss(node, "maxWidth")?.let { out += HcDecl("max-width", it) }
        HcProps.lengthCss(node, "minHeight")?.let { out += HcDecl("min-height", it) }
        HcProps.lengthCss(node, "maxHeight")?.let { out += HcDecl("max-height", it) }
        if (HcProps.bool(node, "fillMaxWidth")) out += HcDecl("width", "100%")
        if (HcProps.bool(node, "fillMaxHeight")) out += HcDecl("height", "100%")
        val fraction = HcProps.num(node, "fillMaxWidthFraction", -1.0)
        if (fraction in 0.0..1.0) out += HcDecl("width", HcValues.percent(fraction))
        HcProps.colorCss(node, "background")?.let { out += HcDecl("background", it) }
        HcProps.colorCss(node, "color")?.let { out += HcDecl("color", it) }
        HcProps.lengthCss(node, "cornerRadius")?.let { out += HcDecl("border-radius", it) }
        if (HcProps.has(node, "elevation")) {
            out += HcDecl("box-shadow", HcValues.shadow(HcProps.num(node, "elevation")))
        }
        if (HcProps.has(node, "opacity")) {
            out += HcDecl("opacity", HcValues.number(HcProps.num(node, "opacity", 1.0).coerceIn(0.0, 1.0)))
        }
        if (HcProps.has(node, "visible") && !HcProps.bool(node, "visible", true)) {
            out += HcDecl("display", "none")
        }
        val weight = HcProps.num(node, "weight", -1.0)
        if (weight > 0.0) out += HcDecl("flex", HcValues.number(weight) + " 1 0%")
        if (HcProps.bool(node, "clip")) out += HcDecl("overflow", "hidden")
        val zIndex = HcProps.int(node, "zIndex", Int.MIN_VALUE)
        if (zIndex != Int.MIN_VALUE) out += HcDecl("z-index", zIndex.toString())
        return out
    }

    /** Common attributes: id, test tag, bindings and data props. */
    public fun attrs(
        node: MtNode,
        ctx: HcContext,
    ): List<HcAttr> {
        val out = mutableListOf<HcAttr>()
        out += HcAttr("id", ctx.uniqueId(HcNames.idFor(node, ctx.options.classPrefix)))
        val testTag = HcProps.text(node, "testTag")
        if (testTag.isNotBlank()) out += HcAttr("data-testid", testTag)
        for (prop in node.props) {
            val binding = prop.value as? MtValue.Binding
            if (binding != null) {
                out += HcAttr("data-bind-" + HcNames.kebab(prop.name), binding.path)
            }
            val token = prop.value as? MtValue.TokenRef
            if (token != null) {
                out += HcAttr("data-token-" + HcNames.kebab(prop.name), token.name)
            }
        }
        val route = HcProps.text(node, "route")
        if (route.isNotBlank() && node.kind !in setOf("Button", "ListItem", "Card", "Chip", "Fab")) {
            out += HcAttr("data-route", route)
        }
        return out
    }

    /** State classes derived from enabled, selected, checked and visible. */
    public fun stateClasses(node: MtNode): List<String> {
        val out = mutableListOf<String>()
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            out += HcNames.stateClass("disabled")
        }
        if (HcProps.bool(node, "selected")) out += HcNames.stateClass("selected")
        if (HcProps.bool(node, "checked")) out += HcNames.stateClass("checked")
        if (HcProps.bool(node, "loading")) out += HcNames.stateClass("loading")
        if (HcProps.bool(node, "expanded")) out += HcNames.stateClass("expanded")
        if (HcProps.has(node, "visible") && !HcProps.bool(node, "visible", true)) {
            out += HcNames.stateClass("hidden")
        }
        return out
    }

    /** Inline style text for declarations, used for per-node overrides. */
    public fun inlineStyle(decls: List<HcDecl>): String = decls.joinToString(" ") { it.render() }

    /** Merges declaration lists, later entries winning per property. */
    public fun mergeDecls(vararg lists: List<HcDecl>): List<HcDecl> {
        val byProperty = linkedMapOf<String, HcDecl>()
        for (list in lists) for (decl in list) byProperty[decl.property] = decl
        return byProperty.values.toList()
    }

    /** Removes duplicate attributes keeping the first occurrence. */
    public fun dedupeAttrs(attrs: List<HcAttr>): List<HcAttr> {
        val seen = mutableSetOf<String>()
        return attrs.filter { seen.add(it.name) }
    }
}
