package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * IR parameter types mapped to TypeScript and DOM types for the web.
 *
 * Event handler types use React DOM event generics so generated props
 * compose with native elements without casting.
 */
internal object RwTypes {
    /** Scalar mapping keyed by lowercase IR type name. */
    val scalarTypes: Map<String, String> =
        mapOf(
            "string" to "string",
            "text" to "string",
            "char" to "string",
            "int" to "number",
            "integer" to "number",
            "long" to "number",
            "short" to "number",
            "double" to "number",
            "float" to "number",
            "number" to "number",
            "bool" to "boolean",
            "boolean" to "boolean",
            "color" to "string",
            "date" to "Date",
            "datetime" to "Date",
            "instant" to "Date",
            "uri" to "string",
            "url" to "string",
            "image" to "string",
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
            "clickevent" to "MouseEvent<HTMLButtonElement>",
            "changeevent" to "ChangeEvent<HTMLInputElement>",
            "formevent" to "FormEvent<HTMLFormElement>",
            "keyboardevent" to "KeyboardEvent<HTMLElement>",
        )

    /** True for list-like type names. */
    fun isListType(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("list<") ||
            lower.startsWith("array<") ||
            lower.endsWith("[]") ||
            lower == "list" ||
            lower == "array"
    }

    /** Element type inside a list type. */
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

    /** True for map-like type names. */
    fun isMapType(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("map<") || lower.startsWith("record<")
    }

    /** Splits generic arguments respecting nested brackets. */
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

    /** Converts an IR type name to TypeScript. */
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
                    val inner = core.substringAfter('<').substringBeforeLast('>')
                    val parts = splitTopLevel(inner)
                    if (parts.size >= 2) {
                        "Record<" + tsType(parts[0]) + ", " + tsType(parts[1]) + ">"
                    } else {
                        "Record<string, unknown>"
                    }
                }

                core.contains('|') -> {
                    splitTopLevel(core.replace('|', ','))
                        .joinToString(" | ") { tsType(it) }
                }

                core.contains("->") -> {
                    functionType(core)
                }

                else -> {
                    scalarTypes[core.lowercase()] ?: RwNames.pascal(core)
                }
            }
        return if (nullable && base != "unknown") base + " | null" else base
    }

    /** Converts a Kotlin function type. */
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

    /** Infers a type from a literal value. */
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

            is MtValue.ListValue -> {
                val element =
                    value.items.firstOrNull()?.let { inferFromValue(it) }
                        ?: "unknown"
                "ReadonlyArray<$element>"
            }

            is MtValue.MapValue -> {
                "Record<string, unknown>"
            }

            else -> {
                "unknown"
            }
        }

    /** One props interface member for a parameter. */
    fun paramMember(param: MtParam): String {
        val name = RwNames.identifier(param.name)
        val optional = if (param.required && param.default == null) "" else "?"
        return "  $name$optional: " + tsType(param.type) + ";"
    }

    /** Props interface declaration. */
    fun propsInterface(
        componentName: String,
        params: List<MtParam>,
        actions: List<String>,
        extraMembers: List<String> = emptyList(),
    ): String {
        val builder = StringBuilder()
        builder
            .append("export interface ")
            .append(RwNames.propsType(componentName))
            .append(" {")
        val members = mutableListOf<String>()
        for (param in params) members += paramMember(param)
        for (action in actions.sorted()) {
            members += "  " + RwNames.callbackProp(action) + "?: () => void;"
        }
        members += extraMembers
        if (members.none { it.contains("children") }) {
            members += "  children?: ReactNode;"
        }
        for (member in members.distinct()) builder.append("\n").append(member)
        builder.append("\n}")
        return builder.toString()
    }

    /** Route parameter names from a path pattern. */
    fun routeParams(route: String): List<String> =
        route
            .split('/')
            .mapNotNull { segment ->
                val trimmed = segment.trim()
                when {
                    trimmed.startsWith(":") -> {
                        RwNames.identifier(trimmed.removePrefix(":"))
                    }

                    trimmed.startsWith("{") && trimmed.endsWith("}") -> {
                        RwNames.identifier(trimmed.trim('{', '}'))
                    }

                    trimmed == "*" -> {
                        "splat"
                    }

                    else -> {
                        null
                    }
                }
            }.distinct()

    /** True when params need the ReactNode type import. */
    fun needsReactNode(params: List<MtParam>): Boolean = true

    /** DOM event type imports a parameter list requires. */
    fun eventTypeImports(params: List<MtParam>): List<String> {
        val rendered = params.joinToString(" ") { tsType(it.type) }
        return listOf("MouseEvent", "ChangeEvent", "FormEvent", "KeyboardEvent")
            .filter { rendered.contains(it) }
    }

    /** State type annotation from an initial value. */
    fun stateTypeAnnotation(initial: MtValue?): String {
        val inferred = inferFromValue(initial)
        return if (inferred == "unknown") "" else "<$inferred>"
    }
}
