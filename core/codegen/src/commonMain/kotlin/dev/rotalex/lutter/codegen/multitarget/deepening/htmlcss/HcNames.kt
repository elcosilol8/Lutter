package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deterministic naming for classes, ids, custom properties and files. */
public object HcNames {
    /** Converts camelCase or PascalCase text to kebab-case. */
    public fun kebab(raw: String): String {
        val out = StringBuilder()
        var previousLower = false
        for (ch in raw.trim()) {
            when {
                ch.isUpperCase() -> {
                    if (previousLower && out.isNotEmpty() && out.last() != '-') out.append('-')
                    out.append(ch.lowercaseChar())
                    previousLower = false
                }

                ch.isLetterOrDigit() -> {
                    out.append(ch.lowercaseChar())
                    previousLower = ch.isLowerCase() || ch.isDigit()
                }

                else -> {
                    if (out.isNotEmpty() && out.last() != '-') out.append('-')
                    previousLower = false
                }
            }
        }
        return out.toString().trim('-')
    }

    /** Converts kebab or snake text to camelCase. */
    public fun camel(raw: String): String {
        val parts = raw.split('-', '_', ' ').filter { it.isNotEmpty() }
        if (parts.isEmpty()) return ""
        return parts.first().lowercase() +
            parts.drop(1).joinToString("") {
                it.lowercase().replaceFirstChar { ch -> ch.uppercaseChar() }
            }
    }

    /** Base class name for a component kind. */
    public fun className(
        kind: String,
        prefix: String = "lt",
    ): String = prefix + "-" + kebab(kind)

    /** Variant modifier class name for a component kind. */
    public fun variantClass(
        kind: String,
        classSuffix: String,
        prefix: String = "lt",
    ): String =
        if (classSuffix.isEmpty()) {
            className(kind, prefix)
        } else {
            className(kind, prefix) + "--" + classSuffix.removePrefix("is-")
        }

    /** Element class inside a component block, BEM style. */
    public fun elementClass(
        kind: String,
        element: String,
        prefix: String = "lt",
    ): String = className(kind, prefix) + "__" + kebab(element)

    /** State class such as is-disabled or is-selected. */
    public fun stateClass(state: String): String = "is-" + kebab(state)

    /** Sanitized id base derived from free text. */
    public fun idBase(raw: String): String {
        val cleaned = kebab(raw)
        return when {
            cleaned.isEmpty() -> "node"
            cleaned.first().isDigit() -> "n-" + cleaned
            else -> cleaned
        }
    }

    /** Element id for a node, derived from its stable IR id. */
    public fun idFor(
        node: MtNode,
        prefix: String = "lt",
    ): String = prefix + "-" + idBase(node.id.value)

    /** Custom property name for a theme token. */
    public fun tokenVar(token: String): String = "--" + kebab(token.replace('.', '-').replace('/', '-'))

    /** var() reference for a theme token with an optional fallback. */
    public fun tokenRef(
        token: String,
        fallback: String? = null,
    ): String =
        if (fallback == null) {
            "var(" + tokenVar(token) + ")"
        } else {
            "var(" + tokenVar(token) + ", " + fallback + ")"
        }

    /** File name for a screen page. */
    public fun pageFile(
        screenName: String,
        route: String = "",
    ): String {
        val base = if (route.isNotBlank()) route.trim('/') else screenName
        val cleaned = idBase(base.replace('/', '-'))
        return if (cleaned == "node") "index.html" else cleaned + ".html"
    }

    /** Data attribute name for a binding path. */
    public fun bindingAttr(path: String): String = "data-bind-" + kebab(path.replace('.', '-'))

    /** True when a name is a valid custom element name candidate. */
    public fun isCustomElementName(raw: String): Boolean =
        raw.contains('-') &&
            raw.first().isLowerCase() &&
            raw.all { it.isLowerCase() || it.isDigit() || it == '-' || it == '.' || it == '_' }

    /** Deduplicates names by appending counters, preserving order. */
    public fun dedupe(names: List<String>): List<String> {
        val seen = mutableSetOf<String>()
        return names.map { name ->
            if (seen.add(name)) {
                name
            } else {
                var counter = 2
                var candidate = name + "-" + counter
                while (!seen.add(candidate)) {
                    counter++
                    candidate = name + "-" + counter
                }
                candidate
            }
        }
    }
}
