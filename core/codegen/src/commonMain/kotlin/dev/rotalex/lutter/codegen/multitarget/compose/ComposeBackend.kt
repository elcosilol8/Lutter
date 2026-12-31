
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Compose Multiplatform backend.
 *
 * Generates Material 3 composables, theme, state, callbacks, navigation and
 * resources into a dedicated generated package. Existing hand written code is
 * never modified, so the backend can be adopted screen by screen.
 */
public class ComposeMpBackend(
    private val options: ComposeBackendOptions = ComposeBackendOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.COMPOSE_MP

    /**
     * Additive Compose Multiplatform backend entry point.
     *
     * Generates every Compose file for a document.
     */
    override fun generate(document: MtDocument): MtGenerationResult {
        val normalized = options.normalized()
        val analysis = analyzeComposeDocument(document, normalized)
        val files = mutableListOf<MtGeneratedFile>()
        if (normalized.generateTheme) {
            files.add(generateComposeThemeFile(document, normalized))
        }
        files.add(generateComposeResourcesFile(document, normalized))
        for (component in document.components) {
            files.add(generateComposeComponentFile(document, component, normalized))
        }
        for (screen in document.screens) {
            if (normalized.generateState) {
                files.add(generateComposeStateFile(document, screen, normalized))
            }
            files.add(generateComposeScreenFile(document, screen, normalized))
        }
        files.add(generateComposeAppFile(document, normalized))
        if (normalized.generateReadme) {
            files.add(generateComposeReadme(document, normalized, files, analysis))
        }
        return MtGenerationResult(
            target = target,
            files = files,
            diagnostics = analysis.diagnostics,
            losses = analysis.losses,
        )
    }
}

/** Integration readme describing generated files and declared losses. */
internal fun generateComposeReadme(
    document: MtDocument,
    options: ComposeBackendOptions,
    files: List<MtGeneratedFile>,
    analysis: ComposeAnalysis,
): MtGeneratedFile {
    val builder = StringBuilder()
    builder.appendLine("# Generated Compose Multiplatform code")
    builder.appendLine()
    builder.appendLine("Document: " + document.name + " (schema " + document.schemaVersion + ")")
    builder.appendLine("Package: " + options.packageName)
    builder.appendLine()
    builder.appendLine("## Integration")
    builder.appendLine()
    builder.appendLine("1. Copy the generated tree into a Compose Multiplatform module.")
    builder.appendLine("2. Add Material 3, Material icons and Navigation Compose dependencies.")
    builder.appendLine("3. Call " + options.appFunctionName + " from the platform entry point.")
    builder.appendLine("4. Wire each screen state and callbacks to a view model.")
    builder.appendLine("5. Provide drawable resources named in LutterDrawables.")
    builder.appendLine()
    builder.appendLine("Generation is additive: no existing file is modified.")
    builder.appendLine()
    builder.appendLine("## Files")
    builder.appendLine()
    for (file in files) builder.appendLine("- " + file.path)
    builder.appendLine()
    builder.appendLine("## Screens")
    builder.appendLine()
    if (document.screens.isEmpty()) builder.appendLine("- none")
    for (screen in document.screens) {
        builder.appendLine("- " + screen.name + " route " + composeScreenRoute(screen))
    }
    builder.appendLine()
    builder.appendLine("## Components")
    builder.appendLine()
    if (document.components.isEmpty()) builder.appendLine("- none")
    for (component in document.components) {
        builder.appendLine("- " + component.name + " with " + component.params.size + " parameters")
    }
    builder.appendLine()
    builder.appendLine("## Declared losses")
    builder.appendLine()
    if (analysis.losses.isEmpty()) builder.appendLine("- none")
    for (loss in analysis.losses) builder.appendLine("- $loss")
    builder.appendLine()
    builder.appendLine("## Diagnostics")
    builder.appendLine()
    if (analysis.diagnostics.isEmpty()) builder.appendLine("- none")
    for (diagnostic in analysis.diagnostics) {
        builder.appendLine("- [" + diagnostic.severity + "] " + diagnostic.code + ": " + diagnostic.message)
    }
    return MtGeneratedFile(
        options.packageDirectory() + "/README.md",
        builder.toString(),
    )
}
