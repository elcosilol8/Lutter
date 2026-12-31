package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Direction of an auto-layout container main axis. */
public enum class MtLayoutDirection { VERTICAL, HORIZONTAL, STACK, GRID }

/** How a child sizes itself along one axis. */
public enum class MtSizeMode {
    /** Fixed size from the node width or height property. */
    FIXED,

    /** Shrink-wrap the measured content. */
    HUG,

    /** Take a share of the remaining space. */
    FILL,
}

/**
 * Sizing rule for one axis of one node: mode, fixed value, fill weight and
 * min and max clamps. This is the complete auto-layout sizing model
 * (pending idea 12) shared by the solver and the inspector.
 */
public data class MtAxisSizing(
    val mode: MtSizeMode = MtSizeMode.HUG,
    val fixed: Double = 0.0,
    val weight: Double = 1.0,
    val min: Double = 0.0,
    val max: Double = Double.POSITIVE_INFINITY,
) {
    init {
        require(weight > 0.0) { "fill weight must be positive" }
        require(min >= 0.0) { "min size must not be negative" }
        require(max >= min) { "max size must not be below min" }
    }

    /** Clamps a candidate size into min and max. */
    public fun clamp(value: Double): Double = value.coerceIn(min, max)

    /** Base size before free-space distribution. */
    public fun baseSize(contentSize: Double): Double =
        clamp(
            when (mode) {
                MtSizeMode.FIXED -> fixed
                MtSizeMode.HUG -> contentSize
                MtSizeMode.FILL -> max(min, contentSize)
            },
        )

    public companion object {
        public fun fixed(value: Double): MtAxisSizing = MtAxisSizing(MtSizeMode.FIXED, fixed = value)

        public fun hug(min: Double = 0.0): MtAxisSizing = MtAxisSizing(MtSizeMode.HUG, min = min)

        public fun fill(
            weight: Double = 1.0,
            min: Double = 0.0,
        ): MtAxisSizing = MtAxisSizing(MtSizeMode.FILL, weight = weight, min = min)
    }
}

/**
 * Auto-layout properties of a container: direction, gap, padding,
 * alignment, arrangement, wrapping and grid columns.
 */
public data class MtAutoLayout(
    val direction: MtLayoutDirection = MtLayoutDirection.VERTICAL,
    val gap: Double = 0.0,
    val padding: MtInsets = MtInsets.ZERO,
    val alignH: MtAlignH = MtAlignH.START,
    val alignV: MtAlignV = MtAlignV.TOP,
    val arrangement: MtArrangement = MtArrangement.START,
    val wrap: Boolean = false,
    val gridColumns: Int = 2,
    val reverse: Boolean = false,
) {
    init {
        require(gap >= 0.0) { "gap must not be negative" }
        require(gridColumns >= 1) { "grid needs at least one column" }
    }

    val isRow: Boolean get() = direction == MtLayoutDirection.HORIZONTAL
    val isColumn: Boolean get() = direction == MtLayoutDirection.VERTICAL

    /** Cross-axis alignment relevant to the direction. */
    val crossAlignH: MtAlignH get() = alignH
    val crossAlignV: MtAlignV get() = alignV
}

/**
 * One node in the layout tree: identity, kind, sizing, margin, children
 * and the text or intrinsic content used for measurement.
 */
public data class MtLayoutNode(
    val id: MtId,
    val kind: String,
    val layout: MtAutoLayout? = null,
    val widthSizing: MtAxisSizing = MtAxisSizing.hug(),
    val heightSizing: MtAxisSizing = MtAxisSizing.hug(),
    val margin: MtInsets = MtInsets.ZERO,
    val children: List<MtLayoutNode> = emptyList(),
    val text: String = "",
    val fontSize: Double = 14.0,
    val intrinsic: MtSize? = null,
    val visible: Boolean = true,
    val aspectRatio: Double = 0.0,
) {
    val isContainer: Boolean get() = layout != null
    val visibleChildren: List<MtLayoutNode> get() = children.filter { it.visible }

    public fun find(id: MtId): MtLayoutNode? {
        if (this.id == id) return this
        for (child in children) child.find(id)?.let { return it }
        return null
    }

    /** Total node count in this subtree. */
    public fun count(): Int = 1 + children.sumOf { it.count() }

    /** Depth of the deepest descendant. */
    public fun depth(): Int = if (children.isEmpty()) 1 else 1 + children.maxOf { it.depth() }
}

/**
 * Deterministic text measurement approximation.
 *
 * The editor cannot load every target font, so measurement uses per-class
 * average glyph widths scaled by font size. It is stable across runs and
 * close enough for layout prediction; real rendering may differ slightly,
 * which the overflow diagnostics account for with a safety margin.
 */
public object MtTextMeasure {
    /** Average glyph width as a fraction of font size, by character class. */
    public fun charWidthFactor(char: Char): Double =
        when {
            char == ' ' -> 0.28
            char in "iljtf.,:;!|'" -> 0.30
            char in "mwMW" -> 0.92
            char.isUpperCase() -> 0.72
            char.isDigit() -> 0.56
            char in "()[]{}" -> 0.38
            char in "-_/\\" -> 0.40
            else -> 0.52
        }

    /** Single-line width of [text] at [fontSize]. */
    public fun textWidth(
        text: String,
        fontSize: Double,
    ): Double = text.sumOf { charWidthFactor(it) } * fontSize

    /** Line height for [fontSize], 1.25 factor like most UI toolkits. */
    public fun lineHeight(fontSize: Double): Double = fontSize * 1.25

    /**
     * Wraps [text] into lines of at most [maxWidth], breaking on spaces
     * and hard-breaking words longer than a full line.
     */
    public fun wrap(
        text: String,
        fontSize: Double,
        maxWidth: Double,
    ): List<String> {
        if (text.isEmpty()) return listOf("")
        if (maxWidth <= 0.0 || !maxWidth.isFinite()) {
            return text.split("\n")
        }
        val lines = mutableListOf<String>()
        for (paragraph in text.split("\n")) {
            if (paragraph.isEmpty()) {
                lines.add("")
                continue
            }
            var current = ""
            for (word in paragraph.split(" ")) {
                val candidate = if (current.isEmpty()) word else current + " " + word
                if (textWidth(candidate, fontSize) <= maxWidth || current.isEmpty()) {
                    current = candidate
                    while (textWidth(current, fontSize) > maxWidth && current.length > 1) {
                        val cut = fittingPrefixLength(current, fontSize, maxWidth)
                        lines.add(current.substring(0, cut))
                        current = current.substring(cut)
                    }
                } else {
                    lines.add(current)
                    current = word
                }
            }
            lines.add(current)
        }
        return lines
    }

    private fun fittingPrefixLength(
        text: String,
        fontSize: Double,
        maxWidth: Double,
    ): Int {
        var width = 0.0
        var count = 0
        for (char in text) {
            val charWidth = charWidthFactor(char) * fontSize
            if (width + charWidth > maxWidth && count > 0) break
            width += charWidth
            count++
        }
        return max(1, count)
    }

    /** Measured size of [text] wrapped at [maxWidth]. */
    public fun measure(
        text: String,
        fontSize: Double,
        maxWidth: Double,
    ): MtSize {
        val lines = wrap(text, fontSize, maxWidth)
        val width = lines.maxOfOrNull { textWidth(it, fontSize) } ?: 0.0
        return MtSize(width, lines.size * lineHeight(fontSize))
    }

    /** Ellipsizes [text] to fit [maxWidth] on one line. */
    public fun ellipsize(
        text: String,
        fontSize: Double,
        maxWidth: Double,
    ): String {
        if (textWidth(text, fontSize) <= maxWidth) return text
        val ellipsis = "…"
        val budget = maxWidth - textWidth(ellipsis, fontSize)
        if (budget <= 0.0) return ellipsis
        val cut = fittingPrefixLength(text, fontSize, budget)
        return text.substring(0, cut).trimEnd() + ellipsis
    }

    /** Estimated line count for [text] at [maxWidth]. */
    public fun lineCount(
        text: String,
        fontSize: Double,
        maxWidth: Double,
    ): Int = wrap(text, fontSize, maxWidth).size
}

/** Intrinsic content sizes for leaf kinds without explicit dimensions. */
public object MtIntrinsicSizes {
    private val defaults: Map<String, MtSize> =
        mapOf(
            "Button" to MtSize(96.0, 40.0),
            "Icon" to MtSize(24.0, 24.0),
            "Image" to MtSize(160.0, 120.0),
            "TextField" to MtSize(200.0, 48.0),
            "Switch" to MtSize(52.0, 32.0),
            "Checkbox" to MtSize(24.0, 24.0),
            "Slider" to MtSize(200.0, 32.0),
            "Chip" to MtSize(72.0, 32.0),
            "Fab" to MtSize(56.0, 56.0),
            "Avatar" to MtSize(40.0, 40.0),
            "Badge" to MtSize(20.0, 20.0),
            "Progress" to MtSize(200.0, 4.0),
            "Divider" to MtSize(200.0, 1.0),
            "Spacer" to MtSize(8.0, 8.0),
            "TopBar" to MtSize(360.0, 56.0),
            "BottomBar" to MtSize(360.0, 64.0),
            "Tabs" to MtSize(360.0, 48.0),
            "Card" to MtSize(200.0, 120.0),
            "ListItem" to MtSize(360.0, 56.0),
        )

    /** Default size for [kind], or a small box for unknown kinds. */
    public fun forKind(kind: String): MtSize = defaults[kind] ?: MtSize(100.0, 48.0)

    public fun knownKinds(): Set<String> = defaults.keys
}

/** Reads a numeric prop from an IR node, accepting numbers and text. */
public fun mtNumberProp(
    node: MtNode,
    name: String,
): Double? =
    when (val value = node.prop(name)) {
        is MtValue.Number -> value.value
        is MtValue.Text -> value.value.toDoubleOrNull()
        else -> null
    }

/** Reads a boolean prop from an IR node. */
public fun mtBoolProp(
    node: MtNode,
    name: String,
    default: Boolean = false,
): Boolean =
    when (val value = node.prop(name)) {
        is MtValue.Bool -> value.value
        is MtValue.Text -> value.value.equals("true", ignoreCase = true)
        else -> default
    }

/** Parses padding from a number prop or a comma list of four numbers. */
public fun mtInsetsProp(
    node: MtNode,
    name: String,
): MtInsets {
    val number = mtNumberProp(node, name)
    if (number != null) return MtInsets.all(number)
    val text = node.textProp(name)
    if (text.isBlank()) return MtInsets.ZERO
    val parts = text.split(",").mapNotNull { it.trim().toDoubleOrNull() }
    return when (parts.size) {
        1 -> MtInsets.all(parts[0])
        2 -> MtInsets.symmetric(parts[0], parts[1])
        4 -> MtInsets(parts[0], parts[1], parts[2], parts[3])
        else -> MtInsets.ZERO
    }
}

/** Maps an alignment prop string to horizontal alignment. */
public fun mtAlignHProp(node: MtNode): MtAlignH =
    when (node.textProp("alignment").lowercase()) {
        "center" -> MtAlignH.CENTER
        "end", "right" -> MtAlignH.END
        "stretch", "fill" -> MtAlignH.STRETCH
        else -> MtAlignH.START
    }

/** Maps an alignment prop string to vertical alignment. */
public fun mtAlignVProp(node: MtNode): MtAlignV =
    when (node.textProp("alignment").lowercase()) {
        "center" -> MtAlignV.CENTER
        "bottom", "end" -> MtAlignV.BOTTOM
        "stretch", "fill" -> MtAlignV.STRETCH
        else -> MtAlignV.TOP
    }

/** Maps an arrangement prop string to the arrangement enum. */
public fun mtArrangementProp(node: MtNode): MtArrangement =
    when (node.textProp("arrangement").lowercase()) {
        "center" -> MtArrangement.CENTER
        "end" -> MtArrangement.END
        "spacebetween", "space-between" -> MtArrangement.SPACE_BETWEEN
        "spacearound", "space-around" -> MtArrangement.SPACE_AROUND
        "spaceevenly", "space-evenly" -> MtArrangement.SPACE_EVENLY
        else -> MtArrangement.START
    }

/** Container kinds and the direction they imply. */
public fun mtDirectionForKind(kind: String): MtLayoutDirection? =
    when (kind) {
        "Column", "List", "Scroll", "Scaffold" -> MtLayoutDirection.VERTICAL
        "Row", "TopBar", "BottomBar", "Tabs" -> MtLayoutDirection.HORIZONTAL
        "Box", "Card", "Dialog" -> MtLayoutDirection.STACK
        "Grid" -> MtLayoutDirection.GRID
        else -> null
    }

/**
 * Converts an IR node tree into a layout tree, reading sizing, padding,
 * gap, alignment and arrangement props. Unknown kinds become leaves with
 * intrinsic sizes; conditional and repeat wrappers pass through as stacks.
 */
public fun mtLayoutTree(node: MtNode): MtLayoutNode {
    val direction = mtDirectionForKind(node.kind)
    val layout =
        if (direction != null || node.children.isNotEmpty()) {
            MtAutoLayout(
                direction = direction ?: MtLayoutDirection.VERTICAL,
                gap = mtNumberProp(node, "gap") ?: 0.0,
                padding = mtInsetsProp(node, "padding"),
                alignH = mtAlignHProp(node),
                alignV = mtAlignVProp(node),
                arrangement = mtArrangementProp(node),
                gridColumns = (mtNumberProp(node, "columns") ?: 2.0).toInt().coerceAtLeast(1),
            )
        } else {
            null
        }
    val width = mtNumberProp(node, "width")
    val height = mtNumberProp(node, "height")
    val widthSizing =
        when {
            mtBoolProp(node, "fillMaxWidth") -> MtAxisSizing.fill()
            width != null -> MtAxisSizing.fixed(width)
            else -> MtAxisSizing.hug()
        }
    val heightSizing =
        when {
            mtBoolProp(node, "fillMaxHeight") -> MtAxisSizing.fill()
            height != null -> MtAxisSizing.fixed(height)
            else -> MtAxisSizing.hug()
        }
    val text = node.textProp("text").ifEmpty { node.textProp("label") }
    return MtLayoutNode(
        id = node.id,
        kind = node.kind,
        layout = layout,
        widthSizing = widthSizing,
        heightSizing = heightSizing,
        margin = mtInsetsProp(node, "margin"),
        children = node.children.map { mtLayoutTree(it) },
        text = text,
        fontSize = mtNumberProp(node, "fontSize") ?: 14.0,
        visible = mtBoolProp(node, "visible", default = true),
    )
}

/** Ceiling division for grid row counts. */
public fun mtGridRows(
    itemCount: Int,
    columns: Int,
): Int {
    require(columns >= 1) { "columns must be positive" }
    return ceil(itemCount.toDouble() / columns).toInt()
}

/** Clamps a measured size by aspect ratio when one is set. */
public fun mtApplyAspect(
    size: MtSize,
    aspectRatio: Double,
): MtSize {
    if (aspectRatio <= 0.0) return size
    val heightFromWidth = size.width / aspectRatio
    return if (heightFromWidth <= size.height) {
        MtSize(size.width, heightFromWidth)
    } else {
        MtSize(size.height * aspectRatio, size.height)
    }
}

/** Minimum touch target check used by layout diagnostics. */
public fun mtBelowTouchTarget(
    size: MtSize,
    minimum: Double = 48.0,
): Boolean = size.width < minimum || size.height < minimum

/** Interactive kinds subject to the touch target minimum. */
public val MT_INTERACTIVE_KINDS: Set<String> =
    setOf(
        "Button",
        "Icon",
        "Switch",
        "Checkbox",
        "Slider",
        "Chip",
        "Fab",
        "TextField",
        "ListItem",
        "Tabs",
    )

/** Largest size in a list, component-wise. */
public fun mtMaxSize(sizes: List<MtSize>): MtSize =
    MtSize(
        sizes.maxOfOrNull { it.width } ?: 0.0,
        sizes.maxOfOrNull { it.height } ?: 0.0,
    )

/** Sum of sizes along one axis including gaps. */
public fun mtStackExtent(
    sizes: List<Double>,
    gap: Double,
): Double = if (sizes.isEmpty()) 0.0 else sizes.sum() + gap * (sizes.size - 1)

/** Free space after placing [used] inside [available], never negative. */
public fun mtFreeSpace(
    available: Double,
    used: Double,
): Double = max(0.0, available - used)

/** Overflow amount when [used] exceeds [available], never negative. */
public fun mtOverflow(
    available: Double,
    used: Double,
): Double = max(0.0, used - available)

/** Distributes [free] among weights, returning per-item shares. */
public fun mtDistributeByWeight(
    free: Double,
    weights: List<Double>,
): List<Double> {
    val total = weights.sum()
    if (total <= 0.0 || free <= 0.0) return weights.map { 0.0 }
    return weights.map { free * it / total }
}

/** Smallest width that avoids overflow for a row of min sizes. */
public fun mtMinRowWidth(
    minWidths: List<Double>,
    gap: Double,
    padding: MtInsets,
): Double = mtStackExtent(minWidths, gap) + padding.horizontal

/** Ratio of used to available space, capped for display. */
public fun mtFillRatio(
    used: Double,
    available: Double,
): Double = if (available <= 0.0) 0.0 else min(used / available, 2.0)
