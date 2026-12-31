package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * State derivation for the SwiftUI backend. Stateful controls and data
 * bindings become properties on an @Observable screen model (or @State in
 * the view when the option disables models), actions become stub methods,
 * and binding paths resolve to model members, component parameters or
 * repeat item variables.
 */
public object SwiftState {
    /** Snapshot of fields and actions collected while rendering a screen. */
    public data class Collected(
        val fields: List<SwiftStateField>,
        val actions: List<String>,
    )

    /** Captures the fields and actions collected in a context. */
    public fun collected(ctx: SwiftRenderContext): Collected =
        Collected(
            fields =
                (ctx.stateFields.values + ctx.bindingFields.values)
                    .distinctBy { it.name },
            actions = ctx.actions.toList(),
        )

    /** Swift type and default for a stateful kind. */
    public fun fieldShape(node: MtNode): Pair<String, String> =
        when (node.kind) {
            "TextField" -> {
                "String" to
                    SwiftNames.stringLiteral(
                        SwiftValues.firstString(node, "value", "text"),
                    )
            }

            "Switch", "Checkbox" -> {
                "Bool" to SwiftValues.bool(node, "checked").toString()
            }

            "Slider" -> {
                val min = SwiftValues.number(node, "min") ?: 0.0
                val max = SwiftValues.number(node, "max") ?: 100.0
                val value = (SwiftValues.number(node, "value") ?: min).coerceIn(min, maxOf(min, max))
                "Double" to SwiftValues.doubleLiteral(value)
            }

            "Tabs" -> {
                "Int" to (SwiftValues.number(node, "selectedIndex")?.toInt() ?: 0).toString()
            }

            "Dialog" -> {
                "Bool" to SwiftValues.bool(node, "open").toString()
            }

            "Conditional" -> {
                val literal = node.prop("condition")
                val visible = node.prop("visible")
                val initial =
                    when {
                        literal is MtValue.Bool -> literal.value
                        visible is MtValue.Bool -> visible.value
                        else -> true
                    }
                "Bool" to initial.toString()
            }

            "Repeat" -> {
                val items = (node.prop("items") as? MtValue.ListValue)?.items
                val literals = items?.map { SwiftNames.stringLiteral(SwiftValues.plainText(it)) }
                "[String]" to ("[" + (literals?.joinToString(", ") ?: "") + "]")
            }

            else -> {
                "String" to SwiftNames.stringLiteral(SwiftValues.string(node, "text"))
            }
        }

    /** Binding prop name that drives state for a kind, when one exists. */
    public fun bindingPropFor(kind: String): String? =
        when (kind) {
            "TextField" -> "value"
            "Switch", "Checkbox" -> "checked"
            "Slider" -> "value"
            "Tabs" -> "selectedIndex"
            "Dialog" -> "open"
            "Conditional" -> "condition"
            "Repeat" -> "items"
            else -> null
        }

    /**
     * State field for a stateful node, created on first use. A binding prop
     * names the field after the binding path so several controls bound to
     * the same path share one property.
     */
    public fun fieldFor(
        node: MtNode,
        ctx: SwiftRenderContext,
    ): SwiftStateField {
        ctx.stateFields[node.id.value]?.let { return it }
        val (type, defaultExpr) = fieldShape(node)
        val bindingProp = bindingPropFor(node.kind)
        val bindingPath =
            bindingProp?.let { SwiftValues.binding(node, it) }
                ?: SwiftValues.binding(node, "value")
                ?: SwiftValues.binding(node, "checked")
        if (bindingPath != null) {
            val field = bindingField(bindingPath, type, defaultExpr, node, ctx)
            ctx.stateFields[node.id.value] = field
            return field
        }
        val label = SwiftValues.firstString(node, "label", "text", "title", "placeholder")
        val preferred = SwiftNames.propertyName(node.id.value, label, node.kind)
        val field =
            SwiftStateField(
                name = ctx.uniqueFieldName(preferred),
                type = type,
                defaultExpr = defaultExpr,
                kind = node.kind,
                nodeId = node.id,
            )
        return ctx.registerField(field)
    }

    /** Field backing a binding path, shared across controls. */
    public fun bindingField(
        path: String,
        type: String,
        defaultExpr: String,
        node: MtNode?,
        ctx: SwiftRenderContext,
    ): SwiftStateField {
        ctx.bindingFields[path]?.let { return it }
        val preferred = SwiftNames.camel(path.replace('.', ' '), "value")
        val field =
            SwiftStateField(
                name = ctx.uniqueFieldName(preferred),
                type = type,
                defaultExpr = defaultExpr,
                kind = node?.kind ?: "Binding",
                nodeId = node?.id,
                bindingPath = path,
            )
        ctx.bindingFields[path] = field
        ctx.loss(SwiftLosses.BINDING_MODEL)
        return field
    }

    /**
     * Value expression for a binding path: component parameter, repeat item
     * or model field, creating the field when needed.
     */
    public fun bindingValueExpr(
        path: String,
        type: String,
        defaultExpr: String,
        node: MtNode?,
        ctx: SwiftRenderContext,
    ): String {
        val first = path.substringBefore('.')
        val firstCamel = SwiftNames.camel(first, "value")
        if (firstCamel in ctx.paramNames) {
            return SwiftNames.memberAccess(path)
        }
        if (first in ctx.itemVariables || firstCamel in ctx.itemVariables) {
            return if (path == first) firstCamel else SwiftNames.memberAccess(path)
        }
        val field = bindingField(path, type, defaultExpr, node, ctx)
        return ctx.valueExpr(field)
    }

    /** Two-way binding expression for a control prop. */
    public fun controlBinding(
        node: MtNode,
        ctx: SwiftRenderContext,
    ): String {
        val bindingProp = bindingPropFor(node.kind)
        val path = bindingProp?.let { SwiftValues.binding(node, it) }
        if (path != null) {
            val firstCamel = SwiftNames.camel(path.substringBefore('.'), "value")
            if (firstCamel in ctx.paramNames) {
                ctx.loss(SwiftLosses.COMPONENT_PARAMS)
                return "\$" + SwiftNames.memberAccess(path)
            }
        }
        val field = fieldFor(node, ctx)
        return ctx.bindingExpr(field)
    }

    /** Text expression for a Text node or label prop. */
    public fun textExpr(
        node: MtNode,
        ctx: SwiftRenderContext,
        prop: String = "text",
    ): String {
        val binding = SwiftValues.binding(node, prop)
        if (binding != null) {
            return bindingValueExpr(binding, "String", "\"\"", node, ctx)
        }
        val text =
            if (prop ==
                "text"
            ) {
                SwiftResources.resolveText(node, ctx.document)
            } else {
                SwiftValues.string(node, prop)
            }
        if (text.contains('{') && text.contains('}')) {
            return SwiftNames.interpolatedLiteral(text) { path ->
                if (SwiftValues.isValidBindingPath(path)) {
                    bindingValueExpr(path, "String", "\"\"", node, ctx)
                } else {
                    null
                }
            }
        }
        return SwiftNames.stringLiteral(text)
    }

    /** Parameters of a component that controls bind to, needing @Binding. */
    public fun boundParams(component: MtComponent): Set<String> {
        val paramNames = component.params.map { SwiftNames.camel(it.name, "value") }.toSet()
        val bound = mutableSetOf<String>()

        fun visit(node: MtNode) {
            for (prop in node.props) {
                val value = prop.value
                if (value is MtValue.Binding) {
                    val first = SwiftNames.camel(value.path.substringBefore('.'), "value")
                    if (first in paramNames &&
                        node.kind in
                        setOf(
                            "TextField",
                            "Switch",
                            "Checkbox",
                            "Slider",
                            "Tabs",
                            "Dialog",
                        )
                    ) {
                        bound += first
                    }
                }
            }
            node.children.forEach(::visit)
        }
        visit(component.root)
        return bound
    }

    /**
     * Observable model file for a screen: state properties, navigation
     * path, navigate helper and one stub method per declared action.
     */
    public fun modelFile(
        screen: MtScreen,
        collected: Collected,
        ctx: SwiftRenderContext,
    ): String {
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        writer.line("import Observation")
        writer.line()
        val modelName = SwiftNames.screenModelName(screen.name)
        writer.block("@Observable final class $modelName") {
            for (field in collected.fields) {
                writer.line("var ${field.name}: ${field.type} = ${field.defaultExpr}")
            }
            writer.line("var path: [Route] = []")
            writer.line()
            writer.block("func navigate(to route: Route)") {
                writer.line("path.append(route)")
            }
            writer.block("func navigateBack()") {
                writer.line("if !path.isEmpty { path.removeLast() }")
            }
            writer.block("func navigateToRoot()") {
                writer.line("path.removeAll()")
            }
            for (action in collected.actions) {
                writer.line()
                writer.block("func $action()") {
                    writer.line("return")
                }
            }
        }
        return writer.toString()
    }

    /** @State declarations for view-local state mode. */
    public fun stateDeclarations(
        collected: Collected,
        writer: SwiftWriter,
    ) {
        for (field in collected.fields) {
            writer.line("@State private var ${field.name}: ${field.type} = ${field.defaultExpr}")
        }
        writer.line("@State private var path: [Route] = []")
    }

    /** Action stub methods for view-local state mode. */
    public fun actionStubs(
        collected: Collected,
        writer: SwiftWriter,
    ) {
        for (action in collected.actions) {
            writer.line()
            writer.block("private func $action()") {
                writer.line("return")
            }
        }
    }
}
