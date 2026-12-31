package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Column (layout) in this target.
 * Variants: start, center, end, spaceBetween, spaceAround, spaceEvenly. Declared loss: mainAxisSize has no flex
 * equivalent; size is content driven
 */
public object DrnColumnEmitter {
    /**
     * Emits Column source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Column mapping itself.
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
                )?.value ?: "start"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.column.variant.unknown",
                    "Column",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "start" -> "flex-start"
                "center" -> "center"
                "end" -> "flex-end"
                "spacebetween" -> "space-between"
                "spacearound" -> "space-around"
                "spaceevenly" -> "space-evenly"
                else -> "flex-start"
            }
        styleEntries += "justifyContent: '" + variantValue + "'"
        styleEntries += "flexDirection: 'column'"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("gap")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.column.gap.clamp",
                        "Column",
                        "gap",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "gap: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.column.padding.clamp",
                        "Column",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.column.background.alpha",
                        "Column",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "'flex-start'"
                    }

                    "center" -> {
                        "'center'"
                    }

                    "end" -> {
                        "'flex-end'"
                    }

                    "stretch" -> {
                        "'stretch'"
                    }

                    "baseline" -> {
                        "'baseline'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.column.alignment.unknown",
                                "Column",
                                "alignment",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'flex-start'"
                    }
                }
            styleEntries += "alignItems: " + converted
        }
        if (node.hasProp("mainAxisSize")) {
            losses +=
                DrnLoss(
                    "reactnative.column.mainAxisSize",
                    "Column",
                    "mainAxisSize",
                    DrnLossSeverity.DECLARED,
                    "mainAxisSize has no flex equivalent; size is content driven",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("reverse")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "flexDirection: " + converted + " ? 'column-reverse' : 'column'"
        }
        if (node.hasProp("scrollable")) {
            losses +=
                DrnLoss(
                    "reactnative.column.scrollable",
                    "Column",
                    "scrollable",
                    DrnLossSeverity.DECLARED,
                    "mainAxisSize has no flex equivalent; size is content driven",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("width")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.column.width.clamp",
                        "Column",
                        "width",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "width: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.column.height.clamp",
                        "Column",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.column.borderRadius.clamp",
                        "Column",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "column"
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
    public fun variantNames(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("gap", "padding", "background", "alignment", "reverse", "width", "height", "borderRadius")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("mainAxisSize", "scrollable")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.column.summary",
                "Column",
                "component",
                DrnLossSeverity.DECLARED,
                "mainAxisSize has no flex equivalent; size is content driven",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.column.mainAxisSize",
                "Column",
                "mainAxisSize",
                DrnLossSeverity.DECLARED,
                "mainAxisSize has no flex equivalent; size is content driven",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.column.scrollable",
                "Column",
                "scrollable",
                DrnLossSeverity.DECLARED,
                "mainAxisSize has no flex equivalent; size is content driven",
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
            "stateful: Column owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-column"),
            "Column",
            listOf(
                MtProp("variant", MtValue.Text("start")),
                MtProp("gap", MtValue.Number(16.0)),
                MtProp("padding", MtValue.Number(16.0)),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("alignment", MtValue.Text("start")),
                MtProp("mainAxisSize", MtValue.Text("min")),
            ),
            listOf(MtNode(MtId("sample-column-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Row (layout) in this target.
 * Variants: start, center, end, spaceBetween, spaceAround, spaceEvenly. Declared loss: Row scroll needs ScrollView
 * horizontal wrapper
 */
public object DrnRowEmitter {
    /**
     * Emits Row source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Row mapping itself.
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
                )?.value ?: "start"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.row.variant.unknown",
                    "Row",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "start" -> "flex-start"
                "center" -> "center"
                "end" -> "flex-end"
                "spacebetween" -> "space-between"
                "spacearound" -> "space-around"
                "spaceevenly" -> "space-evenly"
                else -> "flex-start"
            }
        styleEntries += "justifyContent: '" + variantValue + "'"
        styleEntries += "flexDirection: 'row'"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("gap")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.row.gap.clamp",
                        "Row",
                        "gap",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "gap: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.row.padding.clamp",
                        "Row",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.row.background.alpha",
                        "Row",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "'flex-start'"
                    }

                    "center" -> {
                        "'center'"
                    }

                    "end" -> {
                        "'flex-end'"
                    }

                    "stretch" -> {
                        "'stretch'"
                    }

                    "baseline" -> {
                        "'baseline'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.row.alignment.unknown",
                                "Row",
                                "alignment",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'flex-start'"
                    }
                }
            styleEntries += "alignItems: " + converted
        }
        node.prop("wrap")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "flexWrap: " + converted + " ? 'wrap' : 'nowrap'"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "flexDirection: " + converted + " ? 'row-reverse' : 'row'"
        }
        if (node.hasProp("scrollable")) {
            losses +=
                DrnLoss(
                    "reactnative.row.scrollable",
                    "Row",
                    "scrollable",
                    DrnLossSeverity.DECLARED,
                    "Row scroll needs ScrollView horizontal wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("width")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.row.width.clamp",
                        "Row",
                        "width",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "width: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.row.height.clamp",
                        "Row",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.row.borderRadius.clamp",
                        "Row",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "row"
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
    public fun variantNames(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("gap", "padding", "background", "alignment", "wrap", "reverse", "width", "height", "borderRadius")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("scrollable")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.row.summary",
                "Row",
                "component",
                DrnLossSeverity.DECLARED,
                "Row scroll needs ScrollView horizontal wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.row.scrollable",
                "Row",
                "scrollable",
                DrnLossSeverity.DECLARED,
                "Row scroll needs ScrollView horizontal wrapper",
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
            "stateful: Row owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-row"),
            "Row",
            listOf(
                MtProp("variant", MtValue.Text("start")),
                MtProp("gap", MtValue.Number(16.0)),
                MtProp("padding", MtValue.Number(16.0)),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("alignment", MtValue.Text("start")),
                MtProp("wrap", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-row-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Box (layout) in this target.
 * Variants: topStart, center, bottomEnd, topEnd, bottomStart. Declared loss: StackFit expand needs absoluteFill on
 * children
 */
public object DrnBoxEmitter {
    /**
     * Emits Box source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Box mapping itself.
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
                )?.value ?: "topStart"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.box.variant.unknown",
                    "Box",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "topstart" -> "flex-start"
                "center" -> "center"
                "bottomend" -> "flex-end"
                "topend" -> "flex-end"
                "bottomstart" -> "flex-start"
                else -> "flex-start"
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
                        "reactnative.box.padding.clamp",
                        "Box",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.background.alpha",
                        "Box",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.width.clamp",
                        "Box",
                        "width",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "width: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.height.clamp",
                        "Box",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.borderRadius.clamp",
                        "Box",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        node.prop("borderWidth")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.borderWidth.clamp",
                        "Box",
                        "borderWidth",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            styleEntries += "borderWidth: " + converted
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.borderColor.alpha",
                        "Box",
                        "borderColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "borderColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.box.elevation.clamp",
                        "Box",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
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

                    "hardedge" -> {
                        "'hidden'"
                    }

                    "antialias" -> {
                        "'hidden'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.box.clip.unknown",
                                "Box",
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
        if (node.hasProp("fit")) {
            losses +=
                DrnLoss(
                    "reactnative.box.fit",
                    "Box",
                    "fit",
                    DrnLossSeverity.DECLARED,
                    "StackFit expand needs absoluteFill on children",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "box"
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
    public fun variantNames(): List<String> = listOf("topStart", "center", "bottomEnd", "topEnd", "bottomStart")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "padding",
            "background",
            "width",
            "height",
            "borderRadius",
            "borderWidth",
            "borderColor",
            "elevation",
            "clip",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("fit")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.box.summary",
                "Box",
                "component",
                DrnLossSeverity.DECLARED,
                "StackFit expand needs absoluteFill on children",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.box.fit",
                "Box",
                "fit",
                DrnLossSeverity.DECLARED,
                "StackFit expand needs absoluteFill on children",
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
            "stateful: Box owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-box"),
            "Box",
            listOf(
                MtProp("variant", MtValue.Text("topStart")),
                MtProp("padding", MtValue.Number(16.0)),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("width", MtValue.Number(16.0)),
                MtProp("height", MtValue.Number(16.0)),
                MtProp("borderRadius", MtValue.Number(16.0)),
            ),
            listOf(MtNode(MtId("sample-box-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Spacer (layout) in this target.
 * Variants: flex, fixed, expanded. Declared loss: spacer is a plain View with flex
 */
public object DrnSpacerEmitter {
    /**
     * Emits Spacer source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Spacer mapping itself.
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
                )?.value ?: "flex"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.spacer.variant.unknown",
                    "Spacer",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "flex" -> "flex"
                "fixed" -> "fixed"
                "expanded" -> "expanded"
                else -> "flex"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("flex")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 1.0 || numeric > 12.0) {
                losses +=
                    DrnLoss(
                        "reactnative.spacer.flex.clamp",
                        "Spacer",
                        "flex",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(1.0, 12.0)), ctx)
            styleEntries += "flex: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.spacer.width.clamp",
                        "Spacer",
                        "width",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "width: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.spacer.height.clamp",
                        "Spacer",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("minWidth")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.spacer.minWidth.clamp",
                        "Spacer",
                        "minWidth",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "minWidth: " + converted
        }
        node.prop("minHeight")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.spacer.minHeight.clamp",
                        "Spacer",
                        "minHeight",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "minHeight: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.spacer.background.alpha",
                        "Spacer",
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
            losses +=
                DrnLoss(
                    "reactnative.spacer.children",
                    "Spacer",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "spacer"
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
    public fun variantNames(): List<String> = listOf("flex", "fixed", "expanded")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("flex", "width", "height", "minWidth", "minHeight", "background")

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
                "reactnative.spacer.summary",
                "Spacer",
                "component",
                DrnLossSeverity.DECLARED,
                "spacer is a plain View with flex",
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
            "stateful: Spacer owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-spacer"),
            "Spacer",
            listOf(
                MtProp("variant", MtValue.Text("flex")),
                MtProp("flex", MtValue.Number(12.0)),
                MtProp("width", MtValue.Number(16.0)),
                MtProp("height", MtValue.Number(16.0)),
                MtProp("minWidth", MtValue.Number(16.0)),
                MtProp("minHeight", MtValue.Number(16.0)),
            ),
        )
}
