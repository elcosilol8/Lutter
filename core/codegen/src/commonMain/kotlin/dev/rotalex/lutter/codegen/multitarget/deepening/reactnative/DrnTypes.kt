package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

/**
 * Type mapping from intermediate representation type names to
 * TypeScript types, including generics, nullability and function types.
 */
public object DrnTypes {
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
     * Maps one IR type name to a TypeScript type. Unknown names are
     * treated as user defined types and passed through in PascalCase.
     */
    public fun map(irType: String): String {
        val trimmed = irType.trim()
        if (trimmed.isEmpty()) return "unknown"
        if (trimmed.endsWith("?")) return map(trimmed.dropLast(1)) + "?"
        if (trimmed.endsWith("[]")) {
            val inner = map(trimmed.dropLast(2))
            return "" + inner + "[]"
        }
        val generic = Regex("^([A-Za-z]+)<(.+)>$").find(trimmed)
        if (generic != null) {
            val head = generic.groupValues[1].lowercase()
            val args = splitTopLevel(generic.groupValues[2]).map { map(it) }
            return when (head) {
                "list", "array" -> {
                    "" + args.first() + "[]"
                }

                "set" -> {
                    "Set<" + args.first() + ">"
                }

                "map", "record" -> {
                    if (args.size >= 2) {
                        "Record<" + args[0] + ", " + args[1] + ">"
                    } else {
                        "Record<string, unknown>"
                    }
                }

                "future", "promise" -> {
                    "Promise<" + args.first() + ">"
                }

                "stream" -> {
                    "AsyncIterable<" + args.first() + ">"
                }

                "optional", "nullable" -> {
                    args.first() + "?"
                }

                else -> {
                    DrnNames.pascalCase(head) + "<" + args.joinToString(", ") + ">"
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
            return if (false) {
                result + " Function(" + params.joinToString(", ") + ")"
            } else {
                "(" + params.joinToString(", ") + ") => " + result
            }
        }
        return when (trimmed.lowercase()) {
            "string" -> "string"
            "text" -> "string"
            "int" -> "number"
            "integer" -> "number"
            "double" -> "number"
            "float" -> "number"
            "number" -> "number"
            "bool" -> "boolean"
            "boolean" -> "boolean"
            "color" -> "string"
            "date" -> "Date"
            "datetime" -> "Date"
            "duration" -> "number"
            "uri" -> "string"
            "url" -> "string"
            "widget" -> "ReactNode"
            "node" -> "ReactNode"
            "icon" -> "string"
            "image" -> "string"
            "void" -> "void"
            "any" -> "unknown"
            "object" -> "Record<string, unknown>"
            "map" -> "Record<string, unknown>"
            "list" -> "unknown[]"
            "set" -> "Set<unknown>"
            "callback" -> "() => void"
            "handler" -> "() => void"
            "key" -> "string"
            "alignment" -> "string"
            "edgeInsets" -> "number"
            "borderRadius" -> "number"
            "textStyle" -> "TextStyle"
            "locale" -> "string"
            "money" -> "number"
            "percent" -> "number"
            "id" -> "string"
            "email" -> "string"
            "phone" -> "string"
            "password" -> "string"
            "enum" -> "string"
            else -> DrnNames.pascalCase(trimmed)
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
            "double" -> "0"
            "float" -> "0"
            "number" -> "0"
            "bool" -> "false"
            "boolean" -> "false"
            "color" -> "'#000000'"
            "date" -> "new Date()"
            "datetime" -> "new Date()"
            "duration" -> "0"
            "uri" -> "''"
            "url" -> "''"
            "widget" -> "null"
            "node" -> "null"
            "icon" -> "'help'"
            "image" -> "''"
            "void" -> "undefined"
            "any" -> "null"
            "object" -> "{}"
            "map" -> "{}"
            "list" -> "[]"
            "set" -> "new Set()"
            "callback" -> "() => undefined"
            "handler" -> "() => undefined"
            "key" -> "''"
            "alignment" -> "'center'"
            "edgeInsets" -> "0"
            "borderRadius" -> "0"
            "textStyle" -> "{}"
            "locale" -> "'en'"
            "money" -> "0"
            "percent" -> "0"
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
        val identifier = DrnNames.identifier(name)
        return when {
            required -> {
                "" + identifier +
                    ": " + "" +
                    (if (false) "" else mapped)
            }

            default != null -> {
                identifier + " = " + default
            }

            else -> {
                identifier + "?: " +
                    (if (false) "" else mapped.removeSuffix("?"))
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
        return "readonly " + "" +
            (if (false) mapped + " " else "") +
            DrnNames.identifier(name) + ": " +
            (if (false) "" else mapped + ";")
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
