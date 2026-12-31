package dev.rotalex.lutter.model.multitarget

/**
 * Outcome of resolving a token reference chain.
 */
public sealed interface MtTokenResolution {
    /**
     * Chain ended in a concrete value.
     */
    public data class Resolved(
        val value: MtValue,
        val chain: List<String>,
    ) : MtTokenResolution

    /**
     * Chain referenced a token that does not exist.
     */
    public data class Missing(
        val name: String,
        val chain: List<String>,
    ) : MtTokenResolution

    /**
     * Chain loops back on itself.
     */
    public data class Cycle(
        val chain: List<String>,
    ) : MtTokenResolution
}

/**
 * Theme token resolution, merging and derivation.
 */
public object MtTokens {
    /**
     * Standard token names every complete theme should define.
     */
    public val standardTokens: List<String> =
        listOf(
            "color.primary",
            "color.onPrimary",
            "color.secondary",
            "color.onSecondary",
            "color.background",
            "color.onBackground",
            "color.surface",
            "color.onSurface",
            "color.error",
            "color.onError",
            "color.outline",
            "spacing.xs",
            "spacing.sm",
            "spacing.md",
            "spacing.lg",
            "spacing.xl",
            "radius.sm",
            "radius.md",
            "radius.lg",
            "font.size.body",
            "font.size.title",
            "font.size.caption",
            "elevation.card",
            "elevation.dialog",
        )

    /**
     * Resolves a token name following reference chains.
     */
    public fun resolve(
        theme: MtTheme,
        name: String,
    ): MtTokenResolution {
        val chain = mutableListOf<String>()
        var current = name
        while (true) {
            if (current in chain) return MtTokenResolution.Cycle(chain + current)
            chain.add(current)
            val value =
                theme.tokens[current]
                    ?: return MtTokenResolution.Missing(current, chain.toList())
            if (value is MtValue.TokenRef) {
                current = value.name
            } else {
                return MtTokenResolution.Resolved(value, chain.toList())
            }
        }
    }

    /**
     * Resolved value or null when missing or cyclic.
     */
    public fun resolveOrNull(
        theme: MtTheme,
        name: String,
    ): MtValue? = (resolve(theme, name) as? MtTokenResolution.Resolved)?.value

    /**
     * Resolves every token reference inside a value.
     */
    public fun resolveValue(
        theme: MtTheme,
        value: MtValue,
    ): MtValue =
        when (value) {
            is MtValue.TokenRef -> resolveOrNull(theme, value.name) ?: value
            is MtValue.ListValue -> MtValue.ListValue(value.items.map { resolveValue(theme, it) })
            is MtValue.MapValue -> MtValue.MapValue(value.entries.mapValues { resolveValue(theme, it.value) })
            else -> value
        }

    /**
     * Returns a node tree with token references replaced by concrete values.
     */
    public fun resolveNode(
        theme: MtTheme,
        root: MtNode,
    ): MtNode =
        MtTree.mapTopDown(root) { node ->
            node.copy(
                props =
                    node.props.map { prop ->
                        MtProp(prop.name, resolveValue(theme, prop.value))
                    },
            )
        }

    /**
     * Token names whose resolution fails, with the reason.
     */
    public fun brokenTokens(theme: MtTheme): Map<String, String> {
        val broken = LinkedHashMap<String, String>()
        for (name in theme.tokens.keys) {
            when (val resolution = resolve(theme, name)) {
                is MtTokenResolution.Missing -> {
                    broken[name] = "references missing token " + resolution.name
                }

                is MtTokenResolution.Cycle -> {
                    broken[name] = "cycle " + resolution.chain.joinToString(" -> ")
                }

                is MtTokenResolution.Resolved -> {
                    Unit
                }
            }
        }
        return broken
    }

    /**
     * Standard tokens absent from the theme.
     */
    public fun missingStandardTokens(theme: MtTheme): List<String> = standardTokens.filter { it !in theme.tokens }

    /**
     * Merges themes left to right; later tokens win.
     */
    public fun merge(
        name: String,
        themes: List<MtTheme>,
    ): MtTheme {
        val tokens = LinkedHashMap<String, MtValue>()
        for (theme in themes) tokens.putAll(theme.tokens)
        return MtTheme(name, tokens, themes.lastOrNull()?.dark ?: false)
    }

    /**
     * Theme with only tokens whose name starts with the prefix.
     */
    public fun filterByPrefix(
        theme: MtTheme,
        prefix: String,
    ): MtTheme = theme.copy(tokens = theme.tokens.filterKeys { it.startsWith(prefix) })

    /**
     * Renames tokens through a mapping, rewriting references too.
     */
    public fun renameTokens(
        theme: MtTheme,
        mapping: Map<String, String>,
    ): MtTheme {
        val renamed = LinkedHashMap<String, MtValue>()
        for ((name, value) in theme.tokens) {
            val newName = mapping[name] ?: name
            val newValue =
                if (value is MtValue.TokenRef) {
                    MtValue.TokenRef(mapping[value.name] ?: value.name)
                } else {
                    value
                }
            renamed[newName] = newValue
        }
        return theme.copy(tokens = renamed)
    }

    /**
     * Derives a dark variant by inverting color lightness.
     */
    public fun deriveDark(theme: MtTheme): MtTheme {
        val tokens =
            theme.tokens.mapValues { (_, value) ->
                val resolved =
                    if (value is MtValue.TokenRef) {
                        resolveOrNull(theme, value.name) ?: value
                    } else {
                        value
                    }
                if (resolved is MtValue.Color) {
                    val (hue, saturation, lightness) = MtColors.toHsl(resolved.argb)
                    MtValue.Color(
                        MtColors.fromHsl(hue, saturation, 1.0 - lightness, MtColors.alpha(resolved.argb)),
                    )
                } else {
                    value
                }
            }
        return theme.copy(name = theme.name + "-dark", tokens = tokens, dark = true)
    }

    /**
     * Default light theme with the standard token set.
     */
    public fun defaultLight(): MtTheme =
        MtTheme(
            name = "default",
            tokens =
                mapOf(
                    "color.primary" to MtValue.Color(0xFF2E7D32L),
                    "color.onPrimary" to MtValue.Color(MtColors.WHITE),
                    "color.secondary" to MtValue.Color(0xFF00695CL),
                    "color.onSecondary" to MtValue.Color(MtColors.WHITE),
                    "color.background" to MtValue.Color(0xFFFAFAFAL),
                    "color.onBackground" to MtValue.Color(0xFF1A1C1AL),
                    "color.surface" to MtValue.Color(MtColors.WHITE),
                    "color.onSurface" to MtValue.Color(0xFF1A1C1AL),
                    "color.error" to MtValue.Color(0xFFB3261EL),
                    "color.onError" to MtValue.Color(MtColors.WHITE),
                    "color.outline" to MtValue.Color(0xFF73796FL),
                    "spacing.xs" to MtValue.Number(4.0),
                    "spacing.sm" to MtValue.Number(8.0),
                    "spacing.md" to MtValue.Number(16.0),
                    "spacing.lg" to MtValue.Number(24.0),
                    "spacing.xl" to MtValue.Number(32.0),
                    "radius.sm" to MtValue.Number(4.0),
                    "radius.md" to MtValue.Number(8.0),
                    "radius.lg" to MtValue.Number(16.0),
                    "font.size.body" to MtValue.Number(16.0),
                    "font.size.title" to MtValue.Number(22.0),
                    "font.size.caption" to MtValue.Number(12.0),
                    "elevation.card" to MtValue.Number(2.0),
                    "elevation.dialog" to MtValue.Number(8.0),
                ),
            dark = false,
        )

    /**
     * Default dark theme derived from the light one with tuned surfaces.
     */
    public fun defaultDark(): MtTheme {
        val derived = deriveDark(defaultLight())
        return derived.copy(
            name = "default-dark",
            tokens =
                derived.tokens +
                    mapOf(
                        "color.background" to MtValue.Color(0xFF121412L),
                        "color.surface" to MtValue.Color(0xFF1E201EL),
                        "color.onBackground" to MtValue.Color(0xFFE2E3DFL),
                        "color.onSurface" to MtValue.Color(0xFFE2E3DFL),
                    ),
        )
    }

    /**
     * Contrast ratio between two color tokens, or null when unresolvable.
     */
    public fun tokenContrast(
        theme: MtTheme,
        foreground: String,
        background: String,
    ): Double? {
        val fg = resolveOrNull(theme, foreground)?.asColorOrNull() ?: return null
        val bg = resolveOrNull(theme, background)?.asColorOrNull() ?: return null
        return MtColors.contrastRatio(fg, bg)
    }

    /**
     * Foreground and background token pairs that fail a contrast threshold.
     */
    public fun lowContrastPairs(
        theme: MtTheme,
        threshold: Double = 4.5,
    ): List<Triple<String, String, Double>> {
        val pairs =
            listOf(
                "color.onPrimary" to "color.primary",
                "color.onSecondary" to "color.secondary",
                "color.onBackground" to "color.background",
                "color.onSurface" to "color.surface",
                "color.onError" to "color.error",
            )
        return pairs.mapNotNull { (fg, bg) ->
            val ratio = tokenContrast(theme, fg, bg) ?: return@mapNotNull null
            if (ratio < threshold) Triple(fg, bg, ratio) else null
        }
    }
}
