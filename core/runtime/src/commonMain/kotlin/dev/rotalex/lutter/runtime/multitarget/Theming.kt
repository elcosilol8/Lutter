package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * Color math and theme token resolution. Colors are packed
 * alpha-red-green-blue longs, matching the IR color value. Token
 * resolution follows reference chains with cycle detection and falls
 * back through a parent theme, then to built-in defaults.
 *
 * An sRGB color with 8-bit channels. Conversions to and from
 * HSL and relative luminance follow the WCAG definitions.
 */
public data class MtColor(
    public val alpha: Int,
    public val red: Int,
    public val green: Int,
    public val blue: Int,
) {
    /**
     * Packed alpha-red-green-blue long.
     */
    public fun toArgb(): Long =
        ((alpha.toLong() and 0xFF) shl 24) or ((red.toLong() and 0xFF) shl 16) or
            ((green.toLong() and 0xFF) shl 8) or (blue.toLong() and 0xFF)

    /**
     * IR color value wrapping this color.
     */
    public fun toValue(): MtValue.Color = MtValue.Color(toArgb())

    /**
     * Hex text, with alpha only when not opaque.
     */
    public fun toHex(): String {
        val rgb =
            red.toString(16).padStart(2, '0') +
                green.toString(16).padStart(2, '0') +
                blue.toString(16).padStart(2, '0')
        return if (alpha == 255) {
            "#" + rgb.uppercase()
        } else {
            "#" + alpha.toString(16).padStart(2, '0').uppercase() + rgb.uppercase()
        }
    }

    /**
     * Copy with a new alpha channel, clamped.
     */
    public fun withAlpha(value: Int): MtColor = copy(alpha = value.coerceIn(0, 255))

    /**
     * Copy with opacity fraction zero to one applied to alpha.
     */
    public fun withOpacity(fraction: Double): MtColor =
        withAlpha(
            round(alpha * fraction.coerceIn(0.0, 1.0)).toInt(),
        )

    /**
     * Linear blend towards [other] by [fraction].
     */
    public fun blend(
        other: MtColor,
        fraction: Double,
    ): MtColor {
        val t = fraction.coerceIn(0.0, 1.0)

        fun channel(
            a: Int,
            b: Int,
        ): Int = round(a + (b - a) * t).toInt()
        return MtColor(
            channel(alpha, other.alpha),
            channel(red, other.red),
            channel(green, other.green),
            channel(blue, other.blue),
        )
    }

    /**
     * Blends towards white by [fraction].
     */
    public fun lighten(fraction: Double): MtColor = blend(White, fraction)

    /**
     * Blends towards black by [fraction].
     */
    public fun darken(fraction: Double): MtColor = blend(Black, fraction)

    /**
     * WCAG relative luminance, zero for black, one for white.
     */
    public fun luminance(): Double {
        fun linear(channel: Int): Double {
            val v = channel / 255.0
            return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(red) + 0.7152 * linear(green) + 0.0722 * linear(blue)
    }

    /**
     * Contrast ratio against [other], one to twenty-one.
     */
    public fun contrastRatio(other: MtColor): Double {
        val a = luminance()
        val b = other.luminance()
        val lighter = max(a, b)
        val darker = min(a, b)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /**
     * True when white text reads better than black on this color.
     */
    public val isDark: Boolean get() = luminance() < 0.179

    /**
     * Black or white, whichever contrasts more against this color.
     */
    public fun contentColor(): MtColor = if (contrastRatio(White) >= contrastRatio(Black)) White else Black

    /**
     * Hue in degrees, zero to three sixty.
     */
    public fun hue(): Double {
        val r = red / 255.0
        val g = green / 255.0
        val b = blue / 255.0
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        if (delta == 0.0) return 0.0
        val h =
            when (maxC) {
                r -> 60.0 * (((g - b) / delta) % 6.0)
                g -> 60.0 * ((b - r) / delta + 2.0)
                else -> 60.0 * ((r - g) / delta + 4.0)
            }
        return if (h < 0.0) h + 360.0 else h
    }

    /**
     * HSL saturation, zero to one.
     */
    public fun saturation(): Double {
        val r = red / 255.0
        val g = green / 255.0
        val b = blue / 255.0
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        if (delta == 0.0) return 0.0
        val lightness = (maxC + minC) / 2.0
        return delta / (1.0 - abs(2.0 * lightness - 1.0))
    }

    /**
     * HSL lightness, zero to one.
     */
    public fun lightness(): Double {
        val r = red / 255.0
        val g = green / 255.0
        val b = blue / 255.0
        return (max(r, max(g, b)) + min(r, min(g, b))) / 2.0
    }

    /**
     * Copy with hue rotated by [degrees].
     */
    public fun rotateHue(degrees: Double): MtColor = fromHsl(hue() + degrees, saturation(), lightness(), alpha)

    /**
     * Copy with saturation scaled by [factor].
     */
    public fun saturate(factor: Double): MtColor =
        fromHsl(hue(), (saturation() * factor).coerceIn(0.0, 1.0), lightness(), alpha)

    /**
     * Grayscale version keeping lightness.
     */
    public fun grayscale(): MtColor {
        val gray = round(lightness() * 255.0).toInt()
        return MtColor(alpha, gray, gray, gray)
    }

    /**
     * Channel-wise inverse, alpha kept.
     */
    public fun inverted(): MtColor = MtColor(alpha, 255 - red, 255 - green, 255 - blue)

    /**
     * Composites this color over [background] using its alpha,
     *     as a translucent surface over the page would appear.
     */
    public fun over(background: MtColor): MtColor {
        val t = alpha / 255.0

        fun channel(
            fg: Int,
            bg: Int,
        ): Int = round(fg * t + bg * (1.0 - t)).toInt()
        return MtColor(
            255,
            channel(red, background.red),
            channel(green, background.green),
            channel(blue, background.blue),
        )
    }

    public companion object {
        /**
         * Opaque white.
         */
        public val White: MtColor = MtColor(255, 255, 255, 255)

        /**
         * Opaque black.
         */
        public val Black: MtColor = MtColor(255, 0, 0, 0)

        /**
         * Fully transparent black.
         */
        public val Transparent: MtColor = MtColor(0, 0, 0, 0)

        /**
         * Unpacks a packed alpha-red-green-blue long.
         */
        public fun fromArgb(argb: Long): MtColor =
            MtColor(
                alpha = ((argb shr 24) and 0xFF).toInt(),
                red = ((argb shr 16) and 0xFF).toInt(),
                green = ((argb shr 8) and 0xFF).toInt(),
                blue = (argb and 0xFF).toInt(),
            )

        /**
         * Parses hex text of 3, 6 or 8 digits, a named color,
         *         or rgb and rgba functional notation. Null when unparseable.
         */
        public fun parse(raw: String): MtColor? {
            val text = raw.trim()
            MtNamedColors.byName(text.lowercase())?.let { return it }
            if (text.startsWith("#")) {
                val hex = text.substring(1).toLongOrNull(16) ?: return null
                return fromArgb(normalizeArgb(hex, text.length - 1))
            }
            if (text.startsWith("rgb")) {
                val inside = text.substringAfter('(').substringBefore(')')
                val parts = inside.split(',').map { it.trim() }
                if (parts.size < 3) return null
                val r = parts[0].toIntOrNull() ?: return null
                val g = parts[1].toIntOrNull() ?: return null
                val b = parts[2].toIntOrNull() ?: return null
                val a =
                    if (parts.size > 3) {
                        val rawAlpha = parts[3].toDoubleOrNull() ?: 1.0
                        if (rawAlpha <= 1.0) round(rawAlpha * 255.0).toInt() else rawAlpha.toInt()
                    } else {
                        255
                    }
                return MtColor(a.coerceIn(0, 255), r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
            }
            return null
        }

        /**
         * Builds a color from HSL components.
         */
        public fun fromHsl(
            hueDegrees: Double,
            saturation: Double,
            lightness: Double,
            alpha: Int = 255,
        ): MtColor {
            val h = ((hueDegrees % 360.0) + 360.0) % 360.0
            val s = saturation.coerceIn(0.0, 1.0)
            val l = lightness.coerceIn(0.0, 1.0)
            val chroma = (1.0 - abs(2.0 * l - 1.0)) * s
            val x = chroma * (1.0 - abs((h / 60.0) % 2.0 - 1.0))
            val m = l - chroma / 2.0
            val (r, g, b) =
                when {
                    h < 60.0 -> Triple(chroma, x, 0.0)
                    h < 120.0 -> Triple(x, chroma, 0.0)
                    h < 180.0 -> Triple(0.0, chroma, x)
                    h < 240.0 -> Triple(0.0, x, chroma)
                    h < 300.0 -> Triple(x, 0.0, chroma)
                    else -> Triple(chroma, 0.0, x)
                }
            return MtColor(
                alpha.coerceIn(0, 255),
                round((r + m) * 255.0).toInt().coerceIn(0, 255),
                round((g + m) * 255.0).toInt().coerceIn(0, 255),
                round((b + m) * 255.0).toInt().coerceIn(0, 255),
            )
        }

        /**
         * Tonal steps of a seed color at the given lightness
         *         values, keeping hue and saturation.
         */
        public fun tonalPalette(
            seed: MtColor,
            steps: List<Double>,
        ): List<MtColor> = steps.map { fromHsl(seed.hue(), seed.saturation(), it, seed.alpha) }
    }
}

/**
 * Named colors accepted in color props and tokens.
 */
public object MtNamedColors {
/**
     * Name to packed color map.
     */
    public val all: Map<String, Long> =
        mapOf(
            "aliceblue" to 0xFFF0F8FFL,
            "antiquewhite" to 0xFFFAEBD7L,
            "aqua" to 0xFF00FFFFL,
            "aquamarine" to 0xFF7FFFD4L,
            "azure" to 0xFFF0FFFFL,
            "beige" to 0xFFF5F5DCL,
            "bisque" to 0xFFFFE4C4L,
            "black" to 0xFF000000L,
            "blanchedalmond" to 0xFFFFEBCDL,
            "blue" to 0xFF0000FFL,
            "blueviolet" to 0xFF8A2BE2L,
            "brown" to 0xFFA52A2AL,
            "burlywood" to 0xFFDEB887L,
            "cadetblue" to 0xFF5F9EA0L,
            "chartreuse" to 0xFF7FFF00L,
            "chocolate" to 0xFFD2691EL,
            "coral" to 0xFFFF7F50L,
            "cornflowerblue" to 0xFF6495EDL,
            "cornsilk" to 0xFFFFF8DCL,
            "crimson" to 0xFFDC143CL,
            "cyan" to 0xFF00FFFFL,
            "darkblue" to 0xFF00008BL,
            "darkcyan" to 0xFF008B8BL,
            "darkgoldenrod" to 0xFFB8860BL,
            "darkgray" to 0xFFA9A9A9L,
            "darkgreen" to 0xFF006400L,
            "darkkhaki" to 0xFFBDB76BL,
            "darkmagenta" to 0xFF8B008BL,
            "darkolivegreen" to 0xFF556B2FL,
            "darkorange" to 0xFFFF8C00L,
            "darkorchid" to 0xFF9932CCL,
            "darkred" to 0xFF8B0000L,
            "darksalmon" to 0xFFE9967AL,
            "darkseagreen" to 0xFF8FBC8FL,
            "darkslateblue" to 0xFF483D8BL,
            "darkslategray" to 0xFF2F4F4FL,
            "darkturquoise" to 0xFF00CED1L,
            "darkviolet" to 0xFF9400D3L,
            "deeppink" to 0xFFFF1493L,
            "deepskyblue" to 0xFF00BFFFL,
            "dimgray" to 0xFF696969L,
            "dodgerblue" to 0xFF1E90FFL,
            "firebrick" to 0xFFB22222L,
            "floralwhite" to 0xFFFFFAF0L,
            "forestgreen" to 0xFF228B22L,
            "fuchsia" to 0xFFFF00FFL,
            "gainsboro" to 0xFFDCDCDCL,
            "ghostwhite" to 0xFFF8F8FFL,
            "gold" to 0xFFFFD700L,
            "goldenrod" to 0xFFDAA520L,
            "gray" to 0xFF808080L,
            "green" to 0xFF008000L,
            "greenyellow" to 0xFFADFF2FL,
            "honeydew" to 0xFFF0FFF0L,
            "hotpink" to 0xFFFF69B4L,
            "indianred" to 0xFFCD5C5CL,
            "indigo" to 0xFF4B0082L,
            "ivory" to 0xFFFFFFF0L,
            "khaki" to 0xFFF0E68CL,
            "lavender" to 0xFFE6E6FAL,
            "lavenderblush" to 0xFFFFF0F5L,
            "lawngreen" to 0xFF7CFC00L,
            "lemonchiffon" to 0xFFFFFACDL,
            "lightblue" to 0xFFADD8E6L,
            "lightcoral" to 0xFFF08080L,
            "lightcyan" to 0xFFE0FFFFL,
            "lightgoldenrodyellow" to 0xFFFAFAD2L,
            "lightgray" to 0xFFD3D3D3L,
            "lightgreen" to 0xFF90EE90L,
            "lightpink" to 0xFFFFB6C1L,
            "lightsalmon" to 0xFFFFA07AL,
            "lightseagreen" to 0xFF20B2AAL,
            "lightskyblue" to 0xFF87CEFAL,
            "lightslategray" to 0xFF778899L,
            "lightsteelblue" to 0xFFB0C4DEL,
            "lightyellow" to 0xFFFFFFE0L,
            "lime" to 0xFF00FF00L,
            "limegreen" to 0xFF32CD32L,
            "linen" to 0xFFFAF0E6L,
            "magenta" to 0xFFFF00FFL,
            "maroon" to 0xFF800000L,
            "mediumaquamarine" to 0xFF66CDAAL,
            "mediumblue" to 0xFF0000CDL,
            "mediumorchid" to 0xFFBA55D3L,
            "mediumpurple" to 0xFF9370DBL,
            "mediumseagreen" to 0xFF3CB371L,
            "mediumslateblue" to 0xFF7B68EEL,
            "mediumspringgreen" to 0xFF00FA9AL,
            "mediumturquoise" to 0xFF48D1CCL,
            "mediumvioletred" to 0xFFC71585L,
            "midnightblue" to 0xFF191970L,
            "mintcream" to 0xFFF5FFFAL,
            "mistyrose" to 0xFFFFE4E1L,
            "moccasin" to 0xFFFFE4B5L,
            "navajowhite" to 0xFFFFDEADL,
            "navy" to 0xFF000080L,
            "oldlace" to 0xFFFDF5E6L,
            "olive" to 0xFF808000L,
            "olivedrab" to 0xFF6B8E23L,
            "orange" to 0xFFFFA500L,
            "orangered" to 0xFFFF4500L,
            "orchid" to 0xFFDA70D6L,
            "palegoldenrod" to 0xFFEEE8AAL,
            "palegreen" to 0xFF98FB98L,
            "paleturquoise" to 0xFFAFEEEEL,
            "palevioletred" to 0xFFDB7093L,
            "papayawhip" to 0xFFFFEFD5L,
            "peachpuff" to 0xFFFFDAB9L,
            "peru" to 0xFFCD853FL,
            "pink" to 0xFFFFC0CBL,
            "plum" to 0xFFDDA0DDL,
            "powderblue" to 0xFFB0E0E6L,
            "purple" to 0xFF800080L,
            "rebeccapurple" to 0xFF663399L,
            "red" to 0xFFFF0000L,
            "rosybrown" to 0xFFBC8F8FL,
            "royalblue" to 0xFF4169E1L,
            "saddlebrown" to 0xFF8B4513L,
            "salmon" to 0xFFFA8072L,
            "sandybrown" to 0xFFF4A460L,
            "seagreen" to 0xFF2E8B57L,
            "seashell" to 0xFFFFF5EEL,
            "sienna" to 0xFFA0522DL,
            "silver" to 0xFFC0C0C0L,
            "skyblue" to 0xFF87CEEBL,
            "slateblue" to 0xFF6A5ACDL,
            "slategray" to 0xFF708090L,
            "snow" to 0xFFFFFAFAL,
            "springgreen" to 0xFF00FF7FL,
            "steelblue" to 0xFF4682B4L,
            "tan" to 0xFFD2B48CL,
            "teal" to 0xFF008080L,
            "thistle" to 0xFFD8BFD8L,
            "tomato" to 0xFFFF6347L,
            "turquoise" to 0xFF40E0D0L,
            "violet" to 0xFFEE82EEL,
            "wheat" to 0xFFF5DEB3L,
            "white" to 0xFFFFFFFFL,
            "whitesmoke" to 0xFFF5F5F5L,
            "yellow" to 0xFFFFFF00L,
            "yellowgreen" to 0xFF9ACD32L,
            "transparent" to 0x00000000L,
        )

/**
     * Looks up a color by lowercase name.
     */
    public fun byName(name: String): MtColor? = all[name]?.let { MtColor.fromArgb(it) }

/**
     * Every known color name, sorted.
     */
    public fun names(): List<String> = all.keys.sorted()
}

/**
 * Built-in token sets. A document theme overrides individual
 * tokens; missing tokens fall back to these defaults so painting
 * always has a color, a radius and a text size.
 */
public object MtDefaultTokens {
/**
     * Default light color tokens.
     */
    public val lightColors: Map<String, MtValue> =
        mapOf(
            "color.primary" to MtValue.Color(0xFF6750A4L),
            "color.onPrimary" to MtValue.Color(0xFFFFFFFFL),
            "color.primaryContainer" to MtValue.Color(0xFFEADDFFL),
            "color.onPrimaryContainer" to MtValue.Color(0xFF21005DL),
            "color.secondary" to MtValue.Color(0xFF625B71L),
            "color.onSecondary" to MtValue.Color(0xFFFFFFFFL),
            "color.secondaryContainer" to MtValue.Color(0xFFE8DEF8L),
            "color.onSecondaryContainer" to MtValue.Color(0xFF1D192BL),
            "color.tertiary" to MtValue.Color(0xFF7D5260L),
            "color.onTertiary" to MtValue.Color(0xFFFFFFFFL),
            "color.tertiaryContainer" to MtValue.Color(0xFFFFD8E4L),
            "color.onTertiaryContainer" to MtValue.Color(0xFF31111DL),
            "color.error" to MtValue.Color(0xFFB3261EL),
            "color.onError" to MtValue.Color(0xFFFFFFFFL),
            "color.errorContainer" to MtValue.Color(0xFFF9DEDCL),
            "color.onErrorContainer" to MtValue.Color(0xFF410E0BL),
            "color.background" to MtValue.Color(0xFFFEF7FFL),
            "color.onBackground" to MtValue.Color(0xFF1D1B20L),
            "color.surface" to MtValue.Color(0xFFFEF7FFL),
            "color.onSurface" to MtValue.Color(0xFF1D1B20L),
            "color.surfaceVariant" to MtValue.Color(0xFFE7E0ECL),
            "color.onSurfaceVariant" to MtValue.Color(0xFF49454FL),
            "color.outline" to MtValue.Color(0xFF79747EL),
            "color.outlineVariant" to MtValue.Color(0xFFCAC4D0L),
            "color.shadow" to MtValue.Color(0xFF000000L),
            "color.scrim" to MtValue.Color(0xFF000000L),
            "color.inverseSurface" to MtValue.Color(0xFF322F35L),
            "color.inverseOnSurface" to MtValue.Color(0xFFF5EFF7L),
            "color.inversePrimary" to MtValue.Color(0xFFD0BCFFL),
            "color.success" to MtValue.Color(0xFF2E7D32L),
            "color.onSuccess" to MtValue.Color(0xFFFFFFFFL),
            "color.warning" to MtValue.Color(0xFFE65100L),
            "color.onWarning" to MtValue.Color(0xFFFFFFFFL),
            "color.info" to MtValue.Color(0xFF1565C0L),
            "color.onInfo" to MtValue.Color(0xFFFFFFFFL),
            "color.disabled" to MtValue.Color(0xFFE0E0E0L),
            "color.onDisabled" to MtValue.Color(0xFF9E9E9EL),
            "color.divider" to MtValue.Color(0xFFE0E0E0L),
            "color.link" to MtValue.Color(0xFF1565C0L),
            "color.selection" to MtValue.Color(0xFFD0BCFFL),
        )

/**
     * Default dark color tokens.
     */
    public val darkColors: Map<String, MtValue> =
        mapOf(
            "color.primary" to MtValue.Color(0xFFD0BCFFL),
            "color.onPrimary" to MtValue.Color(0xFF381E72L),
            "color.primaryContainer" to MtValue.Color(0xFF4F378BL),
            "color.onPrimaryContainer" to MtValue.Color(0xFFEADDFFL),
            "color.secondary" to MtValue.Color(0xFFCCC2DCL),
            "color.onSecondary" to MtValue.Color(0xFF332D41L),
            "color.secondaryContainer" to MtValue.Color(0xFF4A4458L),
            "color.onSecondaryContainer" to MtValue.Color(0xFFE8DEF8L),
            "color.tertiary" to MtValue.Color(0xFFEFB8C8L),
            "color.onTertiary" to MtValue.Color(0xFF633B48L),
            "color.tertiaryContainer" to MtValue.Color(0xFF7D5260L),
            "color.onTertiaryContainer" to MtValue.Color(0xFFFFD8E4L),
            "color.error" to MtValue.Color(0xFFF2B8B5L),
            "color.onError" to MtValue.Color(0xFF601410L),
            "color.errorContainer" to MtValue.Color(0xFF8C1D18L),
            "color.onErrorContainer" to MtValue.Color(0xFFF9DEDCL),
            "color.background" to MtValue.Color(0xFF141218L),
            "color.onBackground" to MtValue.Color(0xFFE6E0E9L),
            "color.surface" to MtValue.Color(0xFF141218L),
            "color.onSurface" to MtValue.Color(0xFFE6E0E9L),
            "color.surfaceVariant" to MtValue.Color(0xFF49454FL),
            "color.onSurfaceVariant" to MtValue.Color(0xFFCAC4D0L),
            "color.outline" to MtValue.Color(0xFF938F99L),
            "color.outlineVariant" to MtValue.Color(0xFF49454FL),
            "color.shadow" to MtValue.Color(0xFF000000L),
            "color.scrim" to MtValue.Color(0xFF000000L),
            "color.inverseSurface" to MtValue.Color(0xFFE6E0E9L),
            "color.inverseOnSurface" to MtValue.Color(0xFF322F35L),
            "color.inversePrimary" to MtValue.Color(0xFF6750A4L),
            "color.success" to MtValue.Color(0xFF81C784L),
            "color.onSuccess" to MtValue.Color(0xFF003300L),
            "color.warning" to MtValue.Color(0xFFFFB74DL),
            "color.onWarning" to MtValue.Color(0xFF3E2723L),
            "color.info" to MtValue.Color(0xFF64B5F6L),
            "color.onInfo" to MtValue.Color(0xFF0D2137L),
            "color.disabled" to MtValue.Color(0xFF424242L),
            "color.onDisabled" to MtValue.Color(0xFF757575L),
            "color.divider" to MtValue.Color(0xFF424242L),
            "color.link" to MtValue.Color(0xFF64B5F6L),
            "color.selection" to MtValue.Color(0xFF4F378BL),
        )

/**
     * Typography size tokens.
     */
    public val typeSizes: Map<String, MtValue> =
        mapOf(
            "type.displayLarge.size" to MtValue.Number(57.0),
            "type.displayMedium.size" to MtValue.Number(45.0),
            "type.displaySmall.size" to MtValue.Number(36.0),
            "type.headlineLarge.size" to MtValue.Number(32.0),
            "type.headlineMedium.size" to MtValue.Number(28.0),
            "type.headlineSmall.size" to MtValue.Number(24.0),
            "type.titleLarge.size" to MtValue.Number(22.0),
            "type.titleMedium.size" to MtValue.Number(16.0),
            "type.titleSmall.size" to MtValue.Number(14.0),
            "type.bodyLarge.size" to MtValue.Number(16.0),
            "type.bodyMedium.size" to MtValue.Number(14.0),
            "type.bodySmall.size" to MtValue.Number(12.0),
            "type.labelLarge.size" to MtValue.Number(14.0),
            "type.labelMedium.size" to MtValue.Number(12.0),
            "type.labelSmall.size" to MtValue.Number(11.0),
        )

/**
     * Typography weight tokens.
     */
    public val typeWeights: Map<String, MtValue> =
        mapOf(
            "type.displayLarge.weight" to MtValue.Number(400.0),
            "type.displayMedium.weight" to MtValue.Number(400.0),
            "type.displaySmall.weight" to MtValue.Number(400.0),
            "type.headlineLarge.weight" to MtValue.Number(400.0),
            "type.headlineMedium.weight" to MtValue.Number(400.0),
            "type.headlineSmall.weight" to MtValue.Number(400.0),
            "type.titleLarge.weight" to MtValue.Number(400.0),
            "type.titleMedium.weight" to MtValue.Number(500.0),
            "type.titleSmall.weight" to MtValue.Number(500.0),
            "type.bodyLarge.weight" to MtValue.Number(400.0),
            "type.bodyMedium.weight" to MtValue.Number(400.0),
            "type.bodySmall.weight" to MtValue.Number(400.0),
            "type.labelLarge.weight" to MtValue.Number(500.0),
            "type.labelMedium.weight" to MtValue.Number(500.0),
            "type.labelSmall.weight" to MtValue.Number(500.0),
        )

/**
     * Corner radius tokens.
     */
    public val shapes: Map<String, MtValue> =
        mapOf(
            "shape.none" to MtValue.Number(0.0),
            "shape.extraSmall" to MtValue.Number(4.0),
            "shape.small" to MtValue.Number(8.0),
            "shape.medium" to MtValue.Number(12.0),
            "shape.large" to MtValue.Number(16.0),
            "shape.extraLarge" to MtValue.Number(28.0),
            "shape.full" to MtValue.Number(999.0),
        )

/**
     * Spacing tokens on a four-unit grid.
     */
    public val spacing: Map<String, MtValue> =
        mapOf(
            "space.none" to MtValue.Number(0.0),
            "space.xs" to MtValue.Number(4.0),
            "space.sm" to MtValue.Number(8.0),
            "space.md" to MtValue.Number(16.0),
            "space.lg" to MtValue.Number(24.0),
            "space.xl" to MtValue.Number(32.0),
            "space.xxl" to MtValue.Number(48.0),
        )

/**
     * Full default token map for a light or dark theme.
     */
    public fun defaults(dark: Boolean): Map<String, MtValue> =
        (if (dark) darkColors else lightColors) + typeSizes + typeWeights + shapes + spacing
}

/**
 * Resolves theme tokens for one theme, following token
 * reference chains and falling back to defaults. Cycles and missing
 * tokens are reported through [diagnostics] and resolve to null.
 */
public class MtThemeResolver(
    public val theme: MtTheme,
    public val parent: MtThemeResolver? = null,
    public val diagnostics: MutableList<String> = mutableListOf(),
) {
    /**
     * True when this is a dark theme.
     */
    public val dark: Boolean get() = theme.dark

    /**
     * Raw token value before chain resolution: own theme,
     *     then parent, then built-in defaults.
     */
    public fun rawToken(name: String): MtValue? {
        theme.tokens[name]?.let { return it }
        parent?.rawToken(name)?.let { return it }
        return MtDefaultTokens.defaults(theme.dark)[name]
    }

    /**
     * Fully resolved token value. Reference chains are
     *     followed; a cycle resolves to null with a diagnostic.
     */
    public fun resolveToken(name: String): MtValue? {
        val seen = mutableSetOf<String>()
        var currentName = name
        while (true) {
            if (!seen.add(currentName)) {
                diagnostics += "Token reference cycle at " + currentName
                return null
            }
            val raw = rawToken(currentName)
            if (raw == null) {
                diagnostics += "Missing theme token: " + currentName
                return null
            }
            if (raw is MtValue.TokenRef) {
                currentName = raw.name
            } else {
                return raw
            }
        }
    }

    /**
     * Resolves any prop value that may be a token reference,
     *     a color, a hex or named text, or a plain value.
     */
    public fun resolveValue(value: MtValue?): MtValue? =
        when (value) {
            null -> null
            is MtValue.TokenRef -> resolveToken(value.name)
            else -> value
        }

    /**
     * Color for a prop value or token name, with fallback.
     *     Accepts color values, token refs and hex or named text.
     */
    public fun color(
        value: MtValue?,
        fallback: MtColor,
    ): MtColor {
        val resolved = resolveValue(value) ?: return fallback
        return when (resolved) {
            is MtValue.Color -> {
                MtColor.fromArgb(resolved.argb)
            }

            is MtValue.Text -> {
                MtColor.parse(resolved.value)
                    ?: resolveToken(resolved.value)?.let { color(it, fallback) }
                    ?: fallback
            }

            else -> {
                fallback
            }
        }
    }

    /**
     * Color token by name with fallback.
     */
    public fun tokenColor(
        name: String,
        fallback: MtColor,
    ): MtColor = color(MtValue.TokenRef(name), fallback)

    /**
     * Numeric token by name with fallback, for sizes and radii.
     */
    public fun tokenNumber(
        name: String,
        fallback: Double,
    ): Double = resolveToken(name)?.asDouble(fallback) ?: fallback

    /**
     * Numeric prop that may be a token reference to a size,
     *     for example padding bound to space.md.
     */
    public fun number(
        value: MtValue?,
        fallback: Double,
    ): Double {
        val resolved = resolveValue(value) ?: return fallback
        return resolved.asDouble(fallback)
    }

    /**
     * Text token by name with fallback, for font families.
     */
    public fun tokenText(
        name: String,
        fallback: String,
    ): String = resolveToken(name)?.asDisplayText() ?: fallback

    /**
     * Every token name visible through this resolver,
     *     including defaults, sorted.
     */
    public fun tokenNames(): List<String> {
        val names = mutableSetOf<String>()
        names += MtDefaultTokens.defaults(theme.dark).keys
        var cursor: MtThemeResolver? = this
        while (cursor != null) {
            names += cursor.theme.tokens.keys
            cursor = cursor.parent
        }
        return names.sorted()
    }

    /**
     * Contrast problems among the standard foreground and
     *     background token pairs, for theme validation.
     */
    public fun contrastProblems(minimum: Double = 4.5): List<String> {
        val pairs =
            listOf(
                "color.onPrimary" to "color.primary",
                "color.onSecondary" to "color.secondary",
                "color.onBackground" to "color.background",
                "color.onSurface" to "color.surface",
                "color.onSurfaceVariant" to "color.surfaceVariant",
                "color.onError" to "color.error",
                "color.onPrimaryContainer" to "color.primaryContainer",
                "color.onSecondaryContainer" to "color.secondaryContainer",
            )
        val problems = mutableListOf<String>()
        for ((foreground, background) in pairs) {
            val fg = tokenColor(foreground, MtColor.Black)
            val bg = tokenColor(background, MtColor.White)
            val ratio = fg.contrastRatio(bg)
            if (ratio < minimum) {
                problems += foreground + " on " + background + " contrast " +
                    formatMtNumberFixed(ratio, 2) + " below " + formatMtNumberFixed(minimum, 2)
            }
        }
        return problems
    }

    public companion object {
        /**
         * Resolver over the built-in light defaults.
         */
        public fun light(): MtThemeResolver = MtThemeResolver(MtTheme("light"))

        /**
         * Resolver over the built-in dark defaults.
         */
        public fun dark(): MtThemeResolver = MtThemeResolver(MtTheme("dark", dark = true))
    }
}

/**
 * Derives a full theme from one seed color: primary family
 * from the seed hue, neutrals tinted towards it, error kept red.
 * Light and dark variants share the same derivation rules.
 */
public object MtThemeFactory {
    /**
     * Builds a theme named [name] from [seed].
     */
    public fun fromSeed(
        name: String,
        seed: MtColor,
        dark: Boolean,
    ): MtTheme {
        val hue = seed.hue()
        val saturation = seed.saturation().coerceIn(0.25, 0.85)

        fun tone(
            lightness: Double,
            sat: Double = saturation,
        ): MtValue = MtColor.fromHsl(hue, sat, lightness).toValue()

        fun neutral(lightness: Double): MtValue = MtColor.fromHsl(hue, saturation * 0.12, lightness).toValue()
        val tokens =
            if (!dark) {
                mapOf(
                    "color.primary" to tone(0.27),
                    "color.onPrimary" to tone(1.0, 0.0),
                    "color.primaryContainer" to tone(0.93, saturation * 0.55),
                    "color.onPrimaryContainer" to tone(0.07),
                    "color.secondary" to tone(0.27, saturation * 0.45),
                    "color.onSecondary" to tone(1.0, 0.0),
                    "color.secondaryContainer" to tone(0.93, saturation * 0.35),
                    "color.onSecondaryContainer" to tone(0.07, saturation * 0.45),
                    "color.background" to neutral(0.98),
                    "color.onBackground" to neutral(0.10),
                    "color.surface" to neutral(0.98),
                    "color.onSurface" to neutral(0.10),
                    "color.surfaceVariant" to neutral(0.90),
                    "color.onSurfaceVariant" to neutral(0.30),
                    "color.outline" to neutral(0.50),
                    "color.outlineVariant" to neutral(0.80),
                )
            } else {
                mapOf(
                    "color.primary" to tone(0.80),
                    "color.onPrimary" to tone(0.20),
                    "color.primaryContainer" to tone(0.23, saturation * 0.7),
                    "color.onPrimaryContainer" to tone(0.94, saturation * 0.45),
                    "color.secondary" to tone(0.80, saturation * 0.45),
                    "color.onSecondary" to tone(0.20, saturation * 0.45),
                    "color.secondaryContainer" to tone(0.23, saturation * 0.4),
                    "color.onSecondaryContainer" to tone(0.94, saturation * 0.35),
                    "color.background" to neutral(0.06),
                    "color.onBackground" to neutral(0.90),
                    "color.surface" to neutral(0.06),
                    "color.onSurface" to neutral(0.90),
                    "color.surfaceVariant" to neutral(0.30),
                    "color.onSurfaceVariant" to neutral(0.80),
                    "color.outline" to neutral(0.60),
                    "color.outlineVariant" to neutral(0.30),
                )
            }
        return MtTheme(name, tokens, dark)
    }

    /**
     * Inverts a theme between light and dark by re-deriving
     *     from its primary color.
     */
    public fun flipped(theme: MtTheme): MtTheme {
        val resolver = MtThemeResolver(theme)
        val primary = resolver.tokenColor("color.primary", MtColor(255, 103, 80, 164))
        return fromSeed(theme.name, primary, !theme.dark)
    }

    /**
     * Merges [overrides] over [base], keeping base name and
     *     darkness unless overridden tokens say otherwise.
     */
    public fun merge(
        base: MtTheme,
        overrides: MtTheme,
    ): MtTheme = MtTheme(overrides.name, base.tokens + overrides.tokens, overrides.dark)
}
