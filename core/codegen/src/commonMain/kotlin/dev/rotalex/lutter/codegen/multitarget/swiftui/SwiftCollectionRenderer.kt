package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Collections and structural kinds: List with sections and swipe-ready
 * rows, ListItem as a rich row or NavigationLink, Grid as LazyVGrid,
 * Conditional as a Swift if branch, Repeat as ForEach over literal or
 * bound items, and ComponentInstance as a component view initialiser.
 */
public object SwiftCollectionRenderer {
    /** Dispatches collection kinds. */
    public fun render(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        when (node.kind) {
            "List" -> renderList(node, ctx, writer)
            "ListItem" -> renderListItem(node, ctx, writer)
            "Grid" -> renderGrid(node, ctx, writer)
            "Conditional" -> renderConditional(node, ctx, writer)
            "Repeat" -> renderRepeat(node, ctx, writer)
            "ComponentInstance" -> renderComponentInstance(node, ctx, writer)
            else -> SwiftNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** Native List with plain or inset grouped style and empty state. */
    public fun renderList(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        writer.block("List") {
            if (node.children.isEmpty()) {
                renderEmptyState(node, writer)
            }
            SwiftNodeRenderer.renderChildren(node, ctx, writer)
        }
        val style = SwiftValues.string(node, "style").lowercase()
        when (style) {
            "plain" -> writer.line(".listStyle(.plain)")
            "grouped" -> writer.line(".listStyle(.grouped)")
            "inset", "insetgrouped" -> writer.line(".listStyle(.insetGrouped)")
            "sidebar" -> writer.line(".listStyle(.sidebar)")
            else -> writer.line(".listStyle(.insetGrouped)")
        }
        if (SwiftValues.bool(node, "refreshable")) {
            val action = SwiftValues.string(node, "onRefresh", "refresh")
            val method = SwiftNames.identifier(SwiftNames.camel(action, "refresh"))
            ctx.actions += method
            writer.block("refreshable") {
                writer.line(if (ctx.usesModel) "model.$method()" else "$method()")
            }
        }
        if (SwiftValues.bool(node, "searchable")) {
            val field =
                SwiftState.bindingField(
                    "searchText",
                    "String",
                    "\"\"",
                    node,
                    ctx,
                )
            writer.line(
                ".searchable(text: " + ctx.bindingExpr(field) +
                    ", prompt: " +
                    SwiftNames.stringLiteral(
                        SwiftValues.string(node, "searchPlaceholder", "Search"),
                    ) + ")",
            )
        }
        val modifiers = SwiftLayout.modifiers(node, ctx)
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.SCROLL_INDICATORS)
    }

    /**
     * Rich list row with leading, headline, supporting and trailing slots.
     * Routed rows become NavigationLinks; swipe actions generate from
     * delete and archive props.
     */
    public fun renderListItem(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val routeCase = SwiftLayout.routeCaseExpr(node, ctx)
        val action = SwiftLayout.actionClosure(node, ctx)
        val row: () -> Unit = {
            writer.block("HStack(spacing: Theme.spacingMd)") {
                val leading =
                    node.children.filter {
                        it.slot == "leading" || it.kind in setOf("Avatar", "Icon", "Image")
                    }
                val trailing =
                    node.children.filter {
                        it.slot == "trailing" || it.kind in setOf("Badge", "Switch", "Checkbox")
                    }
                val middle = node.children.filter { it !in leading && it !in trailing }
                for (child in leading) SwiftNodeRenderer.render(child, ctx, writer)
                val headline = SwiftValues.firstString(node, "text", "label", "title")
                val supporting = SwiftValues.firstString(node, "supportingText", "subtitle", "description")
                if (headline.isNotEmpty() || supporting.isNotEmpty() || middle.isNotEmpty()) {
                    writer.block("VStack(alignment: .leading, spacing: 2)") {
                        if (headline.isNotEmpty() && middle.none { it.kind == "Text" }) {
                            writer.line("Text(" + SwiftState.textExpr(node, ctx) + ")")
                        }
                        if (supporting.isNotEmpty()) {
                            writer.line("Text(" + SwiftNames.stringLiteral(supporting) + ")")
                            writer.line(".font(.subheadline)")
                            writer.line(".foregroundStyle(theme.onSurfaceVariant)")
                        }
                        for (child in middle) SwiftNodeRenderer.render(child, ctx, writer)
                    }
                }
                writer.line("Spacer()")
                val trailingText = SwiftValues.string(node, "trailingText")
                if (trailingText.isNotEmpty()) {
                    writer.line("Text(" + SwiftNames.stringLiteral(trailingText) + ")")
                    writer.line(".foregroundStyle(theme.onSurfaceVariant)")
                }
                for (child in trailing) SwiftNodeRenderer.render(child, ctx, writer)
            }
            writer.line(".contentShape(Rectangle())")
        }
        when {
            routeCase != null && SwiftLayout.hasRoute(node, ctx) -> {
                writer.block("NavigationLink(value: $routeCase)") { row() }
            }

            action.isNotEmpty() -> {
                writer.block("Button") { writer.line(action) }
                writer.block("label:") { row() }
                writer.line(".buttonStyle(.plain)")
            }

            else -> {
                row()
            }
        }
        if (SwiftValues.bool(node, "selected")) {
            writer.line(".listRowBackground(theme.secondaryContainer)")
        }
        if (SwiftValues.has(node, "onDelete") || SwiftValues.bool(node, "deletable")) {
            val deleteAction = SwiftValues.string(node, "onDelete", "deleteItem")
            val method = SwiftNames.identifier(SwiftNames.camel(deleteAction, "deleteItem"))
            ctx.actions += method
            writer.block("swipeActions(edge: .trailing)") {
                writer.block("Button(role: .destructive)") {
                    writer.line(if (ctx.usesModel) "model.$method()" else "$method()")
                }
                writer.block("label:") {
                    writer.line("Label(\"Delete\", systemImage: \"trash\")")
                }
            }
        }
        val modifiers = SwiftLayout.modifiers(node, ctx)
        writer.modifiers(modifiers)
    }

    /** LazyVGrid inside a scroll view when the grid scrolls. */
    public fun renderGrid(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val columns = SwiftLayout.gridColumns(node)
        val gap = SwiftValues.lengthExpr(node.prop("gap")) ?: "16"
        val alignment =
            SwiftValues.horizontalAlignmentExpr(SwiftValues.string(node, "alignment"))
                ?: ".center"
        val grid: () -> Unit = {
            writer.block("LazyVGrid(columns: $columns, alignment: $alignment, spacing: $gap)") {
                if (node.children.isEmpty()) {
                    renderEmptyState(node, writer)
                }
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
            SwiftLayout.paddingModifier(node)?.let { writer.line(".$it") }
        }
        if (SwiftValues.bool(node, "scrollable", true)) {
            writer.block("ScrollView") { grid() }
        } else {
            grid()
        }
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("padding(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.GRID_LAZY)
    }

    /**
     * Conditional branch as a Swift if statement over a model flag, with an
     * else slot rendered as the else branch.
     */
    public fun renderConditional(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val binding = SwiftValues.binding(node, "condition")
        val conditionExpr =
            if (binding != null) {
                SwiftState.bindingValueExpr(binding, "Bool", "true", node, ctx)
            } else {
                val field = SwiftState.fieldFor(node, ctx)
                ctx.valueExpr(field)
            }
        val thenChildren = node.children.filter { it.slot != "else" }
        val elseChildren = node.children.filter { it.slot == "else" }
        writer.block("if $conditionExpr") {
            if (thenChildren.isEmpty()) {
                writer.line("EmptyView()")
            }
            for (child in thenChildren) SwiftNodeRenderer.render(child, ctx, writer)
        }
        if (elseChildren.isNotEmpty()) {
            writer.block("else") {
                for (child in elseChildren) SwiftNodeRenderer.render(child, ctx, writer)
            }
        }
        ctx.loss(SwiftLosses.CONDITIONAL_ANIMATION)
    }

    /**
     * Repeat as ForEach. Literal items expand through a generated array
     * literal; bound items iterate the model collection with the item
     * variable in scope for child bindings.
     */
    public fun renderRepeat(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val itemVar = SwiftNames.camel(SwiftValues.string(node, "itemVar", "item"), "item")
        val literalItems = (node.prop("items") as? MtValue.ListValue)?.items
        val binding = SwiftValues.binding(node, "items")
        val collectionExpr =
            when {
                literalItems != null -> {
                    val literals =
                        literalItems.joinToString(", ") {
                            SwiftNames.stringLiteral(SwiftValues.plainText(it))
                        }
                    "[$literals]"
                }

                binding != null -> {
                    SwiftState.bindingValueExpr(binding, "[String]", "[]", node, ctx)
                }

                else -> {
                    val field = SwiftState.fieldFor(node, ctx)
                    ctx.valueExpr(field)
                }
            }
        writer.block("ForEach($collectionExpr, id: \\.self)") {
            writer.line("$itemVar in")
            ctx.itemVariables += itemVar
            if (node.children.isEmpty()) {
                writer.line("Text($itemVar)")
            } else {
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
            ctx.itemVariables.removeAt(ctx.itemVariables.lastIndex)
        }
        ctx.loss(SwiftLosses.REPEAT_IDENTITY)
    }

    /**
     * Component instance as a view initialiser with arguments converted
     * from instance props, defaults omitted, and slot children passed as a
     * trailing content closure when the component declares a content slot.
     */
    public fun renderComponentInstance(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val component = ctx.componentFor(node)
        if (component == null) {
            ctx.diagnostic(
                "swiftui.component-unknown",
                "error",
                "ComponentInstance references an unknown component; placeholder rendered.",
                node.id,
            )
            writer.line("Text(\"Unknown component\")")
            writer.line(".foregroundStyle(theme.error)")
            return
        }
        val name = SwiftNames.componentName(component.name)
        val args = mutableListOf<String>()
        for (param in component.params) {
            val supplied = node.prop(param.name)
            when {
                supplied != null -> {
                    args += SwiftNames.camel(param.name, "value") +
                        ": " + argumentExpr(supplied, param.type, node, ctx)
                }

                param.default == null && param.required -> {
                    ctx.diagnostic(
                        "swiftui.component-missing-param",
                        "error",
                        "Component '${component.name}' requires param '${param.name}'.",
                        node.id,
                    )
                    val fallback = SwiftValues.defaultExpr(param.type, null) ?: "\"\""
                    args += SwiftNames.camel(param.name, "value") + ": " + fallback
                }
            }
        }
        for (prop in node.props) {
            if (prop.name in setOf("component", "name", "ref")) continue
            if (component.params.any { it.name == prop.name }) continue
            args += SwiftNames.camel(prop.name, "value") + ": " +
                argumentExpr(prop.value, "String", node, ctx)
        }
        if (node.children.isNotEmpty()) {
            writer.block("$name(" + args.joinToString(", ") + ")") {
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
        } else {
            writer.line("$name(" + args.joinToString(", ") + ")")
        }
        SwiftLayout.writeModifiers(node, ctx, writer)
        ctx.loss(SwiftLosses.COMPONENT_PARAMS)
    }

    /** Argument expression for a component parameter value. */
    public fun argumentExpr(
        value: MtValue,
        typeName: String,
        node: MtNode,
        ctx: SwiftRenderContext,
    ): String =
        when (value) {
            is MtValue.Text -> {
                SwiftNames.stringLiteral(value.value)
            }

            is MtValue.Number -> {
                SwiftValues.doubleLiteral(value.value)
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Color -> {
                SwiftValues.argbExpr(value.argb)
            }

            is MtValue.TokenRef -> {
                SwiftValues.tokenExpr(value.name)
            }

            is MtValue.Binding -> {
                SwiftState.bindingValueExpr(
                    value.path,
                    SwiftValues.swiftType(typeName),
                    SwiftValues.defaultExpr(typeName, null) ?: "\"\"",
                    node,
                    ctx,
                )
            }

            is MtValue.ListValue -> {
                "[" +
                    value.items.joinToString(", ") {
                        argumentExpr(it, typeName, node, ctx)
                    } + "]"
            }

            is MtValue.MapValue -> {
                "[" +
                    value.entries.entries.joinToString(", ") {
                        SwiftNames.stringLiteral(it.key) + ": " + argumentExpr(it.value, typeName, node, ctx)
                    } + "]"
            }

            MtValue.Null -> {
                "nil"
            }
        }

    /** Empty-state view for collections without children. */
    public fun renderEmptyState(
        node: MtNode,
        writer: SwiftWriter,
    ) {
        val message =
            SwiftValues
                .firstString(node, "emptyText", "emptyLabel")
                .ifEmpty { "Nothing here yet" }
        writer.block("VStack(spacing: Theme.spacingSm)") {
            writer.line("Image(systemName: \"tray\")")
            writer.line(".font(.largeTitle)")
            writer.line(".foregroundStyle(theme.onSurfaceVariant)")
            writer.line("Text(" + SwiftNames.stringLiteral(message) + ")")
            writer.line(".foregroundStyle(theme.onSurfaceVariant)")
        }
        writer.line(".frame(maxWidth: .infinity)")
        writer.line(".padding(Theme.spacingLg)")
    }
}
