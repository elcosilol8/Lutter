package dev.rotalex.lutter.editor.redesign

/**
 * Which tokens each screen uses.
 *
 * The audit trail for the tokens-only rule: a screen may only paint with
 * tokens declared here, and every token here must exist. Adding a colour
 * to a screen means adding it here first, where review can see it.
 *
 * Tokens used by one screen.
 */
public data class RdScreenTokenUsage(
    val screenId: String,
    val tokens: List<String>,
) {
    /** Tokens that do not exist in the token table. */
    public fun undeclared(): List<String> = tokens.filterNot { RdTokens.hasColor(it) }

    /** Whether this screen uses the accent; every screen must, once. */
    public fun usesAccent(): Boolean = "accent" in tokens
}

/** The usage map. */
public object RdTokenUsage {
    /** Usage per screen. */
    public val all: List<RdScreenTokenUsage> =
        listOf(
            RdScreenTokenUsage(
                screenId = "canvas-inspector",
                tokens =
                    listOf(
                        "surfaceCanvas",
                        "surfacePanel",
                        "surfaceRaised",
                        "accent",
                        "selectionOutline",
                        "guideLine",
                        "textPrimary",
                        "textMuted",
                        "hairline",
                        "inputSurface",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "layer-tree",
                tokens =
                    listOf(
                        "surfacePanel",
                        "surfaceHover",
                        "surfaceSelected",
                        "textPrimary",
                        "textSecondary",
                        "hairline",
                        "accent",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "component-palette",
                tokens =
                    listOf(
                        "surfacePanel",
                        "surfaceRaised",
                        "inputSurface",
                        "textPrimary",
                        "textMuted",
                        "accent",
                        "hairline",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "pages",
                tokens =
                    listOf(
                        "surfacePanel",
                        "surfaceSelected",
                        "textPrimary",
                        "textSecondary",
                        "badgeSurface",
                        "badgeText",
                        "accent",
                        "hairline",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "code-view",
                tokens =
                    listOf(
                        "surfaceSunken",
                        "codePlain",
                        "codeKeyword",
                        "codeString",
                        "codeNumber",
                        "codeComment",
                        "textMuted",
                        "accent",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "theme-tokens",
                tokens =
                    listOf(
                        "surfacePanel",
                        "surfaceRaised",
                        "textPrimary",
                        "textMuted",
                        "accent",
                        "hairline",
                        "badgeSurface",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "export-targets",
                tokens =
                    listOf(
                        "surfacePanel",
                        "surfaceSelected",
                        "success",
                        "warning",
                        "textPrimary",
                        "textSecondary",
                        "accent",
                        "hairline",
                    ),
            ),
            RdScreenTokenUsage(
                screenId = "history",
                tokens =
                    listOf(
                        "surfacePanel",
                        "surfaceSelected",
                        "textPrimary",
                        "textSecondary",
                        "accent",
                        "hairline",
                        "badgeSurface",
                        "badgeText",
                    ),
            ),
        )

    /** Usage for [screenId], or null. */
    public fun forScreen(screenId: String): RdScreenTokenUsage? = all.firstOrNull { it.screenId == screenId }

    /** Screens using undeclared tokens. */
    public fun offenders(): List<RdScreenTokenUsage> = all.filter { it.undeclared().isNotEmpty() }

    /** Declared colour tokens no screen uses yet. */
    public fun unusedTokens(): List<String> {
        val used = all.flatMap { it.tokens }.toSet()
        return RdTokens.colors.map { it.name }.filter { it !in used }
    }
}
