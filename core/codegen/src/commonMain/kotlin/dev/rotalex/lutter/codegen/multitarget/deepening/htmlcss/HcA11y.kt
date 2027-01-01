package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Accessibility attributes and audit rules for generated markup. */
public object HcA11y {
    /** Kinds that are interactive and need an accessible name. */
    public val interactiveKinds: Set<String> =
        setOf(
            "Button",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Chip",
            "Fab",
            "ListItem",
            "Tabs",
        )

    /** Kinds whose content is decorative by default when unlabelled. */
    public val decorativeKinds: Set<String> = setOf("Spacer", "Divider", "Icon")

    /** Accessible name candidate for a node from its label-like props. */
    public fun accessibleName(node: MtNode): String =
        HcProps.firstText(
            node,
            "contentDescription",
            "label",
            "text",
            "title",
            "alt",
            "placeholder",
        )

    /** ARIA and native accessibility attributes for a node. */
    public fun attrs(
        node: MtNode,
        spec: HcKindSpec,
    ): List<HcAttr> {
        val out = mutableListOf<HcAttr>()
        val name = accessibleName(node)
        val nativeRole = nativeRoleFor(spec.element, node)
        if (spec.role.isNotEmpty() && spec.role != nativeRole) {
            out += HcAttr("role", spec.role)
        }
        if (node.kind in decorativeKinds && name.isBlank()) {
            out += HcAttr("aria-hidden", "true")
            return out
        }
        if (name.isNotBlank() && needsExplicitLabel(node)) {
            out += HcAttr("aria-label", name)
        }
        if (HcProps.has(node, "enabled") && !HcProps.bool(node, "enabled", true)) {
            if (spec.element !in setOf("button", "input", "select", "textarea")) {
                out += HcAttr("aria-disabled", "true")
            }
        }
        if (node.kind in setOf("Switch", "Checkbox")) {
            out += HcAttr("aria-checked", ariaChecked(node))
        }
        if (HcProps.has(node, "selected")) {
            out += HcAttr("aria-selected", HcProps.bool(node, "selected").toString())
        }
        if (HcProps.has(node, "expanded")) {
            out += HcAttr("aria-expanded", HcProps.bool(node, "expanded").toString())
        }
        if (HcProps.bool(node, "loading")) out += HcAttr("aria-busy", "true")
        if (HcProps.bool(node, "required")) out += HcAttr("aria-required", "true")
        val error = HcProps.text(node, "errorText")
        if (error.isNotBlank()) out += HcAttr("aria-invalid", "true")
        val live = HcProps.text(node, "liveRegion")
        if (live.isNotBlank()) {
            out += HcAttr("aria-live", if (live == "assertive") "assertive" else "polite")
        }
        if (node.kind == "Progress" || node.kind == "Slider") {
            out += valueRangeAttrs(node)
        }
        val describedBy = HcProps.text(node, "describedBy")
        if (describedBy.isNotBlank()) out += HcAttr("aria-describedby", describedBy)
        val labelledBy = HcProps.text(node, "labelledBy")
        if (labelledBy.isNotBlank()) out += HcAttr("aria-labelledby", labelledBy)
        val controls = HcProps.text(node, "controls")
        if (controls.isNotBlank()) out += HcAttr("aria-controls", controls)
        val current = HcProps.text(node, "ariaCurrent")
        if (current.isNotBlank()) out += HcAttr("aria-current", current)
        val level = HcProps.int(node, "headingLevel", 0)
        if (level in 1..6 && spec.element !in setOf("h1", "h2", "h3", "h4", "h5", "h6")) {
            out += HcAttr("aria-level", level.toString())
        }
        return out
    }

    /** aria-checked value honoring the indeterminate state. */
    public fun ariaChecked(node: MtNode): String =
        when {
            HcProps.bool(node, "indeterminate") -> "mixed"
            HcProps.bool(node, "checked") -> "true"
            else -> "false"
        }

    /** Value range attributes for sliders and progress indicators. */
    public fun valueRangeAttrs(node: MtNode): List<HcAttr> {
        val min = HcProps.num(node, "min", 0.0)
        val max = HcProps.num(node, "max", if (node.kind == "Progress") 1.0 else 100.0)
        val value = HcProps.num(node, "value", min)
        val out =
            mutableListOf(
                HcAttr("aria-valuemin", HcValues.number(min)),
                HcAttr("aria-valuemax", HcValues.number(max)),
            )
        if (!HcProps.bool(node, "indeterminate")) {
            out += HcAttr("aria-valuenow", HcValues.number(value.coerceIn(min, max)))
            val text = HcProps.text(node, "valueText")
            if (text.isNotBlank()) out += HcAttr("aria-valuetext", text)
        }
        return out
    }

    /** True when the visible text does not already name the control. */
    public fun needsExplicitLabel(node: MtNode): Boolean =
        when (node.kind) {
            "Icon", "Image", "Avatar", "Fab" -> {
                true
            }

            "Button", "Chip" -> {
                HcProps.text(node, "text").isBlank() &&
                    HcProps.text(node, "label").isBlank()
            }

            "Switch", "Checkbox", "Slider", "TextField" -> {
                HcProps.text(node, "label").isBlank()
            }

            else -> {
                HcProps.text(node, "contentDescription").isNotBlank()
            }
        }

    /** Implicit ARIA role of a native element, empty when none. */
    public fun nativeRoleFor(
        element: String,
        node: MtNode,
    ): String =
        when (element) {
            "button" -> {
                "button"
            }

            "nav" -> {
                "navigation"
            }

            "header" -> {
                "banner"
            }

            "footer" -> {
                "contentinfo"
            }

            "main" -> {
                "main"
            }

            "ul", "ol" -> {
                "list"
            }

            "li" -> {
                "listitem"
            }

            "hr" -> {
                "separator"
            }

            "img" -> {
                "img"
            }

            "progress" -> {
                "progressbar"
            }

            "dialog" -> {
                "dialog"
            }

            "a" -> {
                if (HcProps.text(node, "route").isNotBlank()) "link" else ""
            }

            "input" -> {
                when (HcProps.text(node, "inputType", "text")) {
                    "checkbox" -> "checkbox"
                    "range" -> "slider"
                    "search" -> "searchbox"
                    else -> "textbox"
                }
            }

            else -> {
                ""
            }
        }

    /** Audit findings for one node, empty when the node is clean. */
    public fun audit(node: MtNode): List<String> {
        val findings = mutableListOf<String>()
        val name = accessibleName(node)
        if (node.kind in interactiveKinds && name.isBlank()) {
            findings += node.kind + " " + node.id.value + " has no accessible name"
        }
        if (node.kind == "Image" &&
            !HcProps.has(node, "alt") &&
            HcProps.text(node, "contentDescription").isBlank()
        ) {
            findings += "Image " + node.id.value + " is missing alt text"
        }
        if (node.kind == "TextField" && HcProps.text(node, "label").isBlank()) {
            findings += "TextField " + node.id.value + " relies on its placeholder as a label"
        }
        val touch = HcProps.num(node, "height", 0.0)
        if (node.kind in interactiveKinds && touch in 1.0..43.0) {
            findings += node.kind + " " + node.id.value + " touch target below 44px"
        }
        if (HcProps.bool(node, "loading") && name.isBlank()) {
            findings += node.kind + " " + node.id.value + " loading state is not announced"
        }
        return findings
    }

    /** Audit findings for a whole tree. */
    public fun auditTree(root: MtNode): List<String> = hcCollect(root).flatMap { audit(it) }

    /** Focus-visible and reduced-motion helper rules. */
    public fun focusCss(prefix: String): String {
        val lines = mutableListOf<String>()
        lines += ":focus-visible {"
        lines += "  outline: 2px solid var(--color-primary, #6750a4);"
        lines += "  outline-offset: 2px;"
        lines += "}"
        lines += "." + prefix + "-visually-hidden {"
        lines += "  position: absolute;"
        lines += "  width: 1px;"
        lines += "  height: 1px;"
        lines += "  overflow: hidden;"
        lines += "  clip-path: inset(50%);"
        lines += "  white-space: nowrap;"
        lines += "}"
        lines += "." + prefix + "-skip-link {"
        lines += "  position: absolute;"
        lines += "  left: 16px;"
        lines += "  top: -48px;"
        lines += "  z-index: 100;"
        lines += "}"
        lines += "." + prefix + "-skip-link:focus {"
        lines += "  top: 16px;"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }
}
