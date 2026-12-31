package dev.rotalex.lutter.editor.multitarget

import kotlin.math.abs
import kotlin.math.max

/** One resize handle position around a selection rect. */
public enum class MtHandle(
    public val direction: MtDirection,
) {
    NORTH_WEST(MtDirection.NORTH_WEST),
    NORTH(MtDirection.NORTH),
    NORTH_EAST(MtDirection.NORTH_EAST),
    EAST(MtDirection.EAST),
    SOUTH_EAST(MtDirection.SOUTH_EAST),
    SOUTH(MtDirection.SOUTH),
    SOUTH_WEST(MtDirection.SOUTH_WEST),
    WEST(MtDirection.WEST),
    ;

    public val isCorner: Boolean get() = direction.isDiagonal
    public val movesLeft: Boolean get() = direction.dx < 0
    public val movesRight: Boolean get() = direction.dx > 0
    public val movesTop: Boolean get() = direction.dy < 0
    public val movesBottom: Boolean get() = direction.dy > 0

    /** Anchor point of this handle on [rect]. */
    public fun anchor(rect: MtRect): MtPoint =
        MtPoint(
            when {
                movesLeft -> rect.left
                movesRight -> rect.right
                else -> rect.centerX
            },
            when {
                movesTop -> rect.top
                movesBottom -> rect.bottom
                else -> rect.centerY
            },
        )

    /** Opposite handle, whose anchor stays fixed during a corner resize. */
    public fun opposite(): MtHandle = entries.first { it.direction == direction.opposite() }

    /** Cursor name for the UI layer to map to a platform cursor. */
    public val cursorName: String
        get() =
            when (this) {
                NORTH, SOUTH -> "ns-resize"
                EAST, WEST -> "ew-resize"
                NORTH_EAST, SOUTH_WEST -> "nesw-resize"
                NORTH_WEST, SOUTH_EAST -> "nwse-resize"
            }
}

/** Constraints applied while resizing. */
public data class MtResizeConstraints(
    val minSize: MtSize = MtSize(8.0, 8.0),
    val maxSize: MtSize = MtSize(10000.0, 10000.0),
    val lockAspectRatio: Boolean = false,
    val aspectRatio: Double = 0.0,
    val fromCenter: Boolean = false,
    val snapToGrid: Boolean = false,
) {
    /** Effective ratio: explicit, or derived from the start rect. */
    public fun ratioFor(start: MtRect): Double =
        if (aspectRatio > 0.0) aspectRatio else start.width / max(1.0, start.height)
}

/**
 * Resize handle geometry and drag logic (pending idea 10).
 *
 * Handles are laid out in screen space so they keep a constant size at any
 * zoom; hit testing converts the pointer to canvas space and uses a
 * screen-derived tolerance. Dragging supports aspect lock, resize from
 * center, min and max clamping with the fixed edge staying fixed, and
 * flipping when the pointer crosses the opposite edge.
 */
public object MtHandles {
    /** Handle square size in screen pixels. */
    public const val HANDLE_SCREEN_SIZE: Double = 8.0

    /** Extra hit tolerance around a handle in screen pixels. */
    public const val HIT_TOLERANCE_SCREEN: Double = 6.0

    /** Rotation handle offset above the top edge in screen pixels. */
    public const val ROTATION_OFFSET_SCREEN: Double = 24.0

    /** All handle anchors for [rect], in enum order. */
    public fun anchors(rect: MtRect): List<Pair<MtHandle, MtPoint>> = MtHandle.entries.map { it to it.anchor(rect) }

    /**
     * Handles visible for [rect] at [scale]: edge handles hide when the
     * rect is too small on screen to fit them without overlap.
     */
    public fun visibleHandles(
        rect: MtRect,
        scale: Double,
    ): List<MtHandle> {
        val screenWidth = rect.width * scale
        val screenHeight = rect.height * scale
        val minForEdges = HANDLE_SCREEN_SIZE * 4
        return MtHandle.entries.filter { handle ->
            when {
                handle.isCorner -> {
                    true
                }

                handle == MtHandle.NORTH || handle == MtHandle.SOUTH -> {
                    screenWidth >= minForEdges
                }

                else -> {
                    screenHeight >= minForEdges
                }
            }
        }
    }

    /** Handle under [pointCanvas], or null. Corners win over edges. */
    public fun hitTest(
        rect: MtRect,
        pointCanvas: MtPoint,
        scale: Double,
    ): MtHandle? {
        val tolerance = (HANDLE_SCREEN_SIZE / 2.0 + HIT_TOLERANCE_SCREEN) / scale
        val visible = visibleHandles(rect, scale)
        val ordered = visible.sortedByDescending { it.isCorner }
        return ordered.firstOrNull { handle ->
            val anchor = handle.anchor(rect)
            abs(anchor.x - pointCanvas.x) <= tolerance &&
                abs(anchor.y - pointCanvas.y) <= tolerance
        }
    }

    /** Rotation handle anchor above the top-center of [rect]. */
    public fun rotationAnchor(
        rect: MtRect,
        scale: Double,
    ): MtPoint = MtPoint(rect.centerX, rect.top - ROTATION_OFFSET_SCREEN / scale)

    public fun hitRotation(
        rect: MtRect,
        pointCanvas: MtPoint,
        scale: Double,
    ): Boolean {
        val anchor = rotationAnchor(rect, scale)
        val tolerance = (HANDLE_SCREEN_SIZE / 2.0 + HIT_TOLERANCE_SCREEN) / scale
        return pointCanvas.distanceTo(anchor) <= tolerance
    }

    /**
     * Applies a handle drag: [deltaCanvas] is the pointer movement since
     * drag start. The opposite edge stays fixed unless resizing from
     * center, where both edges move symmetrically. Aspect lock derives the
     * secondary dimension from the primary change; min and max sizes clamp
     * without moving the fixed edge.
     */
    public fun drag(
        start: MtRect,
        handle: MtHandle,
        deltaCanvas: MtPoint,
        constraints: MtResizeConstraints = MtResizeConstraints(),
    ): MtRect {
        var left = start.left
        var top = start.top
        var right = start.right
        var bottom = start.bottom
        val dx = deltaCanvas.x
        val dy = deltaCanvas.y
        if (handle.movesLeft) left += dx
        if (handle.movesRight) right += dx
        if (handle.movesTop) top += dy
        if (handle.movesBottom) bottom += dy
        if (constraints.fromCenter) {
            if (handle.movesLeft) right -= dx
            if (handle.movesRight) left -= dx
            if (handle.movesTop) bottom -= dy
            if (handle.movesBottom) top -= dy
        }
        var width = right - left
        var height = bottom - top
        if (constraints.lockAspectRatio && handle.isCorner) {
            val ratio = constraints.ratioFor(start)
            val widthDriven = abs(width - start.width) >= abs(height - start.height) * ratio
            if (widthDriven) {
                val newHeight = abs(width) / ratio
                height = if (height < 0) -newHeight else newHeight
            } else {
                val newWidth = abs(height) * ratio
                width = if (width < 0) -newWidth else newWidth
            }
        }
        width = clampDimension(width, constraints.minSize.width, constraints.maxSize.width)
        height = clampDimension(height, constraints.minSize.height, constraints.maxSize.height)
        if (constraints.lockAspectRatio && handle.isCorner) {
            val ratio = constraints.ratioFor(start)
            height =
                clampDimension(
                    abs(width) / ratio * if (height < 0) -1 else 1,
                    constraints.minSize.height,
                    constraints.maxSize.height,
                )
        }
        val newLeft =
            when {
                handle.movesLeft && !constraints.fromCenter -> right - width
                constraints.fromCenter -> start.centerX - width / 2.0
                else -> left
            }
        val newTop =
            when {
                handle.movesTop && !constraints.fromCenter -> bottom - height
                constraints.fromCenter -> start.centerY - height / 2.0
                else -> top
            }
        return MtRect(newLeft, newTop, abs(width), abs(height))
    }

    private fun clampDimension(
        value: Double,
        minValue: Double,
        maxValue: Double,
    ): Double {
        val sign = if (value < 0) -1.0 else 1.0
        return sign * abs(value).coerceIn(minValue, maxValue)
    }

    /**
     * Keyboard resize: grows or shrinks [rect] by [step] on the axis of
     * [direction], keeping the opposite edge fixed.
     */
    public fun nudgeResize(
        rect: MtRect,
        direction: MtDirection,
        step: Double,
        constraints: MtResizeConstraints = MtResizeConstraints(),
    ): MtRect {
        val handle = MtHandle.entries.first { it.direction == direction }
        return drag(rect, handle, direction.toPoint(step), constraints)
    }

    /** Moves [rect] by a keyboard step, larger with the big-step modifier. */
    public fun nudgeMove(
        rect: MtRect,
        direction: MtDirection,
        bigStep: Boolean,
    ): MtRect {
        val step = if (bigStep) 10.0 else 1.0
        return rect.translate(direction.toPoint(step))
    }
}

/** Live resize session: start rect, handle, and current result. */
public data class MtResizeSession(
    val startRect: MtRect,
    val handle: MtHandle,
    val startPointer: MtPoint,
    val constraints: MtResizeConstraints = MtResizeConstraints(),
    val currentRect: MtRect = startRect,
    val activeSnaps: List<MtAppliedSnap> = emptyList(),
) {
    /**
     * Updates the session from the current pointer position, optionally
     * snapping the moving edges through the snap engine.
     */
    public fun update(
        pointerCanvas: MtPoint,
        snapLines: List<MtSnapLine> = emptyList(),
        grid: MtGridConfig? = null,
        snapThresholdCanvas: Double = 0.0,
    ): MtResizeSession {
        val delta = pointerCanvas - startPointer
        var rect = MtHandles.drag(startRect, handle, delta, constraints)
        val snaps = mutableListOf<MtAppliedSnap>()
        if (snapThresholdCanvas > 0.0 && (snapLines.isNotEmpty() || grid != null)) {
            if (handle.movesLeft || handle.movesRight) {
                val edge = if (handle.movesLeft) rect.left else rect.right
                val (snapped, snap) =
                    MtSnapEngine.snapEdge(
                        edge,
                        MtAxis.VERTICAL,
                        snapLines,
                        grid,
                        snapThresholdCanvas,
                    )
                if (snap != null) {
                    rect =
                        if (handle.movesLeft) {
                            MtRect(snapped, rect.top, max(0.0, rect.right - snapped), rect.height)
                        } else {
                            MtRect(rect.left, rect.top, max(0.0, snapped - rect.left), rect.height)
                        }
                    snaps.add(snap)
                }
            }
            if (handle.movesTop || handle.movesBottom) {
                val edge = if (handle.movesTop) rect.top else rect.bottom
                val (snapped, snap) =
                    MtSnapEngine.snapEdge(
                        edge,
                        MtAxis.HORIZONTAL,
                        snapLines,
                        grid,
                        snapThresholdCanvas,
                    )
                if (snap != null) {
                    rect =
                        if (handle.movesTop) {
                            MtRect(rect.left, snapped, rect.width, max(0.0, rect.bottom - snapped))
                        } else {
                            MtRect(rect.left, rect.top, rect.width, max(0.0, snapped - rect.top))
                        }
                    snaps.add(snap)
                }
            }
        }
        return copy(currentRect = rect, activeSnaps = snaps)
    }

    /** Size change since drag start, for the dimension label. */
    val sizeDelta: MtSize
        get() =
            MtSize(
                currentRect.width - startRect.width,
                currentRect.height - startRect.height,
            )

    /** Dimension label such as "120 x 80" shown while resizing. */
    public fun dimensionLabel(): String = mtFormatSize(currentRect.size)

    val hasChanged: Boolean get() = currentRect != startRect
}

/**
 * Multi-selection transform: resizing the combined bounds scales every
 * member rect proportionally, preserving relative positions.
 */
public object MtGroupTransform {
    /** Scales [rects] from [startBounds] to [newBounds]. */
    public fun scaleRects(
        rects: List<MtRect>,
        startBounds: MtRect,
        newBounds: MtRect,
    ): List<MtRect> {
        if (startBounds.width <= 0.0 || startBounds.height <= 0.0) return rects
        val scaleX = newBounds.width / startBounds.width
        val scaleY = newBounds.height / startBounds.height
        return rects.map { rect ->
            MtRect(
                left = newBounds.left + (rect.left - startBounds.left) * scaleX,
                top = newBounds.top + (rect.top - startBounds.top) * scaleY,
                width = rect.width * scaleX,
                height = rect.height * scaleY,
            )
        }
    }

    /** Translates every rect by [delta]. */
    public fun moveRects(
        rects: List<MtRect>,
        delta: MtPoint,
    ): List<MtRect> = rects.map { it.translate(delta) }

    /** Aligns rects to the bounds edge or center on one axis. */
    public fun align(
        rects: List<MtRect>,
        alignment: MtAlignH,
    ): List<MtRect> {
        val bounds = MtRect.boundingOf(rects) ?: return rects
        return rects.map { rect ->
            when (alignment) {
                MtAlignH.START -> rect.copy(left = bounds.left)
                MtAlignH.CENTER -> rect.copy(left = bounds.centerX - rect.width / 2.0)
                MtAlignH.END -> rect.copy(left = bounds.right - rect.width)
                MtAlignH.STRETCH -> rect.copy(left = bounds.left, width = bounds.width)
                MtAlignH.BASELINE -> rect
            }
        }
    }

    /** Aligns rects vertically to the bounds. */
    public fun alignVertical(
        rects: List<MtRect>,
        alignment: MtAlignV,
    ): List<MtRect> {
        val bounds = MtRect.boundingOf(rects) ?: return rects
        return rects.map { rect ->
            when (alignment) {
                MtAlignV.TOP -> rect.copy(top = bounds.top)
                MtAlignV.CENTER -> rect.copy(top = bounds.centerY - rect.height / 2.0)
                MtAlignV.BOTTOM -> rect.copy(top = bounds.bottom - rect.height)
                MtAlignV.STRETCH -> rect.copy(top = bounds.top, height = bounds.height)
                MtAlignV.BASELINE -> rect
            }
        }
    }

    /**
     * Distributes rects with equal gaps along an axis, keeping the first
     * and last in place. Needs at least three rects to change anything.
     */
    public fun distribute(
        rects: List<MtRect>,
        axis: MtAxis,
    ): List<MtRect> {
        if (rects.size < 3) return rects
        return if (axis == MtAxis.HORIZONTAL) {
            val sorted = rects.sortedBy { it.left }
            val totalWidth = sorted.sumOf { it.width }
            val span = sorted.last().right - sorted.first().left
            val gap = (span - totalWidth) / (sorted.size - 1)
            var x = sorted.first().left
            val placed =
                sorted.map { rect ->
                    val moved = rect.copy(left = x)
                    x += rect.width + gap
                    moved
                }
            rects.map { original -> placed.first { it.top == original.top && it.width == original.width } }
        } else {
            val sorted = rects.sortedBy { it.top }
            val totalHeight = sorted.sumOf { it.height }
            val span = sorted.last().bottom - sorted.first().top
            val gap = (span - totalHeight) / (sorted.size - 1)
            var y = sorted.first().top
            val placed =
                sorted.map { rect ->
                    val moved = rect.copy(top = y)
                    y += rect.height + gap
                    moved
                }
            rects.map { original -> placed.first { it.left == original.left && it.height == original.height } }
        }
    }

    /** Makes every rect the size of the first, keeping positions. */
    public fun matchSize(
        rects: List<MtRect>,
        width: Boolean = true,
        height: Boolean = true,
    ): List<MtRect> {
        val first = rects.firstOrNull() ?: return rects
        return rects.map { rect ->
            rect.copy(
                width = if (width) first.width else rect.width,
                height = if (height) first.height else rect.height,
            )
        }
    }
}

/** Rotation math for the rotation handle, in degrees. */
public object MtRotation {
    /** Angle of [point] around [center], 0 at top, clockwise positive. */
    public fun angleOf(
        center: MtPoint,
        point: MtPoint,
    ): Double {
        val dx = point.x - center.x
        val dy = point.y - center.y
        val radians = kotlin.math.atan2(dx, -dy)
        val degrees = radians * 180.0 / kotlin.math.PI
        return (degrees + 360.0) % 360.0
    }

    /** Snaps an angle to 15 degree steps when within [tolerance]. */
    public fun snapAngle(
        angle: Double,
        step: Double = 15.0,
        tolerance: Double = 4.0,
    ): Double {
        val snapped = mtSnapValue(angle, step) % 360.0
        val diff = abs(((angle - snapped + 540.0) % 360.0) - 180.0)
        return if (180.0 - diff <= tolerance || abs(angle - snapped) <= tolerance) {
            snapped
        } else {
            angle
        }
    }

    /** Rotates [point] around [center] by [degrees] clockwise. */
    public fun rotate(
        point: MtPoint,
        center: MtPoint,
        degrees: Double,
    ): MtPoint {
        val radians = degrees * kotlin.math.PI / 180.0
        val cos = kotlin.math.cos(radians)
        val sin = kotlin.math.sin(radians)
        val dx = point.x - center.x
        val dy = point.y - center.y
        return MtPoint(
            center.x + dx * cos - dy * sin,
            center.y + dx * sin + dy * cos,
        )
    }

    /** Axis-aligned bounds of a rect rotated by [degrees] around its center. */
    public fun rotatedBounds(
        rect: MtRect,
        degrees: Double,
    ): MtRect {
        val center = rect.center
        val corners =
            listOf(
                rect.topLeft,
                rect.topRight,
                rect.bottomLeft,
                rect.bottomRight,
            ).map { rotate(it, center, degrees) }
        return MtRect.boundingOfPoints(corners) ?: rect
    }
}

/** Smallest rect enclosing [rects] after inflating for handle clearance. */
public fun mtSelectionFrame(
    rects: List<MtRect>,
    scale: Double,
): MtRect? {
    val bounds = MtRect.boundingOf(rects) ?: return null
    val clearance = MtHandles.HANDLE_SCREEN_SIZE / scale
    return bounds.inflate(clearance / 2.0)
}

/** Clamps a moved rect so it stays inside [container] when it fits. */
public fun mtClampInside(
    rect: MtRect,
    container: MtRect,
): MtRect {
    val left =
        if (rect.width <= container.width) {
            rect.left.coerceIn(container.left, container.right - rect.width)
        } else {
            container.left
        }
    val top =
        if (rect.height <= container.height) {
            rect.top.coerceIn(container.top, container.bottom - rect.height)
        } else {
            container.top
        }
    return MtRect(left, top, rect.width, rect.height)
}

/** Overlap-free nudge: smallest translation separating [rect] from [others]. */
public fun mtResolveOverlap(
    rect: MtRect,
    others: List<MtRect>,
): MtRect {
    var result = rect
    for (other in others) {
        if (!result.intersects(other)) continue
        val pushLeft = other.left - result.right
        val pushRight = other.right - result.left
        val pushUp = other.top - result.bottom
        val pushDown = other.bottom - result.top
        val options =
            listOf(
                MtPoint(pushLeft, 0.0),
                MtPoint(pushRight, 0.0),
                MtPoint(0.0, pushUp),
                MtPoint(0.0, pushDown),
            )
        val smallest = options.minByOrNull { abs(it.x) + abs(it.y) } ?: MtPoint.ZERO
        result = result.translate(smallest)
    }
    return result
}
