package dev.rotalex.lutter.analysis.multitarget

/**
 * Semantic version with prerelease and build metadata.
 */
public data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val prerelease: List<String> = emptyList(),
    val build: String = "",
) : Comparable<SemVer> {
    /**
     * Returns true when this is a prerelease version.
     */
    public fun isPrerelease(): Boolean = prerelease.isNotEmpty()

    /**
     * Returns true when the major version signals initial development.
     */
    public fun isInitialDevelopment(): Boolean = major == 0

    /**
     * Next major version, clearing prerelease and build.
     */
    public fun bumpMajor(): SemVer = SemVer(major + 1, 0, 0)

    /**
     * Next minor version.
     */
    public fun bumpMinor(): SemVer = SemVer(major, minor + 1, 0)

    /**
     * Next patch version.
     */
    public fun bumpPatch(): SemVer = SemVer(major, minor, patch + 1)

    /**
     * Release version without prerelease or build metadata.
     */
    public fun release(): SemVer = SemVer(major, minor, patch)

    /**
     * Compatibility key: breaking changes share a key under semver rules.
     *
     * For initial development the minor version is the breaking boundary.
     */
    public fun compatibilityKey(): String = if (major == 0) "0." + minor else major.toString()

    /**
     * Returns true when other is backwards compatible with this version.
     */
    public fun isCompatibleWith(other: SemVer): Boolean =
        compatibilityKey() == other.compatibilityKey() && other >= this

    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        return comparePrerelease(prerelease, other.prerelease)
    }

    override fun toString(): String {
        val builder = StringBuilder()
        builder
            .append(major)
            .append('.')
            .append(minor)
            .append('.')
            .append(patch)
        if (prerelease.isNotEmpty()) builder.append('-').append(prerelease.joinToString("."))
        if (build.isNotEmpty()) builder.append('+').append(build)
        return builder.toString()
    }

    public companion object {
        /**
         * Parses a semantic version, tolerating a leading v and missing parts.
         */
        public fun parse(text: String): SemVer? {
            val cleaned = text.trim().removePrefix("v").removePrefix("V")
            if (cleaned.isEmpty()) return null
            val build = cleaned.substringAfter('+', "")
            val withoutBuild = cleaned.substringBefore('+')
            val core = withoutBuild.substringBefore('-')
            val prereleaseText = withoutBuild.substringAfter('-', "")
            val parts = core.split('.')
            if (parts.size > 3) return null
            val numbers =
                parts.map { part ->
                    if (part.isEmpty() || !part.all { it.isDigit() }) return null
                    part.toIntOrNull() ?: return null
                }
            val prerelease =
                if (prereleaseText.isEmpty()) {
                    emptyList()
                } else {
                    prereleaseText.split('.').also { segments ->
                        if (segments.any { it.isEmpty() }) return null
                    }
                }
            return SemVer(
                major = numbers.getOrElse(0) { 0 },
                minor = numbers.getOrElse(1) { 0 },
                patch = numbers.getOrElse(2) { 0 },
                prerelease = prerelease,
                build = build,
            )
        }

        /**
         * Parses or throws with the offending text in the message.
         */
        public fun parseOrThrow(text: String): SemVer =
            parse(text) ?: throw IllegalArgumentException("invalid semantic version: " + text)
    }
}

private fun comparePrerelease(
    left: List<String>,
    right: List<String>,
): Int {
    if (left.isEmpty() && right.isEmpty()) return 0
    if (left.isEmpty()) return 1
    if (right.isEmpty()) return -1
    val limit = maxOf(left.size, right.size)
    for (index in 0 until limit) {
        val a = left.getOrNull(index) ?: return -1
        val b = right.getOrNull(index) ?: return 1
        val aNumber = a.toLongOrNull()
        val bNumber = b.toLongOrNull()
        val compared =
            when {
                aNumber != null && bNumber != null -> aNumber.compareTo(bNumber)
                aNumber != null -> -1
                bNumber != null -> 1
                else -> a.compareTo(b)
            }
        if (compared != 0) return compared
    }
    return 0
}

/**
 * Bump kind derived from a set of changes.
 */
public enum class BumpKind {
    NONE,
    PATCH,
    MINOR,
    MAJOR,
}

/**
 * Applies a bump kind to a version.
 */
public fun SemVer.bump(kind: BumpKind): SemVer =
    when (kind) {
        BumpKind.NONE -> this
        BumpKind.PATCH -> bumpPatch()
        BumpKind.MINOR -> bumpMinor()
        BumpKind.MAJOR -> bumpMajor()
    }

/**
 * Version range expression such as a caret, tilde, comparator set or wildcard.
 */
public sealed interface VersionRange {
    /**
     * Returns true when a version satisfies this range.
     */
    public fun contains(version: SemVer): Boolean

    /**
     * Canonical text form.
     */
    public fun describe(): String

    /**
     * Exact version.
     */
    public data class Exact(
        val version: SemVer,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean =
            this.version.release() == version.release() && this.version.prerelease == version.prerelease

        override fun describe(): String = version.toString()
    }

    /**
     * Caret range: compatible changes only.
     */
    public data class Caret(
        val base: SemVer,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean {
            if (version < base) return false
            return when {
                base.major > 0 -> version.major == base.major
                base.minor > 0 -> version.major == 0 && version.minor == base.minor
                else -> version.major == 0 && version.minor == 0 && version.patch == base.patch
            }
        }

        override fun describe(): String = "^" + base
    }

    /**
     * Tilde range: patch level changes only.
     */
    public data class Tilde(
        val base: SemVer,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean =
            version >= base && version.major == base.major && version.minor == base.minor

        override fun describe(): String = "~" + base
    }

    /**
     * Comparator such as a minimum or maximum bound.
     */
    public data class Comparator(
        val operator: String,
        val bound: SemVer,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean =
            when (operator) {
                ">=" -> version >= bound
                ">" -> version > bound
                "<=" -> version <= bound
                "<" -> version < bound
                "=" -> version.release() == bound.release()
                "!=" -> version.release() != bound.release()
                else -> false
            }

        override fun describe(): String = operator + bound
    }

    /**
     * Conjunction of ranges, all must hold.
     */
    public data class All(
        val ranges: List<VersionRange>,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean = ranges.all { it.contains(version) }

        override fun describe(): String = ranges.joinToString(" ") { it.describe() }
    }

    /**
     * Disjunction of ranges, one must hold.
     */
    public data class AnyOf(
        val ranges: List<VersionRange>,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean = ranges.any { it.contains(version) }

        override fun describe(): String = ranges.joinToString(" || ") { it.describe() }
    }

    /**
     * Wildcard range such as 1.x or 1.2.x.
     */
    public data class Wildcard(
        val major: Int?,
        val minor: Int?,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean =
            (major == null || version.major == major) && (minor == null || version.minor == minor)

        override fun describe(): String =
            when {
                major == null -> "*"
                minor == null -> major.toString() + ".x"
                else -> major.toString() + "." + minor + ".x"
            }
    }

    /**
     * Hyphen range between two versions, inclusive.
     */
    public data class Hyphen(
        val from: SemVer,
        val to: SemVer,
    ) : VersionRange {
        override fun contains(version: SemVer): Boolean = version >= from && version <= to

        override fun describe(): String = from.toString() + " - " + to
    }
}

/**
 * Parses a version range expression.
 *
 * Supports exact, caret, tilde, comparators, wildcards, hyphen ranges,
 * space separated conjunctions and double pipe disjunctions.
 */
public fun parseVersionRange(text: String): VersionRange? {
    val cleaned = text.trim()
    if (cleaned.isEmpty() || cleaned == "*" || cleaned == "x" || cleaned == "latest") {
        return VersionRange.Wildcard(null, null)
    }
    if (cleaned.contains("||")) {
        val parts = cleaned.split("||").map { parseVersionRange(it.trim()) ?: return null }
        return VersionRange.AnyOf(parts)
    }
    if (cleaned.contains(" - ")) {
        val from = SemVer.parse(cleaned.substringBefore(" - ").trim()) ?: return null
        val to = SemVer.parse(cleaned.substringAfter(" - ").trim()) ?: return null
        return VersionRange.Hyphen(from, to)
    }
    val tokens = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (tokens.size > 1) {
        val parts = tokens.map { parseVersionRange(it) ?: return null }
        return VersionRange.All(parts)
    }
    val token = tokens.first()
    return when {
        token.startsWith("^") -> {
            SemVer.parse(token.drop(1))?.let { VersionRange.Caret(it) }
        }

        token.startsWith("~") -> {
            SemVer.parse(token.drop(1))?.let { VersionRange.Tilde(it) }
        }

        token.startsWith(">=") -> {
            SemVer.parse(token.drop(2))?.let { VersionRange.Comparator(">=", it) }
        }

        token.startsWith("<=") -> {
            SemVer.parse(token.drop(2))?.let { VersionRange.Comparator("<=", it) }
        }

        token.startsWith("!=") -> {
            SemVer.parse(token.drop(2))?.let { VersionRange.Comparator("!=", it) }
        }

        token.startsWith(">") -> {
            SemVer.parse(token.drop(1))?.let { VersionRange.Comparator(">", it) }
        }

        token.startsWith("<") -> {
            SemVer.parse(token.drop(1))?.let { VersionRange.Comparator("<", it) }
        }

        token.startsWith("=") -> {
            SemVer.parse(token.drop(1))?.let { VersionRange.Exact(it) }
        }

        token.endsWith(".x") || token.endsWith(".*") -> {
            val parts = token.dropLast(2).split('.')
            val major = parts.getOrNull(0)?.toIntOrNull()
            val minor = parts.getOrNull(1)?.toIntOrNull()
            if (major == null) null else VersionRange.Wildcard(major, minor)
        }

        else -> {
            SemVer.parse(token)?.let { VersionRange.Exact(it) }
        }
    }
}

/**
 * Highest version satisfying a range, preferring stable over prerelease.
 */
public fun maxSatisfying(
    versions: List<SemVer>,
    range: VersionRange,
    allowPrerelease: Boolean = false,
): SemVer? =
    versions
        .filter { range.contains(it) }
        .filter { allowPrerelease || !it.isPrerelease() }
        .maxOrNull()

/**
 * Versions satisfying a range, ascending.
 */
public fun satisfying(
    versions: List<SemVer>,
    range: VersionRange,
): List<SemVer> = versions.filter { range.contains(it) }.sorted()

/**
 * Release channel derived from a version.
 */
public enum class ReleaseChannel {
    STABLE,
    BETA,
    ALPHA,
    NIGHTLY,
    DEV,
}

/**
 * Classifies a version into a release channel from its prerelease tags.
 */
public fun channelOf(version: SemVer): ReleaseChannel {
    if (!version.isPrerelease()) return ReleaseChannel.STABLE
    val tag = version.prerelease.first().lowercase()
    return when {
        tag.startsWith("alpha") -> ReleaseChannel.ALPHA
        tag.startsWith("beta") || tag.startsWith("rc") -> ReleaseChannel.BETA
        tag.startsWith("nightly") || tag.startsWith("snapshot") -> ReleaseChannel.NIGHTLY
        else -> ReleaseChannel.DEV
    }
}

/**
 * Whether a channel may receive a version under a channel policy.
 */
public fun channelAccepts(
    channel: ReleaseChannel,
    version: SemVer,
): Boolean {
    val versionChannel = channelOf(version)
    return when (channel) {
        ReleaseChannel.STABLE -> versionChannel == ReleaseChannel.STABLE
        ReleaseChannel.BETA -> versionChannel == ReleaseChannel.STABLE || versionChannel == ReleaseChannel.BETA
        ReleaseChannel.ALPHA -> versionChannel != ReleaseChannel.NIGHTLY && versionChannel != ReleaseChannel.DEV
        ReleaseChannel.NIGHTLY, ReleaseChannel.DEV -> true
    }
}
