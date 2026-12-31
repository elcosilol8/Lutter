package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * A parsed document action.
 *
 * Actions are stored as text in props such as `onClick`. The grammar is
 * `verb` or `verb:argument`, where the argument may itself contain colons
 * for routes and messages. Recognised verbs are generated inline; anything
 * else is a custom action routed to the generated actions interface.
 */
public sealed interface FlutterAction {
    /** Navigate to [route], pushing onto the navigator stack. */
    public data class Navigate(
        val route: String,
        val replace: Boolean = false,
    ) : FlutterAction

    /** Pop the current route. */
    public data object Pop : FlutterAction

    /** Pop until the first route. */
    public data object PopToRoot : FlutterAction

    /** Show a snack bar with [message]. */
    public data class ShowSnackBar(
        val message: String,
    ) : FlutterAction

    /** Show the dialog identified by [dialogId], or a generic alert. */
    public data class ShowDialog(
        val dialogId: String,
    ) : FlutterAction

    /** Increment the int or double state [field] by [step]. */
    public data class Increment(
        val field: String,
        val step: Double = 1.0,
    ) : FlutterAction

    /** Decrement the int or double state [field] by [step]. */
    public data class Decrement(
        val field: String,
        val step: Double = 1.0,
    ) : FlutterAction

    /** Flip the bool state [field]. */
    public data class Toggle(
        val field: String,
    ) : FlutterAction

    /** Assign a literal to the state [field]. */
    public data class SetValue(
        val field: String,
        val literal: String,
    ) : FlutterAction

    /** Clear a string state [field] or text controller. */
    public data class Clear(
        val field: String,
    ) : FlutterAction

    /** Submit the form named [form], routed to the actions interface. */
    public data class Submit(
        val form: String,
    ) : FlutterAction

    /** A host implemented action with an optional argument. */
    public data class Custom(
        val name: String,
        val argument: String = "",
    ) : FlutterAction
}

/**
 * One state effect an action implies, used by state analysis to create the
 * field even when no binding reads it yet.
 */
public data class FlutterStateEffect(
    val field: String,
    val type: FlutterStateType,
    val initialLiteral: String? = null,
)

/**
 * Parsing and Dart generation for document actions, plus generation of the
 * `AppActions` interface file for custom actions.
 */
public object FlutterActions {
    /**
     * Verbs generated inline without host code.
     */
    public val inlineVerbs: Set<String> =
        setOf(
            "navigate",
            "push",
            "replace",
            "pop",
            "popToRoot",
            "back",
            "showSnackbar",
            "showSnackBar",
            "snackbar",
            "showDialog",
            "dialog",
            "increment",
            "decrement",
            "toggle",
            "set",
            "clear",
        )

    /**
     * Parses an action string. A bare identifier is a custom action; a
     * route looking string starting with `/` is navigation.
     */
    public fun parse(raw: String): FlutterAction {
        val trimmed = raw.trim()
        if (trimmed.startsWith("/")) return FlutterAction.Navigate(trimmed)
        val verb = trimmed.substringBefore(':').trim()
        val argument = trimmed.substringAfter(':', "").trim()
        return when (verb) {
            "navigate", "push" -> {
                FlutterAction.Navigate(argument)
            }

            "replace" -> {
                FlutterAction.Navigate(argument, replace = true)
            }

            "pop", "back" -> {
                FlutterAction.Pop
            }

            "popToRoot" -> {
                FlutterAction.PopToRoot
            }

            "showSnackbar", "showSnackBar", "snackbar" -> {
                FlutterAction.ShowSnackBar(argument)
            }

            "showDialog", "dialog" -> {
                FlutterAction.ShowDialog(argument)
            }

            "increment" -> {
                val field = argument.substringBefore(':').ifEmpty { "counter" }
                val step = argument.substringAfter(':', "").toDoubleOrNull() ?: 1.0
                FlutterAction.Increment(field, step)
            }

            "decrement" -> {
                val field = argument.substringBefore(':').ifEmpty { "counter" }
                val step = argument.substringAfter(':', "").toDoubleOrNull() ?: 1.0
                FlutterAction.Decrement(field, step)
            }

            "toggle" -> {
                FlutterAction.Toggle(argument.ifEmpty { "toggled" })
            }

            "set" -> {
                val field = argument.substringBefore('=').trim()
                val rawValue = argument.substringAfter('=', "").trim()
                FlutterAction.SetValue(field, literalFromText(rawValue))
            }

            "clear" -> {
                FlutterAction.Clear(argument)
            }

            "submit" -> {
                FlutterAction.Submit(argument)
            }

            else -> {
                FlutterAction.Custom(
                    DartNames.identifier(verb, "action"),
                    argument,
                )
            }
        }
    }

    /**
     * Converts the right hand side of a `set:` action into a Dart literal:
     * booleans, numbers and quoted or bare text.
     */
    public fun literalFromText(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed == "true" || trimmed == "false" -> {
                trimmed
            }

            trimmed.toLongOrNull() != null -> {
                trimmed
            }

            trimmed.toDoubleOrNull() != null -> {
                DartLiteral.number(trimmed.toDouble())
            }

            trimmed.length >= 2 && trimmed.first() == '\'' && trimmed.last() == '\'' -> {
                DartLiteral.string(trimmed.drop(1).dropLast(1))
            }

            trimmed.length >= 2 && trimmed.first() == '"' && trimmed.last() == '"' -> {
                DartLiteral.string(trimmed.drop(1).dropLast(1))
            }

            else -> {
                DartLiteral.string(trimmed)
            }
        }
    }

    /**
     * State fields an action string implies, for state analysis.
     */
    public fun stateEffects(raw: String): List<FlutterStateEffect> =
        when (val action = parse(raw)) {
            is FlutterAction.Increment -> {
                listOf(
                    FlutterStateEffect(
                        action.field,
                        if (action.step == action.step.toLong().toDouble()) {
                            FlutterStateType.INT
                        } else {
                            FlutterStateType.DOUBLE
                        },
                    ),
                )
            }

            is FlutterAction.Decrement -> {
                listOf(
                    FlutterStateEffect(
                        action.field,
                        if (action.step == action.step.toLong().toDouble()) {
                            FlutterStateType.INT
                        } else {
                            FlutterStateType.DOUBLE
                        },
                    ),
                )
            }

            is FlutterAction.Toggle -> {
                listOf(
                    FlutterStateEffect(action.field, FlutterStateType.BOOL),
                )
            }

            is FlutterAction.SetValue -> {
                listOf(
                    FlutterStateEffect(action.field, typeOfLiteral(action.literal), action.literal),
                )
            }

            is FlutterAction.Clear -> {
                listOf(
                    FlutterStateEffect(action.field, FlutterStateType.STRING),
                )
            }

            else -> {
                emptyList()
            }
        }

    /**
     * State type matching a Dart literal produced by [literalFromText].
     */
    public fun typeOfLiteral(literal: String): FlutterStateType =
        when {
            literal == "true" || literal == "false" -> FlutterStateType.BOOL
            literal.toLongOrNull() != null -> FlutterStateType.INT
            literal.toDoubleOrNull() != null -> FlutterStateType.DOUBLE
            else -> FlutterStateType.STRING
        }

    /**
     * Every custom action name used in [document], sorted, including
     * submit actions which always need host code.
     */
    public fun customActions(document: MtDocument): List<String> {
        val names = LinkedHashSet<String>()

        fun visit(node: MtNode) {
            for (propName in listOf("onClick", "onSubmit", "onChanged", "onLongPress")) {
                val raw = node.textOrNull(propName) ?: continue
                when (val action = parse(raw)) {
                    is FlutterAction.Custom -> names += action.name
                    is FlutterAction.Submit -> names += submitMethodName(action.form)
                    else -> Unit
                }
            }
            for (child in node.children) visit(child)
        }
        for (screen in document.screens) visit(screen.root)
        for (component in document.components) visit(component.root)
        return names.sorted()
    }

    /**
     * Method name for a submit action, for example `submitLoginForm`.
     */
    public fun submitMethodName(form: String): String =
        if (form.isBlank()) "submit" else "submit" + DartNames.className(form, "Form")

    /**
     * Dart closure body statements for [raw] action in [scope]. The
     * returned statements assume a `BuildContext context` is in scope,
     * which holds inside every generated build method and callback.
     */
    public fun statements(
        raw: String,
        scope: FlutterScope,
        node: MtNode? = null,
    ): List<String> {
        val context = scope.context
        val strategy = context.options.actionStrategy
        val action = parse(raw)
        if (strategy == FlutterActionStrategy.CALLBACKS) {
            return listOf(callbackCall(customNameFor(action, raw), scope))
        }
        return when (action) {
            is FlutterAction.Navigate -> {
                navigateStatements(action, scope, node)
            }

            FlutterAction.Pop -> {
                listOf("Navigator.of(context).pop();")
            }

            FlutterAction.PopToRoot -> {
                listOf(
                    "Navigator.of(context).popUntil((route) => route.isFirst);",
                )
            }

            is FlutterAction.ShowSnackBar -> {
                listOf(
                    "ScaffoldMessenger.of(context).showSnackBar(",
                    "  SnackBar(content: Text(${DartLiteral.string(action.message)})),",
                    ");",
                )
            }

            is FlutterAction.ShowDialog -> {
                dialogStatements(action, scope, node)
            }

            is FlutterAction.Increment -> {
                stateMutation(
                    scope,
                    action.field,
                    "increment${DartNames.className(action.field)}",
                    stepArgument(action),
                    node,
                )
            }

            is FlutterAction.Decrement -> {
                stateMutation(
                    scope,
                    action.field,
                    "decrement${DartNames.className(action.field)}",
                    stepArgument(action),
                    node,
                )
            }

            is FlutterAction.Toggle -> {
                toggleStatements(action, scope, node)
            }

            is FlutterAction.SetValue -> {
                listOfNotNull(
                    scope.bindingAssignment(action.field, action.literal, node),
                ).ifEmpty { listOf("/* no writable state for set action */") }
            }

            is FlutterAction.Clear -> {
                clearStatements(action, scope, node)
            }

            is FlutterAction.Submit -> {
                val statements = mutableListOf<String>()
                scope.formKeyName?.let { formKey ->
                    statements += "if (!($formKey.currentState?.validate() ?? false)) return;"
                }
                statements += callbackCall(submitMethodName(action.form), scope)
                statements
            }

            is FlutterAction.Custom -> {
                when (strategy) {
                    FlutterActionStrategy.INLINE -> {
                        context.report.lossAt(
                            "custom action '${action.name}' has no inline implementation and was generated as a no-op",
                            node?.id,
                        )
                        context.report.warning(
                            FlutterDiagnosticCode.UNKNOWN_ACTION,
                            "custom action '${action.name}' needs host code",
                            node?.id,
                        )
                        emptyList()
                    }

                    else -> {
                        listOf(callbackCall(action.name, scope))
                    }
                }
            }
        }
    }

    /**
     * Dart callback expression `() { ... }` for [raw] action, or a
     * disabled `null` callback when [enabled] is false.
     */
    public fun callback(
        raw: String?,
        scope: FlutterScope,
        node: MtNode? = null,
        enabled: Boolean = true,
    ): DartExpr {
        if (!enabled) return DartExpr.const("null")
        if (raw.isNullOrBlank()) return DartExpr.runtime("() {}")
        val body = statements(raw, scope, node)
        if (body.isEmpty()) return DartExpr.runtime("() {}")
        if (body.size == 1) return DartExpr.runtime("() { ${body.single()} }")
        val indented = body.joinToString("\n") { "  $it" }
        return DartExpr.runtime("() {\n$indented\n}")
    }

    private fun customNameFor(
        action: FlutterAction,
        raw: String,
    ): String =
        when (action) {
            is FlutterAction.Custom -> action.name
            is FlutterAction.Submit -> submitMethodName(action.form)
            else -> DartNames.identifier(raw.substringBefore(':'), "action")
        }

    private fun callbackCall(
        name: String,
        scope: FlutterScope,
    ): String {
        scope.markUsesActions()
        return "appActions.$name(context);"
    }

    private fun stepArgument(action: FlutterAction): String =
        when (action) {
            is FlutterAction.Increment -> {
                if (action.step == 1.0) "" else DartLiteral.number(action.step, forceDouble = false)
            }

            is FlutterAction.Decrement -> {
                if (action.step == 1.0) "" else DartLiteral.number(action.step, forceDouble = false)
            }

            else -> {
                ""
            }
        }

    private fun navigateStatements(
        action: FlutterAction.Navigate,
        scope: FlutterScope,
        node: MtNode?,
    ): List<String> {
        val context = scope.context
        if (context.options.navigationStrategy == FlutterNavigationStrategy.NONE) {
            context.report.lossAt(
                "navigation to '${action.route}' was dropped because navigation is disabled",
                node?.id,
            )
            return emptyList()
        }
        val target = action.route.trim()
        val screen =
            context.document.screens.firstOrNull {
                DartNames.className(it.name) == DartNames.className(target) ||
                    it.name == target
            }
        val route =
            if (screen != null) {
                context.screenRoute(screen)
            } else {
                DartNames.route(target, target)
            }
        if (context.screenForRoute(route) == null) {
            context.report.warning(
                FlutterDiagnosticCode.UNKNOWN_ROUTE,
                "navigation target '$target' resolves to route '$route' which no screen provides",
                node?.id,
            )
        }
        val method = if (action.replace) "pushReplacementNamed" else "pushNamed"
        return listOf(
            "Navigator.of(context).$method(${DartLiteral.string(route)});",
        )
    }

    private fun dialogStatements(
        action: FlutterAction.ShowDialog,
        scope: FlutterScope,
        node: MtNode?,
    ): List<String> {
        val context = scope.context
        val dialogNode = findDialogNode(context.document, action.dialogId)
        if (dialogNode == null && action.dialogId.isNotEmpty()) {
            context.report.warning(
                FlutterDiagnosticCode.MISSING_COMPONENT,
                "dialog '${action.dialogId}' was not found in the document; a generic alert was generated",
                node?.id,
            )
        }
        val title =
            dialogNode?.textOrNull("title")
                ?: dialogNode?.textOrNull("label")
                ?: "Dialog"
        val message =
            dialogNode?.textOrNull("text")
                ?: dialogNode?.textOrNull("message")
                ?: ""
        val lines = mutableListOf<String>()
        lines += "showDialog<void>("
        lines += "  context: context,"
        lines += "  builder: (dialogContext) => AlertDialog("
        lines += "    title: Text(${DartLiteral.string(title)}),"
        if (message.isNotEmpty()) {
            lines += "    content: Text(${DartLiteral.string(message)}),"
        }
        lines += "    actions: ["
        lines += "      TextButton("
        lines += "        onPressed: () => Navigator.of(dialogContext).pop(),"
        lines += "        child: const Text('OK'),"
        lines += "      ),"
        lines += "    ],"
        lines += "  ),"
        lines += ");"
        return lines
    }

    /**
     * Finds a dialog node by id or label anywhere in the document.
     */
    public fun findDialogNode(
        document: MtDocument,
        dialogId: String,
    ): MtNode? {
        if (dialogId.isEmpty()) return null
        val roots = document.screens.map { it.root } + document.components.map { it.root }
        for (root in roots) {
            for (node in walkNodes(root)) {
                if (node.kind == "Dialog" &&
                    (node.id.value == dialogId || node.textOrNull("label") == dialogId)
                ) {
                    return node
                }
            }
        }
        return null
    }

    private fun stateMutation(
        scope: FlutterScope,
        field: String,
        providerMethod: String,
        argument: String,
        node: MtNode?,
    ): List<String> {
        val context = scope.context
        return when (context.options.stateStrategy) {
            FlutterStateStrategy.PROVIDER -> {
                scope.markWritesState()
                listOf("context.read<AppState>().$providerMethod($argument);")
            }

            FlutterStateStrategy.VALUE_NOTIFIER -> {
                scope.markWritesState()
                val sign = if (providerMethod.startsWith("increment")) "+" else "-"
                val step = argument.ifEmpty { "1" }
                listOf("appState.$field.value = appState.$field.value $sign $step;")
            }

            FlutterStateStrategy.STATEFUL -> {
                scope.markWritesState()
                val sign = if (providerMethod.startsWith("increment")) "+" else "-"
                val step = argument.ifEmpty { "1" }
                listOf("setState(() { $field = $field $sign $step; });")
            }

            FlutterStateStrategy.NONE -> {
                context.report.lossAt(
                    "action on state field '$field' was dropped under the none strategy",
                    node?.id,
                )
                emptyList()
            }
        }
    }

    private fun toggleStatements(
        action: FlutterAction.Toggle,
        scope: FlutterScope,
        node: MtNode?,
    ): List<String> {
        val context = scope.context
        return when (context.options.stateStrategy) {
            FlutterStateStrategy.PROVIDER -> {
                scope.markWritesState()
                listOf(
                    "context.read<AppState>().toggle${DartNames.className(action.field)}();",
                )
            }

            FlutterStateStrategy.VALUE_NOTIFIER -> {
                scope.markWritesState()
                listOf("appState.${action.field}.value = !appState.${action.field}.value;")
            }

            FlutterStateStrategy.STATEFUL -> {
                scope.markWritesState()
                listOf("setState(() { ${action.field} = !${action.field}; });")
            }

            FlutterStateStrategy.NONE -> {
                context.report.lossAt(
                    "toggle of '${action.field}' was dropped under the none strategy",
                    node?.id,
                )
                emptyList()
            }
        }
    }

    private fun clearStatements(
        action: FlutterAction.Clear,
        scope: FlutterScope,
        node: MtNode?,
    ): List<String> {
        val controller =
            scope.localFields.firstOrNull {
                it.isController && it.name == DartNames.controllerName(action.field)
            }
        if (controller != null) {
            return listOf("${controller.name}.clear();")
        }
        return listOfNotNull(scope.bindingAssignment(action.field, "''", node))
    }

    /**
     * File path of the generated actions interface.
     */
    public const val ACTIONS_PATH: String = "lib/actions/app_actions.dart"

    /**
     * Generates the `AppActions` interface, a no-op default implementation
     * and the replaceable top level [appActions] instance. Returns null
     * when the document uses no custom actions or the strategy inlines
     * everything.
     */
    public fun generateActionsFile(
        document: MtDocument,
        options: FlutterOptions,
    ): String? {
        if (options.actionStrategy == FlutterActionStrategy.INLINE) return null
        val names = customActions(document)
        val allNames =
            if (options.actionStrategy == FlutterActionStrategy.CALLBACKS) {
                val collected = LinkedHashSet(names)

                fun visit(node: MtNode) {
                    for (propName in listOf("onClick", "onSubmit", "onChanged", "onLongPress")) {
                        val raw = node.textOrNull(propName) ?: continue
                        collected += customNameFor(parse(raw), raw)
                    }
                    for (child in node.children) visit(child)
                }
                for (screen in document.screens) visit(screen.root)
                for (component in document.components) visit(component.root)
                collected.sorted()
            } else {
                names
            }
        if (allNames.isEmpty()) return null
        val writer = DartWriter()
        writer.line("import 'package:flutter/widgets.dart';")
        writer.line()
        writer.doc(
            "Host implemented actions referenced by the generated screens. " +
                "Replace the top level appActions instance in main() with an " +
                "implementation that performs the real work.",
        )
        writer.braced("abstract class AppActions") {
            for (name in allNames) {
                doc("Handles the `$name` action.")
                line("void $name(BuildContext context);")
                line()
            }
        }
        writer.line()
        writer.doc("Default actions that do nothing, so the generated app runs standalone.")
        writer.braced("class NoOpAppActions implements AppActions") {
            line("const NoOpAppActions();")
            line()
            for (name in allNames) {
                line("@override")
                line("void $name(BuildContext context) {}")
                line()
            }
        }
        writer.line()
        writer.doc("The actions instance generated screens call. Replace it in main().")
        writer.line("AppActions appActions = const NoOpAppActions();")
        return writer.build()
    }
}
