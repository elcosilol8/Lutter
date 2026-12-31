package dev.rotalex.lutter.model.multitarget

/**
 * Expected JSON shape for stored documents, checked before decoding
 * so corrupt files produce actionable errors instead of stack traces.
 */
public object MtJsonShape {
    /**
     * One shape problem found in raw JSON.
     */
    public data class Problem(
        val path: String,
        val message: String,
    )

    /**
     * Checks raw document JSON shape.
     */
    public fun checkDocument(json: MtJson): List<Problem> {
        val problems = mutableListOf<Problem>()
        val obj = json as? MtJson.Obj
        if (obj == null) {
            problems.add(Problem("document", "Expected object, found " + json.typeName()))
            return problems
        }
        val version = obj.number("schemaVersion")?.toInt()
        if (version != null && !MtSchema.isSupported(version)) {
            problems.add(
                Problem(
                    "document.schemaVersion",
                    "Unsupported schema version " + version,
                ),
            )
        }
        if (version == 0 || obj.entries.containsKey("pages")) {
            checkArray(obj, "pages", "document", problems)
            return problems
        }
        requireString(obj, "id", "document", problems)
        requireString(obj, "name", "document", problems)
        checkArray(obj, "screens", "document", problems)
        checkArray(obj, "components", "document", problems)
        checkArray(obj, "resources", "document", problems)
        obj.entries["theme"]?.let { theme ->
            if (theme !is MtJson.Obj) {
                problems.add(Problem("document.theme", "Expected object"))
            }
        }
        obj.array("screens").forEachIndexed { index, screen ->
            checkScreen(screen, "screens[" + index + "]", problems)
        }
        obj.array("components").forEachIndexed { index, component ->
            checkComponent(component, "components[" + index + "]", problems)
        }
        obj.array("resources").forEachIndexed { index, resource ->
            val resourceObj = resource as? MtJson.Obj
            if (resourceObj == null) {
                problems.add(Problem("resources[" + index + "]", "Expected object"))
            } else {
                requireString(resourceObj, "id", "resources[" + index + "]", problems)
                requireString(resourceObj, "name", "resources[" + index + "]", problems)
            }
        }
        return problems
    }

    private fun checkScreen(
        json: MtJson,
        path: String,
        problems: MutableList<Problem>,
    ) {
        val obj = json as? MtJson.Obj
        if (obj == null) {
            problems.add(Problem(path, "Expected screen object"))
            return
        }
        requireString(obj, "id", path, problems)
        val root = obj.entries["root"]
        if (root == null) {
            problems.add(Problem(path + ".root", "Screen missing root"))
        } else {
            checkNode(root, path + ".root", problems)
        }
    }

    private fun checkComponent(
        json: MtJson,
        path: String,
        problems: MutableList<Problem>,
    ) {
        val obj = json as? MtJson.Obj
        if (obj == null) {
            problems.add(Problem(path, "Expected component object"))
            return
        }
        requireString(obj, "id", path, problems)
        requireString(obj, "name", path, problems)
        val root = obj.entries["root"]
        if (root == null) {
            problems.add(Problem(path + ".root", "Component missing root"))
        } else {
            checkNode(root, path + ".root", problems)
        }
        checkArray(obj, "params", path, problems)
    }

    /**
     * Checks raw node JSON shape recursively.
     */
    public fun checkNode(
        json: MtJson,
        path: String = "node",
    ): List<Problem> {
        val problems = mutableListOf<Problem>()
        checkNode(json, path, problems)
        return problems
    }

    private fun checkNode(
        json: MtJson,
        path: String,
        problems: MutableList<Problem>,
    ) {
        val obj = json as? MtJson.Obj
        if (obj == null) {
            problems.add(Problem(path, "Expected node object, found " + json.typeName()))
            return
        }
        requireString(obj, "id", path, problems)
        val kind = obj.string("kind")
        if (kind == null) {
            problems.add(Problem(path + ".kind", "Node missing kind"))
        } else if (!MtNodeKinds.isKnown(kind)) {
            problems.add(Problem(path + ".kind", "Unknown kind " + kind))
        }
        checkArray(obj, "props", path, problems)
        checkArray(obj, "children", path, problems)
        obj.array("props").forEachIndexed { index, prop ->
            val propObj = prop as? MtJson.Obj
            val propPath = path + ".props[" + index + "]"
            if (propObj == null) {
                problems.add(Problem(propPath, "Expected prop object"))
            } else {
                requireString(propObj, "name", propPath, problems)
                if (!propObj.entries.containsKey("value")) {
                    problems.add(Problem(propPath + ".value", "Prop missing value"))
                } else {
                    checkValue(propObj.entries.getValue("value"), propPath + ".value", problems)
                }
            }
        }
        obj.array("children").forEachIndexed { index, child ->
            checkNode(child, path + ".children[" + index + "]", problems)
        }
    }

    private fun checkValue(
        json: MtJson,
        path: String,
        problems: MutableList<Problem>,
    ) {
        if (json !is MtJson.Obj) return
        val type = json.string("type") ?: return
        val known =
            setOf(
                "text",
                "number",
                "bool",
                "color",
                "token",
                "binding",
                "list",
                "map",
                "null",
            )
        if (type !in known) {
            problems.add(Problem(path, "Unknown value type " + type))
            return
        }
        if (type != "null" && !json.entries.containsKey("value")) {
            problems.add(Problem(path, "Tagged value missing payload"))
        }
        if (type == "color") {
            val text = (json.entries["value"] as? MtJson.Str)?.value
            if (text == null || MtColors.parse(text) == null) {
                problems.add(Problem(path, "Malformed color value"))
            }
        }
    }

    private fun requireString(
        obj: MtJson.Obj,
        key: String,
        path: String,
        problems: MutableList<Problem>,
    ) {
        val value = obj.entries[key]
        if (value == null) {
            problems.add(Problem(path + "." + key, "Missing required field"))
        } else if (value !is MtJson.Str) {
            problems.add(
                Problem(path + "." + key, "Expected string, found " + value.typeName()),
            )
        } else if (value.value.isBlank()) {
            problems.add(Problem(path + "." + key, "Field must not be blank"))
        }
    }

    private fun checkArray(
        obj: MtJson.Obj,
        key: String,
        path: String,
        problems: MutableList<Problem>,
    ) {
        val value = obj.entries[key] ?: return
        if (value !is MtJson.Arr) {
            problems.add(
                Problem(path + "." + key, "Expected array, found " + value.typeName()),
            )
        }
    }

    /**
     * True when raw JSON text is a well shaped document.
     */
    public fun isWellShaped(text: String): Boolean {
        val json = MtJsonParser.parseOrNull(text) ?: return false
        return checkDocument(json).isEmpty()
    }
}

/**
 * Value level schema checks for component arguments and form data.
 */
public object MtValueSchema {
    /**
     * Checks a value against a declared type name.
     */
    public fun matchesType(
        value: MtValue,
        type: String,
    ): Boolean {
        val typeName = type
        return when (typeName) {
            "text" -> {
                value is MtValue.Text || value is MtValue.Binding
            }

            "number" -> {
                value is MtValue.Number || value is MtValue.Binding
            }

            "bool" -> {
                value is MtValue.Bool || value is MtValue.Binding
            }

            "color" -> {
                value is MtValue.Color ||
                    value is MtValue.TokenRef ||
                    value is MtValue.Binding
            }

            "list" -> {
                value is MtValue.ListValue || value is MtValue.Binding
            }

            "map" -> {
                value is MtValue.MapValue || value is MtValue.Binding
            }

            "node" -> {
                true
            }

            else -> {
                false
            }
        }
    }

    /**
     * Validates instance arguments against component params.
     */
    public fun checkArguments(
        component: MtComponent,
        arguments: Map<String, MtValue>,
    ): List<String> {
        val problems = mutableListOf<String>()
        for (param in component.params) {
            val value = arguments[param.name]
            when {
                value == null && param.required -> {
                    problems.add("Missing required argument " + param.name)
                }

                value != null && !matchesType(value, param.type) -> {
                    problems.add(
                        "Argument " + param.name + " expects " + param.type +
                            ", found " + value.typeName(),
                    )
                }
            }
        }
        val known = component.params.map { it.name }.toSet()
        for (name in arguments.keys) {
            if (name !in known && name != "component") {
                problems.add("Unknown argument " + name)
            }
        }
        return problems
    }
}
