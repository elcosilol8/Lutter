package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId

/**
 * Fuzzy matching for the command palette (pending idea 11 companion).
 *
 * Scores subsequence matches with bonuses for word starts, consecutive
 * characters and exact prefixes, so "exp" finds Export and "atg" finds
 * Apply auto-layout. Deterministic and allocation-light.
 */
public object MtFuzzy {
    /** Score of [query] against [text]; null when not a subsequence. */
    public fun score(
        query: String,
        text: String,
    ): Int? {
        if (query.isEmpty()) return 0
        val q = query.lowercase()
        val t = text.lowercase()
        if (t.startsWith(q)) return 1000 - text.length
        var score = 0
        var queryIndex = 0
        var previousMatched = false
        for (i in t.indices) {
            if (queryIndex >= q.length) break
            if (t[i] == q[queryIndex]) {
                score += 10
                if (previousMatched) score += 15
                if (i == 0 || t[i - 1] == ' ' || t[i - 1] == '-') score += 20
                if (text[i].isUpperCase()) score += 5
                queryIndex++
                previousMatched = true
            } else {
                previousMatched = false
            }
        }
        if (queryIndex < q.length) return null
        return score - text.length / 4
    }

    /** True when [query] is a subsequence of [text]. */
    public fun matches(
        query: String,
        text: String,
    ): Boolean = score(query, text) != null

    /** Ranks [items] by fuzzy score against their labels, best first. */
    public fun <T> rank(
        query: String,
        items: List<T>,
        label: (T) -> String,
    ): List<T> {
        if (query.isBlank()) return items
        return items
            .mapNotNull { item -> score(query, label(item))?.let { item to it } }
            .sortedByDescending { it.second }
            .map { it.first }
    }
}

/** One command palette entry: an action plus its resolved state. */
public data class MtPaletteEntry(
    val resolved: MtResolvedAction,
    val score: Int,
) {
    val action: MtEditorAction get() = resolved.action
}

/**
 * Command palette state: query, ranked entries, highlighted index and
 * recently used action ids that float to the top on an empty query.
 */
public data class MtCommandPalette(
    val query: String = "",
    val recentIds: List<String> = emptyList(),
    val highlighted: Int = 0,
) {
    /** Entries for [context], ranked by query or recency. */
    public fun entries(context: MtActionContext): List<MtPaletteEntry> {
        val resolved =
            MtActionCatalog.all.map {
                MtContextActions.resolve(it, context)
            }
        if (query.isBlank()) {
            val recent =
                recentIds.mapNotNull { id ->
                    resolved.firstOrNull { it.action.id == id }
                }
            val rest = resolved.filter { it.action.id !in recentIds }
            return (recent + rest).mapIndexed { index, entry ->
                MtPaletteEntry(entry, 10000 - index)
            }
        }
        return resolved
            .mapNotNull { entry ->
                MtFuzzy.score(query, entry.action.label)?.let {
                    MtPaletteEntry(entry, it)
                }
            }.sortedWith(
                compareByDescending<MtPaletteEntry> { it.score }
                    .thenBy { it.action.label },
            )
    }

    public fun withQuery(next: String): MtCommandPalette = copy(query = next, highlighted = 0)

    /** Moves the highlight within [entryCount], wrapping. */
    public fun moveHighlight(
        step: Int,
        entryCount: Int,
    ): MtCommandPalette {
        if (entryCount <= 0) return copy(highlighted = 0)
        val next = ((highlighted + step) % entryCount + entryCount) % entryCount
        return copy(highlighted = next)
    }

    /** Highlighted entry for [context], null when the list is empty. */
    public fun highlightedEntry(context: MtActionContext): MtPaletteEntry? = entries(context).getOrNull(highlighted)

    /** Records an executed action at the front of recents. */
    public fun recordUse(actionId: String): MtCommandPalette =
        copy(
            recentIds =
                (listOf(actionId) + recentIds.filter { it != actionId })
                    .take(MAX_RECENTS),
            query = "",
            highlighted = 0,
        )

    public companion object {
        public const val MAX_RECENTS: Int = 8
    }
}

/**
 * Selection queries beyond picking (pending idea 7 companion): select by
 * kind, by shared property, invert, and expand or shrink along the tree.
 */
public object MtSelectionQueries {
    /** Ids of every node of [kind]. */
    public fun sameKind(
        nodes: List<MtHitNode>,
        kind: String,
    ): List<MtId> = nodes.filter { it.kind == kind && it.isSelectable }.map { it.id }

    /** Ids sharing the kind of the reference node. */
    public fun sameKindAs(
        nodes: List<MtHitNode>,
        referenceId: MtId,
    ): List<MtId> {
        val reference = nodes.firstOrNull { it.id == referenceId } ?: return emptyList()
        return sameKind(nodes, reference.kind)
    }

    /** Inverse of [selected] within selectable nodes. */
    public fun invert(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): List<MtId> = nodes.filter { it.isSelectable && it.id !in selected }.map { it.id }

    /** Parents of the selected nodes, deduplicated, roots excluded. */
    public fun expandToParents(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): List<MtId> {
        val byId = nodes.associateBy { it.id }
        return selected.mapNotNull { byId[it]?.parentId }.distinct()
    }

    /** Children of the selected nodes. */
    public fun expandToChildren(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): List<MtId> = nodes.filter { it.parentId in selected && it.isSelectable }.map { it.id }

    /** Selected nodes whose parent is not selected: the selection roots. */
    public fun roots(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): List<MtId> = MtPicker.pruneDescendants(nodes, selected).toList()

    /** Nodes fully inside [rect] of a given kind, for scoped select-all. */
    public fun inRectOfKind(
        nodes: List<MtHitNode>,
        rect: MtRect,
        kind: String?,
    ): List<MtId> =
        nodes
            .filter { node ->
                node.isSelectable &&
                    rect.contains(node.bounds) &&
                    (kind == null || node.kind == kind)
            }.map { it.id }

    /** Count per kind in a selection, for the status bar. */
    public fun kindCounts(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): Map<String, Int> =
        nodes
            .filter { it.id in selected }
            .groupingBy { it.kind }
            .eachCount()

    /** Status text such as "3 selected: 2 Text, 1 Button". */
    public fun describe(
        nodes: List<MtHitNode>,
        selected: Set<MtId>,
    ): String {
        if (selected.isEmpty()) return "Nothing selected"
        if (selected.size == 1) {
            val node = nodes.firstOrNull { it.id in selected }
            return if (node != null) {
                node.kind + " " + node.id.value + " selected"
            } else {
                "1 selected"
            }
        }
        val counts =
            kindCounts(nodes, selected)
                .entries
                .sortedByDescending { it.value }
                .joinToString(", ") { it.value.toString() + " " + it.key }
        return selected.size.toString() + " selected: " + counts
    }
}

/**
 * Responsive rule evaluation for preview configurations (idea 41):
 * which breakpoint a config falls in and which layout adaptations a
 * screen should show there, so multi-config preview can badge tiles.
 */
public data class MtResponsiveRule(
    val breakpoint: MtBreakpoint,
    val columns: Int,
    val margin: Double,
    val gutter: Double,
    val maxContentWidth: Double,
    val navigationStyle: String,
) {
    public fun describe(): String =
        breakpoint.label + ": " + columns.toString() + " columns, " +
            navigationStyle + " navigation"
}

/** Default responsive rules per breakpoint. */
public object MtResponsiveRules {
    public val all: List<MtResponsiveRule> =
        listOf(
            MtResponsiveRule(MtBreakpoint.COMPACT, 4, 16.0, 16.0, 600.0, "bottom bar"),
            MtResponsiveRule(MtBreakpoint.MEDIUM, 8, 24.0, 24.0, 840.0, "rail"),
            MtResponsiveRule(MtBreakpoint.EXPANDED, 12, 24.0, 24.0, 1200.0, "rail"),
            MtResponsiveRule(MtBreakpoint.LARGE, 12, 32.0, 24.0, 1600.0, "drawer"),
            MtResponsiveRule(
                MtBreakpoint.EXTRA_LARGE,
                12,
                32.0,
                24.0,
                1600.0,
                "drawer",
            ),
        )

    public fun forBreakpoint(breakpoint: MtBreakpoint): MtResponsiveRule = all.first { it.breakpoint == breakpoint }

    public fun forWidth(width: Double): MtResponsiveRule = forBreakpoint(MtBreakpoint.forWidth(width))

    public fun forConfig(config: MtPreviewConfig): MtResponsiveRule = forWidth(config.width)

    /** Content width after margins and the max-width cap. */
    public fun contentWidth(config: MtPreviewConfig): Double {
        val rule = forConfig(config)
        return minOf(config.width - rule.margin * 2, rule.maxContentWidth)
            .coerceAtLeast(0.0)
    }

    /** Column width inside the content area for a config. */
    public fun columnWidth(config: MtPreviewConfig): Double {
        val rule = forConfig(config)
        val content = contentWidth(config)
        return (content - rule.gutter * (rule.columns - 1)) / rule.columns
    }

    /**
     * True when two configs would render the same responsive layout, so
     * the matrix can warn about redundant tiles.
     */
    public fun sameLayout(
        a: MtPreviewConfig,
        b: MtPreviewConfig,
    ): Boolean =
        a.breakpoint == b.breakpoint &&
            a.orientation == b.orientation &&
            a.target == b.target

    /** Groups configs by breakpoint label for matrix headers. */
    public fun groupLabel(config: MtPreviewConfig): String =
        config.breakpoint.label + " · " + mtFormatNumber(config.width)
}
