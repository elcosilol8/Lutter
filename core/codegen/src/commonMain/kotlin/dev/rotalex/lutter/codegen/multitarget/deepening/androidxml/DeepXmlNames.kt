
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Resource, id, style and binding name sanitization for generated Android XML.
 *
 * Java keywords that cannot name generated binding fields or classes.
 */
public val deepXmlJavaKeywords: Set<String> =
    setOf(
        "abstract",
        "assert",
        "boolean",
        "break",
        "byte",
        "case",
        "catch",
        "char",
        "class",
        "const",
        "continue",
        "default",
        "do",
        "double",
        "else",
        "enum",
        "extends",
        "final",
        "finally",
        "float",
        "for",
        "goto",
        "if",
        "implements",
        "import",
        "instanceof",
        "int",
        "interface",
        "long",
        "native",
        "new",
        "package",
        "private",
        "protected",
        "public",
        "return",
        "short",
        "static",
        "strictfp",
        "super",
        "switch",
        "synchronized",
        "this",
        "throw",
        "throws",
        "transient",
        "try",
        "void",
        "volatile",
        "while",
        "true",
        "false",
        "null",
    )

/** Kotlin hard keywords that cannot name generated binding fields. */
public val deepXmlKotlinKeywords: Set<String> =
    setOf(
        "as",
        "break",
        "class",
        "continue",
        "do",
        "else",
        "false",
        "for",
        "fun",
        "if",
        "in",
        "interface",
        "is",
        "null",
        "object",
        "package",
        "return",
        "super",
        "this",
        "throw",
        "true",
        "try",
        "typealias",
        "typeof",
        "val",
        "var",
        "when",
        "while",
    )

/** Splits a free form label into word parts on separators and case transitions. */
public fun deepXmlSplitWords(raw: String): List<String> {
    val words = mutableListOf<String>()
    val current = StringBuilder()
    var previousWasLowerOrDigit = false
    for (char in raw) {
        when {
            char.isLetterOrDigit() -> {
                if (char.isUpperCase() && previousWasLowerOrDigit && current.isNotEmpty()) {
                    words += current.toString()
                    current.clear()
                }
                current.append(char)
                previousWasLowerOrDigit = char.isLowerCase() || char.isDigit()
            }

            else -> {
                if (current.isNotEmpty()) {
                    words += current.toString()
                    current.clear()
                }
                previousWasLowerOrDigit = false
            }
        }
    }
    if (current.isNotEmpty()) words += current.toString()
    return words
}

/** Converts a label to snake case for resource names. */
public fun deepXmlToSnakeCase(raw: String): String = deepXmlSplitWords(raw).joinToString("_") { it.lowercase() }

/** Converts a label to lower camel case for binding fields. */
public fun deepXmlToCamelCase(raw: String): String {
    val words = deepXmlSplitWords(raw)
    if (words.isEmpty()) return ""
    return words.first().lowercase() +
        words.drop(1).joinToString("") { word ->
            word.lowercase().replaceFirstChar { it.uppercaseChar() }
        }
}

/** Converts a label to Pascal case for class and style names. */
public fun deepXmlToPascalCase(raw: String): String =
    deepXmlSplitWords(raw).joinToString("") { word ->
        word.lowercase().replaceFirstChar { it.uppercaseChar() }
    }

/**
 * Sanitizes arbitrary text into a valid Android resource entry name.
 *
 * Resource names use lowercase letters, digits and underscores and must not start with a
 * digit; violations are folded or prefixed deterministically.
 */
public fun deepXmlSanitizeResourceName(
    raw: String,
    fallback: String = "resource",
): String {
    val snake = deepXmlToSnakeCase(raw)
    val cleaned =
        snake
            .filter { it.isLowerCase() || it.isDigit() || it == '_' }
            .trim('_')
            .replace(Regex("_+"), "_")
    val candidate = cleaned.ifEmpty { fallback }
    return if (candidate.first().isDigit()) "res_$candidate" else candidate
}

/** True when [name] is already a valid Android resource entry name. */
public fun deepXmlIsValidResourceName(name: String): Boolean {
    if (name.isEmpty()) return false
    if (!name.first().isLowerCase() && name.first() != '_') return false
    return name.all { it.isLowerCase() || it.isDigit() || it == '_' || it == '.' }
}

/** Builds a layout file name from a screen name, for example `activity_home.xml`. */
public fun deepXmlLayoutFileName(
    screenName: String,
    prefix: String = "activity",
): String {
    val base = deepXmlSanitizeResourceName(screenName, "screen")
    val safePrefix = deepXmlSanitizeResourceName(prefix, "layout")
    return if (base.startsWith(safePrefix + "_")) "$base.xml" else "${safePrefix}_$base.xml"
}

/** Builds a drawable file name with the conventional prefix for its kind. */
public fun deepXmlDrawableFileName(
    name: String,
    kind: String = "ic",
): String {
    val base = deepXmlSanitizeResourceName(name, "drawable")
    val safeKind = deepXmlSanitizeResourceName(kind, "ic")
    return if (base.startsWith(safeKind + "_")) "$base.xml" else "${safeKind}_$base.xml"
}

/** Builds a view id name from a component kind and label, for example `button_save`. */
public fun deepXmlViewIdName(
    componentKind: String,
    label: String = "",
): String {
    val kind = deepXmlSanitizeResourceName(componentKind, "view")
    val suffix = deepXmlSanitizeResourceName(label, "")
    return if (suffix.isEmpty() || label.isBlank()) kind else "${kind}_$suffix"
}

/**
 * Makes every name in [names] unique with numeric suffixes on later duplicates.
 *
 * The first occurrence keeps its name, so generated ids stay stable for a given input.
 */
public fun deepXmlDedupeNames(names: List<String>): List<String> {
    val seen = mutableMapOf<String, Int>()
    val used = mutableSetOf<String>()
    return names.map { name ->
        var count = (seen[name] ?: 0) + 1
        var candidate = if (count == 1) name else name + "_" + count
        while (candidate in used) {
            count += 1
            candidate = name + "_" + count
        }
        seen[name] = count
        used += candidate
        candidate
    }
}

/** Sanitizes and dedupes raw labels into unique resource names. */
public fun deepXmlSanitizeResourceNames(rawNames: List<String>): List<String> =
    deepXmlDedupeNames(rawNames.map { deepXmlSanitizeResourceName(it) })

/**
 * Converts a view id such as `button_save` to the view binding field name `buttonSave`.
 *
 * Keywords in either Java or Kotlin gain a trailing underscore so generated binding code
 * compiles in both languages.
 */
public fun deepXmlBindingFieldName(viewId: String): String {
    var candidate = deepXmlToCamelCase(viewId.removePrefix("@+id/").removePrefix("@id/"))
    if (candidate.isEmpty()) candidate = "view"
    if (candidate.first().isDigit()) candidate = "view$candidate"
    if (candidate in deepXmlJavaKeywords || candidate in deepXmlKotlinKeywords) {
        candidate += "_"
    }
    return candidate
}

/** Converts a layout file name to its generated binding class name. */
public fun deepXmlBindingClassName(layoutFileName: String): String {
    val base = layoutFileName.removeSuffix(".xml")
    return deepXmlToPascalCase(base) + "Binding"
}

/** Sanitizes a style name into dotted Pascal case segments. */
public fun deepXmlSanitizeStyleName(
    raw: String,
    fallback: String = "Style",
): String {
    val segments =
        raw
            .split('.')
            .map { segment -> deepXmlToPascalCase(segment) }
            .filter { it.isNotEmpty() }
    return segments.joinToString(".").ifEmpty { fallback }
}

/** Builds a theme overlay style name from a base theme and a qualifier. */
public fun deepXmlThemeOverlayName(
    baseTheme: String,
    qualifier: String,
): String = deepXmlSanitizeStyleName(baseTheme) + "." + deepXmlToPascalCase(qualifier)

/** Builds a text appearance style name from a Material type scale role. */
public fun deepXmlTextAppearanceName(role: String): String {
    val safeRole = deepXmlToPascalCase(role).ifEmpty { "BodyLarge" }
    return "TextAppearance.Material3.$safeRole"
}

/** Builds a shape appearance overlay name from a corner style and size. */
public fun deepXmlShapeAppearanceName(
    cornerStyle: String,
    size: String,
): String {
    val safeStyle = deepXmlToPascalCase(cornerStyle).ifEmpty { "Rounded" }
    val safeSize = deepXmlToPascalCase(size).ifEmpty { "Medium" }
    return "ShapeAppearanceOverlay.Material3.Corner.$safeStyle.$safeSize"
}

/** Sanitizes a menu item id name. */
public fun deepXmlMenuItemIdName(label: String): String = "menu_" + deepXmlSanitizeResourceName(label, "item")

/** Sanitizes a navigation destination id name. */
public fun deepXmlDestinationIdName(destination: String): String =
    deepXmlSanitizeResourceName(destination, "destination") + "_fragment"

/** True when [name] would collide with a generated binding field keyword. */
public fun deepXmlIsReservedBindingName(name: String): Boolean =
    name in deepXmlJavaKeywords || name in deepXmlKotlinKeywords

/** Converts a resource name to the constant style used in generated Kotlin. */
public fun deepXmlResourceConstantName(resourceName: String): String =
    deepXmlSplitWords(resourceName).joinToString("_") { it.uppercase() }
