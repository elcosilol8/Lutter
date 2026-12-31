package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max

/**
 * Generic directed graph algorithms over string keys.
 *
 * Implemented iteratively where depth could overflow on large documents,
 * and deterministically ordered so reports are stable between runs.
 */
public object DeepGraphAlgorithms {
    /**
     * Strongly connected components via iterative Tarjan, largest first.
     * Singleton components without a self-loop are included; callers filter.
     */
    public fun stronglyConnectedComponents(
        nodes: Collection<String>,
        edges: Map<String, Set<String>>,
    ): List<Set<String>> {
        val indexOf = mutableMapOf<String, Int>()
        val lowLink = mutableMapOf<String, Int>()
        val onStack = mutableSetOf<String>()
        val stack = mutableListOf<String>()
        val components = mutableListOf<Set<String>>()
        var counter = 0
        for (start in nodes.sorted()) {
            if (start in indexOf) continue
            val work = mutableListOf<Pair<String, Int>>()
            work.add(start to 0)
            while (work.isNotEmpty()) {
                val (node, childIndex) = work[work.size - 1]
                if (childIndex == 0) {
                    indexOf[node] = counter
                    lowLink[node] = counter
                    counter += 1
                    stack.add(node)
                    onStack.add(node)
                }
                val successors = (edges[node] ?: emptySet()).sorted()
                if (childIndex < successors.size) {
                    work[work.size - 1] = node to childIndex + 1
                    val next = successors[childIndex]
                    if (next !in indexOf) {
                        work.add(next to 0)
                    } else if (next in onStack) {
                        lowLink[node] = minOf(lowLink.getValue(node), indexOf.getValue(next))
                    }
                } else {
                    work.removeAt(work.size - 1)
                    if (work.isNotEmpty()) {
                        val parent = work[work.size - 1].first
                        lowLink[parent] =
                            minOf(
                                lowLink.getValue(parent),
                                lowLink.getValue(node),
                            )
                    }
                    if (lowLink.getValue(node) == indexOf.getValue(node)) {
                        val component = mutableSetOf<String>()
                        while (true) {
                            val member = stack.removeAt(stack.size - 1)
                            onStack.remove(member)
                            component.add(member)
                            if (member == node) break
                        }
                        components.add(component)
                    }
                }
            }
        }
        return components.sortedByDescending { it.size }
    }

    /**
     * Components that form a real cycle: size above one, or a self-loop.
     */
    public fun cyclicComponents(
        nodes: Collection<String>,
        edges: Map<String, Set<String>>,
    ): List<Set<String>> =
        stronglyConnectedComponents(nodes, edges).filter { component ->
            component.size > 1 ||
                component.any { node -> node in (edges[node] ?: emptySet()) }
        }

    /**
     * Reachable set from [start] following [edges], including [start].
     */
    public fun reachable(
        start: String,
        edges: Map<String, Set<String>>,
    ): Set<String> {
        val seen = mutableSetOf(start)
        val queue = ArrayDeque<String>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in edges[current] ?: emptySet()) {
                if (seen.add(next)) queue.add(next)
            }
        }
        return seen
    }

    /**
     * Shortest path from [from] to [to], empty when unreachable.
     */
    public fun shortestPath(
        from: String,
        to: String,
        edges: Map<String, Set<String>>,
    ): List<String> {
        if (from == to) return listOf(from)
        val previous = mutableMapOf<String, String>()
        val seen = mutableSetOf(from)
        val queue = ArrayDeque<String>()
        queue.add(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in (edges[current] ?: emptySet()).sorted()) {
                if (seen.add(next)) {
                    previous[next] = current
                    if (next == to) {
                        val path = mutableListOf(to)
                        var cursor = to
                        while (cursor != from) {
                            cursor = previous.getValue(cursor)
                            path.add(cursor)
                        }
                        return path.asReversed()
                    }
                    queue.add(next)
                }
            }
        }
        return emptyList()
    }

    /**
     * Immediate dominators from [entry] by iterative bitset-free fixpoint.
     *
     * A node dominates another when every path from the entry passes
     * through it; in navigation terms, the screens a user must cross.
     */
    public fun immediateDominators(
        entry: String,
        nodes: Collection<String>,
        edges: Map<String, Set<String>>,
    ): Map<String, String> {
        val reachableNodes = reachable(entry, edges)
        val predecessors = mutableMapOf<String, MutableSet<String>>()
        for ((from, targets) in edges) {
            for (target in targets) {
                predecessors.getOrPut(target) { mutableSetOf() }.add(from)
            }
        }
        val dominators = mutableMapOf<String, MutableSet<String>>()
        for (node in reachableNodes) {
            dominators[node] =
                if (node == entry) {
                    mutableSetOf(entry)
                } else {
                    reachableNodes.toMutableSet()
                }
        }
        var changed = true
        while (changed) {
            changed = false
            for (node in reachableNodes.sorted()) {
                if (node == entry) continue
                val preds =
                    (predecessors[node] ?: emptySet())
                        .filter { it in reachableNodes }
                if (preds.isEmpty()) continue
                var intersection: MutableSet<String>? = null
                for (pred in preds) {
                    val predDominators = dominators[pred] ?: continue
                    intersection =
                        if (intersection == null) {
                            predDominators.toMutableSet()
                        } else {
                            intersection.intersect(predDominators).toMutableSet()
                        }
                }
                val next = (intersection ?: mutableSetOf())
                next.add(node)
                if (next != dominators[node]) {
                    dominators[node] = next
                    changed = true
                }
            }
        }
        val immediate = mutableMapOf<String, String>()
        for (node in reachableNodes) {
            if (node == entry) continue
            val strict = (dominators[node] ?: emptySet()) - node
            val idom =
                strict.maxByOrNull { candidate ->
                    (dominators[candidate]?.size ?: 0)
                }
            if (idom != null) immediate[node] = idom
        }
        return immediate
    }

    /**
     * Nodes with indegree zero: nothing references them.
     */
    public fun sources(
        nodes: Collection<String>,
        edges: Map<String, Set<String>>,
    ): List<String> {
        val referenced = edges.values.flatten().toSet()
        return nodes.filter { it !in referenced }.sorted()
    }

    /**
     * Nodes with outdegree zero: they reference nothing.
     */
    public fun sinks(
        nodes: Collection<String>,
        edges: Map<String, Set<String>>,
    ): List<String> = nodes.filter { (edges[it] ?: emptySet()).isEmpty() }.sorted()

    /**
     * Condensation order: components topologically sorted so dependencies
     * come before dependents in the condensed acyclic graph.
     */
    public fun condensationOrder(
        nodes: Collection<String>,
        edges: Map<String, Set<String>>,
    ): List<Set<String>> {
        val components = stronglyConnectedComponents(nodes, edges)
        val componentOf = mutableMapOf<String, Int>()
        components.forEachIndexed { index, component ->
            for (node in component) componentOf[node] = index
        }
        val indegree = IntArray(components.size)
        val condensed = mutableMapOf<Int, MutableSet<Int>>()
        for ((from, targets) in edges) {
            val fromComponent = componentOf[from] ?: continue
            for (target in targets) {
                val toComponent = componentOf[target] ?: continue
                if (fromComponent != toComponent &&
                    condensed
                        .getOrPut(fromComponent) { mutableSetOf() }
                        .add(toComponent)
                ) {
                    indegree[toComponent] += 1
                }
            }
        }
        val ready = ArrayDeque<Int>()
        ready.addAll(components.indices.filter { indegree[it] == 0 }.sorted())
        val order = mutableListOf<Set<String>>()
        while (ready.isNotEmpty()) {
            val current = ready.removeFirst()
            order.add(components[current])
            for (next in (condensed[current] ?: emptySet()).sorted()) {
                indegree[next] -= 1
                if (indegree[next] == 0) ready.add(next)
            }
        }
        return order
    }
}

/**
 * Token alias graph: resolution, cycles and chain depth.
 */
public object DeepTokenGraph {
    /**
     * Alias edges token to tokens it references.
     */
    public fun edges(document: MtDocument): Map<String, Set<String>> =
        document.theme.tokens.mapValues { (_, value) ->
            DeepReferences.ofValue(value).tokenNames
        }

    /**
     * Resolves a token through aliases to its literal value, or null when
     * the chain is missing or cyclic.
     */
    public fun resolve(
        document: MtDocument,
        name: String,
    ): MtValue? {
        val seen = mutableSetOf<String>()
        var current = name
        while (true) {
            if (!seen.add(current)) return null
            val value = document.theme.tokens[current] ?: return null
            if (value is MtValue.TokenRef) {
                current = value.name
            } else {
                return value
            }
        }
    }

    /**
     * Alias chain from [name] to its literal, inclusive; stops at a cycle.
     */
    public fun chain(
        document: MtDocument,
        name: String,
    ): List<String> {
        val result = mutableListOf<String>()
        var current = name
        while (current !in result) {
            result.add(current)
            val value = document.theme.tokens[current] ?: break
            if (value is MtValue.TokenRef) {
                current = value.name
            } else {
                break
            }
        }
        return result
    }

    /**
     * Token alias cycles, each as a set of mutually referencing tokens.
     */
    public fun cycles(document: MtDocument): List<Set<String>> =
        DeepGraphAlgorithms.cyclicComponents(
            document.theme.tokens.keys,
            edges(document),
        )

    /**
     * Deepest alias chain length in the theme.
     */
    public fun maxChainDepth(document: MtDocument): Int =
        document.theme.tokens.keys
            .maxOfOrNull { chain(document, it).size } ?: 0

    /**
     * Tokens whose resolved value has the given type name, such as color.
     */
    public fun tokensResolvingTo(
        document: MtDocument,
        typeName: String,
    ): List<String> =
        document.theme.tokens.keys
            .filter { name ->
                val resolved = resolve(document, name)
                when (typeName) {
                    "color" -> resolved is MtValue.Color
                    "number" -> resolved is MtValue.Number
                    "text" -> resolved is MtValue.Text
                    "bool" -> resolved is MtValue.Bool
                    else -> false
                }
            }.sorted()

    /**
     * Findings for alias cycles and over-deep chains.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val document = index.document
        val findings = mutableListOf<DeepFinding>()
        for (cycle in cycles(document)) {
            findings.add(
                DeepFinding(
                    ruleId = "token-alias-cycle",
                    category = DeepCategory.REFERENCES,
                    severity = DeepSeverity.ERROR,
                    message =
                        "Token alias cycle among " +
                            cycle.sorted().joinToString(", "),
                    path = "theme/" + cycle.sorted().first(),
                    evidence = mapOf("tokens" to cycle.sorted().joinToString(",")),
                    remediation = "Point one token in the cycle at a literal value.",
                    score = 90.0,
                ),
            )
        }
        for (name in document.theme.tokens.keys) {
            val chain = chain(document, name)
            if (chain.size > 4) {
                findings.add(
                    DeepFinding(
                        ruleId = "token-alias-deep",
                        category = DeepCategory.REFERENCES,
                        severity = DeepSeverity.INFO,
                        message =
                            "Token " + name + " resolves through " +
                                chain.size + " aliases",
                        path = "theme/" + name,
                        evidence = mapOf("chain" to chain.joinToString("->")),
                        remediation = "Shorten the alias chain to keep theming legible.",
                        score = 30.0,
                    ),
                )
            }
        }
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = document.screens.size,
        )
    }
}

/**
 * Component instantiation graph: recursion, depth and blast radius.
 */
public object DeepComponentGraph {
    /**
     * Instantiation edges component name to components it instantiates.
     */
    public fun edges(document: MtDocument): Map<String, Set<String>> =
        document.components.associate { component ->
            component.name to DeepReferences.componentNamesInSubtree(component.root)
        }

    /**
     * Recursive component groups: cycles in the instantiation graph.
     *
     * Recursion is legal only behind a conditional; unconditional cycles
     * never terminate during expansion and are errors.
     */
    public fun recursiveGroups(document: MtDocument): List<Set<String>> =
        DeepGraphAlgorithms.cyclicComponents(
            document.components.map { it.name },
            edges(document),
        )

    /**
     * True when a recursive group is guarded by a Conditional somewhere in
     * the cycle, the usual terminating pattern for tree components.
     */
    public fun isGuarded(
        document: MtDocument,
        group: Set<String>,
    ): Boolean {
        for (component in document.components) {
            if (component.name !in group) continue
            val hasConditional =
                DeepTreeTransforms
                    .preorder(component.root)
                    .any { it.kind == "Conditional" }
            if (hasConditional) return true
        }
        return false
    }

    /**
     * Expansion depth of a component: one plus the deepest nested component,
     * capped when recursion is present.
     */
    public fun expansionDepth(
        document: MtDocument,
        name: String,
    ): Int {
        val edges = edges(document)

        fun depth(
            current: String,
            visiting: Set<String>,
        ): Int {
            if (current in visiting) return 0
            val nested = edges[current] ?: emptySet()
            if (nested.isEmpty()) return 1
            return 1 + nested.maxOf { depth(it, visiting + current) }
        }
        return depth(name, emptySet())
    }

    /**
     * Expanded node count of a component with instances inlined, capped at
     * [cap] to stay finite under recursion.
     */
    public fun expandedSize(
        document: MtDocument,
        name: String,
        cap: Int = 100000,
    ): Int {
        val byName = document.components.associateBy { it.name }

        fun size(
            current: String,
            visiting: Set<String>,
        ): Int {
            val component = byName[current] ?: return 1
            var total = 0
            for (node in DeepTreeTransforms.preorder(component.root)) {
                total += 1
                if (total > cap) return cap
                if (node.kind == "ComponentInstance") {
                    val nested = node.textProp("component")
                    if (nested.isNotEmpty() && nested !in visiting) {
                        total += size(nested, visiting + current)
                        if (total > cap) return cap
                    }
                }
            }
            return total
        }
        return size(name, emptySet())
    }

    /**
     * Screens affected if a component changes, through instantiation chains.
     */
    public fun affectedScreens(
        document: MtDocument,
        componentName: String,
    ): Set<MtId> {
        val reverse = mutableMapOf<String, MutableSet<String>>()
        for ((from, targets) in edges(document)) {
            for (target in targets) {
                reverse.getOrPut(target) { mutableSetOf() }.add(from)
            }
        }
        val affectedComponents = DeepGraphAlgorithms.reachable(componentName, reverse)
        val result = mutableSetOf<MtId>()
        for (screen in document.screens) {
            val instantiated = DeepReferences.componentNamesInSubtree(screen.root)
            if (instantiated.any { it in affectedComponents }) {
                result.add(screen.id)
            }
        }
        return result
    }

    /**
     * Findings for unguarded recursion and extreme expansion.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val document = index.document
        val findings = mutableListOf<DeepFinding>()
        for (group in recursiveGroups(document)) {
            val guarded = isGuarded(document, group)
            findings.add(
                DeepFinding(
                    ruleId =
                        if (guarded) {
                            "component-recursion-guarded"
                        } else {
                            "component-recursion-unguarded"
                        },
                    category = DeepCategory.REFERENCES,
                    severity = if (guarded) DeepSeverity.INFO else DeepSeverity.ERROR,
                    message =
                        "Components " + group.sorted().joinToString(", ") +
                            if (guarded) {
                                " recurse behind a conditional"
                            } else {
                                " recurse without a conditional guard"
                            },
                    componentId = document.componentByName(group.sorted().first())?.id,
                    path = "components/" + group.sorted().first(),
                    evidence = mapOf("group" to group.sorted().joinToString(",")),
                    remediation = "Guard recursion with a Conditional on shrinking data.",
                    score = if (guarded) 25.0 else 95.0,
                ),
            )
        }
        for (component in document.components) {
            val expanded = expandedSize(document, component.name)
            val own = DeepTreeTransforms.size(component.root)
            if (expanded > own * 8 && expanded > 200) {
                findings.add(
                    DeepFinding(
                        ruleId = "component-expansion-blowup",
                        category = DeepCategory.PERFORMANCE,
                        severity = DeepSeverity.WARNING,
                        message =
                            "Component " + component.name + " expands from " +
                                own + " to " + expanded + " nodes",
                        componentId = component.id,
                        path = "components/" + component.name,
                        evidence =
                            mapOf(
                                "own" to own.toString(),
                                "expanded" to expanded.toString(),
                            ),
                        remediation = "Virtualize the repeated region or split the component.",
                        score = 70.0,
                    ),
                )
            }
        }
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = document.screens.size,
        )
    }
}

/**
 * Change impact: what a token, component or screen change touches.
 */
public object DeepChangeImpact {
    /**
     * Screens affected by changing a theme token, through alias chains and
     * component instantiation.
     */
    public fun screensAffectedByToken(
        index: DeepIrIndex,
        tokenName: String,
    ): Set<MtId> {
        val document = index.document
        val reverseAliases = mutableMapOf<String, MutableSet<String>>()
        for ((from, targets) in DeepTokenGraph.edges(document)) {
            for (target in targets) {
                reverseAliases.getOrPut(target) { mutableSetOf() }.add(from)
            }
        }
        val affectedTokens = DeepGraphAlgorithms.reachable(tokenName, reverseAliases)
        val result = mutableSetOf<MtId>()
        for (entry in index.entries) {
            val referenced = DeepReferences.ofNode(entry.node).tokenNames
            if (referenced.none { it in affectedTokens }) continue
            if (entry.screenId != null) {
                result.add(entry.screenId!!)
            } else if (entry.componentId != null) {
                val component = document.component(entry.componentId!!)
                if (component != null) {
                    result.addAll(
                        DeepComponentGraph.affectedScreens(document, component.name),
                    )
                }
            }
        }
        return result
    }

    /**
     * Nodes affected by changing a binding root.
     */
    public fun nodesAffectedByBinding(
        index: DeepIrIndex,
        bindingRoot: String,
    ): List<DeepNodeEntry> =
        index.entries.filter { entry ->
            DeepReferences
                .ofNode(entry.node)
                .bindingPaths
                .any { DeepReferences.bindingRoot(it) == bindingRoot }
        }

    /**
     * Blast radius summary for one token: screens, nodes and components.
     */
    public fun tokenBlastRadius(
        index: DeepIrIndex,
        tokenName: String,
    ): Map<String, Int> {
        val screens = screensAffectedByToken(index, tokenName)
        val nodes = index.entriesReferencingToken(tokenName).size
        return mapOf(
            "screens" to screens.size,
            "directNodes" to nodes,
            "totalScreens" to index.document.screens.size,
        )
    }

    /**
     * Tokens ranked by blast radius, widest first.
     */
    public fun rankedTokens(
        index: DeepIrIndex,
        limit: Int,
    ): List<Pair<String, Int>> =
        index.document.theme.tokens.keys
            .map { it to screensAffectedByToken(index, it).size }
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first },
            ).take(max(0, limit))

    /**
     * Screens that must be regenerated when any of [changedTokens] or
     * [changedComponents] change.
     */
    public fun regenerationSet(
        index: DeepIrIndex,
        changedTokens: Set<String>,
        changedComponents: Set<String>,
    ): Set<MtId> {
        val result = mutableSetOf<MtId>()
        for (token in changedTokens) {
            result.addAll(screensAffectedByToken(index, token))
        }
        for (component in changedComponents) {
            result.addAll(DeepComponentGraph.affectedScreens(index.document, component))
        }
        return result
    }
}
