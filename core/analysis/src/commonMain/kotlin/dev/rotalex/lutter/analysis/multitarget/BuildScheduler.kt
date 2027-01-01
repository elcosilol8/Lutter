package dev.rotalex.lutter.analysis.multitarget

/**
 * One scheduled build task with an estimated cost.
 */
public data class BuildTask(
    val unitId: String,
    val estimatedMillis: Double,
    val dependencies: Set<String> = emptySet(),
)

/**
 * Assignment of a task to a worker with start and end times.
 */
public data class TaskAssignment(
    val unitId: String,
    val worker: Int,
    val startMillis: Double,
    val endMillis: Double,
) {
    /**
     * Task duration.
     */
    public fun durationMillis(): Double = endMillis - startMillis
}

/**
 * Simulated parallel schedule.
 */
public data class BuildSchedule(
    val assignments: List<TaskAssignment>,
    val workers: Int,
) {
    /**
     * Total wall time of the schedule.
     */
    public fun makespanMillis(): Double = assignments.maxOfOrNull { it.endMillis } ?: 0.0

    /**
     * Busy time per worker.
     */
    public fun busyMillisByWorker(): Map<Int, Double> =
        assignments.groupBy { it.worker }.mapValues { entry -> entry.value.sumOf { it.durationMillis() } }

    /**
     * Worker utilization between zero and one.
     */
    public fun utilization(): Double {
        val makespan = makespanMillis()
        if (makespan == 0.0 || workers == 0) return 0.0
        val busy = assignments.sumOf { it.durationMillis() }
        return busy / (makespan * workers)
    }

    /**
     * Idle gaps per worker inside the makespan.
     */
    public fun idleMillisByWorker(): Map<Int, Double> {
        val makespan = makespanMillis()
        val busy = busyMillisByWorker()
        return (0 until workers).associateWith { worker -> makespan - (busy[worker] ?: 0.0) }
    }
}

/**
 * List scheduling simulation: ready tasks go to the earliest free worker,
 * longest downstream path first so critical work starts early.
 */
public object BuildScheduler {
    /**
     * Schedules tasks on a fixed worker count.
     */
    public fun schedule(
        tasks: List<BuildTask>,
        workers: Int,
    ): BuildSchedule {
        val safeWorkers = workers.coerceAtLeast(1)
        val byId = tasks.associateBy { it.unitId }
        val downstream = HashMap<String, Double>()

        fun longestDownstream(
            unitId: String,
            seen: Set<String>,
        ): Double {
            downstream[unitId]?.let { return it }
            if (unitId in seen) return 0.0
            val task = byId[unitId] ?: return 0.0
            val dependents = tasks.filter { unitId in it.dependencies }
            val tail = dependents.maxOfOrNull { longestDownstream(it.unitId, seen + unitId) } ?: 0.0
            val total = task.estimatedMillis + tail
            downstream[unitId] = total
            return total
        }
        for (task in tasks) longestDownstream(task.unitId, emptySet())
        val finishedAt = HashMap<String, Double>()
        val workerFreeAt = DoubleArray(safeWorkers)
        val assignments = mutableListOf<TaskAssignment>()
        val remaining = tasks.toMutableList()
        var guard = 0
        while (remaining.isNotEmpty()) {
            guard++
            if (guard > tasks.size * 4 + 16) break
            val ready =
                remaining.filter { task ->
                    task.dependencies.all { it in finishedAt || it !in byId }
                }
            if (ready.isEmpty()) {
                val fallback = remaining.sortedBy { it.unitId }
                for (task in fallback) {
                    assignments += assign(task, workerFreeAt, finishedAt)
                }
                break
            }
            val next =
                ready.maxWithOrNull(
                    compareBy<BuildTask> { downstream[it.unitId] ?: 0.0 }.thenBy { it.unitId },
                ) ?: break
            assignments += assign(next, workerFreeAt, finishedAt)
            remaining.remove(next)
        }
        return BuildSchedule(assignments.sortedBy { it.startMillis }, safeWorkers)
    }

    private fun assign(
        task: BuildTask,
        workerFreeAt: DoubleArray,
        finishedAt: MutableMap<String, Double>,
    ): TaskAssignment {
        val dependencyReadyAt = task.dependencies.mapNotNull { finishedAt[it] }.maxOrNull() ?: 0.0
        var bestWorker = 0
        var bestStart = Double.MAX_VALUE
        for (worker in workerFreeAt.indices) {
            val start = maxOf(workerFreeAt[worker], dependencyReadyAt)
            if (start < bestStart) {
                bestStart = start
                bestWorker = worker
            }
        }
        val end = bestStart + task.estimatedMillis
        workerFreeAt[bestWorker] = end
        finishedAt[task.unitId] = end
        return TaskAssignment(task.unitId, bestWorker, bestStart, end)
    }

    /**
     * Builds tasks from a rebuild plan with a per kind cost model.
     */
    public fun tasksFromPlan(
        plan: RebuildPlan,
        fingerprint: DocumentFingerprint,
        costModel: (BuildUnit) -> Double = { unit -> 2.0 + unit.sizeBytes / 500.0 },
    ): List<BuildTask> {
        val planned = plan.steps.map { it.unitId }.toSet()
        return plan.steps.map { step ->
            val unit = fingerprint.units[step.unitId]
            BuildTask(
                unitId = step.unitId,
                estimatedMillis = if (unit == null) 1.0 else costModel(unit),
                dependencies = unit?.dependencies?.filter { it in planned }?.toSet() ?: emptySet(),
            )
        }
    }

    /**
     * Worker count sweep: makespan for each candidate parallelism.
     */
    public fun sweepWorkers(
        tasks: List<BuildTask>,
        candidates: List<Int>,
    ): Map<Int, Double> = candidates.associateWith { workers -> schedule(tasks, workers).makespanMillis() }

    /**
     * Smallest worker count within a ratio of the best makespan.
     */
    public fun recommendedWorkers(
        tasks: List<BuildTask>,
        maxWorkers: Int = 16,
        toleranceRatio: Double = 0.05,
    ): Int {
        if (tasks.isEmpty()) return 1
        val sweep = sweepWorkers(tasks, (1..maxWorkers).toList())
        val best = sweep.values.minOrNull() ?: return 1
        return sweep.entries
            .sortedBy { it.key }
            .firstOrNull { it.value <= best * (1.0 + toleranceRatio) }
            ?.key ?: maxWorkers
    }
}

/**
 * Historical task durations used to refine cost estimates.
 */
public class DurationHistory {
    private val samples = LinkedHashMap<String, MutableList<Double>>()

    /**
     * Records an observed duration for a unit kind key.
     */
    public fun record(
        key: String,
        millis: Double,
    ) {
        val list = samples.getOrPut(key) { mutableListOf() }
        list += millis
        while (list.size > 50) list.removeAt(0)
    }

    /**
     * Median estimate for a key, or the fallback when unseen.
     */
    public fun estimate(
        key: String,
        fallback: Double,
    ): Double {
        val list = samples[key] ?: return fallback
        if (list.isEmpty()) return fallback
        return sampleStats(list).median
    }

    /**
     * Keys with recorded history.
     */
    public fun keys(): Set<String> = samples.keys.toSet()
}
