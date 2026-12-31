package dev.rotalex.lutter.editor.multitarget

/** Dockable editor panels. */
public enum class MtPanel {
    OUTLINE,
    PALETTE,
    INSPECTOR,
    DIAGNOSTICS,
    LOSSES,
    PREVIEW,
    TARGETS,
}

/** Side a panel is docked to. */
public enum class MtDockSide { LEFT, RIGHT, BOTTOM, HIDDEN }

/**
 * Workspace panel layout logic (idea 41 companion): panel visibility,
 * sizes with min and max clamps, and the canvas area left after docking,
 * so the multi-target preview gets predictable space at any window size.
 */
public data class MtWorkspaceLayout(
    val sides: Map<MtPanel, MtDockSide> = DEFAULT_SIDES,
    val sizes: Map<MtPanel, Double> = DEFAULT_SIZES,
    val activeBottomPanel: MtPanel = MtPanel.DIAGNOSTICS,
) {
    public fun sideOf(panel: MtPanel): MtDockSide = sides[panel] ?: MtDockSide.HIDDEN

    public fun isVisible(panel: MtPanel): Boolean = sideOf(panel) != MtDockSide.HIDDEN

    public fun sizeOf(panel: MtPanel): Double = sizes[panel] ?: 240.0

    public fun withSide(
        panel: MtPanel,
        side: MtDockSide,
    ): MtWorkspaceLayout = copy(sides = sides + (panel to side))

    public fun toggle(panel: MtPanel): MtWorkspaceLayout {
        val current = sideOf(panel)
        val fallback = DEFAULT_SIDES[panel] ?: MtDockSide.RIGHT
        return withSide(
            panel,
            if (current == MtDockSide.HIDDEN) fallback else MtDockSide.HIDDEN,
        )
    }

    /** Resizes a panel, clamped to its allowed range. */
    public fun resize(
        panel: MtPanel,
        size: Double,
    ): MtWorkspaceLayout {
        val range = SIZE_RANGES[panel] ?: (160.0 to 560.0)
        return copy(sizes = sizes + (panel to size.coerceIn(range.first, range.second)))
    }

    /** Panels docked on one side, in enum order. */
    public fun panelsOn(side: MtDockSide): List<MtPanel> = MtPanel.entries.filter { sideOf(it) == side }

    /** Total width taken by left panels. */
    public fun leftWidth(): Double = panelsOn(MtDockSide.LEFT).sumOf { sizeOf(it) }

    /** Total width taken by right panels. */
    public fun rightWidth(): Double = panelsOn(MtDockSide.RIGHT).sumOf { sizeOf(it) }

    /** Height taken by the bottom panel area. */
    public fun bottomHeight(): Double = panelsOn(MtDockSide.BOTTOM).maxOfOrNull { sizeOf(it) } ?: 0.0

    /**
     * Canvas rect inside a window of [windowSize] after docking. Never
     * smaller than a minimum so preview stays usable on narrow windows;
     * panels overflow instead of crushing the canvas to zero.
     */
    public fun canvasRect(windowSize: MtSize): MtRect {
        val left = leftWidth()
        val right = rightWidth()
        val bottom = bottomHeight()
        val width = maxOf(MIN_CANVAS_WIDTH, windowSize.width - left - right)
        val height = maxOf(MIN_CANVAS_HEIGHT, windowSize.height - bottom)
        return MtRect(left, 0.0, width, height)
    }

    /**
     * Compact mode for narrow windows: side panels hide except the
     * inspector, bottom panels stay. Returns a new layout; the caller
     * keeps the previous one to restore.
     */
    public fun compacted(): MtWorkspaceLayout {
        var result = this
        for (panel in panelsOn(MtDockSide.LEFT)) {
            result = result.withSide(panel, MtDockSide.HIDDEN)
        }
        for (panel in panelsOn(MtDockSide.RIGHT)) {
            if (panel != MtPanel.INSPECTOR) {
                result = result.withSide(panel, MtDockSide.HIDDEN)
            }
        }
        return result
    }

    /** True when the window is narrow enough to suggest compact mode. */
    public fun shouldCompact(windowWidth: Double): Boolean = windowWidth - leftWidth() - rightWidth() < MIN_CANVAS_WIDTH

    /** Encodes sides and sizes for persistence. */
    public fun encode(): String {
        val sideText =
            MtPanel.entries.joinToString(",") {
                it.name + ":" + sideOf(it).name
            }
        val sizeText =
            MtPanel.entries.joinToString(",") {
                it.name + ":" + mtFormatNumber(sizeOf(it))
            }
        return sideText + ";" + sizeText + ";" + activeBottomPanel.name
    }

    public companion object {
        public const val MIN_CANVAS_WIDTH: Double = 320.0
        public const val MIN_CANVAS_HEIGHT: Double = 240.0

        public val DEFAULT_SIDES: Map<MtPanel, MtDockSide> =
            mapOf(
                MtPanel.OUTLINE to MtDockSide.LEFT,
                MtPanel.PALETTE to MtDockSide.LEFT,
                MtPanel.INSPECTOR to MtDockSide.RIGHT,
                MtPanel.TARGETS to MtDockSide.RIGHT,
                MtPanel.DIAGNOSTICS to MtDockSide.BOTTOM,
                MtPanel.LOSSES to MtDockSide.BOTTOM,
                MtPanel.PREVIEW to MtDockSide.HIDDEN,
            )

        public val DEFAULT_SIZES: Map<MtPanel, Double> =
            mapOf(
                MtPanel.OUTLINE to 240.0,
                MtPanel.PALETTE to 200.0,
                MtPanel.INSPECTOR to 300.0,
                MtPanel.TARGETS to 260.0,
                MtPanel.DIAGNOSTICS to 180.0,
                MtPanel.LOSSES to 180.0,
                MtPanel.PREVIEW to 360.0,
            )

        public val SIZE_RANGES: Map<MtPanel, Pair<Double, Double>> =
            mapOf(
                MtPanel.OUTLINE to (160.0 to 420.0),
                MtPanel.PALETTE to (140.0 to 360.0),
                MtPanel.INSPECTOR to (220.0 to 520.0),
                MtPanel.TARGETS to (200.0 to 440.0),
                MtPanel.DIAGNOSTICS to (100.0 to 480.0),
                MtPanel.LOSSES to (100.0 to 480.0),
                MtPanel.PREVIEW to (240.0 to 720.0),
            )

        /** Decodes [encode] output; malformed parts fall back to defaults. */
        public fun decode(text: String): MtWorkspaceLayout {
            val sections = text.split(";")
            if (sections.size != 3) return MtWorkspaceLayout()
            val sides = DEFAULT_SIDES.toMutableMap()
            for (entry in sections[0].split(",")) {
                val parts = entry.split(":")
                if (parts.size != 2) continue
                val panel = MtPanel.entries.firstOrNull { it.name == parts[0] }
                val side = MtDockSide.entries.firstOrNull { it.name == parts[1] }
                if (panel != null && side != null) sides[panel] = side
            }
            val sizes = DEFAULT_SIZES.toMutableMap()
            for (entry in sections[1].split(",")) {
                val parts = entry.split(":")
                if (parts.size != 2) continue
                val panel = MtPanel.entries.firstOrNull { it.name == parts[0] }
                val size = parts[1].toDoubleOrNull()
                if (panel != null && size != null) sizes[panel] = size
            }
            val bottom =
                MtPanel.entries.firstOrNull { it.name == sections[2] }
                    ?: MtPanel.DIAGNOSTICS
            return MtWorkspaceLayout(sides, sizes, bottom)
        }
    }
}

/**
 * Editor preferences that affect logic, not just rendering: snap
 * threshold, nudge steps, preview budget and autosave interval, with
 * validation ranges.
 */
public data class MtEditorPreferences(
    val snapThresholdScreen: Double = 6.0,
    val nudgeStep: Double = 1.0,
    val nudgeBigStep: Double = 10.0,
    val previewBudget: Int = MtPreviewMatrix.DEFAULT_BUDGET,
    val autosaveSeconds: Int = 30,
    val showLossBadges: Boolean = true,
    val confirmLossySwitch: Boolean = true,
) {
    init {
        require(snapThresholdScreen in 1.0..24.0) { "snap threshold out of range" }
        require(nudgeStep > 0.0) { "nudge step must be positive" }
        require(nudgeBigStep >= nudgeStep) { "big nudge must not be smaller" }
        require(previewBudget in 1..MtPreviewMatrix.MAX_BUDGET) {
            "preview budget out of range"
        }
        require(autosaveSeconds in 0..3600) { "autosave interval out of range" }
    }

    /** Snap threshold in canvas units at [scale]. */
    public fun snapThresholdCanvas(scale: Double): Double = MtSnapEngine.thresholdForScale(scale, snapThresholdScreen)

    /** Whether a target switch assessment needs a confirmation dialog. */
    public fun needsSwitchConfirmation(assessment: MtSwitchAssessment): Boolean =
        confirmLossySwitch && assessment.needsConfirmation
}
