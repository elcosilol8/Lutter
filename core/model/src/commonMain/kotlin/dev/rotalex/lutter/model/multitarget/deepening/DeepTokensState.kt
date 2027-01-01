package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.mapValues

/**
 * Result of resolving a theme token through alias chains.
 */
public sealed interface DeepTokenResult {
    /**
     * Resolution succeeded with a concrete value and the alias chain taken.
     */
    public data class Resolved(
        val value: MtValue,
        val chain: List<String>,
    ) : DeepTokenResult

    /**
     * Resolution hit a reference cycle.
     */
    public data class Cycle(
        val chain: List<String>,
    ) : DeepTokenResult

    /**
     * Resolution referenced a missing token.
     */
    public data class Missing(
        val name: String,
        val chain: List<String>,
    ) : DeepTokenResult
}

/**
 * Theme token resolution, derivation and scale generation.
 */
public object DeepTokens {
    /**
     * Resolves a token name through aliases to a concrete value.
     */
    public fun resolve(
        theme: MtTheme,
        name: String,
    ): DeepTokenResult {
        val chain = mutableListOf<String>()
        var current = name
        while (true) {
            if (current in chain) return DeepTokenResult.Cycle(chain + current)
            chain.add(current)
            val value = theme.tokens[current] ?: return DeepTokenResult.Missing(current, chain)
            if (value is MtValue.TokenRef) {
                current = value.name
            } else {
                return DeepTokenResult.Resolved(value, chain)
            }
        }
    }

    /**
     * Resolves every token, partitioning successes from failures.
     */
    public fun resolveAll(theme: MtTheme): Map<String, DeepTokenResult> =
        theme.tokens.keys.associateWith { resolve(theme, it) }

    /**
     * Flattens a theme by replacing aliases with concrete values.
     */
    public fun flatten(theme: MtTheme): MtTheme {
        val resolved =
            theme.tokens
                .mapNotNull { (name, _) ->
                    val result = resolve(theme, name)
                    if (result is DeepTokenResult.Resolved) name to result.value else null
                }.toMap()
        return theme.copy(tokens = resolved)
    }

    /**
     * Substitutes token references inside a value with resolved values.
     */
    public fun substitute(
        theme: MtTheme,
        value: MtValue,
    ): MtValue =
        when (value) {
            is MtValue.TokenRef -> {
                val result = resolve(theme, value.name)
                if (result is DeepTokenResult.Resolved) result.value else value
            }

            is MtValue.ListValue -> {
                MtValue.ListValue(value.items.map { substitute(theme, it) })
            }

            is MtValue.MapValue -> {
                MtValue.MapValue(value.entries.mapValues { substitute(theme, it.value) })
            }

            else -> {
                value
            }
        }

    /**
     * Substitutes token references across a whole document.
     */
    public fun substituteDocument(document: MtDocument): MtDocument =
        DeepTree.mapDocument(document) { node ->
            node.copy(
                props =
                    node.props.map { prop ->
                        prop.copy(value = substitute(document.theme, prop.value))
                    },
            )
        }

    /**
     * Derives a dark variant by inverting color token lightness.
     */
    public fun deriveDark(theme: MtTheme): MtTheme {
        val tokens =
            theme.tokens.mapValues { (_, value) ->
                val color = value as? MtValue.Color ?: return@mapValues value
                val (hue, saturation, lightness) = DeepValues.toHsl(color.argb)
                val inverted = (1.0 - lightness).coerceIn(0.08, 0.92)
                MtValue.Color(DeepValues.fromHsl(hue, saturation * 0.9, inverted, (color.argb ushr 24) and 0xFF))
            }
        return MtTheme(theme.name + "-dark", tokens, dark = true)
    }

    /**
     * Generates a spacing scale from a base unit and ratio.
     */
    public fun spacingScale(
        base: Double = 4.0,
        steps: Int = 8,
        ratio: Double = 1.5,
    ): Map<String, MtValue> {
        val names = listOf("xxs", "xs", "sm", "md", "lg", "xl", "xxl", "xxxl", "xxxxl", "xxxxxl")
        val result = mutableMapOf<String, MtValue>()
        var value = base
        for (i in 0 until minOf(steps, names.size)) {
            result["spacing." + names[i]] = MtValue.Number(kotlin.math.round(value))
            value *= ratio
        }
        return result
    }

    /**
     * Generates a type scale from a base size and ratio.
     */
    public fun typeScale(
        base: Double = 14.0,
        ratio: Double = 1.25,
    ): Map<String, MtValue> {
        val names = listOf("caption", "bodySmall", "body", "bodyLarge", "title", "headline", "display")
        val result = mutableMapOf<String, MtValue>()
        var value = base / ratio
        for (name in names) {
            result["type." + name] = MtValue.Number(kotlin.math.round(value * 10) / 10)
            value *= ratio
        }
        return result
    }

    /**
     * Generates a tonal palette from one seed color.
     */
    public fun tonalPalette(
        seed: Long,
        name: String = "color.primary",
    ): Map<String, MtValue> {
        val (hue, saturation, _) = DeepValues.toHsl(seed)
        val tones = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 95)
        return tones.associate { tone ->
            name + "." + tone to
                MtValue.Color(
                    DeepValues.fromHsl(hue, saturation, tone / 100.0),
                )
        }
    }

    /**
     * Merges token sets, later sets winning, returning overridden names.
     */
    public fun mergeThemes(
        base: MtTheme,
        overlay: MtTheme,
    ): Pair<MtTheme, Set<String>> {
        val overridden = base.tokens.keys intersect overlay.tokens.keys
        return base.copy(tokens = base.tokens + overlay.tokens) to overridden
    }

    /**
     * Token names grouped by their dotted prefix.
     */
    public fun groups(theme: MtTheme): Map<String, List<String>> = theme.tokens.keys.groupBy { it.substringBefore('.') }
}

/**
 * One inferred state field from binding usage.
 */
public data class DeepStateField(
    val path: String,
    val usages: Int,
    val kinds: Set<String>,
    val props: Set<String>,
    val inferredType: String,
)

/**
 * State schema inference and form analysis from bindings.
 */
public object DeepStateInference {
    /**
     * Infers state fields from every binding in the document.
     */
    public fun infer(document: MtDocument): List<DeepStateField> {
        data class Accumulator(
            var usages: Int = 0,
            val kinds: MutableSet<String> = mutableSetOf(),
            val props: MutableSet<String> = mutableSetOf(),
            val types: MutableSet<String> = mutableSetOf(),
        )
        val fields = mutableMapOf<String, Accumulator>()
        for (ctx in DeepTree.documentContexts(document)) {
            for (prop in ctx.node.props) {
                for (path in DeepDependencies.collectBindingPaths(prop.value)) {
                    val acc = fields.getOrPut(path) { Accumulator() }
                    acc.usages++
                    acc.kinds.add(ctx.node.kind)
                    acc.props.add(prop.name)
                    acc.types.add(inferType(ctx.node.kind, prop.name))
                }
            }
        }
        return fields
            .map { (path, acc) ->
                DeepStateField(
                    path,
                    acc.usages,
                    acc.kinds,
                    acc.props,
                    if (acc.types.size == 1) acc.types.first() else "mixed",
                )
            }.sortedBy { it.path }
    }

    private fun inferType(
        kind: String,
        prop: String,
    ): String =
        when {
            prop in setOf("checked", "enabled", "visible", "selected") -> "boolean"

            prop in setOf("value", "fontSize", "width", "height", "padding", "gap") &&
                kind != "TextField" -> "number"

            prop in setOf("text", "label", "title", "placeholder") -> "string"

            prop in setOf("color", "background") -> "color"

            prop == "items" -> "list"

            else -> "unknown"
        }

    /**
     * Generates a Kotlin data class sketch for inferred state.
     */
    public fun kotlinStateClass(
        document: MtDocument,
        className: String = "AppState",
    ): String {
        val fields = infer(document)
        val lines = mutableListOf("data class " + className + "(")
        for ((index, field) in fields.withIndex()) {
            val property = field.path.substringAfterLast('.')
            val type =
                when (field.inferredType) {
                    "boolean" -> "Boolean"
                    "number" -> "Double"
                    "string" -> "String"
                    "color" -> "Long"
                    "list" -> "List<Any>"
                    else -> "Any?"
                }
            val default =
                when (field.inferredType) {
                    "boolean" -> "false"
                    "number" -> "0.0"
                    "string" -> "\"\""
                    "color" -> "0L"
                    "list" -> "emptyList()"
                    else -> "null"
                }
            val comma = if (index < fields.lastIndex) "," else ""
            lines.add("    val " + property + ": " + type + " = " + default + comma)
        }
        lines.add(")")
        return lines.joinToString("\n")
    }

    /**
     * Form fields on a screen with their validation hints.
     */
    public fun formFields(
        document: MtDocument,
        screenId: MtId,
    ): List<DeepStateField> {
        val screen = document.screen(screenId) ?: return emptyList()
        val fieldIds =
            DeepTree
                .preorder(screen.root)
                .filter { it.kind == "TextField" }
                .map { it.id }
                .toSet()
        return infer(document).filter { field ->
            DeepTree.documentContexts(document).any { ctx ->
                ctx.node.id in fieldIds &&
                    ctx.node.props.any { prop ->
                        field.path in DeepDependencies.collectBindingPaths(prop.value)
                    }
            }
        }
    }

    /**
     * Text fields without labels or bindings, likely unfinished form inputs.
     */
    public fun unfinishedFields(document: MtDocument): List<MtId> =
        DeepCheck
            .ofKind(document, "TextField")
            .filter { ctx ->
                DeepCheck.text(ctx.node, "label").isNullOrBlank() &&
                    ctx.node.props.none { DeepDependencies.collectBindingPaths(it.value).isNotEmpty() }
            }.map { it.node.id }

    /**
     * Action names referenced by onClick props with usage counts.
     */
    public fun actions(document: MtDocument): Map<String, Int> =
        DeepTree
            .documentContexts(document)
            .mapNotNull { DeepCheck.text(it.node, "onClick") }
            .groupingBy { it }
            .eachCount()

    /**
     * Route actions whose target route has no screen.
     */
    public fun brokenActions(document: MtDocument): List<String> {
        val routes = document.screens.map { it.route }.toSet()
        return actions(document)
            .keys
            .filter { it.startsWith("route:") && it.removePrefix("route:") !in routes }
            .sorted()
    }
}

/**
 * Navigation flow analysis over screens and route actions.
 */
public object DeepNavigation {
    /**
     * Shortest navigation path between two routes.
     */
    public fun path(
        document: MtDocument,
        fromRoute: String,
        toRoute: String,
    ): List<String>? = DeepDependencies.routeGraph(document).shortestPath(fromRoute, toRoute)

    /**
     * Screens that can reach a target route.
     */
    public fun screensReaching(
        document: MtDocument,
        route: String,
    ): Set<String> = DeepDependencies.routeGraph(document).canReach(route)

    /**
     * Dead-end screens with no outgoing navigation.
     */
    public fun deadEnds(document: MtDocument): List<MtScreen> {
        val graph = DeepDependencies.routeGraph(document)
        return document.screens.filter { screen ->
            val key = screen.route.ifEmpty { screen.id.value }
            graph.neighbors(key).isEmpty()
        }
    }

    /**
     * Navigation cycles as strongly connected route groups.
     */
    public fun cycles(document: MtDocument): List<Set<String>> =
        DeepDependencies
            .routeGraph(document)
            .stronglyConnectedComponents()
            .filter { it.size > 1 }

    /**
     * Most central screens by PageRank over the route graph.
     */
    public fun centralScreens(
        document: MtDocument,
        limit: Int = 3,
    ): List<Pair<String, Double>> =
        DeepDependencies
            .routeGraph(document)
            .pageRank()
            .entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key to it.value }

    /**
     * Back-stack simulation following route actions with a depth cap.
     */
    public fun simulate(
        document: MtDocument,
        actions: List<String>,
        maxDepth: Int = 16,
    ): List<String> {
        val routes = document.screens.map { it.route }.toSet()
        val stack = mutableListOf<String>()
        document.screens.firstOrNull()?.let { stack.add(it.route) }
        for (action in actions) {
            when {
                action == "back" -> {
                    if (stack.size > 1) stack.removeAt(stack.lastIndex)
                }

                action.startsWith("route:") -> {
                    val target = action.removePrefix("route:")
                    if (target in routes && stack.size < maxDepth) stack.add(target)
                }

                action.startsWith("replace:") -> {
                    val target = action.removePrefix("replace:")
                    if (target in routes && stack.isNotEmpty()) stack[stack.lastIndex] = target
                }

                action == "root" -> {
                    val first = stack.firstOrNull()
                    stack.clear()
                    if (first != null) stack.add(first)
                }
            }
        }
        return stack
    }
}
