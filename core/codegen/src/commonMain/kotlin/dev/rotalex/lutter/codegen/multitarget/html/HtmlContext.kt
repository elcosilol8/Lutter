package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/** Ordered attribute map; a null value renders as a bare boolean attribute. */
public typealias HtmlAttrs = LinkedHashMap<String, String?>

/** Builds an ordered attribute map from pairs, skipping null keys. */
public fun htmlAttrs(vararg pairs: Pair<String, String?>): HtmlAttrs {
    val map = HtmlAttrs()
    for ((name, value) in pairs) map[name] = value
    return map
}

/** Renders attributes with a leading space per attribute, fully escaped. */
public fun renderAttrs(attrs: HtmlAttrs): String {
    if (attrs.isEmpty()) return ""
    val out = StringBuilder()
    for ((name, value) in attrs) {
        out.append(' ').append(HtmlEscaping.attrName(name))
        if (value != null) out.append("=\"").append(HtmlEscaping.attr(value)).append('"')
    }
    return out.toString()
}

/** Options controlling the HTML and CSS backend output shape. */
public data class HtmlOptions(
    val lang: String = "en",
    val includeScript: Boolean = true,
    val includeManifest: Boolean = true,
    val darkModeMediaQuery: Boolean = true,
    val includePrintStyles: Boolean = true,
    val basePath: String = "",
    val titleSuffix: String = "",
    val themeColor: String? = null,
    val maxDepth: Int = 64,
)

/**
 * Indentation-aware writer for generated markup. Renderers push lines and
 * open or close elements; the writer guarantees balanced indentation and a
 * trailing newline.
 */
public class HtmlWriter(
    private val unit: String = "  ",
) {
    private val out = StringBuilder()
    private var depth: Int = 0

    /** Current nesting depth, exposed for renderers that branch on it. */
    public val indentDepth: Int get() = depth

    /** Writes one indented line. */
    public fun line(text: String = "") {
        if (text.isEmpty()) {
            out.append('\n')
            return
        }
        repeat(depth) { out.append(unit) }
        out.append(text).append('\n')
    }

    /** Writes an opening tag and increases indentation. */
    public fun open(
        tag: String,
        attrs: HtmlAttrs = HtmlAttrs(),
    ) {
        line("<$tag${renderAttrs(attrs)}>")
        depth++
    }

    /** Decreases indentation and writes a closing tag. */
    public fun close(tag: String) {
        if (depth > 0) depth--
        line("</$tag>")
    }

    /** Writes an element whose text content fits on one line. */
    public fun element(
        tag: String,
        attrs: HtmlAttrs,
        text: String,
    ) {
        line("<$tag${renderAttrs(attrs)}>${HtmlEscaping.text(text)}</$tag>")
    }

    /** Writes a void element such as input, img, hr or br. */
    public fun voidElement(
        tag: String,
        attrs: HtmlAttrs,
    ) {
        line("<$tag${renderAttrs(attrs)}>")
    }

    /** Runs [block] one indentation level deeper without emitting a tag. */
    public fun indented(block: () -> Unit) {
        depth++
        block()
        if (depth > 0) depth--
    }

    /** Appends pre-rendered markup lines, re-indented to the current depth. */
    public fun raw(markup: String) {
        for (rawLine in markup.lines()) {
            if (rawLine.isBlank()) continue
            repeat(depth) { out.append(unit) }
            out.append(rawLine).append('\n')
        }
    }

    override fun toString(): String = out.toString()
}

/**
 * Mutable state shared by every HTML renderer during one document
 * generation: diagnostics, declared losses, the id registry that keeps
 * generated ids unique per page, component lookup, known routes and the
 * repeat or conditional variable scope.
 */
public class HtmlRenderContext(
    public val document: MtDocument,
    public val options: HtmlOptions = HtmlOptions(),
) {
    /** Diagnostics accumulated while rendering. */
    public val diagnostics: MutableList<MtDiagnostic> = mutableListOf()

    /** Declared fidelity losses, deduplicated in first-seen order. */
    public val losses: LinkedHashSet<String> = LinkedHashSet()

    private val usedIds: MutableSet<String> = mutableSetOf()
    private val idCounters: MutableMap<String, Int> = mutableMapOf()

    /** Components indexed by both id value and display name. */
    public val componentsByKey: Map<String, MtComponent> =
        buildMap {
            for (component in document.components) {
                put(component.id.value, component)
                put(component.name, component)
            }
        }

    /** Routes declared by screens, normalised without a leading slash. */
    public val routes: Set<String> =
        document.screens
            .map {
                normaliseRoute(
                    it.route,
                )
            }.filter { it.isNotEmpty() }
            .toSet()

    /** Screen currently being rendered, when rendering a single page. */
    public var screen: MtScreen? = null

    /** Nesting depth of the node currently being rendered. */
    public var depth: Int = 0

    /** Component expansion depth, guarding against recursive components. */
    public var componentDepth: Int = 0

    /** Repeat item variable names currently in scope, innermost last. */
    public val itemVariables: MutableList<String> = mutableListOf()

    /** Parameter substitutions for the component instance being expanded. */
    public var substitutions: Map<String, MtValue> = emptyMap()

    /** Records a diagnostic. */
    public fun diagnostic(
        code: String,
        severity: String,
        message: String,
        nodeId: MtId? = null,
    ) {
        diagnostics += MtDiagnostic(code, severity, message, nodeId)
    }

    /** Records a declared loss once. */
    public fun loss(text: String) {
        losses += text
    }

    /** Claims a unique id derived from [preferred], suffixing on collision. */
    public fun uniqueId(preferred: String): String {
        val base = HtmlEscaping.idFrom(preferred)
        if (usedIds.add(base)) return base
        var counter = (idCounters[base] ?: 1) + 1
        var candidate = "$base-$counter"
        while (!usedIds.add(candidate)) {
            counter++
            candidate = "$base-$counter"
        }
        idCounters[base] = counter
        return candidate
    }

    /** True when [id] has already been claimed on this page. */
    public fun isIdUsed(id: String): Boolean = id in usedIds

    /** Resets per-page state before rendering another screen. */
    public fun beginPage(screen: MtScreen?) {
        this.screen = screen
        usedIds.clear()
        idCounters.clear()
        depth = 0
        componentDepth = 0
        itemVariables.clear()
        substitutions = emptyMap()
    }

    /** Looks up a component by the reference stored on an instance node. */
    public fun componentFor(node: MtNode): MtComponent? {
        val ref =
            node
                .textProp("component")
                .ifEmpty { node.textProp("name") }
                .ifEmpty { node.textProp("ref") }
        if (ref.isNotEmpty()) componentsByKey[ref]?.let { return it }
        return componentsByKey[node.id.value]
    }

    /** File name generated for a screen. */
    public fun fileNameFor(screen: MtScreen): String {
        val route = normaliseRoute(screen.route)
        val base =
            if (route.isNotEmpty()) {
                HtmlEscaping.slug(route.substringAfterLast('/'))
            } else {
                HtmlEscaping.slug(screen.name)
            }
        return "$base.html"
    }

    /** Href for a route prop, resolved against known screens when possible. */
    public fun hrefForRoute(route: String): String {
        val normalised = normaliseRoute(route)
        val target = document.screens.firstOrNull { normaliseRoute(it.route) == normalised }
        if (target != null) return options.basePath + fileNameFor(target)
        val byName = document.screens.firstOrNull { HtmlEscaping.slug(it.name) == HtmlEscaping.slug(normalised) }
        if (byName != null) return options.basePath + fileNameFor(byName)
        return "#" + HtmlEscaping.encodeSegment(normalised)
    }

    public companion object {
        /** Normalises a route by trimming slashes and whitespace. */
        public fun normaliseRoute(route: String): String = route.trim().trim('/')

        /** Maximum component expansion depth before a cycle is declared. */
        public const val MAX_COMPONENT_DEPTH: Int = 16
    }
}
