package dev.rotalex.lutter.model.multitarget

/**
 * One segment of a binding path: a name or a list index.
 */
public sealed interface MtPathSegment {
    /**
     * Named field access.
     */
    public data class Field(
        val name: String,
    ) : MtPathSegment

    /**
     * Indexed access into a list.
     */
    public data class Index(
        val index: Int,
    ) : MtPathSegment
}

/**
 * Binding path parsing, validation and resolution against plain data.
 */
public object MtBindings {
    /**
     * Parses a dotted path with optional bracket indexes.
     */
    public fun parsePath(path: String): List<MtPathSegment>? {
        val trimmed = path.trim()
        if (trimmed.isEmpty()) return null
        val segments = mutableListOf<MtPathSegment>()
        var index = 0
        var expectField = true
        while (index < trimmed.length) {
            when {
                trimmed[index] == '.' -> {
                    if (expectField || index == trimmed.length - 1) return null
                    expectField = true
                    index++
                }

                trimmed[index] == '[' -> {
                    if (expectField) return null
                    val end = trimmed.indexOf(']', index)
                    if (end < 0) return null
                    val inside = trimmed.substring(index + 1, end).trim()
                    val number = inside.toIntOrNull() ?: return null
                    if (number < 0) return null
                    segments.add(MtPathSegment.Index(number))
                    expectField = false
                    index = end + 1
                }

                trimmed[index].isLetter() || trimmed[index] == '_' -> {
                    if (!expectField) return null
                    val start = index
                    while (index < trimmed.length &&
                        (trimmed[index].isLetterOrDigit() || trimmed[index] == '_')
                    ) {
                        index++
                    }
                    segments.add(MtPathSegment.Field(trimmed.substring(start, index)))
                    expectField = false
                }

                else -> {
                    return null
                }
            }
        }
        return if (segments.isEmpty() || expectField) null else segments
    }

    /**
     * True when the path is syntactically valid.
     */
    public fun isValidPath(path: String): Boolean = parsePath(path) != null

    /**
     * Root field name of a path, or null when invalid.
     */
    public fun rootOf(path: String): String? = (parsePath(path)?.firstOrNull() as? MtPathSegment.Field)?.name

    /**
     * Resolves a path against nested maps and lists of neutral values.
     */
    public fun resolve(
        path: String,
        context: Map<String, MtValue>,
    ): MtValue? {
        val segments = parsePath(path) ?: return null
        var current: MtValue = MtValue.MapValue(context)
        for (segment in segments) {
            current =
                when (segment) {
                    is MtPathSegment.Field -> {
                        (current as? MtValue.MapValue)?.entries?.get(segment.name) ?: return null
                    }

                    is MtPathSegment.Index -> {
                        (current as? MtValue.ListValue)?.items?.getOrNull(segment.index) ?: return null
                    }
                }
        }
        return current
    }

    /**
     * Resolves every binding inside a value against the context.
     */
    public fun resolveValue(
        value: MtValue,
        context: Map<String, MtValue>,
    ): MtValue =
        when (value) {
            is MtValue.Binding -> resolve(value.path, context) ?: MtValue.Null
            is MtValue.ListValue -> MtValue.ListValue(value.items.map { resolveValue(it, context) })
            is MtValue.MapValue -> MtValue.MapValue(value.entries.mapValues { resolveValue(it.value, context) })
            else -> value
        }

    /**
     * Returns a tree with bindings resolved against the context.
     */
    public fun resolveNode(
        root: MtNode,
        context: Map<String, MtValue>,
    ): MtNode =
        MtTree.mapTopDown(root) { node ->
            node.copy(
                props =
                    node.props.map { prop ->
                        MtProp(prop.name, resolveValue(prop.value, context))
                    },
            )
        }

    /**
     * Writes a value into a nested context at the given path, creating maps.
     */
    public fun assign(
        context: Map<String, MtValue>,
        path: String,
        value: MtValue,
    ): Map<String, MtValue> {
        val segments = parsePath(path) ?: return context

        fun write(
            current: MtValue?,
            remaining: List<MtPathSegment>,
        ): MtValue {
            if (remaining.isEmpty()) return value
            return when (val head = remaining.first()) {
                is MtPathSegment.Field -> {
                    val map = (current as? MtValue.MapValue)?.entries ?: emptyMap()
                    val child = write(map[head.name], remaining.drop(1))
                    MtValue.MapValue(map + (head.name to child))
                }

                is MtPathSegment.Index -> {
                    val list = (current as? MtValue.ListValue)?.items ?: emptyList()
                    val padded =
                        if (list.size <= head.index) {
                            list + List(head.index - list.size + 1) { MtValue.Null }
                        } else {
                            list
                        }
                    val child = write(padded[head.index], remaining.drop(1))
                    MtValue.ListValue(padded.mapIndexed { i, item -> if (i == head.index) child else item })
                }
            }
        }
        val root = write(MtValue.MapValue(context), segments) as MtValue.MapValue
        return root.entries
    }

    /**
     * Groups binding paths by their root field.
     */
    public fun groupByRoot(paths: Set<String>): Map<String, List<String>> =
        paths.groupBy { rootOf(it) ?: "" }.filterKeys { it.isNotEmpty() }

    /**
     * Invalid binding paths used in a document.
     */
    public fun invalidPaths(document: MtDocument): Set<String> =
        MtDocumentOps.bindings(document).filter { !isValidPath(it) }.toSet()

    /**
     * Interpolates dollar-brace placeholders in text from the context.
     */
    public fun interpolate(
        template: String,
        context: Map<String, MtValue>,
    ): String {
        val builder = StringBuilder()
        var index = 0
        while (index < template.length) {
            if (template[index] == '$' && index + 1 < template.length && template[index + 1] == '{') {
                val end = template.indexOf('}', index)
                if (end < 0) {
                    builder.append(template.substring(index))
                    break
                }
                val path = template.substring(index + 2, end).trim()
                val value = resolve(path, context)
                builder.append(value?.display() ?: "")
                index = end + 1
            } else {
                builder.append(template[index])
                index++
            }
        }
        return builder.toString()
    }

    /**
     * Placeholder paths inside an interpolated template.
     */
    public fun placeholders(template: String): List<String> {
        val result = mutableListOf<String>()
        var index = 0
        while (index < template.length) {
            if (template[index] == '$' && index + 1 < template.length && template[index + 1] == '{') {
                val end = template.indexOf('}', index)
                if (end < 0) break
                result.add(template.substring(index + 2, end).trim())
                index = end + 1
            } else {
                index++
            }
        }
        return result
    }
}

/**
 * Parsed action reference from an onClick style property.
 */
public data class MtAction(
    val verb: String,
    val argument: String,
    val raw: String,
) {
    /**
     * True for navigation actions.
     */
    val isNavigation: Boolean get() = verb == "navigate" || verb == "push" || verb == "replace"
}

/**
 * Action name parsing and validation.
 */
public object MtActions {
    /**
     * Verbs understood by the runtime lane.
     */
    public val knownVerbs: Set<String> =
        setOf(
            "navigate",
            "push",
            "replace",
            "back",
            "toggle",
            "set",
            "increment",
            "decrement",
            "submit",
            "open",
            "close",
            "emit",
            "refresh",
            "select",
        )

    /**
     * Parses verb:argument or a bare handler name.
     */
    public fun parse(raw: String): MtAction? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val separator = trimmed.indexOf(':')
        return if (separator > 0) {
            MtAction(
                verb = trimmed.substring(0, separator).trim().lowercase(),
                argument = trimmed.substring(separator + 1).trim(),
                raw = trimmed,
            )
        } else {
            MtAction(verb = "emit", argument = trimmed, raw = trimmed)
        }
    }

    /**
     * True when the action is well formed and its verb is known.
     */
    public fun isValid(raw: String): Boolean {
        val action = parse(raw) ?: return false
        if (action.verb !in knownVerbs) return false
        return when (action.verb) {
            "back", "submit", "refresh" -> true
            else -> action.argument.isNotEmpty()
        }
    }

    /**
     * Routes targeted by navigation actions in a document.
     */
    public fun navigationTargets(document: MtDocument): Set<String> =
        MtDocumentOps
            .actions(document)
            .mapNotNull { parse(it) }
            .filter { it.isNavigation }
            .map { it.argument }
            .toSet()

    /**
     * State paths mutated by toggle, set, increment and decrement actions.
     */
    public fun mutatedPaths(document: MtDocument): Set<String> =
        MtDocumentOps
            .actions(document)
            .mapNotNull { parse(it) }
            .filter { it.verb in setOf("toggle", "set", "increment", "decrement") }
            .map { it.argument.substringBefore('=') }
            .toSet()
}
