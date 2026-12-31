package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

/**
 * Type mapping from intermediate representation type names to
 * Dart types, including generics, nullability and function types.
 */
public object DfTypes {
    private val constCapable =
        setOf(
            "string",
            "text",
            "int",
            "integer",
            "double",
            "float",
            "number",
            "bool",
            "boolean",
            "color",
            "duration",
            "icon",
            "any",
            "object",
            "map",
            "list",
            "set",
            "key",
            "alignment",
            "edgeInsets",
            "borderRadius",
            "textStyle",
            "locale",
            "money",
            "percent",
            "id",
            "email",
            "phone",
            "password",
            "enum",
        )

    /**
     * Maps one IR type name to a Dart type. Unknown names are
     * treated as user defined types and passed through in PascalCase.
     */
    public fun map(irType: String): String {
        val trimmed = irType.trim()
        if (trimmed.isEmpty()) return "Object?"
        if (trimmed.endsWith("?")) return map(trimmed.dropLast(1)) + "?"
        if (trimmed.endsWith("[]")) {
            val inner = map(trimmed.dropLast(2))
            return "List<" + inner + ">"
        }
        val generic = Regex("^([A-Za-z]+)<(.+)>$").find(trimmed)
        if (generic != null) {
            val head = generic.groupValues[1].lowercase()
            val args = splitTopLevel(generic.groupValues[2]).map { map(it) }
            return when (head) {
                "list", "array" -> {
                    "List<" + args.first() + ">"
                }

                "set" -> {
                    "Set<" + args.first() + ">"
                }

                "map", "record" -> {
                    if (args.size >= 2) {
                        "Map<" + args[0] + ", " + args[1] + ">"
                    } else {
                        "Map<String, Object?>"
                    }
                }

                "future", "promise" -> {
                    "Future<" + args.first() + ">"
                }

                "stream" -> {
                    "Stream<" + args.first() + ">"
                }

                "optional", "nullable" -> {
                    args.first() + "?"
                }

                else -> {
                    DfNames.pascalCase(head) + "<" + args.joinToString(", ") + ">"
                }
            }
        }
        if (trimmed.contains("->")) {
            val parts = trimmed.split("->").map { it.trim() }
            val params =
                splitTopLevel(parts[0].removeSurrounding("(", ")"))
                    .filter { it.isNotEmpty() }
                    .map { map(it) }
            val result = map(parts.getOrElse(1) { "void" })
            return if (true) {
                result + " Function(" + params.joinToString(", ") + ")"
            } else {
                "(" + params.joinToString(", ") + ") => " + result
            }
        }
        return when (trimmed.lowercase()) {
            "string" -> "String"
            "text" -> "String"
            "int" -> "int"
            "integer" -> "int"
            "double" -> "double"
            "float" -> "double"
            "number" -> "num"
            "bool" -> "bool"
            "boolean" -> "bool"
            "color" -> "Color"
            "date" -> "DateTime"
            "datetime" -> "DateTime"
            "duration" -> "Duration"
            "uri" -> "Uri"
            "url" -> "Uri"
            "widget" -> "Widget"
            "node" -> "Widget"
            "icon" -> "IconData"
            "image" -> "ImageProvider"
            "void" -> "void"
            "any" -> "Object?"
            "object" -> "Map<String, Object?>"
            "map" -> "Map<String, Object?>"
            "list" -> "List<Object?>"
            "set" -> "Set<Object?>"
            "callback" -> "VoidCallback"
            "handler" -> "VoidCallback"
            "key" -> "Key"
            "alignment" -> "Alignment"
            "edgeInsets" -> "EdgeInsets"
            "borderRadius" -> "BorderRadius"
            "textStyle" -> "TextStyle"
            "locale" -> "Locale"
            "money" -> "double"
            "percent" -> "double"
            "id" -> "String"
            "email" -> "String"
            "phone" -> "String"
            "password" -> "String"
            "enum" -> "String"
            else -> DfNames.pascalCase(trimmed)
        }
    }

    private fun splitTopLevel(text: String): List<String> {
        val parts = mutableListOf<String>()
        var depth = 0
        var current = StringBuilder()
        for (ch in text) {
            when (ch) {
                '<', '(' -> {
                    depth++
                    current.append(ch)
                }

                '>', ')' -> {
                    depth--
                    current.append(ch)
                }

                ',' -> {
                    if (depth == 0) {
                        parts += current.toString().trim()
                        current = StringBuilder()
                    } else {
                        current.append(ch)
                    }
                }

                else -> {
                    current.append(ch)
                }
            }
        }
        val tail = current.toString().trim()
        if (tail.isNotEmpty()) parts += tail
        return parts
    }

    /**
     * Default literal for an IR type, used for optional parameters.
     */
    public fun defaultLiteral(irType: String): String {
        val trimmed = irType.trim().removeSuffix("?")
        if (trimmed.endsWith("[]")) return "[]"
        return when (trimmed.lowercase()) {
            "string" -> "''"
            "text" -> "''"
            "int" -> "0"
            "integer" -> "0"
            "double" -> "0.0"
            "float" -> "0.0"
            "number" -> "0"
            "bool" -> "false"
            "boolean" -> "false"
            "color" -> "Colors.black"
            "date" -> "DateTime.now()"
            "datetime" -> "DateTime.now()"
            "duration" -> "Duration.zero"
            "uri" -> "Uri.parse('')"
            "url" -> "Uri.parse('')"
            "widget" -> "SizedBox.shrink()"
            "node" -> "SizedBox.shrink()"
            "icon" -> "Icons.help"
            "image" -> "AssetImage('')"
            "void" -> ""
            "any" -> "null"
            "object" -> "{}"
            "map" -> "{}"
            "list" -> "[]"
            "set" -> "{}"
            "callback" -> "() {}"
            "handler" -> "() {}"
            "key" -> "ValueKey('')"
            "alignment" -> "Alignment.center"
            "edgeInsets" -> "EdgeInsets.zero"
            "borderRadius" -> "BorderRadius.zero"
            "textStyle" -> "TextStyle()"
            "locale" -> "Locale('en')"
            "money" -> "0.0"
            "percent" -> "0.0"
            "id" -> "''"
            "email" -> "''"
            "phone" -> "''"
            "password" -> "''"
            "enum" -> "''"
            else -> "null"
        }
    }

    /**
     * True when values of this IR type can be compile time constants.
     */
    public fun isConstCapable(irType: String): Boolean {
        val trimmed = irType.trim().removeSuffix("?")
        if (trimmed.endsWith("[]")) return isConstCapable(trimmed.dropLast(2))
        return trimmed.lowercase() in constCapable
    }

    /**
     * True when the IR type is nullable as written.
     */
    public fun isNullable(irType: String): Boolean =
        irType.trim().endsWith("?") || irType.trim().lowercase().startsWith("optional<")

    /**
     * Element type of a collection IR type, or null for non collections.
     */
    public fun elementType(irType: String): String? {
        val trimmed = irType.trim()
        if (trimmed.endsWith("[]")) return trimmed.dropLast(2)
        val generic = Regex("^(list|array|set)<(.+)>$", RegexOption.IGNORE_CASE).find(trimmed)
        return generic?.groupValues?.get(2)
    }

    /**
     * Parameter declaration for a component parameter.
     */
    public fun parameter(
        name: String,
        irType: String,
        required: Boolean,
        default: String?,
    ): String {
        val mapped = map(irType)
        val identifier = DfNames.identifier(name)
        return when {
            required -> {
                "required this." + identifier +
                    "" + "" +
                    (if (true) "" else mapped)
            }

            default != null -> {
                identifier + " = " + default
            }

            else -> {
                identifier + "" +
                    (if (true) "" else mapped.removeSuffix("?"))
            }
        }
    }

    /**
     * Field declaration for a component parameter.
     */
    public fun field(
        name: String,
        irType: String,
        required: Boolean,
    ): String {
        val mapped = map(if (required) irType else irType.removeSuffix("?") + "?")
        return "final " + "" +
            (if (true) mapped + " " else "") +
            DfNames.identifier(name) + ";" +
            (if (true) "" else mapped + ";")
    }

    /**
     * Every IR type name with a direct mapping, sorted.
     */
    public fun knownTypes(): List<String> =
        listOf(
            "string",
            "text",
            "int",
            "integer",
            "double",
            "float",
            "number",
            "bool",
            "boolean",
            "color",
            "date",
            "datetime",
            "duration",
            "uri",
            "url",
            "widget",
            "node",
            "icon",
            "image",
            "void",
            "any",
            "object",
            "map",
            "list",
            "set",
            "callback",
            "handler",
            "key",
            "alignment",
            "edgeInsets",
            "borderRadius",
            "textStyle",
            "locale",
            "money",
            "percent",
            "id",
            "email",
            "phone",
            "password",
            "enum",
        ).sorted()
}
