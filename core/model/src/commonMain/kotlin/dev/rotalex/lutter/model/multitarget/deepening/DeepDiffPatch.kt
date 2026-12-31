package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Kind of change between two document versions.
 */
public enum class DeepChangeKind { ADDED, REMOVED, MODIFIED, MOVED, RENAMED_KIND }

/**
 * One node-level change between two documents.
 */
public data class DeepNodeChange(
    val kind: DeepChangeKind,
    val nodeId: MtId,
    val beforePath: String = "",
    val afterPath: String = "",
    val propChanges: List<DeepPropChange> = emptyList(),
    val detail: String = "",
)

/**
 * One property-level change on a node.
 */
public data class DeepPropChange(
    val name: String,
    val before: MtValue?,
    val after: MtValue?,
) {
    /**
     * True when the property was added.
     */
    val isAddition: Boolean get() = before == null && after != null

    /**
     * True when the property was removed.
     */
    val isRemoval: Boolean get() = before != null && after == null
}

/**
 * Structural diff between two documents.
 */
public data class DeepDocumentDiff(
    val changes: List<DeepNodeChange>,
    val screensAdded: List<MtId> = emptyList(),
    val screensRemoved: List<MtId> = emptyList(),
    val tokensChanged: List<String> = emptyList(),
    val nameChanged: Boolean = false,
    val schemaChanged: Boolean = false,
) {
    /**
     * True when nothing changed.
     */
    val isEmpty: Boolean get() =
        changes.isEmpty() &&
            screensAdded.isEmpty() &&
            screensRemoved.isEmpty() &&
            tokensChanged.isEmpty() &&
            !nameChanged &&
            !schemaChanged

    /**
     * Changes of one kind.
     */
    public fun ofKind(kind: DeepChangeKind): List<DeepNodeChange> = changes.filter { it.kind == kind }

    /**
     * Human readable summary lines.
     */
    public fun summary(): List<String> {
        val lines = mutableListOf<String>()
        if (nameChanged) lines.add("document renamed")
        if (schemaChanged) lines.add("schema version changed")
        screensAdded.forEach { lines.add("screen added: " + it.value) }
        screensRemoved.forEach { lines.add("screen removed: " + it.value) }
        tokensChanged.forEach { lines.add("token changed: " + it) }
        for (change in changes) {
            lines.add(
                when (change.kind) {
                    DeepChangeKind.ADDED -> {
                        "added " + change.nodeId.value + " at " + change.afterPath
                    }

                    DeepChangeKind.REMOVED -> {
                        "removed " + change.nodeId.value + " from " + change.beforePath
                    }

                    DeepChangeKind.MOVED -> {
                        "moved " + change.nodeId.value + " " +
                            change.beforePath + " -> " + change.afterPath
                    }

                    DeepChangeKind.RENAMED_KIND -> {
                        "kind changed " + change.nodeId.value + " " + change.detail
                    }

                    DeepChangeKind.MODIFIED -> {
                        "modified " + change.nodeId.value + " (" +
                            change.propChanges.joinToString(", ") { it.name } + ")"
                    }
                },
            )
        }
        return lines
    }
}

/**
 * Computes structural diffs between documents and trees.
 */
public object DeepDiffer {
    /**
     * Diffs two documents by node id across all screens and components.
     */
    public fun diff(
        before: MtDocument,
        after: MtDocument,
    ): DeepDocumentDiff {
        val beforeContexts = DeepTree.documentContexts(before).associateBy { it.node.id }
        val afterContexts = DeepTree.documentContexts(after).associateBy { it.node.id }
        val changes = mutableListOf<DeepNodeChange>()
        for ((id, afterCtx) in afterContexts) {
            val beforeCtx = beforeContexts[id]
            if (beforeCtx == null) {
                changes.add(
                    DeepNodeChange(
                        DeepChangeKind.ADDED,
                        id,
                        afterPath = afterCtx.path,
                        detail = afterCtx.node.kind,
                    ),
                )
                continue
            }
            if (beforeCtx.node.kind != afterCtx.node.kind) {
                changes.add(
                    DeepNodeChange(
                        DeepChangeKind.RENAMED_KIND,
                        id,
                        beforeCtx.path,
                        afterCtx.path,
                        detail = beforeCtx.node.kind + " -> " + afterCtx.node.kind,
                    ),
                )
            }
            val propChanges = propDiff(beforeCtx.node, afterCtx.node)
            if (propChanges.isNotEmpty() || beforeCtx.node.slot != afterCtx.node.slot) {
                changes.add(
                    DeepNodeChange(
                        DeepChangeKind.MODIFIED,
                        id,
                        beforeCtx.path,
                        afterCtx.path,
                        propChanges,
                        if (beforeCtx.node.slot != afterCtx.node.slot) {
                            "slot " + beforeCtx.node.slot + " -> " + afterCtx.node.slot
                        } else {
                            ""
                        },
                    ),
                )
            }
            val beforeParent = beforeCtx.parent?.id
            val afterParent = afterCtx.parent?.id
            if (beforeParent != afterParent || beforeCtx.indexInParent != afterCtx.indexInParent) {
                if (beforeParent != afterParent) {
                    changes.add(
                        DeepNodeChange(
                            DeepChangeKind.MOVED,
                            id,
                            beforeCtx.path,
                            afterCtx.path,
                        ),
                    )
                }
            }
        }
        for ((id, beforeCtx) in beforeContexts) {
            if (id !in afterContexts) {
                changes.add(
                    DeepNodeChange(
                        DeepChangeKind.REMOVED,
                        id,
                        beforePath = beforeCtx.path,
                        detail = beforeCtx.node.kind,
                    ),
                )
            }
        }
        val tokenNames = before.theme.tokens.keys + after.theme.tokens.keys
        return DeepDocumentDiff(
            changes = changes.sortedWith(compareBy({ it.kind.ordinal }, { it.nodeId.value })),
            screensAdded = after.screens.map { it.id }.filter { id -> before.screens.none { it.id == id } },
            screensRemoved = before.screens.map { it.id }.filter { id -> after.screens.none { it.id == id } },
            tokensChanged = tokenNames.filter { before.theme.tokens[it] != after.theme.tokens[it] }.sorted(),
            nameChanged = before.name != after.name,
            schemaChanged = before.schemaVersion != after.schemaVersion,
        )
    }

    /**
     * Property differences between two versions of a node.
     */
    public fun propDiff(
        before: MtNode,
        after: MtNode,
    ): List<DeepPropChange> {
        val names = (before.props.map { it.name } + after.props.map { it.name }).distinct()
        return names
            .mapNotNull { name ->
                val b = before.prop(name)
                val a = after.prop(name)
                if (b == a) null else DeepPropChange(name, b, a)
            }.sortedBy { it.name }
    }

    /**
     * Similarity score from 0 to 1 based on shared node ids and props.
     */
    public fun similarity(
        before: MtDocument,
        after: MtDocument,
    ): Double {
        val beforeIds = DeepTree.documentContexts(before).map { it.node.id }.toSet()
        val afterIds = DeepTree.documentContexts(after).map { it.node.id }.toSet()
        if (beforeIds.isEmpty() && afterIds.isEmpty()) return 1.0
        val union = beforeIds union afterIds
        val shared = beforeIds intersect afterIds
        val idScore = shared.size.toDouble() / union.size
        val diff = diff(before, after)
        val modified = diff.ofKind(DeepChangeKind.MODIFIED).size
        val propScore = if (shared.isEmpty()) 0.0 else 1.0 - modified.toDouble() / shared.size
        return (idScore * 0.7 + propScore.coerceIn(0.0, 1.0) * 0.3)
    }

    /**
     * Longest common subsequence of child ids, for reorder detection.
     */
    public fun childLcs(
        before: List<MtId>,
        after: List<MtId>,
    ): List<MtId> {
        val table = Array(before.size + 1) { IntArray(after.size + 1) }
        for (i in before.indices.reversed()) {
            for (j in after.indices.reversed()) {
                table[i][j] =
                    if (before[i] == after[j]) {
                        table[i + 1][j + 1] + 1
                    } else {
                        maxOf(table[i + 1][j], table[i][j + 1])
                    }
            }
        }
        val result = mutableListOf<MtId>()
        var i = 0
        var j = 0
        while (i < before.size && j < after.size) {
            when {
                before[i] == after[j] -> {
                    result.add(before[i])
                    i++
                    j++
                }

                table[i + 1][j] >= table[i][j + 1] -> {
                    i++
                }

                else -> {
                    j++
                }
            }
        }
        return result
    }

    /**
     * Minimal move set turning one child order into another.
     */
    public fun reorderMoves(
        before: List<MtId>,
        after: List<MtId>,
    ): List<MtId> {
        val stable = childLcs(before, after).toSet()
        return after.filter { it in before && it !in stable }
    }

    /**
     * Edit distance between two strings, for rename suggestions.
     */
    public fun levenshtein(
        a: String,
        b: String,
    ): Int {
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[b.length]
    }

    /**
     * Closest candidate to a name within an edit distance budget.
     */
    public fun closestName(
        name: String,
        candidates: Collection<String>,
        maxDistance: Int = 3,
    ): String? =
        candidates
            .map { it to levenshtein(name.lowercase(), it.lowercase()) }
            .filter { it.second <= maxDistance }
            .minByOrNull { it.second }
            ?.first
}

/**
 * One patch operation against a document.
 */
public sealed interface DeepPatchOp {
    /**
     * Sets or replaces a property on a node.
     */
    public data class SetProp(
        val nodeId: MtId,
        val name: String,
        val value: MtValue,
    ) : DeepPatchOp

    /**
     * Removes a property from a node.
     */
    public data class RemoveProp(
        val nodeId: MtId,
        val name: String,
    ) : DeepPatchOp

    /**
     * Changes the kind of a node.
     */
    public data class SetKind(
        val nodeId: MtId,
        val kind: String,
    ) : DeepPatchOp

    /**
     * Sets the slot of a node, null clears it.
     */
    public data class SetSlot(
        val nodeId: MtId,
        val slot: String?,
    ) : DeepPatchOp

    /**
     * Inserts a subtree under a parent in a screen.
     */
    public data class InsertNode(
        val screenId: MtId,
        val parentId: MtId,
        val node: MtNode,
        val index: Int,
    ) : DeepPatchOp

    /**
     * Removes a node from a screen.
     */
    public data class RemoveNode(
        val screenId: MtId,
        val nodeId: MtId,
    ) : DeepPatchOp

    /**
     * Moves a node within a screen.
     */
    public data class MoveNode(
        val screenId: MtId,
        val nodeId: MtId,
        val newParentId: MtId,
        val index: Int,
    ) : DeepPatchOp

    /**
     * Sets a theme token.
     */
    public data class SetToken(
        val name: String,
        val value: MtValue,
    ) : DeepPatchOp

    /**
     * Removes a theme token.
     */
    public data class RemoveToken(
        val name: String,
    ) : DeepPatchOp

    /**
     * Renames the document.
     */
    public data class RenameDocument(
        val name: String,
    ) : DeepPatchOp

    /**
     * Adds a screen.
     */
    public data class AddScreen(
        val screen: MtScreen,
    ) : DeepPatchOp

    /**
     * Removes a screen.
     */
    public data class RemoveScreen(
        val screenId: MtId,
    ) : DeepPatchOp
}

/**
 * An ordered list of patch operations with inversion support.
 */
public data class DeepPatch(
    val ops: List<DeepPatchOp>,
) {
    /**
     * True when the patch changes nothing.
     */
    val isEmpty: Boolean get() = ops.isEmpty()

    /**
     * Concatenates two patches.
     */
    public operator fun plus(other: DeepPatch): DeepPatch = DeepPatch(ops + other.ops)
}

/**
 * Builds and applies patches between document versions.
 */
public object DeepPatcher {
    /**
     * Builds a patch that turns before into after for shared screens.
     */
    public fun build(
        before: MtDocument,
        after: MtDocument,
    ): DeepPatch {
        val ops = mutableListOf<DeepPatchOp>()
        if (before.name != after.name) ops.add(DeepPatchOp.RenameDocument(after.name))
        for (screen in after.screens) {
            if (before.screens.none { it.id == screen.id }) ops.add(DeepPatchOp.AddScreen(screen))
        }
        for (screen in before.screens) {
            if (after.screens.none { it.id == screen.id }) ops.add(DeepPatchOp.RemoveScreen(screen.id))
        }
        val tokenNames = before.theme.tokens.keys + after.theme.tokens.keys
        for (name in tokenNames.sorted()) {
            val b = before.theme.tokens[name]
            val a = after.theme.tokens[name]
            when {
                a == null && b != null -> ops.add(DeepPatchOp.RemoveToken(name))
                a != null && a != b -> ops.add(DeepPatchOp.SetToken(name, a))
            }
        }
        for (afterScreen in after.screens) {
            val beforeScreen = before.screen(afterScreen.id) ?: continue
            ops.addAll(treeOps(beforeScreen.id, beforeScreen.root, afterScreen.root))
        }
        return DeepPatch(ops)
    }

    private fun treeOps(
        screenId: MtId,
        beforeRoot: MtNode,
        afterRoot: MtNode,
    ): List<DeepPatchOp> {
        val ops = mutableListOf<DeepPatchOp>()
        val beforeContexts = DeepTree.contexts(beforeRoot).associateBy { it.node.id }
        val afterContexts = DeepTree.contexts(afterRoot).associateBy { it.node.id }
        for ((id, afterCtx) in afterContexts) {
            val beforeCtx = beforeContexts[id]
            if (beforeCtx == null) {
                val parentId = afterCtx.parent?.id ?: continue
                if (parentId in beforeContexts || parentId == beforeRoot.id) {
                    val alreadyInserted =
                        ops
                            .filterIsInstance<DeepPatchOp.InsertNode>()
                            .any { DeepTree.preorder(it.node).any { n -> n.id == id } }
                    if (!alreadyInserted) {
                        ops.add(DeepPatchOp.InsertNode(screenId, parentId, afterCtx.node, afterCtx.indexInParent))
                    }
                }
                continue
            }
            if (beforeCtx.node.kind != afterCtx.node.kind) {
                ops.add(DeepPatchOp.SetKind(id, afterCtx.node.kind))
            }
            if (beforeCtx.node.slot != afterCtx.node.slot) {
                ops.add(DeepPatchOp.SetSlot(id, afterCtx.node.slot))
            }
            for (change in DeepDiffer.propDiff(beforeCtx.node, afterCtx.node)) {
                if (change.after == null) {
                    ops.add(DeepPatchOp.RemoveProp(id, change.name))
                } else {
                    ops.add(DeepPatchOp.SetProp(id, change.name, change.after))
                }
            }
            val beforeParent = beforeCtx.parent?.id
            val afterParent = afterCtx.parent?.id
            if (beforeParent != afterParent && afterParent != null && afterParent in beforeContexts) {
                ops.add(DeepPatchOp.MoveNode(screenId, id, afterParent, afterCtx.indexInParent))
            }
        }
        val removed = beforeContexts.keys - afterContexts.keys
        for (id in removed) {
            val ctx = beforeContexts.getValue(id)
            val ancestorRemoved = ctx.ancestors.any { it.id in removed }
            if (!ancestorRemoved) ops.add(DeepPatchOp.RemoveNode(screenId, id))
        }
        return ops
    }

    /**
     * Applies a patch, skipping operations whose targets vanished.
     */
    public fun apply(
        document: MtDocument,
        patch: DeepPatch,
    ): MtDocument {
        var current = document
        for (op in patch.ops) {
            current = applyOp(current, op)
        }
        return current
    }

    /**
     * Applies one operation.
     */
    public fun applyOp(
        document: MtDocument,
        op: DeepPatchOp,
    ): MtDocument =
        when (op) {
            is DeepPatchOp.SetProp -> {
                DeepTree.mapDocument(document) {
                    if (it.id == op.nodeId) it.withProp(op.name, op.value) else it
                }
            }

            is DeepPatchOp.RemoveProp -> {
                DeepTree.mapDocument(document) {
                    if (it.id == op.nodeId) it.withoutProp(op.name) else it
                }
            }

            is DeepPatchOp.SetKind -> {
                DeepTree.mapDocument(document) {
                    if (it.id == op.nodeId) it.copy(kind = op.kind) else it
                }
            }

            is DeepPatchOp.SetSlot -> {
                DeepTree.mapDocument(document) {
                    if (it.id == op.nodeId) it.copy(slot = op.slot) else it
                }
            }

            is DeepPatchOp.InsertNode -> {
                document.copy(
                    screens =
                        document.screens.map { screen ->
                            if (screen.id != op.screenId) {
                                screen
                            } else {
                                screen.copy(root = DeepTree.insertChild(screen.root, op.parentId, op.node, op.index))
                            }
                        },
                )
            }

            is DeepPatchOp.RemoveNode -> {
                document.copy(
                    screens =
                        document.screens.map { screen ->
                            if (screen.id != op.screenId) {
                                screen
                            } else {
                                screen.copy(root = DeepTree.remove(screen.root, op.nodeId) ?: screen.root)
                            }
                        },
                )
            }

            is DeepPatchOp.MoveNode -> {
                document.copy(
                    screens =
                        document.screens.map { screen ->
                            if (screen.id != op.screenId) {
                                screen
                            } else {
                                screen.copy(
                                    root =
                                        DeepTree.move(screen.root, op.nodeId, op.newParentId, op.index) ?: screen.root,
                                )
                            }
                        },
                )
            }

            is DeepPatchOp.SetToken -> {
                document.copy(theme = document.theme.withToken(op.name, op.value))
            }

            is DeepPatchOp.RemoveToken -> {
                document.copy(theme = document.theme.withoutToken(op.name))
            }

            is DeepPatchOp.RenameDocument -> {
                document.copy(name = op.name)
            }

            is DeepPatchOp.AddScreen -> {
                if (document.screens.any { it.id == op.screen.id }) {
                    document
                } else {
                    document.copy(screens = document.screens + op.screen)
                }
            }

            is DeepPatchOp.RemoveScreen -> {
                document.copy(screens = document.screens.filterNot { it.id == op.screenId })
            }
        }

    /**
     * Inverts a patch relative to the document it was built from.
     */
    public fun invert(
        before: MtDocument,
        patch: DeepPatch,
    ): DeepPatch {
        var current = before
        val inverse = mutableListOf<DeepPatchOp>()
        for (op in patch.ops) {
            inverse.addAll(invertOp(current, op))
            current = applyOp(current, op)
        }
        return DeepPatch(inverse.reversed())
    }

    private fun invertOp(
        document: MtDocument,
        op: DeepPatchOp,
    ): List<DeepPatchOp> {
        val contexts = DeepTree.documentContexts(document).associateBy { it.node.id }
        return when (op) {
            is DeepPatchOp.SetProp -> {
                val previous = contexts[op.nodeId]?.node?.prop(op.name)
                if (previous == null) {
                    listOf(DeepPatchOp.RemoveProp(op.nodeId, op.name))
                } else {
                    listOf(DeepPatchOp.SetProp(op.nodeId, op.name, previous))
                }
            }

            is DeepPatchOp.RemoveProp -> {
                val previous = contexts[op.nodeId]?.node?.prop(op.name)
                if (previous == null) {
                    emptyList()
                } else {
                    listOf(DeepPatchOp.SetProp(op.nodeId, op.name, previous))
                }
            }

            is DeepPatchOp.SetKind -> {
                val previous = contexts[op.nodeId]?.node?.kind
                if (previous == null) emptyList() else listOf(DeepPatchOp.SetKind(op.nodeId, previous))
            }

            is DeepPatchOp.SetSlot -> {
                val ctx = contexts[op.nodeId] ?: return emptyList()
                listOf(DeepPatchOp.SetSlot(op.nodeId, ctx.node.slot))
            }

            is DeepPatchOp.InsertNode -> {
                listOf(DeepPatchOp.RemoveNode(op.screenId, op.node.id))
            }

            is DeepPatchOp.RemoveNode -> {
                val screen = document.screen(op.screenId) ?: return emptyList()
                val ctx = DeepTree.findContext(screen.root, op.nodeId) ?: return emptyList()
                val parentId = ctx.parent?.id ?: return emptyList()
                listOf(DeepPatchOp.InsertNode(op.screenId, parentId, ctx.node, ctx.indexInParent))
            }

            is DeepPatchOp.MoveNode -> {
                val screen = document.screen(op.screenId) ?: return emptyList()
                val ctx = DeepTree.findContext(screen.root, op.nodeId) ?: return emptyList()
                val parentId = ctx.parent?.id ?: return emptyList()
                listOf(DeepPatchOp.MoveNode(op.screenId, op.nodeId, parentId, ctx.indexInParent))
            }

            is DeepPatchOp.SetToken -> {
                val previous = document.theme.tokens[op.name]
                if (previous == null) {
                    listOf(DeepPatchOp.RemoveToken(op.name))
                } else {
                    listOf(DeepPatchOp.SetToken(op.name, previous))
                }
            }

            is DeepPatchOp.RemoveToken -> {
                val previous = document.theme.tokens[op.name]
                if (previous == null) emptyList() else listOf(DeepPatchOp.SetToken(op.name, previous))
            }

            is DeepPatchOp.RenameDocument -> {
                listOf(DeepPatchOp.RenameDocument(document.name))
            }

            is DeepPatchOp.AddScreen -> {
                listOf(DeepPatchOp.RemoveScreen(op.screen.id))
            }

            is DeepPatchOp.RemoveScreen -> {
                val screen = document.screen(op.screenId) ?: return emptyList()
                listOf(DeepPatchOp.AddScreen(screen))
            }
        }
    }

    /**
     * Compacts a patch by dropping operations overwritten by later ones.
     */
    public fun compact(patch: DeepPatch): DeepPatch {
        val result = mutableListOf<DeepPatchOp>()
        for (op in patch.ops) {
            when (op) {
                is DeepPatchOp.SetProp -> {
                    result.removeAll {
                        (it is DeepPatchOp.SetProp && it.nodeId == op.nodeId && it.name == op.name) ||
                            (it is DeepPatchOp.RemoveProp && it.nodeId == op.nodeId && it.name == op.name)
                    }
                }

                is DeepPatchOp.RemoveProp -> {
                    result.removeAll {
                        it is DeepPatchOp.SetProp && it.nodeId == op.nodeId && it.name == op.name
                    }
                }

                is DeepPatchOp.SetToken -> {
                    result.removeAll {
                        (it is DeepPatchOp.SetToken && it.name == op.name) ||
                            (it is DeepPatchOp.RemoveToken && it.name == op.name)
                    }
                }

                is DeepPatchOp.RenameDocument -> {
                    result.removeAll { it is DeepPatchOp.RenameDocument }
                }

                else -> {
                    Unit
                }
            }
            result.add(op)
        }
        return DeepPatch(result)
    }
}

/**
 * One three-way merge conflict.
 */
public data class DeepMergeConflict(
    val nodeId: MtId?,
    val propName: String?,
    val base: String,
    val ours: String,
    val theirs: String,
    val description: String,
)

/**
 * Outcome of a three-way merge.
 */
public data class DeepMergeOutcome(
    val document: MtDocument,
    val conflicts: List<DeepMergeConflict>,
) {
    /**
     * True when the merge resolved without conflicts.
     */
    val clean: Boolean get() = conflicts.isEmpty()
}

/**
 * Strategy for resolving merge conflicts automatically.
 */
public enum class DeepMergeStrategy { PREFER_OURS, PREFER_THEIRS, REPORT_ONLY }

/**
 * Three-way merge of documents edited from a common base.
 */
public object DeepMerger {
    /**
     * Merges ours and theirs against base at prop granularity.
     */
    public fun merge(
        base: MtDocument,
        ours: MtDocument,
        theirs: MtDocument,
        strategy: DeepMergeStrategy = DeepMergeStrategy.REPORT_ONLY,
    ): DeepMergeOutcome {
        val conflicts = mutableListOf<DeepMergeConflict>()
        val baseContexts = DeepTree.documentContexts(base).associateBy { it.node.id }
        val oursContexts = DeepTree.documentContexts(ours).associateBy { it.node.id }
        val theirsContexts = DeepTree.documentContexts(theirs).associateBy { it.node.id }
        var merged = ours
        for ((id, baseCtx) in baseContexts) {
            val oursNode = oursContexts[id]?.node
            val theirsNode = theirsContexts[id]?.node
            if (oursNode == null || theirsNode == null) {
                if (oursNode == null && theirsNode != null && theirsNode != baseCtx.node) {
                    conflicts.add(
                        DeepMergeConflict(
                            id,
                            null,
                            baseCtx.node.kind,
                            "deleted",
                            theirsNode.kind,
                            "Deleted by us, modified by them",
                        ),
                    )
                }
                if (theirsNode == null && oursNode != null && oursNode != baseCtx.node) {
                    conflicts.add(
                        DeepMergeConflict(
                            id,
                            null,
                            baseCtx.node.kind,
                            oursNode.kind,
                            "deleted",
                            "Modified by us, deleted by them",
                        ),
                    )
                }
                continue
            }
            val propNames =
                (
                    baseCtx.node.props.map { it.name } + oursNode.props.map { it.name } +
                        theirsNode.props.map { it.name }
                ).distinct()
            for (name in propNames) {
                val baseValue = baseCtx.node.prop(name)
                val oursValue = oursNode.prop(name)
                val theirsValue = theirsNode.prop(name)
                when {
                    oursValue == theirsValue -> {
                        Unit
                    }

                    baseValue == oursValue -> {
                        merged = applyProp(merged, id, name, theirsValue)
                    }

                    baseValue == theirsValue -> {
                        Unit
                    }

                    else -> {
                        conflicts.add(
                            DeepMergeConflict(
                                id,
                                name,
                                renderValue(baseValue),
                                renderValue(oursValue),
                                renderValue(theirsValue),
                                "Both sides changed " + name,
                            ),
                        )
                        if (strategy == DeepMergeStrategy.PREFER_THEIRS) {
                            merged = applyProp(merged, id, name, theirsValue)
                        }
                    }
                }
            }
            if (oursNode.kind != theirsNode.kind && baseCtx.node.kind == oursNode.kind) {
                merged = DeepPatcher.applyOp(merged, DeepPatchOp.SetKind(id, theirsNode.kind))
            } else if (oursNode.kind != theirsNode.kind &&
                baseCtx.node.kind != theirsNode.kind &&
                baseCtx.node.kind != oursNode.kind
            ) {
                conflicts.add(
                    DeepMergeConflict(
                        id,
                        null,
                        baseCtx.node.kind,
                        oursNode.kind,
                        theirsNode.kind,
                        "Both sides changed the kind",
                    ),
                )
                if (strategy == DeepMergeStrategy.PREFER_THEIRS) {
                    merged = DeepPatcher.applyOp(merged, DeepPatchOp.SetKind(id, theirsNode.kind))
                }
            }
        }
        val addedByTheirs = theirsContexts.keys - baseContexts.keys - oursContexts.keys
        for (id in addedByTheirs) {
            val ctx = theirsContexts.getValue(id)
            val parentId = ctx.parent?.id ?: continue
            val screenId = ctx.screenId ?: continue
            if (ctx.ancestors.any { it.id in addedByTheirs }) continue
            merged =
                DeepPatcher.applyOp(
                    merged,
                    DeepPatchOp.InsertNode(screenId, parentId, ctx.node, ctx.indexInParent),
                )
        }
        val tokenNames = base.theme.tokens.keys + ours.theme.tokens.keys + theirs.theme.tokens.keys
        for (name in tokenNames) {
            val baseValue = base.theme.tokens[name]
            val oursValue = ours.theme.tokens[name]
            val theirsValue = theirs.theme.tokens[name]
            when {
                oursValue == theirsValue -> {
                    Unit
                }

                baseValue == oursValue -> {
                    merged =
                        if (theirsValue == null) {
                            DeepPatcher.applyOp(merged, DeepPatchOp.RemoveToken(name))
                        } else {
                            DeepPatcher.applyOp(merged, DeepPatchOp.SetToken(name, theirsValue))
                        }
                }

                baseValue == theirsValue -> {
                    Unit
                }

                else -> {
                    conflicts.add(
                        DeepMergeConflict(
                            null,
                            name,
                            renderValue(baseValue),
                            renderValue(oursValue),
                            renderValue(theirsValue),
                            "Both sides changed token " + name,
                        ),
                    )
                    if (strategy == DeepMergeStrategy.PREFER_THEIRS && theirsValue != null) {
                        merged = DeepPatcher.applyOp(merged, DeepPatchOp.SetToken(name, theirsValue))
                    }
                }
            }
        }
        return DeepMergeOutcome(merged, conflicts)
    }

    private fun applyProp(
        document: MtDocument,
        id: MtId,
        name: String,
        value: MtValue?,
    ): MtDocument =
        if (value == null) {
            DeepPatcher.applyOp(document, DeepPatchOp.RemoveProp(id, name))
        } else {
            DeepPatcher.applyOp(document, DeepPatchOp.SetProp(id, name, value))
        }

    private fun renderValue(value: MtValue?): String = value?.let { DeepCanonical.valueJson(it) } ?: "<absent>"
}
