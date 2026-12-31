package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Button (input) in this target.
 * Variants: filled, elevated, outlined, text, tonal, icon. Declared loss: elevation shadow is approximated, not
 * Material elevation
 */
public object DrwButtonEmitter {
    private fun variantDeclarations(variant: String): String =
        when (variant) {
            "filled" -> "background-color: var(--color-primary); color: var(--color-on-primary)"
            "elevated" -> "background-color: var(--color-surface); box-shadow: 0 2px 6px rgba(0,0,0,0.2)"
            "outlined" -> "background-color: transparent; border: 1px solid var(--color-outline)"
            "text" -> "background-color: transparent; color: var(--color-primary)"
            "tonal" -> "background-color: var(--color-primary-container)"
            "icon" -> "border-radius: 999px; aspect-ratio: 1"
            else -> "background-color: var(--color-surface)"
        }

    /**
     * Emits Button source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Button mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Button.module.css';"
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
                )?.value ?: "filled"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.button.variant.unknown",
                    "Button",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "button"
        val variantValue =
            when (variant) {
                "filled" -> "primary"
                "elevated" -> "primary"
                "outlined" -> "outline"
                "text" -> "ghost"
                "tonal" -> "secondary"
                "icon" -> "icon"
                else -> "primary"
            }
        declarations += variantDeclarations(variant)
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.button.label.blank",
                        "Button",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("onPress")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.button.onPress.empty",
                        "Button",
                        "onPress",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onClick={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.button.background.alpha",
                        "Button",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.button.foreground.alpha",
                        "Button",
                        "foreground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.button.padding.clamp",
                        "Button",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.button.borderRadius.clamp",
                        "Button",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.button.elevation.clamp",
                        "Button",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 " + converted + "px 4px rgba(0,0,0,0.25)"
        }
        node.prop("icon")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-icon={" + (converted) + "}"
        }
        node.prop("type")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "button" -> {
                        "'button'"
                    }

                    "submit" -> {
                        "'submit'"
                    }

                    "reset" -> {
                        "'reset'"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.button.type.unknown",
                                "Button",
                                "type",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'button'"
                    }
                }
            attrs += "type={" + (converted) + "}"
        }
        node.prop("loading")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "aria-busy={" + (converted) + "}"
        }
        node.prop("autofocus")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "autoFocus={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "button")
        if (ctx.options.semantic && tag == "div") attrs += "role={'button'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.button.a11y.label",
                    "Button",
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
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Button", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Button", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Button", declarations, ctx))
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
            "type",
            "loading",
            "autofocus",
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
                "reactweb.button.summary",
                "Button",
                "component",
                DrwLossSeverity.DECLARED,
                "elevation shadow is approximated, not Material elevation",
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
            "stateful: Button owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: material, adaptive, cupertino. Declared loss: native checkbox styling varies; role switch needs CSS
 */
public object DrwSwitchEmitter {
    /**
     * Emits Switch source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Switch mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Switch.module.css';"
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
                    "reactweb.switch.variant.unknown",
                    "Switch",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "input"
        val variantValue =
            when (variant) {
                "material" -> "checkbox"
                "adaptive" -> "switch"
                "cupertino" -> "switch"
                else -> "checkbox"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.switch.value.empty",
                        "Switch",
                        "value",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "checked={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.switch.onChanged.empty",
                        "Switch",
                        "onChanged",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onChange={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.switch.activeColor.alpha",
                        "Switch",
                        "activeColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "accent-color: " + converted
        }
        node.prop("inactiveColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.switch.inactiveColor.alpha",
                        "Switch",
                        "inactiveColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("thumbColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.switch.thumbColor.alpha",
                        "Switch",
                        "thumbColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.switch.label.blank",
                        "Switch",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("autofocus")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "autoFocus={" + (converted) + "}"
        }
        node.prop("name")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.switch.name.blank",
                        "Switch",
                        "name",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "name={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "switch")
        if (ctx.options.semantic && tag == "div") attrs += "role={'switch'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.switch.a11y.label",
                    "Switch",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.switch.children",
                    "Switch",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Switch", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Switch", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Switch", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "value",
            "onChanged",
            "enabled",
            "activeColor",
            "inactiveColor",
            "thumbColor",
            "label",
            "autofocus",
            "name",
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
                "reactweb.switch.summary",
                "Switch",
                "component",
                DrwLossSeverity.DECLARED,
                "native checkbox styling varies; role switch needs CSS",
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
            "stateful: Switch owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: material, adaptive, cupertino. Declared loss: tristate indeterminate must be set via ref effect
 */
public object DrwCheckboxEmitter {
    /**
     * Emits Checkbox source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Checkbox mapping itself.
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
            imports += "import styles from './Checkbox.module.css';"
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
                    "reactweb.checkbox.variant.unknown",
                    "Checkbox",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "input"
        val variantValue =
            when (variant) {
                "material" -> "checkbox"
                "adaptive" -> "checkbox"
                "cupertino" -> "checkbox"
                else -> "checkbox"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.checkbox.value.empty",
                        "Checkbox",
                        "value",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "checked={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.checkbox.onChanged.empty",
                        "Checkbox",
                        "onChanged",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onChange={" + (converted) + "}"
        }
        node.prop("tristate")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-tristate={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.checkbox.activeColor.alpha",
                        "Checkbox",
                        "activeColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "accent-color: " + converted
        }
        node.prop("checkColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.checkbox.checkColor.alpha",
                        "Checkbox",
                        "checkColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.checkbox.label.blank",
                        "Checkbox",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("name")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.checkbox.name.blank",
                        "Checkbox",
                        "name",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "name={" + (converted) + "}"
        }
        node.prop("autofocus")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "autoFocus={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "checkbox")
        if (ctx.options.semantic && tag == "div") attrs += "role={'checkbox'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.checkbox.a11y.label",
                    "Checkbox",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.checkbox.children",
                    "Checkbox",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Checkbox", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Checkbox", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Checkbox", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("value", "onChanged", "tristate", "enabled", "activeColor", "checkColor", "label", "name", "autofocus")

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
                "reactweb.checkbox.summary",
                "Checkbox",
                "component",
                DrwLossSeverity.DECLARED,
                "tristate indeterminate must be set via ref effect",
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
            "stateful: Checkbox owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: material, adaptive, cupertino, range. Declared loss: value bubble needs an output element sibling
 */
public object DrwSliderEmitter {
    /**
     * Emits Slider source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Slider mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Slider.module.css';"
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
                    "reactweb.slider.variant.unknown",
                    "Slider",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "input"
        val variantValue =
            when (variant) {
                "material" -> "range"
                "adaptive" -> "range"
                "cupertino" -> "range"
                "range" -> "range"
                else -> "range"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.slider.value.empty",
                        "Slider",
                        "value",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "value={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.slider.onChanged.empty",
                        "Slider",
                        "onChanged",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onChange={" + (converted) + "}"
        }
        node.prop("min")?.let { value ->
            val converted = DrwValues.number(value, ctx)
            attrs += "min={" + (converted) + "}"
        }
        node.prop("max")?.let { value ->
            val converted = DrwValues.number(value, ctx)
            attrs += "max={" + (converted) + "}"
        }
        node.prop("step")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1000.0) {
                losses +=
                    DrwLoss(
                        "reactweb.slider.step.clamp",
                        "Slider",
                        "step",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 1000.0)), ctx)
            attrs += "step={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.slider.activeColor.alpha",
                        "Slider",
                        "activeColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "accent-color: " + converted
        }
        node.prop("inactiveColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.slider.inactiveColor.alpha",
                        "Slider",
                        "inactiveColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("thumbColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.slider.thumbColor.alpha",
                        "Slider",
                        "thumbColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.slider.label.blank",
                        "Slider",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("showValue")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-show-value={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "slider")
        if (ctx.options.semantic && tag == "div") attrs += "role={'slider'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.slider.a11y.label",
                    "Slider",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.slider.children",
                    "Slider",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Slider", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Slider", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Slider", declarations, ctx))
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
            "showValue",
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
                "reactweb.slider.summary",
                "Slider",
                "component",
                DrwLossSeverity.DECLARED,
                "value bubble needs an output element sibling",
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
            "stateful: Slider owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: outlined, filled, underlined, search, password. Declared loss: multiline needs textarea element swap
 */
public object DrwTextFieldEmitter {
    /**
     * Emits TextField source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the TextField mapping itself.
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
            imports += "import styles from './TextField.module.css';"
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
                )?.value ?: "outlined"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.textfield.variant.unknown",
                    "TextField",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "input"
        val variantValue =
            when (variant) {
                "outlined" -> "outlined"
                "filled" -> "filled"
                "underlined" -> "underlined"
                "search" -> "search"
                "password" -> "password"
                else -> "outlined"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.textfield.value.empty",
                        "TextField",
                        "value",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "value={" + (converted) + "}"
        }
        node.prop("onChanged")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.textfield.onChanged.empty",
                        "TextField",
                        "onChanged",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onChange={" + (converted) + "}"
        }
        node.prop("placeholder")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.textfield.placeholder.blank",
                        "TextField",
                        "placeholder",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "placeholder={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.textfield.label.blank",
                        "TextField",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("helperText")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "aria-describedby={" + (converted) + "}"
        }
        node.prop("errorText")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "aria-invalid={" + (converted + " != null") + "}"
        }
        node.prop("keyboard")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "text" -> {
                        "'text'"
                    }

                    "email" -> {
                        "'email'"
                    }

                    "number" -> {
                        "'numeric'"
                    }

                    "phone" -> {
                        "'tel'"
                    }

                    "url" -> {
                        "'url'"
                    }

                    "multiline" -> {
                        "'text'"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.textfield.keyboard.unknown",
                                "TextField",
                                "keyboard",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'text'"
                    }
                }
            attrs += "inputMode={" + (converted) + "}"
        }
        node.prop("obscure")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "type={" + (converted + " ? 'password' : 'text'") + "}"
        }
        node.prop("maxLength")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100000.0) {
                losses +=
                    DrwLoss(
                        "reactweb.textfield.maxLength.clamp",
                        "TextField",
                        "maxLength",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(1.0, 100000.0)), ctx)
            attrs += "maxLength={" + (converted) + "}"
        }
        node.prop("maxLines")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100.0) {
                losses +=
                    DrwLoss(
                        "reactweb.textfield.maxLines.clamp",
                        "TextField",
                        "maxLines",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(1.0, 100.0)), ctx)
            attrs += "rows={" + (converted) + "}"
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("autofocus")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "autoFocus={" + (converted) + "}"
        }
        node.prop("readOnly")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "readOnly={" + (converted) + "}"
        }
        node.prop("autocomplete")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "autoComplete={" + (converted) + "}"
        }
        node.prop("prefixIcon")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-prefix-icon={" + (converted) + "}"
        }
        node.prop("suffixIcon")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-suffix-icon={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "textbox")
        if (ctx.options.semantic && tag == "div") attrs += "role={'textbox'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.textfield.a11y.label",
                    "TextField",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.textfield.children",
                    "TextField",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("TextField", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("TextField", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("TextField", declarations, ctx))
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
            "helperText",
            "errorText",
            "keyboard",
            "obscure",
            "maxLength",
            "maxLines",
            "enabled",
            "autofocus",
            "readOnly",
            "autocomplete",
            "prefixIcon",
            "suffixIcon",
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
                "reactweb.textfield.summary",
                "TextField",
                "component",
                DrwLossSeverity.DECLARED,
                "multiline needs textarea element swap",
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
            "stateful: TextField owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: assist, filter, input, choice, suggestion. Declared loss: delete button must be a separate focusable
 * element
 */
public object DrwChipEmitter {
    private fun variantDeclarations(variant: String): String =
        when (variant) {
            "assist" -> "background-color: var(--color-surface-variant)"
            "filter" -> "border: 1px solid var(--color-outline)"
            "input" -> "background-color: var(--color-surface-variant)"
            "choice" -> "border: 1px solid var(--color-outline)"
            "suggestion" -> "background-color: var(--color-surface)"
            else -> "background-color: var(--color-surface)"
        }

    /**
     * Emits Chip source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Chip mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Chip.module.css';"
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
                )?.value ?: "assist"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.chip.variant.unknown",
                    "Chip",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "button"
        val variantValue =
            when (variant) {
                "assist" -> "assist"
                "filter" -> "filter"
                "input" -> "input"
                "choice" -> "choice"
                "suggestion" -> "suggestion"
                else -> "assist"
            }
        declarations += variantDeclarations(variant)
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.chip.label.blank",
                        "Chip",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("selected")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "aria-pressed={" + (converted) + "}"
        }
        node.prop("onPress")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.chip.onPress.empty",
                        "Chip",
                        "onPress",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onClick={" + (converted) + "}"
        }
        node.prop("onDeleted")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.chip.onDeleted.empty",
                        "Chip",
                        "onDeleted",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-on-delete={" + (converted) + "}"
        }
        node.prop("avatar")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-avatar={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.chip.background.alpha",
                        "Chip",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.chip.foreground.alpha",
                        "Chip",
                        "foreground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("enabled")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "disabled={" + ("!" + converted) + "}"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.chip.borderColor.alpha",
                        "Chip",
                        "borderColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-color: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.chip.padding.clamp",
                        "Chip",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        attrs += DrwA11y.args(node, ctx, "button")
        if (ctx.options.semantic && tag == "div") attrs += "role={'button'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.chip.a11y.label",
                    "Chip",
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
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Chip", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Chip", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Chip", declarations, ctx))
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.chip.summary",
                "Chip",
                "component",
                DrwLossSeverity.DECLARED,
                "delete button must be a separate focusable element",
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
            "stateful: Chip owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: regular, small, large, extended. Declared loss: extended label and icon order needs flex layout
 */
public object DrwFabEmitter {
    private fun variantDeclarations(variant: String): String =
        when (variant) {
            "regular" -> "width: 56px; height: 56px"
            "small" -> "width: 40px; height: 40px"
            "large" -> "width: 96px; height: 96px"
            "extended" -> "padding-inline: 20px"
            else -> "background-color: var(--color-surface)"
        }

    /**
     * Emits Fab source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Fab mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Fab.module.css';"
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
                )?.value ?: "regular"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.fab.variant.unknown",
                    "Fab",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "button"
        val variantValue =
            when (variant) {
                "regular" -> "regular"
                "small" -> "small"
                "large" -> "large"
                "extended" -> "extended"
                else -> "regular"
            }
        declarations += variantDeclarations(variant)
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("icon")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-icon={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.fab.label.blank",
                        "Fab",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("onPress")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.fab.onPress.empty",
                        "Fab",
                        "onPress",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "onClick={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.fab.background.alpha",
                        "Fab",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.fab.foreground.alpha",
                        "Fab",
                        "foreground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.fab.elevation.clamp",
                        "Fab",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 " + converted + "px 6px rgba(0,0,0,0.3)"
        }
        node.prop("tooltip")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "title={" + (converted) + "}"
        }
        node.prop("heroTag")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "data-hero={" + (converted) + "}"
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
                    "circle" -> {
                        "50%"
                    }

                    "rounded" -> {
                        "16px"
                    }

                    "square" -> {
                        "0"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.fab.shape.unknown",
                                "Fab",
                                "shape",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "50%"
                    }
                }
            declarations += "border-radius: " + converted
        }
        node.prop("position")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "bottomend" -> {
                        "fixed"
                    }

                    "bottomcenter" -> {
                        "fixed"
                    }

                    "miniend" -> {
                        "fixed"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.fab.position.unknown",
                                "Fab",
                                "position",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "fixed"
                    }
                }
            declarations += "position: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "button")
        if (ctx.options.semantic && tag == "div") attrs += "role={'button'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.fab.a11y.label",
                    "Fab",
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
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Fab", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Fab", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Fab", declarations, ctx))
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
    public fun variantNames(): List<String> = listOf("regular", "small", "large", "extended")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "icon",
            "label",
            "onPress",
            "background",
            "foreground",
            "elevation",
            "tooltip",
            "heroTag",
            "shape",
            "position",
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
                "reactweb.fab.summary",
                "Fab",
                "component",
                DrwLossSeverity.DECLARED,
                "extended label and icon order needs flex layout",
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
            "stateful: Fab owns interactive state"
        } else {
            DrwState.decision(node)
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
