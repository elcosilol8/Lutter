package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Card (container) in this target.
 * Variants: elevated, filled, outlined. Declared loss: pressable card should swap View for Pressable
 */
public object DrnCardEmitter {
    private fun variantStyle(variant: String): String =
        when (variant) {
            "elevated" -> "backgroundColor: theme.colors.surface"
            "filled" -> "backgroundColor: theme.colors.primary"
            "outlined" -> "borderWidth: 1, borderColor: theme.colors.outline"
            else -> "backgroundColor: theme.colors.surface"
        }

    /**
     * Emits Card source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Card mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { View, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "elevated"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.card.variant.unknown",
                    "Card",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "elevated" -> "elevated"
                "filled" -> "filled"
                "outlined" -> "outlined"
                else -> "elevated"
            }
        styleEntries += variantStyle(variant)
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.background.alpha",
                        "Card",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.elevation.clamp",
                        "Card",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.borderRadius.clamp",
                        "Card",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.borderColor.alpha",
                        "Card",
                        "borderColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "borderColor: " + converted
        }
        node.prop("borderWidth")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.borderWidth.clamp",
                        "Card",
                        "borderWidth",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            styleEntries += "borderWidth: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.padding.clamp",
                        "Card",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("margin")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.margin.clamp",
                        "Card",
                        "margin",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "margin: " + converted
        }
        node.prop("onPress")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.card.onPress.empty",
                        "Card",
                        "onPress",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onPress={" + (converted) + "}"
        }
        node.prop("clip")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "'visible'"
                    }

                    "antialias" -> {
                        "'hidden'"
                    }

                    "hardedge" -> {
                        "'hidden'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.card.clip.unknown",
                                "Card",
                                "clip",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'visible'"
                    }
                }
            styleEntries += "overflow: " + converted
        }
        node.prop("shadowColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.card.shadowColor.alpha",
                        "Card",
                        "shadowColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "shadowColor: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "card"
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
    public fun variantNames(): List<String> = listOf("elevated", "filled", "outlined")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "background",
            "elevation",
            "borderRadius",
            "borderColor",
            "borderWidth",
            "padding",
            "margin",
            "onPress",
            "clip",
            "shadowColor",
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
                "reactnative.card.summary",
                "Card",
                "component",
                DrnLossSeverity.DECLARED,
                "pressable card should swap View for Pressable",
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
            "stateful: Card owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-card"),
            "Card",
            listOf(
                MtProp("variant", MtValue.Text("elevated")),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("elevation", MtValue.Number(16.0)),
                MtProp("borderRadius", MtValue.Number(16.0)),
                MtProp("borderColor", MtValue.Color(0xFF6750A4L)),
                MtProp("borderWidth", MtValue.Number(16.0)),
            ),
            listOf(MtNode(MtId("sample-card-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for List (container) in this target.
 * Variants: plain, separated, builder, custom. Declared loss: shrinkWrap has no FlatList equivalent
 */
public object DrnListEmitter {
    /**
     * Emits List source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the List mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { FlatList, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "plain"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.list.variant.unknown",
                    "List",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "FlatList"
        val variantValue =
            when (variant) {
                "plain" -> "plain"
                "separated" -> "separated"
                "builder" -> "builder"
                "custom" -> "custom"
                else -> "plain"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.list.padding.clamp",
                        "List",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("reverse")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "inverted={" + (converted) + "}"
        }
        if (node.hasProp("shrinkWrap")) {
            losses +=
                DrnLoss(
                    "reactnative.list.shrinkWrap",
                    "List",
                    "shrinkWrap",
                    DrnLossSeverity.DECLARED,
                    "shrinkWrap has no FlatList equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("separator")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.list.separator.clamp",
                        "List",
                        "separator",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            jsxProps += "ItemSeparatorComponent={" + ("() => <View style={{ height: " + converted + " }} />") + "}"
        }
        node.prop("horizontal")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "horizontal={" + (converted) + "}"
        }
        node.prop("physics")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "scrollable" -> {
                        "true"
                    }

                    "never" -> {
                        "false"
                    }

                    "bouncing" -> {
                        "true"
                    }

                    "clamping" -> {
                        "true"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.list.physics.unknown",
                                "List",
                                "physics",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "true"
                    }
                }
            jsxProps += "scrollEnabled={" + (converted) + "}"
        }
        node.prop("itemExtent")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1024.0) {
                losses +=
                    DrnLoss(
                        "reactnative.list.itemExtent.clamp",
                        "List",
                        "itemExtent",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 1024.0)), ctx)
            jsxProps += "getItemLayout={" + (converted) + "}"
        }
        node.prop("cacheExtent")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 10000.0) {
                losses +=
                    DrnLoss(
                        "reactnative.list.cacheExtent.clamp",
                        "List",
                        "cacheExtent",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 10000.0)), ctx)
            jsxProps += "windowSize={" + (converted) + "}"
        }
        node.prop("keyboardDismiss")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "manual" -> {
                        "'none'"
                    }

                    "ondrag" -> {
                        "'on-drag'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.list.keyboardDismiss.unknown",
                                "List",
                                "keyboardDismiss",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'none'"
                    }
                }
            jsxProps += "keyboardDismissMode={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.list.background.alpha",
                        "List",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "list")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "list"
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
    public fun variantNames(): List<String> = listOf("plain", "separated", "builder", "custom")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "padding",
            "reverse",
            "separator",
            "horizontal",
            "physics",
            "itemExtent",
            "cacheExtent",
            "keyboardDismiss",
            "background",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("shrinkWrap")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.list.summary",
                "List",
                "component",
                DrnLossSeverity.DECLARED,
                "shrinkWrap has no FlatList equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.list.shrinkWrap",
                "List",
                "shrinkWrap",
                DrnLossSeverity.DECLARED,
                "shrinkWrap has no FlatList equivalent",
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
            "stateful: List owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-list"),
            "List",
            listOf(
                MtProp("variant", MtValue.Text("plain")),
                MtProp("padding", MtValue.Number(16.0)),
                MtProp("reverse", MtValue.Bool(true)),
                MtProp("shrinkWrap", MtValue.Bool(true)),
                MtProp("separator", MtValue.Number(16.0)),
                MtProp("horizontal", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-list-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for ListItem (container) in this target.
 * Variants: oneLine, twoLine, threeLine, dense. Declared loss: selected background needs conditional style merge
 */
public object DrnListItemEmitter {
    private fun variantStyle(variant: String): String =
        when (variant) {
            "oneline" -> "minHeight: 48"
            "twoline" -> "minHeight: 64"
            "threeline" -> "minHeight: 88"
            "dense" -> "minHeight: 40"
            else -> "backgroundColor: theme.colors.surface"
        }

    /**
     * Emits ListItem source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the ListItem mapping itself.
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
                )?.value ?: "oneLine"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.listitem.variant.unknown",
                    "ListItem",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Pressable"
        val variantValue =
            when (variant) {
                "oneline" -> "oneLine"
                "twoline" -> "twoLine"
                "threeline" -> "threeLine"
                "dense" -> "dense"
                else -> "oneLine"
            }
        styleEntries += variantStyle(variant)
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("title")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.listitem.title.blank",
                        "ListItem",
                        "title",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "title={" + (converted) + "}"
        }
        node.prop("subtitle")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "subtitle={" + (converted) + "}"
        }
        node.prop("leadingIcon")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "leading={" + (converted) + "}"
        }
        node.prop("trailingIcon")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "trailing={" + (converted) + "}"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.listitem.onPress.empty",
                        "ListItem",
                        "onPress",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onPress={" + (converted) + "}"
        }
        node.prop("selected")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "accessibilityState={" + ("{ selected: " + converted + " }") + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("dense")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "paddingVertical: " + converted + " ? 4 : 12"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.listitem.background.alpha",
                        "ListItem",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        if (node.hasProp("selectedBackground")) {
            losses +=
                DrnLoss(
                    "reactnative.listitem.selectedBackground",
                    "ListItem",
                    "selectedBackground",
                    DrnLossSeverity.DECLARED,
                    "selected background needs conditional style merge",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("contentPadding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.listitem.contentPadding.clamp",
                        "ListItem",
                        "contentPadding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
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
                    "rectangle" -> {
                        "0"
                    }

                    "rounded" -> {
                        "12"
                    }

                    "stadium" -> {
                        "999"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.listitem.shape.unknown",
                                "ListItem",
                                "shape",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "0"
                    }
                }
            styleEntries += "borderRadius: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "button")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("button") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.listitem.a11y.touch",
                    "ListItem",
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
        val styleName = "listItem"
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
    public fun variantNames(): List<String> = listOf("oneLine", "twoLine", "threeLine", "dense")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "title",
            "subtitle",
            "leadingIcon",
            "trailingIcon",
            "onPress",
            "selected",
            "enabled",
            "dense",
            "background",
            "contentPadding",
            "shape",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("selectedBackground")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.listitem.summary",
                "ListItem",
                "component",
                DrnLossSeverity.DECLARED,
                "selected background needs conditional style merge",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.listitem.selectedBackground",
                "ListItem",
                "selectedBackground",
                DrnLossSeverity.DECLARED,
                "selected background needs conditional style merge",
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
            "stateful: ListItem owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-listitem"),
            "ListItem",
            listOf(
                MtProp("variant", MtValue.Text("oneLine")),
                MtProp("title", MtValue.Text("Sample title")),
                MtProp("subtitle", MtValue.Text("Sample subtitle")),
                MtProp("leadingIcon", MtValue.Text("Sample leadingIcon")),
                MtProp("trailingIcon", MtValue.Text("Sample trailingIcon")),
                MtProp("onPress", MtValue.Binding("state.onPress")),
            ),
            listOf(MtNode(MtId("sample-listitem-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Dialog (container) in this target.
 * Variants: alert, cupertino, bottomSheet, fullscreen, simple. Declared loss: barrier dismiss needs a Pressable
 * backdrop
 */
public object DrnDialogEmitter {
    /**
     * Emits Dialog source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Dialog mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Modal, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "alert"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.dialog.variant.unknown",
                    "Dialog",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Modal"
        val variantValue =
            when (variant) {
                "alert" -> "alert"
                "cupertino" -> "cupertino"
                "bottomsheet" -> "bottomSheet"
                "fullscreen" -> "fullscreen"
                "simple" -> "simple"
                else -> "alert"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("title")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.title.blank",
                        "Dialog",
                        "title",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "title={" + (converted) + "}"
        }
        node.prop("message")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "message={" + (converted) + "}"
        }
        node.prop("visible")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.visible.empty",
                        "Dialog",
                        "visible",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "visible={" + (converted) + "}"
        }
        node.prop("onDismiss")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.onDismiss.empty",
                        "Dialog",
                        "onDismiss",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onRequestClose={" + (converted) + "}"
        }
        if (node.hasProp("barrierDismissible")) {
            losses +=
                DrnLoss(
                    "reactnative.dialog.barrierDismissible",
                    "Dialog",
                    "barrierDismissible",
                    DrnLossSeverity.DECLARED,
                    "barrier dismiss needs a Pressable backdrop",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.background.alpha",
                        "Dialog",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.elevation.clamp",
                        "Dialog",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.borderRadius.clamp",
                        "Dialog",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        node.prop("insetPadding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.dialog.insetPadding.clamp",
                        "Dialog",
                        "insetPadding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "margin: " + converted
        }
        node.prop("animationType")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "'none'"
                    }

                    "slide" -> {
                        "'slide'"
                    }

                    "fade" -> {
                        "'fade'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.dialog.animationType.unknown",
                                "Dialog",
                                "animationType",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'none'"
                    }
                }
            jsxProps += "animationType={" + (converted) + "}"
        }
        node.prop("transparent")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "transparent={" + (converted) + "}"
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "dialog"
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
    public fun variantNames(): List<String> = listOf("alert", "cupertino", "bottomSheet", "fullscreen", "simple")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "title",
            "message",
            "visible",
            "onDismiss",
            "background",
            "elevation",
            "borderRadius",
            "insetPadding",
            "animationType",
            "transparent",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("barrierDismissible")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.dialog.summary",
                "Dialog",
                "component",
                DrnLossSeverity.DECLARED,
                "barrier dismiss needs a Pressable backdrop",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.dialog.barrierDismissible",
                "Dialog",
                "barrierDismissible",
                DrnLossSeverity.DECLARED,
                "barrier dismiss needs a Pressable backdrop",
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
            "stateful: Dialog owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-dialog"),
            "Dialog",
            listOf(
                MtProp("variant", MtValue.Text("alert")),
                MtProp("title", MtValue.Text("Sample title")),
                MtProp("message", MtValue.Text("Sample message")),
                MtProp("visible", MtValue.Binding("state.visible")),
                MtProp("onDismiss", MtValue.Binding("state.onDismiss")),
                MtProp("barrierDismissible", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-dialog-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Scaffold (container) in this target.
 * Variants: material, cupertino, nested. Declared loss: keyboard avoidance needs KeyboardAvoidingView wrapper
 */
public object DrnScaffoldEmitter {
    /**
     * Emits Scaffold source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Scaffold mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { SafeAreaView, Platform, StyleSheet } from 'react-native';"
        imports += "import { SafeAreaView } from 'react-native-safe-area-context';"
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
                    "reactnative.scaffold.variant.unknown",
                    "Scaffold",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "SafeAreaView"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "nested" -> "nested"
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
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.scaffold.background.alpha",
                        "Scaffold",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        if (node.hasProp("resizeToAvoidKeyboard")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.resizeToAvoidKeyboard",
                    "Scaffold",
                    "resizeToAvoidKeyboard",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("extendBody")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.extendBody",
                    "Scaffold",
                    "extendBody",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("extendBehindTopBar")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.extendBehindTopBar",
                    "Scaffold",
                    "extendBehindTopBar",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("drawerEnabled")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.drawerEnabled",
                    "Scaffold",
                    "drawerEnabled",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("endDrawerEnabled")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.endDrawerEnabled",
                    "Scaffold",
                    "endDrawerEnabled",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("safeArea")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.safeArea",
                    "Scaffold",
                    "safeArea",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("primary")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.primary",
                    "Scaffold",
                    "primary",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("restorationId")) {
            losses +=
                DrnLoss(
                    "reactnative.scaffold.restorationId",
                    "Scaffold",
                    "restorationId",
                    DrnLossSeverity.DECLARED,
                    "keyboard avoidance needs KeyboardAvoidingView wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "scaffold"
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
    public fun variantNames(): List<String> = listOf("material", "cupertino", "nested")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("background")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> =
        listOf(
            "resizeToAvoidKeyboard",
            "extendBody",
            "extendBehindTopBar",
            "drawerEnabled",
            "endDrawerEnabled",
            "safeArea",
            "primary",
            "restorationId",
        )

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.scaffold.summary",
                "Scaffold",
                "component",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.scaffold.resizeToAvoidKeyboard",
                "Scaffold",
                "resizeToAvoidKeyboard",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.extendBody",
                "Scaffold",
                "extendBody",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.extendBehindTopBar",
                "Scaffold",
                "extendBehindTopBar",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.drawerEnabled",
                "Scaffold",
                "drawerEnabled",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.endDrawerEnabled",
                "Scaffold",
                "endDrawerEnabled",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.safeArea",
                "Scaffold",
                "safeArea",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.primary",
                "Scaffold",
                "primary",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scaffold.restorationId",
                "Scaffold",
                "restorationId",
                DrnLossSeverity.DECLARED,
                "keyboard avoidance needs KeyboardAvoidingView wrapper",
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
            "stateful: Scaffold owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-scaffold"),
            "Scaffold",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("resizeToAvoidKeyboard", MtValue.Bool(true)),
                MtProp("extendBody", MtValue.Bool(true)),
                MtProp("extendBehindTopBar", MtValue.Bool(true)),
                MtProp("drawerEnabled", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-scaffold-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Scroll (container) in this target.
 * Variants: vertical, horizontal, nested, custom. Declared loss: clip behavior is implicit
 */
public object DrnScrollEmitter {
    /**
     * Emits Scroll source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Scroll mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { ScrollView, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "vertical"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.scroll.variant.unknown",
                    "Scroll",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "ScrollView"
        val variantValue =
            when (variant) {
                "vertical" -> "vertical"
                "horizontal" -> "horizontal"
                "nested" -> "nested"
                "custom" -> "custom"
                else -> "vertical"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.scroll.padding.clamp",
                        "Scroll",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("reverse")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "inverted={" + (converted) + "}"
        }
        node.prop("physics")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "scrollable" -> {
                        "true"
                    }

                    "never" -> {
                        "false"
                    }

                    "bouncing" -> {
                        "true"
                    }

                    "clamping" -> {
                        "true"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.scroll.physics.unknown",
                                "Scroll",
                                "physics",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "true"
                    }
                }
            jsxProps += "scrollEnabled={" + (converted) + "}"
        }
        node.prop("horizontal")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "horizontal={" + (converted) + "}"
        }
        node.prop("showScrollbar")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "showsVerticalScrollIndicator={" + (converted) + "}"
        }
        node.prop("keyboardDismiss")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "manual" -> {
                        "'none'"
                    }

                    "ondrag" -> {
                        "'on-drag'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.scroll.keyboardDismiss.unknown",
                                "Scroll",
                                "keyboardDismiss",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'none'"
                    }
                }
            jsxProps += "keyboardDismissMode={" + (converted) + "}"
        }
        if (node.hasProp("clip")) {
            losses +=
                DrnLoss(
                    "reactnative.scroll.clip",
                    "Scroll",
                    "clip",
                    DrnLossSeverity.DECLARED,
                    "clip behavior is implicit",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("primary")) {
            losses +=
                DrnLoss(
                    "reactnative.scroll.primary",
                    "Scroll",
                    "primary",
                    DrnLossSeverity.DECLARED,
                    "clip behavior is implicit",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("restorationId")) {
            losses +=
                DrnLoss(
                    "reactnative.scroll.restorationId",
                    "Scroll",
                    "restorationId",
                    DrnLossSeverity.DECLARED,
                    "clip behavior is implicit",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.scroll.background.alpha",
                        "Scroll",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "scroll"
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
    public fun variantNames(): List<String> = listOf("vertical", "horizontal", "nested", "custom")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("padding", "reverse", "physics", "horizontal", "showScrollbar", "keyboardDismiss", "background")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("clip", "primary", "restorationId")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.scroll.summary",
                "Scroll",
                "component",
                DrnLossSeverity.DECLARED,
                "clip behavior is implicit",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.scroll.clip",
                "Scroll",
                "clip",
                DrnLossSeverity.DECLARED,
                "clip behavior is implicit",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scroll.primary",
                "Scroll",
                "primary",
                DrnLossSeverity.DECLARED,
                "clip behavior is implicit",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.scroll.restorationId",
                "Scroll",
                "restorationId",
                DrnLossSeverity.DECLARED,
                "clip behavior is implicit",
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
            "stateful: Scroll owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-scroll"),
            "Scroll",
            listOf(
                MtProp("variant", MtValue.Text("vertical")),
                MtProp("padding", MtValue.Number(16.0)),
                MtProp("reverse", MtValue.Bool(true)),
                MtProp("physics", MtValue.Text("scrollable")),
                MtProp("horizontal", MtValue.Bool(true)),
                MtProp("showScrollbar", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-scroll-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Grid (container) in this target.
 * Variants: count, extent, builder, masonry. Declared loss: max extent columns must be computed from window width
 */
public object DrnGridEmitter {
    /**
     * Emits Grid source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Grid mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { FlatList, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "count"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.grid.variant.unknown",
                    "Grid",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "FlatList"
        val variantValue =
            when (variant) {
                "count" -> "count"
                "extent" -> "extent"
                "builder" -> "builder"
                "masonry" -> "masonry"
                else -> "count"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("columns")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 1.0 || numeric > 12.0) {
                losses +=
                    DrnLoss(
                        "reactnative.grid.columns.clamp",
                        "Grid",
                        "columns",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(1.0, 12.0)), ctx)
            jsxProps += "numColumns={" + (converted) + "}"
        }
        node.prop("gap")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.grid.gap.clamp",
                        "Grid",
                        "gap",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "gap: " + converted
        }
        node.prop("crossGap")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.grid.crossGap.clamp",
                        "Grid",
                        "crossGap",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "columnGap: " + converted
        }
        node.prop("aspectRatio")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.1 || numeric > 10.0) {
                losses +=
                    DrnLoss(
                        "reactnative.grid.aspectRatio.clamp",
                        "Grid",
                        "aspectRatio",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.1, 10.0)), ctx)
            styleEntries += "aspectRatio: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.grid.padding.clamp",
                        "Grid",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("reverse")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "inverted={" + (converted) + "}"
        }
        if (node.hasProp("shrinkWrap")) {
            losses +=
                DrnLoss(
                    "reactnative.grid.shrinkWrap",
                    "Grid",
                    "shrinkWrap",
                    DrnLossSeverity.DECLARED,
                    "max extent columns must be computed from window width",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("physics")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "scrollable" -> {
                        "true"
                    }

                    "never" -> {
                        "false"
                    }

                    "bouncing" -> {
                        "true"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.grid.physics.unknown",
                                "Grid",
                                "physics",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "true"
                    }
                }
            jsxProps += "scrollEnabled={" + (converted) + "}"
        }
        if (node.hasProp("maxExtent")) {
            losses +=
                DrnLoss(
                    "reactnative.grid.maxExtent",
                    "Grid",
                    "maxExtent",
                    DrnLossSeverity.DECLARED,
                    "max extent columns must be computed from window width",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.grid.background.alpha",
                        "Grid",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "list")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "grid"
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
    public fun variantNames(): List<String> = listOf("count", "extent", "builder", "masonry")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("columns", "gap", "crossGap", "aspectRatio", "padding", "reverse", "physics", "background")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("shrinkWrap", "maxExtent")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.grid.summary",
                "Grid",
                "component",
                DrnLossSeverity.DECLARED,
                "max extent columns must be computed from window width",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.grid.shrinkWrap",
                "Grid",
                "shrinkWrap",
                DrnLossSeverity.DECLARED,
                "max extent columns must be computed from window width",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.grid.maxExtent",
                "Grid",
                "maxExtent",
                DrnLossSeverity.DECLARED,
                "max extent columns must be computed from window width",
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
            "stateful: Grid owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-grid"),
            "Grid",
            listOf(
                MtProp("variant", MtValue.Text("count")),
                MtProp("columns", MtValue.Number(12.0)),
                MtProp("gap", MtValue.Number(16.0)),
                MtProp("crossGap", MtValue.Number(16.0)),
                MtProp("aspectRatio", MtValue.Number(5.05)),
                MtProp("padding", MtValue.Number(16.0)),
            ),
            listOf(MtNode(MtId("sample-grid-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}
