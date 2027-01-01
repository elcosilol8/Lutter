package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.depth
import dev.rotalex.lutter.model.multitarget.typeName

/**
 * Text analysis for copy quality, localization readiness and truncation.
 */
public object DeepTextAnalysis {
    /**
     * Words of a text, split on non-letter boundaries.
     */
    public fun words(text: String): List<String> = text.split(Regex("[^\\p{L}\\p{N}']+")).filter { it.isNotEmpty() }

    /**
     * Sentences of a text.
     */
    public fun sentences(text: String): List<String> =
        text.split(Regex("[.!?]+\\s*")).map { it.trim() }.filter { it.isNotEmpty() }

    /**
     * Rough syllable count for readability estimates.
     */
    public fun syllables(word: String): Int {
        val cleaned = word.lowercase().filter { it.isLetter() }
        if (cleaned.isEmpty()) return 0
        var count = 0
        var previousVowel = false
        for (ch in cleaned) {
            val vowel = ch in "aeiouy"
            if (vowel && !previousVowel) count++
            previousVowel = vowel
        }
        if (cleaned.endsWith("e") && count > 1) count--
        return maxOf(1, count)
    }

    /**
     * Flesch reading ease estimate, higher is easier.
     */
    public fun readingEase(text: String): Double {
        val wordList = words(text)
        val sentenceList = sentences(text)
        if (wordList.isEmpty() || sentenceList.isEmpty()) return 0.0
        val syllableCount = wordList.sumOf { syllables(it) }
        return 206.835 - 1.015 * (wordList.size.toDouble() / sentenceList.size) -
            84.6 * (syllableCount.toDouble() / wordList.size)
    }

    /**
     * Estimated reading time in seconds at 200 words per minute.
     */
    public fun readingSeconds(text: String): Double = words(text).size / 200.0 * 60.0

    /**
     * True when text is likely to expand badly in translation, short strings expand most.
     */
    public fun expansionRisk(text: String): Double =
        when {
            text.length <= 5 -> 2.0
            text.length <= 10 -> 1.6
            text.length <= 20 -> 1.35
            text.length <= 40 -> 1.2
            else -> 1.1
        }

    /**
     * Predicted width after translation expansion at a font size.
     */
    public fun expandedWidth(
        text: String,
        fontSize: Double = 14.0,
    ): Double = text.length * fontSize * 0.52 * expansionRisk(text)

    /**
     * Truncates text to a character budget on a word boundary with an ellipsis.
     */
    public fun truncate(
        text: String,
        maxChars: Int,
    ): String {
        if (text.length <= maxChars) return text
        if (maxChars <= 1) return "…"
        val cut = text.substring(0, maxChars - 1)
        val lastSpace = cut.lastIndexOf(' ')
        return (if (lastSpace > maxChars / 2) cut.substring(0, lastSpace) else cut).trimEnd() + "…"
    }

    /**
     * Plural category for a count in English-like rules.
     */
    public fun pluralCategory(count: Int): String =
        when {
            count == 0 -> "zero"
            count == 1 -> "one"
            else -> "other"
        }

    /**
     * Formats a count with a noun, pluralizing naively.
     */
    public fun counted(
        count: Int,
        singular: String,
        plural: String = singular + "s",
    ): String = count.toString() + " " + if (count == 1) singular else plural

    /**
     * True when text contains hardcoded numbers that should be formatted values.
     */
    public fun hasHardcodedNumber(text: String): Boolean =
        text.any { it.isDigit() } && !text.contains("{") && !text.contains("\$")

    /**
     * Strings that look like untranslated keys, such as home.title.
     */
    public fun looksLikeKey(text: String): Boolean =
        Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+\$").matches(text.trim())

    /**
     * All user-visible strings in a document with their node ids.
     */
    public fun visibleStrings(document: MtDocument): List<Pair<MtId, String>> {
        val props = setOf("text", "label", "title", "placeholder", "contentDescription", "subtitle")
        return DeepTree.documentContexts(document).flatMap { ctx ->
            ctx.node.props
                .filter { it.name in props }
                .mapNotNull { prop -> (prop.value as? MtValue.Text)?.value?.let { ctx.node.id to it } }
        }
    }

    /**
     * Duplicate visible strings with their occurrence counts.
     */
    public fun duplicateStrings(document: MtDocument): Map<String, Int> =
        visibleStrings(document)
            .map { it.second }
            .groupingBy { it }
            .eachCount()
            .filter { it.value > 1 }

    /**
     * Total word count of visible copy.
     */
    public fun totalWords(document: MtDocument): Int = visibleStrings(document).sumOf { words(it.second).size }

    /**
     * Longest visible string in the document.
     */
    public fun longestString(document: MtDocument): String? =
        visibleStrings(document).maxByOrNull { it.second.length }?.second

    /**
     * Strings whose predicted translated width exceeds a budget.
     */
    public fun overflowRiskStrings(
        document: MtDocument,
        widthBudget: Double = 320.0,
    ): List<String> =
        visibleStrings(document)
            .map { it.second }
            .distinct()
            .filter { expandedWidth(it) > widthBudget }

    /**
     * Title-cases a label while keeping small words lowercase.
     */
    public fun titleCase(text: String): String {
        val small = setOf("a", "an", "the", "and", "or", "of", "to", "for")
        return text
            .split(" ")
            .mapIndexed { index, word ->
                val lower = word.lowercase()
                if (index > 0 && lower in small) {
                    lower
                } else {
                    lower.replaceFirstChar { it.uppercase() }
                }
            }.joinToString(" ")
    }

    /**
     * Sentence-cases a label.
     */
    public fun sentenceCase(text: String): String = text.lowercase().replaceFirstChar { it.uppercase() }

    /**
     * Converts camelCase or kebab-case identifiers to readable labels.
     */
    public fun humanize(identifier: String): String {
        val spaced =
            identifier
                .replace('-', ' ')
                .replace('_', ' ')
                .replace(Regex("([a-z])([A-Z])"), "\$1 \$2")
        return sentenceCase(spaced.trim())
    }
}

/**
 * Inverted index over document text with BM25 ranking.
 */
public class DeepSearchIndex(
    document: MtDocument,
) {
    private data class IndexedNode(
        val id: MtId,
        val kind: String,
        val terms: Map<String, Int>,
        val length: Int,
    )

    private val nodes: List<IndexedNode>
    private val documentFrequency: Map<String, Int>
    private val averageLength: Double

    init {
        val props = setOf("text", "label", "title", "placeholder", "contentDescription", "subtitle", "name")
        nodes =
            DeepTree
                .documentContexts(document)
                .map { ctx ->
                    val text =
                        ctx.node.props
                            .filter { it.name in props }
                            .mapNotNull { (it.value as? MtValue.Text)?.value }
                            .joinToString(" ") + " " + ctx.node.kind + " " +
                            ctx.node.id.value
                                .replace('-', ' ')
                    val terms = DeepTextAnalysis.words(text.lowercase()).groupingBy { it }.eachCount()
                    IndexedNode(ctx.node.id, ctx.node.kind, terms, terms.values.sum())
                }.filter { it.length > 0 }
        val frequencies = mutableMapOf<String, Int>()
        for (node in nodes) {
            for (term in node.terms.keys) frequencies[term] = (frequencies[term] ?: 0) + 1
        }
        documentFrequency = frequencies
        averageLength = if (nodes.isEmpty()) 0.0 else nodes.sumOf { it.length }.toDouble() / nodes.size
    }

    /**
     * Number of indexed nodes.
     */
    public val size: Int get() = nodes.size

    /**
     * Vocabulary size.
     */
    public val vocabularySize: Int get() = documentFrequency.size

    /**
     * BM25 ranked search returning node ids with scores.
     */
    public fun search(
        query: String,
        limit: Int = 10,
    ): List<Pair<MtId, Double>> {
        val terms = DeepTextAnalysis.words(query.lowercase()).distinct()
        if (terms.isEmpty() || nodes.isEmpty()) return emptyList()
        val k1 = 1.2
        val b = 0.75
        val total = nodes.size.toDouble()
        val scored =
            nodes.map { node ->
                var score = 0.0
                for (term in terms) {
                    val frequency = node.terms[term] ?: continue
                    val df = documentFrequency[term]?.toDouble() ?: continue
                    val idf = kotlin.math.ln(1 + (total - df + 0.5) / (df + 0.5))
                    val denominator = frequency + k1 * (1 - b + b * node.length / averageLength)
                    score += idf * frequency * (k1 + 1) / denominator
                }
                node.id to score
            }
        return scored.filter { it.second > 0 }.sortedByDescending { it.second }.take(limit)
    }

    /**
     * Terms most characteristic of the document by document frequency.
     */
    public fun topTerms(limit: Int = 10): List<Pair<String, Int>> =
        documentFrequency.entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key to it.value }

    /**
     * Nodes containing every query term.
     */
    public fun searchAll(query: String): List<MtId> {
        val terms = DeepTextAnalysis.words(query.lowercase()).distinct()
        return nodes.filter { node -> terms.all { it in node.terms } }.map { it.id }
    }

    /**
     * Prefix suggestions from the vocabulary.
     */
    public fun suggest(
        prefix: String,
        limit: Int = 5,
    ): List<String> =
        documentFrequency.keys
            .filter { it.startsWith(prefix.lowercase()) }
            .sortedByDescending { documentFrequency[it] }
            .take(limit)
}

/**
 * Document analytics: distributions, percentiles and complexity scores.
 */
public object DeepAnalytics {
    /**
     * Node count per kind.
     */
    public fun kindHistogram(document: MtDocument): Map<String, Int> =
        DeepTree.documentContexts(document).groupingBy { it.node.kind }.eachCount()

    /**
     * Depth distribution of nodes.
     */
    public fun depthHistogram(document: MtDocument): Map<Int, Int> =
        DeepTree.documentContexts(document).groupingBy { it.depth }.eachCount()

    /**
     * Percentile of a numeric sample using nearest rank.
     */
    public fun percentile(
        values: List<Double>,
        percent: Double,
    ): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val rank = kotlin.math.ceil(percent / 100.0 * sorted.size).toInt()
        return sorted[(rank - 1).coerceIn(0, sorted.lastIndex)]
    }

    /**
     * Mean and standard deviation of a sample.
     */
    public fun meanAndStdDev(values: List<Double>): Pair<Double, Double> {
        if (values.isEmpty()) return 0.0 to 0.0
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / values.size
        return mean to kotlin.math.sqrt(variance)
    }

    /**
     * Branching factor statistics over internal nodes.
     */
    public fun branchingStats(document: MtDocument): Pair<Double, Int> {
        val internal =
            DeepTree
                .documentContexts(document)
                .map { it.node }
                .filter { it.children.isNotEmpty() }
        if (internal.isEmpty()) return 0.0 to 0
        return internal.map { it.children.size }.average() to
            internal.maxOf { it.children.size }
    }

    /**
     * Complexity score combining size, depth, branching and prop density.
     */
    public fun complexity(document: MtDocument): Double {
        val contexts = DeepTree.documentContexts(document)
        if (contexts.isEmpty()) return 0.0
        val maxDepth = contexts.maxOf { it.depth }
        val propDensity = contexts.sumOf { it.node.props.size }.toDouble() / contexts.size
        val (_, maxBranching) = branchingStats(document)
        return contexts.size * 1.0 + maxDepth * 5.0 + propDensity * 10.0 + maxBranching * 2.0
    }

    /**
     * Prop usage counts across the document.
     */
    public fun propUsage(document: MtDocument): Map<String, Int> =
        DeepTree
            .documentContexts(document)
            .flatMap { it.node.props.map { prop -> prop.name } }
            .groupingBy { it }
            .eachCount()

    /**
     * Value type distribution across all props.
     */
    public fun valueTypeHistogram(document: MtDocument): Map<String, Int> =
        DeepTree
            .documentContexts(document)
            .flatMap { it.node.props.map { prop -> DeepCheck.typeName(prop.value) } }
            .groupingBy { it }
            .eachCount()

    /**
     * Largest subtrees by node count, root id to size.
     */
    public fun largestSubtrees(
        document: MtDocument,
        limit: Int = 5,
    ): List<Pair<MtId, Int>> =
        DeepTree
            .documentContexts(document)
            .map { it.node.id to DeepTree.size(it.node) }
            .sortedByDescending { it.second }
            .take(limit)

    /**
     * Duplicated subtree shapes with their occurrence counts.
     */
    public fun duplicatedShapes(
        document: MtDocument,
        minSize: Int = 3,
    ): Map<String, Int> =
        DeepTree
            .documentContexts(document)
            .filter { DeepTree.size(it.node) >= minSize }
            .map { DeepCanonical.shapeFingerprint(it.node) }
            .groupingBy { it }
            .eachCount()
            .filter { it.value > 1 }

    /**
     * Entropy of the kind distribution in bits.
     */
    public fun kindEntropy(document: MtDocument): Double {
        val histogram = kindHistogram(document)
        val total = histogram.values.sum().toDouble()
        if (total == 0.0) return 0.0
        return histogram.values.sumOf { count ->
            val p = count / total
            -p * (kotlin.math.ln(p) / kotlin.math.ln(2.0))
        }
    }

    /**
     * Summary report lines for a document.
     */
    public fun report(document: MtDocument): List<String> {
        val contexts = DeepTree.documentContexts(document)
        val (meanBranching, maxBranching) = branchingStats(document)
        return listOf(
            "document: " + document.name + " (schema " + document.schemaVersion + ")",
            "screens: " + document.screens.size + ", components: " + document.components.size +
                ", resources: " + document.resources.size,
            "nodes: " + contexts.size + ", max depth: " + (contexts.maxOfOrNull { it.depth } ?: 0),
            "kinds: " + kindHistogram(document).size + " distinct, entropy " +
                (kindEntropy(document) * 100).toInt() / 100.0 + " bits",
            "branching: mean " + (meanBranching * 100).toInt() / 100.0 + ", max " + maxBranching,
            "complexity: " + (complexity(document) * 10).toInt() / 10.0,
            "fingerprint: " + DeepCanonical.fingerprint(document),
        )
    }
}
