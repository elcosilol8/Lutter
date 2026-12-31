
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Common layout attribute construction for Android views.
 *
 * Default layout width for a node kind when nothing is declared.
 */
internal fun androidDefaultWidth(node: MtNode): String =
    when (node.kind) {
        "Column", "Row", "Box", "Card", "List", "ListItem", "TopBar", "BottomBar",
        "Tabs", "Scaffold", "Scroll", "Grid", "TextField", "Slider", "Progress",
        "Divider", "Repeat", "Conditional", "ComponentInstance",
        -> "match_parent"

        else -> "wrap_content"
    }

/** Default layout height for a node kind when nothing is declared. */
internal fun androidDefaultHeight(node: MtNode): String =
    when (node.kind) {
        "Scaffold", "Scroll", "List", "Grid", "Repeat" -> "match_parent"
        "Divider" -> "1dp"
        else -> "wrap_content"
    }

/** Layout width attribute value from size properties. */
internal fun androidLayoutWidth(
    node: MtNode,
    ctx: AndroidEmitContext,
): String {
    val fill = node.prop("fillMaxWidth")
    if (fill is MtValue.Bool && fill.value) return "match_parent"
    if (fill is MtValue.Number && fill.value >= 1.0) return "match_parent"
    val width = androidDimenAttr(node, ctx, "width")
    if (width != null) return width
    val size = androidDimenAttr(node, ctx, "size")
    if (size != null && node.kind in setOf("Icon", "Avatar", "Fab", "Spacer", "Progress")) return size
    val weight = node.androidNumberProp("weight")
    if (weight != null && weight > 0 && ctx.orientationStack.lastOrNull() == "horizontal") {
        return "0dp"
    }
    return androidDefaultWidth(node)
}

/** Layout height attribute value from size properties. */
internal fun androidLayoutHeight(
    node: MtNode,
    ctx: AndroidEmitContext,
): String {
    val fill = node.prop("fillMaxHeight")
    if (fill is MtValue.Bool && fill.value) return "match_parent"
    if (fill is MtValue.Number && fill.value >= 1.0) return "match_parent"
    val height = androidDimenAttr(node, ctx, "height")
    if (height != null) return height
    val size = androidDimenAttr(node, ctx, "size")
    if (size != null && node.kind in setOf("Icon", "Avatar", "Fab", "Spacer", "Progress")) return size
    val weight = node.androidNumberProp("weight")
    if (weight != null && weight > 0 && ctx.orientationStack.lastOrNull() == "vertical") {
        return "0dp"
    }
    return androidDefaultHeight(node)
}

/**
 * Common attributes shared by every generated view: identifier, size, margin,
 * padding, background, visibility, enabled state and accessibility.
 *
 * The identifier is allocated here and registered for the Kotlin binding, so
 * callers pass the view class that the binding should expose.
 */
internal fun androidCommonAttrs(
    node: MtNode,
    ctx: AndroidEmitContext,
    viewClass: String,
    register: Boolean = true,
    includePadding: Boolean = true,
    includeBackground: Boolean = true,
): List<AndroidXmlAttribute> {
    val attributes = mutableListOf<AndroidXmlAttribute>()
    if (ctx.rootPending) {
        attributes.addAll(androidLayoutNamespaces())
        ctx.rootPending = false
    }
    val id = ctx.viewId(node)
    attributes.add(androidAttr("android:id", "@+id/$id"))
    if (register) ctx.registerView(id, viewClass, node)
    attributes.add(androidAttr("android:layout_width", androidLayoutWidth(node, ctx)))
    attributes.add(androidAttr("android:layout_height", androidLayoutHeight(node, ctx)))
    attributes.addAll(androidMarginAttrs(node, ctx))
    if (includePadding) attributes.addAll(androidPaddingAttrs(node, ctx))
    val weight = node.androidNumberProp("weight")
    if (weight != null && weight > 0) {
        attributes.add(androidAttr("android:layout_weight", androidFormatNumber(weight)))
    }
    val gravity = androidGravityAttr(node, "layoutGravity")
    if (gravity != null) {
        attributes.add(androidAttr("android:layout_gravity", gravity))
    }
    if (includeBackground) {
        val background = androidColorAttr(node, ctx, "background", "backgroundColor")
        if (background != null &&
            node.kind !in
            setOf(
                "Card",
                "Button",
                "Chip",
                "Fab",
                "TopBar",
                "BottomBar",
                "TextField",
            )
        ) {
            attributes.add(androidAttr("android:background", background))
        }
    }
    val visible = node.androidBoolProp("visible")
    if (visible == false && node.kind != "Dialog") {
        attributes.add(androidAttr("android:visibility", "gone"))
    }
    val enabled = node.androidBoolProp("enabled")
    if (enabled == false) {
        attributes.add(androidAttr("android:enabled", "false"))
    }
    val alpha = node.androidNumberProp("alpha")
    if (alpha != null) {
        attributes.add(
            androidAttr("android:alpha", androidFormatNumber(alpha.coerceIn(0.0, 1.0))),
        )
    }
    val elevation = node.androidNumberProp("elevation")
    if (elevation != null && node.kind !in setOf("Card", "Fab", "Button", "TopBar")) {
        attributes.add(androidAttr("android:elevation", androidDp(elevation)))
    }
    val description = androidTextAttr(node, ctx, "contentDescription")
    if (description != null) {
        attributes.add(androidAttr("android:contentDescription", description))
    }
    if (node.androidFirstText("onClick", "route") != null &&
        node.kind in setOf("Box", "Card", "Image", "Icon", "Text", "ListItem", "Avatar", "Row", "Column")
    ) {
        attributes.add(androidAttr("android:clickable", "true"))
        attributes.add(androidAttr("android:focusable", "true"))
        attributes.add(androidAttr("android:foreground", "?attr/selectableItemBackground"))
    }
    val testTag = node.androidFirstText("testTag")
    if (testTag != null) {
        attributes.add(androidAttr("android:tag", testTag))
    }
    ctx.pendingMarginTop = 0.0
    ctx.pendingMarginStart = 0.0
    return attributes
}

/** Margin attributes from margin insets plus pending gap spacing. */
internal fun androidMarginAttrs(
    node: MtNode,
    ctx: AndroidEmitContext,
): List<AndroidXmlAttribute> {
    val insets = androidInsetsOf(node.prop("margin"))
    val attributes = mutableListOf<AndroidXmlAttribute>()
    if (insets.token != null) {
        attributes.add(
            androidAttr("android:layout_margin", ctx.resources.tokenDimenRef(insets.token)),
        )
        return attributes
    }
    if (insets.all != null) {
        attributes.add(androidAttr("android:layout_margin", androidDp(insets.all)))
        return attributes
    }
    val start = (insets.start ?: 0.0) + ctx.pendingMarginStart
    val top = (insets.top ?: 0.0) + ctx.pendingMarginTop
    if (start != 0.0) {
        attributes.add(androidAttr("android:layout_marginStart", androidDp(start)))
    }
    if (top != 0.0) {
        attributes.add(androidAttr("android:layout_marginTop", androidDp(top)))
    }
    if (insets.end != null && insets.end != 0.0) {
        attributes.add(androidAttr("android:layout_marginEnd", androidDp(insets.end)))
    }
    if (insets.bottom != null && insets.bottom != 0.0) {
        attributes.add(androidAttr("android:layout_marginBottom", androidDp(insets.bottom)))
    }
    return attributes
}

/** Padding attributes from padding insets. */
internal fun androidPaddingAttrs(
    node: MtNode,
    ctx: AndroidEmitContext,
): List<AndroidXmlAttribute> {
    val insets = androidInsetsOf(node.prop("padding"))
    val attributes = mutableListOf<AndroidXmlAttribute>()
    if (insets.token != null) {
        attributes.add(androidAttr("android:padding", ctx.resources.tokenDimenRef(insets.token)))
        return attributes
    }
    if (insets.all != null) {
        attributes.add(androidAttr("android:padding", androidDp(insets.all)))
        return attributes
    }
    if (insets.start != null) {
        attributes.add(androidAttr("android:paddingStart", androidDp(insets.start)))
    }
    if (insets.top != null) {
        attributes.add(androidAttr("android:paddingTop", androidDp(insets.top)))
    }
    if (insets.end != null) {
        attributes.add(androidAttr("android:paddingEnd", androidDp(insets.end)))
    }
    if (insets.bottom != null) {
        attributes.add(androidAttr("android:paddingBottom", androidDp(insets.bottom)))
    }
    return attributes
}

/** Text appearance and typography attributes for text bearing views. */
internal fun androidTextAttrs(
    node: MtNode,
    ctx: AndroidEmitContext,
    defaultAppearance: String? = null,
): List<AndroidXmlAttribute> {
    val attributes = mutableListOf<AndroidXmlAttribute>()
    val styleToken = node.prop("textStyle") as? MtValue.TokenRef
    val appearance =
        styleToken?.let {
            androidTextAppearances[androidCatalogKey(it.name.substringAfterLast('.'))]
        } ?: defaultAppearance
    if (appearance != null) {
        attributes.add(androidAttr("android:textAppearance", appearance))
    }
    val color = androidColorAttr(node, ctx, "color")
    if (color != null) attributes.add(androidAttr("android:textColor", color))
    val fontSize = node.androidNumberProp("fontSize")
    if (fontSize != null) {
        attributes.add(androidAttr("android:textSize", androidSp(fontSize)))
    }
    val textStyle = androidTextStyleAttr(node)
    if (textStyle != null) {
        attributes.add(androidAttr("android:textStyle", textStyle.first))
        if (textStyle.second != null) {
            attributes.add(androidAttr("android:fontFamily", textStyle.second!!))
        }
    }
    val align = node.androidFirstText("textAlign", "alignment")
    if (align != null && node.kind == "Text") {
        val gravity = androidTextGravities[androidCatalogKey(align)]
        if (gravity != null) attributes.add(androidAttr("android:gravity", gravity))
    }
    val maxLines = node.androidNumberProp("maxLines")?.toInt()
    if (maxLines != null && maxLines > 0) {
        attributes.add(androidAttr("android:maxLines", maxLines.toString()))
        val overflow = androidCatalogKey(node.androidFirstText("overflow") ?: "ellipsis")
        if (overflow == "ellipsis") {
            attributes.add(androidAttr("android:ellipsize", "end"))
        }
    }
    if (node.androidBoolProp("singleLine") == true) {
        attributes.add(androidAttr("android:singleLine", "true"))
    }
    val lineHeight = node.androidNumberProp("lineHeight")
    if (lineHeight != null) {
        attributes.add(androidAttr("android:lineHeight", androidSp(lineHeight)))
    }
    val letterSpacing = node.androidNumberProp("letterSpacing")
    if (letterSpacing != null) {
        val em = if ((fontSize ?: 0.0) > 0) letterSpacing / (fontSize ?: 1.0) else letterSpacing
        attributes.add(androidAttr("android:letterSpacing", androidFormatNumber(em)))
    }
    return attributes
}

/** Minimum touch target attributes for interactive views. */
internal fun androidTouchTargetAttrs(node: MtNode): List<AndroidXmlAttribute> {
    if (node.kind !in setOf("Button", "Chip", "Icon", "Switch", "Checkbox", "Fab")) {
        return emptyList()
    }
    val attributes = mutableListOf<AndroidXmlAttribute>()
    if (node.androidNumberProp("width") == null && node.androidNumberProp("size") == null) {
        attributes.add(androidAttr("android:minWidth", "48dp"))
    }
    if (node.androidNumberProp("height") == null && node.androidNumberProp("size") == null) {
        attributes.add(androidAttr("android:minHeight", "48dp"))
    }
    return attributes
}
