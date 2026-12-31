package dev.rotalex.lutter.analysis.multitarget

/**
 * Audit event recorded for every sandbox decision.
 */
public data class AuditEvent(
    val atMillis: Long,
    val pluginId: String,
    val action: String,
    val allowed: Boolean,
    val detail: String = "",
)

/**
 * Append only audit log with bounded retention.
 */
public class AuditLog(
    public val maxEvents: Int = 1000,
) {
    private val events = ArrayDeque<AuditEvent>()

    /**
     * Records an event, dropping the oldest beyond capacity.
     */
    public fun record(event: AuditEvent) {
        events.addLast(event)
        while (events.size > maxEvents) events.removeFirst()
    }

    /**
     * All retained events in order.
     */
    public fun events(): List<AuditEvent> = events.toList()

    /**
     * Denied events only.
     */
    public fun denials(): List<AuditEvent> = events.filter { !it.allowed }

    /**
     * Events for one plugin.
     */
    public fun forPlugin(pluginId: String): List<AuditEvent> = events.filter { it.pluginId == pluginId }

    /**
     * Serializes the log as tab separated lines.
     */
    public fun serialize(): String =
        events.joinToString("\n") { event ->
            listOf(
                event.atMillis.toString(),
                event.pluginId,
                event.action,
                if (event.allowed) "allow" else "deny",
                event.detail.replace('\t', ' ').replace('\n', ' '),
            ).joinToString("\t")
        }
}

/**
 * Result of a sandbox check.
 */
public data class SandboxDecision(
    val allowed: Boolean,
    val reason: String = "",
) {
    public companion object {
        /**
         * Allowed decision.
         */
        public val ALLOW: SandboxDecision = SandboxDecision(true)

        /**
         * Denied decision with a reason.
         */
        public fun deny(reason: String): SandboxDecision = SandboxDecision(false, reason)
    }
}

/**
 * Normalizes a relative path, resolving dot segments without touching disk.
 *
 * Returns null when the path escapes its root or is absolute.
 */
public fun normalizeSandboxPath(path: String): String? {
    val cleaned = path.replace('\\', '/').trim()
    if (cleaned.isEmpty()) return null
    if (cleaned.startsWith("/") || cleaned.contains(':')) return null
    val segments = mutableListOf<String>()
    for (segment in cleaned.split('/')) {
        when (segment) {
            "", "." -> {
                Unit
            }

            ".." -> {
                if (segments.isEmpty()) return null
                segments.removeAt(segments.size - 1)
            }

            else -> {
                segments += segment
            }
        }
    }
    if (segments.isEmpty()) return null
    return segments.joinToString("/")
}

/**
 * Returns true when a path stays inside an allowed prefix after normalization.
 */
public fun pathAllowed(
    path: String,
    allowedPrefixes: List<String>,
): Boolean {
    val normalized = normalizeSandboxPath(path) ?: return false
    if (allowedPrefixes.isEmpty()) return true
    return allowedPrefixes.any { prefix ->
        val cleanPrefix = normalizeSandboxPath(prefix) ?: return@any false
        normalized == cleanPrefix || normalized.startsWith(cleanPrefix + "/")
    }
}

/**
 * Extracts the host from a URL text without platform APIs.
 */
public fun urlHost(url: String): String? {
    val schemeEnd = url.indexOf("://")
    if (schemeEnd <= 0) return null
    val rest = url.substring(schemeEnd + 3)
    val host =
        rest
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringAfter('@')
            .substringBefore(':')
    return host.lowercase().ifEmpty { null }
}

/**
 * Returns true when a URL scheme and host pass the allowlist.
 *
 * Allowlist entries are exact hosts or wildcard suffixes starting with a dot.
 */
public fun urlAllowed(
    url: String,
    allowedHosts: List<String>,
    allowedSchemes: Set<String> = setOf("https"),
): Boolean {
    val scheme = url.substringBefore("://", "").lowercase()
    if (scheme !in allowedSchemes) return false
    val host = urlHost(url) ?: return false
    if (allowedHosts.isEmpty()) return false
    return allowedHosts.any { entry ->
        val clean = entry.lowercase()
        if (clean.startsWith(".")) host.endsWith(clean) else host == clean
    }
}

/**
 * Sandbox session enforcing capabilities, quotas, paths and hosts.
 *
 * Every check is audited. Usage accumulates and limit violations deny
 * further work of the exhausted kind.
 */
public class PluginSandbox(
    public val manifest: PluginManifest,
    public val grantedCapabilities: Set<PluginCapability>,
    public val limits: PluginLimits,
    public val allowedPathPrefixes: List<String> = emptyList(),
    public val allowedHosts: List<String> = emptyList(),
    private val clock: () -> Long = { 0L },
    public val auditLog: AuditLog = AuditLog(),
) {
    private var usage: PluginUsage = PluginUsage()
    private var terminated: Boolean = false

    /**
     * Current usage snapshot.
     */
    public fun usage(): PluginUsage = usage

    /**
     * Returns true after terminate was called.
     */
    public fun isTerminated(): Boolean = terminated

    /**
     * Terminates the session; every later check is denied.
     */
    public fun terminate(reason: String = "terminated") {
        terminated = true
        audit("terminate", false, reason)
    }

    private fun audit(
        action: String,
        allowed: Boolean,
        detail: String = "",
    ) {
        auditLog.record(AuditEvent(clock(), manifest.id, action, allowed, detail))
    }

    private fun checkBase(
        capability: PluginCapability,
        action: String,
    ): SandboxDecision {
        if (terminated) {
            audit(action, false, "session terminated")
            return SandboxDecision.deny("session terminated")
        }
        if (capability !in manifest.capabilities) {
            audit(action, false, "capability not declared: " + capability.name)
            return SandboxDecision.deny("capability not declared in manifest: " + capability.name)
        }
        if (capability !in grantedCapabilities) {
            audit(action, false, "capability not granted: " + capability.name)
            return SandboxDecision.deny("capability not granted: " + capability.name)
        }
        return SandboxDecision.ALLOW
    }

    private fun recordCall(
        capability: PluginCapability,
        delta: PluginUsage = PluginUsage(),
    ) {
        usage +=
            delta.copy(
                capabilityCalls = mapOf(capability to 1),
            )
    }

    /**
     * Checks a capability call with no resource cost.
     */
    public fun checkCapability(capability: PluginCapability): SandboxDecision {
        val decision = checkBase(capability, "capability:" + capability.name)
        if (decision.allowed) {
            recordCall(capability)
            audit("capability:" + capability.name, true)
        }
        return decision
    }

    /**
     * Checks reading a file inside the sandbox roots.
     */
    public fun checkReadFile(
        path: String,
        bytes: Long = 0,
    ): SandboxDecision {
        val base = checkBase(PluginCapability.READ_FILES, "read:" + path)
        if (!base.allowed) return base
        if (!pathAllowed(path, allowedPathPrefixes)) {
            audit("read:" + path, false, "path outside allowed roots")
            return SandboxDecision.deny("path outside allowed roots: " + path)
        }
        recordCall(PluginCapability.READ_FILES, PluginUsage(fileBytes = bytes))
        audit("read:" + path, true)
        return SandboxDecision.ALLOW
    }

    /**
     * Checks writing a file, enforcing path and byte quotas.
     */
    public fun checkWriteFile(
        path: String,
        bytes: Long,
    ): SandboxDecision {
        val base = checkBase(PluginCapability.WRITE_FILES, "write:" + path)
        if (!base.allowed) return base
        if (!pathAllowed(path, allowedPathPrefixes)) {
            audit("write:" + path, false, "path outside allowed roots")
            return SandboxDecision.deny("path outside allowed roots: " + path)
        }
        if (usage.fileBytes + bytes > limits.maxFileBytes) {
            audit("write:" + path, false, "file byte quota exceeded")
            return SandboxDecision.deny("file byte quota exceeded")
        }
        if (usage.outputFiles + 1 > limits.maxOutputFiles) {
            audit("write:" + path, false, "output file quota exceeded")
            return SandboxDecision.deny("output file quota exceeded")
        }
        recordCall(PluginCapability.WRITE_FILES, PluginUsage(fileBytes = bytes, outputFiles = 1))
        audit("write:" + path, true)
        return SandboxDecision.ALLOW
    }

    /**
     * Checks a network request against the host allowlist and byte quota.
     */
    public fun checkNetwork(
        url: String,
        bytes: Long = 0,
    ): SandboxDecision {
        val base = checkBase(PluginCapability.NETWORK, "network:" + (urlHost(url) ?: "invalid"))
        if (!base.allowed) return base
        if (!urlAllowed(url, allowedHosts)) {
            audit("network:" + url, false, "host not allowlisted")
            return SandboxDecision.deny("host not allowlisted: " + (urlHost(url) ?: url))
        }
        if (usage.networkBytes + bytes > limits.maxNetworkBytes) {
            audit("network:" + url, false, "network byte quota exceeded")
            return SandboxDecision.deny("network byte quota exceeded")
        }
        recordCall(PluginCapability.NETWORK, PluginUsage(networkBytes = bytes))
        audit("network:" + url, true)
        return SandboxDecision.ALLOW
    }

    /**
     * Reports CPU time consumed; denies and terminates past the limit.
     */
    public fun reportCpu(millis: Long): SandboxDecision {
        usage += PluginUsage(cpuMillis = millis)
        if (usage.cpuMillis > limits.maxCpuMillis) {
            audit("cpu", false, "cpu limit exceeded")
            terminate("cpu limit exceeded")
            return SandboxDecision.deny("cpu limit exceeded")
        }
        return SandboxDecision.ALLOW
    }

    /**
     * Reports peak memory; denies past the limit.
     */
    public fun reportMemory(bytes: Long): SandboxDecision {
        usage += PluginUsage(memoryBytes = bytes)
        if (bytes > limits.maxMemoryBytes) {
            audit("memory", false, "memory limit exceeded")
            return SandboxDecision.deny("memory limit exceeded")
        }
        return SandboxDecision.ALLOW
    }

    /**
     * Checks document size before handing a document to the plugin.
     */
    public fun checkDocumentSize(nodeCount: Int): SandboxDecision {
        usage += PluginUsage(documentNodes = nodeCount)
        if (nodeCount > limits.maxDocumentNodes) {
            audit("document", false, "document too large")
            return SandboxDecision.deny("document exceeds node limit")
        }
        return SandboxDecision.ALLOW
    }

    /**
     * Limit violations of the current usage.
     */
    public fun violations(): List<String> = limits.violations(usage)
}

/**
 * Builds a sandbox from a manifest, policy decisions and host defaults.
 *
 * Granted capabilities are those the policy grants outright plus consent
 * capabilities the user explicitly approved; limits are the intersection of
 * manifest requests and host ceilings.
 */
public fun buildSandbox(
    manifest: PluginManifest,
    trust: TrustLevel,
    policy: PermissionPolicy,
    userApproved: Set<PluginCapability> = emptySet(),
    hostLimits: PluginLimits = PluginLimits(),
    allowedPathPrefixes: List<String> = emptyList(),
    allowedHosts: List<String> = emptyList(),
    clock: () -> Long = { 0L },
): PluginSandbox {
    val granted =
        manifest.capabilities
            .filter { capability ->
                when (policy.effectiveGrant(capability, trust)) {
                    GrantState.GRANTED -> true
                    GrantState.ASK -> capability in userApproved
                    GrantState.DENIED -> false
                }
            }.toSet()
    return PluginSandbox(
        manifest = manifest,
        grantedCapabilities = granted,
        limits = manifest.limits.intersect(hostLimits),
        allowedPathPrefixes = allowedPathPrefixes,
        allowedHosts = allowedHosts,
        clock = clock,
    )
}
