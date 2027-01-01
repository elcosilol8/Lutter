package dev.rotalex.lutter.editing.multitarget.deepening

/**
 * One editor command declaration: identity, presentation and the context
 * it needs to be enabled.
 */
public data class EdCommandSpec(
    val id: String,
    val label: String,
    val category: String,
    val shortcut: String,
    val needsSelection: Boolean,
    val minSelection: Int,
    val needsClipboard: Boolean,
    val description: String,
)

/**
 * Editor context commands are evaluated against.
 */
public data class EdCommandContext(
    val selectionSize: Int = 0,
    val clipboardEmpty: Boolean = true,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val focusIsContainer: Boolean = false,
    val focusIsInstance: Boolean = false,
)

/**
 * Catalog of editor commands with enablement rules.
 */
public object EdCommands {
    /**
     * Every command, in catalog order.
     */
    public val all: List<EdCommandSpec> =
        listOf(
            EdCommandSpec(
                id = "undo",
                label = "Undo",
                category = "History",
                shortcut = "Ctrl+Z",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Undo the last change",
            ),
            EdCommandSpec(
                id = "redo",
                label = "Redo",
                category = "History",
                shortcut = "Ctrl+Shift+Z",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Redo the undone change",
            ),
            EdCommandSpec(
                id = "cut",
                label = "Cut",
                category = "Clipboard",
                shortcut = "Ctrl+X",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Cut the selection",
            ),
            EdCommandSpec(
                id = "copy",
                label = "Copy",
                category = "Clipboard",
                shortcut = "Ctrl+C",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Copy the selection",
            ),
            EdCommandSpec(
                id = "paste",
                label = "Paste",
                category = "Clipboard",
                shortcut = "Ctrl+V",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = true,
                description = "Paste clipboard content",
            ),
            EdCommandSpec(
                id = "duplicate",
                label = "Duplicate",
                category = "Clipboard",
                shortcut = "Ctrl+D",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Duplicate the selection",
            ),
            EdCommandSpec(
                id = "delete",
                label = "Delete",
                category = "Edit",
                shortcut = "Delete",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Delete the selection",
            ),
            EdCommandSpec(
                id = "select-all",
                label = "Select all",
                category = "Selection",
                shortcut = "Ctrl+A",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Select every node",
            ),
            EdCommandSpec(
                id = "select-none",
                label = "Select none",
                category = "Selection",
                shortcut = "Escape",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Clear the selection",
            ),
            EdCommandSpec(
                id = "select-siblings",
                label = "Select siblings",
                category = "Selection",
                shortcut = "Ctrl+Shift+A",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Select siblings of the focus",
            ),
            EdCommandSpec(
                id = "expand-selection",
                label = "Expand selection",
                category = "Selection",
                shortcut = "Shift+Enter",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Select parents of the selection",
            ),
            EdCommandSpec(
                id = "group",
                label = "Group",
                category = "Structure",
                shortcut = "Ctrl+G",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Group the selection",
            ),
            EdCommandSpec(
                id = "ungroup",
                label = "Ungroup",
                category = "Structure",
                shortcut = "Ctrl+Shift+G",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Ungroup the container",
            ),
            EdCommandSpec(
                id = "wrap-column",
                label = "Wrap in column",
                category = "Structure",
                shortcut = "",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Wrap selection in a column",
            ),
            EdCommandSpec(
                id = "wrap-row",
                label = "Wrap in row",
                category = "Structure",
                shortcut = "",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Wrap selection in a row",
            ),
            EdCommandSpec(
                id = "wrap-box",
                label = "Wrap in box",
                category = "Structure",
                shortcut = "",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Wrap selection in a box",
            ),
            EdCommandSpec(
                id = "promote",
                label = "Promote",
                category = "Structure",
                shortcut = "Ctrl+[",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Move node out of its parent",
            ),
            EdCommandSpec(
                id = "demote",
                label = "Demote",
                category = "Structure",
                shortcut = "Ctrl+]",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Move node into previous sibling",
            ),
            EdCommandSpec(
                id = "bring-forward",
                label = "Bring forward",
                category = "Arrange",
                shortcut = "Ctrl+Up",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Raise in stacking order",
            ),
            EdCommandSpec(
                id = "send-backward",
                label = "Send backward",
                category = "Arrange",
                shortcut = "Ctrl+Down",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Lower in stacking order",
            ),
            EdCommandSpec(
                id = "bring-to-front",
                label = "Bring to front",
                category = "Arrange",
                shortcut = "Ctrl+Shift+Up",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Raise to the top",
            ),
            EdCommandSpec(
                id = "send-to-back",
                label = "Send to back",
                category = "Arrange",
                shortcut = "Ctrl+Shift+Down",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Lower to the bottom",
            ),
            EdCommandSpec(
                id = "align-left",
                label = "Align left",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Align left edges",
            ),
            EdCommandSpec(
                id = "align-center-h",
                label = "Align center horizontally",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Align horizontal centers",
            ),
            EdCommandSpec(
                id = "align-right",
                label = "Align right",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Align right edges",
            ),
            EdCommandSpec(
                id = "align-top",
                label = "Align top",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Align top edges",
            ),
            EdCommandSpec(
                id = "align-center-v",
                label = "Align center vertically",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Align vertical centers",
            ),
            EdCommandSpec(
                id = "align-bottom",
                label = "Align bottom",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Align bottom edges",
            ),
            EdCommandSpec(
                id = "distribute-h",
                label = "Distribute horizontally",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 3,
                needsClipboard = false,
                description = "Equal horizontal gaps",
            ),
            EdCommandSpec(
                id = "distribute-v",
                label = "Distribute vertically",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 3,
                needsClipboard = false,
                description = "Equal vertical gaps",
            ),
            EdCommandSpec(
                id = "equalize-width",
                label = "Equalize widths",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Same width for all",
            ),
            EdCommandSpec(
                id = "equalize-height",
                label = "Equalize heights",
                category = "Align",
                shortcut = "",
                needsSelection = true,
                minSelection = 2,
                needsClipboard = false,
                description = "Same height for all",
            ),
            EdCommandSpec(
                id = "zoom-in",
                label = "Zoom in",
                category = "View",
                shortcut = "Ctrl+=",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Zoom the canvas in",
            ),
            EdCommandSpec(
                id = "zoom-out",
                label = "Zoom out",
                category = "View",
                shortcut = "Ctrl+-",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Zoom the canvas out",
            ),
            EdCommandSpec(
                id = "zoom-fit",
                label = "Zoom to fit",
                category = "View",
                shortcut = "Shift+1",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Fit content in the viewport",
            ),
            EdCommandSpec(
                id = "zoom-selection",
                label = "Zoom to selection",
                category = "View",
                shortcut = "Shift+2",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Fit the selection in the viewport",
            ),
            EdCommandSpec(
                id = "toggle-grid",
                label = "Toggle grid",
                category = "View",
                shortcut = "Ctrl+'",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Show or hide the grid",
            ),
            EdCommandSpec(
                id = "toggle-rulers",
                label = "Toggle rulers",
                category = "View",
                shortcut = "Shift+R",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Show or hide rulers",
            ),
            EdCommandSpec(
                id = "find",
                label = "Find",
                category = "Search",
                shortcut = "Ctrl+F",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Find nodes by text",
            ),
            EdCommandSpec(
                id = "replace",
                label = "Replace",
                category = "Search",
                shortcut = "Ctrl+H",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Replace text everywhere",
            ),
            EdCommandSpec(
                id = "rename",
                label = "Rename",
                category = "Edit",
                shortcut = "F2",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Rename the selected node",
            ),
            EdCommandSpec(
                id = "extract-component",
                label = "Extract component",
                category = "Structure",
                shortcut = "Ctrl+Shift+C",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Turn selection into a component",
            ),
            EdCommandSpec(
                id = "inline-component",
                label = "Inline component",
                category = "Structure",
                shortcut = "",
                needsSelection = true,
                minSelection = 1,
                needsClipboard = false,
                description = "Replace instance with its tree",
            ),
            EdCommandSpec(
                id = "checkpoint",
                label = "Checkpoint",
                category = "History",
                shortcut = "Ctrl+Shift+S",
                needsSelection = false,
                minSelection = 0,
                needsClipboard = false,
                description = "Mark a history checkpoint",
            ),
        )

    /**
     * Command by identifier, or null.
     */
    public fun command(id: String): EdCommandSpec? = all.firstOrNull { it.id == id }

    /**
     * Commands of one category.
     */
    public fun ofCategory(category: String): List<EdCommandSpec> = all.filter { it.category == category }

    /**
     * Distinct categories in first-use order.
     */
    public fun categories(): List<String> = all.map { it.category }.distinct()

    /**
     * Command bound to a shortcut string, normalized for case and spacing.
     */
    public fun byShortcut(shortcut: String): EdCommandSpec? {
        val normalized = normalizeShortcut(shortcut)
        return all.firstOrNull { normalizeShortcut(it.shortcut) == normalized }
    }

    /**
     * Canonical shortcut form: modifiers sorted, key uppercased.
     */
    public fun normalizeShortcut(shortcut: String): String {
        if (shortcut.isBlank()) return ""
        val parts = shortcut.split("+").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        val key = parts.last().uppercase()
        val modifiers =
            parts
                .dropLast(1)
                .map { part ->
                    when (part.lowercase()) {
                        "ctrl", "control", "cmd", "command", "meta" -> "Ctrl"
                        "shift" -> "Shift"
                        "alt", "option" -> "Alt"
                        else -> part.replaceFirstChar { it.uppercase() }
                    }
                }.sorted()
        return (modifiers + key).joinToString("+")
    }

    /**
     * Shortcut conflicts: normalized shortcuts bound to several commands.
     */
    public fun shortcutConflicts(): Map<String, List<String>> =
        all
            .filter { it.shortcut.isNotEmpty() }
            .groupBy { normalizeShortcut(it.shortcut) }
            .filter { it.value.size > 1 }
            .mapValues { entry -> entry.value.map { it.id } }

    /**
     * True when [command] is enabled in [context].
     */
    public fun isEnabled(
        command: EdCommandSpec,
        context: EdCommandContext,
    ): Boolean {
        if (command.needsSelection && context.selectionSize == 0) return false
        if (context.selectionSize < command.minSelection) return false
        if (command.needsClipboard && context.clipboardEmpty) return false
        return when (command.id) {
            "undo" -> context.canUndo
            "redo" -> context.canRedo
            "ungroup" -> context.focusIsContainer
            "inline-component" -> context.focusIsInstance
            else -> true
        }
    }

    /**
     * Enabled commands in a context, catalog order.
     */
    public fun enabledIn(context: EdCommandContext): List<EdCommandSpec> = all.filter { isEnabled(it, context) }

    /**
     * Commands matching a palette query over label, category and shortcut.
     */
    public fun search(query: String): List<EdCommandSpec> {
        val tokens = query.lowercase().split(" ").filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return all
        return all.filter { command ->
            val haystack =
                (
                    command.label + " " + command.category + " " +
                        command.shortcut + " " + command.description
                ).lowercase()
            tokens.all { it in haystack }
        }
    }
}

/**
 * Command palette ranking: enabled first, then recent use, then label.
 */
public class EdCommandPalette {
    private val recentIds = mutableListOf<String>()

    /**
     * Records a command execution for recency ranking.
     */
    public fun record(commandId: String) {
        recentIds.remove(commandId)
        recentIds.add(0, commandId)
        while (recentIds.size > 20) {
            recentIds.removeAt(recentIds.size - 1)
        }
    }

    /**
     * Ranked commands for [query] in [context].
     */
    public fun rank(
        query: String,
        context: EdCommandContext,
    ): List<EdCommandSpec> {
        val matches = EdCommands.search(query)
        return matches.sortedWith(
            compareByDescending<EdCommandSpec> { EdCommands.isEnabled(it, context) }
                .thenBy {
                    val index = recentIds.indexOf(it.id)
                    if (index < 0) Int.MAX_VALUE else index
                }.thenBy { it.label },
        )
    }

    /**
     * Recently executed command identifiers, newest first.
     */
    public fun recent(): List<String> = recentIds.toList()
}
