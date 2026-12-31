package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtJsonTest {
    @Test
    fun parseScalars() {
        assertEquals(MtJson.Str("hello"), MtJsonParser.parse("\"hello\""))
        assertEquals(MtJson.Num(42.0), MtJsonParser.parse("42"))
        assertEquals(MtJson.Num(-1.5), MtJsonParser.parse("-1.5"))
        assertEquals(MtJson.Num(1000.0), MtJsonParser.parse("1e3"))
        assertEquals(MtJson.Bool(true), MtJsonParser.parse("true"))
        assertEquals(MtJson.Bool(false), MtJsonParser.parse("false"))
        assertEquals(MtJson.Null, MtJsonParser.parse("null"))
    }

    @Test
    fun parseNested() {
        val json =
            MtJsonParser.parse(
                "{\"name\":\"Ana\",\"tags\":[\"a\",\"b\"],\"meta\":{\"age\":30}}",
            ) as MtJson.Obj
        assertEquals("Ana", json.string("name"))
        assertEquals(2, json.array("tags").size)
        assertEquals(30.0, json.obj("meta")?.number("age"))
        assertNull(json.string("missing"))
        assertEquals(MtJson.Str("a"), MtJsonQuery.lookup(json, "tags[0]"))
        assertEquals(MtJson.Num(30.0), MtJsonQuery.lookup(json, "meta.age"))
        assertNull(MtJsonQuery.lookup(json, "meta.nope"))
    }

    @Test
    fun parseEscapesAndUnicode() {
        val json = MtJsonParser.parse("\"a\\nb\\t\\\"c\\\\\"") as MtJson.Str
        assertEquals("a\nb\t\"c\\", json.value)
        val unicode = MtJsonParser.parse("\"\\u0041\\u00e9\"") as MtJson.Str
        assertEquals("Aé", unicode.value)
        val emoji = MtJsonParser.parse("\"\\ud83d\\ude00\"") as MtJson.Str
        assertEquals(2, emoji.value.length)
    }

    @Test
    fun parseErrorsCarryPosition() {
        val failure =
            assertFailsWith<MtJsonParseException> {
                MtJsonParser.parse("{\n  \"a\": }")
            }
        assertEquals(2, failure.line)
        assertTrue(failure.column > 1)
        assertNull(MtJsonParser.parseOrNull("{oops}"))
        assertFailsWith<MtJsonParseException> { MtJsonParser.parse("[1,]") }
        assertFailsWith<MtJsonParseException> { MtJsonParser.parse("{\"a\":1} extra") }
        assertFailsWith<MtJsonParseException> { MtJsonParser.parse("\"unterminated") }
        assertFailsWith<MtJsonParseException> { MtJsonParser.parse("01") }
        assertFailsWith<MtJsonParseException> { MtJsonParser.parse("") }
    }

    @Test
    fun parseOptions() {
        val lenient = MtJsonParseOptions(allowTrailingCommas = true, allowComments = true)
        val json = MtJsonParser.parse("{ // note\n \"a\": [1, 2,], }", lenient) as MtJson.Obj
        assertEquals(2, json.array("a").size)
        val strict = MtJsonParseOptions(rejectDuplicateKeys = true)
        assertFailsWith<MtJsonParseException> {
            MtJsonParser.parse("{\"a\":1,\"a\":2}", strict)
        }
        val shallow = MtJsonParseOptions(maxDepth = 2)
        assertFailsWith<MtJsonParseException> {
            MtJsonParser.parse("[[[[1]]]]", shallow)
        }
    }

    @Test
    fun writeCompactAndPretty() {
        val json =
            MtJsonBuilder.obj(
                "name" to MtJson.Str("Ana"),
                "age" to MtJson.Num(30.0),
                "tags" to MtJson.Arr(listOf(MtJson.Str("a"))),
            )
        assertEquals(
            "{\"name\":\"Ana\",\"age\":30,\"tags\":[\"a\"]}",
            MtJsonWriter.writeCompact(json),
        )
        val pretty = MtJsonWriter.writePretty(json)
        assertTrue(pretty.contains("\n  \"name\": \"Ana\""))
        assertEquals(json, MtJsonParser.parse(pretty))
        assertEquals("{}", MtJsonWriter.writeCompact(MtJson.Obj(emptyMap())))
        assertEquals("[]", MtJsonWriter.writeCompact(MtJson.Arr(emptyList())))
    }

    @Test
    fun writeCanonicalSortsKeys() {
        val a = MtJsonParser.parse("{\"b\":1,\"a\":2}")
        val b = MtJsonParser.parse("{\"a\":2,\"b\":1}")
        assertEquals(MtJsonWriter.writeCanonical(a), MtJsonWriter.writeCanonical(b))
        assertEquals("{\"a\":2,\"b\":1}", MtJsonWriter.writeCanonical(a))
        assertTrue(MtJsonQuery.equivalent(a, b))
    }

    @Test
    fun stringEscapingRoundTrip() {
        val tricky = "quote \" backslash \\ newline \n tab \t control "
        val json = MtJson.Str(tricky)
        val written = MtJsonWriter.writeCompact(json)
        assertEquals(json, MtJsonParser.parse(written))
        assertEquals("\"a\\nb\"", MtJsonWriter.quote("a\nb"))
    }

    @Test
    fun numberWriting() {
        assertEquals("42", MtJsonWriter.formatNumber(42.0))
        assertEquals("1.5", MtJsonWriter.formatNumber(1.5))
        assertEquals("null", MtJsonWriter.formatNumber(Double.NaN))
        assertEquals("null", MtJsonWriter.formatNumber(Double.POSITIVE_INFINITY))
    }

    @Test
    fun builderConversionAndLeaves() {
        val json = MtJsonBuilder.of(mapOf("a" to listOf(1, "x", true, null)))
        val leaves = MtJsonQuery.leaves(json)
        assertEquals(4, leaves.size)
        assertEquals("a[0]", leaves[0].first)
        val obj = MtJsonBuilder.obj("a" to MtJson.Num(1.0), "b" to null)
        assertEquals(1, obj.entries.size)
        assertEquals(2, obj.with("c", MtJson.Num(2.0)).entries.size)
        assertEquals(0, obj.without("a").entries.size)
        assertEquals("object", obj.typeName())
        assertEquals("array", MtJson.Arr(emptyList()).typeName())
    }
}
