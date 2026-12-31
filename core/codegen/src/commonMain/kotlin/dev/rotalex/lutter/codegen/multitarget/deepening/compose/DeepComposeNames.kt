
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Identifier sanitization and Kotlin reserved word handling for generated Compose code.
 *
 * Kotlin hard keywords that can never be used as plain identifiers.
 */
public val deepKotlinHardKeywords: Set<String> =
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

/** Kotlin soft keywords that are legal identifiers but confusing in generated code. */
public val deepKotlinSoftKeywords: Set<String> =
    setOf(
        "by",
        "catch",
        "constructor",
        "delegate",
        "dynamic",
        "field",
        "file",
        "finally",
        "get",
        "import",
        "init",
        "param",
        "property",
        "receiver",
        "set",
        "setparam",
        "where",
    )

/** Kotlin modifier keywords that are legal identifiers but confusing in generated code. */
public val deepKotlinModifierKeywords: Set<String> =
    setOf(
        "abstract",
        "actual",
        "annotation",
        "companion",
        "const",
        "crossinline",
        "data",
        "enum",
        "expect",
        "external",
        "final",
        "infix",
        "inline",
        "inner",
        "internal",
        "lateinit",
        "noinline",
        "open",
        "operator",
        "out",
        "override",
        "private",
        "protected",
        "public",
        "reified",
        "sealed",
        "suspend",
        "tailrec",
        "value",
        "vararg",
    )

/** True when [name] is a Kotlin hard keyword. */
public fun deepIsKotlinHardKeyword(name: String): Boolean = name in deepKotlinHardKeywords

/** True when [name] is any Kotlin keyword, hard, soft or modifier. */
public fun deepIsKotlinKeyword(name: String): Boolean =
    name in deepKotlinHardKeywords ||
        name in deepKotlinSoftKeywords ||
        name in deepKotlinModifierKeywords

/** True when [name] is already a legal plain Kotlin identifier. */
public fun deepIsValidKotlinIdentifier(name: String): Boolean {
    if (name.isEmpty() || deepIsKotlinHardKeyword(name)) return false
    if (!name.first().isLetter() && name.first() != '_') return false
    return name.all { it.isLetterOrDigit() || it == '_' }
}

/** Splits a free form label into word parts on separators and case transitions. */
public fun deepSplitWords(raw: String): List<String> {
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

/** Converts a free form label to lower camel case, for example `user name` to `userName`. */
public fun deepToCamelCase(raw: String): String {
    val words = deepSplitWords(raw)
    if (words.isEmpty()) return ""
    val first = words.first().lowercase()
    val rest =
        words.drop(1).joinToString("") { word ->
            word.lowercase().replaceFirstChar { it.uppercaseChar() }
        }
    return first + rest
}

/** Converts a free form label to Pascal case, for example `user name` to `UserName`. */
public fun deepToPascalCase(raw: String): String =
    deepSplitWords(raw).joinToString("") { word ->
        word.lowercase().replaceFirstChar { it.uppercaseChar() }
    }

/** Converts a free form label to snake case, for example `userName` to `user_name`. */
public fun deepToSnakeCase(raw: String): String = deepSplitWords(raw).joinToString("_") { it.lowercase() }

/** Converts a free form label to kebab case, for example `userName` to `user-name`. */
public fun deepToKebabCase(raw: String): String = deepSplitWords(raw).joinToString("-") { it.lowercase() }

/** Converts a free form label to screaming snake case, for constants. */
public fun deepToScreamingSnakeCase(raw: String): String = deepSplitWords(raw).joinToString("_") { it.uppercase() }

/**
 * Sanitizes [raw] into a legal Kotlin identifier.
 *
 * Separators are folded to camel case, a leading digit gains an underscore prefix, an empty
 * result falls back to [fallback], and hard keywords are escaped with backticks when
 * [escapeKeywords] is true or suffixed with an underscore otherwise.
 */
public fun deepSanitizeIdentifier(
    raw: String,
    fallback: String = "value",
    escapeKeywords: Boolean = false,
): String {
    var candidate = raw.trim()
    if (candidate.startsWith("`") && candidate.endsWith("`") && candidate.length > 2) {
        candidate = candidate.substring(1, candidate.length - 1)
    }
    if (!deepIsValidKotlinIdentifier(candidate)) {
        candidate = deepToCamelCase(candidate)
    }
    if (candidate.isEmpty()) candidate = fallback
    if (candidate.first().isDigit()) candidate = "_" + candidate
    if (deepIsKotlinHardKeyword(candidate)) {
        candidate = if (escapeKeywords) "`$candidate`" else candidate + "_"
    }
    return candidate
}

/** Sanitizes [raw] into a composable function name in Pascal case. */
public fun deepSanitizeComposableName(
    raw: String,
    fallback: String = "Component",
): String {
    var candidate = deepToPascalCase(raw)
    if (candidate.isEmpty()) candidate = fallback
    if (candidate.first().isDigit()) candidate = "C$candidate"
    return candidate
}

/** Sanitizes [raw] into a state property name, avoiding callback shaped names. */
public fun deepSanitizeStateName(
    raw: String,
    fallback: String = "state",
): String {
    var candidate = deepSanitizeIdentifier(raw, fallback)
    if (candidate.startsWith("on") && candidate.length > 2 && candidate[2].isUpperCase()) {
        candidate = candidate[2].lowercaseChar() + candidate.substring(3)
    }
    return candidate
}

/** Derives the change callback name for a state property, for example `checked` to `onCheckedChange`. */
public fun deepChangeCallbackName(stateName: String): String {
    val base = deepToPascalCase(stateName)
    return "on" + base + "Change"
}

/** Derives a click callback name from a label, for example `save now` to `onSaveNowClick`. */
public fun deepClickCallbackName(label: String): String {
    val base = deepToPascalCase(label)
    return if (base.isEmpty()) "onClick" else "on" + base + "Click"
}

/** Derives a test tag from a component name and optional instance label. */
public fun deepTestTag(
    componentName: String,
    instanceLabel: String = "",
): String {
    val base = deepToKebabCase(componentName)
    val suffix = deepToKebabCase(instanceLabel)
    return if (suffix.isEmpty()) base else "$base-$suffix"
}

/**
 * Makes every name in [names] unique by appending numeric suffixes to later duplicates.
 *
 * Order is preserved and the first occurrence of each name is kept unchanged, which keeps
 * generated output deterministic for a given input order.
 */
public fun deepDedupeNames(names: List<String>): List<String> {
    val seen = mutableMapOf<String, Int>()
    val used = mutableSetOf<String>()
    return names.map { name ->
        var count = (seen[name] ?: 0) + 1
        var candidate = if (count == 1) name else name + count
        while (candidate in used) {
            count += 1
            candidate = name + count
        }
        seen[name] = count
        used += candidate
        candidate
    }
}

/** Sanitizes and dedupes a list of raw labels into unique Kotlin identifiers. */
public fun deepSanitizeIdentifiers(
    rawNames: List<String>,
    fallback: String = "value",
): List<String> = deepDedupeNames(rawNames.map { deepSanitizeIdentifier(it, fallback) })

/** Converts an Android resource name such as `ic_arrow_back` to a Kotlin identifier. */
public fun deepResourceNameToIdentifier(resourceName: String): String {
    val withoutPrefix =
        resourceName
            .removePrefix("ic_")
            .removePrefix("bg_")
            .removePrefix("img_")
    return deepSanitizeIdentifier(withoutPrefix, "resource")
}

/** Converts a Material icon name in any casing to the `Icons.Filled` member name. */
public fun deepIconMemberName(raw: String): String {
    val pascal = deepToPascalCase(raw.removePrefix("ic_").removePrefix("icon_"))
    return pascal.ifEmpty { "Star" }
}

/** Builds an `Icons` expression for [raw] in the given icon style, defaulting to Filled. */
public fun deepIconExpression(
    raw: String,
    style: String = "Filled",
): String {
    val safeStyle =
        when (style) {
            "Filled", "Outlined", "Rounded", "Sharp", "TwoTone", "AutoMirrored" -> style
            else -> "Filled"
        }
    return "Icons.$safeStyle." + deepIconMemberName(raw)
}

/** Sanitizes a package name segment by segment, dropping empty and illegal segments. */
public fun deepSanitizePackageName(raw: String): String {
    val segments =
        raw
            .split('.')
            .map { segment -> deepToCamelCase(segment).lowercase() }
            .filter { it.isNotEmpty() }
            .map { segment -> if (segment.first().isDigit()) "_$segment" else segment }
            .map { segment -> if (deepIsKotlinHardKeyword(segment)) segment + "_" else segment }
    return segments.joinToString(".").ifEmpty { "generated" }
}

/** Builds a generated file name from a component name, for example `UserCard.kt`. */
public fun deepComponentFileName(
    componentName: String,
    suffix: String = "",
): String = deepSanitizeComposableName(componentName) + deepToPascalCase(suffix) + ".kt"

/** True when [name] looks like a callback property name such as `onSaveClick`. */
public fun deepLooksLikeCallback(name: String): Boolean =
    name.length > 2 && name.startsWith("on") && name[2].isUpperCase()

/** Strips a trailing `Screen`, `Page` or `Route` suffix used by navigation destinations. */
public fun deepStripDestinationSuffix(name: String): String {
    for (suffix in listOf("Screen", "Page", "Route", "Destination")) {
        if (name.length > suffix.length && name.endsWith(suffix)) {
            return name.removeSuffix(suffix)
        }
    }
    return name
}
