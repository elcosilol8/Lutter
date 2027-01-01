package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/** How one property should render in the inspector for the target set. */
public enum class MtPropVisibility {
    /** Fully supported on every enabled target. */
    NORMAL,

    /** Supported on the primary, lossy on some secondary target. */
    WARN_SECONDARY,

    /** Lossy on the primary target; show the fallback note. */
    DIMMED,

    /** Unsupported on the primary target; editing has no effect there. */
    DISABLED,
}

/** Inspector row model for one property of the selected node. */
public data class MtPropRow(
    val name: String,
    val value: MtValue?,
    val visibility: MtPropVisibility,
    val primarySupport: MtSupport,
    val note: String,
    val presentOnNode: Boolean,
) {
    val isEditable: Boolean get() = visibility != MtPropVisibility.DISABLED
    val showsWarning: Boolean
        get() =
            visibility == MtPropVisibility.WARN_SECONDARY ||
                visibility == MtPropVisibility.DIMMED
}

/**
 * Per-target property visibility for the inspector (idea 41).
 *
 * This only computes row state; the inspector surface itself belongs to
 * other ideas and is not modified here. Rows cover the common properties
 * plus any extra properties present on the node.
 */
public object MtPropVisibilityLogic {
    /** Visibility of [prop] given primary and secondary targets. */
    public fun visibility(
        prop: String,
        primary: MtTarget,
        secondaries: List<MtTarget>,
    ): MtPropVisibility {
        val primarySupport = MtPropMatrix.support(primary, prop)
        if (primarySupport == MtSupport.UNSUPPORTED) {
            return MtPropVisibility.DISABLED
        }
        if (primarySupport.isLossy) return MtPropVisibility.DIMMED
        val secondaryLossy =
            secondaries.any {
                MtPropMatrix.support(it, prop).isLossy
            }
        return if (secondaryLossy) {
            MtPropVisibility.WARN_SECONDARY
        } else {
            MtPropVisibility.NORMAL
        }
    }

    /** Rows for [node] under the selector state, common props first. */
    public fun rows(
        node: MtNode,
        targets: MtTargetSelectorState,
    ): List<MtPropRow> {
        val names = (MtPropMatrix.props + node.props.map { it.name }).distinct()
        return names.map { name ->
            val capability = MtPropMatrix.capability(targets.primary, name)
            MtPropRow(
                name = name,
                value = node.prop(name),
                visibility = visibility(name, targets.primary, targets.secondaries),
                primarySupport = capability.support,
                note = capability.note,
                presentOnNode = node.prop(name) != null,
            )
        }
    }

    /** Rows that carry a warning, for the inspector header badge. */
    public fun warningRows(
        node: MtNode,
        targets: MtTargetSelectorState,
    ): List<MtPropRow> = rows(node, targets).filter { it.showsWarning && it.presentOnNode }

    /** Count of set properties that are lossy on the primary target. */
    public fun lossySetCount(
        node: MtNode,
        primary: MtTarget,
    ): Int = node.props.count { MtPropMatrix.support(primary, it.name).isLossy }

    /**
     * Suggested replacement property for a dropped one, when a known
     * mapping exists; null otherwise.
     */
    public fun replacementFor(
        prop: String,
        target: MtTarget,
    ): String? {
        if (MtPropMatrix.support(target, prop) != MtSupport.UNSUPPORTED) return null
        return when (prop) {
            "onClick" -> "route"
            "gap" -> "padding"
            "margin" -> "padding"
            "elevation" -> "cornerRadius"
            else -> null
        }
    }
}

/**
 * Layout diagnostics beyond the solver: spacing off-scale, inconsistent
 * gaps, alignment drift and fixed sizes inside flexible parents. Pure
 * checks over a layout tree plus solver placements.
 */
public object MtLayoutDiagnostics {
    /** Runs every check and returns issues sorted by node then code. */
    public fun analyze(
        root: MtLayoutNode,
        result: MtLayoutResult,
    ): List<MtLayoutIssue> {
        val issues = mutableListOf<MtLayoutIssue>()
        issues.addAll(MtAutoLayoutSolver.fillInScrollIssues(root))
        walk(root) { node ->
            checkSpacing(node, issues)
            checkFixedInFlexible(node, issues)
        }
        checkAlignmentDrift(root, result, issues)
        return issues.sortedWith(
            compareBy<MtLayoutIssue> { it.nodeId.value }.thenBy { it.code },
        )
    }

    private fun walk(
        node: MtLayoutNode,
        visit: (MtLayoutNode) -> Unit,
    ) {
        visit(node)
        for (child in node.children) walk(child, visit)
    }

    private fun checkSpacing(
        node: MtLayoutNode,
        issues: MutableList<MtLayoutIssue>,
    ) {
        val layout = node.layout ?: return
        if (layout.gap > 0.0 && !MtSpacingScale.isOnScale(layout.gap)) {
            issues.add(
                MtLayoutIssue(
                    "MT060",
                    node.id,
                    "Gap " + mtFormatNumber(layout.gap) + " is off the spacing scale",
                ),
            )
        }
        val padding = layout.padding
        val values = listOf(padding.left, padding.top, padding.right, padding.bottom)
        if (values.any { it > 0.0 && !MtSpacingScale.isOnScale(it) }) {
            issues.add(
                MtLayoutIssue(
                    "MT060",
                    node.id,
                    "Padding is off the spacing scale",
                ),
            )
        }
    }

    private fun checkFixedInFlexible(
        node: MtLayoutNode,
        issues: MutableList<MtLayoutIssue>,
    ) {
        val layout = node.layout ?: return
        for (child in node.visibleChildren) {
            val mainSizing = if (layout.isRow) child.widthSizing else child.heightSizing
            if (mainSizing.mode == MtSizeMode.FIXED &&
                mainSizing.fixed > 0.0 &&
                layout.arrangement == MtArrangement.SPACE_BETWEEN
            ) {
                issues.add(
                    MtLayoutIssue(
                        "MT009",
                        child.id,
                        child.kind + " has a fixed main size inside a " +
                            "space-between container",
                    ),
                )
            }
        }
    }

    private fun checkAlignmentDrift(
        root: MtLayoutNode,
        result: MtLayoutResult,
        issues: MutableList<MtLayoutIssue>,
    ) {
        walk(root) { node ->
            val layout = node.layout ?: return@walk
            if (!layout.isColumn || layout.alignH != MtAlignH.START) return@walk
            val children = node.visibleChildren
            if (children.size < 3) return@walk
            val lefts = children.mapNotNull { result.rectOf(it.id)?.left }
            if (lefts.size < 3) return@walk
            val min = lefts.minOrNull() ?: return@walk
            val drifted =
                children.filter { child ->
                    val left = result.rectOf(child.id)?.left ?: return@filter false
                    left - min in 0.5..4.0
                }
            for (child in drifted) {
                issues.add(
                    MtLayoutIssue(
                        "MT032",
                        child.id,
                        child.kind + " is almost aligned with its siblings; " +
                            "snap it to the shared edge",
                    ),
                )
            }
        }
    }

    /** Converts layout issues into editor diagnostics for a target. */
    public fun toDiagnostics(
        issues: List<MtLayoutIssue>,
        target: MtTarget,
    ): List<MtEditorDiagnostic> =
        issues.map { issue ->
            MtEditorDiagnostic(
                target = target,
                code = issue.code,
                severity =
                    MtDiagnosticCatalog.info(issue.code)?.severity
                        ?: MtSeverity.WARNING,
                message = issue.message,
                nodeId = issue.nodeId,
            )
        }
}

/**
 * Compare-mode state: which two preview configs are being compared and
 * how the comparison is presented (side by side, overlay, swipe).
 */
public enum class MtCompareStyle { SIDE_BY_SIDE, OVERLAY, SWIPE, DIFFERENCE }

public data class MtCompareState(
    val leftConfigId: String? = null,
    val rightConfigId: String? = null,
    val style: MtCompareStyle = MtCompareStyle.SIDE_BY_SIDE,
    val swipeFraction: Double = 0.5,
    val overlayOpacity: Double = 0.5,
) {
    val isReady: Boolean
        get() =
            leftConfigId != null &&
                rightConfigId != null &&
                leftConfigId != rightConfigId

    public fun withLeft(id: String): MtCompareState = copy(leftConfigId = id)

    public fun withRight(id: String): MtCompareState = copy(rightConfigId = id)

    public fun swap(): MtCompareState = copy(leftConfigId = rightConfigId, rightConfigId = leftConfigId)

    public fun withStyle(next: MtCompareStyle): MtCompareState = copy(style = next)

    public fun withSwipe(fraction: Double): MtCompareState = copy(swipeFraction = fraction.coerceIn(0.0, 1.0))

    public fun withOpacity(opacity: Double): MtCompareState = copy(overlayOpacity = opacity.coerceIn(0.0, 1.0))

    /** Clip rect for the right image in swipe mode. */
    public fun swipeClipRect(area: MtRect): MtRect =
        MtRect(
            area.left + area.width * swipeFraction,
            area.top,
            area.width * (1.0 - swipeFraction),
            area.height,
        )

    public companion object {
        /** Default comparison: primary target config vs first secondary. */
        public fun defaultFor(session: MtPreviewSession): MtCompareState {
            val configs = session.configs
            if (configs.size < 2) return MtCompareState()
            val first = configs[0]
            val otherTarget =
                configs.firstOrNull { it.target != first.target }
                    ?: configs[1]
            return MtCompareState(
                leftConfigId = first.id,
                rightConfigId = otherTarget.id,
            )
        }
    }
}
