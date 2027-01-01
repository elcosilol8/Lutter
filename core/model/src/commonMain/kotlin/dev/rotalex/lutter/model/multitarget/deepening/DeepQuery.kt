package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNodeKinds
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.depth
import dev.rotalex.lutter.model.multitarget.typeName

/**
 * Comparison operator in a query predicate.
 */
public enum class DeepCompareOp { EQ, NEQ, LT, LTE, GT, GTE, CONTAINS, STARTS_WITH, ENDS_WITH, EXISTS, ABSENT, MATCHES }

/**
 * One predicate over a node context.
 */
public sealed interface DeepPredicate {
    /**
     * True when the context satisfies the predicate.
     */
    public fun test(ctx: DeepNodeContext): Boolean

    /**
     * Kind equality, optionally case-insensitive via canonical spelling.
     */
    public data class KindIs(
        val kind: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.node.kind == kind
    }

    /**
     * Kind membership.
     */
    public data class KindIn(
        val kinds: Set<String>,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.node.kind in kinds
    }

    /**
     * Id equality.
     */
    public data class IdIs(
        val id: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.node.id.value == id
    }

    /**
     * Id pattern with star wildcards.
     */
    public data class IdMatches(
        val pattern: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = DeepQueryEngine.wildcardMatch(pattern, ctx.node.id.value)
    }

    /**
     * Property comparison against a literal value.
     */
    public data class PropCompare(
        val name: String,
        val op: DeepCompareOp,
        val value: MtValue?,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean {
            val actual = ctx.node.prop(name)
            return when (op) {
                DeepCompareOp.EXISTS -> {
                    actual != null
                }

                DeepCompareOp.ABSENT -> {
                    actual == null
                }

                DeepCompareOp.EQ -> {
                    actual == value
                }

                DeepCompareOp.NEQ -> {
                    actual != value
                }

                DeepCompareOp.LT, DeepCompareOp.LTE, DeepCompareOp.GT, DeepCompareOp.GTE -> {
                    val a = (actual as? MtValue.Number)?.value ?: return false
                    val b = (value as? MtValue.Number)?.value ?: return false
                    when (op) {
                        DeepCompareOp.LT -> a < b
                        DeepCompareOp.LTE -> a <= b
                        DeepCompareOp.GT -> a > b
                        else -> a >= b
                    }
                }

                DeepCompareOp.CONTAINS, DeepCompareOp.STARTS_WITH, DeepCompareOp.ENDS_WITH, DeepCompareOp.MATCHES -> {
                    val a = (actual as? MtValue.Text)?.value ?: return false
                    val b = (value as? MtValue.Text)?.value ?: return false
                    when (op) {
                        DeepCompareOp.CONTAINS -> a.contains(b, ignoreCase = true)
                        DeepCompareOp.STARTS_WITH -> a.startsWith(b, ignoreCase = true)
                        DeepCompareOp.ENDS_WITH -> a.endsWith(b, ignoreCase = true)
                        else -> DeepQueryEngine.wildcardMatch(b, a)
                    }
                }
            }
        }
    }

    /**
     * Property has a named value type.
     */
    public data class PropTypeIs(
        val name: String,
        val type: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean {
            val value = ctx.node.prop(name) ?: return false
            return DeepCheck.typeName(value) == type
        }
    }

    /**
     * Depth comparison.
     */
    public data class DepthCompare(
        val op: DeepCompareOp,
        val depth: Int,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean =
            when (op) {
                DeepCompareOp.EQ -> ctx.depth == depth
                DeepCompareOp.LT -> ctx.depth < depth
                DeepCompareOp.LTE -> ctx.depth <= depth
                DeepCompareOp.GT -> ctx.depth > depth
                DeepCompareOp.GTE -> ctx.depth >= depth
                else -> ctx.depth != depth
            }
    }

    /**
     * Child count comparison.
     */
    public data class ChildCountCompare(
        val op: DeepCompareOp,
        val count: Int,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean {
            val actual = ctx.node.children.size
            return when (op) {
                DeepCompareOp.EQ -> actual == count
                DeepCompareOp.LT -> actual < count
                DeepCompareOp.LTE -> actual <= count
                DeepCompareOp.GT -> actual > count
                DeepCompareOp.GTE -> actual >= count
                else -> actual != count
            }
        }
    }

    /**
     * Has a descendant of the given kind.
     */
    public data class HasDescendant(
        val kind: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean =
            ctx.node.children.any { child -> DeepTree.preorder(child).any { it.kind == kind } }
    }

    /**
     * Has an ancestor of the given kind.
     */
    public data class HasAncestor(
        val kind: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.hasAncestor(kind)
    }

    /**
     * Has a direct child of the given kind.
     */
    public data class HasChild(
        val kind: String,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.node.children.any { it.kind == kind }
    }

    /**
     * Slot equality, null matches unslotted nodes.
     */
    public data class SlotIs(
        val slot: String?,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.node.slot == slot
    }

    /**
     * Conjunction of predicates.
     */
    public data class And(
        val parts: List<DeepPredicate>,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = parts.all { it.test(ctx) }
    }

    /**
     * Disjunction of predicates.
     */
    public data class Or(
        val parts: List<DeepPredicate>,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = parts.any { it.test(ctx) }
    }

    /**
     * Negation of a predicate.
     */
    public data class Not(
        val inner: DeepPredicate,
    ) : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = !inner.test(ctx)
    }

    /**
     * Matches every node.
     */
    public data object AnyNode : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = true
    }

    /**
     * Leaf nodes only.
     */
    public data object IsLeaf : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.isLeaf
    }

    /**
     * Root nodes only.
     */
    public data object IsRoot : DeepPredicate {
        override fun test(ctx: DeepNodeContext): Boolean = ctx.isRoot
    }
}

/**
 * How a query step relates to the previous step.
 */
public enum class DeepCombinator { DESCENDANT, CHILD, SIBLING, SELF }

/**
 * One step of a parsed selector query.
 */
public data class DeepQueryStep(
    val combinator: DeepCombinator,
    val predicate: DeepPredicate,
)

/**
 * Parsed selector query: a chain of steps.
 */
public data class DeepSelectorQuery(
    val steps: List<DeepQueryStep>,
    val source: String,
) {
    /**
     * Executes the query over a document.
     */
    public fun execute(document: MtDocument): List<DeepNodeContext> = DeepQueryEngine.execute(document, this)
}

/**
 * Parse failure with the offset of the offending character.
 */
public class DeepQueryParseException(
    message: String,
    public val offset: Int,
) : IllegalArgumentException(message + " at offset " + offset)

/**
 * Parser and evaluator for the deep selector query language.
 */
public object DeepQueryEngine {
    /**
     * Parses selectors like Column > Button[label*=Save], Text[fontSize>=16], #submit, .slot-content.
     */
    public fun parse(source: String): DeepSelectorQuery {
        val trimmed = source.trim()
        if (trimmed.isEmpty()) throw DeepQueryParseException("Empty query", 0)
        val steps = mutableListOf<DeepQueryStep>()
        var index = 0
        var combinator = DeepCombinator.DESCENDANT
        while (index < trimmed.length) {
            while (index < trimmed.length && trimmed[index] == ' ') index++
            if (index >= trimmed.length) break
            when (trimmed[index]) {
                '>' -> {
                    combinator = DeepCombinator.CHILD
                    index++
                    continue
                }

                '+' -> {
                    combinator = DeepCombinator.SIBLING
                    index++
                    continue
                }

                ',' -> {
                    throw DeepQueryParseException("Comma unions are not supported", index)
                }
            }
            val start = index
            val predicates = mutableListOf<DeepPredicate>()
            if (trimmed[index] == '*') {
                predicates.add(DeepPredicate.AnyNode)
                index++
            } else if (trimmed[index] == '#') {
                index++
                val idStart = index
                while (index < trimmed.length && (trimmed[index].isLetterOrDigit() || trimmed[index] in "-_*")) index++
                if (index == idStart) throw DeepQueryParseException("Missing id after #", index)
                val pattern = trimmed.substring(idStart, index)
                predicates.add(
                    if (pattern.contains('*')) {
                        DeepPredicate.IdMatches(pattern)
                    } else {
                        DeepPredicate.IdIs(pattern)
                    },
                )
            } else if (trimmed[index].isLetter()) {
                val kindStart = index
                while (index < trimmed.length && trimmed[index].isLetterOrDigit()) index++
                val kind = trimmed.substring(kindStart, index)
                predicates.add(DeepPredicate.KindIs(MtNodeKinds.canonical(kind) ?: kind))
            }
            while (index < trimmed.length && trimmed[index] == '[') {
                val close = trimmed.indexOf(']', index)
                if (close < 0) throw DeepQueryParseException("Unclosed attribute selector", index)
                predicates.add(parseAttribute(trimmed.substring(index + 1, close).trim(), index))
                index = close + 1
            }
            if (index < trimmed.length && trimmed[index] == ':') {
                index++
                val pseudoStart = index
                while (index < trimmed.length && (trimmed[index].isLetter() || trimmed[index] == '-')) index++
                predicates.add(parsePseudo(trimmed.substring(pseudoStart, index), index))
            }
            if (predicates.isEmpty()) throw DeepQueryParseException("Expected a selector", start)
            val combined = if (predicates.size == 1) predicates.first() else DeepPredicate.And(predicates)
            steps.add(DeepQueryStep(if (steps.isEmpty()) DeepCombinator.DESCENDANT else combinator, combined))
            combinator = DeepCombinator.DESCENDANT
        }
        if (steps.isEmpty()) throw DeepQueryParseException("Empty query", 0)
        return DeepSelectorQuery(steps, source)
    }

    private fun parseAttribute(
        body: String,
        offset: Int,
    ): DeepPredicate {
        val operators = listOf("*=", "^=", "\$=", "~=", "!=", ">=", "<=", "=", ">", "<")
        for (operator in operators) {
            val at = body.indexOf(operator)
            if (at > 0) {
                val name = body.substring(0, at).trim()
                val rawValue = body.substring(at + operator.length).trim().trim('"', '\'')
                val op =
                    when (operator) {
                        "=" -> DeepCompareOp.EQ
                        "!=" -> DeepCompareOp.NEQ
                        ">" -> DeepCompareOp.GT
                        ">=" -> DeepCompareOp.GTE
                        "<" -> DeepCompareOp.LT
                        "<=" -> DeepCompareOp.LTE
                        "*=" -> DeepCompareOp.CONTAINS
                        "^=" -> DeepCompareOp.STARTS_WITH
                        "\$=" -> DeepCompareOp.ENDS_WITH
                        else -> DeepCompareOp.MATCHES
                    }
                return DeepPredicate.PropCompare(name, op, parseLiteral(rawValue))
            }
        }
        if (body.startsWith("!")) {
            return DeepPredicate.PropCompare(body.substring(1).trim(), DeepCompareOp.ABSENT, null)
        }
        if (body.isEmpty()) throw DeepQueryParseException("Empty attribute selector", offset)
        return DeepPredicate.PropCompare(body, DeepCompareOp.EXISTS, null)
    }

    private fun parsePseudo(
        name: String,
        offset: Int,
    ): DeepPredicate =
        when {
            name == "leaf" -> {
                DeepPredicate.IsLeaf
            }

            name == "root" -> {
                DeepPredicate.IsRoot
            }

            name == "empty" -> {
                DeepPredicate.ChildCountCompare(DeepCompareOp.EQ, 0)
            }

            name.startsWith("depth-") -> {
                val number =
                    name.removePrefix("depth-").toIntOrNull()
                        ?: throw DeepQueryParseException("Bad depth pseudo class", offset)
                DeepPredicate.DepthCompare(DeepCompareOp.EQ, number)
            }

            else -> {
                throw DeepQueryParseException("Unknown pseudo class :" + name, offset)
            }
        }

    private fun parseLiteral(raw: String): MtValue =
        when {
            raw == "true" -> MtValue.Bool(true)
            raw == "false" -> MtValue.Bool(false)
            raw == "null" -> MtValue.Null
            raw.toDoubleOrNull() != null -> MtValue.Number(raw.toDouble())
            else -> MtValue.Text(raw)
        }

    /**
     * Star wildcard matching, case-insensitive.
     */
    public fun wildcardMatch(
        pattern: String,
        value: String,
    ): Boolean {
        val regex = pattern.split('*').joinToString(".*") { Regex.escape(it) }
        return Regex("^" + regex + "\$", RegexOption.IGNORE_CASE).matches(value)
    }

    /**
     * Executes a parsed query over every tree in a document.
     */
    public fun execute(
        document: MtDocument,
        query: DeepSelectorQuery,
    ): List<DeepNodeContext> {
        val all = DeepTree.documentContexts(document)
        var current =
            all.filter {
                query.steps
                    .first()
                    .predicate
                    .test(it)
            }
        for (step in query.steps.drop(1)) {
            val next = mutableListOf<DeepNodeContext>()
            for (ctx in current) {
                when (step.combinator) {
                    DeepCombinator.CHILD -> {
                        next.addAll(
                            all.filter {
                                it.parent?.id == ctx.node.id && step.predicate.test(it)
                            },
                        )
                    }

                    DeepCombinator.DESCENDANT -> {
                        next.addAll(
                            all.filter {
                                it.ancestors.any { ancestor -> ancestor.id == ctx.node.id } &&
                                    step.predicate.test(it)
                            },
                        )
                    }

                    DeepCombinator.SIBLING -> {
                        val siblings = ctx.parent?.children ?: emptyList()
                        val following = siblings.drop(ctx.indexInParent + 1).firstOrNull()
                        if (following != null) {
                            all
                                .firstOrNull { it.node.id == following.id && step.predicate.test(it) }
                                ?.let { next.add(it) }
                        }
                    }

                    DeepCombinator.SELF -> {
                        if (step.predicate.test(ctx)) next.add(ctx)
                    }
                }
            }
            current = next.distinctBy { it.node.id to it.path }
        }
        return current
    }

    /**
     * Convenience: parse and execute in one call.
     */
    public fun query(
        document: MtDocument,
        source: String,
    ): List<DeepNodeContext> = execute(document, parse(source))

    /**
     * Counts matches without materializing contexts twice.
     */
    public fun count(
        document: MtDocument,
        source: String,
    ): Int = query(document, source).size

    /**
     * True when at least one node matches.
     */
    public fun exists(
        document: MtDocument,
        source: String,
    ): Boolean = query(document, source).isNotEmpty()

    /**
     * First match or null.
     */
    public fun first(
        document: MtDocument,
        source: String,
    ): DeepNodeContext? = query(document, source).firstOrNull()
}

/**
 * Fluent builder for predicate-based queries without string parsing.
 */
public class DeepQueryBuilder {
    private val predicates = mutableListOf<DeepPredicate>()

    /**
     * Restricts to one kind.
     */
    public fun kind(kind: String): DeepQueryBuilder {
        predicates.add(DeepPredicate.KindIs(kind))
        return this
    }

    /**
     * Restricts to several kinds.
     */
    public fun kinds(vararg kinds: String): DeepQueryBuilder {
        predicates.add(DeepPredicate.KindIn(kinds.toSet()))
        return this
    }

    /**
     * Requires a property to exist.
     */
    public fun hasProp(name: String): DeepQueryBuilder {
        predicates.add(DeepPredicate.PropCompare(name, DeepCompareOp.EXISTS, null))
        return this
    }

    /**
     * Requires a numeric property comparison.
     */
    public fun propNumber(
        name: String,
        op: DeepCompareOp,
        value: Double,
    ): DeepQueryBuilder {
        predicates.add(DeepPredicate.PropCompare(name, op, MtValue.Number(value)))
        return this
    }

    /**
     * Requires a text property comparison.
     */
    public fun propText(
        name: String,
        op: DeepCompareOp,
        value: String,
    ): DeepQueryBuilder {
        predicates.add(DeepPredicate.PropCompare(name, op, MtValue.Text(value)))
        return this
    }

    /**
     * Requires an ancestor kind.
     */
    public fun inside(kind: String): DeepQueryBuilder {
        predicates.add(DeepPredicate.HasAncestor(kind))
        return this
    }

    /**
     * Requires a descendant kind.
     */
    public fun containing(kind: String): DeepQueryBuilder {
        predicates.add(DeepPredicate.HasDescendant(kind))
        return this
    }

    /**
     * Caps the depth.
     */
    public fun maxDepth(depth: Int): DeepQueryBuilder {
        predicates.add(DeepPredicate.DepthCompare(DeepCompareOp.LTE, depth))
        return this
    }

    /**
     * Negates a predicate.
     */
    public fun not(predicate: DeepPredicate): DeepQueryBuilder {
        predicates.add(DeepPredicate.Not(predicate))
        return this
    }

    /**
     * Builds the combined predicate.
     */
    public fun build(): DeepPredicate =
        if (predicates.isEmpty()) DeepPredicate.AnyNode else DeepPredicate.And(predicates.toList())

    /**
     * Executes against a document.
     */
    public fun execute(document: MtDocument): List<DeepNodeContext> {
        val predicate = build()
        return DeepTree.documentContexts(document).filter { predicate.test(it) }
    }
}
