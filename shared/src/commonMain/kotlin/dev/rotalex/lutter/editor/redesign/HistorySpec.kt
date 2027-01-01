package dev.rotalex.lutter.editor.redesign

/**
 * History section model.
 *
 * A timeline of rows grouped by day. Restoring is the one primary action
 * for the selected entry; naming, comparing and deleting history live in
 * overflow. Undo and redo stay in the top bar as quiet affordances, not
 * labelled buttons competing with restore.
 *
 * One history entry.
 */
public data class RdHistoryEntry(
    val id: String,
    val label: String,
    val day: String,
    val timeLabel: String,
    val named: Boolean = false,
) {
    /** Row subtitle: time, plus the named marker when present. */
    public fun subtitle(): String = if (named) timeLabel + " · named version" else timeLabel
}

/** History model and grouping. */
public object RdHistory {
    /** Entries kept before compaction into daily snapshots. */
    public const val MAX_ENTRIES: Int = 200

    /** Sample entries used by the rendered assets and tests. */
    public val sample: List<RdHistoryEntry> =
        listOf(
            RdHistoryEntry("h6", "Edited Hero", "Today", "09:41"),
            RdHistoryEntry("h5", "Added Feature list", "Today", "09:32"),
            RdHistoryEntry("h4", "Changed primary token", "Today", "09:18", named = true),
            RdHistoryEntry("h3", "Created Home", "Yesterday", "17:02"),
            RdHistoryEntry("h2", "Imported tokens", "Yesterday", "16:47"),
            RdHistoryEntry("h1", "Created project", "Yesterday", "16:40", named = true),
        )

    /** Entries grouped by day, newest day first, order preserved. */
    public fun grouped(entries: List<RdHistoryEntry>): List<Pair<String, List<RdHistoryEntry>>> {
        val days = mutableListOf<String>()
        for (entry in entries) {
            if (entry.day !in days) days += entry.day
        }
        return days.map { day -> day to entries.filter { it.day == day } }
    }

    /** Entries that survive compaction: named ones always survive. */
    public fun compact(entries: List<RdHistoryEntry>): List<RdHistoryEntry> {
        if (entries.size <= MAX_ENTRIES) return entries
        val named = entries.filter { it.named }
        val unnamed = entries.filterNot { it.named }
        val keepUnnamed = maxOf(0, MAX_ENTRIES - named.size)
        val keptIds = (named + unnamed.take(keepUnnamed)).map { it.id }.toSet()
        return entries.filter { it.id in keptIds }
    }

    /** Whether restoring [entry] needs confirmation: named versions do not. */
    public fun restoreNeedsConfirmation(
        entry: RdHistoryEntry,
        isCurrent: Boolean,
    ): Boolean = !isCurrent && !entry.named
}
