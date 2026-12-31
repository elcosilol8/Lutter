package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Simple expression language for bindings and conditions.
 * Grammar, lowest to highest precedence: ternary, or, and, equality,
 * comparison, addition, multiplication, unary, postfix path access,
 * primary. Primaries are literals, paths, function calls and
 * parenthesized expressions. Evaluation never throws: unknown paths
 * yield null and unknown functions yield null with a diagnostic.
 *
 * Binary operators supported by the expression language.
 */
public enum class MtBinaryOp {
    Add,
    Subtract,
    Multiply,
    Divide,
    Modulo,
    Power,
    Equal,
    NotEqual,
    Less,
    LessOrEqual,
    Greater,
    GreaterOrEqual,
    And,
    Or,
}

/**
 * Unary operators supported by the expression language.
 */
public enum class MtUnaryOp { Negate, Not, Plus }

/**
 * Parsed expression tree. Produced by [MtExpressionParser].
 */
public sealed interface MtExpr {
    /**
     * Constant value.
     */
    public data class Literal(
        public val value: MtValue,
    ) : MtExpr

    /**
     * State path read, for example user.name or items[0].
     */
    public data class Path(
        public val path: String,
    ) : MtExpr

    /**
     * Binary operation.
     */
    public data class Binary(
        public val op: MtBinaryOp,
        public val left: MtExpr,
        public val right: MtExpr,
    ) : MtExpr

    /**
     * Unary operation.
     */
    public data class Unary(
        public val op: MtUnaryOp,
        public val operand: MtExpr,
    ) : MtExpr

    /**
     * Conditional expression, condition then branch else branch.
     */
    public data class Ternary(
        public val condition: MtExpr,
        public val thenBranch: MtExpr,
        public val elseBranch: MtExpr,
    ) : MtExpr

    /**
     * Function call by name with argument expressions.
     */
    public data class Call(
        public val name: String,
        public val args: List<MtExpr>,
    ) : MtExpr

    /**
     * Member or index access on a computed value.
     */
    public data class Access(
        public val target: MtExpr,
        public val segment: MtPathSegment,
    ) : MtExpr

    /**
     * List literal.
     */
    public data class ListLiteral(
        public val items: List<MtExpr>,
    ) : MtExpr
}

/**
 * Environment an expression evaluates against: path lookup,
 * local variables that shadow state, and a diagnostics sink.
 */
public class MtEvalEnv(
    public val lookup: (String) -> MtValue,
    public val locals: Map<String, MtValue> = emptyMap(),
    public val diagnostics: MutableList<String>? = null,
) {
    /**
     * Resolves a path, locals first, then the state lookup.
     */
    public fun resolve(path: String): MtValue {
        val segments = parseMtPath(path)
        val head = segments.firstOrNull() as? MtPathSegment.Key
        if (head != null && locals.containsKey(head.name)) {
            val base = locals.getValue(head.name)
            if (segments.size == 1) return base
            val rest = renderMtPath(segments.drop(1))
            return base.readPath(rest)
        }
        return lookup(path)
    }

    /**
     * Returns a copy with extra local variables.
     */
    public fun withLocals(extra: Map<String, MtValue>): MtEvalEnv = MtEvalEnv(lookup, locals + extra, diagnostics)

    /**
     * Records a non-fatal evaluation problem.
     */
    public fun report(message: String) {
        diagnostics?.add(message)
    }
}

/**
 * Token kinds produced by the expression lexer.
 */
public enum class MtTokenKind {
    Number,
    Text,
    Identifier,
    Operator,
    LeftParen,
    RightParen,
    LeftBracket,
    RightBracket,
    Comma,
    Question,
    Colon,
    Dot,
    End,
}

/**
 * One lexical token with its source position.
 */
public data class MtToken(
    public val kind: MtTokenKind,
    public val text: String,
    public val position: Int,
)

/**
 * Lexer for the expression language. Whitespace is skipped;
 * unknown characters become operator tokens so the parser can report
 * them instead of the lexer throwing.
 */
public object MtExpressionLexer {
    /**
     * Tokenizes [source], always ending with an End token.
     */
    public fun tokenize(source: String): List<MtToken> {
        val tokens = mutableListOf<MtToken>()
        var i = 0
        while (i < source.length) {
            val c = source[i]
            when {
                c.isWhitespace() -> {
                    i++
                }

                c.isDigit() || (c == '.' && i + 1 < source.length && source[i + 1].isDigit()) -> {
                    var j = i
                    var seenDot = false
                    while (j < source.length && (source[j].isDigit() || (source[j] == '.' && !seenDot))) {
                        if (source[j] == '.') seenDot = true
                        j++
                    }
                    tokens += MtToken(MtTokenKind.Number, source.substring(i, j), i)
                    i = j
                }

                c == '"' || c == '\'' -> {
                    var j = i + 1
                    val out = StringBuilder()
                    while (j < source.length && source[j] != c) {
                        if (source[j] == '\\' && j + 1 < source.length) {
                            out.append(source[j]).append(source[j + 1])
                            j += 2
                        } else {
                            out.append(source[j])
                            j++
                        }
                    }
                    tokens += MtToken(MtTokenKind.Text, unescapeMtText(out.toString()), i)
                    i = if (j < source.length) j + 1 else j
                }

                c.isLetter() || c == '_' || c == '$' -> {
                    var j = i
                    while (j < source.length &&
                        (source[j].isLetterOrDigit() || source[j] == '_' || source[j] == '$')
                    ) {
                        j++
                    }
                    tokens += MtToken(MtTokenKind.Identifier, source.substring(i, j), i)
                    i = j
                }

                c == '(' -> {
                    tokens += MtToken(MtTokenKind.LeftParen, "(", i)
                    i++
                }

                c == ')' -> {
                    tokens += MtToken(MtTokenKind.RightParen, ")", i)
                    i++
                }

                c == '[' -> {
                    tokens += MtToken(MtTokenKind.LeftBracket, "[", i)
                    i++
                }

                c == ']' -> {
                    tokens += MtToken(MtTokenKind.RightBracket, "]", i)
                    i++
                }

                c == ',' -> {
                    tokens += MtToken(MtTokenKind.Comma, ",", i)
                    i++
                }

                c == '?' -> {
                    tokens += MtToken(MtTokenKind.Question, "?", i)
                    i++
                }

                c == ':' -> {
                    tokens += MtToken(MtTokenKind.Colon, ":", i)
                    i++
                }

                c == '.' -> {
                    tokens += MtToken(MtTokenKind.Dot, ".", i)
                    i++
                }

                else -> {
                    val two = if (i + 1 < source.length) source.substring(i, i + 2) else ""
                    if (two in TWO_CHAR_OPERATORS) {
                        tokens += MtToken(MtTokenKind.Operator, two, i)
                        i += 2
                    } else {
                        tokens += MtToken(MtTokenKind.Operator, c.toString(), i)
                        i++
                    }
                }
            }
        }
        tokens += MtToken(MtTokenKind.End, "", source.length)
        return tokens
    }

    private val TWO_CHAR_OPERATORS: Set<String> = setOf("==", "!=", "<=", ">=", "&&", "||", "**")
}

/**
 * Parse failure with the source position that caused it.
 */
public class MtExpressionException(
    message: String,
    public val position: Int,
) : Exception(message + " at " + position)

/**
 * Recursive descent parser for the expression language.
 * One instance parses one source string; use [parse] for convenience.
 */
public class MtExpressionParser(
    private val source: String,
) {
    private val tokens: List<MtToken> = MtExpressionLexer.tokenize(source)
    private var index: Int = 0

    private fun peek(): MtToken = tokens[index]

    private fun next(): MtToken = tokens[index++]

    private fun atOperator(op: String): Boolean = peek().kind == MtTokenKind.Operator && peek().text == op

    private fun expect(
        kind: MtTokenKind,
        what: String,
    ): MtToken {
        val token = peek()
        if (token.kind != kind) {
            throw MtExpressionException("Expected " + what + " but found '" + token.text + "'", token.position)
        }
        return next()
    }

    /**
     * Parses the whole source and rejects trailing tokens.
     */
    public fun parseAll(): MtExpr {
        val expr = parseTernary()
        if (peek().kind != MtTokenKind.End) {
            throw MtExpressionException("Unexpected token '" + peek().text + "'", peek().position)
        }
        return expr
    }

    private fun parseTernary(): MtExpr {
        val condition = parseOr()
        if (peek().kind == MtTokenKind.Question) {
            next()
            val thenBranch = parseTernary()
            expect(MtTokenKind.Colon, "':' in ternary")
            val elseBranch = parseTernary()
            return MtExpr.Ternary(condition, thenBranch, elseBranch)
        }
        return condition
    }

    private fun parseOr(): MtExpr {
        var left = parseAnd()
        while (atOperator("||")) {
            next()
            left = MtExpr.Binary(MtBinaryOp.Or, left, parseAnd())
        }
        return left
    }

    private fun parseAnd(): MtExpr {
        var left = parseEquality()
        while (atOperator("&&")) {
            next()
            left = MtExpr.Binary(MtBinaryOp.And, left, parseEquality())
        }
        return left
    }

    private fun parseEquality(): MtExpr {
        var left = parseComparison()
        while (atOperator("==") || atOperator("!=")) {
            val op = if (next().text == "==") MtBinaryOp.Equal else MtBinaryOp.NotEqual
            left = MtExpr.Binary(op, left, parseComparison())
        }
        return left
    }

    private fun parseComparison(): MtExpr {
        var left = parseAdditive()
        while (true) {
            val op =
                when {
                    atOperator("<") -> MtBinaryOp.Less
                    atOperator("<=") -> MtBinaryOp.LessOrEqual
                    atOperator(">") -> MtBinaryOp.Greater
                    atOperator(">=") -> MtBinaryOp.GreaterOrEqual
                    else -> return left
                }
            next()
            left = MtExpr.Binary(op, left, parseAdditive())
        }
    }

    private fun parseAdditive(): MtExpr {
        var left = parseMultiplicative()
        while (atOperator("+") || atOperator("-")) {
            val op = if (next().text == "+") MtBinaryOp.Add else MtBinaryOp.Subtract
            left = MtExpr.Binary(op, left, parseMultiplicative())
        }
        return left
    }

    private fun parseMultiplicative(): MtExpr {
        var left = parseUnary()
        while (true) {
            val op =
                when {
                    atOperator("*") -> MtBinaryOp.Multiply
                    atOperator("/") -> MtBinaryOp.Divide
                    atOperator("%") -> MtBinaryOp.Modulo
                    atOperator("**") -> MtBinaryOp.Power
                    else -> return left
                }
            next()
            left = MtExpr.Binary(op, left, parseUnary())
        }
    }

    private fun parseUnary(): MtExpr =
        when {
            atOperator("-") -> {
                next()
                MtExpr.Unary(MtUnaryOp.Negate, parseUnary())
            }

            atOperator("!") -> {
                next()
                MtExpr.Unary(MtUnaryOp.Not, parseUnary())
            }

            atOperator("+") -> {
                next()
                MtExpr.Unary(MtUnaryOp.Plus, parseUnary())
            }

            else -> {
                parsePostfix()
            }
        }

    private fun parsePostfix(): MtExpr {
        var expr = parsePrimary()
        while (true) {
            expr =
                when (peek().kind) {
                    MtTokenKind.Dot -> {
                        next()
                        val name = expect(MtTokenKind.Identifier, "member name after '.'")
                        if (expr is MtExpr.Path) {
                            MtExpr.Path(expr.path + "." + name.text)
                        } else {
                            MtExpr.Access(expr, MtPathSegment.Key(name.text))
                        }
                    }

                    MtTokenKind.LeftBracket -> {
                        next()
                        val inside = parseTernary()
                        expect(MtTokenKind.RightBracket, "']'")
                        val literalIndex = (inside as? MtExpr.Literal)?.value as? MtValue.Number
                        val literalKey = (inside as? MtExpr.Literal)?.value as? MtValue.Text
                        when {
                            expr is MtExpr.Path && literalIndex != null -> {
                                MtExpr.Path(expr.path + "[" + literalIndex.value.toInt() + "]")
                            }

                            expr is MtExpr.Path && literalKey != null -> {
                                MtExpr.Path(expr.path + "." + literalKey.value)
                            }

                            literalIndex != null -> {
                                MtExpr.Access(expr, MtPathSegment.Index(literalIndex.value.toInt()))
                            }

                            literalKey != null -> {
                                MtExpr.Access(expr, MtPathSegment.Key(literalKey.value))
                            }

                            else -> {
                                MtExpr.Access(expr, MtPathSegment.Key(""))
                            }
                        }
                    }

                    else -> {
                        return expr
                    }
                }
        }
    }

    private fun parsePrimary(): MtExpr {
        val token = peek()
        return when (token.kind) {
            MtTokenKind.Number -> {
                next()
                MtExpr.Literal(MtValue.Number(token.text.toDoubleOrNull() ?: 0.0))
            }

            MtTokenKind.Text -> {
                next()
                MtExpr.Literal(MtValue.Text(token.text))
            }

            MtTokenKind.LeftParen -> {
                next()
                val inner = parseTernary()
                expect(MtTokenKind.RightParen, "')'")
                inner
            }

            MtTokenKind.LeftBracket -> {
                next()
                val items = mutableListOf<MtExpr>()
                if (peek().kind != MtTokenKind.RightBracket) {
                    items += parseTernary()
                    while (peek().kind == MtTokenKind.Comma) {
                        next()
                        items += parseTernary()
                    }
                }
                expect(MtTokenKind.RightBracket, "']' after list literal")
                MtExpr.ListLiteral(items)
            }

            MtTokenKind.Identifier -> {
                next()
                when (token.text) {
                    "true" -> {
                        MtExpr.Literal(MtValue.Bool(true))
                    }

                    "false" -> {
                        MtExpr.Literal(MtValue.Bool(false))
                    }

                    "null" -> {
                        MtExpr.Literal(MtValue.Null)
                    }

                    else -> {
                        if (peek().kind == MtTokenKind.LeftParen) {
                            next()
                            val args = mutableListOf<MtExpr>()
                            if (peek().kind != MtTokenKind.RightParen) {
                                args += parseTernary()
                                while (peek().kind == MtTokenKind.Comma) {
                                    next()
                                    args += parseTernary()
                                }
                            }
                            expect(MtTokenKind.RightParen, "')' after arguments")
                            MtExpr.Call(token.text, args)
                        } else {
                            MtExpr.Path(token.text)
                        }
                    }
                }
            }

            else -> {
                throw MtExpressionException(
                    "Unexpected token '" + token.text + "' in '" + source + "'",
                    token.position,
                )
            }
        }
    }

    public companion object {
        /**
         * Parses [source] or throws [MtExpressionException].
         */
        public fun parse(source: String): MtExpr = MtExpressionParser(source).parseAll()

        /**
         * Parses [source], returning null instead of throwing.
         */
        public fun parseOrNull(source: String): MtExpr? =
            try {
                parse(source)
            } catch (error: MtExpressionException) {
                null
            }
    }
}

/**
 * Evaluates a parsed expression. Short-circuit operators do
 * not evaluate the unused side, so guards like items not empty and
 * items[0] work as authors expect.
 */
public fun MtExpr.evaluate(env: MtEvalEnv): MtValue =
    when (this) {
        is MtExpr.Literal -> {
            value
        }

        is MtExpr.Path -> {
            env.resolve(path)
        }

        is MtExpr.ListLiteral -> {
            MtValue.ListValue(items.map { it.evaluate(env) })
        }

        is MtExpr.Access -> {
            val target = target.evaluate(env)
            when (segment) {
                is MtPathSegment.Key -> target.readPath(segment.name)
                is MtPathSegment.Index -> target.readPath("[" + segment.index + "]")
            }
        }

        is MtExpr.Unary -> {
            val operand = operand.evaluate(env)
            when (op) {
                MtUnaryOp.Negate -> MtValue.Number(-operand.asDouble())
                MtUnaryOp.Plus -> MtValue.Number(operand.asDouble())
                MtUnaryOp.Not -> MtValue.Bool(!operand.isTruthy())
            }
        }

        is MtExpr.Ternary -> {
            if (condition.evaluate(env).isTruthy()) thenBranch.evaluate(env) else elseBranch.evaluate(env)
        }

        is MtExpr.Binary -> {
            evaluateBinary(op, left, right, env)
        }

        is MtExpr.Call -> {
            MtExpressionFunctions.call(name, args.map { it.evaluate(env) }, env)
        }
    }

/**
 * Binary evaluation with short-circuit and and or.
 */
private fun evaluateBinary(
    op: MtBinaryOp,
    left: MtExpr,
    right: MtExpr,
    env: MtEvalEnv,
): MtValue {
    if (op == MtBinaryOp.And) {
        val l = left.evaluate(env)
        return if (!l.isTruthy()) MtValue.Bool(false) else MtValue.Bool(right.evaluate(env).isTruthy())
    }
    if (op == MtBinaryOp.Or) {
        val l = left.evaluate(env)
        return if (l.isTruthy()) MtValue.Bool(true) else MtValue.Bool(right.evaluate(env).isTruthy())
    }
    val l = left.evaluate(env)
    val r = right.evaluate(env)
    return when (op) {
        MtBinaryOp.Add -> mtAdd(l, r)
        MtBinaryOp.Subtract -> mtSubtract(l, r)
        MtBinaryOp.Multiply -> mtMultiply(l, r)
        MtBinaryOp.Divide -> mtDivide(l, r)
        MtBinaryOp.Modulo -> mtModulo(l, r)
        MtBinaryOp.Power -> MtValue.Number(l.asDouble().pow(r.asDouble()))
        MtBinaryOp.Equal -> MtValue.Bool(mtValuesEqual(l, r))
        MtBinaryOp.NotEqual -> MtValue.Bool(!mtValuesEqual(l, r))
        MtBinaryOp.Less -> MtValue.Bool(mtCompare(l, r) < 0)
        MtBinaryOp.LessOrEqual -> MtValue.Bool(mtCompare(l, r) <= 0)
        MtBinaryOp.Greater -> MtValue.Bool(mtCompare(l, r) > 0)
        MtBinaryOp.GreaterOrEqual -> MtValue.Bool(mtCompare(l, r) >= 0)
        MtBinaryOp.And, MtBinaryOp.Or -> MtValue.Null
    }
}

/**
 * All state paths an expression reads, used to decide which
 * state changes invalidate a binding.
 */
public fun MtExpr.readPaths(): Set<String> =
    when (this) {
        is MtExpr.Literal -> emptySet()
        is MtExpr.Path -> setOf(path)
        is MtExpr.ListLiteral -> items.flatMap { it.readPaths() }.toSet()
        is MtExpr.Access -> target.readPaths()
        is MtExpr.Unary -> operand.readPaths()
        is MtExpr.Ternary -> condition.readPaths() + thenBranch.readPaths() + elseBranch.readPaths()
        is MtExpr.Binary -> left.readPaths() + right.readPaths()
        is MtExpr.Call -> args.flatMap { it.readPaths() }.toSet()
    }

/**
 * Constant folding check: true when the expression reads no
 * state and calls no function, so it can be evaluated once.
 */
public fun MtExpr.isConstant(): Boolean =
    when (this) {
        is MtExpr.Literal -> true
        is MtExpr.Path -> false
        is MtExpr.Call -> false
        is MtExpr.ListLiteral -> items.all { it.isConstant() }
        is MtExpr.Access -> target.isConstant()
        is MtExpr.Unary -> operand.isConstant()
        is MtExpr.Ternary -> condition.isConstant() && thenBranch.isConstant() && elseBranch.isConstant()
        is MtExpr.Binary -> left.isConstant() && right.isConstant()
    }

/**
 * Built-in functions callable from expressions. Unknown names
 * and wrong arity yield null and record a diagnostic.
 */
public object MtExpressionFunctions {
/**
     * Names of every built-in function.
     */
    public val names: Set<String> =
        setOf(
            "len",
            "upper",
            "lower",
            "trim",
            "capitalize",
            "title",
            "abs",
            "round",
            "floor",
            "ceil",
            "sqrt",
            "min",
            "max",
            "clamp",
            "contains",
            "startsWith",
            "endsWith",
            "isEmpty",
            "isNull",
            "coalesce",
            "default",
            "string",
            "number",
            "bool",
            "join",
            "split",
            "replace",
            "substring",
            "indexOf",
            "first",
            "last",
            "sum",
            "avg",
            "count",
            "format",
            "percent",
            "plural",
            "keys",
            "values",
            "reverse",
            "sort",
            "unique",
            "take",
            "drop",
            "sign",
            "isEven",
            "isOdd",
        )

/**
     * Minimum argument count per function name.
     */
    public val minArity: Map<String, Int> =
        mapOf(
            "len" to 1,
            "upper" to 1,
            "lower" to 1,
            "trim" to 1,
            "capitalize" to 1,
            "title" to 1,
            "abs" to 1,
            "round" to 1,
            "floor" to 1,
            "ceil" to 1,
            "sqrt" to 1,
            "min" to 2,
            "max" to 2,
            "clamp" to 3,
            "contains" to 2,
            "startsWith" to 2,
            "endsWith" to 2,
            "isEmpty" to 1,
            "isNull" to 1,
            "coalesce" to 1,
            "default" to 2,
            "string" to 1,
            "number" to 1,
            "bool" to 1,
            "join" to 2,
            "split" to 2,
            "replace" to 3,
            "substring" to 2,
            "indexOf" to 2,
            "first" to 1,
            "last" to 1,
            "sum" to 1,
            "avg" to 1,
            "count" to 1,
            "format" to 2,
            "percent" to 1,
            "plural" to 3,
            "keys" to 1,
            "values" to 1,
            "reverse" to 1,
            "sort" to 1,
            "unique" to 1,
            "take" to 2,
            "drop" to 2,
            "sign" to 1,
            "isEven" to 1,
            "isOdd" to 1,
        )

/**
     * Human description per function name, for editor help.
     */
    public val descriptions: Map<String, String> =
        mapOf(
            "len" to "Length of text, list or map; zero otherwise.",
            "upper" to "Uppercases display text.",
            "lower" to "Lowercases display text.",
            "trim" to "Trims surrounding whitespace.",
            "capitalize" to "Capitalizes the first character.",
            "title" to "Capitalizes every word.",
            "abs" to "Absolute value.",
            "round" to "Rounds to the nearest whole number, or to arg two decimals.",
            "floor" to "Rounds down.",
            "ceil" to "Rounds up.",
            "sqrt" to "Square root; negative input yields null.",
            "min" to "Smallest of the numeric arguments.",
            "max" to "Largest of the numeric arguments.",
            "clamp" to "Clamps value between low and high.",
            "contains" to "Text contains substring, or list contains an equal item.",
            "startsWith" to "Text starts with the given prefix.",
            "endsWith" to "Text ends with the given suffix.",
            "isEmpty" to "True for null, empty text, list or map.",
            "isNull" to "True only for null.",
            "coalesce" to "First argument that is not null and not empty text.",
            "default" to "First argument unless null or empty, else second.",
            "string" to "Display text of the argument.",
            "number" to "Numeric coercion of the argument.",
            "bool" to "Boolean coercion of the argument.",
            "join" to "Joins list display texts with the separator.",
            "split" to "Splits text by a separator into a list.",
            "replace" to "Replaces occurrences in text.",
            "substring" to "Substring from start, optional end index.",
            "indexOf" to "Index of substring or list item, minus one when absent.",
            "first" to "First list item or text character.",
            "last" to "Last list item or text character.",
            "sum" to "Sum of numeric list items.",
            "avg" to "Average of numeric list items; empty yields zero.",
            "count" to "Alias of len for lists and maps.",
            "format" to "Formats a number with the given decimal places.",
            "percent" to "Formats a fraction as a whole percent.",
            "plural" to "Picks singular or plural text by count.",
            "keys" to "Map keys as a list of text.",
            "values" to "Map values as a list.",
            "reverse" to "Reversed list or text.",
            "sort" to "Sorted copy of a list using value ordering.",
            "unique" to "List without duplicate equal items.",
            "take" to "First count items of a list or characters of text.",
            "drop" to "List or text without the first count elements.",
            "sign" to "Minus one, zero or one by numeric sign.",
            "isEven" to "True when the whole part is even.",
            "isOdd" to "True when the whole part is odd.",
        )

/**
     * True when [name] is a built-in function.
     */
    public fun isKnown(name: String): Boolean = name in names

/**
     * Calls a built-in function by [name] with evaluated [args].
     * Returns null and reports to [env] for unknown names or low arity.
     */
    public fun call(
        name: String,
        args: List<MtValue>,
        env: MtEvalEnv,
    ): MtValue {
        val required = minArity[name]
        if (required == null) {
            env.report("Unknown expression function: " + name)
            return MtValue.Null
        }
        if (args.size < required) {
            env.report("Function " + name + " needs " + required + " arguments, got " + args.size)
            return MtValue.Null
        }
        val a = args
        return when (name) {
            "len" -> {
                when (val v = a[0]) {
                    is MtValue.Text -> {
                        MtValue.Number(
                            v.value.length
                                .toDouble(),
                        )
                    }

                    is MtValue.ListValue -> {
                        MtValue.Number(v.items.size.toDouble())
                    }

                    is MtValue
                        .MapValue,
                    -> {
                        MtValue.Number(v.entries.size.toDouble())
                    }

                    else -> {
                        MtValue.Number(0.0)
                    }
                }
            }

            "upper" -> {
                MtValue.Text(a[0].asDisplayText().uppercase())
            }

            "lower" -> {
                MtValue.Text(a[0].asDisplayText().lowercase())
            }

            "trim" -> {
                MtValue.Text(a[0].asDisplayText().trim())
            }

            "capitalize" -> {
                MtValue.Text(a[0].asDisplayText().replaceFirstChar { it.uppercaseChar() })
            }

            "title" -> {
                MtValue.Text(
                    a[0].asDisplayText().split(' ').joinToString(" ") { w ->
                        w
                            .lowercase()
                            .replaceFirstChar { it.uppercaseChar() }
                    },
                )
            }

            "abs" -> {
                MtValue.Number(abs(a[0].asDouble()))
            }

            "round" -> {
                if (a.size > 1) {
                    MtValue.Number(
                        round(
                            a[0].asDouble() *
                                pow10(
                                    a[1]
                                        .asDouble()
                                        .toInt(),
                                ),
                        ) / pow10(a[1].asDouble().toInt()),
                    )
                } else {
                    MtValue.Number(round(a[0].asDouble()))
                }
            }

            "floor" -> {
                MtValue.Number(floor(a[0].asDouble()))
            }

            "ceil" -> {
                MtValue.Number(ceil(a[0].asDouble()))
            }

            "sqrt" -> {
                if (a[0].asDouble() < 0.0) MtValue.Null else MtValue.Number(sqrt(a[0].asDouble()))
            }

            "min" -> {
                MtValue.Number(a.minOf { it.asDouble() })
            }

            "max" -> {
                MtValue.Number(a.maxOf { it.asDouble() })
            }

            "clamp" -> {
                MtValue.Number(
                    a[0].asDouble().coerceIn(
                        min(a[1].asDouble(), a[2].asDouble()),
                        max(a[1].asDouble(), a[2].asDouble()),
                    ),
                )
            }

            "contains" -> {
                when (val v = a[0]) {
                    is MtValue.Text -> {
                        MtValue.Bool(
                            v.value.contains(
                                a[1]
                                    .asDisplayText(),
                            ),
                        )
                    }

                    is MtValue.ListValue -> {
                        MtValue.Bool(
                            v.items.any {
                                mtValuesEqual(
                                    it,
                                    a[1],
                                )
                            },
                        )
                    }

                    else -> {
                        MtValue.Bool(false)
                    }
                }
            }

            "startsWith" -> {
                MtValue.Bool(a[0].asDisplayText().startsWith(a[1].asDisplayText()))
            }

            "endsWith" -> {
                MtValue.Bool(a[0].asDisplayText().endsWith(a[1].asDisplayText()))
            }

            "isEmpty" -> {
                MtValue.Bool(!a[0].isTruthy() && a[0] !is MtValue.Number && a[0] !is MtValue.Bool)
            }

            "isNull" -> {
                MtValue.Bool(a[0] == MtValue.Null)
            }

            "coalesce" -> {
                a.firstOrNull {
                    it != MtValue.Null &&
                        !(
                            it is MtValue.Text &&
                                it.value
                                    .isEmpty()
                        )
                } ?: MtValue.Null
            }

            "default" -> {
                if (a[0] == MtValue.Null || ((a[0] as? MtValue.Text)?.value?.isEmpty() == true)) a[1] else a[0]
            }

            "string" -> {
                MtValue.Text(a[0].asDisplayText())
            }

            "number" -> {
                MtValue.Number(a[0].asDouble())
            }

            "bool" -> {
                MtValue.Bool(a[0].asBool())
            }

            "join" -> {
                MtValue.Text(
                    ((a[0] as? MtValue.ListValue)?.items ?: emptyList()).joinToString(
                        a[1]
                            .asDisplayText(),
                    ) { it.asDisplayText() },
                )
            }

            "split" -> {
                MtValue.ListValue(a[0].asDisplayText().split(a[1].asDisplayText()).map { MtValue.Text(it) })
            }

            "replace" -> {
                MtValue.Text(a[0].asDisplayText().replace(a[1].asDisplayText(), a[2].asDisplayText()))
            }

            "substring" -> {
                run {
                    val t = a[0].asDisplayText()
                    val from =
                        a[1].asDouble().toInt().coerceIn(
                            0,
                            t.length,
                        )
                    ; val to =
                        if (a.size > 2) {
                            a[2].asDouble().toInt().coerceIn(
                                from,
                                t.length,
                            )
                        } else {
                            t.length
                        }
                    ; MtValue.Text(t.substring(from, to))
                }
            }

            "indexOf" -> {
                when (val v = a[0]) {
                    is MtValue.Text -> {
                        MtValue.Number(
                            v.value
                                .indexOf(
                                    a[1]
                                        .asDisplayText(),
                                ).toDouble(),
                        )
                    }

                    is MtValue.ListValue -> {
                        MtValue.Number(
                            v.items
                                .indexOfFirst { mtValuesEqual(it, a[1]) }
                                .toDouble(),
                        )
                    }

                    else -> {
                        MtValue.Number(-1.0)
                    }
                }
            }

            "first" -> {
                when (val v = a[0]) {
                    is MtValue.ListValue -> {
                        v.items.firstOrNull() ?: MtValue
                            .Null
                    }

                    is MtValue.Text -> {
                        v.value.firstOrNull()?.let { MtValue.Text(it.toString()) } ?: MtValue
                            .Null
                    }

                    else -> {
                        MtValue.Null
                    }
                }
            }

            "last" -> {
                when (val v = a[0]) {
                    is MtValue.ListValue -> {
                        v.items.lastOrNull() ?: MtValue
                            .Null
                    }

                    is MtValue.Text -> {
                        v.value.lastOrNull()?.let { MtValue.Text(it.toString()) } ?: MtValue
                            .Null
                    }

                    else -> {
                        MtValue.Null
                    }
                }
            }

            "sum" -> {
                MtValue.Number(((a[0] as? MtValue.ListValue)?.items ?: emptyList()).sumOf { it.asDouble() })
            }

            "avg" -> {
                run {
                    val items = (a[0] as? MtValue.ListValue)?.items ?: emptyList()
                    if (items
                            .isEmpty()
                    ) {
                        MtValue.Number(0.0)
                    } else {
                        MtValue.Number(items.sumOf { it.asDouble() } / items.size)
                    }
                }
            }

            "count" -> {
                MtValue.Number(
                    when (val v = a[0]) {
                        is MtValue.ListValue -> v.items.size

                        is MtValue
                            .MapValue,
                        -> v.entries.size

                        is MtValue.Text -> v.value.length

                        else -> 0
                    }.toDouble(),
                )
            }

            "format" -> {
                MtValue.Text(formatMtNumberFixed(a[0].asDouble(), a[1].asDouble().toInt()))
            }

            "percent" -> {
                MtValue.Text(formatMtNumber(round(a[0].asDouble() * 100.0)) + "%")
            }

            "plural" -> {
                MtValue.Text(if (a[0].asDouble() == 1.0) a[1].asDisplayText() else a[2].asDisplayText())
            }

            "keys" -> {
                MtValue.ListValue(
                    ((a[0] as? MtValue.MapValue)?.entries?.keys ?: emptySet())
                        .map { MtValue.Text(it) },
                )
            }

            "values" -> {
                MtValue.ListValue(((a[0] as? MtValue.MapValue)?.entries?.values ?: emptyList()).toList())
            }

            "reverse" -> {
                when (val v = a[0]) {
                    is MtValue.ListValue -> {
                        MtValue.ListValue(
                            v.items
                                .reversed(),
                        )
                    }

                    is MtValue.Text -> {
                        MtValue.Text(v.value.reversed())
                    }

                    else -> {
                        v
                    }
                }
            }

            "sort" -> {
                MtValue.ListValue(
                    ((a[0] as? MtValue.ListValue)?.items ?: emptyList()).sortedWith {
                        x,
                        y,
                        ->
                        mtCompare(x, y)
                    },
                )
            }

            "unique" -> {
                run {
                    val out = mutableListOf<MtValue>()
                    for (item in (a[0] as? MtValue.ListValue)?.items
                        ?: emptyList()) {
                        if (out.none {
                                mtValuesEqual(
                                    it,
                                    item,
                                )
                            }
                        ) {
                            out += item
                        }
                    }
                    MtValue.ListValue(out)
                }
            }

            "take" -> {
                when (val v = a[0]) {
                    is MtValue.ListValue -> {
                        MtValue.ListValue(
                            v.items.take(
                                a[1]
                                    .asDouble()
                                    .toInt()
                                    .coerceAtLeast(0),
                            ),
                        )
                    }

                    is MtValue.Text -> {
                        MtValue.Text(
                            v.value.take(
                                a[1]
                                    .asDouble()
                                    .toInt()
                                    .coerceAtLeast(0),
                            ),
                        )
                    }

                    else -> {
                        v
                    }
                }
            }

            "drop" -> {
                when (val v = a[0]) {
                    is MtValue.ListValue -> {
                        MtValue.ListValue(
                            v.items.drop(
                                a[1]
                                    .asDouble()
                                    .toInt()
                                    .coerceAtLeast(0),
                            ),
                        )
                    }

                    is MtValue.Text -> {
                        MtValue.Text(
                            v.value.drop(
                                a[1]
                                    .asDouble()
                                    .toInt()
                                    .coerceAtLeast(0),
                            ),
                        )
                    }

                    else -> {
                        v
                    }
                }
            }

            "sign" -> {
                MtValue.Number(
                    when {
                        a[0].asDouble() > 0.0 -> 1.0
                        a[0].asDouble() < 0.0 -> -1.0
                        else -> 0.0
                    },
                )
            }

            "isEven" -> {
                MtValue.Bool(a[0].asDouble().toLong() % 2L == 0L)
            }

            "isOdd" -> {
                MtValue.Bool(a[0].asDouble().toLong() % 2L != 0L)
            }

            else -> {
                MtValue.Null
            }
        }
    }
}

/**
 * Ten raised to a small integer power, for rounding helpers.
 */
private fun pow10(exp: Int): Double {
    var result = 1.0
    repeat(abs(exp)) { result *= 10.0 }
    return if (exp < 0) 1.0 / result else result
}

/**
 * Interpolates dollar-brace and double-brace placeholders in
 * [text] against [env]. Placeholder bodies are full expressions.
 */
public fun interpolateMtText(
    text: String,
    env: MtEvalEnv,
): String {
    if (!text.contains('$') && !text.contains('{')) return text
    val out = StringBuilder()
    var i = 0
    while (i < text.length) {
        val dollarBrace = text[i] == '$' && i + 1 < text.length && text[i + 1] == '{'
        val doubleBrace = text[i] == '{' && i + 1 < text.length && text[i + 1] == '{'
        if (dollarBrace || doubleBrace) {
            val start = i + 2
            val closer = if (dollarBrace) "}" else "}}"
            val end = text.indexOf(closer, start)
            if (end < 0) {
                out.append(text.substring(i))
                i = text.length
            } else {
                val body = text.substring(start, end).trim()
                val expr = MtExpressionParser.parseOrNull(body)
                if (expr == null) {
                    env.report("Bad interpolation: " + body)
                } else {
                    out.append(expr.evaluate(env).asDisplayText())
                }
                i = end + closer.length
            }
        } else {
            out.append(text[i])
            i++
        }
    }
    return out.toString()
}

/**
 * True when [text] contains an interpolation placeholder or
 * is an equals-prefixed expression.
 */
public fun mtTextIsDynamic(text: String): Boolean = text.startsWith("=") || text.contains("\${") || text.contains("{{")

/**
 * Evaluates a prop text that may be a plain string, an
 * equals-prefixed expression, or an interpolated template.
 */
public fun evaluateMtText(
    text: String,
    env: MtEvalEnv,
): String {
    if (text.startsWith("=")) {
        val expr = MtExpressionParser.parseOrNull(text.substring(1).trim())
        if (expr == null) {
            env.report("Bad expression prop: " + text)
            return ""
        }
        return expr.evaluate(env).asDisplayText()
    }
    return interpolateMtText(text, env)
}
