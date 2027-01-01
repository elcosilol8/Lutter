package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtQueryNormalizationTest {
    private fun tree(): MtNode = MtSamples.feed().screens[0].root

    @Test
    fun selectByKind() {
        val cards = MtQueries.select(tree(), "Card")
        assertEquals(3, cards.size)
        assertTrue(cards.all { it.kind == "Card" })
    }

    @Test
    fun selectByIdAndSlot() {
        assertEquals(1, MtQueries.count(tree(), "#compose"))
        assertEquals(1, MtQueries.count(tree(), "Fab.fab"))
        assertEquals(1, MtQueries.count(tree(), ".topBar"))
    }

    @Test
    fun selectByPropConditions() {
        assertTrue(MtQueries.count(tree(), "Chip[label=Like]") == 3)
        assertTrue(MtQueries.count(tree(), "Text[text*=Shipping]") == 1)
        assertTrue(MtQueries.count(tree(), "Button[onClick]") >= 3)
        assertEquals(0, MtQueries.count(tree(), "Card[label=Nope]"))
    }

    @Test
    fun descendantAndChildCombinators() {
        assertTrue(MtQueries.count(tree(), "Scaffold Card") == 3)
        assertEquals(0, MtQueries.count(tree(), "Scaffold > Card"))
        assertEquals(1, MtQueries.count(tree(), "Scaffold > TopBar"))
        assertNotNull(MtQueries.selectFirst(tree(), "Card Text"))
    }

    @Test
    fun queryParsingAndRendering() {
        val query = MtQueries.parse("Scaffold > Column Text[label*=Save]")
        assertEquals(3, query.steps.size)
        assertEquals(MtCombinator.CHILD, query.steps[1].combinator)
        assertTrue(query.render().contains("Text"))
        val selector = MtQueries.parseSelector("Button#save.actions[enabled]")
        assertEquals("Button", selector.kind)
        assertEquals("save", selector.id)
        assertEquals("actions", selector.slot)
        assertEquals(listOf("enabled"), selector.propPresent)
    }

    @Test
    fun malformedQueriesFail() {
        assertFailsWith<IllegalArgumentException> { MtQueries.parse("") }
        assertFailsWith<IllegalArgumentException> { MtQueries.parse("Text[") }
        assertFailsWith<IllegalArgumentException> { MtQueries.parse("Text[]") }
        assertFailsWith<IllegalArgumentException> { MtQueries.parse("#") }
    }

    @Test
    fun selectInDocument() {
        val fields = MtQueries.selectInDocument(MtSamples.login(), "TextField")
        assertEquals(3, fields.size)
    }

    @Test
    fun normalizationSortsAndDedupes() {
        val node =
            MtNode(
                MtId("n"),
                "text",
                listOf(
                    MtProp("fontSize", MtValue.Number(500.0)),
                    MtProp("text", MtValue.Text("  keep spaces  ")),
                    MtProp("fontSize", MtValue.Number(20.0)),
                    MtProp("color", MtValue.Text("#FF0000")),
                    MtProp("label", MtValue.Null),
                ),
            )
        val normalized = MtNormalization.normalizeNode(node)
        assertEquals("Text", normalized.kind)
        assertEquals(listOf("color", "fontSize", "text"), normalized.props.map { it.name })
        assertEquals(20.0, normalized.numberProp("fontSize"))
        assertTrue(normalized.prop("color") is MtValue.Color)
        assertEquals("  keep spaces  ", normalized.textProp("text"))
    }

    @Test
    fun normalizationOptions() {
        val node = MtBuilders.text("t", "Hi", fontSize = 16.0)
        val dropped =
            MtNormalization.normalizeNode(
                node,
                MtNormalizationOptions(dropDefaultProps = true),
            )
        assertNull(dropped.prop("fontSize"))
        val filled =
            MtNormalization.normalizeNode(
                MtBuilders.button("b", "Save"),
                MtNormalizationOptions(fillDefaultProps = true),
            )
        assertNotNull(filled.prop("padding"))
        val clamped =
            MtNormalization.normalizeNode(
                MtBuilders.text("t", "Hi", fontSize = 500.0),
            )
        assertEquals(96.0, clamped.numberProp("fontSize"))
    }

    @Test
    fun routeNormalization() {
        assertEquals("/login", MtNormalization.normalizeRoute("login"))
        assertEquals("/login", MtNormalization.normalizeRoute("/login/"))
        assertEquals("/", MtNormalization.normalizeRoute("/"))
        assertEquals("", MtNormalization.normalizeRoute("  "))
        assertEquals("/a/b", MtNormalization.normalizeRoute("//a//b"))
    }

    @Test
    fun documentEquivalence() {
        val a = MtSamples.hello()
        val b = MtNormalization.normalizeDocument(a)
        assertTrue(MtNormalization.equivalent(a, b))
        val c = MtDocumentOps.renameScreen(a, MtId("home"), "Other")
        assertFalse(MtNormalization.equivalent(a, c))
    }

    @Test
    fun hashingIsStableAndSensitive() {
        val a = MtSamples.hello()
        val b = MtSamples.hello()
        assertEquals(MtHashing.hashDocument(a), MtHashing.hashDocument(b))
        assertEquals(MtHashing.documentFingerprint(a), MtHashing.documentFingerprint(b))
        assertEquals(16, MtHashing.documentFingerprint(a).length)
        val changed =
            MtDocumentOps.updateNode(a, MtId("title")) {
                it.withProp("text", MtValue.Text("Changed"))
            }
        assertTrue(MtHashing.hashDocument(a) != MtHashing.hashDocument(changed))
        assertEquals(
            MtHashing.hashString("abc"),
            MtHashing.hashString("abc"),
        )
        assertTrue(MtHashing.sameShape(a.screens[0].root, b.screens[0].root))
    }
}
