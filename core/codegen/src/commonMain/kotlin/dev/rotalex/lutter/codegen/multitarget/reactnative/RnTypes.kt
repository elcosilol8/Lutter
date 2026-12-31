package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Mapping from IR parameter type names to TypeScript types.
 *
 * Kotlin-flavoured names from the editor (Int, Boolean, List of String)
 * and generic names (string, number) both map to precise TypeScript.
 */
internal object RnTypes {
    /** Scalar type mapping keyed by lowercase IR type name. */
    val scalarTypes: Map<String, String> =
        mapOf(
            "string" to "string",
            "text" to "string",
            "char" to "string",
            "int" to "number",
            "integer" to "number",
            "long" to "number",
            "short" to "number",
            "byte" to "number",
            "double" to "number",
            "float" to "number",
            "number" to "number",
            "bool" to "boolean",
            "boolean" to "boolean",
            "color" to "string",
            "colour" to "string",
            "date" to "Date",
            "datetime" to "Date",
            "instant" to "Date",
            "uri" to "string",
            "url" to "string",
            "image" to "ImageSourcePropType",
            "imagesource" to "ImageSourcePropType",
            "icon" to "string",
            "node" to "ReactNode",
            "children" to "ReactNode",
            "element" to "ReactElement",
            "any" to "unknown",
            "object" to "Record<string, unknown>",
            "map" to "Record<string, unknown>",
            "unit" to "void",
            "void" to "void",
            "callback" to "() => void",
            "action" to "() => void",
            "handler" to "() => void",
        )

    /** True when the type name denotes a list of another type. */
    fun isListType(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("list<") ||
            lower.startsWith("array<") ||
            lower.startsWith("listof") ||
            lower.endsWith("[]") ||
            lower == "list" ||
            lower == "array"
    }

    /** Element type name inside a list type, or unknown. */
    fun listElementType(raw: String): String {
        val trimmed = raw.trim()
        val lower = trimmed.lowercase()
        return when {
            lower.startsWith("list<") && trimmed.endsWith(">") -> {
                trimmed.substring(5, trimmed.length - 1)
            }

            lower.startsWith("array<") && trimmed.endsWith(">") -> {
                trimmed.substring(6, trimmed.length - 1)
            }

            trimmed.endsWith("[]") -> {
                trimmed.dropLast(2)
            }

            else -> {
                "unknown"
            }
        }
    }

    /** True when the type name denotes a map with typed values. */
    fun isMapType(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("map<") || lower.startsWith("record<")
    }

    /** Key and value type names inside a map type. */
    fun mapEntryTypes(raw: String): Pair<String, String> {
        val trimmed = raw.trim()
        val inner = trimmed.substringAfter('<').substringBeforeLast('>')
        val parts = splitTopLevel(inner)
        return if (parts.size >= 2) {
            parts[0].trim() to parts[1].trim()
        } else {
            "string" to "unknown"
        }
    }

    /** Splits a generic argument list respecting nested angle brackets. */
    fun splitTopLevel(raw: String): List<String> {
        val parts = mutableListOf<String>()
        var depth = 0
        var start = 0
        for (index in raw.indices) {
            when (raw[index]) {
                '<' -> {
                    depth++
                }

                '>' -> {
                    depth--
                }

                ',' -> {
                    if (depth == 0) {
                        parts += raw.substring(start, index)
                        start = index + 1
                    }
                }
            }
        }
        parts += raw.substring(start)
        return parts.map { it.trim() }.filter { it.isNotEmpty() }
    }

    /** Converts an IR type name to a TypeScript type expression. */
    fun tsType(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "unknown"
        val nullable = trimmed.endsWith("?")
        val core = trimmed.removeSuffix("?").trim()
        val base =
            when {
                isListType(core) -> {
                    "ReadonlyArray<" + tsType(listElementType(core)) + ">"
                }

                isMapType(core) -> {
                    val entry = mapEntryTypes(core)
                    "Record<" + tsType(entry.first) + ", " + tsType(entry.second) + ">"
                }

                core.contains('|') -> {
                    splitTopLevel(core.replace('|', ','))
                        .joinToString(" | ") { tsType(it) }
                }

                core.contains("->") -> {
                    functionType(core)
                }

                else -> {
                    scalarTypes[core.lowercase()] ?: RnNames.pascal(core)
                }
            }
        return if (nullable && base != "unknown") base + " | null" else base
    }

    /** Converts a Kotlin function type such as (String) -> Unit. */
    fun functionType(raw: String): String {
        val paramsPart = raw.substringBefore("->").trim().trim('(', ')')
        val returnPart = raw.substringAfter("->").trim()
        val params =
            if (paramsPart.isEmpty()) {
                emptyList()
            } else {
                splitTopLevel(paramsPart).mapIndexed { index, type ->
                    "arg$index: " + tsType(type.substringAfter(':').trim())
                }
            }
        return "(" + params.joinToString(", ") + ") => " + tsType(returnPart)
    }

    /** Infers a TypeScript type from a literal IR value. */
    fun inferFromValue(value: MtValue?): String =
        when (value) {
            is MtValue.Text -> {
                "string"
            }

            is MtValue.Number -> {
                "number"
            }

            is MtValue.Bool -> {
                "boolean"
            }

            is MtValue.Color -> {
                "string"
            }

            is MtValue.TokenRef -> {
                "string"
            }

            is MtValue.Binding -> {
                "unknown"
            }

            is MtValue.ListValue -> {
                val element = value.items.firstOrNull()?.let { inferFromValue(it) } ?: "unknown"
                "ReadonlyArray<$element>"
            }

            is MtValue.MapValue -> {
                "Record<string, unknown>"
            }

            MtValue.Null, null -> {
                "unknown"
            }
        }

    /** One interface member line for a component parameter. */
    fun paramMember(param: MtParam): String {
        val name = RnNames.identifier(param.name)
        val optional = if (param.required && param.default == null) "" else "?"
        val readonly = if (param.type.lowercase().contains("list")) "readonly " else ""
        return "  $readonly$name$optional: " + tsType(param.type) + ";"
    }

    /** Props interface declaration for a component or screen. */
    fun propsInterface(
        componentName: String,
        params: List<MtParam>,
        actions: List<String>,
        extraMembers: List<String> = emptyList(),
    ): String {
        val builder = StringBuilder()
        builder.append("export interface ").append(RnNames.propsType(componentName)).append(" {")
        val members = mutableListOf<String>()
        for (param in params) members += paramMember(param)
        for (action in actions.sorted()) {
            members += "  " + RnNames.callbackProp(action) + "?: () => void;"
        }
        members += extraMembers
        if (members.none { it.contains("children") }) {
            members += "  children?: ReactNode;"
        }
        for (member in members.distinct()) builder.append("\n").append(member)
        builder.append("\n}")
        return builder.toString()
    }

    /** Destructuring pattern with defaults for component parameters. */
    fun destructuring(params: List<MtParam>): String {
        if (params.isEmpty()) return "props"
        val parts =
            params.map { param ->
                val name = RnNames.identifier(param.name)
                val default = param.default
                if (default != null) name + " = " + RnValue.expr(default) else name
            }
        return "{ " + parts.joinToString(", ") + ", ...props }"
    }

    /** Route parameter type members parsed from a route pattern. */
    fun routeParams(route: String): List<String> =
        route
            .split('/')
            .mapNotNull { segment ->
                val trimmed = segment.trim()
                when {
                    trimmed.startsWith(":") -> {
                        RnNames.identifier(trimmed.removePrefix(":"))
                    }

                    trimmed.startsWith("{") && trimmed.endsWith("}") -> {
                        RnNames.identifier(trimmed.trim('{', '}'))
                    }

                    else -> {
                        null
                    }
                }
            }.distinct()

    /** TypeScript type for the params of one route pattern. */
    fun routeParamType(route: String): String {
        val params = routeParams(route)
        if (params.isEmpty()) return "undefined"
        val members = params.joinToString("; ") { "$it: string" }
        return "{ $members }"
    }

    /** True when a type needs the ReactNode import. */
    fun needsReactNode(params: List<MtParam>): Boolean =
        params.any { tsType(it.type).contains("ReactNode") } || params.isEmpty()

    /** True when a type needs the ImageSourcePropType import. */
    fun needsImageSource(params: List<MtParam>): Boolean =
        params.any { tsType(it.type).contains("ImageSourcePropType") }

    /** State variable type annotation inferred from its initial value. */
    fun stateTypeAnnotation(initial: MtValue?): String {
        val inferred = inferFromValue(initial)
        return if (inferred == "unknown") "" else "<$inferred>"
    }
}
