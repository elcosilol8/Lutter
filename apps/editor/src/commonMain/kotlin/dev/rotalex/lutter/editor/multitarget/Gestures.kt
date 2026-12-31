package dev.rotalex.lutter.editor.multitarget

import kotlin.math.abs

/** Pointer event kinds the gesture classifier consumes. */
public enum class MtPointerEventKind { DOWN, MOVE, UP, CANCEL }

/** One raw pointer event in screen coordinates with a millisecond time. */
public data class MtPointerEvent(
    val pointerId: Int,
    val kind: MtPointerEventKind,
    val position: MtPoint,
    val timeMs: Long,
)

/** Classified gesture outcomes the canvas acts on. */
public enum class MtGestureKind {
    TAP,
    DOUBLE_TAP,
    LONG_PRESS,
    DRAG,
    PINCH,
    PAN,
    MARQUEE,
    NONE,
}

/**
 * Gesture classifier (pending idea 8 companion): turns raw pointer events
 * into tap, double-tap, long-press, drag, pan, marquee and pinch intents
 * with deterministic thresholds, so canvas behaviour is testable without a
 * UI toolkit.
 */
public data class MtGestureClassifier(
    val tapSlop: Double = 6.0,
    val longPressMs: Long = 450L,
    val doubleTapMs: Long = 320L,
    val doubleTapSlop: Double = 24.0,
    val activePointers: Map<Int, MtPoint> = emptyMap(),
    val downPosition: MtPoint? = null,
    val downTimeMs: Long = 0L,
    val maxMovement: Double = 0.0,
    val lastTapPosition: MtPoint? = null,
    val lastTapTimeMs: Long = 0L,
    val longPressFired: Boolean = false,
    val pinchStarted: Boolean = false,
) {
    val isTracking: Boolean get() = activePointers.isNotEmpty()
    val pointerCount: Int get() = activePointers.size

    /**
     * Feeds one event, returning the next classifier and the gesture that
     * completed or started with this event, if any.
     */
    public fun onEvent(event: MtPointerEvent): Pair<MtGestureClassifier, MtGestureKind> =
        when (event.kind) {
            MtPointerEventKind.DOWN -> {
                onDown(event)
            }

            MtPointerEventKind.MOVE -> {
                onMove(event)
            }

            MtPointerEventKind.UP -> {
                onUp(event)
            }

            MtPointerEventKind.CANCEL -> {
                copy(
                    activePointers = emptyMap(),
                    downPosition = null,
                    pinchStarted = false,
                ) to MtGestureKind.NONE
            }
        }

    private fun onDown(event: MtPointerEvent): Pair<MtGestureClassifier, MtGestureKind> {
        val pointers = activePointers + (event.pointerId to event.position)
        return if (pointers.size >= 2) {
            copy(
                activePointers = pointers,
                pinchStarted = true,
                longPressFired = false,
            ) to MtGestureKind.PINCH
        } else {
            copy(
                activePointers = pointers,
                downPosition = event.position,
                downTimeMs = event.timeMs,
                maxMovement = 0.0,
                longPressFired = false,
                pinchStarted = false,
            ) to MtGestureKind.NONE
        }
    }

    private fun onMove(event: MtPointerEvent): Pair<MtGestureClassifier, MtGestureKind> {
        if (event.pointerId !in activePointers) return this to MtGestureKind.NONE
        val pointers = activePointers + (event.pointerId to event.position)
        val down = downPosition ?: event.position
        val movement = maxOf(maxMovement, down.distanceTo(event.position))
        val next = copy(activePointers = pointers, maxMovement = movement)
        val kind =
            when {
                pinchStarted -> MtGestureKind.PINCH
                movement > tapSlop && maxMovement <= tapSlop -> MtGestureKind.DRAG
                movement > tapSlop -> MtGestureKind.DRAG
                else -> MtGestureKind.NONE
            }
        return next to kind
    }

    private fun onUp(event: MtPointerEvent): Pair<MtGestureClassifier, MtGestureKind> {
        val pointers = activePointers - event.pointerId
        if (pinchStarted) {
            return copy(
                activePointers = pointers,
                pinchStarted = pointers.size >= 2,
                downPosition = if (pointers.isEmpty()) null else downPosition,
            ) to MtGestureKind.NONE
        }
        val down = downPosition
        val duration = event.timeMs - downTimeMs
        val isTap = down != null && maxMovement <= tapSlop && !longPressFired
        if (!isTap) {
            return copy(activePointers = pointers, downPosition = null) to
                if (maxMovement > tapSlop) MtGestureKind.DRAG else MtGestureKind.NONE
        }
        val lastTap = lastTapPosition
        val isDouble =
            lastTap != null &&
                event.timeMs - lastTapTimeMs <= doubleTapMs &&
                lastTap.distanceTo(event.position) <= doubleTapSlop
        return if (isDouble) {
            copy(
                activePointers = pointers,
                downPosition = null,
                lastTapPosition = null,
                lastTapTimeMs = 0L,
            ) to MtGestureKind.DOUBLE_TAP
        } else {
            copy(
                activePointers = pointers,
                downPosition = null,
                lastTapPosition = event.position,
                lastTapTimeMs = event.timeMs,
            ) to MtGestureKind.TAP
        }
    }

    /**
     * Timer check for long press: call periodically while a pointer is
     * down; fires once when the threshold passes without movement.
     */
    public fun checkLongPress(nowMs: Long): Pair<MtGestureClassifier, MtGestureKind> {
        val down = downPosition ?: return this to MtGestureKind.NONE
        val held = nowMs - downTimeMs
        return if (!longPressFired &&
            !pinchStarted &&
            maxMovement <= tapSlop &&
            held >= longPressMs
        ) {
            copy(longPressFired = true) to MtGestureKind.LONG_PRESS
        } else {
            this to MtGestureKind.NONE
        }
    }

    /** True while a drag is in progress past the tap slop. */
    val isDragging: Boolean get() = isTracking && maxMovement > tapSlop && !pinchStarted

    /** Duration of the current press at [nowMs]. */
    public fun pressDurationMs(nowMs: Long): Long = if (downPosition == null) 0L else nowMs - downTimeMs
}

/**
 * Guide layout presets (pending idea 9): margin guides, column grids and
 * baseline grids generated for a canvas size, as ordinary guides the user
 * can then move or lock.
 */
public object MtGuidePresets {
    /** Margin guides inset by [margin] on every side. */
    public fun margins(
        canvas: MtRect,
        margin: Double,
    ): List<MtGuide> =
        listOf(
            MtGuide("margin-left", MtAxis.VERTICAL, canvas.left + margin),
            MtGuide("margin-right", MtAxis.VERTICAL, canvas.right - margin),
            MtGuide("margin-top", MtAxis.HORIZONTAL, canvas.top + margin),
            MtGuide("margin-bottom", MtAxis.HORIZONTAL, canvas.bottom - margin),
        )

    /** Center guides through the canvas middle. */
    public fun centers(canvas: MtRect): List<MtGuide> =
        listOf(
            MtGuide("center-x", MtAxis.VERTICAL, canvas.centerX),
            MtGuide("center-y", MtAxis.HORIZONTAL, canvas.centerY),
        )

    /**
     * Column grid guides: [columns] columns inside [margin] with [gutter]
     * between them. Returns both edges of every column.
     */
    public fun columns(
        canvas: MtRect,
        columns: Int,
        margin: Double,
        gutter: Double,
    ): List<MtGuide> {
        require(columns >= 1) { "columns must be positive" }
        val innerWidth = canvas.width - margin * 2
        val columnWidth = (innerWidth - gutter * (columns - 1)) / columns
        val guides = mutableListOf<MtGuide>()
        for (i in 0 until columns) {
            val left = canvas.left + margin + i * (columnWidth + gutter)
            guides.add(MtGuide("col-" + i + "-left", MtAxis.VERTICAL, left))
            guides.add(
                MtGuide("col-" + i + "-right", MtAxis.VERTICAL, left + columnWidth),
            )
        }
        return guides
    }

    /** Column width for the same parameters as [columns]. */
    public fun columnWidth(
        canvas: MtRect,
        columns: Int,
        margin: Double,
        gutter: Double,
    ): Double {
        require(columns >= 1) { "columns must be positive" }
        return (canvas.width - margin * 2 - gutter * (columns - 1)) / columns
    }

    /** Baseline grid guides every [baseline] units from the canvas top. */
    public fun baselines(
        canvas: MtRect,
        baseline: Double,
    ): List<MtGuide> {
        require(baseline > 0.0) { "baseline must be positive" }
        val guides = mutableListOf<MtGuide>()
        var y = canvas.top + baseline
        var index = 0
        while (y < canvas.bottom && index < 200) {
            guides.add(MtGuide("baseline-" + index, MtAxis.HORIZONTAL, y))
            y += baseline
            index++
        }
        return guides
    }

    /** Safe-area guides from preview insets. */
    public fun safeAreas(
        canvas: MtRect,
        insets: MtInsets,
    ): List<MtGuide> {
        val guides = mutableListOf<MtGuide>()
        if (insets.left > 0) {
            guides.add(MtGuide("safe-left", MtAxis.VERTICAL, canvas.left + insets.left))
        }
        if (insets.right > 0) {
            guides.add(MtGuide("safe-right", MtAxis.VERTICAL, canvas.right - insets.right))
        }
        if (insets.top > 0) {
            guides.add(MtGuide("safe-top", MtAxis.HORIZONTAL, canvas.top + insets.top))
        }
        if (insets.bottom > 0) {
            guides.add(
                MtGuide("safe-bottom", MtAxis.HORIZONTAL, canvas.bottom - insets.bottom),
            )
        }
        return guides
    }
}

/**
 * Corner-radius and padding handle logic (pending idea 10 companion):
 * dragging the radius handle inside a corner adjusts corner radius, and
 * padding handles on each edge adjust container padding.
 */
public object MtRadiusHandle {
    /** Radius handle anchor inside the top-left corner of [rect]. */
    public fun anchor(
        rect: MtRect,
        radius: Double,
    ): MtPoint {
        val clamped = clampRadius(radius, rect)
        return MtPoint(rect.left + clamped, rect.top + clamped)
    }

    /** Radius from a drag position relative to the rect corner. */
    public fun radiusFromDrag(
        rect: MtRect,
        pointer: MtPoint,
    ): Double {
        val dx = pointer.x - rect.left
        val dy = pointer.y - rect.top
        return clampRadius(minOf(dx, dy), rect)
    }

    /** Radius never exceeds half the shortest side. */
    public fun clampRadius(
        radius: Double,
        rect: MtRect,
    ): Double = radius.coerceIn(0.0, rect.size.shortestSide / 2.0)

    /** Snaps radius to common values when close. */
    public fun snapRadius(
        radius: Double,
        tolerance: Double = 2.0,
    ): Double {
        val common = listOf(0.0, 4.0, 8.0, 12.0, 16.0, 20.0, 24.0, 28.0, 32.0)
        val nearest = common.minByOrNull { abs(it - radius) } ?: radius
        return if (abs(nearest - radius) <= tolerance) nearest else radius
    }
}

/** Padding edge being dragged. */
public enum class MtPaddingEdge { LEFT, TOP, RIGHT, BOTTOM, ALL }

/** Padding handle drag logic. */
public object MtPaddingHandles {
    /** Anchor of a padding handle inside [rect] given current [padding]. */
    public fun anchor(
        rect: MtRect,
        padding: MtInsets,
        edge: MtPaddingEdge,
    ): MtPoint =
        when (edge) {
            MtPaddingEdge.LEFT -> MtPoint(rect.left + padding.left, rect.centerY)
            MtPaddingEdge.RIGHT -> MtPoint(rect.right - padding.right, rect.centerY)
            MtPaddingEdge.TOP -> MtPoint(rect.centerX, rect.top + padding.top)
            MtPaddingEdge.BOTTOM -> MtPoint(rect.centerX, rect.bottom - padding.bottom)
            MtPaddingEdge.ALL -> rect.center
        }

    /**
     * New padding after dragging [edge] by [deltaCanvas]. With [symmetric]
     * the opposite edge mirrors; with ALL every edge takes the same value.
     * Padding clamps at zero and at half the rect extent per axis.
     */
    public fun drag(
        rect: MtRect,
        padding: MtInsets,
        edge: MtPaddingEdge,
        deltaCanvas: MtPoint,
        symmetric: Boolean = false,
    ): MtInsets {
        val maxHorizontal = rect.width / 2.0
        val maxVertical = rect.height / 2.0
        var result =
            when (edge) {
                MtPaddingEdge.LEFT -> {
                    padding.copy(
                        left = (padding.left + deltaCanvas.x).coerceIn(0.0, maxHorizontal),
                    )
                }

                MtPaddingEdge.RIGHT -> {
                    padding.copy(
                        right = (padding.right - deltaCanvas.x).coerceIn(0.0, maxHorizontal),
                    )
                }

                MtPaddingEdge.TOP -> {
                    padding.copy(
                        top = (padding.top + deltaCanvas.y).coerceIn(0.0, maxVertical),
                    )
                }

                MtPaddingEdge.BOTTOM -> {
                    padding.copy(
                        bottom = (padding.bottom - deltaCanvas.y).coerceIn(0.0, maxVertical),
                    )
                }

                MtPaddingEdge.ALL -> {
                    val value =
                        (padding.left + deltaCanvas.x)
                            .coerceIn(0.0, minOf(maxHorizontal, maxVertical))
                    MtInsets.all(value)
                }
            }
        if (symmetric) {
            result =
                when (edge) {
                    MtPaddingEdge.LEFT -> result.copy(right = result.left)
                    MtPaddingEdge.RIGHT -> result.copy(left = result.right)
                    MtPaddingEdge.TOP -> result.copy(bottom = result.top)
                    MtPaddingEdge.BOTTOM -> result.copy(top = result.bottom)
                    MtPaddingEdge.ALL -> result
                }
        }
        return result
    }
}
