
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Layout, container and collection node emission for Android XML.
 *
 * Emits a vertical linear layout.
 */
internal fun emitAndroidColumn(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.LinearLayout").toMutableList()
    attributes.add(androidAttr("android:orientation", "vertical"))
    androidStackGravity(node, "vertical")?.let {
        attributes.add(androidAttr("android:gravity", it))
    }
    val children = emitAndroidStackChildren(node, ctx, level + 1, "vertical")
    return androidXmlElement(level, "LinearLayout", attributes, children)
}

/** Emits a horizontal linear layout. */
internal fun emitAndroidRow(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.LinearLayout").toMutableList()
    attributes.add(androidAttr("android:orientation", "horizontal"))
    androidStackGravity(node, "horizontal")?.let {
        attributes.add(androidAttr("android:gravity", it))
    }
    val children = emitAndroidStackChildren(node, ctx, level + 1, "horizontal")
    return androidXmlElement(level, "LinearLayout", attributes, children)
}

/** Emits a frame layout with overlapping children. */
internal fun emitAndroidBox(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.FrameLayout").toMutableList()
    androidGravityAttr(node, "alignment", "contentAlignment")?.let {
        attributes.add(androidAttr("android:foregroundGravity", it))
    }
    val alignment = androidGravityAttr(node, "alignment", "contentAlignment")
    val children =
        node.androidSlotChildren("content").map { child ->
            if (alignment != null && child.androidFirstText("layoutGravity") == null) {
                child.copy(props = child.props + MtProp("layoutGravity", MtValue.Text(alignment)))
            } else {
                child
            }
        }
    return androidXmlElement(
        level,
        "FrameLayout",
        attributes,
        emitAndroidChildList(children, ctx, level + 1),
    )
}

/** Emits a Material card with an inner vertical stack. */
internal fun emitAndroidCard(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val variant = androidCatalogKey(node.androidFirstText("variant") ?: "elevated")
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.card.MaterialCardView",
            includePadding = false,
        ).toMutableList()
    val style =
        when (variant) {
            "outlined" -> "@style/Widget.Material3.CardView.Outlined"
            "filled" -> "@style/Widget.Material3.CardView.Filled"
            else -> "@style/Widget.Material3.CardView.Elevated"
        }
    attributes.add(androidAttr("style", style))
    val radius = androidDimenAttr(node, ctx, "cornerRadius", "radius")
    if (radius != null) attributes.add(androidAttr("app:cardCornerRadius", radius))
    val elevation = node.androidNumberProp("elevation")
    if (elevation != null) {
        attributes.add(androidAttr("app:cardElevation", androidDp(elevation)))
    }
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) {
        attributes.add(androidAttr("app:cardBackgroundColor", background))
    }
    val borderWidth = androidDimenAttr(node, ctx, "borderWidth")
    if (borderWidth != null) attributes.add(androidAttr("app:strokeWidth", borderWidth))
    val borderColor = androidColorAttr(node, ctx, "borderColor")
    if (borderColor != null) attributes.add(androidAttr("app:strokeColor", borderColor))
    if (node.androidBoolProp("checked") == true || node.androidBoolProp("selected") == true) {
        attributes.add(androidAttr("android:checkable", "true"))
        attributes.add(androidAttr("android:checked", "true"))
    }
    val inner = mutableListOf<String>()
    val title = node.androidFirstText("title")
    if (title != null) {
        val titleNode =
            MtNode(
                MtId(node.id.value + "_title"),
                "Text",
                listOf(
                    MtProp("text", MtValue.Text(title)),
                    MtProp("textStyle", MtValue.TokenRef("titleMedium")),
                ),
            )
        inner.addAll(emitAndroidText(titleNode, ctx, level + 2))
    }
    inner.addAll(emitAndroidStackChildren(node, ctx, level + 2, "vertical"))
    val stackAttributes = mutableListOf<AndroidXmlAttribute>()
    stackAttributes.add(androidAttr("android:layout_width", "match_parent"))
    stackAttributes.add(androidAttr("android:layout_height", "wrap_content"))
    stackAttributes.add(androidAttr("android:orientation", "vertical"))
    stackAttributes.addAll(androidPaddingAttrs(node, ctx))
    val stack = androidXmlElement(level + 1, "LinearLayout", stackAttributes, inner)
    return androidXmlElement(
        level,
        "com.google.android.material.card.MaterialCardView",
        attributes,
        stack,
    )
}

/** Emits a recycling list for bound items or a stack for static children. */
internal fun emitAndroidList(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val items = node.prop("items")
    val horizontal = androidCatalogKey(node.androidFirstText("orientation", "direction") ?: "") == "horizontal"
    if (items == null && node.children.isNotEmpty()) {
        return if (horizontal) emitAndroidRow(node, ctx, level) else emitAndroidColumn(node, ctx, level)
    }
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "androidx.recyclerview.widget.RecyclerView",
        ).toMutableList()
    attributes.add(
        androidAttr(
            "app:layoutManager",
            "androidx.recyclerview.widget.LinearLayoutManager",
        ),
    )
    attributes.add(
        androidAttr("android:orientation", if (horizontal) "horizontal" else "vertical"),
    )
    attributes.add(androidAttr("android:clipToPadding", "false"))
    registerAndroidItemLayout(node, ctx, "list")
    return androidXmlElement(
        level,
        "androidx.recyclerview.widget.RecyclerView",
        attributes,
    )
}

/** Emits a list item row with leading, headline, supporting and trailing. */
internal fun emitAndroidListItem(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.LinearLayout").toMutableList()
    attributes.add(androidAttr("android:orientation", "horizontal"))
    attributes.add(androidAttr("android:gravity", "center_vertical"))
    attributes.add(androidAttr("android:minHeight", "56dp"))
    if (node.androidFirstText("onClick", "route") == null) {
        attributes.add(androidAttr("android:background", "?attr/selectableItemBackground"))
        attributes.add(androidAttr("android:clickable", "true"))
        attributes.add(androidAttr("android:focusable", "true"))
    }
    val children = mutableListOf<String>()
    val leading = node.androidSlotChildren("leading")
    val leadingIcon = node.androidFirstText("leadingIcon", "icon")
    if (leading.isNotEmpty()) {
        children.addAll(emitAndroidChildList(leading, ctx, level + 1))
    } else if (leadingIcon != null) {
        val iconNode =
            MtNode(
                MtId(node.id.value + "_leading"),
                "Icon",
                listOf(MtProp("icon", MtValue.Text(leadingIcon)), MtProp("size", MtValue.Number(24.0))),
            )
        children.addAll(emitAndroidIcon(iconNode, ctx, level + 1))
    }
    val texts = mutableListOf<String>()
    val headlineNode =
        MtNode(
            MtId(node.id.value + "_headline"),
            "Text",
            listOf(
                MtProp(
                    "text",
                    node.prop("headline") ?: node.prop("title") ?: node.prop("text")
                        ?: node.prop("label") ?: MtValue.Text(""),
                ),
                MtProp("textStyle", MtValue.TokenRef("bodyLarge")),
            ),
        )
    texts.addAll(emitAndroidText(headlineNode, ctx, level + 2))
    val supporting = node.prop("supportingText") ?: node.prop("subtitle")
    if (supporting != null) {
        val supportingNode =
            MtNode(
                MtId(node.id.value + "_supporting"),
                "Text",
                listOf(
                    MtProp("text", supporting),
                    MtProp("textStyle", MtValue.TokenRef("bodyMedium")),
                    MtProp("color", MtValue.TokenRef("onSurfaceVariant")),
                ),
            )
        texts.addAll(emitAndroidText(supportingNode, ctx, level + 2))
    }
    val textStackAttributes =
        listOf(
            androidAttr("android:layout_width", "0dp"),
            androidAttr("android:layout_height", "wrap_content"),
            androidAttr("android:layout_weight", "1"),
            androidAttr("android:orientation", "vertical"),
        )
    children.addAll(androidXmlElement(level + 1, "LinearLayout", textStackAttributes, texts))
    val trailing = node.androidSlotChildren("trailing")
    val trailingIcon = node.androidFirstText("trailingIcon")
    if (trailing.isNotEmpty()) {
        children.addAll(emitAndroidChildList(trailing, ctx, level + 1))
    } else if (trailingIcon != null) {
        val iconNode =
            MtNode(
                MtId(node.id.value + "_trailing"),
                "Icon",
                listOf(MtProp("icon", MtValue.Text(trailingIcon)), MtProp("size", MtValue.Number(24.0))),
            )
        children.addAll(emitAndroidIcon(iconNode, ctx, level + 1))
    }
    children.addAll(emitAndroidChildren(node, ctx, level + 1, "content"))
    return androidXmlElement(level, "LinearLayout", attributes, children)
}

/** Emits a coordinator layout scaffold with app bar, content and fab. */
internal fun emitAndroidScaffold(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "androidx.coordinatorlayout.widget.CoordinatorLayout",
        ).toMutableList()
    if (node.androidBoolProp("fillMaxHeight") == null && node.androidNumberProp("height") == null) {
        val index = attributes.indexOfFirst { it.name == "android:layout_height" }
        if (index >= 0) {
            attributes[index] = androidAttr("android:layout_height", "match_parent")
        }
    }
    val children = mutableListOf<String>()
    val topBar = node.androidSlotChildren("topBar")
    if (topBar.isNotEmpty()) {
        val appBarAttributes =
            listOf(
                androidAttr("android:layout_width", "match_parent"),
                androidAttr("android:layout_height", "wrap_content"),
            )
        children.addAll(
            androidXmlElement(
                level + 1,
                "com.google.android.material.appbar.AppBarLayout",
                appBarAttributes,
                emitAndroidChildList(topBar, ctx, level + 2),
            ),
        )
    }
    val content = node.androidSlotChildren("content")
    val contentAttributes =
        mutableListOf(
            androidAttr("android:layout_width", "match_parent"),
            androidAttr("android:layout_height", "match_parent"),
        )
    if (topBar.isNotEmpty()) {
        contentAttributes.add(
            androidAttr(
                "app:layout_behavior",
                "@string/appbar_scrolling_view_behavior",
            ),
        )
    }
    children.addAll(
        androidXmlElement(
            level + 1,
            "FrameLayout",
            contentAttributes,
            emitAndroidChildList(content, ctx, level + 2),
        ),
    )
    val bottomBar = node.androidSlotChildren("bottomBar")
    for (bar in bottomBar) {
        val anchored =
            bar.copy(
                props = bar.props + MtProp("layoutGravity", MtValue.Text("bottom")),
            )
        children.addAll(emitAndroidNode(anchored, ctx, level + 1))
    }
    val fab = node.androidSlotChildren("fab")
    for (button in fab) {
        val anchored =
            button.copy(
                props = button.props + MtProp("layoutGravity", MtValue.Text("bottomEnd")),
            )
        children.addAll(emitAndroidNode(anchored, ctx, level + 1))
    }
    return androidXmlElement(
        level,
        "androidx.coordinatorlayout.widget.CoordinatorLayout",
        attributes,
        children,
    )
}

/** Emits a nested scroll view wrapping a stack of children. */
internal fun emitAndroidScroll(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val horizontal = androidCatalogKey(node.androidFirstText("direction", "orientation") ?: "") == "horizontal"
    if (horizontal) {
        val attributes =
            androidCommonAttrs(
                node,
                ctx,
                "android.widget.HorizontalScrollView",
            ).toMutableList()
        attributes.add(androidAttr("android:fillViewport", "true"))
        val rowNode =
            node.copy(
                kind = "Row",
                props =
                    node.props.filter {
                        it.name !in setOf("direction", "orientation")
                    },
            )
        val inner = emitAndroidRow(rowNode, ctx, level + 1)
        return androidXmlElement(level, "HorizontalScrollView", attributes, inner)
    }
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "androidx.core.widget.NestedScrollView",
        ).toMutableList()
    attributes.add(androidAttr("android:fillViewport", "true"))
    val columnNode =
        node.copy(
            kind = "Column",
            props =
                node.props.filter {
                    it.name !in setOf("direction", "orientation")
                },
        )
    val inner = emitAndroidColumn(columnNode, ctx, level + 1)
    return androidXmlElement(
        level,
        "androidx.core.widget.NestedScrollView",
        attributes,
        inner,
    )
}

/** Emits a grid layout for static cells or a recycling grid for items. */
internal fun emitAndroidGrid(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val columns = node.androidNumberProp("columns")?.toInt()?.coerceAtLeast(1) ?: 2
    val items = node.prop("items")
    if (items != null) {
        val attributes =
            androidCommonAttrs(
                node,
                ctx,
                "androidx.recyclerview.widget.RecyclerView",
            ).toMutableList()
        attributes.add(
            androidAttr(
                "app:layoutManager",
                "androidx.recyclerview.widget.GridLayoutManager",
            ),
        )
        attributes.add(androidAttr("app:spanCount", columns.toString()))
        attributes.add(androidAttr("android:clipToPadding", "false"))
        registerAndroidItemLayout(node, ctx, "grid")
        return androidXmlElement(
            level,
            "androidx.recyclerview.widget.RecyclerView",
            attributes,
        )
    }
    val attributes = androidCommonAttrs(node, ctx, "android.widget.GridLayout").toMutableList()
    attributes.add(androidAttr("android:columnCount", columns.toString()))
    val gap = node.androidNumberProp("gap") ?: 0.0
    val children = mutableListOf<String>()
    for ((index, child) in node.androidSlotChildren("content").withIndex()) {
        val column = index % columns
        val row = index / columns
        var adjusted = child
        if (gap > 0 && column > 0) {
            adjusted =
                adjusted.copy(
                    props =
                        adjusted.props +
                            MtProp(
                                "margin",
                                MtValue.MapValue(
                                    mapOf(
                                        "start" to MtValue.Number(gap),
                                    ),
                                ),
                            ),
                )
        }
        if (gap > 0 && row > 0) {
            val existing = adjusted.prop("margin") as? MtValue.MapValue
            val entries = (existing?.entries ?: emptyMap()) + ("top" to MtValue.Number(gap))
            adjusted =
                adjusted.copy(
                    props =
                        adjusted.props.filter { it.name != "margin" } +
                            MtProp("margin", MtValue.MapValue(entries)),
                )
        }
        children.addAll(emitAndroidNode(adjusted, ctx, level + 1))
    }
    return androidXmlElement(level, "GridLayout", attributes, children)
}

/** Emits fixed or weighted spacer space. */
internal fun emitAndroidSpacer(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.Space", register = false)
    return androidXmlElement(level, "Space", attributes)
}

/** Emits a horizontal or vertical divider view. */
internal fun emitAndroidDivider(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val vertical = androidCatalogKey(node.androidFirstText("orientation") ?: "") == "vertical"
    val adjusted =
        if (vertical && node.androidNumberProp("width") == null) {
            node.copy(
                props =
                    node.props + MtProp("width", MtValue.Number(1.0)) +
                        MtProp("fillMaxHeight", MtValue.Bool(true)),
            )
        } else {
            node
        }
    val attributes =
        androidCommonAttrs(adjusted, ctx, "android.view.View", register = false)
            .toMutableList()
    val hasBackground = attributes.any { it.name == "android:background" }
    if (!hasBackground) {
        val color = androidColorAttr(node, ctx, "color") ?: "?attr/colorOutlineVariant"
        attributes.add(androidAttr("android:background", color))
    }
    return androidXmlElement(level, "View", attributes)
}
