
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * String, drawable and font resource generation for Compose Multiplatform.
 *
 * One extracted string resource ready for generation.
 */
internal data class ComposeStringResource(
    val property: String,
    val text: String,
    val origin: String,
)

/**
 * Collects every extracted string literal and declared string resource.
 *
 * Extraction mirrors the naming used by the value translator, so references
 * emitted inside screens always resolve to a property declared here.
 */
internal fun collectComposeStrings(document: MtDocument): List<ComposeStringResource> {
    val byProperty = linkedMapOf<String, ComposeStringResource>()

    fun visit(node: MtNode) {
        for (prop in node.props) {
            val value = prop.value
            if (value is MtValue.Text &&
                value.value.isNotBlank() &&
                prop.name != "route" &&
                prop.name in composeExtractableStringProps
            ) {
                val property = composeStringResourceName(node, prop.name, value.value)
                byProperty.putIfAbsent(
                    property,
                    ComposeStringResource(property, value.value, node.id.value + "." + prop.name),
                )
            }
        }
        for (child in node.children) visit(child)
    }
    for (screen in document.screens) visit(screen.root)
    for (component in document.components) visit(component.root)
    for (resource in document.resources) {
        if (resource.kind in setOf("string", "text", "label")) {
            val property = composeCamelCase(resource.name, "resource")
            byProperty.putIfAbsent(
                property,
                ComposeStringResource(property, resource.value, "resource " + resource.name),
            )
        }
    }
    return byProperty.values.sortedBy { it.property }
}

/** Property names whose text literals are extracted as string resources. */
internal val composeExtractableStringProps: Set<String> =
    setOf(
        "text",
        "label",
        "placeholder",
        "title",
        "subtitle",
        "headline",
        "supportingText",
        "contentDescription",
        "helperText",
        "error",
    )

/** Drawable resource names referenced by image and avatar nodes. */
internal fun collectComposeDrawables(document: MtDocument): List<String> {
    val names = linkedSetOf<String>()

    fun visit(node: MtNode) {
        val src = node.composeFirstText("src", "image")
        if (src != null && !composeIsRemoteSource(src)) {
            names.add(composeDrawableName(src))
        }
        for (child in node.children) visit(child)
    }
    for (screen in document.screens) visit(screen.root)
    for (component in document.components) visit(component.root)
    for (resource in document.resources) {
        if (resource.kind in setOf("image", "drawable", "icon")) {
            names.add(composeDrawableName(resource.name))
        }
    }
    return names.sorted()
}

/** Whether an image source points at a remote address. */
internal fun composeIsRemoteSource(src: String): Boolean =
    src.startsWith("http:") || src.startsWith("https:") || src.startsWith("data:")

/** Compose Multiplatform drawable resource name for a source reference. */
internal fun composeDrawableName(src: String): String {
    val leaf = src.substringAfterLast('/').substringBeforeLast('.')
    return composeSnakeCase(leaf, "image")
}

/** Font resource names declared by the document. */
internal fun collectComposeFonts(document: MtDocument): List<MtResource> =
    document.resources.filter { it.kind in setOf("font", "fontFamily") }

/**
 * Generates the resources file with extracted strings and resource name
 * constants for drawables and fonts.
 */
internal fun generateComposeResourcesFile(
    document: MtDocument,
    options: ComposeBackendOptions,
): MtGeneratedFile {
    val ctx = ComposeEmitContext(document, options)
    val body = mutableListOf<String>()
    val strings = if (options.extractStringResources) collectComposeStrings(document) else emptyList()
    body.add("/** Extracted string resources. Replace with localized resources as needed. */")
    body.add("object LutterStrings {")
    if (strings.isEmpty()) {
        body.add("    /** Placeholder kept so string references always resolve. */")
        body.add("    const val empty: String = \"\"")
    }
    for (resource in strings) {
        body.add("    /** String from " + resource.origin + ". */")
        body.add(
            "    const val " + resource.property + ": String = " +
                composeKotlinStringLiteral(resource.text),
        )
    }
    body.add("}")
    body.add("")
    val drawables = collectComposeDrawables(document)
    body.add("/** Drawable resource names expected under composeResources drawable. */")
    body.add("object LutterDrawables {")
    if (drawables.isEmpty()) {
        body.add("    /** Placeholder kept so drawable references always resolve. */")
        body.add("    const val placeholder: String = \"placeholder\"")
    }
    for (name in drawables) {
        body.add("    /** Drawable " + name + ". */")
        body.add(
            "    const val " + composeCamelCase(name, "drawable") + ": String = " + composeKotlinStringLiteral(name),
        )
    }
    body.add("}")
    val fonts = collectComposeFonts(document)
    if (fonts.isNotEmpty()) {
        body.add("")
        body.add("/** Font resource names expected under composeResources font. */")
        body.add("object LutterFonts {")
        for (font in fonts) {
            body.add("    /** Font " + font.name + ". */")
            body.add(
                "    const val " + composeCamelCase(font.name, "font") + ": String = " +
                    composeKotlinStringLiteral(composeSnakeCase(font.name, "font")),
            )
        }
        body.add("}")
    }
    val content =
        composeKotlinFile(
            options.subPackage("resources"),
            ctx.imports,
            body,
            "Generated resources for " + document.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.filePath("resources", "LutterResources.kt"), content)
}
