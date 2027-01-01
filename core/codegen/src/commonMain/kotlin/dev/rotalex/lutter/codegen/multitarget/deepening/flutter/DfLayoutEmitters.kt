package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Column (layout) in this target.
 * Variants: start, center, end, spaceBetween, spaceAround, spaceEvenly. Declared loss: Column has no background or
 * padding; wrap in Container/DecoratedBox
 */
public object DfColumnEmitter {
    /**
     * Emits Column source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Column mapping itself.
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
                )?.value ?: "start"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.column.variant.unknown",
                    "Column",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Column"
        val variantValue =
            when (variant) {
                "start" -> "MainAxisAlignment.start"
                "center" -> "MainAxisAlignment.center"
                "end" -> "MainAxisAlignment.end"
                "spacebetween" -> "MainAxisAlignment.spaceBetween"
                "spacearound" -> "MainAxisAlignment.spaceAround"
                "spaceevenly" -> "MainAxisAlignment.spaceEvenly"
                else -> "MainAxisAlignment.start"
            }
        args += "mainAxisAlignment: " + variantValue
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        if (node.hasProp("gap")) {
            losses +=
                DfLoss(
                    "flutter.column.gap",
                    "Column",
                    "gap",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("padding")) {
            losses +=
                DfLoss(
                    "flutter.column.padding",
                    "Column",
                    "padding",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.column.background",
                    "Column",
                    "background",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "CrossAxisAlignment.start"
                    }

                    "center" -> {
                        "CrossAxisAlignment.center"
                    }

                    "end" -> {
                        "CrossAxisAlignment.end"
                    }

                    "stretch" -> {
                        "CrossAxisAlignment.stretch"
                    }

                    "baseline" -> {
                        "CrossAxisAlignment.baseline"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.column.alignment.unknown",
                                "Column",
                                "alignment",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "CrossAxisAlignment.start"
                    }
                }
            args += "crossAxisAlignment: " + converted
        }
        node.prop("mainAxisSize")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "min" -> {
                        "MainAxisSize.min"
                    }

                    "max" -> {
                        "MainAxisSize.max"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.column.mainAxisSize.unknown",
                                "Column",
                                "mainAxisSize",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "MainAxisSize.min"
                    }
                }
            args += "mainAxisSize: " + converted
        }
        node.prop("reverse")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "verticalDirection: " + converted + " ? VerticalDirection.up : VerticalDirection.down"
        }
        if (node.hasProp("scrollable")) {
            losses +=
                DfLoss(
                    "flutter.column.scrollable",
                    "Column",
                    "scrollable",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("width")) {
            losses +=
                DfLoss(
                    "flutter.column.width",
                    "Column",
                    "width",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("height")) {
            losses +=
                DfLoss(
                    "flutter.column.height",
                    "Column",
                    "height",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderRadius")) {
            losses +=
                DfLoss(
                    "flutter.column.borderRadius",
                    "Column",
                    "borderRadius",
                    DfLossSeverity.DECLARED,
                    "Column has no background or padding; wrap in Container/DecoratedBox",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "group")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("children:") }) {
            args += "children: [" + children.joinToString(", ") + "]"
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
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
    public fun variantNames(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("alignment", "mainAxisSize", "reverse")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> =
        listOf("gap", "padding", "background", "scrollable", "width", "height", "borderRadius")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.column.summary",
                "Column",
                "component",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.column.gap",
                "Column",
                "gap",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.column.padding",
                "Column",
                "padding",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.column.background",
                "Column",
                "background",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.column.scrollable",
                "Column",
                "scrollable",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.column.width",
                "Column",
                "width",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.column.height",
                "Column",
                "height",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.column.borderRadius",
                "Column",
                "borderRadius",
                DfLossSeverity.DECLARED,
                "Column has no background or padding; wrap in Container/DecoratedBox",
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
            "stateful: Column owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: start, center, end, spaceBetween, spaceAround, spaceEvenly. Declared loss: Row cannot wrap; use Wrap
 * widget instead
 */
public object DfRowEmitter {
    /**
     * Emits Row source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Row mapping itself.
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
                )?.value ?: "start"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.row.variant.unknown",
                    "Row",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Row"
        val variantValue =
            when (variant) {
                "start" -> "MainAxisAlignment.start"
                "center" -> "MainAxisAlignment.center"
                "end" -> "MainAxisAlignment.end"
                "spacebetween" -> "MainAxisAlignment.spaceBetween"
                "spacearound" -> "MainAxisAlignment.spaceAround"
                "spaceevenly" -> "MainAxisAlignment.spaceEvenly"
                else -> "MainAxisAlignment.start"
            }
        args += "mainAxisAlignment: " + variantValue
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        if (node.hasProp("gap")) {
            losses +=
                DfLoss(
                    "flutter.row.gap",
                    "Row",
                    "gap",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("padding")) {
            losses +=
                DfLoss(
                    "flutter.row.padding",
                    "Row",
                    "padding",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.row.background",
                    "Row",
                    "background",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "CrossAxisAlignment.start"
                    }

                    "center" -> {
                        "CrossAxisAlignment.center"
                    }

                    "end" -> {
                        "CrossAxisAlignment.end"
                    }

                    "stretch" -> {
                        "CrossAxisAlignment.stretch"
                    }

                    "baseline" -> {
                        "CrossAxisAlignment.baseline"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.row.alignment.unknown",
                                "Row",
                                "alignment",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "CrossAxisAlignment.start"
                    }
                }
            args += "crossAxisAlignment: " + converted
        }
        if (node.hasProp("wrap")) {
            losses +=
                DfLoss(
                    "flutter.row.wrap",
                    "Row",
                    "wrap",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("reverse")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "textDirection: " + converted + " ? TextDirection.rtl : TextDirection.ltr"
        }
        if (node.hasProp("scrollable")) {
            losses +=
                DfLoss(
                    "flutter.row.scrollable",
                    "Row",
                    "scrollable",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("width")) {
            losses +=
                DfLoss(
                    "flutter.row.width",
                    "Row",
                    "width",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("height")) {
            losses +=
                DfLoss(
                    "flutter.row.height",
                    "Row",
                    "height",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderRadius")) {
            losses +=
                DfLoss(
                    "flutter.row.borderRadius",
                    "Row",
                    "borderRadius",
                    DfLossSeverity.DECLARED,
                    "Row cannot wrap; use Wrap widget instead",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "group")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("children:") }) {
            args += "children: [" + children.joinToString(", ") + "]"
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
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
    public fun variantNames(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("alignment", "reverse")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> =
        listOf("gap", "padding", "background", "wrap", "scrollable", "width", "height", "borderRadius")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.row.summary",
                "Row",
                "component",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.row.gap",
                "Row",
                "gap",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.padding",
                "Row",
                "padding",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.background",
                "Row",
                "background",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.wrap",
                "Row",
                "wrap",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.scrollable",
                "Row",
                "scrollable",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.width",
                "Row",
                "width",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.height",
                "Row",
                "height",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.row.borderRadius",
                "Row",
                "borderRadius",
                DfLossSeverity.DECLARED,
                "Row cannot wrap; use Wrap widget instead",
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
            "stateful: Row owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: topStart, center, bottomEnd, topEnd, bottomStart. Declared loss: Stack has no decoration; wrap in
 * Container for background and border
 */
public object DfBoxEmitter {
    /**
     * Emits Box source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Box mapping itself.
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
                )?.value ?: "topStart"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.box.variant.unknown",
                    "Box",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Stack"
        val variantValue =
            when (variant) {
                "topstart" -> "Alignment.topLeft"
                "center" -> "Alignment.center"
                "bottomend" -> "Alignment.bottomRight"
                "topend" -> "Alignment.topRight"
                "bottomstart" -> "Alignment.bottomLeft"
                else -> "Alignment.topLeft"
            }
        args += "alignment: " + variantValue
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        if (node.hasProp("padding")) {
            losses +=
                DfLoss(
                    "flutter.box.padding",
                    "Box",
                    "padding",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.box.background",
                    "Box",
                    "background",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("width")) {
            losses +=
                DfLoss(
                    "flutter.box.width",
                    "Box",
                    "width",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("height")) {
            losses +=
                DfLoss(
                    "flutter.box.height",
                    "Box",
                    "height",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderRadius")) {
            losses +=
                DfLoss(
                    "flutter.box.borderRadius",
                    "Box",
                    "borderRadius",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderWidth")) {
            losses +=
                DfLoss(
                    "flutter.box.borderWidth",
                    "Box",
                    "borderWidth",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderColor")) {
            losses +=
                DfLoss(
                    "flutter.box.borderColor",
                    "Box",
                    "borderColor",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("elevation")) {
            losses +=
                DfLoss(
                    "flutter.box.elevation",
                    "Box",
                    "elevation",
                    DfLossSeverity.DECLARED,
                    "Stack has no decoration; wrap in Container for background and border",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("clip")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "Clip.none"
                    }

                    "hardedge" -> {
                        "Clip.hardEdge"
                    }

                    "antialias" -> {
                        "Clip.antiAlias"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.box.clip.unknown",
                                "Box",
                                "clip",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "Clip.none"
                    }
                }
            args += "clipBehavior: " + converted
        }
        node.prop("fit")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "loose" -> {
                        "StackFit.loose"
                    }

                    "expand" -> {
                        "StackFit.expand"
                    }

                    "passthrough" -> {
                        "StackFit.passthrough"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.box.fit.unknown",
                                "Box",
                                "fit",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "StackFit.loose"
                    }
                }
            args += "fit: " + converted
        }
        args += DfA11y.args(node, ctx, "group")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("children:") }) {
            args += "children: [" + children.joinToString(", ") + "]"
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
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
    public fun variantNames(): List<String> = listOf("topStart", "center", "bottomEnd", "topEnd", "bottomStart")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("clip", "fit")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> =
        listOf("padding", "background", "width", "height", "borderRadius", "borderWidth", "borderColor", "elevation")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.box.summary",
                "Box",
                "component",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.box.padding",
                "Box",
                "padding",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.background",
                "Box",
                "background",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.width",
                "Box",
                "width",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.height",
                "Box",
                "height",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.borderRadius",
                "Box",
                "borderRadius",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.borderWidth",
                "Box",
                "borderWidth",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.borderColor",
                "Box",
                "borderColor",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.box.elevation",
                "Box",
                "elevation",
                DfLossSeverity.DECLARED,
                "Stack has no decoration; wrap in Container for background and border",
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
            "stateful: Box owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: flex, fixed, expanded. Declared loss: fixed spacer size needs SizedBox instead of Spacer
 */
public object DfSpacerEmitter {
    /**
     * Emits Spacer source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Spacer mapping itself.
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
                )?.value ?: "flex"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.spacer.variant.unknown",
                    "Spacer",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "flex" -> "Spacer"
                "fixed" -> "SizedBox"
                "expanded" -> "Expanded"
                else -> "Spacer"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("flex")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 1.0 || numeric > 12.0) {
                losses +=
                    DfLoss(
                        "flutter.spacer.flex.clamp",
                        "Spacer",
                        "flex",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(1.0, 12.0)), ctx)
            args += "flex: " + converted + ".toInt()"
        }
        if (node.hasProp("width")) {
            losses +=
                DfLoss(
                    "flutter.spacer.width",
                    "Spacer",
                    "width",
                    DfLossSeverity.DECLARED,
                    "fixed spacer size needs SizedBox instead of Spacer",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("height")) {
            losses +=
                DfLoss(
                    "flutter.spacer.height",
                    "Spacer",
                    "height",
                    DfLossSeverity.DECLARED,
                    "fixed spacer size needs SizedBox instead of Spacer",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("minWidth")) {
            losses +=
                DfLoss(
                    "flutter.spacer.minWidth",
                    "Spacer",
                    "minWidth",
                    DfLossSeverity.DECLARED,
                    "fixed spacer size needs SizedBox instead of Spacer",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("minHeight")) {
            losses +=
                DfLoss(
                    "flutter.spacer.minHeight",
                    "Spacer",
                    "minHeight",
                    DfLossSeverity.DECLARED,
                    "fixed spacer size needs SizedBox instead of Spacer",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.spacer.background",
                    "Spacer",
                    "background",
                    DfLossSeverity.DECLARED,
                    "fixed spacer size needs SizedBox instead of Spacer",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "presentation")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.spacer.children",
                    "Spacer",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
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
    public fun variantNames(): List<String> = listOf("flex", "fixed", "expanded")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("flex")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("width", "height", "minWidth", "minHeight", "background")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.spacer.summary",
                "Spacer",
                "component",
                DfLossSeverity.DECLARED,
                "fixed spacer size needs SizedBox instead of Spacer",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.spacer.width",
                "Spacer",
                "width",
                DfLossSeverity.DECLARED,
                "fixed spacer size needs SizedBox instead of Spacer",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.spacer.height",
                "Spacer",
                "height",
                DfLossSeverity.DECLARED,
                "fixed spacer size needs SizedBox instead of Spacer",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.spacer.minWidth",
                "Spacer",
                "minWidth",
                DfLossSeverity.DECLARED,
                "fixed spacer size needs SizedBox instead of Spacer",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.spacer.minHeight",
                "Spacer",
                "minHeight",
                DfLossSeverity.DECLARED,
                "fixed spacer size needs SizedBox instead of Spacer",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.spacer.background",
                "Spacer",
                "background",
                DfLossSeverity.DECLARED,
                "fixed spacer size needs SizedBox instead of Spacer",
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
            "stateful: Spacer owns interactive state"
        } else {
            DfState.decision(node)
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
