
package dev.rotalex.lutter.codegen.multitarget.compose

/**
 * Collects imports while a file body is emitted so the header can be written last.
 */
internal class ComposeImportCollector {
    private val imports = linkedSetOf<String>()

    /**
     * Deterministic source writer and import collection for generated Compose code.
     *
     * Adds one or more fully qualified imports.
     */
    fun add(vararg values: String) {
        for (value in values) if (value.isNotBlank()) imports.add(value)
    }

    /** Adds every import from another collector. */
    fun addAll(other: ComposeImportCollector) {
        imports.addAll(other.imports)
    }

    /** Returns whether an import was requested. */
    fun contains(value: String): Boolean = value in imports

    /** Returns the number of distinct imports. */
    fun size(): Int = imports.size

    /** Renders sorted import lines, dropping duplicates and blank entries. */
    fun render(): List<String> = imports.filter { it.isNotBlank() }.sorted().map { "import $it" }

    /** Clears the collector for reuse by the next file. */
    fun clear() {
        imports.clear()
    }
}

/**
 * Line based writer with explicit indentation levels.
 */
internal class ComposeCodeWriter(
    private val unit: String = "    ",
) {
    private val lines = mutableListOf<String>()

    /** Appends one line at the given indentation level. */
    fun line(
        level: Int,
        text: String,
    ) {
        lines.add(unit.repeat(level.coerceAtLeast(0)) + text)
    }

    /** Appends several lines at the given indentation level. */
    fun lines(
        level: Int,
        values: List<String>,
    ) {
        for (value in values) {
            if (value.isEmpty()) blank() else line(level, value)
        }
    }

    /** Appends pre-indented lines unchanged. */
    fun raw(values: List<String>) {
        lines.addAll(values)
    }

    /** Appends a blank line unless the previous line is already blank. */
    fun blank() {
        if (lines.isNotEmpty() && lines.last().isNotEmpty()) lines.add("")
    }

    /** Writes a braced block with a header and a trailing closing line. */
    fun block(
        level: Int,
        header: String,
        closing: String = "}",
        body: ComposeCodeWriter.() -> Unit,
    ) {
        line(level, header)
        body()
        line(level, closing)
    }

    /** Returns the accumulated lines without trailing blank lines. */
    fun resultLines(): List<String> = lines.dropLastWhile { it.isEmpty() }

    /** Returns the accumulated source with a final newline. */
    fun result(): String = resultLines().joinToString("\n") + "\n"
}

/** Indents every non-empty line by the given level. */
internal fun List<String>.composeIndented(level: Int): List<String> =
    map { if (it.isEmpty()) it else "    ".repeat(level.coerceAtLeast(0)) + it }

/** Builds a complete Kotlin file from a package, imports and body lines. */
internal fun composeKotlinFile(
    packageName: String,
    imports: ComposeImportCollector,
    body: List<String>,
    fileDoc: String,
): String {
    val writer = ComposeCodeWriter()
    writer.line(0, "/**")
    for (line in fileDoc.lines()) writer.line(0, " * $line")
    writer.line(0, " */")
    writer.line(0, "package $packageName")
    writer.blank()
    writer.raw(imports.render())
    if (imports.size() > 0) writer.blank()
    writer.raw(body.dropWhile { it.isEmpty() }.dropLastWhile { it.isEmpty() })
    return writer.result()
}

/**
 * Builds call lines for a composable invocation.
 *
 * A trailing lambda is emitted when children are present. Argument lines are
 * already formatted as name equals expression pairs by the caller.
 */
internal fun composeCallLines(
    level: Int,
    name: String,
    arguments: List<String>,
    children: List<String> = emptyList(),
    trailingParameter: String? = null,
): List<String> {
    val pad = "    ".repeat(level)
    val inner = "    ".repeat(level + 1)
    val result = mutableListOf<String>()
    if (arguments.isEmpty() && children.isEmpty()) {
        result.add(pad + name + "()")
        return result
    }
    result.add(pad + name + "(")
    for (argument in arguments) {
        when {
            argument == "}" -> result.add(inner + "},")
            argument.endsWith("= {") -> result.add(inner + argument)
            argument.startsWith(" ") -> result.add(argument)
            else -> result.add(inner + argument + ",")
        }
    }
    if (children.isEmpty()) {
        result.add(pad + ")")
    } else if (trailingParameter == null) {
        result.add(pad + ") {")
        result.addAll(children)
        result.add(pad + "}")
    } else {
        result.add(inner + trailingParameter + " = {")
        result.addAll(children)
        result.add(inner + "},")
        result.add(pad + ")")
    }
    return result
}

/** Joins declaration blocks with exactly one blank line between them. */
internal fun composeJoinBlocks(blocks: List<List<String>>): List<String> {
    val result = mutableListOf<String>()
    for (block in blocks) {
        val clean = block.dropWhile { it.isEmpty() }.dropLastWhile { it.isEmpty() }
        if (clean.isEmpty()) continue
        if (result.isNotEmpty()) result.add("")
        result.addAll(clean)
    }
    return result
}

/** Wraps lines in a conditional block when a condition expression is present. */
internal fun composeGuarded(
    level: Int,
    condition: String?,
    body: List<String>,
): List<String> {
    if (condition == null) return body
    val pad = "    ".repeat(level)
    return listOf(pad + "if (" + condition + ") {") + body.composeIndented(1) + listOf(pad + "}")
}
