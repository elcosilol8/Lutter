package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Support state of a released version line.
 */
public enum class SupportState {
    ACTIVE,
    MAINTENANCE,
    END_OF_LIFE,
}

/**
 * Deprecation lifecycle stage of a declaration.
 */
public enum class DeprecationStage {
    NONE,
    ANNOUNCED,
    DEPRECATED,
    REMOVAL_SCHEDULED,
    REMOVED,
}

/**
 * Deprecation record with the versions that bound its lifecycle.
 */
public data class Deprecation(
    val qualifiedName: String,
    val deprecatedIn: SemVer,
    val removalIn: SemVer? = null,
    val replacedBy: String = "",
    val reason: String = "",
) {
    /**
     * Stage of this deprecation at a given version.
     */
    public fun stageAt(version: SemVer): DeprecationStage =
        when {
            removalIn != null && version >= removalIn -> DeprecationStage.REMOVED
            removalIn != null && version >= deprecatedIn -> DeprecationStage.REMOVAL_SCHEDULED
            version >= deprecatedIn -> DeprecationStage.DEPRECATED
            else -> DeprecationStage.ANNOUNCED
        }

    /**
     * Warning text for consumers compiling against a version.
     */
    public fun warningAt(version: SemVer): String? =
        when (stageAt(version)) {
            DeprecationStage.DEPRECATED, DeprecationStage.REMOVAL_SCHEDULED -> {
                qualifiedName + " is deprecated since " + deprecatedIn +
                    (if (replacedBy.isNotEmpty()) "; use " + replacedBy else "") +
                    (if (removalIn != null) "; removal in " + removalIn else "")
            }

            DeprecationStage.REMOVED -> {
                qualifiedName + " was removed in " + removalIn
            }

            else -> {
                null
            }
        }

    /**
     * Returns true when the removal version respects a minimum grace period.
     */
    public fun hasGracePeriod(minimumMinorReleases: Int = 1): Boolean {
        val removal = removalIn ?: return true
        if (removal.major > deprecatedIn.major) return true
        return removal.minor - deprecatedIn.minor >= minimumMinorReleases
    }
}

/**
 * Compatibility of one consumer usage with a new API surface.
 */
public data class UsageCheck(
    val qualifiedName: String,
    val exists: Boolean,
    val deprecated: Boolean,
    val breaking: Boolean,
    val message: String,
)

/**
 * Checks consumer usages against a surface and its diff.
 */
public fun checkUsages(
    usages: List<String>,
    newSurface: ApiSurface,
    diff: ApiDiff,
): List<UsageCheck> {
    val breakingNames = diff.breakingChanges().map { it.qualifiedName }.toSet()
    return usages.sorted().map { usage ->
        val declaration = newSurface.declaration(usage)
        when {
            declaration == null -> {
                UsageCheck(
                    usage,
                    exists = false,
                    deprecated = false,
                    breaking = true,
                    message = usage + " no longer exists",
                )
            }

            usage in breakingNames -> {
                UsageCheck(
                    usage,
                    exists = true,
                    deprecated = declaration.stability == ApiStability.DEPRECATED,
                    breaking = true,
                    message = usage + " changed incompatibly",
                )
            }

            declaration.stability == ApiStability.DEPRECATED -> {
                UsageCheck(
                    usage,
                    exists = true,
                    deprecated = true,
                    breaking = false,
                    message =
                        usage + " is deprecated" +
                            if (declaration.replacedBy.isNotEmpty()) "; use " + declaration.replacedBy else "",
                )
            }

            else -> {
                UsageCheck(usage, exists = true, deprecated = false, breaking = false, message = "ok")
            }
        }
    }
}

/**
 * Compatibility matrix cell: one target at one version.
 */
public data class CompatibilityCell(
    val target: MtTarget,
    val version: SemVer,
    val supported: Boolean,
    val notes: String = "",
)

/**
 * Target by version compatibility matrix.
 */
public class CompatibilityMatrix(
    cells: List<CompatibilityCell>,
) {
    private val byKey: Map<Pair<MtTarget, String>, CompatibilityCell> =
        cells.associateBy { it.target to it.version.toString() }
    private val all: List<CompatibilityCell> = cells

    /**
     * Returns true when a target is supported at a version.
     */
    public fun isSupported(
        target: MtTarget,
        version: SemVer,
    ): Boolean = byKey[target to version.toString()]?.supported ?: false

    /**
     * Targets supported at a version.
     */
    public fun supportedTargets(version: SemVer): List<MtTarget> =
        all.filter { it.version == version && it.supported }.map { it.target }.distinct()

    /**
     * Versions supporting a target, ascending.
     */
    public fun supportedVersions(target: MtTarget): List<SemVer> =
        all
            .filter { it.target == target && it.supported }
            .map { it.version }
            .distinct()
            .sorted()

    /**
     * First version supporting a target.
     */
    public fun sinceVersion(target: MtTarget): SemVer? = supportedVersions(target).firstOrNull()

    /**
     * Markdown table of the matrix.
     */
    public fun toMarkdown(): String {
        val versions = all.map { it.version }.distinct().sorted()
        val targets = MtTarget.entries.filter { target -> all.any { it.target == target } }
        val builder = StringBuilder()
        builder.append("| target |")
        for (version in versions) builder.append(' ').append(version).append(" |")
        builder.append("\n| --- |")
        for (version in versions) builder.append(" --- |")
        builder.append('\n')
        for (target in targets) {
            builder.append("| ").append(target.name).append(" |")
            for (version in versions) {
                builder.append(' ').append(if (isSupported(target, version)) "yes" else "no").append(" |")
            }
            builder.append('\n')
        }
        return builder.toString()
    }
}

/**
 * One artifact produced by a release.
 */
public data class ReleaseArtifact(
    val name: String,
    val target: MtTarget? = null,
    val sizeBytes: Long = 0,
    val sha256: String = "",
    val kind: String = "library",
) {
    /**
     * Returns true when the checksum looks like a SHA-256 hex digest.
     */
    public fun hasValidChecksum(): Boolean = sha256.length == 64 && sha256.all { it in "0123456789abcdef" }
}

/**
 * Builds an artifact record from content, computing its checksum.
 */
public fun artifactFromContent(
    name: String,
    content: String,
    target: MtTarget? = null,
    kind: String = "library",
): ReleaseArtifact =
    ReleaseArtifact(
        name = name,
        target = target,
        sizeBytes = content.encodeToByteArray().size.toLong(),
        sha256 = MtHashing.sha256Hex(content),
        kind = kind,
    )

/**
 * Release gate that must pass before publishing.
 */
public enum class ReleaseGate {
    TESTS_GREEN,
    API_FROZEN,
    CHANGELOG_WRITTEN,
    VERSION_BUMP_VALID,
    ARTIFACTS_CHECKSUMMED,
    NO_BREAKING_WITHOUT_MAJOR,
    DEPRECATIONS_HAVE_GRACE,
    COMPATIBILITY_MATRIX_UPDATED,
    SIGNATURE_PRESENT,
}

/**
 * Inputs evaluated by release gates.
 */
public data class ReleaseInputs(
    val version: SemVer,
    val previousVersion: SemVer,
    val testsGreen: Boolean,
    val apiDiff: ApiDiff?,
    val changelog: Changelog?,
    val artifacts: List<ReleaseArtifact> = emptyList(),
    val deprecations: List<Deprecation> = emptyList(),
    val signature: String = "",
    val matrixUpdated: Boolean = false,
)

/**
 * Outcome of one release gate.
 */
public data class GateResult(
    val gate: ReleaseGate,
    val passed: Boolean,
    val detail: String = "",
)

/**
 * Evaluates every release gate against the inputs.
 */
public fun evaluateReleaseGates(inputs: ReleaseInputs): List<GateResult> {
    val diff = inputs.apiDiff
    return listOf(
        GateResult(
            ReleaseGate.TESTS_GREEN,
            inputs.testsGreen,
            if (inputs.testsGreen) "" else "test suite is not green",
        ),
        GateResult(
            ReleaseGate.API_FROZEN,
            diff == null || diff.versionSatisfiesBump(),
            if (diff != null && !diff.versionSatisfiesBump()) "API drift exceeds the declared bump" else "",
        ),
        GateResult(
            ReleaseGate.CHANGELOG_WRITTEN,
            inputs.changelog != null && !inputs.changelog.isEmpty(),
            if (inputs.changelog == null) "no changelog generated" else "",
        ),
        GateResult(
            ReleaseGate.VERSION_BUMP_VALID,
            inputs.version > inputs.previousVersion,
            inputs.previousVersion.toString() + " -> " + inputs.version,
        ),
        GateResult(
            ReleaseGate.ARTIFACTS_CHECKSUMMED,
            inputs.artifacts.isNotEmpty() && inputs.artifacts.all { it.hasValidChecksum() },
            inputs.artifacts.count { !it.hasValidChecksum() }.toString() + " artifacts without checksum",
        ),
        GateResult(
            ReleaseGate.NO_BREAKING_WITHOUT_MAJOR,
            diff == null ||
                !diff.hasBreaking() ||
                inputs.version.major > inputs.previousVersion.major ||
                (inputs.previousVersion.isInitialDevelopment() && inputs.version.minor > inputs.previousVersion.minor),
            if (diff != null &&
                diff.hasBreaking()
            ) {
                diff.breakingChanges().size.toString() + " breaking changes"
            } else {
                ""
            },
        ),
        GateResult(
            ReleaseGate.DEPRECATIONS_HAVE_GRACE,
            inputs.deprecations.all { it.hasGracePeriod() },
            inputs.deprecations.filter { !it.hasGracePeriod() }.joinToString(", ") { it.qualifiedName },
        ),
        GateResult(ReleaseGate.COMPATIBILITY_MATRIX_UPDATED, inputs.matrixUpdated),
        GateResult(
            ReleaseGate.SIGNATURE_PRESENT,
            inputs.signature.isNotEmpty(),
            if (inputs.signature.isEmpty()) "release is unsigned" else "",
        ),
    )
}

/**
 * Complete release plan with gate outcomes.
 */
public data class ReleasePlan(
    val version: SemVer,
    val channel: ReleaseChannel,
    val gates: List<GateResult>,
    val artifacts: List<ReleaseArtifact>,
    val changelog: Changelog?,
) {
    /**
     * Returns true when every gate passed.
     */
    public fun isPublishable(): Boolean = gates.all { it.passed }

    /**
     * Failing gates.
     */
    public fun failingGates(): List<GateResult> = gates.filter { !it.passed }

    /**
     * Markdown release checklist.
     */
    public fun checklistMarkdown(): String {
        val builder = StringBuilder()
        builder
            .append("# Release ")
            .append(version)
            .append(" (")
            .append(channel.name.lowercase())
            .append(")\n\n")
        for (gate in gates) {
            builder
                .append("- [")
                .append(if (gate.passed) "x" else " ")
                .append("] ")
                .append(
                    gate.gate.name
                        .lowercase()
                        .replace('_', ' '),
                )
            if (gate.detail.isNotEmpty()) builder.append(" — ").append(gate.detail)
            builder.append('\n')
        }
        builder.append("\nArtifacts:\n\n")
        for (artifact in artifacts) {
            builder
                .append("- ")
                .append(artifact.name)
                .append(" (")
                .append(artifact.sizeBytes)
                .append(" bytes, sha256 ")
                .append(artifact.sha256.take(12))
                .append(")\n")
        }
        return builder.toString()
    }
}

/**
 * Builds a release plan from inputs.
 */
public fun buildReleasePlan(inputs: ReleaseInputs): ReleasePlan =
    ReleasePlan(
        version = inputs.version,
        channel = channelOf(inputs.version),
        gates = evaluateReleaseGates(inputs),
        artifacts = inputs.artifacts,
        changelog = inputs.changelog,
    )

/**
 * Provenance attestation binding artifacts to a version with HMAC.
 */
public data class Provenance(
    val version: SemVer,
    val artifactHashes: Map<String, String>,
    val builderId: String,
    val signature: String,
) {
    /**
     * Canonical payload that was signed.
     */
    public fun payload(): String = provenancePayload(version, artifactHashes, builderId)
}

/**
 * Canonical provenance payload.
 */
public fun provenancePayload(
    version: SemVer,
    artifactHashes: Map<String, String>,
    builderId: String,
): String =
    "version=" + version + "\nbuilder=" + builderId + "\n" +
        artifactHashes.entries.sortedBy { it.key }.joinToString("\n") { it.key + "=" + it.value }

/**
 * Signs provenance with a release key.
 */
public fun signProvenance(
    version: SemVer,
    artifacts: List<ReleaseArtifact>,
    builderId: String,
    releaseKey: String,
): Provenance {
    val hashes = artifacts.associate { it.name to it.sha256 }
    val payload = provenancePayload(version, hashes, builderId)
    return Provenance(version, hashes, builderId, MtHashing.hmacSha256Hex(releaseKey, payload))
}

/**
 * Verifies a provenance signature in constant time.
 */
public fun verifyProvenance(
    provenance: Provenance,
    releaseKey: String,
): Boolean {
    val expected = MtHashing.hmacSha256Hex(releaseKey, provenance.payload())
    return MtHashing.constantTimeEquals(expected, provenance.signature)
}

/**
 * Upgrade step between two versions with its breaking surface.
 */
public data class UpgradeStep(
    val from: SemVer,
    val to: SemVer,
    val breakingChanges: Int,
    val migrationGuide: String = "",
)

/**
 * Finds an upgrade path through intermediate releases.
 *
 * Prefers paths with fewer breaking changes, then fewer steps, so consumers
 * can hop through compatible releases instead of one large jump.
 */
public fun findUpgradePath(
    from: SemVer,
    to: SemVer,
    steps: List<UpgradeStep>,
): List<UpgradeStep> {
    if (from >= to) return emptyList()

    data class Node(
        val version: SemVer,
        val cost: Int,
        val path: List<UpgradeStep>,
    )
    val frontier = mutableListOf(Node(from, 0, emptyList()))
    val bestCost = HashMap<SemVer, Int>()
    bestCost[from] = 0
    var best: Node? = null
    while (frontier.isNotEmpty()) {
        frontier.sortWith(compareBy({ it.cost }, { it.path.size }))
        val current = frontier.removeAt(0)
        if (current.version == to) {
            best = current
            break
        }
        for (step in steps.filter { it.from == current.version && it.to > current.version && it.to <= to }) {
            val cost = current.cost + step.breakingChanges * 10 + 1
            if (cost < (bestCost[step.to] ?: Int.MAX_VALUE)) {
                bestCost[step.to] = cost
                frontier += Node(step.to, cost, current.path + step)
            }
        }
    }
    return best?.path ?: emptyList()
}

/**
 * Support window policy for version lines.
 */
public data class SupportPolicy(
    val activeMinorLines: Int = 2,
    val maintenanceMinorLines: Int = 2,
) {
    /**
     * Support state of a version given the latest release.
     */
    public fun stateOf(
        version: SemVer,
        latest: SemVer,
    ): SupportState {
        if (version.major < latest.major) return SupportState.END_OF_LIFE
        val behind = latest.minor - version.minor
        return when {
            behind < activeMinorLines -> SupportState.ACTIVE
            behind < activeMinorLines + maintenanceMinorLines -> SupportState.MAINTENANCE
            else -> SupportState.END_OF_LIFE
        }
    }
}
