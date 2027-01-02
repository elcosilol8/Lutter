package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Theme generation: document tokens become a Material 3 `ColorScheme`, a
 * `TextTheme`, and an `AppTokens` constants class for everything that has
 * no Material slot (spacing, radii, custom colours).
 *
 * Token classification is by name and value shape together: a colour value
 * named `primary` fills the colour scheme, a number named `spacingMd`
 * becomes a spacing constant, a number named `bodyLarge` becomes a text
 * role size. Unclassifiable tokens are still emitted as constants so no
 * design value is silently dropped.
 */
public object FlutterThemeGenerator {
    /**
     * File path of the generated theme.
     */
    public const val THEME_PATH: String = "lib/theme/app_theme.dart"

    /**
     * File path of the generated token constants.
     */
    public const val TOKENS_PATH: String = "lib/theme/app_tokens.dart"

    /**
     * Classification of one theme token.
     */
    public enum class TokenKind {
        /** Fills a ColorScheme slot. */
        COLOR_SCHEME,

        /** Custom colour constant. */
        COLOR,

        /** Text theme role size. */
        TEXT_ROLE,

        /** Spacing constant. */
        SPACING,

        /** Corner radius constant. */
        RADIUS,

        /** Font family name. */
        FONT_FAMILY,

        /** Any other constant kept verbatim. */
        OTHER,
    }

    /**
     * Classifies [name] with [value] into a [TokenKind].
     */
    public fun classify(
        name: String,
        value: MtValue,
    ): TokenKind {
        val normalized = FlutterColors.normalizeTokenName(name)
        return when {
            FlutterColors.colorSchemeSlot(name) != null && isColorValue(value) -> {
                TokenKind.COLOR_SCHEME
            }

            FlutterTypography.textThemeRole(name) != null && value is MtValue.Number -> {
                TokenKind.TEXT_ROLE
            }

            normalized.startsWith("spacing") ||
                normalized.startsWith("space") ||
                normalized.startsWith("gap") ||
                normalized.startsWith("padding") ||
                normalized.startsWith("margin") -> {
                TokenKind.SPACING
            }

            normalized.startsWith("radius") || normalized.startsWith("corner") -> {
                TokenKind.RADIUS
            }

            normalized.contains("fontfamily") || normalized == "font" -> {
                TokenKind.FONT_FAMILY
            }

            isColorValue(value) -> {
                TokenKind.COLOR
            }

            else -> {
                TokenKind.OTHER
            }
        }
    }

    /**
     * True when [value] can be read as a colour.
     */
    public fun isColorValue(value: MtValue): Boolean =
        when (value) {
            is MtValue.Color -> true
            is MtValue.Text -> FlutterColors.parseColorText(value.value) != null
            else -> false
        }

    /**
     * ARGB value of a colour token, or null.
     */
    public fun colorArgb(value: MtValue): Long? =
        when (value) {
            is MtValue.Color -> value.argb
            is MtValue.Text -> FlutterColors.parseColorText(value.value)
            else -> null
        }

    /**
     * Seed colour for `ColorScheme.fromSeed`: the primary token when the
     * theme defines one, otherwise a neutral Material blue.
     */
    public fun seedColor(theme: MtTheme): Long {
        for ((name, value) in theme.tokens) {
            if (FlutterColors.normalizeTokenName(name) == "primary") {
                colorArgb(value)?.let { return it }
            }
        }
        return 0xFF6750A4L
    }

    /**
     * Generates `app_theme.dart` with light and dark `ThemeData` built
     * from the document tokens. The document theme decides which brightness
     * is primary; the other is derived from the same seed so the generated
     * app supports both.
     */
    public fun generateTheme(
        theme: MtTheme,
        options: FlutterOptions,
        report: FlutterReport,
    ): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        writer.line()
        writer.doc(
            "Material theme generated from the '${theme.name}' document theme. " +
                "Colour scheme slots come from matching tokens; everything else " +
                "lives in AppTokens.",
        )
        writer.braced("abstract final class AppTheme") {
            doc("Light theme.")
            line("static ThemeData get light => _build(Brightness.light);")
            line()
            doc("Dark theme.")
            line("static ThemeData get dark => _build(Brightness.dark);")
            line()
            doc("Theme mode matching the document theme brightness.")
            line(
                "static const ThemeMode themeMode = " +
                    if (theme.dark) "ThemeMode.dark;" else "ThemeMode.light;",
            )
            line()
            braced("static ThemeData _build(Brightness brightness)") {
                val seed = DartLiteral.color(seedColor(theme))
                line("final scheme = ColorScheme.fromSeed(")
                line("  seedColor: const $seed,")
                line("  brightness: brightness,")
                line(").copyWith(")
                for ((name, value) in theme.tokens.entries.sortedBy { it.key }) {
                    if (classify(name, value) != TokenKind.COLOR_SCHEME) continue
                    val slot = FlutterColors.colorSchemeSlot(name) ?: continue
                    val argb = colorArgb(value) ?: continue
                    line("  $slot: const ${DartLiteral.color(argb)},")
                }
                line(");")
                line("return ThemeData(")
                line("  useMaterial3: ${options.useMaterial3},")
                line("  colorScheme: scheme,")
                fontFamilyToken(theme)?.let { family ->
                    line("  fontFamily: ${DartLiteral.string(family)},")
                }
                val textTheme = textThemeLines(theme)
                if (textTheme.isNotEmpty()) {
                    line("  textTheme: const TextTheme(")
                    for (textLine in textTheme) line("    $textLine")
                    line("  ),")
                }
                line("  appBarTheme: AppBarTheme(")
                line("    backgroundColor: scheme.surface,")
                line("    foregroundColor: scheme.onSurface,")
                line("    elevation: 0.0,")
                line("  ),")
                line(");")
            }
        }
        for ((name, value) in theme.tokens) {
            if (classify(name, value) == TokenKind.OTHER && value is MtValue.MapValue) {
                report.warning(
                    FlutterDiagnosticCode.UNMAPPED_TOKEN,
                    "theme token '$name' is a nested map and was emitted as a raw constant",
                )
            }
        }
        return writer.build()
    }

    /**
     * Font family token value when the theme defines one.
     */
    public fun fontFamilyToken(theme: MtTheme): String? {
        for ((name, value) in theme.tokens) {
            if (classify(name, value) == TokenKind.FONT_FAMILY && value is MtValue.Text) {
                return value.value
            }
        }
        return null
    }

    /**
     * `TextTheme` argument lines for role size tokens.
     */
    public fun textThemeLines(theme: MtTheme): List<String> {
        val lines = mutableListOf<String>()
        for ((name, value) in theme.tokens.entries.sortedBy { it.key }) {
            if (classify(name, value) != TokenKind.TEXT_ROLE) continue
            val role = FlutterTypography.textThemeRole(name) ?: continue
            val size = (value as? MtValue.Number)?.value ?: continue
            lines += "$role: TextStyle(fontSize: ${DartLiteral.number(size)}),"
        }
        return lines
    }

    /**
     * Generates `app_tokens.dart`: every token as a typed constant, grouped
     * by classification, plus default spacing and radius scales when the
     * document does not define them so generated code can always reference
     * `AppTokens.spacingMd` and `AppTokens.radiusMd`.
     */
    public fun generateTokens(theme: MtTheme): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        writer.line()
        writer.doc(
            "Design tokens generated from the '${theme.name}' document theme. " +
                "Spacing and radius scales fall back to Material defaults when " +
                "the document does not define them.",
        )
        writer.braced("abstract final class AppTokens") {
            val emitted = LinkedHashSet<String>()
            val groups =
                theme.tokens.entries
                    .groupBy { classify(it.key, it.value) }
            val order =
                listOf(
                    TokenKind.COLOR_SCHEME,
                    TokenKind.COLOR,
                    TokenKind.SPACING,
                    TokenKind.RADIUS,
                    TokenKind.TEXT_ROLE,
                    TokenKind.FONT_FAMILY,
                    TokenKind.OTHER,
                )
            for (kind in order) {
                val entries = groups[kind]?.sortedBy { it.key } ?: continue
                if (entries.isEmpty()) continue
                doc(groupTitle(kind))
                for ((name, value) in entries) {
                    val identifier = DartNames.identifier(name)
                    if (!emitted.add(identifier)) continue
                    line(constantDeclaration(identifier, value))
                }
                line()
            }
            doc("Default spacing scale.")
            for ((name, size) in defaultSpacing) {
                if (emitted.add(name)) {
                    line("static const double $name = ${DartLiteral.number(size)};")
                }
            }
            line()
            doc("Default corner radius scale.")
            for ((name, size) in defaultRadius) {
                if (emitted.add(name)) {
                    line("static const double $name = ${DartLiteral.number(size)};")
                }
            }
        }
        return writer.build()
    }

    private fun groupTitle(kind: TokenKind): String =
        when (kind) {
            TokenKind.COLOR_SCHEME -> "Colour scheme tokens."
            TokenKind.COLOR -> "Custom colours."
            TokenKind.SPACING -> "Spacing tokens."
            TokenKind.RADIUS -> "Corner radius tokens."
            TokenKind.TEXT_ROLE -> "Text role sizes."
            TokenKind.FONT_FAMILY -> "Font families."
            TokenKind.OTHER -> "Other tokens."
        }

    /**
     * One typed constant declaration for a token value.
     */
    public fun constantDeclaration(
        identifier: String,
        value: MtValue,
    ): String =
        when (value) {
            is MtValue.Color -> {
                "static const Color $identifier = ${DartLiteral.color(value.argb)};"
            }

            is MtValue.Text -> {
                val argb = FlutterColors.parseColorText(value.value)
                if (argb != null) {
                    "static const Color $identifier = ${DartLiteral.color(argb)};"
                } else {
                    "static const String $identifier = ${DartLiteral.string(value.value)};"
                }
            }

            is MtValue.Number -> {
                "static const double $identifier = ${DartLiteral.number(value.value)};"
            }

            is MtValue.Bool -> {
                "static const bool $identifier = ${DartLiteral.bool(value.value)};"
            }

            is MtValue.ListValue -> {
                "static const List<dynamic> $identifier = ${DartLiteral.list(value.items) { "null" }};"
            }

            is MtValue.MapValue -> {
                "static const Map<String, dynamic> $identifier = " +
                    "${DartLiteral.map(value.entries) { "null" }};"
            }

            is MtValue.TokenRef -> {
                "static const String $identifier = ${DartLiteral.string(value.name)};"
            }

            is MtValue.Binding -> {
                "static const String $identifier = ${DartLiteral.string(value.path)};"
            }

            MtValue.Null -> {
                "static const dynamic $identifier = null;"
            }
        }

    /**
     * Material spacing scale used when the document defines none.
     */
    public val defaultSpacing: List<Pair<String, Double>> =
        listOf(
            "spacingXs" to 4.0,
            "spacingSm" to 8.0,
            "spacingMd" to 16.0,
            "spacingLg" to 24.0,
            "spacingXl" to 32.0,
        )

    /**
     * Material corner radius scale used when the document defines none.
     */
    public val defaultRadius: List<Pair<String, Double>> =
        listOf(
            "radiusSm" to 4.0,
            "radiusMd" to 12.0,
            "radiusLg" to 16.0,
            "radiusXl" to 28.0,
        )
}
