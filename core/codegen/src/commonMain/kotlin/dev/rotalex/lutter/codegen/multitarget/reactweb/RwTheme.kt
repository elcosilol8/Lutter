package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Theme generation for React web as CSS custom properties.
 *
 * Light tokens live on :root, dark tokens under a data-theme attribute
 * and a prefers-color-scheme media query, so toggling themes needs no
 * re-render of component styles.
 */
internal object RwTheme {
    /** Default light colors keyed by token name. */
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
        )

    /** Default dark colors keyed by token name. */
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
        )

    /** Default spacing tokens in pixels. */
    val defaultSpacing: Map<String, Double> =
        linkedMapOf(
            "spacingNone" to 0.0,
            "spacingXs" to 4.0,
            "spacingSm" to 8.0,
            "spacingMd" to 16.0,
            "spacingLg" to 24.0,
            "spacingXl" to 32.0,
            "spacingXxl" to 48.0,
        )

    /** Default radius tokens in pixels. */
    val defaultRadii: Map<String, Double> =
        linkedMapOf(
            "radiusNone" to 0.0,
            "radiusSm" to 4.0,
            "radiusMd" to 8.0,
            "radiusLg" to 12.0,
            "radiusXl" to 16.0,
            "radiusFull" to 999.0,
        )

    /** Default typography size tokens in pixels. */
    val defaultTypography: Map<String, Double> =
        linkedMapOf(
            "fontDisplayLarge" to 57.0,
            "fontHeadlineLarge" to 32.0,
            "fontHeadlineMedium" to 28.0,
            "fontTitleLarge" to 22.0,
            "fontTitleMedium" to 16.0,
            "fontBodyLarge" to 16.0,
            "fontBodyMedium" to 14.0,
            "fontBodySmall" to 12.0,
            "fontLabelLarge" to 14.0,
            "fontLabelMedium" to 12.0,
        )

    /** CSS value for a token, by shape. */
    fun tokenCssValue(value: MtValue): String? =
        when (value) {
            is MtValue.Color -> {
                RwValue.colorString(value.argb)
            }

            is MtValue.Number -> {
                RwFormat.px(value.value)
            }

            is MtValue.Text -> {
                value.value.trim().takeIf { it.isNotEmpty() }?.let {
                    if (RwValue.isHexColor(it)) RwValue.normalizeHexColor(it) else it
                }
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.TokenRef -> {
                RwValue.tokenCss(value.name)
            }

            else -> {
                null
            }
        }

    /** Whether a token is a color token. */
    fun isColorToken(
        name: String,
        value: MtValue,
    ): Boolean {
        if (value is MtValue.Color) return true
        if (value is MtValue.Text && RwValue.isHexColor(value.value)) return true
        val lower = name.lowercase()
        return lower in defaultLightColors.keys.map { it.lowercase() } ||
            lower.startsWith("color")
    }

    /** Custom property declarations for a color map plus overrides. */
    fun colorDeclarations(
        defaults: Map<String, String>,
        overrides: Map<String, MtValue>,
        level: Int,
    ): String {
        val merged = LinkedHashMap<String, String>()
        for ((name, value) in defaults) {
            merged[RwNames.cssVariable(name)] = value
        }
        for ((name, value) in overrides) {
            val css = tokenCssValue(value) ?: continue
            merged[RwNames.cssVariable(name)] = css
        }
        return merged.entries.joinToString("\n") { entry ->
            RwFormat.indent(entry.key + ": " + entry.value + ";", level)
        }
    }

    /** Custom property declarations for numeric token groups. */
    fun numericDeclarations(
        defaults: Map<String, Double>,
        theme: MtTheme,
        prefixes: List<String>,
        level: Int,
    ): String {
        val merged = LinkedHashMap<String, String>()
        for ((name, value) in defaults) {
            merged[RwNames.cssVariable(name)] = RwFormat.px(value)
        }
        for ((name, value) in theme.tokens) {
            val lower = name.lowercase()
            if (prefixes.any { lower.startsWith(it) }) {
                tokenCssValue(value)?.let {
                    merged[RwNames.cssVariable(name)] = it
                }
            }
        }
        return merged.entries.joinToString("\n") { entry ->
            RwFormat.indent(entry.key + ": " + entry.value + ";", level)
        }
    }

    /** Declarations for tokens outside the known groups. */
    fun otherDeclarations(
        theme: MtTheme,
        level: Int,
    ): String {
        val lines = mutableListOf<String>()
        for ((name, value) in theme.tokens) {
            if (isColorToken(name, value)) continue
            val lower = name.lowercase()
            if (lower.startsWith("spacing") ||
                lower.startsWith("radius") ||
                lower.startsWith("font") ||
                lower.startsWith("corner")
            ) {
                continue
            }
            val css = tokenCssValue(value) ?: continue
            lines +=
                RwFormat.indent(
                    RwNames.cssVariable(name) + ": " + css + ";",
                    level,
                )
        }
        return lines.joinToString("\n")
    }

    /** Full theme.css content. */
    fun themeCss(theme: MtTheme): String {
        val colorOverrides =
            theme.tokens.filter { entry ->
                isColorToken(entry.key, entry.value)
            }
        val lightOverrides = if (theme.dark) emptyMap() else colorOverrides
        val darkOverrides = if (theme.dark) colorOverrides else emptyMap()
        val builder = StringBuilder()
        builder.append(RwFormat.cssHeader("Theme tokens for " + theme.name + "."))
        builder.append("\n\n")
        builder.append(":root {\n")
        builder.append("  color-scheme: light;\n")
        builder.append(colorDeclarations(defaultLightColors, lightOverrides, 1))
        builder.append("\n")
        builder.append(
            numericDeclarations(
                defaultSpacing,
                theme,
                listOf("spacing", "space", "gap"),
                1,
            ),
        )
        builder.append("\n")
        builder.append(
            numericDeclarations(
                defaultRadii,
                theme,
                listOf("radius", "corner", "shape"),
                1,
            ),
        )
        builder.append("\n")
        builder.append(
            numericDeclarations(
                defaultTypography,
                theme,
                listOf("font", "text", "type"),
                1,
            ),
        )
        val other = otherDeclarations(theme, 1)
        if (other.isNotEmpty()) builder.append("\n").append(other)
        builder.append("\n")
        builder.append("  --font-family: system-ui, -apple-system, 'Segoe UI', sans-serif;\n")
        builder.append("}\n\n")
        builder.append("[data-theme='dark'] {\n")
        builder.append("  color-scheme: dark;\n")
        builder.append(colorDeclarations(defaultDarkColors, darkOverrides, 1))
        builder.append("\n}\n\n")
        builder.append("@media (prefers-color-scheme: dark) {\n")
        builder.append("  :root:not([data-theme='light']) {\n")
        builder.append("    color-scheme: dark;\n")
        builder.append(colorDeclarations(defaultDarkColors, darkOverrides, 2))
        builder.append("\n  }\n}\n\n")
        builder.append(globalBaseCss())
        return builder.toString()
    }

    /** Global base styles shipped with the theme. */
    fun globalBaseCss(): String =
        """
            |*,
            |*::before,
            |*::after {
            |  box-sizing: border-box;
            |}
            |
            |body {
            |  margin: 0;
            |  font-family: var(--font-family);
            |  background-color: var(--background);
            |  color: var(--on-background);
            |  line-height: 1.5;
            |  -webkit-font-smoothing: antialiased;
            |}
            |
            |#root {
            |  min-height: 100dvh;
            |  display: flex;
            |  flex-direction: column;
            |}
            |
            |img,
            |svg,
            |video {
            |  max-width: 100%;
            |}
            |
            |:focus-visible {
            |  outline: 2px solid var(--primary);
            |  outline-offset: 2px;
            |}
            |
            |@media (prefers-reduced-motion: reduce) {
            |  *,
            |  *::before,
            |  *::after {
            |    transition: none;
            |    animation: none;
            |    scroll-behavior: auto;
            |  }
            |}
        """.trimMargin() + "\n"

    /** Token names referenced in a tree. */
    fun referencedTokens(root: MtNode): Set<String> {
        val result = mutableSetOf<String>()
        for (node in RwImports.walk(root)) {
            for (prop in node.props) collectTokens(prop.value, result)
        }
        return result
    }

    /** Collects nested token references. */
    fun collectTokens(
        value: MtValue,
        into: MutableSet<String>,
    ) {
        when (value) {
            is MtValue.TokenRef -> {
                into += value.name
            }

            is MtValue.ListValue -> {
                value.items.forEach { collectTokens(it, into) }
            }

            is MtValue.MapValue -> {
                value.entries.values.forEach {
                    collectTokens(it, into)
                }
            }

            else -> {
                Unit
            }
        }
    }

    /** Referenced tokens the theme and defaults do not define. */
    fun missingTokens(
        theme: MtTheme,
        referenced: Set<String>,
    ): List<String> {
        val defined =
            theme.tokens.keys
                .map { RwNames.kebab(it) }
                .toSet()
        val defaults =
            (
                defaultLightColors.keys + defaultSpacing.keys +
                    defaultRadii.keys + defaultTypography.keys
            ).map { RwNames.kebab(it) }
                .toSet()
        return referenced
            .map { RwNames.kebab(it) }
            .filter { it !in defined && it !in defaults }
            .distinct()
            .sorted()
    }
}
