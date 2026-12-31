package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Conditional (dynamic) in this target.
 * Variants: ifElse, visibility, switch. Declared loss: ternary form discards subtree state on toggle
 */
public object DfConditionalEmitter {
    /**
     * Emits Conditional source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Conditional mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.conditional.variant.unknown",
                    "Conditional",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "ifelse" -> "ternary"
                "visibility" -> "Visibility"
                "switch" -> "switchExpression"
                else -> "Visibility"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("condition")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.conditional.condition.empty",
                        "Conditional",
                        "condition",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "visible: " + converted
        }
        node.prop("maintainState")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "maintainState: " + converted
        }
        node.prop("maintainAnimation")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "maintainAnimation: " + converted
        }
        node.prop("maintainSize")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "maintainSize: " + converted
        }
        node.prop("maintainSemantics")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "maintainSemantics: " + converted
        }
        node.prop("replacement")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "replacement: Text(" + converted + ")"
        }
        args += DfA11y.args(node, ctx, "group")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("child:") }) {
            args +=
                "child: " +
                if (children.size ==
                    1
                ) {
                    children.first()
                } else {
                    "Column(children: [" + children.joinToString(", ") + "])"
                }
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun supportedProps(): List<String> =
        listOf("condition", "maintainState", "maintainAnimation", "maintainSize", "maintainSemantics", "replacement")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.conditional.summary",
                "Conditional",
                "component",
                DfLossSeverity.DECLARED,
                "ternary form discards subtree state on toggle",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Conditional owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: column, list, grid, separated. Declared loss: empty and header slots need sliver composition
 */
public object DfRepeatEmitter {
    /**
     * Emits Repeat source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Repeat mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.repeat.variant.unknown",
                    "Repeat",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "column" -> "Column"
                "list" -> "ListView.builder"
                "grid" -> "GridView.builder"
                "separated" -> "ListView.separated"
                else -> "ListView.builder"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("items")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.repeat.items.empty",
                        "Repeat",
                        "items",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "itemCount: " + converted + ".length"
        }
        if (node.hasProp("itemName")) {
            losses +=
                DfLoss(
                    "flutter.repeat.itemName",
                    "Repeat",
                    "itemName",
                    DfLossSeverity.DECLARED,
                    "empty and header slots need sliver composition",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("keyField")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "key: ValueKey(item." + converted + ")"
        }
        node.prop("separator")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.repeat.separator.clamp",
                        "Repeat",
                        "separator",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "separatorBuilder: (c, i) => SizedBox(height: " + converted + ")"
        }
        node.prop("reverse")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "reverse: " + converted
        }
        node.prop("shrinkWrap")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "shrinkWrap: " + converted
        }
        node.prop("physics")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "scrollable" -> {
                        "AlwaysScrollableScrollPhysics()"
                    }

                    "never" -> {
                        "NeverScrollableScrollPhysics()"
                    }

                    "bouncing" -> {
                        "BouncingScrollPhysics()"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.repeat.physics.unknown",
                                "Repeat",
                                "physics",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "AlwaysScrollableScrollPhysics()"
                    }
                }
            args += "physics: " + converted
        }
        if (node.hasProp("emptyText")) {
            losses +=
                DfLoss(
                    "flutter.repeat.emptyText",
                    "Repeat",
                    "emptyText",
                    DfLossSeverity.DECLARED,
                    "empty and header slots need sliver composition",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("headerText")) {
            losses +=
                DfLoss(
                    "flutter.repeat.headerText",
                    "Repeat",
                    "headerText",
                    DfLossSeverity.DECLARED,
                    "empty and header slots need sliver composition",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("onEndReached")) {
            losses +=
                DfLoss(
                    "flutter.repeat.onEndReached",
                    "Repeat",
                    "onEndReached",
                    DfLossSeverity.DECLARED,
                    "empty and header slots need sliver composition",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "list")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("itemBuilder:") }) {
            args += "itemBuilder: " + children.first()
        }
        if (children.size > 1) {
            losses +=
                DfLoss(
                    "flutter.repeat.children.many",
                    "Repeat",
                    "children",
                    DfLossSeverity.APPROXIMATED,
                    "single child slot received several children",
                    "wrap extras in a Column",
                )
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
        listOf("items", "keyField", "separator", "reverse", "shrinkWrap", "physics")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("itemName", "emptyText", "headerText", "onEndReached")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.repeat.summary",
                "Repeat",
                "component",
                DfLossSeverity.DECLARED,
                "empty and header slots need sliver composition",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.repeat.itemName",
                "Repeat",
                "itemName",
                DfLossSeverity.DECLARED,
                "empty and header slots need sliver composition",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.repeat.emptyText",
                "Repeat",
                "emptyText",
                DfLossSeverity.DECLARED,
                "empty and header slots need sliver composition",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.repeat.headerText",
                "Repeat",
                "headerText",
                DfLossSeverity.DECLARED,
                "empty and header slots need sliver composition",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.repeat.onEndReached",
                "Repeat",
                "onEndReached",
                DfLossSeverity.DECLARED,
                "empty and header slots need sliver composition",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Repeat owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: plain, memo, lazy. Declared loss: instance props are checked against the component declaration
 */
public object DfComponentInstanceEmitter {
    /**
     * Emits ComponentInstance source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the ComponentInstance mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.componentinstance.variant.unknown",
                    "ComponentInstance",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Widget"
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null && !node.hasProp("keyValue")) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("component")?.let { value ->
            val converted = DfValues.text(value, ctx)
            positional = converted
        }
        node.prop("keyValue")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "key: ValueKey(" + converted + ")"
        }
        if (node.hasProp("visible")) {
            losses +=
                DfLoss(
                    "flutter.componentinstance.visible",
                    "ComponentInstance",
                    "visible",
                    DfLossSeverity.DECLARED,
                    "instance props are checked against the component declaration",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "group")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("child:") }) {
            args +=
                "child: " +
                if (children.size ==
                    1
                ) {
                    children.first()
                } else {
                    "Column(children: [" + children.joinToString(", ") + "])"
                }
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.componentinstance.summary",
                "ComponentInstance",
                "component",
                DfLossSeverity.DECLARED,
                "instance props are checked against the component declaration",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.componentinstance.visible",
                "ComponentInstance",
                "visible",
                DfLossSeverity.DECLARED,
                "instance props are checked against the component declaration",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: ComponentInstance owns interactive state"
        } else {
            DfState.decision(node)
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
