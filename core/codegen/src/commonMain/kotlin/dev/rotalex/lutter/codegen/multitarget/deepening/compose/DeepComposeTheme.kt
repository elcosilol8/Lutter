
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Material 3 color scheme, typography and shape emission for generated Compose code.
 *
 * Material 3 color roles in canonical emission order.
 */
public val deepColorRoles: List<String> =
    listOf(
        "primary",
        "onPrimary",
        "primaryContainer",
        "onPrimaryContainer",
        "inversePrimary",
        "secondary",
        "onSecondary",
        "secondaryContainer",
        "onSecondaryContainer",
        "tertiary",
        "onTertiary",
        "tertiaryContainer",
        "onTertiaryContainer",
        "background",
        "onBackground",
        "surface",
        "onSurface",
        "surfaceVariant",
        "onSurfaceVariant",
        "surfaceTint",
        "inverseSurface",
        "inverseOnSurface",
        "error",
        "onError",
        "errorContainer",
        "onErrorContainer",
        "outline",
        "outlineVariant",
        "scrim",
        "surfaceBright",
        "surfaceDim",
        "surfaceContainer",
        "surfaceContainerHigh",
        "surfaceContainerHighest",
        "surfaceContainerLow",
        "surfaceContainerLowest",
    )

/** Material 3 typography styles in canonical emission order with default sizes in sp. */
public val deepTypographyStyles: Map<String, Float> =
    mapOf(
        "displayLarge" to 57f,
        "displayMedium" to 45f,
        "displaySmall" to 36f,
        "headlineLarge" to 32f,
        "headlineMedium" to 28f,
        "headlineSmall" to 24f,
        "titleLarge" to 22f,
        "titleMedium" to 16f,
        "titleSmall" to 14f,
        "bodyLarge" to 16f,
        "bodyMedium" to 14f,
        "bodySmall" to 12f,
        "labelLarge" to 14f,
        "labelMedium" to 12f,
        "labelSmall" to 11f,
    )

/**
 * Emits a `lightColorScheme` or `darkColorScheme` value from role to hex color entries.
 *
 * Unknown roles are reported and skipped; known roles are emitted in canonical order
 * regardless of map iteration order, keeping output deterministic.
 */
public fun deepEmitColorScheme(
    schemeName: String,
    dark: Boolean,
    roleColors: Map<String, String>,
): DeepSnippet {
    val diagnostics = mutableListOf<DeepDiagnostic>()
    for (role in roleColors.keys) {
        if (role !in deepColorRoles) {
            diagnostics +=
                DeepDiagnostic(
                    code = "theme.unknownColorRole",
                    message = "Unknown Material color role: $role",
                    severity = DeepSeverity.WARNING,
                    prop = role,
                )
        }
    }
    val factory = if (dark) "darkColorScheme" else "lightColorScheme"
    val safeName = deepSanitizeIdentifier(schemeName, "colorScheme")
    val builder = StringBuilder()
    builder
        .append("private val ")
        .append(safeName)
        .append(" = ")
        .append(factory)
        .append("(\n")
    for (role in deepColorRoles) {
        val hex = roleColors[role] ?: continue
        builder
            .append("    ")
            .append(role)
            .append(" = ")
            .append(deepColorLiteral(hex))
            .append(",\n")
    }
    builder.append(")")
    return DeepSnippet(
        builder.toString(),
        setOf(
            "androidx.compose.material3.$factory",
            "androidx.compose.ui.graphics.Color",
        ),
        deepSortDiagnostics(diagnostics),
    )
}

/** Emits both light and dark schemes plus the selector used by the theme wrapper. */
public fun deepEmitColorSchemes(
    baseName: String,
    lightColors: Map<String, String>,
    darkColors: Map<String, String>,
): DeepSnippet {
    val light = deepEmitColorScheme(baseName + "Light", dark = false, lightColors)
    val dark = deepEmitColorScheme(baseName + "Dark", dark = true, darkColors)
    return light.mergedWith(dark, separator = "\n\n")
}

/** One typography style override for [deepEmitTypography]. */
public data class DeepTextStyleSpec(
    val styleName: String,
    val fontSizeSp: Float = 0f,
    val lineHeightSp: Float = 0f,
    val fontWeight: String = "",
    val letterSpacingSp: Float = 0f,
    val fontFamily: String = "",
)

/** Emits a `Typography` value overriding the given styles. */
public fun deepEmitTypography(
    typographyName: String,
    styles: List<DeepTextStyleSpec>,
): DeepSnippet {
    val diagnostics = mutableListOf<DeepDiagnostic>()
    val byName = styles.associateBy { it.styleName }
    for (style in styles) {
        if (style.styleName !in deepTypographyStyles) {
            diagnostics +=
                DeepDiagnostic(
                    code = "theme.unknownTextStyle",
                    message = "Unknown Material typography style: ${style.styleName}",
                    severity = DeepSeverity.WARNING,
                    prop = style.styleName,
                )
        }
        if (style.fontSizeSp < 0f || style.lineHeightSp < 0f) {
            diagnostics +=
                DeepDiagnostic(
                    code = "theme.negativeTextSize",
                    message = "Text style ${style.styleName} has a negative size",
                    prop = style.styleName,
                )
        }
    }
    val safeName = deepSanitizeIdentifier(typographyName, "typography")
    val builder = StringBuilder()
    builder.append("private val ").append(safeName).append(" = Typography(\n")
    for (styleName in deepTypographyStyles.keys) {
        val style = byName[styleName] ?: continue
        val args = mutableListOf<String>()
        if (style.fontFamily.isNotEmpty()) args += "fontFamily = ${style.fontFamily}"
        if (style.fontWeight.isNotEmpty()) args += "fontWeight = FontWeight.${style.fontWeight}"
        if (style.fontSizeSp > 0f) args += "fontSize = " + deepSpLiteral(style.fontSizeSp)
        if (style.lineHeightSp > 0f) args += "lineHeight = " + deepSpLiteral(style.lineHeightSp)
        if (style.letterSpacingSp != 0f) {
            args += "letterSpacing = " + deepSpLiteral(style.letterSpacingSp)
        }
        builder.append("    ").append(styleName).append(" = TextStyle(\n")
        for (arg in args) {
            builder.append("        ").append(arg).append(",\n")
        }
        builder.append("    ),\n")
    }
    builder.append(")")
    val imports =
        mutableSetOf(
            "androidx.compose.material3.Typography",
            "androidx.compose.ui.text.TextStyle",
            "androidx.compose.ui.unit.sp",
        )
    if (styles.any { it.fontWeight.isNotEmpty() }) {
        imports += "androidx.compose.ui.text.font.FontWeight"
    }
    return DeepSnippet(builder.toString(), imports, deepSortDiagnostics(diagnostics))
}

/** Emits a `Shapes` value from corner radii in dp per shape size. */
public fun deepEmitShapes(
    shapesName: String,
    cornerRadiiDp: Map<String, Float>,
): DeepSnippet {
    val order = listOf("extraSmall", "small", "medium", "large", "extraLarge")
    val diagnostics = mutableListOf<DeepDiagnostic>()
    for ((shape, radius) in cornerRadiiDp) {
        if (shape !in order) {
            diagnostics +=
                DeepDiagnostic(
                    code = "theme.unknownShape",
                    message = "Unknown Material shape size: $shape",
                    severity = DeepSeverity.WARNING,
                    prop = shape,
                )
        }
        if (radius < 0f) {
            diagnostics +=
                DeepDiagnostic(
                    code = "theme.negativeCornerRadius",
                    message = "Shape $shape has a negative corner radius",
                    prop = shape,
                )
        }
    }
    val safeName = deepSanitizeIdentifier(shapesName, "shapes")
    val builder = StringBuilder()
    builder.append("private val ").append(safeName).append(" = Shapes(\n")
    for (shape in order) {
        val radius = cornerRadiiDp[shape] ?: continue
        builder
            .append("    ")
            .append(shape)
            .append(" = RoundedCornerShape(")
            .append(deepDpLiteral(radius))
            .append("),\n")
    }
    builder.append(")")
    return DeepSnippet(
        builder.toString(),
        setOf(
            "androidx.compose.material3.Shapes",
            "androidx.compose.foundation.shape.RoundedCornerShape",
            "androidx.compose.ui.unit.dp",
        ),
        deepSortDiagnostics(diagnostics),
    )
}

/**
 * Emits the theme wrapper composable selecting light or dark scheme.
 *
 * When [dynamicColor] is true the wrapper uses dynamic color on Android 12 and above and
 * falls back to the static schemes, matching the standard Material 3 template.
 */
public fun deepEmitThemeWrapper(
    themeName: String,
    lightSchemeName: String,
    darkSchemeName: String,
    typographyName: String = "",
    shapesName: String = "",
    dynamicColor: Boolean = false,
): DeepSnippet {
    val safeTheme = deepSanitizeComposableName(themeName, "AppTheme")
    val builder = StringBuilder()
    builder.append("@Composable\n")
    builder.append("fun ").append(safeTheme).append("(\n")
    builder.append("    darkTheme: Boolean = isSystemInDarkTheme(),\n")
    if (dynamicColor) {
        builder.append("    dynamicColor: Boolean = true,\n")
    }
    builder.append("    content: @Composable () -> Unit,\n")
    builder.append(") {\n")
    if (dynamicColor) {
        builder.append("    val context = LocalContext.current\n")
        builder.append("    val colorScheme = when {\n")
        builder.append("        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {\n")
        builder.append("            if (darkTheme) dynamicDarkColorScheme(context)\n")
        builder.append("            else dynamicLightColorScheme(context)\n")
        builder.append("        }\n")
        builder.append("        darkTheme -> ").append(darkSchemeName).append("\n")
        builder.append("        else -> ").append(lightSchemeName).append("\n")
        builder.append("    }\n")
    } else {
        builder
            .append("    val colorScheme = if (darkTheme) ")
            .append(darkSchemeName)
            .append(" else ")
            .append(lightSchemeName)
            .append("\n")
    }
    builder.append("    MaterialTheme(\n")
    builder.append("        colorScheme = colorScheme,\n")
    if (typographyName.isNotEmpty()) {
        builder.append("        typography = ").append(typographyName).append(",\n")
    }
    if (shapesName.isNotEmpty()) {
        builder.append("        shapes = ").append(shapesName).append(",\n")
    }
    builder.append("        content = content,\n")
    builder.append("    )\n")
    builder.append("}")
    val imports =
        mutableSetOf(
            "androidx.compose.foundation.isSystemInDarkTheme",
            "androidx.compose.material3.MaterialTheme",
            "androidx.compose.runtime.Composable",
        )
    if (dynamicColor) {
        imports += "android.os.Build"
        imports += "androidx.compose.material3.dynamicDarkColorScheme"
        imports += "androidx.compose.material3.dynamicLightColorScheme"
        imports += "androidx.compose.ui.platform.LocalContext"
    }
    return DeepSnippet(builder.toString(), imports)
}

/** Emits a status bar side effect matching the theme background. */
public fun deepEmitStatusBarEffect(darkIcons: Boolean): DeepSnippet {
    val code =
        buildString {
            append("val view = LocalView.current\n")
            append("val background = MaterialTheme.colorScheme.background\n")
            append("SideEffect {\n")
            append("    val window = (view.context as Activity).window\n")
            append("    window.statusBarColor = background.toArgb()\n")
            append("    WindowCompat.getInsetsController(window, view)")
            append(".isAppearanceLightStatusBars = ").append(!darkIcons).append("\n")
            append("}")
        }
    return DeepSnippet(
        code,
        setOf(
            "android.app.Activity",
            "androidx.compose.material3.MaterialTheme",
            "androidx.compose.runtime.SideEffect",
            "androidx.compose.ui.graphics.toArgb",
            "androidx.compose.ui.platform.LocalView",
            "androidx.core.view.WindowCompat",
        ),
    )
}

/** Resolves a theme role name to its `MaterialTheme.colorScheme` expression. */
public fun deepThemeRoleExpression(role: String): String =
    if (role in deepColorRoles) {
        "MaterialTheme.colorScheme.$role"
    } else {
        "MaterialTheme.colorScheme.primary"
    }

/** Resolves a typography style name to its `MaterialTheme.typography` expression. */
public fun deepTypographyExpression(styleName: String): String =
    if (styleName in deepTypographyStyles) {
        "MaterialTheme.typography.$styleName"
    } else {
        "MaterialTheme.typography.bodyLarge"
    }
