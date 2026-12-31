/**
 * Infrastructure tests for the deepening Android XML emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Core XML emission tests. */
class DeepXmlCoreTest {
    /** Attribute values escape markup characters. */
    @Test
    fun escapeAttribute() {
        assertEquals("a &amp; &lt;b&gt; &quot;c&quot;", deepXmlEscapeAttribute("a & <b> \"c\""))
        assertEquals("a & <b>", deepXmlUnescape("a &amp; &lt;b&gt;"))
    }

    /** Dimensions and percents format without trailing zeros. */
    @Test
    fun dimensionFormats() {
        assertEquals("16dp", deepXmlDp(16f))
        assertEquals("1.5dp", deepXmlDp(1.5f))
        assertEquals("14sp", deepXmlSp(14f))
        assertEquals("50%", deepXmlPercent(0.5f))
    }

    /** Hex colors normalize to ARGB uppercase. */
    @Test
    fun colorNormalization() {
        assertEquals("#FFFF0000", deepXmlNormalizeColor("#f00"))
        assertEquals("#FF112233", deepXmlNormalizeColor("#112233"))
        assertTrue(deepXmlIsHexColor("#11223344"))
        assertFalse(deepXmlIsHexColor("red"))
    }

    /** Attributes sort into canonical layout order. */
    @Test
    fun sortAttrs() {
        val sorted =
            deepXmlSortAttrs(
                listOf(
                    "android:text" to "Hi",
                    "android:layout_height" to "wrap_content",
                    "android:id" to "@+id/title",
                    "android:layout_width" to "match_parent",
                ),
            )
        assertEquals(
            listOf("android:id", "android:layout_width", "android:layout_height", "android:text"),
            sorted.map { it.first },
        )
    }

    /** Elements format with one attribute per line and self close when empty. */
    @Test
    fun formatElement() {
        val code =
            deepXmlFormatElement(
                "TextView",
                listOf(
                    "android:layout_width" to "wrap_content",
                    "android:layout_height" to "wrap_content",
                    "android:text" to "Hi",
                ),
            )
        assertTrue(code.startsWith("<TextView\n"))
        assertTrue(code.endsWith(" />"))
        val parent = deepXmlFormatElement("LinearLayout", emptyList(), code)
        assertTrue(parent.contains("</LinearLayout>"))
    }

    /** Common attributes omit defaults and keep identity first. */
    @Test
    fun commonAttrs() {
        val attrs =
            deepXmlCommonAttrs(
                id = "title",
                layoutWidth = "match_parent",
                layoutHeight = "wrap_content",
                layoutMarginDp = 0f,
                visibility = "visible",
                contentDescription = "",
                background = "",
                alpha = 1f,
                enabled = true,
            )
        assertEquals("@+id/title", attrs.first().second)
        assertEquals(3, attrs.size)
    }

    /** Common validation rejects bad sizes, visibility and alpha. */
    @Test
    fun validateCommon() {
        val diagnostics = deepXmlValidateCommon("TextView", "wide", "wrap_content", "hidden", 2f)
        assertEquals(3, diagnostics.size)
        assertTrue(deepXmlValidateCommon("TextView", "16dp", "wrap_content", "gone", 0.5f).isEmpty())
    }
}

/** Name sanitization tests. */
class DeepXmlNamesTest {
    /** Resource names fold to lowercase snake case. */
    @Test
    fun resourceNames() {
        assertEquals("button_save", deepXmlSanitizeResourceName("Button Save"))
        assertEquals("res_2fa", deepXmlSanitizeResourceName("2fa"))
        assertTrue(deepXmlIsValidResourceName("button_save"))
        assertFalse(deepXmlIsValidResourceName("ButtonSave"))
    }

    /** File names gain conventional prefixes once. */
    @Test
    fun fileNames() {
        assertEquals("activity_home.xml", deepXmlLayoutFileName("home"))
        assertEquals("activity_home.xml", deepXmlLayoutFileName("activity_home"))
        assertEquals("ic_arrow_back.xml", deepXmlDrawableFileName("arrow back"))
        assertEquals("button_save", deepXmlViewIdName("button", "save"))
    }

    /** Binding names avoid Java and Kotlin keywords. */
    @Test
    fun bindingNames() {
        assertEquals("buttonSave", deepXmlBindingFieldName("button_save"))
        assertEquals("class_", deepXmlBindingFieldName("class"))
        assertEquals("ActivityHomeBinding", deepXmlBindingClassName("activity_home.xml"))
    }

    /** Style names sanitize to dotted Pascal case. */
    @Test
    fun styleNames() {
        assertEquals("Widget.App.Button", deepXmlSanitizeStyleName("widget.app.button"))
        assertEquals("TextAppearance.Material3.TitleLarge", deepXmlTextAppearanceName("titleLarge"))
        assertEquals(
            "ShapeAppearanceOverlay.Material3.Corner.Rounded.Medium",
            deepXmlShapeAppearanceName("rounded", "medium"),
        )
    }

    /** Duplicate resource names gain numeric suffixes. */
    @Test
    fun dedupeNames() {
        assertEquals(
            listOf("item", "item_2", "other"),
            deepXmlDedupeNames(listOf("item", "item", "other")),
        )
    }
}

/** Formatter and parser tests. */
class DeepXmlFormatterTest {
    /** Documents parse into element trees with attributes and children. */
    @Test
    fun parseDocument() {
        val root =
            deepXmlParse(
                "<LinearLayout android:orientation=\"vertical\">" +
                    "<TextView android:id=\"@+id/title\" android:text=\"Hi\" /></LinearLayout>",
            )
        assertEquals("LinearLayout", root?.tag)
        assertEquals(1, root?.children?.size)
        assertEquals("Hi", root?.children?.first()?.attr("android:text"))
        assertEquals(
            listOf("title"),
            deepXmlCollectIds(
                "<LinearLayout><TextView android:id=\"@+id/title\" /></LinearLayout>",
            ),
        )
    }

    /** Formatting canonicalizes attribute order and indentation. */
    @Test
    fun formatDocument() {
        val formatted =
            deepXmlFormatDocument(
                "<TextView android:text=\"Hi\" android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" />",
            )
        assertTrue(formatted.startsWith("<?xml version=\"1.0\" encoding=\"utf-8\"?>"))
        assertTrue(
            formatted.indexOf("layout_width") < formatted.indexOf("android:text"),
        )
    }

    /** Duplicate ids are reported. */
    @Test
    fun duplicateIds() {
        val diagnostics =
            deepXmlValidateDuplicateIds(
                "<LinearLayout><TextView android:id=\"@+id/a\" />" +
                    "<TextView android:id=\"@+id/a\" /></LinearLayout>",
            )
        assertEquals(1, diagnostics.size)
        assertEquals("layout.id.duplicate", diagnostics.first().code)
    }

    /** Element helpers find descendants and count nodes. */
    @Test
    fun elementHelpers() {
        val root =
            deepXmlParse(
                "<LinearLayout><TextView /><TextView /></LinearLayout>",
            )
        assertEquals(2, root?.findAll("TextView")?.size)
        assertEquals(3, root?.countElements())
    }
}

/** Resource, style and drawable emission tests. */
class DeepXmlResourcesStylesTest {
    /** Resource references parse and validate. */
    @Test
    fun resourceRefs() {
        assertEquals("string", deepXmlParseResourceRef("@string/app_name")?.type)
        assertEquals(true, deepXmlParseResourceRef("?attr/colorPrimary")?.themeAttribute)
        assertTrue(deepXmlValidateResourceRefs(listOf("@bogus/thing")).isNotEmpty())
        assertEquals("?attr/colorPrimary", deepXmlResolveColorValue("colorPrimary"))
    }

    /** Values documents emit sorted entries. */
    @Test
    fun valuesDocuments() {
        val strings = deepXmlEmitStrings(mapOf("zebra" to "Z", "apple" to "A"))
        assertTrue(strings.code.indexOf("apple") < strings.code.indexOf("zebra"))
        val colors = deepXmlEmitColors(mapOf("primary" to "#6750a4"))
        assertTrue(colors.code.contains("#FF6750A4"))
        val dimens = deepXmlEmitDimens(mapOf("padding" to 16f))
        assertTrue(dimens.code.contains("16dp"))
        val plurals = deepXmlEmitPlurals("items", mapOf("one" to "1 item"))
        assertTrue(plurals.diagnostics.any { it.code == "resource.plurals.missingOther" })
    }

    /** Styles emit parents before children and resolve inherited items. */
    @Test
    fun stylesOrderAndResolve() {
        val parent = DeepXmlStyle("Widget.App", items = mapOf("android:textColor" to "#FF000000"))
        val child =
            DeepXmlStyle(
                "Widget.App.Button",
                parent = "Widget.App",
                items = mapOf("cornerRadius" to "8dp"),
            )
        val ordered = deepXmlOrderStyles(listOf(child, parent))
        assertEquals("Widget.App", ordered.first().name)
        val resolved = deepXmlResolveStyleItems(child, listOf(parent, child))
        assertEquals("#FF000000", resolved["android:textColor"])
        assertEquals("8dp", resolved["cornerRadius"])
    }

    /** Shape and selector drawables emit their children. */
    @Test
    fun drawablesEmit() {
        val shape =
            deepXmlEmitShapeDrawable(
                fillColor = "#FFFFFF",
                strokeWidthDp = 1f,
                strokeColor = "#000000",
                cornerRadiusDp = 12f,
            )
        assertTrue(shape.code.contains("<corners"))
        assertTrue(shape.code.contains("android:radius=\"12dp\""))
        val selector =
            deepXmlEmitSelectorDrawable(
                listOf(DeepXmlSelectorItem("@drawable/button_bg")),
            )
        assertTrue(selector.diagnostics.isEmpty())
        val noDefault =
            deepXmlEmitSelectorDrawable(
                listOf(DeepXmlSelectorItem("@drawable/a", mapOf("pressed" to true))),
            )
        assertTrue(noDefault.diagnostics.isNotEmpty())
    }
}

/** Data binding, constraint, theme, accessibility and menu tests. */
class DeepXmlBindingThemeTest {
    /** Binding expressions cover one way, two way and derived forms. */
    @Test
    fun bindingExpressions() {
        assertEquals("@{viewModel.title}", deepXmlPropertyBinding("viewModel", "title"))
        assertEquals("@={viewModel.checked}", deepXmlPropertyBinding("viewModel", "checked", twoWay = true))
        assertTrue(deepXmlVisibilityBinding("viewModel", "loading").contains("View.GONE"))
        assertTrue(deepXmlIsTwoWayBindingExpression("@={viewModel.checked}"))
        assertEquals("viewModel.checked", deepXmlBindingInnerExpression("@={viewModel.checked}"))
    }

    /** Binding layouts declare sorted variables. */
    @Test
    fun bindingLayout() {
        val layout =
            deepXmlEmitBindingLayout(
                "<TextView android:text=\"@{viewModel.title}\" />",
                listOf(DeepXmlBindingVariable("viewModel", "com.example.HomeViewModel")),
            )
        assertTrue(layout.code.contains("<layout"))
        assertTrue(layout.code.contains("name=\"viewModel\""))
        assertTrue(
            deepXmlValidateBindingVariables(layout.code, listOf("viewModel")).isEmpty(),
        )
        assertTrue(
            deepXmlValidateBindingVariables(layout.code, emptyList()).isNotEmpty(),
        )
    }

    /** Constraint builder renders canonical attributes and validates axes. */
    @Test
    fun constraintBuilder() {
        val builder =
            DeepXmlConstraintBuilder()
                .startToStartOf()
                .endToEndOf()
                .topToBottomOf("toolbar")
                .horizontalBias(0.25f)
        val attrs = builder.build().toMap()
        assertEquals("parent", attrs["app:layout_constraintStart_toStartOf"])
        assertEquals("@id/toolbar", attrs["app:layout_constraintTop_toBottomOf"])
        assertTrue(builder.isFullyConstrained())
        assertTrue(DeepXmlConstraintBuilder().validate("title").size == 2)
    }

    /** Guidelines, barriers, groups and flows emit helper elements. */
    @Test
    fun constraintHelpers() {
        assertTrue(deepXmlEmitGuideline("guide", vertical = true, percent = 0.5f).contains("Guideline"))
        val barrier = deepXmlEmitBarrier("barrier", "bottom", listOf("title", "subtitle"))
        assertTrue(barrier.code.contains("title,subtitle"))
        assertTrue(deepXmlEmitGroup("group", listOf("a", "b"), "gone").contains("Group"))
        assertTrue(deepXmlEmitFlow("flow", listOf("chip_a")).contains("Flow"))
    }

    /** Material themes map roles to attributes and report unknown roles. */
    @Test
    fun materialTheme() {
        val theme =
            deepXmlEmitMaterialTheme(
                "Theme.App",
                dark = false,
                mapOf("primary" to "#6750A4", "bogus" to "#000000"),
            )
        assertTrue(theme.code.contains("name=\"colorPrimary\""))
        assertTrue(theme.code.contains("Theme.Material3.Light.NoActionBar"))
        assertTrue(theme.diagnostics.any { it.code == "theme.unknownColorRole" })
        assertEquals("?attr/colorPrimary", deepXmlThemeColorReference("primary"))
        assertEquals("Widget.Material3.Button", deepXmlWidgetStyleParent("MaterialButton"))
    }

    /** Accessibility specs emit attributes and validate modes. */
    @Test
    fun accessibilitySpec() {
        val spec =
            DeepXmlAccessibilitySpec(
                contentDescription = "Save",
                focusable = true,
                heading = true,
                liveRegion = "polite",
            )
        val attrs = spec.emitAttrs().toMap()
        assertEquals("Save", attrs["android:contentDescription"])
        assertEquals("true", attrs["android:accessibilityHeading"])
        assertTrue(spec.validate("Button").isEmpty())
        val bad = DeepXmlAccessibilitySpec(liveRegion = "loud")
        assertTrue(bad.validate("TextView").isNotEmpty())
    }

    /** Layout accessibility checks find unlabeled images and small targets. */
    @Test
    fun accessibilityLayoutChecks() {
        val unlabeled =
            deepXmlValidateImageDescriptions(
                "<LinearLayout><ImageView android:src=\"@drawable/logo\" /></LinearLayout>",
            )
        assertEquals(1, unlabeled.size)
        val small =
            deepXmlValidateTouchTargets(
                "<Button android:layout_width=\"32dp\" android:layout_height=\"32dp\" />",
            )
        assertEquals(1, small.size)
    }

    /** Menus, navigation graphs and preferences emit documents. */
    @Test
    fun menusAndNavigation() {
        val menu =
            deepXmlEmitMenu(
                listOf(
                    DeepXmlMenuItem("menu_search", "Search", icon = "@drawable/ic_search", showAsAction = "ifRoom"),
                    DeepXmlMenuItem("menu_settings", "Settings"),
                ),
            )
        assertTrue(menu.code.contains("app:showAsAction=\"ifRoom\""))
        assertTrue(menu.diagnostics.isEmpty())
        val graph =
            deepXmlEmitNavigationGraph(
                "nav_graph",
                listOf(
                    DeepXmlDestination("home", "Home", "com.example.HomeFragment", start = true),
                    DeepXmlDestination("detail", "Detail", "com.example.DetailFragment"),
                ),
                listOf(DeepXmlNavAction("action_home_detail", "home", "detail")),
            )
        assertTrue(graph.code.contains("app:startDestination=\"@id/home\""))
        assertTrue(graph.diagnostics.isEmpty())
        val preferences =
            deepXmlEmitPreferenceScreen(
                listOf(DeepXmlPreference("dark_mode", "Dark mode", kind = "switch", defaultValue = "false")),
            )
        assertTrue(preferences.code.contains("SwitchPreferenceCompat"))
    }

    /** Golden comparison ignores attribute order but catches changes. */
    @Test
    fun goldenCompare() {
        val expected = "<TextView android:text=\"Hi\" android:layout_width=\"wrap_content\" />"
        val reordered = "<TextView android:layout_width=\"wrap_content\" android:text=\"Hi\" />"
        assertTrue(deepXmlCompareGolden(expected, reordered).matches)
        val changed = deepXmlCompareGolden(expected, "<TextView android:text=\"Bye\" />")
        assertFalse(changed.matches)
        assertTrue(changed.diff.contains("Bye"))
    }

    /** The catalog covers every widget with lookup and search. */
    @Test
    fun catalogCovers() {
        assertTrue(deepXmlCatalog.size >= 70)
        assertEquals("MaterialButton", deepXmlCatalogEntry("materialbutton")?.name)
        assertTrue(deepXmlMaterialWidgets().any { it.name == "Chip" })
        assertTrue(deepXmlCatalogSearch("android:text").any { it.name == "TextView" })
        assertTrue(deepXmlCatalogByCategory().containsKey("Layouts"))
    }
}
