package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * CSS module generation for React web.
 *
 * Each node gets a scoped class built from layout, spacing, sizing,
 * typography, paint, radius, shadow and transform props. Interactive
 * classes gain focus-visible and hover rules, grids and rows gain
 * responsive breakpoints, and motion respects prefers-reduced-motion.
 */
internal data class RwCssDecl(
    val property: String,
    val value: String,
)

internal object RwCss {
    /** Alignment values mapped to align-items. */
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

    /** Arrangement values mapped to justify-content. */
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
        )

    /** Font weight names mapped to numeric weights. */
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

    /** Kinds rendered as flex containers. */
    val flexKinds: Set<String> =
        setOf(
            "Column",
            "Row",
            "Box",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Scaffold",
            "Dialog",
            "Avatar",
            "Badge",
            "Button",
            "Fab",
        )

    /** Flex direction for a kind. */
    fun flexDirection(node: MtNode): String =
        when (node.kind) {
            "Row", "TopBar", "BottomBar", "Tabs", "ListItem", "Chip", "Button" -> "row"
            else -> "column"
        }

    /** Spacing declarations for padding or margin. */
    fun spacingDecls(
        property: String,
        value: MtValue?,
    ): List<RwCssDecl> =
        when (value) {
            is MtValue.Number -> {
                listOf(RwCssDecl(property, RwFormat.px(value.value)))
            }

            is MtValue.ListValue -> {
                val numbers = value.items.mapNotNull { RwValue.numberOrNull(it) }
                when (numbers.size) {
                    1 -> {
                        listOf(RwCssDecl(property, RwFormat.px(numbers[0])))
                    }

                    2 -> {
                        listOf(
                            RwCssDecl(
                                property,
                                RwFormat.px(numbers[0]) + " " + RwFormat.px(numbers[1]),
                            ),
                        )
                    }

                    4 -> {
                        listOf(
                            RwCssDecl(
                                property,
                                numbers.joinToString(" ") { RwFormat.px(it) },
                            ),
                        )
                    }

                    else -> {
                        emptyList()
                    }
                }
            }

            is MtValue.MapValue -> {
                val sides = listOf("top", "right", "bottom", "left")
                val decls = mutableListOf<RwCssDecl>()
                value.entries["all"]?.let { all ->
                    RwValue.dimensionCss(all)?.let { decls += RwCssDecl(property, it) }
                }
                value.entries["horizontal"]?.let { horizontal ->
                    RwValue.dimensionCss(horizontal)?.let {
                        decls += RwCssDecl(property + "-left", it)
                        decls += RwCssDecl(property + "-right", it)
                    }
                }
                value.entries["vertical"]?.let { vertical ->
                    RwValue.dimensionCss(vertical)?.let {
                        decls += RwCssDecl(property + "-top", it)
                        decls += RwCssDecl(property + "-bottom", it)
                    }
                }
                for (side in sides) {
                    val sideValue = value.entries[side] ?: continue
                    RwValue.dimensionCss(sideValue)?.let {
                        decls += RwCssDecl(property + "-" + side, it)
                    }
                }
                decls
            }

            is MtValue.TokenRef -> {
                listOf(
                    RwCssDecl(property, RwValue.tokenCss(value.name)),
                )
            }

            else -> {
                emptyList()
            }
        }

    /** Border radius declarations. */
    fun radiusDecls(value: MtValue?): List<RwCssDecl> {
        return when (value) {
            is MtValue.Number -> {
                listOf(
                    RwCssDecl("border-radius", RwFormat.px(value.value)),
                )
            }

            is MtValue.ListValue -> {
                val numbers = value.items.mapNotNull { RwValue.numberOrNull(it) }
                if (numbers.isEmpty()) {
                    emptyList()
                } else {
                    listOf(
                        RwCssDecl(
                            "border-radius",
                            numbers.joinToString(" ") { RwFormat.px(it) },
                        ),
                    )
                }
            }

            is MtValue.MapValue -> {
                val corners =
                    mapOf(
                        "topLeft" to "border-top-left-radius",
                        "topRight" to "border-top-right-radius",
                        "bottomRight" to "border-bottom-right-radius",
                        "bottomLeft" to "border-bottom-left-radius",
                        "all" to "border-radius",
                    )
                corners.entries.mapNotNull { entry ->
                    val corner = value.entries[entry.key] ?: return@mapNotNull null
                    RwValue.dimensionCss(corner)?.let { RwCssDecl(entry.value, it) }
                }
            }

            is MtValue.TokenRef -> {
                listOf(
                    RwCssDecl("border-radius", RwValue.tokenCss(value.name)),
                )
            }

            else -> {
                emptyList()
            }
        }
    }

    /** Box shadow approximating an elevation step. */
    fun elevationDecl(elevation: Double): RwCssDecl? {
        if (elevation <= 0.0) return null
        val y = RwFormat.px(elevation / 2.0)
        val blur = RwFormat.px(elevation * 1.5)
        val alpha = RwFormat.number(minOf(0.35, 0.1 + elevation * 0.02))
        return RwCssDecl(
            "box-shadow",
            "0 $y $blur rgb(0 0 0 / $alpha)",
        )
    }

    /** Font weight CSS value. */
    fun fontWeightCss(value: MtValue?): String? =
        when (value) {
            is MtValue.Number -> {
                RwFormat.number(
                    if (value.value < 10.0) value.value * 100.0 else value.value,
                )
            }

            is MtValue.Text -> {
                val lower =
                    value.value
                        .trim()
                        .lowercase()
                        .replace(" ", "")
                        .replace("-", "")
                fontWeightValues[lower] ?: value.value
                    .trim()
                    .toIntOrNull()
                    ?.toString()
            }

            is MtValue.TokenRef -> {
                RwValue.tokenCss(value.name)
            }

            else -> {
                null
            }
        }

    /** Layout declarations. */
    fun layoutDecls(node: MtNode): List<RwCssDecl> {
        val decls = mutableListOf<RwCssDecl>()
        when (node.kind) {
            "Grid" -> {
                val columns =
                    RwValue
                        .nodeNumber(node, "columns", 2.0)
                        .toInt()
                        .coerceIn(1, 12)
                decls += RwCssDecl("display", "grid")
                decls +=
                    RwCssDecl(
                        "grid-template-columns",
                        "repeat($columns, minmax(0, 1fr))",
                    )
            }

            in flexKinds -> {
                decls += RwCssDecl("display", "flex")
                decls += RwCssDecl("flex-direction", flexDirection(node))
            }

            "Scroll" -> {
                val horizontal = RwValue.nodeBool(node, "horizontal", false)
                decls += RwCssDecl("display", "flex")
                decls +=
                    RwCssDecl(
                        "flex-direction",
                        if (horizontal) "row" else "column",
                    )
                decls +=
                    RwCssDecl(
                        if (horizontal) "overflow-x" else "overflow-y",
                        "auto",
                    )
            }
        }
        if (RwValue.nodeBool(node, "wrap", false)) {
            decls += RwCssDecl("flex-wrap", "wrap")
        }
        val alignment =
            RwValue
                .nodeText(node, "alignment")
                .lowercase()
                .replace(" ", "")
                .replace("_", "")
        alignItemsValues[alignment]?.let {
            if (node.kind != "Text") decls += RwCssDecl("align-items", it)
        }
        val arrangement =
            RwValue
                .nodeText(node, "arrangement")
                .lowercase()
                .replace(" ", "")
                .replace("_", "")
        justifyContentValues[arrangement]?.let {
            decls += RwCssDecl("justify-content", it)
        }
        RwValue.dimensionCss(RwValue.firstProp(node, "gap", "spacing"))?.let {
            decls += RwCssDecl("gap", it)
        }
        val alignSelf = RwValue.nodeText(node, "alignSelf").lowercase()
        alignItemsValues[alignSelf]?.let { decls += RwCssDecl("align-self", it) }
        return decls
    }

    /** Size declarations. */
    fun sizeDecls(node: MtNode): List<RwCssDecl> {
        val decls = mutableListOf<RwCssDecl>()
        RwValue.dimensionCss(node.prop("width"))?.let { decls += RwCssDecl("width", it) }
        RwValue.dimensionCss(node.prop("height"))?.let { decls += RwCssDecl("height", it) }
        RwValue.dimensionCss(node.prop("minWidth"))?.let {
            decls += RwCssDecl("min-width", it)
        }
        RwValue.dimensionCss(node.prop("maxWidth"))?.let {
            decls += RwCssDecl("max-width", it)
        }
        RwValue.dimensionCss(node.prop("minHeight"))?.let {
            decls += RwCssDecl("min-height", it)
        }
        RwValue.dimensionCss(node.prop("maxHeight"))?.let {
            decls += RwCssDecl("max-height", it)
        }
        if (RwValue.nodeBool(node, "fillMaxWidth", false) && node.prop("width") == null) {
            decls += RwCssDecl("width", "100%")
        }
        if (RwValue.nodeBool(node, "fillMaxHeight", false) && node.prop("height") == null) {
            decls += RwCssDecl("flex", "1 1 auto")
            decls += RwCssDecl("min-height", "0")
        }
        RwValue.numberOrNull(node.prop("flex"))?.let {
            decls += RwCssDecl("flex", RwFormat.number(it) + " 1 0%")
        }
        RwValue.numberOrNull(node.prop("aspectRatio"))?.let {
            decls += RwCssDecl("aspect-ratio", RwFormat.number(it))
        }
        return decls
    }

    /** Typography declarations. */
    fun typographyDecls(node: MtNode): List<RwCssDecl> {
        val decls = mutableListOf<RwCssDecl>()
        RwValue.dimensionCss(node.prop("fontSize"))?.let {
            decls += RwCssDecl("font-size", it)
        }
        fontWeightCss(node.prop("fontWeight"))?.let {
            decls += RwCssDecl("font-weight", it)
        }
        val fontStyle = RwValue.nodeText(node, "fontStyle")
        if (fontStyle == "italic" || fontStyle == "normal") {
            decls += RwCssDecl("font-style", fontStyle)
        }
        val fontFamily = RwValue.nodeText(node, "fontFamily")
        if (fontFamily.isNotEmpty()) {
            decls += RwCssDecl("font-family", fontFamily)
        }
        val lineHeight = RwValue.numberOrNull(node.prop("lineHeight"))
        if (lineHeight != null) {
            val fontSize = RwValue.numberOrNull(node.prop("fontSize"))
            val value =
                if (fontSize != null && fontSize > 0.0) {
                    RwFormat.number(lineHeight / fontSize)
                } else {
                    RwFormat.px(lineHeight)
                }
            decls += RwCssDecl("line-height", value)
        }
        RwValue.numberOrNull(node.prop("letterSpacing"))?.let {
            decls += RwCssDecl("letter-spacing", RwFormat.px(it))
        }
        val align = RwValue.nodeText(node, "textAlign", "alignment").lowercase()
        if (node.kind == "Text" && align in setOf("left", "center", "right", "justify")) {
            decls += RwCssDecl("text-align", align)
        }
        val decoration = RwValue.nodeText(node, "textDecoration")
        if (decoration in setOf("underline", "line-through", "none")) {
            decls += RwCssDecl("text-decoration", decoration)
        }
        val maxLines =
            RwValue.numberOrNull(
                RwValue.firstProp(node, "maxLines", "numberOfLines"),
            )
        if (maxLines != null && node.kind == "Text") {
            decls += RwCssDecl("display", "-webkit-box")
            decls += RwCssDecl("-webkit-line-clamp", RwFormat.number(maxLines.toInt().toDouble()))
            decls += RwCssDecl("-webkit-box-orient", "vertical")
            decls += RwCssDecl("overflow", "hidden")
        }
        return decls
    }

    /** Paint, border and effect declarations. */
    fun paintDecls(node: MtNode): List<RwCssDecl> {
        val decls = mutableListOf<RwCssDecl>()
        RwValue.colorCss(RwValue.firstProp(node, "background", "backgroundColor"))?.let {
            decls += RwCssDecl("background-color", it)
        }
        if (node.kind in setOf("Text", "Button", "Chip", "ListItem", "TextField", "Icon")) {
            RwValue.colorCss(node.prop("color"))?.let { decls += RwCssDecl("color", it) }
        }
        val borderWidth = RwValue.numberOrNull(node.prop("borderWidth"))
        val borderColor = RwValue.colorCss(node.prop("borderColor"))
        if (borderWidth != null || borderColor != null) {
            val width = RwFormat.px(borderWidth ?: 1.0)
            val style =
                RwValue
                    .nodeText(node, "borderStyle")
                    .takeIf { it in setOf("solid", "dotted", "dashed") } ?: "solid"
            decls +=
                RwCssDecl(
                    "border",
                    width + " " + style + " " + (borderColor ?: "var(--outline)"),
                )
        }
        RwValue.numberOrNull(node.prop("opacity"))?.let {
            decls += RwCssDecl("opacity", RwFormat.number(it.coerceIn(0.0, 1.0)))
        }
        val overflow = RwValue.nodeText(node, "overflow")
        if (overflow in setOf("hidden", "visible", "auto", "scroll")) {
            decls += RwCssDecl("overflow", overflow)
        }
        val cursor = RwValue.nodeText(node, "cursor")
        if (cursor.isNotEmpty()) decls += RwCssDecl("cursor", cursor)
        return decls
    }

    /** Position and transform declarations. */
    fun positionDecls(node: MtNode): List<RwCssDecl> {
        val decls = mutableListOf<RwCssDecl>()
        val position = RwValue.nodeText(node, "position")
        if (position in setOf("absolute", "relative", "fixed", "sticky")) {
            decls += RwCssDecl("position", position)
        }
        if (position == "absolute" || position == "fixed" || position == "sticky") {
            for (side in listOf("top", "right", "bottom", "left")) {
                RwValue.dimensionCss(node.prop(side))?.let {
                    decls += RwCssDecl(side, it)
                }
            }
        }
        RwValue.numberOrNull(node.prop("zIndex"))?.let {
            decls += RwCssDecl("z-index", RwFormat.number(it.toInt().toDouble()))
        }
        val transforms = mutableListOf<String>()
        RwValue.numberOrNull(node.prop("rotate"))?.let {
            transforms += "rotate(" + RwFormat.number(it) + "deg)"
        }
        RwValue.numberOrNull(node.prop("scale"))?.let {
            transforms += "scale(" + RwFormat.number(it) + ")"
        }
        RwValue.numberOrNull(node.prop("translateX"))?.let {
            transforms += "translateX(" + RwFormat.px(it) + ")"
        }
        RwValue.numberOrNull(node.prop("translateY"))?.let {
            transforms += "translateY(" + RwFormat.px(it) + ")"
        }
        if (transforms.isNotEmpty()) {
            decls += RwCssDecl("transform", transforms.joinToString(" "))
        }
        return decls
    }

    /** Kind default declarations. */
    fun kindDefaultDecls(node: MtNode): List<RwCssDecl> {
        val decls = mutableListOf<RwCssDecl>()
        when (node.kind) {
            "Button" -> {
                decls += RwCssDecl("align-items", "center")
                decls += RwCssDecl("justify-content", "center")
                decls += RwCssDecl("gap", "8px")
                if (node.prop("padding") == null) decls += RwCssDecl("padding", "12px 16px")
                if (node.prop("cornerRadius") == null) decls += RwCssDecl("border-radius", "8px")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--primary)")
                }
                if (node.prop("color") == null) decls += RwCssDecl("color", "var(--on-primary)")
                decls += RwCssDecl("border", "none")
                decls += RwCssDecl("cursor", "pointer")
                decls += RwCssDecl("font", "inherit")
                decls += RwCssDecl("min-height", "44px")
            }

            "Chip" -> {
                decls += RwCssDecl("align-items", "center")
                decls += RwCssDecl("gap", "6px")
                decls += RwCssDecl("padding", "6px 12px")
                decls += RwCssDecl("border-radius", "999px")
                decls += RwCssDecl("border", "1px solid var(--outline)")
                decls += RwCssDecl("background-color", "var(--surface)")
                decls += RwCssDecl("color", "var(--on-surface)")
                decls += RwCssDecl("cursor", "pointer")
                decls += RwCssDecl("font", "inherit")
                decls += RwCssDecl("align-self", "flex-start")
            }

            "Fab" -> {
                decls += RwCssDecl("position", "fixed")
                decls += RwCssDecl("right", "16px")
                decls += RwCssDecl("bottom", "16px")
                decls += RwCssDecl("width", "56px")
                decls += RwCssDecl("height", "56px")
                decls += RwCssDecl("border-radius", "50%")
                decls += RwCssDecl("align-items", "center")
                decls += RwCssDecl("justify-content", "center")
                decls += RwCssDecl("border", "none")
                decls += RwCssDecl("cursor", "pointer")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--primary)")
                }
                if (node.prop("color") == null) decls += RwCssDecl("color", "var(--on-primary)")
                decls += RwCssDecl("z-index", "10")
            }

            "Card" -> {
                if (node.prop("padding") == null) decls += RwCssDecl("padding", "16px")
                if (node.prop("cornerRadius") == null) decls += RwCssDecl("border-radius", "12px")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--surface)")
                }
                decls += RwCssDecl("color", "var(--on-surface)")
            }

            "Avatar" -> {
                val size = RwValue.nodeNumber(node, "size", 40.0)
                decls += RwCssDecl("width", RwFormat.px(size))
                decls += RwCssDecl("height", RwFormat.px(size))
                decls += RwCssDecl("border-radius", "50%")
                decls += RwCssDecl("align-items", "center")
                decls += RwCssDecl("justify-content", "center")
                decls += RwCssDecl("overflow", "hidden")
                decls += RwCssDecl("background-color", "var(--primary)")
                decls += RwCssDecl("color", "var(--on-primary)")
                decls += RwCssDecl("font-weight", "600")
                decls += RwCssDecl("flex", "none")
            }

            "Badge" -> {
                decls += RwCssDecl("padding", "2px 6px")
                decls += RwCssDecl("border-radius", "999px")
                decls += RwCssDecl("align-self", "flex-start")
                decls += RwCssDecl("font-size", "11px")
                decls += RwCssDecl("font-weight", "600")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--error)")
                }
                decls += RwCssDecl("color", "var(--on-error)")
            }

            "Divider" -> {
                val vertical = RwValue.nodeBool(node, "vertical", false)
                val thickness = RwValue.nodeNumber(node, "thickness", 1.0)
                decls += RwCssDecl("border", "none")
                if (vertical) {
                    decls += RwCssDecl("width", RwFormat.px(thickness))
                    decls += RwCssDecl("align-self", "stretch")
                } else {
                    decls += RwCssDecl("height", RwFormat.px(thickness))
                    decls += RwCssDecl("width", "100%")
                }
                if (node.prop("background") == null && node.prop("color") == null) {
                    decls += RwCssDecl("background-color", "var(--outline-variant)")
                }
                decls += RwCssDecl("margin", "0")
            }

            "Spacer" -> {
                val amount =
                    RwValue.numberOrNull(
                        RwValue.firstProp(node, "size", "width", "height"),
                    ) ?: 8.0
                if (RwValue.nodeBool(node, "fill", false)) {
                    decls += RwCssDecl("flex", "1 1 auto")
                } else {
                    decls += RwCssDecl("width", RwFormat.px(amount))
                    decls += RwCssDecl("height", RwFormat.px(amount))
                    decls += RwCssDecl("flex", "none")
                }
            }

            "TopBar" -> {
                decls += RwCssDecl("align-items", "center")
                decls += RwCssDecl("gap", "12px")
                decls += RwCssDecl("padding", "0 16px")
                decls += RwCssDecl("min-height", "56px")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--surface)")
                }
                decls += RwCssDecl("color", "var(--on-surface)")
            }

            "BottomBar" -> {
                decls += RwCssDecl("align-items", "stretch")
                decls += RwCssDecl("justify-content", "space-around")
                decls += RwCssDecl("min-height", "64px")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--surface)")
                }
                decls += RwCssDecl("border-top", "1px solid var(--outline-variant)")
            }

            "List" -> {
                decls += RwCssDecl("list-style", "none")
                decls += RwCssDecl("margin", "0")
                decls += RwCssDecl("padding", "0")
            }

            "ListItem" -> {
                decls += RwCssDecl("align-items", "center")
                decls += RwCssDecl("gap", "12px")
                decls += RwCssDecl("padding", "12px 16px")
                decls += RwCssDecl("min-height", "56px")
            }

            "TextField" -> {
                decls += RwCssDecl("border", "1px solid var(--outline)")
                decls += RwCssDecl("border-radius", "8px")
                decls += RwCssDecl("padding", "10px 12px")
                decls += RwCssDecl("min-height", "48px")
                decls += RwCssDecl("font", "inherit")
                decls += RwCssDecl("background-color", "var(--surface)")
                decls += RwCssDecl("color", "var(--on-surface)")
                decls += RwCssDecl("width", "100%")
                decls += RwCssDecl("box-sizing", "border-box")
            }

            "Progress" -> {
                decls += RwCssDecl("width", "100%")
                decls += RwCssDecl("height", "4px")
                decls += RwCssDecl("accent-color", "var(--primary)")
            }

            "Image" -> {
                decls += RwCssDecl("max-width", "100%")
                decls += RwCssDecl("display", "block")
                val fit = RwValue.nodeText(node, "resizeMode", "contentScale").lowercase()
                decls +=
                    RwCssDecl(
                        "object-fit",
                        when (fit) {
                            "contain", "fit" -> "contain"
                            "stretch", "fillbounds" -> "fill"
                            "center" -> "none"
                            else -> "cover"
                        },
                    )
                if (node.prop("width") == null && node.prop("height") == null) {
                    decls += RwCssDecl("width", "100%")
                    decls += RwCssDecl("aspect-ratio", "16 / 9")
                }
            }

            "Scaffold" -> {
                decls += RwCssDecl("min-height", "100dvh")
                if (node.prop("background") == null) {
                    decls += RwCssDecl("background-color", "var(--background)")
                }
                decls += RwCssDecl("color", "var(--on-background)")
            }

            "Dialog" -> {
                decls += RwCssDecl("border", "none")
                decls += RwCssDecl("border-radius", "16px")
                decls += RwCssDecl("padding", "20px")
                decls += RwCssDecl("max-width", "min(420px, calc(100vw - 48px))")
                decls += RwCssDecl("background-color", "var(--surface)")
                decls += RwCssDecl("color", "var(--on-surface)")
            }

            "Text" -> {
                decls += RwCssDecl("margin", "0")
            }

            "Switch" -> {
                decls += RwCssDecl("width", "52px")
                decls += RwCssDecl("height", "32px")
                decls += RwCssDecl("border-radius", "999px")
                decls += RwCssDecl("border", "2px solid var(--outline)")
                decls += RwCssDecl("background-color", "var(--surface-variant)")
                decls += RwCssDecl("cursor", "pointer")
                decls += RwCssDecl("position", "relative")
                decls += RwCssDecl("flex", "none")
                decls += RwCssDecl("padding", "0")
            }

            "Checkbox" -> {
                decls += RwCssDecl("width", "20px")
                decls += RwCssDecl("height", "20px")
                decls += RwCssDecl("accent-color", "var(--primary)")
                decls += RwCssDecl("flex", "none")
            }

            "Slider" -> {
                decls += RwCssDecl("accent-color", "var(--primary)")
                decls += RwCssDecl("width", "100%")
            }

            "Icon" -> {
                val size = RwValue.nodeNumber(node, "size", 24.0)
                decls += RwCssDecl("font-size", RwFormat.px(size))
                decls += RwCssDecl("line-height", "1")
                decls += RwCssDecl("display", "inline-flex")
            }
        }
        return decls
    }

    /** Full declaration list for a node, later values winning. */
    fun declsFor(node: MtNode): List<RwCssDecl> {
        val merged = LinkedHashMap<String, String>()

        fun merge(decls: List<RwCssDecl>) {
            for (decl in decls) merged[decl.property] = decl.value
        }
        merge(kindDefaultDecls(node))
        merge(layoutDecls(node))
        merge(spacingDecls("padding", node.prop("padding")))
        merge(spacingDecls("margin", node.prop("margin")))
        merge(sizeDecls(node))
        merge(paintDecls(node))
        merge(typographyDecls(node))
        merge(radiusDecls(node.prop("cornerRadius")))
        val elevation = RwValue.numberOrNull(node.prop("elevation"))
        if (elevation != null) {
            elevationDecl(elevation)?.let { merge(listOf(it)) }
        } else if (node.kind == "Card") {
            elevationDecl(2.0)?.let { merge(listOf(it)) }
        } else if (node.kind == "Fab") {
            elevationDecl(6.0)?.let { merge(listOf(it)) }
        } else if (node.kind == "Dialog") {
            elevationDecl(12.0)?.let { merge(listOf(it)) }
        }
        merge(positionDecls(node))
        if (RwValue.boolOrNull(node.prop("visible")) == false) {
            merged["display"] = "none"
        }
        if (RwValue.boolOrNull(node.prop("enabled")) == false) {
            merged["opacity"] = "0.5"
            merged["pointer-events"] = "none"
        }
        return merged.entries.map { RwCssDecl(it.key, it.value) }
    }

    /** Interactive kinds receiving hover and focus rules. */
    val interactiveKinds: Set<String> =
        setOf(
            "Button",
            "Chip",
            "Fab",
            "Switch",
            "Checkbox",
            "Slider",
            "TextField",
            "ListItem",
            "Card",
        )

    /** Extra rules for one class: hover, focus, disabled, backdrop. */
    fun extraRules(
        node: MtNode,
        className: String,
    ): List<String> {
        val rules = mutableListOf<String>()
        if (node.kind in interactiveKinds) {
            rules += ".$className:focus-visible {\n" +
                "  outline: 2px solid var(--primary);\n" +
                "  outline-offset: 2px;\n}"
        }
        if (node.kind in setOf("Button", "Chip", "Fab")) {
            rules += ".$className:hover:not(:disabled) {\n" +
                "  filter: brightness(1.08);\n}"
            rules += ".$className:active:not(:disabled) {\n" +
                "  filter: brightness(0.94);\n}"
            rules += ".$className:disabled {\n" +
                "  opacity: 0.5;\n  cursor: not-allowed;\n}"
        }
        if (node.kind == "Switch") {
            rules += ".$className::after {\n" +
                "  content: '';\n  position: absolute;\n  top: 2px;\n" +
                "  left: 2px;\n  width: 24px;\n  height: 24px;\n" +
                "  border-radius: 50%;\n  background-color: var(--outline);\n" +
                "  transition: transform 160ms ease, background-color 160ms ease;\n}"
            rules += ".$className[aria-checked='true'] {\n" +
                "  background-color: var(--primary);\n" +
                "  border-color: var(--primary);\n}"
            rules += ".$className[aria-checked='true']::after {\n" +
                "  transform: translateX(20px);\n" +
                "  background-color: var(--on-primary);\n}"
        }
        if (node.kind == "Dialog") {
            rules += ".$className::backdrop {\n" +
                "  background-color: rgb(0 0 0 / 0.45);\n}"
        }
        if (node.kind == "TextField") {
            rules += ".$className::placeholder {\n" +
                "  color: var(--on-surface-variant);\n}"
            rules += ".$className:disabled {\n" +
                "  opacity: 0.5;\n  cursor: not-allowed;\n}"
        }
        if (node.kind == "Grid") {
            val columns =
                RwValue
                    .nodeNumber(node, "columns", 2.0)
                    .toInt()
                    .coerceIn(1, 12)
            if (columns > 2) {
                rules += "@media (max-width: 900px) {\n  .$className {\n" +
                    "    grid-template-columns: repeat(2, minmax(0, 1fr));\n  }\n}"
            }
            if (columns > 1) {
                rules += "@media (max-width: 560px) {\n  .$className {\n" +
                    "    grid-template-columns: minmax(0, 1fr);\n  }\n}"
            }
        }
        if (node.kind == "Row" && RwValue.nodeBool(node, "wrap", false)) {
            rules += "@media (max-width: 560px) {\n  .$className {\n" +
                "    flex-wrap: wrap;\n  }\n}"
        }
        return rules
    }
}

/**
 * Registry of CSS module classes for one generated component.
 *
 * Identical declaration lists share a class, and extra rules are
 * emitted once per class.
 */
internal class RwCssRegistry {
    private val classes: LinkedHashMap<String, List<RwCssDecl>> = linkedMapOf()
    private val extras: MutableList<String> = mutableListOf()
    private val names: RwNameRegistry = RwNameRegistry()

    /** Registers a node class and returns its scoped name. */
    fun register(node: MtNode): String {
        val decls = RwCss.declsFor(node)
        val className = registerDecls(RwNames.cssClass(node.id.value, node.kind), decls)
        for (rule in RwCss.extraRules(node, className)) {
            if (rule !in extras) extras += rule
        }
        return className
    }

    /** Registers an auxiliary class such as a label or tab. */
    fun registerAux(
        node: MtNode,
        suffix: String,
        decls: List<RwCssDecl>,
    ): String {
        val preferred =
            RwNames.cssClass(node.id.value, node.kind) + "-" +
                RwNames.kebab(suffix, "aux")
        return registerDecls(preferred, decls)
    }

    /** Registers declarations with deduplication. */
    fun registerDecls(
        preferred: String,
        decls: List<RwCssDecl>,
    ): String {
        for ((name, existing) in classes) {
            if (existing == decls) return name
        }
        val name = names.claim(preferred)
        classes[name] = decls
        return name
    }

    /** className expression referencing a scoped class. */
    fun expr(className: String): String = "styles[" + RwFormat.stringLiteral(className) + "]"

    /** CamelCase accessor for a kebab class in CSS modules. */
    fun camelClass(className: String): String = RwNames.camel(className, "node")

    /** Number of registered classes. */
    fun size(): Int = classes.size

    /** Renders the CSS module file content. */
    fun render(description: String): String {
        val builder = StringBuilder()
        builder.append(RwFormat.cssHeader(description)).append("\n\n")
        for ((name, decls) in classes) {
            builder.append(".").append(name).append(" {\n")
            for (decl in decls) {
                builder
                    .append("  ")
                    .append(decl.property)
                    .append(": ")
                    .append(decl.value)
                    .append(";\n")
            }
            builder.append("}\n\n")
        }
        for (rule in extras) {
            builder.append(rule).append("\n\n")
        }
        builder.append("@media (prefers-reduced-motion: reduce) {\n")
        builder.append("  * {\n")
        builder.append("    transition: none;\n")
        builder.append("    animation: none;\n")
        builder.append("  }\n")
        builder.append("}\n")
        return builder.toString()
    }
}
