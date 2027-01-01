package dev.rotalex.lutter.codegen.multitarget.flutter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Node catalog consistency and additional golden fragments for the login,
 * settings and themed documents.
 */
class FlutterCatalogGoldenTest {
    @Test
    fun catalogCoversContractKinds() {
        val contractKinds =
            listOf(
                "Column",
                "Row",
                "Box",
                "Text",
                "Button",
                "Image",
                "Icon",
                "TextField",
                "Switch",
                "Checkbox",
                "Slider",
                "Card",
                "List",
                "ListItem",
                "TopBar",
                "BottomBar",
                "Tabs",
                "Chip",
                "Fab",
                "Dialog",
                "Spacer",
                "Divider",
                "Progress",
                "Avatar",
                "Badge",
                "Scaffold",
                "Scroll",
                "Grid",
                "ComponentInstance",
                "Conditional",
                "Repeat",
            )
        for (kind in contractKinds) {
            assertTrue(kind in FlutterNodeCatalog.knownKinds, kind)
            assertTrue(FlutterNodeCatalog.flutterWidget(kind).isNotEmpty(), kind)
            assertFalse(
                FlutterNodeCatalog.flutterWidget(kind).contains("placeholder"),
                kind,
            )
        }
        assertEquals(contractKinds.size, FlutterNodeCatalog.knownKinds.size)
    }

    @Test
    fun catalogPropKnowledge() {
        assertTrue(FlutterNodeCatalog.isKnownProp("Text", "text"))
        assertTrue(FlutterNodeCatalog.isKnownProp("Text", "padding"))
        assertTrue(FlutterNodeCatalog.isKnownProp("ComponentInstance", "anything"))
        assertFalse(FlutterNodeCatalog.isKnownProp("Text", "sparkleLevel"))
        assertTrue(
            "onClick" in FlutterNodeCatalog.selfHandledProps("Button"),
        )
        assertTrue(
            FlutterNodeCatalog.selfHandledProps("Text").isEmpty(),
        )
    }

    @Test
    fun everyKindGeneratesWithoutUnknownDiagnostic() {
        val kinds = FlutterNodeCatalog.knownKinds.sorted()
        for (kind in kinds) {
            val document =
                FlutterFixtures.document(
                    screens =
                        listOf(
                            FlutterFixtures.screen(
                                "home",
                                "Home",
                                FlutterFixtures.node(
                                    "root",
                                    "Column",
                                    children =
                                        listOf(
                                            FlutterFixtures.node(
                                                "node-$kind",
                                                kind,
                                                "text" to FlutterFixtures.text("Label"),
                                                "label" to FlutterFixtures.text("Label"),
                                                "icon" to FlutterFixtures.text("home"),
                                                "component" to FlutterFixtures.text("Missing"),
                                                "condition" to FlutterFixtures.bool(true),
                                                "items" to FlutterFixtures.binding("items"),
                                                children =
                                                    listOf(
                                                        FlutterFixtures.node(
                                                            "child-$kind",
                                                            "Text",
                                                            "text" to FlutterFixtures.text("Child"),
                                                        ),
                                                    ),
                                            ),
                                        ),
                                ),
                                route = "/",
                            ),
                        ),
                )
            val result = FlutterBackend().generate(document)
            assertFalse(
                result.diagnostics.any {
                    it.code == FlutterDiagnosticCode.UNKNOWN_NODE_KIND
                },
                kind,
            )
            for (file in result.files) {
                if (file.path.endsWith(".dart")) {
                    assertTrue(
                        DartSourceCheck.check(file.content).isEmpty(),
                        "$kind ${file.path}",
                    )
                }
            }
        }
    }

    @Test
    fun goldenLoginScreenFragments() {
        val result = FlutterBackend().generate(FlutterFixtures.loginDocument())
        val screen = result.fileContent("lib/screens/login_screen.dart")
        val fragments =
            listOf(
                "class LoginScreen extends StatefulWidget {",
                "class _LoginScreenState extends State<LoginScreen> {",
                "final TextEditingController emailController =",
                "final TextEditingController passwordController =",
                "void dispose() {",
                "emailController.dispose();",
                "final state = context.watch<AppState>();",
                "Text('Welcome back'",
                "Theme.of(context).textTheme.headlineMedium",
                "TextField(",
                "controller: emailController,",
                "keyboardType: TextInputType.emailAddress,",
                "obscureText: true,",
                "CheckboxListTile(",
                "FilledButton(",
                "width: double.infinity",
            )
        for (fragment in fragments) {
            assertTrue(screen.contains(fragment), "missing: $fragment")
        }
    }

    @Test
    fun goldenSettingsStateFragments() {
        val result = FlutterBackend().generate(FlutterFixtures.settingsDocument())
        val state = result.fileContent("lib/state/app_state.dart")
        val fragments =
            listOf(
                "bool _darkMode = false;",
                "bool _filterAll = false;",
                "double _volume = 0.0;",
                "void toggleDarkMode() {",
                "void incrementVolume([double step = 1.0]) {",
                "void resetAll() {",
                "_darkMode = false;",
                "_volume = 0.0;",
            )
        for (fragment in fragments) {
            assertTrue(state.contains(fragment), "missing: $fragment")
        }
    }

    @Test
    fun goldenThemeFragments() {
        val result = FlutterBackend().generate(FlutterFixtures.themedDocument())
        val theme = result.fileContent("lib/theme/app_theme.dart")
        val fragments =
            listOf(
                "import 'package:flutter/material.dart';",
                "abstract final class AppTheme {",
                "static ThemeData get light => _build(Brightness.light);",
                "static ThemeData get dark => _build(Brightness.dark);",
                "static const ThemeMode themeMode = ThemeMode.light;",
                "final scheme = ColorScheme.fromSeed(",
                "seedColor: const Color(0xFF2E7D32),",
                "brightness: brightness,",
                "primary: const Color(0xFF2E7D32),",
                "return ThemeData(",
                "useMaterial3: true,",
                "colorScheme: scheme,",
                "fontFamily: 'Inter',",
            )
        for (fragment in fragments) {
            assertTrue(theme.contains(fragment), "missing: $fragment")
        }
    }

    @Test
    fun goldenRouterFragments() {
        val result = FlutterBackend().generate(FlutterFixtures.loginDocument())
        val router = result.fileContent("lib/navigation/app_router.dart")
        val fragments =
            listOf(
                "abstract final class AppRouter {",
                "static Route<dynamic> onGenerateRoute(RouteSettings settings) {",
                "final name = settings.name ?? '/';",
                "switch (name) {",
                "case '/login':",
                "case '/reset':",
                "builder: (context) => const LoginScreen(),",
                "builder: (context) => const ResetScreen(),",
                "class NotFoundScreen extends StatelessWidget {",
                "No screen for route",
            )
        for (fragment in fragments) {
            assertTrue(router.contains(fragment), "missing: $fragment")
        }
    }

    @Test
    fun goldenComponentFragments() {
        val result = FlutterBackend().generate(FlutterFixtures.componentsDocument())
        val component = result.fileContent("lib/widgets/profile_card.dart")
        val fragments =
            listOf(
                "class ProfileCard extends StatelessWidget {",
                "const ProfileCard({",
                "super.key,",
                "required this.name,",
                "this.role = 'Member',",
                "final String name;",
                "final String role;",
                "final String avatarUrl;",
                "Widget build(BuildContext context) {",
                "Card(",
                "CircleAvatar(",
            )
        for (fragment in fragments) {
            assertTrue(component.contains(fragment), "missing: $fragment")
        }
    }
}
