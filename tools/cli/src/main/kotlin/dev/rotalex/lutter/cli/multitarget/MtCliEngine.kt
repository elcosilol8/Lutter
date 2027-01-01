package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Command dispatcher for the multi-target CLI.
 *
 * Backends are injected through [MtBackendRegistry]; the engine itself knows
 * no concrete code generator. All file access goes through [MtFileSystem]
 * and all environment reads through the injected [env] map, so tests run
 * fully in memory. [run] never throws for user errors: it returns a
 * [CliResult] carrying the exit code, human text and JSON payload.
 */
public class MtCliEngine(
    /** Registered generation backends. */
    public val backends: MtBackendRegistry = MtBackendRegistry(),
    /** File system used for documents, configuration and output. */
    public val fs: MtFileSystem = LocalMtFileSystem(),
    /** Environment variables consulted for option defaults. */
    public val env: Map<String, String> = emptyMap(),
    /** Working directory relative paths resolve against. */
    public val cwd: String = ".",
) {
    /** Runs one invocation given as raw argument tokens. */
    public fun run(args: List<String>): CliResult {
        val formatHint = detectFormat(args)
        return try {
            dispatch(args)
        } catch (error: CliUsageException) {
            CliResult(
                exitCode = CliExitCodes.USAGE,
                command = args.firstOrNull() ?: "",
                error = error.message,
                errorCode = "usage",
                hint = error.hint,
            )
        } catch (error: CliException) {
            CliResult(
                exitCode = error.exitCode,
                command = args.firstOrNull() ?: "",
                error = error.message,
                errorCode = error.code,
                hint = error.hint,
            )
        } catch (error: CliJsonException) {
            CliResult(
                exitCode = CliExitCodes.IO,
                command = args.firstOrNull() ?: "",
                error = "Invalid JSON: ${error.message}",
                errorCode = "invalid-json",
            )
        } catch (error: MtDocumentDecodeException) {
            CliResult(
                exitCode = CliExitCodes.IO,
                command = args.firstOrNull() ?: "",
                error = "Invalid document: ${error.message}",
                errorCode = "invalid-document",
            )
        } catch (error: Exception) {
            CliResult(
                exitCode = CliExitCodes.INTERNAL,
                command = args.firstOrNull() ?: "",
                error = "Internal error: ${error.message ?: error::class.simpleName}",
                errorCode = "internal",
            )
        }.also {
            if (formatHint == CliOutputFormat.JSON && it.data == cliJsonObj()) {
                return it
            }
        }
    }

    /** Runs and renders in the format selected by --format or the environment. */
    public fun runRendered(args: List<String>): Pair<Int, String> {
        val result = run(args)
        return result.exitCode to result.render(detectFormat(args))
    }

    private fun detectFormat(args: List<String>): CliOutputFormat {
        var format: String? = env["LUTTER_FORMAT"]
        var index = 0
        while (index < args.size) {
            val token = args[index]
            when {
                token.startsWith("--format=") -> format = token.substringAfter('=')
                token == "--format" -> format = args.getOrNull(index + 1)
            }
            index++
        }
        return CliOutputFormat.parse(format)
    }

    private fun dispatch(args: List<String>): CliResult {
        if (args.isEmpty() || args.first() in setOf("-h", "--help")) {
            return CliResult(
                exitCode = CliExitCodes.SUCCESS,
                command = "help",
                human =
                    CliHelp.renderIndex(
                        MtCliCommands.PROGRAM,
                        MtCliCommands.CLI_VERSION,
                        MtCliCommands.all,
                    ),
                data =
                    cliJsonObj(
                        "commands" to cliJsonStrings(MtCliCommands.all.map { it.name }),
                        "version" to MtCliCommands.CLI_VERSION.toCliJson(),
                    ),
            )
        }
        if (args.first() in setOf("--version", "-V")) {
            return versionResult()
        }
        val (spec, rest) = CliArgParser.resolveCommand(args, MtCliCommands.all)
        val parsed = CliArgParser.parse(spec, rest, env)
        if (parsed.flag("help") && spec != MtCliCommands.HELP) {
            return CliResult(
                exitCode = CliExitCodes.SUCCESS,
                command = spec.name,
                human = CliHelp.renderCommand(MtCliCommands.PROGRAM, spec),
                data = MtCliCommands.commandSchema(spec),
            )
        }
        return when (spec) {
            MtCliCommands.HELP -> helpCommand(parsed)
            MtCliCommands.VERSION -> versionResult()
            MtCliCommands.TARGETS_LIST -> targetsList(parsed)
            MtCliCommands.TARGETS_SHOW -> targetsShow(parsed)
            MtCliCommands.PROJECT_INIT -> projectInit(parsed)
            MtCliCommands.PROJECT_INFO -> projectInfo(parsed)
            MtCliCommands.CONFIG_SHOW -> configShow(parsed)
            MtCliCommands.CONFIG_GET -> configGet(parsed)
            MtCliCommands.CONFIG_SET -> configSet(parsed)
            MtCliCommands.CONFIG_VALIDATE -> configValidate(parsed)
            MtCliCommands.DOCUMENT_LIST -> documentList(parsed)
            MtCliCommands.DOCUMENT_SHOW -> documentShow(parsed)
            MtCliCommands.DOCUMENT_STATS -> documentStats(parsed)
            MtCliCommands.DOCUMENT_TREE -> documentTree(parsed)
            MtCliCommands.DOCUMENT_SCREENS -> documentScreens(parsed)
            MtCliCommands.VALIDATE -> validateCommand(parsed)
            MtCliCommands.GENERATE -> generateCommand(parsed)
            MtCliCommands.EXPORT -> exportCommand(parsed)
            MtCliCommands.DOCTOR -> doctorCommand(parsed)
            MtCliCommands.SCHEMA -> schemaCommand(parsed)
            MtCliCommands.DIFF -> diffCommand(parsed)
            MtCliCommands.COMPLETION -> completionCommand(parsed)
            MtCliCommands.KINDS_LIST -> kindsList(parsed)
            MtCliCommands.KINDS_SHOW -> kindsShow(parsed)
            MtCliCommands.PROPS_LIST -> propsList(parsed)
            MtCliCommands.DIAGNOSTICS_LIST -> diagnosticsList(parsed)
            MtCliCommands.DIAGNOSTICS_SHOW -> diagnosticsShow(parsed)
            else -> throw CliUsageException("Command '${spec.name}' is not implemented")
        }
    }

    private fun helpCommand(parsed: CliParsedArgs): CliResult {
        if (parsed.positionals.isEmpty()) {
            return CliResult(
                exitCode = CliExitCodes.SUCCESS,
                command = "help",
                human =
                    CliHelp.renderIndex(
                        MtCliCommands.PROGRAM,
                        MtCliCommands.CLI_VERSION,
                        MtCliCommands.all,
                    ),
                data =
                    cliJsonObj(
                        "commands" to cliJsonStrings(MtCliCommands.all.map { it.name }),
                    ),
            )
        }
        val name = parsed.positionals.joinToString(" ")
        val spec =
            MtCliCommands.find(name) ?: throw CliUsageException(
                "Unknown command '$name'",
                CliArgParser
                    .closest(name, MtCliCommands.all.map { it.name })
                    ?.let { "Did you mean '$it'?" },
            )
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "help",
            human = CliHelp.renderCommand(MtCliCommands.PROGRAM, spec),
            data = MtCliCommands.commandSchema(spec),
        )
    }

    private fun versionResult(): CliResult =
        CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "version",
            human = "${MtCliCommands.PROGRAM} ${MtCliCommands.CLI_VERSION}",
            data =
                cliJsonObj(
                    "program" to MtCliCommands.PROGRAM.toCliJson(),
                    "version" to MtCliCommands.CLI_VERSION.toCliJson(),
                    "registeredTargets" to
                        cliJsonStrings(
                            backends.registered().map { MtTargets.idOf(it) },
                        ),
                ),
        )

    private fun targetsList(parsed: CliParsedArgs): CliResult {
        val onlyRegistered = parsed.flag("registered")
        val infos =
            MtTargets.all.filter {
                !onlyRegistered || backends.backendOrNull(it.target) != null
            }
        val rows =
            infos.map { info ->
                listOf(
                    info.id,
                    info.displayName,
                    info.language,
                    if (backends.backendOrNull(info.target) != null) "yes" else "no",
                    info.extensions.joinToString(","),
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "targets list",
            human =
                CliTable.render(
                    listOf("ID", "NAME", "LANGUAGE", "BACKEND", "EXTENSIONS"),
                    rows,
                ),
            data =
                cliJsonObj(
                    "targets" to
                        CliJson.Arr(
                            infos.map { it.toJson(backends.backendOrNull(it.target) != null) },
                        ),
                ),
        )
    }

    private fun targetsShow(parsed: CliParsedArgs): CliResult {
        val target = MtTargets.parse(parsed.requiredPositional(0, "target"))
        val info = MtTargets.infoOf(target)
        val registered = backends.backendOrNull(target) != null
        val human =
            buildString {
                appendLine("${info.displayName} (${info.id})")
                appendLine(CliHelp.wrap(info.description, 78))
                appendLine()
                append(
                    CliTable.keyValues(
                        listOf(
                            "language" to info.language,
                            "extensions" to info.extensions.joinToString(", "),
                            "aliases" to info.aliases.joinToString(", ").ifEmpty { "-" },
                            "backend" to if (registered) "registered" else "not registered",
                            "capabilities" to info.capabilities.joinToString(", "),
                            "limitations" to info.limitations.joinToString(", ").ifEmpty { "-" },
                        ),
                    ),
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "targets show",
            human = human,
            data = info.toJson(registered),
        )
    }

    /** Loads configuration: explicit --config, else discovery upward from cwd. */
    public fun loadConfig(parsed: CliParsedArgs): MtProjectConfig {
        val explicit = parsed.value("config")
        if (explicit != null) {
            val path = MtPaths.resolve(cwd, explicit)
            if (!fs.exists(path)) {
                throw CliException(
                    CliExitCodes.IO,
                    "config-not-found",
                    "Configuration file not found: $explicit",
                    "Run 'project init' to create one",
                )
            }
            return MtProjectConfig.decodeText(
                fs.readText(path),
                root = MtPaths.parent(path) ?: cwd,
            )
        }
        var directory = MtPaths.normalize(cwd)
        repeat(32) {
            val candidate = MtPaths.join(directory, MtProjectConfig.FILE_NAME)
            if (fs.exists(candidate)) {
                return MtProjectConfig.decodeText(fs.readText(candidate), root = directory)
            }
            val parent = MtPaths.parent(directory)
            if (parent == null || parent == directory) return MtProjectConfig(root = cwd)
            directory = parent
        }
        return MtProjectConfig(root = cwd)
    }

    private fun configPath(
        parsed: CliParsedArgs,
        config: MtProjectConfig,
    ): String {
        val explicit = parsed.value("config")
        return if (explicit != null) {
            MtPaths.resolve(cwd, explicit)
        } else {
            MtPaths.join(config.root.ifEmpty { cwd }, MtProjectConfig.FILE_NAME)
        }
    }

    private fun projectInit(parsed: CliParsedArgs): CliResult {
        val dir = MtPaths.resolve(cwd, parsed.value("dir") ?: ".")
        val name = parsed.value("name") ?: MtPaths.name(dir).ifBlank { "lutter-project" }
        val documentPath = parsed.value("document") ?: "document.json"
        val targets =
            parsed
                .values("target")
                .flatMap { MtTargets.parseList(it) }
                .distinct()
                .ifEmpty { listOf(MtTarget.COMPOSE_MP) }
        val config =
            MtProjectConfig(
                name = name,
                document = documentPath,
                targets = targets,
                root = dir,
            )
        val problems = config.problems()
        if (problems.isNotEmpty()) {
            throw CliException(
                CliExitCodes.IO,
                "config-invalid",
                "Invalid project settings: ${problems.joinToString("; ")}",
            )
        }
        val configFile = MtPaths.join(dir, MtProjectConfig.FILE_NAME)
        val documentFile = MtPaths.join(dir, documentPath)
        val force = parsed.flag("force")
        for (path in listOf(configFile, documentFile)) {
            if (fs.exists(path) && !force) {
                throw CliException(
                    CliExitCodes.IO,
                    "file-exists",
                    "Refusing to overwrite existing file: $path",
                    "Pass --force to overwrite",
                )
            }
        }
        fs.mkdirs(dir)
        fs.writeText(configFile, config.toText())
        fs.writeText(documentFile, MtDocumentCodec.encodeText(MtSampleDocument.create(name)))
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "project init",
            human =
                buildString {
                    appendLine("Created project '$name' in $dir")
                    appendLine("  ${MtProjectConfig.FILE_NAME}")
                    appendLine("  $documentPath")
                    append("Targets: ${targets.joinToString(", ") { MtTargets.idOf(it) }}")
                },
            data =
                cliJsonObj(
                    "name" to name.toCliJson(),
                    "directory" to dir.toCliJson(),
                    "config" to configFile.toCliJson(),
                    "document" to documentFile.toCliJson(),
                    "targets" to cliJsonStrings(targets.map { MtTargets.idOf(it) }),
                ),
        )
    }

    private fun projectInfo(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = configPath(parsed, config)
        val exists = fs.exists(path)
        val human =
            buildString {
                appendLine("Project ${config.name}")
                append(
                    CliTable.keyValues(
                        listOf(
                            "config" to if (exists) path else "$path (defaults, file missing)",
                            "root" to config.root.ifEmpty { cwd },
                            "document" to config.document,
                            "outputDir" to config.outputDir,
                            "targets" to config.targets.joinToString(", ") { MtTargets.idOf(it) },
                            "strict" to config.strict.toString(),
                            "format" to config.format,
                            "documents" to config.documents.joinToString(", ").ifEmpty { "-" },
                        ),
                    ),
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "project info",
            human = human,
            data =
                cliJsonObj(
                    "configPath" to path.toCliJson(),
                    "configExists" to exists.toCliJson(),
                    "config" to config.toJson(),
                ),
        )
    }

    private fun configShow(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "config show",
            human = config.toText().trimEnd(),
            data = config.toJson(),
        )
    }

    private fun configGet(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val key = parsed.requiredPositional(0, "key")
        val value = configValue(config, key)
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "config get",
            human = value,
            data =
                cliJsonObj(
                    "key" to key.toCliJson(),
                    "value" to value.toCliJson(),
                ),
        )
    }

    private fun configValue(
        config: MtProjectConfig,
        key: String,
    ): String =
        when (key) {
            "name" -> config.name

            "document" -> config.document

            "outputDir" -> config.outputDir

            "strict" -> config.strict.toString()

            "format" -> config.format

            "targets" -> config.targets.joinToString(",") { MtTargets.idOf(it) }

            "documents" -> config.documents.joinToString(",")

            else -> throw CliUsageException(
                "Unknown configuration key '$key'",
                "Known keys: name, document, outputDir, strict, format, targets, documents",
            )
        }

    private fun configSet(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val key = parsed.requiredPositional(0, "key")
        val value = parsed.requiredPositional(1, "value")
        val updated =
            when (key) {
                "name" -> {
                    config.copy(name = value)
                }

                "document" -> {
                    config.copy(document = value)
                }

                "outputDir" -> {
                    config.copy(outputDir = value)
                }

                "strict" -> {
                    config.copy(
                        strict =
                            when (value.lowercase()) {
                                "true", "1", "yes" -> true
                                "false", "0", "no" -> false
                                else -> throw CliUsageException("strict must be true or false, got '$value'")
                            },
                    )
                }

                "format" -> {
                    if (value !in setOf("human", "json")) {
                        throw CliUsageException("format must be human or json, got '$value'")
                    }
                    config.copy(format = value)
                }

                "targets" -> {
                    config.copy(targets = MtTargets.parseList(value))
                }

                "documents" -> {
                    config.copy(
                        documents = value.split(',').map { it.trim() }.filter { it.isNotEmpty() },
                    )
                }

                else -> {
                    throw CliUsageException(
                        "Unknown configuration key '$key'",
                        "Known keys: name, document, outputDir, strict, format, targets, documents",
                    )
                }
            }
        val problems = updated.problems()
        if (problems.isNotEmpty()) {
            throw CliException(
                CliExitCodes.IO,
                "config-invalid",
                "Invalid configuration: ${problems.joinToString("; ")}",
            )
        }
        val path = configPath(parsed, config)
        fs.writeText(path, updated.toText())
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "config set",
            human = "$key = ${configValue(updated, key)}",
            data =
                cliJsonObj(
                    "key" to key.toCliJson(),
                    "value" to configValue(updated, key).toCliJson(),
                    "configPath" to path.toCliJson(),
                ),
        )
    }

    private fun configValidate(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = configPath(parsed, config)
        val problems = config.problems().toMutableList()
        if (!fs.exists(path)) {
            problems += "configuration file does not exist: $path"
        }
        val ok = problems.isEmpty()
        return CliResult(
            exitCode = if (ok) CliExitCodes.SUCCESS else CliExitCodes.IO,
            command = "config validate",
            human =
                if (ok) {
                    "Configuration is valid: $path"
                } else {
                    problems.joinToString("\n") { "problem: $it" }
                },
            data =
                cliJsonObj(
                    "configPath" to path.toCliJson(),
                    "valid" to ok.toCliJson(),
                    "problems" to cliJsonStrings(problems),
                ),
            error = if (ok) null else "Configuration is invalid",
            errorCode = if (ok) null else "config-invalid",
        )
    }

    /** Resolves the document path for a command: positional, else config. */
    public fun resolveDocumentPath(
        parsed: CliParsedArgs,
        config: MtProjectConfig,
    ): String {
        val given = parsed.positional(0)
        return if (given != null) {
            MtPaths.resolve(cwd, given)
        } else {
            MtPaths.resolve(config.root.ifEmpty { cwd }, config.document)
        }
    }

    /** Loads and decodes a document file with typed errors. */
    public fun loadDocument(path: String): MtDocument {
        if (!fs.exists(path)) {
            throw CliException(
                CliExitCodes.IO,
                "document-not-found",
                "Document not found: $path",
                "Pass a document path or run 'project init'",
            )
        }
        val text = fs.readText(path)
        return try {
            MtDocumentCodec.decodeText(text)
        } catch (error: CliJsonException) {
            throw CliException(
                CliExitCodes.IO,
                "document-invalid-json",
                "Invalid JSON in $path: ${error.message}",
            )
        } catch (error: MtDocumentDecodeException) {
            throw CliException(
                CliExitCodes.IO,
                "document-invalid",
                "Invalid document $path: ${error.message}",
            )
        }
    }

    private fun documentList(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val dir = MtPaths.resolve(cwd, parsed.value("dir") ?: config.root.ifEmpty { "." })
        val candidates = linkedSetOf<String>()
        candidates += MtPaths.resolve(config.root.ifEmpty { cwd }, config.document)
        config.documents.forEach {
            candidates += MtPaths.resolve(config.root.ifEmpty { cwd }, it)
        }
        if (fs.isDirectory(dir)) {
            for (entry in fs.list(dir)) {
                if (MtPaths.extension(entry) == "json" && entry != MtProjectConfig.FILE_NAME) {
                    candidates += MtPaths.join(dir, entry)
                }
            }
        }
        val rows = mutableListOf<List<String>>()
        val entries = mutableListOf<CliJson>()
        for (path in candidates.sorted()) {
            if (!fs.exists(path)) {
                rows += listOf(path, "-", "-", "missing")
                entries +=
                    cliJsonObj(
                        "path" to path.toCliJson(),
                        "exists" to false.toCliJson(),
                    )
                continue
            }
            try {
                val document = loadDocument(path)
                val stats = MtDocumentStats.of(document)
                rows += listOf(path, document.name, stats.screens.toString(), stats.nodes.toString())
                entries +=
                    cliJsonObj(
                        "path" to path.toCliJson(),
                        "exists" to true.toCliJson(),
                        "id" to document.id.value.toCliJson(),
                        "name" to document.name.toCliJson(),
                        "screens" to stats.screens.toCliJson(),
                        "nodes" to stats.nodes.toCliJson(),
                    )
            } catch (error: CliException) {
                rows += listOf(path, "-", "-", "invalid")
                entries +=
                    cliJsonObj(
                        "path" to path.toCliJson(),
                        "exists" to true.toCliJson(),
                        "error" to (error.message ?: "invalid").toCliJson(),
                    )
            }
        }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "document list",
            human =
                if (rows.isEmpty()) {
                    "No documents found in $dir"
                } else {
                    CliTable.render(listOf("PATH", "NAME", "SCREENS", "NODES"), rows)
                },
            data = cliJsonObj("documents" to CliJson.Arr(entries)),
        )
    }

    private fun documentShow(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val stats = MtDocumentStats.of(document)
        val human =
            buildString {
                appendLine("${document.name} (${document.id.value})")
                appendLine(
                    CliTable.keyValues(
                        listOf(
                            "path" to path,
                            "schemaVersion" to document.schemaVersion.toString(),
                            "theme" to "${document.theme.name}${if (document.theme.dark) " (dark)" else ""}",
                        ),
                    ),
                )
                appendLine()
                append(stats.renderHuman())
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "document show",
            human = human,
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "id" to document.id.value.toCliJson(),
                    "name" to document.name.toCliJson(),
                    "schemaVersion" to document.schemaVersion.toCliJson(),
                    "theme" to document.theme.name.toCliJson(),
                    "stats" to stats.toJson(),
                ),
        )
    }

    private fun documentStats(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val stats = MtDocumentStats.of(document)
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "document stats",
            human = stats.renderHuman(),
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "stats" to stats.toJson(),
                ),
        )
    }

    private fun documentScreens(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val rows =
            document.screens.map { screen ->
                listOf(
                    screen.id.value,
                    screen.name,
                    screen.route.ifEmpty { "-" },
                    screen.root.countNodes().toString(),
                    screen.root.kind,
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "document screens",
            human =
                if (rows.isEmpty()) {
                    "Document has no screens"
                } else {
                    CliTable.render(listOf("ID", "NAME", "ROUTE", "NODES", "ROOT"), rows)
                },
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "screens" to
                        CliJson.Arr(
                            document.screens.map { screen ->
                                cliJsonObj(
                                    "id" to screen.id.value.toCliJson(),
                                    "name" to screen.name.toCliJson(),
                                    "route" to screen.route.toCliJson(),
                                    "nodes" to screen.root.countNodes().toCliJson(),
                                    "rootKind" to screen.root.kind.toCliJson(),
                                )
                            },
                        ),
                ),
        )
    }

    private fun documentTree(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val screenName = parsed.value("screen")
        val maxDepth =
            parsed.value("depth")?.let {
                it.toIntOrNull()?.takeIf { depth -> depth > 0 }
                    ?: throw CliUsageException("--depth must be a positive integer, got '$it'")
            } ?: Int.MAX_VALUE
        val screens =
            if (screenName == null) {
                document.screens
            } else {
                document.screens
                    .filter { it.name == screenName || it.id.value == screenName }
                    .ifEmpty {
                        throw CliException(
                            CliExitCodes.IO,
                            "screen-not-found",
                            "No screen named '$screenName' in $path",
                            "Screens: ${document.screens.joinToString(", ") { it.name }}",
                        )
                    }
            }
        val human =
            screens.joinToString("\n\n") { screen ->
                buildString {
                    appendLine("${screen.name} ${screen.route}")
                    append(MtTreePrinter.render(screen.root, maxDepth))
                }.trimEnd()
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "document tree",
            human = human,
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "screens" to
                        CliJson.Arr(
                            screens.map { screen ->
                                cliJsonObj(
                                    "name" to screen.name.toCliJson(),
                                    "tree" to MtTreePrinter.toJson(screen.root, maxDepth),
                                )
                            },
                        ),
                ),
        )
    }

    private fun validateCommand(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val strict = parsed.flag("strict") || config.strict
        val targets = parsed.values("target").flatMap { MtTargets.parseList(it) }.distinct()
        val maxNodes =
            parsed.value("max-nodes")?.let {
                it.toIntOrNull()?.takeIf { count -> count > 0 }
                    ?: throw CliUsageException("--max-nodes must be a positive integer, got '$it'")
            } ?: 10000
        val reports =
            if (targets.isEmpty()) {
                listOf(
                    null to
                        MtValidator.validate(
                            document,
                            MtValidationOptions(strict = strict, maxNodes = maxNodes),
                        ),
                )
            } else {
                targets.map { target ->
                    target to
                        MtValidator.validate(
                            document,
                            MtValidationOptions(strict = strict, target = target, maxNodes = maxNodes),
                        )
                }
            }
        val diagnostics = reports.flatMap { it.second.diagnostics }
        val passes = reports.all { it.second.passes(strict) }
        val summary =
            reports.joinToString("\n") { (target, report) ->
                val label = target?.let { MtTargets.idOf(it) } ?: "document"
                "$label: ${report.errors} error(s), ${report.warnings} warning(s), " +
                    "${report.infos} info, ${report.nodeCount} node(s), ${report.screenCount} screen(s)"
            }
        return CliResult(
            exitCode = if (passes) CliExitCodes.SUCCESS else CliExitCodes.VALIDATION,
            command = "validate",
            human = summary,
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "strict" to strict.toCliJson(),
                    "valid" to passes.toCliJson(),
                    "reports" to
                        CliJson.Arr(
                            reports.map { (target, report) ->
                                cliJsonObj(
                                    "target" to target?.let { MtTargets.idOf(it).toCliJson() },
                                    "summary" to report.summaryJson(),
                                )
                            },
                        ),
                ),
            diagnostics = diagnostics,
            error = if (passes) null else "Validation failed for $path",
            errorCode = if (passes) null else "validation-failed",
        )
    }

    /** Targets selected by --target/--all, else the project configuration. */
    public fun selectTargets(
        parsed: CliParsedArgs,
        config: MtProjectConfig,
    ): List<MtTarget> {
        if (parsed.flag("all")) {
            val registered = backends.registered()
            if (registered.isEmpty()) {
                throw CliException(
                    CliExitCodes.BACKEND,
                    "backend-unavailable",
                    "No backends are registered in this build",
                )
            }
            return registered
        }
        val given = parsed.values("target").flatMap { MtTargets.parseList(it) }.distinct()
        return given.ifEmpty { config.targets }
    }

    private fun generateCommand(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val strict = parsed.flag("strict") || config.strict
        val report =
            MtValidator.validate(
                document,
                MtValidationOptions(strict = strict),
            )
        if (!report.passes(strict)) {
            return CliResult(
                exitCode = CliExitCodes.VALIDATION,
                command = "generate",
                human = "Validation failed; generation aborted",
                data =
                    cliJsonObj(
                        "path" to path.toCliJson(),
                        "summary" to report.summaryJson(),
                    ),
                diagnostics = report.diagnostics,
                error = "Validation failed for $path",
                errorCode = "validation-failed",
                hint = "Run 'validate $path' for details",
            )
        }
        val targets = selectTargets(parsed, config)
        val outDir =
            MtPaths.resolve(
                cwd,
                parsed.value("out") ?: MtPaths.join(config.root.ifEmpty { "." }, config.outputDir),
            )
        val dryRun = parsed.flag("dry-run")
        val check = parsed.flag("check")
        val results = mutableListOf<MtGenerationResult>()
        for (target in targets) {
            results += backends.require(target).generate(document)
        }
        val plan = MtGenerationPlan.build(results, outDir)
        val generationDiagnostics =
            results.flatMap { result ->
                result.diagnostics.map { diagnostic ->
                    CliDiagnostic(
                        code = diagnostic.code,
                        severity = CliSeverity.parse(diagnostic.severity),
                        message = "${MtTargets.idOf(result.target)}: ${diagnostic.message}",
                        nodeId = diagnostic.nodeId?.value,
                    )
                }
            }
        val hasErrors = generationDiagnostics.any { it.severity == CliSeverity.ERROR }
        if (check) {
            val stale = plan.staleFiles(fs)
            val ok = stale.isEmpty() && !hasErrors
            return CliResult(
                exitCode = if (ok) CliExitCodes.SUCCESS else CliExitCodes.VALIDATION,
                command = "generate",
                human =
                    if (stale.isEmpty()) {
                        "Generated output is current in $outDir"
                    } else {
                        stale.joinToString("\n") { "stale: $it" }
                    },
                data =
                    cliJsonObj(
                        "path" to path.toCliJson(),
                        "outDir" to outDir.toCliJson(),
                        "check" to true.toCliJson(),
                        "stale" to cliJsonStrings(stale),
                        "files" to plan.toJson(),
                    ),
                diagnostics = generationDiagnostics,
                error = if (ok) null else "Generated output is stale",
                errorCode = if (ok) null else "output-stale",
                hint = if (ok) null else "Run generate without --check to refresh",
            )
        }
        if (!dryRun) {
            plan.writeTo(fs)
            val manifest = MtManifest.build(document, path, results, plan)
            fs.writeText(MtPaths.join(outDir, MtManifest.FILE_NAME), manifest)
        }
        val human =
            buildString {
                appendLine(
                    if (dryRun) {
                        "Dry run: ${plan.files.size} file(s) would be written to $outDir"
                    } else {
                        "Wrote ${plan.files.size} file(s) to $outDir"
                    },
                )
                for (file in plan.files) {
                    appendLine("  ${file.path} (${file.bytes} bytes, ${file.checksum})")
                }
                val losses =
                    results.flatMap { result ->
                        result.losses.map { "${MtTargets.idOf(result.target)}: $it" }
                    }
                for (loss in losses) appendLine("loss: $loss")
            }.trimEnd()
        return CliResult(
            exitCode = if (hasErrors) CliExitCodes.VALIDATION else CliExitCodes.SUCCESS,
            command = "generate",
            human = human,
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "outDir" to outDir.toCliJson(),
                    "dryRun" to dryRun.toCliJson(),
                    "targets" to cliJsonStrings(targets.map { MtTargets.idOf(it) }),
                    "files" to plan.toJson(),
                    "losses" to
                        cliJsonStrings(
                            results.flatMap { result ->
                                result.losses.map { "${MtTargets.idOf(result.target)}: $it" }
                            },
                        ),
                ),
            diagnostics = generationDiagnostics,
            error = if (hasErrors) "Generation reported errors" else null,
            errorCode = if (hasErrors) "generation-failed" else null,
        )
    }

    private fun exportCommand(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val path = resolveDocumentPath(parsed, config)
        val document = loadDocument(path)
        val targets = selectTargets(parsed, config)
        val out =
            MtPaths.resolve(
                cwd,
                parsed.value("out") ?: "${MtPaths.stem(path)}-bundle.zip",
            )
        val results = targets.map { target -> backends.require(target).generate(document) }
        val bundle = MtExportBundle.build(document, path, results)
        if (MtPaths.extension(out) == "zip") {
            fs.writeBytes(out, MtZipWriter.write(bundle.files.map { it.path to it.content }))
        } else {
            for (file in bundle.files) {
                fs.writeText(MtPaths.join(out, file.path), file.content)
            }
        }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "export",
            human =
                buildString {
                    appendLine("Exported ${bundle.files.size} file(s) to $out")
                    for (file in bundle.files) {
                        appendLine("  ${file.path} (${file.content.length} chars)")
                    }
                }.trimEnd(),
            data =
                cliJsonObj(
                    "path" to path.toCliJson(),
                    "out" to out.toCliJson(),
                    "targets" to cliJsonStrings(targets.map { MtTargets.idOf(it) }),
                    "files" to
                        CliJson.Arr(
                            bundle.files.map { file ->
                                cliJsonObj(
                                    "path" to file.path.toCliJson(),
                                    "checksum" to MtChecksum.ofText(file.content).toCliJson(),
                                )
                            },
                        ),
                ),
        )
    }

    private fun doctorCommand(parsed: CliParsedArgs): CliResult {
        val config = loadConfig(parsed)
        val targets =
            parsed
                .values("target")
                .flatMap { MtTargets.parseList(it) }
                .distinct()
                .ifEmpty { config.targets }
        val documentPath =
            parsed.value("document")?.let { MtPaths.resolve(cwd, it) }
                ?: MtPaths.resolve(config.root.ifEmpty { cwd }, config.document)
        val report =
            MtDoctor.run(
                fs = fs,
                config = config,
                configPath = configPath(parsed, config),
                documentPath = documentPath,
                targets = targets,
                backends = backends,
                cwd = cwd,
            )
        return CliResult(
            exitCode =
                if (report.failures == 0) {
                    CliExitCodes.SUCCESS
                } else {
                    CliExitCodes.VALIDATION
                },
            command = "doctor",
            human = report.renderHuman(),
            data = report.toJson(),
            error = if (report.failures == 0) null else "Doctor found ${report.failures} failing check(s)",
            errorCode = if (report.failures == 0) null else "doctor-failed",
        )
    }

    private fun schemaCommand(parsed: CliParsedArgs): CliResult {
        val name = parsed.positional(0) ?: "document"
        val schema =
            when (name.lowercase()) {
                "document" -> {
                    MtSchemas.documentSchema()
                }

                "config" -> {
                    MtSchemas.configSchema()
                }

                else -> {
                    val spec =
                        MtCliCommands.find(name) ?: throw CliUsageException(
                            "Unknown schema '$name'",
                            "Use document, config or a command name",
                        )
                    MtCliCommands.commandSchema(spec)
                }
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "schema",
            human = CliJsonWriter.write(schema, pretty = true),
            data = schema,
        )
    }

    private fun diffCommand(parsed: CliParsedArgs): CliResult {
        val leftPath = MtPaths.resolve(cwd, parsed.requiredPositional(0, "left"))
        val rightPath = MtPaths.resolve(cwd, parsed.requiredPositional(1, "right"))
        val left = loadDocument(leftPath)
        val right = loadDocument(rightPath)
        val diff = MtDocumentDiff.diff(left, right)
        return CliResult(
            exitCode = if (diff.isEmpty()) CliExitCodes.SUCCESS else CliExitCodes.VALIDATION,
            command = "diff",
            human =
                if (diff.isEmpty()) {
                    "Documents are structurally identical"
                } else {
                    diff.joinToString("\n") { it.renderHuman() }
                },
            data =
                cliJsonObj(
                    "left" to leftPath.toCliJson(),
                    "right" to rightPath.toCliJson(),
                    "identical" to diff.isEmpty().toCliJson(),
                    "changes" to CliJson.Arr(diff.map { it.toJson() }),
                ),
            error = if (diff.isEmpty()) null else "Documents differ in ${diff.size} place(s)",
            errorCode = if (diff.isEmpty()) null else "documents-differ",
        )
    }

    private fun completionCommand(parsed: CliParsedArgs): CliResult {
        val shell = parsed.requiredPositional(0, "shell").lowercase()
        val script =
            MtCompletion.script(shell, MtCliCommands.all)
                ?: throw CliUsageException(
                    "Unknown shell '$shell'",
                    "Supported shells: bash, zsh, fish",
                )
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "completion",
            human = script,
            data =
                cliJsonObj(
                    "shell" to shell.toCliJson(),
                    "script" to script.toCliJson(),
                ),
        )
    }

    private fun kindsList(parsed: CliParsedArgs): CliResult {
        val category = parsed.value("category")
        val kinds =
            if (category == null) {
                MtKindRules.all
            } else {
                MtKindRules.kindsInCategory(category).ifEmpty {
                    throw CliUsageException(
                        "Unknown category '$category'",
                        "Categories: ${MtKindRules.all.map { it.category }.distinct().sorted().joinToString(", ")}",
                    )
                }
            }
        val rows =
            kinds.map { info ->
                listOf(
                    info.kind,
                    info.category,
                    if (info.container) "yes" else "no",
                    info.requiredProps.joinToString(",").ifEmpty { "-" },
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "kinds list",
            human = CliTable.render(listOf("KIND", "CATEGORY", "CONTAINER", "REQUIRED"), rows),
            data = cliJsonObj("kinds" to CliJson.Arr(kinds.map { it.toJson() })),
        )
    }

    private fun kindsShow(parsed: CliParsedArgs): CliResult {
        val name = parsed.requiredPositional(0, "kind")
        val info =
            MtKindRules.infoOf(name)
                ?: MtKindRules.all.firstOrNull { it.kind.equals(name, ignoreCase = true) }
                ?: throw CliUsageException(
                    "Unknown kind '$name'",
                    CliArgParser
                        .closest(name, MtKindRules.knownKinds())
                        ?.let { "Did you mean '$it'?" },
                )
        val human =
            buildString {
                appendLine("${info.kind} (${info.category})")
                appendLine(CliHelp.wrap(info.description, 78))
                appendLine()
                append(
                    CliTable.keyValues(
                        listOf(
                            "container" to info.container.toString(),
                            "children" to
                                "${info.minChildren}..${if (info.maxChildren < 0) "many" else info.maxChildren}",
                            "requiredProps" to info.requiredProps.joinToString(", ").ifEmpty { "-" },
                            "extraProps" to info.extraProps.joinToString(", ").ifEmpty { "-" },
                            "commonProps" to MtKindRules.commonProps.sorted().joinToString(", "),
                            "textProp" to info.textProp.ifEmpty { "-" },
                        ),
                    ),
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "kinds show",
            human = human,
            data = info.toJson(),
        )
    }

    private fun propsList(parsed: CliParsedArgs): CliResult {
        val rows =
            MtPropRules.all.map { info ->
                listOf(
                    info.name,
                    info.type,
                    info.min?.toString() ?: "-",
                    info.max?.toString() ?: "-",
                    info.choices.joinToString(",").ifEmpty { "-" },
                )
            }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "props list",
            human = CliTable.render(listOf("PROP", "TYPE", "MIN", "MAX", "CHOICES"), rows),
            data = cliJsonObj("props" to CliJson.Arr(MtPropRules.all.map { it.toJson() })),
        )
    }

    private fun diagnosticsList(parsed: CliParsedArgs): CliResult {
        val severity = parsed.value("severity")
        val infos =
            if (severity == null) {
                MtDiagnosticCatalog.all
            } else {
                MtDiagnosticCatalog.bySeverity(severity)
            }
        val rows = infos.map { listOf(it.code, it.severity, it.title) }
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "diagnostics list",
            human = CliTable.render(listOf("CODE", "SEVERITY", "TITLE"), rows),
            data =
                cliJsonObj(
                    "diagnostics" to CliJson.Arr(infos.map { it.toJson() }),
                ),
        )
    }

    private fun diagnosticsShow(parsed: CliParsedArgs): CliResult {
        val code = parsed.requiredPositional(0, "code")
        val info =
            MtDiagnosticCatalog.infoOf(code) ?: throw CliUsageException(
                "Unknown diagnostic code '$code'",
                CliArgParser
                    .closest(code.uppercase(), MtDiagnosticCatalog.codes())
                    ?.let { "Did you mean '$it'?" },
            )
        return CliResult(
            exitCode = CliExitCodes.SUCCESS,
            command = "diagnostics show",
            human = info.renderHuman(),
            data = info.toJson(),
        )
    }
}
