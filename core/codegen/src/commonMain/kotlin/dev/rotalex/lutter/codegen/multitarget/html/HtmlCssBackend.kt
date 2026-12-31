package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * HTML and CSS backend (registry number 36). Generates one semantic HTML
 * page per screen plus an index page, theme.css with custom properties for
 * light and dark palettes, styles.css with flex and grid layout, responsive
 * breakpoints and accessibility adaptations, app.js wiring actions,
 * bindings, tabs and dialogs, and a JSON manifest. Fidelity losses are
 * declared in the result instead of silently dropped.
 */
public class HtmlCssBackend(
    private val options: HtmlOptions = HtmlOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.HTML_CSS

    /** Generates the complete static site for a document. */
    override fun generate(document: MtDocument): MtGenerationResult {
        val ctx = HtmlRenderContext(document, options)
        val validation = HtmlDiagnostics.validate(document, ctx)
        ctx.diagnostics += validation
        HtmlResources.validate(document, ctx)
        val losses = LinkedHashSet(HtmlDiagnostics.lossesFor(document))
        val files = mutableListOf<MtGeneratedFile>()
        val themeCss = StringBuilder(HtmlTheme.themeCss(document, options))
        val resourceVars = HtmlResources.resourceVariables(document)
        if (resourceVars.isNotEmpty()) {
            themeCss.append("\n:root {\n")
            themeCss.append(HtmlTheme.declarationBlock(resourceVars)).append("\n}\n")
        }
        val fontFace = HtmlResources.fontFaceCss(document)
        if (fontFace.isNotEmpty()) themeCss.append("\n").append(fontFace)
        files += MtGeneratedFile("theme.css", themeCss.toString())
        files += MtGeneratedFile("styles.css", HtmlDocumentRenderer.stylesheet(ctx))
        if (options.includeScript) {
            files += MtGeneratedFile("app.js", HtmlScript.script(document))
        }
        val usedFileNames = mutableSetOf<String>()
        for (screen in document.screens) {
            var fileName = ctx.fileNameFor(screen)
            if (!usedFileNames.add(fileName)) {
                var counter = 2
                var candidate = fileName.removeSuffix(".html") + "-" + counter + ".html"
                while (!usedFileNames.add(candidate)) {
                    counter++
                    candidate = fileName.removeSuffix(".html") + "-" + counter + ".html"
                }
                fileName = candidate
            }
            files += MtGeneratedFile(fileName, HtmlDocumentRenderer.page(document, screen, ctx))
        }
        files += MtGeneratedFile("index.html", HtmlDocumentRenderer.indexPage(document, ctx))
        files += MtGeneratedFile("sitemap.xml", HtmlMeta.sitemap(document, ctx))
        files += MtGeneratedFile("robots.txt", HtmlMeta.robots(ctx))
        if (document.resources.isNotEmpty()) {
            files += MtGeneratedFile("resources.json", HtmlResources.resourcesJson(document))
        }
        losses += ctx.losses
        val readmePaths = files.map { it.path } + listOf("README.md", "manifest.json")
        files +=
            MtGeneratedFile(
                "README.md",
                HtmlReadme.readme(document, readmePaths, losses.toList()),
            )
        if (options.includeManifest) {
            val paths = files.map { it.path } + "manifest.json"
            files +=
                MtGeneratedFile(
                    "manifest.json",
                    HtmlDocumentRenderer.manifest(document, ctx, paths, losses.toList()),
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
        public fun generate(document: MtDocument): MtGenerationResult = HtmlCssBackend().generate(document)
    }
}

/** Top-level convenience for callers that prefer a function. */
public fun generateHtmlCss(
    document: MtDocument,
    options: HtmlOptions = HtmlOptions(),
): MtGenerationResult = HtmlCssBackend(options).generate(document)
