package dev.rotalex.lutter.codegen.multitarget.flutter

/**
 * A fragment of generated Dart code plus whether it is a compile time
 * constant expression.
 *
 * Tracking constness through the emitter lets the backend write idiomatic
 * `const` constructors where they are legal and omit them where a binding,
 * theme lookup or closure makes them illegal, instead of guessing.
 */
public data class DartExpr(
    val code: String,
    val isConst: Boolean = false,
) {
    /**
     * Prefixes the expression with `const` when it is constant and the
     * caller allows const constructors.
     */
    public fun withConst(enabled: Boolean): String =
        if (enabled && isConst && !code.startsWith("const ")) "const $code" else code

    public companion object {
        /**
         * A constant expression fragment.
         */
        public fun const(code: String): DartExpr = DartExpr(code, isConst = true)

        /**
         * A runtime expression fragment.
         */
        public fun runtime(code: String): DartExpr = DartExpr(code, isConst = false)
    }
}

/**
 * Indentation aware builder for generated Dart source files.
 *
 * The writer owns the two space indent rule, blank line collapsing and the
 * final newline, so individual emitters only append logical lines.
 */
public class DartWriter(
    private val indentUnit: String = "  ",
) {
    private val lines = mutableListOf<String>()
    private var depth = 0

    /**
     * Appends one line at the current indentation depth. Empty text appends
     * a blank line, and consecutive blank lines are collapsed to one.
     */
    public fun line(text: String = ""): DartWriter {
        if (text.isEmpty()) {
            if (lines.isNotEmpty() && lines.last().isNotEmpty()) lines += ""
            return this
        }
        for (part in text.split('\n')) {
            lines += if (part.isEmpty()) "" else indentUnit.repeat(depth) + part
        }
        return this
    }

    /**
     * Appends pre-indented multi line code verbatim, re-indenting every
     * line by the current depth.
     */
    public fun block(code: String): DartWriter {
        for (part in code.trim('\n').split('\n')) {
            lines += if (part.isBlank()) "" else indentUnit.repeat(depth) + part
        }
        return this
    }

    /**
     * Runs [body] one indentation level deeper.
     */
    public fun indented(body: DartWriter.() -> Unit): DartWriter {
        depth++
        body()
        depth--
        return this
    }

    /**
     * Writes `header {`, runs [body] indented, then writes the closing
     * brace with an optional [trailer] such as a semicolon or comma.
     */
    public fun braced(
        header: String,
        trailer: String = "",
        body: DartWriter.() -> Unit,
    ): DartWriter {
        line("$header {")
        indented(body)
        line("}$trailer")
        return this
    }

    /**
     * Writes a KDoc style documentation comment as Dart `///` lines,
     * wrapping [text] at [width] columns.
     */
    public fun doc(
        text: String,
        width: Int = 76,
    ): DartWriter {
        for (paragraph in text.split("\n\n")) {
            for (wrapped in wrapWords(paragraph.replace('\n', ' '), width)) {
                line("/// $wrapped")
            }
            line("///")
        }
        if (lines.isNotEmpty() && lines.last().endsWith("///")) {
            lines.removeAt(lines.lastIndex)
        }
        return this
    }

    /**
     * The finished source text with exactly one trailing newline.
     */
    public fun build(): String {
        val trimmed = lines.dropWhile { it.isEmpty() }.dropLastWhile { it.isEmpty() }
        return trimmed.joinToString("\n") + "\n"
    }

    public companion object {
        /**
         * Greedy word wrap used for generated documentation comments.
         */
        public fun wrapWords(
            text: String,
            width: Int,
        ): List<String> {
            val words = text.split(' ').filter { it.isNotEmpty() }
            if (words.isEmpty()) return emptyList()
            val out = mutableListOf<String>()
            var current = StringBuilder()
            for (word in words) {
                if (current.isEmpty()) {
                    current.append(word)
                } else if (current.length + 1 + word.length <= width) {
                    current.append(' ').append(word)
                } else {
                    out += current.toString()
                    current = StringBuilder(word)
                }
            }
            if (current.isNotEmpty()) out += current.toString()
            return out
        }
    }
}

/**
 * Builds one Dart constructor or function call expression.
 *
 * Arguments are collected as named or positional entries; the call renders
 * on one line when it fits [lineLength] and as a trailing-comma argument
 * list otherwise, which is the shape `dart format` produces.
 */
public class DartCall(
    private val callee: String,
    private val lineLength: Int = 80,
) {
    private data class Argument(
        val name: String?,
        val expr: DartExpr,
    )

    private val arguments = mutableListOf<Argument>()

    /**
     * Adds a positional argument.
     */
    public fun positional(expr: DartExpr): DartCall {
        arguments += Argument(null, expr)
        return this
    }

    /**
     * Adds a positional argument from raw code.
     */
    public fun positional(
        code: String,
        isConst: Boolean = false,
    ): DartCall = positional(DartExpr(code, isConst))

    /**
     * Adds a named argument.
     */
    public fun named(
        name: String,
        expr: DartExpr,
    ): DartCall {
        arguments += Argument(name, expr)
        return this
    }

    /**
     * Adds a named argument from raw code.
     */
    public fun named(
        name: String,
        code: String,
        isConst: Boolean = false,
    ): DartCall = named(name, DartExpr(code, isConst))

    /**
     * Adds a named argument only when [condition] holds, which keeps the
     * many optional Flutter parameters readable at call sites.
     */
    public fun namedIf(
        condition: Boolean,
        name: String,
        code: () -> String,
        isConst: Boolean = false,
    ): DartCall {
        if (condition) named(name, code(), isConst)
        return this
    }

    /**
     * True when every argument is a constant expression.
     */
    public val allConst: Boolean
        get() = arguments.all { it.expr.isConst }

    /**
     * Renders the call at indentation [depth]. Multi line child expressions
     * force the multi line form and are re-indented relative to [depth].
     */
    public fun render(depth: Int = 0): DartExpr {
        if (arguments.isEmpty()) return DartExpr("$callee()", isConst = true)
        val flatParts =
            arguments.map { argument ->
                val prefix = if (argument.name == null) "" else "${argument.name}: "
                prefix + argument.expr.code.replace('\n', ' ')
            }
        val flat = "$callee(${flatParts.joinToString(", ")})"
        val hasMultiline = arguments.any { it.expr.code.contains('\n') }
        if (!hasMultiline && flat.length + depth * 2 <= lineLength) {
            return DartExpr(flat, isConst = allConst)
        }
        val indent = "  ".repeat(depth)
        val innerIndent = "  ".repeat(depth + 1)
        val builder = StringBuilder()
        builder.append(callee).append("(\n")
        for (argument in arguments) {
            val prefix = if (argument.name == null) "" else "${argument.name}: "
            val reindented = reindent(argument.expr.code, depth + 1)
            builder
                .append(innerIndent)
                .append(prefix)
                .append(reindented)
                .append(",\n")
        }
        builder.append(indent).append(')')
        return DartExpr(builder.toString(), isConst = allConst)
    }

    public companion object {
        /**
         * Re-indents a multi line expression so its continuation lines sit
         * at [depth] while the first line stays inline with its argument
         * name. Expressions produced by this backend carry absolute
         * indentation from their own render depth, so continuation lines
         * are shifted by the difference between their existing indent and
         * the target.
         */
        public fun reindent(
            code: String,
            depth: Int,
        ): String {
            val lines = code.split('\n')
            if (lines.size == 1) return code
            val continuation = lines.drop(1).filter { it.isNotBlank() }
            val existing = continuation.minOfOrNull { line -> line.takeWhile { it == ' ' }.length } ?: 0
            val target = depth * 2
            val shift = target - existing
            return lines
                .mapIndexed { index, line ->
                    when {
                        index == 0 -> line
                        line.isBlank() -> line
                        shift >= 0 -> " ".repeat(shift) + line
                        else -> line.drop(minOf(-shift, line.takeWhile { it == ' ' }.length))
                    }
                }.joinToString("\n")
        }
    }
}
