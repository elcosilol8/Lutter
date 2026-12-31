package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Semantic HTML and ARIA mapping for React web output.
 *
 * Native elements carry most semantics; ARIA is added only where the
 * element cannot express state, such as switch, tabs and progress.
 */
internal object RwAccessibility {
    /** Default HTML element for a node kind. */
    fun elementFor(kind: String): String? =
        when (kind) {
            "Column" -> "div"
            "Row" -> "div"
            "Box" -> "div"
            "Text" -> "p"
            "Button" -> "button"
            "Image" -> "img"
            "Icon" -> "span"
            "TextField" -> "input"
            "Switch" -> "button"
            "Checkbox" -> "input"
            "Slider" -> "input"
            "Card" -> "article"
            "List" -> "ul"
            "ListItem" -> "li"
            "TopBar" -> "header"
            "BottomBar" -> "nav"
            "Tabs" -> "div"
            "Chip" -> "button"
            "Fab" -> "button"
            "Dialog" -> "dialog"
            "Spacer" -> "div"
            "Divider" -> "hr"
            "Progress" -> "progress"
            "Avatar" -> "span"
            "Badge" -> "span"
            "Scaffold" -> "div"
            "Scroll" -> "div"
            "Grid" -> "div"
            "ComponentInstance" -> null
            "Conditional" -> null
            "Repeat" -> null
            else -> "div"
        }

    /** Explicit ARIA role when the element alone is not enough. */
    fun roleFor(kind: String): String? =
        when (kind) {
            "Column" -> null
            "Row" -> null
            "Box" -> null
            "Text" -> null
            "Button" -> null
            "Image" -> null
            "Icon" -> "img"
            "TextField" -> null
            "Switch" -> "switch"
            "Checkbox" -> null
            "Slider" -> null
            "Card" -> null
            "List" -> null
            "ListItem" -> null
            "TopBar" -> null
            "BottomBar" -> null
            "Tabs" -> null
            "Chip" -> null
            "Fab" -> null
            "Dialog" -> null
            "Spacer" -> null
            "Divider" -> null
            "Progress" -> null
            "Avatar" -> null
            "Badge" -> "status"
            "Scaffold" -> null
            "Scroll" -> null
            "Grid" -> null
            "ComponentInstance" -> null
            "Conditional" -> null
            "Repeat" -> null
            else -> null
        }

    /** Heading element for a text node based on variant or size. */
    fun headingElement(node: MtNode): String {
        val variant =
            RwValue
                .nodeText(node, "variant", "style", "textStyle")
                .lowercase()
                .replace(" ", "")
                .replace("_", "")
        return when (variant) {
            "h1", "displaylarge", "display" -> {
                "h1"
            }

            "h2", "headlinelarge", "headline" -> {
                "h2"
            }

            "h3", "headlinemedium", "titlelarge" -> {
                "h3"
            }

            "h4", "titlemedium" -> {
                "h4"
            }

            "h5", "titlesmall" -> {
                "h5"
            }

            "h6" -> {
                "h6"
            }

            "caption", "label", "bodysmall" -> {
                "span"
            }

            else -> {
                val size = RwValue.numberOrNull(node.prop("fontSize"))
                when {
                    size == null -> "p"
                    size >= 40.0 -> "h1"
                    size >= 32.0 -> "h2"
                    size >= 24.0 -> "h3"
                    size >= 20.0 -> "h4"
                    else -> "p"
                }
            }
        }
    }

    /** Best accessible name for a node. */
    fun labelFor(node: MtNode): String {
        val explicit = RwValue.nodeText(node, "contentDescription", "ariaLabel")
        if (explicit.isNotEmpty()) return explicit
        val labelled = RwValue.nodeText(node, "label", "text", "title", "placeholder")
        if (labelled.isNotEmpty()) return labelled
        val icon = RwValue.nodeText(node, "icon")
        if (icon.isNotEmpty()) return RwNames.humanize(icon)
        return ""
    }

    /** Alt text for images; empty means decorative. */
    fun altFor(node: MtNode): String {
        if (RwValue.nodeBool(node, "decorative", false)) return ""
        return RwValue.nodeText(node, "contentDescription", "alt", "label", "title")
    }

    /** Kinds whose accessible name must come from aria-label. */
    val ariaLabelKinds: Set<String> =
        setOf(
            "Icon",
            "Fab",
            "Avatar",
            "Switch",
            "Slider",
            "Progress",
        )

    /**
     * Applies shared accessibility attributes.
     *
     * Native disabled, checked and value attributes are set by control
     * emitters; this adds names, descriptions, live regions and test ids.
     */
    fun apply(
        attrs: RwAttrs,
        node: MtNode,
        checkedExpr: String? = null,
        forceRole: String? = null,
    ) {
        val role = forceRole ?: roleFor(node.kind)
        if (role != null) attrs.string("role", role)
        val label = labelFor(node)
        val explicitLabel =
            node.prop("contentDescription") != null ||
                node.prop("ariaLabel") != null
        if (label.isNotEmpty() && (node.kind in ariaLabelKinds || explicitLabel)) {
            attrs.string("aria-label", label)
        }
        if (checkedExpr != null && node.kind == "Switch") {
            attrs.expr("aria-checked", checkedExpr)
        }
        val selected = RwValue.boolOrNull(node.prop("selected"))
        if (selected != null && node.kind in setOf("Chip", "Tabs")) {
            attrs.expr("aria-pressed", selected.toString())
        }
        val expanded = RwValue.boolOrNull(node.prop("expanded"))
        if (expanded != null) attrs.expr("aria-expanded", expanded.toString())
        val busy = RwValue.boolOrNull(node.prop("busy"))
        if (busy != null) attrs.expr("aria-busy", busy.toString())
        val live = liveRegionFor(node)
        if (live != null) attrs.string("aria-live", live)
        if (node.kind in setOf("Spacer", "Divider") && label.isEmpty()) {
            attrs.bool("aria-hidden", true)
        }
        val testId = RwValue.nodeText(node, "testId", "testID")
        attrs.string(
            "data-testid",
            if (testId.isNotEmpty()) testId else RwNames.testId(node.id.value),
        )
    }

    /** aria-live value for updating content. */
    fun liveRegionFor(node: MtNode): String? {
        val explicit = RwValue.nodeText(node, "liveRegion")
        if (explicit in setOf("polite", "assertive", "off")) return explicit
        return when (node.kind) {
            "Badge" -> "polite"
            "Dialog" -> "assertive"
            else -> null
        }
    }

    /** Autocomplete token for a text field. */
    fun autoCompleteFor(node: MtNode): String? {
        val explicit = RwValue.nodeText(node, "autoComplete", "autocomplete")
        if (explicit.isNotEmpty()) return explicit
        val keyboard = RwValue.nodeText(node, "keyboardType", "inputType").lowercase()
        val label = labelFor(node).lowercase()
        return when {
            keyboard == "email" || label.contains("email") -> "email"
            keyboard == "password" && label.contains("new") -> "new-password"
            keyboard == "password" -> "current-password"
            keyboard == "phone" || label.contains("phone") -> "tel"
            label.contains("username") -> "username"
            label.contains("name") -> "name"
            label.contains("address") -> "street-address"
            label.contains("city") -> "address-level2"
            label.contains("postal") || label.contains("zip") -> "postal-code"
            label.contains("country") -> "country-name"
            else -> null
        }
    }

    /** Input type for a text field. */
    fun inputTypeFor(node: MtNode): String {
        val keyboard = RwValue.nodeText(node, "keyboardType", "inputType").lowercase()
        if (RwValue.nodeBool(node, "secure", false) ||
            RwValue.nodeBool(node, "obscureText", false)
        ) {
            return "password"
        }
        return when (keyboard) {
            "email", "emailaddress" -> "email"
            "password" -> "password"
            "number", "numeric", "int", "decimal" -> "number"
            "phone", "telephone" -> "tel"
            "url" -> "url"
            "search" -> "search"
            "date" -> "date"
            "time" -> "time"
            else -> "text"
        }
    }

    /** Input mode hint for virtual keyboards. */
    fun inputModeFor(node: MtNode): String? {
        val keyboard = RwValue.nodeText(node, "keyboardType", "inputType").lowercase()
        return when (keyboard) {
            "number", "numeric", "int" -> "numeric"
            "decimal" -> "decimal"
            "email", "emailaddress" -> "email"
            "phone", "telephone" -> "tel"
            "url" -> "url"
            "search" -> "search"
            else -> null
        }
    }
}
