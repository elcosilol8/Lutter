
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Values resources, themes, styles and drawable generation.
 *
 * Generates colors.xml from theme tokens and collected literal colors.
 */
internal fun generateAndroidColorsFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
    ctx: AndroidEmitContext,
    night: Boolean = false,
): MtGeneratedFile {
    val colors = linkedMapOf<String, Long>()
    if (night) {
        for ((name, value) in document.theme.tokens) {
            if (value is MtValue.Color && androidIsDarkToken(name)) {
                colors[androidResourceName(androidUnscopedTokenName(name), "token")] = value.argb
            }
        }
    } else {
        colors.putAll(ctx.resources.colors)
    }
    val lines = mutableListOf<String>()
    val children =
        colors.entries.sortedBy { it.key }.map { entry ->
            "    <color name=\"" + entry.key + "\">" + androidHexColor(entry.value) + "</color>"
        }
    lines.addAll(androidXmlElement(0, "resources", emptyList(), children))
    val directory = if (night) "values-night" else "values"
    return MtGeneratedFile(
        options.resourcePath(directory, "colors.xml"),
        androidXmlFile(lines),
    )
}

/** Generates dimens.xml from number tokens and collected dimensions. */
internal fun generateAndroidDimensFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
    ctx: AndroidEmitContext,
): MtGeneratedFile {
    val dimens = linkedMapOf<String, Double>()
    dimens.putAll(ctx.resources.dimens)
    val defaults =
        mapOf(
            "lutter_spacing_xs" to 4.0,
            "lutter_spacing_sm" to 8.0,
            "lutter_spacing_md" to 16.0,
            "lutter_spacing_lg" to 24.0,
            "lutter_spacing_xl" to 32.0,
            "lutter_corner_sm" to 8.0,
            "lutter_corner_md" to 12.0,
            "lutter_corner_lg" to 16.0,
            "lutter_touch_target" to 48.0,
        )
    for ((name, value) in defaults) dimens.putIfAbsent(name, value)
    val children =
        dimens.entries.sortedBy { it.key }.map { entry ->
            "    <dimen name=\"" + entry.key + "\">" + androidDp(entry.value) + "</dimen>"
        }
    val lines = androidXmlElement(0, "resources", emptyList(), children)
    return MtGeneratedFile(
        options.resourcePath("values", "dimens.xml"),
        androidXmlFile(lines),
    )
}

/** Generates strings.xml from collected string resources. */
internal fun generateAndroidStringsFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
    ctx: AndroidEmitContext,
): MtGeneratedFile {
    val strings = linkedMapOf<String, String>()
    strings.putAll(ctx.resources.strings)
    strings.putIfAbsent("app_name", document.name.ifBlank { "Lutter" })
    strings.putIfAbsent(
        "appbar_scrolling_view_behavior",
        "com.google.android.material.appbar.AppBarLayout\$ScrollingViewBehavior",
    )
    val children =
        strings.entries.sortedBy { it.key }.map { entry ->
            "    <string name=\"" + entry.key + "\">" +
                androidEscapeStringResource(entry.value) + "</string>"
        }
    val lines = androidXmlElement(0, "resources", emptyList(), children)
    return MtGeneratedFile(
        options.resourcePath("values", "strings.xml"),
        androidXmlFile(lines),
    )
}

/** Theme items derived from color tokens for one brightness. */
internal fun androidThemeItems(
    document: MtDocument,
    dark: Boolean,
): List<Pair<String, String>> {
    val items = linkedMapOf<String, String>()
    for ((name, value) in document.theme.tokens) {
        if (value !is MtValue.Color) continue
        val scopedDark = androidIsDarkToken(name)
        val scopedLight = androidIsLightToken(name)
        if (dark && scopedLight) continue
        if (!dark && scopedDark) continue
        val unscoped = androidUnscopedTokenName(name)
        val attribute = androidThemeAttribute(unscoped) ?: continue
        val resource = "@color/" + androidResourceName(unscoped, "token")
        val existing = items[attribute]
        if (existing == null || scopedDark || scopedLight) items[attribute] = resource
    }
    return items.entries.map { it.key to it.value }
}

/** Generates themes.xml with a Material 3 day night theme. */
internal fun generateAndroidThemesFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
    night: Boolean = false,
): MtGeneratedFile {
    val parent =
        if (night) {
            "Theme.Material3.Dark.NoActionBar"
        } else if (document.theme.dark) {
            "Theme.Material3.Dark.NoActionBar"
        } else {
            "Theme.Material3.DayNight.NoActionBar"
        }
    val items = mutableListOf<Pair<String, String>>()
    items.addAll(androidThemeItems(document, dark = night || document.theme.dark))
    val names = items.map { it.first }.toSet()
    if ("colorPrimary" !in names) items.add("colorPrimary" to "?attr/colorPrimary")
    if ("android:statusBarColor" !in names) {
        items.add("android:statusBarColor" to "?attr/colorSurface")
    }
    if ("android:navigationBarColor" !in names) {
        items.add("android:navigationBarColor" to "?attr/colorSurface")
    }
    items.add("android:windowLightStatusBar" to if (night || document.theme.dark) "false" else "true")
    val font = document.resources.firstOrNull { it.kind in setOf("font", "fontFamily") }
    if (font != null) {
        items.add("android:fontFamily" to "@font/" + androidResourceName(font.name, "font"))
    }
    val children =
        items.map { item ->
            "        <item name=\"" + item.first + "\">" +
                androidEscapeXmlText(item.second) + "</item>"
        }
    val styleLines =
        androidXmlElement(
            1,
            "style",
            listOf(
                androidAttr("name", options.themeName),
                androidAttr("parent", parent),
            ),
            children,
        )
    val lines = androidXmlElement(0, "resources", emptyList(), styleLines)
    val directory = if (night) "values-night" else "values"
    return MtGeneratedFile(
        options.resourcePath(directory, "themes.xml"),
        androidXmlFile(lines),
    )
}

/** Generates styles.xml with shape, badge and text helper styles. */
internal fun generateAndroidStylesFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val styles = mutableListOf<List<String>>()
    styles.add(
        androidStyleLines(
            "LutterShapeAppearance.Circle",
            "",
            listOf("cornerFamily" to "rounded", "cornerSize" to "50%"),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterShapeAppearance.Rounded",
            "",
            listOf("cornerFamily" to "rounded", "cornerSize" to "@dimen/lutter_corner_md"),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterText.Headline",
            "TextAppearance.Material3.HeadlineSmall",
            listOf("android:textColor" to "?attr/colorOnSurface"),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterText.Body",
            "TextAppearance.Material3.BodyLarge",
            listOf("android:textColor" to "?attr/colorOnSurface"),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterText.Caption",
            "TextAppearance.Material3.BodySmall",
            listOf("android:textColor" to "?attr/colorOnSurfaceVariant"),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterCard",
            "Widget.Material3.CardView.Elevated",
            listOf(
                "cardCornerRadius" to "@dimen/lutter_corner_lg",
                "cardElevation" to "2dp",
                "contentPadding" to "@dimen/lutter_spacing_md",
            ),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterButton",
            "Widget.Material3.Button",
            listOf(
                "android:minHeight" to "@dimen/lutter_touch_target",
                "cornerRadius" to "@dimen/lutter_corner_md",
            ),
        ),
    )
    styles.add(
        androidStyleLines(
            "LutterToolbar",
            "Widget.Material3.Toolbar",
            listOf(
                "android:background" to "?attr/colorSurface",
                "titleTextAppearance" to "@style/TextAppearance.Material3.TitleLarge",
            ),
        ),
    )
    for ((name, value) in document.theme.tokens) {
        val key = androidCatalogKey(androidUnscopedTokenName(name))
        if (value is MtValue.Number && key.contains("radius")) {
            styles.add(
                androidStyleLines(
                    "LutterShape." + androidPascalCase(name, "Token"),
                    "",
                    listOf(
                        "cornerFamily" to "rounded",
                        "cornerSize" to androidDp(value.value),
                    ),
                ),
            )
        }
    }
    val children = styles.flatten()
    val lines = androidXmlElement(0, "resources", emptyList(), children)
    return MtGeneratedFile(
        options.resourcePath("values", "styles.xml"),
        androidXmlFile(lines),
    )
}

/** One style element with items. */
internal fun androidStyleLines(
    name: String,
    parent: String,
    items: List<Pair<String, String>>,
): List<String> {
    val attributes = mutableListOf(androidAttr("name", name))
    if (parent.isNotEmpty()) attributes.add(androidAttr("parent", parent))
    val children =
        items.map { item ->
            "        <item name=\"" + item.first + "\">" +
                androidEscapeXmlText(item.second) + "</item>"
        }
    return androidXmlElement(1, "style", attributes, children)
}

/** Generates the badge background drawable. */
internal fun generateAndroidBadgeDrawable(options: AndroidXmlBackendOptions): MtGeneratedFile {
    val lines =
        androidXmlElement(
            0,
            "shape",
            listOf(
                androidAttr(
                    "xmlns:android",
                    "http:" + "/" + "/schemas.android.com/apk/res/android",
                ),
                androidAttr("android:shape", "rectangle"),
            ),
            listOf(
                "    <corners android:radius=\"8dp\" />",
                "    <solid android:color=\"?attr/colorError\" />",
                "    <padding android:left=\"4dp\" android:top=\"1dp\" android:right=\"4dp\" android:bottom=\"1dp\" />",
            ),
        )
    return MtGeneratedFile(
        options.resourcePath("drawable", "lutter_badge_background.xml"),
        androidXmlFile(lines),
    )
}

/** Generates the remote image placeholder drawable. */
internal fun generateAndroidPlaceholderDrawable(options: AndroidXmlBackendOptions): MtGeneratedFile {
    val lines =
        androidXmlElement(
            0,
            "shape",
            listOf(
                androidAttr(
                    "xmlns:android",
                    "http:" + "/" + "/schemas.android.com/apk/res/android",
                ),
                androidAttr("android:shape", "rectangle"),
            ),
            listOf(
                "    <corners android:radius=\"12dp\" />",
                "    <solid android:color=\"?attr/colorSurfaceVariant\" />",
                "    <stroke android:width=\"1dp\" android:color=\"?attr/colorOutlineVariant\" />",
            ),
        )
    return MtGeneratedFile(
        options.resourcePath("drawable", "lutter_image_placeholder.xml"),
        androidXmlFile(lines),
    )
}

/**
 * Generates a placeholder vector drawable for one icon.
 *
 * Icon artwork is not part of the IR, so a neutral geometric mark is emitted
 * and declared as a loss; projects replace these files with real icons.
 */
internal fun generateAndroidIconDrawable(
    options: AndroidXmlBackendOptions,
    drawableName: String,
): MtGeneratedFile {
    val seed = drawableName.hashCode() and 0x7fffffff
    val inset = 3 + seed % 4
    val path =
        "M" + inset + "," + inset + "h" + (24 - inset * 2) +
            "v" + (24 - inset * 2) + "h-" + (24 - inset * 2) + "z"
    val lines =
        androidXmlElement(
            0,
            "vector",
            listOf(
                androidAttr(
                    "xmlns:android",
                    "http:" + "/" + "/schemas.android.com/apk/res/android",
                ),
                androidAttr("android:width", "24dp"),
                androidAttr("android:height", "24dp"),
                androidAttr("android:viewportWidth", "24"),
                androidAttr("android:viewportHeight", "24"),
                androidAttr("android:tint", "?attr/colorOnSurfaceVariant"),
            ),
            listOf(
                "    <path android:fillColor=\"@android:color/white\" android:pathData=\"" + path + "\" />",
            ),
        )
    return MtGeneratedFile(
        options.resourcePath("drawable", drawableName + ".xml"),
        androidXmlFile(lines),
    )
}

/** Generates font family resources for declared fonts. */
internal fun generateAndroidFontFiles(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): List<MtGeneratedFile> {
    val files = mutableListOf<MtGeneratedFile>()
    for (resource in document.resources) {
        if (resource.kind !in setOf("font", "fontFamily")) continue
        val name = androidResourceName(resource.name, "font")
        val lines =
            androidXmlElement(
                0,
                "font-family",
                listOf(
                    androidAttr(
                        "xmlns:android",
                        "http:" + "/" + "/schemas.android.com/apk/res/android",
                    ),
                ),
                listOf(
                    "    <font android:fontStyle=\"normal\" android:fontWeight=\"400\" android:font=\"@font/" + name +
                        "_regular\" />",
                    "    <font android:fontStyle=\"normal\" android:fontWeight=\"700\" android:font=\"@font/" + name +
                        "_bold\" />",
                ),
            )
        files.add(
            MtGeneratedFile(
                options.resourcePath("font", name + ".xml"),
                androidXmlFile(lines),
            ),
        )
    }
    return files
}
