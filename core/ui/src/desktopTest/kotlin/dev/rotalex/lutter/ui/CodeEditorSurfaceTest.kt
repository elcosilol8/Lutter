package dev.rotalex.lutter.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CodeEditorSurfaceTest {
    private fun surface(selection: CodeRange?): CodeEditorSurface =
        object : CodeEditorSurface {
            override val document: CodeDocument =
                CodeDocument("Main.kt", CodeFramework.Compose, "Text(\"hi\")")
            override val selection: CodeRange? = selection
            override val onSelectionChange: (CodeRange?) -> Unit = {}
        }

    @Test
    fun `selected text follows the selection range`() {
        assertEquals("Text", surface(CodeRange(0, 4)).selectedText())
        assertEquals("", surface(null).selectedText())
        assertEquals("", surface(CodeRange(4, 4)).selectedText())
    }

    @Test
    fun `selection clamps to the document`() {
        assertEquals("hi\")", surface(CodeRange(6, 999)).selectedText())
    }

    @Test
    fun `editor offsets map to a normalized range`() {
        assertEquals(CodeRange(2, 7), codeRangeOf(2 to 7))
        assertEquals(CodeRange(2, 7), codeRangeOf(7 to 2))
        assertEquals(CodeRange(4, 4), codeRangeOf(4 to 4))
        assertEquals(null, codeRangeOf(null))
    }

    @Test
    fun `invalid ranges are rejected`() {
        assertFailsWith<IllegalArgumentException> { CodeRange(-1, 2) }
        assertFailsWith<IllegalArgumentException> { CodeRange(3, 2) }
    }
}
