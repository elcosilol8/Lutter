package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * SwiftUI backend (registry number 37). Generates an @main app, theme
 * palette with light and dark values in the environment, shared styles, a
 * Route enum with NavigationStack destinations, one view per screen backed
 * by an @Observable model holding control state and action stubs, component
 * views with typed parameters, and a JSON manifest. Fidelity losses are
 * declared in the result.
 */
public class SwiftUiBackend(
    private val options: SwiftUiOptions = SwiftUiOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.SWIFTUI

    /** Generates the complete SwiftUI source set for a document. */
    override fun generate(document: MtDocument): MtGenerationResult {
        val ctx = SwiftRenderContext(document, options)
        ctx.diagnostics += SwiftDiagnostics.validate(document, ctx)
        for (token in SwiftTheme.undefinedTokens(document)) {
            ctx.diagnostic(
                "swiftui.undefined-token",
                "warning",
                "Theme token '$token' has no palette member; the generated reference will not resolve.",
            )
        }
        SwiftResources.validate(document, ctx)
        val losses = LinkedHashSet(SwiftDiagnostics.lossesFor(document))
        val files = mutableListOf<MtGeneratedFile>()
        val appName =
            options.appName?.let { SwiftNames.pascal(it, "App") }
                ?: SwiftNames.appName(document.name)
        files += MtGeneratedFile("$appName.swift", SwiftDocumentRenderer.appFile(document, ctx))
        files += MtGeneratedFile("Theme.swift", SwiftTheme.themeFile(document))
        files += MtGeneratedFile("Styles.swift", SwiftStyles.stylesFile + "\n")
        files += MtGeneratedFile("Navigation.swift", SwiftDocumentRenderer.navigationFile(document, ctx))
        if (document.components.isNotEmpty()) {
            files +=
                MtGeneratedFile(
                    "Components.swift",
                    SwiftDocumentRenderer.componentsFile(document, ctx),
                )
        }
        for (screen in document.screens) {
            val output = SwiftDocumentRenderer.screenFile(document, screen, ctx)
            val viewName = SwiftNames.screenViewName(screen.name)
            files += MtGeneratedFile("$viewName.swift", output.viewSource)
            if (options.useObservableModel) {
                val modelName = SwiftNames.screenModelName(screen.name)
                files +=
                    MtGeneratedFile(
                        "$modelName.swift",
                        SwiftState.modelFile(screen, output.collected, ctx),
                    )
            }
        }
        if (options.includePreviews) {
            files +=
                MtGeneratedFile(
                    "Previews.swift",
                    SwiftPreviews.previewsFile(document, ctx),
                )
        }
        if (document.resources.isNotEmpty()) {
            files += MtGeneratedFile("Resources.swift", SwiftResources.accessorsFile(document))
            if (SwiftResources.ofKind(document, "string").isNotEmpty()) {
                files +=
                    MtGeneratedFile(
                        "Localizable.xcstrings",
                        SwiftResources.stringCatalog(document),
                    )
            }
        }
        losses += ctx.losses
        val readmePaths = files.map { it.path } + listOf("README.md", "manifest.json")
        files +=
            MtGeneratedFile(
                "README.md",
                SwiftReadme.readme(document, readmePaths, losses.toList(), options),
            )
        if (options.includeManifest) {
            val paths = files.map { it.path } + "manifest.json"
            files +=
                MtGeneratedFile(
                    "manifest.json",
                    SwiftDocumentRenderer.manifest(document, ctx, paths, losses.toList()),
                )
        }
        return MtGenerationResult(
            target = target,
            files = files,
            diagnostics = ctx.diagnostics.distinct(),
            losses = losses.toList(),
        )
    }

    public companion object {
        /** Convenience entry point with default options. */
        public fun generate(document: MtDocument): MtGenerationResult = SwiftUiBackend().generate(document)
    }
}

/** Top-level convenience for callers that prefer a function. */
public fun generateSwiftUi(
    document: MtDocument,
    options: SwiftUiOptions = SwiftUiOptions(),
): MtGenerationResult = SwiftUiBackend(options).generate(document)
