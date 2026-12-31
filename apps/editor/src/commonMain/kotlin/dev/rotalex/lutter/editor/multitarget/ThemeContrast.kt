package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Theme token resolution and contrast checking for preview (idea 41).
 *
 * Tokens may reference other tokens; resolution follows the chain with
 * cycle detection. Contrast uses the WCAG relative luminance formula so
 * the editor can warn before export when text would be unreadable on a
 * target theme variant.
 */
public object MtThemeLogic {
    /** Resolves a token by name, following TokenRef chains. */
    public fun resolve(
        theme: MtTheme,
        name: String,
    ): MtValue? {
        var current: MtValue? = theme.tokens[name]
        val seen = mutableSetOf<String>()
        while (current is MtValue.TokenRef) {
            if (!seen.add(current.name)) return null
            current = theme.tokens[current.name]
        }
        return current
    }

    /** True when the token graph contains a reference cycle. */
    public fun hasCycle(theme: MtTheme): Boolean =
        theme.tokens.keys.any { name ->
            var current: MtValue? = theme.tokens[name]
            val seen = mutableSetOf<String>()
            var cycle = false
            while (current is MtValue.TokenRef) {
                if (!seen.add(current.name)) {
                    cycle = true
                    break
                }
                current = theme.tokens[current.name]
            }
            cycle
        }

    /** Token names referenced but not defined. */
    public fun missingReferences(theme: MtTheme): List<String> =
        theme.tokens.values
            .filterIsInstance<MtValue.TokenRef>()
            .map { it.name }
            .filter { it !in theme.tokens }
            .distinct()
            .sorted()

    /** Resolved color token as ARGB, or null. */
    public fun colorToken(
        theme: MtTheme,
        name: String,
    ): Long? = (resolve(theme, name) as? MtValue.Color)?.argb

    /** All resolved color tokens by name. */
    public fun colorTokens(theme: MtTheme): Map<String, Long> =
        theme.tokens.keys
            .mapNotNull { name ->
                colorToken(theme, name)?.let { name to it }
            }.toMap()

    /**
     * Dark variant completeness: tokens present in [light] but missing in
     * [dark] will fall back silently on dark preview, so they are listed.
     */
    public fun missingDarkTokens(
        light: MtTheme,
        dark: MtTheme,
    ): List<String> =
        light.tokens.keys
            .filter { it !in dark.tokens }
            .sorted()
}

/** ARGB color helpers and WCAG contrast math. */
public object MtColorMath {
    public fun alpha(argb: Long): Int = ((argb shr 24) and 0xFF).toInt()

    public fun red(argb: Long): Int = ((argb shr 16) and 0xFF).toInt()

    public fun green(argb: Long): Int = ((argb shr 8) and 0xFF).toInt()

    public fun blue(argb: Long): Int = (argb and 0xFF).toInt()

    public fun argb(
        alpha: Int,
        red: Int,
        green: Int,
        blue: Int,
    ): Long =
        (alpha.coerceIn(0, 255).toLong() shl 24) or
            (red.coerceIn(0, 255).toLong() shl 16) or
            (green.coerceIn(0, 255).toLong() shl 8) or
            blue.coerceIn(0, 255).toLong()

    /** Hex string such as #FFC300, alpha omitted when opaque. */
    public fun toHex(argb: Long): String {
        fun hex(value: Int): String = value.toString(16).uppercase().padStart(2, '0')
        val rgb = hex(red(argb)) + hex(green(argb)) + hex(blue(argb))
        return if (alpha(argb) == 0xFF) "#" + rgb else "#" + hex(alpha(argb)) + rgb
    }

    /** Parses #RGB, #RRGGBB and #AARRGGBB forms; null when invalid. */
    public fun parseHex(text: String): Long? {
        val clean = text.trim().removePrefix("#")
        return when (clean.length) {
            3 -> {
                val r = clean[0].toString().repeat(2).toIntOrNull(16) ?: return null
                val g = clean[1].toString().repeat(2).toIntOrNull(16) ?: return null
                val b = clean[2].toString().repeat(2).toIntOrNull(16) ?: return null
                argb(0xFF, r, g, b)
            }

            6 -> {
                clean.toLongOrNull(16)?.let { 0xFF000000L or it }
            }

            8 -> {
                clean.toLongOrNull(16)
            }

            else -> {
                null
            }
        }
    }

    /** WCAG relative luminance, 0 for black and 1 for white. */
    public fun luminance(argb: Long): Double {
        fun channel(value: Int): Double {
            val srgb = value / 255.0
            return if (srgb <= 0.03928) {
                srgb / 12.92
            } else {
                ((srgb + 0.055) / 1.055).pow(2.4)
            }
        }
        return 0.2126 * channel(red(argb)) +
            0.7152 * channel(green(argb)) +
            0.0722 * channel(blue(argb))
    }

    /** WCAG contrast ratio between two colors, 1 to 21. */
    public fun contrastRatio(
        first: Long,
        second: Long,
    ): Double {
        val l1 = luminance(first)
        val l2 = luminance(second)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /** WCAG AA pass for normal text (4.5) and large text (3.0). */
    public fun passesAA(
        foreground: Long,
        background: Long,
        largeText: Boolean = false,
    ): Boolean = contrastRatio(foreground, background) >= if (largeText) 3.0 else 4.5

    /** WCAG AAA pass for normal text (7.0) and large text (4.5). */
    public fun passesAAA(
        foreground: Long,
        background: Long,
        largeText: Boolean = false,
    ): Boolean = contrastRatio(foreground, background) >= if (largeText) 4.5 else 7.0

    /** Blends [foreground] over [background] by its alpha. */
    public fun compositeOver(
        foreground: Long,
        background: Long,
    ): Long {
        val a = alpha(foreground) / 255.0

        fun blend(
            fg: Int,
            bg: Int,
        ): Int = (fg * a + bg * (1.0 - a)).toInt().coerceIn(0, 255)
        return argb(
            0xFF,
            blend(red(foreground), red(background)),
            blend(green(foreground), green(background)),
            blend(blue(foreground), blue(background)),
        )
    }

    /** Lightens or darkens by [fraction] of the distance to white or black. */
    public fun adjustLightness(
        argb: Long,
        fraction: Double,
    ): Long {
        val target = if (fraction >= 0) 255 else 0
        val amount = kotlin.math.abs(fraction).coerceIn(0.0, 1.0)

        fun adjust(value: Int): Int = (value + (target - value) * amount).toInt().coerceIn(0, 255)
        return argb(alpha(argb), adjust(red(argb)), adjust(green(argb)), adjust(blue(argb)))
    }

    /** True when the color reads as dark, for choosing overlay content. */
    public fun isDark(argb: Long): Boolean = luminance(argb) < 0.2

    /** Black or white, whichever contrasts better on [background]. */
    public fun bestOnColor(background: Long): Long {
        val black = 0xFF000000L
        val white = 0xFFFFFFFFL
        return if (contrastRatio(white, background) >=
            contrastRatio(black, background)
        ) {
            white
        } else {
            black
        }
    }
}

/** One contrast problem between a text token and a surface token. */
public data class MtContrastIssue(
    val foregroundToken: String,
    val backgroundToken: String,
    val ratio: Double,
    val required: Double,
) {
    public fun describe(): String =
        foregroundToken + " on " + backgroundToken + " is " +
            mtFormatNumber(ratio) + ":1, needs " + mtFormatNumber(required) + ":1"
}

/**
 * Checks the conventional token pairs (onSurface on surface, onPrimary on
 * primary, and so on) in a theme and reports AA failures.
 */
public fun mtContrastIssues(theme: MtTheme): List<MtContrastIssue> {
    val pairs =
        listOf(
            "onSurface" to "surface",
            "onBackground" to "background",
            "onPrimary" to "primary",
            "onSecondary" to "secondary",
            "onError" to "error",
            "onSurfaceVariant" to "surfaceVariant",
        )
    val issues = mutableListOf<MtContrastIssue>()
    for ((foreground, background) in pairs) {
        val fg = MtThemeLogic.colorToken(theme, foreground) ?: continue
        val bg = MtThemeLogic.colorToken(theme, background) ?: continue
        val ratio = MtColorMath.contrastRatio(fg, bg)
        if (ratio < 4.5) {
            issues.add(MtContrastIssue(foreground, background, ratio, 4.5))
        }
    }
    return issues
}

/**
 * Accessibility order and labeling derived from layout placements:
 * reading order is top-to-bottom then left-to-right with row tolerance,
 * and every interactive node needs a label.
 */
public object MtAccessibilityLogic {
    /** Nodes in reading order; rows group by overlapping vertical spans. */
    public fun readingOrder(placed: List<MtPlacedNode>): List<MtPlacedNode> {
        if (placed.isEmpty()) return emptyList()
        val sorted =
            placed.sortedWith(
                compareBy<MtPlacedNode> { it.rect.top }.thenBy { it.rect.left },
            )
        val rows = mutableListOf<MutableList<MtPlacedNode>>()
        for (node in sorted) {
            val row = rows.lastOrNull()
            if (row != null &&
                row.any { other ->
                    node.rect.top < other.rect.bottom &&
                        node.rect.bottom > other.rect.top
                }
            ) {
                row.add(node)
            } else {
                rows.add(mutableListOf(node))
            }
        }
        return rows.flatMap { row -> row.sortedBy { it.rect.left } }
    }

    /** Focus order: interactive nodes in reading order. */
    public fun focusOrder(placed: List<MtPlacedNode>): List<MtPlacedNode> =
        readingOrder(placed.filter { it.kind in MT_INTERACTIVE_KINDS })

    /**
     * True when paint order disagrees with reading order for interactive
     * nodes, which confuses screen reader traversal (MT048).
     */
    public fun orderDiffers(placed: List<MtPlacedNode>): Boolean {
        val reading = focusOrder(placed).map { it.id }
        val paint =
            placed
                .filter { it.kind in MT_INTERACTIVE_KINDS }
                .sortedBy { it.paintOrder }
                .map { it.id }
        return reading != paint
    }
}
