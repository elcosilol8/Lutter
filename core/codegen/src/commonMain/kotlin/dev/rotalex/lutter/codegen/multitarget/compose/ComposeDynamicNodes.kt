
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Component instance, conditional and repeat emission for Compose.
 *
 * Property names consumed by layout rather than passed to components.
 */
internal val composeInstanceReservedProps: Set<String> =
    setOf(
        "component",
        "visible",
        "onClick",
        "route",
        "contentDescription",
        "testTag",
    )

/** Emits an instantiation of a document component. */
internal fun emitComposeComponentInstance(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val reference = node.composeFirstText("component", "name", "text") ?: node.id.value
    val component = ctx.findComponent(reference)
    val function = composeComponentFunctionName(component?.name ?: reference)
    if (component != null) {
        ctx.imports.add(ctx.options.subPackage("components") + "." + function)
    }
    val arguments = mutableListOf<String>()
    val declared = component?.params?.map { it.name }?.toSet() ?: emptySet()
    for (prop in node.props) {
        if (prop.name in composeInstanceReservedProps) continue
        if (declared.isNotEmpty() && prop.name !in declared) continue
        val parameter = composeSafeIdentifier(prop.name)
        arguments.add(parameter + " = " + composeComponentArgumentExpr(prop, ctx))
    }
    if (component != null) {
        for (param in component.params) {
            if (node.prop(param.name) == null && param.required && param.default == null) {
                arguments.add(
                    composeSafeIdentifier(param.name) + " = " +
                        composeDefaultForType(param.type, ctx),
                )
            }
        }
    }
    val modifier = composeModifierExpr(node, ctx)
    if (modifier != null && (declared.isEmpty() || "modifier" in declared)) {
        arguments.add("modifier = $modifier")
    }
    val click = composeClickLambda(node, ctx)
    if (click != null && (declared.isEmpty() || "onClick" in declared)) {
        arguments.add("onClick = $click")
    }
    val children = node.composeSlotChildren("content")
    if (children.isEmpty()) {
        return composeCallLines(level, function, arguments)
    }
    return composeCallLines(
        level,
        function,
        arguments,
        emitComposeChildList(children, ctx, level + 1),
        trailingParameter = "content",
    )
}

/** Argument expression for one component instance property. */
internal fun composeComponentArgumentExpr(
    prop: MtProp,
    ctx: ComposeEmitContext,
): String =
    when (prop.value) {
        is MtValue.Text -> composeKotlinStringLiteral((prop.value as MtValue.Text).value)
        else -> composeValueExpr(prop.value, ctx)
    }

/** Default expression for a required component parameter type. */
internal fun composeDefaultForType(
    type: String,
    ctx: ComposeEmitContext,
): String {
    val catalogKey = composeCatalogKey(type)
    return when (catalogKey) {
        "string", "text" -> {
            "\"\""
        }

        "int", "integer", "long" -> {
            "0"
        }

        "double", "float", "number" -> {
            "0.0"
        }

        "boolean", "bool" -> {
            "false"
        }

        "color" -> {
            ctx.imports.add("androidx.compose.ui.graphics.Color")
            "Color.Unspecified"
        }

        "list", "collection" -> {
            "emptyList()"
        }

        else -> {
            "\"\""
        }
    }
}

/** Kotlin type for a component parameter declaration. */
internal fun composeParameterType(
    param: MtParam,
    ctx: ComposeEmitContext,
): String {
    val catalogKey = composeCatalogKey(param.type)
    return when (catalogKey) {
        "string", "text" -> {
            "String"
        }

        "int", "integer" -> {
            "Int"
        }

        "long" -> {
            "Long"
        }

        "double", "number" -> {
            "Double"
        }

        "float" -> {
            "Float"
        }

        "boolean", "bool" -> {
            "Boolean"
        }

        "color" -> {
            ctx.imports.add("androidx.compose.ui.graphics.Color")
            "Color"
        }

        "dp", "dimension" -> {
            ctx.imports.add("androidx.compose.ui.unit.Dp")
            "Dp"
        }

        "sp", "fontsize" -> {
            ctx.imports.add("androidx.compose.ui.unit.TextUnit")
            "TextUnit"
        }

        "list", "collection" -> {
            "List<String>"
        }

        "action", "callback", "function" -> {
            "() -> Unit"
        }

        else -> {
            param.type.ifBlank { "String" }
        }
    }
}

/** Emits conditional children with an optional else branch. */
internal fun emitComposeConditional(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val condition = composeConditionExpr(node, ctx) ?: "true"
    val pad = "    ".repeat(level)
    val lines = mutableListOf<String>()
    lines.add(pad + "if ($condition) {")
    lines.addAll(emitComposeChildren(node, ctx, level + 1, "content"))
    val elseChildren = node.composeSlotChildren("else")
    if (elseChildren.isNotEmpty()) {
        lines.add(pad + "} else {")
        lines.addAll(emitComposeChildList(elseChildren, ctx, level + 1))
    }
    lines.add(pad + "}")
    return lines
}

/** Emits children repeated for each item of a bound or literal collection. */
internal fun emitComposeRepeat(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val items = node.prop("items") ?: node.prop("value")
    val itemsExpr =
        when (items) {
            is MtValue.Binding -> composeBindingExpr(items.path, ctx)
            is MtValue.ListValue -> composeValueExpr(items, ctx)
            is MtValue.Text -> composeBindingExpr(items.value, ctx)
            else -> "emptyList<String>()"
        }
    val lazy =
        node.composeBoolProp("lazy") == true ||
            composeCatalogKey(node.composeFirstText("variant") ?: "") == "lazy"
    val pad = "    ".repeat(level)
    val previousItem = ctx.itemVariable
    ctx.repeatDepth++
    val itemVariable = if (ctx.repeatDepth == 1) "item" else "item" + ctx.repeatDepth
    ctx.itemVariable = itemVariable
    val template = node.composeSlotChildren("content")
    val body = emitComposeChildList(template, ctx, level + 1)
    ctx.itemVariable = previousItem
    ctx.repeatDepth--
    if (lazy) {
        ctx.imports.add("androidx.compose.foundation.lazy.LazyColumn")
        ctx.imports.add("androidx.compose.foundation.lazy.items")
        val arguments = composeModifierArgument(node, ctx)
        val inner = mutableListOf<String>()
        val innerPad = "    ".repeat(level + 1)
        val keyPath = node.composeFirstText("itemKey", "key")
        if (keyPath != null) {
            val keyExpr = composeRepeatKeyExpr(keyPath, itemVariable)
            inner.add(innerPad + "items($itemsExpr, key = { $itemVariable -> $keyExpr }) { $itemVariable ->")
        } else {
            inner.add(innerPad + "items($itemsExpr) { $itemVariable ->")
        }
        inner.addAll(body.composeIndented(1))
        inner.add(innerPad + "}")
        return composeCallLines(level, "LazyColumn", arguments, inner)
    }
    val lines = mutableListOf<String>()
    lines.add(pad + "for ($itemVariable in $itemsExpr) {")
    if (body.isEmpty()) {
        ctx.imports.add("androidx.compose.material3.Text")
        lines.addAll(
            composeCallLines(
                level + 1,
                "Text",
                listOf("text = $itemVariable.toString()"),
            ),
        )
    } else {
        lines.addAll(body)
    }
    lines.add(pad + "}")
    return lines
}

/** Key expression for a repeated item from a key path. */
internal fun composeRepeatKeyExpr(
    keyPath: String,
    itemVariable: String,
): String {
    val segments = composeBindingSegments(keyPath).dropWhile { it == "item" }
    if (segments.isEmpty()) return itemVariable + ".toString()"
    return itemVariable + segments.joinToString("") { "." + composeSafeIdentifier(it) }
}

/**
 * Generates one component file: the composable function with typed parameters,
 * an optional content slot and a preview.
 */
internal fun generateComposeComponentFile(
    document: MtDocument,
    component: MtComponent,
    options: ComposeBackendOptions,
): MtGeneratedFile {
    val ctx = ComposeEmitContext(document, options, component = component)
    ctx.imports.add("androidx.compose.runtime.Composable")
    ctx.imports.add("androidx.compose.ui.Modifier")
    val function = composeComponentFunctionName(component.name)
    val body = mutableListOf<String>()
    body.add("/** Generated component " + component.name + ". */")
    body.add("@Composable")
    body.add("fun $function(")
    for (param in component.params) {
        val type = composeParameterType(param, ctx)
        val default = param.default
        val suffix =
            when {
                default != null -> " = " + composeValueExpr(default, ctx)
                !param.required -> " = " + composeDefaultForType(param.type, ctx)
                else -> ""
            }
        body.add("    " + composeSafeIdentifier(param.name) + ": $type$suffix,")
    }
    body.add("    modifier: Modifier = Modifier,")
    body.add("    onClick: (() -> Unit)? = null,")
    body.add("    onNavigate: (String) -> Unit = { },")
    body.add("    onAction: (String) -> Unit = { },")
    body.add("    content: @Composable () -> Unit = { },")
    body.add(") {")
    val rootLines = emitComposeNode(component.root, ctx, 1)
    body.addAll(rootLines)
    body.add("    content()")
    body.add("}")
    if (options.generatePreviews) {
        body.add("")
        body.addAll(composeComponentPreviewLines(document, component, options, ctx))
    }
    val content =
        composeKotlinFile(
            options.subPackage("components"),
            ctx.imports,
            body,
            "Generated component " + component.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.filePath("components", function + ".kt"), content)
}

/** Preview function lines for a component. */
internal fun composeComponentPreviewLines(
    document: MtDocument,
    component: MtComponent,
    options: ComposeBackendOptions,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.ui.tooling.preview.Preview")
    ctx.imports.add(options.subPackage("theme") + "." + options.themeFunctionName)
    val function = composeComponentFunctionName(component.name)
    val required = component.params.filter { it.required && it.default == null }
    val arguments =
        required.joinToString(", ") { param ->
            composeSafeIdentifier(param.name) + " = " + composeDefaultForType(param.type, ctx)
        }
    return listOf(
        "/** Preview of the " + component.name + " component. */",
        "@Preview(showBackground = true)",
        "@Composable",
        "private fun " + function + "Preview() {",
        "    " + options.themeFunctionName + " {",
        "        $function($arguments)",
        "    }",
        "}",
    )
}
