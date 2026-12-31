package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Pure Kotlin SHA-256, FNV-1a and HMAC used for content addressing.
 *
 * Implemented from the public specifications so the analysis module stays
 * dependency free and identical on every multi-target host.
 */
public object MtHashing {
    private val K =
        intArrayOf(
            0x428a2f98,
            0x71374491,
            0xb5c0fbcf.toInt(),
            0xe9b5dba5.toInt(),
            0x3956c25b,
            0x59f111f1,
            0x923f82a4.toInt(),
            0xab1c5ed5.toInt(),
            0xd807aa98.toInt(),
            0x12835b01,
            0x243185be,
            0x550c7dc3,
            0x72be5d74,
            0x80deb1fe.toInt(),
            0x9bdc06a7.toInt(),
            0xc19bf174.toInt(),
            0xe49b69c1.toInt(),
            0xefbe4786.toInt(),
            0x0fc19dc6,
            0x240ca1cc,
            0x2de92c6f,
            0x4a7484aa,
            0x5cb0a9dc,
            0x76f988da,
            0x983e5152.toInt(),
            0xa831c66d.toInt(),
            0xb00327c8.toInt(),
            0xbf597fc7.toInt(),
            0xc6e00bf3.toInt(),
            0xd5a79147.toInt(),
            0x06ca6351,
            0x14292967,
            0x27b70a85,
            0x2e1b2138,
            0x4d2c6dfc,
            0x53380d13,
            0x650a7354,
            0x766a0abb,
            0x81c2c92e.toInt(),
            0x92722c85.toInt(),
            0xa2bfe8a1.toInt(),
            0xa81a664b.toInt(),
            0xc24b8b70.toInt(),
            0xc76c51a3.toInt(),
            0xd192e819.toInt(),
            0xd6990624.toInt(),
            0xf40e3585.toInt(),
            0x106aa070,
            0x19a4c116,
            0x1e376c08,
            0x2748774c,
            0x34b0bcb5,
            0x391c0cb3,
            0x4ed8aa4a,
            0x5b9cca4f,
            0x682e6ff3,
            0x748f82ee,
            0x78a5636f,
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
    public fun sha256(input: ByteArray): ByteArray {
        val state =
            intArrayOf(
                0x6a09e667,
                0xbb67ae85.toInt(),
                0x3c6ef372,
                0xa54ff53a.toInt(),
                0x510e527f,
                0x9b05688c.toInt(),
                0x1f83d9ab,
                0x5be0cd19,
            )
        val bitLength = input.size.toLong() * 8
        val paddedSize = ((input.size + 9 + 63) / 64) * 64
        val padded = ByteArray(paddedSize)
        input.copyInto(padded)
        padded[input.size] = 0x80.toByte()
        for (index in 0 until 8) {
            padded[paddedSize - 1 - index] = (bitLength ushr (index * 8)).toByte()
        }
        val words = IntArray(64)
        var offset = 0
        while (offset < paddedSize) {
            for (index in 0 until 16) {
                val base = offset + index * 4
                words[index] = ((padded[base].toInt() and 0xff) shl 24) or
                    ((padded[base + 1].toInt() and 0xff) shl 16) or
                    ((padded[base + 2].toInt() and 0xff) shl 8) or
                    (padded[base + 3].toInt() and 0xff)
            }
            for (index in 16 until 64) {
                val s0 =
                    rotateRight(words[index - 15], 7) xor rotateRight(words[index - 15], 18) xor
                        (words[index - 15] ushr 3)
                val s1 =
                    rotateRight(words[index - 2], 17) xor rotateRight(words[index - 2], 19) xor
                        (words[index - 2] ushr 10)
                words[index] = words[index - 16] + s0 + words[index - 7] + s1
            }
            var a = state[0]
            var b = state[1]
            var c = state[2]
            var d = state[3]
            var e = state[4]
            var f = state[5]
            var g = state[6]
            var h = state[7]
            for (index in 0 until 64) {
                val sum1 = rotateRight(e, 6) xor rotateRight(e, 11) xor rotateRight(e, 25)
                val choose = (e and f) xor (e.inv() and g)
                val temp1 = h + sum1 + choose + K[index] + words[index]
                val sum0 = rotateRight(a, 2) xor rotateRight(a, 13) xor rotateRight(a, 22)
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
            state[0] += a
            state[1] += b
            state[2] += c
            state[3] += d
            state[4] += e
            state[5] += f
            state[6] += g
            state[7] += h
            offset += 64
        }
        val digest = ByteArray(32)
        for (index in 0 until 8) {
            digest[index * 4] = (state[index] ushr 24).toByte()
            digest[index * 4 + 1] = (state[index] ushr 16).toByte()
            digest[index * 4 + 2] = (state[index] ushr 8).toByte()
            digest[index * 4 + 3] = state[index].toByte()
        }
        return digest
    }

    private fun rotateRight(
        value: Int,
        bits: Int,
    ): Int = (value ushr bits) or (value shl (32 - bits))

    /**
     * Lowercase hex encoding of bytes.
     */
    public fun toHex(bytes: ByteArray): String {
        val builder = StringBuilder(bytes.size * 2)
        for (byte in bytes) {
            val value = byte.toInt() and 0xff
            builder.append("0123456789abcdef"[value ushr 4])
            builder.append("0123456789abcdef"[value and 0x0f])
        }
        return builder.toString()
    }

    /**
     * Decodes hex, returning null on malformed input.
     */
    public fun fromHex(text: String): ByteArray? {
        val cleaned = text.trim().lowercase()
        if (cleaned.length % 2 != 0) return null
        val result = ByteArray(cleaned.length / 2)
        var index = 0
        while (index < cleaned.length) {
            val high = cleaned[index].digitToIntOrNull(16) ?: return null
            val low = cleaned[index + 1].digitToIntOrNull(16) ?: return null
            result[index / 2] = ((high shl 4) or low).toByte()
            index += 2
        }
        return result
    }

    /**
     * SHA-256 hex digest of a UTF-8 string.
     */
    public fun sha256Hex(text: String): String = toHex(sha256(text.encodeToByteArray()))

    /**
     * HMAC-SHA256 hex digest.
     */
    public fun hmacSha256Hex(
        key: String,
        message: String,
    ): String {
        var keyBytes = key.encodeToByteArray()
        if (keyBytes.size > 64) keyBytes = sha256(keyBytes)
        val paddedKey = ByteArray(64)
        keyBytes.copyInto(paddedKey)
        val innerPad = ByteArray(64) { (paddedKey[it].toInt() xor 0x36).toByte() }
        val outerPad = ByteArray(64) { (paddedKey[it].toInt() xor 0x5c).toByte() }
        val innerHash = sha256(innerPad + message.encodeToByteArray())
        return toHex(sha256(outerPad + innerHash))
    }

    /**
     * FNV-1a 64 bit hash, fast and stable for cache keys.
     */
    public fun fnv1a64(text: String): Long {
        var hash = -3750763034362895579L
        for (byte in text.encodeToByteArray()) {
            hash = hash xor (byte.toLong() and 0xff)
            hash *= 1099511628211L
        }
        return hash
    }

    /**
     * FNV-1a hex form with fixed width.
     */
    public fun fnvHex(text: String): String = fnv1a64(text).toULong().toString(16).padStart(16, '0')

    /**
     * Constant time equality for hex digests and signatures.
     */
    public fun constantTimeEquals(
        left: String,
        right: String,
    ): Boolean {
        if (left.length != right.length) return false
        var difference = 0
        for (index in left.indices) {
            difference = difference or (left[index].code xor right[index].code)
        }
        return difference == 0
    }

    /**
     * Short fingerprint of a digest for display, grouped in blocks.
     */
    public fun fingerprint(
        digestHex: String,
        groups: Int = 4,
    ): String {
        val cleaned = digestHex.lowercase().filter { it in "0123456789abcdef" }
        return cleaned.chunked(4).take(groups).joinToString(":")
    }
}

/**
 * Canonical, order stable serialization of IR values for hashing.
 *
 * Map entries and props are sorted by name, numbers are normalized, and
 * strings are length prefixed so concatenation can never alias fields.
 */
public object MtCanonical {
    /**
     * Canonical form of a value.
     */
    public fun value(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                "s" + value.value.length + ":" + value.value
            }

            is MtValue.Number -> {
                "n" + canonicalNumber(value.value)
            }

            is MtValue.Bool -> {
                if (value.value) "b1" else "b0"
            }

            is MtValue.Color -> {
                "c" + value.argb.toString(16)
            }

            is MtValue.TokenRef -> {
                "t" + value.name.length + ":" + value.name
            }

            is MtValue.Binding -> {
                "d" + value.path.length + ":" + value.path
            }

            is MtValue.ListValue -> {
                "l[" + value.items.joinToString(",") { value(it) } + "]"
            }

            is MtValue.MapValue -> {
                "m{" +
                    value.entries.entries
                        .sortedBy { it.key }
                        .joinToString(",") { it.key.length.toString() + ":" + it.key + "=" + value(it.value) } + "}"
            }

            MtValue.Null -> {
                "z"
            }
        }

    /**
     * Normalized number text: integral values lose the fractional part.
     */
    public fun canonicalNumber(number: Double): String =
        when {
            number.isNaN() -> "NaN"
            number.isInfinite() -> if (number > 0) "Inf" else "-Inf"
            number == 0.0 -> "0"
            number == number.toLong().toDouble() && kotlin.math.abs(number) < 1e15 -> number.toLong().toString()
            else -> number.toString()
        }

    /**
     * Canonical form of a node including children, props sorted by name.
     */
    public fun node(node: MtNode): String {
        val builder = StringBuilder()
        appendNode(builder, node)
        return builder.toString()
    }

    private fun appendNode(
        builder: StringBuilder,
        node: MtNode,
    ) {
        builder.append(node.kind).append('#').append(node.id.value)
        builder.append('@').append(node.slot ?: "")
        builder.append('(')
        for (prop in node.props.sortedBy { it.name }) {
            builder
                .append(prop.name)
                .append('=')
                .append(value(prop.value))
                .append(';')
        }
        builder.append(')')
        builder.append('[')
        for (child in node.children) {
            appendNode(builder, child)
            builder.append(',')
        }
        builder.append(']')
    }

    /**
     * Canonical form of a screen.
     */
    public fun screen(screen: MtScreen): String =
        "screen#" + screen.id.value + "|" + screen.name + "|" + screen.route + "|" + node(screen.root)

    /**
     * Canonical form of a component including parameter defaults.
     */
    public fun component(component: MtComponent): String {
        val params =
            component.params.joinToString(",") { param ->
                param.name + ":" + param.type + ":" + param.required + ":" +
                    (param.default?.let { value(it) } ?: "z")
            }
        return "component#" + component.id.value + "|" + component.name + "|" + params + "|" + node(component.root)
    }

    /**
     * Canonical form of a theme with tokens sorted by name.
     */
    public fun theme(theme: MtTheme): String =
        "theme|" + theme.name + "|" + theme.dark + "|" +
            theme.tokens.entries
                .sortedBy { it.key }
                .joinToString(",") { it.key + "=" + value(it.value) }

    /**
     * Canonical form of a resource.
     */
    public fun resource(resource: MtResource): String =
        "resource#" + resource.id.value + "|" + resource.kind + "|" + resource.name + "|" + resource.value

    /**
     * Canonical form of a whole document.
     */
    public fun document(document: MtDocument): String {
        val builder = StringBuilder()
        builder
            .append("document#")
            .append(document.id.value)
            .append('|')
            .append(document.name)
            .append('|')
            .append(document.schemaVersion)
            .append('\n')
        builder.append(theme(document.theme)).append('\n')
        for (screen in document.screens) builder.append(screen(screen)).append('\n')
        for (component in document.components) builder.append(component(component)).append('\n')
        for (resource in document.resources) builder.append(resource(resource)).append('\n')
        return builder.toString()
    }
}

/**
 * Content hash of a node subtree.
 */
public fun MtNode.contentHash(): String = MtHashing.sha256Hex(MtCanonical.node(this))

/**
 * Content hash of a screen.
 */
public fun MtScreen.contentHash(): String = MtHashing.sha256Hex(MtCanonical.screen(this))

/**
 * Content hash of a component.
 */
public fun MtComponent.contentHash(): String = MtHashing.sha256Hex(MtCanonical.component(this))

/**
 * Content hash of a theme.
 */
public fun MtTheme.contentHash(): String = MtHashing.sha256Hex(MtCanonical.theme(this))

/**
 * Content hash of a resource.
 */
public fun MtResource.contentHash(): String = MtHashing.sha256Hex(MtCanonical.resource(this))

/**
 * Content hash of a whole document.
 */
public fun MtDocument.contentHash(): String = MtHashing.sha256Hex(MtCanonical.document(this))

/**
 * Merkle style hash tree over a node: each node hash folds child hashes.
 */
public data class MerkleNode(
    val nodeId: String,
    val kind: String,
    val hash: String,
    val ownHash: String,
    val children: List<MerkleNode> = emptyList(),
) {
    /**
     * Every node id in this subtree.
     */
    public fun ids(): List<String> = listOf(nodeId) + children.flatMap { it.ids() }

    /**
     * Finds a subtree by node id.
     */
    public fun find(id: String): MerkleNode? = if (nodeId == id) this else children.firstNotNullOfOrNull { it.find(id) }

    /**
     * Node ids whose hash differs from another tree, pruned at equal subtrees.
     */
    public fun changedIds(other: MerkleNode): Set<String> {
        if (hash == other.hash) return emptySet()
        val result = LinkedHashSet<String>()
        if (ownHash != other.ownHash || nodeId != other.nodeId) result += nodeId
        val otherById = other.children.associateBy { it.nodeId }
        for (child in children) {
            val counterpart = otherById[child.nodeId]
            if (counterpart == null) {
                result += child.ids()
            } else {
                result += child.changedIds(counterpart)
            }
        }
        val mine = children.map { it.nodeId }.toSet()
        for (child in other.children) {
            if (child.nodeId !in mine) result += child.ids()
        }
        return result
    }
}

/**
 * Builds the Merkle tree of a node.
 */
public fun merkleTree(node: MtNode): MerkleNode {
    val children = node.children.map { merkleTree(it) }
    val own =
        MtHashing.sha256Hex(
            node.kind + "#" + node.id.value + "@" + (node.slot ?: "") + "(" +
                node.props.sortedBy { it.name }.joinToString(";") { it.name + "=" + MtCanonical.value(it.value) } + ")",
        )
    val folded = MtHashing.sha256Hex(own + "[" + children.joinToString(",") { it.hash } + "]")
    return MerkleNode(node.id.value, node.kind, folded, own, children)
}

/**
 * Hash of a set of named parts, independent of iteration order.
 */
public fun combinedHash(parts: Map<String, String>): String =
    MtHashing.sha256Hex(parts.entries.sortedBy { it.key }.joinToString("\n") { it.key + "=" + it.value })

/**
 * Hash of an ordered list of part hashes.
 */
public fun orderedHash(parts: List<String>): String = MtHashing.sha256Hex(parts.joinToString("\n"))
