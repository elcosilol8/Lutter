package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/** Classification of a theme token by the CSS value it should produce. */
public enum class HtmlTokenKind { COLOR, LENGTH, FONT_FAMILY, FONT_WEIGHT, RADIUS, SHADOW, NUMBER, TEXT }

/**
 * Theme token handling for the HTML backend: tokens become CSS custom
 * properties on the root element, dark variants are emitted under a
 * data-theme selector and an optional prefers-color-scheme media query, and
 * a complete fallback palette guarantees every var reference used by the
 * generated stylesheet resolves even when the document theme is sparse.
 */
public object HtmlTheme {
    /** Fallback light palette; document tokens override these by name. */
    public val fallbackLight: Map<String, String> =
        linkedMapOf(
            "color-primary" to "#6750a4",
            "color-on-primary" to "#ffffff",
            "color-primary-container" to "#eaddff",
            "color-on-primary-container" to "#21005d",
            "color-secondary" to "#625b71",
            "color-on-secondary" to "#ffffff",
            "color-secondary-container" to "#e8def8",
            "color-on-secondary-container" to "#1d192b",
            "color-tertiary" to "#7d5260",
            "color-on-tertiary" to "#ffffff",
            "color-error" to "#b3261e",
            "color-on-error" to "#ffffff",
            "color-error-container" to "#f9dedc",
            "color-on-error-container" to "#410e0b",
            "color-background" to "#fef7ff",
            "color-on-background" to "#1d1b20",
            "color-surface" to "#fef7ff",
            "color-on-surface" to "#1d1b20",
            "color-surface-variant" to "#e7e0ec",
            "color-on-surface-variant" to "#49454f",
            "color-outline" to "#79747e",
            "color-outline-variant" to "#cac4d0",
            "color-inverse-surface" to "#322f35",
            "color-inverse-on-surface" to "#f5eff7",
            "color-scrim" to "rgba(0, 0, 0, 0.32)",
            "color-shadow" to "rgba(0, 0, 0, 0.20)",
            "color-success" to "#1b7a43",
            "color-warning" to "#9a6700",
            "color-info" to "#0b57d0",
            "radius-small" to "8px",
            "radius-medium" to "12px",
            "radius-large" to "16px",
            "radius-extra-large" to "28px",
            "radius-full" to "999px",
            "spacing-xs" to "4px",
            "spacing-sm" to "8px",
            "spacing-md" to "16px",
            "spacing-lg" to "24px",
            "spacing-xl" to "32px",
            "font-family" to "system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif",
            "font-family-mono" to "ui-monospace, 'SF Mono', Consolas, monospace",
            "font-size-caption" to "0.75rem",
            "font-size-body" to "1rem",
            "font-size-title" to "1.25rem",
            "font-size-headline" to "1.5rem",
            "font-size-display" to "2rem",
            "line-height-body" to "1.5",
            "top-bar-height" to "64px",
            "bottom-bar-height" to "80px",
            "fab-size" to "56px",
            "touch-target" to "48px",
            "content-max-width" to "1200px",
        )

    /** Fallback dark palette, applied by media query or data-theme. */
    public val fallbackDark: Map<String, String> =
        linkedMapOf(
            "color-primary" to "#d0bcff",
            "color-on-primary" to "#381e72",
            "color-primary-container" to "#4f378b",
            "color-on-primary-container" to "#eaddff",
            "color-secondary" to "#ccc2dc",
            "color-on-secondary" to "#332d41",
            "color-secondary-container" to "#4a4458",
            "color-on-secondary-container" to "#e8def8",
            "color-tertiary" to "#efb8c8",
            "color-on-tertiary" to "#633b48",
            "color-error" to "#f2b8b5",
            "color-on-error" to "#601410",
            "color-error-container" to "#8c1d18",
            "color-on-error-container" to "#f9dedc",
            "color-background" to "#141218",
            "color-on-background" to "#e6e0e9",
            "color-surface" to "#141218",
            "color-on-surface" to "#e6e0e9",
            "color-surface-variant" to "#49454f",
            "color-on-surface-variant" to "#cac4d0",
            "color-outline" to "#938f99",
            "color-outline-variant" to "#49454f",
            "color-inverse-surface" to "#e6e0e9",
            "color-inverse-on-surface" to "#322f35",
            "color-scrim" to "rgba(0, 0, 0, 0.48)",
            "color-shadow" to "rgba(0, 0, 0, 0.40)",
            "color-success" to "#6dd58c",
            "color-warning" to "#f9c74f",
            "color-info" to "#a8c7fa",
        )

    /** Classifies a token by name hints first, then by its value type. */
    public fun classify(
        name: String,
        value: MtValue,
    ): HtmlTokenKind {
        val lower = name.lowercase()
        return when {
            value is MtValue.Color -> {
                HtmlTokenKind.COLOR
            }

            lower.contains("color") ||
                lower.contains("background") ||
                lower.contains("surface") ||
                lower.contains("primary") ||
                lower.contains("secondary") ||
                lower.contains("tertiary") ||
                lower.contains("error") ||
                lower.contains("outline") -> {
                HtmlTokenKind.COLOR
            }

            lower.contains("radius") || lower.contains("corner") -> {
                HtmlTokenKind.RADIUS
            }

            lower.contains("font-family") || lower.contains("fontfamily") || lower.endsWith("family") -> {
                HtmlTokenKind.FONT_FAMILY
            }

            lower.contains("weight") -> {
                HtmlTokenKind.FONT_WEIGHT
            }

            lower.contains("shadow") || lower.contains("elevation") -> {
                HtmlTokenKind.SHADOW
            }

            lower.contains("spacing") ||
                lower.contains("size") ||
                lower.contains("height") ||
                lower.contains("width") ||
                lower.contains("padding") ||
                lower.contains("margin") ||
                lower.contains("gap") -> {
                HtmlTokenKind.LENGTH
            }

            value is MtValue.Number -> {
                HtmlTokenKind.NUMBER
            }

            else -> {
                HtmlTokenKind.TEXT
            }
        }
    }

    /** CSS value for one token, or null when the value cannot be expressed. */
    public fun tokenCssValue(
        name: String,
        value: MtValue,
    ): String? =
        when (classify(name, value)) {
            HtmlTokenKind.COLOR -> {
                HtmlValues.colorCss(value)
            }

            HtmlTokenKind.LENGTH, HtmlTokenKind.RADIUS -> {
                HtmlValues.lengthCss(value)
                    ?: (value as? MtValue.Number)?.let { HtmlValues.px(it.value) }
            }

            HtmlTokenKind.FONT_WEIGHT -> {
                when (value) {
                    is MtValue.Number -> HtmlValues.formatNumber(value.value)
                    is MtValue.Text -> value.value.filter { it.isDigit() }.ifEmpty { null }
                    else -> null
                }
            }

            HtmlTokenKind.SHADOW -> {
                when (value) {
                    is MtValue.Number -> HtmlValues.elevationShadow(value.value)
                    is MtValue.Text -> sanitiseShadow(value.value)
                    else -> null
                }
            }

            HtmlTokenKind.FONT_FAMILY -> {
                (value as? MtValue.Text)?.value?.let { sanitiseFontFamily(it) }
            }

            HtmlTokenKind.NUMBER -> {
                (value as? MtValue.Number)?.let { HtmlValues.formatNumber(it.value) }
            }

            HtmlTokenKind.TEXT -> {
                (value as? MtValue.Text)?.value?.let { HtmlEscaping.cssString(it) }
            }
        }

    /** Rejects shadow text containing constructs that could break out of the declaration. */
    public fun sanitiseShadow(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty() ||
            trimmed.contains('{') ||
            trimmed.contains('}') ||
            trimmed.contains(';') ||
            trimmed.contains('<')
        ) {
            return null
        }
        return trimmed
    }

    /** Keeps font family lists to names, quotes, commas and hyphens. */
    public fun sanitiseFontFamily(text: String): String? {
        val cleaned = text.filter { it.isLetterOrDigit() || it in " ,'-" }.trim()
        return cleaned.ifEmpty { null }
    }

    /** True when a token name marks it as the dark variant of another token. */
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

    /**
     * Splits document tokens into light and dark declaration maps keyed by
     * custom property name. When the whole theme is marked dark, its tokens
     * form the dark map and the light map keeps the fallback palette.
     */
    public fun declarations(theme: MtTheme): Pair<Map<String, String>, Map<String, String>> {
        val light = LinkedHashMap(fallbackLight.mapKeys { "--" + it.key })
        val dark = LinkedHashMap(fallbackDark.mapKeys { "--" + it.key })
        for ((name, value) in theme.tokens) {
            val css = tokenCssValue(name, value) ?: continue
            when {
                isDarkVariant(name) -> dark[HtmlValues.tokenProperty(darkBaseName(name))] = css
                theme.dark -> dark[HtmlValues.tokenProperty(name)] = css
                else -> light[HtmlValues.tokenProperty(name)] = css
            }
        }
        deriveOnColors(light)
        deriveOnColors(dark)
        return light to dark
    }

    /**
     * Derives readable on-colours for primary, secondary, error and surface
     * when the document supplies the base colour but not its pair.
     */
    public fun deriveOnColors(declarations: MutableMap<String, String>) {
        val pairs =
            listOf(
                "--color-primary" to "--color-on-primary",
                "--color-secondary" to "--color-on-secondary",
                "--color-tertiary" to "--color-on-tertiary",
                "--color-error" to "--color-on-error",
                "--color-surface" to "--color-on-surface",
                "--color-background" to "--color-on-background",
            )
        for ((base, on) in pairs) {
            val baseValue = declarations[base] ?: continue
            val parsed = HtmlValues.parseHexColor(baseValue) ?: continue
            val existing = declarations[on]
            val existingParsed = existing?.let { HtmlValues.parseHexColor(it) }
            if (existingParsed == null || HtmlValues.contrastRatio(parsed, existingParsed) < 3.0) {
                if (existing == null) {
                    declarations[on] = HtmlValues.argbToCss(HtmlValues.readableOn(parsed))
                }
            }
        }
    }

    /** Renders one declaration block body with two-space indentation. */
    public fun declarationBlock(
        declarations: Map<String, String>,
        indent: String = "  ",
    ): String = declarations.entries.joinToString("\n") { (name, value) -> "$indent$name: $value;" }

    /**
     * Complete theme.css content: light tokens on :root, dark tokens under
     * the data-theme attribute, and optionally under prefers-color-scheme so
     * pages follow the operating system until the user toggles the theme.
     */
    public fun themeCss(
        document: MtDocument,
        options: HtmlOptions,
    ): String {
        val (light, dark) = declarations(document.theme)
        val out = StringBuilder()
        out.append(":root {\n")
        out.append("  color-scheme: light;\n")
        out.append(declarationBlock(light)).append("\n}\n\n")
        out.append(":root[data-theme=\"dark\"] {\n")
        out.append("  color-scheme: dark;\n")
        out.append(declarationBlock(dark)).append("\n}\n")
        if (options.darkModeMediaQuery) {
            out.append("\n@media (prefers-color-scheme: dark) {\n")
            out.append("  :root:not([data-theme=\"light\"]) {\n")
            out.append("    color-scheme: dark;\n")
            out.append(declarationBlock(dark, "    ")).append("\n  }\n}\n")
        }
        if (document.theme.dark) {
            out.append("\n:root {\n  color-scheme: dark;\n")
            out.append(declarationBlock(dark)).append("\n}\n")
        }
        return out.toString()
    }

    /** Theme colour for the meta theme-color tag, from tokens or options. */
    public fun metaThemeColor(
        document: MtDocument,
        options: HtmlOptions,
    ): String {
        options.themeColor?.let { return it }
        val (light, _) = declarations(document.theme)
        return light["--color-primary"] ?: "#6750a4"
    }

    /** Names of tokens referenced by token values anywhere in the document. */
    public fun referencedTokens(document: MtDocument): Set<String> {
        val found = LinkedHashSet<String>()

        fun visitValue(value: MtValue) {
            when (value) {
                is MtValue.TokenRef -> found += value.name
                is MtValue.ListValue -> value.items.forEach(::visitValue)
                is MtValue.MapValue -> value.entries.values.forEach(::visitValue)
                else -> Unit
            }
        }

        fun visitNode(node: dev.rotalex.lutter.model.multitarget.MtNode) {
            node.props.forEach { visitValue(it.value) }
            node.children.forEach(::visitNode)
        }
        document.screens.forEach { visitNode(it.root) }
        document.components.forEach { visitNode(it.root) }
        return found
    }

    /** Referenced tokens that neither the theme nor the fallback palette defines. */
    public fun undefinedTokens(document: MtDocument): List<String> {
        val defined =
            document.theme.tokens.keys
                .map { HtmlValues.tokenProperty(it) }
                .toSet() +
                fallbackLight.keys.map { "--$it" } + fallbackDark.keys.map { "--$it" }
        return referencedTokens(document).filter { HtmlValues.tokenProperty(it) !in defined }
    }
}
