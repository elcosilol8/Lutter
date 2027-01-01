package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpFinalDeepTest {
    @Test
    public fun priorityQueueOrders() {
        val queue = DpPriorityQueue<String> { it.length.toDouble() }
        queue.push("ccc")
        queue.push("a")
        queue.push("bb")
        assertEquals(listOf("a", "bb", "ccc"), queue.drain())
    }

    @Test
    public fun priorityQueueFifoAmongEquals() {
        val queue = DpPriorityQueue<String> { 1.0 }
        queue.push("first")
        queue.push("second")
        assertEquals("first", queue.pop())
    }

    @Test
    public fun ringBufferOverwritesOldest() {
        val buffer = DpRingBuffer<Int>(3)
        for (i in 1..5) buffer.add(i)
        assertEquals(listOf(3, 4, 5), buffer.toList())
        assertEquals(5, buffer.last())
    }

    @Test
    public fun trieCompletionsRanked() {
        val trie = DpTrie()
        trie.insert("apple")
        trie.insert("apple")
        trie.insert("apricot")
        trie.insert("banana")
        assertTrue(trie.contains("apple"))
        assertEquals(listOf("apple", "apricot"), trie.completions("ap"))
        assertTrue(trie.remove("apple"))
        assertFalse(trie.contains("apple"))
    }

    @Test
    public fun unionFindGroups() {
        val unionFind = DpUnionFind()
        unionFind.union("a", "b")
        unionFind.union("b", "c")
        unionFind.add("d")
        assertTrue(unionFind.connected("a", "c"))
        assertFalse(unionFind.connected("a", "d"))
        assertEquals(2, unionFind.setCount())
    }

    @Test
    public fun intervalSetMergeAndGaps() {
        val set = DpIntervalSet()
        set.add(DpRange(0.0, 10.0))
        set.add(DpRange(5.0, 15.0))
        set.add(DpRange(20.0, 30.0))
        assertEquals(25.0, set.coveredLength())
        assertEquals(listOf(DpRange(15.0, 20.0)), set.gaps(DpRange(0.0, 30.0)))
        set.remove(DpRange(5.0, 25.0))
        assertEquals(10.0, set.coveredLength())
    }

    @Test
    public fun keymapActions() {
        assertEquals("deleteWordBackward", DpKeymap.actionFor(DpKeyEvent(DpKeyKind.Backspace, alt = true)))
        assertEquals("undo", DpKeymap.actionFor(DpKeyEvent(DpKeyKind.Character, 'z', ctrl = true)))
        assertEquals("focusPrevious", DpKeymap.actionFor(DpKeyEvent(DpKeyKind.Tab, shift = true)))
    }

    @Test
    public fun keyEventChord() {
        assertEquals("ctrl+shift+k", DpKeyEvent(DpKeyKind.Character, 'K', ctrl = true, shift = true).chord())
    }

    @Test
    public fun imeCompositionCommit() {
        val ime = DpImeComposition()
        ime.update("ni")
        assertTrue(ime.isComposing)
        ime.update("nihao")
        assertEquals("nihao", ime.commit())
        assertFalse(ime.isComposing)
    }

    @Test
    public fun chainSpreadInside() {
        val members =
            listOf(
                DpChainSolver.Member("a", 50.0),
                DpChainSolver.Member("b", 50.0),
                DpChainSolver.Member("c", 50.0),
            )
        val placements = DpChainSolver.solve(members, 350.0, DpChainSolver.Style.SpreadInside)
        assertEquals(0.0, placements[0].start)
        assertEquals(150.0, placements[1].start)
        assertEquals(300.0, placements[2].start)
    }

    @Test
    public fun chainWeightedAbsorbs() {
        val members =
            listOf(
                DpChainSolver.Member("a", 50.0, weight = 1.0),
                DpChainSolver.Member(
                    "b",
                    50.0,
                    weight = 1.0,
                ),
            )
        val placements = DpChainSolver.solve(members, 300.0)
        assertEquals(150.0, placements[0].size)
        assertEquals(150.0, placements[1].start)
    }

    @Test
    public fun percentLayoutPlaces() {
        val rects =
            DpPercentLayout.solve(
                listOf(
                    DpPercentLayout.Child(
                        "a",
                        leftFraction = 0.25,
                        topFraction = 0.5,
                        widthFraction = 0.5,
                        heightFraction = 0.25,
                    ),
                ),
                dev.rotalex.lutter.runtime.multitarget
                    .MtRect(0.0, 0.0, 400.0, 200.0),
            )
        assertEquals(100.0, rects["a"]!!.left)
        assertEquals(200.0, rects["a"]!!.width)
    }

    @Test
    public fun linearConstraintsResolve() {
        val constraints = DpLinearConstraints()
        constraints.define("parent", 400.0)
        constraints.define("width", 0.5, "parent")
        constraints.define("left", 1.0, "width", 8.0)
        assertEquals(200.0, constraints.resolve("width"))
        assertEquals(208.0, constraints.resolve("left"))
    }

    @Test
    public fun linearConstraintsCycle() {
        val constraints = DpLinearConstraints()
        constraints.define("a", 1.0, "b")
        constraints.define("b", 1.0, "a")
        assertNull(constraints.resolve("a"))
        assertEquals(listOf("a", "b"), constraints.unresolved())
    }

    @Test
    public fun displayListCulling() {
        val recorder = DpDisplayListRecorder()
        recorder.fillRect(
            dev.rotalex.lutter.runtime.multitarget
                .MtRect(0.0, 0.0, 50.0, 50.0),
            MtColor(255, 255, 0, 0),
        )
        recorder.fillRect(
            dev.rotalex.lutter.runtime.multitarget
                .MtRect(500.0, 500.0, 550.0, 550.0),
            MtColor(255, 0, 255, 0),
        )
        val culled =
            DpDisplayListOptimizer.cull(
                recorder.ops(),
                dev.rotalex.lutter.runtime.multitarget
                    .MtRect(0.0, 0.0, 100.0, 100.0),
            )
        assertEquals(1, culled.size)
    }

    @Test
    public fun displayListRemoveCovered() {
        val ops =
            listOf(
                DpDrawOp.FillRect(
                    dev.rotalex.lutter.runtime.multitarget.MtRect(
                        10.0,
                        10.0,
                        50.0,
                        50.0,
                    ),
                    MtColor(255, 255, 0, 0),
                ),
                DpDrawOp.FillRect(
                    dev.rotalex.lutter.runtime.multitarget
                        .MtRect(0.0, 0.0, 100.0, 100.0),
                    MtColor(255, 0, 0, 255),
                ),
            )
        assertEquals(1, DpDisplayListOptimizer.removeCovered(ops).size)
    }

    @Test
    public fun intlNumberFormatting() {
        assertEquals("1,234,567", DpIntl.groupInteger(1234567L))
        assertEquals("1,234.50", DpIntl.formatDecimal(1234.5))
        assertEquals("1.2K", DpIntl.compactNumber(1200.0))
        assertEquals("3.4M", DpIntl.compactNumber(3400000.0))
    }

    @Test
    public fun intlPlurals() {
        assertEquals("one", DpIntl.pluralCategory(1.0, "en"))
        assertEquals("other", DpIntl.pluralCategory(2.0, "en"))
        assertEquals("few", DpIntl.pluralCategory(3.0, "ru"))
        assertEquals("many", DpIntl.pluralCategory(5.0, "ru"))
        assertEquals("2 items", DpIntl.plural(2.0, mapOf("one" to "{count} item", "other" to "{count} items")))
    }

    @Test
    public fun intlRelativeTimeAndList() {
        assertEquals("just now", DpIntl.relativeTime(-5000L))
        assertEquals("5 minutes ago", DpIntl.relativeTime(-300000L))
        assertEquals("a, b, and c", DpIntl.joinList(listOf("a", "b", "c")))
        assertEquals("3rd", DpIntl.ordinal(3))
    }
}
