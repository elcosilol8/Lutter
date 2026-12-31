package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import kotlin.math.max

/**
 * One computation unit in the incremental graph: a node subtree, a screen,
 * a component, a token or a generated artifact, identified by a stable key.
 */
public data class DeepUnit(
    val key: String,
    val kind: String,
    val cost: Double = 1.0,
    val inputHash: Long = 0L,
) {
    init {
        require(key.isNotBlank()) { "unit key must not be blank" }
        require(cost >= 0.0) { "unit cost must not be negative" }
    }
}

/**
 * Directed dependency graph between computation units.
 *
 * An edge from A to B means B reads A, so dirtying A must dirty B. The
 * graph is built once per document shape and reused across edits; only
 * hashes change per edit.
 */
public class DeepDependencyGraph {
    private val units = LinkedHashMap<String, DeepUnit>()
    private val dependents = mutableMapOf<String, MutableSet<String>>()
    private val dependencies = mutableMapOf<String, MutableSet<String>>()

    /**
     * Registers or replaces a unit.
     */
    public fun addUnit(unit: DeepUnit) {
        units[unit.key] = unit
        dependents.getOrPut(unit.key) { mutableSetOf() }
        dependencies.getOrPut(unit.key) { mutableSetOf() }
    }

    /**
     * Records that [dependent] reads [dependency]. Unknown units are
     * created with default cost so edges can be added in any order.
     */
    public fun addEdge(
        dependency: String,
        dependent: String,
    ) {
        if (dependency !in units) addUnit(DeepUnit(dependency, "unknown"))
        if (dependent !in units) addUnit(DeepUnit(dependent, "unknown"))
        dependents.getValue(dependency).add(dependent)
        dependencies.getValue(dependent).add(dependency)
    }

    /**
     * All registered units, in registration order.
     */
    public fun allUnits(): List<DeepUnit> = units.values.toList()

    /**
     * Unit by key, or null.
     */
    public fun unit(key: String): DeepUnit? = units[key]

    /**
     * Direct dependents of [key]: units that read it.
     */
    public fun dependentsOf(key: String): Set<String> = dependents[key]?.toSet() ?: emptySet()

    /**
     * Direct dependencies of [key]: units it reads.
     */
    public fun dependenciesOf(key: String): Set<String> = dependencies[key]?.toSet() ?: emptySet()

    /**
     * Transitive dependents of [keys], including the keys themselves.
     *
     * This is the dirty set of an edit touching [keys]: everything that
     * could observe the change, computed by breadth-first propagation.
     */
    public fun transitiveDependents(keys: Collection<String>): Set<String> {
        val seen = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        for (key in keys) {
            if (key in units && seen.add(key)) queue.add(key)
        }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in dependents[current] ?: emptySet()) {
                if (seen.add(next)) queue.add(next)
            }
        }
        return seen
    }

    /**
     * Transitive dependencies of [key], including itself: everything that
     * must be computed before [key] can be.
     */
    public fun transitiveDependencies(key: String): Set<String> {
        val seen = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        if (key in units) {
            seen.add(key)
            queue.add(key)
        }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in dependencies[current] ?: emptySet()) {
                if (seen.add(next)) queue.add(next)
            }
        }
        return seen
    }

    /**
     * Topological order of [subset] respecting dependencies inside it.
     *
     * Units in cycles are appended in key order at the end and reported by
     * [findCycle]; scheduling never silently drops a unit.
     */
    public fun topologicalOrder(subset: Collection<String>): List<String> {
        val wanted = subset.filter { it in units }.toSet()
        val indegree = mutableMapOf<String, Int>()
        for (key in wanted) {
            indegree[key] = (dependencies[key] ?: emptySet()).count { it in wanted }
        }
        val ready = ArrayDeque<String>()
        ready.addAll(wanted.filter { (indegree[it] ?: 0) == 0 }.sorted())
        val order = mutableListOf<String>()
        while (ready.isNotEmpty()) {
            val current = ready.removeFirst()
            order.add(current)
            val freed = mutableListOf<String>()
            for (next in dependents[current] ?: emptySet()) {
                if (next !in wanted) continue
                val remaining = (indegree[next] ?: 0) - 1
                indegree[next] = remaining
                if (remaining == 0) freed.add(next)
            }
            ready.addAll(freed.sorted())
        }
        if (order.size < wanted.size) {
            order.addAll((wanted - order.toSet()).sorted())
        }
        return order
    }

    /**
     * One dependency cycle as a key path, or empty when acyclic.
     */
    public fun findCycle(): List<String> {
        val state = mutableMapOf<String, Int>()
        val stack = mutableListOf<String>()
        var cycle: List<String> = emptyList()

        fun visit(key: String) {
            if (cycle.isNotEmpty()) return
            state[key] = 1
            stack.add(key)
            for (next in (dependents[key] ?: emptySet()).sorted()) {
                if (cycle.isNotEmpty()) return
                when (state[next] ?: 0) {
                    0 -> {
                        visit(next)
                    }

                    1 -> {
                        val start = stack.indexOf(next)
                        cycle = stack.subList(start, stack.size).toList() + next
                        return
                    }
                }
            }
            stack.removeAt(stack.size - 1)
            state[key] = 2
        }
        for (key in units.keys.sorted()) {
            if ((state[key] ?: 0) == 0) visit(key)
            if (cycle.isNotEmpty()) break
        }
        return cycle
    }

    /**
     * True when the graph has no dependency cycle.
     */
    public val isAcyclic: Boolean get() = findCycle().isEmpty()

    /**
     * Longest dependency chain length; the critical path lower bound.
     */
    public fun criticalPathLength(): Int {
        val memo = mutableMapOf<String, Int>()

        fun depth(
            key: String,
            visiting: Set<String>,
        ): Int {
            memo[key]?.let { return it }
            if (key in visiting) return 0
            val deps = dependencies[key] ?: emptySet()
            val result =
                if (deps.isEmpty()) {
                    1
                } else {
                    1 + deps.maxOf { depth(it, visiting + key) }
                }
            memo[key] = result
            return result
        }
        return units.keys.maxOfOrNull { depth(it, emptySet()) } ?: 0
    }

    /**
     * Units grouped into parallel waves: wave zero has no dependencies,
     * each later wave depends only on earlier waves.
     */
    public fun parallelWaves(subset: Collection<String>): List<List<String>> {
        val wanted = subset.filter { it in units }.toSet()
        val placed = mutableSetOf<String>()
        val waves = mutableListOf<List<String>>()
        while (placed.size < wanted.size) {
            val wave =
                wanted
                    .filter { key ->
                        key !in placed &&
                            (dependencies[key] ?: emptySet()).all { it !in wanted || it in placed }
                    }.sorted()
            if (wave.isEmpty()) {
                waves.add((wanted - placed).sorted())
                break
            }
            waves.add(wave)
            placed.addAll(wave)
        }
        return waves
    }

    /**
     * Total cost of recomputing [keys].
     */
    public fun costOf(keys: Collection<String>): Double = keys.sumOf { units[it]?.cost ?: 0.0 }

    /**
     * Fan-out ranking: units whose change dirties the most others.
     */
    public fun rankedByBlastRadius(limit: Int): List<Pair<String, Int>> =
        units.keys
            .map { it to transitiveDependents(listOf(it)).size }
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first },
            ).take(max(0, limit))
}

/**
 * Builds the incremental dependency graph for a document.
 *
 * Units are tokens, components, screens and individual nodes. Edges encode
 * real reads: a node depends on tokens it references and on the component
 * it instantiates, a parent depends on its children for layout, a screen
 * depends on its root, and a token depends on tokens it aliases.
 */
public object DeepGraphBuilder {
    /**
     * Unit key for a theme token.
     */
    public fun tokenKey(name: String): String = "token:" + name

    /**
     * Unit key for a component by name.
     */
    public fun componentKey(name: String): String = "component:" + name

    /**
     * Unit key for a screen.
     */
    public fun screenKey(id: MtId): String = "screen:" + id.value

    /**
     * Unit key for a node inside an owner tree.
     */
    public fun nodeKey(
        ownerKey: String,
        nodeId: MtId,
    ): String = "node:" + ownerKey + ":" + nodeId.value

    /**
     * Full dependency graph for [document], with structural input hashes.
     */
    public fun build(document: MtDocument): DeepDependencyGraph {
        val graph = DeepDependencyGraph()
        val index = DeepIrIndex.of(document)
        for ((name, value) in document.theme.tokens) {
            graph.addUnit(
                DeepUnit(
                    key = tokenKey(name),
                    kind = "token",
                    cost = 0.1,
                    inputHash =
                        DeepStructuralHash.fnv1a(
                            DeepStructuralHash.canonicalValue(value),
                        ),
                ),
            )
            for (referenced in DeepReferences.ofValue(value).tokenNames) {
                graph.addEdge(tokenKey(referenced), tokenKey(name))
            }
        }
        for (component in document.components) {
            graph.addUnit(
                DeepUnit(
                    key = componentKey(component.name),
                    kind = "component",
                    cost = DeepTreeTransforms.size(component.root).toDouble(),
                    inputHash = DeepStructuralHash.merkleHash(component.root),
                ),
            )
        }
        for (screen in document.screens) {
            graph.addUnit(
                DeepUnit(
                    key = screenKey(screen.id),
                    kind = "screen",
                    cost = DeepTreeTransforms.size(screen.root).toDouble(),
                    inputHash = DeepStructuralHash.merkleHash(screen.root),
                ),
            )
        }
        for (entry in index.entries) {
            val key = nodeKey(entry.ownerKey, entry.node.id)
            graph.addUnit(
                DeepUnit(
                    key = key,
                    kind = "node",
                    cost = entry.profile.totalCost.toDouble(),
                    inputHash = DeepStructuralHash.merkleHash(entry.node),
                ),
            )
            for (token in DeepReferences.ofNode(entry.node).tokenNames) {
                graph.addEdge(tokenKey(token), key)
            }
            if (entry.node.kind == "ComponentInstance") {
                val name = entry.node.textProp("component")
                if (name.isNotEmpty()) {
                    graph.addEdge(componentKey(name), key)
                }
            }
            val parentId = entry.parentId
            if (parentId != null) {
                graph.addEdge(key, nodeKey(entry.ownerKey, parentId))
            } else if (entry.screenId != null) {
                graph.addEdge(key, screenKey(entry.screenId))
            } else if (entry.componentId != null) {
                val component = document.component(entry.componentId)
                if (component != null) {
                    graph.addEdge(key, componentKey(component.name))
                }
            }
        }
        return graph
    }
}

/**
 * Bounded memoization cache keyed by unit and structural input hash.
 *
 * A hit requires the exact hash, so a changed input can never return a
 * stale value; eviction is least-recently-used by access order.
 */
public class DeepMemoCache<V>(
    private val capacity: Int,
) {
    init {
        require(capacity > 0) { "capacity must be positive" }
    }

    private data class Slot<V>(
        val inputHash: Long,
        val value: V,
    )

    private val slots = LinkedHashMap<String, Slot<V>>()

    /**
     * Number of lookups served from cache.
     */
    public var hits: Int = 0
        private set

    /**
     * Number of lookups that required recomputation.
     */
    public var misses: Int = 0
        private set

    /**
     * Number of entries evicted for capacity.
     */
    public var evictions: Int = 0
        private set

    /**
     * Current entry count.
     */
    public val size: Int get() = slots.size

    /**
     * Hit rate zero to one; zero before any lookup.
     */
    public val hitRate: Double
        get() = if (hits + misses == 0) 0.0 else hits.toDouble() / (hits + misses)

    /**
     * Cached value for [key] when [inputHash] matches, else null.
     */
    public fun get(
        key: String,
        inputHash: Long,
    ): V? {
        val slot = slots[key]
        if (slot == null || slot.inputHash != inputHash) {
            misses += 1
            return null
        }
        hits += 1
        slots.remove(key)
        slots[key] = slot
        return slot.value
    }

    /**
     * Stores [value] for [key] under [inputHash], evicting LRU overflow.
     */
    public fun put(
        key: String,
        inputHash: Long,
        value: V,
    ) {
        slots.remove(key)
        slots[key] = Slot(inputHash, value)
        while (slots.size > capacity) {
            val eldest = slots.keys.first()
            slots.remove(eldest)
            evictions += 1
        }
    }

    /**
     * Returns the cached value or computes, stores and returns it.
     */
    public fun getOrCompute(
        key: String,
        inputHash: Long,
        compute: () -> V,
    ): V {
        get(key, inputHash)?.let { return it }
        val value = compute()
        put(key, inputHash, value)
        return value
    }

    /**
     * Drops one entry; returns true when it existed.
     */
    public fun invalidate(key: String): Boolean = slots.remove(key) != null

    /**
     * Drops every entry whose key starts with [prefix]; returns the count.
     */
    public fun invalidatePrefix(prefix: String): Int {
        val doomed = slots.keys.filter { it.startsWith(prefix) }
        doomed.forEach { slots.remove(it) }
        return doomed.size
    }

    /**
     * Drops all entries and resets statistics.
     */
    public fun clear() {
        slots.clear()
        hits = 0
        misses = 0
        evictions = 0
    }

    /**
     * Keys from least to most recently used.
     */
    public fun keysByRecency(): List<String> = slots.keys.toList()
}

/**
 * One planned recomputation step.
 */
public data class DeepRecomputeStep(
    val unitKey: String,
    val reason: String,
    val cost: Double,
    val wave: Int,
)

/**
 * A recomputation plan: ordered steps, waves and total cost.
 */
public data class DeepRecomputePlan(
    val steps: List<DeepRecomputeStep>,
    val dirtyUnits: Set<String>,
    val totalCost: Double,
    val fullCost: Double,
) {
    /**
     * Fraction of full recomputation cost this plan saves, zero to one.
     */
    val savingRatio: Double
        get() = if (fullCost <= 0.0) 0.0 else 1.0 - totalCost / fullCost

    /**
     * Steps grouped by parallel wave.
     */
    public fun waves(): List<List<DeepRecomputeStep>> =
        steps
            .groupBy { it.wave }
            .entries
            .sortedBy { it.key }
            .map { it.value }

    /**
     * True when nothing needs recomputation.
     */
    val isEmpty: Boolean get() = steps.isEmpty()
}

/**
 * Incremental recomputation planner over a dependency graph.
 *
 * The planner diffs input hashes between two graph snapshots: units whose
 * hash changed, plus everything downstream of them, are dirty. Units whose
 * hash is unchanged cut propagation, which is the early-exit that makes
 * incremental builds fast when an edit is cosmetic.
 */
public object DeepIncrementalPlanner {
    /**
     * Dirty units when [changedKeys] change, by pure graph propagation.
     */
    public fun dirtyFrom(
        graph: DeepDependencyGraph,
        changedKeys: Collection<String>,
    ): Set<String> = graph.transitiveDependents(changedKeys)

    /**
     * Keys whose input hash differs between two snapshots, including added
     * and removed units.
     */
    public fun changedUnits(
        before: DeepDependencyGraph,
        after: DeepDependencyGraph,
    ): Set<String> {
        val beforeHashes = before.allUnits().associate { it.key to it.inputHash }
        val afterHashes = after.allUnits().associate { it.key to it.inputHash }
        val changed = mutableSetOf<String>()
        for ((key, hash) in afterHashes) {
            if (beforeHashes[key] != hash) changed.add(key)
        }
        for (key in beforeHashes.keys) {
            if (key !in afterHashes) changed.add(key)
        }
        return changed
    }

    /**
     * Plan for moving from [before] to [after] document snapshots.
     *
     * Propagation uses the after graph; removed units are reported dirty
     * only through their former dependents, approximated by the before
     * graph dependents that still exist.
     */
    public fun plan(
        before: DeepDependencyGraph,
        after: DeepDependencyGraph,
    ): DeepRecomputePlan {
        val changed = changedUnits(before, after)
        val presentChanged = changed.filter { after.unit(it) != null }
        val dirty = after.transitiveDependents(presentChanged).toMutableSet()
        for (removed in changed.filter { after.unit(it) == null }) {
            for (dependent in before.dependentsOf(removed)) {
                if (after.unit(dependent) != null) {
                    dirty.addAll(after.transitiveDependents(listOf(dependent)))
                }
            }
        }
        return planForDirty(after, dirty, changed)
    }

    /**
     * Plan for an explicit dirty set, ordered into parallel waves.
     */
    public fun planForDirty(
        graph: DeepDependencyGraph,
        dirty: Set<String>,
        roots: Set<String> = dirty,
    ): DeepRecomputePlan {
        val waves = graph.parallelWaves(dirty)
        val steps = mutableListOf<DeepRecomputeStep>()
        waves.forEachIndexed { waveIndex, wave ->
            for (key in wave) {
                steps.add(
                    DeepRecomputeStep(
                        unitKey = key,
                        reason = if (key in roots) "input changed" else "depends on changed unit",
                        cost = graph.unit(key)?.cost ?: 0.0,
                        wave = waveIndex,
                    ),
                )
            }
        }
        return DeepRecomputePlan(
            steps = steps,
            dirtyUnits = dirty,
            totalCost = graph.costOf(dirty),
            fullCost = graph.costOf(graph.allUnits().map { it.key }),
        )
    }

    /**
     * Plan for editing one node property, honoring invalidation scope.
     *
     * A paint-only change dirties the node and its ancestors up to the
     * screen but not sibling subtrees; a layout change also dirties the
     * parent chain because siblings may move.
     */
    public fun planNodeEdit(
        document: MtDocument,
        ownerKey: String,
        nodeId: MtId,
        changedProperties: Collection<String>,
    ): DeepRecomputePlan {
        val graph = DeepGraphBuilder.build(document)
        val index = DeepIrIndex.of(document)
        val entry =
            index.entry(ownerKey, nodeId)
                ?: return DeepRecomputePlan(emptyList(), emptySet(), 0.0, 0.0)
        val scope = DeepPropSemantics.scopeFor(changedProperties)
        val dirty = mutableSetOf<String>()
        dirty.add(DeepGraphBuilder.nodeKey(ownerKey, nodeId))
        if (scope.reachesDescendants) {
            for (descendant in index.descendantsOf(entry)) {
                dirty.add(DeepGraphBuilder.nodeKey(ownerKey, descendant.node.id))
            }
        }
        for (ancestor in index.ancestorsOf(entry)) {
            dirty.add(DeepGraphBuilder.nodeKey(ownerKey, ancestor.node.id))
            if (scope.includesLayout) {
                for (sibling in index.childrenOf(ancestor)) {
                    dirty.add(DeepGraphBuilder.nodeKey(ownerKey, sibling.node.id))
                }
            }
        }
        entry.screenId?.let { dirty.add(DeepGraphBuilder.screenKey(it)) }
        entry.componentId?.let { componentId ->
            document.component(componentId)?.let {
                dirty.add(DeepGraphBuilder.componentKey(it.name))
            }
        }
        return planForDirty(graph, dirty, setOf(DeepGraphBuilder.nodeKey(ownerKey, nodeId)))
    }

    /**
     * Plan for changing one theme token value.
     */
    public fun planTokenEdit(
        document: MtDocument,
        tokenName: String,
    ): DeepRecomputePlan {
        val graph = DeepGraphBuilder.build(document)
        val dirty =
            graph.transitiveDependents(
                listOf(DeepGraphBuilder.tokenKey(tokenName)),
            )
        return planForDirty(graph, dirty, setOf(DeepGraphBuilder.tokenKey(tokenName)))
    }

    /**
     * Coalesces several edits into one plan, deduplicating dirty units.
     */
    public fun coalesce(
        graph: DeepDependencyGraph,
        plans: List<DeepRecomputePlan>,
    ): DeepRecomputePlan {
        val dirty = plans.flatMap { it.dirtyUnits }.toSet()
        return planForDirty(graph, dirty)
    }

    /**
     * Findings when the graph has a cycle or a unit dirties most of the
     * document, both of which defeat incrementality.
     */
    public fun analyze(document: MtDocument): DeepReport {
        val graph = DeepGraphBuilder.build(document)
        val index = DeepIrIndex.of(document)
        val findings = mutableListOf<DeepFinding>()
        val cycle = graph.findCycle()
        if (cycle.isNotEmpty()) {
            findings.add(
                DeepFinding(
                    ruleId = "incremental-cycle",
                    category = DeepCategory.INCREMENTAL,
                    severity = DeepSeverity.ERROR,
                    message = "Dependency cycle: " + cycle.joinToString(" -> "),
                    path = cycle.first(),
                    evidence = mapOf("cycle" to cycle.joinToString(",")),
                    remediation =
                        "Break the cycle; components must not instantiate " +
                            "themselves through any chain.",
                    score = 90.0,
                ),
            )
        }
        val total = graph.allUnits().size
        if (total > 0) {
            for ((key, blast) in graph.rankedByBlastRadius(5)) {
                if (blast.toDouble() / total > 0.6 && total > 20) {
                    findings.add(
                        DeepFinding(
                            ruleId = "incremental-hot-unit",
                            category = DeepCategory.INCREMENTAL,
                            severity = DeepSeverity.WARNING,
                            message =
                                "Changing " + key + " dirties " + blast +
                                    " of " + total + " units",
                            path = key,
                            evidence =
                                mapOf(
                                    "blastRadius" to blast.toString(),
                                    "units" to total.toString(),
                                ),
                            remediation = "Split the unit or narrow what depends on it.",
                            score = 65.0,
                        ),
                    )
                }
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
 * Stateful incremental session: holds the last graph and memo cache, and
 * plans each successive document version against the previous one.
 */
public class DeepIncrementalSession(
    private val cacheCapacity: Int = 512,
) {
    private var lastGraph: DeepDependencyGraph? = null

    /**
     * Memo cache shared across versions of the session.
     */
    public val cache: DeepMemoCache<String> = DeepMemoCache(cacheCapacity)

    /**
     * Number of document versions submitted.
     */
    public var versions: Int = 0
        private set

    /**
     * Submits a new document version and returns its recomputation plan.
     * The first version plans a full computation.
     */
    public fun submit(document: MtDocument): DeepRecomputePlan {
        val graph = DeepGraphBuilder.build(document)
        val previous = lastGraph
        val plan =
            if (previous == null) {
                DeepIncrementalPlanner.planForDirty(
                    graph,
                    graph.allUnits().map { it.key }.toSet(),
                )
            } else {
                DeepIncrementalPlanner.plan(previous, graph)
            }
        for (step in plan.steps) {
            cache.invalidate(step.unitKey)
        }
        lastGraph = graph
        versions += 1
        return plan
    }

    /**
     * Current graph snapshot, or null before the first submission.
     */
    public fun currentGraph(): DeepDependencyGraph? = lastGraph

    /**
     * Forgets all state; the next submission is a full computation.
     */
    public fun reset() {
        lastGraph = null
        cache.clear()
        versions = 0
    }
}

/**
 * Structural hashing of values and nodes for memoization keys.
 */
public object DeepMemoKeys {
    /**
     * Memo key for a node subtree computation.
     */
    public fun forNode(
        node: MtNode,
        computation: String,
    ): Pair<String, Long> = computation + ":" + node.id.value to DeepStructuralHash.merkleHash(node)

    /**
     * Memo key for a screen computation.
     */
    public fun forScreen(
        document: MtDocument,
        screenId: MtId,
        computation: String,
    ): Pair<String, Long>? {
        val screen = document.screen(screenId) ?: return null
        return computation + ":screen:" + screenId.value to
            DeepStructuralHash.merkleHash(screen.root)
    }

    /**
     * Hash of a property assignment set, order independent.
     */
    public fun hashProps(node: MtNode): Long {
        var hash = DeepStructuralHash.fnv1a(node.kind)
        for (prop in node.props.sortedBy { it.name }) {
            hash =
                DeepStructuralHash.mix(
                    hash,
                    DeepStructuralHash.fnv1a(
                        prop.name + "=" + DeepStructuralHash.canonicalValue(prop.value),
                    ),
                )
        }
        return hash
    }

    /**
     * True when two nodes differ only in properties, not structure.
     */
    public fun sameShape(
        first: MtNode,
        second: MtNode,
    ): Boolean = DeepStructuralHash.shapeHash(first) == DeepStructuralHash.shapeHash(second)

    /**
     * Changed property names between two versions of one node.
     */
    public fun changedProps(
        before: MtNode,
        after: MtNode,
    ): Set<String> {
        val names = (before.props.map { it.name } + after.props.map { it.name }).toSet()
        return names
            .filter { name ->
                val oldValue =
                    before.prop(name)?.let {
                        DeepStructuralHash.canonicalValue(it)
                    }
                val newValue =
                    after.prop(name)?.let {
                        DeepStructuralHash.canonicalValue(it)
                    }
                oldValue != newValue
            }.toSet()
    }

    /**
     * Invalidation scope of the difference between two node versions.
     */
    public fun diffScope(
        before: MtNode,
        after: MtNode,
    ): DeepInvalidationScope {
        if (before.kind != after.kind || before.children.size != after.children.size) {
            return DeepInvalidationScope.SUBTREE_LAYOUT
        }
        return DeepPropSemantics.scopeFor(changedProps(before, after))
    }
}
