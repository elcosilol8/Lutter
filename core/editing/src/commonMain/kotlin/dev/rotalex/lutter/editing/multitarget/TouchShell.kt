package dev.rotalex.lutter.editing.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Pure touch-shell models for the Android editor: grips, bottom sheets,
 * haptics, gesture classification, canvas transforms, drag and drop and
 * touch-target auditing. No platform types; the shell renders these models.
 *
 * A point in density-independent pixels.
 */
public data class TouchPoint(
    val x: Float,
    val y: Float,
) {
    /**
     * Vector sum with [other].
     */
    public operator fun plus(other: TouchPoint): TouchPoint = TouchPoint(x + other.x, y + other.y)

    /**
     * Vector difference with [other].
     */
    public operator fun minus(other: TouchPoint): TouchPoint = TouchPoint(x - other.x, y - other.y)

    /**
     * Scaled copy.
     */
    public operator fun times(factor: Float): TouchPoint = TouchPoint(x * factor, y * factor)

    /**
     * Euclidean distance to [other].
     */
    public fun distanceTo(other: TouchPoint): Float = hypot(x - other.x, y - other.y)

    /**
     * Length of this vector.
     */
    public fun length(): Float = hypot(x, y)

    /**
     * Linear interpolation towards [other] by [fraction] clamped to 0..1.
     */
    public fun lerp(
        other: TouchPoint,
        fraction: Float,
    ): TouchPoint {
        val f = fraction.coerceIn(0f, 1f)
        return TouchPoint(x + (other.x - x) * f, y + (other.y - y) * f)
    }

    public companion object {
        /**
         * Origin point.
         */
        public val Zero: TouchPoint = TouchPoint(0f, 0f)
    }
}

/**
 * A width and height pair in density-independent pixels.
 */
public data class TouchSize(
    val width: Float,
    val height: Float,
) {
    /**
     * Area in square dp.
     */
    val area: Float get() = width * height

    /**
     * Aspect ratio width over height, 1 when height is zero.
     */
    val aspect: Float get() = if (height == 0f) 1f else width / height

    /**
     * Whether both dimensions are positive.
     */
    val isValid: Boolean get() = width > 0f && height > 0f
}

/**
 * An axis-aligned rectangle in density-independent pixels.
 */
public data class TouchRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    /**
     * Width, never negative for well-formed rects.
     */
    val width: Float get() = right - left

    /**
     * Height, never negative for well-formed rects.
     */
    val height: Float get() = bottom - top

    /**
     * Size of this rect.
     */
    val size: TouchSize get() = TouchSize(width, height)

    /**
     * Center point.
     */
    val center: TouchPoint get() = TouchPoint((left + right) / 2f, (top + bottom) / 2f)

    /**
     * Area in square dp.
     */
    val area: Float get() = max(0f, width) * max(0f, height)

    /**
     * Whether [point] lies inside, edges inclusive.
     */
    public fun contains(point: TouchPoint): Boolean =
        point.x >= left && point.x <= right && point.y >= top && point.y <= bottom

    /**
     * Whether [other] is fully inside this rect.
     */
    public fun contains(other: TouchRect): Boolean =
        other.left >= left && other.top >= top && other.right <= right && other.bottom <= bottom

    /**
     * Whether this rect overlaps [other] with positive area.
     */
    public fun overlaps(other: TouchRect): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top

    /**
     * Intersection with [other], or null when disjoint.
     */
    public fun intersect(other: TouchRect): TouchRect? {
        val result =
            TouchRect(
                max(left, other.left),
                max(top, other.top),
                min(right, other.right),
                min(bottom, other.bottom),
            )
        return if (result.width > 0f && result.height > 0f) result else null
    }

    /**
     * Smallest rect containing both this rect and [other].
     */
    public fun union(other: TouchRect): TouchRect =
        TouchRect(
            min(left, other.left),
            min(top, other.top),
            max(right, other.right),
            max(bottom, other.bottom),
        )

    /**
     * Rect grown by [amount] on every side.
     */
    public fun inflate(amount: Float): TouchRect =
        TouchRect(left - amount, top - amount, right + amount, bottom + amount)

    /**
     * Rect grown by separate horizontal and vertical amounts.
     */
    public fun inflate(
        horizontal: Float,
        vertical: Float,
    ): TouchRect = TouchRect(left - horizontal, top - vertical, right + horizontal, bottom + vertical)

    /**
     * Rect shrunk by [amount] on every side, clamped to a point at center.
     */
    public fun deflate(amount: Float): TouchRect {
        val grown = inflate(-amount)
        return if (grown.width < 0f || grown.height < 0f) {
            TouchRect(center.x, center.y, center.x, center.y)
        } else {
            grown
        }
    }

    /**
     * Rect moved by [dx] and [dy].
     */
    public fun offset(
        dx: Float,
        dy: Float,
    ): TouchRect = TouchRect(left + dx, top + dy, right + dx, bottom + dy)

    /**
     * Rect moved so it lies inside [bounds] when it fits.
     */
    public fun clampedInside(bounds: TouchRect): TouchRect {
        var dx = 0f
        var dy = 0f
        if (left < bounds.left) dx = bounds.left - left
        if (right + dx > bounds.right) dx = bounds.right - right
        if (top < bounds.top) dy = bounds.top - top
        if (bottom + dy > bounds.bottom) dy = bounds.bottom - bottom
        return offset(dx, dy)
    }

    /**
     * Distance from [point] to the closest point of this rect, 0 inside.
     */
    public fun distanceTo(point: TouchPoint): Float {
        val dx = max(max(left - point.x, 0f), point.x - right)
        val dy = max(max(top - point.y, 0f), point.y - bottom)
        return hypot(dx, dy)
    }

    public companion object {
        /**
         * Rect from origin point and size.
         */
        public fun fromOrigin(
            origin: TouchPoint,
            size: TouchSize,
        ): TouchRect = TouchRect(origin.x, origin.y, origin.x + size.width, origin.y + size.height)

        /**
         * Rect centered on [center] with [size].
         */
        public fun centered(
            center: TouchPoint,
            size: TouchSize,
        ): TouchRect =
            TouchRect(
                center.x - size.width / 2f,
                center.y - size.height / 2f,
                center.x + size.width / 2f,
                center.y + size.height / 2f,
            )
    }
}

/**
 * Screen edge used by edge-swipe and auto-scroll logic.
 */
public enum class TouchEdge { LEFT, TOP, RIGHT, BOTTOM }

/**
 * Safe-area and system-bar insets in dp.
 */
public data class TouchInsets(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 0f,
    val bottom: Float = 0f,
) {
    /**
     * Total horizontal inset.
     */
    val horizontal: Float get() = left + right

    /**
     * Total vertical inset.
     */
    val vertical: Float get() = top + bottom

    /**
     * Apply these insets to [bounds].
     */
    public fun applyTo(bounds: TouchRect): TouchRect =
        TouchRect(
            bounds.left + left,
            bounds.top + top,
            bounds.right - right,
            bounds.bottom - bottom,
        )

    /**
     * Component-wise maximum with [other], for combining inset sources.
     */
    public fun maxWith(other: TouchInsets): TouchInsets =
        TouchInsets(
            max(left, other.left),
            max(top, other.top),
            max(right, other.right),
            max(bottom, other.bottom),
        )
}

/**
 * Kind of selection grip handle.
 */
public enum class GripKind {
    MOVE,
    RESIZE_NW,
    RESIZE_N,
    RESIZE_NE,
    RESIZE_E,
    RESIZE_SE,
    RESIZE_S,
    RESIZE_SW,
    RESIZE_W,
    ROTATE,
}

/**
 * One draggable grip handle around a selection.
 */
public data class GripHandle(
    val kind: GripKind,
    val center: TouchPoint,
    val touchRadius: Float,
    val nodeId: MtId? = null,
) {
    /**
     * Square hit rect of this handle.
     */
    val hitRect: TouchRect
        get() = TouchRect.centered(center, TouchSize(touchRadius * 2f, touchRadius * 2f))

    /**
     * Whether [point] hits this handle.
     */
    public fun hit(point: TouchPoint): Boolean = center.distanceTo(point) <= touchRadius

    /**
     * Whether this grip resizes rather than moves or rotates.
     */
    val isResize: Boolean get() = kind.name.startsWith("RESIZE")

    /**
     * Cursor direction hint for stylus and mouse parity.
     */
    public fun directionHint(): String =
        when (kind) {
            GripKind.MOVE -> "move"
            GripKind.ROTATE -> "rotate"
            GripKind.RESIZE_N, GripKind.RESIZE_S -> "vertical"
            GripKind.RESIZE_E, GripKind.RESIZE_W -> "horizontal"
            GripKind.RESIZE_NW, GripKind.RESIZE_SE -> "diagonal-down"
            GripKind.RESIZE_NE, GripKind.RESIZE_SW -> "diagonal-up"
        }
}

/**
 * Configuration for grip layout around a selection.
 */
public data class GripConfig(
    val handleRadius: Float = 14f,
    val minTouchRadius: Float = 22f,
    val rotateOffset: Float = 36f,
    val showEdgeHandles: Boolean = true,
    val showRotateHandle: Boolean = true,
    val smallSelectionThreshold: Float = 64f,
)

/**
 * Computes and hit-tests selection grips.
 */
public object GripLayout {
    /**
     * Handles for [selection]; tiny selections drop edge handles so corners stay reachable.
     */
    public fun handles(
        selection: TouchRect,
        config: GripConfig = GripConfig(),
        nodeId: MtId? = null,
    ): List<GripHandle> {
        val radius = max(config.handleRadius, config.minTouchRadius)
        val handles = mutableListOf<GripHandle>()
        val small =
            selection.width < config.smallSelectionThreshold ||
                selection.height < config.smallSelectionThreshold

        fun add(
            kind: GripKind,
            x: Float,
            y: Float,
        ) {
            handles += GripHandle(kind, TouchPoint(x, y), radius, nodeId)
        }
        add(GripKind.RESIZE_NW, selection.left, selection.top)
        add(GripKind.RESIZE_NE, selection.right, selection.top)
        add(GripKind.RESIZE_SE, selection.right, selection.bottom)
        add(GripKind.RESIZE_SW, selection.left, selection.bottom)
        if (config.showEdgeHandles && !small) {
            add(GripKind.RESIZE_N, selection.center.x, selection.top)
            add(GripKind.RESIZE_E, selection.right, selection.center.y)
            add(GripKind.RESIZE_S, selection.center.x, selection.bottom)
            add(GripKind.RESIZE_W, selection.left, selection.center.y)
        }
        if (config.showRotateHandle) {
            add(GripKind.ROTATE, selection.center.x, selection.top - config.rotateOffset)
        }
        add(GripKind.MOVE, selection.center.x, selection.center.y)
        return handles
    }

    /**
     * Topmost handle at [point]; corners win over edges, edges over move.
     */
    public fun hitTest(
        handles: List<GripHandle>,
        point: TouchPoint,
    ): GripHandle? {
        val priority =
            listOf(
                GripKind.ROTATE,
                GripKind.RESIZE_NW,
                GripKind.RESIZE_NE,
                GripKind.RESIZE_SE,
                GripKind.RESIZE_SW,
                GripKind.RESIZE_N,
                GripKind.RESIZE_E,
                GripKind.RESIZE_S,
                GripKind.RESIZE_W,
                GripKind.MOVE,
            )
        for (kind in priority) {
            val handle = handles.firstOrNull { it.kind == kind && it.hit(point) }
            if (handle != null) return handle
        }
        return null
    }

    /**
     * Apply a grip drag of [delta] to [selection].
     * [minSize] floors both dimensions; [lockAspect] keeps the original ratio
     * for corner grips; [snapStep] rounds moving edges to a grid when positive.
     */
    public fun applyDrag(
        selection: TouchRect,
        kind: GripKind,
        delta: TouchPoint,
        minSize: Float = 24f,
        lockAspect: Boolean = false,
        snapStep: Float = 0f,
    ): TouchRect {
        if (kind == GripKind.MOVE) {
            val moved = selection.offset(delta.x, delta.y)
            return if (snapStep > 0f) snapRectOrigin(moved, snapStep) else moved
        }
        if (kind == GripKind.ROTATE) return selection
        var left = selection.left
        var top = selection.top
        var right = selection.right
        var bottom = selection.bottom
        when (kind) {
            GripKind.RESIZE_NW -> {
                left += delta.x
                top += delta.y
            }

            GripKind.RESIZE_N -> {
                top += delta.y
            }

            GripKind.RESIZE_NE -> {
                right += delta.x
                top += delta.y
            }

            GripKind.RESIZE_E -> {
                right += delta.x
            }

            GripKind.RESIZE_SE -> {
                right += delta.x
                bottom += delta.y
            }

            GripKind.RESIZE_S -> {
                bottom += delta.y
            }

            GripKind.RESIZE_SW -> {
                left += delta.x
                bottom += delta.y
            }

            GripKind.RESIZE_W -> {
                left += delta.x
            }
        }
        if (lockAspect && selection.height > 0f && kind in cornerKinds) {
            val aspect = selection.width / selection.height
            val newWidth = right - left
            val newHeight = newWidth / aspect
            when (kind) {
                GripKind.RESIZE_NW, GripKind.RESIZE_NE -> top = bottom - newHeight
                else -> bottom = top + newHeight
            }
        }
        if (right - left < minSize) {
            when (kind) {
                GripKind.RESIZE_NW, GripKind.RESIZE_SW, GripKind.RESIZE_W -> left = right - minSize
                else -> right = left + minSize
            }
        }
        if (bottom - top < minSize) {
            when (kind) {
                GripKind.RESIZE_NW, GripKind.RESIZE_NE, GripKind.RESIZE_N -> top = bottom - minSize
                else -> bottom = top + minSize
            }
        }
        var result = TouchRect(left, top, right, bottom)
        if (snapStep > 0f) result = snapMovingEdges(result, kind, snapStep)
        return result
    }

    private val cornerKinds =
        setOf(
            GripKind.RESIZE_NW,
            GripKind.RESIZE_NE,
            GripKind.RESIZE_SE,
            GripKind.RESIZE_SW,
        )

    private fun snapValue(
        value: Float,
        step: Float,
    ): Float = round(value / step) * step

    private fun snapRectOrigin(
        rect: TouchRect,
        step: Float,
    ): TouchRect {
        val dx = snapValue(rect.left, step) - rect.left
        val dy = snapValue(rect.top, step) - rect.top
        return rect.offset(dx, dy)
    }

    private fun snapMovingEdges(
        rect: TouchRect,
        kind: GripKind,
        step: Float,
    ): TouchRect {
        var left = rect.left
        var top = rect.top
        var right = rect.right
        var bottom = rect.bottom
        when (kind) {
            GripKind.RESIZE_NW -> {
                left = snapValue(left, step)
                top = snapValue(top, step)
            }

            GripKind.RESIZE_N -> {
                top = snapValue(top, step)
            }

            GripKind.RESIZE_NE -> {
                right = snapValue(right, step)
                top = snapValue(top, step)
            }

            GripKind.RESIZE_E -> {
                right = snapValue(right, step)
            }

            GripKind.RESIZE_SE -> {
                right = snapValue(right, step)
                bottom = snapValue(bottom, step)
            }

            GripKind.RESIZE_S -> {
                bottom = snapValue(bottom, step)
            }

            GripKind.RESIZE_SW -> {
                left = snapValue(left, step)
                bottom = snapValue(bottom, step)
            }

            GripKind.RESIZE_W -> {
                left = snapValue(left, step)
            }

            else -> {
                Unit
            }
        }
        return TouchRect(left, top, right, bottom)
    }

    /**
     * Rotation in degrees for a rotate-grip drag from [start] to [current] around [center].
     * Snaps to [snapDegrees] increments when within [snapWindow] degrees.
     */
    public fun rotationDegrees(
        center: TouchPoint,
        start: TouchPoint,
        current: TouchPoint,
        snapDegrees: Float = 15f,
        snapWindow: Float = 4f,
    ): Float {
        val startAngle = atan2(start.y - center.y, start.x - center.x)
        val currentAngle = atan2(current.y - center.y, current.x - center.x)
        var degrees = (currentAngle - startAngle) * 180f / 3.14159265f
        while (degrees > 180f) degrees -= 360f
        while (degrees < -180f) degrees += 360f
        if (snapDegrees > 0f) {
            val snapped = round(degrees / snapDegrees) * snapDegrees
            if (abs(snapped - degrees) <= snapWindow) degrees = snapped
        }
        return degrees
    }

    /**
     * Whether [point] grabs the selection body rather than empty canvas.
     */
    public fun hitsSelectionBody(
        selection: TouchRect,
        point: TouchPoint,
        slop: Float = 6f,
    ): Boolean = selection.inflate(slop).contains(point)
}

/**
 * One resting position of a bottom sheet, as a fraction of sheet height shown.
 */
public data class SheetDetent(
    val name: String,
    val visibleFraction: Float,
) {
    init {
        require(visibleFraction in 0f..1f) { "visibleFraction must be within 0..1" }
    }
}

/**
 * Bottom sheet configuration.
 */
public data class SheetConfig(
    val detents: List<SheetDetent> =
        listOf(
            SheetDetent("peek", 0.28f),
            SheetDetent("half", 0.55f),
            SheetDetent("full", 0.92f),
        ),
    val dismissible: Boolean = true,
    val dismissVelocity: Float = 900f,
    val dismissFraction: Float = 0.18f,
    val rubberBandFactor: Float = 0.35f,
    val scrimMaxAlpha: Float = 0.45f,
    val minSheetHeight: Float = 120f,
)

/**
 * Resolved bottom sheet geometry for a container.
 */
public data class SheetGeometry(
    val containerHeight: Float,
    val sheetHeight: Float,
    val topOffset: Float,
    val visibleHeight: Float,
    val scrimAlpha: Float,
    val detent: SheetDetent?,
)

/**
 * Outcome of releasing a dragged sheet.
 */
public sealed interface SheetRelease {
    /**
     * Sheet settles on [detent].
     */
    public data class Settle(
        val detent: SheetDetent,
    ) : SheetRelease

    /**
     * Sheet dismisses.
     */
    public data object Dismiss : SheetRelease
}

/**
 * Bottom sheet physics: detents, fling projection, rubber banding, scrim.
 */
public object SheetPhysics {
    /**
     * Sheet height for [containerHeight], honoring keyboard and insets.
     */
    public fun sheetHeight(
        containerHeight: Float,
        keyboardHeight: Float = 0f,
        config: SheetConfig = SheetConfig(),
    ): Float {
        val available = containerHeight - keyboardHeight
        return max(config.minSheetHeight, min(containerHeight, available))
    }

    /**
     * Top offset for a detent: smaller offset means more sheet visible.
     */
    public fun topOffsetFor(
        detent: SheetDetent,
        containerHeight: Float,
        sheetHeight: Float,
    ): Float = containerHeight - sheetHeight * detent.visibleFraction

    /**
     * Visible fraction for a given top offset.
     */
    public fun visibleFraction(
        topOffset: Float,
        containerHeight: Float,
        sheetHeight: Float,
    ): Float {
        if (sheetHeight <= 0f) return 0f
        return ((containerHeight - topOffset) / sheetHeight).coerceIn(0f, 1f)
    }

    /**
     * Geometry at [topOffset], with scrim proportional to visibility.
     */
    public fun geometry(
        topOffset: Float,
        containerHeight: Float,
        keyboardHeight: Float = 0f,
        config: SheetConfig = SheetConfig(),
    ): SheetGeometry {
        val height = sheetHeight(containerHeight, keyboardHeight, config)
        val fraction = visibleFraction(topOffset, containerHeight, height)
        val nearest = config.detents.minByOrNull { abs(it.visibleFraction - fraction) }
        val settled = nearest != null && abs(nearest.visibleFraction - fraction) < 0.005f
        return SheetGeometry(
            containerHeight = containerHeight,
            sheetHeight = height,
            topOffset = topOffset,
            visibleHeight = height * fraction,
            scrimAlpha = config.scrimMaxAlpha * fraction,
            detent = if (settled) nearest else null,
        )
    }

    /**
     * Dragged top offset with rubber banding beyond the extreme detents.
     */
    public fun draggedOffset(
        startOffset: Float,
        dragDy: Float,
        containerHeight: Float,
        sheetHeight: Float,
        config: SheetConfig = SheetConfig(),
    ): Float {
        val raw = startOffset + dragDy
        val minOffset =
            config.detents
                .maxOfOrNull { topOffsetFor(it, containerHeight, sheetHeight) }
                ?.let { containerHeight - sheetHeight * (config.detents.maxOf { d -> d.visibleFraction }) }
                ?: 0f
        val maxOffset = containerHeight
        return when {
            raw < minOffset -> minOffset - (minOffset - raw) * config.rubberBandFactor
            raw > maxOffset -> maxOffset + (raw - maxOffset) * config.rubberBandFactor
            else -> raw
        }
    }

    /**
     * Decide where a released sheet goes given offset and vertical velocity in dp per second.
     * Positive velocity moves the sheet down towards dismissal.
     */
    public fun release(
        topOffset: Float,
        velocityY: Float,
        containerHeight: Float,
        sheetHeight: Float,
        config: SheetConfig = SheetConfig(),
    ): SheetRelease {
        val fraction = visibleFraction(topOffset, containerHeight, sheetHeight)
        if (config.dismissible) {
            if (velocityY >= config.dismissVelocity && fraction < 0.6f) return SheetRelease.Dismiss
            if (fraction <= config.dismissFraction && velocityY >= 0f) return SheetRelease.Dismiss
        }
        val projected = fraction - velocityY * 0.18f / max(1f, sheetHeight)
        val target =
            config.detents.minByOrNull { abs(it.visibleFraction - projected) }
                ?: SheetDetent("full", 0.92f)
        return SheetRelease.Settle(target)
    }

    /**
     * Next detent when expanding, or null at the topmost detent.
     */
    public fun expandTarget(
        current: SheetDetent,
        config: SheetConfig = SheetConfig(),
    ): SheetDetent? =
        config.detents
            .filter { it.visibleFraction > current.visibleFraction + 0.001f }
            .minByOrNull { it.visibleFraction }

    /**
     * Next detent when collapsing, or null at the lowest detent.
     */
    public fun collapseTarget(
        current: SheetDetent,
        config: SheetConfig = SheetConfig(),
    ): SheetDetent? =
        config.detents
            .filter { it.visibleFraction < current.visibleFraction - 0.001f }
            .maxByOrNull { it.visibleFraction }

    /**
     * Sampled settle animation offsets from [from] to [to] using a critically damped spring.
     */
    public fun settleFrames(
        from: Float,
        to: Float,
        durationMs: Long = 280L,
        frameMs: Long = 16L,
    ): List<Float> {
        if (durationMs <= 0L || frameMs <= 0L) return listOf(to)
        val frames = mutableListOf<Float>()
        var elapsed = 0L
        while (elapsed < durationMs) {
            val t = elapsed.toFloat() / durationMs.toFloat()
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            frames += from + (to - from) * eased
            elapsed += frameMs
        }
        frames += to
        return frames
    }

    /**
     * Whether a downward drag should move the sheet or scroll its content.
     * Content scrolls first unless it is already at the top.
     */
    public fun dragOwner(
        dragDy: Float,
        contentScrollOffset: Float,
        sheetAtFullDetent: Boolean,
    ): SheetDragOwner {
        if (dragDy < 0f) return if (sheetAtFullDetent) SheetDragOwner.CONTENT else SheetDragOwner.SHEET
        if (dragDy > 0f) return if (contentScrollOffset > 0f) SheetDragOwner.CONTENT else SheetDragOwner.SHEET
        return SheetDragOwner.NONE
    }

    /**
     * Handle-bar rect centered at the top of the sheet.
     */
    public fun handleRect(
        sheetTop: Float,
        containerWidth: Float,
    ): TouchRect {
        val width = 36f
        val left = (containerWidth - width) / 2f
        return TouchRect(left, sheetTop + 8f, left + width, sheetTop + 12f)
    }

    /**
     * Expanded handle hit rect meeting the minimum touch target.
     */
    public fun handleHitRect(
        sheetTop: Float,
        containerWidth: Float,
    ): TouchRect {
        val width = 72f
        val left = (containerWidth - width) / 2f
        return TouchRect(left, sheetTop, left + width, sheetTop + 48f)
    }
}

/**
 * Who consumes a vertical drag inside a sheet.
 */
public enum class SheetDragOwner { NONE, SHEET, CONTENT }

/**
 * Editor events that can produce haptic feedback.
 */
public enum class HapticEvent {
    SELECT,
    DRAG_START,
    DRAG_END,
    SNAP,
    RESIZE,
    ROTATE,
    SHEET,
    LONG_PRESS,
    MENU,
    ERROR,
    WARNING,
    SUCCESS,
    DELETE,
    UNDO,
    REDO,
    ZOOM,
    EDGE,
    DROP,
    REORDER,
    PINCH,
    KEYBOARD,
    TOGGLE,
    SLIDER,
    NAVIGATION,
    CLIPBOARD,
    SAVE,
}

/**
 * One vibration pulse; amplitude 1..255, delay before the pulse starts.
 */
public data class HapticPulse(
    val durationMs: Long,
    val amplitude: Int,
    val delayBeforeMs: Long = 0L,
) {
    init {
        require(durationMs >= 0L) { "durationMs must not be negative" }
        require(amplitude in 0..255) { "amplitude must be within 0..255" }
    }
}

/**
 * Named haptic pattern for one editor event.
 */
public data class HapticPattern(
    val name: String,
    val event: HapticEvent,
    val pulses: List<HapticPulse>,
) {
    /**
     * Total pattern duration including delays.
     */
    val totalMs: Long get() = pulses.sumOf { it.delayBeforeMs + it.durationMs }

    /**
     * Peak amplitude across pulses.
     */
    val peakAmplitude: Int get() = pulses.maxOfOrNull { it.amplitude } ?: 0

    /**
     * Android waveform timings: alternating delay and vibration durations.
     */
    public fun waveformTimings(): LongArray {
        val timings = mutableListOf<Long>()
        for (pulse in pulses) {
            timings += pulse.delayBeforeMs
            timings += pulse.durationMs
        }
        return timings.toLongArray()
    }

    /**
     * Android waveform amplitudes aligned with [waveformTimings].
     */
    public fun waveformAmplitudes(): IntArray {
        val amplitudes = mutableListOf<Int>()
        for (pulse in pulses) {
            amplitudes += 0
            amplitudes += pulse.amplitude
        }
        return amplitudes.toIntArray()
    }

    /**
     * Copy scaled by [intensity] between 0 and 1; zero intensity silences pulses.
     */
    public fun scaled(intensity: Float): HapticPattern {
        val factor = intensity.coerceIn(0f, 1f)
        return copy(
            pulses =
                pulses.map { pulse ->
                    pulse.copy(amplitude = (pulse.amplitude * factor).toInt().coerceIn(0, 255))
                },
        )
    }
}

/**
 * User haptic preferences.
 */
public data class HapticSettings(
    val enabled: Boolean = true,
    val intensity: Float = 1f,
    val reducedMotion: Boolean = false,
    val minIntervalMs: Long = 40L,
    val mutedEvents: Set<HapticEvent> = emptySet(),
)

/**
 * Decision produced by the haptic planner.
 */
public sealed interface HapticDecision {
    /**
     * Play [pattern] now.
     */
    public data class Play(
        val pattern: HapticPattern,
    ) : HapticDecision

    /**
     * Skip feedback for [reason].
     */
    public data class Skip(
        val reason: String,
    ) : HapticDecision
}

/**
 * Plans haptic feedback with throttling, muting and intensity scaling.
 */
public class HapticPlanner(
    private val settings: HapticSettings = HapticSettings(),
) {
    private var lastPlayedAtMs: Long = Long.MIN_VALUE / 2
    private var lastEvent: HapticEvent? = null

    /**
     * Decide feedback for [event] at [nowMs]; critical events bypass throttling.
     */
    public fun plan(
        event: HapticEvent,
        nowMs: Long,
        patternName: String? = null,
    ): HapticDecision {
        if (!settings.enabled) return HapticDecision.Skip("disabled")
        if (event in settings.mutedEvents) return HapticDecision.Skip("muted")
        if (settings.intensity <= 0f) return HapticDecision.Skip("zero intensity")
        val critical = event == HapticEvent.ERROR || event == HapticEvent.DELETE
        if (!critical && nowMs - lastPlayedAtMs < settings.minIntervalMs && event == lastEvent) {
            return HapticDecision.Skip("throttled")
        }
        val base =
            when {
                patternName != null -> HapticCatalog.byName(patternName)
                else -> HapticCatalog.forEvent(event).firstOrNull()
            } ?: return HapticDecision.Skip("no pattern")
        var pattern = base.scaled(settings.intensity)
        if (settings.reducedMotion && !critical) {
            pattern =
                pattern.copy(
                    pulses =
                        pattern.pulses.take(1).map {
                            it.copy(amplitude = min(it.amplitude, 80))
                        },
                )
        }
        if (pattern.peakAmplitude == 0) return HapticDecision.Skip("silent after scaling")
        lastPlayedAtMs = nowMs
        lastEvent = event
        return HapticDecision.Play(pattern)
    }

    /**
     * Forget throttle state, for example when the editor regains focus.
     */
    public fun reset() {
        lastPlayedAtMs = Long.MIN_VALUE / 2
        lastEvent = null
    }
}

/**
 * Built-in haptic pattern catalog.
 */
public object HapticCatalog {
    /**
     * All built-in patterns.
     */
    public val patterns: List<HapticPattern> =
        listOf(
            HapticPattern(
                name = "selectionTick",
                event = HapticEvent.SELECT,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 12L, amplitude = 90, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "dragStart",
                event = HapticEvent.DRAG_START,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 18L, amplitude = 140, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "dragEnd",
                event = HapticEvent.DRAG_END,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 14L, amplitude = 110, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "snapGuide",
                event = HapticEvent.SNAP,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 10L, amplitude = 80, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "snapStrong",
                event = HapticEvent.SNAP,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 22L, amplitude = 170, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "resizeTick",
                event = HapticEvent.RESIZE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 8L, amplitude = 70, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "rotateDetent",
                event = HapticEvent.ROTATE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 16L, amplitude = 130, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "sheetDetent",
                event = HapticEvent.SHEET,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 20L, amplitude = 150, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "sheetDismiss",
                event = HapticEvent.SHEET,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 26L, amplitude = 120, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "longPress",
                event = HapticEvent.LONG_PRESS,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 30L, amplitude = 180, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "menuOpen",
                event = HapticEvent.MENU,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 16L, amplitude = 120, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "menuSelect",
                event = HapticEvent.MENU,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 12L, amplitude = 100, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "errorBuzz",
                event = HapticEvent.ERROR,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 60L, amplitude = 255, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "warningPulse",
                event = HapticEvent.WARNING,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 40L, amplitude = 200, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "successChime",
                event = HapticEvent.SUCCESS,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 24L, amplitude = 160, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "deleteConfirm",
                event = HapticEvent.DELETE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 34L, amplitude = 190, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "undoTick",
                event = HapticEvent.UNDO,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 14L, amplitude = 100, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "redoTick",
                event = HapticEvent.REDO,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 14L, amplitude = 100, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "zoomLimit",
                event = HapticEvent.ZOOM,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 18L, amplitude = 130, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "edgeHit",
                event = HapticEvent.EDGE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 12L, amplitude = 90, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "dropAccept",
                event = HapticEvent.DROP,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 22L, amplitude = 160, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "dropReject",
                event = HapticEvent.DROP,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 45L, amplitude = 220, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "reorderShift",
                event = HapticEvent.REORDER,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 10L, amplitude = 85, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "pinchStart",
                event = HapticEvent.PINCH,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 14L, amplitude = 110, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "doubleTapZoom",
                event = HapticEvent.ZOOM,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 16L, amplitude = 120, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "keyboardOpen",
                event = HapticEvent.KEYBOARD,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 10L, amplitude = 70, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "toggleOn",
                event = HapticEvent.TOGGLE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 14L, amplitude = 120, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "toggleOff",
                event = HapticEvent.TOGGLE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 14L, amplitude = 90, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "sliderStep",
                event = HapticEvent.SLIDER,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 6L, amplitude = 60, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "sliderEnd",
                event = HapticEvent.SLIDER,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 18L, amplitude = 140, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "tabSwitch",
                event = HapticEvent.NAVIGATION,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 12L, amplitude = 95, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "screenEnter",
                event = HapticEvent.NAVIGATION,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 18L, amplitude = 110, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "copyDone",
                event = HapticEvent.CLIPBOARD,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 16L, amplitude = 125, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "pasteDone",
                event = HapticEvent.CLIPBOARD,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 20L, amplitude = 135, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "saveDone",
                event = HapticEvent.SAVE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 24L, amplitude = 150, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "publishDone",
                event = HapticEvent.SAVE,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 36L, amplitude = 180, delayBeforeMs = 0L),
                    ),
            ),
            HapticPattern(
                name = "errorDouble",
                event = HapticEvent.ERROR,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 45L, amplitude = 255, delayBeforeMs = 0L),
                        HapticPulse(durationMs = 45L, amplitude = 255, delayBeforeMs = 60L),
                    ),
            ),
            HapticPattern(
                name = "successRise",
                event = HapticEvent.SUCCESS,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 18L, amplitude = 110, delayBeforeMs = 0L),
                        HapticPulse(durationMs = 18L, amplitude = 160, delayBeforeMs = 40L),
                        HapticPulse(durationMs = 28L, amplitude = 210, delayBeforeMs = 40L),
                    ),
            ),
            HapticPattern(
                name = "warningDouble",
                event = HapticEvent.WARNING,
                pulses =
                    listOf(
                        HapticPulse(durationMs = 35L, amplitude = 200, delayBeforeMs = 0L),
                        HapticPulse(durationMs = 35L, amplitude = 200, delayBeforeMs = 70L),
                    ),
            ),
        )

    /**
     * Pattern by [name], or null.
     */
    public fun byName(name: String): HapticPattern? = patterns.firstOrNull { it.name == name }

    /**
     * Patterns registered for [event], shortest first.
     */
    public fun forEvent(event: HapticEvent): List<HapticPattern> =
        patterns.filter { it.event == event }.sortedBy { it.totalMs }

    /**
     * Events without any pattern; empty for a complete catalog.
     */
    public fun uncoveredEvents(): List<HapticEvent> =
        HapticEvent.values().filter { event -> patterns.none { it.event == event } }

    /**
     * Strongest pattern in the catalog by peak amplitude then duration.
     */
    public fun strongest(): HapticPattern? =
        patterns.maxWithOrNull(compareBy<HapticPattern> { it.peakAmplitude }.thenBy { it.totalMs })
}

/**
 * One sampled pointer position.
 */
public data class PointerSample(
    val pointerId: Int,
    val position: TouchPoint,
    val timeMs: Long,
    val pressure: Float = 1f,
)

/**
 * Classified touch gesture.
 */
public sealed interface TouchGesture {
    /**
     * Quick tap at [position].
     */
    public data class Tap(
        val position: TouchPoint,
    ) : TouchGesture

    /**
     * Two taps close in time and space.
     */
    public data class DoubleTap(
        val position: TouchPoint,
    ) : TouchGesture

    /**
     * Press held beyond the long-press threshold.
     */
    public data class LongPress(
        val position: TouchPoint,
        val durationMs: Long,
    ) : TouchGesture

    /**
     * Drag ending with [totalDelta] and release [velocity] in dp per second.
     */
    public data class Drag(
        val totalDelta: TouchPoint,
        val velocity: TouchPoint,
    ) : TouchGesture

    /**
     * Fast directional swipe.
     */
    public data class Swipe(
        val edge: TouchEdge,
        val velocity: Float,
    ) : TouchGesture

    /**
     * Two-pointer pinch with scale factor and rotation in degrees.
     */
    public data class Pinch(
        val scaleFactor: Float,
        val rotationDegrees: Float,
        val focal: TouchPoint,
    ) : TouchGesture

    /**
     * Gesture that matched nothing.
     */
    public data object None : TouchGesture
}

/**
 * Gesture thresholds, aligned with Android touch slop conventions.
 */
public data class GestureConfig(
    val touchSlop: Float = 10f,
    val tapMaxDurationMs: Long = 250L,
    val doubleTapWindowMs: Long = 300L,
    val doubleTapSlop: Float = 40f,
    val longPressMs: Long = 450L,
    val swipeMinVelocity: Float = 700f,
    val swipeMinDistance: Float = 48f,
    val edgeSwipeWidth: Float = 24f,
)

/**
 * Classifies pointer sample streams into editor gestures.
 */
public object GestureClassifier {
    /**
     * Classify a single-pointer stream from down to up.
     */
    public fun classify(
        samples: List<PointerSample>,
        config: GestureConfig = GestureConfig(),
    ): TouchGesture {
        if (samples.size < 2) return TouchGesture.None
        val first = samples.first()
        val last = samples.last()
        val duration = last.timeMs - first.timeMs
        val delta = last.position - first.position
        val distance = delta.length()
        val maxExcursion = samples.maxOf { it.position.distanceTo(first.position) }
        if (maxExcursion <= config.touchSlop) {
            return when {
                duration >= config.longPressMs -> TouchGesture.LongPress(first.position, duration)
                duration <= config.tapMaxDurationMs -> TouchGesture.Tap(last.position)
                else -> TouchGesture.None
            }
        }
        val velocity = velocityOf(samples)
        val speed = velocity.length()
        if (speed >= config.swipeMinVelocity && distance >= config.swipeMinDistance) {
            val edge =
                if (abs(delta.x) >= abs(delta.y)) {
                    if (delta.x > 0f) TouchEdge.RIGHT else TouchEdge.LEFT
                } else {
                    if (delta.y > 0f) TouchEdge.BOTTOM else TouchEdge.TOP
                }
            return TouchGesture.Swipe(edge, speed)
        }
        return TouchGesture.Drag(delta, velocity)
    }

    /**
     * Whether two taps form a double tap.
     */
    public fun isDoubleTap(
        firstTap: TouchPoint,
        firstTimeMs: Long,
        secondTap: TouchPoint,
        secondTimeMs: Long,
        config: GestureConfig = GestureConfig(),
    ): Boolean {
        val dt = secondTimeMs - firstTimeMs
        return dt in 0..config.doubleTapWindowMs &&
            firstTap.distanceTo(secondTap) <= config.doubleTapSlop
    }

    /**
     * Release velocity in dp per second from the trailing samples.
     */
    public fun velocityOf(
        samples: List<PointerSample>,
        windowMs: Long = 100L,
    ): TouchPoint {
        if (samples.size < 2) return TouchPoint.Zero
        val last = samples.last()
        val start = samples.lastOrNull { last.timeMs - it.timeMs >= windowMs } ?: samples.first()
        val dt = (last.timeMs - start.timeMs).toFloat()
        if (dt <= 0f) return TouchPoint.Zero
        val delta = last.position - start.position
        return TouchPoint(delta.x * 1000f / dt, delta.y * 1000f / dt)
    }

    /**
     * Pinch scale, rotation and focal point between two pointer pairs.
     */
    public fun pinch(
        startA: TouchPoint,
        startB: TouchPoint,
        currentA: TouchPoint,
        currentB: TouchPoint,
    ): TouchGesture.Pinch {
        val startDistance = max(1f, startA.distanceTo(startB))
        val currentDistance = currentA.distanceTo(currentB)
        val startAngle = atan2(startB.y - startA.y, startB.x - startA.x)
        val currentAngle = atan2(currentB.y - currentA.y, currentB.x - currentA.x)
        var rotation = (currentAngle - startAngle) * 180f / 3.14159265f
        while (rotation > 180f) rotation -= 360f
        while (rotation < -180f) rotation += 360f
        return TouchGesture.Pinch(
            scaleFactor = currentDistance / startDistance,
            rotationDegrees = rotation,
            focal = TouchPoint((currentA.x + currentB.x) / 2f, (currentA.y + currentB.y) / 2f),
        )
    }

    /**
     * Edge a gesture started from, for edge-swipe navigation, or null.
     */
    public fun startingEdge(
        start: TouchPoint,
        bounds: TouchRect,
        config: GestureConfig = GestureConfig(),
    ): TouchEdge? =
        when {
            start.x - bounds.left <= config.edgeSwipeWidth -> TouchEdge.LEFT
            bounds.right - start.x <= config.edgeSwipeWidth -> TouchEdge.RIGHT
            start.y - bounds.top <= config.edgeSwipeWidth -> TouchEdge.TOP
            bounds.bottom - start.y <= config.edgeSwipeWidth -> TouchEdge.BOTTOM
            else -> null
        }

    /**
     * Whether movement has crossed touch slop and a drag should begin.
     */
    public fun dragStarted(
        start: TouchPoint,
        current: TouchPoint,
        config: GestureConfig = GestureConfig(),
    ): Boolean = start.distanceTo(current) > config.touchSlop

    /**
     * Dominant axis of a delta, for axis-locked dragging.
     */
    public fun dominantAxis(delta: TouchPoint): TouchEdge =
        if (abs(delta.x) >= abs(delta.y)) TouchEdge.RIGHT else TouchEdge.BOTTOM

    /**
     * Delta with the minor axis removed when it is below [ratio] of the major axis.
     */
    public fun axisLocked(
        delta: TouchPoint,
        ratio: Float = 0.35f,
    ): TouchPoint {
        val ax = abs(delta.x)
        val ay = abs(delta.y)
        return when {
            ax == 0f && ay == 0f -> delta
            ay <= ax * ratio -> TouchPoint(delta.x, 0f)
            ax <= ay * ratio -> TouchPoint(0f, delta.y)
            else -> delta
        }
    }
}

/**
 * Canvas viewport transform between screen and canvas coordinates.
 */
public data class ViewportTransform(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
) {
    /**
     * Screen point to canvas point.
     */
    public fun toCanvas(screen: TouchPoint): TouchPoint =
        TouchPoint((screen.x - offsetX) / scale, (screen.y - offsetY) / scale)

    /**
     * Canvas point to screen point.
     */
    public fun toScreen(canvas: TouchPoint): TouchPoint =
        TouchPoint(canvas.x * scale + offsetX, canvas.y * scale + offsetY)

    /**
     * Canvas rect to screen rect.
     */
    public fun toScreen(rect: TouchRect): TouchRect {
        val a = toScreen(TouchPoint(rect.left, rect.top))
        val b = toScreen(TouchPoint(rect.right, rect.bottom))
        return TouchRect(a.x, a.y, b.x, b.y)
    }

    /**
     * Zoom by [factor] keeping [focalScreen] anchored, scale clamped to range.
     */
    public fun zoomed(
        factor: Float,
        focalScreen: TouchPoint,
        minScale: Float = 0.1f,
        maxScale: Float = 8f,
    ): ViewportTransform {
        val newScale = (scale * factor).coerceIn(minScale, maxScale)
        val canvasFocal = toCanvas(focalScreen)
        return ViewportTransform(
            scale = newScale,
            offsetX = focalScreen.x - canvasFocal.x * newScale,
            offsetY = focalScreen.y - canvasFocal.y * newScale,
        )
    }

    /**
     * Pan by a screen-space delta.
     */
    public fun panned(delta: TouchPoint): ViewportTransform =
        copy(offsetX = offsetX + delta.x, offsetY = offsetY + delta.y)

    /**
     * Visible canvas rect for a screen [bounds].
     */
    public fun visibleCanvasRect(bounds: TouchRect): TouchRect {
        val a = toCanvas(TouchPoint(bounds.left, bounds.top))
        val b = toCanvas(TouchPoint(bounds.right, bounds.bottom))
        return TouchRect(a.x, a.y, b.x, b.y)
    }

    public companion object {
        /**
         * Transform fitting [content] inside [bounds] with [padding].
         */
        public fun fit(
            content: TouchRect,
            bounds: TouchRect,
            padding: Float = 24f,
        ): ViewportTransform {
            val availableWidth = max(1f, bounds.width - padding * 2f)
            val availableHeight = max(1f, bounds.height - padding * 2f)
            val scale =
                min(
                    availableWidth / max(1f, content.width),
                    availableHeight / max(1f, content.height),
                ).coerceIn(0.05f, 8f)
            val offsetX = bounds.center.x - content.center.x * scale
            val offsetY = bounds.center.y - content.center.y * scale
            return ViewportTransform(scale, offsetX, offsetY)
        }

        /**
         * Transform zooming to [selection] with [padding], never below 1x when it fits.
         */
        public fun zoomToSelection(
            selection: TouchRect,
            bounds: TouchRect,
            padding: Float = 48f,
        ): ViewportTransform {
            val fitted = fit(selection, bounds, padding)
            return if (fitted.scale < 1f && selection.width < bounds.width) {
                ViewportTransform(1f, bounds.center.x - selection.center.x, bounds.center.y - selection.center.y)
            } else {
                fitted
            }
        }
    }
}

/**
 * One snap guide line produced while dragging.
 */
public data class SnapGuide(
    val vertical: Boolean,
    val position: Float,
    val sourceId: MtId? = null,
)

/**
 * Result of snapping a dragged rect.
 */
public data class SnapResult(
    val rect: TouchRect,
    val guides: List<SnapGuide>,
    val snappedX: Boolean,
    val snappedY: Boolean,
)

/**
 * Snapping of dragged rects to grids and sibling edges and centers.
 */
public object SnapEngine {
    /**
     * Snap [moving] against [siblings] edges and centers within [threshold].
     */
    public fun snap(
        moving: TouchRect,
        siblings: List<Pair<MtId, TouchRect>>,
        threshold: Float = 6f,
        gridStep: Float = 0f,
    ): SnapResult {
        var dx = 0f
        var dy = 0f
        var bestX = threshold + 1f
        var bestY = threshold + 1f
        val guides = mutableListOf<SnapGuide>()
        val movingXs = listOf(moving.left, moving.center.x, moving.right)
        val movingYs = listOf(moving.top, moving.center.y, moving.bottom)
        for ((id, sibling) in siblings) {
            for (targetX in listOf(sibling.left, sibling.center.x, sibling.right)) {
                for (movingX in movingXs) {
                    val diff = targetX - movingX
                    if (abs(diff) < bestX) {
                        bestX = abs(diff)
                        dx = diff
                        guides.removeAll { it.vertical }
                        guides += SnapGuide(vertical = true, position = targetX, sourceId = id)
                    }
                }
            }
            for (targetY in listOf(sibling.top, sibling.center.y, sibling.bottom)) {
                for (movingY in movingYs) {
                    val diff = targetY - movingY
                    if (abs(diff) < bestY) {
                        bestY = abs(diff)
                        dy = diff
                        guides.removeAll { !it.vertical }
                        guides += SnapGuide(vertical = false, position = targetY, sourceId = id)
                    }
                }
            }
        }
        var snappedX = bestX <= threshold
        var snappedY = bestY <= threshold
        if (!snappedX && gridStep > 0f) {
            val gridDx = round(moving.left / gridStep) * gridStep - moving.left
            if (abs(gridDx) <= threshold) {
                dx = gridDx
                snappedX = true
            }
        }
        if (!snappedY && gridStep > 0f) {
            val gridDy = round(moving.top / gridStep) * gridStep - moving.top
            if (abs(gridDy) <= threshold) {
                dy = gridDy
                snappedY = true
            }
        }
        if (!snappedX) {
            dx = 0f
            guides.removeAll { it.vertical }
        }
        if (!snappedY) {
            dy = 0f
            guides.removeAll { !it.vertical }
        }
        return SnapResult(moving.offset(dx, dy), guides, snappedX, snappedY)
    }

    /**
     * Equal-spacing snap candidates between two siblings, for distribution guides.
     */
    public fun distributionGuides(siblings: List<TouchRect>): List<SnapGuide> {
        if (siblings.size < 2) return emptyList()
        val sorted = siblings.sortedBy { it.left }
        val guides = mutableListOf<SnapGuide>()
        for (i in 0 until sorted.size - 1) {
            val gapCenter = (sorted[i].right + sorted[i + 1].left) / 2f
            guides += SnapGuide(vertical = true, position = gapCenter)
        }
        return guides
    }
}

/**
 * One auditable touch target.
 */
public data class TouchTarget(
    val id: MtId,
    val rect: TouchRect,
    val label: String = "",
    val enabled: Boolean = true,
)

/**
 * Touch-target audit finding.
 */
public data class TouchTargetIssue(
    val targetId: MtId,
    val code: String,
    val message: String,
    val severity: String,
)

/**
 * Audits touch targets against the 48dp minimum and spacing guidance.
 */
public object TouchTargetAudit {
    /**
     * Minimum recommended touch target size in dp.
     */
    public const val MIN_TARGET_DP: Float = 48f

    /**
     * Minimum recommended spacing between targets in dp.
     */
    public const val MIN_SPACING_DP: Float = 8f

    /**
     * Audit [targets]; disabled targets are skipped.
     */
    public fun audit(targets: List<TouchTarget>): List<TouchTargetIssue> {
        val issues = mutableListOf<TouchTargetIssue>()
        val enabled = targets.filter { it.enabled }
        for (target in enabled) {
            if (target.rect.width < MIN_TARGET_DP || target.rect.height < MIN_TARGET_DP) {
                issues +=
                    TouchTargetIssue(
                        target.id,
                        "touch.tooSmall",
                        "Target " + target.label + " is " + target.rect.width.toInt() + "x" +
                            target.rect.height.toInt() + "dp, below 48dp",
                        "warning",
                    )
            }
            if (target.label.isBlank()) {
                issues +=
                    TouchTargetIssue(
                        target.id,
                        "touch.noLabel",
                        "Target has no accessibility label",
                        "error",
                    )
            }
        }
        for (i in enabled.indices) {
            for (j in i + 1 until enabled.size) {
                val a = enabled[i]
                val b = enabled[j]
                if (a.rect.overlaps(b.rect)) {
                    issues +=
                        TouchTargetIssue(
                            a.id,
                            "touch.overlap",
                            "Targets " + a.label + " and " + b.label + " overlap",
                            "error",
                        )
                } else {
                    val gap = rectGap(a.rect, b.rect)
                    if (gap < MIN_SPACING_DP) {
                        issues +=
                            TouchTargetIssue(
                                a.id,
                                "touch.tooClose",
                                "Targets " + a.label + " and " + b.label + " are closer than 8dp",
                                "warning",
                            )
                    }
                }
            }
        }
        return issues
    }

    /**
     * Gap between two non-overlapping rects.
     */
    public fun rectGap(
        a: TouchRect,
        b: TouchRect,
    ): Float {
        val dx = max(max(a.left - b.right, b.left - a.right), 0f)
        val dy = max(max(a.top - b.bottom, b.top - a.bottom), 0f)
        return hypot(dx, dy)
    }

    /**
     * Expand [rect] to the minimum target size around its center.
     */
    public fun expandedToMinimum(rect: TouchRect): TouchRect {
        val width = max(rect.width, MIN_TARGET_DP)
        val height = max(rect.height, MIN_TARGET_DP)
        return TouchRect.centered(rect.center, TouchSize(width, height))
    }

    /**
     * Reading order for touch exploration: rows top to bottom, left to right.
     */
    public fun explorationOrder(
        targets: List<TouchTarget>,
        rowTolerance: Float = 24f,
    ): List<TouchTarget> {
        val sorted = targets.sortedWith(compareBy<TouchTarget> { it.rect.top }.thenBy { it.rect.left })
        val rows = mutableListOf<MutableList<TouchTarget>>()
        for (target in sorted) {
            val row = rows.lastOrNull()
            if (row != null && abs(target.rect.top - row.first().rect.top) <= rowTolerance) {
                row += target
            } else {
                rows += mutableListOf(target)
            }
        }
        return rows.flatMap { row -> row.sortedBy { it.rect.left } }
    }

    /**
     * One-handed reachability score 0..100 for a target in [bounds]; bottom area scores best.
     */
    public fun reachability(
        target: TouchRect,
        bounds: TouchRect,
        rightHanded: Boolean = true,
    ): Int {
        if (bounds.height <= 0f || bounds.width <= 0f) return 0
        val vertical = (target.center.y - bounds.top) / bounds.height
        val horizontal = (target.center.x - bounds.left) / bounds.width
        val thumbX = if (rightHanded) 0.85f else 0.15f
        val distance =
            sqrt(
                (horizontal - thumbX) * (horizontal - thumbX) +
                    (vertical - 0.85f) * (vertical - 0.85f),
            )
        return ((1f - distance.coerceIn(0f, 1f)) * 100f).toInt()
    }
}

/**
 * Drag-and-drop session state.
 */
public enum class DragPhase { IDLE, ARMED, DRAGGING, DROPPED, CANCELLED }

/**
 * Drop target region during drag and drop.
 */
public data class DropTarget(
    val id: MtId,
    val rect: TouchRect,
    val acceptsKinds: Set<String> = emptySet(),
    val priority: Int = 0,
) {
    /**
     * Whether this target accepts a dragged [kind].
     */
    public fun accepts(kind: String): Boolean = acceptsKinds.isEmpty() || kind in acceptsKinds
}

/**
 * Pure drag-and-drop session model with auto-scroll and reorder math.
 */
public class DragSession(
    public val draggedId: MtId,
    public val draggedKind: String,
    public val startPosition: TouchPoint,
    public val ghostSize: TouchSize,
) {
    /**
     * Current phase.
     */
    public var phase: DragPhase = DragPhase.ARMED
        private set

    /**
     * Current pointer position.
     */
    public var position: TouchPoint = startPosition
        private set

    /**
     * Currently hovered drop target, if any.
     */
    public var hoveredTarget: DropTarget? = null
        private set

    /**
     * Move the drag; begins dragging once touch slop is crossed.
     */
    public fun moveTo(
        point: TouchPoint,
        targets: List<DropTarget>,
        config: GestureConfig = GestureConfig(),
    ): DragPhase {
        if (phase == DragPhase.DROPPED || phase == DragPhase.CANCELLED) return phase
        position = point
        if (phase == DragPhase.ARMED && GestureClassifier.dragStarted(startPosition, point, config)) {
            phase = DragPhase.DRAGGING
        }
        if (phase == DragPhase.DRAGGING) {
            hoveredTarget =
                targets
                    .filter { it.accepts(draggedKind) && it.rect.contains(point) && it.id != draggedId }
                    .maxWithOrNull(
                        compareBy<DropTarget> { it.priority }
                            .thenBy { -it.rect.area },
                    )
        }
        return phase
    }

    /**
     * Ghost rect following the pointer, clamped inside [bounds].
     */
    public fun ghostRect(bounds: TouchRect): TouchRect = TouchRect.centered(position, ghostSize).clampedInside(bounds)

    /**
     * Finish the drag; returns the drop target when dropped on one.
     */
    public fun drop(): DropTarget? {
        val target = if (phase == DragPhase.DRAGGING) hoveredTarget else null
        phase = if (target != null) DragPhase.DROPPED else DragPhase.CANCELLED
        return target
    }

    /**
     * Cancel the drag.
     */
    public fun cancel() {
        phase = DragPhase.CANCELLED
        hoveredTarget = null
    }

    public companion object {
        /**
         * Auto-scroll speed in dp per second near a container edge; 0 away from edges.
         */
        public fun autoScrollSpeed(
            position: TouchPoint,
            bounds: TouchRect,
            edgeWidth: Float = 56f,
            maxSpeed: Float = 900f,
        ): TouchPoint {
            fun axis(
                distanceToEdge: Float,
                sign: Float,
            ): Float {
                if (distanceToEdge >= edgeWidth) return 0f
                val factor = 1f - (distanceToEdge / edgeWidth).coerceIn(0f, 1f)
                return sign * maxSpeed * factor * factor
            }
            val x =
                when {
                    position.x - bounds.left < edgeWidth -> axis(position.x - bounds.left, -1f)
                    bounds.right - position.x < edgeWidth -> axis(bounds.right - position.x, 1f)
                    else -> 0f
                }
            val y =
                when {
                    position.y - bounds.top < edgeWidth -> axis(position.y - bounds.top, -1f)
                    bounds.bottom - position.y < edgeWidth -> axis(bounds.bottom - position.y, 1f)
                    else -> 0f
                }
            return TouchPoint(x, y)
        }

        /**
         * Insertion index in a vertical list for a pointer at [y].
         */
        public fun reorderIndex(
            itemRects: List<TouchRect>,
            y: Float,
            draggedIndex: Int,
        ): Int {
            var index = itemRects.count { y > it.center.y }
            if (draggedIndex in itemRects.indices && index > draggedIndex) index -= 1
            return index.coerceIn(0, max(0, itemRects.size - 1))
        }

        /**
         * Insertion index in a grid for a pointer at [point].
         */
        public fun gridInsertionIndex(
            itemRects: List<TouchRect>,
            point: TouchPoint,
        ): Int {
            if (itemRects.isEmpty()) return 0
            var best = 0
            var bestDistance = Float.MAX_VALUE
            itemRects.forEachIndexed { index, rect ->
                val distance = rect.distanceTo(point)
                if (distance < bestDistance) {
                    bestDistance = distance
                    best = index
                }
            }
            return if (point.x > itemRects[best].center.x) {
                min(best + 1, itemRects.size - 1)
            } else {
                best
            }
        }
    }
}

/**
 * Keyboard and safe-area aware layout helpers for the touch shell.
 */
public object TouchShellLayout {
    /**
     * Visible rect after insets and keyboard.
     */
    public fun visibleRect(
        bounds: TouchRect,
        insets: TouchInsets,
        keyboardHeight: Float,
    ): TouchRect {
        val inset = insets.applyTo(bounds)
        return TouchRect(inset.left, inset.top, inset.right, inset.bottom - keyboardHeight)
    }

    /**
     * Scroll offset needed to reveal [target] inside [visible], 0 when already visible.
     */
    public fun scrollOffsetToReveal(
        target: TouchRect,
        visible: TouchRect,
        margin: Float = 16f,
    ): Float =
        when {
            target.bottom + margin > visible.bottom -> target.bottom + margin - visible.bottom
            target.top - margin < visible.top -> target.top - margin - visible.top
            else -> 0f
        }

    /**
     * Placement for a long-press context menu anchored at [anchor], clamped to [bounds].
     */
    public fun contextMenuRect(
        anchor: TouchPoint,
        menuSize: TouchSize,
        bounds: TouchRect,
    ): TouchRect {
        val preferred =
            TouchRect.fromOrigin(
                TouchPoint(anchor.x - menuSize.width / 2f, anchor.y - menuSize.height - 12f),
                menuSize,
            )
        val flipped =
            if (preferred.top < bounds.top) {
                TouchRect.fromOrigin(
                    TouchPoint(anchor.x - menuSize.width / 2f, anchor.y + 12f),
                    menuSize,
                )
            } else {
                preferred
            }
        return flipped.clampedInside(bounds)
    }

    /**
     * Text selection handle positions for a selection rect.
     */
    public fun textHandles(selection: TouchRect): Pair<TouchPoint, TouchPoint> =
        TouchPoint(selection.left, selection.bottom) to TouchPoint(selection.right, selection.bottom)

    /**
     * Toolbar rect floating above [selection], flipping below near the top edge.
     */
    public fun floatingToolbarRect(
        selection: TouchRect,
        toolbarSize: TouchSize,
        bounds: TouchRect,
    ): TouchRect {
        val above =
            TouchRect.fromOrigin(
                TouchPoint(selection.center.x - toolbarSize.width / 2f, selection.top - toolbarSize.height - 12f),
                toolbarSize,
            )
        val placed =
            if (above.top < bounds.top) {
                TouchRect.fromOrigin(
                    TouchPoint(selection.center.x - toolbarSize.width / 2f, selection.bottom + 12f),
                    toolbarSize,
                )
            } else {
                above
            }
        return placed.clampedInside(bounds)
    }

    /**
     * Whether the layout should use a bottom sheet instead of a side panel.
     */
    public fun preferBottomSheet(
        widthDp: Float,
        heightDp: Float,
    ): Boolean = widthDp < 600f || heightDp > widthDp

    /**
     * Column count for a component palette grid at [widthDp].
     */
    public fun paletteColumns(
        widthDp: Float,
        cellMinWidth: Float = 88f,
    ): Int = max(2, (widthDp / cellMinWidth).toInt())

    /**
     * Canvas rect left after reserving sheet peek height at the bottom.
     */
    public fun canvasAboveSheet(
        bounds: TouchRect,
        sheetPeekHeight: Float,
    ): TouchRect = TouchRect(bounds.left, bounds.top, bounds.right, bounds.bottom - sheetPeekHeight)
}

/**
 * Stylus sample with pressure and tilt, for pen-aware editing.
 */
public data class StylusSample(
    val position: TouchPoint,
    val pressure: Float,
    val tiltDegrees: Float = 0f,
    val orientationDegrees: Float = 0f,
    val hovering: Boolean = false,
    val timeMs: Long = 0L,
) {
    /**
     * Normalized pressure clamped to 0..1.
     */
    val normalizedPressure: Float get() = pressure.coerceIn(0f, 1f)

    /**
     * Stroke width for a brush of [baseWidth] at this pressure.
     */
    public fun strokeWidth(
        baseWidth: Float,
        minFraction: Float = 0.2f,
    ): Float {
        val fraction = minFraction + (1f - minFraction) * normalizedPressure
        return baseWidth * fraction
    }

    /**
     * Whether the pen is close enough to show a hover preview.
     */
    public fun showsHoverPreview(): Boolean = hovering && normalizedPressure == 0f
}

/**
 * Palm rejection decisions for pen and touch input.
 */
public object PalmRejection {
    /**
     * Whether a touch should be ignored because a stylus is active nearby.
     */
    public fun shouldRejectTouch(
        stylusActive: Boolean,
        touchAreaDp: Float,
        millisSinceStylus: Long,
        stylusTimeoutMs: Long = 800L,
    ): Boolean {
        if (touchAreaDp > 900f) return true
        return stylusActive && millisSinceStylus < stylusTimeoutMs
    }

    /**
     * Whether a contact looks like a palm by size and shape.
     */
    public fun looksLikePalm(
        widthDp: Float,
        heightDp: Float,
        pressure: Float,
    ): Boolean {
        val area = widthDp * heightDp
        return area > 1600f || (area > 900f && pressure < 0.3f)
    }
}

/**
 * Least-squares velocity tracker over pointer samples.
 */
public class VelocityTracker(
    private val windowMs: Long = 100L,
) {
    private val samples = mutableListOf<PointerSample>()

    /**
     * Add a sample, dropping samples outside the window.
     */
    public fun add(sample: PointerSample) {
        samples += sample
        val cutoff = sample.timeMs - windowMs
        samples.removeAll { it.timeMs < cutoff }
    }

    /**
     * Current velocity in dp per second.
     */
    public fun velocity(): TouchPoint {
        if (samples.size < 2) return TouchPoint.Zero
        val first = samples.first()
        val last = samples.last()
        val dt = (last.timeMs - first.timeMs).toFloat()
        if (dt <= 0f) return TouchPoint.Zero
        val delta = last.position - first.position
        return TouchPoint(delta.x * 1000f / dt, delta.y * 1000f / dt)
    }

    /**
     * Speed in dp per second.
     */
    public fun speed(): Float = velocity().length()

    /**
     * Whether the pointer is moving fast enough to fling.
     */
    public fun isFlinging(threshold: Float = 700f): Boolean = speed() >= threshold

    /**
     * Clear all samples.
     */
    public fun reset() {
        samples.clear()
    }
}

/**
 * Stateful two-pointer transform gesture detector for canvas pinch and pan.
 */
public class TransformGestureDetector(
    private val minPinchDistance: Float = 24f,
) {
    private var startA: TouchPoint? = null
    private var startB: TouchPoint? = null
    private var lastFocal: TouchPoint? = null

    /**
     * Whether a transform gesture is in progress.
     */
    public val isActive: Boolean get() = startA != null && startB != null

    /**
     * Begin tracking two pointers.
     */
    public fun begin(
        a: TouchPoint,
        b: TouchPoint,
    ) {
        startA = a
        startB = b
        lastFocal = TouchPoint((a.x + b.x) / 2f, (a.y + b.y) / 2f)
    }

    /**
     * Update with new pointer positions; returns scale, rotation and focal
     * movement since the last update, or null when inactive or too close.
     */
    public fun update(
        a: TouchPoint,
        b: TouchPoint,
    ): TransformUpdate? {
        val initialA = startA ?: return null
        val initialB = startB ?: return null
        if (a.distanceTo(b) < minPinchDistance) return null
        val pinch = GestureClassifier.pinch(initialA, initialB, a, b)
        val focalDelta = pinch.focal - (lastFocal ?: pinch.focal)
        lastFocal = pinch.focal
        return TransformUpdate(
            totalScale = pinch.scaleFactor,
            totalRotationDegrees = pinch.rotationDegrees,
            focal = pinch.focal,
            focalDelta = focalDelta,
        )
    }

    /**
     * End the gesture.
     */
    public fun end() {
        startA = null
        startB = null
        lastFocal = null
    }
}

/**
 * One transform gesture update.
 */
public data class TransformUpdate(
    val totalScale: Float,
    val totalRotationDegrees: Float,
    val focal: TouchPoint,
    val focalDelta: TouchPoint,
) {
    /**
     * Apply this update to a viewport transform.
     */
    public fun applyTo(
        transform: ViewportTransform,
        baseScale: Float,
    ): ViewportTransform {
        val factor = if (baseScale == 0f) 1f else transform.scale / baseScale
        val scaled = transform.zoomed(totalScale / max(0.0001f, factor), focal)
        return scaled.panned(focalDelta)
    }
}

/**
 * Keyboard equivalents for grip operations, for accessibility parity.
 */
public object GripKeyboard {
    /**
     * Delta for an arrow key press; shift multiplies the step.
     */
    public fun nudgeDelta(
        key: String,
        shift: Boolean,
        step: Float = 1f,
    ): TouchPoint {
        val amount = if (shift) step * 10f else step
        return when (key) {
            "ArrowLeft" -> TouchPoint(-amount, 0f)
            "ArrowRight" -> TouchPoint(amount, 0f)
            "ArrowUp" -> TouchPoint(0f, -amount)
            "ArrowDown" -> TouchPoint(0f, amount)
            else -> TouchPoint.Zero
        }
    }

    /**
     * Resize a selection from the keyboard, anchored at its top-left.
     */
    public fun resizeByKeyboard(
        selection: TouchRect,
        key: String,
        shift: Boolean,
    ): TouchRect {
        val delta = nudgeDelta(key, shift)
        return GripLayout.applyDrag(selection, GripKind.RESIZE_SE, delta)
    }

    /**
     * Accessibility actions offered for a selection, in order.
     */
    public fun accessibilityActions(hasClipboard: Boolean): List<String> {
        val actions = mutableListOf("Move", "Resize", "Rotate", "Duplicate", "Delete")
        if (hasClipboard) actions += "Paste style"
        return actions
    }
}

/**
 * One-handed mode: shrink the shell towards the thumb corner.
 */
public data class OneHandedMode(
    val enabled: Boolean = false,
    val rightHanded: Boolean = true,
    val scale: Float = 0.72f,
) {
    /**
     * Transform a full-screen rect into the one-handed region.
     */
    public fun region(bounds: TouchRect): TouchRect {
        if (!enabled) return bounds
        val width = bounds.width * scale
        val height = bounds.height * scale
        val left = if (rightHanded) bounds.right - width else bounds.left
        return TouchRect(left, bounds.bottom - height, left + width, bounds.bottom)
    }

    /**
     * Whether a point stays reachable in one-handed mode.
     */
    public fun isReachable(
        point: TouchPoint,
        bounds: TouchRect,
    ): Boolean = region(bounds).contains(point)
}

/**
 * Double-tap zoom cycling through scale stops.
 */
public object DoubleTapZoom {
    /**
     * Scale stops cycled by repeated double taps.
     */
    public val stops: List<Float> = listOf(1f, 2f, 4f)

    /**
     * Next scale after [current]; wraps back to the first stop.
     */
    public fun nextScale(current: Float): Float {
        val next = stops.firstOrNull { it > current + 0.01f }
        return next ?: stops.first()
    }

    /**
     * Transform for a double tap at [focal].
     */
    public fun apply(
        transform: ViewportTransform,
        focal: TouchPoint,
    ): ViewportTransform {
        val target = nextScale(transform.scale)
        val factor = target / transform.scale
        return transform.zoomed(factor, focal)
    }
}

/**
 * Edge panel swipe-in model for navigation drawers.
 */
public data class EdgePanelState(
    val openFraction: Float = 0f,
    val panelWidth: Float = 300f,
) {
    /**
     * Whether the panel is fully open.
     */
    val isOpen: Boolean get() = openFraction >= 0.99f

    /**
     * Whether the panel is fully closed.
     */
    val isClosed: Boolean get() = openFraction <= 0.01f

    /**
     * Panel left offset for a left-edge drawer.
     */
    public fun leftOffset(): Float = -panelWidth * (1f - openFraction.coerceIn(0f, 1f))

    /**
     * Scrim alpha proportional to openness.
     */
    public fun scrimAlpha(maxAlpha: Float = 0.4f): Float = maxAlpha * openFraction.coerceIn(0f, 1f)

    /**
     * Release decision: open past half or on a fast opening fling.
     */
    public fun releaseTarget(velocityX: Float): Float =
        when {
            velocityX > 600f -> 1f
            velocityX < -600f -> 0f
            openFraction >= 0.5f -> 1f
            else -> 0f
        }

    /**
     * Fraction after dragging by [dx] from [startFraction].
     */
    public fun dragged(
        startFraction: Float,
        dx: Float,
    ): EdgePanelState = copy(openFraction = (startFraction + dx / panelWidth).coerceIn(0f, 1f))
}
