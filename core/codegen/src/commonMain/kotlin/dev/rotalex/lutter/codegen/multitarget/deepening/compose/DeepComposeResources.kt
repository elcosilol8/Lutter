
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Android resource reference resolution into Compose resource calls.
 *
 * Kinds of Android resources the Compose emitters can reference.
 */
public enum class DeepResourceKind {
    STRING,
    PLURALS,
    STRING_ARRAY,
    DRAWABLE,
    MIPMAP,
    COLOR,
    DIMEN,
    FONT,
    RAW,
    LAYOUT,
    ID,
    UNKNOWN,
}

/**
 * A parsed Android resource reference such as `@string/app_name` or `R.drawable.logo`.
 *
 * @property kind resource kind derived from the type segment.
 * @property type raw type segment as written.
 * @property name resource entry name.
 * @property packageName owning package for fully qualified references, empty for local ones.
 * @property createsId true for `@+id/name` references that declare the id.
 */
public data class DeepResourceRef(
    val kind: DeepResourceKind,
    val type: String,
    val name: String,
    val packageName: String = "",
    val createsId: Boolean = false,
) {
    /** Renders the reference back in `@type/name` form. */
    public fun render(): String {
        val plus = if (createsId) "+" else ""
        val prefix = if (packageName.isEmpty()) "" else "$packageName:"
        return "@$plus$prefix$type/$name"
    }

    /** Renders the reference as an `R.type.name` field access. */
    public fun renderRField(): String = "R.$type.$name"
}

/** Maps a raw resource type segment to its [DeepResourceKind]. */
public fun deepResourceKindOf(type: String): DeepResourceKind {
    val typeName = type
    return when (typeName) {
        "string" -> DeepResourceKind.STRING
        "plurals" -> DeepResourceKind.PLURALS
        "array" -> DeepResourceKind.STRING_ARRAY
        "drawable" -> DeepResourceKind.DRAWABLE
        "mipmap" -> DeepResourceKind.MIPMAP
        "color" -> DeepResourceKind.COLOR
        "dimen" -> DeepResourceKind.DIMEN
        "font" -> DeepResourceKind.FONT
        "raw" -> DeepResourceKind.RAW
        "layout" -> DeepResourceKind.LAYOUT
        "id" -> DeepResourceKind.ID
        else -> DeepResourceKind.UNKNOWN
    }
}

/**
 * Parses a resource reference in `@type/name`, `@+id/name`, `?attr/name` or `R.type.name`
 * form. Returns null when the text is not a recognizable reference.
 */
public fun deepParseResourceRef(raw: String): DeepResourceRef? {
    val text = raw.trim()
    if (text.startsWith("R.")) {
        val parts = text.split('.')
        if (parts.size != 3 || parts.any { it.isEmpty() }) return null
        return DeepResourceRef(deepResourceKindOf(parts[1]), parts[1], parts[2])
    }
    if (text.startsWith("@") || text.startsWith("?")) {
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
        if (slash <= 0 || slash == rest.lastIndex) return null
        val type = rest.substring(0, slash)
        val name = rest.substring(slash + 1)
        if (name.any { it.isWhitespace() }) return null
        return DeepResourceRef(deepResourceKindOf(type), type, name, packageName, createsId)
    }
    return null
}

/** True when [raw] parses as a resource reference. */
public fun deepIsResourceRef(raw: String): Boolean = deepParseResourceRef(raw) != null

/** Validates a resource entry name: lowercase letters, digits, underscores and dots. */
public fun deepIsValidResourceName(name: String): Boolean {
    if (name.isEmpty()) return false
    if (!name.first().isLowerCase() && name.first() != '_') return false
    return name.all { it.isLowerCase() || it.isDigit() || it == '_' || it == '.' }
}

/** Sanitizes arbitrary text into a valid Android resource entry name. */
public fun deepSanitizeResourceName(
    raw: String,
    fallback: String = "resource",
): String {
    val snake = deepToSnakeCase(raw)
    val cleaned =
        snake
            .filter { it.isLowerCase() || it.isDigit() || it == '_' }
            .trim('_')
    val candidate = cleaned.ifEmpty { fallback }
    return if (candidate.first().isDigit()) "res_$candidate" else candidate
}

/**
 * Resolves a resource reference to the Compose expression that loads it.
 *
 * Strings become `stringResource`, drawables become `painterResource`, colors become
 * `colorResource` and dimensions become `dimensionResource`. Unknown kinds fall back to
 * the plain `R` field so the generated code still names the intended resource.
 */
public fun deepResolveResourceExpression(raw: String): String {
    val ref = deepParseResourceRef(raw) ?: return deepStringLiteral(raw)
    return when (ref.kind) {
        DeepResourceKind.STRING -> {
            "stringResource(${ref.renderRField()})"
        }

        DeepResourceKind.PLURALS -> {
            "pluralStringResource(${ref.renderRField()}, 1)"
        }

        DeepResourceKind.STRING_ARRAY -> {
            "stringArrayResource(${ref.renderRField()})"
        }

        DeepResourceKind.DRAWABLE, DeepResourceKind.MIPMAP -> {
            "painterResource(${ref.renderRField()})"
        }

        DeepResourceKind.COLOR -> {
            "colorResource(${ref.renderRField()})"
        }

        DeepResourceKind.DIMEN -> {
            "dimensionResource(${ref.renderRField()})"
        }

        DeepResourceKind.FONT -> {
            "FontFamily(Font(${ref.renderRField()}))"
        }

        else -> {
            ref.renderRField()
        }
    }
}

/** Imports required by the expression produced for [raw]. */
public fun deepResourceImports(raw: String): Set<String> {
    val ref = deepParseResourceRef(raw) ?: return emptySet()
    return when (ref.kind) {
        DeepResourceKind.STRING -> {
            setOf("androidx.compose.ui.res.stringResource")
        }

        DeepResourceKind.PLURALS -> {
            setOf("androidx.compose.ui.res.pluralStringResource")
        }

        DeepResourceKind.STRING_ARRAY -> {
            setOf("androidx.compose.ui.res.stringArrayResource")
        }

        DeepResourceKind.DRAWABLE, DeepResourceKind.MIPMAP -> {
            setOf("androidx.compose.ui.res.painterResource")
        }

        DeepResourceKind.COLOR -> {
            setOf("androidx.compose.ui.res.colorResource")
        }

        DeepResourceKind.DIMEN -> {
            setOf("androidx.compose.ui.res.dimensionResource")
        }

        DeepResourceKind.FONT -> {
            setOf(
                "androidx.compose.ui.text.font.Font",
                "androidx.compose.ui.text.font.FontFamily",
            )
        }

        else -> {
            emptySet()
        }
    }
}

/** Resolves a text value that may be a literal, a `@string` reference or a binding name. */
public fun deepResolveTextExpression(raw: String): String =
    when {
        deepIsResourceRef(raw) -> {
            deepResolveResourceExpression(raw)
        }

        raw.startsWith("{") && raw.endsWith("}") -> {
            deepSanitizeIdentifier(raw.substring(1, raw.length - 1), "text")
        }

        else -> {
            deepStringLiteral(raw)
        }
    }

/** Resolves an image source that may be a drawable reference, a URL or a binding name. */
public fun deepResolveImageExpression(raw: String): String =
    when {
        deepIsResourceRef(raw) -> {
            deepResolveResourceExpression(raw)
        }

        raw.startsWith("http") -> {
            "rememberAsyncImagePainter(" + deepStringLiteral(raw) + ")"
        }

        raw.startsWith("{") && raw.endsWith("}") -> {
            deepSanitizeIdentifier(raw.substring(1, raw.length - 1), "image")
        }

        else -> {
            "painterResource(R.drawable." + deepSanitizeResourceName(raw) + ")"
        }
    }

/** Resolves a color value that may be hex, a `@color` reference or a theme role name. */
public fun deepResolveColorExpression(raw: String): String {
    val text = raw.trim()
    val themeRoles =
        setOf(
            "primary",
            "onPrimary",
            "primaryContainer",
            "onPrimaryContainer",
            "secondary",
            "onSecondary",
            "secondaryContainer",
            "onSecondaryContainer",
            "tertiary",
            "onTertiary",
            "tertiaryContainer",
            "onTertiaryContainer",
            "error",
            "onError",
            "errorContainer",
            "onErrorContainer",
            "background",
            "onBackground",
            "surface",
            "onSurface",
            "surfaceVariant",
            "onSurfaceVariant",
            "outline",
            "outlineVariant",
            "inverseSurface",
            "inverseOnSurface",
            "inversePrimary",
            "scrim",
        )
    return when {
        text.startsWith("#") -> deepColorLiteral(text)
        deepIsResourceRef(text) -> deepResolveResourceExpression(text)
        text in themeRoles -> "MaterialTheme.colorScheme.$text"
        text.startsWith("MaterialTheme.") || text.startsWith("Color.") -> text
        else -> deepColorLiteral(text)
    }
}

/** Imports required by the color expression produced for [raw]. */
public fun deepColorImports(raw: String): Set<String> {
    val text = raw.trim()
    return when {
        text.startsWith("#") -> setOf("androidx.compose.ui.graphics.Color")
        deepIsResourceRef(text) -> deepResourceImports(text)
        text.startsWith("Color.") -> setOf("androidx.compose.ui.graphics.Color")
        else -> setOf("androidx.compose.material3.MaterialTheme")
    }
}

/** Collects every distinct resource reference mentioned in a list of raw values. */
public fun deepCollectResourceRefs(values: List<String>): List<DeepResourceRef> =
    values
        .mapNotNull { deepParseResourceRef(it) }
        .distinctBy { it.render() }
        .sortedWith(compareBy<DeepResourceRef> { it.type }.thenBy { it.name })

/** Validates a list of raw resource references, reporting malformed or unknown ones. */
public fun deepValidateResourceRefs(
    values: List<String>,
    prop: String = "",
): List<DeepDiagnostic> {
    val diagnostics = mutableListOf<DeepDiagnostic>()
    for (value in values) {
        val ref = deepParseResourceRef(value)
        when {
            ref == null && (value.startsWith("@") || value.startsWith("R.")) -> {
                diagnostics +=
                    DeepDiagnostic(
                        code = "resource.malformed",
                        message = "Malformed resource reference: $value",
                        prop = prop,
                    )
            }

            ref != null && ref.kind == DeepResourceKind.UNKNOWN -> {
                diagnostics +=
                    DeepDiagnostic(
                        code = "resource.unknownType",
                        message = "Unknown resource type '${ref.type}' in $value",
                        severity = DeepSeverity.WARNING,
                        prop = prop,
                    )
            }

            ref != null && !deepIsValidResourceName(ref.name) -> {
                diagnostics +=
                    DeepDiagnostic(
                        code = "resource.invalidName",
                        message = "Invalid resource entry name '${ref.name}' in $value",
                        prop = prop,
                    )
            }
        }
    }
    return diagnostics
}

/** Builds the `R` import for an application package, or empty for a blank package. */
public fun deepRImport(packageName: String): String {
    val sanitized = deepSanitizePackageName(packageName)
    return if (packageName.isBlank()) "" else "$sanitized.R"
}

/** Emits a `stringResource` call with format arguments. */
public fun deepStringResourceWithArgs(
    name: String,
    args: List<String>,
): String {
    val field = "R.string." + deepSanitizeResourceName(name)
    return if (args.isEmpty()) {
        "stringResource($field)"
    } else {
        "stringResource($field, " + args.joinToString(", ") + ")"
    }
}

/** Emits a plural string resource call choosing the quantity expression. */
public fun deepPluralResource(
    name: String,
    quantityExpression: String,
): String {
    val field = "R.plurals." + deepSanitizeResourceName(name)
    return "pluralStringResource($field, $quantityExpression, $quantityExpression)"
}
