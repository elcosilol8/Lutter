package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Typed access to node props with the coercions the Flutter backend
 * applies uniformly.
 *
 * The intermediate representation is dynamically typed, so every accessor
 * defines exactly which value shapes it accepts: a number prop accepts a
 * number value or numeric text, a boolean prop accepts a boolean or the
 * text `true`/`false`, and so on. Accessors return null for missing or
 * unusable values; emitters decide the default and whether to report.
 *
 * The `OrNull` suffix is load bearing: `MtNode` declares member
 * `numberProp(name, default)` and `boolProp(name, default)` helpers that
 * invent `0.0`/`false` for absent props, and a member always wins over an
 * extension with an applicable signature, so extensions named `numberProp`
 * or `boolProp` would silently never run.
 *
 * Number prop [name] as a double, or null when absent or not numeric.
 */
internal fun MtNode.numberPropOrNull(name: String): Double? =
    when (val value = prop(name)) {
        is MtValue.Number -> value.value
        is MtValue.Text -> value.value.trim().toDoubleOrNull()
        else -> null
    }

/**
 * Boolean prop [name], or null when absent or not boolean shaped.
 */
internal fun MtNode.boolPropOrNull(name: String): Boolean? =
    when (val value = prop(name)) {
        is MtValue.Bool -> {
            value.value
        }

        is MtValue.Text -> {
            when (value.value.trim().lowercase()) {
                "true" -> true
                "false" -> false
                else -> null
            }
        }

        is MtValue.Number -> {
            value.value != 0.0
        }

        else -> {
            null
        }
    }

/**
 * Text prop [name] when it is stored as text, otherwise null. Unlike the
 * shared `textProp` helper this never invents a default, so emitters can
 * distinguish "absent" from "empty".
 */
internal fun MtNode.textOrNull(name: String): String? = (prop(name) as? MtValue.Text)?.value

/**
 * True when prop [name] holds a state binding.
 */
internal fun MtNode.hasBinding(name: String): Boolean = prop(name) is MtValue.Binding

/**
 * The binding path stored in prop [name], or null.
 */
internal fun MtNode.bindingPath(name: String): String? = (prop(name) as? MtValue.Binding)?.path

/**
 * List prop [name] items, or an empty list. A single text value is treated
 * as a comma separated list because several authoring surfaces store tab
 * labels and chip labels that way.
 */
internal fun MtNode.listProp(name: String): List<MtValue> =
    when (val value = prop(name)) {
        is MtValue.ListValue -> {
            value.items
        }

        is MtValue.Text -> {
            value.value
                .split(',')
                .map { MtValue.Text(it.trim()) }
                .filter { it.value.isNotEmpty() }
        }

        null -> {
            emptyList()
        }

        else -> {
            listOf(value)
        }
    }

/**
 * Text items of list prop [name]; non-text items are rendered through
 * [describeValue] so labels never silently disappear.
 */
internal fun MtNode.textListProp(name: String): List<String> =
    listProp(name).map { item ->
        when (item) {
            is MtValue.Text -> item.value
            is MtValue.Number -> DartLiteral.number(item.value, forceDouble = false)
            is MtValue.Bool -> item.value.toString()
            else -> describeValue(item)
        }
    }

/**
 * Short human description of a value for diagnostics.
 */
internal fun describeValue(value: MtValue): String =
    when (value) {
        is MtValue.Text -> "text '${value.value}'"
        is MtValue.Number -> "number ${DartLiteral.number(value.value, forceDouble = false)}"
        is MtValue.Bool -> "bool ${value.value}"
        is MtValue.Color -> "color ${DartLiteral.hexColor(value.argb)}"
        is MtValue.TokenRef -> "token '${value.name}'"
        is MtValue.Binding -> "binding '${value.path}'"
        is MtValue.ListValue -> "list of ${value.items.size}"
        is MtValue.MapValue -> "map of ${value.entries.size}"
        MtValue.Null -> "null"
    }

/**
 * Edge insets parsed from a padding or margin prop.
 *
 * Accepted shapes: a single number for all sides, a list of two numbers
 * for horizontal/vertical, a list of four numbers in left/top/right/bottom
 * order, or a map with `left`, `top`, `right`, `bottom`, `horizontal`,
 * `vertical` and `all` keys.
 */
public data class FlutterInsets(
    val left: Double,
    val top: Double,
    val right: Double,
    val bottom: Double,
) {
    /** True when every side is zero. */
    val isZero: Boolean get() = left == 0.0 && top == 0.0 && right == 0.0 && bottom == 0.0

    /** True when every side is equal. */
    val isUniform: Boolean get() = left == top && top == right && right == bottom

    /** True when left equals right and top equals bottom. */
    val isSymmetric: Boolean get() = left == right && top == bottom

    /**
     * Dart `EdgeInsets` expression using the shortest constructor that
     * expresses these insets exactly.
     */
    public fun toDart(): String =
        when {
            isZero -> {
                "EdgeInsets.zero"
            }

            isUniform -> {
                "EdgeInsets.all(${DartLiteral.number(left)})"
            }

            isSymmetric -> {
                "EdgeInsets.symmetric(horizontal: ${DartLiteral.number(left)}, " +
                    "vertical: ${DartLiteral.number(top)})"
            }

            else -> {
                "EdgeInsets.only(left: ${DartLiteral.number(left)}, " +
                    "top: ${DartLiteral.number(top)}, right: ${DartLiteral.number(right)}, " +
                    "bottom: ${DartLiteral.number(bottom)})"
            }
        }

    public companion object {
        /** Zero insets. */
        public val ZERO: FlutterInsets = FlutterInsets(0.0, 0.0, 0.0, 0.0)

        /**
         * Parses [value] into insets, or returns null when the shape is not
         * one of the accepted forms.
         */
        public fun parse(value: MtValue?): FlutterInsets? =
            when (value) {
                is MtValue.Number -> {
                    FlutterInsets(value.value, value.value, value.value, value.value)
                }

                is MtValue.Text -> {
                    value.value.trim().toDoubleOrNull()?.let {
                        FlutterInsets(it, it, it, it)
                    }
                }

                is MtValue.ListValue -> {
                    val numbers = value.items.map { (it as? MtValue.Number)?.value }
                    when {
                        numbers.size == 1 && numbers[0] != null -> {
                            FlutterInsets(numbers[0]!!, numbers[0]!!, numbers[0]!!, numbers[0]!!)
                        }

                        numbers.size == 2 && numbers.all { it != null } -> {
                            FlutterInsets(numbers[0]!!, numbers[1]!!, numbers[0]!!, numbers[1]!!)
                        }

                        numbers.size == 4 && numbers.all { it != null } -> {
                            FlutterInsets(numbers[0]!!, numbers[1]!!, numbers[2]!!, numbers[3]!!)
                        }

                        else -> {
                            null
                        }
                    }
                }

                is MtValue.MapValue -> {
                    fun entry(key: String): Double? = (value.entries[key] as? MtValue.Number)?.value
                    val all = entry("all")
                    val horizontal = entry("horizontal") ?: all
                    val vertical = entry("vertical") ?: all
                    val left = entry("left") ?: horizontal
                    val top = entry("top") ?: vertical
                    val right = entry("right") ?: horizontal
                    val bottom = entry("bottom") ?: vertical
                    if (left == null && top == null && right == null && bottom == null) {
                        null
                    } else {
                        FlutterInsets(left ?: 0.0, top ?: 0.0, right ?: 0.0, bottom ?: 0.0)
                    }
                }

                else -> {
                    null
                }
            }
    }
}

/**
 * Insets prop [name], or null when absent or unparsable.
 */
internal fun MtNode.insetsProp(name: String): FlutterInsets? = FlutterInsets.parse(prop(name))

/**
 * Corner radius parsed from a number, a four number list in
 * topLeft/topRight/bottomRight/bottomLeft order, or a map keyed by corner
 * name.
 */
public data class FlutterRadius(
    val topLeft: Double,
    val topRight: Double,
    val bottomRight: Double,
    val bottomLeft: Double,
) {
    /** True when every corner is square. */
    val isZero: Boolean
        get() = topLeft == 0.0 && topRight == 0.0 && bottomRight == 0.0 && bottomLeft == 0.0

    /** True when every corner shares one radius. */
    val isUniform: Boolean
        get() = topLeft == topRight && topRight == bottomRight && bottomRight == bottomLeft

    /**
     * Dart `BorderRadius` expression using the shortest exact constructor.
     */
    public fun toDart(): String =
        when {
            isZero -> {
                "BorderRadius.zero"
            }

            isUniform -> {
                "BorderRadius.circular(${DartLiteral.number(topLeft)})"
            }

            else -> {
                "BorderRadius.only(" +
                    "topLeft: Radius.circular(${DartLiteral.number(topLeft)}), " +
                    "topRight: Radius.circular(${DartLiteral.number(topRight)}), " +
                    "bottomRight: Radius.circular(${DartLiteral.number(bottomRight)}), " +
                    "bottomLeft: Radius.circular(${DartLiteral.number(bottomLeft)}))"
            }
        }

    public companion object {
        /**
         * Parses [value] into a corner radius, or returns null.
         */
        public fun parse(value: MtValue?): FlutterRadius? =
            when (value) {
                is MtValue.Number -> {
                    FlutterRadius(value.value, value.value, value.value, value.value)
                }

                is MtValue.Text -> {
                    value.value.trim().toDoubleOrNull()?.let {
                        FlutterRadius(it, it, it, it)
                    }
                }

                is MtValue.ListValue -> {
                    val numbers = value.items.map { (it as? MtValue.Number)?.value }
                    if (numbers.size == 4 && numbers.all { it != null }) {
                        FlutterRadius(numbers[0]!!, numbers[1]!!, numbers[2]!!, numbers[3]!!)
                    } else {
                        null
                    }
                }

                is MtValue.MapValue -> {
                    fun entry(vararg keys: String): Double? =
                        keys.firstNotNullOfOrNull { (value.entries[it] as? MtValue.Number)?.value }
                    val all = entry("all")
                    val tl = entry("topLeft", "top-left") ?: all
                    val tr = entry("topRight", "top-right") ?: all
                    val br = entry("bottomRight", "bottom-right") ?: all
                    val bl = entry("bottomLeft", "bottom-left") ?: all
                    if (tl == null && tr == null && br == null && bl == null) {
                        null
                    } else {
                        FlutterRadius(tl ?: 0.0, tr ?: 0.0, br ?: 0.0, bl ?: 0.0)
                    }
                }

                else -> {
                    null
                }
            }
    }
}

/**
 * Props every node kind accepts through the shared layout, visibility and
 * accessibility wrappers. Anything outside this set plus the kind specific
 * set is reported as an unknown prop.
 */
internal val flutterCommonProps: Set<String> =
    setOf(
        "padding",
        "margin",
        "width",
        "height",
        "fillMaxWidth",
        "fillMaxHeight",
        "visible",
        "enabled",
        "contentDescription",
        "opacity",
        "flex",
        "alignment",
        "background",
        "cornerRadius",
        "elevation",
        "onClick",
        "route",
        "key",
        "tooltip",
        "semanticsLabel",
        "excludeSemantics",
    )

/**
 * Walks [root] and every descendant in document order.
 */
internal fun walkNodes(root: MtNode): List<MtNode> {
    val out = mutableListOf<MtNode>()

    fun visit(node: MtNode) {
        out += node
        for (child in node.children) visit(child)
    }
    visit(root)
    return out
}
