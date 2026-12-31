package dev.rotalex.lutter.model.multitarget

/**
 * Decode failure with the JSON path that caused it.
 */
public class MtDecodeException(
    message: String,
    public val path: String,
) : IllegalArgumentException(message + " at " + path)

/**
 * Neutral JSON encoding of the whole intermediate representation.
 * Values carry a type tag so colors, tokens and bindings round trip.
 */
public object MtJsonCodec {
    /**
     * Encodes a value with its type tag.
     */
    public fun encodeValue(value: MtValue): MtJson =
        when (value) {
            is MtValue.Text -> {
                tagged("text", MtJson.Str(value.value))
            }

            is MtValue.Number -> {
                tagged("number", MtJson.Num(value.value))
            }

            is MtValue.Bool -> {
                tagged("bool", MtJson.Bool(value.value))
            }

            is MtValue.Color -> {
                tagged("color", MtJson.Str(MtColors.toHex(value.argb)))
            }

            is MtValue.TokenRef -> {
                tagged("token", MtJson.Str(value.name))
            }

            is MtValue.Binding -> {
                tagged("binding", MtJson.Str(value.path))
            }

            is MtValue.ListValue -> {
                tagged("list", MtJson.Arr(value.items.map { encodeValue(it) }))
            }

            is MtValue.MapValue -> {
                tagged(
                    "map",
                    MtJson.Obj(value.entries.mapValues { encodeValue(it.value) }),
                )
            }

            MtValue.Null -> {
                MtJson.Obj(mapOf("type" to MtJson.Str("null")))
            }
        }

    private fun tagged(
        type: String,
        payload: MtJson,
    ): MtJson = MtJson.Obj(mapOf("type" to MtJson.Str(type), "value" to payload))

    /**
     * Decodes a tagged value, also accepting bare JSON scalars.
     */
    public fun decodeValue(
        json: MtJson,
        path: String = "value",
    ): MtValue =
        when (json) {
            is MtJson.Str -> {
                MtValue.Text(json.value)
            }

            is MtJson.Num -> {
                MtValue.Number(json.value)
            }

            is MtJson.Bool -> {
                MtValue.Bool(json.value)
            }

            MtJson.Null -> {
                MtValue.Null
            }

            is MtJson.Arr -> {
                MtValue.ListValue(
                    json.items.mapIndexed { index, item -> decodeValue(item, path + "[" + index + "]") },
                )
            }

            is MtJson.Obj -> {
                val type = json.string("type")
                if (type == null) {
                    MtValue.MapValue(
                        json.entries.mapValues { (key, item) ->
                            decodeValue(item, path + "." + key)
                        },
                    )
                } else {
                    val payload = json.entries["value"]
                    val typeName = type
                    when (typeName) {
                        "text" -> {
                            MtValue.Text(requireString(payload, path))
                        }

                        "number" -> {
                            MtValue.Number(
                                (payload as? MtJson.Num)?.value
                                    ?: throw MtDecodeException("Expected number payload", path),
                            )
                        }

                        "bool" -> {
                            MtValue.Bool(
                                (payload as? MtJson.Bool)?.value
                                    ?: throw MtDecodeException("Expected bool payload", path),
                            )
                        }

                        "color" -> {
                            val text = requireString(payload, path)
                            val argb =
                                MtColors.parse(text)
                                    ?: throw MtDecodeException("Bad color " + text, path)
                            MtValue.Color(argb)
                        }

                        "token" -> {
                            MtValue.TokenRef(requireString(payload, path))
                        }

                        "binding" -> {
                            MtValue.Binding(requireString(payload, path))
                        }

                        "list" -> {
                            MtValue.ListValue(
                                (
                                    (payload as? MtJson.Arr)?.items
                                        ?: throw MtDecodeException("Expected list payload", path)
                                ).mapIndexed { index, item -> decodeValue(item, path + "[" + index + "]") },
                            )
                        }

                        "map" -> {
                            MtValue.MapValue(
                                (
                                    (payload as? MtJson.Obj)?.entries
                                        ?: throw MtDecodeException("Expected map payload", path)
                                ).mapValues { (key, item) -> decodeValue(item, path + "." + key) },
                            )
                        }

                        "null" -> {
                            MtValue.Null
                        }

                        else -> {
                            throw MtDecodeException("Unknown value type " + type, path)
                        }
                    }
                }
            }
        }

    private fun requireString(
        json: MtJson?,
        path: String,
    ): String =
        (json as? MtJson.Str)?.value
            ?: throw MtDecodeException("Expected string payload", path)

    /**
     * Encodes one node recursively.
     */
    public fun encodeNode(node: MtNode): MtJson =
        MtJsonBuilder.obj(
            "id" to MtJson.Str(node.id.value),
            "kind" to MtJson.Str(node.kind),
            "slot" to node.slot?.let { MtJson.Str(it) },
            "props" to
                MtJson.Arr(
                    node.props.map { prop ->
                        MtJsonBuilder.obj(
                            "name" to MtJson.Str(prop.name),
                            "value" to encodeValue(prop.value),
                        )
                    },
                ),
            "children" to MtJson.Arr(node.children.map { encodeNode(it) }),
        )

    /**
     * Decodes one node recursively.
     */
    public fun decodeNode(
        json: MtJson,
        path: String = "node",
    ): MtNode {
        val obj =
            json as? MtJson.Obj
                ?: throw MtDecodeException("Expected node object", path)
        val id = obj.string("id") ?: throw MtDecodeException("Node missing id", path)
        val kind = obj.string("kind") ?: throw MtDecodeException("Node missing kind", path)
        val props =
            obj.array("props").mapIndexed { index, item ->
                val propObj =
                    item as? MtJson.Obj
                        ?: throw MtDecodeException("Expected prop object", path + ".props[" + index + "]")
                val name =
                    propObj.string("name")
                        ?: throw MtDecodeException("Prop missing name", path + ".props[" + index + "]")
                val value =
                    propObj.entries["value"]
                        ?: throw MtDecodeException("Prop missing value", path + ".props[" + index + "]")
                MtProp(name, decodeValue(value, path + ".props[" + index + "].value"))
            }
        val children =
            obj.array("children").mapIndexed { index, item ->
                decodeNode(item, path + ".children[" + index + "]")
            }
        return MtNode(
            id = MtId(id),
            kind = kind,
            props = props,
            children = children,
            slot = obj.string("slot"),
        )
    }

    /**
     * Encodes a theme.
     */
    public fun encodeTheme(theme: MtTheme): MtJson =
        MtJsonBuilder.obj(
            "name" to MtJson.Str(theme.name),
            "dark" to MtJson.Bool(theme.dark),
            "tokens" to MtJson.Obj(theme.tokens.mapValues { encodeValue(it.value) }),
        )

    /**
     * Decodes a theme.
     */
    public fun decodeTheme(
        json: MtJson,
        path: String = "theme",
    ): MtTheme {
        val obj = json as? MtJson.Obj ?: throw MtDecodeException("Expected theme object", path)
        return MtTheme(
            name = obj.string("name") ?: "default",
            tokens =
                (obj.obj("tokens")?.entries ?: emptyMap())
                    .mapValues { (key, value) -> decodeValue(value, path + ".tokens." + key) },
            dark = obj.bool("dark") ?: false,
        )
    }

    /**
     * Encodes a screen.
     */
    public fun encodeScreen(screen: MtScreen): MtJson =
        MtJsonBuilder.obj(
            "id" to MtJson.Str(screen.id.value),
            "name" to MtJson.Str(screen.name),
            "route" to MtJson.Str(screen.route),
            "root" to encodeNode(screen.root),
        )

    /**
     * Decodes a screen.
     */
    public fun decodeScreen(
        json: MtJson,
        path: String = "screen",
    ): MtScreen {
        val obj = json as? MtJson.Obj ?: throw MtDecodeException("Expected screen object", path)
        val root = obj.entries["root"] ?: throw MtDecodeException("Screen missing root", path)
        return MtScreen(
            id = MtId(obj.string("id") ?: throw MtDecodeException("Screen missing id", path)),
            name = obj.string("name") ?: "",
            root = decodeNode(root, path + ".root"),
            route = obj.string("route") ?: "",
        )
    }

    /**
     * Encodes a component with its parameters.
     */
    public fun encodeComponent(component: MtComponent): MtJson =
        MtJsonBuilder.obj(
            "id" to MtJson.Str(component.id.value),
            "name" to MtJson.Str(component.name),
            "root" to encodeNode(component.root),
            "params" to
                MtJson.Arr(
                    component.params.map { param ->
                        MtJsonBuilder.obj(
                            "name" to MtJson.Str(param.name),
                            "type" to MtJson.Str(param.type),
                            "required" to MtJson.Bool(param.required),
                            "default" to param.default?.let { encodeValue(it) },
                        )
                    },
                ),
        )

    /**
     * Decodes a component.
     */
    public fun decodeComponent(
        json: MtJson,
        path: String = "component",
    ): MtComponent {
        val obj = json as? MtJson.Obj ?: throw MtDecodeException("Expected component object", path)
        val root = obj.entries["root"] ?: throw MtDecodeException("Component missing root", path)
        val params =
            obj.array("params").mapIndexed { index, item ->
                val paramObj =
                    item as? MtJson.Obj
                        ?: throw MtDecodeException("Expected param object", path + ".params[" + index + "]")
                MtParam(
                    name =
                        paramObj.string("name")
                            ?: throw MtDecodeException("Param missing name", path + ".params[" + index + "]"),
                    type = paramObj.string("type") ?: "text",
                    default =
                        paramObj.entries["default"]?.let {
                            decodeValue(it, path + ".params[" + index + "].default")
                        },
                    required = paramObj.bool("required") ?: false,
                )
            }
        return MtComponent(
            id = MtId(obj.string("id") ?: throw MtDecodeException("Component missing id", path)),
            name = obj.string("name") ?: "",
            root = decodeNode(root, path + ".root"),
            params = params,
        )
    }

    /**
     * Encodes a resource.
     */
    public fun encodeResource(resource: MtResource): MtJson =
        MtJsonBuilder.obj(
            "id" to MtJson.Str(resource.id.value),
            "kind" to MtJson.Str(resource.kind),
            "name" to MtJson.Str(resource.name),
            "value" to MtJson.Str(resource.value),
        )

    /**
     * Decodes a resource.
     */
    public fun decodeResource(
        json: MtJson,
        path: String = "resource",
    ): MtResource {
        val obj = json as? MtJson.Obj ?: throw MtDecodeException("Expected resource object", path)
        return MtResource(
            id = MtId(obj.string("id") ?: throw MtDecodeException("Resource missing id", path)),
            kind = obj.string("kind") ?: "string",
            name = obj.string("name") ?: "",
            value = obj.string("value") ?: "",
        )
    }

    /**
     * Encodes a whole document.
     */
    public fun encodeDocument(document: MtDocument): MtJson =
        MtJsonBuilder.obj(
            "id" to MtJson.Str(document.id.value),
            "name" to MtJson.Str(document.name),
            "schemaVersion" to MtJson.Num(document.schemaVersion.toDouble()),
            "theme" to encodeTheme(document.theme),
            "screens" to MtJson.Arr(document.screens.map { encodeScreen(it) }),
            "components" to MtJson.Arr(document.components.map { encodeComponent(it) }),
            "resources" to MtJson.Arr(document.resources.map { encodeResource(it) }),
        )

    /**
     * Decodes a whole document without migrating it.
     */
    public fun decodeDocument(json: MtJson): MtDocument {
        val obj =
            json as? MtJson.Obj
                ?: throw MtDecodeException("Expected document object", "document")
        return MtDocument(
            id = MtId(obj.string("id") ?: throw MtDecodeException("Document missing id", "document")),
            name = obj.string("name") ?: "",
            schemaVersion = obj.number("schemaVersion")?.toInt() ?: 1,
            screens =
                obj.array("screens").mapIndexed { index, item ->
                    decodeScreen(item, "screens[" + index + "]")
                },
            theme = obj.entries["theme"]?.let { decodeTheme(it) } ?: MtTheme("default"),
            components =
                obj.array("components").mapIndexed { index, item ->
                    decodeComponent(item, "components[" + index + "]")
                },
            resources =
                obj.array("resources").mapIndexed { index, item ->
                    decodeResource(item, "resources[" + index + "]")
                },
        )
    }

    /**
     * Serializes a document to pretty JSON text.
     */
    public fun documentToJson(
        document: MtDocument,
        pretty: Boolean = true,
    ): String {
        val json = encodeDocument(document)
        return if (pretty) MtJsonWriter.writePretty(json) else MtJsonWriter.writeCompact(json)
    }

    /**
     * Parses and decodes a document, migrating older schemas first.
     */
    public fun documentFromJson(text: String): MtDocument {
        val json = MtJsonParser.parse(text)
        val migrated = MtMigrations.migrateJson(json)
        return decodeDocument(migrated)
    }

    /**
     * Canonical JSON text of a document, for storage and hashing.
     */
    public fun canonicalDocumentJson(document: MtDocument): String =
        MtJsonWriter.writeCanonical(
            encodeDocument(MtNormalization.normalizeDocument(document)),
        )

    /**
     * Checksum of the canonical document form.
     */
    public fun documentChecksum(document: MtDocument): String = MtHashing.fingerprint(canonicalDocumentJson(document))
}
