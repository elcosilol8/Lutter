package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Semantic element selection beyond the per-kind default element. */
public object HcSemantic {
    /** Heading element for a text style and nesting depth. */
    public fun headingElement(
        style: String,
        depth: Int,
    ): String? =
        when (style) {
            "display", "title" -> "h" + depth.coerceIn(1, 6)
            "headline" -> "h" + (depth + 1).coerceIn(1, 6)
            "subtitle" -> "h" + (depth + 2).coerceIn(1, 6)
            else -> null
        }

    /** Landmark element for a container slot or role hint. */
    public fun landmarkElement(node: MtNode): String? {
        val slot = node.slot ?: ""
        val hint = HcProps.text(node, "landmark")
        return when {
            hint in setOf("main", "nav", "header", "footer", "aside", "section", "article", "form", "search") -> hint
            slot == "topBar" -> "header"
            slot == "bottomBar" -> "nav"
            slot == "drawer" -> "aside"
            slot == "content" -> "main"
            slot == "footer" -> "footer"
            node.kind == "Scaffold" -> "div"
            else -> null
        }
    }

    /** Element for a text node considering style, quote and code hints. */
    public fun textElement(
        node: MtNode,
        depth: Int,
    ): String {
        val style = HcProps.text(node, "style", "body")
        headingElement(style, depth)?.let { return it }
        return when {
            HcProps.bool(node, "quote") || style == "quote" -> "blockquote"
            HcProps.bool(node, "code") || style == "mono" -> "code"
            HcProps.bool(node, "inline") -> "span"
            style == "caption" -> "small"
            style == "label" -> "span"
            else -> "p"
        }
    }

    /** Element for a button-like node: anchor when it navigates. */
    public fun actionElement(
        node: MtNode,
        fallback: String,
    ): String = if (HcProps.text(node, "route").isNotBlank() && !HcProps.bool(node, "loading")) "a" else fallback

    /** List element considering ordered and definition hints. */
    public fun listElement(node: MtNode): String =
        when {
            HcProps.bool(node, "ordered") -> "ol"
            HcProps.text(node, "variant") == "definition" -> "dl"
            else -> "ul"
        }

    /** Input type for a text field from its inputType prop. */
    public fun inputType(node: MtNode): String {
        if (HcProps.bool(node, "multiline")) return "textarea"
        return when (HcProps.text(node, "inputType", "text").lowercase()) {
            "email" -> "email"
            "password" -> "password"
            "number", "decimal" -> "number"
            "phone", "tel" -> "tel"
            "url" -> "url"
            "search" -> "search"
            "date" -> "date"
            "time" -> "time"
            "datetime" -> "datetime-local"
            else -> "text"
        }
    }

    /** Autocomplete token for a text field purpose hint. */
    public fun autocomplete(node: MtNode): String? {
        val purpose = HcProps.text(node, "autocomplete").lowercase()
        val label = HcProps.text(node, "label").lowercase()
        return when {
            purpose.isNotBlank() -> purpose
            "email" in label -> "email"
            "password" in label -> "current-password"
            "name" in label -> "name"
            "phone" in label || "tel" in label -> "tel"
            "address" in label -> "street-address"
            "postal" in label || "zip" in label -> "postal-code"
            "country" in label -> "country-name"
            "username" in label -> "username"
            else -> null
        }
    }

    /** Input mode hint for virtual keyboards. */
    public fun inputMode(node: MtNode): String? =
        when (HcProps.text(node, "inputType").lowercase()) {
            "number" -> "numeric"
            "decimal" -> "decimal"
            "phone", "tel" -> "tel"
            "email" -> "email"
            "url" -> "url"
            "search" -> "search"
            else -> null
        }

    /** True when a container should render as a form element. */
    public fun isForm(node: MtNode): Boolean {
        if (HcProps.bool(node, "form")) return true
        var fields = 0
        var submits = 0
        hcWalk(node) { current, _ ->
            if (current.kind in setOf("TextField", "Switch", "Checkbox", "Slider")) fields++
            if (current.kind == "Button" && HcProps.text(current, "onClick") == "submit") submits++
        }
        return fields >= 2 && submits >= 1
    }

    /** Sectioning element for a card considering article hints. */
    public fun cardElement(node: MtNode): String =
        when {
            HcProps.bool(node, "article") -> "article"
            HcProps.text(node, "title").isNotBlank() -> "section"
            HcProps.text(node, "route").isNotBlank() -> "article"
            else -> "div"
        }

    /** Time element attributes when text carries a date value. */
    public fun timeAttrs(node: MtNode): List<HcAttr> {
        val dateTime = HcProps.text(node, "dateTime")
        return if (dateTime.isBlank()) emptyList() else listOf(HcAttr("datetime", dateTime))
    }
}
