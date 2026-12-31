package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * How a click or marquee combines with the existing selection.
 */
public enum class EdSelectionMode {
    REPLACE,
    ADD,
    TOGGLE,
    SUBTRACT,
    ;

    /**
     * Combines [current] with [incoming] under this mode.
     */
    public fun combine(
        current: Set<MtId>,
        incoming: Set<MtId>,
    ): Set<MtId> =
        when (this) {
            REPLACE -> incoming
            ADD -> current + incoming
            TOGGLE -> (current - incoming) + (incoming - current)
            SUBTRACT -> current - incoming
        }
}

/**
 * Selection state: the selected set plus anchor and focus for range
 * selection, kept in document order whenever a tree is available.
 */
public data class EdSelection(
    val ids: Set<MtId> = emptySet(),
    val anchor: MtId? = null,
    val focus: MtId? = null,
) {
    /**
     * True when nothing is selected.
     */
    val isEmpty: Boolean get() = ids.isEmpty()

    /**
     * Number of selected nodes.
     */
    val size: Int get() = ids.size

    /**
     * The single selected node, or null when zero or several are selected.
     */
    val single: MtId? get() = if (ids.size == 1) ids.first() else null

    /**
     * True when [id] is selected.
     */
    public fun contains(id: MtId): Boolean = id in ids

    /**
     * Selection replaced by one node, anchor and focus on it.
     */
    public fun selectOnly(id: MtId): EdSelection = EdSelection(setOf(id), id, id)

    /**
     * Selection with [id] toggled; anchor moves to it when adding.
     */
    public fun toggled(id: MtId): EdSelection =
        if (id in ids) {
            val next = ids - id
            EdSelection(next, if (anchor == id) next.firstOrNull() else anchor, focus)
        } else {
            EdSelection(ids + id, id, id)
        }

    /**
     * Selection with [incoming] combined under [mode].
     */
    public fun combined(
        incoming: Set<MtId>,
        mode: EdSelectionMode,
    ): EdSelection {
        val next = mode.combine(ids, incoming)
        return EdSelection(
            ids = next,
            anchor = anchor?.takeIf { it in next } ?: next.firstOrNull(),
            focus = incoming.firstOrNull() ?: focus,
        )
    }

    /**
     * Empty selection.
     */
    public fun cleared(): EdSelection = EdSelection()

    /**
     * Selection pruned to identifiers still present in [tree], which is
     * what must happen after deletions and undo.
     */
    public fun prunedTo(tree: MtNode): EdSelection {
        val present = EdTree.allIds(tree)
        val next = ids intersect present
        return EdSelection(
            ids = next,
            anchor = anchor?.takeIf { it in next },
            focus = focus?.takeIf { it in next },
        )
    }

    /**
     * Selected identifiers in document order of [tree].
     */
    public fun inDocumentOrder(tree: MtNode): List<MtId> = EdTree.preorder(tree).map { it.id }.filter { it in ids }

    /**
     * Selected nodes in document order.
     */
    public fun nodesIn(tree: MtNode): List<MtNode> = EdTree.preorder(tree).filter { it.id in ids }

    /**
     * Top-level selected nodes: those with no selected ancestor. Batch
     * operations act on these so nested selections are not processed twice.
     */
    public fun topLevelIn(tree: MtNode): List<MtNode> {
        val result = mutableListOf<MtNode>()

        fun walk(
            node: MtNode,
            ancestorSelected: Boolean,
        ) {
            val selected = node.id in ids
            if (selected && !ancestorSelected) {
                result.add(node)
            }
            node.children.forEach { walk(it, ancestorSelected || selected) }
        }
        walk(tree, false)
        return result
    }
}

/**
 * Selection expansion and navigation over a tree.
 */
public object EdSelectionOps {
    /**
     * Every node identifier in the tree.
     */
    public fun selectAll(tree: MtNode): EdSelection {
        val ids = EdTree.preorder(tree).map { it.id }
        return EdSelection(ids.toSet(), ids.firstOrNull(), ids.lastOrNull())
    }

    /**
     * Selection of all siblings of the current focus, including itself.
     */
    public fun selectSiblings(
        tree: MtNode,
        selection: EdSelection,
    ): EdSelection {
        val focus = selection.focus ?: selection.single ?: return selection
        val parent = EdTree.parentOf(tree, focus) ?: return selection
        val ids = parent.children.map { it.id }.toSet()
        return EdSelection(ids, focus, focus)
    }

    /**
     * Selection expanded to the parents of the selected nodes, the
     * expand-selection gesture editors bind to a shortcut.
     */
    public fun expandToParents(
        tree: MtNode,
        selection: EdSelection,
    ): EdSelection {
        val parents =
            selection.ids
                .mapNotNull { EdTree.parentOf(tree, it)?.id }
                .toSet()
        if (parents.isEmpty()) return selection
        return EdSelection(parents, parents.first(), parents.first())
    }

    /**
     * Selection expanded to the children of the selected nodes.
     */
    public fun expandToChildren(
        tree: MtNode,
        selection: EdSelection,
    ): EdSelection {
        val children =
            selection
                .nodesIn(tree)
                .flatMap { node -> node.children.map { it.id } }
                .toSet()
        if (children.isEmpty()) return selection
        return EdSelection(children, children.first(), children.first())
    }

    /**
     * Selection of every node with the same kind as the focus node.
     */
    public fun selectSameKind(
        tree: MtNode,
        selection: EdSelection,
    ): EdSelection {
        val focus = selection.focus ?: selection.single ?: return selection
        val kind = EdTree.find(tree, focus)?.kind ?: return selection
        val ids =
            EdTree
                .preorder(tree)
                .filter { it.kind == kind }
                .map { it.id }
                .toSet()
        return EdSelection(ids, focus, focus)
    }

    /**
     * Selection of every node sharing a property value with the focus node
     * for [propName], such as the same background token.
     */
    public fun selectSamePropValue(
        tree: MtNode,
        selection: EdSelection,
        propName: String,
    ): EdSelection {
        val focus = selection.focus ?: selection.single ?: return selection
        val value = EdTree.find(tree, focus)?.prop(propName) ?: return selection
        val ids =
            EdTree
                .preorder(tree)
                .filter { it.prop(propName) == value }
                .map { it.id }
                .toSet()
        return EdSelection(ids, focus, focus)
    }

    /**
     * Range selection between anchor and [target] in document order,
     * the shift-click behavior of tree panels.
     */
    public fun selectRange(
        tree: MtNode,
        selection: EdSelection,
        target: MtId,
    ): EdSelection {
        val order = EdTree.preorder(tree).map { it.id }
        val anchor = selection.anchor ?: target
        val anchorIndex = order.indexOf(anchor)
        val targetIndex = order.indexOf(target)
        if (anchorIndex < 0 || targetIndex < 0) return selection.selectOnly(target)
        val range =
            order
                .subList(
                    minOf(anchorIndex, targetIndex),
                    maxOf(anchorIndex, targetIndex) + 1,
                ).toSet()
        return EdSelection(range, anchor, target)
    }

    /**
     * Moves focus to the next node in document order, wrapping at the end.
     * With [extend], the selection grows from the anchor to the new focus.
     */
    public fun moveFocus(
        tree: MtNode,
        selection: EdSelection,
        delta: Int,
        extend: Boolean = false,
    ): EdSelection {
        val order = EdTree.preorder(tree).map { it.id }
        if (order.isEmpty()) return selection
        val current = selection.focus?.let { order.indexOf(it) } ?: -1
        val nextIndex = ((current + delta) % order.size + order.size) % order.size
        val next = order[nextIndex]
        return if (extend && selection.anchor != null) {
            selectRange(tree, selection, next)
        } else {
            selection.selectOnly(next)
        }
    }

    /**
     * Marquee selection over laid-out rectangles keyed by node identifier.
     */
    public fun marquee(
        rects: Map<MtId, EdRect>,
        marquee: EdRect,
        fullyContained: Boolean,
        current: EdSelection,
        mode: EdSelectionMode,
    ): EdSelection {
        val hit =
            rects.entries
                .filter { (_, rect) ->
                    if (fullyContained) marquee.contains(rect) else marquee.intersects(rect)
                }.map { it.key }
                .toSet()
        return current.combined(hit, mode)
    }

    /**
     * Deepest node whose rectangle contains [point], preferring smaller
     * area when depths tie: the click target of a canvas.
     */
    public fun pickAt(
        tree: MtNode,
        rects: Map<MtId, EdRect>,
        point: EdPoint,
    ): MtId? {
        var best: MtId? = null
        var bestDepth = -1
        var bestArea = Double.MAX_VALUE

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            val rect = rects[node.id]
            if (rect != null && rect.contains(point)) {
                if (depth > bestDepth ||
                    (depth == bestDepth && rect.area < bestArea)
                ) {
                    best = node.id
                    bestDepth = depth
                    bestArea = rect.area
                }
            }
            node.children.forEach { walk(it, depth + 1) }
        }
        walk(tree, 0)
        return best
    }

    /**
     * Selection inverted against the whole tree.
     */
    public fun invert(
        tree: MtNode,
        selection: EdSelection,
    ): EdSelection {
        val all = EdTree.allIds(tree)
        val next = all - selection.ids
        return EdSelection(next, next.firstOrNull(), next.firstOrNull())
    }

    /**
     * Common ancestor of the selected nodes, or null when empty.
     */
    public fun commonAncestor(
        tree: MtNode,
        selection: EdSelection,
    ): MtNode? {
        val paths =
            selection.ids
                .map { EdTree.pathTo(tree, it) }
                .filter { it.isNotEmpty() }
        if (paths.isEmpty()) return null
        var common: MtNode? = null
        var index = 0
        while (true) {
            val candidate = paths.first().getOrNull(index) ?: break
            if (paths.all { it.getOrNull(index)?.id == candidate.id }) {
                common = candidate
                index += 1
            } else {
                break
            }
        }
        return common
    }

    /**
     * Bounding box of the selected rectangles, or null when none laid out.
     */
    public fun boundingBox(
        selection: EdSelection,
        rects: Map<MtId, EdRect>,
    ): EdRect? =
        EdRect.boundingBox(
            selection.ids.mapNotNull { rects[it] },
        )
}

/**
 * Selection history for restore-selection gestures, independent of the
 * document undo stack.
 */
public class EdSelectionHistory(
    private val capacity: Int = 50,
) {
    private val stack = mutableListOf<EdSelection>()
    private var cursor = -1

    /**
     * Records a selection, discarding any forward entries.
     */
    public fun record(selection: EdSelection) {
        if (stack.getOrNull(cursor) == selection) return
        while (stack.size > cursor + 1) {
            stack.removeAt(stack.size - 1)
        }
        stack.add(selection)
        while (stack.size > capacity) {
            stack.removeAt(0)
        }
        cursor = stack.size - 1
    }

    /**
     * Previous selection, or null at the start.
     */
    public fun back(): EdSelection? {
        if (cursor <= 0) return null
        cursor -= 1
        return stack[cursor]
    }

    /**
     * Next selection, or null at the end.
     */
    public fun forward(): EdSelection? {
        if (cursor >= stack.size - 1) return null
        cursor += 1
        return stack[cursor]
    }

    /**
     * Current recorded selection, or null when empty.
     */
    public fun current(): EdSelection? = stack.getOrNull(cursor)
}
