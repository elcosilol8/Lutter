package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

/**
 * Identifier conversion for generated Dart code:
 * case transforms, reserved word escaping and file naming.
 */
public object DfNames {
    private val reserved =
        setOf(
            "abstract",
            "as",
            "assert",
            "async",
            "await",
            "base",
            "break",
            "case",
            "catch",
            "class",
            "const",
            "continue",
            "covariant",
            "default",
            "deferred",
            "do",
            "dynamic",
            "else",
            "enum",
            "export",
            "extends",
            "extension",
            "external",
            "factory",
            "false",
            "final",
            "finally",
            "for",
            "Function",
            "get",
            "hide",
            "if",
            "implements",
            "import",
            "in",
            "interface",
            "is",
            "late",
            "library",
            "mixin",
            "new",
            "null",
            "of",
            "on",
            "operator",
            "part",
            "required",
            "rethrow",
            "return",
            "sealed",
            "set",
            "show",
            "static",
            "super",
            "switch",
            "sync",
            "this",
            "throw",
            "true",
            "try",
            "type",
            "typedef",
            "var",
            "void",
            "when",
            "while",
            "with",
            "yield",
        )

    /**
     * Splits free text into words on separators and case boundaries.
     */
    public fun words(raw: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()

        fun flush() {
            if (current.isNotEmpty()) {
                result += current.toString()
                current.clear()
            }
        }
        for (index in raw.indices) {
            val ch = raw[index]
            when {
                !ch.isLetterOrDigit() -> {
                    flush()
                }

                ch.isUpperCase() &&
                    current.isNotEmpty() &&
                    (raw[index - 1].isLowerCase() || raw[index - 1].isDigit()) -> {
                    flush()
                    current.append(ch)
                }

                else -> {
                    current.append(ch)
                }
            }
        }
        flush()
        return result
    }

    /**
     * PascalCase form, used for types and components.
     */
    public fun pascalCase(raw: String): String {
        val parts = words(raw)
        if (parts.isEmpty()) return "Component"
        return parts.joinToString("") { word ->
            word.lowercase().replaceFirstChar { it.uppercaseChar() }
        }
    }

    /**
     * camelCase form, used for variables and properties.
     */
    public fun camelCase(raw: String): String {
        val pascal = pascalCase(raw)
        return pascal.replaceFirstChar { it.lowercaseChar() }
    }

    /**
     * snake_case form, used for file names and keys.
     */
    public fun snakeCase(raw: String): String = words(raw).joinToString("_") { it.lowercase() }

    /**
     * kebab-case form, used for routes, slugs and CSS classes.
     */
    public fun kebabCase(raw: String): String = words(raw).joinToString("-") { it.lowercase() }

    /**
     * CONSTANT_CASE form, used for constants.
     */
    public fun constantCase(raw: String): String = words(raw).joinToString("_") { it.uppercase() }

    /**
     * True when the name is a reserved word in the target language.
     */
    public fun isReserved(name: String): Boolean = name in reserved

    /**
     * Safe identifier: camelCase, digit prefixed names gain a letter
     * prefix and reserved words gain a trailing underscore or suffix.
     */
    public fun identifier(raw: String): String {
        var name = camelCase(raw)
        if (name.isEmpty()) name = "value"
        if (name.first().isDigit()) name = "v" + name
        if (isReserved(name)) name += "_"
        return name
    }

    /**
     * Safe type name: PascalCase and never a reserved word.
     */
    public fun typeName(raw: String): String {
        var name = pascalCase(raw)
        if (name.first().isDigit()) name = "T" + name
        if (isReserved(name)) name += "Type"
        return name
    }

    /**
     * File name for a component in this target.
     */
    public fun fileName(component: String): String = snakeCase(component) + ".dart"

    /**
     * Style file name paired with a component file.
     */
    public fun styleFileName(component: String): String = snakeCase(component) + "_theme.dart"

    /**
     * Test file name paired with a component file.
     */
    public fun testFileName(component: String): String = snakeCase(component) + "_test.dart"

    /**
     * Route path derived from a screen name.
     */
    public fun routePath(screen: String): String {
        val slug = kebabCase(screen)
        return if (slug == "home" || slug == "root" || slug.isEmpty()) "/" else "/" + slug
    }

    /**
     * Deduplicates identifiers within one scope with numeric suffixes.
     */
    public fun unique(
        raw: String,
        used: Set<String>,
    ): String {
        val base = identifier(raw)
        if (base !in used) return base
        var suffix = 2
        while ((base + suffix) in used) suffix++
        return base + suffix
    }

    /**
     * Every reserved word guarded by this object, sorted.
     */
    public fun reservedWords(): List<String> = reserved.sorted()
}
