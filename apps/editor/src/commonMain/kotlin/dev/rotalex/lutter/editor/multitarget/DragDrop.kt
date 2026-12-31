package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId

/** Where a dragged node would land relative to a drop target. */
public enum class MtDropPosition { BEFORE, AFTER, INSIDE, NONE }

/** Resolved drop target with insertion index and indicator rect. */
public data class MtDropTarget(
    val parentId: MtId,
    val index: Int,
    val position: MtDropPosition,
    val indicator: MtRect,
    val referenceId: MtId? = null,
)

/**
 * Drag and drop resolution for reparenting and reordering on the canvas
 * and in the outline (pending ideas 7 and 11 companion).
 *
 * The pointer position inside a candidate rect decides before, after or
 * inside: edge bands reorder among siblings, the middle drops inside a
 * container. Dragging a node over its own subtree is never a valid drop.
 */
public object MtDragDrop {
    /** Fraction of a rect height or width treated as reorder band. */
    public const val EDGE_BAND: Double = 0.25

    /**
     * Resolves a drop at [point] for [draggedIds] over laid-out [nodes].
     * [layoutDirection] maps parent id to its main axis so bands follow
     * row or column orientation.
     */
    public fun resolve(
        nodes: List<MtHitNode>,
        draggedIds: Set<MtId>,
        point: MtPoint,
        layoutDirection: Map<MtId, MtLayoutDirection> = emptyMap(),
    ): MtDropTarget? {
        val candidates =
            MtPicker
                .candidatesAt(nodes, point)
                .filter { candidate ->
                    candidate.id !in draggedIds &&
                        draggedIds.none { dragged ->
                            MtPicker.isAncestor(nodes, dragged, candidate.id)
                        }
                }
        val target = candidates.firstOrNull() ?: return null
        val parent =
            target.parentId?.let { parentId ->
                nodes.firstOrNull { it.id == parentId }
            }
        val parentDirection = parent?.let { layoutDirection[it.id] }
        val isContainer = target.kind in MtActionContext.CONTAINER_KINDS
        val band = edgeBand(target, point, parentDirection)
        return when {
            band == MtDropPosition.INSIDE && isContainer -> {
                MtDropTarget(
                    parentId = target.id,
                    index = MtPicker.childrenOf(nodes, target.id).size,
                    position = MtDropPosition.INSIDE,
                    indicator = target.bounds.inflate(2.0),
                    referenceId = target.id,
                )
            }

            band == MtDropPosition.BEFORE && parent != null -> {
                MtDropTarget(
                    parentId = parent.id,
                    index = siblingIndex(nodes, target),
                    position = MtDropPosition.BEFORE,
                    indicator = indicatorRect(target, parentDirection, before = true),
                    referenceId = target.id,
                )
            }

            band == MtDropPosition.AFTER && parent != null -> {
                MtDropTarget(
                    parentId = parent.id,
                    index = siblingIndex(nodes, target) + 1,
                    position = MtDropPosition.AFTER,
                    indicator = indicatorRect(target, parentDirection, before = false),
                    referenceId = target.id,
                )
            }

            isContainer -> {
                MtDropTarget(
                    parentId = target.id,
                    index = MtPicker.childrenOf(nodes, target.id).size,
                    position = MtDropPosition.INSIDE,
                    indicator = target.bounds.inflate(2.0),
                    referenceId = target.id,
                )
            }

            parent != null -> {
                MtDropTarget(
                    parentId = parent.id,
                    index = siblingIndex(nodes, target) + 1,
                    position = MtDropPosition.AFTER,
                    indicator = indicatorRect(target, parentDirection, before = false),
                    referenceId = target.id,
                )
            }

            else -> {
                null
            }
        }
    }

    private fun siblingIndex(
        nodes: List<MtHitNode>,
        target: MtHitNode,
    ): Int =
        MtPicker
            .siblingsOf(nodes, target.id)
            .indexOfFirst { it.id == target.id }
            .coerceAtLeast(0)

    private fun edgeBand(
        target: MtHitNode,
        point: MtPoint,
        parentDirection: MtLayoutDirection?,
    ): MtDropPosition {
        val horizontal = parentDirection == MtLayoutDirection.HORIZONTAL
        val fraction =
            if (horizontal) {
                if (target.bounds.width <= 0.0) {
                    0.5
                } else {
                    (point.x - target.bounds.left) / target.bounds.width
                }
            } else {
                if (target.bounds.height <= 0.0) {
                    0.5
                } else {
                    (point.y - target.bounds.top) / target.bounds.height
                }
            }
        return when {
            fraction < EDGE_BAND -> MtDropPosition.BEFORE
            fraction > 1.0 - EDGE_BAND -> MtDropPosition.AFTER
            else -> MtDropPosition.INSIDE
        }
    }

    private fun indicatorRect(
        target: MtHitNode,
        parentDirection: MtLayoutDirection?,
        before: Boolean,
    ): MtRect {
        val horizontal = parentDirection == MtLayoutDirection.HORIZONTAL
        val thickness = 2.0
        return if (horizontal) {
            val x = if (before) target.bounds.left else target.bounds.right
            MtRect(x - thickness / 2.0, target.bounds.top, thickness, target.bounds.height)
        } else {
            val y = if (before) target.bounds.top else target.bounds.bottom
            MtRect(target.bounds.left, y - thickness / 2.0, target.bounds.width, thickness)
        }
    }

    /** True when dropping [draggedIds] into [parentId] is structurally valid. */
    public fun isValidDrop(
        nodes: List<MtHitNode>,
        draggedIds: Set<MtId>,
        parentId: MtId,
    ): Boolean {
        if (parentId in draggedIds) return false
        return draggedIds.none { dragged ->
            MtPicker.isAncestor(nodes, dragged, parentId)
        }
    }
}

/**
 * Per-breakpoint property overrides (idea 41 companion): a node can carry
 * different width, visibility or arrangement per breakpoint, and preview
 * resolves the effective value for its configuration.
 */
public data class MtBreakpointOverride(
    val breakpoint: MtBreakpoint,
    val props: Map<String, String> = emptyMap(),
    val hidden: Boolean = false,
)

/** Override set for one node, keyed by breakpoint. */
public data class MtNodeOverrides(
    val nodeId: MtId,
    val overrides: List<MtBreakpointOverride> = emptyList(),
) {
    /**
     * Effective override for [breakpoint]: exact match wins, otherwise
     * the nearest smaller breakpoint override applies, mirroring how
     * responsive systems cascade upward.
     */
    public fun effectiveFor(breakpoint: MtBreakpoint): MtBreakpointOverride? {
        val exact = overrides.firstOrNull { it.breakpoint == breakpoint }
        if (exact != null) return exact
        return overrides
            .filter { it.breakpoint.ordinal < breakpoint.ordinal }
            .maxByOrNull { it.breakpoint.ordinal }
    }

    public fun isHiddenAt(breakpoint: MtBreakpoint): Boolean = effectiveFor(breakpoint)?.hidden == true

    public fun propAt(
        breakpoint: MtBreakpoint,
        name: String,
    ): String? = effectiveFor(breakpoint)?.props?.get(name)

    public fun withOverride(override: MtBreakpointOverride): MtNodeOverrides =
        copy(
            overrides =
                overrides.filter { it.breakpoint != override.breakpoint } +
                    override,
        )

    public fun withoutBreakpoint(breakpoint: MtBreakpoint): MtNodeOverrides =
        copy(
            overrides = overrides.filter { it.breakpoint != breakpoint },
        )

    val hasOverrides: Boolean get() = overrides.isNotEmpty()

    /** Breakpoints where this node differs from its base definition. */
    public fun overriddenBreakpoints(): List<MtBreakpoint> = overrides.map { it.breakpoint }.sortedBy { it.ordinal }
}

/** Registry of overrides across a document. */
public data class MtOverrideRegistry(
    val byNode: Map<MtId, MtNodeOverrides> = emptyMap(),
) {
    public fun forNode(nodeId: MtId): MtNodeOverrides = byNode[nodeId] ?: MtNodeOverrides(nodeId)

    public fun withNode(overrides: MtNodeOverrides): MtOverrideRegistry =
        if (overrides.hasOverrides) {
            copy(byNode = byNode + (overrides.nodeId to overrides))
        } else {
            copy(byNode = byNode - overrides.nodeId)
        }

    /** Node ids hidden at [breakpoint], for preview filtering. */
    public fun hiddenAt(breakpoint: MtBreakpoint): Set<MtId> =
        byNode.values
            .filter { it.isHiddenAt(breakpoint) }
            .map { it.nodeId }
            .toSet()

    val overriddenNodeCount: Int get() = byNode.size
}

/**
 * Named multi-config preview presets (idea 41): one tap sets up the
 * matrix for common review passes instead of picking axes by hand.
 */
public object MtPreviewPresets {
    /** Preset definition: axes to combine. */
    public data class Preset(
        val id: String,
        val label: String,
        val description: String,
    )

    public val all: List<Preset> =
        listOf(
            Preset("targets", "All targets", "One phone preview per enabled target"),
            Preset("devices", "Device sizes", "Primary target across device classes"),
            Preset("themes", "Light and dark", "Primary target in both themes"),
            Preset("accessibility", "Accessibility", "Large text and RTL variants"),
            Preset("responsive", "Responsive", "One config per breakpoint"),
            Preset("locales", "Locales", "Short, long and RTL locales"),
        )

    /** Builds the matrix for a preset given the selector state. */
    public fun build(
        presetId: String,
        targets: MtTargetSelectorState,
        budget: Int = MtPreviewMatrix.DEFAULT_BUDGET,
    ): MtPreviewMatrix =
        when (presetId) {
            "targets" -> {
                MtPreviewMatrix.build(
                    targets = targets.enabledInOrder,
                    devices = listOf(MtDevicePresets.byId("pixel-8")!!),
                    budget = budget,
                )
            }

            "devices" -> {
                MtPreviewMatrix.build(
                    targets = listOf(targets.primary),
                    devices =
                        listOf(
                            MtDevicePresets.byId("small-phone")!!,
                            MtDevicePresets.byId("pixel-8")!!,
                            MtDevicePresets.byId("ipad-air")!!,
                            MtDevicePresets.byId("desktop-1440")!!,
                        ),
                    budget = budget,
                )
            }

            "themes" -> {
                MtPreviewMatrix.build(
                    targets = targets.enabledInOrder,
                    devices = listOf(MtDevicePresets.byId("pixel-8")!!),
                    darkThemes = listOf(false, true),
                    budget = budget,
                )
            }

            "accessibility" -> {
                MtPreviewMatrix.build(
                    targets = listOf(targets.primary),
                    devices = listOf(MtDevicePresets.byId("pixel-8")!!),
                    textScales = listOf(1.0, 1.3, 2.0),
                    rtlOptions = listOf(false, true),
                    budget = budget,
                )
            }

            "responsive" -> {
                MtPreviewMatrix.build(
                    targets = listOf(targets.primary),
                    devices =
                        listOf(
                            MtDevicePresets.byId("compact-phone")!!,
                            MtDevicePresets.byId("ipad-mini")!!,
                            MtDevicePresets.byId("ipad-pro-11")!!,
                            MtDevicePresets.byId("desktop-1440")!!,
                        ),
                    budget = budget,
                )
            }

            "locales" -> {
                MtPreviewMatrix.build(
                    targets = listOf(targets.primary),
                    devices = listOf(MtDevicePresets.byId("pixel-8")!!),
                    locales = listOf("en", "de", "ar"),
                    rtlOptions = listOf(false),
                    budget = budget,
                )
            }

            else -> {
                MtPreviewMatrix.build(
                    targets = listOf(targets.primary),
                    devices = listOf(MtDevicePresets.defaultFor(targets.primary)),
                    budget = budget,
                )
            }
        }
}
