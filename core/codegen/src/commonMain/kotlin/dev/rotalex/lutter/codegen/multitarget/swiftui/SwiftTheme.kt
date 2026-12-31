package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Theme generation for SwiftUI: colour tokens become a ThemePalette struct
 * with light and dark instances delivered through the environment, spacing
 * and radius tokens become Theme constants, and font tokens become Dynamic
 * Type font values. A complete fallback palette guarantees every member
 * referenced by generated views exists.
 */
public object SwiftTheme {
    /** Fallback light palette values by member name. */
    public val fallbackLight: Map<String, Long> =
        linkedMapOf(
            "primary" to 0xFF6750A4L,
            "onPrimary" to 0xFFFFFFFFL,
            "primaryContainer" to 0xFFEADDFFL,
            "onPrimaryContainer" to 0xFF21005DL,
            "secondary" to 0xFF625B71L,
            "onSecondary" to 0xFFFFFFFFL,
            "secondaryContainer" to 0xFFE8DEF8L,
            "onSecondaryContainer" to 0xFF1D192BL,
            "tertiary" to 0xFF7D5260L,
            "onTertiary" to 0xFFFFFFFFL,
            "error" to 0xFFB3261EL,
            "onError" to 0xFFFFFFFFL,
            "errorContainer" to 0xFFF9DEDCL,
            "onErrorContainer" to 0xFF410E0BL,
            "background" to 0xFFFEF7FFL,
            "onBackground" to 0xFF1D1B20L,
            "surface" to 0xFFFEF7FFL,
            "onSurface" to 0xFF1D1B20L,
            "surfaceVariant" to 0xFFE7E0ECL,
            "onSurfaceVariant" to 0xFF49454FL,
            "outline" to 0xFF79747EL,
            "outlineVariant" to 0xFFCAC4D0L,
            "inverseSurface" to 0xFF322F35L,
            "inverseOnSurface" to 0xFFF5EFF7L,
            "success" to 0xFF1B7A43L,
            "warning" to 0xFF9A6700L,
            "info" to 0xFF0B57D0L,
        )

    /** Fallback dark palette values by member name. */
    public val fallbackDark: Map<String, Long> =
        linkedMapOf(
            "primary" to 0xFFD0BCFFL,
            "onPrimary" to 0xFF381E72L,
            "primaryContainer" to 0xFF4F378BL,
            "onPrimaryContainer" to 0xFFEADDFFL,
            "secondary" to 0xFFCCC2DCL,
            "onSecondary" to 0xFF332D41L,
            "secondaryContainer" to 0xFF4A4458L,
            "onSecondaryContainer" to 0xFFE8DEF8L,
            "tertiary" to 0xFFEFB8C8L,
            "onTertiary" to 0xFF633B48L,
            "error" to 0xFFF2B8B5L,
            "onError" to 0xFF601410L,
            "errorContainer" to 0xFF8C1D18L,
            "onErrorContainer" to 0xFFF9DEDCL,
            "background" to 0xFF141218L,
            "onBackground" to 0xFFE6E0E9L,
            "surface" to 0xFF141218L,
            "onSurface" to 0xFFE6E0E9L,
            "surfaceVariant" to 0xFF49454FL,
            "onSurfaceVariant" to 0xFFCAC4D0L,
            "outline" to 0xFF938F99L,
            "outlineVariant" to 0xFF49454FL,
            "inverseSurface" to 0xFFE6E0E9L,
            "inverseOnSurface" to 0xFF322F35L,
            "success" to 0xFF6DD58CL,
            "warning" to 0xFFF9C74FL,
            "info" to 0xFFA8C7FAL,
        )

    /** Spacing, radius and size constants emitted on the Theme enum. */
    public val fallbackConstants: Map<String, Double> =
        linkedMapOf(
            "spacingXs" to 4.0,
            "spacingSm" to 8.0,
            "spacingMd" to 16.0,
            "spacingLg" to 24.0,
            "spacingXl" to 32.0,
            "radiusSmall" to 8.0,
            "radiusMedium" to 12.0,
            "radiusLarge" to 16.0,
            "radiusExtraLarge" to 28.0,
            "radiusFull" to 999.0,
            "topBarHeight" to 64.0,
            "bottomBarHeight" to 80.0,
            "fabSize" to 56.0,
            "touchTarget" to 44.0,
            "contentMaxWidth" to 1200.0,
        )

    /** True when a token name marks a dark variant. */
    public fun isDarkVariant(name: String): Boolean {
        val lower = name.lowercase()
        return lower.startsWith("dark-") ||
            lower.startsWith("dark.") ||
            lower.endsWith("-dark") ||
            lower.endsWith(".dark") ||
            lower.contains("-dark-")
    }

    /** Base token name with the dark marker removed. */
    public fun darkBaseName(name: String): String {
        var result = name
        result = result.removePrefix("dark-").removePrefix("dark.")
        result = result.removeSuffix("-dark").removeSuffix(".dark")
        result = result.replace("-dark-", "-")
        return result
    }

    /** Palette member name for a colour token, stripping color prefixes. */
    public fun memberName(tokenName: String): String {
        var name = tokenName
        name = name.removePrefix("color-").removePrefix("color.").removePrefix("color")
        if (name.isEmpty()) name = tokenName
        return SwiftNames.identifier(SwiftNames.camel(name, "primary"))
    }

    /** True when a token should become a palette colour. */
    public fun isColorToken(
        name: String,
        value: MtValue,
    ): Boolean {
        if (value is MtValue.Color) return true
        val lower = name.lowercase()
        if (lower.contains("spacing") || lower.contains("radius") || lower.contains("font")) return false
        return lower.contains("color") ||
            lower.contains("primary") ||
            lower.contains("secondary") ||
            lower.contains("tertiary") ||
            lower.contains("surface") ||
            lower.contains("background") ||
            lower.contains("error") ||
            lower.contains("outline") ||
            lower.contains("success") ||
            lower.contains("warning") ||
            lower.contains("info")
    }

    /** True when a token should become a numeric Theme constant. */
    public fun isConstantToken(
        name: String,
        value: MtValue,
    ): Boolean {
        val lower = name.lowercase()
        return lower.contains("spacing") ||
            lower.contains("radius") ||
            lower.contains("corner") ||
            lower.contains("height") ||
            lower.contains("width") ||
            (lower.contains("size") && !lower.contains("font"))
    }

    /** Colour palettes for a theme: member name to ARGB for light and dark. */
    public fun palettes(theme: MtTheme): Pair<Map<String, Long>, Map<String, Long>> {
        val light = LinkedHashMap(fallbackLight)
        val dark = LinkedHashMap(fallbackDark)
        for ((name, value) in theme.tokens) {
            if (!isColorToken(name, value)) continue
            val argb =
                when (value) {
                    is MtValue.Color -> value.argb
                    is MtValue.Text -> SwiftValues.parseHexColor(value.value)
                    else -> null
                } ?: continue
            when {
                isDarkVariant(name) -> dark[memberName(darkBaseName(name))] = argb
                theme.dark -> dark[memberName(name)] = argb
                else -> light[memberName(name)] = argb
            }
        }
        for (member in light.keys) {
            if (member !in dark) dark[member] = light.getValue(member)
        }
        for (member in dark.keys) {
            if (member !in light) light[member] = dark.getValue(member)
        }
        return light to dark
    }

    /** Numeric constants for a theme, merged over the fallbacks. */
    public fun constants(theme: MtTheme): Map<String, Double> {
        val out = LinkedHashMap(fallbackConstants)
        for ((name, value) in theme.tokens) {
            if (!isConstantToken(name, value)) continue
            val number = (value as? MtValue.Number)?.value ?: continue
            out[SwiftNames.camel(name, "spacingMd")] = number
        }
        return out
    }

    /** Complete Theme.swift content for a document. */
    public fun themeFile(document: MtDocument): String {
        val (light, dark) = palettes(document.theme)
        val constants = constants(document.theme)
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        writer.line()
        writer.block("struct ThemePalette") {
            for (member in light.keys) {
                writer.line("var $member: Color")
            }
            writer.line()
            writer.block("static let light = ThemePalette") {
                val entries = light.entries.toList()
                entries.forEachIndexed { index, (member, argb) ->
                    val comma = if (index < entries.size - 1) "," else ""
                    writer.line(member + ": " + SwiftValues.argbExpr(argb) + comma)
                }
            }
            writer.line()
            writer.block("static let dark = ThemePalette") {
                val entries = dark.entries.toList()
                entries.forEachIndexed { index, (member, argb) ->
                    val comma = if (index < entries.size - 1) "," else ""
                    writer.line(member + ": " + SwiftValues.argbExpr(argb) + comma)
                }
            }
        }
        writer.line()
        writer.block("enum Theme") {
            for ((name, value) in constants) {
                writer.line(
                    "static let " + SwiftNames.identifier(name) + ": CGFloat = " +
                        SwiftValues.doubleLiteral(value),
                )
            }
            writer.line()
            writer.line("static let fontCaption: Font = .caption")
            writer.line("static let fontBody: Font = .body")
            writer.line("static let fontTitle: Font = .title3")
            writer.line("static let fontHeadline: Font = .title")
            writer.line("static let fontDisplay: Font = .largeTitle")
        }
        writer.line()
        writer.block("private struct ThemePaletteKey: EnvironmentKey") {
            writer.line("static let defaultValue: ThemePalette = .light")
        }
        writer.line()
        writer.block("extension EnvironmentValues") {
            writer.block("var mtTheme: ThemePalette") {
                writer.block("get") {
                    writer.line("self[ThemePaletteKey.self]")
                }
                writer.block("set") {
                    writer.line("self[ThemePaletteKey.self] = newValue")
                }
            }
        }
        return writer.toString()
    }

    /** Referenced colour tokens with no palette member, for diagnostics. */
    public fun undefinedTokens(document: MtDocument): List<String> {
        val (light, _) = palettes(document.theme)
        val found = LinkedHashSet<String>()

        fun visitValue(value: MtValue) {
            when (value) {
                is MtValue.TokenRef -> {
                    if (isColorToken(value.name, value) && memberName(value.name) !in light) {
                        found += value.name
                    }
                }

                is MtValue.ListValue -> {
                    value.items.forEach(::visitValue)
                }

                is MtValue.MapValue -> {
                    value.entries.values.forEach(::visitValue)
                }

                else -> {
                    Unit
                }
            }
        }

        fun visitNode(node: dev.rotalex.lutter.model.multitarget.MtNode) {
            node.props.forEach { visitValue(it.value) }
            node.children.forEach(::visitNode)
        }
        document.screens.forEach { visitNode(it.root) }
        document.components.forEach { visitNode(it.root) }
        return found.toList()
    }
}
