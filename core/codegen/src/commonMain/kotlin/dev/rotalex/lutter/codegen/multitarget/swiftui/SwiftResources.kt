package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtResource

/**
 * Document resources for the SwiftUI backend: string resources become a
 * Localizable.xcstrings catalogue plus typed accessors, colour resources
 * join the theme palette contract, image resources are listed as asset
 * names, and every resource is described for host tooling.
 */
public object SwiftResources {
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

    /** Resolves a text prop referencing a string resource. */
    public fun resolveText(
        node: MtNode,
        document: MtDocument,
    ): String {
        val resourceName = SwiftValues.string(node, "resource")
        if (resourceName.isNotEmpty()) {
            stringValue(document, resourceName)?.let { return it }
        }
        val text = SwiftValues.string(node, "text")
        if (text.startsWith("@string/")) {
            stringValue(document, text.removePrefix("@string/"))?.let { return it }
        }
        return text
    }

    /** Localisation key for a string resource name. */
    public fun localizationKey(name: String): String = name.replace('_', '.').replace('-', '.').lowercase()

    /**
     * Localizable.xcstrings content for string resources, in the Xcode
     * string catalogue JSON shape with English source values.
     */
    public fun stringCatalog(document: MtDocument): String {
        fun quoted(value: String): String =
            "\"" +
                value
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n") + "\""
        val strings = ofKind(document, "string")
        val out = StringBuilder()
        out.append("{\n")
        out.append("  \"sourceLanguage\" : \"en\",\n")
        out.append("  \"strings\" : {\n")
        val entries =
            strings.map { resource ->
                val key = localizationKey(resource.name)
                "    " + quoted(key) + " : {\n" +
                    "      \"extractionState\" : \"manual\",\n" +
                    "      \"localizations\" : {\n" +
                    "        \"en\" : {\n" +
                    "          \"stringUnit\" : {\n" +
                    "            \"state\" : \"translated\",\n" +
                    "            \"value\" : " + quoted(resource.value) + "\n" +
                    "          }\n        }\n      }\n    }"
            }
        out.append(entries.joinToString(",\n"))
        if (entries.isNotEmpty()) out.append("\n")
        out.append("  },\n  \"version\" : \"1.0\"\n}\n")
        return out.toString()
    }

    /**
     * Typed accessors for string and colour resources as a Resources.swift
     * file, so generated and host code share one spelling.
     */
    public fun accessorsFile(document: MtDocument): String {
        val writer = SwiftWriter()
        writer.line("import SwiftUI")
        writer.line()
        writer.block("enum AppResources") {
            val strings = ofKind(document, "string")
            if (strings.isNotEmpty()) {
                writer.block("enum Strings") {
                    for (resource in strings) {
                        val name = SwiftNames.identifier(SwiftNames.camel(resource.name, "value"))
                        writer.line(
                            "static let $name = LocalizedStringKey(" +
                                SwiftNames.stringLiteral(localizationKey(resource.name)) + ")",
                        )
                    }
                }
            }
            val colors = ofKind(document, "color")
            if (colors.isNotEmpty()) {
                if (strings.isNotEmpty()) writer.line()
                writer.block("enum Colors") {
                    for (resource in colors) {
                        val name = SwiftNames.identifier(SwiftNames.camel(resource.name, "color"))
                        val parsed = SwiftValues.parseHexColor(resource.value)
                        val expr = if (parsed != null) SwiftValues.argbExpr(parsed) else "Color.primary"
                        writer.line("static let $name = $expr")
                    }
                }
            }
            val images =
                document.resources.filter {
                    it.kind in setOf("image", "drawable", "asset")
                }
            if (images.isNotEmpty()) {
                if (strings.isNotEmpty() || colors.isNotEmpty()) writer.line()
                writer.block("enum Images") {
                    for (resource in images) {
                        val name = SwiftNames.identifier(SwiftNames.camel(resource.name, "image"))
                        writer.line(
                            "static let $name = " + SwiftNames.stringLiteral(resource.name),
                        )
                    }
                }
            }
            if (strings.isEmpty() && colors.isEmpty() && images.isEmpty()) {
                writer.line("static let isEmpty = true")
            }
        }
        return writer.toString()
    }

    /** Diagnostics for malformed resources. */
    public fun validate(
        document: MtDocument,
        ctx: SwiftRenderContext,
    ) {
        val seen = mutableSetOf<String>()
        for (resource in document.resources) {
            val key = resource.kind + ":" + resource.name
            if (!seen.add(key)) {
                ctx.diagnostic(
                    "swiftui.duplicate-resource",
                    "warning",
                    "Resource '${resource.name}' of kind '${resource.kind}' is declared twice.",
                    resource.id,
                )
            }
            if (resource.kind !in knownKinds) {
                ctx.diagnostic(
                    "swiftui.unknown-resource-kind",
                    "warning",
                    "Resource kind '${resource.kind}' is not understood by the SwiftUI backend.",
                    resource.id,
                )
            }
            if (resource.kind == "color" && SwiftValues.parseHexColor(resource.value) == null) {
                ctx.diagnostic(
                    "swiftui.invalid-resource-color",
                    "warning",
                    "Colour resource '${resource.name}' is not a hex colour.",
                    resource.id,
                )
            }
        }
    }
}
