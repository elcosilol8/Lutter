
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Emits one node at the given indentation level.
 *
 * Visibility bindings guard the emitted node, except for conditional and
 * dialog nodes which own their visibility semantics.
 */
internal fun emitComposeNode(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val lines =
        when (node.kind) {
            "Column" -> emitComposeColumn(node, ctx, level)
            "Row" -> emitComposeRow(node, ctx, level)
            "Box" -> emitComposeBox(node, ctx, level)
            "Text" -> emitComposeText(node, ctx, level)
            "Button" -> emitComposeButton(node, ctx, level)
            "Image" -> emitComposeImage(node, ctx, level)
            "Icon" -> emitComposeIcon(node, ctx, level)
            "TextField" -> emitComposeTextField(node, ctx, level)
            "Switch" -> emitComposeSwitch(node, ctx, level)
            "Checkbox" -> emitComposeCheckbox(node, ctx, level)
            "Slider" -> emitComposeSlider(node, ctx, level)
            "Card" -> emitComposeCard(node, ctx, level)
            "List" -> emitComposeList(node, ctx, level)
            "ListItem" -> emitComposeListItem(node, ctx, level)
            "TopBar" -> emitComposeTopBar(node, ctx, level)
            "BottomBar" -> emitComposeBottomBar(node, ctx, level)
            "Tabs" -> emitComposeTabs(node, ctx, level)
            "Chip" -> emitComposeChip(node, ctx, level)
            "Fab" -> emitComposeFab(node, ctx, level)
            "Dialog" -> emitComposeDialog(node, ctx, level)
            "Spacer" -> emitComposeSpacer(node, ctx, level)
            "Divider" -> emitComposeDivider(node, ctx, level)
            "Progress" -> emitComposeProgress(node, ctx, level)
            "Avatar" -> emitComposeAvatar(node, ctx, level)
            "Badge" -> emitComposeBadge(node, ctx, level)
            "Scaffold" -> emitComposeScaffold(node, ctx, level)
            "Scroll" -> emitComposeScroll(node, ctx, level)
            "Grid" -> emitComposeGrid(node, ctx, level)
            "ComponentInstance" -> emitComposeComponentInstance(node, ctx, level)
            "Conditional" -> emitComposeConditional(node, ctx, level)
            "Repeat" -> emitComposeRepeat(node, ctx, level)
            else -> emitComposeUnknown(node, ctx, level)
        }
    if (node.kind in setOf("Conditional", "Dialog")) return lines
    val visible = node.prop("visible")
    val condition =
        when (visible) {
            is MtValue.Binding -> composeBindingExpr(visible.path, ctx)
            is MtValue.Bool -> if (visible.value) null else "false"
            else -> null
        }
    return composeGuarded(level, condition, lines)
}

/**
 * Dispatch and shared helpers for Compose node emission.
 *
 * Emits children of a node, optionally restricted to one slot.
 */
internal fun emitComposeChildren(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
    slot: String = "content",
): List<String> {
    val lines = mutableListOf<String>()
    for (child in node.composeSlotChildren(slot)) {
        lines.addAll(emitComposeNode(child, ctx, level))
    }
    return lines
}

/** Emits an explicit child list. */
internal fun emitComposeChildList(
    children: List<MtNode>,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val lines = mutableListOf<String>()
    for (child in children) lines.addAll(emitComposeNode(child, ctx, level))
    return lines
}

/** Placeholder emitted for unknown node kinds so generation never crashes. */
internal fun emitComposeUnknown(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.layout.Box")
    val arguments = composeModifierArgument(node, ctx)
    return composeCallLines(level, "Box", arguments)
}

/**
 * Declares a remembered local state variable and returns its name.
 *
 * Used for editable controls that carry no binding, so generated screens are
 * interactive before a view model is wired.
 */
internal fun composeLocalState(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
    suffix: String,
    initialExpr: String,
    lines: MutableList<String>,
): String {
    ctx.imports.add("androidx.compose.runtime.getValue")
    ctx.imports.add("androidx.compose.runtime.mutableStateOf")
    ctx.imports.add("androidx.compose.runtime.remember")
    ctx.imports.add("androidx.compose.runtime.setValue")
    val name = ctx.locals.claim(composeNodeVariableName(node.id.value, suffix))
    val pad = "    ".repeat(level)
    lines.add(pad + "var $name by remember { mutableStateOf($initialExpr) }")
    return name
}

/** Text style arguments shared by text bearing nodes. */
internal fun composeTextStyleArguments(
    node: MtNode,
    ctx: ComposeEmitContext,
): List<String> {
    val arguments = mutableListOf<String>()
    val color = composeColorExpr(node, ctx, "color")
    if (color != null) arguments.add("color = $color")
    val fontSize = composeSpExpr(node, ctx, "fontSize")
    if (fontSize != null) arguments.add("fontSize = $fontSize")
    val fontWeight = composeFontWeightExpr(node, ctx)
    if (fontWeight != null) arguments.add("fontWeight = $fontWeight")
    val lineHeight = composeSpExpr(node, ctx, "lineHeight")
    if (lineHeight != null) arguments.add("lineHeight = $lineHeight")
    val letterSpacing = composeSpExpr(node, ctx, "letterSpacing")
    if (letterSpacing != null) arguments.add("letterSpacing = $letterSpacing")
    val textAlign = composeTextAlignExpr(node, ctx)
    if (textAlign != null) arguments.add("textAlign = $textAlign")
    val typography = node.prop("textStyle")
    if (typography is MtValue.TokenRef) {
        arguments.add("style = " + composeTokenExpr(typography.name, ctx))
    }
    return arguments
}

/** Overflow argument for text nodes. */
internal fun composeOverflowArgument(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val raw = node.composeFirstText("overflow") ?: return null
    val mapped =
        when (composeCatalogKey(raw)) {
            "ellipsis" -> "TextOverflow.Ellipsis"
            "clip" -> "TextOverflow.Clip"
            "visible" -> "TextOverflow.Visible"
            else -> return null
        }
    ctx.imports.add("androidx.compose.ui.text.style.TextOverflow")
    return "overflow = $mapped"
}

/** Icon composable lines for a named icon at a given level. */
internal fun composeIconLines(
    iconName: String,
    description: String?,
    ctx: ComposeEmitContext,
    level: Int,
    tintExpr: String? = null,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Icon")
    val expression = composeIconExpression(iconName)
    val arguments = mutableListOf<String>()
    if (expression != null) {
        ctx.imports.add("androidx.compose.material.icons.Icons")
        ctx.imports.add("androidx.compose.material.icons.filled." + expression.substringAfterLast('.'))
        arguments.add("imageVector = $expression")
    } else {
        ctx.imports.add("androidx.compose.material.icons.Icons")
        ctx.imports.add("androidx.compose.material.icons.filled.Info")
        arguments.add("imageVector = Icons.Filled.Info")
    }
    val descriptionExpr = if (description == null) "null" else composeKotlinStringLiteral(description)
    arguments.add("contentDescription = $descriptionExpr")
    if (tintExpr != null) arguments.add("tint = $tintExpr")
    return composeCallLines(level, "Icon", arguments)
}
