
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Android Views XML backend.
 *
 * Generates Material Components layouts, values resources, menus, a
 * navigation graph and Kotlin binding classes with state updates and event
 * wiring, so generated screens work without view binding code generation.
 */
public class AndroidXmlBackend(
    private val options: AndroidXmlBackendOptions = AndroidXmlBackendOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.ANDROID_XML

    /**
     * Android Views XML backend entry point.
     *
     * Generates every Android file for a document.
     */
    override fun generate(document: MtDocument): MtGenerationResult {
        val normalized = options.normalized()
        val analysis = analyzeAndroidDocument(document, normalized)
        val ctx = AndroidEmitContext(document, normalized)
        val files = mutableListOf<MtGeneratedFile>()
        val screenViews = linkedMapOf<String, List<AndroidViewRef>>()
        for (component in document.components) {
            ctx.beginLayout(component.name)
            ctx.rootPending = true
            val lines = emitAndroidNode(component.root, ctx, 0)
            files.add(
                MtGeneratedFile(
                    normalized.resourcePath(
                        "layout",
                        androidComponentLayoutName(component.name) + ".xml",
                    ),
                    androidXmlFile(lines),
                ),
            )
        }
        for (screen in document.screens) {
            ctx.beginLayout(screen.name)
            ctx.rootPending = true
            val lines = emitAndroidNode(screen.root, ctx, 0)
            screenViews[screen.id.value] = ctx.views.toList()
            files.add(
                MtGeneratedFile(
                    normalized.resourcePath(
                        "layout",
                        androidScreenLayoutName(screen.name) + ".xml",
                    ),
                    androidXmlFile(lines),
                ),
            )
            ctx.resources.strings.putIfAbsent(
                androidResourceName(screen.name, "screen") + "_title",
                screen.name,
            )
        }
        for (extra in ctx.extraFiles.values) {
            files.add(MtGeneratedFile(extra.path, extra.content))
        }
        files.add(generateAndroidColorsFile(document, normalized, ctx))
        if (document.theme.tokens.keys
                .any { androidIsDarkToken(it) }
        ) {
            files.add(generateAndroidColorsFile(document, normalized, ctx, night = true))
        }
        files.add(generateAndroidDimensFile(document, normalized, ctx))
        files.add(generateAndroidStringsFile(document, normalized, ctx))
        if (normalized.generateTheme) {
            files.add(generateAndroidThemesFile(document, normalized))
            files.add(generateAndroidThemesFile(document, normalized, night = true))
            files.add(generateAndroidStylesFile(document, normalized))
        }
        files.add(generateAndroidBadgeDrawable(normalized))
        files.add(generateAndroidPlaceholderDrawable(normalized))
        if (normalized.generateIconPlaceholders) {
            for (icon in ctx.resources.icons.sorted()) {
                files.add(generateAndroidIconDrawable(normalized, icon))
            }
        }
        files.addAll(generateAndroidFontFiles(document, normalized))
        for (screen in document.screens) {
            if (normalized.generateState) {
                files.add(generateAndroidStateFile(document, screen, normalized))
            }
            if (normalized.generateBinding) {
                files.add(
                    generateAndroidBindingFile(
                        document,
                        screen,
                        normalized,
                        screenViews[screen.id.value] ?: emptyList(),
                    ),
                )
            }
        }
        if (normalized.generateNavigation) {
            files.add(generateAndroidNavGraphFile(document, normalized))
            files.add(generateAndroidRoutesFile(document, normalized))
        }
        when (normalized.hostType) {
            AndroidHostType.SINGLE_ACTIVITY_FRAGMENTS -> {
                files.add(generateAndroidMainLayoutFile(normalized))
                files.add(generateAndroidMainActivityFile(document, normalized))
                for (screen in document.screens) {
                    files.add(generateAndroidFragmentFile(document, screen, normalized))
                }
            }

            AndroidHostType.ACTIVITY_PER_SCREEN -> {
                for (screen in document.screens) {
                    files.add(generateAndroidActivityFile(document, screen, normalized))
                }
            }

            AndroidHostType.LAYOUTS_ONLY -> {
                Unit
            }
        }
        if (normalized.generateReadme) {
            files.add(generateAndroidReadme(document, normalized, files, analysis))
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
internal fun generateAndroidReadme(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
    files: List<MtGeneratedFile>,
    analysis: AndroidAnalysis,
): MtGeneratedFile {
    val builder = StringBuilder()
    builder.appendLine("# Generated Android Views code")
    builder.appendLine()
    builder.appendLine("Document: " + document.name + " (schema " + document.schemaVersion + ")")
    builder.appendLine("Package: " + options.packageName)
    builder.appendLine("Minimum SDK: " + options.minSdk)
    builder.appendLine()
    builder.appendLine("## Integration")
    builder.appendLine()
    builder.appendLine("1. Copy res into the app module and Kotlin sources into the package.")
    builder.appendLine("2. Add Material Components, RecyclerView, CoordinatorLayout and Navigation.")
    builder.appendLine("3. Apply " + options.themeName + " to the application or activity.")
    builder.appendLine("4. Set MainActivity as the launcher activity, or inflate layouts directly.")
    builder.appendLine("5. Wire each binding listener and state to a view model.")
    builder.appendLine("6. Replace placeholder icon drawables with real artwork.")
    builder.appendLine()
    builder.appendLine("## Files")
    builder.appendLine()
    for (file in files) builder.appendLine("- " + file.path)
    builder.appendLine()
    builder.appendLine("## Screens")
    builder.appendLine()
    if (document.screens.isEmpty()) builder.appendLine("- none")
    for (screen in document.screens) {
        builder.appendLine(
            "- " + screen.name + " layout " + androidScreenLayoutName(screen.name) +
                " route " + androidScreenRoute(screen),
        )
    }
    builder.appendLine()
    builder.appendLine("## Components")
    builder.appendLine()
    if (document.components.isEmpty()) builder.appendLine("- none")
    for (component in document.components) {
        builder.appendLine(
            "- " + component.name + " layout " + androidComponentLayoutName(component.name),
        )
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
        builder.appendLine(
            "- [" + diagnostic.severity + "] " + diagnostic.code + ": " + diagnostic.message,
        )
    }
    return MtGeneratedFile(
        options.resourceRoot + "/README.md",
        builder.toString(),
    )
}
