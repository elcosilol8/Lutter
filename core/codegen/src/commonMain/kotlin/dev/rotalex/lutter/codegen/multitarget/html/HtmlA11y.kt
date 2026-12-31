package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Accessibility mapping for the HTML backend. Semantic elements carry most
 * meaning natively; this object adds ARIA only where the element alone is
 * insufficient: landmarks, tab semantics, switch and slider state, progress
 * values, dialog modality and decorative hiding.
 */
public object HtmlA11y {
    /** Kinds that are interactive and therefore need an accessible name. */
    public val interactiveKinds: Set<String> =
        setOf(
            "Button",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Chip",
            "Fab",
            "Tabs",
            "ListItem",
        )

    /** Kinds that are purely decorative unless labelled. */
    public val decorativeKinds: Set<String> = setOf("Spacer", "Divider", "Icon")

    /** Explicit ARIA role for a kind, or null when the element implies it. */
    public fun roleFor(node: MtNode): String? =
        when (node.kind) {
            "TopBar" -> "banner"
            "BottomBar" -> "navigation"
            "Tabs" -> "tablist"
            "Dialog" -> if (HtmlValues.bool(node, "modal", true)) "alertdialog" else "dialog"
            "Switch" -> "switch"
            "Progress" -> "progressbar"
            "Badge" -> "status"
            "Fab" -> "button"
            "Chip" -> if (HtmlValues.has(node, "checked") || HtmlValues.has(node, "selected")) "switch" else null
            "List" -> if (HtmlValues.bool(node, "ordered")) null else null
            "Card" -> if (HtmlValues.string(node, "onClick").isNotEmpty()) "button" else null
            "Grid" -> if (HtmlValues.bool(node, "interactive")) "grid" else null
            "Avatar" -> "img"
            "Icon" -> if (labelFor(node) != null) "img" else null
            else -> null
        }

    /**
     * Accessible name for a node from contentDescription, label, text or
     * placeholder, in that priority order. Returns null when unnamed.
     */
    public fun labelFor(node: MtNode): String? {
        val explicit = HtmlValues.firstString(node, "contentDescription", "ariaLabel", "accessibilityLabel")
        if (explicit.isNotEmpty()) return explicit
        val label = HtmlValues.string(node, "label")
        if (label.isNotEmpty() && node.kind in interactiveKinds + setOf("Dialog", "Image", "Avatar", "Icon")) {
            return label
        }
        if (node.kind in setOf("Button", "Chip", "Fab", "ListItem")) {
            val text = HtmlValues.string(node, "text")
            if (text.isNotEmpty()) return text
        }
        if (node.kind == "TextField") {
            val placeholder = HtmlValues.string(node, "placeholder")
            if (placeholder.isNotEmpty()) return placeholder
        }
        if (node.kind == "Image") {
            val alt = HtmlValues.string(node, "alt")
            if (alt.isNotEmpty()) return alt
        }
        return null
    }

    /** Heading level for a Text node from its style or level prop, 1 to 6. */
    public fun headingLevel(node: MtNode): Int? {
        if (node.kind != "Text") return null
        HtmlValues.number(node, "headingLevel")?.let { return it.toInt().coerceIn(1, 6) }
        val style = HtmlValues.string(node, "style").lowercase()
        val variant = HtmlValues.string(node, "variant").lowercase()
        return when {
            style.startsWith("display") || variant == "display" -> 1
            style.startsWith("headline") || variant == "headline" -> 2
            style.startsWith("title") || variant == "title" -> 3
            style == "h1" -> 1
            style == "h2" -> 2
            style == "h3" -> 3
            style == "h4" -> 4
            style == "h5" -> 5
            style == "h6" -> 6
            else -> null
        }
    }

    /** True when the node should be hidden from assistive technology. */
    public fun isDecorative(node: MtNode): Boolean {
        if (HtmlValues.bool(node, "decorative")) return true
        return when (node.kind) {
            "Spacer", "Divider" -> labelFor(node) == null
            "Icon" -> labelFor(node) == null
            "Image" -> HtmlValues.has(node, "alt") && HtmlValues.string(node, "alt").isEmpty()
            else -> false
        }
    }

    /**
     * ARIA and related attributes for a node. Native semantics are preferred:
     * a button element gets no role, a checkbox input keeps its type, and
     * aria-checked is only emitted for switch semantics.
     */
    public fun attributes(
        node: MtNode,
        ctx: HtmlRenderContext,
    ): HtmlAttrs {
        val attrs = HtmlAttrs()
        roleFor(node)?.let { role ->
            val nativeRole =
                when (node.kind) {
                    "Button", "Chip", "Fab" -> role == "button"
                    "BottomBar" -> false
                    else -> false
                }
            if (!nativeRole) attrs["role"] = role
        }
        val label = labelFor(node)
        val needsLabel = node.kind in interactiveKinds || node.kind in setOf("Dialog", "Avatar", "Icon", "Progress")
        if (label != null && needsLabel && node.kind !in setOf("TextField", "Switch", "Checkbox", "Slider")) {
            val visibleText = HtmlValues.string(node, "text")
            if (label != visibleText) attrs["aria-label"] = label
        }
        if (isDecorative(node)) attrs["aria-hidden"] = "true"
        if (!HtmlValues.bool(node, "visible", true)) attrs["hidden"] = null
        if (!HtmlValues.bool(node, "enabled", true) &&
            node.kind !in
            setOf(
                "Button",
                "TextField",
                "Switch",
                "Checkbox",
                "Slider",
                "Chip",
                "Fab",
            )
        ) {
            attrs["aria-disabled"] = "true"
        }
        when (node.kind) {
            "Switch" -> {
                attrs["aria-checked"] = HtmlValues.bool(node, "checked").toString()
            }

            "Chip" -> {
                if (HtmlValues.has(node, "checked") || HtmlValues.has(node, "selected")) {
                    attrs["aria-checked"] =
                        (HtmlValues.bool(node, "checked") || HtmlValues.bool(node, "selected")).toString()
                }
                if (HtmlValues.bool(node, "pressed")) attrs["aria-pressed"] = "true"
            }

            "Progress" -> {
                val min = HtmlValues.number(node, "min") ?: 0.0
                val max = HtmlValues.number(node, "max") ?: 1.0
                val value = HtmlValues.number(node, "value")
                attrs["aria-valuemin"] = HtmlValues.formatNumber(min)
                attrs["aria-valuemax"] = HtmlValues.formatNumber(max)
                if (value != null) {
                    attrs["aria-valuenow"] = HtmlValues.formatNumber(value.coerceIn(min, max))
                    val percent = if (max > min) ((value - min) / (max - min) * 100.0) else 0.0
                    attrs["aria-valuetext"] = HtmlValues.formatNumber(percent) + "%"
                }
            }

            "Slider" -> {
                val min = HtmlValues.number(node, "min") ?: 0.0
                val max = HtmlValues.number(node, "max") ?: 100.0
                attrs["aria-valuemin"] = HtmlValues.formatNumber(min)
                attrs["aria-valuemax"] = HtmlValues.formatNumber(max)
            }

            "Dialog" -> {
                attrs["aria-modal"] = HtmlValues.bool(node, "modal", true).toString()
                label?.let { attrs["aria-label"] = it }
            }

            "Tabs" -> {
                attrs["aria-orientation"] =
                    if (HtmlValues.string(node, "orientation") == "vertical") "vertical" else "horizontal"
            }

            "TopBar", "BottomBar" -> {
                label?.let { attrs["aria-label"] = it }
            }

            "Badge" -> {
                attrs["aria-live"] = "polite"
                label?.let { attrs["aria-label"] = it }
            }

            "List" -> {
                label?.let { attrs["aria-label"] = it }
            }

            "Grid" -> {
                HtmlValues.number(node, "columns")?.let {
                    attrs["aria-colcount"] = it.toInt().toString()
                }
            }
        }
        val describedBy = HtmlValues.string(node, "describedBy")
        if (describedBy.isNotEmpty()) attrs["aria-describedby"] = HtmlEscaping.idFrom(describedBy)
        val live = HtmlValues.string(node, "liveRegion")
        if (live in setOf("polite", "assertive", "off")) attrs["aria-live"] = live
        val tabIndex = HtmlValues.number(node, "tabIndex")?.toInt()
        if (tabIndex != null) attrs["tabindex"] = tabIndex.toString()
        val lang = HtmlValues.string(node, "lang")
        if (lang.isNotEmpty()) attrs["lang"] = lang
        val dir = HtmlValues.string(node, "dir")
        if (dir in setOf("ltr", "rtl", "auto")) attrs["dir"] = dir
        return attrs
    }

    /** Landmark element for a scaffold slot, when one applies. */
    public fun landmarkTag(slot: String?): String? =
        when (slot) {
            "topBar", "header" -> "header"
            "bottomBar", "footer" -> "footer"
            "navigation", "drawer" -> "nav"
            "content", "main" -> "main"
            "sidebar", "aside" -> "aside"
            else -> null
        }

    /**
     * Focusability repair: interactive kinds rendered as non-native elements
     * receive tabindex 0, and disabled interactive elements leave the tab
     * order entirely.
     */
    public fun focusAttrs(
        node: MtNode,
        nativeInteractive: Boolean,
    ): HtmlAttrs {
        val attrs = HtmlAttrs()
        if (!HtmlValues.bool(node, "enabled", true)) {
            if (!nativeInteractive && node.kind in interactiveKinds) attrs["tabindex"] = "-1"
            return attrs
        }
        if (!nativeInteractive && node.kind in interactiveKinds) attrs["tabindex"] = "0"
        return attrs
    }

    /** Minimum touch target warning threshold in CSS pixels. */
    public const val MIN_TOUCH_TARGET_PX: Double = 44.0

    /** True when explicit width and height both meet the touch target size. */
    public fun meetsTouchTarget(node: MtNode): Boolean {
        val width = HtmlValues.number(node, "width")
        val height = HtmlValues.number(node, "height")
        if (width == null && height == null) return true
        return (width ?: MIN_TOUCH_TARGET_PX) >= MIN_TOUCH_TARGET_PX &&
            (height ?: MIN_TOUCH_TARGET_PX) >= MIN_TOUCH_TARGET_PX
    }
}
