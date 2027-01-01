package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Conversion of intermediate representation values to TypeScript
 * literals and expressions. Bindings become runtime references, token
 * references become theme lookups and scalars become literals.
 */
public object DrnValues {
    /**
     * Raw text of a value when it is textual, otherwise its display form
     * without quoting. Used for enum and variant matching.
     */
    public fun rawText(value: MtValue): String =
        when (value) {
            is MtValue.Text -> value.value
            is MtValue.Number -> numberText(value.value)
            is MtValue.Bool -> value.value.toString()
            is MtValue.Binding -> value.path
            is MtValue.TokenRef -> value.name
            else -> ""
        }

    /**
     * Numeric value of a scalar, or zero when not numeric.
     */
    public fun numberValue(value: MtValue): Double =
        when (value) {
            is MtValue.Number -> value.value
            is MtValue.Text -> value.value.trim().toDoubleOrNull() ?: 0.0
            is MtValue.Bool -> if (value.value) 1.0 else 0.0
            else -> 0.0
        }

    /**
     * Boolean value of a scalar, accepting common textual spellings.
     */
    public fun boolValue(value: MtValue): Boolean =
        when (value) {
            is MtValue.Bool -> value.value
            is MtValue.Text -> value.value.trim().lowercase() in setOf("true", "yes", "on", "1")
            is MtValue.Number -> value.value != 0.0
            else -> false
        }

    /**
     * Number formatting without a trailing fractional part for integers.
     */
    public fun numberText(number: Double): String =
        when {
            number.isNaN() -> "NaN"
            number.isInfinite() -> if (number > 0) "Infinity" else "-Infinity"
            number == number.toLong().toDouble() -> number.toLong().toString() + ""
            else -> number.toString()
        }

    /**
     * Integer formatting for counts and indices.
     */
    public fun intText(number: Double): String = number.toLong().toString()

    /**
     * Escapes a string for inclusion in a single quoted literal.
     */
    public fun escape(text: String): String {
        val builder = StringBuilder()
        for (ch in text) {
            when (ch) {
                '\\' -> builder.append("\\\\")
                '\'' -> builder.append("\\'")
                '\n' -> builder.append("\\n")
                '\r' -> builder.append("\\r")
                '\t' -> builder.append("\\t")
                '$' -> builder.append("\$")
                else -> builder.append(ch)
            }
        }
        return builder.toString()
    }

    /**
     * Quoted string literal.
     */
    public fun stringLiteral(text: String): String = "'" + escape(text) + "'"

    /**
     * Text value as an expression: literal, binding or token lookup.
     */
    public fun text(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Text -> stringLiteral(value.value)
            is MtValue.Binding -> DrnExpr.reference(value.path)
            is MtValue.TokenRef -> token(value.name, ctx)
            is MtValue.Number -> stringLiteral(numberText(value.value))
            is MtValue.Bool -> stringLiteral(value.value.toString())
            else -> "''"
        }

    /**
     * Numeric value as an expression, preserving bindings.
     */
    public fun number(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Number -> {
                numberText(value.value)
            }

            is MtValue.Binding -> {
                DrnExpr.reference(value.path)
            }

            is MtValue.TokenRef -> {
                token(value.name, ctx)
            }

            is MtValue.Text -> {
                value.value
                    .trim()
                    .toDoubleOrNull()
                    ?.let { numberText(it) } ?: "0"
            }

            else -> {
                "0"
            }
        }

    /**
     * Boolean value as an expression, preserving bindings.
     */
    public fun bool(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Bool -> value.value.toString()
            is MtValue.Binding -> DrnExpr.reference(value.path)
            is MtValue.TokenRef -> token(value.name, ctx)
            else -> boolValue(value).toString()
        }

    /**
     * Color value as an expression in the target color syntax.
     */
    public fun color(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Color -> "'#" + hex6(value.argb) + "'"
            is MtValue.Text -> parseColorText(value.value) ?: "'#000000'"
            is MtValue.Binding -> DrnExpr.reference(value.path)
            is MtValue.TokenRef -> token(value.name, ctx)
            else -> "'#000000'"
        }

    private fun hex8(argb: Long): String = (argb and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')

    private fun hex6(argb: Long): String = (argb and 0xFFFFFFL).toString(16).uppercase().padStart(6, '0')

    private fun parseColorText(text: String): String? {
        val cleaned = text.trim().removePrefix("#").removePrefix("0x")
        val parsed = cleaned.toLongOrNull(16) ?: return null
        val argb = if (cleaned.length <= 6) parsed or 0xFF000000L else parsed
        return "'#" + hex6(argb) + "'"
    }

    /**
     * Theme token lookup expression for a token name.
     */
    public fun token(
        name: String,
        ctx: DrnContext,
    ): String {
        val identifier = DrnNames.identifier(name)
        return "theme." + identifier
    }

    /**
     * Any value as an expression, recursing into collections.
     */
    public fun any(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Text -> {
                stringLiteral(value.value)
            }

            is MtValue.Number -> {
                numberText(value.value)
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Color -> {
                color(value, ctx)
            }

            is MtValue.TokenRef -> {
                token(value.name, ctx)
            }

            is MtValue.Binding -> {
                DrnExpr.reference(value.path)
            }

            is MtValue.ListValue -> {
                value.items.joinToString(", ", "[", "]") { any(it, ctx) }
            }

            is MtValue.MapValue -> {
                value.entries.entries
                    .sortedBy { it.key }
                    .joinToString(", ", "{", "}") {
                        stringLiteral(it.key) + ": " + any(it.value, ctx)
                    }
            }

            MtValue.Null -> {
                "null"
            }
        }

    /**
     * Expression value: bindings and expression text are transpiled,
     * other scalars fall back to their literal form.
     */
    public fun expr(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Binding -> DrnExpr.reference(value.path)
            is MtValue.Text -> DrnExpr.transpile(value.value)
            else -> any(value, ctx)
        }

    /**
     * Alpha channel of a color value in the range zero to one.
     */
    public fun alpha(value: MtValue): Double =
        when (value) {
            is MtValue.Color -> ((value.argb shr 24) and 0xFFL).toDouble() / 255.0
            else -> 1.0
        }

    /**
     * True when the value is a runtime binding rather than a literal.
     */
    public fun isBinding(value: MtValue): Boolean = value is MtValue.Binding

    /**
     * Dimension text with the target unit appended for style contexts.
     */
    public fun dimension(
        value: MtValue,
        ctx: DrnContext,
    ): String = number(value, ctx)
}
