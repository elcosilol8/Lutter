/**
 * Deterministic XML writer for generated Android layouts and resources.
 */
package dev.rotalex.lutter.codegen.multitarget.androidxml

/** One XML attribute in declaration order. */
internal data class AndroidXmlAttribute(
    val name: String,
    val value: String,
)

/** Escapes text content for XML. */
internal fun androidEscapeXmlText(raw: String): String {
    val builder = StringBuilder()
    for (char in raw) {
        when (char) {
            '&' -> builder.append("&amp;")
            '<' -> builder.append("&lt;")
            '>' -> builder.append("&gt;")
            else -> builder.append(char)
        }
    }
    return builder.toString()
}

/** Escapes an attribute value for XML. */
internal fun androidEscapeXmlAttribute(raw: String): String {
    val builder = StringBuilder()
    for (char in raw) {
        when (char) {
            '&' -> builder.append("&amp;")
            '<' -> builder.append("&lt;")
            '>' -> builder.append("&gt;")
            '"' -> builder.append("&quot;")
            '\'' -> builder.append("&apos;")
            '\n' -> builder.append("&#10;")
            '\r' -> builder.append("&#13;")
            '\t' -> builder.append("&#9;")
            else -> builder.append(char)
        }
    }
    return builder.toString()
}

/** Escapes a string resource value for Android string resources. */
internal fun androidEscapeStringResource(raw: String): String {
    val builder = StringBuilder()
    for (char in raw) {
        when (char) {
            '&' -> builder.append("&amp;")
            '<' -> builder.append("&lt;")
            '>' -> builder.append("&gt;")
            '\'' -> builder.append("\\'")
            '"' -> builder.append("\\\"")
            '\n' -> builder.append("\\n")
            '\t' -> builder.append("\\t")
            '@' -> builder.append("\\@")
            '?' -> builder.append("\\?")
            '%' -> builder.append("%%")
            else -> builder.append(char)
        }
    }
    return builder.toString()
}

/**
 * Builds an XML element with attributes and child lines.
 *
 * Elements without children self close. Attribute order is preserved because
 * generated layouts are reviewed by humans and golden tested.
 */
internal fun androidXmlElement(
    level: Int,
    tag: String,
    attributes: List<AndroidXmlAttribute>,
    children: List<String> = emptyList(),
): List<String> {
    val pad = "    ".repeat(level)
    val lines = mutableListOf<String>()
    if (attributes.isEmpty()) {
        if (children.isEmpty()) {
            lines.add(pad + "<" + tag + " />")
        } else {
            lines.add(pad + "<" + tag + ">")
            lines.addAll(children)
            lines.add(pad + "</" + tag + ">")
        }
        return lines
    }
    lines.add(pad + "<" + tag)
    for ((index, attribute) in attributes.withIndex()) {
        val last = index == attributes.lastIndex
        val suffix =
            when {
                !last -> ""
                children.isEmpty() -> " />"
                else -> ">"
            }
        lines.add(
            pad + "    " + attribute.name + "=\"" +
                androidEscapeXmlAttribute(attribute.value) + "\"" + suffix,
        )
    }
    if (children.isNotEmpty()) {
        lines.addAll(children)
        lines.add(pad + "</" + tag + ">")
    }
    return lines
}

/** XML declaration line used by every generated XML file. */
internal fun androidXmlDeclaration(): String = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"

/** Joins XML lines into a complete file with declaration. */
internal fun androidXmlFile(lines: List<String>): String =
    (listOf(androidXmlDeclaration()) + lines).joinToString("\n") + "\n"

/** Namespace attributes for a layout root element. */
internal fun androidLayoutNamespaces(includeApp: Boolean = true): List<AndroidXmlAttribute> {
    val attributes =
        mutableListOf(
            AndroidXmlAttribute("xmlns:android", "http:" + "/" + "/schemas.android.com/apk/res/android"),
        )
    if (includeApp) {
        attributes.add(
            AndroidXmlAttribute("xmlns:app", "http:" + "/" + "/schemas.android.com/apk/res-auto"),
        )
    }
    attributes.add(
        AndroidXmlAttribute("xmlns:tools", "http:" + "/" + "/schemas.android.com/tools"),
    )
    return attributes
}

/** Convenience constructor for an attribute pair. */
internal fun androidAttr(
    name: String,
    value: String,
): AndroidXmlAttribute = AndroidXmlAttribute(name, value)

/** Merges attribute lists, keeping the first value for duplicate names. */
internal fun androidMergeAttributes(vararg groups: List<AndroidXmlAttribute>): List<AndroidXmlAttribute> {
    val seen = mutableSetOf<String>()
    val result = mutableListOf<AndroidXmlAttribute>()
    for (group in groups) {
        for (attribute in group) {
            if (seen.add(attribute.name)) result.add(attribute)
        }
    }
    return result
}
