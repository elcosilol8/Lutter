package dev.rotalex.lutter.codegen.multitarget.flutter

/**
 * Deterministic conversion from document names to Dart identifiers, class
 * names, file names and route names.
 *
 * All conversions are pure and stable: the same input always produces the
 * same output, which keeps generated projects diff friendly. Collision
 * handling lives in [DartNameRegistry].
 */
public object DartNames {
    /**
     * Words that can never be used as a Dart identifier.
     */
    public val reservedWords: Set<String> =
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
     * Names already taken by Flutter framework classes that generated code
     * imports from `material.dart`. A generated class with one of these
     * names would shadow the framework class inside its own file.
     */
    public val frameworkClassNames: Set<String> =
        setOf(
            "Align",
            "AppBar",
            "AspectRatio",
            "AssetImage",
            "Avatar",
            "Badge",
            "Banner",
            "BottomAppBar",
            "BottomNavigationBar",
            "BoxDecoration",
            "Builder",
            "Card",
            "Center",
            "Checkbox",
            "Chip",
            "CircleAvatar",
            "ClipRRect",
            "Color",
            "ColorScheme",
            "Column",
            "Container",
            "CustomScrollView",
            "DecoratedBox",
            "DefaultTabController",
            "Dialog",
            "Directionality",
            "Divider",
            "Drawer",
            "DropdownButton",
            "EdgeInsets",
            "ElevatedButton",
            "Expanded",
            "ExpansionTile",
            "FilledButton",
            "Flexible",
            "FloatingActionButton",
            "Form",
            "GestureDetector",
            "GridView",
            "Hero",
            "Icon",
            "IconButton",
            "Image",
            "InkWell",
            "InputDecoration",
            "ListTile",
            "ListView",
            "MaterialApp",
            "MaterialPageRoute",
            "MediaQuery",
            "Navigator",
            "NetworkImage",
            "Opacity",
            "OutlinedButton",
            "Padding",
            "PageView",
            "Placeholder",
            "Positioned",
            "ProgressIndicator",
            "Radio",
            "RefreshIndicator",
            "Row",
            "SafeArea",
            "Scaffold",
            "ScrollView",
            "Semantics",
            "SingleChildScrollView",
            "SizedBox",
            "Slider",
            "SnackBar",
            "Spacer",
            "Stack",
            "State",
            "StatefulWidget",
            "StatelessWidget",
            "Switch",
            "Tab",
            "TabBar",
            "TabBarView",
            "Text",
            "TextButton",
            "TextField",
            "TextFormField",
            "TextStyle",
            "Theme",
            "ThemeData",
            "Tooltip",
            "Visibility",
            "Widget",
            "Wrap",
        )

    /**
     * Splits a free form name into word parts on non alphanumeric
     * boundaries and camelCase humps.
     */
    public fun words(name: String): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()

        fun flush() {
            if (current.isNotEmpty()) {
                parts += current.toString()
                current.clear()
            }
        }
        for (index in name.indices) {
            val ch = name[index]
            when {
                ch.isLetterOrDigit() -> {
                    val previous = if (index > 0) name[index - 1] else ' '
                    val next = if (index + 1 < name.length) name[index + 1] else ' '
                    val hump =
                        current.isNotEmpty() &&
                            ch.isUpperCase() &&
                            (
                                previous.isLowerCase() ||
                                    previous.isDigit() ||
                                    (previous.isUpperCase() && next.isLowerCase())
                            )
                    if (hump) flush()
                    current.append(ch)
                }

                else -> {
                    flush()
                }
            }
        }
        flush()
        return parts
    }

    /**
     * UpperCamelCase class name for [name], for example `home screen`
     * becomes `HomeScreen`. Returns [fallback] when the name has no usable
     * letters, and prefixes a leading digit with [fallback] as well because
     * Dart identifiers cannot start with a digit.
     */
    public fun className(
        name: String,
        fallback: String = "Generated",
    ): String {
        val parts = words(name)
        if (parts.isEmpty()) return fallback
        val joined =
            parts.joinToString("") { part ->
                part.lowercase().replaceFirstChar { it.uppercaseChar() }
            }
        if (joined.first().isDigit()) return fallback + joined
        return joined
    }

    /**
     * lowerCamelCase identifier for [name]. Reserved words gain a trailing
     * `Value` so `class` becomes `classValue` instead of invalid Dart.
     */
    public fun identifier(
        name: String,
        fallback: String = "value",
    ): String {
        val parts = words(name)
        if (parts.isEmpty()) return fallback
        val first = parts.first().lowercase()
        val rest =
            parts.drop(1).joinToString("") { part ->
                part.lowercase().replaceFirstChar { it.uppercaseChar() }
            }
        var result = first + rest
        if (result.first().isDigit()) result = fallback + result.replaceFirstChar { it.uppercaseChar() }
        if (result in reservedWords) result += "Value"
        return result
    }

    /**
     * snake_case file base name without extension, for example
     * `HomeScreen` becomes `home_screen`.
     */
    public fun fileBase(
        name: String,
        fallback: String = "generated",
    ): String {
        val parts = words(name)
        if (parts.isEmpty()) return fallback
        val joined = parts.joinToString("_") { it.lowercase() }
        return if (joined.first().isDigit()) "${fallback}_$joined" else joined
    }

    /**
     * Title Case display text for [name].
     */
    public fun titleCase(name: String): String =
        words(name).joinToString(" ") { part ->
            part.lowercase().replaceFirstChar { it.uppercaseChar() }
        }

    /**
     * Normalises a screen route: ensures a leading slash, lowercases static
     * segments, converts spaces to dashes and removes duplicate slashes.
     * Parameter segments such as `:id` are kept as identifiers.
     */
    public fun route(
        raw: String,
        fallbackName: String,
    ): String {
        val source = raw.trim().ifEmpty { fallbackName }
        val segments =
            source.split('/').mapNotNull { segment ->
                val trimmed = segment.trim()
                when {
                    trimmed.isEmpty() -> {
                        null
                    }

                    trimmed.startsWith(":") -> {
                        ":" + identifier(trimmed.drop(1), "id")
                    }

                    else -> {
                        words(trimmed)
                            .joinToString("-") { it.lowercase() }
                            .ifEmpty { null }
                    }
                }
            }
        if (segments.isEmpty()) return "/"
        return "/" + segments.joinToString("/")
    }

    /**
     * Route constant name for a route, for example `/user/:id` becomes
     * `userById` and `/` becomes `root`.
     */
    public fun routeConstant(route: String): String {
        val segments = route.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty()) return "root"
        val parts = mutableListOf<String>()
        for (segment in segments) {
            if (segment.startsWith(":")) {
                parts += "by"
                parts += segment.drop(1)
            } else {
                parts += words(segment)
            }
        }
        return identifier(parts.joinToString(" "), "root")
    }

    /**
     * True when [name] is already a valid Dart identifier that needs no
     * rewriting.
     */
    public fun isValidIdentifier(name: String): Boolean {
        if (name.isEmpty()) return false
        if (!name.first().isLetter() && name.first() != '_') return false
        if (!name.all { it.isLetterOrDigit() || it == '_' || it == '$' }) return false
        return name !in reservedWords
    }

    /**
     * Private field name for a public [name], for example `counter`
     * becomes `_counter`.
     */
    public fun privateName(name: String): String = "_" + identifier(name)

    /**
     * Setter method name for a state field, for example `counter` becomes
     * `setCounter`.
     */
    public fun setterName(name: String): String = "set" + className(name, "Value")

    /**
     * Controller field name for a text field bound to [name], for example
     * `email` becomes `emailController`.
     */
    public fun controllerName(name: String): String = identifier(name) + "Controller"
}

/**
 * Hands out unique Dart names inside one generated scope.
 *
 * The first request for a name wins it unchanged; later colliding requests
 * receive a numeric suffix (`homeScreen2`, `homeScreen3`, ...). Framework
 * class names can be pre-seeded so generated classes never shadow Flutter
 * widgets.
 */
public class DartNameRegistry(
    seed: Collection<String> = emptyList(),
) {
    private val taken = LinkedHashSet(seed)

    /**
     * Claims [desired] or the first free suffixed variant and returns the
     * claimed name.
     */
    public fun claim(desired: String): String {
        if (taken.add(desired)) return desired
        var suffix = 2
        while (true) {
            val candidate = "$desired$suffix"
            if (taken.add(candidate)) return candidate
            suffix++
        }
    }

    /**
     * True when [name] has already been claimed in this registry.
     */
    public fun isTaken(name: String): Boolean = name in taken

    /**
     * Every name claimed so far, in claim order.
     */
    public fun claimed(): List<String> = taken.toList()
}
