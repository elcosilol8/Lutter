package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One recorded transaction in an undo journal.
 */
public data class DeepJournalEntry(
    val sequence: Long,
    val label: String,
    val patch: DeepPatch,
    val inverse: DeepPatch,
    val timestampMillis: Long,
    val groupId: String? = null,
    val fingerprintAfter: String = "",
)

/**
 * Undo and redo journal over document patches with grouping and compaction.
 */
public class DeepJournal(
    initial: MtDocument,
    private val capacity: Int = 200,
    private val clock: () -> Long = { 0L },
) {
    private var current: MtDocument = initial
    private val undoStack = mutableListOf<DeepJournalEntry>()
    private val redoStack = mutableListOf<DeepJournalEntry>()
    private var nextSequence = 1L
    private var openGroup: String? = null
    private val checkpoints = mutableMapOf<String, Pair<MtDocument, Long>>()

    /**
     * Current document state.
     */
    public val document: MtDocument get() = current

    /**
     * True when an undo step is available.
     */
    public val canUndo: Boolean get() = undoStack.isNotEmpty()

    /**
     * True when a redo step is available.
     */
    public val canRedo: Boolean get() = redoStack.isNotEmpty()

    /**
     * Number of undoable entries.
     */
    public val undoDepth: Int get() = undoStack.size

    /**
     * Number of redoable entries.
     */
    public val redoDepth: Int get() = redoStack.size

    /**
     * Labels of undoable entries, oldest first.
     */
    public fun undoLabels(): List<String> = undoStack.map { it.label }

    /**
     * Labels of redoable entries, next redo first.
     */
    public fun redoLabels(): List<String> = redoStack.reversed().map { it.label }

    /**
     * Applies a patch as one transaction and records its inverse.
     */
    public fun execute(
        label: String,
        patch: DeepPatch,
    ): MtDocument {
        if (patch.isEmpty) return current
        val compacted = DeepPatcher.compact(patch)
        val inverse = DeepPatcher.invert(current, compacted)
        current = DeepPatcher.apply(current, compacted)
        val entry =
            DeepJournalEntry(
                sequence = nextSequence++,
                label = label,
                patch = compacted,
                inverse = inverse,
                timestampMillis = clock(),
                groupId = openGroup,
                fingerprintAfter = DeepCanonical.fingerprint(current),
            )
        undoStack.add(entry)
        redoStack.clear()
        trimToCapacity()
        return current
    }

    /**
     * Transforms the document, diffing to build the transaction patch.
     */
    public fun transact(
        label: String,
        transform: (MtDocument) -> MtDocument,
    ): MtDocument {
        val next = transform(current)
        if (DeepCanonical.canonicallyEqual(current, next)) return current
        return execute(label, DeepPatcher.build(current, next))
    }

    /**
     * Opens a named group; consecutive executes merge into one undo step on close.
     */
    public fun beginGroup(groupId: String) {
        openGroup = groupId
    }

    /**
     * Closes the open group, compacting its entries into a single entry.
     */
    public fun endGroup(label: String? = null) {
        val group = openGroup ?: return
        openGroup = null
        val grouped = undoStack.filter { it.groupId == group }
        if (grouped.size <= 1) return
        val combinedPatch = DeepPatcher.compact(DeepPatch(grouped.flatMap { it.patch.ops }))
        val combinedInverse = DeepPatch(grouped.reversed().flatMap { it.inverse.ops })
        undoStack.removeAll(grouped)
        undoStack.add(
            DeepJournalEntry(
                sequence = grouped.first().sequence,
                label = label ?: grouped.first().label,
                patch = combinedPatch,
                inverse = combinedInverse,
                timestampMillis = grouped.last().timestampMillis,
                groupId = group,
                fingerprintAfter = grouped.last().fingerprintAfter,
            ),
        )
    }

    /**
     * Undoes the most recent transaction, returning its label or null.
     */
    public fun undo(): String? {
        val entry = undoStack.removeLastOrNull() ?: return null
        current = DeepPatcher.apply(current, entry.inverse)
        redoStack.add(entry)
        return entry.label
    }

    /**
     * Redoes the most recently undone transaction.
     */
    public fun redo(): String? {
        val entry = redoStack.removeLastOrNull() ?: return null
        current = DeepPatcher.apply(current, entry.patch)
        undoStack.add(entry)
        return entry.label
    }

    /**
     * Undoes until the entry with the given label is undone, inclusive.
     */
    public fun undoUntil(label: String): Int {
        var count = 0
        while (undoStack.isNotEmpty()) {
            val undone = undo() ?: break
            count++
            if (undone == label) break
        }
        return count
    }

    /**
     * Redoes every available entry.
     */
    public fun redoAll(): Int {
        var count = 0
        while (redo() != null) count++
        return count
    }

    /**
     * Undoes every entry, returning to the initial state.
     */
    public fun undoAll(): Int {
        var count = 0
        while (undo() != null) count++
        return count
    }

    /**
     * Saves a named checkpoint of the current state.
     */
    public fun checkpoint(name: String) {
        checkpoints[name] = current to (nextSequence - 1)
    }

    /**
     * Restores a checkpoint as a new undoable transaction.
     */
    public fun restoreCheckpoint(name: String): Boolean {
        val (snapshot, _) = checkpoints[name] ?: return false
        transact("Restore " + name) { snapshot }
        return true
    }

    /**
     * Names of saved checkpoints.
     */
    public fun checkpointNames(): Set<String> = checkpoints.keys.toSet()

    /**
     * True when the current state differs from the named checkpoint.
     */
    public fun differsFromCheckpoint(name: String): Boolean {
        val (snapshot, _) = checkpoints[name] ?: return true
        return !DeepCanonical.canonicallyEqual(current, snapshot)
    }

    /**
     * Compacts adjacent entries with the same label into one.
     */
    public fun compactSameLabels(): Int {
        var merged = 0
        var i = 0
        while (i < undoStack.size - 1) {
            val first = undoStack[i]
            val second = undoStack[i + 1]
            if (first.label == second.label) {
                undoStack[i] =
                    DeepJournalEntry(
                        sequence = first.sequence,
                        label = first.label,
                        patch = DeepPatcher.compact(DeepPatch(first.patch.ops + second.patch.ops)),
                        inverse = DeepPatch(second.inverse.ops + first.inverse.ops),
                        timestampMillis = second.timestampMillis,
                        groupId = first.groupId,
                        fingerprintAfter = second.fingerprintAfter,
                    )
                undoStack.removeAt(i + 1)
                merged++
            } else {
                i++
            }
        }
        return merged
    }

    /**
     * Drops redo history without touching the current state.
     */
    public fun clearRedo() {
        redoStack.clear()
    }

    /**
     * Total patch operations retained across both stacks.
     */
    public fun retainedOps(): Int =
        undoStack.sumOf { it.patch.ops.size + it.inverse.ops.size } +
            redoStack.sumOf { it.patch.ops.size + it.inverse.ops.size }

    /**
     * Serializes the journal labels and fingerprints for diagnostics.
     */
    public fun describe(): String {
        val lines = mutableListOf<String>()
        lines.add(
            "journal: " + undoStack.size + " undo, " + redoStack.size + " redo, " +
                retainedOps() + " ops retained",
        )
        for (entry in undoStack) {
            lines.add("  #" + entry.sequence + " " + entry.label + " [" + entry.fingerprintAfter + "]")
        }
        for (entry in redoStack.reversed()) {
            lines.add("  redo #" + entry.sequence + " " + entry.label)
        }
        return lines.joinToString("\n")
    }

    private fun trimToCapacity() {
        while (undoStack.size > capacity) {
            undoStack.removeAt(0)
        }
    }
}

/**
 * Branching history: named branches forked from journal states.
 */
public class DeepBranchingHistory(
    initial: MtDocument,
) {
    private val branches = mutableMapOf<String, DeepJournal>()
    private var activeName: String = "main"

    init {
        branches["main"] = DeepJournal(initial)
    }

    /**
     * Name of the active branch.
     */
    public val activeBranch: String get() = activeName

    /**
     * Journal of the active branch.
     */
    public val journal: DeepJournal get() = branches.getValue(activeName)

    /**
     * Current document on the active branch.
     */
    public val document: MtDocument get() = journal.document

    /**
     * All branch names.
     */
    public fun branchNames(): Set<String> = branches.keys.toSet()

    /**
     * Forks the active branch state into a new branch and switches to it.
     */
    public fun fork(name: String): Boolean {
        if (name in branches) return false
        branches[name] = DeepJournal(journal.document)
        activeName = name
        return true
    }

    /**
     * Switches to an existing branch.
     */
    public fun switch(name: String): Boolean {
        if (name !in branches) return false
        activeName = name
        return true
    }

    /**
     * Deletes a non-active branch.
     */
    public fun deleteBranch(name: String): Boolean {
        if (name == activeName) return false
        return branches.remove(name) != null
    }

    /**
     * Diff between the active branch and another branch.
     */
    public fun diffAgainst(name: String): DeepDocumentDiff? {
        val other = branches[name] ?: return null
        return DeepDiffer.diff(other.document, journal.document)
    }

    /**
     * Merges another branch into the active one using base as ancestor.
     */
    public fun mergeBranch(
        name: String,
        base: MtDocument,
        strategy: DeepMergeStrategy = DeepMergeStrategy.REPORT_ONLY,
    ): DeepMergeOutcome? {
        val other = branches[name] ?: return null
        val outcome = DeepMerger.merged(base, journal.document, other.document, strategy)
        journal.transact("Merge " + name) { outcome.document }
        return outcome
    }
}

/**
 * Coalesces rapid-fire edits of the same property into one transaction.
 */
public class DeepEditCoalescer(
    private val journal: DeepJournal,
    private val windowMillis: Long = 800,
    private val clock: () -> Long = { 0L },
) {
    private var pendingLabel: String? = null
    private var pendingOps = mutableListOf<DeepPatchOp>()
    private var lastEditMillis: Long = Long.MIN_VALUE

    /**
     * Queues a property edit, flushing first when the window expired.
     */
    public fun editProp(
        label: String,
        nodeId: MtId,
        name: String,
        value: MtValue,
    ) {
        val now = clock()
        if (pendingLabel != null && (pendingLabel != label || now - lastEditMillis > windowMillis)) {
            flush()
        }
        pendingLabel = label
        pendingOps.removeAll { it is DeepPatchOp.SetProp && it.nodeId == nodeId && it.name == name }
        pendingOps.add(DeepPatchOp.SetProp(nodeId, name, value))
        lastEditMillis = now
    }

    /**
     * True when edits are waiting to be committed.
     */
    public val hasPending: Boolean get() = pendingOps.isNotEmpty()

    /**
     * Commits pending edits as a single journal transaction.
     */
    public fun flush(): Boolean {
        val label = pendingLabel ?: return false
        if (pendingOps.isEmpty()) return false
        journal.execute(label, DeepPatch(pendingOps.toList()))
        pendingOps = mutableListOf()
        pendingLabel = null
        return true
    }

    /**
     * Discards pending edits.
     */
    public fun discard() {
        pendingOps = mutableListOf()
        pendingLabel = null
    }
}
