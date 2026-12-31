package dev.rotalex.lutter.cli.multitarget

/**
 * Declarative command catalog for the multi-target CLI.
 *
 * The parser, help renderer, shell completion generator and schema command
 * all read these specifications, so a command is declared exactly once.
 */
public object MtCliCommands {
    /** Program name used in usage lines. */
    public const val PROGRAM: String = "lutter"

    /** CLI version. */
    public const val CLI_VERSION: String = "1.0.0"

    /** Specification of the help command. */
    public val HELP: CliCommandSpec =
        CliCommandSpec(
            path = listOf("help"),
            summary = "Show help for a command",
            description =
                "With no argument lists every command. With a command name prints its usage, options " +
                    "and examples.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "command",
                        description = "Command name such as generate or project init",
                        required = false,
                        variadic = true,
                    ),
                ),
            examples = listOf("help", "help generate", "help project init"),
        )

    /** Specification of the version command. */
    public val VERSION: CliCommandSpec =
        CliCommandSpec(
            path = listOf("version"),
            summary = "Print the CLI version",
            description = "Prints the version and the registered backend targets.",
            examples = listOf("version"),
            aliases = listOf("--version"),
        )

    /** Specification of the targets list command. */
    public val TARGETS_LIST: CliCommandSpec =
        CliCommandSpec(
            path = listOf("targets", "list"),
            summary = "List generation targets",
            description =
                "Lists every known target with its language and whether a backend is registered in this build.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "registered",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Only targets with a registered backend",
                    ),
                ),
            examples = listOf("targets list", "targets list --format json"),
        )

    /** Specification of the targets show command. */
    public val TARGETS_SHOW: CliCommandSpec =
        CliCommandSpec(
            path = listOf("targets", "show"),
            summary = "Show one target in detail",
            description = "Shows capabilities, limitations and file extensions for one target.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "target",
                        description = "Target id such as flutter",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("targets show flutter"),
        )

    /** Specification of the project init command. */
    public val PROJECT_INIT: CliCommandSpec =
        CliCommandSpec(
            path = listOf("project", "init"),
            summary = "Create a project configuration and sample document",
            description =
                "Writes lutter.json and a starter document. Refuses to overwrite existing files " +
                    "unless --force is given.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "name",
                        kind = CliOptionKind.VALUE,
                        valueName = "NAME",
                        description = "Project name",
                    ),
                    CliOptionSpec(
                        name = "document",
                        kind = CliOptionKind.VALUE,
                        valueName = "PATH",
                        description = "Document path to create",
                    ),
                    CliOptionSpec(
                        name = "target",
                        short = "t",
                        kind = CliOptionKind.CSV,
                        valueName = "TARGET",
                        description = "Target id, repeatable or comma separated",
                    ),
                    CliOptionSpec(
                        name = "force",
                        short = "f",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Overwrite existing files",
                    ),
                    CliOptionSpec(
                        name = "dir",
                        kind = CliOptionKind.VALUE,
                        valueName = "DIR",
                        description = "Project directory",
                    ),
                ),
            examples = listOf("project init --name shop --target flutter,html-css"),
        )

    /** Specification of the project info command. */
    public val PROJECT_INFO: CliCommandSpec =
        CliCommandSpec(
            path = listOf("project", "info"),
            summary = "Show project configuration",
            description =
                "Loads lutter.json (discovered upward from the working directory) and prints the " +
                    "effective configuration.",
            examples = listOf("project info"),
        )

    /** Specification of the config show command. */
    public val CONFIG_SHOW: CliCommandSpec =
        CliCommandSpec(
            path = listOf("config", "show"),
            summary = "Show effective configuration as JSON",
            description = "Prints the configuration exactly as it would be written back to disk.",
            examples = listOf("config show --format json"),
        )

    /** Specification of the config get command. */
    public val CONFIG_GET: CliCommandSpec =
        CliCommandSpec(
            path = listOf("config", "get"),
            summary = "Read one configuration value",
            description = "Reads name, document, outputDir, strict, format or targets.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "key",
                        description = "Configuration key",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("config get document"),
        )

    /** Specification of the config set command. */
    public val CONFIG_SET: CliCommandSpec =
        CliCommandSpec(
            path = listOf("config", "set"),
            summary = "Write one configuration value",
            description = "Updates lutter.json in place, validating the new value first.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "key",
                        description = "Configuration key",
                        required = true,
                        variadic = false,
                    ),
                    CliPositionalSpec(
                        name = "value",
                        description = "New value",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("config set strict true", "config set targets flutter,html-css"),
        )

    /** Specification of the config validate command. */
    public val CONFIG_VALIDATE: CliCommandSpec =
        CliCommandSpec(
            path = listOf("config", "validate"),
            summary = "Validate the project configuration",
            description = "Reports configuration problems without running any other command.",
            examples = listOf("config validate"),
        )

    /** Specification of the document list command. */
    public val DOCUMENT_LIST: CliCommandSpec =
        CliCommandSpec(
            path = listOf("document", "list"),
            summary = "List documents in the project",
            description = "Scans the project directory and configured document paths, decoding headers.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "dir",
                        kind = CliOptionKind.VALUE,
                        valueName = "DIR",
                        description = "Directory to scan",
                    ),
                ),
            examples = listOf("document list"),
        )

    /** Specification of the document show command. */
    public val DOCUMENT_SHOW: CliCommandSpec =
        CliCommandSpec(
            path = listOf("document", "show"),
            summary = "Show a document summary",
            description = "Prints document metadata, screens and statistics.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("document show app.json"),
        )

    /** Specification of the document stats command. */
    public val DOCUMENT_STATS: CliCommandSpec =
        CliCommandSpec(
            path = listOf("document", "stats"),
            summary = "Show document statistics",
            description = "Counts nodes per kind, depth, routes and tokens.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("document stats app.json --format json"),
        )

    /** Specification of the document tree command. */
    public val DOCUMENT_TREE: CliCommandSpec =
        CliCommandSpec(
            path = listOf("document", "tree"),
            summary = "Print the node tree of a screen",
            description = "Prints an indented tree for one screen, or every screen when none is named.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "screen",
                        kind = CliOptionKind.VALUE,
                        valueName = "NAME",
                        description = "Screen name or id",
                    ),
                    CliOptionSpec(
                        name = "depth",
                        kind = CliOptionKind.VALUE,
                        valueName = "N",
                        description = "Maximum depth to print",
                    ),
                ),
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("document tree app.json --screen Home"),
        )

    /** Specification of the document screens command. */
    public val DOCUMENT_SCREENS: CliCommandSpec =
        CliCommandSpec(
            path = listOf("document", "screens"),
            summary = "List screens and routes",
            description = "Lists screen ids, names, routes and node counts.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("document screens app.json"),
        )

    /** Specification of the validate command. */
    public val VALIDATE: CliCommandSpec =
        CliCommandSpec(
            path = listOf("validate"),
            summary = "Validate a document",
            description =
                "Runs kind, prop, reference and target-fit validation. Errors exit 1; warnings also " +
                    "fail with --strict.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "strict",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Treat warnings as errors",
                    ),
                    CliOptionSpec(
                        name = "target",
                        short = "t",
                        kind = CliOptionKind.CSV,
                        valueName = "TARGET",
                        description = "Target id, repeatable or comma separated",
                    ),
                    CliOptionSpec(
                        name = "max-nodes",
                        kind = CliOptionKind.VALUE,
                        valueName = "N",
                        description = "Maximum node count",
                    ),
                ),
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("validate app.json", "validate app.json --strict --target flutter"),
            aliases = listOf("check"),
        )

    /** Specification of the generate command. */
    public val GENERATE: CliCommandSpec =
        CliCommandSpec(
            path = listOf("generate"),
            summary = "Generate code for one or more targets",
            description =
                "Runs the injected backend for each target, writes files under the output directory " +
                    "and records a manifest with checksums. Use --dry-run to preview and --check to verify existing " +
                    "output is current.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "target",
                        short = "t",
                        kind = CliOptionKind.CSV,
                        valueName = "TARGET",
                        description = "Target id, repeatable or comma separated",
                    ),
                    CliOptionSpec(
                        name = "out",
                        short = "o",
                        kind = CliOptionKind.VALUE,
                        valueName = "DIR",
                        description = "Output directory",
                    ),
                    CliOptionSpec(
                        name = "all",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Generate for every registered target",
                    ),
                    CliOptionSpec(
                        name = "dry-run",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Print planned files without writing",
                    ),
                    CliOptionSpec(
                        name = "check",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Fail when existing output differs",
                    ),
                    CliOptionSpec(
                        name = "force",
                        short = "f",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Overwrite files even when unchanged checks fail",
                    ),
                    CliOptionSpec(
                        name = "strict",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Fail on validation warnings",
                    ),
                ),
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("generate app.json --target flutter", "generate --all --out build/gen"),
            aliases = listOf("codegen"),
        )

    /** Specification of the export command. */
    public val EXPORT: CliCommandSpec =
        CliCommandSpec(
            path = listOf("export"),
            summary = "Export a document bundle",
            description =
                "Writes a bundle directory or zip containing the document, generated code per target " +
                    "and a manifest with checksums.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "target",
                        short = "t",
                        kind = CliOptionKind.CSV,
                        valueName = "TARGET",
                        description = "Target id, repeatable or comma separated",
                    ),
                    CliOptionSpec(
                        name = "out",
                        short = "o",
                        kind = CliOptionKind.VALUE,
                        valueName = "PATH",
                        description = "Bundle path; .zip writes an archive",
                    ),
                    CliOptionSpec(
                        name = "all",
                        kind = CliOptionKind.BOOLEAN,
                        description = "Export every registered target",
                    ),
                ),
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "document",
                        description = "Document JSON path; defaults to the project document",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("export app.json --target html-css --out bundle.zip"),
        )

    /** Specification of the doctor command. */
    public val DOCTOR: CliCommandSpec =
        CliCommandSpec(
            path = listOf("doctor"),
            summary = "Diagnose project, document and backends",
            description =
                "Checks configuration, document validity, backend registration, output writability " +
                    "and target readiness. Exits 1 when any check fails.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "document",
                        kind = CliOptionKind.VALUE,
                        valueName = "PATH",
                        description = "Document to check",
                    ),
                    CliOptionSpec(
                        name = "target",
                        short = "t",
                        kind = CliOptionKind.CSV,
                        valueName = "TARGET",
                        description = "Target id, repeatable or comma separated",
                    ),
                ),
            examples = listOf("doctor", "doctor --format json"),
        )

    /** Specification of the schema command. */
    public val SCHEMA: CliCommandSpec =
        CliCommandSpec(
            path = listOf("schema"),
            summary = "Print a JSON schema",
            description = "Prints the schema for document, config or a command name.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "name",
                        description = "document, config or a command name",
                        required = false,
                        variadic = false,
                    ),
                ),
            examples = listOf("schema document", "schema config"),
        )

    /** Specification of the diff command. */
    public val DIFF: CliCommandSpec =
        CliCommandSpec(
            path = listOf("diff"),
            summary = "Compare two documents",
            description =
                "Structural diff of screens, nodes and props between two document files. Exits 1 when " +
                    "they differ.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "left",
                        description = "First document",
                        required = true,
                        variadic = false,
                    ),
                    CliPositionalSpec(
                        name = "right",
                        description = "Second document",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("diff old.json new.json"),
        )

    /** Specification of the completion command. */
    public val COMPLETION: CliCommandSpec =
        CliCommandSpec(
            path = listOf("completion"),
            summary = "Print shell completion script",
            description = "Generates completion for bash, zsh or fish from the command specifications.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "shell",
                        description = "bash, zsh or fish",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("completion bash"),
        )

    /** Specification of the kinds list command. */
    public val KINDS_LIST: CliCommandSpec =
        CliCommandSpec(
            path = listOf("kinds", "list"),
            summary = "List node kinds",
            description = "Lists every node kind with category and required props.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "category",
                        kind = CliOptionKind.VALUE,
                        valueName = "NAME",
                        description = "Only kinds in this category",
                    ),
                ),
            examples = listOf("kinds list", "kinds list --category input"),
        )

    /** Specification of the kinds show command. */
    public val KINDS_SHOW: CliCommandSpec =
        CliCommandSpec(
            path = listOf("kinds", "show"),
            summary = "Show one node kind",
            description = "Shows allowed props, child bounds and description for one kind.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "kind",
                        description = "Kind name such as Column",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("kinds show Button"),
        )

    /** Specification of the props list command. */
    public val PROPS_LIST: CliCommandSpec =
        CliCommandSpec(
            path = listOf("props", "list"),
            summary = "List common props",
            description = "Lists every common prop with its type and bounds.",
            examples = listOf("props list"),
        )

    /** Specification of the diagnostics list command. */
    public val DIAGNOSTICS_LIST: CliCommandSpec =
        CliCommandSpec(
            path = listOf("diagnostics", "list"),
            summary = "List diagnostic codes",
            description = "Lists every diagnostic code the validator can emit with severity and remediation.",
            options =
                listOf(
                    CliOptionSpec(
                        name = "severity",
                        kind = CliOptionKind.VALUE,
                        valueName = "LEVEL",
                        description = "Only info, warning or error",
                        choices = listOf("info", "warning", "error"),
                    ),
                ),
            examples = listOf("diagnostics list"),
        )

    /** Specification of the diagnostics show command. */
    public val DIAGNOSTICS_SHOW: CliCommandSpec =
        CliCommandSpec(
            path = listOf("diagnostics", "show"),
            summary = "Explain one diagnostic code",
            description = "Shows explanation and remediation for one code such as MT1003.",
            positionals =
                listOf(
                    CliPositionalSpec(
                        name = "code",
                        description = "Diagnostic code",
                        required = true,
                        variadic = false,
                    ),
                ),
            examples = listOf("diagnostics show MT1003"),
        )

    /** Every command specification. */
    public val all: List<CliCommandSpec> =
        listOf(
            HELP,
            VERSION,
            TARGETS_LIST,
            TARGETS_SHOW,
            PROJECT_INIT,
            PROJECT_INFO,
            CONFIG_SHOW,
            CONFIG_GET,
            CONFIG_SET,
            CONFIG_VALIDATE,
            DOCUMENT_LIST,
            DOCUMENT_SHOW,
            DOCUMENT_STATS,
            DOCUMENT_TREE,
            DOCUMENT_SCREENS,
            VALIDATE,
            GENERATE,
            EXPORT,
            DOCTOR,
            SCHEMA,
            DIFF,
            COMPLETION,
            KINDS_LIST,
            KINDS_SHOW,
            PROPS_LIST,
            DIAGNOSTICS_LIST,
            DIAGNOSTICS_SHOW,
        )

    /** Finds a command by its space joined name or alias, or null. */
    public fun find(name: String): CliCommandSpec? {
        val normalized = name.trim().lowercase()
        return all.firstOrNull { it.name == normalized || normalized in it.aliases }
    }

    /** JSON schema-like description of one command. */
    public fun commandSchema(spec: CliCommandSpec): CliJson =
        cliJsonObj(
            "command" to spec.name.toCliJson(),
            "summary" to spec.summary.toCliJson(),
            "description" to spec.description.toCliJson(),
            "aliases" to cliJsonStrings(spec.aliases),
            "options" to
                CliJson.Arr(
                    (spec.options + CliArgParser.globalOptions).map { option ->
                        cliJsonObj(
                            "name" to option.name.toCliJson(),
                            "short" to option.short?.toCliJson(),
                            "kind" to
                                option.kind.name
                                    .lowercase()
                                    .toCliJson(),
                            "valueName" to option.valueName.toCliJson(),
                            "description" to option.description.toCliJson(),
                            "choices" to cliJsonStrings(option.choices),
                            "default" to option.default?.toCliJson(),
                            "required" to option.required.toCliJson(),
                        )
                    },
                ),
            "positionals" to
                CliJson.Arr(
                    spec.positionals.map { positional ->
                        cliJsonObj(
                            "name" to positional.name.toCliJson(),
                            "description" to positional.description.toCliJson(),
                            "required" to positional.required.toCliJson(),
                            "variadic" to positional.variadic.toCliJson(),
                        )
                    },
                ),
            "examples" to cliJsonStrings(spec.examples),
        )
}
