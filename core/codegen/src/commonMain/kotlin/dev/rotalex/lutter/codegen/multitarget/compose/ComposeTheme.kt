
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Material 3 theme, typography, shapes and token generation.
 *
 * Classification of a theme token for code generation.
 */
internal enum class ComposeTokenKind {
    COLOR_ROLE,
    COLOR,
    TYPOGRAPHY,
    SHAPE,
    SPACING,
    RADIUS,
    FONT_SIZE,
    TEXT,
    BOOLEAN,
    NUMBER,
    OTHER,
}

/** Classifies one theme token by name and value type. */
internal fun composeTokenKind(
    name: String,
    value: MtValue,
): ComposeTokenKind {
    val key = composeCatalogKey(name.substringAfterLast('.').substringAfterLast('/'))
    return when {
        composeColorRole(name) != null && value is MtValue.Color -> ComposeTokenKind.COLOR_ROLE
        composeTypographyRole(name) != null -> ComposeTokenKind.TYPOGRAPHY
        composeShapeRole(name) != null -> ComposeTokenKind.SHAPE
        value is MtValue.Color -> ComposeTokenKind.COLOR
        key.contains("spacing") || key.contains("space") || key.contains("gap") -> ComposeTokenKind.SPACING
        key.contains("radius") || key.contains("corner") -> ComposeTokenKind.RADIUS
        key.contains("fontsize") || key.contains("textsize") -> ComposeTokenKind.FONT_SIZE
        value is MtValue.Text -> ComposeTokenKind.TEXT
        value is MtValue.Bool -> ComposeTokenKind.BOOLEAN
        value is MtValue.Number -> ComposeTokenKind.NUMBER
        else -> ComposeTokenKind.OTHER
    }
}

/** Whether a token name is scoped to the dark scheme. */
internal fun composeIsDarkToken(name: String): Boolean = composeCatalogKey(name).startsWith("dark")

/** Whether a token name is scoped to the light scheme. */
internal fun composeIsLightToken(name: String): Boolean = composeCatalogKey(name).startsWith("light")

/** Token name without a light or dark scope prefix. */
internal fun composeUnscopedTokenName(name: String): String {
    val segments = name.split('.', '/', '-').filter { it.isNotEmpty() }
    if (segments.isEmpty()) return name
    val head = composeCatalogKey(segments.first())
    return if (head == "dark" || head == "light") segments.drop(1).joinToString(".") else name
}

/**
 * Generates the theme file: color schemes, typography, shapes, the token
 * object for tokens without a Material role, and the theme wrapper.
 */
internal fun generateComposeThemeFile(
    document: MtDocument,
    options: ComposeBackendOptions,
): MtGeneratedFile {
    val ctx = ComposeEmitContext(document, options)
    val body = mutableListOf<String>()
    body.addAll(composeColorSchemeLines(document, ctx, dark = false))
    body.add("")
    body.addAll(composeColorSchemeLines(document, ctx, dark = true))
    body.add("")
    body.addAll(composeTypographyLines(document, ctx))
    body.add("")
    body.addAll(composeShapeLines(document, ctx))
    body.add("")
    body.addAll(composeTokenObjectLines(document, ctx))
    body.add("")
    body.addAll(composeThemeWrapperLines(document, options, ctx))
    val content =
        composeKotlinFile(
            options.subPackage("theme"),
            ctx.imports,
            body,
            "Generated Material 3 theme for " + document.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.filePath("theme", "LutterTheme.kt"), content)
}

/** Color scheme declaration for one brightness. */
internal fun composeColorSchemeLines(
    document: MtDocument,
    ctx: ComposeEmitContext,
    dark: Boolean,
): List<String> {
    val function = if (dark) "darkColorScheme" else "lightColorScheme"
    val name = if (dark) "LutterDarkColorScheme" else "LutterLightColorScheme"
    ctx.imports.add("androidx.compose.material3.$function")
    ctx.imports.add("androidx.compose.material3.ColorScheme")
    val roles = linkedMapOf<String, Long>()
    for ((tokenName, value) in document.theme.tokens) {
        if (value !is MtValue.Color) continue
        val scopedDark = composeIsDarkToken(tokenName)
        val scopedLight = composeIsLightToken(tokenName)
        if (dark && scopedLight) continue
        if (!dark && scopedDark) continue
        val unscoped = composeUnscopedTokenName(tokenName)
        val role = composeColorRole(unscoped) ?: continue
        val existing = roles[role]
        val scoped = scopedDark || scopedLight
        if (existing == null || scoped) roles[role] = value.argb
    }
    val lines = mutableListOf<String>()
    lines.add("/** " + if (dark) "Dark" else "Light" + " color scheme generated from theme tokens. */")
    if (roles.isEmpty()) {
        lines.add("val $name: ColorScheme = $function()")
        return lines
    }
    ctx.imports.add("androidx.compose.ui.graphics.Color")
    lines.add("val $name: ColorScheme = $function(")
    for ((role, argb) in roles) {
        lines.add("    $role = " + composeColorLiteral(argb) + ",")
    }
    lines.add(")")
    return lines
}

/** Typography declaration from typography and font size tokens. */
internal fun composeTypographyLines(
    document: MtDocument,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Typography")
    val styles = linkedMapOf<String, MutableList<String>>()
    for ((tokenName, value) in document.theme.tokens) {
        val role = composeTypographyRole(composeUnscopedTokenName(tokenName)) ?: continue
        val arguments = styles.getOrPut(role) { mutableListOf() }
        when (value) {
            is MtValue.Number -> {
                ctx.imports.add("androidx.compose.material3.TextStyle")
                ctx.imports.add("androidx.compose.ui.unit.sp")
                arguments.add("fontSize = " + composeFormatNumber(value.value) + ".sp")
            }

            is MtValue.MapValue -> {
                ctx.imports.add("androidx.compose.material3.TextStyle")
                val size = value.entries["fontSize"] as? MtValue.Number
                if (size != null) {
                    ctx.imports.add("androidx.compose.ui.unit.sp")
                    arguments.add("fontSize = " + composeFormatNumber(size.value) + ".sp")
                }
                val height = value.entries["lineHeight"] as? MtValue.Number
                if (height != null) {
                    ctx.imports.add("androidx.compose.ui.unit.sp")
                    arguments.add("lineHeight = " + composeFormatNumber(height.value) + ".sp")
                }
                val spacing = value.entries["letterSpacing"] as? MtValue.Number
                if (spacing != null) {
                    ctx.imports.add("androidx.compose.ui.unit.sp")
                    arguments.add("letterSpacing = " + composeFormatNumber(spacing.value) + ".sp")
                }
                val weight = value.entries["fontWeight"]
                if (weight is MtValue.Number || weight is MtValue.Text) {
                    ctx.imports.add("androidx.compose.ui.text.font.FontWeight")
                    val probe = MtNode(MtId("token"), "Text", listOf(MtProp("fontWeight", weight)))
                    val expr = composeFontWeightExpr(probe, ctx)
                    if (expr != null) arguments.add("fontWeight = $expr")
                }
            }

            else -> {
                Unit
            }
        }
    }
    val lines = mutableListOf<String>()
    lines.add("/** Typography generated from theme tokens. */")
    val usable = styles.filterValues { it.isNotEmpty() }
    if (usable.isEmpty()) {
        lines.add("val LutterTypography: Typography = Typography()")
        return lines
    }
    lines.add("val LutterTypography: Typography = Typography(")
    for ((role, arguments) in usable) {
        lines.add("    $role = TextStyle(" + arguments.joinToString(", ") + "),")
    }
    lines.add(")")
    return lines
}

/** Shapes declaration from shape and radius tokens. */
internal fun composeShapeLines(
    document: MtDocument,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Shapes")
    val shapes = linkedMapOf<String, Double>()
    for ((tokenName, value) in document.theme.tokens) {
        val role = composeShapeRole(composeUnscopedTokenName(tokenName)) ?: continue
        val radius =
            when (value) {
                is MtValue.Number -> {
                    value.value
                }

                is MtValue.Text -> {
                    value.value
                        .removeSuffix("dp")
                        .trim()
                        .toDoubleOrNull()
                }

                else -> {
                    null
                }
            } ?: continue
        shapes[role] = radius
    }
    val lines = mutableListOf<String>()
    lines.add("/** Shapes generated from theme tokens. */")
    if (shapes.isEmpty()) {
        lines.add("val LutterShapes: Shapes = Shapes()")
        return lines
    }
    ctx.imports.add("androidx.compose.foundation.shape.RoundedCornerShape")
    ctx.imports.add("androidx.compose.ui.unit.dp")
    lines.add("val LutterShapes: Shapes = Shapes(")
    for ((role, radius) in shapes) {
        lines.add("    $role = RoundedCornerShape(" + composeFormatNumber(radius) + ".dp),")
    }
    lines.add(")")
    return lines
}

/** Token object holding every token without a Material role. */
internal fun composeTokenObjectLines(
    document: MtDocument,
    ctx: ComposeEmitContext,
): List<String> {
    val lines = mutableListOf<String>()
    lines.add("/** Theme tokens that have no Material 3 role. */")
    lines.add("object LutterTokens {")
    val allocator = ComposeNameAllocator()
    var emitted = 0
    for ((tokenName, value) in document.theme.tokens) {
        val kind = composeTokenKind(tokenName, value)
        if (kind == ComposeTokenKind.COLOR_ROLE) continue
        if (kind == ComposeTokenKind.TYPOGRAPHY && value !is MtValue.Text) continue
        if (kind == ComposeTokenKind.SHAPE) continue
        val property = allocator.claim(composeTokenPropertyName(composeUnscopedTokenName(tokenName)))
        val declaration = composeTokenDeclaration(property, kind, value, ctx) ?: continue
        lines.add("    /** Token " + tokenName + ". */")
        lines.add("    " + declaration)
        emitted++
    }
    if (emitted == 0) {
        lines.add("    /** Placeholder kept so token references always resolve. */")
        lines.add("    val defaultSpacing: Int = 0")
    }
    lines.add("}")
    return lines
}

/** One typed token property declaration. */
internal fun composeTokenDeclaration(
    property: String,
    kind: ComposeTokenKind,
    value: MtValue,
    ctx: ComposeEmitContext,
): String? =
    when (kind) {
        ComposeTokenKind.COLOR -> {
            val argb = (value as? MtValue.Color)?.argb ?: return null
            ctx.imports.add("androidx.compose.ui.graphics.Color")
            "val $property: Color = " + composeColorLiteral(argb)
        }

        ComposeTokenKind.SPACING, ComposeTokenKind.RADIUS -> {
            val number = (value as? MtValue.Number)?.value ?: return null
            ctx.imports.add("androidx.compose.ui.unit.Dp")
            ctx.imports.add("androidx.compose.ui.unit.dp")
            "val $property: Dp = " + composeFormatNumber(number) + ".dp"
        }

        ComposeTokenKind.FONT_SIZE -> {
            val number = (value as? MtValue.Number)?.value ?: return null
            ctx.imports.add("androidx.compose.ui.unit.TextUnit")
            ctx.imports.add("androidx.compose.ui.unit.sp")
            "val $property: TextUnit = " + composeFormatNumber(number) + ".sp"
        }

        ComposeTokenKind.TEXT -> {
            val text = (value as? MtValue.Text)?.value ?: return null
            "val $property: String = " + composeKotlinStringLiteral(text)
        }

        ComposeTokenKind.BOOLEAN -> {
            val bool = (value as? MtValue.Bool)?.value ?: return null
            "val $property: Boolean = $bool"
        }

        ComposeTokenKind.NUMBER -> {
            val number = (value as? MtValue.Number)?.value ?: return null
            "val $property: Double = " + composeFormatNumber(number) + ".0"
        }

        ComposeTokenKind.TYPOGRAPHY -> {
            val text = (value as? MtValue.Text)?.value ?: return null
            "val $property: String = " + composeKotlinStringLiteral(text)
        }

        else -> {
            null
        }
    }

/** Theme wrapper composable selecting light or dark scheme. */
internal fun composeThemeWrapperLines(
    document: MtDocument,
    options: ComposeBackendOptions,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.isSystemInDarkTheme")
    ctx.imports.add("androidx.compose.material3.MaterialTheme")
    ctx.imports.add("androidx.compose.runtime.Composable")
    val defaultDark = if (document.theme.dark) "true" else "isSystemInDarkTheme()"
    return listOf(
        "/** Applies the generated Material 3 theme to its content. */",
        "@Composable",
        "fun " + options.themeFunctionName + "(",
        "    darkTheme: Boolean = $defaultDark,",
        "    content: @Composable () -> Unit,",
        ") {",
        "    MaterialTheme(",
        "        colorScheme = if (darkTheme) LutterDarkColorScheme else LutterLightColorScheme,",
        "        typography = LutterTypography,",
        "        shapes = LutterShapes,",
        "        content = content,",
        "    )",
        "}",
    )
}
