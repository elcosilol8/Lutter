package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * History panel model for the multi-target editor.
 *
 * Edits, target switches, exports and checkpoints form one timeline the user can search,
 * filter, group and compact. The model is pure logic over timestamped entries; rendering
 * stays in the shell.
 *
 * Kind of entry shown in the history panel.
 */
public enum class DeepEditorHistoryKind(
    /** Human readable kind label. */
    public val label: String,
) {
    /** Document edit. */
    EDIT("Edit"),

    /** Active target changed. */
    TARGET_SWITCH("Target switch"),

    /** Code exported for one or more targets. */
    EXPORT("Export"),

    /** Named checkpoint the user can return to. */
    CHECKPOINT("Checkpoint"),

    /** Undo operation. */
    UNDO("Undo"),

    /** Redo operation. */
    REDO("Redo"),

    /** Document or assets imported. */
    IMPORT("Import"),
    ;

    /** Lowercase hyphenated kind identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/** One history panel entry. */
public data class DeepEditorHistoryEntry(
    /** Stable entry identifier. */
    val id: String,
    /** Short title shown in the panel. */
    val title: String,
    /** Entry kind. */
    val kind: DeepEditorHistoryKind,
    /** Entry time in milliseconds from any wall clock. */
    val atMs: Long,
    /** Target slug involved, or null for document wide entries. */
    val targetSlug: String? = null,
    /** Longer detail text. */
    val detail: String = "",
    /** Branch name for divergent edit lines. */
    val branch: String = "main",
) {
    /** True for checkpoint entries. */
    val isCheckpoint: Boolean get() = kind == DeepEditorHistoryKind.CHECKPOINT

    /** Searchable lowercase text. */
    public fun searchText(): String =
        (
            title + " " + detail + " " + kind.label + " " +
                (targetSlug ?: "") + " " + branch
        ).lowercase()
}

/** Labelled group of history entries. */
public data class DeepEditorHistoryGroup(
    /** Group label such as Today or a branch name. */
    val label: String,
    /** Entries in the group, newest first. */
    val entries: List<DeepEditorHistoryEntry>,
)

/** Aggregate statistics over the history timeline. */
public data class DeepEditorHistoryStats(
    /** Total entries retained. */
    val total: Int,
    /** Entries per kind. */
    val countsByKind: Map<DeepEditorHistoryKind, Int>,
    /** Number of checkpoints. */
    val checkpoints: Int,
    /** Distinct branches present. */
    val branches: Int,
    /** Oldest entry time, or null when empty. */
    val oldestMs: Long?,
    /** Newest entry time, or null when empty. */
    val newestMs: Long?,
    /** Entries after the newest checkpoint. */
    val entriesSinceCheckpoint: Int,
)

/**
 * Bounded history timeline with search, grouping and compaction.
 *
 * When capacity is exceeded the oldest non-checkpoint entries are
 * evicted first, so restore points survive longer than routine edits.
 */
public class DeepEditorHistoryPanel(
    /** Maximum retained entries. */
    public val maxEntries: Int = 500,
) {
    private val mutableEntries = mutableListOf<DeepEditorHistoryEntry>()

    /** Entries newest first. */
    public val entries: List<DeepEditorHistoryEntry>
        get() =
            mutableEntries.sortedWith(
                compareByDescending<DeepEditorHistoryEntry> { it.atMs }.thenBy { it.id },
            )

    /** Number of retained entries. */
    public fun size(): Int = mutableEntries.size

    /** Adds an entry, evicting oldest routine entries past capacity. */
    public fun add(entry: DeepEditorHistoryEntry) {
        mutableEntries.removeAll { it.id == entry.id }
        mutableEntries += entry
        while (mutableEntries.size > maxEntries) {
            val evictable =
                mutableEntries
                    .filter { !it.isCheckpoint }
                    .minWithOrNull(
                        compareBy<DeepEditorHistoryEntry> { it.atMs }.thenBy { it.id },
                    )
            if (evictable == null) {
                val oldest =
                    mutableEntries.minWithOrNull(
                        compareBy<DeepEditorHistoryEntry> { it.atMs }.thenBy { it.id },
                    ) ?: break
                mutableEntries.remove(oldest)
            } else {
                mutableEntries.remove(evictable)
            }
        }
    }

    /** Adds several entries in order. */
    public fun addAll(newEntries: List<DeepEditorHistoryEntry>) {
        for (entry in newEntries) add(entry)
    }

    /** Entry by id, or null when unknown or evicted. */
    public fun byId(id: String): DeepEditorHistoryEntry? = mutableEntries.firstOrNull { it.id == id }

    /** Entries of one kind, newest first. */
    public fun ofKind(kind: DeepEditorHistoryKind): List<DeepEditorHistoryEntry> = entries.filter { it.kind == kind }

    /** Entries involving one target, newest first. */
    public fun forTarget(targetSlug: String): List<DeepEditorHistoryEntry> =
        entries.filter { it.targetSlug == targetSlug }

    /** Checkpoint entries, newest first. */
    public fun checkpoints(): List<DeepEditorHistoryEntry> = entries.filter { it.isCheckpoint }

    /** Newest checkpoint, or null when none exists. */
    public fun latestCheckpoint(): DeepEditorHistoryEntry? = checkpoints().firstOrNull()

    /**
     * Fuzzy search over titles, details, kinds, targets and branches.
     *
     * Results rank by fuzzy score, then recency, so a recent exact
     * checkpoint beats an old scattered match.
     */
    public fun search(
        query: String,
        limit: Int = 50,
    ): List<DeepEditorHistoryEntry> {
        if (limit <= 0) return emptyList()
        if (query.isBlank()) return entries.take(limit)
        return entries
            .mapNotNull { entry ->
                DeepEditorText
                    .fuzzyScore(query, entry.searchText())
                    ?.let { entry to it }
            }.sortedWith(
                compareByDescending<Pair<DeepEditorHistoryEntry, Int>> { it.second }
                    .thenByDescending { it.first.atMs },
            ).take(limit)
            .map { it.first }
    }

    /**
     * Groups entries by age relative to now: Today, Yesterday, then
     * whole weeks and Older. Empty groups are omitted.
     */
    public fun groupByAge(nowMs: Long): List<DeepEditorHistoryGroup> {
        val dayMs = 86400000L
        val buckets = linkedMapOf<String, MutableList<DeepEditorHistoryEntry>>()
        for (entry in entries) {
            val ageDays = ((nowMs - entry.atMs).coerceAtLeast(0L)) / dayMs
            val label =
                when {
                    ageDays == 0L -> "Today"
                    ageDays == 1L -> "Yesterday"
                    ageDays < 7L -> "This week"
                    ageDays < 30L -> "This month"
                    else -> "Older"
                }
            buckets.getOrPut(label) { mutableListOf() } += entry
        }
        val order = listOf("Today", "Yesterday", "This week", "This month", "Older")
        return order.mapNotNull { label ->
            buckets[label]?.let { DeepEditorHistoryGroup(label, it.toList()) }
        }
    }

    /** Groups entries by branch, main branch first. */
    public fun groupByBranch(): List<DeepEditorHistoryGroup> {
        val grouped = entries.groupBy { it.branch }
        val labels =
            grouped.keys.sortedWith(
                compareBy<String> { if (it == "main") "" else it },
            )
        return labels.map { DeepEditorHistoryGroup(it, grouped.getValue(it)) }
    }

    /** Entries recorded after the given checkpoint, newest first. */
    public fun entriesAfter(checkpointId: String): List<DeepEditorHistoryEntry> {
        val checkpoint = byId(checkpointId) ?: return emptyList()
        return entries.filter { it.atMs > checkpoint.atMs }
    }

    /** How many entries restoring a checkpoint would step over. */
    public fun restoreDistance(checkpointId: String): Int = entriesAfter(checkpointId).size

    /**
     * Compacts routine edits while preserving checkpoints and exports.
     *
     * Keeps every checkpoint, export, import and target switch, plus
     * the newest routine edits up to the given budget. Returns how many
     * entries were removed.
     */
    public fun compact(keepRoutineEdits: Int): Int {
        val routineKinds =
            setOf(
                DeepEditorHistoryKind.EDIT,
                DeepEditorHistoryKind.UNDO,
                DeepEditorHistoryKind.REDO,
            )
        val routine = entries.filter { it.kind in routineKinds }
        val keepIds =
            routine
                .take(keepRoutineEdits.coerceAtLeast(0))
                .map { it.id }
                .toSet()
        val before = mutableEntries.size
        mutableEntries.removeAll { it.kind in routineKinds && it.id !in keepIds }
        return before - mutableEntries.size
    }

    /** Aggregate statistics over the retained timeline. */
    public fun stats(): DeepEditorHistoryStats {
        val all = entries
        val latestCheckpoint = latestCheckpoint()
        return DeepEditorHistoryStats(
            total = all.size,
            countsByKind =
                DeepEditorHistoryKind.entries.associateWith { kind ->
                    all.count { it.kind == kind }
                },
            checkpoints = all.count { it.isCheckpoint },
            branches = all.map { it.branch }.distinct().size,
            oldestMs = all.minOfOrNull { it.atMs },
            newestMs = all.maxOfOrNull { it.atMs },
            entriesSinceCheckpoint =
                if (latestCheckpoint == null) {
                    all.size
                } else {
                    all.count { it.atMs > latestCheckpoint.atMs }
                },
        )
    }

    /** Plain text export of the timeline, newest first. */
    public fun exportText(nowMs: Long): String {
        val lines = mutableListOf<String>()
        for (group in groupByAge(nowMs)) {
            lines += group.label
            for (entry in group.entries) {
                val target = entry.targetSlug?.let { " [" + it + "]" } ?: ""
                val age = DeepEditorText.relativeTimeLabel(nowMs - entry.atMs)
                lines += "  " + entry.kind.label + ": " + entry.title + target +
                    " (" + age + ")"
                if (entry.detail.isNotBlank()) {
                    lines += "      " + entry.detail
                }
            }
        }
        return lines.joinToString("\n")
    }

    /** Removes every entry. */
    public fun clear() {
        mutableEntries.clear()
    }
}
