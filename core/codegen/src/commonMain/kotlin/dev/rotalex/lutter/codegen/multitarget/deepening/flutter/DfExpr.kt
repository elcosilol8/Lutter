package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

/**
 * Expression transpilation from the neutral expression language to
 * Dart: references, operators, conditionals, null
 * coalescing and the standard function library.
 */
public object DfExpr {
    private val functionTemplates =
        mapOf(
            "upper" to "{0}.toUpperCase()",
            "lower" to "{0}.toLowerCase()",
            "trim" to "{0}.trim()",
            "length" to "{0}.length",
            "isEmpty" to "{0}.isEmpty",
            "isNotEmpty" to "{0}.isNotEmpty",
            "abs" to "{0}.abs()",
            "round" to "{0}.round()",
            "floor" to "{0}.floor()",
            "ceil" to "{0}.ceil()",
            "min" to "min({0}, {1})",
            "max" to "max({0}, {1})",
            "contains" to "{0}.contains({1})",
            "startsWith" to "{0}.startsWith({1})",
            "endsWith" to "{0}.endsWith({1})",
            "replace" to "{0}.replaceAll({1}, {2})",
            "join" to "{0}.join({1})",
            "split" to "{0}.split({1})",
            "toString" to "{0}.toString()",
            "toInt" to "{0}.toInt()",
            "toDouble" to "{0}.toDouble()",
            "clamp" to "{0}.clamp({1}, {2})",
            "format" to "{0}.toStringAsFixed({1})",
            "capitalize" to "{0}.isEmpty ? {0} : {0}[0].toUpperCase() + {0}.substring(1)",
            "first" to "{0}.first",
            "last" to "{0}.last",
            "keys" to "{0}.keys.toList()",
            "values" to "{0}.values.toList()",
            "now" to "DateTime.now()",
            "today" to "DateTime.now()",
        )

    private val functionArities =
        mapOf(
            "upper" to 1,
            "lower" to 1,
            "trim" to 1,
            "length" to 1,
            "isEmpty" to 1,
            "isNotEmpty" to 1,
            "abs" to 1,
            "round" to 1,
            "floor" to 1,
            "ceil" to 1,
            "min" to 2,
            "max" to 2,
            "contains" to 2,
            "startsWith" to 2,
            "endsWith" to 2,
            "replace" to 3,
            "join" to 2,
            "split" to 2,
            "toString" to 1,
            "toInt" to 1,
            "toDouble" to 1,
            "clamp" to 3,
            "format" to 2,
            "capitalize" to 1,
            "first" to 1,
            "last" to 1,
            "keys" to 1,
            "values" to 1,
            "now" to 0,
            "today" to 0,
        )

    /**
     * Runtime reference for a dotted binding path. The first segment is
     * the state or prop root and later segments use safe navigation
     * when the target supports it.
     */
    public fun reference(path: String): String {
        val segments = path.split('.').filter { it.isNotBlank() }
        if (segments.isEmpty()) return "null"
        val root = DfNames.identifier(segments.first())
        if (segments.size == 1) return root
        return root +
            segments.drop(1).joinToString("") { segment ->
                if (segment.all { it.isDigit() }) {
                    "[" + segment + "]"
                } else {
                    "." + DfNames.identifier(segment)
                }
            }
    }

    /**
     * Transpiles one neutral expression. The neutral language uses
     * dotted references, comparison and logic operators, ternary
     * conditionals, null coalescing and library function calls.
     */
    public fun transpile(source: String): String {
        val trimmed = source.trim()
        if (trimmed.isEmpty()) return "null"
        val ternary = splitTernary(trimmed)
        if (ternary != null) {
            return "(" + transpile(ternary.first) + " ? " +
                transpile(ternary.second) + " : " + transpile(ternary.third) + ")"
        }
        val coalesce = splitTopLevelOperator(trimmed, "??")
        if (coalesce != null) {
            return "(" + transpile(coalesce.first) + " ?? " + transpile(coalesce.second) + ")"
        }
        for (operator in listOf("||", "&&", "==", "!=", ">=", "<=", ">", "<", "+", "-", "*", "/", "%")) {
            val split = splitTopLevelOperator(trimmed, operator)
            if (split != null) {
                val mapped =
                    when (operator) {
                        "==" -> "=="
                        "!=" -> "!="
                        "/" -> "/"
                        else -> operator
                    }
                return "(" + transpile(split.first) + " " + mapped + " " +
                    transpile(split.second) + ")"
            }
        }
        if (trimmed.startsWith("!")) return "!(" + transpile(trimmed.drop(1)) + ")"
        if (trimmed.startsWith("-")) return "-(" + transpile(trimmed.drop(1)) + ")"
        val call =
            Regex("^([A-Za-z_][A-Za-z0-9_]*)\\((.*)\\)$", RegexOption.DOT_MATCHES_ALL)
                .find(trimmed)
        if (call != null) {
            val name = call.groupValues[1]
            val args = splitArguments(call.groupValues[2]).map { transpile(it) }
            return callFunction(name, args)
        }
        if (trimmed.startsWith("'") && trimmed.endsWith("'") && trimmed.length >= 2) {
            return DfValues.stringLiteral(trimmed.substring(1, trimmed.length - 1))
        }
        if (trimmed == "true" || trimmed == "false" || trimmed == "null") return trimmed
        trimmed.toDoubleOrNull()?.let { value ->
            return trimmed.toLongOrNull()?.toString() ?: DfValues.numberText(value)
        }
        if (Regex("^[A-Za-z_][A-Za-z0-9_.]*$").matches(trimmed)) return reference(trimmed)
        return trimmed
    }

    private fun callFunction(
        name: String,
        args: List<String>,
    ): String {
        val template =
            functionTemplates[name]
                ?: return DfNames.identifier(name) + "(" + args.joinToString(", ") + ")"
        var result = template
        for (index in args.indices) {
            result = result.replace("{" + index + "}", args[index])
        }
        return result
    }

    private fun splitTernary(source: String): Triple<String, String, String>? {
        var depth = 0
        var inString = false
        var question = -1
        for (index in source.indices) {
            val ch = source[index]
            if (ch == '\'' && (index == 0 || source[index - 1] != '\\')) {
                inString = !inString
                continue
            }
            if (inString) continue
            when (ch) {
                '(', '[' -> {
                    depth++
                }

                ')', ']' -> {
                    depth--
                }

                '?' -> {
                    if (depth == 0 &&
                        question < 0 &&
                        source.getOrNull(index + 1) != '?' &&
                        source.getOrNull(index + 1) != '.'
                    ) {
                        question = index
                    }
                }

                ':' -> {
                    if (depth == 0 && question >= 0) {
                        return Triple(
                            source.substring(0, question),
                            source.substring(question + 1, index),
                            source.substring(index + 1),
                        )
                    }
                }
            }
        }
        return null
    }

    private fun splitTopLevelOperator(
        source: String,
        operator: String,
    ): Pair<String, String>? {
        var depth = 0
        var inString = false
        var match = -1
        var index = 0
        while (index <= source.length - operator.length) {
            val ch = source[index]
            when {
                ch == '\'' && (index == 0 || source[index - 1] != '\\') -> {
                    inString = !inString
                }

                !inString && (ch == '(' || ch == '[') -> {
                    depth++
                }

                !inString && (ch == ')' || ch == ']') -> {
                    depth--
                }

                !inString &&
                    depth == 0 &&
                    index > 0 &&
                    source.regionMatches(index, operator, 0, operator.length) -> {
                    if (operator != "-" || source[index - 1] !in "(,+-*/%<>!&|?:") {
                        match = index
                    }
                }
            }
            index++
        }
        if (match < 0) return null
        return source.substring(0, match) to
            source.substring(match + operator.length)
    }

    private fun splitArguments(source: String): List<String> {
        if (source.isBlank()) return emptyList()
        val parts = mutableListOf<String>()
        var depth = 0
        var inString = false
        var current = StringBuilder()
        for (ch in source) {
            when {
                ch == '\'' -> {
                    inString = !inString
                    current.append(ch)
                }

                !inString && (ch == '(' || ch == '[') -> {
                    depth++
                    current.append(ch)
                }

                !inString && (ch == ')' || ch == ']') -> {
                    depth--
                    current.append(ch)
                }

                !inString && ch == ',' && depth == 0 -> {
                    parts += current.toString().trim()
                    current = StringBuilder()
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
     * References used by an expression, distinct and sorted.
     */
    public fun references(source: String): List<String> {
        val found =
            Regex("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*")
                .findAll(source)
                .map { it.value }
                .filter { it !in functionTemplates.keys }
                .filter { it !in setOf("true", "false", "null") }
                .toSet()
        return found.sorted()
    }

    /**
     * Library functions called by an expression, distinct and sorted.
     */
    public fun calledFunctions(source: String): List<String> =
        Regex("([A-Za-z_][A-Za-z0-9_]*)\\s*\\(")
            .findAll(source)
            .map { it.groupValues[1] }
            .filter { it in functionTemplates.keys }
            .toSet()
            .sorted()

    /**
     * True when the expression contains no references and can fold to a
     * constant at generation time.
     */
    public fun isConstant(source: String): Boolean = references(source).isEmpty()

    /**
     * Expected argument count of a library function, or null when the
     * function is not part of the standard library.
     */
    public fun arity(function: String): Int? = functionArities[function]

    /**
     * Every library function name, sorted.
     */
    public fun libraryFunctions(): List<String> = functionTemplates.keys.sorted()

    /**
     * Condition expression with an explicit boolean coercion where the
     * target requires one.
     */
    public fun condition(source: String): String {
        val transpiled = transpile(source)
        return transpiled
    }

    /**
     * Loop header fragments for iterating a collection expression.
     */
    public fun loopHeader(
        items: String,
        itemName: String,
        indexName: String,
    ): List<String> =
        listOf(
            "for (final " + "" +
                (if (true) itemName + " in " + transpile(items) + ")" else transpile(items)),
            "index: " + indexName,
            "item: " + itemName,
        )
}
