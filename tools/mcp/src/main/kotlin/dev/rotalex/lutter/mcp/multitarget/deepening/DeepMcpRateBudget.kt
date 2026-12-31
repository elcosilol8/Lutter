package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Rate and cost budgeting for multi-target MCP tools.
 *
 * Generate-only tools still cost time and context. A token bucket bounds burst cost, per
 * tool sliding windows bound call frequency, and every denial carries a retry delay the
 * client can honor.
 *
 * Cost model for one MCP tool.
 */
public data class DeepMcpToolCost(
    /** Tool name. */
    val tool: String,
    /** Fixed cost of one call in budget tokens. */
    val baseTokens: Int,
    /** Extra cost per requested item. */
    val perItemTokens: Int,
    /** Maximum items accepted in one call. */
    val maxItems: Int,
    /** Maximum calls inside the sliding window. */
    val maxCallsPerWindow: Int,
) {
    /** Cost of a call requesting the given item count. */
    public fun costFor(itemCount: Int): Int = baseTokens + perItemTokens * itemCount.coerceAtLeast(0)
}

/** Outcome of a rate budget authorization check. */
public data class DeepMcpRateDecision(
    /** True when the call may proceed. */
    val allowed: Boolean,
    /** Budget tokens the call costs or would have cost. */
    val costTokens: Int,
    /** Milliseconds to wait before retrying; 0 when allowed. */
    val retryAfterMs: Long,
    /** Human readable explanation. */
    val reason: String,
)

/**
 * Classic token bucket with injected time.
 *
 * Tokens refill continuously at a fixed rate up to capacity, which
 * allows short bursts while bounding sustained cost.
 */
public class DeepMcpTokenBucket(
    /** Maximum tokens the bucket can hold. */
    public val capacity: Int,
    /** Tokens refilled per second. */
    public val refillPerSecond: Double,
    startMs: Long = 0L,
) {
    private var tokens: Double = capacity.toDouble()
    private var lastRefillMs: Long = startMs

    /** Tokens available at the given time. */
    public fun available(nowMs: Long): Double {
        refill(nowMs)
        return tokens
    }

    /** Consumes tokens when enough are available. */
    public fun tryAcquire(
        cost: Int,
        nowMs: Long,
    ): Boolean {
        refill(nowMs)
        if (cost <= 0) return true
        if (tokens < cost.toDouble()) return false
        tokens -= cost.toDouble()
        return true
    }

    /** Milliseconds until the cost becomes affordable; 0 when it already is. */
    public fun waitMs(
        cost: Int,
        nowMs: Long,
    ): Long {
        refill(nowMs)
        if (cost > capacity) return Long.MAX_VALUE
        val missing = cost.toDouble() - tokens
        if (missing <= 0.0) return 0L
        if (refillPerSecond <= 0.0) return Long.MAX_VALUE
        return kotlin.math.ceil(missing / refillPerSecond * 1000.0).toLong()
    }

    /** Restores the bucket to full capacity. */
    public fun reset(nowMs: Long) {
        tokens = capacity.toDouble()
        lastRefillMs = nowMs
    }

    private fun refill(nowMs: Long) {
        if (nowMs <= lastRefillMs) return
        val elapsedSeconds = (nowMs - lastRefillMs).toDouble() / 1000.0
        tokens =
            (tokens + elapsedSeconds * refillPerSecond)
                .coerceAtMost(capacity.toDouble())
        lastRefillMs = nowMs
    }
}

/**
 * Combined rate budget: token bucket plus per tool sliding windows.
 *
 * Authorization consumes budget only when the call is allowed, so a
 * denied call never makes the next denial worse. Item counts above a
 * tool maximum are denied with the limit in the reason.
 */
public class DeepMcpRateBudget(
    /** Shared token bucket across tools. */
    public val bucket: DeepMcpTokenBucket,
    /** Cost models by tool name. */
    public val costs: List<DeepMcpToolCost>,
    /** Sliding window length in milliseconds. */
    public val windowMs: Long = 60000L,
    /** Cost applied to tools without a declared model. */
    public val defaultCost: DeepMcpToolCost =
        DeepMcpToolCost(
            tool = "default",
            baseTokens = 10,
            perItemTokens = 1,
            maxItems = 100,
            maxCallsPerWindow = 60,
        ),
) {
    private val callTimes = mutableMapOf<String, MutableList<Long>>()

    /** Cost model for a tool, falling back to the default model. */
    public fun costModel(tool: String): DeepMcpToolCost = costs.firstOrNull { it.tool == tool } ?: defaultCost

    /** Estimated budget cost of a call. */
    public fun estimateCost(
        tool: String,
        itemCount: Int,
    ): Int = costModel(tool).costFor(itemCount)

    /** Calls recorded for a tool inside the current window. */
    public fun callsInWindow(
        tool: String,
        nowMs: Long,
    ): Int {
        prune(tool, nowMs)
        return callTimes[tool]?.size ?: 0
    }

    /** Calls still allowed for a tool inside the current window. */
    public fun remainingCalls(
        tool: String,
        nowMs: Long,
    ): Int =
        (costModel(tool).maxCallsPerWindow - callsInWindow(tool, nowMs))
            .coerceAtLeast(0)

    /**
     * Authorizes one call, consuming budget when allowed.
     *
     * Checks run cheapest first: item limit, sliding window, then the
     * token bucket. Denials report when a retry can succeed.
     */
    public fun authorize(
        tool: String,
        itemCount: Int,
        nowMs: Long,
    ): DeepMcpRateDecision {
        val model = costModel(tool)
        val cost = model.costFor(itemCount)
        if (itemCount > model.maxItems) {
            return DeepMcpRateDecision(
                allowed = false,
                costTokens = cost,
                retryAfterMs = 0L,
                reason =
                    "Tool " + tool + " accepts at most " + model.maxItems +
                        " items per call; requested " + itemCount,
            )
        }
        prune(tool, nowMs)
        val times = callTimes.getOrPut(tool) { mutableListOf() }
        if (times.size >= model.maxCallsPerWindow) {
            val oldest = times.minOrNull() ?: nowMs
            val retryAfter = (oldest + windowMs - nowMs).coerceAtLeast(1L)
            return DeepMcpRateDecision(
                allowed = false,
                costTokens = cost,
                retryAfterMs = retryAfter,
                reason =
                    "Tool " + tool + " reached " + model.maxCallsPerWindow +
                        " calls per window",
            )
        }
        if (!bucket.tryAcquire(cost, nowMs)) {
            return DeepMcpRateDecision(
                allowed = false,
                costTokens = cost,
                retryAfterMs = bucket.waitMs(cost, nowMs),
                reason = "Rate budget exhausted for tool " + tool,
            )
        }
        times += nowMs
        return DeepMcpRateDecision(
            allowed = true,
            costTokens = cost,
            retryAfterMs = 0L,
            reason = "Allowed",
        )
    }

    /** Clears recorded calls and refills the bucket. */
    public fun reset(nowMs: Long) {
        callTimes.clear()
        bucket.reset(nowMs)
    }

    private fun prune(
        tool: String,
        nowMs: Long,
    ) {
        val times = callTimes[tool] ?: return
        val cutoff = nowMs - windowMs
        times.removeAll { it <= cutoff }
        if (times.isEmpty()) callTimes.remove(tool)
    }
}

/** Default cost models for the multi-target MCP tool surface. */
public object DeepMcpRateDefaults {
    /** Cost model per known tool, cheapest reads first. */
    public val costs: List<DeepMcpToolCost> =
        listOf(
            DeepMcpToolCost("list_targets", 2, 0, 20, 120),
            DeepMcpToolCost("describe_target", 3, 0, 20, 120),
            DeepMcpToolCost("list_documents", 4, 1, 100, 120),
            DeepMcpToolCost("list_screens", 4, 1, 100, 120),
            DeepMcpToolCost("list_kinds", 4, 1, 200, 60),
            DeepMcpToolCost("explain_diagnostic", 3, 0, 50, 120),
            DeepMcpToolCost("document_stats", 6, 1, 100, 60),
            DeepMcpToolCost("search_nodes", 8, 1, 200, 60),
            DeepMcpToolCost("read_document", 12, 2, 50, 60),
            DeepMcpToolCost("validate_document", 15, 2, 50, 60),
            DeepMcpToolCost("diagnose_document", 18, 2, 50, 30),
            DeepMcpToolCost("generate_code", 40, 5, 50, 30),
            DeepMcpToolCost("generate_all_targets", 120, 10, 20, 10),
            DeepMcpToolCost("export_bundle", 90, 8, 20, 10),
        )

    /** Budget with default costs and a one minute window. */
    public fun budget(
        capacity: Int = 1000,
        refillPerSecond: Double = 20.0,
        startMs: Long = 0L,
    ): DeepMcpRateBudget =
        DeepMcpRateBudget(
            bucket = DeepMcpTokenBucket(capacity, refillPerSecond, startMs),
            costs = costs,
        )
}
