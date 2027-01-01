package dev.rotalex.lutter.analysis.multitarget

/**
 * One stop on a release train.
 */
public data class ReleaseStop(
    val version: SemVer,
    val channel: ReleaseChannel,
    val freezeDay: Int,
    val releaseDay: Int,
    val includedCommits: Int = 0,
) {
    /**
     * Days between freeze and release.
     */
    public fun stabilizationDays(): Int = releaseDay - freezeDay
}

/**
 * Plans a release train from a cadence.
 *
 * Days are offsets from an epoch chosen by the caller so planning stays
 * timezone free and deterministic.
 */
public fun planReleaseTrain(
    startVersion: SemVer,
    startDay: Int,
    cadenceDays: Int,
    stops: Int,
    bump: BumpKind = BumpKind.MINOR,
    stabilizationDays: Int = 7,
): List<ReleaseStop> {
    val result = mutableListOf<ReleaseStop>()
    var version = startVersion
    for (index in 0 until stops.coerceAtLeast(0)) {
        version = version.bump(bump)
        val releaseDay = startDay + cadenceDays * (index + 1)
        result +=
            ReleaseStop(
                version = version,
                channel = ReleaseChannel.STABLE,
                freezeDay = releaseDay - stabilizationDays,
                releaseDay = releaseDay,
            )
    }
    return result
}

/**
 * Assigns commits to train stops by their day offsets.
 */
public fun assignCommitsToTrain(
    stops: List<ReleaseStop>,
    commitDays: List<Int>,
): List<ReleaseStop> {
    val counts = IntArray(stops.size)
    for (day in commitDays) {
        val index = stops.indexOfFirst { day <= it.freezeDay }
        if (index >= 0) counts[index]++
    }
    return stops.mapIndexed { index, stop -> stop.copy(includedCommits = counts[index]) }
}

/**
 * Hotfix decision for a defect found after release.
 */
public data class HotfixDecision(
    val needed: Boolean,
    val version: SemVer,
    val reason: String,
)

/**
 * Decides whether a defect warrants a hotfix patch release.
 */
public fun hotfixDecision(
    current: SemVer,
    severity: ProtoSeverity,
    affectsStable: Boolean,
    workaroundExists: Boolean,
): HotfixDecision {
    val needed = affectsStable && severity == ProtoSeverity.ERROR && !workaroundExists
    return HotfixDecision(
        needed = needed,
        version = current.bumpPatch(),
        reason =
            when {
                !affectsStable -> "defect does not affect the stable channel"
                severity != ProtoSeverity.ERROR -> "severity does not warrant a hotfix"
                workaroundExists -> "workaround exists; fix rides the next train"
                else -> "blocking defect on stable without workaround"
            },
    )
}

/**
 * Ecosystem version skew between modules that should move together.
 */
public data class VersionSkew(
    val module: String,
    val version: SemVer,
    val behindBy: Int,
)

/**
 * Reports modules behind the newest version in a set.
 */
public fun versionSkew(modules: Map<String, SemVer>): List<VersionSkew> {
    val newest = modules.values.maxOrNull() ?: return emptyList()
    return modules.entries
        .filter { it.value < newest }
        .map { (module, version) ->
            val behind =
                (newest.major - version.major) * 100 +
                    (newest.minor - version.minor) * 10 +
                    (newest.patch - version.patch)
            VersionSkew(module, version, behind)
        }.sortedByDescending { it.behindBy }
}

/**
 * Compatibility promise check between consecutive releases.
 */
public fun compatibilityPromiseKept(
    previous: ApiSurface,
    current: ApiSurface,
    promised: BumpKind,
): Boolean {
    val diff = ApiDiffer.diff(previous, current)
    return diff.requiredBump().ordinal <= promised.ordinal &&
        current.version >= previous.version.bump(promised)
}
