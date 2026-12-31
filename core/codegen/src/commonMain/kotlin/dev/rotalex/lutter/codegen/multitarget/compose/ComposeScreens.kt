/**
 * Screen composable generation for the Compose backend.
 */
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Generates one screen file: the screen composable receiving immutable state
 * and callbacks, plus a preview wired with no-op callbacks.
 */
internal fun generateComposeScreenFile(
    document: MtDocument,
    screen: MtScreen,
    options: ComposeBackendOptions,
): MtGeneratedFile {
    val ctx = ComposeEmitContext(document, options, screen = screen)
    ctx.imports.add("androidx.compose.runtime.Composable")
    ctx.imports.add("androidx.compose.ui.Modifier")
    if (options.generateState) {
        ctx.imports.add(options.subPackage("state") + "." + composeStateTypeName(screen.name))
        ctx.imports.add(options.subPackage("state") + "." + composeCallbacksTypeName(screen.name))
        ctx.imports.add(options.subPackage("state") + ".NoOp" + composeCallbacksTypeName(screen.name))
    }
    val function = composeScreenFunctionName(screen.name)
    val body = mutableListOf<String>()
    body.add("/** Generated screen " + screen.name + ". */")
    body.add("@Composable")
    body.add("fun $function(")
    if (options.generateState) {
        body.add(
            "    state: " + composeStateTypeName(screen.name) +
                " = " + composeStateTypeName(screen.name) + "(),",
        )
        body.add(
            "    callbacks: " + composeCallbacksTypeName(screen.name) +
                " = NoOp" + composeCallbacksTypeName(screen.name) + ",",
        )
    }
    body.add("    modifier: Modifier = Modifier,")
    body.add("    onNavigate: (String) -> Unit = { },")
    body.add("    onAction: (String) -> Unit = { },")
    body.add(") {")
    body.addAll(emitComposeNode(screen.root, ctx, 1))
    body.add("}")
    if (options.generatePreviews) {
        body.add("")
        body.addAll(composeScreenPreviewLines(document, screen, options, ctx))
    }
    val content =
        composeKotlinFile(
            options.subPackage("screens"),
            ctx.imports,
            body,
            "Generated screen " + screen.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.filePath("screens", function + ".kt"), content)
}

/** Preview function lines for a screen. */
internal fun composeScreenPreviewLines(
    document: MtDocument,
    screen: MtScreen,
    options: ComposeBackendOptions,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.ui.tooling.preview.Preview")
    ctx.imports.add(options.subPackage("theme") + "." + options.themeFunctionName)
    val function = composeScreenFunctionName(screen.name)
    return listOf(
        "/** Preview of the " + screen.name + " screen. */",
        "@Preview(showBackground = true)",
        "@Composable",
        "private fun " + function + "Preview() {",
        "    " + options.themeFunctionName + " {",
        "        $function()",
        "    }",
        "}",
    )
}

/** Route pattern for a screen, deriving one from its name when absent. */
internal fun composeScreenRoute(screen: MtScreen): String {
    if (screen.route.isNotBlank()) return screen.route.trim().trim('/')
    return composeSnakeCase(screen.name, "screen").replace('_', '-')
}

/** Argument names declared inside a route pattern. */
internal fun composeRouteArguments(route: String): List<String> {
    val arguments = mutableListOf<String>()
    var index = 0
    while (index < route.length) {
        val open = route.indexOf('{', index)
        if (open < 0) break
        val close = route.indexOf('}', open)
        if (close < 0) break
        val name = route.substring(open + 1, close).substringBefore(':').trim()
        if (name.isNotEmpty()) arguments.add(name)
        index = close + 1
    }
    return arguments
}

/** Route pattern with argument placeholders replaced by values. */
internal fun composeRouteWithArguments(
    route: String,
    values: Map<String, String>,
): String {
    var result = route
    for ((name, value) in values) {
        result = result.replace("{$name}", value)
    }
    return result
}
