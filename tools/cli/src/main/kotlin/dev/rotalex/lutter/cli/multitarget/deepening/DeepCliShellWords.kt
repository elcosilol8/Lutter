package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Shell word tokenizing, quoting and expansion for CLI recipes.
 *
 * Command examples, completion scripts and copy-pasteable invocations must survive the
 * shell they target. This module implements the quoting rules that differ between POSIX
 * shells, fish, PowerShell and cmd as pure functions over strings.
 *
 * Shell dialect whose quoting rules apply.
 */
public enum class DeepCliShell(
    /** Human readable shell name. */
    public val label: String,
    /** True for bash and zsh style POSIX quoting. */
    public val posixLike: Boolean,
) {
    /** Bourne again shell. */
    BASH("bash", true),

    /** Z shell. */
    ZSH("zsh", true),

    /** Friendly interactive shell. */
    FISH("fish", false),

    /** Microsoft PowerShell. */
    POWERSHELL("PowerShell", false),

    /** Windows command interpreter. */
    CMD("cmd", false),
    ;

    /** Lowercase shell identifier. */
    public fun slug(): String = name.lowercase()
}

/** One segment of a compound command line. */
public data class DeepCliShellSegment(
    /** Operator before this segment: empty, &&, ||, ; or |. */
    val operatorBefore: String,
    /** Words of the segment after tokenizing. */
    val words: List<String>,
)

/** Tokenizing, quoting and expansion helpers for shell command lines. */
public object DeepCliShellWords {
    /** Characters that force quoting in POSIX-like shells. */
    private const val POSIX_SPECIALS: String = " \t\n\"'\\$`!#&;|*?~<>^()[]{}"

    /** True when a word can be emitted without quotes in the shell. */
    public fun needsQuoting(
        word: String,
        shell: DeepCliShell,
    ): Boolean {
        if (word.isEmpty()) return true
        return when (shell) {
            DeepCliShell.BASH, DeepCliShell.ZSH -> {
                word.any { it in POSIX_SPECIALS }
            }

            DeepCliShell.FISH -> {
                word.any { it in " \t\n\"'\\$#&;|*?~<>()[]{}" }
            }

            DeepCliShell.POWERSHELL -> {
                word.any { it in " \t\n\"'`$#&;|*?<>(),@{}[]" }
            }

            DeepCliShell.CMD -> {
                word.any { it in " \t\n\"&|<>^%" }
            }
        }
    }

    /**
     * Quotes one word for the shell, or returns it unchanged when safe.
     *
     * POSIX shells prefer single quotes, fish escapes inside single
     * quotes, PowerShell doubles single quotes and cmd uses double
     * quotes with backslash escaping.
     */
    public fun quote(
        word: String,
        shell: DeepCliShell,
    ): String {
        if (!needsQuoting(word, shell)) return word
        return when (shell) {
            DeepCliShell.BASH, DeepCliShell.ZSH -> {
                "'" + word.replace("'", "'\\''") + "'"
            }

            DeepCliShell.FISH -> {
                "'" + word.replace("\\", "\\\\").replace("'", "\\'") + "'"
            }

            DeepCliShell.POWERSHELL -> {
                "'" + word.replace("'", "''") + "'"
            }

            DeepCliShell.CMD -> {
                "\"" + word.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            }
        }
    }

    /** Joins words into one command line for the shell. */
    public fun join(
        words: List<String>,
        shell: DeepCliShell,
    ): String = words.joinToString(" ") { quote(it, shell) }

    /**
     * Splits a command line into words using the shell quoting rules.
     *
     * POSIX comments starting with # at a word boundary end the line.
     * Unterminated quotes consume the rest of the line instead of
     * failing, which keeps completion and recipe parsing forgiving.
     */
    public fun tokenize(
        line: String,
        shell: DeepCliShell,
    ): List<String> {
        val words = mutableListOf<String>()
        var current = StringBuilder()
        var hasCurrent = false
        var index = 0

        fun flush() {
            if (hasCurrent) {
                words += current.toString()
                current = StringBuilder()
                hasCurrent = false
            }
        }
        while (index < line.length) {
            val char = line[index]
            when {
                char == ' ' || char == '\t' || char == '\n' -> {
                    flush()
                    index++
                }

                char == '#' && !hasCurrent && shell != DeepCliShell.CMD -> {
                    return words
                }

                char == '\'' && shell != DeepCliShell.CMD -> {
                    hasCurrent = true
                    index++
                    while (index < line.length) {
                        val inner = line[index]
                        if (shell == DeepCliShell.FISH && inner == '\\' &&
                            index + 1 < line.length &&
                            (line[index + 1] == '\'' || line[index + 1] == '\\')
                        ) {
                            current.append(line[index + 1])
                            index += 2
                            continue
                        }
                        if (inner == '\'') {
                            if (shell == DeepCliShell.POWERSHELL &&
                                index + 1 < line.length && line[index + 1] == '\''
                            ) {
                                current.append('\'')
                                index += 2
                                continue
                            }
                            index++
                            break
                        }
                        current.append(inner)
                        index++
                    }
                }

                char == '"' -> {
                    hasCurrent = true
                    index++
                    while (index < line.length) {
                        val inner = line[index]
                        when {
                            inner == '"' -> {
                                index++
                                break
                            }

                            inner == '\\' && shell.posixLike &&
                                index + 1 < line.length &&
                                line[index + 1] in "\"\\$`\n" -> {
                                if (line[index + 1] != '\n') {
                                    current.append(line[index + 1])
                                }
                                index += 2
                            }

                            inner == '`' && shell == DeepCliShell.POWERSHELL &&
                                index + 1 < line.length -> {
                                current.append(line[index + 1])
                                index += 2
                            }

                            inner == '\\' && shell == DeepCliShell.CMD &&
                                index + 1 < line.length &&
                                line[index + 1] in "\"\\" -> {
                                current.append(line[index + 1])
                                index += 2
                            }

                            else -> {
                                current.append(inner)
                                index++
                            }
                        }
                    }
                }

                char == '\\' && shell.posixLike && index + 1 < line.length -> {
                    hasCurrent = true
                    if (line[index + 1] != '\n') current.append(line[index + 1])
                    index += 2
                }

                char == '`' && shell == DeepCliShell.POWERSHELL &&
                    index + 1 < line.length -> {
                    hasCurrent = true
                    current.append(line[index + 1])
                    index += 2
                }

                else -> {
                    hasCurrent = true
                    current.append(char)
                    index++
                }
            }
        }
        flush()
        return words
    }

    /**
     * Splits a compound command line on top level operators.
     *
     * Operators inside quotes do not split. Each segment carries the
     * operator that preceded it, which lets callers explain or rewrite
     * chained recipes without losing their structure.
     */
    public fun splitChain(
        line: String,
        shell: DeepCliShell,
    ): List<DeepCliShellSegment> {
        val segments = mutableListOf<DeepCliShellSegment>()
        var operator = ""
        var start = 0
        var index = 0
        var quote: Char? = null

        fun emit(end: Int) {
            val words = tokenize(line.substring(start, end), shell)
            if (words.isNotEmpty()) {
                segments += DeepCliShellSegment(operator, words)
            }
        }
        while (index < line.length) {
            val char = line[index]
            val activeQuote = quote
            when {
                activeQuote != null -> {
                    if (char == activeQuote) quote = null
                    index++
                }

                char == '\'' || char == '"' -> {
                    quote = char
                    index++
                }

                char == '\\' && shell.posixLike -> {
                    index += 2
                }

                line.startsWith("&&", index) || line.startsWith("||", index) -> {
                    emit(index)
                    operator = line.substring(index, index + 2)
                    index += 2
                    start = index
                }

                char == ';' || char == '|' -> {
                    emit(index)
                    operator = char.toString()
                    index++
                    start = index
                }

                else -> {
                    index++
                }
            }
        }
        emit(line.length)
        return segments
    }

    /**
     * Expands environment references in one word.
     *
     * POSIX and fish forms are $NAME and ${NAME}, with ${NAME:-default}
     * and ${NAME-default} fallbacks. PowerShell uses $env:NAME and cmd
     * uses %NAME%. Unknown variables expand to empty text, matching
     * shell behavior, unless a default is given.
     */
    public fun expandEnv(
        word: String,
        env: Map<String, String>,
        shell: DeepCliShell,
    ): String {
        if (shell == DeepCliShell.CMD) {
            return Regex("%([A-Za-z_][A-Za-z0-9_]*)%").replace(word) { match ->
                env[match.groupValues[1]] ?: env[match.groupValues[1].uppercase()] ?: ""
            }
        }
        var result = word
        result =
            Regex("\\$\\{([A-Za-z_][A-Za-z0-9_]*)(:-|-)?([^}]*)\\}")
                .replace(result) { match ->
                    val name = match.groupValues[1]
                    val operator = match.groupValues[2]
                    val fallback = match.groupValues[3]
                    val value = env[name]
                    when {
                        operator == ":-" && value.isNullOrEmpty() -> fallback
                        operator == "-" && value == null -> fallback
                        else -> value ?: ""
                    }
                }
        if (shell == DeepCliShell.POWERSHELL) {
            result =
                Regex("\\\$env:([A-Za-z_][A-Za-z0-9_]*)", RegexOption.IGNORE_CASE)
                    .replace(result) { match -> env[match.groupValues[1]] ?: "" }
        }
        result =
            Regex("\\\$([A-Za-z_][A-Za-z0-9_]*)").replace(result) { match ->
                env[match.groupValues[1]] ?: ""
            }
        return result
    }

    /** Expands a leading tilde to the home directory when present. */
    public fun expandTilde(
        word: String,
        home: String,
    ): String =
        when {
            word == "~" -> home
            word.startsWith("~/") -> home.trimEnd('/') + word.substring(1)
            else -> word
        }

    /** Expands tilde and environment references in every word. */
    public fun expandAll(
        words: List<String>,
        env: Map<String, String>,
        home: String,
        shell: DeepCliShell,
    ): List<String> = words.map { expandEnv(expandTilde(it, home), env, shell) }

    /**
     * Escapes a word for use inside a completion candidate list.
     *
     * Colons and equals signs are escaped for zsh style completion and
     * spaces are backslash escaped for POSIX shells.
     */
    public fun escapeForCompletion(
        word: String,
        shell: DeepCliShell,
    ): String =
        when (shell) {
            DeepCliShell.ZSH -> {
                word
                    .replace("\\", "\\\\")
                    .replace(":", "\\:")
                    .replace("=", "\\=")
                    .replace(" ", "\\ ")
            }

            DeepCliShell.BASH, DeepCliShell.FISH -> {
                word.replace(" ", "\\ ")
            }

            DeepCliShell.POWERSHELL, DeepCliShell.CMD -> {
                quote(word, shell)
            }
        }

    /** True when tokenizing the quoted words reproduces them exactly. */
    public fun roundTrips(
        words: List<String>,
        shell: DeepCliShell,
    ): Boolean = tokenize(join(words, shell), shell) == words
}
