package dev.rotalex.lutter.model.multitarget

/**
 * One compound selector: optional kind, id, slot and prop conditions.
 */
public data class MtSelector(
    val kind: String? = null,
    val id: String? = null,
    val slot: String? = null,
    val propPresent: List<String> = emptyList(),
    val propEquals: Map<String, String> = emptyMap(),
    val propContains: Map<String, String> = emptyMap(),
) {
    /**
     * True when the node matches every condition.
     */
    public fun matches(node: MtNode): Boolean {
        if (kind != null && kind != "*" && node.kind != kind) return false
        if (id != null && node.id.value != id) return false
        if (slot != null && node.slot != slot) return false
        for (name in propPresent) if (!node.hasProp(name)) return false
        for ((name, expected) in propEquals) {
            val actual = node.prop(name)?.display() ?: return false
            if (actual != expected) return false
        }
        for ((name, needle) in propContains) {
            val actual = node.prop(name)?.display() ?: return false
            if (!actual.contains(needle)) return false
        }
        return true
    }

    /**
     * Canonical textual form of the selector.
     */
    public fun render(): String {
        val builder = StringBuilder(kind ?: "*")
        id?.let { builder.append('#').append(it) }
        slot?.let { builder.append('.').append(it) }
        for (name in propPresent) builder.append('[').append(name).append(']')
        for ((name, value) in propEquals) {
            builder
                .append('[')
                .append(name)
                .append('=')
                .append(value)
                .append(']')
        }
        for ((name, value) in propContains) {
            builder
                .append('[')
                .append(name)
                .append("*=")
                .append(value)
                .append(']')
        }
        return builder.toString()
    }
}

/**
 * Combinator between two selector steps.
 */
public enum class MtCombinator { DESCENDANT, CHILD }

/**
 * One step of a parsed query.
 */
public data class MtQueryStep(
    val combinator: MtCombinator,
    val selector: MtSelector,
)

/**
 * Parsed selector query such as Scaffold > Column Text[label*=Save].
 */
public data class MtQuery(
    val steps: List<MtQueryStep>,
) {
    /**
     * Canonical textual form.
     */
    public fun render(): String =
        steps
            .mapIndexed { index, step ->
                when {
                    index == 0 -> step.selector.render()
                    step.combinator == MtCombinator.CHILD -> "> " + step.selector.render()
                    else -> step.selector.render()
                }
            }.joinToString(" ")
}

/**
 * Selector parsing and matching over node trees.
 */
public object MtQueries {
    /**
     * Parses a query; throws IllegalArgumentException on malformed input.
     */
    public fun parse(raw: String): MtQuery {
        val tokens = tokenize(raw)
        if (tokens.isEmpty()) throw IllegalArgumentException("Empty query")
        val steps = mutableListOf<MtQueryStep>()
        var combinator = MtCombinator.DESCENDANT
        for (token in tokens) {
            if (token == ">") {
                combinator = MtCombinator.CHILD
            } else {
                steps.add(MtQueryStep(combinator, parseSelector(token)))
                combinator = MtCombinator.DESCENDANT
            }
        }
        if (steps.isEmpty()) throw IllegalArgumentException("Empty query: " + raw)
        return MtQuery(steps)
    }

    private fun tokenize(raw: String): List<String> {
        val tokens = mutableListOf<String>()
        val builder = StringBuilder()
        var bracketDepth = 0

        fun flush() {
            val token = builder.toString().trim()
            if (token.isNotEmpty()) tokens.add(token)
            builder.clear()
        }
        for (ch in raw) {
            when {
                ch == '[' -> {
                    bracketDepth++
                    builder.append(ch)
                }

                ch == ']' -> {
                    bracketDepth--
                    builder.append(ch)
                }

                ch == '>' && bracketDepth == 0 -> {
                    flush()
                    tokens.add(">")
                }

                ch.isWhitespace() && bracketDepth == 0 -> {
                    flush()
                }

                else -> {
                    builder.append(ch)
                }
            }
        }
        flush()
        return tokens
    }

    /**
     * Parses one compound selector token.
     */
    public fun parseSelector(token: String): MtSelector {
        var index = 0
        var kind: String? = null
        var id: String? = null
        var slot: String? = null
        val present = mutableListOf<String>()
        val equals = LinkedHashMap<String, String>()
        val contains = LinkedHashMap<String, String>()

        fun readName(): String {
            val start = index
            while (index < token.length &&
                (token[index].isLetterOrDigit() || token[index] == '-' || token[index] == '_' || token[index] == '*')
            ) {
                index++
            }
            return token.substring(start, index)
        }
        if (index < token.length && (token[index].isLetter() || token[index] == '*')) {
            kind = readName()
        }
        while (index < token.length) {
            when (token[index]) {
                '#' -> {
                    index++
                    id = readName()
                    if (id.isNullOrEmpty()) throw IllegalArgumentException("Missing id in selector: " + token)
                }

                '.' -> {
                    index++
                    slot = readName()
                    if (slot.isNullOrEmpty()) throw IllegalArgumentException("Missing slot in selector: " + token)
                }

                '[' -> {
                    val end = token.indexOf(']', index)
                    if (end < 0) throw IllegalArgumentException("Unclosed bracket in selector: " + token)
                    val body = token.substring(index + 1, end).trim()
                    when {
                        body.contains("*=") -> {
                            val name = body.substringBefore("*=").trim()
                            val value = unquote(body.substringAfter("*=").trim())
                            contains[name] = value
                        }

                        body.contains('=') -> {
                            val name = body.substringBefore('=').trim()
                            val value = unquote(body.substringAfter('=').trim())
                            equals[name] = value
                        }

                        body.isNotEmpty() -> {
                            present.add(body)
                        }

                        else -> {
                            throw IllegalArgumentException("Empty condition in selector: " + token)
                        }
                    }
                    index = end + 1
                }

                else -> {
                    throw IllegalArgumentException(
                        "Unexpected character '" + token[index] + "' in selector: " + token,
                    )
                }
            }
        }
        return MtSelector(kind, id, slot, present, equals, contains)
    }

    private fun unquote(value: String): String =
        if (value.length >= 2 &&
            (
                (value.first() == '"' && value.last() == '"') ||
                    (value.first() == '\'' && value.last() == '\'')
            )
        ) {
            value.substring(1, value.length - 1)
        } else {
            value
        }

    /**
     * All nodes matching the query, preorder, without duplicates.
     */
    public fun select(
        root: MtNode,
        query: MtQuery,
    ): List<MtNode> {
        var current = listOf(root)
        query.steps.forEachIndexed { stepIndex, step ->
            val next = mutableListOf<MtNode>()
            val seen = mutableSetOf<MtId>()
            for (base in current) {
                val candidates =
                    when {
                        stepIndex == 0 -> MtTree.preorder(base)
                        step.combinator == MtCombinator.CHILD -> base.children
                        else -> MtTree.preorder(base).drop(1)
                    }
                for (candidate in candidates) {
                    if (step.selector.matches(candidate) && seen.add(candidate.id)) {
                        next.add(candidate)
                    }
                }
            }
            current = next
        }
        return current
    }

    /**
     * Parses and runs a query in one call.
     */
    public fun select(
        root: MtNode,
        rawQuery: String,
    ): List<MtNode> = select(root, parse(rawQuery))

    /**
     * First match of a query, or null.
     */
    public fun selectFirst(
        root: MtNode,
        rawQuery: String,
    ): MtNode? = select(root, rawQuery).firstOrNull()

    /**
     * Number of matches of a query.
     */
    public fun count(
        root: MtNode,
        rawQuery: String,
    ): Int = select(root, rawQuery).size

    /**
     * Matches across every screen of a document.
     */
    public fun selectInDocument(
        document: MtDocument,
        rawQuery: String,
    ): List<MtNode> {
        val query = parse(rawQuery)
        return document.screens.flatMap { select(it.root, query) }
    }
}
