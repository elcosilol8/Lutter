package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** State, binding and observable model generation. */
public object SwState {
    /** Kinds that own local state when unbound. */
    public val statefulKinds: Set<String> =
        setOf(
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Tabs",
            "Dialog",
            "Chip",
        )

    /** State declaration for a stateful control node. */
    public fun declFor(node: MtNode): SwStateDecl? {
        val binding =
            listOf("value", "checked", "selected", "text", "open")
                .firstNotNullOfOrNull { SwProps.bindingPath(node, it) }
        if (binding != null) return null
        return when (node.kind) {
            "TextField" -> {
                SwStateDecl(
                    "State",
                    SwNames.stateName(node, "text"),
                    "String",
                    SwNames.stringLiteral(SwProps.text(node, "value")),
                )
            }

            "Switch", "Checkbox" -> {
                SwStateDecl(
                    "State",
                    SwNames.stateName(node, "isOn"),
                    "Bool",
                    SwProps.bool(node, "checked").toString(),
                )
            }

            "Slider" -> {
                SwStateDecl(
                    "State",
                    SwNames.stateName(node, "value"),
                    "Double",
                    SwValues.number(SwProps.num(node, "value", SwProps.num(node, "min"))),
                )
            }

            "Tabs" -> {
                SwStateDecl(
                    "State",
                    SwNames.stateName(node, "selection"),
                    "Int",
                    SwProps.int(node, "selectedIndex").toString(),
                )
            }

            "Dialog" -> {
                SwStateDecl(
                    "State",
                    SwNames.stateName(node, "isPresented"),
                    "Bool",
                    SwProps.bool(node, "open").toString(),
                )
            }

            "Chip" -> {
                SwStateDecl(
                    "State",
                    SwNames.stateName(node, "isSelected"),
                    "Bool",
                    SwProps.bool(node, "selected").toString(),
                )
            }

            else -> {
                null
            }
        }
    }

    /** Binding expression for a control prop, registering state as needed. */
    public fun bindingFor(
        node: MtNode,
        prop: String,
        ctx: SwContext,
    ): String {
        val bound = SwProps.bindingPath(node, prop)
        if (bound != null) return SwExpr.bindingReference(bound)
        val decl = declFor(node)
        if (decl != null) {
            ctx.registerState(decl)
            return decl.binding()
        }
        return ".constant(" + SwValues.expr(node.prop(prop) ?: MtValue.Null) + ")"
    }

    /** All state declarations a tree needs, in first-use order. */
    public fun declsForTree(root: MtNode): List<SwStateDecl> {
        val out = linkedMapOf<String, SwStateDecl>()
        swWalk(root) { node, _ ->
            declFor(node)?.let { decl -> out.getOrPut(decl.name) { decl } }
        }
        return out.values.toList()
    }

    /** Focus state declaration when a tree contains text fields. */
    public fun focusDecl(root: MtNode): SwStateDecl? {
        var hasField = false
        swWalk(root) { node, _ -> if (node.kind == "TextField") hasField = true }
        return if (hasField) {
            SwStateDecl("FocusState", "focusedField", "String?", null)
        } else {
            null
        }
    }

    /** Observable model class generated from document bindings. */
    public fun observableModel(
        document: MtDocument,
        options: SwOptions,
    ): String {
        val paths = sortedSetOf<String>()
        for (screen in document.screens) {
            swWalk(screen.root) { node, _ ->
                for (prop in node.props) {
                    val binding = prop.value as? MtValue.Binding
                    if (binding != null) paths += binding.path.substringBefore('.')
                }
            }
        }
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        if (options.useObservableState) {
            lines += "@Observable"
            lines += "final class LutterAppState {"
        } else {
            lines += "final class LutterAppState: ObservableObject {"
        }
        if (paths.isEmpty()) {
            lines += "    var isReady: Bool = true"
        }
        for (path in paths) {
            val name = SwNames.valueName(path)
            val published = if (options.useObservableState) "" else "@Published "
            lines += "    " + published + "var " + name + ": String = \"\""
        }
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Environment values a screen reads, inferred from its tree. */
    public fun environmentDecls(root: MtNode): List<String> {
        val out = mutableListOf<String>()
        var needsDismiss = false
        var needsScheme = false
        var needsSizeClass = false
        swWalk(root) { node, _ ->
            if (node.kind == "Dialog") needsDismiss = true
            if (SwProps.has(node, "background") || SwProps.has(node, "color")) needsScheme = true
            if (node.kind in setOf("Scaffold", "Grid", "Tabs")) needsSizeClass = true
        }
        if (needsDismiss) out += "@Environment(\\.dismiss) private var dismiss"
        if (needsScheme) out += "@Environment(\\.colorScheme) private var colorScheme"
        if (needsSizeClass) {
            out += "@Environment(\\.horizontalSizeClass) private var horizontalSizeClass"
        }
        return out
    }
}
