package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MtMigrationsTest {
    @Test
    fun schemaContract() {
        assertEquals(3, MtSchema.CURRENT_VERSION)
        assertTrue(MtSchema.isSupported(0))
        assertTrue(MtSchema.isSupported(3))
        assertFalse(MtSchema.isSupported(4))
        assertFalse(MtSchema.isSupported(-1))
        assertEquals(4, MtSchema.changelog.size)
    }

    @Test
    fun legacyV0JsonMigrates() {
        val legacy =
            """
            {
              "id": "legacy",
              "name": "Legacy",
              "pages": [
                {
                  "id": "home",
                  "name": "Home",
                  "route": "home",
                  "root": {
                    "id": "root",
                    "type": "VStack",
                    "props": {"padding": 16},
                    "children": [
                      {"id": "title", "type": "Label",
                       "props": {"caption": "Hello", "size": 24, "fg": "#FF0000"},
                       "children": []},
                      {"id": "go", "type": "Button",
                       "props": {"title": "Go", "click": "goto:/next"},
                       "children": []}
                    ]
                  }
                }
              ],
              "theme": {"name": "legacy", "tokens": {"primary": "#2E7D32"}}
            }
            """.trimIndent()
        val result = MtMigrations.loadDocument(legacy)
        val document = result.document
        assertEquals(MtSchema.CURRENT_VERSION, document.schemaVersion)
        assertEquals("/home", document.screens[0].route)
        val root = document.screens[0].root
        assertEquals("Column", root.kind)
        val title = MtTree.find(root, MtId("title"))!!
        assertEquals("Text", title.kind)
        assertEquals("Hello", title.textProp("text"))
        assertEquals(24.0, title.numberProp("fontSize"))
        assertTrue(title.prop("color") is MtValue.Color)
        val go = MtTree.find(root, MtId("go"))!!
        assertEquals("Go", go.textProp("label"))
        assertEquals("navigate:/next", go.textProp("onClick"))
        assertNotNull(document.theme.token("color.primary"))
        assertTrue(result.migrated)
        assertEquals(2, result.steps.size)
    }

    @Test
    fun v1DocumentMigratesSlotsRoutesAndTokens() {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Doc",
                schemaVersion = 1,
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtBuilders.scaffold(
                                "sc",
                                children =
                                    listOf(
                                        MtBuilders.text(
                                            "t",
                                            "Hi",
                                            slot = " Content ",
                                            extraProps =
                                                listOf(
                                                    MtProp("color", MtValue.TokenRef("primary")),
                                                ),
                                        ),
                                        MtBuilders.grid(
                                            "g",
                                            extraProps =
                                                listOf(
                                                    MtProp("value", MtValue.Number(3.0)),
                                                ),
                                        ),
                                    ),
                            ),
                            route = "home",
                        ),
                    ),
                theme = MtTheme("t", mapOf("primary" to MtValue.Color(0xFF000000L))),
            )
        val result = MtMigrations.migrate(document)
        assertEquals(3, result.document.schemaVersion)
        assertEquals("/home", result.document.screens[0].route)
        val text = MtTree.find(result.document.screens[0].root, MtId("t"))!!
        assertEquals("content", text.slot)
        assertEquals(MtValue.TokenRef("color.primary"), text.prop("color"))
        val grid = MtTree.find(result.document.screens[0].root, MtId("g"))!!
        assertEquals(3.0, grid.numberProp("columns"))
        assertNotNull(result.document.theme.token("color.primary"))
        assertTrue(result.steps.flatMap { it.changes }.isNotEmpty())
    }

    @Test
    fun currentVersionIsIdempotent() {
        val document = MtSamples.login()
        val result = MtMigrations.migrate(document)
        assertFalse(result.migrated)
        assertEquals(document, result.document)
        val twice = MtMigrations.migrate(result.document)
        assertEquals(result.document, twice.document)
    }

    @Test
    fun unsupportedVersionFails() {
        val document = MtSamples.hello().copy(schemaVersion = 99)
        assertFailsWith<MtDecodeException> { MtMigrations.migrate(document) }
        assertFailsWith<MtDecodeException> {
            MtJsonCodec.documentFromJson(
                "{\"id\":\"x\",\"name\":\"X\",\"schemaVersion\":99,\"screens\":[]}",
            )
        }
    }

    @Test
    fun migratedLegacyValidates() {
        val legacy =
            """
            {"id":"l","name":"L","pages":[{"id":"h","name":"H","route":"/",
            "root":{"id":"r","type":"VStack","props":{},
            "children":[{"id":"t","type":"Label","props":{"caption":"Hi"},"children":[]}]}}]}
            """.trimIndent()
        val document = MtMigrations.loadDocument(legacy).document
        val repaired = MtIntegrity.repair(document).first
        assertTrue(MtValidator.validate(repaired).isValid)
    }
}
