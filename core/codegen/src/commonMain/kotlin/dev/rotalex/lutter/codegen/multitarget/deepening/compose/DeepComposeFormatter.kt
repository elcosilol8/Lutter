
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Reindents a Kotlin fragment by tracking bracket depth line by line.
 *
 * Brackets inside string literals and character literals are ignored, closing brackets
 * dedent their own line, and blank lines are preserved without trailing spaces.
 */
public fun deepReindentKotlin(
    code: String,
    options: DeepEmitOptions = DeepEmitOptions(),
): String {
    val unit = " ".repeat(options.indentWidth)
    var depth = 0
    val result = mutableListOf<String>()
    for (rawLine in code.lines()) {
        val line = rawLine.trim()
        if (line.isEmpty()) {
            result += ""
            continue
        }
        val leadingClosers = line.takeWhile { it == ')' || it == '}' || it == ']' }.length
        val effectiveDepth = maxOf(0, depth - if (leadingClosers > 0) 1 else 0)
        result += unit.repeat(effectiveDepth) + line
        depth = maxOf(0, depth + deepBracketDelta(line))
    }
    return result.joinToString("\n")
}

/**
 * Indentation and wrapping engine for generated Kotlin Compose source.
 *
 * Net bracket depth change of one line, ignoring brackets inside literals.
 */
public fun deepBracketDelta(line: String): Int {
    var delta = 0
    var index = 0
    var inString = false
    var inChar = false
    var escaped = false
    while (index < line.length) {
        val char = line[index]
        when {
            escaped -> escaped = false
            char == '\\' && (inString || inChar) -> escaped = true
            char == '"' && !inChar -> inString = !inString
            char == '\'' && !inString -> inChar = !inChar
            !inString && !inChar && (char == '(' || char == '{' || char == '[') -> delta += 1
            !inString && !inChar && (char == ')' || char == '}' || char == ']') -> delta -= 1
        }
        index += 1
    }
    return delta
}

/** Collapses runs of blank lines to at most [maxBlankLines] and trims trailing spaces. */
public fun deepNormalizeBlankLines(
    code: String,
    maxBlankLines: Int = 1,
): String {
    val result = mutableListOf<String>()
    var blankRun = 0
    for (line in code.lines()) {
        val trimmed = line.trimEnd()
        if (trimmed.isBlank()) {
            blankRun += 1
            if (blankRun <= maxBlankLines) result += ""
        } else {
            blankRun = 0
            result += trimmed
        }
    }
    while (result.isNotEmpty() && result.first().isBlank()) result.removeAt(0)
    while (result.isNotEmpty() && result.last().isBlank()) result.removeAt(result.lastIndex)
    return result.joinToString("\n")
}

/** Ensures [code] ends with exactly one newline, as Kotlin source files should. */
public fun deepEnsureFinalNewline(code: String): String = if (code.isEmpty()) code else code.trimEnd('\n') + "\n"

/**
 * Splits a comma separated argument list at top level commas only.
 *
 * Commas nested in parentheses, brackets, braces, generics or string literals do not split.
 */
public fun deepSplitTopLevel(
    text: String,
    separator: Char = ',',
): List<String> {
    val parts = mutableListOf<String>()
    val current = StringBuilder()
    var depth = 0
    var angleDepth = 0
    var inString = false
    var escaped = false
    for (char in text) {
        when {
            escaped -> {
                current.append(char)
                escaped = false
            }

            char == '\\' && inString -> {
                current.append(char)
                escaped = true
            }

            char == '"' -> {
                current.append(char)
                inString = !inString
            }

            inString -> {
                current.append(char)
            }

            char == '(' || char == '[' || char == '{' -> {
                depth += 1
                current.append(char)
            }

            char == ')' || char == ']' || char == '}' -> {
                depth -= 1
                current.append(char)
            }

            char == '<' -> {
                angleDepth += 1
                current.append(char)
            }

            char == '>' -> {
                if (angleDepth > 0) angleDepth -= 1
                current.append(char)
            }

            char == separator && depth == 0 && angleDepth == 0 -> {
                parts += current.toString().trim()
                current.clear()
            }

            else -> {
                current.append(char)
            }
        }
    }
    val tail = current.toString().trim()
    if (tail.isNotEmpty()) parts += tail
    return parts.filter { it.isNotEmpty() }
}

/**
 * Wraps a call expression one argument per line when it exceeds [DeepEmitOptions.maxLineWidth].
 *
 * Only the outermost call is wrapped; nested calls keep their own layout. A trailing lambda
 * after the closing parenthesis is preserved.
 */
public fun deepWrapCall(
    code: String,
    options: DeepEmitOptions = DeepEmitOptions(),
): String {
    val trimmed = code.trim()
    if (trimmed.length <= options.maxLineWidth && '\n' !in trimmed) return trimmed
    val openIndex = trimmed.indexOf('(')
    if (openIndex < 0) return trimmed
    var depth = 0
    var closeIndex = -1
    var inString = false
    var escaped = false
    for (index in openIndex until trimmed.length) {
        val char = trimmed[index]
        when {
            escaped -> {
                escaped = false
            }

            char == '\\' && inString -> {
                escaped = true
            }

            char == '"' -> {
                inString = !inString
            }

            !inString && char == '(' -> {
                depth += 1
            }

            !inString && char == ')' -> {
                depth -= 1
                if (depth == 0) {
                    closeIndex = index
                    break
                }
            }
        }
    }
    if (closeIndex < 0) return trimmed
    val name = trimmed.substring(0, openIndex)
    val inner = trimmed.substring(openIndex + 1, closeIndex)
    val suffix = trimmed.substring(closeIndex + 1).trim()
    val args = deepSplitTopLevel(inner)
    if (args.size <= 1) return trimmed
    val indent = " ".repeat(options.indentWidth)
    val builder = StringBuilder()
    builder.append(name).append("(\n")
    args.forEachIndexed { index, arg ->
        builder.append(indent).append(arg)
        if (index < args.lastIndex || options.trailingComma) builder.append(",")
        builder.append("\n")
    }
    builder.append(")")
    if (suffix.isNotEmpty()) builder.append(" ").append(suffix)
    return builder.toString()
}

/** Aligns the equals signs of consecutive named argument lines. */
public fun deepAlignNamedArguments(code: String): String {
    val lines = code.lines().toMutableList()
    var blockStart = 0

    fun flush(endExclusive: Int) {
        val block =
            (blockStart until endExclusive).filter { index ->
                val line = lines[index]
                val eq = line.indexOf(" = ")
                eq > 0 && line.substring(0, eq).trim().all { it.isLetterOrDigit() || it == '_' }
            }
        if (block.size < 2) return
        val width = block.maxOf { index -> lines[index].indexOf(" = ") }
        for (index in block) {
            val line = lines[index]
            val eq = line.indexOf(" = ")
            lines[index] = line.substring(0, eq).padEnd(width) + line.substring(eq)
        }
    }
    for (index in lines.indices) {
        if (lines[index].isBlank()) {
            flush(index)
            blockStart = index + 1
        }
    }
    flush(lines.size)
    return lines.joinToString("\n")
}

/** Adds a trailing comma to the last argument line of every wrapped call in [code]. */
public fun deepAddTrailingCommas(code: String): String {
    val lines = code.lines().toMutableList()
    for (index in 1 until lines.size) {
        val line = lines[index].trim()
        if (line == ")" || line == ") {" || line == "},") {
            var previous = index - 1
            while (previous >= 0 && lines[previous].isBlank()) previous -= 1
            if (previous >= 0) {
                val prevTrimmed = lines[previous].trimEnd()
                if (prevTrimmed.isNotEmpty() &&
                    !prevTrimmed.endsWith(",") &&
                    !prevTrimmed.endsWith("(") &&
                    !prevTrimmed.endsWith("{")
                ) {
                    lines[previous] = prevTrimmed + ","
                }
            }
        }
    }
    return lines.joinToString("\n")
}

/** Removes trailing commas, for targets or styles that forbid them. */
public fun deepRemoveTrailingCommas(code: String): String {
    val lines = code.lines().toMutableList()
    for (index in 0 until lines.lastIndex) {
        val next = lines[index + 1].trim()
        if (next.startsWith(")") || next.startsWith("]")) {
            lines[index] = lines[index].trimEnd().removeSuffix(",")
        }
    }
    return lines.joinToString("\n")
}

/**
 * Formats a whole generated file: package line, sorted imports, then body.
 *
 * The body is reindented and blank lines are normalized, so two runs over the same input
 * always produce byte identical output.
 */
public fun deepFormatKotlinFile(
    packageName: String,
    imports: Collection<String>,
    body: String,
    options: DeepEmitOptions = DeepEmitOptions(),
): String {
    val builder = StringBuilder()
    if (packageName.isNotBlank()) {
        builder.append("package ").append(deepSanitizePackageName(packageName)).append("\n\n")
    }
    val sortedImports = deepSortImports(imports)
    if (sortedImports.isNotEmpty()) {
        for (import in sortedImports) {
            builder.append("import ").append(import).append("\n")
        }
        builder.append("\n")
    }
    builder.append(deepNormalizeBlankLines(deepReindentKotlin(body, options)))
    builder.append("\n")
    return builder.toString()
}

/** Wraps a fragment in a composable function declaration with the given signature. */
public fun deepWrapInComposable(
    functionName: String,
    parameters: List<String>,
    body: String,
    visibility: String = "",
    options: DeepEmitOptions = DeepEmitOptions(),
): String {
    val name = deepSanitizeComposableName(functionName)
    val prefix = if (visibility.isBlank()) "" else "$visibility "
    val signature =
        if (parameters.isEmpty()) {
            "${prefix}fun $name()"
        } else {
            val joined = parameters.joinToString(", ")
            if (joined.length + name.length + 12 <= options.maxLineWidth) {
                "${prefix}fun $name($joined)"
            } else {
                val indent = " ".repeat(options.indentWidth)
                val params = parameters.joinToString("\n") { "$indent$it," }
                "${prefix}fun $name(\n$params\n)"
            }
        }
    val indentedBody = deepIndentLines(deepNormalizeBlankLines(body), options.indentWidth)
    return "@Composable\n$signature {\n$indentedBody\n}"
}

/** Indents a modifier chain continuation lines to align under the first modifier. */
public fun deepFormatModifierChain(
    chain: String,
    options: DeepEmitOptions = DeepEmitOptions(),
): String {
    val parts = chain.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.isEmpty()) return ""
    if (parts.size == 1) return parts.first()
    val indent = " ".repeat(options.indentWidth)
    return parts.joinToString("\n") { part ->
        if (part.startsWith(".")) indent + part else part
    }
}

/** Measures the longest line in [code], used to decide whether wrapping is needed. */
public fun deepLongestLineLength(code: String): Int = code.lines().maxOfOrNull { it.length } ?: 0

/** True when every line of [code] fits within [maxLineWidth] columns. */
public fun deepFitsLineWidth(
    code: String,
    maxLineWidth: Int,
): Boolean = deepLongestLineLength(code) <= maxLineWidth
