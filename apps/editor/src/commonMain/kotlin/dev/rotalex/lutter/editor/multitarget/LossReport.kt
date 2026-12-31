package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Category of a visible loss when a document is generated for a target.
 *
 * Losses are never silent (idea 41): every category maps to a panel section
 * with an explanation and, where possible, a suggested fix.
 */
public enum class MtLossCategory(
    public val label: String,
    public val explanation: String,
) {
    UNSUPPORTED_KIND(
        "Unsupported node",
        "The target has no equivalent; a placeholder is generated",
    ),
    EMULATED_KIND(
        "Emulated node",
        "Built from primitives; spacing or elevation may differ",
    ),
    PARTIAL_KIND(
        "Partial node",
        "Native construct exists but some properties are dropped",
    ),
    DROPPED_PROP(
        "Dropped property",
        "The property has no effect on this target",
    ),
    APPROXIMATED_PROP(
        "Approximated property",
        "The property is converted to the nearest supported form",
    ),
    BACKEND_REPORTED(
        "Reported by backend",
        "The generator reported this loss during export",
    ),
}

/** One visible loss, tied to a node when the source is known. */
public data class MtLoss(
    val target: MtTarget,
    val category: MtLossCategory,
    val message: String,
    val nodeId: MtId? = null,
    val kind: String = "",
    val prop: String = "",
    val fallback: String = "",
) {
    /** Stable identity for acknowledgement persistence. */
    val key: String
        get() =
            target.name + "|" + category.name + "|" +
                (nodeId?.value ?: "-") + "|" + kind + "|" + prop + "|" + message

    val severityRank: Int
        get() =
            when (category) {
                MtLossCategory.UNSUPPORTED_KIND -> 4
                MtLossCategory.PARTIAL_KIND -> 3
                MtLossCategory.DROPPED_PROP -> 3
                MtLossCategory.EMULATED_KIND -> 2
                MtLossCategory.APPROXIMATED_PROP -> 1
                MtLossCategory.BACKEND_REPORTED -> 2
            }

    public fun describe(): String {
        val where = if (nodeId != null) " on node " + nodeId.value else ""
        val via = if (fallback.isNotEmpty()) " (fallback: " + fallback + ")" else ""
        return category.label + where + ": " + message + via
    }
}

/** Statistics gathered by walking a document tree once. */
public data class MtDocumentScan(
    val nodeCount: Int,
    val kinds: Map<String, Int>,
    val props: Map<String, Int>,
    val maxDepth: Int,
    val screenCount: Int,
    val componentCount: Int,
) {
    val usedKinds: Set<String> get() = kinds.keys
    val usedProps: Set<String> get() = props.keys

    public fun kindCount(kind: String): Int = kinds[kind] ?: 0

    public fun propCount(prop: String): Int = props[prop] ?: 0

    /** Kinds sorted by usage, most used first. */
    public fun kindsByUsage(): List<Pair<String, Int>> =
        kinds.entries.map { it.key to it.value }.sortedByDescending { it.second }
}

/** Walks every screen and component tree of [document] once. */
public fun mtScanDocument(document: MtDocument): MtDocumentScan {
    val kinds = mutableMapOf<String, Int>()
    val props = mutableMapOf<String, Int>()
    var nodeCount = 0
    var maxDepth = 0

    fun walk(
        node: MtNode,
        depth: Int,
    ) {
        nodeCount++
        if (depth > maxDepth) maxDepth = depth
        kinds[node.kind] = (kinds[node.kind] ?: 0) + 1
        for (prop in node.props) {
            props[prop.name] = (props[prop.name] ?: 0) + 1
        }
        for (child in node.children) walk(child, depth + 1)
    }
    for (screen in document.screens) walk(screen.root, 1)
    for (component in document.components) walk(component.root, 1)
    return MtDocumentScan(
        nodeCount = nodeCount,
        kinds = kinds,
        props = props,
        maxDepth = maxDepth,
        screenCount = document.screens.size,
        componentCount = document.components.size,
    )
}

/** All nodes of [document] in document order, screens then components. */
public fun mtAllNodes(document: MtDocument): List<MtNode> {
    val result = mutableListOf<MtNode>()

    fun walk(node: MtNode) {
        result.add(node)
        for (child in node.children) walk(child)
    }
    for (screen in document.screens) walk(screen.root)
    for (component in document.components) walk(component.root)
    return result
}

/** Finds a node by id anywhere in [document]. */
public fun mtFindNode(
    document: MtDocument,
    id: MtId,
): MtNode? = mtAllNodes(document).firstOrNull { it.id == id }

/** Path of node ids from a screen root down to [id], empty when absent. */
public fun mtNodePath(
    document: MtDocument,
    id: MtId,
): List<MtId> {
    fun search(
        node: MtNode,
        trail: List<MtId>,
    ): List<MtId>? {
        val next = trail + node.id
        if (node.id == id) return next
        for (child in node.children) {
            val found = search(child, next)
            if (found != null) return found
        }
        return null
    }
    for (screen in document.screens) {
        search(screen.root, emptyList())?.let { return it }
    }
    for (component in document.components) {
        search(component.root, emptyList())?.let { return it }
    }
    return emptyList()
}

/**
 * Predicts losses for [target] from the capability matrices, before any
 * backend runs. One loss per affected node for kinds, one per node and
 * property for props, so the panel can jump to the exact node.
 */
public fun mtPredictLosses(
    document: MtDocument,
    target: MtTarget,
): List<MtLoss> {
    val losses = mutableListOf<MtLoss>()
    for (node in mtAllNodes(document)) {
        val capability = MtCapabilityMatrix.capability(target, node.kind)
        when (capability.support) {
            MtSupport.FULL -> {
                Unit
            }

            MtSupport.UNSUPPORTED -> {
                losses.add(
                    MtLoss(
                        target,
                        MtLossCategory.UNSUPPORTED_KIND,
                        node.kind + " cannot render on " + MtTargetCatalog.label(target),
                        node.id,
                        node.kind,
                        "",
                        capability.fallback,
                    ),
                )
            }

            MtSupport.PARTIAL -> {
                losses.add(
                    MtLoss(
                        target,
                        MtLossCategory.PARTIAL_KIND,
                        node.kind + " is partial on " + MtTargetCatalog.label(target),
                        node.id,
                        node.kind,
                        "",
                        capability.fallback,
                    ),
                )
            }

            MtSupport.EMULATED -> {
                losses.add(
                    MtLoss(
                        target,
                        MtLossCategory.EMULATED_KIND,
                        node.kind + " is emulated on " + MtTargetCatalog.label(target),
                        node.id,
                        node.kind,
                        "",
                        capability.fallback,
                    ),
                )
            }
        }
        for (prop in node.props) {
            val propCapability = MtPropMatrix.capability(target, prop.name)
            when (propCapability.support) {
                MtSupport.FULL -> {
                    Unit
                }

                MtSupport.UNSUPPORTED -> {
                    losses.add(
                        MtLoss(
                            target,
                            MtLossCategory.DROPPED_PROP,
                            "Property " + prop.name + " is dropped",
                            node.id,
                            node.kind,
                            prop.name,
                            propCapability.note,
                        ),
                    )
                }

                MtSupport.PARTIAL, MtSupport.EMULATED -> {
                    losses.add(
                        MtLoss(
                            target,
                            MtLossCategory.APPROXIMATED_PROP,
                            "Property " + prop.name + " is approximated",
                            node.id,
                            node.kind,
                            prop.name,
                            propCapability.note,
                        ),
                    )
                }
            }
        }
    }
    return losses.sortedWith(
        compareByDescending<MtLoss> { it.severityRank }
            .thenBy { it.nodeId?.value ?: "" }
            .thenBy { it.prop },
    )
}

/** Converts backend-reported loss strings into editor losses. */
public fun mtBackendLosses(result: MtGenerationResult): List<MtLoss> =
    result.losses.map { message ->
        MtLoss(result.target, MtLossCategory.BACKEND_REPORTED, message)
    }

/**
 * Loss board across targets with user acknowledgements.
 *
 * Predicted losses refresh on every edit; backend losses replace the
 * prediction for their target after export. Acknowledged losses stay
 * visible but dimmed, and never block export.
 */
public data class MtLossBoard(
    val predicted: Map<MtTarget, List<MtLoss>> = emptyMap(),
    val reported: Map<MtTarget, List<MtLoss>> = emptyMap(),
    val acknowledgedKeys: Set<String> = emptySet(),
    val showAcknowledged: Boolean = true,
) {
    /** Effective losses for [target]: reported wins over predicted. */
    public fun lossesFor(target: MtTarget): List<MtLoss> = reported[target] ?: predicted[target] ?: emptyList()

    /** Effective losses for every target that has any. */
    val all: List<MtLoss>
        get() = MtTarget.entries.flatMap { lossesFor(it) }

    val visible: List<MtLoss>
        get() =
            if (showAcknowledged) {
                all
            } else {
                all.filter { it.key !in acknowledgedKeys }
            }

    val unacknowledgedCount: Int get() = all.count { it.key !in acknowledgedKeys }
    val acknowledgedCount: Int get() = all.count { it.key in acknowledgedKeys }

    public fun unacknowledgedFor(target: MtTarget): Int = lossesFor(target).count { it.key !in acknowledgedKeys }

    /** Worst loss category present for [target], null when lossless. */
    public fun worstFor(target: MtTarget): MtLossCategory? = lossesFor(target).maxByOrNull { it.severityRank }?.category

    public fun isLossless(target: MtTarget): Boolean = lossesFor(target).isEmpty()

    /** Losses grouped by category for the panel sections. */
    public fun visibleByCategory(): Map<MtLossCategory, List<MtLoss>> = visible.groupBy { it.category }

    /** Losses grouped by node for canvas badges. */
    public fun visibleByNode(): Map<MtId, List<MtLoss>> = visible.filter { it.nodeId != null }.groupBy { it.nodeId!! }

    /** Refreshes predictions for [targets] from the current document. */
    public fun refreshPredictions(
        document: MtDocument,
        targets: List<MtTarget>,
    ): MtLossBoard =
        copy(
            predicted = predicted + targets.associateWith { mtPredictLosses(document, it) },
        )

    /** Records a backend result, replacing prediction with reported losses. */
    public fun withBackendResult(result: MtGenerationResult): MtLossBoard =
        copy(
            reported = reported + (result.target to mtBackendLosses(result)),
        )

    /** Drops reported losses so predictions show again after an edit. */
    public fun invalidateReported(target: MtTarget): MtLossBoard = copy(reported = reported - target)

    public fun acknowledge(loss: MtLoss): MtLossBoard = copy(acknowledgedKeys = acknowledgedKeys + loss.key)

    public fun unacknowledge(loss: MtLoss): MtLossBoard = copy(acknowledgedKeys = acknowledgedKeys - loss.key)

    public fun acknowledgeAll(target: MtTarget): MtLossBoard =
        copy(
            acknowledgedKeys = acknowledgedKeys + lossesFor(target).map { it.key },
        )

    public fun isAcknowledged(loss: MtLoss): Boolean = loss.key in acknowledgedKeys

    /** Fidelity score 0 to 1 for [target]: 1 means lossless. */
    public fun fidelity(
        target: MtTarget,
        nodeCount: Int,
    ): Double {
        if (nodeCount <= 0) return 1.0
        val penalty = lossesFor(target).sumOf { it.severityRank }.toDouble()
        val worst = nodeCount * 4.0
        return (1.0 - penalty / worst).coerceIn(0.0, 1.0)
    }

    /** One-line summary per target for the export dialog. */
    public fun summaryLine(target: MtTarget): String {
        val losses = lossesFor(target)
        if (losses.isEmpty()) {
            return MtTargetCatalog.label(target) + ": lossless"
        }
        val unsupported = losses.count { it.category == MtLossCategory.UNSUPPORTED_KIND }
        val rest = losses.size - unsupported
        val parts = mutableListOf<String>()
        if (unsupported > 0) parts.add(unsupported.toString() + " unsupported")
        if (rest > 0) parts.add(rest.toString() + " approximated")
        return MtTargetCatalog.label(target) + ": " + parts.joinToString(", ")
    }

    /** Export gate: unsupported kinds must be acknowledged first. */
    public fun blocksExport(target: MtTarget): Boolean =
        lossesFor(target).any {
            it.category == MtLossCategory.UNSUPPORTED_KIND && it.key !in acknowledgedKeys
        }
}
