package dev.rotalex.lutter.codegen.multitarget.flutter

/**
 * Internal sanity check over generated Dart source.
 *
 * This is not a Dart parser. It catches the failure modes a code generator
 * actually produces: unbalanced delimiters, unterminated strings, leftover
 * template markers, duplicate class declarations in one file, and lines
 * far beyond the configured width. Running it inside generation turns a
 * malformed output into a diagnostic instead of a broken project the user
 * discovers at `flutter analyze` time.
 */
public object DartSourceCheck {
    /**
     * One problem found in generated source.
     */
    public data class Problem(
        val line: Int,
        val message: String,
    )

    /**
     * Checks [source] and returns every problem found. [lineLength] is the
     * configured page width; lines beyond twice that width are reported
     * because they indicate an emitter that failed to break a call.
     */
    public fun check(
        source: String,
        lineLength: Int = 80,
    ): List<Problem> {
        val problems = mutableListOf<Problem>()
        problems += checkDelimiters(source)
        problems += checkLines(source, lineLength)
        problems += checkClasses(source)
        problems += checkMarkers(source)
        return problems
    }

    /**
     * Balanced (), [] and {} outside strings and comments, with the line
     * of the offending opener or closer.
     */
    public fun checkDelimiters(source: String): List<Problem> {
        val problems = mutableListOf<Problem>()
        val stack = mutableListOf<Pair<Char, Int>>()
        var line = 1
        var index = 0
        var inString: Char? = null
        var inLineComment = false
        var inBlockComment = false
        while (index < source.length) {
            val ch = source[index]
            val next = if (index + 1 < source.length) source[index + 1] else ' '
            when {
                ch == '\n' -> {
                    line++
                    inLineComment = false
                    if (inString != null) {
                        problems += Problem(line - 1, "unterminated string literal")
                        inString = null
                    }
                }

                inLineComment -> {
                    Unit
                }

                inBlockComment -> {
                    if (ch == '*' && next == '/') {
                        inBlockComment = false
                        index++
                    }
                }

                inString != null -> {
                    when {
                        ch == '\\' -> index++
                        ch == inString -> inString = null
                    }
                }

                ch == '/' && next == '/' -> {
                    inLineComment = true
                }

                ch == '/' && next == '*' -> {
                    inBlockComment = true
                    index++
                }

                ch == '\'' || ch == '"' -> {
                    inString = ch
                }

                ch == '(' || ch == '[' || ch == '{' -> {
                    stack += ch to line
                }

                ch == ')' || ch == ']' || ch == '}' -> {
                    val expected =
                        when (ch) {
                            ')' -> '('
                            ']' -> '['
                            else -> '{'
                        }
                    if (stack.isEmpty()) {
                        problems += Problem(line, "unmatched closing '$ch'")
                    } else {
                        val (opener, openerLine) = stack.removeAt(stack.lastIndex)
                        if (opener != expected) {
                            problems +=
                                Problem(
                                    line,
                                    "closing '$ch' does not match '$opener' opened on line $openerLine",
                                )
                        }
                    }
                }
            }
            index++
        }
        for ((opener, openerLine) in stack) {
            problems += Problem(openerLine, "unclosed '$opener'")
        }
        return problems
    }

    /**
     * Line level checks: trailing whitespace, tabs and extreme length.
     */
    public fun checkLines(
        source: String,
        lineLength: Int,
    ): List<Problem> {
        val problems = mutableListOf<Problem>()
        source.split('\n').forEachIndexed { index, line ->
            val number = index + 1
            if (line.endsWith(' ') || line.endsWith('\t')) {
                problems += Problem(number, "trailing whitespace")
            }
            if (line.contains('\t')) {
                problems += Problem(number, "tab character in generated source")
            }
            if (line.length > lineLength * 2) {
                problems +=
                    Problem(
                        number,
                        "line is ${line.length} columns, beyond twice the $lineLength column width",
                    )
            }
        }
        if (source.isNotEmpty() && !source.endsWith("\n")) {
            problems += Problem(source.count { it == '\n' } + 1, "file does not end with a newline")
        }
        if (source.contains("\n\n\n")) {
            problems += Problem(1, "more than one consecutive blank line")
        }
        return problems
    }

    /**
     * Duplicate top level class declarations in one file.
     */
    public fun checkClasses(source: String): List<Problem> {
        val problems = mutableListOf<Problem>()
        val seen = LinkedHashMap<String, Int>()
        val pattern = Regex("""^(?:abstract\s+final\s+|abstract\s+|final\s+|sealed\s+)?class\s+(\w+)""")
        source.split('\n').forEachIndexed { index, line ->
            val match = pattern.find(line) ?: return@forEachIndexed
            val name = match.groupValues[1]
            val previous = seen.put(name, index + 1)
            if (previous != null) {
                problems +=
                    Problem(
                        index + 1,
                        "class '$name' is already declared on line $previous",
                    )
            }
        }
        return problems
    }

    /**
     * Leftover generator markers that must never reach output.
     */
    public fun checkMarkers(source: String): List<Problem> {
        val problems = mutableListOf<Problem>()
        val markers = listOf("TODO", "FIXME", "null)", "\${null}", "undefined")
        source.split('\n').forEachIndexed { index, line ->
            for (marker in listOf("TODO", "FIXME")) {
                if (line.contains(marker)) {
                    problems += Problem(index + 1, "leftover marker '$marker'")
                }
            }
            if (line.contains("\${null}")) {
                problems += Problem(index + 1, "null interpolated into generated text")
            }
        }
        return problems
    }

    /**
     * True when [source] passes every check.
     */
    public fun isClean(
        source: String,
        lineLength: Int = 80,
    ): Boolean = check(source, lineLength).isEmpty()
}
