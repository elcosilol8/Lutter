package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * Direction of a focus move.
 */
public enum class DpFocusDirection {
    Left,
    Right,
    Up,
    Down,
    Next,
    Previous,
}

/**
 * One focusable element.
 */
public data class DpFocusNode(
    public val id: String,
    public val rect: MtRect,
    public val tabIndex: Int = 0,
    public val group: String? = null,
    public val enabled: Boolean = true,
    public val visible: Boolean = true,
    public val focusable: Boolean = true,
) {
    /**
     * True when the node can receive focus right now.
     */
    public val canFocus: Boolean get() = enabled && visible && focusable
}

/**
 * Focus traversal engine: tab order (positive tabIndex first, then
 * document order), directional search scored by primary-axis
 * distance with cross-axis overlap preference, focus groups with
 * roving tabindex, and modal traps with restoration.
 */
public class DpFocusManager {
    private val nodes = mutableListOf<DpFocusNode>()
    private val trapStack = mutableListOf<List<String>>()
    private val rovingSelection = mutableMapOf<String, String>()

    /**
     * Currently focused node id.
     */
    public var focusedId: String? = null
        private set

    /**
     * Focus history for restoration, most recent last.
     */
    private val history = mutableListOf<String>()

    /**
     * Registers or replaces a node.
     */
    public fun register(node: DpFocusNode) {
        val index = nodes.indexOfFirst { it.id == node.id }
        if (index >= 0) nodes[index] = node else nodes += node
    }

    /**
     * Removes a node; focus falls back to history when needed.
     */
    public fun unregister(id: String) {
        nodes.removeAll { it.id == id }
        if (focusedId == id) {
            focusedId =
                history.asReversed().firstOrNull { candidate ->
                    nodes.any { it.id == candidate && it.canFocus }
                }
        }
    }

    /**
     * Node by id.
     */
    public fun node(id: String): DpFocusNode? = nodes.firstOrNull { it.id == id }

    /**
     * Tab order: positive tabIndex ascending first (ties keep
     * document order), then zero tabIndex in document order.
     * Negative tabIndex nodes are focusable only programmatically.
     */
    public fun tabOrder(): List<DpFocusNode> {
        val eligible =
            nodes
                .filter { it.canFocus && it.tabIndex >= 0 }
                .filter { inActiveTrap(it.id) }
        val positive =
            eligible
                .filter { it.tabIndex > 0 }
                .sortedBy { it.tabIndex }
        val zero = eligible.filter { it.tabIndex == 0 }
        return positive + zero
    }

    private fun inActiveTrap(id: String): Boolean {
        val trap = trapStack.lastOrNull() ?: return true
        return id in trap
    }

    /**
     * Moves focus to [id] when focusable; returns success.
     */
    public fun focus(id: String): Boolean {
        val node = node(id) ?: return false
        if (!node.canFocus) return false
        focusedId?.let { if (it != id) history += it }
        focusedId = id
        node.group?.let { rovingSelection[it] = id }
        return true
    }

    /**
     * Clears focus.
     */
    public fun blur() {
        focusedId?.let { history += it }
        focusedId = null
    }

    /**
     * Moves focus by tab order, wrapping when [wrap] holds.
     */
    public fun moveNext(wrap: Boolean = true): String? = moveTab(1, wrap)

    /**
     * Moves focus backwards by tab order.
     */
    public fun movePrevious(wrap: Boolean = true): String? = moveTab(-1, wrap)

    private fun moveTab(
        step: Int,
        wrap: Boolean,
    ): String? {
        val order = tabOrder()
        if (order.isEmpty()) return null
        val currentIndex = order.indexOfFirst { it.id == focusedId }
        val nextIndex =
            when {
                currentIndex < 0 -> if (step > 0) 0 else order.size - 1
                wrap -> ((currentIndex + step) % order.size + order.size) % order.size
                else -> (currentIndex + step).coerceIn(0, order.size - 1)
            }
        val target = order[nextIndex]
        focus(target.id)
        return target.id
    }

    /**
     * Directional move: candidates whose center lies in the
     * direction, scored by primary distance plus a weighted
     * cross-axis offset, preferring cross-axis overlap. This is
     * the classic TV/remote focus search.
     */
    public fun moveDirection(direction: DpFocusDirection): String? {
        if (direction == DpFocusDirection.Next) return moveNext()
        if (direction == DpFocusDirection.Previous) return movePrevious()
        val current =
            focusedId?.let { node(it) } ?: run {
                val first = tabOrder().firstOrNull() ?: return null
                focus(first.id)
                return first.id
            }
        val best = directionalCandidate(current, direction) ?: return null
        focus(best.id)
        return best.id
    }

    /**
     * Best directional candidate from [from] without moving focus.
     */
    public fun directionalCandidate(
        from: DpFocusNode,
        direction: DpFocusDirection,
    ): DpFocusNode? {
        val candidates =
            nodes.filter {
                it.canFocus && it.id != from.id && inActiveTrap(it.id)
            }
        var best: DpFocusNode? = null
        var bestScore = Double.POSITIVE_INFINITY
        for (candidate in candidates) {
            val score =
                directionalScore(from.rect, candidate.rect, direction)
                    ?: continue
            if (score < bestScore) {
                bestScore = score
                best = candidate
            }
        }
        return best
    }

    /**
     * Score for moving from [from] to [to]; lower is better, null
     * when [to] is not in the direction at all.
     */
    public fun directionalScore(
        from: MtRect,
        to: MtRect,
        direction: DpFocusDirection,
    ): Double? {
        val primary: Double
        val crossOffset: Double
        val crossOverlap: Boolean
        when (direction) {
            DpFocusDirection.Right -> {
                if (to.center.x <= from.center.x) return null
                primary = maxOf(0.0, to.left - from.right)
                crossOffset = kotlin.math.abs(to.center.y - from.center.y)
                crossOverlap = to.top < from.bottom && to.bottom > from.top
            }

            DpFocusDirection.Left -> {
                if (to.center.x >= from.center.x) return null
                primary = maxOf(0.0, from.left - to.right)
                crossOffset = kotlin.math.abs(to.center.y - from.center.y)
                crossOverlap = to.top < from.bottom && to.bottom > from.top
            }

            DpFocusDirection.Down -> {
                if (to.center.y <= from.center.y) return null
                primary = maxOf(0.0, to.top - from.bottom)
                crossOffset = kotlin.math.abs(to.center.x - from.center.x)
                crossOverlap = to.left < from.right && to.right > from.left
            }

            DpFocusDirection.Up -> {
                if (to.center.y >= from.center.y) return null
                primary = maxOf(0.0, from.top - to.bottom)
                crossOffset = kotlin.math.abs(to.center.x - from.center.x)
                crossOverlap = to.left < from.right && to.right > from.left
            }

            DpFocusDirection.Next, DpFocusDirection.Previous -> {
                return null
            }
        }
        val crossWeight = if (crossOverlap) 0.25 else 2.0
        return primary + crossOffset * crossWeight +
            kotlin.math.abs(to.center.x - from.center.x) * 0.001 +
            kotlin.math.abs(to.center.y - from.center.y) * 0.001
    }

    /**
     * Pushes a focus trap (modal): tab and directional moves stay
     * inside [ids], and focus jumps to the first focusable member.
     */
    public fun pushTrap(ids: List<String>) {
        trapStack += ids
        val first = ids.firstOrNull { node(it)?.canFocus == true }
        if (first != null && focusedId !in ids) focus(first)
    }

    /**
     * Pops the trap and restores focus to where it was before.
     */
    public fun popTrap(): Boolean {
        if (trapStack.isEmpty()) return false
        trapStack.removeAt(trapStack.size - 1)
        val restore =
            history.asReversed().firstOrNull { candidate ->
                nodes.any { it.id == candidate && it.canFocus } && inActiveTrap(candidate)
            }
        if (restore != null) focus(restore)
        return true
    }

    /**
     * Trap depth.
     */
    public val trapDepth: Int get() = trapStack.size

    /**
     * Roving tabindex: within [group], only the selected member is
     * in the tab order; arrow keys move the selection. Returns the
     * member that should be tabbable.
     */
    public fun rovingTabbable(group: String): String? {
        val members = nodes.filter { it.group == group && it.canFocus }
        if (members.isEmpty()) return null
        val selected = rovingSelection[group]
        return members.firstOrNull { it.id == selected }?.id ?: members.first().id
    }

    /**
     * Moves roving selection within [group] by [step], wrapping.
     */
    public fun rovingMove(
        group: String,
        step: Int,
    ): String? {
        val members = nodes.filter { it.group == group && it.canFocus }
        if (members.isEmpty()) return null
        val currentId = rovingTabbable(group)
        val index = members.indexOfFirst { it.id == currentId }
        val next = members[((index + step) % members.size + members.size) % members.size]
        rovingSelection[group] = next.id
        focus(next.id)
        return next.id
    }

    /**
     * Focuses the first focusable node.
     */
    public fun focusFirst(): String? {
        val first = tabOrder().firstOrNull() ?: return null
        focus(first.id)
        return first.id
    }

    /**
     * Focuses the last focusable node.
     */
    public fun focusLast(): String? {
        val last = tabOrder().lastOrNull() ?: return null
        focus(last.id)
        return last.id
    }

    /**
     * Registered node count.
     */
    public val nodeCount: Int get() = nodes.size
}

/**
 * Keyboard shortcut registry with chord parsing and conflict
 * detection.
 */
public class DpShortcutRegistry {
    private val bindings = mutableMapOf<String, String>()

    /**
     * Normalizes a chord such as "ctrl+shift+k" to canonical form:
     * modifiers sorted ctrl, alt, shift, meta, then the key.
     */
    public fun normalize(chord: String): String {
        val parts =
            chord
                .lowercase()
                .split("+")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        val modifiers = listOf("ctrl", "alt", "shift", "meta")
        val present = modifiers.filter { it in parts }
        val keys = parts.filter { it !in modifiers }
        return (present + keys).joinToString("+")
    }

    /**
     * Binds [chord] to [action]; returns the previous action when
     * the chord was already taken (conflict), else null.
     */
    public fun bind(
        chord: String,
        action: String,
    ): String? {
        val normalized = normalize(chord)
        val previous = bindings[normalized]
        bindings[normalized] = action
        return previous
    }

    /**
     * Action bound to [chord], or null.
     */
    public fun actionFor(chord: String): String? = bindings[normalize(chord)]

    /**
     * Removes a binding.
     */
    public fun unbind(chord: String): Boolean = bindings.remove(normalize(chord)) != null

    /**
     * All chords bound to [action].
     */
    public fun chordsFor(action: String): List<String> =
        bindings.entries
            .filter { it.value == action }
            .map { it.key }
            .sorted()

    /**
     * Binding count.
     */
    public val size: Int get() = bindings.size
}
