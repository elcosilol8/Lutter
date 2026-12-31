package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Editor-side document validation producing diagnostics before any
 * backend runs (idea 41): structural problems that are target
 * independent, plus per-target capability warnings from the matrices.
 * Codes match the diagnostic catalog.
 */
public object MtDocumentValidation {
    /** Validates structure only, reported against [target] for display. */
    public fun validateStructure(
        document: MtDocument,
        target: MtTarget,
    ): List<MtEditorDiagnostic> {
        val diagnostics = mutableListOf<MtEditorDiagnostic>()

        fun add(
            code: String,
            message: String,
            nodeId: MtId? = null,
        ) {
            diagnostics.add(
                MtEditorDiagnostic(
                    target = target,
                    code = code,
                    severity =
                        MtDiagnosticCatalog.info(code)?.severity
                            ?: MtSeverity.WARNING,
                    message = message,
                    nodeId = nodeId,
                ),
            )
        }
        for (duplicate in MtNaming.duplicateNodeIds(document)) {
            add("MT006", "Duplicate node id " + duplicate.value, duplicate)
        }
        for (route in MtNaming.duplicateRoutes(document)) {
            add("MT024", "Duplicate route " + route)
        }
        val componentNames = document.components.map { it.name }.toSet()
        val tokenNames = document.theme.tokens.keys
        for (screen in document.screens) {
            walk(screen.root, 0) { node, depth ->
                checkNode(node, depth, componentNames, tokenNames, ::add)
            }
        }
        for (component in document.components) {
            walk(component.root, 0) { node, depth ->
                checkNode(node, depth, componentNames, tokenNames, ::add)
            }
        }
        if (document.screens.isEmpty()) {
            add("MT007", "Document has no screens")
        }
        return diagnostics
    }

    private fun walk(
        node: MtNode,
        depth: Int,
        visit: (MtNode, Int) -> Unit,
    ) {
        visit(node, depth)
        for (child in node.children) walk(child, depth + 1, visit)
    }

    private fun checkNode(
        node: MtNode,
        depth: Int,
        componentNames: Set<String>,
        tokenNames: Set<String>,
        add: (String, String, MtId?) -> Unit,
    ) {
        if (depth > 12) {
            add("MT018", node.kind + " is nested " + depth + " levels deep", node.id)
        }
        when (node.kind) {
            "Column", "Row", "Box", "Card", "List", "Grid" -> {
                if (node.children.isEmpty()) {
                    add("MT007", node.kind + " has no children", node.id)
                }
            }

            "Text" -> {
                if (node.textProp("text").isEmpty() &&
                    node.prop("text") !is MtValue.Binding
                ) {
                    add("MT005", "Text node has no text", node.id)
                }
            }

            "Button" -> {
                if (node.textProp("label").isEmpty()) {
                    add("MT005", "Button has no label", node.id)
                }
                if (node.prop("onClick") == null && node.prop("route") == null) {
                    add("MT047", "Button has no action", node.id)
                }
            }

            "Image", "Icon", "Avatar" -> {
                if (node.textProp("contentDescription").isEmpty()) {
                    add(
                        "MT012",
                        node.kind + " has no content description",
                        node.id,
                    )
                }
            }

            "TextField" -> {
                if (node.textProp("label").isEmpty() &&
                    node.textProp("placeholder").isEmpty()
                ) {
                    add("MT028", "TextField has no label or placeholder", node.id)
                }
            }

            "Slider" -> {
                val min = mtNumberProp(node, "min") ?: 0.0
                val max = mtNumberProp(node, "max") ?: 1.0
                if (min >= max) {
                    add("MT030", "Slider range is inverted", node.id)
                }
            }

            "Grid" -> {
                val columns = mtNumberProp(node, "columns") ?: 2.0
                if (columns < 1.0) {
                    add("MT031", "Grid needs at least one column", node.id)
                }
            }

            "ComponentInstance" -> {
                val name = node.textProp("component")
                if (name.isNotEmpty() && name !in componentNames) {
                    add("MT014", "Unknown component " + name, node.id)
                }
            }

            "Conditional" -> {
                if (node.prop("condition") == null) {
                    add("MT044", "Conditional has no condition", node.id)
                }
            }

            "Repeat" -> {
                if (node.prop("items") == null) {
                    add("MT045", "Repeat has no collection binding", node.id)
                }
            }

            "Dialog" -> {
                val hasDismiss =
                    node.children.any {
                        it.kind == "Button"
                    }
                if (!hasDismiss) {
                    add("MT027", "Dialog has no dismiss action", node.id)
                }
            }
        }
        for (prop in node.props) {
            val value = prop.value
            if (value is MtValue.TokenRef && value.name !in tokenNames) {
                add("MT015", "Unknown token " + value.name, node.id)
            }
            if (value is MtValue.Color &&
                prop.name in setOf("color", "background")
            ) {
                add(
                    "MT016",
                    "Hardcoded " + prop.name + " color; use a theme token",
                    node.id,
                )
            }
        }
        if (!mtBoolProp(node, "visible", default = true) &&
            node.children.isEmpty()
        ) {
            add("MT059", node.kind + " is hidden", node.id)
        }
    }

    /**
     * Per-target capability diagnostics: unsupported kinds are errors,
     * emulated and partial kinds are warnings, matching loss severity.
     */
    public fun validateForTarget(
        document: MtDocument,
        target: MtTarget,
    ): List<MtEditorDiagnostic> {
        val diagnostics = mutableListOf<MtEditorDiagnostic>()
        for (node in mtAllNodes(document)) {
            val capability = MtCapabilityMatrix.capability(target, node.kind)
            when (capability.support) {
                MtSupport.FULL -> {
                    Unit
                }

                MtSupport.UNSUPPORTED -> {
                    diagnostics.add(
                        MtEditorDiagnostic(
                            target,
                            "MT001",
                            MtSeverity.ERROR,
                            capability.summary(),
                            node.id,
                        ),
                    )
                }

                MtSupport.PARTIAL -> {
                    diagnostics.add(
                        MtEditorDiagnostic(
                            target,
                            "MT004",
                            MtSeverity.WARNING,
                            capability.summary(),
                            node.id,
                        ),
                    )
                }

                MtSupport.EMULATED -> {
                    diagnostics.add(
                        MtEditorDiagnostic(
                            target,
                            "MT002",
                            MtSeverity.INFO,
                            capability.summary(),
                            node.id,
                        ),
                    )
                }
            }
        }
        return diagnostics
    }

    /** Full validation for every enabled target, ready for the board. */
    public fun validateAll(
        document: MtDocument,
        targets: List<MtTarget>,
    ): Map<MtTarget, List<MtEditorDiagnostic>> =
        targets.associateWith { target ->
            validateStructure(document, target) +
                validateForTarget(document, target)
        }

    /** Loads validation results into a diagnostic board. */
    public fun intoBoard(
        document: MtDocument,
        targets: List<MtTarget>,
        board: MtDiagnosticBoard = MtDiagnosticBoard(),
    ): MtDiagnosticBoard {
        var result = board
        for ((target, diagnostics) in validateAll(document, targets)) {
            result =
                result.copy(
                    byTarget = result.byTarget + (target to diagnostics),
                )
        }
        return result
    }
}

/**
 * Canvas overlay geometry: selection outlines, labels and snap indicator
 * extents computed in screen space so line widths stay constant at any
 * zoom. The renderer only strokes what this returns.
 */
public object MtCanvasOverlay {
    /** One outline to stroke: rect in screen space plus style flags. */
    public data class Outline(
        val rect: MtRect,
        val primary: Boolean,
        val dashed: Boolean = false,
        val label: String = "",
    )

    /** Outlines for the selection, primary first. */
    public fun selectionOutlines(
        nodes: List<MtHitNode>,
        selection: MtSelectionState,
        viewport: MtViewport,
    ): List<Outline> {
        val byId = nodes.associateBy { it.id }
        return selection.selected
            .mapNotNull { id ->
                val node = byId[id] ?: return@mapNotNull null
                Outline(
                    rect = viewport.canvasToScreen(node.bounds),
                    primary = id == selection.primary,
                    label = node.kind + " " + mtFormatSize(node.bounds.size),
                )
            }.sortedByDescending { it.primary }
    }

    /** Combined bounds outline for a multi-selection. */
    public fun groupOutline(
        nodes: List<MtHitNode>,
        selection: MtSelectionState,
        viewport: MtViewport,
    ): Outline? {
        if (!selection.isMultiple) return null
        val bounds = selection.bounds(nodes) ?: return null
        return Outline(
            rect = viewport.canvasToScreen(bounds),
            primary = true,
            dashed = true,
            label = selection.count.toString() + " selected",
        )
    }

    /** Hover outline when it differs from the selection. */
    public fun hoverOutline(
        nodes: List<MtHitNode>,
        hover: MtHoverState,
        selection: MtSelectionState,
        viewport: MtViewport,
    ): Outline? {
        if (!hover.shouldOutline(selection)) return null
        val node = nodes.firstOrNull { it.id == hover.hoveredId } ?: return null
        return Outline(
            rect = viewport.canvasToScreen(node.bounds),
            primary = false,
            label = node.kind,
        )
    }

    /**
     * Snap indicator segments in screen space, extended past the moving
     * rect so alignment reads clearly.
     */
    public fun snapIndicators(
        snaps: List<MtAppliedSnap>,
        moving: MtRect,
        viewport: MtViewport,
        extensionScreen: Double = 24.0,
    ): List<Pair<MtPoint, MtPoint>> {
        val extension = extensionScreen / viewport.scale
        return snaps.map { snap ->
            val line = snap.line
            if (line.axis == MtAxis.VERTICAL) {
                val top =
                    minOf(
                        moving.top,
                        if (line.extentStart.isFinite()) line.extentStart else moving.top,
                    ) - extension
                val bottom =
                    maxOf(
                        moving.bottom,
                        if (line.extentEnd.isFinite()) line.extentEnd else moving.bottom,
                    ) + extension
                viewport.canvasToScreen(MtPoint(line.position, top)) to
                    viewport.canvasToScreen(MtPoint(line.position, bottom))
            } else {
                val left =
                    minOf(
                        moving.left,
                        if (line.extentStart.isFinite()) line.extentStart else moving.left,
                    ) - extension
                val right =
                    maxOf(
                        moving.right,
                        if (line.extentEnd.isFinite()) line.extentEnd else moving.right,
                    ) + extension
                viewport.canvasToScreen(MtPoint(left, line.position)) to
                    viewport.canvasToScreen(MtPoint(right, line.position))
            }
        }
    }

    /** Label anchor above an outline, clamped inside the view. */
    public fun labelAnchor(
        outline: Outline,
        viewSize: MtSize,
    ): MtPoint {
        val x = outline.rect.left.coerceIn(0.0, maxOf(0.0, viewSize.width - 80.0))
        val y = (outline.rect.top - 20.0).coerceAtLeast(0.0)
        return MtPoint(x, y)
    }
}

/**
 * Keyboard handling state for the canvas: escape stack (cancel drag,
 * clear marquee, select parent, clear selection), arrow nudging with
 * modifiers, and delete. Pure transitions returning an intent.
 */
public enum class MtKeyIntent {
    NONE,
    CANCEL_DRAG,
    CLEAR_MARQUEE,
    SELECT_PARENT,
    CLEAR_SELECTION,
    DELETE_SELECTION,
    DUPLICATE_SELECTION,
    SELECT_ALL,
    UNDO,
    REDO,
    NUDGE,
    RESIZE,
    ZOOM_IN,
    ZOOM_OUT,
    ZOOM_FIT,
}

public data class MtKeyEvent(
    val key: String,
    val ctrl: Boolean = false,
    val shift: Boolean = false,
    val alt: Boolean = false,
)

public object MtKeyboard {
    /**
     * Resolves a key event to an intent given editor context. Escape
     * unwinds one layer at a time instead of clearing everything.
     */
    public fun intent(
        event: MtKeyEvent,
        dragging: Boolean,
        marqueeActive: Boolean,
        hasSelection: Boolean,
        editingText: Boolean,
    ): MtKeyIntent {
        if (editingText && !event.ctrl) {
            return if (event.key == "Escape") {
                MtKeyIntent.CLEAR_SELECTION
            } else {
                MtKeyIntent.NONE
            }
        }
        return when (event.key) {
            "Escape" -> {
                when {
                    dragging -> MtKeyIntent.CANCEL_DRAG
                    marqueeActive -> MtKeyIntent.CLEAR_MARQUEE
                    hasSelection -> MtKeyIntent.SELECT_PARENT
                    else -> MtKeyIntent.CLEAR_SELECTION
                }
            }

            "Delete", "Backspace" -> {
                if (hasSelection) MtKeyIntent.DELETE_SELECTION else MtKeyIntent.NONE
            }

            "ArrowUp", "ArrowDown", "ArrowLeft", "ArrowRight" -> {
                if (!hasSelection) {
                    MtKeyIntent.NONE
                } else if (event.alt) {
                    MtKeyIntent.RESIZE
                } else {
                    MtKeyIntent.NUDGE
                }
            }

            "a", "A" -> {
                if (event.ctrl) MtKeyIntent.SELECT_ALL else MtKeyIntent.NONE
            }

            "d", "D" -> {
                if (event.ctrl && hasSelection) {
                    MtKeyIntent.DUPLICATE_SELECTION
                } else {
                    MtKeyIntent.NONE
                }
            }

            "z", "Z" -> {
                when {
                    event.ctrl && event.shift -> MtKeyIntent.REDO
                    event.ctrl -> MtKeyIntent.UNDO
                    else -> MtKeyIntent.NONE
                }
            }

            "y", "Y" -> {
                if (event.ctrl) MtKeyIntent.REDO else MtKeyIntent.NONE
            }

            "+", "=" -> {
                MtKeyIntent.ZOOM_IN
            }

            "-" -> {
                MtKeyIntent.ZOOM_OUT
            }

            "0" -> {
                if (event.ctrl) MtKeyIntent.ZOOM_FIT else MtKeyIntent.NONE
            }

            else -> {
                MtKeyIntent.NONE
            }
        }
    }

    /** Nudge direction and step for an arrow key event. */
    public fun nudgeFor(event: MtKeyEvent): Pair<MtDirection, Double>? {
        val direction =
            when (event.key) {
                "ArrowUp" -> MtDirection.NORTH
                "ArrowDown" -> MtDirection.SOUTH
                "ArrowLeft" -> MtDirection.WEST
                "ArrowRight" -> MtDirection.EAST
                else -> return null
            }
        val step =
            when {
                event.shift -> 10.0
                event.ctrl -> 0.5
                else -> 1.0
            }
        return direction to step
    }
}
