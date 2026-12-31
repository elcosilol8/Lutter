package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MT_UNBOUNDED
import dev.rotalex.lutter.runtime.multitarget.MtArrangement
import dev.rotalex.lutter.runtime.multitarget.MtAxis
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtLayoutDirection
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * Cross-axis alignment of a flex item inside its line.
 */
public enum class DpCrossAlign {
    Start,
    Center,
    End,
    Stretch,
    Baseline,
}

/**
 * One flex item as the solver sees it: flex factors, basis, min/max
 * on both axes, margins, order and baseline for cross alignment.
 */
public data class DpFlexItem(
    public val id: String,
    public val grow: Double = 0.0,
    public val shrink: Double = 1.0,
    public val basis: Double? = null,
    public val mainMin: Double = 0.0,
    public val mainMax: Double = MT_UNBOUNDED,
    public val crossSize: Double = 0.0,
    public val crossMin: Double = 0.0,
    public val crossMax: Double = MT_UNBOUNDED,
    public val marginMainStart: Double = 0.0,
    public val marginMainEnd: Double = 0.0,
    public val marginCrossStart: Double = 0.0,
    public val marginCrossEnd: Double = 0.0,
    public val alignSelf: DpCrossAlign? = null,
    public val order: Int = 0,
    public val baseline: Double? = null,
) {
    /**
     * Hypothetical main size before flexing: basis clamped to min/max.
     */
    public val hypotheticalMain: Double
        get() = (basis ?: 0.0).coerceIn(mainMin, mainMax)

    /**
     * Outer hypothetical main size including margins.
     */
    public val outerHypotheticalMain: Double
        get() = hypotheticalMain + marginMainStart + marginMainEnd

    /**
     * True when the item can grow into free space.
     */
    public val canGrow: Boolean get() = grow > 0.0

    /**
     * True when the item can shrink under pressure.
     */
    public val canShrink: Boolean get() = shrink > 0.0 && hypotheticalMain > mainMin
}

/**
 * Flex container configuration.
 */
public data class DpFlexContainer(
    public val axis: MtAxis = MtAxis.Horizontal,
    public val wrap: Boolean = false,
    public val mainGap: Double = 0.0,
    public val crossGap: Double = 0.0,
    public val justify: MtArrangement = MtArrangement.Start,
    public val alignItems: DpCrossAlign = DpCrossAlign.Stretch,
    public val alignContent: MtArrangement = MtArrangement.Start,
    public val direction: MtLayoutDirection = MtLayoutDirection.Ltr,
    public val reverse: Boolean = false,
    public val padding: MtInsets = MtInsets.Zero,
)

/**
 * Placement of one flex item after solving, in container coordinates.
 */
public data class DpFlexPlacement(
    public val id: String,
    public val rect: MtRect,
    public val lineIndex: Int,
    public val frozen: Boolean,
    public val overflowMain: Double,
)

/**
 * Result of a flex solve: placements, line cross sizes, the size the
 * container wants, and total main-axis overflow.
 */
public data class DpFlexResult(
    public val placements: List<DpFlexPlacement>,
    public val lineCrossSizes: List<Double>,
    public val contentSize: MtSize,
    public val overflow: Double,
) {
    /**
     * Placement by item id, or null.
     */
    public fun byId(id: String): DpFlexPlacement? = placements.firstOrNull { it.id == id }

    /**
     * True when content exceeds the container on the main axis.
     */
    public val hasOverflow: Boolean get() = overflow > 1.0e-9
}

/**
 * CSS-flexbox-style solver: order-modified document order, line
 * breaking for wrap containers, the iterative freeze algorithm for
 * grow/shrink resolution, justify-content distribution, cross-axis
 * alignment including baseline, and align-content for multi-line
 * containers. Deterministic and allocation-light.
 */
public object DpFlexSolver {
    /**
     * Solves [items] inside a container of [containerSize]. The main
     * size may be unbounded, in which case items keep hypothetical
     * sizes and the content size reports what they need.
     */
    public fun solve(
        items: List<DpFlexItem>,
        container: DpFlexContainer,
        containerSize: MtSize,
    ): DpFlexResult {
        val horizontal = container.axis == MtAxis.Horizontal
        val padMain = if (horizontal) container.padding.horizontal else container.padding.vertical
        val padCross = if (horizontal) container.padding.vertical else container.padding.horizontal
        val mainAvailable = (if (horizontal) containerSize.width else containerSize.height) - padMain
        val crossAvailable = (if (horizontal) containerSize.height else containerSize.width) - padCross
        val ordered = items.sortedBy { it.order }
        val lines = breakLines(ordered, container, mainAvailable)
        val placements = mutableListOf<DpFlexPlacement>()
        val lineCross = mutableListOf<Double>()
        var totalOverflow = 0.0
        var crossCursor = 0.0
        val solvedLines =
            lines.map { line ->
                solveLine(line, container, mainAvailable)
            }
        val naturalCross =
            solvedLines.sumOf { it.crossSize } +
                container.crossGap * maxOf(0, solvedLines.size - 1)
        val lineSizes =
            if (solvedLines.size == 1 && crossAvailable != MT_UNBOUNDED) {
                listOf(maxOf(solvedLines[0].crossSize, crossAvailable))
            } else {
                solvedLines.map { it.crossSize }
            }
        val contentDist =
            distribute(
                container.alignContent,
                lineSizes,
                container.crossGap,
                if (crossAvailable == MT_UNBOUNDED) naturalCross else crossAvailable,
            )
        solvedLines.forEachIndexed { lineIndex, line ->
            val lineCrossSize = contentDist.sizes[lineIndex]
            lineCross += lineCrossSize
            val lineCrossStart = contentDist.positions[lineIndex]
            totalOverflow += line.overflow
            line.items.forEachIndexed { index, solved ->
                val item = solved.item
                val align = item.alignSelf ?: container.alignItems
                var crossSize = item.crossSize.coerceIn(item.crossMin, item.crossMax)
                if (align == DpCrossAlign.Stretch && item.crossSize == 0.0) {
                    crossSize =
                        (lineCrossSize - item.marginCrossStart - item.marginCrossEnd)
                            .coerceIn(item.crossMin, item.crossMax)
                            .coerceAtLeast(0.0)
                }
                val crossOffset =
                    when (align) {
                        DpCrossAlign.Start, DpCrossAlign.Stretch -> {
                            item.marginCrossStart
                        }

                        DpCrossAlign.Center -> {
                            (lineCrossSize - crossSize) / 2.0
                        }

                        DpCrossAlign.End -> {
                            lineCrossSize - crossSize - item.marginCrossEnd
                        }

                        DpCrossAlign.Baseline -> {
                            val lineBaseline = line.baseline ?: crossSize
                            lineBaseline - (item.baseline ?: crossSize)
                        }
                    }
                var mainPos = line.positions[index] + item.marginMainStart
                if (container.reverse) {
                    val extent =
                        if (mainAvailable == MT_UNBOUNDED) {
                            line.usedMain
                        } else {
                            mainAvailable
                        }
                    mainPos = extent - (line.positions[index] + item.marginMainStart + solved.mainSize)
                }
                val rtlFlip = horizontal && container.direction == MtLayoutDirection.Rtl
                if (rtlFlip && mainAvailable != MT_UNBOUNDED) {
                    mainPos = mainAvailable - mainPos - solved.mainSize
                }
                val padMainStart =
                    if (horizontal) {
                        container.padding.left
                    } else {
                        container.padding.top
                    }
                val padCrossStart =
                    if (horizontal) {
                        container.padding.top
                    } else {
                        container.padding.left
                    }
                val rect =
                    if (horizontal) {
                        MtRect.fromOffsetSize(
                            MtOffset(padMainStart + mainPos, padCrossStart + lineCrossStart + crossOffset),
                            MtSize(solved.mainSize, crossSize),
                        )
                    } else {
                        MtRect.fromOffsetSize(
                            MtOffset(padCrossStart + lineCrossStart + crossOffset, padMainStart + mainPos),
                            MtSize(crossSize, solved.mainSize),
                        )
                    }
                placements += DpFlexPlacement(item.id, rect, lineIndex, solved.frozen, line.overflow)
            }
            crossCursor += lineCrossSize + container.crossGap
        }
        val usedMain = solvedLines.maxOfOrNull { it.usedMain } ?: 0.0
        val contentMain =
            if (mainAvailable == MT_UNBOUNDED) {
                usedMain
            } else {
                minOf(mainAvailable, maxOf(usedMain, 0.0))
            }
        val contentCross =
            if (crossAvailable == MT_UNBOUNDED) {
                naturalCross
            } else {
                minOf(crossAvailable, maxOf(naturalCross, 0.0))
            }
        val contentSize =
            if (horizontal) {
                MtSize(contentMain + padMain, contentCross + padCross)
            } else {
                MtSize(contentCross + padCross, contentMain + padMain)
            }
        val orderedPlacements =
            items.mapNotNull { original ->
                placements.firstOrNull { it.id == original.id }
            }
        return DpFlexResult(orderedPlacements, lineCross, contentSize, totalOverflow)
    }

    private data class SolvedItem(
        val item: DpFlexItem,
        val mainSize: Double,
        val frozen: Boolean,
    )

    private data class SolvedLine(
        val items: List<SolvedItem>,
        val positions: List<Double>,
        val crossSize: Double,
        val usedMain: Double,
        val overflow: Double,
        val baseline: Double?,
    )

    private fun breakLines(
        items: List<DpFlexItem>,
        container: DpFlexContainer,
        mainAvailable: Double,
    ): List<List<DpFlexItem>> {
        if (items.isEmpty()) return emptyList()
        if (!container.wrap || mainAvailable == MT_UNBOUNDED) return listOf(items)
        val lines = mutableListOf<MutableList<DpFlexItem>>()
        var current = mutableListOf<DpFlexItem>()
        var used = 0.0
        for (item in items) {
            val outer = item.outerHypotheticalMain
            val gap = if (current.isEmpty()) 0.0 else container.mainGap
            if (current.isNotEmpty() && used + gap + outer > mainAvailable + 1.0e-9) {
                lines += current
                current = mutableListOf()
                used = 0.0
            }
            val addGap = if (current.isEmpty()) 0.0 else container.mainGap
            current += item
            used += addGap + outer
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }

    private fun solveLine(
        line: List<DpFlexItem>,
        container: DpFlexContainer,
        mainAvailable: Double,
    ): SolvedLine {
        val gaps = container.mainGap * maxOf(0, line.size - 1)
        val sizes = DoubleArray(line.size) { line[it].hypotheticalMain }
        val frozen = BooleanArray(line.size)
        if (mainAvailable != MT_UNBOUNDED) {
            resolveFlex(line, sizes, frozen, mainAvailable - gaps)
        }
        val margins = line.sumOf { it.marginMainStart + it.marginMainEnd }
        val usedMain = sizes.sum() + margins + gaps
        val overflow =
            if (mainAvailable == MT_UNBOUNDED) {
                0.0
            } else {
                maxOf(0.0, usedMain - mainAvailable)
            }
        val outerSizes =
            line.indices.map {
                sizes[it] + line[it].marginMainStart + line[it].marginMainEnd
            }
        val dist =
            distribute(
                container.justify,
                outerSizes,
                container.mainGap,
                if (mainAvailable == MT_UNBOUNDED) usedMain else mainAvailable,
            )
        val baselineItems =
            line.filter {
                (it.alignSelf ?: container.alignItems) == DpCrossAlign.Baseline
            }
        val lineBaseline = baselineItems.mapNotNull { it.baseline }.maxOrNull()
        val baselineCross =
            if (lineBaseline != null) {
                val descent =
                    baselineItems.maxOfOrNull { item ->
                        item.crossSize.coerceIn(item.crossMin, item.crossMax) - (item.baseline ?: 0.0)
                    } ?: 0.0
                lineBaseline + descent
            } else {
                0.0
            }
        val naturalCross =
            maxOf(
                baselineCross,
                line.maxOfOrNull { item ->
                    item.crossSize.coerceIn(item.crossMin, item.crossMax) +
                        item.marginCrossStart + item.marginCrossEnd
                } ?: 0.0,
            )
        return SolvedLine(
            items = line.indices.map { SolvedItem(line[it], sizes[it], frozen[it]) },
            positions = dist.positions,
            crossSize = naturalCross,
            usedMain = usedMain,
            overflow = overflow,
            baseline = lineBaseline,
        )
    }

    /**
     * The freeze loop: distribute free space by grow factors (or
     * deficit by scaled shrink factors), freeze items that violate
     * min/max, and repeat with the remaining space until stable.
     */
    private fun resolveFlex(
        line: List<DpFlexItem>,
        sizes: DoubleArray,
        frozen: BooleanArray,
        availableForItems: Double,
    ) {
        val margins = line.sumOf { it.marginMainStart + it.marginMainEnd }
        val space = availableForItems - margins
        var guard = 0
        while (guard <= line.size + 2) {
            guard += 1
            val frozenSum = line.indices.filter { frozen[it] }.sumOf { sizes[it] }
            val unfrozen = line.indices.filter { !frozen[it] }
            if (unfrozen.isEmpty()) return
            val hypotheticalSum = unfrozen.sumOf { line[it].hypotheticalMain }
            val free = space - frozenSum - hypotheticalSum
            if (kotlin.math.abs(free) < 1.0e-9) {
                for (i in unfrozen) sizes[i] = line[i].hypotheticalMain
                return
            }
            var violated = false
            if (free > 0.0) {
                val totalGrow = unfrozen.sumOf { maxOf(0.0, line[it].grow) }
                if (totalGrow <= 0.0) {
                    for (i in unfrozen) sizes[i] = line[i].hypotheticalMain
                    return
                }
                val distributable = if (totalGrow < 1.0) free * totalGrow else free
                for (i in unfrozen) {
                    val target =
                        line[i].hypotheticalMain +
                            distributable * maxOf(0.0, line[i].grow) / totalGrow
                    val clamped = target.coerceIn(line[i].mainMin, line[i].mainMax)
                    sizes[i] = clamped
                    if (clamped != target) {
                        frozen[i] = true
                        violated = true
                    }
                }
            } else {
                val scaled =
                    unfrozen.map {
                        maxOf(0.0, line[it].shrink) * line[it].hypotheticalMain
                    }
                val totalScaled = scaled.sum()
                if (totalScaled <= 0.0) {
                    for (i in unfrozen) sizes[i] = line[i].hypotheticalMain
                    return
                }
                val totalShrink = unfrozen.sumOf { maxOf(0.0, line[it].shrink) }
                val distributable = if (totalShrink < 1.0) free * totalShrink else free
                unfrozen.forEachIndexed { position, i ->
                    val target =
                        line[i].hypotheticalMain +
                            distributable * scaled[position] / totalScaled
                    val clamped = target.coerceIn(line[i].mainMin, line[i].mainMax)
                    sizes[i] = clamped
                    if (clamped != target) {
                        frozen[i] = true
                        violated = true
                    }
                }
            }
            if (!violated) return
        }
    }

    /**
     * Distribution outcome: start position and final size per entry.
     */
    public data class Distribution(
        public val positions: List<Double>,
        public val sizes: List<Double>,
        public val leadingSpace: Double,
        public val betweenSpace: Double,
    )

    /**
     * Distributes [sizes] along [available] with [gap] under an
     * arrangement. Stretch is expressed through align-content usage:
     * SpaceBetween with one item behaves as Start, matching CSS.
     */
    public fun distribute(
        arrangement: MtArrangement,
        sizes: List<Double>,
        gap: Double,
        available: Double,
    ): Distribution {
        if (sizes.isEmpty()) return Distribution(emptyList(), emptyList(), 0.0, 0.0)
        val gaps = gap * (sizes.size - 1)
        val free = maxOf(0.0, available - sizes.sum() - gaps)
        var leading = 0.0
        var between = gap
        when (arrangement) {
            MtArrangement.Start -> {
                Unit
            }

            MtArrangement.Center -> {
                leading = free / 2.0
            }

            MtArrangement.End -> {
                leading = free
            }

            MtArrangement.SpaceBetween -> {
                if (sizes.size > 1) between = gap + free / (sizes.size - 1)
            }

            MtArrangement.SpaceAround -> {
                val unit = free / sizes.size
                leading = unit / 2.0
                between = gap + unit
            }

            MtArrangement.SpaceEvenly -> {
                val unit = free / (sizes.size + 1)
                leading = unit
                between = gap + unit
            }
        }
        val positions = mutableListOf<Double>()
        var cursor = leading
        for (size in sizes) {
            positions += cursor
            cursor += size + between
        }
        return Distribution(positions, sizes, leading, between)
    }

    /**
     * Intrinsic main size of a flex container: sum for nowrap, the
     * widest item for wrap (min-content) or one line (max-content).
     */
    public fun intrinsicMain(
        items: List<DpFlexItem>,
        container: DpFlexContainer,
        minContent: Boolean,
    ): Double {
        if (items.isEmpty()) return 0.0
        val gaps = container.mainGap * (items.size - 1)
        return if (container.wrap && minContent) {
            items.maxOf { it.outerHypotheticalMain }
        } else {
            items.sumOf { it.outerHypotheticalMain } + gaps
        }
    }

    /**
     * Intrinsic cross size: the tallest line at max-content width.
     */
    public fun intrinsicCross(
        items: List<DpFlexItem>,
        container: DpFlexContainer,
    ): Double {
        if (items.isEmpty()) return 0.0
        return items.maxOf {
            it.crossSize.coerceIn(it.crossMin, it.crossMax) +
                it.marginCrossStart + it.marginCrossEnd
        }
    }
}
