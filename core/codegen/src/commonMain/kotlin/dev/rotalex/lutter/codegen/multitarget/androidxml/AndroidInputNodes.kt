
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Input, selection and chrome node emission for Android XML.
 *
 * Emits a Material text input layout wrapping an edit text.
 */
internal fun emitAndroidTextField(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val variant = androidCatalogKey(node.androidFirstText("variant") ?: "outlined")
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.textfield.TextInputLayout",
        ).toMutableList()
    val style =
        when (variant) {
            "filled" -> "@style/Widget.Material3.TextInputLayout.FilledBox"
            "exposeddropdown" -> "@style/Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu"
            else -> "@style/Widget.Material3.TextInputLayout.OutlinedBox"
        }
    attributes.add(androidAttr("style", style))
    val hint = androidTextAttr(node, ctx, "label", "placeholder")
    if (hint != null) attributes.add(androidAttr("android:hint", hint))
    val helper = androidTextAttr(node, ctx, "helperText")
    if (helper != null) {
        attributes.add(androidAttr("app:helperText", helper))
        attributes.add(androidAttr("app:helperTextEnabled", "true"))
    }
    val error = androidTextAttr(node, ctx, "error")
    if (error != null) {
        attributes.add(androidAttr("app:error", error))
        attributes.add(androidAttr("app:errorEnabled", "true"))
    }
    val leading = node.androidFirstText("leadingIcon", "icon")
    if (leading != null) {
        attributes.add(androidAttr("app:startIconDrawable", ctx.resources.iconRef(leading)))
    }
    val trailing = node.androidFirstText("trailingIcon")
    val inputType = androidCatalogKey(node.androidFirstText("inputType", "keyboardType") ?: "")
    when {
        trailing != null -> {
            attributes.add(androidAttr("app:endIconMode", "custom"))
            attributes.add(androidAttr("app:endIconDrawable", ctx.resources.iconRef(trailing)))
        }

        inputType == "password" -> {
            attributes.add(androidAttr("app:endIconMode", "password_toggle"))
        }

        node.androidBoolProp("clearable") == true -> {
            attributes.add(androidAttr("app:endIconMode", "clear_text"))
        }
    }
    val radius = androidDimenAttr(node, ctx, "cornerRadius", "radius")
    if (radius != null) {
        attributes.add(androidAttr("app:boxCornerRadiusTopStart", radius))
        attributes.add(androidAttr("app:boxCornerRadiusTopEnd", radius))
        attributes.add(androidAttr("app:boxCornerRadiusBottomStart", radius))
        attributes.add(androidAttr("app:boxCornerRadiusBottomEnd", radius))
    }
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("app:boxBackgroundColor", background))
    val borderColor = androidColorAttr(node, ctx, "borderColor")
    if (borderColor != null) attributes.add(androidAttr("app:boxStrokeColor", borderColor))
    val maxLength = node.androidNumberProp("maxLength")?.toInt()
    if (maxLength != null && maxLength > 0) {
        attributes.add(androidAttr("app:counterEnabled", "true"))
        attributes.add(androidAttr("app:counterMaxLength", maxLength.toString()))
    }
    val editAttributes = mutableListOf<AndroidXmlAttribute>()
    val editId = ctx.ids.claim(androidResourceName(node.id.value, "field") + "_input")
    editAttributes.add(androidAttr("android:id", "@+id/$editId"))
    ctx.registerView(
        editId,
        "com.google.android.material.textfield.TextInputEditText",
        node,
    )
    editAttributes.add(androidAttr("android:layout_width", "match_parent"))
    editAttributes.add(androidAttr("android:layout_height", "wrap_content"))
    val initial = androidTextAttr(node, ctx, "value", "text")
    if (initial != null &&
        node.prop("value") !is MtValue.Binding &&
        node.prop("text") !is MtValue.Binding
    ) {
        editAttributes.add(androidAttr("android:text", initial))
    }
    val placeholder = androidTextAttr(node, ctx, "placeholder")
    if (placeholder != null && node.androidFirstText("label") != null) {
        editAttributes.add(androidAttr("android:hint", placeholder))
    }
    val mappedInput = androidInputTypes[inputType]
    if (mappedInput != null) {
        editAttributes.add(androidAttr("android:inputType", mappedInput))
    }
    if (node.androidBoolProp("singleLine") == true ||
        node.androidNumberProp("maxLines")?.toInt() == 1
    ) {
        editAttributes.add(androidAttr("android:singleLine", "true"))
    }
    val maxLines = node.androidNumberProp("maxLines")?.toInt()
    if (maxLines != null && maxLines > 1) {
        editAttributes.add(androidAttr("android:maxLines", maxLines.toString()))
        editAttributes.add(androidAttr("android:gravity", "top|start"))
    }
    val minLines = node.androidNumberProp("minLines")?.toInt()
    if (minLines != null && minLines > 1) {
        editAttributes.add(androidAttr("android:minLines", minLines.toString()))
    }
    if (maxLength != null && maxLength > 0) {
        editAttributes.add(androidAttr("android:maxLength", maxLength.toString()))
    }
    if (node.androidBoolProp("readOnly") == true) {
        editAttributes.add(androidAttr("android:focusable", "false"))
        editAttributes.add(androidAttr("android:cursorVisible", "false"))
    }
    if (node.androidBoolProp("enabled") == false) {
        editAttributes.add(androidAttr("android:enabled", "false"))
    }
    editAttributes.addAll(androidTextAttrs(node, ctx))
    val edit =
        androidXmlElement(
            level + 1,
            "com.google.android.material.textfield.TextInputEditText",
            editAttributes,
        )
    return androidXmlElement(
        level,
        "com.google.android.material.textfield.TextInputLayout",
        attributes,
        edit,
    )
}

/** Emits a Material switch with an optional label. */
internal fun emitAndroidSwitch(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.materialswitch.MaterialSwitch",
        ).toMutableList()
    val label = androidTextAttr(node, ctx, "label", "text")
    if (label != null) attributes.add(androidAttr("android:text", label))
    attributes.addAll(androidTextAttrs(node, ctx))
    val checked = node.androidBoolProp("checked") ?: node.androidBoolProp("selected") ?: false
    attributes.add(androidAttr("android:checked", checked.toString()))
    val thumbIcon = node.androidFirstText("icon")
    if (thumbIcon != null) {
        attributes.add(androidAttr("app:thumbIcon", ctx.resources.iconRef(thumbIcon)))
    }
    attributes.addAll(androidTouchTargetAttrs(node))
    return androidXmlElement(
        level,
        "com.google.android.material.materialswitch.MaterialSwitch",
        attributes,
    )
}

/** Emits a Material checkbox with an optional label. */
internal fun emitAndroidCheckbox(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.checkbox.MaterialCheckBox",
        ).toMutableList()
    val label = androidTextAttr(node, ctx, "label", "text")
    if (label != null) attributes.add(androidAttr("android:text", label))
    attributes.addAll(androidTextAttrs(node, ctx))
    val checked = node.androidBoolProp("checked") ?: node.androidBoolProp("selected") ?: false
    attributes.add(androidAttr("android:checked", checked.toString()))
    val tint = androidColorAttr(node, ctx, "tint", "color")
    if (tint != null) attributes.add(androidAttr("app:buttonTint", tint))
    attributes.addAll(androidTouchTargetAttrs(node))
    return androidXmlElement(
        level,
        "com.google.android.material.checkbox.MaterialCheckBox",
        attributes,
    )
}

/** Emits a Material slider, wrapped with a label when present. */
internal fun emitAndroidSlider(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val label = node.androidFirstText("label")
    if (label == null) return emitAndroidSliderView(node, ctx, level)
    val wrapperNode =
        MtNode(
            MtId(node.id.value + "_wrapper"),
            "Column",
            node.props.filter { it.name in setOf("padding", "margin", "fillMaxWidth") },
        )
    val wrapperAttributes =
        androidCommonAttrs(
            wrapperNode,
            ctx,
            "android.widget.LinearLayout",
            register = false,
        ).toMutableList()
    wrapperAttributes.add(androidAttr("android:orientation", "vertical"))
    val children = mutableListOf<String>()
    val labelNode =
        MtNode(
            MtId(node.id.value + "_label"),
            "Text",
            listOf(
                MtProp("text", MtValue.Text(label)),
                MtProp("textStyle", MtValue.TokenRef("labelLarge")),
            ),
        )
    children.addAll(emitAndroidText(labelNode, ctx, level + 1))
    children.addAll(emitAndroidSliderView(node, ctx, level + 1))
    return androidXmlElement(level, "LinearLayout", wrapperAttributes, children)
}

/** Emits the slider view itself with range and step attributes. */
internal fun emitAndroidSliderView(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.slider.Slider",
        ).toMutableList()
    val rawMin = node.androidNumberProp("min") ?: 0.0
    val rawMax = node.androidNumberProp("max") ?: 1.0
    val min = minOf(rawMin, rawMax)
    val max = if (rawMax == rawMin) rawMin + 1.0 else maxOf(rawMin, rawMax)
    val value = (node.androidNumberProp("value") ?: min).coerceIn(min, max)
    attributes.add(androidAttr("android:valueFrom", androidFormatNumber(min)))
    attributes.add(androidAttr("android:valueTo", androidFormatNumber(max)))
    attributes.add(androidAttr("android:value", androidFormatNumber(value)))
    val steps = node.androidNumberProp("steps")?.toInt()
    if (steps != null && steps > 0 && max > min) {
        val stepSize = (max - min) / (steps + 1)
        attributes.add(androidAttr("android:stepSize", androidFormatNumber(stepSize)))
    }
    val color = androidColorAttr(node, ctx, "color")
    if (color != null) {
        attributes.add(androidAttr("app:thumbColor", color))
        attributes.add(androidAttr("app:trackColorActive", color))
    }
    val track = androidColorAttr(node, ctx, "background")
    if (track != null) attributes.add(androidAttr("app:trackColorInactive", track))
    val thickness = androidDimenAttr(node, ctx, "thickness", "height")
    if (thickness != null) attributes.add(androidAttr("app:trackHeight", thickness))
    return androidXmlElement(
        level,
        "com.google.android.material.slider.Slider",
        attributes,
    )
}

/** Emits a Material toolbar with title, navigation icon and menu actions. */
internal fun emitAndroidTopBar(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.appbar.MaterialToolbar",
        ).toMutableList()
    val variant = androidCatalogKey(node.androidFirstText("variant") ?: "small")
    val style =
        when (variant) {
            "center", "centeraligned" -> "@style/Widget.Material3.Toolbar.Surface"
            "medium", "large" -> "@style/Widget.Material3.Toolbar.Surface"
            else -> "@style/Widget.Material3.Toolbar"
        }
    attributes.add(androidAttr("style", style))
    val title = androidTextAttr(node, ctx, "title", "text", "label")
    if (title != null) attributes.add(androidAttr("app:title", title))
    val subtitle = androidTextAttr(node, ctx, "subtitle")
    if (subtitle != null) attributes.add(androidAttr("app:subtitle", subtitle))
    val navigationIcon = node.androidFirstText("icon", "leadingIcon", "navigationIcon")
    if (navigationIcon != null) {
        attributes.add(
            androidAttr("app:navigationIcon", ctx.resources.iconRef(navigationIcon)),
        )
        val description = androidTextAttr(node, ctx, "contentDescription", default = "Back")
        if (description != null) {
            attributes.add(androidAttr("app:navigationContentDescription", description))
        }
    }
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("android:background", background))
    val elevation = node.androidNumberProp("elevation")
    if (elevation != null) attributes.add(androidAttr("app:elevation", androidDp(elevation)))
    val actions = node.androidSlotChildren("actions")
    if (actions.isNotEmpty()) {
        val menuName = "menu_" + androidResourceName(ctx.owner + "_" + node.id.value, "toolbar")
        registerAndroidActionMenu(node, ctx, menuName, actions)
        attributes.add(androidAttr("app:menu", "@menu/$menuName"))
    }
    val navigation = node.androidSlotChildren("navigation")
    val children = emitAndroidChildList(navigation, ctx, level + 1)
    return androidXmlElement(
        level,
        "com.google.android.material.appbar.MaterialToolbar",
        attributes,
        children,
    )
}

/** Registers a menu resource file for toolbar or bar actions. */
internal fun registerAndroidMenu(
    node: MtNode,
    ctx: AndroidEmitContext,
    menuName: String,
    items: List<AndroidBarItem>,
) {
    val lines = mutableListOf<String>()
    val itemLines = mutableListOf<String>()
    for ((index, item) in items.withIndex()) {
        val attributes = mutableListOf<AndroidXmlAttribute>()
        attributes.add(
            androidAttr(
                "android:id",
                "@+id/" + androidResourceName(menuName + "_" + item.label, "item") + "_" + index,
            ),
        )
        if (item.icon != null) {
            attributes.add(androidAttr("android:icon", ctx.resources.iconRef(item.icon)))
        }
        attributes.add(
            androidAttr(
                "android:title",
                ctx.resources.stringRef(item.label, menuName + "_" + item.label),
            ),
        )
        attributes.add(androidAttr("app:showAsAction", "ifRoom"))
        itemLines.addAll(androidXmlElement(1, "item", attributes))
    }
    lines.addAll(
        androidXmlElement(
            0,
            "menu",
            listOf(
                androidAttr(
                    "xmlns:android",
                    "http:" + "/" + "/schemas.android.com/apk/res/android",
                ),
                androidAttr(
                    "xmlns:app",
                    "http:" + "/" + "/schemas.android.com/apk/res-auto",
                ),
            ),
            itemLines,
        ),
    )
    ctx.addExtraFile(
        ctx.options.resourcePath("menu", menuName + ".xml"),
        androidXmlFile(lines),
    )
}

/** Registers a menu from action child nodes. */
internal fun registerAndroidActionMenu(
    node: MtNode,
    ctx: AndroidEmitContext,
    menuName: String,
    actions: List<MtNode>,
) {
    val items =
        actions.map { action ->
            AndroidBarItem(
                label = action.androidFirstText("label", "text", "title") ?: action.id.value,
                icon = action.androidFirstText("icon"),
                route = action.androidFirstText("route"),
                node = action,
            )
        }
    registerAndroidMenu(node, ctx, menuName, items)
}

/** Emits a bottom navigation view with a generated menu. */
internal fun emitAndroidBottomBar(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.bottomnavigation.BottomNavigationView",
        ).toMutableList()
    val items = androidBarItems(node)
    val menuName = "menu_" + androidResourceName(ctx.owner + "_" + node.id.value, "bottom")
    val effectiveItems =
        if (items.isEmpty()) {
            listOf(AndroidBarItem("Home", "home", null, null))
        } else {
            items
        }
    registerAndroidMenu(node, ctx, menuName, effectiveItems)
    attributes.add(androidAttr("app:menu", "@menu/$menuName"))
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("android:background", background))
    val elevation = node.androidNumberProp("elevation")
    if (elevation != null) attributes.add(androidAttr("app:elevation", androidDp(elevation)))
    val labelVisibility = androidCatalogKey(node.androidFirstText("labelVisibility") ?: "")
    if (labelVisibility in setOf("labeled", "selected", "unlabeled", "auto")) {
        attributes.add(androidAttr("app:labelVisibilityMode", labelVisibility))
    }
    return androidXmlElement(
        level,
        "com.google.android.material.bottomnavigation.BottomNavigationView",
        attributes,
    )
}

/** Emits a tab layout, with a view pager when panels are declared. */
internal fun emitAndroidTabs(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.tabs.TabLayout",
        ).toMutableList()
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("android:background", background))
    val color = androidColorAttr(node, ctx, "color")
    if (color != null) {
        attributes.add(androidAttr("app:tabTextColor", color))
        attributes.add(androidAttr("app:tabSelectedTextColor", color))
        attributes.add(androidAttr("app:tabIndicatorColor", color))
    }
    val items = androidBarItems(node)
    val tabMode = if (items.size > 4) "scrollable" else "fixed"
    attributes.add(androidAttr("app:tabMode", tabMode))
    attributes.add(androidAttr("app:tabGravity", "fill"))
    val tabLines = mutableListOf<String>()
    for (item in items) {
        val tabAttributes = mutableListOf<AndroidXmlAttribute>()
        tabAttributes.add(
            androidAttr(
                "android:text",
                ctx.resources.stringRef(item.label, node.id.value + "_" + item.label),
            ),
        )
        if (item.icon != null) {
            tabAttributes.add(androidAttr("android:icon", ctx.resources.iconRef(item.icon)))
        }
        tabLines.addAll(
            androidXmlElement(
                level + 1,
                "com.google.android.material.tabs.TabItem",
                tabAttributes,
            ),
        )
    }
    val tabLayout =
        androidXmlElement(
            level,
            "com.google.android.material.tabs.TabLayout",
            attributes,
            tabLines,
        )
    val panels = node.children.filter { it.slot == "panel" }
    if (panels.isEmpty()) return tabLayout
    val wrapperNode = MtNode(MtId(node.id.value + "_wrapper"), "Column", emptyList())
    val wrapperAttributes =
        androidCommonAttrs(
            wrapperNode,
            ctx,
            "android.widget.LinearLayout",
            register = false,
        ).toMutableList()
    wrapperAttributes.add(androidAttr("android:orientation", "vertical"))
    val children = mutableListOf<String>()
    children.addAll(tabLayout.map { "    $it" })
    val pagerAttributes = mutableListOf<AndroidXmlAttribute>()
    val pagerId = ctx.ids.claim(androidResourceName(node.id.value, "tabs") + "_pager")
    pagerAttributes.add(androidAttr("android:id", "@+id/$pagerId"))
    ctx.registerView(pagerId, "androidx.viewpager2.widget.ViewPager2", node)
    pagerAttributes.add(androidAttr("android:layout_width", "match_parent"))
    pagerAttributes.add(androidAttr("android:layout_height", "0dp"))
    pagerAttributes.add(androidAttr("android:layout_weight", "1"))
    children.addAll(
        androidXmlElement(
            level + 1,
            "androidx.viewpager2.widget.ViewPager2",
            pagerAttributes,
        ),
    )
    for ((index, panel) in panels.withIndex()) {
        val panelName =
            "panel_" + androidResourceName(ctx.owner + "_" + node.id.value, "tabs") +
                "_" + index
        registerAndroidPanelLayout(panel, ctx, panelName)
    }
    return androidXmlElement(level, "LinearLayout", wrapperAttributes, children)
}

/** Registers one tab panel as its own layout file. */
internal fun registerAndroidPanelLayout(
    panel: MtNode,
    ctx: AndroidEmitContext,
    name: String,
) {
    val previousOwner = ctx.owner
    val previousViews = ctx.views
    val previousIds = ctx.ids
    ctx.views = mutableListOf()
    ctx.ids = AndroidNameAllocator()
    ctx.rootPending = true
    val lines = emitAndroidNode(panel, ctx, 0)
    ctx.addExtraFile(
        ctx.options.resourcePath("layout", name + ".xml"),
        androidXmlFile(lines),
    )
    ctx.owner = previousOwner
    ctx.views = previousViews
    ctx.ids = previousIds
}

/** Emits a dialog placeholder and registers the dialog content layout. */
internal fun emitAndroidDialog(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val dialogName = "dialog_" + androidResourceName(ctx.owner + "_" + node.id.value, "dialog")
    registerAndroidDialogLayout(node, ctx, dialogName)
    val attributes =
        androidCommonAttrs(node, ctx, "android.widget.FrameLayout")
            .toMutableList()
    attributes.add(androidAttr("android:visibility", "gone"))
    attributes.add(androidAttr("android:tag", dialogName))
    return androidXmlElement(level, "FrameLayout", attributes)
}

/** Registers dialog content as a separate layout file. */
internal fun registerAndroidDialogLayout(
    node: MtNode,
    ctx: AndroidEmitContext,
    name: String,
) {
    val previousViews = ctx.views
    val previousIds = ctx.ids
    ctx.views = mutableListOf()
    ctx.ids = AndroidNameAllocator()
    val children = mutableListOf<String>()
    val title = node.androidFirstText("title", "label")
    if (title != null) {
        val titleNode =
            MtNode(
                MtId(node.id.value + "_title"),
                "Text",
                listOf(
                    MtProp("text", MtValue.Text(title)),
                    MtProp("textStyle", MtValue.TokenRef("titleLarge")),
                ),
            )
        children.addAll(emitAndroidText(titleNode, ctx, 1))
    }
    val text = node.prop("text")
    if (text != null && node.androidSlotChildren("content").isEmpty()) {
        val textNode =
            MtNode(
                MtId(node.id.value + "_text"),
                "Text",
                listOf(MtProp("text", text)),
            )
        children.addAll(emitAndroidText(textNode, ctx, 1))
    }
    children.addAll(emitAndroidChildren(node, ctx, 1, "content"))
    val rootAttributes = mutableListOf<AndroidXmlAttribute>()
    rootAttributes.addAll(androidLayoutNamespaces())
    rootAttributes.add(androidAttr("android:layout_width", "match_parent"))
    rootAttributes.add(androidAttr("android:layout_height", "wrap_content"))
    rootAttributes.add(androidAttr("android:orientation", "vertical"))
    rootAttributes.add(androidAttr("android:padding", "24dp"))
    val lines = androidXmlElement(0, "LinearLayout", rootAttributes, children)
    ctx.addExtraFile(
        ctx.options.resourcePath("layout", name + ".xml"),
        androidXmlFile(lines),
    )
    ctx.views = previousViews
    ctx.ids = previousIds
}
