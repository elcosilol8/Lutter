package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtTarget
import java.io.File

/** Exit codes returned by every CLI invocation. */
public object CliExitCodes {
    /** Command succeeded. */
    public const val SUCCESS: Int = 0

    /** Document validation or generation reported errors. */
    public const val VALIDATION: Int = 1

    /** Bad command line usage. */
    public const val USAGE: Int = 2

    /** Input/output or configuration failure. */
    public const val IO: Int = 3

    /** A required generation backend is not registered. */
    public const val BACKEND: Int = 4

    /** Unexpected internal failure. */
    public const val INTERNAL: Int = 5

    /** Short name for an exit code, used in JSON envelopes. */
    public fun name(code: Int): String =
        when (code) {
            SUCCESS -> "success"
            VALIDATION -> "validation"
            USAGE -> "usage"
            IO -> "io"
            BACKEND -> "backend"
            INTERNAL -> "internal"
            else -> "unknown"
        }
}

/** Typed CLI failure carrying its exit code and a stable machine code. */
public class CliException(
    /** Process exit code for this failure. */
    public val exitCode: Int,
    /** Stable machine readable code such as "document-not-found". */
    public val code: String,
    message: String,
    /** Optional remediation hint shown to the user. */
    public val hint: String? = null,
) : Exception(message)

/** Output format selected with --format. */
public enum class CliOutputFormat {
    /** Human readable text and tables. */
    HUMAN,

    /** Single JSON envelope on stdout. */
    JSON,
    ;

    /** Parses a format name, defaulting to human. */
    public companion object {
        /** Parses "human" or "json" case-insensitively. */
        public fun parse(text: String?): CliOutputFormat = if (text?.lowercase() == "json") JSON else HUMAN
    }
}

/** Outcome of one CLI invocation before rendering. */
public data class CliResult(
    /** Process exit code. */
    val exitCode: Int,
    /** Command name that produced the result. */
    val command: String,
    /** Human readable body, empty when only JSON data matters. */
    val human: String = "",
    /** Structured payload for JSON output. */
    val data: CliJson = cliJsonObj(),
    /** Diagnostics attached to the result. */
    val diagnostics: List<CliDiagnostic> = emptyList(),
    /** Error message when the command failed. */
    val error: String? = null,
    /** Stable machine code when the command failed. */
    val errorCode: String? = null,
    /** Remediation hint when the command failed. */
    val hint: String? = null,
) {
    /** True when the exit code is success. */
    val ok: Boolean get() = exitCode == CliExitCodes.SUCCESS

    /** Renders the result in the requested format. */
    public fun render(format: CliOutputFormat): String =
        when (format) {
            CliOutputFormat.HUMAN -> renderHuman()
            CliOutputFormat.JSON -> CliJsonWriter.write(toJson(), pretty = true)
        }

    /** Renders the human form: body, diagnostics, then error and hint. */
    public fun renderHuman(): String {
        val parts = mutableListOf<String>()
        if (human.isNotBlank()) parts += human.trimEnd()
        if (diagnostics.isNotEmpty()) {
            parts += diagnostics.joinToString("\n") { it.renderHuman() }
        }
        if (error != null) parts += "error: $error"
        if (hint != null) parts += "hint: $hint"
        return parts.joinToString("\n")
    }

    /** JSON envelope: ok, command, exitCode, data, diagnostics, error. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "ok" to ok.toCliJson(),
            "command" to command.toCliJson(),
            "exitCode" to exitCode.toCliJson(),
            "exitName" to CliExitCodes.name(exitCode).toCliJson(),
            "data" to data,
            "diagnostics" to CliJson.Arr(diagnostics.map { it.toJson() }),
            "error" to
                error?.let {
                    cliJsonObj(
                        "code" to (errorCode ?: "error").toCliJson(),
                        "message" to it.toCliJson(),
                        "hint" to hint?.toCliJson(),
                    )
                },
        )
}

/** Severity of a CLI diagnostic. */
public enum class CliSeverity {
    /** Informational note. */
    INFO,

    /** Warning; fails only in strict mode. */
    WARNING,

    /** Error; fails validation. */
    ERROR,
    ;

    /** Lowercase name used in output. */
    public fun label(): String = name.lowercase()

    /** Parses a severity name, defaulting to error for unknown values. */
    public companion object {
        /** Parses "info", "warning" or "error" case-insensitively. */
        public fun parse(text: String): CliSeverity =
            when (text.lowercase()) {
                "info" -> INFO
                "warning", "warn" -> WARNING
                else -> ERROR
            }
    }
}

/** One validation or generation diagnostic with a document path. */
public data class CliDiagnostic(
    /** Stable code such as "MT1001". */
    val code: String,
    /** Severity. */
    val severity: CliSeverity,
    /** Human readable message. */
    val message: String,
    /** Document path such as screens[0].root.children[1], when known. */
    val path: String = "",
    /** Node id the diagnostic refers to, when known. */
    val nodeId: String? = null,
) {
    /** Renders as "error MT1001 path: message". */
    public fun renderHuman(): String {
        val location =
            when {
                path.isNotEmpty() && nodeId != null -> "$path (#$nodeId)"
                path.isNotEmpty() -> path
                nodeId != null -> "#$nodeId"
                else -> ""
            }
        return if (location.isEmpty()) {
            "${severity.label()} $code: $message"
        } else {
            "${severity.label()} $code $location: $message"
        }
    }

    /** JSON form of this diagnostic. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "code" to code.toCliJson(),
            "severity" to severity.label().toCliJson(),
            "message" to message.toCliJson(),
            "path" to path.takeIf { it.isNotEmpty() }?.toCliJson(),
            "nodeId" to nodeId?.toCliJson(),
        )
}

/** Renders rows as an aligned plain text table. */
public object CliTable {
    /** Renders [headers] and [rows]; cells are padded to the widest entry. */
    public fun render(
        headers: List<String>,
        rows: List<List<String>>,
    ): String {
        if (headers.isEmpty()) return ""
        val widths =
            headers.indices.map { column ->
                maxOf(headers[column].length, rows.maxOfOrNull { it.getOrElse(column) { "" }.length } ?: 0)
            }
        val out = StringBuilder()
        out.appendLine(
            headers
                .mapIndexed { index, header -> header.padEnd(widths[index]) }
                .joinToString("  ")
                .trimEnd(),
        )
        out.appendLine(widths.joinToString("  ") { "-".repeat(it) })
        for (row in rows) {
            out.appendLine(
                headers.indices
                    .joinToString("  ") { column ->
                        row.getOrElse(column) { "" }.padEnd(widths[column])
                    }.trimEnd(),
            )
        }
        return out.toString().trimEnd()
    }

    /** Renders key/value pairs aligned on the longest key. */
    public fun keyValues(pairs: List<Pair<String, String>>): String {
        if (pairs.isEmpty()) return ""
        val width = pairs.maxOf { it.first.length }
        return pairs.joinToString("\n") { (key, value) -> "${key.padEnd(width)}  $value" }
    }
}

/**
 * File system abstraction so commands run against the real disk in
 * production and an in-memory tree in tests.
 */
public interface MtFileSystem {
    /** True when [path] exists. */
    public fun exists(path: String): Boolean

    /** True when [path] exists and is a directory. */
    public fun isDirectory(path: String): Boolean

    /** Reads a UTF-8 text file, throwing [CliException] on failure. */
    public fun readText(path: String): String

    /** Writes UTF-8 text, creating parent directories. */
    public fun writeText(
        path: String,
        content: String,
    )

    /** Writes raw bytes, creating parent directories. */
    public fun writeBytes(
        path: String,
        content: ByteArray,
    )

    /** Lists entry names directly inside a directory, sorted. */
    public fun list(path: String): List<String>

    /** Creates a directory and its parents. */
    public fun mkdirs(path: String)

    /** Deletes a file; returns true when something was removed. */
    public fun delete(path: String): Boolean

    /** Size in bytes, or -1 when the path does not exist. */
    public fun size(path: String): Long
}

/** Real file system backed by java.io.File. */
public class LocalMtFileSystem : MtFileSystem {
    override fun exists(path: String): Boolean = File(path).exists()

    override fun isDirectory(path: String): Boolean = File(path).isDirectory

    override fun readText(path: String): String {
        val file = File(path)
        if (!file.exists()) {
            throw CliException(CliExitCodes.IO, "file-not-found", "File not found: $path")
        }
        if (file.isDirectory) {
            throw CliException(CliExitCodes.IO, "file-is-directory", "Expected a file but found a directory: $path")
        }
        return try {
            file.readText(Charsets.UTF_8)
        } catch (error: Exception) {
            throw CliException(CliExitCodes.IO, "file-read-failed", "Cannot read $path: ${error.message}")
        }
    }

    override fun writeText(
        path: String,
        content: String,
    ) {
        writeBytes(path, content.toByteArray(Charsets.UTF_8))
    }

    override fun writeBytes(
        path: String,
        content: ByteArray,
    ) {
        val file = File(path)
        try {
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile ?: File("."), file.name + ".tmp")
            temp.writeBytes(content)
            if (!temp.renameTo(file)) {
                file.writeBytes(content)
                temp.delete()
            }
        } catch (error: Exception) {
            throw CliException(CliExitCodes.IO, "file-write-failed", "Cannot write $path: ${error.message}")
        }
    }

    override fun list(path: String): List<String> {
        val file = File(path)
        if (!file.isDirectory) return emptyList()
        return file.list()?.sorted() ?: emptyList()
    }

    override fun mkdirs(path: String) {
        val file = File(path)
        if (!file.exists() && !file.mkdirs() && !file.isDirectory) {
            throw CliException(CliExitCodes.IO, "mkdir-failed", "Cannot create directory: $path")
        }
    }

    override fun delete(path: String): Boolean = File(path).delete()

    override fun size(path: String): Long {
        val file = File(path)
        return if (file.exists()) file.length() else -1L
    }
}

/** In-memory file system for tests and dry runs. */
public class InMemoryMtFileSystem : MtFileSystem {
    private val files = LinkedHashMap<String, ByteArray>()
    private val directories = linkedSetOf<String>()

    /** Snapshot of stored file paths, sorted. */
    public fun paths(): List<String> = files.keys.sorted()

    override fun exists(path: String): Boolean {
        val normalized = MtPaths.normalize(path)
        return files.containsKey(normalized) || directories.contains(normalized)
    }

    override fun isDirectory(path: String): Boolean = directories.contains(MtPaths.normalize(path))

    override fun readText(path: String): String {
        val normalized = MtPaths.normalize(path)
        val bytes =
            files[normalized]
                ?: throw CliException(CliExitCodes.IO, "file-not-found", "File not found: $path")
        return bytes.toString(Charsets.UTF_8)
    }

    override fun writeText(
        path: String,
        content: String,
    ) {
        writeBytes(path, content.toByteArray(Charsets.UTF_8))
    }

    override fun writeBytes(
        path: String,
        content: ByteArray,
    ) {
        val normalized = MtPaths.normalize(path)
        MtPaths.parent(normalized)?.let { mkdirs(it) }
        files[normalized] = content.copyOf()
    }

    override fun list(path: String): List<String> {
        val normalized = MtPaths.normalize(path).trimEnd('/')
        val prefix = if (normalized.isEmpty() || normalized == ".") "" else "$normalized/"
        val names = sortedSetOf<String>()
        for (candidate in files.keys + directories) {
            if (candidate.startsWith(prefix) && candidate.length > prefix.length) {
                names += candidate.substring(prefix.length).substringBefore('/')
            }
        }
        return names.toList()
    }

    override fun mkdirs(path: String) {
        var current = MtPaths.normalize(path)
        while (current.isNotEmpty() && current != "." && current != "/") {
            directories += current
            current = MtPaths.parent(current) ?: break
        }
    }

    override fun delete(path: String): Boolean = files.remove(MtPaths.normalize(path)) != null

    override fun size(path: String): Long = files[MtPaths.normalize(path)]?.size?.toLong() ?: -1L
}

/** Path helpers that always use forward slashes. */
public object MtPaths {
    /** Normalizes separators, "." and ".." segments without touching the disk. */
    public fun normalize(path: String): String {
        val replaced = path.replace('\\', '/')
        val absolute = replaced.startsWith("/")
        val parts = mutableListOf<String>()
        for (segment in replaced.split('/')) {
            when (segment) {
                "", "." -> {
                    Unit
                }

                ".." -> {
                    if (parts.isNotEmpty() && parts.last() != "..") {
                        parts.removeAt(parts.lastIndex)
                    } else if (!absolute) {
                        parts += segment
                    }
                }

                else -> {
                    parts += segment
                }
            }
        }
        val joined = parts.joinToString("/")
        return when {
            absolute -> "/$joined"
            joined.isEmpty() -> "."
            else -> joined
        }
    }

    /** Joins path segments with forward slashes and normalizes the result. */
    public fun join(vararg segments: String): String = normalize(segments.filter { it.isNotEmpty() }.joinToString("/"))

    /** Parent directory of a path, or null for a bare name. */
    public fun parent(path: String): String? {
        val normalized = normalize(path).trimEnd('/')
        val index = normalized.lastIndexOf('/')
        return when {
            index < 0 -> null
            index == 0 -> "/"
            else -> normalized.substring(0, index)
        }
    }

    /** Final segment of a path. */
    public fun name(path: String): String = normalize(path).trimEnd('/').substringAfterLast('/')

    /** Extension without the dot, lowercased, or empty. */
    public fun extension(path: String): String {
        val name = name(path)
        val index = name.lastIndexOf('.')
        return if (index <= 0) "" else name.substring(index + 1).lowercase()
    }

    /** Name without its extension. */
    public fun stem(path: String): String {
        val name = name(path)
        val index = name.lastIndexOf('.')
        return if (index <= 0) name else name.substring(0, index)
    }

    /** True when [path] is relative and cannot escape its base directory. */
    public fun isSafeRelative(path: String): Boolean {
        if (path.isBlank()) return false
        val replaced = path.replace('\\', '/')
        if (replaced.startsWith("/") || replaced.contains(':')) return false
        val normalized = normalize(replaced)
        return normalized != "." && !normalized.startsWith("../") && normalized != ".."
    }

    /** Resolves [path] against [base] when it is relative. */
    public fun resolve(
        base: String,
        path: String,
    ): String = if (path.startsWith("/") || path.startsWith("\\")) normalize(path) else join(base, path)

    /** Makes [path] relative to [base] when it lives under it. */
    public fun relativize(
        base: String,
        path: String,
    ): String {
        val normalizedBase = normalize(base).trimEnd('/')
        val normalizedPath = normalize(path)
        return if (normalizedPath.startsWith("$normalizedBase/")) {
            normalizedPath.substring(normalizedBase.length + 1)
        } else {
            normalizedPath
        }
    }
}

/** FNV-1a 64-bit checksum rendered as hex; stable across runs and platforms. */
public object MtChecksum {
    /** Computes the checksum of a string as 16 lowercase hex digits. */
    public fun ofText(text: String): String = ofBytes(text.toByteArray(Charsets.UTF_8))

    /** Computes the checksum of raw bytes as 16 lowercase hex digits. */
    public fun ofBytes(bytes: ByteArray): String {
        var hash = -3750763034362895579L
        for (byte in bytes) {
            hash = hash xor (byte.toLong() and 0xFF)
            hash *= 1099511628211L
        }
        return (hash ushr 0).toULong().toString(16).padStart(16, '0')
    }
}

/**
 * Project configuration stored in lutter.json next to the documents.
 *
 * Command line options override configuration values, which override the
 * defaults below. Unknown fields are rejected so typos surface early.
 */
public data class MtProjectConfig(
    /** Project display name. */
    val name: String = "lutter-project",
    /** Default document path relative to the project root. */
    val document: String = "document.json",
    /** Default output directory for generated code. */
    val outputDir: String = "generated",
    /** Targets generated when none is named on the command line. */
    val targets: List<MtTarget> = listOf(MtTarget.COMPOSE_MP),
    /** Treat warnings as errors during validation. */
    val strict: Boolean = false,
    /** Default output format name. */
    val format: String = "human",
    /** Extra document paths included by document list. */
    val documents: List<String> = emptyList(),
    /** Per-target string options passed through to backends by name. */
    val targetOptions: Map<MtTarget, Map<String, String>> = emptyMap(),
    /** Directory the configuration was loaded from; empty for defaults. */
    val root: String = "",
) {
    /** JSON form of this configuration. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "name" to name.toCliJson(),
            "document" to document.toCliJson(),
            "outputDir" to outputDir.toCliJson(),
            "targets" to cliJsonStrings(targets.map { MtTargets.idOf(it) }),
            "strict" to strict.toCliJson(),
            "format" to format.toCliJson(),
            "documents" to cliJsonStrings(documents),
            "targetOptions" to
                CliJson.Obj(
                    targetOptions.entries.associate { (target, options) ->
                        MtTargets.idOf(target) to CliJson.Obj(options.mapValues { CliJson.Str(it.value) })
                    },
                ),
        )

    /** Pretty JSON text with trailing newline, as written to disk. */
    public fun toText(): String = CliJsonWriter.write(toJson(), pretty = true) + "\n"

    /** Problems with this configuration, empty when it is usable. */
    public fun problems(): List<String> {
        val problems = mutableListOf<String>()
        if (name.isBlank()) problems += "name must not be blank"
        if (document.isBlank()) problems += "document must not be blank"
        if (!MtPaths.isSafeRelative(document)) {
            problems += "document must be a safe relative path: $document"
        }
        if (outputDir.isBlank()) problems += "outputDir must not be blank"
        if (targets.isEmpty()) problems += "targets must name at least one target"
        if (targets.distinct().size != targets.size) problems += "targets contains duplicates"
        if (format !in setOf("human", "json")) problems += "format must be human or json: $format"
        for (extra in documents) {
            if (!MtPaths.isSafeRelative(extra)) {
                problems += "documents entry must be a safe relative path: $extra"
            }
        }
        return problems
    }

    /** Parses and validates configuration JSON. */
    public companion object {
        /** Default configuration file name. */
        public const val FILE_NAME: String = "lutter.json"

        /** Decodes configuration from JSON text rooted at [root]. */
        public fun decodeText(
            text: String,
            root: String = "",
        ): MtProjectConfig {
            val json =
                try {
                    CliJsonParser.parse(text)
                } catch (error: CliJsonException) {
                    throw CliException(
                        CliExitCodes.IO,
                        "config-invalid-json",
                        "Invalid configuration JSON: ${error.message}",
                    )
                }
            return decode(json, root)
        }

        /** Decodes configuration from a parsed JSON value. */
        public fun decode(
            json: CliJson,
            root: String = "",
        ): MtProjectConfig {
            if (json !is CliJson.Obj) {
                throw CliException(
                    CliExitCodes.IO,
                    "config-not-object",
                    "Configuration must be a JSON object but found ${json.typeName()}",
                )
            }
            val allowed =
                setOf(
                    "name",
                    "document",
                    "outputDir",
                    "targets",
                    "strict",
                    "format",
                    "documents",
                    "targetOptions",
                )
            for (key in json.entries.keys) {
                if (key !in allowed) {
                    throw CliException(
                        CliExitCodes.IO,
                        "config-unknown-field",
                        "Unknown configuration field \"$key\"",
                        "Allowed fields: ${allowed.sorted().joinToString(", ")}",
                    )
                }
            }

            fun stringField(
                name: String,
                default: String,
            ): String {
                val value = json.field(name) ?: return default
                return value.asStringOrNull() ?: throw CliException(
                    CliExitCodes.IO,
                    "config-field-type",
                    "Configuration field \"$name\" must be a string but found ${value.typeName()}",
                )
            }

            fun boolField(
                name: String,
                default: Boolean,
            ): Boolean {
                val value = json.field(name) ?: return default
                return value.asBoolOrNull() ?: throw CliException(
                    CliExitCodes.IO,
                    "config-field-type",
                    "Configuration field \"$name\" must be a boolean but found ${value.typeName()}",
                )
            }

            fun stringList(name: String): List<String> {
                val value = json.field(name) ?: return emptyList()
                val items =
                    (value as? CliJson.Arr)?.items ?: throw CliException(
                        CliExitCodes.IO,
                        "config-field-type",
                        "Configuration field \"$name\" must be an array of strings",
                    )
                return items.map { item ->
                    item.asStringOrNull() ?: throw CliException(
                        CliExitCodes.IO,
                        "config-field-type",
                        "Configuration field \"$name\" must be an array of strings",
                    )
                }
            }
            val targetNames = stringList("targets")
            val targets =
                targetNames.map { name ->
                    MtTargets.parseOrNull(name) ?: throw CliException(
                        CliExitCodes.IO,
                        "config-unknown-target",
                        "Unknown target \"$name\" in configuration",
                        "Known targets: ${MtTargets.allIds().joinToString(", ")}",
                    )
                }
            val targetOptions = LinkedHashMap<MtTarget, Map<String, String>>()
            val optionsJson = json.field("targetOptions")
            if (optionsJson != null) {
                if (optionsJson !is CliJson.Obj) {
                    throw CliException(
                        CliExitCodes.IO,
                        "config-field-type",
                        "Configuration field \"targetOptions\" must be an object",
                    )
                }
                for ((targetName, options) in optionsJson.entries) {
                    val target =
                        MtTargets.parseOrNull(targetName) ?: throw CliException(
                            CliExitCodes.IO,
                            "config-unknown-target",
                            "Unknown target \"$targetName\" in targetOptions",
                        )
                    if (options !is CliJson.Obj) {
                        throw CliException(
                            CliExitCodes.IO,
                            "config-field-type",
                            "targetOptions.\"$targetName\" must be an object of strings",
                        )
                    }
                    targetOptions[target] =
                        options.entries.mapValues { (key, value) ->
                            value.asStringOrNull() ?: throw CliException(
                                CliExitCodes.IO,
                                "config-field-type",
                                "targetOptions.\"$targetName\".\"$key\" must be a string",
                            )
                        }
                }
            }
            val config =
                MtProjectConfig(
                    name = stringField("name", "lutter-project"),
                    document = stringField("document", "document.json"),
                    outputDir = stringField("outputDir", "generated"),
                    targets = if (targetNames.isEmpty()) listOf(MtTarget.COMPOSE_MP) else targets,
                    strict = boolField("strict", false),
                    format = stringField("format", "human"),
                    documents = stringList("documents"),
                    targetOptions = targetOptions,
                    root = root,
                )
            val problems = config.problems()
            if (problems.isNotEmpty()) {
                throw CliException(
                    CliExitCodes.IO,
                    "config-invalid",
                    "Invalid configuration: ${problems.joinToString("; ")}",
                )
            }
            return config
        }
    }
}

/** Registry of generation backends injected by the host application. */
public class MtBackendRegistry(
    backends: List<MtBackend> = emptyList(),
) {
    private val byTarget = LinkedHashMap<MtTarget, MtBackend>()

    init {
        for (backend in backends) register(backend)
    }

    /** Registers a backend, replacing any previous one for its target. */
    public fun register(backend: MtBackend) {
        byTarget[backend.target] = backend
    }

    /** Backend for [target], or null when none is registered. */
    public fun backendOrNull(target: MtTarget): MtBackend? = byTarget[target]

    /** Backend for [target], failing with a backend exit code when absent. */
    public fun require(target: MtTarget): MtBackend =
        byTarget[target] ?: throw CliException(
            CliExitCodes.BACKEND,
            "backend-unavailable",
            "No backend registered for target ${MtTargets.idOf(target)}",
            "Registered targets: ${registered().joinToString(", ") { MtTargets.idOf(it) }.ifEmpty { "none" }}",
        )

    /** Targets with a registered backend, in enum order. */
    public fun registered(): List<MtTarget> = MtTarget.entries.filter { byTarget.containsKey(it) }

    /** Targets without a registered backend, in enum order. */
    public fun missing(): List<MtTarget> = MtTarget.entries.filter { !byTarget.containsKey(it) }

    /** True when at least one backend is registered. */
    public fun isEmpty(): Boolean = byTarget.isEmpty()
}
