package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for MCP rate budgeting. */
class DeepMcpRateBudgetTest {
    /** Token bucket allows bursts and refills over time. */
    @Test
    fun bucketBurstAndRefill() {
        val bucket = DeepMcpTokenBucket(capacity = 100, refillPerSecond = 10.0)
        assertTrue(bucket.tryAcquire(100, 0))
        assertFalse(bucket.tryAcquire(1, 0))
        assertEquals(100L, bucket.waitMs(1, 0))
        assertTrue(bucket.tryAcquire(10, 1000))
        assertEquals(0.0, bucket.available(1000))
    }

    /** Refill never exceeds capacity. */
    @Test
    fun bucketCapsAtCapacity() {
        val bucket = DeepMcpTokenBucket(capacity = 50, refillPerSecond = 100.0)
        assertEquals(50.0, bucket.available(100000))
        bucket.tryAcquire(50, 100000)
        bucket.reset(100000)
        assertEquals(50.0, bucket.available(100000))
    }

    /** Allowed calls consume budget and record calls. */
    @Test
    fun authorizeConsumes() {
        val budget = DeepMcpRateDefaults.budget(capacity = 1000)
        val decision = budget.authorize("generate_code", 2, 0)
        assertTrue(decision.allowed)
        assertEquals(50, decision.costTokens)
        assertEquals(1, budget.callsInWindow("generate_code", 0))
        assertEquals(29, budget.remainingCalls("generate_code", 0))
    }

    /** Item counts above the tool maximum are denied. */
    @Test
    fun itemLimitDenied() {
        val budget = DeepMcpRateDefaults.budget()
        val decision = budget.authorize("generate_code", 500, 0)
        assertFalse(decision.allowed)
        assertTrue(decision.reason.contains("at most"))
        assertEquals(0, budget.callsInWindow("generate_code", 0))
    }

    /** Sliding window limits deny with a retry delay. */
    @Test
    fun windowLimitDenied() {
        val budget =
            DeepMcpRateBudget(
                bucket = DeepMcpTokenBucket(10000, 1000.0),
                costs = listOf(DeepMcpToolCost("ping", 1, 0, 10, 2)),
                windowMs = 10000,
            )
        assertTrue(budget.authorize("ping", 0, 0).allowed)
        assertTrue(budget.authorize("ping", 0, 1000).allowed)
        val denied = budget.authorize("ping", 0, 2000)
        assertFalse(denied.allowed)
        assertEquals(8000L, denied.retryAfterMs)
        assertTrue(budget.authorize("ping", 0, 10001).allowed)
    }

    /** Bucket exhaustion denies with a wait estimate. */
    @Test
    fun bucketExhaustionDenied() {
        val budget = DeepMcpRateDefaults.budget(capacity = 60, refillPerSecond = 10.0)
        assertTrue(budget.authorize("generate_code", 0, 0).allowed)
        val denied = budget.authorize("generate_code", 2, 0)
        assertFalse(denied.allowed)
        assertEquals(3000L, denied.retryAfterMs)
        assertTrue(budget.authorize("generate_code", 2, 3000).allowed)
    }

    /** Unknown tools fall back to the default cost model. */
    @Test
    fun unknownToolUsesDefault() {
        val budget = DeepMcpRateDefaults.budget()
        assertEquals(13, budget.estimateCost("mystery_tool", 3))
        assertTrue(budget.authorize("mystery_tool", 1, 0).allowed)
    }

    /** Denied calls do not consume window slots. */
    @Test
    fun deniedCallsDoNotConsume() {
        val budget = DeepMcpRateDefaults.budget(capacity = 10, refillPerSecond = 0.0)
        assertFalse(budget.authorize("generate_code", 0, 0).allowed)
        assertEquals(0, budget.callsInWindow("generate_code", 0))
        assertTrue(budget.authorize("list_targets", 0, 0).allowed)
    }

    /** Reset clears calls and refills the bucket. */
    @Test
    fun resetClears() {
        val budget = DeepMcpRateDefaults.budget(capacity = 100)
        budget.authorize("generate_code", 0, 0)
        budget.reset(5000)
        assertEquals(0, budget.callsInWindow("generate_code", 5000))
        assertEquals(100.0, budget.bucket.available(5000))
    }

    /** Default costs cover the known tool surface. */
    @Test
    fun defaultCostsCoverTools() {
        val tools = DeepMcpRateDefaults.costs.map { it.tool }
        assertTrue(tools.contains("generate_code"))
        assertTrue(tools.contains("list_documents"))
        assertEquals(tools.size, tools.distinct().size)
        assertTrue(DeepMcpRateDefaults.costs.all { it.baseTokens > 0 })
    }
}
