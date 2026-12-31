package dev.rotalex.lutter.codegen.multitarget.html

/**
 * Bundled inline SVG symbol set for the HTML backend. Icons render as
 * stroke paths on a 24 unit grid with currentColor so they inherit text
 * colour and scale with font size; aliases map common material names onto
 * the same glyphs.
 */
public object HtmlIcons {
    /** Stroke path data per icon name. */
    public val paths: Map<String, String> =
        linkedMapOf(
            "plus" to "M12 5v14M5 12h14",
            "minus" to "M5 12h14",
            "check" to "M4 12.5l5 5L20 6.5",
            "close" to "M6 6l12 12M18 6L6 18",
            "x" to "M6 6l12 12M18 6L6 18",
            "chevron-down" to "M6 9l6 6 6-6",
            "chevron-up" to "M6 15l6-6 6 6",
            "chevron-left" to "M15 6l-6 6 6 6",
            "chevron-right" to "M9 6l6 6-6 6",
            "arrow-left" to "M19 12H5M11 6l-6 6 6 6",
            "arrow-right" to "M5 12h14M13 6l6 6-6 6",
            "arrow-up" to "M12 19V5M6 11l6-6 6 6",
            "arrow-down" to "M12 5v14M6 13l6 6 6-6",
            "home" to "M3 11l9-8 9 8M5 10v10h5v-6h4v6h5V10",
            "search" to "M11 5a6 6 0 1 0 0 12 6 6 0 0 0 0-12zM15.5 15.5L21 21",
            "settings" to
                "M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6zM12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 " +
                "2.1M19.1 4.9L17 7M7 17l-2.1 2.1",
            "user" to "M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21c0-4 3.6-6 8-6s8 2 8 6",
            "users" to
                "M9 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zM2 20c0-3.3 3.1-5 7-5s7 1.7 7 5M16 4.5a3.5 3.5 0 " +
                "0 1 0 6.5M18.5 15.3c2 .7 3.5 2.2 3.5 4.7",
            "heart" to
                "M12 20.5C7 16.5 3 13.3 3 9.3 3 6.4 5.2 4 8 4c1.7 0 3.2.9 4 2.2C12.8 4.9 14.3 4 16 4c2.8 0 " +
                "5 2.4 5 5.3 0 4-4 7.2-9 11.2z",
            "star" to "M12 3l2.7 5.6 6.1.8-4.5 4.3 1.1 6.1L12 17l-5.4 2.8 1.1-6.1L3.2 9.4l6.1-.8z",
            "bell" to "M6 16v-5a6 6 0 1 1 12 0v5l1.5 3h-15zM10 21a2.2 2.2 0 0 0 4 0",
            "calendar" to "M4 6h16v14H4zM4 10h16M8 3v4M16 3v4",
            "clock" to "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7v5l3.5 2",
            "mail" to "M3 6h18v12H3zM3 7l9 6 9-6",
            "phone" to
                "M5 4h4l1.5 5L8 11a12 12 0 0 0 5 5l2-2.5 5 1.5v4a2 2 0 0 1-2.2 2A17 17 0 0 1 3 6.2 2 2 0 0 1 5 4z",
            "map-pin" to
                "M12 21s-7-5.5-7-11a7 7 0 0 1 14 0c0 5.5-7 11-7 11zM12 12.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z",
            "trash" to "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v6M14 11v6",
            "edit" to "M4 20h4L19.5 8.5a2.1 2.1 0 0 0-3-3L5 17zM13.5 6.5l3 3",
            "share" to "M12 3v13M7 8l5-5 5 5M5 13v8h14v-8",
            "download" to "M12 3v12M7 10l5 5 5-5M4 21h16",
            "upload" to "M12 15V3M7 8l5-5 5 5M4 21h16",
            "play" to "M7 4l13 8-13 8z",
            "pause" to "M7 4h4v16H7zM13 4h4v16h-4z",
            "menu" to "M4 7h16M4 12h16M4 17h16",
            "filter" to "M4 5h16l-6 7v5l-4 2v-7z",
            "info" to "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 11v6M12 7.5v.5",
            "warning" to "M12 3L2 20h20zM12 10v5M12 18v.5",
            "eye" to "M2 12s3.5-6.5 10-6.5S22 12 22 12s-3.5 6.5-10 6.5S2 12 2 12zM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z",
            "eye-off" to
                "M4 4l16 16M9.9 5.9A9.5 9.5 0 0 1 12 5.5c6.5 0 10 6.5 10 6.5a17 17 0 0 1-3 3.6M6.6 8A16.6 " +
                "16.6 0 0 0 2 12s3.5 6.5 10 6.5c1.2 0 2.3-.2 3.3-.6",
            "lock" to "M6 11h12v10H6zM9 11V8a3 3 0 0 1 6 0v3M12 15v3",
            "unlock" to "M6 11h12v10H6zM9 11V8a3 3 0 0 1 5.9-.7M12 15v3",
            "camera" to "M4 8h3l2-3h6l2 3h3v11H4zM12 16a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7z",
            "image" to "M4 5h16v14H4zM4 16l5-5 3 3 3-3 5 5M9 9.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3z",
            "folder" to "M3 7a2 2 0 0 1 2-2h4l2 3h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
            "file" to "M7 3h7l4 4v14H7zM14 3v4h4M10 12h5M10 16h5",
            "link" to "M10 14a4 4 0 0 0 6 0l3-3a4 4 0 1 0-6-6l-1.5 1.5M14 10a4 4 0 0 0-6 0l-3 3a4 4 0 1 0 6 6l1.5-1.5",
            "bookmark" to "M7 3h10v18l-5-4-5 4z",
            "tag" to "M3 3h8l10 10-8 8L3 11zM7.5 7.5v.5",
            "cart" to "M3 4h2l2.5 12h11L21 8H7M9 20.5v.5M17 20.5v.5",
            "credit-card" to "M3 6h18v12H3zM3 10h18M7 15h4",
            "wifi" to "M2.5 9a15 15 0 0 1 19 0M5.5 12.5a10 10 0 0 1 13 0M8.6 16a5 5 0 0 1 6.8 0M12 19.5v.5",
            "more-vertical" to "M12 5v.5M12 12v.5M12 19v.5",
            "more-horizontal" to "M5 12h.5M12 12h.5M19 12h.5",
            "refresh" to "M20 12a8 8 0 1 1-2.3-5.6M20 3v5h-5",
            "send" to "M21 3L10 14M21 3l-7 18-4-7-7-4z",
            "message" to "M4 5h16v11H9l-5 4z",
            "globe" to "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM3 12h18M12 3a14 14 0 0 1 0 18M12 3a14 14 0 0 0 0 18",
            "sun" to
                "M12 17a5 5 0 1 0 0-10 5 5 0 0 0 0 10zM12 2v2M12 20v2M2 12h2M20 12h2M4.9 4.9l1.4 1.4M17.7 " +
                "17.7l1.4 1.4M19.1 4.9l-1.4 1.4M6.3 17.7l-1.4 1.4",
            "moon" to "M20 14.5A8.5 8.5 0 1 1 9.5 4a7 7 0 0 0 10.5 10.5z",
            "music" to "M9 18V6l10-2v11M9 18a3 3 0 1 1-6 0 3 3 0 0 1 6 0zM19 15a3 3 0 1 1-6 0 3 3 0 0 1 6 0z",
            "video" to "M3 7h13v10H3zM16 11l5-3v8l-5-3",
            "mic" to "M12 15a3 3 0 0 0 3-3V6a3 3 0 1 0-6 0v6a3 3 0 0 0 3 3zM5 11a7 7 0 0 0 14 0M12 18v3",
            "location" to "M12 21s-7-5.5-7-11a7 7 0 0 1 14 0c0 5.5-7 11-7 11z",
            "grid" to "M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z",
            "list" to "M8 6h13M8 12h13M8 18h13M3.5 6v.5M3.5 12v.5M3.5 18v.5",
            "sort" to "M7 4v13M4 14l3 3 3-3M17 20V7M14 10l3-3 3 3",
            "external" to "M14 4h6v6M20 4L11 13M9 5H5a1 1 0 0 0-1 1v13a1 1 0 0 0 1 1h13a1 1 0 0 0 1-1v-4",
            "copy" to "M9 9h11v11H9zM5 15H4V4h11v1",
            "save" to "M5 3h11l3 3v15H5zM8 3v5h7V3M8 21v-7h8v7",
            "print" to "M7 8V3h10v5M7 17H4V8h16v9h-3M7 14h10v7H7z",
            "help" to "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM9.5 9.5A2.5 2.5 0 1 1 12 12.5V14M12 17.5v.5",
            "logout" to "M15 4h4v16h-4M11 8l-4 4 4 4M7 12h9",
            "login" to "M9 4H5v16h4M13 8l4 4-4 4M17 12H8",
            "thumbs-up" to
                "M7 11v9H4v-9zM7 11l4-7c1.5 0 2.5 1 2.5 2.5L13 10h6a2 2 0 0 1 2 2.4l-1.2 6A2 2 0 0 1 17.8 20H7",
            "flag" to "M5 21V4h11l-2 4 2 4H5",
            "shield" to "M12 3l7 3v6c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6zM9 12l2 2 4-4",
            "zap" to "M13 2L4 14h6l-1 8 9-12h-6z",
            "gift" to
                "M4 11h16v10H4zM3 7h18v4H3zM12 7v14M12 7a3 3 0 1 1 3-3c0 2-3 3-3 3zM12 7a3 3 0 1 0-3-3c0 2 3 3 3 3z",
            "wallet" to "M3 7a2 2 0 0 1 2-2h13v3M3 7v11a2 2 0 0 0 2 2h16v-9H5a2 2 0 0 1-2-2zM16.5 15.5v.5",
            "chart" to "M4 20V10M10 20V4M16 20v-8M21 20H3",
            "sliders" to "M5 7h9M18 7h1M5 12h3M12 12h7M5 17h11M20 17h-1M16 4.5v5M10 9.5v5M18 14.5v5",
        )

    /** Alias names resolving to a canonical icon. */
    public val aliases: Map<String, String> =
        linkedMapOf(
            "add" to "plus",
            "remove" to "minus",
            "done" to "check",
            "cancel" to "close",
            "back" to "arrow-left",
            "forward" to "arrow-right",
            "delete" to "trash",
            "person" to "user",
            "account" to "user",
            "favorite" to "heart",
            "notifications" to "bell",
            "email" to "mail",
            "call" to "phone",
            "place" to "map-pin",
            "photo" to "image",
            "more" to "more-vertical",
            "options" to "more-vertical",
            "share-ios" to "share",
            "shopping-cart" to "cart",
            "payment" to "credit-card",
            "dark-mode" to "moon",
            "light-mode" to "sun",
            "chat" to "message",
            "language" to "globe",
            "security" to "shield",
            "bolt" to "zap",
            "analytics" to "chart",
            "tune" to "sliders",
            "visibility" to "eye",
            "visibility-off" to "eye-off",
            "schedule" to "clock",
            "event" to "calendar",
            "attach" to "link",
        )

    /** Fallback glyph used for unknown icon names. */
    public const val FALLBACK: String = "help"

    /** Normalises an icon reference: kebab-case, no prefix or suffix noise. */
    public fun normalise(name: String): String {
        var result = HtmlEscaping.kebab(name.trim())
        result = result.removePrefix("icon-").removePrefix("ic-").removeSuffix("-icon")
        result = result.replace('_', '-')
        return result
    }

    /** Canonical icon name for a reference, or null when unknown. */
    public fun resolve(name: String): String? {
        val normalised = normalise(name)
        if (normalised in paths) return normalised
        aliases[normalised]?.let { return it }
        val compact = normalised.replace("-", "")
        return paths.keys.firstOrNull { it.replace("-", "") == compact }
            ?: aliases.entries.firstOrNull { it.key.replace("-", "") == compact }?.value
    }

    /** True when the icon reference resolves to a bundled glyph. */
    public fun has(name: String): Boolean = resolve(name) != null

    /** Every icon name the backend can render, canonical names only. */
    public fun names(): List<String> = paths.keys.toList()

    /**
     * Inline SVG markup for an icon. Decorative icons are hidden from
     * assistive technology; labelled icons expose role img and a title.
     */
    public fun svg(
        name: String,
        sizePx: Double = 24.0,
        label: String? = null,
        cssClass: String = "mt-icon-svg",
    ): String {
        val canonical = resolve(name) ?: FALLBACK
        val path = paths.getValue(canonical)
        val size = HtmlValues.formatNumber(sizePx)
        val a11y =
            if (label.isNullOrEmpty()) {
                "aria-hidden=\"true\" focusable=\"false\""
            } else {
                "role=\"img\" aria-label=\"" + HtmlEscaping.attr(label) + "\""
            }
        val title = if (label.isNullOrEmpty()) "" else "<title>" + HtmlEscaping.text(label) + "</title>"
        return "<svg class=\"" + cssClass + "\" width=\"" + size + "\" height=\"" + size +
            "\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" " +
            "stroke-linecap=\"round\" stroke-linejoin=\"round\" " + a11y + ">" + title +
            "<path d=\"" + path + "\"/></svg>"
    }

    /** Symbol sprite with every icon used by a document, for use elements. */
    public fun sprite(usedNames: Collection<String>): String {
        val canonical = usedNames.mapNotNull { resolve(it) }.distinct().sorted()
        if (canonical.isEmpty()) return ""
        val out = StringBuilder()
        out.append("<svg class=\"mt-icon-sprite\" aria-hidden=\"true\" focusable=\"false\">\n")
        for (name in canonical) {
            out
                .append("  <symbol id=\"mt-icon-")
                .append(name)
                .append("\" viewBox=\"0 0 24 24\"><path d=\"")
                .append(paths.getValue(name))
                .append("\"/></symbol>\n")
        }
        out.append("</svg>")
        return out.toString()
    }
}
