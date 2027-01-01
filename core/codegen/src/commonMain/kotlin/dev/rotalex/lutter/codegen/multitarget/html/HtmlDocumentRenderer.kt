package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Whole-page assembly: doctype, head with viewport, theme colour and
 * stylesheet links, skip link, screen body, deferred script, plus the
 * index page linking every screen and the JSON manifest describing the
 * generated site, its actions, bindings and declared losses.
 */
public object HtmlDocumentRenderer {
    /** Complete HTML page for one screen. */
    public fun page(
        document: MtDocument,
        screen: MtScreen,
        ctx: HtmlRenderContext,
    ): String {
        ctx.beginPage(screen)
        val writer = HtmlWriter()
        writer.line("<!DOCTYPE html>")
        val htmlAttrs = htmlAttrs("lang" to ctx.options.lang)
        if (document.theme.dark) htmlAttrs["data-theme"] = "dark"
        writer.open("html", htmlAttrs)
        writeHead(document, screen.name, ctx, writer, screen)
        writer.open("body", htmlAttrs("class" to "mt-page"))
        writer.element(
            "a",
            htmlAttrs("class" to "mt-skip-link", "href" to "#main"),
            "Skip to content",
        )
        val usedIcons = collectUsedIcons(screen.root)
        if (usedIcons.isNotEmpty()) writer.raw(HtmlIcons.sprite(usedIcons))
        if (screen.root.kind == "Scaffold") {
            HtmlNodeRenderer.render(screen.root, ctx, writer)
        } else {
            writer.open("main", htmlAttrs("class" to "mt-main", "id" to "main"))
            HtmlNodeRenderer.render(screen.root, ctx, writer)
            writer.close("main")
        }
        if (ctx.options.includeScript) {
            val scriptAttrs =
                htmlAttrs(
                    "src" to ctx.options.basePath + "app.js",
                    "defer" to null,
                )
            writer.element("script", scriptAttrs, "")
        }
        writer.close("body")
        writer.close("html")
        return writer.toString()
    }

    /** Index page listing every screen with navigation links. */
    public fun indexPage(
        document: MtDocument,
        ctx: HtmlRenderContext,
    ): String {
        ctx.beginPage(null)
        val writer = HtmlWriter()
        writer.line("<!DOCTYPE html>")
        val htmlAttrs = htmlAttrs("lang" to ctx.options.lang)
        if (document.theme.dark) htmlAttrs["data-theme"] = "dark"
        writer.open("html", htmlAttrs)
        writeHead(document, document.name, ctx, writer)
        writer.open("body", htmlAttrs("class" to "mt-page"))
        writer.element(
            "a",
            htmlAttrs("class" to "mt-skip-link", "href" to "#main"),
            "Skip to content",
        )
        writer.open("header", htmlAttrs("class" to "mt-top-bar"))
        writer.element("h1", htmlAttrs("class" to "mt-top-bar__title"), document.name)
        val toggleAttrs =
            htmlAttrs(
                "class" to "mt-button mt-button--text",
                "type" to "button",
                "data-theme-toggle" to "",
                "aria-label" to "Toggle colour theme",
            )
        writer.open("button", toggleAttrs)
        writer.raw(HtmlIcons.svg("moon", 20.0))
        writer.close("button")
        writer.close("header")
        writer.open("main", htmlAttrs("class" to "mt-main", "id" to "main"))
        writer.open("nav", htmlAttrs("aria-label" to "Screens"))
        writer.open("ul", htmlAttrs("class" to "mt-list mt-list--divided"))
        for (screen in document.screens) {
            writer.open("li", htmlAttrs("class" to "mt-list__entry"))
            val linkAttrs =
                htmlAttrs(
                    "class" to "mt-list-item",
                    "href" to ctx.options.basePath + ctx.fileNameFor(screen),
                )
            writer.open("a", linkAttrs)
            writer.open("span", htmlAttrs("class" to "mt-list-item__text"))
            writer.element("span", htmlAttrs("class" to "mt-list-item__headline"), screen.name)
            val route = HtmlRenderContext.normaliseRoute(screen.route)
            if (route.isNotEmpty()) {
                writer.element("span", htmlAttrs("class" to "mt-list-item__supporting"), route)
            }
            writer.close("span")
            writer.raw(HtmlIcons.svg("chevron-right", 20.0))
            writer.close("a")
            writer.close("li")
        }
        writer.close("ul")
        writer.close("nav")
        writer.close("main")
        if (ctx.options.includeScript) {
            val scriptAttrs =
                htmlAttrs(
                    "src" to ctx.options.basePath + "app.js",
                    "defer" to null,
                )
            writer.element("script", scriptAttrs, "")
        }
        writer.close("body")
        writer.close("html")
        return writer.toString()
    }

    /** Head element shared by screen and index pages. */
    public fun writeHead(
        document: MtDocument,
        title: String,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
        screen: MtScreen? = null,
    ) {
        writer.open("head")
        writer.voidElement("meta", htmlAttrs("charset" to "utf-8"))
        writer.voidElement(
            "meta",
            htmlAttrs(
                "name" to "viewport",
                "content" to "width=device-width, initial-scale=1, viewport-fit=cover",
            ),
        )
        val fullTitle = title + ctx.options.titleSuffix
        writer.element("title", HtmlAttrs(), fullTitle)
        if (screen != null) {
            HtmlMeta.writeTags(document, screen, ctx, writer)
        }
        writer.voidElement(
            "meta",
            htmlAttrs(
                "name" to "theme-color",
                "content" to HtmlTheme.metaThemeColor(document, ctx.options),
            ),
        )
        writer.voidElement(
            "meta",
            htmlAttrs("name" to "color-scheme", "content" to "light dark"),
        )
        writer.voidElement(
            "link",
            htmlAttrs(
                "rel" to "stylesheet",
                "href" to ctx.options.basePath + "theme.css",
            ),
        )
        writer.voidElement(
            "link",
            htmlAttrs(
                "rel" to "stylesheet",
                "href" to ctx.options.basePath + "styles.css",
            ),
        )
        writer.close("head")
    }

    /** Stylesheet assembly: base, kinds, forms, responsive and print. */
    public fun stylesheet(ctx: HtmlRenderContext): String {
        val out = StringBuilder()
        out.append(HtmlCss.baseCss).append("\n\n")
        out.append(HtmlCss.kindCss).append("\n\n")
        out.append(HtmlCss.formCss).append("\n\n")
        out.append(HtmlUtilities.utilityCss).append("\n\n")
        out.append(HtmlResponsive.responsiveCss).append("\n")
        if (ctx.options.includePrintStyles) {
            out.append("\n").append(HtmlResponsive.printCss).append("\n")
        }
        return out.toString()
    }

    /** Icon names referenced anywhere in a subtree. */
    public fun collectUsedIcons(root: dev.rotalex.lutter.model.multitarget.MtNode): Set<String> {
        val icons = LinkedHashSet<String>()

        fun visit(node: dev.rotalex.lutter.model.multitarget.MtNode) {
            val icon = HtmlValues.string(node, "icon")
            if (icon.isNotEmpty()) icons += icon
            if (node.kind == "Icon") {
                val name = HtmlValues.firstString(node, "name", "src")
                if (name.isNotEmpty()) icons += name
            }
            node.children.forEach(::visit)
        }
        visit(root)
        return icons
    }

    /**
     * JSON manifest describing generated files, screens, actions, bindings,
     * diagnostics codes and declared losses for host tooling.
     */
    public fun manifest(
        document: MtDocument,
        ctx: HtmlRenderContext,
        filePaths: List<String>,
        losses: List<String>,
    ): String {
        val out = StringBuilder()

        fun quoted(value: String): String = "\"" + HtmlEscaping.jsonString(value) + "\""

        fun stringArray(
            values: List<String>,
            indent: String,
        ): String = values.joinToString(",\n") { indent + quoted(it) }
        out.append("{\n")
        out.append("  \"target\": \"HTML_CSS\",\n")
        out.append("  \"document\": ").append(quoted(document.name)).append(",\n")
        out.append("  \"schemaVersion\": ").append(document.schemaVersion).append(",\n")
        out.append("  \"theme\": ").append(quoted(document.theme.name)).append(",\n")
        out.append("  \"dark\": ").append(document.theme.dark).append(",\n")
        out.append("  \"files\": [\n")
        out.append(stringArray(filePaths, "    ")).append("\n  ],\n")
        out.append("  \"screens\": [\n")
        val screenEntries =
            document.screens.map { screen ->
                "    { \"name\": " + quoted(screen.name) +
                    ", \"route\": " + quoted(HtmlRenderContext.normaliseRoute(screen.route)) +
                    ", \"file\": " + quoted(ctx.fileNameFor(screen)) + " }"
            }
        out.append(screenEntries.joinToString(",\n")).append("\n  ],\n")
        out.append("  \"components\": [\n")
        out.append(stringArray(document.components.map { it.name }, "    ")).append("\n  ],\n")
        out.append("  \"actions\": [\n")
        out.append(stringArray(HtmlScript.actions(document), "    ")).append("\n  ],\n")
        out.append("  \"bindings\": [\n")
        out.append(stringArray(HtmlScript.bindings(document), "    ")).append("\n  ],\n")
        out.append("  \"losses\": [\n")
        out.append(stringArray(losses, "    ")).append("\n  ]\n")
        out.append("}\n")
        return out.toString()
    }
}
