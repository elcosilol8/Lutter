package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen

/** Navigation stack, tab and route generation. */
public object SwNavigation {
    /** Route enum case name for a screen. */
    public fun routeCase(screen: MtScreen): String = SwNames.valueName(screen.route.ifBlank { screen.name }, "home")

    /** Route enum source for every screen in a document. */
    public fun routeEnum(document: MtDocument): String {
        val lines = mutableListOf<String>()
        lines += "enum LutterRoute: Hashable {"
        for (screen in document.screens) {
            lines += "    case " + routeCase(screen)
        }
        if (document.screens.isEmpty()) lines += "    case home"
        lines += "}"
        return lines.joinToString("\n")
    }

    /** Navigation destination builder mapping routes to screens. */
    public fun destinationBuilder(
        document: MtDocument,
        indent: String,
    ): String {
        val lines = mutableListOf<String>()
        lines += indent + ".navigationDestination(for: LutterRoute.self) { route in"
        lines += indent + "    switch route {"
        for (screen in document.screens) {
            lines += indent + "    case ." + routeCase(screen) + ":"
            lines += indent + "        " + SwNames.screenName(screen.name) + "()"
        }
        if (document.screens.isEmpty()) {
            lines += indent + "    case .home:"
            lines += indent + "        EmptyView()"
        }
        lines += indent + "    }"
        lines += indent + "}"
        return lines.joinToString("\n")
    }

    /** NavigationLink expression for a route prop value. */
    public fun linkExpression(
        route: String,
        label: String,
    ): String {
        val caseName = SwNames.valueName(route, "home")
        return "NavigationLink(value: LutterRoute." + caseName + ") { " + label + " }"
    }

    /** Root view source choosing stack or tab presentation. */
    public fun rootView(
        document: MtDocument,
        options: SwOptions,
    ): String {
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        lines += routeEnum(document)
        lines += ""
        lines += "struct LutterRootView: View {"
        if (options.useNavigationStack) {
            lines += "    @State private var path: [LutterRoute] = []"
        }
        lines += ""
        lines += "    var body: some View {"
        val first = document.screens.firstOrNull()
        if (first == null) {
            lines += "        EmptyView()"
        } else if (options.useNavigationStack) {
            lines += "        NavigationStack(path: \$path) {"
            lines += "            " + SwNames.screenName(first.name) + "()"
            lines += destinationBuilder(document, "                ")
            lines += "        }"
        } else {
            lines += "        TabView {"
            for (screen in document.screens) {
                lines += "            " + SwNames.screenName(screen.name) + "()"
                lines += "                .tabItem {"
                lines += "                    Label(" + SwNames.stringLiteral(screen.name) +
                    ", systemImage: \"house\")"
                lines += "                }"
            }
            lines += "        }"
        }
        lines += "    }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Toolbar modifiers for a top bar node. */
    public fun toolbarModifiers(node: MtNode): List<SwModifier> {
        val out = mutableListOf<SwModifier>()
        val title = SwProps.text(node, "title")
        if (title.isNotBlank()) {
            out +=
                SwModifier(
                    "navigationTitle",
                    SwNames.stringLiteral(title),
                    SwModifiers.Rank.INTERACTION,
                )
        }
        val displayMode =
            when (SwProps.text(node, "variant")) {
                "large" -> ".large"
                "medium" -> ".inline"
                else -> ".automatic"
            }
        out +=
            SwModifier(
                "navigationBarTitleDisplayMode",
                displayMode,
                SwModifiers.Rank.INTERACTION,
            )
        if (SwProps.bool(node, "elevated")) {
            out +=
                SwModifier(
                    "toolbarBackground",
                    ".visible, for: .navigationBar",
                    SwModifiers.Rank.PAINT,
                )
        }
        return out
    }

    /** True when a tree contains navigable nodes. */
    public fun hasNavigation(root: MtNode): Boolean {
        var found = false
        swWalk(root) { node, _ ->
            if (SwProps.text(node, "route").isNotBlank()) found = true
            if (node.kind in setOf("Scaffold", "TopBar", "BottomBar", "Tabs")) found = true
        }
        return found
    }

    /** Routes referenced by a tree but not declared as screens. */
    public fun danglingRoutes(document: MtDocument): List<String> {
        val declared = document.screens.map { routeCase(it) }.toSet()
        val referenced = mutableSetOf<String>()
        for (screen in document.screens) {
            swWalk(screen.root) { node, _ ->
                val route = SwProps.text(node, "route")
                if (route.isNotBlank()) referenced += SwNames.valueName(route, "home")
            }
        }
        return (referenced - declared).sorted()
    }
}
