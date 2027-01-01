package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtValuesTest {
    @Test
    fun typeNamesAndScalars() {
        assertEquals("text", MtValue.Text("a").typeName())
        assertEquals("number", MtValue.Number(1.0).typeName())
        assertEquals("color", MtValue.Color(0L).typeName())
        assertEquals("null", MtValue.Null.typeName())
        assertTrue(MtValue.Text("a").isScalar())
        assertFalse(MtValue.ListValue(emptyList()).isScalar())
    }

    @Test
    fun depthAndCount() {
        val nested =
            MtValue.ListValue(
                listOf(MtValue.Number(1.0), MtValue.MapValue(mapOf("a" to MtValue.Text("x")))),
            )
        assertEquals(2, nested.depth())
        assertEquals(4, nested.nodeCount())
        assertEquals(0, MtValue.Text("x").depth())
    }

    @Test
    fun displayForms() {
        assertEquals("16", MtValue.Number(16.0).display())
        assertEquals("1.5", MtValue.Number(1.5).display())
        assertEquals("{color.primary}", MtValue.TokenRef("color.primary").display())
        assertEquals("$" + "{user.name}", MtValue.Binding("user.name").display())
        assertEquals(
            "[1, a]",
            MtValue
                .ListValue(
                    listOf(MtValue.Number(1.0), MtValue.Text("a")),
                ).display(),
        )
        assertEquals("null", MtValue.Null.display())
    }

    @Test
    fun coercions() {
        assertEquals(42.0, MtValue.Text("42").asNumberOrNull())
        assertNull(MtValue.Text("abc").asNumberOrNull())
        assertEquals(true, MtValue.Text("yes").asBoolOrNull())
        assertEquals(false, MtValue.Number(0.0).asBoolOrNull())
        assertEquals("true", MtValue.Bool(true).asTextOrNull())
        assertNotNull(MtValue.Text("#FF0000").asColorOrNull())
        assertNull(MtValue.ListValue(emptyList()).asTextOrNull())
    }

    @Test
    fun truthiness() {
        assertTrue(MtValue.Text("x").isTruthy())
        assertFalse(MtValue.Text("false").isTruthy())
        assertFalse(MtValue.Number(0.0).isTruthy())
        assertFalse(MtValue.Null.isTruthy())
        assertTrue(MtValue.ListValue(listOf(MtValue.Null)).isTruthy())
        assertFalse(MtValue.MapValue(emptyMap()).isTruthy())
    }

    @Test
    fun refsExtraction() {
        val value =
            MtValue.MapValue(
                mapOf(
                    "a" to MtValue.TokenRef("color.primary"),
                    "b" to MtValue.ListValue(listOf(MtValue.Binding("user.name"))),
                ),
            )
        assertEquals(setOf("color.primary"), value.tokenRefs())
        assertEquals(setOf("user.name"), value.bindingPaths())
        val mapped =
            value.mapValues {
                if (it is MtValue.TokenRef) MtValue.Color(MtColors.BLACK) else it
            }
        assertTrue(mapped.tokenRefs().isEmpty())
    }

    @Test
    fun approximateEqualityAndOrdering() {
        assertTrue(MtValue.Number(1.0).approximatelyEquals(MtValue.Number(1.0000001)))
        assertFalse(MtValue.Number(1.0).approximatelyEquals(MtValue.Number(1.1)))
        assertTrue(compareMtValues(MtValue.Null, MtValue.Bool(false)) < 0)
        assertTrue(compareMtValues(MtValue.Number(2.0), MtValue.Number(10.0)) < 0)
        assertTrue(compareMtValues(MtValue.Text("a"), MtValue.Text("b")) < 0)
        assertEquals(0, compareMtValues(MtValue.Text("a"), MtValue.Text("a")))
        val sorted =
            listOf(MtValue.Text("a"), MtValue.Number(1.0), MtValue.Null)
                .sortedWith { a, b -> compareMtValues(a, b) }
        assertEquals(MtValue.Null, sorted[0])
    }

    @Test
    fun numberFormatting() {
        assertEquals("16", MtNumbers.format(16.0))
        assertEquals("-3", MtNumbers.format(-3.0))
        assertEquals("1.50", MtNumbers.formatFixed(1.5, 2))
        assertEquals("2", MtNumbers.formatFixed(1.6, 0))
        assertEquals(1.5, MtNumbers.parse("1,5"))
        assertNull(MtNumbers.parse("abc"))
        assertEquals(10.0, MtNumbers.clamp(99.0, 0.0, 10.0))
        assertEquals(5.0, MtNumbers.lerp(0.0, 10.0, 0.5))
        assertEquals(8.0, MtNumbers.snap(7.0, 4.0))
        assertTrue(MtNumbers.isIntegral(3.0))
        assertFalse(MtNumbers.isIntegral(3.5))
        assertEquals(50.0, MtNumbers.percentOf(5.0, 0.0, 10.0))
        assertEquals(0.0, MtNumbers.percentOf(5.0, 10.0, 10.0))
    }

    @Test
    fun colorPackingAndHex() {
        val color = MtColors.rgb(255, 0, 0)
        assertEquals(255, MtColors.alpha(color))
        assertEquals(255, MtColors.red(color))
        assertEquals(0, MtColors.green(color))
        assertEquals("#FFFF0000", MtColors.toHex(color))
        assertEquals("#FF0000", MtColors.toHexRgb(color))
        assertEquals(color, MtColors.parseHex("#FF0000"))
        assertEquals(color, MtColors.parseHex("#F00"))
        assertEquals(0x80FF0000L, MtColors.parseHex("#80FF0000"))
        assertNull(MtColors.parseHex("#GGGGGG"))
        assertNull(MtColors.parseHex("#12345"))
        assertEquals(MtColors.named["red"], MtColors.parse("red"))
        assertEquals(128, MtColors.alpha(MtColors.withOpacity(color, 0.5)))
    }

    @Test
    fun colorMath() {
        assertEquals(MtColors.WHITE, MtColors.lighten(MtColors.WHITE, 0.5))
        assertEquals(MtColors.BLACK, MtColors.darken(MtColors.BLACK, 0.5))
        val gray = MtColors.blend(MtColors.BLACK, MtColors.WHITE, 0.5)
        assertTrue(MtColors.red(gray) in 127..128)
        assertTrue(MtColors.contrastRatio(MtColors.BLACK, MtColors.WHITE) > 20.0)
        assertEquals(1.0, MtColors.contrastRatio(MtColors.WHITE, MtColors.WHITE), 0.001)
        assertTrue(MtColors.isDark(MtColors.BLACK))
        assertFalse(MtColors.isDark(MtColors.WHITE))
        assertEquals(MtColors.WHITE, MtColors.onColor(MtColors.BLACK))
        assertEquals(MtColors.BLACK, MtColors.onColor(MtColors.WHITE))
    }

    @Test
    fun hslRoundTrip() {
        val original = MtColors.rgb(46, 125, 50)
        val (hue, saturation, lightness) = MtColors.toHsl(original)
        val restored = MtColors.fromHsl(hue, saturation, lightness)
        assertTrue(kotlin.math.abs(MtColors.red(original) - MtColors.red(restored)) <= 2)
        assertTrue(kotlin.math.abs(MtColors.green(original) - MtColors.green(restored)) <= 2)
        val complement = MtColors.complement(MtColors.rgb(255, 0, 0))
        assertTrue(MtColors.green(complement) > 200)
        val gray = MtColors.grayscale(MtColors.rgb(255, 0, 0))
        assertEquals(MtColors.red(gray), MtColors.green(gray))
    }

    @Test
    fun valueFactoriesAndLiteralParsing() {
        assertEquals(MtValue.Text("a"), MtValues.of("a"))
        assertEquals(MtValue.Number(3.0), MtValues.of(3))
        assertEquals(MtValue.Null, MtValues.of(null))
        assertTrue(MtValues.of(listOf(1, "a")) is MtValue.ListValue)
        assertEquals(MtValue.Bool(true), MtValues.parseLiteral("true"))
        assertEquals(MtValue.Number(2.5), MtValues.parseLiteral("2.5"))
        assertEquals(MtValue.TokenRef("color.primary"), MtValues.parseLiteral("{color.primary}"))
        assertEquals(MtValue.Binding("user.name"), MtValues.parseLiteral("$" + "{user.name}"))
        assertTrue(MtValues.parseLiteral("#FF0000") is MtValue.Color)
        assertEquals(MtValue.Text("hello"), MtValues.parseLiteral("hello"))
        assertFailsWith<IllegalArgumentException> { MtValues.colorHex("not-a-color") }
    }
}
