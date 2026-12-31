
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Indentation, attribute layout and normalization engine for generated Android XML.
 *
 * One parsed XML element with its attributes, children and text.
 */
public data class DeepXmlElement(
    val tag: String,
    val attrs: List<Pair<String, String>> = emptyList(),
    val children: List<DeepXmlElement> = emptyList(),
    val text: String = "",
) {
    /** Value of the named attribute, or empty when absent. */
    public fun attr(name: String): String = attrs.firstOrNull { it.first == name }?.second ?: ""

    /** Returns a copy with the attribute set, replacing any previous value. */
    public fun withAttr(
        name: String,
        value: String,
    ): DeepXmlElement = copy(attrs = attrs.filterNot { it.first == name } + (name to value))

    /** Returns a copy without the named attribute. */
    public fun withoutAttr(name: String): DeepXmlElement = copy(attrs = attrs.filterNot { it.first == name })

    /** All descendant elements with the given tag, depth first. */
    public fun findAll(tag: String): List<DeepXmlElement> {
        val result = mutableListOf<DeepXmlElement>()
        if (this.tag == tag) result += this
        for (child in children) result += child.findAll(tag)
        return result
    }

    /** Total element count including this element and all descendants. */
    public fun countElements(): Int = 1 + children.sumOf { it.countElements() }
}

/**
 * Parses a well formed XML fragment into a [DeepXmlElement] tree.
 *
 * The parser handles elements, attributes, self closing tags, comments, processing
 * instructions and text content. It is intentionally small: generated layout, style, menu
 * and drawable files are the input domain, not arbitrary XML documents.
 */
public fun deepXmlParse(source: String): DeepXmlElement? {
    val parser = DeepXmlParser(source)
    return parser.parseDocument()
}

internal class DeepXmlParser(
    private val source: String,
) {
    private var index: Int = 0

    fun parseDocument(): DeepXmlElement? {
        skipMisc()
        if (index >= source.length) return null
        return parseElement()
    }

    private fun skipMisc() {
        while (index < source.length) {
            when {
                source[index].isWhitespace() -> index += 1
                source.startsWith("<?", index) -> skipUntil("?>")
                source.startsWith("<!--", index) -> skipUntil("-->")
                source.startsWith("<!", index) -> skipUntil(">")
                else -> return
            }
        }
    }

    private fun skipUntil(marker: String) {
        val end = source.indexOf(marker, index)
        index = if (end < 0) source.length else end + marker.length
    }

    private fun parseElement(): DeepXmlElement? {
        if (index >= source.length || source[index] != '<') return null
        index += 1
        val tag = readName()
        if (tag.isEmpty()) return null
        val attrs = mutableListOf<Pair<String, String>>()
        var selfClosing = false
        while (index < source.length) {
            skipWhitespace()
            when {
                source.startsWith("/>", index) -> {
                    index += 2
                    selfClosing = true
                    break
                }

                source[index] == '>' -> {
                    index += 1
                    break
                }

                else -> {
                    val name = readName()
                    if (name.isEmpty()) {
                        index += 1
                        continue
                    }
                    skipWhitespace()
                    var value = ""
                    if (index < source.length && source[index] == '=') {
                        index += 1
                        skipWhitespace()
                        value = readAttributeValue()
                    }
                    attrs += name to deepXmlUnescape(value)
                }
            }
        }
        if (selfClosing) return DeepXmlElement(tag, attrs)
        val children = mutableListOf<DeepXmlElement>()
        val text = StringBuilder()
        while (index < source.length) {
            when {
                source.startsWith("</", index) -> {
                    skipUntil(">")
                    return DeepXmlElement(tag, attrs, children, text.toString().trim())
                }

                source.startsWith("<!--", index) -> {
                    skipUntil("-->")
                }

                source.startsWith("<![CDATA[", index) -> {
                    val end = source.indexOf("]]>", index)
                    val contentEnd = if (end < 0) source.length else end
                    text.append(source.substring(index + 9, contentEnd))
                    index = if (end < 0) source.length else end + 3
                }

                source[index] == '<' -> {
                    val child = parseElement()
                    if (child != null) children += child
                }

                else -> {
                    val next = source.indexOf('<', index)
                    val end = if (next < 0) source.length else next
                    text.append(deepXmlUnescape(source.substring(index, end)))
                    index = end
                }
            }
        }
        return DeepXmlElement(tag, attrs, children, text.toString().trim())
    }

    private fun skipWhitespace() {
        while (index < source.length && source[index].isWhitespace()) index += 1
    }

    private fun readName(): String {
        val start = index
        while (index < source.length) {
            val char = source[index]
            if (char.isLetterOrDigit() ||
                char == '_' ||
                char == '-' ||
                char == '.' ||
                char == ':'
            ) {
                index += 1
            } else {
                break
            }
        }
        return source.substring(start, index)
    }

    private fun readAttributeValue(): String {
        if (index >= source.length) return ""
        val quote = source[index]
        if (quote != '"' && quote != '\'') return ""
        index += 1
        val start = index
        while (index < source.length && source[index] != quote) index += 1
        val value = source.substring(start, index)
        if (index < source.length) index += 1
        return value
    }
}

/** Renders an element tree with canonical attribute order and indentation. */
public fun deepXmlRender(
    element: DeepXmlElement,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val childrenCode =
        element.children.joinToString("\n") { child ->
            deepXmlRender(child, options)
        }
    val body =
        when {
            childrenCode.isNotEmpty() && element.text.isNotEmpty() -> {
                deepXmlEscapeText(element.text) + "\n" + childrenCode
            }

            childrenCode.isNotEmpty() -> {
                childrenCode
            }

            element.text.isNotEmpty() -> {
                deepXmlEscapeText(element.text)
            }

            else -> {
                ""
            }
        }
    if (body.isNotEmpty() && element.children.isEmpty() && '\n' !in body) {
        val attrs = deepXmlSortAttrs(element.attrs)
        val attrText =
            attrs.joinToString("") { (name, value) ->
                " $name=\"" + deepXmlEscapeAttribute(value) + "\""
            }
        return "<" + element.tag + attrText + ">" + body + "</" + element.tag + ">"
    }
    return deepXmlFormatElement(element.tag, element.attrs, body, options)
}

/**
 * Reformats an XML document: canonical attribute order, one attribute per line for
 * elements with several attributes, consistent indentation and a final newline.
 *
 * Returns the input unchanged when it cannot be parsed, so formatting never destroys
 * content it does not understand.
 */
public fun deepXmlFormatDocument(
    source: String,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val root = deepXmlParse(source) ?: return source
    val rendered = deepXmlRender(root, options)
    return deepXmlLayoutDocument(rendered, options)
}

/** Collapses blank line runs and trims trailing spaces in XML text. */
public fun deepXmlNormalizeBlankLines(
    code: String,
    maxBlankLines: Int = 1,
): String {
    val result = mutableListOf<String>()
    var blankRun = 0
    for (line in code.lines()) {
        val trimmed = line.trimEnd()
        if (trimmed.isBlank()) {
            blankRun += 1
            if (blankRun <= maxBlankLines) result += ""
        } else {
            blankRun = 0
            result += trimmed
        }
    }
    while (result.isNotEmpty() && result.first().isBlank()) result.removeAt(0)
    while (result.isNotEmpty() && result.last().isBlank()) result.removeAt(result.lastIndex)
    return result.joinToString("\n")
}

/** Reindents XML by tracking element depth line by line. */
public fun deepXmlReindent(
    code: String,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val unit = " ".repeat(options.indentWidth)
    var depth = 0
    val result = mutableListOf<String>()
    for (rawLine in code.lines()) {
        val line = rawLine.trim()
        if (line.isEmpty()) {
            result += ""
            continue
        }
        val isClosing = line.startsWith("</")
        val effectiveDepth = maxOf(0, depth - if (isClosing) 1 else 0)
        result += unit.repeat(effectiveDepth) + line
        val opens =
            line.startsWith("<") &&
                !isClosing &&
                !line.startsWith("<?") &&
                !line.startsWith("<!--") &&
                !line.endsWith("/>") &&
                !line.contains("</")
        if (opens) depth += 1
        if (isClosing) depth = maxOf(0, depth - 1)
    }
    return result.joinToString("\n")
}

/** Counts attributes in an XML fragment, for layout complexity reporting. */
public fun deepXmlCountAttributes(source: String): Int {
    val root = deepXmlParse(source) ?: return 0

    fun count(element: DeepXmlElement): Int = element.attrs.size + element.children.sumOf { count(it) }
    return count(root)
}

/** Collects every view id declared with `@+id/` in a layout, in document order. */
public fun deepXmlCollectIds(source: String): List<String> {
    val root = deepXmlParse(source) ?: return emptyList()
    val ids = mutableListOf<String>()

    fun visit(element: DeepXmlElement) {
        val id = element.attr("android:id")
        if (id.startsWith("@+id/")) ids += id.removePrefix("@+id/")
        for (child in element.children) visit(child)
    }
    visit(root)
    return ids
}

/** Reports duplicate view ids in a layout document. */
public fun deepXmlValidateDuplicateIds(source: String): List<DeepXmlDiagnostic> {
    val ids = deepXmlCollectIds(source)
    return ids
        .groupBy { it }
        .filterValues { it.size > 1 }
        .keys
        .sorted()
        .map { id ->
            DeepXmlDiagnostic(
                code = "layout.id.duplicate",
                message = "Duplicate view id in layout: $id",
                prop = "id",
            )
        }
}
