package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Content fingerprints computed with a pure Kotlin SHA-256.
 *
 * The registry layer is common code with no platform crypto available, and
 * fingerprints must agree byte for byte on every platform, so the digest is
 * implemented here from the specification instead of delegating to a host
 * library. Input is encoded as UTF-8 by hand for the same reason.
 */
public object MtFingerprints {
    private val roundConstants: IntArray =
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
     * Lowercase hex SHA-256 of [text] encoded as UTF-8.
     */
    public fun sha256Hex(text: String): String = sha256Hex(utf8(text))

    /**
     * Lowercase hex SHA-256 of [bytes].
     */
    public fun sha256Hex(bytes: ByteArray): String {
        val digest = sha256(bytes)
        val builder = StringBuilder(digest.size * 2)
        for (byte in digest) {
            val value = byte.toInt() and 0xFF
            builder.append("0123456789abcdef"[value shr 4])
            builder.append("0123456789abcdef"[value and 0x0F])
        }
        return builder.toString()
    }

    /**
     * Raw SHA-256 digest of [bytes], 32 bytes.
     */
    public fun sha256(bytes: ByteArray): ByteArray {
        var h0 = 0x6a09e667
        var h1 = 0xbb67ae85.toInt()
        var h2 = 0x3c6ef372
        var h3 = 0xa54ff53a.toInt()
        var h4 = 0x510e527f
        var h5 = 0x9b05688c.toInt()
        var h6 = 0x1f83d9ab
        var h7 = 0x5be0cd19

        val bitLength = bytes.size.toLong() * 8L
        val paddedLength = ((bytes.size + 9 + 63) / 64) * 64
        val padded = ByteArray(paddedLength)
        bytes.copyInto(padded)
        padded[bytes.size] = 0x80.toByte()
        for (index in 0 until 8) {
            padded[paddedLength - 1 - index] = (bitLength shr (index * 8)).toByte()
        }

        val schedule = IntArray(64)
        var offset = 0
        while (offset < paddedLength) {
            for (index in 0 until 16) {
                val base = offset + index * 4
                schedule[index] =
                    ((padded[base].toInt() and 0xFF) shl 24) or
                    ((padded[base + 1].toInt() and 0xFF) shl 16) or
                    ((padded[base + 2].toInt() and 0xFF) shl 8) or
                    (padded[base + 3].toInt() and 0xFF)
            }
            for (index in 16 until 64) {
                val s0 =
                    rotateRight(schedule[index - 15], 7) xor
                        rotateRight(schedule[index - 15], 18) xor
                        (schedule[index - 15] ushr 3)
                val s1 =
                    rotateRight(schedule[index - 2], 17) xor
                        rotateRight(schedule[index - 2], 19) xor
                        (schedule[index - 2] ushr 10)
                schedule[index] = schedule[index - 16] + s0 + schedule[index - 7] + s1
            }
            var a = h0
            var b = h1
            var c = h2
            var d = h3
            var e = h4
            var f = h5
            var g = h6
            var h = h7
            for (index in 0 until 64) {
                val sum1 = rotateRight(e, 6) xor rotateRight(e, 11) xor rotateRight(e, 25)
                val choose = (e and f) xor (e.inv() and g)
                val temp1 = h + sum1 + choose + roundConstants[index] + schedule[index]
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
            h0 += a
            h1 += b
            h2 += c
            h3 += d
            h4 += e
            h5 += f
            h6 += g
            h7 += h
            offset += 64
        }

        val out = ByteArray(32)
        val words = intArrayOf(h0, h1, h2, h3, h4, h5, h6, h7)
        for (index in words.indices) {
            out[index * 4] = (words[index] ushr 24).toByte()
            out[index * 4 + 1] = (words[index] ushr 16).toByte()
            out[index * 4 + 2] = (words[index] ushr 8).toByte()
            out[index * 4 + 3] = words[index].toByte()
        }
        return out
    }

    private fun rotateRight(
        value: Int,
        bits: Int,
    ): Int = (value ushr bits) or (value shl (32 - bits))

    /**
     * UTF-8 encoding of [text], including surrogate pair handling. Lone
     * surrogates encode as the replacement character, matching platform
     * encoders closely enough for fingerprinting generated source.
     */
    public fun utf8(text: String): ByteArray {
        val out = mutableListOf<Byte>()
        var index = 0
        while (index < text.length) {
            val first = text[index]
            val codePoint: Int =
                when {
                    first.isHighSurrogate() &&
                        index + 1 < text.length &&
                        text[index + 1].isLowSurrogate() -> {
                        index++
                        0x10000 + ((first.code - 0xD800) shl 10) + (text[index].code - 0xDC00)
                    }

                    first.isSurrogate() -> {
                        0xFFFD
                    }

                    else -> {
                        first.code
                    }
                }
            when {
                codePoint < 0x80 -> {
                    out.add(codePoint.toByte())
                }

                codePoint < 0x800 -> {
                    out.add((0xC0 or (codePoint shr 6)).toByte())
                    out.add((0x80 or (codePoint and 0x3F)).toByte())
                }

                codePoint < 0x10000 -> {
                    out.add((0xE0 or (codePoint shr 12)).toByte())
                    out.add((0x80 or ((codePoint shr 6) and 0x3F)).toByte())
                    out.add((0x80 or (codePoint and 0x3F)).toByte())
                }

                else -> {
                    out.add((0xF0 or (codePoint shr 18)).toByte())
                    out.add((0x80 or ((codePoint shr 12) and 0x3F)).toByte())
                    out.add((0x80 or ((codePoint shr 6) and 0x3F)).toByte())
                    out.add((0x80 or (codePoint and 0x3F)).toByte())
                }
            }
            index++
        }
        return ByteArray(out.size) { out[it] }
    }

    /**
     * Short fingerprint for display: first 12 hex characters of the digest.
     */
    public fun shortFingerprint(text: String): String = sha256Hex(text).take(12)
}

/**
 * Canonical serialization and fingerprinting of generation bundles.
 *
 * Two bundles are byte identical when their canonical forms are equal: same
 * targets in canonical order, same file paths in backend order, same
 * content, same diagnostics and losses. The canonical form length-prefixes
 * every field so field boundaries can never blur together.
 */
public object MtBundleFingerprints {
    /**
     * Canonical text form of [bundle].
     */
    public fun canonicalForm(bundle: MtMultiTargetResult): String {
        val builder = StringBuilder()
        field(builder, "document", bundle.document.name)
        field(builder, "documentId", bundle.document.id.value)
        for (outcome in bundle.outcomes) {
            field(builder, "target", outcome.target.slug)
            when (outcome) {
                is MtTargetOutcome.Completed -> {
                    field(builder, "status", "completed")
                    for (file in outcome.files) {
                        field(builder, "path", file.path)
                        field(builder, "content", file.content)
                    }
                    for (diagnostic in outcome.diagnostics) {
                        field(
                            builder,
                            "diagnostic",
                            diagnostic.code + "|" + diagnostic.severity + "|" +
                                diagnostic.message + "|" + (diagnostic.nodeId?.value ?: ""),
                        )
                    }
                    for (loss in outcome.losses) {
                        field(builder, "loss", loss)
                    }
                }

                is MtTargetOutcome.Failed -> {
                    field(builder, "status", "failed")
                    field(builder, "error", outcome.errorType + "|" + outcome.errorMessage)
                }
            }
        }
        return builder.toString()
    }

    private fun field(
        builder: StringBuilder,
        name: String,
        value: String,
    ) {
        builder
            .append(name)
            .append('[')
            .append(value.length)
            .append("]=")
            .append(value)
            .append('\n')
    }

    /**
     * SHA-256 fingerprint of the whole bundle.
     */
    public fun fingerprint(bundle: MtMultiTargetResult): String = MtFingerprints.sha256Hex(canonicalForm(bundle))

    /**
     * Per target fingerprints, in canonical target order.
     */
    public fun targetFingerprints(bundle: MtMultiTargetResult): Map<MtTarget, String> {
        val out = linkedMapOf<MtTarget, String>()
        for (outcome in bundle.outcomes) {
            val single = MtMultiTargetResult(bundle.document, listOf(outcome))
            out[outcome.target] = fingerprint(single)
        }
        return out
    }

    /**
     * True when two bundles are byte identical.
     */
    public fun identical(
        first: MtMultiTargetResult,
        second: MtMultiTargetResult,
    ): Boolean = canonicalForm(first) == canonicalForm(second)
}

/**
 * First difference found between two generation bundles.
 */
public data class MtBundleDifference(
    val target: MtTarget?,
    val path: String?,
    val description: String,
    val firstExcerpt: String,
    val secondExcerpt: String,
)

/**
 * Result of generating the same document several times and comparing.
 */
public data class MtDeterminismReport(
    val documentName: String,
    val runs: Int,
    val fingerprints: List<String>,
    val targetFingerprints: Map<MtTarget, List<String>>,
    val difference: MtBundleDifference?,
) {
    /**
     * True when every run produced a byte identical bundle.
     */
    val isDeterministic: Boolean
        get() = difference == null && fingerprints.distinct().size <= 1

    /**
     * Targets whose output changed between runs.
     */
    val unstableTargets: List<MtTarget>
        get() = targetFingerprints.filterValues { it.distinct().size > 1 }.keys.toList()

    /**
     * Deterministic one line summary.
     */
    public fun summaryLine(): String =
        "document=" + documentName + " runs=" + runs +
            " deterministic=" + isDeterministic +
            " fingerprint=" + (fingerprints.firstOrNull()?.take(12) ?: "none") +
            if (unstableTargets.isEmpty()) {
                ""
            } else {
                " unstable=" + unstableTargets.joinToString(",") { it.slug }
            }
}

/**
 * Verifies that generation is a pure function of document and registry.
 */
public object MtDeterminism {
    /**
     * Generates [document] [runs] times through [registry] and compares the
     * bundles byte for byte. At least two runs are required; the default of
     * three catches alternating state that a pair of runs can miss.
     */
    public fun verify(
        registry: MtBackendRegistry,
        document: MtDocument,
        options: MtMultiTargetOptions = MtMultiTargetOptions.ALL,
        runs: Int = 3,
    ): MtDeterminismReport {
        require(runs >= 2) { "Determinism verification needs at least two runs." }
        val bundles =
            (1..runs).map {
                MtMultiTargetGenerator.generate(registry, document, options)
            }
        return compare(bundles)
    }

    /**
     * Compares already generated [bundles] of the same document.
     */
    public fun compare(bundles: List<MtMultiTargetResult>): MtDeterminismReport {
        require(bundles.isNotEmpty()) { "At least one bundle is required." }
        val fingerprints = bundles.map { MtBundleFingerprints.fingerprint(it) }
        val perTarget = linkedMapOf<MtTarget, MutableList<String>>()
        for (bundle in bundles) {
            for ((target, fingerprint) in MtBundleFingerprints.targetFingerprints(bundle)) {
                perTarget.getOrPut(target) { mutableListOf() }.add(fingerprint)
            }
        }
        var difference: MtBundleDifference? = null
        if (fingerprints.distinct().size > 1) {
            val first = bundles.first()
            val differing = bundles.first { MtBundleFingerprints.fingerprint(it) != fingerprints.first() }
            difference = firstDifference(first, differing)
        }
        return MtDeterminismReport(
            documentName = bundles.first().document.name,
            runs = bundles.size,
            fingerprints = fingerprints,
            targetFingerprints = perTarget.mapValues { it.value.toList() },
            difference = difference,
        )
    }

    /**
     * Locates the first difference between two bundles, down to the first
     * differing line of the first differing file. Null when identical.
     */
    public fun firstDifference(
        first: MtMultiTargetResult,
        second: MtMultiTargetResult,
    ): MtBundleDifference? {
        if (MtBundleFingerprints.identical(first, second)) return null
        if (first.targets != second.targets) {
            return MtBundleDifference(
                target = null,
                path = null,
                description = "Target sets differ.",
                firstExcerpt = first.targets.joinToString(",") { it.slug },
                secondExcerpt = second.targets.joinToString(",") { it.slug },
            )
        }
        for (target in first.targets) {
            val firstOutcome = first.outcome(target)!!
            val secondOutcome = second.outcome(target)!!
            val firstFiles = firstOutcome.files
            val secondFiles = secondOutcome.files
            if (firstFiles.map { it.path } != secondFiles.map { it.path }) {
                return MtBundleDifference(
                    target = target,
                    path = null,
                    description = "File lists differ for target '" + target.slug + "'.",
                    firstExcerpt = firstFiles.joinToString(",") { it.path },
                    secondExcerpt = secondFiles.joinToString(",") { it.path },
                )
            }
            for (index in firstFiles.indices) {
                val firstFile = firstFiles[index]
                val secondFile = secondFiles[index]
                if (firstFile.content != secondFile.content) {
                    val firstLines = firstFile.content.split('\n')
                    val secondLines = secondFile.content.split('\n')
                    var line = 0
                    while (line < firstLines.size &&
                        line < secondLines.size &&
                        firstLines[line] == secondLines[line]
                    ) {
                        line++
                    }
                    return MtBundleDifference(
                        target = target,
                        path = firstFile.path,
                        description =
                            "Content differs at line " + (line + 1) +
                                " of '" + firstFile.path + "'.",
                        firstExcerpt = firstLines.getOrNull(line) ?: "<missing line>",
                        secondExcerpt = secondLines.getOrNull(line) ?: "<missing line>",
                    )
                }
            }
            if (firstOutcome.diagnostics != secondOutcome.diagnostics) {
                return MtBundleDifference(
                    target = target,
                    path = null,
                    description = "Diagnostics differ for target '" + target.slug + "'.",
                    firstExcerpt = firstOutcome.diagnostics.joinToString(";") { it.code },
                    secondExcerpt = secondOutcome.diagnostics.joinToString(";") { it.code },
                )
            }
            if (firstOutcome.losses != secondOutcome.losses) {
                return MtBundleDifference(
                    target = target,
                    path = null,
                    description = "Losses differ for target '" + target.slug + "'.",
                    firstExcerpt = firstOutcome.losses.joinToString(";"),
                    secondExcerpt = secondOutcome.losses.joinToString(";"),
                )
            }
        }
        return MtBundleDifference(
            target = null,
            path = null,
            description = "Bundles differ outside files, diagnostics and losses.",
            firstExcerpt = first.summaryLine(),
            secondExcerpt = second.summaryLine(),
        )
    }
}
