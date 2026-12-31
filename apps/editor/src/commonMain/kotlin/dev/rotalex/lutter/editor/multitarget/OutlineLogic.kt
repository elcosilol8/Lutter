package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode

/** One visible row of the outline tree. */
public data class MtOutlineRow(
    val id: MtId,
    val kind: String,
    val depth: Int,
    val hasChildren: Boolean,
    val expanded: Boolean,
    val label: String,
    val parentId: MtId?,
)

/**
 * Outline tree logic (pending idea 7 companion): flattening with expand
 * and collapse state, filtering that keeps ancestors of matches, and
 * keyboard navigation over visible rows. Pure; rendering is elsewhere.
 */
public data class MtOutlineState(
    val collapsedIds: Set<MtId> = emptySet(),
    val filterQuery: String = "",
    val focusedId: MtId? = null,
) {
    public fun toggle(id: MtId): MtOutlineState =
        copy(
            collapsedIds =
                if (id in collapsedIds) {
                    collapsedIds - id
                } else {
                    collapsedIds + id
                },
        )

    public fun expand(id: MtId): MtOutlineState = copy(collapsedIds = collapsedIds - id)

    public fun collapse(id: MtId): MtOutlineState = copy(collapsedIds = collapsedIds + id)

    /** Expands every ancestor of [id] so its row becomes visible. */
    public fun reveal(
        root: MtNode,
        id: MtId,
    ): MtOutlineState {
        val path = mtNodePathIn(root, id)
        return copy(collapsedIds = collapsedIds - path.toSet())
    }

    public fun collapseAll(root: MtNode): MtOutlineState {
        val containers = mutableSetOf<MtId>()

        fun walk(node: MtNode) {
            if (node.children.isNotEmpty()) containers.add(node.id)
            for (child in node.children) walk(child)
        }
        walk(root)
        return copy(collapsedIds = containers)
    }

    public fun expandAll(): MtOutlineState = copy(collapsedIds = emptySet())

    public fun withFilter(query: String): MtOutlineState = copy(filterQuery = query)

    public fun withFocus(id: MtId?): MtOutlineState = copy(focusedId = id)

    /**
     * Visible rows for [root]. With a filter, rows are matches plus their
     * ancestors, always expanded; without, collapsed subtrees hide.
     */
    public fun rows(root: MtNode): List<MtOutlineRow> {
        val query = filterQuery.trim().lowercase()
        val result = mutableListOf<MtOutlineRow>()
        if (query.isEmpty()) {
            fun walk(
                node: MtNode,
                depth: Int,
                parentId: MtId?,
            ) {
                val expanded = node.id !in collapsedIds
                result.add(
                    MtOutlineRow(
                        id = node.id,
                        kind = node.kind,
                        depth = depth,
                        hasChildren = node.children.isNotEmpty(),
                        expanded = expanded,
                        label = outlineLabel(node),
                        parentId = parentId,
                    ),
                )
                if (expanded) {
                    for (child in node.children) walk(child, depth + 1, node.id)
                }
            }
            walk(root, 0, null)
        } else {
            fun matches(node: MtNode): Boolean =
                node.kind.lowercase().contains(query) ||
                    node.id.value
                        .lowercase()
                        .contains(query) ||
                    node.textProp("text").lowercase().contains(query) ||
                    node.textProp("label").lowercase().contains(query)

            fun subtreeMatches(node: MtNode): Boolean = matches(node) || node.children.any { subtreeMatches(it) }

            fun walk(
                node: MtNode,
                depth: Int,
                parentId: MtId?,
            ) {
                if (!subtreeMatches(node)) return
                result.add(
                    MtOutlineRow(
                        id = node.id,
                        kind = node.kind,
                        depth = depth,
                        hasChildren = node.children.isNotEmpty(),
                        expanded = true,
                        label = outlineLabel(node),
                        parentId = parentId,
                    ),
                )
                for (child in node.children) walk(child, depth + 1, node.id)
            }
            walk(root, 0, null)
        }
        return result
    }

    /** Next visible row after [id] for arrow-key navigation. */
    public fun nextRow(
        root: MtNode,
        id: MtId?,
        step: Int,
    ): MtId? {
        val rows = rows(root)
        if (rows.isEmpty()) return null
        val index = rows.indexOfFirst { it.id == id }
        if (index < 0) return rows.first().id
        val next = (index + step).coerceIn(0, rows.lastIndex)
        return rows[next].id
    }

    public companion object {
        /** Row label: kind plus text or label preview when present. */
        public fun outlineLabel(node: MtNode): String {
            val text = node.textProp("text").ifEmpty { node.textProp("label") }
            return if (text.isEmpty()) {
                node.kind
            } else {
                node.kind + " · " + text.take(24)
            }
        }
    }
}

/** Path of ids from [root] to [id] inside one tree. */
public fun mtNodePathIn(
    root: MtNode,
    id: MtId,
): List<MtId> {
    fun search(
        node: MtNode,
        trail: List<MtId>,
    ): List<MtId>? {
        val next = trail + node.id
        if (node.id == id) return next
        for (child in node.children) {
            search(child, next)?.let { return it }
        }
        return null
    }
    return search(root, emptyList()) ?: emptyList()
}

/**
 * Mock data generation for preview (idea 41 companion): bindings in the
 * document get deterministic sample values so preview shows realistic
 * content instead of empty strings, per locale length profile.
 */
public object MtPreviewData {
    /** Sample value for a binding path, inferred from its last segment. */
    public fun sampleFor(
        path: String,
        locale: String = "en",
    ): String {
        val field = path.substringAfterLast('.').lowercase()
        val base =
            when {
                field.contains("name") -> {
                    "Alex Rivera"
                }

                field.contains("email") -> {
                    "alex@example.com"
                }

                field.contains("title") -> {
                    "Sample title"
                }

                field.contains("description") || field.contains("body") -> {
                    "Sample description text for preview"
                }

                field.contains("price") || field.contains("amount") -> {
                    "$42.00"
                }

                field.contains("count") || field.contains("total") -> {
                    "128"
                }

                field.contains("date") -> {
                    "2026-12-29"
                }

                field.contains("time") -> {
                    "14:30"
                }

                field.contains("url") || field.contains("image") -> {
                    "placeholder"
                }

                field.contains("status") -> {
                    "Active"
                }

                field.contains("city") -> {
                    "Buenos Aires"
                }

                else -> {
                    "Sample"
                }
            }
        return when (locale) {
            "de" -> base + " (Beispieltext)"
            "ar" -> base
            else -> base
        }
    }

    /** All binding paths used in a tree. */
    public fun bindingPaths(root: MtNode): Set<String> {
        val paths = mutableSetOf<String>()

        fun walk(node: MtNode) {
            for (prop in node.props) {
                val value = prop.value
                if (value is dev.rotalex.lutter.model.multitarget.MtValue.Binding) {
                    paths.add(value.path)
                }
            }
            for (child in node.children) walk(child)
        }
        walk(root)
        return paths
    }

    /** Sample data map for every binding in [root]. */
    public fun sampleData(
        root: MtNode,
        locale: String = "en",
    ): Map<String, String> = bindingPaths(root).associateWith { sampleFor(it, locale) }

    /**
     * Resolves a text template with binding placeholders like
     * "Hello {user.name}" against sample data.
     */
    public fun resolveTemplate(
        template: String,
        data: Map<String, String>,
    ): String {
        var result = template
        val pattern = Regex("\\{([a-zA-Z0-9_.]+)\\}")
        for (match in pattern.findAll(template)) {
            val path = match.groupValues[1]
            result =
                result.replace(
                    match.value,
                    data[path] ?: sampleFor(path),
                )
        }
        return result
    }
}
