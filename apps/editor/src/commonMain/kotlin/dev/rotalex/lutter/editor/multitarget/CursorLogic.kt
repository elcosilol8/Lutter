package dev.rotalex.lutter.editor.multitarget

/** Cursor shapes the canvas can request. */
public enum class MtCursor {
    DEFAULT,
    POINTER,
    MOVE,
    GRAB,
    GRABBING,
    CROSSHAIR,
    TEXT,
    NS_RESIZE,
    EW_RESIZE,
    NESW_RESIZE,
    NWSE_RESIZE,
    ROW_RESIZE,
    COLUMN_RESIZE,
    NOT_ALLOWED,
}

/**
 * Cursor resolution for canvas hover (pending ideas 8 and 10 companion):
 * handles win over guides, guides over nodes, nodes over empty canvas,
 * and the active tool overrides everything while it is engaged.
 */
public object MtCursorLogic {
    /** Cursor for a resize handle. */
    public fun forHandle(handle: MtHandle): MtCursor =
        when (handle) {
            MtHandle.NORTH, MtHandle.SOUTH -> MtCursor.NS_RESIZE
            MtHandle.EAST, MtHandle.WEST -> MtCursor.EW_RESIZE
            MtHandle.NORTH_EAST, MtHandle.SOUTH_WEST -> MtCursor.NESW_RESIZE
            MtHandle.NORTH_WEST, MtHandle.SOUTH_EAST -> MtCursor.NWSE_RESIZE
        }

    /** Cursor for dragging a guide along its axis. */
    public fun forGuide(axis: MtAxis): MtCursor =
        if (axis == MtAxis.VERTICAL) {
            MtCursor.COLUMN_RESIZE
        } else {
            MtCursor.ROW_RESIZE
        }

    /**
     * Resolves the cursor from hover context in priority order: active
     * drag, tool, handle, rotation, guide, node kind, empty canvas.
     */
    public fun resolve(
        tool: MtTool,
        dragging: Boolean,
        panning: Boolean,
        handle: MtHandle?,
        overRotation: Boolean,
        guideAxis: MtAxis?,
        hoveredKind: String?,
        hoveredLocked: Boolean = false,
    ): MtCursor {
        if (panning) return MtCursor.GRABBING
        if (tool == MtTool.HAND) return MtCursor.GRAB
        if (tool == MtTool.FRAME || tool == MtTool.SHAPE) return MtCursor.CROSSHAIR
        if (tool == MtTool.TEXT) return MtCursor.TEXT
        if (tool == MtTool.GUIDE) return MtCursor.CROSSHAIR
        if (handle != null) return forHandle(handle)
        if (overRotation) return MtCursor.GRAB
        if (guideAxis != null) return forGuide(guideAxis)
        if (hoveredLocked) return MtCursor.NOT_ALLOWED
        return when (hoveredKind) {
            null -> {
                MtCursor.DEFAULT
            }

            "Text", "TextField" -> {
                MtCursor.TEXT
            }

            "Button", "Chip", "Fab", "Switch", "Checkbox", "Slider" -> {
                MtCursor.POINTER
            }

            else -> {
                if (dragging) MtCursor.MOVE else MtCursor.DEFAULT
            }
        }
    }
}

/**
 * Ruler guide dragging: pulling from a ruler creates a guide that follows
 * the pointer, snaps to grid and node edges, and deletes itself when
 * dropped back onto the ruler.
 */
public data class MtGuideDrag(
    val axis: MtAxis,
    val position: Double,
    val fromRuler: Boolean,
    val existingId: String? = null,
) {
    /** True when the drop point is back over the ruler strip. */
    public fun droppedOnRuler(
        pointerScreen: MtPoint,
        rulerThickness: Double = 20.0,
    ): Boolean =
        if (axis == MtAxis.VERTICAL) {
            pointerScreen.y < rulerThickness
        } else {
            pointerScreen.x < rulerThickness
        }

    /**
     * Updates the drag position from a canvas pointer, snapping through
     * the snap engine when lines or grid are provided.
     */
    public fun update(
        pointerCanvas: MtPoint,
        snapLines: List<MtSnapLine> = emptyList(),
        grid: MtGridConfig? = null,
        snapThresholdCanvas: Double = 0.0,
    ): MtGuideDrag {
        val raw = if (axis == MtAxis.VERTICAL) pointerCanvas.x else pointerCanvas.y
        if (snapThresholdCanvas <= 0.0) return copy(position = raw)
        val (snapped, _) =
            MtSnapEngine.snapEdge(
                raw,
                axis,
                snapLines,
                grid,
                snapThresholdCanvas,
            )
        return copy(position = snapped)
    }

    /** Applies the finished drag to a guide set. */
    public fun finish(
        guides: MtGuideSet,
        pointerScreen: MtPoint,
        newId: String,
    ): MtGuideSet {
        if (droppedOnRuler(pointerScreen)) {
            return if (existingId != null) guides.remove(existingId) else guides
        }
        return if (existingId != null) {
            guides.move(existingId, position)
        } else {
            guides.add(MtGuide(newId, axis, position))
        }
    }
}

/**
 * Zoom marquee: dragging a rectangle with the zoom tool fits that region
 * into the view; a plain click zooms one step, alt-click zooms out.
 */
public object MtZoomMarquee {
    /** Viewport after a zoom marquee drag in screen coordinates. */
    public fun applyDrag(
        viewport: MtViewport,
        dragStartScreen: MtPoint,
        dragEndScreen: MtPoint,
        viewSize: MtSize,
    ): MtViewport {
        val screenRect = MtRect.fromCorners(dragStartScreen, dragEndScreen)
        if (screenRect.width < 8.0 || screenRect.height < 8.0) {
            return viewport.zoomStep(1, dragEndScreen)
        }
        val canvasRect = viewport.screenToCanvas(screenRect)
        return viewport.zoomToFit(
            canvasRect,
            viewSize,
            padding = 0.0,
            allowUpscale = true,
        )
    }

    /** Viewport after a zoom tool click. */
    public fun applyClick(
        viewport: MtViewport,
        pointScreen: MtPoint,
        zoomOut: Boolean,
    ): MtViewport = viewport.zoomStep(if (zoomOut) -1 else 1, pointScreen)
}

/**
 * Scrollbar geometry for the canvas when content exceeds the view:
 * thumb size and position per axis, and the inverse mapping for dragging
 * the thumb.
 */
public data class MtScrollbar(
    val axis: MtAxis,
    val trackLength: Double,
    val thumbStart: Double,
    val thumbLength: Double,
    val visible: Boolean,
) {
    /** Canvas offset for a thumb dragged to [thumbStart]. */
    public fun offsetForThumb(
        thumbStart: Double,
        contentLength: Double,
        scale: Double,
    ): Double {
        val travel = trackLength - thumbLength
        if (travel <= 0.0) return 0.0
        val fraction = (thumbStart / travel).coerceIn(0.0, 1.0)
        val viewLength = trackLength
        val maxOffset = contentLength * scale - viewLength
        return -fraction * maxOffset
    }

    public companion object {
        public const val MIN_THUMB: Double = 32.0

        /**
         * Scrollbar for one axis. [contentStart] and [contentLength] are
         * canvas units, [offset] the viewport offset, [viewLength] the
         * track length in screen pixels.
         */
        public fun compute(
            axis: MtAxis,
            contentStart: Double,
            contentLength: Double,
            offset: Double,
            scale: Double,
            viewLength: Double,
        ): MtScrollbar {
            val contentScreen = contentLength * scale
            if (contentScreen <= viewLength) {
                return MtScrollbar(axis, viewLength, 0.0, viewLength, false)
            }
            val thumbLength =
                maxOf(
                    MIN_THUMB,
                    viewLength * viewLength / contentScreen,
                )
            val visibleStart = -offset - contentStart * scale
            val fraction =
                (visibleStart / (contentScreen - viewLength))
                    .coerceIn(0.0, 1.0)
            val rawThumbStart = fraction * (viewLength - thumbLength)
            val thumbStart = if (rawThumbStart == 0.0) 0.0 else rawThumbStart
            return MtScrollbar(axis, viewLength, thumbStart, thumbLength, true)
        }
    }
}
