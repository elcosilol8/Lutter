package dev.rotalex.lutter.editor.redesign

/**
 * Code section model.
 *
 * Lane note: pages and code are in-course lanes 15/16. Design only here;
 * generation, formatting and file state stay with those lanes.
 *
 * The code is the content, set in the mono face on the sunken surface.
 * File tabs are tabs, not buttons; copying is the one primary action;
 * download, format and regenerate live in overflow.
 *
 * One generated file shown in the code section.
 */
public data class RdCodeFileSpec(
    val name: String,
    val target: String,
    val lineCount: Int,
) {
    /** Tab label; target is context, shown in the status line instead. */
    public fun tabLabel(): String = name
}

/** Syntax colour roles, resolved through tokens. */
public enum class RdCodeRole(
    public val token: String,
) {
    KEYWORD("codeKeyword"),
    STRING("codeString"),
    NUMBER("codeNumber"),
    COMMENT("codeComment"),
    PLAIN("codePlain"),
}

/** Code section model. */
public object RdCodeView {
    /** Gutter width in dp; line numbers right-align in their own column. */
    public const val GUTTER_WIDTH_DP: Double = 44.0

    /** Sample files used by the rendered assets and tests. */
    public val sampleFiles: List<RdCodeFileSpec> =
        listOf(
            RdCodeFileSpec(
                name = "HomeScreen.kt",
                target = "Compose",
                lineCount = 184,
            ),
            RdCodeFileSpec(
                name = "Theme.kt",
                target = "Compose",
                lineCount = 96,
            ),
            RdCodeFileSpec(
                name = "Components.kt",
                target = "Compose",
                lineCount = 142,
            ),
            RdCodeFileSpec(
                name = "home_screen.dart",
                target = "Flutter",
                lineCount = 171,
            ),
            RdCodeFileSpec(
                name = "HomeScreen.tsx",
                target = "React Native",
                lineCount = 158,
            ),
        )

    /** Files for one export target, in tab order. */
    public fun filesFor(target: String): List<RdCodeFileSpec> = sampleFiles.filter { it.target == target }

    /** Whether the minimap shows: desktop only, and only for long files. */
    public fun showMinimap(
        formFactor: RdFormFactor,
        lineCount: Int,
    ): Boolean = formFactor == RdFormFactor.DESKTOP && lineCount > 120

    /** Visible line count for a pane [heightDp] tall at the mono line height. */
    public fun visibleLines(heightDp: Double): Int {
        val mono = RdTokens.type("mono") ?: return 0
        return (heightDp / mono.lineHeightSp).toInt()
    }

    /** Every syntax role must resolve to a declared token. */
    public fun undeclaredRoleTokens(): List<RdCodeRole> = RdCodeRole.entries.filterNot { RdTokens.hasColor(it.token) }
}
