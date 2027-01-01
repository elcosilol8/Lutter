package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * The Dart type a state field is generated with.
 */
public enum class FlutterStateType(
    public val dartType: String,
    public val defaultLiteral: String,
) {
    /** Boolean toggle state. */
    BOOL("bool", "false"),

    /** Whole number counter state. */
    INT("int", "0"),

    /** Fractional number state such as a slider position. */
    DOUBLE("double", "0.0"),

    /** Text state. */
    STRING("String", "''"),

    /** List state iterated by repeat nodes. */
    LIST("List<dynamic>", "const []"),

    /** Untyped state when nothing constrains the binding. */
    DYNAMIC("dynamic", "null"),
}

/**
 * One document level state field derived from bindings and actions.
 *
 * [initialLiteral] is Dart code. [paths] records every full binding path
 * that reads through this field so nested paths such as `user.name` are
 * visible in generated documentation.
 */
public data class FlutterStateField(
    val name: String,
    val type: FlutterStateType,
    val initialLiteral: String,
    val paths: List<String> = emptyList(),
) {
    /**
     * Private backing field name used by the provider strategy.
     */
    val backingName: String get() = "_$name"

    /**
     * Setter method name, for example `setCounter`.
     */
    val setterName: String get() = DartNames.setterName(name)
}

/**
 * The result of analysing a document for state: the fields to generate and
 * whether any screen or component reads them.
 */
public data class FlutterStatePlan(
    val fields: List<FlutterStateField>,
) {
    /** True when the document has any document level state. */
    val hasState: Boolean get() = fields.isNotEmpty()

    /**
     * Field by root binding name, or null.
     */
    public fun field(name: String): FlutterStateField? = fields.firstOrNull { it.name == name }
}

/**
 * Derives document level state from bindings and stateful actions.
 *
 * Type inference is usage driven: a binding read by a switch is a bool, a
 * binding read by a slider is a double, a binding incremented by an action
 * is an int, a binding iterated by a repeat node is a list. When usages
 * disagree, the most specific type wins in the order bool, int, double,
 * string, list, dynamic, and the disagreement is reported.
 */
public object FlutterStateAnalysis {
    /**
     * Analyses [document] and returns the state plan, reporting inference
     * conflicts on [report].
     */
    public fun analyze(
        document: MtDocument,
        report: FlutterReport,
    ): FlutterStatePlan {
        val usages = LinkedHashMap<String, MutableList<FlutterStateType>>()
        val paths = LinkedHashMap<String, LinkedHashSet<String>>()
        val initials = LinkedHashMap<String, String>()

        fun record(
            path: String,
            type: FlutterStateType,
            initial: String? = null,
        ) {
            val root = path.substringBefore('.').trim()
            if (!DartNames.isValidIdentifier(root)) return
            usages.getOrPut(root) { mutableListOf() } += type
            paths.getOrPut(root) { LinkedHashSet() } += path
            if (initial != null && root !in initials) initials[root] = initial
        }

        fun visit(node: MtNode) {
            for (prop in node.props) {
                val value = prop.value
                if (value is MtValue.Binding) {
                    record(value.path, inferFromUsage(node, prop.name), initialFromNode(node, prop.name))
                }
                if (prop.name == "onClick" || prop.name == "onChanged" || prop.name == "onSubmit") {
                    val action = (value as? MtValue.Text)?.value
                    if (action != null) {
                        for (effect in FlutterActions.stateEffects(action)) {
                            record(effect.field, effect.type, effect.initialLiteral)
                        }
                    }
                }
            }
            for (child in node.children) visit(child)
        }

        for (screen in document.screens) visit(screen.root)
        for (component in document.components) visit(component.root)

        val fields =
            usages.entries.map { (name, types) ->
                val distinct = types.distinct().filter { it != FlutterStateType.DYNAMIC }
                val chosen =
                    when {
                        distinct.isEmpty() -> {
                            FlutterStateType.DYNAMIC
                        }

                        distinct.size == 1 -> {
                            distinct.single()
                        }

                        FlutterStateType.BOOL in distinct -> {
                            FlutterStateType.BOOL
                        }

                        FlutterStateType.INT in distinct && FlutterStateType.DOUBLE in distinct -> {
                            FlutterStateType.DOUBLE
                        }

                        FlutterStateType.INT in distinct -> {
                            FlutterStateType.INT
                        }

                        FlutterStateType.DOUBLE in distinct -> {
                            FlutterStateType.DOUBLE
                        }

                        FlutterStateType.LIST in distinct -> {
                            FlutterStateType.LIST
                        }

                        else -> {
                            FlutterStateType.STRING
                        }
                    }
                if (distinct.size > 1 &&
                    !(
                        distinct.size == 2 &&
                            FlutterStateType.INT in distinct &&
                            FlutterStateType.DOUBLE in distinct
                    )
                ) {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "binding '$name' is used as ${distinct.joinToString(", ") { it.dartType }} " +
                            "and was generated as ${chosen.dartType}",
                    )
                }
                FlutterStateField(
                    name = name,
                    type = chosen,
                    initialLiteral = initials[name] ?: chosen.defaultLiteral,
                    paths = paths[name]?.toList() ?: listOf(name),
                )
            }
        return FlutterStatePlan(fields.sortedBy { it.name })
    }

    /**
     * Infers the type of a binding from the node kind and prop that reads
     * it.
     */
    public fun inferFromUsage(
        node: MtNode,
        propName: String,
    ): FlutterStateType =
        when {
            node.kind == "Switch" && propName == "checked" -> FlutterStateType.BOOL
            node.kind == "Checkbox" && propName == "checked" -> FlutterStateType.BOOL
            node.kind == "Slider" && propName == "value" -> FlutterStateType.DOUBLE
            node.kind == "Progress" && propName == "value" -> FlutterStateType.DOUBLE
            node.kind == "TextField" && propName == "value" -> FlutterStateType.STRING
            node.kind == "Conditional" && propName == "condition" -> FlutterStateType.BOOL
            node.kind == "Repeat" && propName == "items" -> FlutterStateType.LIST
            node.kind == "Tabs" && propName == "value" -> FlutterStateType.INT
            node.kind == "BottomBar" && propName == "value" -> FlutterStateType.INT
            propName == "visible" -> FlutterStateType.BOOL
            propName == "enabled" -> FlutterStateType.BOOL
            propName == "text" || propName == "label" -> FlutterStateType.STRING
            propName == "checked" -> FlutterStateType.BOOL
            else -> FlutterStateType.DYNAMIC
        }

    /**
     * Extracts an initial literal for a binding from sibling props such as
     * `initialValue`, or from a literal `value` prop next to a bound
     * `checked` prop.
     */
    public fun initialFromNode(
        node: MtNode,
        boundProp: String,
    ): String? {
        node.prop("initialValue")?.let { initial ->
            return literalFor(initial)
        }
        if (boundProp == "checked") {
            (node.prop("value") as? MtValue.Bool)?.let { return DartLiteral.bool(it.value) }
        }
        if (boundProp == "value" && node.kind == "Slider") {
            node.numberPropOrNull("initial")?.let { return DartLiteral.number(it) }
        }
        return null
    }

    /**
     * Dart literal for an initial value, or null when the value cannot be
     * an initial literal.
     */
    public fun literalFor(value: MtValue): String? =
        when (value) {
            is MtValue.Bool -> DartLiteral.bool(value.value)
            is MtValue.Number -> DartLiteral.number(value.value)
            is MtValue.Text -> DartLiteral.string(value.value)
            is MtValue.ListValue -> DartLiteral.list(value.items) { "null" }
            else -> null
        }

    /**
     * True when [path] is a valid dotted binding path: identifiers
     * separated by dots, optionally ending in an index segment.
     */
    public fun isValidBindingPath(path: String): Boolean {
        if (path.isBlank()) return false
        return path.split('.').all { segment ->
            DartNames.isValidIdentifier(segment) ||
                (
                    segment.startsWith("[") &&
                        segment.endsWith("]") &&
                        segment.drop(1).dropLast(1).toIntOrNull() != null
                )
        }
    }
}

/**
 * Generates `lib/state/app_state.dart` for the provider and value notifier
 * strategies.
 */
public object FlutterStateGenerator {
    /**
     * File path of the generated state holder.
     */
    public const val STATE_PATH: String = "lib/state/app_state.dart"

    /**
     * Generates the state file for [plan] under [options], or returns null
     * when the document has no state or the strategy keeps state local.
     */
    public fun generate(
        plan: FlutterStatePlan,
        options: FlutterOptions,
    ): String? {
        if (!plan.hasState) return null
        return when (options.stateStrategy) {
            FlutterStateStrategy.PROVIDER -> generateProviderState(plan)
            FlutterStateStrategy.VALUE_NOTIFIER -> generateValueNotifierState(plan)
            FlutterStateStrategy.STATEFUL, FlutterStateStrategy.NONE -> null
        }
    }

    /**
     * `ChangeNotifier` based state with a getter, a notifying setter and a
     * reset method per field, plus a `resetAll` for tests and sign out
     * flows.
     */
    public fun generateProviderState(plan: FlutterStatePlan): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/foundation.dart';")
        writer.line()
        writer.doc(
            "Document level state generated from Lutter bindings. " +
                "Read it with context.watch<AppState>() inside build methods and " +
                "write it with context.read<AppState>() inside callbacks.",
        )
        writer.braced("class AppState extends ChangeNotifier") {
            for (field in plan.fields) {
                line("${field.type.dartType} ${field.backingName} = ${field.initialLiteral};")
            }
            line()
            for (field in plan.fields) {
                doc("Current value of the `${field.name}` binding.")
                line("${field.type.dartType} get ${field.name} => ${field.backingName};")
                line()
                doc("Updates `${field.name}` and notifies listeners when it changes.")
                braced("void ${field.setterName}(${field.type.dartType} value)") {
                    if (field.type == FlutterStateType.LIST) {
                        line("if (listEquals(${field.backingName}, value)) return;")
                    } else {
                        line("if (${field.backingName} == value) return;")
                    }
                    line("${field.backingName} = value;")
                    line("notifyListeners();")
                }
                line()
                val typeName = field.type
                when (typeName) {
                    FlutterStateType.BOOL -> {
                        doc("Flips `${field.name}`.")
                        braced("void toggle${DartNames.className(field.name)}()") {
                            line("${field.setterName}(!${field.backingName});")
                        }
                        line()
                    }

                    FlutterStateType.INT, FlutterStateType.DOUBLE -> {
                        val stepType = field.type.dartType
                        val stepDefault = if (field.type == FlutterStateType.INT) "1" else "1.0"
                        doc("Adds [step] to `${field.name}`.")
                        braced("void increment${DartNames.className(field.name)}([$stepType step = $stepDefault])") {
                            line("${field.setterName}(${field.backingName} + step);")
                        }
                        line()
                        doc("Subtracts [step] from `${field.name}`.")
                        braced("void decrement${DartNames.className(field.name)}([$stepType step = $stepDefault])") {
                            line("${field.setterName}(${field.backingName} - step);")
                        }
                        line()
                    }

                    FlutterStateType.STRING -> {
                        doc("Clears `${field.name}` back to an empty string.")
                        braced("void clear${DartNames.className(field.name)}()") {
                            line("${field.setterName}('');")
                        }
                        line()
                    }

                    else -> {
                    }
                }
            }
            doc("Restores every field to its generated initial value.")
            braced("void resetAll()") {
                for (field in plan.fields) {
                    line("${field.backingName} = ${field.initialLiteral};")
                }
                line("notifyListeners();")
            }
        }
        return writer.build()
    }

    /**
     * `ValueNotifier` based state with no package dependency. A single
     * top level [appState] instance is shared by every screen.
     */
    public fun generateValueNotifierState(plan: FlutterStatePlan): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/foundation.dart';")
        writer.line()
        writer.doc(
            "Document level state generated from Lutter bindings. Each field is a " +
                "ValueNotifier; screens rebuild through ValueListenableBuilder.",
        )
        writer.braced("class AppState") {
            for (field in plan.fields) {
                doc("Notifier for the `${field.name}` binding.")
                line(
                    "final ValueNotifier<${field.type.dartType}> ${field.name} = " +
                        "ValueNotifier<${field.type.dartType}>(${field.initialLiteral});",
                )
                line()
            }
            doc("Restores every field to its generated initial value.")
            braced("void resetAll()") {
                for (field in plan.fields) {
                    line("${field.name}.value = ${field.initialLiteral};")
                }
            }
            line()
            doc("Disposes every notifier. Call when the app shuts down.")
            braced("void dispose()") {
                for (field in plan.fields) {
                    line("${field.name}.dispose();")
                }
            }
        }
        writer.line()
        writer.doc("Shared state instance used by every generated screen.")
        writer.line("final AppState appState = AppState();")
        return writer.build()
    }
}

/**
 * One ephemeral field owned by a screen or component `State` class: a text
 * controller, a tab index or an unbound control value.
 */
public data class FlutterLocalField(
    val name: String,
    val dartType: String,
    val initialLiteral: String,
    val isController: Boolean = false,
    val nodeId: String = "",
    val isFinal: Boolean = false,
) {
    /**
     * Declaration line for the field inside a `State` class.
     */
    public fun declaration(): String =
        when {
            isController -> {
                "final TextEditingController $name = TextEditingController(text: $initialLiteral);"
            }

            isFinal -> {
                "final $dartType $name = $initialLiteral;"
            }

            else -> {
                "$dartType $name = $initialLiteral;"
            }
        }
}

/**
 * Derives ephemeral local state for one widget tree: controllers for text
 * fields, selected index for tabs and bottom bars, and backing values for
 * unbound switches, checkboxes and sliders.
 */
public object FlutterLocalStateAnalysis {
    /**
     * Analyses [root] and returns local fields in document order with
     * unique names.
     */
    public fun analyze(root: MtNode): List<FlutterLocalField> {
        val fields = mutableListOf<FlutterLocalField>()
        val registry = DartNameRegistry()
        for (node in walkNodes(root)) {
            when (node.kind) {
                "TextField" -> {
                    val base =
                        node.bindingPath("value")?.substringBefore('.')
                            ?: node.textOrNull("label")
                            ?: node.textOrNull("placeholder")
                            ?: node.id.value
                    val name = registry.claim(DartNames.controllerName(base))
                    val initial = (node.prop("value") as? MtValue.Text)?.value ?: ""
                    fields +=
                        FlutterLocalField(
                            name = name,
                            dartType = "TextEditingController",
                            initialLiteral = DartLiteral.string(initial),
                            isController = true,
                            nodeId = node.id.value,
                        )
                }

                "Tabs", "BottomBar" -> {
                    if (!node.hasBinding("value")) {
                        val name =
                            registry.claim(
                                DartNames.identifier(node.id.value + "Index", "selectedIndex"),
                            )
                        val initial = node.numberPropOrNull("value")?.toInt() ?: 0
                        fields += FlutterLocalField(name, "int", initial.toString(), nodeId = node.id.value)
                    }
                }

                "Switch", "Checkbox" -> {
                    if (!node.hasBinding("checked")) {
                        val base = node.textOrNull("label") ?: node.id.value
                        val name = registry.claim(DartNames.identifier(base + "Value", "checked"))
                        val initial = node.boolPropOrNull("checked") ?: false
                        fields +=
                            FlutterLocalField(
                                name,
                                "bool",
                                DartLiteral.bool(initial),
                                nodeId = node.id.value,
                            )
                    }
                }

                "Slider" -> {
                    if (!node.hasBinding("value")) {
                        val base = node.textOrNull("label") ?: node.id.value
                        val name = registry.claim(DartNames.identifier(base + "Value", "sliderValue"))
                        val min = node.numberPropOrNull("min") ?: 0.0
                        val initial = node.numberPropOrNull("value") ?: min
                        fields +=
                            FlutterLocalField(
                                name,
                                "double",
                                DartLiteral.number(initial),
                                nodeId = node.id.value,
                            )
                    }
                }
            }
        }
        return fields
    }

    /**
     * Finds the local field generated for [node], matching by node id and
     * optionally by controller-ness.
     */
    public fun fieldFor(
        fields: List<FlutterLocalField>,
        node: MtNode,
        controller: Boolean? = null,
    ): FlutterLocalField? =
        fields.firstOrNull {
            it.nodeId == node.id.value && (controller == null || it.isController == controller)
        }
}
