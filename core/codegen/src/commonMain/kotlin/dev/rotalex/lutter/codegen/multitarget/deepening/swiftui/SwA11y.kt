package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Accessibility modifiers and audit rules for generated SwiftUI. */
public object SwA11y {
    /** Kinds that are interactive and need an accessible label. */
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

    /** Accessible label candidate for a node. */
    public fun accessibleLabel(node: MtNode): String =
        SwProps.firstText(
            node,
            "contentDescription",
            "label",
            "text",
            "title",
            "alt",
            "placeholder",
        )

    /** Accessibility modifiers for a node. */
    public fun modifiers(
        node: MtNode,
        options: SwOptions,
    ): List<SwModifier> {
        val out = mutableListOf<SwModifier>()
        val label = accessibleLabel(node)
        val decorative =
            node.kind in setOf("Spacer", "Divider") ||
                (node.kind == "Icon" && label.isBlank()) ||
                SwProps.bool(node, "decorative")
        if (decorative) {
            out += SwModifier("accessibilityHidden", "true", SwModifiers.Rank.ACCESSIBILITY)
            return out
        }
        if (label.isNotBlank() && needsExplicitLabel(node)) {
            out +=
                SwModifier(
                    "accessibilityLabel",
                    SwNames.stringLiteral(label),
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        val hint = SwProps.text(node, "accessibilityHint")
        if (hint.isNotBlank()) {
            out +=
                SwModifier(
                    "accessibilityHint",
                    SwNames.stringLiteral(hint),
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        val value = SwProps.text(node, "accessibilityValue")
        if (value.isNotBlank()) {
            out +=
                SwModifier(
                    "accessibilityValue",
                    SwNames.stringLiteral(value),
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        if (node.kind in setOf("Text", "ListItem") && SwProps.bool(node, "heading")) {
            out +=
                SwModifier(
                    "accessibilityAddTraits",
                    ".isHeader",
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        if (SwProps.bool(node, "selected") && node.kind in setOf("Chip", "ListItem", "Tabs")) {
            out +=
                SwModifier(
                    "accessibilityAddTraits",
                    ".isSelected",
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        if (options.emitAccessibilityIdentifiers) {
            val identifier = SwProps.text(node, "testTag").ifBlank { node.id.value }
            out +=
                SwModifier(
                    "accessibilityIdentifier",
                    SwNames.stringLiteral(identifier),
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        if (SwProps.bool(node, "combineChildren")) {
            out +=
                SwModifier(
                    "accessibilityElement",
                    "children: .combine",
                    SwModifiers.Rank.ACCESSIBILITY,
                )
        }
        return out
    }

    /** True when the visible content does not already label the control. */
    public fun needsExplicitLabel(node: MtNode): Boolean =
        when (node.kind) {
            "Icon", "Image", "Avatar", "Fab" -> {
                true
            }

            "Button", "Chip" -> {
                SwProps.text(node, "text").isBlank() &&
                    SwProps.text(node, "label").isBlank()
            }

            "Switch", "Checkbox", "Slider", "TextField" -> {
                SwProps.text(node, "label").isBlank()
            }

            else -> {
                SwProps.text(node, "contentDescription").isNotBlank()
            }
        }

    /** Audit findings for one node, empty when the node is clean. */
    public fun audit(node: MtNode): List<String> {
        val findings = mutableListOf<String>()
        val label = accessibleLabel(node)
        if (node.kind in interactiveKinds && label.isBlank()) {
            findings += node.kind + " " + node.id.value + " has no accessibility label"
        }
        if (node.kind == "Image" &&
            SwProps.text(node, "alt").isBlank() &&
            SwProps.text(node, "contentDescription").isBlank()
        ) {
            findings += "Image " + node.id.value + " is missing alternative text"
        }
        val height = SwProps.num(node, "height", 0.0)
        if (node.kind in interactiveKinds && height in 1.0..43.0) {
            findings += node.kind + " " + node.id.value + " hit target below 44 points"
        }
        if (node.kind == "Text" && SwProps.num(node, "fontSize", 0.0) in 1.0..10.0) {
            findings += "Text " + node.id.value + " fixed font size below 11 points ignores Dynamic Type"
        }
        return findings
    }

    /** Audit findings for a whole tree. */
    public fun auditTree(root: MtNode): List<String> = swCollect(root).flatMap { audit(it) }

    /** Dynamic Type and VoiceOver preview modifiers. */
    public fun previewModifiers(): List<String> =
        listOf(
            ".dynamicTypeSize(.accessibility3)",
            ".environment(\\.accessibilityEnabled, true)",
        )
}
