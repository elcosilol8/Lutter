package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Screen generation: each document screen becomes a widget class in
 * `lib/screens/`.
 *
 * A screen whose root is a scaffold emits that scaffold directly; any other
 * root is wrapped in a scaffold with an app bar titled after the screen,
 * unless the root already is a top bar or tab layout that provides its own
 * chrome. Screens with ephemeral state become `StatefulWidget`s with
 * controller disposal; document state fields join the screen state under
 * the stateful strategy.
 */
public object FlutterScreens {
    /**
     * Generates the Dart file for [screen].
     */
    public fun generate(
        screen: MtScreen,
        context: FlutterEmitContext,
    ): String {
        val className = context.screenClass(screen)
        val localFields = FlutterLocalStateAnalysis.analyze(screen.root)
        val documentFields =
            if (
                context.options.stateStrategy == FlutterStateStrategy.STATEFUL
            ) {
                context.statePlan.fields.map { field ->
                    FlutterLocalField(field.name, field.type.dartType, field.initialLiteral)
                }
            } else {
                emptyList()
            }
        val hasForm = FlutterFormValidation.treeHasValidatedFields(screen.root)
        val formFields =
            if (hasForm) {
                listOf(
                    FlutterLocalField(
                        name = "formKey",
                        dartType = "GlobalKey<FormState>",
                        initialLiteral = "GlobalKey<FormState>()",
                        isFinal = true,
                    ),
                )
            } else {
                emptyList()
            }
        val allFields =
            formFields + documentFields +
                localFields.filter { local ->
                    documentFields.none { it.name == local.name }
                }
        val stateful = allFields.isNotEmpty()
        val scope =
            FlutterScope(
                context = context,
                localFields = allFields,
                isStateful = stateful,
                ownerName = className,
            )
        if (hasForm) scope.formKeyName = "formKey"
        val emitter = FlutterWidgetEmitter(scope)
        val rawBody = screenBody(screen, emitter, context)
        val body =
            if (hasForm) {
                val indent = "    "
                DartExpr.runtime(
                    "Form(\n" + indent + "key: formKey,\n" + indent + "child: " +
                        DartCall.reindent(rawBody.code, 2) + ",\n  )",
                )
            } else {
                rawBody
            }
        val writer = DartWriter()
        val imports = FlutterImports.forFile(context.screenPath(screen), body.code, context)
        for (importLine in FlutterImports.sorted(imports)) {
            writer.line(importLine)
        }
        writer.line()
        writer.doc(
            "The '${screen.name}' screen, generated from the Lutter document. " +
                "Route: ${context.screenRoute(screen)}.",
        )
        if (stateful) {
            writeStatefulScreen(writer, screen, className, allFields, body, context, scope)
        } else {
            writeStatelessScreen(writer, screen, className, body, context, scope)
        }
        return writer.build()
    }

    /**
     * The widget expression for a screen root, adding scaffold chrome when
     * the root does not provide its own.
     */
    public fun screenBody(
        screen: MtScreen,
        emitter: FlutterWidgetEmitter,
        context: FlutterEmitContext,
    ): DartExpr {
        val root = screen.root
        val needsChrome = root.kind !in setOf("Scaffold", "Tabs", "Dialog")
        val emitted = emitter.emit(root, depth = 2)
        if (!needsChrome) return emitted
        val hasTopBar = walkNodes(root).any { it.kind == "TopBar" }
        val indent = "    "
        val builder = StringBuilder()
        builder.append("Scaffold(\n")
        if (!hasTopBar) {
            builder
                .append(indent)
                .append("appBar: AppBar(title: Text(${DartLiteral.string(screen.name)})),\n")
        }
        builder
            .append(indent)
            .append("body: ")
            .append(DartCall.reindent(emitted.code, 2))
            .append(",\n")
        builder.append("  )")
        return DartExpr.runtime(builder.toString())
    }

    private fun writeStatelessScreen(
        writer: DartWriter,
        screen: MtScreen,
        className: String,
        body: DartExpr,
        context: FlutterEmitContext,
        scope: FlutterScope,
    ) {
        writer.braced("class $className extends StatelessWidget") {
            line("const $className({super.key});")
            line()
            line("@override")
            braced("Widget build(BuildContext context)") {
                writeBuildBody(this, body, context, scope)
            }
        }
    }

    private fun writeStatefulScreen(
        writer: DartWriter,
        screen: MtScreen,
        className: String,
        fields: List<FlutterLocalField>,
        body: DartExpr,
        context: FlutterEmitContext,
        scope: FlutterScope,
    ) {
        writer.braced("class $className extends StatefulWidget") {
            line("const $className({super.key});")
            line()
            line("@override")
            line("State<$className> createState() => _${className}State();")
        }
        writer.line()
        writer.braced("class _${className}State extends State<$className>") {
            for (field in fields) {
                line(field.declaration())
            }
            if (fields.isNotEmpty()) line()
            val controllers = fields.filter { it.isController }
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
                writeBuildBody(this, body, context, scope)
            }
        }
    }

    /**
     * Writes the build method body, declaring the watched `state` local
     * for the provider strategy and wrapping in a listenable builder for
     * the value notifier strategy when the body reads state.
     */
    private fun writeBuildBody(
        writer: DartWriter,
        body: DartExpr,
        context: FlutterEmitContext,
        scope: FlutterScope,
    ) {
        val returnCode = body.withConst(context.options.emitConstConstructors)
        when {
            scope.usesState &&
                context.options.stateStrategy == FlutterStateStrategy.PROVIDER -> {
                writer.line("final state = context.watch<AppState>();")
                writer.line("return $returnCode;")
            }

            scope.usesState &&
                context.options.stateStrategy == FlutterStateStrategy.VALUE_NOTIFIER -> {
                val fields = context.statePlan.fields
                if (fields.size == 1) {
                    val field = fields.single()
                    writer.line("return ValueListenableBuilder<${field.type.dartType}>(")
                    writer.line("  valueListenable: appState.${field.name},")
                    writer.line("  builder: (context, value, child) {")
                    writer.line("    return $returnCode;")
                    writer.line("  },")
                    writer.line(");")
                } else {
                    writer.line("return ListenableBuilder(")
                    writer.line(
                        "  listenable: Listenable.merge([" +
                            fields.joinToString(", ") { "appState.${it.name}" } + "]),",
                    )
                    writer.line("  builder: (context, child) {")
                    writer.line("    return $returnCode;")
                    writer.line("  },")
                    writer.line(");")
                }
            }

            else -> {
                writer.line("return $returnCode;")
            }
        }
    }

    /**
     * True when [screen] reads any document binding.
     */
    public fun usesBindings(screen: MtScreen): Boolean =
        walkNodes(screen.root).any { node ->
            node.props.any { it.value is MtValue.Binding }
        }
}
