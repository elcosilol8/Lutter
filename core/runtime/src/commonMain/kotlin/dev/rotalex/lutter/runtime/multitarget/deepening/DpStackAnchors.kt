package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtAxis
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtLayoutDirection
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * Nine-point anchor inside a container, expressed as biases so
 * intermediate positions are representable.
 */
public data class DpAnchor(
    public val horizontalBias: Double,
    public val verticalBias: Double,
) {
    /**
     * Position of a child of [childSize] inside [container] when the
     * anchor points of child and container coincide.
     */
    public fun place(
        container: MtRect,
        childSize: MtSize,
    ): MtRect {
        val x = container.left + (container.width - childSize.width) * horizontalBias
        val y = container.top + (container.height - childSize.height) * verticalBias
        return MtRect.fromOffsetSize(MtOffset(x, y), childSize)
    }

    /**
     * Anchor point inside [rect] as an offset.
     */
    public fun pointIn(rect: MtRect): MtOffset =
        MtOffset(
            rect.left + rect.width * horizontalBias,
            rect.top + rect.height * verticalBias,
        )

    /**
     * Mirrored anchor for right-to-left layouts.
     */
    public fun mirrored(): DpAnchor = DpAnchor(1.0 - horizontalBias, verticalBias)

    /**
     * Interpolates between two anchors.
     */
    public fun lerpTo(
        other: DpAnchor,
        fraction: Double,
    ): DpAnchor =
        DpAnchor(
            DpMath.lerp(horizontalBias, other.horizontalBias, fraction),
            DpMath.lerp(verticalBias, other.verticalBias, fraction),
        )

    public companion object {
        /**
         * Top start corner.
         */
        public val TopStart: DpAnchor = DpAnchor(0.0, 0.0)

        /**
         * Top center edge.
         */
        public val TopCenter: DpAnchor = DpAnchor(0.5, 0.0)

        /**
         * Top end corner.
         */
        public val TopEnd: DpAnchor = DpAnchor(1.0, 0.0)

        /**
         * Center start edge.
         */
        public val CenterStart: DpAnchor = DpAnchor(0.0, 0.5)

        /**
         * Exact center.
         */
        public val Center: DpAnchor = DpAnchor(0.5, 0.5)

        /**
         * Center end edge.
         */
        public val CenterEnd: DpAnchor = DpAnchor(1.0, 0.5)

        /**
         * Bottom start corner.
         */
        public val BottomStart: DpAnchor = DpAnchor(0.0, 1.0)

        /**
         * Bottom center edge.
         */
        public val BottomCenter: DpAnchor = DpAnchor(0.5, 1.0)

        /**
         * Bottom end corner.
         */
        public val BottomEnd: DpAnchor = DpAnchor(1.0, 1.0)

        /**
         * Parses names like "topStart", "center", "bottom-end".
         */
        public fun parse(raw: String): DpAnchor? =
            when (
                raw
                    .trim()
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            ) {
                "topstart", "topleft" -> TopStart
                "topcenter" -> TopCenter
                "topend", "topright" -> TopEnd
                "centerstart", "centerleft" -> CenterStart
                "center" -> Center
                "centerend", "centerright" -> CenterEnd
                "bottomstart", "bottomleft" -> BottomStart
                "bottomcenter" -> BottomCenter
                "bottomend", "bottomright" -> BottomEnd
                else -> null
            }
    }
}

/**
 * One child of a stack: size specification, anchor, offsets, insets
 * for fill behavior, and z-order.
 */
public data class DpStackChild(
    public val id: String,
    public val size: MtSize,
    public val anchor: DpAnchor = DpAnchor.TopStart,
    public val offset: MtOffset = MtOffset.Zero,
    public val fillWidth: Boolean = false,
    public val fillHeight: Boolean = false,
    public val insets: MtInsets = MtInsets.Zero,
    public val zIndex: Int = 0,
    public val matchParentWidthFraction: Double? = null,
    public val matchParentHeightFraction: Double? = null,
)

/**
 * Placement of one stack child.
 */
public data class DpStackPlacement(
    public val id: String,
    public val rect: MtRect,
    public val zIndex: Int,
    public val clippedFraction: Double,
)

/**
 * Stack layout: children overlap, each anchored independently.
 * Supports fill with insets, fractional sizing, RTL mirroring of
 * start/end anchors, z-order sorting and clipping reports.
 */
public object DpStackSolver {
    /**
     * Places [children] inside [container]. Placements return in
     * paint order (ascending z, stable for ties).
     */
    public fun solve(
        children: List<DpStackChild>,
        container: MtRect,
        direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    ): List<DpStackPlacement> {
        val placements =
            children.map { child ->
                var width = child.size.width
                var height = child.size.height
                child.matchParentWidthFraction?.let { width = container.width * it }
                child.matchParentHeightFraction?.let { height = container.height * it }
                if (child.fillWidth) {
                    width = maxOf(0.0, container.width - child.insets.horizontal)
                }
                if (child.fillHeight) {
                    height = maxOf(0.0, container.height - child.insets.vertical)
                }
                val anchor =
                    if (direction == MtLayoutDirection.Rtl) {
                        child.anchor.mirrored()
                    } else {
                        child.anchor
                    }
                var rect = anchor.place(container, MtSize(width, height))
                val insetX =
                    when {
                        child.fillWidth -> container.left + child.insets.left
                        anchor.horizontalBias == 0.0 -> rect.left + child.insets.left
                        anchor.horizontalBias == 1.0 -> rect.left - child.insets.right
                        else -> rect.left
                    }
                val insetY =
                    when {
                        child.fillHeight -> container.top + child.insets.top
                        anchor.verticalBias == 0.0 -> rect.top + child.insets.top
                        anchor.verticalBias == 1.0 -> rect.top - child.insets.bottom
                        else -> rect.top
                    }
                rect =
                    MtRect.fromOffsetSize(
                        MtOffset(insetX + child.offset.x, insetY + child.offset.y),
                        MtSize(width, height),
                    )
                val visible = rect.intersect(container)
                val clipped =
                    if (rect.area == 0.0) {
                        0.0
                    } else {
                        1.0 - visible.area / rect.area
                    }
                DpStackPlacement(child.id, rect, child.zIndex, clipped.coerceIn(0.0, 1.0))
            }
        return placements.sortedBy { it.zIndex }
    }

    /**
     * Size a stack wants: the largest child on each axis, counting
     * insets for anchored children.
     */
    public fun intrinsicSize(children: List<DpStackChild>): MtSize {
        if (children.isEmpty()) return MtSize.Zero
        val width =
            children.maxOf {
                it.size.width + it.insets.horizontal + kotlin.math.abs(it.offset.x)
            }
        val height =
            children.maxOf {
                it.size.height + it.insets.vertical + kotlin.math.abs(it.offset.y)
            }
        return MtSize(width, height)
    }

    /**
     * Topmost placement containing [point], respecting paint order.
     */
    public fun hitTest(
        placements: List<DpStackPlacement>,
        point: MtOffset,
    ): DpStackPlacement? = placements.asReversed().firstOrNull { it.rect.contains(point) }
}

/**
 * Edge a positioned element attaches to.
 */
public enum class DpEdge {
    Top,
    Bottom,
    Start,
    End,
    CenterHorizontal,
    CenterVertical,
}

/**
 * Constraint-based positioning relative to a sibling or the parent,
 * in the spirit of ConstraintLayout chains and barriers but solved
 * as a small deterministic dependency graph.
 */
public data class DpAnchorConstraint(
    public val targetId: String?,
    public val targetEdge: DpEdge,
    public val margin: Double = 0.0,
    public val bias: Double = 0.0,
)

/**
 * One node in an anchor-constraint layout.
 */
public data class DpAnchoredNode(
    public val id: String,
    public val size: MtSize,
    public val horizontal: DpAnchorConstraint? = null,
    public val vertical: DpAnchorConstraint? = null,
    public val horizontalEnd: DpAnchorConstraint? = null,
    public val verticalEnd: DpAnchorConstraint? = null,
)

/**
 * Anchor constraint solver. Nodes may anchor their start edge, end
 * edge, or both (stretching or bias-positioning between anchors).
 * Dependencies resolve in topological order; cycles fall back to
 * parent origin and are reported.
 */
public object DpAnchorSolver {
    /**
     * Solve outcome with any dependency cycles detected.
     */
    public data class Result(
        public val rects: Map<String, MtRect>,
        public val cycles: List<String>,
    )

    /**
     * Solves [nodes] inside [parent].
     */
    public fun solve(
        nodes: List<DpAnchoredNode>,
        parent: MtRect,
    ): Result {
        val byId = nodes.associateBy { it.id }
        val resolved = mutableMapOf<String, MtRect>()
        val visiting = mutableSetOf<String>()
        val cycles = mutableListOf<String>()

        lateinit var resolveNode: (DpAnchoredNode) -> MtRect

        fun edgeCoordinate(
            constraint: DpAnchorConstraint,
            horizontal: Boolean,
        ): Double {
            val target = constraint.targetId?.let { byId[it] }
            val rect =
                if (target == null) {
                    parent
                } else {
                    resolveNode(target)
                }
            val base =
                when (constraint.targetEdge) {
                    DpEdge.Top -> rect.top
                    DpEdge.Bottom -> rect.bottom
                    DpEdge.Start -> rect.left
                    DpEdge.End -> rect.right
                    DpEdge.CenterHorizontal -> rect.center.x
                    DpEdge.CenterVertical -> rect.center.y
                }
            return base + constraint.margin
        }

        resolveNode = { node ->
            val cached = resolved[node.id]
            if (cached != null) {
                cached
            } else if (node.id in visiting) {
                if (node.id !in cycles) cycles += node.id
                MtRect.fromOffsetSize(parent.topLeft, node.size)
            } else {
                visiting += node.id
                var width = node.size.width
                var height = node.size.height
                val left: Double
                val startConstraint = node.horizontal
                val endConstraint = node.horizontalEnd
                when {
                    startConstraint != null && endConstraint != null -> {
                        val start = edgeCoordinate(startConstraint, true)
                        val end = edgeCoordinate(endConstraint, true)
                        val span = end - start
                        if (width >= span) {
                            width = maxOf(0.0, span)
                            left = start
                        } else {
                            left = start + (span - width) * startConstraint.bias.coerceIn(0.0, 1.0)
                        }
                    }

                    startConstraint != null -> {
                        left = edgeCoordinate(startConstraint, true)
                    }

                    endConstraint != null -> {
                        left = edgeCoordinate(endConstraint, true) - width
                    }

                    else -> {
                        left = parent.left
                    }
                }
                val top: Double
                val topConstraint = node.vertical
                val bottomConstraint = node.verticalEnd
                when {
                    topConstraint != null && bottomConstraint != null -> {
                        val start = edgeCoordinate(topConstraint, false)
                        val end = edgeCoordinate(bottomConstraint, false)
                        val span = end - start
                        if (height >= span) {
                            height = maxOf(0.0, span)
                            top = start
                        } else {
                            top = start + (span - height) * topConstraint.bias.coerceIn(0.0, 1.0)
                        }
                    }

                    topConstraint != null -> {
                        top = edgeCoordinate(topConstraint, false)
                    }

                    bottomConstraint != null -> {
                        top = edgeCoordinate(bottomConstraint, false) - height
                    }

                    else -> {
                        top = parent.top
                    }
                }
                val rect = MtRect.fromOffsetSize(MtOffset(left, top), MtSize(width, height))
                visiting -= node.id
                resolved[node.id] = rect
                rect
            }
        }

        for (node in nodes) resolveNode(node)
        return Result(resolved.toMap(), cycles)
    }

    /**
     * Barrier coordinate: the extreme edge among [rects] on [edge].
     */
    public fun barrier(
        rects: List<MtRect>,
        edge: DpEdge,
    ): Double {
        if (rects.isEmpty()) return 0.0
        return when (edge) {
            DpEdge.Top -> rects.minOf { it.top }
            DpEdge.Bottom -> rects.maxOf { it.bottom }
            DpEdge.Start -> rects.minOf { it.left }
            DpEdge.End -> rects.maxOf { it.right }
            DpEdge.CenterHorizontal -> rects.map { it.center.x }.average()
            DpEdge.CenterVertical -> rects.map { it.center.y }.average()
        }
    }

    /**
     * Guideline coordinate at [fraction] of the parent extent, or at
     * an absolute [offset] from the start when fraction is null.
     */
    public fun guideline(
        parent: MtRect,
        axis: MtAxis,
        fraction: Double? = null,
        offset: Double = 0.0,
    ): Double =
        if (axis == MtAxis.Horizontal) {
            parent.left + (fraction?.let { parent.width * it } ?: offset)
        } else {
            parent.top + (fraction?.let { parent.height * it } ?: offset)
        }
}

/**
 * Safe-area and window-inset handling: keeps content inside the
 * usable region while letting backgrounds bleed to the edges.
 */
public object DpSafeArea {
    /**
     * Content rect after applying [insets] and extra [padding].
     */
    public fun contentRect(
        window: MtRect,
        insets: MtInsets,
        padding: MtInsets = MtInsets.Zero,
    ): MtRect = window.deflate(insets + padding)

    /**
     * True when [rect] avoids every inset region of [window].
     */
    public fun isSafe(
        rect: MtRect,
        window: MtRect,
        insets: MtInsets,
    ): Boolean = contentRect(window, insets).contains(rect)

    /**
     * Moves [rect] the minimum distance to fit inside the safe area,
     * shrinking it only when it cannot fit at all.
     */
    public fun clampIntoSafe(
        rect: MtRect,
        window: MtRect,
        insets: MtInsets,
    ): MtRect {
        val safe = contentRect(window, insets)
        val width = minOf(rect.width, safe.width)
        val height = minOf(rect.height, safe.height)
        val left = rect.left.coerceIn(safe.left, maxOf(safe.left, safe.right - width))
        val top = rect.top.coerceIn(safe.top, maxOf(safe.top, safe.bottom - height))
        return MtRect.fromOffsetSize(MtOffset(left, top), MtSize(width, height))
    }

    /**
     * Insets needed so [rect] becomes safe inside [window].
     */
    public fun requiredInsets(
        rect: MtRect,
        window: MtRect,
    ): MtInsets =
        MtInsets(
            left = maxOf(0.0, window.left - rect.left),
            top = maxOf(0.0, window.top - rect.top),
            right = maxOf(0.0, rect.right - window.right),
            bottom = maxOf(0.0, rect.bottom - window.bottom),
        )

    /**
     * Merges inset sources by taking the maximum per edge (system
     * bars, cutout, keyboard).
     */
    public fun mergeMax(vararg sources: MtInsets): MtInsets {
        var result = MtInsets.Zero
        for (source in sources) {
            result =
                MtInsets(
                    left = maxOf(result.left, source.left),
                    top = maxOf(result.top, source.top),
                    right = maxOf(result.right, source.right),
                    bottom = maxOf(result.bottom, source.bottom),
                )
        }
        return result
    }

    /**
     * Keyboard-aware bottom inset: the overlap of the keyboard rect
     * with the window bottom.
     */
    public fun keyboardInset(
        window: MtRect,
        keyboard: MtRect?,
    ): Double {
        if (keyboard == null || keyboard.isEmpty) return 0.0
        return maxOf(0.0, window.bottom - keyboard.top)
            .coerceAtMost(window.height)
    }

    /**
     * Fraction of the window height the keyboard occupies.
     */
    public fun keyboardFraction(
        window: MtRect,
        keyboard: MtRect?,
    ): Double = if (window.height <= 0.0) 0.0 else keyboardInset(window, keyboard) / window.height
}

/**
 * Responsive breakpoint resolution over window width, with hysteresis
 * so resizing across a boundary does not oscillate layouts.
 */
public class DpBreakpointResolver(
    public val breakpoints: List<Pair<Double, String>>,
    public val hysteresis: Double = 8.0,
) {
    private var current: String? = null

    /**
     * Name for [width] without hysteresis (pure function).
     */
    public fun nameFor(width: Double): String {
        var result = breakpoints.firstOrNull()?.second ?: "default"
        for ((threshold, name) in breakpoints.sortedBy { it.first }) {
            if (width >= threshold) result = name
        }
        return result
    }

    /**
     * Name for [width] with hysteresis against the previous answer:
     * crossing upward needs threshold + hysteresis, crossing down
     * needs threshold - hysteresis.
     */
    public fun resolve(width: Double): String {
        val sorted = breakpoints.sortedBy { it.first }
        val previous = current
        if (previous == null) {
            current = nameFor(width)
            return current!!
        }
        val previousThreshold = sorted.lastOrNull { it.second == previous }?.first ?: 0.0
        val candidate = nameFor(width)
        if (candidate == previous) return previous
        val candidateThreshold = sorted.lastOrNull { it.second == candidate }?.first ?: 0.0
        val accepted =
            if (candidateThreshold > previousThreshold) {
                width >= candidateThreshold + hysteresis
            } else {
                width < previousThreshold - hysteresis
            }
        if (accepted) current = candidate
        return current!!
    }

    /**
     * Currently resolved name, if any width was resolved yet.
     */
    public val currentName: String? get() = current

    /**
     * Forgets hysteresis state.
     */
    public fun reset() {
        current = null
    }
}
