package dev.rotalex.lutter.analysis.multitarget

import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Descriptive statistics over measured samples.
 */
public data class SampleStats(
    val count: Int,
    val min: Double,
    val max: Double,
    val mean: Double,
    val median: Double,
    val p90: Double,
    val p95: Double,
    val p99: Double,
    val stdDev: Double,
    val sum: Double,
) {
    /**
     * Coefficient of variation, useful to judge measurement noise.
     */
    public fun coefficientOfVariation(): Double = if (mean == 0.0) 0.0 else stdDev / mean

    /**
     * Returns true when samples are stable enough to trust the median.
     */
    public fun isStable(): Boolean = count >= 5 && coefficientOfVariation() < 0.15
}

/**
 * Computes statistics; empty input yields zeros.
 */
public fun sampleStats(samples: List<Double>): SampleStats {
    if (samples.isEmpty()) return SampleStats(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    val sorted = samples.sorted()
    val sum = sorted.sum()
    val mean = sum / sorted.size
    val variance = sorted.sumOf { (it - mean) * (it - mean) } / sorted.size

    fun percentile(fraction: Double): Double {
        val rank = ceil(fraction * sorted.size).toInt().coerceIn(1, sorted.size)
        return sorted[rank - 1]
    }
    val median =
        if (sorted.size % 2 == 1) {
            sorted[sorted.size / 2]
        } else {
            (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0
        }
    return SampleStats(
        count = sorted.size,
        min = sorted.first(),
        max = sorted.last(),
        mean = mean,
        median = median,
        p90 = percentile(0.90),
        p95 = percentile(0.95),
        p99 = percentile(0.99),
        stdDev = sqrt(variance),
        sum = sum,
    )
}

/**
 * One named performance budget with a hard limit.
 */
public data class PerfBudget(
    val name: String,
    val limitMillis: Double,
    val warnRatio: Double = 0.8,
    val appliesTo: String = "",
) {
    /**
     * Classifies a measured value against this budget.
     */
    public fun classify(measuredMillis: Double): BudgetStatus =
        when {
            measuredMillis > limitMillis -> BudgetStatus.EXCEEDED
            measuredMillis > limitMillis * warnRatio -> BudgetStatus.WARNING
            else -> BudgetStatus.WITHIN
        }

    /**
     * Headroom as a fraction of the limit; negative when exceeded.
     */
    public fun headroomRatio(measuredMillis: Double): Double =
        if (limitMillis == 0.0) 0.0 else (limitMillis - measuredMillis) / limitMillis
}

/**
 * Budget classification.
 */
public enum class BudgetStatus {
    WITHIN,
    WARNING,
    EXCEEDED,
}

/**
 * Measured result for one budget.
 */
public data class BudgetResult(
    val budget: PerfBudget,
    val measuredMillis: Double,
    val status: BudgetStatus,
    val samples: SampleStats,
) {
    /**
     * One line report.
     */
    public fun line(): String =
        budget.name + ": " + formatMillis(measuredMillis) +
            " / " + formatMillis(budget.limitMillis) + " " + status.name
}

/**
 * Formats milliseconds with adaptive precision.
 */
public fun formatMillis(millis: Double): String =
    when {
        millis < 1.0 -> ((millis * 1000).toInt()).toString() + "us"
        millis < 100.0 -> (kotlin.math.round(millis * 10) / 10).toString() + "ms"
        millis < 10_000.0 -> millis.toInt().toString() + "ms"
        else -> (kotlin.math.round(millis / 100) / 10).toString() + "s"
    }

/**
 * Default budgets for incremental generation work.
 */
public object DefaultBudgets {
    /**
     * Fingerprinting a whole document.
     */
    public val fingerprint: PerfBudget = PerfBudget("fingerprint", 50.0)

    /**
     * Planning an incremental rebuild.
     */
    public val plan: PerfBudget = PerfBudget("rebuild-plan", 20.0)

    /**
     * Regenerating one screen for one target.
     */
    public val singleScreen: PerfBudget = PerfBudget("single-screen", 120.0)

    /**
     * Full generation for one target.
     */
    public val fullTarget: PerfBudget = PerfBudget("full-target", 2000.0)

    /**
     * Cache lookup path.
     */
    public val cacheLookup: PerfBudget = PerfBudget("cache-lookup", 1.0)

    /**
     * Every default budget.
     */
    public fun all(): List<PerfBudget> = listOf(fingerprint, plan, singleScreen, fullTarget, cacheLookup)
}

/**
 * Benchmark outcome for one operation.
 */
public data class BenchmarkResult(
    val name: String,
    val samplesMillis: List<Double>,
    val stats: SampleStats,
    val warmupRuns: Int,
) {
    /**
     * Median based budget result.
     */
    public fun against(budget: PerfBudget): BudgetResult =
        BudgetResult(budget, stats.median, budget.classify(stats.median), stats)
}

/**
 * Runs a benchmark with an injected nanosecond clock.
 *
 * Warmup runs are executed but not recorded. The clock is a parameter so
 * tests can script exact timings without sleeping.
 */
public fun benchmark(
    name: String,
    warmupRuns: Int = 2,
    measuredRuns: Int = 7,
    nanoClock: () -> Long,
    block: () -> Unit,
): BenchmarkResult {
    repeat(warmupRuns.coerceAtLeast(0)) { block() }
    val samples = mutableListOf<Double>()
    repeat(measuredRuns.coerceAtLeast(1)) {
        val start = nanoClock()
        block()
        val elapsed = nanoClock() - start
        samples += elapsed / 1_000_000.0
    }
    return BenchmarkResult(name, samples, sampleStats(samples), warmupRuns)
}

/**
 * Regression verdict comparing a current median with a baseline.
 */
public enum class RegressionVerdict {
    IMPROVED,
    STABLE,
    REGRESSED,
    NO_BASELINE,
}

/**
 * Compares medians with a relative tolerance and an absolute noise floor.
 */
public fun regressionVerdict(
    baselineMedianMillis: Double?,
    currentMedianMillis: Double,
    toleranceRatio: Double = 0.10,
    noiseFloorMillis: Double = 0.5,
): RegressionVerdict {
    if (baselineMedianMillis == null) return RegressionVerdict.NO_BASELINE
    val delta = currentMedianMillis - baselineMedianMillis
    if (kotlin.math.abs(delta) <= noiseFloorMillis) return RegressionVerdict.STABLE
    val ratio = if (baselineMedianMillis == 0.0) 0.0 else delta / baselineMedianMillis
    return when {
        ratio > toleranceRatio -> RegressionVerdict.REGRESSED
        ratio < -toleranceRatio -> RegressionVerdict.IMPROVED
        else -> RegressionVerdict.STABLE
    }
}

/**
 * Stored baseline medians keyed by benchmark name.
 */
public class BaselineStore {
    private val baselines = LinkedHashMap<String, Double>()

    /**
     * Records or replaces a baseline.
     */
    public fun record(
        name: String,
        medianMillis: Double,
    ) {
        baselines[name] = medianMillis
    }

    /**
     * Baseline for a name, when present.
     */
    public fun baseline(name: String): Double? = baselines[name]

    /**
     * Verdict for a fresh benchmark result.
     */
    public fun verdict(result: BenchmarkResult): RegressionVerdict =
        regressionVerdict(baselines[result.name], result.stats.median)

    /**
     * Serializes baselines as sorted name=value lines.
     */
    public fun serialize(): String =
        baselines.entries
            .sortedBy { it.key }
            .joinToString("\n") { it.key + "=" + it.value }

    /**
     * Loads baselines written by serialize, ignoring malformed lines.
     */
    public fun deserialize(text: String) {
        for (line in text.lines()) {
            val name = line.substringBefore('=', "")
            val value = line.substringAfter('=', "").toDoubleOrNull()
            if (name.isNotEmpty() && value != null) baselines[name] = value
        }
    }
}

/**
 * Operation counters for one incremental run.
 */
public data class OperationCounters(
    val unitsTotal: Int = 0,
    val unitsRebuilt: Int = 0,
    val unitsSkipped: Int = 0,
    val cacheHits: Long = 0,
    val cacheMisses: Long = 0,
    val bytesGenerated: Long = 0,
    val bytesReused: Long = 0,
    val nodesVisited: Long = 0,
) {
    /**
     * Fraction of work avoided by incrementality.
     */
    public fun workAvoidedRatio(): Double = if (unitsTotal == 0) 1.0 else unitsSkipped.toDouble() / unitsTotal

    /**
     * Fraction of output bytes served from cache.
     */
    public fun byteReuseRatio(): Double {
        val total = bytesGenerated + bytesReused
        return if (total == 0L) 0.0 else bytesReused.toDouble() / total
    }

    /**
     * Adds two counter sets.
     */
    public operator fun plus(other: OperationCounters): OperationCounters =
        OperationCounters(
            unitsTotal = unitsTotal + other.unitsTotal,
            unitsRebuilt = unitsRebuilt + other.unitsRebuilt,
            unitsSkipped = unitsSkipped + other.unitsSkipped,
            cacheHits = cacheHits + other.cacheHits,
            cacheMisses = cacheMisses + other.cacheMisses,
            bytesGenerated = bytesGenerated + other.bytesGenerated,
            bytesReused = bytesReused + other.bytesReused,
            nodesVisited = nodesVisited + other.nodesVisited,
        )
}

/**
 * Phase timing breakdown of one run.
 */
public data class PhaseTimings(
    val phases: Map<String, Double>,
) {
    /**
     * Total across phases.
     */
    public fun totalMillis(): Double = phases.values.sum()

    /**
     * Slowest phase name and value.
     */
    public fun slowest(): Pair<String, Double>? = phases.maxByOrNull { it.value }?.toPair()

    /**
     * Share of total time per phase, slowest first.
     */
    public fun shares(): List<Pair<String, Double>> {
        val total = totalMillis()
        if (total == 0.0) return emptyList()
        return phases.entries.map { it.key to it.value / total }.sortedByDescending { it.second }
    }

    /**
     * Markdown table of phases.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("| phase | ms | share |\n| --- | ---: | ---: |\n")
        for ((name, share) in shares()) {
            builder
                .append("| ")
                .append(name)
                .append(" | ")
                .append(formatMillis(phases[name] ?: 0.0))
                .append(" | ")
                .append((share * 100).toInt())
                .append("% |\n")
        }
        return builder.toString()
    }
}

/**
 * Mutable phase timer driven by an injected millisecond clock.
 */
public class PhaseTimer(
    private val clock: () -> Long,
) {
    private val accumulated = LinkedHashMap<String, Double>()
    private var currentPhase: String? = null
    private var phaseStart: Long = 0

    /**
     * Starts timing a phase, closing the previous one.
     */
    public fun begin(phase: String) {
        end()
        currentPhase = phase
        phaseStart = clock()
    }

    /**
     * Closes the current phase when one is open.
     */
    public fun end() {
        val phase = currentPhase ?: return
        accumulated[phase] = (accumulated[phase] ?: 0.0) + (clock() - phaseStart).toDouble()
        currentPhase = null
    }

    /**
     * Runs a block inside a phase.
     */
    public fun <T> measure(
        phase: String,
        block: () -> T,
    ): T {
        begin(phase)
        try {
            return block()
        } finally {
            end()
        }
    }

    /**
     * Snapshot of accumulated timings.
     */
    public fun snapshot(): PhaseTimings {
        end()
        return PhaseTimings(accumulated.toMap())
    }
}

/**
 * Full performance report for an incremental run.
 */
public data class PerfReport(
    val counters: OperationCounters,
    val timings: PhaseTimings,
    val budgetResults: List<BudgetResult>,
    val cacheStats: CacheStats,
) {
    /**
     * Returns true when no budget was exceeded.
     */
    public fun withinBudgets(): Boolean = budgetResults.none { it.status == BudgetStatus.EXCEEDED }

    /**
     * Markdown rendering of the report.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("## Performance\n\n")
        builder
            .append("- units: ")
            .append(counters.unitsRebuilt)
            .append(" rebuilt, ")
            .append(counters.unitsSkipped)
            .append(" skipped of ")
            .append(counters.unitsTotal)
            .append('\n')
        builder.append("- work avoided: ").append((counters.workAvoidedRatio() * 100).toInt()).append("%\n")
        builder.append("- cache hit ratio: ").append((cacheStats.hitRatio() * 100).toInt()).append("%\n")
        builder.append("- bytes reused: ").append((counters.byteReuseRatio() * 100).toInt()).append("%\n\n")
        builder.append(timings.toMarkdown()).append('\n')
        for (result in budgetResults) {
            builder.append("- ").append(result.line()).append('\n')
        }
        return builder.toString()
    }
}

/**
 * Estimates speedup of an incremental plan over a full rebuild.
 */
public fun estimatedSpeedup(
    plan: RebuildPlan,
    perUnitMillis: Double,
    overheadMillis: Double = 5.0,
): Double {
    val total = plan.steps.size + plan.skipped.size
    if (total == 0) return 1.0
    val full = total * perUnitMillis
    val incremental = overheadMillis + plan.steps.size * perUnitMillis
    return if (incremental <= 0.0) 1.0 else full / incremental
}
