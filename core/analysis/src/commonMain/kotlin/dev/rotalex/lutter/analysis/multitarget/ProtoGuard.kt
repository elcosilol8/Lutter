package dev.rotalex.lutter.analysis.multitarget

/**
 * Parsed guard expression tree.
 */
public sealed interface GuardExpr {
    /**
     * Literal value.
     */
    public data class Literal(
        val value: ProtoValue,
    ) : GuardExpr

    /**
     * Variable reference.
     */
    public data class Variable(
        val name: String,
    ) : GuardExpr

    /**
     * Logical negation.
     */
    public data class Not(
        val inner: GuardExpr,
    ) : GuardExpr

    /**
     * Logical conjunction.
     */
    public data class And(
        val left: GuardExpr,
        val right: GuardExpr,
    ) : GuardExpr

    /**
     * Logical disjunction.
     */
    public data class Or(
        val left: GuardExpr,
        val right: GuardExpr,
    ) : GuardExpr

    /**
     * Comparison between two operands.
     */
    public data class Compare(
        val left: GuardExpr,
        val operator: String,
        val right: GuardExpr,
    ) : GuardExpr

    /**
     * Arithmetic between two operands.
     */
    public data class Arithmetic(
        val left: GuardExpr,
        val operator: String,
        val right: GuardExpr,
    ) : GuardExpr

    /**
     * Built in function call such as len, empty, contains, startsWith or lower.
     */
    public data class Call(
        val name: String,
        val arguments: List<GuardExpr>,
    ) : GuardExpr

    /**
     * Every variable name referenced by this expression.
     */
    public fun variables(): Set<String> =
        when (this) {
            is Literal -> emptySet()
            is Variable -> setOf(name)
            is Not -> inner.variables()
            is And -> left.variables() + right.variables()
            is Or -> left.variables() + right.variables()
            is Compare -> left.variables() + right.variables()
            is Arithmetic -> left.variables() + right.variables()
            is Call -> arguments.flatMap { it.variables() }.toSet()
        }

    /**
     * Evaluates this expression against variable values.
     */
    public fun evaluate(variables: Map<String, ProtoValue>): ProtoValue =
        when (this) {
            is Literal -> value
            is Variable -> variables[name] ?: ProtoValue.Null
            is Not -> ProtoValue.Bool(!inner.evaluate(variables).truthy())
            is And -> ProtoValue.Bool(left.evaluate(variables).truthy() && right.evaluate(variables).truthy())
            is Or -> ProtoValue.Bool(left.evaluate(variables).truthy() || right.evaluate(variables).truthy())
            is Compare -> ProtoValue.Bool(compareValues(left.evaluate(variables), operator, right.evaluate(variables)))
            is Arithmetic -> arithmeticValues(left.evaluate(variables), operator, right.evaluate(variables))
            is Call -> callFunction(name, arguments.map { it.evaluate(variables) })
        }

    /**
     * Canonical printed form with explicit parentheses.
     */
    public fun print(): String =
        when (this) {
            is Literal -> {
                when (value) {
                    is ProtoValue.Text -> "'" + value.value.replace("'", "\\'") + "'"
                    else -> value.display().ifEmpty { "null" }
                }
            }

            is Variable -> {
                name
            }

            is Not -> {
                "!(" + inner.print() + ")"
            }

            is And -> {
                "(" + left.print() + " && " + right.print() + ")"
            }

            is Or -> {
                "(" + left.print() + " || " + right.print() + ")"
            }

            is Compare -> {
                "(" + left.print() + " " + operator + " " + right.print() + ")"
            }

            is Arithmetic -> {
                "(" + left.print() + " " + operator + " " + right.print() + ")"
            }

            is Call -> {
                name + "(" + arguments.joinToString(", ") { it.print() } + ")"
            }
        }
}

/**
 * Compares two prototype values with a guard operator.
 */
public fun compareValues(
    left: ProtoValue,
    operator: String,
    right: ProtoValue,
): Boolean {
    val leftNumber = left.asNumber()
    val rightNumber = right.asNumber()
    return when (operator) {
        "==" -> {
            valuesEqual(left, right)
        }

        "!=" -> {
            !valuesEqual(left, right)
        }

        "<" -> {
            if (leftNumber != null &&
                rightNumber != null
            ) {
                leftNumber < rightNumber
            } else {
                left.display() < right.display()
            }
        }

        "<=" -> {
            if (leftNumber != null &&
                rightNumber != null
            ) {
                leftNumber <= rightNumber
            } else {
                left.display() <= right.display()
            }
        }

        ">" -> {
            if (leftNumber != null &&
                rightNumber != null
            ) {
                leftNumber > rightNumber
            } else {
                left.display() > right.display()
            }
        }

        ">=" -> {
            if (leftNumber != null &&
                rightNumber != null
            ) {
                leftNumber >= rightNumber
            } else {
                left.display() >= right.display()
            }
        }

        else -> {
            false
        }
    }
}

/**
 * Structural equality with numeric coercion between text and number.
 */
public fun valuesEqual(
    left: ProtoValue,
    right: ProtoValue,
): Boolean {
    if (left == right) return true
    val leftNumber = left.asNumber()
    val rightNumber = right.asNumber()
    if (leftNumber != null && rightNumber != null) return leftNumber == rightNumber
    return left.display() == right.display()
}

/**
 * Applies an arithmetic operator; text plus concatenates, division by zero yields null.
 */
public fun arithmeticValues(
    left: ProtoValue,
    operator: String,
    right: ProtoValue,
): ProtoValue {
    if (operator == "+" && (left is ProtoValue.Text || right is ProtoValue.Text)) {
        return ProtoValue.Text(left.display() + right.display())
    }
    val a = left.asNumber() ?: return ProtoValue.Null
    val b = right.asNumber() ?: return ProtoValue.Null
    return when (operator) {
        "+" -> ProtoValue.Number(a + b)
        "-" -> ProtoValue.Number(a - b)
        "*" -> ProtoValue.Number(a * b)
        "/" -> if (b == 0.0) ProtoValue.Null else ProtoValue.Number(a / b)
        "%" -> if (b == 0.0) ProtoValue.Null else ProtoValue.Number(a % b)
        else -> ProtoValue.Null
    }
}

/**
 * Evaluates a built in guard function.
 */
public fun callFunction(
    name: String,
    arguments: List<ProtoValue>,
): ProtoValue {
    val first = arguments.getOrNull(0) ?: ProtoValue.Null
    val second = arguments.getOrNull(1) ?: ProtoValue.Null
    return when (name) {
        "len" -> ProtoValue.Number(first.display().length.toDouble())
        "empty" -> ProtoValue.Bool(first.display().isEmpty())
        "notEmpty" -> ProtoValue.Bool(first.display().isNotEmpty())
        "contains" -> ProtoValue.Bool(first.display().contains(second.display()))
        "startsWith" -> ProtoValue.Bool(first.display().startsWith(second.display()))
        "endsWith" -> ProtoValue.Bool(first.display().endsWith(second.display()))
        "lower" -> ProtoValue.Text(first.display().lowercase())
        "upper" -> ProtoValue.Text(first.display().uppercase())
        "trim" -> ProtoValue.Text(first.display().trim())
        "abs" -> ProtoValue.Number(kotlin.math.abs(first.asNumber() ?: 0.0))
        "min" -> ProtoValue.Number(minOf(first.asNumber() ?: 0.0, second.asNumber() ?: 0.0))
        "max" -> ProtoValue.Number(maxOf(first.asNumber() ?: 0.0, second.asNumber() ?: 0.0))
        "isNull" -> ProtoValue.Bool(first == ProtoValue.Null)
        "truthy" -> ProtoValue.Bool(first.truthy())
        else -> ProtoValue.Null
    }
}

/**
 * Names of built in guard functions accepted by the parser.
 */
public val GUARD_FUNCTIONS: Set<String> =
    setOf(
        "len",
        "empty",
        "notEmpty",
        "contains",
        "startsWith",
        "endsWith",
        "lower",
        "upper",
        "trim",
        "abs",
        "min",
        "max",
        "isNull",
        "truthy",
    )

/**
 * Outcome of parsing a guard expression.
 */
public data class GuardParseResult(
    val expression: GuardExpr? = null,
    val error: String = "",
    val errorPosition: Int = -1,
) {
    /**
     * Returns true when parsing succeeded.
     */
    public fun isOk(): Boolean = expression != null
}

/**
 * Recursive descent parser for guard expressions.
 *
 * Grammar, weakest to strongest: or, and, comparison, additive,
 * multiplicative, unary, primary. Primaries are literals, variables,
 * function calls and parenthesised expressions.
 */
public class GuardParser(
    private val source: String,
) {
    private var position: Int = 0

    /**
     * Parses the whole source, requiring full consumption.
     */
    public fun parse(): GuardParseResult {
        if (source.isBlank()) return GuardParseResult(error = "empty guard", errorPosition = 0)
        return try {
            val expr = parseOr()
            skipSpaces()
            if (position < source.length) {
                GuardParseResult(error = "unexpected trailing input", errorPosition = position)
            } else {
                GuardParseResult(expression = expr)
            }
        } catch (failure: GuardFailure) {
            GuardParseResult(error = failure.message ?: "parse error", errorPosition = failure.at)
        }
    }

    private class GuardFailure(
        message: String,
        val at: Int,
    ) : Exception(message)

    private fun fail(message: String): Nothing = throw GuardFailure(message, position)

    private fun skipSpaces() {
        while (position < source.length && source[position].isWhitespace()) position++
    }

    private fun peek(): Char? {
        skipSpaces()
        return source.getOrNull(position)
    }

    private fun consume(text: String): Boolean {
        skipSpaces()
        if (source.startsWith(text, position)) {
            position += text.length
            return true
        }
        return false
    }

    private fun expect(text: String) {
        if (!consume(text)) fail("expected " + text)
    }

    private fun parseOr(): GuardExpr {
        var left = parseAnd()
        while (true) {
            if (consume("||") || consumeWord("or")) {
                left = GuardExpr.Or(left, parseAnd())
            } else {
                return left
            }
        }
    }

    private fun parseAnd(): GuardExpr {
        var left = parseComparison()
        while (true) {
            if (consume("&&") || consumeWord("and")) {
                left = GuardExpr.And(left, parseComparison())
            } else {
                return left
            }
        }
    }

    private fun consumeWord(word: String): Boolean {
        skipSpaces()
        if (!source.startsWith(word, position)) return false
        val after = source.getOrNull(position + word.length)
        if (after != null && (after.isLetterOrDigit() || after == '_')) return false
        position += word.length
        return true
    }

    private fun parseComparison(): GuardExpr {
        val left = parseAdditive()
        for (operator in listOf("==", "!=", "<=", ">=", "<", ">")) {
            if (consume(operator)) {
                return GuardExpr.Compare(left, operator, parseAdditive())
            }
        }
        return left
    }

    private fun parseAdditive(): GuardExpr {
        var left = parseMultiplicative()
        while (true) {
            when {
                consume("+") -> left = GuardExpr.Arithmetic(left, "+", parseMultiplicative())
                consume("-") -> left = GuardExpr.Arithmetic(left, "-", parseMultiplicative())
                else -> return left
            }
        }
    }

    private fun parseMultiplicative(): GuardExpr {
        var left = parseUnary()
        while (true) {
            when {
                consume("*") -> left = GuardExpr.Arithmetic(left, "*", parseUnary())
                consume("/") -> left = GuardExpr.Arithmetic(left, "/", parseUnary())
                consume("%") -> left = GuardExpr.Arithmetic(left, "%", parseUnary())
                else -> return left
            }
        }
    }

    private fun parseUnary(): GuardExpr {
        if (consume("!")) return GuardExpr.Not(parseUnary())
        if (consume("-")) return GuardExpr.Arithmetic(GuardExpr.Literal(ProtoValue.Number(0.0)), "-", parseUnary())
        return parsePrimary()
    }

    private fun parsePrimary(): GuardExpr {
        val current = peek() ?: fail("unexpected end of guard")
        return when {
            current == '(' -> {
                position++
                val inner = parseOr()
                expect(")")
                inner
            }

            current == '\'' || current == '"' -> {
                GuardExpr.Literal(ProtoValue.Text(parseQuoted(current)))
            }

            current.isDigit() || current == '.' -> {
                GuardExpr.Literal(ProtoValue.Number(parseNumber()))
            }

            current.isLetter() || current == '_' -> {
                parseIdentifierOrCall()
            }

            else -> {
                fail("unexpected character " + current)
            }
        }
    }

    private fun parseQuoted(quote: Char): String {
        position++
        val builder = StringBuilder()
        while (position < source.length) {
            val current = source[position]
            position++
            when {
                current == '\\' && position < source.length -> {
                    builder.append(source[position])
                    position++
                }

                current == quote -> {
                    return builder.toString()
                }

                else -> {
                    builder.append(current)
                }
            }
        }
        fail("unterminated string literal")
    }

    private fun parseNumber(): Double {
        val start = position
        var sawDot = false
        while (position < source.length) {
            val current = source[position]
            if (current.isDigit()) {
                position++
            } else if (current == '.' && !sawDot) {
                sawDot = true
                position++
            } else {
                break
            }
        }
        return source.substring(start, position).toDoubleOrNull() ?: fail("invalid number")
    }

    private fun parseIdentifierOrCall(): GuardExpr {
        val start = position
        while (position < source.length &&
            (source[position].isLetterOrDigit() || source[position] == '_' || source[position] == '.')
        ) {
            position++
        }
        val name = source.substring(start, position)
        return when (name) {
            "true" -> {
                GuardExpr.Literal(ProtoValue.Bool(true))
            }

            "false" -> {
                GuardExpr.Literal(ProtoValue.Bool(false))
            }

            "null" -> {
                GuardExpr.Literal(ProtoValue.Null)
            }

            else -> {
                if (peek() == '(') {
                    position++
                    val arguments = mutableListOf<GuardExpr>()
                    if (peek() != ')') {
                        arguments += parseOr()
                        while (consume(",")) {
                            arguments += parseOr()
                        }
                    }
                    expect(")")
                    if (name !in GUARD_FUNCTIONS) fail("unknown function " + name)
                    GuardExpr.Call(name, arguments)
                } else {
                    GuardExpr.Variable(name)
                }
            }
        }
    }
}

/**
 * Parses and evaluates a guard; blank guards always pass, broken guards never pass.
 */
public fun evaluateGuard(
    guard: String,
    variables: Map<String, ProtoValue>,
): Boolean {
    if (guard.isBlank()) return true
    val parsed = GuardParser(guard).parse()
    val expression = parsed.expression ?: return false
    return expression.evaluate(variables).truthy()
}

/**
 * Variables referenced by a guard, empty when the guard does not parse.
 */
public fun guardVariables(guard: String): Set<String> {
    if (guard.isBlank()) return emptySet()
    return GuardParser(guard).parse().expression?.variables() ?: emptySet()
}

/**
 * Validates a guard against declared variables, returning diagnostics.
 */
public fun validateGuard(
    guard: String,
    declared: Set<String>,
    edgeId: String? = null,
): List<ProtoDiagnostic> {
    if (guard.isBlank()) return emptyList()
    val parsed = GuardParser(guard).parse()
    val expression =
        parsed.expression
            ?: return listOf(
                ProtoDiagnostic(
                    code = "PROTO_GUARD_PARSE",
                    severity = ProtoSeverity.ERROR,
                    message = "Guard does not parse at " + parsed.errorPosition + ": " + parsed.error,
                    edgeId = edgeId,
                ),
            )
    return expression
        .variables()
        .filter { it.substringBefore('.') !in declared }
        .sorted()
        .map { name ->
            ProtoDiagnostic(
                code = "PROTO_GUARD_UNKNOWN_VARIABLE",
                severity = ProtoSeverity.WARNING,
                message = "Guard references undeclared variable " + name,
                edgeId = edgeId,
            )
        }
}
