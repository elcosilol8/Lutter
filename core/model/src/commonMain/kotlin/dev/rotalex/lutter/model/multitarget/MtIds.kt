package dev.rotalex.lutter.model.multitarget

/**
 * Deterministic identifier generation and repair.
 */
public object MtIds {
    /**
     * Next free id with the given prefix, scanning existing ids.
     */
    public fun next(
        prefix: String,
        existing: Set<MtId>,
    ): MtId {
        val taken = existing.map { it.value }.toSet()
        var counter = 1
        while (true) {
            val candidate = prefix + "-" + counter
            if (candidate !in taken) return MtId(candidate)
            counter++
        }
    }

    /**
     * Next free id derived from a kind name.
     */
    public fun forKind(
        kind: String,
        existing: Set<MtId>,
    ): MtId = next(MtId.slug(kind).value, existing)

    /**
     * Unique variant of a desired id, suffixing numbers when taken.
     */
    public fun unique(
        desired: String,
        existing: Set<MtId>,
    ): MtId {
        val taken = existing.map { it.value }.toSet()
        if (desired !in taken && desired.isNotBlank()) return MtId(desired)
        var counter = 2
        while (true) {
            val candidate = desired + "-" + counter
            if (candidate !in taken) return MtId(candidate)
            counter++
        }
    }

    /**
     * Repairs blank or malformed ids in a tree, preserving valid unique ids.
     */
    public fun repairTree(root: MtNode): MtNode {
        val seen = mutableSetOf<String>()
        return MtTree.mapTopDown(root) { node ->
            val raw = node.id.value.trim()
            val base = if (MtId.isValid(raw)) raw else MtId.slug(node.kind + "-" + raw).value
            var candidate = base
            var counter = 2
            while (candidate in seen) {
                candidate = base + "-" + counter
                counter++
            }
            seen.add(candidate)
            if (candidate == node.id.value) node else node.copy(id = MtId(candidate))
        }
    }

    /**
     * Repairs ids across a whole document, keeping screen roots stable when possible.
     */
    public fun repairDocument(document: MtDocument): MtDocument {
        val seen = mutableSetOf<String>()

        fun repair(root: MtNode): MtNode =
            MtTree.mapTopDown(root) { node ->
                val raw = node.id.value.trim()
                val base = if (MtId.isValid(raw)) raw else MtId.slug(node.kind + "-" + raw).value
                var candidate = base
                var counter = 2
                while (candidate in seen) {
                    candidate = base + "-" + counter
                    counter++
                }
                seen.add(candidate)
                if (candidate == node.id.value) node else node.copy(id = MtId(candidate))
            }
        return document.copy(
            screens = document.screens.map { it.copy(root = repair(it.root)) },
            components = document.components.map { it.copy(root = repair(it.root)) },
        )
    }

    /**
     * PascalCase identifier from free text, for generated class names.
     */
    public fun pascalCase(raw: String): String {
        val parts = raw.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "Node"
        val joined =
            parts.joinToString("") { part ->
                part.first().uppercaseChar() + part.drop(1)
            }
        return if (joined.first().isDigit()) "N" + joined else joined
    }

    /**
     * camelCase identifier from free text, for generated member names.
     */
    public fun camelCase(raw: String): String {
        val pascal = pascalCase(raw)
        return pascal.first().lowercaseChar() + pascal.drop(1)
    }

    /**
     * snake_case identifier from free text.
     */
    public fun snakeCase(raw: String): String {
        val builder = StringBuilder()
        var previousWasLower = false
        for (ch in raw) {
            when {
                ch.isUpperCase() -> {
                    if (previousWasLower && builder.isNotEmpty()) builder.append('_')
                    builder.append(ch.lowercaseChar())
                    previousWasLower = false
                }

                ch.isLetterOrDigit() -> {
                    builder.append(ch.lowercaseChar())
                    previousWasLower = ch.isLowerCase()
                }

                else -> {
                    if (builder.isNotEmpty() && builder.last() != '_') builder.append('_')
                    previousWasLower = false
                }
            }
        }
        return builder.toString().trim('_').ifEmpty { "node" }
    }

    /**
     * kebab-case identifier from free text.
     */
    public fun kebabCase(raw: String): String = snakeCase(raw).replace('_', '-')
}

/**
 * Stateful generator handing out unique ids in order.
 */
public class MtIdGenerator(
    private val prefix: String,
    existing: Set<MtId> = emptySet(),
) {
    private val taken: MutableSet<String> = existing.map { it.value }.toMutableSet()
    private var counter: Int = 0

    /**
     * Next unique id.
     */
    public fun next(): MtId {
        while (true) {
            counter++
            val candidate = prefix + "-" + counter
            if (taken.add(candidate)) return MtId(candidate)
        }
    }

    /**
     * Next unique id based on a hint, slugified.
     */
    public fun next(hint: String): MtId {
        val base = MtId.slug(hint).value
        if (taken.add(base)) return MtId(base)
        var suffix = 2
        while (true) {
            val candidate = base + "-" + suffix
            if (taken.add(candidate)) return MtId(candidate)
            suffix++
        }
    }

    /**
     * Reserves an id so it is never handed out.
     */
    public fun reserve(id: MtId) {
        taken.add(id.value)
    }

    /**
     * Number of ids handed out or reserved.
     */
    public fun issuedCount(): Int = taken.size
}
