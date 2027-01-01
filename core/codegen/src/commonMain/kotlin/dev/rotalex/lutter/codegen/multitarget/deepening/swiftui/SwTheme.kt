package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/** Theme token generation as Swift constants with dark variants. */
public object SwTheme {
    /** Fallback color tokens matching the HTML custom properties. */
    public val fallbackColors: Map<String, Long> =
        linkedMapOf(
            "color.primary" to 0xFF6750A4,
            "color.onPrimary" to 0xFFFFFFFF,
            "color.primaryContainer" to 0xFFEADDFF,
            "color.onPrimaryContainer" to 0xFF21005D,
            "color.secondary" to 0xFF625B71,
            "color.onSecondary" to 0xFFFFFFFF,
            "color.secondaryContainer" to 0xFFE8DEF8,
            "color.onSecondaryContainer" to 0xFF1D192B,
            "color.tertiary" to 0xFF7D5260,
            "color.error" to 0xFFB3261E,
            "color.onError" to 0xFFFFFFFF,
            "color.background" to 0xFFFEF7FF,
            "color.onBackground" to 0xFF1D1B20,
            "color.surface" to 0xFFFEF7FF,
            "color.onSurface" to 0xFF1D1B20,
            "color.surfaceVariant" to 0xFFE7E0EC,
            "color.onSurfaceVariant" to 0xFF49454F,
            "color.outline" to 0xFF79747E,
            "color.outlineVariant" to 0xFFCAC4D0,
            "color.success" to 0xFF146C2E,
        )

    /** Dark fallback color tokens. */
    public val darkFallbackColors: Map<String, Long> =
        linkedMapOf(
            "color.primary" to 0xFFD0BCFF,
            "color.onPrimary" to 0xFF381E72,
            "color.primaryContainer" to 0xFF4F378B,
            "color.onPrimaryContainer" to 0xFFEADDFF,
            "color.secondary" to 0xFFCCC2DC,
            "color.onSecondary" to 0xFF332D41,
            "color.secondaryContainer" to 0xFF4A4458,
            "color.onSecondaryContainer" to 0xFFE8DEF8,
            "color.tertiary" to 0xFFEFB8C8,
            "color.error" to 0xFFF2B8B5,
            "color.onError" to 0xFF601410,
            "color.background" to 0xFF141218,
            "color.onBackground" to 0xFFE6E0E9,
            "color.surface" to 0xFF141218,
            "color.onSurface" to 0xFFE6E0E9,
            "color.surfaceVariant" to 0xFF49454F,
            "color.onSurfaceVariant" to 0xFFCAC4D0,
            "color.outline" to 0xFF938F99,
            "color.outlineVariant" to 0xFF49454F,
            "color.success" to 0xFF7BD88F,
        )

    /** Swift declaration for one token. */
    public fun tokenDecl(
        name: String,
        value: MtValue,
    ): String? {
        val accessor = SwNames.tokenName(name)
        return when (value) {
            is MtValue.Color -> {
                "static let " + accessor + ": Color = " + SwValues.color(value.argb)
            }

            is MtValue.Number -> {
                "static let " + accessor + ": CGFloat = " + SwValues.number(value.value)
            }

            is MtValue.Text -> {
                "static let " + accessor + ": String = " + SwNames.stringLiteral(value.value)
            }

            is MtValue.Bool -> {
                "static let " + accessor + ": Bool = " + value.value
            }

            is MtValue.TokenRef -> {
                "static let " + accessor + ": Color = " +
                    "LutterTheme." + SwNames.tokenName(value.name)
            }

            else -> {
                null
            }
        }
    }

    /** Theme source file with light tokens and a dark palette struct. */
    public fun themeSource(document: MtDocument): String {
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        lines += "enum LutterTheme {"
        val declared = mutableSetOf<String>()
        for ((name, value) in document.theme.tokens.entries
            .sortedBy { it.key }) {
            if (name.startsWith("dark.")) continue
            tokenDecl(name, value)?.let { decl ->
                lines += "    " + decl
                declared += name
            }
        }
        for ((name, argb) in fallbackColors) {
            if (name !in declared) {
                lines += "    static let " + SwNames.tokenName(name) +
                    ": Color = " + SwValues.color(argb)
            }
        }
        lines += "    static let shapeSmall: CGFloat = 8"
        lines += "    static let shapeMedium: CGFloat = 12"
        lines += "    static let shapeLarge: CGFloat = 16"
        lines += "    static let shapeExtraLarge: CGFloat = 28"
        lines += "    static let spacingXs: CGFloat = 4"
        lines += "    static let spacingSm: CGFloat = 8"
        lines += "    static let spacingMd: CGFloat = 16"
        lines += "    static let spacingLg: CGFloat = 24"
        lines += "    static let spacingXl: CGFloat = 32"
        lines += "}"
        lines += ""
        lines += "enum LutterThemeDark {"
        val darkDeclared = mutableSetOf<String>()
        for ((name, value) in document.theme.tokens.entries
            .sortedBy { it.key }) {
            if (!name.startsWith("dark.")) continue
            val base = name.removePrefix("dark.")
            tokenDecl(base, value)?.let { decl ->
                lines += "    " + decl
                darkDeclared += base
            }
        }
        for ((name, argb) in darkFallbackColors) {
            if (name !in darkDeclared) {
                lines += "    static let " + SwNames.tokenName(name) +
                    ": Color = " + SwValues.color(argb)
            }
        }
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Tokens referenced by a document but not defined in its theme. */
    public fun missingTokens(document: MtDocument): List<String> {
        val referenced = mutableSetOf<String>()

        fun collect(root: dev.rotalex.lutter.model.multitarget.MtNode) {
            swWalk(root) { node, _ ->
                for (prop in node.props) {
                    val ref = prop.value as? MtValue.TokenRef
                    if (ref != null) referenced += ref.name
                }
            }
        }
        for (screen in document.screens) collect(screen.root)
        for (component in document.components) collect(component.root)
        val defined = document.theme.tokens.keys + fallbackColors.keys
        return (referenced - defined).sorted()
    }

    /** True when a theme declares any dark token. */
    public fun hasDarkTokens(theme: MtTheme): Boolean = theme.tokens.keys.any { it.startsWith("dark.") }
}
