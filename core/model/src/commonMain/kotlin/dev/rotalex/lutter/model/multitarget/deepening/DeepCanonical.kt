package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Canonical neutral JSON encoding, hashing and fingerprinting of documents.
 */
public object DeepCanonical {
    /**
     * Canonical JSON for a value: sorted map keys, stable number formatting.
     */
    public fun valueJson(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                quote(value.value)
            }

            is MtValue.Number -> {
                numberJson(value.value)
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Color -> {
                "{\"\$color\":" + value.argb + "}"
            }

            is MtValue.TokenRef -> {
                "{\"\$token\":" + quote(value.name) + "}"
            }

            is MtValue.Binding -> {
                "{\"\$binding\":" + quote(value.path) + "}"
            }

            is MtValue.ListValue -> {
                value.items.joinToString(",", "[", "]") { valueJson(it) }
            }

            is MtValue.MapValue -> {
                value.entries.entries
                    .sortedBy { it.key }
                    .joinToString(",", "{", "}") { quote(it.key) + ":" + valueJson(it.value) }
            }

            MtValue.Null -> {
                "null"
            }
        }

    /**
     * Stable number rendering: integers without a decimal point, -0 normalized.
     */
    public fun numberJson(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "null"
        val normalized = if (value == 0.0) 0.0 else value
        return if (normalized == normalized.toLong().toDouble() && kotlin.math.abs(normalized) < 1e15) {
            normalized.toLong().toString()
        } else {
            normalized.toString()
        }
    }

    /**
     * JSON string quoting with control character escapes.
     */
    public fun quote(raw: String): String {
        val builder = StringBuilder()
        builder.append('"')
        for (ch in raw) {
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

    /**
     * Canonical JSON for a node tree; props sorted by name.
     */
    public fun nodeJson(node: MtNode): String {
        val props =
            node.props
                .sortedBy { it.name }
                .joinToString(",", "{", "}") { quote(it.name) + ":" + valueJson(it.value) }
        val children = node.children.joinToString(",", "[", "]") { nodeJson(it) }
        val slot = node.slot?.let { ",\"slot\":" + quote(it) } ?: ""
        return "{\"children\":" + children + ",\"id\":" + quote(node.id.value) +
            ",\"kind\":" + quote(node.kind) + ",\"props\":" + props + slot + "}"
    }

    /**
     * Canonical JSON for a whole document, screens and components sorted by id.
     */
    public fun documentJson(document: MtDocument): String {
        val screens =
            document.screens.sortedBy { it.id.value }.joinToString(",", "[", "]") { screen ->
                "{\"id\":" + quote(screen.id.value) + ",\"name\":" + quote(screen.name) +
                    ",\"root\":" + nodeJson(screen.root) + ",\"route\":" + quote(screen.route) + "}"
            }
        val components =
            document.components.sortedBy { it.id.value }.joinToString(",", "[", "]") { component ->
                val params =
                    component.params.sortedBy { it.name }.joinToString(",", "[", "]") { param ->
                        "{\"default\":" + (param.default?.let { valueJson(it) } ?: "null") +
                            ",\"name\":" + quote(param.name) + ",\"required\":" + param.required +
                            ",\"type\":" + quote(param.type) + "}"
                    }
                "{\"id\":" + quote(component.id.value) + ",\"name\":" + quote(component.name) +
                    ",\"params\":" + params + ",\"root\":" + nodeJson(component.root) + "}"
            }
        val tokens =
            document.theme.tokens.entries
                .sortedBy { it.key }
                .joinToString(",", "{", "}") { quote(it.key) + ":" + valueJson(it.value) }
        val resources =
            document.resources.sortedBy { it.id.value }.joinToString(",", "[", "]") { resource ->
                "{\"id\":" + quote(resource.id.value) + ",\"kind\":" + quote(resource.kind) +
                    ",\"name\":" + quote(resource.name) + ",\"value\":" + quote(resource.value) + "}"
            }
        return "{\"components\":" + components + ",\"id\":" + quote(document.id.value) +
            ",\"name\":" + quote(document.name) + ",\"resources\":" + resources +
            ",\"schemaVersion\":" + document.schemaVersion + ",\"screens\":" + screens +
            ",\"theme\":{\"dark\":" + document.theme.dark + ",\"name\":" + quote(document.theme.name) +
            ",\"tokens\":" + tokens + "}}"
    }

    /**
     * Pretty printed canonical JSON with two space indentation.
     */
    public fun pretty(document: MtDocument): String = prettyJson(documentJson(document))

    /**
     * Re-indents compact JSON deterministically.
     */
    public fun prettyJson(compact: String): String {
        val builder = StringBuilder()
        var indent = 0
        var inString = false
        var escaped = false
        for (ch in compact) {
            when {
                inString -> {
                    builder.append(ch)
                    if (escaped) {
                        escaped = false
                    } else if (ch == '\\') {
                        escaped = true
                    } else if (ch == '"') {
                        inString = false
                    }
                }

                ch == '"' -> {
                    inString = true
                    builder.append(ch)
                }

                ch == '{' || ch == '[' -> {
                    builder.append(ch)
                    indent++
                    builder.append('\n').append("  ".repeat(indent))
                }

                ch == '}' || ch == ']' -> {
                    indent--
                    builder.append('\n').append("  ".repeat(indent)).append(ch)
                }

                ch == ',' -> {
                    builder.append(ch).append('\n').append("  ".repeat(indent))
                }

                ch == ':' -> {
                    builder.append(": ")
                }

                else -> {
                    builder.append(ch)
                }
            }
        }
        return builder.toString()
    }

    /**
     * FNV-1a 64-bit hash of a string as lowercase hex.
     */
    public fun fnv1a(raw: String): String {
        var hash = -3750763034362895579L
        for (byte in raw.encodeToByteArray()) {
            hash = hash xor (byte.toLong() and 0xFF)
            hash *= 1099511628211L
        }
        return hash.toULong().toString(16).padStart(16, '0')
    }

    /**
     * SHA-256 hex digest computed in pure Kotlin, no platform crypto.
     */
    public fun sha256(raw: String): String = DeepSha256.digestHex(raw.encodeToByteArray())

    /**
     * Short stable fingerprint of a document, safe for cache keys.
     */
    public fun fingerprint(document: MtDocument): String = sha256(documentJson(document)).substring(0, 16)

    /**
     * Full SHA-256 content hash of a document.
     */
    public fun contentHash(document: MtDocument): String = sha256(documentJson(document))

    /**
     * Fingerprint of one subtree, ignoring where it sits in the document.
     */
    public fun subtreeFingerprint(node: MtNode): String = sha256(nodeJson(node)).substring(0, 16)

    /**
     * Structural fingerprint ignoring ids, for detecting copied subtrees.
     */
    public fun shapeFingerprint(node: MtNode): String {
        fun shape(current: MtNode): String {
            val props =
                current.props
                    .sortedBy { it.name }
                    .joinToString(",", "{", "}") { quote(it.name) + ":" + valueJson(it.value) }
            val children = current.children.joinToString(",", "[", "]") { shape(it) }
            return current.kind + props + children
        }
        return sha256(shape(node)).substring(0, 16)
    }

    /**
     * True when two documents are canonically identical.
     */
    public fun canonicallyEqual(
        a: MtDocument,
        b: MtDocument,
    ): Boolean = documentJson(a) == documentJson(b)

    /**
     * Merkle-style root hash combining per-screen and per-component hashes.
     */
    public fun merkleRoot(document: MtDocument): String {
        val leaves =
            document.screens.map { sha256(nodeJson(it.root)) } +
                document.components.map { sha256(nodeJson(it.root)) }
        if (leaves.isEmpty()) return sha256("")
        var level = leaves.sorted()
        while (level.size > 1) {
            val next = mutableListOf<String>()
            var i = 0
            while (i < level.size) {
                val left = level[i]
                val right = if (i + 1 < level.size) level[i + 1] else left
                next.add(sha256(left + right))
                i += 2
            }
            level = next
        }
        return level.first()
    }

    /**
     * Per-node fingerprints for incremental regeneration decisions.
     */
    public fun nodeFingerprints(document: MtDocument): Map<MtId, String> =
        DeepTree.documentContexts(document).associate { it.node.id to subtreeFingerprint(it.node) }

    /**
     * Node ids whose fingerprint changed between two documents.
     */
    public fun changedNodes(
        before: MtDocument,
        after: MtDocument,
    ): Set<MtId> {
        val beforeMap = nodeFingerprints(before)
        val afterMap = nodeFingerprints(after)
        return (beforeMap.keys + afterMap.keys).filter { beforeMap[it] != afterMap[it] }.toSet()
    }
}

/**
 * Pure Kotlin SHA-256 implementation for common code.
 */
public object DeepSha256 {
    private val roundConstants =
        intArrayOf(
            0x428a2f98.toInt(),
            0x71374491.toInt(),
            0xb5c0fbcf.toInt(),
            0xe9b5dba5.toInt(),
            0x3956c25b.toInt(),
            0x59f111f1.toInt(),
            0x923f82a4.toInt(),
            0xab1c5ed5.toInt(),
            0xd807aa98.toInt(),
            0x12835b01.toInt(),
            0x243185be.toInt(),
            0x550c7dc3.toInt(),
            0x72be5d74.toInt(),
            0x80deb1fe.toInt(),
            0x9bdc06a7.toInt(),
            0xc19bf174.toInt(),
            0xe49b69c1.toInt(),
            0xefbe4786.toInt(),
            0x0fc19dc6.toInt(),
            0x240ca1cc.toInt(),
            0x2de92c6f.toInt(),
            0x4a7484aa.toInt(),
            0x5cb0a9dc.toInt(),
            0x76f988da.toInt(),
            0x983e5152.toInt(),
            0xa831c66d.toInt(),
            0xb00327c8.toInt(),
            0xbf597fc7.toInt(),
            0xc6e00bf3.toInt(),
            0xd5a79147.toInt(),
            0x06ca6351.toInt(),
            0x14292967.toInt(),
            0x27b70a85.toInt(),
            0x2e1b2138.toInt(),
            0x4d2c6dfc.toInt(),
            0x53380d13.toInt(),
            0x650a7354.toInt(),
            0x766a0abb.toInt(),
            0x81c2c92e.toInt(),
            0x92722c85.toInt(),
            0xa2bfe8a1.toInt(),
            0xa81a664b.toInt(),
            0xc24b8b70.toInt(),
            0xc76c51a3.toInt(),
            0xd192e819.toInt(),
            0xd6990624.toInt(),
            0xf40e3585.toInt(),
            0x106aa070.toInt(),
            0x19a4c116.toInt(),
            0x1e376c08.toInt(),
            0x2748774c.toInt(),
            0x34b0bcb5.toInt(),
            0x391c0cb3.toInt(),
            0x4ed8aa4a.toInt(),
            0x5b9cca4f.toInt(),
            0x682e6ff3.toInt(),
            0x748f82ee.toInt(),
            0x78a5636f.toInt(),
            0x84c87814.toInt(),
            0x8cc70208.toInt(),
            0x90befffa.toInt(),
            0xa4506ceb.toInt(),
            0xbef9a3f7.toInt(),
            0xc67178f2.toInt(),
        )

    /**
     * SHA-256 digest bytes of the input.
     */
    public fun digest(input: ByteArray): ByteArray {
        var h0 = 0x6a09e667.toInt()
        var h1 = 0xbb67ae85.toInt()
        var h2 = 0x3c6ef372.toInt()
        var h3 = 0xa54ff53a.toInt()
        var h4 = 0x510e527f.toInt()
        var h5 = 0x9b05688c.toInt()
        var h6 = 0x1f83d9ab.toInt()
        var h7 = 0x5be0cd19.toInt()
        val bitLength = input.size.toLong() * 8
        val paddedSize = ((input.size + 9 + 63) / 64) * 64
        val padded = ByteArray(paddedSize)
        input.copyInto(padded)
        padded[input.size] = 0x80.toByte()
        for (i in 0 until 8) {
            padded[paddedSize - 1 - i] = ((bitLength shr (8 * i)) and 0xFF).toByte()
        }
        val w = IntArray(64)
        var chunkStart = 0
        while (chunkStart < paddedSize) {
            for (i in 0 until 16) {
                val offset = chunkStart + i * 4
                w[i] = ((padded[offset].toInt() and 0xFF) shl 24) or
                    ((padded[offset + 1].toInt() and 0xFF) shl 16) or
                    ((padded[offset + 2].toInt() and 0xFF) shl 8) or
                    (padded[offset + 3].toInt() and 0xFF)
            }
            for (i in 16 until 64) {
                val s0 = w[i - 15].rotateRight(7) xor w[i - 15].rotateRight(18) xor (w[i - 15] ushr 3)
                val s1 = w[i - 2].rotateRight(17) xor w[i - 2].rotateRight(19) xor (w[i - 2] ushr 10)
                w[i] = w[i - 16] + s0 + w[i - 7] + s1
            }
            var a = h0
            var b = h1
            var c = h2
            var d = h3
            var e = h4
            var f = h5
            var g = h6
            var h = h7
            for (i in 0 until 64) {
                val sum1 = e.rotateRight(6) xor e.rotateRight(11) xor e.rotateRight(25)
                val choose = (e and f) xor (e.inv() and g)
                val temp1 = h + sum1 + choose + roundConstants[i] + w[i]
                val sum0 = a.rotateRight(2) xor a.rotateRight(13) xor a.rotateRight(22)
                val majority = (a and b) xor (a and c) xor (b and c)
                val temp2 = sum0 + majority
                h = g
                g = f
                f = e
                e = d + temp1
                d = c
                c = b
                b = a
                a = temp1 + temp2
            }
            h0 += a
            h1 += b
            h2 += c
            h3 += d
            h4 += e
            h5 += f
            h6 += g
            h7 += h
            chunkStart += 64
        }
        val out = ByteArray(32)
        val words = intArrayOf(h0, h1, h2, h3, h4, h5, h6, h7)
        for (i in words.indices) {
            out[i * 4] = ((words[i] ushr 24) and 0xFF).toByte()
            out[i * 4 + 1] = ((words[i] ushr 16) and 0xFF).toByte()
            out[i * 4 + 2] = ((words[i] ushr 8) and 0xFF).toByte()
            out[i * 4 + 3] = (words[i] and 0xFF).toByte()
        }
        return out
    }

    /**
     * SHA-256 hex digest of the input bytes.
     */
    public fun digestHex(input: ByteArray): String =
        digest(input).joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
}
