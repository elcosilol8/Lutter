
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Android resource reference parsing, validation and values file emission.
 *
 * Resource types understood by the deepening emitters.
 */
public val deepXmlResourceTypes: Set<String> =
    setOf(
        "anim",
        "animator",
        "array",
        "attr",
        "bool",
        "color",
        "dimen",
        "drawable",
        "font",
        "fraction",
        "id",
        "integer",
        "interpolator",
        "layout",
        "menu",
        "mipmap",
        "navigation",
        "plurals",
        "raw",
        "string",
        "style",
        "transition",
        "xml",
    )

/**
 * A parsed Android resource reference such as `@string/app_name` or `?attr/colorPrimary`.
 *
 * @property type resource type segment.
 * @property name resource entry name.
 * @property packageName owning package for fully qualified references, empty for local ones.
 * @property createsId true for `@+id/name` references that declare the id.
 * @property themeAttribute true for `?attr/name` theme attribute references.
 */
public data class DeepXmlResourceRef(
    val type: String,
    val name: String,
    val packageName: String = "",
    val createsId: Boolean = false,
    val themeAttribute: Boolean = false,
) {
    /** Renders the reference back in its original form. */
    public fun render(): String {
        val prefix =
            when {
                themeAttribute -> "?"
                createsId -> "@+"
                else -> "@"
            }
        val pkg = if (packageName.isEmpty()) "" else "$packageName:"
        return prefix + pkg + type + "/" + name
    }

    /** Renders the reference as an `R.type.name` field access. */
    public fun renderRField(): String = "R.$type.$name"
}

/** Parses a resource reference, returning null when the text is not one. */
public fun deepXmlParseResourceRef(raw: String): DeepXmlResourceRef? {
    val text = raw.trim()
    if (text.startsWith("R.")) {
        val parts = text.split('.')
        if (parts.size != 3 || parts.any { it.isEmpty() }) return null
        return DeepXmlResourceRef(parts[1], parts[2])
    }
    if (!text.startsWith("@") && !text.startsWith("?")) return null
    val themeAttribute = text.startsWith("?")
    var rest = text.substring(1)
    var createsId = false
    if (rest.startsWith("+")) {
        createsId = true
        rest = rest.substring(1)
    }
    var packageName = ""
    if (':' in rest) {
        val split = rest.split(':', limit = 2)
        packageName = split[0]
        rest = split[1]
    }
    val slash = rest.indexOf('/')
    if (slash <= 0 || slash == rest.lastIndex) {
        if (themeAttribute && rest.isNotEmpty() && rest.none { it.isWhitespace() }) {
            return DeepXmlResourceRef("attr", rest, packageName, themeAttribute = true)
        }
        return null
    }
    val type = rest.substring(0, slash)
    val name = rest.substring(slash + 1)
    if (name.any { it.isWhitespace() }) return null
    return DeepXmlResourceRef(type, name, packageName, createsId, themeAttribute)
}

/** True when [raw] parses as a resource reference. */
public fun deepXmlIsResourceRef(raw: String): Boolean = deepXmlParseResourceRef(raw) != null

/** Validates a list of raw resource references. */
public fun deepXmlValidateResourceRefs(
    values: List<String>,
    prop: String = "",
): List<DeepXmlDiagnostic> {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    for (value in values) {
        val ref = deepXmlParseResourceRef(value)
        when {
            ref == null && (value.startsWith("@") || value.startsWith("?")) -> {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "resource.malformed",
                        message = "Malformed resource reference: $value",
                        prop = prop,
                    )
            }

            ref != null && ref.type !in deepXmlResourceTypes -> {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "resource.unknownType",
                        message = "Unknown resource type '${ref.type}' in $value",
                        severity = DeepXmlSeverity.WARNING,
                        prop = prop,
                    )
            }

            ref != null &&
                !deepXmlIsValidResourceName(ref.name) &&
                !(ref.type == "style" && ref.name.all { it.isLetterOrDigit() || it == '_' || it == '.' }) -> {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "resource.invalidName",
                        message = "Invalid resource entry name '${ref.name}' in $value",
                        prop = prop,
                    )
            }
        }
    }
    return diagnostics
}

/** Collects every distinct resource reference in a list of raw values, sorted. */
public fun deepXmlCollectResourceRefs(values: List<String>): List<DeepXmlResourceRef> =
    values
        .mapNotNull { deepXmlParseResourceRef(it) }
        .distinctBy { it.render() }
        .sortedWith(compareBy<DeepXmlResourceRef> { it.type }.thenBy { it.name })

/** Collects every resource reference used by an XML document, sorted. */
public fun deepXmlCollectDocumentRefs(source: String): List<DeepXmlResourceRef> {
    val root = deepXmlParse(source) ?: return emptyList()
    val values = mutableListOf<String>()

    fun visit(element: DeepXmlElement) {
        for ((_, value) in element.attrs) values += value
        for (child in element.children) visit(child)
    }
    visit(root)
    return deepXmlCollectResourceRefs(values)
}

/** Resolves a color value that may be hex, a color resource or a theme attribute. */
public fun deepXmlResolveColorValue(raw: String): String {
    val text = raw.trim()
    return when {
        text.startsWith("#") -> {
            deepXmlNormalizeColor(text)
        }

        deepXmlIsResourceRef(text) -> {
            text
        }

        text.startsWith("color") || text.startsWith("android:color") -> {
            "?attr/$text"
        }

        else -> {
            deepXmlNormalizeColor(text)
        }
    }
}

/** Resolves a dimension value that may be numeric dp, a dimen resource or a theme attr. */
public fun deepXmlResolveDimensionValue(raw: String): String {
    val text = raw.trim()
    val numeric = text.toFloatOrNull()
    return when {
        numeric != null -> deepXmlDp(numeric)
        deepXmlIsResourceRef(text) -> text
        text.endsWith("dp") || text.endsWith("sp") || text.endsWith("px") -> text
        else -> text
    }
}

/** Emits a `strings.xml` values document from name to value entries, sorted by name. */
public fun deepXmlEmitStrings(
    entries: Map<String, String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val children =
        entries.entries.sortedBy { it.key }.map { (name, value) ->
            val safeName = deepXmlSanitizeResourceName(name, "string")
            if (safeName != name) {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "resource.name.sanitized",
                        message = "String name '$name' sanitized to '$safeName'",
                        severity = DeepXmlSeverity.WARNING,
                        prop = name,
                    )
            }
            DeepXmlElement("string", listOf("name" to safeName), text = value)
        }
    val root =
        DeepXmlElement(
            "resources",
            deepXmlRootNamespaces(includeApp = false),
            children,
        )
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/** Emits a `colors.xml` values document from name to hex entries, sorted by name. */
public fun deepXmlEmitColors(
    entries: Map<String, String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val children =
        entries.entries.sortedBy { it.key }.map { (name, value) ->
            if (!deepXmlIsHexColor(value) && !deepXmlIsResourceRef(value)) {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "resource.color.invalid",
                        message = "Color '$name' has an invalid value: $value",
                        prop = name,
                    )
            }
            DeepXmlElement(
                "color",
                listOf("name" to deepXmlSanitizeResourceName(name, "color")),
                text = deepXmlResolveColorValue(value),
            )
        }
    val root =
        DeepXmlElement(
            "resources",
            deepXmlRootNamespaces(includeApp = false),
            children,
        )
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/** Emits a `dimens.xml` values document from name to dp entries, sorted by name. */
public fun deepXmlEmitDimens(
    entries: Map<String, Float>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val children =
        entries.entries.sortedBy { it.key }.map { (name, value) ->
            DeepXmlElement(
                "dimen",
                listOf("name" to deepXmlSanitizeResourceName(name, "dimen")),
                text = deepXmlDp(value),
            )
        }
    val root =
        DeepXmlElement(
            "resources",
            deepXmlRootNamespaces(includeApp = false),
            children,
        )
    return DeepXmlSnippet(deepXmlLayoutDocument(deepXmlRender(root, options), options))
}

/** Emits a string array resource. */
public fun deepXmlEmitStringArray(
    name: String,
    items: List<String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val children = items.map { item -> DeepXmlElement("item", text = item) }
    val array =
        DeepXmlElement(
            "string-array",
            listOf("name" to deepXmlSanitizeResourceName(name, "array")),
            children,
        )
    val root =
        DeepXmlElement(
            "resources",
            deepXmlRootNamespaces(includeApp = false),
            listOf(array),
        )
    return DeepXmlSnippet(deepXmlLayoutDocument(deepXmlRender(root, options), options))
}

/** Emits a plurals resource from quantity to text entries in canonical quantity order. */
public fun deepXmlEmitPlurals(
    name: String,
    quantities: Map<String, String>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val order = listOf("zero", "one", "two", "few", "many", "other")
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    if ("other" !in quantities) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "resource.plurals.missingOther",
                message = "Plurals '$name' must define the other quantity",
                prop = name,
            )
    }
    val children =
        order.filter { it in quantities }.map { quantity ->
            DeepXmlElement(
                "item",
                listOf("quantity" to quantity),
                text = quantities.getValue(quantity),
            )
        }
    val plurals =
        DeepXmlElement(
            "plurals",
            listOf("name" to deepXmlSanitizeResourceName(name, "plurals")),
            children,
        )
    val root =
        DeepXmlElement(
            "resources",
            deepXmlRootNamespaces(includeApp = false),
            listOf(plurals),
        )
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/** Emits an integer or boolean values document entry set. */
public fun deepXmlEmitScalarValues(
    booleans: Map<String, Boolean>,
    integers: Map<String, Int>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val children = mutableListOf<DeepXmlElement>()
    for ((name, value) in booleans.entries.sortedBy { it.key }) {
        children +=
            DeepXmlElement(
                "bool",
                listOf("name" to deepXmlSanitizeResourceName(name, "bool")),
                text = value.toString(),
            )
    }
    for ((name, value) in integers.entries.sortedBy { it.key }) {
        children +=
            DeepXmlElement(
                "integer",
                listOf("name" to deepXmlSanitizeResourceName(name, "integer")),
                text = value.toString(),
            )
    }
    val root =
        DeepXmlElement(
            "resources",
            deepXmlRootNamespaces(includeApp = false),
            children,
        )
    return DeepXmlSnippet(deepXmlLayoutDocument(deepXmlRender(root, options), options))
}
