package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * VoiceOver mapping for the SwiftUI backend: accessibility labels, hints,
 * values and traits as view modifiers, decorative hiding, heading traits
 * and minimum hit-target enforcement through content shapes.
 */
public object SwiftA11y {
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
            "Tabs",
            "ListItem",
        )

    /**
     * Accessible name from contentDescription, label, text or placeholder,
     * in that priority order.
     */
    public fun labelFor(node: MtNode): String? {
        val explicit = SwiftValues.firstString(node, "contentDescription", "accessibilityLabel", "ariaLabel")
        if (explicit.isNotEmpty()) return explicit
        val label = SwiftValues.string(node, "label")
        if (label.isNotEmpty() && node.kind in interactiveKinds + setOf("Dialog", "Image", "Avatar", "Icon")) {
            return label
        }
        if (node.kind in setOf("Button", "Chip", "Fab", "ListItem")) {
            val text = SwiftValues.string(node, "text")
            if (text.isNotEmpty()) return text
        }
        if (node.kind == "TextField") {
            val placeholder = SwiftValues.string(node, "placeholder")
            if (placeholder.isNotEmpty()) return placeholder
        }
        if (node.kind == "Image") {
            val alt = SwiftValues.string(node, "alt")
            if (alt.isNotEmpty()) return alt
        }
        return null
    }

    /** True when the node should be hidden from VoiceOver. */
    public fun isDecorative(node: MtNode): Boolean {
        if (SwiftValues.bool(node, "decorative")) return true
        return when (node.kind) {
            "Spacer", "Divider" -> true
            "Icon" -> labelFor(node) == null
            "Image" -> SwiftValues.has(node, "alt") && SwiftValues.string(node, "alt").isEmpty()
            else -> false
        }
    }

    /** Heading level implied by a Text style, or null. */
    public fun headingLevel(node: MtNode): Int? {
        if (node.kind != "Text") return null
        SwiftValues.number(node, "headingLevel")?.let { return it.toInt().coerceIn(1, 6) }
        val style = SwiftValues.string(node, "style").lowercase()
        val variant = SwiftValues.string(node, "variant").lowercase()
        return when {
            style.startsWith("display") || variant == "display" -> 1
            style.startsWith("headline") || variant == "headline" -> 2
            style.startsWith("title") || variant == "title" -> 3
            else -> null
        }
    }

    /**
     * Accessibility modifiers for a node. Labels already visible as text are
     * not repeated; hints, values and traits are added where the native
     * control does not supply them.
     */
    public fun modifiers(node: MtNode): List<String> {
        val out = mutableListOf<String>()
        if (isDecorative(node)) {
            out += "accessibilityHidden(true)"
            return out
        }
        val label = labelFor(node)
        val visibleText = SwiftValues.firstString(node, "text", "label")
        if (label != null && label != visibleText) {
            out += "accessibilityLabel(" + SwiftNames.stringLiteral(label) + ")"
        } else if (label != null && node.kind in setOf("Icon", "Avatar", "Image", "Fab")) {
            out += "accessibilityLabel(" + SwiftNames.stringLiteral(label) + ")"
        }
        val hint = SwiftValues.firstString(node, "accessibilityHint", "hint")
        if (hint.isNotEmpty() && node.kind in interactiveKinds) {
            out += "accessibilityHint(" + SwiftNames.stringLiteral(hint) + ")"
        }
        when (node.kind) {
            "Text" -> {
                if (headingLevel(node) != null) out += "accessibilityAddTraits(.isHeader)"
            }

            "Button", "Chip", "Fab" -> {
                if (SwiftValues.bool(node, "selected") || SwiftValues.bool(node, "checked")) {
                    out += "accessibilityAddTraits(.isSelected)"
                }
            }

            "Switch", "Checkbox" -> {
                val checked = SwiftValues.bool(node, "checked")
                out += "accessibilityValue(" + SwiftNames.stringLiteral(if (checked) "On" else "Off") + ")"
            }

            "Slider" -> {
                val value = SwiftValues.number(node, "value")
                if (value != null) {
                    val unit = SwiftValues.string(node, "unit")
                    out += "accessibilityValue(" +
                        SwiftNames.stringLiteral(SwiftValues.doubleLiteral(value) + unit) + ")"
                }
            }

            "Progress" -> {
                val min = SwiftValues.number(node, "min") ?: 0.0
                val max = SwiftValues.number(node, "max") ?: 1.0
                val value = SwiftValues.number(node, "value")
                if (value != null && max > min) {
                    val percent = ((value - min) / (max - min) * 100.0).toInt()
                    out += "accessibilityValue(" + SwiftNames.stringLiteral("$percent percent") + ")"
                }
            }

            "Badge" -> {
                val count = SwiftValues.number(node, "value") ?: SwiftValues.number(node, "count")
                if (count != null) {
                    out += "accessibilityLabel(" +
                        SwiftNames.stringLiteral(count.toInt().toString() + " notifications") + ")"
                }
            }

            "Image", "Avatar" -> {
                out += "accessibilityAddTraits(.isImage)"
            }

            "ListItem" -> {
                if (SwiftValues.string(node, "route").isNotEmpty()) {
                    out += "accessibilityAddTraits(.isLink)"
                }
            }
        }
        val identifier = SwiftValues.string(node, "testTag")
        if (identifier.isNotEmpty()) {
            out += "accessibilityIdentifier(" + SwiftNames.stringLiteral(identifier) + ")"
        }
        if (!SwiftValues.bool(node, "enabled", true) && node.kind !in interactiveKinds) {
            out += "accessibilityAddTraits(.isStaticText)"
        }
        return out
    }

    /** Minimum hit target in points per the Human Interface Guidelines. */
    public const val MIN_HIT_TARGET: Double = 44.0

    /** True when explicit size meets the hit target guideline. */
    public fun meetsHitTarget(node: MtNode): Boolean {
        val width = SwiftValues.number(node, "width")
        val height = SwiftValues.number(node, "height")
        if (width == null && height == null) return true
        return (width ?: MIN_HIT_TARGET) >= MIN_HIT_TARGET &&
            (height ?: MIN_HIT_TARGET) >= MIN_HIT_TARGET
    }
}
