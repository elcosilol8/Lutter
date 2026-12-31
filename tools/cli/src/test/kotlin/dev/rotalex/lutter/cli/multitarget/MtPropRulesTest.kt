package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Per-prop validation tests generated from the prop catalog. */
class MtPropRulesTest {
    /** Valid text value passes prop validation. */
    @Test
    fun textValid() {
        val root =
            node(
                "root",
                "Column",
                "text" to MtValue.Text("x"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for text: $found")
    }

    /** Invalid text value reports MT2003. */
    @Test
    fun textInvalid() {
        val root =
            node(
                "root",
                "Column",
                "text" to MtValue.Number(1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for text")
    }

    /** Token reference is accepted for text when defined. */
    @Test
    fun textTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "text" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid label value passes prop validation. */
    @Test
    fun labelValid() {
        val root =
            node(
                "root",
                "Column",
                "label" to MtValue.Text("x"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for label: $found")
    }

    /** Invalid label value reports MT2003. */
    @Test
    fun labelInvalid() {
        val root =
            node(
                "root",
                "Column",
                "label" to MtValue.Bool(true),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for label")
    }

    /** Token reference is accepted for label when defined. */
    @Test
    fun labelTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "label" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid placeholder value passes prop validation. */
    @Test
    fun placeholderValid() {
        val root =
            node(
                "root",
                "Column",
                "placeholder" to MtValue.Text("x"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for placeholder: $found")
    }

    /** Invalid placeholder value reports MT2003. */
    @Test
    fun placeholderInvalid() {
        val root =
            node(
                "root",
                "Column",
                "placeholder" to MtValue.Number(1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for placeholder")
    }

    /** Token reference is accepted for placeholder when defined. */
    @Test
    fun placeholderTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "placeholder" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid color value passes prop validation. */
    @Test
    fun colorValid() {
        val root =
            node(
                "root",
                "Column",
                "color" to MtValue.Color(0xFF112233),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for color: $found")
    }

    /** Invalid color value reports MT2014. */
    @Test
    fun colorInvalid() {
        val root =
            node(
                "root",
                "Column",
                "color" to MtValue.Text("red"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2014" in codes(docWith(root)), "expected MT2014 for color")
    }

    /** Token reference is accepted for color when defined. */
    @Test
    fun colorTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "color" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid background value passes prop validation. */
    @Test
    fun backgroundValid() {
        val root =
            node(
                "root",
                "Column",
                "background" to MtValue.Color(0xFF112233),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for background: $found")
    }

    /** Invalid background value reports MT2003. */
    @Test
    fun backgroundInvalid() {
        val root =
            node(
                "root",
                "Column",
                "background" to MtValue.Number(1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for background")
    }

    /** Token reference is accepted for background when defined. */
    @Test
    fun backgroundTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "background" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid fontSize value passes prop validation. */
    @Test
    fun fontSizeValid() {
        val root =
            node(
                "root",
                "Column",
                "fontSize" to MtValue.Number(16.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for fontSize: $found")
    }

    /** Invalid fontSize value reports MT2012. */
    @Test
    fun fontSizeInvalid() {
        val root =
            node(
                "root",
                "Column",
                "fontSize" to MtValue.Number(500.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2012" in codes(docWith(root)), "expected MT2012 for fontSize")
    }

    /** Token reference is accepted for fontSize when defined. */
    @Test
    fun fontSizeTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "fontSize" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid fontWeight value passes prop validation. */
    @Test
    fun fontWeightValid() {
        val root =
            node(
                "root",
                "Column",
                "fontWeight" to MtValue.Text("bold"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for fontWeight: $found")
    }

    /** Invalid fontWeight value reports MT2005. */
    @Test
    fun fontWeightInvalid() {
        val root =
            node(
                "root",
                "Column",
                "fontWeight" to MtValue.Text("heavy"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2005" in codes(docWith(root)), "expected MT2005 for fontWeight")
    }

    /** Token reference is accepted for fontWeight when defined. */
    @Test
    fun fontWeightTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "fontWeight" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid padding value passes prop validation. */
    @Test
    fun paddingValid() {
        val root =
            node(
                "root",
                "Column",
                "padding" to MtValue.Number(8.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for padding: $found")
    }

    /** Invalid padding value reports MT2011. */
    @Test
    fun paddingInvalid() {
        val root =
            node(
                "root",
                "Column",
                "padding" to MtValue.Number(-1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2011" in codes(docWith(root)), "expected MT2011 for padding")
    }

    /** Token reference is accepted for padding when defined. */
    @Test
    fun paddingTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "padding" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid margin value passes prop validation. */
    @Test
    fun marginValid() {
        val root =
            node(
                "root",
                "Column",
                "margin" to MtValue.Number(8.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for margin: $found")
    }

    /** Invalid margin value reports MT2011. */
    @Test
    fun marginInvalid() {
        val root =
            node(
                "root",
                "Column",
                "margin" to MtValue.Number(-1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2011" in codes(docWith(root)), "expected MT2011 for margin")
    }

    /** Token reference is accepted for margin when defined. */
    @Test
    fun marginTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "margin" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid gap value passes prop validation. */
    @Test
    fun gapValid() {
        val root =
            node(
                "root",
                "Column",
                "gap" to MtValue.Number(8.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for gap: $found")
    }

    /** Invalid gap value reports MT2012. */
    @Test
    fun gapInvalid() {
        val root =
            node(
                "root",
                "Column",
                "gap" to MtValue.Number(9999.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2012" in codes(docWith(root)), "expected MT2012 for gap")
    }

    /** Token reference is accepted for gap when defined. */
    @Test
    fun gapTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "gap" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid width value passes prop validation. */
    @Test
    fun widthValid() {
        val root =
            node(
                "root",
                "Column",
                "width" to MtValue.Number(100.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for width: $found")
    }

    /** Invalid width value reports MT2003. */
    @Test
    fun widthInvalid() {
        val root =
            node(
                "root",
                "Column",
                "width" to MtValue.Text("wide"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for width")
    }

    /** Token reference is accepted for width when defined. */
    @Test
    fun widthTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "width" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid height value passes prop validation. */
    @Test
    fun heightValid() {
        val root =
            node(
                "root",
                "Column",
                "height" to MtValue.Number(100.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for height: $found")
    }

    /** Invalid height value reports MT2011. */
    @Test
    fun heightInvalid() {
        val root =
            node(
                "root",
                "Column",
                "height" to MtValue.Number(-5.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2011" in codes(docWith(root)), "expected MT2011 for height")
    }

    /** Token reference is accepted for height when defined. */
    @Test
    fun heightTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "height" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid fillMaxWidth value passes prop validation. */
    @Test
    fun fillMaxWidthValid() {
        val root =
            node(
                "root",
                "Column",
                "fillMaxWidth" to MtValue.Bool(true),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for fillMaxWidth: $found")
    }

    /** Invalid fillMaxWidth value reports MT2003. */
    @Test
    fun fillMaxWidthInvalid() {
        val root =
            node(
                "root",
                "Column",
                "fillMaxWidth" to MtValue.Text("yes"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for fillMaxWidth")
    }

    /** Token reference is accepted for fillMaxWidth when defined. */
    @Test
    fun fillMaxWidthTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "fillMaxWidth" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid fillMaxHeight value passes prop validation. */
    @Test
    fun fillMaxHeightValid() {
        val root =
            node(
                "root",
                "Column",
                "fillMaxHeight" to MtValue.Bool(false),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for fillMaxHeight: $found")
    }

    /** Invalid fillMaxHeight value reports MT2003. */
    @Test
    fun fillMaxHeightInvalid() {
        val root =
            node(
                "root",
                "Column",
                "fillMaxHeight" to MtValue.Number(1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for fillMaxHeight")
    }

    /** Token reference is accepted for fillMaxHeight when defined. */
    @Test
    fun fillMaxHeightTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "fillMaxHeight" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid alignment value passes prop validation. */
    @Test
    fun alignmentValid() {
        val root =
            node(
                "root",
                "Column",
                "alignment" to MtValue.Text("center"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for alignment: $found")
    }

    /** Invalid alignment value reports MT2005. */
    @Test
    fun alignmentInvalid() {
        val root =
            node(
                "root",
                "Column",
                "alignment" to MtValue.Text("middle"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2005" in codes(docWith(root)), "expected MT2005 for alignment")
    }

    /** Token reference is accepted for alignment when defined. */
    @Test
    fun alignmentTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "alignment" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid arrangement value passes prop validation. */
    @Test
    fun arrangementValid() {
        val root =
            node(
                "root",
                "Column",
                "arrangement" to MtValue.Text("spaceBetween"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for arrangement: $found")
    }

    /** Invalid arrangement value reports MT2005. */
    @Test
    fun arrangementInvalid() {
        val root =
            node(
                "root",
                "Column",
                "arrangement" to MtValue.Text("spread"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2005" in codes(docWith(root)), "expected MT2005 for arrangement")
    }

    /** Token reference is accepted for arrangement when defined. */
    @Test
    fun arrangementTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "arrangement" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid cornerRadius value passes prop validation. */
    @Test
    fun cornerRadiusValid() {
        val root =
            node(
                "root",
                "Column",
                "cornerRadius" to MtValue.Number(4.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for cornerRadius: $found")
    }

    /** Invalid cornerRadius value reports MT2011. */
    @Test
    fun cornerRadiusInvalid() {
        val root =
            node(
                "root",
                "Column",
                "cornerRadius" to MtValue.Number(-1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2011" in codes(docWith(root)), "expected MT2011 for cornerRadius")
    }

    /** Token reference is accepted for cornerRadius when defined. */
    @Test
    fun cornerRadiusTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "cornerRadius" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid elevation value passes prop validation. */
    @Test
    fun elevationValid() {
        val root =
            node(
                "root",
                "Column",
                "elevation" to MtValue.Number(2.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for elevation: $found")
    }

    /** Invalid elevation value reports MT2012. */
    @Test
    fun elevationInvalid() {
        val root =
            node(
                "root",
                "Column",
                "elevation" to MtValue.Number(999.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2012" in codes(docWith(root)), "expected MT2012 for elevation")
    }

    /** Token reference is accepted for elevation when defined. */
    @Test
    fun elevationTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "elevation" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid enabled value passes prop validation. */
    @Test
    fun enabledValid() {
        val root =
            node(
                "root",
                "Column",
                "enabled" to MtValue.Bool(true),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for enabled: $found")
    }

    /** Invalid enabled value reports MT2003. */
    @Test
    fun enabledInvalid() {
        val root =
            node(
                "root",
                "Column",
                "enabled" to MtValue.Text("yes"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for enabled")
    }

    /** Token reference is accepted for enabled when defined. */
    @Test
    fun enabledTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "enabled" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid visible value passes prop validation. */
    @Test
    fun visibleValid() {
        val root =
            node(
                "root",
                "Column",
                "visible" to MtValue.Bool(true),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for visible: $found")
    }

    /** Invalid visible value reports MT2003. */
    @Test
    fun visibleInvalid() {
        val root =
            node(
                "root",
                "Column",
                "visible" to MtValue.Number(0.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for visible")
    }

    /** Token reference is accepted for visible when defined. */
    @Test
    fun visibleTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "visible" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid contentDescription value passes prop validation. */
    @Test
    fun contentDescriptionValid() {
        val root =
            node(
                "root",
                "Column",
                "contentDescription" to MtValue.Text("desc"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for contentDescription: $found")
    }

    /** Invalid contentDescription value reports MT2003. */
    @Test
    fun contentDescriptionInvalid() {
        val root =
            node(
                "root",
                "Column",
                "contentDescription" to MtValue.Number(1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for contentDescription")
    }

    /** Token reference is accepted for contentDescription when defined. */
    @Test
    fun contentDescriptionTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "contentDescription" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid onClick value passes prop validation. */
    @Test
    fun onClickValid() {
        val root =
            node(
                "root",
                "Column",
                "onClick" to MtValue.Text("onTap"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for onClick: $found")
    }

    /** Invalid onClick value reports MT2006. */
    @Test
    fun onClickInvalid() {
        val root =
            node(
                "root",
                "Column",
                "onClick" to MtValue.Text("not a name"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2006" in codes(docWith(root)), "expected MT2006 for onClick")
    }

    /** Token reference is accepted for onClick when defined. */
    @Test
    fun onClickTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "onClick" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid route value passes prop validation. */
    @Test
    fun routeValid() {
        val root =
            node(
                "root",
                "Column",
                "route" to MtValue.Text("/home"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for route: $found")
    }

    /** Invalid route value reports MT2007. */
    @Test
    fun routeInvalid() {
        val root =
            node(
                "root",
                "Column",
                "route" to MtValue.Text("home"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2007" in codes(docWith(root)), "expected MT2007 for route")
    }

    /** Token reference is accepted for route when defined. */
    @Test
    fun routeTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "route" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid src value passes prop validation. */
    @Test
    fun srcValid() {
        val root =
            node(
                "root",
                "Column",
                "src" to MtValue.Text("a.png"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for src: $found")
    }

    /** Invalid src value reports MT2008. */
    @Test
    fun srcInvalid() {
        val root =
            node(
                "root",
                "Column",
                "src" to MtValue.Text(""),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2008" in codes(docWith(root)), "expected MT2008 for src")
    }

    /** Token reference is accepted for src when defined. */
    @Test
    fun srcTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "src" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid icon value passes prop validation. */
    @Test
    fun iconValid() {
        val root =
            node(
                "root",
                "Column",
                "icon" to MtValue.Text("star"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for icon: $found")
    }

    /** Invalid icon value reports MT2008. */
    @Test
    fun iconInvalid() {
        val root =
            node(
                "root",
                "Column",
                "icon" to MtValue.Text(" "),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2008" in codes(docWith(root)), "expected MT2008 for icon")
    }

    /** Token reference is accepted for icon when defined. */
    @Test
    fun iconTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "icon" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid checked value passes prop validation. */
    @Test
    fun checkedValid() {
        val root =
            node(
                "root",
                "Column",
                "checked" to MtValue.Bool(true),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for checked: $found")
    }

    /** Invalid checked value reports MT2003. */
    @Test
    fun checkedInvalid() {
        val root =
            node(
                "root",
                "Column",
                "checked" to MtValue.Text("yes"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for checked")
    }

    /** Token reference is accepted for checked when defined. */
    @Test
    fun checkedTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "checked" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid value value passes prop validation. */
    @Test
    fun valueValid() {
        val root =
            node(
                "root",
                "Column",
                "value" to MtValue.Number(1.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for value: $found")
    }

    /** Invalid value value reports MT2003. */
    @Test
    fun valueInvalid() {
        val root =
            node(
                "root",
                "Column",
                "value" to MtValue.Text("one"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for value")
    }

    /** Token reference is accepted for value when defined. */
    @Test
    fun valueTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "value" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid min value passes prop validation. */
    @Test
    fun minValid() {
        val root =
            node(
                "root",
                "Column",
                "min" to MtValue.Number(0.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for min: $found")
    }

    /** Invalid min value reports MT2003. */
    @Test
    fun minInvalid() {
        val root =
            node(
                "root",
                "Column",
                "min" to MtValue.Bool(true),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for min")
    }

    /** Token reference is accepted for min when defined. */
    @Test
    fun minTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "min" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Valid max value passes prop validation. */
    @Test
    fun maxValid() {
        val root =
            node(
                "root",
                "Column",
                "max" to MtValue.Number(10.0),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root))
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors for max: $found")
    }

    /** Invalid max value reports MT2003. */
    @Test
    fun maxInvalid() {
        val root =
            node(
                "root",
                "Column",
                "max" to MtValue.Text("ten"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT2003" in codes(docWith(root)), "expected MT2003 for max")
    }

    /** Token reference is accepted for max when defined. */
    @Test
    fun maxTokenRef() {
        val theme =
            dev.rotalex.lutter.model.multitarget.MtTheme(
                "default",
                mapOf("color.primary" to MtValue.Color(0xFF000000)),
            )
        val root =
            node(
                "root",
                "Column",
                "max" to MtValue.TokenRef("color.primary"),
                children = listOf(node("t", "Text", "text" to MtValue.Text("x"))),
            )
        val found = codes(docWith(root, theme))
        assertFalse("MT3060" in found)
        assertFalse(found.any { it.startsWith("MT2") }, "prop errors: $found")
    }

    /** Duplicate prop reports MT2001. */
    @Test
    fun duplicateProp() {
        val root =
            node(
                "root",
                "Text",
                "text" to MtValue.Text("a"),
                "text" to MtValue.Text("b"),
            )
        assertTrue("MT2001" in codes(docWith(root)))
    }

    /** Unknown prop reports MT2002. */
    @Test
    fun unknownProp() {
        val root = node("root", "Text", "text" to MtValue.Text("a"), "banana" to MtValue.Number(1.0))
        assertTrue("MT2002" in codes(docWith(root)))
    }
}
