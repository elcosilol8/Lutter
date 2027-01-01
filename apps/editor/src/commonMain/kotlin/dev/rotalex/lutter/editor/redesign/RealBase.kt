package dev.rotalex.lutter.editor.redesign

/**
 * The real dev-branch UI this redesign starts from, as data.
 *
 * Source: origin/dev d3f5a1f4 of the Lutter clone. The first redesign
 * invented a graphite and amber palette and was rejected; this redo
 * improves the editor that exists: indigo and slate Material 3 roles
 * from editor/ui/theme/LutterTheme.kt, the rail plus three-pane expanded
 * shell and compact bottom-sheet shell from editor/ui/EditorShell.kt,
 * surfaceVariant canvas from editor/ui/EditorPanes.kt, and the shared
 * primitives of core/ui. Every value here cites its source so the
 * integration agent can verify instead of trusting the redesign.
 *
 * One real colour role with both mode values and its source line.
 */
public data class RdRealRole(
    val role: String,
    val lightArgb: Long,
    val darkArgb: Long,
    val source: String,
    val redesignToken: String,
)

/** One real component or surface the redesign reuses or improves. */
public data class RdRealComponent(
    val name: String,
    val source: String,
    val redesignUse: String,
)

/** Evidence table for the redesign base. */
public object RdRealBase {
    /** Branch and commit the evidence was read from. */
    public const val SOURCE_REF: String = "origin/dev d3f5a1f4"

    /** Theme file, relative to the repository root. */
    public const val THEME_FILE: String =
        "apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/ui/theme/LutterTheme.kt"

    /** Real Material 3 roles, light and dark, with redesign token names. */
    public val roles: List<RdRealRole> =
        listOf(
            RdRealRole("primary", 0xFF3F51B5, 0xFFBAC3FF, "LutterTheme.kt:85,116", "accent"),
            RdRealRole("onPrimary", 0xFFFFFFFF, 0xFF08218A, "LutterTheme.kt:86,117", "textOnAccent"),
            RdRealRole("primaryContainer", 0xFFDEE0FF, 0xFF2A3A9E, "LutterTheme.kt:87,118", "surfaceSelected"),
            RdRealRole("secondary", 0xFF5B5D72, 0xFFC4C5DD, "LutterTheme.kt:89,120", "textMuted"),
            RdRealRole("secondaryContainer", 0xFFE0E0F9, 0xFF434559, "LutterTheme.kt:91,122", "badgeSurface"),
            RdRealRole("tertiary", 0xFF00696E, 0xFF80D4DA, "LutterTheme.kt:93,124", "success"),
            RdRealRole("error", 0xFFBA1A1A, 0xFFFFB4AB, "LutterTheme.kt:97,128", "danger"),
            RdRealRole("errorContainer", 0xFFFFDAD6, 0xFF93000A, "LutterTheme.kt:99,130", "dangerSoft"),
            RdRealRole("surface", 0xFFFBF8FF, 0xFF131318, "LutterTheme.kt:103,134", "surfacePanel"),
            RdRealRole("onSurface", 0xFF1B1B21, 0xFFE4E1E9, "LutterTheme.kt:104,135", "textPrimary"),
            RdRealRole("surfaceVariant", 0xFFE3E1EC, 0xFF46464F, "LutterTheme.kt:105,136", "surfaceCanvas"),
            RdRealRole("onSurfaceVariant", 0xFF46464F, 0xFFC7C5D0, "LutterTheme.kt:106,137", "textSecondary"),
            RdRealRole("outline", 0xFF777680, 0xFF918F9A, "LutterTheme.kt:107,138", "hairlineStrong"),
            RdRealRole("outlineVariant", 0xFFC7C5D0, 0xFF46464F, "LutterTheme.kt:108,139", "hairline"),
            RdRealRole("inverseSurface", 0xFF303038, 0xFFE4E1E9, "LutterTheme.kt:110,141", "tooltipSurface"),
        )

    /** Spacing scale of LutterSpacing, in dp. */
    public val spacingDp: List<Int> = listOf(4, 8, 12, 16, 24)

    /** Corner radii of LutterShapes, in dp. */
    public val shapeDp: List<Int> = listOf(4, 8, 12, 16, 24)

    /** Expanded pane widths of the real shell, in dp. */
    public val paletteWidthDp: Int = 240

    /** Inspector width cap of the real shell, in dp. */
    public val inspectorWidthDp: Int = 300

    /** Real surfaces and primitives, and how the redesign uses each. */
    public val components: List<RdRealComponent> =
        listOf(
            RdRealComponent(
                "EditorShell expanded three panes",
                "EditorShell.kt:1304-1415",
                "Desktop keeps rail, left pane, canvas, right pane; adds document tabs and a status bar",
            ),
            RdRealComponent(
                "EditorShell compact sheets",
                "EditorShell.kt:163-168,651-840",
                "Mobile keeps canvas plus bottom sheet inspector and bottom navigation",
            ),
            RdRealComponent(
                "EditorTopBar icon actions",
                "EditorShell.kt:1009-1130",
                "Same icon actions; one labelled primary added, overflow stays trailing",
            ),
            RdRealComponent(
                "CanvasPane surfaceVariant backdrop",
                "EditorPanes.kt:209",
                "Canvas backdrop stays surfaceVariant; device frame and selection tag added",
            ),
            RdRealComponent(
                "PalettePane search and rows",
                "PalettePane.kt:344-368",
                "Search field kept; category chips and tile grid added above recents",
            ),
            RdRealComponent(
                "TreePane indent and row icons",
                "TreePane.kt:441,584-645",
                "16dp indent and lock, visibility, edit, delete row icons kept",
            ),
            RdRealComponent(
                "InspectorPane title and type line",
                "EditorPanes.kt:1717-1723",
                "Title plus type line kept; label and value columns aligned",
            ),
            RdRealComponent(
                "PreviewBar run and device controls",
                "PreviewBar.kt:83-98,227-276",
                "Run pill and device chips above the canvas",
            ),
            RdRealComponent(
                "SectionHeader",
                "core/ui SectionHeader.kt:17-31",
                "Pane section titles with one trailing action",
            ),
            RdRealComponent(
                "OverflowMenuButton",
                "core/ui OverflowMenuButton.kt:31-57",
                "Trailing MoreVert overflow on every surface",
            ),
            RdRealComponent(
                "SwitchRow",
                "core/ui SwitchRow.kt:24-49",
                "Boolean settings as label, consequence and switch rows",
            ),
            RdRealComponent(
                "Icons.Filled extended set",
                "EditorShell.kt:982-1112, TreePane.kt:514-645",
                "Same filled family in previews; no second icon style",
            ),
        )

    /** Derived tiers that sit between real roles, declared honestly. */
    public val derivedTokens: List<String> =
        listOf(
            "surfaceRaised",
            "surfaceSunken",
            "surfaceHover",
            "textDisabled",
            "accentHover",
            "accentPressed",
            "scrollThumb",
        )

    /** Role by Material name, or null. */
    public fun role(name: String): RdRealRole? = roles.firstOrNull { it.role == name }

    /** Whether every cited role maps to a declared redesign token. */
    public fun allTokensDeclared(): Boolean = roles.all { RdTokens.hasColor(it.redesignToken) }

    /** Whether token values still equal the real role values. */
    public fun valuesMatchTheme(): Boolean =
        roles.all { real ->
            val token = RdTokens.color(real.redesignToken)
            token != null &&
                token.lightArgb == real.lightArgb &&
                token.darkArgb == real.darkArgb
        }
}
