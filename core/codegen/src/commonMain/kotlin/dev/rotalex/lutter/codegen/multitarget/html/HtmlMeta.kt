package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Search and social metadata for generated pages: description, Open Graph
 * and Twitter card tags derived from screen props, canonical links from
 * routes, and robots directives for screens marked private.
 */
public object HtmlMeta {
    /** Description for a screen from root props or first text child. */
    public fun description(
        document: MtDocument,
        screen: MtScreen,
    ): String {
        val explicit = HtmlValues.firstString(screen.root, "description", "subtitle", "summary")
        if (explicit.isNotEmpty()) return truncate(explicit)

        fun findText(node: dev.rotalex.lutter.model.multitarget.MtNode): String {
            if (node.kind == "Text") {
                val text = HtmlValues.string(node, "text")
                if (text.length >= 24) return text
            }
            for (child in node.children) {
                val found = findText(child)
                if (found.isNotEmpty()) return found
            }
            return ""
        }
        val found = findText(screen.root)
        return if (found.isNotEmpty()) {
            truncate(found)
        } else {
            truncate(document.name + " - " + screen.name)
        }
    }

    /** Truncates a description to a search-friendly length on a word edge. */
    public fun truncate(
        text: String,
        maxLength: Int = 160,
    ): String {
        val clean = text.replace(Regex("\\s+"), " ").trim()
        if (clean.length <= maxLength) return clean
        val cut = clean.substring(0, maxLength)
        val lastSpace = cut.lastIndexOf(' ')
        return (if (lastSpace > 80) cut.substring(0, lastSpace) else cut).trim() + "..."
    }

    /** Social image URL for a screen from image props or resources. */
    public fun socialImage(
        document: MtDocument,
        screen: MtScreen,
    ): String? {
        val explicit = HtmlValues.firstString(screen.root, "ogImage", "socialImage", "image")
        if (explicit.isNotEmpty()) return HtmlEscaping.safeUrl(explicit)
        val resource =
            document.resources.firstOrNull {
                it.kind in setOf("image", "drawable", "asset") &&
                    it.name.lowercase().contains("og")
            }
        return resource?.value?.let { HtmlEscaping.safeUrl(it) }
    }

    /** Meta tags for a screen page, as name or property to content pairs. */
    public fun tags(
        document: MtDocument,
        screen: MtScreen,
        ctx: HtmlRenderContext,
    ): List<Pair<String, String>> {
        val description = description(document, screen)
        val title = screen.name + ctx.options.titleSuffix
        val tags = mutableListOf<Pair<String, String>>()
        tags += "description" to description
        tags += "og:title" to title
        tags += "og:description" to description
        tags += "og:type" to "website"
        tags += "og:site_name" to document.name
        tags += "og:locale" to ctx.options.lang.replace('-', '_')
        socialImage(document, screen)?.let { tags += "og:image" to it }
        tags += "twitter:card" to
            if (socialImage(document, screen) != null) {
                "summary_large_image"
            } else {
                "summary"
            }
        tags += "twitter:title" to title
        tags += "twitter:description" to description
        if (HtmlValues.bool(screen.root, "private") || HtmlValues.bool(screen.root, "noIndex")) {
            tags += "robots" to "noindex, nofollow"
        }
        return tags
    }

    /** Writes meta tags and the canonical link into a head writer. */
    public fun writeTags(
        document: MtDocument,
        screen: MtScreen,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        for ((name, content) in tags(document, screen, ctx)) {
            val attrName = if (name.startsWith("og:")) "property" else "name"
            writer.voidElement(
                "meta",
                htmlAttrs(attrName to name, "content" to content),
            )
        }
        val route = HtmlRenderContext.normaliseRoute(screen.route)
        if (route.isNotEmpty()) {
            writer.voidElement(
                "link",
                htmlAttrs(
                    "rel" to "canonical",
                    "href" to ctx.options.basePath + ctx.fileNameFor(screen),
                ),
            )
        }
    }

    /** sitemap.xml listing every public screen page. */
    public fun sitemap(
        document: MtDocument,
        ctx: HtmlRenderContext,
    ): String {
        val out = StringBuilder()
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        out.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n")
        for (screen in document.screens) {
            if (HtmlValues.bool(screen.root, "private") ||
                HtmlValues.bool(screen.root, "noIndex")
            ) {
                continue
            }
            out
                .append("  <url><loc>")
                .append(HtmlEscaping.text(ctx.options.basePath + ctx.fileNameFor(screen)))
                .append("</loc></url>\n")
        }
        out.append("</urlset>\n")
        return out.toString()
    }

    /** robots.txt pointing crawlers at the sitemap. */
    public fun robots(ctx: HtmlRenderContext): String =
        "User-agent: *\nAllow: /\nSitemap: " + ctx.options.basePath + "sitemap.xml\n"
}
