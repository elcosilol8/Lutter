package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

/**
 * One step of the typographic scale.
 */
public data class DfTypeStyle(
    val size: Double,
    val lineHeight: Double,
    val letterSpacing: Double,
)

/**
 * Design tokens and theme emission: colors, spacing, type scale and
 * breakpoints shared by every generated component.
 */
public object DfTheme {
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
            "displayLarge" to DfTypeStyle(57.0, 64.0, -0.25),
            "displayMedium" to DfTypeStyle(45.0, 52.0, 0.0),
            "displaySmall" to DfTypeStyle(36.0, 44.0, 0.0),
            "headlineLarge" to DfTypeStyle(32.0, 40.0, 0.0),
            "headlineMedium" to DfTypeStyle(28.0, 36.0, 0.0),
            "headlineSmall" to DfTypeStyle(24.0, 32.0, 0.0),
            "titleLarge" to DfTypeStyle(22.0, 28.0, 0.0),
            "titleMedium" to DfTypeStyle(16.0, 24.0, 0.15),
            "titleSmall" to DfTypeStyle(14.0, 20.0, 0.1),
            "bodyLarge" to DfTypeStyle(16.0, 24.0, 0.5),
            "bodyMedium" to DfTypeStyle(14.0, 20.0, 0.25),
            "bodySmall" to DfTypeStyle(12.0, 16.0, 0.4),
            "labelLarge" to DfTypeStyle(14.0, 20.0, 0.1),
            "labelMedium" to DfTypeStyle(12.0, 16.0, 0.5),
            "labelSmall" to DfTypeStyle(11.0, 16.0, 0.5),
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
        colors[token] ?: colors[DfNames.identifier(token)] ?: colors.getValue("primary")

    /**
     * Color expression for a token name in target syntax.
     */
    public fun colorOf(token: String): String = "Color(0xFF" + hexOf(token).removePrefix("#") + ")"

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
    public fun typeStyle(step: String): DfTypeStyle = typeScale[step] ?: typeScale.getValue("bodyMedium")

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
     * ThemeData expression for the token set, Material or Cupertino
     * flavoured according to the options.
     */
    public fun themeData(
        ctx: DfContext,
        dark: Boolean = false,
    ): String {
        if (ctx.options.design == DfDesign.CUPERTINO) {
            return listOf(
                "CupertinoThemeData(",
                "  brightness: " + (if (dark) "Brightness.dark" else "Brightness.light") + ",",
                "  primaryColor: " + colorOf("primary") + ",",
                "  scaffoldBackgroundColor: " + colorOf("background") + ",",
                ")",
            ).joinToString("\n")
        }
        val builder = StringBuilder()
        builder.appendLine("ThemeData(")
        builder.appendLine("  useMaterial3: true,")
        builder.appendLine("  brightness: " + (if (dark) "Brightness.dark" else "Brightness.light") + ",")
        builder.appendLine("  colorScheme: ColorScheme.fromSeed(")
        builder.appendLine("    seedColor: " + colorOf("primary") + ",")
        builder.appendLine("    brightness: " + (if (dark) "Brightness.dark" else "Brightness.light") + ",")
        builder.appendLine("  ),")
        builder.appendLine("  scaffoldBackgroundColor: " + colorOf("background") + ",")
        builder.appendLine(")")
        return builder.toString().trimEnd()
    }

    /**
     * TextTheme expression built from the type scale.
     */
    public fun textTheme(): String {
        val builder = StringBuilder()
        builder.appendLine("TextTheme(")
        for ((name, style) in typeScale) {
            builder.appendLine(
                "  " + name + ": TextStyle(fontSize: " + style.size +
                    ", height: " + (style.lineHeight / style.size) +
                    ", letterSpacing: " + style.letterSpacing + "),",
            )
        }
        builder.append(")")
        return builder.toString()
    }
}
