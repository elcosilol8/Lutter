package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Button (input) in this target.
 * Variants: filled, elevated, outlined, text, tonal, icon. Declared loss: form submit type has no Flutter equivalent
 */
public object DfButtonEmitter {
    /**
     * Emits Button source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Button mapping itself.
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
                )?.value ?: "filled"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.button.variant.unknown",
                    "Button",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "filled" -> "FilledButton"
                "elevated" -> "ElevatedButton"
                "outlined" -> "OutlinedButton"
                "text" -> "TextButton"
                "tonal" -> "FilledButton.tonal"
                "icon" -> "IconButton"
                else -> "FilledButton"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoButton"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "filled") {
            losses +=
                DfLoss(
                    "flutter.button.adaptive",
                    "Button",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.button.label.blank",
                        "Button",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "child: Text(" + converted + ")"
        }
        node.prop("onPress")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.button.onPress.empty",
                        "Button",
                        "onPress",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onPressed: " + converted
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "onPressed: " + converted + " ? onPressed : null"
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.button.background.alpha",
                        "Button",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "style: FilledButton.styleFrom(backgroundColor: " + converted + ")"
        }
        node.prop("foreground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.button.foreground.alpha",
                        "Button",
                        "foreground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "style: FilledButton.styleFrom(foregroundColor: " + converted + ")"
        }
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.button.padding.clamp",
                        "Button",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "style: FilledButton.styleFrom(padding: EdgeInsets.all(" + converted + "))"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DfLoss(
                        "flutter.button.borderRadius.clamp",
                        "Button",
                        "borderRadius",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            args +=
                "style: FilledButton.styleFrom(shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(" +
                converted +
                ")))"
        }
        node.prop("elevation")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.button.elevation.clamp",
                        "Button",
                        "elevation",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "style: FilledButton.styleFrom(elevation: " + converted + ")"
        }
        node.prop("icon")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "icon: Icon(Icons." + converted + ")"
        }
        if (node.hasProp("type")) {
            losses +=
                DfLoss(
                    "flutter.button.type",
                    "Button",
                    "type",
                    DfLossSeverity.DECLARED,
                    "form submit type has no Flutter equivalent",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("loading")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "child: " + converted + " ? const CircularProgressIndicator.adaptive() : child"
        }
        node.prop("autofocus")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "autofocus: " + converted
        }
        args += DfA11y.args(node, ctx, "button")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.button.a11y.label",
                    "Button",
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
            args += "child: " + children.first()
        }
        if (children.size > 1) {
            losses +=
                DfLoss(
                    "flutter.button.children.many",
                    "Button",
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
            "loading",
            "autofocus",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("type")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.button.summary",
                "Button",
                "component",
                DfLossSeverity.DECLARED,
                "form submit type has no Flutter equivalent",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.button.type",
                "Button",
                "type",
                DfLossSeverity.DECLARED,
                "form submit type has no Flutter equivalent",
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
            "stateful: Button owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, adaptive, cupertino. Declared loss: label needs a ListTile or Row wrapper
 */
public object DfSwitchEmitter {
    /**
     * Emits Switch source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Switch mapping itself.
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
                    "flutter.switch.variant.unknown",
                    "Switch",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "Switch"
                "adaptive" -> "Switch.adaptive"
                "cupertino" -> "CupertinoSwitch"
                else -> "Switch"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoSwitch"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.switch.adaptive",
                    "Switch",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("value")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.switch.value.empty",
                        "Switch",
                        "value",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "value: " + converted
        }
        node.prop("onChanged")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.switch.onChanged.empty",
                        "Switch",
                        "onChanged",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onChanged: " + converted
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "onChanged: " + converted + " ? onChanged : null"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.switch.activeColor.alpha",
                        "Switch",
                        "activeColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "activeColor: " + converted
        }
        node.prop("inactiveColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.switch.inactiveColor.alpha",
                        "Switch",
                        "inactiveColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "inactiveThumbColor: " + converted
        }
        node.prop("thumbColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.switch.thumbColor.alpha",
                        "Switch",
                        "thumbColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "thumbColor: WidgetStatePropertyAll(" + converted + ")"
        }
        if (node.hasProp("label")) {
            losses +=
                DfLoss(
                    "flutter.switch.label",
                    "Switch",
                    "label",
                    DfLossSeverity.DECLARED,
                    "label needs a ListTile or Row wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("autofocus")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "autofocus: " + converted
        }
        if (node.hasProp("name")) {
            losses +=
                DfLoss(
                    "flutter.switch.name",
                    "Switch",
                    "name",
                    DfLossSeverity.DECLARED,
                    "label needs a ListTile or Row wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "switch")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.switch.a11y.label",
                    "Switch",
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
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.switch.children",
                    "Switch",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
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
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("value", "onChanged", "enabled", "activeColor", "inactiveColor", "thumbColor", "autofocus")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("label", "name")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.switch.summary",
                "Switch",
                "component",
                DfLossSeverity.DECLARED,
                "label needs a ListTile or Row wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.switch.label",
                "Switch",
                "label",
                DfLossSeverity.DECLARED,
                "label needs a ListTile or Row wrapper",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.switch.name",
                "Switch",
                "name",
                DfLossSeverity.DECLARED,
                "label needs a ListTile or Row wrapper",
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
            "stateful: Switch owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, adaptive, cupertino. Declared loss: label needs CheckboxListTile wrapper
 */
public object DfCheckboxEmitter {
    /**
     * Emits Checkbox source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Checkbox mapping itself.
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
                    "flutter.checkbox.variant.unknown",
                    "Checkbox",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "Checkbox"
                "adaptive" -> "Checkbox.adaptive"
                "cupertino" -> "CupertinoCheckbox"
                else -> "Checkbox"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoCheckbox"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.checkbox.adaptive",
                    "Checkbox",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("value")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.checkbox.value.empty",
                        "Checkbox",
                        "value",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "value: " + converted
        }
        node.prop("onChanged")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.checkbox.onChanged.empty",
                        "Checkbox",
                        "onChanged",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onChanged: " + converted
        }
        node.prop("tristate")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "tristate: " + converted
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "onChanged: " + converted + " ? onChanged : null"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.checkbox.activeColor.alpha",
                        "Checkbox",
                        "activeColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "activeColor: " + converted
        }
        node.prop("checkColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.checkbox.checkColor.alpha",
                        "Checkbox",
                        "checkColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "checkColor: " + converted
        }
        if (node.hasProp("label")) {
            losses +=
                DfLoss(
                    "flutter.checkbox.label",
                    "Checkbox",
                    "label",
                    DfLossSeverity.DECLARED,
                    "label needs CheckboxListTile wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("name")) {
            losses +=
                DfLoss(
                    "flutter.checkbox.name",
                    "Checkbox",
                    "name",
                    DfLossSeverity.DECLARED,
                    "label needs CheckboxListTile wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("autofocus")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "autofocus: " + converted
        }
        args += DfA11y.args(node, ctx, "checkbox")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.checkbox.a11y.label",
                    "Checkbox",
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
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.checkbox.children",
                    "Checkbox",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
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
    public fun variantNames(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("value", "onChanged", "tristate", "enabled", "activeColor", "checkColor", "autofocus")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("label", "name")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.checkbox.summary",
                "Checkbox",
                "component",
                DfLossSeverity.DECLARED,
                "label needs CheckboxListTile wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.checkbox.label",
                "Checkbox",
                "label",
                DfLossSeverity.DECLARED,
                "label needs CheckboxListTile wrapper",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.checkbox.name",
                "Checkbox",
                "name",
                DfLossSeverity.DECLARED,
                "label needs CheckboxListTile wrapper",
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
            "stateful: Checkbox owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, adaptive, cupertino, range. Declared loss: step becomes divisions only when range is integral
 */
public object DfSliderEmitter {
    /**
     * Emits Slider source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Slider mapping itself.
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
                    "flutter.slider.variant.unknown",
                    "Slider",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "Slider"
                "adaptive" -> "Slider.adaptive"
                "cupertino" -> "CupertinoSlider"
                "range" -> "RangeSlider"
                else -> "Slider"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoSlider"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.slider.adaptive",
                    "Slider",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("value")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.slider.value.empty",
                        "Slider",
                        "value",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "value: " + converted
        }
        node.prop("onChanged")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.slider.onChanged.empty",
                        "Slider",
                        "onChanged",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onChanged: " + converted
        }
        node.prop("min")?.let { value ->
            val converted = DfValues.number(value, ctx)
            args += "min: " + converted
        }
        node.prop("max")?.let { value ->
            val converted = DfValues.number(value, ctx)
            args += "max: " + converted
        }
        node.prop("step")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1000.0) {
                losses +=
                    DfLoss(
                        "flutter.slider.step.clamp",
                        "Slider",
                        "step",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 1000.0)), ctx)
            args += "divisions: " + converted + ".toInt()"
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "onChanged: " + converted + " ? onChanged : null"
        }
        node.prop("activeColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.slider.activeColor.alpha",
                        "Slider",
                        "activeColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "activeColor: " + converted
        }
        node.prop("inactiveColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.slider.inactiveColor.alpha",
                        "Slider",
                        "inactiveColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "inactiveColor: " + converted
        }
        node.prop("thumbColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.slider.thumbColor.alpha",
                        "Slider",
                        "thumbColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "thumbColor: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.slider.label.blank",
                        "Slider",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "label: " + converted
        }
        if (node.hasProp("showValue")) {
            losses +=
                DfLoss(
                    "flutter.slider.showValue",
                    "Slider",
                    "showValue",
                    DfLossSeverity.DECLARED,
                    "step becomes divisions only when range is integral",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "slider")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.slider.a11y.label",
                    "Slider",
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
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.slider.children",
                    "Slider",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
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
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("showValue")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.slider.summary",
                "Slider",
                "component",
                DfLossSeverity.DECLARED,
                "step becomes divisions only when range is integral",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.slider.showValue",
                "Slider",
                "showValue",
                DfLossSeverity.DECLARED,
                "step becomes divisions only when range is integral",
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
            "stateful: Slider owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: outlined, filled, underlined, search, password. Declared loss: decoration props merge into one
 * InputDecoration
 */
public object DfTextFieldEmitter {
    /**
     * Emits TextField source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the TextField mapping itself.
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
                )?.value ?: "outlined"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.textfield.variant.unknown",
                    "TextField",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "TextField"
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoTextField"
        val borderKind =
            when (variant) {
                "outlined" -> "OutlineInputBorder"
                "filled" -> "filled"
                "underlined" -> "UnderlineInputBorder"
                "search" -> "search"
                "password" -> "obscure"
                else -> "OutlineInputBorder"
            }
        decorationParts += "border: " + borderKind + "()"
        if (variant == "password") args += "obscureText: true"
        if (variant == "search") decorationParts += "prefixIcon: Icon(Icons.search)"
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("value")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.textfield.value.empty",
                        "TextField",
                        "value",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "controller: " + converted
        }
        node.prop("onChanged")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.textfield.onChanged.empty",
                        "TextField",
                        "onChanged",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onChanged: " + converted
        }
        node.prop("placeholder")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.textfield.placeholder.blank",
                        "TextField",
                        "placeholder",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            decorationParts += "hintText: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.textfield.label.blank",
                        "TextField",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            decorationParts += "labelText: " + converted
        }
        node.prop("helperText")?.let { value ->
            val converted = DfValues.text(value, ctx)
            decorationParts += "helperText: " + converted
        }
        node.prop("errorText")?.let { value ->
            val converted = DfValues.text(value, ctx)
            decorationParts += "errorText: " + converted
        }
        node.prop("keyboard")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "text" -> {
                        "TextInputType.text"
                    }

                    "email" -> {
                        "TextInputType.emailAddress"
                    }

                    "number" -> {
                        "TextInputType.number"
                    }

                    "phone" -> {
                        "TextInputType.phone"
                    }

                    "url" -> {
                        "TextInputType.url"
                    }

                    "multiline" -> {
                        "TextInputType.multiline"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.textfield.keyboard.unknown",
                                "TextField",
                                "keyboard",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "TextInputType.text"
                    }
                }
            args += "keyboardType: " + converted
        }
        node.prop("obscure")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "obscureText: " + converted
        }
        node.prop("maxLength")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100000.0) {
                losses +=
                    DfLoss(
                        "flutter.textfield.maxLength.clamp",
                        "TextField",
                        "maxLength",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(1.0, 100000.0)), ctx)
            args += "maxLength: " + converted + ".toInt()"
        }
        node.prop("maxLines")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100.0) {
                losses +=
                    DfLoss(
                        "flutter.textfield.maxLines.clamp",
                        "TextField",
                        "maxLines",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(1.0, 100.0)), ctx)
            args += "maxLines: " + converted + ".toInt()"
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "enabled: " + converted
        }
        node.prop("autofocus")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "autofocus: " + converted
        }
        node.prop("readOnly")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "readOnly: " + converted
        }
        node.prop("autocomplete")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "autofillHints: [" + converted + "]"
        }
        node.prop("prefixIcon")?.let { value ->
            val converted = DfValues.text(value, ctx)
            decorationParts += "prefixIcon: Icon(Icons." + converted + ")"
        }
        node.prop("suffixIcon")?.let { value ->
            val converted = DfValues.text(value, ctx)
            decorationParts += "suffixIcon: Icon(Icons." + converted + ")"
        }
        args += DfA11y.args(node, ctx, "textbox")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.textfield.a11y.label",
                    "TextField",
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
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.textfield.children",
                    "TextField",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.textfield.summary",
                "TextField",
                "component",
                DfLossSeverity.DECLARED,
                "decoration props merge into one InputDecoration",
                "see the loss catalog for per property workarounds",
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
            "stateful: TextField owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: assist, filter, input, choice, suggestion. Declared loss: plain Chip is not pressable; variant decides
 * widget
 */
public object DfChipEmitter {
    /**
     * Emits Chip source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Chip mapping itself.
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
                )?.value ?: "assist"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.chip.variant.unknown",
                    "Chip",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "assist" -> "ActionChip"
                "filter" -> "FilterChip"
                "input" -> "InputChip"
                "choice" -> "ChoiceChip"
                "suggestion" -> "ActionChip"
                else -> "Chip"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.chip.label.blank",
                        "Chip",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "label: Text(" + converted + ")"
        }
        node.prop("selected")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "selected: " + converted
        }
        node.prop("onPress")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.chip.onPress.empty",
                        "Chip",
                        "onPress",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onPressed: " + converted
        }
        node.prop("onDeleted")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.chip.onDeleted.empty",
                        "Chip",
                        "onDeleted",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onDeleted: " + converted
        }
        node.prop("avatar")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "avatar: CircleAvatar(child: Text(" + converted + "))"
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.chip.background.alpha",
                        "Chip",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.chip.foreground.alpha",
                        "Chip",
                        "foreground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "labelStyle: TextStyle(color: " + converted + ")"
        }
        node.prop("enabled")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "onPressed: " + converted + " ? onPressed : null"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.chip.borderColor.alpha",
                        "Chip",
                        "borderColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "side: BorderSide(color: " + converted + ")"
        }
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.chip.padding.clamp",
                        "Chip",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "padding: EdgeInsets.all(" + converted + ")"
        }
        args += DfA11y.args(node, ctx, "button")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.chip.a11y.label",
                    "Chip",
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
            args += "child: " + children.first()
        }
        if (children.size > 1) {
            losses +=
                DfLoss(
                    "flutter.chip.children.many",
                    "Chip",
                    "children",
                    DfLossSeverity.APPROXIMATED,
                    "single child slot received several children",
                    "wrap extras in a Column",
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.chip.summary",
                "Chip",
                "component",
                DfLossSeverity.DECLARED,
                "plain Chip is not pressable; variant decides widget",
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
            "stateful: Chip owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: regular, small, large, extended. Declared loss: position belongs to Scaffold floatingActionButtonLocation
 */
public object DfFabEmitter {
    /**
     * Emits Fab source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Fab mapping itself.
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
                )?.value ?: "regular"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DfLoss(
                    "flutter.fab.variant.unknown",
                    "Fab",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "regular" -> "FloatingActionButton"
                "small" -> "FloatingActionButton.small"
                "large" -> "FloatingActionButton.large"
                "extended" -> "FloatingActionButton.extended"
                else -> "FloatingActionButton"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("icon")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "child: Icon(Icons." + converted + ")"
        }
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.fab.label.blank",
                        "Fab",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "label: Text(" + converted + ")"
        }
        node.prop("onPress")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.fab.onPress.empty",
                        "Fab",
                        "onPress",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onPressed: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.fab.background.alpha",
                        "Fab",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.fab.foreground.alpha",
                        "Fab",
                        "foreground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "foregroundColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.fab.elevation.clamp",
                        "Fab",
                        "elevation",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "elevation: " + converted
        }
        node.prop("tooltip")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "tooltip: " + converted
        }
        node.prop("heroTag")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "heroTag: " + converted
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
                    "circle" -> {
                        "CircleBorder()"
                    }

                    "rounded" -> {
                        "RoundedRectangleBorder(borderRadius: BorderRadius.circular(16))"
                    }

                    "square" -> {
                        "RoundedRectangleBorder()"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.fab.shape.unknown",
                                "Fab",
                                "shape",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "CircleBorder()"
                    }
                }
            args += "shape: " + converted
        }
        if (node.hasProp("position")) {
            losses +=
                DfLoss(
                    "flutter.fab.position",
                    "Fab",
                    "position",
                    DfLossSeverity.DECLARED,
                    "position belongs to Scaffold floatingActionButtonLocation",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "button")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.fab.a11y.label",
                    "Fab",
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
            args += "child: " + children.first()
        }
        if (children.size > 1) {
            losses +=
                DfLoss(
                    "flutter.fab.children.many",
                    "Fab",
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
    public fun variantNames(): List<String> = listOf("regular", "small", "large", "extended")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("icon", "label", "onPress", "background", "foreground", "elevation", "tooltip", "heroTag", "shape")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("position")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.fab.summary",
                "Fab",
                "component",
                DfLossSeverity.DECLARED,
                "position belongs to Scaffold floatingActionButtonLocation",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.fab.position",
                "Fab",
                "position",
                DfLossSeverity.DECLARED,
                "position belongs to Scaffold floatingActionButtonLocation",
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
            "stateful: Fab owns interactive state"
        } else {
            DfState.decision(node)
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
