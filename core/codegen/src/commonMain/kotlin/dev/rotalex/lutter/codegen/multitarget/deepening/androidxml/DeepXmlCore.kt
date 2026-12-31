
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Core value types and element emission shared by the deepening Android XML emitters.
 *
 * Severity of a diagnostic produced while emitting Android XML.
 */
public enum class DeepXmlSeverity {
    INFO,
    WARNING,
    ERROR,
}

/**
 * One problem found while validating widget properties before emission.
 *
 * @property code stable machine readable diagnostic code.
 * @property message human readable explanation of the problem.
 * @property severity how serious the problem is.
 * @property prop name of the offending property, empty when not property specific.
 */
public data class DeepXmlDiagnostic(
    val code: String,
    val message: String,
    val severity: DeepXmlSeverity = DeepXmlSeverity.ERROR,
    val prop: String = "",
)

/**
 * A fragment of generated Android XML with its diagnostics.
 *
 * @property code the emitted XML source fragment.
 * @property diagnostics problems found while producing the fragment.
 */
public data class DeepXmlSnippet(
    val code: String,
    val diagnostics: List<DeepXmlDiagnostic> = emptyList(),
) {
    /** True when no error severity diagnostic was produced. */
    val isValid: Boolean
        get() = diagnostics.none { it.severity == DeepXmlSeverity.ERROR }

    /** Returns a copy whose code is indented by [spaces] spaces on every line. */
    public fun indented(spaces: Int): DeepXmlSnippet = copy(code = deepXmlIndentLines(code, spaces))
}

/**
 * Options controlling how XML fragments are laid out.
 *
 * @property indentWidth spaces per indentation level.
 * @property attributePerLine whether attributes each get their own line.
 * @property includeXmlDeclaration whether documents start with the XML declaration.
 * @property selfCloseEmptyElements whether childless elements use the self closing form.
 */
public data class DeepXmlOptions(
    val indentWidth: Int = 4,
    val attributePerLine: Boolean = true,
    val includeXmlDeclaration: Boolean = true,
    val selfCloseEmptyElements: Boolean = true,
) {
    init {
        require(indentWidth in 1..8) { "indentWidth must be between 1 and 8" }
    }
}

/** Escapes a value for use inside a double quoted XML attribute. */
public fun deepXmlEscapeAttribute(value: String): String {
    val builder = StringBuilder(value.length)
    for (char in value) {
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

/** Escapes text content between XML tags, including Android string escapes. */
public fun deepXmlEscapeText(value: String): String {
    val builder = StringBuilder(value.length)
    for (char in value) {
        when (char) {
            '&' -> builder.append("&amp;")
            '<' -> builder.append("&lt;")
            '>' -> builder.append("&gt;")
            '\'' -> builder.append("\\'")
            '"' -> builder.append("\\\"")
            else -> builder.append(char)
        }
    }
    return builder.toString()
}

/** Unescapes the XML entities produced by [deepXmlEscapeAttribute]. */
public fun deepXmlUnescape(value: String): String =
    value
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&#10;", "\n")
        .replace("&#13;", "\r")
        .replace("&#9;", "\t")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")

/** Indents every non blank line of [code] by [spaces] spaces. */
public fun deepXmlIndentLines(
    code: String,
    spaces: Int,
): String {
    if (spaces <= 0 || code.isEmpty()) return code
    val prefix = " ".repeat(spaces)
    return code.lines().joinToString("\n") { line ->
        if (line.isBlank()) line else prefix + line
    }
}

/** Formats a dimension amount with its unit, trimming a trailing `.0`. */
public fun deepXmlDimension(
    value: Float,
    unit: String,
): String {
    val number =
        if (value == value.toLong().toFloat()) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    return number + unit
}

/** Formats a density independent pixel amount such as `16dp`. */
public fun deepXmlDp(value: Float): String = deepXmlDimension(value, "dp")

/** Formats a scalable pixel amount such as `14sp`. */
public fun deepXmlSp(value: Float): String = deepXmlDimension(value, "sp")

/** Formats a fraction between zero and one as an Android percentage such as `50%`. */
public fun deepXmlPercent(fraction: Float): String {
    val percent = (fraction.coerceIn(0f, 1f) * 100f)
    val number =
        if (percent == percent.toLong().toFloat()) {
            percent.toLong().toString()
        } else {
            percent.toString()
        }
    return number + "%"
}

/** Normalizes a hex color to `#AARRGGBB` uppercase form, or returns the input unchanged. */
public fun deepXmlNormalizeColor(raw: String): String {
    val text = raw.trim()
    if (!text.startsWith("#")) return text
    val hex = text.substring(1)
    if (hex.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }) return text
    val expanded =
        when (hex.length) {
            3 -> "FF" + hex.map { "$it$it" }.joinToString("") { it }
            4 -> hex.map { "$it$it" }.joinToString("") { it }
            6 -> "FF$hex"
            8 -> hex
            else -> return text
        }
    return "#" + expanded.uppercase()
}

/** True when [raw] is a syntactically valid hex color. */
public fun deepXmlIsHexColor(raw: String): Boolean {
    val text = raw.trim()
    if (!text.startsWith("#")) return false
    val hex = text.substring(1)
    return hex.length in setOf(3, 4, 6, 8) &&
        hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
}

/**
 * Canonical attribute order for layout files.
 *
 * Identity and layout attributes come first, then appearance, then behavior, matching the
 * order Android Studio and lint reviewers expect. Unknown attributes sort after known ones
 * alphabetically, which keeps output deterministic.
 */
public val deepXmlCanonicalAttrOrder: List<String> =
    listOf(
        "xmlns:android",
        "xmlns:app",
        "xmlns:tools",
        "android:id",
        "android:layout_width",
        "android:layout_height",
        "android:layout_weight",
        "android:layout_gravity",
        "android:layout_margin",
        "android:layout_marginStart",
        "android:layout_marginTop",
        "android:layout_marginEnd",
        "android:layout_marginBottom",
        "android:padding",
        "android:paddingStart",
        "android:paddingTop",
        "android:paddingEnd",
        "android:paddingBottom",
        "style",
        "android:background",
        "android:backgroundTint",
        "android:alpha",
        "android:visibility",
        "android:enabled",
        "android:clickable",
        "android:focusable",
        "android:contentDescription",
        "android:text",
        "android:hint",
        "android:textColor",
        "android:textSize",
        "android:textStyle",
        "android:gravity",
        "android:src",
        "android:checked",
        "android:onClick",
    )

/** Rank of an attribute in the canonical order; unknown attributes rank last. */
public fun deepXmlAttrRank(name: String): Int {
    val index = deepXmlCanonicalAttrOrder.indexOf(name)
    return if (index >= 0) index else deepXmlCanonicalAttrOrder.size
}

/** Sorts attributes into canonical order, breaking ties alphabetically. */
public fun deepXmlSortAttrs(attrs: List<Pair<String, String>>): List<Pair<String, String>> =
    attrs
        .distinctBy { it.first }
        .sortedWith(
            compareBy<Pair<String, String>> { deepXmlAttrRank(it.first) }
                .thenBy { it.first },
        )

/**
 * Formats one XML element with sorted attributes and optional children.
 *
 * @param tag element tag name, a simple name or fully qualified view class.
 * @param attrs attribute name to value pairs in any order.
 * @param children already formatted child element code, empty for a leaf element.
 * @param options layout options.
 */
public fun deepXmlFormatElement(
    tag: String,
    attrs: List<Pair<String, String>>,
    children: String = "",
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val sorted = deepXmlSortAttrs(attrs)
    val indent = " ".repeat(options.indentWidth)
    val builder = StringBuilder()
    builder.append("<").append(tag)
    if (sorted.isNotEmpty()) {
        if (options.attributePerLine && sorted.size > 1) {
            for ((name, value) in sorted) {
                builder
                    .append("\n")
                    .append(indent)
                    .append(name)
                    .append("=\"")
                    .append(deepXmlEscapeAttribute(value))
                    .append("\"")
            }
        } else {
            for ((name, value) in sorted) {
                builder
                    .append(" ")
                    .append(name)
                    .append("=\"")
                    .append(deepXmlEscapeAttribute(value))
                    .append("\"")
            }
        }
    }
    if (children.isBlank()) {
        if (options.selfCloseEmptyElements) {
            builder.append(" />")
        } else {
            builder.append("></").append(tag).append(">")
        }
        return builder.toString()
    }
    builder.append(">\n")
    builder.append(deepXmlIndentLines(children.trim('\n'), options.indentWidth))
    builder.append("\n</").append(tag).append(">")
    return builder.toString()
}

/** Namespace declarations for a layout root element. */
public fun deepXmlRootNamespaces(
    includeApp: Boolean = true,
    includeTools: Boolean = false,
): List<Pair<String, String>> {
    val attrs =
        mutableListOf(
            "xmlns:android" to "http://schemas.android.com/apk/res/android",
        )
    if (includeApp) {
        attrs += "xmlns:app" to "http://schemas.android.com/apk/res-auto"
    }
    if (includeTools) {
        attrs += "xmlns:tools" to "http://schemas.android.com/tools"
    }
    return attrs
}

/** Wraps a root element into a complete layout document. */
public fun deepXmlLayoutDocument(
    rootElement: String,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val declaration =
        if (options.includeXmlDeclaration) {
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
        } else {
            ""
        }
    return declaration + rootElement.trim('\n') + "\n"
}

/** Builds the common layout attributes every widget emitter shares. */
public fun deepXmlCommonAttrs(
    id: String,
    layoutWidth: String,
    layoutHeight: String,
    layoutMarginDp: Float,
    visibility: String,
    contentDescription: String,
    background: String,
    alpha: Float,
    enabled: Boolean,
): List<Pair<String, String>> {
    val attrs = mutableListOf<Pair<String, String>>()
    if (id.isNotEmpty()) attrs += "android:id" to deepXmlIdReference(id, create = true)
    attrs += "android:layout_width" to layoutWidth
    attrs += "android:layout_height" to layoutHeight
    if (layoutMarginDp != 0f) attrs += "android:layout_margin" to deepXmlDp(layoutMarginDp)
    if (visibility != "visible") attrs += "android:visibility" to visibility
    if (contentDescription.isNotEmpty()) {
        attrs += "android:contentDescription" to contentDescription
    }
    if (background.isNotEmpty()) attrs += "android:background" to background
    if (alpha < 1f) attrs += "android:alpha" to alpha.toString()
    if (!enabled) attrs += "android:enabled" to "false"
    return attrs
}

/** Renders an id reference, creating it with `@+id/` when [create] is true. */
public fun deepXmlIdReference(
    id: String,
    create: Boolean = false,
): String {
    val name = deepXmlSanitizeResourceName(id.removePrefix("@+id/").removePrefix("@id/"))
    return if (create) "@+id/$name" else "@id/$name"
}

/** Validates the common layout attributes shared by every widget. */
public fun deepXmlValidateCommon(
    componentName: String,
    layoutWidth: String,
    layoutHeight: String,
    visibility: String,
    alpha: Float,
): List<DeepXmlDiagnostic> {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val validSizes = setOf("match_parent", "wrap_content")

    fun checkSize(
        value: String,
        prop: String,
    ) {
        val isDimension =
            value.endsWith("dp") &&
                value.removeSuffix("dp").toFloatOrNull() != null
        if (value !in validSizes &&
            !isDimension &&
            !value.startsWith("@dimen/") &&
            !value.startsWith("?attr/")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "layout.size.invalid",
                    message = "$componentName $prop must be match_parent, wrap_content or a dimension, was $value",
                    prop = prop,
                )
        }
    }
    checkSize(layoutWidth, "layoutWidth")
    checkSize(layoutHeight, "layoutHeight")
    if (visibility !in setOf("visible", "invisible", "gone")) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "layout.visibility.invalid",
                message = "$componentName visibility must be visible, invisible or gone, was $visibility",
                prop = "visibility",
            )
    }
    if (alpha < 0f || alpha > 1f) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "layout.alpha.range",
                message = "$componentName alpha must be between 0 and 1, was $alpha",
                prop = "alpha",
            )
    }
    return diagnostics
}
