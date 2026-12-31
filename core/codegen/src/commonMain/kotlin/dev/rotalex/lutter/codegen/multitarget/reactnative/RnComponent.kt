package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Screen and component file assembly for React Native.
 *
 * A file contains imports, a props interface, the function component
 * with hooks and handlers, and its StyleSheet, in that order.
 */
internal object RnComponent {
    /** Extra props interface members for screens. */
    fun screenExtraMembers(): List<String> =
        listOf(
            "  navigation?: RootNavigationProp;",
            "  route?: { params?: Record<string, string> };",
        )

    /** Assembles one component or screen file. */
    fun componentFile(
        document: MtDocument,
        options: RnOptions,
        componentName: String,
        root: MtNode,
        params: List<MtParam>,
        isScreen: Boolean,
        description: String,
        collect: (RnContext) -> Unit,
    ): String {
        val paramNames = params.map { RnNames.identifier(it.name) }.toSet()
        val ctx = RnContext(document, options, componentName, paramNames, isScreen)
        ctx.prepare(root)
        val body = rnEmitNode(root, ctx, 2)
        collect(ctx)
        if (ctx.styles.size() > 0) ctx.imports.add("react-native", "StyleSheet")
        if (RnTypes.needsReactNode(params)) ctx.imports.addType("react", "ReactNode")
        if (RnTypes.needsImageSource(params)) {
            ctx.imports.addType("react-native", "ImageSourcePropType")
        }
        if (isScreen) {
            ctx.imports.addType("../navigation/navigationTypes", "RootNavigationProp")
        }
        val actions = ctx.state.actions()
        val extra = if (isScreen) screenExtraMembers() else emptyList()
        val sections = mutableListOf<String>()
        sections += RnFormat.fileHeader(description)
        val importText = buildImports(ctx, isScreen)
        if (importText.isNotEmpty()) sections += importText
        sections += RnTypes.propsInterface(componentName, params, actions, extra)
        sections += functionSource(componentName, params, ctx, body, isScreen)
        val styles = ctx.styles.render()
        if (styles.isNotEmpty()) sections += styles
        sections += "export default $componentName;"
        return RnFormat.sections(*sections.toTypedArray())
    }

    /** Import block including the theme when styles reference it. */
    fun buildImports(
        ctx: RnContext,
        isScreen: Boolean,
    ): String {
        if (ctx.usesTheme) {
            ctx.imports.add("../theme/theme", "theme")
        }
        return ctx.imports.render()
    }

    /** Function component source with hooks, handlers and JSX return. */
    fun functionSource(
        componentName: String,
        params: List<MtParam>,
        ctx: RnContext,
        body: String,
        isScreen: Boolean,
    ): String {
        val builder = StringBuilder()
        val propsType = RnNames.propsType(componentName)
        builder
            .append("export function ")
            .append(componentName)
            .append("(props: ")
            .append(propsType)
            .append(") {")
        val hookLines = ctx.state.hookLines()
        for (line in hookLines) {
            builder.append("\n  ").append(line)
        }
        val handlerLines = ctx.state.handlerLines()
        if (handlerLines.isNotEmpty() && hookLines.isNotEmpty()) builder.append("\n")
        for (line in handlerLines) {
            builder.append("\n  ").append(line)
        }
        if (hookLines.isNotEmpty() || handlerLines.isNotEmpty()) {
            builder.append("\n")
        }
        builder.append("\n  return (\n")
        builder.append(RnFormat.reindent(body, 2))
        builder.append("\n  );\n}")
        return builder.toString()
    }

    /** File content for a reusable component definition. */
    fun reusableComponentFile(
        document: MtDocument,
        options: RnOptions,
        component: MtComponent,
        collect: (RnContext) -> Unit,
    ): String =
        componentFile(
            document = document,
            options = options,
            componentName = RnNames.pascal(component.name),
            root = component.root,
            params = component.params,
            isScreen = false,
            description = "Component " + component.name + ".",
            collect = collect,
        )

    /** File content for a screen. */
    fun screenFile(
        document: MtDocument,
        options: RnOptions,
        screen: MtScreen,
        collect: (RnContext) -> Unit,
    ): String =
        componentFile(
            document = document,
            options = options,
            componentName = RnNames.screenComponent(screen.name),
            root = screen.root,
            params = emptyList(),
            isScreen = true,
            description = "Screen " + screen.name + ".",
            collect = collect,
        )

    /** Barrel file re-exporting every component. */
    fun componentsIndex(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Component barrel exports."))
        builder.append("\n\n")
        val names =
            document.components
                .map { RnNames.pascal(it.name) }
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
                .append(RnNames.propsType(name))
                .append(" } from './")
                .append(name)
                .append("';\n")
        }
        if (names.isEmpty()) {
            builder.append("export {};\n")
        }
        return builder.toString()
    }

    /** Barrel file re-exporting every screen. */
    fun screensIndex(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Screen barrel exports."))
        builder.append("\n\n")
        val names =
            document.screens
                .map { RnNames.screenComponent(it.name) }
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
}
