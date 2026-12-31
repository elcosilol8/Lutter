package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Watch mode change coalescing and rebuild planning for the CLI.
 *
 * File system events arrive in bursts and editors save through temporary files. The
 * planner coalesces events per path, applies ignore rules, debounces with a maximum wait
 * cap and maps surviving changes to the targets that must regenerate.
 *
 * Kind of file system change observed by watch mode.
 */
public enum class DeepCliChangeKind {
    /** File appeared. */
    CREATED,

    /** File content changed. */
    MODIFIED,

    /** File disappeared. */
    DELETED,

    /** File moved; the change carries the new path. */
    RENAMED,
}

/** One observed file change. */
public data class DeepCliFileChange(
    /** Project relative path with forward slashes. */
    val path: String,
    /** Change kind. */
    val kind: DeepCliChangeKind,
    /** Observation time in milliseconds from any monotonic clock. */
    val atMs: Long,
    /** File size after the change, or 0 when unknown or deleted. */
    val sizeBytes: Long = 0L,
)

/** Rule mapping path patterns to affected generation targets. */
public data class DeepCliWatchRule(
    /** Stable rule identifier. */
    val id: String,
    /** Glob patterns matched against project relative paths. */
    val patterns: List<String>,
    /** Target slugs affected by matching changes; empty means all. */
    val targets: List<String>,
    /** True when matching changes force a full rebuild. */
    val fullRebuild: Boolean = false,
    /** Higher priority rules explain a change first. */
    val priority: Int = 0,
)

/** Coalesced rebuild decision produced by the watch planner. */
public data class DeepCliRebuildPlan(
    /** Target slugs to regenerate, sorted. */
    val targets: List<String>,
    /** Paths that caused each target to rebuild. */
    val reasons: Map<String, List<String>>,
    /** Surviving changes after coalescing, sorted by path. */
    val changes: List<DeepCliFileChange>,
    /** Paths ignored by rules or because they cancelled out. */
    val ignoredPaths: List<String>,
    /** True when a full rebuild of every target is required. */
    val fullRebuild: Boolean,
    /** Earliest surviving change time. */
    val earliestMs: Long,
    /** Latest surviving change time. */
    val latestMs: Long,
) {
    /** One line summary for watch output. */
    public fun summary(): String {
        val scope =
            if (fullRebuild) {
                "full rebuild"
            } else {
                "rebuild " + targets.joinToString(", ")
            }
        return scope + " (" + DeepCliText.pluralize(changes.size, "change") + ")"
    }
}

/**
 * Debouncing watch planner with per path coalescing.
 *
 * Time is injected through change timestamps and drain calls, so the
 * planner is fully deterministic in tests. A burst becomes due after
 * the debounce quiet period, but never later than the maximum wait
 * after the first pending change, which bounds latency during long
 * save storms.
 */
public class DeepCliWatchPlanner(
    /** Rules mapping paths to targets. */
    public val rules: List<DeepCliWatchRule>,
    /** All target slugs known to the project. */
    public val allTargets: List<String>,
    /** Quiet period before a burst is planned. */
    public val debounceMs: Long = 250L,
    /** Maximum delay from the first pending change. */
    public val maxWaitMs: Long = 2000L,
    /** Ignore patterns in ignore file syntax. */
    public val ignorePatterns: List<String> = emptyList(),
) {
    private val pending = linkedMapOf<String, DeepCliFileChange>()
    private var firstPendingMs: Long? = null
    private var lastPendingMs: Long? = null

    /** Total changes offered since creation. */
    public var offeredCount: Int = 0
        private set

    /** Total plans produced since creation. */
    public var planCount: Int = 0
        private set

    /** Changes currently waiting for the debounce window. */
    public fun pendingCount(): Int = pending.size

    /** Paths currently pending, sorted. */
    public fun pendingPaths(): List<String> = pending.keys.sorted()

    /**
     * Offers one change, coalescing with any pending change for the path.
     *
     * Created then deleted cancels out, deleted then created becomes a
     * modification, and repeated modifications keep the latest timestamp
     * and size. Ignored paths never enter the pending set.
     */
    public fun offer(change: DeepCliFileChange): Boolean {
        offeredCount++
        val normalized = change.copy(path = DeepCliGlob.normalizePath(change.path))
        if (DeepCliGlob.isIgnored(ignorePatterns, normalized.path, false)) {
            return false
        }
        val existing = pending[normalized.path]
        val merged = merge(existing, normalized)
        if (merged == null) {
            pending.remove(normalized.path)
        } else {
            pending[normalized.path] = merged
        }
        if (pending.isEmpty()) {
            firstPendingMs = null
            lastPendingMs = null
        } else {
            if (firstPendingMs == null) firstPendingMs = normalized.atMs
            lastPendingMs = maxOf(lastPendingMs ?: normalized.atMs, normalized.atMs)
        }
        return true
    }

    /** Offers several changes in order; returns how many were accepted. */
    public fun offerAll(changes: List<DeepCliFileChange>): Int = changes.count { offer(it) }

    private fun merge(
        existing: DeepCliFileChange?,
        next: DeepCliFileChange,
    ): DeepCliFileChange? {
        if (existing == null) return next
        return when {
            existing.kind == DeepCliChangeKind.CREATED &&
                next.kind == DeepCliChangeKind.DELETED -> {
                null
            }

            existing.kind == DeepCliChangeKind.CREATED -> {
                next.copy(kind = DeepCliChangeKind.CREATED)
            }

            existing.kind == DeepCliChangeKind.DELETED &&
                next.kind == DeepCliChangeKind.CREATED -> {
                next.copy(kind = DeepCliChangeKind.MODIFIED)
            }

            next.kind == DeepCliChangeKind.RENAMED -> {
                next.copy(kind = DeepCliChangeKind.MODIFIED)
            }

            else -> {
                next
            }
        }
    }

    /** Time at which the pending burst becomes due, or null when idle. */
    public fun dueAtMs(): Long? {
        val first = firstPendingMs ?: return null
        val last = lastPendingMs ?: first
        return minOf(last + debounceMs, first + maxWaitMs)
    }

    /** True when a burst is pending and its debounce window has elapsed. */
    public fun isDue(nowMs: Long): Boolean {
        val due = dueAtMs() ?: return false
        return nowMs >= due
    }

    /**
     * Produces a rebuild plan when due, or immediately when forced.
     *
     * Returns null when nothing is pending or the burst is still inside
     * its debounce window. Changes matching no rule are reported as
     * ignored instead of triggering work.
     */
    public fun drain(
        nowMs: Long,
        force: Boolean = false,
    ): DeepCliRebuildPlan? {
        if (pending.isEmpty()) return null
        if (!force && !isDue(nowMs)) return null
        val changes = pending.values.sortedBy { it.path }
        pending.clear()
        firstPendingMs = null
        lastPendingMs = null
        val reasons = mutableMapOf<String, MutableList<String>>()
        val ignored = mutableListOf<String>()
        var fullRebuild = false
        val orderedRules = rules.sortedByDescending { it.priority }
        for (change in changes) {
            val matching =
                orderedRules.filter { rule ->
                    rule.patterns.any { DeepCliGlob.matches(it, change.path) }
                }
            if (matching.isEmpty()) {
                ignored += change.path
                continue
            }
            if (matching.any { it.fullRebuild }) fullRebuild = true
            val affected =
                matching
                    .flatMap { rule -> rule.targets.ifEmpty { allTargets } }
                    .distinct()
            for (target in affected) {
                reasons.getOrPut(target) { mutableListOf() } += change.path
            }
        }
        val targets =
            if (fullRebuild) {
                allTargets.sorted()
            } else {
                reasons.keys.sorted()
            }
        if (fullRebuild) {
            for (target in targets) {
                if (target !in reasons) reasons[target] = mutableListOf()
            }
        }
        planCount++
        return DeepCliRebuildPlan(
            targets = targets,
            reasons = reasons.mapValues { it.value.distinct().sorted() },
            changes = changes,
            ignoredPaths = ignored.sorted(),
            fullRebuild = fullRebuild,
            earliestMs = changes.minOf { it.atMs },
            latestMs = changes.maxOf { it.atMs },
        )
    }

    /** Discards pending changes without planning. */
    public fun clear() {
        pending.clear()
        firstPendingMs = null
        lastPendingMs = null
    }

    /** Rules matching a path, highest priority first. */
    public fun rulesFor(path: String): List<DeepCliWatchRule> {
        val normalized = DeepCliGlob.normalizePath(path)
        return rules
            .filter { rule -> rule.patterns.any { DeepCliGlob.matches(it, normalized) } }
            .sortedByDescending { it.priority }
    }

    /** Targets a single path would rebuild, ignoring debounce. */
    public fun targetsFor(path: String): List<String> {
        val matching = rulesFor(path)
        if (matching.any { it.fullRebuild }) return allTargets.sorted()
        return matching
            .flatMap { rule -> rule.targets.ifEmpty { allTargets } }
            .distinct()
            .sorted()
    }
}

/** Default watch rules for a multi-target project layout. */
public object DeepCliWatchDefaults {
    /** Ignore patterns for generated output and tool state. */
    public val ignorePatterns: List<String> =
        listOf(
            "build/",
            ".gradle/",
            ".lutter/",
            "*.tmp",
            "*.log",
            ".DS_Store",
        )

    /**
     * Rules for the conventional project layout.
     *
     * Configuration changes rebuild everything, documents and tokens
     * rebuild every target, and target specific asset folders only
     * rebuild their own target.
     */
    public fun rules(allTargets: List<String>): List<DeepCliWatchRule> {
        val rules = mutableListOf<DeepCliWatchRule>()
        rules +=
            DeepCliWatchRule(
                id = "config",
                patterns = listOf("lutter.json", "lutter.toml", ".lutterrc"),
                targets = emptyList(),
                fullRebuild = true,
                priority = 100,
            )
        rules +=
            DeepCliWatchRule(
                id = "documents",
                patterns = listOf("documents/**/*.json", "screens/**/*.json", "*.lutter.json"),
                targets = emptyList(),
                priority = 80,
            )
        rules +=
            DeepCliWatchRule(
                id = "tokens",
                patterns = listOf("tokens/**/*.json", "design/**/*.json"),
                targets = emptyList(),
                priority = 70,
            )
        rules +=
            DeepCliWatchRule(
                id = "components",
                patterns = listOf("components/**/*.json"),
                targets = emptyList(),
                priority = 60,
            )
        for (target in allTargets) {
            rules +=
                DeepCliWatchRule(
                    id = "assets-" + target,
                    patterns = listOf("assets/" + target + "/**", "overrides/" + target + "/**"),
                    targets = listOf(target),
                    priority = 50,
                )
        }
        rules +=
            DeepCliWatchRule(
                id = "shared-assets",
                patterns = listOf("assets/shared/**"),
                targets = emptyList(),
                priority = 40,
            )
        return rules
    }

    /** Planner with default rules and ignore patterns for the targets. */
    public fun planner(
        allTargets: List<String>,
        debounceMs: Long = 250L,
        maxWaitMs: Long = 2000L,
    ): DeepCliWatchPlanner =
        DeepCliWatchPlanner(
            rules = rules(allTargets),
            allTargets = allTargets,
            debounceMs = debounceMs,
            maxWaitMs = maxWaitMs,
            ignorePatterns = ignorePatterns,
        )
}
