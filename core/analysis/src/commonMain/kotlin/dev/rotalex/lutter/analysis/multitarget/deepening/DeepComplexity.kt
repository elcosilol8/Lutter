package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * Raw counts extracted from one tree; every complexity metric is a ratio or
 * direct reading of these counters, which keeps metric definitions data
 * instead of code and makes new metrics a catalog entry.
 */
public data class DeepRawStats(
    val values: Map<String, Double>,
) {
    /**
     * Counter [key], zero when the tree never produced it.
     */
    public fun get(key: String): Double = values[key] ?: 0.0

    /**
     * Sum of two stat blocks, for rolling screens up to a document.
     */
    public operator fun plus(other: DeepRawStats): DeepRawStats {
        val merged = values.toMutableMap()
        for ((key, value) in other.values) {
            if (key == "maxDepth" || key == "maxFanout" || key == "maxTextLength") {
                merged[key] = max(merged[key] ?: 0.0, value)
            } else if (key == "kindEntropy" ||
                key == "distinctKinds" ||
                key == "bindingRoots"
            ) {
                merged[key] = max(merged[key] ?: 0.0, value)
            } else {
                merged[key] = (merged[key] ?: 0.0) + value
            }
        }
        return DeepRawStats(merged)
    }
}

/**
 * Definition of one complexity metric over [DeepRawStats].
 */
public data class DeepMetricSpec(
    val id: String,
    val label: String,
    val unit: String,
    val numeratorKey: String,
    val denominatorKey: String,
    val scale: Double,
    val warnThreshold: Double,
    val errorThreshold: Double,
    val lowerIsBetter: Boolean,
    val description: String,
) {
    /**
     * True when this metric carries gate thresholds.
     */
    val isGated: Boolean get() = warnThreshold > 0.0 || errorThreshold > 0.0

    /**
     * Metric value for [stats]; a zero denominator yields zero, not infinity.
     */
    public fun compute(stats: DeepRawStats): Double {
        val numerator = stats.get(numeratorKey)
        if (denominatorKey.isEmpty()) return numerator * scale
        val denominator = stats.get(denominatorKey)
        if (denominator == 0.0) return 0.0
        return numerator / denominator * scale
    }

    /**
     * Severity a value earns under this metric thresholds, or null when fine.
     */
    public fun severityFor(value: Double): DeepSeverity? {
        if (!isGated || !lowerIsBetter) return null
        return when {
            errorThreshold > 0.0 && value >= errorThreshold -> DeepSeverity.ERROR
            warnThreshold > 0.0 && value >= warnThreshold -> DeepSeverity.WARNING
            else -> null
        }
    }
}

/**
 * Catalog of complexity metrics.
 */
public object DeepMetricCatalog {
    /**
     * Every metric definition, in catalog order.
     */
    public val all: List<DeepMetricSpec> =
        listOf(
            DeepMetricSpec(
                id = "node-count",
                label = "Node count",
                unit = "nodes",
                numeratorKey = "nodes",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 250.0,
                errorThreshold = 600.0,
                lowerIsBetter = true,
                description = "Total nodes in the tree",
            ),
            DeepMetricSpec(
                id = "max-depth",
                label = "Maximum depth",
                unit = "levels",
                numeratorKey = "maxDepth",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 8.0,
                errorThreshold = 12.0,
                lowerIsBetter = true,
                description = "Deepest nesting level",
            ),
            DeepMetricSpec(
                id = "mean-depth",
                label = "Mean depth",
                unit = "levels",
                numeratorKey = "depthSum",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 4.0,
                errorThreshold = 6.0,
                lowerIsBetter = true,
                description = "Average nesting level",
            ),
            DeepMetricSpec(
                id = "branching-factor",
                label = "Branching factor",
                unit = "children",
                numeratorKey = "edges",
                denominatorKey = "containers",
                scale = 1.0,
                warnThreshold = 6.0,
                errorThreshold = 12.0,
                lowerIsBetter = true,
                description = "Mean children per container",
            ),
            DeepMetricSpec(
                id = "max-fanout",
                label = "Maximum fan-out",
                unit = "children",
                numeratorKey = "maxFanout",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 12.0,
                errorThreshold = 24.0,
                lowerIsBetter = true,
                description = "Widest container",
            ),
            DeepMetricSpec(
                id = "leaf-ratio",
                label = "Leaf ratio",
                unit = "ratio",
                numeratorKey = "leaves",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 0.0,
                errorThreshold = 0.0,
                lowerIsBetter = false,
                description = "Share of nodes that are leaves",
            ),
            DeepMetricSpec(
                id = "container-ratio",
                label = "Container ratio",
                unit = "ratio",
                numeratorKey = "containers",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 0.55,
                errorThreshold = 0.7,
                lowerIsBetter = true,
                description = "Share of nodes that only group others",
            ),
            DeepMetricSpec(
                id = "interactive-density",
                label = "Interactive density",
                unit = "ratio",
                numeratorKey = "interactive",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 0.35,
                errorThreshold = 0.5,
                lowerIsBetter = true,
                description = "Share of nodes accepting input",
            ),
            DeepMetricSpec(
                id = "text-density",
                label = "Text density",
                unit = "ratio",
                numeratorKey = "textNodes",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 0.0,
                errorThreshold = 0.0,
                lowerIsBetter = false,
                description = "Share of nodes bearing text",
            ),
            DeepMetricSpec(
                id = "prop-density",
                label = "Properties per node",
                unit = "props",
                numeratorKey = "props",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 4.0,
                errorThreshold = 7.0,
                lowerIsBetter = true,
                description = "Mean property assignments per node",
            ),
            DeepMetricSpec(
                id = "binding-density",
                label = "Bindings per node",
                unit = "bindings",
                numeratorKey = "bindings",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 0.5,
                errorThreshold = 1.0,
                lowerIsBetter = true,
                description = "Mean state bindings per node",
            ),
            DeepMetricSpec(
                id = "binding-count",
                label = "Binding count",
                unit = "bindings",
                numeratorKey = "bindings",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 40.0,
                errorThreshold = 100.0,
                lowerIsBetter = true,
                description = "Total state bindings",
            ),
            DeepMetricSpec(
                id = "distinct-binding-roots",
                label = "Distinct binding roots",
                unit = "roots",
                numeratorKey = "bindingRoots",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 12.0,
                errorThreshold = 25.0,
                lowerIsBetter = true,
                description = "State fields read by the tree",
            ),
            DeepMetricSpec(
                id = "conditional-count",
                label = "Conditional count",
                unit = "nodes",
                numeratorKey = "conditionals",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 8.0,
                errorThreshold = 20.0,
                lowerIsBetter = true,
                description = "Conditional branches",
            ),
            DeepMetricSpec(
                id = "repeat-count",
                label = "Repeat count",
                unit = "nodes",
                numeratorKey = "repeats",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 4.0,
                errorThreshold = 10.0,
                lowerIsBetter = true,
                description = "Repeated regions",
            ),
            DeepMetricSpec(
                id = "cyclomatic",
                label = "Cyclomatic complexity",
                unit = "paths",
                numeratorKey = "cyclomatic",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 15.0,
                errorThreshold = 30.0,
                lowerIsBetter = true,
                description = "Independent render paths from branches and repeats",
            ),
            DeepMetricSpec(
                id = "component-instances",
                label = "Component instances",
                unit = "nodes",
                numeratorKey = "instances",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 0.0,
                errorThreshold = 0.0,
                lowerIsBetter = false,
                description = "Instantiated components",
            ),
            DeepMetricSpec(
                id = "distinct-kinds",
                label = "Distinct kinds",
                unit = "kinds",
                numeratorKey = "distinctKinds",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 18.0,
                errorThreshold = 26.0,
                lowerIsBetter = true,
                description = "Vocabulary size of the tree",
            ),
            DeepMetricSpec(
                id = "kind-entropy",
                label = "Kind entropy",
                unit = "bits",
                numeratorKey = "kindEntropy",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 3.5,
                errorThreshold = 4.5,
                lowerIsBetter = true,
                description = "Shannon entropy of the kind distribution",
            ),
            DeepMetricSpec(
                id = "token-refs",
                label = "Token references",
                unit = "refs",
                numeratorKey = "tokenRefs",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 0.0,
                errorThreshold = 0.0,
                lowerIsBetter = false,
                description = "Theme token references",
            ),
            DeepMetricSpec(
                id = "hardcoded-colors",
                label = "Hardcoded colors",
                unit = "props",
                numeratorKey = "hardcodedColors",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 6.0,
                errorThreshold = 15.0,
                lowerIsBetter = true,
                description = "Literal colors bypassing the theme",
            ),
            DeepMetricSpec(
                id = "hardcoded-text",
                label = "Hardcoded text",
                unit = "props",
                numeratorKey = "hardcodedText",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 30.0,
                errorThreshold = 80.0,
                lowerIsBetter = true,
                description = "Literal strings bypassing resources",
            ),
            DeepMetricSpec(
                id = "magic-numbers",
                label = "Magic dimensions",
                unit = "props",
                numeratorKey = "magicNumbers",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 25.0,
                errorThreshold = 60.0,
                lowerIsBetter = true,
                description = "Literal dimensions bypassing tokens",
            ),
            DeepMetricSpec(
                id = "paint-cost",
                label = "Paint cost",
                unit = "units",
                numeratorKey = "paintCost",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 700.0,
                errorThreshold = 1800.0,
                lowerIsBetter = true,
                description = "Summed relative paint cost",
            ),
            DeepMetricSpec(
                id = "layout-cost",
                label = "Layout cost",
                unit = "units",
                numeratorKey = "layoutCost",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 500.0,
                errorThreshold = 1300.0,
                lowerIsBetter = true,
                description = "Summed relative layout cost",
            ),
            DeepMetricSpec(
                id = "cost-per-node",
                label = "Cost per node",
                unit = "units",
                numeratorKey = "totalCost",
                denominatorKey = "nodes",
                scale = 1.0,
                warnThreshold = 6.0,
                errorThreshold = 9.0,
                lowerIsBetter = true,
                description = "Mean rendering cost per node",
            ),
            DeepMetricSpec(
                id = "shadow-nodes",
                label = "Shadowed nodes",
                unit = "nodes",
                numeratorKey = "shadowNodes",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 10.0,
                errorThreshold = 30.0,
                lowerIsBetter = true,
                description = "Nodes with elevation above zero",
            ),
            DeepMetricSpec(
                id = "image-nodes",
                label = "Image nodes",
                unit = "nodes",
                numeratorKey = "images",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 12.0,
                errorThreshold = 30.0,
                lowerIsBetter = true,
                description = "Bitmap-bearing nodes",
            ),
            DeepMetricSpec(
                id = "scroll-regions",
                label = "Scroll regions",
                unit = "nodes",
                numeratorKey = "scrolls",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 3.0,
                errorThreshold = 6.0,
                lowerIsBetter = true,
                description = "Scrollable regions",
            ),
            DeepMetricSpec(
                id = "overlay-nodes",
                label = "Overlay nodes",
                unit = "nodes",
                numeratorKey = "overlays",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 3.0,
                errorThreshold = 7.0,
                lowerIsBetter = true,
                description = "Dialogs and overlays",
            ),
            DeepMetricSpec(
                id = "slot-count",
                label = "Slot assignments",
                unit = "slots",
                numeratorKey = "slots",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 10.0,
                errorThreshold = 25.0,
                lowerIsBetter = true,
                description = "Children assigned to named slots",
            ),
            DeepMetricSpec(
                id = "empty-containers",
                label = "Empty containers",
                unit = "nodes",
                numeratorKey = "emptyContainers",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 3.0,
                errorThreshold = 10.0,
                lowerIsBetter = true,
                description = "Containers without children",
            ),
            DeepMetricSpec(
                id = "single-child-chains",
                label = "Single-child chains",
                unit = "nodes",
                numeratorKey = "singleChild",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 10.0,
                errorThreshold = 25.0,
                lowerIsBetter = true,
                description = "Containers wrapping exactly one child",
            ),
            DeepMetricSpec(
                id = "max-text-length",
                label = "Longest text",
                unit = "chars",
                numeratorKey = "maxTextLength",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 280.0,
                errorThreshold = 600.0,
                lowerIsBetter = true,
                description = "Longest literal string",
            ),
            DeepMetricSpec(
                id = "total-text-length",
                label = "Total text length",
                unit = "chars",
                numeratorKey = "totalTextLength",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 4000.0,
                errorThreshold = 12000.0,
                lowerIsBetter = true,
                description = "Summed literal string length",
            ),
            DeepMetricSpec(
                id = "unknown-kinds",
                label = "Unknown kinds",
                unit = "nodes",
                numeratorKey = "unknownKinds",
                denominatorKey = "",
                scale = 1.0,
                warnThreshold = 1.0,
                errorThreshold = 5.0,
                lowerIsBetter = true,
                description = "Nodes outside the canonical catalog",
            ),
        )

    private val byId: Map<String, DeepMetricSpec> = all.associateBy { it.id }

    /**
     * Metric definition by identifier, or null.
     */
    public fun spec(id: String): DeepMetricSpec? = byId[id]

    /**
     * Metrics that participate in gating.
     */
    public fun gated(): List<DeepMetricSpec> = all.filter { it.isGated }

    /**
     * Every metric value for [stats], keyed by metric identifier.
     */
    public fun computeAll(stats: DeepRawStats): Map<String, Double> = all.associate { it.id to it.compute(stats) }
}

/**
 * Extraction of raw counters from trees and indexed documents.
 */
public object DeepStatsExtractor {
    /**
     * Raw counters for one tree rooted at [root].
     */
    public fun ofTree(root: MtNode): DeepRawStats {
        val counters = mutableMapOf<String, Double>()

        fun add(
            key: String,
            amount: Double = 1.0,
        ) {
            counters[key] = (counters[key] ?: 0.0) + amount
        }

        fun raise(
            key: String,
            value: Double,
        ) {
            counters[key] = max(counters[key] ?: 0.0, value)
        }
        val kindCounts = mutableMapOf<String, Int>()
        val bindingRoots = mutableSetOf<String>()

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            val profile = DeepKindProfiles.profile(node.kind)
            add("nodes")
            add("depthSum", depth.toDouble())
            raise("maxDepth", depth.toDouble())
            raise("maxFanout", node.children.size.toDouble())
            if (node.children.isNotEmpty()) add("edges", node.children.size.toDouble())
            kindCounts[node.kind] = (kindCounts[node.kind] ?: 0) + 1
            if (!DeepKindProfiles.isKnown(node.kind)) add("unknownKinds")
            if (profile.isContainer) {
                add("containers")
                if (node.children.isEmpty()) add("emptyContainers")
                if (node.children.size == 1) add("singleChild")
            }
            if (node.children.isEmpty()) add("leaves")
            if (profile.isInteractive) add("interactive")
            if (profile.bearsText) add("textNodes")
            add("paintCost", profile.paintCost.toDouble())
            add("layoutCost", profile.layoutCost.toDouble())
            add("totalCost", profile.totalCost.toDouble())
            when (node.kind) {
                "Conditional" -> add("conditionals")
                "Repeat" -> add("repeats")
                "ComponentInstance" -> add("instances")
                "Image", "Avatar" -> add("images")
                "Scroll", "List", "Grid" -> add("scrolls")
                "Dialog" -> add("overlays")
            }
            if (node.slot != null) add("slots")
            for (prop in node.props) {
                add("props")
                val references = DeepReferences.ofValue(prop.value)
                add("tokenRefs", references.tokenNames.size.toDouble())
                add("bindings", references.bindingPaths.size.toDouble())
                for (path in references.bindingPaths) {
                    bindingRoots.add(DeepReferences.bindingRoot(path))
                }
                when (prop.value) {
                    is MtValue.Color -> {
                        add("hardcodedColors")
                    }

                    is MtValue.Text -> {
                        if (prop.name == "text" ||
                            prop.name == "label" ||
                            prop.name == "placeholder"
                        ) {
                            add("hardcodedText")
                            add("totalTextLength", (prop.value as MtValue.Text).value.length.toDouble())
                            raise("maxTextLength", (prop.value as MtValue.Text).value.length.toDouble())
                        }
                    }

                    is MtValue.Number -> {
                        val semantics = DeepPropSemantics.profile(prop.name)
                        if (semantics.unit == "dp" || semantics.unit == "sp") {
                            add("magicNumbers")
                        }
                        if (prop.name == "elevation" && (prop.value as MtValue.Number).value > 0.0) {
                            add("shadowNodes")
                        }
                    }

                    else -> {
                        Unit
                    }
                }
            }
            node.children.forEach { walk(it, depth + 1) }
        }
        walk(root, 0)
        counters["distinctKinds"] = kindCounts.size.toDouble()
        counters["bindingRoots"] = bindingRoots.size.toDouble()
        counters["cyclomatic"] = 1.0 + (counters["conditionals"] ?: 0.0) +
            (counters["repeats"] ?: 0.0)
        val total = counters["nodes"] ?: 0.0
        var entropy = 0.0
        if (total > 0.0) {
            for (count in kindCounts.values) {
                val probability = count / total
                entropy -= probability * (ln(probability) / ln(2.0))
            }
        }
        counters["kindEntropy"] = entropy
        return DeepRawStats(counters)
    }

    /**
     * Raw counters for one screen of an indexed document.
     */
    public fun ofScreen(
        index: DeepIrIndex,
        screenId: MtId,
    ): DeepRawStats {
        val screen = index.document.screen(screenId) ?: return DeepRawStats(emptyMap())
        return ofTree(screen.root)
    }

    /**
     * Raw counters rolled up over every screen and component.
     */
    public fun ofDocument(index: DeepIrIndex): DeepRawStats {
        var total = DeepRawStats(emptyMap())
        for (screen in index.document.screens) {
            total += ofTree(screen.root)
        }
        for (component in index.document.components) {
            total += ofTree(component.root)
        }
        return total
    }
}

/**
 * Complexity result for one screen or component tree.
 */
public data class DeepComplexityResult(
    val ownerName: String,
    val ownerId: MtId?,
    val isScreen: Boolean,
    val stats: DeepRawStats,
    val metrics: Map<String, Double>,
) {
    /**
     * One metric value by identifier, zero when unknown.
     */
    public fun metric(id: String): Double = metrics[id] ?: 0.0

    /**
     * Maintainability index from zero to one hundred, higher is simpler.
     *
     * Combines cyclomatic complexity, size, depth and hardcoded values with
     * logarithmic damping so one huge screen cannot go below zero and small
     * screens cluster near the top.
     */
    val maintainabilityIndex: Double
        get() {
            val cyclomatic = metric("cyclomatic")
            val nodes = metric("node-count")
            val depth = metric("max-depth")
            val hardcoded = stats.get("hardcodedColors") + stats.get("magicNumbers")
            val penalty =
                4.0 * ln(1.0 + cyclomatic) +
                    6.0 * ln(1.0 + nodes) / ln(10.0) * 2.0 +
                    2.5 * depth +
                    1.5 * ln(1.0 + hardcoded)
            return min(100.0, max(0.0, 100.0 - penalty))
        }

    /**
     * Letter grade derived from [maintainabilityIndex].
     */
    val grade: String
        get() =
            when {
                maintainabilityIndex >= 85.0 -> "A"
                maintainabilityIndex >= 70.0 -> "B"
                maintainabilityIndex >= 55.0 -> "C"
                maintainabilityIndex >= 40.0 -> "D"
                else -> "F"
            }

    /**
     * Gated metrics this tree violates, worst severity first.
     */
    public fun violations(): List<Pair<DeepMetricSpec, Double>> =
        DeepMetricCatalog
            .gated()
            .map { spec -> spec to spec.compute(stats) }
            .filter { (spec, value) -> spec.severityFor(value) != null }
            .sortedByDescending { (spec, value) ->
                spec.severityFor(value)?.ordinal ?: 0
            }
}

/**
 * Complexity analysis over whole documents, with distribution statistics.
 */
public object DeepComplexity {
    /**
     * Complexity result per screen, in document order.
     */
    public fun perScreen(index: DeepIrIndex): List<DeepComplexityResult> =
        index.document.screens.map { screen ->
            val stats = DeepStatsExtractor.ofTree(screen.root)
            DeepComplexityResult(
                ownerName = screen.name,
                ownerId = screen.id,
                isScreen = true,
                stats = stats,
                metrics = DeepMetricCatalog.computeAll(stats),
            )
        }

    /**
     * Complexity result per component, in document order.
     */
    public fun perComponent(index: DeepIrIndex): List<DeepComplexityResult> =
        index.document.components.map { component ->
            val stats = DeepStatsExtractor.ofTree(component.root)
            DeepComplexityResult(
                ownerName = component.name,
                ownerId = component.id,
                isScreen = false,
                stats = stats,
                metrics = DeepMetricCatalog.computeAll(stats),
            )
        }

    /**
     * Document-level complexity result.
     */
    public fun document(index: DeepIrIndex): DeepComplexityResult {
        val stats = DeepStatsExtractor.ofDocument(index)
        return DeepComplexityResult(
            ownerName = index.document.name,
            ownerId = index.document.id,
            isScreen = false,
            stats = stats,
            metrics = DeepMetricCatalog.computeAll(stats),
        )
    }

    /**
     * Percentile of [values] at [fraction] zero to one, nearest-rank method.
     */
    public fun percentile(
        values: List<Double>,
        fraction: Double,
    ): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val rank = (fraction.coerceIn(0.0, 1.0) * sorted.size).toInt()
        return sorted[min(sorted.size - 1, max(0, rank))]
    }

    /**
     * Median of [values].
     */
    public fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[middle]
        } else {
            (sorted[middle - 1] + sorted[middle]) / 2.0
        }
    }

    /**
     * Histogram buckets of [values] into [bucketCount] equal-width bins.
     */
    public fun histogram(
        values: List<Double>,
        bucketCount: Int,
    ): List<Int> {
        if (values.isEmpty() || bucketCount <= 0) return List(max(0, bucketCount)) { 0 }
        val low = values.min()
        val high = values.max()
        if (high == low) {
            return List(bucketCount) { if (it == 0) values.size else 0 }
        }
        val width = (high - low) / bucketCount
        val buckets = MutableList(bucketCount) { 0 }
        for (value in values) {
            val bucket = min(bucketCount - 1, ((value - low) / width).toInt())
            buckets[bucket] = buckets[bucket] + 1
        }
        return buckets
    }

    /**
     * Screens ranked worst first by maintainability index.
     */
    public fun worstScreens(
        index: DeepIrIndex,
        limit: Int,
    ): List<DeepComplexityResult> =
        perScreen(index)
            .sortedBy { it.maintainabilityIndex }
            .take(max(0, limit))

    /**
     * Findings for gated metric violations per screen and component.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val findings = mutableListOf<DeepFinding>()
        for (result in perScreen(index) + perComponent(index)) {
            for ((spec, value) in result.violations()) {
                val severity = spec.severityFor(value) ?: continue
                findings.add(
                    DeepFinding(
                        ruleId = "complexity-" + spec.id,
                        category = DeepCategory.COMPLEXITY,
                        severity = severity,
                        message =
                            result.ownerName + " " + spec.label.lowercase() +
                                " is " + formatOneDecimal(value) + " " + spec.unit,
                        screenId = if (result.isScreen) result.ownerId else null,
                        componentId = if (result.isScreen) null else result.ownerId,
                        path = result.ownerName,
                        evidence =
                            mapOf(
                                "metric" to spec.id,
                                "value" to formatOneDecimal(value),
                                "warn" to formatOneDecimal(spec.warnThreshold),
                                "error" to formatOneDecimal(spec.errorThreshold),
                            ),
                        remediation =
                            spec.description +
                                "; split the tree or extract components to reduce it.",
                        score =
                            min(
                                95.0,
                                value / max(1.0, spec.errorThreshold) * 80.0,
                            ),
                    ),
                )
            }
            if (result.maintainabilityIndex < 40.0) {
                findings.add(
                    DeepFinding(
                        ruleId = "complexity-maintainability",
                        category = DeepCategory.COMPLEXITY,
                        severity = DeepSeverity.WARNING,
                        message =
                            result.ownerName + " maintainability index is " +
                                formatOneDecimal(result.maintainabilityIndex) +
                                " (grade " + result.grade + ")",
                        screenId = if (result.isScreen) result.ownerId else null,
                        componentId = if (result.isScreen) null else result.ownerId,
                        path = result.ownerName,
                        evidence =
                            mapOf(
                                "index" to formatOneDecimal(result.maintainabilityIndex),
                            ),
                        remediation =
                            "Extract components, reduce branching and " +
                                "replace hardcoded values with tokens.",
                        score = 100.0 - result.maintainabilityIndex,
                    ),
                )
            }
        }
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = index.document.screens.size,
        )
    }
}
