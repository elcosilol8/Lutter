package dev.rotalex.lutter.model.multitarget

/**
 * One entry in an undo history.
 */
public data class MtHistoryEntry<T>(
    val label: String,
    val state: T,
    val coalesceKey: String? = null,
)

/**
 * Bounded undo and redo stack with transactions and coalescing.
 */
public class MtHistory<T>(
    initial: T,
    private val capacity: Int = 100,
) {
    private val undoStack = ArrayDeque<MtHistoryEntry<T>>()
    private val redoStack = ArrayDeque<MtHistoryEntry<T>>()
    private var transactionDepth: Int = 0
    private var transactionLabel: String? = null
    private var transactionStart: T? = null

    /**
     * Current state.
     */
    public var current: T = initial
        private set

    /**
     * Label of the most recent change.
     */
    public var lastLabel: String = "initial"
        private set

    /**
     * Records a new state. Consecutive pushes with the same coalesce
     * key collapse into one undo step, for typing and dragging.
     */
    public fun push(
        state: T,
        label: String,
        coalesceKey: String? = null,
    ) {
        if (state == current) return
        if (transactionDepth > 0) {
            current = state
            lastLabel = label
            return
        }
        val top = undoStack.lastOrNull()
        val coalesce =
            coalesceKey != null &&
                top != null &&
                top.coalesceKey == coalesceKey &&
                redoStack.isEmpty()
        if (!coalesce) {
            undoStack.addLast(MtHistoryEntry(lastLabel, current, coalesceKey))
            while (undoStack.size > capacity) undoStack.removeFirst()
        }
        redoStack.clear()
        current = state
        lastLabel = label
    }

    /**
     * True when undo is possible.
     */
    public fun canUndo(): Boolean = undoStack.isNotEmpty()

    /**
     * True when redo is possible.
     */
    public fun canRedo(): Boolean = redoStack.isNotEmpty()

    /**
     * Steps back, returning the restored state or null.
     */
    public fun undo(): T? {
        if (undoStack.isEmpty()) return null
        val entry = undoStack.removeLast()
        redoStack.addLast(MtHistoryEntry(lastLabel, current))
        current = entry.state
        lastLabel = entry.label
        return current
    }

    /**
     * Steps forward, returning the restored state or null.
     */
    public fun redo(): T? {
        if (redoStack.isEmpty()) return null
        val entry = redoStack.removeLast()
        undoStack.addLast(MtHistoryEntry(lastLabel, current))
        current = entry.state
        lastLabel = entry.label
        return current
    }

    /**
     * Begins a transaction; pushes inside become one undo step.
     */
    public fun beginTransaction(label: String) {
        if (transactionDepth == 0) {
            transactionLabel = label
            transactionStart = current
        }
        transactionDepth++
    }

    /**
     * Commits the outermost transaction as a single undo step.
     */
    public fun commitTransaction() {
        if (transactionDepth == 0) return
        transactionDepth--
        if (transactionDepth > 0) return
        val start = transactionStart
        val label = transactionLabel ?: "transaction"
        transactionStart = null
        transactionLabel = null
        if (start != null && start != current) {
            undoStack.addLast(MtHistoryEntry(lastLabel, start))
            while (undoStack.size > capacity) undoStack.removeFirst()
            redoStack.clear()
            lastLabel = label
        }
    }

    /**
     * Rolls back to the state at transaction start.
     */
    public fun rollbackTransaction() {
        if (transactionDepth == 0) return
        transactionDepth = 0
        transactionStart?.let { current = it }
        transactionStart = null
        transactionLabel = null
    }

    /**
     * Runs a block inside a transaction, rolling back on failure.
     */
    public fun <R> transaction(
        label: String,
        block: () -> R,
    ): R {
        beginTransaction(label)
        return try {
            val result = block()
            commitTransaction()
            result
        } catch (failure: Throwable) {
            rollbackTransaction()
            throw failure
        }
    }

    /**
     * Labels of undoable steps, most recent last.
     */
    public fun undoLabels(): List<String> = undoStack.map { it.label }

    /**
     * Number of undoable steps.
     */
    public fun undoDepth(): Int = undoStack.size

    /**
     * Number of redoable steps.
     */
    public fun redoDepth(): Int = redoStack.size

    /**
     * Clears history, keeping the current state.
     */
    public fun clear() {
        undoStack.clear()
        redoStack.clear()
    }

    /**
     * Resets to a fresh initial state.
     */
    public fun reset(
        state: T,
        label: String = "initial",
    ) {
        clear()
        current = state
        lastLabel = label
        transactionDepth = 0
        transactionStart = null
        transactionLabel = null
    }
}

/**
 * Editing command with a human label, applied to a document.
 */
public sealed interface MtCommand {
    public val label: String

    /**
     * Applies the command, returning the new document.
     */
    public fun apply(document: MtDocument): MtDocument

    /**
     * Sets a property on a node.
     */
    public data class SetProp(
        val nodeId: MtId,
        val name: String,
        val value: MtValue?,
    ) : MtCommand {
        override val label: String get() = "Set " + name

        override fun apply(document: MtDocument): MtDocument =
            MtDocumentOps.updateNode(document, nodeId) { node ->
                if (value == null) node.withoutProp(name) else node.withProp(name, value)
            }
    }

    /**
     * Inserts a node under a parent inside one screen.
     */
    public data class InsertNode(
        val screenId: MtId,
        val parentId: MtId,
        val node: MtNode,
        val index: Int = Int.MAX_VALUE,
    ) : MtCommand {
        override val label: String get() = "Insert " + node.kind

        override fun apply(document: MtDocument): MtDocument =
            MtDocumentOps.mapScreenRoot(document, screenId) { root ->
                MtTree.insert(root, parentId, node, index)
            }
    }

    /**
     * Removes a node.
     */
    public data class RemoveNode(
        val nodeId: MtId,
    ) : MtCommand {
        override val label: String get() = "Remove node"

        override fun apply(document: MtDocument): MtDocument = MtDocumentOps.removeNode(document, nodeId)
    }

    /**
     * Moves a node inside one screen.
     */
    public data class MoveNode(
        val screenId: MtId,
        val nodeId: MtId,
        val newParentId: MtId,
        val index: Int = Int.MAX_VALUE,
    ) : MtCommand {
        override val label: String get() = "Move node"

        override fun apply(document: MtDocument): MtDocument =
            MtDocumentOps.mapScreenRoot(document, screenId) { root ->
                MtTree.move(root, nodeId, newParentId, index)
            }
    }

    /**
     * Renames a screen.
     */
    public data class RenameScreen(
        val screenId: MtId,
        val name: String,
    ) : MtCommand {
        override val label: String get() = "Rename screen"

        override fun apply(document: MtDocument): MtDocument = MtDocumentOps.renameScreen(document, screenId, name)
    }

    /**
     * Adds a screen.
     */
    public data class AddScreen(
        val screen: MtScreen,
    ) : MtCommand {
        override val label: String get() = "Add screen " + screen.name

        override fun apply(document: MtDocument): MtDocument = MtDocumentOps.upsertScreen(document, screen)
    }

    /**
     * Removes a screen.
     */
    public data class RemoveScreen(
        val screenId: MtId,
    ) : MtCommand {
        override val label: String get() = "Remove screen"

        override fun apply(document: MtDocument): MtDocument = MtDocumentOps.removeScreen(document, screenId)
    }

    /**
     * Sets a theme token.
     */
    public data class SetToken(
        val name: String,
        val value: MtValue?,
    ) : MtCommand {
        override val label: String get() = "Set token " + name

        override fun apply(document: MtDocument): MtDocument =
            document.copy(
                theme =
                    if (value == null) {
                        document.theme.withoutToken(name)
                    } else {
                        document.theme.withToken(name, value)
                    },
            )
    }

    /**
     * Sequence of commands applied as one step.
     */
    public data class Batch(
        val commands: List<MtCommand>,
        override val label: String,
    ) : MtCommand {
        override fun apply(document: MtDocument): MtDocument =
            commands.fold(document) { current, command -> command.apply(current) }
    }
}

/**
 * Document editor combining commands with undo history.
 */
public class MtDocumentEditor(
    initial: MtDocument,
    capacity: Int = 100,
) {
    private val history = MtHistory(initial, capacity)

    /**
     * Current document.
     */
    public val document: MtDocument get() = history.current

    /**
     * Executes a command and records it for undo.
     */
    public fun execute(
        command: MtCommand,
        coalesceKey: String? = null,
    ): MtDocument {
        val next = command.apply(history.current)
        history.push(next, command.label, coalesceKey)
        return history.current
    }

    /**
     * Undoes the last command.
     */
    public fun undo(): MtDocument? = history.undo()

    /**
     * Redoes the last undone command.
     */
    public fun redo(): MtDocument? = history.redo()

    public fun canUndo(): Boolean = history.canUndo()

    public fun canRedo(): Boolean = history.canRedo()

    public fun undoLabels(): List<String> = history.undoLabels()

    /**
     * Runs several commands as one undoable transaction.
     */
    public fun transaction(
        label: String,
        block: MtDocumentEditor.() -> Unit,
    ) {
        history.transaction(label) { block() }
    }
}
