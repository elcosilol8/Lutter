package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for MCP response shaping. */
class DeepMcpResponseShapingTest {
    /** Short text passes through untruncated. */
    @Test
    fun shapeTextWithinBudget() {
        val shaped = DeepMcpResponseShaper.shapeText("hello world", 100)
        assertFalse(shaped.truncated)
        assertEquals("hello world", shaped.blocks.single().text)
        assertTrue(shaped.fitsBudget(100))
    }

    /** Long text truncates with a marker. */
    @Test
    fun shapeTextTruncates() {
        val shaped = DeepMcpResponseShaper.shapeText("x".repeat(4000), 100)
        assertTrue(shaped.truncated)
        assertTrue(
            shaped.blocks
                .single()
                .text
                .contains("truncated"),
        )
        assertTrue(
            shaped.blocks
                .single()
                .text.length <= 400,
        )
    }

    /** Files within budget are included whole. */
    @Test
    fun shapeFilesIncludesContent() {
        val files =
            listOf(
                DeepMcpFilePayload("b.dart", "class B {}", "dart"),
                DeepMcpFilePayload("a.dart", "class A {}", "dart"),
            )
        val shaped = DeepMcpResponseShaper.shapeFiles(files, 1000)
        assertFalse(shaped.truncated)
        assertEquals(2, shaped.blocks.size)
        assertTrue(shaped.blocks[0].text.contains("a.dart"))
        assertTrue(shaped.renderMarkdown().contains("```dart"))
    }

    /** Files over budget are listed as omitted. */
    @Test
    fun shapeFilesOmitsOverBudget() {
        val files =
            (1..5).map { index ->
                DeepMcpFilePayload("f" + index + ".dart", "x".repeat(2000), "dart")
            }
        val shaped = DeepMcpResponseShaper.shapeFiles(files, 600)
        assertTrue(shaped.truncated)
        assertTrue(shaped.omittedItems > 0)
        assertTrue(shaped.renderMarkdown().contains("Omitted"))
    }

    /** Summary mode lists paths without content. */
    @Test
    fun shapeFilesSummaryOnly() {
        val files = listOf(DeepMcpFilePayload("a.dart", "secret body", "dart"))
        val shaped = DeepMcpResponseShaper.shapeFiles(files, 1000, includeContent = false)
        assertTrue(
            shaped.blocks
                .single()
                .text
                .contains("a.dart"),
        )
        assertFalse(
            shaped.blocks
                .single()
                .text
                .contains("secret body"),
        )
    }

    /** List shaping pages with cursors. */
    @Test
    fun shapeListPagination() {
        val items = (1..25).map { "item" + it }
        val first = DeepMcpResponseShaper.shapeList(items, 10)
        assertNotNull(first.nextCursor)
        assertEquals(15, first.omittedItems)
        val second = DeepMcpResponseShaper.shapeList(items, 10, first.nextCursor)
        assertTrue(
            second.blocks
                .last()
                .text
                .contains("item11"),
        )
        val third = DeepMcpResponseShaper.shapeList(items, 10, second.nextCursor)
        assertNull(third.nextCursor)
        assertEquals(0, third.omittedItems)
    }

    /** Invalid cursors restart with a note. */
    @Test
    fun shapeListInvalidCursor() {
        val shaped = DeepMcpResponseShaper.shapeList(listOf("a", "b"), 10, "bogus")
        assertTrue(
            shaped.blocks
                .first()
                .text
                .contains("invalid"),
        )
        assertTrue(
            shaped.blocks
                .last()
                .text
                .contains("- a"),
        )
    }

    /** Tables cap rows and report omissions. */
    @Test
    fun shapeTable() {
        val rows = (1..10).map { listOf("name" + it, "v|pipe") }
        val shaped = DeepMcpResponseShaper.shapeTable(listOf("Name", "Value"), rows, 3)
        assertTrue(shaped.truncated)
        assertEquals(7, shaped.omittedItems)
        assertTrue(
            shaped.blocks
                .single()
                .text
                .contains("Omitted 7 more rows"),
        )
        assertTrue(
            shaped.blocks
                .single()
                .text
                .contains("v\\|pipe"),
        )
    }

    /** Map shaping sorts keys and redacts secrets. */
    @Test
    fun shapeMapRedacts() {
        val shaped =
            DeepMcpResponseShaper.shapeMap(
                mapOf("zeta" to "1", "alpha" to "token=abc123"),
            )
        val text = shaped.blocks.single().text
        assertTrue(text.indexOf("alpha") < text.indexOf("zeta"))
        assertFalse(text.contains("abc123"))
    }

    /** Errors carry code, message and hint. */
    @Test
    fun shapeError() {
        val shaped =
            DeepMcpResponseShaper.shapeError(
                "document-not-found",
                "No document home",
                "Call list_documents first",
            )
        val text = shaped.blocks.single().text
        assertTrue(text.contains("[document-not-found]"))
        assertTrue(text.contains("Hint:"))
    }

    /** Budget tracker enforces its limit. */
    @Test
    fun budgetTracker() {
        val tracker = DeepMcpBudgetTracker(10)
        assertTrue(tracker.recordText("hello world"))
        assertTrue(tracker.remainingTokens() < 10)
        assertFalse(tracker.recordText("word ".repeat(50)))
        assertTrue(tracker.wouldExceed("word ".repeat(50)))
        assertTrue(tracker.fractionUsed() in 0.0..1.0)
        tracker.reset()
        assertEquals(10, tracker.remainingTokens())
        assertEquals(0, tracker.responseCount)
    }
}
