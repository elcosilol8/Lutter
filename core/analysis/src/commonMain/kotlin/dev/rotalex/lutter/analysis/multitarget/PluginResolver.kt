package dev.rotalex.lutter.analysis.multitarget

/**
 * Available plugin versions in a registry.
 */
public class PluginRegistry {
    private val byId = LinkedHashMap<String, MutableList<PluginManifest>>()

    /**
     * Adds a manifest to the registry.
     */
    public fun add(manifest: PluginManifest) {
        val versions = byId.getOrPut(manifest.id) { mutableListOf() }
        versions.removeAll { it.version == manifest.version }
        versions += manifest
        versions.sortBy { it.version }
    }

    /**
     * All versions of a plugin, ascending.
     */
    public fun versionsOf(pluginId: String): List<PluginManifest> = byId[pluginId]?.toList() ?: emptyList()

    /**
     * Latest version of a plugin.
     */
    public fun latest(pluginId: String): PluginManifest? = byId[pluginId]?.maxByOrNull { it.version }

    /**
     * Highest version satisfying a range and host API.
     */
    public fun resolve(
        pluginId: String,
        range: VersionRange,
        hostApi: SemVer,
    ): PluginManifest? =
        versionsOf(pluginId)
            .filter { range.contains(it.version) && it.supportsHost(hostApi) }
            .maxByOrNull { it.version }

    /**
     * Plugin ids in the registry.
     */
    public fun ids(): Set<String> = byId.keys.toSet()
}

/**
 * Resolution outcome for a set of root plugins.
 */
public data class ResolutionResult(
    val selected: Map<String, PluginManifest>,
    val installOrder: List<String>,
    val diagnostics: List<PluginDiagnostic>,
) {
    /**
     * Returns true when resolution succeeded without blocking errors.
     */
    public fun isOk(): Boolean = diagnostics.none { it.isBlocking() }

    /**
     * Combined risk score of the selected set.
     */
    public fun totalRisk(): Int = selected.values.sumOf { it.riskScore() }

    /**
     * Union of capabilities the selected set requests.
     */
    public fun allCapabilities(): Set<PluginCapability> = selected.values.flatMap { it.capabilities }.toSet()
}

/**
 * Resolves plugin dependencies transitively with conflict detection.
 *
 * Selection is greedy highest satisfying version, re-checked when a later
 * constraint narrows an earlier choice; unsatisfiable constraints and cycles
 * are reported instead of silently picking a wrong version.
 */
public object PluginResolver {
    /**
     * Resolves roots and their transitive dependencies.
     */
    public fun resolve(
        roots: List<PluginDependency>,
        registry: PluginRegistry,
        hostApi: SemVer,
        alreadyInstalled: Map<String, SemVer> = emptyMap(),
    ): ResolutionResult {
        val diagnostics = mutableListOf<PluginDiagnostic>()
        val constraints = LinkedHashMap<String, MutableList<VersionRange>>()
        val optional = mutableSetOf<String>()
        val queue = ArrayDeque<PluginDependency>()
        queue.addAll(roots)
        val selected = LinkedHashMap<String, PluginManifest>()
        var guard = 0
        while (queue.isNotEmpty()) {
            guard++
            if (guard > 10_000) {
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_RESOLUTION_LOOP",
                        ProtoSeverity.ERROR,
                        "Dependency resolution did not converge",
                    )
                break
            }
            val dependency = queue.removeFirst()
            val range = dependency.range()
            if (range == null) {
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_DEPENDENCY_RANGE_INVALID",
                        ProtoSeverity.ERROR,
                        "Range does not parse: " + dependency.rangeText,
                        dependency.pluginId,
                    )
                continue
            }
            val ranges = constraints.getOrPut(dependency.pluginId) { mutableListOf() }
            if (ranges.none { it.describe() == range.describe() }) ranges += range
            if (dependency.optional) optional += dependency.pluginId
            val installed = alreadyInstalled[dependency.pluginId]
            val combined = VersionRange.All(ranges.toList())
            val current = selected[dependency.pluginId]
            if (current != null && combined.contains(current.version)) continue
            if (installed != null && combined.contains(installed) && current == null) {
                val manifest =
                    registry
                        .versionsOf(dependency.pluginId)
                        .firstOrNull { it.version == installed }
                if (manifest != null) {
                    selected[dependency.pluginId] = manifest
                    queue.addAll(manifest.dependencies)
                    continue
                }
            }
            val candidate = registry.resolve(dependency.pluginId, combined, hostApi)
            if (candidate == null) {
                val severity =
                    if (dependency.pluginId in optional && dependency.optional) {
                        ProtoSeverity.WARNING
                    } else {
                        ProtoSeverity.ERROR
                    }
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_DEPENDENCY_UNRESOLVED",
                        severity,
                        "No version of " + dependency.pluginId + " satisfies " + combined.describe() +
                            " on host API " + hostApi,
                        dependency.pluginId,
                    )
                continue
            }
            if (current == null || candidate.version != current.version) {
                selected[dependency.pluginId] = candidate
                queue.addAll(candidate.dependencies)
            }
        }
        val cycles = dependencyCycles(selected)
        for (cycle in cycles) {
            diagnostics +=
                PluginDiagnostic(
                    "PLUGIN_DEPENDENCY_CYCLE",
                    ProtoSeverity.ERROR,
                    "Dependency cycle: " + cycle.joinToString(" -> "),
                )
        }
        return ResolutionResult(
            selected = selected,
            installOrder = installOrder(selected),
            diagnostics = diagnostics,
        )
    }

    /**
     * Dependency cycles among selected plugins.
     */
    public fun dependencyCycles(selected: Map<String, PluginManifest>): List<List<String>> {
        val units =
            selected.values.map { manifest ->
                BuildUnit(
                    id = manifest.id,
                    kind = UnitKind.ASSET,
                    hash = manifest.hash(),
                    dependencies =
                        manifest.dependencies
                            .map { it.pluginId }
                            .filter { it in selected }
                            .toSet(),
                )
            }
        return DependencyGraph(units).cycles()
    }

    /**
     * Install order with dependencies before dependents.
     */
    public fun installOrder(selected: Map<String, PluginManifest>): List<String> {
        val units =
            selected.values.map { manifest ->
                BuildUnit(
                    id = manifest.id,
                    kind = UnitKind.ASSET,
                    hash = manifest.hash(),
                    dependencies =
                        manifest.dependencies
                            .map { it.pluginId }
                            .filter { it in selected }
                            .toSet(),
                )
            }
        return DependencyGraph(units).rebuildOrder(selected.keys)
    }
}

/**
 * Update candidate for an installed plugin.
 */
public data class PluginUpdate(
    val pluginId: String,
    val installed: SemVer,
    val available: SemVer,
    val newCapabilities: Set<PluginCapability>,
    val breakingHostChange: Boolean,
) {
    /**
     * Returns true when the update needs fresh consent.
     */
    public fun needsConsent(): Boolean = newCapabilities.isNotEmpty() || breakingHostChange
}

/**
 * Finds updates for installed plugins, flagging capability growth.
 */
public fun findUpdates(
    installed: Map<String, PluginManifest>,
    registry: PluginRegistry,
    hostApi: SemVer,
): List<PluginUpdate> {
    val updates = mutableListOf<PluginUpdate>()
    for ((id, current) in installed) {
        val latest =
            registry
                .versionsOf(id)
                .filter { it.version > current.version && it.supportsHost(hostApi) }
                .maxByOrNull { it.version }
                ?: continue
        updates +=
            PluginUpdate(
                pluginId = id,
                installed = current.version,
                available = latest.version,
                newCapabilities = latest.capabilities - current.capabilities,
                breakingHostChange =
                    latest.hostApiRange != current.hostApiRange &&
                        parseVersionRange(current.hostApiRange)?.contains(hostApi) != true,
            )
    }
    return updates.sortedBy { it.pluginId }
}

/**
 * Compatibility report of a plugin set against a host and targets.
 */
public data class PluginCompatibility(
    val hostApi: SemVer,
    val incompatible: List<String>,
    val targetCoverage: Map<String, Set<String>>,
) {
    /**
     * Returns true when every plugin supports the host.
     */
    public fun isCompatible(): Boolean = incompatible.isEmpty()
}

/**
 * Checks host compatibility and per target contribution coverage.
 */
public fun checkPluginCompatibility(
    manifests: List<PluginManifest>,
    hostApi: SemVer,
): PluginCompatibility {
    val incompatible = manifests.filter { !it.supportsHost(hostApi) }.map { it.id }.sorted()
    val coverage =
        manifests.associate { manifest ->
            manifest.id to manifest.targets.map { it.name }.toSet()
        }
    return PluginCompatibility(hostApi, incompatible, coverage)
}

/**
 * Detects contribution id collisions between plugins.
 */
public fun contributionCollisions(manifests: List<PluginManifest>): List<PluginDiagnostic> {
    val owners = LinkedHashMap<String, MutableList<String>>()
    for (manifest in manifests) {
        for (contribution in manifest.contributions) {
            val key = contribution.kind.name + ":" + contribution.id
            owners.getOrPut(key) { mutableListOf() } += manifest.id
        }
    }
    return owners.entries.filter { it.value.size > 1 }.map { (key, plugins) ->
        PluginDiagnostic(
            "PLUGIN_CONTRIBUTION_COLLISION",
            ProtoSeverity.ERROR,
            "Contribution " + key + " is provided by " + plugins.joinToString(", "),
        )
    }
}

/**
 * Ecosystem health summary over a registry.
 */
public data class EcosystemReport(
    val pluginCount: Int,
    val versionCount: Int,
    val capabilityUsage: Map<PluginCapability, Int>,
    val averageRisk: Double,
    val unsignedCapable: Int,
) {
    /**
     * Markdown rendering.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("## Plugin ecosystem\n\n")
        builder.append("- plugins: ").append(pluginCount).append('\n')
        builder.append("- versions: ").append(versionCount).append('\n')
        builder.append("- average risk: ").append((averageRisk * 10).toInt() / 10.0).append("\n\n")
        for ((capability, count) in capabilityUsage.entries.sortedByDescending { it.value }) {
            builder
                .append("- ")
                .append(capability.name)
                .append(": ")
                .append(count)
                .append('\n')
        }
        return builder.toString()
    }
}

/**
 * Summarizes a registry for ecosystem reporting.
 */
public fun ecosystemReport(registry: PluginRegistry): EcosystemReport {
    val latest = registry.ids().mapNotNull { registry.latest(it) }
    val usage =
        PluginCapability.entries
            .associateWith { capability ->
                latest.count { capability in it.capabilities }
            }.filter { it.value > 0 }
    return EcosystemReport(
        pluginCount = latest.size,
        versionCount = registry.ids().sumOf { registry.versionsOf(it).size },
        capabilityUsage = usage,
        averageRisk = if (latest.isEmpty()) 0.0 else latest.sumOf { it.riskScore() }.toDouble() / latest.size,
        unsignedCapable = latest.count { PluginCapability.EXECUTE_PROCESS in it.capabilities },
    )
}
