package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Kinds of performance check the lint engine can execute.
 */
public enum class DeepPerfCheck {
    DEEP_NESTING,
    SINGLE_CHILD_CHAIN,
    OVERDRAW,
    UNVIRTUALIZED_LIST,
    UNKEYED_REPEAT,
    GRID_COLUMNS,
    IMAGE_OVERSIZED,
    IMAGE_NO_SIZE,
    ELEVATION,
    SHADOW_BLUR,
    OPACITY_LAYER,
    CLIP_CHILDREN,
    NESTED_SCROLL,
    SCROLL_CHILDREN,
    SCREEN_BUDGET,
    SCREEN_COST,
    UNSTABLE_PROP,
    BINDING_FANOUT,
    LONG_TEXT,
    ANIMATED_LAYOUT,
    CONDITIONAL_SIZE,
    INSTANCE_FANOUT,
    SPACER_RUN,
    DIVIDER_RUN,
    BADGE_COUNT,
    PROGRESS_COUNT,
    DIALOG_COUNT,
    TAB_PAGES,
    CHIP_ROW,
    AVATAR_COUNT,
    ICON_VARIETY,
    FONT_VARIETY,
    COLOR_VARIETY,
    RADIUS_VARIETY,
    PADDING_VARIETY,
    ABSOLUTE_SIBLINGS,
    ZERO_SPACER,
    FILL_CONFLICT,
}

/**
 * One performance lint rule with its threshold and remediation.
 */
public data class DeepPerfRule(
    val id: String,
    val title: String,
    val kinds: List<String>,
    val check: DeepPerfCheck,
    val threshold: Double,
    val severity: DeepSeverity,
    val remediation: String,
) {
    /**
     * True when this rule applies to [kind]; a single star means every kind.
     */
    public fun appliesTo(kind: String): Boolean = (kinds.size == 1 && kinds.first() == "*") || kind in kinds
}

/**
 * Catalog of performance lint rules.
 */
public object DeepPerfRules {
    /**
     * Every rule, in catalog order.
     */
    public val all: List<DeepPerfRule> =
        listOf(
            DeepPerfRule(
                id = "perf-deep-nesting",
                title = "Nesting deeper than eight levels",
                kinds = listOf("*"),
                check = DeepPerfCheck.DEEP_NESTING,
                threshold = 8.0,
                severity = DeepSeverity.WARNING,
                remediation = "Flatten wrappers or extract a component",
            ),
            DeepPerfRule(
                id = "perf-very-deep-nesting",
                title = "Nesting deeper than twelve levels",
                kinds = listOf("*"),
                check = DeepPerfCheck.DEEP_NESTING,
                threshold = 12.0,
                severity = DeepSeverity.ERROR,
                remediation = "Deep trees multiply measure passes on every frame",
            ),
            DeepPerfRule(
                id = "perf-single-child-chain",
                title = "Single-child wrapper chain",
                kinds = listOf("Column", "Row", "Box", "Card"),
                check = DeepPerfCheck.SINGLE_CHILD_CHAIN,
                threshold = 3.0,
                severity = DeepSeverity.INFO,
                remediation = "Collapse wrappers that add no layout or paint",
            ),
            DeepPerfRule(
                id = "perf-overdraw-layers",
                title = "Stacked background layers",
                kinds = listOf("Box", "Card", "Scaffold", "Column", "Row"),
                check = DeepPerfCheck.OVERDRAW,
                threshold = 3.0,
                severity = DeepSeverity.WARNING,
                remediation = "Remove backgrounds hidden under opaque ancestors",
            ),
            DeepPerfRule(
                id = "perf-overdraw-deep",
                title = "Five stacked background layers",
                kinds = listOf("Box", "Card", "Scaffold", "Column", "Row"),
                check = DeepPerfCheck.OVERDRAW,
                threshold = 5.0,
                severity = DeepSeverity.ERROR,
                remediation = "Each opaque layer repaints the same pixels",
            ),
            DeepPerfRule(
                id = "perf-list-not-virtualized",
                title = "Long list without virtualization",
                kinds = listOf("Column", "Scroll"),
                check = DeepPerfCheck.UNVIRTUALIZED_LIST,
                threshold = 20.0,
                severity = DeepSeverity.WARNING,
                remediation = "Use List or Grid so off-screen items are not composed",
            ),
            DeepPerfRule(
                id = "perf-repeat-unkeyed",
                title = "Repeat without stable keys",
                kinds = listOf("Repeat"),
                check = DeepPerfCheck.UNKEYED_REPEAT,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Give repeated items stable keys to reuse composition",
            ),
            DeepPerfRule(
                id = "perf-grid-columns",
                title = "Grid with many columns",
                kinds = listOf("Grid"),
                check = DeepPerfCheck.GRID_COLUMNS,
                threshold = 6.0,
                severity = DeepSeverity.INFO,
                remediation = "Many columns shrink cells and multiply item composition",
            ),
            DeepPerfRule(
                id = "perf-image-oversized",
                title = "Image declared larger than its slot",
                kinds = listOf("Image", "Avatar"),
                check = DeepPerfCheck.IMAGE_OVERSIZED,
                threshold = 1024.0,
                severity = DeepSeverity.WARNING,
                remediation = "Decode images near their display size",
            ),
            DeepPerfRule(
                id = "perf-image-no-size",
                title = "Image without declared size",
                kinds = listOf("Image"),
                check = DeepPerfCheck.IMAGE_NO_SIZE,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Declare width and height to avoid layout shift",
            ),
            DeepPerfRule(
                id = "perf-elevation-stack",
                title = "Many elevated surfaces",
                kinds = listOf("Card", "Fab", "Dialog", "TopBar", "BottomBar"),
                check = DeepPerfCheck.ELEVATION,
                threshold = 8.0,
                severity = DeepSeverity.WARNING,
                remediation = "Shadows are the most expensive paint operation here",
            ),
            DeepPerfRule(
                id = "perf-shadow-blur",
                title = "Large shadow blur",
                kinds = listOf("Card", "Box", "Fab"),
                check = DeepPerfCheck.SHADOW_BLUR,
                threshold = 24.0,
                severity = DeepSeverity.INFO,
                remediation = "Reduce elevation or shadow radius",
            ),
            DeepPerfRule(
                id = "perf-opacity-layer",
                title = "Translucent layer over content",
                kinds = listOf("Box", "Card", "Image"),
                check = DeepPerfCheck.OPACITY_LAYER,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Opacity below one forces an off-screen layer",
            ),
            DeepPerfRule(
                id = "perf-clip-layer",
                title = "Clipped container with many children",
                kinds = listOf("Box", "Card", "Column", "Row"),
                check = DeepPerfCheck.CLIP_CHILDREN,
                threshold = 10.0,
                severity = DeepSeverity.INFO,
                remediation = "Clipping large subtrees costs a save-layer per frame",
            ),
            DeepPerfRule(
                id = "perf-scroll-nested",
                title = "Nested scrollable regions",
                kinds = listOf("Scroll", "List", "Grid"),
                check = DeepPerfCheck.NESTED_SCROLL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Nested same-axis scrolling breaks gesture and measure",
            ),
            DeepPerfRule(
                id = "perf-scroll-eager",
                title = "Scrollable column with many children",
                kinds = listOf("Scroll"),
                check = DeepPerfCheck.SCROLL_CHILDREN,
                threshold = 30.0,
                severity = DeepSeverity.WARNING,
                remediation = "Window the content with a lazy list",
            ),
            DeepPerfRule(
                id = "perf-screen-node-budget",
                title = "Screen node budget exceeded",
                kinds = listOf("Scaffold", "Column", "Box"),
                check = DeepPerfCheck.SCREEN_BUDGET,
                threshold = 300.0,
                severity = DeepSeverity.WARNING,
                remediation = "Split the screen or virtualize its collections",
            ),
            DeepPerfRule(
                id = "perf-screen-cost-budget",
                title = "Screen render cost budget exceeded",
                kinds = listOf("Scaffold", "Column", "Box"),
                check = DeepPerfCheck.SCREEN_COST,
                threshold = 1500.0,
                severity = DeepSeverity.WARNING,
                remediation = "Reduce expensive kinds on the first frame",
            ),
            DeepPerfRule(
                id = "perf-unstable-prop",
                title = "Unstable collection prop",
                kinds = listOf("*"),
                check = DeepPerfCheck.UNSTABLE_PROP,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Inline list and map props defeat memoization",
            ),
            DeepPerfRule(
                id = "perf-binding-fanout",
                title = "Binding read by many nodes",
                kinds = listOf("*"),
                check = DeepPerfCheck.BINDING_FANOUT,
                threshold = 12.0,
                severity = DeepSeverity.INFO,
                remediation = "Hoist the read or split state to narrow recomposition",
            ),
            DeepPerfRule(
                id = "perf-text-measure",
                title = "Very long text measured eagerly",
                kinds = listOf("Text"),
                check = DeepPerfCheck.LONG_TEXT,
                threshold = 500.0,
                severity = DeepSeverity.INFO,
                remediation = "Paginate or truncate long text outside scroll regions",
            ),
            DeepPerfRule(
                id = "perf-animated-layout",
                title = "Animated layout property",
                kinds = listOf("*"),
                check = DeepPerfCheck.ANIMATED_LAYOUT,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Animate paint properties instead of width, height or padding",
            ),
            DeepPerfRule(
                id = "perf-conditional-churn",
                title = "Conditional toggling a large subtree",
                kinds = listOf("Conditional"),
                check = DeepPerfCheck.CONDITIONAL_SIZE,
                threshold = 25.0,
                severity = DeepSeverity.INFO,
                remediation = "Keep the subtree composed and toggle visibility when toggling often",
            ),
            DeepPerfRule(
                id = "perf-component-fanout",
                title = "Component instantiated very often",
                kinds = listOf("ComponentInstance"),
                check = DeepPerfCheck.INSTANCE_FANOUT,
                threshold = 50.0,
                severity = DeepSeverity.INFO,
                remediation = "Verify the component is cheap enough for this fan-out",
            ),
            DeepPerfRule(
                id = "perf-spacer-abuse",
                title = "Spacer used as fixed gap repeatedly",
                kinds = listOf("Spacer"),
                check = DeepPerfCheck.SPACER_RUN,
                threshold = 3.0,
                severity = DeepSeverity.INFO,
                remediation = "Use arrangement gap instead of repeated spacers",
            ),
            DeepPerfRule(
                id = "perf-divider-run",
                title = "Divider run",
                kinds = listOf("Divider"),
                check = DeepPerfCheck.DIVIDER_RUN,
                threshold = 2.0,
                severity = DeepSeverity.INFO,
                remediation = "Consecutive dividers usually hide a missing section",
            ),
            DeepPerfRule(
                id = "perf-badge-overuse",
                title = "Badge density",
                kinds = listOf("Badge"),
                check = DeepPerfCheck.BADGE_COUNT,
                threshold = 8.0,
                severity = DeepSeverity.INFO,
                remediation = "Many badges force small text measurement everywhere",
            ),
            DeepPerfRule(
                id = "perf-progress-indeterminate",
                title = "Many indeterminate progress indicators",
                kinds = listOf("Progress"),
                check = DeepPerfCheck.PROGRESS_COUNT,
                threshold = 3.0,
                severity = DeepSeverity.INFO,
                remediation = "Indeterminate indicators animate forever; keep at most a few",
            ),
            DeepPerfRule(
                id = "perf-dialog-stack",
                title = "Stacked dialogs",
                kinds = listOf("Dialog"),
                check = DeepPerfCheck.DIALOG_COUNT,
                threshold = 2.0,
                severity = DeepSeverity.WARNING,
                remediation = "Stacked dialogs multiply overlay paint and focus traps",
            ),
            DeepPerfRule(
                id = "perf-tab-content",
                title = "Tabs composing every page",
                kinds = listOf("Tabs"),
                check = DeepPerfCheck.TAB_PAGES,
                threshold = 5.0,
                severity = DeepSeverity.INFO,
                remediation = "Compose only the selected tab page",
            ),
            DeepPerfRule(
                id = "perf-chip-row",
                title = "Long chip row without scrolling",
                kinds = listOf("Row"),
                check = DeepPerfCheck.CHIP_ROW,
                threshold = 10.0,
                severity = DeepSeverity.INFO,
                remediation = "Make long chip rows scrollable or wrap them",
            ),
            DeepPerfRule(
                id = "perf-avatar-images",
                title = "Many avatar images",
                kinds = listOf("Avatar"),
                check = DeepPerfCheck.AVATAR_COUNT,
                threshold = 20.0,
                severity = DeepSeverity.INFO,
                remediation = "Avatars in lists should reuse decoded bitmaps",
            ),
            DeepPerfRule(
                id = "perf-icon-variety",
                title = "Many distinct icons",
                kinds = listOf("Icon"),
                check = DeepPerfCheck.ICON_VARIETY,
                threshold = 24.0,
                severity = DeepSeverity.INFO,
                remediation = "Icon variety grows the asset bundle; audit the set",
            ),
            DeepPerfRule(
                id = "perf-font-variety",
                title = "Many font families",
                kinds = listOf("Text"),
                check = DeepPerfCheck.FONT_VARIETY,
                threshold = 4.0,
                severity = DeepSeverity.INFO,
                remediation = "Each family is a separate font load",
            ),
            DeepPerfRule(
                id = "perf-color-variety",
                title = "Many literal colors",
                kinds = listOf("*"),
                check = DeepPerfCheck.COLOR_VARIETY,
                threshold = 24.0,
                severity = DeepSeverity.INFO,
                remediation = "Literal color variety signals theme drift",
            ),
            DeepPerfRule(
                id = "perf-radius-variety",
                title = "Many corner radii",
                kinds = listOf("Card", "Box", "Button", "Chip"),
                check = DeepPerfCheck.RADIUS_VARIETY,
                threshold = 6.0,
                severity = DeepSeverity.INFO,
                remediation = "Standardize corner radii through tokens",
            ),
            DeepPerfRule(
                id = "perf-padding-variety",
                title = "Many padding values",
                kinds = listOf("*"),
                check = DeepPerfCheck.PADDING_VARIETY,
                threshold = 10.0,
                severity = DeepSeverity.INFO,
                remediation = "Standardize spacing through a scale",
            ),
            DeepPerfRule(
                id = "perf-absolute-overlap",
                title = "Many absolutely positioned siblings",
                kinds = listOf("Box"),
                check = DeepPerfCheck.ABSOLUTE_SIBLINGS,
                threshold = 8.0,
                severity = DeepSeverity.INFO,
                remediation = "Absolute overlap makes measure order fragile",
            ),
            DeepPerfRule(
                id = "perf-empty-spacer-size",
                title = "Zero-size spacer",
                kinds = listOf("Spacer"),
                check = DeepPerfCheck.ZERO_SPACER,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Remove spacers that occupy no space",
            ),
            DeepPerfRule(
                id = "perf-fill-conflict",
                title = "Fill and fixed size combined",
                kinds = listOf("*"),
                check = DeepPerfCheck.FILL_CONFLICT,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "fillMaxWidth with a fixed width is ambiguous across targets",
            ),
        )

    /**
     * Rule by identifier, or null.
     */
    public fun rule(id: String): DeepPerfRule? = all.firstOrNull { it.id == id }

    /**
     * Rules applicable to one node kind.
     */
    public fun forKind(kind: String): List<DeepPerfRule> = all.filter { it.appliesTo(kind) }
}

/**
 * Estimated frame cost model used to rank screens before profiling.
 *
 * The model is deliberately transparent: node costs come from kind
 * profiles, depth multiplies measure work, and shadow, opacity and clip
 * layers add fixed surcharges. It ranks screens; it does not predict
 * milliseconds on any specific device.
 */
public object DeepFrameCost {
    /**
     * Estimated cost of composing and painting one tree once.
     */
    public fun estimate(root: MtNode): Double {
        var total = 0.0

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            val profile = DeepKindProfiles.profile(node.kind)
            total += profile.totalCost * (1.0 + depth * 0.04)
            val elevation = (node.prop("elevation") as? MtValue.Number)?.value ?: 0.0
            if (elevation > 0.0) total += 6.0 + elevation
            val opacity = (node.prop("opacity") as? MtValue.Number)?.value
            if (opacity != null && opacity < 1.0) total += 8.0
            if (node.boolProp("clip")) total += 5.0
            if (node.kind == "Image") {
                val width = (node.prop("width") as? MtValue.Number)?.value ?: 256.0
                val height = (node.prop("height") as? MtValue.Number)?.value ?: 256.0
                total += min(40.0, width * height / 65536.0)
            }
            node.children.forEach { walk(it, depth + 1) }
        }
        walk(root, 0)
        return total
    }

    /**
     * Estimated cost per screen, most expensive first.
     */
    public fun perScreen(index: DeepIrIndex): List<Pair<String, Double>> =
        index.document.screens
            .map { it.name to estimate(it.root) }
            .sortedByDescending { it.second }

    /**
     * Screens whose estimate exceeds [budget], with the overage ratio.
     */
    public fun overBudget(
        index: DeepIrIndex,
        budget: Double,
    ): List<Pair<String, Double>> =
        perScreen(index)
            .filter { it.second > budget }
            .map { it.first to it.second / max(1.0, budget) }

    /**
     * Cost saved by virtualizing a collection of [itemCount] items when
     * [visibleCount] fit on screen: the off-screen share of item cost.
     */
    public fun virtualizationSaving(
        itemCount: Int,
        visibleCount: Int,
        itemCost: Double,
    ): Double {
        val hidden = max(0, itemCount - visibleCount)
        return hidden * itemCost
    }

    /**
     * Recommended visible window for a list viewport of [viewportHeight]
     * with items of [itemHeight], including one screen of prefetch.
     */
    public fun recommendedWindow(
        viewportHeight: Double,
        itemHeight: Double,
    ): Int {
        if (itemHeight <= 0.0) return 0
        val visible = ceil(viewportHeight / itemHeight).toInt()
        return visible * 2
    }
}

/**
 * Performance lint engine executing the rule catalog over an index.
 */
public object DeepPerformanceLint {
    /**
     * Runs every performance rule over the document.
     */
    public fun lint(index: DeepIrIndex): DeepReport {
        val findings = mutableListOf<DeepFinding>()
        val context = LintContext(index)
        for (entry in index.entries) {
            for (rule in DeepPerfRules.all) {
                if (!rule.appliesTo(entry.node.kind)) continue
                check(index, entry, rule, context)?.let { findings.add(it) }
            }
        }
        findings.addAll(screenLevelFindings(index, context))
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = index.document.screens.size,
        )
    }

    private class LintContext(
        index: DeepIrIndex,
    ) {
        val bindingReaders: Map<String, Int> =
            run {
                val counts = mutableMapOf<String, Int>()
                for (entry in index.entries) {
                    for (path in DeepReferences.ofNode(entry.node).bindingPaths) {
                        val root = DeepReferences.bindingRoot(path)
                        counts[root] = (counts[root] ?: 0) + 1
                    }
                }
                counts
            }
        val instanceCounts: Map<String, Int> =
            index.entries
                .filter { it.node.kind == "ComponentInstance" }
                .groupingBy { it.node.textProp("component") }
                .eachCount()
        val reportedBindings = mutableSetOf<String>()
        val reportedInstances = mutableSetOf<String>()
    }

    private fun finding(
        rule: DeepPerfRule,
        entry: DeepNodeEntry,
        message: String,
        evidence: Map<String, String> = emptyMap(),
        score: Double = 55.0,
    ): DeepFinding =
        DeepFinding(
            ruleId = rule.id,
            category = DeepCategory.PERFORMANCE,
            severity = rule.severity,
            message = message,
            nodeId = entry.node.id,
            screenId = entry.screenId,
            componentId = entry.componentId,
            path = entry.path,
            evidence = evidence,
            remediation = rule.remediation,
            score = score,
        )

    private fun numberProp(
        node: MtNode,
        name: String,
    ): Double? = (node.prop(name) as? MtValue.Number)?.value

    private fun check(
        index: DeepIrIndex,
        entry: DeepNodeEntry,
        rule: DeepPerfRule,
        context: LintContext,
    ): DeepFinding? {
        val node = entry.node
        return when (rule.check) {
            DeepPerfCheck.DEEP_NESTING -> {
                if (entry.depth >= rule.threshold.toInt() &&
                    (index.parentOf(entry)?.depth ?: 0) < rule.threshold.toInt()
                ) {
                    finding(
                        rule,
                        entry,
                        "Nesting reaches depth " + entry.depth + " at " + node.kind,
                        mapOf("depth" to entry.depth.toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.SINGLE_CHILD_CHAIN -> {
                var chain = 0
                var current: MtNode? = node
                while (current != null &&
                    current.children.size == 1 &&
                    DeepKindProfiles.profile(current.kind).isContainer
                ) {
                    chain += 1
                    current = current.children.first()
                }
                val parent = index.parentOf(entry)
                val parentInChain =
                    parent != null &&
                        parent.node.children.size == 1 &&
                        DeepKindProfiles.profile(parent.node.kind).isContainer
                if (chain >= rule.threshold.toInt() && !parentInChain) {
                    finding(
                        rule,
                        entry,
                        chain.toString() + " single-child wrappers in a row",
                        mapOf("chain" to chain.toString()),
                        score = 35.0,
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.OVERDRAW -> {
                if (node.prop("background") == null &&
                    !entry.profile.paintsBackground
                ) {
                    return null
                }
                var layers = 1
                for (ancestor in index.ancestorsOf(entry)) {
                    if (ancestor.node.prop("background") != null ||
                        ancestor.profile.paintsBackground
                    ) {
                        layers += 1
                    }
                }
                if (layers >= rule.threshold.toInt()) {
                    finding(
                        rule,
                        entry,
                        layers.toString() + " stacked background layers at " + node.kind,
                        mapOf("layers" to layers.toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.UNVIRTUALIZED_LIST -> {
                val sameKindChildren =
                    node.children
                        .groupingBy { it.kind }
                        .eachCount()
                        .values
                        .maxOrNull() ?: 0
                if (node.children.size >= rule.threshold.toInt() &&
                    sameKindChildren >= rule.threshold.toInt() / 2
                ) {
                    finding(
                        rule,
                        entry,
                        node.kind + " composes " + node.children.size +
                            " children eagerly",
                        mapOf("children" to node.children.size.toString()),
                        score = 75.0,
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.UNKEYED_REPEAT -> {
                if (node.textProp("key").isEmpty() && node.prop("key") == null) {
                    finding(rule, entry, "Repeat has no stable item key")
                } else {
                    null
                }
            }

            DeepPerfCheck.GRID_COLUMNS -> {
                val columns = numberProp(node, "columns") ?: return null
                if (columns > rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Grid declares " + columns.toInt() + " columns",
                        mapOf("columns" to columns.toInt().toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.IMAGE_OVERSIZED -> {
                val width = numberProp(node, "width") ?: return null
                val height = numberProp(node, "height") ?: return null
                if (width > rule.threshold || height > rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Image slot is " + width.toInt() + "x" + height.toInt(),
                        mapOf(
                            "width" to width.toInt().toString(),
                            "height" to height.toInt().toString(),
                        ),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.IMAGE_NO_SIZE -> {
                if (node.prop("width") == null || node.prop("height") == null) {
                    finding(rule, entry, "Image has no declared size")
                } else {
                    null
                }
            }

            DeepPerfCheck.ELEVATION -> {
                val elevation = numberProp(node, "elevation") ?: return null
                if (elevation > rule.threshold) {
                    finding(
                        rule,
                        entry,
                        node.kind + " elevation " + formatOneDecimal(elevation) +
                            "dp is expensive to shadow",
                        mapOf("elevation" to formatOneDecimal(elevation)),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.SHADOW_BLUR -> {
                val blur = numberProp(node, "shadowRadius") ?: return null
                if (blur > rule.threshold) {
                    finding(rule, entry, "Shadow blur radius " + blur.toInt() + "dp")
                } else {
                    null
                }
            }

            DeepPerfCheck.OPACITY_LAYER -> {
                val opacity = numberProp(node, "opacity") ?: return null
                if (opacity < 1.0 && node.children.isNotEmpty()) {
                    finding(
                        rule,
                        entry,
                        node.kind + " opacity " + formatOneDecimal(opacity) +
                            " forces an off-screen layer",
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.CLIP_CHILDREN -> {
                if (node.boolProp("clip") &&
                    index.subtreeSize(entry) > rule.threshold.toInt()
                ) {
                    finding(
                        rule,
                        entry,
                        "Clipped " + node.kind + " wraps " +
                            index.subtreeSize(entry) + " nodes",
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.NESTED_SCROLL -> {
                val ancestor =
                    index.ancestorsOf(entry).firstOrNull {
                        it.profile.supportsVirtualization && it.node.kind != "Repeat"
                    }
                if (ancestor != null) {
                    finding(
                        rule,
                        entry,
                        node.kind + " scrolls inside " + ancestor.node.kind,
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.SCROLL_CHILDREN -> {
                if (index.subtreeSize(entry) > rule.threshold.toInt()) {
                    finding(
                        rule,
                        entry,
                        "Scroll region composes " + index.subtreeSize(entry) +
                            " nodes eagerly",
                        mapOf("nodes" to index.subtreeSize(entry).toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.SCREEN_BUDGET, DeepPerfCheck.SCREEN_COST -> {
                null
            }

            DeepPerfCheck.UNSTABLE_PROP -> {
                val unstable =
                    node.props.firstOrNull { prop ->
                        prop.value is MtValue.ListValue || prop.value is MtValue.MapValue
                    }
                if (unstable != null) {
                    finding(
                        rule,
                        entry,
                        "Property " + unstable.name + " is an inline collection",
                        mapOf("prop" to unstable.name),
                        score = 30.0,
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.BINDING_FANOUT -> {
                val roots =
                    DeepReferences
                        .ofNode(node)
                        .bindingPaths
                        .map { DeepReferences.bindingRoot(it) }
                val hot =
                    roots.firstOrNull { root ->
                        (context.bindingReaders[root] ?: 0) >= rule.threshold.toInt() &&
                            root !in context.reportedBindings
                    }
                if (hot != null) {
                    context.reportedBindings.add(hot)
                    finding(
                        rule,
                        entry,
                        "Binding " + hot + " is read by " +
                            context.bindingReaders[hot] + " nodes",
                        mapOf(
                            "binding" to hot,
                            "readers" to (context.bindingReaders[hot] ?: 0).toString(),
                        ),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.LONG_TEXT -> {
                val text = node.textProp("text")
                if (text.length > rule.threshold.toInt()) {
                    finding(
                        rule,
                        entry,
                        "Text of " + text.length + " characters measured eagerly",
                        mapOf("length" to text.length.toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.ANIMATED_LAYOUT -> {
                val animated =
                    node.props.firstOrNull { prop ->
                        prop.name.startsWith("animate") &&
                            DeepPropSemantics
                                .profile(
                                    prop.name
                                        .removePrefix("animate")
                                        .replaceFirstChar { it.lowercase() },
                                ).affectsLayout
                    }
                if (animated != null) {
                    finding(
                        rule,
                        entry,
                        "Animating layout property via " + animated.name,
                        mapOf("prop" to animated.name),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.CONDITIONAL_SIZE -> {
                if (index.subtreeSize(entry) > rule.threshold.toInt()) {
                    finding(
                        rule,
                        entry,
                        "Conditional toggles a " + index.subtreeSize(entry) +
                            "-node subtree",
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.INSTANCE_FANOUT -> {
                val name = node.textProp("component")
                val count = context.instanceCounts[name] ?: 0
                if (count >= rule.threshold.toInt() &&
                    name !in context.reportedInstances
                ) {
                    context.reportedInstances.add(name)
                    finding(
                        rule,
                        entry,
                        "Component " + name + " is instantiated " + count + " times",
                        mapOf("instances" to count.toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.SPACER_RUN, DeepPerfCheck.DIVIDER_RUN -> {
                val parent = index.parentOf(entry) ?: return null
                val siblings = parent.node.children
                var run = 0
                var worst = 0
                for (sibling in siblings) {
                    if (sibling.kind == node.kind) {
                        run += 1
                        worst = max(worst, run)
                    } else {
                        run = 0
                    }
                }
                if (worst >= rule.threshold.toInt() && entry.indexInParent == 0) {
                    finding(
                        rule,
                        entry,
                        worst.toString() + " consecutive " + node.kind + " siblings",
                        mapOf("run" to worst.toString()),
                        score = 25.0,
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.BADGE_COUNT, DeepPerfCheck.PROGRESS_COUNT,
            DeepPerfCheck.DIALOG_COUNT, DeepPerfCheck.AVATAR_COUNT,
            -> {
                val ownerEntries =
                    if (entry.screenId != null) {
                        index.entriesOfScreen(entry.screenId)
                    } else {
                        entry.componentId?.let { index.entriesOfComponent(it) }
                            ?: emptyList()
                    }
                val count = ownerEntries.count { it.node.kind == node.kind }
                val firstOfKind = ownerEntries.firstOrNull { it.node.kind == node.kind }
                if (count > rule.threshold.toInt() && firstOfKind?.node?.id == node.id) {
                    finding(
                        rule,
                        entry,
                        count.toString() + " " + node.kind + " nodes in one tree",
                        mapOf("count" to count.toString()),
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.TAB_PAGES -> {
                if (node.children.size > rule.threshold.toInt() &&
                    !node.boolProp("lazyPages")
                ) {
                    finding(
                        rule,
                        entry,
                        "Tabs compose " + node.children.size + " pages eagerly",
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.CHIP_ROW -> {
                val chips = node.children.count { it.kind == "Chip" }
                if (chips > rule.threshold.toInt() && !node.boolProp("scrollable")) {
                    finding(rule, entry, chips.toString() + " chips in a fixed row")
                } else {
                    null
                }
            }

            DeepPerfCheck.ICON_VARIETY, DeepPerfCheck.FONT_VARIETY,
            DeepPerfCheck.COLOR_VARIETY, DeepPerfCheck.RADIUS_VARIETY,
            DeepPerfCheck.PADDING_VARIETY,
            -> {
                null
            }

            DeepPerfCheck.ABSOLUTE_SIBLINGS -> {
                val absolute =
                    node.children.count {
                        it.prop("offsetX") != null || it.prop("offsetY") != null
                    }
                if (absolute > rule.threshold.toInt()) {
                    finding(
                        rule,
                        entry,
                        absolute.toString() + " absolutely positioned siblings",
                    )
                } else {
                    null
                }
            }

            DeepPerfCheck.ZERO_SPACER -> {
                val width = numberProp(node, "width")
                val height = numberProp(node, "height")
                if ((width != null && width == 0.0) || (height != null && height == 0.0)) {
                    finding(rule, entry, "Spacer occupies no space")
                } else {
                    null
                }
            }

            DeepPerfCheck.FILL_CONFLICT -> {
                val conflict =
                    (
                        node.boolProp("fillMaxWidth") &&
                            node.prop("width") != null
                    ) ||
                        (node.boolProp("fillMaxHeight") && node.prop("height") != null)
                if (conflict) {
                    finding(rule, entry, node.kind + " combines fill with fixed size")
                } else {
                    null
                }
            }
        }
    }

    private fun screenLevelFindings(
        index: DeepIrIndex,
        context: LintContext,
    ): List<DeepFinding> {
        val findings = mutableListOf<DeepFinding>()
        val budgetRule = DeepPerfRules.rule("perf-screen-node-budget")
        val costRule = DeepPerfRules.rule("perf-screen-cost-budget")
        for (screen in index.document.screens) {
            val entries = index.entriesOfScreen(screen.id)
            val rootEntry = entries.firstOrNull() ?: continue
            if (budgetRule != null && entries.size > budgetRule.threshold.toInt()) {
                findings.add(
                    finding(
                        budgetRule,
                        rootEntry,
                        "Screen " + screen.name + " has " + entries.size + " nodes",
                        mapOf("nodes" to entries.size.toString()),
                        score = 70.0,
                    ),
                )
            }
            val cost = DeepFrameCost.estimate(screen.root)
            if (costRule != null && cost > costRule.threshold) {
                findings.add(
                    finding(
                        costRule,
                        rootEntry,
                        "Screen " + screen.name + " estimated frame cost " +
                            formatOneDecimal(cost),
                        mapOf("cost" to formatOneDecimal(cost)),
                        score = 70.0,
                    ),
                )
            }
        }
        val varietyChecks =
            listOf(
                Triple("perf-icon-variety", "Icon", "icon"),
                Triple("perf-font-variety", "Text", "fontFamily"),
            )
        for ((ruleId, kind, propName) in varietyChecks) {
            val rule = DeepPerfRules.rule(ruleId) ?: continue
            val values =
                index
                    .entriesOfKind(kind)
                    .map { it.node.textProp(propName) }
                    .filter { it.isNotEmpty() }
                    .toSet()
            val first = index.entriesOfKind(kind).firstOrNull() ?: continue
            if (values.size > rule.threshold.toInt()) {
                findings.add(
                    finding(
                        rule,
                        first,
                        values.size.toString() + " distinct " + propName + " values",
                        mapOf("distinct" to values.size.toString()),
                    ),
                )
            }
        }
        val colorRule = DeepPerfRules.rule("perf-color-variety")
        if (colorRule != null) {
            val colors = mutableSetOf<Long>()
            var firstEntry: DeepNodeEntry? = null
            for (entry in index.entries) {
                for (prop in entry.node.props) {
                    val value = prop.value
                    if (value is MtValue.Color) {
                        colors.add(value.argb)
                        if (firstEntry == null) firstEntry = entry
                    }
                }
            }
            val anchor = firstEntry
            if (anchor != null && colors.size > colorRule.threshold.toInt()) {
                findings.add(
                    finding(
                        colorRule,
                        anchor,
                        colors.size.toString() + " distinct literal colors",
                        mapOf("distinct" to colors.size.toString()),
                    ),
                )
            }
        }
        for ((ruleId, propName) in listOf(
            "perf-radius-variety" to "cornerRadius",
            "perf-padding-variety" to "padding",
        )) {
            val rule = DeepPerfRules.rule(ruleId) ?: continue
            val values = mutableSetOf<Double>()
            var firstEntry: DeepNodeEntry? = null
            for (entry in index.entries) {
                val value = numberProp(entry.node, propName) ?: continue
                values.add(value)
                if (firstEntry == null) firstEntry = entry
            }
            val anchor = firstEntry
            if (anchor != null && values.size > rule.threshold.toInt()) {
                findings.add(
                    finding(
                        rule,
                        anchor,
                        values.size.toString() + " distinct " + propName + " values",
                        mapOf("distinct" to values.size.toString()),
                    ),
                )
            }
        }
        return findings
    }

    /**
     * Virtualization advice for one collection entry, or null when the
     * collection is already windowed or too small to matter.
     */
    public fun virtualizationAdvice(
        index: DeepIrIndex,
        entry: DeepNodeEntry,
    ): String? {
        val profile = entry.profile
        val children = entry.node.children.size
        if (profile.supportsVirtualization) {
            return if (children > 100 && entry.node.textProp("key").isEmpty()) {
                "Add stable keys so the virtualized window reuses item state"
            } else {
                null
            }
        }
        if (children < 20) return null
        val itemCost =
            entry.node.children
                .map { DeepFrameCost.estimate(it) }
                .average()
        val saving = DeepFrameCost.virtualizationSaving(children, 12, itemCost)
        return "Virtualize " + entry.node.kind + " with " + children +
            " children; estimated saving " + formatOneDecimal(saving) +
            " cost units per frame"
    }

    /**
     * Overdraw depth at an entry: background layers stacked above it.
     */
    public fun overdrawDepth(
        index: DeepIrIndex,
        entry: DeepNodeEntry,
    ): Int {
        var layers = 0
        val chain = index.ancestorsOf(entry) + entry
        for (item in chain) {
            if (item.node.prop("background") != null || item.profile.paintsBackground) {
                layers += 1
            }
        }
        return layers
    }
}
