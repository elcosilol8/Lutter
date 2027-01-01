package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Accessibility mapping: roles, labels, hints, states and values from
 * node properties to the target accessibility vocabulary.
 */
public object DfA11y {
    /**
     * Target role name for a neutral role, or null when the role has no
     * equivalent and must be declared as a loss by the caller.
     */
    public fun role(neutral: String): String? {
        val mapped =
            when (neutral.trim().lowercase()) {
                "button" -> "button"
                "link" -> "link"
                "checkbox" -> "checkbox"
                "switch" -> "switch"
                "slider" -> "slider"
                "textbox" -> "textField"
                "searchbox" -> "searchField"
                "combobox" -> "combobox"
                "list" -> "list"
                "listitem" -> "listItem"
                "tab" -> "tab"
                "tablist" -> "tabList"
                "dialog" -> "dialog"
                "alert" -> "alert"
                "status" -> "liveRegion"
                "progressbar" -> "progressBar"
                "img" -> "image"
                "heading" -> "header"
                "navigation" -> "navigation"
                "banner" -> "banner"
                "main" -> "main"
                "region" -> "region"
                "separator" -> "separator"
                "menu" -> "menu"
                "menuitem" -> "menuItem"
                "radio" -> "radioButton"
                "radiogroup" -> "radioGroup"
                "spinbutton" -> "spinButton"
                "table" -> "table"
                "row" -> "row"
                "cell" -> "cell"
                "group" -> "group"
                "presentation" -> "none"
                "text" -> "text"
                "article" -> "article"
                "toolbar" -> "toolbar"
                "tooltip" -> "tooltip"
                "tree" -> "tree"
                "grid" -> "grid"
                else -> return null
            }
        return if (mapped == "none") null else mapped
    }

    /**
     * Accessibility arguments for a node: label, hint, role and state
     * entries ready to merge into the emitted component.
     */
    public fun args(
        node: MtNode,
        ctx: DfContext,
        defaultRole: String,
    ): List<String> {
        if (!ctx.options.accessibility) return emptyList()
        val result = mutableListOf<String>()
        val label =
            node.prop("accessibilityLabel") ?: node.prop("semanticLabel")
                ?: node.prop("ariaLabel")
        if (label != null) {
            result += "label: " + DfValues.text(label, ctx)
        }
        val hint = node.prop("accessibilityHint") ?: node.prop("hint")
        if (hint != null) {
            result += "hint: " + DfValues.text(hint, ctx)
        }
        val roleValue = (node.prop("role") as? MtValue.Text)?.value ?: defaultRole
        val mappedRole = role(roleValue)
        if (mappedRole != null && roleValue != "presentation") {
            result += "button: " + (mappedRole == "button").toString()
        }
        val hidden = node.prop("accessibilityHidden") ?: node.prop("ariaHidden")
        if (hidden != null) {
            val hiddenExpr = DfValues.bool(hidden, ctx)
            result += "excludeSemantics: " + hiddenExpr
        }
        val disabled = node.prop("enabled")
        if (disabled != null) {
            val enabledExpr = DfValues.bool(disabled, ctx)
            result += "enabled: " + enabledExpr
        }
        val selected = node.prop("selected")
        if (selected != null) {
            val selectedExpr = DfValues.bool(selected, ctx)
            result += "selected: " + selectedExpr
        }
        val checked = node.prop("checked")
        if (checked != null) {
            val checkedExpr = DfValues.bool(checked, ctx)
            result += "checked: " + checkedExpr
        }
        val expanded = node.prop("expanded")
        if (expanded != null) {
            val expandedExpr = DfValues.bool(expanded, ctx)
            result += "expanded: " + expandedExpr
        }
        val valueNow = node.prop("valueNow") ?: node.prop("ariaValueNow")
        if (valueNow != null) {
            val valueExpr = DfValues.number(valueNow, ctx)
            result += "value: " + valueExpr
        }
        val live = node.prop("liveRegion")
        if (live != null) {
            val liveText = DfValues.rawText(live).lowercase()
            result += "liveRegion: " + (liveText == "assertive").toString()
        }
        return result
    }

    /**
     * Minimum touch target size for interactive components.
     */
    public fun minTouchTarget(): Int = 48

    /**
     * True when a declared size meets the minimum touch target.
     */
    public fun meetsTouchTarget(
        width: Double,
        height: Double,
    ): Boolean = width >= minTouchTarget() && height >= minTouchTarget()

    /**
     * Contrast ratio between two ARGB colors, for label legibility
     * checks during generation.
     */
    public fun contrastRatio(
        foreground: Long,
        background: Long,
    ): Double {
        val first = relativeLuminance(foreground)
        val second = relativeLuminance(background)
        val lighter = maxOf(first, second)
        val darker = minOf(first, second)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val raw = ((argb shr shift) and 0xFFL).toDouble() / 255.0
            return if (raw <= 0.03928) {
                raw / 12.92
            } else {
                Math.pow((raw + 0.055) / 1.055, 2.4)
            }
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    /**
     * True when the contrast ratio passes WCAG AA for normal text.
     */
    public fun passesContrast(
        foreground: Long,
        background: Long,
        largeText: Boolean = false,
    ): Boolean = contrastRatio(foreground, background) >= if (largeText) 3.0 else 4.5

    /**
     * Every neutral role with a mapping entry, sorted.
     */
    public fun knownRoles(): List<String> =
        listOf(
            "button",
            "link",
            "checkbox",
            "switch",
            "slider",
            "textbox",
            "searchbox",
            "combobox",
            "list",
            "listitem",
            "tab",
            "tablist",
            "dialog",
            "alert",
            "status",
            "progressbar",
            "img",
            "heading",
            "navigation",
            "banner",
            "main",
            "region",
            "separator",
            "menu",
            "menuitem",
            "radio",
            "radiogroup",
            "spinbutton",
            "table",
            "row",
            "cell",
            "group",
            "presentation",
            "text",
            "article",
            "toolbar",
            "tooltip",
            "tree",
            "grid",
        ).sorted()
}
