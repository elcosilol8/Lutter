package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * What an exporter should do when a destination already exists on disk.
 *
 * The plan itself never touches the filesystem; the policy is carried as
 * data so the CLI, editor and MCP layers apply one shared rule.
 */
public enum class MtOverwritePolicy {
    /**
     * Refuse to write over any existing file.
     */
    FAIL,

    /**
     * Write only files whose content differs from what is on disk.
     */
    SKIP_UNCHANGED,

    /**
     * Replace existing files unconditionally.
     */
    OVERWRITE,
}

/**
 * Options for building an export plan from a generation bundle.
 */
public data class MtExportOptions(
    val rootDirectory: String = "generated",
    val perTargetDirectory: Boolean = true,
    val targetDirectories: Map<MtTarget, String> = emptyMap(),
    val overwritePolicy: MtOverwritePolicy = MtOverwritePolicy.SKIP_UNCHANGED,
    val includeManifest: Boolean = true,
    val manifestFileName: String = "lutter-export-manifest.json",
) {
    /**
     * Directory a target exports into, relative to the root.
     */
    public fun directoryFor(target: MtTarget): String =
        targetDirectories[target]
            ?: if (perTargetDirectory) {
                MtBackendCatalog.descriptor(target).defaultOutputDirectory
            } else {
                ""
            }
}

/**
 * Verdict of validating one generated path for export.
 */
public data class MtPathVerdict(
    val original: String,
    val normalized: String?,
    val problems: List<String>,
) {
    /**
     * True when the path is safe to write under an export root.
     */
    val isSafe: Boolean get() = normalized != null && problems.isEmpty()
}

/**
 * Path safety rules for generated files.
 *
 * Generated paths come from backends and ultimately from document names, so
 * they are treated as untrusted input: absolute paths, parent traversal,
 * drive prefixes, backslashes, control characters, empty segments and
 * Windows reserved names are all rejected instead of being silently
 * rewritten. A rejected path blocks its plan entry and is reported.
 */
public object MtExportPaths {
    private val reservedNames: Set<String> =
        setOf(
            "con",
            "prn",
            "aux",
            "nul",
            "com1",
            "com2",
            "com3",
            "com4",
            "com5",
            "com6",
            "com7",
            "com8",
            "com9",
            "lpt1",
            "lpt2",
            "lpt3",
            "lpt4",
            "lpt5",
            "lpt6",
            "lpt7",
            "lpt8",
            "lpt9",
        )

    /**
     * Validates [path] and returns its normalized form when safe.
     *
     * Normalization only removes redundant separators and "." segments;
     * anything that would change where the file lands is a problem, not a
     * rewrite.
     */
    public fun validate(path: String): MtPathVerdict {
        val problems = mutableListOf<String>()
        if (path.isBlank()) problems.add("path is blank")
        if (path.startsWith("/") || path.startsWith("\\")) {
            problems.add("path is absolute")
        }
        if (path.length >= 2 && path[1] == ':' && path[0].isLetter()) {
            problems.add("path has a drive prefix")
        }
        if ('\\' in path) problems.add("path contains backslashes")
        if (path.any { it.code < 0x20 || it.code == 0x7F }) {
            problems.add("path contains control characters")
        }
        if (path.any { it in "<>:\"|?*" }) {
            problems.add("path contains characters that are illegal on common filesystems")
        }
        val segments = path.split('/').filter { it.isNotEmpty() && it != "." }
        if (segments.isEmpty() && problems.isEmpty()) {
            problems.add("path has no file name")
        }
        for (segment in segments) {
            if (segment == "..") problems.add("path escapes the export root")
            if (segment.endsWith('.') || segment.endsWith(' ')) {
                problems.add("segment '" + segment + "' ends with a dot or space")
            }
            val stem = segment.substringBefore('.').lowercase()
            if (stem in reservedNames) {
                problems.add("segment '" + segment + "' is a reserved device name")
            }
            if (segment.length > 255) {
                problems.add("segment '" + segment + "' exceeds 255 characters")
            }
        }
        val normalized = if (problems.isEmpty()) segments.joinToString("/") else null
        if (normalized != null && normalized.length > 1024) {
            problems.add("path exceeds 1024 characters")
            return MtPathVerdict(path, null, problems)
        }
        return MtPathVerdict(path, normalized, problems.distinct())
    }

    /**
     * True when [path] is safe to write under an export root.
     */
    public fun isSafe(path: String): Boolean = validate(path).isSafe

    /**
     * Joins path fragments with single separators, dropping empty fragments.
     * The result still needs [validate] before use.
     */
    public fun join(vararg fragments: String): String =
        fragments.map { it.trim('/') }.filter { it.isNotEmpty() }.joinToString("/")

    /**
     * Parent directory of a normalized path, empty for top level files.
     */
    public fun parentOf(path: String): String = path.substringBeforeLast('/', "")

    /**
     * Every ancestor directory of [path], outermost first.
     */
    public fun ancestorsOf(path: String): List<String> {
        val parent = parentOf(path)
        if (parent.isEmpty()) return emptyList()
        val segments = parent.split('/')
        return segments.indices.map { index -> segments.take(index + 1).joinToString("/") }
    }

    /**
     * Case insensitive comparison key, for filesystems that fold case.
     */
    public fun caseFolded(path: String): String = path.lowercase()
}

/**
 * One file an exporter would write, as pure data.
 */
public data class MtExportEntry(
    val target: MtTarget,
    val sourcePath: String,
    val destinationPath: String,
    val content: String,
    val contentHash: String,
) {
    /**
     * Character count of the content.
     */
    val chars: Int get() = content.length

    /**
     * Line count of the content.
     */
    val lines: Int get() = if (content.isEmpty()) 0 else content.count { it == '\n' } + 1

    /**
     * Directory the file lands in, relative to the export root.
     */
    val directory: String get() = MtExportPaths.parentOf(destinationPath)
}

/**
 * Two or more entries that want the same destination.
 */
public data class MtExportCollision(
    val destinationPath: String,
    val entries: List<MtExportEntry>,
    val caseInsensitiveOnly: Boolean,
) {
    /**
     * True when every colliding entry has identical content, so writing any
     * one of them yields the same bytes.
     */
    val identicalContent: Boolean
        get() = entries.map { it.contentHash }.distinct().size == 1

    /**
     * Targets involved in the collision.
     */
    val targets: List<MtTarget> get() = entries.map { it.target }.distinct()
}

/**
 * Complete export plan for one multi-target bundle, as data.
 *
 * Building a plan performs no IO. An exporter executes [entries] under the
 * chosen root honouring [MtExportOptions.overwritePolicy]; [diagnostics]
 * and [collisions] tell it, and the user, everything that needs a decision
 * before a single byte is written.
 */
public data class MtExportPlan(
    val documentName: String,
    val options: MtExportOptions,
    val entries: List<MtExportEntry>,
    val rejected: List<Pair<MtTarget, MtPathVerdict>>,
    val collisions: List<MtExportCollision>,
    val manifestEntry: MtExportEntry?,
) {
    /**
     * True when the plan can be executed without resolving anything first.
     */
    val isExecutable: Boolean
        get() =
            rejected.isEmpty() &&
                collisions.all { it.identicalContent && !it.caseInsensitiveOnly }

    /**
     * Every directory an exporter must create, outermost first, deduplicated.
     */
    val directories: List<String>
        get() =
            entries
                .flatMap { MtExportPaths.ancestorsOf(it.destinationPath) }
                .distinct()
                .sorted()

    /**
     * Entries for one target, in plan order.
     */
    public fun entriesFor(target: MtTarget): List<MtExportEntry> =
        entries.filter { it.target == target && it !== manifestEntry }

    /**
     * Total characters across entries.
     */
    val totalChars: Int get() = entries.sumOf { it.chars }

    /**
     * Diagnostics for rejected paths and collisions.
     */
    public fun diagnostics(): List<MtDiagnostic> {
        val out = mutableListOf<MtDiagnostic>()
        for ((target, verdict) in rejected) {
            out.add(
                MtDiagnostic.error(
                    code = "registry.unsafe-path",
                    message =
                        "Target '" + target.slug + "' generated unsafe path '" +
                            verdict.original + "': " + verdict.problems.joinToString("; ") + ".",
                ),
            )
        }
        for (collision in collisions) {
            val kind =
                if (collision.caseInsensitiveOnly) {
                    "collide on case insensitive filesystems"
                } else {
                    "collide"
                }
            val severity =
                if (collision.identicalContent && !collision.caseInsensitiveOnly) {
                    MtDiagnostic.SEVERITY_INFO
                } else {
                    MtDiagnostic.SEVERITY_ERROR
                }
            out.add(
                MtDiagnostic(
                    code = "registry.export-collision",
                    severity = severity,
                    message =
                        collision.entries.size.toString() + " files " + kind + " at '" +
                            collision.destinationPath + "' from targets " +
                            collision.targets.joinToString(", ") { it.slug } +
                            if (collision.identicalContent) {
                                " with identical content."
                            } else {
                                " with different content."
                            },
                ),
            )
        }
        return out
    }

    /**
     * Deterministic one line summary.
     */
    public fun summaryLine(): String =
        "document=" + documentName +
            " root=" + options.rootDirectory +
            " entries=" + entries.size +
            " directories=" + directories.size +
            " rejected=" + rejected.size +
            " collisions=" + collisions.size +
            " executable=" + isExecutable
}

/**
 * Builds [MtExportPlan] values from generation bundles.
 */
public object MtExportPlans {
    /**
     * Plans the export of [bundle] under [options].
     *
     * Entry order is canonical target order, then backend file order, with
     * the manifest last. Destination paths are validated after joining, so
     * a hostile root or target directory is rejected the same way a hostile
     * generated path is.
     */
    public fun of(
        bundle: MtMultiTargetResult,
        options: MtExportOptions = MtExportOptions(),
    ): MtExportPlan {
        val entries = mutableListOf<MtExportEntry>()
        val rejected = mutableListOf<Pair<MtTarget, MtPathVerdict>>()
        for (outcome in bundle.outcomes) {
            for (file in outcome.files) {
                val sourceVerdict = MtExportPaths.validate(file.path)
                if (!sourceVerdict.isSafe) {
                    rejected.add(outcome.target to sourceVerdict)
                    continue
                }
                val destination =
                    MtExportPaths.join(
                        options.rootDirectory,
                        options.directoryFor(outcome.target),
                        file.path,
                    )
                val verdict = MtExportPaths.validate(destination)
                val normalized = verdict.normalized
                if (normalized == null) {
                    rejected.add(outcome.target to verdict)
                } else {
                    entries.add(
                        MtExportEntry(
                            target = outcome.target,
                            sourcePath = file.path,
                            destinationPath = normalized,
                            content = file.content,
                            contentHash = MtFingerprints.sha256Hex(file.content),
                        ),
                    )
                }
            }
        }
        val manifest =
            if (options.includeManifest) {
                manifestEntry(bundle, options, entries, rejected)
            } else {
                null
            }
        val allEntries = if (manifest != null) entries + manifest else entries
        return MtExportPlan(
            documentName = bundle.document.name,
            options = options,
            entries = allEntries,
            rejected = rejected,
            collisions = findCollisions(allEntries),
            manifestEntry = manifest,
        )
    }

    private fun findCollisions(entries: List<MtExportEntry>): List<MtExportCollision> {
        val collisions = mutableListOf<MtExportCollision>()
        val exact = entries.groupBy { it.destinationPath }
        for ((path, group) in exact) {
            if (group.size > 1) {
                collisions.add(MtExportCollision(path, group, caseInsensitiveOnly = false))
            }
        }
        val folded = entries.groupBy { MtExportPaths.caseFolded(it.destinationPath) }
        for ((_, group) in folded) {
            val distinctPaths = group.map { it.destinationPath }.distinct()
            if (group.size > 1 && distinctPaths.size > 1) {
                collisions.add(
                    MtExportCollision(
                        destinationPath = distinctPaths.sorted().first(),
                        entries = group,
                        caseInsensitiveOnly = true,
                    ),
                )
            }
        }
        return collisions.sortedBy { it.destinationPath }
    }

    private fun manifestEntry(
        bundle: MtMultiTargetResult,
        options: MtExportOptions,
        entries: List<MtExportEntry>,
        rejected: List<Pair<MtTarget, MtPathVerdict>>,
    ): MtExportEntry? {
        val destination = MtExportPaths.join(options.rootDirectory, options.manifestFileName)
        val normalized = MtExportPaths.validate(destination).normalized ?: return null
        val content = renderManifest(bundle, options, entries, rejected)
        return MtExportEntry(
            target = bundle.targets.firstOrNull() ?: MtTarget.COMPOSE_MP,
            sourcePath = options.manifestFileName,
            destinationPath = normalized,
            content = content,
            contentHash = MtFingerprints.sha256Hex(content),
        )
    }

    /**
     * Renders the deterministic JSON manifest describing an export.
     *
     * Keys and entries are emitted in fixed order with no timestamps, so
     * exporting the same bundle twice yields a byte identical manifest and
     * unchanged detection by content hash keeps working.
     */
    public fun renderManifest(
        bundle: MtMultiTargetResult,
        options: MtExportOptions,
        entries: List<MtExportEntry>,
        rejected: List<Pair<MtTarget, MtPathVerdict>>,
    ): String {
        val builder = StringBuilder()
        builder.append("{\n")
        builder.append("  \"document\": ").append(MtJsonText.quote(bundle.document.name)).append(",\n")
        builder.append("  \"root\": ").append(MtJsonText.quote(options.rootDirectory)).append(",\n")
        builder
            .append("  \"overwritePolicy\": ")
            .append(MtJsonText.quote(options.overwritePolicy.name))
            .append(",\n")
        builder
            .append("  \"targets\": [")
            .append(bundle.targets.joinToString(", ") { MtJsonText.quote(it.slug) })
            .append("],\n")
        builder.append("  \"files\": [\n")
        entries.forEachIndexed { index, entry ->
            builder
                .append("    {\"target\": ")
                .append(MtJsonText.quote(entry.target.slug))
                .append(", \"path\": ")
                .append(MtJsonText.quote(entry.destinationPath))
                .append(", \"chars\": ")
                .append(entry.chars)
                .append(", \"lines\": ")
                .append(entry.lines)
                .append(", \"sha256\": ")
                .append(MtJsonText.quote(entry.contentHash))
                .append("}")
            if (index < entries.lastIndex) builder.append(",")
            builder.append("\n")
        }
        builder.append("  ],\n")
        builder
            .append("  \"rejected\": [")
            .append(
                rejected.joinToString(", ") { (target, verdict) ->
                    "{\"target\": " + MtJsonText.quote(target.slug) +
                        ", \"path\": " + MtJsonText.quote(verdict.original) + "}"
                },
            ).append("]\n")
        builder.append("}\n")
        return builder.toString()
    }
}

/**
 * Minimal JSON string escaping shared by manifest and report rendering.
 */
public object MtJsonText {
    /**
     * Returns [value] as a quoted, escaped JSON string literal.
     */
    public fun quote(value: String): String {
        val builder = StringBuilder()
        builder.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> {
                    builder.append("\\\"")
                }

                '\\' -> {
                    builder.append("\\\\")
                }

                '\n' -> {
                    builder.append("\\n")
                }

                '\r' -> {
                    builder.append("\\r")
                }

                '\t' -> {
                    builder.append("\\t")
                }

                '\b' -> {
                    builder.append("\\b")
                }

                '\u000C' -> {
                    builder.append("\\f")
                }

                else -> {
                    if (ch.code < 0x20) {
                        builder.append("\\u")
                        builder.append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        builder.append(ch)
                    }
                }
            }
        }
        builder.append('"')
        return builder.toString()
    }
}
