package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Recursive widget emitter for one scope.
 *
 * [emit] dispatches on node kind, then applies the common wrapper chain
 * (padding, size, visibility, semantics and so on) exactly once. Control
 * kinds live in [FlutterControls] and container kinds in
 * [FlutterContainers]; both call back into this emitter for children so
 * nesting, state scope and const tracking stay consistent.
 */
public class FlutterWidgetEmitter(
    public val scope: FlutterScope,
) {
    private val context: FlutterEmitContext get() = scope.context
    private val report: FlutterReport get() = context.report

    /**
     * Emits [node] as a Dart widget expression at indentation [depth].
     * [inListLiteral] tells repeat nodes they may emit a collection-for
     * element instead of wrapping themselves in a column.
     */
    public fun emit(
        node: MtNode,
        depth: Int = 0,
        inListLiteral: Boolean = false,
    ): DartExpr {
        val raw =
            when (node.kind) {
                "Column" -> {
                    emitFlex(node, depth, horizontal = false)
                }

                "Row" -> {
                    emitFlex(node, depth, horizontal = true)
                }

                "Box" -> {
                    emitBox(node, depth)
                }

                "Text" -> {
                    emitText(node, depth)
                }

                "Button" -> {
                    emitButton(node, depth)
                }

                "Image" -> {
                    emitImage(node, depth)
                }

                "Icon" -> {
                    emitIcon(node, depth)
                }

                "Spacer" -> {
                    emitSpacer(node)
                }

                "Divider" -> {
                    emitDivider(node, depth)
                }

                "Progress" -> {
                    emitProgress(node, depth)
                }

                "Avatar" -> {
                    emitAvatar(node, depth)
                }

                "Badge" -> {
                    emitBadge(node, depth)
                }

                "Conditional" -> {
                    emitConditional(node, depth)
                }

                "Repeat" -> {
                    emitRepeat(node, depth, inListLiteral)
                }

                "ComponentInstance" -> {
                    emitComponentInstance(node, depth)
                }

                "Switch", "Checkbox", "Slider", "TextField", "Chip", "Fab" -> {
                    FlutterControls.emit(this, node, depth)
                }

                "Card", "List", "ListItem", "TopBar", "BottomBar", "Tabs",
                "Dialog", "Scaffold", "Scroll", "Grid",
                -> {
                    FlutterContainers.emit(this, node, depth)
                }

                else -> {
                    emitUnknown(node)
                }
            }
        return FlutterLayout.wrapCommon(
            node,
            raw,
            scope,
            depth,
            FlutterNodeCatalog.selfHandledProps(node.kind),
        )
    }

    /**
     * Emits every child of [node] for a children list literal.
     */
    public fun emitChildren(
        node: MtNode,
        depth: Int,
    ): List<DartExpr> = node.children.map { emit(it, depth, inListLiteral = true) }

    /**
     * Renders a Dart list literal of widget expressions at [depth], with
     * `const` when every element is constant and const emission is on.
     */
    public fun childrenList(
        children: List<DartExpr>,
        depth: Int,
    ): DartExpr {
        if (children.isEmpty()) return DartExpr.const("const []")
        val indent = "  ".repeat(depth)
        val innerIndent = "  ".repeat(depth + 1)
        val builder = StringBuilder()
        val allConst = children.all { it.isConst }
        if (allConst && context.options.emitConstConstructors) builder.append("const ")
        builder.append("[\n")
        for (child in children) {
            val code =
                if (allConst && context.options.emitConstConstructors) {
                    child.code.removePrefix("const ")
                } else {
                    child.withConst(context.options.emitConstConstructors)
                }
            builder
                .append(innerIndent)
                .append(DartCall.reindent(code, depth + 1))
                .append(",\n")
        }
        builder.append(indent).append(']')
        return DartExpr(builder.toString(), isConst = allConst)
    }

    /**
     * The single child expression of [node]: its first child, a column of
     * several children, or an empty box.
     */
    public fun singleChild(
        node: MtNode,
        depth: Int,
    ): DartExpr =
        when {
            node.children.isEmpty() -> DartExpr.const("SizedBox.shrink()")
            node.children.size == 1 -> emit(node.children.single(), depth)
            else -> emitFlexChildren(node.children, depth, horizontal = false, node = node)
        }

    private fun emitFlex(
        node: MtNode,
        depth: Int,
        horizontal: Boolean,
    ): DartExpr = emitFlexChildren(node.children, depth, horizontal, node)

    private fun emitFlexChildren(
        children: List<MtNode>,
        depth: Int,
        horizontal: Boolean,
        node: MtNode,
    ): DartExpr {
        val emitted = children.map { emit(it, depth + 1, inListLiteral = true) }
        val gapped = FlutterLayout.withGaps(emitted, node.numberPropOrNull("gap"), horizontal)
        val call = DartCall(if (horizontal) "Row" else "Column", context.options.lineLength)
        FlutterLayout.mainAxisAlignment(node.textOrNull("arrangement"))?.let {
            if (it != "MainAxisAlignment.start") {
                call.named("mainAxisAlignment", it, isConst = true)
            }
        }
        val cross = FlutterLayout.crossAxisAlignment(node.textOrNull("alignment"))
        if (cross != null && cross != "CrossAxisAlignment.center") {
            call.named("crossAxisAlignment", cross, isConst = true)
            if (cross == "CrossAxisAlignment.baseline") {
                call.named("textBaseline", "TextBaseline.alphabetic", isConst = true)
            }
        }
        if (node.textOrNull("mainAxisSize")?.lowercase() == "min") {
            call.named("mainAxisSize", "MainAxisSize.min", isConst = true)
        }
        call.named("children", childrenList(gapped, depth + 1))
        return call.render(depth)
    }

    private fun emitBox(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        if (node.children.size == 1 && node.textOrNull("alignment") != null) {
            val alignment = FlutterLayout.alignment(node.textOrNull("alignment"))
            if (alignment != null) {
                return DartCall("Align", context.options.lineLength)
                    .named("alignment", alignment, isConst = true)
                    .named("child", emit(node.children.single(), depth + 1))
                    .render(depth)
            }
        }
        val call = DartCall("Stack", context.options.lineLength)
        FlutterLayout.alignment(node.textOrNull("alignment"))?.let {
            call.named("alignment", it, isConst = true)
        }
        if (node.textOrNull("fit")?.lowercase() == "expand") {
            call.named("fit", "StackFit.expand", isConst = true)
        }
        call.named("children", childrenList(emitChildren(node, depth + 1), depth + 1))
        return call.render(depth)
    }

    private fun emitText(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val textValue = node.prop("text") ?: node.prop("label")
        val text = scope.textExpression(textValue, node)
        val selectable = node.boolPropOrNull("selectable") == true
        val call =
            DartCall(
                if (selectable) "SelectableText" else "Text",
                context.options.lineLength,
            )
        call.positional(text)
        FlutterTypography.textStyle(node, { context.colorExpression(it, node) }, report)?.let {
            call.named("style", it)
        }
        FlutterTypography.textAlign(node.textOrNull("alignment") ?: "")?.let {
            call.named("textAlign", it, isConst = true)
        }
        node.numberPropOrNull("maxLines")?.let { maxLines ->
            if (maxLines > 0) {
                call.named("maxLines", maxLines.toInt().toString(), isConst = true)
            }
        }
        FlutterTypography.textOverflow(node.textOrNull("overflow") ?: "")?.let {
            call.named("overflow", it, isConst = true)
        }
        return call.render(depth)
    }

    private fun emitButton(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val variant = node.textOrNull("variant")?.lowercase() ?: "elevated"
        val widget =
            when (variant) {
                "filled" -> "FilledButton"
                "outlined", "outline" -> "OutlinedButton"
                "text", "flat" -> "TextButton"
                "tonal", "filledtonal" -> "FilledButton.tonal"
                else -> "ElevatedButton"
            }
        val enabled = node.boolPropOrNull("enabled") != false
        val action =
            node.textOrNull("onClick")
                ?: node.textOrNull("route")?.let { "navigate:$it" }
        val onPressed = FlutterActions.callback(action, scope, node, enabled)
        val label = scope.textExpression(node.prop("text") ?: node.prop("label"), node)
        val iconName = node.textOrNull("icon")
        val style = buttonStyle(node)
        val call =
            if (iconName != null) {
                DartCall("$widget.icon", context.options.lineLength)
                    .named("onPressed", onPressed)
                    .named(
                        "icon",
                        DartCall("Icon")
                            .positional(FlutterIcons.expression(iconName, report, node.id))
                            .render(depth + 1),
                    ).named(
                        "label",
                        DartCall("Text").positional(label).render(depth + 1),
                    )
            } else {
                DartCall(widget, context.options.lineLength)
                    .named("onPressed", onPressed)
                    .named(
                        "child",
                        DartCall("Text").positional(label).render(depth + 1),
                    )
            }
        if (style != null) call.named("style", style)
        return call.render(depth)
    }

    private fun buttonStyle(node: MtNode): DartExpr? {
        val background = node.prop("background")
        val foreground = node.prop("color")
        val radius = FlutterRadius.parse(node.prop("cornerRadius"))
        val elevation = node.numberPropOrNull("elevation")
        if (background == null && foreground == null && radius == null && elevation == null) {
            return null
        }
        val call = DartCall("ButtonStyle")
        background?.let { value ->
            context.colorExpression(value, node)?.let { color ->
                call.named(
                    "backgroundColor",
                    DartExpr(
                        "WidgetStatePropertyAll(${color.code})",
                        isConst = color.isConst,
                    ),
                )
            }
        }
        foreground?.let { value ->
            context.colorExpression(value, node)?.let { color ->
                call.named(
                    "foregroundColor",
                    DartExpr(
                        "WidgetStatePropertyAll(${color.code})",
                        isConst = color.isConst,
                    ),
                )
            }
        }
        if (radius != null && !radius.isZero) {
            call.named(
                "shape",
                "WidgetStatePropertyAll(RoundedRectangleBorder(" +
                    "borderRadius: ${radius.toDart()}))",
                isConst = true,
            )
        }
        if (elevation != null) {
            call.named(
                "elevation",
                "WidgetStatePropertyAll(${DartLiteral.number(elevation)})",
                isConst = true,
            )
        }
        return call.render()
    }

    private fun emitImage(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val srcValue = node.prop("src")
        val fit = FlutterLayout.boxFit(node.textOrNull("fit"))
        val width = node.numberPropOrNull("width")
        val height = node.numberPropOrNull("height")
        val description = node.textOrNull("contentDescription")
        val tint = node.prop("color")?.let { context.colorExpression(it, node) }
        val call =
            when (srcValue) {
                is MtValue.Binding -> {
                    DartCall("Image.network", context.options.lineLength)
                        .positional(scope.bindingExpression(srcValue.path, node))
                }

                is MtValue.Text -> {
                    val src = srcValue.value
                    val resource = context.resolveResource(src)
                    when {
                        resource != null && resource.kind == "image" -> {
                            DartCall("Image.asset", context.options.lineLength)
                                .positional(
                                    "AppAssets.${DartNames.identifier(resource.name)}",
                                    isConst = true,
                                )
                        }

                        src.startsWith("http://") || src.startsWith("https://") -> {
                            DartCall("Image.network", context.options.lineLength)
                                .positional(DartLiteral.string(src), isConst = true)
                        }

                        else -> {
                            DartCall("Image.asset", context.options.lineLength)
                                .positional(DartLiteral.string(src), isConst = true)
                        }
                    }
                }

                else -> {
                    report.warning(
                        FlutterDiagnosticCode.MISSING_RESOURCE,
                        "image node '${node.id.value}' has no src and was replaced with a placeholder icon",
                        node.id,
                    )
                    return DartCall("Icon")
                        .positional(FlutterIcons.expression("image", report, node.id))
                        .render(depth)
                }
            }
        if (width != null) call.named("width", DartLiteral.number(width), isConst = true)
        if (height != null) call.named("height", DartLiteral.number(height), isConst = true)
        if (fit != null) call.named("fit", fit, isConst = true)
        if (tint != null) call.named("color", tint)
        if (description != null) {
            call.named("semanticLabel", DartLiteral.string(description), isConst = true)
        }
        val isNetwork =
            srcValue is MtValue.Binding ||
                (srcValue as? MtValue.Text)?.value?.startsWith("http") == true
        if (isNetwork) {
            call.named(
                "errorBuilder",
                "(context, error, stackTrace) => const Icon(Icons.brokenImage)",
            )
            call.named(
                "loadingBuilder",
                "(context, child, progress) => progress == null ? child : " +
                    "const Center(child: CircularProgressIndicator())",
            )
        }
        return call.render(depth)
    }

    private fun emitIcon(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val name = node.textOrNull("icon") ?: node.textOrNull("text") ?: "helpOutline"
        val call =
            DartCall("Icon", context.options.lineLength)
                .positional(FlutterIcons.expression(name, report, node.id))
        node.numberPropOrNull("size")?.let { size ->
            call.named("size", DartLiteral.number(size), isConst = true)
        }
        node.prop("color")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let { call.named("color", it) }
        }
        node.textOrNull("contentDescription")?.let { description ->
            call.named("semanticLabel", DartLiteral.string(description), isConst = true)
        }
        return call.render(depth)
    }

    private fun emitSpacer(node: MtNode): DartExpr {
        val width = node.numberPropOrNull("width")
        val height = node.numberPropOrNull("height")
        val flex = node.numberPropOrNull("flex")?.toInt() ?: 1
        return when {
            width != null || height != null -> {
                val call = DartCall("SizedBox")
                if (width != null) call.named("width", DartLiteral.number(width), isConst = true)
                if (height != null) call.named("height", DartLiteral.number(height), isConst = true)
                call.render()
            }

            flex == 1 -> {
                DartExpr.const("Spacer()")
            }

            else -> {
                DartExpr.const("Spacer(flex: $flex)")
            }
        }
    }

    private fun emitDivider(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val call = DartCall("Divider", context.options.lineLength)
        node.numberPropOrNull("thickness")?.let {
            call.named("thickness", DartLiteral.number(it), isConst = true)
        }
        node.numberPropOrNull("indent")?.let {
            call.named("indent", DartLiteral.number(it), isConst = true)
        }
        node.numberPropOrNull("endIndent")?.let {
            call.named("endIndent", DartLiteral.number(it), isConst = true)
        }
        node.prop("color")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let { call.named("color", it) }
        }
        return call.render(depth)
    }

    private fun emitProgress(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val variant = node.textOrNull("variant")?.lowercase()
        val widget =
            if (variant == "circular") {
                "CircularProgressIndicator"
            } else {
                "LinearProgressIndicator"
            }
        val call = DartCall(widget, context.options.lineLength)
        when (val value = node.prop("value")) {
            is MtValue.Number -> {
                call.named(
                    "value",
                    DartLiteral.number(value.value.coerceIn(0.0, 1.0)),
                    isConst = true,
                )
            }

            is MtValue.Binding -> {
                call.named(
                    "value",
                    scope.bindingExpression(value.path, node),
                )
            }

            else -> {
                Unit
            }
        }
        node.prop("color")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let { call.named("color", it) }
        }
        node.prop("background")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let {
                call.named("backgroundColor", it)
            }
        }
        node.textOrNull("label")?.let { label ->
            call.named("semanticsLabel", DartLiteral.string(label), isConst = true)
        }
        return call.render(depth)
    }

    private fun emitAvatar(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val call = DartCall("CircleAvatar", context.options.lineLength)
        node.numberPropOrNull("size")?.let { size ->
            call.named("radius", DartLiteral.number(size / 2), isConst = true)
        }
        node.prop("background")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let {
                call.named("backgroundColor", it)
            }
        }
        val src = node.textOrNull("src")
        if (src != null) {
            val image =
                if (src.startsWith("http")) {
                    "NetworkImage(${DartLiteral.string(src)})"
                } else {
                    "AssetImage(${DartLiteral.string(src)})"
                }
            call.named("backgroundImage", image, isConst = true)
        } else {
            val label = node.textOrNull("text") ?: node.textOrNull("label") ?: ""
            val initials = initialsOf(label)
            if (initials.isNotEmpty()) {
                val textCall =
                    DartCall("Text")
                        .positional(DartLiteral.string(initials), isConst = true)
                node.prop("color")?.let { colorValue ->
                    context.colorExpression(colorValue, node)?.let { color ->
                        textCall.named(
                            "style",
                            DartExpr("TextStyle(color: ${color.code})", color.isConst),
                        )
                    }
                }
                call.named("child", textCall.render(depth + 1))
            }
        }
        return call.render(depth)
    }

    /**
     * Up to two initials from a display name for avatar fallbacks.
     */
    public fun initialsOf(name: String): String =
        DartNames
            .words(name)
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }

    private fun emitBadge(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val call = DartCall("Badge", context.options.lineLength)
        val label = node.prop("text") ?: node.prop("label") ?: node.prop("count")
        if (label != null) {
            val labelText = scope.textExpression(label, node)
            call.named(
                "label",
                DartCall("Text").positional(labelText).render(depth + 1),
            )
        }
        node.prop("background")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let {
                call.named("backgroundColor", it)
            }
        }
        node.prop("color")?.let { colorValue ->
            context.colorExpression(colorValue, node)?.let {
                call.named("textColor", it)
            }
        }
        if (node.children.isNotEmpty()) {
            call.named("child", emit(node.children.first(), depth + 1))
        }
        return call.render(depth)
    }

    private fun emitConditional(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val condition =
            when (val value = node.prop("condition")) {
                is MtValue.Binding -> {
                    scope.bindingExpression(value.path, node).code
                }

                is MtValue.Bool -> {
                    DartLiteral.bool(value.value)
                }

                is MtValue.Text -> {
                    value.value
                }

                else -> {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "conditional node '${node.id.value}' has no usable condition and always renders its " +
                            "first child",
                        node.id,
                    )
                    "true"
                }
            }
        val thenNode =
            node.children.firstOrNull { it.slot == "then" }
                ?: node.children.getOrNull(0)
        val elseNode =
            node.children.firstOrNull { it.slot == "else" }
                ?: node.children.getOrNull(1)
        val thenExpr = thenNode?.let { emit(it, depth) } ?: DartExpr.const("SizedBox.shrink()")
        val elseExpr = elseNode?.let { emit(it, depth) } ?: DartExpr.const("SizedBox.shrink()")
        val thenCode =
            DartCall.reindent(
                thenExpr.withConst(context.options.emitConstConstructors),
                depth + 1,
            )
        val elseCode =
            DartCall.reindent(
                elseExpr.withConst(context.options.emitConstConstructors),
                depth + 1,
            )
        val indent = "  ".repeat(depth)
        val code = "$condition\n$indent  ? $thenCode\n$indent  : $elseCode"
        return DartExpr.runtime(code)
    }

    private fun emitRepeat(
        node: MtNode,
        depth: Int,
        inListLiteral: Boolean,
    ): DartExpr {
        val template = node.children.firstOrNull()
        if (template == null) {
            report.warning(
                FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                "repeat node '${node.id.value}' has no template child",
                node.id,
            )
            return DartExpr.const("SizedBox.shrink()")
        }
        val itemName = DartNames.identifier(node.textOrNull("itemName") ?: "item", "item")
        val itemsCode =
            when (val items = node.prop("items")) {
                is MtValue.Binding -> {
                    scope.bindingExpression(items.path, node).code
                }

                is MtValue.ListValue -> {
                    DartLiteral.list(items.items) { reference ->
                        scope.valueExpression(reference, node).code
                    }
                }

                is MtValue.Number -> {
                    "List.generate(${items.value.toInt()}, (index) => index)"
                }

                else -> {
                    val count = node.numberPropOrNull("count")?.toInt()
                    if (count != null) {
                        "List.generate($count, (index) => index)"
                    } else {
                        report.warning(
                            FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                            "repeat node '${node.id.value}' has no items binding and renders nothing",
                            node.id,
                        )
                        "const []"
                    }
                }
            }
        val body = scope.withItem(itemName) { emit(template, depth) }
        val bodyCode =
            DartCall.reindent(
                body.withConst(context.options.emitConstConstructors),
                depth + 1,
            )
        val collectionFor = "for (final $itemName in $itemsCode) $bodyCode"
        if (inListLiteral) return DartExpr.runtime(collectionFor)
        val horizontal = node.textOrNull("direction")?.lowercase() == "row"
        val widget = if (horizontal) "Row" else "Column"
        val indent = "  ".repeat(depth)
        val code = "$widget(\n$indent  children: [\n$indent    $collectionFor,\n$indent  ],\n$indent)"
        return DartExpr.runtime(code)
    }

    private fun emitComponentInstance(
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val reference =
            node.textOrNull("component")
                ?: node.textOrNull("componentId")
                ?: node.textOrNull("text")
        val component = reference?.let { context.resolveComponent(it) }
        if (component == null) {
            report.error(
                FlutterDiagnosticCode.MISSING_COMPONENT,
                "component instance '${node.id.value}' references unknown component '$reference'",
                node.id,
            )
            report.lossAt(
                "component instance '${reference ?: node.id.value}' was replaced with a placeholder",
                node.id,
            )
            return DartExpr.const("SizedBox.shrink()")
        }
        val arguments = LinkedHashMap<String, MtValue>()
        (node.prop("props") as? MtValue.MapValue)?.entries?.let { arguments.putAll(it) }
        for (prop in node.props) {
            if (prop.name in setOf("component", "componentId", "props")) continue
            if (prop.name in flutterCommonProps) continue
            arguments[prop.name] = prop.value
        }
        val call = DartCall(context.componentClass(component), context.options.lineLength)
        val paramNames = component.params.map { it.name }.toSet()
        for (param in component.params) {
            val value = arguments[param.name]
            when {
                value != null -> {
                    call.named(
                        DartNames.identifier(param.name),
                        scope.valueExpression(value, node),
                    )
                }

                param.required && param.default == null -> {
                    report.error(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "component '${component.name}' requires param '${param.name}' " +
                            "which instance '${node.id.value}' does not provide",
                        node.id,
                    )
                    call.named(
                        DartNames.identifier(param.name),
                        FlutterComponents.placeholderForType(param.type),
                        isConst = true,
                    )
                }

                else -> {
                    Unit
                }
            }
        }
        for (argumentName in arguments.keys) {
            if (argumentName !in paramNames) {
                report.warning(
                    FlutterDiagnosticCode.UNKNOWN_PROP,
                    "component '${component.name}' has no param '$argumentName'; the argument was dropped",
                    node.id,
                )
            }
        }
        if (node.children.isNotEmpty()) {
            if ("child" in paramNames) {
                call.named("child", singleChild(node, depth + 1))
            } else {
                report.lossAt(
                    "children of component instance '${node.id.value}' were dropped because " +
                        "'${component.name}' declares no child param",
                    node.id,
                )
            }
        }
        return call.render(depth)
    }

    private fun emitUnknown(node: MtNode): DartExpr {
        report.error(
            FlutterDiagnosticCode.UNKNOWN_NODE_KIND,
            "node kind '${node.kind}' has no Flutter mapping and was replaced with an empty box",
            node.id,
        )
        report.lossAt(
            "node kind '${node.kind}' is not supported by the Flutter backend",
            node.id,
        )
        return DartExpr.const("SizedBox.shrink()")
    }
}
