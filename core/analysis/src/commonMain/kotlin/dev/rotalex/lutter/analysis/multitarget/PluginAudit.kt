package dev.rotalex.lutter.analysis.multitarget

/**
 * Capability change between two plugin versions.
 */
public data class CapabilityDiff(
    val added: Set<PluginCapability>,
    val removed: Set<PluginCapability>,
    val riskDelta: Int,
) {
    /**
     * Returns true when consent must be requested again.
     */
    public fun needsConsent(): Boolean = added.isNotEmpty()

    /**
     * Human readable lines for an update prompt.
     */
    public fun lines(): List<String> {
        val result = mutableListOf<String>()
        for (capability in added.sortedByDescending { capabilityRisk(it) }) {
            result += "new permission: " + capabilityDescription(capability)
        }
        for (capability in removed.sorted()) {
            result += "permission dropped: " + capabilityDescription(capability)
        }
        return result
    }
}

/**
 * Diffs capabilities between two manifests of the same plugin.
 */
public fun capabilityDiff(
    old: PluginManifest,
    new: PluginManifest,
): CapabilityDiff =
    CapabilityDiff(
        added = new.capabilities - old.capabilities,
        removed = old.capabilities - new.capabilities,
        riskDelta = new.riskScore() - old.riskScore(),
    )

/**
 * Audit finding over an installed plugin set.
 */
public data class PluginAuditFinding(
    val pluginId: String,
    val severity: ProtoSeverity,
    val message: String,
)

/**
 * Audits an installed set against policy, trust and host compatibility.
 */
public fun auditInstalledPlugins(
    manifests: List<PluginManifest>,
    hostApi: SemVer,
    policy: PermissionPolicy,
    trustStore: TrustStore,
): List<PluginAuditFinding> {
    val findings = mutableListOf<PluginAuditFinding>()
    for (manifest in manifests) {
        val trust = trustStore.levelOf(manifest.publisher)
        if (!manifest.supportsHost(hostApi)) {
            findings +=
                PluginAuditFinding(
                    manifest.id,
                    ProtoSeverity.ERROR,
                    "does not support host API " + hostApi + " (range " + manifest.hostApiRange + ")",
                )
        }
        if (trust.ordinal < policy.minimumTrust.ordinal) {
            findings +=
                PluginAuditFinding(
                    manifest.id,
                    ProtoSeverity.WARNING,
                    "publisher trust " + trust.name + " is below policy minimum",
                )
        }
        val denied = policy.deniedCapabilities(manifest, trust)
        if (denied.isNotEmpty()) {
            findings +=
                PluginAuditFinding(
                    manifest.id,
                    ProtoSeverity.ERROR,
                    "requests denied capabilities: " + denied.joinToString(", ") { it.name },
                )
        }
        if (manifest.riskScore() > policy.maxRiskScore) {
            findings +=
                PluginAuditFinding(
                    manifest.id,
                    ProtoSeverity.WARNING,
                    "risk score " + manifest.riskScore() + " exceeds policy maximum " + policy.maxRiskScore,
                )
        }
        if (PluginCapability.EXECUTE_PROCESS in manifest.capabilities && trust != TrustLevel.FIRST_PARTY) {
            findings +=
                PluginAuditFinding(
                    manifest.id,
                    ProtoSeverity.ERROR,
                    "process execution is restricted to first party plugins",
                )
        }
        for (diagnostic in validateManifest(manifest).filter { it.isBlocking() }) {
            findings += PluginAuditFinding(manifest.id, ProtoSeverity.ERROR, diagnostic.message)
        }
    }
    for (diagnostic in contributionCollisions(manifests)) {
        findings += PluginAuditFinding("", ProtoSeverity.ERROR, diagnostic.message)
    }
    return findings.sortedWith(compareBy({ it.severity.ordinal }, { it.pluginId }, { it.message }))
}

/**
 * Least privilege suggestion: capabilities declared but never used.
 */
public fun unusedCapabilities(
    manifest: PluginManifest,
    usage: PluginUsage,
): Set<PluginCapability> =
    manifest.capabilities
        .filter { capability ->
            (usage.capabilityCalls[capability] ?: 0) == 0
        }.toSet()

/**
 * Suggested manifest with unused capabilities removed.
 */
public fun leastPrivilegeManifest(
    manifest: PluginManifest,
    usage: PluginUsage,
): PluginManifest = manifest.copy(capabilities = manifest.capabilities - unusedCapabilities(manifest, usage))

/**
 * Sandbox escape attempt classification from an audit log.
 */
public data class EscapeReport(
    val pathAttempts: Int,
    val networkAttempts: Int,
    val capabilityAttempts: Int,
    val quotaDenials: Int,
) {
    /**
     * Total denied attempts.
     */
    public fun total(): Int = pathAttempts + networkAttempts + capabilityAttempts + quotaDenials

    /**
     * Returns true when the pattern looks like probing rather than bugs.
     */
    public fun looksLikeProbing(): Boolean = pathAttempts + networkAttempts >= 5
}

/**
 * Classifies denials in an audit log.
 */
public fun classifyDenials(log: AuditLog): EscapeReport {
    var paths = 0
    var network = 0
    var capabilities = 0
    var quotas = 0
    for (event in log.denials()) {
        when {
            event.detail.contains("quota") || event.detail.contains("limit") -> quotas++
            event.action.startsWith("read:") || event.action.startsWith("write:") -> paths++
            event.action.startsWith("network:") -> network++
            event.action.startsWith("capability:") -> capabilities++
            else -> capabilities++
        }
    }
    return EscapeReport(paths, network, capabilities, quotas)
}
