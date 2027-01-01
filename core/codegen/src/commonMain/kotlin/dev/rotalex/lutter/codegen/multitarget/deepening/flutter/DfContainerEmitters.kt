package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Card (container) in this target.
 * Variants: elevated, filled, outlined. Declared loss: padding and tap need Padding and InkWell wrappers
 */
public object DfCardEmitter {
    /**
     * Emits Card source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Card mapping itself.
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
                )?.value ?: "elevated"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.card.variant.unknown",
                    "Card",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "elevated" -> "Card"
                "filled" -> "Card.filled"
                "outlined" -> "Card.outlined"
                else -> "Card"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.card.background.alpha",
                        "Card",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.card.elevation.clamp",
                        "Card",
                        "elevation",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "elevation: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DfLoss(
                        "flutter.card.borderRadius.clamp",
                        "Card",
                        "borderRadius",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            args += "shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(" + converted + "))"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.card.borderColor.alpha",
                        "Card",
                        "borderColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "shape: RoundedRectangleBorder(side: BorderSide(color: " + converted + "))"
        }
        if (node.hasProp("borderWidth")) {
            losses +=
                DfLoss(
                    "flutter.card.borderWidth",
                    "Card",
                    "borderWidth",
                    DfLossSeverity.DECLARED,
                    "padding and tap need Padding and InkWell wrappers",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("padding")) {
            losses +=
                DfLoss(
                    "flutter.card.padding",
                    "Card",
                    "padding",
                    DfLossSeverity.DECLARED,
                    "padding and tap need Padding and InkWell wrappers",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("margin")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.card.margin.clamp",
                        "Card",
                        "margin",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "margin: EdgeInsets.all(" + converted + ")"
        }
        if (node.hasProp("onPress")) {
            losses +=
                DfLoss(
                    "flutter.card.onPress",
                    "Card",
                    "onPress",
                    DfLossSeverity.DECLARED,
                    "padding and tap need Padding and InkWell wrappers",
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

                    "antialias" -> {
                        "Clip.antiAlias"
                    }

                    "hardedge" -> {
                        "Clip.hardEdge"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.card.clip.unknown",
                                "Card",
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
        node.prop("shadowColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.card.shadowColor.alpha",
                        "Card",
                        "shadowColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "shadowColor: " + converted
        }
        args += DfA11y.args(node, ctx, "article")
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
    public fun variantNames(): List<String> = listOf("elevated", "filled", "outlined")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("background", "elevation", "borderRadius", "borderColor", "margin", "clip", "shadowColor")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("borderWidth", "padding", "onPress")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.card.summary",
                "Card",
                "component",
                DfLossSeverity.DECLARED,
                "padding and tap need Padding and InkWell wrappers",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.card.borderWidth",
                "Card",
                "borderWidth",
                DfLossSeverity.DECLARED,
                "padding and tap need Padding and InkWell wrappers",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.card.padding",
                "Card",
                "padding",
                DfLossSeverity.DECLARED,
                "padding and tap need Padding and InkWell wrappers",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.card.onPress",
                "Card",
                "onPress",
                DfLossSeverity.DECLARED,
                "padding and tap need Padding and InkWell wrappers",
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
            "stateful: Card owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: plain, separated, builder, custom. Declared loss: separator needs ListView.separated constructor
 */
public object DfListEmitter {
    /**
     * Emits List source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the List mapping itself.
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
                    "flutter.list.variant.unknown",
                    "List",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "plain" -> "ListView"
                "separated" -> "ListView.separated"
                "builder" -> "ListView.builder"
                "custom" -> "ListView.custom"
                else -> "ListView"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.list.padding.clamp",
                        "List",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "padding: EdgeInsets.all(" + converted + ")"
        }
        node.prop("reverse")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "reverse: " + converted
        }
        node.prop("shrinkWrap")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "shrinkWrap: " + converted
        }
        if (node.hasProp("separator")) {
            losses +=
                DfLoss(
                    "flutter.list.separator",
                    "List",
                    "separator",
                    DfLossSeverity.DECLARED,
                    "separator needs ListView.separated constructor",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("horizontal")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "scrollDirection: " + converted + " ? Axis.horizontal : Axis.vertical"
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

                    "clamping" -> {
                        "ClampingScrollPhysics()"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.list.physics.unknown",
                                "List",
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
        node.prop("itemExtent")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1024.0) {
                losses +=
                    DfLoss(
                        "flutter.list.itemExtent.clamp",
                        "List",
                        "itemExtent",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 1024.0)), ctx)
            args += "itemExtent: " + converted
        }
        node.prop("cacheExtent")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 10000.0) {
                losses +=
                    DfLoss(
                        "flutter.list.cacheExtent.clamp",
                        "List",
                        "cacheExtent",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 10000.0)), ctx)
            args += "cacheExtent: " + converted
        }
        node.prop("keyboardDismiss")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "manual" -> {
                        "ScrollViewKeyboardDismissBehavior.manual"
                    }

                    "ondrag" -> {
                        "ScrollViewKeyboardDismissBehavior.onDrag"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.list.keyboardDismiss.unknown",
                                "List",
                                "keyboardDismiss",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "ScrollViewKeyboardDismissBehavior.manual"
                    }
                }
            args += "keyboardDismissBehavior: " + converted
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.list.background",
                    "List",
                    "background",
                    DfLossSeverity.DECLARED,
                    "separator needs ListView.separated constructor",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "list")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("children:") }) {
            args += "children: [" + children.joinToString(", ") + "]"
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
    public fun variantNames(): List<String> = listOf("plain", "separated", "builder", "custom")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "padding",
            "reverse",
            "shrinkWrap",
            "horizontal",
            "physics",
            "itemExtent",
            "cacheExtent",
            "keyboardDismiss",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("separator", "background")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.list.summary",
                "List",
                "component",
                DfLossSeverity.DECLARED,
                "separator needs ListView.separated constructor",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.list.separator",
                "List",
                "separator",
                DfLossSeverity.DECLARED,
                "separator needs ListView.separated constructor",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.list.background",
                "List",
                "background",
                DfLossSeverity.DECLARED,
                "separator needs ListView.separated constructor",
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
            "stateful: List owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: oneLine, twoLine, threeLine, dense. Declared loss: three-line layout is inferred from subtitle presence
 */
public object DfListItemEmitter {
    /**
     * Emits ListItem source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the ListItem mapping itself.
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
                )?.value ?: "oneLine"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.listitem.variant.unknown",
                    "ListItem",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "ListTile"
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoListTile"
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("title")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.listitem.title.blank",
                        "ListItem",
                        "title",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "title: Text(" + converted + ")"
        }
        node.prop("subtitle")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "subtitle: Text(" + converted + ")"
        }
        node.prop("leadingIcon")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "leading: Icon(Icons." + converted + ")"
        }
        node.prop("trailingIcon")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "trailing: Icon(Icons." + converted + ")"
        }
        node.prop("onPress")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.listitem.onPress.empty",
                        "ListItem",
                        "onPress",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onTap: " + converted
        }
        node.prop("selected")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "selected: " + converted
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "enabled: " + converted
        }
        node.prop("dense")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "dense: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.listitem.background.alpha",
                        "ListItem",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "tileColor: " + converted
        }
        node.prop("selectedBackground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.listitem.selectedBackground.alpha",
                        "ListItem",
                        "selectedBackground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "selectedTileColor: " + converted
        }
        node.prop("contentPadding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.listitem.contentPadding.clamp",
                        "ListItem",
                        "contentPadding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "contentPadding: EdgeInsets.all(" + converted + ")"
        }
        node.prop("shape")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "rectangle" -> {
                        "RoundedRectangleBorder()"
                    }

                    "rounded" -> {
                        "RoundedRectangleBorder(borderRadius: BorderRadius.circular(12))"
                    }

                    "stadium" -> {
                        "StadiumBorder()"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.listitem.shape.unknown",
                                "ListItem",
                                "shape",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "RoundedRectangleBorder()"
                    }
                }
            args += "shape: " + converted
        }
        args += DfA11y.args(node, ctx, "listitem")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.listitem.a11y.label",
                    "ListItem",
                    "accessibilityLabel",
                    DfLossSeverity.APPROXIMATED,
                    "interactive component without an explicit label",
                    "derive the label from visible text",
                )
        }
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
            "selectedBackground",
            "contentPadding",
            "shape",
        )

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
                "flutter.listitem.summary",
                "ListItem",
                "component",
                DfLossSeverity.DECLARED,
                "three-line layout is inferred from subtitle presence",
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
            "stateful: ListItem owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: alert, cupertino, bottomSheet, fullscreen, simple. Declared loss: visibility is imperative via
 * showDialog, not a prop
 */
public object DfDialogEmitter {
    /**
     * Emits Dialog source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Dialog mapping itself.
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
                )?.value ?: "alert"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.dialog.variant.unknown",
                    "Dialog",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "alert" -> "AlertDialog"
                "cupertino" -> "CupertinoAlertDialog"
                "bottomsheet" -> "ModalBottomSheet"
                "fullscreen" -> "Dialog.fullscreen"
                "simple" -> "SimpleDialog"
                else -> "AlertDialog"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoAlertDialog"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "alert") {
            losses +=
                DfLoss(
                    "flutter.dialog.adaptive",
                    "Dialog",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("title")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.dialog.title.blank",
                        "Dialog",
                        "title",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "title: Text(" + converted + ")"
        }
        node.prop("message")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "content: Text(" + converted + ")"
        }
        if (node.hasProp("visible")) {
            losses +=
                DfLoss(
                    "flutter.dialog.visible",
                    "Dialog",
                    "visible",
                    DfLossSeverity.DECLARED,
                    "visibility is imperative via showDialog, not a prop",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("onDismiss")) {
            losses +=
                DfLoss(
                    "flutter.dialog.onDismiss",
                    "Dialog",
                    "onDismiss",
                    DfLossSeverity.DECLARED,
                    "visibility is imperative via showDialog, not a prop",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("barrierDismissible")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "barrierDismissible: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.dialog.background.alpha",
                        "Dialog",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.dialog.elevation.clamp",
                        "Dialog",
                        "elevation",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "elevation: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DfLoss(
                        "flutter.dialog.borderRadius.clamp",
                        "Dialog",
                        "borderRadius",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            args += "shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(" + converted + "))"
        }
        node.prop("insetPadding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.dialog.insetPadding.clamp",
                        "Dialog",
                        "insetPadding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "insetPadding: EdgeInsets.all(" + converted + ")"
        }
        if (node.hasProp("animationType")) {
            losses +=
                DfLoss(
                    "flutter.dialog.animationType",
                    "Dialog",
                    "animationType",
                    DfLossSeverity.DECLARED,
                    "visibility is imperative via showDialog, not a prop",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("transparent")) {
            losses +=
                DfLoss(
                    "flutter.dialog.transparent",
                    "Dialog",
                    "transparent",
                    DfLossSeverity.DECLARED,
                    "visibility is imperative via showDialog, not a prop",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "dialog")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("content:") }) {
            args +=
                "content: " +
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
    public fun variantNames(): List<String> = listOf("alert", "cupertino", "bottomSheet", "fullscreen", "simple")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("title", "message", "barrierDismissible", "background", "elevation", "borderRadius", "insetPadding")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("visible", "onDismiss", "animationType", "transparent")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.dialog.summary",
                "Dialog",
                "component",
                DfLossSeverity.DECLARED,
                "visibility is imperative via showDialog, not a prop",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.dialog.visible",
                "Dialog",
                "visible",
                DfLossSeverity.DECLARED,
                "visibility is imperative via showDialog, not a prop",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.dialog.onDismiss",
                "Dialog",
                "onDismiss",
                DfLossSeverity.DECLARED,
                "visibility is imperative via showDialog, not a prop",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.dialog.animationType",
                "Dialog",
                "animationType",
                DfLossSeverity.DECLARED,
                "visibility is imperative via showDialog, not a prop",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.dialog.transparent",
                "Dialog",
                "transparent",
                DfLossSeverity.DECLARED,
                "visibility is imperative via showDialog, not a prop",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Dialog owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, cupertino, nested. Declared loss: safe area is handled by body SafeArea wrapper
 */
public object DfScaffoldEmitter {
    /**
     * Emits Scaffold source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Scaffold mapping itself.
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
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.scaffold.variant.unknown",
                    "Scaffold",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "Scaffold"
                "cupertino" -> "CupertinoPageScaffold"
                "nested" -> "NestedScrollView"
                else -> "Scaffold"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoPageScaffold"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.scaffold.adaptive",
                    "Scaffold",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.scaffold.background.alpha",
                        "Scaffold",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("resizeToAvoidKeyboard")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "resizeToAvoidBottomInset: " + converted
        }
        node.prop("extendBody")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "extendBody: " + converted
        }
        node.prop("extendBehindTopBar")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "extendBodyBehindAppBar: " + converted
        }
        node.prop("drawerEnabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "drawerEnableOpenDragGesture: " + converted
        }
        node.prop("endDrawerEnabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "endDrawerEnableOpenDragGesture: " + converted
        }
        if (node.hasProp("safeArea")) {
            losses +=
                DfLoss(
                    "flutter.scaffold.safeArea",
                    "Scaffold",
                    "safeArea",
                    DfLossSeverity.DECLARED,
                    "safe area is handled by body SafeArea wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("primary")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "primary: " + converted
        }
        node.prop("restorationId")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "restorationId: " + converted
        }
        args += DfA11y.args(node, ctx, "main")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("body:") }) {
            args +=
                "body: " +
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
    public fun variantNames(): List<String> = listOf("material", "cupertino", "nested")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "background",
            "resizeToAvoidKeyboard",
            "extendBody",
            "extendBehindTopBar",
            "drawerEnabled",
            "endDrawerEnabled",
            "primary",
            "restorationId",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("safeArea")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.scaffold.summary",
                "Scaffold",
                "component",
                DfLossSeverity.DECLARED,
                "safe area is handled by body SafeArea wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.scaffold.safeArea",
                "Scaffold",
                "safeArea",
                DfLossSeverity.DECLARED,
                "safe area is handled by body SafeArea wrapper",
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
            "stateful: Scaffold owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: vertical, horizontal, nested, custom. Declared loss: scrollbar needs Scrollbar wrapper widget
 */
public object DfScrollEmitter {
    /**
     * Emits Scroll source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Scroll mapping itself.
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
                )?.value ?: "vertical"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.scroll.variant.unknown",
                    "Scroll",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "vertical" -> "SingleChildScrollView"
                "horizontal" -> "SingleChildScrollView"
                "nested" -> "NestedScrollView"
                "custom" -> "CustomScrollView"
                else -> "SingleChildScrollView"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CustomScrollView"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "vertical") {
            losses +=
                DfLoss(
                    "flutter.scroll.adaptive",
                    "Scroll",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.scroll.padding.clamp",
                        "Scroll",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "padding: EdgeInsets.all(" + converted + ")"
        }
        node.prop("reverse")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "reverse: " + converted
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

                    "clamping" -> {
                        "ClampingScrollPhysics()"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.scroll.physics.unknown",
                                "Scroll",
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
        node.prop("horizontal")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "scrollDirection: " + converted + " ? Axis.horizontal : Axis.vertical"
        }
        if (node.hasProp("showScrollbar")) {
            losses +=
                DfLoss(
                    "flutter.scroll.showScrollbar",
                    "Scroll",
                    "showScrollbar",
                    DfLossSeverity.DECLARED,
                    "scrollbar needs Scrollbar wrapper widget",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("keyboardDismiss")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "manual" -> {
                        "ScrollViewKeyboardDismissBehavior.manual"
                    }

                    "ondrag" -> {
                        "ScrollViewKeyboardDismissBehavior.onDrag"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.scroll.keyboardDismiss.unknown",
                                "Scroll",
                                "keyboardDismiss",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "ScrollViewKeyboardDismissBehavior.manual"
                    }
                }
            args += "keyboardDismissBehavior: " + converted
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
                                "flutter.scroll.clip.unknown",
                                "Scroll",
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
        node.prop("primary")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "primary: " + converted
        }
        node.prop("restorationId")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "restorationId: " + converted
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.scroll.background",
                    "Scroll",
                    "background",
                    DfLossSeverity.DECLARED,
                    "scrollbar needs Scrollbar wrapper widget",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "region")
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
    public fun variantNames(): List<String> = listOf("vertical", "horizontal", "nested", "custom")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("padding", "reverse", "physics", "horizontal", "keyboardDismiss", "clip", "primary", "restorationId")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("showScrollbar", "background")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.scroll.summary",
                "Scroll",
                "component",
                DfLossSeverity.DECLARED,
                "scrollbar needs Scrollbar wrapper widget",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.scroll.showScrollbar",
                "Scroll",
                "showScrollbar",
                DfLossSeverity.DECLARED,
                "scrollbar needs Scrollbar wrapper widget",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.scroll.background",
                "Scroll",
                "background",
                DfLossSeverity.DECLARED,
                "scrollbar needs Scrollbar wrapper widget",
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
            "stateful: Scroll owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: count, extent, builder, masonry. Declared loss: masonry needs flutter_staggered_grid_view package
 */
public object DfGridEmitter {
    /**
     * Emits Grid source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Grid mapping itself.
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
        if ((node.prop("variant") as? MtValue.Text)?.value ==
            "masonry"
        ) {
            imports += "package:flutter_staggered_grid_view/flutter_staggered_grid_view.dart"
        }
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
                )?.value ?: "count"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.grid.variant.unknown",
                    "Grid",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "count" -> "GridView.count"
                "extent" -> "GridView.extent"
                "builder" -> "GridView.builder"
                "masonry" -> "MasonryGridView"
                else -> "GridView.count"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("columns")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 1.0 || numeric > 12.0) {
                losses +=
                    DfLoss(
                        "flutter.grid.columns.clamp",
                        "Grid",
                        "columns",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(1.0, 12.0)), ctx)
            args += "crossAxisCount: " + converted + ".toInt()"
        }
        node.prop("gap")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.grid.gap.clamp",
                        "Grid",
                        "gap",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "mainAxisSpacing: " + converted
        }
        node.prop("crossGap")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.grid.crossGap.clamp",
                        "Grid",
                        "crossGap",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "crossAxisSpacing: " + converted
        }
        node.prop("aspectRatio")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.1 || numeric > 10.0) {
                losses +=
                    DfLoss(
                        "flutter.grid.aspectRatio.clamp",
                        "Grid",
                        "aspectRatio",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.1, 10.0)), ctx)
            args += "childAspectRatio: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.grid.padding.clamp",
                        "Grid",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "padding: EdgeInsets.all(" + converted + ")"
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
                                "flutter.grid.physics.unknown",
                                "Grid",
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
        node.prop("maxExtent")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 48.0 || numeric > 1024.0) {
                losses +=
                    DfLoss(
                        "flutter.grid.maxExtent.clamp",
                        "Grid",
                        "maxExtent",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(48.0, 1024.0)), ctx)
            args += "maxCrossAxisExtent: " + converted
        }
        if (node.hasProp("background")) {
            losses +=
                DfLoss(
                    "flutter.grid.background",
                    "Grid",
                    "background",
                    DfLossSeverity.DECLARED,
                    "masonry needs flutter_staggered_grid_view package",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "grid")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("children:") }) {
            args += "children: [" + children.joinToString(", ") + "]"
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
    public fun variantNames(): List<String> = listOf("count", "extent", "builder", "masonry")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("columns", "gap", "crossGap", "aspectRatio", "padding", "reverse", "shrinkWrap", "physics", "maxExtent")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("background")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.grid.summary",
                "Grid",
                "component",
                DfLossSeverity.DECLARED,
                "masonry needs flutter_staggered_grid_view package",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.grid.background",
                "Grid",
                "background",
                DfLossSeverity.DECLARED,
                "masonry needs flutter_staggered_grid_view package",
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
            "stateful: Grid owns interactive state"
        } else {
            DfState.decision(node)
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
