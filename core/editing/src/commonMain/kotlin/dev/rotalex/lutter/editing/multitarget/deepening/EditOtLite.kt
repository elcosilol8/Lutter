package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.max

/**
 * Lamport logical clock for ordering operations across collaborators.
 */
public class EdLamportClock(
    private var value: Long = 0L,
) {
    /**
     * Current clock value.
     */
    public val current: Long get() = value

    /**
     * Advances the clock for a local event and returns the new value.
     */
    public fun tick(): Long {
        value += 1
        return value
    }

    /**
     * Merges a received timestamp: the clock jumps past it.
     */
    public fun observe(remote: Long): Long {
        value = max(value, remote) + 1
        return value
    }
}

/**
 * Vector clock: one counter per collaborator, for causality detection.
 */
public data class EdVectorClock(
    val counters: Map<String, Long> = emptyMap(),
) {
    /**
     * Counter for one collaborator, zero when unseen.
     */
    public fun get(actor: String): Long = counters[actor] ?: 0L

    /**
     * Clock advanced for a local event by [actor].
     */
    public fun tick(actor: String): EdVectorClock = EdVectorClock(counters + (actor to get(actor) + 1))

    /**
     * Component-wise maximum of two clocks: the merge of two histories.
     */
    public fun mergedWith(other: EdVectorClock): EdVectorClock {
        val keys = counters.keys + other.counters.keys
        return EdVectorClock(keys.associateWith { max(get(it), other.get(it)) })
    }

    /**
     * True when this clock is causally before or equal to [other].
     */
    public fun happensBeforeOrEqual(other: EdVectorClock): Boolean {
        val keys = counters.keys + other.counters.keys
        return keys.all { get(it) <= other.get(it) }
    }

    /**
     * True when neither clock dominates: the events are concurrent.
     */
    public fun isConcurrentWith(other: EdVectorClock): Boolean =
        !happensBeforeOrEqual(other) && !other.happensBeforeOrEqual(this)

    /**
     * Total events summarized by the clock.
     */
    val totalEvents: Long get() = counters.values.sum()

    /**
     * Compact serialization, actor counters sorted by actor.
     */
    public fun serialize(): String =
        counters.entries
            .sortedBy { it.key }
            .joinToString(",") { it.key + ":" + it.value }

    public companion object {
        /**
         * Parses the serialized form; malformed entries are skipped.
         */
        public fun parse(raw: String): EdVectorClock {
            if (raw.isBlank()) return EdVectorClock()
            val counters = mutableMapOf<String, Long>()
            for (part in raw.split(",")) {
                val pieces = part.split(":")
                if (pieces.size != 2) continue
                val value = pieces[1].toLongOrNull() ?: continue
                counters[pieces[0]] = value
            }
            return EdVectorClock(counters)
        }
    }
}

/**
 * An operation stamped with its author, logical time and causal context.
 */
public data class EdStampedOp(
    val actor: String,
    val lamport: Long,
    val clock: EdVectorClock,
    val op: EdOp,
) {
    /**
     * Globally unique operation identifier: actor plus its counter.
     */
    val opId: String get() = actor + "@" + clock.get(actor)

    /**
     * Deterministic total order key: lamport time, then actor name.
     * Every replica sorting by this key agrees on the order, which is the
     * tie-break that makes last-writer-wins converge.
     */
    val orderKey: Pair<Long, String> get() = lamport to actor

    /**
     * True when this operation causally precedes [other].
     */
    public fun happensBefore(other: EdStampedOp): Boolean =
        clock.happensBeforeOrEqual(other.clock) && opId != other.opId

    /**
     * True when the two operations are concurrent.
     */
    public fun isConcurrentWith(other: EdStampedOp): Boolean = clock.isConcurrentWith(other.clock)
}

/**
 * Outcome of transforming one operation against a concurrent one.
 */
public data class EdOtTransformResult(
    val op: EdOp,
    val conflict: String? = null,
) {
    /**
     * True when the transform had to resolve a real conflict.
     */
    val hadConflict: Boolean get() = conflict != null
}

/**
 * Operational transform for the edit algebra, lite edition.
 *
 * The transform rewrites [EdStampedOp] A so it can apply after concurrent
 * operation B, preserving intent where possible and resolving the rest by
 * deterministic rules every replica computes identically:
 *
 * - insert against insert at the same parent and index: the operation with
 *   the smaller order key keeps the slot, the other shifts right;
 * - writes to the same property: last writer by order key wins, the loser
 *   becomes a no-op;
 * - remove wins over edits inside the removed subtree;
 * - move against move of the same node: order key decides the destination;
 * - index adjustments for inserts and removals of earlier siblings.
 */
public object EdOtTransform {
    /**
     * Transforms [op] to apply after concurrent [against].
     */
    public fun transform(
        op: EdStampedOp,
        against: EdStampedOp,
    ): EdOtTransformResult {
        if (!op.isConcurrentWith(against)) {
            return EdOtTransformResult(op.op)
        }
        val mine = op.op
        val theirs = against.op
        if (theirs is EdOp.Batch) {
            var current = op
            var conflict: String? = null
            for (step in theirs.ops) {
                val result =
                    transform(
                        current,
                        against.copy(op = step),
                    )
                current = current.copy(op = result.op)
                if (result.conflict != null) conflict = result.conflict
            }
            return EdOtTransformResult(current.op, conflict)
        }
        if (mine is EdOp.Batch) {
            val transformed =
                mine.ops.map { step ->
                    transform(op.copy(op = step), against)
                }
            return EdOtTransformResult(
                EdOps.normalize(EdOp.Batch(transformed.map { it.op })),
                transformed.firstNotNullOfOrNull { it.conflict },
            )
        }
        return transformPair(op, against)
    }

    private fun transformPair(
        op: EdStampedOp,
        against: EdStampedOp,
    ): EdOtTransformResult {
        val mine = op.op
        val theirs = against.op
        val mineWins = compareOrder(op, against) > 0
        when {
            theirs is EdOp.RemoveNode -> {
                if (mine.touchedIds.contains(theirs.nodeId) &&
                    mine !is EdOp.RemoveNode
                ) {
                    return EdOtTransformResult(
                        EdOp.NoOp,
                        "edit inside removed subtree dropped",
                    )
                }
                if (mine is EdOp.RemoveNode && mine.nodeId == theirs.nodeId) {
                    return EdOtTransformResult(EdOp.NoOp, "duplicate remove")
                }
                if (mine is EdOp.InsertNode &&
                    mine.parentId == theirs.parentId &&
                    theirs.index in 0 until mine.index
                ) {
                    return EdOtTransformResult(mine.copy(index = mine.index - 1))
                }
                if (mine is EdOp.MoveNode &&
                    mine.newParentId == theirs.parentId &&
                    theirs.index in 0 until mine.newIndex
                ) {
                    return EdOtTransformResult(mine.copy(newIndex = mine.newIndex - 1))
                }
            }

            theirs is EdOp.InsertNode -> {
                if (mine is EdOp.InsertNode && mine.parentId == theirs.parentId) {
                    if (theirs.index < mine.index ||
                        (theirs.index == mine.index && !mineWins)
                    ) {
                        return EdOtTransformResult(mine.copy(index = mine.index + 1))
                    }
                }
                if (mine is EdOp.MoveNode &&
                    mine.newParentId == theirs.parentId &&
                    theirs.index <= mine.newIndex
                ) {
                    return EdOtTransformResult(mine.copy(newIndex = mine.newIndex + 1))
                }
            }

            theirs is EdOp.SetProp && mine is EdOp.SetProp -> {
                if (mine.nodeId == theirs.nodeId && mine.name == theirs.name) {
                    return if (mineWins) {
                        EdOtTransformResult(mine, "concurrent write won by order key")
                    } else {
                        EdOtTransformResult(EdOp.NoOp, "concurrent write lost by order key")
                    }
                }
            }

            theirs is EdOp.SetKind && mine is EdOp.SetKind -> {
                if (mine.nodeId == theirs.nodeId) {
                    return if (mineWins) {
                        EdOtTransformResult(mine, "concurrent kind change won")
                    } else {
                        EdOtTransformResult(EdOp.NoOp, "concurrent kind change lost")
                    }
                }
            }

            theirs is EdOp.MoveNode && mine is EdOp.MoveNode -> {
                if (mine.nodeId == theirs.nodeId) {
                    return if (mineWins) {
                        EdOtTransformResult(mine, "concurrent move won by order key")
                    } else {
                        EdOtTransformResult(EdOp.NoOp, "concurrent move lost by order key")
                    }
                }
                if (mine.newParentId == theirs.newParentId &&
                    theirs.newIndex <= mine.newIndex
                ) {
                    return EdOtTransformResult(mine.copy(newIndex = mine.newIndex + 1))
                }
            }

            theirs is EdOp.ReplaceSubtree -> {
                if (mine.touchedIds.contains(theirs.nodeId) &&
                    mine !is EdOp.ReplaceSubtree
                ) {
                    return EdOtTransformResult(
                        EdOp.NoOp,
                        "edit inside replaced subtree dropped",
                    )
                }
                if (mine is EdOp.ReplaceSubtree && mine.nodeId == theirs.nodeId) {
                    return if (mineWins) {
                        EdOtTransformResult(mine, "concurrent replace won")
                    } else {
                        EdOtTransformResult(EdOp.NoOp, "concurrent replace lost")
                    }
                }
            }
        }
        return EdOtTransformResult(mine)
    }

    /**
     * Compares two stamped operations by the deterministic order key.
     */
    public fun compareOrder(
        first: EdStampedOp,
        second: EdStampedOp,
    ): Int {
        val byLamport = first.lamport.compareTo(second.lamport)
        if (byLamport != 0) return byLamport
        return first.actor.compareTo(second.actor)
    }

    /**
     * Transforms [op] against a sequence of concurrent operations in order.
     */
    public fun transformAgainstAll(
        op: EdStampedOp,
        history: List<EdStampedOp>,
    ): EdOtTransformResult {
        var current = op
        val conflicts = mutableListOf<String>()
        for (against in history) {
            val result = transform(current, against)
            current = current.copy(op = result.op)
            result.conflict?.let { conflicts.add(it) }
            if (current.op is EdOp.NoOp) break
        }
        return EdOtTransformResult(
            current.op,
            if (conflicts.isEmpty()) null else conflicts.joinToString("; "),
        )
    }

    /**
     * Rebases a local operation sequence over a remote sequence: each local
     * operation is transformed against every remote operation, and remote
     * operations are transformed against local ones for the return trip.
     */
    public fun rebase(
        local: List<EdStampedOp>,
        remote: List<EdStampedOp>,
    ): Pair<List<EdStampedOp>, List<EdStampedOp>> {
        var remoteWorking = remote
        val localRebased = mutableListOf<EdStampedOp>()
        for (localOp in local) {
            var transformed = localOp
            val nextRemote = mutableListOf<EdStampedOp>()
            for (remoteOp in remoteWorking) {
                val localAfterRemote = transform(transformed, remoteOp)
                val remoteAfterLocal = transform(remoteOp, transformed)
                transformed = transformed.copy(op = localAfterRemote.op)
                nextRemote.add(remoteOp.copy(op = remoteAfterLocal.op))
            }
            localRebased.add(transformed)
            remoteWorking = nextRemote
        }
        return localRebased to remoteWorking
    }
}

/**
 * One collaborator session: stamps local operations, integrates remote
 * ones through the transform, and tracks the shared tree.
 */
public class EdCollabSession(
    public val actor: String,
    initial: dev.rotalex.lutter.model.multitarget.MtNode,
) {
    private var tree = initial
    private val lamport = EdLamportClock()
    private var clock = EdVectorClock()
    private val history = mutableListOf<EdStampedOp>()
    private val seenOpIds = mutableSetOf<String>()

    /**
     * Current shared tree.
     */
    public val current: dev.rotalex.lutter.model.multitarget.MtNode get() = tree

    /**
     * Current vector clock.
     */
    public val vectorClock: EdVectorClock get() = clock

    /**
     * Operations integrated so far, in integration order.
     */
    public fun history(): List<EdStampedOp> = history.toList()

    /**
     * Applies a local operation and returns its stamped form for broadcast,
     * or null when the operation was rejected locally.
     */
    public fun applyLocal(op: EdOp): EdStampedOp? {
        val captured = EdOps.capture(tree, op)
        val result = EdOps.apply(tree, captured)
        if (result !is EdOpResult.Applied) return null
        tree = result.tree
        clock = clock.tick(actor)
        val stamped = EdStampedOp(actor, lamport.tick(), clock, captured)
        history.add(stamped)
        seenOpIds.add(stamped.opId)
        return stamped
    }

    /**
     * Integrates a remote operation: duplicates are ignored, concurrent
     * operations are transformed against local history since the sender
     * clock, and the result applies to the tree.
     *
     * Returns the conflict description when the transform resolved one.
     */
    public fun applyRemote(remote: EdStampedOp): String? {
        if (remote.opId in seenOpIds) return null
        lamport.observe(remote.lamport)
        val concurrent =
            history.filter { local ->
                local.clock.get(local.actor) > remote.clock.get(local.actor)
            }
        val transformed = EdOtTransform.transformAgainstAll(remote, concurrent)
        val captured = EdOps.capture(tree, transformed.op)
        val result = EdOps.apply(tree, captured)
        if (result is EdOpResult.Applied) {
            tree = result.tree
        }
        clock = clock.mergedWith(remote.clock)
        val integrated = remote.copy(op = captured)
        history.add(integrated)
        seenOpIds.add(remote.opId)
        return transformed.conflict
    }

    /**
     * True when this session has seen every operation [other] has.
     */
    public fun isCaughtUpWith(other: EdCollabSession): Boolean = other.clock.happensBeforeOrEqual(clock)

    /**
     * Operations in this session that [other] has not seen, for sync.
     */
    public fun missingFor(other: EdCollabSession): List<EdStampedOp> = history.filter { it.opId !in other.seenOpIds }

    /**
     * Identifiers of operations this session has integrated.
     */
    public fun seenIds(): Set<String> = seenOpIds.toSet()
}

/**
 * Presence state for one collaborator: selection and cursor, with expiry.
 */
public data class EdPresence(
    val actor: String,
    val selectedIds: Set<MtId> = emptySet(),
    val cursor: EdPoint? = null,
    val colorArgb: Long = 0xFF4CC9F0L,
    val updatedAtMs: Long = 0L,
) {
    /**
     * True when the presence is stale at [nowMs] given [ttlMs].
     */
    public fun isStale(
        nowMs: Long,
        ttlMs: Long = 30000L,
    ): Boolean = nowMs - updatedAtMs > ttlMs

    /**
     * Copy refreshed at [nowMs].
     */
    public fun refreshed(nowMs: Long): EdPresence = copy(updatedAtMs = nowMs)
}

/**
 * Registry of collaborator presence with stale-entry pruning and
 * selection-conflict detection.
 */
public class EdPresenceRegistry {
    private val byActor = mutableMapOf<String, EdPresence>()

    /**
     * Records or replaces presence for its actor.
     */
    public fun update(presence: EdPresence) {
        byActor[presence.actor] = presence
    }

    /**
     * Removes one actor, returning true when present.
     */
    public fun remove(actor: String): Boolean = byActor.remove(actor) != null

    /**
     * Live presences at [nowMs], stale entries pruned.
     */
    public fun live(
        nowMs: Long,
        ttlMs: Long = 30000L,
    ): List<EdPresence> {
        val stale = byActor.values.filter { it.isStale(nowMs, ttlMs) }
        stale.forEach { byActor.remove(it.actor) }
        return byActor.values.sortedBy { it.actor }
    }

    /**
     * Actors currently selecting [nodeId], excluding [exceptActor].
     */
    public fun selectorsOf(
        nodeId: MtId,
        exceptActor: String? = null,
    ): List<String> =
        byActor.values
            .filter { it.actor != exceptActor && nodeId in it.selectedIds }
            .map { it.actor }
            .sorted()

    /**
     * True when another actor has [nodeId] selected: an edit there will
     * likely conflict, so the editor can warn before it happens.
     */
    public fun hasSelectionConflict(
        nodeId: MtId,
        actor: String,
    ): Boolean = selectorsOf(nodeId, actor).isNotEmpty()

    /**
     * Deterministic color for an actor from a fixed palette, so every
     * replica paints the same collaborator the same color.
     */
    public fun colorFor(actor: String): Long {
        val palette =
            listOf(
                0xFF4CC9F0L,
                0xFFFFC300L,
                0xFFEF476FL,
                0xFF06D6A0L,
                0xFF9B5DE5L,
                0xFFF15BB5L,
                0xFF00BBF9L,
                0xFFFB5607L,
            )
        var hash = 0
        for (ch in actor) hash = hash * 31 + ch.code
        val index = ((hash % palette.size) + palette.size) % palette.size
        return palette[index]
    }
}
