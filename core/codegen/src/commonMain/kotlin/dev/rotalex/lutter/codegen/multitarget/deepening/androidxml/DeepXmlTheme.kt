
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Material 3 theme attribute, typography and shape appearance emission for Android XML.
 *
 * Material 3 color roles mapped to their theme attribute names.
 */
public val deepXmlColorRoleAttrs: Map<String, String> =
    mapOf(
        "primary" to "colorPrimary",
        "onPrimary" to "colorOnPrimary",
        "primaryContainer" to "colorPrimaryContainer",
        "onPrimaryContainer" to "colorOnPrimaryContainer",
        "primaryFixed" to "colorPrimaryFixed",
        "primaryFixedDim" to "colorPrimaryFixedDim",
        "onPrimaryFixed" to "colorOnPrimaryFixed",
        "onPrimaryFixedVariant" to "colorOnPrimaryFixedVariant",
        "secondary" to "colorSecondary",
        "onSecondary" to "colorOnSecondary",
        "secondaryContainer" to "colorSecondaryContainer",
        "onSecondaryContainer" to "colorOnSecondaryContainer",
        "tertiary" to "colorTertiary",
        "onTertiary" to "colorOnTertiary",
        "tertiaryContainer" to "colorTertiaryContainer",
        "onTertiaryContainer" to "colorOnTertiaryContainer",
        "error" to "colorError",
        "onError" to "colorOnError",
        "errorContainer" to "colorErrorContainer",
        "onErrorContainer" to "colorOnErrorContainer",
        "background" to "android:colorBackground",
        "onBackground" to "colorOnBackground",
        "surface" to "colorSurface",
        "onSurface" to "colorOnSurface",
        "surfaceVariant" to "colorSurfaceVariant",
        "onSurfaceVariant" to "colorOnSurfaceVariant",
        "surfaceContainer" to "colorSurfaceContainer",
        "surfaceContainerHigh" to "colorSurfaceContainerHigh",
        "surfaceContainerHighest" to "colorSurfaceContainerHighest",
        "surfaceContainerLow" to "colorSurfaceContainerLow",
        "surfaceContainerLowest" to "colorSurfaceContainerLowest",
        "outline" to "colorOutline",
        "outlineVariant" to "colorOutlineVariant",
        "inverseSurface" to "colorSurfaceInverse",
        "inverseOnSurface" to "colorOnSurfaceInverse",
        "inversePrimary" to "colorPrimaryInverse",
    )

/** Material 3 type scale roles mapped to text appearance style names. */
public val deepXmlTypographyRoles: Map<String, String> =
    mapOf(
        "displayLarge" to "TextAppearance.Material3.DisplayLarge",
        "displayMedium" to "TextAppearance.Material3.DisplayMedium",
        "displaySmall" to "TextAppearance.Material3.DisplaySmall",
        "headlineLarge" to "TextAppearance.Material3.HeadlineLarge",
        "headlineMedium" to "TextAppearance.Material3.HeadlineMedium",
        "headlineSmall" to "TextAppearance.Material3.HeadlineSmall",
        "titleLarge" to "TextAppearance.Material3.TitleLarge",
        "titleMedium" to "TextAppearance.Material3.TitleMedium",
        "titleSmall" to "TextAppearance.Material3.TitleSmall",
        "bodyLarge" to "TextAppearance.Material3.BodyLarge",
        "bodyMedium" to "TextAppearance.Material3.BodyMedium",
        "bodySmall" to "TextAppearance.Material3.BodySmall",
        "labelLarge" to "TextAppearance.Material3.LabelLarge",
        "labelMedium" to "TextAppearance.Material3.LabelMedium",
        "labelSmall" to "TextAppearance.Material3.LabelSmall",
    )

/** Resolves a color role to its `?attr/` theme reference. */
public fun deepXmlThemeColorReference(role: String): String {
    val attr = deepXmlColorRoleAttrs[role] ?: return "?attr/colorPrimary"
    return "?attr/$attr"
}

/** Resolves a typography role to its text appearance style reference. */
public fun deepXmlTextAppearanceReference(role: String): String {
    val style = deepXmlTypographyRoles[role] ?: "TextAppearance.Material3.BodyLarge"
    return "@style/$style"
}

/**
 * Emits a Material 3 theme style from role to color entries.
 *
 * Known roles become their theme attribute items in canonical role order; unknown roles
 * are reported and skipped so a typo never silently produces a broken theme.
 */
public fun deepXmlEmitMaterialTheme(
    themeName: String,
    dark: Boolean,
    roleColors: Map<String, String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val items = mutableMapOf<String, String>()
    for (role in deepXmlColorRoleAttrs.keys) {
        val color = roleColors[role] ?: continue
        items[deepXmlColorRoleAttrs.getValue(role)] = deepXmlResolveColorValue(color)
    }
    for (role in roleColors.keys) {
        if (role !in deepXmlColorRoleAttrs) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "theme.unknownColorRole",
                    message = "Unknown Material color role: $role",
                    severity = DeepXmlSeverity.WARNING,
                    prop = role,
                )
        }
    }
    val parent =
        if (dark) {
            "Theme.Material3.Dark.NoActionBar"
        } else {
            "Theme.Material3.Light.NoActionBar"
        }
    val style =
        DeepXmlStyle(
            name = deepXmlSanitizeStyleName(themeName, "Theme.App"),
            parent = parent,
            items = items,
        )
    return DeepXmlSnippet(
        deepXmlEmitStylesDocument(listOf(style), options).code,
        diagnostics,
    )
}

/** Emits light and dark theme styles in one document. */
public fun deepXmlEmitMaterialThemes(
    baseName: String,
    lightColors: Map<String, String>,
    darkColors: Map<String, String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val light = deepXmlEmitMaterialTheme(baseName, dark = false, lightColors, options)
    val dark = deepXmlEmitMaterialTheme(baseName + ".Dark", dark = true, darkColors, options)
    val lightStyles = deepXmlParse(light.code)?.children ?: emptyList()
    val darkStyles = deepXmlParse(dark.code)?.children ?: emptyList()
    val body =
        (lightStyles + darkStyles).joinToString("\n\n") { element ->
            deepXmlIndentLines(deepXmlRender(element, options), options.indentWidth)
        }
    val document =
        buildString {
            if (options.includeXmlDeclaration) {
                append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
            }
            append("<resources>\n")
            append(body).append("\n")
            append("</resources>\n")
        }
    return DeepXmlSnippet(document, light.diagnostics + dark.diagnostics)
}

/** One typography override for [deepXmlEmitTypographyStyles]. */
public data class DeepXmlTextStyleOverride(
    val role: String,
    val fontSizeSp: Float = 0f,
    val lineHeightSp: Float = 0f,
    val fontFamily: String = "",
    val letterSpacing: Float = 0f,
)

/** Emits text appearance styles overriding the given type scale roles. */
public fun deepXmlEmitTypographyStyles(
    styles: List<DeepXmlTextStyleOverride>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val definitions = mutableListOf<DeepXmlStyle>()
    for (style in styles) {
        val parent = deepXmlTypographyRoles[style.role]
        if (parent == null) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "theme.unknownTextStyle",
                    message = "Unknown Material typography role: ${style.role}",
                    severity = DeepXmlSeverity.WARNING,
                    prop = style.role,
                )
            continue
        }
        val items = mutableMapOf<String, String>()
        if (style.fontSizeSp > 0f) {
            items["android:textSize"] = deepXmlSp(style.fontSizeSp)
        }
        if (style.lineHeightSp > 0f) {
            items["android:lineHeight"] = deepXmlSp(style.lineHeightSp)
        }
        if (style.fontFamily.isNotEmpty()) {
            items["android:fontFamily"] = style.fontFamily
        }
        if (style.letterSpacing != 0f) {
            items["android:letterSpacing"] = style.letterSpacing.toString()
        }
        definitions +=
            DeepXmlStyle(
                name = "TextAppearance.App." + deepXmlToPascalCase(style.role),
                parent = parent,
                items = items,
            )
    }
    val document = deepXmlEmitStylesDocument(definitions, options)
    return DeepXmlSnippet(document.code, diagnostics + document.diagnostics)
}

/** Emits a shape appearance overlay style with corner family and sizes. */
public fun deepXmlEmitShapeAppearance(
    name: String,
    cornerFamily: String = "rounded",
    cornerSizeDp: Float = 12f,
    cornerSizesDp: Map<String, Float> = emptyMap(),
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    if (cornerFamily !in setOf("rounded", "cut")) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "theme.shapeFamily.unknown",
                message = "Unknown corner family: $cornerFamily",
                prop = "cornerFamily",
            )
    }
    if (cornerSizeDp < 0f) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "theme.cornerSize.negative",
                message = "Corner size must not be negative",
                prop = "cornerSize",
            )
    }
    val items = mutableMapOf<String, String>()
    items["cornerFamily"] = cornerFamily
    if (cornerSizesDp.isEmpty()) {
        items["cornerSize"] = deepXmlDp(cornerSizeDp)
    } else {
        for ((corner, size) in cornerSizesDp.entries.sortedBy { it.key }) {
            items["cornerSize" + deepXmlToPascalCase(corner)] = deepXmlDp(size)
        }
    }
    val style =
        DeepXmlStyle(
            name = deepXmlSanitizeStyleName(name, "ShapeAppearanceOverlay.App"),
            parent = "",
            items = items,
        )
    val document = deepXmlEmitStylesDocument(listOf(style), options)
    return DeepXmlSnippet(document.code, diagnostics + document.diagnostics)
}

/** Emits a theme overlay applying a color scheme seed to a subtree. */
public fun deepXmlEmitThemeOverlay(
    name: String,
    roleColors: Map<String, String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val items = mutableMapOf<String, String>()
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    for ((role, color) in roleColors.entries.sortedBy { it.key }) {
        val attr = deepXmlColorRoleAttrs[role]
        if (attr == null) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "theme.unknownColorRole",
                    message = "Unknown Material color role: $role",
                    severity = DeepXmlSeverity.WARNING,
                    prop = role,
                )
        } else {
            items[attr] = deepXmlResolveColorValue(color)
        }
    }
    val style =
        DeepXmlStyle(
            name = deepXmlSanitizeStyleName(name, "ThemeOverlay.App"),
            parent = "",
            items = items,
        )
    val document = deepXmlEmitStylesDocument(listOf(style), options)
    return DeepXmlSnippet(document.code, diagnostics + document.diagnostics)
}

/** Widget style parents for common Material components, keyed by widget name. */
public val deepXmlWidgetStyleParents: Map<String, String> =
    mapOf(
        "MaterialButton" to "Widget.Material3.Button",
        "MaterialButton.Outlined" to "Widget.Material3.Button.OutlinedButton",
        "MaterialButton.Text" to "Widget.Material3.Button.TextButton",
        "MaterialButton.Tonal" to "Widget.Material3.Button.TonalButton",
        "MaterialButton.Elevated" to "Widget.Material3.Button.ElevatedButton",
        "Chip.Filter" to "Widget.Material3.Chip.Filter",
        "Chip.Assist" to "Widget.Material3.Chip.Assist",
        "Chip.Input" to "Widget.Material3.Chip.Input",
        "Chip.Suggestion" to "Widget.Material3.Chip.Suggestion",
        "TextInputLayout.Filled" to "Widget.Material3.TextInputLayout.FilledBox",
        "TextInputLayout.Outlined" to "Widget.Material3.TextInputLayout.OutlinedBox",
        "MaterialCardView" to "Widget.Material3.CardView.Elevated",
        "MaterialCardView.Outlined" to "Widget.Material3.CardView.Outlined",
        "FloatingActionButton" to "Widget.Material3.FloatingActionButton.Primary",
        "ExtendedFloatingActionButton" to "Widget.Material3.ExtendedFloatingActionButton.Primary",
        "BottomNavigationView" to "Widget.Material3.BottomNavigationView",
        "NavigationRailView" to "Widget.Material3.NavigationRailView",
        "TabLayout" to "Widget.Material3.TabLayout",
        "MaterialToolbar" to "Widget.Material3.Toolbar",
        "Slider" to "Widget.Material3.Slider",
        "MaterialSwitch" to "Widget.Material3.CompoundButton.MaterialSwitch",
        "MaterialCheckBox" to "Widget.Material3.CompoundButton.CheckBox",
        "MaterialRadioButton" to "Widget.Material3.CompoundButton.RadioButton",
        "LinearProgressIndicator" to "Widget.Material3.LinearProgressIndicator",
        "CircularProgressIndicator" to "Widget.Material3.CircularProgressIndicator",
        "MaterialDivider" to "Widget.Material3.MaterialDivider",
    )

/** Resolves the default Material style parent for a widget name. */
public fun deepXmlWidgetStyleParent(widgetName: String): String = deepXmlWidgetStyleParents[widgetName] ?: ""
