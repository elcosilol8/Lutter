package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for watch mode planning. */
class DeepCliWatchPlannerTest {
    /** Bursts become due after the quiet period. */
    @Test
    fun debounceWindow() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter", "html-css"))
        planner.offer(DeepCliFileChange("documents/home.json", DeepCliChangeKind.MODIFIED, 1000))
        assertFalse(planner.isDue(1100))
        assertNull(planner.drain(1100))
        assertTrue(planner.isDue(1250))
        val plan = planner.drain(1250)
        assertNotNull(plan)
        assertEquals(listOf("flutter", "html-css"), plan.targets)
        assertEquals(0, planner.pendingCount())
    }

    /** Maximum wait caps debounce latency. */
    @Test
    fun maxWaitCapsLatency() {
        val planner =
            DeepCliWatchDefaults.planner(
                listOf("flutter"),
                debounceMs = 250,
                maxWaitMs = 1000,
            )
        planner.offer(DeepCliFileChange("documents/a.json", DeepCliChangeKind.MODIFIED, 0))
        planner.offer(DeepCliFileChange("documents/b.json", DeepCliChangeKind.MODIFIED, 900))
        assertEquals(1000L, planner.dueAtMs())
        assertTrue(planner.isDue(1000))
    }

    /** Created then deleted cancels out. */
    @Test
    fun createDeleteCancels() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        planner.offer(DeepCliFileChange("documents/new.json", DeepCliChangeKind.CREATED, 0))
        planner.offer(DeepCliFileChange("documents/new.json", DeepCliChangeKind.DELETED, 10))
        assertEquals(0, planner.pendingCount())
        assertNull(planner.dueAtMs())
        assertNull(planner.drain(10000, force = true))
    }

    /** Deleted then created becomes a modification. */
    @Test
    fun deleteCreateBecomesModified() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        planner.offer(DeepCliFileChange("documents/a.json", DeepCliChangeKind.DELETED, 0))
        planner.offer(DeepCliFileChange("documents/a.json", DeepCliChangeKind.CREATED, 10))
        val plan = planner.drain(10000, force = true)
        assertNotNull(plan)
        assertEquals(DeepCliChangeKind.MODIFIED, plan.changes.single().kind)
    }

    /** Repeated modifications keep the latest. */
    @Test
    fun repeatedModificationsCoalesce() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        planner.offer(DeepCliFileChange("documents/a.json", DeepCliChangeKind.MODIFIED, 0, 10))
        planner.offer(DeepCliFileChange("documents/a.json", DeepCliChangeKind.MODIFIED, 50, 20))
        assertEquals(1, planner.pendingCount())
        val plan = planner.drain(10000, force = true)
        assertNotNull(plan)
        assertEquals(20L, plan.changes.single().sizeBytes)
        assertEquals(50L, plan.latestMs)
    }

    /** Configuration changes force a full rebuild. */
    @Test
    fun configForcesFullRebuild() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter", "swiftui"))
        planner.offer(DeepCliFileChange("lutter.json", DeepCliChangeKind.MODIFIED, 0))
        val plan = planner.drain(10000, force = true)
        assertNotNull(plan)
        assertTrue(plan.fullRebuild)
        assertEquals(listOf("flutter", "swiftui"), plan.targets)
        assertTrue(plan.summary().contains("full rebuild"))
    }

    /** Target asset changes only rebuild that target. */
    @Test
    fun targetAssetsAreScoped() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter", "swiftui"))
        assertEquals(listOf("flutter"), planner.targetsFor("assets/flutter/logo.png"))
        planner.offer(
            DeepCliFileChange("assets/flutter/logo.png", DeepCliChangeKind.MODIFIED, 0),
        )
        val plan = planner.drain(10000, force = true)
        assertNotNull(plan)
        assertEquals(listOf("flutter"), plan.targets)
        assertEquals(listOf("assets/flutter/logo.png"), plan.reasons["flutter"])
    }

    /** Ignored paths never enter the pending set. */
    @Test
    fun ignoredPathsDropped() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        assertFalse(
            planner.offer(DeepCliFileChange("build/out.bin", DeepCliChangeKind.MODIFIED, 0)),
        )
        assertFalse(
            planner.offer(DeepCliFileChange("scratch.tmp", DeepCliChangeKind.CREATED, 0)),
        )
        assertEquals(0, planner.pendingCount())
        assertEquals(2, planner.offeredCount)
    }

    /** Changes matching no rule are reported ignored. */
    @Test
    fun unmatchedChangesIgnoredInPlan() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        planner.offer(DeepCliFileChange("notes/readme.txt", DeepCliChangeKind.MODIFIED, 0))
        val plan = planner.drain(10000, force = true)
        assertNotNull(plan)
        assertTrue(plan.targets.isEmpty())
        assertEquals(listOf("notes/readme.txt"), plan.ignoredPaths)
    }

    /** Bulk offers count accepted changes and clear resets. */
    @Test
    fun offerAllAndClear() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        val accepted =
            planner.offerAll(
                listOf(
                    DeepCliFileChange("documents/a.json", DeepCliChangeKind.MODIFIED, 0),
                    DeepCliFileChange("build/x.bin", DeepCliChangeKind.MODIFIED, 0),
                ),
            )
        assertEquals(1, accepted)
        planner.clear()
        assertEquals(0, planner.pendingCount())
        assertNull(planner.dueAtMs())
    }

    /** Matching rules sort by priority. */
    @Test
    fun rulesForPriority() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        val rules = planner.rulesFor("lutter.json")
        assertEquals("config", rules.first().id)
        assertTrue(planner.rulesFor("notes/readme.txt").isEmpty())
    }

    /** Planner counters track offers and plans. */
    @Test
    fun planCounters() {
        val planner = DeepCliWatchDefaults.planner(listOf("flutter"))
        planner.offer(DeepCliFileChange("documents/a.json", DeepCliChangeKind.MODIFIED, 0))
        planner.drain(10000, force = true)
        assertEquals(1, planner.offeredCount)
        assertEquals(1, planner.planCount)
    }
}
