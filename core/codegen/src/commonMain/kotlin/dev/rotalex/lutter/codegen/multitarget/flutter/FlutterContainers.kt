package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Emitters for container kinds: cards, lists, list items, app bars,
 * bottom navigation, tabs, dialogs, scaffolds, scroll views and grids.
 *
 * Scaffold slot handling is the subtle part: children carry slot names
 * (`topBar`, `body`, `fab`, ...) and kind based fallbacks, so a document
 * that simply nests a top bar, a list and a fab inside a scaffold still
 * produces a correct `Scaffold` instead of stacking them in the body.
 */
public object FlutterContainers {
    /**
     * Dispatches a container kind.
     */
    public fun emit(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr =
        when (node.kind) {
            "Card" -> card(emitter, node, depth)
            "List" -> list(emitter, node, depth)
            "ListItem" -> listItem(emitter, node, depth)
            "TopBar" -> topBar(emitter, node, depth)
            "BottomBar" -> bottomBar(emitter, node, depth)
            "Tabs" -> tabs(emitter, node, depth)
            "Dialog" -> dialog(emitter, node, depth)
            "Scaffold" -> scaffold(emitter, node, depth)
            "Scroll" -> scroll(emitter, node, depth)
            "Grid" -> grid(emitter, node, depth)
            else -> DartExpr.const("SizedBox.shrink()")
        }

    private fun card(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val call = DartCall("Card", scope.context.options.lineLength)
        node.numberPropOrNull("elevation")?.let {
            call.named("elevation", DartLiteral.number(it), isConst = true)
        }
        node.prop("background")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("color", it)
            }
        }
        val radius = FlutterRadius.parse(node.prop("cornerRadius"))
        if (radius != null && !radius.isZero) {
            call.named(
                "shape",
                "RoundedRectangleBorder(borderRadius: ${radius.toDart()})",
                isConst = true,
            )
        }
        var child = emitter.singleChild(node, depth + 1)
        val padding = node.insetsProp("padding")
        if (padding != null && !padding.isZero) {
            child =
                DartCall("Padding")
                    .named("padding", padding.toDart(), isConst = true)
                    .named("child", child)
                    .render(depth + 1)
        }
        val action = node.textOrNull("onClick")
        if (action != null) {
            child =
                DartCall("InkWell")
                    .named("onTap", FlutterActions.callback(action, scope, node))
                    .named("child", child)
                    .render(depth + 1)
        }
        call.named("child", child)
        return call.render(depth)
    }

    private fun list(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val repeatChild = node.children.singleOrNull { it.kind == "Repeat" }
        val horizontal = node.textOrNull("scrollDirection")?.lowercase() == "horizontal"
        if (repeatChild != null) {
            return listBuilder(emitter, node, repeatChild, depth, horizontal)
        }
        val children = emitter.emitChildren(node, depth + 1)
        val gapped = FlutterLayout.withGaps(children, node.numberPropOrNull("gap"), horizontal)
        val call = DartCall("ListView", scope.context.options.lineLength)
        if (horizontal) {
            call.named("scrollDirection", "Axis.horizontal", isConst = true)
        }
        node.insetsProp("padding")?.let { padding ->
            if (!padding.isZero) {
                call.named("padding", padding.toDart(), isConst = true)
            }
        }
        if (node.boolPropOrNull("shrinkWrap") == true) {
            call.named("shrinkWrap", "true", isConst = true)
        }
        call.named("children", emitter.childrenList(gapped, depth + 1))
        return call.render(depth)
    }

    /**
     * A list whose only child is a repeat node becomes a
     * `ListView.builder`, which is both idiomatic and lazy for long data.
     */
    private fun listBuilder(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        repeat: MtNode,
        depth: Int,
        horizontal: Boolean,
    ): DartExpr {
        val scope = emitter.scope
        val template =
            repeat.children.firstOrNull()
                ?: return DartExpr.const("SizedBox.shrink()")
        val itemName = DartNames.identifier(repeat.textOrNull("itemName") ?: "item", "item")
        val itemsCode =
            when (val items = repeat.prop("items")) {
                is MtValue.Binding -> {
                    scope.bindingExpression(items.path, repeat).code
                }

                is MtValue.ListValue -> {
                    DartLiteral.list(items.items) { reference ->
                        scope.valueExpression(reference, repeat).code
                    }
                }

                else -> {
                    "const []"
                }
            }
        val body = scope.withItem(itemName) { emitter.emit(template, depth + 2) }
        val bodyCode =
            DartCall.reindent(
                body.withConst(scope.context.options.emitConstConstructors),
                depth + 2,
            )
        val indent = "  ".repeat(depth)
        val inner = "  ".repeat(depth + 1)
        val builder = StringBuilder()
        builder.append("ListView.builder(\n")
        if (horizontal) {
            builder.append(inner).append("scrollDirection: Axis.horizontal,\n")
        }
        builder.append(inner).append("itemCount: $itemsCode.length,\n")
        builder.append(inner).append("itemBuilder: (context, index) {\n")
        builder.append(inner).append("  final $itemName = $itemsCode[index];\n")
        builder.append(inner).append("  return $bodyCode;\n")
        builder.append(inner).append("},\n")
        builder.append(indent).append(')')
        return DartExpr.runtime(builder.toString())
    }

    private fun listItem(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val call = DartCall("ListTile", scope.context.options.lineLength)
        node.textOrNull("icon")?.let { iconName ->
            call.named(
                "leading",
                DartCall("Icon")
                    .positional(FlutterIcons.expression(iconName, scope.context.report, node.id))
                    .render(depth + 1),
            )
        }
        val title = scope.textExpression(node.prop("text") ?: node.prop("label"), node)
        call.named(
            "title",
            DartCall("Text").positional(title).render(depth + 1),
        )
        val subtitle = node.prop("subtitle")
        if (subtitle != null) {
            call.named(
                "subtitle",
                DartCall("Text")
                    .positional(scope.textExpression(subtitle, node))
                    .render(depth + 1),
            )
        }
        node.textOrNull("trailingIcon")?.let { iconName ->
            call.named(
                "trailing",
                DartCall("Icon")
                    .positional(FlutterIcons.expression(iconName, scope.context.report, node.id))
                    .render(depth + 1),
            )
        }
        if (node.boolPropOrNull("selected") == true) {
            call.named("selected", "true", isConst = true)
        }
        val action =
            node.textOrNull("onClick")
                ?: node.textOrNull("route")?.let { "navigate:$it" }
        if (action != null) {
            call.named("onTap", FlutterActions.callback(action, scope, node))
        }
        return call.render(depth)
    }

    private fun topBar(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val call = DartCall("AppBar", scope.context.options.lineLength)
        val title = scope.textExpression(node.prop("title") ?: node.prop("text"), node)
        call.named(
            "title",
            DartCall("Text").positional(title).render(depth + 1),
        )
        node.textOrNull("icon")?.let { iconName ->
            val leading =
                DartCall("IconButton")
                    .named(
                        "icon",
                        DartCall("Icon")
                            .positional(
                                FlutterIcons.expression(iconName, scope.context.report, node.id),
                            ).render(depth + 2),
                    ).named(
                        "onPressed",
                        FlutterActions.callback(
                            node.textOrNull("onClick") ?: "pop",
                            scope,
                            node,
                        ),
                    )
            call.named("leading", leading.render(depth + 1))
        }
        val actionChildren = node.children.filter { it.slot == "actions" || it.kind == "Icon" }
        if (actionChildren.isNotEmpty()) {
            val actions =
                actionChildren.map { child ->
                    if (child.kind == "Icon") {
                        val iconName = child.textOrNull("icon") ?: "moreVert"
                        DartCall("IconButton")
                            .named(
                                "icon",
                                DartCall("Icon")
                                    .positional(
                                        FlutterIcons.expression(
                                            iconName,
                                            scope.context.report,
                                            child.id,
                                        ),
                                    ).render(depth + 2),
                            ).named(
                                "onPressed",
                                FlutterActions.callback(child.textOrNull("onClick"), scope, child),
                            ).render(depth + 1)
                    } else {
                        emitter.emit(child, depth + 1, inListLiteral = true)
                    }
                }
            call.named("actions", emitter.childrenList(actions, depth + 1))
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
        return call.render(depth)
    }

    private fun bottomBar(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val labels =
            node.textListProp("labels").ifEmpty {
                node.children.map { it.textOrNull("label") ?: it.textOrNull("text") ?: "" }
            }
        val icons =
            node.textListProp("icons").ifEmpty {
                node.children.map { it.textOrNull("icon") ?: "circle" }
            }
        val destinations =
            labels.mapIndexed { index, label ->
                val iconName = icons.getOrElse(index) { "circle" }
                DartCall("NavigationDestination")
                    .named(
                        "icon",
                        DartCall("Icon")
                            .positional(
                                FlutterIcons.expression(iconName, scope.context.report, node.id),
                            ).render(depth + 2),
                    ).named("label", DartLiteral.string(label), isConst = true)
                    .render(depth + 1)
            }
        val binding = node.bindingPath("value")
        val local = FlutterLocalStateAnalysis.fieldFor(scope.localFields, node)
        val selectedIndex =
            when {
                binding != null -> scope.bindingExpression(binding, node)
                local != null -> DartExpr.runtime(local.name)
                else -> DartExpr.const((node.numberPropOrNull("value")?.toInt() ?: 0).toString())
            }
        val statements = mutableListOf<String>()
        when {
            binding != null -> {
                scope
                    .bindingAssignment(binding, "index", node)
                    ?.let { statements += it }
            }

            local != null -> {
                statements += "setState(() { ${local.name} = index; });"
            }
        }
        node.textOrNull("onChanged")?.let {
            statements += FlutterActions.statements(it, scope, node)
        }
        val routeActions =
            node.children.mapNotNull { child ->
                child.textOrNull("route")?.let { "navigate:$it" }
                    ?: child.textOrNull("onClick")
            }
        if (routeActions.isNotEmpty() && statements.isEmpty()) {
            val cases =
                routeActions.mapIndexed { index, action ->
                    val body =
                        FlutterActions
                            .statements(action, scope, node)
                            .joinToString(" ")
                    "$index => () { $body }(),"
                }
            statements += "switch (index) { ${cases.joinToString(" ")} _ => null, }"
        }
        val call =
            DartCall("NavigationBar", scope.context.options.lineLength)
                .named("selectedIndex", selectedIndex)
                .named(
                    "onDestinationSelected",
                    if (statements.isEmpty()) {
                        "(index) {}"
                    } else {
                        "(index) { ${statements.joinToString(" ")} }"
                    },
                ).named("destinations", emitter.childrenList(destinations, depth + 1))
        return call.render(depth)
    }

    private fun tabs(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val report = scope.context.report
        val labels =
            node.textListProp("labels").ifEmpty {
                node.children.mapIndexed { index, child ->
                    child.textOrNull("label") ?: "Tab ${index + 1}"
                }
            }
        if (labels.size != node.children.size) {
            report.warning(
                FlutterDiagnosticCode.TAB_MISMATCH,
                "tabs node '${node.id.value}' has ${labels.size} labels for " +
                    "${node.children.size} tab bodies; missing bodies render empty",
                node.id,
            )
        }
        val length = maxOf(labels.size, node.children.size).coerceAtLeast(1)
        val tabWidgets =
            (0 until length).map { index ->
                val label = labels.getOrElse(index) { "Tab ${index + 1}" }
                DartCall("Tab")
                    .named("text", DartLiteral.string(label), isConst = true)
                    .render(depth + 2)
            }
        val bodies =
            (0 until length).map { index ->
                val child = node.children.getOrNull(index)
                if (child == null) {
                    DartExpr.const("SizedBox.shrink()")
                } else {
                    emitter.emit(child, depth + 2, inListLiteral = true)
                }
            }
        val indent = "  ".repeat(depth)
        val inner = "  ".repeat(depth + 1)
        val initialIndex = node.numberPropOrNull("value")?.toInt() ?: 0
        val tabBar =
            DartCall("TabBar")
                .named("tabs", emitter.childrenList(tabWidgets, depth + 2))
                .render(depth + 1)
        val tabView =
            DartCall("TabBarView")
                .named("children", emitter.childrenList(bodies, depth + 2))
                .render(depth + 1)
        val code =
            "DefaultTabController(\n" +
                "$inner" + "length: $length,\n" +
                "$inner" + "initialIndex: ${initialIndex.coerceIn(0, length - 1)},\n" +
                "$inner" + "child: Column(\n" +
                "$inner  children: [\n" +
                "$inner    ${DartCall.reindent(tabBar.code, depth + 2)},\n" +
                "$inner    Expanded(child: ${DartCall.reindent(tabView.code, depth + 2)}),\n" +
                "$inner  ],\n" +
                "$inner" + "),\n" +
                "$indent)"
        return DartExpr.runtime(code)
    }

    private fun dialog(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val call = DartCall("AlertDialog", scope.context.options.lineLength)
        val title = node.textOrNull("title") ?: node.textOrNull("label")
        if (title != null) {
            call.named(
                "title",
                DartCall("Text")
                    .positional(DartLiteral.string(title), isConst = true)
                    .render(depth + 1),
            )
        }
        val message = node.prop("text") ?: node.prop("message")
        if (message != null && node.children.isEmpty()) {
            call.named(
                "content",
                DartCall("Text")
                    .positional(scope.textExpression(message, node))
                    .render(depth + 1),
            )
        } else if (node.children.isNotEmpty()) {
            val contentChildren = node.children.filter { it.slot != "actions" }
            if (contentChildren.isNotEmpty()) {
                call.named(
                    "content",
                    emitter.singleChild(
                        node.copy(children = contentChildren),
                        depth + 1,
                    ),
                )
            }
        }
        val actionChildren = node.children.filter { it.slot == "actions" }
        val actions =
            if (actionChildren.isNotEmpty()) {
                actionChildren.map { emitter.emit(it, depth + 1, inListLiteral = true) }
            } else {
                listOf(
                    DartCall("TextButton")
                        .named("onPressed", "() => Navigator.of(context).pop()")
                        .named(
                            "child",
                            DartCall("Text")
                                .positional(DartLiteral.string("OK"), isConst = true)
                                .render(depth + 1),
                        ).render(depth + 1),
                )
            }
        call.named("actions", emitter.childrenList(actions, depth + 1))
        return call.render(depth)
    }

    private fun scaffold(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        var appBar: MtNode? = null
        var bottomBar: MtNode? = null
        var fab: MtNode? = null
        var drawer: MtNode? = null
        val bodyChildren = mutableListOf<MtNode>()
        for (child in node.children) {
            when {
                child.slot == "topBar" || child.slot == "appBar" || child.kind == "TopBar" -> {
                    appBar = child
                }

                child.slot == "bottomBar" || child.kind == "BottomBar" -> {
                    bottomBar = child
                }

                child.slot == "fab" ||
                    child.slot == "floatingActionButton" ||
                    child.kind == "Fab" -> {
                    fab = child
                }

                child.slot == "drawer" -> {
                    drawer = child
                }

                else -> {
                    bodyChildren += child
                }
            }
        }
        val call = DartCall("Scaffold", scope.context.options.lineLength)
        appBar?.let { call.named("appBar", emitter.emit(it, depth + 1)) }
        if (bodyChildren.isNotEmpty()) {
            val body =
                if (bodyChildren.size == 1) {
                    emitter.emit(bodyChildren.single(), depth + 1)
                } else {
                    val column =
                        MtNode(
                            id = node.id,
                            kind = "Column",
                            children = bodyChildren,
                        )
                    emitter.emit(column, depth + 1)
                }
            call.named("body", body)
        }
        bottomBar?.let { call.named("bottomNavigationBar", emitter.emit(it, depth + 1)) }
        fab?.let { call.named("floatingActionButton", emitter.emit(it, depth + 1)) }
        drawer?.let {
            call.named(
                "drawer",
                DartCall("Drawer")
                    .named("child", emitter.emit(it, depth + 2))
                    .render(depth + 1),
            )
        }
        node.prop("background")?.let { colorValue ->
            scope.context.colorExpression(colorValue, node)?.let {
                call.named("backgroundColor", it)
            }
        }
        return call.render(depth)
    }

    private fun scroll(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val call = DartCall("SingleChildScrollView", scope.context.options.lineLength)
        val horizontal = node.textOrNull("scrollDirection")?.lowercase() == "horizontal"
        if (horizontal) {
            call.named("scrollDirection", "Axis.horizontal", isConst = true)
        }
        if (node.boolPropOrNull("reverse") == true) {
            call.named("reverse", "true", isConst = true)
        }
        node.insetsProp("padding")?.let { padding ->
            if (!padding.isZero) {
                call.named("padding", padding.toDart(), isConst = true)
            }
        }
        call.named("child", emitter.singleChild(node, depth + 1))
        return call.render(depth)
    }

    private fun grid(
        emitter: FlutterWidgetEmitter,
        node: MtNode,
        depth: Int,
    ): DartExpr {
        val scope = emitter.scope
        val columns = (node.numberPropOrNull("columns")?.toInt() ?: 2).coerceAtLeast(1)
        val gap = node.numberPropOrNull("gap") ?: 0.0
        val crossSpacing = node.numberPropOrNull("crossAxisSpacing") ?: gap
        val mainSpacing = node.numberPropOrNull("mainAxisSpacing") ?: gap
        val call =
            DartCall("GridView.count", scope.context.options.lineLength)
                .named("crossAxisCount", columns.toString(), isConst = true)
        if (crossSpacing > 0.0) {
            call.named("crossAxisSpacing", DartLiteral.number(crossSpacing), isConst = true)
        }
        if (mainSpacing > 0.0) {
            call.named("mainAxisSpacing", DartLiteral.number(mainSpacing), isConst = true)
        }
        node.numberPropOrNull("childAspectRatio")?.let { ratio ->
            if (ratio > 0.0) {
                call.named("childAspectRatio", DartLiteral.number(ratio), isConst = true)
            }
        }
        node.insetsProp("padding")?.let { padding ->
            if (!padding.isZero) {
                call.named("padding", padding.toDart(), isConst = true)
            }
        }
        if (node.boolPropOrNull("shrinkWrap") == true) {
            call.named("shrinkWrap", "true", isConst = true)
            call.named("physics", "NeverScrollableScrollPhysics()", isConst = true)
        }
        call.named("children", emitter.childrenList(emitter.emitChildren(node, depth + 1), depth + 1))
        return call.render(depth)
    }
}
