package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * Project level files: `pubspec.yaml`, `analysis_options.yaml`,
 * `.gitignore`, `lib/main.dart`, `lib/app.dart`, the generated README and
 * the generated Dart widget test.
 *
 * The pubspec only declares dependencies the generated code actually uses:
 * `provider` appears only under the provider strategy with real state, and
 * asset and font entries mirror the document resources.
 */
public object FlutterProject {
    /**
     * True when the generated project needs the provider package.
     */
    public fun needsProvider(context: FlutterEmitContext): Boolean =
        context.options.stateStrategy == FlutterStateStrategy.PROVIDER &&
            context.statePlan.hasState

    /**
     * Generates `pubspec.yaml`.
     */
    public fun pubspec(context: FlutterEmitContext): String {
        val options = context.options
        val writer = DartWriter()
        writer.line("name: ${options.packageName}")
        writer.line("description: ${yamlString(options.description)}")
        writer.line("publish_to: 'none'")
        writer.line("version: ${options.version}")
        writer.line()
        writer.line("environment:")
        writer.line("  sdk: ${yamlString(options.sdkConstraint)}")
        writer.line("  flutter: ${yamlString(options.flutterConstraint)}")
        writer.line()
        writer.line("dependencies:")
        writer.line("  flutter:")
        writer.line("    sdk: flutter")
        writer.line("  cupertino_icons: ${options.cupertinoIconsVersion}")
        if (FlutterLocalization.needsLocalization(context.document)) {
            writer.line("  flutter_localizations:")
            writer.line("    sdk: flutter")
            writer.line("  intl: any")
        }
        if (needsProvider(context)) {
            writer.line("  provider: ${options.providerVersion}")
        }
        writer.line()
        writer.line("dev_dependencies:")
        writer.line("  flutter_test:")
        writer.line("    sdk: flutter")
        writer.line("  flutter_lints: ${options.flutterLintsVersion}")
        writer.line()
        writer.line("flutter:")
        writer.line("  uses-material-design: true")
        if (FlutterLocalization.needsLocalization(context.document)) {
            writer.line("  generate: true")
        }
        val assets = FlutterResources.pubspecAssets(context.document)
        if (assets.isNotEmpty()) {
            writer.line("  assets:")
            for (asset in assets) {
                writer.line("    - $asset")
            }
        }
        val fonts = FlutterResources.fontDeclarations(context.document)
        if (fonts.isNotEmpty()) {
            writer.line("  fonts:")
            for ((family, declarations) in fonts.groupBy { it.family }) {
                writer.line("    - family: $family")
                writer.line("      fonts:")
                for (declaration in declarations) {
                    writer.line("        - asset: ${declaration.asset}")
                    declaration.weight?.let { weight ->
                        writer.line("          weight: $weight")
                    }
                }
            }
        }
        return writer.build()
    }

    /**
     * Quotes a YAML scalar when it contains characters YAML would
     * interpret.
     */
    public fun yamlString(value: String): String {
        val needsQuotes =
            value.any { it in ":#{}[],&*!|><='\"%@`" } ||
                value.startsWith("-") ||
                value.startsWith("?") ||
                value.contains("  ")
        if (!needsQuotes) return value
        return "'" + value.replace("'", "''") + "'"
    }

    /**
     * Generates `analysis_options.yaml` with the lint set the generated
     * code is written to satisfy.
     */
    public fun analysisOptions(options: FlutterOptions): String {
        val writer = DartWriter()
        writer.line("include: package:flutter_lints/flutter.yaml")
        writer.line()
        writer.line("analyzer:")
        writer.line("  language:")
        writer.line("    strict-casts: true")
        writer.line("    strict-inference: true")
        writer.line()
        writer.line("linter:")
        writer.line("  rules:")
        for (rule in lintRules) {
            writer.line("    - $rule")
        }
        writer.line()
        writer.line("formatter:")
        writer.line("  page_width: ${options.lineLength}")
        return writer.build()
    }

    /**
     * Lint rules the generated code satisfies by construction.
     */
    public val lintRules: List<String> =
        listOf(
            "always_use_package_imports",
            "avoid_empty_else",
            "avoid_print",
            "avoid_relative_lib_imports",
            "avoid_unnecessary_containers",
            "camel_case_types",
            "curly_braces_in_flow_control_structures",
            "directives_ordering",
            "empty_constructor_bodies",
            "file_names",
            "library_names",
            "non_constant_identifier_names",
            "prefer_const_constructors",
            "prefer_final_fields",
            "prefer_single_quotes",
            "require_trailing_commas",
            "sort_child_properties_last",
            "use_key_in_widget_constructors",
            "use_super_parameters",
        )

    /**
     * Generates `.gitignore` for a Flutter project.
     */
    public fun gitignore(): String =
        listOf(
            "# Miscellaneous",
            "*.class",
            "*.log",
            "*.pyc",
            "*.swp",
            ".DS_Store",
            ".atom/",
            ".build/",
            ".buildlog/",
            ".history",
            ".svn/",
            "migrate_working_dir/",
            "",
            "# IntelliJ related",
            "*.iml",
            "*.ipr",
            "*.iws",
            ".idea/",
            "",
            "# Flutter/Dart/Pub related",
            "**/doc/api/",
            "**/ios/Flutter/.last_build_id",
            ".dart_tool/",
            ".flutter-plugins",
            ".flutter-plugins-dependencies",
            ".pub-cache/",
            ".pub/",
            "/build/",
            "",
            "# Symbolication related",
            "app.*.symbols",
            "",
            "# Obfuscation related",
            "app.*.map.json",
            "",
            "# Android Studio will place build artifacts here",
            "/android/app/debug",
            "/android/app/profile",
            "/android/app/release",
            "",
        ).joinToString("\n")

    /**
     * Generates `lib/main.dart`, wiring the provider when needed.
     */
    public fun mainDart(context: FlutterEmitContext): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        if (needsProvider(context)) {
            writer.line("import 'package:provider/provider.dart';")
        }
        writer.line()
        writer.line("import 'app.dart';")
        if (needsProvider(context)) {
            writer.line("import 'state/app_state.dart';")
        }
        writer.line()
        writer.doc("Entry point of the generated application.")
        writer.braced("void main()") {
            if (needsProvider(context)) {
                line("runApp(")
                line("  ChangeNotifierProvider<AppState>(")
                line("    create: (context) => AppState(),")
                line("    child: const GeneratedApp(),")
                line("  ),")
                line(");")
            } else {
                line("runApp(const GeneratedApp());")
            }
        }
        return writer.build()
    }

    /**
     * Generates `lib/app.dart`: the `MaterialApp` with theme, title and
     * navigation wiring for the configured strategy.
     */
    public fun appDart(context: FlutterEmitContext): String {
        val options = context.options
        val appName = options.resolvedAppName(context.document.name)
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        writer.line()
        val navigation =
            if (context.document.screens.isEmpty()) {
                FlutterNavigationStrategy.NONE
            } else {
                options.navigationStrategy
            }
        when (navigation) {
            FlutterNavigationStrategy.NAMED_ROUTES -> {
                writer.line("import 'navigation/app_router.dart';")
                writer.line("import 'navigation/app_routes.dart';")
            }

            FlutterNavigationStrategy.ROUTES_TABLE -> {
                for (screen in context.document.screens) {
                    val path = context.screenPath(screen).removePrefix("lib/")
                    writer.line("import '$path';")
                }
            }

            FlutterNavigationStrategy.NONE -> {
                FlutterNavigation.entryScreen(context)?.let { screen ->
                    val path = context.screenPath(screen).removePrefix("lib/")
                    writer.line("import '$path';")
                }
            }
        }
        writer.line("import 'theme/app_theme.dart';")
        if (FlutterLocalization.needsLocalization(context.document)) {
            writer.line("import 'l10n/app_localizations.dart';")
        }
        writer.line()
        writer.doc("Root widget of the generated application.")
        writer.braced("class GeneratedApp extends StatelessWidget") {
            line("const GeneratedApp({super.key});")
            line()
            line("@override")
            braced("Widget build(BuildContext context)") {
                line("return MaterialApp(")
                line("  title: ${DartLiteral.string(appName)},")
                line("  debugShowCheckedModeBanner: ${options.debugShowCheckedModeBanner},")
                line("  theme: AppTheme.light,")
                line("  darkTheme: AppTheme.dark,")
                line("  themeMode: AppTheme.themeMode,")
                if (FlutterLocalization.needsLocalization(context.document)) {
                    line("  localizationsDelegates: AppLocalizations.localizationsDelegates,")
                    line("  supportedLocales: AppLocalizations.supportedLocales,")
                }
                when (navigation) {
                    FlutterNavigationStrategy.NAMED_ROUTES -> {
                        val initial = FlutterNavigation.initialRoute(context)
                        val entry = context.screenForRoute(initial)
                        val constant =
                            entry?.let { context.routeConstant(it) }
                                ?: DartNames.routeConstant(initial)
                        line("  initialRoute: AppRoutes.$constant,")
                        line("  onGenerateRoute: AppRouter.onGenerateRoute,")
                    }

                    FlutterNavigationStrategy.ROUTES_TABLE -> {
                        val initial = FlutterNavigation.initialRoute(context)
                        line("  initialRoute: ${DartLiteral.string(initial)},")
                        line("  routes: {")
                        for (entry in FlutterNavigation.routesTableEntries(context)) {
                            line("    $entry")
                        }
                        line("  },")
                    }

                    FlutterNavigationStrategy.NONE -> {
                        val entry = FlutterNavigation.entryScreen(context)
                        if (entry != null) {
                            line("  home: const ${context.screenClass(entry)}(),")
                        } else {
                            line("  home: const Scaffold(body: SizedBox.shrink()),")
                        }
                    }
                }
                line(");")
            }
        }
        return writer.build()
    }

    /**
     * Generates the project README describing structure, state, actions
     * and declared losses.
     */
    public fun readme(context: FlutterEmitContext): String {
        val options = context.options
        val appName = options.resolvedAppName(context.document.name)
        val builder = StringBuilder()
        builder.append("# ").append(appName).append("\n\n")
        builder.append(options.description).append("\n\n")
        builder
            .append("Generated by the Lutter multi-target Flutter backend from the '")
            .append(context.document.name)
            .append("' document.\n\n")
        builder.append("## Run\n\n")
        builder.append("```sh\nflutter pub get\nflutter run\n```\n\n")
        builder.append("## Structure\n\n")
        builder.append("- `lib/main.dart` entry point\n")
        builder.append("- `lib/app.dart` MaterialApp, theme and navigation wiring\n")
        builder.append("- `lib/screens/` one file per document screen\n")
        if (context.document.components.isNotEmpty()) {
            builder.append("- `lib/widgets/` one file per document component\n")
        }
        builder.append("- `lib/theme/` generated theme and design tokens\n")
        if (context.statePlan.hasState) {
            builder
                .append("- `lib/state/app_state.dart` document state (")
                .append(
                    options.stateStrategy.name
                        .lowercase()
                        .replace('_', ' '),
                ).append(" strategy)\n")
        }
        if (options.navigationStrategy != FlutterNavigationStrategy.NONE) {
            builder.append("- `lib/navigation/` route constants and router\n")
        }
        val customActions = FlutterActions.customActions(context.document)
        if (customActions.isNotEmpty() &&
            options.actionStrategy != FlutterActionStrategy.INLINE
        ) {
            builder
                .append("- `lib/actions/app_actions.dart` host implemented actions: ")
                .append(customActions.joinToString(", ") { "`$it`" })
                .append("\n\nReplace the top level `appActions` instance in `main()` ")
                .append("with an implementation that performs the real work.\n")
        }
        builder.append("\n## Screens\n\n")
        for (screen in context.document.screens) {
            builder
                .append("- ")
                .append(screen.name)
                .append(" (`")
                .append(context.screenRoute(screen))
                .append("`)\n")
        }
        val losses = context.report.losses()
        if (losses.isNotEmpty()) {
            builder.append("\n## Declared losses\n\n")
            builder
                .append("The following document features are not reproduced ")
                .append("exactly in Flutter:\n\n")
            for (loss in losses) {
                builder.append("- ").append(loss).append("\n")
            }
        }
        return builder.toString()
    }

    /**
     * Generates `test/widget_test.dart`: a smoke test pumping the app and
     * asserting the entry screen renders, plus one navigation test per
     * additional static route.
     */
    public fun widgetTest(context: FlutterEmitContext): String {
        val options = context.options
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        writer.line("import 'package:flutter_test/flutter_test.dart';")
        if (needsProvider(context)) {
            writer.line("import 'package:provider/provider.dart';")
        }
        writer.line()
        writer.line("import 'package:${options.packageName}/app.dart';")
        for (screen in context.document.screens) {
            val path = context.screenPath(screen).removePrefix("lib/")
            writer.line("import 'package:${options.packageName}/$path';")
        }
        if (needsProvider(context)) {
            writer.line("import 'package:${options.packageName}/state/app_state.dart';")
        }
        writer.line()
        writer.braced("void main()") {
            braced("Widget buildApp()") {
                if (needsProvider(context)) {
                    line("return ChangeNotifierProvider<AppState>(")
                    line("  create: (context) => AppState(),")
                    line("  child: const GeneratedApp(),")
                    line(");")
                } else {
                    line("return const GeneratedApp();")
                }
            }
            line()
            line("testWidgets('app renders the entry screen', (tester) async {")
            indented {
                line("await tester.pumpWidget(buildApp());")
                line("await tester.pumpAndSettle();")
                line("expect(find.byType(MaterialApp), findsOneWidget);")
                val entry = FlutterNavigation.entryScreen(context)
                if (entry != null) {
                    line(
                        "expect(find.byType(${context.screenClass(entry)}), findsOneWidget);",
                    )
                }
            }
            line("});")
            val entry = FlutterNavigation.entryScreen(context)
            for (screen in context.document.screens) {
                if (screen == entry) continue
                val route = context.screenRoute(screen)
                if (FlutterNavigation.routeParameters(route).isNotEmpty()) continue
                line()
                line(
                    "testWidgets('route $route renders ${screen.name}', (tester) async {",
                )
                indented {
                    line("await tester.pumpWidget(buildApp());")
                    line("await tester.pumpAndSettle();")
                    line("final context = tester.element(find.byType(MaterialApp));")
                    line("Navigator.of(context).pushNamed(${DartLiteral.string(route)});")
                    line("await tester.pumpAndSettle();")
                    line(
                        "expect(find.byType(${context.screenClass(screen)}), findsOneWidget);",
                    )
                }
                line("});")
            }
        }
        return writer.build()
    }

    /**
     * Document summary lines for diagnostics: screen, component and
     * resource counts.
     */
    public fun documentSummary(document: MtDocument): String =
        "${document.screens.size} screens, ${document.components.size} components, " +
            "${document.resources.size} resources"
}
