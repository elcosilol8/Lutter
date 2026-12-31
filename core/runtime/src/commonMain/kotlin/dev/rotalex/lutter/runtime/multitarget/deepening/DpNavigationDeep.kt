package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One entry on a navigation stack.
 */
public data class DpNavEntry(
    public val route: String,
    public val args: Map<String, String> = emptyMap(),
    public val key: Long = 0L,
    public val state: Map<String, MtValue> = emptyMap(),
) {
    /**
     * Argument with fallback.
     */
    public fun arg(
        name: String,
        fallback: String = "",
    ): String = args[name] ?: fallback

    /**
     * Argument parsed as integer.
     */
    public fun argInt(
        name: String,
        fallback: Int = 0,
    ): Int = args[name]?.toIntOrNull() ?: fallback

    /**
     * Argument parsed as boolean.
     */
    public fun argBool(
        name: String,
        fallback: Boolean = false,
    ): Boolean = args[name]?.toBooleanStrictOrNull() ?: fallback

    /**
     * Copy with saved state merged in.
     */
    public fun withState(values: Map<String, MtValue>): DpNavEntry = copy(state = state + values)
}

/**
 * Why a navigation operation did not happen.
 */
public enum class DpNavBlock {
    None,
    GuardRejected,
    UnknownRoute,
    AtRoot,
    RedirectLoop,
    InvalidArgs,
}

/**
 * Outcome of a navigation operation, including the transition the
 * host should animate and any redirect chain that was followed.
 */
public data class DpNavOutcome(
    public val success: Boolean,
    public val entry: DpNavEntry? = null,
    public val block: DpNavBlock = DpNavBlock.None,
    public val blockedBy: String? = null,
    public val redirectChain: List<String> = emptyList(),
    public val popped: List<DpNavEntry> = emptyList(),
    public val transition: DpNavTransitionSpec = DpNavTransitionSpec.None,
)

/**
 * Guard decision: allow, block with reason, or redirect elsewhere.
 */
public sealed interface DpGuardDecision {
    /**
     * Navigation may proceed.
     */
    public data object Allow : DpGuardDecision

    /**
     * Navigation is refused.
     */
    public data class Block(
        public val reason: String,
    ) : DpGuardDecision

    /**
     * Navigation is redirected to another route.
     */
    public data class Redirect(
        public val route: String,
        public val args: Map<String, String> = emptyMap(),
    ) : DpGuardDecision
}

/**
 * Navigation guard consulted before stack mutations.
 */
public fun interface DpNavGuard {
    /**
     * Decides whether moving from [from] to [to] may proceed.
     */
    public fun check(
        from: DpNavEntry?,
        to: DpNavEntry,
    ): DpGuardDecision
}

/**
 * Options for a push operation.
 */
public data class DpPushOptions(
    public val singleTop: Boolean = false,
    public val popUpTo: String? = null,
    public val inclusive: Boolean = false,
    public val clearStack: Boolean = false,
    public val replace: Boolean = false,
    public val transition: DpNavTransitionSpec? = null,
)

/**
 * Navigation runtime: a back stack with guards (allow/block/
 * redirect with loop detection), single-top, pop-up-to, replace,
 * result passing to the previous entry, per-tab stacks with state
 * preservation, deep-link entry, and a change listener stream.
 * Pure data manipulation; the host renders whatever is on top.
 */
public class DpNavigator(
    public val knownRoutes: Set<String> = emptySet(),
    startRoute: String? = null,
    startArgs: Map<String, String> = emptyMap(),
) {
    private val stack = mutableListOf<DpNavEntry>()
    private var nextKey = 1L
    private val guards = mutableListOf<Pair<String, DpNavGuard>>()
    private val listeners = mutableListOf<(DpNavEntry?, DpNavOutcome) -> Unit>()
    private val tabStacks = mutableMapOf<String, MutableList<DpNavEntry>>()
    private var activeTab: String? = null
    private var pendingResult: MtValue = MtValue.Null
    private var hasPendingResult = false

    init {
        if (startRoute != null) {
            stack += DpNavEntry(startRoute, startArgs, nextKey++)
        }
    }

    /**
     * Current top entry, or null on an empty stack.
     */
    public val current: DpNavEntry? get() = stack.lastOrNull()

    /**
     * Stack depth.
     */
    public val depth: Int get() = stack.size

    /**
     * Immutable snapshot of the stack, bottom first.
     */
    public fun snapshot(): List<DpNavEntry> = stack.toList()

    /**
     * Routes on the stack, bottom first.
     */
    public fun routeStack(): List<String> = stack.map { it.route }

    /**
     * True when [route] is anywhere on the stack.
     */
    public fun contains(route: String): Boolean = stack.any { it.route == route }

    /**
     * Registers a guard; [name] appears in blocked outcomes.
     */
    public fun addGuard(
        name: String,
        guard: DpNavGuard,
    ) {
        guards += name to guard
    }

    /**
     * Removes guards registered under [name].
     */
    public fun removeGuards(name: String) {
        guards.removeAll { it.first == name }
    }

    /**
     * Subscribes to successful stack changes.
     */
    public fun addListener(listener: (DpNavEntry?, DpNavOutcome) -> Unit): DpSubscription {
        listeners += listener
        return DpSubscription { listeners -= listener }
    }

    private fun notify(outcome: DpNavOutcome) {
        for (listener in listeners.toList()) listener(current, outcome)
    }

    /**
     * Pushes [route] after guard checks, following redirects up to
     * eight hops before reporting a loop.
     */
    public fun push(
        route: String,
        args: Map<String, String> = emptyMap(),
        options: DpPushOptions = DpPushOptions(),
    ): DpNavOutcome {
        if (knownRoutes.isNotEmpty() && route !in knownRoutes) {
            return DpNavOutcome(false, block = DpNavBlock.UnknownRoute, blockedBy = route)
        }
        var targetRoute = route
        var targetArgs = args
        val chain = mutableListOf<String>()
        var hops = 0
        while (true) {
            val candidate = DpNavEntry(targetRoute, targetArgs, nextKey)
            var redirected = false
            for ((name, guard) in guards) {
                when (val decision = guard.check(current, candidate)) {
                    DpGuardDecision.Allow -> {
                        Unit
                    }

                    is DpGuardDecision.Block -> {
                        return DpNavOutcome(
                            success = false,
                            block = DpNavBlock.GuardRejected,
                            blockedBy = name,
                            redirectChain = chain,
                        )
                    }

                    is DpGuardDecision.Redirect -> {
                        chain += targetRoute
                        targetRoute = decision.route
                        targetArgs = decision.args
                        redirected = true
                        hops += 1
                        if (hops > 8) {
                            return DpNavOutcome(
                                success = false,
                                block = DpNavBlock.RedirectLoop,
                                blockedBy = name,
                                redirectChain = chain,
                            )
                        }
                        break
                    }
                }
            }
            if (!redirected) break
        }
        val popped = mutableListOf<DpNavEntry>()
        if (options.clearStack) {
            popped += stack
            stack.clear()
        }
        if (options.popUpTo != null) {
            popped += popUpToInternal(options.popUpTo, options.inclusive)
        }
        if (options.replace && stack.isNotEmpty()) {
            popped += stack.removeAt(stack.size - 1)
        }
        if (options.singleTop && current?.route == targetRoute) {
            val updated = current!!.copy(args = targetArgs)
            stack[stack.size - 1] = updated
            val outcome =
                DpNavOutcome(
                    success = true,
                    entry = updated,
                    redirectChain = chain,
                    popped = popped,
                    transition = options.transition ?: DpNavTransitionSpec.None,
                )
            notify(outcome)
            return outcome
        }
        val entry = DpNavEntry(targetRoute, targetArgs, nextKey++)
        stack += entry
        val outcome =
            DpNavOutcome(
                success = true,
                entry = entry,
                redirectChain = chain,
                popped = popped,
                transition = options.transition ?: DpNavTransitions.push,
            )
        notify(outcome)
        return outcome
    }

    /**
     * Pops the top entry, optionally delivering [result] to the new
     * top. Refuses to pop the last entry unless [allowEmpty].
     */
    public fun pop(
        result: MtValue? = null,
        allowEmpty: Boolean = false,
    ): DpNavOutcome {
        if (stack.isEmpty() || (stack.size == 1 && !allowEmpty)) {
            return DpNavOutcome(false, block = DpNavBlock.AtRoot, entry = current)
        }
        val removed = stack.removeAt(stack.size - 1)
        if (result != null) {
            pendingResult = result
            hasPendingResult = true
        }
        val outcome =
            DpNavOutcome(
                success = true,
                entry = current,
                popped = listOf(removed),
                transition = DpNavTransitions.pop,
            )
        notify(outcome)
        return outcome
    }

    /**
     * Pops until [route] is on top (or removed too when inclusive).
     */
    public fun popUpTo(
        route: String,
        inclusive: Boolean = false,
    ): DpNavOutcome {
        val popped = popUpToInternal(route, inclusive)
        if (popped.isEmpty()) {
            return DpNavOutcome(false, block = DpNavBlock.AtRoot, entry = current)
        }
        val outcome =
            DpNavOutcome(
                success = true,
                entry = current,
                popped = popped,
                transition = DpNavTransitions.pop,
            )
        notify(outcome)
        return outcome
    }

    private fun popUpToInternal(
        route: String,
        inclusive: Boolean,
    ): List<DpNavEntry> {
        val index = stack.indexOfLast { it.route == route }
        if (index < 0) return emptyList()
        val keep = if (inclusive) index else index + 1
        if (keep >= stack.size) return emptyList()
        val popped = stack.subList(keep, stack.size).toList()
        repeat(stack.size - keep) { stack.removeAt(stack.size - 1) }
        return popped
    }

    /**
     * Pops everything above the root.
     */
    public fun popToRoot(): DpNavOutcome {
        val root =
            stack.firstOrNull()
                ?: return DpNavOutcome(false, block = DpNavBlock.AtRoot)
        return popUpTo(root.route, inclusive = false)
    }

    /**
     * Consumes the result delivered by the last pop, if any.
     */
    public fun consumeResult(): MtValue? {
        if (!hasPendingResult) return null
        hasPendingResult = false
        val result = pendingResult
        pendingResult = MtValue.Null
        return result
    }

    /**
     * Saves state into the current entry (scroll positions, drafts).
     */
    public fun saveState(values: Map<String, MtValue>) {
        val top = current ?: return
        stack[stack.size - 1] = top.withState(values)
    }

    /**
     * Switches to a tab, preserving each tab's stack. The first
     * visit to a tab seeds it with [rootRoute].
     */
    public fun switchTab(
        tab: String,
        rootRoute: String,
    ): DpNavOutcome {
        if (activeTab == tab) {
            return DpNavOutcome(true, entry = current)
        }
        activeTab?.let { previous ->
            tabStacks[previous] = stack.toMutableList()
        }
        stack.clear()
        val restored = tabStacks[tab]
        if (restored != null && restored.isNotEmpty()) {
            stack += restored
        } else {
            stack += DpNavEntry(rootRoute, emptyMap(), nextKey++)
        }
        activeTab = tab
        val outcome =
            DpNavOutcome(
                success = true,
                entry = current,
                transition = DpNavTransitions.tabSwitch,
            )
        notify(outcome)
        return outcome
    }

    /**
     * Active tab name, when tabs are in use.
     */
    public val currentTab: String? get() = activeTab

    /**
     * Depth of a saved tab stack.
     */
    public fun tabDepth(tab: String): Int = if (tab == activeTab) stack.size else tabStacks[tab]?.size ?: 0

    /**
     * Handles a system back press: pops when possible.
     */
    public fun handleBack(): Boolean = pop().success

    /**
     * Serializes the stack to a compact string for process-death
     * restoration: routes and args, one entry per line.
     */
    public fun serialize(): String =
        stack.joinToString("\n") { entry ->
            val args =
                entry.args.entries
                    .sortedBy { it.key }
                    .joinToString("&") { it.key + "=" + DpUri.encodeComponent(it.value) }
            if (args.isEmpty()) entry.route else entry.route + "?" + args
        }

    /**
     * Restores a stack produced by [serialize], replacing current.
     */
    public fun restore(serialized: String) {
        stack.clear()
        for (line in serialized.lines()) {
            if (line.isBlank()) continue
            val route = line.substringBefore("?")
            val query = line.substringAfter("?", "")
            val args =
                if (query.isEmpty()) {
                    emptyMap()
                } else {
                    query
                        .split("&")
                        .mapNotNull { pair ->
                            val key = pair.substringBefore("=")
                            val value = pair.substringAfter("=", "")
                            if (key.isEmpty()) null else key to DpUri.decodeComponent(value)
                        }.toMap()
                }
            stack += DpNavEntry(route, args, nextKey++)
        }
    }
}

/**
 * Guard factories for common policies.
 */
public object DpGuards {
    /**
     * Blocks routes in [protectedRoutes] unless [isAuthenticated].
     */
    public fun requireAuth(
        protectedRoutes: Set<String>,
        loginRoute: String,
        isAuthenticated: () -> Boolean,
    ): DpNavGuard =
        DpNavGuard { _, to ->
            if (to.route in protectedRoutes && !isAuthenticated()) {
                DpGuardDecision.Redirect(loginRoute, mapOf("returnTo" to to.route))
            } else {
                DpGuardDecision.Allow
            }
        }

    /**
     * Blocks leaving [route] while [isDirty] (unsaved changes).
     */
    public fun unsavedChanges(
        route: String,
        isDirty: () -> Boolean,
    ): DpNavGuard =
        DpNavGuard { from, to ->
            if (from?.route == route && to.route != route && isDirty()) {
                DpGuardDecision.Block("Unsaved changes")
            } else {
                DpGuardDecision.Allow
            }
        }

    /**
     * Requires an argument to be present and non-blank.
     */
    public fun requireArg(
        route: String,
        arg: String,
    ): DpNavGuard =
        DpNavGuard { _, to ->
            if (to.route == route && to.args[arg].isNullOrBlank()) {
                DpGuardDecision.Block("Missing argument: " + arg)
            } else {
                DpGuardDecision.Allow
            }
        }

    /**
     * Blocks a route entirely (feature flag off).
     */
    public fun featureFlag(
        route: String,
        enabled: () -> Boolean,
    ): DpNavGuard =
        DpNavGuard { _, to ->
            if (to.route == route && !enabled()) {
                DpGuardDecision.Block("Feature disabled")
            } else {
                DpGuardDecision.Allow
            }
        }

    /**
     * Redirects an old route name to its replacement.
     */
    public fun alias(
        from: String,
        to: String,
    ): DpNavGuard =
        DpNavGuard { _, target ->
            if (target.route == from) {
                DpGuardDecision.Redirect(to, target.args)
            } else {
                DpGuardDecision.Allow
            }
        }
}
