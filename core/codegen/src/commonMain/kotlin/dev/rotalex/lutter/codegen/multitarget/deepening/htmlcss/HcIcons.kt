package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Inline SVG icon sprite generation from icon names used in a document. */
public object HcIcons {
    /** Simple geometric path data for built-in icon glyphs. */
    public val glyphs: Map<String, String> =
        linkedMapOf(
            "home" to "M12 3l9 8h-3v9h-4v-6H10v6H6v-9H3z",
            "search" to
                "M15.5 14h-.79l-.28-.27a6.5 6.5 0 1 0-.7.7l.27.28v.79l5 4.99L20.49 19zm-6 0A4.5 4.5 0 1 1 " +
                "14 9.5 4.5 4.5 0 0 1 9.5 14z",
            "settings" to
                "M19.14 12.94a7.07 7.07 0 0 0 0-1.88l2.03-1.58-1.93-3.34-2.4 1a7.03 7.03 0 0 " +
                "0-1.63-.94L14.84 3H9.16l-.37 2.6a7.03 7.03 0 0 0-1.63.94l-2.4-1-1.93 3.34 2.03 " +
                "1.58a7.07 7.07 0 0 0 0 1.88l-2.03 1.58 1.93 3.34 2.4-1a7.03 7.03 0 0 0 1.63.94l.37 " +
                "2.6h5.68l.37-2.6a7.03 7.03 0 0 0 1.63-.94l2.4 1 1.93-3.34zM12 15.6A3.6 3.6 0 1 " +
                "1 15.6 12 3.6 3.6 0 0 1 12 15.6z",
            "person" to "M12 12a5 5 0 1 0-5-5 5 5 0 0 0 5 5zm0 2c-3.34 0-10 1.67-10 5v3h20v-3c0-3.33-6.66-5-10-5z",
            "favorite" to
                "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 " +
                "2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54z",
            "star" to "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z",
            "add" to "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6z",
            "plus" to "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6z",
            "close" to
                "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
            "check" to "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
            "arrowBack" to "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20z",
            "arrowForward" to "M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z",
            "menu" to "M3 18h18v-2H3zm0-5h18v-2H3zm0-7v2h18V6z",
            "edit" to
                "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75zM20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 " +
                "0-1.41 0l-1.83 1.83 3.75 3.75z",
            "delete" to "M6 19a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V7H6zM19 4h-3.5l-1-1h-5l-1 1H5v2h14z",
            "share" to
                "M18 16.08a2.92 2.92 0 0 0-1.96.77L8.91 12.7a3.27 3.27 0 0 0 0-1.39l7.12-4.11A2.99 2.99 0 1 " +
                "0 15 5c0 .24.04.48.09.69l-7.05 4.11a2.99 2.99 0 1 0 0 4.41l7.12 " +
                "4.16c-.05.21-.09.45-.09.7a2.92 2.92 0 1 0 2.92-2.99z",
            "calendar" to
                "M19 3h-1V1h-2v2H8V1H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 " +
                "0-2-2zm0 16H5V8h14zM5 6V5h14v1z",
            "info" to "M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2zm1 15h-2v-6h2zm0-8h-2V7h2z",
            "warning" to "M1 21h22L12 2zm12-3h-2v-2h2zm0-4h-2v-4h2z",
            "refresh" to
                "M17.65 6.35A7.95 7.95 0 0 0 12 4a8 8 0 1 0 7.73 10h-2.08A6 6 0 1 1 12 6c1.66 0 3.14.69 " +
                "4.22 1.78L13 11h7V4z",
            "play" to "M8 5v14l11-7z",
            "pause" to "M6 19h4V5H6zm8-14v14h4V5z",
            "send" to "M2.01 21L23 12 2.01 3 2 10l15 2-15 2z",
            "lock" to
                "M18 8h-1V6a5 5 0 0 0-10 0v2H6a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V10a2 2 0 0 " +
                "0-2-2zm-6 9a2 2 0 1 1 2-2 2 2 0 0 1-2 2zm3.1-9H8.9V6a3.1 3.1 0 0 1 6.2 0z",
            "visibility" to
                "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 " +
                "11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17a5 5 0 1 1 5-5 5 5 0 0 1-5 5zm0-8a3 3 0 1 0 3 3 3 " +
                "3 0 0 0-3-3z",
            "notifications" to
                "M12 22a2.5 2.5 0 0 0 2.5-2.5h-5A2.5 2.5 0 0 0 12 " +
                "22zm7-6v-5c0-3.07-1.63-5.64-4.5-6.32V4a2.5 2.5 0 0 0-5 0v.68C6.64 5.36 5 7.92 5 " +
                "11v5l-2 2v1h18v-1z",
            "shoppingCart" to
                "M7 18a2 2 0 1 0 2 2 2 2 0 0 0-2-2zm10 0a2 2 0 1 0 2 2 2 2 0 0 0-2-2zM7.16 14h9.69a2 2 0 0 " +
                "0 1.95-1.57L21.7 4H5.21L4.27 2H1v2h2l3.6 7.59-1.35 2.44A2 2 0 0 0 7 " +
                "17h12v-2H7.42a.25.25 0 0 1-.22-.37z",
        )

    /** Icon names referenced by a tree. */
    public fun usedIcons(root: MtNode): Set<String> {
        val out = sortedSetOf<String>()
        hcWalk(root) { node, _ ->
            for (prop in listOf("icon", "leadingIcon", "trailingIcon", "navigationIcon")) {
                val value = HcProps.text(node, prop)
                if (value.isNotBlank()) out += value
            }
        }
        return out
    }

    /** Icon names referenced by a whole document. */
    public fun usedIcons(document: MtDocument): Set<String> {
        val out = sortedSetOf<String>()
        for (screen in document.screens) out += usedIcons(screen.root)
        for (component in document.components) out += usedIcons(component.root)
        return out
    }

    /** SVG sprite markup with one symbol per used icon. */
    public fun sprite(document: MtDocument): String {
        val lines = mutableListOf<String>()
        lines += "<svg xmlns=\"http:" + "/" + "/www.w3.org/2000/svg\" style=\"display:none\">"
        for (icon in usedIcons(document)) {
            val path = glyphs[icon] ?: glyphs[HcNames.camel(icon)] ?: continue
            lines += "  <symbol id=\"icon-" + HcEscape.attr(HcNames.kebab(icon)) +
                "\" viewBox=\"0 0 24 24\">"
            lines += "    <path d=\"" + HcEscape.attr(path) + "\"></path>"
            lines += "  </symbol>"
        }
        lines += "</svg>"
        return lines.joinToString("\n") + "\n"
    }

    /** Icons without a built-in glyph, declared as losses by callers. */
    public fun missingGlyphs(document: MtDocument): List<String> =
        usedIcons(document).filter { it !in glyphs && HcNames.camel(it) !in glyphs }
}
