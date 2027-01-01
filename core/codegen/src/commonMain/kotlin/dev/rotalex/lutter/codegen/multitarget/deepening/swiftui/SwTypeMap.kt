package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtValue

/** Mapping of IR type names to Swift types and default values. */
public object SwTypeMap {
    /** Swift type for an IR type name, handling optionals and collections. */
    public fun swiftType(irType: String): String {
        val trimmed = irType.trim()
        if (trimmed.endsWith("?")) {
            return swiftType(trimmed.dropLast(1)) + "?"
        }
        if (trimmed.startsWith("List<") && trimmed.endsWith(">")) {
            return "[" + swiftType(trimmed.substring(5, trimmed.length - 1)) + "]"
        }
        if (trimmed.startsWith("Map<") && trimmed.endsWith(">")) {
            val inner = trimmed.substring(4, trimmed.length - 1)
            val comma = topLevelComma(inner)
            if (comma > 0) {
                return "[" + swiftType(inner.substring(0, comma)) + ": " +
                    swiftType(inner.substring(comma + 1)) + "]"
            }
        }
        if (trimmed.startsWith("Set<") && trimmed.endsWith(">")) {
            return "Set<" + swiftType(trimmed.substring(4, trimmed.length - 1)) + ">"
        }
        return when (trimmed) {
            "String", "Text", "string" -> "String"
            "Int", "Integer", "Long", "int" -> "Int"
            "Double", "Float", "Number", "double" -> "Double"
            "Boolean", "Bool", "bool" -> "Bool"
            "Color" -> "Color"
            "Date", "DateTime", "Instant" -> "Date"
            "Url", "URL", "Uri" -> "URL"
            "Image" -> "Image"
            "Unit", "Void" -> "Void"
            "Any" -> "Any"
            "Dp", "Dimension" -> "CGFloat"
            "Duration" -> "Duration"
            else -> SwNames.typeName(trimmed)
        }
    }

    private fun topLevelComma(text: String): Int {
        var depth = 0
        for ((index, ch) in text.withIndex()) {
            when (ch) {
                '<' -> depth++
                '>' -> depth--
                ',' -> if (depth == 0) return index
            }
        }
        return -1
    }

    /** Default Swift value expression for an IR type. */
    public fun defaultValue(irType: String): String {
        val trimmed = irType.trim()
        if (trimmed.endsWith("?")) return "nil"
        if (trimmed.startsWith("List<")) return "[]"
        if (trimmed.startsWith("Map<")) return "[:]"
        if (trimmed.startsWith("Set<")) return "[]"
        return when (swiftType(trimmed)) {
            "String" -> "\"\""
            "Int" -> "0"
            "Double", "CGFloat" -> "0"
            "Bool" -> "false"
            "Color" -> "Color.primary"
            "Date" -> "Date()"
            "URL" -> "URL(string: \"about:blank\")!"
            else -> swiftType(trimmed) + "()"
        }
    }

    /** Swift type inferred from a literal IR value. */
    public fun inferredType(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                "String"
            }

            is MtValue.Number -> {
                if (value.value % 1.0 == 0.0) "Int" else "Double"
            }

            is MtValue.Bool -> {
                "Bool"
            }

            is MtValue.Color -> {
                "Color"
            }

            is MtValue.TokenRef -> {
                "Color"
            }

            is MtValue.Binding -> {
                "String"
            }

            is MtValue.ListValue -> {
                val element = value.items.firstOrNull()?.let { inferredType(it) } ?: "String"
                "[" + element + "]"
            }

            is MtValue.MapValue -> {
                "[String: String]"
            }

            MtValue.Null -> {
                "String?"
            }
        }

    /** True when a type is a value type safe for @State storage. */
    public fun isStateSafe(irType: String): Boolean =
        swiftType(irType) in setOf("String", "Int", "Double", "Bool", "Color", "Date", "CGFloat") ||
            irType.trim().startsWith("List<") ||
            irType.trim().endsWith("?")

    /** Parameter declaration for a component parameter. */
    public fun parameterDecl(
        param: MtParam,
        binding: Boolean = false,
    ): String {
        val name = SwNames.valueName(param.name)
        val type = swiftType(param.type)
        if (binding) return "@Binding var " + name + ": " + type
        val default = param.default
        return if (default != null) {
            "var " + name + ": " + type + " = " + SwValues.expr(default)
        } else if (!param.required) {
            "var " + name + ": " + type + " = " + defaultValue(param.type)
        } else {
            "let " + name + ": " + type
        }
    }

    /** Call-site argument for a component parameter value. */
    public fun argument(
        param: MtParam,
        value: MtValue?,
    ): String {
        val name = SwNames.valueName(param.name)
        val rendered = if (value == null) defaultValue(param.type) else SwValues.expr(value)
        return name + ": " + rendered
    }

    /** True when a parameter should be a binding because it is two-way. */
    public fun isTwoWay(param: MtParam): Boolean =
        param.name.startsWith("on") ||
            param.type.contains("Binding") ||
            param.name in setOf("value", "checked", "selected", "text", "isPresented")
}
