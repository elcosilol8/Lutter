
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Input, selection and chrome node emission for Compose.
 *
 * Emits a Material text field with label, hint, icons and error state.
 */
internal fun emitComposeTextField(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val variant = composeCatalogKey(node.composeFirstText("variant") ?: "outlined")
    val composable = if (variant == "filled") "TextField" else "OutlinedTextField"
    ctx.imports.add("androidx.compose.material3.$composable")
    ctx.imports.add("androidx.compose.material3.Text")
    val lines = mutableListOf<String>()
    val binding =
        node.prop("value") as? MtValue.Binding
            ?: node.prop("text") as? MtValue.Binding
    val valueExpr: String
    val onValueChange: String
    if (binding != null) {
        valueExpr = composeBindingExpr(binding.path, ctx)
        val callback = composeChangeCallbackName(node, "text")
        onValueChange = if (ctx.hasCallbacks) "{ callbacks.$callback(it) }" else "{ }"
    } else {
        val initial = node.composeFirstText("value", "text") ?: ""
        val local =
            composeLocalState(
                node,
                ctx,
                level,
                "text",
                composeKotlinStringLiteral(initial),
                lines,
            )
        valueExpr = local
        onValueChange = "{ $local = it }"
    }
    val arguments = mutableListOf<String>()
    arguments.add("value = $valueExpr")
    arguments.add("onValueChange = $onValueChange")
    arguments.addAll(composeModifierArgument(node, ctx))
    val label = node.composeFirstText("label")
    if (label != null || node.prop("label") is MtValue.Binding) {
        arguments.add("label = { Text(text = " + composeTextExpr(node, ctx, "label") + ") }")
    }
    val placeholder = node.composeFirstText("placeholder")
    if (placeholder != null || node.prop("placeholder") is MtValue.Binding) {
        arguments.add(
            "placeholder = { Text(text = " + composeTextExpr(node, ctx, "placeholder") + ") }",
        )
    }
    val leading = node.composeFirstText("leadingIcon", "icon")
    if (leading != null) {
        val iconLines = composeIconLines(leading, null, ctx, 0)
        arguments.add("leadingIcon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    val trailing = node.composeFirstText("trailingIcon")
    if (trailing != null) {
        val iconLines = composeIconLines(trailing, null, ctx, 0)
        arguments.add("trailingIcon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    val helper = node.composeFirstText("helperText")
    val error = node.composeFirstText("error")
    if (helper != null || error != null) {
        val supporting = error ?: helper ?: ""
        val propName = if (error != null) "error" else "helperText"
        arguments.add(
            "supportingText = { Text(text = " + composeTextExpr(node, ctx, propName) + ") }",
        )
        if (supporting.isEmpty()) arguments.removeLast()
    }
    if (error != null) arguments.add("isError = true")
    if (node.prop("enabled") != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    if (node.composeBoolProp("readOnly") == true) arguments.add("readOnly = true")
    val singleLine = node.composeBoolProp("singleLine")
    val maxLines = node.composeNumberProp("maxLines")?.toInt()
    if (singleLine == true || maxLines == 1) {
        arguments.add("singleLine = true")
    } else if (maxLines != null && maxLines > 1) {
        arguments.add("maxLines = $maxLines")
    }
    val minLines = node.composeNumberProp("minLines")?.toInt()
    if (minLines != null && minLines > 1) arguments.add("minLines = $minLines")
    val inputType = node.composeFirstText("inputType", "keyboardType")
    if (inputType != null) {
        val keyboard = composeKeyboardTypes[composeCatalogKey(inputType)]
        if (keyboard != null) {
            ctx.imports.add("androidx.compose.foundation.text.KeyboardOptions")
            ctx.imports.add("androidx.compose.ui.text.input.KeyboardType")
            arguments.add("keyboardOptions = KeyboardOptions(keyboardType = $keyboard)")
        }
        if (composeCatalogKey(inputType) == "password") {
            ctx.imports.add("androidx.compose.ui.text.input.PasswordVisualTransformation")
            arguments.add("visualTransformation = PasswordVisualTransformation()")
        }
    }
    composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
    lines.addAll(composeCallLines(level, composable, arguments))
    return lines
}

/** Shared checked state resolution for switch and checkbox nodes. */
internal fun composeCheckedState(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
    lines: MutableList<String>,
): Pair<String, String> {
    val binding =
        node.prop("checked") as? MtValue.Binding
            ?: node.prop("selected") as? MtValue.Binding
    if (binding != null) {
        val expr = composeBindingExpr(binding.path, ctx)
        val callback = composeChangeCallbackName(node, "checked")
        val change = if (ctx.hasCallbacks) "{ callbacks.$callback(it) }" else "{ }"
        return expr to change
    }
    val initial = node.composeBoolProp("checked") ?: node.composeBoolProp("selected") ?: false
    val local = composeLocalState(node, ctx, level, "checked", initial.toString(), lines)
    return local to "{ $local = it }"
}

/** Emits a switch, wrapped in a labeled row when a label is present. */
internal fun emitComposeSwitch(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Switch")
    val lines = mutableListOf<String>()
    val (checked, onChange) = composeCheckedState(node, ctx, level, lines)
    val arguments = mutableListOf<String>()
    arguments.add("checked = $checked")
    arguments.add("onCheckedChange = $onChange")
    val label = node.composeFirstText("label", "text")
    if (label == null) {
        arguments.addAll(composeModifierArgument(node, ctx))
        if (node.prop("enabled") != null) {
            arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
        }
        val thumbIcon = node.composeFirstText("icon")
        if (thumbIcon != null) {
            val iconLines = composeIconLines(thumbIcon, null, ctx, 0)
            arguments.add("thumbContent = { " + iconLines.joinToString(" ") { it.trim() } + " }")
        }
        lines.addAll(composeCallLines(level, "Switch", arguments))
        return lines
    }
    ctx.imports.add("androidx.compose.foundation.layout.Arrangement")
    ctx.imports.add("androidx.compose.foundation.layout.Row")
    ctx.imports.add("androidx.compose.foundation.layout.fillMaxWidth")
    ctx.imports.add("androidx.compose.material3.Text")
    ctx.imports.add("androidx.compose.ui.Alignment")
    ctx.imports.add("androidx.compose.ui.Modifier")
    if (node.prop("enabled") != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    val rowArguments = mutableListOf<String>()
    rowArguments.addAll(composeModifierArgument(node, ctx, listOf("fillMaxWidth()")))
    rowArguments.add("horizontalArrangement = Arrangement.SpaceBetween")
    rowArguments.add("verticalAlignment = Alignment.CenterVertically")
    val content = mutableListOf<String>()
    content.addAll(
        composeCallLines(
            level + 1,
            "Text",
            listOf("text = " + composeTextExpr(node, ctx, "label", "text")),
        ),
    )
    content.addAll(composeCallLines(level + 1, "Switch", arguments))
    lines.addAll(composeCallLines(level, "Row", rowArguments, content))
    return lines
}

/** Emits a checkbox, wrapped in a labeled row when a label is present. */
internal fun emitComposeCheckbox(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Checkbox")
    val lines = mutableListOf<String>()
    val (checked, onChange) = composeCheckedState(node, ctx, level, lines)
    val arguments = mutableListOf<String>()
    arguments.add("checked = $checked")
    arguments.add("onCheckedChange = $onChange")
    if (node.prop("enabled") != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    val label = node.composeFirstText("label", "text")
    if (label == null) {
        arguments.addAll(composeModifierArgument(node, ctx))
        lines.addAll(composeCallLines(level, "Checkbox", arguments))
        return lines
    }
    ctx.imports.add("androidx.compose.foundation.layout.Row")
    ctx.imports.add("androidx.compose.material3.Text")
    ctx.imports.add("androidx.compose.ui.Alignment")
    val rowArguments = mutableListOf<String>()
    rowArguments.addAll(composeModifierArgument(node, ctx, includeClick = true))
    rowArguments.add("verticalAlignment = Alignment.CenterVertically")
    val content = mutableListOf<String>()
    content.addAll(composeCallLines(level + 1, "Checkbox", arguments))
    content.addAll(
        composeCallLines(
            level + 1,
            "Text",
            listOf("text = " + composeTextExpr(node, ctx, "label", "text")),
        ),
    )
    lines.addAll(composeCallLines(level, "Row", rowArguments, content))
    return lines
}

/** Emits a slider with range, steps and optional value label. */
internal fun emitComposeSlider(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Slider")
    val lines = mutableListOf<String>()
    val min = node.composeNumberProp("min") ?: 0.0
    val max = node.composeNumberProp("max") ?: 1.0
    val binding = node.prop("value") as? MtValue.Binding
    val valueExpr: String
    val onChange: String
    if (binding != null) {
        valueExpr = composeBindingExpr(binding.path, ctx)
        val callback = composeChangeCallbackName(node, "value")
        onChange = if (ctx.hasCallbacks) "{ callbacks.$callback(it) }" else "{ }"
    } else {
        val initial = node.composeNumberProp("value") ?: min
        val local =
            composeLocalState(
                node,
                ctx,
                level,
                "value",
                composeFloatLiteral(initial),
                lines,
            )
        valueExpr = local
        onChange = "{ $local = it }"
    }
    val arguments = mutableListOf<String>()
    arguments.add("value = $valueExpr")
    arguments.add("onValueChange = $onChange")
    arguments.addAll(composeModifierArgument(node, ctx))
    if (min != 0.0 || max != 1.0) {
        arguments.add(
            "valueRange = " + composeFloatLiteral(min) + ".." + composeFloatLiteral(max),
        )
    }
    val steps = node.composeNumberProp("steps")?.toInt()
    if (steps != null && steps > 0) arguments.add("steps = $steps")
    if (node.prop("enabled") != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    val label = node.composeFirstText("label")
    if (label == null) {
        lines.addAll(composeCallLines(level, "Slider", arguments))
        return lines
    }
    ctx.imports.add("androidx.compose.foundation.layout.Column")
    ctx.imports.add("androidx.compose.material3.Text")
    val content = mutableListOf<String>()
    content.addAll(
        composeCallLines(
            level + 1,
            "Text",
            listOf("text = " + composeTextExpr(node, ctx, "label")),
        ),
    )
    content.addAll(composeCallLines(level + 1, "Slider", arguments))
    lines.addAll(composeCallLines(level, "Column", emptyList(), content))
    return lines
}

/** Emits a top app bar with title, navigation icon and actions. */
internal fun emitComposeTopBar(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val variant = composeCatalogKey(node.composeFirstText("variant") ?: "small")
    val composable =
        when (variant) {
            "center", "centeraligned" -> "CenterAlignedTopAppBar"
            "medium" -> "MediumTopAppBar"
            "large" -> "LargeTopAppBar"
            else -> "TopAppBar"
        }
    ctx.imports.add("androidx.compose.material3.$composable")
    ctx.imports.add("androidx.compose.material3.ExperimentalMaterial3Api")
    ctx.imports.add("androidx.compose.material3.Text")
    val arguments = mutableListOf<String>()
    val titleExpr = composeTextExpr(node, ctx, "title", "text", "label")
    arguments.add("title = { Text(text = $titleExpr) }")
    arguments.addAll(composeModifierArgument(node, ctx))
    val navigationIcon = node.composeFirstText("icon", "leadingIcon", "navigationIcon")
    val navigationChildren = node.composeSlotChildren("navigation")
    if (navigationChildren.isNotEmpty()) {
        arguments.add("navigationIcon = {")
        arguments.addAll(emitComposeChildList(navigationChildren, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    } else if (navigationIcon != null) {
        val click = composeClickLambda(node, ctx) ?: "{ onNavigate(\"back\") }"
        val iconLines = composeIconLines(navigationIcon, "Back", ctx, 0)
        ctx.imports.add("androidx.compose.material3.IconButton")
        arguments.add(
            "navigationIcon = { IconButton(onClick = $click) { " +
                iconLines.joinToString(" ") { it.trim() } + " } }",
        )
    }
    val actions = node.composeSlotChildren("actions")
    if (actions.isNotEmpty()) {
        arguments.add("actions = {")
        arguments.addAll(emitComposeChildList(actions, ctx, level + 2).map { "    $it" })
        arguments.add("}")
    }
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) {
        ctx.imports.add("androidx.compose.material3.TopAppBarDefaults")
        val factory =
            when (composable) {
                "CenterAlignedTopAppBar" -> "centerAlignedTopAppBarColors"
                "MediumTopAppBar" -> "mediumTopAppBarColors"
                "LargeTopAppBar" -> "largeTopAppBarColors"
                else -> "topAppBarColors"
            }
        arguments.add("colors = TopAppBarDefaults.$factory(containerColor = $background)")
    }
    val pad = "    ".repeat(level)
    val lines = mutableListOf<String>()
    lines.add(pad + "@OptIn(ExperimentalMaterial3Api::class)")
    lines.addAll(composeCallLines(level, composable, arguments))
    return lines
}

/** Navigation item labels and icons declared on a bar or tabs node. */
internal fun composeBarItems(node: MtNode): List<Pair<String, String?>> {
    val children = node.composeSlotChildren("content")
    if (children.isNotEmpty()) {
        return children.map { child ->
            val label = child.composeFirstText("label", "text", "title") ?: child.id.value
            label to child.composeFirstText("icon")
        }
    }
    val items = node.prop("items")
    if (items is MtValue.ListValue) {
        return items.items.map { item ->
            when (item) {
                is MtValue.Text -> {
                    item.value to null
                }

                is MtValue.MapValue -> {
                    val label = (item.entries["label"] as? MtValue.Text)?.value ?: "Item"
                    val icon = (item.entries["icon"] as? MtValue.Text)?.value
                    label to icon
                }

                else -> {
                    "Item" to null
                }
            }
        }
    }
    return emptyList()
}

/** Emits a bottom navigation bar with selectable items. */
internal fun emitComposeBottomBar(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.NavigationBar")
    ctx.imports.add("androidx.compose.material3.NavigationBarItem")
    ctx.imports.add("androidx.compose.material3.Text")
    val lines = mutableListOf<String>()
    val binding = node.prop("selectedIndex") as? MtValue.Binding
    val selectedExpr: String
    if (binding != null) {
        selectedExpr = composeBindingExpr(binding.path, ctx)
    } else {
        val initial = node.composeNumberProp("selectedIndex")?.toInt() ?: 0
        selectedExpr = composeLocalState(node, ctx, level, "selected", initial.toString(), lines)
    }
    val callback = "on" + composePascalCase(node.id.value, "Selection") + "Selected"
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx))
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) arguments.add("containerColor = $background")
    val contentColor = composeColorExpr(node, ctx, "color")
    if (contentColor != null) arguments.add("contentColor = $contentColor")
    val items = composeBarItems(node)
    val routes = node.composeSlotChildren("content").map { it.composeFirstText("route") }
    val content = mutableListOf<String>()
    val pad = "    ".repeat(level + 1)
    if (items.isEmpty()) {
        content.add(pad + "NavigationBarItem(")
        content.add(pad + "    selected = true,")
        content.add(pad + "    onClick = { },")
        content.add(pad + "    icon = { Text(text = \"Home\") },")
        content.add(pad + "    label = { Text(text = \"Home\") },")
        content.add(pad + ")")
    }
    for ((index, item) in items.withIndex()) {
        val route = routes.getOrNull(index)
        val onClick =
            when {
                route != null -> "{ onNavigate(" + composeKotlinStringLiteral(route) + ") }"
                binding != null && ctx.hasCallbacks -> "{ callbacks.$callback($index) }"
                else -> "{ $selectedExpr = $index }"
            }
        val itemArguments = mutableListOf<String>()
        itemArguments.add("selected = $selectedExpr == $index")
        itemArguments.add("onClick = $onClick")
        val icon = item.second ?: "home"
        val iconLines = composeIconLines(icon, item.first, ctx, 0)
        itemArguments.add("icon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
        itemArguments.add("label = { Text(text = " + composeKotlinStringLiteral(item.first) + ") }")
        content.addAll(composeCallLines(level + 1, "NavigationBarItem", itemArguments))
    }
    lines.addAll(composeCallLines(level, "NavigationBar", arguments, content))
    return lines
}

/** Emits a tab row with optional per tab content below it. */
internal fun emitComposeTabs(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Tab")
    ctx.imports.add("androidx.compose.material3.TabRow")
    ctx.imports.add("androidx.compose.material3.Text")
    val lines = mutableListOf<String>()
    val binding = node.prop("selectedIndex") as? MtValue.Binding
    val selectedExpr: String
    if (binding != null) {
        selectedExpr = composeBindingExpr(binding.path, ctx)
    } else {
        val initial = node.composeNumberProp("selectedIndex")?.toInt() ?: 0
        selectedExpr = composeLocalState(node, ctx, level, "selected", initial.toString(), lines)
    }
    val callback = "on" + composePascalCase(node.id.value, "Selection") + "Selected"
    val items = composeBarItems(node)
    val arguments = mutableListOf<String>()
    arguments.add("selectedTabIndex = $selectedExpr")
    arguments.addAll(composeModifierArgument(node, ctx))
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) arguments.add("containerColor = $background")
    val contentColor = composeColorExpr(node, ctx, "color")
    if (contentColor != null) arguments.add("contentColor = $contentColor")
    val content = mutableListOf<String>()
    for ((index, item) in items.withIndex()) {
        val onClick =
            if (binding != null && ctx.hasCallbacks) {
                "{ callbacks.$callback($index) }"
            } else {
                "{ $selectedExpr = $index }"
            }
        val tabArguments = mutableListOf<String>()
        tabArguments.add("selected = $selectedExpr == $index")
        tabArguments.add("onClick = $onClick")
        tabArguments.add("text = { Text(text = " + composeKotlinStringLiteral(item.first) + ") }")
        if (item.second != null) {
            val iconLines = composeIconLines(item.second!!, item.first, ctx, 0)
            tabArguments.add("icon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
        }
        content.addAll(composeCallLines(level + 1, "Tab", tabArguments))
    }
    val tabContent = node.children.filter { it.slot == "content" || it.slot == "panel" }
    val declaredTabs = node.children.filter { it.slot == null }
    val panels = if (tabContent.isNotEmpty()) tabContent else emptyList()
    if (panels.isEmpty() || declaredTabs.isEmpty()) {
        lines.addAll(composeCallLines(level, "TabRow", arguments, content))
        return lines
    }
    ctx.imports.add("androidx.compose.foundation.layout.Column")
    val columnContent = mutableListOf<String>()
    columnContent.addAll(composeCallLines(level + 1, "TabRow", arguments, content))
    val pad = "    ".repeat(level + 1)
    columnContent.add(pad + "when ($selectedExpr) {")
    for ((index, panel) in panels.withIndex()) {
        columnContent.add(pad + "    $index -> {")
        columnContent.addAll(emitComposeNode(panel, ctx, level + 3))
        columnContent.add(pad + "    }")
    }
    columnContent.add(pad + "    else -> { }")
    columnContent.add(pad + "}")
    lines.addAll(composeCallLines(level, "Column", emptyList(), columnContent))
    return lines
}

/** Emits an alert dialog guarded by visibility state. */
internal fun emitComposeDialog(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.AlertDialog")
    ctx.imports.add("androidx.compose.material3.Text")
    ctx.imports.add("androidx.compose.material3.TextButton")
    val lines = mutableListOf<String>()
    val binding = node.prop("visible") as? MtValue.Binding
    val visibleExpr: String
    val dismissExpr: String
    if (binding != null) {
        visibleExpr = composeBindingExpr(binding.path, ctx)
        val action = node.composeFirstText("onDismiss", "onClick")
        dismissExpr =
            if (action != null && ctx.hasCallbacks) {
                "{ callbacks." + composeSafeIdentifier(action, "onDismiss") + "() }"
            } else {
                "{ }"
            }
    } else {
        val initial = node.composeBoolProp("visible") ?: true
        val local = composeLocalState(node, ctx, level, "visible", initial.toString(), lines)
        visibleExpr = local
        dismissExpr = "{ $local = false }"
    }
    val arguments = mutableListOf<String>()
    arguments.add("onDismissRequest = $dismissExpr")
    val title = node.composeFirstText("title", "label")
    if (title != null || node.prop("title") is MtValue.Binding) {
        arguments.add("title = { Text(text = " + composeTextExpr(node, ctx, "title", "label") + ") }")
    }
    val children = node.composeSlotChildren("content")
    val text = node.composeFirstText("text")
    if (children.isNotEmpty()) {
        arguments.add("text = {")
        arguments.addAll(emitComposeChildList(children, ctx, level + 1).map { "    $it" })
        arguments.add("}")
    } else if (text != null || node.prop("text") is MtValue.Binding) {
        arguments.add("text = { Text(text = " + composeTextExpr(node, ctx, "text") + ") }")
    }
    val confirmLabel = node.composeFirstText("confirmLabel") ?: "OK"
    val confirmClick = composeClickLambda(node, ctx) ?: dismissExpr
    arguments.add(
        "confirmButton = { TextButton(onClick = $confirmClick) { Text(text = " +
            composeKotlinStringLiteral(confirmLabel) + ") } }",
    )
    val dismissLabel = node.composeFirstText("dismissLabel")
    if (dismissLabel != null) {
        arguments.add(
            "dismissButton = { TextButton(onClick = $dismissExpr) { Text(text = " +
                composeKotlinStringLiteral(dismissLabel) + ") } }",
        )
    }
    val icon = node.composeFirstText("icon")
    if (icon != null) {
        val iconLines = composeIconLines(icon, null, ctx, 0)
        arguments.add("icon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) arguments.add("containerColor = $background")
    val dialogLines = composeCallLines(level, "AlertDialog", arguments)
    lines.addAll(composeGuarded(level, visibleExpr, dialogLines))
    return lines
}
