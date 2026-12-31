
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Dispatch and shared helpers for Android layout emission.
 *
 * Emits one node as Android layout XML lines.
 */
internal fun emitAndroidNode(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> =
    when (node.kind) {
        "Column" -> emitAndroidColumn(node, ctx, level)
        "Row" -> emitAndroidRow(node, ctx, level)
        "Box" -> emitAndroidBox(node, ctx, level)
        "Text" -> emitAndroidText(node, ctx, level)
        "Button" -> emitAndroidButton(node, ctx, level)
        "Image" -> emitAndroidImage(node, ctx, level)
        "Icon" -> emitAndroidIcon(node, ctx, level)
        "TextField" -> emitAndroidTextField(node, ctx, level)
        "Switch" -> emitAndroidSwitch(node, ctx, level)
        "Checkbox" -> emitAndroidCheckbox(node, ctx, level)
        "Slider" -> emitAndroidSlider(node, ctx, level)
        "Card" -> emitAndroidCard(node, ctx, level)
        "List" -> emitAndroidList(node, ctx, level)
        "ListItem" -> emitAndroidListItem(node, ctx, level)
        "TopBar" -> emitAndroidTopBar(node, ctx, level)
        "BottomBar" -> emitAndroidBottomBar(node, ctx, level)
        "Tabs" -> emitAndroidTabs(node, ctx, level)
        "Chip" -> emitAndroidChip(node, ctx, level)
        "Fab" -> emitAndroidFab(node, ctx, level)
        "Dialog" -> emitAndroidDialog(node, ctx, level)
        "Spacer" -> emitAndroidSpacer(node, ctx, level)
        "Divider" -> emitAndroidDivider(node, ctx, level)
        "Progress" -> emitAndroidProgress(node, ctx, level)
        "Avatar" -> emitAndroidAvatar(node, ctx, level)
        "Badge" -> emitAndroidBadge(node, ctx, level)
        "Scaffold" -> emitAndroidScaffold(node, ctx, level)
        "Scroll" -> emitAndroidScroll(node, ctx, level)
        "Grid" -> emitAndroidGrid(node, ctx, level)
        "ComponentInstance" -> emitAndroidComponentInstance(node, ctx, level)
        "Conditional" -> emitAndroidConditional(node, ctx, level)
        "Repeat" -> emitAndroidRepeat(node, ctx, level)
        else -> emitAndroidUnknown(node, ctx, level)
    }

/** Emits children of a node, optionally restricted to one slot. */
internal fun emitAndroidChildren(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
    slot: String = "content",
): List<String> = emitAndroidChildList(node.androidSlotChildren(slot), ctx, level)

/** Emits an explicit child list. */
internal fun emitAndroidChildList(
    children: List<MtNode>,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val lines = mutableListOf<String>()
    for (child in children) lines.addAll(emitAndroidNode(child, ctx, level))
    return lines
}

/**
 * Emits stack children honoring gap spacing and space distribution.
 *
 * Gap becomes a start or top margin on every child after the first. Space
 * between, around and evenly arrangements insert weighted spacer views,
 * which is the Views equivalent of Compose arrangements.
 */
internal fun emitAndroidStackChildren(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
    orientation: String,
): List<String> {
    val children = node.androidSlotChildren("content")
    val gap = node.androidNumberProp("gap") ?: 0.0
    val arrangement = androidCatalogKey(node.androidFirstText("arrangement") ?: "")
    val distribute = arrangement in setOf("spacebetween", "spacearound", "spaceevenly")
    val lines = mutableListOf<String>()
    ctx.orientationStack.add(orientation)
    val previousGap = ctx.parentGap
    ctx.parentGap = gap

    fun spacer() {
        val attributes = mutableListOf<AndroidXmlAttribute>()
        if (orientation == "horizontal") {
            attributes.add(androidAttr("android:layout_width", "0dp"))
            attributes.add(androidAttr("android:layout_height", "1dp"))
        } else {
            attributes.add(androidAttr("android:layout_width", "1dp"))
            attributes.add(androidAttr("android:layout_height", "0dp"))
        }
        attributes.add(androidAttr("android:layout_weight", "1"))
        lines.addAll(androidXmlElement(level, "Space", attributes))
    }
    if (distribute && arrangement != "spacebetween" && children.isNotEmpty()) spacer()
    for ((index, child) in children.withIndex()) {
        if (index > 0 && distribute) spacer()
        if (index > 0 && gap > 0 && !distribute) {
            if (orientation == "horizontal") {
                ctx.pendingMarginStart = gap
            } else {
                ctx.pendingMarginTop = gap
            }
        }
        lines.addAll(emitAndroidNode(child, ctx, level))
    }
    if (distribute && arrangement != "spacebetween" && children.isNotEmpty()) spacer()
    ctx.parentGap = previousGap
    ctx.orientationStack.removeAt(ctx.orientationStack.lastIndex)
    return lines
}

/** Placeholder frame for unknown node kinds so generation never crashes. */
internal fun emitAndroidUnknown(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.FrameLayout")
    return androidXmlElement(level, "FrameLayout", attributes, emitAndroidChildren(node, ctx, level + 1))
}

/** Gravity attribute for stack alignment and arrangement. */
internal fun androidStackGravity(
    node: MtNode,
    orientation: String,
): String? {
    val alignment = node.androidFirstText("alignment")
    val arrangement = androidCatalogKey(node.androidFirstText("arrangement") ?: "")
    val parts = mutableListOf<String>()
    when (arrangement) {
        "center" -> parts.add(if (orientation == "horizontal") "center_horizontal" else "center_vertical")
        "end", "bottom" -> parts.add(if (orientation == "horizontal") "end" else "bottom")
        "start", "top" -> parts.add(if (orientation == "horizontal") "start" else "top")
    }
    if (alignment != null) {
        val gravity = androidGravities[androidCatalogKey(alignment)]
        if (gravity != null && gravity !in parts) parts.add(gravity)
    }
    return if (parts.isEmpty()) null else parts.joinToString("|")
}

/** Bar item labels, icons and routes declared on a bar or tabs node. */
internal data class AndroidBarItem(
    val label: String,
    val icon: String?,
    val route: String?,
    val node: MtNode?,
)

/** Collects bar items from children or an items property. */
internal fun androidBarItems(node: MtNode): List<AndroidBarItem> {
    val children = node.androidSlotChildren("content")
    if (children.isNotEmpty()) {
        return children.map { child ->
            AndroidBarItem(
                label = child.androidFirstText("label", "text", "title") ?: child.id.value,
                icon = child.androidFirstText("icon"),
                route = child.androidFirstText("route"),
                node = child,
            )
        }
    }
    val items = node.prop("items")
    if (items is MtValue.ListValue) {
        return items.items.map { item ->
            when (item) {
                is MtValue.Text -> {
                    AndroidBarItem(item.value, null, null, null)
                }

                is MtValue.MapValue -> {
                    AndroidBarItem(
                        label = (item.entries["label"] as? MtValue.Text)?.value ?: "Item",
                        icon = (item.entries["icon"] as? MtValue.Text)?.value,
                        route = (item.entries["route"] as? MtValue.Text)?.value,
                        node = null,
                    )
                }

                else -> {
                    AndroidBarItem("Item", null, null, null)
                }
            }
        }
    }
    return emptyList()
}
