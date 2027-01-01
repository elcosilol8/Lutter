package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Golden document tests for semantic markup and generated CSS. */
class HcGoldenTest {
    private fun node(
        kind: String,
        vararg props: Pair<String, MtValue>,
    ): MtNode = MtNode(MtId(kind.lowercase() + "-golden"), kind, props.map { MtProp(it.first, it.second) })

    @Test
    fun textTitleBecomesHeading() {
        val markup =
            HcBackendDeep.renderNode(
                node("Text", "text" to MtValue.Text("Hello"), "style" to MtValue.Text("title")),
            )
        assertContains(markup, "<h1")
        assertContains(markup, "Hello")
        assertContains(markup, "lt-text")
    }

    @Test
    fun buttonWithRouteBecomesAnchor() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Button",
                    "text" to MtValue.Text("Open"),
                    "route" to MtValue.Text("settings"),
                ),
            )
        assertContains(markup, "<a")
        assertContains(markup, "href=\"settings.html\"")
    }

    @Test
    fun buttonWithoutRouteStaysButton() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Button",
                    "text" to MtValue.Text("Save"),
                    "onClick" to MtValue.Text("save"),
                ),
            )
        assertContains(markup, "<button")
        assertContains(markup, "data-action=\"save\"")
    }

    @Test
    fun disabledButtonCarriesDisabledAttr() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Button",
                    "text" to MtValue.Text("Save"),
                    "enabled" to MtValue.Bool(false),
                ),
            )
        assertContains(markup, "disabled")
        assertContains(markup, "is-disabled")
    }

    @Test
    fun textFieldHasLabelAndAutocomplete() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "TextField",
                    "label" to MtValue.Text("Email"),
                    "inputType" to MtValue.Text("email"),
                    "placeholder" to MtValue.Text("you@example.com"),
                ),
            )
        assertContains(markup, "<label")
        assertContains(markup, "type=\"email\"")
        assertContains(markup, "autocomplete=\"email\"")
        assertContains(markup, "for=")
    }

    @Test
    fun textFieldErrorIsDescribedBy() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "TextField",
                    "label" to MtValue.Text("Name"),
                    "errorText" to MtValue.Text("Required"),
                ),
            )
        assertContains(markup, "aria-describedby")
        assertContains(markup, "aria-invalid=\"true\"")
        assertContains(markup, "role=\"alert\"")
    }

    @Test
    fun switchRendersRoleSwitch() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Switch",
                    "label" to MtValue.Text("Wifi"),
                    "checked" to MtValue.Bool(true),
                ),
            )
        assertContains(markup, "role=\"switch\"")
        assertContains(markup, "checked")
        assertContains(markup, "aria-checked=\"true\"")
    }

    @Test
    fun sliderRendersRangeWithOutput() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Slider",
                    "label" to MtValue.Text("Volume"),
                    "value" to MtValue.Number(40.0),
                    "min" to MtValue.Number(0.0),
                    "max" to MtValue.Number(100.0),
                    "showValue" to MtValue.Bool(true),
                ),
            )
        assertContains(markup, "type=\"range\"")
        assertContains(markup, "<output")
        assertContains(markup, "aria-valuenow=\"40\"")
    }

    @Test
    fun imageIsLazyWithAlt() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Image",
                    "src" to MtValue.Text("photo.png"),
                    "alt" to MtValue.Text("A photo"),
                ),
            )
        assertContains(markup, "<img")
        assertContains(markup, "alt=\"A photo\"")
        assertContains(markup, "loading=\"lazy\"")
    }

    @Test
    fun unsafeImageUrlIsDropped() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Image",
                    "src" to MtValue.Text("javascript:alert(1)"),
                    "alt" to MtValue.Text("x"),
                ),
            )
        assertFalse(markup.contains("javascript:"))
    }

    @Test
    fun listRendersItems() {
        val list =
            MtNode(
                MtId("list"),
                "List",
                emptyList(),
                listOf(
                    node("ListItem", "text" to MtValue.Text("One")),
                    node("ListItem", "text" to MtValue.Text("Two")),
                ),
            )
        val markup = HcBackendDeep.renderNode(list)
        assertContains(markup, "<ul")
        assertContains(markup, "<li")
        assertContains(markup, "One")
        assertContains(markup, "Two")
    }

    @Test
    fun tabsRenderTablistAndPanels() {
        val tabs =
            MtNode(
                MtId("tabs"),
                "Tabs",
                listOf(MtProp("selectedIndex", MtValue.Number(1.0))),
                listOf(
                    MtNode(
                        MtId("tab-a"),
                        "Column",
                        listOf(MtProp("label", MtValue.Text("First"))),
                        listOf(node("Text", "text" to MtValue.Text("A"))),
                    ),
                    MtNode(
                        MtId("tab-b"),
                        "Column",
                        listOf(MtProp("label", MtValue.Text("Second"))),
                        listOf(node("Text", "text" to MtValue.Text("B"))),
                    ),
                ),
            )
        val markup = HcBackendDeep.renderNode(tabs)
        assertContains(markup, "role=\"tablist\"")
        assertContains(markup, "role=\"tabpanel\"")
        assertContains(markup, "aria-selected=\"true\"")
        assertContains(markup, "hidden")
    }

    @Test
    fun dialogRendersTriggerAndDialog() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Dialog",
                    "title" to MtValue.Text("Confirm"),
                    "text" to MtValue.Text("Sure?"),
                    "triggerLabel" to MtValue.Text("Open"),
                    "confirmLabel" to MtValue.Text("Yes"),
                    "dismissLabel" to MtValue.Text("No"),
                ),
            )
        assertContains(markup, "<dialog")
        assertContains(markup, "data-dialog-trigger")
        assertContains(markup, "Confirm")
    }

    @Test
    fun conditionalCarriesDataIf() {
        val conditional =
            MtNode(
                MtId("cond"),
                "Conditional",
                listOf(MtProp("condition", MtValue.Text("user.isAdmin"))),
                listOf(node("Text", "text" to MtValue.Text("Admin"))),
            )
        val markup = HcBackendDeep.renderNode(conditional)
        assertContains(markup, "data-if")
        assertContains(markup, "state?.user?.isAdmin")
    }

    @Test
    fun repeatCarriesDataForAndTemplate() {
        val repeat =
            MtNode(
                MtId("rep"),
                "Repeat",
                listOf(
                    MtProp("items", MtValue.Text("users")),
                    MtProp("itemName", MtValue.Text("user")),
                ),
                listOf(node("Text", "text" to MtValue.Text("Row"))),
            )
        val markup = HcBackendDeep.renderNode(repeat)
        assertContains(markup, "data-for")
        assertContains(markup, "<template")
    }

    @Test
    fun avatarInitialsFallback() {
        val markup =
            HcBackendDeep.renderNode(
                node("Avatar", "label" to MtValue.Text("Ada Lovelace")),
            )
        assertContains(markup, "AL")
        assertContains(markup, "aria-label=\"Ada Lovelace\"")
    }

    @Test
    fun badgeOverflowCap() {
        val markup =
            HcBackendDeep.renderNode(
                node(
                    "Badge",
                    "value" to MtValue.Number(150.0),
                    "maxCount" to MtValue.Number(99.0),
                ),
            )
        assertContains(markup, "99+")
    }

    @Test
    fun metaSocialAndJsonLd() {
        val doc =
            MtDocument(
                MtId("doc"),
                "Demo",
                screens = listOf(MtScreen(MtId("home"), "Home", node("Column"), "home")),
                theme = MtTheme("brand"),
            )
        val social = HcMeta.socialMeta(doc, doc.screens.first())
        assertContains(social, "og:title")
        assertContains(social, "twitter:card")
        val jsonLd = HcMeta.jsonLd(doc)
        assertContains(jsonLd, "application/ld+json")
        assertContains(jsonLd, "WebSite")
        assertContains(HcMeta.favicon(doc), "rel=\"icon\"")
    }

    @Test
    fun tableMarkupFromColumns() {
        val table =
            MtNode(
                MtId("table"),
                "List",
                listOf(
                    MtProp(
                        "columns",
                        MtValue.ListValue(
                            listOf(MtValue.Text("Name"), MtValue.Text("Value")),
                        ),
                    ),
                    MtProp("caption", MtValue.Text("Results")),
                ),
                listOf(
                    node(
                        "ListItem",
                        "text" to MtValue.Text("Alpha"),
                        "trailingText" to MtValue.Text("42"),
                    ),
                ),
            )
        assertTrue(HcTables.isTable(table))
        val markup = HcTables.tableMarkup(table, HcContext(), 0)
        assertContains(markup, "<table")
        assertContains(markup, "<caption>Results</caption>")
        assertContains(markup, "scope=\"col\"")
        assertContains(markup, "Alpha")
        assertContains(HcTables.tableCss(HcOptions()), "border-collapse")
    }

    @Test
    fun selectAndRadioMarkup() {
        val field =
            MtNode(
                MtId("choice"),
                "TextField",
                listOf(
                    MtProp("label", MtValue.Text("Color")),
                    MtProp(
                        "options",
                        MtValue.ListValue(listOf(MtValue.Text("Red"), MtValue.Text("Blue"))),
                    ),
                    MtProp("value", MtValue.Text("Blue")),
                ),
            )
        val select = HcForms.selectMarkup(field, HcContext(), 0)
        assertContains(select, "<select")
        assertContains(select, "selected")
        val radio = HcForms.radioGroupMarkup(field, HcContext(), 0)
        assertContains(radio, "<fieldset>")
        assertContains(radio, "type=\"radio\"")
        assertContains(radio, "checked")
    }

    @Test
    fun documentFilesAreDeterministic() {
        val doc =
            MtDocument(
                MtId("doc"),
                "Demo",
                screens = listOf(MtScreen(MtId("home"), "Home", node("Column"), "home")),
            )
        val first = HcBackendDeep.generate(doc)
        val second = HcBackendDeep.generate(doc)
        assertEquals(first.files.keys, second.files.keys)
        assertEquals(first.files["styles.css"], second.files["styles.css"])
        assertEquals(first.files["theme.css"], second.files["theme.css"])
    }
}
