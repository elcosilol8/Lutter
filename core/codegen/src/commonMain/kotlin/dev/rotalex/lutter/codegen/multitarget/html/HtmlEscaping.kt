package dev.rotalex.lutter.codegen.multitarget.html

/**
 * Escaping and sanitising helpers for every context the HTML backend emits:
 * element text, attribute values, CSS identifiers and strings, JavaScript
 * string literals, URLs and fragment identifiers. All functions are pure and
 * total; unsafe input is neutralised rather than passed through.
 */
public object HtmlEscaping {
    /** Escapes text placed between tags. Quotes are left alone in this context. */
    public fun text(value: String): String {
        val out = StringBuilder(value.length + 16)
        for (ch in value) {
            when (ch) {
                '&' -> out.append("&amp;")
                '<' -> out.append("&lt;")
                '>' -> out.append("&gt;")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** Escapes a double-quoted attribute value, including both quote kinds. */
    public fun attr(value: String): String {
        val out = StringBuilder(value.length + 16)
        for (ch in value) {
            when (ch) {
                '&' -> out.append("&amp;")
                '<' -> out.append("&lt;")
                '>' -> out.append("&gt;")
                '"' -> out.append("&quot;")
                '\'' -> out.append("&#39;")
                '`' -> out.append("&#96;")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** Escapes a value for use inside a CSS double-quoted string. */
    public fun cssString(value: String): String {
        val out = StringBuilder(value.length + 8)
        for (ch in value) {
            when {
                ch == '"' -> out.append("\\\"")
                ch == '\\' -> out.append("\\\\")
                ch == '\n' || ch == '\r' -> out.append("\\a ")
                ch.code < 0x20 -> out.append('\\').append(ch.code.toString(16)).append(' ')
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** Escapes a CSS identifier such as a custom property or class name. */
    public fun cssIdentifier(value: String): String {
        val out = StringBuilder(value.length + 8)
        value.forEachIndexed { index, ch ->
            when {
                ch.isLetterOrDigit() || ch == '-' || ch == '_' -> {
                    if (index == 0 && ch.isDigit()) out.append('\\').append(ch) else out.append(ch)
                }

                ch.code >= 0x80 -> {
                    out.append(ch)
                }

                else -> {
                    out.append('\\').append(ch)
                }
            }
        }
        return if (out.isEmpty()) "mt" else out.toString()
    }

    /** Escapes a JavaScript single-quoted string literal body. */
    public fun jsString(value: String): String {
        val out = StringBuilder(value.length + 8)
        for (ch in value) {
            when (ch) {
                '\'' -> {
                    out.append("\\'")
                }

                '"' -> {
                    out.append("\\\"")
                }

                '\\' -> {
                    out.append("\\\\")
                }

                '\n' -> {
                    out.append("\\n")
                }

                '\r' -> {
                    out.append("\\r")
                }

                '\t' -> {
                    out.append("\\t")
                }

                '<' -> {
                    out.append("\\x3c")
                }

                '>' -> {
                    out.append("\\x3e")
                }

                '&' -> {
                    out.append("\\x26")
                }

                else -> {
                    if (ch.code < 0x20 || ch.code == 0x2028 || ch.code == 0x2029) {
                        out.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        out.append(ch)
                    }
                }
            }
        }
        return out.toString()
    }

    /** Schemes allowed in generated href and src attributes. */
    public val allowedSchemes: Set<String> = setOf("http", "https", "mailto", "tel", "data")

    /**
     * Returns the URL when it is safe to emit, or null when it carries a
     * dangerous scheme such as a script or vbscript URL. Relative references,
     * fragments and protocol-relative references are allowed; data URLs are
     * restricted to image and font media types.
     */
    public fun safeUrl(value: String): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return null
        val compact = trimmed.filter { it.code > 0x20 }
        val colon = compact.indexOf(':')
        if (colon <= 0) return trimmed
        val scheme = compact.substring(0, colon).lowercase()
        if (!scheme.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }) return trimmed
        if (scheme !in allowedSchemes) return null
        if (scheme == "data") {
            val rest = compact.substring(colon + 1).lowercase()
            val mediaOk =
                rest.startsWith("image/") ||
                    rest.startsWith("font/") ||
                    rest.startsWith("application/font") ||
                    rest.startsWith("application/x-font")
            if (!mediaOk) return null
        }
        return trimmed
    }

    /** True when [safeUrl] accepts the value. */
    public fun isSafeUrl(value: String): Boolean = safeUrl(value) != null

    /** Percent-encodes a fragment or path segment, keeping unreserved characters. */
    public fun encodeSegment(value: String): String {
        val out = StringBuilder(value.length)
        for (byte in value.encodeToByteArray()) {
            val code = byte.toInt() and 0xFF
            val ch = code.toChar()
            if (ch.isLetterOrDigit() || ch == '-' || ch == '_' || ch == '.' || ch == '~') {
                out.append(ch)
            } else {
                out.append('%').append(code.toString(16).uppercase().padStart(2, '0'))
            }
        }
        return out.toString()
    }

    /**
     * Converts a display name into a lowercase kebab-case slug suitable for
     * file names, ids and class names. Accented letters are folded to their
     * ASCII base where a simple mapping exists.
     */
    public fun slug(value: String): String {
        val out = StringBuilder(value.length)
        var lastDash = true
        for (raw in value) {
            val ch = foldAccent(raw.lowercaseChar())
            when {
                ch in 'a'..'z' || ch in '0'..'9' -> {
                    out.append(ch)
                    lastDash = false
                }

                !lastDash -> {
                    out.append('-')
                    lastDash = true
                }
            }
        }
        while (out.isNotEmpty() && out.last() == '-') out.deleteAt(out.length - 1)
        return if (out.isEmpty()) "screen" else out.toString()
    }

    /** Builds a valid HTML id from arbitrary text, prefixed so it never starts with a digit. */
    public fun idFrom(
        value: String,
        prefix: String = "mt",
    ): String {
        val slug = slug(value)
        return if (slug.first().isDigit()) "$prefix-$slug" else slug
    }

    /** Converts a camelCase or PascalCase name into kebab-case. */
    public fun kebab(value: String): String {
        val out = StringBuilder(value.length + 4)
        value.forEachIndexed { index, ch ->
            when {
                ch.isUpperCase() -> {
                    if (index > 0 && out.isNotEmpty() && out.last() != '-') out.append('-')
                    out.append(ch.lowercaseChar())
                }

                ch == '_' || ch == ' ' || ch == '.' -> {
                    if (out.isNotEmpty() && out.last() != '-') out.append('-')
                }

                else -> {
                    out.append(ch.lowercaseChar())
                }
            }
        }
        while (out.isNotEmpty() && out.last() == '-') out.deleteAt(out.length - 1)
        return out.toString()
    }

    /** Folds common Latin-1 accented letters to ASCII for slugs. */
    public fun foldAccent(ch: Char): Char =
        when (ch) {
            'á', 'à', 'ä', 'â', 'ã', 'å' -> 'a'
            'é', 'è', 'ë', 'ê' -> 'e'
            'í', 'ì', 'ï', 'î' -> 'i'
            'ó', 'ò', 'ö', 'ô', 'õ' -> 'o'
            'ú', 'ù', 'ü', 'û' -> 'u'
            'ñ' -> 'n'
            'ç' -> 'c'
            'ý', 'ÿ' -> 'y'
            'ß' -> 's'
            else -> ch
        }

    /** Strips characters that can never appear in a generated attribute name. */
    public fun attrName(value: String): String =
        value
            .filter { it.isLetterOrDigit() || it == '-' || it == '_' || it == ':' }
            .lowercase()
            .ifEmpty { "data-mt" }

    /** JSON string escaping used by the generated manifest. */
    public fun jsonString(value: String): String {
        val out = StringBuilder(value.length + 8)
        for (ch in value) {
            when (ch) {
                '"' -> {
                    out.append("\\\"")
                }

                '\\' -> {
                    out.append("\\\\")
                }

                '\n' -> {
                    out.append("\\n")
                }

                '\r' -> {
                    out.append("\\r")
                }

                '\t' -> {
                    out.append("\\t")
                }

                '\b' -> {
                    out.append("\\b")
                }

                else -> {
                    if (ch.code < 0x20) {
                        out.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        out.append(ch)
                    }
                }
            }
        }
        return out.toString()
    }
}
