package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

/**
 * Identifier conversion for generated TypeScript code:
 * case transforms, reserved word escaping and file naming.
 */
public object DrwNames {
    private val reserved =
        setOf(
            "break",
            "case",
            "catch",
            "class",
            "const",
            "continue",
            "debugger",
            "default",
            "delete",
            "do",
            "else",
            "export",
            "extends",
            "false",
            "finally",
            "for",
            "function",
            "if",
            "import",
            "in",
            "instanceof",
            "new",
            "null",
            "return",
            "super",
            "switch",
            "this",
            "throw",
            "true",
            "try",
            "typeof",
            "var",
            "void",
            "while",
            "with",
            "yield",
            "let",
            "static",
            "enum",
            "await",
            "implements",
            "package",
            "protected",
            "interface",
            "private",
            "public",
            "type",
            "keyof",
            "readonly",
            "htmlFor",
            "className",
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
        if (isReserved(name)) name += "Value"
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
    public fun fileName(component: String): String = pascalCase(component) + ".tsx"

    /**
     * Style file name paired with a component file.
     */
    public fun styleFileName(component: String): String = pascalCase(component) + ".module.css"

    /**
     * Test file name paired with a component file.
     */
    public fun testFileName(component: String): String = pascalCase(component) + ".test.tsx"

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
