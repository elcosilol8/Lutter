package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for colour and typography mapping.
 */
class FlutterColorsTypographyTest {
    @Test
    fun materialPaletteNamesResolve() {
        assertEquals(0xFFF44336L, FlutterColors.parseColorText("red"))
        assertEquals(0xFF673AB7L, FlutterColors.parseColorText("deepPurple"))
        assertEquals(0xFF673AB7L, FlutterColors.parseColorText("deep purple"))
        assertEquals(0x00000000L, FlutterColors.parseColorText("transparent"))
        assertNull(FlutterColors.parseColorText("not-a-color"))
    }

    @Test
    fun rgbFormsParse() {
        assertEquals(0xFFFF0000L, FlutterColors.parseColorText("rgb(255, 0, 0)"))
        assertEquals(0x80FF0000L, FlutterColors.parseColorText("rgba(255, 0, 0, 0.5)"))
        assertNull(FlutterColors.parseColorText("rgb(300, 0, 0)"))
        assertNull(FlutterColors.parseColorText("rgb(1, 2)"))
    }

    @Test
    fun channelsAndOpacity() {
        val argb = 0xFF2E7D32L
        assertEquals(255, FlutterColors.alpha(argb))
        assertEquals(0x2E, FlutterColors.red(argb))
        assertEquals(0x7D, FlutterColors.green(argb))
        assertEquals(0x32, FlutterColors.blue(argb))
        assertEquals(0x802E7D32L, FlutterColors.withOpacity(argb, 0.5))
        assertEquals(0xFF2E7D32L, FlutterColors.withOpacity(argb, 2.0))
        assertEquals(0x002E7D32L, FlutterColors.withOpacity(argb, -1.0))
    }

    @Test
    fun contrastMath() {
        val blackWhite = FlutterColors.contrastRatio(0xFF000000L, 0xFFFFFFFFL)
        assertTrue(blackWhite > 20.9 && blackWhite < 21.1)
        assertEquals(1.0, FlutterColors.contrastRatio(0xFF123456L, 0xFF123456L))
        assertTrue(FlutterColors.prefersLightForeground(0xFF000000L))
        assertFalse(FlutterColors.prefersLightForeground(0xFFFFFFFFL))
        assertTrue(FlutterColors.luminance(0xFFFFFFFFL) > 0.99)
        assertTrue(FlutterColors.luminance(0xFF000000L) < 0.01)
    }

    @Test
    fun colorSchemeSlots() {
        assertEquals("primary", FlutterColors.colorSchemeSlot("primary"))
        assertEquals("onPrimary", FlutterColors.colorSchemeSlot("on-primary"))
        assertEquals("onPrimary", FlutterColors.colorSchemeSlot("on_primary"))
        assertEquals("surface", FlutterColors.colorSchemeSlot("background"))
        assertNull(FlutterColors.colorSchemeSlot("brandAccent"))
    }

    @Test
    fun fontWeights() {
        assertEquals("FontWeight.w700", FlutterTypography.fontWeight(MtValue.Text("bold")))
        assertEquals("FontWeight.w600", FlutterTypography.fontWeight(MtValue.Text("semiBold")))
        assertEquals("FontWeight.w500", FlutterTypography.fontWeight(MtValue.Number(500.0)))
        assertEquals("FontWeight.w900", FlutterTypography.fontWeight(MtValue.Number(950.0)))
        assertEquals("FontWeight.w100", FlutterTypography.fontWeight(MtValue.Number(50.0)))
        assertNull(FlutterTypography.fontWeight(MtValue.Text("chunky")))
        assertNull(FlutterTypography.fontWeight(null))
    }

    @Test
    fun textThemeRoles() {
        assertEquals("headlineMedium", FlutterTypography.textThemeRole("headline-medium"))
        assertEquals("bodyLarge", FlutterTypography.textThemeRole("bodyLarge"))
        assertEquals("labelSmall", FlutterTypography.textThemeRole("label_small"))
        assertNull(FlutterTypography.textThemeRole("caption"))
        assertEquals(16.0, FlutterTypography.roleFontSizes["bodyLarge"])
    }

    @Test
    fun textAlignOverflowDecoration() {
        assertEquals("TextAlign.center", FlutterTypography.textAlign("center"))
        assertEquals("TextAlign.left", FlutterTypography.textAlign("start"))
        assertNull(FlutterTypography.textAlign("middle"))
        assertEquals("TextOverflow.ellipsis", FlutterTypography.textOverflow("ellipsis"))
        assertNull(FlutterTypography.textOverflow("scroll"))
        assertEquals(
            "TextDecoration.underline",
            FlutterTypography.textDecoration("underline"),
        )
        assertEquals(
            "TextDecoration.combine([TextDecoration.underline, TextDecoration.lineThrough])",
            FlutterTypography.textDecoration("underline, strikethrough"),
        )
        assertEquals("TextDecoration.none", FlutterTypography.textDecoration("none"))
        assertNull(FlutterTypography.textDecoration("sparkly"))
    }

    @Test
    fun iconResolution() {
        assertEquals("home", FlutterIcons.resolve("home"))
        assertEquals("arrowBack", FlutterIcons.resolve("arrow-back"))
        assertEquals("arrowBack", FlutterIcons.resolve("back"))
        assertEquals("shoppingCart", FlutterIcons.resolve("cart"))
        assertEquals("favorite", FlutterIcons.resolve("heart"))
        assertNull(FlutterIcons.resolve("rocketShip"))
        assertTrue(FlutterIcons.isKnown("settings"))
        assertFalse(FlutterIcons.isKnown("rocketShip"))
        assertTrue(FlutterIcons.catalog().contains("home"))
        assertTrue(FlutterIcons.catalog().size > 200)
    }

    @Test
    fun unknownIconFallsBackWithLoss() {
        val report = FlutterReport()
        val expr = FlutterIcons.expression("rocketShip", report)
        assertEquals("Icons.helpOutline", expr.code)
        assertTrue(expr.isConst)
        assertEquals(1, report.losses().size)
        assertTrue(report.losses().single().contains("rocketShip"))
    }

    @Test
    fun layoutVocabulary() {
        assertEquals(
            "MainAxisAlignment.spaceBetween",
            FlutterLayout.mainAxisAlignment("space-between"),
        )
        assertEquals("MainAxisAlignment.center", FlutterLayout.mainAxisAlignment("center"))
        assertNull(FlutterLayout.mainAxisAlignment("diagonal"))
        assertEquals(
            "CrossAxisAlignment.stretch",
            FlutterLayout.crossAxisAlignment("stretch"),
        )
        assertEquals("Alignment.bottomRight", FlutterLayout.alignment("bottomRight"))
        assertEquals("Alignment.center", FlutterLayout.alignment("center"))
        assertEquals("BoxFit.cover", FlutterLayout.boxFit("cover"))
        assertEquals("Axis.horizontal", FlutterLayout.axis("horizontal"))
        assertEquals(
            "WrapAlignment.spaceEvenly",
            FlutterLayout.wrapAlignment("spaceEvenly"),
        )
    }

    @Test
    fun insetsParsing() {
        assertEquals(
            FlutterInsets(16.0, 16.0, 16.0, 16.0),
            FlutterInsets.parse(MtValue.Number(16.0)),
        )
        assertEquals(
            "EdgeInsets.all(16.0)",
            FlutterInsets.parse(MtValue.Number(16.0))?.toDart(),
        )
        assertEquals(
            "EdgeInsets.symmetric(horizontal: 12.0, vertical: 8.0)",
            FlutterInsets
                .parse(
                    MtValue.ListValue(listOf(MtValue.Number(12.0), MtValue.Number(8.0))),
                )?.toDart(),
        )
        assertEquals(
            "EdgeInsets.only(left: 1.0, top: 2.0, right: 3.0, bottom: 4.0)",
            FlutterInsets
                .parse(
                    MtValue.ListValue(
                        listOf(
                            MtValue.Number(1.0),
                            MtValue.Number(2.0),
                            MtValue.Number(3.0),
                            MtValue.Number(4.0),
                        ),
                    ),
                )?.toDart(),
        )
        assertEquals(
            FlutterInsets(4.0, 8.0, 4.0, 8.0),
            FlutterInsets.parse(
                MtValue.MapValue(
                    mapOf(
                        "horizontal" to MtValue.Number(4.0),
                        "vertical" to MtValue.Number(8.0),
                    ),
                ),
            ),
        )
        assertNull(FlutterInsets.parse(MtValue.Text("wide")))
        assertNull(FlutterInsets.parse(null))
        assertEquals("EdgeInsets.zero", FlutterInsets.ZERO.toDart())
    }

    @Test
    fun radiusParsing() {
        assertEquals(
            "BorderRadius.circular(12.0)",
            FlutterRadius.parse(MtValue.Number(12.0))?.toDart(),
        )
        assertEquals(
            "BorderRadius.only(topLeft: Radius.circular(8.0), " +
                "topRight: Radius.circular(8.0), " +
                "bottomRight: Radius.circular(0.0), " +
                "bottomLeft: Radius.circular(0.0))",
            FlutterRadius
                .parse(
                    MtValue.ListValue(
                        listOf(
                            MtValue.Number(8.0),
                            MtValue.Number(8.0),
                            MtValue.Number(0.0),
                            MtValue.Number(0.0),
                        ),
                    ),
                )?.toDart(),
        )
        assertNull(FlutterRadius.parse(MtValue.Bool(true)))
    }
}
