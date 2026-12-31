package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Export pipeline planning for the multi-target CLI.
 *
 * Generation, formatting, checking and bundling are declared as a dependency graph so the
 * CLI can schedule waves, explain the critical path and predict what a failure blocks.
 *
 * One step of the export pipeline.
 */
public data class DeepCliExportStep(
    /** Stable kebab-case step identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** What the step does and why. */
    val description: String,
    /** Step ids that must finish first. */
    val dependsOn: List<String>,
    /** Target slugs the step applies to; empty means all. */
    val targets: List<String>,
    /** Estimated duration in milliseconds. */
    val estimateMs: Int,
    /** True when the step can be skipped safely. */
    val optional: Boolean,
    /** True when a failed step may be retried. */
    val retryable: Boolean,
    /** Shared resource that serializes steps; blank means none. */
    val resource: String,
    /** Named inputs the step consumes. */
    val inputs: List<String>,
    /** Named outputs the step produces. */
    val outputs: List<String>,
) {
    /** True when the step applies to the given target slug. */
    public fun appliesTo(target: String?): Boolean = target == null || targets.isEmpty() || target in targets
}

/**
 * A concrete execution plan for the export pipeline.
 *
 * Steps are topologically ordered; waves group steps that may run in parallel once earlier
 * waves finish.
 */
public data class DeepCliExportPlan(
    /** Steps in execution order. */
    val steps: List<DeepCliExportStep>,
    /** Parallel waves in order. */
    val waves: List<List<DeepCliExportStep>>,
    /** Sum of every step estimate. */
    val totalEstimateMs: Int,
    /** Longest dependency chain by estimate. */
    val criticalPath: List<DeepCliExportStep>,
    /** Estimate of the critical path. */
    val criticalPathMs: Int,
    /** Estimate with waves running in parallel. */
    val parallelEstimateMs: Int,
    /** Step ids excluded from this plan. */
    val skipped: List<String>,
) {
    /** Step ids in execution order. */
    public fun stepIds(): List<String> = steps.map { it.id }

    /** Human readable plan with waves, estimates and critical path. */
    public fun render(): String {
        val lines = mutableListOf<String>()
        lines += "Plan: " + steps.size + " steps, " + waves.size + " waves"
        lines += "Sequential estimate: " + totalEstimateMs + " ms"
        lines += "Parallel estimate: " + parallelEstimateMs + " ms"
        lines += "Critical path: " +
            criticalPath.joinToString(" -> ") { it.id } + " (" + criticalPathMs + " ms)"
        for ((index, wave) in waves.withIndex()) {
            lines += "Wave " + (index + 1) + ":"
            for (step in wave) {
                val deps =
                    if (step.dependsOn.isEmpty()) {
                        ""
                    } else {
                        " after " + step.dependsOn.joinToString(", ")
                    }
                lines += "  " + step.id + " (" + step.estimateMs + " ms)" + deps
            }
        }
        if (skipped.isNotEmpty()) {
            lines += "Skipped: " + skipped.joinToString(", ")
        }
        return lines.joinToString("\n")
    }
}

/**
 * Declared export pipeline steps and planner.
 */
public object DeepCliExportCatalog {
    /** Every pipeline step, in declaration order. */
    public val steps: List<DeepCliExportStep> =
        listOf(
            DeepCliExportStep(
                id = "load-config",
                title = "Load configuration",
                description = "Read and validate the project configuration file.",
                dependsOn = emptyList(),
                targets = emptyList(),
                estimateMs = 40,
                optional = false,
                retryable = true,
                resource = "disk",
                inputs = listOf("lutter.json"),
                outputs = listOf("config"),
            ),
            DeepCliExportStep(
                id = "discover-documents",
                title = "Discover documents",
                description = "Find document files configured or present in the project.",
                dependsOn = listOf("load-config"),
                targets = emptyList(),
                estimateMs = 60,
                optional = false,
                retryable = true,
                resource = "disk",
                inputs = listOf("config"),
                outputs = listOf("document-paths"),
            ),
            DeepCliExportStep(
                id = "parse-documents",
                title = "Parse documents",
                description = "Decode every document into the multi-target model.",
                dependsOn = listOf("discover-documents"),
                targets = emptyList(),
                estimateMs = 180,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("document-paths"),
                outputs = listOf("documents"),
            ),
            DeepCliExportStep(
                id = "validate-documents",
                title = "Validate documents",
                description = "Run structural and value validation over all documents.",
                dependsOn = listOf("parse-documents"),
                targets = emptyList(),
                estimateMs = 150,
                optional = false,
                retryable = false,
                resource = "cpu",
                inputs = listOf("documents"),
                outputs = listOf("validation-report"),
            ),
            DeepCliExportStep(
                id = "resolve-references",
                title = "Resolve references",
                description = "Resolve component, token and route references between documents.",
                dependsOn = listOf("parse-documents"),
                targets = emptyList(),
                estimateMs = 120,
                optional = false,
                retryable = false,
                resource = "cpu",
                inputs = listOf("documents"),
                outputs = listOf("resolved-documents"),
            ),
            DeepCliExportStep(
                id = "plan-targets",
                title = "Plan targets",
                description = "Decide which targets and screens this export includes.",
                dependsOn = listOf("load-config", "validate-documents"),
                targets = emptyList(),
                estimateMs = 50,
                optional = false,
                retryable = true,
                resource = "",
                inputs = listOf("config", "validation-report"),
                outputs = listOf("target-plan"),
            ),
            DeepCliExportStep(
                id = "generate-compose",
                title = "Generate Compose",
                description = "Generate Compose Multiplatform sources for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("compose-mp"),
                estimateMs = 420,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("compose-sources"),
            ),
            DeepCliExportStep(
                id = "generate-flutter",
                title = "Generate Flutter",
                description = "Generate Flutter Dart sources for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("flutter"),
                estimateMs = 380,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("flutter-sources"),
            ),
            DeepCliExportStep(
                id = "generate-react-native",
                title = "Generate React Native",
                description = "Generate React Native TypeScript sources for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("react-native"),
                estimateMs = 360,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("react-native-sources"),
            ),
            DeepCliExportStep(
                id = "generate-react-web",
                title = "Generate React Web",
                description = "Generate React web TypeScript sources for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("react-web"),
                estimateMs = 340,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("react-web-sources"),
            ),
            DeepCliExportStep(
                id = "generate-html",
                title = "Generate HTML",
                description = "Generate HTML and CSS files for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("html-css"),
                estimateMs = 220,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("html-files"),
            ),
            DeepCliExportStep(
                id = "generate-swiftui",
                title = "Generate SwiftUI",
                description = "Generate SwiftUI sources for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("swiftui"),
                estimateMs = 390,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("swiftui-sources"),
            ),
            DeepCliExportStep(
                id = "generate-android-xml",
                title = "Generate Android XML",
                description = "Generate Android XML layouts and resources for planned screens.",
                dependsOn = listOf("resolve-references", "plan-targets"),
                targets = listOf("android-xml"),
                estimateMs = 300,
                optional = false,
                retryable = true,
                resource = "cpu",
                inputs = listOf("resolved-documents", "target-plan"),
                outputs = listOf("android-xml-files"),
            ),
            DeepCliExportStep(
                id = "format-kotlin",
                title = "Format Kotlin",
                description = "Apply Kotlin formatting to generated Compose sources.",
                dependsOn = listOf("generate-compose"),
                targets = listOf("compose-mp"),
                estimateMs = 140,
                optional = true,
                retryable = true,
                resource = "cpu",
                inputs = listOf("compose-sources"),
                outputs = listOf("formatted-compose"),
            ),
            DeepCliExportStep(
                id = "format-dart",
                title = "Format Dart",
                description = "Apply Dart formatting to generated Flutter sources.",
                dependsOn = listOf("generate-flutter"),
                targets = listOf("flutter"),
                estimateMs = 120,
                optional = true,
                retryable = true,
                resource = "cpu",
                inputs = listOf("flutter-sources"),
                outputs = listOf("formatted-flutter"),
            ),
            DeepCliExportStep(
                id = "format-typescript",
                title = "Format TypeScript",
                description = "Apply TypeScript formatting to generated React sources.",
                dependsOn = listOf("generate-react-native", "generate-react-web"),
                targets = listOf("react-native", "react-web"),
                estimateMs = 160,
                optional = true,
                retryable = true,
                resource = "cpu",
                inputs = listOf("react-sources"),
                outputs = listOf("formatted-typescript"),
            ),
            DeepCliExportStep(
                id = "check-generated",
                title = "Check generated output",
                description = "Verify generated files parse and match declared losses.",
                dependsOn =
                    listOf(
                        "generate-compose",
                        "generate-flutter",
                        "generate-react-native",
                        "generate-react-web",
                        "generate-html",
                        "generate-swiftui",
                        "generate-android-xml",
                    ),
                targets = emptyList(),
                estimateMs = 260,
                optional = false,
                retryable = false,
                resource = "cpu",
                inputs = listOf("generated-files"),
                outputs = listOf("check-report"),
            ),
            DeepCliExportStep(
                id = "collect-assets",
                title = "Collect assets",
                description = "Copy shared and target specific assets into the export tree.",
                dependsOn = listOf("plan-targets"),
                targets = emptyList(),
                estimateMs = 200,
                optional = true,
                retryable = true,
                resource = "disk",
                inputs = listOf("target-plan"),
                outputs = listOf("export-assets"),
            ),
            DeepCliExportStep(
                id = "write-manifest",
                title = "Write manifest",
                description = "Write the export manifest listing files, targets and losses.",
                dependsOn = listOf("check-generated", "collect-assets"),
                targets = emptyList(),
                estimateMs = 60,
                optional = false,
                retryable = true,
                resource = "disk",
                inputs = listOf("check-report", "export-assets"),
                outputs = listOf("manifest"),
            ),
            DeepCliExportStep(
                id = "compute-checksums",
                title = "Compute checksums",
                description = "Hash every exported file for integrity verification.",
                dependsOn = listOf("write-manifest"),
                targets = emptyList(),
                estimateMs = 110,
                optional = true,
                retryable = true,
                resource = "cpu",
                inputs = listOf("manifest"),
                outputs = listOf("checksums"),
            ),
            DeepCliExportStep(
                id = "bundle-archive",
                title = "Bundle archive",
                description = "Pack the export tree into a distributable archive file.",
                dependsOn = listOf("compute-checksums"),
                targets = emptyList(),
                estimateMs = 320,
                optional = true,
                retryable = true,
                resource = "disk",
                inputs = listOf("checksums"),
                outputs = listOf("archive"),
            ),
            DeepCliExportStep(
                id = "write-report",
                title = "Write export report",
                description = "Write the human readable export summary and diagnostics.",
                dependsOn = listOf("check-generated"),
                targets = emptyList(),
                estimateMs = 70,
                optional = true,
                retryable = true,
                resource = "disk",
                inputs = listOf("check-report"),
                outputs = listOf("export-report"),
            ),
            DeepCliExportStep(
                id = "prune-stale",
                title = "Prune stale files",
                description = "Remove previously generated files that no longer exist.",
                dependsOn = listOf("check-generated"),
                targets = emptyList(),
                estimateMs = 90,
                optional = true,
                retryable = false,
                resource = "disk",
                inputs = listOf("check-report"),
                outputs = listOf("pruned-tree"),
            ),
            DeepCliExportStep(
                id = "verify-bundle",
                title = "Verify bundle",
                description = "Reopen the archive and verify manifest and checksums match.",
                dependsOn = listOf("bundle-archive"),
                targets = emptyList(),
                estimateMs = 150,
                optional = true,
                retryable = false,
                resource = "disk",
                inputs = listOf("archive"),
                outputs = listOf("bundle-verification"),
            ),
            DeepCliExportStep(
                id = "publish-artifacts",
                title = "Publish artifacts",
                description = "Upload the verified bundle to the configured artifact store.",
                dependsOn = listOf("verify-bundle"),
                targets = emptyList(),
                estimateMs = 800,
                optional = true,
                retryable = true,
                resource = "network",
                inputs = listOf("archive", "bundle-verification"),
                outputs = listOf("published-artifacts"),
            ),
            DeepCliExportStep(
                id = "notify-complete",
                title = "Notify completion",
                description = "Send the completion notification with the export summary.",
                dependsOn = listOf("write-report", "publish-artifacts"),
                targets = emptyList(),
                estimateMs = 120,
                optional = true,
                retryable = true,
                resource = "network",
                inputs = listOf("export-report", "published-artifacts"),
                outputs = listOf("notification"),
            ),
        )

    /** Step with the given id, or null when unknown. */
    public fun byId(id: String): DeepCliExportStep? = steps.firstOrNull { it.id == id }

    /** Steps applying to one target slug, in declaration order. */
    public fun stepsForTarget(target: String): List<DeepCliExportStep> = steps.filter { it.appliesTo(target) }

    /** Target slugs mentioned by any step, sorted. */
    public fun knownTargets(): List<String> = steps.flatMap { it.targets }.distinct().sorted()

    /** Steps grouped by shared resource; blank resources are omitted. */
    public fun resources(): Map<String, List<DeepCliExportStep>> =
        steps.filter { it.resource.isNotBlank() }.groupBy { it.resource }

    /** Transitive prerequisites of a step, excluding the step itself. */
    public fun prerequisites(id: String): Set<String> {
        val seen = mutableSetOf<String>()
        val queue = mutableListOf<String>()
        byId(id)?.let { queue += it.dependsOn }
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            if (!seen.add(current)) continue
            byId(current)?.let { queue += it.dependsOn }
        }
        return seen
    }

    /** Transitive dependents of a step, excluding the step itself. */
    public fun dependents(id: String): Set<String> {
        val seen = mutableSetOf<String>()
        val queue = mutableListOf(id)
        while (queue.isNotEmpty()) {
            val current = queue.removeAt(0)
            for (step in steps) {
                if (current in step.dependsOn && seen.add(step.id)) queue += step.id
            }
        }
        return seen
    }

    /** Steps blocked when the given step fails: its transitive dependents. */
    public fun failureImpact(id: String): Set<String> = dependents(id)

    /**
     * One dependency cycle as a list of step ids, or null when acyclic.
     *
     * Depth first search with an explicit path stack so the reported cycle
     * names the exact steps involved.
     */
    public fun findCycle(): List<String>? {
        val state = mutableMapOf<String, Int>()
        val stack = mutableListOf<String>()

        fun visit(id: String): List<String>? {
            state[id] = 1
            stack += id
            val step = byId(id)
            if (step != null) {
                for (dep in step.dependsOn) {
                    when (state[dep]) {
                        1 -> {
                            val start = stack.indexOf(dep)
                            return stack.subList(start, stack.size).toList() + dep
                        }

                        null -> {
                            val found = visit(dep)
                            if (found != null) return found
                        }
                    }
                }
            }
            stack.removeAt(stack.size - 1)
            state[id] = 2
            return null
        }
        for (step in steps) {
            if (state[step.id] == null) {
                val found = visit(step.id)
                if (found != null) return found
            }
        }
        return null
    }

    /**
     * Structural problems in the step declarations.
     *
     * Checks duplicate ids, unknown and self dependencies, non positive
     * estimates, blank text, duplicate outputs and dependency cycles.
     */
    public fun validate(): List<String> {
        val problems = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        val outputOwners = mutableMapOf<String, String>()
        for (step in steps) {
            if (!seen.add(step.id)) problems += "Duplicate step id: " + step.id
            if (step.title.isBlank() || step.description.length < 16) {
                problems += "Step needs title and description: " + step.id
            }
            if (step.estimateMs <= 0) problems += "Non positive estimate: " + step.id
            if (step.id in step.dependsOn) problems += "Step depends on itself: " + step.id
            for (dep in step.dependsOn) {
                if (byId(dep) == null) {
                    problems += "Unknown dependency " + dep + " of " + step.id
                }
            }
            for (output in step.outputs) {
                val owner = outputOwners[output]
                if (owner != null && owner != step.id) {
                    problems += "Output " + output + " produced by both " + owner +
                        " and " + step.id
                }
                outputOwners[output] = step.id
            }
        }
        findCycle()?.let { problems += "Dependency cycle: " + it.joinToString(" -> ") }
        return problems
    }

    /**
     * Builds an execution plan.
     *
     * Steps are filtered by target, optionality and explicit skips;
     * dependencies on excluded steps count as satisfied. Ordering is a
     * deterministic topological sort that prefers steps on longer
     * downstream chains, then step id. Waves group steps by dependency
     * depth; the parallel estimate charges each wave the largest
     * per-resource sum, so steps sharing a resource serialize.
     */
    public fun plan(
        target: String? = null,
        includeOptional: Boolean = true,
        skip: Set<String> = emptySet(),
    ): DeepCliExportPlan {
        val selected =
            steps.filter { step ->
                step.appliesTo(target) && (includeOptional || !step.optional) && step.id !in skip
            }
        val selectedIds = selected.map { it.id }.toSet()
        val skipped = steps.map { it.id }.filter { it !in selectedIds }
        val downstream = mutableMapOf<String, Int>()

        fun downstreamLength(
            id: String,
            visiting: Set<String>,
        ): Int {
            downstream[id]?.let { return it }
            if (id in visiting) return 0
            val step = selected.firstOrNull { it.id == id } ?: return 0
            val dependents = selected.filter { id in it.dependsOn }
            val length =
                step.estimateMs +
                    (dependents.maxOfOrNull { downstreamLength(it.id, visiting + id) } ?: 0)
            downstream[id] = length
            return length
        }
        for (step in selected) downstreamLength(step.id, emptySet())
        val remaining = selected.toMutableList()
        val ordered = mutableListOf<DeepCliExportStep>()
        val done = mutableSetOf<String>()
        while (remaining.isNotEmpty()) {
            val ready =
                remaining.filter { step ->
                    step.dependsOn.all { it !in selectedIds || it in done }
                }
            if (ready.isEmpty()) break
            val next =
                ready
                    .sortedWith(
                        compareByDescending<DeepCliExportStep> { downstream[it.id] ?: 0 }.thenBy { it.id },
                    ).first()
            ordered += next
            done += next.id
            remaining -= next
        }
        val depth = mutableMapOf<String, Int>()
        for (step in ordered) {
            val depDepths =
                step.dependsOn
                    .filter { it in selectedIds }
                    .mapNotNull { depth[it] }
            depth[step.id] = if (depDepths.isEmpty()) 0 else depDepths.max() + 1
        }
        val waves =
            ordered
                .groupBy { depth[it.id] ?: 0 }
                .entries
                .sortedBy { it.key }
                .map { it.value }
        val bestChain = mutableMapOf<String, List<DeepCliExportStep>>()
        for (step in ordered) {
            val depChains =
                step.dependsOn
                    .filter { it in selectedIds }
                    .mapNotNull { bestChain[it] }
            val longest = depChains.maxByOrNull { chain -> chain.sumOf { it.estimateMs } }
            bestChain[step.id] = (longest ?: emptyList()) + step
        }
        val critical =
            bestChain.values
                .maxByOrNull { chain -> chain.sumOf { it.estimateMs } } ?: emptyList()
        val parallel =
            waves.sumOf { wave ->
                val byResource =
                    wave.groupBy { step ->
                        if (step.resource.isBlank()) "step:" + step.id else step.resource
                    }
                byResource.values.maxOfOrNull { group -> group.sumOf { it.estimateMs } } ?: 0
            }
        return DeepCliExportPlan(
            steps = ordered,
            waves = waves,
            totalEstimateMs = ordered.sumOf { it.estimateMs },
            criticalPath = critical,
            criticalPathMs = critical.sumOf { it.estimateMs },
            parallelEstimateMs = parallel,
            skipped = skipped,
        )
    }

    /** Sequential estimate for one target, optional steps included. */
    public fun totalEstimateMs(target: String? = null): Int = plan(target = target).totalEstimateMs
}

/**
 * Tracks execution of one export plan.
 *
 * Steps become ready when their in-plan dependencies are done; failing a step blocks its
 * transitive dependents.
 */
public class DeepCliExportProgress(
    /** Plan being executed. */
    public val plan: DeepCliExportPlan,
) {
    private val doneIds = mutableSetOf<String>()
    private val failedIds = mutableSetOf<String>()
    private val blockedIds = mutableSetOf<String>()

    /** Ids of completed steps. */
    public val completed: Set<String> get() = doneIds.toSet()

    /** Ids of failed steps. */
    public val failed: Set<String> get() = failedIds.toSet()

    /** Ids blocked by failures. */
    public val blocked: Set<String> get() = blockedIds.toSet()

    /** Steps whose in-plan dependencies are all done and that may run now. */
    public fun readySteps(): List<DeepCliExportStep> {
        val planIds = plan.stepIds().toSet()
        return plan.steps.filter { step ->
            step.id !in doneIds && step.id !in failedIds && step.id !in blockedIds &&
                step.dependsOn.all { it !in planIds || it in doneIds }
        }
    }

    /** Marks a ready step done; false when unknown or not ready. */
    public fun markDone(id: String): Boolean {
        if (readySteps().none { it.id == id }) return false
        doneIds += id
        return true
    }

    /**
     * Marks a step failed and blocks its transitive in-plan dependents.
     *
     * Returns the newly blocked step ids in plan order.
     */
    public fun markFailed(id: String): List<String> {
        if (plan.steps.none { it.id == id } || id in doneIds) return emptyList()
        failedIds += id
        val impact = DeepCliExportCatalog.failureImpact(id)
        val newlyBlocked = plan.stepIds().filter { it in impact && it !in blockedIds }
        blockedIds += newlyBlocked
        return newlyBlocked
    }

    /** Status word for one step: done, failed, blocked, ready or waiting. */
    public fun statusOf(id: String): String =
        when {
            id in doneIds -> "done"
            id in failedIds -> "failed"
            id in blockedIds -> "blocked"
            readySteps().any { it.id == id } -> "ready"
            plan.steps.any { it.id == id } -> "waiting"
            else -> "unknown"
        }

    /** Weighted completion between 0.0 and 1.0 by step estimates. */
    public fun percentComplete(): Double {
        if (plan.totalEstimateMs <= 0) return 1.0
        val doneMs = plan.steps.filter { it.id in doneIds }.sumOf { it.estimateMs }
        return doneMs.toDouble() / plan.totalEstimateMs.toDouble()
    }

    /** Estimate of steps still to run, excluding failed and blocked. */
    public fun remainingEstimateMs(): Int =
        plan.steps
            .filter { it.id !in doneIds && it.id !in failedIds && it.id !in blockedIds }
            .sumOf { it.estimateMs }

    /** True when every step is done, failed or blocked. */
    public fun isComplete(): Boolean = plan.steps.all { it.id in doneIds || it.id in failedIds || it.id in blockedIds }

    /** True when the plan finished with no failures or blocked steps. */
    public fun succeeded(): Boolean = isComplete() && failedIds.isEmpty() && blockedIds.isEmpty()
}
