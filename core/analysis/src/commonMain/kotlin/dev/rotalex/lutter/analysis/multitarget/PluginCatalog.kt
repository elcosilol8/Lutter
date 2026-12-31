package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Catalog search query over the plugin registry.
 */
public data class PluginQuery(
    val text: String = "",
    val capability: PluginCapability? = null,
    val target: MtTarget? = null,
    val contribution: ContributionKind? = null,
    val maxRisk: Int = Int.MAX_VALUE,
    val hostApi: SemVer? = null,
)

/**
 * Ranked catalog hit.
 */
public data class PluginHit(
    val manifest: PluginManifest,
    val score: Int,
)

/**
 * Searches latest plugin versions with simple relevance ranking.
 */
public fun searchCatalog(
    registry: PluginRegistry,
    query: PluginQuery,
): List<PluginHit> {
    val terms =
        query.text
            .lowercase()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
    val hits = mutableListOf<PluginHit>()
    for (id in registry.ids()) {
        val manifest = registry.latest(id) ?: continue
        if (query.capability != null && query.capability !in manifest.capabilities) continue
        if (query.target != null && query.target !in manifest.targets) continue
        if (query.contribution != null && manifest.contributions.none { it.kind == query.contribution }) continue
        if (manifest.riskScore() > query.maxRisk) continue
        if (query.hostApi != null && !manifest.supportsHost(query.hostApi)) continue
        var score = 0
        val haystack = (manifest.id + " " + manifest.name + " " + manifest.description).lowercase()
        var allTermsMatch = true
        for (term in terms) {
            when {
                manifest.id.lowercase() == term -> score += 100
                manifest.name.lowercase().contains(term) -> score += 40
                haystack.contains(term) -> score += 10
                else -> allTermsMatch = false
            }
        }
        if (!allTermsMatch) continue
        score += maxOf(0, 20 - manifest.riskScore())
        hits += PluginHit(manifest, score)
    }
    return hits.sortedWith(compareByDescending<PluginHit> { it.score }.thenBy { it.manifest.id })
}

/**
 * Update channel policy for installed plugins.
 */
public data class UpdatePolicy(
    val channel: ReleaseChannel = ReleaseChannel.STABLE,
    val autoUpdatePatch: Boolean = true,
    val autoUpdateMinor: Boolean = false,
    val requireConsentForCapabilities: Boolean = true,
) {
    /**
     * Classifies an update under this policy.
     */
    public fun classify(update: PluginUpdate): UpdateAction {
        if (!channelAccepts(channel, update.available)) return UpdateAction.SKIP_CHANNEL
        if (requireConsentForCapabilities && update.needsConsent()) return UpdateAction.NEEDS_CONSENT
        val sameMajor = update.installed.major == update.available.major
        val sameMinor = sameMajor && update.installed.minor == update.available.minor
        return when {
            sameMinor && autoUpdatePatch -> UpdateAction.AUTO
            sameMajor && autoUpdateMinor -> UpdateAction.AUTO
            else -> UpdateAction.MANUAL
        }
    }
}

/**
 * What to do with a plugin update.
 */
public enum class UpdateAction {
    AUTO,
    MANUAL,
    NEEDS_CONSENT,
    SKIP_CHANNEL,
}

/**
 * Plans updates under a policy, grouped by action.
 */
public fun planUpdates(
    updates: List<PluginUpdate>,
    policy: UpdatePolicy,
): Map<UpdateAction, List<PluginUpdate>> = updates.groupBy { policy.classify(it) }

/**
 * Plugin health score combining trust, risk, freshness and compatibility.
 */
public fun pluginHealthScore(
    manifest: PluginManifest,
    trust: TrustLevel,
    hostApi: SemVer,
    latestKnown: SemVer?,
): Int {
    var score = 50
    score +=
        when (trust) {
            TrustLevel.FIRST_PARTY -> 30
            TrustLevel.VERIFIED -> 20
            TrustLevel.COMMUNITY -> 5
            TrustLevel.UNTRUSTED -> -25
        }
    score -= manifest.riskScore()
    if (!manifest.supportsHost(hostApi)) score -= 30
    if (latestKnown != null && manifest.version < latestKnown) score -= 10
    if (manifest.license.isEmpty()) score -= 5
    if (manifest.description.isEmpty()) score -= 5
    return score.coerceIn(0, 100)
}

/**
 * Recommended plugins for a document profile.
 */
public fun recommendPlugins(
    registry: PluginRegistry,
    targets: Set<MtTarget>,
    hostApi: SemVer,
    limit: Int = 5,
): List<PluginManifest> =
    registry
        .ids()
        .mapNotNull { registry.latest(it) }
        .filter { it.supportsHost(hostApi) }
        .filter { manifest -> targets.isEmpty() || manifest.targets.any { it in targets } }
        .sortedWith(
            compareByDescending<PluginManifest> { manifest ->
                manifest.targets.count { it in targets } * 10 - manifest.riskScore()
            }.thenBy { it.id },
        ).take(limit)
