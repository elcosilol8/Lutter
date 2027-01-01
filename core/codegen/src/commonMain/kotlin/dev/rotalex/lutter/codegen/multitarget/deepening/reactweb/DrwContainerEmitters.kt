package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Card (container) in this target.
 * Variants: elevated, filled, outlined. Declared loss: clickable article needs keyboard handler and tabindex
 */
public object DrwCardEmitter {
    private fun variantDeclarations(variant: String): String =
        when (variant) {
            "elevated" -> "background-color: var(--color-surface); box-shadow: 0 2px 6px rgba(0,0,0,0.2)"
            "filled" -> "background-color: var(--color-primary); color: var(--color-on-primary)"
            "outlined" -> "background-color: transparent; border: 1px solid var(--color-outline)"
            else -> "background-color: var(--color-surface)"
        }

    /**
     * Emits Card source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Card mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Card.module.css';"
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
                )?.value ?: "elevated"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.card.variant.unknown",
                    "Card",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "article"
        val variantValue =
            when (variant) {
                "elevated" -> "elevated"
                "filled" -> "filled"
                "outlined" -> "outlined"
                else -> "elevated"
            }
        declarations += variantDeclarations(variant)
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.background.alpha",
                        "Card",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.elevation.clamp",
                        "Card",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 " + converted + "px 8px rgba(0,0,0,0.18)"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.borderRadius.clamp",
                        "Card",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.borderColor.alpha",
                        "Card",
                        "borderColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-color: " + converted
        }
        node.prop("borderWidth")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.borderWidth.clamp",
                        "Card",
                        "borderWidth",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            declarations += "border-width: " + converted + "px"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.padding.clamp",
                        "Card",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("margin")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.margin.clamp",
                        "Card",
                        "margin",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "margin: " + converted + "px"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.card.onPress.empty",
                        "Card",
                        "onPress",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onClick={" + (converted) + "}"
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

                    "antialias" -> {
                        "hidden"
                    }

                    "hardedge" -> {
                        "hidden"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.card.clip.unknown",
                                "Card",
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
        node.prop("shadowColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.card.shadowColor.alpha",
                        "Card",
                        "shadowColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "box-shadow-color: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "article")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Card", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Card", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Card", declarations, ctx))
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.card.summary",
                "Card",
                "component",
                DrwLossSeverity.DECLARED,
                "clickable article needs keyboard handler and tabindex",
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
            "stateful: Card owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: plain, separated, builder, custom. Declared loss: cache extent and keyboard dismiss have no DOM equivalent
 */
public object DrwListEmitter {
    /**
     * Emits List source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the List mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './List.module.css';"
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
                    "reactweb.list.variant.unknown",
                    "List",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "ul"
        val variantValue =
            when (variant) {
                "plain" -> "plain"
                "separated" -> "separated"
                "builder" -> "builder"
                "custom" -> "custom"
                else -> "plain"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.list.padding.clamp",
                        "List",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-direction: column-reverse" else "flex-direction: column"
        }
        node.prop("shrinkWrap")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "height: fit-content" else "height: auto"
        }
        node.prop("separator")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.list.separator.clamp",
                        "List",
                        "separator",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "gap: " + converted + "px"
        }
        node.prop("horizontal")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-direction: row" else "flex-direction: column"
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

                    "clamping" -> {
                        "auto"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.list.physics.unknown",
                                "List",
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
        node.prop("itemExtent")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1024.0) {
                losses +=
                    DrwLoss(
                        "reactweb.list.itemExtent.clamp",
                        "List",
                        "itemExtent",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 1024.0)), ctx)
            declarations += "grid-auto-rows: " + converted + "px"
        }
        if (node.hasProp("cacheExtent")) {
            losses +=
                DrwLoss(
                    "reactweb.list.cacheExtent",
                    "List",
                    "cacheExtent",
                    DrwLossSeverity.DECLARED,
                    "cache extent and keyboard dismiss have no DOM equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("keyboardDismiss")) {
            losses +=
                DrwLoss(
                    "reactweb.list.keyboardDismiss",
                    "List",
                    "keyboardDismiss",
                    DrwLossSeverity.DECLARED,
                    "cache extent and keyboard dismiss have no DOM equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.list.background.alpha",
                        "List",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "list")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("List", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("List", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("List", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("plain", "separated", "builder", "custom")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("padding", "reverse", "shrinkWrap", "separator", "horizontal", "physics", "itemExtent", "background")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("cacheExtent", "keyboardDismiss")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.list.summary",
                "List",
                "component",
                DrwLossSeverity.DECLARED,
                "cache extent and keyboard dismiss have no DOM equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DrwLoss(
                "reactweb.list.cacheExtent",
                "List",
                "cacheExtent",
                DrwLossSeverity.DECLARED,
                "cache extent and keyboard dismiss have no DOM equivalent",
                "omit or wrap",
            ),
            DrwLoss(
                "reactweb.list.keyboardDismiss",
                "List",
                "keyboardDismiss",
                DrwLossSeverity.DECLARED,
                "cache extent and keyboard dismiss have no DOM equivalent",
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
            "stateful: List owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: oneLine, twoLine, threeLine, dense. Declared loss: li click handling needs inner button for keyboard access
 */
public object DrwListItemEmitter {
    /**
     * Emits ListItem source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the ListItem mapping itself.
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
            imports += "import styles from './ListItem.module.css';"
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
                )?.value ?: "oneLine"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.listitem.variant.unknown",
                    "ListItem",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "li"
        val variantValue =
            when (variant) {
                "oneline" -> "oneLine"
                "twoline" -> "twoLine"
                "threeline" -> "threeLine"
                "dense" -> "dense"
                else -> "oneLine"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("title")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.listitem.title.blank",
                        "ListItem",
                        "title",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "data-title={" + (converted) + "}"
        }
        node.prop("subtitle")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-subtitle={" + (converted) + "}"
        }
        node.prop("leadingIcon")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-leading={" + (converted) + "}"
        }
        node.prop("trailingIcon")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-trailing={" + (converted) + "}"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.listitem.onPress.empty",
                        "ListItem",
                        "onPress",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onClick={" + (converted) + "}"
        }
        node.prop("selected")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "aria-selected={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "aria-disabled={" + ("!" + converted) + "}"
        }
        node.prop("dense")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "padding-block: 4px" else "padding-block: 12px"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.listitem.background.alpha",
                        "ListItem",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("selectedBackground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.listitem.selectedBackground.alpha",
                        "ListItem",
                        "selectedBackground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("contentPadding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.listitem.contentPadding.clamp",
                        "ListItem",
                        "contentPadding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("shape")?.let { value ->
            val raw =
                DrwValues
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
                        "12px"
                    }

                    "stadium" -> {
                        "999px"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.listitem.shape.unknown",
                                "ListItem",
                                "shape",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "0"
                    }
                }
            declarations += "border-radius: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "listitem")
        if (ctx.options.semantic && tag == "div") attrs += "role={'listitem'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.listitem.a11y.label",
                    "ListItem",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("ListItem", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("ListItem", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("ListItem", declarations, ctx))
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.listitem.summary",
                "ListItem",
                "component",
                DrwLossSeverity.DECLARED,
                "li click handling needs inner button for keyboard access",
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
            "stateful: ListItem owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: alert, cupertino, bottomSheet, fullscreen, simple. Declared loss: focus trap is native with showModal
 * but not with open attribute
 */
public object DrwDialogEmitter {
    /**
     * Emits Dialog source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Dialog mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Dialog.module.css';"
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
                )?.value ?: "alert"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.dialog.variant.unknown",
                    "Dialog",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "dialog"
        val variantValue =
            when (variant) {
                "alert" -> "alert"
                "cupertino" -> "cupertino"
                "bottomsheet" -> "bottomSheet"
                "fullscreen" -> "fullscreen"
                "simple" -> "simple"
                else -> "alert"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("title")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.title.blank",
                        "Dialog",
                        "title",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("message")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-message={" + (converted) + "}"
        }
        node.prop("visible")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.visible.empty",
                        "Dialog",
                        "visible",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "open={" + (converted) + "}"
        }
        node.prop("onDismiss")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.onDismiss.empty",
                        "Dialog",
                        "onDismiss",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onClose={" + (converted) + "}"
        }
        node.prop("barrierDismissible")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-barrier={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.background.alpha",
                        "Dialog",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.elevation.clamp",
                        "Dialog",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 " + converted + "px 24px rgba(0,0,0,0.3)"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.borderRadius.clamp",
                        "Dialog",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        node.prop("insetPadding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.dialog.insetPadding.clamp",
                        "Dialog",
                        "insetPadding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "margin: " + converted + "px"
        }
        node.prop("animationType")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "none"
                    }

                    "slide" -> {
                        "transform 200ms"
                    }

                    "fade" -> {
                        "opacity 200ms"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.dialog.animationType.unknown",
                                "Dialog",
                                "animationType",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "none"
                    }
                }
            declarations += "transition: " + converted
        }
        node.prop("transparent")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "background: transparent" else "background: inherit"
        }
        attrs += DrwA11y.args(node, ctx, "dialog")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Dialog", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Dialog", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Dialog", declarations, ctx))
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
            "barrierDismissible",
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
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.dialog.summary",
                "Dialog",
                "component",
                DrwLossSeverity.DECLARED,
                "focus trap is native with showModal but not with open attribute",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Dialog owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: material, cupertino, nested. Declared loss: keyboard resize has no CSS equivalent
 */
public object DrwScaffoldEmitter {
    /**
     * Emits Scaffold source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Scaffold mapping itself.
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
            imports += "import styles from './Scaffold.module.css';"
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
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.scaffold.variant.unknown",
                    "Scaffold",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "nested" -> "nested"
                else -> "material"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.scaffold.background.alpha",
                        "Scaffold",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        if (node.hasProp("resizeToAvoidKeyboard")) {
            losses +=
                DrwLoss(
                    "reactweb.scaffold.resizeToAvoidKeyboard",
                    "Scaffold",
                    "resizeToAvoidKeyboard",
                    DrwLossSeverity.DECLARED,
                    "keyboard resize has no CSS equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("extendBody")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations +=
                if (converted == "true") "padding-bottom: 0" else "padding-bottom: env(safe-area-inset-bottom)"
        }
        node.prop("extendBehindTopBar")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "padding-top: 0" else "padding-top: 56px"
        }
        node.prop("drawerEnabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-drawer={" + (converted) + "}"
        }
        node.prop("endDrawerEnabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-end-drawer={" + (converted) + "}"
        }
        node.prop("safeArea")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "padding: env(safe-area-inset-top)" else "padding: 0"
        }
        node.prop("primary")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-primary={" + (converted) + "}"
        }
        node.prop("restorationId")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-restoration={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "main")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Scaffold", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Scaffold", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Scaffold", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("material", "cupertino", "nested")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "background",
            "extendBody",
            "extendBehindTopBar",
            "drawerEnabled",
            "endDrawerEnabled",
            "safeArea",
            "primary",
            "restorationId",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("resizeToAvoidKeyboard")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.scaffold.summary",
                "Scaffold",
                "component",
                DrwLossSeverity.DECLARED,
                "keyboard resize has no CSS equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DrwLoss(
                "reactweb.scaffold.resizeToAvoidKeyboard",
                "Scaffold",
                "resizeToAvoidKeyboard",
                DrwLossSeverity.DECLARED,
                "keyboard resize has no CSS equivalent",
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
            "stateful: Scaffold owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: vertical, horizontal, nested, custom. Declared loss: keyboard dismiss has no DOM equivalent
 */
public object DrwScrollEmitter {
    /**
     * Emits Scroll source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Scroll mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Scroll.module.css';"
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
                )?.value ?: "vertical"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.scroll.variant.unknown",
                    "Scroll",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "vertical" -> "vertical"
                "horizontal" -> "horizontal"
                "nested" -> "nested"
                "custom" -> "custom"
                else -> "vertical"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.scroll.padding.clamp",
                        "Scroll",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "flex-direction: column-reverse" else "flex-direction: column"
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

                    "clamping" -> {
                        "auto"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.scroll.physics.unknown",
                                "Scroll",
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
        node.prop("horizontal")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "overflow-x: auto" else "overflow-x: hidden"
        }
        node.prop("showScrollbar")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "scrollbar-width: auto" else "scrollbar-width: none"
        }
        if (node.hasProp("keyboardDismiss")) {
            losses +=
                DrwLoss(
                    "reactweb.scroll.keyboardDismiss",
                    "Scroll",
                    "keyboardDismiss",
                    DrwLossSeverity.DECLARED,
                    "keyboard dismiss has no DOM equivalent",
                    "see the declared loss catalog for the workaround",
                )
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
                                "reactweb.scroll.clip.unknown",
                                "Scroll",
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
        node.prop("primary")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-primary={" + (converted) + "}"
        }
        node.prop("restorationId")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-restoration={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.scroll.background.alpha",
                        "Scroll",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "region")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Scroll", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Scroll", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Scroll", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("vertical", "horizontal", "nested", "custom")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "padding",
            "reverse",
            "physics",
            "horizontal",
            "showScrollbar",
            "clip",
            "primary",
            "restorationId",
            "background",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("keyboardDismiss")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.scroll.summary",
                "Scroll",
                "component",
                DrwLossSeverity.DECLARED,
                "keyboard dismiss has no DOM equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DrwLoss(
                "reactweb.scroll.keyboardDismiss",
                "Scroll",
                "keyboardDismiss",
                DrwLossSeverity.DECLARED,
                "keyboard dismiss has no DOM equivalent",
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
            "stateful: Scroll owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: count, extent, builder, masonry. Declared loss: grid role needs row and gridcell children for full
 * semantics
 */
public object DrwGridEmitter {
    /**
     * Emits Grid source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Grid mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Grid.module.css';"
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
                )?.value ?: "count"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.grid.variant.unknown",
                    "Grid",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "count" -> "count"
                "extent" -> "extent"
                "builder" -> "builder"
                "masonry" -> "masonry"
                else -> "count"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("columns")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 1.0 || numeric > 12.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.columns.clamp",
                        "Grid",
                        "columns",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(1.0, 12.0)), ctx)
            declarations += "grid-template-columns: repeat(" + converted + ", 1fr)"
        }
        node.prop("gap")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.gap.clamp",
                        "Grid",
                        "gap",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "gap: " + converted + "px"
        }
        node.prop("crossGap")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.crossGap.clamp",
                        "Grid",
                        "crossGap",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "column-gap: " + converted + "px"
        }
        node.prop("aspectRatio")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.1 || numeric > 10.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.aspectRatio.clamp",
                        "Grid",
                        "aspectRatio",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.1, 10.0)), ctx)
            declarations += "aspect-ratio: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.padding.clamp",
                        "Grid",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("reverse")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "direction: rtl" else "direction: ltr"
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
                                "reactweb.grid.physics.unknown",
                                "Grid",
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
        node.prop("maxExtent")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 48.0 || numeric > 1024.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.maxExtent.clamp",
                        "Grid",
                        "maxExtent",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(48.0, 1024.0)), ctx)
            declarations += "grid-template-columns: repeat(auto-fill, minmax(" + converted + "px, 1fr))"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.grid.background.alpha",
                        "Grid",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "grid")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Grid", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Grid", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Grid", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("count", "extent", "builder", "masonry")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "columns",
            "gap",
            "crossGap",
            "aspectRatio",
            "padding",
            "reverse",
            "shrinkWrap",
            "physics",
            "maxExtent",
            "background",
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
                "reactweb.grid.summary",
                "Grid",
                "component",
                DrwLossSeverity.DECLARED,
                "grid role needs row and gridcell children for full semantics",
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
            "stateful: Grid owns interactive state"
        } else {
            DrwState.decision(node)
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
