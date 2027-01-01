package dev.rotalex.lutter.editing

import dev.rotalex.lutter.editing.codesync.CodeNodeRange
import dev.rotalex.lutter.editing.codesync.CodeSyncIndex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CodeSyncTest {
    private val index =
        CodeSyncIndex(
            listOf(
                CodeNodeRange("root", "Home.kt", 0, 200),
                CodeNodeRange("leaf", "Home.kt", 40, 90),
                CodeNodeRange("other", "Settings.kt", 0, 50),
            ),
        )

    @Test
    fun `range for node finds the declared range`() {
        assertEquals(40, index.rangeForNode("leaf")?.start)
        assertNull(index.rangeForNode("missing"))
    }

    @Test
    fun `node at offset returns the innermost nested range`() {
        assertEquals("leaf", index.nodeAt("Home.kt", 50)?.nodeId)
        assertEquals("root", index.nodeAt("Home.kt", 150)?.nodeId)
        assertNull(index.nodeAt("Home.kt", 200))
        assertNull(index.nodeAt("Missing.kt", 10))
    }

    @Test
    fun `contains is half open`() {
        val range = CodeNodeRange("n", "A.kt", 10, 20)
        assertTrue(range.contains(10))
        assertTrue(range.contains(19))
        assertFalse(range.contains(20))
        assertFalse(range.contains(9))
    }

    @Test
    fun `invalid ranges are refused`() {
        assertFailsWith<IllegalArgumentException> { CodeNodeRange(" ", "A.kt", 0, 1) }
        assertFailsWith<IllegalArgumentException> { CodeNodeRange("n", "A.kt", -1, 1) }
        assertFailsWith<IllegalArgumentException> { CodeNodeRange("n", "A.kt", 5, 4) }
    }
}
