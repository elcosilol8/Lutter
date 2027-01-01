package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Translation of layout IR props to flexbox and grid declarations. */
public object HcCssLayout {
    /** Flex direction for a container kind and reverse flag. */
    public fun flexDirection(
        kind: String,
        reverse: Boolean,
    ): String =
        when (kind) {
            "Column" -> if (reverse) "column-reverse" else "column"
            "Row" -> if (reverse) "row-reverse" else "row"
            else -> "column"
        }

    /** justify-content value for an arrangement prop. */
    public fun justifyContent(arrangement: String): String =
        when (arrangement) {
            "center" -> "center"
            "end", "bottom", "trailing" -> "flex-end"
            "spaceBetween" -> "space-between"
            "spaceAround" -> "space-around"
            "spaceEvenly" -> "space-evenly"
            else -> "flex-start"
        }

    /** align-items value for an alignment prop. */
    public fun alignItems(alignment: String): String =
        when (alignment) {
            "center" -> "center"
            "end", "bottom", "trailing" -> "flex-end"
            "stretch" -> "stretch"
            "baseline" -> "baseline"
            else -> "flex-start"
        }

    /** align-self value for a child alignment prop. */
    public fun alignSelf(alignment: String): String =
        when (alignment) {
            "center" -> "center"
            "end", "bottom", "trailing" -> "flex-end"
            "stretch" -> "stretch"
            "baseline" -> "baseline"
            "start", "top", "leading" -> "flex-start"
            else -> "auto"
        }

    /** place-items value for a box content alignment. */
    public fun placeItems(contentAlignment: String): String =
        when (contentAlignment) {
            "center" -> "center"
            "topStart", "topLeading" -> "start"
            "topCenter" -> "start center"
            "topEnd", "topTrailing" -> "start end"
            "centerStart", "centerLeading" -> "center start"
            "centerEnd", "centerTrailing" -> "center end"
            "bottomStart", "bottomLeading" -> "end start"
            "bottomCenter" -> "end center"
            "bottomEnd", "bottomTrailing" -> "end end"
            else -> "stretch"
        }

    /** Flex container declarations for column and row nodes. */
    public fun flexDecls(node: MtNode): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        out += HcDecl("display", "flex")
        out += HcDecl("flex-direction", flexDirection(node.kind, HcProps.bool(node, "reverse")))
        val arrangement = HcProps.text(node, "arrangement")
        if (arrangement.isNotBlank()) out += HcDecl("justify-content", justifyContent(arrangement))
        val alignment = HcProps.text(node, "alignment")
        if (alignment.isNotBlank()) out += HcDecl("align-items", alignItems(alignment))
        val gap = HcProps.num(node, "gap", -1.0)
        if (gap >= 0.0) out += HcDecl("gap", HcValues.px(gap))
        if (HcProps.bool(node, "wrap")) out += HcDecl("flex-wrap", "wrap")
        if (HcProps.bool(node, "scrollable")) {
            out += HcDecl(if (node.kind == "Row") "overflow-x" else "overflow-y", "auto")
        }
        return out
    }

    /** Grid container declarations for grid nodes. */
    public fun gridDecls(node: MtNode): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        out += HcDecl("display", "grid")
        val columns = HcProps.int(node, "columns", 0)
        val minCell = HcProps.num(node, "minCellWidth", 0.0)
        when {
            columns > 0 -> {
                out += HcDecl("grid-template-columns", "repeat(" + columns + ", minmax(0, 1fr))")
            }

            minCell > 0.0 -> {
                out +=
                    HcDecl(
                        "grid-template-columns",
                        "repeat(auto-fill, minmax(" + HcValues.px(minCell) + ", 1fr))",
                    )
            }

            else -> {
                out += HcDecl("grid-template-columns", "repeat(auto-fill, minmax(160px, 1fr))")
            }
        }
        val gap = HcProps.num(node, "gap", 12.0)
        out += HcDecl("gap", HcValues.px(gap))
        val rowHeight = HcProps.num(node, "rowHeight", 0.0)
        if (rowHeight > 0.0) out += HcDecl("grid-auto-rows", HcValues.px(rowHeight))
        if (HcProps.bool(node, "dense")) out += HcDecl("grid-auto-flow", "dense")
        val areas = HcProps.text(node, "templateAreas")
        if (areas.isNotBlank()) out += HcDecl("grid-template-areas", areas)
        return out
    }

    /** Grid item span declarations for a child node. */
    public fun gridItemDecls(node: MtNode): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        val columnSpan = HcProps.int(node, "columnSpan", 1)
        if (columnSpan > 1) out += HcDecl("grid-column", "span " + columnSpan)
        val rowSpan = HcProps.int(node, "rowSpan", 1)
        if (rowSpan > 1) out += HcDecl("grid-row", "span " + rowSpan)
        val area = HcProps.text(node, "gridArea")
        if (area.isNotBlank()) out += HcDecl("grid-area", HcEscape.cssIdent(area))
        return out
    }

    /** Stack declarations for box nodes using grid stacking. */
    public fun stackDecls(node: MtNode): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        out += HcDecl("display", "grid")
        out += HcDecl("place-items", placeItems(HcProps.text(node, "contentAlignment", "center")))
        val ratio = HcProps.num(node, "aspectRatio", 0.0)
        if (ratio > 0.0) out += HcDecl("aspect-ratio", HcValues.number(ratio) + " / 1")
        return out
    }

    /** Child stacking declarations so box children share one cell. */
    public fun stackChildDecls(): List<HcDecl> = listOf(HcDecl("grid-area", "1 / 1"))

    /** Scroll container declarations for an axis. */
    public fun scrollDecls(node: MtNode): List<HcDecl> {
        val axis = HcProps.text(node, "axis", "vertical")
        val out = mutableListOf<HcDecl>()
        when (axis) {
            "horizontal" -> {
                out += HcDecl("overflow-x", "auto")
                out += HcDecl("overflow-y", "hidden")
            }

            "both" -> {
                out += HcDecl("overflow", "auto")
            }

            else -> {
                out += HcDecl("overflow-y", "auto")
                out += HcDecl("overflow-x", "hidden")
            }
        }
        if (!HcProps.bool(node, "showIndicators", true)) {
            out += HcDecl("scrollbar-width", "none")
        }
        if (HcProps.bool(node, "snap")) {
            out +=
                HcDecl(
                    "scroll-snap-type",
                    if (axis == "horizontal") "x mandatory" else "y mandatory",
                )
        }
        if (HcProps.bool(node, "reverse")) out += HcDecl("flex-direction", "column-reverse")
        out += HcDecl("-webkit-overflow-scrolling", "touch")
        out += HcDecl("overscroll-behavior", "contain")
        return out
    }

    /** Logical property declarations honoring writing direction. */
    public fun logicalDecls(node: MtNode): List<HcDecl> {
        val out = mutableListOf<HcDecl>()
        HcProps.lengthCss(node, "paddingStart")?.let { out += HcDecl("padding-inline-start", it) }
        HcProps.lengthCss(node, "paddingEnd")?.let { out += HcDecl("padding-inline-end", it) }
        HcProps.lengthCss(node, "marginStart")?.let { out += HcDecl("margin-inline-start", it) }
        HcProps.lengthCss(node, "marginEnd")?.let { out += HcDecl("margin-inline-end", it) }
        val align = HcProps.text(node, "textAlign")
        if (align in setOf("start", "end", "center", "justify")) {
            out += HcDecl("text-align", align)
        }
        return out
    }

    /** Position declarations for anchored overlay children. */
    public fun positionDecls(node: MtNode): List<HcDecl> {
        val anchor = HcProps.text(node, "anchor")
        if (anchor.isBlank()) return emptyList()
        val out = mutableListOf(HcDecl("position", "absolute"))
        when (anchor) {
            "topStart" -> {
                out += HcDecl("top", "0")
                out += HcDecl("inset-inline-start", "0")
            }

            "topEnd" -> {
                out += HcDecl("top", "0")
                out += HcDecl("inset-inline-end", "0")
            }

            "bottomStart" -> {
                out += HcDecl("bottom", "0")
                out += HcDecl("inset-inline-start", "0")
            }

            "bottomEnd" -> {
                out += HcDecl("bottom", "0")
                out += HcDecl("inset-inline-end", "0")
            }

            "center" -> {
                out += HcDecl("top", "50%")
                out += HcDecl("left", "50%")
                out += HcDecl("transform", "translate(-50%, -50%)")
            }
        }
        return out
    }
}
