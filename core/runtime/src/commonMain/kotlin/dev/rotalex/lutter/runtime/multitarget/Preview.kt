package dev.rotalex.lutter.runtime.multitarget

import kotlin.math.max
import kotlin.math.min

/**
 * Headless preview renderers for the display list: SVG export
 * for documentation and golden images, and an ASCII canvas for
 * terminal previews and snapshot tests. Both are pure functions of
 * the display list.
 *
 * Exports a display list as a standalone SVG document.
 */
public object MtSvgExporter {
    /**
     * Renders [displayList] into SVG sized to its bounds.
     *     Text uses a generic sans family; images reference their src.
     */
    public fun export(
        displayList: MtDisplayList,
        background: MtColor? = null,
    ): String {
        val bounds = displayList.bounds
        val out = StringBuilder()
        out.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"")
        out.append(formatMtNumber(bounds.width)).append("\" height=\"")
        out.append(formatMtNumber(bounds.height)).append("\" viewBox=\"")
        out.append(formatMtNumber(bounds.left)).append(' ')
        out.append(formatMtNumber(bounds.top)).append(' ')
        out.append(formatMtNumber(bounds.width)).append(' ')
        out.append(formatMtNumber(bounds.height)).append("\">\n")
        if (background != null) {
            out.append("<rect x=\"").append(formatMtNumber(bounds.left))
            out.append("\" y=\"").append(formatMtNumber(bounds.top))
            out.append("\" width=\"").append(formatMtNumber(bounds.width))
            out.append("\" height=\"").append(formatMtNumber(bounds.height))
            out.append("\" fill=\"").append(cssColor(background)).append("\"/>\n")
        }
        val clipStack = mutableListOf<String>()
        var clipCounter = 0
        var opacityDepth = 0
        for (command in displayList.commands) {
            when (command) {
                is MtPaintCommand.FillRect -> {
                    out.append("<rect x=\"").append(n(command.rect.left))
                    out.append("\" y=\"").append(n(command.rect.top))
                    out.append("\" width=\"").append(n(command.rect.width))
                    out.append("\" height=\"").append(n(command.rect.height))
                    if (command.cornerRadius > 0.0) {
                        val radius =
                            min(
                                command.cornerRadius,
                                min(command.rect.width, command.rect.height) / 2.0,
                            )
                        out.append("\" rx=\"").append(n(radius))
                    }
                    out.append("\" fill=\"").append(cssColor(command.color))
                    out.append("\" fill-opacity=\"").append(opacity(command.color))
                    out.append("\"/>\n")
                }

                is MtPaintCommand.StrokeRect -> {
                    out.append("<rect x=\"").append(n(command.rect.left))
                    out.append("\" y=\"").append(n(command.rect.top))
                    out.append("\" width=\"").append(n(command.rect.width))
                    out.append("\" height=\"").append(n(command.rect.height))
                    if (command.cornerRadius > 0.0) {
                        out.append("\" rx=\"").append(n(command.cornerRadius))
                    }
                    out.append("\" fill=\"none\" stroke=\"").append(cssColor(command.color))
                    out.append("\" stroke-width=\"").append(n(command.strokeWidth))
                    out.append("\"/>\n")
                }

                is MtPaintCommand.FillCircle -> {
                    out.append("<circle cx=\"").append(n(command.center.x))
                    out.append("\" cy=\"").append(n(command.center.y))
                    out.append("\" r=\"").append(n(command.radius))
                    out.append("\" fill=\"").append(cssColor(command.color))
                    out.append("\"/>\n")
                }

                is MtPaintCommand.StrokeCircle -> {
                    out.append("<circle cx=\"").append(n(command.center.x))
                    out.append("\" cy=\"").append(n(command.center.y))
                    out.append("\" r=\"").append(n(command.radius))
                    out.append("\" fill=\"none\" stroke=\"").append(cssColor(command.color))
                    out.append("\" stroke-width=\"").append(n(command.strokeWidth))
                    out.append("\"/>\n")
                }

                is MtPaintCommand.Line -> {
                    out.append("<line x1=\"").append(n(command.from.x))
                    out.append("\" y1=\"").append(n(command.from.y))
                    out.append("\" x2=\"").append(n(command.to.x))
                    out.append("\" y2=\"").append(n(command.to.y))
                    out.append("\" stroke=\"").append(cssColor(command.color))
                    out.append("\" stroke-width=\"").append(n(command.strokeWidth))
                    out.append("\"/>\n")
                }

                is MtPaintCommand.DrawText -> {
                    out.append("<text x=\"").append(n(command.origin.x))
                    out.append("\" y=\"").append(n(command.origin.y))
                    out.append("\" font-family=\"sans-serif\" font-size=\"")
                    out.append(n(command.style.fontSize))
                    out.append("\" font-weight=\"").append(weightNumber(command.style.weight))
                    out.append("\" fill=\"").append(cssColor(command.color))
                    out.append("\">").append(escapeXml(command.text)).append("</text>\n")
                }

                is MtPaintCommand.DrawImage -> {
                    out.append("<image href=\"").append(escapeXml(command.src))
                    out.append("\" x=\"").append(n(command.rect.left))
                    out.append("\" y=\"").append(n(command.rect.top))
                    out.append("\" width=\"").append(n(command.rect.width))
                    out.append("\" height=\"").append(n(command.rect.height))
                    out.append("\" preserveAspectRatio=\"")
                    out.append(
                        when (command.contentScale) {
                            MtContentScale.Crop -> "xMidYMid slice"
                            MtContentScale.Fit, MtContentScale.Inside -> "xMidYMid meet"
                            else -> "none"
                        },
                    )
                    out.append("\"/>\n")
                }

                is MtPaintCommand.DrawIcon -> {
                    out.append("<g data-icon=\"").append(escapeXml(command.name))
                    out.append("\"><rect x=\"").append(n(command.rect.left))
                    out.append("\" y=\"").append(n(command.rect.top))
                    out.append("\" width=\"").append(n(command.rect.width))
                    out.append("\" height=\"").append(n(command.rect.height))
                    out.append("\" fill=\"").append(cssColor(command.color))
                    out.append("\" fill-opacity=\"0.25\"/></g>\n")
                }

                is MtPaintCommand.Shadow -> {
                    out.append("<rect x=\"").append(n(command.rect.left))
                    out.append("\" y=\"").append(n(command.rect.top + command.elevation / 2.0))
                    out.append("\" width=\"").append(n(command.rect.width))
                    out.append("\" height=\"").append(n(command.rect.height))
                    out.append("\" rx=\"").append(n(command.cornerRadius))
                    out.append("\" fill=\"").append(cssColor(command.color))
                    out.append("\" fill-opacity=\"")
                    out.append(formatMtNumberFixed(0.08 + command.elevation * 0.015, 3))
                    out.append("\"/>\n")
                }

                is MtPaintCommand.PushClip -> {
                    clipCounter++
                    val id = "clip" + clipCounter
                    clipStack += id
                    out.append("<clipPath id=\"").append(id).append("\">")
                    out.append("<rect x=\"").append(n(command.rect.left))
                    out.append("\" y=\"").append(n(command.rect.top))
                    out.append("\" width=\"").append(n(command.rect.width))
                    out.append("\" height=\"").append(n(command.rect.height))
                    out.append("\"/></clipPath>\n")
                    out.append("<g clip-path=\"url(#").append(id).append(")\">\n")
                }

                MtPaintCommand.PopClip -> {
                    if (clipStack.isNotEmpty()) {
                        clipStack.removeAt(clipStack.size - 1)
                        out.append("</g>\n")
                    }
                }

                is MtPaintCommand.PushOpacity -> {
                    opacityDepth++
                    out.append("<g opacity=\"")
                    out.append(formatMtNumberFixed(command.opacity, 3))
                    out.append("\">\n")
                }

                MtPaintCommand.PopOpacity -> {
                    if (opacityDepth > 0) {
                        opacityDepth--
                        out.append("</g>\n")
                    }
                }

                is MtPaintCommand.Arc -> {
                    out.append(arcPath(command))
                }

                is MtPaintCommand.Polyline -> {
                    out.append("<polyline points=\"")
                    out.append(
                        command.points.joinToString(" ") {
                            n(it.x) + "," + n(it.y)
                        },
                    )
                    out.append("\" fill=\"none\" stroke=\"").append(cssColor(command.color))
                    out.append("\" stroke-width=\"").append(n(command.strokeWidth))
                    out.append("\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/>\n")
                }
            }
        }
        while (clipStack.isNotEmpty()) {
            clipStack.removeAt(clipStack.size - 1)
            out.append("</g>\n")
        }
        while (opacityDepth > 0) {
            opacityDepth--
            out.append("</g>\n")
        }
        out.append("</svg>")
        return out.toString()
    }

    private fun arcPath(command: MtPaintCommand.Arc): String {
        val rect = command.rect
        val radiusX = rect.width / 2.0
        val radiusY = rect.height / 2.0
        val center = rect.center

        fun point(degrees: Double): MtOffset {
            val radians = degrees * kotlin.math.PI / 180.0
            return MtOffset(
                center.x + radiusX * kotlin.math.cos(radians),
                center.y + radiusY * kotlin.math.sin(radians),
            )
        }
        val start = point(command.startDegrees)
        val end = point(command.startDegrees + command.sweepDegrees)
        val largeArc = if (kotlin.math.abs(command.sweepDegrees) > 180.0) 1 else 0
        val sweepFlag = if (command.sweepDegrees >= 0.0) 1 else 0
        return "<path d=\"M " + n(start.x) + " " + n(start.y) +
            " A " + n(radiusX) + " " + n(radiusY) + " 0 " + largeArc + " " + sweepFlag +
            " " + n(end.x) + " " + n(end.y) +
            "\" fill=\"none\" stroke=\"" + cssColor(command.color) +
            "\" stroke-width=\"" + n(command.strokeWidth) + "\"/>\n"
    }

    private fun n(value: Double): String = formatMtNumberFixed(value, 2)

    private fun cssColor(color: MtColor): String =
        "#" + color.red.toString(16).padStart(2, '0') +
            color.green.toString(16).padStart(2, '0') +
            color.blue.toString(16).padStart(2, '0')

    private fun opacity(color: MtColor): String = formatMtNumberFixed(color.alpha / 255.0, 3)

    private fun weightNumber(weight: MtFontWeight): Int =
        when (weight) {
            MtFontWeight.Thin -> 100
            MtFontWeight.Light -> 300
            MtFontWeight.Regular -> 400
            MtFontWeight.Medium -> 500
            MtFontWeight.SemiBold -> 600
            MtFontWeight.Bold -> 700
            MtFontWeight.ExtraBold -> 800
            MtFontWeight.Black -> 900
        }

    private fun escapeXml(text: String): String =
        text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}

/**
 * ASCII rendering of a placed tree for terminal previews.
 * Each node draws its border and kind label into a character grid
 * scaled from viewport units.
 */
public class MtAsciiRenderer(
    public val columns: Int = 72,
    public val rows: Int = 36,
) {
    /**
     * Renders [root] into a text grid.
     */
    public fun render(root: MtPlacedNode): String {
        val grid = Array(rows) { CharArray(columns) { ' ' } }
        val bounds = root.rect
        if (bounds.width <= 0.0 || bounds.height <= 0.0) return ""

        fun cellX(x: Double): Int =
            (((x - bounds.left) / bounds.width) * (columns - 1))
                .toInt()
                .coerceIn(0, columns - 1)

        fun cellY(y: Double): Int =
            (((y - bounds.top) / bounds.height) * (rows - 1))
                .toInt()
                .coerceIn(0, rows - 1)
        val labels = mutableListOf<Triple<Int, Int, String>>()

        fun drawNode(placed: MtPlacedNode) {
            if (!placed.node.visible) return
            val x1 = cellX(placed.rect.left)
            val x2 = cellX(max(placed.rect.left, placed.rect.right - 0.01))
            val y1 = cellY(placed.rect.top)
            val y2 = cellY(max(placed.rect.top, placed.rect.bottom - 0.01))
            if (x2 > x1 && y2 > y1) {
                for (x in x1..x2) {
                    grid[y1][x] = '-'
                    grid[y2][x] = '-'
                }
                for (y in y1..y2) {
                    grid[y][x1] = '|'
                    grid[y][x2] = '|'
                }
                grid[y1][x1] = '+'
                grid[y1][x2] = '+'
                grid[y2][x1] = '+'
                grid[y2][x2] = '+'
                labels += Triple(x1, y1, placed.kind)
            }
            for (child in placed.children) drawNode(child)
        }
        drawNode(root)
        for ((labelX, labelY, label) in labels.asReversed()) {
            var lx = labelX + 1
            for (char in label) {
                if (lx >= columns - 1) break
                grid[labelY][lx] = char
                lx++
            }
        }
        return grid.joinToString("\n") { String(it).trimEnd() }
    }
}

/**
 * Adaptive helpers: pick values by window width class and
 * apply breakpoint prop overrides before layout.
 */
public object MtAdaptive {
    /**
     * Picks a value for the width class of [width].
     */
    public fun <T> byWidth(
        width: Double,
        compact: T,
        medium: T = compact,
        expanded: T = medium,
        large: T = expanded,
    ): T =
        when (MtWindowClasses.widthClass(width)) {
            MtWindowWidthClass.Compact -> compact
            MtWindowWidthClass.Medium -> medium
            MtWindowWidthClass.Expanded -> expanded
            MtWindowWidthClass.Large, MtWindowWidthClass.ExtraLarge -> large
        }

    /**
     * Content max width for readable line length at a
     *     viewport width; full width on compact screens.
     */
    public fun contentMaxWidth(width: Double): Double =
        byWidth(
            width,
            compact = width,
            medium = min(width, 720.0),
            expanded = min(width, 960.0),
            large = min(width, 1200.0),
        )

    /**
     * Horizontal page padding for a viewport width.
     */
    public fun pagePadding(width: Double): Double =
        byWidth(
            width,
            compact = 16.0,
            medium = 24.0,
            expanded = 32.0,
            large = 48.0,
        )

    /**
     * Applies breakpoint overrides stored in props named like
     *     padding@medium or columns@expanded for the current width.
     *     Wider breakpoints win over narrower ones.
     */
    public fun applyBreakpointProps(
        node: MtResolvedNode,
        width: Double,
    ): MtResolvedNode {
        val order = listOf("compact", "medium", "expanded", "large")
        val active =
            when (MtWindowClasses.widthClass(width)) {
                MtWindowWidthClass.Compact -> 0
                MtWindowWidthClass.Medium -> 1
                MtWindowWidthClass.Expanded -> 2
                MtWindowWidthClass.Large, MtWindowWidthClass.ExtraLarge -> 3
            }
        var result = node
        for (level in 0..active) {
            val suffix = "@" + order[level]
            val overrides =
                node.props.entries
                    .filter { it.key.endsWith(suffix) }
                    .associate { it.key.removeSuffix(suffix) to it.value }
            if (overrides.isNotEmpty()) {
                result = result.copy(props = result.props + overrides)
            }
        }
        val children = result.children.map { applyBreakpointProps(it, width) }
        return if (children == result.children) result else result.copy(children = children)
    }

    /**
     * Suggested navigation pattern for a viewport width.
     */
    public fun navigationPattern(width: Double): String =
        byWidth(
            width,
            compact = "bottomBar",
            medium = "rail",
            expanded = "rail",
            large = "drawer",
        )

    /**
     * True when the viewport is landscape.
     */
    public fun isLandscape(viewport: MtSize): Boolean = viewport.width > viewport.height

    /**
     * Scale factor for text on very small or large screens,
     *     clamped so layouts stay sane.
     */
    public fun textScale(viewport: MtSize): Double {
        val base = min(viewport.width, viewport.height)
        return (base / 390.0).coerceIn(0.85, 1.3)
    }
}
