package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * One concrete preview configuration: target plus device, orientation,
 * theme variant, locale, text scale and direction (idea 41).
 *
 * Multi-config preview renders the same screen under several of these at
 * once. Configurations are values: equality is the deduplication key, and
 * [id] is the stable string used in caches and persistence.
 */
public data class MtPreviewConfig(
    val target: MtTarget,
    val deviceId: String,
    val width: Double,
    val height: Double,
    val orientation: MtOrientation = MtOrientation.PORTRAIT,
    val darkTheme: Boolean = false,
    val locale: String = "en",
    val textScale: Double = 1.0,
    val rtl: Boolean = false,
    val showSafeAreas: Boolean = true,
) {
    init {
        require(width > 0.0 && height > 0.0) { "preview size must be positive" }
        require(textScale in 0.5..3.0) { "text scale out of range: $textScale" }
    }

    val size: MtSize get() = MtSize(width, height)
    val breakpoint: MtBreakpoint get() = MtBreakpoint.forWidth(width)
    val device: MtDevicePreset? get() = MtDevicePresets.byId(deviceId)

    /** Stable identifier, safe as a cache key and in file names. */
    val id: String
        get() =
            target.name.lowercase() + "-" + deviceId + "-" +
                orientation.name.lowercase() + "-" +
                (if (darkTheme) "dark" else "light") + "-" + locale + "-" +
                mtFormatNumber(textScale) + (if (rtl) "-rtl" else "")

    /** Short label for the preview tile header. */
    public fun label(): String {
        val deviceLabel = device?.label ?: mtFormatSize(size)
        val theme = if (darkTheme) "dark" else "light"
        return MtTargetCatalog.shortLabel(target) + " · " + deviceLabel +
            " · " + theme + " · " + locale
    }

    public fun withOrientation(newOrientation: MtOrientation): MtPreviewConfig {
        if (newOrientation == orientation) return this
        return copy(orientation = newOrientation, width = height, height = width)
    }

    public fun toggledOrientation(): MtPreviewConfig = withOrientation(orientation.toggled())

    public fun withDevice(preset: MtDevicePreset): MtPreviewConfig {
        val s = preset.sizeIn(orientation)
        return copy(deviceId = preset.id, width = s.width, height = s.height)
    }

    public fun withCustomSize(newSize: MtSize): MtPreviewConfig =
        copy(deviceId = "custom", width = newSize.width, height = newSize.height)

    public fun withTarget(newTarget: MtTarget): MtPreviewConfig = copy(target = newTarget)

    /**
     * Safe-area insets approximated per device class: phones get a status
     * bar and gesture bar, tablets a smaller top inset, desktop none.
     * Landscape phones move the inset to the leading edge for the notch.
     */
    public fun safeAreaInsets(): MtInsets {
        if (!showSafeAreas) return MtInsets.ZERO
        val deviceClass = device?.deviceClass ?: MtDeviceClass.PHONE
        return when (deviceClass) {
            MtDeviceClass.PHONE, MtDeviceClass.FOLDABLE -> {
                if (orientation == MtOrientation.PORTRAIT) {
                    MtInsets(top = 24.0, bottom = 16.0)
                } else {
                    MtInsets(left = 24.0, right = 24.0, bottom = 12.0)
                }
            }

            MtDeviceClass.TABLET -> {
                MtInsets(top = 20.0, bottom = 12.0)
            }

            MtDeviceClass.WATCH -> {
                MtInsets.all(8.0)
            }

            MtDeviceClass.TV -> {
                MtInsets.all(24.0)
            }

            MtDeviceClass.DESKTOP, MtDeviceClass.WEB -> {
                MtInsets.ZERO
            }
        }
    }

    /** Content rect after safe areas, in preview coordinates. */
    public fun contentRect(): MtRect = MtRect(0.0, 0.0, width, height).deflate(safeAreaInsets())

    public companion object {
        /** Default configuration for [target] on its default device. */
        public fun defaultFor(target: MtTarget): MtPreviewConfig {
            val preset = MtDevicePresets.defaultFor(target)
            val orientation =
                if (preset.isLandscapeNative) {
                    MtOrientation.LANDSCAPE
                } else {
                    MtOrientation.PORTRAIT
                }
            val s = preset.sizeIn(orientation)
            return MtPreviewConfig(target, preset.id, s.width, s.height, orientation)
        }
    }
}

/** Axes along which a multi-config matrix can vary. */
public enum class MtPreviewAxis { TARGET, DEVICE, ORIENTATION, THEME, LOCALE, TEXT_SCALE, RTL }

/**
 * Builder for a multi-config preview matrix with a render budget.
 *
 * The full cartesian product of targets x devices x themes x locales grows
 * fast; the builder deduplicates, caps the count, and reports what was
 * dropped so the UI can say "showing 12 of 48 configurations".
 */
public data class MtPreviewMatrix(
    val configs: List<MtPreviewConfig>,
    val requestedCount: Int,
    val budget: Int,
) {
    val size: Int get() = configs.size
    val wasTruncated: Boolean get() = configs.size < requestedCount
    val droppedCount: Int get() = requestedCount - configs.size

    public fun byTarget(): Map<MtTarget, List<MtPreviewConfig>> = configs.groupBy { it.target }

    public fun byBreakpoint(): Map<MtBreakpoint, List<MtPreviewConfig>> = configs.groupBy { it.breakpoint }

    public fun summary(): String =
        if (wasTruncated) {
            "Showing $size of $requestedCount configurations (budget $budget)"
        } else {
            "$size configurations"
        }

    public companion object {
        public const val DEFAULT_BUDGET: Int = 12
        public const val MAX_BUDGET: Int = 48

        /**
         * Builds the matrix. Order is target-major so truncation keeps at
         * least the first configuration of every target before adding
         * variants: round-robin across targets, then devices, then the
         * remaining axes in declaration order.
         */
        public fun build(
            targets: List<MtTarget>,
            devices: List<MtDevicePreset>,
            orientations: List<MtOrientation> = listOf(MtOrientation.PORTRAIT),
            darkThemes: List<Boolean> = listOf(false),
            locales: List<String> = listOf("en"),
            textScales: List<Double> = listOf(1.0),
            rtlOptions: List<Boolean> = listOf(false),
            budget: Int = DEFAULT_BUDGET,
        ): MtPreviewMatrix {
            val cap = budget.coerceIn(1, MAX_BUDGET)
            val all = mutableListOf<MtPreviewConfig>()
            for (target in targets) {
                for (device in devices) {
                    for (orientation in orientations) {
                        for (dark in darkThemes) {
                            for (locale in locales) {
                                for (scale in textScales) {
                                    for (rtl in rtlOptions) {
                                        val s = device.sizeIn(orientation)
                                        all.add(
                                            MtPreviewConfig(
                                                target = target,
                                                deviceId = device.id,
                                                width = s.width,
                                                height = s.height,
                                                orientation = orientation,
                                                darkTheme = dark,
                                                locale = locale,
                                                textScale = scale,
                                                rtl = rtl,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            val distinct = all.distinctBy { it.id }
            val ordered = roundRobinByTarget(distinct, targets)
            return MtPreviewMatrix(ordered.take(cap), distinct.size, cap)
        }

        private fun roundRobinByTarget(
            configs: List<MtPreviewConfig>,
            targets: List<MtTarget>,
        ): List<MtPreviewConfig> {
            val queues =
                targets.associateWith { target ->
                    ArrayDeque(configs.filter { it.target == target })
                }
            val result = mutableListOf<MtPreviewConfig>()
            var progressed = true
            while (progressed) {
                progressed = false
                for (target in targets) {
                    val queue = queues[target] ?: continue
                    if (queue.isNotEmpty()) {
                        result.add(queue.removeFirst())
                        progressed = true
                    }
                }
            }
            return result
        }
    }
}

/**
 * Mutable-by-copy session state for multi-config preview: which configs are
 * open, which one is focused, and which are stale after a document edit.
 */
public data class MtPreviewSession(
    val configs: List<MtPreviewConfig> = emptyList(),
    val focusedId: String? = null,
    val staleIds: Set<String> = emptySet(),
    val documentRevision: Long = 0L,
    val renderedRevision: Map<String, Long> = emptyMap(),
) {
    val focused: MtPreviewConfig?
        get() = configs.firstOrNull { it.id == focusedId } ?: configs.firstOrNull()

    val isEmpty: Boolean get() = configs.isEmpty()
    val staleCount: Int get() = configs.count { it.id in staleIds }
    val freshCount: Int get() = configs.size - staleCount

    public fun isStale(config: MtPreviewConfig): Boolean =
        config.id in staleIds || (renderedRevision[config.id] ?: -1L) < documentRevision

    /** Opens [config], focusing it; re-opening an existing one just focuses. */
    public fun open(config: MtPreviewConfig): MtPreviewSession {
        val existing = configs.firstOrNull { it.id == config.id }
        return if (existing != null) {
            copy(focusedId = existing.id)
        } else {
            copy(
                configs = configs + config,
                focusedId = config.id,
                staleIds = staleIds + config.id,
            )
        }
    }

    /** Closes a config; focus moves to the neighbour that took its place. */
    public fun close(configId: String): MtPreviewSession {
        val index = configs.indexOfFirst { it.id == configId }
        if (index < 0) return this
        val remaining = configs.filter { it.id != configId }
        val newFocus =
            if (focusedId == configId) {
                remaining.getOrNull(index)?.id ?: remaining.lastOrNull()?.id
            } else {
                focusedId
            }
        return copy(
            configs = remaining,
            focusedId = newFocus,
            staleIds = staleIds - configId,
            renderedRevision = renderedRevision - configId,
        )
    }

    public fun focus(configId: String): MtPreviewSession =
        if (configs.any { it.id == configId }) copy(focusedId = configId) else this

    /** Moves focus by [step] tiles, wrapping around. */
    public fun moveFocus(step: Int): MtPreviewSession {
        if (configs.isEmpty()) return this
        val current = configs.indexOfFirst { it.id == focusedId }.coerceAtLeast(0)
        val next = ((current + step) % configs.size + configs.size) % configs.size
        return copy(focusedId = configs[next].id)
    }

    /**
     * Records a document edit: revision advances and every open config
     * becomes stale until re-rendered. Configs of targets with static
     * preview stay stale until export, which [markRendered] models.
     */
    public fun documentEdited(): MtPreviewSession =
        copy(
            documentRevision = documentRevision + 1,
            staleIds = configs.map { it.id }.toSet(),
        )

    /** Marks one config rendered at the current document revision. */
    public fun markRendered(configId: String): MtPreviewSession =
        copy(
            staleIds = staleIds - configId,
            renderedRevision = renderedRevision + (configId to documentRevision),
        )

    /** Marks every config of [target] rendered. */
    public fun markTargetRendered(target: MtTarget): MtPreviewSession {
        val ids = configs.filter { it.target == target }.map { it.id }
        return copy(
            staleIds = staleIds - ids.toSet(),
            renderedRevision = renderedRevision + ids.associateWith { documentRevision },
        )
    }

    /** Configs needing a render, focused first so it updates earliest. */
    public fun renderQueue(): List<MtPreviewConfig> {
        val stale = configs.filter { isStale(it) }
        val focusedConfig = focused
        return if (focusedConfig != null && focusedConfig in stale) {
            listOf(focusedConfig) + stale.filter { it.id != focusedConfig.id }
        } else {
            stale
        }
    }

    /** Replaces all configs with a matrix, keeping focus when possible. */
    public fun withMatrix(matrix: MtPreviewMatrix): MtPreviewSession {
        val keepFocus =
            matrix.configs.firstOrNull { it.id == focusedId }?.id
                ?: matrix.configs.firstOrNull()?.id
        val keptRendered =
            renderedRevision.filterKeys { id ->
                matrix.configs.any { it.id == id }
            }
        return copy(
            configs = matrix.configs,
            focusedId = keepFocus,
            staleIds =
                matrix.configs
                    .filter { (keptRendered[it.id] ?: -1L) < documentRevision }
                    .map { it.id }
                    .toSet(),
            renderedRevision = keptRendered,
        )
    }

    /** Tiles grouped by target for the compare layout. */
    public fun groupedByTarget(): Map<MtTarget, List<MtPreviewConfig>> = configs.groupBy { it.target }

    public companion object {
        /** Session with one default config per enabled target. */
        public fun forTargets(targets: List<MtTarget>): MtPreviewSession {
            var session = MtPreviewSession()
            for (target in targets) {
                session = session.open(MtPreviewConfig.defaultFor(target))
            }
            return session.copy(focusedId = session.configs.firstOrNull()?.id)
        }
    }
}

/**
 * Layout of preview tiles in the compare area: column count and tile size
 * for a given area, keeping each tile aspect ratio and a minimum tile width.
 */
public data class MtPreviewTileLayout(
    val columns: Int,
    val rows: Int,
    val tileWidth: Double,
    val tileHeight: Double,
    val gap: Double,
) {
    public fun tileRect(index: Int): MtRect {
        val column = index % columns
        val row = index / columns
        return MtRect(
            column * (tileWidth + gap),
            row * (tileHeight + gap),
            tileWidth,
            tileHeight,
        )
    }

    val totalHeight: Double get() = rows * tileHeight + (rows - 1).coerceAtLeast(0) * gap
}

/** Computes a tile layout fitting [count] previews into [areaWidth]. */
public fun mtPreviewTileLayout(
    count: Int,
    areaWidth: Double,
    aspectRatio: Double = 0.5,
    gap: Double = 16.0,
    minTileWidth: Double = 180.0,
    maxColumns: Int = 4,
): MtPreviewTileLayout {
    require(count >= 0) { "count must not be negative" }
    if (count == 0) return MtPreviewTileLayout(0, 0, 0.0, 0.0, gap)
    var columns = 1
    while (columns < minOf(count, maxColumns)) {
        val nextWidth = (areaWidth - gap * columns) / (columns + 1)
        if (nextWidth < minTileWidth) break
        columns++
    }
    val tileWidth = (areaWidth - gap * (columns - 1)) / columns
    val tileHeight = tileWidth / aspectRatio.coerceAtLeast(0.1)
    val rows = (count + columns - 1) / columns
    return MtPreviewTileLayout(columns, rows, tileWidth, tileHeight, gap)
}
