package dev.rotalex.lutter.cli.multitarget

/** Kind of value an option accepts. */
public enum class CliOptionKind {
    /** Flag without a value, for example --strict. */
    BOOLEAN,

    /** Exactly one value, for example --target flutter. */
    VALUE,

    /** Repeatable value, for example --target flutter --target html-css. */
    MULTI,

    /** Comma separated values accumulated across repetitions. */
    CSV,
}

/** Declarative description of one command line option. */
public data class CliOptionSpec(
    /** Long name without dashes, for example "target". */
    val name: String,
    /** Optional single letter short name without dash. */
    val short: String? = null,
    /** Value kind. */
    val kind: CliOptionKind = CliOptionKind.VALUE,
    /** Placeholder shown in help, for example "TARGET". */
    val valueName: String = "VALUE",
    /** Help text. */
    val description: String = "",
    /** Allowed values; empty means any value is accepted. */
    val choices: List<String> = emptyList(),
    /** Default value used when the option is absent. */
    val default: String? = null,
    /** Environment variable consulted when the option is absent. */
    val envVar: String? = null,
    /** Whether the option must be present. */
    val required: Boolean = false,
) {
    /** Renders the option as it appears in usage lines. */
    public fun usage(): String {
        val base = if (short != null) "-$short, --$name" else "    --$name"
        return when (kind) {
            CliOptionKind.BOOLEAN -> base
            CliOptionKind.VALUE -> "$base <$valueName>"
            CliOptionKind.MULTI -> "$base <$valueName>..."
            CliOptionKind.CSV -> "$base <$valueName,...>"
        }
    }
}

/** Declarative description of a positional argument. */
public data class CliPositionalSpec(
    /** Placeholder name shown in usage. */
    val name: String,
    /** Help text. */
    val description: String = "",
    /** Whether at least one value is required. */
    val required: Boolean = true,
    /** Whether several values may be given. */
    val variadic: Boolean = false,
) {
    /** Renders the positional as it appears in usage lines. */
    public fun usage(): String =
        when {
            variadic && required -> "<$name>..."
            variadic -> "[$name...]"
            required -> "<$name>"
            else -> "[$name]"
        }
}

/** Declarative description of one command, possibly with subcommands. */
public data class CliCommandSpec(
    /** Command path, for example listOf("project", "init"). */
    val path: List<String>,
    /** One line summary shown in command lists. */
    val summary: String,
    /** Longer description shown in command help. */
    val description: String = "",
    /** Options accepted by this command, beyond the global ones. */
    val options: List<CliOptionSpec> = emptyList(),
    /** Positional arguments. */
    val positionals: List<CliPositionalSpec> = emptyList(),
    /** Example invocations without the program name. */
    val examples: List<String> = emptyList(),
    /** Alternative names that resolve to this command. */
    val aliases: List<String> = emptyList(),
) {
    /** Space joined command path. */
    val name: String get() = path.joinToString(" ")

    /** Full usage line for this command. */
    public fun usageLine(program: String): String {
        val parts = mutableListOf(program, name)
        if (options.isNotEmpty()) parts += "[options]"
        parts += positionals.map { it.usage() }
        return parts.joinToString(" ")
    }
}

/** Result of parsing one invocation against a command specification. */
public data class CliParsedArgs(
    /** The matched command specification. */
    val spec: CliCommandSpec,
    /** Option values by long name; boolean flags store "true". */
    val options: Map<String, List<String>>,
    /** Positional values in order. */
    val positionals: List<String>,
) {
    /** True when a boolean flag is present. */
    public fun flag(name: String): Boolean = options[name]?.lastOrNull() == "true"

    /** Last value of an option, or its default, or null. */
    public fun value(name: String): String? =
        options[name]?.lastOrNull() ?: spec.options.firstOrNull { it.name == name }?.default

    /** All values of a repeatable option, splitting CSV entries. */
    public fun values(name: String): List<String> {
        val raw = options[name] ?: return emptyList()
        val spec = spec.options.firstOrNull { it.name == name }
        return if (spec?.kind == CliOptionKind.CSV) {
            raw.flatMap { entry -> entry.split(',').map { it.trim() }.filter { it.isNotEmpty() } }
        } else {
            raw
        }
    }

    /** Positional at [index], or null when absent. */
    public fun positional(index: Int): String? = positionals.getOrNull(index)

    /** Positional at [index], failing with a usage error when absent. */
    public fun requiredPositional(
        index: Int,
        label: String,
    ): String = positional(index) ?: throw CliUsageException("Missing required argument <$label> for '${spec.name}'")
}

/** Usage error: unknown command or option, bad value, missing argument. */
public class CliUsageException(
    message: String,
    /** Optional suggestion such as a similarly named command. */
    public val hint: String? = null,
) : Exception(message)

/**
 * Argument parser driven by [CliCommandSpec] declarations.
 *
 * Supports long options with "=" or a separate value, combined short flags,
 * "--" to stop option parsing, negative looking values after "=", repeatable
 * and CSV options, choice validation, environment fallbacks and
 * did-you-mean suggestions based on edit distance.
 */
public object CliArgParser {
    /** Global options accepted by every command. */
    public val globalOptions: List<CliOptionSpec> =
        listOf(
            CliOptionSpec(
                name = "format",
                kind = CliOptionKind.VALUE,
                valueName = "human|json",
                description = "Output format",
                choices = listOf("human", "json"),
                default = "human",
                envVar = "LUTTER_FORMAT",
            ),
            CliOptionSpec(
                name = "config",
                short = "c",
                kind = CliOptionKind.VALUE,
                valueName = "PATH",
                description = "Project configuration file",
                envVar = "LUTTER_CONFIG",
            ),
            CliOptionSpec(
                name = "quiet",
                short = "q",
                kind = CliOptionKind.BOOLEAN,
                description = "Suppress non-essential human output",
            ),
            CliOptionSpec(
                name = "verbose",
                short = "v",
                kind = CliOptionKind.BOOLEAN,
                description = "Print extra detail",
            ),
            CliOptionSpec(
                name = "no-color",
                kind = CliOptionKind.BOOLEAN,
                description = "Disable ANSI colors in human output",
                envVar = "NO_COLOR",
            ),
            CliOptionSpec(
                name = "help",
                short = "h",
                kind = CliOptionKind.BOOLEAN,
                description = "Show help for the command",
            ),
        )

    /**
     * Resolves the command path at the start of [args] against [specs].
     * Returns the matched spec and the remaining argument tokens.
     */
    public fun resolveCommand(
        args: List<String>,
        specs: List<CliCommandSpec>,
    ): Pair<CliCommandSpec, List<String>> {
        if (args.isEmpty()) {
            throw CliUsageException("No command given", "Run with 'help' to list commands")
        }
        val candidates = specs.sortedByDescending { it.path.size }
        for (spec in candidates) {
            if (args.size >= spec.path.size && args.subList(0, spec.path.size) == spec.path) {
                return spec to args.drop(spec.path.size)
            }
            if (spec.path.size == 1 && args.first() in spec.aliases) {
                return spec to args.drop(1)
            }
        }
        val typed = args.takeWhile { !it.startsWith("-") }.joinToString(" ")
        val known = specs.map { it.name } + specs.flatMap { it.aliases }
        val suggestion = closest(typed.ifEmpty { args.first() }, known)
        throw CliUsageException(
            "Unknown command '${args.first()}'",
            suggestion?.let { "Did you mean '$it'?" },
        )
    }

    /** Parses [tokens] (after the command path) against [spec] and globals. */
    public fun parse(
        spec: CliCommandSpec,
        tokens: List<String>,
        env: Map<String, String> = emptyMap(),
    ): CliParsedArgs {
        val allOptions =
            spec.options +
                globalOptions.filter { global ->
                    spec.options.none { it.name == global.name }
                }
        val byName = allOptions.associateBy { it.name }
        val byShort = allOptions.mapNotNull { option -> option.short?.let { it to option } }.toMap()
        val values = LinkedHashMap<String, MutableList<String>>()
        val positionals = mutableListOf<String>()
        var onlyPositional = false
        var index = 0
        while (index < tokens.size) {
            val token = tokens[index]
            when {
                onlyPositional -> {
                    positionals += token
                }

                token == "--" -> {
                    onlyPositional = true
                }

                token.startsWith("--") && token.length > 2 -> {
                    val body = token.substring(2)
                    val equals = body.indexOf('=')
                    val name = if (equals >= 0) body.substring(0, equals) else body
                    val inline = if (equals >= 0) body.substring(equals + 1) else null
                    val option = byName[name] ?: throw unknownOption(spec, name, allOptions)
                    index = consumeValue(option, inline, tokens, index, values)
                }

                token.startsWith("-") &&
                    token.length > 1 &&
                    token != "-" &&
                    !token[1].isDigit() -> {
                    index = consumeShort(spec, token, tokens, index, byShort, allOptions, values)
                }

                else -> {
                    positionals += token
                }
            }
            index++
        }
        applyEnvAndDefaults(allOptions, values, env)
        validateChoices(spec, allOptions, values)
        validateRequired(spec, allOptions, values)
        validatePositionals(spec, positionals)
        return CliParsedArgs(spec, values.mapValues { it.value.toList() }, positionals)
    }

    private fun consumeValue(
        option: CliOptionSpec,
        inline: String?,
        tokens: List<String>,
        index: Int,
        values: MutableMap<String, MutableList<String>>,
    ): Int {
        if (option.kind == CliOptionKind.BOOLEAN) {
            val flagValue =
                when (inline?.lowercase()) {
                    null, "true", "1", "yes" -> "true"

                    "false", "0", "no" -> "false"

                    else -> throw CliUsageException(
                        "Option --${option.name} is a flag and takes no value, got '$inline'",
                    )
                }
            values.getOrPut(option.name) { mutableListOf() } += flagValue
            return index
        }
        val value =
            inline ?: tokens.getOrNull(index + 1)?.takeUnless { it.startsWith("--") }
                ?: throw CliUsageException("Option --${option.name} requires a value <${option.valueName}>")
        addValue(option, value, values)
        return if (inline == null) index + 1 else index
    }

    private fun consumeShort(
        spec: CliCommandSpec,
        token: String,
        tokens: List<String>,
        index: Int,
        byShort: Map<String, CliOptionSpec>,
        allOptions: List<CliOptionSpec>,
        values: MutableMap<String, MutableList<String>>,
    ): Int {
        var cursor = index
        val letters = token.substring(1)
        var position = 0
        while (position < letters.length) {
            val letter = letters[position].toString()
            val option =
                byShort[letter]
                    ?: throw unknownOption(spec, letter, allOptions, short = true)
            if (option.kind == CliOptionKind.BOOLEAN) {
                values.getOrPut(option.name) { mutableListOf() } += "true"
                position++
            } else {
                val rest = letters.substring(position + 1)
                val inline =
                    when {
                        rest.startsWith("=") -> rest.substring(1)
                        rest.isNotEmpty() -> rest
                        else -> null
                    }
                cursor = consumeValue(option, inline, tokens, cursor, values)
                position = letters.length
            }
        }
        return cursor
    }

    private fun addValue(
        option: CliOptionSpec,
        value: String,
        values: MutableMap<String, MutableList<String>>,
    ) {
        val existing = values[option.name]
        if (existing != null && option.kind == CliOptionKind.VALUE) {
            throw CliUsageException("Option --${option.name} may only be given once")
        }
        values.getOrPut(option.name) { mutableListOf() } += value
    }

    private fun applyEnvAndDefaults(
        options: List<CliOptionSpec>,
        values: MutableMap<String, MutableList<String>>,
        env: Map<String, String>,
    ) {
        for (option in options) {
            if (values.containsKey(option.name)) continue
            val fromEnv = option.envVar?.let { env[it] }?.takeIf { it.isNotEmpty() }
            when {
                fromEnv != null && option.kind == CliOptionKind.BOOLEAN -> {
                    values[option.name] =
                        mutableListOf(
                            if (fromEnv.lowercase() in setOf("0", "false", "no")) "false" else "true",
                        )
                }

                fromEnv != null -> {
                    values[option.name] = mutableListOf(fromEnv)
                }

                option.default != null -> {
                    values[option.name] = mutableListOf(option.default)
                }
            }
        }
    }

    private fun validateChoices(
        spec: CliCommandSpec,
        options: List<CliOptionSpec>,
        values: Map<String, List<String>>,
    ) {
        for (option in options) {
            if (option.choices.isEmpty()) continue
            val given = values[option.name] ?: continue
            val expanded =
                if (option.kind == CliOptionKind.CSV) {
                    given.flatMap { it.split(',').map { part -> part.trim() } }
                } else {
                    given
                }
            for (value in expanded) {
                if (value !in option.choices) {
                    throw CliUsageException(
                        "Invalid value '$value' for --${option.name} in '${spec.name}'",
                        "Allowed values: ${option.choices.joinToString(", ")}",
                    )
                }
            }
        }
    }

    private fun validateRequired(
        spec: CliCommandSpec,
        options: List<CliOptionSpec>,
        values: Map<String, List<String>>,
    ) {
        for (option in options) {
            if (option.required && values[option.name].isNullOrEmpty()) {
                throw CliUsageException(
                    "Missing required option --${option.name} <${option.valueName}> for '${spec.name}'",
                )
            }
        }
    }

    private fun validatePositionals(
        spec: CliCommandSpec,
        positionals: List<String>,
    ) {
        val required = spec.positionals.count { it.required }
        if (positionals.size < required) {
            val missing = spec.positionals[positionals.size]
            throw CliUsageException(
                "Missing required argument <${missing.name}> for '${spec.name}'",
                missing.description.takeIf { it.isNotEmpty() },
            )
        }
        val variadic = spec.positionals.any { it.variadic }
        if (!variadic && positionals.size > spec.positionals.size) {
            val extra = positionals.drop(spec.positionals.size)
            throw CliUsageException(
                "Unexpected argument '${extra.first()}' for '${spec.name}'",
                "Usage: ${spec.usageLine("lutter")}",
            )
        }
    }

    private fun unknownOption(
        spec: CliCommandSpec,
        name: String,
        options: List<CliOptionSpec>,
        short: Boolean = false,
    ): CliUsageException {
        val known = options.map { it.name }
        val suggestion = if (short) null else closest(name, known)
        val rendered = if (short) "-$name" else "--$name"
        return CliUsageException(
            "Unknown option $rendered for '${spec.name}'",
            suggestion?.let { "Did you mean --$it?" },
        )
    }

    /** Closest candidate by edit distance, or null when nothing is close. */
    public fun closest(
        typed: String,
        candidates: List<String>,
    ): String? {
        val best =
            candidates.minByOrNull { editDistance(typed.lowercase(), it.lowercase()) }
                ?: return null
        val distance = editDistance(typed.lowercase(), best.lowercase())
        val threshold = maxOf(2, typed.length / 3)
        return best.takeIf { distance <= threshold }
    }

    /** Levenshtein edit distance between two strings. */
    public fun editDistance(
        left: String,
        right: String,
    ): Int {
        if (left == right) return 0
        if (left.isEmpty()) return right.length
        if (right.isEmpty()) return left.length
        var previous = IntArray(right.length + 1) { it }
        var current = IntArray(right.length + 1)
        for (i in 1..left.length) {
            current[0] = i
            for (j in 1..right.length) {
                val cost = if (left[i - 1] == right[j - 1]) 0 else 1
                current[j] =
                    minOf(
                        previous[j] + 1,
                        current[j - 1] + 1,
                        previous[j - 1] + cost,
                    )
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[right.length]
    }
}

/** Renders human help text from command specifications. */
public object CliHelp {
    /** Renders the top level help listing every command grouped by first word. */
    public fun renderIndex(
        program: String,
        version: String,
        specs: List<CliCommandSpec>,
    ): String {
        val out = StringBuilder()
        out.appendLine("$program $version - multi-target UI document tool")
        out.appendLine()
        out.appendLine("Usage: $program <command> [options] [arguments]")
        out.appendLine()
        out.appendLine("Commands:")
        val width = specs.maxOfOrNull { it.name.length } ?: 0
        var lastGroup: String? = null
        for (spec in specs.sortedBy { it.name }) {
            val group = spec.path.first()
            if (lastGroup != null && group != lastGroup) out.appendLine()
            lastGroup = group
            out.appendLine("  ${spec.name.padEnd(width)}  ${spec.summary}")
        }
        out.appendLine()
        out.appendLine("Global options:")
        appendOptions(out, CliArgParser.globalOptions)
        out.appendLine()
        out.appendLine("Run '$program help <command>' for command details.")
        out.appendLine("Exit codes: 0 ok, 1 validation, 2 usage, 3 io or config, 4 backend, 5 internal.")
        return out.toString().trimEnd()
    }

    /** Renders help for one command. */
    public fun renderCommand(
        program: String,
        spec: CliCommandSpec,
    ): String {
        val out = StringBuilder()
        out.appendLine("${spec.name} - ${spec.summary}")
        out.appendLine()
        out.appendLine("Usage: ${spec.usageLine(program)}")
        if (spec.aliases.isNotEmpty()) {
            out.appendLine("Aliases: ${spec.aliases.joinToString(", ")}")
        }
        if (spec.description.isNotEmpty()) {
            out.appendLine()
            out.appendLine(wrap(spec.description, 78))
        }
        if (spec.positionals.isNotEmpty()) {
            out.appendLine()
            out.appendLine("Arguments:")
            val width = spec.positionals.maxOf { it.usage().length }
            for (positional in spec.positionals) {
                out.appendLine("  ${positional.usage().padEnd(width)}  ${positional.description}")
            }
        }
        if (spec.options.isNotEmpty()) {
            out.appendLine()
            out.appendLine("Options:")
            appendOptions(out, spec.options)
        }
        out.appendLine()
        out.appendLine("Global options:")
        appendOptions(out, CliArgParser.globalOptions)
        if (spec.examples.isNotEmpty()) {
            out.appendLine()
            out.appendLine("Examples:")
            for (example in spec.examples) {
                out.appendLine("  $program $example")
            }
        }
        return out.toString().trimEnd()
    }

    private fun appendOptions(
        out: StringBuilder,
        options: List<CliOptionSpec>,
    ) {
        val width = options.maxOfOrNull { it.usage().length } ?: 0
        for (option in options) {
            val suffix =
                buildString {
                    if (option.choices.isNotEmpty()) {
                        append(" (one of: ${option.choices.joinToString(", ")})")
                    }
                    if (option.default != null) append(" (default: ${option.default})")
                    if (option.envVar != null) append(" (env: ${option.envVar})")
                    if (option.required) append(" (required)")
                }
            out.appendLine("  ${option.usage().padEnd(width)}  ${option.description}$suffix")
        }
    }

    /** Word wraps [text] to at most [width] columns. */
    public fun wrap(
        text: String,
        width: Int,
    ): String {
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in text.split(Regex("\\s+")).filter { it.isNotEmpty() }) {
            if (current.isEmpty()) {
                current.append(word)
            } else if (current.length + 1 + word.length <= width) {
                current.append(' ').append(word)
            } else {
                lines += current.toString()
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines += current.toString()
        return lines.joinToString("\n")
    }
}
