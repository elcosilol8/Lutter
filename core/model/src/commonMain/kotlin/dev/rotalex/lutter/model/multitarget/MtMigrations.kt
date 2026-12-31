package dev.rotalex.lutter.model.multitarget

/**
 * Schema version contract for stored documents.
 */
public object MtSchema {
    /**
     * Oldest schema this build can read.
     */
    public const val MIN_SUPPORTED_VERSION: Int = 0

    /**
     * Schema written by this build.
     */
    public const val CURRENT_VERSION: Int = 3

    /**
     * True when a stored version can be migrated to current.
     */
    public fun isSupported(version: Int): Boolean = version in MIN_SUPPORTED_VERSION..CURRENT_VERSION

    /**
     * Description of what changed in each schema version.
     */
    public val changelog: Map<Int, String> =
        mapOf(
            0 to "Legacy loose JSON: title props, string colors, no slots, pages instead of screens",
            1 to "Neutral IR: tagged values, screens, theme tokens, components and resources",
            2 to "Slots normalized, routes rooted, legacy prop aliases removed",
            3 to "Token names namespaced, action verbs canonical, grid columns prop renamed",
        )
}

/**
 * One applied migration step, for reporting.
 */
public data class MtMigrationStep(
    val fromVersion: Int,
    val toVersion: Int,
    val changes: List<String>,
)

/**
 * Result of migrating a document.
 */
public data class MtMigrationResult(
    val document: MtDocument,
    val steps: List<MtMigrationStep>,
) {
    /**
     * True when any migration ran.
     */
    val migrated: Boolean get() = steps.isNotEmpty()
}

/**
 * Schema migrations at JSON level for v0 and document level afterwards.
 * Migrations are pure, deterministic and idempotent at current version.
 */
public object MtMigrations {
    /**
     * Legacy prop names renamed in schema 1 and removed by schema 2.
     */
    public val legacyPropRenames: Map<String, String> =
        mapOf(
            "title" to "label",
            "caption" to "text",
            "hint" to "placeholder",
            "bg" to "background",
            "fg" to "color",
            "size" to "fontSize",
            "click" to "onClick",
            "image" to "src",
            "isChecked" to "checked",
            "isEnabled" to "enabled",
            "isVisible" to "visible",
        )

    /**
     * Legacy kind names renamed in schema 1.
     */
    public val legacyKindRenames: Map<String, String> =
        mapOf(
            "VStack" to "Column",
            "HStack" to "Row",
            "Label" to "Text",
            "Input" to "TextField",
            "Toggle" to "Switch",
            "Picture" to "Image",
            "Separator" to "Divider",
            "Loading" to "Progress",
        )

    /**
     * Migrates raw JSON to the current schema shape.
     */
    public fun migrateJson(json: MtJson): MtJson {
        val obj =
            json as? MtJson.Obj
                ?: throw MtDecodeException("Expected document object", "document")
        val version =
            obj.number("schemaVersion")?.toInt()
                ?: if (obj.entries.containsKey("pages")) 0 else 1
        if (!MtSchema.isSupported(version)) {
            throw MtDecodeException(
                "Unsupported schema version " + version +
                    ", supported " + MtSchema.MIN_SUPPORTED_VERSION +
                    " to " + MtSchema.CURRENT_VERSION,
                "document.schemaVersion",
            )
        }
        var current = obj
        if (version == 0) current = migrateV0ToV1(current)
        return current
    }

    private fun migrateV0ToV1(obj: MtJson.Obj): MtJson.Obj {
        val pages = obj.array("pages")
        val screens =
            pages.mapIndexed { index, page ->
                val pageObj = page as? MtJson.Obj ?: MtJson.Obj(emptyMap())
                val root =
                    pageObj.entries["root"] ?: pageObj.entries["tree"]
                        ?: MtJson.Obj(emptyMap())
                MtJsonBuilder.obj(
                    "id" to MtJson.Str(pageObj.string("id") ?: ("screen-" + (index + 1))),
                    "name" to MtJson.Str(pageObj.string("name") ?: ("Screen " + (index + 1))),
                    "route" to MtJson.Str(pageObj.string("route") ?: ""),
                    "root" to migrateLegacyNode(root),
                )
            }
        val themeObj = obj.obj("theme")
        val tokens =
            themeObj?.obj("tokens")?.entries?.mapValues { (_, value) ->
                migrateLegacyValue(value)
            } ?: emptyMap()
        return MtJsonBuilder.obj(
            "id" to MtJson.Str(obj.string("id") ?: "document"),
            "name" to MtJson.Str(obj.string("name") ?: "Untitled"),
            "schemaVersion" to MtJson.Num(1.0),
            "theme" to
                MtJsonBuilder.obj(
                    "name" to MtJson.Str(themeObj?.string("name") ?: "default"),
                    "dark" to MtJson.Bool(themeObj?.bool("dark") ?: false),
                    "tokens" to MtJson.Obj(tokens),
                ),
            "screens" to MtJson.Arr(screens),
            "components" to MtJson.Arr(obj.array("components").map { migrateLegacyComponent(it) }),
            "resources" to MtJson.Arr(obj.array("resources")),
        )
    }

    private fun migrateLegacyComponent(json: MtJson): MtJson {
        val obj = json as? MtJson.Obj ?: return json
        val root = obj.entries["root"] ?: MtJson.Obj(emptyMap())
        return MtJsonBuilder.obj(
            "id" to MtJson.Str(obj.string("id") ?: "component"),
            "name" to MtJson.Str(obj.string("name") ?: "Component"),
            "root" to migrateLegacyNode(root),
            "params" to MtJson.Arr(obj.array("params")),
        )
    }

    private fun migrateLegacyNode(json: MtJson): MtJson {
        val obj = json as? MtJson.Obj ?: return json
        val rawKind = obj.string("kind") ?: obj.string("type") ?: "Column"
        val kind = legacyKindRenames[rawKind] ?: MtNodeKinds.canonical(rawKind) ?: rawKind
        val legacyProps = obj.obj("props")?.entries ?: emptyMap()
        val props =
            legacyProps.entries.map { (name, value) ->
                val newName = legacyPropRenames[name] ?: name
                MtJsonBuilder.obj(
                    "name" to MtJson.Str(newName),
                    "value" to migrateLegacyValue(value),
                )
            }
        return MtJsonBuilder.obj(
            "id" to MtJson.Str(obj.string("id") ?: MtId.slug(kind).value),
            "kind" to MtJson.Str(kind),
            "props" to MtJson.Arr(props),
            "children" to MtJson.Arr(obj.array("children").map { migrateLegacyNode(it) }),
        )
    }

    private fun migrateLegacyValue(json: MtJson): MtJson =
        when (json) {
            is MtJson.Str -> {
                when {
                    MtColors.parseHex(json.value) != null -> {
                        MtJsonBuilder.obj(
                            "type" to MtJson.Str("color"),
                            "value" to MtJson.Str(MtColors.toHex(MtColors.parseHex(json.value)!!)),
                        )
                    }

                    json.value.startsWith("{") && json.value.endsWith("}") -> {
                        MtJsonBuilder.obj(
                            "type" to MtJson.Str("token"),
                            "value" to MtJson.Str(json.value.substring(1, json.value.length - 1)),
                        )
                    }

                    json.value.startsWith("$" + "{") && json.value.endsWith("}") -> {
                        MtJsonBuilder.obj(
                            "type" to MtJson.Str("binding"),
                            "value" to MtJson.Str(json.value.substring(2, json.value.length - 1)),
                        )
                    }

                    else -> {
                        MtJsonBuilder.obj(
                            "type" to MtJson.Str("text"),
                            "value" to MtJson.Str(json.value),
                        )
                    }
                }
            }

            is MtJson.Num -> {
                MtJsonBuilder.obj(
                    "type" to MtJson.Str("number"),
                    "value" to json,
                )
            }

            is MtJson.Bool -> {
                MtJsonBuilder.obj(
                    "type" to MtJson.Str("bool"),
                    "value" to json,
                )
            }

            is MtJson.Arr -> {
                MtJsonBuilder.obj(
                    "type" to MtJson.Str("list"),
                    "value" to MtJson.Arr(json.items.map { migrateLegacyValue(it) }),
                )
            }

            is MtJson.Obj -> {
                if (json.string("type") != null) {
                    json
                } else {
                    MtJsonBuilder.obj(
                        "type" to MtJson.Str("map"),
                        "value" to MtJson.Obj(json.entries.mapValues { migrateLegacyValue(it.value) }),
                    )
                }
            }

            MtJson.Null -> {
                MtJson.Obj(mapOf("type" to MtJson.Str("null")))
            }
        }

    /**
     * Migrates a decoded document to the current schema version.
     */
    public fun migrate(document: MtDocument): MtMigrationResult {
        if (!MtSchema.isSupported(document.schemaVersion)) {
            throw MtDecodeException(
                "Unsupported schema version " + document.schemaVersion,
                "document.schemaVersion",
            )
        }
        var current = document
        val steps = mutableListOf<MtMigrationStep>()
        if (current.schemaVersion < 2) {
            val changes = mutableListOf<String>()
            current = migrateV1ToV2(current, changes)
            steps.add(MtMigrationStep(1, 2, changes))
        }
        if (current.schemaVersion < 3) {
            val changes = mutableListOf<String>()
            current = migrateV2ToV3(current, changes)
            steps.add(MtMigrationStep(2, 3, changes))
        }
        return MtMigrationResult(current, steps)
    }

    private fun migrateV1ToV2(
        document: MtDocument,
        changes: MutableList<String>,
    ): MtDocument {
        fun fixNode(node: MtNode): MtNode {
            var props =
                node.props.map { prop ->
                    val renamed = legacyPropRenames[prop.name]
                    if (renamed != null && node.prop(renamed) == null) {
                        changes.add("Renamed prop " + prop.name + " to " + renamed + " on " + node.id)
                        MtProp(renamed, prop.value)
                    } else {
                        prop
                    }
                }
            val seen = mutableSetOf<String>()
            props = props.filter { seen.add(it.name) }
            val slot =
                node.slot
                    ?.trim()
                    ?.lowercase()
                    ?.ifEmpty { null }
            if (slot != node.slot) changes.add("Normalized slot on " + node.id)
            return node.copy(
                props = props,
                slot = slot,
                children = node.children.map { fixNode(it) },
            )
        }
        val screens =
            document.screens.map { screen ->
                val route = MtNormalization.normalizeRoute(screen.route)
                if (route != screen.route) {
                    changes.add("Rooted route of screen " + screen.id + " to " + route)
                }
                screen.copy(route = route, root = fixNode(screen.root))
            }
        return document.copy(
            schemaVersion = 2,
            screens = screens,
            components = document.components.map { it.copy(root = fixNode(it.root)) },
        )
    }

    private fun migrateV2ToV3(
        document: MtDocument,
        changes: MutableList<String>,
    ): MtDocument {
        val tokenRenames =
            mapOf(
                "primary" to "color.primary",
                "onPrimary" to "color.onPrimary",
                "background" to "color.background",
                "surface" to "color.surface",
                "error" to "color.error",
                "spacing" to "spacing.md",
                "radius" to "radius.md",
            )

        fun fixValue(value: MtValue): MtValue =
            when (value) {
                is MtValue.TokenRef -> {
                    val renamed = tokenRenames[value.name]
                    if (renamed != null) {
                        changes.add("Namespaced token " + value.name + " to " + renamed)
                        MtValue.TokenRef(renamed)
                    } else {
                        value
                    }
                }

                is MtValue.ListValue -> {
                    MtValue.ListValue(value.items.map { fixValue(it) })
                }

                is MtValue.MapValue -> {
                    MtValue.MapValue(value.entries.mapValues { fixValue(it.value) })
                }

                else -> {
                    value
                }
            }

        fun fixNode(node: MtNode): MtNode {
            var props =
                node.props.map { prop ->
                    var fixed = MtProp(prop.name, fixValue(prop.value))
                    if (node.kind == MtNodeKinds.GRID && prop.name == "value") {
                        changes.add("Renamed grid value to columns on " + node.id)
                        fixed = MtProp("columns", prop.value)
                    }
                    if (prop.name == MtProps.ON_CLICK && prop.value is MtValue.Text) {
                        val action = prop.value.value
                        val canonical =
                            when {
                                action.startsWith("goto:") -> "navigate:" + action.removePrefix("goto:")
                                action.startsWith("go:") -> "navigate:" + action.removePrefix("go:")
                                action == "pop" -> "back"
                                else -> action
                            }
                        if (canonical != action) {
                            changes.add("Canonicalized action " + action + " to " + canonical)
                            fixed = MtProp(prop.name, MtValue.Text(canonical))
                        }
                    }
                    fixed
                }
            val seen = mutableSetOf<String>()
            props = props.filter { seen.add(it.name) }
            return node.copy(props = props, children = node.children.map { fixNode(it) })
        }
        val theme = MtTokens.renameTokens(document.theme, tokenRenames)
        if (theme.tokens.keys != document.theme.tokens.keys) {
            changes.add("Namespaced theme tokens")
        }
        return document.copy(
            schemaVersion = 3,
            theme = theme,
            screens = document.screens.map { it.copy(root = fixNode(it.root)) },
            components = document.components.map { it.copy(root = fixNode(it.root)) },
        )
    }

    /**
     * Full pipeline: parse JSON text, migrate, decode, migrate document.
     */
    public fun loadDocument(text: String): MtMigrationResult {
        val decoded = MtJsonCodec.documentFromJson(text)
        return migrate(decoded)
    }
}
