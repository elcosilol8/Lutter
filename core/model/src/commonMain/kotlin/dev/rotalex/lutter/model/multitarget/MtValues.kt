package dev.rotalex.lutter.model.multitarget

/**
 * Type tag of a value, used in diagnostics and serialized forms.
 */
public fun MtValue.typeName(): String =
    when (this) {
        is MtValue.Text -> "text"
        is MtValue.Number -> "number"
        is MtValue.Bool -> "bool"
        is MtValue.Color -> "color"
        is MtValue.TokenRef -> "token"
        is MtValue.Binding -> "binding"
        is MtValue.ListValue -> "list"
        is MtValue.MapValue -> "map"
        MtValue.Null -> "null"
    }

/**
 * True for scalar values that contain no nested values.
 */
public fun MtValue.isScalar(): Boolean =
    when (this) {
        is MtValue.ListValue, is MtValue.MapValue -> false
        else -> true
    }

/**
 * Depth of nesting; scalars are zero.
 */
public fun MtValue.depth(): Int =
    when (this) {
        is MtValue.ListValue -> 1 + (items.maxOfOrNull { it.depth() } ?: 0)
        is MtValue.MapValue -> 1 + (entries.values.maxOfOrNull { it.depth() } ?: 0)
        else -> 0
    }

/**
 * Total number of values in this value tree, counting itself.
 */
public fun MtValue.nodeCount(): Int =
    when (this) {
        is MtValue.ListValue -> 1 + items.sumOf { it.nodeCount() }
        is MtValue.MapValue -> 1 + entries.values.sumOf { it.nodeCount() }
        else -> 1
    }

/**
 * Display string for editor fields and generated comments.
 */
public fun MtValue.display(): String =
    when (this) {
        is MtValue.Text -> {
            value
        }

        is MtValue.Number -> {
            MtNumbers.format(value)
        }

        is MtValue.Bool -> {
            value.toString()
        }

        is MtValue.Color -> {
            MtColors.toHex(argb)
        }

        is MtValue.TokenRef -> {
            "{" + name + "}"
        }

        is MtValue.Binding -> {
            "$" + "{" + path + "}"
        }

        is MtValue.ListValue -> {
            items.joinToString(", ", "[", "]") { it.display() }
        }

        is MtValue.MapValue -> {
            entries.entries
                .sortedBy { it.key }
                .joinToString(", ", "{", "}") { it.key + ": " + it.value.display() }
        }

        MtValue.Null -> {
            "null"
        }
    }

/**
 * Coerces to text when a sensible textual form exists.
 */
public fun MtValue.asTextOrNull(): String? =
    when (this) {
        is MtValue.Text -> value
        is MtValue.Number -> MtNumbers.format(value)
        is MtValue.Bool -> value.toString()
        is MtValue.Color -> MtColors.toHex(argb)
        else -> null
    }

/**
 * Coerces to a number, accepting numeric text.
 */
public fun MtValue.asNumberOrNull(): Double? =
    when (this) {
        is MtValue.Number -> value
        is MtValue.Text -> value.trim().toDoubleOrNull()
        is MtValue.Bool -> if (value) 1.0 else 0.0
        else -> null
    }

/**
 * Coerces to a boolean, accepting common textual spellings.
 */
public fun MtValue.asBoolOrNull(): Boolean? =
    when (this) {
        is MtValue.Bool -> {
            value
        }

        is MtValue.Text -> {
            when (value.trim().lowercase()) {
                "true", "yes", "on", "1" -> true
                "false", "no", "off", "0" -> false
                else -> null
            }
        }

        is MtValue.Number -> {
            value != 0.0
        }

        else -> {
            null
        }
    }

/**
 * Coerces to a color, accepting hex text.
 */
public fun MtValue.asColorOrNull(): Long? =
    when (this) {
        is MtValue.Color -> argb
        is MtValue.Text -> MtColors.parseHex(value)
        is MtValue.Number -> value.toLong()
        else -> null
    }

/**
 * Truthiness used by conditional nodes.
 */
public fun MtValue.isTruthy(): Boolean =
    when (this) {
        is MtValue.Bool -> value
        is MtValue.Text -> value.isNotEmpty() && value.lowercase() != "false"
        is MtValue.Number -> value != 0.0 && !value.isNaN()
        is MtValue.ListValue -> items.isNotEmpty()
        is MtValue.MapValue -> entries.isNotEmpty()
        MtValue.Null -> false
        else -> true
    }

/**
 * Every token name referenced anywhere inside this value.
 */
public fun MtValue.tokenRefs(): Set<String> =
    when (this) {
        is MtValue.TokenRef -> setOf(name)
        is MtValue.ListValue -> items.flatMap { it.tokenRefs() }.toSet()
        is MtValue.MapValue -> entries.values.flatMap { it.tokenRefs() }.toSet()
        else -> emptySet()
    }

/**
 * Every binding path referenced anywhere inside this value.
 */
public fun MtValue.bindingPaths(): Set<String> =
    when (this) {
        is MtValue.Binding -> setOf(path)
        is MtValue.ListValue -> items.flatMap { it.bindingPaths() }.toSet()
        is MtValue.MapValue -> entries.values.flatMap { it.bindingPaths() }.toSet()
        else -> emptySet()
    }

/**
 * Maps every nested value bottom-up.
 */
public fun MtValue.mapValues(transform: (MtValue) -> MtValue): MtValue {
    val mapped =
        when (this) {
            is MtValue.ListValue -> MtValue.ListValue(items.map { it.mapValues(transform) })
            is MtValue.MapValue -> MtValue.MapValue(entries.mapValues { it.value.mapValues(transform) })
            else -> this
        }
    return transform(mapped)
}

/**
 * Structural equality with a tolerance for numbers.
 */
public fun MtValue.approximatelyEquals(
    other: MtValue,
    tolerance: Double = 0.000001,
): Boolean =
    when {
        this is MtValue.Number && other is MtValue.Number -> {
            kotlin.math.abs(value - other.value) <= tolerance ||
                (value.isNaN() && other.value.isNaN())
        }

        this is MtValue.ListValue && other is MtValue.ListValue -> {
            items.size == other.items.size &&
                items.zip(other.items).all { (a, b) -> a.approximatelyEquals(b, tolerance) }
        }

        this is MtValue.MapValue && other is MtValue.MapValue -> {
            entries.keys == other.entries.keys &&
                entries.all { (key, value) -> value.approximatelyEquals(other.entries.getValue(key), tolerance) }
        }

        else -> {
            this == other
        }
    }

/**
 * Ordering rank between value types, for stable sorting of mixed values.
 */
public fun MtValue.typeRank(): Int =
    when (this) {
        MtValue.Null -> 0
        is MtValue.Bool -> 1
        is MtValue.Number -> 2
        is MtValue.Text -> 3
        is MtValue.Color -> 4
        is MtValue.TokenRef -> 5
        is MtValue.Binding -> 6
        is MtValue.ListValue -> 7
        is MtValue.MapValue -> 8
    }

/**
 * Total order over values: by type rank, then by natural value.
 */
public fun compareMtValues(
    a: MtValue,
    b: MtValue,
): Int {
    val rank = a.typeRank().compareTo(b.typeRank())
    if (rank != 0) return rank
    return when {
        a is MtValue.Bool && b is MtValue.Bool -> {
            a.value.compareTo(b.value)
        }

        a is MtValue.Number && b is MtValue.Number -> {
            a.value.compareTo(b.value)
        }

        a is MtValue.Text && b is MtValue.Text -> {
            a.value.compareTo(b.value)
        }

        a is MtValue.Color && b is MtValue.Color -> {
            a.argb.compareTo(b.argb)
        }

        a is MtValue.TokenRef && b is MtValue.TokenRef -> {
            a.name.compareTo(b.name)
        }

        a is MtValue.Binding && b is MtValue.Binding -> {
            a.path.compareTo(b.path)
        }

        a is MtValue.ListValue && b is MtValue.ListValue -> {
            var result = a.items.size.compareTo(b.items.size)
            var index = 0
            while (result == 0 && index < a.items.size) {
                result = compareMtValues(a.items[index], b.items[index])
                index++
            }
            result
        }

        a is MtValue.MapValue && b is MtValue.MapValue -> {
            val aKeys = a.entries.keys.sorted()
            val bKeys = b.entries.keys.sorted()
            var result = aKeys.size.compareTo(bKeys.size)
            var index = 0
            while (result == 0 && index < aKeys.size) {
                result = aKeys[index].compareTo(bKeys[index])
                if (result == 0) {
                    result = compareMtValues(a.entries.getValue(aKeys[index]), b.entries.getValue(bKeys[index]))
                }
                index++
            }
            result
        }

        else -> {
            0
        }
    }
}

/**
 * Number formatting and parsing helpers shared by every lane.
 */
public object MtNumbers {
    /**
     * Formats without a trailing decimal part for integral values.
     */
    public fun format(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"
        if (value == kotlin.math.floor(value) && kotlin.math.abs(value) < 1e15) {
            return value.toLong().toString()
        }
        var text = value.toString()
        if (text.contains('E') || text.contains('e')) return text
        while (text.endsWith("0")) text = text.dropLast(1)
        if (text.endsWith(".")) text = text.dropLast(1)
        return text
    }

    /**
     * Formats with at most the given number of decimal places.
     */
    public fun formatFixed(
        value: Double,
        decimals: Int,
    ): String {
        require(decimals in 0..10) { "decimals out of range" }
        var factor = 1.0
        repeat(decimals) { factor *= 10.0 }
        val rounded = kotlin.math.round(value * factor) / factor
        val whole = kotlin.math.floor(kotlin.math.abs(rounded)).toLong()
        val sign = if (rounded < 0) "-" else ""
        if (decimals == 0) return sign + whole.toString()
        var fraction = kotlin.math.round((kotlin.math.abs(rounded) - whole) * factor).toLong()
        if (fraction >= factor.toLong()) fraction = factor.toLong() - 1
        return sign + whole.toString() + "." + fraction.toString().padStart(decimals, '0')
    }

    /**
     * Parses a number accepting a comma decimal separator.
     */
    public fun parse(raw: String): Double? {
        val cleaned = raw.trim().replace(" ", "").replace(',', '.')
        if (cleaned.isEmpty()) return null
        return cleaned.toDoubleOrNull()
    }

    /**
     * Clamps a value into a range, treating NaN as the lower bound.
     */
    public fun clamp(
        value: Double,
        min: Double,
        max: Double,
    ): Double =
        when {
            value.isNaN() -> min
            value < min -> min
            value > max -> max
            else -> value
        }

    /**
     * Linear interpolation between two numbers.
     */
    public fun lerp(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double = from + (to - from) * clamp(fraction, 0.0, 1.0)

    /**
     * Rounds to the nearest multiple of step.
     */
    public fun snap(
        value: Double,
        step: Double,
    ): Double {
        if (step <= 0.0) return value
        return kotlin.math.round(value / step) * step
    }

    /**
     * True when the value has no fractional part.
     */
    public fun isIntegral(value: Double): Boolean = value.isFinite() && value == kotlin.math.floor(value)

    /**
     * Percentage of value inside a range, clamped to zero to one hundred.
     */
    public fun percentOf(
        value: Double,
        min: Double,
        max: Double,
    ): Double {
        if (max <= min) return 0.0
        return clamp((value - min) / (max - min) * 100.0, 0.0, 100.0)
    }
}

/**
 * ARGB color arithmetic with no platform dependency.
 */
public object MtColors {
    public const val BLACK: Long = 0xFF000000L
    public const val WHITE: Long = 0xFFFFFFFFL
    public const val TRANSPARENT: Long = 0x00000000L

    /**
     * Packs channels in the zero to two hundred fifty five range.
     */
    public fun argb(
        alpha: Int,
        red: Int,
        green: Int,
        blue: Int,
    ): Long {
        fun channel(value: Int): Long = value.coerceIn(0, 255).toLong()
        return (channel(alpha) shl 24) or (channel(red) shl 16) or
            (channel(green) shl 8) or channel(blue)
    }

    /**
     * Packs opaque red, green and blue channels.
     */
    public fun rgb(
        red: Int,
        green: Int,
        blue: Int,
    ): Long = argb(255, red, green, blue)

    public fun alpha(argb: Long): Int = ((argb shr 24) and 0xFF).toInt()

    public fun red(argb: Long): Int = ((argb shr 16) and 0xFF).toInt()

    public fun green(argb: Long): Int = ((argb shr 8) and 0xFF).toInt()

    public fun blue(argb: Long): Int = (argb and 0xFF).toInt()

    /**
     * Copy with a replaced alpha channel.
     */
    public fun withAlpha(
        argb: Long,
        alpha: Int,
    ): Long = (argb and 0x00FFFFFFL) or (alpha.coerceIn(0, 255).toLong() shl 24)

    /**
     * Copy with opacity given as a zero to one fraction.
     */
    public fun withOpacity(
        argb: Long,
        opacity: Double,
    ): Long = withAlpha(argb, kotlin.math.round(MtNumbers.clamp(opacity, 0.0, 1.0) * 255.0).toInt())

    /**
     * Uppercase hex form with alpha, for example FF112233 with a leading hash.
     */
    public fun toHex(argb: Long): String {
        val digits = "0123456789ABCDEF"
        val builder = StringBuilder("#")
        var shift = 28
        while (shift >= 0) {
            builder.append(digits[((argb shr shift) and 0xF).toInt()])
            shift -= 4
        }
        return builder.toString()
    }

    /**
     * Hex form without alpha when fully opaque.
     */
    public fun toHexRgb(argb: Long): String = if (alpha(argb) == 255) "#" + toHex(argb).substring(3) else toHex(argb)

    /**
     * Parses hash RGB, hash ARGB, hash RRGGBB and hash AARRGGBB forms.
     */
    public fun parseHex(raw: String): Long? {
        val text = raw.trim().removePrefix("#")
        if (text.isEmpty() || text.any { it.digitToIntOrNull(16) == null }) return null
        return when (text.length) {
            3 -> {
                val r = text[0].digitToInt(16) * 17
                val g = text[1].digitToInt(16) * 17
                val b = text[2].digitToInt(16) * 17
                rgb(r, g, b)
            }

            4 -> {
                val a = text[0].digitToInt(16) * 17
                val r = text[1].digitToInt(16) * 17
                val g = text[2].digitToInt(16) * 17
                val b = text[3].digitToInt(16) * 17
                argb(a, r, g, b)
            }

            6 -> {
                0xFF000000L or text.toLong(16)
            }

            8 -> {
                text.toLong(16)
            }

            else -> {
                null
            }
        }
    }

    /**
     * Named colors accepted in text form.
     */
    public val named: Map<String, Long> =
        mapOf(
            "black" to BLACK,
            "white" to WHITE,
            "transparent" to TRANSPARENT,
            "red" to 0xFFF44336L,
            "green" to 0xFF4CAF50L,
            "blue" to 0xFF2196F3L,
            "yellow" to 0xFFFFEB3BL,
            "orange" to 0xFFFF9800L,
            "purple" to 0xFF9C27B0L,
            "pink" to 0xFFE91E63L,
            "gray" to 0xFF9E9E9EL,
            "grey" to 0xFF9E9E9EL,
            "teal" to 0xFF009688L,
            "cyan" to 0xFF00BCD4L,
            "brown" to 0xFF795548L,
            "indigo" to 0xFF3F51B5L,
            "lime" to 0xFFCDDC39L,
            "amber" to 0xFFFFC107L,
        )

    /**
     * Parses hex or a named color.
     */
    public fun parse(raw: String): Long? = parseHex(raw) ?: named[raw.trim().lowercase()]

    /**
     * Blends two colors; fraction zero keeps the first color.
     */
    public fun blend(
        first: Long,
        second: Long,
        fraction: Double,
    ): Long {
        val f = MtNumbers.clamp(fraction, 0.0, 1.0)

        fun mix(
            a: Int,
            b: Int,
        ): Int = kotlin.math.round(a + (b - a) * f).toInt()
        return argb(
            mix(alpha(first), alpha(second)),
            mix(red(first), red(second)),
            mix(green(first), green(second)),
            mix(blue(first), blue(second)),
        )
    }

    /**
     * Lightens toward white by the given fraction.
     */
    public fun lighten(
        argb: Long,
        fraction: Double,
    ): Long = blend(argb, WHITE, fraction)

    /**
     * Darkens toward black by the given fraction.
     */
    public fun darken(
        argb: Long,
        fraction: Double,
    ): Long = blend(argb, BLACK, fraction)

    /**
     * Relative luminance following the WCAG definition.
     */
    public fun luminance(argb: Long): Double {
        fun linear(channel: Int): Double {
            val c = channel / 255.0
            return if (c <= 0.03928) c / 12.92 else pow24((c + 0.055) / 1.055)
        }
        return 0.2126 * linear(red(argb)) + 0.7152 * linear(green(argb)) + 0.0722 * linear(blue(argb))
    }

    private fun pow24(value: Double): Double {
        var result = 1.0
        var exponent = 2.4
        var base = value
        while (exponent >= 1.0) {
            result *= base
            exponent -= 1.0
        }
        if (exponent > 0.0) {
            result *= kotlin.math.exp(exponent * kotlin.math.ln(base))
        }
        return result
    }

    /**
     * WCAG contrast ratio between two colors, from one to twenty one.
     */
    public fun contrastRatio(
        first: Long,
        second: Long,
    ): Double {
        val a = luminance(first)
        val b = luminance(second)
        val lighter = maxOf(a, b)
        val darker = minOf(a, b)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /**
     * True when the color reads as dark against white text.
     */
    public fun isDark(argb: Long): Boolean = luminance(argb) < 0.35

    /**
     * Black or white, whichever contrasts more on this background.
     */
    public fun onColor(background: Long): Long =
        if (contrastRatio(background, WHITE) >= contrastRatio(background, BLACK)) WHITE else BLACK

    /**
     * Hue in degrees, saturation and lightness as fractions.
     */
    public fun toHsl(argb: Long): Triple<Double, Double, Double> {
        val r = red(argb) / 255.0
        val g = green(argb) / 255.0
        val b = blue(argb) / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val lightness = (max + min) / 2.0
        if (max == min) return Triple(0.0, 0.0, lightness)
        val delta = max - min
        val saturation = if (lightness > 0.5) delta / (2.0 - max - min) else delta / (max + min)
        val hue =
            when (max) {
                r -> 60.0 * (((g - b) / delta) % 6.0)
                g -> 60.0 * ((b - r) / delta + 2.0)
                else -> 60.0 * ((r - g) / delta + 4.0)
            }
        return Triple(if (hue < 0) hue + 360.0 else hue, saturation, lightness)
    }

    /**
     * Builds a color from hue degrees and saturation and lightness fractions.
     */
    public fun fromHsl(
        hue: Double,
        saturation: Double,
        lightness: Double,
        alpha: Int = 255,
    ): Long {
        val h = ((hue % 360.0) + 360.0) % 360.0
        val s = MtNumbers.clamp(saturation, 0.0, 1.0)
        val l = MtNumbers.clamp(lightness, 0.0, 1.0)
        val c = (1.0 - kotlin.math.abs(2.0 * l - 1.0)) * s
        val x = c * (1.0 - kotlin.math.abs((h / 60.0) % 2.0 - 1.0))
        val m = l - c / 2.0
        val (r, g, b) =
            when {
                h < 60 -> Triple(c, x, 0.0)
                h < 120 -> Triple(x, c, 0.0)
                h < 180 -> Triple(0.0, c, x)
                h < 240 -> Triple(0.0, x, c)
                h < 300 -> Triple(x, 0.0, c)
                else -> Triple(c, 0.0, x)
            }
        return argb(
            alpha,
            kotlin.math.round((r + m) * 255.0).toInt(),
            kotlin.math.round((g + m) * 255.0).toInt(),
            kotlin.math.round((b + m) * 255.0).toInt(),
        )
    }

    /**
     * Rotates hue by the given degrees.
     */
    public fun rotateHue(
        argb: Long,
        degrees: Double,
    ): Long {
        val (h, s, l) = toHsl(argb)
        return fromHsl(h + degrees, s, l, alpha(argb))
    }

    /**
     * Complementary color, hue rotated half a turn.
     */
    public fun complement(argb: Long): Long = rotateHue(argb, 180.0)

    /**
     * Grayscale version keeping luminance.
     */
    public fun grayscale(argb: Long): Long {
        val gray =
            kotlin.math
                .round(
                    0.299 * red(argb) + 0.587 * green(argb) + 0.114 * blue(argb),
                ).toInt()
        return argb(alpha(argb), gray, gray, gray)
    }
}

/**
 * Convenience constructors keeping call sites short.
 */
public object MtValues {
    public fun text(value: String): MtValue = MtValue.Text(value)

    public fun number(value: Double): MtValue = MtValue.Number(value)

    public fun number(value: Int): MtValue = MtValue.Number(value.toDouble())

    public fun bool(value: Boolean): MtValue = MtValue.Bool(value)

    public fun color(argb: Long): MtValue = MtValue.Color(argb)

    public fun colorHex(hex: String): MtValue =
        MtValue.Color(MtColors.parse(hex) ?: throw IllegalArgumentException("Bad color: " + hex))

    public fun token(name: String): MtValue = MtValue.TokenRef(name)

    public fun binding(path: String): MtValue = MtValue.Binding(path)

    public fun list(items: List<MtValue>): MtValue = MtValue.ListValue(items)

    public fun listOf(vararg items: MtValue): MtValue = MtValue.ListValue(items.toList())

    public fun map(entries: Map<String, MtValue>): MtValue = MtValue.MapValue(entries)

    /**
     * Converts plain Kotlin values into neutral values.
     */
    public fun of(raw: Any?): MtValue =
        when (raw) {
            null -> MtValue.Null
            is MtValue -> raw
            is String -> MtValue.Text(raw)
            is Boolean -> MtValue.Bool(raw)
            is Int -> MtValue.Number(raw.toDouble())
            is Long -> MtValue.Number(raw.toDouble())
            is Double -> MtValue.Number(raw)
            is Float -> MtValue.Number(raw.toDouble())
            is List<*> -> MtValue.ListValue(raw.map { of(it) })
            is Map<*, *> -> MtValue.MapValue(raw.entries.associate { it.key.toString() to of(it.value) })
            else -> MtValue.Text(raw.toString())
        }

    /**
     * Parses a literal written by a user in an editor field.
     */
    public fun parseLiteral(raw: String): MtValue {
        val text = raw.trim()
        return when {
            text.isEmpty() || text == "null" -> {
                MtValue.Null
            }

            text == "true" -> {
                MtValue.Bool(true)
            }

            text == "false" -> {
                MtValue.Bool(false)
            }

            text.startsWith("{") && text.endsWith("}") && !text.contains(':') -> {
                MtValue.TokenRef(text.substring(1, text.length - 1).trim())
            }

            text.startsWith("$" + "{") && text.endsWith("}") -> {
                MtValue.Binding(text.substring(2, text.length - 1).trim())
            }

            text.startsWith("#") && MtColors.parseHex(text) != null -> {
                MtValue.Color(MtColors.parseHex(text)!!)
            }

            text.toDoubleOrNull() != null -> {
                MtValue.Number(text.toDouble())
            }

            text.length >= 2 && text.first() == '"' && text.last() == '"' -> {
                MtValue.Text(text.substring(1, text.length - 1))
            }

            else -> {
                MtValue.Text(text)
            }
        }
    }
}
