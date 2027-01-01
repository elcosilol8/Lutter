package dev.rotalex.lutter.editing.multitarget.deepening

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * Canvas viewport state: pan offset and zoom, with coordinate conversion
 * between screen pixels and canvas coordinates.
 */
public data class EdViewport(
    val panX: Double = 0.0,
    val panY: Double = 0.0,
    val zoom: Double = 1.0,
) {
    init {
        require(zoom > 0.0) { "zoom must be positive" }
    }

    /**
     * Screen point to canvas point.
     */
    public fun toCanvas(screen: EdPoint): EdPoint = EdPoint((screen.x - panX) / zoom, (screen.y - panY) / zoom)

    /**
     * Canvas point to screen point.
     */
    public fun toScreen(canvas: EdPoint): EdPoint = EdPoint(canvas.x * zoom + panX, canvas.y * zoom + panY)

    /**
     * Canvas rectangle to screen rectangle.
     */
    public fun toScreen(rect: EdRect): EdRect =
        EdRect(
            rect.left * zoom + panX,
            rect.top * zoom + panY,
            rect.width * zoom,
            rect.height * zoom,
        )

    /**
     * Visible canvas region for a screen of [screenSize].
     */
    public fun visibleCanvasRect(screenSize: EdSize): EdRect {
        val topLeft = toCanvas(EdPoint.ZERO)
        return EdRect(
            topLeft.x,
            topLeft.y,
            screenSize.width / zoom,
            screenSize.height / zoom,
        )
    }

    /**
     * Viewport panned by a screen-space delta.
     */
    public fun pannedBy(
        dx: Double,
        dy: Double,
    ): EdViewport = copy(panX = panX + dx, panY = panY + dy)

    /**
     * Viewport zoomed to [newZoom] keeping the canvas point under
     * [screenFocal] stationary, the pinch and wheel zoom contract.
     */
    public fun zoomedAt(
        newZoom: Double,
        screenFocal: EdPoint,
    ): EdViewport {
        val clamped = newZoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        val canvasFocal = toCanvas(screenFocal)
        return EdViewport(
            panX = screenFocal.x - canvasFocal.x * clamped,
            panY = screenFocal.y - canvasFocal.y * clamped,
            zoom = clamped,
        )
    }

    /**
     * Viewport zoomed by a multiplicative factor at [screenFocal].
     */
    public fun zoomedBy(
        factor: Double,
        screenFocal: EdPoint,
    ): EdViewport = zoomedAt(zoom * factor, screenFocal)

    /**
     * Next preset zoom level above the current zoom.
     */
    public fun zoomIn(screenFocal: EdPoint): EdViewport {
        val next = ZOOM_LEVELS.firstOrNull { it > zoom + 0.001 } ?: MAX_ZOOM
        return zoomedAt(next, screenFocal)
    }

    /**
     * Next preset zoom level below the current zoom.
     */
    public fun zoomOut(screenFocal: EdPoint): EdViewport {
        val next = ZOOM_LEVELS.lastOrNull { it < zoom - 0.001 } ?: MIN_ZOOM
        return zoomedAt(next, screenFocal)
    }

    /**
     * Viewport fitting [content] into [screenSize] with [padding], never
     * zooming past [maxZoom] so small content stays readable.
     */
    public fun fit(
        content: EdRect,
        screenSize: EdSize,
        padding: Double = 32.0,
        maxZoom: Double = 2.0,
    ): EdViewport {
        if (content.isEmpty || screenSize.isEmpty) return this
        val availableWidth = max(1.0, screenSize.width - padding * 2)
        val availableHeight = max(1.0, screenSize.height - padding * 2)
        val fitZoom =
            min(
                availableWidth / content.width,
                availableHeight / content.height,
            ).coerceIn(MIN_ZOOM, maxZoom)
        return EdViewport(
            panX =
                (screenSize.width - content.width * fitZoom) / 2.0 -
                    content.left * fitZoom,
            panY =
                (screenSize.height - content.height * fitZoom) / 2.0 -
                    content.top * fitZoom,
            zoom = fitZoom,
        )
    }

    /**
     * Viewport centering [canvasPoint] on screen at the current zoom.
     */
    public fun centeredOn(
        canvasPoint: EdPoint,
        screenSize: EdSize,
    ): EdViewport =
        copy(
            panX = screenSize.width / 2.0 - canvasPoint.x * zoom,
            panY = screenSize.height / 2.0 - canvasPoint.y * zoom,
        )

    /**
     * Zoom as a percentage label such as 150%.
     */
    public fun zoomLabel(): String = round(zoom * 100.0).toInt().toString() + "%"

    /**
     * Screen-space size of one canvas pixel at this zoom.
     */
    val pixelScale: Double get() = zoom

    /**
     * Canvas-space size of a screen-space tolerance, for hit testing that
     * feels constant at every zoom.
     */
    public fun canvasTolerance(screenPixels: Double): Double = screenPixels / zoom

    public companion object {
        /**
         * Minimum zoom: five percent.
         */
        public const val MIN_ZOOM: Double = 0.05

        /**
         * Maximum zoom: sixteen hundred percent.
         */
        public const val MAX_ZOOM: Double = 16.0

        /**
         * Preset zoom levels for step zooming.
         */
        public val ZOOM_LEVELS: List<Double> =
            listOf(
                0.05,
                0.1,
                0.25,
                0.5,
                0.75,
                1.0,
                1.25,
                1.5,
                2.0,
                3.0,
                4.0,
                6.0,
                8.0,
                12.0,
                16.0,
            )

        /**
         * Identity viewport.
         */
        public val IDENTITY: EdViewport = EdViewport()
    }
}

/**
 * Ruler tick generation that adapts spacing to zoom so labels never crowd.
 */
public object EdRulers {
    private val niceSteps = listOf(1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0, 1000.0)

    /**
     * Tick step in canvas units for [zoom], keeping ticks at least
     * [minScreenSpacing] screen pixels apart.
     */
    public fun tickStep(
        zoom: Double,
        minScreenSpacing: Double = 50.0,
    ): Double {
        for (step in niceSteps) {
            if (step * zoom >= minScreenSpacing) return step
        }
        return niceSteps.last()
    }

    /**
     * Minor tick step: one fifth of the major step.
     */
    public fun minorTickStep(zoom: Double): Double = tickStep(zoom) / 5.0

    /**
     * Major tick positions covering [range] at [zoom].
     */
    public fun ticks(
        rangeStart: Double,
        rangeEnd: Double,
        zoom: Double,
    ): List<Double> {
        val step = tickStep(zoom)
        val first = ceil(rangeStart / step) * step
        val result = mutableListOf<Double>()
        var position = first
        while (position <= rangeEnd) {
            result.add(position)
            position += step
        }
        return result
    }

    /**
     * Tick label, trimmed of trailing zeros.
     */
    public fun label(position: Double): String {
        val asLong = position.toLong()
        return if (asLong.toDouble() == position) {
            asLong.toString()
        } else {
            (round(position * 10.0) / 10.0).toString()
        }
    }

    /**
     * Grid line positions for a background grid of [gridSize] covering the
     * visible rect, capped to [maxLines] per axis by doubling the step.
     */
    public fun gridLines(
        visible: EdRect,
        gridSize: Double,
        maxLines: Int = 200,
    ): Pair<List<Double>, List<Double>> {
        if (gridSize <= 0.0) return emptyList<Double>() to emptyList()
        var step = gridSize
        while (visible.width / step > maxLines || visible.height / step > maxLines) {
            step *= 2.0
        }
        val vertical = mutableListOf<Double>()
        var x = ceil(visible.left / step) * step
        while (x <= visible.right) {
            vertical.add(x)
            x += step
        }
        val horizontal = mutableListOf<Double>()
        var y = ceil(visible.top / step) * step
        while (y <= visible.bottom) {
            horizontal.add(y)
            y += step
        }
        return vertical to horizontal
    }
}

/**
 * Minimap geometry: content scaled into a thumbnail with a viewport frame.
 */
public object EdMinimap {
    /**
     * Scale fitting [content] into [thumbnail] with padding.
     */
    public fun scale(
        content: EdRect,
        thumbnail: EdSize,
        padding: Double = 4.0,
    ): Double {
        if (content.isEmpty || thumbnail.isEmpty) return 1.0
        return min(
            max(1.0, thumbnail.width - padding * 2) / content.width,
            max(1.0, thumbnail.height - padding * 2) / content.height,
        )
    }

    /**
     * Content rectangle drawn inside the thumbnail, centered.
     */
    public fun contentRect(
        content: EdRect,
        thumbnail: EdSize,
        padding: Double = 4.0,
    ): EdRect {
        val scale = scale(content, thumbnail, padding)
        val width = content.width * scale
        val height = content.height * scale
        return EdRect(
            (thumbnail.width - width) / 2.0,
            (thumbnail.height - height) / 2.0,
            width,
            height,
        )
    }

    /**
     * Viewport frame rectangle inside the thumbnail.
     */
    public fun viewportFrame(
        content: EdRect,
        visible: EdRect,
        thumbnail: EdSize,
        padding: Double = 4.0,
    ): EdRect {
        val scale = scale(content, thumbnail, padding)
        val drawn = contentRect(content, thumbnail, padding)
        val left = drawn.left + (visible.left - content.left) * scale
        val top = drawn.top + (visible.top - content.top) * scale
        return EdRect(
            left.coerceIn(0.0, thumbnail.width),
            top.coerceIn(0.0, thumbnail.height),
            min(visible.width * scale, thumbnail.width),
            min(visible.height * scale, thumbnail.height),
        )
    }

    /**
     * Canvas point corresponding to a thumbnail click, for click-to-jump.
     */
    public fun canvasPointAt(
        thumbnailPoint: EdPoint,
        content: EdRect,
        thumbnail: EdSize,
        padding: Double = 4.0,
    ): EdPoint {
        val scale = scale(content, thumbnail, padding)
        val drawn = contentRect(content, thumbnail, padding)
        return EdPoint(
            content.left + (thumbnailPoint.x - drawn.left) / scale,
            content.top + (thumbnailPoint.y - drawn.top) / scale,
        )
    }
}

/**
 * Scroll and zoom physics for the canvas surface.
 */
public object EdCanvasPhysics {
    /**
     * Exponential zoom from wheel delta: each notch multiplies by a fixed
     * factor, so zoom speed feels constant at every level.
     */
    public fun wheelZoomFactor(
        deltaY: Double,
        sensitivity: Double = 0.0015,
    ): Double = expApprox(-deltaY * sensitivity)

    private fun expApprox(value: Double): Double {
        val clamped = value.coerceIn(-2.0, 2.0)
        var result = 1.0
        var term = 1.0
        for (n in 1..12) {
            term *= clamped / n
            result += term
        }
        return result
    }

    /**
     * Animated zoom interpolation in log space, so equal time steps give
     * equal zoom ratios.
     */
    public fun interpolateZoom(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double {
        val t = fraction.coerceIn(0.0, 1.0)
        val eased = 1.0 - (1.0 - t) * (1.0 - t)
        return from * (to / from).pow(eased)
    }

    /**
     * Animated pan interpolation with ease-out.
     */
    public fun interpolatePan(
        from: EdPoint,
        to: EdPoint,
        fraction: Double,
    ): EdPoint {
        val t = fraction.coerceIn(0.0, 1.0)
        val eased = 1.0 - (1.0 - t) * (1.0 - t) * (1.0 - t)
        return from.lerp(to, eased)
    }

    /**
     * Number of animation frames for a zoom transition at [fps].
     */
    public fun transitionFrames(
        durationMs: Long = 240L,
        fps: Int = 60,
    ): Int = max(1, (durationMs * fps / 1000L).toInt())

    /**
     * True when two zooms are close enough to skip animation.
     */
    public fun zoomClose(
        first: Double,
        second: Double,
    ): Boolean = abs(ln(first / second)) < 0.01

    /**
     * Clamps pan so content cannot be lost: at least [margin] screen
     * pixels of content stay visible.
     */
    public fun clampPan(
        viewport: EdViewport,
        content: EdRect,
        screenSize: EdSize,
        margin: Double = 64.0,
    ): EdViewport {
        val drawn = viewport.toScreen(content)
        var panX = viewport.panX
        var panY = viewport.panY
        if (drawn.right < margin) panX += margin - drawn.right
        if (drawn.left > screenSize.width - margin) {
            panX -= drawn.left - (screenSize.width - margin)
        }
        if (drawn.bottom < margin) panY += margin - drawn.bottom
        if (drawn.top > screenSize.height - margin) {
            panY -= drawn.top - (screenSize.height - margin)
        }
        return viewport.copy(panX = panX, panY = panY)
    }

    /**
     * Floor of a value to a grid step, for tile alignment.
     */
    public fun floorTo(
        value: Double,
        step: Double,
    ): Double = if (step <= 0.0) value else floor(value / step) * step

    /**
     * Ceiling of a value to a grid step.
     */
    public fun ceilTo(
        value: Double,
        step: Double,
    ): Double = if (step <= 0.0) value else ceil(value / step) * step
}
