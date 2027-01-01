package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Theme generation for React Native.
 *
 * Document tokens merge over a Material-like default palette and become
 * a typed theme object plus a React context with a useTheme hook, so
 * token references in styles resolve at compile time.
 */
internal object RnTheme {
    /** Default light color tokens keyed by camelCase name. */
    val defaultLightColors: Map<String, String> =
        linkedMapOf(
            "primary" to "#6750A4",
            "onPrimary" to "#FFFFFF",
            "primaryContainer" to "#EADDFF",
            "onPrimaryContainer" to "#21005D",
            "secondary" to "#625B71",
            "onSecondary" to "#FFFFFF",
            "secondaryContainer" to "#E8DEF8",
            "onSecondaryContainer" to "#1D192B",
            "tertiary" to "#7D5260",
            "onTertiary" to "#FFFFFF",
            "error" to "#BA1A1A",
            "onError" to "#FFFFFF",
            "errorContainer" to "#FFDAD6",
            "onErrorContainer" to "#410002",
            "background" to "#FEF7FF",
            "onBackground" to "#1D1B20",
            "surface" to "#FEF7FF",
            "onSurface" to "#1D1B20",
            "surfaceVariant" to "#E7E0EC",
            "onSurfaceVariant" to "#49454F",
            "outline" to "#79747E",
            "outlineVariant" to "#CAC4D0",
            "inverseSurface" to "#322F35",
            "inverseOnSurface" to "#F5EFF7",
            "scrim" to "#000000",
            "shadow" to "#000000",
        )

    /** Default dark color tokens keyed by camelCase name. */
    val defaultDarkColors: Map<String, String> =
        linkedMapOf(
            "primary" to "#D0BCFF",
            "onPrimary" to "#381E72",
            "primaryContainer" to "#4F378B",
            "onPrimaryContainer" to "#EADDFF",
            "secondary" to "#CCC2DC",
            "onSecondary" to "#332D41",
            "secondaryContainer" to "#4A4458",
            "onSecondaryContainer" to "#E8DEF8",
            "tertiary" to "#EFB8C8",
            "onTertiary" to "#633B48",
            "error" to "#FFB4AB",
            "onError" to "#690005",
            "errorContainer" to "#93000A",
            "onErrorContainer" to "#FFDAD6",
            "background" to "#141218",
            "onBackground" to "#E6E0E9",
            "surface" to "#141218",
            "onSurface" to "#E6E0E9",
            "surfaceVariant" to "#49454F",
            "onSurfaceVariant" to "#CAC4D0",
            "outline" to "#938F99",
            "outlineVariant" to "#49454F",
            "inverseSurface" to "#E6E0E9",
            "inverseOnSurface" to "#322F35",
            "scrim" to "#000000",
            "shadow" to "#000000",
        )

    /** Default spacing scale in density-independent pixels. */
    val defaultSpacing: Map<String, Double> =
        linkedMapOf(
            "none" to 0.0,
            "xs" to 4.0,
            "sm" to 8.0,
            "md" to 16.0,
            "lg" to 24.0,
            "xl" to 32.0,
            "xxl" to 48.0,
        )

    /** Default corner radius scale. */
    val defaultRadii: Map<String, Double> =
        linkedMapOf(
            "none" to 0.0,
            "sm" to 4.0,
            "md" to 8.0,
            "lg" to 12.0,
            "xl" to 16.0,
            "full" to 999.0,
        )

    /** Default typography sizes. */
    val defaultTypography: Map<String, Double> =
        linkedMapOf(
            "displayLarge" to 57.0,
            "headlineLarge" to 32.0,
            "headlineMedium" to 28.0,
            "titleLarge" to 22.0,
            "titleMedium" to 16.0,
            "bodyLarge" to 16.0,
            "bodyMedium" to 14.0,
            "bodySmall" to 12.0,
            "labelLarge" to 14.0,
            "labelMedium" to 12.0,
            "labelSmall" to 11.0,
        )

    /** Default elevation steps. */
    val defaultElevation: Map<String, Double> =
        linkedMapOf(
            "none" to 0.0,
            "low" to 1.0,
            "medium" to 3.0,
            "high" to 6.0,
            "highest" to 12.0,
        )

    /** Tokens of one group from a document theme, keyed by camelCase. */
    fun groupTokens(
        theme: MtTheme,
        group: RnValue.TokenGroup,
    ): Map<String, MtValue> {
        val result = LinkedHashMap<String, MtValue>()
        for ((name, value) in theme.tokens) {
            if (RnValue.tokenGroup(name, value) == group) {
                result[RnNames.tokenKey(name)] = value
            }
        }
        return result
    }

    /** Color expression for a token value, or null when not a color. */
    fun colorTokenExpr(value: MtValue): String? =
        when (value) {
            is MtValue.Color -> {
                RnFormat.stringLiteral(RnValue.colorString(value.argb))
            }

            is MtValue.Text -> {
                if (RnValue.isHexColor(value.value)) {
                    RnFormat.stringLiteral(RnValue.normalizeHexColor(value.value))
                } else {
                    RnFormat.stringLiteral(value.value)
                }
            }

            is MtValue.TokenRef -> {
                RnValue.tokenExpr(value.name)
            }

            else -> {
                null
            }
        }

    /** Numeric expression for a token value. */
    fun numberTokenExpr(value: MtValue): String? =
        when (value) {
            is MtValue.Number -> RnFormat.number(value.value)
            is MtValue.Text -> RnValue.numberOrNull(value)?.let { RnFormat.number(it) }
            is MtValue.TokenRef -> RnValue.tokenExpr(value.name)
            else -> null
        }

    /** Renders one token group object literal. */
    fun renderGroup(
        name: String,
        defaults: Map<String, String>,
        overrides: Map<String, MtValue>,
        exprFor: (MtValue) -> String?,
        level: Int,
    ): String {
        val merged = LinkedHashMap<String, String>()
        for ((key, value) in defaults) merged[key] = value
        for ((key, value) in overrides) {
            val expr = exprFor(value)
            if (expr != null) merged[key] = expr
        }
        val builder = StringBuilder()
        builder.append(RnJsx.pad(level)).append(name).append(": {")
        for ((key, expr) in merged) {
            builder
                .append("\n")
                .append(RnJsx.pad(level + 1))
                .append(key)
                .append(": ")
                .append(expr)
                .append(",")
        }
        builder.append("\n").append(RnJsx.pad(level)).append("},")
        return builder.toString()
    }

    /** Default color map rendered as string literal expressions. */
    fun colorDefaults(dark: Boolean): Map<String, String> {
        val source = if (dark) defaultDarkColors else defaultLightColors
        return source.mapValues { RnFormat.stringLiteral(it.value) }
    }

    /** Default numeric map rendered as number expressions. */
    fun numberDefaults(source: Map<String, Double>): Map<String, String> =
        source.mapValues { RnFormat.number(it.value) }

    /** Full theme.ts file content for a document theme. */
    fun themeFile(theme: MtTheme): String {
        val colors = groupTokens(theme, RnValue.TokenGroup.COLORS)
        val spacing = groupTokens(theme, RnValue.TokenGroup.SPACING)
        val typography = groupTokens(theme, RnValue.TokenGroup.TYPOGRAPHY)
        val radii = groupTokens(theme, RnValue.TokenGroup.RADII)
        val elevation = groupTokens(theme, RnValue.TokenGroup.ELEVATION)
        val other = groupTokens(theme, RnValue.TokenGroup.OTHER)
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Theme tokens for " + theme.name + "."))
        builder.append("\n\n")
        builder.append("import { createContext, useContext } from 'react';\n")
        builder.append("import type { ReactNode } from 'react';\n")
        builder.append("import { useColorScheme } from 'react-native';\n\n")
        builder.append("export const lightTheme = {\n")
        builder.append("  dark: false,\n")
        builder.append(renderGroup("colors", colorDefaults(false), colors, ::colorTokenExpr, 1))
        builder.append("\n")
        builder.append(
            renderGroup("spacing", numberDefaults(defaultSpacing), spacing, ::numberTokenExpr, 1),
        )
        builder.append("\n")
        builder.append(
            renderGroup(
                "typography",
                numberDefaults(defaultTypography),
                typography,
                ::numberTokenExpr,
                1,
            ),
        )
        builder.append("\n")
        builder.append(
            renderGroup("radii", numberDefaults(defaultRadii), radii, ::numberTokenExpr, 1),
        )
        builder.append("\n")
        builder.append(
            renderGroup(
                "elevation",
                numberDefaults(defaultElevation),
                elevation,
                ::numberTokenExpr,
                1,
            ),
        )
        builder.append("\n")
        builder.append(renderOtherTokens(other, 1))
        builder.append("\n} as const;\n\n")
        builder.append("export const darkTheme = {\n")
        builder.append("  ...lightTheme,\n")
        builder.append("  dark: true,\n")
        val darkOverrides = if (theme.dark) colors else emptyMap()
        builder.append(
            renderGroup("colors", colorDefaults(true), darkOverrides, ::colorTokenExpr, 1),
        )
        builder.append("\n} as const;\n\n")
        builder.append("export type Theme = typeof lightTheme;\n")
        builder.append("export type ThemeColors = Theme['colors'];\n")
        builder.append("export type ColorToken = keyof ThemeColors;\n\n")
        builder.append("export const theme: Theme = ")
        builder.append(if (theme.dark) "darkTheme" else "lightTheme")
        builder.append(";\n\n")
        builder.append(themeContextSource())
        return builder.toString()
    }

    /** Renders unclassified tokens under a tokens group. */
    fun renderOtherTokens(
        tokens: Map<String, MtValue>,
        level: Int,
    ): String {
        val builder = StringBuilder()
        builder.append(RnJsx.pad(level)).append("tokens: {")
        for ((key, value) in tokens) {
            builder
                .append("\n")
                .append(RnJsx.pad(level + 1))
                .append(key)
                .append(": ")
                .append(RnValue.expr(value))
                .append(",")
        }
        if (tokens.isNotEmpty()) builder.append("\n").append(RnJsx.pad(level))
        builder.append("},")
        return builder.toString()
    }

    /** Theme context, provider and hook source. */
    fun themeContextSource(): String =
        """
            |const ThemeContext = createContext<Theme>(theme);
            |
            |export interface ThemeProviderProps {
            |  children: ReactNode;
            |  forceDark?: boolean;
            |}
            |
            |export function ThemeProvider({ children, forceDark }: ThemeProviderProps) {
            |  const scheme = useColorScheme();
            |  const active = (forceDark ?? scheme === 'dark') ? darkTheme : lightTheme;
            |  return <ThemeContext.Provider value={active}>{children}</ThemeContext.Provider>;
            |}
            |
            |export function useTheme(): Theme {
            |  return useContext(ThemeContext);
            |}
        """.trimMargin() + "\n"

    /** Token names referenced by a tree that the theme does not define. */
    fun missingTokens(
        theme: MtTheme,
        referenced: Set<String>,
    ): List<String> {
        val defined =
            theme.tokens.keys
                .map { RnNames.tokenKey(it) }
                .toSet()
        val defaults =
            defaultLightColors.keys + defaultSpacing.keys +
                defaultRadii.keys + defaultTypography.keys + defaultElevation.keys +
                defaultSpacing.keys.map { "spacing" + RnNames.pascal(it) } +
                defaultRadii.keys.map { "radius" + RnNames.pascal(it) } +
                defaultTypography.keys.map { "font" + RnNames.pascal(it) } +
                defaultElevation.keys.map { "elevation" + RnNames.pascal(it) }
        return referenced
            .map { RnNames.tokenKey(it) }
            .filter { it !in defined && it !in defaults }
            .distinct()
            .sorted()
    }

    /** All token reference names inside a tree. */
    fun referencedTokens(root: dev.rotalex.lutter.model.multitarget.MtNode): Set<String> {
        val result = mutableSetOf<String>()
        for (node in RnImports.walk(root)) {
            for (prop in node.props) collectTokens(prop.value, result)
        }
        return result
    }

    /** Collects token names nested inside a value. */
    fun collectTokens(
        value: MtValue,
        into: MutableSet<String>,
    ) {
        when (value) {
            is MtValue.TokenRef -> into += value.name
            is MtValue.ListValue -> value.items.forEach { collectTokens(it, into) }
            is MtValue.MapValue -> value.entries.values.forEach { collectTokens(it, into) }
            else -> Unit
        }
    }
}
