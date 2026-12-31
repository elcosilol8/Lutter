/**
 * Component include, conditional and repeat emission for Android XML.
 */
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/** Emits an include of a component layout. */
internal fun emitAndroidComponentInstance(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val reference = node.androidFirstText("component", "name", "text") ?: node.id.value
    val component = ctx.findComponent(reference)
    val layoutName = androidComponentLayoutName(component?.name ?: reference)
    val attributes = mutableListOf<AndroidXmlAttribute>()
    if (ctx.rootPending) {
        attributes.addAll(androidLayoutNamespaces())
        ctx.rootPending = false
    }
    val id = ctx.viewId(node)
    attributes.add(androidAttr("android:id", "@+id/$id"))
    ctx.registerView(id, "android.view.View", node)
    attributes.add(androidAttr("layout", "@layout/$layoutName"))
    attributes.add(androidAttr("android:layout_width", androidLayoutWidth(node, ctx)))
    attributes.add(androidAttr("android:layout_height", androidLayoutHeight(node, ctx)))
    attributes.addAll(androidMarginAttrs(node, ctx))
    if (node.androidBoolProp("visible") == false) {
        attributes.add(androidAttr("android:visibility", "gone"))
    }
    val description = androidTextAttr(node, ctx, "contentDescription")
    if (description != null) {
        attributes.add(androidAttr("android:contentDescription", description))
    }
    ctx.pendingMarginTop = 0.0
    ctx.pendingMarginStart = 0.0
    return androidXmlElement(level, "include", attributes)
}

/** Emits conditional children inside a visibility controlled frame. */
internal fun emitAndroidConditional(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(node, ctx, "android.widget.FrameLayout")
            .toMutableList()
    val condition = node.prop("condition") ?: node.prop("visible")
    val initiallyVisible =
        when (condition) {
            is MtValue.Bool -> condition.value
            else -> true
        }
    if (!initiallyVisible || condition is MtValue.Binding) {
        attributes.add(androidAttr("android:visibility", "gone"))
    }
    val children = mutableListOf<String>()
    children.addAll(emitAndroidChildren(node, ctx, level + 1, "content"))
    val elseChildren = node.androidSlotChildren("else")
    if (elseChildren.isNotEmpty()) {
        val elseNode =
            MtNode(
                MtId(node.id.value + "_else"),
                "Box",
                listOf(MtProp("visible", MtValue.Bool(initiallyVisible.not()))),
            )
        val elseAttributes =
            androidCommonAttrs(
                elseNode,
                ctx,
                "android.widget.FrameLayout",
                register = false,
            )
        children.addAll(
            androidXmlElement(
                level + 1,
                "FrameLayout",
                elseAttributes,
                emitAndroidChildList(elseChildren, ctx, level + 2),
            ),
        )
    }
    return androidXmlElement(level, "FrameLayout", attributes, children)
}

/** Emits a recycling view repeating a template for bound items. */
internal fun emitAndroidRepeat(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "androidx.recyclerview.widget.RecyclerView",
        ).toMutableList()
    val horizontal = androidCatalogKey(node.androidFirstText("orientation", "direction") ?: "") == "horizontal"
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
    registerAndroidItemLayout(node, ctx, "repeat")
    return androidXmlElement(
        level,
        "androidx.recyclerview.widget.RecyclerView",
        attributes,
    )
}

/** Item layout file name for a list, grid or repeat node. */
internal fun androidItemLayoutName(
    node: MtNode,
    ctx: AndroidEmitContext,
    prefix: String,
): String = "item_" + androidResourceName(ctx.owner + "_" + node.id.value, prefix)

/**
 * Registers the item layout for a collection node.
 *
 * The first child acts as the item template. Without a template a default
 * list item layout is generated so adapters always have a layout to inflate.
 */
internal fun registerAndroidItemLayout(
    node: MtNode,
    ctx: AndroidEmitContext,
    prefix: String,
): String {
    val name = androidItemLayoutName(node, ctx, prefix)
    val template = node.children.firstOrNull()
    val previousViews = ctx.views
    val previousIds = ctx.ids
    ctx.views = mutableListOf()
    ctx.ids = AndroidNameAllocator()
    ctx.rootPending = true
    val lines =
        if (template != null) {
            emitAndroidNode(template, ctx, 0)
        } else {
            val fallback =
                MtNode(
                    MtId(node.id.value + "_item"),
                    "ListItem",
                    listOf(MtProp("headline", MtValue.Binding("item.title"))),
                )
            emitAndroidListItem(fallback, ctx, 0)
        }
    ctx.addExtraFile(
        ctx.options.resourcePath("layout", name + ".xml"),
        androidXmlFile(lines),
    )
    ctx.views = previousViews
    ctx.ids = previousIds
    return name
}

/** Collection nodes inside a tree that need generated adapters. */
internal fun collectAndroidCollections(root: MtNode): List<MtNode> {
    val result = mutableListOf<MtNode>()

    fun visit(node: MtNode) {
        if (node.kind in setOf("List", "Grid", "Repeat") && node.prop("items") != null) {
            result.add(node)
        }
        for (child in node.children) visit(child)
    }
    visit(root)
    return result
}

/** Dialog nodes inside a tree. */
internal fun collectAndroidDialogs(root: MtNode): List<MtNode> {
    val result = mutableListOf<MtNode>()

    fun visit(node: MtNode) {
        if (node.kind == "Dialog") result.add(node)
        for (child in node.children) visit(child)
    }
    visit(root)
    return result
}

/** Conditional nodes inside a tree. */
internal fun collectAndroidConditionals(root: MtNode): List<MtNode> {
    val result = mutableListOf<MtNode>()

    fun visit(node: MtNode) {
        if (node.kind == "Conditional") result.add(node)
        for (child in node.children) visit(child)
    }
    visit(root)
    return result
}
