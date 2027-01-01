package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MtJsonCodecTest {
    @Test
    fun valueRoundTrip() {
        val values =
            listOf(
                MtValue.Text("hello"),
                MtValue.Number(3.25),
                MtValue.Bool(true),
                MtValue.Color(0xFF2E7D32L),
                MtValue.TokenRef("color.primary"),
                MtValue.Binding("user.name"),
                MtValue.ListValue(listOf(MtValue.Text("a"), MtValue.Number(1.0))),
                MtValue.MapValue(mapOf("k" to MtValue.Bool(false))),
                MtValue.Null,
            )
        for (value in values) {
            val encoded = MtJsonCodec.encodeValue(value)
            assertEquals(value, MtJsonCodec.decodeValue(encoded))
            val text = MtJsonWriter.writeCompact(encoded)
            assertEquals(value, MtJsonCodec.decodeValue(MtJsonParser.parse(text)))
        }
    }

    @Test
    fun bareScalarsDecode() {
        assertEquals(MtValue.Text("x"), MtJsonCodec.decodeValue(MtJson.Str("x")))
        assertEquals(MtValue.Number(2.0), MtJsonCodec.decodeValue(MtJson.Num(2.0)))
        assertEquals(MtValue.Bool(true), MtJsonCodec.decodeValue(MtJson.Bool(true)))
        assertEquals(MtValue.Null, MtJsonCodec.decodeValue(MtJson.Null))
        val map =
            MtJsonCodec.decodeValue(
                MtJson.Obj(mapOf("a" to MtJson.Num(1.0))),
            )
        assertTrue(map is MtValue.MapValue)
    }

    @Test
    fun nodeRoundTrip() {
        val root = MtSamples.feed().screens[0].root
        val decoded = MtJsonCodec.decodeNode(MtJsonCodec.encodeNode(root))
        assertEquals(root, decoded)
    }

    @Test
    fun documentRoundTripAllSamples() {
        for ((name, document) in MtSamples.all()) {
            val json = MtJsonCodec.documentToJson(document)
            val decoded = MtJsonCodec.documentFromJson(json)
            assertEquals(document, decoded, name)
            val compact = MtJsonCodec.documentToJson(document, pretty = false)
            assertEquals(document, MtJsonCodec.documentFromJson(compact), name)
        }
    }

    @Test
    fun canonicalJsonAndChecksumStable() {
        val document = MtSamples.login()
        val a = MtJsonCodec.canonicalDocumentJson(document)
        val b = MtJsonCodec.canonicalDocumentJson(MtSamples.login())
        assertEquals(a, b)
        assertEquals(
            MtJsonCodec.documentChecksum(document),
            MtJsonCodec.documentChecksum(MtSamples.login()),
        )
        val changed = MtDocumentOps.renameScreen(document, MtId("login"), "Other")
        assertTrue(
            MtJsonCodec.documentChecksum(document) !=
                MtJsonCodec.documentChecksum(changed),
        )
    }

    @Test
    fun decodeFailuresCarryPath() {
        val failure =
            assertFailsWith<MtDecodeException> {
                MtJsonCodec.decodeNode(MtJson.Obj(mapOf("kind" to MtJson.Str("Text"))))
            }
        assertTrue(failure.path.isNotBlank())
        assertFailsWith<MtDecodeException> {
            MtJsonCodec.decodeValue(
                MtJson.Obj(
                    mapOf(
                        "type" to MtJson.Str("banana"),
                        "value" to MtJson.Str("x"),
                    ),
                ),
            )
        }
        assertFailsWith<MtDecodeException> {
            MtJsonCodec.decodeDocument(MtJson.Arr(emptyList()))
        }
    }

    @Test
    fun themeComponentResourceRoundTrip() {
        val theme = MtTokens.defaultDark()
        assertEquals(theme, MtJsonCodec.decodeTheme(MtJsonCodec.encodeTheme(theme)))
        val component = MtSamples.profile().components[0]
        assertEquals(
            component,
            MtJsonCodec.decodeComponent(MtJsonCodec.encodeComponent(component)),
        )
        val resource = MtSamples.checkout().resources[0]
        assertEquals(
            resource,
            MtJsonCodec.decodeResource(MtJsonCodec.encodeResource(resource)),
        )
        val screen = MtSamples.hello().screens[0]
        assertEquals(screen, MtJsonCodec.decodeScreen(MtJsonCodec.encodeScreen(screen)))
    }
}
