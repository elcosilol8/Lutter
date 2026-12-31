package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One binding read site: which node reads which state path.
 */
public data class DeepBindingRead(
    val entry: DeepNodeEntry,
    val path: String,
    val propName: String,
) {
    /**
     * Root state field of the path.
     */
    val root: String get() = DeepReferences.bindingRoot(path)

    /**
     * Path segments split on dots, brackets kept with their segment.
     */
    val segments: List<String> get() = path.split(".").filter { it.isNotEmpty() }

    /**
     * Depth of the path in segments.
     */
    val depth: Int get() = segments.size
}

/**
 * Binding and state-flow analysis: who reads what, hot paths, deep paths
 * and state fields that are declared by usage but never written, inferred
 * from action properties.
 */
public object DeepBindingAnalysis {
    /**
     * Every binding read in the document.
     */
    public fun reads(index: DeepIrIndex): List<DeepBindingRead> {
        val result = mutableListOf<DeepBindingRead>()
        for (entry in index.entries) {
            for (prop in entry.node.props) {
                collectReads(entry, prop.name, prop.value, result)
            }
        }
        return result
    }

    private fun collectReads(
        entry: DeepNodeEntry,
        propName: String,
        value: MtValue,
        out: MutableList<DeepBindingRead>,
    ) {
        when (value) {
            is MtValue.Binding -> {
                out.add(DeepBindingRead(entry, value.path, propName))
            }

            is MtValue.ListValue -> {
                value.items.forEach { collectReads(entry, propName, it, out) }
            }

            is MtValue.MapValue -> {
                value.entries.values.forEach { collectReads(entry, propName, it, out) }
            }

            else -> {
                Unit
            }
        }
    }

    /**
     * Read counts per binding root, most read first.
     */
    public fun readsByRoot(index: DeepIrIndex): List<Pair<String, Int>> =
        reads(index)
            .groupingBy { it.root }
            .eachCount()
            .entries
            .map { it.key to it.value }
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first },
            )

    /**
     * Read counts per full path, most read first.
     */
    public fun readsByPath(index: DeepIrIndex): List<Pair<String, Int>> =
        reads(index)
            .groupingBy { it.path }
            .eachCount()
            .entries
            .map { it.key to it.value }
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first },
            )

    /**
     * Screens reading a binding root.
     */
    public fun screensReading(
        index: DeepIrIndex,
        root: String,
    ): Set<MtId> =
        reads(index)
            .filter { it.root == root }
            .mapNotNull { it.entry.screenId }
            .toSet()

    /**
     * State fields written by action properties, parsed from action text
     * of the forms `set:field`, `toggle:field` and `increment:field`.
     */
    public fun writtenRoots(index: DeepIrIndex): Set<String> {
        val result = mutableSetOf<String>()
        val prefixes = listOf("set:", "toggle:", "increment:", "decrement:", "append:")
        for (entry in index.entries) {
            for (prop in entry.node.props) {
                val text = (prop.value as? MtValue.Text)?.value ?: continue
                for (prefix in prefixes) {
                    if (text.startsWith(prefix)) {
                        val field =
                            text
                                .removePrefix(prefix)
                                .substringBefore('=')
                                .substringBefore('.')
                                .trim()
                        if (field.isNotEmpty()) result.add(field)
                    }
                }
            }
        }
        return result
    }

    /**
     * Roots read but never written by any action: likely missing wiring,
     * unless the field is supplied from outside the document.
     */
    public fun readNeverWritten(index: DeepIrIndex): List<String> {
        val written = writtenRoots(index)
        return readsByRoot(index).map { it.first }.filter { it !in written }
    }

    /**
     * Roots written but never read: dead state updates.
     */
    public fun writtenNeverRead(index: DeepIrIndex): List<String> {
        val read = readsByRoot(index).map { it.first }.toSet()
        return writtenRoots(index).filter { it !in read }.sorted()
    }

    /**
     * Deepest binding path depth in the document.
     */
    public fun maxPathDepth(index: DeepIrIndex): Int = reads(index).maxOfOrNull { it.depth } ?: 0

    /**
     * Binding reads inside Repeat subtrees: per-item reads multiply with
     * list length and deserve scrutiny.
     */
    public fun readsInsideRepeats(index: DeepIrIndex): List<DeepBindingRead> =
        reads(index).filter { read ->
            read.entry.pathKinds.contains("Repeat")
        }

    /**
     * Findings for hot roots, deep paths and unwired state.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val findings = mutableListOf<DeepFinding>()
        for ((root, count) in readsByRoot(index)) {
            if (count >= 15) {
                findings.add(
                    DeepFinding(
                        ruleId = "binding-hot-root",
                        category = DeepCategory.PERFORMANCE,
                        severity = DeepSeverity.INFO,
                        message =
                            "State field " + root + " is read by " +
                                count + " nodes",
                        path = "state/" + root,
                        evidence =
                            mapOf(
                                "root" to root,
                                "reads" to count.toString(),
                                "screens" to screensReading(index, root).size.toString(),
                            ),
                        remediation =
                            "Split the field so unrelated updates do " +
                                "not recompose every reader.",
                        score = minOf(80.0, count * 3.0),
                    ),
                )
            }
        }
        for (read in reads(index)) {
            if (read.depth >= 5) {
                findings.add(
                    DeepFinding(
                        ruleId = "binding-deep-path",
                        category = DeepCategory.COMPLEXITY,
                        severity = DeepSeverity.INFO,
                        message =
                            "Binding path " + read.path + " is " +
                                read.depth + " segments deep",
                        nodeId = read.entry.node.id,
                        screenId = read.entry.screenId,
                        componentId = read.entry.componentId,
                        path = read.entry.path,
                        evidence = mapOf("binding" to read.path),
                        remediation = "Flatten state or pass a narrower model down.",
                        score = 35.0,
                    ),
                )
            }
        }
        for (root in writtenNeverRead(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "state-written-never-read",
                    category = DeepCategory.DEAD_CODE,
                    severity = DeepSeverity.WARNING,
                    message =
                        "State field " + root +
                            " is written but never read",
                    path = "state/" + root,
                    evidence = mapOf("root" to root),
                    remediation = "Remove the write or bind a node to the field.",
                    score = 55.0,
                ),
            )
        }
        val repeatReads = readsInsideRepeats(index)
        if (repeatReads.size >= 10) {
            findings.add(
                DeepFinding(
                    ruleId = "binding-repeat-fanout",
                    category = DeepCategory.PERFORMANCE,
                    severity = DeepSeverity.INFO,
                    message =
                        repeatReads.size.toString() +
                            " binding reads sit inside Repeat subtrees",
                    path = "state",
                    evidence = mapOf("reads" to repeatReads.size.toString()),
                    remediation = "Hoist invariant reads out of the repeated item.",
                    score = 45.0,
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
 * Text and internationalization analysis over literal strings.
 */
public object DeepTextAnalysis {
    private val placeholderPattern = Regex("\\{[a-zA-Z0-9_.]+\\}")

    /**
     * One literal string occurrence.
     */
    public data class TextOccurrence(
        val entry: DeepNodeEntry,
        val propName: String,
        val text: String,
    )

    /**
     * Every literal text occurrence in text-bearing properties.
     */
    public fun occurrences(index: DeepIrIndex): List<TextOccurrence> {
        val result = mutableListOf<TextOccurrence>()
        for (entry in index.entries) {
            for (prop in entry.node.props) {
                if (prop.name !in setOf("text", "label", "placeholder", "title")) {
                    continue
                }
                val value = prop.value
                if (value is MtValue.Text && value.value.isNotBlank()) {
                    result.add(TextOccurrence(entry, prop.name, value.value))
                }
            }
        }
        return result
    }

    /**
     * Distinct literal strings, sorted.
     */
    public fun distinctStrings(index: DeepIrIndex): List<String> =
        occurrences(index).map { it.text }.distinct().sorted()

    /**
     * Strings repeated at least [minCount] times: resource candidates.
     */
    public fun repeatedStrings(
        index: DeepIrIndex,
        minCount: Int = 3,
    ): List<Pair<String, Int>> =
        occurrences(index)
            .groupingBy { it.text }
            .eachCount()
            .entries
            .filter { it.value >= minCount }
            .map { it.key to it.value }
            .sortedByDescending { it.second }

    /**
     * Strings containing format placeholders such as {name}.
     */
    public fun stringsWithPlaceholders(index: DeepIrIndex): List<TextOccurrence> =
        occurrences(index).filter { placeholderPattern.containsMatchIn(it.text) }

    /**
     * Estimated expansion factor for translation: short strings grow most.
     * Returns the length a translation should budget for.
     */
    public fun translationBudget(text: String): Int {
        val factor =
            when {
                text.length <= 5 -> 2.0
                text.length <= 15 -> 1.6
                text.length <= 40 -> 1.35
                else -> 1.2
            }
        return (text.length * factor).toInt() + 1
    }

    /**
     * Strings likely to overflow after translation: fixed-width parents
     * with text already near the estimated capacity.
     */
    public fun overflowRisks(index: DeepIrIndex): List<TextOccurrence> =
        occurrences(index).filter { occurrence ->
            val width =
                (occurrence.entry.node.prop("width") as? MtValue.Number)
                    ?.value ?: return@filter false
            val fontSize =
                (occurrence.entry.node.prop("fontSize") as? MtValue.Number)
                    ?.value ?: 14.0
            val estimatedChars = width / (fontSize * 0.52)
            translationBudget(occurrence.text) > estimatedChars
        }

    /**
     * Strings with leading or trailing whitespace, a common copy defect.
     */
    public fun whitespaceIssues(index: DeepIrIndex): List<TextOccurrence> =
        occurrences(index).filter { it.text != it.text.trim() }

    /**
     * Strings containing double spaces.
     */
    public fun doubleSpaceIssues(index: DeepIrIndex): List<TextOccurrence> =
        occurrences(index).filter { it.text.contains("  ") }

    /**
     * Sentence-case check: strings starting lowercase where a label is
     * expected. Returns occurrences that look like casing mistakes.
     */
    public fun casingIssues(index: DeepIrIndex): List<TextOccurrence> =
        occurrences(index).filter { occurrence ->
            val first = occurrence.text.firstOrNull { it.isLetter() }
            first != null &&
                first.isLowerCase() &&
                occurrence.propName in setOf("label", "title")
        }

    /**
     * Findings for repeated strings, overflow risks and copy defects.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val findings = mutableListOf<DeepFinding>()
        for ((text, count) in repeatedStrings(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "text-repeated-string",
                    category = DeepCategory.DUPLICATION,
                    severity = DeepSeverity.INFO,
                    message =
                        "String \"" + text.take(40) + "\" appears " +
                            count + " times",
                    path = "strings",
                    evidence =
                        mapOf(
                            "text" to text.take(80),
                            "count" to count.toString(),
                        ),
                    remediation = "Extract the string into a resource.",
                    score = minOf(60.0, count * 8.0),
                ),
            )
        }
        for (occurrence in overflowRisks(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "text-translation-overflow",
                    category = DeepCategory.ACCESSIBILITY,
                    severity = DeepSeverity.WARNING,
                    message =
                        "Text \"" + occurrence.text.take(40) +
                            "\" may overflow after translation",
                    nodeId = occurrence.entry.node.id,
                    screenId = occurrence.entry.screenId,
                    path = occurrence.entry.path,
                    evidence =
                        mapOf(
                            "budget" to translationBudget(occurrence.text).toString(),
                        ),
                    remediation = "Allow the container to grow or shorten the string.",
                    score = 50.0,
                ),
            )
        }
        for (occurrence in whitespaceIssues(index) + doubleSpaceIssues(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "text-whitespace",
                    category = DeepCategory.COMPLEXITY,
                    severity = DeepSeverity.INFO,
                    message =
                        "String has whitespace defects: \"" +
                            occurrence.text.take(40) + "\"",
                    nodeId = occurrence.entry.node.id,
                    screenId = occurrence.entry.screenId,
                    path = occurrence.entry.path,
                    remediation = "Trim and collapse whitespace in copy.",
                    score = 20.0,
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
