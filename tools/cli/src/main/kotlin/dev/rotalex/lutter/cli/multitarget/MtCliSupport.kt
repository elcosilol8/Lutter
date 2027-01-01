package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/** Starter document written by project init; valid on every target. */
public object MtSampleDocument {
    /** Creates a two-screen sample document for a project named [name]. */
    public fun create(name: String): MtDocument {
        val home =
            MtScreen(
                id = MtId("home"),
                name = "Home",
                route = "/home",
                root =
                    MtNode(
                        id = MtId("home-root"),
                        kind = "Scaffold",
                        children =
                            listOf(
                                MtNode(
                                    id = MtId("home-bar"),
                                    kind = "TopBar",
                                    slot = "topBar",
                                    props = listOf(MtProp("label", MtValue.Text(name))),
                                ),
                                MtNode(
                                    id = MtId("home-body"),
                                    kind = "Column",
                                    slot = "content",
                                    props =
                                        listOf(
                                            MtProp("padding", MtValue.Number(16.0)),
                                            MtProp("gap", MtValue.Number(12.0)),
                                        ),
                                    children =
                                        listOf(
                                            MtNode(
                                                id = MtId("home-title"),
                                                kind = "Text",
                                                props =
                                                    listOf(
                                                        MtProp("text", MtValue.Text("Welcome")),
                                                        MtProp("fontSize", MtValue.Number(24.0)),
                                                        MtProp("fontWeight", MtValue.Text("bold")),
                                                        MtProp("color", MtValue.TokenRef("color.onSurface")),
                                                    ),
                                            ),
                                            MtNode(
                                                id = MtId("home-subtitle"),
                                                kind = "Text",
                                                props =
                                                    listOf(
                                                        MtProp(
                                                            "text",
                                                            MtValue.Text("Edit document.json, then run generate."),
                                                        ),
                                                    ),
                                            ),
                                            MtNode(
                                                id = MtId("home-card"),
                                                kind = "Card",
                                                props =
                                                    listOf(
                                                        MtProp("padding", MtValue.Number(12.0)),
                                                        MtProp("cornerRadius", MtValue.Number(12.0)),
                                                    ),
                                                children =
                                                    listOf(
                                                        MtNode(
                                                            id = MtId("home-card-text"),
                                                            kind = "Text",
                                                            props =
                                                                listOf(
                                                                    MtProp("text", MtValue.Binding("user.greeting")),
                                                                ),
                                                        ),
                                                    ),
                                            ),
                                            MtNode(
                                                id = MtId("home-button"),
                                                kind = "Button",
                                                props =
                                                    listOf(
                                                        MtProp("label", MtValue.Text("Open settings")),
                                                        MtProp("route", MtValue.Text("/settings")),
                                                        MtProp("onClick", MtValue.Text("onOpenSettings")),
                                                        MtProp("fillMaxWidth", MtValue.Bool(true)),
                                                    ),
                                            ),
                                        ),
                                ),
                            ),
                    ),
            )
        val settings =
            MtScreen(
                id = MtId("settings"),
                name = "Settings",
                route = "/settings",
                root =
                    MtNode(
                        id = MtId("settings-root"),
                        kind = "Column",
                        props =
                            listOf(
                                MtProp("padding", MtValue.Number(16.0)),
                                MtProp("gap", MtValue.Number(12.0)),
                            ),
                        children =
                            listOf(
                                MtNode(
                                    id = MtId("settings-title"),
                                    kind = "Text",
                                    props =
                                        listOf(
                                            MtProp("text", MtValue.Text("Settings")),
                                            MtProp("fontSize", MtValue.Number(24.0)),
                                            MtProp("fontWeight", MtValue.Text("bold")),
                                        ),
                                ),
                                MtNode(
                                    id = MtId("settings-notifications"),
                                    kind = "Switch",
                                    props =
                                        listOf(
                                            MtProp("label", MtValue.Text("Notifications")),
                                            MtProp("checked", MtValue.Bool(true)),
                                            MtProp("onClick", MtValue.Text("onToggleNotifications")),
                                        ),
                                ),
                                MtNode(
                                    id = MtId("settings-name"),
                                    kind = "TextField",
                                    props =
                                        listOf(
                                            MtProp("label", MtValue.Text("Display name")),
                                            MtProp("placeholder", MtValue.Text("Your name")),
                                        ),
                                ),
                                MtNode(
                                    id = MtId("settings-save"),
                                    kind = "Button",
                                    props =
                                        listOf(
                                            MtProp("label", MtValue.Text("Save")),
                                            MtProp("onClick", MtValue.Text("onSaveSettings")),
                                        ),
                                ),
                            ),
                    ),
            )
        return MtDocument(
            id = MtId("document"),
            name = name,
            schemaVersion = 1,
            screens = listOf(home, settings),
            theme =
                MtTheme(
                    name = "default",
                    dark = false,
                    tokens =
                        linkedMapOf(
                            "color.primary" to MtValue.Color(0xFF2E7D32),
                            "color.onSurface" to MtValue.Color(0xFF1B1B1B),
                            "color.surface" to MtValue.Color(0xFFFFFFFF),
                            "spacing.page" to MtValue.Number(16.0),
                        ),
                ),
            components =
                listOf(
                    MtComponent(
                        id = MtId("section-title"),
                        name = "SectionTitle",
                        params =
                            listOf(
                                MtParam(name = "title", type = "String", required = true),
                            ),
                        root =
                            MtNode(
                                id = MtId("section-title-text"),
                                kind = "Text",
                                props =
                                    listOf(
                                        MtProp("text", MtValue.Binding("title")),
                                        MtProp("fontSize", MtValue.Number(18.0)),
                                        MtProp("fontWeight", MtValue.Text("semibold")),
                                    ),
                            ),
                    ),
                ),
            resources =
                listOf(
                    MtResource(
                        id = MtId("app-name"),
                        kind = "string",
                        name = "appName",
                        value = name,
                    ),
                ),
        )
    }
}

/** Indented tree rendering and JSON form for document tree. */
public object MtTreePrinter {
    /** Renders a node tree with box drawing prefixes up to [maxDepth]. */
    public fun render(
        root: MtNode,
        maxDepth: Int = Int.MAX_VALUE,
    ): String {
        val out = StringBuilder()

        fun visit(
            node: MtNode,
            prefix: String,
            isLast: Boolean,
            depth: Int,
            isRoot: Boolean,
        ) {
            val branch =
                when {
                    isRoot -> ""
                    isLast -> "└─ "
                    else -> "├─ "
                }
            out.appendLine("$prefix$branch${describe(node)}")
            if (depth >= maxDepth) {
                if (node.children.isNotEmpty()) {
                    val childPrefix =
                        prefix +
                            if (isRoot) {
                                ""
                            } else if (isLast) {
                                "   "
                            } else {
                                "│  "
                            }
                    out.appendLine("$childPrefix└─ … ${node.children.size} more")
                }
                return
            }
            val childPrefix =
                prefix +
                    if (isRoot) {
                        ""
                    } else if (isLast) {
                        "   "
                    } else {
                        "│  "
                    }
            node.children.forEachIndexed { index, child ->
                visit(child, childPrefix, index == node.children.lastIndex, depth + 1, false)
            }
        }
        visit(root, "", true, 1, true)
        return out.toString().trimEnd()
    }

    /** One line description: kind, id, slot and headline props. */
    public fun describe(node: MtNode): String {
        val parts = mutableListOf(node.kind, "#${node.id.value}")
        node.slot?.let { parts += "slot=$it" }
        for (name in listOf("text", "label", "route", "icon", "src")) {
            val value = node.textProp(name)
            if (value.isNotEmpty()) parts += "$name=${CliJsonWriter.quote(value)}"
        }
        val binding = node.props.firstOrNull { it.value is MtValue.Binding }
        if (binding != null) {
            parts += "${binding.name}=@${(binding.value as MtValue.Binding).path}"
        }
        return parts.joinToString(" ")
    }

    /** JSON tree form up to [maxDepth]. */
    public fun toJson(
        node: MtNode,
        maxDepth: Int = Int.MAX_VALUE,
        depth: Int = 1,
    ): CliJson =
        cliJsonObj(
            "id" to node.id.value.toCliJson(),
            "kind" to node.kind.toCliJson(),
            "slot" to node.slot?.toCliJson(),
            "props" to
                CliJson.Obj(
                    node.props.associate { it.name to MtDocumentCodec.encodeValue(it.value) },
                ),
            "children" to
                if (depth >= maxDepth) {
                    CliJson.Arr(emptyList())
                } else {
                    CliJson.Arr(node.children.map { toJson(it, maxDepth, depth + 1) })
                },
            "truncated" to (depth >= maxDepth && node.children.isNotEmpty()).toCliJson(),
        )
}

/** One file planned for writing during generation. */
public data class MtPlannedFile(
    /** Target that produced the file. */
    val target: MtTarget,
    /** Path relative to the output directory, namespaced by target id. */
    val relativePath: String,
    /** Absolute or cwd-relative destination path. */
    val path: String,
    /** File content. */
    val content: String,
) {
    /** Content size in UTF-8 bytes. */
    val bytes: Int get() = content.toByteArray(Charsets.UTF_8).size

    /** Stable content checksum. */
    val checksum: String get() = MtChecksum.ofText(content)

    /** JSON form of the planned file without content. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "target" to MtTargets.idOf(target).toCliJson(),
            "path" to path.toCliJson(),
            "relativePath" to relativePath.toCliJson(),
            "bytes" to bytes.toCliJson(),
            "checksum" to checksum.toCliJson(),
        )
}

/**
 * Validated write plan for generation results.
 *
 * Backend file paths must be safe relative paths; they are namespaced under
 * the target id so several targets can share one output directory, and
 * duplicate destinations are rejected before anything is written.
 */
public data class MtGenerationPlan(
    /** Planned files in deterministic order. */
    val files: List<MtPlannedFile>,
    /** Output directory the plan writes into. */
    val outDir: String,
) {
    /** Writes every planned file. */
    public fun writeTo(fs: MtFileSystem) {
        fs.mkdirs(outDir)
        for (file in files) {
            fs.writeText(file.path, file.content)
        }
    }

    /** Planned paths whose on-disk content is missing or different. */
    public fun staleFiles(fs: MtFileSystem): List<String> =
        files
            .filter { file ->
                !fs.exists(file.path) || fs.readText(file.path) != file.content
            }.map { it.path }

    /** JSON array of planned files. */
    public fun toJson(): CliJson = CliJson.Arr(files.map { it.toJson() })

    /** Builds a plan from backend results, validating every path. */
    public companion object {
        /** Builds a plan, rejecting unsafe or duplicate backend paths. */
        public fun build(
            results: List<MtGenerationResult>,
            outDir: String,
        ): MtGenerationPlan {
            val files = mutableListOf<MtPlannedFile>()
            val seen = mutableSetOf<String>()
            for (result in results) {
                val targetId = MtTargets.idOf(result.target)
                for (generated in result.files) {
                    if (!MtPaths.isSafeRelative(generated.path)) {
                        throw CliException(
                            CliExitCodes.BACKEND,
                            "backend-unsafe-path",
                            "Backend for $targetId emitted unsafe path '${generated.path}'",
                        )
                    }
                    val relative = MtPaths.join(targetId, generated.path)
                    if (!seen.add(relative)) {
                        throw CliException(
                            CliExitCodes.BACKEND,
                            "backend-duplicate-path",
                            "Backend output contains duplicate path '$relative'",
                        )
                    }
                    files +=
                        MtPlannedFile(
                            target = result.target,
                            relativePath = relative,
                            path = MtPaths.join(outDir, relative),
                            content = generated.content,
                        )
                }
            }
            return MtGenerationPlan(files.sortedBy { it.relativePath }, outDir)
        }
    }
}

/** Generation manifest recorded next to generated output. */
public object MtManifest {
    /** Manifest file name inside the output directory. */
    public const val FILE_NAME: String = "lutter-manifest.json"

    /** Builds manifest JSON text for one generation run. */
    public fun build(
        document: MtDocument,
        documentPath: String,
        results: List<MtGenerationResult>,
        plan: MtGenerationPlan,
    ): String {
        val json =
            cliJsonObj(
                "tool" to MtCliCommands.PROGRAM.toCliJson(),
                "version" to MtCliCommands.CLI_VERSION.toCliJson(),
                "document" to
                    cliJsonObj(
                        "path" to documentPath.toCliJson(),
                        "id" to document.id.value.toCliJson(),
                        "name" to document.name.toCliJson(),
                        "schemaVersion" to document.schemaVersion.toCliJson(),
                        "checksum" to MtChecksum.ofText(MtDocumentCodec.encodeText(document)).toCliJson(),
                    ),
                "targets" to
                    CliJson.Arr(
                        results.map { result ->
                            cliJsonObj(
                                "target" to MtTargets.idOf(result.target).toCliJson(),
                                "files" to
                                    CliJson.Arr(
                                        plan.files.filter { it.target == result.target }.map { it.toJson() },
                                    ),
                                "diagnostics" to
                                    CliJson.Arr(
                                        result.diagnostics.map { diagnostic ->
                                            cliJsonObj(
                                                "code" to diagnostic.code.toCliJson(),
                                                "severity" to diagnostic.severity.toCliJson(),
                                                "message" to diagnostic.message.toCliJson(),
                                                "nodeId" to diagnostic.nodeId?.value?.toCliJson(),
                                            )
                                        },
                                    ),
                                "losses" to cliJsonStrings(result.losses),
                            )
                        },
                    ),
            )
        return CliJsonWriter.write(json, pretty = true) + "\n"
    }
}

/** Export bundle: document, generated code and manifest as relative files. */
public data class MtExportBundle(
    /** Bundle files with safe relative paths. */
    val files: List<MtBundleFile>,
) {
    /** Builds a bundle from a document and generation results. */
    public companion object {
        /** Builds the bundle file list in deterministic order. */
        public fun build(
            document: MtDocument,
            documentPath: String,
            results: List<MtGenerationResult>,
        ): MtExportBundle {
            val files = mutableListOf<MtBundleFile>()
            files += MtBundleFile("document.json", MtDocumentCodec.encodeText(document))
            for (result in results) {
                val targetId = MtTargets.idOf(result.target)
                for (generated in result.files) {
                    if (!MtPaths.isSafeRelative(generated.path)) {
                        throw CliException(
                            CliExitCodes.BACKEND,
                            "backend-unsafe-path",
                            "Backend for $targetId emitted unsafe path '${generated.path}'",
                        )
                    }
                    files +=
                        MtBundleFile(
                            MtPaths.join("generated", targetId, generated.path),
                            generated.content,
                        )
                }
            }
            val manifest =
                cliJsonObj(
                    "tool" to MtCliCommands.PROGRAM.toCliJson(),
                    "version" to MtCliCommands.CLI_VERSION.toCliJson(),
                    "document" to
                        cliJsonObj(
                            "source" to documentPath.toCliJson(),
                            "id" to document.id.value.toCliJson(),
                            "name" to document.name.toCliJson(),
                        ),
                    "targets" to cliJsonStrings(results.map { MtTargets.idOf(it.target) }),
                    "files" to
                        CliJson.Arr(
                            files.map { file ->
                                cliJsonObj(
                                    "path" to file.path.toCliJson(),
                                    "checksum" to MtChecksum.ofText(file.content).toCliJson(),
                                    "bytes" to
                                        file.content
                                            .toByteArray(Charsets.UTF_8)
                                            .size
                                            .toCliJson(),
                                )
                            },
                        ),
                )
            files +=
                MtBundleFile(
                    "manifest.json",
                    CliJsonWriter.write(manifest, pretty = true) + "\n",
                )
            val duplicates = files.groupBy { it.path }.filterValues { it.size > 1 }.keys
            if (duplicates.isNotEmpty()) {
                throw CliException(
                    CliExitCodes.BACKEND,
                    "backend-duplicate-path",
                    "Export bundle contains duplicate paths: ${duplicates.joinToString(", ")}",
                )
            }
            return MtExportBundle(files.sortedBy { it.path })
        }
    }
}

/** One file inside an export bundle. */
public data class MtBundleFile(
    /** Safe relative path inside the bundle. */
    val path: String,
    /** Text content. */
    val content: String,
)

/**
 * Minimal ZIP writer using stored (uncompressed) entries.
 *
 * Stored entries keep the writer dependency free and deterministic: fixed
 * timestamps, CRC-32 checksums and a central directory, readable by any
 * unzip tool.
 */
public object MtZipWriter {
    private val crcTable: IntArray =
        IntArray(256) { index ->
            var crc = index
            repeat(8) {
                crc = if (crc and 1 != 0) (crc ushr 1) xor 0xEDB88320.toInt() else crc ushr 1
            }
            crc
        }

    /** CRC-32 of raw bytes as an unsigned value in a long. */
    public fun crc32(bytes: ByteArray): Long {
        var crc = -1
        for (byte in bytes) {
            crc = crcTable[(crc xor byte.toInt()) and 0xFF] xor (crc ushr 8)
        }
        return (crc xor -1).toLong() and 0xFFFFFFFFL
    }

    /** Writes name/content pairs as a ZIP archive. */
    public fun write(entries: List<Pair<String, String>>): ByteArray {
        val out = ByteSink()
        val central = mutableListOf<CentralEntry>()
        for ((name, content) in entries) {
            require(MtPaths.isSafeRelative(name)) { "Unsafe zip entry name: $name" }
            val nameBytes = name.toByteArray(Charsets.UTF_8)
            val data = content.toByteArray(Charsets.UTF_8)
            val crc = crc32(data)
            val offset = out.size
            out.int32(0x04034b50)
            out.int16(20)
            out.int16(0x0800)
            out.int16(0)
            out.int16(0)
            out.int16(0x21)
            out.int32(crc.toInt())
            out.int32(data.size)
            out.int32(data.size)
            out.int16(nameBytes.size)
            out.int16(0)
            out.bytes(nameBytes)
            out.bytes(data)
            central += CentralEntry(nameBytes, crc, data.size, offset)
        }
        val centralStart = out.size
        for (entry in central) {
            out.int32(0x02014b50)
            out.int16(20)
            out.int16(20)
            out.int16(0x0800)
            out.int16(0)
            out.int16(0)
            out.int16(0x21)
            out.int32(entry.crc.toInt())
            out.int32(entry.size)
            out.int32(entry.size)
            out.int16(entry.name.size)
            out.int16(0)
            out.int16(0)
            out.int16(0)
            out.int16(0)
            out.int32(0)
            out.int32(entry.offset)
            out.bytes(entry.name)
        }
        val centralSize = out.size - centralStart
        out.int32(0x06054b50)
        out.int16(0)
        out.int16(0)
        out.int16(central.size)
        out.int16(central.size)
        out.int32(centralSize)
        out.int32(centralStart)
        out.int16(0)
        return out.toByteArray()
    }

    private data class CentralEntry(
        val name: ByteArray,
        val crc: Long,
        val size: Int,
        val offset: Int,
    )

    private class ByteSink {
        private var buffer = ByteArray(8192)
        var size: Int = 0
            private set

        private fun ensure(extra: Int) {
            if (size + extra > buffer.size) {
                var capacity = buffer.size
                while (capacity < size + extra) capacity *= 2
                buffer = buffer.copyOf(capacity)
            }
        }

        fun int16(value: Int) {
            ensure(2)
            buffer[size++] = (value and 0xFF).toByte()
            buffer[size++] = ((value ushr 8) and 0xFF).toByte()
        }

        fun int32(value: Int) {
            ensure(4)
            buffer[size++] = (value and 0xFF).toByte()
            buffer[size++] = ((value ushr 8) and 0xFF).toByte()
            buffer[size++] = ((value ushr 16) and 0xFF).toByte()
            buffer[size++] = ((value ushr 24) and 0xFF).toByte()
        }

        fun bytes(value: ByteArray) {
            ensure(value.size)
            value.copyInto(buffer, size)
            size += value.size
        }

        fun toByteArray(): ByteArray = buffer.copyOf(size)
    }
}

/** Status of one doctor check. */
public enum class MtDoctorStatus {
    /** Check passed. */
    PASS,

    /** Check passed with a warning. */
    WARN,

    /** Check failed. */
    FAIL,
    ;

    /** Lowercase label. */
    public fun label(): String = name.lowercase()
}

/** One doctor check outcome. */
public data class MtDoctorCheck(
    /** Stable check id. */
    val id: String,
    /** Short title. */
    val title: String,
    /** Outcome. */
    val status: MtDoctorStatus,
    /** Detail line. */
    val detail: String,
    /** Remediation when not passing. */
    val hint: String? = null,
) {
    /** JSON form. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "id" to id.toCliJson(),
            "title" to title.toCliJson(),
            "status" to status.label().toCliJson(),
            "detail" to detail.toCliJson(),
            "hint" to hint?.toCliJson(),
        )
}

/** Doctor report: ordered checks plus counts. */
public data class MtDoctorReport(
    /** Checks in run order. */
    val checks: List<MtDoctorCheck>,
) {
    /** Number of failing checks. */
    val failures: Int get() = checks.count { it.status == MtDoctorStatus.FAIL }

    /** Number of warning checks. */
    val warnings: Int get() = checks.count { it.status == MtDoctorStatus.WARN }

    /** Human rendering with a summary line. */
    public fun renderHuman(): String =
        buildString {
            for (check in checks) {
                val mark =
                    when (check.status) {
                        MtDoctorStatus.PASS -> "ok  "
                        MtDoctorStatus.WARN -> "warn"
                        MtDoctorStatus.FAIL -> "fail"
                    }
                appendLine("[$mark] ${check.title}: ${check.detail}")
                if (check.hint != null && check.status != MtDoctorStatus.PASS) {
                    appendLine("       hint: ${check.hint}")
                }
            }
            append(
                "${checks.size} check(s), $failures failure(s), $warnings warning(s)",
            )
        }

    /** JSON form. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "checks" to CliJson.Arr(checks.map { it.toJson() }),
            "failures" to failures.toCliJson(),
            "warnings" to warnings.toCliJson(),
            "ok" to (failures == 0).toCliJson(),
        )
}

/** Project, document and backend health checks behind the doctor command. */
public object MtDoctor {
    /** Runs every check against the given project state. */
    public fun run(
        fs: MtFileSystem,
        config: MtProjectConfig,
        configPath: String,
        documentPath: String,
        targets: List<MtTarget>,
        backends: MtBackendRegistry,
        cwd: String,
    ): MtDoctorReport {
        val checks = mutableListOf<MtDoctorCheck>()
        checks += configCheck(fs, config, configPath)
        val document = documentCheck(fs, documentPath, checks)
        checks += backendChecks(targets, backends)
        checks += outputCheck(fs, config, cwd)
        if (document != null) {
            checks += validationCheck(document, config)
            checks += targetFitChecks(document, targets)
            checks += accessibilityCheck(document)
        }
        checks += registryCheck(backends)
        return MtDoctorReport(checks)
    }

    private fun configCheck(
        fs: MtFileSystem,
        config: MtProjectConfig,
        configPath: String,
    ): MtDoctorCheck {
        val problems = config.problems()
        return when {
            !fs.exists(configPath) -> {
                MtDoctorCheck(
                    id = "config",
                    title = "Project configuration",
                    status = MtDoctorStatus.WARN,
                    detail = "no ${MtProjectConfig.FILE_NAME} found, using defaults",
                    hint = "Run 'project init' to create one",
                )
            }

            problems.isNotEmpty() -> {
                MtDoctorCheck(
                    id = "config",
                    title = "Project configuration",
                    status = MtDoctorStatus.FAIL,
                    detail = problems.joinToString("; "),
                    hint = "Fix $configPath",
                )
            }

            else -> {
                MtDoctorCheck(
                    id = "config",
                    title = "Project configuration",
                    status = MtDoctorStatus.PASS,
                    detail = "$configPath (${config.name})",
                )
            }
        }
    }

    private fun documentCheck(
        fs: MtFileSystem,
        documentPath: String,
        checks: MutableList<MtDoctorCheck>,
    ): MtDocument? {
        if (!fs.exists(documentPath)) {
            checks +=
                MtDoctorCheck(
                    id = "document",
                    title = "Document",
                    status = MtDoctorStatus.FAIL,
                    detail = "not found: $documentPath",
                    hint = "Run 'project init' or pass --document",
                )
            return null
        }
        return try {
            val document = MtDocumentCodec.decodeText(fs.readText(documentPath))
            val stats = MtDocumentStats.of(document)
            checks +=
                MtDoctorCheck(
                    id = "document",
                    title = "Document",
                    status = MtDoctorStatus.PASS,
                    detail = "${document.name}: ${stats.screens} screen(s), ${stats.nodes} node(s)",
                )
            document
        } catch (error: Exception) {
            checks +=
                MtDoctorCheck(
                    id = "document",
                    title = "Document",
                    status = MtDoctorStatus.FAIL,
                    detail = "cannot decode $documentPath: ${error.message}",
                    hint = "Fix the document JSON",
                )
            null
        }
    }

    private fun backendChecks(
        targets: List<MtTarget>,
        backends: MtBackendRegistry,
    ): List<MtDoctorCheck> =
        targets.map { target ->
            val info = MtTargets.infoOf(target)
            if (backends.backendOrNull(target) != null) {
                MtDoctorCheck(
                    id = "backend-${info.id}",
                    title = "Backend ${info.id}",
                    status = MtDoctorStatus.PASS,
                    detail = "${info.displayName} backend registered",
                )
            } else {
                MtDoctorCheck(
                    id = "backend-${info.id}",
                    title = "Backend ${info.id}",
                    status = MtDoctorStatus.FAIL,
                    detail = "no backend registered for ${info.displayName}",
                    hint = "Use a build that registers the ${info.id} backend, or drop the target",
                )
            }
        }

    private fun outputCheck(
        fs: MtFileSystem,
        config: MtProjectConfig,
        cwd: String,
    ): MtDoctorCheck {
        val outDir = MtPaths.resolve(config.root.ifEmpty { cwd }, config.outputDir)
        return try {
            fs.mkdirs(outDir)
            val probe = MtPaths.join(outDir, ".lutter-doctor-probe")
            fs.writeText(probe, "ok")
            fs.delete(probe)
            MtDoctorCheck(
                id = "output",
                title = "Output directory",
                status = MtDoctorStatus.PASS,
                detail = "$outDir is writable",
            )
        } catch (error: Exception) {
            MtDoctorCheck(
                id = "output",
                title = "Output directory",
                status = MtDoctorStatus.FAIL,
                detail = "$outDir is not writable: ${error.message}",
                hint = "Change outputDir in the configuration",
            )
        }
    }

    private fun validationCheck(
        document: MtDocument,
        config: MtProjectConfig,
    ): MtDoctorCheck {
        val report =
            MtValidator.validate(
                document,
                MtValidationOptions(strict = config.strict),
            )
        return when {
            report.errors > 0 -> {
                MtDoctorCheck(
                    id = "validation",
                    title = "Document validation",
                    status = MtDoctorStatus.FAIL,
                    detail = "${report.errors} error(s), ${report.warnings} warning(s)",
                    hint = "Run 'validate' for diagnostics",
                )
            }

            report.warnings > 0 -> {
                MtDoctorCheck(
                    id = "validation",
                    title = "Document validation",
                    status = MtDoctorStatus.WARN,
                    detail = "${report.warnings} warning(s)",
                    hint = "Run 'validate' for diagnostics",
                )
            }

            else -> {
                MtDoctorCheck(
                    id = "validation",
                    title = "Document validation",
                    status = MtDoctorStatus.PASS,
                    detail = "no errors or warnings",
                )
            }
        }
    }

    private fun targetFitChecks(
        document: MtDocument,
        targets: List<MtTarget>,
    ): List<MtDoctorCheck> {
        val kinds = mutableSetOf<String>()

        fun collect(node: MtNode) {
            kinds += node.kind
            node.children.forEach { collect(it) }
        }
        document.screens.forEach { collect(it.root) }
        return targets.map { target ->
            val losses = MtTargetLosses.lossesFor(target, kinds)
            if (losses.isEmpty()) {
                MtDoctorCheck(
                    id = "fit-${MtTargets.idOf(target)}",
                    title = "Target fit ${MtTargets.idOf(target)}",
                    status = MtDoctorStatus.PASS,
                    detail = "all used kinds map cleanly",
                )
            } else {
                MtDoctorCheck(
                    id = "fit-${MtTargets.idOf(target)}",
                    title = "Target fit ${MtTargets.idOf(target)}",
                    status = MtDoctorStatus.WARN,
                    detail = losses.joinToString("; "),
                )
            }
        }
    }

    private fun accessibilityCheck(document: MtDocument): MtDoctorCheck {
        var interactive = 0
        var unlabeled = 0

        fun visit(node: MtNode) {
            val info = MtKindRules.infoOf(node.kind)
            if (info != null && info.category in setOf("action", "input")) {
                interactive++
                if (node.textProp("label").isBlank() &&
                    node.textProp("contentDescription").isBlank()
                ) {
                    unlabeled++
                }
            }
            node.children.forEach { visit(it) }
        }
        document.screens.forEach { visit(it.root) }
        return if (unlabeled == 0) {
            MtDoctorCheck(
                id = "accessibility",
                title = "Accessibility labels",
                status = MtDoctorStatus.PASS,
                detail = "$interactive interactive node(s), all labeled",
            )
        } else {
            MtDoctorCheck(
                id = "accessibility",
                title = "Accessibility labels",
                status = MtDoctorStatus.WARN,
                detail = "$unlabeled of $interactive interactive node(s) lack a label",
                hint = "Add label or contentDescription props",
            )
        }
    }

    private fun registryCheck(backends: MtBackendRegistry): MtDoctorCheck {
        val missing = backends.missing()
        return if (missing.isEmpty()) {
            MtDoctorCheck(
                id = "registry",
                title = "Backend registry",
                status = MtDoctorStatus.PASS,
                detail = "all ${MtTarget.entries.size} targets registered",
            )
        } else {
            MtDoctorCheck(
                id = "registry",
                title = "Backend registry",
                status = MtDoctorStatus.WARN,
                detail = "missing: ${missing.joinToString(", ") { MtTargets.idOf(it) }}",
            )
        }
    }
}

/** JSON schemas for documents and configuration, printed by schema command. */
public object MtSchemas {
    /** Schema describing the on-disk document format. */
    public fun documentSchema(): CliJson =
        cliJsonObj(
            "title" to "MtDocument".toCliJson(),
            "type" to "object".toCliJson(),
            "required" to cliJsonStrings(listOf("id", "name")),
            "properties" to
                cliJsonObj(
                    "id" to stringSchema("Stable document id"),
                    "name" to stringSchema("Display name"),
                    "schemaVersion" to
                        cliJsonObj(
                            "type" to "integer".toCliJson(),
                            "minimum" to 1.toCliJson(),
                            "maximum" to MtDocumentCodec.MAX_SCHEMA_VERSION.toCliJson(),
                        ),
                    "screens" to
                        cliJsonObj(
                            "type" to "array".toCliJson(),
                            "items" to screenSchema(),
                        ),
                    "theme" to themeSchema(),
                    "components" to
                        cliJsonObj(
                            "type" to "array".toCliJson(),
                            "items" to componentSchema(),
                        ),
                    "resources" to
                        cliJsonObj(
                            "type" to "array".toCliJson(),
                            "items" to resourceSchema(),
                        ),
                ),
            "kinds" to cliJsonStrings(MtKindRules.knownKinds()),
            "props" to CliJson.Arr(MtPropRules.all.map { it.toJson() }),
        )

    /** Schema describing lutter.json. */
    public fun configSchema(): CliJson =
        cliJsonObj(
            "title" to "MtProjectConfig".toCliJson(),
            "type" to "object".toCliJson(),
            "properties" to
                cliJsonObj(
                    "name" to stringSchema("Project name"),
                    "document" to stringSchema("Default document path"),
                    "outputDir" to stringSchema("Generated output directory"),
                    "targets" to
                        cliJsonObj(
                            "type" to "array".toCliJson(),
                            "items" to
                                cliJsonObj(
                                    "type" to "string".toCliJson(),
                                    "enum" to cliJsonStrings(MtTargets.allIds()),
                                ),
                        ),
                    "strict" to cliJsonObj("type" to "boolean".toCliJson()),
                    "format" to
                        cliJsonObj(
                            "type" to "string".toCliJson(),
                            "enum" to cliJsonStrings(listOf("human", "json")),
                        ),
                    "documents" to
                        cliJsonObj(
                            "type" to "array".toCliJson(),
                            "items" to stringSchema("Document path"),
                        ),
                    "targetOptions" to
                        cliJsonObj(
                            "type" to "object".toCliJson(),
                            "description" to "Per-target string options".toCliJson(),
                        ),
                ),
        )

    private fun stringSchema(description: String): CliJson =
        cliJsonObj(
            "type" to "string".toCliJson(),
            "description" to description.toCliJson(),
        )

    private fun screenSchema(): CliJson =
        cliJsonObj(
            "type" to "object".toCliJson(),
            "required" to cliJsonStrings(listOf("id", "name", "root")),
            "properties" to
                cliJsonObj(
                    "id" to stringSchema("Screen id"),
                    "name" to stringSchema("Screen name"),
                    "route" to stringSchema("Navigation route such as /home"),
                    "root" to nodeSchema(),
                ),
        )

    private fun nodeSchema(): CliJson =
        cliJsonObj(
            "type" to "object".toCliJson(),
            "required" to cliJsonStrings(listOf("id", "kind")),
            "properties" to
                cliJsonObj(
                    "id" to stringSchema("Node id, unique in its tree"),
                    "kind" to
                        cliJsonObj(
                            "type" to "string".toCliJson(),
                            "enum" to cliJsonStrings(MtKindRules.knownKinds()),
                        ),
                    "slot" to stringSchema("Named slot inside a scaffold"),
                    "props" to
                        cliJsonObj(
                            "type" to "object".toCliJson(),
                            "description" to
                                (
                                    "Prop values: scalars, or tagged color, token, binding, list and map " +
                                        "objects"
                                ).toCliJson(),
                        ),
                    "children" to
                        cliJsonObj(
                            "type" to "array".toCliJson(),
                            "items" to cliJsonObj("description" to "Child node, same shape".toCliJson()),
                        ),
                ),
        )

    private fun themeSchema(): CliJson =
        cliJsonObj(
            "type" to "object".toCliJson(),
            "properties" to
                cliJsonObj(
                    "name" to stringSchema("Theme name"),
                    "dark" to cliJsonObj("type" to "boolean".toCliJson()),
                    "tokens" to
                        cliJsonObj(
                            "type" to "object".toCliJson(),
                            "description" to "Dotted token names to values".toCliJson(),
                        ),
                ),
        )

    private fun componentSchema(): CliJson =
        cliJsonObj(
            "type" to "object".toCliJson(),
            "required" to cliJsonStrings(listOf("id", "name", "root")),
            "properties" to
                cliJsonObj(
                    "id" to stringSchema("Component id"),
                    "name" to stringSchema("Component name used by instances"),
                    "params" to cliJsonObj("type" to "array".toCliJson()),
                    "root" to nodeSchema(),
                ),
        )

    private fun resourceSchema(): CliJson =
        cliJsonObj(
            "type" to "object".toCliJson(),
            "required" to cliJsonStrings(listOf("id", "kind", "name", "value")),
            "properties" to
                cliJsonObj(
                    "id" to stringSchema("Resource id"),
                    "kind" to stringSchema("Resource kind such as string or image"),
                    "name" to stringSchema("Resource name"),
                    "value" to stringSchema("Resource value"),
                ),
        )
}

/** One structural difference between two documents. */
public data class MtDiffEntry(
    /** Change kind: added, removed or changed. */
    val change: String,
    /** Path of the changed element. */
    val path: String,
    /** Detail of the change. */
    val detail: String,
) {
    /** Human rendering. */
    public fun renderHuman(): String {
        val mark =
            when (change) {
                "added" -> "+"
                "removed" -> "-"
                else -> "~"
            }
        return "$mark $path: $detail"
    }

    /** JSON form. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "change" to change.toCliJson(),
            "path" to path.toCliJson(),
            "detail" to detail.toCliJson(),
        )
}

/** Structural document diff by screen id and node id. */
public object MtDocumentDiff {
    /** Computes the diff from [left] to [right]. */
    public fun diff(
        left: MtDocument,
        right: MtDocument,
    ): List<MtDiffEntry> {
        val entries = mutableListOf<MtDiffEntry>()
        if (left.name != right.name) {
            entries += MtDiffEntry("changed", "$.name", "'${left.name}' -> '${right.name}'")
        }
        if (left.schemaVersion != right.schemaVersion) {
            entries +=
                MtDiffEntry(
                    "changed",
                    "$.schemaVersion",
                    "${left.schemaVersion} -> ${right.schemaVersion}",
                )
        }
        if (left.theme.name != right.theme.name || left.theme.dark != right.theme.dark) {
            entries +=
                MtDiffEntry(
                    "changed",
                    "$.theme",
                    "'${left.theme.name}' -> '${right.theme.name}'",
                )
        }
        diffTokens(left, right, entries)
        val rightScreens = right.screens.associateBy { it.id.value }
        val leftScreens = left.screens.associateBy { it.id.value }
        for (screen in left.screens) {
            val other = rightScreens[screen.id.value]
            if (other == null) {
                entries += MtDiffEntry("removed", "screens.${screen.id.value}", "screen '${screen.name}'")
            } else {
                if (screen.name != other.name) {
                    entries +=
                        MtDiffEntry(
                            "changed",
                            "screens.${screen.id.value}.name",
                            "'${screen.name}' -> '${other.name}'",
                        )
                }
                if (screen.route != other.route) {
                    entries +=
                        MtDiffEntry(
                            "changed",
                            "screens.${screen.id.value}.route",
                            "'${screen.route}' -> '${other.route}'",
                        )
                }
                diffNode(screen.root, other.root, "screens.${screen.id.value}.root", entries)
            }
        }
        for (screen in right.screens) {
            if (screen.id.value !in leftScreens) {
                entries += MtDiffEntry("added", "screens.${screen.id.value}", "screen '${screen.name}'")
            }
        }
        diffComponents(left, right, entries)
        diffResources(left, right, entries)
        return entries
    }

    private fun diffTokens(
        left: MtDocument,
        right: MtDocument,
        entries: MutableList<MtDiffEntry>,
    ) {
        for ((name, value) in left.theme.tokens) {
            val other = right.theme.tokens[name]
            when {
                other == null -> {
                    entries += MtDiffEntry("removed", "theme.tokens.$name", "token")
                }

                other != value -> {
                    entries +=
                        MtDiffEntry(
                            "changed",
                            "theme.tokens.$name",
                            "${describeValue(value)} -> ${describeValue(other)}",
                        )
                }
            }
        }
        for (name in right.theme.tokens.keys) {
            if (name !in left.theme.tokens) {
                entries += MtDiffEntry("added", "theme.tokens.$name", "token")
            }
        }
    }

    private fun diffComponents(
        left: MtDocument,
        right: MtDocument,
        entries: MutableList<MtDiffEntry>,
    ) {
        val rightByName = right.components.associateBy { it.name }
        val leftByName = left.components.associateBy { it.name }
        for (component in left.components) {
            val other = rightByName[component.name]
            if (other == null) {
                entries += MtDiffEntry("removed", "components.${component.name}", "component")
            } else {
                diffNode(component.root, other.root, "components.${component.name}.root", entries)
                if (component.params != other.params) {
                    entries +=
                        MtDiffEntry(
                            "changed",
                            "components.${component.name}.params",
                            "${component.params.size} -> ${other.params.size} param(s)",
                        )
                }
            }
        }
        for (component in right.components) {
            if (component.name !in leftByName) {
                entries += MtDiffEntry("added", "components.${component.name}", "component")
            }
        }
    }

    private fun diffResources(
        left: MtDocument,
        right: MtDocument,
        entries: MutableList<MtDiffEntry>,
    ) {
        val rightById = right.resources.associateBy { it.id.value }
        val leftById = left.resources.associateBy { it.id.value }
        for (resource in left.resources) {
            val other = rightById[resource.id.value]
            when {
                other == null -> {
                    entries +=
                        MtDiffEntry(
                            "removed",
                            "resources.${resource.id.value}",
                            "resource '${resource.name}'",
                        )
                }

                other != resource -> {
                    entries +=
                        MtDiffEntry(
                            "changed",
                            "resources.${resource.id.value}",
                            "'${resource.value}' -> '${other.value}'",
                        )
                }
            }
        }
        for (resource in right.resources) {
            if (resource.id.value !in leftById) {
                entries +=
                    MtDiffEntry(
                        "added",
                        "resources.${resource.id.value}",
                        "resource '${resource.name}'",
                    )
            }
        }
    }

    private fun diffNode(
        left: MtNode,
        right: MtNode,
        path: String,
        entries: MutableList<MtDiffEntry>,
    ) {
        if (left.kind != right.kind) {
            entries += MtDiffEntry("changed", path, "kind ${left.kind} -> ${right.kind}")
            return
        }
        if (left.slot != right.slot) {
            entries += MtDiffEntry("changed", "$path.slot", "${left.slot} -> ${right.slot}")
        }
        val rightProps = right.props.associateBy { it.name }
        val leftProps = left.props.associateBy { it.name }
        for (prop in left.props) {
            val other = rightProps[prop.name]
            when {
                other == null -> {
                    entries +=
                        MtDiffEntry(
                            "removed",
                            "$path.props.${prop.name}",
                            describeValue(prop.value),
                        )
                }

                other.value != prop.value -> {
                    entries +=
                        MtDiffEntry(
                            "changed",
                            "$path.props.${prop.name}",
                            "${describeValue(prop.value)} -> ${describeValue(other.value)}",
                        )
                }
            }
        }
        for (prop in right.props) {
            if (prop.name !in leftProps) {
                entries +=
                    MtDiffEntry(
                        "added",
                        "$path.props.${prop.name}",
                        describeValue(prop.value),
                    )
            }
        }
        val rightChildren = right.children.associateBy { it.id.value }
        val leftChildren = left.children.associateBy { it.id.value }
        for (child in left.children) {
            val other = rightChildren[child.id.value]
            if (other == null) {
                entries +=
                    MtDiffEntry(
                        "removed",
                        "$path.children.${child.id.value}",
                        "${child.kind} subtree (${child.countNodes()} node(s))",
                    )
            } else {
                diffNode(child, other, "$path.children.${child.id.value}", entries)
            }
        }
        for (child in right.children) {
            if (child.id.value !in leftChildren) {
                entries +=
                    MtDiffEntry(
                        "added",
                        "$path.children.${child.id.value}",
                        "${child.kind} subtree (${child.countNodes()} node(s))",
                    )
            }
        }
        val leftOrder = left.children.map { it.id.value }.filter { it in rightChildren }
        val rightOrder = right.children.map { it.id.value }.filter { it in leftChildren }
        if (leftOrder != rightOrder) {
            entries += MtDiffEntry("changed", "$path.children", "child order changed")
        }
    }

    /** Short rendering of a value for diffs. */
    public fun describeValue(value: MtValue): String =
        when (value) {
            is MtValue.Text -> CliJsonWriter.quote(value.value)
            is MtValue.Number -> value.value.toString()
            is MtValue.Bool -> value.value.toString()
            is MtValue.Color -> MtDocumentCodec.formatColor(value.argb)
            is MtValue.TokenRef -> "@token(${value.name})"
            is MtValue.Binding -> "@binding(${value.path})"
            is MtValue.ListValue -> "[${value.items.size} item(s)]"
            is MtValue.MapValue -> "{${value.entries.size} entr(ies)}"
            MtValue.Null -> "null"
        }
}

/** Shell completion scripts generated from the command catalog. */
public object MtCompletion {
    /** Script for bash, zsh or fish, or null for an unknown shell. */
    public fun script(
        shell: String,
        specs: List<CliCommandSpec>,
    ): String? =
        when (shell) {
            "bash" -> bash(specs)
            "zsh" -> zsh(specs)
            "fish" -> fish(specs)
            else -> null
        }

    private fun commandWords(specs: List<CliCommandSpec>): List<String> =
        (specs.map { it.path.first() } + specs.flatMap { it.aliases }).distinct().sorted()

    private fun subcommands(
        specs: List<CliCommandSpec>,
        group: String,
    ): List<String> =
        specs
            .filter { it.path.size > 1 && it.path.first() == group }
            .map { it.path[1] }
            .distinct()
            .sorted()

    private fun optionWords(spec: CliCommandSpec): List<String> =
        (spec.options + CliArgParser.globalOptions).map { "--${it.name}" }

    private fun bash(specs: List<CliCommandSpec>): String {
        val out = StringBuilder()
        out.appendLine("# bash completion for lutter")
        out.appendLine("_lutter() {")
        out.appendLine("    local cur prev words cword")
        out.appendLine("    cur=\"\${COMP_WORDS[COMP_CWORD]}\"")
        out.appendLine("    local commands=\"${commandWords(specs).joinToString(" ")}\"")
        out.appendLine("    if [ \"\$COMP_CWORD\" -eq 1 ]; then")
        out.appendLine("        COMPREPLY=( \$(compgen -W \"\$commands\" -- \"\$cur\") )")
        out.appendLine("        return")
        out.appendLine("    fi")
        out.appendLine("    case \"\${COMP_WORDS[1]}\" in")
        for (spec in specs) {
            val subs = subcommands(specs, spec.path.first())
            if (spec.path.size == 1) {
                out.appendLine("        ${spec.path.first()})")
                val words = (subs + optionWords(spec)).joinToString(" ")
                out.appendLine("            COMPREPLY=( \$(compgen -W \"$words\" -- \"\$cur\") )")
                out.appendLine("            ;;")
            }
        }
        out.appendLine("        *)")
        out.appendLine(
            "            COMPREPLY=( \$(compgen -W \"" +
                CliArgParser.globalOptions.joinToString(" ") { "--${it.name}" } +
                "\" -- \"\$cur\") )",
        )
        out.appendLine("            ;;")
        out.appendLine("    esac")
        out.appendLine("}")
        out.appendLine("complete -F _lutter lutter")
        return out.toString().trimEnd()
    }

    private fun zsh(specs: List<CliCommandSpec>): String {
        val out = StringBuilder()
        out.appendLine("#compdef lutter")
        out.appendLine("_lutter() {")
        out.appendLine("    local -a commands")
        out.appendLine("    commands=(")
        for (spec in specs) {
            out.appendLine("        '${spec.name}:${spec.summary.replace("'", "")}'")
        }
        out.appendLine("    )")
        out.appendLine("    _arguments '1:command:->cmds' '*::arg:->args'")
        out.appendLine("    case \$state in")
        out.appendLine("        cmds) _describe 'command' commands ;;")
        out.appendLine("        args)")
        out.appendLine("            case \$words[2] in")
        for (spec in specs.filter { it.path.size == 1 }) {
            val options = optionWords(spec).joinToString(" ")
            out.appendLine("                ${spec.path.first()}) _arguments '$options' ;;")
        }
        out.appendLine("            esac")
        out.appendLine("            ;;")
        out.appendLine("    esac")
        out.appendLine("}")
        out.appendLine("_lutter \"\$@\"")
        return out.toString().trimEnd()
    }

    private fun fish(specs: List<CliCommandSpec>): String {
        val out = StringBuilder()
        out.appendLine("# fish completion for lutter")
        for (spec in specs) {
            val condition =
                if (spec.path.size == 1) {
                    "__fish_use_subcommand"
                } else {
                    "__fish_seen_subcommand_from ${spec.path.first()}"
                }
            val word = spec.path.last()
            out.appendLine(
                "complete -c lutter -n \"$condition\" -a $word -d " +
                    CliJsonWriter.quote(spec.summary),
            )
            for (option in spec.options) {
                out.appendLine(
                    "complete -c lutter -n \"__fish_seen_subcommand_from ${spec.path.first()}\" " +
                        "-l ${option.name} -d ${CliJsonWriter.quote(option.description)}",
                )
            }
        }
        for (option in CliArgParser.globalOptions) {
            out.appendLine(
                "complete -c lutter -l ${option.name} -d " +
                    CliJsonWriter.quote(option.description),
            )
        }
        return out.toString().trimEnd()
    }
}

/**
 * Process entry point. The host registers concrete backends by constructing
 * [MtCliEngine] itself; this main runs with an empty registry so document,
 * validation and doctor commands work standalone.
 */
public fun main(args: Array<String>) {
    val engine =
        MtCliEngine(
            backends = MtBackendRegistry(),
            fs = LocalMtFileSystem(),
            env = System.getenv(),
            cwd = System.getProperty("user.dir") ?: ".",
        )
    val (exitCode, output) = engine.runRendered(args.toList())
    if (output.isNotEmpty()) {
        if (exitCode == CliExitCodes.SUCCESS) {
            println(output)
        } else {
            System.err.println(output)
        }
    }
    if (exitCode != CliExitCodes.SUCCESS) {
        kotlin.system.exitProcess(exitCode)
    }
}
