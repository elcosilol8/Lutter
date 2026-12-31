package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Conditional (dynamic) in this target.
 * Variants: ifElse, visibility, switch. Declared loss: maintainState and animation have no DOM equivalent; keep
 * mounted with hidden
 */
public object DrwConditionalEmitter {
    /**
     * Emits Conditional source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Conditional mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy ==
            DrwStyleStrategy.CSS_MODULE
        ) {
            imports += "import styles from './Conditional.module.css';"
        }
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
                )?.value ?: "ifElse"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.conditional.variant.unknown",
                    "Conditional",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "ifelse" -> "ternary"
                "visibility" -> "conditional"
                "switch" -> "switch"
                else -> "ternary"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("condition")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.conditional.condition.empty",
                        "Conditional",
                        "condition",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-condition={" + (converted) + "}"
        }
        if (node.hasProp("maintainState")) {
            losses +=
                DrwLoss(
                    "reactweb.conditional.maintainState",
                    "Conditional",
                    "maintainState",
                    DrwLossSeverity.DECLARED,
                    "maintainState and animation have no DOM equivalent; keep mounted with hidden",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("maintainAnimation")) {
            losses +=
                DrwLoss(
                    "reactweb.conditional.maintainAnimation",
                    "Conditional",
                    "maintainAnimation",
                    DrwLossSeverity.DECLARED,
                    "maintainState and animation have no DOM equivalent; keep mounted with hidden",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("maintainSize")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "visibility: visible" else "visibility: hidden"
        }
        node.prop("maintainSemantics")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "aria-hidden={" + ("!" + converted) + "}"
        }
        node.prop("replacement")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-fallback={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "group")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Conditional", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle
                    .classAttribute(
                        "Conditional",
                        ctx,
                    )?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Conditional", declarations, ctx))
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
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.conditional.summary",
                "Conditional",
                "component",
                DrwLossSeverity.DECLARED,
                "maintainState and animation have no DOM equivalent; keep mounted with hidden",
                "see the loss catalog for per property workarounds",
            ),
            DrwLoss(
                "reactweb.conditional.maintainState",
                "Conditional",
                "maintainState",
                DrwLossSeverity.DECLARED,
                "maintainState and animation have no DOM equivalent; keep mounted with hidden",
                "omit or wrap",
            ),
            DrwLoss(
                "reactweb.conditional.maintainAnimation",
                "Conditional",
                "maintainAnimation",
                DrwLossSeverity.DECLARED,
                "maintainState and animation have no DOM equivalent; keep mounted with hidden",
                "omit or wrap",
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
            "stateful: Conditional owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: column, list, grid, separated. Declared loss: virtualization is absent; long lists render fully
 */
public object DrwRepeatEmitter {
    /**
     * Emits Repeat source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Repeat mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Repeat.module.css';"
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
                )?.value ?: "column"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.repeat.variant.unknown",
                    "Repeat",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "ul"
        val variantValue =
            when (variant) {
                "column" -> "map"
                "list" -> "ul"
                "grid" -> "grid"
                "separated" -> "separated"
                else -> "map"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("items")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.repeat.items.empty",
                        "Repeat",
                        "items",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-items={" + (converted) + "}"
        }
        if (node.hasProp("itemName")) {
            losses +=
                DrwLoss(
                    "reactweb.repeat.itemName",
                    "Repeat",
                    "itemName",
                    DrwLossSeverity.DECLARED,
                    "virtualization is absent; long lists render fully",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("keyField")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "key={" + ("item." + converted) + "}"
        }
        node.prop("separator")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.repeat.separator.clamp",
                        "Repeat",
                        "separator",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "gap: " + converted + "px"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-direction: column-reverse" else "flex-direction: column"
        }
        node.prop("shrinkWrap")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "height: fit-content" else "height: auto"
        }
        node.prop("physics")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "scrollable" -> {
                        "auto"
                    }

                    "never" -> {
                        "hidden"
                    }

                    "bouncing" -> {
                        "auto"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.repeat.physics.unknown",
                                "Repeat",
                                "physics",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "auto"
                    }
                }
            declarations += "overflow: " + converted
        }
        node.prop("emptyText")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-empty={" + (converted) + "}"
        }
        node.prop("headerText")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-header={" + (converted) + "}"
        }
        node.prop("onEndReached")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.repeat.onEndReached.empty",
                        "Repeat",
                        "onEndReached",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-on-end={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "list")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Repeat", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Repeat", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Repeat", declarations, ctx))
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
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
        listOf(
            "items",
            "keyField",
            "separator",
            "reverse",
            "shrinkWrap",
            "physics",
            "emptyText",
            "headerText",
            "onEndReached",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("itemName")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.repeat.summary",
                "Repeat",
                "component",
                DrwLossSeverity.DECLARED,
                "virtualization is absent; long lists render fully",
                "see the loss catalog for per property workarounds",
            ),
            DrwLoss(
                "reactweb.repeat.itemName",
                "Repeat",
                "itemName",
                DrwLossSeverity.DECLARED,
                "virtualization is absent; long lists render fully",
                "omit or wrap",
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
            "stateful: Repeat owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: plain, memo, lazy. Declared loss: lazy variant needs React.lazy and Suspense boundary
 */
public object DrwComponentInstanceEmitter {
    /**
     * Emits ComponentInstance source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the ComponentInstance mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy ==
            DrwStyleStrategy.CSS_MODULE
        ) {
            imports += "import styles from './ComponentInstance.module.css';"
        }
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
                )?.value ?: "plain"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.componentinstance.variant.unknown",
                    "ComponentInstance",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "Component"
        val variantValue =
            when (variant) {
                "plain" -> "plain"
                "memo" -> "memo"
                "lazy" -> "lazy"
                else -> "plain"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null && !node.hasProp("keyValue")) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("component")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            componentName = converted.trim('\'')
        }
        node.prop("keyValue")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "key={" + (converted) + "}"
        }
        node.prop("visible")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "display: contents" else "display: none"
        }
        attrs += DrwA11y.args(node, ctx, "group")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("ComponentInstance", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle
                    .classAttribute(
                        "ComponentInstance",
                        ctx,
                    )?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("ComponentInstance", declarations, ctx))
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
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun supportedProps(): List<String> = listOf("component", "keyValue", "visible")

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
                "reactweb.componentinstance.summary",
                "ComponentInstance",
                "component",
                DrwLossSeverity.DECLARED,
                "lazy variant needs React.lazy and Suspense boundary",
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
            "stateful: ComponentInstance owns interactive state"
        } else {
            DrwState.decision(node)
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
