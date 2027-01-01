
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Generates the application entry file: theme wrapper, route constants, route
 * builders for parameterized routes and the navigation host.
 */
internal fun generateComposeAppFile(
    document: MtDocument,
    options: ComposeBackendOptions,
): MtGeneratedFile {
    val ctx = ComposeEmitContext(document, options)
    ctx.imports.add("androidx.compose.runtime.Composable")
    ctx.imports.add(options.subPackage("theme") + "." + options.themeFunctionName)
    for (screen in document.screens) {
        ctx.imports.add(options.subPackage("screens") + "." + composeScreenFunctionName(screen.name))
    }
    val body = mutableListOf<String>()
    body.addAll(composeRoutesObjectLines(document))
    body.add("")
    body.addAll(composeRouteBuilderLines(document))
    if (composeRouteBuilderLines(document).isNotEmpty()) body.add("")
    body.addAll(composeAppFunctionLines(document, options, ctx))
    val content =
        composeKotlinFile(
            options.packageName,
            ctx.imports,
            body,
            "Generated application entry for " + document.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.filePath("", options.appFunctionName + ".kt"), content)
}

/**
 * Navigation host and route generation for the Compose backend.
 *
 * Route constants object lines.
 */
internal fun composeRoutesObjectLines(document: MtDocument): List<String> {
    val lines = mutableListOf<String>()
    lines.add("/** Navigation routes for every generated screen. */")
    lines.add("object LutterRoutes {")
    if (document.screens.isEmpty()) {
        lines.add("    /** Placeholder route for documents without screens. */")
        lines.add("    const val HOME: String = \"home\"")
    }
    val allocator = ComposeNameAllocator()
    for (screen in document.screens) {
        val constant = allocator.claim(composeRouteConstantName(screen.name))
        lines.add("    /** Route of the " + screen.name + " screen. */")
        lines.add(
            "    const val $constant: String = " +
                composeKotlinStringLiteral(composeScreenRoute(screen)),
        )
    }
    lines.add("}")
    return lines
}

/** Route builder functions for routes with arguments. */
internal fun composeRouteBuilderLines(document: MtDocument): List<String> {
    val lines = mutableListOf<String>()
    for (screen in document.screens) {
        val route = composeScreenRoute(screen)
        val arguments = composeRouteArguments(route)
        if (arguments.isEmpty()) continue
        val function = composeCamelCase(screen.name, "screen") + "Route"
        val parameters = arguments.joinToString(", ") { composeSafeIdentifier(it) + ": String" }
        var expression = composeKotlinStringLiteral(route)
        for (argument in arguments) {
            expression += ".replace(\"{$argument}\", " + composeSafeIdentifier(argument) + ")"
        }
        if (lines.isNotEmpty()) lines.add("")
        lines.add("/** Builds the " + screen.name + " route with argument values. */")
        lines.add("fun $function($parameters): String = $expression")
    }
    return lines
}

/** Start screen selected by options or document order. */
internal fun composeStartScreen(
    document: MtDocument,
    options: ComposeBackendOptions,
): MtScreen? {
    val requested = options.startScreenName
    if (requested != null) {
        val match = document.screens.firstOrNull { it.name == requested || it.id.value == requested }
        if (match != null) return match
    }
    return document.screens.firstOrNull()
}

/** Application function lines with the navigation host. */
internal fun composeAppFunctionLines(
    document: MtDocument,
    options: ComposeBackendOptions,
    ctx: ComposeEmitContext,
): List<String> {
    val lines = mutableListOf<String>()
    lines.add("/** Application entry applying the theme and hosting navigation. */")
    lines.add("@Composable")
    lines.add("fun " + options.appFunctionName + "() {")
    lines.add("    " + options.themeFunctionName + " {")
    val start = composeStartScreen(document, options)
    when {
        document.screens.isEmpty() -> {
            ctx.imports.add("androidx.compose.material3.Text")
            lines.add("        Text(text = " + composeKotlinStringLiteral(document.name) + ")")
        }

        !options.generateNavigation || document.screens.size == 1 -> {
            val screen = start ?: document.screens.first()
            lines.add("        " + composeScreenFunctionName(screen.name) + "()")
        }

        options.useNavigationCompose -> {
            lines.addAll(composeNavHostLines(document, options, ctx))
        }

        else -> {
            lines.addAll(composeWhenHostLines(document, options, ctx))
        }
    }
    lines.add("    }")
    lines.add("}")
    return lines
}

/** Navigation Compose host lines. */
internal fun composeNavHostLines(
    document: MtDocument,
    options: ComposeBackendOptions,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.navigation.compose.NavHost")
    ctx.imports.add("androidx.navigation.compose.composable")
    ctx.imports.add("androidx.navigation.compose.rememberNavController")
    val start = composeStartScreen(document, options) ?: document.screens.first()
    val lines = mutableListOf<String>()
    lines.add("        val navController = rememberNavController()")
    lines.add("        NavHost(")
    lines.add("            navController = navController,")
    lines.add(
        "            startDestination = LutterRoutes." + composeRouteConstantName(start.name) + ",",
    )
    lines.add("        ) {")
    for (screen in document.screens) {
        val route = composeScreenRoute(screen)
        val arguments = composeRouteArguments(route)
        lines.add(
            "            composable(route = LutterRoutes." +
                composeRouteConstantName(screen.name) + ") {",
        )
        lines.add("                " + composeScreenFunctionName(screen.name) + "(")
        lines.add("                    onNavigate = { route ->")
        lines.add("                        if (route == \"back\") {")
        lines.add("                            navController.popBackStack()")
        lines.add("                        } else {")
        lines.add("                            navController.navigate(route)")
        lines.add("                        }")
        lines.add("                    },")
        lines.add("                )")
        if (arguments.isNotEmpty()) {
            lines.add(
                "                val routeArguments = listOf(" +
                    arguments.joinToString(", ") { composeKotlinStringLiteral(it) } + ")",
            )
            lines.add("                check(routeArguments.isNotEmpty())")
        }
        lines.add("            }")
    }
    lines.add("        }")
    return lines
}

/** Dependency free when based navigation host lines. */
internal fun composeWhenHostLines(
    document: MtDocument,
    options: ComposeBackendOptions,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.runtime.getValue")
    ctx.imports.add("androidx.compose.runtime.mutableStateOf")
    ctx.imports.add("androidx.compose.runtime.remember")
    ctx.imports.add("androidx.compose.runtime.setValue")
    val start = composeStartScreen(document, options) ?: document.screens.first()
    val lines = mutableListOf<String>()
    lines.add(
        "        var currentRoute by remember { mutableStateOf(LutterRoutes." +
            composeRouteConstantName(start.name) + ") }",
    )
    lines.add("        val navigate: (String) -> Unit = { route -> currentRoute = route }")
    lines.add("        when (currentRoute) {")
    for (screen in document.screens) {
        lines.add(
            "            LutterRoutes." + composeRouteConstantName(screen.name) + " -> " +
                composeScreenFunctionName(screen.name) + "(onNavigate = navigate)",
        )
    }
    lines.add(
        "            else -> " + composeScreenFunctionName(start.name) +
            "(onNavigate = navigate)",
    )
    lines.add("        }")
    return lines
}
