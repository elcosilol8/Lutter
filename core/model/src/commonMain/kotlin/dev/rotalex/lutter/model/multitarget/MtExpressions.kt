package dev.rotalex.lutter.model.multitarget

/**
 * Expression tree for conditional and computed props.
 */
public sealed interface MtExpr {
    /**
     * Literal value.
     */
    public data class Literal(
        val value: MtValue,
    ) : MtExpr

    /**
     * Binding path reference.
     */
    public data class Reference(
        val path: String,
    ) : MtExpr

    /**
     * Unary operator application.
     */
    public data class Unary(
        val operator: String,
        val operand: MtExpr,
    ) : MtExpr

    /**
     * Binary operator application.
     */
    public data class Binary(
        val operator: String,
        val left: MtExpr,
        val right: MtExpr,
    ) : MtExpr

    /**
     * Function call with argument expressions.
     */
    public data class Call(
        val function: String,
        val arguments: List<MtExpr>,
    ) : MtExpr
}

/**
 * Parse failure carrying the offset in the source text.
 */
public class MtExpressionException(
    message: String,
    public val offset: Int,
) : IllegalArgumentException(message + " at offset " + offset)

/**
 * Small expression language: literals, paths, arithmetic, comparison,
 * logic and a fixed function set. No reflection, no platform calls.
 */
public object MtExpressions {
    /**
     * Functions available to expressions.
     */
    public val functions: Set<String> =
        setOf(
            "len",
            "upper",
            "lower",
            "trim",
            "abs",
            "min",
            "max",
            "round",
            "floor",
            "ceil",
            "empty",
            "contains",
            "startsWith",
            "endsWith",
            "coalesce",
        )

    private sealed interface Token {
        data class NumberToken(
            val value: Double,
        ) : Token

        data class TextToken(
            val value: String,
        ) : Token

        data class NameToken(
            val value: String,
        ) : Token

        data class SymbolToken(
            val value: String,
        ) : Token
    }

    private fun tokenize(source: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var index = 0
        while (index < source.length) {
            val ch = source[index]
            when {
                ch.isWhitespace() -> {
                    index++
                }

                ch.isDigit() || (ch == '.' && index + 1 < source.length && source[index + 1].isDigit()) -> {
                    val start = index
                    while (index < source.length && (source[index].isDigit() || source[index] == '.')) index++
                    val text = source.substring(start, index)
                    val value =
                        text.toDoubleOrNull()
                            ?: throw MtExpressionException("Bad number " + text, start)
                    tokens.add(Token.NumberToken(value))
                }

                ch == '"' || ch == '\'' -> {
                    val quote = ch
                    index++
                    val builder = StringBuilder()
                    var closed = false
                    while (index < source.length) {
                        val current = source[index]
                        if (current == '\\' && index + 1 < source.length) {
                            builder.append(
                                when (source[index + 1]) {
                                    'n' -> '\n'
                                    't' -> '\t'
                                    else -> source[index + 1]
                                },
                            )
                            index += 2
                        } else if (current == quote) {
                            closed = true
                            index++
                            break
                        } else {
                            builder.append(current)
                            index++
                        }
                    }
                    if (!closed) throw MtExpressionException("Unterminated string", index)
                    tokens.add(Token.TextToken(builder.toString()))
                }

                ch.isLetter() || ch == '_' -> {
                    val start = index
                    while (index < source.length &&
                        (source[index].isLetterOrDigit() || source[index] == '_' || source[index] == '.')
                    ) {
                        index++
                    }
                    var name = source.substring(start, index).trimEnd('.')
                    index = start + name.length
                    while (index < source.length && source[index] == '[') {
                        val end = source.indexOf(']', index)
                        if (end < 0) throw MtExpressionException("Unclosed index", index)
                        name += source.substring(index, end + 1)
                        index = end + 1
                        if (index < source.length && source[index] == '.') {
                            val fieldStart = index + 1
                            var fieldEnd = fieldStart
                            while (fieldEnd < source.length &&
                                (source[fieldEnd].isLetterOrDigit() || source[fieldEnd] == '_')
                            ) {
                                fieldEnd++
                            }
                            name += "." + source.substring(fieldStart, fieldEnd)
                            index = fieldEnd
                        }
                    }
                    tokens.add(Token.NameToken(name))
                }

                else -> {
                    val two = if (index + 1 < source.length) source.substring(index, index + 2) else ""
                    if (two in listOf("==", "!=", ">=", "<=", "&&", "||")) {
                        tokens.add(Token.SymbolToken(two))
                        index += 2
                    } else if (ch in "+-*/%()<>!,") {
                        tokens.add(Token.SymbolToken(ch.toString()))
                        index++
                    } else {
                        throw MtExpressionException("Unexpected character " + ch, index)
                    }
                }
            }
        }
        return tokens
    }

    private class Parser(
        private val tokens: List<Token>,
    ) {
        private var position: Int = 0

        fun parseAll(): MtExpr {
            val expr = parseOr()
            if (position < tokens.size) {
                throw MtExpressionException("Trailing tokens", position)
            }
            return expr
        }

        private fun peekSymbol(): String? = (tokens.getOrNull(position) as? Token.SymbolToken)?.value

        private fun consumeSymbol(symbol: String): Boolean {
            if (peekSymbol() == symbol) {
                position++
                return true
            }
            return false
        }

        private fun expectSymbol(symbol: String) {
            if (!consumeSymbol(symbol)) {
                throw MtExpressionException("Expected " + symbol, position)
            }
        }

        private fun parseOr(): MtExpr {
            var left = parseAnd()
            while (consumeSymbol("||")) {
                left = MtExpr.Binary("||", left, parseAnd())
            }
            return left
        }

        private fun parseAnd(): MtExpr {
            var left = parseComparison()
            while (consumeSymbol("&&")) {
                left = MtExpr.Binary("&&", left, parseComparison())
            }
            return left
        }

        private fun parseComparison(): MtExpr {
            var left = parseAdditive()
            while (true) {
                val operator = peekSymbol()
                if (operator in listOf("==", "!=", ">=", "<=", ">", "<")) {
                    position++
                    left = MtExpr.Binary(operator!!, left, parseAdditive())
                } else {
                    return left
                }
            }
        }

        private fun parseAdditive(): MtExpr {
            var left = parseMultiplicative()
            while (true) {
                when {
                    consumeSymbol("+") -> left = MtExpr.Binary("+", left, parseMultiplicative())
                    consumeSymbol("-") -> left = MtExpr.Binary("-", left, parseMultiplicative())
                    else -> return left
                }
            }
        }

        private fun parseMultiplicative(): MtExpr {
            var left = parseUnary()
            while (true) {
                when {
                    consumeSymbol("*") -> left = MtExpr.Binary("*", left, parseUnary())
                    consumeSymbol("/") -> left = MtExpr.Binary("/", left, parseUnary())
                    consumeSymbol("%") -> left = MtExpr.Binary("%", left, parseUnary())
                    else -> return left
                }
            }
        }

        private fun parseUnary(): MtExpr =
            when {
                consumeSymbol("!") -> MtExpr.Unary("!", parseUnary())
                consumeSymbol("-") -> MtExpr.Unary("-", parseUnary())
                else -> parsePrimary()
            }

        private fun parsePrimary(): MtExpr {
            val token =
                tokens.getOrNull(position)
                    ?: throw MtExpressionException("Unexpected end of expression", position)
            return when (token) {
                is Token.NumberToken -> {
                    position++
                    MtExpr.Literal(MtValue.Number(token.value))
                }

                is Token.TextToken -> {
                    position++
                    MtExpr.Literal(MtValue.Text(token.value))
                }

                is Token.NameToken -> {
                    position++
                    when {
                        token.value == "true" -> {
                            MtExpr.Literal(MtValue.Bool(true))
                        }

                        token.value == "false" -> {
                            MtExpr.Literal(MtValue.Bool(false))
                        }

                        token.value == "null" -> {
                            MtExpr.Literal(MtValue.Null)
                        }

                        peekSymbol() == "(" -> {
                            position++
                            val arguments = mutableListOf<MtExpr>()
                            if (!consumeSymbol(")")) {
                                arguments.add(parseOr())
                                while (consumeSymbol(",")) arguments.add(parseOr())
                                expectSymbol(")")
                            }
                            MtExpr.Call(token.value, arguments)
                        }

                        else -> {
                            MtExpr.Reference(token.value)
                        }
                    }
                }

                is Token.SymbolToken -> {
                    if (token.value == "(") {
                        position++
                        val inner = parseOr()
                        expectSymbol(")")
                        inner
                    } else {
                        throw MtExpressionException("Unexpected symbol " + token.value, position)
                    }
                }
            }
        }
    }

    /**
     * Parses an expression, throwing MtExpressionException on failure.
     */
    public fun parse(source: String): MtExpr {
        if (source.isBlank()) throw MtExpressionException("Empty expression", 0)
        return Parser(tokenize(source)).parseAll()
    }

    /**
     * Parses an expression or returns null on failure.
     */
    public fun parseOrNull(source: String): MtExpr? =
        try {
            parse(source)
        } catch (failure: MtExpressionException) {
            null
        }

    /**
     * Binding paths referenced by an expression.
     */
    public fun references(expr: MtExpr): Set<String> =
        when (expr) {
            is MtExpr.Literal -> emptySet()
            is MtExpr.Reference -> setOf(expr.path)
            is MtExpr.Unary -> references(expr.operand)
            is MtExpr.Binary -> references(expr.left) + references(expr.right)
            is MtExpr.Call -> expr.arguments.flatMap { references(it) }.toSet()
        }

    /**
     * Function names called by an expression.
     */
    public fun calledFunctions(expr: MtExpr): Set<String> =
        when (expr) {
            is MtExpr.Call -> setOf(expr.function) + expr.arguments.flatMap { calledFunctions(it) }
            is MtExpr.Unary -> calledFunctions(expr.operand)
            is MtExpr.Binary -> calledFunctions(expr.left) + calledFunctions(expr.right)
            else -> emptySet()
        }

    /**
     * Evaluates an expression against a binding context.
     */
    public fun evaluate(
        expr: MtExpr,
        context: Map<String, MtValue> = emptyMap(),
    ): MtValue =
        when (expr) {
            is MtExpr.Literal -> expr.value
            is MtExpr.Reference -> MtBindings.resolve(expr.path, context) ?: MtValue.Null
            is MtExpr.Unary -> evaluateUnary(expr, context)
            is MtExpr.Binary -> evaluateBinary(expr, context)
            is MtExpr.Call -> evaluateCall(expr, context)
        }

    /**
     * Parses and evaluates in one call.
     */
    public fun evaluate(
        source: String,
        context: Map<String, MtValue> = emptyMap(),
    ): MtValue = evaluate(parse(source), context)

    /**
     * Evaluates a condition expression to a boolean.
     */
    public fun evaluateCondition(
        source: String,
        context: Map<String, MtValue> = emptyMap(),
    ): Boolean = evaluate(source, context).isTruthy()

    private fun evaluateUnary(
        expr: MtExpr.Unary,
        context: Map<String, MtValue>,
    ): MtValue {
        val operand = evaluate(expr.operand, context)
        return when (expr.operator) {
            "!" -> MtValue.Bool(!operand.isTruthy())
            "-" -> MtValue.Number(-(operand.asNumberOrNull() ?: 0.0))
            else -> MtValue.Null
        }
    }

    private fun evaluateBinary(
        expr: MtExpr.Binary,
        context: Map<String, MtValue>,
    ): MtValue {
        if (expr.operator == "&&") {
            val left = evaluate(expr.left, context)
            return MtValue.Bool(left.isTruthy() && evaluate(expr.right, context).isTruthy())
        }
        if (expr.operator == "||") {
            val left = evaluate(expr.left, context)
            return MtValue.Bool(left.isTruthy() || evaluate(expr.right, context).isTruthy())
        }
        val left = evaluate(expr.left, context)
        val right = evaluate(expr.right, context)
        return when (expr.operator) {
            "+" -> {
                val a = left.asNumberOrNull()
                val b = right.asNumberOrNull()
                if (a != null && b != null && left !is MtValue.Text && right !is MtValue.Text) {
                    MtValue.Number(a + b)
                } else {
                    MtValue.Text(left.display() + right.display())
                }
            }

            "-" -> {
                numeric(left, right) { a, b -> a - b }
            }

            "*" -> {
                numeric(left, right) { a, b -> a * b }
            }

            "/" -> {
                numeric(left, right) { a, b -> if (b == 0.0) Double.NaN else a / b }
            }

            "%" -> {
                numeric(left, right) { a, b -> if (b == 0.0) Double.NaN else a % b }
            }

            "==" -> {
                MtValue.Bool(valuesEqual(left, right))
            }

            "!=" -> {
                MtValue.Bool(!valuesEqual(left, right))
            }

            ">", "<", ">=", "<=" -> {
                val comparison = compareMtValues(left, right)
                MtValue.Bool(
                    when (expr.operator) {
                        ">" -> comparison > 0
                        "<" -> comparison < 0
                        ">=" -> comparison >= 0
                        else -> comparison <= 0
                    },
                )
            }

            else -> {
                MtValue.Null
            }
        }
    }

    private fun numeric(
        left: MtValue,
        right: MtValue,
        operation: (Double, Double) -> Double,
    ): MtValue {
        val a = left.asNumberOrNull() ?: return MtValue.Null
        val b = right.asNumberOrNull() ?: return MtValue.Null
        return MtValue.Number(operation(a, b))
    }

    private fun valuesEqual(
        left: MtValue,
        right: MtValue,
    ): Boolean {
        val a = left.asNumberOrNull()
        val b = right.asNumberOrNull()
        if (a != null && b != null && (left is MtValue.Number || right is MtValue.Number)) {
            return a == b
        }
        return left == right
    }

    private fun evaluateCall(
        expr: MtExpr.Call,
        context: Map<String, MtValue>,
    ): MtValue {
        val args = expr.arguments.map { evaluate(it, context) }

        fun text(index: Int): String = args.getOrNull(index)?.display() ?: ""

        fun number(index: Int): Double = args.getOrNull(index)?.asNumberOrNull() ?: 0.0
        return when (expr.function) {
            "len" -> {
                MtValue.Number(
                    when (val first = args.firstOrNull()) {
                        is MtValue.Text -> first.value.length.toDouble()
                        is MtValue.ListValue -> first.items.size.toDouble()
                        is MtValue.MapValue -> first.entries.size.toDouble()
                        else -> 0.0
                    },
                )
            }

            "upper" -> {
                MtValue.Text(text(0).uppercase())
            }

            "lower" -> {
                MtValue.Text(text(0).lowercase())
            }

            "trim" -> {
                MtValue.Text(text(0).trim())
            }

            "abs" -> {
                MtValue.Number(kotlin.math.abs(number(0)))
            }

            "min" -> {
                MtValue.Number(args.mapNotNull { it.asNumberOrNull() }.minOrNull() ?: 0.0)
            }

            "max" -> {
                MtValue.Number(args.mapNotNull { it.asNumberOrNull() }.maxOrNull() ?: 0.0)
            }

            "round" -> {
                MtValue.Number(kotlin.math.round(number(0)))
            }

            "floor" -> {
                MtValue.Number(kotlin.math.floor(number(0)))
            }

            "ceil" -> {
                MtValue.Number(kotlin.math.ceil(number(0)))
            }

            "empty" -> {
                MtValue.Bool(
                    when (val first = args.firstOrNull()) {
                        null, MtValue.Null -> true
                        is MtValue.Text -> first.value.isEmpty()
                        is MtValue.ListValue -> first.items.isEmpty()
                        is MtValue.MapValue -> first.entries.isEmpty()
                        else -> false
                    },
                )
            }

            "contains" -> {
                MtValue.Bool(text(0).contains(text(1)))
            }

            "startsWith" -> {
                MtValue.Bool(text(0).startsWith(text(1)))
            }

            "endsWith" -> {
                MtValue.Bool(text(0).endsWith(text(1)))
            }

            "coalesce" -> {
                args.firstOrNull { it != MtValue.Null } ?: MtValue.Null
            }

            else -> {
                MtValue.Null
            }
        }
    }

    /**
     * Renders an expression back to source text.
     */
    public fun render(expr: MtExpr): String =
        when (expr) {
            is MtExpr.Literal -> {
                when (val value = expr.value) {
                    is MtValue.Text -> "\"" + value.value + "\""
                    else -> value.display()
                }
            }

            is MtExpr.Reference -> {
                expr.path
            }

            is MtExpr.Unary -> {
                expr.operator + render(expr.operand)
            }

            is MtExpr.Binary -> {
                "(" + render(expr.left) + " " + expr.operator + " " + render(expr.right) + ")"
            }

            is MtExpr.Call -> {
                expr.function + "(" + expr.arguments.joinToString(", ") { render(it) } + ")"
            }
        }
}
