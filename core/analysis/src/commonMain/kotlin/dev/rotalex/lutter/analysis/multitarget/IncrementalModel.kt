package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Category of a build unit inside a document.
 */
public enum class UnitKind {
    SCREEN,
    COMPONENT,
    THEME,
    RESOURCE,
    DOCUMENT,
    TARGET_OUTPUT,
    ASSET,
}

/**
 * One incrementally rebuildable unit with its content hash.
 */
public data class BuildUnit(
    val id: String,
    val kind: UnitKind,
    val hash: String,
    val sizeBytes: Int = 0,
    val dependencies: Set<String> = emptySet(),
) {
    /**
     * Short hash for display.
     */
    public fun shortHash(): String = hash.take(12)
}

/**
 * Snapshot of every unit hash of a document at one point in time.
 */
public data class DocumentFingerprint(
    val documentId: String,
    val documentHash: String,
    val units: Map<String, BuildUnit>,
    val schemaVersion: Int = 1,
) {
    /**
     * Hash of one unit, or null when absent.
     */
    public fun hashOf(unitId: String): String? = units[unitId]?.hash

    /**
     * Unit ids of one kind.
     */
    public fun idsOfKind(kind: UnitKind): List<String> =
        units.values
            .filter { it.kind == kind }
            .map { it.id }
            .sorted()
}

/**
 * Builds fingerprints and dependency edges from a document.
 *
 * Screens depend on the theme, on components they instantiate and on
 * resources they reference; components depend on nested components.
 */
public object Fingerprinter {
    /**
     * Unit id for a screen.
     */
    public fun screenUnit(screenId: String): String = "screen:" + screenId

    /**
     * Unit id for a component.
     */
    public fun componentUnit(componentId: String): String = "component:" + componentId

    /**
     * Unit id for a resource.
     */
    public fun resourceUnit(resourceId: String): String = "resource:" + resourceId

    /**
     * Unit id of the shared theme.
     */
    public const val THEME_UNIT: String = "theme"

    /**
     * Unit id of the whole document.
     */
    public const val DOCUMENT_UNIT: String = "document"

    /**
     * Unit id for one target output of a screen.
     */
    public fun outputUnit(
        target: MtTarget,
        screenId: String,
    ): String = "output:" + target.name + ":" + screenId

    /**
     * Fingerprints a document.
     */
    public fun fingerprint(document: MtDocument): DocumentFingerprint {
        val units = LinkedHashMap<String, BuildUnit>()
        val themeCanonical = MtCanonical.theme(document.theme)
        units[THEME_UNIT] =
            BuildUnit(
                id = THEME_UNIT,
                kind = UnitKind.THEME,
                hash = MtHashing.sha256Hex(themeCanonical),
                sizeBytes = themeCanonical.length,
            )
        val componentByName = document.components.associateBy { it.name }
        val resourceByName = document.resources.associateBy { it.name }
        for (resource in document.resources) {
            val canonical = MtCanonical.resource(resource)
            units[resourceUnit(resource.id.value)] =
                BuildUnit(
                    id = resourceUnit(resource.id.value),
                    kind = UnitKind.RESOURCE,
                    hash = MtHashing.sha256Hex(canonical),
                    sizeBytes = canonical.length,
                )
        }
        for (component in document.components) {
            val canonical = MtCanonical.component(component)
            val dependencies = mutableSetOf(THEME_UNIT)
            for (node in component.root.flatten()) {
                referencedComponent(node, componentByName)?.let { dependencies += componentUnit(it) }
                referencedResource(node, resourceByName)?.let { dependencies += resourceUnit(it) }
            }
            dependencies -= componentUnit(component.id.value)
            units[componentUnit(component.id.value)] =
                BuildUnit(
                    id = componentUnit(component.id.value),
                    kind = UnitKind.COMPONENT,
                    hash = MtHashing.sha256Hex(canonical),
                    sizeBytes = canonical.length,
                    dependencies = dependencies,
                )
        }
        for (screen in document.screens) {
            val canonical = MtCanonical.screen(screen)
            val dependencies = mutableSetOf(THEME_UNIT)
            for (node in screen.root.flatten()) {
                referencedComponent(node, componentByName)?.let { dependencies += componentUnit(it) }
                referencedResource(node, resourceByName)?.let { dependencies += resourceUnit(it) }
            }
            units[screenUnit(screen.id.value)] =
                BuildUnit(
                    id = screenUnit(screen.id.value),
                    kind = UnitKind.SCREEN,
                    hash = MtHashing.sha256Hex(canonical),
                    sizeBytes = canonical.length,
                    dependencies = dependencies,
                )
        }
        val documentCanonical = MtCanonical.document(document)
        units[DOCUMENT_UNIT] =
            BuildUnit(
                id = DOCUMENT_UNIT,
                kind = UnitKind.DOCUMENT,
                hash = MtHashing.sha256Hex(documentCanonical),
                sizeBytes = documentCanonical.length,
                dependencies = units.keys.toSet(),
            )
        return DocumentFingerprint(
            documentId = document.id.value,
            documentHash = units.getValue(DOCUMENT_UNIT).hash,
            units = units,
            schemaVersion = document.schemaVersion,
        )
    }

    private fun referencedComponent(
        node: dev.rotalex.lutter.model.multitarget.MtNode,
        byName: Map<String, dev.rotalex.lutter.model.multitarget.MtComponent>,
    ): String? {
        if (node.kind != "ComponentInstance") return null
        val name = node.textProp("component").ifEmpty { node.textProp("name") }
        return byName[name]?.id?.value ?: name.ifEmpty { null }
    }

    private fun referencedResource(
        node: dev.rotalex.lutter.model.multitarget.MtNode,
        byName: Map<String, dev.rotalex.lutter.model.multitarget.MtResource>,
    ): String? {
        val src = node.textProp("src")
        if (src.isEmpty()) return null
        return byName[src]?.id?.value
    }
}

/**
 * Classification of a change between two fingerprints.
 */
public enum class ChangeKind {
    ADDED,
    REMOVED,
    MODIFIED,
    UNCHANGED,
}

/**
 * One unit level change.
 */
public data class UnitChange(
    val unitId: String,
    val kind: UnitKind,
    val change: ChangeKind,
    val oldHash: String? = null,
    val newHash: String? = null,
) {
    /**
     * Returns true when the unit needs rebuilding.
     */
    public fun needsRebuild(): Boolean = change != ChangeKind.UNCHANGED
}

/**
 * Diff between two document fingerprints.
 */
public data class FingerprintDiff(
    val changes: List<UnitChange>,
) {
    /**
     * Changed unit ids.
     */
    public fun changedIds(): Set<String> = changes.filter { it.needsRebuild() }.map { it.unitId }.toSet()

    /**
     * Returns true when nothing changed.
     */
    public fun isEmpty(): Boolean = changes.none { it.needsRebuild() }

    /**
     * Changes of one kind.
     */
    public fun ofKind(kind: UnitKind): List<UnitChange> = changes.filter { it.kind == kind && it.needsRebuild() }

    /**
     * Human readable summary lines.
     */
    public fun summary(): List<String> =
        changes.filter { it.needsRebuild() }.map { change ->
            change.change.name.lowercase() + " " + change.unitId
        }
}

/**
 * Diffs two fingerprints unit by unit.
 */
public fun diffFingerprints(
    old: DocumentFingerprint,
    new: DocumentFingerprint,
): FingerprintDiff {
    val ids = (old.units.keys + new.units.keys).sorted()
    val changes =
        ids.map { id ->
            val before = old.units[id]
            val after = new.units[id]
            when {
                before == null && after != null -> {
                    UnitChange(id, after.kind, ChangeKind.ADDED, null, after.hash)
                }

                before != null && after == null -> {
                    UnitChange(id, before.kind, ChangeKind.REMOVED, before.hash, null)
                }

                before != null && after != null && before.hash != after.hash -> {
                    UnitChange(id, after.kind, ChangeKind.MODIFIED, before.hash, after.hash)
                }

                else -> {
                    UnitChange(id, after?.kind ?: before!!.kind, ChangeKind.UNCHANGED, before?.hash, after?.hash)
                }
            }
        }
    return FingerprintDiff(changes)
}

/**
 * Directed dependency graph with invalidation propagation.
 */
public class DependencyGraph(
    units: Collection<BuildUnit>,
) {
    private val byId: Map<String, BuildUnit> = units.associateBy { it.id }
    private val dependents: Map<String, Set<String>>

    init {
        val reverse = HashMap<String, MutableSet<String>>()
        for (unit in units) {
            for (dependency in unit.dependencies) {
                reverse.getOrPut(dependency) { mutableSetOf() } += unit.id
            }
        }
        dependents = reverse
    }

    /**
     * Unit ids known to the graph.
     */
    public fun ids(): Set<String> = byId.keys

    /**
     * Direct dependencies of a unit.
     */
    public fun dependenciesOf(unitId: String): Set<String> = byId[unitId]?.dependencies ?: emptySet()

    /**
     * Direct dependents of a unit.
     */
    public fun dependentsOf(unitId: String): Set<String> = dependents[unitId] ?: emptySet()

    /**
     * Transitive dependents: everything invalidated when the seeds change.
     */
    public fun invalidatedBy(seeds: Collection<String>): Set<String> {
        val result = LinkedHashSet<String>()
        val queue = ArrayDeque<String>()
        for (seed in seeds) {
            if (result.add(seed)) queue.addLast(seed)
        }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (dependent in dependentsOf(current)) {
                if (result.add(dependent)) queue.addLast(dependent)
            }
        }
        return result
    }

    /**
     * Transitive dependencies of a unit, excluding itself unless cyclic.
     */
    public fun transitiveDependencies(unitId: String): Set<String> {
        val result = LinkedHashSet<String>()
        val queue = ArrayDeque<String>()
        queue.addAll(dependenciesOf(unitId))
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (result.add(current)) queue.addAll(dependenciesOf(current))
        }
        return result
    }

    /**
     * Dependency cycles as strongly connected groups, empty when acyclic.
     */
    public fun cycles(): List<List<String>> {
        val index = HashMap<String, Int>()
        val low = HashMap<String, Int>()
        val onStack = mutableSetOf<String>()
        val stack = ArrayDeque<String>()
        val groups = mutableListOf<List<String>>()
        var counter = 0

        fun visit(node: String) {
            index[node] = counter
            low[node] = counter
            counter++
            stack.addLast(node)
            onStack += node
            for (dependency in dependenciesOf(node)) {
                if (dependency !in byId) continue
                if (dependency !in index) {
                    visit(dependency)
                    low[node] = minOf(low[node] ?: 0, low[dependency] ?: 0)
                } else if (dependency in onStack) {
                    low[node] = minOf(low[node] ?: 0, index[dependency] ?: 0)
                }
            }
            if (low[node] == index[node]) {
                val group = mutableListOf<String>()
                while (true) {
                    val member = stack.removeLast()
                    onStack -= member
                    group += member
                    if (member == node) break
                }
                if (group.size > 1 || node in dependenciesOf(node)) groups += group.sorted()
            }
        }
        for (id in byId.keys.sorted()) {
            if (id !in index) visit(id)
        }
        return groups
    }

    /**
     * Topological rebuild order for a subset, dependencies first.
     *
     * Cyclic leftovers are appended in id order so planning never deadlocks;
     * cycles are reported separately by cycles().
     */
    public fun rebuildOrder(subset: Collection<String>): List<String> {
        val wanted = subset.filter { it in byId }.toSet()
        val indegree = HashMap<String, Int>()
        for (id in wanted) {
            indegree[id] = dependenciesOf(id).count { it in wanted }
        }
        val queue = ArrayDeque<String>()
        queue.addAll(wanted.filter { (indegree[it] ?: 0) == 0 }.sorted())
        val order = mutableListOf<String>()
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            order += current
            for (dependent in dependentsOf(current).filter { it in wanted }.sorted()) {
                val updated = (indegree[dependent] ?: 0) - 1
                indegree[dependent] = updated
                if (updated == 0) queue.addLast(dependent)
            }
        }
        val leftover = wanted.filter { it !in order }.sorted()
        return order + leftover
    }

    /**
     * Parallel levels: units in one level only depend on earlier levels.
     */
    public fun parallelLevels(subset: Collection<String>): List<List<String>> {
        val remaining = subset.filter { it in byId }.toMutableSet()
        val levels = mutableListOf<List<String>>()
        val done = mutableSetOf<String>()
        while (remaining.isNotEmpty()) {
            val level =
                remaining
                    .filter { id ->
                        dependenciesOf(id).all { it !in remaining }
                    }.sorted()
            if (level.isEmpty()) {
                levels += remaining.sorted()
                break
            }
            levels += level
            done += level
            remaining -= level.toSet()
        }
        return levels
    }

    /**
     * Longest dependency chain length ending at a unit.
     */
    public fun depthOf(
        unitId: String,
        seen: Set<String> = emptySet(),
    ): Int {
        if (unitId in seen) return 0
        val dependencies = dependenciesOf(unitId).filter { it in byId }
        if (dependencies.isEmpty()) return 1
        return 1 + dependencies.maxOf { depthOf(it, seen + unitId) }
    }

    /**
     * Critical path: the longest dependency chain in the graph.
     */
    public fun criticalPath(): List<String> {
        var best: List<String> = emptyList()

        fun chain(
            unitId: String,
            seen: Set<String>,
        ): List<String> {
            if (unitId in seen) return emptyList()
            val dependencies = dependenciesOf(unitId).filter { it in byId }
            val longest = dependencies.map { chain(it, seen + unitId) }.maxByOrNull { it.size } ?: emptyList()
            return longest + unitId
        }
        for (id in byId.keys) {
            val candidate = chain(id, emptySet())
            if (candidate.size > best.size) best = candidate
        }
        return best
    }

    /**
     * Units nothing depends on.
     */
    public fun roots(): Set<String> = byId.keys.filter { dependentsOf(it).isEmpty() }.toSet()

    /**
     * Units with no dependencies.
     */
    public fun leaves(): Set<String> =
        byId.values
            .filter { it.dependencies.isEmpty() }
            .map { it.id }
            .toSet()
}

/**
 * Reason a unit is scheduled for rebuild.
 */
public enum class RebuildReason {
    CHANGED,
    DEPENDENCY_CHANGED,
    ADDED,
    CACHE_MISS,
    FORCED,
    TARGET_NEW,
}

/**
 * One scheduled rebuild step.
 */
public data class RebuildStep(
    val unitId: String,
    val kind: UnitKind,
    val reason: RebuildReason,
    val level: Int,
    val hash: String,
)

/**
 * Incremental rebuild plan between two fingerprints.
 */
public data class RebuildPlan(
    val steps: List<RebuildStep>,
    val skipped: List<String>,
    val removed: List<String>,
    val levels: List<List<String>>,
) {
    /**
     * Returns true when nothing needs rebuilding.
     */
    public fun isNoOp(): Boolean = steps.isEmpty()

    /**
     * Fraction of units skipped, between zero and one.
     */
    public fun skipRatio(): Double {
        val total = steps.size + skipped.size
        return if (total == 0) 1.0 else skipped.size.toDouble() / total
    }

    /**
     * Steps grouped by reason.
     */
    public fun byReason(): Map<RebuildReason, List<RebuildStep>> = steps.groupBy { it.reason }
}

/**
 * Plans an incremental rebuild: changed units plus their dependents.
 */
public fun planRebuild(
    old: DocumentFingerprint?,
    new: DocumentFingerprint,
    forced: Set<String> = emptySet(),
): RebuildPlan {
    val graph = DependencyGraph(new.units.values)
    if (old == null) {
        val order = graph.rebuildOrder(new.units.keys)
        val levels = graph.parallelLevels(new.units.keys)
        val levelOf = levels.withIndex().flatMap { (level, ids) -> ids.map { it to level } }.toMap()
        return RebuildPlan(
            steps =
                order.map { id ->
                    val unit = new.units.getValue(id)
                    RebuildStep(id, unit.kind, RebuildReason.ADDED, levelOf[id] ?: 0, unit.hash)
                },
            skipped = emptyList(),
            removed = emptyList(),
            levels = levels,
        )
    }
    val diff = diffFingerprints(old, new)
    val directlyChanged =
        diff.changes
            .filter { it.change == ChangeKind.MODIFIED || it.change == ChangeKind.ADDED }
            .map { it.unitId }
            .toSet()
    val removed = diff.changes.filter { it.change == ChangeKind.REMOVED }.map { it.unitId }
    val invalidated = graph.invalidatedBy(directlyChanged + forced)
    val order = graph.rebuildOrder(invalidated)
    val levels = graph.parallelLevels(invalidated)
    val levelOf = levels.withIndex().flatMap { (level, ids) -> ids.map { it to level } }.toMap()
    val steps =
        order.map { id ->
            val unit = new.units.getValue(id)
            val reason =
                when {
                    id in forced && id !in directlyChanged -> RebuildReason.FORCED
                    diff.changes.firstOrNull { it.unitId == id }?.change == ChangeKind.ADDED -> RebuildReason.ADDED
                    id in directlyChanged -> RebuildReason.CHANGED
                    else -> RebuildReason.DEPENDENCY_CHANGED
                }
            RebuildStep(id, unit.kind, reason, levelOf[id] ?: 0, unit.hash)
        }
    val skipped =
        new.units.keys
            .filter { it !in invalidated }
            .sorted()
    return RebuildPlan(steps, skipped, removed.sorted(), levels)
}

/**
 * Impact of a change category on each generation target.
 */
public enum class ChangeCategory {
    STRUCTURE,
    TEXT,
    STYLE,
    THEME_TOKEN,
    RESOURCE,
    ROUTE,
    COMPONENT_API,
    SCHEMA,
}

/**
 * Classifies which categories a node level edit belongs to from prop names.
 */
public fun classifyPropChange(propName: String): ChangeCategory =
    when (propName) {
        "text", "label", "placeholder", "contentDescription" -> ChangeCategory.TEXT

        "color", "background", "fontSize", "fontWeight", "padding", "margin", "gap",
        "cornerRadius", "elevation", "alignment", "arrangement",
        -> ChangeCategory.STYLE

        "route", "onClick" -> ChangeCategory.ROUTE

        "src", "icon" -> ChangeCategory.RESOURCE

        else -> ChangeCategory.STRUCTURE
    }

/**
 * Whether a category forces regeneration for a target, or only relayout.
 */
public fun categoryForcesRegeneration(
    category: ChangeCategory,
    target: MtTarget,
): Boolean =
    when (category) {
        ChangeCategory.TEXT -> true
        ChangeCategory.STYLE -> target != MtTarget.HTML_CSS
        ChangeCategory.THEME_TOKEN -> true
        ChangeCategory.RESOURCE -> true
        ChangeCategory.ROUTE -> true
        ChangeCategory.COMPONENT_API -> true
        ChangeCategory.SCHEMA -> true
        ChangeCategory.STRUCTURE -> true
    }
