package dev.rotalex.lutter.editor.redesign

/**
 * High-contrast token overrides.
 *
 * An accessibility variant, not a third theme to design against: text
 * goes to pure extremes, hairlines strengthen, the accent darkens so it
 * keeps 4.5:1 on light surfaces. Components never read these directly;
 * token resolution swaps the table.
 *
 * One high-contrast override.
 */
public data class RdTokenOverride(
    val tokenName: String,
    val highContrastArgb: Long,
) {
    /** Whether the overridden token exists. */
    public fun tokenDeclared(): Boolean = RdTokens.hasColor(tokenName)
}

/** The override table. */
public object RdHighContrast {
    /** Overrides by token name. */
    public val overrides: List<RdTokenOverride> =
        listOf(
            RdTokenOverride(
                tokenName = "surfaceCanvas",
                highContrastArgb = 0xFF000000,
            ),
            RdTokenOverride(
                tokenName = "surfacePanel",
                highContrastArgb = 0xFF0A0A0A,
            ),
            RdTokenOverride(
                tokenName = "surfaceRaised",
                highContrastArgb = 0xFF0A0A0A,
            ),
            RdTokenOverride(
                tokenName = "surfaceSunken",
                highContrastArgb = 0xFF000000,
            ),
            RdTokenOverride(
                tokenName = "surfaceHover",
                highContrastArgb = 0xFF0A0A0A,
            ),
            RdTokenOverride(
                tokenName = "surfacePressed",
                highContrastArgb = 0xFF0A0A0A,
            ),
            RdTokenOverride(
                tokenName = "surfaceSelected",
                highContrastArgb = 0xFF0A0A0A,
            ),
            RdTokenOverride(
                tokenName = "hairline",
                highContrastArgb = 0xFFFFFFFF,
            ),
            RdTokenOverride(
                tokenName = "hairlineStrong",
                highContrastArgb = 0xFFFFFFFF,
            ),
            RdTokenOverride(
                tokenName = "textPrimary",
                highContrastArgb = 0xFFFFFFFF,
            ),
            RdTokenOverride(
                tokenName = "textSecondary",
                highContrastArgb = 0xFFFFFFFF,
            ),
            RdTokenOverride(
                tokenName = "textMuted",
                highContrastArgb = 0xFFFFFFFF,
            ),
            RdTokenOverride(
                tokenName = "textDisabled",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "textOnAccent",
                highContrastArgb = 0xFF000000,
            ),
            RdTokenOverride(
                tokenName = "accent",
                highContrastArgb = 0xFFFFC400,
            ),
            RdTokenOverride(
                tokenName = "accentHover",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "accentPressed",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "accentSoft",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "success",
                highContrastArgb = 0xFF51CF8A,
            ),
            RdTokenOverride(
                tokenName = "warning",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "danger",
                highContrastArgb = 0xFFFF6B6B,
            ),
            RdTokenOverride(
                tokenName = "dangerSoft",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "info",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "focusRing",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "selectionOutline",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "guideLine",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "snapLine",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "rulerMark",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "codeKeyword",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "codeString",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "codeNumber",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "codeComment",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "codePlain",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "scrollThumb",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "overlayScrim",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "tooltipSurface",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "tooltipText",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "badgeSurface",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "badgeText",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "inputSurface",
                highContrastArgb = 0xFF000000,
            ),
            RdTokenOverride(
                tokenName = "inputBorder",
                highContrastArgb = 0xFFE8E8E8,
            ),
            RdTokenOverride(
                tokenName = "inputBorderFocus",
                highContrastArgb = 0xFFE8E8E8,
            ),
        )

    /** Resolved ARGB for [tokenName] honouring the high-contrast setting. */
    public fun resolve(
        tokenName: String,
        mode: RdThemeMode,
        highContrast: Boolean,
    ): Long? {
        val token = RdTokens.color(tokenName) ?: return null
        if (!highContrast) return token.argb(mode)
        return overrides
            .firstOrNull { it.tokenName == tokenName }
            ?.highContrastArgb ?: token.argb(mode)
    }

    /** Overrides naming undeclared tokens. */
    public fun undeclared(): List<RdTokenOverride> = overrides.filterNot { it.tokenDeclared() }

    /** Tokens without an override; they keep their themed value. */
    public fun uncoveredTokens(): List<String> {
        val covered = overrides.map { it.tokenName }.toSet()
        return RdTokens.colors.map { it.name }.filter { it !in covered }
    }
}
