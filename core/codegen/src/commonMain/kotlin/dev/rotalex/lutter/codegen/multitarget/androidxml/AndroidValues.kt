
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Translation of IR values to Android attribute values.
 *
 * Formats a density pixel dimension.
 */
internal fun androidDp(value: Double): String = androidFormatNumber(value) + "dp"

/** Formats a scalable pixel dimension. */
internal fun androidSp(value: Double): String = androidFormatNumber(value) + "sp"

/** Attribute value for a color property, or null when absent. */
internal fun androidColorAttr(
    node: MtNode,
    ctx: AndroidEmitContext,
    vararg names: String,
): String? {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return androidColorValueAttr(value, ctx)
    }
    return null
}

/** Attribute value for a single color value. */
internal fun androidColorValueAttr(
    value: MtValue,
    ctx: AndroidEmitContext,
): String =
    when (value) {
        is MtValue.Color -> {
            ctx.resources.colorRef(value.argb)
        }

        is MtValue.Text -> {
            val parsed = androidParseHexColor(value.value)
            if (parsed != null) {
                ctx.resources.colorRef(parsed)
            } else {
                ctx.resources.tokenColorRef(value.value)
            }
        }

        is MtValue.TokenRef -> {
            ctx.resources.tokenColorRef(value.name)
        }

        is MtValue.Binding -> {
            "?attr/colorPrimary"
        }

        else -> {
            "?attr/colorPrimary"
        }
    }

/** Attribute value for a dimension property, or null when absent. */
internal fun androidDimenAttr(
    node: MtNode,
    ctx: AndroidEmitContext,
    vararg names: String,
): String? {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return androidDimenValueAttr(value, ctx)
    }
    return null
}

/** Attribute value for a single dimension value. */
internal fun androidDimenValueAttr(
    value: MtValue,
    ctx: AndroidEmitContext,
): String =
    when (value) {
        is MtValue.Number -> {
            androidDp(value.value)
        }

        is MtValue.Text -> {
            val numeric =
                value.value
                    .removeSuffix("dp")
                    .trim()
                    .toDoubleOrNull()
            if (numeric != null) androidDp(numeric) else ctx.resources.tokenDimenRef(value.value)
        }

        is MtValue.TokenRef -> {
            ctx.resources.tokenDimenRef(value.name)
        }

        is MtValue.Binding -> {
            "0dp"
        }

        else -> {
            "0dp"
        }
    }

/** Insets sides resolved from a number, list or map property. */
internal data class AndroidInsets(
    val start: Double? = null,
    val top: Double? = null,
    val end: Double? = null,
    val bottom: Double? = null,
    val all: Double? = null,
    val token: String? = null,
)

/** Resolves insets from one IR value. */
internal fun androidInsetsOf(value: MtValue?): AndroidInsets =
    when (value) {
        is MtValue.Number -> {
            AndroidInsets(all = value.value)
        }

        is MtValue.TokenRef -> {
            AndroidInsets(token = value.name)
        }

        is MtValue.Text -> {
            val numeric =
                value.value
                    .removeSuffix("dp")
                    .trim()
                    .toDoubleOrNull()
            if (numeric != null) AndroidInsets(all = numeric) else AndroidInsets(token = value.value)
        }

        is MtValue.ListValue -> {
            val numbers = value.items.map { (it as? MtValue.Number)?.value }
            when (numbers.size) {
                0 -> {
                    AndroidInsets()
                }

                1 -> {
                    AndroidInsets(all = numbers[0])
                }

                2 -> {
                    AndroidInsets(start = numbers[0], end = numbers[0], top = numbers[1], bottom = numbers[1])
                }

                else -> {
                    AndroidInsets(
                        start = numbers.getOrNull(0),
                        top = numbers.getOrNull(1),
                        end = numbers.getOrNull(2),
                        bottom = numbers.getOrNull(3),
                    )
                }
            }
        }

        is MtValue.MapValue -> {
            fun side(vararg names: String): Double? {
                for (name in names) {
                    val entry = value.entries[name] as? MtValue.Number
                    if (entry != null) return entry.value
                }
                return null
            }
            val horizontal = side("horizontal")
            val vertical = side("vertical")
            AndroidInsets(
                start = side("start", "left") ?: horizontal,
                top = side("top") ?: vertical,
                end = side("end", "right") ?: horizontal,
                bottom = side("bottom") ?: vertical,
                all = side("all"),
            )
        }

        else -> {
            AndroidInsets()
        }
    }

/** Text attribute value, extracted to a string resource when enabled. */
internal fun androidTextAttr(
    node: MtNode,
    ctx: AndroidEmitContext,
    vararg names: String,
    default: String? = null,
): String? {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return when (value) {
            is MtValue.Text -> {
                ctx.resources.stringRef(
                    value.value,
                    node.id.value + "_" + name,
                )
            }

            is MtValue.Number -> {
                androidFormatNumber(value.value)
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Binding -> {
                default?.let {
                    ctx.resources.stringRef(it, node.id.value + "_" + name)
                } ?: ""
            }

            else -> {
                default ?: ""
            }
        }
    }
    return default?.let { ctx.resources.stringRef(it, node.id.value + "_text") }
}

/** Binding path carried by a property, when the property is a binding. */
internal fun androidBindingPath(
    node: MtNode,
    vararg names: String,
): String? {
    for (name in names) {
        val value = node.prop(name)
        if (value is MtValue.Binding) return value.path
    }
    return null
}

/** Gravity attribute value for an alignment property. */
internal fun androidGravityAttr(
    node: MtNode,
    vararg names: String,
): String? {
    val raw = node.androidFirstText(*names) ?: return null
    if (raw.contains('|')) return raw
    return androidGravities[androidCatalogKey(raw)]
}

/** Font weight to text style and font family mapping. */
internal fun androidTextStyleAttr(node: MtNode): Pair<String, String?>? {
    val value = node.prop("fontWeight") ?: return null
    val weight =
        when (value) {
            is MtValue.Number -> {
                value.value
            }

            is MtValue.Text -> {
                when (androidCatalogKey(value.value)) {
                    "thin", "extralight", "light" -> 300.0
                    "medium" -> 500.0
                    "semibold" -> 600.0
                    "bold" -> 700.0
                    "extrabold", "black" -> 800.0
                    else -> 400.0
                }
            }

            else -> {
                return null
            }
        }
    return when {
        weight >= 700 -> "bold" to "sans-serif"
        weight >= 500 -> "normal" to "sans-serif-medium"
        weight <= 300 -> "normal" to "sans-serif-light"
        else -> "normal" to null
    }
}
