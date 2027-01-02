package dev.rotalex.lutter.editor

import dev.rotalex.lutter.codegen.EmitSpan
import dev.rotalex.lutter.codegen.TracedFile
import dev.rotalex.lutter.model.ids.NodeId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The pane's two decisions — which file, which lines — without a window.
 *
 * The composable is deliberately not asserted here: what can be wrong is the arithmetic, and every
 * way it can be wrong is a pair of offsets in a string. The UI test in `:desktopApp` proves the
 * pane scrolls to what this returns; this proves the value it scrolls to.
 */
class CodeMirrorTest {
    @Test
    fun `the selected node chooses the file its span lives in`() {
        val home = file("screens/HomeScreen.kt", text = "Column(\n    Text()\n)\n", "n_text" to "Text()")
        val settings = file("screens/SettingsScreen.kt", text = "Column(\n)\n", "n_settings" to "Column(")

        val mirror = codeMirror(listOf(home, settings), NodeId("n_settings"))

        assertEquals("screens/SettingsScreen.kt", mirror?.path)
        assertEquals(listOf("Column(", ")"), mirror?.lines)
        assertEquals(0..0, mirror?.highlight)
    }

    @Test
    fun `nothing selected shows the first file, untinted`() {
        val home = file("App.kt", text = "Box(\n)\n", "n_box" to "Box(")

        val mirror = codeMirror(listOf(home), selected = null)

        assertEquals("App.kt", mirror?.path)
        assertNull(mirror?.highlight)
        assertEquals(0, mirror?.anchor)
    }

    @Test
    fun `a node no file traces falls back to the first file rather than an empty pane`() {
        val home = file("App.kt", text = "Box(\n)\n", "n_box" to "Box(")

        val mirror = codeMirror(listOf(home), NodeId("n_outlet"))

        assertEquals("App.kt", mirror?.path)
        assertNull(mirror?.highlight)
    }

    @Test
    fun `a call that wraps highlights every line it covers`() {
        val text = "fun page() {\n    Card {\n        Text()\n    }\n}\n"
        val start = text.indexOf("Card")
        val end = text.indexOf("}\n}") + 1
        val home = file("Home.kt", text, "n_card" to text.substring(start, end))

        val mirror = codeMirror(listOf(home), NodeId("n_card"))

        assertEquals(1..3, mirror?.highlight)
        assertEquals(0, mirror?.anchor)
    }

    @Test
    fun `the anchor keeps two lines of context above the selection`() {
        val lines = (1..8).joinToString("\n") { "line$it()" } + "\n"
        val last = "line8()"
        val home = file("Long.kt", lines, "n_last" to last)

        val mirror = codeMirror(listOf(home), NodeId("n_last"))

        assertEquals(7..7, mirror?.highlight)
        assertEquals(5, mirror?.anchor)
        assertEquals(8, mirror?.lines?.size)
    }

    @Test
    fun `a file with no newline at the end does not grow an empty line`() {
        val home = file("One.kt", "Box()", "n_box" to "Box()")

        assertEquals(listOf("Box()"), codeMirror(listOf(home), null)?.lines)
    }

    @Test
    fun `a refusal shows nothing rather than an empty file`() {
        assertNull(codeMirror(emptyList(), NodeId("n_box")))
    }

    @Test
    fun `a picked tab shows that file without moving the selection`() {
        val home = file("screens/HomeScreen.kt", text = "Column(\n    Text()\n)\n", "n_text" to "Text()")
        val settings = file("screens/SettingsScreen.kt", text = "Column(\n)\n", "n_settings" to "Column(")

        val sibling = codeMirrorFor(listOf(home, settings), "screens/SettingsScreen.kt", NodeId("n_text"))
        assertEquals("screens/SettingsScreen.kt", sibling?.path)
        assertNull(sibling?.highlight)

        val back = codeMirrorFor(listOf(home, settings), "screens/HomeScreen.kt", NodeId("n_text"))
        assertEquals(1..1, back?.highlight)

        val retired = codeMirrorFor(listOf(home, settings), "screens/Gone.kt", NodeId("n_text"))
        assertEquals("screens/HomeScreen.kt", retired?.path)
        assertEquals(1..1, retired?.highlight)
    }

    @Test
    fun `a line belongs to the innermost node covering it and boilerplate to none`() {
        val text = "package app\n\nColumn {\n    Text()\n}\n"
        val home =
            file(
                "Home.kt",
                text,
                "n_column" to "Column {\n    Text()\n}",
                "n_text" to "Text()",
            )

        assertEquals(
            listOf(null, null, NodeId("n_column"), NodeId("n_text"), NodeId("n_column")),
            codeMirror(listOf(home), selected = null)?.lineNodes,
        )
    }

    @Test
    fun `the argument lines of a wrapped call belong to that call's node`() {
        val text = "Card(\n    modifier = Modifier,\n) {\n    Text()\n}\n"
        val home =
            file(
                "Home.kt",
                text,
                "n_card" to text.removeSuffix("\n"),
                "n_text" to "Text()",
            )

        assertEquals(
            listOf(
                NodeId("n_card"),
                NodeId("n_card"),
                NodeId("n_card"),
                NodeId("n_text"),
                NodeId("n_card"),
            ),
            codeLineNodes(home),
        )
    }

    @Test
    fun `a line shared by a parent and a child selects the child`() {
        val text = "Row { Text(\"a\") }\n"
        val home =
            file(
                "Home.kt",
                text,
                "n_row" to "Row { Text(\"a\") }",
                "n_text" to "Text(\"a\")",
            )

        assertEquals(listOf(NodeId("n_text")), codeLineNodes(home))
    }

    @Test
    fun `a picked sibling file carries its own lines' nodes`() {
        val home = file("screens/HomeScreen.kt", text = "Column(\n    Text()\n)\n", "n_text" to "Text()")
        val settings = file("screens/SettingsScreen.kt", text = "Column(\n)\n", "n_settings" to "Column(")

        val sibling = codeMirrorFor(listOf(home, settings), "screens/SettingsScreen.kt", NodeId("n_text"))

        assertEquals(listOf(NodeId("n_settings"), null), sibling?.lineNodes)
    }

    @Test
    fun `a file no node was traced in has no selectable line`() {
        val home = TracedFile(path = "App.kt", text = "package app\n", spans = emptyList())

        assertEquals(listOf(null), codeLineNodes(home))
    }

    private fun file(
        path: String,
        text: String,
        vararg spans: Pair<String, String>,
    ): TracedFile =
        TracedFile(
            path = path,
            text = text,
            spans =
                spans.map { (node, written) ->
                    val start = text.indexOf(written)
                    EmitSpan(NodeId(node), start, start + written.length)
                },
        )
}
