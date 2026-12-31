package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Document resources for the HTML backend: string resources resolve text
 * references, colour resources become custom properties, font resources
 * become @font-face rules, image resources are listed for preloading, and
 * every resource is described in resources.json for host tooling.
 */
public object HtmlResources {
    /** Resource kinds the backend understands. */
    public val knownKinds: Set<String> =
        setOf(
            "string",
            "color",
            "image",
            "drawable",
            "asset",
            "font",
            "dimension",
            "bool",
            "integer",
        )

    /** Resources of one kind, in document order. */
    public fun ofKind(
        document: MtDocument,
        kind: String,
    ): List<MtResource> = document.resources.filter { it.kind == kind }

    /** String resource value by name, or null. */
    public fun stringValue(
        document: MtDocument,
        name: String,
    ): String? = document.resources.firstOrNull { it.kind == "string" && it.name == name }?.value

    /**
     * Resolves a text prop that references a string resource through a
     * resource prop or an @string prefix, returning the literal otherwise.
     */
    public fun resolveText(
        node: MtNode,
        document: MtDocument,
    ): String {
        val resourceName = HtmlValues.string(node, "resource")
        if (resourceName.isNotEmpty()) {
            stringValue(document, resourceName)?.let { return it }
        }
        val text = HtmlValues.string(node, "text")
        if (text.startsWith("@string/")) {
            stringValue(document, text.removePrefix("@string/"))?.let { return it }
        }
        return text
    }

    /** Custom property declarations from colour and dimension resources. */
    public fun resourceVariables(document: MtDocument): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (resource in document.resources) {
            when (resource.kind) {
                "color" -> {
                    val parsed = HtmlValues.parseHexColor(resource.value)
                    if (parsed != null) {
                        out[HtmlValues.tokenProperty("color-" + resource.name)] =
                            HtmlValues.argbToCss(parsed)
                    }
                }

                "dimension" -> {
                    val number =
                        resource.value
                            .trim()
                            .removeSuffix("dp")
                            .removeSuffix("px")
                            .toDoubleOrNull()
                    if (number != null) {
                        out[HtmlValues.tokenProperty(resource.name)] = HtmlValues.px(number)
                    }
                }
            }
        }
        return out
    }

    /**
     * @font-face rules from font resources. The resource value is the font
     * file URL and the name is the family; weight and style suffixes in the
     * name map to descriptors.
     */
    public fun fontFaceCss(document: MtDocument): String {
        val fonts = ofKind(document, "font")
        if (fonts.isEmpty()) return ""
        val out = StringBuilder()
        for (font in fonts) {
            val url = HtmlEscaping.safeUrl(font.value) ?: continue
            val family = HtmlTheme.sanitiseFontFamily(font.name) ?: continue
            val lower = font.name.lowercase()
            val weight =
                when {
                    lower.contains("bold") -> "700"
                    lower.contains("semibold") -> "600"
                    lower.contains("medium") -> "500"
                    lower.contains("light") -> "300"
                    else -> "400"
                }
            val style = if (lower.contains("italic")) "italic" else "normal"
            val format =
                when {
                    url.endsWith(".woff2") -> "woff2"
                    url.endsWith(".woff") -> "woff"
                    url.endsWith(".ttf") -> "truetype"
                    url.endsWith(".otf") -> "opentype"
                    else -> "woff2"
                }
            out.append("@font-face {\n")
            out.append("  font-family: \"").append(HtmlEscaping.cssString(family)).append("\";\n")
            out
                .append("  src: url(\"")
                .append(HtmlEscaping.cssString(url))
                .append("\") format(\"")
                .append(format)
                .append("\");\n")
            out.append("  font-weight: ").append(weight).append(";\n")
            out.append("  font-style: ").append(style).append(";\n")
            out.append("  font-display: swap;\n")
            out.append("}\n")
        }
        return out.toString()
    }

    /** Preload link attributes for image resources used above the fold. */
    public fun preloadImages(document: MtDocument): List<String> =
        document.resources
            .filter { it.kind in setOf("image", "drawable", "asset") }
            .mapNotNull { HtmlEscaping.safeUrl(it.value) }
            .distinct()

    /** Diagnostics for malformed resources. */
    public fun validate(
        document: MtDocument,
        ctx: HtmlRenderContext,
    ) {
        val seen = mutableSetOf<String>()
        for (resource in document.resources) {
            val key = resource.kind + ":" + resource.name
            if (!seen.add(key)) {
                ctx.diagnostic(
                    "html.duplicate-resource",
                    "warning",
                    "Resource '${resource.name}' of kind '${resource.kind}' is declared twice.",
                    resource.id,
                )
            }
            if (resource.kind !in knownKinds) {
                ctx.diagnostic(
                    "html.unknown-resource-kind",
                    "warning",
                    "Resource kind '${resource.kind}' is not understood by the HTML backend.",
                    resource.id,
                )
            }
            if (resource.kind == "color" && HtmlValues.parseHexColor(resource.value) == null) {
                ctx.diagnostic(
                    "html.invalid-resource-color",
                    "warning",
                    "Colour resource '${resource.name}' is not a hex colour.",
                    resource.id,
                )
            }
            if (resource.kind == "font" && HtmlEscaping.safeUrl(resource.value) == null) {
                ctx.diagnostic(
                    "html.unsafe-font-url",
                    "error",
                    "Font resource '${resource.name}' has an unsafe URL.",
                    resource.id,
                )
            }
        }
    }

    /** resources.json content describing every declared resource. */
    public fun resourcesJson(document: MtDocument): String {
        fun quoted(value: String): String = "\"" + HtmlEscaping.jsonString(value) + "\""
        val out = StringBuilder()
        out.append("{\n  \"resources\": [\n")
        val entries =
            document.resources.map { resource ->
                "    { \"kind\": " + quoted(resource.kind) +
                    ", \"name\": " + quoted(resource.name) +
                    ", \"value\": " + quoted(resource.value) + " }"
            }
        out.append(entries.joinToString(",\n"))
        if (entries.isNotEmpty()) out.append("\n")
        out.append("  ]\n}\n")
        return out.toString()
    }

    /** Value of a resource as an IR value for substitution contexts. */
    public fun asValue(resource: MtResource): MtValue =
        when (resource.kind) {
            "color" -> {
                HtmlValues
                    .parseHexColor(resource.value)
                    ?.let { MtValue.Color(it) } ?: MtValue.Text(resource.value)
            }

            "bool" -> {
                MtValue.Bool(resource.value.equals("true", ignoreCase = true))
            }

            "integer", "dimension" -> {
                resource.value
                    .trim()
                    .removeSuffix("dp")
                    .toDoubleOrNull()
                    ?.let { MtValue.Number(it) } ?: MtValue.Text(resource.value)
            }

            else -> {
                MtValue.Text(resource.value)
            }
        }
}
