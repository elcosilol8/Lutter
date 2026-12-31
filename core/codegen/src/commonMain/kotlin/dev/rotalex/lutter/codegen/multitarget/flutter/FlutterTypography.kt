package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Text style mapping: font weight names, Material text theme roles,
 * alignment, decoration and overflow, plus assembly of a Dart `TextStyle`
 * expression from node props.
 */
public object FlutterTypography {
    /**
     * Font weight names documents use, mapped to Dart `FontWeight`
     * constants. Numeric weights from 100 to 900 map to `FontWeight.w100`
     * through `FontWeight.w900`.
     */
    public val fontWeights: Map<String, String> =
        mapOf(
            "thin" to "FontWeight.w100",
            "extralight" to "FontWeight.w200",
            "light" to "FontWeight.w300",
            "normal" to "FontWeight.w400",
            "regular" to "FontWeight.w400",
            "medium" to "FontWeight.w500",
            "semibold" to "FontWeight.w600",
            "bold" to "FontWeight.w700",
            "extrabold" to "FontWeight.w800",
            "black" to "FontWeight.w900",
            "heavy" to "FontWeight.w900",
        )

    /**
     * Material 3 text theme roles keyed by normalised token name.
     */
    public val textThemeRoles: Map<String, String> =
        mapOf(
            "displaylarge" to "displayLarge",
            "displaymedium" to "displayMedium",
            "displaysmall" to "displaySmall",
            "headlinelarge" to "headlineLarge",
            "headlinemedium" to "headlineMedium",
            "headlinesmall" to "headlineSmall",
            "titlelarge" to "titleLarge",
            "titlemedium" to "titleMedium",
            "titlesmall" to "titleSmall",
            "bodylarge" to "bodyLarge",
            "bodymedium" to "bodyMedium",
            "bodysmall" to "bodySmall",
            "labellarge" to "labelLarge",
            "labelmedium" to "labelMedium",
            "labelsmall" to "labelSmall",
        )

    /**
     * Default font sizes for the Material 3 text roles, used when a theme
     * token names a role but only carries a size.
     */
    public val roleFontSizes: Map<String, Double> =
        mapOf(
            "displayLarge" to 57.0,
            "displayMedium" to 45.0,
            "displaySmall" to 36.0,
            "headlineLarge" to 32.0,
            "headlineMedium" to 28.0,
            "headlineSmall" to 24.0,
            "titleLarge" to 22.0,
            "titleMedium" to 16.0,
            "titleSmall" to 14.0,
            "bodyLarge" to 16.0,
            "bodyMedium" to 14.0,
            "bodySmall" to 12.0,
            "labelLarge" to 14.0,
            "labelMedium" to 12.0,
            "labelSmall" to 11.0,
        )

    /**
     * The `TextTheme` role for a token or style name, accepting spellings
     * such as `headline-medium`, `headlineMedium` and `headline_medium`.
     */
    public fun textThemeRole(name: String): String? = textThemeRoles[FlutterColors.normalizeTokenName(name)]

    /**
     * Dart `FontWeight` expression for a weight value stored as a number
     * (100..900), a name (`bold`) or numeric text.
     */
    public fun fontWeight(value: MtValue?): String? =
        when (value) {
            is MtValue.Number -> {
                fontWeightForNumber(value.value)
            }

            is MtValue.Text -> {
                val trimmed = value.value.trim()
                fontWeights[FlutterColors.normalizeTokenName(trimmed)]
                    ?: trimmed.toDoubleOrNull()?.let { fontWeightForNumber(it) }
            }

            else -> {
                null
            }
        }

    /**
     * Rounds a numeric weight to the nearest hundred Flutter supports.
     */
    public fun fontWeightForNumber(weight: Double): String {
        val rounded = ((weight / 100.0).toInt().coerceIn(1, 9)) * 100
        return "FontWeight.w$rounded"
    }

    /**
     * Dart `TextAlign` expression for an alignment name, or null when the
     * name is not a text alignment.
     */
    public fun textAlign(name: String): String? =
        when (name.trim().lowercase()) {
            "left", "start" -> "TextAlign.left"
            "right", "end" -> "TextAlign.right"
            "center" -> "TextAlign.center"
            "justify" -> "TextAlign.justify"
            else -> null
        }

    /**
     * Dart `TextOverflow` expression for an overflow name.
     */
    public fun textOverflow(name: String): String? =
        when (name.trim().lowercase()) {
            "clip" -> "TextOverflow.clip"
            "ellipsis" -> "TextOverflow.ellipsis"
            "fade" -> "TextOverflow.fade"
            "visible" -> "TextOverflow.visible"
            else -> null
        }

    /**
     * Dart `TextDecoration` expression for a decoration name. Combined
     * decorations separated by spaces or commas become
     * `TextDecoration.combine`.
     */
    public fun textDecoration(name: String): String? {
        val parts =
            name
                .split(',', ' ')
                .map { it.trim().lowercase() }
                .filter { it.isNotEmpty() && it != "none" }
        if (parts.isEmpty()) {
            return if (name.trim().lowercase() == "none") {
                "TextDecoration.none"
            } else {
                null
            }
        }
        val mapped =
            parts.map { part ->
                when (part) {
                    "underline" -> "TextDecoration.underline"
                    "overline" -> "TextDecoration.overline"
                    "linethrough", "line-through", "strikethrough" -> "TextDecoration.lineThrough"
                    else -> return null
                }
            }
        return if (mapped.size == 1) {
            mapped.single()
        } else {
            "TextDecoration.combine([${mapped.joinToString(", ")}])"
        }
    }

    /**
     * Props that contribute to a `TextStyle`.
     */
    public val styleProps: Set<String> =
        setOf(
            "color",
            "fontSize",
            "fontWeight",
            "fontFamily",
            "letterSpacing",
            "lineHeight",
            "decoration",
            "fontStyle",
            "textStyle",
        )

    /**
     * Builds a Dart `TextStyle` expression from the style props of [node].
     * [colorExpression] resolves the `color` prop because colour tokens
     * need theme context. Returns null when the node carries no style
     * props at all, so plain text stays plain.
     */
    public fun textStyle(
        node: MtNode,
        colorExpression: (MtValue) -> DartExpr?,
        report: FlutterReport,
    ): DartExpr? {
        val role = node.textOrNull("textStyle")?.let { textThemeRole(it) }
        val hasStyle = styleProps.any { node.hasProp(it) }
        if (!hasStyle) return null
        if (role != null && styleProps.none { it != "textStyle" && node.hasProp(it) }) {
            return DartExpr.runtime("Theme.of(context).textTheme.$role")
        }
        val call = DartCall("TextStyle")
        var isConst = true
        node.prop("color")?.let { colorValue ->
            val expr = colorExpression(colorValue)
            if (expr == null) {
                report.warning(
                    FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                    "color ${describeValue(colorValue)} on node '${node.id.value}' " +
                        "is not a colour and was ignored",
                    node.id,
                )
            } else {
                call.named("color", expr)
                isConst = isConst && expr.isConst
            }
        }
        node.numberPropOrNull("fontSize")?.let { size ->
            if (size <= 0.0) {
                report.warning(
                    FlutterDiagnosticCode.PROP_OUT_OF_RANGE,
                    "fontSize $size on node '${node.id.value}' must be positive and was ignored",
                    node.id,
                )
            } else {
                call.named("fontSize", DartLiteral.number(size), isConst = true)
            }
        }
        fontWeight(node.prop("fontWeight"))?.let { weight ->
            call.named("fontWeight", weight, isConst = true)
        }
        node.textOrNull("fontFamily")?.let { family ->
            call.named("fontFamily", DartLiteral.string(family), isConst = true)
        }
        node.numberPropOrNull("letterSpacing")?.let { spacing ->
            call.named("letterSpacing", DartLiteral.number(spacing), isConst = true)
        }
        node.numberPropOrNull("lineHeight")?.let { height ->
            call.named("height", DartLiteral.number(height), isConst = true)
        }
        node.textOrNull("decoration")?.let { decoration ->
            textDecoration(decoration)?.let {
                call.named("decoration", it, isConst = true)
            }
        }
        node.textOrNull("fontStyle")?.let { style ->
            when (style.trim().lowercase()) {
                "italic" -> {
                    call.named("fontStyle", "FontStyle.italic", isConst = true)
                }

                "normal" -> {
                    call.named("fontStyle", "FontStyle.normal", isConst = true)
                }

                else -> {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "fontStyle '$style' on node '${node.id.value}' is not italic or normal",
                        node.id,
                    )
                }
            }
        }
        val rendered = call.render()
        if (role != null) {
            return DartExpr.runtime(
                "Theme.of(context).textTheme.$role?.copyWith(" +
                    copyWithArguments(rendered.code) + ")",
            )
        }
        return DartExpr(rendered.code, isConst = isConst && rendered.isConst)
    }

    /**
     * Extracts the argument list text from a rendered `TextStyle(...)`
     * call so it can be reused inside `copyWith(...)`.
     */
    internal fun copyWithArguments(renderedCall: String): String {
        val open = renderedCall.indexOf('(')
        val close = renderedCall.lastIndexOf(')')
        if (open < 0 || close <= open) return ""
        return renderedCall.substring(open + 1, close).trim().trimEnd(',')
    }
}
