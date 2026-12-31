package dev.rotalex.lutter.runtime.multitarget.deepening
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.runtime.multitarget.MtColor
import kotlin.math.pow

/**
 * Token value kinds in the theming system.
 */
public enum class DpTokenKind {
    Color,
    Dimension,
    Number,
    Text,
    Duration,
    Curve,
    Shadow,
    Border,
    Opacity,
}

/**
 * A theme token: a typed value or an alias to another token.
 * Aliases resolve through scope inheritance, so overriding a base
 * token re-skins everything derived from it.
 */
public sealed interface DpToken {
    /**
     * Literal color.
     */
    public data class ColorValue(
        public val color: MtColor,
    ) : DpToken

    /**
     * Literal dimension in dp.
     */
    public data class DimensionValue(
        public val dp: Double,
    ) : DpToken

    /**
     * Literal number.
     */
    public data class NumberValue(
        public val value: Double,
    ) : DpToken

    /**
     * Literal text (font family, asset name).
     */
    public data class TextValue(
        public val value: String,
    ) : DpToken

    /**
     * Literal duration in milliseconds.
     */
    public data class DurationValue(
        public val millis: Long,
    ) : DpToken

    /**
     * Reference to another token by name.
     */
    public data class Alias(
        public val target: String,
    ) : DpToken

    /**
     * Derived color: base token transformed by lightness/alpha ops.
     */
    public data class DerivedColor(
        public val base: String,
        public val lighten: Double = 0.0,
        public val alpha: Double? = null,
        public val saturate: Double = 0.0,
    ) : DpToken

    /**
     * Scaled dimension derived from a base token.
     */
    public data class ScaledDimension(
        public val base: String,
        public val factor: Double,
        public val offset: Double = 0.0,
    ) : DpToken
}

/**
 * Environment variants that select token overrides.
 */
public data class DpThemeVariant(
    public val dark: Boolean = false,
    public val highContrast: Boolean = false,
    public val density: Double = 1.0,
    public val fontScale: Double = 1.0,
    public val reducedMotion: Boolean = false,
) {
    /**
     * Cache key describing this variant.
     */
    public fun key(): String =
        (if (dark) "dark" else "light") +
            (if (highContrast) "-hc" else "") +
            "-d" + density + "-f" + fontScale +
            (if (reducedMotion) "-rm" else "")
}

/**
 * One theme scope: token definitions plus variant overrides,
 * inheriting from a parent scope. Resolution walks alias chains
 * with cycle detection and memoizes per variant.
 */
public class DpThemeScope(
    public val name: String,
    public val parent: DpThemeScope? = null,
    tokens: Map<String, DpToken> = emptyMap(),
    public val darkOverrides: Map<String, DpToken> = emptyMap(),
    public val highContrastOverrides: Map<String, DpToken> = emptyMap(),
) {
    private val ownTokens = tokens.toMutableMap()
    private val cache = mutableMapOf<String, DpToken?>()

    /**
     * Defines or overrides a token in this scope.
     */
    public fun define(
        name: String,
        token: DpToken,
    ) {
        ownTokens[name] = token
        cache.clear()
    }

    /**
     * Removes a token definition from this scope.
     */
    public fun undefine(name: String) {
        ownTokens.remove(name)
        cache.clear()
    }

    /**
     * Raw token before alias resolution, honoring variant overrides
     * and inheritance.
     */
    public fun raw(
        name: String,
        variant: DpThemeVariant,
    ): DpToken? {
        if (variant.highContrast) highContrastOverrides[name]?.let { return it }
        if (variant.dark) darkOverrides[name]?.let { return it }
        ownTokens[name]?.let { return it }
        return parent?.raw(name, variant)
    }

    /**
     * Fully resolved token (aliases and derivations applied), or
     * null when undefined or cyclic.
     */
    public fun resolve(
        name: String,
        variant: DpThemeVariant,
    ): DpToken? {
        val cacheKey = variant.key() + ":" + name
        if (cacheKey in cache) return cache[cacheKey]
        val resolved = resolveInternal(name, variant, mutableSetOf())
        cache[cacheKey] = resolved
        return resolved
    }

    private fun resolveInternal(
        name: String,
        variant: DpThemeVariant,
        visiting: MutableSet<String>,
    ): DpToken? {
        if (!visiting.add(name)) return null
        val token = raw(name, variant) ?: return null
        val result =
            when (token) {
                is DpToken.Alias -> {
                    resolveInternal(token.target, variant, visiting)
                }

                is DpToken.DerivedColor -> {
                    val base = resolveInternal(token.base, variant, visiting)
                    val baseColor = (base as? DpToken.ColorValue)?.color
                    if (baseColor == null) {
                        null
                    } else {
                        DpToken.ColorValue(
                            DpColorScience.adjust(
                                baseColor,
                                lighten = token.lighten,
                                alpha = token.alpha,
                                saturate = token.saturate,
                            ),
                        )
                    }
                }

                is DpToken.ScaledDimension -> {
                    val base = resolveInternal(token.base, variant, visiting)
                    val baseDp =
                        (base as? DpToken.DimensionValue)?.dp
                            ?: (base as? DpToken.NumberValue)?.value
                    if (baseDp == null) {
                        null
                    } else {
                        DpToken.DimensionValue(baseDp * token.factor + token.offset)
                    }
                }

                else -> {
                    token
                }
            }
        visiting.remove(name)
        return result
    }

    /**
     * Resolved color or [fallback].
     */
    public fun color(
        name: String,
        variant: DpThemeVariant,
        fallback: MtColor,
    ): MtColor = (resolve(name, variant) as? DpToken.ColorValue)?.color ?: fallback

    /**
     * Resolved dimension scaled by density, or [fallback].
     */
    public fun dimension(
        name: String,
        variant: DpThemeVariant,
        fallback: Double,
    ): Double {
        val resolved = resolve(name, variant)
        val dp =
            (resolved as? DpToken.DimensionValue)?.dp
                ?: (resolved as? DpToken.NumberValue)?.value
                ?: return fallback
        return dp * variant.density
    }

    /**
     * Resolved number or [fallback].
     */
    public fun number(
        name: String,
        variant: DpThemeVariant,
        fallback: Double,
    ): Double = (resolve(name, variant) as? DpToken.NumberValue)?.value ?: fallback

    /**
     * Resolved text or [fallback].
     */
    public fun text(
        name: String,
        variant: DpThemeVariant,
        fallback: String,
    ): String = (resolve(name, variant) as? DpToken.TextValue)?.value ?: fallback

    /**
     * Resolved duration; zero when reduced motion is on and
     * [respectReducedMotion] holds.
     */
    public fun duration(
        name: String,
        variant: DpThemeVariant,
        fallback: Long,
        respectReducedMotion: Boolean = true,
    ): Long {
        if (respectReducedMotion && variant.reducedMotion) return 0L
        return (resolve(name, variant) as? DpToken.DurationValue)?.millis ?: fallback
    }

    /**
     * All token names visible from this scope, including inherited.
     */
    public fun tokenNames(): Set<String> {
        val names = mutableSetOf<String>()
        var scope: DpThemeScope? = this
        while (scope != null) {
            names += scope.ownTokens.keys
            names += scope.darkOverrides.keys
            names += scope.highContrastOverrides.keys
            scope = scope.parent
        }
        return names
    }

    /**
     * Diagnostics: aliases pointing nowhere and alias cycles.
     */
    public fun validate(variant: DpThemeVariant): List<String> {
        val problems = mutableListOf<String>()
        for (name in tokenNames().sorted()) {
            val rawToken = raw(name, variant) ?: continue
            when (rawToken) {
                is DpToken.Alias -> {
                    if (raw(rawToken.target, variant) == null) {
                        problems += "Token $name aliases missing ${rawToken.target}"
                    } else if (resolve(name, variant) == null) {
                        problems += "Token $name is part of an alias cycle"
                    }
                }

                is DpToken.DerivedColor -> {
                    if (resolve(name, variant) == null) {
                        problems += "Token $name derives from unresolvable ${rawToken.base}"
                    }
                }

                is DpToken.ScaledDimension -> {
                    if (resolve(name, variant) == null) {
                        problems += "Token $name scales unresolvable ${rawToken.base}"
                    }
                }

                else -> {
                    Unit
                }
            }
        }
        return problems
    }

    /**
     * Child scope inheriting from this one.
     */
    public fun child(
        name: String,
        tokens: Map<String, DpToken> = emptyMap(),
        darkOverrides: Map<String, DpToken> = emptyMap(),
        highContrastOverrides: Map<String, DpToken> = emptyMap(),
    ): DpThemeScope = DpThemeScope(name, this, tokens, darkOverrides, highContrastOverrides)

    /**
     * Scope depth (root is zero).
     */
    public val depth: Int get() = (parent?.depth ?: -1) + 1
}

/**
 * Conversion between theme tokens and document [MtValue]s.
 */
public object DpTokenCodec {
    /**
     * Token to document value.
     */
    public fun toValue(token: DpToken): MtValue =
        when (token) {
            is DpToken.ColorValue -> MtValue.Color(token.color.toArgb())
            is DpToken.DimensionValue -> MtValue.Number(token.dp)
            is DpToken.NumberValue -> MtValue.Number(token.value)
            is DpToken.TextValue -> MtValue.Text(token.value)
            is DpToken.DurationValue -> MtValue.Number(token.millis.toDouble())
            is DpToken.Alias -> MtValue.TokenRef(token.target)
            is DpToken.DerivedColor -> MtValue.TokenRef(token.base)
            is DpToken.ScaledDimension -> MtValue.TokenRef(token.base)
        }

    /**
     * Document value to token, guided by expected [kind].
     */
    public fun fromValue(
        value: MtValue,
        kind: DpTokenKind,
    ): DpToken? =
        when (value) {
            is MtValue.Color -> {
                DpToken.ColorValue(
                    MtColor(
                        alpha = ((value.argb shr 24) and 0xFF).toInt(),
                        red = ((value.argb shr 16) and 0xFF).toInt(),
                        green = ((value.argb shr 8) and 0xFF).toInt(),
                        blue = (value.argb and 0xFF).toInt(),
                    ),
                )
            }

            is MtValue.Number -> {
                when (kind) {
                    DpTokenKind.Dimension -> DpToken.DimensionValue(value.value)
                    DpTokenKind.Duration -> DpToken.DurationValue(value.value.toLong())
                    else -> DpToken.NumberValue(value.value)
                }
            }

            is MtValue.Text -> {
                DpToken.TextValue(value.value)
            }

            is MtValue.TokenRef -> {
                DpToken.Alias(value.name)
            }

            else -> {
                null
            }
        }
}

/**
 * Built-in token scales every scope can start from.
 */
public object DpTokenDefaults {
    /**
     * Spacing scale tokens (space.*).
     */
    public fun spacing(): Map<String, DpToken> =
        mapOf(
            "space.none" to DpToken.DimensionValue(0.0),
            "space.xxs" to DpToken.DimensionValue(2.0),
            "space.xs" to DpToken.DimensionValue(4.0),
            "space.sm" to DpToken.DimensionValue(8.0),
            "space.md" to DpToken.DimensionValue(12.0),
            "space.lg" to DpToken.DimensionValue(16.0),
            "space.xl" to DpToken.DimensionValue(24.0),
            "space.xxl" to DpToken.DimensionValue(32.0),
            "space.xxxl" to DpToken.DimensionValue(48.0),
            "space.huge" to DpToken.DimensionValue(64.0),
        )

    /**
     * Corner radius tokens (radius.*).
     */
    public fun radii(): Map<String, DpToken> =
        mapOf(
            "radius.none" to DpToken.DimensionValue(0.0),
            "radius.xs" to DpToken.DimensionValue(2.0),
            "radius.sm" to DpToken.DimensionValue(4.0),
            "radius.md" to DpToken.DimensionValue(8.0),
            "radius.lg" to DpToken.DimensionValue(12.0),
            "radius.xl" to DpToken.DimensionValue(16.0),
            "radius.xxl" to DpToken.DimensionValue(24.0),
            "radius.pill" to DpToken.DimensionValue(999.0),
        )

    /**
     * Duration tokens (duration.*).
     */
    public fun durations(): Map<String, DpToken> =
        mapOf(
            "duration.instant" to DpToken.DurationValue(0L),
            "duration.fast" to DpToken.DurationValue(120L),
            "duration.normal" to DpToken.DurationValue(220L),
            "duration.slow" to DpToken.DurationValue(350L),
            "duration.slower" to DpToken.DurationValue(500L),
            "duration.page" to DpToken.DurationValue(420L),
        )

    /**
     * Opacity tokens (opacity.*).
     */
    public fun opacities(): Map<String, DpToken> =
        mapOf(
            "opacity.disabled" to DpToken.NumberValue(0.38),
            "opacity.hint" to DpToken.NumberValue(0.6),
            "opacity.secondary" to DpToken.NumberValue(0.7),
            "opacity.scrim" to DpToken.NumberValue(0.5),
            "opacity.hover" to DpToken.NumberValue(0.08),
            "opacity.pressed" to DpToken.NumberValue(0.12),
            "opacity.dragged" to DpToken.NumberValue(0.16),
        )

    /**
     * Type scale tokens (type.*.size) following a modular ratio.
     */
    public fun typeScale(
        base: Double = 14.0,
        ratio: Double = 1.2,
    ): Map<String, DpToken> {
        val steps =
            listOf(
                "caption" to -2,
                "bodySmall" to -1,
                "body" to 0,
                "bodyLarge" to 1,
                "titleSmall" to 2,
                "title" to 3,
                "headline" to 4,
                "display" to 6,
            )
        return steps.associate { (name, step) ->
            val size = base * ratio.pow(step.toDouble())
            "type.$name.size" to
                DpToken.DimensionValue(
                    kotlin.math.round(size * 2.0) / 2.0,
                )
        }
    }

    /**
     * Elevation tokens (elevation.*) in dp.
     */
    public fun elevations(): Map<String, DpToken> =
        mapOf(
            "elevation.level0" to DpToken.DimensionValue(0.0),
            "elevation.level1" to DpToken.DimensionValue(1.0),
            "elevation.level2" to DpToken.DimensionValue(3.0),
            "elevation.level3" to DpToken.DimensionValue(6.0),
            "elevation.level4" to DpToken.DimensionValue(8.0),
            "elevation.level5" to DpToken.DimensionValue(12.0),
        )

    /**
     * A root scope preloaded with every default scale.
     */
    public fun rootScope(): DpThemeScope =
        DpThemeScope(
            name = "root",
            tokens =
                spacing() + radii() + durations() + opacities() +
                    typeScale() + elevations(),
        )
}
