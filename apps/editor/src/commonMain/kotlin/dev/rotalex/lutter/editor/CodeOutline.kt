package dev.rotalex.lutter.editor

/**
 * The kind of a [CodeDeclaration], carrying the keyword a reader sees in the source.
 *
 * `val` and `var` are separate kinds rather than one property kind with a flag, because the
 * outline's whole job is to say what a line declares at a glance, and mutability is part of
 * that answer for a property in a way it is not for the other kinds.
 */
internal enum class CodeDeclarationKind(
    /** The Kotlin keyword that introduces this kind, as written in the generated source. */
    val keyword: String,
) {
    FUNCTION("fun"),
    CLASS("class"),
    OBJECT("object"),
    INTERFACE("interface"),
    VAL("val"),
    VAR("var"),
}

/**
 * One declaration in a generated file: what it is, what it is called, and where it starts.
 *
 * [lineIndex] is zero-based because that is what a lazy list scrolls by; [lineNumber] is the
 * one-based form a person reads in the gutter. Converting once, here, is cheaper than every
 * caller remembering which of the two a given value returns.
 */
internal data class CodeDeclaration(
    /** What the line declares. */
    val kind: CodeDeclarationKind,
    /** The declared name, without receiver, type parameters, or backticks. */
    val name: String,
    /** Zero-based index of the line the declaration starts on. */
    val lineIndex: Int,
    /** Nesting at the declaration: 0 at file level, 1 for a member, deeper when nested. */
    val depth: Int,
) {
    /** The one-based line a reader sees in the gutter. */
    val lineNumber: Int get() = lineIndex + 1

    /** The outline entry's text: the keyword and the name, as in `fun HomeScreen`. */
    val label: String get() = "${kind.keyword} $name"
}

/**
 * [content] split into lines, with a final newline not inventing an empty line at the end.
 *
 * Empty content is zero lines, not one empty line: a file with nothing in it has nothing to
 * number, and the screen says so instead of drawing a gutter beside a blank.
 */
internal fun codeLines(content: String): List<String> =
    if (content.isEmpty()) emptyList() else content.removeSuffix("\n").split("\n")

/** The short name a file tab shows: the last path segment, or the whole path when it has none. */
internal fun codeFileShortName(path: String): String = path.substringAfterLast('/')

/**
 * The outline of one generated file: its top-level declarations and their members, in order.
 *
 * ### Why a line parser and not a Kotlin parser
 *
 * The input is the generator's own output: formatted, one declaration per line, no syntax the
 * generator does not emit. A real parser would be a dependency bought to answer "which lines
 * declare something", and the answer only has to be good enough to jump by — a missed entry
 * costs a scroll, never correctness, because the text itself is shown in full either way.
 *
 * ### What counts as a declaration
 *
 * A `fun`, `class`, `object`, `interface`, `val`, or `var` at file level or directly inside a
 * type body. Locals inside a function, an `init` block, or a lambda are not outline entries,
 * the same way Android Studio's structure view leaves them out; telling the two apart is what
 * the block stack is for. Primary-constructor `val`/`var` parameters count as members of their
 * class, because in the generated data classes that is where the properties live.
 *
 * Strings, character literals, and comments are blanked before parsing, so a brace or a
 * keyword inside one can neither open a phantom block nor declare a phantom member. The known
 * limit is the formatting assumption above: several declarations sharing one line are read as
 * the first of them.
 */
internal fun codeOutline(content: String): List<CodeDeclaration> {
    val declarations = mutableListOf<CodeDeclaration>()
    val blocks = mutableListOf<BlockKind>()
    var constructorDepth: Int? = null
    var constructorParens = 0
    codeLines(blankLiteralsAndComments(content)).forEachIndexed { lineIndex, line ->
        val pendingDepth: Int? = constructorDepth
        if (pendingDepth != null) {
            candidateOf(line)
                ?.takeIf { it.kind == CodeDeclarationKind.VAL || it.kind == CodeDeclarationKind.VAR }
                ?.let { declarations += CodeDeclaration(it.kind, it.name, lineIndex, pendingDepth) }
            constructorParens += line.count { it == '(' } - line.count { it == ')' }
            val closing: Boolean = constructorParens <= 0
            if (closing) constructorDepth = null
            trackBlocks(line, if (closing) BlockKind.TYPE else BlockKind.OTHER, blocks)
            return@forEachIndexed
        }
        val candidate: Candidate? = candidateOf(line)
        val visible: Boolean = blocks.isEmpty() || blocks.last() == BlockKind.TYPE
        if (candidate != null && visible) {
            declarations += CodeDeclaration(candidate.kind, candidate.name, lineIndex, blocks.size)
            if (candidate.kind == CodeDeclarationKind.CLASS) {
                declarations += constructorProperties(line, lineIndex, blocks.size + 1)
                val open: Int = constructorParenIndex(line)
                if (open >= 0) {
                    constructorParens = line.count { it == '(' } - line.count { it == ')' }
                    if (constructorParens > 0) constructorDepth = blocks.size + 1
                }
            }
        }
        trackBlocks(
            line,
            when (candidate?.kind) {
                CodeDeclarationKind.CLASS,
                CodeDeclarationKind.OBJECT,
                CodeDeclarationKind.INTERFACE,
                -> BlockKind.TYPE

                CodeDeclarationKind.FUNCTION -> BlockKind.FUNCTION

                else -> BlockKind.OTHER
            },
            blocks,
        )
    }
    return declarations
}

/**
 * The zero-based lines of [lines] containing [query], ignoring case, in order.
 *
 * A blank query matches nothing rather than everything: the search field starts empty, and an
 * empty search that highlighted the whole file would be noise dressed as a result.
 */
internal fun codeSearchMatches(
    lines: List<String>,
    query: String,
): List<Int> {
    if (query.isBlank()) return emptyList()
    return lines.indices.filter { index -> lines[index].contains(query, ignoreCase = true) }
}

/** The first match after [afterLineIndex], wrapping to the first match; null when there are none. */
internal fun nextCodeMatch(
    matches: List<Int>,
    afterLineIndex: Int,
): Int? = matches.firstOrNull { it > afterLineIndex } ?: matches.firstOrNull()

/** The last match before [beforeLineIndex], wrapping to the last match; null when there are none. */
internal fun previousCodeMatch(
    matches: List<Int>,
    beforeLineIndex: Int,
): Int? = matches.lastOrNull { it < beforeLineIndex } ?: matches.lastOrNull()

/** What a brace block is, for deciding whether declarations inside it are members or locals. */
private enum class BlockKind { TYPE, FUNCTION, OTHER }

/** A declaration-shaped line, before the block stack decides whether it is an outline entry. */
private data class Candidate(
    val kind: CodeDeclarationKind,
    val name: String,
)

private const val MODIFIERS: String =
    "(?:public|private|internal|protected|open|final|abstract|sealed|data|enum|value|inner|" +
        "lateinit|const|override|suspend|inline|noinline|crossinline|operator|infix|external|" +
        "tailrec|actual|expect|annotation|companion)\\s+"

private const val PREFIX: String = "^\\s*(?:@[\\w.]+(?:\\([^()]*\\))?\\s*)*(?:$MODIFIERS)*"

private const val NAME: String = "`?([A-Za-z_]\\w*)`?"

private const val RECEIVER: String = "(?:[\\w.<>?,\\s]+?\\.)?"

private val CLASS_PATTERN = Regex(PREFIX + "class\\s+" + NAME)
private val INTERFACE_PATTERN = Regex(PREFIX + "(?:fun\\s+)?interface\\s+" + NAME)
private val OBJECT_PATTERN = Regex(PREFIX + "object(?:\\s+" + NAME + ")?\\s*(?::|\\{|$)")
private val FUNCTION_PATTERN =
    Regex(
        PREFIX + "fun\\s+(?:<[^>]+>\\s*)?" + RECEIVER + NAME + "\\s*(?:<[^>]+>\\s*)?\\(",
    )
private val PROPERTY_PATTERN =
    Regex(
        PREFIX + "(val|var)\\s+(?:<[^>]+>\\s*)?" + RECEIVER + NAME + "\\s*(?::|=|by\\b|get\\b|set\\b|$)",
    )
private val CONSTRUCTOR_PROPERTY_PATTERN = Regex("\\b(val|var)\\s+" + NAME)

/** The declaration [line] starts, or null when it starts none. Order matters: `fun interface`. */
private fun candidateOf(line: String): Candidate? {
    CLASS_PATTERN.find(line)?.let { return Candidate(CodeDeclarationKind.CLASS, it.groupValues[1]) }
    INTERFACE_PATTERN.find(line)?.let {
        return Candidate(CodeDeclarationKind.INTERFACE, it.groupValues[1])
    }
    OBJECT_PATTERN.find(line)?.let { match ->
        val name: String =
            match.groupValues[1].ifEmpty {
                if (line.contains("companion")) "companion" else return null
            }
        return Candidate(CodeDeclarationKind.OBJECT, name)
    }
    FUNCTION_PATTERN.find(line)?.let {
        return Candidate(CodeDeclarationKind.FUNCTION, it.groupValues[1])
    }
    PROPERTY_PATTERN.find(line)?.let { match ->
        val kind: CodeDeclarationKind =
            if (match.groupValues[1] == "var") CodeDeclarationKind.VAR else CodeDeclarationKind.VAL
        return Candidate(kind, match.groupValues[2])
    }
    return null
}

/**
 * Where the primary constructor's `(` sits on a class [line], or -1 when there is none.
 *
 * A `(` after a supertype colon belongs to the supertype call, not to a primary constructor,
 * so `class Foo : Bar(` has no constructor parameters to outline. A colon inside type
 * parameters (`class Foo<T : Any>(...)`) is a bound, not a supertype, and does not count.
 */
private fun constructorParenIndex(line: String): Int {
    val open: Int = line.indexOf('(')
    if (open < 0) return -1
    var angles = 0
    for (index in 0 until open) {
        when (line[index]) {
            '<' -> angles++
            '>' -> if (angles > 0) angles--
            ':' -> if (angles == 0) return -1
        }
    }
    return open
}

/** The `val`/`var` parameters of the primary constructor on a class [line], as members. */
private fun constructorProperties(
    line: String,
    lineIndex: Int,
    depth: Int,
): List<CodeDeclaration> {
    val open: Int = constructorParenIndex(line)
    if (open < 0) return emptyList()
    var level = 0
    var close = line.length
    for (index in open until line.length) {
        when (line[index]) {
            '(' -> {
                level++
            }

            ')' -> {
                level--
                if (level == 0) {
                    close = index
                    break
                }
            }
        }
    }
    return CONSTRUCTOR_PROPERTY_PATTERN
        .findAll(line.substring(open + 1, close))
        .map { match ->
            val kind: CodeDeclarationKind =
                if (match.groupValues[1] == "var") CodeDeclarationKind.VAR else CodeDeclarationKind.VAL
            CodeDeclaration(kind, match.groupValues[2], lineIndex, depth)
        }.toList()
}

/**
 * Pushes and pops [blocks] for the braces on [line].
 *
 * The first brace on the line opens as [firstBraceKind] — a declaration's body, or the class
 * body when a multi-line primary constructor closes on this line; later braces on the same line
 * are lambdas or nested calls and count as [BlockKind.OTHER], which hides their locals the
 * same way a function body does.
 */
private fun trackBlocks(
    line: String,
    firstBraceKind: BlockKind,
    blocks: MutableList<BlockKind>,
) {
    var firstBrace = true
    for (char in line) {
        when (char) {
            '{' -> {
                blocks += if (firstBrace) firstBraceKind else BlockKind.OTHER
                firstBrace = false
            }

            '}' -> {
                if (blocks.isNotEmpty()) blocks.removeAt(blocks.lastIndex)
            }
        }
    }
}

/**
 * [content] with strings, character literals, and comments replaced by spaces.
 *
 * Length and newlines are preserved, so a line index in the blanked text is the same line in
 * the original. Block comments nest, as they do in Kotlin; a string template is blanked with
 * its string, which is safe because its braces are balanced inside the quotes either way.
 */
private fun blankLiteralsAndComments(content: String): String {
    val blanked = StringBuilder(content.length)
    var index = 0
    while (index < content.length) {
        val rest: String = content.substring(index)
        index +=
            when {
                rest.startsWith("//") -> {
                    blankUntil(content, index, blanked) { it == '\n' }
                }

                rest.startsWith("/*") -> {
                    blankBlockComment(content, index, blanked)
                }

                rest.startsWith("\"\"\"") -> {
                    blankRawString(content, index, blanked)
                }

                content[index] == '"' -> {
                    blankQuoted(content, index, blanked, '"')
                }

                content[index] == '\'' -> {
                    blankQuoted(content, index, blanked, '\'')
                }

                else -> {
                    blanked.append(content[index])
                    1
                }
            }
    }
    return blanked.toString()
}

/** Blanks from [start] up to (not including) the first char matching [stop]; returns the count. */
private fun blankUntil(
    content: String,
    start: Int,
    blanked: StringBuilder,
    stop: (Char) -> Boolean,
): Int {
    var index = start
    while (index < content.length && !stop(content[index])) {
        blanked.append(if (content[index] == '\n') '\n' else ' ')
        index++
    }
    return index - start
}

/** Blanks a possibly nested block comment starting at [start]; returns the count blanked. */
private fun blankBlockComment(
    content: String,
    start: Int,
    blanked: StringBuilder,
): Int {
    var index = start
    var depth = 0
    while (index < content.length) {
        when {
            content.startsWith("/*", index) -> {
                depth++
                blanked.append("  ")
                index += 2
            }

            content.startsWith("*/", index) -> {
                depth--
                blanked.append("  ")
                index += 2
                if (depth == 0) break
            }

            else -> {
                blanked.append(if (content[index] == '\n') '\n' else ' ')
                index++
            }
        }
    }
    return index - start
}

/** Blanks a raw string starting at [start], quotes included; returns the count blanked. */
private fun blankRawString(
    content: String,
    start: Int,
    blanked: StringBuilder,
): Int {
    val end: Int = content.indexOf("\"\"\"", start + 3)
    val stop: Int = if (end < 0) content.length else end + 3
    for (index in start until stop) {
        blanked.append(if (content[index] == '\n') '\n' else ' ')
    }
    return stop - start
}

/** Blanks a quoted literal starting at [start], escapes included; returns the count blanked. */
private fun blankQuoted(
    content: String,
    start: Int,
    blanked: StringBuilder,
    quote: Char,
): Int {
    var index = start
    blanked.append(' ')
    index++
    while (index < content.length && content[index] != quote && content[index] != '\n') {
        if (content[index] == '\\' && index + 1 < content.length) {
            blanked.append("  ")
            index += 2
        } else {
            blanked.append(' ')
            index++
        }
    }
    if (index < content.length && content[index] == quote) {
        blanked.append(' ')
        index++
    }
    return index - start
}
