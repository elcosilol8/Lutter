package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtExpr
import dev.rotalex.lutter.model.multitarget.MtExpressions
import dev.rotalex.lutter.model.multitarget.MtValue

/** Transpilation of IR expressions to Swift. */
public object SwExpr {
    /** Swift expression text for an IR expression tree. */
    public fun toSwift(expr: MtExpr): String =
        when (expr) {
            is MtExpr.Literal -> SwValues.expr(expr.value)
            is MtExpr.Reference -> reference(expr.path)
            is MtExpr.Unary -> "(" + unaryOperator(expr.operator) + toSwift(expr.operand) + ")"
            is MtExpr.Binary -> binary(expr)
            is MtExpr.Call -> call(expr.function, expr.arguments)
        }

    /** Parses and transpiles expression source, null when unparsable. */
    public fun transpile(source: String): String? {
        val parsed = MtExpressions.parseOrNull(source) ?: return null
        return toSwift(parsed)
    }

    /** State access expression for a dotted binding path. */
    public fun reference(path: String): String {
        val segments = path.split('.').filter { it.isNotBlank() }
        if (segments.isEmpty()) return "state"
        val out = StringBuilder()
        for ((index, segment) in segments.withIndex()) {
            val bracket = segment.indexOf('[')
            val name = if (bracket >= 0) segment.substring(0, bracket) else segment
            if (name.isNotEmpty()) {
                if (index > 0 || out.isNotEmpty()) out.append('.')
                out.append(SwNames.valueName(name))
            }
            if (bracket >= 0) {
                val inner = segment.substring(bracket + 1).removeSuffix("]")
                out.append('[').append(inner.toIntOrNull()?.toString() ?: "0").append(']')
            }
        }
        return if (out.isEmpty()) "state" else out.toString()
    }

    /** Binding projection for a writable binding path. */
    public fun bindingReference(path: String): String {
        val segments = path.split('.').filter { it.isNotBlank() }
        if (segments.size == 1) return "$" + SwNames.valueName(segments.first())
        return reference(path)
    }

    /** Swift unary operator for an IR operator. */
    public fun unaryOperator(operator: String): String =
        when (operator) {
            "!" -> "!"
            "-" -> "-"
            "+" -> "+"
            else -> "!"
        }

    /** Swift binary expression with string concatenation awareness. */
    public fun binary(expr: MtExpr.Binary): String {
        val left = toSwift(expr.left)
        val right = toSwift(expr.right)
        return when (expr.operator) {
            "==" -> {
                "(" + left + " == " + right + ")"
            }

            "!=" -> {
                "(" + left + " != " + right + ")"
            }

            "&&" -> {
                "(" + left + " && " + right + ")"
            }

            "||" -> {
                "(" + left + " || " + right + ")"
            }

            "+", "-", "*", "/", "%", ">", "<", ">=", "<=" -> {
                "(" + left + " " + expr.operator + " " + right + ")"
            }

            else -> {
                "(" + left + " == " + right + ")"
            }
        }
    }

    /** Swift call for a fixed IR function. */
    public fun call(
        function: String,
        arguments: List<MtExpr>,
    ): String {
        val args = arguments.map { toSwift(it) }

        fun arg(
            index: Int,
            fallback: String,
        ): String = args.getOrNull(index) ?: fallback
        return when (function) {
            "len" -> {
                "(" + arg(0, "\"\"") + ".count)"
            }

            "upper" -> {
                "(" + arg(0, "\"\"") + ".uppercased())"
            }

            "lower" -> {
                "(" + arg(0, "\"\"") + ".lowercased())"
            }

            "trim" -> {
                "(" + arg(0, "\"\"") +
                    ".trimmingCharacters(in: .whitespacesAndNewlines))"
            }

            "abs" -> {
                "abs(" + arg(0, "0") + ")"
            }

            "min" -> {
                "min(" + args.joinToString(", ").ifEmpty { "0" } + ")"
            }

            "max" -> {
                "max(" + args.joinToString(", ").ifEmpty { "0" } + ")"
            }

            "round" -> {
                "(" + arg(0, "0") + ".rounded())"
            }

            "floor" -> {
                "(" + arg(0, "0") + ".rounded(.down))"
            }

            "ceil" -> {
                "(" + arg(0, "0") + ".rounded(.up))"
            }

            "empty" -> {
                "(" + arg(0, "\"\"") + ".isEmpty)"
            }

            "contains" -> {
                "(" + arg(0, "\"\"") + ".contains(" + arg(1, "\"\"") + "))"
            }

            "startsWith" -> {
                "(" + arg(0, "\"\"") + ".hasPrefix(" + arg(1, "\"\"") + "))"
            }

            "endsWith" -> {
                "(" + arg(0, "\"\"") + ".hasSuffix(" + arg(1, "\"\"") + "))"
            }

            "coalesce" -> {
                "(" + args.joinToString(" ?? ").ifEmpty { "nil" } + ")"
            }

            else -> {
                "EmptyView()"
            }
        }
    }

    /** True when an expression only references literal values. */
    public fun isConstant(expr: MtExpr): Boolean =
        when (expr) {
            is MtExpr.Literal -> true
            is MtExpr.Reference -> false
            is MtExpr.Unary -> isConstant(expr.operand)
            is MtExpr.Binary -> isConstant(expr.left) && isConstant(expr.right)
            is MtExpr.Call -> expr.arguments.all { isConstant(it) }
        }

    /** Referenced binding paths in an expression. */
    public fun references(expr: MtExpr): Set<String> = MtExpressions.references(expr)

    /** Action closure body for an action name prop. */
    public fun actionBody(action: String): String {
        if (action.isBlank()) return ""
        val name = SwNames.valueName(action)
        return name + "()"
    }

    /** Literal value when an expression is a plain literal. */
    public fun literalValue(expr: MtExpr): MtValue? = (expr as? MtExpr.Literal)?.value
}
