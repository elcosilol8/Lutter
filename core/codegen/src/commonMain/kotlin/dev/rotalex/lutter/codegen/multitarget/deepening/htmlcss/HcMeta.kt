package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen

/** SEO, social sharing and structured data metadata generation. */
public object HcMeta {
    /** Open Graph and Twitter card meta tags for a screen. */
    public fun socialMeta(
        document: MtDocument,
        screen: MtScreen,
        baseUrl: String = "",
    ): String {
        val title = screen.name.ifBlank { document.name }
        val url = baseUrl + HcNames.pageFile(screen.name, screen.route)
        val lines = mutableListOf<String>()
        lines += "<meta property=\"og:type\" content=\"website\">"
        lines += "<meta property=\"og:title\" content=\"" + HcEscape.attr(title) + "\">"
        lines += "<meta property=\"og:site_name\" content=\"" +
            HcEscape.attr(document.name) + "\">"
        lines += "<meta property=\"og:url\" content=\"" + HcEscape.attr(url) + "\">"
        lines += "<meta name=\"twitter:card\" content=\"summary\">"
        lines += "<meta name=\"twitter:title\" content=\"" + HcEscape.attr(title) + "\">"
        lines += "<link rel=\"canonical\" href=\"" + HcEscape.attr(url) + "\">"
        return lines.joinToString("\n")
    }

    /** JSON-LD structured data for a document as a web site. */
    public fun jsonLd(
        document: MtDocument,
        baseUrl: String = "",
    ): String {
        val lines = mutableListOf<String>()
        lines += "<script type=\"application/ld+json\">"
        lines += "{"
        lines += "  \"@context\": \"https:" + "/" + "/schema.org\","
        lines += "  \"@type\": \"WebSite\","
        lines += "  \"name\": \"" + HcEscape.jsString(document.name) + "\","
        lines += "  \"url\": \"" + HcEscape.jsString(baseUrl) + "\","
        lines += "  \"hasPart\": ["
        val parts =
            document.screens.map { screen ->
                "    { \"@type\": \"WebPage\", \"name\": \"" +
                    HcEscape.jsString(screen.name) + "\", \"url\": \"" +
                    HcEscape.jsString(baseUrl + HcNames.pageFile(screen.name, screen.route)) + "\" }"
            }
        lines += parts.joinToString(",\n")
        lines += "  ]"
        lines += "}"
        lines += "</script>"
        return lines.joinToString("\n") + "\n"
    }

    /** Breadcrumb navigation markup for a nested route. */
    public fun breadcrumbs(
        screen: MtScreen,
        options: HcOptions,
    ): String {
        val segments =
            screen.route
                .trim('/')
                .split('/')
                .filter { it.isNotBlank() }
        if (segments.size <= 1) return ""
        val lines = mutableListOf<String>()
        lines += "<nav aria-label=\"Breadcrumb\" class=\"" + options.classPrefix + "-breadcrumbs\">"
        lines += "  <ol>"
        var path = ""
        for ((index, segment) in segments.withIndex()) {
            path += segment
            val isLast = index == segments.lastIndex
            val label = HcEscape.text(segment.replace('-', ' '))
            if (isLast) {
                lines += "    <li aria-current=\"page\">" + label + "</li>"
            } else {
                lines += "    <li><a href=\"" + HcEscape.attr(path + ".html") + "\">" +
                    label + "</a></li>"
            }
            path += "/"
        }
        lines += "  </ol>"
        lines += "</nav>"
        return lines.joinToString("\n") + "\n"
    }

    /** Preload and preconnect resource hints. */
    public fun resourceHints(document: MtDocument): String {
        val lines = mutableListOf<String>()
        lines += "<link rel=\"preload\" href=\"styles.css\" as=\"style\">"
        lines += "<link rel=\"preload\" href=\"theme.css\" as=\"style\">"
        val imageResources = document.resources.filter { it.kind == "image" }
        for (resource in imageResources.take(3)) {
            lines += "<link rel=\"preload\" href=\"" + HcEscape.attr(resource.value) +
                "\" as=\"image\">"
        }
        return lines.joinToString("\n") + "\n"
    }

    /** Favicon link tags using an inline SVG data URI. */
    public fun favicon(document: MtDocument): String {
        val initial =
            document.name
                .trim()
                .firstOrNull()
                ?.uppercase() ?: "L"
        val svg =
            "<svg xmlns='http:" + "/" + "/www.w3.org/2000/svg' viewBox='0 0 64 64'>" +
                "<rect width='64' height='64' rx='14' fill='#6750a4'/>" +
                "<text x='32' y='42' font-size='32' text-anchor='middle' fill='#ffffff'>" +
                HcEscape.text(initial) + "</text></svg>"
        val encoded = HcEscape.urlSegment(svg)
        return "<link rel=\"icon\" href=\"data:image/svg+xml," + encoded + "\">\n"
    }
}
