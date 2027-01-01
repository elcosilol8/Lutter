package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Clipboard serialization for node subtrees (pending idea 11 companion).
 *
 * A compact line format: one node per line, indentation by depth, props as
 * name=value with a type prefix. It round-trips through copy and paste
 * inside the editor and stays readable when pasted into a text editor.
 * Parsing is tolerant: malformed lines are skipped and reported.
 */
public object MtClipboard {
    public const val HEADER: String = "lutter-nodes v1"

    /** Serializes [nodes] with their subtrees. */
    public fun serialize(nodes: List<MtNode>): String {
        val builder = StringBuilder()
        builder.append(HEADER).append("\n")
        for (node in nodes) {
            writeNode(builder, node, 0)
        }
        return builder.toString().trimEnd()
    }

    private fun writeNode(
        builder: StringBuilder,
        node: MtNode,
        depth: Int,
    ) {
        repeat(depth) { builder.append("  ") }
        builder.append(node.kind)
        builder.append(" #").append(node.id.value)
        node.slot?.let { builder.append(" slot=").append(it) }
        for (prop in node.props) {
            builder
                .append(" ")
                .append(prop.name)
                .append("=")
                .append(encodeValue(prop.value))
        }
        builder.append("\n")
        for (child in node.children) {
            writeNode(builder, child, depth + 1)
        }
    }

    /** Encodes one value with a type prefix: s, n, b, c, t, bind, null. */
    public fun encodeValue(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                "s:" + escape(value.value)
            }

            is MtValue.Number -> {
                "n:" + mtFormatNumber(value.value)
            }

            is MtValue.Bool -> {
                "b:" + value.value.toString()
            }

            is MtValue.Color -> {
                "c:" + MtColorMath.toHex(value.argb)
            }

            is MtValue.TokenRef -> {
                "t:" + value.name
            }

            is MtValue.Binding -> {
                "bind:" + value.path
            }

            is MtValue.ListValue -> {
                "list:[" + value.items.joinToString(",") { encodeValue(it) } + "]"
            }

            is MtValue.MapValue -> {
                "map:{" +
                    value.entries.entries.joinToString(",") {
                        it.key + "=" + encodeValue(it.value)
                    } + "}"
            }

            MtValue.Null -> {
                "null"
            }
        }

    private fun escape(text: String): String =
        text
            .replace("\\", "\\\\")
            .replace(" ", "\\s")
            .replace("\n", "\\n")
            .replace("=", "\\e")

    private fun unescape(text: String): String =
        text
            .replace("\\s", " ")
            .replace("\\n", "\n")
            .replace("\\e", "=")
            .replace("\\\\", "\\")

    /** Decodes one value written by [encodeValue]; null when malformed. */
    public fun decodeValue(text: String): MtValue? =
        when {
            text == "null" -> {
                MtValue.Null
            }

            text.startsWith("s:") -> {
                MtValue.Text(unescape(text.substring(2)))
            }

            text.startsWith("n:") -> {
                text.substring(2).toDoubleOrNull()?.let { MtValue.Number(it) }
            }

            text.startsWith("b:") -> {
                when (text.substring(2)) {
                    "true" -> MtValue.Bool(true)
                    "false" -> MtValue.Bool(false)
                    else -> null
                }
            }

            text.startsWith("c:") -> {
                MtColorMath.parseHex(text.substring(2))?.let { MtValue.Color(it) }
            }

            text.startsWith("t:") -> {
                MtValue.TokenRef(text.substring(2))
            }

            text.startsWith("bind:") -> {
                MtValue.Binding(text.substring(5))
            }

            text.startsWith("list:[") && text.endsWith("]") -> {
                val inner = text.substring(6, text.length - 1)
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

            text.startsWith("map:{") && text.endsWith("}") -> {
                val inner = text.substring(5, text.length - 1)
                if (inner.isEmpty()) {
                    MtValue.MapValue(emptyMap())
                } else {
                    val entries =
                        splitTopLevel(inner).map { entry ->
                            val eq = entry.indexOf('=')
                            if (eq <= 0) {
                                null
                            } else {
                                entry.substring(0, eq) to decodeValue(entry.substring(eq + 1))
                            }
                        }
                    if (entries.any { it == null || it.second == null }) {
                        null
                    } else {
                        MtValue.MapValue(
                            entries.filterNotNull().associate { it.first to it.second!! },
                        )
                    }
                }
            }

            else -> {
                null
            }
        }

    private fun splitTopLevel(text: String): List<String> {
        val parts = mutableListOf<String>()
        var depth = 0
        var current = StringBuilder()
        for (char in text) {
            when (char) {
                '[', '{' -> {
                    depth++
                    current.append(char)
                }

                ']', '}' -> {
                    depth--
                    current.append(char)
                }

                ',' -> {
                    if (depth == 0) {
                        parts.add(current.toString())
                        current = StringBuilder()
                    } else {
                        current.append(char)
                    }
                }

                else -> {
                    current.append(char)
                }
            }
        }
        if (current.isNotEmpty()) parts.add(current.toString())
        return parts
    }

    /** Parse result: recovered roots plus per-line problems. */
    public data class ParseResult(
        val nodes: List<MtNode>,
        val problems: List<String>,
    ) {
        val isClean: Boolean get() = problems.isEmpty()
    }

    /**
     * Parses clipboard text. Ids are remapped through [idFactory] so
     * pasting never collides with existing nodes; pass identity to keep
     * ids for tests and file import.
     */
    public fun parse(
        text: String,
        idFactory: (MtId) -> MtId = { it },
    ): ParseResult {
        val lines = text.lines()
        if (lines.isEmpty() || lines.first().trim() != HEADER) {
            return ParseResult(emptyList(), listOf("Missing clipboard header"))
        }
        val problems = mutableListOf<String>()
        val roots = mutableListOf<MutableNode>()
        val stack = mutableListOf<MutableNode>()
        for ((index, rawLine) in lines.drop(1).withIndex()) {
            if (rawLine.isBlank()) continue
            val indent = rawLine.takeWhile { it == ' ' }.length
            val depth = indent / 2
            val parsed = parseLine(rawLine.trim(), idFactory)
            if (parsed == null) {
                problems.add("Line " + (index + 2).toString() + " could not be parsed")
                continue
            }
            while (stack.size > depth) stack.removeAt(stack.lastIndex)
            if (depth == 0) {
                roots.add(parsed)
            } else {
                val parent = stack.getOrNull(depth - 1)
                if (parent == null) {
                    problems.add(
                        "Line " + (index + 2).toString() + " has no parent",
                    )
                    roots.add(parsed)
                } else {
                    parent.children.add(parsed)
                }
            }
            if (stack.size == depth) {
                stack.add(parsed)
            } else if (stack.size > depth) {
                stack[depth] = parsed
            } else {
                while (stack.size < depth) stack.add(parsed)
                stack.add(parsed)
            }
        }
        return ParseResult(roots.map { it.freeze() }, problems)
    }

    private class MutableNode(
        val id: MtId,
        val kind: String,
        val props: List<MtProp>,
        val slot: String?,
        val children: MutableList<MutableNode> = mutableListOf(),
    ) {
        fun freeze(): MtNode =
            MtNode(
                id = id,
                kind = kind,
                props = props,
                children = children.map { it.freeze() },
                slot = slot,
            )
    }

    private fun parseLine(
        line: String,
        idFactory: (MtId) -> MtId,
    ): MutableNode? {
        val tokens = splitTokens(line)
        if (tokens.isEmpty()) return null
        val kind = tokens[0]
        if (!kind.first().isLetter()) return null
        var id: MtId? = null
        var slot: String? = null
        val props = mutableListOf<MtProp>()
        for (token in tokens.drop(1)) {
            when {
                token.startsWith("#") -> {
                    id = idFactory(MtId(token.substring(1)))
                }

                token.startsWith("slot=") -> {
                    slot = token.substring(5)
                }

                token.contains("=") -> {
                    val eq = token.indexOf('=')
                    val name = token.substring(0, eq)
                    val value = decodeValue(token.substring(eq + 1))
                    if (value != null) props.add(MtProp(name, value))
                }
            }
        }
        return MutableNode(
            id = id ?: idFactory(MtId(kind.lowercase())),
            kind = kind,
            props = props,
            slot = slot,
        )
    }

    private fun splitTokens(line: String): List<String> {
        val tokens = mutableListOf<String>()
        var depth = 0
        var current = StringBuilder()
        for (char in line) {
            when {
                char == '[' || char == '{' -> {
                    depth++
                    current.append(char)
                }

                char == ']' || char == '}' -> {
                    depth--
                    current.append(char)
                }

                char == ' ' && depth == 0 -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current = StringBuilder()
                    }
                }

                else -> {
                    current.append(char)
                }
            }
        }
        if (current.isNotEmpty()) tokens.add(current.toString())
        return tokens
    }

    /** True when [text] looks like clipboard content from this editor. */
    public fun isClipboardText(text: String): Boolean = text.lineSequence().firstOrNull()?.trim() == HEADER
}
