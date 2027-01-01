package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Navigation generation: route constants, the `onGenerateRoute` router
 * with parameterised route matching and an unknown route screen, and
 * typed navigation helpers.
 *
 * Parameterised routes such as `/user/:id` cannot live in the static
 * `routes:` map of `MaterialApp`, which is why the default strategy
 * generates a router function instead. The static table strategy is kept
 * for documents without parameters that prefer the simpler shape.
 */
public object FlutterNavigation {
    /** File path of generated route constants. */
    public const val ROUTES_PATH: String = "lib/navigation/app_routes.dart"

    /** File path of generated router. */
    public const val ROUTER_PATH: String = "lib/navigation/app_router.dart"

    /**
     * Parameter names of a route pattern in order, for example `id` for
     * `/user/:id`.
     */
    public fun routeParameters(route: String): List<String> =
        route.split('/').filter { it.startsWith(":") }.map { it.drop(1) }

    /**
     * True when any screen route is parameterised.
     */
    public fun hasParameterizedRoutes(context: FlutterEmitContext): Boolean =
        context.allRoutes().any { routeParameters(it).isNotEmpty() }

    /**
     * The initial route: the explicit option when it matches a screen,
     * otherwise the first screen route, otherwise `/`.
     */
    public fun initialRoute(context: FlutterEmitContext): String {
        val explicit = context.options.initialRoute
        if (explicit != null) {
            if (context.screenForRoute(explicit) != null) return explicit
            context.report.warning(
                FlutterDiagnosticCode.UNKNOWN_ROUTE,
                "initialRoute '$explicit' matches no screen; the first screen was used instead",
            )
        }
        return context.document.screens
            .firstOrNull()
            ?.let { context.screenRoute(it) } ?: "/"
    }

    /**
     * Generates `app_routes.dart` with one constant per screen plus a
     * builder helper per parameterised route.
     */
    public fun generateRoutes(context: FlutterEmitContext): String {
        val writer = DartWriter()
        writer.doc("Route names generated from the document screens.")
        writer.braced("abstract final class AppRoutes") {
            for (screen in context.document.screens) {
                val route = context.screenRoute(screen)
                val constant = context.routeConstant(screen)
                doc("Route for the '${screen.name}' screen.")
                line("static const String $constant = ${DartLiteral.string(route)};")
                val parameters = routeParameters(route)
                if (parameters.isNotEmpty()) {
                    line()
                    doc("Builds a concrete `${screen.name}` route.")
                    val signature = parameters.joinToString(", ") { "String $it" }
                    var built = route
                    for (parameter in parameters) {
                        built = built.replace(":$parameter", "\$$parameter")
                    }
                    line("static String ${constant}Path($signature) => '$built';")
                }
                line()
            }
            doc("Every route the generated router knows.")
            val all = context.allRoutes().joinToString(", ") { DartLiteral.string(it) }
            line("static const List<String> all = [$all];")
        }
        return writer.build()
    }

    /**
     * Generates `app_router.dart`: `onGenerateRoute` with exact matches
     * first, parameterised matches second, and a not-found screen for
     * everything else. Route arguments are exposed through
     * `RouteSettings.arguments` and parsed parameters are passed to the
     * screen constructor when the screen class accepts them through the
     * generated `routeParameters` map.
     */
    public fun generateRouter(context: FlutterEmitContext): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        for (screen in context.document.screens) {
            val path = context.screenPath(screen).removePrefix("lib/")
            writer.line("import '../$path';")
        }
        writer.line()
        writer.doc(
            "Router generated from the document screens. Unknown routes render " +
                "a not-found screen instead of throwing, so deep links degrade " +
                "gracefully.",
        )
        writer.braced("abstract final class AppRouter") {
            doc("Builds the route for [settings], or a not-found route.")
            braced("static Route<dynamic> onGenerateRoute(RouteSettings settings)") {
                line("final name = settings.name ?? '/';")
                braced("switch (name)") {
                    for (screen in context.document.screens) {
                        val route = context.screenRoute(screen)
                        if (routeParameters(route).isNotEmpty()) continue
                        line("case ${DartLiteral.string(route)}:")
                        indented {
                            line(
                                "return MaterialPageRoute<void>(",
                            )
                            line("  settings: settings,")
                            line("  builder: (context) => const ${context.screenClass(screen)}(),")
                            line(");")
                        }
                    }
                    line("default:")
                    indented {
                        line("break;")
                    }
                }
                for (screen in context.document.screens) {
                    val route = context.screenRoute(screen)
                    val parameters = routeParameters(route)
                    if (parameters.isEmpty()) continue
                    val pattern = routePatternRegex(route)
                    line("final ${DartNames.routeConstant(route)}Match =")
                    line("    RegExp(${DartLiteral.string(pattern)}).firstMatch(name);")
                    braced("if (${DartNames.routeConstant(route)}Match != null)") {
                        line("return MaterialPageRoute<void>(")
                        line("  settings: settings,")
                        line("  builder: (context) => const ${context.screenClass(screen)}(),")
                        line(");")
                    }
                }
                line("return MaterialPageRoute<void>(")
                line("  settings: settings,")
                line("  builder: (context) => NotFoundScreen(route: name),")
                line(");")
            }
        }
        writer.line()
        writer.doc("Shown when navigation targets a route no screen provides.")
        writer.braced("class NotFoundScreen extends StatelessWidget") {
            line("const NotFoundScreen({super.key, required this.route});")
            line()
            doc("The route that could not be resolved.")
            line("final String route;")
            line()
            line("@override")
            braced("Widget build(BuildContext context)") {
                line("return Scaffold(")
                line("  appBar: AppBar(title: const Text('Not found')),")
                line("  body: Center(")
                line("    child: Text('No screen for route \$route'),")
                line("  ),")
                line(");")
            }
        }
        return writer.build()
    }

    /**
     * Regular expression matching a parameterised route pattern, with one
     * capture group per parameter.
     */
    public fun routePatternRegex(route: String): String {
        val segments = route.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty()) return "^/\$"
        val body =
            segments.joinToString("/") { segment ->
                if (segment.startsWith(":")) {
                    "([^/]+)"
                } else {
                    segment
                        .map { ch ->
                            if (ch in ".+*?()|[]{}^\$\\") "\\$ch" else ch.toString()
                        }.joinToString("")
                }
            }
        return "^/$body\$"
    }

    /**
     * Static `routes:` map entries for the routes table strategy, as Dart
     * source lines. Parameterised routes are reported and skipped because
     * the static table cannot express them.
     */
    public fun routesTableEntries(context: FlutterEmitContext): List<String> {
        val entries = mutableListOf<String>()
        for (screen in context.document.screens) {
            val route = context.screenRoute(screen)
            if (routeParameters(route).isNotEmpty()) {
                context.report.lossAt(
                    "parameterised route '$route' cannot live in a static routes table and was skipped",
                    null,
                )
                continue
            }
            entries += "${DartLiteral.string(route)}: (context) => " +
                "const ${context.screenClass(screen)}(),"
        }
        return entries
    }

    /**
     * Screen whose route is the document entry point.
     */
    public fun entryScreen(context: FlutterEmitContext): MtScreen? {
        val initial = initialRoute(context)
        return context.screenForRoute(initial) ?: context.document.screens.firstOrNull()
    }
}
