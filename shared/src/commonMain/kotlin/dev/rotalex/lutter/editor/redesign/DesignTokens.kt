package dev.rotalex.lutter.editor.redesign

/**
 * Design tokens for the editor redesign, grounded in the real dev UI.
 *
 * Values are the Material 3 roles of editor/ui/theme/LutterTheme.kt on
 * origin/dev (d3f5a1f4), not a new palette: indigo primary 3F51B5 light
 * and BAC3FF dark, surface FBF8FF / 131318, surfaceVariant E3E1EC /
 * 46464F as the canvas backdrop, primaryContainer DEE0FF / 2A3A9E for
 * selection, tertiary teal 00696E / 80D4DA for valid state, error
 * BA1A1A / FFB4AB. The editor has no warning role (the Warning icon is
 * tinted error in TreePane), so warning maps to the error family. A few
 * derived tiers (hover, sunken, raised panel, disabled text) sit between
 * real roles and are declared as derived in RealBase.kt. Radius steps
 * 4/8/12/16/24 mirror LutterShapes; type sizes follow the Material
 * baseline scale LutterTypography adjusts (titles SemiBold).
 */
public enum class RdThemeMode { DARK, LIGHT }

/** One named colour token with a value per theme mode. */
public data class RdColorToken(
    val name: String,
    val darkArgb: Long,
    val lightArgb: Long,
) {
    /** ARGB value for [mode]. */
    public fun argb(mode: RdThemeMode): Long = if (mode == RdThemeMode.DARK) darkArgb else lightArgb

    /** Red channel, 0..255. */
    public fun red(mode: RdThemeMode): Int = ((argb(mode) shr 16) and 0xFF).toInt()

    /** Green channel, 0..255. */
    public fun green(mode: RdThemeMode): Int = ((argb(mode) shr 8) and 0xFF).toInt()

    /** Blue channel, 0..255. */
    public fun blue(mode: RdThemeMode): Int = (argb(mode) and 0xFF).toInt()

    /** Alpha channel, 0..255. */
    public fun alpha(mode: RdThemeMode): Int = ((argb(mode) shr 24) and 0xFF).toInt()
}

/** One step of the spacing scale, in dp. */
public data class RdSpacingToken(
    val name: String,
    val dp: Double,
)

/** One step of the type scale. */
public data class RdTypeToken(
    val name: String,
    val sizeSp: Double,
    val lineHeightSp: Double,
    val weight: Int,
    val mono: Boolean,
) {
    /** Line height as a multiple of the font size. */
    public fun lineHeightRatio(): Double = lineHeightSp / sizeSp
}

/** Corner radius steps; one radius per nesting level, never mixed. */
public enum class RdRadius(
    public val dp: Double,
) {
    NONE(0.0),
    CHIP(4.0),
    CONTROL(8.0),
    CARD(12.0),
    PANEL(16.0),
    SHEET(24.0),
}

/** Motion durations; transform and opacity only, never layout size. */
public enum class RdMotion(
    public val millis: Int,
) {
    INSTANT(0),
    HOVER(90),
    PRESS(120),
    PANEL(180),
    SHEET(240),
    PAGE(300),
}

/** The full token table. */
public object RdTokens {
    /** All colour tokens, in declaration order. */
    public val colors: List<RdColorToken> =
        listOf(
            RdColorToken("surfaceCanvas", 0xFF46464F, 0xFFE3E1EC),
            RdColorToken("surfacePanel", 0xFF131318, 0xFFFBF8FF),
            RdColorToken("surfaceRaised", 0xFF1E1E24, 0xFFFFFFFF),
            RdColorToken("surfaceSunken", 0xFF0E0E12, 0xFFF1EEF8),
            RdColorToken("surfaceHover", 0xFF26262E, 0xFFECEAF6),
            RdColorToken("surfacePressed", 0xFF434559, 0xFFE0E0F9),
            RdColorToken("surfaceSelected", 0xFF2A3A9E, 0xFFDEE0FF),
            RdColorToken("hairline", 0xFF46464F, 0xFFC7C5D0),
            RdColorToken("hairlineStrong", 0xFF918F9A, 0xFF777680),
            RdColorToken("textPrimary", 0xFFE4E1E9, 0xFF1B1B21),
            RdColorToken("textSecondary", 0xFFC7C5D0, 0xFF46464F),
            RdColorToken("textMuted", 0xFFC4C5DD, 0xFF5B5D72),
            RdColorToken("textDisabled", 0xFF6E6C78, 0xFF9A98A6),
            RdColorToken("textOnAccent", 0xFF08218A, 0xFFFFFFFF),
            RdColorToken("accent", 0xFFBAC3FF, 0xFF3F51B5),
            RdColorToken("accentHover", 0xFFD3D9FF, 0xFF35479E),
            RdColorToken("accentPressed", 0xFFA3B0FF, 0xFF2A3A9E),
            RdColorToken("accentSoft", 0xFF2A3A9E, 0xFFDEE0FF),
            RdColorToken("success", 0xFF80D4DA, 0xFF00696E),
            RdColorToken("warning", 0xFFFFB4AB, 0xFFBA1A1A),
            RdColorToken("danger", 0xFFFFB4AB, 0xFFBA1A1A),
            RdColorToken("dangerSoft", 0xFF93000A, 0xFFFFDAD6),
            RdColorToken("info", 0xFF80D4DA, 0xFF00696E),
            RdColorToken("focusRing", 0xFFBAC3FF, 0xFF3F51B5),
            RdColorToken("selectionOutline", 0xFFBAC3FF, 0xFF3F51B5),
            RdColorToken("guideLine", 0xFF80D4DA, 0xFF00696E),
            RdColorToken("snapLine", 0xFFFFB4AB, 0xFFBA1A1A),
            RdColorToken("rulerMark", 0xFF918F9A, 0xFF777680),
            RdColorToken("codeKeyword", 0xFFBAC3FF, 0xFF3F51B5),
            RdColorToken("codeString", 0xFF80D4DA, 0xFF00696E),
            RdColorToken("codeNumber", 0xFFC4C5DD, 0xFF5B5D72),
            RdColorToken("codeComment", 0xFF918F9A, 0xFF777680),
            RdColorToken("codePlain", 0xFFE4E1E9, 0xFF1B1B21),
            RdColorToken("scrollThumb", 0xFF6E6C78, 0xFFB9B7C6),
            RdColorToken("overlayScrim", 0x99000000, 0x66000000),
            RdColorToken("tooltipSurface", 0xFFE4E1E9, 0xFF303038),
            RdColorToken("tooltipText", 0xFF303038, 0xFFF3EFF7),
            RdColorToken("badgeSurface", 0xFF434559, 0xFFE0E0F9),
            RdColorToken("badgeText", 0xFFE0E0F9, 0xFF181A2C),
            RdColorToken("inputSurface", 0xFF1E1E24, 0xFFFFFFFF),
            RdColorToken("inputBorder", 0xFF46464F, 0xFFC7C5D0),
            RdColorToken("inputBorderFocus", 0xFFBAC3FF, 0xFF3F51B5),
        )

    /** All spacing steps, ascending. */
    public val spacing: List<RdSpacingToken> =
        listOf(
            RdSpacingToken("space0", 0.0),
            RdSpacingToken("space2", 2.0),
            RdSpacingToken("space4", 4.0),
            RdSpacingToken("space6", 6.0),
            RdSpacingToken("space8", 8.0),
            RdSpacingToken("space10", 10.0),
            RdSpacingToken("space12", 12.0),
            RdSpacingToken("space16", 16.0),
            RdSpacingToken("space20", 20.0),
            RdSpacingToken("space24", 24.0),
            RdSpacingToken("space32", 32.0),
            RdSpacingToken("space40", 40.0),
            RdSpacingToken("space48", 48.0),
            RdSpacingToken("space64", 64.0),
        )

    /** Type scale: one family for UI, one mono family for code and values. */
    public val type: List<RdTypeToken> =
        listOf(
            RdTypeToken("caption", 11.0, 16.0, 400, false),
            RdTypeToken("label", 12.0, 16.0, 500, false),
            RdTypeToken("body", 14.0, 20.0, 400, false),
            RdTypeToken("bodyStrong", 14.0, 20.0, 600, false),
            RdTypeToken("title", 16.0, 24.0, 600, false),
            RdTypeToken("headline", 22.0, 28.0, 600, false),
            RdTypeToken("display", 28.0, 36.0, 600, false),
            RdTypeToken("mono", 12.0, 17.0, 400, true),
            RdTypeToken("monoSmall", 11.0, 15.0, 400, true),
            RdTypeToken("value", 12.0, 16.0, 500, true),
        )

    /** Colour token by name, or null when undeclared. */
    public fun color(name: String): RdColorToken? = colors.firstOrNull { it.name == name }

    /** Whether [name] is a declared colour token. */
    public fun hasColor(name: String): Boolean = color(name) != null

    /** Type token by name, or null when undeclared. */
    public fun type(name: String): RdTypeToken? = type.firstOrNull { it.name == name }

    /** Nearest spacing step to [dp]; ties resolve to the smaller step. */
    public fun snapSpacing(dp: Double): RdSpacingToken =
        spacing.minWithOrNull(compareBy<RdSpacingToken> { kotlin.math.abs(it.dp - dp) }.thenBy { it.dp })
            ?: spacing.first()

    /** Spacing step exactly named [name], or null. */
    public fun spacing(name: String): RdSpacingToken? = spacing.firstOrNull { it.name == name }

    /** Duplicate token names, which would make resolution ambiguous. */
    public fun duplicateNames(): List<String> =
        (colors.map { it.name } + spacing.map { it.name } + type.map { it.name })
            .groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
}

/** WCAG relative luminance of an ARGB colour, alpha ignored. */
public fun rdRelativeLuminance(argb: Long): Double {
    fun channel(shift: Int): Double {
        val c = ((argb shr shift) and 0xFF).toDouble() / 255.0
        return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
}

/** WCAG contrast ratio between two ARGB colours, 1.0..21.0. */
public fun rdContrastRatio(
    first: Long,
    second: Long,
): Double {
    val a = rdRelativeLuminance(first)
    val b = rdRelativeLuminance(second)
    val lighter = maxOf(a, b)
    val darker = minOf(a, b)
    return (lighter + 0.05) / (darker + 0.05)
}

/** A foreground/background token pair that must stay legible. */
public data class RdContrastPair(
    val foreground: String,
    val background: String,
    val minimumRatio: Double,
) {
    /** Measured ratio in [mode], or null when a token is undeclared. */
    public fun ratio(mode: RdThemeMode): Double? {
        val fg = RdTokens.color(foreground) ?: return null
        val bg = RdTokens.color(background) ?: return null
        return rdContrastRatio(fg.argb(mode), bg.argb(mode))
    }

    /** Whether the pair meets its minimum in [mode]. */
    public fun passes(mode: RdThemeMode): Boolean = (ratio(mode) ?: 0.0) >= minimumRatio
}

/** Contrast pairs the redesign commits to, in both modes. */
public object RdContrastCommitments {
    /** Text pairs at WCAG AA for normal text, large/UI pairs at 3.0. */
    public val pairs: List<RdContrastPair> =
        listOf(
            RdContrastPair("textPrimary", "surfacePanel", 4.5),
            RdContrastPair("textPrimary", "surfaceCanvas", 4.5),
            RdContrastPair("textPrimary", "surfaceRaised", 4.5),
            RdContrastPair("textSecondary", "surfacePanel", 4.5),
            RdContrastPair("textOnAccent", "accent", 4.5),
            RdContrastPair("textPrimary", "inputSurface", 4.5),
            RdContrastPair("tooltipText", "tooltipSurface", 4.5),
            RdContrastPair("badgeText", "badgeSurface", 4.5),
            RdContrastPair("accent", "surfacePanel", 3.0),
            RdContrastPair("focusRing", "surfacePanel", 3.0),
            RdContrastPair("danger", "surfacePanel", 3.0),
            RdContrastPair("success", "surfacePanel", 3.0),
            RdContrastPair("codePlain", "surfaceSunken", 4.5),
        )

    /** Pairs failing in [mode]. */
    public fun failures(mode: RdThemeMode): List<RdContrastPair> = pairs.filterNot { it.passes(mode) }

    /** Whether every commitment holds in both modes. */
    public fun allPass(): Boolean = RdThemeMode.entries.all { failures(it).isEmpty() }
}
