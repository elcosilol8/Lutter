package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.reactweb.RwAccessibility
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwAttrs
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwCss
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwCssRegistry
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwFormat
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwImports
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwLosses
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwNameRegistry
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwNames
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwTheme
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwTypes
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwValue
import dev.rotalex.lutter.codegen.multitarget.reactweb.avatarInitialsWeb
import dev.rotalex.lutter.codegen.multitarget.reactweb.rwIconGlyph
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for React web naming, values, CSS, semantics and theme.
 */
class ReactWebUnitsTest {
    /** Name conversions including CSS names. */
    @Test
    fun nameConversions() {
        assertEquals("ProfileCard", RwNames.pascal("profile-card"))
        assertEquals("profileCard", RwNames.camel("Profile Card"))
        assertEquals("profile-card", RwNames.kebab("ProfileCard"))
        assertEquals("--on-primary", RwNames.cssVariable("onPrimary"))
        assertEquals("button-save-now", RwNames.cssClass("save-now", "Button"))
        assertEquals("field-email", RwNames.domId("email"))
        assertEquals("field-email-description", RwNames.describedById("email"))
        assertEquals("/profile/:userId", RwNames.routePath("Profile", "profile/:userId"))
        assertEquals("/settings", RwNames.routePath("Settings", ""))
        assertEquals("classValue", RwNames.camel("class"))
        assertEquals("windowValue", RwNames.camel("window"))
    }

    /** Registry suffixes kebab and camel collisions. */
    @Test
    fun nameRegistry() {
        val registry = RwNameRegistry()
        assertEquals("card", registry.claim("card"))
        assertEquals("card2", registry.claim("card"))
        assertEquals("my-card", registry.claim("my-card"))
        assertEquals("my-card-2", registry.claim("my-card"))
    }

    /** Formatting and escaping. */
    @Test
    fun formatting() {
        assertEquals("'it\\'s'", RwFormat.stringLiteral("it's"))
        assertEquals("16px", RwFormat.px(16.0))
        assertEquals("50%", RwFormat.percent(50.0))
        assertEquals("1rem", RwFormat.rem(16.0))
        assertEquals("&lt;b&gt;", RwFormat.escapeJsxText("<b>"))
        assertEquals("42", RwFormat.number(42.0))
    }

    /** Attribute builder behavior. */
    @Test
    fun attrsBuilder() {
        val attrs = RwAttrs()
        attrs.string("aria-label", "Save")
        attrs.bool("disabled", true)
        attrs.expr("onClick", "handleSave")
        attrs.string("aria-label", "Ignored")
        assertEquals(
            " aria-label=\"Save\" disabled onClick={handleSave}",
            attrs.render(),
        )
    }

    /** CSS color and dimension values. */
    @Test
    fun cssValues() {
        assertEquals("#112233", RwValue.colorString(0xFF112233))
        assertEquals("rgb(17 34 51 / 0.502)", RwValue.colorString(0x80112233))
        assertEquals("var(--primary)", RwValue.tokenCss("primary"))
        assertEquals("16px", RwValue.dimensionCss(MtValue.Number(16.0)))
        assertEquals("50%", RwValue.dimensionCss(MtValue.Text("50%")))
        assertEquals("100%", RwValue.dimensionCss(MtValue.Text("fill")))
        assertEquals("auto", RwValue.dimensionCss(MtValue.Text("wrap")))
        assertEquals(
            "'var(--primary)'",
            RwValue.expr(MtValue.TokenRef("primary")),
        )
    }

    /** Binding and condition expressions. */
    @Test
    fun bindingExpressions() {
        assertEquals("props.title", RwValue.bindingExpr("title", setOf("title")))
        assertEquals("item.id", RwValue.bindingExpr("item.id"))
        assertEquals(
            "props.count !== 0",
            RwValue.conditionExpr(MtValue.Text("count != 0"), setOf("count")),
        )
        assertTrue(RwValue.isSimpleBinding("a.b.c"))
        assertFalse(RwValue.isSimpleBinding("a-b"))
    }

    /** Type mapping including DOM events. */
    @Test
    fun typeMapping() {
        assertEquals("string", RwTypes.tsType("String"))
        assertEquals("ReadonlyArray<number>", RwTypes.tsType("List<Int>"))
        assertEquals(
            "MouseEvent<HTMLButtonElement>",
            RwTypes.tsType("ClickEvent"),
        )
        assertEquals(
            "ChangeEvent<HTMLInputElement>",
            RwTypes.tsType("ChangeEvent"),
        )
        assertEquals(listOf("userId"), RwTypes.routeParams("/u/:userId"))
    }

    /** Semantic element and role mapping. */
    @Test
    fun semanticMapping() {
        assertEquals("header", RwAccessibility.elementFor("TopBar"))
        assertEquals("nav", RwAccessibility.elementFor("BottomBar"))
        assertEquals("article", RwAccessibility.elementFor("Card"))
        assertEquals("dialog", RwAccessibility.elementFor("Dialog"))
        assertEquals("hr", RwAccessibility.elementFor("Divider"))
        assertEquals("switch", RwAccessibility.roleFor("Switch"))
        assertEquals("status", RwAccessibility.roleFor("Badge"))
        assertNull(RwAccessibility.roleFor("Button"))
        assertEquals(31, RwLosses.knownKinds.size)
    }

    /** Heading inference from variant and size. */
    @Test
    fun headingInference() {
        val h1 =
            RnRwTestFixtures.node(
                "t1",
                "Text",
                RnRwTestFixtures.text("text", "Title"),
                RnRwTestFixtures.text("variant", "h1"),
            )
        assertEquals("h1", RwAccessibility.headingElement(h1))
        val big =
            RnRwTestFixtures.node(
                "t2",
                "Text",
                RnRwTestFixtures.text("text", "Big"),
                RnRwTestFixtures.num("fontSize", 34.0),
            )
        assertEquals("h2", RwAccessibility.headingElement(big))
        val body = RnRwTestFixtures.everyKindNode("Text")
        assertEquals("p", RwAccessibility.headingElement(body))
    }

    /** Input type, mode and autocomplete inference. */
    @Test
    fun inputInference() {
        val email = RnRwTestFixtures.everyKindNode("TextField")
        assertEquals("email", RwAccessibility.inputTypeFor(email))
        assertEquals("email", RwAccessibility.inputModeFor(email))
        assertEquals("email", RwAccessibility.autoCompleteFor(email))
        val password =
            RnRwTestFixtures.node(
                "pw",
                "TextField",
                RnRwTestFixtures.text("label", "New password"),
                RnRwTestFixtures.text("keyboardType", "password"),
            )
        assertEquals("password", RwAccessibility.inputTypeFor(password))
        assertEquals("new-password", RwAccessibility.autoCompleteFor(password))
    }

    /** CSS declarations for spacing, radius and elevation. */
    @Test
    fun cssDeclarations() {
        val padding =
            RwCss.spacingDecls(
                "padding",
                MtValue.ListValue(listOf(MtValue.Number(8.0), MtValue.Number(16.0))),
            )
        assertEquals("8px 16px", padding.single().value)
        val radius = RwCss.radiusDecls(MtValue.Number(12.0))
        assertEquals("border-radius", radius.single().property)
        val shadow = RwCss.elevationDecl(6.0)
        assertTrue(shadow != null && shadow.value.contains("box-shadow") == false)
        assertTrue(shadow!!.value.startsWith("0 3px"))
        assertNull(RwCss.elevationDecl(0.0))
        assertEquals("600", RwCss.fontWeightCss(MtValue.Text("semibold")))
    }

    /** CSS registry deduplicates and renders modules. */
    @Test
    fun cssRegistry() {
        val registry = RwCssRegistry()
        val chip = RnRwTestFixtures.everyKindNode("Chip")
        val first = registry.register(chip)
        val second = registry.register(chip.copy(id = MtId("chip-2")))
        assertEquals(first, second)
        val rendered = registry.render("Chips.")
        assertTrue(rendered.contains("border-radius: 999px;"))
        assertTrue(rendered.contains("prefers-reduced-motion"))
        assertEquals("styles['chip-n-chip']", registry.expr(first))
    }

    /** Import analysis. */
    @Test
    fun importAnalysis() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("ComponentInstance"),
                        RnRwTestFixtures.node(
                            "go",
                            "Button",
                            RnRwTestFixtures.text("label", "Go"),
                            RnRwTestFixtures.text("route", "/next"),
                        ),
                    ),
            )
        assertEquals(listOf("ProfileCard"), RwImports.referencedComponents(root))
        assertTrue(RwImports.usesNavigation(root))
        assertFalse(RwImports.usesDialogEffect(root))
    }

    /** Icon glyphs and initials. */
    @Test
    fun iconHelpers() {
        assertEquals("♥", rwIconGlyph("heart"))
        assertEquals("+", rwIconGlyph("add"))
        assertEquals("◆", rwIconGlyph("unknown-thing"))
        assertEquals("AL", avatarInitialsWeb("Ada Lovelace"))
        assertEquals("?", avatarInitialsWeb(""))
    }

    /** Theme token values and missing detection. */
    @Test
    fun themeTokens() {
        assertEquals("#112233", RwTheme.tokenCssValue(MtValue.Color(0xFF112233)))
        assertEquals("24px", RwTheme.tokenCssValue(MtValue.Number(24.0)))
        assertTrue(RwTheme.isColorToken("primary", MtValue.Text("#fff")))
        val missing =
            RwTheme.missingTokens(
                MtTheme("default"),
                setOf("primary", "brandAccent"),
            )
        assertEquals(listOf("brand-accent"), missing)
    }

    /** Loss table covers every kind. */
    @Test
    fun lossCoverage() {
        for (kind in RwLosses.knownKinds) {
            assertTrue(!RwLosses.lossForKind(kind).isNullOrBlank(), kind)
        }
    }
}
