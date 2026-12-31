package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private fun outlineRoot(): MtNode =
    MtNode(
        MtId("root"),
        "Column",
        children =
            listOf(
                MtNode(MtId("title"), "Text", listOf(MtProp("text", MtValue.Text("Home")))),
                MtNode(
                    MtId("card"),
                    "Card",
                    children =
                        listOf(
                            MtNode(
                                MtId("btn"),
                                "Button",
                                listOf(MtProp("label", MtValue.Text("Save changes"))),
                            ),
                            MtNode(
                                MtId("hint"),
                                "Text",
                                listOf(MtProp("text", MtValue.Binding("user.name"))),
                            ),
                        ),
                ),
                MtNode(MtId("footer"), "Text", listOf(MtProp("text", MtValue.Text("Footer")))),
            ),
    )

class OutlineLogicTest {
    @Test
    fun rowsFlattenWithDepth() {
        val rows = MtOutlineState().rows(outlineRoot())
        assertEquals(6, rows.size)
        assertEquals(0, rows[0].depth)
        assertEquals(2, rows.first { it.id == MtId("btn") }.depth)
        assertTrue(rows.first { it.id == MtId("card") }.hasChildren)
        assertTrue(rows.first { it.id == MtId("btn") }.label.contains("Save"))
    }

    @Test
    fun collapseHidesSubtree() {
        val state = MtOutlineState().collapse(MtId("card"))
        val rows = state.rows(outlineRoot())
        assertEquals(4, rows.size)
        assertTrue(rows.none { it.id == MtId("btn") })
        val expanded = state.toggle(MtId("card"))
        assertEquals(6, expanded.rows(outlineRoot()).size)
    }

    @Test
    fun collapseAllAndReveal() {
        val root = outlineRoot()
        var state = MtOutlineState().collapseAll(root)
        assertEquals(1, state.rows(root).size)
        state = state.reveal(root, MtId("btn"))
        val ids = state.rows(root).map { it.id }
        assertTrue(MtId("btn") in ids)
    }

    @Test
    fun filterKeepsAncestorsOfMatches() {
        val state = MtOutlineState().withFilter("save")
        val rows = state.rows(outlineRoot())
        val ids = rows.map { it.id.value }
        assertEquals(listOf("root", "card", "btn"), ids)
        val noMatch = MtOutlineState().withFilter("zzzz").rows(outlineRoot())
        assertTrue(noMatch.isEmpty())
    }

    @Test
    fun keyboardNavigationOverRows() {
        val root = outlineRoot()
        val state = MtOutlineState()
        assertEquals(MtId("root"), state.nextRow(root, null, 1))
        assertEquals(MtId("title"), state.nextRow(root, MtId("root"), 1))
        assertEquals(MtId("root"), state.nextRow(root, MtId("title"), -1))
        assertEquals(MtId("footer"), state.nextRow(root, MtId("footer"), 1))
    }
}

class PreviewDataTest {
    @Test
    fun sampleValuesByFieldName() {
        assertEquals("Alex Rivera", MtPreviewData.sampleFor("user.name"))
        assertEquals("alex@example.com", MtPreviewData.sampleFor("user.email"))
        assertEquals("$42.00", MtPreviewData.sampleFor("order.price"))
        assertEquals("128", MtPreviewData.sampleFor("stats.count"))
        assertTrue(
            MtPreviewData.sampleFor("user.name", "de").length >
                MtPreviewData.sampleFor("user.name", "en").length,
        )
    }

    @Test
    fun bindingPathsAndSampleData() {
        val paths = MtPreviewData.bindingPaths(outlineRoot())
        assertEquals(setOf("user.name"), paths)
        val data = MtPreviewData.sampleData(outlineRoot())
        assertEquals("Alex Rivera", data["user.name"])
    }

    @Test
    fun templateResolution() {
        val result =
            MtPreviewData.resolveTemplate(
                "Hello {user.name}, you have {inbox.count} messages",
                mapOf("user.name" to "Alex"),
            )
        assertEquals("Hello Alex, you have 128 messages", result)
        assertFalse(result.contains("{"))
    }
}
