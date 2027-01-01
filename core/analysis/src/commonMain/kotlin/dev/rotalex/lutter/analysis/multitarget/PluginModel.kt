package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Capability a plugin can request from the host sandbox.
 */
public enum class PluginCapability {
    READ_DOCUMENT,
    WRITE_DOCUMENT,
    GENERATE_CODE,
    READ_FILES,
    WRITE_FILES,
    NETWORK,
    EXECUTE_PROCESS,
    READ_ENVIRONMENT,
    CLIPBOARD,
    NOTIFICATIONS,
    CUSTOM_NODE_KIND,
    CUSTOM_TARGET,
    THEME_PROVIDER,
    ASSET_PROVIDER,
}

/**
 * Risk weight of a capability, used for install prompts and scoring.
 */
public fun capabilityRisk(capability: PluginCapability): Int =
    when (capability) {
        PluginCapability.READ_DOCUMENT -> 1
        PluginCapability.THEME_PROVIDER -> 1
        PluginCapability.ASSET_PROVIDER -> 2
        PluginCapability.NOTIFICATIONS -> 2
        PluginCapability.WRITE_DOCUMENT -> 3
        PluginCapability.GENERATE_CODE -> 3
        PluginCapability.CUSTOM_NODE_KIND -> 3
        PluginCapability.CLIPBOARD -> 4
        PluginCapability.CUSTOM_TARGET -> 4
        PluginCapability.READ_FILES -> 5
        PluginCapability.WRITE_FILES -> 7
        PluginCapability.READ_ENVIRONMENT -> 7
        PluginCapability.NETWORK -> 8
        PluginCapability.EXECUTE_PROCESS -> 10
    }

/**
 * Human readable capability description for permission prompts.
 */
public fun capabilityDescription(capability: PluginCapability): String =
    when (capability) {
        PluginCapability.READ_DOCUMENT -> "Read the open document"
        PluginCapability.WRITE_DOCUMENT -> "Modify the open document"
        PluginCapability.GENERATE_CODE -> "Generate code for targets"
        PluginCapability.READ_FILES -> "Read files from disk"
        PluginCapability.WRITE_FILES -> "Write files to disk"
        PluginCapability.NETWORK -> "Access the network"
        PluginCapability.EXECUTE_PROCESS -> "Run external processes"
        PluginCapability.READ_ENVIRONMENT -> "Read environment variables"
        PluginCapability.CLIPBOARD -> "Access the clipboard"
        PluginCapability.NOTIFICATIONS -> "Show notifications"
        PluginCapability.CUSTOM_NODE_KIND -> "Provide custom node kinds"
        PluginCapability.CUSTOM_TARGET -> "Provide a custom generation target"
        PluginCapability.THEME_PROVIDER -> "Provide themes"
        PluginCapability.ASSET_PROVIDER -> "Provide assets"
    }

/**
 * Contribution point a plugin registers with the host.
 */
public enum class ContributionKind {
    NODE_KIND,
    TARGET_BACKEND,
    THEME,
    ASSET_PACK,
    COMMAND,
    INSPECTOR_PANEL,
    EXPORTER,
    IMPORTER,
    LINTER,
}

/**
 * One contribution declared by a plugin.
 */
public data class PluginContribution(
    val kind: ContributionKind,
    val id: String,
    val displayName: String = "",
    val targets: Set<MtTarget> = emptySet(),
)

/**
 * Dependency on another plugin with a version range.
 */
public data class PluginDependency(
    val pluginId: String,
    val rangeText: String,
    val optional: Boolean = false,
) {
    /**
     * Parsed range, null when the text is malformed.
     */
    public fun range(): VersionRange? = parseVersionRange(rangeText)

    /**
     * Returns true when a candidate version satisfies this dependency.
     */
    public fun satisfiedBy(version: SemVer): Boolean = range()?.contains(version) ?: false
}

/**
 * Resource limits granted to a plugin session.
 */
public data class PluginLimits(
    val maxCpuMillis: Long = 5_000,
    val maxMemoryBytes: Long = 64L * 1024 * 1024,
    val maxFileBytes: Long = 10L * 1024 * 1024,
    val maxNetworkBytes: Long = 5L * 1024 * 1024,
    val maxOutputFiles: Int = 200,
    val maxDocumentNodes: Int = 100_000,
) {
    /**
     * Returns a copy tightened to never exceed another limit set.
     */
    public fun intersect(other: PluginLimits): PluginLimits =
        PluginLimits(
            maxCpuMillis = minOf(maxCpuMillis, other.maxCpuMillis),
            maxMemoryBytes = minOf(maxMemoryBytes, other.maxMemoryBytes),
            maxFileBytes = minOf(maxFileBytes, other.maxFileBytes),
            maxNetworkBytes = minOf(maxNetworkBytes, other.maxNetworkBytes),
            maxOutputFiles = minOf(maxOutputFiles, other.maxOutputFiles),
            maxDocumentNodes = minOf(maxDocumentNodes, other.maxDocumentNodes),
        )

    /**
     * Violations of these limits by a usage snapshot.
     */
    public fun violations(usage: PluginUsage): List<String> {
        val result = mutableListOf<String>()
        if (usage.cpuMillis > maxCpuMillis) result += "cpu " + usage.cpuMillis + "ms exceeds " + maxCpuMillis + "ms"
        if (usage.memoryBytes > maxMemoryBytes) result += "memory " + usage.memoryBytes + " exceeds " + maxMemoryBytes
        if (usage.fileBytes > maxFileBytes) result += "file bytes " + usage.fileBytes + " exceeds " + maxFileBytes
        if (usage.networkBytes >
            maxNetworkBytes
        ) {
            result += "network bytes " + usage.networkBytes + " exceeds " + maxNetworkBytes
        }
        if (usage.outputFiles >
            maxOutputFiles
        ) {
            result += "output files " + usage.outputFiles + " exceeds " + maxOutputFiles
        }
        if (usage.documentNodes >
            maxDocumentNodes
        ) {
            result += "document nodes " + usage.documentNodes + " exceeds " + maxDocumentNodes
        }
        return result
    }
}

/**
 * Measured resource usage of a plugin session.
 */
public data class PluginUsage(
    val cpuMillis: Long = 0,
    val memoryBytes: Long = 0,
    val fileBytes: Long = 0,
    val networkBytes: Long = 0,
    val outputFiles: Int = 0,
    val documentNodes: Int = 0,
    val capabilityCalls: Map<PluginCapability, Int> = emptyMap(),
) {
    /**
     * Adds usage deltas.
     */
    public operator fun plus(other: PluginUsage): PluginUsage =
        PluginUsage(
            cpuMillis = cpuMillis + other.cpuMillis,
            memoryBytes = maxOf(memoryBytes, other.memoryBytes),
            fileBytes = fileBytes + other.fileBytes,
            networkBytes = networkBytes + other.networkBytes,
            outputFiles = outputFiles + other.outputFiles,
            documentNodes = maxOf(documentNodes, other.documentNodes),
            capabilityCalls =
                (capabilityCalls.keys + other.capabilityCalls.keys).associateWith {
                    (capabilityCalls[it] ?: 0) + (other.capabilityCalls[it] ?: 0)
                },
        )
}

/**
 * Plugin manifest: identity, compatibility, capabilities and contributions.
 */
public data class PluginManifest(
    val id: String,
    val name: String,
    val version: SemVer,
    val publisher: String,
    val description: String = "",
    val hostApiRange: String = "^1.0.0",
    val capabilities: Set<PluginCapability> = emptySet(),
    val contributions: List<PluginContribution> = emptyList(),
    val dependencies: List<PluginDependency> = emptyList(),
    val targets: Set<MtTarget> = emptySet(),
    val entryPoint: String = "",
    val license: String = "",
    val homepage: String = "",
    val limits: PluginLimits = PluginLimits(),
) {
    /**
     * Returns true when the id follows reverse domain or kebab conventions.
     */
    public fun hasValidId(): Boolean =
        id.isNotEmpty() &&
            id.length <= 128 &&
            id.all { it.isLowerCase() || it.isDigit() || it == '.' || it == '-' || it == '_' } &&
            !id.startsWith(".") &&
            !id.endsWith(".")

    /**
     * Total risk score of requested capabilities.
     */
    public fun riskScore(): Int = capabilities.sumOf { capabilityRisk(it) }

    /**
     * Returns true when the plugin is compatible with a host API version.
     */
    public fun supportsHost(hostApi: SemVer): Boolean = parseVersionRange(hostApiRange)?.contains(hostApi) ?: false

    /**
     * Canonical manifest text used for hashing and signing.
     */
    public fun canonical(): String {
        val builder = StringBuilder()
        builder.append("id=").append(id).append('\n')
        builder.append("name=").append(name).append('\n')
        builder.append("version=").append(version).append('\n')
        builder.append("publisher=").append(publisher).append('\n')
        builder.append("hostApi=").append(hostApiRange).append('\n')
        builder.append("entryPoint=").append(entryPoint).append('\n')
        builder.append("license=").append(license).append('\n')
        builder.append("capabilities=").append(capabilities.map { it.name }.sorted().joinToString(",")).append('\n')
        builder.append("targets=").append(targets.map { it.name }.sorted().joinToString(",")).append('\n')
        for (contribution in contributions.sortedBy { it.kind.name + it.id }) {
            builder
                .append(
                    "contribution=",
                ).append(contribution.kind.name)
                .append(':')
                .append(contribution.id)
                .append('\n')
        }
        for (dependency in dependencies.sortedBy { it.pluginId }) {
            builder
                .append("dependency=")
                .append(dependency.pluginId)
                .append('@')
                .append(dependency.rangeText)
                .append(if (dependency.optional) "?" else "")
                .append('\n')
        }
        return builder.toString()
    }

    /**
     * Content hash of the canonical manifest.
     */
    public fun hash(): String = MtHashing.sha256Hex(canonical())
}

/**
 * Signed plugin package descriptor.
 */
public data class PluginPackage(
    val manifest: PluginManifest,
    val payloadHash: String,
    val signature: String = "",
    val signerKeyId: String = "",
    val signedAtMillis: Long = 0,
) {
    /**
     * Payload that the signature covers: manifest hash plus payload hash.
     */
    public fun signedPayload(): String = manifest.hash() + "\n" + payloadHash + "\n" + manifest.version
}

/**
 * Trust level assigned to a publisher or package.
 */
public enum class TrustLevel {
    UNTRUSTED,
    COMMUNITY,
    VERIFIED,
    FIRST_PARTY,
}

/**
 * Publisher record in the trust store.
 */
public data class PublisherTrust(
    val publisher: String,
    val level: TrustLevel,
    val keyId: String,
    val keyFingerprint: String,
    val revoked: Boolean = false,
)

/**
 * Diagnostic produced by plugin validation.
 */
public data class PluginDiagnostic(
    val code: String,
    val severity: ProtoSeverity,
    val message: String,
    val pluginId: String = "",
) {
    /**
     * Returns true when installation must be blocked.
     */
    public fun isBlocking(): Boolean = severity == ProtoSeverity.ERROR
}

/**
 * Validates manifest structure without trust or policy checks.
 */
public fun validateManifest(manifest: PluginManifest): List<PluginDiagnostic> {
    val diagnostics = mutableListOf<PluginDiagnostic>()

    fun error(
        code: String,
        message: String,
    ) {
        diagnostics += PluginDiagnostic(code, ProtoSeverity.ERROR, message, manifest.id)
    }

    fun warning(
        code: String,
        message: String,
    ) {
        diagnostics += PluginDiagnostic(code, ProtoSeverity.WARNING, message, manifest.id)
    }
    if (!manifest.hasValidId()) error("PLUGIN_ID_INVALID", "Plugin id is invalid: " + manifest.id)
    if (manifest.name.isBlank()) error("PLUGIN_NAME_MISSING", "Plugin name is missing")
    if (manifest.publisher.isBlank()) error("PLUGIN_PUBLISHER_MISSING", "Plugin publisher is missing")
    if (parseVersionRange(manifest.hostApiRange) == null) {
        error("PLUGIN_HOST_RANGE_INVALID", "Host API range does not parse: " + manifest.hostApiRange)
    }
    if (manifest.entryPoint.isBlank()) warning("PLUGIN_ENTRY_MISSING", "Plugin declares no entry point")
    if (manifest.license.isBlank()) warning("PLUGIN_LICENSE_MISSING", "Plugin declares no license")
    if (manifest.contributions.isEmpty()) warning("PLUGIN_NO_CONTRIBUTIONS", "Plugin contributes nothing")
    val contributionIds = manifest.contributions.map { it.kind.name + ":" + it.id }
    if (contributionIds.size != contributionIds.distinct().size) {
        error("PLUGIN_CONTRIBUTION_DUPLICATE", "Duplicate contribution ids")
    }
    for (dependency in manifest.dependencies) {
        if (dependency.pluginId == manifest.id) {
            error("PLUGIN_SELF_DEPENDENCY", "Plugin depends on itself")
        }
        if (dependency.range() == null) {
            error("PLUGIN_DEPENDENCY_RANGE_INVALID", "Dependency range does not parse: " + dependency.rangeText)
        }
    }
    if (PluginCapability.CUSTOM_TARGET in manifest.capabilities &&
        manifest.contributions.none { it.kind == ContributionKind.TARGET_BACKEND }
    ) {
        warning("PLUGIN_TARGET_CAPABILITY_UNUSED", "Custom target capability without a target contribution")
    }
    if (PluginCapability.NETWORK in manifest.capabilities && manifest.description.isBlank()) {
        warning("PLUGIN_NETWORK_UNDOCUMENTED", "Network capability should be documented in the description")
    }
    return diagnostics
}
