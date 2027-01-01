package dev.rotalex.lutter.editor.redesign

/**
 * Field validation rules for the inspector.
 *
 * Values clamp on commit, never while typing; an out-of-range commit
 * shows the error state and the allowed range in the status line, not a
 * dialog. Rules are keyed by field label so every node kind sharing a
 * field shares its rule.
 *
 * Allowed numeric range for one field.
 */
public data class RdFieldRule(
    val fieldLabel: String,
    val kind: String,
    val minValue: Double,
    val maxValue: Double,
) {
    /** Whether [value] is inside the allowed range. */
    public fun accepts(value: Double): Boolean = value in minValue..maxValue

    /** [value] clamped into the allowed range. */
    public fun clamp(value: Double): Double = value.coerceIn(minValue, maxValue)

    /** Range label for the status line. */
    public fun rangeLabel(): String = minValue.toInt().toString() + " to " + maxValue.toInt().toString()
}

/** Validation rules and text parsing. */
public object RdValidation {
    /** All rules. */
    public val rules: List<RdFieldRule> =
        listOf(
            RdFieldRule(
                fieldLabel = "x",
                kind = "number",
                minValue = -10000.0,
                maxValue = 10000.0,
            ),
            RdFieldRule(
                fieldLabel = "y",
                kind = "number",
                minValue = -10000.0,
                maxValue = 10000.0,
            ),
            RdFieldRule(
                fieldLabel = "width",
                kind = "number",
                minValue = 0.0,
                maxValue = 10000.0,
            ),
            RdFieldRule(
                fieldLabel = "height",
                kind = "number",
                minValue = 0.0,
                maxValue = 10000.0,
            ),
            RdFieldRule(
                fieldLabel = "rotation",
                kind = "number",
                minValue = -360.0,
                maxValue = 360.0,
            ),
            RdFieldRule(
                fieldLabel = "gap",
                kind = "number",
                minValue = 0.0,
                maxValue = 512.0,
            ),
            RdFieldRule(
                fieldLabel = "padding",
                kind = "number",
                minValue = 0.0,
                maxValue = 512.0,
            ),
            RdFieldRule(
                fieldLabel = "radius",
                kind = "number",
                minValue = 0.0,
                maxValue = 256.0,
            ),
            RdFieldRule(
                fieldLabel = "opacity",
                kind = "slider",
                minValue = 0.0,
                maxValue = 100.0,
            ),
            RdFieldRule(
                fieldLabel = "size",
                kind = "number",
                minValue = 8.0,
                maxValue = 96.0,
            ),
            RdFieldRule(
                fieldLabel = "weight",
                kind = "number",
                minValue = 100.0,
                maxValue = 900.0,
            ),
            RdFieldRule(
                fieldLabel = "line height",
                kind = "number",
                minValue = 8.0,
                maxValue = 160.0,
            ),
            RdFieldRule(
                fieldLabel = "letter spacing",
                kind = "number",
                minValue = -2.0,
                maxValue = 8.0,
            ),
            RdFieldRule(
                fieldLabel = "max lines",
                kind = "number",
                minValue = 1.0,
                maxValue = 50.0,
            ),
            RdFieldRule(
                fieldLabel = "stroke width",
                kind = "number",
                minValue = 0.0,
                maxValue = 64.0,
            ),
            RdFieldRule(
                fieldLabel = "value",
                kind = "slider",
                minValue = 0.0,
                maxValue = 100.0,
            ),
            RdFieldRule(
                fieldLabel = "min",
                kind = "number",
                minValue = -1000.0,
                maxValue = 1000.0,
            ),
            RdFieldRule(
                fieldLabel = "max",
                kind = "number",
                minValue = -1000.0,
                maxValue = 1000.0,
            ),
            RdFieldRule(
                fieldLabel = "steps",
                kind = "number",
                minValue = 0.0,
                maxValue = 100.0,
            ),
            RdFieldRule(
                fieldLabel = "max length",
                kind = "number",
                minValue = 1.0,
                maxValue = 1000.0,
            ),
            RdFieldRule(
                fieldLabel = "thickness",
                kind = "number",
                minValue = 0.0,
                maxValue = 32.0,
            ),
            RdFieldRule(
                fieldLabel = "inset",
                kind = "number",
                minValue = 0.0,
                maxValue = 256.0,
            ),
            RdFieldRule(
                fieldLabel = "zoom",
                kind = "number",
                minValue = 25.0,
                maxValue = 400.0,
            ),
        )

    /** Rule for [fieldLabel], or null when unconstrained. */
    public fun ruleFor(fieldLabel: String): RdFieldRule? = rules.firstOrNull { it.fieldLabel == fieldLabel }

    /** Parses a numeric field value; null when not a number. */
    public fun parseNumber(text: String): Double? = text.trim().toDoubleOrNull()

    /**
     * Commits [text] for [fieldLabel]: parsed, clamped, or null when the
     * text is not a number and the field must show its error state.
     */
    public fun commit(
        fieldLabel: String,
        text: String,
    ): Double? {
        val parsed = parseNumber(text) ?: return null
        val rule = ruleFor(fieldLabel) ?: return parsed
        return rule.clamp(parsed)
    }

    /** Whether a token name is a valid identifier for the theme section. */
    public fun validTokenName(name: String): Boolean =
        name.isNotEmpty() &&
            name.first().isLetter() &&
            name.all { it.isLetterOrDigit() || it == '-' || it == '_' }

    /** Whether a page route is well formed. */
    public fun validRoute(route: String): Boolean =
        route.startsWith("/") && !route.contains(" ") && !route.contains("//")
}
