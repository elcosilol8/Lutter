package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Column (layout) in this target.
 * Variants: start, center, end, spaceBetween, spaceAround, spaceEvenly. Declared loss: mainAxisSize maps to height
 * only approximately
 */
public object DrwColumnEmitter {
    /**
     * Emits Column source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Column mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Column.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.column.variant.unknown",
                    "Column",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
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
        declarations += "display: flex"
        declarations += "flex-direction: column"
        declarations += "justify-content: " + variantValue
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("gap")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.column.gap.clamp",
                        "Column",
                        "gap",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "gap: " + converted + "px"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.column.padding.clamp",
                        "Column",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.column.background.alpha",
                        "Column",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "flex-start"
                    }

                    "center" -> {
                        "center"
                    }

                    "end" -> {
                        "flex-end"
                    }

                    "stretch" -> {
                        "stretch"
                    }

                    "baseline" -> {
                        "baseline"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.column.alignment.unknown",
                                "Column",
                                "alignment",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "flex-start"
                    }
                }
            declarations += "align-items: " + converted
        }
        node.prop("mainAxisSize")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "min" -> {
                        "fit-content"
                    }

                    "max" -> {
                        "100%"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.column.mainAxisSize.unknown",
                                "Column",
                                "mainAxisSize",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "fit-content"
                    }
                }
            declarations += "height: " + converted
        }
        node.prop("reverse")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-direction: column-reverse" else "flex-direction: column"
        }
        node.prop("scrollable")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "overflow-y: auto" else "overflow-y: visible"
        }
        node.prop("width")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.column.width.clamp",
                        "Column",
                        "width",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "width: " + converted + "px"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.column.height.clamp",
                        "Column",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.column.borderRadius.clamp",
                        "Column",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        attrs += DrwA11y.args(node, ctx, "group")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Column", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Column", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Column", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
        listOf(
            "gap",
            "padding",
            "background",
            "alignment",
            "mainAxisSize",
            "reverse",
            "scrollable",
            "width",
            "height",
            "borderRadius",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.column.summary",
                "Column",
                "component",
                DrwLossSeverity.DECLARED,
                "mainAxisSize maps to height only approximately",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Column owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: start, center, end, spaceBetween, spaceAround, spaceEvenly. Declared loss: baseline alignment needs
 * text children to take effect
 */
public object DrwRowEmitter {
    /**
     * Emits Row source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Row mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Row.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.row.variant.unknown",
                    "Row",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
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
        declarations += "display: flex"
        declarations += "flex-direction: row"
        declarations += "justify-content: " + variantValue
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("gap")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.row.gap.clamp",
                        "Row",
                        "gap",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "gap: " + converted + "px"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.row.padding.clamp",
                        "Row",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.row.background.alpha",
                        "Row",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "flex-start"
                    }

                    "center" -> {
                        "center"
                    }

                    "end" -> {
                        "flex-end"
                    }

                    "stretch" -> {
                        "stretch"
                    }

                    "baseline" -> {
                        "baseline"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.row.alignment.unknown",
                                "Row",
                                "alignment",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "flex-start"
                    }
                }
            declarations += "align-items: " + converted
        }
        node.prop("wrap")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-wrap: wrap" else "flex-wrap: nowrap"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-direction: row-reverse" else "flex-direction: row"
        }
        node.prop("scrollable")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "overflow-x: auto" else "overflow-x: visible"
        }
        node.prop("width")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.row.width.clamp",
                        "Row",
                        "width",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "width: " + converted + "px"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.row.height.clamp",
                        "Row",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.row.borderRadius.clamp",
                        "Row",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        attrs += DrwA11y.args(node, ctx, "group")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Row", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Row", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Row", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
        listOf(
            "gap",
            "padding",
            "background",
            "alignment",
            "wrap",
            "reverse",
            "scrollable",
            "width",
            "height",
            "borderRadius",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.row.summary",
                "Row",
                "component",
                DrwLossSeverity.DECLARED,
                "baseline alignment needs text children to take effect",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Row owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: topStart, center, bottomEnd, topEnd, bottomStart. Declared loss: antiAlias clipping has no CSS
 * distinction from hidden
 */
public object DrwBoxEmitter {
    /**
     * Emits Box source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Box mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Box.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.box.variant.unknown",
                    "Box",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "topstart" -> "flex-start"
                "center" -> "center"
                "bottomend" -> "flex-end"
                "topend" -> "flex-end"
                "bottomstart" -> "flex-start"
                else -> "flex-start"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.padding.clamp",
                        "Box",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.background.alpha",
                        "Box",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.width.clamp",
                        "Box",
                        "width",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "width: " + converted + "px"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.height.clamp",
                        "Box",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.borderRadius.clamp",
                        "Box",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        node.prop("borderWidth")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.borderWidth.clamp",
                        "Box",
                        "borderWidth",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            declarations += "border-width: " + converted + "px"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.borderColor.alpha",
                        "Box",
                        "borderColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.box.elevation.clamp",
                        "Box",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 " + converted + "px " + converted + "px rgba(0,0,0,0.2)"
        }
        node.prop("clip")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "visible"
                    }

                    "hardedge" -> {
                        "hidden"
                    }

                    "antialias" -> {
                        "hidden"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.box.clip.unknown",
                                "Box",
                                "clip",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "visible"
                    }
                }
            declarations += "overflow: " + converted
        }
        node.prop("fit")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "loose" -> {
                        "relative"
                    }

                    "expand" -> {
                        "absolute"
                    }

                    "passthrough" -> {
                        "static"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.box.fit.unknown",
                                "Box",
                                "fit",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "relative"
                    }
                }
            declarations += "position: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "group")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Box", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Box", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Box", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
            "fit",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.box.summary",
                "Box",
                "component",
                DrwLossSeverity.DECLARED,
                "antiAlias clipping has no CSS distinction from hidden",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Box owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: flex, fixed, expanded. Declared loss: spacer div needs aria-hidden to stay presentational
 */
public object DrwSpacerEmitter {
    /**
     * Emits Spacer source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Spacer mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Spacer.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.spacer.variant.unknown",
                    "Spacer",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "flex" -> "flex"
                "fixed" -> "fixed"
                "expanded" -> "expanded"
                else -> "flex"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("flex")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 1.0 || numeric > 12.0) {
                losses +=
                    DrwLoss(
                        "reactweb.spacer.flex.clamp",
                        "Spacer",
                        "flex",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(1.0, 12.0)), ctx)
            declarations += "flex: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.spacer.width.clamp",
                        "Spacer",
                        "width",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "width: " + converted + "px"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.spacer.height.clamp",
                        "Spacer",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("minWidth")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.spacer.minWidth.clamp",
                        "Spacer",
                        "minWidth",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "min-width: " + converted + "px"
        }
        node.prop("minHeight")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.spacer.minHeight.clamp",
                        "Spacer",
                        "minHeight",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "min-height: " + converted + "px"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.spacer.background.alpha",
                        "Spacer",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "presentation")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.spacer.children",
                    "Spacer",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Spacer", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Spacer", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Spacer", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.spacer.summary",
                "Spacer",
                "component",
                DrwLossSeverity.DECLARED,
                "spacer div needs aria-hidden to stay presentational",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Spacer owns interactive state"
        } else {
            DrwState.decision(node)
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
