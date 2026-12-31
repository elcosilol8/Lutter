package dev.rotalex.lutter.runtime.multitarget

import kotlin.math.max
import kotlin.math.min

/**
 * Display list generation: the placed tree plus theme becomes
 * a flat list of paint commands any host can execute on canvas, DOM
 * or a native view layer. Interaction state layers for pressed,
 * hovered and focused nodes are baked in here.
 *
 * One paint operation. Commands execute in list order.
 */
public sealed interface MtPaintCommand {
    /**
     * Fills a rectangle, optionally rounded.
     */
    public data class FillRect(
        public val rect: MtRect,
        public val color: MtColor,
        public val cornerRadius: Double = 0.0,
    ) : MtPaintCommand

    /**
     * Strokes a rectangle outline.
     */
    public data class StrokeRect(
        public val rect: MtRect,
        public val color: MtColor,
        public val strokeWidth: Double = 1.0,
        public val cornerRadius: Double = 0.0,
    ) : MtPaintCommand

    /**
     * Fills a circle.
     */
    public data class FillCircle(
        public val center: MtOffset,
        public val radius: Double,
        public val color: MtColor,
    ) : MtPaintCommand

    /**
     * Strokes a circle outline.
     */
    public data class StrokeCircle(
        public val center: MtOffset,
        public val radius: Double,
        public val color: MtColor,
        public val strokeWidth: Double = 1.0,
    ) : MtPaintCommand

    /**
     * Draws a straight line.
     */
    public data class Line(
        public val from: MtOffset,
        public val to: MtOffset,
        public val color: MtColor,
        public val strokeWidth: Double = 1.0,
    ) : MtPaintCommand

    /**
     * Draws one line of text at a baseline origin.
     */
    public data class DrawText(
        public val text: String,
        public val origin: MtOffset,
        public val style: MtTextStyle,
        public val color: MtColor,
        public val maxWidth: Double = MT_UNBOUNDED,
    ) : MtPaintCommand

    /**
     * Draws an image source into a rectangle.
     */
    public data class DrawImage(
        public val src: String,
        public val rect: MtRect,
        public val contentScale: MtContentScale = MtContentScale.Crop,
        public val cornerRadius: Double = 0.0,
    ) : MtPaintCommand

    /**
     * Draws a named icon into a rectangle.
     */
    public data class DrawIcon(
        public val name: String,
        public val rect: MtRect,
        public val color: MtColor,
    ) : MtPaintCommand

    /**
     * Drop shadow under a rounded rectangle.
     */
    public data class Shadow(
        public val rect: MtRect,
        public val cornerRadius: Double,
        public val elevation: Double,
        public val color: MtColor,
    ) : MtPaintCommand

    /**
     * Pushes a clip rectangle; pairs with PopClip.
     */
    public data class PushClip(
        public val rect: MtRect,
        public val cornerRadius: Double = 0.0,
    ) : MtPaintCommand

    /**
     * Pops the last clip.
     */
    public data object PopClip : MtPaintCommand

    /**
     * Pushes a group opacity; pairs with PopOpacity.
     */
    public data class PushOpacity(
        public val opacity: Double,
    ) : MtPaintCommand

    /**
     * Pops the last group opacity.
     */
    public data object PopOpacity : MtPaintCommand

    /**
     * Arc stroke for circular progress and rings.
     */
    public data class Arc(
        public val rect: MtRect,
        public val startDegrees: Double,
        public val sweepDegrees: Double,
        public val color: MtColor,
        public val strokeWidth: Double = 4.0,
    ) : MtPaintCommand

    /**
     * Polyline path, used for check marks and sparklines.
     */
    public data class Polyline(
        public val points: List<MtOffset>,
        public val color: MtColor,
        public val strokeWidth: Double = 2.0,
        public val closed: Boolean = false,
    ) : MtPaintCommand
}

/**
 * A generated display list with summary statistics.
 */
public data class MtDisplayList(
    public val commands: List<MtPaintCommand>,
    public val bounds: MtRect,
) {
    /**
     * Command count by type name, for profiling.
     */
    public fun stats(): Map<String, Int> = commands.groupingBy { it::class.simpleName ?: "Unknown" }.eachCount()

    /**
     * Stable text form for golden tests. Colors print as hex,
     *     coordinates rounded to two decimals.
     */
    public fun dump(): String {
        fun n(value: Double): String = formatMtNumberFixed(value, 2)

        fun r(rect: MtRect): String =
            "[" + n(rect.left) + "," + n(rect.top) + " " + n(rect.width) + "x" + n(rect.height) + "]"
        return commands.joinToString("\n") { command ->
            when (command) {
                is MtPaintCommand.FillRect -> {
                    "FillRect " + r(command.rect) + " " + command.color.toHex() +
                        " r=" + n(command.cornerRadius)
                }

                is MtPaintCommand.StrokeRect -> {
                    "StrokeRect " + r(command.rect) + " " + command.color.toHex() +
                        " w=" + n(command.strokeWidth)
                }

                is MtPaintCommand.FillCircle -> {
                    "FillCircle " + n(command.center.x) + "," + n(command.center.y) +
                        " r=" + n(command.radius) + " " + command.color.toHex()
                }

                is MtPaintCommand.StrokeCircle -> {
                    "StrokeCircle " + n(command.center.x) + "," + n(command.center.y) +
                        " r=" + n(command.radius) + " " + command.color.toHex()
                }

                is MtPaintCommand.Line -> {
                    "Line " + n(command.from.x) + "," + n(command.from.y) + "->" +
                        n(command.to.x) + "," + n(command.to.y) + " " + command.color.toHex()
                }

                is MtPaintCommand.DrawText -> {
                    "Text \"" + command.text + "\" " + n(command.origin.x) + "," +
                        n(command.origin.y) + " " + n(command.style.fontSize) + "sp " +
                        command.color.toHex()
                }

                is MtPaintCommand.DrawImage -> {
                    "Image " + command.src + " " + r(command.rect)
                }

                is MtPaintCommand.DrawIcon -> {
                    "Icon " + command.name + " " + r(command.rect) + " " + command.color.toHex()
                }

                is MtPaintCommand.Shadow -> {
                    "Shadow " + r(command.rect) + " e=" + n(command.elevation)
                }

                is MtPaintCommand.PushClip -> {
                    "PushClip " + r(command.rect)
                }

                MtPaintCommand.PopClip -> {
                    "PopClip"
                }

                is MtPaintCommand.PushOpacity -> {
                    "PushOpacity " + n(command.opacity)
                }

                MtPaintCommand.PopOpacity -> {
                    "PopOpacity"
                }

                is MtPaintCommand.Arc -> {
                    "Arc " + r(command.rect) + " " + n(command.startDegrees) +
                        "+" + n(command.sweepDegrees) + " " + command.color.toHex()
                }

                is MtPaintCommand.Polyline -> {
                    "Polyline " + command.points.size + "pts " + command.color.toHex()
                }
            }
        }
    }
}

/**
 * Interaction state that affects painting: which node is
 * pressed, hovered or focused, and the current time for progress
 * animation.
 */
public data class MtInteractionState(
    public val pressedId: String? = null,
    public val hoveredId: String? = null,
    public val focusedId: String? = null,
    public val timeMs: Long = 0L,
)

/**
 * Builds display lists from placed trees. Colors resolve
 * through the theme; per-kind painters draw controls the way the
 * supported targets do, so previews match generated code.
 */
public class MtPainter(
    public val theme: MtThemeResolver,
    public val textLayouter: MtTextLayouter = MtTextLayouter(),
    public val interaction: MtInteractionState = MtInteractionState(),
) {
    /**
     * Paints [root] into a display list.
     */
    public fun paint(root: MtPlacedNode): MtDisplayList {
        val commands = mutableListOf<MtPaintCommand>()
        paintNode(root, commands, inheritedOpacity = 1.0)
        return MtDisplayList(commands, root.rect)
    }

    private fun backgroundOf(node: MtResolvedNode): MtColor? {
        val raw = node.prop("background") ?: return null
        return theme.color(raw, MtColor.Transparent)
    }

    private fun foregroundOf(
        node: MtResolvedNode,
        fallbackToken: String,
    ): MtColor {
        val raw = node.prop("color")
        if (raw != null) return theme.color(raw, theme.tokenColor(fallbackToken, MtColor.Black))
        return theme.tokenColor(fallbackToken, MtColor.Black)
    }

    private fun cornerRadiusOf(node: MtResolvedNode): Double {
        if (node.hasProp("cornerRadius")) return node.number("cornerRadius")
        return when (node.kind) {
            "Button", "Chip" -> 999.0
            "Card", "Dialog" -> theme.tokenNumber("shape.medium", 12.0)
            "TextField" -> theme.tokenNumber("shape.extraSmall", 4.0)
            "Fab" -> theme.tokenNumber("shape.large", 16.0)
            "Image" -> theme.tokenNumber("shape.small", 8.0)
            else -> 0.0
        }
    }

    private fun paintNode(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
        inheritedOpacity: Double,
    ) {
        val node = placed.node
        if (!node.visible) return
        val opacity =
            inheritedOpacity * node.opacity *
                if (node.enabled) 1.0 else 0.38
        val pushedOpacity = opacity < 0.999
        if (pushedOpacity) out += MtPaintCommand.PushOpacity(opacity)
        paintSelf(placed, out)
        val clip =
            node.kind == "Scroll" ||
                node.kind == "List" ||
                node.kind == "Grid" ||
                node.bool("clip")
        if (clip) {
            out += MtPaintCommand.PushClip(placed.rect, cornerRadiusOf(node))
        }
        for (child in placed.children) {
            paintNode(child, out, opacity)
        }
        if (clip) out += MtPaintCommand.PopClip
        paintOverlay(placed, out)
        if (pushedOpacity) out += MtPaintCommand.PopOpacity
    }

    private fun paintSelf(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val elevation = node.number("elevation", defaultElevation(node))
        if (elevation > 0.0) {
            out +=
                MtPaintCommand.Shadow(
                    rect = rect,
                    cornerRadius = cornerRadiusOf(node),
                    elevation = elevation,
                    color = theme.tokenColor("color.shadow", MtColor.Black).withOpacity(0.25),
                )
        }
        val background = backgroundOf(node) ?: defaultBackground(node)
        if (background != null && background.alpha > 0) {
            out += MtPaintCommand.FillRect(rect, background, cornerRadiusOf(node))
        }
        stateLayer(placed, out)
        when (node.kind) {
            "Text" -> {
                paintText(placed, out, foregroundOf(node, "color.onSurface"))
            }

            "Button", "Chip", "Fab" -> {
                paintButtonContent(placed, out)
            }

            "Image" -> {
                out +=
                    MtPaintCommand.DrawImage(
                        src = node.text("src"),
                        rect = rect,
                        contentScale = MtContentScale.parse(node.text("contentScale"), MtContentScale.Crop),
                        cornerRadius = cornerRadiusOf(node),
                    )
            }

            "Icon" -> {
                out +=
                    MtPaintCommand.DrawIcon(
                        name = node.text("icon").ifEmpty { node.text("src") },
                        rect = rect,
                        color = foregroundOf(node, "color.onSurface"),
                    )
            }

            "Avatar" -> {
                paintAvatar(placed, out)
            }

            "Divider" -> {
                paintDivider(placed, out)
            }

            "Switch" -> {
                paintSwitch(placed, out)
            }

            "Checkbox" -> {
                paintCheckbox(placed, out)
            }

            "Slider" -> {
                paintSlider(placed, out)
            }

            "Progress" -> {
                paintProgress(placed, out)
            }

            "TextField" -> {
                paintTextField(placed, out)
            }

            "Badge" -> {
                paintBadge(placed, out)
            }

            "TopBar" -> {
                paintBarText(placed, out)
            }

            "ListItem" -> {
                paintListItem(placed, out)
            }

            else -> {
                Unit
            }
        }
        val borderWidth = node.number("borderWidth", 0.0)
        if (borderWidth > 0.0) {
            out +=
                MtPaintCommand.StrokeRect(
                    rect = rect,
                    color =
                        theme.color(
                            node.prop("borderColor"),
                            theme.tokenColor("color.outline", MtColor.Black),
                        ),
                    strokeWidth = borderWidth,
                    cornerRadius = cornerRadiusOf(node),
                )
        }
    }

    private fun defaultElevation(node: MtResolvedNode): Double =
        when (node.kind) {
            "Card" -> 1.0
            "Fab" -> 6.0
            "Dialog" -> 6.0
            "TopBar" -> 0.0
            "Button" -> if (node.text("variant") == "elevated") 1.0 else 0.0
            else -> 0.0
        }

    private fun defaultBackground(node: MtResolvedNode): MtColor? =
        when (node.kind) {
            "Scaffold" -> {
                theme.tokenColor("color.background", MtColor.White)
            }

            "Card" -> {
                theme.tokenColor("color.surface", MtColor.White)
            }

            "Dialog" -> {
                theme.tokenColor("color.surface", MtColor.White)
            }

            "TopBar" -> {
                theme.tokenColor("color.surface", MtColor.White)
            }

            "BottomBar" -> {
                theme.tokenColor("color.surfaceVariant", MtColor.White)
            }

            "Button" -> {
                when (node.text("variant")) {
                    "outlined", "text" -> null
                    "tonal" -> theme.tokenColor("color.secondaryContainer", MtColor.White)
                    else -> theme.tokenColor("color.primary", MtColor.Black)
                }
            }

            "Chip" -> {
                if (node.bool("selected")) {
                    theme.tokenColor("color.secondaryContainer", MtColor.White)
                } else {
                    null
                }
            }

            "Fab" -> {
                theme.tokenColor("color.primaryContainer", MtColor.White)
            }

            "TextField" -> {
                theme.tokenColor("color.surfaceVariant", MtColor.White)
            }

            "Badge" -> {
                theme.tokenColor("color.error", MtColor.Black)
            }

            "Avatar" -> {
                theme.tokenColor("color.primaryContainer", MtColor.White)
            }

            else -> {
                null
            }
        }

    private fun stateLayer(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        if (!node.spec.interactive || !node.enabled) return
        val alpha =
            when (placed.id.value) {
                interaction.pressedId -> 0.12
                interaction.hoveredId -> 0.08
                interaction.focusedId -> 0.10
                else -> return
            }
        val base = foregroundOf(node, "color.onSurface")
        out +=
            MtPaintCommand.FillRect(
                placed.rect,
                base.withOpacity(alpha),
                cornerRadiusOf(node),
            )
    }

    private fun paintOverlay(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        if (interaction.focusedId == placed.id.value && node.spec.interactive) {
            out +=
                MtPaintCommand.StrokeRect(
                    rect = placed.rect.inflate(2.0),
                    color = theme.tokenColor("color.primary", MtColor.Black),
                    strokeWidth = 2.0,
                    cornerRadius = cornerRadiusOf(node) + 2.0,
                )
        }
        if (node.kind == "Scroll" || node.kind == "List") {
            paintScrollbar(placed, out)
        }
    }

    private fun paintScrollbar(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val rect = placed.rect
        val content = placed.contentSize
        if (content.height > rect.height + 0.5 && rect.height > 0.0) {
            val thumbHeight = max(24.0, rect.height * rect.height / content.height)
            val travel = rect.height - thumbHeight
            val maxOffset = content.height - rect.height
            val thumbTop =
                rect.top +
                    if (maxOffset > 0.0) {
                        travel * placed.scrollOffset.y / maxOffset
                    } else {
                        0.0
                    }
            out +=
                MtPaintCommand.FillRect(
                    MtRect(rect.right - 6.0, thumbTop, rect.right - 2.0, thumbTop + thumbHeight),
                    theme.tokenColor("color.outline", MtColor.Black).withOpacity(0.5),
                    cornerRadius = 2.0,
                )
        }
        if (content.width > rect.width + 0.5 && rect.width > 0.0) {
            val thumbWidth = max(24.0, rect.width * rect.width / content.width)
            val travel = rect.width - thumbWidth
            val maxOffset = content.width - rect.width
            val thumbLeft =
                rect.left +
                    if (maxOffset > 0.0) {
                        travel * placed.scrollOffset.x / maxOffset
                    } else {
                        0.0
                    }
            out +=
                MtPaintCommand.FillRect(
                    MtRect(thumbLeft, rect.bottom - 6.0, thumbLeft + thumbWidth, rect.bottom - 2.0),
                    theme.tokenColor("color.outline", MtColor.Black).withOpacity(0.5),
                    cornerRadius = 2.0,
                )
        }
    }

    private fun paintText(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
        color: MtColor,
    ) {
        val node = placed.node
        val style = MtTextStyle.fromNode(node, node.spec.defaultFontSize.takeIf { it > 0 } ?: 16.0)
        val padding = node.padding()
        val innerWidth = max(0.0, placed.rect.width - padding.horizontal)
        val layout =
            textLayouter.layout(
                text = node.text("text"),
                style = style,
                maxWidth = innerWidth,
                maxLines = node.number("maxLines", Int.MAX_VALUE.toDouble()).toInt().coerceAtLeast(1),
                softWrap = node.bool("softWrap", true),
            )
        val align = MtTextAlign.parse(node.text("textAlign"), MtTextAlign.Start)
        layout.lines.forEachIndexed { index, line ->
            val x =
                placed.rect.left + padding.left +
                    layout.lineOffset(line, innerWidth, align)
            val y = placed.rect.top + padding.top + index * style.lineHeight + style.baseline
            out += MtPaintCommand.DrawText(line.text, MtOffset(x, y), style, color, innerWidth)
        }
        if (node.bool("strikethrough") && layout.lines.isNotEmpty()) {
            val y = placed.rect.top + padding.top + style.baseline * 0.7
            out +=
                MtPaintCommand.Line(
                    MtOffset(placed.rect.left + padding.left, y),
                    MtOffset(placed.rect.left + padding.left + layout.width, y),
                    color,
                    1.0,
                )
        }
        if (node.bool("underline") && layout.lines.isNotEmpty()) {
            val y = placed.rect.top + padding.top + style.baseline + 2.0
            out +=
                MtPaintCommand.Line(
                    MtOffset(placed.rect.left + padding.left, y),
                    MtOffset(placed.rect.left + padding.left + layout.width, y),
                    color,
                    1.0,
                )
        }
    }

    private fun paintButtonContent(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        if (placed.children.isNotEmpty()) return
        val rect = placed.rect
        val contentColor =
            when {
                node.hasProp("color") -> {
                    foregroundOf(node, "color.onPrimary")
                }

                node.kind == "Fab" -> {
                    theme.tokenColor("color.onPrimaryContainer", MtColor.Black)
                }

                node.text("variant") == "outlined" || node.text("variant") == "text" -> {
                    theme.tokenColor("color.primary", MtColor.Black)
                }

                node.text("variant") == "tonal" -> {
                    theme.tokenColor("color.onSecondaryContainer", MtColor.Black)
                }

                node.kind == "Chip" -> {
                    theme.tokenColor("color.onSurface", MtColor.Black)
                }

                else -> {
                    theme.tokenColor("color.onPrimary", MtColor.White)
                }
            }
        if (node.text("variant") == "outlined" || node.kind == "Chip") {
            out +=
                MtPaintCommand.StrokeRect(
                    rect,
                    theme.tokenColor("color.outline", MtColor.Black),
                    1.0,
                    cornerRadiusOf(node),
                )
        }
        val label = node.text("text").ifEmpty { node.text("label") }
        val style = MtTextStyle.fromNode(node, 14.0)
        val labelWidth = textLayouter.measurer.measureWidth(label, style)
        val iconName = node.text("icon")
        val iconSize = if (iconName.isEmpty()) 0.0 else 18.0
        val gap = if (iconName.isNotEmpty() && label.isNotEmpty()) 8.0 else 0.0
        val totalWidth = iconSize + gap + labelWidth
        var x = rect.left + (rect.width - totalWidth) / 2.0
        if (iconName.isNotEmpty()) {
            out +=
                MtPaintCommand.DrawIcon(
                    iconName,
                    MtRect(x, rect.center.y - iconSize / 2.0, x + iconSize, rect.center.y + iconSize / 2.0),
                    contentColor,
                )
            x += iconSize + gap
        }
        if (label.isNotEmpty()) {
            out +=
                MtPaintCommand.DrawText(
                    label,
                    MtOffset(x, rect.center.y + style.baseline - style.lineHeight / 2.0),
                    style,
                    contentColor,
                )
        }
    }

    private fun paintAvatar(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val radius = min(rect.width, rect.height) / 2.0
        if (node.text("src").isNotEmpty()) {
            out += MtPaintCommand.DrawImage(node.text("src"), rect, MtContentScale.Crop, radius)
            return
        }
        out += MtPaintCommand.FillCircle(rect.center, radius, defaultBackground(node) ?: MtColor.White)
        val initials =
            node
                .text("text")
                .ifEmpty { node.text("label") }
                .split(' ')
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
        if (initials.isNotEmpty()) {
            val style = MtTextStyle(fontSize = radius * 0.8, weight = MtFontWeight.Medium)
            val width = textLayouter.measurer.measureWidth(initials, style)
            out +=
                MtPaintCommand.DrawText(
                    initials,
                    MtOffset(rect.center.x - width / 2.0, rect.center.y + style.baseline - style.lineHeight / 2.0),
                    style,
                    theme.tokenColor("color.onPrimaryContainer", MtColor.Black),
                )
        }
    }

    private fun paintDivider(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val color =
            theme.color(
                placed.node.prop("color"),
                theme.tokenColor("color.divider", MtColor.Black),
            )
        out += MtPaintCommand.FillRect(placed.rect, color, 0.0)
    }

    private fun paintSwitch(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val checked = node.bool("checked")
        val trackColor =
            if (checked) {
                theme.tokenColor("color.primary", MtColor.Black)
            } else {
                theme.tokenColor("color.surfaceVariant", MtColor.White)
            }
        out += MtPaintCommand.FillRect(rect, trackColor, rect.height / 2.0)
        out +=
            MtPaintCommand.StrokeRect(
                rect,
                theme.tokenColor("color.outline", MtColor.Black),
                2.0,
                rect.height / 2.0,
            )
        val thumbRadius = if (checked) rect.height / 2.0 - 4.0 else rect.height / 4.0
        val thumbCenterX =
            if (checked) {
                rect.right - rect.height / 2.0
            } else {
                rect.left + rect.height / 2.0
            }
        val thumbColor =
            if (checked) {
                theme.tokenColor("color.onPrimary", MtColor.White)
            } else {
                theme.tokenColor("color.outline", MtColor.Black)
            }
        out +=
            MtPaintCommand.FillCircle(
                MtOffset(thumbCenterX, rect.center.y),
                thumbRadius,
                thumbColor,
            )
    }

    private fun paintCheckbox(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val checked = node.bool("checked")
        val indeterminate = node.bool("indeterminate")
        if (node.text("variant") == "radio") {
            out +=
                MtPaintCommand.StrokeCircle(
                    rect.center,
                    min(rect.width, rect.height) / 2.0 - 2.0,
                    theme.tokenColor(
                        if (checked) "color.primary" else "color.onSurfaceVariant",
                        MtColor.Black,
                    ),
                    2.0,
                )
            if (checked) {
                out +=
                    MtPaintCommand.FillCircle(
                        rect.center,
                        min(rect.width, rect.height) / 4.0,
                        theme.tokenColor("color.primary", MtColor.Black),
                    )
            }
            return
        }
        val box = rect.deflate(MtInsets.all(2.0))
        if (checked || indeterminate) {
            out +=
                MtPaintCommand.FillRect(
                    box,
                    theme.tokenColor("color.primary", MtColor.Black),
                    2.0,
                )
            val markColor = theme.tokenColor("color.onPrimary", MtColor.White)
            if (indeterminate) {
                out +=
                    MtPaintCommand.Line(
                        MtOffset(box.left + 4.0, box.center.y),
                        MtOffset(box.right - 4.0, box.center.y),
                        markColor,
                        2.0,
                    )
            } else {
                out +=
                    MtPaintCommand.Polyline(
                        listOf(
                            MtOffset(box.left + box.width * 0.2, box.top + box.height * 0.55),
                            MtOffset(box.left + box.width * 0.42, box.top + box.height * 0.78),
                            MtOffset(box.left + box.width * 0.82, box.top + box.height * 0.25),
                        ),
                        markColor,
                        2.0,
                    )
            }
        } else {
            out +=
                MtPaintCommand.StrokeRect(
                    box,
                    theme.tokenColor("color.onSurfaceVariant", MtColor.Black),
                    2.0,
                    2.0,
                )
        }
    }

    private fun paintSlider(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val minValue = node.number("min", 0.0)
        val maxValue = node.number("max", 1.0)
        val value = node.number("value", minValue)
        val fraction =
            if (maxValue > minValue) {
                ((value - minValue) / (maxValue - minValue)).coerceIn(0.0, 1.0)
            } else {
                0.0
            }
        val trackY = rect.center.y
        val trackRect = MtRect(rect.left, trackY - 2.0, rect.right, trackY + 2.0)
        out +=
            MtPaintCommand.FillRect(
                trackRect,
                theme.tokenColor("color.surfaceVariant", MtColor.White),
                2.0,
            )
        val activeWidth = rect.width * fraction
        if (activeWidth > 0.0) {
            out +=
                MtPaintCommand.FillRect(
                    MtRect(rect.left, trackY - 2.0, rect.left + activeWidth, trackY + 2.0),
                    theme.tokenColor("color.primary", MtColor.Black),
                    2.0,
                )
        }
        val steps = node.number("steps", 0.0).toInt()
        if (steps > 0) {
            for (step in 0..steps) {
                val x = rect.left + rect.width * step / steps
                out +=
                    MtPaintCommand.FillCircle(
                        MtOffset(x, trackY),
                        2.0,
                        theme.tokenColor("color.onSurfaceVariant", MtColor.Black).withOpacity(0.6),
                    )
            }
        }
        out +=
            MtPaintCommand.FillCircle(
                MtOffset(rect.left + activeWidth, trackY),
                10.0,
                theme.tokenColor("color.primary", MtColor.Black),
            )
    }

    private fun paintProgress(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val indeterminate = !node.hasProp("value") || node.bool("indeterminate")
        val fraction = node.number("value", 0.0).coerceIn(0.0, 1.0)
        val color = foregroundOf(node, "color.primary")
        if (node.text("variant") == "circular") {
            val inset = node.number("thickness", 4.0)
            val arcRect = rect.deflate(MtInsets.all(inset))
            out +=
                MtPaintCommand.Arc(
                    arcRect,
                    0.0,
                    360.0,
                    theme.tokenColor("color.surfaceVariant", MtColor.White),
                    inset,
                )
            val sweep =
                if (indeterminate) {
                    val phase = (interaction.timeMs % 1400L) / 1400.0
                    90.0 + phase * 180.0
                } else {
                    fraction * 360.0
                }
            val start =
                if (indeterminate) {
                    (interaction.timeMs % 1400L) / 1400.0 * 360.0 - 90.0
                } else {
                    -90.0
                }
            out += MtPaintCommand.Arc(arcRect, start, sweep, color, inset)
            return
        }
        out +=
            MtPaintCommand.FillRect(
                rect,
                theme.tokenColor("color.surfaceVariant", MtColor.White),
                rect.height / 2.0,
            )
        if (indeterminate) {
            val phase = (interaction.timeMs % 1600L) / 1600.0
            val barWidth = rect.width * 0.35
            val startX = rect.left + (rect.width + barWidth) * phase - barWidth
            val clipped =
                MtRect(
                    max(rect.left, startX),
                    rect.top,
                    min(rect.right, startX + barWidth),
                    rect.bottom,
                )
            if (clipped.width > 0.0) {
                out += MtPaintCommand.FillRect(clipped, color, rect.height / 2.0)
            }
        } else if (fraction > 0.0) {
            out +=
                MtPaintCommand.FillRect(
                    MtRect(rect.left, rect.top, rect.left + rect.width * fraction, rect.bottom),
                    color,
                    rect.height / 2.0,
                )
        }
    }

    private fun paintTextField(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val focused = interaction.focusedId == placed.id.value
        val error = node.bool("error") || node.text("errorText").isNotEmpty()
        val borderColor =
            when {
                error -> theme.tokenColor("color.error", MtColor.Black)
                focused -> theme.tokenColor("color.primary", MtColor.Black)
                else -> theme.tokenColor("color.outline", MtColor.Black)
            }
        out +=
            MtPaintCommand.StrokeRect(
                rect,
                borderColor,
                if (focused) 2.0 else 1.0,
                cornerRadiusOf(node),
            )
        val label = node.text("label")
        val value = node.text("value")
        val placeholder = node.text("placeholder")
        val style = MtTextStyle.fromNode(node, 16.0)
        val labelStyle = MtTextStyle(fontSize = 12.0, weight = MtFontWeight.Medium)
        val textX = rect.left + 16.0
        if (label.isNotEmpty()) {
            out +=
                MtPaintCommand.DrawText(
                    label,
                    MtOffset(textX, rect.top + 8.0 + labelStyle.baseline),
                    labelStyle,
                    if (error) borderColor else theme.tokenColor("color.onSurfaceVariant", MtColor.Black),
                )
        }
        val display =
            when {
                value.isNotEmpty() && node.bool("password") -> "*".repeat(value.length)
                value.isNotEmpty() -> value
                else -> placeholder
            }
        if (display.isNotEmpty()) {
            val textColor =
                if (value.isEmpty()) {
                    theme.tokenColor("color.onSurfaceVariant", MtColor.Black).withOpacity(0.7)
                } else {
                    theme.tokenColor("color.onSurface", MtColor.Black)
                }
            val baselineY =
                if (label.isEmpty()) {
                    rect.center.y + style.baseline - style.lineHeight / 2.0
                } else {
                    rect.bottom - 12.0
                }
            out += MtPaintCommand.DrawText(display, MtOffset(textX, baselineY), style, textColor)
            if (focused && node.bool("showCursor", true)) {
                val cursorX = textX + textLayouter.measurer.measureWidth(display, style) + 1.0
                out +=
                    MtPaintCommand.Line(
                        MtOffset(cursorX, baselineY - style.fontSize),
                        MtOffset(cursorX, baselineY + 4.0),
                        theme.tokenColor("color.primary", MtColor.Black),
                        1.5,
                    )
            }
        }
        val supporting = node.text("errorText").ifEmpty { node.text("supportingText") }
        if (supporting.isNotEmpty()) {
            val supportStyle = MtTextStyle(fontSize = 12.0)
            out +=
                MtPaintCommand.DrawText(
                    supporting,
                    MtOffset(textX, rect.bottom + 4.0 + supportStyle.baseline),
                    supportStyle,
                    if (error) borderColor else theme.tokenColor("color.onSurfaceVariant", MtColor.Black),
                )
        }
    }

    private fun paintBadge(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        val text = node.text("text")
        if (text.isEmpty()) {
            out +=
                MtPaintCommand.FillCircle(
                    rect.center,
                    min(rect.width, rect.height) / 2.0,
                    defaultBackground(node) ?: MtColor.Black,
                )
            return
        }
        out += MtPaintCommand.FillRect(rect, defaultBackground(node) ?: MtColor.Black, rect.height / 2.0)
        val style = MtTextStyle(fontSize = 11.0, weight = MtFontWeight.Medium)
        val width = textLayouter.measurer.measureWidth(text, style)
        out +=
            MtPaintCommand.DrawText(
                text,
                MtOffset(
                    rect.center.x - width / 2.0,
                    rect.center.y + style.baseline - style.lineHeight / 2.0,
                ),
                style,
                theme.tokenColor("color.onError", MtColor.White),
            )
    }

    private fun paintBarText(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val title = node.text("text")
        if (title.isEmpty() || placed.children.isNotEmpty()) return
        val style = MtTextStyle.fromNode(node, 20.0)
        out +=
            MtPaintCommand.DrawText(
                title,
                MtOffset(
                    placed.rect.left + 16.0,
                    placed.rect.center.y + style.baseline - style.lineHeight / 2.0,
                ),
                style,
                theme.tokenColor("color.onSurface", MtColor.Black),
            )
    }

    private fun paintListItem(
        placed: MtPlacedNode,
        out: MutableList<MtPaintCommand>,
    ) {
        val node = placed.node
        val rect = placed.rect
        if (node.bool("selected")) {
            out +=
                MtPaintCommand.FillRect(
                    rect,
                    theme.tokenColor("color.secondaryContainer", MtColor.White),
                    0.0,
                )
        }
        val title = node.text("text")
        val subtitle = node.text("subtitle")
        val hasLeading = placed.children.isNotEmpty() || node.hasProp("icon")
        val textX = rect.left + if (hasLeading) 72.0 else 16.0
        if (node.hasProp("icon")) {
            out +=
                MtPaintCommand.DrawIcon(
                    node.text("icon"),
                    MtRect(rect.left + 16.0, rect.center.y - 12.0, rect.left + 40.0, rect.center.y + 12.0),
                    theme.tokenColor("color.onSurfaceVariant", MtColor.Black),
                )
        }
        val titleStyle = MtTextStyle.fromNode(node, 16.0)
        if (title.isNotEmpty()) {
            val y =
                if (subtitle.isEmpty()) {
                    rect.center.y + titleStyle.baseline - titleStyle.lineHeight / 2.0
                } else {
                    rect.top + 12.0 + titleStyle.baseline
                }
            out +=
                MtPaintCommand.DrawText(
                    title,
                    MtOffset(textX, y),
                    titleStyle,
                    theme.tokenColor("color.onSurface", MtColor.Black),
                )
        }
        if (subtitle.isNotEmpty()) {
            val subtitleStyle = MtTextStyle(fontSize = 14.0)
            out +=
                MtPaintCommand.DrawText(
                    subtitle,
                    MtOffset(textX, rect.bottom - 12.0),
                    subtitleStyle,
                    theme.tokenColor("color.onSurfaceVariant", MtColor.Black),
                )
        }
        val trailing = node.text("trailingText")
        if (trailing.isNotEmpty()) {
            val style = MtTextStyle(fontSize = 14.0)
            val width = textLayouter.measurer.measureWidth(trailing, style)
            out +=
                MtPaintCommand.DrawText(
                    trailing,
                    MtOffset(
                        rect.right - 16.0 - width,
                        rect.center.y + style.baseline - style.lineHeight / 2.0,
                    ),
                    style,
                    theme.tokenColor("color.onSurfaceVariant", MtColor.Black),
                )
        }
    }
}
