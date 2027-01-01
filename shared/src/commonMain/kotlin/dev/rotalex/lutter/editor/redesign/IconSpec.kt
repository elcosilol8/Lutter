package dev.rotalex.lutter.editor.redesign

/**
 * Icon specifications: real Material Icons Extended names.
 *
 * The editor on dev already uses Icons.Filled (and AutoMirrored.Filled
 * for Undo, Redo and ArrowBack) from material-icons-extended, which is a
 * project dependency and stays. The redesign keeps that one family, no
 * emoji and no hand-drawn glyphs. Glyph values below are the exact
 * Icons.Filled names the previews render. Fast Compose bundles only a
 * subset of the extended set (probe-verified): Undo, Redo, DataObject,
 * FindInPage, ScreenRotation and PhoneAndroid are not
 * bundled, so previews avoid them while app code keeps the real icons;
 * entries that differ say so.
 *
 * One icon.
 */
public data class RdIconSpec(
    val id: String,
    val glyph: String,
    val family: String,
) {
    /** Rendered size in dp at [density]. */
    public fun sizeDp(density: RdDensity): Double = if (density == RdDensity.TOUCH) 24.0 else 20.0
}

/** The icon catalogue. */
public object RdIcons {
    /** Grid the glyphs are drawn on, in dp. */
    public const val GRID_DP: Double = 24.0

    /** Stroke width in dp. */
    public const val STROKE_DP: Double = 1.5

    /** All icons. */
    public val all: List<RdIconSpec> =
        listOf(
            RdIconSpec(
                id = "select",
                glyph = "Icons.Filled.TouchApp (app) / Dashboard (preview)",
                family = "Canvas tool",
            ),
            RdIconSpec(
                id = "frame",
                glyph = "Icons.Filled.CropSquare (app) / ViewColumn (preview)",
                family = "Canvas tool",
            ),
            RdIconSpec(
                id = "text",
                glyph = "Icons.Filled.TextFields",
                family = "Canvas tool",
            ),
            RdIconSpec(
                id = "shape",
                glyph = "Icons.Filled.Dashboard",
                family = "Canvas tool",
            ),
            RdIconSpec(
                id = "image",
                glyph = "Icons.Filled.Image",
                family = "Canvas tool",
            ),
            RdIconSpec(
                id = "hand",
                glyph = "Icons.Filled.OpenInNew",
                family = "Canvas tool",
            ),
            RdIconSpec(
                id = "layers",
                glyph = "Icons.Filled.Layers",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "components",
                glyph = "Icons.Filled.Widgets",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "pages",
                glyph = "Icons.Filled.Description",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "code",
                glyph = "Icons.Filled.Code",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "theme",
                glyph = "Icons.Filled.Palette",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "export",
                glyph = "Icons.Filled.FileDownload",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "history",
                glyph = "Icons.Filled.History",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "canvas",
                glyph = "Icons.Filled.Dashboard",
                family = "Navigation",
            ),
            RdIconSpec(
                id = "overflow",
                glyph = "Icons.Filled.MoreVert",
                family = "Chrome",
            ),
            RdIconSpec(
                id = "search",
                glyph = "Icons.Filled.Search",
                family = "Chrome",
            ),
            RdIconSpec(
                id = "undo",
                glyph = "Icons.AutoMirrored.Filled.Undo (app only)",
                family = "Chrome",
            ),
            RdIconSpec(
                id = "redo",
                glyph = "Icons.AutoMirrored.Filled.Redo (app only)",
                family = "Chrome",
            ),
            RdIconSpec(
                id = "zoom-in",
                glyph = "Icons.Filled.Add",
                family = "Chrome",
            ),
            RdIconSpec(
                id = "zoom-out",
                glyph = "Icons.Filled.Close",
                family = "Chrome",
            ),
            RdIconSpec(
                id = "chevron-right",
                glyph = "Icons.Filled.ChevronRight",
                family = "Row",
            ),
            RdIconSpec(
                id = "chevron-down",
                glyph = "Icons.Filled.ExpandMore",
                family = "Row",
            ),
            RdIconSpec(
                id = "check",
                glyph = "Icons.Filled.Check",
                family = "Row",
            ),
            RdIconSpec(
                id = "eye",
                glyph = "Icons.Filled.Visibility",
                family = "Row",
            ),
            RdIconSpec(
                id = "eye-off",
                glyph = "Icons.Filled.VisibilityOff",
                family = "Row",
            ),
            RdIconSpec(
                id = "lock",
                glyph = "Icons.Filled.Lock",
                family = "Row",
            ),
            RdIconSpec(
                id = "plus",
                glyph = "Icons.Filled.Add",
                family = "Action",
            ),
            RdIconSpec(
                id = "copy",
                glyph = "Icons.Filled.ContentCopy",
                family = "Action",
            ),
            RdIconSpec(
                id = "trash",
                glyph = "Icons.Filled.Delete",
                family = "Action",
            ),
            RdIconSpec(
                id = "download",
                glyph = "Icons.Filled.Download",
                family = "Action",
            ),
            RdIconSpec(
                id = "upload",
                glyph = "Icons.Filled.Share",
                family = "Action",
            ),
            RdIconSpec(
                id = "rename",
                glyph = "Icons.Filled.Edit",
                family = "Action",
            ),
            RdIconSpec(
                id = "duplicate",
                glyph = "Icons.Filled.ContentCopy",
                family = "Action",
            ),
            RdIconSpec(
                id = "settings",
                glyph = "Icons.Filled.Settings",
                family = "Action",
            ),
            RdIconSpec(
                id = "warning",
                glyph = "Icons.Filled.Warning",
                family = "Status",
            ),
            RdIconSpec(
                id = "error",
                glyph = "Icons.Filled.Warning",
                family = "Status",
            ),
            RdIconSpec(
                id = "success",
                glyph = "Icons.Filled.CheckCircle",
                family = "Status",
            ),
            RdIconSpec(
                id = "info",
                glyph = "Icons.Filled.Info",
                family = "Status",
            ),
            RdIconSpec(
                id = "drag",
                glyph = "Icons.Filled.DragHandle",
                family = "Row",
            ),
            RdIconSpec(
                id = "link",
                glyph = "Icons.Filled.OpenInNew",
                family = "Row",
            ),
            RdIconSpec(
                id = "external",
                glyph = "Icons.Filled.OpenInNew",
                family = "Row",
            ),
        )

    /** Icon by id, or null. */
    public fun byId(id: String): RdIconSpec? = all.firstOrNull { it.id == id }

    /** Icons in one family. */
    public fun family(name: String): List<RdIconSpec> = all.filter { it.family == name }

    /** Duplicate icon ids. */
    public fun duplicateIds(): List<String> =
        all
            .groupingBy { it.id }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
}
