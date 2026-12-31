package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Whole-file assembly for the SwiftUI backend: the @main app and root
 * content view with theme environment, the Route enum with navigation
 * destinations, one view file per screen wrapping content in a
 * NavigationStack, component view structs with typed parameters, and the
 * JSON manifest.
 */
public object SwiftDocumentRenderer {
    /** Result of rendering one screen: view source plus collected state. */
    public data class ScreenOutput(
        val viewSource: String,
        val collected: SwiftState.Collected,
    )

    /** App entry file with the root content view. */
    public fun appFile(
        document: MtDocument,
        ctx: SwiftRenderContext,
    ): String {
        val appName =
            ctx.options.appName?.let { SwiftNames.pascal(it, "App") }
                ?: SwiftNames.appName(document.name)
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        writer.line()
        writer.line("@main")
        writer.block("struct $appName: App") {
            writer.block("var body: some Scene") {
                writer.block("WindowGroup") {
                    writer.line("ContentView()")
                }
            }
        }
        writer.line()
        writer.block("struct ContentView: View") {
            writer.line("@Environment(\\.colorScheme) private var colorScheme")
            writer.line()
            writer.block("var body: some View") {
                val first = document.screens.firstOrNull()
                when {
                    first == null -> {
                        writer.line("Text(\"No screens\")")
                    }

                    first.root.kind == "Tabs" -> {
                        writer.line(SwiftNames.screenViewName(first.name) + "()")
                    }

                    document.screens.size > 1 -> {
                        writer.block("TabView") {
                            for (screen in document.screens) {
                                writer.line(SwiftNames.screenViewName(screen.name) + "()")
                                writer.block("tabItem") {
                                    writer.line(
                                        "Label(" + SwiftNames.stringLiteral(screen.name) +
                                            ", systemImage: \"square.grid.2x2\")",
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        writer.line(SwiftNames.screenViewName(first.name) + "()")
                    }
                }
                writer.line(".environment(\\.mtTheme, colorScheme == .dark ? .dark : .light)")
                writer.line(".tint(colorScheme == .dark ? ThemePalette.dark.primary : ThemePalette.light.primary)")
            }
        }
        if (ctx.options.includePreviews) {
            writer.line()
            writer.block("#Preview") {
                writer.line("ContentView()")
            }
        }
        return writer.toString()
    }

    /** Route enum and destination builder file. */
    public fun navigationFile(
        document: MtDocument,
        ctx: SwiftRenderContext,
    ): String {
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        writer.line()
        writer.block("enum Route: Hashable") {
            val seen = mutableSetOf<String>()
            for (screen in document.screens) {
                val caseName = SwiftNames.routeCase(screen.route, screen.name)
                if (seen.add(caseName)) writer.line("case $caseName")
            }
            if (seen.isEmpty()) writer.line("case home")
            writer.line()
            writer.block("var title: String") {
                writer.block("switch self") {
                    val seenTitles = mutableSetOf<String>()
                    for (screen in document.screens) {
                        val caseName = SwiftNames.routeCase(screen.route, screen.name)
                        if (seenTitles.add(caseName)) {
                            writer.line(
                                "case .$caseName: return " +
                                    SwiftNames.stringLiteral(screen.name),
                            )
                        }
                    }
                    if (seenTitles.isEmpty()) writer.line("case .home: return \"Home\"")
                }
            }
        }
        writer.line()
        writer.block("struct RouteDestination: View") {
            writer.line("let route: Route")
            writer.line()
            writer.block("var body: some View") {
                writer.block("switch route") {
                    val seen = mutableSetOf<String>()
                    for (screen in document.screens) {
                        val caseName = SwiftNames.routeCase(screen.route, screen.name)
                        if (seen.add(caseName)) {
                            writer.line(
                                "case .$caseName: " +
                                    SwiftNames.screenViewName(screen.name) + "()",
                            )
                        }
                    }
                    if (seen.isEmpty()) writer.line("case .home: Text(\"Home\")")
                }
            }
        }
        return writer.toString()
    }

    /**
     * Screen view file. The body renders first so state fields and actions
     * are known when the struct header is assembled; content wraps in a
     * NavigationStack bound to the model path unless the root is Tabs.
     */
    public fun screenFile(
        document: MtDocument,
        screen: MtScreen,
        ctx: SwiftRenderContext,
    ): ScreenOutput {
        ctx.beginScreen(screen)
        val bodyWriter = SwiftWriter()
        bodyWriter.indented {
            bodyWriter.indented {
                SwiftNodeRenderer.render(screen.root, ctx, bodyWriter)
            }
        }
        val collected = SwiftState.collected(ctx)
        val viewName = SwiftNames.screenViewName(screen.name)
        val modelName = SwiftNames.screenModelName(screen.name)
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        writer.line()
        writer.block("struct $viewName: View") {
            writer.line("@Environment(\\.mtTheme) private var theme")
            if (ctx.options.useObservableModel) {
                writer.line("@State private var model = $modelName()")
            } else {
                SwiftState.stateDeclarations(collected, writer)
            }
            writer.line()
            writer.block("var body: some View") {
                if (screen.root.kind == "Tabs") {
                    writer.raw(bodyWriter.toString().trimEnd())
                } else {
                    val pathBinding = if (ctx.options.useObservableModel) "\$model.path" else "\$path"
                    writer.block("NavigationStack(path: $pathBinding)") {
                        writer.raw(bodyWriter.toString().trimEnd())
                        writer.line(".navigationTitle(" + SwiftNames.stringLiteral(screen.name) + ")")
                        writer.block("navigationDestination(for: Route.self)") {
                            writer.line("route in")
                            writer.line("RouteDestination(route: route)")
                        }
                    }
                }
            }
            if (!ctx.options.useObservableModel) {
                SwiftState.actionStubs(collected, writer)
            }
        }
        if (ctx.options.includePreviews) {
            writer.line()
            writer.block("#Preview") {
                writer.line("$viewName()")
                writer.line(".environment(\\.mtTheme, ThemePalette.light)")
            }
        }
        return ScreenOutput(writer.toString(), collected)
    }

    /** True when a component needs a content closure parameter. */
    public fun componentNeedsContent(
        component: MtComponent,
        document: MtDocument,
    ): Boolean {
        fun hasSlot(node: MtNode): Boolean =
            node.slot == "content" || node.kind == "Slot" || node.children.any(::hasSlot)
        if (hasSlot(component.root)) return true

        fun instanceWithChildren(node: MtNode): Boolean {
            if (node.kind == "ComponentInstance" && node.children.isNotEmpty()) {
                val ref = node.textProp("component").ifEmpty { node.textProp("name") }
                if (ref == component.name || ref == component.id.value) return true
            }
            return node.children.any(::instanceWithChildren)
        }
        return document.screens.any { instanceWithChildren(it.root) } ||
            document.components.any { instanceWithChildren(it.root) }
    }

    /**
     * Components file: one view struct per component with typed stored
     * properties, @Binding for parameters controls write to, @State for
     * internal controls and an optional content closure.
     */
    public fun componentsFile(
        document: MtDocument,
        ctx: SwiftRenderContext,
    ): String {
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        for (component in document.components) {
            writer.line()
            ctx.beginComponent(component)
            val bodyWriter = SwiftWriter()
            bodyWriter.indented {
                bodyWriter.indented {
                    renderComponentRoot(component, ctx, bodyWriter)
                }
            }
            val collected = SwiftState.collected(ctx)
            val name = SwiftNames.componentName(component.name)
            val boundParams = SwiftState.boundParams(component)
            val needsContent = componentNeedsContent(component, document)
            val header =
                if (needsContent) {
                    "struct $name<Content: View>: View"
                } else {
                    "struct $name: View"
                }
            writer.block(header) {
                writer.line("@Environment(\\.mtTheme) private var theme")
                for (param in component.params) {
                    val paramName = SwiftNames.identifier(SwiftNames.camel(param.name, "value"))
                    val type = SwiftValues.swiftType(param.type)
                    val defaultExpr = SwiftValues.defaultExpr(param.type, param.default)
                    when {
                        SwiftNames.camel(param.name, "value") in boundParams -> {
                            writer.line("@Binding var $paramName: $type")
                        }

                        defaultExpr != null && !param.required -> {
                            writer.line("var $paramName: $type = $defaultExpr")
                        }

                        else -> {
                            writer.line("let $paramName: $type")
                        }
                    }
                }
                if (needsContent) {
                    writer.line("@ViewBuilder let content: () -> Content")
                }
                for (field in collected.fields) {
                    writer.line("@State private var ${field.name}: ${field.type} = ${field.defaultExpr}")
                }
                writer.line()
                writer.block("var body: some View") {
                    writer.raw(bodyWriter.toString().trimEnd())
                }
                SwiftState.actionStubs(collected, writer)
            }
            if (ctx.options.includePreviews) {
                writer.line()
                writer.block("#Preview") {
                    val previewArgs =
                        component.params
                            .filter {
                                (it.required && it.default == null) ||
                                    SwiftNames.camel(it.name, "value") in boundParams
                            }.joinToString(", ") { param ->
                                val value = SwiftValues.defaultExpr(param.type, null) ?: "\"\""
                                if (SwiftNames.camel(param.name, "value") in boundParams) {
                                    SwiftNames.camel(param.name, "value") + ": .constant($value)"
                                } else {
                                    SwiftNames.camel(param.name, "value") + ": $value"
                                }
                            }
                    if (needsContent) {
                        writer.block("$name($previewArgs)") {
                            writer.line("Text(\"Content\")")
                        }
                    } else {
                        writer.line("$name($previewArgs)")
                    }
                    writer.line(".environment(\\.mtTheme, ThemePalette.light)")
                }
            }
        }
        return writer.toString()
    }

    /** Component root with slot placeholders replaced by the content closure. */
    public fun renderComponentRoot(
        component: MtComponent,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        fun renderNode(node: MtNode) {
            if (node.slot == "content" || node.kind == "Slot") {
                writer.line("content()")
                return
            }
            if (node.children.any { it.slot == "content" || it.kind == "Slot" }) {
                val replaced =
                    node.copy(
                        children = node.children.filter { it.slot != "content" && it.kind != "Slot" },
                    )
                SwiftNodeRenderer.render(replaced, ctx, writer)
                writer.line("content()")
                return
            }
            SwiftNodeRenderer.render(node, ctx, writer)
        }
        renderNode(component.root)
    }

    /** JSON manifest describing files, screens, routes and losses. */
    public fun manifest(
        document: MtDocument,
        ctx: SwiftRenderContext,
        filePaths: List<String>,
        losses: List<String>,
    ): String {
        fun quoted(value: String): String =
            "\"" +
                value
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n") + "\""

        fun stringArray(values: List<String>): String = values.joinToString(",\n") { "    " + quoted(it) }
        val out = StringBuilder()
        out.append("{\n")
        out.append("  \"target\": \"SWIFTUI\",\n")
        out.append("  \"document\": ").append(quoted(document.name)).append(",\n")
        out.append("  \"schemaVersion\": ").append(document.schemaVersion).append(",\n")
        out.append("  \"deploymentTarget\": ").append(quoted(ctx.options.deploymentTarget)).append(",\n")
        out.append("  \"observableModel\": ").append(ctx.options.useObservableModel).append(",\n")
        out.append("  \"files\": [\n").append(stringArray(filePaths)).append("\n  ],\n")
        out.append("  \"screens\": [\n")
        val screens =
            document.screens.map { screen ->
                "    { \"name\": " + quoted(screen.name) +
                    ", \"view\": " + quoted(SwiftNames.screenViewName(screen.name)) +
                    ", \"route\": " + quoted(screen.route.trim('/')) + " }"
            }
        out.append(screens.joinToString(",\n")).append("\n  ],\n")
        out.append("  \"components\": [\n")
        out
            .append(stringArray(document.components.map { SwiftNames.componentName(it.name) }))
            .append("\n  ],\n")
        out.append("  \"losses\": [\n").append(stringArray(losses)).append("\n  ]\n")
        out.append("}\n")
        return out.toString()
    }
}
