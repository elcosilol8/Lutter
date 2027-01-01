package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Adaptive layout generation for size classes and Dynamic Type. */
public object SwAdaptive {
    /** ViewThatFits wrapper choosing row or column by available width. */
    public fun viewThatFits(
        node: MtNode,
        ctx: SwContext,
        indent: Int,
    ): String {
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "ViewThatFits(in: .horizontal) {"
        lines += ctx.indent(indent + 1) + "HStack(spacing: 16) {"
        val rowChildren = SwRender.children(node, ctx, indent + 2)
        lines +=
            if (rowChildren.isBlank()) {
                ctx.indent(indent + 2) + "EmptyView()"
            } else {
                rowChildren
            }
        lines += ctx.indent(indent + 1) + "}"
        lines += ctx.indent(indent + 1) + "VStack(alignment: .leading, spacing: 12) {"
        val columnChildren = SwRender.children(node, ctx, indent + 2)
        lines +=
            if (columnChildren.isBlank()) {
                ctx.indent(indent + 2) + "EmptyView()"
            } else {
                columnChildren
            }
        lines += ctx.indent(indent + 1) + "}"
        lines += ctx.indent(indent) + "}"
        return lines.joinToString("\n")
    }

    /** Size-class conditional wrapper for compact and regular layouts. */
    public fun sizeClassWrapper(
        compact: String,
        regular: String,
        ctx: SwContext,
        indent: Int,
    ): String {
        val lines = mutableListOf<String>()
        lines += ctx.indent(indent) + "if horizontalSizeClass == .compact {"
        lines += compact
        lines += ctx.indent(indent) + "} else {"
        lines += regular
        lines += ctx.indent(indent) + "}"
        return lines.joinToString("\n")
    }

    /** NavigationSplitView source for a document with a drawer scaffold. */
    public fun splitView(
        document: MtDocument,
        options: SwOptions,
    ): String {
        val lines = mutableListOf<String>()
        lines += "import SwiftUI"
        lines += ""
        lines += "struct LutterSplitView: View {"
        lines += "    @State private var selection: LutterRoute?"
        lines += ""
        lines += "    var body: some View {"
        lines += "        NavigationSplitView {"
        lines += "            List(selection: \$selection) {"
        for (screen in document.screens) {
            lines += "                NavigationLink(value: LutterRoute." +
                SwNavigation.routeCase(screen) + ") {"
            lines += "                    Label(" + SwNames.stringLiteral(screen.name) +
                ", systemImage: \"house\")"
            lines += "                }"
        }
        lines += "            }"
        lines += "            .navigationTitle(" + SwNames.stringLiteral(document.name) + ")"
        lines += "        } detail: {"
        lines += "            if let selection {"
        lines += "                switch selection {"
        for (screen in document.screens) {
            lines += "                case ." + SwNavigation.routeCase(screen) + ":"
            lines += "                    " + SwNames.screenName(screen.name) + "()"
        }
        if (document.screens.isEmpty()) {
            lines += "                default:"
            lines += "                    EmptyView()"
        }
        lines += "                }"
        lines += "            } else {"
        lines += "                ContentUnavailableView(\"Select a screen\", systemImage: \"sidebar.left\")"
        lines += "            }"
        lines += "        }"
        lines += "    }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Dynamic Type scaling modifier for fixed-size text nodes. */
    public fun dynamicTypeModifier(node: MtNode): SwModifier? {
        val size = SwProps.num(node, "fontSize", 0.0)
        if (size <= 0.0) return null
        return SwModifier(
            "dynamicTypeSize",
            "...DynamicTypeSize.accessibility2",
            SwModifiers.Rank.PAINT,
        )
    }

    /** Safe area inset modifiers for bars and floating actions. */
    public fun safeAreaModifiers(node: MtNode): List<SwModifier> {
        val out = mutableListOf<SwModifier>()
        if (node.kind == "BottomBar") {
            out +=
                SwModifier(
                    "safeAreaInset",
                    "edge: .bottom",
                    SwModifiers.Rank.FRAME,
                )
        }
        if (node.kind == "Fab") {
            out +=
                SwModifier(
                    "safeAreaPadding",
                    ".bottom, 16",
                    SwModifiers.Rank.PADDING,
                )
        }
        if (SwProps.bool(node, "ignoreSafeArea")) {
            out += SwModifier("ignoresSafeArea", "", SwModifiers.Rank.FRAME)
        }
        return out
    }
}
