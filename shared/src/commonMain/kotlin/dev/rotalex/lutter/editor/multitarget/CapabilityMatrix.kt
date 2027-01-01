package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * How faithfully one target can express one node kind or property.
 *
 * FULL means a native construct exists, PARTIAL means a native construct
 * exists but some properties are dropped, EMULATED means the backend builds
 * the effect from primitives, UNSUPPORTED means the node is omitted or
 * replaced by a placeholder and the loss must be shown to the user.
 */
public enum class MtSupport {
    FULL,
    PARTIAL,
    EMULATED,
    UNSUPPORTED,
    ;

    /** True when generation can produce something visible for the node. */
    public val isRenderable: Boolean get() = this != UNSUPPORTED

    /** True when the user must be told about a visible loss. */
    public val isLossy: Boolean get() = this == PARTIAL || this == EMULATED || this == UNSUPPORTED

    /** Severity rank used to sort losses, higher is worse. */
    public val lossRank: Int
        get() =
            when (this) {
                FULL -> 0
                EMULATED -> 1
                PARTIAL -> 2
                UNSUPPORTED -> 3
            }
}

/** One cell of the capability matrix: support level plus the fallback used. */
public data class MtCapability(
    val target: MtTarget,
    val kind: String,
    val support: MtSupport,
    val fallback: String = "",
) {
    /** Human readable one-line summary for the losses panel. */
    public fun summary(): String =
        when (support) {
            MtSupport.FULL -> kind + " is native"
            MtSupport.EMULATED -> kind + " is emulated with " + fallback
            MtSupport.PARTIAL -> kind + " is partial, fallback: " + fallback
            MtSupport.UNSUPPORTED -> kind + " is unsupported, fallback: " + fallback
        }
}

/**
 * Static capability matrix for every node kind on every target.
 *
 * The editor uses it before generation to warn about losses, to badge the
 * palette per target, and to explain diagnostics. Backends remain the source
 * of truth for what they emit; this matrix is the editor-side prediction and
 * any mismatch surfaces as a diagnostic after generation.
 */
public object MtCapabilityMatrix {
    /** All node kinds known to the editor, in palette order. */
    public val kinds: List<String> =
        listOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

    /** Every capability cell, grouped by kind then target. */
    public val cells: List<MtCapability> =
        listOf(
            MtCapability(MtTarget.COMPOSE_MP, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Column", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Row", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Box", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Text", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Button", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Image", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Icon", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Icon", MtSupport.PARTIAL, "icon font or vector asset"),
            MtCapability(MtTarget.REACT_NATIVE, "Icon", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Icon", MtSupport.PARTIAL, "icon font or vector asset"),
            MtCapability(MtTarget.HTML_CSS, "Icon", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Icon", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Icon", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "TextField", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Switch", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Switch", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Switch", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Switch", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Switch", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Switch", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Switch", MtSupport.PARTIAL, "checkbox styled as switch"),
            MtCapability(MtTarget.COMPOSE_MP, "Checkbox", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Checkbox", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Checkbox", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Checkbox", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Checkbox", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Checkbox", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Checkbox", MtSupport.PARTIAL, "toggle control"),
            MtCapability(MtTarget.COMPOSE_MP, "Slider", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Slider", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Slider", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Slider", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Slider", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Slider", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Slider", MtSupport.PARTIAL, "seek bar"),
            MtCapability(MtTarget.COMPOSE_MP, "Card", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Card", MtSupport.EMULATED, "container with elevation"),
            MtCapability(MtTarget.REACT_NATIVE, "Card", MtSupport.PARTIAL, "container with elevation"),
            MtCapability(MtTarget.REACT_WEB, "Card", MtSupport.EMULATED, "container with elevation"),
            MtCapability(MtTarget.HTML_CSS, "Card", MtSupport.EMULATED, "container with elevation"),
            MtCapability(MtTarget.SWIFTUI, "Card", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Card", MtSupport.EMULATED, "container with elevation"),
            MtCapability(MtTarget.COMPOSE_MP, "List", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "List", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "List", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "List", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "List", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "List", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "List", MtSupport.EMULATED, "scrolling column"),
            MtCapability(MtTarget.COMPOSE_MP, "ListItem", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "ListItem", MtSupport.PARTIAL, "row layout"),
            MtCapability(MtTarget.REACT_NATIVE, "ListItem", MtSupport.PARTIAL, "row layout"),
            MtCapability(MtTarget.REACT_WEB, "ListItem", MtSupport.PARTIAL, "row layout"),
            MtCapability(MtTarget.HTML_CSS, "ListItem", MtSupport.PARTIAL, "row layout"),
            MtCapability(MtTarget.SWIFTUI, "ListItem", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "ListItem", MtSupport.EMULATED, "row layout"),
            MtCapability(MtTarget.COMPOSE_MP, "TopBar", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "TopBar", MtSupport.EMULATED, "header container"),
            MtCapability(MtTarget.REACT_NATIVE, "TopBar", MtSupport.PARTIAL, "header container"),
            MtCapability(MtTarget.REACT_WEB, "TopBar", MtSupport.EMULATED, "header container"),
            MtCapability(MtTarget.HTML_CSS, "TopBar", MtSupport.EMULATED, "header container"),
            MtCapability(MtTarget.SWIFTUI, "TopBar", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "TopBar", MtSupport.EMULATED, "header container"),
            MtCapability(MtTarget.COMPOSE_MP, "BottomBar", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "BottomBar", MtSupport.EMULATED, "footer container"),
            MtCapability(MtTarget.REACT_NATIVE, "BottomBar", MtSupport.PARTIAL, "footer container"),
            MtCapability(MtTarget.REACT_WEB, "BottomBar", MtSupport.EMULATED, "footer container"),
            MtCapability(MtTarget.HTML_CSS, "BottomBar", MtSupport.EMULATED, "footer container"),
            MtCapability(MtTarget.SWIFTUI, "BottomBar", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "BottomBar", MtSupport.EMULATED, "footer container"),
            MtCapability(MtTarget.COMPOSE_MP, "Tabs", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Tabs", MtSupport.PARTIAL, "segmented control"),
            MtCapability(MtTarget.REACT_NATIVE, "Tabs", MtSupport.PARTIAL, "segmented control"),
            MtCapability(MtTarget.REACT_WEB, "Tabs", MtSupport.PARTIAL, "segmented control"),
            MtCapability(MtTarget.HTML_CSS, "Tabs", MtSupport.PARTIAL, "segmented control"),
            MtCapability(MtTarget.SWIFTUI, "Tabs", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Tabs", MtSupport.EMULATED, "segmented control"),
            MtCapability(MtTarget.COMPOSE_MP, "Chip", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Chip", MtSupport.EMULATED, "pill button"),
            MtCapability(MtTarget.REACT_NATIVE, "Chip", MtSupport.PARTIAL, "pill button"),
            MtCapability(MtTarget.REACT_WEB, "Chip", MtSupport.EMULATED, "pill button"),
            MtCapability(MtTarget.HTML_CSS, "Chip", MtSupport.EMULATED, "pill button"),
            MtCapability(MtTarget.SWIFTUI, "Chip", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Chip", MtSupport.EMULATED, "pill button"),
            MtCapability(MtTarget.COMPOSE_MP, "Fab", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Fab", MtSupport.EMULATED, "floating button overlay"),
            MtCapability(MtTarget.REACT_NATIVE, "Fab", MtSupport.PARTIAL, "floating button overlay"),
            MtCapability(MtTarget.REACT_WEB, "Fab", MtSupport.PARTIAL, "floating button overlay"),
            MtCapability(MtTarget.HTML_CSS, "Fab", MtSupport.EMULATED, "floating button overlay"),
            MtCapability(MtTarget.SWIFTUI, "Fab", MtSupport.UNSUPPORTED, "floating button overlay"),
            MtCapability(MtTarget.ANDROID_XML, "Fab", MtSupport.EMULATED, "floating button overlay"),
            MtCapability(MtTarget.COMPOSE_MP, "Dialog", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Dialog", MtSupport.PARTIAL, "modal overlay"),
            MtCapability(MtTarget.REACT_NATIVE, "Dialog", MtSupport.PARTIAL, "modal overlay"),
            MtCapability(MtTarget.REACT_WEB, "Dialog", MtSupport.PARTIAL, "modal overlay"),
            MtCapability(MtTarget.HTML_CSS, "Dialog", MtSupport.PARTIAL, "modal overlay"),
            MtCapability(MtTarget.SWIFTUI, "Dialog", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Dialog", MtSupport.PARTIAL, "modal overlay"),
            MtCapability(MtTarget.COMPOSE_MP, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Spacer", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Divider", MtSupport.FULL, ""),
            MtCapability(MtTarget.COMPOSE_MP, "Progress", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Progress", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Progress", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Progress", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Progress", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Progress", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Progress", MtSupport.PARTIAL, "progress bar"),
            MtCapability(MtTarget.COMPOSE_MP, "Avatar", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Avatar", MtSupport.EMULATED, "circular image"),
            MtCapability(MtTarget.REACT_NATIVE, "Avatar", MtSupport.PARTIAL, "circular image"),
            MtCapability(MtTarget.REACT_WEB, "Avatar", MtSupport.EMULATED, "circular image"),
            MtCapability(MtTarget.HTML_CSS, "Avatar", MtSupport.EMULATED, "circular image"),
            MtCapability(MtTarget.SWIFTUI, "Avatar", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Avatar", MtSupport.EMULATED, "circular image"),
            MtCapability(MtTarget.COMPOSE_MP, "Badge", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Badge", MtSupport.EMULATED, "overlay label"),
            MtCapability(MtTarget.REACT_NATIVE, "Badge", MtSupport.PARTIAL, "overlay label"),
            MtCapability(MtTarget.REACT_WEB, "Badge", MtSupport.EMULATED, "overlay label"),
            MtCapability(MtTarget.HTML_CSS, "Badge", MtSupport.EMULATED, "overlay label"),
            MtCapability(MtTarget.SWIFTUI, "Badge", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Badge", MtSupport.EMULATED, "overlay label"),
            MtCapability(MtTarget.COMPOSE_MP, "Scaffold", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Scaffold", MtSupport.EMULATED, "screen container"),
            MtCapability(MtTarget.REACT_NATIVE, "Scaffold", MtSupport.PARTIAL, "screen container"),
            MtCapability(MtTarget.REACT_WEB, "Scaffold", MtSupport.EMULATED, "screen container"),
            MtCapability(MtTarget.HTML_CSS, "Scaffold", MtSupport.EMULATED, "screen container"),
            MtCapability(MtTarget.SWIFTUI, "Scaffold", MtSupport.UNSUPPORTED, "screen container"),
            MtCapability(MtTarget.ANDROID_XML, "Scaffold", MtSupport.EMULATED, "screen container"),
            MtCapability(MtTarget.COMPOSE_MP, "Scroll", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Scroll", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Scroll", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Scroll", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Scroll", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Scroll", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Scroll", MtSupport.EMULATED, "scroll container"),
            MtCapability(MtTarget.COMPOSE_MP, "Grid", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "Grid", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "Grid", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "Grid", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "Grid", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "Grid", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "Grid", MtSupport.EMULATED, "lazy grid"),
            MtCapability(MtTarget.COMPOSE_MP, "ComponentInstance", MtSupport.FULL, ""),
            MtCapability(MtTarget.FLUTTER, "ComponentInstance", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_NATIVE, "ComponentInstance", MtSupport.FULL, ""),
            MtCapability(MtTarget.REACT_WEB, "ComponentInstance", MtSupport.FULL, ""),
            MtCapability(MtTarget.HTML_CSS, "ComponentInstance", MtSupport.FULL, ""),
            MtCapability(MtTarget.SWIFTUI, "ComponentInstance", MtSupport.FULL, ""),
            MtCapability(MtTarget.ANDROID_XML, "ComponentInstance", MtSupport.UNSUPPORTED, "inlined component tree"),
            MtCapability(MtTarget.COMPOSE_MP, "Conditional", MtSupport.PARTIAL, "visibility binding"),
            MtCapability(MtTarget.FLUTTER, "Conditional", MtSupport.PARTIAL, "visibility binding"),
            MtCapability(MtTarget.REACT_NATIVE, "Conditional", MtSupport.PARTIAL, "visibility binding"),
            MtCapability(MtTarget.REACT_WEB, "Conditional", MtSupport.PARTIAL, "visibility binding"),
            MtCapability(MtTarget.HTML_CSS, "Conditional", MtSupport.PARTIAL, "visibility binding"),
            MtCapability(MtTarget.SWIFTUI, "Conditional", MtSupport.PARTIAL, "visibility binding"),
            MtCapability(MtTarget.ANDROID_XML, "Conditional", MtSupport.UNSUPPORTED, "visibility binding"),
            MtCapability(MtTarget.COMPOSE_MP, "Repeat", MtSupport.PARTIAL, "repeated template"),
            MtCapability(MtTarget.FLUTTER, "Repeat", MtSupport.PARTIAL, "repeated template"),
            MtCapability(MtTarget.REACT_NATIVE, "Repeat", MtSupport.PARTIAL, "repeated template"),
            MtCapability(MtTarget.REACT_WEB, "Repeat", MtSupport.PARTIAL, "repeated template"),
            MtCapability(MtTarget.HTML_CSS, "Repeat", MtSupport.PARTIAL, "repeated template"),
            MtCapability(MtTarget.SWIFTUI, "Repeat", MtSupport.PARTIAL, "repeated template"),
            MtCapability(MtTarget.ANDROID_XML, "Repeat", MtSupport.UNSUPPORTED, "repeated template"),
        )

    private val index: Map<Pair<MtTarget, String>, MtCapability> =
        cells.associateBy { it.target to it.kind }

    /** Capability of [kind] on [target]; unknown kinds are unsupported. */
    public fun capability(
        target: MtTarget,
        kind: String,
    ): MtCapability = index[target to kind] ?: MtCapability(target, kind, MtSupport.UNSUPPORTED, "placeholder box")

    /** Support level of [kind] on [target]. */
    public fun support(
        target: MtTarget,
        kind: String,
    ): MtSupport = capability(target, kind).support

    /** True when [kind] renders natively on [target]. */
    public fun isNative(
        target: MtTarget,
        kind: String,
    ): Boolean = support(target, kind) == MtSupport.FULL

    /** All kinds that are lossy on [target], worst first. */
    public fun lossyKinds(target: MtTarget): List<MtCapability> =
        cells
            .filter { it.target == target && it.support.isLossy }
            .sortedWith(compareByDescending<MtCapability> { it.support.lossRank }.thenBy { it.kind })

    /** All kinds fully supported on [target]. */
    public fun nativeKinds(target: MtTarget): List<String> =
        cells.filter { it.target == target && it.support == MtSupport.FULL }.map { it.kind }

    /** Fraction of known kinds fully supported on [target], 0 to 1. */
    public fun coverage(target: MtTarget): Double = nativeKinds(target).size.toDouble() / kinds.size.toDouble()

    /** Targets where [kind] is fully supported. */
    public fun nativeTargets(kind: String): List<MtTarget> = MtTarget.entries.filter { isNative(it, kind) }

    /** Targets where [kind] cannot render at all. */
    public fun unsupportedTargets(kind: String): List<MtTarget> =
        MtTarget.entries.filter { support(it, kind) == MtSupport.UNSUPPORTED }

    /** Worst support level of [kind] across [targets]. */
    public fun worstSupport(
        kind: String,
        targets: List<MtTarget>,
    ): MtSupport = targets.map { support(it, kind) }.maxByOrNull { it.lossRank } ?: MtSupport.FULL

    /** Best support level of [kind] across [targets]. */
    public fun bestSupport(
        kind: String,
        targets: List<MtTarget>,
    ): MtSupport = targets.map { support(it, kind) }.minByOrNull { it.lossRank } ?: MtSupport.UNSUPPORTED
}
