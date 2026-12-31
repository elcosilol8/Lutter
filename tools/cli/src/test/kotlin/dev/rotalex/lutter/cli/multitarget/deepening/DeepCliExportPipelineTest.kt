package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the export pipeline planner. */
class DeepCliExportPipelineTest {
    /** Step declarations pass structural validation. */
    @Test
    fun catalogValid() {
        assertTrue(DeepCliExportCatalog.validate().isEmpty(), DeepCliExportCatalog.validate().joinToString())
        assertNull(DeepCliExportCatalog.findCycle())
    }

    /** Pipeline declares the expected number of steps. */
    @Test
    fun stepCount() {
        assertEquals(26, DeepCliExportCatalog.steps.size)
        assertEquals(
            26,
            DeepCliExportCatalog.steps
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Plan order respects every dependency. */
    @Test
    fun planOrdersDependencies() {
        val plan = DeepCliExportCatalog.plan()
        val position = plan.stepIds().withIndex().associate { it.value to it.index }
        for (step in plan.steps) {
            for (dep in step.dependsOn) {
                assertTrue(position.getValue(dep) < position.getValue(step.id))
            }
        }
        assertEquals(26, plan.steps.size)
    }

    /** Waves contain dependencies in earlier waves. */
    @Test
    fun wavesRespectDepth() {
        val plan = DeepCliExportCatalog.plan()
        val waveOf = mutableMapOf<String, Int>()
        plan.waves.forEachIndexed { index, wave -> wave.forEach { waveOf[it.id] = index } }
        for (step in plan.steps) {
            for (dep in step.dependsOn) {
                assertTrue(waveOf.getValue(dep) < waveOf.getValue(step.id))
            }
        }
    }

    /** Estimates are consistent with the steps. */
    @Test
    fun estimatesConsistent() {
        val plan = DeepCliExportCatalog.plan()
        assertEquals(plan.steps.sumOf { it.estimateMs }, plan.totalEstimateMs)
        assertTrue(plan.parallelEstimateMs <= plan.totalEstimateMs)
        assertTrue(plan.criticalPathMs <= plan.totalEstimateMs)
        assertEquals(plan.criticalPath.sumOf { it.estimateMs }, plan.criticalPathMs)
    }

    /** Critical path steps depend on their predecessor. */
    @Test
    fun criticalPathIsChain() {
        val plan = DeepCliExportCatalog.plan()
        for (index in 1 until plan.criticalPath.size) {
            assertTrue(plan.criticalPath[index - 1].id in plan.criticalPath[index].dependsOn)
        }
    }

    /** Skipping and optional filtering shrink the plan. */
    @Test
    fun skipAndOptional() {
        val full = DeepCliExportCatalog.plan()
        val reduced = DeepCliExportCatalog.plan(includeOptional = false)
        assertTrue(reduced.steps.size <= full.steps.size)
        assertTrue(reduced.steps.none { it.optional })
        val skipped = DeepCliExportCatalog.plan(skip = setOf("load-config"))
        assertTrue("load-config" in skipped.skipped)
        assertTrue(skipped.steps.none { it.id == "load-config" })
    }

    /** Prerequisite and dependent closures agree. */
    @Test
    fun prerequisitesAndDependents() {
        val prereqs = DeepCliExportCatalog.prerequisites("notify-complete")
        assertTrue(prereqs.isNotEmpty())
        for (prereq in prereqs) {
            assertTrue("notify-complete" in DeepCliExportCatalog.dependents(prereq))
        }
        assertTrue(DeepCliExportCatalog.prerequisites("load-config").isEmpty())
    }

    /** Progress tracking moves steps from ready to done. */
    @Test
    fun progressLifecycle() {
        val plan = DeepCliExportCatalog.plan()
        val progress = DeepCliExportProgress(plan)
        assertTrue(progress.readySteps().isNotEmpty())
        assertFalse(progress.isComplete())
        var guard = 0
        while (!progress.isComplete() && guard < plan.steps.size + 2) {
            val ready = progress.readySteps()
            assertTrue(ready.isNotEmpty())
            assertTrue(progress.markDone(ready.first().id))
            guard++
        }
        assertTrue(progress.succeeded())
        assertEquals(1.0, progress.percentComplete())
        assertEquals(0, progress.remainingEstimateMs())
    }

    /** Failing a step blocks its dependents. */
    @Test
    fun failureBlocksDependents() {
        val plan = DeepCliExportCatalog.plan()
        val progress = DeepCliExportProgress(plan)
        val blocked = progress.markFailed("load-config")
        assertEquals(DeepCliExportCatalog.failureImpact("load-config"), blocked.toSet())
        assertEquals("failed", progress.statusOf("load-config"))
        if (blocked.isNotEmpty()) assertEquals("blocked", progress.statusOf(blocked.first()))
        assertEquals("unknown", progress.statusOf("no-such-step"))
    }

    /** Rendered plan mentions waves and steps. */
    @Test
    fun renderMentionsSteps() {
        val rendered = DeepCliExportCatalog.plan().render()
        assertTrue(rendered.contains("Wave 1"))
        assertTrue(rendered.contains("load-config"))
        assertTrue(rendered.contains("Critical path"))
    }

    /** Target filtering only keeps applicable steps. */
    @Test
    fun targetFiltering() {
        for (target in DeepCliExportCatalog.knownTargets()) {
            val plan = DeepCliExportCatalog.plan(target = target)
            assertTrue(plan.steps.all { it.appliesTo(target) })
        }
        assertTrue(DeepCliExportCatalog.totalEstimateMs() > 0)
    }
}
