package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Accessibility props for generated React Native elements.
 *
 * Roles, labels, hints and state objects are derived from the node kind
 * and its contentDescription, label and text props so screen readers get
 * the same semantics the editor preview exposes.
 */
internal object RnAccessibility {
    /** React Native accessibility role for a node kind, when one applies. */
    fun roleFor(kind: String): String? =
        when (kind) {
            "Column" -> null
            "Row" -> null
            "Box" -> null
            "Text" -> "text"
            "Button" -> "button"
            "Image" -> "image"
            "Icon" -> "image"
            "TextField" -> null
            "Switch" -> "switch"
            "Checkbox" -> "checkbox"
            "Slider" -> "adjustable"
            "Card" -> "button"
            "List" -> "list"
            "ListItem" -> "button"
            "TopBar" -> "header"
            "BottomBar" -> "tablist"
            "Tabs" -> "tablist"
            "Chip" -> "button"
            "Fab" -> "button"
            "Dialog" -> "alert"
            "Spacer" -> null
            "Divider" -> null
            "Progress" -> "progressbar"
            "Avatar" -> "image"
            "Badge" -> "text"
            "Scaffold" -> null
            "Scroll" -> null
            "Grid" -> null
            "ComponentInstance" -> null
            "Conditional" -> null
            "Repeat" -> null
            else -> null
        }

    /** Kinds that must be exposed as accessible elements. */
    val accessibleKinds: Set<String> =
        setOf(
            "Button",
            "Image",
            "Icon",
            "Switch",
            "Checkbox",
            "Slider",
            "Chip",
            "Fab",
            "Avatar",
            "Badge",
            "Progress",
            "ListItem",
            "Card",
        )

    /** Kinds that are purely decorative unless labelled. */
    val decorativeKinds: Set<String> = setOf("Spacer", "Divider", "Box")

    /** Best available accessibility label for a node. */
    fun labelFor(node: MtNode): String {
        val explicit = RnValue.nodeText(node, "contentDescription", "accessibilityLabel")
        if (explicit.isNotEmpty()) return explicit
        val labelled = RnValue.nodeText(node, "label", "text", "title", "placeholder")
        if (labelled.isNotEmpty()) return labelled
        val icon = RnValue.nodeText(node, "icon")
        if (icon.isNotEmpty()) return RnNames.humanize(icon)
        return ""
    }

    /** Accessibility hint derived from an explicit prop only. */
    fun hintFor(node: MtNode): String = RnValue.nodeText(node, "accessibilityHint", "hint")

    /** Whether the element should be a single accessible element. */
    fun isAccessible(node: MtNode): Boolean {
        val explicit = RnValue.boolOrNull(node.prop("accessible"))
        if (explicit != null) return explicit
        if (node.kind in decorativeKinds) return labelFor(node).isNotEmpty()
        return node.kind in accessibleKinds || labelFor(node).isNotEmpty()
    }

    /** accessibilityState object expression for interactive nodes. */
    fun stateExpr(
        node: MtNode,
        params: Set<String>,
        checkedExpr: String? = null,
    ): String? {
        val entries = mutableListOf<String>()
        val enabled = RnValue.boolOrNull(node.prop("enabled"))
        if (enabled == false) entries += "disabled: true"
        val checked =
            checkedExpr ?: RnValue
                .boolOrNull(
                    RnValue.firstProp(node, "checked", "value"),
                )?.toString()
        if (node.kind in setOf("Switch", "Checkbox") && checked != null) {
            entries += "checked: $checked"
        }
        val selected = RnValue.boolOrNull(node.prop("selected"))
        if (selected != null) entries += "selected: $selected"
        val busy = RnValue.boolOrNull(node.prop("busy"))
        if (busy != null) entries += "busy: $busy"
        val expanded = RnValue.boolOrNull(node.prop("expanded"))
        if (expanded != null) entries += "expanded: $expanded"
        if (entries.isEmpty()) return null
        return "{ " + entries.joinToString(", ") + " }"
    }

    /** accessibilityValue object expression for sliders and progress. */
    fun valueExpr(
        node: MtNode,
        currentExpr: String?,
    ): String? {
        if (node.kind !in setOf("Slider", "Progress")) return null
        val min = RnValue.nodeNumber(node, "min", 0.0)
        val max = RnValue.nodeNumber(node, "max", if (node.kind == "Progress") 1.0 else 100.0)
        val current =
            currentExpr ?: RnValue
                .firstProp(node, "value", "progress")
                ?.let { RnValue.expr(it) } ?: RnFormat.number(min)
        val percent =
            if (max > min) {
                "Math.round((($current - ${RnFormat.number(min)}) / " +
                    "${RnFormat.number(max - min)}) * 100)"
            } else {
                "0"
            }
        return "{ min: ${RnFormat.number(min)}, max: ${RnFormat.number(max)}, " +
            "now: $current, text: `\$" + "{percentPlaceholder}" +
            "%` }"
                .replace("percentPlaceholder", percent)
    }

    /** importantForAccessibility value for decorative subtrees. */
    fun importanceFor(node: MtNode): String? =
        when {
            node.kind in decorativeKinds && labelFor(node).isEmpty() -> "no-hide-descendants"
            RnValue.boolOrNull(node.prop("accessibilityHidden")) == true -> "no-hide-descendants"
            else -> null
        }

    /** Live region value for content that updates in place. */
    fun liveRegionFor(node: MtNode): String? {
        val explicit = RnValue.nodeText(node, "liveRegion")
        if (explicit in setOf("polite", "assertive", "none")) return explicit
        return when (node.kind) {
            "Badge", "Progress" -> "polite"
            "Dialog" -> "assertive"
            else -> null
        }
    }

    /**
     * Applies the standard accessibility attributes to an attribute set.
     *
     * Callers may pass a checked expression when the checked state lives
     * in a hook variable instead of a literal prop.
     */
    fun apply(
        attrs: RnAttrs,
        node: MtNode,
        params: Set<String> = emptySet(),
        checkedExpr: String? = null,
        valueCurrentExpr: String? = null,
        forceRole: String? = null,
    ) {
        val role = forceRole ?: roleFor(node.kind)
        if (role != null && node.kind != "Card") attrs.string("accessibilityRole", role)
        if (node.kind == "Card" && node.prop("onClick") != null) {
            attrs.string("accessibilityRole", "button")
        }
        val label = labelFor(node)
        val needsLabel =
            node.kind in
                setOf(
                    "Image",
                    "Icon",
                    "Fab",
                    "Avatar",
                    "Switch",
                    "Checkbox",
                    "Slider",
                )
        if (label.isNotEmpty() && (needsLabel || node.prop("contentDescription") != null)) {
            attrs.string("accessibilityLabel", label)
        }
        val hint = hintFor(node)
        if (hint.isNotEmpty()) attrs.string("accessibilityHint", hint)
        if (isAccessible(node)) attrs.bool("accessible", true)
        stateExpr(node, params, checkedExpr)?.let { attrs.expr("accessibilityState", it) }
        valueExpr(node, valueCurrentExpr)?.let { attrs.expr("accessibilityValue", it) }
        importanceFor(node)?.let { attrs.string("importantForAccessibility", it) }
        liveRegionFor(node)?.let { attrs.string("accessibilityLiveRegion", it) }
        val testId = RnValue.nodeText(node, "testId", "testID")
        attrs.string("testID", if (testId.isNotEmpty()) testId else RnNames.testId(node.id.value))
    }

    /** Minimum touch target warning text for small interactive nodes. */
    fun touchTargetLoss(node: MtNode): String? {
        if (node.kind !in accessibleKinds) return null
        val width = RnValue.numberOrNull(node.prop("width"))
        val height = RnValue.numberOrNull(node.prop("height"))
        val tooSmall = (width != null && width < 44.0) || (height != null && height < 44.0)
        return if (tooSmall) {
            "Node ${node.id.value} (${node.kind}) is below the 44pt minimum " +
                "touch target; hitSlop was added in generated code."
        } else {
            null
        }
    }

    /** hitSlop expression compensating a small touch target. */
    fun hitSlopExpr(node: MtNode): String? {
        if (touchTargetLoss(node) == null) return null
        val width = RnValue.numberOrNull(node.prop("width")) ?: 44.0
        val height = RnValue.numberOrNull(node.prop("height")) ?: 44.0
        val horizontal = maxOf(0.0, (44.0 - width) / 2.0)
        val vertical = maxOf(0.0, (44.0 - height) / 2.0)
        return "{ top: ${RnFormat.number(vertical)}, bottom: ${RnFormat.number(vertical)}, " +
            "left: ${RnFormat.number(horizontal)}, right: ${RnFormat.number(horizontal)} }"
    }
}
