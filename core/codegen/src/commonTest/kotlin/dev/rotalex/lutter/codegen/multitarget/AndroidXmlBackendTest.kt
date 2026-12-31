
package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.androidxml.AndroidHostType
import dev.rotalex.lutter.codegen.multitarget.androidxml.AndroidXmlBackend
import dev.rotalex.lutter.codegen.multitarget.androidxml.AndroidXmlBackendOptions
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.mtNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Behavior tests for the Android Views XML backend.
 *
 * Returns the content of the generated file whose path ends with a suffix.
 */
internal fun androidFile(
    result: MtGenerationResult,
    suffix: String,
): String = result.files.first { it.path.endsWith(suffix) }.content

/** Returns every generated file content joined for marker assertions. */
internal fun androidCombined(result: MtGenerationResult): String =
    result.files.joinToString("\n") { it.path + "\n" + it.content }

/** Behavior tests for the Android Views XML backend. */
class AndroidXmlBackendTest {
    /** Hello document generates layouts, values, binding and hosts. */
    @Test
    fun helloDocumentFileSet() {
        val result = AndroidXmlBackend().generate(helloDocument())
        assertEquals(MtTarget.ANDROID_XML, result.target)
        val paths = result.files.map { it.path }
        assertTrue(paths.any { it.endsWith("layout/screen_home.xml") })
        assertTrue(paths.any { it.endsWith("values/colors.xml") })
        assertTrue(paths.any { it.endsWith("values/strings.xml") })
        assertTrue(paths.any { it.endsWith("values/themes.xml") })
        assertTrue(paths.any { it.endsWith("navigation/lutter_nav_graph.xml") })
        assertTrue(paths.any { it.endsWith("binding/HomeBinding.kt") })
        assertTrue(paths.any { it.endsWith("state/HomeState.kt") })
        assertTrue(paths.any { it.endsWith("ui/HomeFragment.kt") })
        assertTrue(paths.any { it.endsWith("MainActivity.kt") })
        assertTrue(paths.any { it.endsWith("layout/activity_main.xml") })
    }

    /** Hello layout contains the stack, text, button and string resources. */
    @Test
    fun helloLayoutContent() {
        val result = AndroidXmlBackend().generate(helloDocument())
        val layout = androidFile(result, "screen_home.xml")
        assertTrue(layout.contains("<LinearLayout"))
        assertTrue(layout.contains("android:orientation=\"vertical\""))
        assertTrue(layout.contains("android:padding=\"16dp\""))
        assertTrue(layout.contains("MaterialButton"))
        assertTrue(layout.contains("@string/"))
        val strings = androidFile(result, "strings.xml")
        assertTrue(strings.contains("Hello Lutter"))
        assertTrue(strings.contains("Continue"))
        val binding = androidFile(result, "HomeBinding.kt")
        assertTrue(binding.contains("class HomeBinding"))
        assertTrue(binding.contains("fun onContinue()"))
        assertTrue(binding.contains("setOnClickListener { listener.onContinue() }"))
    }

    /** Generation is deterministic for identical input. */
    @Test
    fun deterministicOutput() {
        val first = AndroidXmlBackend().generate(dashboardDocument())
        val second = AndroidXmlBackend().generate(dashboardDocument())
        assertEquals(first.files, second.files)
        assertEquals(first.losses, second.losses)
        assertEquals(first.diagnostics, second.diagnostics)
    }

    /** Form layout uses Material inputs with hints and input types. */
    @Test
    fun formLayout() {
        val result = AndroidXmlBackend().generate(formDocument())
        val layout = androidFile(result, "screen_profile.xml")
        assertTrue(layout.contains("NestedScrollView"))
        assertTrue(layout.contains("TextInputLayout"))
        assertTrue(layout.contains("TextInputEditText"))
        assertTrue(layout.contains("android:inputType=\"textEmailAddress\""))
        assertTrue(layout.contains("android:inputType=\"textPassword\""))
        assertTrue(layout.contains("app:endIconMode=\"password_toggle\""))
        assertTrue(layout.contains("MaterialSwitch"))
        assertTrue(layout.contains("MaterialCheckBox"))
        assertTrue(layout.contains("com.google.android.material.slider.Slider"))
        assertTrue(layout.contains("android:valueTo=\"10\""))
    }

    /** Form binding wires text, checked and slider listeners plus state. */
    @Test
    fun formBinding() {
        val result = AndroidXmlBackend().generate(formDocument())
        val binding = androidFile(result, "ProfileBinding.kt")
        assertTrue(binding.contains("interface ProfileListener"))
        assertTrue(binding.contains("fun onNameChange(value: String)"))
        assertTrue(binding.contains("fun onNotificationsEnabledChange(checked: Boolean)"))
        assertTrue(binding.contains("fun onVolumeChange(value: Float)"))
        assertTrue(binding.contains("addTextChangedListener"))
        assertTrue(binding.contains("setOnCheckedChangeListener"))
        assertTrue(binding.contains("addOnChangeListener"))
        assertTrue(binding.contains("fun update(state: ProfileUiState)"))
        val state = androidFile(result, "ProfileState.kt")
        assertTrue(state.contains("val name: String"))
        assertTrue(state.contains("val volume: Float"))
    }

    /** Dashboard values resources carry theme tokens and night variants. */
    @Test
    fun dashboardValues() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val colors = androidFile(result, "values/colors.xml")
        assertTrue(colors.contains("<color name=\"primary\">#FF2E7D32</color>"))
        assertTrue(colors.contains("brand_accent"))
        val night = androidFile(result, "values-night/colors.xml")
        assertTrue(night.contains("#FF81C784"))
        val dimens = androidFile(result, "dimens.xml")
        assertTrue(dimens.contains("spacing_medium"))
        assertTrue(dimens.contains("lutter_spacing_md"))
        val themes = androidFile(result, "values/themes.xml")
        assertTrue(themes.contains("Theme.Material3.DayNight.NoActionBar"))
        assertTrue(themes.contains("colorPrimary"))
        val styles = androidFile(result, "styles.xml")
        assertTrue(styles.contains("LutterShapeAppearance.Circle"))
    }

    /** Dashboard layout wires scaffold, bars, collections and dialog. */
    @Test
    fun dashboardLayout() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val layout = androidFile(result, "screen_dashboard.xml")
        assertTrue(layout.contains("CoordinatorLayout"))
        assertTrue(layout.contains("AppBarLayout"))
        assertTrue(layout.contains("MaterialToolbar"))
        assertTrue(layout.contains("BottomNavigationView"))
        assertTrue(layout.contains("ExtendedFloatingActionButton"))
        assertTrue(layout.contains("RecyclerView"))
        assertTrue(layout.contains("TabLayout"))
        assertTrue(layout.contains("@layout/component_stat_card"))
        assertTrue(layout.contains("ShapeableImageView") || layout.contains("android:gravity=\"center\""))
        val paths = result.files.map { it.path }
        assertTrue(paths.any { it.contains("menu_") && it.endsWith(".xml") })
        assertTrue(paths.any { it.contains("dialog_dashboard_confirm_dialog") })
        assertTrue(paths.any { it.contains("item_dashboard_task_list") })
        assertTrue(paths.any { it.contains("item_dashboard_tag_repeat") })
    }

    /** Dashboard binding exposes adapters, dialog helper and navigation. */
    @Test
    fun dashboardBinding() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val binding = androidFile(result, "DashboardBinding.kt")
        assertTrue(binding.contains("class DashboardBinding"))
        assertTrue(binding.contains("DashboardTaskListAdapter"))
        assertTrue(binding.contains("fun showConfirmDialog"))
        assertTrue(binding.contains("AlertDialog.Builder"))
        assertTrue(binding.contains("listener.onNavigate"))
        assertTrue(binding.contains("setOnItemSelectedListener"))
        assertTrue(binding.contains("addOnTabSelectedListener"))
        assertTrue(binding.contains("visibility = if (state.showBanner)"))
    }

    /** Navigation graph contains destinations, arguments and deep links. */
    @Test
    fun navigationGraph() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val graph = androidFile(result, "lutter_nav_graph.xml")
        assertTrue(graph.contains("app:startDestination=\"@id/dashboard_destination\""))
        assertTrue(graph.contains("search_destination"))
        assertTrue(graph.contains("task_detail_destination"))
        assertTrue(graph.contains("android:name=\"taskId\""))
        assertTrue(graph.contains("app:uri=\"lutter:"))
        val routes = androidFile(result, "LutterRoutes.kt")
        assertTrue(routes.contains("const val DASHBOARD: String = \"dashboard\""))
        assertTrue(routes.contains("fun taskDetailRoute(taskId: String)"))
    }

    /** Icon placeholders and badge drawable are generated. */
    @Test
    fun drawables() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val paths = result.files.map { it.path }
        assertTrue(paths.any { it.endsWith("drawable/ic_home.xml") })
        assertTrue(paths.any { it.endsWith("drawable/ic_search.xml") })
        assertTrue(paths.any { it.endsWith("drawable/lutter_badge_background.xml") })
        assertTrue(paths.any { it.endsWith("drawable/lutter_image_placeholder.xml") })
        val icon = androidFile(result, "drawable/ic_home.xml")
        assertTrue(icon.contains("<vector"))
        assertTrue(result.losses.any { it.contains("placeholder") })
    }

    /** Broken input produces diagnostics and declared losses, not crashes. */
    @Test
    fun brokenDocumentDiagnostics() {
        val result = AndroidXmlBackend().generate(brokenDocument())
        val codes = result.diagnostics.map { it.code }
        assertTrue("android.duplicateNodeId" in codes)
        assertTrue("android.unknownKind" in codes)
        assertTrue("android.invalidRange" in codes)
        assertTrue("android.unknownComponent" in codes)
        assertTrue("android.duplicateScreen" in codes)
        assertTrue("android.duplicateRoute" in codes)
        assertTrue("android.unknownRoute" in codes)
        assertTrue(result.losses.any { it.contains("Remote image") })
        assertTrue(result.losses.any { it.contains("rocketShip") })
        assertTrue(result.files.isNotEmpty())
    }

    /** Empty documents still generate values and hosts. */
    @Test
    fun emptyDocumentGenerates() {
        val result = AndroidXmlBackend().generate(emptyDocument())
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.any { it.code == "android.noScreens" })
        assertTrue(result.files.any { it.path.endsWith("values/strings.xml") })
    }

    /** Layouts only mode skips hosts, binding and state on request. */
    @Test
    fun layoutsOnlyMode() {
        val options =
            AndroidXmlBackendOptions(
                hostType = AndroidHostType.LAYOUTS_ONLY,
                generateBinding = false,
                generateState = false,
                generateNavigation = false,
                generateReadme = false,
            )
        val result = AndroidXmlBackend(options).generate(helloDocument())
        val paths = result.files.map { it.path }
        assertTrue(paths.none { it.endsWith("MainActivity.kt") })
        assertTrue(paths.none { it.contains("Binding.kt") })
        assertTrue(paths.none { it.contains("nav_graph") })
        assertTrue(paths.any { it.endsWith("layout/screen_home.xml") })
        assertTrue(result.losses.any { it.contains("Layouts only") })
    }

    /** Activity per screen mode generates activities instead of fragments. */
    @Test
    fun activityPerScreenMode() {
        val options =
            AndroidXmlBackendOptions(
                hostType = AndroidHostType.ACTIVITY_PER_SCREEN,
            )
        val result = AndroidXmlBackend(options).generate(dashboardDocument())
        val paths = result.files.map { it.path }
        assertTrue(paths.any { it.endsWith("ui/DashboardActivity.kt") })
        assertTrue(paths.any { it.endsWith("ui/SearchActivity.kt") })
        assertTrue(paths.none { it.endsWith("MainActivity.kt") })
        val activity = androidFile(result, "DashboardActivity.kt")
        assertTrue(activity.contains("AppCompatActivity"))
        assertTrue(activity.contains("DashboardBinding.inflate"))
    }

    /** XML escaping handles markup characters in text and attributes. */
    @Test
    fun xmlEscaping() {
        val document =
            singleNodeDocument(
                mtNode(
                    "n",
                    "Text",
                    mtText("text", "Fish & Chips <tag> \"quoted\""),
                    mtText("contentDescription", "A & B"),
                ),
            )
        val result = AndroidXmlBackend().generate(document)
        val strings = androidFile(result, "strings.xml")
        assertTrue(strings.contains("Fish &amp; Chips &lt;tag&gt;"))
        val layout = androidFile(result, "screen_single.xml")
        assertFalse(layout.contains("Fish & Chips"))
    }

    /** View identifiers are unique inside one layout. */
    @Test
    fun uniqueViewIds() {
        val result = AndroidXmlBackend().generate(brokenDocument())
        val layout = androidFile(result, "screen_broken.xml")
        val ids =
            Regex("android:id=\"@\\+id/([^\"]+)\"")
                .findAll(layout)
                .map { it.groupValues[1] }
                .toList()
        assertEquals(ids.size, ids.toSet().size)
    }

    /** Gap and arrangement losses are declared for stacks. */
    @Test
    fun declaredLosses() {
        val document =
            singleNodeDocument(
                mtNode(
                    "n",
                    "Row",
                    mtNumber("gap", 12.0),
                    mtText("arrangement", "spaceBetween"),
                    children =
                        listOf(
                            mtNode("a", "Text", mtText("text", "A")),
                            mtNode("b", "Text", mtText("text", "B")),
                        ),
                ),
            )
        val result = AndroidXmlBackend().generate(document)
        assertTrue(result.losses.any { it.contains("Gap") })
        assertTrue(result.losses.any { it.contains("spacer") })
        val layout = androidFile(result, "screen_single.xml")
        assertTrue(layout.contains("<Space"))
        assertTrue(layout.contains("android:layout_weight=\"1\""))
    }

    /** Custom package changes Kotlin packages and imports. */
    @Test
    fun customPackage() {
        val options = AndroidXmlBackendOptions(packageName = "com.example.app")
        val result = AndroidXmlBackend(options).generate(helloDocument())
        val binding = androidFile(result, "HomeBinding.kt")
        assertTrue(binding.contains("package com.example.app.binding"))
        assertTrue(binding.contains("import com.example.app.R"))
        assertTrue(result.files.any { it.path.contains("com/example/app") })
    }

    /** Component layout is generated once and included by instances. */
    @Test
    fun componentInclude() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val component = androidFile(result, "component_stat_card.xml")
        assertTrue(component.contains("MaterialCardView"))
        val layout = androidFile(result, "screen_dashboard.xml")
        assertTrue(layout.contains("<include"))
        assertTrue(layout.contains("layout=\"@layout/component_stat_card\""))
        assertTrue(result.losses.any { it.contains("StatCard") && it.contains("parameters") })
    }

    /** Readme lists files, screens, losses and diagnostics. */
    @Test
    fun readmeContent() {
        val result = AndroidXmlBackend().generate(dashboardDocument())
        val readme = androidFile(result, "README.md")
        assertTrue(readme.contains("Generated Android Views code"))
        assertTrue(readme.contains("Dashboard layout screen_dashboard"))
        assertTrue(readme.contains("Declared losses"))
        assertTrue(readme.contains("Material Components"))
    }
}
