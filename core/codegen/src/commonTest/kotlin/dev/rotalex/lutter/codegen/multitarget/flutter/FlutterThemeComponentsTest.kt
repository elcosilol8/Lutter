package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Theme, component and resource generation tests.
 */
class FlutterThemeComponentsTest {
    @Test
    fun themeFromTokens() {
        val result = FlutterBackend().generate(FlutterFixtures.themedDocument())
        val theme = result.fileContent("lib/theme/app_theme.dart")
        assertTrue(theme.contains("abstract final class AppTheme"))
        assertTrue(theme.contains("static ThemeData get light"))
        assertTrue(theme.contains("static ThemeData get dark"))
        assertTrue(theme.contains("ThemeMode.light"))
        assertTrue(theme.contains("seedColor: const Color(0xFF2E7D32)"))
        assertTrue(theme.contains("primary: const Color(0xFF2E7D32)"))
        assertTrue(theme.contains("onPrimary: const Color(0xFFFFFFFF)"))
        assertTrue(theme.contains("secondary: const Color(0xFF81C784)"))
        assertTrue(theme.contains("useMaterial3: true"))
        assertTrue(theme.contains("fontFamily: 'Inter'"))
        assertTrue(theme.contains("headlineMedium: TextStyle(fontSize: 30.0)"))
        assertTrue(theme.contains("bodyLarge: TextStyle(fontSize: 17.0)"))
    }

    @Test
    fun darkThemeMode() {
        val result = FlutterBackend().generate(FlutterFixtures.themedDocument(dark = true))
        val theme = result.fileContent("lib/theme/app_theme.dart")
        assertTrue(theme.contains("ThemeMode.dark"))
    }

    @Test
    fun tokensFile() {
        val result = FlutterBackend().generate(FlutterFixtures.themedDocument())
        val tokens = result.fileContent("lib/theme/app_tokens.dart")
        assertTrue(tokens.contains("abstract final class AppTokens"))
        assertTrue(tokens.contains("static const Color primary = Color(0xFF2E7D32);"))
        assertTrue(tokens.contains("static const Color brandAccent = Color(0xFFFFC300);"))
        assertTrue(tokens.contains("static const double spacingMd = 20.0;"))
        assertTrue(tokens.contains("static const double radiusMd = 14.0;"))
        assertTrue(tokens.contains("static const String fontFamily = 'Inter';"))
        assertTrue(tokens.contains("static const double spacingXs = 4.0;"))
        assertTrue(tokens.contains("static const double radiusLg = 16.0;"))
    }

    @Test
    fun tokenClassification() {
        assertEquals(
            FlutterThemeGenerator.TokenKind.COLOR_SCHEME,
            FlutterThemeGenerator.classify("primary", MtValue.Color(0xFF000000)),
        )
        assertEquals(
            FlutterThemeGenerator.TokenKind.COLOR,
            FlutterThemeGenerator.classify("brandAccent", MtValue.Color(0xFF000000)),
        )
        assertEquals(
            FlutterThemeGenerator.TokenKind.SPACING,
            FlutterThemeGenerator.classify("spacingLg", MtValue.Number(24.0)),
        )
        assertEquals(
            FlutterThemeGenerator.TokenKind.RADIUS,
            FlutterThemeGenerator.classify("radiusSm", MtValue.Number(4.0)),
        )
        assertEquals(
            FlutterThemeGenerator.TokenKind.TEXT_ROLE,
            FlutterThemeGenerator.classify("bodyLarge", MtValue.Number(16.0)),
        )
        assertEquals(
            FlutterThemeGenerator.TokenKind.FONT_FAMILY,
            FlutterThemeGenerator.classify("fontFamily", MtValue.Text("Inter")),
        )
        assertEquals(
            0xFF2E7D32L,
            FlutterThemeGenerator.seedColor(
                MtTheme("t", mapOf("primary" to MtValue.Color(0xFF2E7D32))),
            ),
        )
        assertEquals(0xFF6750A4L, FlutterThemeGenerator.seedColor(MtTheme("t")))
    }

    @Test
    fun tokenReferenceInScreen() {
        val result = FlutterBackend().generate(FlutterFixtures.themedDocument())
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("Theme.of(context).colorScheme.primary"))
        assertTrue(screen.contains("AppTokens.brandAccent"))
        assertTrue(screen.contains("import '../theme/app_tokens.dart';"))
    }

    @Test
    fun unknownTokenPlaceholder() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.text("Hi"),
                                "color" to FlutterFixtures.token("missingToken"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("Color(0xFFFF00FF)"))
        assertTrue(result.losses.any { it.contains("missingToken") })
    }

    @Test
    fun componentGeneration() {
        val result = FlutterBackend().generate(FlutterFixtures.componentsDocument())
        val component = result.fileContent("lib/widgets/profile_card.dart")
        assertTrue(component.contains("class ProfileCard extends StatelessWidget"))
        assertTrue(component.contains("required this.name"))
        assertTrue(component.contains("this.role = 'Member'"))
        assertTrue(component.contains("final String name;"))
        assertTrue(component.contains("final String role;"))
        assertTrue(component.contains("CircleAvatar"))
        assertTrue(component.contains("Card("))
        assertTrue(component.contains("elevation: 2.0"))
        assertTrue(component.contains("BorderRadius.circular(16.0)"))
        val screen = result.fileContent("lib/screens/team_screen.dart")
        assertTrue(
            screen.contains("ProfileCard(name: 'Ada Lovelace', role: 'Engineer')") ||
                screen.contains("ProfileCard("),
        )
        assertTrue(screen.contains("Grace Hopper"))
        assertTrue(screen.contains("import '../widgets/profile_card.dart';"))
    }

    @Test
    fun componentParamTypes() {
        assertEquals("String", FlutterComponents.dartType("String"))
        assertEquals("int", FlutterComponents.dartType("integer"))
        assertEquals("double", FlutterComponents.dartType("number"))
        assertEquals("bool", FlutterComponents.dartType("boolean"))
        assertEquals("Color", FlutterComponents.dartType("color"))
        assertEquals("Widget", FlutterComponents.dartType("child"))
        assertEquals("VoidCallback", FlutterComponents.dartType("callback"))
        assertEquals("dynamic", FlutterComponents.dartType("mystery"))
        assertEquals("''", FlutterComponents.placeholderForType("String"))
        assertEquals("0", FlutterComponents.placeholderForType("int"))
        assertEquals("SizedBox.shrink()", FlutterComponents.placeholderForType("Widget"))
    }

    @Test
    fun componentDefaults() {
        assertEquals(
            "'Member'",
            FlutterComponents.defaultLiteral(
                MtParam("role", "String", default = MtValue.Text("Member")),
            ),
        )
        assertEquals(
            "3",
            FlutterComponents.defaultLiteral(
                MtParam("count", "int", default = MtValue.Number(3.0)),
            ),
        )
        assertEquals(
            "Color(0xFF112233)",
            FlutterComponents.defaultLiteral(
                MtParam("tint", "color", default = MtValue.Color(0xFF112233)),
            ),
        )
        assertNull(
            FlutterComponents.defaultLiteral(
                MtParam("name", "String", default = MtValue.Binding("name")),
            ),
        )
        assertNull(FlutterComponents.defaultLiteral(MtParam("name", "String")))
    }

    @Test
    fun statefulComponentWithController() {
        val searchBox =
            MtComponent(
                id = MtId("searchBox"),
                name = "Search Box",
                params = listOf(MtParam("hint", "String", default = MtValue.Text("Search"))),
                root =
                    FlutterFixtures.node(
                        "field",
                        "TextField",
                        "placeholder" to FlutterFixtures.binding("hint"),
                        "icon" to FlutterFixtures.text("search"),
                    ),
            )
        val document =
            FlutterFixtures.document(
                components = listOf(searchBox),
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "ComponentInstance",
                                "component" to FlutterFixtures.text("Search Box"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        val component = result.fileContent("lib/widgets/search_box.dart")
        assertTrue(component.contains("class SearchBox extends StatefulWidget"))
        assertTrue(component.contains("class _SearchBoxState extends State<SearchBox>"))
        assertTrue(component.contains("TextEditingController"))
        assertTrue(component.contains(".dispose();"))
    }

    @Test
    fun missingComponentDiagnostic() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "ComponentInstance",
                                "component" to FlutterFixtures.text("Nope"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.MISSING_COMPONENT &&
                    it.severity == FlutterSeverity.ERROR
            },
        )
        assertTrue(result.losses.any { it.contains("Nope") })
    }

    @Test
    fun requiredParamMissingDiagnostic() {
        val document =
            FlutterFixtures.document(
                components = FlutterFixtures.componentsDocument().components,
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "ComponentInstance",
                                "component" to FlutterFixtures.text("Profile Card"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any { it.message.contains("requires param 'name'") },
        )
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(
            screen.contains("ProfileCard(name: '')") ||
                screen.contains("name: ''"),
        )
    }

    @Test
    fun resourcesGeneration() {
        val result = FlutterBackend().generate(FlutterFixtures.resourcesDocument())
        val strings = result.fileContent("lib/resources/app_strings.dart")
        assertTrue(strings.contains("static const String appTitle = 'My App';"))
        assertTrue(strings.contains("static const String welcomeMessage = 'Welcome!';"))
        val assets = result.fileContent("lib/resources/app_assets.dart")
        assertTrue(assets.contains("heroImage = 'assets/images/hero.png'"))
        assertTrue(assets.contains("logo = 'assets/images/logo.png'"))
        val colors = result.fileContent("lib/resources/app_colors.dart")
        assertTrue(colors.contains("brandGreen = Color(0xFF2E7D32)"))
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("Image.asset("))
        assertTrue(screen.contains("AppAssets.heroImage"))
        assertTrue(screen.contains("semanticLabel: 'Hero image'"))
        assertTrue(screen.contains("import '../resources/app_assets.dart';"))
    }

    @Test
    fun pubspecAssetsAndFonts() {
        val result = FlutterBackend().generate(FlutterFixtures.resourcesDocument())
        val pubspec = result.fileContent("pubspec.yaml")
        assertTrue(pubspec.contains("assets:"))
        assertTrue(pubspec.contains("- assets/images/"))
        assertTrue(pubspec.contains("fonts:"))
        assertTrue(pubspec.contains("- family: Inter"))
        assertTrue(pubspec.contains("asset: assets/fonts/Inter-Regular.ttf"))
        assertTrue(pubspec.contains("asset: assets/fonts/Inter-Bold.ttf"))
        assertTrue(pubspec.contains("weight: 700"))
    }

    @Test
    fun fontWeightParsing() {
        assertEquals(700, FlutterResources.fontWeightOf("Inter-Bold"))
        assertEquals(400, FlutterResources.fontWeightOf("Inter-Regular"))
        assertEquals(600, FlutterResources.fontWeightOf("Inter600"))
        assertNull(FlutterResources.fontWeightOf("Inter"))
        val declarations =
            FlutterResources.fontDeclarations(
                FlutterFixtures.resourcesDocument(),
            )
        assertEquals(2, declarations.size)
        assertTrue(declarations.all { it.family == "Inter" })
    }

    @Test
    fun noResourcesNoFiles() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        assertFalse(result.paths().any { it.startsWith("lib/resources/") })
        val pubspec = result.fileContent("pubspec.yaml")
        assertFalse(pubspec.contains("assets:"))
        assertFalse(pubspec.contains("fonts:"))
    }
}
