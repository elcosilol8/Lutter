package dev.rotalex.lutter.analysis.multitarget

/**
 * Serializes a fingerprint to a stable line format for disk persistence.
 */
public fun DocumentFingerprint.serialize(): String {
    val builder = StringBuilder()
    builder.append("fingerprint v1\n")
    builder.append("document=").append(urlEncode(documentId)).append('\n')
    builder.append("schema=").append(schemaVersion).append('\n')
    builder.append("hash=").append(documentHash).append('\n')
    for (unit in units.values.sortedBy { it.id }) {
        builder
            .append("unit=")
            .append(urlEncode(unit.id))
            .append('|')
            .append(unit.kind.name)
            .append('|')
            .append(unit.hash)
            .append('|')
            .append(unit.sizeBytes)
            .append('|')
            .append(unit.dependencies.sorted().joinToString(",") { urlEncode(it) })
            .append('\n')
    }
    return builder.toString()
}

/**
 * Parses a serialized fingerprint; malformed input yields null.
 */
public fun deserializeFingerprint(text: String): DocumentFingerprint? {
    val lines = text.lines().filter { it.isNotEmpty() }
    if (lines.firstOrNull() != "fingerprint v1") return null
    var documentId = ""
    var schema = 1
    var hash = ""
    val units = LinkedHashMap<String, BuildUnit>()
    for (line in lines.drop(1)) {
        when {
            line.startsWith("document=") -> {
                documentId = urlDecode(line.drop(9))
            }

            line.startsWith("schema=") -> {
                schema = line.drop(7).toIntOrNull() ?: return null
            }

            line.startsWith("hash=") -> {
                hash = line.drop(5)
            }

            line.startsWith("unit=") -> {
                val parts = line.drop(5).split('|')
                if (parts.size < 5) return null
                val kind = UnitKind.entries.firstOrNull { it.name == parts[1] } ?: return null
                val dependencies =
                    if (parts[4].isEmpty()) {
                        emptySet()
                    } else {
                        parts[4].split(',').map { urlDecode(it) }.toSet()
                    }
                val id = urlDecode(parts[0])
                units[id] =
                    BuildUnit(
                        id = id,
                        kind = kind,
                        hash = parts[2],
                        sizeBytes = parts[3].toIntOrNull() ?: 0,
                        dependencies = dependencies,
                    )
            }

            else -> {
                return null
            }
        }
    }
    if (documentId.isEmpty() || hash.isEmpty()) return null
    return DocumentFingerprint(documentId, hash, units, schema)
}

/**
 * Cache manifest entry persisted between runs.
 */
public data class CacheManifestEntry(
    val key: String,
    val contentHash: String,
    val sizeBytes: Long,
    val storedAtMillis: Long,
)

/**
 * Persisted cache manifest with integrity check over its entries.
 */
public data class CacheManifest(
    val entries: List<CacheManifestEntry>,
    val generatorVersion: String,
) {
    /**
     * Integrity hash over sorted entries.
     */
    public fun integrityHash(): String =
        combinedHash(
            entries.associate { it.key to it.contentHash + ":" + it.sizeBytes },
        )

    /**
     * Serializes manifest plus integrity line.
     */
    public fun serialize(): String {
        val builder = StringBuilder()
        builder.append("cache-manifest v1\n")
        builder.append("generator=").append(urlEncode(generatorVersion)).append('\n')
        for (entry in entries.sortedBy { it.key }) {
            builder
                .append("entry=")
                .append(urlEncode(entry.key))
                .append('|')
                .append(entry.contentHash)
                .append('|')
                .append(entry.sizeBytes)
                .append('|')
                .append(entry.storedAtMillis)
                .append('\n')
        }
        builder.append("integrity=").append(integrityHash()).append('\n')
        return builder.toString()
    }

    /**
     * Total bytes referenced by the manifest.
     */
    public fun totalBytes(): Long = entries.sumOf { it.sizeBytes }
}

/**
 * Parses a cache manifest, verifying its integrity line.
 */
public fun deserializeCacheManifest(text: String): CacheManifest? {
    val lines = text.lines().filter { it.isNotEmpty() }
    if (lines.firstOrNull() != "cache-manifest v1") return null
    var generator = ""
    var integrity = ""
    val entries = mutableListOf<CacheManifestEntry>()
    for (line in lines.drop(1)) {
        when {
            line.startsWith("generator=") -> {
                generator = urlDecode(line.drop(10))
            }

            line.startsWith("integrity=") -> {
                integrity = line.drop(10)
            }

            line.startsWith("entry=") -> {
                val parts = line.drop(6).split('|')
                if (parts.size < 4) return null
                entries +=
                    CacheManifestEntry(
                        key = urlDecode(parts[0]),
                        contentHash = parts[1],
                        sizeBytes = parts[2].toLongOrNull() ?: return null,
                        storedAtMillis = parts[3].toLongOrNull() ?: return null,
                    )
            }

            else -> {
                return null
            }
        }
    }
    val manifest = CacheManifest(entries, generator)
    if (integrity.isNotEmpty() && manifest.integrityHash() != integrity) return null
    return manifest
}

/**
 * Decides which manifest entries survive a generator version change.
 */
public fun manifestEntriesToKeep(
    manifest: CacheManifest,
    currentGeneratorVersion: String,
    validKeys: Set<String>,
): List<CacheManifestEntry> {
    if (manifest.generatorVersion != currentGeneratorVersion) return emptyList()
    return manifest.entries.filter { it.key in validKeys }
}

/**
 * Lockfile pinning plugin versions and hashes for reproducible installs.
 */
public data class PluginLockfile(
    val hostApi: SemVer,
    val entries: List<LockEntry>,
) {
    /**
     * One pinned plugin.
     */
    public data class LockEntry(
        val pluginId: String,
        val version: SemVer,
        val manifestHash: String,
        val payloadHash: String,
    )

    /**
     * Serializes the lockfile deterministically.
     */
    public fun serialize(): String {
        val builder = StringBuilder()
        builder.append("plugin-lockfile v1\n")
        builder.append("hostApi=").append(hostApi).append('\n')
        for (entry in entries.sortedBy { it.pluginId }) {
            builder
                .append("plugin=")
                .append(urlEncode(entry.pluginId))
                .append('|')
                .append(entry.version)
                .append('|')
                .append(entry.manifestHash)
                .append('|')
                .append(entry.payloadHash)
                .append('\n')
        }
        return builder.toString()
    }

    /**
     * Entry for a plugin, when pinned.
     */
    public fun entry(pluginId: String): LockEntry? = entries.firstOrNull { it.pluginId == pluginId }

    /**
     * Verifies packages against the lockfile pins.
     */
    public fun verify(packages: List<PluginPackage>): List<PluginDiagnostic> {
        val diagnostics = mutableListOf<PluginDiagnostic>()
        val byId = packages.associateBy { it.manifest.id }
        for (entry in entries) {
            val pkg = byId[entry.pluginId]
            when {
                pkg == null -> {
                    diagnostics +=
                        PluginDiagnostic(
                            "PLUGIN_LOCK_MISSING",
                            ProtoSeverity.ERROR,
                            "Locked plugin " + entry.pluginId + " is not present",
                            entry.pluginId,
                        )
                }

                pkg.manifest.version != entry.version -> {
                    diagnostics +=
                        PluginDiagnostic(
                            "PLUGIN_LOCK_VERSION",
                            ProtoSeverity.ERROR,
                            "Plugin " + entry.pluginId + " version " + pkg.manifest.version +
                                " does not match lock " + entry.version,
                            entry.pluginId,
                        )
                }

                pkg.manifest.hash() != entry.manifestHash -> {
                    diagnostics +=
                        PluginDiagnostic(
                            "PLUGIN_LOCK_MANIFEST_HASH",
                            ProtoSeverity.ERROR,
                            "Plugin " + entry.pluginId + " manifest hash differs from lock",
                            entry.pluginId,
                        )
                }

                pkg.payloadHash != entry.payloadHash -> {
                    diagnostics +=
                        PluginDiagnostic(
                            "PLUGIN_LOCK_PAYLOAD_HASH",
                            ProtoSeverity.ERROR,
                            "Plugin " + entry.pluginId + " payload hash differs from lock",
                            entry.pluginId,
                        )
                }
            }
        }
        for (pkg in packages) {
            if (entry(pkg.manifest.id) == null) {
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_LOCK_UNPINNED",
                        ProtoSeverity.WARNING,
                        "Plugin " + pkg.manifest.id + " is not in the lockfile",
                        pkg.manifest.id,
                    )
            }
        }
        return diagnostics
    }
}

/**
 * Builds a lockfile from resolved packages.
 */
public fun buildLockfile(
    hostApi: SemVer,
    packages: List<PluginPackage>,
): PluginLockfile =
    PluginLockfile(
        hostApi = hostApi,
        entries =
            packages
                .map { pkg ->
                    PluginLockfile.LockEntry(
                        pluginId = pkg.manifest.id,
                        version = pkg.manifest.version,
                        manifestHash = pkg.manifest.hash(),
                        payloadHash = pkg.payloadHash,
                    )
                }.sortedBy { it.pluginId },
    )

/**
 * Parses a lockfile; malformed input yields null.
 */
public fun parseLockfile(text: String): PluginLockfile? {
    val lines = text.lines().filter { it.isNotEmpty() }
    if (lines.firstOrNull() != "plugin-lockfile v1") return null
    var hostApi: SemVer? = null
    val entries = mutableListOf<PluginLockfile.LockEntry>()
    for (line in lines.drop(1)) {
        when {
            line.startsWith("hostApi=") -> {
                hostApi = SemVer.parse(line.drop(8)) ?: return null
            }

            line.startsWith("plugin=") -> {
                val parts = line.drop(7).split('|')
                if (parts.size < 4) return null
                val version = SemVer.parse(parts[1]) ?: return null
                entries += PluginLockfile.LockEntry(urlDecode(parts[0]), version, parts[2], parts[3])
            }

            else -> {
                return null
            }
        }
    }
    val resolvedHost = hostApi ?: return null
    return PluginLockfile(resolvedHost, entries)
}
