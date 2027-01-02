package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Accessibility semantics and form control generation. */
class HtmlA11yFormTest {
    private fun page(root: MtNode): String {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Form",
                screens = listOf(MtScreen(MtId("home"), "Home", root, route = "home")),
            )
        return HtmlCssBackend()
            .generate(document)
            .files
            .first { it.path == "home.html" }
            .content
    }

    private fun field(vararg props: MtProp): MtNode = MtNode(MtId("field"), "TextField", props.toList())

    /** Text fields get a programmatic label linked by for and id. */
    @Test
    fun textFieldLabelWiring() {
        val html =
            page(
                field(
                    MtProp("label", MtValue.Text("Email")),
                    MtProp("placeholder", MtValue.Text("you@example.com")),
                    MtProp("inputType", MtValue.Text("email")),
                    MtProp("required", MtValue.Bool(true)),
                ),
            )
        assertContains(html, "<label class=\"mt-field__label\" for=\"field-input\">")
        assertContains(html, "id=\"field-input\"")
        assertContains(html, "type=\"email\"")
        assertContains(html, "autocomplete=\"email\"")
        assertContains(html, "required")
        assertContains(html, "placeholder=\"you@example.com\"")
    }

    /** Hint and error text wire through aria-describedby. */
    @Test
    fun hintAndErrorWiring() {
        val html =
            page(
                field(
                    MtProp("label", MtValue.Text("Password")),
                    MtProp("inputType", MtValue.Text("password")),
                    MtProp("hint", MtValue.Text("At least 8 characters")),
                    MtProp("error", MtValue.Text("Too short")),
                ),
            )
        assertContains(html, "aria-describedby=\"field-input-hint field-input-error\"")
        assertContains(html, "aria-invalid=\"true\"")
        assertContains(html, "role=\"alert\"")
        assertContains(html, "Too short")
        assertContains(html, "autocomplete=\"current-password\"")
    }

    /** Multiline fields become textareas with rows. */
    @Test
    fun multilineTextarea() {
        val html =
            page(
                field(
                    MtProp("label", MtValue.Text("Notes")),
                    MtProp("multiline", MtValue.Bool(true)),
                    MtProp("value", MtValue.Text("First line")),
                ),
            )
        assertContains(html, "<textarea")
        assertContains(html, "rows=\"4\"")
        assertContains(html, "First line</textarea>")
    }

    /** Validation attributes pass through from props. */
    @Test
    fun validationAttributes() {
        val html =
            page(
                field(
                    MtProp("label", MtValue.Text("Age")),
                    MtProp("inputType", MtValue.Text("number")),
                    MtProp("min", MtValue.Number(0.0)),
                    MtProp("max", MtValue.Number(120.0)),
                    MtProp("minLength", MtValue.Number(1.0)),
                    MtProp("maxLength", MtValue.Number(3.0)),
                ),
            )
        assertContains(html, "min=\"0\"")
        assertContains(html, "max=\"120\"")
        assertContains(html, "minlength=\"1\"")
        assertContains(html, "maxlength=\"3\"")
        assertContains(html, "inputmode=\"decimal\"")
    }

    /** Switch exposes role switch and checked state. */
    @Test
    fun switchSemantics() {
        val node =
            MtNode(
                MtId("sw"),
                "Switch",
                listOf(
                    MtProp("label", MtValue.Text("Wi-Fi")),
                    MtProp("checked", MtValue.Bool(true)),
                ),
            )
        val html = page(node)
        assertContains(html, "role=\"switch\"")
        assertContains(html, "aria-checked=\"true\"")
        assertContains(html, "checked")
        assertContains(html, "mt-switch__track")
    }

    /** Checkbox supports indeterminate state. */
    @Test
    fun checkboxIndeterminate() {
        val node =
            MtNode(
                MtId("cb"),
                "Checkbox",
                listOf(
                    MtProp("label", MtValue.Text("Select all")),
                    MtProp("indeterminate", MtValue.Bool(true)),
                ),
            )
        val html = page(node)
        assertContains(html, "data-indeterminate=\"true\"")
        assertContains(html, "aria-checked=\"mixed\"")
    }

    /** Slider clamps value and emits fill and output. */
    @Test
    fun sliderClampsAndFills() {
        val node =
            MtNode(
                MtId("sl"),
                "Slider",
                listOf(
                    MtProp("label", MtValue.Text("Volume")),
                    MtProp("value", MtValue.Number(150.0)),
                    MtProp("min", MtValue.Number(0.0)),
                    MtProp("max", MtValue.Number(100.0)),
                ),
            )
        val html = page(node)
        assertContains(html, "value=\"100\"")
        assertContains(html, "--mt-slider-fill: 100%")
        assertContains(html, "<output")
    }

    /** Tabs wire tablist, tabs and panels with roving tabindex. */
    @Test
    fun tabsSemantics() {
        val html = HtmlKindFixtures.page("Tabs")
        assertContains(html, "role=\"tablist\"")
        assertContains(html, "role=\"tab\"")
        assertContains(html, "aria-selected=\"true\"")
        assertContains(html, "aria-selected=\"false\"")
        assertContains(html, "role=\"tabpanel\"")
        assertContains(html, "tabindex=\"-1\"")
        assertContains(html, "hidden")
    }

    /** Dialog is a native dialog with labelled title and close button. */
    @Test
    fun dialogSemantics() {
        val html = HtmlKindFixtures.page("Dialog")
        assertContains(html, "<dialog")
        assertContains(html, "aria-labelledby=")
        assertContains(html, "data-dialog-open=")
        assertContains(html, "data-dialog-close=")
        assertContains(html, "aria-modal=\"true\"")
    }

    /** Decorative icons and dividers hide from assistive technology. */
    @Test
    fun decorativeHidden() {
        val node =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(MtId("ic"), "Icon", listOf(MtProp("icon", MtValue.Text("star")))),
                        MtNode(MtId("div"), "Divider"),
                        MtNode(MtId("sp"), "Spacer"),
                    ),
            )
        val html = page(node)
        assertContains(html, "aria-hidden=\"true\"")
    }

    /** Labelled icons expose role img and a title. */
    @Test
    fun labelledIcon() {
        val node =
            MtNode(
                MtId("ic"),
                "Icon",
                listOf(
                    MtProp("icon", MtValue.Text("heart")),
                    MtProp("contentDescription", MtValue.Text("Favourite")),
                ),
            )
        val html = page(node)
        assertContains(html, "role=\"img\"")
        assertContains(html, "aria-label=\"Favourite\"")
        assertContains(html, "<title>Favourite</title>")
    }

    /** Images carry alt text and lazy loading; unsafe sources drop. */
    @Test
    fun imageAltAndSafety() {
        val safe =
            MtNode(
                MtId("img"),
                "Image",
                listOf(
                    MtProp("src", MtValue.Text("images/cat.png")),
                    MtProp("alt", MtValue.Text("A cat")),
                ),
            )
        val html = page(safe)
        assertContains(html, "alt=\"A cat\"")
        assertContains(html, "loading=\"lazy\"")
        val unsafe =
            MtNode(
                MtId("img2"),
                "Image",
                listOf(
                    MtProp("src", MtValue.Text("javascript:alert(1)")),
                    MtProp("alt", MtValue.Text("Evil")),
                ),
            )
        val unsafeHtml = page(unsafe)
        assertFalse(unsafeHtml.contains("javascript:"))
        assertContains(unsafeHtml, "mt-image-placeholder")
    }

    /** Progress exposes ARIA values and percent text. */
    @Test
    fun progressValues() {
        val html = HtmlKindFixtures.page("Progress")
        assertContains(html, "aria-valuemin=\"0\"")
        assertContains(html, "aria-valuemax=\"1\"")
        assertContains(html, "aria-valuenow=\"0.5\"")
        assertContains(html, "aria-valuetext=\"50%\"")
        assertContains(html, "width: 50%")
    }

    /** Disabled controls leave the tab order and report state. */
    @Test
    fun disabledButton() {
        val node =
            MtNode(
                MtId("btn"),
                "Button",
                listOf(
                    MtProp("text", MtValue.Text("Save")),
                    MtProp("enabled", MtValue.Bool(false)),
                    MtProp("onClick", MtValue.Text("save")),
                ),
            )
        val html = page(node)
        assertContains(html, "disabled")
        assertContains(html, "mt-disabled")
    }

    /** Bindings expose data-bind and declare the static loss. */
    @Test
    fun bindingAttributes() {
        val node =
            MtNode(
                MtId("name"),
                "Text",
                listOf(MtProp("text", MtValue.Binding("user.name"))),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Bind",
                screens = listOf(MtScreen(MtId("home"), "Home", node, route = "home")),
            )
        val result = HtmlCssBackend().generate(document)
        val html = result.files.first { it.path == "home.html" }.content
        assertContains(html, "data-bind=\"user.name\"")
        assertTrue(HtmlLosses.BINDING_STATIC in result.losses)
    }

    /** Repeat with literal items expands at generation time. */
    @Test
    fun repeatLiteralExpansion() {
        val node =
            MtNode(
                MtId("rep"),
                "Repeat",
                listOf(
                    MtProp(
                        "items",
                        MtValue.ListValue(
                            listOf(MtValue.Text("Apple"), MtValue.Text("Pear")),
                        ),
                    ),
                    MtProp("itemVar", MtValue.Text("item")),
                ),
                listOf(
                    MtNode(
                        MtId("row"),
                        "Text",
                        listOf(MtProp("text", MtValue.Binding("item"))),
                    ),
                ),
            )
        val html = page(node)
        assertContains(html, "Apple")
        assertContains(html, "Pear")
    }

    /** Conditional else branch renders hidden inverse. */
    @Test
    fun conditionalElse() {
        val node =
            MtNode(
                MtId("cond"),
                "Conditional",
                listOf(MtProp("condition", MtValue.Binding("user.isAdmin"))),
                listOf(
                    MtNode(MtId("yes"), "Text", listOf(MtProp("text", MtValue.Text("Admin")))),
                    MtNode(
                        MtId("no"),
                        "Text",
                        listOf(MtProp("text", MtValue.Text("Guest"))),
                        slot = "else",
                    ),
                ),
            )
        val html = page(node)
        assertContains(html, "data-condition=\"user.isAdmin\"")
        assertContains(html, "data-condition-inverse=\"user.isAdmin\"")
        assertContains(html, "Guest")
    }
}
