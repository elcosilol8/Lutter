package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/** Custom property generation from theme tokens, including dark variants. */
public object HcCssTokens {
    /** Built-in fallback tokens so generated CSS works without a theme. */
    public val fallbackTokens: Map<String, String> =
        linkedMapOf(
            "color.primary" to "#6750a4",
            "color.onPrimary" to "#ffffff",
            "color.primaryContainer" to "#eaddff",
            "color.onPrimaryContainer" to "#21005d",
            "color.secondary" to "#625b71",
            "color.onSecondary" to "#ffffff",
            "color.secondaryContainer" to "#e8def8",
            "color.onSecondaryContainer" to "#1d192b",
            "color.tertiary" to "#7d5260",
            "color.error" to "#b3261e",
            "color.onError" to "#ffffff",
            "color.background" to "#fef7ff",
            "color.onBackground" to "#1d1b20",
            "color.surface" to "#fef7ff",
            "color.onSurface" to "#1d1b20",
            "color.surfaceVariant" to "#e7e0ec",
            "color.onSurfaceVariant" to "#49454f",
            "color.outline" to "#79747e",
            "color.outlineVariant" to "#cac4d0",
            "color.success" to "#146c2e",
            "shape.small" to "8px",
            "shape.medium" to "12px",
            "shape.large" to "16px",
            "shape.extraLarge" to "28px",
            "spacing.xs" to "4px",
            "spacing.sm" to "8px",
            "spacing.md" to "16px",
            "spacing.lg" to "24px",
            "spacing.xl" to "32px",
            "type.bodySize" to "16px",
            "type.titleSize" to "22px",
            "elevation.level1" to "0 1px 3px rgb(0 0 0 / 0.18)",
            "elevation.level2" to "0 4px 12px rgb(0 0 0 / 0.2)",
        )

    /** Dark scheme overrides for the fallback color tokens. */
    public val darkFallbackTokens: Map<String, String> =
        linkedMapOf(
            "color.primary" to "#d0bcff",
            "color.onPrimary" to "#381e72",
            "color.primaryContainer" to "#4f378b",
            "color.onPrimaryContainer" to "#eaddff",
            "color.secondary" to "#ccc2dc",
            "color.onSecondary" to "#332d41",
            "color.secondaryContainer" to "#4a4458",
            "color.onSecondaryContainer" to "#e8def8",
            "color.tertiary" to "#efb8c8",
            "color.error" to "#f2b8b5",
            "color.onError" to "#601410",
            "color.background" to "#141218",
            "color.onBackground" to "#e6e0e9",
            "color.surface" to "#141218",
            "color.onSurface" to "#e6e0e9",
            "color.surfaceVariant" to "#49454f",
            "color.onSurfaceVariant" to "#cac4d0",
            "color.outline" to "#938f99",
            "color.outlineVariant" to "#49454f",
            "color.success" to "#7bd88f",
        )

    /** CSS value for one token, resolving token references as var() chains. */
    public fun tokenValue(value: MtValue): String? =
        when (value) {
            is MtValue.Color -> HcValues.color(value.argb)
            is MtValue.Number -> HcValues.px(value.value)
            is MtValue.Text -> value.value.takeIf { it.isNotBlank() }
            is MtValue.TokenRef -> HcNames.tokenRef(value.name)
            is MtValue.Bool -> if (value.value) "1" else "0"
            is MtValue.ListValue -> value.items.mapNotNull { tokenValue(it) }.joinToString(" ")
            else -> null
        }

    /** Declarations for a theme merged over the fallback tokens. */
    public fun themeDecls(theme: MtTheme): List<HcDecl> {
        val merged = linkedMapOf<String, String>()
        merged.putAll(fallbackTokens)
        for ((name, value) in theme.tokens) {
            tokenValue(value)?.let { merged[name] = it }
        }
        return merged.entries.sortedBy { it.key }.map { (name, value) ->
            HcDecl(HcNames.tokenVar(name), value)
        }
    }

    /** Dark declarations: explicit dark tokens or the dark fallback set. */
    public fun darkDecls(document: MtDocument): List<HcDecl> {
        val explicit = document.theme.tokens.filterKeys { it.startsWith("dark.") }
        val merged = linkedMapOf<String, String>()
        merged.putAll(darkFallbackTokens)
        for ((name, value) in explicit) {
            tokenValue(value)?.let { merged[name.removePrefix("dark.")] = it }
        }
        return merged.entries.sortedBy { it.key }.map { (name, value) ->
            HcDecl(HcNames.tokenVar(name), value)
        }
    }

    /** Full theme stylesheet with root, dark media and data-theme scopes. */
    public fun themeCss(
        document: MtDocument,
        options: HcOptions,
    ): String {
        val out = StringBuilder()
        out.append(":root {\n")
        out.append("  color-scheme: light;\n")
        for (decl in themeDecls(document.theme)) {
            out.append("  ").append(decl.render()).append('\n')
        }
        out.append("}\n")
        if (options.includeDarkMode) {
            out.append("@media (prefers-color-scheme: dark) {\n")
            out.append("  :root {\n")
            out.append("    color-scheme: dark;\n")
            for (decl in darkDecls(document)) {
                out.append("    ").append(decl.render()).append('\n')
            }
            out.append("  }\n")
            out.append("}\n")
            out.append(":root[data-theme=\"dark\"] {\n")
            out.append("  color-scheme: dark;\n")
            for (decl in darkDecls(document)) {
                out.append("  ").append(decl.render()).append('\n')
            }
            out.append("}\n")
            out.append(":root[data-theme=\"light\"] {\n")
            out.append("  color-scheme: light;\n")
            out.append("}\n")
        }
        return out.toString()
    }

    /** Token names referenced by a value tree. */
    public fun referencedTokens(value: MtValue): Set<String> =
        when (value) {
            is MtValue.TokenRef -> {
                setOf(value.name)
            }

            is MtValue.ListValue -> {
                value.items.flatMap { referencedTokens(it) }.toSet()
            }

            is MtValue.MapValue -> {
                value.entries.values
                    .flatMap { referencedTokens(it) }
                    .toSet()
            }

            else -> {
                emptySet()
            }
        }

    /** Tokens referenced by a document but not defined in its theme. */
    public fun missingTokens(document: MtDocument): List<String> {
        val referenced = mutableSetOf<String>()
        for (screen in document.screens) {
            hcWalk(screen.root) { node, _ ->
                for (prop in node.props) referenced += referencedTokens(prop.value)
            }
        }
        for (component in document.components) {
            hcWalk(component.root) { node, _ ->
                for (prop in node.props) referenced += referencedTokens(prop.value)
            }
        }
        val defined = document.theme.tokens.keys + fallbackTokens.keys
        return (referenced - defined).sorted()
    }

    /** Detects token reference cycles in a theme. */
    public fun tokenCycles(theme: MtTheme): List<List<String>> {
        val cycles = mutableListOf<List<String>>()
        val visiting = mutableSetOf<String>()
        val done = mutableSetOf<String>()

        fun visit(
            name: String,
            path: List<String>,
        ) {
            if (name in done) return
            if (name in visiting) {
                cycles += path.dropWhile { it != name } + name
                return
            }
            visiting += name
            val value = theme.tokens[name]
            if (value != null) {
                for (ref in referencedTokens(value)) visit(ref, path + name)
            }
            visiting -= name
            done += name
        }
        for (name in theme.tokens.keys) visit(name, emptyList())
        return cycles
    }
}
