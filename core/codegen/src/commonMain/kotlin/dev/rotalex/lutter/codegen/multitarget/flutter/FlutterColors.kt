package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Colour conversion between document values and Flutter `Color`
 * expressions, plus the small amount of colour maths the backend needs:
 * opacity application, luminance for contrast decisions and Material
 * palette name resolution.
 */
public object FlutterColors {
    /**
     * Material colour names documents commonly use, mapped to their
     * Material 500 shade ARGB values. A document colour stored as text
     * `red` or `deepPurple` resolves through this table before falling
     * back to hex parsing.
     */
    public val materialPalette: Map<String, Long> =
        mapOf(
            "red" to 0xFFF44336L,
            "pink" to 0xFFE91E63L,
            "purple" to 0xFF9C27B0L,
            "deepPurple" to 0xFF673AB7L,
            "indigo" to 0xFF3F51B5L,
            "blue" to 0xFF2196F3L,
            "lightBlue" to 0xFF03A9F4L,
            "cyan" to 0xFF00BCD4L,
            "teal" to 0xFF009688L,
            "green" to 0xFF4CAF50L,
            "lightGreen" to 0xFF8BC34AL,
            "lime" to 0xFFCDDC39L,
            "yellow" to 0xFFFFEB3BL,
            "amber" to 0xFFFFC107L,
            "orange" to 0xFFFF9800L,
            "deepOrange" to 0xFFFF5722L,
            "brown" to 0xFF795548L,
            "grey" to 0xFF9E9E9EL,
            "gray" to 0xFF9E9E9EL,
            "blueGrey" to 0xFF607D8BL,
            "black" to 0xFF000000L,
            "white" to 0xFFFFFFFFL,
            "transparent" to 0x00000000L,
        )

    /**
     * Theme colour token names that map onto `ColorScheme` slots. The key
     * is the normalised token name, the value is the Dart property access
     * on a `ColorScheme`.
     */
    public val colorSchemeSlots: Map<String, String> =
        mapOf(
            "primary" to "primary",
            "onprimary" to "onPrimary",
            "primarycontainer" to "primaryContainer",
            "onprimarycontainer" to "onPrimaryContainer",
            "secondary" to "secondary",
            "onsecondary" to "onSecondary",
            "secondarycontainer" to "secondaryContainer",
            "onsecondarycontainer" to "onSecondaryContainer",
            "tertiary" to "tertiary",
            "ontertiary" to "onTertiary",
            "tertiarycontainer" to "tertiaryContainer",
            "ontertiarycontainer" to "onTertiaryContainer",
            "error" to "error",
            "onerror" to "onError",
            "errorcontainer" to "errorContainer",
            "onerrorcontainer" to "onErrorContainer",
            "surface" to "surface",
            "onsurface" to "onSurface",
            "surfacevariant" to "surfaceContainerHighest",
            "onsurfacevariant" to "onSurfaceVariant",
            "background" to "surface",
            "onbackground" to "onSurface",
            "outline" to "outline",
            "outlinevariant" to "outlineVariant",
            "shadow" to "shadow",
            "scrim" to "scrim",
            "inversesurface" to "inverseSurface",
            "onInversesurface" to "onInverseSurface",
            "inverseprimary" to "inversePrimary",
        )

    /**
     * Normalises a token name for slot lookup: lowercase, separators
     * removed, so `on-primary`, `on_primary` and `onPrimary` agree.
     */
    public fun normalizeTokenName(name: String): String = name.lowercase().filter { it.isLetterOrDigit() }

    /**
     * The `ColorScheme` slot for a token name, or null when the token is a
     * custom colour that belongs in the generated token class instead.
     */
    public fun colorSchemeSlot(tokenName: String): String? = colorSchemeSlots[normalizeTokenName(tokenName)]

    /**
     * Resolves a colour stored as text: hex forms first, then Material
     * palette names, then `rgb(r, g, b)` and `rgba(r, g, b, a)` forms.
     */
    public fun parseColorText(text: String): Long? {
        val trimmed = text.trim()
        DartLiteral.parseHexColor(trimmed)?.let { return it }
        materialPalette[trimmed]?.let { return it }
        materialPalette[DartNames.identifier(trimmed)]?.let { return it }
        val rgb = Regex("""rgba?\(([^)]+)\)""").matchEntire(trimmed.lowercase()) ?: return null
        val parts = rgb.groupValues[1].split(',').map { it.trim() }
        if (parts.size !in 3..4) return null
        val channels = parts.take(3).map { it.toIntOrNull() ?: return null }
        if (channels.any { it !in 0..255 }) return null
        val alpha =
            if (parts.size == 4) {
                val raw = parts[3].toDoubleOrNull() ?: return null
                when {
                    raw in 0.0..1.0 -> (raw * 255 + 0.5).toInt()
                    raw in 0.0..255.0 -> raw.toInt()
                    else -> return null
                }
            } else {
                255
            }
        return (alpha.toLong() shl 24) or (channels[0].toLong() shl 16) or
            (channels[1].toLong() shl 8) or channels[2].toLong()
    }

    /**
     * Alpha channel of an ARGB colour in the range 0..255.
     */
    public fun alpha(argb: Long): Int = ((argb shr 24) and 0xFF).toInt()

    /**
     * Red channel of an ARGB colour in the range 0..255.
     */
    public fun red(argb: Long): Int = ((argb shr 16) and 0xFF).toInt()

    /**
     * Green channel of an ARGB colour in the range 0..255.
     */
    public fun green(argb: Long): Int = ((argb shr 8) and 0xFF).toInt()

    /**
     * Blue channel of an ARGB colour in the range 0..255.
     */
    public fun blue(argb: Long): Int = (argb and 0xFF).toInt()

    /**
     * Returns [argb] with its alpha replaced by [opacity] in the range
     * 0.0..1.0, clamped.
     */
    public fun withOpacity(
        argb: Long,
        opacity: Double,
    ): Long {
        val clamped = min(1.0, max(0.0, opacity))
        val alpha = (clamped * 255 + 0.5).toInt()
        return (alpha.toLong() shl 24) or (argb and 0x00FFFFFFL)
    }

    /**
     * Relative luminance of an ARGB colour following WCAG 2.x, used to
     * pick readable foreground colours for generated surfaces.
     */
    public fun luminance(argb: Long): Double {
        fun channel(value: Int): Double {
            val srgb = value / 255.0
            return if (srgb <= 0.03928) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(red(argb)) + 0.7152 * channel(green(argb)) +
            0.0722 * channel(blue(argb))
    }

    /**
     * WCAG contrast ratio between two ARGB colours, in the range 1.0..21.0.
     */
    public fun contrastRatio(
        first: Long,
        second: Long,
    ): Double {
        val lighter = max(luminance(first), luminance(second))
        val darker = min(luminance(first), luminance(second))
        return (lighter + 0.05) / (darker + 0.05)
    }

    /**
     * True when white text reads better than black text on [argb].
     */
    public fun prefersLightForeground(argb: Long): Boolean =
        contrastRatio(argb, 0xFFFFFFFFL) >= contrastRatio(argb, 0xFF000000L)

    /**
     * Dart expression for a colour value. Token references resolve through
     * [resolveToken] because the right expression depends on whether the
     * token is a colour scheme slot or a custom token. Returns null when
     * the value cannot be read as a colour at all.
     */
    public fun expression(
        value: MtValue,
        resolveToken: (String) -> DartExpr,
    ): DartExpr? =
        when (value) {
            is MtValue.Color -> {
                DartExpr.const(DartLiteral.color(value.argb))
            }

            is MtValue.Text -> {
                parseColorText(value.value)?.let {
                    DartExpr.const(DartLiteral.color(it))
                }
            }

            is MtValue.TokenRef -> {
                resolveToken(value.name)
            }

            is MtValue.Number -> {
                DartExpr.const(DartLiteral.color(value.value.toLong()))
            }

            else -> {
                null
            }
        }
}
