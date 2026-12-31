package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

/** Escaping and sanitizing helpers for HTML, CSS, URLs and script strings. */
public object HcEscape {
    /** Escapes text content for HTML. */
    public fun text(raw: String): String {
        val out = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '&' -> out.append("&amp;")
                '<' -> out.append("&lt;")
                '>' -> out.append("&gt;")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** Escapes a double-quoted attribute value. */
    public fun attr(raw: String): String {
        val out = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '&' -> out.append("&amp;")
                '<' -> out.append("&lt;")
                '>' -> out.append("&gt;")
                '"' -> out.append("&quot;")
                '\'' -> out.append("&#39;")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** Escapes a CSS identifier following the CSSOM serialization rules. */
    public fun cssIdent(raw: String): String {
        if (raw.isEmpty()) return raw
        val out = StringBuilder()
        for ((index, ch) in raw.withIndex()) {
            when {
                ch.code == 0 -> {
                    out.append('\uFFFD')
                }

                ch.code in 1..31 || ch.code == 127 -> {
                    out.append('\\').append(ch.code.toString(16)).append(' ')
                }

                index == 0 && ch.isDigit() -> {
                    out.append('\\').append(ch.code.toString(16)).append(' ')
                }

                index == 1 && ch.isDigit() && raw[0] == '-' -> {
                    out.append('\\').append(ch.code.toString(16)).append(' ')
                }

                index == 0 && ch == '-' && raw.length == 1 -> {
                    out.append("\\-")
                }

                ch.code >= 128 || ch.isLetterOrDigit() || ch == '-' || ch == '_' -> {
                    out.append(ch)
                }

                else -> {
                    out.append('\\').append(ch)
                }
            }
        }
        return out.toString()
    }

    /** Escapes a string for use inside a CSS url or quoted value. */
    public fun cssString(raw: String): String {
        val out = StringBuilder()
        for (ch in raw) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\a ")
                '\r' -> out.append("\\d ")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** Escapes a JavaScript single-quoted string literal body. */
    public fun jsString(raw: String): String {
        val out = StringBuilder()
        for (ch in raw) {
            when (ch) {
                '\'' -> out.append("\\'")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                '<' -> out.append("\\u003c")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** True when a URL uses a scheme safe to emit into href or src. */
    public fun isSafeUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        val lower = trimmed.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("vbscript:")) return false
        if (lower.startsWith("data:") && !lower.startsWith("data:image/")) return false
        return true
    }

    /** Returns the URL when safe, otherwise a harmless placeholder. */
    public fun safeUrl(
        raw: String,
        fallback: String = "#",
    ): String = if (isSafeUrl(raw)) raw.trim() else fallback

    /** Percent-encodes characters that are unsafe in a URL path segment. */
    public fun urlSegment(raw: String): String {
        val out = StringBuilder()
        for (ch in raw) {
            if (ch.isLetterOrDigit() || ch in "-._~") {
                out.append(ch)
            } else {
                for (byte in ch.toString().encodeToByteArray()) {
                    out.append('%')
                    out.append((byte.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
                }
            }
        }
        return out.toString()
    }

    /** Strips control characters that have no place in generated markup. */
    public fun stripControls(raw: String): String = raw.filter { it.code >= 32 || it == '\n' || it == '\t' }

    /** True when text contains markup-significant characters. */
    public fun needsEscaping(raw: String): Boolean = raw.any { it in "&<>\"'" }
}
