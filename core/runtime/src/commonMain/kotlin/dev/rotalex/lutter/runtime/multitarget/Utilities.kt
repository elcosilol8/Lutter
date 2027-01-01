package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.min

/**
 * Typography scale resolution, image content-scale geometry
 * and a measure cache for incremental relayout. These are the small
 * shared utilities hosts and code generators reuse so every target
 * picks the same sizes.
 *
 * One step of the type scale.
 */
public data class MtTypeStyle(
    public val name: String,
    public val fontSize: Double,
    public val weight: Int,
    public val lineHeightMultiplier: Double,
) {
    /**
     * Converts to a measurement text style.
     */
    public fun toTextStyle(fontFamily: String = ""): MtTextStyle =
        MtTextStyle(
            fontSize = fontSize,
            weight = MtFontWeight.fromNumeric(weight.toDouble()),
            lineHeightMultiplier = lineHeightMultiplier,
            fontFamily = fontFamily,
        )
}

/**
 * The fifteen-step type scale shared by all targets.
 */
public object MtTypography {
/**
     * Every type style by name.
     */
    public val styles: Map<String, MtTypeStyle> =
        mapOf(
            "displayLarge" to MtTypeStyle("displayLarge", 57.0, 400, 1.12),
            "displayMedium" to MtTypeStyle("displayMedium", 45.0, 400, 1.16),
            "displaySmall" to MtTypeStyle("displaySmall", 36.0, 400, 1.22),
            "headlineLarge" to MtTypeStyle("headlineLarge", 32.0, 400, 1.25),
            "headlineMedium" to MtTypeStyle("headlineMedium", 28.0, 400, 1.29),
            "headlineSmall" to MtTypeStyle("headlineSmall", 24.0, 400, 1.33),
            "titleLarge" to MtTypeStyle("titleLarge", 22.0, 400, 1.27),
            "titleMedium" to MtTypeStyle("titleMedium", 16.0, 500, 1.50),
            "titleSmall" to MtTypeStyle("titleSmall", 14.0, 500, 1.43),
            "bodyLarge" to MtTypeStyle("bodyLarge", 16.0, 400, 1.50),
            "bodyMedium" to MtTypeStyle("bodyMedium", 14.0, 400, 1.43),
            "bodySmall" to MtTypeStyle("bodySmall", 12.0, 400, 1.33),
            "labelLarge" to MtTypeStyle("labelLarge", 14.0, 500, 1.43),
            "labelMedium" to MtTypeStyle("labelMedium", 12.0, 500, 1.33),
            "labelSmall" to MtTypeStyle("labelSmall", 11.0, 500, 1.45),
        )

/**
     * Style by name, defaulting to bodyLarge.
     */
    public fun style(name: String): MtTypeStyle = styles[name] ?: styles.getValue("bodyLarge")

/**
     * Resolves a node's text style: explicit fontSize wins,
     *     then a type token prop, then the kind default. Theme tokens
     *     override scale sizes when present.
     */
    public fun resolve(
        node: MtResolvedNode,
        theme: MtThemeResolver,
    ): MtTextStyle {
        val tokenName = node.text("typeStyle").ifEmpty { node.text("textStyle") }
        if (tokenName.isNotEmpty() && !node.hasProp("fontSize")) {
            val base = style(tokenName)
            val size = theme.tokenNumber("type." + tokenName + ".size", base.fontSize)
            val weight =
                theme.tokenNumber(
                    "type." + tokenName + ".weight",
                    base.weight.toDouble(),
                )
            return MtTextStyle(
                fontSize = size,
                weight = MtFontWeight.fromNumeric(weight),
                letterSpacing = node.number("letterSpacing", 0.0),
                lineHeightMultiplier = node.number("lineHeight", base.lineHeightMultiplier),
                fontFamily = node.text("fontFamily"),
            )
        }
        return MtTextStyle.fromNode(
            node,
            node.spec.defaultFontSize.takeIf { it > 0 } ?: 16.0,
        )
    }

    /**
     * Scales every style by a font scale factor.
     */
    public fun scaled(factor: Double): Map<String, MtTypeStyle> =
        styles.mapValues { (_, style) ->
            style.copy(fontSize = style.fontSize * factor)
        }

    /**
     * Nearest style name for a raw font size.
     */
    public fun nearestName(fontSize: Double): String =
        styles.values.minByOrNull { kotlin.math.abs(it.fontSize - fontSize) }?.name
            ?: "bodyLarge"
}

/**
 * Image content-scale geometry: given intrinsic image size
 * and destination bounds, compute the drawn rectangle and the source
 * crop rectangle for each scale mode.
 */
public object MtImageSizing {
    /**
     * Drawn destination rectangle for [scale] mode.
     */
    public fun destinationRect(
        intrinsic: MtSize,
        bounds: MtRect,
        scale: MtContentScale,
        alignment: MtAlignment = MtAlignment.Center,
    ): MtRect {
        if (intrinsic.isEmpty || bounds.isEmpty) return bounds
        val size =
            when (scale) {
                MtContentScale.Fit, MtContentScale.Inside -> intrinsic.fitInside(bounds.size)
                MtContentScale.Crop -> intrinsic.cover(bounds.size)
                MtContentScale.FillBounds -> bounds.size
                MtContentScale.None -> intrinsic
            }
        val capped =
            if (scale == MtContentScale.Inside) {
                MtSize(min(size.width, intrinsic.width), min(size.height, intrinsic.height))
            } else {
                size
            }
        return alignment.place(capped, bounds)
    }

    /**
     * Source crop rectangle in image coordinates for crop
     *     mode; the full image for other modes.
     */
    public fun sourceRect(
        intrinsic: MtSize,
        bounds: MtRect,
        scale: MtContentScale,
        alignment: MtAlignment = MtAlignment.Center,
    ): MtRect {
        if (scale != MtContentScale.Crop || intrinsic.isEmpty || bounds.isEmpty) {
            return MtRect.fromOffsetSize(MtOffset.Zero, intrinsic)
        }
        val targetAspect = bounds.width / bounds.height
        val sourceAspect = intrinsic.width / intrinsic.height
        val cropSize =
            if (sourceAspect > targetAspect) {
                MtSize(intrinsic.height * targetAspect, intrinsic.height)
            } else {
                MtSize(intrinsic.width, intrinsic.width / targetAspect)
            }
        return alignment.place(
            cropSize,
            MtRect.fromOffsetSize(MtOffset.Zero, intrinsic),
        )
    }

    /**
     * Downsample factor a host should request when decoding,
     *     as a power of two, so large images do not waste memory.
     */
    public fun sampleSize(
        intrinsic: MtSize,
        bounds: MtSize,
    ): Int {
        if (intrinsic.isEmpty || bounds.isEmpty) return 1
        var sample = 1
        while (intrinsic.width / (sample * 2) >= bounds.width &&
            intrinsic.height / (sample * 2) >= bounds.height
        ) {
            sample *= 2
        }
        return sample
    }

    /**
     * Placeholder initials or icon name for a broken image.
     */
    public fun placeholderLabel(node: MtResolvedNode): String {
        val description = node.text("contentDescription")
        if (description.isNotEmpty()) return description
        val src = node.text("src")
        val fileName = src.substringAfterLast('/').substringBefore('?')
        return fileName.substringBeforeLast('.').ifEmpty { "image" }
    }
}

/**
 * Structural hash of a resolved subtree, used as a cache
 * key. Hashes kind, props and children recursively with a stable
 * mixing function.
 */
public fun MtResolvedNode.structuralHash(): Int {
    var hash = kind.hashCode()
    for ((name, value) in props.entries.sortedBy { it.key }) {
        hash = hash * 31 + name.hashCode()
        hash = hash * 31 + valueHash(value)
    }
    hash = hash * 31 + (slot?.hashCode() ?: 0)
    for (child in children) {
        hash = hash * 31 + child.structuralHash()
    }
    return hash
}

/**
 * Stable hash of one IR value.
 */
public fun valueHash(value: MtValue): Int =
    when (value) {
        MtValue.Null -> {
            0
        }

        is MtValue.Text -> {
            value.value.hashCode()
        }

        is MtValue.Number -> {
            value.value.hashCode()
        }

        is MtValue.Bool -> {
            value.value.hashCode()
        }

        is MtValue.Color -> {
            value.argb.hashCode()
        }

        is MtValue.TokenRef -> {
            value.name.hashCode() * 7
        }

        is MtValue.Binding -> {
            value.path.hashCode() * 13
        }

        is MtValue.ListValue -> {
            value.items.fold(1) { acc, item -> acc * 31 + valueHash(item) }
        }

        is MtValue.MapValue -> {
            value.entries.entries
                .sortedBy { it.key }
                .fold(1) { acc, entry -> acc * 31 + entry.key.hashCode() * 17 + valueHash(entry.value) }
        }
    }

/**
 * Whole-tree layout cache keyed by structural hash, viewport
 * and direction. Repeated frames with unchanged input return the
 * cached placement; the runtime already skips clean frames, this
 * serves hosts that relayout speculatively, such as resize drags
 * returning to a previous size.
 */
public class MtLayoutCache(
    public val maxEntries: Int = 16,
    private val engine: MtLayoutEngine = MtLayoutEngine(),
) {
    private data class Key(
        val hash: Int,
        val width: Double,
        val height: Double,
        val direction: MtLayoutDirection,
    )

    private val cache = LinkedHashMap<Key, MtLayoutResult>()

    /**
     * Cache hits since creation.
     */
    public var hits: Int = 0
        private set

    /**
     * Cache misses since creation.
     */
    public var misses: Int = 0
        private set

    /**
     * Lays out, reusing a cached result when inputs repeat.
     */
    public fun layout(
        root: MtResolvedNode,
        viewport: MtSize,
        direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    ): MtLayoutResult {
        val key = Key(root.structuralHash(), viewport.width, viewport.height, direction)
        cache[key]?.let { cached ->
            hits++
            return cached
        }
        misses++
        val result = engine.layoutIn(root, viewport, direction)
        cache[key] = result
        while (cache.size > maxEntries) {
            val eldest = cache.keys.first()
            cache.remove(eldest)
        }
        return result
    }

    /**
     * Drops every cached layout.
     */
    public fun clear() {
        cache.clear()
    }

    /**
     * Entries currently cached.
     */
    public val size: Int get() = cache.size

    /**
     * Hit ratio zero to one.
     */
    public val hitRatio: Double
        get() = if (hits + misses == 0) 0.0 else hits.toDouble() / (hits + misses)
}

/**
 * Memoized text measurement cache. Text layout dominates
 * measure cost in large trees; identical text and style pairs repeat
 * constantly in lists.
 */
public class MtTextMeasureCache(
    private val delegate: MtTextMeasurer = MtDeterministicTextMeasurer(),
    public val maxEntries: Int = 512,
) : MtTextMeasurer {
    private data class Key(
        val text: String,
        val fontSize: Double,
        val weight: MtFontWeight,
        val letterSpacing: Double,
        val fontFamily: String,
    )

    private val cache = LinkedHashMap<Key, Double>()

    /**
     * Cache hits since creation.
     */
    public var hits: Int = 0
        private set

    /**
     * Cache misses since creation.
     */
    public var misses: Int = 0
        private set

    override fun measureWidth(
        text: String,
        style: MtTextStyle,
    ): Double {
        val key = Key(text, style.fontSize, style.weight, style.letterSpacing, style.fontFamily)
        cache[key]?.let { cached ->
            hits++
            return cached
        }
        misses++
        val width = delegate.measureWidth(text, style)
        cache[key] = width
        while (cache.size > maxEntries) {
            cache.remove(cache.keys.first())
        }
        return width
    }

    /**
     * Drops every cached measurement.
     */
    public fun clear() {
        cache.clear()
    }
}
