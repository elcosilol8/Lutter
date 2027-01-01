package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Button (input) in this target.
 * Variants: filled, elevated, outlined, text, tonal, icon. Declared loss: autofocus needs ref effect on mount
 */
public object DrnButtonEmitter {
    private fun variantStyle(variant: String): String =
        when (variant) {
            "filled" -> "backgroundColor: theme.colors.primary"
            "elevated" -> "backgroundColor: theme.colors.surface"
            "outlined" -> "borderWidth: 1, borderColor: theme.colors.outline"
            "text" -> "backgroundColor: 'transparent'"
            "tonal" -> "backgroundColor: theme.colors.primaryContainer"
            "icon" -> "borderRadius: 999"
            else -> "backgroundColor: theme.colors.surface"
        }

    /**
     * Emits Button source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Button mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Pressable, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "filled"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.button.variant.unknown",
                    "Button",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Pressable"
        val variantValue =
            when (variant) {
                "filled" -> "filled"
                "elevated" -> "filled"
                "outlined" -> "bordered"
                "text" -> "plain"
                "tonal" -> "tinted"
                "icon" -> "plain"
                else -> "filled"
            }
        styleEntries += variantStyle(variant)
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.button.label.blank",
                        "Button",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "label={" + (converted) + "}"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.button.onPress.empty",
                        "Button",
                        "onPress",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onPress={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.button.background.alpha",
                        "Button",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.button.foreground.alpha",
                        "Button",
                        "foreground",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.button.padding.clamp",
                        "Button",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.button.borderRadius.clamp",
                        "Button",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.button.elevation.clamp",
                        "Button",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
        }
        node.prop("icon")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "icon={" + (converted) + "}"
        }
        if (node.hasProp("type")) {
            losses +=
                DrnLoss(
                    "reactnative.button.type",
                    "Button",
                    "type",
                    DrnLossSeverity.DECLARED,
                    "autofocus needs ref effect on mount",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("loading")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + (converted) + "}"
        }
        if (node.hasProp("autofocus")) {
            losses +=
                DrnLoss(
                    "reactnative.button.autofocus",
                    "Button",
                    "autofocus",
                    DrnLossSeverity.DECLARED,
                    "autofocus needs ref effect on mount",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "button")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("button") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.button.a11y.touch",
                    "Button",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "button"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("filled", "elevated", "outlined", "text", "tonal", "icon")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "label",
            "onPress",
            "enabled",
            "background",
            "foreground",
            "padding",
            "borderRadius",
            "elevation",
            "icon",
            "loading",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("type", "autofocus")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.button.summary",
                "Button",
                "component",
                DrnLossSeverity.DECLARED,
                "autofocus needs ref effect on mount",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.button.type",
                "Button",
                "type",
                DrnLossSeverity.DECLARED,
                "autofocus needs ref effect on mount",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.button.autofocus",
                "Button",
                "autofocus",
                DrnLossSeverity.DECLARED,
                "autofocus needs ref effect on mount",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Button owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-button"),
            "Button",
            listOf(
                MtProp("variant", MtValue.Text("filled")),
                MtProp("label", MtValue.Text("Sample label")),
                MtProp("onPress", MtValue.Binding("state.onPress")),
                MtProp("enabled", MtValue.Bool(true)),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("foreground", MtValue.Color(0xFF6750A4L)),
            ),
            listOf(MtNode(MtId("sample-button-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Switch (input) in this target.
 * Variants: material, adaptive, cupertino. Declared loss: autofocus needs ref effect
 */
public object DrnSwitchEmitter {
    /**
     * Emits Switch source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Switch mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Switch, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.switch.variant.unknown",
                    "Switch",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Switch"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "adaptive" -> "adaptive"
                "cupertino" -> "ios"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.switch.value.empty",
                        "Switch",
                        "value",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "value={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.switch.onChanged.empty",
                        "Switch",
                        "onChanged",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onValueChange={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.switch.activeColor.alpha",
                        "Switch",
                        "activeColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "trackColor={" + ("{ true: " + converted + " }") + "}"
        }
        node.prop("inactiveColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.switch.inactiveColor.alpha",
                        "Switch",
                        "inactiveColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "trackColor={" + ("{ false: " + converted + " }") + "}"
        }
        node.prop("thumbColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.switch.thumbColor.alpha",
                        "Switch",
                        "thumbColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "thumbColor={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.switch.label.blank",
                        "Switch",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        if (node.hasProp("autofocus")) {
            losses +=
                DrnLoss(
                    "reactnative.switch.autofocus",
                    "Switch",
                    "autofocus",
                    DrnLossSeverity.DECLARED,
                    "autofocus needs ref effect",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("name")) {
            losses +=
                DrnLoss(
                    "reactnative.switch.name",
                    "Switch",
                    "name",
                    DrnLossSeverity.DECLARED,
                    "autofocus needs ref effect",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "switch")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("switch") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.switch.a11y.touch",
                    "Switch",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.switch.children",
                    "Switch",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "switch"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("value", "onChanged", "enabled", "activeColor", "inactiveColor", "thumbColor", "label")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("autofocus", "name")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.switch.summary",
                "Switch",
                "component",
                DrnLossSeverity.DECLARED,
                "autofocus needs ref effect",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.switch.autofocus",
                "Switch",
                "autofocus",
                DrnLossSeverity.DECLARED,
                "autofocus needs ref effect",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.switch.name",
                "Switch",
                "name",
                DrnLossSeverity.DECLARED,
                "autofocus needs ref effect",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Switch owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-switch"),
            "Switch",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("value", MtValue.Binding("state.value")),
                MtProp("onChanged", MtValue.Binding("state.onChanged")),
                MtProp("enabled", MtValue.Bool(true)),
                MtProp("activeColor", MtValue.Color(0xFF6750A4L)),
                MtProp("inactiveColor", MtValue.Color(0xFF6750A4L)),
            ),
        )
}

/**
 * Deepening emitter for Checkbox (input) in this target.
 * Variants: material, adaptive, cupertino. Declared loss: no core checkbox; Pressable with checked state is emitted
 */
public object DrnCheckboxEmitter {
    /**
     * Emits Checkbox source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Checkbox mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Pressable, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.checkbox.variant.unknown",
                    "Checkbox",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Pressable"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "adaptive" -> "adaptive"
                "cupertino" -> "ios"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.checkbox.value.empty",
                        "Checkbox",
                        "value",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "accessibilityState={" + ("{ checked: " + converted + " }") + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.checkbox.onChanged.empty",
                        "Checkbox",
                        "onChanged",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onPress={" + (converted) + "}"
        }
        if (node.hasProp("tristate")) {
            losses +=
                DrnLoss(
                    "reactnative.checkbox.tristate",
                    "Checkbox",
                    "tristate",
                    DrnLossSeverity.DECLARED,
                    "no core checkbox; Pressable with checked state is emitted",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.checkbox.activeColor.alpha",
                        "Checkbox",
                        "activeColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("checkColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.checkbox.checkColor.alpha",
                        "Checkbox",
                        "checkColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.checkbox.label.blank",
                        "Checkbox",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        if (node.hasProp("name")) {
            losses +=
                DrnLoss(
                    "reactnative.checkbox.name",
                    "Checkbox",
                    "name",
                    DrnLossSeverity.DECLARED,
                    "no core checkbox; Pressable with checked state is emitted",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("autofocus")) {
            losses +=
                DrnLoss(
                    "reactnative.checkbox.autofocus",
                    "Checkbox",
                    "autofocus",
                    DrnLossSeverity.DECLARED,
                    "no core checkbox; Pressable with checked state is emitted",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "checkbox")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("checkbox") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.checkbox.a11y.touch",
                    "Checkbox",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.checkbox.children",
                    "Checkbox",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "checkbox"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("value", "onChanged", "enabled", "activeColor", "checkColor", "label")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("tristate", "name", "autofocus")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.checkbox.summary",
                "Checkbox",
                "component",
                DrnLossSeverity.DECLARED,
                "no core checkbox; Pressable with checked state is emitted",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.checkbox.tristate",
                "Checkbox",
                "tristate",
                DrnLossSeverity.DECLARED,
                "no core checkbox; Pressable with checked state is emitted",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.checkbox.name",
                "Checkbox",
                "name",
                DrnLossSeverity.DECLARED,
                "no core checkbox; Pressable with checked state is emitted",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.checkbox.autofocus",
                "Checkbox",
                "autofocus",
                DrnLossSeverity.DECLARED,
                "no core checkbox; Pressable with checked state is emitted",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Checkbox owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-checkbox"),
            "Checkbox",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("value", MtValue.Binding("state.value")),
                MtProp("onChanged", MtValue.Binding("state.onChanged")),
                MtProp("tristate", MtValue.Bool(true)),
                MtProp("enabled", MtValue.Bool(true)),
                MtProp("activeColor", MtValue.Color(0xFF6750A4L)),
            ),
        )
}

/**
 * Deepening emitter for Slider (input) in this target.
 * Variants: material, adaptive, cupertino, range. Declared loss: core Slider was removed; community slider package
 * is required
 */
public object DrnSliderEmitter {
    /**
     * Emits Slider source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Slider mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import Slider from '@react-native-community/slider';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.slider.variant.unknown",
                    "Slider",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Slider"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "adaptive" -> "adaptive"
                "cupertino" -> "ios"
                "range" -> "range"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.slider.value.empty",
                        "Slider",
                        "value",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "value={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.slider.onChanged.empty",
                        "Slider",
                        "onChanged",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onValueChange={" + (converted) + "}"
        }
        node.prop("min")?.let { value ->
            val converted = DrnValues.number(value, ctx)
            jsxProps += "minimumValue={" + (converted) + "}"
        }
        node.prop("max")?.let { value ->
            val converted = DrnValues.number(value, ctx)
            jsxProps += "maximumValue={" + (converted) + "}"
        }
        node.prop("step")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1000.0) {
                losses +=
                    DrnLoss(
                        "reactnative.slider.step.clamp",
                        "Slider",
                        "step",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 1000.0)), ctx)
            jsxProps += "step={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.slider.activeColor.alpha",
                        "Slider",
                        "activeColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "minimumTrackTintColor={" + (converted) + "}"
        }
        node.prop("inactiveColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.slider.inactiveColor.alpha",
                        "Slider",
                        "inactiveColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "maximumTrackTintColor={" + (converted) + "}"
        }
        node.prop("thumbColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.slider.thumbColor.alpha",
                        "Slider",
                        "thumbColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "thumbTintColor={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.slider.label.blank",
                        "Slider",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        if (node.hasProp("showValue")) {
            losses +=
                DrnLoss(
                    "reactnative.slider.showValue",
                    "Slider",
                    "showValue",
                    DrnLossSeverity.DECLARED,
                    "core Slider was removed; community slider package is required",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "adjustable")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("adjustable") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.slider.a11y.touch",
                    "Slider",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.slider.children",
                    "Slider",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "slider"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino", "range")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "value",
            "onChanged",
            "min",
            "max",
            "step",
            "enabled",
            "activeColor",
            "inactiveColor",
            "thumbColor",
            "label",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("showValue")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.slider.summary",
                "Slider",
                "component",
                DrnLossSeverity.DECLARED,
                "core Slider was removed; community slider package is required",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.slider.showValue",
                "Slider",
                "showValue",
                DrnLossSeverity.DECLARED,
                "core Slider was removed; community slider package is required",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Slider owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-slider"),
            "Slider",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("value", MtValue.Binding("state.value")),
                MtProp("onChanged", MtValue.Binding("state.onChanged")),
                MtProp("min", MtValue.Number(16.0)),
                MtProp("max", MtValue.Number(16.0)),
                MtProp("step", MtValue.Number(16.0)),
            ),
        )
}

/**
 * Deepening emitter for TextField (input) in this target.
 * Variants: outlined, filled, underlined, search, password. Declared loss: helper and error text need Text
 * siblings; icons need wrapper View
 */
public object DrnTextFieldEmitter {
    /**
     * Emits TextField source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the TextField mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { TextInput, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "outlined"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.variant.unknown",
                    "TextField",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "TextInput"
        val variantValue =
            when (variant) {
                "outlined" -> "outlined"
                "filled" -> "filled"
                "underlined" -> "underlined"
                "search" -> "search"
                "password" -> "password"
                else -> "outlined"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.textfield.value.empty",
                        "TextField",
                        "value",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "value={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.textfield.onChanged.empty",
                        "TextField",
                        "onChanged",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onChangeText={" + (converted) + "}"
        }
        node.prop("placeholder")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.textfield.placeholder.blank",
                        "TextField",
                        "placeholder",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "placeholder={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.textfield.label.blank",
                        "TextField",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        if (node.hasProp("helperText")) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.helperText",
                    "TextField",
                    "helperText",
                    DrnLossSeverity.DECLARED,
                    "helper and error text need Text siblings; icons need wrapper View",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("errorText")) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.errorText",
                    "TextField",
                    "errorText",
                    DrnLossSeverity.DECLARED,
                    "helper and error text need Text siblings; icons need wrapper View",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("keyboard")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "text" -> {
                        "'default'"
                    }

                    "email" -> {
                        "'email-address'"
                    }

                    "number" -> {
                        "'numeric'"
                    }

                    "phone" -> {
                        "'phone-pad'"
                    }

                    "url" -> {
                        "'url'"
                    }

                    "multiline" -> {
                        "'default'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.textfield.keyboard.unknown",
                                "TextField",
                                "keyboard",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'default'"
                    }
                }
            jsxProps += "keyboardType={" + (converted) + "}"
        }
        node.prop("obscure")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "secureTextEntry={" + (converted) + "}"
        }
        node.prop("maxLength")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100000.0) {
                losses +=
                    DrnLoss(
                        "reactnative.textfield.maxLength.clamp",
                        "TextField",
                        "maxLength",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(1.0, 100000.0)), ctx)
            jsxProps += "maxLength={" + (converted) + "}"
        }
        node.prop("maxLines")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100.0) {
                losses +=
                    DrnLoss(
                        "reactnative.textfield.maxLines.clamp",
                        "TextField",
                        "maxLines",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(1.0, 100.0)), ctx)
            jsxProps += "numberOfLines={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "editable={" + (converted) + "}"
        }
        node.prop("autofocus")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "autoFocus={" + (converted) + "}"
        }
        if (node.hasProp("readOnly")) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.readOnly",
                    "TextField",
                    "readOnly",
                    DrnLossSeverity.DECLARED,
                    "helper and error text need Text siblings; icons need wrapper View",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("autocomplete")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "autoComplete={" + (converted) + "}"
        }
        if (node.hasProp("prefixIcon")) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.prefixIcon",
                    "TextField",
                    "prefixIcon",
                    DrnLossSeverity.DECLARED,
                    "helper and error text need Text siblings; icons need wrapper View",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("suffixIcon")) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.suffixIcon",
                    "TextField",
                    "suffixIcon",
                    DrnLossSeverity.DECLARED,
                    "helper and error text need Text siblings; icons need wrapper View",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("none") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.a11y.touch",
                    "TextField",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.textfield.children",
                    "TextField",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "textField"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("outlined", "filled", "underlined", "search", "password")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "value",
            "onChanged",
            "placeholder",
            "label",
            "keyboard",
            "obscure",
            "maxLength",
            "maxLines",
            "enabled",
            "autofocus",
            "autocomplete",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("helperText", "errorText", "readOnly", "prefixIcon", "suffixIcon")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.textfield.summary",
                "TextField",
                "component",
                DrnLossSeverity.DECLARED,
                "helper and error text need Text siblings; icons need wrapper View",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.textfield.helperText",
                "TextField",
                "helperText",
                DrnLossSeverity.DECLARED,
                "helper and error text need Text siblings; icons need wrapper View",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.textfield.errorText",
                "TextField",
                "errorText",
                DrnLossSeverity.DECLARED,
                "helper and error text need Text siblings; icons need wrapper View",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.textfield.readOnly",
                "TextField",
                "readOnly",
                DrnLossSeverity.DECLARED,
                "helper and error text need Text siblings; icons need wrapper View",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.textfield.prefixIcon",
                "TextField",
                "prefixIcon",
                DrnLossSeverity.DECLARED,
                "helper and error text need Text siblings; icons need wrapper View",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.textfield.suffixIcon",
                "TextField",
                "suffixIcon",
                DrnLossSeverity.DECLARED,
                "helper and error text need Text siblings; icons need wrapper View",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: TextField owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-textfield"),
            "TextField",
            listOf(
                MtProp("variant", MtValue.Text("outlined")),
                MtProp("value", MtValue.Binding("state.value")),
                MtProp("onChanged", MtValue.Binding("state.onChanged")),
                MtProp("placeholder", MtValue.Text("Sample placeholder")),
                MtProp("label", MtValue.Text("Sample label")),
                MtProp("helperText", MtValue.Text("Sample helperText")),
            ),
        )
}

/**
 * Deepening emitter for Chip (input) in this target.
 * Variants: assist, filter, input, choice, suggestion. Declared loss: delete affordance is a nested Pressable
 */
public object DrnChipEmitter {
    private fun variantStyle(variant: String): String =
        when (variant) {
            "assist" -> "backgroundColor: theme.colors.surfaceVariant"
            "filter" -> "borderWidth: 1"
            "input" -> "backgroundColor: theme.colors.surfaceVariant"
            "choice" -> "borderWidth: 1"
            "suggestion" -> "backgroundColor: theme.colors.surface"
            else -> "backgroundColor: theme.colors.surface"
        }

    /**
     * Emits Chip source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Chip mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Pressable, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "assist"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.chip.variant.unknown",
                    "Chip",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Pressable"
        val variantValue =
            when (variant) {
                "assist" -> "assist"
                "filter" -> "filter"
                "input" -> "input"
                "choice" -> "choice"
                "suggestion" -> "suggestion"
                else -> "assist"
            }
        styleEntries += variantStyle(variant)
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.chip.label.blank",
                        "Chip",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "label={" + (converted) + "}"
        }
        node.prop("selected")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "accessibilityState={" + ("{ selected: " + converted + " }") + "}"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.chip.onPress.empty",
                        "Chip",
                        "onPress",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onPress={" + (converted) + "}"
        }
        node.prop("onDeleted")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.chip.onDeleted.empty",
                        "Chip",
                        "onDeleted",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onDelete={" + (converted) + "}"
        }
        node.prop("avatar")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "avatar={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.chip.background.alpha",
                        "Chip",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.chip.foreground.alpha",
                        "Chip",
                        "foreground",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.chip.borderColor.alpha",
                        "Chip",
                        "borderColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "borderColor: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.chip.padding.clamp",
                        "Chip",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "button")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("button") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.chip.a11y.touch",
                    "Chip",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "chip"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = true && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("assist", "filter", "input", "choice", "suggestion")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "label",
            "selected",
            "onPress",
            "onDeleted",
            "avatar",
            "background",
            "foreground",
            "enabled",
            "borderColor",
            "padding",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.chip.summary",
                "Chip",
                "component",
                DrnLossSeverity.DECLARED,
                "delete affordance is a nested Pressable",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Chip owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-chip"),
            "Chip",
            listOf(
                MtProp("variant", MtValue.Text("assist")),
                MtProp("label", MtValue.Text("Sample label")),
                MtProp("selected", MtValue.Bool(true)),
                MtProp("onPress", MtValue.Binding("state.onPress")),
                MtProp("onDeleted", MtValue.Binding("state.onDeleted")),
                MtProp("avatar", MtValue.Text("Sample avatar")),
            ),
            listOf(MtNode(MtId("sample-chip-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Fab (input) in this target.
 * Variants: regular, small, large, extended. Declared loss: hero tag has no equivalent
 */
public object DrnFabEmitter {
    private fun variantStyle(variant: String): String =
        when (variant) {
            "regular" -> "width: 56, height: 56"
            "small" -> "width: 40, height: 40"
            "large" -> "width: 96, height: 96"
            "extended" -> "paddingHorizontal: 20"
            else -> "backgroundColor: theme.colors.surface"
        }

    /**
     * Emits Fab source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Fab mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Pressable, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "regular"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.fab.variant.unknown",
                    "Fab",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Pressable"
        val variantValue =
            when (variant) {
                "regular" -> "regular"
                "small" -> "small"
                "large" -> "large"
                "extended" -> "extended"
                else -> "regular"
            }
        styleEntries += variantStyle(variant)
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("icon")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "icon={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.fab.label.blank",
                        "Fab",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "label={" + (converted) + "}"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.fab.onPress.empty",
                        "Fab",
                        "onPress",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onPress={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.fab.background.alpha",
                        "Fab",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.fab.foreground.alpha",
                        "Fab",
                        "foreground",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.fab.elevation.clamp",
                        "Fab",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
        }
        node.prop("tooltip")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "accessibilityHint={" + (converted) + "}"
        }
        if (node.hasProp("heroTag")) {
            losses +=
                DrnLoss(
                    "reactnative.fab.heroTag",
                    "Fab",
                    "heroTag",
                    DrnLossSeverity.DECLARED,
                    "hero tag has no equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("shape")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "circle" -> {
                        "28"
                    }

                    "rounded" -> {
                        "16"
                    }

                    "square" -> {
                        "0"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.fab.shape.unknown",
                                "Fab",
                                "shape",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "28"
                    }
                }
            styleEntries += "borderRadius: " + converted
        }
        node.prop("position")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "bottomend" -> {
                        "'absolute'"
                    }

                    "bottomcenter" -> {
                        "'absolute'"
                    }

                    "miniend" -> {
                        "'absolute'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.fab.position.unknown",
                                "Fab",
                                "position",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'absolute'"
                    }
                }
            styleEntries += "position: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "button")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("button") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.fab.a11y.touch",
                    "Fab",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "fab"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("regular", "small", "large", "extended")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("icon", "label", "onPress", "background", "foreground", "elevation", "tooltip", "shape", "position")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("heroTag")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.fab.summary",
                "Fab",
                "component",
                DrnLossSeverity.DECLARED,
                "hero tag has no equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.fab.heroTag",
                "Fab",
                "heroTag",
                DrnLossSeverity.DECLARED,
                "hero tag has no equivalent",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Fab owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-fab"),
            "Fab",
            listOf(
                MtProp("variant", MtValue.Text("regular")),
                MtProp("icon", MtValue.Text("Sample icon")),
                MtProp("label", MtValue.Text("Sample label")),
                MtProp("onPress", MtValue.Binding("state.onPress")),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("foreground", MtValue.Color(0xFF6750A4L)),
            ),
            listOf(MtNode(MtId("sample-fab-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}
