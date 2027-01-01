package dev.rotalex.lutter.codegen.multitarget.html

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

/** Theme tokens, stylesheet sections and responsive rules. */
class HtmlThemeCssTest {
    private fun document(theme: MtTheme): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Themed",
            screens =
                listOf(
                    MtScreen(
                        MtId("home"),
                        "Home",
                        MtNode(MtId("root"), "Text", listOf(MtProp("text", MtValue.Text("Hi")))),
                        route = "home",
                    ),
                ),
            theme = theme,
        )

    /** Colour tokens become custom properties in light and dark blocks. */
    @Test
    fun tokensBecomeCustomProperties() {
        val theme =
            MtTheme(
                "brand",
                tokens =
                    mapOf(
                        "color-primary" to MtValue.Color(0xFF00696DL),
                        "dark-color-primary" to MtValue.Color(0xFF4FD8E8L),
                    ),
            )
        val css = HtmlTheme.themeCss(document(theme), HtmlOptions())
        assertContains(css, ":root {")
        assertContains(css, "--color-primary: #00696d;")
        assertContains(css, ":root[data-theme=\"dark\"]")
        assertContains(css, "--color-primary: #4fd8e8;")
        assertContains(css, "@media (prefers-color-scheme: dark)")
    }

    /** Fallback palette fills every variable the stylesheet uses. */
    @Test
    fun fallbackPaletteComplete() {
        val css = HtmlTheme.themeCss(document(MtTheme("empty")), HtmlOptions())
        for (name in listOf(
            "--color-primary",
            "--color-on-primary",
            "--color-surface",
            "--color-on-surface",
            "--color-error",
            "--radius-large",
            "--spacing-md",
            "--font-family",
            "--touch-target",
        )) {
            assertContains(css, "$name:")
        }
    }

    /** Dark themes put their tokens in the dark block and mark pages. */
    @Test
    fun darkTheme() {
        val theme =
            MtTheme(
                "night",
                tokens = mapOf("color-primary" to MtValue.Color(0xFFBB86FCL)),
                dark = true,
            )
        val result = HtmlCssBackend().generate(document(theme))
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "data-theme=\"dark\"")
        val css = result.files.first { it.path == "theme.css" }.content
        assertContains(css, "--color-primary: #bb86fc;")
    }

    /** Spacing and radius tokens become lengths. */
    @Test
    fun lengthTokens() {
        val theme =
            MtTheme(
                "brand",
                tokens =
                    mapOf(
                        "spacing-md" to MtValue.Number(20.0),
                        "radius-large" to MtValue.Number(24.0),
                    ),
            )
        val css = HtmlTheme.themeCss(document(theme), HtmlOptions())
        assertContains(css, "--spacing-md: 20px;")
        assertContains(css, "--radius-large: 24px;")
    }

    /** Token references in props resolve to var expressions. */
    @Test
    fun tokenReferenceInStyle() {
        val node =
            MtNode(
                MtId("box"),
                "Box",
                listOf(MtProp("background", MtValue.TokenRef("color-primary"))),
                listOf(MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))),
            )
        val doc =
            MtDocument(
                id = MtId("doc"),
                name = "Tokens",
                screens = listOf(MtScreen(MtId("home"), "Home", node, route = "home")),
            )
        val page =
            HtmlCssBackend()
                .generate(doc)
                .files
                .first { it.path == "home.html" }
                .content
        assertContains(page, "background-color: var(--color-primary)")
    }

    /** Undefined tokens are diagnosed. */
    @Test
    fun undefinedTokenDiagnostic() {
        val node =
            MtNode(
                MtId("box"),
                "Box",
                listOf(MtProp("background", MtValue.TokenRef("color-brand-accent"))),
            )
        val doc =
            MtDocument(
                id = MtId("doc"),
                name = "Tokens",
                screens = listOf(MtScreen(MtId("home"), "Home", node, route = "home")),
            )
        val result = HtmlCssBackend().generate(doc)
        assertTrue(result.diagnostics.any { it.code == "html.undefined-token" })
    }

    /** Stylesheet uses flex for stacks and grid for boxes and grids. */
    @Test
    fun layoutSystems() {
        assertContains(HtmlCss.kindCss, ".mt-column")
        assertContains(HtmlCss.kindCss, "flex-direction: column")
        assertContains(HtmlCss.kindCss, ".mt-row")
        assertContains(HtmlCss.kindCss, "flex-direction: row")
        assertContains(HtmlCss.kindCss, ".mt-grid")
        assertContains(HtmlCss.kindCss, "display: grid")
        assertContains(HtmlCss.kindCss, ".mt-box > *")
        assertContains(HtmlCss.kindCss, "grid-area: 1 / 1")
    }

    /** Every kind has a stylesheet class rule. */
    @Test
    fun everyKindHasCss() {
        for (kind in HtmlDiagnostics.knownKinds) {
            val cssClass = "." + HtmlLayout.kindClass(kind)
            val found = cssClass in HtmlCss.kindCss || cssClass in HtmlCss.formCss
            assertTrue(found, "Missing CSS for $kind ($cssClass)")
        }
    }

    /** Responsive breakpoints cover phone to desktop widths. */
    @Test
    fun breakpoints() {
        val css = HtmlResponsive.responsiveCss
        assertContains(css, "@media (max-width: 479px)")
        assertContains(css, "@media (min-width: 480px)")
        assertContains(css, "@media (min-width: 768px)")
        assertContains(css, "@media (min-width: 1024px)")
        assertContains(css, "@media (min-width: 1280px)")
        assertContains(css, "@container (max-width: 420px)")
    }

    /** Motion, forced colours and print adaptations are present. */
    @Test
    fun accessibilityMedia() {
        assertContains(HtmlResponsive.responsiveCss, "prefers-reduced-motion")
        assertContains(HtmlResponsive.responsiveCss, "forced-colors: active")
        assertContains(HtmlResponsive.printCss, "@media print")
        assertContains(HtmlResponsive.printCss, ".mt-bottom-bar")
    }

    /** Focus and touch target rules are in the base stylesheet. */
    @Test
    fun focusRules() {
        assertContains(HtmlCss.baseCss, ":focus-visible")
        assertContains(HtmlCss.baseCss, "outline: 3px solid var(--color-primary)")
        assertContains(HtmlCss.kindCss, "min-height: var(--touch-target)")
    }

    /** Contrast helpers pick readable on-colours. */
    @Test
    fun contrastHelpers() {
        assertEquals(0xFFFFFFFFL, HtmlValues.readableOn(0xFF000000L))
        assertEquals(0xFF000000L, HtmlValues.readableOn(0xFFFFFFFFL))
        assertTrue(HtmlValues.contrastRatio(0xFF000000L, 0xFFFFFFFFL) > 20.0)
        assertTrue(HtmlValues.contrastRatio(0xFF777777L, 0xFF888888L) < 2.0)
    }

    /** ARGB conversion handles alpha. */
    @Test
    fun argbConversion() {
        assertEquals("#6750a4", HtmlValues.argbToCss(0xFF6750A4L))
        assertContains(HtmlValues.argbToCss(0x806750A4L), "rgba(103, 80, 164,")
        assertEquals(0xFF6750A4L, HtmlValues.parseHexColor("#6750a4"))
        assertEquals(null, HtmlValues.parseHexColor("not-a-color"))
    }

    /** Media query can be disabled by options. */
    @Test
    fun darkMediaQueryOption() {
        val css =
            HtmlTheme.themeCss(
                document(MtTheme("brand")),
                HtmlOptions(darkModeMediaQuery = false),
            )
        assertFalse(css.contains("prefers-color-scheme"))
        assertContains(css, "data-theme=\"dark\"")
    }
}
