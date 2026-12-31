package dev.rotalex.lutter.codegen.multitarget.reactnative

/**
 * Identifier conversion for generated React Native TypeScript.
 *
 * Every name that reaches a generated file passes through this file so a
 * document authored with spaces, accents, digits or reserved words still
 * produces compilable TypeScript with stable, deterministic names.
 */
internal object RnNames {
    /** TypeScript and JavaScript reserved words that cannot be identifiers. */
    val reservedWords: Set<String> =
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
            "enum",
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
            "implements",
            "interface",
            "package",
            "private",
            "protected",
            "public",
            "abstract",
            "boolean",
            "byte",
            "char",
            "double",
            "final",
            "float",
            "goto",
            "int",
            "long",
            "native",
            "short",
            "synchronized",
            "transient",
            "volatile",
            "async",
            "await",
            "of",
            "type",
            "namespace",
            "declare",
            "readonly",
            "keyof",
            "infer",
            "is",
            "any",
            "unknown",
            "never",
            "string",
            "number",
            "object",
            "symbol",
            "undefined",
            "React",
            "View",
            "Text",
        )

    /** Splits a free-form name into alphanumeric word parts. */
    fun words(raw: String): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var previousWasLower = false
        for (ch in raw) {
            when {
                ch.isLetterOrDigit() -> {
                    if (ch.isUpperCase() && previousWasLower && current.isNotEmpty()) {
                        parts += current.toString()
                        current.clear()
                    }
                    current.append(ch)
                    previousWasLower = ch.isLowerCase() || ch.isDigit()
                }

                else -> {
                    if (current.isNotEmpty()) parts += current.toString()
                    current.clear()
                    previousWasLower = false
                }
            }
        }
        if (current.isNotEmpty()) parts += current.toString()
        return parts.filter { it.isNotEmpty() }
    }

    /** Removes diacritics by keeping only ASCII letters and digits per word. */
    fun asciiWord(word: String): String {
        val builder = StringBuilder()
        for (ch in word) {
            val mapped =
                when (ch) {
                    'á', 'à', 'ä', 'â', 'ã' -> 'a'
                    'é', 'è', 'ë', 'ê' -> 'e'
                    'í', 'ì', 'ï', 'î' -> 'i'
                    'ó', 'ò', 'ö', 'ô', 'õ' -> 'o'
                    'ú', 'ù', 'ü', 'û' -> 'u'
                    'ñ' -> 'n'
                    'ç' -> 'c'
                    'Á', 'À', 'Ä', 'Â', 'Ã' -> 'A'
                    'É', 'È', 'Ë', 'Ê' -> 'E'
                    'Í', 'Ì', 'Ï', 'Î' -> 'I'
                    'Ó', 'Ò', 'Ö', 'Ô', 'Õ' -> 'O'
                    'Ú', 'Ù', 'Ü', 'Û' -> 'U'
                    'Ñ' -> 'N'
                    'Ç' -> 'C'
                    else -> ch
                }
            if (mapped.code in 32..126) builder.append(mapped)
        }
        return builder.toString()
    }

    /** Converts to PascalCase, for components, screens and types. */
    fun pascal(
        raw: String,
        fallback: String = "Generated",
    ): String {
        val parts = words(raw).map { asciiWord(it) }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return fallback
        val joined =
            parts.joinToString("") { part ->
                part.lowercase().replaceFirstChar { it.uppercase() }
            }
        return guardLeadingDigit(joined, fallback)
    }

    /** Converts to camelCase, for variables, handlers and style keys. */
    fun camel(
        raw: String,
        fallback: String = "value",
    ): String {
        val pascal = pascal(raw, "")
        if (pascal.isEmpty()) return fallback
        val lowered = pascal.replaceFirstChar { it.lowercase() }
        return avoidReserved(guardLeadingDigit(lowered, fallback))
    }

    /** Converts to kebab-case, for file names and test identifiers. */
    fun kebab(
        raw: String,
        fallback: String = "generated",
    ): String {
        val parts = words(raw).map { asciiWord(it).lowercase() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return fallback
        return parts.joinToString("-")
    }

    /** Converts to snake_case, for generated constant names. */
    fun snake(
        raw: String,
        fallback: String = "generated",
    ): String {
        val parts = words(raw).map { asciiWord(it).lowercase() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return fallback
        return parts.joinToString("_")
    }

    /** Converts to UPPER_SNAKE_CASE, for exported constants. */
    fun upperSnake(
        raw: String,
        fallback: String = "GENERATED",
    ): String = snake(raw, fallback.lowercase()).uppercase()

    /** Prefixes a name that would otherwise start with a digit. */
    fun guardLeadingDigit(
        name: String,
        fallback: String,
    ): String {
        if (name.isEmpty()) return fallback
        return if (name.first().isDigit()) "N$name" else name
    }

    /** Appends a suffix when the name collides with a reserved word. */
    fun avoidReserved(name: String): String = if (name in reservedWords) name + "Value" else name

    /** True when the raw string is already a valid TypeScript identifier. */
    fun isIdentifier(raw: String): Boolean {
        if (raw.isEmpty()) return false
        if (!raw.first().isLetter() && raw.first() != '_' && raw.first() != '$') return false
        return raw.all { it.isLetterOrDigit() || it == '_' || it == '$' }
    }

    /** Sanitizes an arbitrary identifier, preserving valid ones verbatim. */
    fun identifier(
        raw: String,
        fallback: String = "value",
    ): String {
        val trimmed = raw.trim()
        if (isIdentifier(trimmed)) return avoidReserved(trimmed)
        return camel(trimmed, fallback)
    }

    /** Component name for a screen, always ending in the Screen suffix. */
    fun screenComponent(screenName: String): String {
        val base = pascal(screenName, "Home")
        return if (base.endsWith("Screen")) base else base + "Screen"
    }

    /** Props interface name for a component or screen. */
    fun propsType(componentName: String): String = pascal(componentName) + "Props"

    /** File name for a screen component. */
    fun screenFile(screenName: String): String = screenComponent(screenName) + ".tsx"

    /** File name for a reusable component. */
    fun componentFile(componentName: String): String = pascal(componentName) + ".tsx"

    /** StyleSheet key derived from a node id and its kind. */
    fun styleKey(
        nodeId: String,
        kind: String,
    ): String = camel(kind + " " + nodeId, "style")

    /** State variable name derived from a binding path or node id. */
    fun stateName(
        raw: String,
        kind: String,
    ): String {
        val last = raw.substringAfterLast('.').substringAfterLast('/')
        val base = camel(last, camel(kind, "value"))
        return avoidReserved(base)
    }

    /** Setter name paired with a state variable. */
    fun setterName(stateName: String): String = "set" + pascal(stateName)

    /** Event handler name for an action name such as saveProfile. */
    fun handlerName(action: String): String = "handle" + pascal(action, "Press")

    /** Callback prop name for an action name such as saveProfile. */
    fun callbackProp(action: String): String = "on" + pascal(action, "Press")

    /** Route name used by React Navigation for a screen. */
    fun routeName(
        screenName: String,
        route: String,
    ): String {
        val fromRoute =
            route
                .trim()
                .trim('/')
                .substringBefore('/')
                .substringBefore(':')
        return if (fromRoute.isNotBlank()) pascal(fromRoute) else pascal(screenName, "Home")
    }

    /** testID value derived from a node id. */
    fun testId(nodeId: String): String = kebab(nodeId, "node")

    /** Accessibility label fallback derived from an identifier. */
    fun humanize(raw: String): String {
        val parts = words(raw).map { asciiWord(it).lowercase() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        return parts.joinToString(" ").replaceFirstChar { it.uppercase() }
    }

    /** Theme token key in camelCase. */
    fun tokenKey(raw: String): String = camel(raw, "token")

    /** Import alias that cannot shadow a generated component. */
    fun importAlias(raw: String): String = pascal(raw) + "Imported"
}

/**
 * Registry that hands out unique names within one generated file.
 *
 * Collisions receive a numeric suffix starting at two, which keeps the
 * first occurrence readable and the output deterministic.
 */
internal class RnNameRegistry(
    seed: Collection<String> = emptyList(),
) {
    private val used: MutableSet<String> = seed.toMutableSet()

    /** Claims the preferred name or the first free suffixed variant. */
    fun claim(preferred: String): String {
        if (used.add(preferred)) return preferred
        var suffix = 2
        while (true) {
            val candidate = preferred + suffix
            if (used.add(candidate)) return candidate
            suffix++
        }
    }

    /** True when the name has already been claimed. */
    fun isUsed(name: String): Boolean = name in used

    /** All claimed names in claim order. */
    fun claimed(): List<String> = used.toList()
}
