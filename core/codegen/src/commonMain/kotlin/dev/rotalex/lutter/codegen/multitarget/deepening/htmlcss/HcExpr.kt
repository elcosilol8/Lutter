package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtExpr
import dev.rotalex.lutter.model.multitarget.MtExpressions
import dev.rotalex.lutter.model.multitarget.MtValue

/** Transpilation of IR expressions to JavaScript for data bindings. */
public object HcExpr {
    /** JavaScript expression text for an IR expression tree. */
    public fun toJs(expr: MtExpr): String =
        when (expr) {
            is MtExpr.Literal -> {
                literal(expr.value)
            }

            is MtExpr.Reference -> {
                reference(expr.path)
            }

            is MtExpr.Unary -> {
                "(" + unaryOperator(expr.operator) + toJs(expr.operand) + ")"
            }

            is MtExpr.Binary -> {
                "(" + toJs(expr.left) + " " + binaryOperator(expr.operator) +
                    " " + toJs(expr.right) + ")"
            }

            is MtExpr.Call -> {
                call(expr.function, expr.arguments)
            }
        }

    /** Parses and transpiles expression source, null when unparsable. */
    public fun transpile(source: String): String? {
        val parsed = MtExpressions.parseOrNull(source) ?: return null
        return toJs(parsed)
    }

    /** JavaScript literal for an IR value. */
    public fun literal(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                "'" + HcEscape.jsString(value.value) + "'"
            }

            is MtValue.Number -> {
                HcValues.number(value.value)
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Color -> {
                "'" + HcValues.color(value.argb) + "'"
            }

            is MtValue.TokenRef -> {
                "tokens['" + HcEscape.jsString(value.name) + "']"
            }

            is MtValue.Binding -> {
                reference(value.path)
            }

            is MtValue.ListValue -> {
                "[" + value.items.joinToString(", ") { literal(it) } + "]"
            }

            is MtValue.MapValue -> {
                "{" +
                    value.entries.entries.joinToString(", ") { (key, entry) ->
                        "'" + HcEscape.jsString(key) + "': " + literal(entry)
                    } + "}"
            }

            MtValue.Null -> {
                "null"
            }
        }

    /** State access expression for a dotted binding path. */
    public fun reference(path: String): String {
        val segments = path.split('.').filter { it.isNotBlank() }
        if (segments.isEmpty()) return "state"
        val out = StringBuilder("state")
        for (segment in segments) {
            val bracket = segment.indexOf('[')
            if (bracket >= 0) {
                val name = segment.substring(0, bracket)
                val index = segment.substring(bracket + 1).removeSuffix("]")
                if (name.isNotEmpty()) out.append("?.").append(safeIdent(name))
                out.append("?.[").append(index.toIntOrNull()?.toString() ?: "0").append(']')
            } else {
                out.append("?.").append(safeIdent(segment))
            }
        }
        return out.toString()
    }

    private fun safeIdent(raw: String): String {
        val cleaned = raw.filter { it.isLetterOrDigit() || it == '_' || it == '$' }
        return if (cleaned.isEmpty() || cleaned.first().isDigit()) "_" + cleaned else cleaned
    }

    /** JavaScript unary operator for an IR operator. */
    public fun unaryOperator(operator: String): String =
        when (operator) {
            "!" -> "!"
            "-" -> "-"
            "+" -> "+"
            else -> "!"
        }

    /** JavaScript binary operator for an IR operator. */
    public fun binaryOperator(operator: String): String =
        when (operator) {
            "==" -> "==="
            "!=" -> "!=="
            "&&" -> "&&"
            "||" -> "||"
            "+", "-", "*", "/", "%", ">", "<", ">=", "<=" -> operator
            else -> "==="
        }

    /** JavaScript call for a fixed IR function. */
    public fun call(
        function: String,
        arguments: List<MtExpr>,
    ): String {
        val args = arguments.map { toJs(it) }

        fun arg(
            index: Int,
            fallback: String,
        ): String = args.getOrNull(index) ?: fallback
        return when (function) {
            "len" -> "(" + arg(0, "''") + "?.length ?? 0)"
            "upper" -> "String(" + arg(0, "''") + " ?? '').toUpperCase()"
            "lower" -> "String(" + arg(0, "''") + " ?? '').toLowerCase()"
            "trim" -> "String(" + arg(0, "''") + " ?? '').trim()"
            "abs" -> "Math.abs(" + arg(0, "0") + ")"
            "min" -> "Math.min(" + args.joinToString(", ").ifEmpty { "0" } + ")"
            "max" -> "Math.max(" + args.joinToString(", ").ifEmpty { "0" } + ")"
            "round" -> "Math.round(" + arg(0, "0") + ")"
            "floor" -> "Math.floor(" + arg(0, "0") + ")"
            "ceil" -> "Math.ceil(" + arg(0, "0") + ")"
            "empty" -> "(" + arg(0, "null") + " == null || " + arg(0, "null") + " === '')"
            "contains" -> "String(" + arg(0, "''") + " ?? '').includes(String(" + arg(1, "''") + " ?? ''))"
            "startsWith" -> "String(" + arg(0, "''") + " ?? '').startsWith(String(" + arg(1, "''") + " ?? ''))"
            "endsWith" -> "String(" + arg(0, "''") + " ?? '').endsWith(String(" + arg(1, "''") + " ?? ''))"
            "coalesce" -> "(" + args.joinToString(" ?? ").ifEmpty { "null" } + ")"
            else -> "undefined"
        }
    }

    /** Binding attributes for conditional and repeat logic nodes. */
    public fun logicAttrs(
        condition: String,
        items: String,
    ): List<HcAttr> {
        val out = mutableListOf<HcAttr>()
        if (condition.isNotBlank()) {
            transpile(condition)?.let { out += HcAttr("data-if", it) }
        }
        if (items.isNotBlank()) {
            out += HcAttr("data-for", reference(items))
        }
        return out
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
}
