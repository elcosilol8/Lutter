package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Screen and component file assembly for React web.
 *
 * Each component ships a TSX file plus a scoped CSS module; the TSX
 * contains imports, a props interface, hooks, handlers and JSX.
 */
internal object RwComponent {
    /** Assembles a component TSX and its CSS module. */
    fun componentFiles(
        document: MtDocument,
        options: RwOptions,
        componentName: String,
        root: MtNode,
        params: List<MtParam>,
        isScreen: Boolean,
        description: String,
        collect: (RwContext) -> Unit,
    ): Pair<String, String> {
        val paramNames = params.map { RwNames.identifier(it.name) }.toSet()
        val ctx = RwContext(document, options, componentName, paramNames, isScreen)
        ctx.prepare(root)
        val body = rwEmitNode(root, ctx, 2)
        collect(ctx)
        ctx.imports.addType("react", "ReactNode")
        for (eventType in RwTypes.eventTypeImports(params)) {
            ctx.imports.addType("react", eventType)
        }
        if (RwImports.containsKind(root, "Repeat")) {
            ctx.imports.add("react", "Fragment")
        }
        ctx.imports.addDefault("./$componentName.module.css", "styles")
        val sections = mutableListOf<String>()
        sections += RwFormat.fileHeader(description)
        val importText = ctx.imports.render()
        if (importText.isNotEmpty()) sections += importText
        sections +=
            RwTypes.propsInterface(
                componentName,
                params,
                ctx.state.actions(),
            )
        sections += functionSource(componentName, ctx, root, body)
        sections += "export default $componentName;"
        val tsx = RwFormat.sections(*sections.toTypedArray())
        val css = ctx.css.render(description + " styles.")
        return tsx to css
    }

    /** Function component source. */
    fun functionSource(
        componentName: String,
        ctx: RwContext,
        root: MtNode,
        body: String,
    ): String {
        val builder = StringBuilder()
        builder
            .append("export function ")
            .append(componentName)
            .append("(props: ")
            .append(RwNames.propsType(componentName))
            .append(") {")
        val hookLines = ctx.state.hookLines(root)
        for (line in hookLines) builder.append("\n  ").append(line)
        val handlerLines = ctx.state.handlerLines()
        if (handlerLines.isNotEmpty() && hookLines.isNotEmpty()) builder.append("\n")
        for (line in handlerLines) builder.append("\n  ").append(line)
        if (hookLines.isNotEmpty() || handlerLines.isNotEmpty()) builder.append("\n")
        builder.append("\n  return (\n")
        builder.append(RwFormat.reindent(body, 2))
        builder.append("\n  );\n}")
        return builder.toString()
    }

    /** Files for a reusable component. */
    fun reusableComponentFiles(
        document: MtDocument,
        options: RwOptions,
        component: MtComponent,
        collect: (RwContext) -> Unit,
    ): Pair<String, String> =
        componentFiles(
            document = document,
            options = options,
            componentName = RwNames.pascal(component.name),
            root = component.root,
            params = component.params,
            isScreen = false,
            description = "Component " + component.name + ".",
            collect = collect,
        )

    /** Files for a screen. */
    fun screenFiles(
        document: MtDocument,
        options: RwOptions,
        screen: MtScreen,
        collect: (RwContext) -> Unit,
    ): Pair<String, String> =
        componentFiles(
            document = document,
            options = options,
            componentName = RwNames.screenComponent(screen.name),
            root = screen.root,
            params = emptyList(),
            isScreen = true,
            description = "Screen " + screen.name + ".",
            collect = collect,
        )

    /** Barrel exports for components. */
    fun componentsIndex(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader("Component barrel exports."))
        builder.append("\n\n")
        val names =
            document.components
                .map { RwNames.pascal(it.name) }
                .distinct()
                .sorted()
        for (name in names) {
            builder
                .append("export { default as ")
                .append(name)
                .append(" } from './")
                .append(name)
                .append("';\n")
            builder
                .append("export type { ")
                .append(RwNames.propsType(name))
                .append(" } from './")
                .append(name)
                .append("';\n")
        }
        if (names.isEmpty()) builder.append("export {};\n")
        return builder.toString()
    }

    /** Barrel exports for screens. */
    fun screensIndex(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader("Screen barrel exports."))
        builder.append("\n\n")
        val names =
            document.screens
                .map { RwNames.screenComponent(it.name) }
                .distinct()
                .sorted()
        if (names.isEmpty()) {
            builder.append("export { default as HomeScreen } from './HomeScreen';\n")
        }
        for (name in names) {
            builder
                .append("export { default as ")
                .append(name)
                .append(" } from './")
                .append(name)
                .append("';\n")
        }
        return builder.toString()
    }

    /** CSS module type declaration for editors without Vite types. */
    fun cssModuleDeclaration(): String =
        RwFormat.fileHeader("CSS module declarations.") + "\n\n" +
            """
            |declare module '*.module.css' {
            |  const classes: Record<string, string>;
            |  export default classes;
            |}
            """.trimMargin() + "\n"
}
