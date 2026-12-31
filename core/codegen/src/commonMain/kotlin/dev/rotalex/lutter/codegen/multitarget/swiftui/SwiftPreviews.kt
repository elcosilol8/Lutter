package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * Preview variants for generated screens: light and dark palettes,
 * accessibility Dynamic Type sizes and right-to-left layout, grouped in
 * one Previews.swift so designers can audit every screen at a glance.
 */
public object SwiftPreviews {
    /** Preview variant names emitted per screen. */
    public val variants: List<String> =
        listOf(
            "Light",
            "Dark",
            "Accessibility Type",
            "Right to Left",
        )

    /** Complete Previews.swift content for a document. */
    public fun previewsFile(
        document: MtDocument,
        ctx: SwiftRenderContext,
    ): String {
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        for (screen in document.screens) {
            val viewName = SwiftNames.screenViewName(screen.name)
            writer.line()
            writer.block("#Preview(\"" + screen.name + " - Light\")") {
                writer.line("$viewName()")
                writer.line(".environment(\\.mtTheme, ThemePalette.light)")
                writer.line(".preferredColorScheme(.light)")
            }
            writer.line()
            writer.block("#Preview(\"" + screen.name + " - Dark\")") {
                writer.line("$viewName()")
                writer.line(".environment(\\.mtTheme, ThemePalette.dark)")
                writer.line(".preferredColorScheme(.dark)")
            }
            writer.line()
            writer.block("#Preview(\"" + screen.name + " - Accessibility Type\")") {
                writer.line("$viewName()")
                writer.line(".environment(\\.mtTheme, ThemePalette.light)")
                writer.line(".dynamicTypeSize(.accessibility3)")
            }
            writer.line()
            writer.block("#Preview(\"" + screen.name + " - Right to Left\")") {
                writer.line("$viewName()")
                writer.line(".environment(\\.mtTheme, ThemePalette.light)")
                writer.line(".environment(\\.layoutDirection, .rightToLeft)")
            }
        }
        if (document.screens.isEmpty()) {
            writer.line()
            writer.block("#Preview(\"Empty\")") {
                writer.line("Text(\"No screens\")")
            }
        }
        return writer.toString()
    }
}
