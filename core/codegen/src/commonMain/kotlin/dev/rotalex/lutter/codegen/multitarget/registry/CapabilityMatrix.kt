package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtNodeKinds
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Capability verdict for one feature or kind on one target.
 */
public enum class MtCapability {
    /**
     * Evidence in output and no declared loss for the item.
     */
    SUPPORTED,

    /**
     * Present in output but with a declared fidelity loss, or only declared
     * as a gap without output evidence.
     */
    DEGRADED,

    /**
     * The document asked for it and the output shows no trace of it.
     */
    ABSENT,

    /**
     * The document did not ask for it, so the target was not judged.
     */
    NOT_APPLICABLE,

    /**
     * The target failed before generating.
     */
    TARGET_FAILED,
}

/**
 * One row of a capability matrix: an item judged across targets.
 */
public data class MtCapabilityRow(
    val item: String,
    val category: String,
    val capabilityByTarget: Map<MtTarget, MtCapability>,
) {
    /**
     * Targets where the item is fully supported.
     */
    val supportedTargets: List<MtTarget>
        get() = capabilityByTarget.filterValues { it == MtCapability.SUPPORTED }.keys.toList()

    /**
     * Targets where the item is degraded.
     */
    val degradedTargets: List<MtTarget>
        get() = capabilityByTarget.filterValues { it == MtCapability.DEGRADED }.keys.toList()

    /**
     * Targets where the item is absent.
     */
    val absentTargets: List<MtTarget>
        get() = capabilityByTarget.filterValues { it == MtCapability.ABSENT }.keys.toList()

    /**
     * True when every judged target supports the item.
     */
    val isUniversal: Boolean
        get() {
            val judged =
                capabilityByTarget.values.filter {
                    it != MtCapability.NOT_APPLICABLE && it != MtCapability.TARGET_FAILED
                }
            return judged.isNotEmpty() && judged.all { it == MtCapability.SUPPORTED }
        }

    /**
     * Score in the range 0.0 to 1.0: supported counts one, degraded half.
     */
    val score: Double
        get() {
            val judged =
                capabilityByTarget.values.filter {
                    it != MtCapability.NOT_APPLICABLE && it != MtCapability.TARGET_FAILED
                }
            if (judged.isEmpty()) return 1.0
            val points =
                judged.sumOf {
                    when (it) {
                        MtCapability.SUPPORTED -> 1.0
                        MtCapability.DEGRADED -> 0.5
                        else -> 0.0
                    }
                }
            return points / judged.size
        }
}

/**
 * Capability matrix derived from real generation results.
 *
 * Nothing in the matrix is hand asserted: every cell is computed from a
 * bundle produced by actually running the backends, combining output
 * evidence with declared losses and diagnostics. Run it over a user
 * document to judge that document, or over [MtCapabilityProbe] to judge the
 * backends themselves across every kind and feature.
 */
public data class MtCapabilityMatrix(
    val documentName: String,
    val targets: List<MtTarget>,
    val kindRows: List<MtCapabilityRow>,
    val featureRows: List<MtCapabilityRow>,
) {
    /**
     * Every row, kinds first then features.
     */
    val rows: List<MtCapabilityRow> get() = kindRows + featureRows

    /**
     * Row for a kind, or null when the kind was not judged.
     */
    public fun kindRow(kind: String): MtCapabilityRow? = kindRows.firstOrNull { it.item == kind }

    /**
     * Row for a feature, or null when the feature was not judged.
     */
    public fun featureRow(feature: String): MtCapabilityRow? = featureRows.firstOrNull { it.item == feature }

    /**
     * Capability of [kind] on [target].
     */
    public fun capability(
        kind: String,
        target: MtTarget,
    ): MtCapability = kindRow(kind)?.capabilityByTarget?.get(target) ?: MtCapability.NOT_APPLICABLE

    /**
     * Kinds supported by every judged target.
     */
    val universalKinds: List<String>
        get() = kindRows.filter { it.isUniversal }.map { it.item }

    /**
     * Kinds absent on at least one target: the silent drop list.
     */
    val kindsWithGaps: List<MtCapabilityRow>
        get() = kindRows.filter { it.absentTargets.isNotEmpty() }

    /**
     * Mean kind score for [target] over judged kinds, 1.0 when none judged.
     */
    public fun kindScore(target: MtTarget): Double = scoreOf(kindRows, target)

    /**
     * Mean feature score for [target] over judged features.
     */
    public fun featureScore(target: MtTarget): Double = scoreOf(featureRows, target)

    /**
     * Combined score for [target] over kinds and features.
     */
    public fun overallScore(target: MtTarget): Double = scoreOf(rows, target)

    private fun scoreOf(
        selected: List<MtCapabilityRow>,
        target: MtTarget,
    ): Double {
        val judged =
            selected
                .mapNotNull { it.capabilityByTarget[target] }
                .filter { it != MtCapability.NOT_APPLICABLE && it != MtCapability.TARGET_FAILED }
        if (judged.isEmpty()) return 1.0
        val points =
            judged.sumOf {
                when (it) {
                    MtCapability.SUPPORTED -> 1.0
                    MtCapability.DEGRADED -> 0.5
                    else -> 0.0
                }
            }
        return points / judged.size
    }

    /**
     * Targets ranked by overall score, best first, canonical order on ties.
     */
    public fun ranking(): List<Pair<MtTarget, Double>> =
        targets
            .map { it to overallScore(it) }
            .sortedWith(
                compareByDescending<Pair<MtTarget, Double>> { it.second }
                    .thenBy { it.first.ordinal },
            )

    /**
     * Best scoring target, or null when no target was judged.
     */
    val bestTarget: MtTarget? get() = ranking().firstOrNull()?.first

    /**
     * Deterministic one line summary.
     */
    public fun summaryLine(): String =
        "document=" + documentName +
            " targets=" + targets.size +
            " kinds=" + kindRows.size +
            " universalKinds=" + universalKinds.size +
            " kindsWithGaps=" + kindsWithGaps.size +
            " best=" + (bestTarget?.slug ?: "none")
}

/**
 * Feature definition used to derive feature rows from a bundle.
 */
private data class FeatureSpec(
    val name: String,
    val demanded: (MtDocumentInventory) -> Boolean,
    val evidenceMarkers: (MtDocumentInventory) -> List<String>,
    val lossKeywords: List<String>,
)

/**
 * Builds [MtCapabilityMatrix] values from generation bundles.
 */
public object MtCapabilityMatrices {
    private val featureSpecs: List<FeatureSpec> =
        listOf(
            FeatureSpec(
                name = "screens",
                demanded = { it.hasScreens },
                evidenceMarkers = { inventory -> inventory.screenNames },
                lossKeywords = listOf("screen"),
            ),
            FeatureSpec(
                name = "components",
                demanded = { it.hasComponents },
                evidenceMarkers = { inventory -> inventory.componentNames },
                lossKeywords = listOf("component"),
            ),
            FeatureSpec(
                name = "theme-tokens",
                demanded = { it.hasThemeTokens },
                evidenceMarkers = { inventory ->
                    inventory.definedTokens.flatMap { token ->
                        listOf(token, token.substringAfterLast('.'))
                    }
                },
                lossKeywords = listOf("theme", "token", "colour", "color", "palette"),
            ),
            FeatureSpec(
                name = "navigation",
                demanded = { it.hasNavigation },
                evidenceMarkers = { inventory -> inventory.routes + listOf("route", "Route", "navigation") },
                lossKeywords = listOf("navigation", "route", "back stack", "deep link"),
            ),
            FeatureSpec(
                name = "state-bindings",
                demanded = { it.hasBindings },
                evidenceMarkers = { inventory ->
                    inventory.bindingPaths.map { it.substringBefore('.') } +
                        listOf("state", "State", "binding")
                },
                lossKeywords = listOf("state", "binding", "restore", "persist"),
            ),
            FeatureSpec(
                name = "actions",
                demanded = { it.hasActions },
                evidenceMarkers = { inventory -> inventory.actionNames },
                lossKeywords = listOf("action", "handler", "callback"),
            ),
            FeatureSpec(
                name = "resources",
                demanded = { it.hasResources },
                evidenceMarkers = { inventory -> inventory.resourceNames },
                lossKeywords = listOf("resource", "asset", "string"),
            ),
            FeatureSpec(
                name = "accessibility-labels",
                demanded = { it.interactiveNodeCount > 0 },
                evidenceMarkers = { listOf("contentDescription", "accessibility", "aria-", "semantics", "Semantics") },
                lossKeywords = listOf("accessibility", "semantics", "label"),
            ),
            FeatureSpec(
                name = "forms",
                demanded = { inventory ->
                    inventory.countOf(MtNodeKinds.TEXT_FIELD) > 0 ||
                        inventory.countOf(MtNodeKinds.SWITCH) > 0 ||
                        inventory.countOf(MtNodeKinds.CHECKBOX) > 0 ||
                        inventory.countOf(MtNodeKinds.SLIDER) > 0
                },
                evidenceMarkers = { listOf("TextField", "Switch", "Checkbox", "Slider", "input", "toggle") },
                lossKeywords = listOf("form", "validation", "keyboard", "focus"),
            ),
            FeatureSpec(
                name = "collections",
                demanded = { inventory ->
                    inventory.countOf(MtNodeKinds.LIST) > 0 ||
                        inventory.countOf(MtNodeKinds.GRID) > 0
                },
                evidenceMarkers = { listOf("List", "Grid", "LazyColumn", "ListView", "FlatList", "ul", "grid") },
                lossKeywords = listOf("list", "grid", "recycl", "virtual"),
            ),
            FeatureSpec(
                name = "overlays",
                demanded = { inventory -> inventory.countOf(MtNodeKinds.DIALOG) > 0 },
                evidenceMarkers = { listOf("Dialog", "dialog", "Alert", "sheet", "modal") },
                lossKeywords = listOf("dialog", "sheet", "overlay", "modal"),
            ),
            FeatureSpec(
                name = "dynamic-content",
                demanded = { inventory ->
                    inventory.countOf(MtNodeKinds.CONDITIONAL) > 0 ||
                        inventory.countOf(MtNodeKinds.REPEAT) > 0
                },
                evidenceMarkers = { listOf("if", "for", "map", "Conditional", "Repeat") },
                lossKeywords = listOf("conditional", "repeat", "dynamic"),
            ),
        )

    /**
     * Names of the features judged by the matrix, in row order.
     */
    public val featureNames: List<String> get() = featureSpecs.map { it.name }

    /**
     * Builds the matrix for [bundle], judging the kinds the document uses.
     */
    public fun of(bundle: MtMultiTargetResult): MtCapabilityMatrix =
        of(bundle, MtDocumentInventories.of(bundle.document), judgedKinds = null)

    /**
     * Builds the matrix for [bundle] judging exactly [judgedKinds]; kinds
     * absent from the document are marked not applicable per target.
     */
    public fun of(
        bundle: MtMultiTargetResult,
        inventory: MtDocumentInventory,
        judgedKinds: List<String>?,
    ): MtCapabilityMatrix {
        val report = MtConsistencyReports.of(bundle, inventory)
        val kinds = judgedKinds ?: inventory.usedKinds
        val coverageByKind = report.kindCoverage.associateBy { it.item }
        val kindRows =
            kinds.map { kind ->
                val demanded = inventory.countOf(kind) > 0
                val coverage = coverageByKind[kind]
                val cells = linkedMapOf<MtTarget, MtCapability>()
                for (outcome in bundle.outcomes) {
                    cells[outcome.target] =
                        when {
                            outcome is MtTargetOutcome.Failed -> {
                                MtCapability.TARGET_FAILED
                            }

                            !demanded -> {
                                MtCapability.NOT_APPLICABLE
                            }

                            else -> {
                                when (coverage?.statusByTarget?.get(outcome.target)) {
                                    MtCoverageStatus.EVIDENCED -> {
                                        if (mentionsKind(outcome.losses, kind)) {
                                            MtCapability.DEGRADED
                                        } else {
                                            MtCapability.SUPPORTED
                                        }
                                    }

                                    MtCoverageStatus.DECLARED_GAP -> {
                                        MtCapability.DEGRADED
                                    }

                                    MtCoverageStatus.TARGET_FAILED -> {
                                        MtCapability.TARGET_FAILED
                                    }

                                    else -> {
                                        MtCapability.ABSENT
                                    }
                                }
                            }
                        }
                }
                MtCapabilityRow(item = kind, category = "kind", capabilityByTarget = cells)
            }
        val featureRows =
            featureSpecs.map { spec ->
                val demanded = spec.demanded(inventory)
                val markers =
                    spec
                        .evidenceMarkers(inventory)
                        .flatMap { MtConsistencyReports.nameVariants(it) }
                        .filter { it.length >= 3 }
                        .distinct()
                val cells = linkedMapOf<MtTarget, MtCapability>()
                for (outcome in bundle.outcomes) {
                    cells[outcome.target] =
                        when {
                            outcome is MtTargetOutcome.Failed -> {
                                MtCapability.TARGET_FAILED
                            }

                            !demanded -> {
                                MtCapability.NOT_APPLICABLE
                            }

                            else -> {
                                val text = outcome.files.joinToString("\n") { it.path + "\n" + it.content }
                                val evidenced = markers.any { marker -> marker in text }
                                val lossy =
                                    outcome.losses.any { loss ->
                                        val lower = loss.lowercase()
                                        spec.lossKeywords.any { keyword -> keyword in lower }
                                    }
                                when {
                                    evidenced && !lossy -> MtCapability.SUPPORTED
                                    evidenced && lossy -> MtCapability.DEGRADED
                                    !evidenced && lossy -> MtCapability.DEGRADED
                                    else -> MtCapability.ABSENT
                                }
                            }
                        }
                }
                MtCapabilityRow(item = spec.name, category = "feature", capabilityByTarget = cells)
            }
        return MtCapabilityMatrix(
            documentName = bundle.document.name,
            targets = bundle.targets,
            kindRows = kindRows,
            featureRows = featureRows,
        )
    }

    private fun mentionsKind(
        losses: List<String>,
        kind: String,
    ): Boolean {
        val variants = MtConsistencyReports.nameVariants(kind).map { it.lowercase() }
        return losses.any { loss ->
            val lower = loss.lowercase()
            variants.any { variant -> variant in lower }
        }
    }

    /**
     * Runs the probe document through [registry] and builds the matrix over
     * every canonical kind, judging the backends rather than a user document.
     */
    public fun probe(
        registry: MtBackendRegistry,
        options: MtMultiTargetOptions = MtMultiTargetOptions.ALL,
    ): MtCapabilityMatrix {
        val document = MtCapabilityProbe.document()
        val bundle = MtMultiTargetGenerator.generate(registry, document, options)
        return of(bundle, MtDocumentInventories.of(document), judgedKinds = MtNodeKinds.all)
    }
}

/**
 * Synthetic document exercising every kind and feature.
 *
 * The probe is deliberately ordinary: valid routes, a defined component
 * that is actually instantiated, defined theme tokens that are referenced,
 * sane slider bounds and labelled interactive nodes. A backend that loses
 * fidelity on the probe is losing it on well formed input, which is exactly
 * what the capability matrix is meant to expose.
 */
public object MtCapabilityProbe {
    /**
     * Builds the probe document. Pure and deterministic.
     */
    public fun document(): MtDocument {
        val component =
            MtComponent(
                id = MtId("probe-card"),
                name = "ProbeCard",
                root =
                    MtNode(
                        id = MtId("probe-card-root"),
                        kind = MtNodeKinds.CARD,
                        props = listOf(MtProp("padding", MtValue.Number(12.0))),
                        children =
                            listOf(
                                MtNode(
                                    id = MtId("probe-card-title"),
                                    kind = MtNodeKinds.TEXT,
                                    props = listOf(MtProp("text", MtValue.Binding("title"))),
                                ),
                            ),
                    ),
                params =
                    listOf(
                        MtParam(
                            name = "title",
                            type = "String",
                            default = MtValue.Text("Probe title"),
                            required = true,
                        ),
                    ),
            )
        val kinds = MtNodeKinds.all
        val screens =
            kinds.chunked(6).mapIndexed { screenIndex, chunk ->
                val children =
                    chunk.mapIndexed { index, kind ->
                        probeNode(kind, screenIndex * 10 + index)
                    }
                MtScreen(
                    id = MtId("probe-screen-" + screenIndex),
                    name = "ProbeScreen" + screenIndex,
                    root =
                        MtNode(
                            id = MtId("probe-root-" + screenIndex),
                            kind = MtNodeKinds.COLUMN,
                            props = listOf(MtProp("padding", MtValue.Number(16.0))),
                            children = children,
                        ),
                    route = "/probe/" + screenIndex,
                )
            }
        return MtDocument(
            id = MtId("capability-probe"),
            name = "CapabilityProbe",
            schemaVersion = 1,
            screens = screens,
            theme =
                MtTheme(
                    name = "probe",
                    tokens =
                        mapOf(
                            "color.primary" to MtValue.Color(0xFF3366FFL),
                            "color.surface" to MtValue.Color(0xFFFFFFFFL),
                            "spacing.page" to MtValue.Number(16.0),
                        ),
                    dark = false,
                ),
            components = listOf(component),
            resources =
                listOf(
                    MtResource(MtId("probe-app-name"), "string", "app_name", "CapabilityProbe"),
                    MtResource(MtId("probe-logo"), "image", "logo", "images/logo.png"),
                ),
        )
    }

    private fun probeNode(
        kind: String,
        index: Int,
    ): MtNode {
        val props =
            mutableListOf(
                MtProp("text", MtValue.Text("Probe " + kind)),
                MtProp("label", MtValue.Text("Label " + kind)),
                MtProp("placeholder", MtValue.Text("Hint " + kind)),
                MtProp("contentDescription", MtValue.Text("Description " + kind)),
                MtProp("onClick", MtValue.Text("onProbeAction")),
                MtProp("route", MtValue.Text("/probe/0")),
                MtProp("src", MtValue.Text("images/probe.png")),
                MtProp("icon", MtValue.Text("star")),
                MtProp("checked", MtValue.Bool(true)),
                MtProp("value", MtValue.Number(0.5)),
                MtProp("min", MtValue.Number(0.0)),
                MtProp("max", MtValue.Number(1.0)),
                MtProp("padding", MtValue.Number(8.0)),
                MtProp("gap", MtValue.Number(4.0)),
                MtProp("color", MtValue.TokenRef("color.primary")),
                MtProp("background", MtValue.TokenRef("color.surface")),
                MtProp("enabled", MtValue.Bool(true)),
                MtProp("visible", MtValue.Bool(true)),
            )
        if (kind == MtNodeKinds.COMPONENT_INSTANCE) {
            props.add(MtProp("component", MtValue.Text("ProbeCard")))
            props.add(MtProp("title", MtValue.Text("Instance title")))
        }
        if (kind == MtNodeKinds.CONDITIONAL) {
            props.add(MtProp("condition", MtValue.Binding("flags.showProbe")))
        }
        if (kind == MtNodeKinds.REPEAT) {
            props.add(MtProp("items", MtValue.Binding("probeItems")))
        }
        val containerKinds =
            setOf(
                MtNodeKinds.COLUMN,
                MtNodeKinds.ROW,
                MtNodeKinds.BOX,
                MtNodeKinds.CARD,
                MtNodeKinds.LIST,
                MtNodeKinds.SCAFFOLD,
                MtNodeKinds.SCROLL,
                MtNodeKinds.GRID,
                MtNodeKinds.CONDITIONAL,
                MtNodeKinds.REPEAT,
                MtNodeKinds.TABS,
                MtNodeKinds.DIALOG,
                MtNodeKinds.BOTTOM_BAR,
                MtNodeKinds.TOP_BAR,
            )
        val children =
            if (kind in containerKinds) {
                listOf(
                    MtNode(
                        id = MtId("probe-child-" + index),
                        kind = MtNodeKinds.TEXT,
                        props = listOf(MtProp("text", MtValue.Text("Child of " + kind))),
                    ),
                )
            } else {
                emptyList()
            }
        return MtNode(
            id = MtId("probe-node-" + index + "-" + kind.lowercase()),
            kind = kind,
            props = props,
            children = children,
        )
    }
}
