package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/** Menu group of a contextual action, in display order. */
public enum class MtActionGroup(
    public val label: String,
) {
    EDIT("Edit"),
    SELECT("Select"),
    STRUCTURE("Structure"),
    ORDER("Order"),
    ALIGN("Align"),
    SIZE("Size"),
    STATE("State"),
    LAYOUT("Layout"),
    TEXT("Text"),
    TARGET("Target"),
    CANVAS("Canvas"),
}

/** Selection requirement for an action to be enabled. */
public enum class MtActionRequirement {
    /** Always available. */
    NONE,

    /** Exactly one node selected. */
    SINGLE,

    /** At least two nodes selected. */
    MULTI,

    /** At least one node selected. */
    ANY,

    /** Canvas context, no selection needed. */
    CANVAS,

    /** Single selected node is a container kind. */
    CONTAINER,

    /** Single selected node carries text. */
    TEXT,

    /** Single selected node is a component instance. */
    COMPONENT,

    /** Needs an enabled target context. */
    TARGET,
}

/** One contextual menu or toolbar action definition. */
public data class MtEditorAction(
    val id: String,
    val label: String,
    val group: MtActionGroup,
    val shortcut: String,
    val requirement: MtActionRequirement,
    val destructive: Boolean = false,
    val toggles: Boolean = false,
) {
    /** Label with shortcut appended for menu rendering. */
    public fun menuLabel(): String = if (shortcut.isEmpty()) label else label + "  " + shortcut
}

/** Static catalog of contextual actions (pending idea 11). */
public object MtActionCatalog {
    /** All actions in catalog order. */
    public val all: List<MtEditorAction> =
        listOf(
            MtEditorAction("cut", "Cut", MtActionGroup.EDIT, "Ctrl+X", MtActionRequirement.ANY, false, false),
            MtEditorAction("copy", "Copy", MtActionGroup.EDIT, "Ctrl+C", MtActionRequirement.ANY, false, false),
            MtEditorAction("paste", "Paste", MtActionGroup.EDIT, "Ctrl+V", MtActionRequirement.NONE, false, false),
            MtEditorAction(
                "duplicate",
                "Duplicate",
                MtActionGroup.EDIT,
                "Ctrl+D",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction("delete", "Delete", MtActionGroup.EDIT, "Del", MtActionRequirement.ANY, true, false),
            MtEditorAction("rename", "Rename", MtActionGroup.EDIT, "F2", MtActionRequirement.SINGLE, false, false),
            MtEditorAction(
                "select-all",
                "Select all",
                MtActionGroup.SELECT,
                "Ctrl+A",
                MtActionRequirement.NONE,
                false,
                false,
            ),
            MtEditorAction(
                "select-parent",
                "Select parent",
                MtActionGroup.SELECT,
                "Esc",
                MtActionRequirement.SINGLE,
                false,
                false,
            ),
            MtEditorAction(
                "select-children",
                "Select children",
                MtActionGroup.SELECT,
                "",
                MtActionRequirement.SINGLE,
                false,
                false,
            ),
            MtEditorAction(
                "select-siblings",
                "Select siblings",
                MtActionGroup.SELECT,
                "",
                MtActionRequirement.SINGLE,
                false,
                false,
            ),
            MtEditorAction(
                "select-same-kind",
                "Select same kind",
                MtActionGroup.SELECT,
                "",
                MtActionRequirement.SINGLE,
                false,
                false,
            ),
            MtEditorAction(
                "invert-selection",
                "Invert selection",
                MtActionGroup.SELECT,
                "",
                MtActionRequirement.NONE,
                false,
                false,
            ),
            MtEditorAction(
                "group",
                "Group in Box",
                MtActionGroup.STRUCTURE,
                "Ctrl+G",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "ungroup",
                "Ungroup",
                MtActionGroup.STRUCTURE,
                "Ctrl+Shift+G",
                MtActionRequirement.SINGLE,
                false,
                false,
            ),
            MtEditorAction(
                "wrap-column",
                "Wrap in Column",
                MtActionGroup.STRUCTURE,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "wrap-row",
                "Wrap in Row",
                MtActionGroup.STRUCTURE,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "wrap-card",
                "Wrap in Card",
                MtActionGroup.STRUCTURE,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "extract-component",
                "Extract component",
                MtActionGroup.STRUCTURE,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "detach-component",
                "Detach component",
                MtActionGroup.STRUCTURE,
                "",
                MtActionRequirement.COMPONENT,
                false,
                false,
            ),
            MtEditorAction(
                "bring-forward",
                "Bring forward",
                MtActionGroup.ORDER,
                "Ctrl+]",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "send-backward",
                "Send backward",
                MtActionGroup.ORDER,
                "Ctrl+[",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "bring-to-front",
                "Bring to front",
                MtActionGroup.ORDER,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "send-to-back",
                "Send to back",
                MtActionGroup.ORDER,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "align-left",
                "Align left",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "align-center-h",
                "Align center horizontally",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "align-right",
                "Align right",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction("align-top", "Align top", MtActionGroup.ALIGN, "", MtActionRequirement.MULTI, false, false),
            MtEditorAction(
                "align-center-v",
                "Align center vertically",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "align-bottom",
                "Align bottom",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "distribute-h",
                "Distribute horizontally",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "distribute-v",
                "Distribute vertically",
                MtActionGroup.ALIGN,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "match-width",
                "Match width",
                MtActionGroup.SIZE,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction(
                "match-height",
                "Match height",
                MtActionGroup.SIZE,
                "",
                MtActionRequirement.MULTI,
                false,
                false,
            ),
            MtEditorAction("fill-width", "Fill width", MtActionGroup.SIZE, "", MtActionRequirement.ANY, false, false),
            MtEditorAction("fill-height", "Fill height", MtActionGroup.SIZE, "", MtActionRequirement.ANY, false, false),
            MtEditorAction("hug-content", "Hug content", MtActionGroup.SIZE, "", MtActionRequirement.ANY, false, false),
            MtEditorAction(
                "lock-aspect",
                "Lock aspect ratio",
                MtActionGroup.SIZE,
                "",
                MtActionRequirement.SINGLE,
                false,
                true,
            ),
            MtEditorAction(
                "toggle-visible",
                "Toggle visibility",
                MtActionGroup.STATE,
                "Ctrl+H",
                MtActionRequirement.ANY,
                false,
                true,
            ),
            MtEditorAction("toggle-lock", "Toggle lock", MtActionGroup.STATE, "", MtActionRequirement.ANY, false, true),
            MtEditorAction(
                "toggle-enabled",
                "Toggle enabled",
                MtActionGroup.STATE,
                "",
                MtActionRequirement.ANY,
                false,
                true,
            ),
            MtEditorAction(
                "add-guide-h",
                "Add horizontal guide",
                MtActionGroup.CANVAS,
                "",
                MtActionRequirement.CANVAS,
                false,
                false,
            ),
            MtEditorAction(
                "add-guide-v",
                "Add vertical guide",
                MtActionGroup.CANVAS,
                "",
                MtActionRequirement.CANVAS,
                false,
                false,
            ),
            MtEditorAction(
                "clear-guides",
                "Clear guides",
                MtActionGroup.CANVAS,
                "",
                MtActionRequirement.CANVAS,
                false,
                false,
            ),
            MtEditorAction(
                "zoom-fit",
                "Zoom to fit",
                MtActionGroup.CANVAS,
                "Ctrl+0",
                MtActionRequirement.CANVAS,
                false,
                false,
            ),
            MtEditorAction(
                "zoom-selection",
                "Zoom to selection",
                MtActionGroup.CANVAS,
                "Ctrl+2",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "zoom-actual",
                "Actual size",
                MtActionGroup.CANVAS,
                "Ctrl+1",
                MtActionRequirement.CANVAS,
                false,
                false,
            ),
            MtEditorAction(
                "toggle-grid",
                "Toggle grid",
                MtActionGroup.CANVAS,
                "Ctrl+'",
                MtActionRequirement.CANVAS,
                false,
                true,
            ),
            MtEditorAction(
                "toggle-rulers",
                "Toggle rulers",
                MtActionGroup.CANVAS,
                "",
                MtActionRequirement.CANVAS,
                false,
                true,
            ),
            MtEditorAction(
                "preview-target",
                "Preview on target",
                MtActionGroup.TARGET,
                "",
                MtActionRequirement.TARGET,
                false,
                false,
            ),
            MtEditorAction(
                "export-target",
                "Export target",
                MtActionGroup.TARGET,
                "",
                MtActionRequirement.TARGET,
                false,
                false,
            ),
            MtEditorAction(
                "show-losses",
                "Show losses for target",
                MtActionGroup.TARGET,
                "",
                MtActionRequirement.TARGET,
                false,
                false,
            ),
            MtEditorAction(
                "show-diagnostics",
                "Show diagnostics",
                MtActionGroup.TARGET,
                "",
                MtActionRequirement.TARGET,
                false,
                false,
            ),
            MtEditorAction(
                "acknowledge-losses",
                "Acknowledge losses",
                MtActionGroup.TARGET,
                "",
                MtActionRequirement.TARGET,
                false,
                false,
            ),
            MtEditorAction(
                "edit-text",
                "Edit text",
                MtActionGroup.TEXT,
                "Enter",
                MtActionRequirement.TEXT,
                false,
                false,
            ),
            MtEditorAction(
                "extract-string",
                "Extract string resource",
                MtActionGroup.TEXT,
                "",
                MtActionRequirement.TEXT,
                false,
                false,
            ),
            MtEditorAction(
                "auto-layout",
                "Apply auto-layout",
                MtActionGroup.LAYOUT,
                "Shift+A",
                MtActionRequirement.CONTAINER,
                false,
                false,
            ),
            MtEditorAction(
                "remove-auto-layout",
                "Remove auto-layout",
                MtActionGroup.LAYOUT,
                "",
                MtActionRequirement.CONTAINER,
                false,
                false,
            ),
            MtEditorAction(
                "add-padding",
                "Add padding",
                MtActionGroup.LAYOUT,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
            MtEditorAction(
                "clear-margins",
                "Clear margins",
                MtActionGroup.LAYOUT,
                "",
                MtActionRequirement.ANY,
                false,
                false,
            ),
        )

    private val byId: Map<String, MtEditorAction> = all.associateBy { it.id }

    public fun byId(id: String): MtEditorAction? = byId[id]

    public fun ofGroup(group: MtActionGroup): List<MtEditorAction> = all.filter { it.group == group }

    public fun withShortcut(): List<MtEditorAction> = all.filter { it.shortcut.isNotEmpty() }

    /** Action bound to a shortcut string, case-insensitive. */
    public fun byShortcut(shortcut: String): MtEditorAction? =
        all.firstOrNull { it.shortcut.equals(shortcut, ignoreCase = true) }

    /** Menu search over labels. */
    public fun search(query: String): List<MtEditorAction> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter { it.label.lowercase().contains(q) || it.id.contains(q) }
    }
}

/**
 * Context the menu and toolbar resolve against: selection shape, primary
 * node kind, target state and canvas state.
 */
public data class MtActionContext(
    val selectionCount: Int = 0,
    val primaryKind: String = "",
    val primaryHasText: Boolean = false,
    val primaryLocked: Boolean = false,
    val primaryHidden: Boolean = false,
    val enabledTargets: List<MtTarget> = listOf(MtTarget.COMPOSE_MP),
    val hasClipboard: Boolean = false,
    val hasGuides: Boolean = false,
    val gridVisible: Boolean = true,
    val rulersVisible: Boolean = true,
    val compareMode: Boolean = false,
) {
    val hasSelection: Boolean get() = selectionCount > 0
    val isSingle: Boolean get() = selectionCount == 1
    val isMulti: Boolean get() = selectionCount > 1

    val primaryIsContainer: Boolean
        get() = primaryKind in CONTAINER_KINDS

    public companion object {
        public val CONTAINER_KINDS: Set<String> =
            setOf(
                "Column",
                "Row",
                "Box",
                "Card",
                "List",
                "Grid",
                "Scroll",
                "Scaffold",
                "Dialog",
                "Tabs",
                "Conditional",
                "Repeat",
            )
        public val TEXT_KINDS: Set<String> =
            setOf(
                "Text",
                "Button",
                "Chip",
                "TextField",
                "ListItem",
                "TopBar",
            )
    }
}

/** Resolved action: definition plus enabled state and reason when disabled. */
public data class MtResolvedAction(
    val action: MtEditorAction,
    val enabled: Boolean,
    val disabledReason: String = "",
    val checked: Boolean = false,
)

/**
 * Resolves which actions a context menu or toolbar shows and which are
 * enabled (pending idea 11). Rules: one primary action group per surface,
 * destructive actions last in their group, disabled actions carry a reason
 * instead of disappearing when the user might look for them, and target
 * actions appear only with a target context.
 */
public object MtContextActions {
    /** Whether [action] is enabled in [context], with a reason when not. */
    public fun resolve(
        action: MtEditorAction,
        context: MtActionContext,
    ): MtResolvedAction {
        val reason = disabledReason(action, context)
        return MtResolvedAction(
            action = action,
            enabled = reason.isEmpty(),
            disabledReason = reason,
            checked = checkedState(action, context),
        )
    }

    private fun disabledReason(
        action: MtEditorAction,
        context: MtActionContext,
    ): String {
        if (action.id == "paste" && !context.hasClipboard) return "Clipboard is empty"
        if (action.id == "clear-guides" && !context.hasGuides) return "No guides to clear"
        if (context.primaryLocked &&
            action.group == MtActionGroup.EDIT &&
            action.id != "toggle-lock"
        ) {
            return "Selection is locked"
        }
        return when (action.requirement) {
            MtActionRequirement.NONE, MtActionRequirement.CANVAS -> {
                ""
            }

            MtActionRequirement.SINGLE -> {
                if (context.isSingle) "" else "Select exactly one node"
            }

            MtActionRequirement.MULTI -> {
                if (context.isMulti) "" else "Select at least two nodes"
            }

            MtActionRequirement.ANY -> {
                if (context.hasSelection) "" else "Select a node first"
            }

            MtActionRequirement.CONTAINER -> {
                when {
                    !context.isSingle -> "Select exactly one node"
                    !context.primaryIsContainer -> "Selected node is not a container"
                    else -> ""
                }
            }

            MtActionRequirement.TEXT -> {
                when {
                    !context.isSingle -> {
                        "Select exactly one node"
                    }

                    !context.primaryHasText &&
                        context.primaryKind !in MtActionContext.TEXT_KINDS -> {
                        "Selected node has no text"
                    }

                    else -> {
                        ""
                    }
                }
            }

            MtActionRequirement.COMPONENT -> {
                when {
                    !context.isSingle -> {
                        "Select exactly one node"
                    }

                    context.primaryKind != "ComponentInstance" -> {
                        "Selected node is not a component instance"
                    }

                    else -> {
                        ""
                    }
                }
            }

            MtActionRequirement.TARGET -> {
                if (context.enabledTargets.isNotEmpty()) "" else "Enable a target first"
            }
        }
    }

    private fun checkedState(
        action: MtEditorAction,
        context: MtActionContext,
    ): Boolean =
        when (action.id) {
            "toggle-visible" -> !context.primaryHidden
            "toggle-lock" -> context.primaryLocked
            "toggle-grid" -> context.gridVisible
            "toggle-rulers" -> context.rulersVisible
            else -> false
        }

    /**
     * Full context menu for a right-click on a node: edit, structure,
     * order, align, size, state, layout, text and target groups in order,
     * empty groups omitted, destructive delete pinned to the end.
     */
    public fun nodeMenu(context: MtActionContext): List<List<MtResolvedAction>> {
        val groups =
            listOf(
                MtActionGroup.EDIT,
                MtActionGroup.STRUCTURE,
                MtActionGroup.ORDER,
                MtActionGroup.ALIGN,
                MtActionGroup.SIZE,
                MtActionGroup.LAYOUT,
                MtActionGroup.TEXT,
                MtActionGroup.STATE,
                MtActionGroup.TARGET,
            )
        return groups.mapNotNull { group ->
            val resolved =
                MtActionCatalog
                    .ofGroup(group)
                    .filter { relevantToNodeMenu(it, context) }
                    .map { resolve(it, context) }
                    .sortedBy { it.action.destructive }
            resolved.ifEmpty { null }
        }
    }

    private fun relevantToNodeMenu(
        action: MtEditorAction,
        context: MtActionContext,
    ): Boolean =
        when (action.requirement) {
            MtActionRequirement.MULTI -> {
                context.isMulti
            }

            MtActionRequirement.TEXT -> {
                context.primaryKind in MtActionContext.TEXT_KINDS || context.primaryHasText
            }

            MtActionRequirement.COMPONENT -> {
                context.primaryKind == "ComponentInstance"
            }

            MtActionRequirement.CONTAINER -> {
                context.primaryIsContainer
            }

            else -> {
                true
            }
        }

    /** Context menu for a right-click on empty canvas. */
    public fun canvasMenu(context: MtActionContext): List<List<MtResolvedAction>> {
        val ids =
            listOf(
                "paste",
                "select-all",
                "invert-selection",
                "add-guide-h",
                "add-guide-v",
                "clear-guides",
                "zoom-fit",
                "zoom-actual",
                "toggle-grid",
                "toggle-rulers",
                "preview-target",
                "export-target",
                "show-losses",
                "show-diagnostics",
            )
        val resolved =
            ids
                .mapNotNull { MtActionCatalog.byId(it) }
                .map { resolve(it, context) }
        return resolved.groupBy { it.action.group }.values.toList()
    }

    /**
     * Floating toolbar actions for the current selection: the few actions
     * that make sense without opening a menu, at most [maxActions].
     * One primary pattern per surface: no long button rows.
     */
    public fun toolbarActions(
        context: MtActionContext,
        maxActions: Int = 6,
    ): List<MtResolvedAction> {
        val ids =
            when {
                context.isMulti -> {
                    listOf(
                        "group",
                        "align-left",
                        "align-top",
                        "distribute-h",
                        "duplicate",
                        "delete",
                    )
                }

                context.isSingle && context.primaryIsContainer -> {
                    listOf(
                        "auto-layout",
                        "wrap-card",
                        "duplicate",
                        "toggle-visible",
                        "toggle-lock",
                        "delete",
                    )
                }

                context.isSingle && context.primaryKind in MtActionContext.TEXT_KINDS -> {
                    listOf(
                        "edit-text",
                        "extract-string",
                        "duplicate",
                        "toggle-visible",
                        "toggle-lock",
                        "delete",
                    )
                }

                context.isSingle -> {
                    listOf(
                        "duplicate",
                        "wrap-column",
                        "fill-width",
                        "toggle-visible",
                        "toggle-lock",
                        "delete",
                    )
                }

                else -> {
                    listOf("paste", "select-all", "zoom-fit", "toggle-grid")
                }
            }
        return ids
            .mapNotNull { MtActionCatalog.byId(it) }
            .map { resolve(it, context) }
            .take(maxActions)
    }

    /** Overflow menu: everything relevant that the toolbar did not show. */
    public fun overflowActions(context: MtActionContext): List<MtResolvedAction> {
        val shown = toolbarActions(context).map { it.action.id }.toSet()
        return nodeMenu(context)
            .flatten()
            .filter { it.action.id !in shown }
    }

    /** Target submenu entries, one per enabled target. */
    public fun targetSubmenu(
        context: MtActionContext,
        actionId: String,
    ): List<Pair<MtTarget, MtResolvedAction>> {
        val action = MtActionCatalog.byId(actionId) ?: return emptyList()
        return context.enabledTargets.map { target ->
            target to resolve(action, context)
        }
    }
}

/**
 * Keyboard shortcut dispatch: maps a key chord to an action id, respecting
 * text editing where plain keys type instead of triggering actions.
 */
public object MtShortcuts {
    /** Normalizes a chord: modifiers sorted, key uppercased. */
    public fun normalize(chord: String): String {
        val parts = chord.split("+").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        val key = parts.last().uppercase()
        val modifiers =
            parts
                .dropLast(1)
                .map { it.lowercase() }
                .map {
                    when (it) {
                        "control", "cmd", "command", "meta" -> "Ctrl"
                        "alt", "option" -> "Alt"
                        "shift" -> "Shift"
                        else -> it.replaceFirstChar { c -> c.uppercase() }
                    }
                }.distinct()
                .sortedBy { listOf("Ctrl", "Alt", "Shift").indexOf(it) }
        return (modifiers + key).joinToString("+")
    }

    /**
     * Action for [chord], or null. While editing text, only chords with
     * Ctrl or Alt dispatch; plain keys and Shift combinations type text.
     */
    public fun dispatch(
        chord: String,
        editingText: Boolean,
    ): MtEditorAction? {
        val normalized = normalize(chord)
        if (editingText && !normalized.contains("Ctrl") && !normalized.contains("Alt")) {
            return null
        }
        return MtActionCatalog.all.firstOrNull {
            it.shortcut.isNotEmpty() && normalize(it.shortcut) == normalized
        }
    }

    /** Duplicate shortcuts in the catalog, for a consistency check. */
    public fun conflicts(): List<String> =
        MtActionCatalog
            .withShortcut()
            .groupBy { normalize(it.shortcut) }
            .filter { it.value.size > 1 }
            .keys
            .toList()
}
