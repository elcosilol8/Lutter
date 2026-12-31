package dev.rotalex.lutter.analysis.multitarget

/**
 * Signing key identity derived from a secret key material string.
 *
 * The host stores only the fingerprint; the secret itself never leaves the
 * publisher. Verification uses HMAC so this module stays dependency free,
 * and the fingerprint lets users compare keys out of band.
 */
public data class SigningKey(
    val keyId: String,
    val secret: String,
) {
    /**
     * Public fingerprint of the key.
     */
    public fun fingerprint(): String = MtHashing.fingerprint(MtHashing.sha256Hex("key:" + secret))

    /**
     * Signs a payload.
     */
    public fun sign(payload: String): String = MtHashing.hmacSha256Hex(secret, payload)
}

/**
 * Verifies a signature against a secret in constant time.
 */
public fun verifySignature(
    secret: String,
    payload: String,
    signature: String,
): Boolean = MtHashing.constantTimeEquals(MtHashing.hmacSha256Hex(secret, payload), signature.lowercase())

/**
 * Revocation entry for a key, publisher or specific package hash.
 */
public data class Revocation(
    val subject: String,
    val reason: String,
    val revokedAtMillis: Long = 0,
    val appliesToVersionsBelow: SemVer? = null,
) {
    /**
     * Returns true when this revocation covers a version.
     */
    public fun covers(version: SemVer): Boolean = appliesToVersionsBelow == null || version < appliesToVersionsBelow
}

/**
 * Trust store: publisher records, known keys and revocations.
 */
public class TrustStore {
    private val publishers = LinkedHashMap<String, PublisherTrust>()
    private val keySecrets = LinkedHashMap<String, String>()
    private val revocations = mutableListOf<Revocation>()

    /**
     * Registers a publisher with its verification secret.
     *
     * In production the secret stands in for a public key; only its
     * fingerprint is exposed through publisher records.
     */
    public fun registerPublisher(
        publisher: String,
        level: TrustLevel,
        key: SigningKey,
    ) {
        publishers[publisher] =
            PublisherTrust(
                publisher = publisher,
                level = level,
                keyId = key.keyId,
                keyFingerprint = key.fingerprint(),
            )
        keySecrets[key.keyId] = key.secret
    }

    /**
     * Publisher record, when known.
     */
    public fun publisher(name: String): PublisherTrust? = publishers[name]

    /**
     * Trust level of a publisher, untrusted when unknown or revoked.
     */
    public fun levelOf(publisher: String): TrustLevel {
        val record = publishers[publisher] ?: return TrustLevel.UNTRUSTED
        if (record.revoked || isRevoked(publisher) || isRevoked(record.keyId)) return TrustLevel.UNTRUSTED
        return record.level
    }

    /**
     * Adds a revocation.
     */
    public fun revoke(revocation: Revocation) {
        revocations += revocation
    }

    /**
     * Returns true when a subject is revoked for a version.
     */
    public fun isRevoked(
        subject: String,
        version: SemVer? = null,
    ): Boolean = revocations.any { it.subject == subject && (version == null || it.covers(version)) }

    /**
     * Revocations applying to a package.
     */
    public fun revocationsFor(pkg: PluginPackage): List<Revocation> =
        revocations.filter { revocation ->
            (
                revocation.subject == pkg.manifest.publisher ||
                    revocation.subject == pkg.signerKeyId ||
                    revocation.subject == pkg.payloadHash ||
                    revocation.subject == pkg.manifest.id
            ) &&
                revocation.covers(pkg.manifest.version)
        }

    /**
     * Verification secret for a key id, host side only.
     */
    public fun secretFor(keyId: String): String? = keySecrets[keyId]
}

/**
 * Outcome of verifying a plugin package.
 */
public data class PackageVerification(
    val signatureValid: Boolean,
    val payloadHashValid: Boolean,
    val trustLevel: TrustLevel,
    val revocations: List<Revocation>,
    val diagnostics: List<PluginDiagnostic>,
) {
    /**
     * Returns true when the package may be installed under a minimum trust.
     */
    public fun acceptable(minimumTrust: TrustLevel): Boolean =
        signatureValid &&
            payloadHashValid &&
            revocations.isEmpty() &&
            trustLevel.ordinal >= minimumTrust.ordinal &&
            diagnostics.none { it.isBlocking() }
}

/**
 * Signs a package with a publisher key.
 */
public fun signPackage(
    manifest: PluginManifest,
    payload: String,
    key: SigningKey,
    atMillis: Long = 0,
): PluginPackage {
    val unsigned =
        PluginPackage(
            manifest = manifest,
            payloadHash = MtHashing.sha256Hex(payload),
            signerKeyId = key.keyId,
            signedAtMillis = atMillis,
        )
    return unsigned.copy(signature = key.sign(unsigned.signedPayload()))
}

/**
 * Verifies signature, payload hash, trust and revocations of a package.
 */
public fun verifyPackage(
    pkg: PluginPackage,
    payload: String,
    trustStore: TrustStore,
    nowMillis: Long = 0,
    maxSignatureAgeMillis: Long = 0,
): PackageVerification {
    val diagnostics = mutableListOf<PluginDiagnostic>()
    val payloadHashValid = MtHashing.constantTimeEquals(MtHashing.sha256Hex(payload), pkg.payloadHash.lowercase())
    if (!payloadHashValid) {
        diagnostics +=
            PluginDiagnostic(
                "PLUGIN_PAYLOAD_HASH_MISMATCH",
                ProtoSeverity.ERROR,
                "Payload does not match its declared hash",
                pkg.manifest.id,
            )
    }
    val secret = trustStore.secretFor(pkg.signerKeyId)
    val signatureValid =
        when {
            pkg.signature.isEmpty() -> {
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_UNSIGNED",
                        ProtoSeverity.ERROR,
                        "Package is not signed",
                        pkg.manifest.id,
                    )
                false
            }

            secret == null -> {
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_SIGNER_UNKNOWN",
                        ProtoSeverity.ERROR,
                        "Signer key " + pkg.signerKeyId + " is not in the trust store",
                        pkg.manifest.id,
                    )
                false
            }

            else -> {
                verifySignature(secret, pkg.signedPayload(), pkg.signature).also { valid ->
                    if (!valid) {
                        diagnostics +=
                            PluginDiagnostic(
                                "PLUGIN_SIGNATURE_INVALID",
                                ProtoSeverity.ERROR,
                                "Package signature does not verify",
                                pkg.manifest.id,
                            )
                    }
                }
            }
        }
    val publisher = trustStore.publisher(pkg.manifest.publisher)
    if (publisher != null && publisher.keyId != pkg.signerKeyId) {
        diagnostics +=
            PluginDiagnostic(
                "PLUGIN_SIGNER_MISMATCH",
                ProtoSeverity.ERROR,
                "Package signed by " + pkg.signerKeyId + " but publisher key is " + publisher.keyId,
                pkg.manifest.id,
            )
    }
    if (maxSignatureAgeMillis > 0 && nowMillis > 0 && nowMillis - pkg.signedAtMillis > maxSignatureAgeMillis) {
        diagnostics +=
            PluginDiagnostic(
                "PLUGIN_SIGNATURE_STALE",
                ProtoSeverity.WARNING,
                "Package signature is older than the allowed age",
                pkg.manifest.id,
            )
    }
    val revocations = trustStore.revocationsFor(pkg)
    for (revocation in revocations) {
        diagnostics +=
            PluginDiagnostic(
                "PLUGIN_REVOKED",
                ProtoSeverity.ERROR,
                "Revoked: " + revocation.subject + " (" + revocation.reason + ")",
                pkg.manifest.id,
            )
    }
    diagnostics += validateManifest(pkg.manifest)
    return PackageVerification(
        signatureValid = signatureValid,
        payloadHashValid = payloadHashValid,
        trustLevel = trustStore.levelOf(pkg.manifest.publisher),
        revocations = revocations,
        diagnostics = diagnostics,
    )
}

/**
 * Permission grant state for one capability.
 */
public enum class GrantState {
    GRANTED,
    DENIED,
    ASK,
}

/**
 * User and organization permission policy.
 */
public data class PermissionPolicy(
    val grants: Map<PluginCapability, GrantState> = emptyMap(),
    val organizationCeiling: Set<PluginCapability> = PluginCapability.entries.toSet(),
    val minimumTrust: TrustLevel = TrustLevel.COMMUNITY,
    val allowUnsigned: Boolean = false,
    val maxRiskScore: Int = 25,
) {
    /**
     * Effective grant for a capability: organization ceiling wins over user.
     */
    public fun effectiveGrant(
        capability: PluginCapability,
        trust: TrustLevel,
    ): GrantState {
        if (capability !in organizationCeiling) return GrantState.DENIED
        grants[capability]?.let { return it }
        return when {
            capabilityRisk(capability) <= 2 -> GrantState.GRANTED
            trust == TrustLevel.FIRST_PARTY && capabilityRisk(capability) <= 5 -> GrantState.GRANTED
            capability == PluginCapability.EXECUTE_PROCESS -> GrantState.DENIED
            else -> GrantState.ASK
        }
    }

    /**
     * Capabilities of a manifest that would be denied outright.
     */
    public fun deniedCapabilities(
        manifest: PluginManifest,
        trust: TrustLevel,
    ): Set<PluginCapability> = manifest.capabilities.filter { effectiveGrant(it, trust) == GrantState.DENIED }.toSet()

    /**
     * Capabilities of a manifest that need an explicit user decision.
     */
    public fun capabilitiesNeedingConsent(
        manifest: PluginManifest,
        trust: TrustLevel,
    ): Set<PluginCapability> = manifest.capabilities.filter { effectiveGrant(it, trust) == GrantState.ASK }.toSet()

    /**
     * Returns a copy with one grant decided.
     */
    public fun decide(
        capability: PluginCapability,
        state: GrantState,
    ): PermissionPolicy = copy(grants = grants + (capability to state))
}

/**
 * Install decision for a package under a policy.
 */
public data class InstallDecision(
    val allowed: Boolean,
    val needsConsent: Set<PluginCapability>,
    val denied: Set<PluginCapability>,
    val reasons: List<String>,
)

/**
 * Decides whether a verified package may install under a policy.
 */
public fun decideInstall(
    pkg: PluginPackage,
    verification: PackageVerification,
    policy: PermissionPolicy,
): InstallDecision {
    val reasons = mutableListOf<String>()
    val trust = verification.trustLevel
    if (!verification.signatureValid && !policy.allowUnsigned) {
        reasons += "package signature is not valid"
    }
    if (!verification.payloadHashValid) reasons += "payload hash mismatch"
    if (verification.revocations.isNotEmpty()) reasons += "package or publisher is revoked"
    if (trust.ordinal < policy.minimumTrust.ordinal) {
        reasons += "trust level " + trust.name + " is below required " + policy.minimumTrust.name
    }
    if (pkg.manifest.riskScore() > policy.maxRiskScore) {
        reasons += "risk score " + pkg.manifest.riskScore() + " exceeds policy maximum " + policy.maxRiskScore
    }
    val denied = policy.deniedCapabilities(pkg.manifest, trust)
    if (denied.isNotEmpty()) {
        reasons += "denied capabilities: " + denied.joinToString(", ") { it.name }
    }
    val consent = policy.capabilitiesNeedingConsent(pkg.manifest, trust)
    return InstallDecision(
        allowed = reasons.isEmpty(),
        needsConsent = consent,
        denied = denied,
        reasons = reasons,
    )
}

/**
 * Permission prompt model shown before installing a plugin.
 */
public data class PermissionPrompt(
    val pluginName: String,
    val publisher: String,
    val trustLevel: TrustLevel,
    val lines: List<String>,
    val riskScore: Int,
) {
    /**
     * Plain text rendering of the prompt.
     */
    public fun render(): String {
        val builder = StringBuilder()
        builder
            .append(pluginName)
            .append(" by ")
            .append(publisher)
            .append(" (")
            .append(trustLevel.name.lowercase())
            .append(")\n")
        for (line in lines) builder.append("- ").append(line).append('\n')
        builder.append("Risk score: ").append(riskScore).append('\n')
        return builder.toString()
    }
}

/**
 * Builds the permission prompt for a manifest.
 */
public fun permissionPrompt(
    manifest: PluginManifest,
    trust: TrustLevel,
): PermissionPrompt =
    PermissionPrompt(
        pluginName = manifest.name,
        publisher = manifest.publisher,
        trustLevel = trust,
        lines =
            manifest.capabilities
                .sortedByDescending { capabilityRisk(it) }
                .map { capabilityDescription(it) },
        riskScore = manifest.riskScore(),
    )
