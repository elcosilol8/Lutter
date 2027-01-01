package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

public class DpLayoutDebugDeepTest {
    @Test
    public fun layoutDebugDump() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        val dump = DpLayoutDebug.dumpTree(placed)
        assertTrue(dump.contains("root"))
        assertTrue(dump.contains("a [0,0 50x20]"))
    }

    @Test
    public fun layoutDebugOverflow() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        val report = DpLayoutDebug.overflowReport(placed, MtRect(0.0, 0.0, 40.0, 100.0))
        assertTrue(report.any { it.first == "a" })
    }

    @Test
    public fun layoutDebugAscii() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        val ascii = DpLayoutDebug.asciiRender(placed, columns = 20, rows = 10)
        assertTrue(ascii.contains("+"))
        assertTrue(ascii.lines().size <= 10)
    }

    @Test
    public fun layoutDebugStats() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        val stats = DpLayoutDebug.stats(placed)
        assertEquals(3.0, stats["nodes"])
        assertEquals(2.0, stats["leaves"])
    }

    @Test
    public fun layoutDebugOverlaps() {
        val root =
            DpPlacedNode2(
                "root",
                MtRect(0.0, 0.0, 100.0, 100.0),
                null,
                listOf(
                    DpPlacedNode2(
                        "a",
                        MtRect(0.0, 0.0, 60.0, 60.0),
                        null,
                        emptyList(),
                    ),
                    DpPlacedNode2(
                        "b",
                        MtRect(30.0, 30.0, 90.0, 90.0),
                        null,
                        emptyList(),
                    ),
                ),
            )
        assertEquals(listOf("a" to "b"), DpLayoutDebug.overlappingSiblings(root))
    }

    @Test
    public fun layoutDebugDiffPlaced() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        val moved =
            DpMeasurePass.layout(
                tree,
                DpConstraints2.atMost(MtSize(100.0, 100.0)),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(10.0, 0.0),
            )
        val diff = DpLayoutDebug.diffPlaced(placed, moved)
        assertEquals(3, diff.size)
        assertTrue(diff.all { it.second != null && it.third != null })
    }

    @Test
    public fun layoutDebugDiffIdenticalEmpty() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        assertTrue(DpLayoutDebug.diffPlaced(placed, placed).isEmpty())
    }
}
