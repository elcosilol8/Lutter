package dev.rotalex.lutter.runtime.multitarget.deepening
import dev.rotalex.lutter.runtime.multitarget.MtColor
import kotlin.math.pow

/**
 * HSL color: hue degrees, saturation and lightness in unit range.
 */
public data class DpHsl(
    public val hue: Double,
    public val saturation: Double,
    public val lightness: Double,
    public val alpha: Double = 1.0,
)

/**
 * HSV/HSB color.
 */
public data class DpHsv(
    public val hue: Double,
    public val saturation: Double,
    public val value: Double,
    public val alpha: Double = 1.0,
)

/**
 * CIE L*a*b* color (D65).
 */
public data class DpLab(
    public val lightness: Double,
    public val a: Double,
    public val b: Double,
)

/**
 * Color science for theming: HSL/HSV/Lab conversion, WCAG contrast,
 * tonal palette generation from a seed, harmonies, blending modes
 * and color-vision-deficiency simulation.
 */
public object DpColorScience {
    /**
     * Builds a color from 0..255 channels.
     */
    public fun rgb(
        red: Int,
        green: Int,
        blue: Int,
        alpha: Int = 255,
    ): MtColor =
        MtColor(
            alpha.coerceIn(0, 255),
            red.coerceIn(0, 255),
            green.coerceIn(0, 255),
            blue.coerceIn(0, 255),
        )

    /**
     * Parses #RGB, #RRGGBB, #AARRGGBB or a named CSS color subset.
     */
    public fun parse(raw: String): MtColor? {
        val named = NAMED[raw.trim().lowercase()]
        if (named != null) return named
        return DpConverters.parseHexColor(raw).valueOrNull()
    }

    private val NAMED: Map<String, MtColor> =
        mapOf(
            "black" to rgb(0, 0, 0),
            "white" to rgb(255, 255, 255),
            "red" to rgb(255, 0, 0),
            "green" to rgb(0, 128, 0),
            "blue" to rgb(0, 0, 255),
            "yellow" to rgb(255, 255, 0),
            "cyan" to rgb(0, 255, 255),
            "magenta" to rgb(255, 0, 255),
            "gray" to rgb(128, 128, 128),
            "grey" to rgb(128, 128, 128),
            "orange" to rgb(255, 165, 0),
            "purple" to rgb(128, 0, 128),
            "pink" to rgb(255, 192, 203),
            "brown" to rgb(165, 42, 42),
            "transparent" to rgb(0, 0, 0, 0),
        )

    /**
     * Hex string #AARRGGBB.
     */
    public fun toHex(color: MtColor): String =
        "#" +
            color
                .toArgb()
                .toString(16)
                .uppercase()
                .padStart(8, '0')

    /**
     * Converts to HSL.
     */
    public fun toHsl(color: MtColor): DpHsl {
        val r = color.red / 255.0
        val g = color.green / 255.0
        val b = color.blue / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val lightness = (max + min) / 2.0
        val delta = max - min
        val saturation =
            when {
                delta == 0.0 -> 0.0
                lightness > 0.5 -> delta / (2.0 - max - min)
                else -> delta / (max + min)
            }
        return DpHsl(hueOf(r, g, b, max, delta), saturation, lightness, color.alpha / 255.0)
    }

    /**
     * Converts from HSL.
     */
    public fun fromHsl(hsl: DpHsl): MtColor {
        val h = DpMath.wrap(hsl.hue, 0.0, 360.0) / 360.0
        val s = DpMath.clamp01(hsl.saturation)
        val l = DpMath.clamp01(hsl.lightness)
        if (s == 0.0) {
            val gray = kotlin.math.round(l * 255).toInt()
            return rgb(gray, gray, gray, kotlin.math.round(hsl.alpha * 255).toInt())
        }
        val q = if (l < 0.5) l * (1.0 + s) else l + s - l * s
        val p = 2.0 * l - q

        fun channel(t0: Double): Int {
            var t = t0
            if (t < 0.0) t += 1.0
            if (t > 1.0) t -= 1.0
            val value =
                when {
                    t < 1.0 / 6.0 -> p + (q - p) * 6.0 * t
                    t < 1.0 / 2.0 -> q
                    t < 2.0 / 3.0 -> p + (q - p) * (2.0 / 3.0 - t) * 6.0
                    else -> p
                }
            return kotlin.math.round(value * 255).toInt()
        }
        return rgb(
            channel(h + 1.0 / 3.0),
            channel(h),
            channel(h - 1.0 / 3.0),
            kotlin.math.round(hsl.alpha * 255).toInt(),
        )
    }

    /**
     * Converts to HSV.
     */
    public fun toHsv(color: MtColor): DpHsv {
        val r = color.red / 255.0
        val g = color.green / 255.0
        val b = color.blue / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min
        val saturation = if (max == 0.0) 0.0 else delta / max
        return DpHsv(hueOf(r, g, b, max, delta), saturation, max, color.alpha / 255.0)
    }

    /**
     * Converts from HSV.
     */
    public fun fromHsv(hsv: DpHsv): MtColor {
        val h = DpMath.wrap(hsv.hue, 0.0, 360.0) / 60.0
        val s = DpMath.clamp01(hsv.saturation)
        val v = DpMath.clamp01(hsv.value)
        val c = v * s
        val x = c * (1.0 - kotlin.math.abs(h % 2.0 - 1.0))
        val m = v - c
        val (r, g, b) =
            when (h.toInt()) {
                0 -> Triple(c, x, 0.0)
                1 -> Triple(x, c, 0.0)
                2 -> Triple(0.0, c, x)
                3 -> Triple(0.0, x, c)
                4 -> Triple(x, 0.0, c)
                else -> Triple(c, 0.0, x)
            }
        return rgb(
            kotlin.math.round((r + m) * 255).toInt(),
            kotlin.math.round((g + m) * 255).toInt(),
            kotlin.math.round((b + m) * 255).toInt(),
            kotlin.math.round(hsv.alpha * 255).toInt(),
        )
    }

    private fun hueOf(
        r: Double,
        g: Double,
        b: Double,
        max: Double,
        delta: Double,
    ): Double {
        if (delta == 0.0) return 0.0
        val hue =
            when (max) {
                r -> 60.0 * (((g - b) / delta) % 6.0)
                g -> 60.0 * ((b - r) / delta + 2.0)
                else -> 60.0 * ((r - g) / delta + 4.0)
            }
        return DpMath.wrap(hue, 0.0, 360.0)
    }

    /**
     * Converts to CIE Lab (D65 illuminant).
     */
    public fun toLab(color: MtColor): DpLab {
        fun linear(channel: Int): Double {
            val v = channel / 255.0
            return if (v <= 0.04045) {
                v / 12.92
            } else {
                ((v + 0.055) / 1.055).pow(2.4)
            }
        }
        val r = linear(color.red)
        val g = linear(color.green)
        val b = linear(color.blue)
        val x = (r * 0.4124 + g * 0.3576 + b * 0.1805) / 0.95047
        val y = r * 0.2126 + g * 0.7152 + b * 0.0722
        val z = (r * 0.0193 + g * 0.1192 + b * 0.9505) / 1.08883

        fun f(t: Double): Double = if (t > 0.008856) t.pow(1.0 / 3.0) else 7.787 * t + 16.0 / 116.0
        val fx = f(x)
        val fy = f(y)
        val fz = f(z)
        return DpLab(116.0 * fy - 16.0, 500.0 * (fx - fy), 200.0 * (fy - fz))
    }

    /**
     * Perceptual color difference (CIE76 delta E).
     */
    public fun deltaE(
        first: MtColor,
        second: MtColor,
    ): Double {
        val a = toLab(first)
        val b = toLab(second)
        val dl = a.lightness - b.lightness
        val da = a.a - b.a
        val db = a.b - b.b
        return kotlin.math.sqrt(dl * dl + da * da + db * db)
    }

    /**
     * Relative luminance per WCAG.
     */
    public fun luminance(color: MtColor): Double = color.luminance()

    /**
     * WCAG contrast ratio between two colors (1..21).
     */
    public fun contrastRatio(
        first: MtColor,
        second: MtColor,
    ): Double = first.contrastRatio(second)

    /**
     * True when contrast meets WCAG AA for normal text (4.5).
     */
    public fun meetsAa(
        foreground: MtColor,
        background: MtColor,
        largeText: Boolean = false,
    ): Boolean = contrastRatio(foreground, background) >= if (largeText) 3.0 else 4.5

    /**
     * True when contrast meets WCAG AAA (7, or 4.5 for large text).
     */
    public fun meetsAaa(
        foreground: MtColor,
        background: MtColor,
        largeText: Boolean = false,
    ): Boolean = contrastRatio(foreground, background) >= if (largeText) 4.5 else 7.0

    /**
     * Picks black or white text for best contrast on [background].
     */
    public fun bestOnColor(background: MtColor): MtColor {
        val black = rgb(0, 0, 0)
        val white = rgb(255, 255, 255)
        return if (contrastRatio(black, background) >= contrastRatio(white, background)) {
            black
        } else {
            white
        }
    }

    /**
     * Adjusts lightness, saturation and alpha in HSL space.
     * [lighten] and [saturate] are deltas in unit range.
     */
    public fun adjust(
        color: MtColor,
        lighten: Double = 0.0,
        alpha: Double? = null,
        saturate: Double = 0.0,
        hueShift: Double = 0.0,
    ): MtColor {
        val hsl = toHsl(color)
        return fromHsl(
            hsl.copy(
                hue = hsl.hue + hueShift,
                saturation = DpMath.clamp01(hsl.saturation + saturate),
                lightness = DpMath.clamp01(hsl.lightness + lighten),
                alpha = alpha?.let { DpMath.clamp01(it) } ?: hsl.alpha,
            ),
        )
    }

    /**
     * Tonal palette: the seed hue/saturation at standard lightness
     * stops, keyed by tone (0 black to 100 white).
     */
    public fun tonalPalette(seed: MtColor): Map<Int, MtColor> {
        val hsl = toHsl(seed)
        val tones = listOf(0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 95, 99, 100)
        return tones.associateWith { tone ->
            fromHsl(hsl.copy(lightness = tone / 100.0, alpha = 1.0))
        }
    }

    /**
     * Color harmonies from a seed: complementary, analogous,
     * triadic, tetradic and split-complementary sets.
     */
    public fun harmony(
        seed: MtColor,
        kind: DpHarmony,
    ): List<MtColor> {
        val hsl = toHsl(seed)
        val shifts =
            when (kind) {
                DpHarmony.Complementary -> listOf(0.0, 180.0)

                DpHarmony.Analogous -> listOf(-30.0, 0.0, 30.0)

                DpHarmony.Triadic -> listOf(0.0, 120.0, 240.0)

                DpHarmony.Tetradic -> listOf(0.0, 90.0, 180.0, 270.0)

                DpHarmony.SplitComplementary -> listOf(0.0, 150.0, 210.0)

                DpHarmony.Monochromatic -> return listOf(
                    adjust(seed, lighten = -0.2),
                    seed,
                    adjust(seed, lighten = 0.15),
                    adjust(seed, lighten = 0.3),
                )
            }
        return shifts.map { fromHsl(hsl.copy(hue = hsl.hue + it)) }
    }

    /**
     * Alpha-composites [foreground] over [background].
     */
    public fun compositeOver(
        foreground: MtColor,
        background: MtColor,
    ): MtColor {
        val fa = foreground.alpha / 255.0
        val ba = background.alpha / 255.0
        val outAlpha = fa + ba * (1.0 - fa)
        if (outAlpha == 0.0) return rgb(0, 0, 0, 0)

        fun channel(
            f: Int,
            b: Int,
        ): Int = kotlin.math.round((f * fa + b * ba * (1.0 - fa)) / outAlpha).toInt()
        return rgb(
            channel(foreground.red, background.red),
            channel(foreground.green, background.green),
            channel(foreground.blue, background.blue),
            kotlin.math.round(outAlpha * 255).toInt(),
        )
    }

    /**
     * Simulates color vision deficiency with the Machado matrices
     * (severity 1.0).
     */
    public fun simulateDeficiency(
        color: MtColor,
        kind: DpColorVision,
    ): MtColor {
        val matrix =
            when (kind) {
                DpColorVision.Protanopia -> {
                    doubleArrayOf(
                        0.567,
                        0.433,
                        0.0,
                        0.558,
                        0.442,
                        0.0,
                        0.0,
                        0.242,
                        0.758,
                    )
                }

                DpColorVision.Deuteranopia -> {
                    doubleArrayOf(
                        0.625,
                        0.375,
                        0.0,
                        0.7,
                        0.3,
                        0.0,
                        0.0,
                        0.3,
                        0.7,
                    )
                }

                DpColorVision.Tritanopia -> {
                    doubleArrayOf(
                        0.95,
                        0.05,
                        0.0,
                        0.0,
                        0.433,
                        0.567,
                        0.0,
                        0.475,
                        0.525,
                    )
                }

                DpColorVision.Achromatopsia -> {
                    doubleArrayOf(
                        0.299,
                        0.587,
                        0.114,
                        0.299,
                        0.587,
                        0.114,
                        0.299,
                        0.587,
                        0.114,
                    )
                }
            }

        fun apply(row: Int): Int {
            val value =
                matrix[row * 3] * color.red +
                    matrix[row * 3 + 1] * color.green +
                    matrix[row * 3 + 2] * color.blue
            return kotlin.math
                .round(value)
                .toInt()
                .coerceIn(0, 255)
        }
        return rgb(apply(0), apply(1), apply(2), color.alpha)
    }

    /**
     * True when two colors remain distinguishable under a deficiency
     * (delta E above a just-noticeable threshold).
     */
    public fun distinguishableUnder(
        first: MtColor,
        second: MtColor,
        kind: DpColorVision,
        threshold: Double = 12.0,
    ): Boolean =
        deltaE(
            simulateDeficiency(first, kind),
            simulateDeficiency(second, kind),
        ) >= threshold
}

/**
 * Harmony kinds.
 */
public enum class DpHarmony {
    Complementary,
    Analogous,
    Triadic,
    Tetradic,
    SplitComplementary,
    Monochromatic,
}

/**
 * Color vision deficiency kinds.
 */
public enum class DpColorVision {
    Protanopia,
    Deuteranopia,
    Tritanopia,
    Achromatopsia,
}

/**
 * Blend modes applied per channel in sRGB space.
 */
public enum class DpBlendMode {
    Normal,
    Multiply,
    Screen,
    Overlay,
    Darken,
    Lighten,
    Difference,
    Exclusion,
    ColorDodge,
    ColorBurn,
    HardLight,
    SoftLight,
}

/**
 * Applies blend modes between two colors.
 */
public object DpBlending {
    /**
     * Blends [foreground] over [background] with [mode] and opacity.
     */
    public fun blend(
        foreground: MtColor,
        background: MtColor,
        mode: DpBlendMode,
        opacity: Double = 1.0,
    ): MtColor {
        fun channel(
            f: Int,
            b: Int,
        ): Int {
            val x = f / 255.0
            val y = b / 255.0
            val result =
                when (mode) {
                    DpBlendMode.Normal -> {
                        x
                    }

                    DpBlendMode.Multiply -> {
                        x * y
                    }

                    DpBlendMode.Screen -> {
                        1.0 - (1.0 - x) * (1.0 - y)
                    }

                    DpBlendMode.Overlay -> {
                        if (y < 0.5) 2.0 * x * y else 1.0 - 2.0 * (1.0 - x) * (1.0 - y)
                    }

                    DpBlendMode.Darken -> {
                        minOf(x, y)
                    }

                    DpBlendMode.Lighten -> {
                        maxOf(x, y)
                    }

                    DpBlendMode.Difference -> {
                        kotlin.math.abs(x - y)
                    }

                    DpBlendMode.Exclusion -> {
                        x + y - 2.0 * x * y
                    }

                    DpBlendMode.ColorDodge -> {
                        if (x >= 1.0) 1.0 else minOf(1.0, y / (1.0 - x))
                    }

                    DpBlendMode.ColorBurn -> {
                        if (x <= 0.0) 0.0 else maxOf(0.0, 1.0 - (1.0 - y) / x)
                    }

                    DpBlendMode.HardLight -> {
                        if (x < 0.5) 2.0 * x * y else 1.0 - 2.0 * (1.0 - x) * (1.0 - y)
                    }

                    DpBlendMode.SoftLight -> {
                        val d =
                            if (y <= 0.25) {
                                ((16.0 * y - 12.0) * y + 4.0) * y
                            } else {
                                kotlin.math.sqrt(y)
                            }
                        if (x <= 0.5) {
                            y - (1.0 - 2.0 * x) * y * (1.0 - y)
                        } else {
                            y + (2.0 * x - 1.0) * (d - y)
                        }
                    }
                }
            val mixed = DpMath.lerp(y, result, DpMath.clamp01(opacity))
            return kotlin.math.round(DpMath.clamp01(mixed) * 255).toInt()
        }
        return MtColor(
            alpha = foreground.alpha,
            red = channel(foreground.red, background.red),
            green = channel(foreground.green, background.green),
            blue = channel(foreground.blue, background.blue),
        )
    }

    /**
     * Gradient stops sampled at [count] evenly spaced positions.
     */
    public fun gradient(
        stops: List<Pair<Double, MtColor>>,
        count: Int,
    ): List<MtColor> {
        if (stops.isEmpty() || count <= 0) return emptyList()
        val sorted = stops.sortedBy { it.first }
        return (0 until count).map { index ->
            val t = if (count == 1) 0.0 else index.toDouble() / (count - 1)
            sampleGradient(sorted, t)
        }
    }

    /**
     * Gradient color at [fraction].
     */
    public fun sampleGradient(
        stops: List<Pair<Double, MtColor>>,
        fraction: Double,
    ): MtColor {
        if (stops.isEmpty()) return MtColor(255, 0, 0, 0)
        val sorted = stops.sortedBy { it.first }
        if (fraction <= sorted.first().first) return sorted.first().second
        if (fraction >= sorted.last().first) return sorted.last().second
        var index = 0
        while (index < sorted.size - 1 && sorted[index + 1].first < fraction) index += 1
        val (fromPos, fromColor) = sorted[index]
        val (toPos, toColor) = sorted[index + 1]
        val local = (fraction - fromPos) / (toPos - fromPos)
        return DpInterpolators.colorLinear.interpolate(fromColor, toColor, local)
    }
}
