package dev.rotalex.lutter.editor.redesign

/**
 * Command catalogue behind the command palette and overflow menus.
 *
 * Overflow is not a junk drawer: every overflow item is a command here,
 * with one label used everywhere it appears. Shortcuts are declared once
 * so menus, tooltips and the palette cannot disagree.
 *
 * One editor command.
 */
public data class RdCommand(
    val label: String,
    val group: String,
    val shortcut: String,
) {
    /** Whether this command has a keyboard shortcut. */
    public fun hasShortcut(): Boolean = shortcut.isNotBlank()

    /** Whether this command is destructive and belongs in overflow only. */
    public fun destructive(): Boolean = RdActionPolicy.looksDestructive(label)
}

/** The command catalogue. */
public object RdCommands {
    /** All commands, grouped by section. */
    public val all: List<RdCommand> =
        listOf(
            RdCommand(
                label = "New page",
                group = "Pages",
                shortcut = "Ctrl+N",
            ),
            RdCommand(
                label = "Duplicate page",
                group = "Pages",
                shortcut = "Ctrl+Shift+D",
            ),
            RdCommand(
                label = "Delete page",
                group = "Pages",
                shortcut = "",
            ),
            RdCommand(
                label = "Go to page",
                group = "Pages",
                shortcut = "Ctrl+P",
            ),
            RdCommand(
                label = "Rename page",
                group = "Pages",
                shortcut = "F2",
            ),
            RdCommand(
                label = "Page settings",
                group = "Pages",
                shortcut = "",
            ),
            RdCommand(
                label = "Add layer",
                group = "Layers",
                shortcut = "Ctrl+Shift+N",
            ),
            RdCommand(
                label = "Duplicate layer",
                group = "Layers",
                shortcut = "Ctrl+D",
            ),
            RdCommand(
                label = "Delete layer",
                group = "Layers",
                shortcut = "Delete",
            ),
            RdCommand(
                label = "Rename layer",
                group = "Layers",
                shortcut = "F2",
            ),
            RdCommand(
                label = "Expand all",
                group = "Layers",
                shortcut = "",
            ),
            RdCommand(
                label = "Collapse all",
                group = "Layers",
                shortcut = "",
            ),
            RdCommand(
                label = "Toggle visibility",
                group = "Layers",
                shortcut = "Ctrl+H",
            ),
            RdCommand(
                label = "Toggle lock",
                group = "Layers",
                shortcut = "Ctrl+L",
            ),
            RdCommand(
                label = "Group layers",
                group = "Layers",
                shortcut = "Ctrl+G",
            ),
            RdCommand(
                label = "Ungroup layers",
                group = "Layers",
                shortcut = "Ctrl+Shift+G",
            ),
            RdCommand(
                label = "Bring forward",
                group = "Layers",
                shortcut = "Ctrl+]",
            ),
            RdCommand(
                label = "Send backward",
                group = "Layers",
                shortcut = "Ctrl+[",
            ),
            RdCommand(
                label = "Insert component",
                group = "Components",
                shortcut = "Ctrl+I",
            ),
            RdCommand(
                label = "Search components",
                group = "Components",
                shortcut = "Ctrl+Shift+I",
            ),
            RdCommand(
                label = "Create component",
                group = "Components",
                shortcut = "Ctrl+Alt+K",
            ),
            RdCommand(
                label = "Import component",
                group = "Components",
                shortcut = "",
            ),
            RdCommand(
                label = "Apply to selection",
                group = "Canvas",
                shortcut = "Enter",
            ),
            RdCommand(
                label = "Copy as code",
                group = "Canvas",
                shortcut = "Ctrl+Shift+C",
            ),
            RdCommand(
                label = "Zoom in",
                group = "Canvas",
                shortcut = "Ctrl++",
            ),
            RdCommand(
                label = "Zoom out",
                group = "Canvas",
                shortcut = "Ctrl+-",
            ),
            RdCommand(
                label = "Zoom to fit",
                group = "Canvas",
                shortcut = "Ctrl+0",
            ),
            RdCommand(
                label = "Zoom to selection",
                group = "Canvas",
                shortcut = "Ctrl+2",
            ),
            RdCommand(
                label = "Toggle rulers",
                group = "Canvas",
                shortcut = "Ctrl+R",
            ),
            RdCommand(
                label = "Toggle grid",
                group = "Canvas",
                shortcut = "Ctrl+'",
            ),
            RdCommand(
                label = "Select tool",
                group = "Canvas",
                shortcut = "V",
            ),
            RdCommand(
                label = "Frame tool",
                group = "Canvas",
                shortcut = "F",
            ),
            RdCommand(
                label = "Text tool",
                group = "Canvas",
                shortcut = "T",
            ),
            RdCommand(
                label = "Shape tool",
                group = "Canvas",
                shortcut = "R",
            ),
            RdCommand(
                label = "Hand tool",
                group = "Canvas",
                shortcut = "H",
            ),
            RdCommand(
                label = "Copy code",
                group = "Code",
                shortcut = "",
            ),
            RdCommand(
                label = "Download file",
                group = "Code",
                shortcut = "",
            ),
            RdCommand(
                label = "Format code",
                group = "Code",
                shortcut = "Shift+Alt+F",
            ),
            RdCommand(
                label = "Regenerate code",
                group = "Code",
                shortcut = "",
            ),
            RdCommand(
                label = "Open in editor",
                group = "Code",
                shortcut = "",
            ),
            RdCommand(
                label = "Apply theme",
                group = "Theme",
                shortcut = "Enter",
            ),
            RdCommand(
                label = "Import tokens",
                group = "Theme",
                shortcut = "",
            ),
            RdCommand(
                label = "Export tokens",
                group = "Theme",
                shortcut = "",
            ),
            RdCommand(
                label = "Reset theme",
                group = "Theme",
                shortcut = "",
            ),
            RdCommand(
                label = "Toggle dark theme",
                group = "Theme",
                shortcut = "Ctrl+Shift+T",
            ),
            RdCommand(
                label = "Export project",
                group = "Export",
                shortcut = "Ctrl+E",
            ),
            RdCommand(
                label = "Export settings",
                group = "Export",
                shortcut = "",
            ),
            RdCommand(
                label = "View loss report",
                group = "Export",
                shortcut = "",
            ),
            RdCommand(
                label = "Restore version",
                group = "History",
                shortcut = "Enter",
            ),
            RdCommand(
                label = "Name version",
                group = "History",
                shortcut = "",
            ),
            RdCommand(
                label = "Compare versions",
                group = "History",
                shortcut = "",
            ),
            RdCommand(
                label = "Undo",
                group = "Edit",
                shortcut = "Ctrl+Z",
            ),
            RdCommand(
                label = "Redo",
                group = "Edit",
                shortcut = "Ctrl+Shift+Z",
            ),
            RdCommand(
                label = "Cut",
                group = "Edit",
                shortcut = "Ctrl+X",
            ),
            RdCommand(
                label = "Copy",
                group = "Edit",
                shortcut = "Ctrl+C",
            ),
            RdCommand(
                label = "Paste",
                group = "Edit",
                shortcut = "Ctrl+V",
            ),
            RdCommand(
                label = "Select all",
                group = "Edit",
                shortcut = "Ctrl+A",
            ),
            RdCommand(
                label = "Find",
                group = "Edit",
                shortcut = "Ctrl+F",
            ),
            RdCommand(
                label = "Command palette",
                group = "Edit",
                shortcut = "Ctrl+K",
            ),
            RdCommand(
                label = "Save project",
                group = "Project",
                shortcut = "Ctrl+S",
            ),
            RdCommand(
                label = "Open project",
                group = "Project",
                shortcut = "Ctrl+O",
            ),
            RdCommand(
                label = "Close project",
                group = "Project",
                shortcut = "Ctrl+W",
            ),
            RdCommand(
                label = "Project settings",
                group = "Project",
                shortcut = "",
            ),
            RdCommand(
                label = "Share project",
                group = "Project",
                shortcut = "",
            ),
            RdCommand(
                label = "Show inspector",
                group = "View",
                shortcut = "Ctrl+Alt+1",
            ),
            RdCommand(
                label = "Show layers",
                group = "View",
                shortcut = "Ctrl+Alt+2",
            ),
            RdCommand(
                label = "Show components",
                group = "View",
                shortcut = "Ctrl+Alt+3",
            ),
            RdCommand(
                label = "Show pages",
                group = "View",
                shortcut = "Ctrl+Alt+4",
            ),
            RdCommand(
                label = "Show code",
                group = "View",
                shortcut = "Ctrl+Alt+5",
            ),
            RdCommand(
                label = "Show theme",
                group = "View",
                shortcut = "Ctrl+Alt+6",
            ),
            RdCommand(
                label = "Show export",
                group = "View",
                shortcut = "Ctrl+Alt+7",
            ),
            RdCommand(
                label = "Show history",
                group = "View",
                shortcut = "Ctrl+Alt+8",
            ),
        )

    /** Commands in one group. */
    public fun group(name: String): List<RdCommand> = all.filter { it.group == name }

    /** Command by exact label, or null. */
    public fun byLabel(label: String): RdCommand? = all.firstOrNull { it.label == label }

    /** Palette search: prefix beats substring, group breaks ties. */
    public fun search(query: String): List<RdCommand> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all
            .map { command ->
                val label = command.label.lowercase()
                val score =
                    when {
                        label.startsWith(q) -> 80
                        label.contains(q) -> 50
                        command.group.lowercase().contains(q) -> 20
                        else -> 0
                    }
                command to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<RdCommand, Int>> { it.second }.thenBy { it.first.label })
            .map { it.first }
    }

    /**
     * Duplicate global shortcuts, which would make one command
     * unreachable. Enter (the surface primary) and F2 (rename in
     * context) are contextual by design and excluded.
     */
    public fun duplicateShortcuts(): List<String> =
        all
            .filter { it.hasShortcut() && it.shortcut !in setOf("Enter", "F2") }
            .groupingBy { it.shortcut }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()

    /** Duplicate labels across groups. */
    public fun duplicateLabels(): List<String> =
        all
            .groupingBy { it.label }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
}
