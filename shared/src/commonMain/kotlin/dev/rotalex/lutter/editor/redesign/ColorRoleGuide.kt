package dev.rotalex.lutter.editor.redesign

/**
 * Colour role guide: what each token is for.
 *
 * A token without a stated role gets borrowed for decoration, and
 * decoration is how palettes rot. Every colour token declares its job
 * here; using a token outside its role is a review finding.
 *
 * The job of one colour token.
 */
public data class RdColorRole(
    val tokenName: String,
    val role: String,
)

/** The role guide. */
public object RdColorRoles {
    /** Role per colour token. */
    public val all: List<RdColorRole> =
        listOf(
            RdColorRole(
                tokenName = "surfaceCanvas",
                role = "canvas background behind the artboard",
            ),
            RdColorRole(
                tokenName = "surfacePanel",
                role = "panel and rail background",
            ),
            RdColorRole(
                tokenName = "surfaceRaised",
                role = "raised cards and menus",
            ),
            RdColorRole(
                tokenName = "surfaceSunken",
                role = "code and segmented track background",
            ),
            RdColorRole(
                tokenName = "surfaceHover",
                role = "row and control hover",
            ),
            RdColorRole(
                tokenName = "surfacePressed",
                role = "row and control pressed",
            ),
            RdColorRole(
                tokenName = "surfaceSelected",
                role = "selected row wash",
            ),
            RdColorRole(
                tokenName = "hairline",
                role = "dividers and panel edges",
            ),
            RdColorRole(
                tokenName = "hairlineStrong",
                role = "stronger edges on raised surfaces",
            ),
            RdColorRole(
                tokenName = "textPrimary",
                role = "primary text",
            ),
            RdColorRole(
                tokenName = "textSecondary",
                role = "secondary text and subtitles",
            ),
            RdColorRole(
                tokenName = "textMuted",
                role = "section headers and captions",
            ),
            RdColorRole(
                tokenName = "textDisabled",
                role = "disabled text",
            ),
            RdColorRole(
                tokenName = "textOnAccent",
                role = "text on the accent primary button",
            ),
            RdColorRole(
                tokenName = "accent",
                role = "the one primary action and selection",
            ),
            RdColorRole(
                tokenName = "accentHover",
                role = "primary button hover",
            ),
            RdColorRole(
                tokenName = "accentPressed",
                role = "primary button pressed",
            ),
            RdColorRole(
                tokenName = "accentSoft",
                role = "accent wash behind selected items",
            ),
            RdColorRole(
                tokenName = "success",
                role = "readiness and saved state",
            ),
            RdColorRole(
                tokenName = "warning",
                role = "non-blocking warnings",
            ),
            RdColorRole(
                tokenName = "danger",
                role = "destructive and errors",
            ),
            RdColorRole(
                tokenName = "dangerSoft",
                role = "error wash",
            ),
            RdColorRole(
                tokenName = "info",
                role = "informational status",
            ),
            RdColorRole(
                tokenName = "focusRing",
                role = "keyboard focus outline",
            ),
            RdColorRole(
                tokenName = "selectionOutline",
                role = "canvas selection outline",
            ),
            RdColorRole(
                tokenName = "guideLine",
                role = "alignment guides",
            ),
            RdColorRole(
                tokenName = "snapLine",
                role = "snap guides",
            ),
            RdColorRole(
                tokenName = "rulerMark",
                role = "ruler ticks and numbers",
            ),
            RdColorRole(
                tokenName = "codeKeyword",
                role = "code keywords",
            ),
            RdColorRole(
                tokenName = "codeString",
                role = "code strings",
            ),
            RdColorRole(
                tokenName = "codeNumber",
                role = "code numbers",
            ),
            RdColorRole(
                tokenName = "codeComment",
                role = "code comments",
            ),
            RdColorRole(
                tokenName = "codePlain",
                role = "code plain text",
            ),
            RdColorRole(
                tokenName = "scrollThumb",
                role = "scrollbar thumb",
            ),
            RdColorRole(
                tokenName = "overlayScrim",
                role = "scrim behind sheets and dialogs",
            ),
            RdColorRole(
                tokenName = "tooltipSurface",
                role = "tooltip background",
            ),
            RdColorRole(
                tokenName = "tooltipText",
                role = "tooltip text",
            ),
            RdColorRole(
                tokenName = "badgeSurface",
                role = "badge background",
            ),
            RdColorRole(
                tokenName = "badgeText",
                role = "badge text",
            ),
            RdColorRole(
                tokenName = "inputSurface",
                role = "field background",
            ),
            RdColorRole(
                tokenName = "inputBorder",
                role = "field border",
            ),
            RdColorRole(
                tokenName = "inputBorderFocus",
                role = "focused field border",
            ),
        )

    /** Role of [tokenName], or null. */
    public fun roleOf(tokenName: String): String? = all.firstOrNull { it.tokenName == tokenName }?.role

    /** Colour tokens without a stated role. */
    public fun undocumentedTokens(): List<String> {
        val documented = all.map { it.tokenName }.toSet()
        return RdTokens.colors.map { it.name }.filter { it !in documented }
    }

    /** Roles naming undeclared tokens. */
    public fun undeclaredRoles(): List<RdColorRole> = all.filterNot { RdTokens.hasColor(it.tokenName) }
}
