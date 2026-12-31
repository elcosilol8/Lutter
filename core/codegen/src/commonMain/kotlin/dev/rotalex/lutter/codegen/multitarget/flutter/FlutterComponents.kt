package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Component generation: each document component becomes a widget class in
 * `lib/widgets/` with typed final fields for its parameters.
 *
 * A component is a `StatelessWidget` unless its tree needs ephemeral state
 * (controllers, unbound controls), in which case it becomes a
 * `StatefulWidget` with proper controller disposal. Parameter defaults
 * become Dart default parameter values when they are constant.
 */
public object FlutterComponents {
    /**
     * Dart type for a component parameter type name. Unknown types become
     * `dynamic` so generation never invents a type that does not exist.
     */
    public fun dartType(typeName: String): String =
        when (typeName.trim().lowercase()) {
            "string", "text" -> "String"
            "int", "integer", "long" -> "int"
            "double", "float", "number" -> "double"
            "bool", "boolean" -> "bool"
            "color" -> "Color"
            "widget", "child", "slot" -> "Widget"
            "list", "array" -> "List<dynamic>"
            "map", "object" -> "Map<String, dynamic>"
            "callback", "action", "voidcallback" -> "VoidCallback"
            "icon" -> "IconData"
            "duration" -> "Duration"
            "edgeinsets", "insets", "padding" -> "EdgeInsets"
            else -> "dynamic"
        }

    /**
     * Placeholder literal for a required parameter an instance failed to
     * provide, chosen so the generated Dart still type checks.
     */
    public fun placeholderForType(typeName: String): String =
        when (dartType(typeName)) {
            "String" -> "''"
            "int" -> "0"
            "double" -> "0.0"
            "bool" -> "false"
            "Color" -> "Color(0xFF000000)"
            "Widget" -> "SizedBox.shrink()"
            "List<dynamic>" -> "const []"
            "Map<String, dynamic>" -> "const {}"
            "VoidCallback" -> "() {}"
            "IconData" -> "Icons.helpOutline"
            "Duration" -> "Duration.zero"
            "EdgeInsets" -> "EdgeInsets.zero"
            else -> "null"
        }

    /**
     * Dart default value code for a parameter, or null when the parameter
     * has no constant default.
     */
    public fun defaultLiteral(param: MtParam): String? {
        val default = param.default ?: return null
        if (!DartLiteral.isConst(default)) return null
        val dart = dartType(typeName = param.type)
        return when (dart) {
            "Color" -> {
                when (default) {
                    is MtValue.Color -> {
                        DartLiteral.color(default.argb)
                    }

                    is MtValue.Text -> {
                        FlutterColors
                            .parseColorText(default.value)
                            ?.let { DartLiteral.color(it) }
                    }

                    else -> {
                        null
                    }
                }
            }

            "int" -> {
                (default as? MtValue.Number)?.let {
                    DartLiteral.number(it.value, forceDouble = false)
                }
            }

            "double" -> {
                (default as? MtValue.Number)?.let { DartLiteral.number(it.value) }
            }

            else -> {
                DartLiteral.value(default) { "null" }
            }
        }
    }

    /**
     * Generates the Dart file for [component].
     */
    public fun generate(
        component: MtComponent,
        context: FlutterEmitContext,
    ): String {
        val className = context.componentClass(component)
        val localFields = FlutterLocalStateAnalysis.analyze(component.root)
        val stateful =
            localFields.isNotEmpty() ||
                (
                    context.options.stateStrategy == FlutterStateStrategy.STATEFUL &&
                        context.statePlan.hasState &&
                        treeUsesState(component, context)
                )
        val paramNames = component.params.map { DartNames.identifier(it.name) }.toSet()
        val scope =
            FlutterScope(
                context = context,
                localFields = localFields,
                paramNames = paramNames,
                isStateful = stateful,
                ownerName = className,
            )
        val emitter = FlutterWidgetEmitter(scope)
        val body = emitter.emit(component.root, depth = 2)
        val writer = DartWriter()
        for (importLine in FlutterImports.forCode(body.code, context, scope)) {
            writer.line(importLine)
        }
        writer.line()
        writer.doc(
            "Generated from the '${component.name}' Lutter component. " +
                "Parameters are final fields; rebuilds flow from the parent.",
        )
        if (stateful) {
            writeStatefulWidget(writer, component, className, localFields, body, context, scope)
        } else {
            writeStatelessWidget(writer, component, className, body, context, scope)
        }
        return writer.build()
    }

    private fun treeUsesState(
        component: MtComponent,
        context: FlutterEmitContext,
    ): Boolean {
        val fieldNames =
            context.statePlan.fields
                .map { it.name }
                .toSet()
        return walkNodes(component.root).any { node ->
            node.props.any { prop ->
                val value = prop.value
                value is MtValue.Binding &&
                    value.path.substringBefore('.') in fieldNames
            }
        }
    }

    private fun writeStatelessWidget(
        writer: DartWriter,
        component: MtComponent,
        className: String,
        body: DartExpr,
        context: FlutterEmitContext,
        scope: FlutterScope,
    ) {
        writer.braced("class $className extends StatelessWidget") {
            writeConstructor(this, component, className, constConstructor = true)
            line()
            for (param in component.params) {
                doc("The `${param.name}` parameter.")
                line("final ${dartType(param.type)} ${DartNames.identifier(param.name)};")
                line()
            }
            line("@override")
            braced("Widget build(BuildContext context)") {
                if (scope.usesState &&
                    context.options.stateStrategy == FlutterStateStrategy.PROVIDER
                ) {
                    line("final state = context.watch<AppState>();")
                }
                line("return ${body.withConst(context.options.emitConstConstructors)};")
            }
        }
    }

    private fun writeStatefulWidget(
        writer: DartWriter,
        component: MtComponent,
        className: String,
        localFields: List<FlutterLocalField>,
        body: DartExpr,
        context: FlutterEmitContext,
        scope: FlutterScope,
    ) {
        writer.braced("class $className extends StatefulWidget") {
            writeConstructor(this, component, className, constConstructor = true)
            line()
            for (param in component.params) {
                doc("The `${param.name}` parameter.")
                line("final ${dartType(param.type)} ${DartNames.identifier(param.name)};")
                line()
            }
            line("@override")
            line("State<$className> createState() => _${className}State();")
        }
        writer.line()
        writer.braced("class _${className}State extends State<$className>") {
            for (field in localFields) {
                line(field.declaration())
            }
            if (localFields.isNotEmpty()) line()
            val controllers = localFields.filter { it.isController }
            if (controllers.isNotEmpty()) {
                line("@override")
                braced("void dispose()") {
                    for (controller in controllers) {
                        line("${controller.name}.dispose();")
                    }
                    line("super.dispose();")
                }
                line()
            }
            line("@override")
            braced("Widget build(BuildContext context)") {
                if (scope.usesState &&
                    context.options.stateStrategy == FlutterStateStrategy.PROVIDER
                ) {
                    line("final state = context.watch<AppState>();")
                }
                line("return ${body.withConst(context.options.emitConstConstructors)};")
            }
        }
    }

    /**
     * Writes the widget constructor with `super.key` and one named
     * parameter per component parameter. Required parameters without a
     * default use the `required` keyword; parameters with a constant
     * default use it as the Dart default.
     */
    internal fun writeConstructor(
        writer: DartWriter,
        component: MtComponent,
        className: String,
        constConstructor: Boolean,
    ) {
        val prefix = if (constConstructor) "const " else ""
        if (component.params.isEmpty()) {
            writer.line("$prefix$className({super.key});")
            return
        }
        writer.line("$prefix$className({")
        writer.indented {
            line("super.key,")
            for (param in component.params) {
                val name = DartNames.identifier(param.name)
                val default = defaultLiteral(param)
                when {
                    default != null -> line("this.$name = $default,")
                    param.required -> line("required this.$name,")
                    else -> line("this.$name = ${placeholderForType(param.type)},")
                }
            }
        }
        writer.line("});")
    }
}
