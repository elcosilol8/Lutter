package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Clipboard payload: copied subtrees plus provenance metadata.
 */
public data class EdClipboardPayload(
    val nodes: List<MtNode>,
    val sourceDocument: String = "",
    val copiedAtMs: Long = 0L,
    val version: Int = CURRENT_VERSION,
) {
    /**
     * Total nodes across all copied subtrees.
     */
    val nodeCount: Int get() = nodes.sumOf { EdTree.size(it) }

    /**
     * True when the payload carries nothing.
     */
    val isEmpty: Boolean get() = nodes.isEmpty()

    public companion object {
        /**
         * Current clipboard format version.
         */
        public const val CURRENT_VERSION: Int = 1
    }
}

/**
 * Result of decoding clipboard text.
 */
public sealed interface EdClipboardResult {
    /**
     * Decoded payload.
     */
    public data class Ok(
        val payload: EdClipboardPayload,
    ) : EdClipboardResult

    /**
     * Decode failure with a machine-readable code.
     */
    public data class Failed(
        val code: String,
        val message: String,
    ) : EdClipboardResult
}

/**
 * Clipboard serialization for node subtrees.
 *
 * The format is line based and diff friendly: a header, metadata, then one
 * node per line with indentation for depth. Strings are escaped, values are
 * type tagged, and a checksum line detects truncation when a payload
 * travels through tools that mangle text.
 */
public object EdClipboardCodec {
    private const val HEADER = "lutter-clipboard"

    /**
     * Encodes a payload to clipboard text.
     */
    public fun encode(payload: EdClipboardPayload): String {
        val builder = StringBuilder()
        builder
            .append(HEADER)
            .append(' ')
            .append(payload.version)
            .append('\n')
        builder.append("source=").append(escape(payload.sourceDocument)).append('\n')
        builder.append("copiedAt=").append(payload.copiedAtMs).append('\n')
        builder.append("roots=").append(payload.nodes.size).append('\n')
        for (node in payload.nodes) {
            appendNode(builder, node, 0)
        }
        val body = builder.toString()
        return body + "checksum=" + checksum(body) + "\n"
    }

    private fun appendNode(
        builder: StringBuilder,
        node: MtNode,
        depth: Int,
    ) {
        repeat(depth) { builder.append("  ") }
        builder.append(node.kind)
        builder.append(" id=").append(escape(node.id.value))
        node.slot?.let { builder.append(" slot=").append(escape(it)) }
        for (prop in node.props) {
            builder
                .append(' ')
                .append(prop.name)
                .append('=')
                .append(encodeValue(prop.value))
        }
        builder.append('\n')
        for (child in node.children) {
            appendNode(builder, child, depth + 1)
        }
    }

    /**
     * Encodes one value with its type tag.
     */
    public fun encodeValue(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                "t:" + escape(value.value)
            }

            is MtValue.Number -> {
                "n:" + encodeNumber(value.value)
            }

            is MtValue.Bool -> {
                "b:" + value.value
            }

            is MtValue.Color -> {
                "c:" + value.argb.toString(16)
            }

            is MtValue.TokenRef -> {
                "k:" + escape(value.name)
            }

            is MtValue.Binding -> {
                "d:" + escape(value.path)
            }

            is MtValue.ListValue -> {
                value.items.joinToString(",", "l:[", "]") { encodeValue(it) }
            }

            is MtValue.MapValue -> {
                value.entries.entries
                    .sortedBy { it.key }
                    .joinToString(",", "m:{", "}") {
                        escape(it.key) + "=" + encodeValue(it.value)
                    }
            }

            MtValue.Null -> {
                "null"
            }
        }

    private fun encodeNumber(value: Double): String {
        val asLong = value.toLong()
        return if (asLong.toDouble() == value) asLong.toString() else value.toString()
    }

    /**
     * Escapes a string for the line format: backslash, space, equals,
     * comma, brackets and control characters.
     */
    public fun escape(raw: String): String {
        val builder = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '\\' -> builder.append("\\\\")
                ' ' -> builder.append("\\s")
                '=' -> builder.append("\\e")
                ',' -> builder.append("\\,")
                '[' -> builder.append("\\[")
                ']' -> builder.append("\\]")
                '{' -> builder.append("\\{")
                '}' -> builder.append("\\}")
                '\n' -> builder.append("\\n")
                '\r' -> builder.append("\\r")
                '\t' -> builder.append("\\t")
                else -> builder.append(ch)
            }
        }
        return builder.toString()
    }

    /**
     * Inverse of [escape]; unknown escapes keep the escaped character.
     */
    public fun unescape(raw: String): String {
        val builder = StringBuilder(raw.length)
        var index = 0
        while (index < raw.length) {
            val ch = raw[index]
            if (ch == '\\' && index + 1 < raw.length) {
                when (val next = raw[index + 1]) {
                    's' -> builder.append(' ')
                    'e' -> builder.append('=')
                    'n' -> builder.append('\n')
                    'r' -> builder.append('\r')
                    't' -> builder.append('\t')
                    else -> builder.append(next)
                }
                index += 2
            } else {
                builder.append(ch)
                index += 1
            }
        }
        return builder.toString()
    }

    /**
     * FNV-1a checksum of the payload body as sixteen hex digits.
     */
    public fun checksum(body: String): String {
        var hash = -3750763034362895579L
        for (ch in body) {
            hash = hash xor ch.code.toLong()
            hash *= 1099511628211L
        }
        return hash.toULong().toString(16).padStart(16, '0')
    }

    /**
     * Decodes clipboard text, verifying header, version and checksum.
     */
    public fun decode(text: String): EdClipboardResult {
        val lines = text.split("\n").filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            return EdClipboardResult.Failed("empty", "Clipboard text is empty")
        }
        val header = lines.first().split(" ")
        if (header.size != 2 || header[0] != HEADER) {
            return EdClipboardResult.Failed(
                "bad-header",
                "Not a Lutter clipboard payload",
            )
        }
        val version =
            header[1].toIntOrNull()
                ?: return EdClipboardResult.Failed("bad-version", "Unreadable version")
        if (version > EdClipboardPayload.CURRENT_VERSION) {
            return EdClipboardResult.Failed(
                "future-version",
                "Payload version " + version + " is newer than supported",
            )
        }
        val checksumLine = lines.last()
        if (!checksumLine.startsWith("checksum=")) {
            return EdClipboardResult.Failed("missing-checksum", "Payload truncated")
        }
        val body = text.substringBeforeLast("checksum=")
        if (checksum(body) != checksumLine.removePrefix("checksum=").trim()) {
            return EdClipboardResult.Failed(
                "checksum-mismatch",
                "Payload corrupted in transit",
            )
        }
        var source = ""
        var copiedAt = 0L
        var roots = 0
        val nodeLines = mutableListOf<String>()
        for (line in lines.drop(1).dropLast(1)) {
            when {
                line.startsWith("source=") -> {
                    source = unescape(line.removePrefix("source="))
                }

                line.startsWith("copiedAt=") -> {
                    copiedAt = line.removePrefix("copiedAt=").toLongOrNull() ?: 0L
                }

                line.startsWith("roots=") -> {
                    roots = line.removePrefix("roots=").toIntOrNull() ?: 0
                }

                else -> {
                    nodeLines.add(line)
                }
            }
        }
        val parsed =
            parseNodes(nodeLines)
                ?: return EdClipboardResult.Failed("bad-nodes", "Node lines malformed")
        if (parsed.size != roots) {
            return EdClipboardResult.Failed(
                "root-count",
                "Expected " + roots + " roots, found " + parsed.size,
            )
        }
        return EdClipboardResult.Ok(
            EdClipboardPayload(parsed, source, copiedAt, version),
        )
    }

    private fun parseNodes(lines: List<String>): List<MtNode>? {
        val roots = mutableListOf<MtNode>()
        val stack = mutableListOf<Pair<Int, MtNode>>()

        fun attach(
            node: MtNode,
            depth: Int,
        ) {
            while (stack.isNotEmpty() && stack.last().first >= depth) {
                val finished = stack.removeAt(stack.size - 1).second
                if (stack.isEmpty()) {
                    roots.add(finished)
                } else {
                    val parent = stack.removeAt(stack.size - 1)
                    stack.add(
                        parent.first to
                            parent.second.copy(
                                children = parent.second.children + finished,
                            ),
                    )
                }
            }
            stack.add(depth to node)
        }
        for (line in lines) {
            var depth = 0
            var rest = line
            while (rest.startsWith("  ")) {
                depth += 1
                rest = rest.substring(2)
            }
            val node = parseNodeLine(rest) ?: return null
            attach(node, depth)
        }
        while (stack.isNotEmpty()) {
            val finished = stack.removeAt(stack.size - 1).second
            if (stack.isEmpty()) {
                roots.add(finished)
            } else {
                val parent = stack.removeAt(stack.size - 1)
                stack.add(
                    parent.first to
                        parent.second.copy(
                            children = parent.second.children + finished,
                        ),
                )
            }
        }
        return roots
    }

    private fun parseNodeLine(line: String): MtNode? {
        val tokens = splitUnescaped(line, ' ')
        if (tokens.isEmpty()) return null
        val kind = tokens.first()
        var id: String? = null
        var slot: String? = null
        val props = mutableListOf<MtProp>()
        for (token in tokens.drop(1)) {
            val separator = indexOfUnescaped(token, '=')
            if (separator < 0) return null
            val name = token.substring(0, separator)
            val rawValue = token.substring(separator + 1)
            when (name) {
                "id" -> {
                    id = unescape(rawValue)
                }

                "slot" -> {
                    slot = unescape(rawValue)
                }

                else -> {
                    val value = decodeValue(rawValue) ?: return null
                    props.add(MtProp(name, value))
                }
            }
        }
        val nodeId = id ?: return null
        return MtNode(MtId(nodeId), kind, props, emptyList(), slot)
    }

    /**
     * Decodes one type-tagged value, or null when malformed.
     */
    public fun decodeValue(raw: String): MtValue? {
        return when {
            raw == "null" -> {
                MtValue.Null
            }

            raw.startsWith("t:") -> {
                MtValue.Text(unescape(raw.substring(2)))
            }

            raw.startsWith("n:") -> {
                raw.substring(2).toDoubleOrNull()?.let { MtValue.Number(it) }
            }

            raw.startsWith("b:") -> {
                when (raw.substring(2)) {
                    "true" -> MtValue.Bool(true)
                    "false" -> MtValue.Bool(false)
                    else -> null
                }
            }

            raw.startsWith("c:") -> {
                raw.substring(2).toLongOrNull(16)?.let { MtValue.Color(it) }
            }

            raw.startsWith("k:") -> {
                MtValue.TokenRef(unescape(raw.substring(2)))
            }

            raw.startsWith("d:") -> {
                MtValue.Binding(unescape(raw.substring(2)))
            }

            raw.startsWith("l:[") && raw.endsWith("]") -> {
                val inner = raw.substring(3, raw.length - 1)
                if (inner.isEmpty()) {
                    MtValue.ListValue(emptyList())
                } else {
                    val items = splitTopLevel(inner).map { decodeValue(it) }
                    if (items.any { it == null }) {
                        null
                    } else {
                        MtValue.ListValue(items.filterNotNull())
                    }
                }
            }

            raw.startsWith("m:{") && raw.endsWith("}") -> {
                val inner = raw.substring(3, raw.length - 1)
                if (inner.isEmpty()) {
                    MtValue.MapValue(emptyMap())
                } else {
                    val entries = mutableMapOf<String, MtValue>()
                    for (part in splitTopLevel(inner)) {
                        val separator = indexOfUnescaped(part, '=')
                        if (separator < 0) return null
                        val key = unescape(part.substring(0, separator))
                        val value =
                            decodeValue(part.substring(separator + 1))
                                ?: return null
                        entries[key] = value
                    }
                    MtValue.MapValue(entries)
                }
            }

            else -> {
                null
            }
        }
    }

    private fun splitUnescaped(
        raw: String,
        delimiter: Char,
    ): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var index = 0
        while (index < raw.length) {
            val ch = raw[index]
            if (ch == '\\' && index + 1 < raw.length) {
                current.append(ch).append(raw[index + 1])
                index += 2
            } else if (ch == delimiter) {
                if (current.isNotEmpty()) result.add(current.toString())
                current.clear()
                index += 1
            } else {
                current.append(ch)
                index += 1
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }

    private fun splitTopLevel(raw: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var depth = 0
        var index = 0
        while (index < raw.length) {
            val ch = raw[index]
            when {
                ch == '\\' && index + 1 < raw.length -> {
                    current.append(ch).append(raw[index + 1])
                    index += 2
                }

                ch == '[' || ch == '{' -> {
                    depth += 1
                    current.append(ch)
                    index += 1
                }

                ch == ']' || ch == '}' -> {
                    depth -= 1
                    current.append(ch)
                    index += 1
                }

                ch == ',' && depth == 0 -> {
                    result.add(current.toString())
                    current.clear()
                    index += 1
                }

                else -> {
                    current.append(ch)
                    index += 1
                }
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }

    private fun indexOfUnescaped(
        raw: String,
        target: Char,
    ): Int {
        var index = 0
        while (index < raw.length) {
            val ch = raw[index]
            if (ch == '\\') {
                index += 2
                continue
            }
            if (ch == target) return index
            index += 1
        }
        return -1
    }
}

/**
 * Copy, cut and paste operations built on the clipboard codec.
 */
public object EdClipboardOps {
    /**
     * Payload copying the top-level selected subtrees of [tree].
     */
    public fun copy(
        tree: MtNode,
        selection: EdSelection,
        sourceDocument: String = "",
        nowMs: Long = 0L,
    ): EdClipboardPayload =
        EdClipboardPayload(
            nodes = selection.topLevelIn(tree),
            sourceDocument = sourceDocument,
            copiedAtMs = nowMs,
        )

    /**
     * Remaps every identifier in [nodes] to fresh ones not in [taken],
     * preserving internal references by construction since identifiers are
     * only structural. Returns remapped nodes and the id mapping.
     */
    public fun remapIds(
        nodes: List<MtNode>,
        taken: Set<MtId>,
        prefix: String = "paste",
    ): Pair<List<MtNode>, Map<MtId, MtId>> {
        val mapping = mutableMapOf<MtId, MtId>()
        val used = taken.map { it.value }.toMutableSet()
        var counter = 0

        fun freshId(old: MtId): MtId {
            mapping[old]?.let { return it }
            var candidate: String
            do {
                counter += 1
                candidate = prefix + "-" + old.value + "-" + counter
            } while (candidate in used)
            used.add(candidate)
            val fresh = MtId(candidate)
            mapping[old] = fresh
            return fresh
        }

        fun remap(node: MtNode): MtNode =
            node.copy(
                id = freshId(node.id),
                children = node.children.map { remap(it) },
            )
        return nodes.map { remap(it) } to mapping
    }

    /**
     * Paste operation inserting payload roots under [parentId] at [index],
     * with identifiers remapped against [tree]. Returns the batch operation
     * and the new root identifiers for selection.
     */
    public fun paste(
        tree: MtNode,
        payload: EdClipboardPayload,
        parentId: MtId,
        index: Int,
    ): Pair<EdOp, List<MtId>> {
        val (remapped, _) = remapIds(payload.nodes, EdTree.allIds(tree))
        val ops =
            remapped.mapIndexed { offset, node ->
                EdOp.InsertNode(parentId, index + offset, node)
            }
        return EdOps.normalize(EdOp.Batch(ops)) to remapped.map { it.id }
    }

    /**
     * Cut: payload plus the removal batch for the top-level selection.
     * The root itself is never cut.
     */
    public fun cut(
        tree: MtNode,
        selection: EdSelection,
        sourceDocument: String = "",
        nowMs: Long = 0L,
    ): Pair<EdClipboardPayload, EdOp> {
        val payload = copy(tree, selection, sourceDocument, nowMs)
        val removable = payload.nodes.filter { it.id != tree.id }
        val ops = removable.map { EdOp.RemoveNode(it.id) }
        return payload.copy(nodes = removable) to
            EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Duplicate operation: copies the selection and pastes it as siblings
     * right after each original, in one batch.
     */
    public fun duplicate(
        tree: MtNode,
        selection: EdSelection,
    ): EdOp {
        val payload = copy(tree, selection)
        val ops = mutableListOf<EdOp>()
        var taken = EdTree.allIds(tree)
        for (node in payload.nodes) {
            if (node.id == tree.id) continue
            val parent = EdTree.parentOf(tree, node.id) ?: continue
            val index = parent.children.indexOfFirst { it.id == node.id }
            val (remapped, _) = remapIds(listOf(node), taken, "copy")
            taken = taken + EdTree.allIds(remapped.first())
            ops.add(EdOp.InsertNode(parent.id, index + 1, remapped.first()))
        }
        return EdOps.normalize(EdOp.Batch(ops))
    }

    /**
     * Validates a payload before paste: duplicate identifiers inside the
     * payload and empty payloads are reported as problem strings.
     */
    public fun validate(payload: EdClipboardPayload): List<String> {
        val problems = mutableListOf<String>()
        if (payload.isEmpty) problems.add("payload is empty")
        val seen = mutableSetOf<MtId>()
        for (node in payload.nodes) {
            for (id in EdTree.allIds(node)) {
                if (!seen.add(id)) {
                    problems.add("duplicate id in payload: " + id.value)
                }
            }
        }
        return problems
    }
}
