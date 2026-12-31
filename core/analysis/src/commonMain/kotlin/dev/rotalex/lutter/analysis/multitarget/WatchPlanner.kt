package dev.rotalex.lutter.analysis.multitarget

/**
 * Kind of file system change observed by a watcher.
 */
public enum class FileChangeKind {
    CREATED,
    MODIFIED,
    DELETED,
    RENAMED,
}

/**
 * One observed file change.
 */
public data class FileChange(
    val path: String,
    val kind: FileChangeKind,
    val atMillis: Long,
    val renamedFrom: String = "",
)

/**
 * Maps changed paths to build units by naming convention.
 */
public fun unitForPath(path: String): String? {
    val normalized = path.replace('\\', '/')
    val file = normalized.substringAfterLast('/')
    val stem = file.substringBefore('.')
    return when {
        normalized.contains("/screens/") -> "screen:" + stem
        normalized.contains("/components/") -> "component:" + stem
        normalized.contains("/resources/") -> "resource:" + stem
        file.startsWith("theme") -> Fingerprinter.THEME_UNIT
        file == "document.json" -> Fingerprinter.DOCUMENT_UNIT
        else -> null
    }
}

/**
 * Coalesces file changes into the latest state per path.
 */
public fun coalesceChanges(changes: List<FileChange>): List<FileChange> {
    val byPath = LinkedHashMap<String, FileChange>()
    for (change in changes.sortedBy { it.atMillis }) {
        when (change.kind) {
            FileChangeKind.DELETED -> {
                val previous = byPath[change.path]
                if (previous?.kind == FileChangeKind.CREATED) {
                    byPath.remove(change.path)
                } else {
                    byPath[change.path] = change
                }
            }

            FileChangeKind.RENAMED -> {
                if (change.renamedFrom.isNotEmpty()) {
                    byPath[change.renamedFrom] = FileChange(change.renamedFrom, FileChangeKind.DELETED, change.atMillis)
                }
                byPath[change.path] = change.copy(kind = FileChangeKind.CREATED)
            }

            else -> {
                val previous = byPath[change.path]
                byPath[change.path] =
                    if (previous?.kind == FileChangeKind.CREATED) {
                        change.copy(kind = FileChangeKind.CREATED)
                    } else {
                        change
                    }
            }
        }
    }
    return byPath.values.sortedBy { it.path }
}

/**
 * Watch rebuild decision from a burst of changes.
 */
public data class WatchDecision(
    val unitsToRebuild: Set<String>,
    val fullRebuild: Boolean,
    val ignoredPaths: List<String>,
    val reason: String,
)

/**
 * Decides rebuild scope from file changes against a fingerprint.
 */
public fun decideWatchRebuild(
    changes: List<FileChange>,
    fingerprint: DocumentFingerprint,
): WatchDecision {
    val coalesced = coalesceChanges(changes)
    val ignored = mutableListOf<String>()
    val seeds = LinkedHashSet<String>()
    var full = false
    for (change in coalesced) {
        val unit = unitForPath(change.path)
        when {
            unit == null -> ignored += change.path
            unit == Fingerprinter.DOCUMENT_UNIT -> full = true
            unit in fingerprint.units -> seeds += unit
            change.kind == FileChangeKind.CREATED -> seeds += unit
            else -> ignored += change.path
        }
    }
    if (full) {
        return WatchDecision(
            unitsToRebuild = fingerprint.units.keys.toSet(),
            fullRebuild = true,
            ignoredPaths = ignored,
            reason = "document manifest changed",
        )
    }
    val graph = DependencyGraph(fingerprint.units.values)
    val invalidated = graph.invalidatedBy(seeds).filter { it in fingerprint.units }.toSet()
    return WatchDecision(
        unitsToRebuild = invalidated,
        fullRebuild = false,
        ignoredPaths = ignored,
        reason = if (seeds.isEmpty()) "no mapped changes" else "changed units: " + seeds.sorted().joinToString(", "),
    )
}

/**
 * Ignore rules for watcher paths, gitignore style subset.
 */
public class WatchIgnoreRules(
    patterns: List<String>,
) {
    private val rules = patterns.map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }

    /**
     * Returns true when a path is ignored.
     */
    public fun isIgnored(path: String): Boolean {
        val normalized = path.replace('\\', '/').trimStart('/')
        var ignored = false
        for (rule in rules) {
            val negated = rule.startsWith("!")
            val pattern = rule.removePrefix("!").trimStart('/')
            if (matchesPattern(normalized, pattern)) {
                ignored = !negated
            }
        }
        return ignored
    }

    private fun matchesPattern(
        path: String,
        pattern: String,
    ): Boolean =
        when {
            pattern.endsWith("/") -> {
                path.startsWith(pattern) || path.contains("/" + pattern)
            }

            pattern.startsWith("*.") -> {
                path.endsWith(pattern.drop(1))
            }

            pattern.contains("*") -> {
                val prefix = pattern.substringBefore('*')
                val suffix = pattern.substringAfter('*')
                path.startsWith(prefix) && path.endsWith(suffix)
            }

            else -> {
                path == pattern || path.startsWith(pattern + "/")
            }
        }

    /**
     * Filters changes down to watched paths.
     */
    public fun filter(changes: List<FileChange>): List<FileChange> = changes.filter { !isIgnored(it.path) }
}
