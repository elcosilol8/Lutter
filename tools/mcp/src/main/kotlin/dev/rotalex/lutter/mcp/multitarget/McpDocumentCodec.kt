@file:Suppress("ktlint:standard:max-line-length")

package dev.rotalex.lutter.mcp.multitarget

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
public class McpDocumentDecodeException(
    /** JSON path such as screens[0].root.children[2].kind. */
    public val path: String,
    message: String,
) : Exception("$path: $message")

/**
 * Neutral JSON encoding of [MtDocument] exchanged through MCP tools.
 *
 * Values are tagged objects so every [MtValue] variant round-trips exactly:
 * text, number, bool, color (ARGB as an unsigned hex string or a long),
 * token, binding, list, map and null. Plain JSON scalars are also accepted
 * on decode as shorthand for text, number and bool, which keeps hand-written
 * documents short. Unknown fields are rejected so typos fail loudly.
 */
public object McpDocumentCodec {
    /** Highest schema version this codec can read. */
    public const val MAX_SCHEMA_VERSION: Int = 1

    /** Decodes a document from JSON text. */
    public fun decodeText(text: String): MtDocument = decode(McpJsonParser.parse(text))

    /** Encodes a document to pretty JSON text with a trailing newline. */
    public fun encodeText(document: MtDocument): String = McpJsonWriter.write(encode(document), pretty = true) + "\n"

    /** Decodes a document from a parsed JSON value. */
    public fun decode(json: McpJson): MtDocument {
        val reader = Reader(json, "$")
        reader.requireObject()
        reader.rejectUnknown(
            setOf(
                "id",
                "name",
                "schemaVersion",
                "screens",
                "theme",
                "components",
                "resources",
            ),
        )
        val schemaVersion = reader.optionalInt("schemaVersion", 1)
        if (schemaVersion < 1 || schemaVersion > MAX_SCHEMA_VERSION) {
            throw McpDocumentDecodeException(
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
    public fun encode(document: MtDocument): McpJson =
        mcpJsonObj(
            "id" to document.id.value.toMcpJson(),
            "name" to document.name.toMcpJson(),
            "schemaVersion" to document.schemaVersion.toMcpJson(),
            "screens" to McpJson.Arr(document.screens.map { encodeScreen(it) }),
            "theme" to encodeTheme(document.theme),
            "components" to McpJson.Arr(document.components.map { encodeComponent(it) }),
            "resources" to McpJson.Arr(document.resources.map { encodeResource(it) }),
        )

    private fun decodeScreen(
        json: McpJson,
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

    private fun encodeScreen(screen: MtScreen): McpJson =
        mcpJsonObj(
            "id" to screen.id.value.toMcpJson(),
            "name" to screen.name.toMcpJson(),
            "route" to screen.route.takeIf { it.isNotEmpty() }?.toMcpJson(),
            "root" to encodeNode(screen.root),
        )

    private fun decodeTheme(
        json: McpJson,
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

    private fun encodeTheme(theme: MtTheme): McpJson =
        mcpJsonObj(
            "name" to theme.name.toMcpJson(),
            "dark" to theme.dark.toMcpJson(),
            "tokens" to McpJson.Obj(theme.tokens.mapValues { (_, value) -> encodeValue(value) }),
        )

    private fun decodeComponent(
        json: McpJson,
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

    private fun encodeComponent(component: MtComponent): McpJson =
        mcpJsonObj(
            "id" to component.id.value.toMcpJson(),
            "name" to component.name.toMcpJson(),
            "params" to McpJson.Arr(component.params.map { encodeParam(it) }),
            "root" to encodeNode(component.root),
        )

    private fun decodeParam(
        json: McpJson,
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

    private fun encodeParam(param: MtParam): McpJson =
        mcpJsonObj(
            "name" to param.name.toMcpJson(),
            "type" to param.type.toMcpJson(),
            "required" to param.required.toMcpJson(),
            "default" to param.default?.let { encodeValue(it) },
        )

    private fun decodeResource(
        json: McpJson,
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

    private fun encodeResource(resource: MtResource): McpJson =
        mcpJsonObj(
            "id" to resource.id.value.toMcpJson(),
            "kind" to resource.kind.toMcpJson(),
            "name" to resource.name.toMcpJson(),
            "value" to resource.value.toMcpJson(),
        )

    /** Decodes one node recursively, guarding against pathological depth. */
    public fun decodeNode(
        json: McpJson,
        path: String,
        depth: Int = 0,
    ): MtNode {
        if (depth > MAX_NODE_DEPTH) {
            throw McpDocumentDecodeException(path, "node nesting deeper than $MAX_NODE_DEPTH levels")
        }
        val reader = Reader(json, path)
        reader.requireObject()
        reader.rejectUnknown(setOf("id", "kind", "props", "children", "slot"))
        val props = mutableListOf<MtProp>()
        val propsJson = reader.optionalField("props")
        if (propsJson != null) {
            when (propsJson) {
                is McpJson.Obj -> {
                    for ((name, value) in propsJson.entries) {
                        props += MtProp(name, decodeValue(value, "$path.props.$name"))
                    }
                }

                is McpJson.Arr -> {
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
                    throw McpDocumentDecodeException(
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
                        throw McpDocumentDecodeException("$path.slot", "expected string but found ${it.typeName()}")
                    },
        )
    }

    /** Encodes one node recursively. */
    public fun encodeNode(node: MtNode): McpJson =
        mcpJsonObj(
            "id" to node.id.value.toMcpJson(),
            "kind" to node.kind.toMcpJson(),
            "slot" to node.slot?.toMcpJson(),
            "props" to
                McpJson.Obj(
                    LinkedHashMap<String, McpJson>().apply {
                        for (prop in node.props) put(prop.name, encodeValue(prop.value))
                    },
                ),
            "children" to McpJson.Arr(node.children.map { encodeNode(it) }),
        )

    /** Decodes a tagged or shorthand [MtValue]. */
    public fun decodeValue(
        json: McpJson,
        path: String,
    ): MtValue =
        when (json) {
            is McpJson.Str -> {
                MtValue.Text(json.value)
            }

            is McpJson.Num -> {
                MtValue.Number(json.value)
            }

            is McpJson.Bool -> {
                MtValue.Bool(json.value)
            }

            McpJson.Null -> {
                MtValue.Null
            }

            is McpJson.Arr -> {
                MtValue.ListValue(
                    json.items.mapIndexed { index, item -> decodeValue(item, "$path[$index]") },
                )
            }

            is McpJson.Obj -> {
                decodeTaggedValue(json, path)
            }
        }

    private fun decodeTaggedValue(
        json: McpJson.Obj,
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
                        ?: throw McpDocumentDecodeException("$path.value", "expected number"),
                )
            }

            "bool" -> {
                MtValue.Bool(
                    reader.requiredField("value").asBoolOrNull()
                        ?: throw McpDocumentDecodeException("$path.value", "expected boolean"),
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
                if (entries !is McpJson.Obj) {
                    throw McpDocumentDecodeException("$path.entries", "expected object")
                }
                MtValue.MapValue(
                    entries.entries.mapValues { (key, value) -> decodeValue(value, "$path.entries.$key") },
                )
            }

            "null" -> {
                MtValue.Null
            }

            else -> {
                throw McpDocumentDecodeException("$path.type", "unknown value type \"$type\"")
            }
        }
    }

    private fun decodeColor(
        json: McpJson,
        path: String,
    ): Long =
        when (json) {
            is McpJson.Num -> {
                json.asLongOrNull()
                    ?: throw McpDocumentDecodeException(path, "color number must be an integer ARGB value")
            }

            is McpJson.Str -> {
                parseColorString(json.value)
                    ?: throw McpDocumentDecodeException(
                        path,
                        "invalid color \"${json.value}\", expected #RRGGBB or #AARRGGBB",
                    )
            }

            else -> {
                throw McpDocumentDecodeException(path, "expected color string or number but found ${json.typeName()}")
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
    public fun encodeValue(value: MtValue): McpJson =
        when (value) {
            is MtValue.Text -> {
                McpJson.Str(value.value)
            }

            is MtValue.Number -> {
                value.value.toMcpJson()
            }

            is MtValue.Bool -> {
                McpJson.Bool(value.value)
            }

            is MtValue.Color -> {
                mcpJsonObj(
                    "type" to "color".toMcpJson(),
                    "value" to formatColor(value.argb).toMcpJson(),
                )
            }

            is MtValue.TokenRef -> {
                mcpJsonObj(
                    "type" to "token".toMcpJson(),
                    "name" to value.name.toMcpJson(),
                )
            }

            is MtValue.Binding -> {
                mcpJsonObj(
                    "type" to "binding".toMcpJson(),
                    "path" to value.path.toMcpJson(),
                )
            }

            is MtValue.ListValue -> {
                McpJson.Arr(value.items.map { encodeValue(it) })
            }

            is MtValue.MapValue -> {
                mcpJsonObj(
                    "type" to "map".toMcpJson(),
                    "entries" to McpJson.Obj(value.entries.mapValues { (_, entry) -> encodeValue(entry) }),
                )
            }

            MtValue.Null -> {
                McpJson.Null
            }
        }

    /** Maximum node nesting depth accepted on decode. */
    public const val MAX_NODE_DEPTH: Int = 128

    private class Reader(
        private val json: McpJson,
        private val path: String,
    ) {
        fun requireObject() {
            if (json !is McpJson.Obj) {
                throw McpDocumentDecodeException(path, "expected object but found ${json.typeName()}")
            }
        }

        fun rejectUnknown(allowed: Set<String>) {
            for (key in json.asObjectOrEmpty().keys) {
                if (key !in allowed) {
                    throw McpDocumentDecodeException("$path.$key", "unknown field \"$key\"")
                }
            }
        }

        fun optionalField(name: String): McpJson? = json.field(name)?.takeUnless { it is McpJson.Null }

        fun requiredField(name: String): McpJson =
            json.field(name) ?: throw McpDocumentDecodeException("$path.$name", "missing required field \"$name\"")

        fun requiredString(name: String): String {
            val value = requiredField(name)
            return value.asStringOrNull()
                ?: throw McpDocumentDecodeException("$path.$name", "expected string but found ${value.typeName()}")
        }

        fun optionalString(
            name: String,
            default: String,
        ): String {
            val value = optionalField(name) ?: return default
            return value.asStringOrNull()
                ?: throw McpDocumentDecodeException("$path.$name", "expected string but found ${value.typeName()}")
        }

        fun optionalBool(
            name: String,
            default: Boolean,
        ): Boolean {
            val value = optionalField(name) ?: return default
            return value.asBoolOrNull()
                ?: throw McpDocumentDecodeException("$path.$name", "expected boolean but found ${value.typeName()}")
        }

        fun optionalInt(
            name: String,
            default: Int,
        ): Int {
            val value = optionalField(name) ?: return default
            return value.asIntOrNull()
                ?: throw McpDocumentDecodeException("$path.$name", "expected integer but found ${value.typeName()}")
        }

        fun optionalArray(name: String): List<McpJson> {
            val value = optionalField(name) ?: return emptyList()
            return (value as? McpJson.Arr)?.items
                ?: throw McpDocumentDecodeException("$path.$name", "expected array but found ${value.typeName()}")
        }

        fun requiredArray(name: String): List<McpJson> {
            val value = requiredField(name)
            return (value as? McpJson.Arr)?.items
                ?: throw McpDocumentDecodeException("$path.$name", "expected array but found ${value.typeName()}")
        }
    }
}
