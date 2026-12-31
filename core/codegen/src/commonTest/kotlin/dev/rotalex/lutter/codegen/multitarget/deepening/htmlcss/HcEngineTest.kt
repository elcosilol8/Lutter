package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Engine tests for tokens, responsive CSS, print, expressions and backend. */
class HcEngineTest {
    private fun document(): MtDocument {
        val root =
            MtNode(
                MtId("root"),
                "Scaffold",
                listOf(MtProp("topBarTitle", MtValue.Text("Home"))),
                listOf(
                    MtNode(
                        MtId("title"),
                        "Text",
                        listOf(
                            MtProp("text", MtValue.Text("Welcome")),
                            MtProp("style", MtValue.Text("title")),
                        ),
                        slot = "content",
                    ),
                    MtNode(
                        MtId("save"),
                        "Button",
                        listOf(
                            MtProp("text", MtValue.Text("Save")),
                            MtProp("onClick", MtValue.Text("save")),
                            MtProp("background", MtValue.TokenRef("color.primary")),
                        ),
                        slot = "content",
                    ),
                    MtNode(
                        MtId("email"),
                        "TextField",
                        listOf(
                            MtProp("label", MtValue.Text("Email")),
                            MtProp("inputType", MtValue.Text("email")),
                        ),
                        slot = "content",
                    ),
                ),
            )
        return MtDocument(
            id = MtId("doc"),
            name = "Demo",
            screens = listOf(MtScreen(MtId("home"), "Home", root, "home")),
            theme =
                MtTheme(
                    "brand",
                    mapOf(
                        "color.primary" to MtValue.Color(0xFF00695C),
                        "dark.color.primary" to MtValue.Color(0xFF80CBC4),
                        "spacing.md" to MtValue.Number(16.0),
                    ),
                ),
            components =
                listOf(
                    MtComponent(
                        MtId("card"),
                        "GreetingCard",
                        MtNode(MtId("card-root"), "Card"),
                        listOf(MtParam("title", "String", MtValue.Text("Hi"))),
                    ),
                ),
        )
    }

    @Test
    fun themeCssEmitsCustomProperties() {
        val css = HcCssTokens.themeCss(document(), HcOptions())
        assertContains(css, "--color-primary:")
        assertContains(css, ":root {")
        assertContains(css, "color-scheme: light")
    }

    @Test
    fun themeCssEmitsDarkMode() {
        val css = HcCssTokens.themeCss(document(), HcOptions())
        assertContains(css, "prefers-color-scheme: dark")
        assertContains(css, "data-theme=\"dark\"")
    }

    @Test
    fun tokenVarNaming() {
        assertEquals("--color-primary", HcNames.tokenVar("color.primary"))
        assertEquals("var(--color-primary)", HcNames.tokenRef("color.primary"))
        assertEquals("--spacing-md", HcNames.tokenVar("spacing.md"))
    }

    @Test
    fun missingTokensDetected() {
        val doc = document()
        assertTrue(HcCssTokens.missingTokens(doc).isEmpty())
    }

    @Test
    fun tokenCycleDetected() {
        val theme =
            MtTheme(
                "loop",
                mapOf(
                    "a" to MtValue.TokenRef("b"),
                    "b" to MtValue.TokenRef("a"),
                ),
            )
        assertTrue(HcCssTokens.tokenCycles(theme).isNotEmpty())
    }

    @Test
    fun mediaQueriesFromBreakpoints() {
        val css = HcCssResponsive.shellMediaQueries(HcOptions())
        assertContains(css, "@media (min-width: 600px)")
        assertContains(css, "@media (min-width: 840px)")
        assertContains(css, "@media (min-width: 1200px)")
    }

    @Test
    fun containerQueriesEmitted() {
        val css = HcCssResponsive.containerQueries(HcOptions())
        assertContains(css, "@container")
        assertContains(css, "container-type: inline-size")
    }

    @Test
    fun containerQueriesCanBeDisabled() {
        val css = HcCssResponsive.containerQueries(HcOptions(includeContainerQueries = false))
        assertEquals("", css)
    }

    @Test
    fun printStylesHideChrome() {
        val css = HcCssPrint.printCss(HcOptions())
        assertContains(css, "@media print")
        assertContains(css, "break-inside: avoid")
        assertContains(css, "@page")
    }

    @Test
    fun forcedColorsAndReducedMotion() {
        assertContains(HcCssPrint.forcedColorsCss(HcOptions()), "forced-colors: active")
        assertContains(HcCssPrint.reducedMotionCss(HcOptions()), "prefers-reduced-motion: reduce")
        assertContains(HcCssPrint.contrastCss(HcOptions()), "prefers-contrast: more")
    }

    @Test
    fun flexTranslation() {
        val node =
            MtNode(
                MtId("row"),
                "Row",
                listOf(
                    MtProp("arrangement", MtValue.Text("spaceBetween")),
                    MtProp("alignment", MtValue.Text("center")),
                    MtProp("gap", MtValue.Number(12.0)),
                ),
            )
        val decls = HcCssLayout.flexDecls(node).joinToString(" ") { it.render() }
        assertContains(decls, "display: flex")
        assertContains(decls, "justify-content: space-between")
        assertContains(decls, "align-items: center")
        assertContains(decls, "gap: 12px")
    }

    @Test
    fun gridTranslation() {
        val node =
            MtNode(
                MtId("grid"),
                "Grid",
                listOf(MtProp("columns", MtValue.Number(3.0))),
            )
        val decls = HcCssLayout.gridDecls(node).joinToString(" ") { it.render() }
        assertContains(decls, "display: grid")
        assertContains(decls, "repeat(3, minmax(0, 1fr))")
    }

    @Test
    fun adaptiveGridTranslation() {
        val node =
            MtNode(
                MtId("grid"),
                "Grid",
                listOf(MtProp("minCellWidth", MtValue.Number(180.0))),
            )
        val decls = HcCssLayout.gridDecls(node).joinToString(" ") { it.render() }
        assertContains(decls, "auto-fill")
        assertContains(decls, "180px")
    }

    @Test
    fun escapingTextAndAttr() {
        assertEquals("&lt;b&gt;&amp;", HcEscape.text("<b>&"))
        assertEquals("&quot;x&quot;", HcEscape.attr("\"x\""))
        assertFalse(HcEscape.isSafeUrl("javascript:alert(1)"))
        assertTrue(HcEscape.isSafeUrl("photo.png"))
    }

    @Test
    fun cssIdentEscaping() {
        assertEquals("a", HcEscape.cssIdent("a"))
        assertContains(HcEscape.cssIdent("1a"), "\\31")
    }

    @Test
    fun colorConversion() {
        assertEquals("#6750a4", HcValues.color(0xFF6750A4))
        assertContains(HcValues.color(0x806750A4), "rgb(")
        assertTrue(HcValues.contrastRatio(0xFF000000, 0xFFFFFFFF) > 20.0)
    }

    @Test
    fun expressionTranspilation() {
        val js = HcExpr.transpile("user.age >= 18 && user.active")
        assertTrue(js != null)
        assertContains(js!!, "state?.user?.age")
        assertContains(js, "&&")
    }

    @Test
    fun expressionFunctions() {
        val js = HcExpr.transpile("len(name) > 0")
        assertTrue(js != null)
        assertContains(js!!, "length")
        assertEquals(null, HcExpr.transpile("((("))
    }

    @Test
    fun semanticHeadingLevels() {
        assertEquals("h1", HcSemantic.headingElement("title", 1))
        assertEquals("h2", HcSemantic.headingElement("headline", 1))
        assertEquals(null, HcSemantic.headingElement("body", 1))
    }

    @Test
    fun semanticInputTypes() {
        val email =
            MtNode(
                MtId("f"),
                "TextField",
                listOf(MtProp("inputType", MtValue.Text("email"))),
            )
        assertEquals("email", HcSemantic.inputType(email))
        val multi =
            MtNode(
                MtId("f2"),
                "TextField",
                listOf(MtProp("multiline", MtValue.Bool(true))),
            )
        assertEquals("textarea", HcSemantic.inputType(multi))
    }

    @Test
    fun accessibilityAuditFlagsUnnamedButton() {
        val node = MtNode(MtId("b"), "Button")
        val findings = HcA11y.audit(node)
        assertTrue(findings.any { it.contains("accessible name") })
    }

    @Test
    fun accessibilityAttrsForSwitch() {
        val node =
            MtNode(
                MtId("s"),
                "Switch",
                listOf(
                    MtProp("label", MtValue.Text("Wifi")),
                    MtProp("checked", MtValue.Bool(true)),
                ),
            )
        val attrs = HcKindSwitch.aria(node, HcContext())
        assertTrue(attrs.any { it.name == "aria-checked" && it.value == "true" })
    }

    @Test
    fun backendGeneratesSite() {
        val result = HcBackendDeep.generate(document())
        assertTrue("theme.css" in result.files)
        assertTrue("styles.css" in result.files)
        assertTrue("index.html" in result.files)
        assertTrue("app.js" in result.files)
        assertTrue(result.totalLines > 100)
        assertTrue(result.losses.isNotEmpty())
    }

    @Test
    fun backendPageHasLandmarks() {
        val result = HcBackendDeep.generate(document())
        val page = result.files.values.first { it.contains("<!DOCTYPE html>") && it.contains("Welcome") }
        assertContains(page, "<main")
        assertContains(page, "Skip to content")
        assertContains(page, "lang=\"en\"")
    }

    @Test
    fun stylesheetHasLayersAndKindRules() {
        val css = HcCssEngine.stylesheet(document(), HcOptions())
        assertContains(css, "@layer")
        assertContains(css, ".lt-button")
        assertContains(css, ".lt-text-field")
        assertContains(css, "@media print")
    }

    @Test
    fun minifyShrinksCss() {
        val css = HcCssEngine.stylesheet(document(), HcOptions())
        val minified = HcCssEngine.minify(css)
        assertTrue(minified.length < css.length)
        assertContains(minified, ".lt-button")
    }

    @Test
    fun lossReportMarkdown() {
        val losses = HcLosses.forDocument(document())
        val report = HcLosses.markdownReport(losses)
        assertContains(report, "Declared losses")
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun animationEasingAndKeyframes() {
        assertContains(HcAnimation.easing("emphasized"), "cubic-bezier")
        val css = HcAnimation.keyframesCss(HcOptions())
        assertContains(css, "@keyframes lt-fade-in")
        assertContains(css, "@keyframes lt-spin")
    }

    @Test
    fun iconSpriteForUsedIcons() {
        val doc = document()
        val sprite = HcIcons.sprite(doc)
        assertContains(sprite, "<svg")
        assertTrue(HcIcons.usedIcons(doc).isEmpty())
    }

    @Test
    fun formFieldNameAndValidation() {
        val node =
            MtNode(
                MtId("email"),
                "TextField",
                listOf(
                    MtProp("label", MtValue.Text("Email Address")),
                    MtProp("pattern", MtValue.Text(".+@.+")),
                    MtProp("minLength", MtValue.Number(3.0)),
                ),
            )
        assertEquals("emailAddress", HcForms.fieldName(node))
        val attrs = HcForms.validationAttrs(node)
        assertTrue(attrs.any { it.name == "pattern" })
        assertTrue(attrs.any { it.name == "minlength" })
    }

    @Test
    fun breakpointSelection() {
        assertEquals("compact", HcBreakpoint.forWidth(320).name)
        assertEquals("medium", HcBreakpoint.forWidth(700).name)
        assertEquals("expanded", HcBreakpoint.forWidth(900).name)
        assertEquals("large", HcBreakpoint.forWidth(1400).name)
    }

    @Test
    fun unknownKindFallback() {
        val node =
            MtNode(
                MtId("x"),
                "Mystery",
                listOf(MtProp("text", MtValue.Text("Hi"))),
            )
        val markup = HcDispatch.render(node, HcContext(), 0)
        assertContains(markup, "data-kind=\"Mystery\"")
        assertContains(markup, "Hi")
    }

    @Test
    fun fluidClampExpression() {
        val clamp = HcValues.fluidClamp(16.0, 24.0)
        assertContains(clamp, "clamp(16px")
        assertContains(clamp, "24px)")
    }

    @Test
    fun specificityOrdering() {
        assertTrue(HcCssEngine.specificity("#main") > HcCssEngine.specificity(".card"))
        assertTrue(HcCssEngine.specificity(".card") > HcCssEngine.specificity("div"))
    }
}
