package dev.rotalex.lutter.analysis.multitarget

/**
 * Evidence item attached to a release: test report, benchmark or audit.
 */
public data class EvidenceItem(
    val kind: String,
    val name: String,
    val contentHash: String,
    val passed: Boolean,
    val detail: String = "",
)

/**
 * Signed evidence bundle for a release.
 */
public data class EvidenceBundle(
    val version: SemVer,
    val items: List<EvidenceItem>,
    val signature: String = "",
) {
    /**
     * Canonical payload covered by the signature.
     */
    public fun payload(): String {
        val builder = StringBuilder()
        builder.append("evidence\n").append(version).append('\n')
        for (item in items.sortedWith(compareBy({ it.kind }, { it.name }))) {
            builder
                .append(item.kind)
                .append('|')
                .append(item.name)
                .append('|')
                .append(item.contentHash)
                .append('|')
                .append(item.passed)
                .append('\n')
        }
        return builder.toString()
    }

    /**
     * Returns true when every evidence item passed.
     */
    public fun allPassed(): Boolean = items.isNotEmpty() && items.all { it.passed }

    /**
     * Items of one kind.
     */
    public fun ofKind(kind: String): List<EvidenceItem> = items.filter { it.kind == kind }

    /**
     * Missing required evidence kinds.
     */
    public fun missingKinds(required: Set<String>): Set<String> = required - items.map { it.kind }.toSet()
}

/**
 * Builds an evidence item from content.
 */
public fun evidenceFromContent(
    kind: String,
    name: String,
    content: String,
    passed: Boolean,
    detail: String = "",
): EvidenceItem = EvidenceItem(kind, name, MtHashing.sha256Hex(content), passed, detail)

/**
 * Signs an evidence bundle.
 */
public fun signEvidence(
    bundle: EvidenceBundle,
    key: String,
): EvidenceBundle = bundle.copy(signature = MtHashing.hmacSha256Hex(key, bundle.payload()))

/**
 * Verifies an evidence bundle signature and completeness.
 */
public fun verifyEvidence(
    bundle: EvidenceBundle,
    key: String,
    requiredKinds: Set<String> = setOf("tests", "api-freeze", "changelog"),
): List<String> {
    val problems = mutableListOf<String>()
    val expected = MtHashing.hmacSha256Hex(key, bundle.payload())
    if (!MtHashing.constantTimeEquals(expected, bundle.signature.lowercase())) {
        problems += "evidence signature does not verify"
    }
    for (kind in bundle.missingKinds(requiredKinds).sorted()) {
        problems += "missing evidence: " + kind
    }
    for (item in bundle.items.filter { !it.passed }) {
        problems += "failed evidence: " + item.kind + "/" + item.name
    }
    return problems
}

/**
 * Reproducibility check: two builds of the same version must match hashes.
 */
public data class ReproducibilityResult(
    val reproducible: Boolean,
    val differingArtifacts: List<String>,
    val missingArtifacts: List<String>,
)

/**
 * Compares artifact hashes between two builds.
 */
public fun checkReproducible(
    first: List<ReleaseArtifact>,
    second: List<ReleaseArtifact>,
): ReproducibilityResult {
    val firstByName = first.associateBy { it.name }
    val secondByName = second.associateBy { it.name }
    val differing =
        (firstByName.keys intersect secondByName.keys)
            .filter { firstByName[it]?.sha256 != secondByName[it]?.sha256 }
            .sorted()
    val missing = ((firstByName.keys - secondByName.keys) + (secondByName.keys - firstByName.keys)).sorted()
    return ReproducibilityResult(
        reproducible = differing.isEmpty() && missing.isEmpty(),
        differingArtifacts = differing,
        missingArtifacts = missing,
    )
}
