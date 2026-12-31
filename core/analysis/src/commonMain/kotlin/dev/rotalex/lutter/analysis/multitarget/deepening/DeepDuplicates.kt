package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max
import kotlin.math.min

/**
 * Canonical serialization and structural hashing of subtrees.
 *
 * Canonical form sorts properties by name and ignores node identifiers and
 * slots optionally, so two copies of the same visual block hash identically
 * even after an editor renumbered their identifiers. The hash is a Merkle
 * combination: a parent hash mixes child hashes in order, which makes
 * duplicate detection a single bottom-up pass.
 */
public object DeepStructuralHash {
    private const val FNV_OFFSET: Long = -3750763034362895579L
    private const val FNV_PRIME: Long = 1099511628211L

    /**
     * FNV-1a 64-bit hash of a string, stable across platforms and runs.
     */
    public fun fnv1a(text: String): Long {
        var hash = FNV_OFFSET
        for (ch in text) {
            hash = hash xor ch.code.toLong()
            hash *= FNV_PRIME
        }
        return hash
    }

    /**
     * Mixes one more value into a running hash with avalanche finalization.
     */
    public fun mix(
        hash: Long,
        value: Long,
    ): Long {
        var result = hash xor (value + -7046029254386353131L + (hash shl 6) + (hash ushr 2))
        result = result xor (result ushr 33)
        result *= -49064778989728563L
        result = result xor (result ushr 29)
        return result
    }

    /**
     * Canonical text of a value: type-tagged, maps sorted by key.
     */
    public fun canonicalValue(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                "t:" + escape(value.value)
            }

            is MtValue.Number -> {
                "n:" + canonicalNumber(value.value)
            }

            is MtValue.Bool -> {
                "b:" + value.value
            }

            is MtValue.Color -> {
                "c:" + value.argb.toString(16)
            }

            is MtValue.TokenRef -> {
                "k:" + value.name
            }

            is MtValue.Binding -> {
                "d:" + value.path
            }

            is MtValue.ListValue -> {
                value.items.joinToString(",", "l:[", "]") { canonicalValue(it) }
            }

            is MtValue.MapValue -> {
                value.entries.entries
                    .sortedBy { it.key }
                    .joinToString(",", "m:{", "}") { it.key + "=" + canonicalValue(it.value) }
            }

            MtValue.Null -> {
                "null"
            }
        }

    /**
     * Canonical number text: integral doubles print without a fraction so
     * 16 and 16.0, which editors produce interchangeably, hash the same.
     */
    public fun canonicalNumber(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "Inf" else "-Inf"
        val asLong = value.toLong()
        return if (asLong.toDouble() == value) asLong.toString() else value.toString()
    }

    private fun escape(raw: String): String {
        val builder = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '\\' -> builder.append("\\\\")
                ',' -> builder.append("\\,")
                '(' -> builder.append("\\(")
                ')' -> builder.append("\\)")
                '=' -> builder.append("\\=")
                '\n' -> builder.append("\\n")
                else -> builder.append(ch)
            }
        }
        return builder.toString()
    }

    /**
     * Canonical text of a subtree. Identifiers are excluded; [includeSlots]
     * controls whether slot assignment distinguishes otherwise equal trees.
     */
    public fun canonical(
        node: MtNode,
        includeSlots: Boolean = false,
    ): String {
        val builder = StringBuilder()
        appendCanonical(node, includeSlots, builder)
        return builder.toString()
    }

    private fun appendCanonical(
        node: MtNode,
        includeSlots: Boolean,
        builder: StringBuilder,
    ) {
        builder.append(node.kind)
        if (includeSlots && node.slot != null) {
            builder.append('@').append(node.slot)
        }
        val sortedProps = node.props.sortedBy { it.name }
        if (sortedProps.isNotEmpty()) {
            builder.append('(')
            sortedProps.forEachIndexed { index, prop ->
                if (index > 0) builder.append(',')
                builder.append(prop.name).append('=').append(canonicalValue(prop.value))
            }
            builder.append(')')
        }
        if (node.children.isNotEmpty()) {
            builder.append('[')
            node.children.forEachIndexed { index, child ->
                if (index > 0) builder.append(',')
                appendCanonical(child, includeSlots, builder)
            }
            builder.append(']')
        }
    }

    /**
     * Shape-only canonical text: kinds and structure, no property values.
     *
     * Shape equality finds blocks that differ only in content, the usual
     * candidates for parameterization into a component.
     */
    public fun canonicalShape(node: MtNode): String {
        val builder = StringBuilder()
        appendShape(node, builder)
        return builder.toString()
    }

    private fun appendShape(
        node: MtNode,
        builder: StringBuilder,
    ) {
        builder.append(node.kind)
        val propNames = node.props.map { it.name }.sorted()
        if (propNames.isNotEmpty()) {
            builder.append('(').append(propNames.joinToString(",")).append(')')
        }
        if (node.children.isNotEmpty()) {
            builder.append('[')
            node.children.forEachIndexed { index, child ->
                if (index > 0) builder.append(',')
                appendShape(child, builder)
            }
            builder.append(']')
        }
    }

    /**
     * Merkle hash of a subtree, computed bottom-up without building strings.
     */
    public fun merkleHash(
        node: MtNode,
        includeSlots: Boolean = false,
    ): Long {
        var hash = fnv1a(node.kind)
        if (includeSlots) {
            hash = mix(hash, fnv1a(node.slot ?: ""))
        }
        for (prop in node.props.sortedBy { it.name }) {
            hash = mix(hash, fnv1a(prop.name))
            hash = mix(hash, fnv1a(canonicalValue(prop.value)))
        }
        hash = mix(hash, node.children.size.toLong())
        for (child in node.children) {
            hash = mix(hash, merkleHash(child, includeSlots))
        }
        return hash
    }

    /**
     * Shape hash: structure and property names, ignoring values.
     */
    public fun shapeHash(node: MtNode): Long {
        var hash = fnv1a(node.kind)
        for (name in node.props.map { it.name }.sorted()) {
            hash = mix(hash, fnv1a(name))
        }
        hash = mix(hash, node.children.size.toLong())
        for (child in node.children) {
            hash = mix(hash, shapeHash(child))
        }
        return hash
    }

    /**
     * Hex rendering of a hash, zero padded to sixteen digits.
     */
    public fun hex(hash: Long): String {
        val raw = hash.toULong().toString(16)
        return raw.padStart(16, '0')
    }
}

/**
 * A group of structurally identical subtrees.
 */
public data class DeepDuplicateGroup(
    val hash: Long,
    val occurrences: List<DeepNodeEntry>,
    val subtreeNodes: Int,
    val shapeOnly: Boolean,
) {
    /**
     * Nodes saved if every occurrence after the first became an instance.
     */
    val potentialSaving: Int
        get() = max(0, (occurrences.size - 1) * (subtreeNodes - 1))

    /**
     * Kind of the duplicated subtree root.
     */
    val rootKind: String get() = occurrences.first().node.kind

    /**
     * Finding form of this group.
     */
    public fun toFinding(): DeepFinding =
        DeepFinding(
            ruleId = if (shapeOnly) "duplicate-shape" else "duplicate-subtree",
            category = DeepCategory.DUPLICATION,
            severity =
                when {
                    potentialSaving >= 40 -> DeepSeverity.WARNING
                    shapeOnly -> DeepSeverity.INFO
                    else -> DeepSeverity.INFO
                },
            message =
                occurrences.size.toString() + " copies of a " + subtreeNodes +
                    "-node " + rootKind + " subtree" +
                    if (shapeOnly) " with the same shape" else "",
            nodeId = occurrences.first().node.id,
            screenId = occurrences.first().screenId,
            componentId = occurrences.first().componentId,
            path = occurrences.first().path,
            evidence =
                mapOf(
                    "hash" to DeepStructuralHash.hex(hash),
                    "occurrences" to occurrences.size.toString(),
                    "subtreeNodes" to subtreeNodes.toString(),
                    "potentialSaving" to potentialSaving.toString(),
                    "locations" to occurrences.joinToString(";") { it.ownerKey + ":" + it.path },
                ),
            remediation =
                "Extract the subtree into a component and instantiate it " +
                    (occurrences.size) + " times.",
            score = min(95.0, potentialSaving * 2.0 + occurrences.size * 3.0),
        )
}

/**
 * Duplicate and near-duplicate subtree detection.
 */
public object DeepDuplicates {
    /**
     * Groups of identical subtrees with at least [minSubtreeNodes] nodes.
     *
     * Groups fully contained inside a larger reported group are suppressed:
     * if two cards are identical, their identical titles are not separate
     * news. Containment is decided by occurrence paths.
     */
    public fun exactGroups(
        index: DeepIrIndex,
        minSubtreeNodes: Int = 3,
        minOccurrences: Int = 2,
    ): List<DeepDuplicateGroup> {
        val byHash = mutableMapOf<Long, MutableList<DeepNodeEntry>>()
        for (entry in index.entries) {
            if (index.subtreeSize(entry) < minSubtreeNodes) continue
            val hash = DeepStructuralHash.merkleHash(entry.node)
            byHash.getOrPut(hash) { mutableListOf() }.add(entry)
        }
        val groups =
            byHash.entries
                .filter { it.value.size >= minOccurrences }
                .map { (hash, occurrences) ->
                    DeepDuplicateGroup(
                        hash = hash,
                        occurrences = occurrences,
                        subtreeNodes = index.subtreeSize(occurrences.first()),
                        shapeOnly = false,
                    )
                }.sortedByDescending { it.subtreeNodes }
        return suppressContained(groups)
    }

    /**
     * Groups of same-shape subtrees whose values differ.
     *
     * Exact duplicates are excluded so the two reports do not overlap.
     */
    public fun shapeGroups(
        index: DeepIrIndex,
        minSubtreeNodes: Int = 4,
        minOccurrences: Int = 2,
    ): List<DeepDuplicateGroup> {
        val exactHashes =
            exactGroups(index, minSubtreeNodes, minOccurrences)
                .map { it.hash }
                .toSet()
        val byShape = mutableMapOf<Long, MutableList<DeepNodeEntry>>()
        for (entry in index.entries) {
            if (index.subtreeSize(entry) < minSubtreeNodes) continue
            if (DeepStructuralHash.merkleHash(entry.node) in exactHashes) continue
            val hash = DeepStructuralHash.shapeHash(entry.node)
            byShape.getOrPut(hash) { mutableListOf() }.add(entry)
        }
        val groups =
            byShape.entries
                .filter { entry ->
                    entry.value.size >= minOccurrences &&
                        entry.value
                            .map { DeepStructuralHash.merkleHash(it.node) }
                            .distinct()
                            .size > 1
                }.map { (hash, occurrences) ->
                    DeepDuplicateGroup(
                        hash = hash,
                        occurrences = occurrences,
                        subtreeNodes = index.subtreeSize(occurrences.first()),
                        shapeOnly = true,
                    )
                }.sortedByDescending { it.subtreeNodes }
        return suppressContained(groups)
    }

    private fun suppressContained(groups: List<DeepDuplicateGroup>): List<DeepDuplicateGroup> {
        val kept = mutableListOf<DeepDuplicateGroup>()
        val keptPaths = mutableListOf<String>()
        for (group in groups) {
            val paths = group.occurrences.map { it.ownerKey + "|" + it.idPath }
            val allContained =
                paths.all { path ->
                    keptPaths.any { keptPath -> path.startsWith(keptPath + "/") }
                }
            if (!allContained) {
                kept.add(group)
                keptPaths.addAll(paths)
            }
        }
        return kept.sortedByDescending { it.potentialSaving }
    }

    /**
     * Shingle set of a subtree: hashes of every root-to-node kind path of
     * length up to [shingleDepth], the unit of near-duplicate similarity.
     */
    public fun shingles(
        root: MtNode,
        shingleDepth: Int = 3,
    ): Set<Long> {
        val result = mutableSetOf<Long>()

        fun walk(
            node: MtNode,
            trail: List<String>,
        ) {
            val nextTrail = (trail + node.kind).takeLast(max(1, shingleDepth))
            result.add(DeepStructuralHash.fnv1a(nextTrail.joinToString(">")))
            for (prop in node.props) {
                result.add(DeepStructuralHash.fnv1a(node.kind + "." + prop.name))
            }
            node.children.forEach { walk(it, nextTrail) }
        }
        walk(root, emptyList())
        return result
    }

    /**
     * Jaccard similarity of two subtrees by shingle sets, zero to one.
     */
    public fun similarity(
        first: MtNode,
        second: MtNode,
    ): Double {
        val firstShingles = shingles(first)
        val secondShingles = shingles(second)
        if (firstShingles.isEmpty() && secondShingles.isEmpty()) return 1.0
        val union = firstShingles union secondShingles
        if (union.isEmpty()) return 0.0
        val intersection = firstShingles intersect secondShingles
        return intersection.size.toDouble() / union.size.toDouble()
    }

    /**
     * Pairs of screen roots whose similarity exceeds [threshold].
     *
     * Screens are compared rather than every subtree pair to keep the
     * quadratic step bounded by screen count, not node count.
     */
    public fun similarScreens(
        index: DeepIrIndex,
        threshold: Double = 0.8,
    ): List<Triple<String, String, Double>> {
        val screens = index.document.screens
        val result = mutableListOf<Triple<String, String, Double>>()
        for (i in screens.indices) {
            for (j in i + 1 until screens.size) {
                val score = similarity(screens[i].root, screens[j].root)
                if (score >= threshold) {
                    result.add(Triple(screens[i].name, screens[j].name, score))
                }
            }
        }
        return result.sortedByDescending { it.third }
    }

    /**
     * Repeated sibling subtrees under one parent, a sign a Repeat was
     * unrolled by hand and will drift apart.
     */
    public fun repeatedSiblings(
        index: DeepIrIndex,
        minRun: Int = 3,
    ): List<DeepFinding> {
        val findings = mutableListOf<DeepFinding>()
        for (entry in index.entries) {
            val children = entry.node.children
            if (children.size < minRun) continue
            val shapeCounts =
                children
                    .groupingBy { DeepStructuralHash.shapeHash(it) }
                    .eachCount()
            val worst = shapeCounts.values.maxOrNull() ?: 0
            if (worst >= minRun) {
                val repeatedKind =
                    children
                        .groupBy { DeepStructuralHash.shapeHash(it) }
                        .maxByOrNull { it.value.size }
                        ?.value
                        ?.first()
                        ?.kind ?: ""
                findings.add(
                    DeepFinding(
                        ruleId = "repeated-siblings",
                        category = DeepCategory.DUPLICATION,
                        severity = DeepSeverity.INFO,
                        message =
                            worst.toString() + " same-shape " + repeatedKind +
                                " siblings under " + entry.node.kind,
                        nodeId = entry.node.id,
                        screenId = entry.screenId,
                        componentId = entry.componentId,
                        path = entry.path,
                        evidence =
                            mapOf(
                                "runLength" to worst.toString(),
                                "childKind" to repeatedKind,
                            ),
                        remediation =
                            "Replace the repeated siblings with a Repeat " +
                                "bound to the item list.",
                        score = min(80.0, worst * 10.0),
                    ),
                )
            }
        }
        return findings
    }

    /**
     * Total nodes removable by extracting every exact duplicate group.
     */
    public fun totalPotentialSaving(index: DeepIrIndex): Int = exactGroups(index).sumOf { it.potentialSaving }

    /**
     * Duplication ratio: savable nodes over total nodes, zero to one.
     */
    public fun duplicationRatio(index: DeepIrIndex): Double {
        if (index.nodeCount == 0) return 0.0
        return totalPotentialSaving(index).toDouble() / index.nodeCount.toDouble()
    }

    /**
     * Findings for exact groups, shape groups and repeated siblings.
     */
    public fun analyze(
        index: DeepIrIndex,
        includeShapes: Boolean = true,
    ): DeepReport {
        val findings = mutableListOf<DeepFinding>()
        findings.addAll(exactGroups(index).map { it.toFinding() })
        if (includeShapes) {
            findings.addAll(shapeGroups(index).map { it.toFinding() })
        }
        findings.addAll(repeatedSiblings(index))
        for ((first, second, score) in similarScreens(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "similar-screens",
                    category = DeepCategory.DUPLICATION,
                    severity = DeepSeverity.INFO,
                    message =
                        "Screens " + first + " and " + second + " are " +
                            (score * 100).toInt() + "% structurally similar",
                    path = first + "~" + second,
                    evidence = mapOf("similarity" to formatOneDecimal(score)),
                    remediation = "Consider one parameterized screen for both flows.",
                    score = score * 60.0,
                ),
            )
        }
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = index.document.screens.size,
        )
    }
}

/**
 * Extraction candidate: a duplicate group plus the parameters it would need.
 *
 * Properties that differ between shape-equal occurrences become component
 * parameters; properties identical everywhere stay baked into the component.
 */
public data class DeepExtractionCandidate(
    val group: DeepDuplicateGroup,
    val varyingProperties: List<String>,
    val constantProperties: List<String>,
) {
    /**
     * Suggested component name derived from the root kind and first text.
     */
    val suggestedName: String
        get() {
            val firstText =
                DeepTreeTransforms
                    .preorder(group.occurrences.first().node)
                    .firstNotNullOfOrNull { node ->
                        node.textProp("text").ifEmpty { null }
                            ?: node.textProp("label").ifEmpty { null }
                    }
            val base = group.rootKind
            return if (firstText == null) {
                base + "Block"
            } else {
                base +
                    firstText
                        .split(" ", "-", "_")
                        .filter { it.isNotEmpty() }
                        .take(2)
                        .joinToString("") { word ->
                            word.replaceFirstChar { it.uppercase() }
                        }
            }
        }
}

/**
 * Builds extraction candidates from shape groups by diffing property values
 * positionally across occurrences.
 */
public object DeepExtraction {
    /**
     * Candidates for every shape group in the document.
     */
    public fun candidates(index: DeepIrIndex): List<DeepExtractionCandidate> =
        DeepDuplicates.shapeGroups(index).map { group -> candidateFor(group) }

    /**
     * Candidate for one group; exact groups yield no varying properties.
     */
    public fun candidateFor(group: DeepDuplicateGroup): DeepExtractionCandidate {
        val occurrenceNodes =
            group.occurrences.map {
                DeepTreeTransforms.preorder(it.node)
            }
        val varying = sortedSetOf<String>()
        val constant = sortedSetOf<String>()
        val width = occurrenceNodes.minOfOrNull { it.size } ?: 0
        for (position in 0 until width) {
            val propNames =
                occurrenceNodes
                    .flatMap { nodes -> nodes[position].props.map { it.name } }
                    .toSet()
            for (name in propNames) {
                val values =
                    occurrenceNodes
                        .map { nodes ->
                            nodes[position].prop(name)?.let {
                                DeepStructuralHash.canonicalValue(it)
                            } ?: "<absent>"
                        }.toSet()
                val qualified = occurrenceNodes.first()[position].kind + "." + name
                if (values.size > 1) {
                    varying.add(qualified)
                } else {
                    constant.add(qualified)
                }
            }
        }
        return DeepExtractionCandidate(
            group = group,
            varyingProperties = varying.toList(),
            constantProperties = constant.toList(),
        )
    }
}
