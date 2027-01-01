package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for MCP text helpers. */
class DeepMcpTextTest {
    /** Slugify and edit distance behave. */
    @Test
    fun slugifyAndDistance() {
        assertEquals("hello-world", DeepMcpText.slugify(" Hello, World! "))
        assertEquals(3, DeepMcpText.levenshtein("kitten", "sitting"))
    }

    /** JSON escaping covers quotes, controls and backslashes. */
    @Test
    fun jsonEscape() {
        assertEquals("a\\\"b", DeepMcpText.jsonEscape("a\"b"))
        assertEquals("a\\nb", DeepMcpText.jsonEscape("a\nb"))
        assertEquals("\"x\"", DeepMcpText.jsonString("x"))
    }

    /** Token estimates grow with payload size. */
    @Test
    fun estimateTokens() {
        assertEquals(0, DeepMcpText.estimateTokens(""))
        assertTrue(DeepMcpText.estimateTokens("hello world") >= 2)
        assertTrue(
            DeepMcpText.estimateTokens("word ".repeat(100)) >
                DeepMcpText.estimateTokens("word ".repeat(10)),
        )
    }

    /** Middle truncation marks the omission. */
    @Test
    fun truncateMiddle() {
        val text = "a".repeat(50) + "b".repeat(50)
        val cut = DeepMcpText.truncateMiddle(text, 60)
        assertTrue(cut.length <= 60)
        assertTrue(cut.contains("truncated"))
        assertEquals("short", DeepMcpText.truncateMiddle("short", 60))
    }

    /** Tail truncation keeps the head. */
    @Test
    fun truncateTail() {
        val cut = DeepMcpText.truncateTail("x".repeat(100), 40)
        assertTrue(cut.length <= 40)
        assertTrue(cut.startsWith("xxx"))
        assertTrue(cut.contains("truncated"))
    }

    /** Line summaries keep head, marker and tail. */
    @Test
    fun summarizeLines() {
        val text = (1..20).joinToString("\n") { "line" + it }
        val summary = DeepMcpText.summarizeLines(text, 5)
        assertEquals(5, summary.lines().size)
        assertTrue(summary.contains("lines omitted"))
        assertTrue(summary.startsWith("line1"))
        assertTrue(summary.endsWith("line20"))
    }

    /** Cursors round trip and reject tampering. */
    @Test
    fun cursorRoundTrip() {
        assertEquals(0, DeepMcpText.cursorDecode(DeepMcpText.cursorEncode(0)))
        assertEquals(12345, DeepMcpText.cursorDecode(DeepMcpText.cursorEncode(12345)))
        assertNull(DeepMcpText.cursorDecode("v1.5.zz"))
        assertNull(DeepMcpText.cursorDecode("nonsense"))
        assertNull(DeepMcpText.cursorDecode(""))
    }

    /** Secret shapes are redacted. */
    @Test
    fun redactSecrets() {
        val text = "token=abc123 password: hunter2 Bearer xyz-789"
        val redacted = DeepMcpText.redactSecrets(text)
        assertFalse(redacted.contains("abc123"))
        assertFalse(redacted.contains("hunter2"))
        assertFalse(redacted.contains("xyz-789"))
        assertTrue(DeepMcpText.containsSecret(text))
        assertFalse(DeepMcpText.containsSecret("plain text"))
    }

    /** Human quantities format as expected. */
    @Test
    fun humanQuantities() {
        assertEquals("2 KB", DeepMcpText.humanBytes(2048))
        assertEquals("25.0%", DeepMcpText.percentLabel(1, 4))
        assertEquals("3.1", DeepMcpText.formatScore(3.14))
    }

    /** Wrapping and lists are deterministic. */
    @Test
    fun wrapAndLists() {
        val wrapped = DeepMcpText.wrapText("one two three four", 7)
        assertTrue(wrapped.lines().all { it.length <= 7 })
        assertEquals("- a\n- b", DeepMcpText.bulletList(listOf("a", "b")))
        assertTrue(DeepMcpText.keyValues(listOf("a" to "1")).startsWith("a:"))
    }
}
