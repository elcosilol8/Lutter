package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Prototype click-through preview state (idea 41 companion): navigating
 * the document by tapping route-bearing nodes, with a back stack per
 * preview configuration so compare tiles navigate independently.
 */
public data class MtPrototypeSession(
    val configId: String,
    val currentScreenId: MtId,
    val backStack: List<MtId> = emptyList(),
    val visited: List<MtId> = listOf(currentScreenId),
) {
    val canGoBack: Boolean get() = backStack.isNotEmpty()
    val depth: Int get() = backStack.size + 1

    /** Navigates to [screenId], pushing the current screen. */
    public fun navigate(screenId: MtId): MtPrototypeSession {
        if (screenId == currentScreenId) return this
        return copy(
            currentScreenId = screenId,
            backStack = backStack + currentScreenId,
            visited = visited + screenId,
        )
    }

    /** Goes back one step; at the root it stays. */
    public fun back(): MtPrototypeSession {
        val previous = backStack.lastOrNull() ?: return this
        return copy(
            currentScreenId = previous,
            backStack = backStack.dropLast(1),
        )
    }

    /** Restarts at [startScreenId] with an empty stack. */
    public fun restart(startScreenId: MtId): MtPrototypeSession = MtPrototypeSession(configId, startScreenId)

    /** Breadcrumb of the back stack plus current screen. */
    public fun breadcrumb(): List<MtId> = backStack + currentScreenId

    /** True when the user has looped back to a visited screen. */
    val hasLooped: Boolean
        get() = visited.size != visited.distinct().size
}

/**
 * Resolves taps in prototype mode: the deepest route-bearing node at the
 * point wins, falling back to onClick actions reported as events.
 */
public object MtPrototypeTap {
    /** Outcome of a prototype tap. */
    public sealed interface Result {
        /** Navigate to the screen with this route. */
        public data class Navigate(
            val route: String,
            val nodeId: MtId,
        ) : Result

        /** A named action fired; preview shows it as a toast. */
        public data class Action(
            val name: String,
            val nodeId: MtId,
        ) : Result

        /** Nothing interactive at the point. */
        public data object None : Result
    }

    /**
     * Resolves a tap given hit nodes and a node lookup for props.
     * Candidates are tried deepest first; the first with a route or an
     * onClick prop decides.
     */
    public fun resolve(
        nodes: List<MtHitNode>,
        point: MtPoint,
        nodeById: (MtId) -> MtNode?,
    ): Result {
        val candidates = MtPicker.candidatesAt(nodes, point)
        for (candidate in candidates) {
            val node = nodeById(candidate.id) ?: continue
            val route = node.textProp("route")
            if (route.isNotEmpty()) return Result.Navigate(route, node.id)
            val action = node.textProp("onClick")
            if (action.isNotEmpty()) return Result.Action(action, node.id)
        }
        return Result.None
    }

    /** Applies a tap result to a session using the navigation graph. */
    public fun apply(
        session: MtPrototypeSession,
        result: Result,
        graph: MtNavigationGraph,
    ): MtPrototypeSession =
        when (result) {
            is Result.Navigate -> {
                val target = graph.byRoute[result.route]
                if (target != null) session.navigate(target) else session
            }

            is Result.Action -> {
                session
            }

            Result.None -> {
                session
            }
        }
}

/**
 * Hotspot overlay for prototype mode: rects of every tappable node so
 * the user can see where navigation lives before clicking.
 */
public object MtHotspots {
    /** Hotspot rects with their route or action label. */
    public data class Hotspot(
        val nodeId: MtId,
        val rect: MtRect,
        val label: String,
        val isNavigation: Boolean,
    )

    /** Computes hotspots from placed nodes and prop lookup. */
    public fun compute(
        placed: List<MtPlacedNode>,
        nodeById: (MtId) -> MtNode?,
    ): List<Hotspot> =
        placed.mapNotNull { node ->
            val irNode = nodeById(node.id) ?: return@mapNotNull null
            val route = irNode.textProp("route")
            val action = irNode.textProp("onClick")
            when {
                route.isNotEmpty() -> Hotspot(node.id, node.rect, route, true)
                action.isNotEmpty() -> Hotspot(node.id, node.rect, action, false)
                else -> null
            }
        }
}
