package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/** Device class of a preview preset. */
public enum class MtDeviceClass { PHONE, TABLET, FOLDABLE, DESKTOP, WEB, WATCH, TV }

/** Screen orientation of a preview configuration. */
public enum class MtOrientation {
    PORTRAIT,
    LANDSCAPE,
    ;

    public fun toggled(): MtOrientation = if (this == PORTRAIT) LANDSCAPE else PORTRAIT
}

/** One named device size the preview can emulate. */
public data class MtDevicePreset(
    val id: String,
    val label: String,
    val deviceClass: MtDeviceClass,
    val width: Double,
    val height: Double,
    val density: Double,
) {
    val size: MtSize get() = MtSize(width, height)
    val aspectRatio: Double get() = width / height
    val isLandscapeNative: Boolean get() = width > height

    /** Size in the requested orientation; native landscape presets swap back. */
    public fun sizeIn(orientation: MtOrientation): MtSize {
        val wantLandscape = orientation == MtOrientation.LANDSCAPE
        return if (wantLandscape == isLandscapeNative) size else size.swapped()
    }

    /** Physical pixel size at this density, for export screenshots. */
    public fun pixelSize(orientation: MtOrientation): MtSize {
        val s = sizeIn(orientation)
        return MtSize(s.width * density, s.height * density)
    }

    public fun describe(): String = label + " " + mtFormatSize(size) + " @" + mtFormatNumber(density) + "x"
}

/** Built-in device presets for multi-config preview. */
public object MtDevicePresets {
    /** All presets in picker order. */
    public val all: List<MtDevicePreset> =
        listOf(
            MtDevicePreset("galaxy-a05", "Galaxy A05", MtDeviceClass.PHONE, 360.0, 800.0, 2.0),
            MtDevicePreset("galaxy-s24", "Galaxy S24", MtDeviceClass.PHONE, 360.0, 780.0, 3.0),
            MtDevicePreset("galaxy-z-fold-open", "Galaxy Z Fold open", MtDeviceClass.FOLDABLE, 673.0, 841.0, 2.625),
            MtDevicePreset("galaxy-z-fold-closed", "Galaxy Z Fold closed", MtDeviceClass.FOLDABLE, 344.0, 882.0, 2.625),
            MtDevicePreset("pixel-8", "Pixel 8", MtDeviceClass.PHONE, 412.0, 915.0, 2.625),
            MtDevicePreset("pixel-8-pro", "Pixel 8 Pro", MtDeviceClass.PHONE, 448.0, 997.0, 3.0),
            MtDevicePreset("pixel-7a", "Pixel 7a", MtDeviceClass.PHONE, 412.0, 892.0, 2.625),
            MtDevicePreset("pixel-fold-open", "Pixel Fold open", MtDeviceClass.FOLDABLE, 701.0, 841.0, 2.625),
            MtDevicePreset("iphone-se", "iPhone SE", MtDeviceClass.PHONE, 375.0, 667.0, 2.0),
            MtDevicePreset("iphone-15", "iPhone 15", MtDeviceClass.PHONE, 393.0, 852.0, 3.0),
            MtDevicePreset("iphone-15-pro-max", "iPhone 15 Pro Max", MtDeviceClass.PHONE, 430.0, 932.0, 3.0),
            MtDevicePreset("iphone-14", "iPhone 14", MtDeviceClass.PHONE, 390.0, 844.0, 3.0),
            MtDevicePreset("ipad-mini", "iPad mini", MtDeviceClass.TABLET, 744.0, 1133.0, 2.0),
            MtDevicePreset("ipad-air", "iPad Air", MtDeviceClass.TABLET, 820.0, 1180.0, 2.0),
            MtDevicePreset("ipad-pro-11", "iPad Pro 11", MtDeviceClass.TABLET, 834.0, 1194.0, 2.0),
            MtDevicePreset("ipad-pro-13", "iPad Pro 13", MtDeviceClass.TABLET, 1024.0, 1366.0, 2.0),
            MtDevicePreset("galaxy-tab-s9", "Galaxy Tab S9", MtDeviceClass.TABLET, 800.0, 1280.0, 2.0),
            MtDevicePreset("pixel-tablet", "Pixel Tablet", MtDeviceClass.TABLET, 1280.0, 800.0, 2.0),
            MtDevicePreset("desktop-1280", "Desktop 1280", MtDeviceClass.DESKTOP, 1280.0, 800.0, 1.0),
            MtDevicePreset("desktop-1440", "Desktop 1440", MtDeviceClass.DESKTOP, 1440.0, 900.0, 1.0),
            MtDevicePreset("desktop-1920", "Desktop 1920", MtDeviceClass.DESKTOP, 1920.0, 1080.0, 1.0),
            MtDevicePreset("desktop-2560", "Desktop 2560", MtDeviceClass.DESKTOP, 2560.0, 1440.0, 1.0),
            MtDevicePreset("laptop-1366", "Laptop 1366", MtDeviceClass.DESKTOP, 1366.0, 768.0, 1.0),
            MtDevicePreset("macbook-14", "MacBook 14", MtDeviceClass.DESKTOP, 1512.0, 982.0, 2.0),
            MtDevicePreset("watch-45", "Watch 45mm", MtDeviceClass.WATCH, 198.0, 242.0, 2.0),
            MtDevicePreset("watch-41", "Watch 41mm", MtDeviceClass.WATCH, 176.0, 215.0, 2.0),
            MtDevicePreset("small-phone", "Small phone", MtDeviceClass.PHONE, 320.0, 568.0, 2.0),
            MtDevicePreset("compact-phone", "Compact phone", MtDeviceClass.PHONE, 360.0, 640.0, 2.0),
            MtDevicePreset("large-phone", "Large phone", MtDeviceClass.PHONE, 412.0, 892.0, 2.625),
            MtDevicePreset("web-mobile", "Web mobile", MtDeviceClass.WEB, 390.0, 844.0, 2.0),
            MtDevicePreset("web-tablet", "Web tablet", MtDeviceClass.WEB, 768.0, 1024.0, 2.0),
            MtDevicePreset("web-desktop", "Web desktop", MtDeviceClass.WEB, 1280.0, 720.0, 1.0),
            MtDevicePreset("tv-1080", "TV 1080p", MtDeviceClass.TV, 1920.0, 1080.0, 1.0),
            MtDevicePreset("tv-720", "TV 720p", MtDeviceClass.TV, 1280.0, 720.0, 1.0),
        )

    private val byId: Map<String, MtDevicePreset> = all.associateBy { it.id }

    /** Preset by id, or null for a custom size. */
    public fun byId(id: String): MtDevicePreset? = byId[id]

    /** Presets of one device class. */
    public fun ofClass(deviceClass: MtDeviceClass): List<MtDevicePreset> = all.filter { it.deviceClass == deviceClass }

    /** Default preset for a target: phone for mobile, desktop for web. */
    public fun defaultFor(target: MtTarget): MtDevicePreset =
        when (target) {
            MtTarget.COMPOSE_MP -> byId.getValue("pixel-8")
            MtTarget.FLUTTER -> byId.getValue("pixel-8")
            MtTarget.REACT_NATIVE -> byId.getValue("iphone-15")
            MtTarget.REACT_WEB -> byId.getValue("web-desktop")
            MtTarget.HTML_CSS -> byId.getValue("web-desktop")
            MtTarget.SWIFTUI -> byId.getValue("iphone-15")
            MtTarget.ANDROID_XML -> byId.getValue("galaxy-a05")
        }

    /** Closest preset to an arbitrary size by area difference. */
    public fun closestTo(size: MtSize): MtDevicePreset =
        all.minByOrNull { kotlin.math.abs(it.size.area - size.area) } ?: all.first()

    /** Presets whose width falls in a responsive breakpoint range. */
    public fun inWidthRange(
        minWidth: Double,
        maxWidth: Double,
    ): List<MtDevicePreset> = all.filter { it.width in minWidth..maxWidth }
}

/** Responsive breakpoint buckets used to group preview configurations. */
public enum class MtBreakpoint(
    public val minWidth: Double,
    public val label: String,
) {
    COMPACT(0.0, "Compact"),
    MEDIUM(600.0, "Medium"),
    EXPANDED(840.0, "Expanded"),
    LARGE(1200.0, "Large"),
    EXTRA_LARGE(1600.0, "Extra large"),
    ;

    public companion object {
        /** Bucket for a preview width. */
        public fun forWidth(width: Double): MtBreakpoint = entries.lastOrNull { width >= it.minWidth } ?: COMPACT
    }
}
