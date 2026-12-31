package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Emitters for interactive control kinds: text fields with controllers,
 * switches, checkboxes, sliders, chips and floating action buttons.
 *
 * Every control follows the same state contract: a bound control reads and
 * writes document state, an unbound control reads and writes its ephemeral
 * local field through `setState`, and a disabled control passes a null
 * change handler so Flutter renders the disabled state itself.
 */
public object FlutterControls {
    /**
     * Dispatches a control kind. Unknown kinds return an empty box; the
     * caller only routes known control kinds here.
     */
    public fun emit(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr =
        when (node.kind) {
            "TextField" -> textField(emitter, node, depth)
            "Switch" -> switchControl(emitter, node, depth)
            "Checkbox" -> checkboxControl(emitter, node, depth)
            "Slider" -> sliderControl(emitter, node, depth)
            "Chip" -> chip(emitter, node, depth)
            "Fab" -> fab(emitter, node, depth)
            else -> DartExpr.const("SizedBox.shrink()")
        }

    /**
     * Change handler for a bound or local boolean control.
     */
    private fun boolChangeHandler(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        boundProp: String,
    ): DartExpr {
        val scope = emitter.scope
        if (node.boolPropOrNull("enabled") == false) return DartExpr.const("null")
        val explicit = node.textOrNull("onChanged")
        val binding = node.bindingPath(boundProp)
        val statements = mutableListOf<String>()
        when {
            binding != null -> {
                scope
                    .bindingAssignment(binding, "value", node)
                    ?.let { statements += it }
            }

            else -> {
                val local = FlutterLocalStateAnalysis.fieldFor(scope.localFields, node)
                if (local != null) {
                    statements += "setState(() { ${local.name} = value; });"
                }
            }
        }
        if (explicit != null) {
            statements += FlutterActions.statements(explicit, scope, node)
        }
        if (statements.isEmpty()) return DartExpr.runtime("(value) {}")
        return DartExpr.runtime("(value) { ${statements.joinToString(" ")} }")
    }

    /**
     * Current boolean value expression for a switch or checkbox.
     */
    private fun boolValue(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
    ): DartExpr {
        val scope = emitter.scope
        val binding = node.bindingPath("checked")
        if (binding != null) return scope.bindingExpression(binding, node)
        val local = FlutterLocalStateAnalysis.fieldFor(scope.localFields, node)
        if (local != null) return DartExpr.runtime(local.name)
        return DartExpr.const(DartLiteral.bool(node.boolPropOrNull("checked") ?: false))
    }

    private fun switchControl(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val label = node.textOrNull("label") ?: node.textOrNull("text")
        val handler = boolChangeHandler(emitter, node, "checked")
        val value = boolValue(emitter, node)
        if (label != null) {
            val call =
                DartCall("SwitchListTile", scope.context.options.lineLength)
                    .named(
                        "title",
                        DartCall("Text")
                            .positional(DartLiteral.string(label), isConst = true)
                            .render(depth + 1),
                    ).named("value", value)
                    .named("onChanged", handler)
            node.prop("color")?.let { colorValue ->
                scope.context.colorExpression(colorValue, node)?.let {
                    call.named("activeColor", it)
                }
            }
            return call.render(depth)
        }
        val call =
            DartCall("Switch", scope.context.options.lineLength)
                .named("value", value)
                .named("onChanged", handler)
        node.prop("color")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("activeColor", it)
            }
        }
        return call.render(depth)
    }

    private fun checkboxControl(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val label = node.textOrNull("label") ?: node.textOrNull("text")
        val handler = boolChangeHandler(emitter, node, "checked")
        val value = boolValue(emitter, node)
        if (label != null) {
            val call =
                DartCall("CheckboxListTile", scope.context.options.lineLength)
                    .named(
                        "title",
                        DartCall("Text")
                            .positional(DartLiteral.string(label), isConst = true)
                            .render(depth + 1),
                    ).named("value", value)
                    .named("onChanged", checkboxHandler(handler))
                    .named("controlAffinity", "ListTileControlAffinity.leading", isConst = true)
            node.prop("color")?.let { colorValue ->
                scope.context.colorExpression(colorValue, node)?.let {
                    call.named("activeColor", it)
                }
            }
            return call.render(depth)
        }
        val call =
            DartCall("Checkbox", scope.context.options.lineLength)
                .named("value", value)
                .named("onChanged", checkboxHandler(handler))
        node.prop("color")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("activeColor", it)
            }
        }
        return call.render(depth)
    }

    /**
     * Checkbox handlers receive a nullable bool in Flutter; the generated
     * handler coalesces null to false before running the shared boolean
     * statements.
     */
    private fun checkboxHandler(handler: DartExpr): DartExpr {
        if (handler.code == "null") return handler
        val body =
            handler.code
                .removePrefix("(value) { ")
                .removeSuffix(" }")
        if (body == handler.code) return handler
        val adjusted =
            body
                .replace("= value;", "= value ?? false;")
                .replace("(value);", "(value ?? false);")
        return DartExpr.runtime("(value) { $adjusted }")
    }

    private fun sliderControl(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val report = scope.context.report
        var min = node.numberPropOrNull("min") ?: 0.0
        var max = node.numberPropOrNull("max") ?: 1.0
        if (min >= max) {
            report.error(
                FlutterDiagnosticCode.SLIDER_RANGE,
                "slider '${node.id.value}' has min $min which is not below max $max; the range was repaired",
                node.id,
            )
            val repaired = repairSliderRange(min, max)
            min = repaired.first
            max = repaired.second
        }
        val binding = node.bindingPath("value")
        val local = FlutterLocalStateAnalysis.fieldFor(scope.localFields, node)
        val value =
            when {
                binding != null -> {
                    scope.bindingExpression(binding, node)
                }

                local != null -> {
                    DartExpr.runtime(local.name)
                }

                else -> {
                    DartExpr.const(
                        DartLiteral.number((node.numberPropOrNull("value") ?: min).coerceIn(min, max)),
                    )
                }
            }
        val enabled = node.boolPropOrNull("enabled") != false
        val handler =
            if (!enabled) {
                DartExpr.const("null")
            } else {
                val statements = mutableListOf<String>()
                when {
                    binding != null -> {
                        scope
                            .bindingAssignment(binding, "value", node)
                            ?.let { statements += it }
                    }

                    local != null -> {
                        statements += "setState(() { ${local.name} = value; });"
                    }
                }
                node.textOrNull("onChanged")?.let {
                    statements += FlutterActions.statements(it, scope, node)
                }
                if (statements.isEmpty()) {
                    DartExpr.runtime("(value) {}")
                } else {
                    DartExpr.runtime("(value) { ${statements.joinToString(" ")} }")
                }
            }
        val slider =
            DartCall("Slider", scope.context.options.lineLength)
                .named("value", value)
                .named("min", DartLiteral.number(min), isConst = true)
                .named("max", DartLiteral.number(max), isConst = true)
        node.numberPropOrNull("divisions")?.let { divisions ->
            if (divisions > 0) {
                slider.named("divisions", divisions.toInt().toString(), isConst = true)
            }
        }
        if (node.boolPropOrNull("showValue") == true) {
            slider.named(
                "label",
                DartExpr.runtime("'\${${value.code}.round()}'"),
            )
        }
        node.prop("color")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                slider.named("activeColor", it)
            }
        }
        slider.named("onChanged", handler)
        val label = node.textOrNull("label")
        if (label == null) return slider.render(depth)
        val indent = "  ".repeat(depth)
        val inner = "  ".repeat(depth + 1)
        val sliderCode = DartCall.reindent(slider.render(depth + 1).code, depth + 1)
        val code =
            "Column(\n" +
                "$inner" + "crossAxisAlignment: CrossAxisAlignment.start,\n" +
                "$inner" + "children: [\n" +
                "$inner  Text(${DartLiteral.string(label)}),\n" +
                "$inner  $sliderCode,\n" +
                "$inner" + "],\n" +
                "$indent)"
        return DartExpr.runtime(code)
    }

    /**
     * Repairs an invalid slider range deterministically: equal bounds grow
     * by one, reversed bounds swap.
     */
    public fun repairSliderRange(
        min: Double,
        max: Double,
    ): Pair<Double, Double> =
        when {
            min < max -> min to max
            min == max -> min to (max + 1.0)
            else -> max to min
        }

    private fun textField(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val controller =
            FlutterLocalStateAnalysis.fieldFor(
                scope.localFields,
                node,
                controller = true,
            )
        val binding = node.bindingPath("value")
        val validated = FlutterFormValidation.isValidatedField(node)
        val call =
            DartCall(
                if (validated) "TextFormField" else "TextField",
                scope.context.options.lineLength,
            )
        if (controller != null) {
            call.named("controller", controller.name)
        }
        val enabled = node.boolPropOrNull("enabled") != false
        if (!enabled) call.named("enabled", "false", isConst = true)
        val obscure =
            node.boolPropOrNull("obscureText") == true ||
                node.textOrNull("keyboardType")?.lowercase() == "password"
        if (obscure) call.named("obscureText", "true", isConst = true)
        keyboardType(node.textOrNull("keyboardType"))?.let {
            call.named("keyboardType", it, isConst = true)
        }
        val maxLines = node.numberPropOrNull("maxLines")?.toInt()
        if (maxLines != null && maxLines != 1 && !obscure) {
            call.named("maxLines", maxLines.toString(), isConst = true)
        }
        val decoration = inputDecoration(emitter, node, depth)
        if (decoration != null) call.named("decoration", decoration)
        if (validated) {
            FlutterFormValidation
                .validatorExpression(node, scope.context.report)
                ?.let { validator -> call.named("validator", validator) }
            call.named("autovalidateMode", "AutovalidateMode.onUserInteraction", isConst = true)
        }
        val changeStatements = mutableListOf<String>()
        if (binding != null) {
            scope.bindingAssignment(binding, "value", node)?.let {
                changeStatements += it
            }
        }
        node.textOrNull("onChanged")?.let {
            changeStatements += FlutterActions.statements(it, scope, node)
        }
        if (changeStatements.isNotEmpty()) {
            call.named(
                "onChanged",
                "(value) { ${changeStatements.joinToString(" ")} }",
            )
        }
        node.textOrNull("onSubmit")?.let { action ->
            val statements = FlutterActions.statements(action, scope, node)
            if (statements.isNotEmpty()) {
                call.named(
                    "onSubmitted",
                    "(value) { ${statements.joinToString(" ")} }",
                )
            }
            call.named("textInputAction", "TextInputAction.done", isConst = true)
        }
        return call.render(depth)
    }

    /**
     * Dart `TextInputType` for a keyboard type name, or null for the
     * default text keyboard.
     */
    public fun keyboardType(name: String?): String? =
        when (name?.trim()?.lowercase()) {
            "email", "emailaddress" -> "TextInputType.emailAddress"
            "number", "numeric" -> "TextInputType.number"
            "phone", "telephone" -> "TextInputType.phone"
            "url" -> "TextInputType.url"
            "multiline" -> "TextInputType.multiline"
            "datetime", "date" -> "TextInputType.datetime"
            "name" -> "TextInputType.name"
            "streetaddress", "address" -> "TextInputType.streetAddress"
            "visiblepassword", "password" -> "TextInputType.visiblePassword"
            else -> null
        }

    private fun inputDecoration(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr? {
        val scope = emitter.scope
        val label = node.textOrNull("label")
        val placeholder = node.textOrNull("placeholder")
        val helper = node.textOrNull("helperText")
        val error = node.textOrNull("errorText")
        val prefixIcon = node.textOrNull("prefixIcon") ?: node.textOrNull("icon")
        val suffixIcon = node.textOrNull("suffixIcon")
        if (label == null &&
            placeholder == null &&
            helper == null &&
            error == null &&
            prefixIcon == null &&
            suffixIcon == null
        ) {
            return null
        }
        val call = DartCall("InputDecoration", scope.context.options.lineLength)
        if (label != null) {
            call.named("labelText", DartLiteral.string(label), isConst = true)
        }
        if (placeholder != null) {
            call.named("hintText", DartLiteral.string(placeholder), isConst = true)
        }
        if (helper != null) {
            call.named("helperText", DartLiteral.string(helper), isConst = true)
        }
        if (error != null) {
            call.named("errorText", DartLiteral.string(error), isConst = true)
        }
        if (prefixIcon != null) {
            call.named(
                "prefixIcon",
                DartCall("Icon")
                    .positional(
                        FlutterIcons.expression(prefixIcon, scope.context.report, node.id),
                    ).render(depth + 1),
            )
        }
        if (suffixIcon != null) {
            call.named(
                "suffixIcon",
                DartCall("Icon")
                    .positional(
                        FlutterIcons.expression(suffixIcon, scope.context.report, node.id),
                    ).render(depth + 1),
            )
        }
        call.named("border", "OutlineInputBorder()", isConst = true)
        return call.render(depth + 1)
    }

    private fun chip(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val label = scope.textExpression(node.prop("text") ?: node.prop("label"), node)
        val selectedValue = node.prop("selected")
        val action = node.textOrNull("onClick")
        val widget =
            when {
                node.hasProp("onDeleted") -> "InputChip"
                selectedValue != null -> "ChoiceChip"
                action != null -> "ActionChip"
                else -> "Chip"
            }
        val call =
            DartCall(widget, scope.context.options.lineLength)
                .named(
                    "label",
                    DartCall("Text").positional(label).render(depth + 1),
                )
        node.textOrNull("icon")?.let { iconName ->
            call.named(
                "avatar",
                DartCall("Icon")
                    .positional(FlutterIcons.expression(iconName, scope.context.report, node.id))
                    .render(depth + 1),
            )
        }
        when (selectedValue) {
            is MtValue.Bool -> {
                call.named(
                    "selected",
                    DartLiteral.bool(selectedValue.value),
                    isConst = true,
                )
            }

            is MtValue.Binding -> {
                call.named(
                    "selected",
                    scope.bindingExpression(selectedValue.path, node),
                )
            }

            else -> {
                Unit
            }
        }
        if (widget == "ChoiceChip" || widget == "InputChip") {
            val statements = mutableListOf<String>()
            if (selectedValue is MtValue.Binding) {
                scope.bindingAssignment(selectedValue.path, "value", node)?.let {
                    statements += it
                }
            }
            if (action != null) {
                statements += FlutterActions.statements(action, scope, node)
            }
            call.named(
                "onSelected",
                if (statements.isEmpty()) {
                    "(value) {}"
                } else {
                    "(value) { ${statements.joinToString(" ")} }"
                },
            )
        }
        if (widget == "ActionChip" && action != null) {
            call.named("onPressed", FlutterActions.callback(action, scope, node))
        }
        node.textOrNull("onDeleted")?.let { deleteAction ->
            call.named("onDeleted", FlutterActions.callback(deleteAction, scope, node))
        }
        node.prop("background")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("backgroundColor", it)
            }
        }
        return call.render(depth)
    }

    private fun fab(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val label = node.textOrNull("label") ?: node.textOrNull("text")
        val iconName = node.textOrNull("icon") ?: "add"
        val action =
            node.textOrNull("onClick")
                ?: node.textOrNull("route")?.let { "navigate:$it" }
        val onPressed = FlutterActions.callback(action, scope, node)
        val icon =
            DartCall("Icon")
                .positional(FlutterIcons.expression(iconName, scope.context.report, node.id))
                .render(depth + 1)
        val call =
            if (label != null) {
                DartCall("FloatingActionButton.extended", scope.context.options.lineLength)
                    .named("onPressed", onPressed)
                    .named("icon", icon)
                    .named(
                        "label",
                        DartCall("Text")
                            .positional(DartLiteral.string(label), isConst = true)
                            .render(depth + 1),
                    )
            } else {
                DartCall("FloatingActionButton", scope.context.options.lineLength)
                    .named("onPressed", onPressed)
                    .named("child", icon)
            }
        node.prop("background")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("backgroundColor", it)
            }
        }
        node.prop("color")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("foregroundColor", it)
            }
        }
        node.textOrNull("tooltip")?.let { tooltip ->
            call.named("tooltip", DartLiteral.string(tooltip), isConst = true)
        }
        return call.render(depth)
    }
}
