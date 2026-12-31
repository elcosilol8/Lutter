package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for Dart name conversion and literal rendering.
 */
class DartNamesLiteralTest {
    @Test
    fun classNameFromFreeFormText() {
        assertEquals("HomeScreen", DartNames.className("home screen"))
        assertEquals("HomeScreen", DartNames.className("home_screen"))
        assertEquals("HomeScreen", DartNames.className("HomeScreen"))
        assertEquals("ItemDetail", DartNames.className("item-detail"))
        assertEquals("Generated", DartNames.className(""))
        assertEquals("Generated", DartNames.className("---"))
        assertEquals("Screen2fa", DartNames.className("2fa", "Screen"))
    }

    @Test
    fun identifierConversion() {
        assertEquals("homeScreen", DartNames.identifier("home screen"))
        assertEquals("homeScreen", DartNames.identifier("HomeScreen"))
        assertEquals("selectedTab", DartNames.identifier("selected_tab"))
        assertEquals("value", DartNames.identifier(""))
        assertEquals("classValue", DartNames.identifier("class"))
        assertEquals("switchValue", DartNames.identifier("switch"))
        assertEquals("counter", DartNames.identifier("counter"))
    }

    @Test
    fun fileBaseConversion() {
        assertEquals("home_screen", DartNames.fileBase("HomeScreen"))
        assertEquals("item_detail", DartNames.fileBase("Item Detail"))
        assertEquals("generated", DartNames.fileBase(""))
        assertEquals("screen_2fa", DartNames.fileBase("2fa", "screen"))
    }

    @Test
    fun wordsSplitCamelHumps() {
        assertEquals(listOf("home", "Screen"), DartNames.words("homeScreen"))
        assertEquals(listOf("HTTP", "Server"), DartNames.words("HTTPServer"))
        assertEquals(listOf("a", "b", "c"), DartNames.words("a-b_c"))
        assertEquals(emptyList(), DartNames.words("  "))
    }

    @Test
    fun routeNormalisation() {
        assertEquals("/home", DartNames.route("", "Home"))
        assertEquals("/", DartNames.route("/", "Home"))
        assertEquals("/user/:id", DartNames.route("/user/:id", "User"))
        assertEquals("/user-profile", DartNames.route("User Profile", "x"))
        assertEquals("/a/b", DartNames.route("//a//b//", "x"))
        assertEquals("/items/:itemId", DartNames.route("/items/:item_id", "x"))
    }

    @Test
    fun routeConstants() {
        assertEquals("root", DartNames.routeConstant("/"))
        assertEquals("home", DartNames.routeConstant("/home"))
        assertEquals("userById", DartNames.routeConstant("/user/:id"))
        assertEquals("itemsDetail", DartNames.routeConstant("/items/detail"))
    }

    @Test
    fun validIdentifierChecks() {
        assertTrue(DartNames.isValidIdentifier("counter"))
        assertTrue(DartNames.isValidIdentifier("_private"))
        assertFalse(DartNames.isValidIdentifier("class"))
        assertFalse(DartNames.isValidIdentifier("2fa"))
        assertFalse(DartNames.isValidIdentifier("has space"))
        assertFalse(DartNames.isValidIdentifier(""))
    }

    @Test
    fun derivedNames() {
        assertEquals("_counter", DartNames.privateName("counter"))
        assertEquals("setCounter", DartNames.setterName("counter"))
        assertEquals("emailController", DartNames.controllerName("email"))
        assertEquals("Home Screen", DartNames.titleCase("home_screen"))
    }

    @Test
    fun registryClaimsUniqueNames() {
        val registry = DartNameRegistry(listOf("Text"))
        assertEquals("Text2", registry.claim("Text"))
        assertEquals("Home", registry.claim("Home"))
        assertEquals("Home2", registry.claim("Home"))
        assertEquals("Home3", registry.claim("Home"))
        assertTrue(registry.isTaken("Home2"))
        assertFalse(registry.isTaken("Other"))
        assertEquals(listOf("Text", "Text2", "Home", "Home2", "Home3"), registry.claimed())
    }

    @Test
    fun stringEscaping() {
        assertEquals("'plain'", DartLiteral.string("plain"))
        assertEquals("'it\\'s'", DartLiteral.string("it's"))
        assertEquals("'cost \\$5'", DartLiteral.string("cost $5"))
        assertEquals("'a\\nb'", DartLiteral.string("a\nb"))
        assertEquals("'a\\\\b'", DartLiteral.string("a\\b"))
        assertEquals("'\\u{1}'", DartLiteral.string("\u0001"))
        assertEquals("'héllo'", DartLiteral.string("héllo"))
    }

    @Test
    fun numberRendering() {
        assertEquals("16.0", DartLiteral.number(16.0))
        assertEquals("16", DartLiteral.number(16.0, forceDouble = false))
        assertEquals("0.5", DartLiteral.number(0.5))
        assertEquals("-3.0", DartLiteral.number(-3.0))
        assertEquals("double.nan", DartLiteral.number(Double.NaN))
        assertEquals("double.infinity", DartLiteral.number(Double.POSITIVE_INFINITY))
        assertEquals("double.negativeInfinity", DartLiteral.number(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun scientificNotationExpansion() {
        assertEquals("0.00001", DartLiteral.expandScientific(0.00001))
        assertEquals("100000000000000000000.0", DartLiteral.expandScientific(1.0e20))
        assertEquals("1.5", DartLiteral.expandScientific(1.5))
    }

    @Test
    fun colorRenderingAndParsing() {
        assertEquals("Color(0xFF2E7D32)", DartLiteral.color(0xFF2E7D32))
        assertEquals("Color(0x00000000)", DartLiteral.color(0))
        assertEquals(0xFF2E7D32L, DartLiteral.parseHexColor("#2E7D32"))
        assertEquals(0x802E7D32L, DartLiteral.parseHexColor("#802E7D32"))
        assertEquals(0xFFFF0000L, DartLiteral.parseHexColor("#F00"))
        assertNull(DartLiteral.parseHexColor("red"))
        assertNull(DartLiteral.parseHexColor("#12345"))
        assertEquals("#FF2E7D32", DartLiteral.hexColor(0xFF2E7D32))
    }

    @Test
    fun listAndMapLiterals() {
        assertEquals("const []", DartLiteral.list(emptyList()) { "null" })
        assertEquals(
            "['a', 'b']",
            DartLiteral.list(
                listOf(MtValue.Text("a"), MtValue.Text("b")),
            ) { "null" },
        )
        assertEquals("const {}", DartLiteral.map(emptyMap()) { "null" })
        assertEquals(
            "{'a': 1.0, 'b': true}",
            DartLiteral.map(
                mapOf("b" to MtValue.Bool(true), "a" to MtValue.Number(1.0)),
            ) { "null" },
        )
    }

    @Test
    fun constDetection() {
        assertTrue(DartLiteral.isConst(MtValue.Text("x")))
        assertTrue(DartLiteral.isConst(MtValue.Color(0xFF000000)))
        assertTrue(
            DartLiteral.isConst(MtValue.ListValue(listOf(MtValue.Number(1.0)))),
        )
        assertFalse(DartLiteral.isConst(MtValue.Binding("counter")))
        assertFalse(DartLiteral.isConst(MtValue.TokenRef("primary")))
        assertFalse(
            DartLiteral.isConst(
                MtValue.ListValue(listOf(MtValue.Binding("counter"))),
            ),
        )
    }

    @Test
    fun valueRenderingDelegatesReferences() {
        val rendered = DartLiteral.value(MtValue.Binding("counter")) { "state.counter" }
        assertEquals("state.counter", rendered)
        val token = DartLiteral.value(MtValue.TokenRef("primary")) { "scheme.primary" }
        assertEquals("scheme.primary", token)
        assertEquals("null", DartLiteral.value(MtValue.Null) { "x" })
    }
}
