package dev.rotalex.lutter.codegen.multitarget.reactweb

/**
 * Identifier and CSS naming for generated React web code.
 *
 * Component names become PascalCase, CSS module classes and custom
 * properties become kebab-case, and DOM ids stay stable for labels,
 * aria references and end-to-end tests.
 */
internal object RwNames {
    /** Reserved words that cannot be TypeScript identifiers. */
    val reservedWords: Set<String> =
        setOf(
            "break",
            "case",
            "catch",
            "class",
            "const",
            "continue",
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
            "interface",
            "package",
            "private",
            "protected",
            "public",
            "async",
            "await",
            "of",
            "type",
            "namespace",
            "declare",
            "readonly",
            "keyof",
            "any",
            "unknown",
            "never",
            "string",
            "number",
            "object",
            "undefined",
            "React",
            "document",
            "window",
            "name",
            "event",
            "location",
            "history",
            "status",
            "length",
            "top",
            "parent",
        )

    /** Splits a free-form name into word parts. */
    fun words(raw: String): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var previousWasLower = false
        for (ch in raw) {
            if (ch.isLetterOrDigit()) {
                if (ch.isUpperCase() && previousWasLower && current.isNotEmpty()) {
                    parts += current.toString()
                    current.clear()
                }
                current.append(ch)
                previousWasLower = ch.isLowerCase() || ch.isDigit()
            } else {
                if (current.isNotEmpty()) parts += current.toString()
                current.clear()
                previousWasLower = false
            }
        }
        if (current.isNotEmpty()) parts += current.toString()
        return parts.filter { it.isNotEmpty() }
    }

    /** Folds common Latin diacritics to ASCII. */
    fun asciiWord(word: String): String {
        val builder = StringBuilder()
        for (ch in word) {
            val mapped =
                when (ch) {
                    'á', 'à', 'ä', 'â' -> 'a'
                    'é', 'è', 'ë', 'ê' -> 'e'
                    'í', 'ì', 'ï', 'î' -> 'i'
                    'ó', 'ò', 'ö', 'ô' -> 'o'
                    'ú', 'ù', 'ü', 'û' -> 'u'
                    'ñ' -> 'n'
                    'ç' -> 'c'
                    'Á', 'À', 'Ä', 'Â' -> 'A'
                    'É', 'È', 'Ë', 'Ê' -> 'E'
                    'Í', 'Ì', 'Ï', 'Î' -> 'I'
                    'Ó', 'Ò', 'Ö', 'Ô' -> 'O'
                    'Ú', 'Ù', 'Ü', 'Û' -> 'U'
                    'Ñ' -> 'N'
                    'Ç' -> 'C'
                    else -> ch
                }
            if (mapped.code in 32..126) builder.append(mapped)
        }
        return builder.toString()
    }

    /** PascalCase for components and types. */
    fun pascal(
        raw: String,
        fallback: String = "Generated",
    ): String {
        val parts = words(raw).map { asciiWord(it) }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return fallback
        val joined =
            parts.joinToString("") {
                it.lowercase().replaceFirstChar { ch -> ch.uppercase() }
            }
        return if (joined.first().isDigit()) "N$joined" else joined
    }

    /** camelCase for variables and handlers. */
    fun camel(
        raw: String,
        fallback: String = "value",
    ): String {
        val pascal = pascal(raw, "")
        if (pascal.isEmpty()) return fallback
        val lowered = pascal.replaceFirstChar { it.lowercase() }
        val guarded = if (lowered.first().isDigit()) "n$lowered" else lowered
        return avoidReserved(guarded)
    }

    /** kebab-case for CSS classes, custom properties and routes. */
    fun kebab(
        raw: String,
        fallback: String = "generated",
    ): String {
        val parts =
            words(raw)
                .map { asciiWord(it).lowercase() }
                .filter { it.isNotEmpty() }
        if (parts.isEmpty()) return fallback
        val joined = parts.joinToString("-")
        return if (joined.first().isDigit()) "n-$joined" else joined
    }

    /** Appends a suffix to reserved words. */
    fun avoidReserved(name: String): String = if (name in reservedWords) name + "Value" else name

    /** True when the string is a valid TypeScript identifier. */
    fun isIdentifier(raw: String): Boolean {
        if (raw.isEmpty()) return false
        if (!raw.first().isLetter() && raw.first() != '_' && raw.first() != '$') {
            return false
        }
        return raw.all { it.isLetterOrDigit() || it == '_' || it == '$' }
    }

    /** Sanitizes an identifier, preserving valid ones. */
    fun identifier(
        raw: String,
        fallback: String = "value",
    ): String {
        val trimmed = raw.trim()
        return if (isIdentifier(trimmed)) {
            avoidReserved(trimmed)
        } else {
            camel(trimmed, fallback)
        }
    }

    /** Screen component name with the Screen suffix. */
    fun screenComponent(screenName: String): String {
        val base = pascal(screenName, "Home")
        return if (base.endsWith("Screen")) base else base + "Screen"
    }

    /** Props interface name. */
    fun propsType(componentName: String): String = pascal(componentName) + "Props"

    /** CSS module class name for a node. */
    fun cssClass(
        nodeId: String,
        kind: String,
    ): String = kebab(kind + " " + nodeId, "node")

    /** CSS custom property name for a theme token. */
    fun cssVariable(tokenName: String): String = "--" + kebab(tokenName, "token")

    /** DOM id for a form control, used by its label. */
    fun domId(nodeId: String): String = "field-" + kebab(nodeId, "control")

    /** DOM id for a described-by element. */
    fun describedById(nodeId: String): String = domId(nodeId) + "-description"

    /** State variable name from a binding path or node id. */
    fun stateName(
        raw: String,
        kind: String,
    ): String {
        val last = raw.substringAfterLast('.').substringAfterLast('/')
        return avoidReserved(camel(last, camel(kind, "value")))
    }

    /** Setter paired with a state variable. */
    fun setterName(stateName: String): String = "set" + pascal(stateName)

    /** Handler name for an action. */
    fun handlerName(action: String): String = "handle" + pascal(action, "Click")

    /** Callback prop name for an action. */
    fun callbackProp(action: String): String = "on" + pascal(action, "Click")

    /** URL path for a screen route. */
    fun routePath(
        screenName: String,
        route: String,
    ): String {
        val trimmed = route.trim()
        if (trimmed.isNotEmpty()) {
            return if (trimmed.startsWith("/")) trimmed else "/$trimmed"
        }
        return "/" + kebab(screenName, "home")
    }

    /** Human readable label derived from an identifier. */
    fun humanize(raw: String): String {
        val parts =
            words(raw)
                .map { asciiWord(it).lowercase() }
                .filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        return parts.joinToString(" ").replaceFirstChar { it.uppercase() }
    }

    /** data-testid value for a node. */
    fun testId(nodeId: String): String = kebab(nodeId, "node")
}

/** Unique name registry for one generated file or stylesheet. */
internal class RwNameRegistry(
    seed: Collection<String> = emptyList(),
) {
    private val used: MutableSet<String> = seed.toMutableSet()

    /** Claims a name or its first free numeric variant. */
    fun claim(preferred: String): String {
        if (used.add(preferred)) return preferred
        var suffix = 2
        while (true) {
            val candidate = preferred + "-" + suffix
            val camelCandidate = preferred + suffix
            val chosen = if (preferred.contains('-')) candidate else camelCandidate
            if (used.add(chosen)) return chosen
            suffix++
        }
    }

    /** True when a name is already claimed. */
    fun isUsed(name: String): Boolean = name in used
}
