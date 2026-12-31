package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget

/** One navigation edge between screens, from a route prop on a node. */
public data class MtNavEdge(
    val fromScreenId: MtId,
    val toRoute: String,
    val nodeId: MtId,
    val kind: String,
)

/**
 * Navigation graph analysis for multi-target preview (idea 41 companion):
 * edges come from route props, and the analysis finds unreachable
 * screens, dead ends, missing destinations and cycles, which differ in
 * impact per target navigation style.
 */
public data class MtNavigationGraph(
    val screenRoutes: Map<MtId, String>,
    val edges: List<MtNavEdge>,
    val startScreenId: MtId?,
) {
    /** Route to screen id lookup. */
    val byRoute: Map<String, MtId>
        get() = screenRoutes.entries.associate { it.value to it.key }

    /** Edges leaving a screen. */
    public fun outgoing(screenId: MtId): List<MtNavEdge> = edges.filter { it.fromScreenId == screenId }

    /** Edges entering a screen by route. */
    public fun incoming(screenId: MtId): List<MtNavEdge> {
        val route = screenRoutes[screenId] ?: return emptyList()
        return edges.filter { it.toRoute == route }
    }

    /** Routes referenced but not defined by any screen. */
    public fun missingDestinations(): List<String> =
        edges
            .map { it.toRoute }
            .filter { it !in byRoute }
            .distinct()
            .sorted()

    /** Screens reachable from the start screen following edges. */
    public fun reachable(): Set<MtId> {
        val start = startScreenId ?: return emptySet()
        val visited = mutableSetOf<MtId>()
        val queue = ArrayDeque<MtId>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (!visited.add(current)) continue
            for (edge in outgoing(current)) {
                byRoute[edge.toRoute]?.let { queue.add(it) }
            }
        }
        return visited
    }

    /** Screens not reachable from start and not the start itself. */
    public fun unreachable(): List<MtId> {
        val reachable = reachable()
        return screenRoutes.keys.filter { it !in reachable }
    }

    /** Screens with no outgoing navigation. */
    public fun deadEnds(): List<MtId> = screenRoutes.keys.filter { outgoing(it).isEmpty() }

    /**
     * Shortest path of screen ids from start to [targetId], empty when
     * unreachable. Used by prototype preview to simulate navigation.
     */
    public fun pathTo(targetId: MtId): List<MtId> {
        val start = startScreenId ?: return emptyList()
        if (start == targetId) return listOf(start)
        val previous = mutableMapOf<MtId, MtId>()
        val queue = ArrayDeque<MtId>()
        val visited = mutableSetOf(start)
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in outgoing(current)) {
                val next = byRoute[edge.toRoute] ?: continue
                if (visited.add(next)) {
                    previous[next] = current
                    if (next == targetId) {
                        val path = mutableListOf(targetId)
                        var cursor = targetId
                        while (cursor != start) {
                            cursor = previous.getValue(cursor)
                            path.add(cursor)
                        }
                        return path.reversed()
                    }
                    queue.add(next)
                }
            }
        }
        return emptyList()
    }

    /** True when the graph has a navigation cycle. */
    public fun hasCycle(): Boolean {
        val state = mutableMapOf<MtId, Int>()

        fun visit(id: MtId): Boolean {
            state[id] = 1
            for (edge in outgoing(id)) {
                val next = byRoute[edge.toRoute] ?: continue
                when (state[next]) {
                    1 -> return true
                    null -> if (visit(next)) return true
                }
            }
            state[id] = 2
            return false
        }
        return screenRoutes.keys.any { state[it] == null && visit(it) }
    }

    /** Diagnostics for graph problems, coded per the catalog. */
    public fun diagnostics(target: MtTarget): List<MtEditorDiagnostic> {
        val result = mutableListOf<MtEditorDiagnostic>()
        for (route in missingDestinations()) {
            result.add(
                MtEditorDiagnostic(
                    target,
                    "MT025",
                    MtSeverity.WARNING,
                    "Navigation target " + route + " does not exist",
                ),
            )
        }
        for (screenId in unreachable()) {
            result.add(
                MtEditorDiagnostic(
                    target,
                    "MT026",
                    MtSeverity.INFO,
                    "Screen " + screenId.value + " is not reachable from start",
                ),
            )
        }
        return result
    }

    public companion object {
        /** Builds the graph from route props in every screen tree. */
        public fun fromDocument(document: MtDocument): MtNavigationGraph {
            val routes =
                document.screens.associate { screen ->
                    screen.id to screen.route.ifEmpty { MtNaming.routeFor(screen.name) }
                }
            val edges = mutableListOf<MtNavEdge>()
            for (screen in document.screens) {
                fun walk(node: MtNode) {
                    val route = node.textProp("route")
                    if (route.isNotEmpty()) {
                        edges.add(MtNavEdge(screen.id, route, node.id, node.kind))
                    }
                    for (child in node.children) walk(child)
                }
                walk(screen.root)
            }
            return MtNavigationGraph(
                screenRoutes = routes,
                edges = edges,
                startScreenId = document.screens.firstOrNull()?.id,
            )
        }
    }
}

/**
 * Component parameter variant matrix for preview: combinations of param
 * values worth rendering side by side, with the same budget discipline as
 * the preview matrix.
 */
public object MtComponentVariants {
    /** One variant: param name to display value. */
    public data class Variant(
        val values: Map<String, String>,
    ) {
        public fun label(): String =
            if (values.isEmpty()) {
                "default"
            } else {
                values.entries.joinToString(", ") { it.key + "=" + it.value }
            }
    }

    /**
     * Builds variants from candidate values per param. Boolean params
     * vary fully; other params vary one at a time from the default so the
     * matrix stays readable.
     */
    public fun build(
        candidates: Map<String, List<String>>,
        budget: Int = 12,
    ): List<Variant> {
        if (candidates.isEmpty()) return listOf(Variant(emptyMap()))
        val booleanParams =
            candidates.filter { (_, values) ->
                values.toSet() == setOf("true", "false")
            }
        val otherParams = candidates.filterKeys { it !in booleanParams }
        var variants = listOf(Variant(emptyMap()))
        for ((name, values) in booleanParams) {
            variants =
                variants.flatMap { variant ->
                    values.map { value ->
                        Variant(variant.values + (name to value))
                    }
                }
        }
        val result = variants.toMutableList()
        for ((name, values) in otherParams) {
            for (value in values.drop(1)) {
                result.add(Variant(mapOf(name to value)))
            }
        }
        return result.distinct().take(budget.coerceAtLeast(1))
    }
}

/**
 * Asset variant planning per target: which density or scale variants an
 * image resource needs so export does not upscale on high-density
 * devices.
 */
public object MtAssetVariants {
    /** Density buckets per target family. */
    public fun densitiesFor(target: MtTarget): List<Double> =
        when (target) {
            MtTarget.ANDROID_XML, MtTarget.COMPOSE_MP, MtTarget.REACT_NATIVE -> {
                listOf(1.0, 1.5, 2.0, 3.0, 4.0)
            }

            MtTarget.SWIFTUI -> {
                listOf(1.0, 2.0, 3.0)
            }

            MtTarget.FLUTTER -> {
                listOf(1.0, 2.0, 3.0)
            }

            MtTarget.REACT_WEB, MtTarget.HTML_CSS -> {
                listOf(1.0, 2.0)
            }
        }

    /** Folder or suffix name for a density variant on a target. */
    public fun variantName(
        target: MtTarget,
        baseName: String,
        density: Double,
    ): String {
        val stem = baseName.substringBeforeLast('.')
        val extension = baseName.substringAfterLast('.', "png")
        return when (target) {
            MtTarget.ANDROID_XML, MtTarget.COMPOSE_MP -> {
                val bucket =
                    when (density) {
                        1.0 -> "mdpi"
                        1.5 -> "hdpi"
                        2.0 -> "xhdpi"
                        3.0 -> "xxhdpi"
                        else -> "xxxhdpi"
                    }
                "drawable-" + bucket + "/" + stem + "." + extension
            }

            MtTarget.FLUTTER -> {
                if (density == 1.0) {
                    baseName
                } else {
                    mtFormatNumber(density) + "x/" + baseName
                }
            }

            MtTarget.SWIFTUI, MtTarget.REACT_NATIVE -> {
                if (density == 1.0) {
                    baseName
                } else {
                    stem + "@" + mtFormatNumber(density) + "x." + extension
                }
            }

            MtTarget.REACT_WEB, MtTarget.HTML_CSS -> {
                if (density == 1.0) {
                    baseName
                } else {
                    stem + "@" + mtFormatNumber(density) + "x." + extension
                }
            }
        }
    }

    /** Pixel size a variant must be exported at. */
    public fun pixelSize(
        logical: MtSize,
        density: Double,
    ): MtSize = MtSize(logical.width * density, logical.height * density)

    /** All variant file names for an asset on a target. */
    public fun variantsFor(
        target: MtTarget,
        baseName: String,
    ): List<String> = densitiesFor(target).map { variantName(target, baseName, it) }
}
