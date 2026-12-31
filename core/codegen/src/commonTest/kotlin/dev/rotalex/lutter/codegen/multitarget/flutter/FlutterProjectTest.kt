package dev.rotalex.lutter.codegen.multitarget.flutter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Project structure tests: pubspec, app wiring, README, generated Dart
 * tests and import computation.
 */
class FlutterProjectTest {
    @Test
    fun pubspecBasics() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        val pubspec = result.fileContent("pubspec.yaml")
        assertTrue(pubspec.contains("name: lutter_app"))
        assertTrue(pubspec.contains("publish_to: 'none'"))
        assertTrue(pubspec.contains("version: 1.0.0+1"))
        assertTrue(pubspec.contains("sdk: '>=3.3.0 <4.0.0'"))
        assertTrue(pubspec.contains("flutter: '>=3.19.0'"))
        assertTrue(pubspec.contains("cupertino_icons: ^1.0.8"))
        assertTrue(pubspec.contains("flutter_lints: ^3.0.0"))
        assertTrue(pubspec.contains("uses-material-design: true"))
        assertFalse(pubspec.contains("provider:"))
    }

    @Test
    fun pubspecCustomPackage() {
        val backend =
            FlutterBackend(
                FlutterOptions(
                    packageName = "my_shop",
                    description = "A shop app",
                    version = "2.3.4+5",
                ),
            )
        val pubspec =
            backend
                .generate(FlutterFixtures.helloDocument())
                .fileContent("pubspec.yaml")
        assertTrue(pubspec.contains("name: my_shop"))
        assertTrue(pubspec.contains("description: A shop app"))
        assertTrue(pubspec.contains("version: 2.3.4+5"))
    }

    @Test
    fun yamlQuoting() {
        assertEquals("plain", FlutterProject.yamlString("plain"))
        assertEquals("'a: b'", FlutterProject.yamlString("a: b"))
        assertEquals("'>=3.0'", FlutterProject.yamlString(">=3.0"))
        assertEquals("'it''s'", FlutterProject.yamlString("it's"))
    }

    @Test
    fun analysisOptions() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        val options = result.fileContent("analysis_options.yaml")
        assertTrue(options.contains("include: package:flutter_lints/flutter.yaml"))
        assertTrue(options.contains("strict-casts: true"))
        assertTrue(options.contains("- prefer_const_constructors"))
        assertTrue(options.contains("- require_trailing_commas"))
        assertTrue(options.contains("page_width: 80"))
    }

    @Test
    fun gitignoreGenerated() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        val gitignore = result.fileContent(".gitignore")
        assertTrue(gitignore.contains(".dart_tool/"))
        assertTrue(gitignore.contains("/build/"))
    }

    @Test
    fun minimalOptionsSkipFiles() {
        val result = FlutterBackend.minimal().generate(FlutterFixtures.helloDocument())
        assertFalse(result.paths().contains("README.md"))
        assertFalse(result.paths().contains("test/widget_test.dart"))
        assertTrue(result.paths().contains("pubspec.yaml"))
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("routes: {"))
    }

    @Test
    fun appDartWiring() {
        val result = FlutterBackend().generate(FlutterFixtures.counterDocument())
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("class GeneratedApp extends StatelessWidget"))
        assertTrue(app.contains("title: 'Counter'"))
        assertTrue(app.contains("debugShowCheckedModeBanner: false"))
        assertTrue(app.contains("theme: AppTheme.light"))
        assertTrue(app.contains("darkTheme: AppTheme.dark"))
        assertTrue(app.contains("themeMode: AppTheme.themeMode"))
        assertTrue(app.contains("initialRoute: AppRoutes.root"))
        assertTrue(app.contains("import 'navigation/app_router.dart';"))
        assertTrue(app.contains("import 'theme/app_theme.dart';"))
    }

    @Test
    fun mainDartWithoutState() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        val main = result.fileContent("lib/main.dart")
        assertTrue(main.contains("void main() {"))
        assertTrue(main.contains("runApp(const GeneratedApp());"))
        assertFalse(main.contains("provider"))
    }

    @Test
    fun readmeContent() {
        val result = FlutterBackend().generate(FlutterFixtures.loginDocument())
        val readme = result.fileContent("README.md")
        assertTrue(readme.contains("# Login"))
        assertTrue(readme.contains("flutter pub get"))
        assertTrue(readme.contains("lib/screens/"))
        assertTrue(readme.contains("submitLogin"))
        assertTrue(readme.contains("- Login (`/login`)"))
        assertTrue(readme.contains("- Reset (`/reset`)"))
    }

    @Test
    fun readmeDeclaresLosses() {
        val result = FlutterBackend().generate(FlutterFixtures.lossyDocument())
        val readme = result.fileContent("README.md")
        assertTrue(readme.contains("## Declared losses"))
        assertTrue(readme.contains("gradient"))
    }

    @Test
    fun generatedWidgetTest() {
        val result = FlutterBackend().generate(FlutterFixtures.loginDocument())
        val test = result.fileContent("test/widget_test.dart")
        assertTrue(test.contains("import 'package:flutter_test/flutter_test.dart';"))
        assertTrue(test.contains("import 'package:lutter_app/app.dart';"))
        assertTrue(test.contains("import 'package:lutter_app/screens/login_screen.dart';"))
        assertTrue(test.contains("testWidgets('app renders the entry screen'"))
        assertTrue(test.contains("expect(find.byType(LoginScreen), findsOneWidget);"))
        assertTrue(test.contains("pushNamed('/reset')"))
        assertTrue(test.contains("ChangeNotifierProvider<AppState>"))
    }

    @Test
    fun relativeImportComputation() {
        assertEquals(
            "../state/app_state.dart",
            FlutterImports.relativeImport(
                "lib/screens/home_screen.dart",
                "lib/state/app_state.dart",
            ),
        )
        assertEquals(
            "app_tokens.dart",
            FlutterImports.relativeImport(
                "lib/theme/app_theme.dart",
                "lib/theme/app_tokens.dart",
            ),
        )
        assertEquals(
            "screens/home_screen.dart",
            FlutterImports.relativeImport("lib/app.dart", "lib/screens/home_screen.dart"),
        )
        assertEquals(
            "../../theme/app_tokens.dart",
            FlutterImports.relativeImport(
                "lib/screens/nested/deep_screen.dart",
                "lib/theme/app_tokens.dart",
            ),
        )
    }

    @Test
    fun symbolDetection() {
        assertTrue(FlutterImports.containsSymbol("final x = AppState();", "AppState"))
        assertFalse(FlutterImports.containsSymbol("final x = MyAppState();", "AppState"))
        assertFalse(FlutterImports.containsSymbol("AppStateThing", "AppState"))
        assertTrue(FlutterImports.containsSymbol("appActions.save(context);", "appActions"))
    }

    @Test
    fun importSorting() {
        val sorted =
            FlutterImports.sorted(
                listOf(
                    "import 'screens/home_screen.dart';",
                    "import 'package:flutter/material.dart';",
                    "import 'app.dart';",
                    "import 'package:provider/provider.dart';",
                ),
            )
        assertEquals(
            listOf(
                "import 'package:flutter/material.dart';",
                "import 'package:provider/provider.dart';",
                "import 'app.dart';",
                "import 'screens/home_screen.dart';",
            ),
            sorted,
        )
    }

    @Test
    fun routePatternRegex() {
        assertEquals("^/items/([^/]+)\$", FlutterNavigation.routePatternRegex("/items/:id"))
        assertEquals("^/\$", FlutterNavigation.routePatternRegex("/"))
        assertEquals("^/a/b\$", FlutterNavigation.routePatternRegex("/a/b"))
        assertEquals(
            listOf("id", "tab"),
            FlutterNavigation.routeParameters("/user/:id/:tab"),
        )
        assertTrue(FlutterNavigation.routeParameters("/home").isEmpty())
    }

    @Test
    fun writerBasics() {
        val writer = DartWriter()
        writer.line("class A {")
        writer.indented {
            line("void m() {}")
            line()
            line()
            line("int x = 1;")
        }
        writer.line("}")
        assertEquals(
            "class A {\n  void m() {}\n\n  int x = 1;\n}\n",
            writer.build(),
        )
        assertEquals(
            listOf("one two", "three"),
            DartWriter.wrapWords("one two three", 7),
        )
    }

    @Test
    fun dartCallRendering() {
        val short =
            DartCall("Text")
                .positional(DartExpr.const("'Hi'"))
                .render()
        assertEquals("Text('Hi')", short.code)
        assertTrue(short.isConst)
        val long =
            DartCall("SomeWidget", lineLength = 20)
                .named("firstArgument", "'aaaaaaaaaaaaaaaaaaaa'", isConst = true)
                .named("secondArgument", "'bbbbbbbbbbbbbbbbbbbb'", isConst = true)
                .render()
        assertTrue(long.code.contains("firstArgument:"))
        assertTrue(long.code.endsWith(")"))
        assertTrue(long.code.contains(",\n"))
        val empty = DartCall("Spacer").render()
        assertEquals("Spacer()", empty.code)
        assertTrue(empty.isConst)
    }

    @Test
    fun dartExprConstPrefix() {
        assertEquals("const Text('x')", DartExpr.const("Text('x')").withConst(true))
        assertEquals("Text('x')", DartExpr.const("Text('x')").withConst(false))
        assertEquals("Text(x)", DartExpr.runtime("Text(x)").withConst(true))
        assertEquals(
            "const Text('x')",
            DartExpr.const("const Text('x')").withConst(true),
        )
    }
}
