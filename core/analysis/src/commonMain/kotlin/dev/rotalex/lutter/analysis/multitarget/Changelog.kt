package dev.rotalex.lutter.analysis.multitarget

/**
 * Conventional commit type.
 */
public enum class CommitType {
    FEAT,
    FIX,
    PERF,
    REFACTOR,
    DOCS,
    TEST,
    BUILD,
    CI,
    CHORE,
    REVERT,
    UNKNOWN,
}

/**
 * Parsed conventional commit.
 */
public data class ConventionalCommit(
    val type: CommitType,
    val scope: String = "",
    val description: String,
    val breaking: Boolean = false,
    val breakingNote: String = "",
    val body: String = "",
    val footers: Map<String, String> = emptyMap(),
    val hash: String = "",
) {
    /**
     * Bump this commit implies on its own.
     */
    public fun impliedBump(): BumpKind =
        when {
            breaking -> BumpKind.MAJOR
            type == CommitType.FEAT -> BumpKind.MINOR
            type == CommitType.FIX || type == CommitType.PERF || type == CommitType.REVERT -> BumpKind.PATCH
            else -> BumpKind.NONE
        }

    /**
     * Returns true when the commit belongs in user facing notes.
     */
    public fun isUserFacing(): Boolean {
        val typeName = type
        return when (typeName) {
            CommitType.FEAT, CommitType.FIX, CommitType.PERF, CommitType.REVERT -> true
            else -> breaking
        }
    }
}

/**
 * Parses one conventional commit message.
 */
public fun parseConventionalCommit(
    message: String,
    hash: String = "",
): ConventionalCommit {
    val lines = message.lines()
    val header = lines.firstOrNull()?.trim() ?: ""
    val colon = header.indexOf(':')
    if (colon <= 0) {
        return ConventionalCommit(CommitType.UNKNOWN, description = header, hash = hash)
    }
    var prefix = header.substring(0, colon).trim()
    val description = header.substring(colon + 1).trim()
    var breaking = false
    if (prefix.endsWith("!")) {
        breaking = true
        prefix = prefix.dropLast(1)
    }
    val scope =
        if (prefix.contains('(') && prefix.endsWith(")")) {
            prefix.substringAfter('(').dropLast(1)
        } else {
            ""
        }
    val typeName = prefix.substringBefore('(').trim().lowercase()
    val type =
        when (typeName) {
            "feat" -> CommitType.FEAT
            "fix" -> CommitType.FIX
            "perf" -> CommitType.PERF
            "refactor" -> CommitType.REFACTOR
            "docs" -> CommitType.DOCS
            "test" -> CommitType.TEST
            "build" -> CommitType.BUILD
            "ci" -> CommitType.CI
            "chore" -> CommitType.CHORE
            "revert" -> CommitType.REVERT
            else -> CommitType.UNKNOWN
        }
    val bodyLines = lines.drop(1)
    val footers = LinkedHashMap<String, String>()
    var breakingNote = ""
    for (line in bodyLines) {
        val trimmed = line.trim()
        when {
            trimmed.startsWith("BREAKING CHANGE:") -> {
                breaking = true
                breakingNote = trimmed.removePrefix("BREAKING CHANGE:").trim()
            }

            trimmed.startsWith("BREAKING-CHANGE:") -> {
                breaking = true
                breakingNote = trimmed.removePrefix("BREAKING-CHANGE:").trim()
            }

            trimmed.contains(": ") && trimmed.substringBefore(": ").all { it.isLetterOrDigit() || it == '-' } -> {
                footers[trimmed.substringBefore(": ")] = trimmed.substringAfter(": ")
            }
        }
    }
    return ConventionalCommit(
        type = type,
        scope = scope,
        description = description,
        breaking = breaking,
        breakingNote = breakingNote,
        body = bodyLines.joinToString("\n").trim(),
        footers = footers,
        hash = hash,
    )
}

/**
 * Strongest bump implied by a commit list.
 */
public fun impliedBump(commits: List<ConventionalCommit>): BumpKind {
    var result = BumpKind.NONE
    for (commit in commits) {
        val bump = commit.impliedBump()
        if (bump.ordinal > result.ordinal) result = bump
    }
    return result
}

/**
 * Next version derived from commits since the current version.
 */
public fun nextVersion(
    current: SemVer,
    commits: List<ConventionalCommit>,
): SemVer {
    val bump = impliedBump(commits)
    if (current.isInitialDevelopment() && bump == BumpKind.MAJOR) {
        return current.bumpMinor()
    }
    return current.bump(bump)
}

/**
 * One changelog section.
 */
public data class ChangelogSection(
    val title: String,
    val entries: List<String>,
)

/**
 * Generated changelog for one release.
 */
public data class Changelog(
    val version: SemVer,
    val date: String,
    val sections: List<ChangelogSection>,
    val breakingNotes: List<String> = emptyList(),
) {
    /**
     * Markdown rendering in Keep a Changelog style.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder.append("## [").append(version).append("]")
        if (date.isNotEmpty()) builder.append(" - ").append(date)
        builder.append("\n\n")
        if (breakingNotes.isNotEmpty()) {
            builder.append("### Breaking changes\n\n")
            for (note in breakingNotes) builder.append("- ").append(note).append('\n')
            builder.append('\n')
        }
        for (section in sections) {
            if (section.entries.isEmpty()) continue
            builder.append("### ").append(section.title).append("\n\n")
            for (entry in section.entries) builder.append("- ").append(entry).append('\n')
            builder.append('\n')
        }
        return builder.toString()
    }

    /**
     * Returns true when there is nothing user facing to report.
     */
    public fun isEmpty(): Boolean = sections.all { it.entries.isEmpty() } && breakingNotes.isEmpty()
}

/**
 * Builds a changelog from commits, grouping by type and scope.
 */
public fun generateChangelog(
    version: SemVer,
    date: String,
    commits: List<ConventionalCommit>,
    includeInternal: Boolean = false,
): Changelog {
    fun entriesFor(types: Set<CommitType>): List<String> =
        commits
            .filter { it.type in types }
            .filter { includeInternal || it.isUserFacing() }
            .sortedWith(compareBy({ it.scope }, { it.description }))
            .map { commit ->
                val scopePrefix = if (commit.scope.isNotEmpty()) "**" + commit.scope + ":** " else ""
                val hashSuffix = if (commit.hash.isNotEmpty()) " (" + commit.hash.take(7) + ")" else ""
                scopePrefix + commit.description + hashSuffix
            }
    val sections =
        listOf(
            ChangelogSection("Added", entriesFor(setOf(CommitType.FEAT))),
            ChangelogSection("Fixed", entriesFor(setOf(CommitType.FIX))),
            ChangelogSection("Performance", entriesFor(setOf(CommitType.PERF))),
            ChangelogSection("Changed", entriesFor(setOf(CommitType.REFACTOR, CommitType.REVERT))),
            ChangelogSection("Documentation", entriesFor(setOf(CommitType.DOCS))),
        )
    val breakingNotes =
        commits.filter { it.breaking }.map { commit ->
            commit.breakingNote.ifEmpty { commit.description }
        }
    return Changelog(version, date, sections, breakingNotes)
}

/**
 * Merges an API diff into changelog breaking notes.
 */
public fun changelogWithApiDiff(
    version: SemVer,
    date: String,
    commits: List<ConventionalCommit>,
    apiDiff: ApiDiff?,
): Changelog {
    val base = generateChangelog(version, date, commits)
    if (apiDiff == null) return base
    val apiNotes =
        apiDiff.breakingChanges().map { change ->
            change.qualifiedName + ": " + change.migrationNote()
        }
    val added =
        apiDiff.changes
            .filter { it.kind == ApiChangeKind.ADDED }
            .map { "New API: " + it.qualifiedName }
    val sections =
        base.sections.map { section ->
            if (section.title == "Added") section.copy(entries = section.entries + added) else section
        }
    return base.copy(sections = sections, breakingNotes = base.breakingNotes + apiNotes)
}

/**
 * Parses a Keep a Changelog document into version sections.
 */
public data class ParsedChangelog(
    val releases: Map<String, String>,
) {
    /**
     * Versions in document order.
     */
    public fun versions(): List<String> = releases.keys.toList()

    /**
     * Section text for one version.
     */
    public fun section(version: String): String? = releases[version]
}

/**
 * Extracts release sections from changelog markdown.
 */
public fun parseChangelog(markdown: String): ParsedChangelog {
    val releases = LinkedHashMap<String, StringBuilder>()
    var current: String? = null
    for (line in markdown.lines()) {
        if (line.startsWith("## [")) {
            current = line.removePrefix("## [").substringBefore(']')
            releases[current] = StringBuilder()
        } else if (current != null) {
            releases[current]?.append(line)?.append('\n')
        }
    }
    return ParsedChangelog(releases.mapValues { it.value.toString().trim() })
}

/**
 * Inserts a generated release at the top of an existing changelog.
 */
public fun prependChangelog(
    existing: String,
    release: Changelog,
): String {
    val header = "# Changelog\n\n"
    val body = existing.removePrefix(header).trimStart()
    val unreleased = "## [Unreleased]\n\n"
    val withoutUnreleased = body.removePrefix(unreleased)
    return header + unreleased + release.toMarkdown() + withoutUnreleased
}

/**
 * Migration guide generated from breaking API changes.
 */
public fun generateMigrationGuide(
    from: SemVer,
    to: SemVer,
    diff: ApiDiff,
): String {
    val builder = StringBuilder()
    builder
        .append("# Migrating from ")
        .append(from)
        .append(" to ")
        .append(to)
        .append("\n\n")
    val breaking = diff.breakingChanges()
    if (breaking.isEmpty()) {
        builder.append("No breaking changes. Upgrade in place.\n")
        return builder.toString()
    }
    builder.append("This release contains ").append(breaking.size).append(" breaking change(s).\n\n")
    for (change in breaking.sortedBy { it.qualifiedName }) {
        builder.append("## ").append(change.qualifiedName).append("\n\n")
        builder.append(
            change.kind.name
                .lowercase()
                .replace('_', ' '),
        )
        if (change.detail.isNotEmpty()) builder.append(": ").append(change.detail)
        builder.append("\n\n").append(change.migrationNote()).append("\n\n")
    }
    return builder.toString()
}
