package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Estimated size of a node in density-independent pixels.
 */
public data class DeepSize(
    val width: Double,
    val height: Double,
) {
    /**
     * Area of the size.
     */
    val area: Double get() = width * height

    /**
     * Adds padding on every side.
     */
    public fun padded(padding: Double): DeepSize = DeepSize(width + padding * 2, height + padding * 2)

    /**
     * Component-wise maximum with another size.
     */
    public fun max(other: DeepSize): DeepSize = DeepSize(maxOf(width, other.width), maxOf(height, other.height))
}

/**
 * Deterministic layout estimation for the neutral IR.
 */
public object DeepLayoutEstimator {
    /**
     * Estimates the size of a subtree given an available width.
     */
    public fun estimate(
        node: MtNode,
        availableWidth: Double = 360.0,
    ): DeepSize {
        val fixedWidth = DeepCheck.number(node, "width")
        val fixedHeight = DeepCheck.number(node, "height")
        val padding = DeepCheck.number(node, "padding") ?: 0.0
        val gap = DeepCheck.number(node, "gap") ?: 0.0
        val innerWidth = (fixedWidth ?: availableWidth) - padding * 2
        val content =
            when (node.kind) {
                "Text" -> {
                    textSize(node, innerWidth)
                }

                "Button", "Chip" -> {
                    val label = DeepCheck.text(node, "label") ?: ""
                    val fontSize = DeepCheck.number(node, "fontSize") ?: 14.0
                    DeepSize(label.length * fontSize * 0.6 + 32, fixedHeight ?: 48.0)
                }

                "TextField" -> {
                    DeepSize(innerWidth, 56.0)
                }

                "Switch" -> {
                    DeepSize(52.0, 32.0)
                }

                "Checkbox" -> {
                    DeepSize(24.0, 24.0)
                }

                "Slider" -> {
                    DeepSize(innerWidth, 48.0)
                }

                "Icon" -> {
                    val size = DeepCheck.number(node, "size") ?: 24.0
                    DeepSize(size, size)
                }

                "Avatar" -> {
                    val size = DeepCheck.number(node, "size") ?: 40.0
                    DeepSize(size, size)
                }

                "Image" -> {
                    val ratio = DeepCheck.number(node, "aspectRatio") ?: (16.0 / 9.0)
                    DeepSize(innerWidth, innerWidth / ratio)
                }

                "Spacer" -> {
                    DeepSize(
                        DeepCheck.number(node, "width") ?: 0.0,
                        DeepCheck.number(node, "height") ?: 0.0,
                    )
                }

                "Divider" -> {
                    DeepSize(innerWidth, DeepCheck.number(node, "thickness") ?: 1.0)
                }

                "Progress" -> {
                    if (DeepCheck.text(node, "variant") == "circular") {
                        val size = DeepCheck.number(node, "size") ?: 48.0
                        DeepSize(size, size)
                    } else {
                        DeepSize(innerWidth, 4.0)
                    }
                }

                "Fab" -> {
                    val size = DeepCheck.number(node, "size") ?: 56.0
                    DeepSize(size, size)
                }

                "TopBar" -> {
                    DeepSize(innerWidth, DeepCheck.number(node, "height") ?: 56.0)
                }

                "BottomBar" -> {
                    DeepSize(innerWidth, DeepCheck.number(node, "height") ?: 64.0)
                }

                "Tabs" -> {
                    DeepSize(innerWidth, DeepCheck.number(node, "height") ?: 48.0)
                }

                "Column", "List" -> {
                    val sizes = node.children.map { estimate(it, innerWidth) }
                    DeepSize(
                        sizes.maxOfOrNull { it.width } ?: 0.0,
                        sizes.sumOf { it.height } + gap * maxOf(0, sizes.size - 1),
                    )
                }

                "Row" -> {
                    val sizes = node.children.map { estimate(it, innerWidth) }
                    DeepSize(
                        sizes.sumOf { it.width } + gap * maxOf(0, sizes.size - 1),
                        sizes.maxOfOrNull { it.height } ?: 0.0,
                    )
                }

                "Grid" -> {
                    val columns = (DeepCheck.number(node, "columns") ?: 2.0).toInt().coerceAtLeast(1)
                    val cellWidth = (innerWidth - gap * (columns - 1)) / columns
                    val sizes = node.children.map { estimate(it, cellWidth) }
                    val rows = sizes.chunked(columns)
                    DeepSize(
                        innerWidth,
                        rows.sumOf { row -> row.maxOfOrNull { it.height } ?: 0.0 } +
                            gap * maxOf(0, rows.size - 1),
                    )
                }

                "Box", "Card", "Scroll", "Scaffold", "Dialog", "ComponentInstance",
                "Conditional", "Repeat", "ListItem", "Badge",
                -> {
                    val sizes = node.children.map { estimate(it, innerWidth) }
                    DeepSize(
                        sizes.maxOfOrNull { it.width } ?: 0.0,
                        sizes.maxOfOrNull { it.height } ?: 0.0,
                    )
                }

                else -> {
                    val sizes = node.children.map { estimate(it, innerWidth) }
                    DeepSize(
                        sizes.maxOfOrNull { it.width } ?: 0.0,
                        sizes.sumOf { it.height },
                    )
                }
            }
        val padded = content.padded(padding)
        return DeepSize(
            fixedWidth ?: minOf(padded.width, availableWidth),
            fixedHeight ?: padded.height,
        )
    }

    /**
     * Estimates wrapped text size using average glyph width heuristics.
     */
    public fun textSize(
        node: MtNode,
        availableWidth: Double,
    ): DeepSize {
        val text = DeepCheck.text(node, "text") ?: ""
        val fontSize = DeepCheck.number(node, "fontSize") ?: 14.0
        val lineHeight = DeepCheck.number(node, "lineHeight") ?: fontSize * 1.4
        val charWidth = fontSize * 0.52
        val charsPerLine = maxOf(1, (availableWidth / charWidth).toInt())
        val explicitLines = text.split("\n")
        var lines = 0
        for (line in explicitLines) {
            lines += maxOf(1, (line.length + charsPerLine - 1) / charsPerLine)
        }
        val maxLines = DeepCheck.number(node, "maxLines")?.toInt()
        if (maxLines != null) lines = minOf(lines, maxLines)
        val widest = explicitLines.maxOfOrNull { it.length } ?: 0
        return DeepSize(minOf(availableWidth, widest * charWidth), lines * lineHeight)
    }

    /**
     * Estimated height of every screen at a viewport width.
     */
    public fun screenHeights(
        document: MtDocument,
        viewportWidth: Double = 360.0,
    ): Map<String, Double> = document.screens.associate { it.name to estimate(it.root, viewportWidth).height }

    /**
     * Screens estimated to overflow a viewport height.
     */
    public fun overflowingScreens(
        document: MtDocument,
        viewportWidth: Double = 360.0,
        viewportHeight: Double = 640.0,
    ): List<String> =
        screenHeights(document, viewportWidth)
            .filter { it.value > viewportHeight }
            .keys
            .toList()

    /**
     * Total estimated node area per kind across a document.
     */
    public fun areaByKind(
        document: MtDocument,
        viewportWidth: Double = 360.0,
    ): Map<String, Double> {
        val areas = mutableMapOf<String, Double>()
        for (ctx in DeepTree.documentContexts(document)) {
            if (!ctx.isLeaf) continue
            val size = estimate(ctx.node, viewportWidth)
            areas[ctx.node.kind] = (areas[ctx.node.kind] ?: 0.0) + size.area
        }
        return areas
    }
}

/**
 * Value algebra: coercion, arithmetic, color math and unit conversion.
 */
public object DeepValues {
    /**
     * Coerces a value to text following neutral rules.
     */
    public fun toText(value: MtValue): String? =
        when (value) {
            is MtValue.Text -> value.value
            is MtValue.Number -> DeepCanonical.numberJson(value.value)
            is MtValue.Bool -> value.value.toString()
            is MtValue.Color -> "#" + (value.argb and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()
            is MtValue.TokenRef -> "{" + value.name + "}"
            is MtValue.Binding -> "\${" + value.path + "}"
            is MtValue.ListValue -> value.items.mapNotNull { toText(it) }.joinToString(", ")
            is MtValue.MapValue -> null
            MtValue.Null -> null
        }

    /**
     * Coerces a value to a number when possible.
     */
    public fun toNumber(value: MtValue): Double? =
        when (value) {
            is MtValue.Number -> {
                value.value
            }

            is MtValue.Text -> {
                value.value
                    .trim()
                    .removeSuffix("dp")
                    .removeSuffix("sp")
                    .removeSuffix("px")
                    .removeSuffix("%")
                    .toDoubleOrNull()
            }

            is MtValue.Bool -> {
                if (value.value) 1.0 else 0.0
            }

            else -> {
                null
            }
        }

    /**
     * Coerces a value to a boolean when possible.
     */
    public fun toBool(value: MtValue): Boolean? =
        when (value) {
            is MtValue.Bool -> {
                value.value
            }

            is MtValue.Text -> {
                when (value.value.trim().lowercase()) {
                    "true", "yes", "on", "1" -> true
                    "false", "no", "off", "0" -> false
                    else -> null
                }
            }

            is MtValue.Number -> {
                value.value != 0.0
            }

            MtValue.Null -> {
                false
            }

            else -> {
                null
            }
        }

    /**
     * Parses a hex color string into an ARGB value.
     */
    public fun parseColor(raw: String): MtValue.Color? {
        val cleaned = raw.trim().removePrefix("#")
        val parsed = cleaned.toLongOrNull(16) ?: return null
        return when (cleaned.length) {
            3 -> {
                val r = (parsed shr 8) and 0xF
                val g = (parsed shr 4) and 0xF
                val b = parsed and 0xF
                MtValue.Color(0xFF000000L or (r * 17 shl 16) or (g * 17 shl 8) or (b * 17))
            }

            6 -> {
                MtValue.Color(0xFF000000L or parsed)
            }

            8 -> {
                MtValue.Color(parsed)
            }

            else -> {
                null
            }
        }
    }

    /**
     * Interpolates two ARGB colors in linear-ish sRGB space.
     */
    public fun lerpColor(
        a: Long,
        b: Long,
        fraction: Double,
    ): Long {
        val t = fraction.coerceIn(0.0, 1.0)

        fun channel(shift: Int): Long {
            val ca = (a shr shift) and 0xFF
            val cb = (b shr shift) and 0xFF
            return kotlin.math
                .round(ca + (cb - ca) * t)
                .toLong()
                .coerceIn(0, 255)
        }
        return (channel(24) shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }

    /**
     * Lightens a color toward white by a fraction.
     */
    public fun lighten(
        argb: Long,
        fraction: Double,
    ): Long = lerpColor(argb, 0xFFFFFFFFL, fraction)

    /**
     * Darkens a color toward black by a fraction.
     */
    public fun darken(
        argb: Long,
        fraction: Double,
    ): Long = lerpColor(argb, (argb and 0xFF000000L), fraction)

    /**
     * Sets the alpha channel of a color from a 0..1 fraction.
     */
    public fun withAlpha(
        argb: Long,
        alpha: Double,
    ): Long {
        val a = kotlin.math.round(alpha.coerceIn(0.0, 1.0) * 255).toLong()
        return (a shl 24) or (argb and 0xFFFFFFL)
    }

    /**
     * Hue, saturation and lightness of a color, hue in degrees.
     */
    public fun toHsl(argb: Long): Triple<Double, Double, Double> {
        val r = ((argb shr 16) and 0xFF) / 255.0
        val g = ((argb shr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val lightness = (max + min) / 2
        if (max == min) return Triple(0.0, 0.0, lightness)
        val delta = max - min
        val saturation = if (lightness > 0.5) delta / (2 - max - min) else delta / (max + min)
        val hue =
            when (max) {
                r -> 60 * (((g - b) / delta) % 6)
                g -> 60 * ((b - r) / delta + 2)
                else -> 60 * ((r - g) / delta + 4)
            }
        return Triple(if (hue < 0) hue + 360 else hue, saturation, lightness)
    }

    /**
     * Builds a color from hue, saturation and lightness.
     */
    public fun fromHsl(
        hue: Double,
        saturation: Double,
        lightness: Double,
        alpha: Long = 0xFF,
    ): Long {
        val h = ((hue % 360) + 360) % 360
        val c = (1 - kotlin.math.abs(2 * lightness - 1)) * saturation
        val x = c * (1 - kotlin.math.abs((h / 60) % 2 - 1))
        val m = lightness - c / 2
        val (r, g, b) =
            when {
                h < 60 -> Triple(c, x, 0.0)
                h < 120 -> Triple(x, c, 0.0)
                h < 180 -> Triple(0.0, c, x)
                h < 240 -> Triple(0.0, x, c)
                h < 300 -> Triple(x, 0.0, c)
                else -> Triple(c, 0.0, x)
            }

        fun channel(value: Double): Long =
            kotlin.math
                .round((value + m) * 255)
                .toLong()
                .coerceIn(0, 255)
        return (alpha shl 24) or (channel(r) shl 16) or (channel(g) shl 8) or channel(b)
    }

    /**
     * Converts between density units given a density factor.
     */
    public fun convertUnit(
        value: Double,
        from: String,
        to: String,
        density: Double = 2.0,
    ): Double? {
        val inDp =
            when (from) {
                "dp", "sp" -> value
                "px" -> value / density
                "pt" -> value * 160.0 / 72.0
                "rem" -> value * 16.0
                else -> return null
            }
        return when (to) {
            "dp", "sp" -> inDp
            "px" -> inDp * density
            "pt" -> inDp * 72.0 / 160.0
            "rem" -> inDp / 16.0
            else -> null
        }
    }

    /**
     * Evaluates a simple arithmetic expression over numbers and variables.
     */
    public fun evaluateArithmetic(
        expression: String,
        variables: Map<String, Double> = emptyMap(),
    ): Double? {
        val parser = DeepArithmeticParser(expression, variables)
        return parser.parse()
    }

    /**
     * Deep equality with numeric tolerance.
     */
    public fun approxEqual(
        a: MtValue,
        b: MtValue,
        tolerance: Double = 1e-9,
    ): Boolean =
        when {
            a is MtValue.Number && b is MtValue.Number -> {
                kotlin.math.abs(a.value - b.value) <= tolerance
            }

            a is MtValue.ListValue && b is MtValue.ListValue -> {
                a.items.size == b.items.size &&
                    a.items.zip(b.items).all { (x, y) -> approxEqual(x, y, tolerance) }
            }

            a is MtValue.MapValue && b is MtValue.MapValue -> {
                a.entries.keys == b.entries.keys &&
                    a.entries.all { (key, value) -> approxEqual(value, b.entries.getValue(key), tolerance) }
            }

            else -> {
                a == b
            }
        }

    /**
     * Flattens nested lists and maps into dotted path entries.
     */
    public fun flatten(
        value: MtValue,
        prefix: String = "",
    ): Map<String, MtValue> =
        when (value) {
            is MtValue.MapValue -> {
                value.entries
                    .flatMap { (key, inner) ->
                        flatten(inner, if (prefix.isEmpty()) key else prefix + "." + key).entries
                    }.associate { it.key to it.value }
            }

            is MtValue.ListValue -> {
                value.items
                    .flatMapIndexed { index, inner ->
                        flatten(inner, prefix + "[" + index + "]").entries
                    }.associate { it.key to it.value }
            }

            else -> {
                mapOf(prefix to value)
            }
        }
}

private class DeepArithmeticParser(
    private val source: String,
    private val variables: Map<String, Double>,
) {
    private var index = 0

    fun parse(): Double? {
        val result = parseExpression() ?: return null
        skipSpaces()
        return if (index == source.length) result else null
    }

    private fun skipSpaces() {
        while (index < source.length && source[index] == ' ') index++
    }

    private fun parseExpression(): Double? {
        var value = parseTerm() ?: return null
        while (true) {
            skipSpaces()
            if (index >= source.length) return value
            when (source[index]) {
                '+' -> {
                    index++
                    value += parseTerm() ?: return null
                }

                '-' -> {
                    index++
                    value -= parseTerm() ?: return null
                }

                else -> {
                    return value
                }
            }
        }
    }

    private fun parseTerm(): Double? {
        var value = parseFactor() ?: return null
        while (true) {
            skipSpaces()
            if (index >= source.length) return value
            when (source[index]) {
                '*' -> {
                    index++
                    value *= parseFactor() ?: return null
                }

                '/' -> {
                    index++
                    val divisor = parseFactor() ?: return null
                    if (divisor == 0.0) return null
                    value /= divisor
                }

                '%' -> {
                    index++
                    val divisor = parseFactor() ?: return null
                    if (divisor == 0.0) return null
                    value %= divisor
                }

                else -> {
                    return value
                }
            }
        }
    }

    private fun parseFactor(): Double? {
        skipSpaces()
        if (index >= source.length) return null
        return when {
            source[index] == '-' -> {
                index++
                parseFactor()?.let { -it }
            }

            source[index] == '(' -> {
                index++
                val value = parseExpression() ?: return null
                skipSpaces()
                if (index < source.length && source[index] == ')') {
                    index++
                    value
                } else {
                    null
                }
            }

            source[index].isDigit() || source[index] == '.' -> {
                val start = index
                while (index < source.length && (source[index].isDigit() || source[index] == '.')) index++
                source.substring(start, index).toDoubleOrNull()
            }

            source[index].isLetter() || source[index] == '_' -> {
                val start = index
                while (index < source.length &&
                    (source[index].isLetterOrDigit() || source[index] in "._")
                ) {
                    index++
                }
                variables[source.substring(start, index)]
            }

            else -> {
                null
            }
        }
    }
}
