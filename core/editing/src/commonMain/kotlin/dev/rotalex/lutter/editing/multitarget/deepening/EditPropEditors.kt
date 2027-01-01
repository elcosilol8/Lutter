package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/**
 * Inspector control kinds for property editing.
 */
public enum class EdEditorKind {
    TEXT,
    NUMBER,
    DIMENSION,
    SLIDER,
    STEPPER,
    TOGGLE,
    COLOR,
    CHOICE,
    RESOURCE,
    BINDING,
    TOKEN,
}

/**
 * Specification of one property editor: control kind, numeric range and
 * step, choice options and whether a theme token may supply the value.
 */
public data class EdPropEditorSpec(
    val name: String,
    val editorKind: EdEditorKind,
    val unit: String,
    val minValue: Double,
    val maxValue: Double,
    val step: Double,
    val options: List<String>,
    val isTokenable: Boolean,
) {
    /**
     * True when the editor edits a numeric value with a range.
     */
    val isNumeric: Boolean
        get() =
            editorKind == EdEditorKind.NUMBER ||
                editorKind == EdEditorKind.DIMENSION ||
                editorKind == EdEditorKind.SLIDER ||
                editorKind == EdEditorKind.STEPPER

    /**
     * Clamps and step-snaps a numeric value into the editor range.
     */
    public fun coerceNumber(value: Double): Double {
        var result = value.coerceIn(minValue, max(maxValue, minValue))
        if (step > 0.0) {
            result = round(result / step) * step
            result = result.coerceIn(minValue, max(maxValue, minValue))
        }
        return result
    }

    /**
     * Validation error for a value, or null when acceptable.
     */
    public fun validate(value: MtValue?): String? {
        if (value == null) return null
        return when (editorKind) {
            EdEditorKind.TEXT, EdEditorKind.RESOURCE -> {
                if (value is MtValue.Text || value is MtValue.Binding) {
                    null
                } else {
                    name + " expects text"
                }
            }

            EdEditorKind.COLOR -> {
                if (value is MtValue.Color || value is MtValue.TokenRef) {
                    null
                } else {
                    name + " expects a color"
                }
            }

            EdEditorKind.TOGGLE -> {
                if (value is MtValue.Bool || value is MtValue.Binding) {
                    null
                } else {
                    name + " expects a boolean"
                }
            }

            EdEditorKind.CHOICE -> {
                val text = (value as? MtValue.Text)?.value
                when {
                    value is MtValue.Binding -> null
                    text == null -> name + " expects one of " + options.joinToString(", ")
                    text in options -> null
                    else -> name + " must be one of " + options.joinToString(", ")
                }
            }

            EdEditorKind.NUMBER, EdEditorKind.DIMENSION,
            EdEditorKind.SLIDER, EdEditorKind.STEPPER,
            -> {
                val number = (value as? MtValue.Number)?.value
                when {
                    value is MtValue.Binding || value is MtValue.TokenRef -> {
                        null
                    }

                    number == null -> {
                        name + " expects a number"
                    }

                    number < minValue || number > maxValue -> {
                        name + " must be between " + formatEditorNumber(minValue) +
                            " and " + formatEditorNumber(maxValue)
                    }

                    else -> {
                        null
                    }
                }
            }

            EdEditorKind.BINDING -> {
                if (value is MtValue.Binding) null else name + " expects a binding"
            }

            EdEditorKind.TOKEN -> {
                if (value is MtValue.TokenRef) null else name + " expects a token"
            }
        }
    }
}

internal fun formatEditorNumber(value: Double): String {
    val asLong = value.toLong()
    return if (asLong.toDouble() == value) {
        asLong.toString()
    } else {
        val rounded = round(value * 100.0) / 100.0
        rounded.toString()
    }
}

/**
 * Catalog of property editors for the inspector.
 */
public object EdPropEditors {
    /**
     * Every editor specification, in catalog order.
     */
    public val all: List<EdPropEditorSpec> =
        listOf(
            EdPropEditorSpec(
                name = "text",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "label",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "placeholder",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "contentDescription",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "title",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "src",
                editorKind = EdEditorKind.RESOURCE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "icon",
                editorKind = EdEditorKind.RESOURCE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "route",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "testTag",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "component",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "fontFamily",
                editorKind = EdEditorKind.TEXT,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "color",
                editorKind = EdEditorKind.COLOR,
                unit = "argb",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "background",
                editorKind = EdEditorKind.COLOR,
                unit = "argb",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "borderColor",
                editorKind = EdEditorKind.COLOR,
                unit = "argb",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "shadowColor",
                editorKind = EdEditorKind.COLOR,
                unit = "argb",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "fontSize",
                editorKind = EdEditorKind.DIMENSION,
                unit = "sp",
                minValue = 8.0,
                maxValue = 96.0,
                step = 1.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "padding",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 128.0,
                step = 2.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "margin",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 128.0,
                step = 2.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "gap",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 64.0,
                step = 2.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "width",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 2000.0,
                step = 4.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "height",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 2000.0,
                step = 4.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "minWidth",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 2000.0,
                step = 4.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "minHeight",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 2000.0,
                step = 4.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "maxWidth",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 4000.0,
                step = 4.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "maxHeight",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 4000.0,
                step = 4.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "cornerRadius",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 64.0,
                step = 1.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "elevation",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 24.0,
                step = 1.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "borderWidth",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = 0.0,
                maxValue = 16.0,
                step = 0.5,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "letterSpacing",
                editorKind = EdEditorKind.DIMENSION,
                unit = "sp",
                minValue = -2.0,
                maxValue = 8.0,
                step = 0.1,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "lineHeight",
                editorKind = EdEditorKind.DIMENSION,
                unit = "sp",
                minValue = 8.0,
                maxValue = 120.0,
                step = 1.0,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "offsetX",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = -2000.0,
                maxValue = 2000.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "offsetY",
                editorKind = EdEditorKind.DIMENSION,
                unit = "dp",
                minValue = -2000.0,
                maxValue = 2000.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "opacity",
                editorKind = EdEditorKind.SLIDER,
                unit = "ratio",
                minValue = 0.0,
                maxValue = 1.0,
                step = 0.05,
                options = listOf(),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "rotation",
                editorKind = EdEditorKind.SLIDER,
                unit = "deg",
                minValue = -180.0,
                maxValue = 180.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "scale",
                editorKind = EdEditorKind.SLIDER,
                unit = "ratio",
                minValue = 0.1,
                maxValue = 4.0,
                step = 0.05,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "weight",
                editorKind = EdEditorKind.SLIDER,
                unit = "ratio",
                minValue = 0.0,
                maxValue = 10.0,
                step = 0.1,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "aspectRatio",
                editorKind = EdEditorKind.NUMBER,
                unit = "ratio",
                minValue = 0.1,
                maxValue = 10.0,
                step = 0.01,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "value",
                editorKind = EdEditorKind.NUMBER,
                unit = "",
                minValue = -100000.0,
                maxValue = 100000.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "min",
                editorKind = EdEditorKind.NUMBER,
                unit = "",
                minValue = -100000.0,
                maxValue = 100000.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "max",
                editorKind = EdEditorKind.NUMBER,
                unit = "",
                minValue = -100000.0,
                maxValue = 100000.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "maxLines",
                editorKind = EdEditorKind.STEPPER,
                unit = "count",
                minValue = 1.0,
                maxValue = 50.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "columns",
                editorKind = EdEditorKind.STEPPER,
                unit = "count",
                minValue = 1.0,
                maxValue = 12.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "rows",
                editorKind = EdEditorKind.STEPPER,
                unit = "count",
                minValue = 1.0,
                maxValue = 50.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "zIndex",
                editorKind = EdEditorKind.STEPPER,
                unit = "count",
                minValue = -100.0,
                maxValue = 100.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "headingLevel",
                editorKind = EdEditorKind.STEPPER,
                unit = "count",
                minValue = 1.0,
                maxValue = 6.0,
                step = 1.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "enabled",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "visible",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "checked",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "fillMaxWidth",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "fillMaxHeight",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "clip",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "scrollable",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "focusable",
                editorKind = EdEditorKind.TOGGLE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf(),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "alignment",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf("start", "center", "end", "stretch"),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "arrangement",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly"),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "textAlign",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf("start", "center", "end", "justify"),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "fontWeight",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf("normal", "medium", "semibold", "bold"),
                isTokenable = true,
            ),
            EdPropEditorSpec(
                name = "orientation",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf("vertical", "horizontal"),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "role",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options =
                    listOf(
                        "button",
                        "link",
                        "heading",
                        "img",
                        "textbox",
                        "switch",
                        "checkbox",
                        "tab",
                        "status",
                        "none",
                    ),
                isTokenable = false,
            ),
            EdPropEditorSpec(
                name = "liveRegion",
                editorKind = EdEditorKind.CHOICE,
                unit = "",
                minValue = 0.0,
                maxValue = 0.0,
                step = 0.0,
                options = listOf("off", "polite", "assertive"),
                isTokenable = false,
            ),
        )

    private val byName: Map<String, EdPropEditorSpec> = all.associateBy { it.name }

    /**
     * Editor specification for [name], or a generic text editor.
     */
    public fun spec(name: String): EdPropEditorSpec =
        byName[name] ?: EdPropEditorSpec(
            name = name,
            editorKind = EdEditorKind.TEXT,
            unit = "",
            minValue = 0.0,
            maxValue = 0.0,
            step = 0.0,
            options = emptyList(),
            isTokenable = false,
        )

    /**
     * True when [name] has a catalogued editor.
     */
    public fun isKnown(name: String): Boolean = name in byName

    /**
     * Editors of one control kind.
     */
    public fun ofKind(kind: EdEditorKind): List<EdPropEditorSpec> = all.filter { it.editorKind == kind }

    /**
     * Properties that may be supplied by a theme token.
     */
    public fun tokenableNames(): List<String> = all.filter { it.isTokenable }.map { it.name }
}

/**
 * Parsing and formatting between inspector text and neutral values.
 */
public object EdPropValueCodec {
    /**
     * Parses inspector text for the named property.
     *
     * Accepts unit suffixes on dimensions, percent on ratios, hex colors
     * with or without alpha, token references written as `@name` and
     * bindings written as `{path}`. Returns null with the error available
     * from [parseError] style validation by the caller.
     */
    public fun parse(
        name: String,
        raw: String,
    ): MtValue? {
        val spec = EdPropEditors.spec(name)
        val text = raw.trim()
        if (text.isEmpty()) return null
        if (text.startsWith("@") && text.length > 1) {
            return MtValue.TokenRef(text.substring(1))
        }
        if (text.startsWith("{") && text.endsWith("}") && text.length > 2) {
            return MtValue.Binding(text.substring(1, text.length - 1))
        }
        return when (spec.editorKind) {
            EdEditorKind.TEXT, EdEditorKind.RESOURCE, EdEditorKind.CHOICE -> {
                MtValue.Text(text)
            }

            EdEditorKind.TOGGLE -> {
                when (text.lowercase()) {
                    "true", "on", "yes", "1" -> MtValue.Bool(true)
                    "false", "off", "no", "0" -> MtValue.Bool(false)
                    else -> null
                }
            }

            EdEditorKind.COLOR -> {
                parseColor(text)
            }

            EdEditorKind.NUMBER, EdEditorKind.DIMENSION,
            EdEditorKind.SLIDER, EdEditorKind.STEPPER,
            -> {
                val number = parseNumber(text, spec) ?: return null
                MtValue.Number(spec.coerceNumber(number))
            }

            EdEditorKind.BINDING -> {
                MtValue.Binding(text)
            }

            EdEditorKind.TOKEN -> {
                MtValue.TokenRef(text)
            }
        }
    }

    private fun parseNumber(
        raw: String,
        spec: EdPropEditorSpec,
    ): Double? {
        var text = raw.trim()
        var factor = 1.0
        when {
            text.endsWith("%") -> {
                text = text.dropLast(1)
                factor = 0.01
            }

            text.endsWith("dp") || text.endsWith("sp") || text.endsWith("px") -> {
                text = text.dropLast(2)
            }

            text.endsWith("deg") -> {
                text = text.dropLast(3)
            }
        }
        val value = text.toDoubleOrNull() ?: return null
        return value * factor
    }

    /**
     * Parses a hex color: #RGB, #RRGGBB or #AARRGGBB.
     */
    public fun parseColor(raw: String): MtValue.Color? {
        val hex = raw.trim().removePrefix("#")
        if (hex.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }) {
            return null
        }
        return when (hex.length) {
            3 -> {
                val red = hex[0].toString().repeat(2).toLong(16)
                val green = hex[1].toString().repeat(2).toLong(16)
                val blue = hex[2].toString().repeat(2).toLong(16)
                MtValue.Color(
                    (0xFFL shl 24) or (red shl 16) or (green shl 8) or blue,
                )
            }

            6 -> {
                hex.toLongOrNull(16)?.let { MtValue.Color((0xFFL shl 24) or it) }
            }

            8 -> {
                hex.toLongOrNull(16)?.let { MtValue.Color(it) }
            }

            else -> {
                null
            }
        }
    }

    /**
     * Formats a value for display in the inspector.
     */
    public fun format(
        name: String,
        value: MtValue?,
    ): String {
        if (value == null) return ""
        val spec = EdPropEditors.spec(name)
        return when (value) {
            is MtValue.Text -> {
                value.value
            }

            is MtValue.Number -> {
                val number = formatEditorNumber(value.value)
                when {
                    spec.unit == "ratio" && spec.maxValue <= 1.0 -> {
                        formatEditorNumber(value.value * 100.0) + "%"
                    }

                    spec.unit.isNotEmpty() -> {
                        number + spec.unit
                    }

                    else -> {
                        number
                    }
                }
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Color -> {
                formatColor(value.argb)
            }

            is MtValue.TokenRef -> {
                "@" + value.name
            }

            is MtValue.Binding -> {
                "{" + value.path + "}"
            }

            is MtValue.ListValue -> {
                value.items.joinToString(", ", "[", "]") { format(name, it) }
            }

            is MtValue.MapValue -> {
                value.entries.entries
                    .joinToString(", ", "{", "}") { it.key + ": " + format(name, it.value) }
            }

            MtValue.Null -> {
                ""
            }
        }
    }

    /**
     * Formats an ARGB color as #RRGGBB, or #AARRGGBB when translucent.
     */
    public fun formatColor(argb: Long): String {
        val alpha = (argb shr 24) and 0xFF
        val rgb = argb and 0xFFFFFFL
        val rgbText = rgb.toString(16).uppercase().padStart(6, '0')
        return if (alpha == 0xFFL) {
            "#" + rgbText
        } else {
            "#" + alpha.toString(16).uppercase().padStart(2, '0') + rgbText
        }
    }

    /**
     * Steps a numeric property value by [steps] editor steps, for keyboard
     * increment and decrement in the inspector.
     */
    public fun stepped(
        name: String,
        current: MtValue?,
        steps: Int,
    ): MtValue? {
        val spec = EdPropEditors.spec(name)
        if (!spec.isNumeric) return null
        val base = (current as? MtValue.Number)?.value ?: 0.0
        val step = if (spec.step > 0.0) spec.step else 1.0
        return MtValue.Number(spec.coerceNumber(base + step * steps))
    }

    /**
     * Cycles a choice property to the next or previous option.
     */
    public fun cycledChoice(
        name: String,
        current: MtValue?,
        delta: Int,
    ): MtValue? {
        val spec = EdPropEditors.spec(name)
        if (spec.options.isEmpty()) return null
        val currentText = (current as? MtValue.Text)?.value
        val index = spec.options.indexOf(currentText)
        val next =
            if (index < 0) {
                if (delta >= 0) 0 else spec.options.size - 1
            } else {
                ((index + delta) % spec.options.size + spec.options.size) %
                    spec.options.size
            }
        return MtValue.Text(spec.options[next])
    }
}

/**
 * Multi-selection inspector state for one property.
 */
public data class EdMultiEditState(
    val propName: String,
    val values: Map<MtId, MtValue?>,
) {
    /**
     * True when every selected node shares the same value.
     */
    val isUniform: Boolean
        get() = values.values.distinct().size <= 1

    /**
     * The shared value when uniform, else null.
     */
    val commonValue: MtValue?
        get() = if (isUniform) values.values.firstOrNull() else null

    /**
     * Display text: formatted common value, or the mixed placeholder.
     */
    public fun displayText(): String =
        if (isUniform) {
            EdPropValueCodec.format(propName, commonValue)
        } else {
            "Mixed"
        }

    /**
     * Operation setting the property on every node in the state.
     */
    public fun setAllOp(value: MtValue?): EdOp =
        EdOps.normalize(
            EdOp.Batch(values.keys.map { EdOp.SetProp(it, propName, value) }),
        )

    /**
     * Numeric summary when all values are numbers: min, max and mean.
     */
    public fun numericSummary(): Triple<Double, Double, Double>? {
        val numbers =
            values.values.mapNotNull {
                (it as? MtValue.Number)?.value
            }
        if (numbers.isEmpty() || numbers.size != values.size) return null
        return Triple(
            numbers.min(),
            numbers.max(),
            numbers.sum() / numbers.size,
        )
    }

    public companion object {
        /**
         * Builds multi-edit state for [propName] over a selection.
         */
        public fun of(
            tree: dev.rotalex.lutter.model.multitarget.MtNode,
            selection: EdSelection,
            propName: String,
        ): EdMultiEditState =
            EdMultiEditState(
                propName = propName,
                values =
                    selection
                        .nodesIn(tree)
                        .associate { it.id to it.prop(propName) },
            )
    }
}

/**
 * Scrubbing mathematics for numeric inspector fields: drag to change.
 */
public object EdScrubbing {
    /**
     * Value after scrubbing [pixels] horizontally from [startValue].
     * Sensitivity scales with the editor range; shift slows it tenfold.
     */
    public fun scrub(
        spec: EdPropEditorSpec,
        startValue: Double,
        pixels: Double,
        fine: Boolean = false,
    ): Double {
        val range = max(1.0, spec.maxValue - spec.minValue)
        val perPixel = range / 400.0 * if (fine) 0.1 else 1.0
        val raw = startValue + pixels * perPixel
        val snapped =
            if (spec.step > 0.0) {
                round(raw / spec.step) * spec.step
            } else {
                raw
            }
        return snapped.coerceIn(spec.minValue, max(spec.maxValue, spec.minValue))
    }

    /**
     * True when two numeric values are close enough to display as equal.
     */
    public fun nearlyEqual(
        first: Double,
        second: Double,
        epsilon: Double = 1e-9,
    ): Boolean = abs(first - second) <= epsilon

    /**
     * Interpolates between two numeric values for animated inspector edits.
     */
    public fun interpolate(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double {
        val t = fraction.coerceIn(0.0, 1.0)
        return from + (to - from) * t
    }

    /**
     * Eased interpolation with a cubic ease-out, for value transitions.
     */
    public fun easeOut(
        from: Double,
        to: Double,
        fraction: Double,
    ): Double {
        val t = fraction.coerceIn(0.0, 1.0)
        val eased = 1.0 - (1.0 - t) * (1.0 - t) * (1.0 - t)
        return from + (to - from) * eased
    }

    /**
     * Clamps a value into an editor range without step snapping.
     */
    public fun clamp(
        spec: EdPropEditorSpec,
        value: Double,
    ): Double = value.coerceIn(spec.minValue, max(spec.maxValue, spec.minValue))

    /**
     * Fraction of the editor range a value occupies, zero to one.
     */
    public fun fraction(
        spec: EdPropEditorSpec,
        value: Double,
    ): Double {
        val range = spec.maxValue - spec.minValue
        if (range <= 0.0) return 0.0
        return ((value - spec.minValue) / range).coerceIn(0.0, 1.0)
    }

    /**
     * Value at a fraction of the editor range.
     */
    public fun valueAtFraction(
        spec: EdPropEditorSpec,
        fraction: Double,
    ): Double {
        val range = spec.maxValue - spec.minValue
        return spec.minValue + range * fraction.coerceIn(0.0, 1.0)
    }

    /**
     * Minimum of two values, named for call-site clarity.
     */
    public fun lower(
        first: Double,
        second: Double,
    ): Double = min(first, second)
}
