package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Support level of a node kind on one target.
 */
public enum class DeepSupportLevel { FULL, PARTIAL, UNSUPPORTED }

/**
 * One cell of the kind by target capability matrix.
 */
public data class DeepCapability(
    val kind: String,
    val target: MtTarget,
    val level: DeepSupportLevel,
    val note: String = "",
)

/**
 * Capability matrix with loss estimation for a document per target.
 */
public object DeepCapabilities {
    /**
     * Every matrix cell, kind-major then target order.
     */
    public val matrix: List<DeepCapability> =
        listOf(
            DeepCapability(
                kind = "Column",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Column",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Column",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Column",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Column",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Column",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Column",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Row",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Box",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Text",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Button",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.PARTIAL,
                note = "remote loading needs AsyncImage wiring",
            ),
            DeepCapability(
                kind = "Image",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Icon",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "vector drawable conversion required",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TextField",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.PARTIAL,
                note = "no native switch element, custom rendering",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Switch",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.PARTIAL,
                note = "toggle style differs from checkbox",
            ),
            DeepCapability(
                kind = "Checkbox",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.PARTIAL,
                note = "step labels are not rendered",
            ),
            DeepCapability(
                kind = "Slider",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "step behavior differs in SeekBar",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Card",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.PARTIAL,
                note = "virtualization is not automatic",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "List",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "requires RecyclerView adapter generation",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ListItem",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "sticky behavior varies by browser",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "TopBar",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "fixed positioning overlaps content",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "BottomBar",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "tab semantics need scripted behavior",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.PARTIAL,
                note = "TabView paging style differs",
            ),
            DeepCapability(
                kind = "Tabs",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Chip",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "requires Material ChipGroup",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.PARTIAL,
                note = "absolute positioning over navigation bars",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "floating placement needs manual positioning",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Fab",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "requires Material components dependency",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.PARTIAL,
                note = "modal presentation is platform-specific",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "native dialog element styling is limited",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Dialog",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Spacer",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Divider",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Progress",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "indeterminate tinting is theme-bound",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Avatar",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "circular crop needs a shape drawable",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "positioning needs a positioned parent",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Badge",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scaffold",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Scroll",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "nested scrolling needs explicit containers",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.PARTIAL,
                note = "LazyVGrid column sizing differs",
            ),
            DeepCapability(
                kind = "Grid",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "GridLayout spans differ from neutral columns",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "ComponentInstance",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "expands inline, no component boundary",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "both branches render, one hidden",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Conditional",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "visibility toggling only, no branch swap",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.COMPOSE_MP,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.FLUTTER,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.REACT_NATIVE,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.REACT_WEB,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.HTML_CSS,
                level = DeepSupportLevel.PARTIAL,
                note = "items render statically without data binding",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.SWIFTUI,
                level = DeepSupportLevel.FULL,
                note = "",
            ),
            DeepCapability(
                kind = "Repeat",
                target = MtTarget.ANDROID_XML,
                level = DeepSupportLevel.PARTIAL,
                note = "requires RecyclerView adapter generation",
            ),
        )

    /**
     * Capability of one kind on one target, full when unlisted.
     */
    public fun capability(
        kind: String,
        target: MtTarget,
    ): DeepCapability =
        matrix.firstOrNull { it.kind == kind && it.target == target }
            ?: DeepCapability(kind, target, DeepSupportLevel.FULL)

    /**
     * Kinds with partial support on a target.
     */
    public fun partialKinds(target: MtTarget): List<DeepCapability> =
        matrix.filter { it.target == target && it.level == DeepSupportLevel.PARTIAL }

    /**
     * Fidelity score from 0 to 1 for generating a document on a target.
     */
    public fun fidelity(
        document: MtDocument,
        target: MtTarget,
    ): Double {
        val contexts = DeepTree.documentContexts(document)
        if (contexts.isEmpty()) return 1.0
        val score =
            contexts.sumOf { ctx ->
                when (capability(ctx.node.kind, target).level) {
                    DeepSupportLevel.FULL -> 1.0
                    DeepSupportLevel.PARTIAL -> 0.6
                    DeepSupportLevel.UNSUPPORTED -> 0.0
                }
            }
        return score / contexts.size
    }

    /**
     * Fidelity for every target, best first.
     */
    public fun fidelityRanking(document: MtDocument): List<Pair<MtTarget, Double>> =
        MtTarget.entries
            .map { it to fidelity(document, it) }
            .sortedByDescending { it.second }

    /**
     * Loss notes a document would incur on a target, deduplicated.
     */
    public fun losses(
        document: MtDocument,
        target: MtTarget,
    ): List<String> =
        DeepTree
            .documentContexts(document)
            .map { capability(it.node.kind, target) }
            .filter { it.level != DeepSupportLevel.FULL }
            .map { it.kind + ": " + it.note }
            .distinct()
            .sorted()

    /**
     * Best target for a document by fidelity, ties broken by declaration order.
     */
    public fun bestTarget(document: MtDocument): MtTarget = fidelityRanking(document).first().first

    /**
     * Markdown matrix table with one row per kind.
     */
    public fun markdownMatrix(): String {
        val header = "| Kind | " + MtTarget.entries.joinToString(" | ") { it.slug } + " |"
        val separator = "| --- | " + MtTarget.entries.joinToString(" | ") { "---" } + " |"
        val rows =
            matrix.map { it.kind }.distinct().map { kind ->
                "| " + kind + " | " +
                    MtTarget.entries.joinToString(" | ") { target ->
                        when (capability(kind, target).level) {
                            DeepSupportLevel.FULL -> "full"
                            DeepSupportLevel.PARTIAL -> "partial"
                            DeepSupportLevel.UNSUPPORTED -> "none"
                        }
                    } + " |"
            }
        return (listOf(header, separator) + rows).joinToString("\n")
    }
}
