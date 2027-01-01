package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Open-screen tab state for the editor (idea 41 companion): which screens
 * are open, which is active, and per-screen viewport memory so switching
 * screens or targets restores the previous view.
 */
public data class MtScreenTabs(
    val openIds: List<MtId> = emptyList(),
    val activeId: MtId? = null,
    val viewports: Map<MtId, MtViewport> = emptyMap(),
    val selections: Map<MtId, List<MtId>> = emptyMap(),
) {
    val activeIndex: Int get() = openIds.indexOf(activeId)

    public fun isOpen(id: MtId): Boolean = id in openIds

    /** Opens a screen, activating it; re-opening just activates. */
    public fun open(id: MtId): MtScreenTabs =
        if (id in openIds) {
            copy(activeId = id)
        } else {
            copy(openIds = openIds + id, activeId = id)
        }

    /** Closes a tab; activation moves to the neighbour. */
    public fun close(id: MtId): MtScreenTabs {
        val index = openIds.indexOf(id)
        if (index < 0) return this
        val remaining = openIds.filter { it != id }
        val nextActive =
            if (activeId == id) {
                remaining.getOrNull(index) ?: remaining.lastOrNull()
            } else {
                activeId
            }
        return copy(
            openIds = remaining,
            activeId = nextActive,
            viewports = viewports - id,
            selections = selections - id,
        )
    }

    public fun activate(id: MtId): MtScreenTabs = if (id in openIds) copy(activeId = id) else open(id)

    /** Cycles activation by [step], wrapping. */
    public fun cycle(step: Int): MtScreenTabs {
        if (openIds.isEmpty()) return this
        val index = activeIndex.coerceAtLeast(0)
        val next = ((index + step) % openIds.size + openIds.size) % openIds.size
        return copy(activeId = openIds[next])
    }

    /** Reorders a tab to a new position, for drag reordering. */
    public fun moveTab(
        id: MtId,
        toIndex: Int,
    ): MtScreenTabs {
        val from = openIds.indexOf(id)
        if (from < 0) return this
        val tabs = openIds.toMutableList()
        tabs.removeAt(from)
        tabs.add(toIndex.coerceIn(0, tabs.size), id)
        return copy(openIds = tabs)
    }

    /** Stores the viewport and selection of the active screen. */
    public fun rememberView(
        viewport: MtViewport,
        selection: List<MtId>,
    ): MtScreenTabs {
        val active = activeId ?: return this
        return copy(
            viewports = viewports + (active to viewport),
            selections = selections + (active to selection),
        )
    }

    public fun viewportFor(id: MtId): MtViewport = viewports[id] ?: MtViewport.IDENTITY

    public fun selectionFor(id: MtId): List<MtId> = selections[id] ?: emptyList()

    /** Drops tabs whose screens no longer exist. */
    public fun retainExisting(existing: Set<MtId>): MtScreenTabs {
        val kept = openIds.filter { it in existing }
        return copy(
            openIds = kept,
            activeId = if (activeId in kept) activeId else kept.firstOrNull(),
            viewports = viewports.filterKeys { it in existing },
            selections = selections.filterKeys { it in existing },
        )
    }

    public companion object {
        /** Tabs with the first screen of a document open. */
        public fun forDocument(document: MtDocument): MtScreenTabs {
            val first = document.screens.firstOrNull() ?: return MtScreenTabs()
            return MtScreenTabs(openIds = listOf(first.id), activeId = first.id)
        }
    }
}

/** One find result inside a document. */
public data class MtFindMatch(
    val screenId: MtId,
    val nodeId: MtId,
    val kind: String,
    val field: String,
    val snippet: String,
)

/**
 * Find and replace across a document (editor logic): searches node kinds,
 * text and label props, and ids; replace rewrites text props only, never
 * ids or kinds, and reports how many nodes changed.
 */
public object MtFindReplace {
    /** Finds [query] in kinds, ids and text-like props. */
    public fun find(
        document: MtDocument,
        query: String,
    ): List<MtFindMatch> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val matches = mutableListOf<MtFindMatch>()
        for (screen in document.screens) {
            walk(screen.root) { node ->
                if (node.kind.lowercase().contains(q)) {
                    matches.add(
                        MtFindMatch(screen.id, node.id, node.kind, "kind", node.kind),
                    )
                }
                if (node.id.value
                        .lowercase()
                        .contains(q)
                ) {
                    matches.add(
                        MtFindMatch(screen.id, node.id, node.kind, "id", node.id.value),
                    )
                }
                for (prop in node.props) {
                    val value = prop.value
                    if (value is MtValue.Text &&
                        value.value.lowercase().contains(q)
                    ) {
                        matches.add(
                            MtFindMatch(
                                screen.id,
                                node.id,
                                node.kind,
                                prop.name,
                                snippet(value.value, q),
                            ),
                        )
                    }
                }
            }
        }
        return matches
    }

    private fun snippet(
        text: String,
        queryLower: String,
    ): String {
        val index = text.lowercase().indexOf(queryLower)
        if (index < 0) return text.take(40)
        val start = (index - 12).coerceAtLeast(0)
        val end = (index + queryLower.length + 12).coerceAtMost(text.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < text.length) "…" else ""
        return prefix + text.substring(start, end) + suffix
    }

    private fun walk(
        node: MtNode,
        visit: (MtNode) -> Unit,
    ) {
        visit(node)
        for (child in node.children) walk(child, visit)
    }

    /**
     * Replaces [query] with [replacement] in text props, case-sensitive.
     * Returns the new document and the number of props changed.
     */
    public fun replaceAll(
        document: MtDocument,
        query: String,
        replacement: String,
    ): Pair<MtDocument, Int> {
        if (query.isEmpty()) return document to 0
        var changed = 0

        fun rewrite(node: MtNode): MtNode {
            val props =
                node.props.map { prop ->
                    val value = prop.value
                    if (value is MtValue.Text && value.value.contains(query)) {
                        changed++
                        prop.copy(
                            value =
                                MtValue.Text(
                                    value.value.replace(query, replacement),
                                ),
                        )
                    } else {
                        prop
                    }
                }
            return node.copy(
                props = props,
                children = node.children.map { rewrite(it) },
            )
        }
        val screens =
            document.screens.map { screen ->
                screen.copy(root = rewrite(screen.root))
            }
        val components =
            document.components.map { component ->
                component.copy(root = rewrite(component.root))
            }
        return document.copy(
            screens = screens,
            components = components,
        ) to changed
    }
}

/**
 * Document naming validation: screen names become file names and routes
 * on every target, so collisions and unsafe characters are caught in the
 * editor instead of at export.
 */
public object MtNaming {
    /** Problems with a proposed screen name, empty when valid. */
    public fun screenNameProblems(
        name: String,
        existing: List<MtScreen>,
        excludeId: MtId? = null,
    ): List<String> {
        val problems = mutableListOf<String>()
        val trimmed = name.trim()
        if (trimmed.isEmpty()) problems.add("Name must not be empty")
        if (trimmed.length > 60) problems.add("Name is longer than 60 characters")
        if (trimmed.any { it in "/\\:*?\"<>|" }) {
            problems.add("Name contains characters unsafe for file names")
        }
        val clash =
            existing.any {
                it.id != excludeId && it.name.equals(trimmed, ignoreCase = true)
            }
        if (clash) problems.add("Another screen already uses this name")
        return problems
    }

    /** Route derived from a screen name: lowercase, dashes, no spaces. */
    public fun routeFor(name: String): String =
        name
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifEmpty { "screen" }

    /** Duplicate routes in a document, for the MT024 diagnostic. */
    public fun duplicateRoutes(document: MtDocument): List<String> =
        document.screens
            .map { it.route.ifEmpty { routeFor(it.name) } }
            .groupingBy { it }
            .eachCount()
            .filter { it.value > 1 }
            .keys
            .sorted()

    /** Duplicate node ids anywhere in a document, for MT006. */
    public fun duplicateNodeIds(document: MtDocument): List<MtId> {
        val counts = mutableMapOf<MtId, Int>()
        for (node in mtAllNodes(document)) {
            counts[node.id] = (counts[node.id] ?: 0) + 1
        }
        return counts.filter { it.value > 1 }.keys.sortedBy { it.value }
    }

    /** Fresh unique id based on [base] given existing ids. */
    public fun uniqueId(
        base: String,
        existing: Set<MtId>,
    ): MtId {
        val clean =
            base
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .ifEmpty { "node" }
        if (MtId(clean) !in existing) return MtId(clean)
        var counter = 2
        while (MtId(clean + "-" + counter) in existing) counter++
        return MtId(clean + "-" + counter)
    }
}
