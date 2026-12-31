
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Layout, container and collection node emission for Compose.
 *
 * Emits a vertical stack.
 */
internal fun emitComposeColumn(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.layout.Column")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    composeArrangementExpr(node, ctx, vertical = true)?.let { arguments.add("verticalArrangement = $it") }
    composeHorizontalAlignmentExpr(node, ctx)?.let { arguments.add("horizontalAlignment = $it") }
    return composeCallLines(level, "Column", arguments, emitComposeChildren(node, ctx, level + 1))
}

/** Emits a horizontal stack. */
internal fun emitComposeRow(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.layout.Row")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    composeArrangementExpr(node, ctx, vertical = false)?.let { arguments.add("horizontalArrangement = $it") }
    composeVerticalAlignmentExpr(node, ctx)?.let { arguments.add("verticalAlignment = $it") }
    return composeCallLines(level, "Row", arguments, emitComposeChildren(node, ctx, level + 1))
}

/** Emits an overlapping box. */
internal fun emitComposeBox(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.layout.Box")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx, includeClick = true))
    composeBoxAlignmentExpr(node, ctx)?.let { arguments.add("contentAlignment = $it") }
    return composeCallLines(level, "Box", arguments, emitComposeChildren(node, ctx, level + 1))
}

/** Emits a card surface grouping children in a column. */
internal fun emitComposeCard(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val variant = composeCatalogKey(node.composeFirstText("variant") ?: "elevated")
    val composable =
        when (variant) {
            "outlined" -> "OutlinedCard"
            "filled" -> "Card"
            else -> "ElevatedCard"
        }
    ctx.imports.add("androidx.compose.material3.$composable")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    val click = composeClickLambda(node, ctx)
    if (click != null) arguments.add("onClick = $click")
    composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
    val elevation = node.composeNumberProp("elevation")
    if (elevation != null) {
        ctx.imports.add("androidx.compose.material3.CardDefaults")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        val factory =
            when (composable) {
                "OutlinedCard" -> "outlinedCardElevation"
                "Card" -> "cardElevation"
                else -> "elevatedCardElevation"
            }
        arguments.add(
            "elevation = CardDefaults.$factory(defaultElevation = " +
                composeFormatNumber(elevation) + ".dp)",
        )
    }
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) {
        ctx.imports.add("androidx.compose.material3.CardDefaults")
        val factory =
            when (composable) {
                "OutlinedCard" -> "outlinedCardColors"
                "Card" -> "cardColors"
                else -> "elevatedCardColors"
            }
        arguments.add("colors = CardDefaults.$factory(containerColor = $background)")
    }
    val enabled = node.prop("enabled")
    if (enabled != null && click != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    val inner = mutableListOf<String>()
    val title = node.composeFirstText("title")
    if (title != null) {
        ctx.imports.add("androidx.compose.material3.MaterialTheme")
        ctx.imports.add("androidx.compose.material3.Text")
        inner.addAll(
            composeCallLines(
                level + 2,
                "Text",
                listOf(
                    "text = " + composeTextExpr(node, ctx, "title"),
                    "style = MaterialTheme.typography.titleMedium",
                ),
            ),
        )
    }
    inner.addAll(emitComposeChildren(node, ctx, level + 2))
    val columnArguments = mutableListOf<String>()
    val padding = composeInsetsExpr(node, ctx, "padding")
    if (padding != null) {
        ctx.imports.add("androidx.compose.foundation.layout.padding")
        ctx.imports.add("androidx.compose.ui.Modifier")
        columnArguments.add("modifier = Modifier.padding($padding)")
    }
    composeArrangementExpr(node, ctx, vertical = true)?.let {
        columnArguments.add("verticalArrangement = $it")
    }
    ctx.imports.add("androidx.compose.foundation.layout.Column")
    val column = composeCallLines(level + 1, "Column", columnArguments, inner)
    return composeCallLines(level, composable, arguments, column)
}

/** Emits a lazy list, from bound items or from static children. */
internal fun emitComposeList(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val items = node.prop("items")
    val horizontal = composeCatalogKey(node.composeFirstText("orientation", "direction") ?: "") == "horizontal"
    if (items == null && node.children.isNotEmpty()) {
        return if (horizontal) emitComposeRow(node, ctx, level) else emitComposeColumn(node, ctx, level)
    }
    val composable = if (horizontal) "LazyRow" else "LazyColumn"
    val importBase =
        if (horizontal) {
            "androidx.compose.foundation.lazy.LazyRow"
        } else {
            "androidx.compose.foundation.lazy.LazyColumn"
        }
    ctx.imports.add(importBase)
    ctx.imports.add("androidx.compose.foundation.lazy.items")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    composeArrangementExpr(node, ctx, vertical = !horizontal)?.let {
        arguments.add((if (horizontal) "horizontalArrangement" else "verticalArrangement") + " = $it")
    }
    val itemsExpr =
        when (items) {
            is MtValue.Binding -> composeBindingExpr(items.path, ctx)
            is MtValue.ListValue -> composeValueExpr(items, ctx)
            else -> "emptyList<String>()"
        }
    val pad = "    ".repeat(level + 1)
    val body = mutableListOf<String>()
    val previousItem = ctx.itemVariable
    ctx.itemVariable = "item"
    val template = node.children.firstOrNull()
    val itemLines =
        if (template != null) {
            emitComposeNode(template, ctx, level + 2)
        } else {
            ctx.imports.add("androidx.compose.material3.ListItem")
            ctx.imports.add("androidx.compose.material3.Text")
            composeCallLines(
                level + 2,
                "ListItem",
                listOf("headlineContent = { Text(text = item.toString()) }"),
            )
        }
    ctx.itemVariable = previousItem
    body.add(pad + "items($itemsExpr) { item ->")
    body.addAll(itemLines)
    body.add(pad + "}")
    val rest = node.children.drop(1)
    if (rest.isNotEmpty()) {
        body.add(pad + "item {")
        body.addAll(emitComposeChildList(rest, ctx, level + 2))
        body.add(pad + "}")
    }
    return composeCallLines(level, composable, arguments, body)
}

/** Emits a Material list item with headline, supporting and slot content. */
internal fun emitComposeListItem(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.ListItem")
    ctx.imports.add("androidx.compose.material3.Text")
    val arguments = mutableListOf<String>()
    val headline = composeTextExpr(node, ctx, "headline", "title", "text", "label", default = "")
    arguments.add("headlineContent = { Text(text = $headline) }")
    val supporting = node.composeFirstText("supportingText", "subtitle")
    if (supporting != null || node.prop("supportingText") is MtValue.Binding) {
        val expr = composeTextExpr(node, ctx, "supportingText", "subtitle")
        arguments.add("supportingContent = { Text(text = $expr) }")
    }
    val overline = node.composeFirstText("overline")
    if (overline != null) {
        arguments.add("overlineContent = { Text(text = " + composeKotlinStringLiteral(overline) + ") }")
    }
    val leading = node.composeSlotChildren("leading")
    val leadingIcon = node.composeFirstText("leadingIcon", "icon")
    if (leading.isNotEmpty()) {
        arguments.add("leadingContent = {")
        arguments.addAll(emitComposeChildList(leading, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    } else if (leadingIcon != null) {
        val iconLines = composeIconLines(leadingIcon, null, ctx, 0)
        arguments.add("leadingContent = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    val trailing = node.composeSlotChildren("trailing")
    val trailingIcon = node.composeFirstText("trailingIcon")
    if (trailing.isNotEmpty()) {
        arguments.add("trailingContent = {")
        arguments.addAll(emitComposeChildList(trailing, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    } else if (trailingIcon != null) {
        val iconLines = composeIconLines(trailingIcon, null, ctx, 0)
        arguments.add("trailingContent = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) {
        ctx.imports.add("androidx.compose.material3.ListItemDefaults")
        arguments.add("colors = ListItemDefaults.colors(containerColor = $background)")
    }
    arguments.addAll(composeModifierArgument(node, ctx, includeClick = true))
    val content = node.composeSlotChildren("content")
    if (content.isEmpty()) return composeCallLines(level, "ListItem", arguments)
    val lines = mutableListOf<String>()
    lines.addAll(composeCallLines(level, "ListItem", arguments))
    lines.addAll(emitComposeChildList(content, ctx, level))
    return lines
}

/** Emits a scaffold with top bar, bottom bar, fab and content slots. */
internal fun emitComposeScaffold(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Scaffold")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    val topBar = node.composeSlotChildren("topBar")
    if (topBar.isNotEmpty()) {
        arguments.add("topBar = {")
        arguments.addAll(emitComposeChildList(topBar, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    }
    val bottomBar = node.composeSlotChildren("bottomBar")
    if (bottomBar.isNotEmpty()) {
        arguments.add("bottomBar = {")
        arguments.addAll(emitComposeChildList(bottomBar, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    }
    val fab = node.composeSlotChildren("fab")
    if (fab.isNotEmpty()) {
        arguments.add("floatingActionButton = {")
        arguments.addAll(emitComposeChildList(fab, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    }
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) arguments.add("containerColor = $background")
    val contentColor = composeColorExpr(node, ctx, "color")
    if (contentColor != null) arguments.add("contentColor = $contentColor")
    val pad = "    ".repeat(level)
    val innerPad = "    ".repeat(level + 1)
    val lines = mutableListOf<String>()
    lines.add(pad + "Scaffold(")
    for (argument in arguments) {
        when {
            argument == "}" -> lines.add(innerPad + "},")
            argument.endsWith("= {") -> lines.add(innerPad + argument)
            argument.startsWith(" ") -> lines.add(argument)
            else -> lines.add(innerPad + argument + ",")
        }
    }
    lines.add(pad + ") { innerPadding ->")
    ctx.imports.add("androidx.compose.foundation.layout.Box")
    ctx.imports.add("androidx.compose.foundation.layout.padding")
    ctx.imports.add("androidx.compose.ui.Modifier")
    val content = emitComposeChildren(node, ctx, level + 2)
    lines.addAll(
        composeCallLines(
            level + 1,
            "Box",
            listOf("modifier = Modifier.padding(innerPadding)"),
            content,
        ),
    )
    lines.add(pad + "}")
    return lines
}

/** Emits a scrollable column or row. */
internal fun emitComposeScroll(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val horizontal = composeCatalogKey(node.composeFirstText("direction", "orientation") ?: "") == "horizontal"
    val base = mutableListOf<String>()
    if (horizontal) {
        ctx.imports.add("androidx.compose.foundation.horizontalScroll")
        ctx.imports.add("androidx.compose.foundation.rememberScrollState")
        base.add("horizontalScroll(rememberScrollState())")
    } else {
        ctx.imports.add("androidx.compose.foundation.verticalScroll")
        ctx.imports.add("androidx.compose.foundation.rememberScrollState")
        base.add("verticalScroll(rememberScrollState())")
    }
    val composable = if (horizontal) "Row" else "Column"
    ctx.imports.add("androidx.compose.foundation.layout.$composable")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx, base))
    composeArrangementExpr(node, ctx, vertical = !horizontal)?.let {
        arguments.add((if (horizontal) "verticalArrangement" else "horizontalArrangement") + " = $it")
    }
    return composeCallLines(level, composable, arguments, emitComposeChildren(node, ctx, level + 1))
}

/** Emits a lazy vertical or horizontal grid. */
internal fun emitComposeGrid(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val horizontal = composeCatalogKey(node.composeFirstText("orientation", "direction") ?: "") == "horizontal"
    val composable = if (horizontal) "LazyHorizontalGrid" else "LazyVerticalGrid"
    ctx.imports.add("androidx.compose.foundation.lazy.grid.$composable")
    ctx.imports.add("androidx.compose.foundation.lazy.grid.GridCells")
    ctx.imports.add("androidx.compose.foundation.lazy.grid.items")
    val arguments = mutableListOf<String>()
    val columns = node.composeNumberProp("columns")?.toInt()
    val cellSize = node.composeNumberProp("cellSize")
    val cells =
        when {
            columns != null && columns > 0 -> {
                "GridCells.Fixed($columns)"
            }

            cellSize != null -> {
                ctx.imports.add("androidx.compose.ui.unit.dp")
                "GridCells.Adaptive(minSize = " + composeFormatNumber(cellSize) + ".dp)"
            }

            else -> {
                "GridCells.Fixed(2)"
            }
        }
    arguments.add((if (horizontal) "rows" else "columns") + " = $cells")
    arguments.addAll(composeModifierArgument(node, ctx))
    val gap = node.composeNumberProp("gap")
    if (gap != null && gap > 0) {
        ctx.imports.add("androidx.compose.foundation.layout.Arrangement")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        val spaced = "Arrangement.spacedBy(" + composeFormatNumber(gap) + ".dp)"
        arguments.add("horizontalArrangement = $spaced")
        arguments.add("verticalArrangement = $spaced")
    }
    val padding = composeInsetsExpr(node, ctx, "padding")
    if (padding != null) {
        ctx.imports.add("androidx.compose.foundation.layout.PaddingValues")
        arguments.add("contentPadding = PaddingValues($padding)")
    }
    val items = node.prop("items")
    val pad = "    ".repeat(level + 1)
    val body = mutableListOf<String>()
    if (items != null) {
        val itemsExpr =
            when (items) {
                is MtValue.Binding -> composeBindingExpr(items.path, ctx)
                is MtValue.ListValue -> composeValueExpr(items, ctx)
                else -> "emptyList<String>()"
            }
        val previousItem = ctx.itemVariable
        ctx.itemVariable = "item"
        val template = node.children.firstOrNull()
        val itemLines =
            if (template != null) {
                emitComposeNode(template, ctx, level + 2)
            } else {
                ctx.imports.add("androidx.compose.material3.Text")
                composeCallLines(level + 2, "Text", listOf("text = item.toString()"))
            }
        ctx.itemVariable = previousItem
        body.add(pad + "items($itemsExpr) { item ->")
        body.addAll(itemLines)
        body.add(pad + "}")
    } else {
        for (child in node.composeSlotChildren("content")) {
            body.add(pad + "item {")
            body.addAll(emitComposeNode(child, ctx, level + 2))
            body.add(pad + "}")
        }
    }
    return composeCallLines(level, composable, arguments, body)
}

/** Emits fixed or weighted spacer space. */
internal fun emitComposeSpacer(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.layout.Spacer")
    val arguments = composeModifierArgument(node, ctx)
    if (arguments.isEmpty()) {
        ctx.imports.add("androidx.compose.foundation.layout.size")
        ctx.imports.add("androidx.compose.ui.Modifier")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        val size =
            node.composeNumberProp("size") ?: node.composeNumberProp("height")
                ?: node.composeNumberProp("width") ?: 8.0
        return composeCallLines(
            level,
            "Spacer",
            listOf("modifier = Modifier.size(" + composeFormatNumber(size) + ".dp)"),
        )
    }
    return composeCallLines(level, "Spacer", arguments)
}

/** Emits a horizontal or vertical divider. */
internal fun emitComposeDivider(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val vertical = composeCatalogKey(node.composeFirstText("orientation") ?: "") == "vertical"
    val composable = if (vertical) "VerticalDivider" else "HorizontalDivider"
    ctx.imports.add("androidx.compose.material3.$composable")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    val thickness = composeDpExpr(node, ctx, "thickness", "height")
    if (thickness != null && !vertical) arguments.add("thickness = $thickness")
    if (thickness != null && vertical) arguments.add("thickness = $thickness")
    val color = composeColorExpr(node, ctx, "color", "background")
    if (color != null) arguments.add("color = $color")
    return composeCallLines(level, composable, arguments)
}
