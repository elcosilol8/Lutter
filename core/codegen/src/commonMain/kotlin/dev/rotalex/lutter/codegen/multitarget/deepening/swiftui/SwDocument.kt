package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen

/** Screen, component and app source assembly. */
public object SwDocument {
    /** View struct source for one screen. */
    public fun screenSource(
        screen: MtScreen,
        document: MtDocument,
        options: SwOptions,
    ): String {
        val ctx = SwContext(options, document)
        val body = SwDispatch.render(screen.root, ctx, 2)
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        lines += "struct " + SwNames.screenName(screen.name) + ": View {"
        for (decl in SwState.declsForTree(screen.root)) {
            lines += "    " + decl.render()
        }
        for (decl in ctx.stateDecls) {
            if (SwState.declsForTree(screen.root).none { it.name == decl.name }) {
                lines += "    " + decl.render()
            }
        }
        SwState.focusDecl(screen.root)?.let { lines += "    " + it.render() }
        for (env in SwState.environmentDecls(screen.root)) {
            lines += "    " + env
        }
        lines += ""
        lines += "    var body: some View {"
        lines += body
        lines += "    }"
        lines += "}"
        val preview =
            if (options.includePreviews) {
                "\n" + SwPreviews.screenPreview(screen, options) + "\n"
            } else {
                ""
            }
        return lines.joinToString("\n") + "\n" + preview
    }

    /** View struct source for one reusable component. */
    public fun componentSource(
        component: MtComponent,
        document: MtDocument,
        options: SwOptions,
    ): String {
        val ctx = SwContext(options, document)
        val body = SwDispatch.render(component.root, ctx, 2)
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        lines += "struct " + SwNames.componentName(component.name) + ": View {"
        for (param in component.params) {
            lines += "    " + SwTypeMap.parameterDecl(param, SwTypeMap.isTwoWay(param))
        }
        for (decl in SwState.declsForTree(component.root)) {
            lines += "    " + decl.render()
        }
        lines += ""
        lines += "    var body: some View {"
        lines += body
        lines += "    }"
        lines += "}"
        val preview =
            if (options.includePreviews) {
                "\n" + SwPreviews.componentPreview(component, options) + "\n"
            } else {
                ""
            }
        return lines.joinToString("\n") + "\n" + preview
    }

    /** App entry point source. */
    public fun appSource(
        document: MtDocument,
        options: SwOptions,
    ): String {
        val appName = SwNames.typeName(document.name, "Lutter") + "App"
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        lines += "@main"
        lines += "struct " + appName + ": App {"
        if (options.useObservableState) {
            lines += "    @State private var appState = LutterAppState()"
        } else {
            lines += "    @StateObject private var appState = LutterAppState()"
        }
        lines += ""
        lines += "    var body: some Scene {"
        lines += "        WindowGroup {"
        lines += "            LutterRootView()"
        if (options.useObservableState) {
            lines += "                .environment(appState)"
        } else {
            lines += "                .environmentObject(appState)"
        }
        lines += "        }"
        lines += "    }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Package manifest fragment declaring the deployment target. */
    public fun packageManifest(
        document: MtDocument,
        options: SwOptions,
    ): String {
        val name = SwNames.typeName(document.name, "Lutter")
        val lines = mutableListOf<String>()
        lines += "import PackageDescription"
        lines += ""
        lines += "let package = Package("
        lines += "    name: " + SwNames.stringLiteral(name) + ","
        lines += "    platforms: [.iOS(.v" + options.minimumDeployment.substringBefore('.') + ")],"
        lines += "    targets: [.target(name: " + SwNames.stringLiteral(name) + ")]"
        lines += ")"
        return lines.joinToString("\n") + "\n"
    }
}

/** Facade generating a complete deepened SwiftUI source set. */
public object SwBackendDeep {
    /** Generates app, root, theme, state, screens, components and losses. */
    public fun generate(
        document: MtDocument,
        options: SwOptions = SwOptions(),
    ): SwResult {
        val ctx = SwContext(options, document)
        val files = linkedMapOf<String, String>()
        files["LutterTheme.swift"] = SwTheme.themeSource(document)
        files["LutterAppState.swift"] = SwState.observableModel(document, options)
        files["LutterRootView.swift"] = SwNavigation.rootView(document, options)
        files[SwNames.typeName(document.name, "Lutter") + "App.swift"] =
            SwDocument.appSource(document, options)
        for (screen in document.screens) {
            files[SwNames.screenName(screen.name) + ".swift"] =
                SwDocument.screenSource(screen, document, options)
        }
        for (component in document.components) {
            files[SwNames.componentName(component.name) + ".swift"] =
                SwDocument.componentSource(component, document, options)
        }
        files["Package.swift"] = SwDocument.packageManifest(document, options)
        val losses =
            (SwLosses.forDocument(document) + ctx.losses)
                .distinctBy { it.code + "|" + it.kind + "|" + it.message }
        files["LOSSES.md"] = SwLosses.markdownReport(losses)
        val diagnostics = mutableListOf<String>()
        diagnostics += ctx.diagnostics
        for (screen in document.screens) diagnostics += SwA11y.auditTree(screen.root)
        return SwResult(files, losses, diagnostics.distinct())
    }

    /** Renders one node tree to a SwiftUI view expression. */
    public fun renderNode(
        node: MtNode,
        options: SwOptions = SwOptions(),
    ): String = SwDispatch.render(node, SwContext(options), 0)
}
