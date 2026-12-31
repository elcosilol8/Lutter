package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Conditional (dynamic) in this target.
 * Variants: ifElse, visibility, switch. Declared loss: maintainState needs keeping the subtree mounted with opacity
 */
public object DrnConditionalEmitter {
    /**
     * Emits Conditional source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Conditional mapping itself.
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
                )?.value ?: "ifElse"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.conditional.variant.unknown",
                    "Conditional",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "ifelse" -> "ternary"
                "visibility" -> "conditional"
                "switch" -> "switch"
                else -> "ternary"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("condition")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.conditional.condition.empty",
                        "Conditional",
                        "condition",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "condition={" + (converted) + "}"
        }
        if (node.hasProp("maintainState")) {
            losses +=
                DrnLoss(
                    "reactnative.conditional.maintainState",
                    "Conditional",
                    "maintainState",
                    DrnLossSeverity.DECLARED,
                    "maintainState needs keeping the subtree mounted with opacity",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("maintainAnimation")) {
            losses +=
                DrnLoss(
                    "reactnative.conditional.maintainAnimation",
                    "Conditional",
                    "maintainAnimation",
                    DrnLossSeverity.DECLARED,
                    "maintainState needs keeping the subtree mounted with opacity",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("maintainSize")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "opacity: " + converted + " ? 1 : 0"
        }
        node.prop("maintainSemantics")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "accessibilityElementsHidden={" + ("!" + converted) + "}"
        }
        node.prop("replacement")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "fallback={" + (converted) + "}"
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "conditional"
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
    public fun variantNames(): List<String> = listOf("ifElse", "visibility", "switch")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("condition", "maintainSize", "maintainSemantics", "replacement")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("maintainState", "maintainAnimation")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.conditional.summary",
                "Conditional",
                "component",
                DrnLossSeverity.DECLARED,
                "maintainState needs keeping the subtree mounted with opacity",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.conditional.maintainState",
                "Conditional",
                "maintainState",
                DrnLossSeverity.DECLARED,
                "maintainState needs keeping the subtree mounted with opacity",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.conditional.maintainAnimation",
                "Conditional",
                "maintainAnimation",
                DrnLossSeverity.DECLARED,
                "maintainState needs keeping the subtree mounted with opacity",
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
            "stateful: Conditional owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-conditional"),
            "Conditional",
            listOf(
                MtProp("variant", MtValue.Text("ifElse")),
                MtProp("condition", MtValue.Binding("state.condition")),
                MtProp("maintainState", MtValue.Bool(true)),
                MtProp("maintainAnimation", MtValue.Bool(true)),
                MtProp("maintainSize", MtValue.Bool(true)),
                MtProp("maintainSemantics", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-conditional-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Repeat (dynamic) in this target.
 * Variants: column, list, grid, separated. Declared loss: shrinkWrap has no FlatList equivalent
 */
public object DrnRepeatEmitter {
    /**
     * Emits Repeat source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Repeat mapping itself.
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
                )?.value ?: "column"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.repeat.variant.unknown",
                    "Repeat",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "FlatList"
        val variantValue =
            when (variant) {
                "column" -> "map"
                "list" -> "FlatList"
                "grid" -> "FlatList numColumns"
                "separated" -> "FlatList ItemSeparator"
                else -> "map"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("items")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.repeat.items.empty",
                        "Repeat",
                        "items",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "data={" + (converted) + "}"
        }
        if (node.hasProp("itemName")) {
            losses +=
                DrnLoss(
                    "reactnative.repeat.itemName",
                    "Repeat",
                    "itemName",
                    DrnLossSeverity.DECLARED,
                    "shrinkWrap has no FlatList equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("keyField")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "keyExtractor={" + ("(item) => String(item." + converted + ")") + "}"
        }
        node.prop("separator")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.repeat.separator.clamp",
                        "Repeat",
                        "separator",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            jsxProps += "ItemSeparatorComponent={" + ("() => <View style={{ height: " + converted + " }} />") + "}"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "inverted={" + (converted) + "}"
        }
        if (node.hasProp("shrinkWrap")) {
            losses +=
                DrnLoss(
                    "reactnative.repeat.shrinkWrap",
                    "Repeat",
                    "shrinkWrap",
                    DrnLossSeverity.DECLARED,
                    "shrinkWrap has no FlatList equivalent",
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
                                "reactnative.repeat.physics.unknown",
                                "Repeat",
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
        node.prop("emptyText")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "ListEmptyComponent={" + ("<Text>" + converted + "</Text>") + "}"
        }
        node.prop("headerText")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "ListHeaderComponent={" + ("<Text>" + converted + "</Text>") + "}"
        }
        node.prop("onEndReached")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.repeat.onEndReached.empty",
                        "Repeat",
                        "onEndReached",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onEndReached={" + (converted) + "}"
        }
        jsxProps += DrnA11y.args(node, ctx, "list")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "repeat"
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
    public fun variantNames(): List<String> = listOf("column", "list", "grid", "separated")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("items", "keyField", "separator", "reverse", "physics", "emptyText", "headerText", "onEndReached")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("itemName", "shrinkWrap")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.repeat.summary",
                "Repeat",
                "component",
                DrnLossSeverity.DECLARED,
                "shrinkWrap has no FlatList equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.repeat.itemName",
                "Repeat",
                "itemName",
                DrnLossSeverity.DECLARED,
                "shrinkWrap has no FlatList equivalent",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.repeat.shrinkWrap",
                "Repeat",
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
            "stateful: Repeat owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-repeat"),
            "Repeat",
            listOf(
                MtProp("variant", MtValue.Text("column")),
                MtProp("items", MtValue.Binding("state.items")),
                MtProp("itemName", MtValue.Text("Sample itemName")),
                MtProp("keyField", MtValue.Text("Sample keyField")),
                MtProp("separator", MtValue.Number(16.0)),
                MtProp("reverse", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-repeat-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for ComponentInstance (dynamic) in this target.
 * Variants: plain, memo, lazy. Declared loss: memo variant wraps the component in React.memo
 */
public object DrnComponentInstanceEmitter {
    /**
     * Emits ComponentInstance source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the ComponentInstance mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Component, Platform, StyleSheet } from 'react-native';"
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
                    "reactnative.componentinstance.variant.unknown",
                    "ComponentInstance",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Component"
        val variantValue =
            when (variant) {
                "plain" -> "plain"
                "memo" -> "memo"
                "lazy" -> "lazy"
                else -> "plain"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null && !node.hasProp("keyValue")) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("component")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            componentName = converted.trim('\'')
        }
        node.prop("keyValue")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "key={" + (converted) + "}"
        }
        if (node.hasProp("visible")) {
            losses +=
                DrnLoss(
                    "reactnative.componentinstance.visible",
                    "ComponentInstance",
                    "visible",
                    DrnLossSeverity.DECLARED,
                    "memo variant wraps the component in React.memo",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "componentInstance"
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
    public fun variantNames(): List<String> = listOf("plain", "memo", "lazy")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("component", "keyValue")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("visible")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.componentinstance.summary",
                "ComponentInstance",
                "component",
                DrnLossSeverity.DECLARED,
                "memo variant wraps the component in React.memo",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.componentinstance.visible",
                "ComponentInstance",
                "visible",
                DrnLossSeverity.DECLARED,
                "memo variant wraps the component in React.memo",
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
            "stateful: ComponentInstance owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-componentinstance"),
            "ComponentInstance",
            listOf(
                MtProp("variant", MtValue.Text("plain")),
                MtProp("component", MtValue.Text("Sample component")),
                MtProp("keyValue", MtValue.Text("Sample keyValue")),
                MtProp("visible", MtValue.Bool(true)),
            ),
            listOf(
                MtNode(MtId("sample-componentinstance-child"), "Text", listOf(MtProp("text", MtValue.Text("Child")))),
            ),
        )
}
