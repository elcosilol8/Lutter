package dev.rotalex.lutter.model.multitarget

/**
 * Static description of one property: type, default, range and enum domain.
 */
public data class MtPropSpec(
    val name: String,
    val valueType: String,
    val defaultValue: MtValue?,
    val minValue: Double?,
    val maxValue: Double?,
    val enumValues: List<String>,
    val description: String,
    val inheritable: Boolean,
) {
    /**
     * True when the value satisfies type, range and enum constraints.
     * Token references and bindings are accepted for any typed prop.
     */
    public fun accepts(value: MtValue): Boolean {
        if (value is MtValue.TokenRef || value is MtValue.Binding || value == MtValue.Null) return true
        val typeOk =
            when (valueType) {
                "text" -> value is MtValue.Text
                "number" -> value is MtValue.Number
                "bool" -> value is MtValue.Bool
                "color" -> value is MtValue.Color || (value is MtValue.Text && MtColors.parse(value.value) != null)
                else -> true
            }
        if (!typeOk) return false
        if (value is MtValue.Number) {
            if (minValue != null && value.value < minValue) return false
            if (maxValue != null && value.value > maxValue) return false
            if (value.value.isNaN() || value.value.isInfinite()) return false
        }
        if (enumValues.isNotEmpty() && value is MtValue.Text && value.value.isNotEmpty()) {
            if (value.value !in enumValues) return false
        }
        return true
    }

    /**
     * Human readable expectation, for diagnostics.
     */
    public fun expectation(): String {
        val parts = mutableListOf(valueType)
        if (minValue != null || maxValue != null) {
            parts.add(
                "between " + (minValue?.let { MtNumbers.format(it) } ?: "-inf") +
                    " and " + (maxValue?.let { MtNumbers.format(it) } ?: "inf"),
            )
        }
        if (enumValues.isNotEmpty()) parts.add("one of " + enumValues.joinToString())
        return parts.joinToString(", ")
    }

    /**
     * Clamps a numeric value into the declared range.
     */
    public fun clamped(value: MtValue): MtValue {
        if (value !is MtValue.Number) return value
        var result = value.value
        if (minValue != null && result < minValue) result = minValue
        if (maxValue != null && result > maxValue) result = maxValue
        return MtValue.Number(result)
    }
}

/**
 * Catalog of common and structural properties.
 */
public object MtPropCatalog {
    /**
     * All property specifications in catalog order.
     */
    public val specs: List<MtPropSpec> =
        listOf(
            MtPropSpec(
                name = "text",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Visible text content.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "label",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Short label naming the control.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "placeholder",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Hint shown while the field is empty.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "color",
                valueType = "color",
                defaultValue = null,
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Foreground color or token.",
                inheritable = true,
            ),
            MtPropSpec(
                name = "background",
                valueType = "color",
                defaultValue = null,
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Background color or token.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "fontSize",
                valueType = "number",
                defaultValue = MtValue.Number(16.0),
                minValue = 6.0,
                maxValue = 96.0,
                enumValues = emptyList(),
                description = "Font size in density independent units.",
                inheritable = true,
            ),
            MtPropSpec(
                name = "fontWeight",
                valueType = "text",
                defaultValue = MtValue.Text("normal"),
                minValue = null,
                maxValue = null,
                enumValues = listOf("thin", "light", "normal", "medium", "semibold", "bold", "black"),
                description = "Font weight name.",
                inheritable = true,
            ),
            MtPropSpec(
                name = "padding",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 256.0,
                enumValues = emptyList(),
                description = "Inner spacing on all sides.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "margin",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 256.0,
                enumValues = emptyList(),
                description = "Outer spacing on all sides.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "gap",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 128.0,
                enumValues = emptyList(),
                description = "Spacing between children.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "width",
                valueType = "number",
                defaultValue = null,
                minValue = 0.0,
                maxValue = 4096.0,
                enumValues = emptyList(),
                description = "Explicit width; absent means intrinsic.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "height",
                valueType = "number",
                defaultValue = null,
                minValue = 0.0,
                maxValue = 4096.0,
                enumValues = emptyList(),
                description = "Explicit height; absent means intrinsic.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "fillMaxWidth",
                valueType = "bool",
                defaultValue = MtValue.Bool(false),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Stretch to the available width.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "fillMaxHeight",
                valueType = "bool",
                defaultValue = MtValue.Bool(false),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Stretch to the available height.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "alignment",
                valueType = "text",
                defaultValue = MtValue.Text("start"),
                minValue = null,
                maxValue = null,
                enumValues =
                    listOf(
                        "start",
                        "center",
                        "end",
                        "stretch",
                        "top",
                        "bottom",
                        "centerStart",
                        "centerEnd",
                        "topStart",
                        "topEnd",
                        "bottomStart",
                        "bottomEnd",
                    ),
                description = "Cross axis or content alignment.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "arrangement",
                valueType = "text",
                defaultValue = MtValue.Text("start"),
                minValue = null,
                maxValue = null,
                enumValues = listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly"),
                description = "Main axis distribution of children.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "cornerRadius",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 128.0,
                enumValues = emptyList(),
                description = "Corner rounding radius.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "elevation",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 64.0,
                enumValues = emptyList(),
                description = "Shadow elevation level.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "enabled",
                valueType = "bool",
                defaultValue = MtValue.Bool(true),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Whether the control accepts input.",
                inheritable = true,
            ),
            MtPropSpec(
                name = "visible",
                valueType = "bool",
                defaultValue = MtValue.Bool(true),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Whether the node is rendered.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "contentDescription",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Accessibility description.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "onClick",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Action name dispatched on activation.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "route",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Navigation route target.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "src",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Image or media source reference.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "icon",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Icon name from the shared icon set.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "checked",
                valueType = "bool",
                defaultValue = MtValue.Bool(false),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Checked state of a toggle control.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "value",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Numeric value of a range or progress control.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "min",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Lower bound of a numeric range.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "max",
                valueType = "number",
                defaultValue = MtValue.Number(1.0),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Upper bound of a numeric range.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "component",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Component name for an instance node.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "condition",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Condition expression for a conditional node.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "items",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Binding path of the repeated collection.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "selected",
                valueType = "bool",
                defaultValue = MtValue.Bool(false),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Selected state in a group.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "title",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Title text for bars and dialogs.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "subtitle",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Secondary text under a title.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "weight",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 100.0,
                enumValues = emptyList(),
                description = "Flex weight inside a row or column.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "opacity",
                valueType = "number",
                defaultValue = MtValue.Number(1.0),
                minValue = 0.0,
                maxValue = 1.0,
                enumValues = emptyList(),
                description = "Opacity from transparent to opaque.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "maxLines",
                valueType = "number",
                defaultValue = MtValue.Number(0.0),
                minValue = 0.0,
                maxValue = 100.0,
                enumValues = emptyList(),
                description = "Maximum text lines; zero means unlimited.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "keyboardType",
                valueType = "text",
                defaultValue = MtValue.Text("text"),
                minValue = null,
                maxValue = null,
                enumValues = listOf("text", "number", "email", "password", "phone", "url", "decimal"),
                description = "Keyboard flavor for text input.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "columns",
                valueType = "number",
                defaultValue = MtValue.Number(2.0),
                minValue = 1.0,
                maxValue = 12.0,
                enumValues = emptyList(),
                description = "Column count for a grid.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "orientation",
                valueType = "text",
                defaultValue = MtValue.Text("vertical"),
                minValue = null,
                maxValue = null,
                enumValues = listOf("vertical", "horizontal"),
                description = "Scroll or layout orientation.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "role",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Explicit accessibility role override.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "testTag",
                valueType = "text",
                defaultValue = MtValue.Text(""),
                minValue = null,
                maxValue = null,
                enumValues = emptyList(),
                description = "Stable tag for UI tests.",
                inheritable = false,
            ),
            MtPropSpec(
                name = "variant",
                valueType = "text",
                defaultValue = MtValue.Text("filled"),
                minValue = null,
                maxValue = null,
                enumValues = listOf("filled", "outlined", "text", "tonal", "elevated"),
                description = "Visual variant of a control.",
                inheritable = false,
            ),
        )

    private val byName: Map<String, MtPropSpec> = specs.associateBy { it.name }

    /**
     * Specification for a property, or null for custom properties.
     */
    public fun spec(name: String): MtPropSpec? = byName[name]

    /**
     * True when the property is in the catalog.
     */
    public fun isKnown(name: String): Boolean = name in byName

    /**
     * Default value for a property, or null when it has none.
     */
    public fun defaultOf(name: String): MtValue? = byName[name]?.defaultValue

    /**
     * Properties inherited from ancestors when absent on a node.
     */
    public fun inheritableProps(): List<MtPropSpec> = specs.filter { it.inheritable }

    /**
     * Properties with an enumerated text domain.
     */
    public fun enumProps(): List<MtPropSpec> = specs.filter { it.enumValues.isNotEmpty() }

    /**
     * Properties of one value type.
     */
    public fun byType(valueType: String): List<MtPropSpec> = specs.filter { it.valueType == valueType }

    /**
     * Properties relevant to a kind: required plus recommended plus layout basics.
     */
    public fun relevantFor(kind: String): List<MtPropSpec> {
        val kindSpec = MtKindCatalog.spec(kind) ?: return specs
        val names = LinkedHashSet<String>()
        names.addAll(kindSpec.requiredProps)
        names.addAll(kindSpec.recommendedProps)
        names.addAll(listOf("padding", "margin", "visible", "contentDescription", "testTag"))
        return names.mapNotNull { byName[it] }
    }

    /**
     * Closest catalog name by edit distance, for typo suggestions.
     */
    public fun suggest(name: String): String? {
        var best: String? = null
        var bestDistance = Int.MAX_VALUE
        for (spec in specs) {
            val distance = editDistance(name.lowercase(), spec.name.lowercase())
            if (distance < bestDistance) {
                bestDistance = distance
                best = spec.name
            }
        }
        return if (bestDistance <= 3) best else null
    }

    /**
     * Levenshtein distance between two strings.
     */
    public fun editDistance(
        a: String,
        b: String,
    ): Int {
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[b.length]
    }
}
