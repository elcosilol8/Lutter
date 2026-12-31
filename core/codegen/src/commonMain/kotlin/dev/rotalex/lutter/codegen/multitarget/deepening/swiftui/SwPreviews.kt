package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen

/** Preview provider generation for screens and components. */
public object SwPreviews {
    /** Preview block for one screen view. */
    public fun screenPreview(
        screen: MtScreen,
        options: SwOptions,
    ): String {
        val viewName = SwNames.screenName(screen.name)
        val lines = mutableListOf<String>()
        lines += "#Preview(" + SwNames.stringLiteral(screen.name) + ") {"
        lines += "    " + viewName + "()"
        lines += "}"
        if (options.includeDarkPreview) {
            lines += ""
            lines += "#Preview(" + SwNames.stringLiteral(screen.name + " Dark") + ") {"
            lines += "    " + viewName + "()"
            lines += "        .preferredColorScheme(.dark)"
            lines += "}"
        }
        if (options.includeDynamicTypePreview) {
            lines += ""
            lines += "#Preview(" + SwNames.stringLiteral(screen.name + " Large Text") + ") {"
            lines += "    " + viewName + "()"
            lines += "        .dynamicTypeSize(.accessibility3)"
            lines += "}"
        }
        for (device in options.previewDevices) {
            lines += ""
            lines += "#Preview(" + SwNames.stringLiteral(screen.name + " " + device) + ") {"
            lines += "    " + viewName + "()"
            lines += "        .previewDevice(PreviewDevice(rawValue: " +
                SwNames.stringLiteral(device) + "))"
            lines += "}"
        }
        return lines.joinToString("\n")
    }

    /** Preview block for one component with sample arguments. */
    public fun componentPreview(
        component: dev.rotalex.lutter.model.multitarget.MtComponent,
        options: SwOptions,
    ): String {
        val viewName = SwNames.componentName(component.name)
        val args =
            component.params.joinToString(", ") { param ->
                SwTypeMap.argument(param, param.default)
            }
        val lines = mutableListOf<String>()
        lines += "#Preview(" + SwNames.stringLiteral(component.name) + ") {"
        lines += "    " + viewName + "(" + args + ")"
        lines += "        .padding()"
        lines += "}"
        if (options.includeDarkPreview) {
            lines += ""
            lines += "#Preview(" + SwNames.stringLiteral(component.name + " Dark") + ") {"
            lines += "    " + viewName + "(" + args + ")"
            lines += "        .padding()"
            lines += "        .preferredColorScheme(.dark)"
            lines += "        .background(Color.black)"
            lines += "}"
        }
        return lines.joinToString("\n")
    }

    /** All previews for a document as one source fragment. */
    public fun documentPreviews(
        document: MtDocument,
        options: SwOptions,
    ): String {
        if (!options.includePreviews) return ""
        val parts = mutableListOf<String>()
        for (screen in document.screens) parts += screenPreview(screen, options)
        for (component in document.components) parts += componentPreview(component, options)
        return parts.joinToString("\n\n")
    }

    /** Preview traits for a right-to-left layout check. */
    public fun rtlPreview(screen: MtScreen): String {
        val viewName = SwNames.screenName(screen.name)
        val lines = mutableListOf<String>()
        lines += "#Preview(" + SwNames.stringLiteral(screen.name + " RTL") + ") {"
        lines += "    " + viewName + "()"
        lines += "        .environment(\\.layoutDirection, .rightToLeft)"
        lines += "}"
        return lines.joinToString("\n")
    }
}
