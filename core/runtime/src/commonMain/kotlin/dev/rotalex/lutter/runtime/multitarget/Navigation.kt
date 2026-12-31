package dev.rotalex.lutter.runtime.multitarget

/**
 * Navigation between screens: route table built from the
 * document, a back stack with arguments and results, deep link
 * parsing, guards, per-tab stacks and transition derivation. The
 * navigator is pure state; the runtime renders whatever it points at.
 */

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One entry on the back stack.
 */
public data class MtNavEntry(
    public val screenId: String,
    public val route: String,
    public val args: Map<String, MtValue> = emptyMap(),
    public val key: Int = 0,
) {
    /**
     * Argument as display text with fallback.
     */
    public fun argText(
        name: String,
        default: String = "",
    ): String = args[name]?.asDisplayText() ?: default
}

/**
 * Options controlling one navigation operation.
 */
public data class MtNavOptions(
    public val singleTop: Boolean = false,
    public val popUpTo: String? = null,
    public val inclusive: Boolean = false,
    public val clearStack: Boolean = false,
    public val replace: Boolean = false,
)

/**
 * Transition styles derived from the navigation operation.
 */
public enum class MtTransition {
    None,
    Push,
    Pop,
    Replace,
    Fade,
    SharedAxis,
    Modal,
}

/**
 * Result of a navigation attempt. Blocked results carry the
 * guard that refused or the unknown route, so hosts can surface it.
 */
public data class MtNavResult(
    public val success: Boolean,
    public val entry: MtNavEntry? = null,
    public val transition: MtTransition = MtTransition.None,
    public val blockedBy: String? = null,
    public val message: String = "",
)

/**
 * A route pattern such as user/{id} or files/{path...}.
 * Segments in braces capture arguments; a trailing ellipsis segment
 * captures the rest of the path.
 */
public class MtRoutePattern(
    public val pattern: String,
) {
    private val segments: List<String> = pattern.trim('/').split('/').filter { it.isNotEmpty() }

    /**
     * Argument names captured by this pattern, in order.
     */
    public val argumentNames: List<String> =
        segments
            .filter { it.startsWith("{") && it.endsWith("}") }
            .map { it.removePrefix("{").removeSuffix("}").removeSuffix("...") }

    /**
     * True when the pattern has no arguments.
     */
    public val isStatic: Boolean get() = argumentNames.isEmpty()

    /**
     * Matches a concrete [path], returning captured arguments
     *     or null when the path does not fit the pattern.
     */
    public fun match(path: String): Map<String, MtValue>? {
        val parts = path.trim('/').split('/').filter { it.isNotEmpty() }
        val args = mutableMapOf<String, MtValue>()
        var i = 0
        while (i < segments.size) {
            val segment = segments[i]
            if (segment.startsWith("{") && segment.endsWith("...}")) {
                val name = segment.removePrefix("{").removeSuffix("...}")
                args[name] = MtValue.Text(parts.drop(i).joinToString("/"))
                return args
            }
            if (i >= parts.size) return null
            if (segment.startsWith("{") && segment.endsWith("}")) {
                val name = segment.removePrefix("{").removeSuffix("}")
                args[name] = parseMtLiteral(decodeMtUriComponent(parts[i]))
            } else if (segment != parts[i]) {
                return null
            }
            i++
        }
        return if (i == parts.size) args else null
    }

    /**
     * Builds a concrete path by substituting [args].
     */
    public fun build(args: Map<String, MtValue>): String {
        val parts =
            segments.map { segment ->
                if (segment.startsWith("{") && segment.endsWith("}")) {
                    val name = segment.removePrefix("{").removeSuffix("}").removeSuffix("...")
                    encodeMtUriComponent(args[name]?.asDisplayText() ?: "")
                } else {
                    segment
                }
            }
        return parts.joinToString("/")
    }
}

/**
 * Percent-encodes a URI component, keeping unreserved characters.
 */
public fun encodeMtUriComponent(text: String): String {
    val out = StringBuilder()
    for (byte in text.encodeToByteArray()) {
        val value = byte.toInt() and 0xFF
        val char = value.toChar()
        if (char.isLetterOrDigit() || char in "-_.~") {
            out.append(char)
        } else {
            out.append('%').append(value.toString(16).uppercase().padStart(2, '0'))
        }
    }
    return out.toString()
}

/**
 * Decodes percent escapes and plus-as-space in a URI component.
 */
public fun decodeMtUriComponent(text: String): String {
    val bytes = mutableListOf<Byte>()
    var i = 0
    while (i < text.length) {
        when {
            text[i] == '%' && i + 2 < text.length -> {
                val hex = text.substring(i + 1, i + 3).toIntOrNull(16)
                if (hex != null) {
                    bytes += hex.toByte()
                    i += 3
                } else {
                    bytes += text[i].code.toByte()
                    i++
                }
            }
            text[i] == '+' -> {
                bytes += ' '.code.toByte()
                i++
            }
            else -> {
                for (byte in text[i].toString().encodeToByteArray()) bytes += byte
                i++
            }
        }
    }
    return bytes.toByteArray().decodeToString()
}

/**
 * Parsed deep link: path plus query arguments. Schemes and
 * hosts are stripped; the runtime only routes on the path.
 */
public data class MtDeepLink(
    public val path: String,
    public val query: Map<String, MtValue> = emptyMap(),
    public val raw: String = "",
) {
    public companion object {
        /**
         * Parses a deep link URI into path and query.
         */
        public fun parse(uri: String): MtDeepLink {
            var rest = uri.trim()
            val schemeEnd = rest.indexOf("://")
            if (schemeEnd >= 0) {
                rest = rest.substring(schemeEnd + 3)
                val firstSlash = rest.indexOf('/')
                val host = if (firstSlash >= 0) rest.substring(0, firstSlash) else rest
                if (host.contains('.')) {
                    rest = if (firstSlash >= 0) rest.substring(firstSlash + 1) else ""
                }
            }
            val fragmentEnd = rest.indexOf('#')
            if (fragmentEnd >= 0) rest = rest.substring(0, fragmentEnd)
            val queryStart = rest.indexOf('?')
            val path = if (queryStart >= 0) rest.substring(0, queryStart) else rest
            val query = mutableMapOf<String, MtValue>()
            if (queryStart >= 0) {
                for (pair in rest.substring(queryStart + 1).split('&')) {
                    if (pair.isEmpty()) continue
                    val equals = pair.indexOf('=')
                    if (equals >= 0) {
                        query[decodeMtUriComponent(pair.substring(0, equals))] =
                            parseMtLiteral(decodeMtUriComponent(pair.substring(equals + 1)))
                    } else {
                        query[decodeMtUriComponent(pair)] = MtValue.Bool(true)
                    }
                }
            }
            return MtDeepLink(path.trim('/'), query, uri)
        }
    }
}

/**
 * Guard consulted before entering a screen. Returning a
 * route redirects there; returning the blocked marker refuses.
 */
public fun interface MtNavGuard {
    public fun check(
        screen: MtScreen,
        args: Map<String, MtValue>,
    ): String?
}

/**
 * The navigator. Screens are addressable by id, name or
 * route pattern. The first screen is the start destination unless a
 * screen route is marked as the start route.
 */
public class MtNavigator(
    public val document: MtDocument,
    private val state: MtStateStore? = null,
) {
    private val stack = mutableListOf<MtNavEntry>()
    private var nextKey: Int = 1
    private val guards = mutableListOf<Pair<String, MtNavGuard>>()
    private val listeners = mutableListOf<(MtNavEntry?, MtTransition) -> Unit>()
    private val tabStacks = mutableMapOf<String, MutableList<MtNavEntry>>()
    private var activeTab: String? = null
    private var pendingResult: MtValue = MtValue.Null

    init {
        val start = document.screens.firstOrNull()
        if (start != null) {
            stack += entryFor(start, emptyMap())
        }
    }

    /**
     * Current top entry, or null for an empty document.
     */
    public val current: MtNavEntry? get() = stack.lastOrNull()

    /**
     * Current screen, resolved from the top entry.
     */
    public val currentScreen: MtScreen?
        get() =
            current?.let { entry ->
                document.screens.firstOrNull { it.id.value == entry.screenId }
            }

    /**
     * Back stack snapshot, bottom first.
     */
    public fun backStack(): List<MtNavEntry> = stack.toList()

    /**
     * True when back would leave the current screen.
     */
    public val canGoBack: Boolean get() = stack.size > 1

    /**
     * Depth of the back stack.
     */
    public val depth: Int get() = stack.size

    /**
     * Result handed back by the last popped screen.
     */
    public fun consumeResult(): MtValue {
        val result = pendingResult
        pendingResult = MtValue.Null
        return result
    }

    /**
     * Finds a screen by id, name or route pattern match.
     *     Returns the screen and captured arguments.
     */
    public fun resolve(target: String): Pair<MtScreen, Map<String, MtValue>>? {
        val clean = target.trim().trim('/')
        for (screen in document.screens) {
            if (screen.id.value == clean || screen.name == clean) {
                return screen to emptyMap()
            }
        }
        for (screen in document.screens) {
            val route = screen.route.ifEmpty { screen.name }
            if (route.trim('/') == clean) return screen to emptyMap()
        }
        for (screen in document.screens) {
            val route = screen.route.ifEmpty { screen.name }
            val matched = MtRoutePattern(route).match(clean)
            if (matched != null) return screen to matched
        }
        return null
    }

    /**
     * True when [target] resolves to a screen.
     */
    public fun canNavigateTo(target: String): Boolean = resolve(target) != null

    /**
     * Registers a guard for screens whose id, name or route
     *     matches [pattern], or every screen when pattern is a star.
     */
    public fun addGuard(
        pattern: String,
        guard: MtNavGuard,
    ) {
        guards += pattern to guard
    }

    /**
     * Guard that requires a truthy state path, redirecting to
     *     [redirect] otherwise. The classic login gate.
     */
    public fun requireState(
        pattern: String,
        path: String,
        redirect: String,
    ) {
        addGuard(pattern) { _, _ ->
            val allowed = state?.get(path)?.isTruthy() ?: false
            if (allowed) null else redirect
        }
    }

    /**
     * Subscribes to navigation changes.
     */
    public fun addListener(listener: (MtNavEntry?, MtTransition) -> Unit) {
        listeners += listener
    }

    private fun notify(transition: MtTransition) {
        for (listener in listeners.toList()) listener(current, transition)
    }

    private fun entryFor(
        screen: MtScreen,
        args: Map<String, MtValue>,
    ): MtNavEntry =
        MtNavEntry(
            screenId = screen.id.value,
            route = screen.route.ifEmpty { screen.name },
            args = args,
            key = nextKey++,
        )

    /**
     * Navigates to [target] with [args]. Guards may redirect
     *     once; a second redirect is treated as blocked to avoid loops.
     */
    public fun navigate(
        target: String,
        args: Map<String, MtValue> = emptyMap(),
        options: MtNavOptions = MtNavOptions(),
    ): MtNavResult = navigateInternal(target, args, options, depth = 0)

    private fun navigateInternal(
        target: String,
        args: Map<String, MtValue>,
        options: MtNavOptions,
        depth: Int,
    ): MtNavResult {
        val resolved =
            resolve(target)
                ?: return MtNavResult(false, message = "Unknown route: " + target)
        val (screen, captured) = resolved
        val mergedArgs = captured + args
        for ((pattern, guard) in guards) {
            if (pattern == "*" ||
                pattern == screen.id.value ||
                pattern == screen.name ||
                pattern == screen.route
            ) {
                val verdict = guard.check(screen, mergedArgs)
                if (verdict != null) {
                    if (verdict == BLOCKED || depth >= 3) {
                        return MtNavResult(
                            false,
                            blockedBy = pattern,
                            message = "Navigation blocked by guard " + pattern,
                        )
                    }
                    return navigateInternal(verdict, mergedArgs, options, depth + 1)
                }
            }
        }
        if (options.clearStack) stack.clear()
        if (options.popUpTo != null) {
            popUpTo(options.popUpTo, options.inclusive)
        }
        if (options.singleTop && current?.screenId == screen.id.value) {
            val updated = current!!.copy(args = mergedArgs)
            stack[stack.size - 1] = updated
            notify(MtTransition.None)
            return MtNavResult(true, updated, MtTransition.None)
        }
        val entry = entryFor(screen, mergedArgs)
        val transition =
            when {
                options.replace || options.clearStack -> MtTransition.Replace
                screen.root.kind == "Dialog" -> MtTransition.Modal
                else -> MtTransition.Push
            }
        if (options.replace && stack.isNotEmpty()) {
            stack[stack.size - 1] = entry
        } else {
            stack += entry
        }
        notify(transition)
        return MtNavResult(true, entry, transition)
    }

    /**
     * Pops the top entry, optionally delivering [result] to
     *     the screen below. Refuses to pop the last entry.
     */
    public fun back(result: MtValue = MtValue.Null): MtNavResult {
        if (stack.size <= 1) {
            return MtNavResult(false, current, MtTransition.None, message = "At start destination")
        }
        stack.removeAt(stack.size - 1)
        pendingResult = result
        notify(MtTransition.Pop)
        return MtNavResult(true, current, MtTransition.Pop)
    }

    /**
     * Pops until [target] is on top, or also pops it when
     *     [inclusive]. Returns how many entries were removed.
     */
    public fun popUpTo(
        target: String,
        inclusive: Boolean = false,
    ): Int {
        val resolved = resolve(target) ?: return 0
        val screenId = resolved.first.id.value
        var removed = 0
        while (stack.size > 1) {
            val top = stack.last()
            if (top.screenId == screenId) {
                if (inclusive && stack.size > 1) {
                    stack.removeAt(stack.size - 1)
                    removed++
                }
                break
            }
            stack.removeAt(stack.size - 1)
            removed++
        }
        if (removed > 0) notify(MtTransition.Pop)
        return removed
    }

    /**
     * Pops everything above the start destination.
     */
    public fun popToRoot(): Int {
        var removed = 0
        while (stack.size > 1) {
            stack.removeAt(stack.size - 1)
            removed++
        }
        if (removed > 0) notify(MtTransition.Pop)
        return removed
    }

    /**
     * Handles a deep link URI: parses it, resolves the path
     *     and navigates with query arguments merged in.
     */
    public fun handleDeepLink(uri: String): MtNavResult {
        val link = MtDeepLink.parse(uri)
        if (link.path.isEmpty()) {
            return MtNavResult(false, message = "Empty deep link: " + uri)
        }
        return navigate(link.path, link.query)
    }

    /**
     * Switches to a tab, preserving each tab's own stack.
     *     Tabs are keyed by their root route.
     */
    public fun selectTab(route: String): MtNavResult {
        if (activeTab == route) {
            popToRoot()
            return MtNavResult(true, current, MtTransition.None)
        }
        activeTab?.let { tabStacks[it] = stack.toMutableList() }
        val saved = tabStacks[route]
        if (saved != null) {
            stack.clear()
            stack.addAll(saved)
            activeTab = route
            notify(MtTransition.Fade)
            return MtNavResult(true, current, MtTransition.Fade)
        }
        val result = navigate(route, options = MtNavOptions(clearStack = true))
        if (result.success) activeTab = route
        return result
    }

    /**
     * Active tab route, when tab navigation is in use.
     */
    public fun activeTab(): String? = activeTab

    /**
     * Serializes the back stack to route lines with encoded
     *     arguments, for process-death restore.
     */
    public fun saveStack(): List<String> =
        stack.map { entry ->
            val args =
                entry.args.entries.joinToString("&") { (key, value) ->
                    encodeMtUriComponent(key) + "=" + encodeMtUriComponent(value.asDisplayText())
                }
            if (args.isEmpty()) entry.route else entry.route + "?" + args
        }

    /**
     * Restores a stack saved by [saveStack].
     */
    public fun restoreStack(lines: List<String>): Boolean {
        if (lines.isEmpty()) return false
        val restored = mutableListOf<MtNavEntry>()
        for (line in lines) {
            val link = MtDeepLink.parse(line)
            val resolved = resolve(link.path) ?: return false
            restored += entryFor(resolved.first, resolved.second + link.query)
        }
        stack.clear()
        stack.addAll(restored)
        notify(MtTransition.Replace)
        return true
    }

    public companion object {
        /**
         * Guard verdict that refuses navigation outright.
         */
        public const val BLOCKED: String = "__blocked__"
    }
}
