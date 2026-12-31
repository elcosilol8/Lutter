package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Translation of layout props into inline style declarations and utility
 * classes. Structural layout lives in the stylesheet under per-kind classes;
 * only node-specific values such as padding, size, colour and elevation are
 * emitted inline so generated pages stay readable and themeable.
 */
public object HtmlLayout {
    /** Kinds whose children lay out along the vertical axis. */
    public val verticalKinds: Set<String> = setOf("Column", "List", "Scroll", "Card", "Scaffold")

    /** Kinds whose children lay out along the horizontal axis. */
    public val horizontalKinds: Set<String> = setOf("Row", "TopBar", "BottomBar", "Tabs", "ListItem", "Chip")

    /** CSS class for a node kind, for example mt-column. */
    public fun kindClass(kind: String): String = "mt-" + HtmlEscaping.kebab(kind)

    /**
     * Classes for a node: the kind class plus state and variant classes
     * derived from props such as variant, selected, disabled and slot.
     */
    public fun classes(node: MtNode): List<String> {
        val out = mutableListOf(kindClass(node.kind))
        val variant = HtmlValues.string(node, "variant")
        if (variant.isNotEmpty()) out += kindClass(node.kind) + "--" + HtmlEscaping.slug(variant)
        val style = HtmlValues.string(node, "style")
        if (style.isNotEmpty() && style != variant) out += "mt-style-" + HtmlEscaping.slug(style)
        if (!HtmlValues.bool(node, "enabled", true)) out += "mt-disabled"
        if (HtmlValues.bool(node, "selected")) out += "mt-selected"
        if (HtmlValues.bool(node, "checked")) out += "mt-checked"
        if (!HtmlValues.bool(node, "visible", true)) out += "mt-hidden"
        node.slot?.let { out += "mt-slot-" + HtmlEscaping.slug(it) }
        val extra = HtmlValues.string(node, "className")
        if (extra.isNotEmpty()) {
            extra
                .split(' ')
                .filter { it.isNotBlank() }
                .forEach { out += HtmlEscaping.cssIdentifier(it) }
        }
        return out.distinct()
    }

    /** Inline style declarations for a node, in a stable property order. */
    public fun styleDeclarations(
        node: MtNode,
        ctx: HtmlRenderContext,
    ): LinkedHashMap<String, String> {
        val decls = LinkedHashMap<String, String>()

        fun put(
            name: String,
            value: String?,
        ) {
            if (!value.isNullOrEmpty()) decls[name] = value
        }
        put("color", HtmlValues.colorCss(node.prop("color")))
        put("background-color", HtmlValues.colorCss(node.prop("background")))
        HtmlValues.fontSizeCss(node)?.let { put("font-size", it) }
        HtmlValues.fontWeightCss(node)?.let { put("font-weight", it) }
        val fontFamily = HtmlValues.string(node, "fontFamily")
        if (fontFamily.isNotEmpty()) {
            HtmlTheme.sanitiseFontFamily(fontFamily)?.let { put("font-family", it) }
        }
        val lineHeight = HtmlValues.number(node, "lineHeight")
        if (lineHeight != null) {
            put("line-height", if (lineHeight > 4.0) HtmlValues.px(lineHeight) else HtmlValues.formatNumber(lineHeight))
        }
        val letterSpacing = HtmlValues.number(node, "letterSpacing")
        if (letterSpacing != null) put("letter-spacing", HtmlValues.px(letterSpacing))
        HtmlValues.textAlignCss(HtmlValues.string(node, "textAlign"))?.let { put("text-align", it) }
        val maxLines = HtmlValues.number(node, "maxLines")?.toInt()
        if (maxLines != null && maxLines > 0) {
            put("display", "-webkit-box")
            put("-webkit-line-clamp", maxLines.toString())
            put("-webkit-box-orient", "vertical")
            put("overflow", "hidden")
        }
        for ((name, value) in HtmlValues.insetDeclarations("padding", node.prop("padding"))) put(name, value)
        for ((name, value) in HtmlValues.insetDeclarations("margin", node.prop("margin"))) put(name, value)
        HtmlValues.lengthCss(node.prop("gap"))?.let { put("gap", it) }
        HtmlValues.lengthCss(node.prop("width"))?.let { put("width", it) }
        HtmlValues.lengthCss(node.prop("height"))?.let { put("height", it) }
        HtmlValues.lengthCss(node.prop("minWidth"))?.let { put("min-width", it) }
        HtmlValues.lengthCss(node.prop("maxWidth"))?.let { put("max-width", it) }
        HtmlValues.lengthCss(node.prop("minHeight"))?.let { put("min-height", it) }
        HtmlValues.lengthCss(node.prop("maxHeight"))?.let { put("max-height", it) }
        if (HtmlValues.bool(node, "fillMaxWidth")) put("width", "100%")
        if (HtmlValues.bool(node, "fillMaxHeight")) put("height", "100%")
        val weight = HtmlValues.number(node, "weight")
        if (weight != null && weight > 0.0) {
            put("flex", HtmlValues.formatNumber(weight) + " 1 0")
            put("min-width", "0")
            put("min-height", "0")
        }
        val flexGrow = HtmlValues.number(node, "flexGrow")
        if (flexGrow != null) put("flex-grow", HtmlValues.formatNumber(flexGrow))
        val flexShrink = HtmlValues.number(node, "flexShrink")
        if (flexShrink != null) put("flex-shrink", HtmlValues.formatNumber(flexShrink))
        val aspect = HtmlValues.number(node, "aspectRatio")
        if (aspect != null && aspect > 0.0) put("aspect-ratio", HtmlValues.formatNumber(aspect) + " / 1")
        val alignment = HtmlValues.string(node, "alignment")
        if (alignment.isNotEmpty()) {
            when (node.kind) {
                in verticalKinds -> {
                    HtmlValues.alignItemsCss(alignment)?.let { put("align-items", it) }
                }

                in horizontalKinds -> {
                    HtmlValues.alignItemsCss(alignment)?.let { put("align-items", it) }
                }

                "Box", "Grid" -> {
                    HtmlValues.alignItemsCss(alignment)?.let { put("align-items", it) }
                    HtmlValues.justifyCss(alignment)?.let { put("justify-items", it) }
                }

                "Text" -> {
                    HtmlValues.textAlignCss(alignment)?.let { put("text-align", it) }
                }

                else -> {
                    HtmlValues.alignItemsCss(alignment)?.let { put("align-self", it) }
                }
            }
        }
        val arrangement = HtmlValues.string(node, "arrangement")
        if (arrangement.isNotEmpty() && (node.kind in verticalKinds || node.kind in horizontalKinds)) {
            HtmlValues.justifyCss(arrangement)?.let { put("justify-content", it) }
        }
        val wrap = HtmlValues.bool(node, "wrap")
        if (wrap && node.kind == "Row") put("flex-wrap", "wrap")
        val corner = HtmlValues.lengthCss(node.prop("cornerRadius"))
        if (corner != null) {
            put("border-radius", corner)
            if (node.kind in setOf("Card", "Image", "Box", "Button", "Chip")) put("overflow", "hidden")
        }
        val elevation = HtmlValues.number(node, "elevation")
        if (elevation != null) {
            HtmlValues.elevationShadow(elevation)?.let { put("box-shadow", it) }
            if (elevation > 0.0) ctx.loss(HtmlLosses.ELEVATION_APPROXIMATED)
        }
        val opacity = HtmlValues.number(node, "opacity")
        if (opacity != null) put("opacity", HtmlValues.formatNumber(opacity.coerceIn(0.0, 1.0)))
        val borderWidth = HtmlValues.lengthCss(node.prop("borderWidth"))
        val borderColor = HtmlValues.colorCss(node.prop("borderColor"))
        if (borderWidth != null || borderColor != null) {
            put("border", (borderWidth ?: "1px") + " solid " + (borderColor ?: "var(--color-outline-variant)"))
        }
        val zIndex = HtmlValues.number(node, "zIndex")?.toInt()
        if (zIndex != null) put("z-index", zIndex.toString())
        if (!HtmlValues.bool(node, "visible", true)) put("display", "none")
        return decls
    }

    /** Style attribute value for a node, or null when no declarations apply. */
    public fun styleAttr(
        node: MtNode,
        ctx: HtmlRenderContext,
    ): String? {
        val decls = styleDeclarations(node, ctx)
        if (decls.isEmpty()) return null
        return decls.entries.joinToString("; ") { (name, value) -> "$name: $value" }
    }

    /** Grid template columns declaration for a Grid node. */
    public fun gridTemplateColumns(node: MtNode): String {
        val columns = HtmlValues.number(node, "columns")?.toInt()
        val minItem = HtmlValues.lengthCss(node.prop("minItemWidth"))
        return when {
            columns != null && columns > 0 -> "repeat($columns, minmax(0, 1fr))"
            minItem != null -> "repeat(auto-fill, minmax(min($minItem, 100%), 1fr))"
            else -> "repeat(auto-fill, minmax(min(160px, 100%), 1fr))"
        }
    }

    /** Flex direction for a Scroll node based on its orientation prop. */
    public fun scrollDirection(node: MtNode): String =
        when (HtmlValues.string(node, "orientation", "vertical").lowercase()) {
            "horizontal", "row" -> "row"
            else -> "column"
        }

    /** Overflow declarations for a Scroll node. */
    public fun scrollOverflow(node: MtNode): Pair<String, String> =
        if (scrollDirection(node) == "row") "overflow-x" to "auto" else "overflow-y" to "auto"

    /**
     * Common attributes every rendered element carries: id, classes, inline
     * style, data-kind for tooling, data-action for click handlers and the
     * accessibility attributes computed by HtmlA11y.
     */
    public fun commonAttrs(
        node: MtNode,
        ctx: HtmlRenderContext,
        extraClasses: List<String> = emptyList(),
        includeId: Boolean = true,
    ): HtmlAttrs {
        val attrs = HtmlAttrs()
        if (includeId) attrs["id"] = ctx.uniqueId(node.id.value)
        attrs["class"] = (classes(node) + extraClasses).distinct().joinToString(" ")
        styleAttr(node, ctx)?.let { attrs["style"] = it }
        attrs["data-kind"] = node.kind
        val action = HtmlValues.string(node, "onClick")
        if (action.isNotEmpty()) attrs["data-action"] = action
        val route = HtmlValues.string(node, "route")
        if (route.isNotEmpty() && node.kind !in setOf("Button", "ListItem", "Chip", "Fab")) {
            attrs["data-route"] = route
        }
        val testTag = HtmlValues.string(node, "testTag")
        if (testTag.isNotEmpty()) attrs["data-testid"] = testTag
        for ((name, value) in HtmlA11y.attributes(node, ctx)) {
            if (name !in attrs) attrs[name] = value
        }
        return attrs
    }

    /** Data attributes describing a binding prop for the generated script. */
    public fun bindingAttrs(
        node: MtNode,
        propName: String,
        attrName: String,
    ): Pair<String, String>? {
        val path = HtmlValues.binding(node, propName) ?: return null
        return attrName to path
    }

    /** True when the node or any descendant carries a click action. */
    public fun hasAction(node: MtNode): Boolean =
        HtmlValues.string(node, "onClick").isNotEmpty() || node.children.any(::hasAction)

    /** Collects every click action name in a subtree, in document order. */
    public fun collectActions(
        node: MtNode,
        into: MutableList<String> = mutableListOf(),
    ): List<String> {
        val action = HtmlValues.string(node, "onClick")
        if (action.isNotEmpty() && action !in into) into += action
        node.children.forEach { collectActions(it, into) }
        return into
    }

    /** Collects every binding path referenced by a subtree. */
    public fun collectBindings(
        node: MtNode,
        into: MutableSet<String> = LinkedHashSet(),
    ): Set<String> {
        for (prop in node.props) collectBindingsInValue(prop.value, into)
        node.children.forEach { collectBindings(it, into) }
        return into
    }

    private fun collectBindingsInValue(
        value: MtValue,
        into: MutableSet<String>,
    ) {
        when (value) {
            is MtValue.Binding -> into += value.path
            is MtValue.ListValue -> value.items.forEach { collectBindingsInValue(it, into) }
            is MtValue.MapValue -> value.entries.values.forEach { collectBindingsInValue(it, into) }
            else -> Unit
        }
    }
}
