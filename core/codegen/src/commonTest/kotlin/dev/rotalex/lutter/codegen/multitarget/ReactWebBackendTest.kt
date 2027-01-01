package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.reactweb.ReactWebBackend
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwOptions
import dev.rotalex.lutter.codegen.multitarget.reactweb.generateReactWeb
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
 * Behavior tests for the React web backend.
 */
class ReactWebBackendTest {
    /** Column renders with its expected marker. */
    @Test
    fun rwKindColumn() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Column"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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
    fun rwKindRow() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Row"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("flex-direction: row"),
            "Expected marker for Row in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Row")
    }

    /** Box renders with its expected marker. */
    @Test
    fun rwKindBox() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Box"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("width: 120px"),
            "Expected marker for Box in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Box")
    }

    /** Text renders with its expected marker. */
    @Test
    fun rwKindText() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Text"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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
    fun rwKindButton() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Button"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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
    fun rwKindImage() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Image"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("alt=\"A cat\""),
            "Expected marker for Image in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Image")
    }

    /** Icon renders with its expected marker. */
    @Test
    fun rwKindIcon() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Icon"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("data-icon=\"favorite\""),
            "Expected marker for Icon in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Icon")
    }

    /** TextField renders with its expected marker. */
    @Test
    fun rwKindTextField() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("TextField"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("type=\"email\""),
            "Expected marker for TextField in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for TextField")
    }

    /** Switch renders with its expected marker. */
    @Test
    fun rwKindSwitch() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Switch"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("role=\"switch\""),
            "Expected marker for Switch in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Switch")
    }

    /** Checkbox renders with its expected marker. */
    @Test
    fun rwKindCheckbox() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Checkbox"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("type=\"checkbox\""),
            "Expected marker for Checkbox in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Checkbox")
    }

    /** Slider renders with its expected marker. */
    @Test
    fun rwKindSlider() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Slider"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("type=\"range\""),
            "Expected marker for Slider in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Slider")
    }

    /** Card renders with its expected marker. */
    @Test
    fun rwKindCard() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Card"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<article"),
            "Expected marker for Card in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Card")
    }

    /** List renders with its expected marker. */
    @Test
    fun rwKindList() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("List"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<ul"),
            "Expected marker for List in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for List")
    }

    /** ListItem renders with its expected marker. */
    @Test
    fun rwKindListItem() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("ListItem"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<li"),
            "Expected marker for ListItem in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for ListItem")
    }

    /** TopBar renders with its expected marker. */
    @Test
    fun rwKindTopBar() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("TopBar"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<header"),
            "Expected marker for TopBar in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for TopBar")
    }

    /** BottomBar renders with its expected marker. */
    @Test
    fun rwKindBottomBar() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("BottomBar"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<nav"),
            "Expected marker for BottomBar in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for BottomBar")
    }

    /** Tabs renders with its expected marker. */
    @Test
    fun rwKindTabs() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Tabs"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("role=\"tablist\""),
            "Expected marker for Tabs in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Tabs")
    }

    /** Chip renders with its expected marker. */
    @Test
    fun rwKindChip() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Chip"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("aria-pressed"),
            "Expected marker for Chip in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Chip")
    }

    /** Fab renders with its expected marker. */
    @Test
    fun rwKindFab() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Fab"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("aria-label=\"Create item\""),
            "Expected marker for Fab in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Fab")
    }

    /** Dialog renders with its expected marker. */
    @Test
    fun rwKindDialog() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Dialog"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<dialog"),
            "Expected marker for Dialog in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Dialog")
    }

    /** Spacer renders with its expected marker. */
    @Test
    fun rwKindSpacer() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Spacer"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("aria-hidden"),
            "Expected marker for Spacer in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Spacer")
    }

    /** Divider renders with its expected marker. */
    @Test
    fun rwKindDivider() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Divider"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<hr"),
            "Expected marker for Divider in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Divider")
    }

    /** Progress renders with its expected marker. */
    @Test
    fun rwKindProgress() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Progress"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<progress"),
            "Expected marker for Progress in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Progress")
    }

    /** Avatar renders with its expected marker. */
    @Test
    fun rwKindAvatar() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Avatar"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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
    fun rwKindBadge() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Badge"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("role=\"status\""),
            "Expected marker for Badge in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Badge")
    }

    /** Scaffold renders with its expected marker. */
    @Test
    fun rwKindScaffold() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Scaffold"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("<main"),
            "Expected marker for Scaffold in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Scaffold")
    }

    /** Scroll renders with its expected marker. */
    @Test
    fun rwKindScroll() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Scroll"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("tabIndex={0}"),
            "Expected marker for Scroll in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Scroll")
    }

    /** Grid renders with its expected marker. */
    @Test
    fun rwKindGrid() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Grid"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        val styles =
            result.files
                .filter { it.path.endsWith(".css") }
                .joinToString("\n") { it.content }
        assertTrue(
            (screen + styles).contains("display: grid"),
            "Expected marker for Grid in generated output",
        )
        assertTrue(result.losses.isNotEmpty(), "Losses must be declared for Grid")
    }

    /** ComponentInstance renders with its expected marker. */
    @Test
    fun rwKindComponentInstance() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("ComponentInstance"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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
    fun rwKindConditional() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Conditional"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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
    fun rwKindRepeat() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Repeat"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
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

    /** Target identity is reported. */
    @Test
    fun targetIsReactWeb() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Text")),
            )
        assertEquals(MtTarget.REACT_WEB, result.target)
        assertEquals(MtTarget.REACT_WEB, ReactWebBackend().target)
    }

    /** Vite project skeleton files are generated. */
    @Test
    fun projectSkeletonFiles() {
        val result = ReactWebBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val paths = RnRwTestFixtures.paths(result)
        assertTrue("index.html" in paths)
        assertTrue("src/main.tsx" in paths)
        assertTrue("src/App.tsx" in paths)
        assertTrue("src/routes.tsx" in paths)
        assertTrue("src/theme/theme.css" in paths)
        assertTrue("src/screens/HomeScreen.tsx" in paths)
        assertTrue("src/screens/HomeScreen.module.css" in paths)
        assertTrue("src/screens/ProfileScreen.tsx" in paths)
        assertTrue("src/screens/index.ts" in paths)
        assertTrue("src/components/index.ts" in paths)
        assertTrue("src/css-modules.d.ts" in paths)
        assertTrue("package.json" in paths)
        assertTrue("tsconfig.json" in paths)
        assertTrue("vite.config.ts" in paths)
        assertTrue("README.md" in paths)
        assertEquals(paths.sorted(), paths)
    }

    /** Routes carry patterns, titles and a fallback redirect. */
    @Test
    fun routesAndFallback() {
        val result = ReactWebBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val routes = RnRwTestFixtures.fileContent(result, "src/routes.tsx")
        assertTrue(routes.contains("path=\"/profile/:userId\""))
        assertTrue(routes.contains("path=\"/settings\""))
        assertTrue(routes.contains("path=\"*\""))
        assertTrue(routes.contains("<Navigate to='/home' replace />"))
        assertTrue(routes.contains("export const routeInfos"))
        assertTrue(routes.contains("Profile | Shop"))
    }

    /** App shell has a skip link and router. */
    @Test
    fun appShellAccessibility() {
        val result = ReactWebBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val app = RnRwTestFixtures.fileContent(result, "src/App.tsx")
        assertTrue(app.contains("<BrowserRouter>"))
        assertTrue(app.contains("Skip to main content"))
        assertTrue(app.contains("href=\"#main-content\""))
        val theme = RnRwTestFixtures.fileContent(result, "src/theme/theme.css")
        assertTrue(theme.contains(".skip-link:focus-visible"))
    }

    /** Index document bootstraps the stored theme. */
    @Test
    fun indexHtmlThemeBootstrap() {
        val result =
            ReactWebBackend(
                RwOptions(language = "es"),
            ).generate(RnRwTestFixtures.multiScreenDocument())
        val index = RnRwTestFixtures.fileContent(result, "index.html")
        assertTrue(index.contains("<html lang=\"es\">"))
        assertTrue(index.contains("lutter-theme"))
        assertTrue(index.contains("document.documentElement.dataset.theme"))
        assertTrue(index.contains("<div id=\"root\"></div>"))
        assertTrue(index.contains("src=\"/src/main.tsx\""))
    }

    /** Theme css defines light, dark and media-query variants. */
    @Test
    fun themeCssVariants() {
        val theme =
            MtTheme(
                name = "brand",
                tokens =
                    mapOf(
                        "primary" to MtValue.Color(0xFF224466),
                        "spacingLg" to MtValue.Number(28.0),
                    ),
            )
        val document =
            RnRwTestFixtures.document(
                RnRwTestFixtures.everyKindNode("Button"),
                theme = theme,
            )
        val result = ReactWebBackend().generate(document)
        val css = RnRwTestFixtures.fileContent(result, "src/theme/theme.css")
        assertTrue(css.contains(":root {"))
        assertTrue(css.contains("--primary: #224466;"))
        assertTrue(css.contains("[data-theme='dark']"))
        assertTrue(css.contains("@media (prefers-color-scheme: dark)"))
        assertTrue(css.contains("@media (prefers-reduced-motion: reduce)"))
        assertTrue(css.contains("color-scheme: dark;"))
    }

    /** Semantic landmarks appear in a scaffold screen. */
    @Test
    fun semanticLandmarks() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Scaffold")),
            )
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("<header"))
        assertTrue(screen.contains("<main"))
        assertTrue(screen.contains("<h1"))
    }

    /** Form controls are labelled and controlled. */
    @Test
    fun labelledControlledForm() {
        val root =
            RnRwTestFixtures.node(
                "form",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("TextField"),
                        RnRwTestFixtures.everyKindNode("Checkbox"),
                        RnRwTestFixtures.everyKindNode("Slider"),
                    ),
            )
        val result = ReactWebBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("htmlFor=\"field-n-field\""))
        assertTrue(screen.contains("id=\"field-n-field\""))
        assertTrue(screen.contains("autoComplete=\"email\""))
        assertTrue(screen.contains("event.target.value"))
        assertTrue(screen.contains("event.target.checked"))
        assertTrue(screen.contains("Number(event.target.value)"))
        assertTrue(screen.contains("useState"))
    }

    /** Text field errors are described and announced. */
    @Test
    fun textFieldErrorWiring() {
        val root =
            RnRwTestFixtures.node(
                "email",
                "TextField",
                RnRwTestFixtures.text("label", "Email"),
                RnRwTestFixtures.text("error", "Enter a valid email"),
                RnRwTestFixtures.bool("required", true),
            )
        val result = ReactWebBackend().generate(RnRwTestFixtures.document(root))
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("aria-describedby=\"field-email-description\""))
        assertTrue(screen.contains("aria-invalid={true}"))
        assertTrue(screen.contains("role=\"alert\""))
        assertTrue(screen.contains("Enter a valid email"))
        assertTrue(screen.contains("required"))
    }

    /** Tabs follow the ARIA tabs pattern. */
    @Test
    fun tabsPattern() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Tabs")),
            )
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("role=\"tablist\""))
        assertTrue(screen.contains("role=\"tab\""))
        assertTrue(screen.contains("role=\"tabpanel\""))
        assertTrue(screen.contains("aria-selected="))
        assertTrue(screen.contains("aria-controls="))
        assertTrue(screen.contains("aria-labelledby="))
        assertTrue(result.losses.any { it.contains("arrow-key") })
    }

    /** Dialog uses the native element with ref synchronization. */
    @Test
    fun nativeDialog() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Dialog")),
            )
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("<dialog"))
        assertTrue(screen.contains("useRef<HTMLDialogElement>(null)"))
        assertTrue(screen.contains("dialog.showModal()"))
        assertTrue(screen.contains("aria-labelledby="))
        val css =
            RnRwTestFixtures.fileContent(
                result,
                "src/screens/HomeScreen.module.css",
            )
        assertTrue(css.contains("::backdrop"))
    }

    /** CSS modules carry focus, hover and responsive rules. */
    @Test
    fun cssModuleRules() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("Button"),
                        RnRwTestFixtures.everyKindNode("Grid"),
                        RnRwTestFixtures.everyKindNode("Switch"),
                    ),
            )
        val result = ReactWebBackend().generate(RnRwTestFixtures.document(root))
        val css =
            RnRwTestFixtures.fileContent(
                result,
                "src/screens/HomeScreen.module.css",
            )
        assertTrue(css.contains(":focus-visible"))
        assertTrue(css.contains(":hover:not(:disabled)"))
        assertTrue(css.contains("@media (max-width: 900px)"))
        assertTrue(css.contains("@media (max-width: 560px)"))
        assertTrue(css.contains("[aria-checked='true']"))
        assertTrue(css.contains("prefers-reduced-motion"))
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("import styles from './HomeScreen.module.css';"))
        assertTrue(screen.contains("styles['"))
    }

    /** Component props interface is typed. */
    @Test
    fun componentPropsInterface() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("ComponentInstance"),
                components = listOf(RnRwTestFixtures.profileCardComponent()),
            )
        val result = ReactWebBackend().generate(document)
        val component =
            RnRwTestFixtures.fileContent(
                result,
                "src/components/ProfileCard.tsx",
            )
        assertTrue(component.contains("export interface ProfileCardProps"))
        assertTrue(component.contains("title: string;"))
        assertTrue(component.contains("subtitle?: string | null;"))
        assertTrue(component.contains("children?: ReactNode;"))
        assertTrue(
            "src/components/ProfileCard.module.css" in RnRwTestFixtures.paths(result),
        )
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(
            screen.contains("import ProfileCard from '../components/ProfileCard';"),
        )
    }

    /** Route buttons become router links. */
    @Test
    fun routeButtonBecomesLink() {
        val result = ReactWebBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("<Link"))
        assertTrue(screen.contains("to=\"/profile/:userId\""))
        assertTrue(screen.contains("from 'react-router-dom'"))
    }

    /** Empty document generates a placeholder. */
    @Test
    fun emptyDocumentPlaceholder() {
        val document = MtDocument(id = MtId("empty"), name = "Empty App")
        val result = ReactWebBackend().generate(document)
        assertTrue("src/screens/HomeScreen.tsx" in RnRwTestFixtures.paths(result))
        assertTrue(
            "src/screens/HomeScreen.module.css" in RnRwTestFixtures.paths(result),
        )
        assertTrue(result.diagnostics.any { it.code == "RW_NO_SCREENS" })
        val routes = RnRwTestFixtures.fileContent(result, "src/routes.tsx")
        assertTrue(routes.contains("path=\"/\""))
    }

    /** Unknown kinds and duplicates are diagnosed. */
    @Test
    fun diagnosticsForDefects() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.node("mystery", "Hologram"),
                        RnRwTestFixtures.node("same", "Text", RnRwTestFixtures.text("text", "A")),
                        RnRwTestFixtures.node("same", "Text", RnRwTestFixtures.text("text", "B")),
                        RnRwTestFixtures.node("bare", "Image"),
                        RnRwTestFixtures.node(
                            "bad",
                            "Slider",
                            RnRwTestFixtures.num("min", 9.0),
                            RnRwTestFixtures.num("max", 1.0),
                        ),
                    ),
            )
        val result = ReactWebBackend().generate(RnRwTestFixtures.document(root))
        assertTrue(result.diagnostics.any { it.code == "RW_UNKNOWN_KIND" })
        assertTrue(result.diagnostics.any { it.code == "RW_DUPLICATE_ID" })
        assertTrue(result.diagnostics.any { it.code == "RW_IMAGE_ALT" })
        assertTrue(result.diagnostics.any { it.code == "RW_RANGE" })
        assertTrue(result.losses.any { it.contains("Hologram") })
    }

    /** Heading order jumps are diagnosed. */
    @Test
    fun headingOrderDiagnostic() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.node(
                            "h1",
                            "Text",
                            RnRwTestFixtures.text("text", "Title"),
                            RnRwTestFixtures.text("variant", "h1"),
                        ),
                        RnRwTestFixtures.node(
                            "h4",
                            "Text",
                            RnRwTestFixtures.text("text", "Deep"),
                            RnRwTestFixtures.text("variant", "h4"),
                        ),
                    ),
            )
        val result = ReactWebBackend().generate(RnRwTestFixtures.document(root))
        assertTrue(result.diagnostics.any { it.code == "RW_HEADING_ORDER" })
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("<h1"))
        assertTrue(screen.contains("<h4"))
    }

    /** Every kind together has no error diagnostics. */
    @Test
    fun everyKindDocumentHasNoErrors() {
        val result = ReactWebBackend().generate(RnRwTestFixtures.everyKindDocument())
        val errors = result.diagnostics.filter { it.severity == "error" }
        assertTrue(errors.isEmpty(), "Unexpected errors: $errors")
        assertTrue(result.losses.size >= 20)
    }

    /** Resources and losses reach the README. */
    @Test
    fun readmeContents() {
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Image"),
                resources =
                    listOf(
                        MtResource(
                            id = MtId("res-1"),
                            kind = "image",
                            name = "cat",
                            value = "cat.png",
                        ),
                    ),
            )
        val result = ReactWebBackend().generate(document)
        val readme = RnRwTestFixtures.fileContent(result, "README.md")
        assertTrue(readme.contains("## Accessibility"))
        assertTrue(readme.contains("cat.png"))
        assertTrue(readme.contains("## Declared losses"))
        assertTrue(result.losses.any { it.contains("public/") })
    }

    /** Options suppress metadata. */
    @Test
    fun optionsSuppressMetadata() {
        val result =
            ReactWebBackend(
                RwOptions(includePackageJson = false, includeReadme = false),
            ).generate(RnRwTestFixtures.multiScreenDocument())
        val paths = RnRwTestFixtures.paths(result)
        assertFalse("package.json" in paths)
        assertFalse("README.md" in paths)
        assertTrue("src/App.tsx" in paths)
    }

    /** Convenience function and determinism. */
    @Test
    fun convenienceAndDeterminism() {
        val document = RnRwTestFixtures.everyKindDocument()
        val first = ReactWebBackend().generate(document)
        val second = generateReactWeb(document)
        assertEquals(first, second)
    }

    /** Bound visibility and conditional branches. */
    @Test
    fun conditionalRendering() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.document(RnRwTestFixtures.everyKindNode("Conditional")),
            )
        val screen = RnRwTestFixtures.fileContent(result, "src/screens/HomeScreen.tsx")
        assertTrue(screen.contains("{props.showBanner ? ("))
        assertTrue(screen.contains("Banner"))
        assertTrue(screen.contains("No banner"))
    }

    /** Param defaults declare a loss. */
    @Test
    fun paramDefaultLoss() {
        val component =
            MtComponent(
                id = MtId("c1"),
                name = "Tag",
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
                        "t",
                        "Badge",
                        RnRwTestFixtures.binding("text", "props.label"),
                    ),
            )
        val document =
            RnRwTestFixtures.document(
                root = RnRwTestFixtures.everyKindNode("Text"),
                components = listOf(component),
            )
        val result = ReactWebBackend().generate(document)
        assertTrue(result.losses.any { it.contains("param defaults") })
    }

    /** Package metadata lists router and Vite. */
    @Test
    fun packageMetadata() {
        val result = ReactWebBackend().generate(RnRwTestFixtures.multiScreenDocument())
        val packageJson = RnRwTestFixtures.fileContent(result, "package.json")
        assertTrue(packageJson.contains("react-router-dom"))
        assertTrue(packageJson.contains("\"dev\": \"vite\""))
        val vite = RnRwTestFixtures.fileContent(result, "vite.config.ts")
        assertTrue(vite.contains("@vitejs/plugin-react"))
    }
}
