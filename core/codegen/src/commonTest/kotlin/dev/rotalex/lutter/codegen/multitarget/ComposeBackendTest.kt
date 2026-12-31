/**
 * Behavior tests for the Compose Multiplatform backend.
 */
package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.compose.ComposeBackendOptions
import dev.rotalex.lutter.codegen.multitarget.compose.ComposeMpBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.mtNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Returns the content of the generated file whose path ends with a suffix. */
internal fun composeFile(
    result: MtGenerationResult,
    suffix: String,
): String = result.files.first { it.path.endsWith(suffix) }.content

/** Returns every generated file content joined for marker assertions. */
internal fun composeCombined(result: MtGenerationResult): String =
    result.files.joinToString("\n") { it.path + "\n" + it.content }

/** Behavior tests for the Compose Multiplatform backend. */
class ComposeBackendTest {
    /** Hello document generates theme, resources, state, screen and app files. */
    @Test
    fun helloDocumentFileSet() {
        val result = ComposeMpBackend().generate(helloDocument())
        assertEquals(MtTarget.COMPOSE_MP, result.target)
        val paths = result.files.map { it.path }
        assertTrue(paths.any { it.endsWith("theme/LutterTheme.kt") })
        assertTrue(paths.any { it.endsWith("resources/LutterResources.kt") })
        assertTrue(paths.any { it.endsWith("state/HomeState.kt") })
        assertTrue(paths.any { it.endsWith("screens/HomeScreen.kt") })
        assertTrue(paths.any { it.endsWith("LutterApp.kt") })
        assertTrue(paths.any { it.endsWith("README.md") })
        assertTrue(paths.all { it.startsWith("src/commonMain/kotlin/") })
    }

    /** Generated screen contains the title, button and callback wiring. */
    @Test
    fun helloScreenContent() {
        val result = ComposeMpBackend().generate(helloDocument())
        val screen = composeFile(result, "HomeScreen.kt")
        assertTrue(screen.contains("fun HomeScreen("))
        assertTrue(screen.contains("state: HomeUiState"))
        assertTrue(screen.contains("callbacks: HomeCallbacks"))
        assertTrue(screen.contains("callbacks.onContinue()"))
        assertTrue(screen.contains("Arrangement.spacedBy(12.dp)"))
        assertTrue(screen.contains("Modifier.padding(16.dp)"))
        val resources = composeFile(result, "LutterResources.kt")
        assertTrue(resources.contains("Hello Lutter"))
        assertTrue(resources.contains("Continue"))
    }

    /** Generation is deterministic for identical input. */
    @Test
    fun deterministicOutput() {
        val first = ComposeMpBackend().generate(dashboardDocument())
        val second = ComposeMpBackend().generate(dashboardDocument())
        assertEquals(first.files, second.files)
        assertEquals(first.losses, second.losses)
        assertEquals(first.diagnostics, second.diagnostics)
    }

    /** Form bindings become typed state fields and change callbacks. */
    @Test
    fun formStateAndCallbacks() {
        val result = ComposeMpBackend().generate(formDocument())
        val state = composeFile(result, "ProfileState.kt")
        assertTrue(state.contains("val name: String"))
        assertTrue(state.contains("val email: String"))
        assertTrue(state.contains("val notificationsEnabled: Boolean"))
        assertTrue(state.contains("val termsAccepted: Boolean"))
        assertTrue(state.contains("val volume: Float"))
        assertTrue(state.contains("fun onNameChange(value: String)"))
        assertTrue(state.contains("fun onNotificationsEnabledChange(checked: Boolean)"))
        assertTrue(state.contains("fun onVolumeChange(value: Float)"))
        assertTrue(state.contains("fun onSave()"))
        assertTrue(state.contains("class ProfileStateHolder"))
        assertTrue(state.contains("fun rememberProfileStateHolder"))
    }

    /** Form screen uses the right Material inputs and keyboard types. */
    @Test
    fun formScreenInputs() {
        val result = ComposeMpBackend().generate(formDocument())
        val screen = composeFile(result, "ProfileScreen.kt")
        assertTrue(screen.contains("verticalScroll(rememberScrollState())"))
        assertTrue(screen.contains("OutlinedTextField("))
        assertTrue(screen.contains("KeyboardType.Email"))
        assertTrue(screen.contains("PasswordVisualTransformation()"))
        assertTrue(screen.contains("Switch("))
        assertTrue(screen.contains("Checkbox("))
        assertTrue(screen.contains("Slider("))
        assertTrue(screen.contains("valueRange = 0f..10f"))
        assertTrue(screen.contains("steps = 9"))
        assertTrue(screen.contains("Icons.Filled.Person"))
    }

    /** Dashboard theme maps tokens to light and dark Material schemes. */
    @Test
    fun dashboardTheme() {
        val result = ComposeMpBackend().generate(dashboardDocument())
        val theme = composeFile(result, "LutterTheme.kt")
        assertTrue(theme.contains("lightColorScheme("))
        assertTrue(theme.contains("darkColorScheme("))
        assertTrue(theme.contains("primary = Color(0xFF2E7D32)"))
        assertTrue(theme.contains("primary = Color(0xFF81C784)"))
        assertTrue(theme.contains("object LutterTokens"))
        assertTrue(theme.contains("brandAccent"))
        assertTrue(theme.contains("spacingMedium"))
        assertTrue(theme.contains("fun LutterTheme("))
        assertTrue(theme.contains("MaterialTheme("))
    }

    /** Dashboard screen wires scaffold slots, collections and dialogs. */
    @Test
    fun dashboardScreen() {
        val result = ComposeMpBackend().generate(dashboardDocument())
        val screen = composeFile(result, "DashboardScreen.kt")
        assertTrue(screen.contains("Scaffold("))
        assertTrue(screen.contains("topBar = {"))
        assertTrue(screen.contains("bottomBar = {"))
        assertTrue(screen.contains("floatingActionButton = {"))
        assertTrue(screen.contains("TopAppBar("))
        assertTrue(screen.contains("NavigationBar("))
        assertTrue(screen.contains("ExtendedFloatingActionButton("))
        assertTrue(screen.contains("LazyColumn("))
        assertTrue(screen.contains("items(state.tasks)"))
        assertTrue(screen.contains("if (state.showBanner)"))
        assertTrue(screen.contains("for (item in state.tags)"))
        assertTrue(screen.contains("AlertDialog("))
        assertTrue(screen.contains("if (state.showDeleteDialog)"))
        assertTrue(screen.contains("StatCard("))
        assertTrue(screen.contains("BadgedBox("))
        assertTrue(screen.contains("TabRow("))
    }

    /** Component generation declares typed parameters and defaults. */
    @Test
    fun componentGeneration() {
        val result = ComposeMpBackend().generate(dashboardDocument())
        val component = composeFile(result, "components/StatCard.kt")
        assertTrue(component.contains("fun StatCard("))
        assertTrue(component.contains("title: String,"))
        assertTrue(component.contains("value: String = \"0\""))
        assertTrue(component.contains("highlighted: Boolean = false"))
        assertTrue(component.contains("ElevatedCard("))
        assertTrue(component.contains("StatCardPreview"))
    }

    /** Navigation host contains every route and parameterized builders. */
    @Test
    fun navigationHost() {
        val result = ComposeMpBackend().generate(dashboardDocument())
        val app = composeFile(result, "LutterApp.kt")
        assertTrue(app.contains("object LutterRoutes"))
        assertTrue(app.contains("const val DASHBOARD: String = \"dashboard\""))
        assertTrue(app.contains("const val TASK_DETAIL: String = \"task/{taskId}\""))
        assertTrue(app.contains("fun taskDetailRoute(taskId: String)"))
        assertTrue(app.contains("NavHost("))
        assertTrue(app.contains("startDestination = LutterRoutes.DASHBOARD"))
        assertTrue(app.contains("navController.navigate(route)"))
        assertTrue(app.contains("navController.popBackStack()"))
    }

    /** Search screen generates a lazy grid over bound results. */
    @Test
    fun gridScreen() {
        val result = ComposeMpBackend().generate(dashboardDocument())
        val screen = composeFile(result, "SearchScreen.kt")
        assertTrue(screen.contains("LazyVerticalGrid("))
        assertTrue(screen.contains("GridCells.Fixed(2)"))
        assertTrue(screen.contains("items(state.results)"))
    }

    /** Broken input produces diagnostics and declared losses, not crashes. */
    @Test
    fun brokenDocumentDiagnostics() {
        val result = ComposeMpBackend().generate(brokenDocument())
        val codes = result.diagnostics.map { it.code }
        assertTrue("compose.duplicateNodeId" in codes)
        assertTrue("compose.unknownKind" in codes)
        assertTrue("compose.invalidRange" in codes)
        assertTrue("compose.unknownComponent" in codes)
        assertTrue("compose.duplicateScreen" in codes)
        assertTrue("compose.duplicateRoute" in codes)
        assertTrue("compose.unknownRoute" in codes)
        assertTrue(result.losses.any { it.contains("Remote image") })
        assertTrue(result.losses.any { it.contains("rocketShip") })
        assertTrue(result.files.isNotEmpty())
    }

    /** Empty documents still generate a coherent app entry. */
    @Test
    fun emptyDocumentGenerates() {
        val result = ComposeMpBackend().generate(emptyDocument())
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.any { it.code == "compose.noScreens" })
        val app = composeFile(result, "LutterApp.kt")
        assertTrue(app.contains("const val HOME"))
    }

    /** Custom options change package, paths and optional outputs. */
    @Test
    fun customOptions() {
        val options =
            ComposeBackendOptions(
                packageName = "com.example.ui",
                generatePreviews = false,
                generateReadme = false,
                extractStringResources = false,
            )
        val result = ComposeMpBackend(options).generate(helloDocument())
        assertTrue(result.files.none { it.path.endsWith("README.md") })
        assertTrue(result.files.all { it.path.contains("com/example/ui") || it.path.endsWith("README.md") })
        val screen = composeFile(result, "HomeScreen.kt")
        assertTrue(screen.contains("package com.example.ui.screens"))
        assertFalse(screen.contains("Preview"))
        assertTrue(screen.contains("\"Hello Lutter\""))
    }

    /** When based navigation avoids the Navigation Compose dependency. */
    @Test
    fun whenBasedNavigation() {
        val options = ComposeBackendOptions(useNavigationCompose = false)
        val result = ComposeMpBackend(options).generate(dashboardDocument())
        val app = composeFile(result, "LutterApp.kt")
        assertTrue(app.contains("when (currentRoute)"))
        assertFalse(app.contains("NavHost("))
        assertTrue(result.losses.any { it.contains("when based host") })
    }

    /** String escaping handles quotes, dollars and newlines. */
    @Test
    fun stringEscaping() {
        val document =
            singleNodeDocument(
                mtNode("n", "Text", mtText("text", "Cost \$5 \"quoted\"\nnext")),
            )
        val result =
            ComposeMpBackend(
                ComposeBackendOptions(extractStringResources = false),
            ).generate(document)
        val combined = composeCombined(result)
        assertTrue(combined.contains("\\\$5"))
        assertTrue(combined.contains("\\\"quoted\\\""))
        assertTrue(combined.contains("\\nnext"))
    }

    /** Margin, elevation and remote images declare their losses. */
    @Test
    fun declaredLosses() {
        val document =
            singleNodeDocument(
                mtNode(
                    "n",
                    "Column",
                    children =
                        listOf(
                            mtNode("a", "Text", mtText("text", "A"), mtNumber("margin", 8.0)),
                            mtNode("b", "Box", mtNumber("elevation", 4.0)),
                            mtNode("c", "Image", mtText("src", "https:" + "/" + "/example.com/x.png")),
                        ),
                ),
            )
        val result = ComposeMpBackend().generate(document)
        assertTrue(result.losses.any { it.contains("Margin") })
        assertTrue(result.losses.any { it.contains("Elevation") })
        assertTrue(result.losses.any { it.contains("Remote image") })
    }

    /** Token references resolve to Material roles and the token object. */
    @Test
    fun tokenReferences() {
        val document =
            MtDocument(
                id = MtId("token-doc"),
                name = "Tokens",
                theme =
                    MtTheme(
                        name = "brand",
                        tokens =
                            mapOf(
                                "primary" to MtValue.Color(0xFF112233),
                                "brandAccent" to MtValue.Color(0xFFFFC300),
                            ),
                    ),
                screens =
                    listOf(
                        MtScreen(
                            id = MtId("tokens"),
                            name = "Tokens",
                            route = "tokens",
                            root =
                                mtNode(
                                    "root",
                                    "Column",
                                    children =
                                        listOf(
                                            mtNode("a", "Text", mtText("text", "A"), mtToken("color", "primary")),
                                            mtNode("b", "Text", mtText("text", "B"), mtToken("color", "brandAccent")),
                                        ),
                                ),
                        ),
                    ),
            )
        val result = ComposeMpBackend().generate(document)
        val screen = composeFile(result, "TokensScreen.kt")
        assertTrue(screen.contains("MaterialTheme.colorScheme.primary"))
        assertTrue(screen.contains("LutterTokens.brandAccent"))
    }

    /** Visibility bindings guard generated nodes. */
    @Test
    fun visibilityGuard() {
        val document =
            singleNodeDocument(
                mtNode("n", "Text", mtText("text", "Secret"), mtBind("visible", "state.showSecret")),
            )
        val result = ComposeMpBackend().generate(document)
        val screen = composeFile(result, "SingleScreen.kt")
        assertTrue(screen.contains("if (state.showSecret)"))
    }

    /** Unbound editable controls receive remembered local state. */
    @Test
    fun localStateForUnboundControls() {
        val document =
            singleNodeDocument(
                mtNode(
                    "n",
                    "Column",
                    children =
                        listOf(
                            mtNode("field", "TextField", mtText("label", "Name")),
                            mtNode("toggle", "Switch", mtText("label", "On")),
                            mtNode("level", "Slider", mtNumber("value", 2.0), mtNumber("max", 5.0)),
                        ),
                ),
            )
        val result = ComposeMpBackend().generate(document)
        val screen = composeFile(result, "SingleScreen.kt")
        assertTrue(screen.contains("by remember { mutableStateOf("))
        assertTrue(screen.contains("mutableStateOf(false)"))
        assertTrue(screen.contains("mutableStateOf(2f)"))
    }

    /** Readme lists files, screens, losses and diagnostics. */
    @Test
    fun readmeContent() {
        val result = ComposeMpBackend().generate(dashboardDocument())
        val readme = composeFile(result, "README.md")
        assertTrue(readme.contains("Generated Compose Multiplatform code"))
        assertTrue(readme.contains("Dashboard route dashboard"))
        assertTrue(readme.contains("Declared losses"))
        assertTrue(readme.contains("no existing file is modified"))
    }
}
