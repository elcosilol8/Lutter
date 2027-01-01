package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Modifier construction with SwiftUI ordering semantics. */
public object SwModifiers {
    /** Ordering ranks: layout before paint before interaction before a11y. */
    public object Rank {
        /** Frame and sizing modifiers apply first. */
        public const val FRAME: Int = 10

        /** Padding applies inside the frame. */
        public const val PADDING: Int = 20

        /** Background and foreground paint. */
        public const val PAINT: Int = 30

        /** Clip shape and corner radius. */
        public const val CLIP: Int = 40

        /** Border and overlay strokes. */
        public const val BORDER: Int = 50

        /** Shadow after clipping so it follows the shape. */
        public const val SHADOW: Int = 60

        /** Opacity and visibility. */
        public const val VISIBILITY: Int = 70

        /** Interaction: disabled, gestures, hit testing. */
        public const val INTERACTION: Int = 80

        /** Accessibility modifiers apply last. */
        public const val ACCESSIBILITY: Int = 90
    }

    /** Sorts modifiers by rank, stable within one rank. */
    public fun ordered(modifiers: List<SwModifier>): List<SwModifier> =
        modifiers
            .withIndex()
            .sortedWith(compareBy({ it.value.rank }, { it.index }))
            .map { it.value }

    /** Removes duplicate modifiers keeping the last of each name. */
    public fun dedupe(modifiers: List<SwModifier>): List<SwModifier> {
        val lastIndex = mutableMapOf<String, Int>()
        for ((index, modifier) in modifiers.withIndex()) lastIndex[modifier.name] = index
        return modifiers.filterIndexed { index, modifier -> lastIndex[modifier.name] == index }
    }

    /** Common modifiers from box, sizing and paint props. */
    public fun common(node: MtNode): List<SwModifier> {
        val out = mutableListOf<SwModifier>()
        val width = SwProps.num(node, "width", -1.0)
        val height = SwProps.num(node, "height", -1.0)
        val fillWidth = SwProps.bool(node, "fillMaxWidth")
        val fillHeight = SwProps.bool(node, "fillMaxHeight")
        when {
            width > 0.0 && height > 0.0 -> {
                out +=
                    SwModifier(
                        "frame",
                        "width: " + SwValues.number(width) + ", height: " + SwValues.number(height),
                        Rank.FRAME,
                    )
            }

            width > 0.0 -> {
                out += SwModifier("frame", "width: " + SwValues.number(width), Rank.FRAME)
            }

            height > 0.0 -> {
                out += SwModifier("frame", "height: " + SwValues.number(height), Rank.FRAME)
            }

            fillWidth && fillHeight -> {
                out +=
                    SwModifier(
                        "frame",
                        "maxWidth: .infinity, maxHeight: .infinity",
                        Rank.FRAME,
                    )
            }

            fillWidth -> {
                out += SwModifier("frame", "maxWidth: .infinity", Rank.FRAME)
            }

            fillHeight -> {
                out += SwModifier("frame", "maxHeight: .infinity", Rank.FRAME)
            }
        }
        val minWidth = SwProps.num(node, "minWidth", -1.0)
        if (minWidth > 0.0) {
            out += SwModifier("frame", "minWidth: " + SwValues.number(minWidth), Rank.FRAME)
        }
        val maxWidth = SwProps.num(node, "maxWidth", -1.0)
        if (maxWidth > 0.0) {
            out += SwModifier("frame", "maxWidth: " + SwValues.number(maxWidth), Rank.FRAME)
        }
        val padding = SwProps.num(node, "padding", -1.0)
        if (padding >= 0.0) {
            out += SwModifier("padding", SwValues.number(padding), Rank.PADDING)
        }
        val paddingHorizontal = SwProps.num(node, "paddingHorizontal", -1.0)
        if (paddingHorizontal >= 0.0) {
            out += SwModifier("padding", ".horizontal, " + SwValues.number(paddingHorizontal), Rank.PADDING)
        }
        val paddingVertical = SwProps.num(node, "paddingVertical", -1.0)
        if (paddingVertical >= 0.0) {
            out += SwModifier("padding", ".vertical, " + SwValues.number(paddingVertical), Rank.PADDING)
        }
        SwProps.colorExpr(node, "background")?.let {
            out += SwModifier("background", it, Rank.PAINT)
        }
        SwProps.colorExpr(node, "color")?.let {
            out += SwModifier("foregroundStyle", it, Rank.PAINT)
        }
        val cornerRadius = SwProps.num(node, "cornerRadius", -1.0)
        if (cornerRadius > 0.0) {
            out +=
                SwModifier(
                    "clipShape",
                    "RoundedRectangle(cornerRadius: " + SwValues.number(cornerRadius) + ")",
                    Rank.CLIP,
                )
        }
        if (SwProps.bool(node, "clip")) {
            out += SwModifier("clipped", "", Rank.CLIP)
        }
        val elevation = SwProps.num(node, "elevation", 0.0)
        if (elevation > 0.0) {
            out +=
                SwModifier(
                    "shadow",
                    "color: Color.black.opacity(0.18), radius: " +
                        SwValues.number(elevation) + ", y: " + SwValues.number(elevation / 2.0),
                    Rank.SHADOW,
                )
        }
        if (SwProps.has(node, "opacity")) {
            out +=
                SwModifier(
                    "opacity",
                    SwValues.number(SwProps.num(node, "opacity", 1.0).coerceIn(0.0, 1.0)),
                    Rank.VISIBILITY,
                )
        }
        if (SwProps.has(node, "visible") && !SwProps.bool(node, "visible", true)) {
            out += SwModifier("hidden", "", Rank.VISIBILITY)
        }
        if (SwProps.has(node, "enabled") && !SwProps.bool(node, "enabled", true)) {
            out += SwModifier("disabled", "true", Rank.INTERACTION)
        }
        val weight = SwProps.num(node, "weight", -1.0)
        if (weight > 0.0) {
            out += SwModifier("layoutPriority", SwValues.number(weight), Rank.FRAME)
        }
        return out
    }

    /** Renders a modifier chain under a view expression. */
    public fun chain(
        viewLines: List<String>,
        modifiers: List<SwModifier>,
        indent: String,
    ): String {
        val sorted = ordered(dedupe(modifiers))
        if (sorted.isEmpty()) return viewLines.joinToString("\n")
        val out = mutableListOf<String>()
        out += viewLines
        for (modifier in sorted) {
            out += modifier.chained(indent + "    ")
        }
        return out.joinToString("\n")
    }
}
