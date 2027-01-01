package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.reactnative.ReactNativeBackend
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnOptions
import dev.rotalex.lutter.codegen.multitarget.reactnative.generateReactNative
import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Behavior tests for the React Native backend.
 */
class ReactNativeBackendTest {
    /** Column renders with its expected marker. */
    @Test
    fun rnKindColumn() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Column"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Column body"),
            "Expected marker for Column in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Column")
    }

    /** Row renders with its expected marker. */
    @Test
    fun rnKindRow() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Row"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("flexDirection: 'row'"),
            "Expected marker for Row in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Row")
    }

    /** Box renders with its expected marker. */
    @Test
    fun rnKindBox() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Box"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("width: 120"),
            "Expected marker for Box in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Box")
    }

    /** Text renders with its expected marker. */
    @Test
    fun rnKindText() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Text"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Hello world"),
            "Expected marker for Text in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Text")
    }

    /** Button renders with its expected marker. */
    @Test
    fun rnKindButton() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Button"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("handleSave"),
            "Expected marker for Button in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Button")
    }

    /** Image renders with its expected marker. */
    @Test
    fun rnKindImage() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Image"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("https://example.com/cat.png"),
            "Expected marker for Image in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Image")
    }

    /** Icon renders with its expected marker. */
    @Test
    fun rnKindIcon() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Icon"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("name=\"favorite\""),
            "Expected marker for Icon in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Icon")
    }

    /** TextField renders with its expected marker. */
    @Test
    fun rnKindTextField() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("TextField"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("keyboardType=\"email-address\""),
            "Expected marker for TextField in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for TextField")
    }

    /** Switch renders with its expected marker. */
    @Test
    fun rnKindSwitch() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Switch"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<Switch"),
            "Expected marker for Switch in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Switch")
    }

    /** Checkbox renders with its expected marker. */
    @Test
    fun rnKindCheckbox() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Checkbox"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("accessibilityRole=\"checkbox\""),
            "Expected marker for Checkbox in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Checkbox")
    }

    /** Slider renders with its expected marker. */
    @Test
    fun rnKindSlider() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Slider"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<Slider"),
            "Expected marker for Slider in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Slider")
    }

    /** Card renders with its expected marker. */
    @Test
    fun rnKindCard() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Card"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Card body"),
            "Expected marker for Card in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Card")
    }

    /** List renders with its expected marker. */
    @Test
    fun rnKindList() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("List"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("First"),
            "Expected marker for List in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for List")
    }

    /** ListItem renders with its expected marker. */
    @Test
    fun rnKindListItem() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("ListItem"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Inbox"),
            "Expected marker for ListItem in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for ListItem")
    }

    /** TopBar renders with its expected marker. */
    @Test
    fun rnKindTopBar() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("TopBar"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Dashboard"),
            "Expected marker for TopBar in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for TopBar")
    }

    /** BottomBar renders with its expected marker. */
    @Test
    fun rnKindBottomBar() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("BottomBar"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("accessibilityRole=\"tab\""),
            "Expected marker for BottomBar in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for BottomBar")
    }

    /** Tabs renders with its expected marker. */
    @Test
    fun rnKindTabs() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Tabs"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Overview panel"),
            "Expected marker for Tabs in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Tabs")
    }

    /** Chip renders with its expected marker. */
    @Test
    fun rnKindChip() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Chip"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("Filter"),
            "Expected marker for Chip in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Chip")
    }

    /** Fab renders with its expected marker. */
    @Test
    fun rnKindFab() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Fab"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("accessibilityLabel=\"Create item\""),
            "Expected marker for Fab in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Fab")
    }

    /** Dialog renders with its expected marker. */
    @Test
    fun rnKindDialog() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Dialog"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<Modal"),
            "Expected marker for Dialog in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Dialog")
    }

    /** Spacer renders with its expected marker. */
    @Test
    fun rnKindSpacer() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Spacer"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("height: 24"),
            "Expected marker for Spacer in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Spacer")
    }

    /** Divider renders with its expected marker. */
    @Test
    fun rnKindDivider() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Divider"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("height: 2"),
            "Expected marker for Divider in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Divider")
    }

    /** Progress renders with its expected marker. */
    @Test
    fun rnKindProgress() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Progress"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("accessibilityRole=\"progressbar\""),
            "Expected marker for Progress in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Progress")
    }

    /** Avatar renders with its expected marker. */
    @Test
    fun rnKindAvatar() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Avatar"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("AL"),
            "Expected marker for Avatar in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Avatar")
    }

    /** Badge renders with its expected marker. */
    @Test
    fun rnKindBadge() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Badge"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains(">9<"),
            "Expected marker for Badge in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Badge")
    }

    /** Scaffold renders with its expected marker. */
    @Test
    fun rnKindScaffold() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Scaffold"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<SafeAreaView"),
            "Expected marker for Scaffold in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Scaffold")
    }

    /** Scroll renders with its expected marker. */
    @Test
    fun rnKindScroll() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Scroll"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<ScrollView"),
            "Expected marker for Scroll in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Scroll")
    }

    /** Grid renders with its expected marker. */
    @Test
    fun rnKindGrid() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Grid"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("flexWrap: 'wrap'"),
            "Expected marker for Grid in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Grid")
    }

    /** ComponentInstance renders with its expected marker. */
    @Test
    fun rnKindComponentInstance() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("ComponentInstance"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<ProfileCard"),
            "Expected marker for ComponentInstance in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for ComponentInstance")
    }

    /** Conditional renders with its expected marker. */
    @Test
    fun rnKindConditional() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Conditional"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("props.showBanner"),
            "Expected marker for Conditional in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Conditional")
    }

    /** Repeat renders with its expected marker. */
    @Test
    fun rnKindRepeat() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Repeat"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains(".map((item, index)"),
            "Expected marker for Repeat in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Repeat")
    }

    /** Target identity is reported on the result. */
    @Test
    fun targetIsReactNative() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Text")),
            )
        assertEquals(MtTarget.REACT_NATIVE, result.target)
        assertEquals(MtTarget.REACT_NATIVE, ReactNativeBackend().target)
    }

    /** Project skeleton files are generated. */
    @Test
    fun projectSkeletonFiles() {
        val result = ReactNativeBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val paths = RnRwTestFixtures.paths(result)
        assertTrue("App.tsx" in paths)
        assertTrue("theme/theme.ts" in paths)
        assertTrue("navigation/RootNavigator.tsx" in paths)
        assertTrue("navigation/navigationTypes.ts" in paths)
        assertTrue("screens/HomeScreen.tsx" in paths)
        assertTrue("screens/ProfileScreen.tsx" in paths)
        assertTrue("screens/SettingsScreen.tsx" in paths)
        assertTrue("screens/index.ts" in paths)
        assertTrue("components/index.ts" in paths)
        assertTrue("package.json" in paths)
        assertTrue("tsconfig.json" in paths)
        assertTrue("index.js" in paths)
        assertTrue("app.json" in paths)
        assertTrue("README.md" in paths)
        assertEquals(paths.sorted(), paths, "Files must be sorted by path")
    }

    /** Navigator is typed with route params and deep links. */
    @Test
    fun navigatorTypingAndLinking() {
        val result =
            ReactNativeBackend(
                RnOptions(deepLinkScheme = "shop"),
            ).generate(RnRwTestFixtures.multiScreenDocument())
        val navigator =
            RnRwTestFixtures.fileContent(
                result,
                "navigation/RootNavigator.tsx",
            )
        assertTrue(navigator.contains("export type RootStackParamList"))
        assertTrue(navigator.contains("Profile: { userId: string }"))
        assertTrue(navigator.contains("Home: undefined"))
        assertTrue(navigator.contains("prefixes: ['shop://']"))
        assertTrue(navigator.contains("Profile: 'profile/:userId'"))
        assertTrue(navigator.contains("createNativeStackNavigator<RootStackParamList>()"))
        assertTrue(navigator.contains("initialRouteName=\"Home\""))
    }

    /** App wraps navigator in theme provider with status bar. */
    @Test
    fun appShell() {
        val result = ReactNativeBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val app = RnRwTestFixtures.fileContent(result, "App.tsx")
        assertTrue(app.contains("<ThemeProvider>"))
        assertTrue(app.contains("<RootNavigator />"))
        assertTrue(app.contains("barStyle={theme.dark ? 'light-content' : 'dark-content'}"))
    }

    /** Theme file carries light, dark, context and hook. */
    @Test
    fun themeFileShape() {
        val theme =
            MtTheme(
                name = "brand",
                tokens =
                    mapOf(
                        "primary" to MtValue.Color(0xFF112233),
                        "spacingLg" to MtValue.Number(28.0),
                        "radiusCard" to MtValue.Number(20.0),
                    ),
            )
        val document =
            RnRwTestFixtures.document(
                RnRwTestFixtures.everyKindNode("Button"),
                theme = theme,
            )
        val result = ReactNativeBackend().generate(document)
        val themeFile = RnRwTestFixtures.fileContent(result, "theme/theme.ts")
        assertTrue(themeFile.contains("export const lightTheme"))
        assertTrue(themeFile.contains("export const darkTheme"))
        assertTrue(themeFile.contains("primary: '#112233'"))
        assertTrue(themeFile.contains("export function useTheme(): Theme"))
        assertTrue(themeFile.contains("export function ThemeProvider"))
        assertTrue(themeFile.contains("useColorScheme()"))
        assertTrue(themeFile.contains("export type ColorToken = keyof ThemeColors"))
    }

    /** Dark document theme selects the dark theme as default. */
    @Test
    fun darkThemeDefault() {
        val document =
            RnRwTestFixtures.document(
                RnRwTestFixtures.everyKindNode("Text"),
                theme = MtTheme(name = "night", dark = true),
            )
        val result = ReactNativeBackend().generate(document)
        val themeFile = RnRwTestFixtures.fileContent(result, "theme/theme.ts")
        assertTrue(themeFile.contains("export const theme: Theme = darkTheme;"))
    }

    /** Interactive nodes become hooks with setters wired to controls. */
    @Test
    fun hooksForInteractiveNodes() {
        val root =
            RnRwTestFixtures.node(
                "form",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("TextField"),
                        RnRwTestFixtures.everyKindNode("Switch"),
                        RnRwTestFixtures.everyKindNode("Slider"),
                        RnRwTestFixtures.everyKindNode("Tabs"),
                    ),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("useState"))
        assertTrue(screen.contains("onChangeText={"))
        assertTrue(screen.contains("onValueChange={"))
        assertTrue(screen.contains("import { useState } from 'react';"))
    }

    /** Actions become handlers forwarding to callback props. */
    @Test
    fun actionHandlersAndProps() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Button")),
            )
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("onSave?: () => void;"))
        assertTrue(screen.contains("const handleSave = () => {"))
        assertTrue(screen.contains("props.onSave?.();"))
        assertTrue(screen.contains("onPress={handleSave}"))
    }

    /** Component params become a typed props interface. */
    @Test
    fun componentPropsInterface() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("ComponentInstance"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactNativeBackend().generate(document)
        val component = RnRwTestFixtures.fileContent(result, "components/ProfileCard.tsx")
        assertTrue(component.contains("export interface ProfileCardProps"))
        assertTrue(component.contains("title: string;"))
        assertTrue(component.contains("subtitle?: string | null;"))
        assertTrue(component.contains("count?: number;"))
        assertTrue(component.contains("tags?: ReadonlyArray<string>;"))
        assertTrue(component.contains("onSelect?: (arg0: string) => void;"))
        assertTrue(component.contains("onSelectAction") || component.contains("props.title"))
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("import ProfileCard from '../components/ProfileCard';"))
        assertTrue(screen.contains("<ProfileCard"))
    }

    /** StyleSheet deduplicates identical styles. */
    @Test
    fun styleDeduplication() {
        val chip = RnRwTestFixtures.everyKindNode("Chip")
        val root =
            RnRwTestFixtures.node(
                "chips",
                "Row",
                children =
                    listOf(
                        chip,
                        chip.copy(id = MtId("n-chip-2")),
                        chip.copy(id = MtId("n-chip-3")),
                    ),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        val chipStyles = Regex("chipNChip\\d*: \\{").findAll(screen).count()
        assertTrue(chipStyles <= 2, "Identical chip styles should deduplicate: $screen")
    }

    /** Imports only include primitives the tree uses. */
    @Test
    fun importsAreMinimal() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Text")),
            )
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("Text"))
        assertFalse(screen.contains("FlatList"))
        assertFalse(screen.contains("Modal"))
        assertFalse(screen.contains("@react-native-community/slider"))
    }

    /** Slider and icon dependencies land in package.json. */
    @Test
    fun nativeDependenciesDeclared() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("Slider"),
                        RnRwTestFixtures.everyKindNode("Icon"),
                    ),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        val packageJson = RnRwTestFixtures.fileContent(result, "package.json")
        assertTrue(packageJson.contains("@react-native-community/slider"))
        assertTrue(packageJson.contains("react-native-vector-icons"))
        assertTrue(packageJson.contains("@react-navigation/native-stack"))
        assertTrue(result.losses.any { it.contains("extra native dependency") })
    }

    /** Empty document still generates a placeholder screen. */
    @Test
    fun emptyDocumentPlaceholder() {
        val document = MtDocument(id = MtId("empty"), name = "Empty App")
        val result = ReactNativeBackend().generate(document)
        assertTrue("screens/HomeScreen.tsx" in RnRwTestFixtures.paths(result))
        assertTrue(result.diagnostics.any { it.code == "RN_NO_SCREENS" })
        val navigator =
            RnRwTestFixtures.fileContent(
                result,
                "navigation/RootNavigator.tsx",
            )
        assertTrue(navigator.contains("Home: undefined"))
    }

    /** Unknown kinds warn and render a placeholder. */
    @Test
    fun unknownKindDiagnostic() {
        val root = RnRwTestFixtures.node("mystery", "Hologram")
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        assertTrue(result.diagnostics.any { it.code == "RN_UNKNOWN_KIND" })
        assertTrue(result.losses.any { it.contains("Hologram") })
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("Hologram"))
    }

    /** Duplicate ids, routes and components are diagnosed. */
    @Test
    fun duplicateDiagnostics() {
        val root =
            RnRwTestFixtures.node(
                "dup",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.node("same", "Text", RnRwTestFixtures.text("text", "A")),
                        RnRwTestFixtures.node("same", "Text", RnRwTestFixtures.text("text", "B")),
                    ),
            )
        val component = RnRwTestFixtures.profileCardComponent()
        val document =
            RnRwTestFixtures.document(
                root = root,
                components = listOf(component, component.copy(id = MtId("comp-2"))),
            )
        val result = ReactNativeBackend().generate(document)
        assertTrue(result.diagnostics.any { it.code == "RN_DUPLICATE_ID" })
        assertTrue(result.diagnostics.any { it.code == "RN_DUPLICATE_COMPONENT" })
    }

    /** Invalid ranges and missing required props are diagnosed. */
    @Test
    fun invalidValuesDiagnosed() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.node(
                            "bad-slider",
                            "Slider",
                            RnRwTestFixtures.num("min", 10.0),
                            RnRwTestFixtures.num("max", 5.0),
                        ),
                        RnRwTestFixtures.node("bare-image", "Image"),
                        RnRwTestFixtures.node(
                            "ghost",
                            "ComponentInstance",
                            RnRwTestFixtures.text("component", "Ghost"),
                        ),
                    ),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        assertTrue(result.diagnostics.any { it.code == "RN_RANGE" })
        assertTrue(result.diagnostics.any { it.code == "RN_REQUIRED_PROP" })
        assertTrue(result.diagnostics.any { it.code == "RN_COMPONENT_UNKNOWN" })
    }

    /** Missing theme tokens are diagnosed. */
    @Test
    fun missingTokenDiagnostic() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Text",
                RnRwTestFixtures.text("text", "Hi"),
                RnRwTestFixtures.token("color", "brandAccent"),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        assertTrue(result.diagnostics.any { it.code == "RN_TOKEN_MISSING" })
    }

    /** Every kind together generates without diagnostics of severity error. */
    @Test
    fun everyKindDocumentHasNoErrors() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.everyKindDocument(),
            )
        val errors = result.diagnostics.filter { it.severity == "error" }
        assertTrue(errors.isEmpty(), "Unexpected errors: $errors")
        assertTrue(result.losses.size >= 20, "Losses: ${result.losses}")
    }

    /** Resources are listed in the README with a loss. */
    @Test
    fun resourcesDeclared() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Image"),
                resources =
                    listOf(
                        MtResource(
                            id = MtId("res-1"),
                            kind = "image",
                            name = "cat",
                            value = "assets/cat.png",
                        ),
                    ),
            )
        val result = ReactNativeBackend().generate(document)
        val readme = RnRwTestFixtures.fileContent(result, "README.md")
        assertTrue(readme.contains("assets/cat.png"))
        assertTrue(result.losses.any { it.contains("resources") })
    }

    /** Options can suppress package metadata and README. */
    @Test
    fun optionsSuppressMetadata() {
        val result =
            ReactNativeBackend(
                RnOptions(includePackageJson = false, includeReadme = false),
            ).generate(RnRwTestFixtures.multiScreenDocument())
        val paths = RnRwTestFixtures.paths(result)
        assertFalse("package.json" in paths)
        assertFalse("README.md" in paths)
        assertTrue("App.tsx" in paths)
    }

    /** Convenience function mirrors the backend. */
    @Test
    fun convenienceFunction() {
        val document = RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Text"))
        val direct = ReactNativeBackend().generate(document)
        val convenience = generateReactNative(document)
        assertEquals(direct.files, convenience.files)
        assertEquals(direct.losses, convenience.losses)
    }

    /** Generation is deterministic. */
    @Test
    fun deterministicOutput() {
        val document = RnRwTestFixtures.everyKindDocument()
        val first = ReactNativeBackend().generate(document)
        val second = ReactNativeBackend().generate(document)
        assertEquals(first, second)
    }

    /** Accessibility props are emitted for controls. */
    @Test
    fun accessibilityProps() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("Image"),
                        RnRwTestFixtures.everyKindNode("Switch"),
                        RnRwTestFixtures.everyKindNode("Slider"),
                        RnRwTestFixtures.everyKindNode("Fab"),
                    ),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("accessibilityLabel=\"A cat\""))
        assertTrue(screen.contains("accessibilityRole=\"switch\""))
        assertTrue(screen.contains("accessibilityValue="))
        assertTrue(screen.contains("testID="))
    }

    /** Bound visibility wraps the subtree in a condition. */
    @Test
    fun boundVisibility() {
        val root =
            RnRwTestFixtures.node(
                "banner",
                "Text",
                RnRwTestFixtures.text("text", "Banner"),
                RnRwTestFixtures.binding("visible", "props.showBanner"),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("{props.showBanner ? ("))
        assertTrue(result.losses.any { it.contains("unmounts") })
    }

    /** Data-driven list uses FlatList with a row template. */
    @Test
    fun dataDrivenList() {
        val root =
            RnRwTestFixtures.node(
                "feed",
                "List",
                RnRwTestFixtures.binding("items", "props.posts"),
                RnRwTestFixtures.text("key", "id"),
                children =
                    listOf(
                        RnRwTestFixtures.node(
                            "row",
                            "ListItem",
                            RnRwTestFixtures.binding("title", "item.title"),
                        ),
                    ),
            )
        val result = ReactNativeBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "screens/HomeScreen.tsx")
        assertTrue(screen.contains("<FlatList"))
        assertTrue(screen.contains("data={props.posts ?? []}"))
        assertTrue(screen.contains("renderItem="))
        assertTrue(screen.contains("keyExtractor="))
    }

    /** Component with a param default declares the runtime loss. */
    @Test
    fun paramDefaultLoss() {
        val component =
            MtComponent(
                id = MtId("c1"),
                name = "Badge2",
                params =
                    listOf(
                        MtParam(
                            name = "label",
                            type = "String",
                            default = MtValue.Text("New"),
                        ),
                    ),
                root =
                    RnRwTestFixtures.node(
                        "b",
                        "Badge",
                        RnRwTestFixtures.binding("text", "props.label"),
                    ),
            )
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Text"),
                components = listOf(component),
            )
        val result = ReactNativeBackend().generate(document)
        assertTrue(result.losses.any { it.contains("param defaults") })
    }
}
