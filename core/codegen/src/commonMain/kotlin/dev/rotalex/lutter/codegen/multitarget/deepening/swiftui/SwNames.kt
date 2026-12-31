package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Deterministic Swift naming, keywords and string literals. */
public object SwNames {
    /** Swift keywords that need backtick escaping as identifiers. */
    public val keywords: Set<String> =
        setOf(
            "associatedtype",
            "class",
            "deinit",
            "enum",
            "extension",
            "fileprivate",
            "func",
            "import",
            "init",
            "inout",
            "internal",
            "let",
            "open",
            "operator",
            "private",
            "precedencegroup",
            "protocol",
            "public",
            "rethrows",
            "static",
            "struct",
            "subscript",
            "typealias",
            "var",
            "break",
            "case",
            "continue",
            "default",
            "defer",
            "do",
            "else",
            "fallthrough",
            "for",
            "guard",
            "if",
            "in",
            "repeat",
            "return",
            "switch",
            "where",
            "while",
            "as",
            "Any",
            "catch",
            "false",
            "is",
            "nil",
            "super",
            "self",
            "Self",
            "throw",
            "throws",
            "true",
            "try",
        )

    /** Splits free text into alphanumeric words. */
    public fun words(raw: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var previousLower = false
        for (ch in raw) {
            when {
                ch.isUpperCase() && previousLower && current.isNotEmpty() -> {
                    out += current.toString()
                    current.clear()
                    current.append(ch)
                    previousLower = false
                }

                ch.isLetterOrDigit() -> {
                    current.append(ch)
                    previousLower = ch.isLowerCase() || ch.isDigit()
                }

                else -> {
                    if (current.isNotEmpty()) out += current.toString()
                    current.clear()
                    previousLower = false
                }
            }
        }
        if (current.isNotEmpty()) out += current.toString()
        return out
    }

    /** PascalCase type name for free text. */
    public fun typeName(
        raw: String,
        fallback: String = "GeneratedView",
    ): String {
        val joined =
            words(raw).joinToString("") {
                it.lowercase().replaceFirstChar { ch -> ch.uppercaseChar() }
            }
        return when {
            joined.isEmpty() -> fallback
            joined.first().isDigit() -> "View" + joined
            else -> joined
        }
    }

    /** camelCase value name for free text. */
    public fun valueName(
        raw: String,
        fallback: String = "value",
    ): String {
        val parts = words(raw)
        if (parts.isEmpty()) return fallback
        val joined =
            parts.first().lowercase() +
                parts.drop(1).joinToString("") {
                    it.lowercase().replaceFirstChar { ch -> ch.uppercaseChar() }
                }
        val cleaned = if (joined.first().isDigit()) "value" + joined else joined
        return escape(cleaned)
    }

    /** Escapes a Swift keyword with backticks. */
    public fun escape(name: String): String = if (name in keywords) "`" + name + "`" else name

    /** State variable name for a node and prop. */
    public fun stateName(
        node: MtNode,
        prop: String,
    ): String = valueName(node.id.value + " " + prop, "state")

    /** Screen view type name. */
    public fun screenName(screenName: String): String = typeName(screenName) + "View"

    /** Component view type name. */
    public fun componentName(componentName: String): String = typeName(componentName)

    /** Theme token accessor name. */
    public fun tokenName(token: String): String = valueName(token.replace('.', ' '), "token")

    /** Swift string literal with escaping. */
    public fun stringLiteral(raw: String): String {
        val out = StringBuilder()
        out.append('"')
        for (ch in raw) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> out.append(ch)
            }
        }
        out.append('"')
        return out.toString()
    }

    /** Localized string key expression for user-facing text. */
    public fun localized(raw: String): String = "LocalizedStringKey(" + stringLiteral(raw) + ")"

    /** SF Symbol name for an IR icon name, or null when unmapped. */
    public fun symbolName(icon: String): String? = SwSymbols.map[icon] ?: SwSymbols.map[valueName(icon)]

    /** Deduplicates names by appending counters, preserving order. */
    public fun dedupe(names: List<String>): List<String> {
        val seen = mutableSetOf<String>()
        return names.map { name ->
            if (seen.add(name)) {
                name
            } else {
                var counter = 2
                var candidate = name + counter
                while (!seen.add(candidate)) {
                    counter++
                    candidate = name + counter
                }
                candidate
            }
        }
    }
}

/** IR icon names mapped to SF Symbols. */
public object SwSymbols {
    /** Icon name to SF Symbol mapping. */
    public val map: Map<String, String> =
        linkedMapOf(
            "home" to "house",
            "search" to "magnifyingglass",
            "settings" to "gearshape",
            "person" to "person",
            "people" to "person.2",
            "favorite" to "heart",
            "star" to "star",
            "add" to "plus",
            "plus" to "plus",
            "close" to "xmark",
            "check" to "checkmark",
            "arrowBack" to "chevron.left",
            "arrowForward" to "chevron.right",
            "chevronDown" to "chevron.down",
            "chevronUp" to "chevron.up",
            "menu" to "line.3.horizontal",
            "moreVert" to "ellipsis",
            "moreHoriz" to "ellipsis",
            "edit" to "pencil",
            "delete" to "trash",
            "share" to "square.and.arrow.up",
            "download" to "arrow.down.to.line",
            "upload" to "arrow.up.to.line",
            "calendar" to "calendar",
            "clock" to "clock",
            "location" to "mappin.and.ellipse",
            "mail" to "envelope",
            "phone" to "phone",
            "camera" to "camera",
            "image" to "photo",
            "folder" to "folder",
            "file" to "doc",
            "lock" to "lock",
            "visibility" to "eye",
            "visibilityOff" to "eye.slash",
            "notifications" to "bell",
            "shoppingCart" to "cart",
            "payment" to "creditcard",
            "info" to "info.circle",
            "warning" to "exclamationmark.triangle",
            "error" to "xmark.octagon",
            "refresh" to "arrow.clockwise",
            "filter" to "line.3.horizontal.decrease.circle",
            "sort" to "arrow.up.arrow.down",
            "play" to "play.fill",
            "pause" to "pause.fill",
            "send" to "paperplane",
            "attach" to "paperclip",
            "mic" to "mic",
            "darkMode" to "moon",
            "lightMode" to "sun.max",
            "logout" to "rectangle.portrait.and.arrow.right",
            "login" to "rectangle.portrait.and.arrow.right",
            "account" to "person.crop.circle",
            "dashboard" to "square.grid.2x2",
            "list" to "list.bullet",
            "grid" to "square.grid.3x3",
            "map" to "map",
            "bookmark" to "bookmark",
            "tag" to "tag",
            "history" to "clock.arrow.circlepath",
            "help" to "questionmark.circle",
        )

    /** True when an icon has an SF Symbol mapping. */
    public fun isMapped(icon: String): Boolean = icon in map || SwNames.valueName(icon) in map
}
