package dev.rotalex.lutter.editor

import dev.rotalex.lutter.model.doc.ColorRole
import dev.rotalex.lutter.model.doc.ColorSpec
import dev.rotalex.lutter.model.doc.PluralCategory
import dev.rotalex.lutter.model.doc.Qualifier
import dev.rotalex.lutter.model.doc.ResourceDecl
import dev.rotalex.lutter.model.doc.ResourceKind
import dev.rotalex.lutter.model.doc.ResourceSource
import dev.rotalex.lutter.model.doc.ThemeDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.index.ReferenceIndex
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Pure editing rules for the theme (idea 4) and resource (idea 5) panes.
 *
 * Everything here is a function over the document: the panes own drafts and
 * the session owns the one undo step, so validation, seed derivation and
 * contrast can be pinned by tests without a composition.
 */
public object ThemeResourceEditing {
    /** The Material 3 colour roles runtime and codegen resolve, in scheme order. */
    public val COLOR_ROLES: List<String> =
        listOf(
            "primary",
            "onPrimary",
            "primaryContainer",
            "onPrimaryContainer",
            "inversePrimary",
            "secondary",
            "onSecondary",
            "secondaryContainer",
            "onSecondaryContainer",
            "tertiary",
            "onTertiary",
            "tertiaryContainer",
            "onTertiaryContainer",
            "background",
            "onBackground",
            "surface",
            "onSurface",
            "surfaceVariant",
            "onSurfaceVariant",
            "surfaceTint",
            "inverseSurface",
            "inverseOnSurface",
            "error",
            "onError",
            "errorContainer",
            "onErrorContainer",
            "outline",
            "outlineVariant",
            "scrim",
            "surfaceBright",
            "surfaceContainer",
            "surfaceContainerHigh",
            "surfaceContainerHighest",
            "surfaceContainerLow",
            "surfaceContainerLowest",
            "surfaceDim",
        )

    /** Standard on-colour pairs checked for WCAG contrast, foreground first. */
    public val CONTRAST_PAIRS: List<Pair<String, String>> =
        listOf(
            "onPrimary" to "primary",
            "onPrimaryContainer" to "primaryContainer",
            "onSecondary" to "secondary",
            "onSecondaryContainer" to "secondaryContainer",
            "onTertiary" to "tertiary",
            "onTertiaryContainer" to "tertiaryContainer",
            "onBackground" to "background",
            "onSurface" to "surface",
            "onSurfaceVariant" to "surfaceVariant",
            "onError" to "error",
            "onErrorContainer" to "errorContainer",
            "inverseOnSurface" to "inverseSurface",
        )

    /** Parses `#RGB`, `#RRGGBB` or `#AARRGGBB`; null when the text is not a colour. */
    public fun parseHex(text: String): ColorArgb? {
        val digits = text.trim().removePrefix("#")
        if (digits.any { it !in '0'..'9' && it.lowercaseChar() !in 'a'..'f' }) return null
        val expanded =
            when (digits.length) {
                3 -> digits.map { "$it$it" }.joinToString("")
                6 -> digits
                8 -> digits
                else -> return null
            }
        val value = expanded.toLongOrNull(16) ?: return null
        val argb = if (expanded.length == 6) value or 0xFF000000L else value
        return ColorArgb(argb.toInt())
    }

    /** WCAG 2.x contrast ratio between two opaque colours, 1.0 to 21.0. */
    public fun contrastRatio(
        foreground: ColorArgb,
        background: ColorArgb,
    ): Double {
        fun luminance(color: ColorArgb): Double {
            fun channel(value: Int): Double {
                val srgb = value / 255.0
                return if (srgb <= 0.03928) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
            }
            return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
        }
        val first = luminance(foreground)
        val second = luminance(background)
        return (max(first, second) + 0.05) / (min(first, second) + 0.05)
    }

    /**
     * Deterministic tonal derivation from one seed colour.
     *
     * This is own HSL tonal math, deliberately not Material Color Utilities:
     * there is no HCT, no dynamic-colour scheme variants and no claim of
     * matching MCU output. The same seed always yields the same roles.
     */
    public fun seedRoles(seed: ColorArgb): Map<ColorRole, ColorSpec> {
        val hsl = Hsl.of(seed)

        fun tone(
            hue: Double,
            saturation: Double,
            lightness: Double,
        ): ColorArgb = Hsl(hue, saturation.coerceIn(0.0, 1.0), lightness.coerceIn(0.0, 1.0)).toArgb()

        fun pair(
            light: ColorArgb,
            dark: ColorArgb,
        ): ColorSpec = ColorSpec(light, dark)
        val primaryHue = hsl.hue
        val secondaryHue = hsl.hue
        val tertiaryHue = (hsl.hue + 60.0) % 360.0
        val neutralSaturation = min(hsl.saturation, 0.12)
        val roles = linkedMapOf<String, ColorSpec>()
        roles["primary"] = pair(tone(primaryHue, hsl.saturation, 0.40), tone(primaryHue, hsl.saturation, 0.80))
        roles["onPrimary"] = pair(tone(primaryHue, 0.0, 1.0), tone(primaryHue, hsl.saturation, 0.20))
        roles["primaryContainer"] = pair(tone(primaryHue, hsl.saturation, 0.90), tone(primaryHue, hsl.saturation, 0.30))
        roles["onPrimaryContainer"] =
            pair(tone(primaryHue, hsl.saturation, 0.10), tone(primaryHue, hsl.saturation, 0.90))
        roles["inversePrimary"] = pair(tone(primaryHue, hsl.saturation, 0.80), tone(primaryHue, hsl.saturation, 0.40))
        roles["secondary"] =
            pair(tone(secondaryHue, hsl.saturation * 0.5, 0.40), tone(secondaryHue, hsl.saturation * 0.5, 0.80))
        roles["onSecondary"] = pair(tone(secondaryHue, 0.0, 1.0), tone(secondaryHue, hsl.saturation * 0.5, 0.20))
        roles["secondaryContainer"] =
            pair(tone(secondaryHue, hsl.saturation * 0.5, 0.90), tone(secondaryHue, hsl.saturation * 0.5, 0.30))
        roles["onSecondaryContainer"] =
            pair(tone(secondaryHue, hsl.saturation * 0.5, 0.10), tone(secondaryHue, hsl.saturation * 0.5, 0.90))
        roles["tertiary"] =
            pair(tone(tertiaryHue, hsl.saturation * 0.7, 0.40), tone(tertiaryHue, hsl.saturation * 0.7, 0.80))
        roles["onTertiary"] = pair(tone(tertiaryHue, 0.0, 1.0), tone(tertiaryHue, hsl.saturation * 0.7, 0.20))
        roles["tertiaryContainer"] =
            pair(tone(tertiaryHue, hsl.saturation * 0.7, 0.90), tone(tertiaryHue, hsl.saturation * 0.7, 0.30))
        roles["onTertiaryContainer"] =
            pair(tone(tertiaryHue, hsl.saturation * 0.7, 0.10), tone(tertiaryHue, hsl.saturation * 0.7, 0.90))
        roles["background"] = pair(tone(primaryHue, neutralSaturation, 0.98), tone(primaryHue, neutralSaturation, 0.06))
        roles["onBackground"] =
            pair(tone(primaryHue, neutralSaturation, 0.10), tone(primaryHue, neutralSaturation, 0.90))
        roles["surface"] = pair(tone(primaryHue, neutralSaturation, 0.98), tone(primaryHue, neutralSaturation, 0.06))
        roles["onSurface"] = pair(tone(primaryHue, neutralSaturation, 0.10), tone(primaryHue, neutralSaturation, 0.90))
        roles["surfaceVariant"] =
            pair(tone(primaryHue, neutralSaturation * 1.5, 0.90), tone(primaryHue, neutralSaturation * 1.5, 0.30))
        roles["onSurfaceVariant"] =
            pair(tone(primaryHue, neutralSaturation * 1.5, 0.30), tone(primaryHue, neutralSaturation * 1.5, 0.80))
        roles["surfaceTint"] = roles.getValue("primary")
        roles["inverseSurface"] =
            pair(tone(primaryHue, neutralSaturation, 0.20), tone(primaryHue, neutralSaturation, 0.90))
        roles["inverseOnSurface"] =
            pair(tone(primaryHue, neutralSaturation, 0.95), tone(primaryHue, neutralSaturation, 0.20))
        roles["error"] = pair(ColorArgb(0xFFBA1A1A.toInt()), ColorArgb(0xFFFFB4AB.toInt()))
        roles["onError"] = pair(ColorArgb(0xFFFFFFFF.toInt()), ColorArgb(0xFF690005.toInt()))
        roles["errorContainer"] = pair(ColorArgb(0xFFFFDAD6.toInt()), ColorArgb(0xFF93000A.toInt()))
        roles["onErrorContainer"] = pair(ColorArgb(0xFF410002.toInt()), ColorArgb(0xFFFFDAD6.toInt()))
        roles["outline"] =
            pair(tone(primaryHue, neutralSaturation * 2, 0.50), tone(primaryHue, neutralSaturation * 2, 0.60))
        roles["outlineVariant"] =
            pair(tone(primaryHue, neutralSaturation * 1.5, 0.80), tone(primaryHue, neutralSaturation * 1.5, 0.30))
        roles["scrim"] = pair(ColorArgb(0xFF000000.toInt()), ColorArgb(0xFF000000.toInt()))
        roles["surfaceBright"] =
            pair(tone(primaryHue, neutralSaturation, 0.98), tone(primaryHue, neutralSaturation, 0.24))
        roles["surfaceContainer"] =
            pair(tone(primaryHue, neutralSaturation, 0.94), tone(primaryHue, neutralSaturation, 0.12))
        roles["surfaceContainerHigh"] =
            pair(tone(primaryHue, neutralSaturation, 0.92), tone(primaryHue, neutralSaturation, 0.17))
        roles["surfaceContainerHighest"] =
            pair(tone(primaryHue, neutralSaturation, 0.90), tone(primaryHue, neutralSaturation, 0.22))
        roles["surfaceContainerLow"] =
            pair(tone(primaryHue, neutralSaturation, 0.96), tone(primaryHue, neutralSaturation, 0.10))
        roles["surfaceContainerLowest"] = pair(tone(primaryHue, 0.0, 1.0), tone(primaryHue, neutralSaturation, 0.04))
        roles["surfaceDim"] = pair(tone(primaryHue, neutralSaturation, 0.87), tone(primaryHue, neutralSaturation, 0.06))
        return roles.entries.associate { ColorRole(it.key) to it.value }
    }

    /** How many roles in [theme] differ from the seed-derived set. */
    public fun seedDifferenceCount(
        theme: ThemeDecl,
        seed: ColorArgb,
    ): Int {
        val derived = seedRoles(seed)
        return derived.count { (role, spec) -> theme.colors[role] != spec }
    }

    /** Nodes referencing a custom/dimension token by name, through `Value.Token`. */
    public fun tokenReferrers(
        document: UiDocument,
        tokenName: String,
    ): Set<NodeId> {
        val found = mutableSetOf<NodeId>()
        for (id in document.nodes.ids()) {
            val node = document.nodes[id] ?: continue
            val values =
                node.props.values.flatMap { propertyValues(it) } +
                    node.modifiers.flatMap { entry -> entry.args.values.flatMap { propertyValues(it) } }
            if (values.any { it is Value.Token && it.name == tokenName }) found += id
        }
        return found
    }

    private fun propertyValues(value: dev.rotalex.lutter.model.expr.PropertyValue): List<Value> =
        when (value) {
            is dev.rotalex.lutter.model.expr.PropertyValue.Const -> listOf(value.value)
            else -> emptyList()
        }

    /** Nodes referencing [resource], through the existing reference index. */
    public fun resourceReferrers(
        document: UiDocument,
        resource: ResourceDecl,
    ): Set<NodeId> = ReferenceIndex(document).resourceReferrers(resource.id)

    /** Inline error for a bundled path, or null when it is relative and contained. */
    public fun bundledPathError(path: String): String? =
        when {
            path.isBlank() -> "Path must not be blank"
            path.startsWith("/") || path.startsWith("\\") -> "Path must be relative to the project"
            Regex("^[A-Za-z]:").containsMatchIn(path) -> "Path must be relative to the project"
            path.split('/', '\\').any { it == ".." } -> "Path must stay inside the project (no ..)"
            else -> null
        }

    /** Inline error for a remote URL, or null when it is absolute http/https. */
    public fun remoteUrlError(url: String): String? =
        when {
            url.isBlank() -> "URL must not be blank"
            !url.startsWith("https://") && !url.startsWith("http://") -> "URL must be absolute http or https"
            url.substringAfter("://").substringBefore('/').isBlank() -> "URL must name a host"
            url.any { it.isWhitespace() } -> "URL must not contain spaces"
            else -> null
        }

    /** Inline error for a BCP-47 shaped locale tag, or null when the shape holds. */
    public fun localeError(tag: String): String? {
        val shape = Regex("^[A-Za-z]{2,3}(-[A-Za-z0-9]{2,8})*$")
        return if (shape.matches(tag.trim())) null else "Locale must look like en, es-AR or zh-Hans"
    }

    /**
     * First validation error in [resource], or null when it may commit.
     *
     * Covers duplicate qualifier sets, duplicate locales, a plural variant
     * without `other`, and source shape per kind.
     */
    public fun resourceError(resource: ResourceDecl): String? {
        if (resource.name.isBlank()) return "Name must not be blank"
        val qualifierSets = resource.variants.map { it.qualifiers }
        if (qualifierSets.size != qualifierSets.toSet().size) {
            return "Two variants have identical qualifiers"
        }
        val locales =
            resource.variants.flatMap { variant ->
                variant.qualifiers.filterIsInstance<Qualifier.Locale>().map { it.tag.lowercase() }
            }
        if (locales.size != locales.toSet().size) return "Duplicate locale variant"
        for (variant in resource.variants) {
            for (qualifier in variant.qualifiers) {
                when (qualifier) {
                    is Qualifier.Locale -> localeError(qualifier.tag)?.let { return it }
                    is Qualifier.Density -> if (qualifier.dpi <= 0) return "Density must be a positive dpi"
                    is Qualifier.Theme -> if (qualifier.variant.isBlank()) return "Theme variant must not be blank"
                }
            }
            when (val source = variant.source) {
                is ResourceSource.Bundled -> bundledPathError(source.path)?.let { return it }
                is ResourceSource.Remote -> remoteUrlError(source.url)?.let { return it }
                is ResourceSource.Text -> Unit
                is ResourceSource.Embedded -> Unit
            }
            if (resource.kind == ResourceKind.Plural &&
                variant.plurals[PluralCategory.Other].isNullOrBlank()
            ) {
                return "Plural variant needs an 'other' form"
            }
        }
        return null
    }

    /** Whether [kind] renders end to end today, for honest pane labelling. */
    public fun kindIsEndToEnd(kind: ResourceKind): Boolean =
        kind == ResourceKind.String || kind == ResourceKind.Plural || kind == ResourceKind.Icon
}

private data class Hsl(
    val hue: Double,
    val saturation: Double,
    val lightness: Double,
) {
    fun toArgb(): ColorArgb {
        val chroma = (1.0 - kotlin.math.abs(2.0 * lightness - 1.0)) * saturation
        val x = chroma * (1.0 - kotlin.math.abs((hue / 60.0) % 2.0 - 1.0))
        val m = lightness - chroma / 2.0
        val (r, g, b) =
            when {
                hue < 60.0 -> Triple(chroma, x, 0.0)
                hue < 120.0 -> Triple(x, chroma, 0.0)
                hue < 180.0 -> Triple(0.0, chroma, x)
                hue < 240.0 -> Triple(0.0, x, chroma)
                hue < 300.0 -> Triple(x, 0.0, chroma)
                else -> Triple(chroma, 0.0, x)
            }

        fun channel(value: Double): Int = ((value + m) * 255.0).toInt().coerceIn(0, 255)
        return ColorArgb(
            (0xFF shl 24) or (channel(r) shl 16) or (channel(g) shl 8) or channel(b),
        )
    }

    companion object {
        fun of(color: ColorArgb): Hsl {
            val r = color.red / 255.0
            val g = color.green / 255.0
            val b = color.blue / 255.0
            val maxChannel = maxOf(r, g, b)
            val minChannel = minOf(r, g, b)
            val lightness = (maxChannel + minChannel) / 2.0
            if (maxChannel == minChannel) return Hsl(0.0, 0.0, lightness)
            val delta = maxChannel - minChannel
            val saturation =
                if (lightness >
                    0.5
                ) {
                    delta / (2.0 - maxChannel - minChannel)
                } else {
                    delta / (maxChannel + minChannel)
                }
            val hue =
                when (maxChannel) {
                    r -> 60.0 * (((g - b) / delta) % 6.0)
                    g -> 60.0 * ((b - r) / delta + 2.0)
                    else -> 60.0 * ((r - g) / delta + 4.0)
                }
            return Hsl(if (hue < 0.0) hue + 360.0 else hue, saturation, lightness)
        }
    }
}
