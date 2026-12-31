package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

/**
 * One step of the typographic scale.
 */
public data class DrwTypeStyle(
    val size: Double,
    val lineHeight: Double,
    val letterSpacing: Double,
)

/**
 * Design tokens and theme emission: colors, spacing, type scale and
 * breakpoints shared by every generated component.
 */
public object DrwTheme {
    private val colors =
        linkedMapOf(
            "primary" to "#6750A4",
            "onPrimary" to "#FFFFFF",
            "primaryContainer" to "#EADDFF",
            "secondary" to "#625B71",
            "tertiary" to "#7D5260",
            "error" to "#B3261E",
            "surface" to "#FEF7FF",
            "onSurface" to "#1D1B20",
            "surfaceVariant" to "#E7E0EC",
            "outline" to "#79747E",
            "background" to "#FEF7FF",
            "onBackground" to "#1D1B20",
            "success" to "#2E7D32",
            "warning" to "#ED6C02",
            "info" to "#0288D1",
            "disabled" to "#9E9E9E",
        )

    private val spacing =
        linkedMapOf(
            "none" to 0.0,
            "xxs" to 2.0,
            "xs" to 4.0,
            "sm" to 8.0,
            "md" to 12.0,
            "lg" to 16.0,
            "xl" to 24.0,
            "xxl" to 32.0,
            "xxxl" to 48.0,
            "huge" to 64.0,
        )

    private val typeScale =
        linkedMapOf(
            "displayLarge" to DrwTypeStyle(57.0, 64.0, -0.25),
            "displayMedium" to DrwTypeStyle(45.0, 52.0, 0.0),
            "displaySmall" to DrwTypeStyle(36.0, 44.0, 0.0),
            "headlineLarge" to DrwTypeStyle(32.0, 40.0, 0.0),
            "headlineMedium" to DrwTypeStyle(28.0, 36.0, 0.0),
            "headlineSmall" to DrwTypeStyle(24.0, 32.0, 0.0),
            "titleLarge" to DrwTypeStyle(22.0, 28.0, 0.0),
            "titleMedium" to DrwTypeStyle(16.0, 24.0, 0.15),
            "titleSmall" to DrwTypeStyle(14.0, 20.0, 0.1),
            "bodyLarge" to DrwTypeStyle(16.0, 24.0, 0.5),
            "bodyMedium" to DrwTypeStyle(14.0, 20.0, 0.25),
            "bodySmall" to DrwTypeStyle(12.0, 16.0, 0.4),
            "labelLarge" to DrwTypeStyle(14.0, 20.0, 0.1),
            "labelMedium" to DrwTypeStyle(12.0, 16.0, 0.5),
            "labelSmall" to DrwTypeStyle(11.0, 16.0, 0.5),
        )

    private val breakpoints =
        linkedMapOf(
            "compact" to 0.0,
            "medium" to 600.0,
            "expanded" to 840.0,
            "large" to 1200.0,
            "extraLarge" to 1600.0,
        )

    /**
     * Hex color for a token name, falling back to the primary token.
     */
    public fun hexOf(token: String): String =
        colors[token] ?: colors[DrwNames.identifier(token)] ?: colors.getValue("primary")

    /**
     * Color expression for a token name in target syntax.
     */
    public fun colorOf(token: String): String = "'" + hexOf(token) + "'"

    /**
     * Spacing value for a scale step name.
     */
    public fun spacingOf(step: String): Double = spacing[step] ?: 0.0

    /**
     * Nearest spacing step name for a raw value.
     */
    public fun nearestSpacing(value: Double): String =
        spacing.entries.minByOrNull { kotlin.math.abs(it.value - value) }?.key ?: "none"

    /**
     * Type style for a scale step name.
     */
    public fun typeStyle(step: String): DrwTypeStyle = typeScale[step] ?: typeScale.getValue("bodyMedium")

    /**
     * Breakpoint width for a window size class name.
     */
    public fun breakpointOf(name: String): Double = breakpoints[name] ?: 0.0

    /**
     * Window size class for a viewport width.
     */
    public fun sizeClass(width: Double): String =
        when {
            width >= breakpointOf("extraLarge") -> "extraLarge"
            width >= breakpointOf("large") -> "large"
            width >= breakpointOf("expanded") -> "expanded"
            width >= breakpointOf("medium") -> "medium"
            else -> "compact"
        }

    /**
     * True when the width counts as a phone layout.
     */
    public fun isCompact(width: Double): Boolean = sizeClass(width) == "compact"

    /**
     * Column count suggested for a grid at the given width.
     */
    public fun gridColumns(width: Double): Int =
        when (sizeClass(width)) {
            "compact" -> 4
            "medium" -> 8
            "expanded" -> 12
            else -> 12
        }

    /**
     * Every color token name, in declaration order.
     */
    public fun colorTokens(): List<String> = colors.keys.toList()

    /**
     * Every spacing step name, in declaration order.
     */
    public fun spacingSteps(): List<String> = spacing.keys.toList()

    /**
     * Every type scale step name, in declaration order.
     */
    public fun typeSteps(): List<String> = typeScale.keys.toList()

    /**
     * Every breakpoint name, in declaration order.
     */
    public fun breakpointNames(): List<String> = breakpoints.keys.toList()

    /**
     * CSS custom property block for the token set.
     */
    public fun cssVariables(selector: String = ":root"): String {
        val builder = StringBuilder()
        builder.appendLine(selector + " {")
        for ((name, hex) in colors) {
            builder.appendLine("  --color-" + DrwNames.kebabCase(name) + ": " + hex + ";")
        }
        for ((name, value) in spacing) {
            builder.appendLine("  --space-" + name + ": " + value.toInt() + "px;")
        }
        for ((name, style) in typeScale) {
            builder.appendLine("  --text-" + DrwNames.kebabCase(name) + ": " + style.size.toInt() + "px;")
        }
        builder.append("}")
        return builder.toString()
    }

    /**
     * Dark scheme variable overrides under a media query.
     */
    public fun darkCssVariables(): String =
        listOf(
            "@media (prefers-color-scheme: dark) {",
            cssVariables(":root").prependIndent("  "),
            "}",
        ).joinToString("\n")

    /**
     * TypeScript theme object mirroring the CSS variables.
     */
    public fun themeObject(dark: Boolean = false): String {
        val builder = StringBuilder()
        builder.appendLine("export const theme = {")
        builder.appendLine("  dark: " + dark + ",")
        builder.appendLine("  colors: {")
        for ((name, hex) in colors) {
            builder.appendLine("    " + name + ": '" + hex + "',")
        }
        builder.appendLine("  },")
        builder.append("} as const;")
        return builder.toString()
    }
}
