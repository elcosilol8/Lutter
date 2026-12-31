package dev.rotalex.lutter.editing.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.math.max

/**
 * Pure document-management models for the editor workspace: library entries,
 * tabs, recents, dirty tracking, autosave policy, snapshots, conflicts,
 * import and export naming, quota and recovery journal.
 *
 * One document in the workspace library.
 */
public data class DocEntry(
    val id: MtId,
    val name: String,
    val createdAtMs: Long,
    val modifiedAtMs: Long,
    val sizeBytes: Long = 0L,
    val screenCount: Int = 0,
    val componentCount: Int = 0,
    val schemaVersion: Int = 1,
    val targets: Set<MtTarget> = emptySet(),
    val favorite: Boolean = false,
    val trashedAtMs: Long? = null,
    val lockedBy: String? = null,
    val lockExpiresAtMs: Long = 0L,
    val tags: Set<String> = emptySet(),
    val templateId: String? = null,
) {
    /**
     * Whether the entry is in the trash.
     */
    val isTrashed: Boolean get() = trashedAtMs != null

    /**
     * Whether a live edit lock is held at [nowMs].
     */
    public fun isLocked(nowMs: Long): Boolean = lockedBy != null && lockExpiresAtMs > nowMs

    /**
     * Age in milliseconds since last modification.
     */
    public fun ageMs(nowMs: Long): Long = max(0L, nowMs - modifiedAtMs)
}

/**
 * Sort orders for the document library.
 */
public enum class DocSort { RECENT, OLDEST, NAME_ASC, NAME_DESC, SIZE_DESC, SCREENS_DESC, FAVORITES_FIRST }

/**
 * Library filter combination.
 */
public data class DocFilter(
    val query: String = "",
    val includeTrashed: Boolean = false,
    val onlyTrashed: Boolean = false,
    val onlyFavorites: Boolean = false,
    val target: MtTarget? = null,
    val tag: String? = null,
    val minScreens: Int = 0,
)

/**
 * Result of a workspace mutation.
 */
public sealed interface DocResult {
    /**
     * Mutation succeeded; [entry] is the affected document when applicable.
     */
    public data class Ok(
        val entry: DocEntry? = null,
    ) : DocResult

    /**
     * Mutation rejected with a machine-readable [code] and human [message].
     */
    public data class Rejected(
        val code: String,
        val message: String,
    ) : DocResult
}

/**
 * Name validation and uniquification rules.
 */
public object DocNaming {
    /**
     * Maximum document name length.
     */
    public const val MAX_NAME_LENGTH: Int = 80

    private val reserved =
        setOf(
            "con",
            "prn",
            "aux",
            "nul",
            "com1",
            "lpt1",
            "untitled",
        )

    /**
     * Validation error for [name], or null when valid.
     */
    public fun validate(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> {
                "name must not be blank"
            }

            trimmed.length > MAX_NAME_LENGTH -> {
                "name exceeds $MAX_NAME_LENGTH characters"
            }

            trimmed.any { it in "\\/:*?\"<>|" } -> {
                "name contains a path separator or reserved character"
            }

            trimmed.startsWith(".") -> {
                "name must not start with a dot"
            }

            trimmed.endsWith(".") -> {
                "name must not end with a dot"
            }

            trimmed.lowercase() in reserved && trimmed.lowercase() != "untitled" -> {
                "name is reserved by the operating system"
            }

            else -> {
                null
            }
        }
    }

    /**
     * Whether [name] is valid.
     */
    public fun isValid(name: String): Boolean = validate(name) == null

    /**
     * First free variant of [base] given [taken] names, appending a counter.
     */
    public fun uniqueName(
        base: String,
        taken: Set<String>,
    ): String {
        val lowered = taken.map { it.lowercase() }.toSet()
        val trimmed = base.trim().ifEmpty { "Untitled" }
        if (trimmed.lowercase() !in lowered) return trimmed
        var counter = 2
        while (true) {
            val candidate = trimmed + " " + counter
            if (candidate.lowercase() !in lowered) return candidate
            counter++
        }
    }

    /**
     * Copy name for duplicating [name]: "Name copy", then "Name copy 2".
     */
    public fun copyName(
        name: String,
        taken: Set<String>,
    ): String {
        val base = name.trim().removeSuffix(" copy")
        return uniqueName(base + " copy", taken)
    }

    /**
     * URL and file safe slug for [name].
     */
    public fun slugify(name: String): String {
        val builder = StringBuilder()
        var lastDash = false
        for (ch in name.lowercase()) {
            when {
                ch.isLetterOrDigit() -> {
                    builder.append(ch)
                    lastDash = false
                }

                !lastDash && builder.isNotEmpty() -> {
                    builder.append('-')
                    lastDash = true
                }
            }
        }
        return builder.toString().trim('-').ifEmpty { "document" }
    }

    /**
     * PascalCase identifier derived from [name], for generated code.
     */
    public fun pascalCase(name: String): String {
        val parts = name.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "Document"
        val joined =
            parts.joinToString("") { part ->
                part.lowercase().replaceFirstChar { it.uppercase() }
            }
        return if (joined.first().isDigit()) "Doc" + joined else joined
    }

    /**
     * Export file name for [documentName] generated for [target].
     */
    public fun exportFileName(
        documentName: String,
        target: MtTarget,
    ): String {
        val slug = slugify(documentName)
        return when (target) {
            MtTarget.COMPOSE_MP -> pascalCase(documentName) + ".kt"
            MtTarget.FLUTTER -> slug.replace('-', '_') + ".dart"
            MtTarget.REACT_NATIVE -> pascalCase(documentName) + ".tsx"
            MtTarget.REACT_WEB -> pascalCase(documentName) + ".tsx"
            MtTarget.HTML_CSS -> slug + ".html"
            MtTarget.SWIFTUI -> pascalCase(documentName) + ".swift"
            MtTarget.ANDROID_XML -> slug.replace('-', '_') + ".xml"
        }
    }

    /**
     * Suggested name from a template and the current date label.
     */
    public fun suggestedName(
        templateName: String,
        dateLabel: String,
    ): String = (templateName + " " + dateLabel).trim()
}

/**
 * Parsed library search query with field prefixes.
 */
public data class DocQuery(
    val terms: List<String>,
    val tag: String? = null,
    val target: MtTarget? = null,
    val favoritesOnly: Boolean = false,
    val trashedOnly: Boolean = false,
) {
    /**
     * Whether [entry] matches every part of this query.
     */
    public fun matches(entry: DocEntry): Boolean {
        if (favoritesOnly && !entry.favorite) return false
        if (trashedOnly && !entry.isTrashed) return false
        if (tag != null && entry.tags.none { it.equals(tag, ignoreCase = true) }) return false
        if (target != null && target !in entry.targets) return false
        val haystack = (entry.name + " " + entry.tags.joinToString(" ")).lowercase()
        return terms.all { it in haystack }
    }

    public companion object {
        /**
         * Parse prefixes tag:, target:, fav and trashed from [raw].
         */
        public fun parse(raw: String): DocQuery {
            val terms = mutableListOf<String>()
            var tag: String? = null
            var target: MtTarget? = null
            var favorites = false
            var trashed = false
            for (token in raw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }) {
                val lower = token.lowercase()
                when {
                    lower.startsWith("tag:") -> {
                        tag = token.substring(4)
                    }

                    lower.startsWith("target:") -> {
                        val name = token.substring(7).uppercase().replace('-', '_')
                        target = MtTarget.values().firstOrNull { it.name == name }
                    }

                    lower == "fav" || lower == "favorite" || lower == "favorites" -> {
                        favorites = true
                    }

                    lower == "trashed" || lower == "trash" -> {
                        trashed = true
                    }

                    else -> {
                        terms += lower
                    }
                }
            }
            return DocQuery(terms, tag, target, favorites, trashed)
        }
    }
}

/**
 * In-memory workspace library with mutation rules.
 */
public class DocWorkspace(
    initial: List<DocEntry> = emptyList(),
) {
    private val entries = LinkedHashMap<MtId, DocEntry>()

    init {
        for (entry in initial) entries[entry.id] = entry
    }

    /**
     * All entries in insertion order.
     */
    public fun all(): List<DocEntry> = entries.values.toList()

    /**
     * Entry by [id], or null.
     */
    public fun byId(id: MtId): DocEntry? = entries[id]

    /**
     * Number of live, non-trashed documents.
     */
    public fun liveCount(): Int = entries.values.count { !it.isTrashed }

    /**
     * Names currently taken by live documents.
     */
    public fun takenNames(excluding: MtId? = null): Set<String> =
        entries.values
            .filter { !it.isTrashed && it.id != excluding }
            .map { it.name }
            .toSet()

    /**
     * Create a document; the name is uniquified instead of rejected on collision.
     */
    public fun create(
        id: MtId,
        name: String,
        nowMs: Long,
        templateId: String? = null,
        screenCount: Int = 1,
    ): DocResult {
        if (id in entries) return DocResult.Rejected("doc.duplicateId", "id already exists")
        DocNaming.validate(name)?.let { return DocResult.Rejected("doc.invalidName", it) }
        val entry =
            DocEntry(
                id = id,
                name = DocNaming.uniqueName(name, takenNames()),
                createdAtMs = nowMs,
                modifiedAtMs = nowMs,
                screenCount = screenCount,
                templateId = templateId,
            )
        entries[id] = entry
        return DocResult.Ok(entry)
    }

    /**
     * Rename a document, rejecting invalid or colliding names.
     */
    public fun rename(
        id: MtId,
        newName: String,
        nowMs: Long,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (entry.isTrashed) return DocResult.Rejected("doc.trashed", "restore before renaming")
        DocNaming.validate(newName)?.let { return DocResult.Rejected("doc.invalidName", it) }
        val collides =
            entries.values.any {
                it.id != id && !it.isTrashed && it.name.equals(newName.trim(), ignoreCase = true)
            }
        if (collides) return DocResult.Rejected("doc.nameTaken", "another document uses that name")
        val updated = entry.copy(name = newName.trim(), modifiedAtMs = nowMs)
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Duplicate a document under [newId] with a copy name.
     */
    public fun duplicate(
        id: MtId,
        newId: MtId,
        nowMs: Long,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (newId in entries) return DocResult.Rejected("doc.duplicateId", "id already exists")
        val copy =
            entry.copy(
                id = newId,
                name = DocNaming.copyName(entry.name, takenNames()),
                createdAtMs = nowMs,
                modifiedAtMs = nowMs,
                trashedAtMs = null,
                lockedBy = null,
                lockExpiresAtMs = 0L,
            )
        entries[newId] = copy
        return DocResult.Ok(copy)
    }

    /**
     * Move a document to the trash.
     */
    public fun trash(
        id: MtId,
        nowMs: Long,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (entry.isTrashed) return DocResult.Rejected("doc.alreadyTrashed", "already in trash")
        val updated = entry.copy(trashedAtMs = nowMs)
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Restore a trashed document, uniquifying its name on collision.
     */
    public fun restore(
        id: MtId,
        nowMs: Long,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (!entry.isTrashed) return DocResult.Rejected("doc.notTrashed", "document is not in trash")
        val updated =
            entry.copy(
                trashedAtMs = null,
                name = DocNaming.uniqueName(entry.name, takenNames(excluding = id)),
                modifiedAtMs = nowMs,
            )
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Permanently delete a trashed document.
     */
    public fun deletePermanently(id: MtId): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (!entry.isTrashed) {
            return DocResult.Rejected("doc.notTrashed", "trash the document before deleting it")
        }
        entries.remove(id)
        return DocResult.Ok(entry)
    }

    /**
     * Toggle the favorite flag.
     */
    public fun toggleFavorite(id: MtId): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        val updated = entry.copy(favorite = !entry.favorite)
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Add a normalized tag.
     */
    public fun addTag(
        id: MtId,
        tag: String,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        val normalized = tag.trim().lowercase()
        if (normalized.isEmpty()) return DocResult.Rejected("doc.invalidTag", "tag must not be blank")
        if (normalized.length > 32) return DocResult.Rejected("doc.invalidTag", "tag too long")
        val updated = entry.copy(tags = entry.tags + normalized)
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Remove a tag.
     */
    public fun removeTag(
        id: MtId,
        tag: String,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        val updated = entry.copy(tags = entry.tags - tag.trim().lowercase())
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Record a save: size, counts and modification time.
     */
    public fun recordSave(
        id: MtId,
        nowMs: Long,
        sizeBytes: Long,
        screenCount: Int,
        componentCount: Int,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        val updated =
            entry.copy(
                modifiedAtMs = nowMs,
                sizeBytes = sizeBytes,
                screenCount = screenCount,
                componentCount = componentCount,
            )
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Acquire or renew an edit lock lease.
     */
    public fun acquireLock(
        id: MtId,
        owner: String,
        nowMs: Long,
        leaseMs: Long = 120_000L,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (entry.isLocked(nowMs) && entry.lockedBy != owner) {
            return DocResult.Rejected("doc.locked", "locked by " + entry.lockedBy)
        }
        val updated = entry.copy(lockedBy = owner, lockExpiresAtMs = nowMs + leaseMs)
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Release an edit lock held by [owner].
     */
    public fun releaseLock(
        id: MtId,
        owner: String,
    ): DocResult {
        val entry = entries[id] ?: return DocResult.Rejected("doc.notFound", "document not found")
        if (entry.lockedBy != null && entry.lockedBy != owner) {
            return DocResult.Rejected("doc.locked", "locked by " + entry.lockedBy)
        }
        val updated = entry.copy(lockedBy = null, lockExpiresAtMs = 0L)
        entries[id] = updated
        return DocResult.Ok(updated)
    }

    /**
     * Filtered and sorted library view.
     */
    public fun query(
        filter: DocFilter = DocFilter(),
        sort: DocSort = DocSort.RECENT,
    ): List<DocEntry> {
        val parsed = DocQuery.parse(filter.query)
        val filtered =
            entries.values.filter { entry ->
                when {
                    filter.onlyTrashed && !entry.isTrashed -> false
                    !filter.includeTrashed && !filter.onlyTrashed && entry.isTrashed -> false
                    filter.onlyFavorites && !entry.favorite -> false
                    filter.target != null && filter.target !in entry.targets -> false
                    filter.tag != null && entry.tags.none { it.equals(filter.tag, ignoreCase = true) } -> false
                    entry.screenCount < filter.minScreens -> false
                    else -> parsed.matches(entry)
                }
            }
        return when (sort) {
            DocSort.RECENT -> {
                filtered.sortedByDescending { it.modifiedAtMs }
            }

            DocSort.OLDEST -> {
                filtered.sortedBy { it.modifiedAtMs }
            }

            DocSort.NAME_ASC -> {
                filtered.sortedBy { it.name.lowercase() }
            }

            DocSort.NAME_DESC -> {
                filtered.sortedByDescending { it.name.lowercase() }
            }

            DocSort.SIZE_DESC -> {
                filtered.sortedByDescending { it.sizeBytes }
            }

            DocSort.SCREENS_DESC -> {
                filtered.sortedByDescending { it.screenCount }
            }

            DocSort.FAVORITES_FIRST -> {
                filtered.sortedWith(
                    compareByDescending<DocEntry> { it.favorite }.thenByDescending { it.modifiedAtMs },
                )
            }
        }
    }

    /**
     * All tags in use with counts, most used first.
     */
    public fun tagCounts(): List<Pair<String, Int>> {
        val counts = mutableMapOf<String, Int>()
        for (entry in entries.values) {
            if (entry.isTrashed) continue
            for (tag in entry.tags) counts[tag] = (counts[tag] ?: 0) + 1
        }
        return counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    /**
     * Total bytes of live documents.
     */
    public fun totalSizeBytes(): Long = entries.values.filter { !it.isTrashed }.sumOf { it.sizeBytes }

    /**
     * Trashed entries older than the retention window, ready to purge.
     */
    public fun purgeCandidates(
        nowMs: Long,
        retentionMs: Long,
    ): List<DocEntry> =
        entries.values.filter { entry ->
            val trashedAt = entry.trashedAtMs
            trashedAt != null && nowMs - trashedAt >= retentionMs
        }

    /**
     * Purge expired trash; returns how many entries were removed.
     */
    public fun purgeTrash(
        nowMs: Long,
        retentionMs: Long,
    ): Int {
        val candidates = purgeCandidates(nowMs, retentionMs)
        for (candidate in candidates) entries.remove(candidate.id)
        return candidates.size
    }
}

/**
 * One open editor tab.
 */
public data class DocTab(
    val documentId: MtId,
    val pinned: Boolean = false,
    val dirty: Boolean = false,
    val lastActiveAtMs: Long = 0L,
)

/**
 * Open-tab strip model with pinning and close fallbacks.
 */
public class DocTabs {
    private val tabs = mutableListOf<DocTab>()

    /**
     * Active document id, or null when no tab is open.
     */
    public var activeId: MtId? = null
        private set

    /**
     * Tabs in display order, pinned first.
     */
    public fun all(): List<DocTab> = tabs.sortedByDescending { it.pinned }

    /**
     * Whether [id] is open.
     */
    public fun isOpen(id: MtId): Boolean = tabs.any { it.documentId == id }

    /**
     * Open or activate a tab.
     */
    public fun open(
        id: MtId,
        nowMs: Long,
    ) {
        val index = tabs.indexOfFirst { it.documentId == id }
        if (index >= 0) {
            tabs[index] = tabs[index].copy(lastActiveAtMs = nowMs)
        } else {
            tabs += DocTab(documentId = id, lastActiveAtMs = nowMs)
        }
        activeId = id
    }

    /**
     * Close a tab; dirty tabs refuse unless [force]. Returns the new active id.
     */
    public fun close(
        id: MtId,
        force: Boolean = false,
    ): MtId? {
        val tab = tabs.firstOrNull { it.documentId == id } ?: return activeId
        if (tab.dirty && !force) return activeId
        val index = tabs.indexOf(tab)
        tabs.remove(tab)
        if (activeId == id) {
            activeId =
                when {
                    tabs.isEmpty() -> null
                    index < tabs.size -> tabs[index].documentId
                    else -> tabs.last().documentId
                }
        }
        return activeId
    }

    /**
     * Close every unpinned, clean tab except [keepId].
     */
    public fun closeOthers(keepId: MtId): Int {
        val before = tabs.size
        tabs.removeAll { it.documentId != keepId && !it.pinned && !it.dirty }
        if (activeId != null && tabs.none { it.documentId == activeId }) activeId = keepId
        return before - tabs.size
    }

    /**
     * Close all clean unpinned tabs; returns how many closed.
     */
    public fun closeAllClean(): Int {
        val before = tabs.size
        tabs.removeAll { !it.pinned && !it.dirty }
        if (activeId != null && tabs.none { it.documentId == activeId }) {
            activeId = tabs.firstOrNull()?.documentId
        }
        return before - tabs.size
    }

    /**
     * Pin or unpin a tab.
     */
    public fun setPinned(
        id: MtId,
        pinned: Boolean,
    ) {
        val index = tabs.indexOfFirst { it.documentId == id }
        if (index >= 0) tabs[index] = tabs[index].copy(pinned = pinned)
    }

    /**
     * Mark a tab dirty or clean.
     */
    public fun setDirty(
        id: MtId,
        dirty: Boolean,
    ) {
        val index = tabs.indexOfFirst { it.documentId == id }
        if (index >= 0) tabs[index] = tabs[index].copy(dirty = dirty)
    }

    /**
     * Move a tab to a new display index within its pinned group.
     */
    public fun move(
        id: MtId,
        toIndex: Int,
    ) {
        val index = tabs.indexOfFirst { it.documentId == id }
        if (index < 0) return
        val tab = tabs.removeAt(index)
        tabs.add(toIndex.coerceIn(0, tabs.size), tab)
    }

    /**
     * Activate the next tab cyclically.
     */
    public fun activateNext(nowMs: Long): MtId? {
        if (tabs.isEmpty()) return null
        val ordered = all()
        val index = ordered.indexOfFirst { it.documentId == activeId }
        val next = ordered[(index + 1).mod(ordered.size)]
        open(next.documentId, nowMs)
        return activeId
    }

    /**
     * Activate the previous tab cyclically.
     */
    public fun activatePrevious(nowMs: Long): MtId? {
        if (tabs.isEmpty()) return null
        val ordered = all()
        val index = ordered.indexOfFirst { it.documentId == activeId }
        val previous = ordered[(index - 1).mod(ordered.size)]
        open(previous.documentId, nowMs)
        return activeId
    }

    /**
     * Dirty tabs blocking a clean shutdown.
     */
    public fun dirtyTabs(): List<DocTab> = tabs.filter { it.dirty }
}

/**
 * Most-recently-used document history.
 */
public class DocRecents(
    private val capacity: Int = 20,
) {
    private val order = mutableListOf<MtId>()

    /**
     * Record opening [id]; repeats move to the front.
     */
    public fun record(id: MtId) {
        order.remove(id)
        order.add(0, id)
        while (order.size > capacity) order.removeAt(order.lastIndex)
    }

    /**
     * Recent ids, most recent first.
     */
    public fun list(): List<MtId> = order.toList()

    /**
     * Forget [id], for example after permanent deletion.
     */
    public fun forget(id: MtId) {
        order.remove(id)
    }

    /**
     * Recent entries resolved against [workspace], skipping missing or trashed.
     */
    public fun resolve(workspace: DocWorkspace): List<DocEntry> =
        order.mapNotNull { workspace.byId(it) }.filter { !it.isTrashed }
}

/**
 * Dirty state tracked by revision counters.
 */
public class DocDirtyTracker {
    private var savedRevision: Long = 0L
    private var currentRevision: Long = 0L
    private var lastEditAtMs: Long = 0L
    private var lastSaveAtMs: Long = 0L

    /**
     * Whether there are unsaved edits.
     */
    public val isDirty: Boolean get() = currentRevision != savedRevision

    /**
     * Number of edits since the last save.
     */
    public val unsavedEdits: Long get() = currentRevision - savedRevision

    /**
     * Record an edit at [nowMs].
     */
    public fun edited(nowMs: Long) {
        currentRevision++
        lastEditAtMs = nowMs
    }

    /**
     * Mark the current revision saved at [nowMs].
     */
    public fun saved(nowMs: Long) {
        savedRevision = currentRevision
        lastSaveAtMs = nowMs
    }

    /**
     * Milliseconds since the last edit.
     */
    public fun idleMs(nowMs: Long): Long = max(0L, nowMs - lastEditAtMs)

    /**
     * Milliseconds since the last save.
     */
    public fun sinceSaveMs(nowMs: Long): Long = max(0L, nowMs - lastSaveAtMs)
}

/**
 * Autosave policy configuration.
 */
public data class AutosaveConfig(
    val enabled: Boolean = true,
    val idleDelayMs: Long = 2_000L,
    val maxUnsavedMs: Long = 30_000L,
    val maxUnsavedEdits: Long = 50L,
    val pauseOnBatterySaver: Boolean = true,
    val pauseWhileDragging: Boolean = true,
)

/**
 * Autosave decision with reason.
 */
public data class AutosaveDecision(
    val shouldSave: Boolean,
    val reason: String,
)

/**
 * Decides when autosave should run.
 */
public object AutosavePolicy {
    /**
     * Evaluate autosave for [tracker] in the current editor state.
     */
    public fun decide(
        tracker: DocDirtyTracker,
        nowMs: Long,
        config: AutosaveConfig = AutosaveConfig(),
        batterySaver: Boolean = false,
        dragging: Boolean = false,
        modalOpen: Boolean = false,
    ): AutosaveDecision {
        if (!config.enabled) return AutosaveDecision(false, "autosave disabled")
        if (!tracker.isDirty) return AutosaveDecision(false, "clean")
        if (batterySaver && config.pauseOnBatterySaver) {
            return AutosaveDecision(false, "battery saver")
        }
        if (dragging && config.pauseWhileDragging) return AutosaveDecision(false, "drag in progress")
        if (modalOpen) return AutosaveDecision(false, "modal open")
        if (tracker.unsavedEdits >= config.maxUnsavedEdits) {
            return AutosaveDecision(true, "edit count threshold")
        }
        if (tracker.sinceSaveMs(nowMs) >= config.maxUnsavedMs) {
            return AutosaveDecision(true, "max unsaved time")
        }
        if (tracker.idleMs(nowMs) >= config.idleDelayMs) {
            return AutosaveDecision(true, "idle")
        }
        return AutosaveDecision(false, "waiting for idle")
    }

    /**
     * Milliseconds until the next autosave check is worthwhile, or null when clean.
     */
    public fun nextCheckInMs(
        tracker: DocDirtyTracker,
        nowMs: Long,
        config: AutosaveConfig = AutosaveConfig(),
    ): Long? {
        if (!config.enabled || !tracker.isDirty) return null
        val idleRemaining = config.idleDelayMs - tracker.idleMs(nowMs)
        val maxRemaining = config.maxUnsavedMs - tracker.sinceSaveMs(nowMs)
        return max(0L, minOf(idleRemaining, maxRemaining))
    }
}

/**
 * One saved snapshot of a document.
 */
public data class DocSnapshot(
    val id: String,
    val documentId: MtId,
    val createdAtMs: Long,
    val label: String,
    val sizeBytes: Long,
    val pinned: Boolean = false,
    val automatic: Boolean = true,
)

/**
 * Snapshot retention and pruning.
 */
public object SnapshotPolicy {
    /**
     * Snapshots to delete keeping [keep] newest automatic ones; pinned and manual survive.
     */
    public fun prune(
        snapshots: List<DocSnapshot>,
        keep: Int,
    ): List<DocSnapshot> {
        val automatic =
            snapshots
                .filter { it.automatic && !it.pinned }
                .sortedByDescending { it.createdAtMs }
        return automatic.drop(max(0, keep))
    }

    /**
     * Whether a new automatic snapshot is due given the last one.
     */
    public fun due(
        lastSnapshotAtMs: Long?,
        nowMs: Long,
        intervalMs: Long,
        dirty: Boolean,
    ): Boolean {
        if (!dirty) return false
        if (lastSnapshotAtMs == null) return true
        return nowMs - lastSnapshotAtMs >= intervalMs
    }

    /**
     * Default label for an automatic snapshot.
     */
    public fun autoLabel(nowMs: Long): String = "Autosave " + nowMs
}

/**
 * Structural summary of a document.
 */
public data class DocStats(
    val screens: Int,
    val components: Int,
    val resources: Int,
    val nodes: Int,
    val maxDepth: Int,
    val kinds: Map<String, Int>,
    val boundProps: Int,
    val actionProps: Int,
) {
    /**
     * Most used kind, or null for an empty document.
     */
    public fun dominantKind(): String? = kinds.maxByOrNull { it.value }?.key
}

/**
 * Computes document statistics from the multi-target IR.
 */
public object DocStatistics {
    /**
     * Statistics for [document].
     */
    public fun of(document: MtDocument): DocStats {
        var nodes = 0
        var maxDepth = 0
        var bound = 0
        var actions = 0
        val kinds = mutableMapOf<String, Int>()

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            nodes++
            if (depth > maxDepth) maxDepth = depth
            kinds[node.kind] = (kinds[node.kind] ?: 0) + 1
            for (prop in node.props) {
                if (prop.value is dev.rotalex.lutter.model.multitarget.MtValue.Binding) bound++
                if (prop.name == "onClick") actions++
            }
            for (child in node.children) walk(child, depth + 1)
        }
        for (screen in document.screens) walk(screen.root, 1)
        for (component in document.components) walk(component.root, 1)
        return DocStats(
            screens = document.screens.size,
            components = document.components.size,
            resources = document.resources.size,
            nodes = nodes,
            maxDepth = maxDepth,
            kinds = kinds,
            boundProps = bound,
            actionProps = actions,
        )
    }

    /**
     * Rough serialized size estimate in bytes for quota display.
     */
    public fun estimatedBytes(document: MtDocument): Long {
        val stats = of(document)
        return 512L + stats.nodes * 96L + stats.screens * 128L +
            stats.components * 256L + stats.resources * 64L
    }
}

/**
 * Difference summary between two document versions.
 */
public data class DocDiffSummary(
    val screensAdded: List<String>,
    val screensRemoved: List<String>,
    val screensRenamed: List<String>,
    val componentsAdded: List<String>,
    val componentsRemoved: List<String>,
    val nodeDelta: Int,
    val themeChanged: Boolean,
) {
    /**
     * Whether anything changed.
     */
    val isEmpty: Boolean
        get() =
            screensAdded.isEmpty() &&
                screensRemoved.isEmpty() &&
                screensRenamed.isEmpty() &&
                componentsAdded.isEmpty() &&
                componentsRemoved.isEmpty() &&
                nodeDelta == 0 &&
                !themeChanged

    /**
     * One-line human summary.
     */
    public fun describe(): String {
        if (isEmpty) return "No changes"
        val parts = mutableListOf<String>()
        if (screensAdded.isNotEmpty()) parts += "+" + screensAdded.size + " screens"
        if (screensRemoved.isNotEmpty()) parts += "-" + screensRemoved.size + " screens"
        if (screensRenamed.isNotEmpty()) parts += screensRenamed.size.toString() + " renamed"
        if (componentsAdded.isNotEmpty()) parts += "+" + componentsAdded.size + " components"
        if (componentsRemoved.isNotEmpty()) parts += "-" + componentsRemoved.size + " components"
        if (nodeDelta != 0) parts += (if (nodeDelta > 0) "+" else "") + nodeDelta + " nodes"
        if (themeChanged) parts += "theme changed"
        return parts.joinToString(", ")
    }
}

/**
 * Structural diff between document versions, for snapshot history.
 */
public object DocDiff {
    /**
     * Diff [before] against [after] by screen and component identity.
     */
    public fun between(
        before: MtDocument,
        after: MtDocument,
    ): DocDiffSummary {
        val beforeScreens = before.screens.associateBy { it.id }
        val afterScreens = after.screens.associateBy { it.id }
        val beforeComponents = before.components.associateBy { it.id }
        val afterComponents = after.components.associateBy { it.id }
        return DocDiffSummary(
            screensAdded = after.screens.filter { it.id !in beforeScreens }.map { it.name },
            screensRemoved = before.screens.filter { it.id !in afterScreens }.map { it.name },
            screensRenamed =
                after.screens
                    .filter { screen ->
                        val old = beforeScreens[screen.id]
                        old != null && old.name != screen.name
                    }.map { it.name },
            componentsAdded = after.components.filter { it.id !in beforeComponents }.map { it.name },
            componentsRemoved = before.components.filter { it.id !in afterComponents }.map { it.name },
            nodeDelta = DocStatistics.of(after).nodes - DocStatistics.of(before).nodes,
            themeChanged = before.theme != after.theme,
        )
    }
}

/**
 * Sync conflict state between local and remote revisions.
 */
public enum class ConflictKind { NONE, LOCAL_AHEAD, REMOTE_AHEAD, DIVERGED }

/**
 * Conflict resolution strategy.
 */
public enum class ConflictStrategy { KEEP_LOCAL, KEEP_REMOTE, KEEP_BOTH, MERGE_SCREENS }

/**
 * Detects and resolves document sync conflicts.
 */
public object DocConflicts {
    /**
     * Classify revisions against their common [baseRevision].
     */
    public fun classify(
        baseRevision: Long,
        localRevision: Long,
        remoteRevision: Long,
    ): ConflictKind =
        when {
            localRevision == remoteRevision -> ConflictKind.NONE
            localRevision == baseRevision -> ConflictKind.REMOTE_AHEAD
            remoteRevision == baseRevision -> ConflictKind.LOCAL_AHEAD
            else -> ConflictKind.DIVERGED
        }

    /**
     * Recommended strategy; diverged documents keep both copies by default.
     */
    public fun recommended(kind: ConflictKind): ConflictStrategy =
        when (kind) {
            ConflictKind.NONE, ConflictKind.LOCAL_AHEAD -> ConflictStrategy.KEEP_LOCAL
            ConflictKind.REMOTE_AHEAD -> ConflictStrategy.KEEP_REMOTE
            ConflictKind.DIVERGED -> ConflictStrategy.KEEP_BOTH
        }

    /**
     * Merge screens of two diverged documents; local wins on id collision,
     * remote-only screens are appended with a suffix in the name.
     */
    public fun mergeScreens(
        local: MtDocument,
        remote: MtDocument,
    ): MtDocument {
        val localIds = local.screens.map { it.id }.toSet()
        val appended =
            remote.screens
                .filter { it.id !in localIds }
                .map { it.copy(name = it.name + " (remote)") }
        val localComponentIds = local.components.map { it.id }.toSet()
        val appendedComponents = remote.components.filter { it.id !in localComponentIds }
        return local.copy(
            screens = local.screens + appended,
            components = local.components + appendedComponents,
        )
    }

    /**
     * Name for the kept-both copy of a conflicted document.
     */
    public fun conflictCopyName(
        name: String,
        taken: Set<String>,
    ): String = DocNaming.uniqueName(name + " (conflict)", taken)
}

/**
 * Import validation outcome.
 */
public data class ImportCheck(
    val accepted: Boolean,
    val problems: List<String>,
    val warnings: List<String>,
)

/**
 * Validates files offered for import.
 */
public object DocImport {
    /**
     * Accepted import extensions.
     */
    public val acceptedExtensions: Set<String> = setOf("lutter", "json", "zip")

    /**
     * Maximum import size in bytes.
     */
    public const val MAX_IMPORT_BYTES: Long = 25L * 1024L * 1024L

    /**
     * Current schema version this build can read without migration.
     */
    public const val CURRENT_SCHEMA: Int = 1

    /**
     * Check an import candidate.
     */
    public fun check(
        fileName: String,
        sizeBytes: Long,
        schemaVersion: Int,
    ): ImportCheck {
        val problems = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val extension = fileName.substringAfterLast('.', "").lowercase()
        if (extension !in acceptedExtensions) {
            problems += "unsupported extension ." + extension
        }
        if (sizeBytes <= 0L) problems += "file is empty"
        if (sizeBytes > MAX_IMPORT_BYTES) problems += "file exceeds 25 MB import limit"
        if (schemaVersion > CURRENT_SCHEMA) {
            problems += "schema version " + schemaVersion + " is newer than this build"
        }
        if (schemaVersion < CURRENT_SCHEMA) {
            warnings += "schema version " + schemaVersion + " will be migrated"
        }
        if (sizeBytes > MAX_IMPORT_BYTES / 2) warnings += "large document may open slowly"
        return ImportCheck(problems.isEmpty(), problems, warnings)
    }

    /**
     * Document name derived from an imported file name.
     */
    public fun nameFromFile(fileName: String): String {
        val base = fileName.substringAfterLast('/').substringBeforeLast('.')
        val cleaned = base.replace('_', ' ').replace('-', ' ').trim()
        return cleaned.ifEmpty { "Imported document" }
    }
}

/**
 * Storage quota accounting.
 */
public data class DocQuota(
    val usedBytes: Long,
    val limitBytes: Long,
) {
    /**
     * Remaining bytes, never negative.
     */
    val remainingBytes: Long get() = max(0L, limitBytes - usedBytes)

    /**
     * Used percentage 0..100.
     */
    val usedPercent: Int
        get() = if (limitBytes <= 0L) 100 else (usedBytes * 100L / limitBytes).toInt().coerceIn(0, 100)

    /**
     * Whether [additionalBytes] fits.
     */
    public fun canFit(additionalBytes: Long): Boolean = usedBytes + additionalBytes <= limitBytes

    /**
     * Whether usage is at or above the warning threshold.
     */
    public fun isNearLimit(thresholdPercent: Int = 85): Boolean = usedPercent >= thresholdPercent
}

/**
 * One crash-recovery journal entry.
 */
public data class JournalEntry(
    val documentId: MtId,
    val revision: Long,
    val savedAtMs: Long,
    val sizeBytes: Long,
    val cleanShutdown: Boolean,
)

/**
 * Recovery decisions from journal entries after a crash.
 */
public object DocRecovery {
    /**
     * Entries needing recovery: latest per document without clean shutdown.
     */
    public fun recoverable(entries: List<JournalEntry>): List<JournalEntry> {
        val latest =
            entries
                .groupBy { it.documentId }
                .mapValues { (_, group) -> group.maxByOrNull { it.revision } }
        return latest.values
            .filterNotNull()
            .filter { !it.cleanShutdown }
            .sortedByDescending { it.savedAtMs }
    }

    /**
     * Whether recovery should be offered for [entry] given the on-disk save time.
     */
    public fun shouldOffer(
        entry: JournalEntry,
        lastDiskSaveAtMs: Long,
    ): Boolean = !entry.cleanShutdown && entry.savedAtMs > lastDiskSaveAtMs

    /**
     * Journal entries safe to discard after a clean session.
     */
    public fun discardable(
        entries: List<JournalEntry>,
        nowMs: Long,
        maxAgeMs: Long,
    ): List<JournalEntry> = entries.filter { it.cleanShutdown || nowMs - it.savedAtMs > maxAgeMs }
}

/**
 * Starter document template.
 */
public data class DocTemplate(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val screenCount: Int,
)

/**
 * Built-in starter templates.
 */
public object DocTemplates {
    /**
     * All templates in declaration order.
     */
    public val templates: List<DocTemplate> =
        listOf(
            DocTemplate(
                id = "blank",
                name = "Blank",
                description = "empty canvas one screen",
                category = "general",
                screenCount = 1,
            ),
            DocTemplate(
                id = "login",
                name = "Login",
                description = "email password and sign in",
                category = "auth",
                screenCount = 1,
            ),
            DocTemplate(
                id = "signup",
                name = "Sign Up",
                description = "registration form with validation",
                category = "auth",
                screenCount = 1,
            ),
            DocTemplate(
                id = "onboarding",
                name = "Onboarding",
                description = "three page intro with pager",
                category = "auth",
                screenCount = 3,
            ),
            DocTemplate(
                id = "homeFeed",
                name = "Home Feed",
                description = "top bar list and bottom navigation",
                category = "social",
                screenCount = 1,
            ),
            DocTemplate(
                id = "profile",
                name = "Profile",
                description = "avatar stats and actions",
                category = "social",
                screenCount = 1,
            ),
            DocTemplate(
                id = "settings",
                name = "Settings",
                description = "grouped switches and rows",
                category = "utility",
                screenCount = 1,
            ),
            DocTemplate(
                id = "detail",
                name = "Detail",
                description = "hero image text and actions",
                category = "content",
                screenCount = 1,
            ),
            DocTemplate(
                id = "listDetail",
                name = "List Detail",
                description = "list plus detail screens",
                category = "content",
                screenCount = 2,
            ),
            DocTemplate(
                id = "form",
                name = "Form",
                description = "labeled fields and submit",
                category = "forms",
                screenCount = 1,
            ),
            DocTemplate(
                id = "checkout",
                name = "Checkout",
                description = "cart summary and payment",
                category = "commerce",
                screenCount = 2,
            ),
            DocTemplate(
                id = "productGrid",
                name = "Product Grid",
                description = "grid of cards with prices",
                category = "commerce",
                screenCount = 1,
            ),
            DocTemplate(
                id = "cart",
                name = "Cart",
                description = "items quantities and total",
                category = "commerce",
                screenCount = 1,
            ),
            DocTemplate(
                id = "chat",
                name = "Chat",
                description = "message list and composer",
                category = "social",
                screenCount = 1,
            ),
            DocTemplate(
                id = "dashboard",
                name = "Dashboard",
                description = "stat cards and chart placeholder",
                category = "data",
                screenCount = 1,
            ),
            DocTemplate(
                id = "search",
                name = "Search",
                description = "field chips and results",
                category = "utility",
                screenCount = 1,
            ),
            DocTemplate(
                id = "gallery",
                name = "Gallery",
                description = "photo grid with captions",
                category = "media",
                screenCount = 1,
            ),
            DocTemplate(
                id = "player",
                name = "Player",
                description = "media surface and controls",
                category = "media",
                screenCount = 1,
            ),
            DocTemplate(
                id = "mapPlaceholder",
                name = "Map",
                description = "map surface with pins list",
                category = "utility",
                screenCount = 1,
            ),
            DocTemplate(
                id = "calendar",
                name = "Calendar",
                description = "month grid and events",
                category = "data",
                screenCount = 1,
            ),
            DocTemplate(
                id = "todo",
                name = "Todo",
                description = "checklist with fab",
                category = "utility",
                screenCount = 1,
            ),
            DocTemplate(
                id = "notes",
                name = "Notes",
                description = "note list and editor",
                category = "content",
                screenCount = 2,
            ),
            DocTemplate(
                id = "emptyState",
                name = "Empty State",
                description = "illustration text and action",
                category = "utility",
                screenCount = 1,
            ),
            DocTemplate(
                id = "errorState",
                name = "Error State",
                description = "message and retry action",
                category = "utility",
                screenCount = 1,
            ),
            DocTemplate(
                id = "paywall",
                name = "Paywall",
                description = "plans comparison and subscribe",
                category = "commerce",
                screenCount = 1,
            ),
            DocTemplate(
                id = "splash",
                name = "Splash",
                description = "logo and progress",
                category = "auth",
                screenCount = 1,
            ),
        )

    /**
     * Template by [id], or null.
     */
    public fun byId(id: String): DocTemplate? = templates.firstOrNull { it.id == id }

    /**
     * Templates in one [category].
     */
    public fun byCategory(category: String): List<DocTemplate> =
        templates.filter { it.category.equals(category, ignoreCase = true) }

    /**
     * Distinct categories, sorted.
     */
    public fun categories(): List<String> = templates.map { it.category }.distinct().sorted()

    /**
     * Search templates by name, description or category.
     */
    public fun search(query: String): List<DocTemplate> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return templates
        return templates.filter { template ->
            needle in template.name.lowercase() ||
                needle in template.description.lowercase() ||
                needle in template.category.lowercase()
        }
    }
}

/**
 * Sharing permission level for a document link.
 */
public enum class SharePermission { NONE, VIEW, COMMENT, EDIT }

/**
 * Share link model with expiry.
 */
public data class DocShareLink(
    val documentId: MtId,
    val permission: SharePermission,
    val expiresAtMs: Long? = null,
    val passwordProtected: Boolean = false,
) {
    /**
     * Whether the link is usable at [nowMs].
     */
    public fun isUsable(nowMs: Long): Boolean =
        permission != SharePermission.NONE &&
            (expiresAtMs == null || nowMs < expiresAtMs)

    /**
     * Whether the link grants editing.
     */
    public fun canEdit(nowMs: Long): Boolean = isUsable(nowMs) && permission == SharePermission.EDIT
}

/**
 * Relative time label for library rows.
 */
public object DocTimeLabels {
    /**
     * Label such as "just now", "5m ago", "3h ago", "2d ago" or "12w ago".
     */
    public fun relative(
        nowMs: Long,
        thenMs: Long,
    ): String {
        val diff = max(0L, nowMs - thenMs)
        val minutes = diff / 60_000L
        val hours = diff / 3_600_000L
        val days = diff / 86_400_000L
        return when {
            diff < 60_000L -> "just now"
            minutes < 60L -> minutes.toString() + "m ago"
            hours < 24L -> hours.toString() + "h ago"
            days < 7L -> days.toString() + "d ago"
            days < 30L -> (days / 7L).toString() + "w ago"
            days < 365L -> (days / 30L).toString() + "mo ago"
            else -> (days / 365L).toString() + "y ago"
        }
    }

    /**
     * Human byte size such as "12 KB" or "3.4 MB".
     */
    public fun humanBytes(bytes: Long): String {
        if (bytes < 1024L) return bytes.toString() + " B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return formatOneDecimal(kb) + " KB"
        val mb = kb / 1024.0
        if (mb < 1024.0) return formatOneDecimal(mb) + " MB"
        return formatOneDecimal(mb / 1024.0) + " GB"
    }

    private fun formatOneDecimal(value: Double): String {
        val rounded = (value * 10.0).toLong()
        val whole = rounded / 10L
        val tenth = rounded % 10L
        return if (tenth == 0L) whole.toString() else whole.toString() + "." + tenth
    }
}

/**
 * Recency bucket for grouping the document library.
 */
public enum class DocRecencyBucket { TODAY, YESTERDAY, THIS_WEEK, THIS_MONTH, OLDER }

/**
 * Groups documents by recency for library sections.
 */
public object DocGrouping {
    /**
     * Bucket for a modification time relative to [nowMs] and the start of today.
     */
    public fun bucket(
        modifiedAtMs: Long,
        nowMs: Long,
        startOfTodayMs: Long,
    ): DocRecencyBucket {
        val dayMs = 86_400_000L
        return when {
            modifiedAtMs >= startOfTodayMs -> DocRecencyBucket.TODAY
            modifiedAtMs >= startOfTodayMs - dayMs -> DocRecencyBucket.YESTERDAY
            modifiedAtMs >= nowMs - 7L * dayMs -> DocRecencyBucket.THIS_WEEK
            modifiedAtMs >= nowMs - 30L * dayMs -> DocRecencyBucket.THIS_MONTH
            else -> DocRecencyBucket.OLDER
        }
    }

    /**
     * Group entries into buckets, newest first inside each bucket.
     */
    public fun group(
        entries: List<DocEntry>,
        nowMs: Long,
        startOfTodayMs: Long,
    ): Map<DocRecencyBucket, List<DocEntry>> =
        entries
            .groupBy { bucket(it.modifiedAtMs, nowMs, startOfTodayMs) }
            .mapValues { (_, group) -> group.sortedByDescending { it.modifiedAtMs } }

    /**
     * Section title for a bucket.
     */
    public fun title(bucket: DocRecencyBucket): String =
        when (bucket) {
            DocRecencyBucket.TODAY -> "Today"
            DocRecencyBucket.YESTERDAY -> "Yesterday"
            DocRecencyBucket.THIS_WEEK -> "This week"
            DocRecencyBucket.THIS_MONTH -> "This month"
            DocRecencyBucket.OLDER -> "Older"
        }
}

/**
 * Multi-selection model for batch document operations.
 */
public class DocSelection {
    private val selected = LinkedHashSet<MtId>()

    /**
     * Selected ids in selection order.
     */
    public fun ids(): List<MtId> = selected.toList()

    /**
     * Number selected.
     */
    public val size: Int get() = selected.size

    /**
     * Whether [id] is selected.
     */
    public fun isSelected(id: MtId): Boolean = id in selected

    /**
     * Toggle one document.
     */
    public fun toggle(id: MtId) {
        if (!selected.add(id)) selected.remove(id)
    }

    /**
     * Select a range between two ids in [orderedIds], inclusive.
     */
    public fun selectRange(
        orderedIds: List<MtId>,
        from: MtId,
        to: MtId,
    ) {
        val fromIndex = orderedIds.indexOf(from)
        val toIndex = orderedIds.indexOf(to)
        if (fromIndex < 0 || toIndex < 0) return
        val range = if (fromIndex <= toIndex) fromIndex..toIndex else toIndex..fromIndex
        for (index in range) selected += orderedIds[index]
    }

    /**
     * Select every id in [ids].
     */
    public fun selectAll(ids: List<MtId>) {
        selected += ids
    }

    /**
     * Clear the selection.
     */
    public fun clear() {
        selected.clear()
    }

    /**
     * Drop ids that no longer exist in [workspace].
     */
    public fun retainExisting(workspace: DocWorkspace) {
        selected.removeAll { workspace.byId(it) == null }
    }
}

/**
 * Outcome of a batch operation over several documents.
 */
public data class DocBatchResult(
    val succeeded: List<MtId>,
    val failed: Map<MtId, String>,
) {
    /**
     * Whether every document succeeded.
     */
    val allSucceeded: Boolean get() = failed.isEmpty()
}

/**
 * Batch operations over a workspace selection.
 */
public object DocBatch {
    /**
     * Trash every document in [ids].
     */
    public fun trashAll(
        workspace: DocWorkspace,
        ids: List<MtId>,
        nowMs: Long,
    ): DocBatchResult = run(ids) { workspace.trash(it, nowMs) }

    /**
     * Restore every document in [ids].
     */
    public fun restoreAll(
        workspace: DocWorkspace,
        ids: List<MtId>,
        nowMs: Long,
    ): DocBatchResult = run(ids) { workspace.restore(it, nowMs) }

    /**
     * Favorite every document in [ids] that is not already a favorite.
     */
    public fun favoriteAll(
        workspace: DocWorkspace,
        ids: List<MtId>,
    ): DocBatchResult {
        val succeeded = mutableListOf<MtId>()
        val failed = mutableMapOf<MtId, String>()
        for (id in ids) {
            val entry = workspace.byId(id)
            when {
                entry == null -> {
                    failed[id] = "document not found"
                }

                entry.favorite -> {
                    succeeded += id
                }

                else -> {
                    workspace.toggleFavorite(id)
                    succeeded += id
                }
            }
        }
        return DocBatchResult(succeeded, failed)
    }

    /**
     * Add [tag] to every document in [ids].
     */
    public fun tagAll(
        workspace: DocWorkspace,
        ids: List<MtId>,
        tag: String,
    ): DocBatchResult = run(ids) { workspace.addTag(it, tag) }

    private fun run(
        ids: List<MtId>,
        operation: (MtId) -> DocResult,
    ): DocBatchResult {
        val succeeded = mutableListOf<MtId>()
        val failed = mutableMapOf<MtId, String>()
        for (id in ids) {
            when (val result = operation(id)) {
                is DocResult.Ok -> succeeded += id
                is DocResult.Rejected -> failed[id] = result.message
            }
        }
        return DocBatchResult(succeeded, failed)
    }
}

/**
 * Duplicate detection across the library.
 */
public object DocDuplicates {
    /**
     * Groups of live documents sharing a normalized name.
     */
    public fun sameName(workspace: DocWorkspace): List<List<DocEntry>> =
        workspace
            .all()
            .filter { !it.isTrashed }
            .groupBy { it.name.trim().lowercase() }
            .values
            .filter { it.size > 1 }

    /**
     * Groups sharing size and screen count, likely copies.
     */
    public fun likelyCopies(workspace: DocWorkspace): List<List<DocEntry>> =
        workspace
            .all()
            .filter { !it.isTrashed && it.sizeBytes > 0L }
            .groupBy { it.sizeBytes to it.screenCount }
            .values
            .filter { it.size > 1 }

    /**
     * Bytes reclaimable by deleting all but the newest of each copy group.
     */
    public fun reclaimableBytes(workspace: DocWorkspace): Long =
        likelyCopies(workspace).sumOf { group ->
            group.sortedByDescending { it.modifiedAtMs }.drop(1).sumOf { it.sizeBytes }
        }
}

/**
 * Workspace manifest encoding for backup and migration.
 */
public object DocManifest {
    /**
     * Manifest format version.
     */
    public const val VERSION: Int = 1

    /**
     * Encode entries as tab separated lines with a version header.
     * Names and tags must not contain tabs or newlines; they are escaped.
     */
    public fun encode(entries: List<DocEntry>): String {
        val builder = StringBuilder()
        builder.append("lutter-manifest v").append(VERSION).append("\n")
        for (entry in entries) {
            builder.append(entry.id.value).append("\t")
            builder.append(escape(entry.name)).append("\t")
            builder.append(entry.createdAtMs).append("\t")
            builder.append(entry.modifiedAtMs).append("\t")
            builder.append(entry.sizeBytes).append("\t")
            builder.append(entry.screenCount).append("\t")
            builder.append(if (entry.favorite) "1" else "0").append("\t")
            builder.append(entry.tags.sorted().joinToString(",") { escape(it) })
            builder.append("\n")
        }
        return builder.toString()
    }

    /**
     * Decode a manifest; malformed lines are skipped.
     */
    public fun decode(text: String): List<DocEntry> {
        val lines = text.lines()
        if (lines.isEmpty() || !lines.first().startsWith("lutter-manifest")) {
            return emptyList()
        }
        val entries = mutableListOf<DocEntry>()
        for (line in lines.drop(1)) {
            if (line.isBlank()) continue
            val fields = line.split("\t")
            if (fields.size < 8) continue
            entries +=
                DocEntry(
                    id = MtId(fields[0]),
                    name = unescape(fields[1]),
                    createdAtMs = fields[2].toLongOrNull() ?: 0L,
                    modifiedAtMs = fields[3].toLongOrNull() ?: 0L,
                    sizeBytes = fields[4].toLongOrNull() ?: 0L,
                    screenCount = fields[5].toIntOrNull() ?: 0,
                    favorite = fields[6] == "1",
                    tags =
                        fields[7]
                            .split(",")
                            .filter { it.isNotEmpty() }
                            .map { unescape(it) }
                            .toSet(),
                )
        }
        return entries
    }

    private fun escape(value: String): String =
        value
            .replace("\\", "\\\\")
            .replace("\t", "\\t")
            .replace("\n", "\\n")
            .replace(",", "\\,")

    private fun unescape(value: String): String {
        val builder = StringBuilder()
        var index = 0
        while (index < value.length) {
            val ch = value[index]
            if (ch == '\\' && index + 1 < value.length) {
                when (value[index + 1]) {
                    't' -> builder.append("\t")
                    'n' -> builder.append("\n")
                    ',' -> builder.append(",")
                    '\\' -> builder.append("\\")
                    else -> builder.append(value[index + 1])
                }
                index += 2
            } else {
                builder.append(ch)
                index++
            }
        }
        return builder.toString()
    }
}

/**
 * Search highlight ranges inside a document name.
 */
public object DocSearchHighlight {
    /**
     * Character ranges of [query] terms inside [name], case insensitive.
     */
    public fun ranges(
        name: String,
        query: String,
    ): List<IntRange> {
        val terms = DocQuery.parse(query).terms
        val lowerName = name.lowercase()
        val ranges = mutableListOf<IntRange>()
        for (term in terms) {
            var from = 0
            while (true) {
                val index = lowerName.indexOf(term, from)
                if (index < 0) break
                ranges += index until index + term.length
                from = index + term.length
            }
        }
        return ranges.sortedBy { it.first }
    }

    /**
     * Name split into (text, highlighted) segments for [query].
     */
    public fun segments(
        name: String,
        query: String,
    ): List<Pair<String, Boolean>> {
        val ranges = ranges(name, query)
        if (ranges.isEmpty()) return listOf(name to false)
        val highlighted = BooleanArray(name.length)
        for (range in ranges) {
            for (index in range) {
                if (index in highlighted.indices) highlighted[index] = true
            }
        }
        val segments = mutableListOf<Pair<String, Boolean>>()
        var start = 0
        for (index in 1..name.length) {
            if (index == name.length || highlighted[index] != highlighted[start]) {
                segments += name.substring(start, index) to highlighted[start]
                start = index
            }
        }
        return segments
    }
}
