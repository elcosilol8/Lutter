package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * StyleSheet generation for React Native.
 *
 * Layout, spacing, sizing, typography, color, radius, border, shadow and
 * transform props from the IR become typed StyleSheet entries. Identical
 * styles are deduplicated so repeated list rows share one entry.
 */
internal data class RnStyleEntry(
    val key: String,
    val expression: String,
)

internal object RnStyle {
    /** Alignment prop values mapped to flexbox alignItems values. */
    val alignItemsValues: Map<String, String> =
        mapOf(
            "start" to "flex-start",
            "top" to "flex-start",
            "left" to "flex-start",
            "center" to "center",
            "middle" to "center",
            "end" to "flex-end",
            "bottom" to "flex-end",
            "right" to "flex-end",
            "stretch" to "stretch",
            "fill" to "stretch",
            "baseline" to "baseline",
        )

    /** Arrangement prop values mapped to justifyContent values. */
    val justifyContentValues: Map<String, String> =
        mapOf(
            "start" to "flex-start",
            "top" to "flex-start",
            "left" to "flex-start",
            "center" to "center",
            "middle" to "center",
            "end" to "flex-end",
            "bottom" to "flex-end",
            "right" to "flex-end",
            "spacebetween" to "space-between",
            "space-between" to "space-between",
            "spacearound" to "space-around",
            "space-around" to "space-around",
            "spaceevenly" to "space-evenly",
            "space-evenly" to "space-evenly",
            "stretch" to "flex-start",
        )

    /** Text alignment values accepted by React Native. */
    val textAlignValues: Set<String> = setOf("left", "center", "right", "justify", "auto")

    /** Font weight names mapped to React Native weight strings. */
    val fontWeightValues: Map<String, String> =
        mapOf(
            "thin" to "100",
            "extralight" to "200",
            "light" to "300",
            "normal" to "400",
            "regular" to "400",
            "medium" to "500",
            "semibold" to "600",
            "bold" to "700",
            "extrabold" to "800",
            "black" to "900",
        )

    /** Flex direction for a container kind. */
    fun flexDirection(node: MtNode): String? =
        when (node.kind) {
            "Column", "List", "Card", "Scaffold", "Dialog" -> "column"
            "Row", "TopBar", "BottomBar", "Tabs", "ListItem", "Chip" -> "row"
            "Grid" -> "row"
            "Scroll" -> if (RnValue.nodeBool(node, "horizontal", false)) "row" else "column"
            else -> null
        }

    /** Default gap per container kind when no gap prop is present. */
    fun defaultGap(node: MtNode): Double? =
        when (node.kind) {
            "Column", "Row", "Grid", "List" -> null
            "Tabs", "BottomBar" -> 0.0
            else -> null
        }

    /** Spacing entries for a padding or margin prop value. */
    fun spacingEntries(
        prefix: String,
        value: MtValue?,
        params: Set<String>,
    ): List<RnStyleEntry> {
        return when (value) {
            is MtValue.Number -> {
                listOf(
                    RnStyleEntry(prefix, RnFormat.number(value.value)),
                )
            }

            is MtValue.ListValue -> {
                val numbers = value.items.mapNotNull { RnValue.numberOrNull(it) }
                when (numbers.size) {
                    1 -> {
                        listOf(RnStyleEntry(prefix, RnFormat.number(numbers[0])))
                    }

                    2 -> {
                        listOf(
                            RnStyleEntry(prefix + "Vertical", RnFormat.number(numbers[0])),
                            RnStyleEntry(prefix + "Horizontal", RnFormat.number(numbers[1])),
                        )
                    }

                    4 -> {
                        listOf(
                            RnStyleEntry(prefix + "Top", RnFormat.number(numbers[0])),
                            RnStyleEntry(prefix + "Right", RnFormat.number(numbers[1])),
                            RnStyleEntry(prefix + "Bottom", RnFormat.number(numbers[2])),
                            RnStyleEntry(prefix + "Left", RnFormat.number(numbers[3])),
                        )
                    }

                    else -> {
                        emptyList()
                    }
                }
            }

            is MtValue.MapValue -> {
                val sides = listOf("top", "right", "bottom", "left", "horizontal", "vertical", "all")
                sides.mapNotNull { side ->
                    val sideValue = value.entries[side] ?: return@mapNotNull null
                    val expr = RnValue.dimensionExpr(sideValue, params) ?: return@mapNotNull null
                    val key =
                        if (side == "all") {
                            prefix
                        } else {
                            prefix + side.replaceFirstChar { it.uppercase() }
                        }
                    RnStyleEntry(key, expr)
                }
            }

            is MtValue.TokenRef -> {
                listOf(RnStyleEntry(prefix, RnValue.tokenExpr(value.name)))
            }

            is MtValue.Binding -> {
                listOf(
                    RnStyleEntry(prefix, RnValue.bindingExpr(value.path, params)),
                )
            }

            else -> {
                emptyList()
            }
        }
    }

    /** Corner radius entries, uniform or per corner. */
    fun radiusEntries(
        value: MtValue?,
        params: Set<String>,
    ): List<RnStyleEntry> {
        return when (value) {
            is MtValue.Number -> {
                listOf(
                    RnStyleEntry("borderRadius", RnFormat.number(value.value)),
                )
            }

            is MtValue.ListValue -> {
                val numbers = value.items.mapNotNull { RnValue.numberOrNull(it) }
                val corners =
                    listOf(
                        "borderTopLeftRadius",
                        "borderTopRightRadius",
                        "borderBottomRightRadius",
                        "borderBottomLeftRadius",
                    )
                numbers.mapIndexedNotNull { index, number ->
                    corners.getOrNull(index)?.let { RnStyleEntry(it, RnFormat.number(number)) }
                }
            }

            is MtValue.MapValue -> {
                val corners =
                    mapOf(
                        "topLeft" to "borderTopLeftRadius",
                        "topRight" to "borderTopRightRadius",
                        "bottomRight" to "borderBottomRightRadius",
                        "bottomLeft" to "borderBottomLeftRadius",
                        "all" to "borderRadius",
                    )
                corners.entries.mapNotNull { entry ->
                    val cornerValue = value.entries[entry.key] ?: return@mapNotNull null
                    val expr =
                        RnValue.dimensionExpr(cornerValue, params)
                            ?: return@mapNotNull null
                    RnStyleEntry(entry.value, expr)
                }
            }

            is MtValue.TokenRef -> {
                listOf(
                    RnStyleEntry("borderRadius", RnValue.tokenExpr(value.name)),
                )
            }

            else -> {
                emptyList()
            }
        }
    }

    /** Shadow entries approximating an elevation value on both platforms. */
    fun elevationEntries(elevation: Double): List<RnStyleEntry> {
        if (elevation <= 0.0) return emptyList()
        val offsetY = RnFormat.number(elevation / 2.0)
        val opacity = RnFormat.number(minOf(0.35, 0.08 + elevation * 0.02))
        val radius = RnFormat.number(elevation * 0.9)
        return listOf(
            RnStyleEntry("elevation", RnFormat.number(elevation)),
            RnStyleEntry("shadowColor", "'#000000'"),
            RnStyleEntry("shadowOffset", "{ width: 0, height: $offsetY }"),
            RnStyleEntry("shadowOpacity", opacity),
            RnStyleEntry("shadowRadius", radius),
        )
    }

    /** Font weight expression from a number or name prop. */
    fun fontWeightExpr(value: MtValue?): String? =
        when (value) {
            is MtValue.Number -> {
                RnFormat.stringLiteral(
                    RnFormat.number(value.value).let { if (it.length == 1) it + "00" else it },
                )
            }

            is MtValue.Text -> {
                val lower =
                    value.value
                        .trim()
                        .lowercase()
                        .replace(" ", "")
                        .replace("-", "")
                fontWeightValues[lower]?.let { RnFormat.stringLiteral(it) }
                    ?: value.value
                        .trim()
                        .toIntOrNull()
                        ?.let { RnFormat.stringLiteral(it.toString()) }
            }

            is MtValue.TokenRef -> {
                RnValue.tokenExpr(value.name)
            }

            is MtValue.Binding -> {
                RnValue.bindingExpr(value.path)
            }

            else -> {
                null
            }
        }

    /** Transform entries from rotate and scale props. */
    fun transformEntries(node: MtNode): List<RnStyleEntry> {
        val parts = mutableListOf<String>()
        RnValue.numberOrNull(node.prop("rotate"))?.let {
            parts += "{ rotate: '" + RnFormat.number(it) + "deg' }"
        }
        RnValue.numberOrNull(node.prop("scale"))?.let {
            parts += "{ scale: " + RnFormat.number(it) + " }"
        }
        RnValue.numberOrNull(node.prop("scaleX"))?.let {
            parts += "{ scaleX: " + RnFormat.number(it) + " }"
        }
        RnValue.numberOrNull(node.prop("scaleY"))?.let {
            parts += "{ scaleY: " + RnFormat.number(it) + " }"
        }
        RnValue.numberOrNull(node.prop("translateX"))?.let {
            parts += "{ translateX: " + RnFormat.number(it) + " }"
        }
        RnValue.numberOrNull(node.prop("translateY"))?.let {
            parts += "{ translateY: " + RnFormat.number(it) + " }"
        }
        if (parts.isEmpty()) return emptyList()
        return listOf(RnStyleEntry("transform", "[" + parts.joinToString(", ") + "]"))
    }

    /** Position entries for absolutely positioned children of a Box. */
    fun positionEntries(node: MtNode): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        val position = RnValue.nodeText(node, "position")
        if (position == "absolute" || position == "relative") {
            entries += RnStyleEntry("position", RnFormat.stringLiteral(position))
        }
        for (side in listOf("top", "right", "bottom", "left")) {
            val offset = RnValue.numberOrNull(node.prop(side))
            if (offset != null && position == "absolute") {
                entries += RnStyleEntry(side, RnFormat.number(offset))
            }
        }
        RnValue.numberOrNull(node.prop("zIndex"))?.let {
            entries += RnStyleEntry("zIndex", RnFormat.number(it))
        }
        return entries
    }

    /** Size entries from width, height and fill props. */
    fun sizeEntries(
        node: MtNode,
        params: Set<String>,
    ): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        RnValue.dimensionExpr(node.prop("width"), params)?.let {
            entries += RnStyleEntry("width", it)
        }
        RnValue.dimensionExpr(node.prop("height"), params)?.let {
            entries += RnStyleEntry("height", it)
        }
        RnValue.dimensionExpr(node.prop("minWidth"), params)?.let {
            entries += RnStyleEntry("minWidth", it)
        }
        RnValue.dimensionExpr(node.prop("maxWidth"), params)?.let {
            entries += RnStyleEntry("maxWidth", it)
        }
        RnValue.dimensionExpr(node.prop("minHeight"), params)?.let {
            entries += RnStyleEntry("minHeight", it)
        }
        RnValue.dimensionExpr(node.prop("maxHeight"), params)?.let {
            entries += RnStyleEntry("maxHeight", it)
        }
        if (RnValue.nodeBool(node, "fillMaxWidth", false) && node.prop("width") == null) {
            entries += RnStyleEntry("alignSelf", "'stretch'")
            entries += RnStyleEntry("width", "'100%'")
        }
        if (RnValue.nodeBool(node, "fillMaxHeight", false) && node.prop("height") == null) {
            entries += RnStyleEntry("flex", "1")
        }
        RnValue.numberOrNull(node.prop("flex"))?.let {
            entries += RnStyleEntry("flex", RnFormat.number(it))
        }
        RnValue.numberOrNull(node.prop("aspectRatio"))?.let {
            entries += RnStyleEntry("aspectRatio", RnFormat.number(it))
        }
        return entries
    }

    /** Typography entries for text-bearing nodes. */
    fun typographyEntries(
        node: MtNode,
        params: Set<String>,
    ): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        RnValue.dimensionExpr(node.prop("fontSize"), params)?.let {
            entries += RnStyleEntry("fontSize", it)
        }
        fontWeightExpr(node.prop("fontWeight"))?.let {
            entries += RnStyleEntry("fontWeight", it)
        }
        val fontStyle = RnValue.nodeText(node, "fontStyle")
        if (fontStyle == "italic" || fontStyle == "normal") {
            entries += RnStyleEntry("fontStyle", RnFormat.stringLiteral(fontStyle))
        }
        val fontFamily = RnValue.nodeText(node, "fontFamily")
        if (fontFamily.isNotEmpty()) {
            entries += RnStyleEntry("fontFamily", RnFormat.stringLiteral(fontFamily))
        }
        RnValue.numberOrNull(node.prop("lineHeight"))?.let {
            entries += RnStyleEntry("lineHeight", RnFormat.number(it))
        }
        RnValue.numberOrNull(node.prop("letterSpacing"))?.let {
            entries += RnStyleEntry("letterSpacing", RnFormat.number(it))
        }
        val align =
            RnValue
                .nodeText(node, "textAlign", "alignment")
                .lowercase()
        if (node.kind == "Text" && align in textAlignValues) {
            entries += RnStyleEntry("textAlign", RnFormat.stringLiteral(align))
        }
        val decoration = RnValue.nodeText(node, "textDecoration")
        if (decoration in setOf("underline", "line-through", "none")) {
            entries += RnStyleEntry("textDecorationLine", RnFormat.stringLiteral(decoration))
        }
        return entries
    }

    /** Color and border entries. */
    fun paintEntries(
        node: MtNode,
        params: Set<String>,
    ): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        RnValue.colorExpr(RnValue.firstProp(node, "background", "backgroundColor"), params)?.let {
            entries += RnStyleEntry("backgroundColor", it)
        }
        if (node.kind in setOf("Text", "Button", "Chip", "ListItem", "TextField")) {
            RnValue.colorExpr(node.prop("color"), params)?.let {
                entries += RnStyleEntry("color", it)
            }
        }
        RnValue.numberOrNull(node.prop("borderWidth"))?.let {
            entries += RnStyleEntry("borderWidth", RnFormat.number(it))
        }
        RnValue.colorExpr(node.prop("borderColor"), params)?.let {
            entries += RnStyleEntry("borderColor", it)
        }
        val borderStyle = RnValue.nodeText(node, "borderStyle")
        if (borderStyle in setOf("solid", "dotted", "dashed")) {
            entries += RnStyleEntry("borderStyle", RnFormat.stringLiteral(borderStyle))
        }
        RnValue.numberOrNull(node.prop("opacity"))?.let {
            entries += RnStyleEntry("opacity", RnFormat.number(it.coerceIn(0.0, 1.0)))
        }
        val overflow = RnValue.nodeText(node, "overflow")
        if (overflow in setOf("hidden", "visible", "scroll")) {
            entries +=
                RnStyleEntry(
                    "overflow",
                    RnFormat.stringLiteral(if (overflow == "scroll") "hidden" else overflow),
                )
        }
        return entries
    }

    /** Layout entries: direction, alignment, arrangement, gap and wrap. */
    fun layoutEntries(
        node: MtNode,
        params: Set<String>,
    ): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        flexDirection(node)?.let {
            entries += RnStyleEntry("flexDirection", RnFormat.stringLiteral(it))
        }
        if (node.kind == "Grid") {
            entries += RnStyleEntry("flexWrap", "'wrap'")
        }
        if (RnValue.nodeBool(node, "wrap", false)) {
            entries += RnStyleEntry("flexWrap", "'wrap'")
        }
        val alignment =
            RnValue
                .nodeText(node, "alignment")
                .lowercase()
                .replace(" ", "")
                .replace("_", "")
        alignItemsValues[alignment]?.let {
            if (node.kind != "Text") {
                entries += RnStyleEntry("alignItems", RnFormat.stringLiteral(it))
            }
        }
        val arrangement =
            RnValue
                .nodeText(node, "arrangement")
                .lowercase()
                .replace(" ", "")
                .replace("_", "")
        justifyContentValues[arrangement]?.let {
            entries += RnStyleEntry("justifyContent", RnFormat.stringLiteral(it))
        }
        val gap = RnValue.firstProp(node, "gap", "spacing")
        if (gap != null) {
            RnValue.dimensionExpr(gap, params)?.let {
                entries += RnStyleEntry("gap", it)
            }
        } else {
            defaultGap(node)?.let { entries += RnStyleEntry("gap", RnFormat.number(it)) }
        }
        val alignSelf = RnValue.nodeText(node, "alignSelf").lowercase()
        alignItemsValues[alignSelf]?.let {
            entries += RnStyleEntry("alignSelf", RnFormat.stringLiteral(it))
        }
        return entries
    }

    /** Kind-specific default entries that make primitives look right. */
    fun kindDefaultEntries(node: MtNode): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        when (node.kind) {
            "Button" -> {
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("justifyContent", "'center'")
                if (node.prop("padding") == null) {
                    entries += RnStyleEntry("paddingVertical", "12")
                    entries += RnStyleEntry("paddingHorizontal", "16")
                }
                if (node.prop("cornerRadius") == null) {
                    entries += RnStyleEntry("borderRadius", "8")
                }
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.primary")
                }
            }

            "Chip" -> {
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("paddingVertical", "6")
                entries += RnStyleEntry("paddingHorizontal", "12")
                entries += RnStyleEntry("borderRadius", "999")
                entries += RnStyleEntry("alignSelf", "'flex-start'")
            }

            "Fab" -> {
                entries += RnStyleEntry("position", "'absolute'")
                entries += RnStyleEntry("right", "16")
                entries += RnStyleEntry("bottom", "16")
                entries += RnStyleEntry("width", "56")
                entries += RnStyleEntry("height", "56")
                entries += RnStyleEntry("borderRadius", "28")
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("justifyContent", "'center'")
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.primary")
                }
            }

            "Card" -> {
                if (node.prop("padding") == null) entries += RnStyleEntry("padding", "16")
                if (node.prop("cornerRadius") == null) {
                    entries += RnStyleEntry("borderRadius", "12")
                }
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.surface")
                }
            }

            "Avatar" -> {
                val size = RnValue.nodeNumber(node, "size", 40.0)
                if (node.prop("width") == null) {
                    entries += RnStyleEntry("width", RnFormat.number(size))
                }
                if (node.prop("height") == null) {
                    entries += RnStyleEntry("height", RnFormat.number(size))
                }
                entries += RnStyleEntry("borderRadius", RnFormat.number(size / 2.0))
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("justifyContent", "'center'")
                entries += RnStyleEntry("overflow", "'hidden'")
            }

            "Badge" -> {
                entries += RnStyleEntry("paddingHorizontal", "6")
                entries += RnStyleEntry("paddingVertical", "2")
                entries += RnStyleEntry("borderRadius", "999")
                entries += RnStyleEntry("alignSelf", "'flex-start'")
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.error")
                }
            }

            "Divider" -> {
                val vertical = RnValue.nodeBool(node, "vertical", false)
                val thickness = RnValue.nodeNumber(node, "thickness", 1.0)
                if (vertical) {
                    entries += RnStyleEntry("width", RnFormat.number(thickness))
                    entries += RnStyleEntry("alignSelf", "'stretch'")
                } else {
                    entries += RnStyleEntry("height", RnFormat.number(thickness))
                    entries += RnStyleEntry("alignSelf", "'stretch'")
                }
                if (node.prop("background") == null && node.prop("color") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.outline")
                }
            }

            "Spacer" -> {
                val size = RnValue.firstProp(node, "size", "width", "height")
                val amount = RnValue.numberOrNull(size) ?: 8.0
                if (RnValue.nodeBool(node, "fill", false)) {
                    entries += RnStyleEntry("flex", "1")
                } else {
                    entries += RnStyleEntry("width", RnFormat.number(amount))
                    entries += RnStyleEntry("height", RnFormat.number(amount))
                }
            }

            "TopBar" -> {
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("paddingHorizontal", "16")
                entries += RnStyleEntry("minHeight", "56")
                entries += RnStyleEntry("gap", "12")
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.surface")
                }
            }

            "BottomBar" -> {
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("justifyContent", "'space-around'")
                entries += RnStyleEntry("minHeight", "64")
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.surface")
                }
            }

            "ListItem" -> {
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("paddingVertical", "12")
                entries += RnStyleEntry("paddingHorizontal", "16")
                entries += RnStyleEntry("gap", "12")
                entries += RnStyleEntry("minHeight", "56")
            }

            "TextField" -> {
                entries += RnStyleEntry("borderWidth", "1")
                entries += RnStyleEntry("borderColor", "theme.colors.outline")
                entries += RnStyleEntry("borderRadius", "8")
                entries += RnStyleEntry("paddingHorizontal", "12")
                entries += RnStyleEntry("paddingVertical", "10")
                entries += RnStyleEntry("minHeight", "48")
            }

            "Progress" -> {
                entries += RnStyleEntry("height", "4")
                entries += RnStyleEntry("borderRadius", "2")
                entries += RnStyleEntry("overflow", "'hidden'")
                entries += RnStyleEntry("backgroundColor", "theme.colors.surfaceVariant")
            }

            "Image" -> {
                if (node.prop("width") == null && node.prop("height") == null) {
                    entries += RnStyleEntry("width", "'100%'")
                    entries += RnStyleEntry("aspectRatio", "1.7778")
                }
            }

            "Scaffold" -> {
                entries += RnStyleEntry("flex", "1")
                if (node.prop("background") == null) {
                    entries += RnStyleEntry("backgroundColor", "theme.colors.background")
                }
            }

            "Dialog" -> {
                entries += RnStyleEntry("flex", "1")
                entries += RnStyleEntry("alignItems", "'center'")
                entries += RnStyleEntry("justifyContent", "'center'")
                entries += RnStyleEntry("backgroundColor", "'rgba(0, 0, 0, 0.45)'")
                entries += RnStyleEntry("padding", "24")
            }
        }
        return entries
    }

    /** Full ordered entry list for a node, later entries winning. */
    fun entriesFor(
        node: MtNode,
        params: Set<String> = emptySet(),
    ): List<RnStyleEntry> {
        val merged = LinkedHashMap<String, String>()

        fun merge(entries: List<RnStyleEntry>) {
            for (entry in entries) merged[entry.key] = entry.expression
        }
        merge(kindDefaultEntries(node))
        merge(layoutEntries(node, params))
        merge(spacingEntries("padding", node.prop("padding"), params))
        merge(spacingEntries("margin", node.prop("margin"), params))
        merge(sizeEntries(node, params))
        merge(paintEntries(node, params))
        merge(typographyEntries(node, params))
        merge(radiusEntries(node.prop("cornerRadius"), params))
        val elevation = RnValue.numberOrNull(node.prop("elevation"))
        if (elevation != null) {
            merge(elevationEntries(elevation))
        } else if (node.kind == "Card") {
            merge(elevationEntries(2.0))
        } else if (node.kind == "Fab") {
            merge(elevationEntries(6.0))
        }
        merge(positionEntries(node))
        merge(transformEntries(node))
        if (RnValue.boolOrNull(node.prop("visible")) == false) {
            merged["display"] = "'none'"
        }
        if (RnValue.boolOrNull(node.prop("enabled")) == false) {
            merged["opacity"] = "0.5"
        }
        return merged.entries.map { RnStyleEntry(it.key, it.value) }
    }

    /** Label text style entries paired with a control style. */
    fun labelEntries(
        node: MtNode,
        params: Set<String>,
    ): List<RnStyleEntry> {
        val entries = mutableListOf<RnStyleEntry>()
        val color = RnValue.colorExpr(node.prop("color"), params)
        entries += RnStyleEntry("color", color ?: "theme.colors.onSurface")
        RnValue.dimensionExpr(node.prop("fontSize"), params)?.let {
            entries += RnStyleEntry("fontSize", it)
        }
        fontWeightExpr(node.prop("fontWeight"))?.let {
            entries += RnStyleEntry("fontWeight", it)
        }
        when (node.kind) {
            "Button", "Fab" -> {
                entries += RnStyleEntry("color", "theme.colors.onPrimary")
            }

            "Badge" -> {
                entries += RnStyleEntry("color", "theme.colors.onError")
                entries += RnStyleEntry("fontSize", "11")
                entries += RnStyleEntry("fontWeight", "'600'")
            }

            "Chip" -> {
                entries += RnStyleEntry("fontSize", "13")
            }
        }
        val merged = LinkedHashMap<String, String>()
        for (entry in entries) merged[entry.key] = entry.expression
        return merged.entries.map { RnStyleEntry(it.key, it.value) }
    }
}

/**
 * Registry of StyleSheet entries for one generated file.
 *
 * Registering the same entry list twice returns the first key, which
 * keeps repeated rows and chips from bloating the stylesheet.
 */
internal class RnStyleRegistry {
    private val styles: LinkedHashMap<String, List<RnStyleEntry>> = linkedMapOf()
    private val names: RnNameRegistry = RnNameRegistry()

    /** Registers a node's style and returns its key, or null when empty. */
    fun register(
        node: MtNode,
        params: Set<String> = emptySet(),
    ): String? {
        val entries = RnStyle.entriesFor(node, params)
        if (entries.isEmpty()) return null
        return registerNamed(RnNames.styleKey(node.id.value, node.kind), entries)
    }

    /** Registers an auxiliary style such as a label or grid cell. */
    fun registerAux(
        node: MtNode,
        suffix: String,
        entries: List<RnStyleEntry>,
    ): String? {
        if (entries.isEmpty()) return null
        val preferred = RnNames.styleKey(node.id.value, node.kind) + RnNames.pascal(suffix)
        return registerNamed(preferred, entries)
    }

    /** Registers entries under a preferred name with deduplication. */
    fun registerNamed(
        preferred: String,
        entries: List<RnStyleEntry>,
    ): String {
        for ((key, existing) in styles) {
            if (existing == entries) return key
        }
        val key = names.claim(preferred)
        styles[key] = entries
        return key
    }

    /** Style expression referencing a registered key. */
    fun expr(key: String?): String? = key?.let { "styles.$it" }

    /** Number of registered styles. */
    fun size(): Int = styles.size

    /** True when no styles were registered. */
    fun isEmpty(): Boolean = styles.isEmpty()

    /** Renders the StyleSheet.create declaration. */
    fun render(): String {
        if (styles.isEmpty()) return ""
        val builder = StringBuilder()
        builder.append("const styles = StyleSheet.create({")
        for ((key, entries) in styles) {
            builder.append("\n  ").append(key).append(": {")
            for (entry in entries) {
                builder
                    .append("\n    ")
                    .append(entry.key)
                    .append(": ")
                    .append(entry.expression)
                    .append(",")
            }
            builder.append("\n  },")
        }
        builder.append("\n});")
        return builder.toString()
    }
}
