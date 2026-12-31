package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtTarget

/** Active canvas tool. */
public enum class MtTool { SELECT, HAND, FRAME, TEXT, SHAPE, GUIDE }

/**
 * Whole editor logic state for the multi-target surface (idea 41 plus the
 * pure logic of pending ideas 7 to 12).
 *
 * This is deliberately UI-free: the Compose layer renders from it and
 * forwards events as transitions. Target switching preserves selection,
 * viewport, guides and grid; only preview, diagnostics and losses are
 * per-target. Surfaces owned by ideas 15, 16, 4 and 5 are not touched:
 * this state only feeds them data.
 */
public data class MtEditorState(
    val targets: MtTargetSelectorState = MtTargetSelectorState.DEFAULT,
    val previews: MtPreviewSession = MtPreviewSession(),
    val diagnostics: MtDiagnosticBoard = MtDiagnosticBoard(),
    val losses: MtLossBoard = MtLossBoard(),
    val selection: MtSelectionState = MtSelectionState.EMPTY,
    val hover: MtHoverState = MtHoverState(),
    val viewport: MtViewport = MtViewport.IDENTITY,
    val grid: MtGridConfig = MtGridConfig.DEFAULT,
    val guides: MtGuideSet = MtGuideSet(),
    val tool: MtTool = MtTool.SELECT,
    val documentRevision: Long = 0L,
    val snapEnabled: Boolean = true,
) {
    val primaryTarget: MtTarget get() = targets.primary
    val enabledTargets: List<MtTarget> get() = targets.enabledInOrder

    /** Switches primary target, keeping selection and viewport intact. */
    public fun selectTarget(target: MtTarget): MtEditorState =
        copy(
            targets = targets.selectPrimary(target),
            previews = ensurePreviewFor(target),
        )

    public fun enableTarget(target: MtTarget): MtEditorState =
        copy(
            targets = targets.enable(target),
            previews = ensurePreviewFor(target),
        )

    public fun disableTarget(target: MtTarget): MtEditorState {
        val nextTargets = targets.disable(target)
        return copy(
            targets = nextTargets,
            previews =
                previews.copy(
                    configs = previews.configs.filter { it.target != target },
                ),
            diagnostics = diagnostics.withoutTarget(target),
        )
    }

    public fun setCompareMode(on: Boolean): MtEditorState {
        val nextTargets = targets.setCompareMode(on)
        var nextPreviews = previews
        for (target in nextTargets.enabledInOrder) {
            if (nextPreviews.configs.none { it.target == target }) {
                nextPreviews = nextPreviews.open(MtPreviewConfig.defaultFor(target))
            }
        }
        return copy(targets = nextTargets, previews = nextPreviews)
    }

    private fun ensurePreviewFor(target: MtTarget): MtPreviewSession =
        if (previews.configs.any { it.target == target }) {
            previews
        } else {
            previews.open(MtPreviewConfig.defaultFor(target))
        }

    /**
     * Records a document edit: previews go stale, predicted losses and the
     * selection are refreshed against the new tree.
     */
    public fun documentEdited(document: MtDocument): MtEditorState {
        val existingIds = mtAllNodes(document).map { it.id }.toSet()
        return copy(
            documentRevision = documentRevision + 1,
            previews = previews.documentEdited(),
            losses = losses.refreshPredictions(document, enabledTargets),
            selection = selection.retainExisting(existingIds),
            diagnostics = diagnostics.withSelectedNode(selection.primary),
        )
    }

    /** Records a backend generation result for one target. */
    public fun generationFinished(result: MtGenerationResult): MtEditorState =
        copy(
            diagnostics = diagnostics.withTargetResult(result.target, result.diagnostics),
            losses = losses.withBackendResult(result),
            previews = previews.markTargetRendered(result.target),
        )

    public fun withSelection(next: MtSelectionState): MtEditorState =
        copy(
            selection = next,
            diagnostics = diagnostics.withSelectedNode(next.primary),
        )

    public fun withViewport(next: MtViewport): MtEditorState = copy(viewport = next)

    public fun withTool(next: MtTool): MtEditorState = copy(tool = next)

    public fun withGrid(next: MtGridConfig): MtEditorState = copy(grid = next)

    public fun toggleSnap(): MtEditorState =
        copy(
            snapEnabled = !snapEnabled,
            grid = grid.copy(snapEnabled = !snapEnabled),
        )

    /** Action context derived from the current selection and targets. */
    public fun actionContext(
        primaryKind: String = "",
        primaryHasText: Boolean = false,
        hasClipboard: Boolean = false,
    ): MtActionContext =
        MtActionContext(
            selectionCount = selection.count,
            primaryKind = primaryKind,
            primaryHasText = primaryHasText,
            enabledTargets = enabledTargets,
            hasClipboard = hasClipboard,
            hasGuides = guides.guides.isNotEmpty(),
            gridVisible = grid.style != MtGridStyle.NONE,
            rulersVisible = grid.showRulers,
            compareMode = targets.compareMode,
        )

    /** Export gate across enabled targets. */
    public fun exportBlockers(): List<String> {
        val blockers = mutableListOf<String>()
        for (target in diagnostics.blockingTargets()) {
            if (target in enabledTargets) {
                blockers.add(
                    MtTargetCatalog.label(target) + " has " +
                        diagnostics.errorsFor(target).toString() + " errors",
                )
            }
        }
        for (target in enabledTargets) {
            if (losses.blocksExport(target)) {
                blockers.add(
                    MtTargetCatalog.label(target) +
                        " has unacknowledged unsupported nodes",
                )
            }
        }
        return blockers
    }

    val canExport: Boolean get() = exportBlockers().isEmpty()

    /** Status bar line combining target, diagnostics and losses. */
    public fun statusLine(): String {
        val parts = mutableListOf<String>()
        parts.add(MtTargetCatalog.shortLabel(primaryTarget))
        if (targets.isMultiTarget) {
            parts.add(targets.enabledCount.toString() + " targets")
        }
        parts.add(diagnostics.statusLine())
        val unack = losses.unacknowledgedFor(primaryTarget)
        if (unack > 0) parts.add(unack.toString() + " losses")
        parts.add(mtFormatZoom(viewport.scale))
        return parts.joinToString(" · ")
    }

    /** Encodes persistable parts: targets, viewport, grid and snap. */
    public fun encode(): String =
        listOf(
            "targets=" + targets.encode(),
            "viewport=" + viewport.encode(),
            "grid=" + grid.spacing.toString() + "," + grid.style.name,
            "snap=" + if (snapEnabled) "1" else "0",
            "tool=" + tool.name,
        ).joinToString("\n")

    public companion object {
        /** Fresh state for a document, with previews per enabled target. */
        public fun forDocument(
            document: MtDocument,
            targets: MtTargetSelectorState = MtTargetSelectorState.DEFAULT,
        ): MtEditorState {
            val state =
                MtEditorState(
                    targets = targets,
                    previews = MtPreviewSession.forTargets(targets.enabledInOrder),
                )
            return state.copy(
                losses =
                    state.losses.refreshPredictions(
                        document,
                        targets.enabledInOrder,
                    ),
            )
        }

        /** Decodes [encode] output; unknown lines are ignored. */
        public fun decode(text: String): MtEditorState {
            var state = MtEditorState()
            for (line in text.lines()) {
                val eq = line.indexOf('=')
                if (eq <= 0) continue
                val key = line.substring(0, eq)
                val value = line.substring(eq + 1)
                state =
                    when (key) {
                        "targets" -> {
                            state.copy(
                                targets = MtTargetSelectorState.decode(value),
                            )
                        }

                        "viewport" -> {
                            state.copy(viewport = MtViewport.decode(value))
                        }

                        "snap" -> {
                            state.copy(snapEnabled = value == "1")
                        }

                        "tool" -> {
                            state.copy(
                                tool =
                                    MtTool.entries.firstOrNull { it.name == value }
                                        ?: MtTool.SELECT,
                            )
                        }

                        "grid" -> {
                            val parts = value.split(",")
                            val spacing = parts.getOrNull(0)?.toDoubleOrNull() ?: 8.0
                            val style =
                                parts.getOrNull(1)?.let { name ->
                                    MtGridStyle.entries.firstOrNull { it.name == name }
                                } ?: MtGridStyle.DOTS
                            state.copy(
                                grid = state.grid.copy(spacing = spacing, style = style),
                            )
                        }

                        else -> {
                            state
                        }
                    }
            }
            return state
        }
    }
}

/** Screen-space drag session for moving the selection with snapping. */
public data class MtMoveSession(
    val startBounds: MtRect,
    val startPointer: MtPoint,
    val currentBounds: MtRect = startBounds,
    val activeSnaps: List<MtAppliedSnap> = emptyList(),
    val axisLocked: MtAxis? = null,
) {
    /**
     * Updates from the pointer position. Holding shift locks movement to
     * the dominant axis; snapping applies to the combined bounds.
     */
    public fun update(
        pointerCanvas: MtPoint,
        lockAxis: Boolean = false,
        snapLines: List<MtSnapLine> = emptyList(),
        grid: MtGridConfig? = null,
        snapThresholdCanvas: Double = 0.0,
    ): MtMoveSession {
        var delta = pointerCanvas - startPointer
        val locked =
            if (lockAxis) {
                if (kotlin.math.abs(delta.x) >= kotlin.math.abs(delta.y)) {
                    MtAxis.HORIZONTAL
                } else {
                    MtAxis.VERTICAL
                }
            } else {
                null
            }
        if (locked == MtAxis.HORIZONTAL) delta = MtPoint(delta.x, 0.0)
        if (locked == MtAxis.VERTICAL) delta = MtPoint(0.0, delta.y)
        val moved = startBounds.translate(delta)
        val snapped =
            if (snapThresholdCanvas > 0.0) {
                MtSnapEngine.snapRect(moved, snapLines, grid, snapThresholdCanvas)
            } else {
                MtSnapResult(moved, emptyList())
            }
        return copy(
            currentBounds = snapped.rect,
            activeSnaps = snapped.snaps,
            axisLocked = locked,
        )
    }

    val delta: MtPoint
        get() =
            MtPoint(
                currentBounds.left - startBounds.left,
                currentBounds.top - startBounds.top,
            )

    val hasMoved: Boolean get() = currentBounds != startBounds
}

/** Marquee drag session producing a live selection rect. */
public data class MtMarqueeSession(
    val start: MtPoint,
    val current: MtPoint = start,
    val additive: Boolean = false,
) {
    val rect: MtRect get() = MtRect.fromCorners(start, current)
    val isClick: Boolean get() = rect.width < 3.0 && rect.height < 3.0

    /** Dragging right-to-left means fully-contained selection. */
    val fullyContained: Boolean get() = current.x < start.x

    public fun update(point: MtPoint): MtMarqueeSession = copy(current = point)

    /** Node ids selected by the current marquee. */
    public fun selectedIds(nodes: List<MtHitNode>): List<MtId> =
        MtPicker.marquee(nodes, rect, fullyContained).map { it.id }
}
