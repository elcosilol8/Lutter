package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/** Failure while decoding a document, carrying the JSON path of the bad field. */
public class MtDocumentDecodeException(
    /** JSON path such as screens[0].root.children[2].kind. */
    public val path: String,
    message: String,
) : Exception("$path: $message")

/**
 * Neutral JSON encoding of [MtDocument] used on disk by the CLI.
 *
 * Values are tagged objects so every [MtValue] variant round-trips exactly:
 * text, number, bool, color (ARGB as an unsigned hex string or a long),
 * token, binding, list, map and null. Plain JSON scalars are also accepted
 * on decode as shorthand for text, number and bool, which keeps hand-written
 * documents short. Unknown fields are rejected so typos fail loudly.
 */
public object MtDocumentCodec {
    /** Highest schema version this codec can read. */
    public const val MAX_SCHEMA_VERSION: Int = 1

    /** Decodes a document from JSON text. */
    public fun decodeText(text: String): MtDocument = decode(CliJsonParser.parse(text))

    /** Encodes a document to pretty JSON text with a trailing newline. */
    public fun encodeText(document: MtDocument): String = CliJsonWriter.write(encode(document), pretty = true) + "\n"

    /** Decodes a document from a parsed JSON value. */
    public fun decode(json: CliJson): MtDocument {
        val reader = Reader(json, "$")
        reader.requireObject()
        reader.rejectUnknown(
            setOf("id", "name", "schemaVersion", "screens", "theme", "components", "resources"),
        )
        val schemaVersion = reader.optionalInt("schemaVersion", 1)
        if (schemaVersion < 1 || schemaVersion > MAX_SCHEMA_VERSION) {
            throw MtDocumentDecodeException(
                "schemaVersion",
                "unsupported schema version $schemaVersion, supported 1..$MAX_SCHEMA_VERSION",
            )
        }
        return MtDocument(
            id = MtId(reader.requiredString("id")),
            name = reader.requiredString("name"),
            schemaVersion = schemaVersion,
            screens =
                reader.optionalArray("screens").mapIndexed { index, item ->
                    decodeScreen(item, "screens[$index]")
                },
            theme = reader.optionalField("theme")?.let { decodeTheme(it, "theme") } ?: MtTheme("default"),
            components =
                reader.optionalArray("components").mapIndexed { index, item ->
                    decodeComponent(item, "components[$index]")
                },
            resources =
                reader.optionalArray("resources").mapIndexed { index, item ->
                    decodeResource(item, "resources[$index]")
                },
        )
    }

    /** Encodes a document to a JSON value. */
    public fun encode(document: MtDocument): CliJson =
        cliJsonObj(
            "id" to document.id.value.toCliJson(),
            "name" to document.name.toCliJson(),
            "schemaVersion" to document.schemaVersion.toCliJson(),
            "screens" to CliJson.Arr(document.screens.map { encodeScreen(it) }),
            "theme" to encodeTheme(document.theme),
            "components" to CliJson.Arr(document.components.map { encodeComponent(it) }),
            "resources" to CliJson.Arr(document.resources.map { encodeResource(it) }),
        )

    private fun decodeScreen(
        json: CliJson,
        path: String,
    ): MtScreen {
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("id", "name", "root", "route"))
        return MtScreen(
            id = MtId(reader.requiredString("id")),
            name = reader.requiredString("name"),
            root = decodeNode(reader.requiredField("root"), "$path.root"),
            route = reader.optionalString("route", ""),
        )
    }

    private fun encodeScreen(screen: MtScreen): CliJson =
        cliJsonObj(
            "id" to screen.id.value.toCliJson(),
            "name" to screen.name.toCliJson(),
            "route" to screen.route.takeIf { it.isNotEmpty() }?.toCliJson(),
            "root" to encodeNode(screen.root),
        )

    private fun decodeTheme(
        json: CliJson,
        path: String,
    ): MtTheme {
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("name", "tokens", "dark"))
        val tokens = LinkedHashMap<String, MtValue>()
        val tokenJson = reader.optionalField("tokens")
        if (tokenJson != null) {
            val tokenReader = Reader(tokenJson, "$path.tokens")
            tokenReader.requireObject()
            for ((name, value) in tokenJson.asObjectOrEmpty()) {
                tokens[name] = decodeValue(value, "$path.tokens.$name")
            }
        }
        return MtTheme(
            name = reader.optionalString("name", "default"),
            tokens = tokens,
            dark = reader.optionalBool("dark", false),
        )
    }

    private fun encodeTheme(theme: MtTheme): CliJson =
        cliJsonObj(
            "name" to theme.name.toCliJson(),
            "dark" to theme.dark.toCliJson(),
            "tokens" to CliJson.Obj(theme.tokens.mapValues { (_, value) -> encodeValue(value) }),
        )

    private fun decodeComponent(
        json: CliJson,
        path: String,
    ): MtComponent {
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("id", "name", "root", "params"))
        return MtComponent(
            id = MtId(reader.requiredString("id")),
            name = reader.requiredString("name"),
            root = decodeNode(reader.requiredField("root"), "$path.root"),
            params =
                reader.optionalArray("params").mapIndexed { index, item ->
                    decodeParam(item, "$path.params[$index]")
                },
        )
    }

    private fun encodeComponent(component: MtComponent): CliJson =
        cliJsonObj(
            "id" to component.id.value.toCliJson(),
            "name" to component.name.toCliJson(),
            "params" to CliJson.Arr(component.params.map { encodeParam(it) }),
            "root" to encodeNode(component.root),
        )

    private fun decodeParam(
        json: CliJson,
        path: String,
    ): MtParam {
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("name", "type", "default", "required"))
        return MtParam(
            name = reader.requiredString("name"),
            type = reader.requiredString("type"),
            default = reader.optionalField("default")?.let { decodeValue(it, "$path.default") },
            required = reader.optionalBool("required", false),
        )
    }

    private fun encodeParam(param: MtParam): CliJson =
        cliJsonObj(
            "name" to param.name.toCliJson(),
            "type" to param.type.toCliJson(),
            "required" to param.required.toCliJson(),
            "default" to param.default?.let { encodeValue(it) },
        )

    private fun decodeResource(
        json: CliJson,
        path: String,
    ): MtResource {
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("id", "kind", "name", "value"))
        return MtResource(
            id = MtId(reader.requiredString("id")),
            kind = reader.requiredString("kind"),
            name = reader.requiredString("name"),
            value = reader.requiredString("value"),
        )
    }

    private fun encodeResource(resource: MtResource): CliJson =
        cliJsonObj(
            "id" to resource.id.value.toCliJson(),
            "kind" to resource.kind.toCliJson(),
            "name" to resource.name.toCliJson(),
            "value" to resource.value.toCliJson(),
        )

    /** Decodes one node recursively, guarding against pathological depth. */
    public fun decodeNode(
        json: CliJson,
        path: String,
        depth: Int = 0,
    ): MtNode {
        if (depth > MAX_NODE_DEPTH) {
            throw MtDocumentDecodeException(path, "node nesting deeper than $MAX_NODE_DEPTH levels")
        }
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("id", "kind", "props", "children", "slot"))
        val props = mutableListOf<MtProp>()
        val propsJson = reader.optionalField("props")
        if (propsJson != null) {
            when (propsJson) {
                is CliJson.Obj -> {
                    for ((name, value) in propsJson.entries) {
                        props += MtProp(name, decodeValue(value, "$path.props.$name"))
                    }
                }

                is CliJson.Arr -> {
                    propsJson.items.forEachIndexed { index, item ->
                        val propReader = Reader(item, "$path.props[$index]")
                        propReader.requireObject()
                        propReader.rejectUnknown(setOf("name", "value"))
                        props +=
                            MtProp(
                                propReader.requiredString("name"),
                                decodeValue(propReader.requiredField("value"), "$path.props[$index].value"),
                            )
                    }
                }

                else -> {
                    throw MtDocumentDecodeException(
                        "$path.props",
                        "expected object or array but found ${propsJson.typeName()}",
                    )
                }
            }
        }
        return MtNode(
            id = MtId(reader.requiredString("id")),
            kind = reader.requiredString("kind"),
            props = props,
            children =
                reader.optionalArray("children").mapIndexed { index, item ->
                    decodeNode(item, "$path.children[$index]", depth + 1)
                },
            slot =
                reader.optionalField("slot")?.asStringOrNull()
                    ?: reader.optionalField("slot")?.let {
                        throw MtDocumentDecodeException("$path.slot", "expected string but found ${it.typeName()}")
                    },
        )
    }

    /** Encodes one node recursively. */
    public fun encodeNode(node: MtNode): CliJson =
        cliJsonObj(
            "id" to node.id.value.toCliJson(),
            "kind" to node.kind.toCliJson(),
            "slot" to node.slot?.toCliJson(),
            "props" to
                CliJson.Obj(
                    LinkedHashMap<String, CliJson>().apply {
                        for (prop in node.props) put(prop.name, encodeValue(prop.value))
                    },
                ),
            "children" to CliJson.Arr(node.children.map { encodeNode(it) }),
        )

    /** Decodes a tagged or shorthand [MtValue]. */
    public fun decodeValue(
        json: CliJson,
        path: String,
    ): MtValue =
        when (json) {
            is CliJson.Str -> {
                MtValue.Text(json.value)
            }

            is CliJson.Num -> {
                MtValue.Number(json.value)
            }

            is CliJson.Bool -> {
                MtValue.Bool(json.value)
            }

            CliJson.Null -> {
                MtValue.Null
            }

            is CliJson.Arr -> {
                MtValue.ListValue(
                    json.items.mapIndexed { index, item -> decodeValue(item, "$path[$index]") },
                )
            }

            is CliJson.Obj -> {
                decodeTaggedValue(json, path)
            }
        }

    private fun decodeTaggedValue(
        json: CliJson.Obj,
        path: String,
    ): MtValue {
        val type =
            json.entries["type"]?.asStringOrNull()
                ?: return MtValue.MapValue(
                    json.entries.mapValues { (key, value) -> decodeValue(value, "$path.$key") },
                )
        val reader = Reader(json, path)
        return when (val typeName = type) {
            "text" -> {
                MtValue.Text(reader.requiredString("value"))
            }

            "number" -> {
                MtValue.Number(
                    reader.requiredField("value").asDoubleOrNull()
                        ?: throw MtDocumentDecodeException("$path.value", "expected number"),
                )
            }

            "bool" -> {
                MtValue.Bool(
                    reader.requiredField("value").asBoolOrNull()
                        ?: throw MtDocumentDecodeException("$path.value", "expected boolean"),
                )
            }

            "color" -> {
                MtValue.Color(decodeColor(reader.requiredField("value"), "$path.value"))
            }

            "token" -> {
                MtValue.TokenRef(reader.requiredString("name"))
            }

            "binding" -> {
                MtValue.Binding(reader.requiredString("path"))
            }

            "list" -> {
                MtValue.ListValue(
                    reader.requiredArray("items").mapIndexed { index, item ->
                        decodeValue(item, "$path.items[$index]")
                    },
                )
            }

            "map" -> {
                val entries = reader.requiredField("entries")
                if (entries !is CliJson.Obj) {
                    throw MtDocumentDecodeException("$path.entries", "expected object")
                }
                MtValue.MapValue(
                    entries.entries.mapValues { (key, value) -> decodeValue(value, "$path.entries.$key") },
                )
            }

            "null" -> {
                MtValue.Null
            }

            else -> {
                throw MtDocumentDecodeException("$path.type", "unknown value type \"$type\"")
            }
        }
    }

    private fun decodeColor(
        json: CliJson,
        path: String,
    ): Long =
        when (json) {
            is CliJson.Num -> {
                json.asLongOrNull()
                    ?: throw MtDocumentDecodeException(path, "color number must be an integer ARGB value")
            }

            is CliJson.Str -> {
                parseColorString(json.value)
                    ?: throw MtDocumentDecodeException(
                        path,
                        "invalid color \"${json.value}\", expected #RRGGBB or #AARRGGBB",
                    )
            }

            else -> {
                throw MtDocumentDecodeException(
                    path,
                    "expected color string or number but found ${json.typeName()}",
                )
            }
        }

    /** Parses #RGB, #RRGGBB and #AARRGGBB into an ARGB long, or null when invalid. */
    public fun parseColorString(text: String): Long? {
        if (!text.startsWith("#")) return null
        val hex = text.substring(1)
        if (hex.isEmpty() || hex.any { it.digitToIntOrNull(16) == null }) return null
        return when (hex.length) {
            3 -> {
                val r = hex[0].digitToInt(16) * 17
                val g = hex[1].digitToInt(16) * 17
                val b = hex[2].digitToInt(16) * 17
                (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
            }

            6 -> {
                (0xFFL shl 24) or hex.toLong(16)
            }

            8 -> {
                hex.toLong(16)
            }

            else -> {
                null
            }
        }
    }

    /** Formats an ARGB long as #AARRGGBB. */
    public fun formatColor(argb: Long): String = "#" + (argb and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')

    /** Encodes a value, using shorthand scalars where they round-trip exactly. */
    public fun encodeValue(value: MtValue): CliJson =
        when (value) {
            is MtValue.Text -> {
                CliJson.Str(value.value)
            }

            is MtValue.Number -> {
                value.value.toCliJson()
            }

            is MtValue.Bool -> {
                CliJson.Bool(value.value)
            }

            is MtValue.Color -> {
                cliJsonObj(
                    "type" to "color".toCliJson(),
                    "value" to formatColor(value.argb).toCliJson(),
                )
            }

            is MtValue.TokenRef -> {
                cliJsonObj(
                    "type" to "token".toCliJson(),
                    "name" to value.name.toCliJson(),
                )
            }

            is MtValue.Binding -> {
                cliJsonObj(
                    "type" to "binding".toCliJson(),
                    "path" to value.path.toCliJson(),
                )
            }

            is MtValue.ListValue -> {
                CliJson.Arr(value.items.map { encodeValue(it) })
            }

            is MtValue.MapValue -> {
                cliJsonObj(
                    "type" to "map".toCliJson(),
                    "entries" to CliJson.Obj(value.entries.mapValues { (_, entry) -> encodeValue(entry) }),
                )
            }

            MtValue.Null -> {
                CliJson.Null
            }
        }

    /** Maximum node nesting depth accepted on decode. */
    public const val MAX_NODE_DEPTH: Int = 128

    private class Reader(
        private val json: CliJson,
        private val path: String,
    ) {
        fun requireObject() {
            if (json !is CliJson.Obj) {
                throw MtDocumentDecodeException(path, "expected object but found ${json.typeName()}")
            }
        }

        fun rejectUnknown(allowed: Set<String>) {
            for (key in json.asObjectOrEmpty().keys) {
                if (key !in allowed) {
                    throw MtDocumentDecodeException("$path.$key", "unknown field \"$key\"")
                }
            }
        }

        fun optionalField(name: String): CliJson? = json.field(name)?.takeUnless { it is CliJson.Null }

        fun requiredField(name: String): CliJson =
            json.field(name) ?: throw MtDocumentDecodeException("$path.$name", "missing required field \"$name\"")

        fun requiredString(name: String): String {
            val value = requiredField(name)
            return value.asStringOrNull()
                ?: throw MtDocumentDecodeException("$path.$name", "expected string but found ${value.typeName()}")
        }

        fun optionalString(
            name: String,
            default: String,
        ): String {
            val value = optionalField(name) ?: return default
            return value.asStringOrNull()
                ?: throw MtDocumentDecodeException("$path.$name", "expected string but found ${value.typeName()}")
        }

        fun optionalBool(
            name: String,
            default: Boolean,
        ): Boolean {
            val value = optionalField(name) ?: return default
            return value.asBoolOrNull()
                ?: throw MtDocumentDecodeException("$path.$name", "expected boolean but found ${value.typeName()}")
        }

        fun optionalInt(
            name: String,
            default: Int,
        ): Int {
            val value = optionalField(name) ?: return default
            return value.asIntOrNull()
                ?: throw MtDocumentDecodeException("$path.$name", "expected integer but found ${value.typeName()}")
        }

        fun optionalArray(name: String): List<CliJson> {
            val value = optionalField(name) ?: return emptyList()
            return (value as? CliJson.Arr)?.items
                ?: throw MtDocumentDecodeException("$path.$name", "expected array but found ${value.typeName()}")
        }

        fun requiredArray(name: String): List<CliJson> {
            val value = requiredField(name)
            return (value as? CliJson.Arr)?.items
                ?: throw MtDocumentDecodeException("$path.$name", "expected array but found ${value.typeName()}")
        }
    }
}

/** Counts every node in a tree, including the root. */
public fun MtNode.countNodes(): Int = 1 + children.sumOf { it.countNodes() }

/** Walks a tree depth-first, passing each node with its slash path. */
public fun MtNode.walk(
    path: String = kind,
    visit: (node: MtNode, path: String) -> Unit,
) {
    visit(this, path)
    children.forEachIndexed { index, child ->
        child.walk("$path/${child.kind}[$index]", visit)
    }
}

/** Finds a node by id anywhere in the tree, or null. */
public fun MtNode.findById(id: String): MtNode? {
    if (this.id.value == id) return this
    for (child in children) {
        child.findById(id)?.let { return it }
    }
    return null
}

/** Collects the set of node kinds used in the tree. */
public fun MtNode.kindsUsed(): Set<String> {
    val kinds = linkedSetOf(kind)
    for (child in children) kinds += child.kindsUsed()
    return kinds
}

/** Maximum depth of the tree, where a leaf has depth 1. */
public fun MtNode.maxDepth(): Int = if (children.isEmpty()) 1 else 1 + children.maxOf { it.maxDepth() }
