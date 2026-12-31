
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Translates an IR value to a Kotlin expression in the current scope.
 *
 * Bindings resolve to component parameters first, then to the repeat item,
 * then to the screen state. Token references resolve to the Material theme
 * when a role exists and to the generated token object otherwise.
 */
internal fun composeValueExpr(
    value: MtValue,
    ctx: ComposeEmitContext,
): String =
    when (value) {
        is MtValue.Text -> {
            composeKotlinStringLiteral(value.value)
        }

        is MtValue.Number -> {
            composeFormatNumber(value.value)
        }

        is MtValue.Bool -> {
            value.value.toString()
        }

        is MtValue.Color -> {
            ctx.imports.add("androidx.compose.ui.graphics.Color")
            composeColorLiteral(value.argb)
        }

        is MtValue.TokenRef -> {
            composeTokenExpr(value.name, ctx)
        }

        is MtValue.Binding -> {
            composeBindingExpr(value.path, ctx)
        }

        is MtValue.ListValue -> {
            value.items.joinToString(", ", "listOf(", ")") { composeValueExpr(it, ctx) }
        }

        is MtValue.MapValue -> {
            value.entries.entries.joinToString(", ", "mapOf(", ")") { entry ->
                composeKotlinStringLiteral(entry.key) + " to " + composeValueExpr(entry.value, ctx)
            }
        }

        MtValue.Null -> {
            "null"
        }
    }

/**
 * Translation of IR values, bindings and tokens to Compose expressions.
 *
 * Resolves a binding path to a Kotlin expression.
 */
internal fun composeBindingExpr(
    path: String,
    ctx: ComposeEmitContext,
): String {
    val segments = composeBindingSegments(path)
    if (segments.isEmpty()) return "null"
    val head = segments.first()
    if (head == "item" && ctx.itemVariable != null) {
        val rest = segments.drop(1)
        return if (rest.isEmpty()) {
            ctx.itemVariable!!
        } else {
            ctx.itemVariable + rest.joinToString("") { "." + composeSafeIdentifier(it) }
        }
    }
    if (composeSafeIdentifier(head) in ctx.componentParameterNames()) {
        return segments
            .mapIndexed { index, segment ->
                if (index == 0) composeSafeIdentifier(segment) else "." + composeSafeIdentifier(segment)
            }.joinToString("")
    }
    if (head == "theme" && segments.size > 1) {
        return composeTokenExpr(segments.drop(1).joinToString("."), ctx)
    }
    val field = composeBindingFieldName(path)
    return if (ctx.hasState) "state.$field" else field
}

/** Resolves a theme token reference to a Kotlin expression. */
internal fun composeTokenExpr(
    tokenName: String,
    ctx: ComposeEmitContext,
): String {
    val colorRole = composeColorRole(tokenName)
    if (colorRole != null) {
        ctx.imports.add("androidx.compose.material3.MaterialTheme")
        return "MaterialTheme.colorScheme.$colorRole"
    }
    val typographyRole = composeTypographyRole(tokenName)
    if (typographyRole != null) {
        ctx.imports.add("androidx.compose.material3.MaterialTheme")
        return "MaterialTheme.typography.$typographyRole"
    }
    val shapeRole = composeShapeRole(tokenName)
    if (shapeRole != null) {
        ctx.imports.add("androidx.compose.material3.MaterialTheme")
        return "MaterialTheme.shapes.$shapeRole"
    }
    ctx.imports.add(ctx.options.subPackage("theme") + ".LutterTokens")
    return "LutterTokens." + composeTokenPropertyName(tokenName)
}

/** Expression for a text valued property, with a literal fallback. */
internal fun composeTextExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    vararg names: String,
    default: String = "",
): String {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return when (value) {
            is MtValue.Text -> {
                if (ctx.options.extractStringResources && value.value.isNotBlank() && name != "route") {
                    ctx.imports.add(ctx.options.subPackage("resources") + ".LutterStrings")
                    "LutterStrings." + composeStringResourceName(node, name, value.value)
                } else {
                    composeKotlinStringLiteral(value.value)
                }
            }

            is MtValue.Number -> {
                composeKotlinStringLiteral(composeFormatNumber(value.value))
            }

            is MtValue.Bool -> {
                composeKotlinStringLiteral(value.value.toString())
            }

            else -> {
                composeValueExpr(value, ctx) + ".toString()"
            }
        }
    }
    return composeKotlinStringLiteral(default)
}

/** Stable resource property name for an extracted string literal. */
internal fun composeStringResourceName(
    node: MtNode,
    propName: String,
    text: String,
): String {
    val base = composeCamelCase(node.id.value + " " + propName, "text")
    val hash = (text.hashCode() and 0x7fffffff).toString(16)
    return base + hash.replaceFirstChar { it.uppercase() }
}

/** Expression for a color valued property, or null when absent. */
internal fun composeColorExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    vararg names: String,
): String? {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return composeColorValueExpr(value, ctx)
    }
    return null
}

/** Expression for a single color value. */
internal fun composeColorValueExpr(
    value: MtValue,
    ctx: ComposeEmitContext,
): String =
    when (value) {
        is MtValue.Color -> {
            ctx.imports.add("androidx.compose.ui.graphics.Color")
            composeColorLiteral(value.argb)
        }

        is MtValue.Text -> {
            val parsed = composeParseHexColor(value.value)
            if (parsed != null) {
                ctx.imports.add("androidx.compose.ui.graphics.Color")
                composeColorLiteral(parsed)
            } else {
                composeTokenExpr(value.value, ctx)
            }
        }

        is MtValue.TokenRef -> {
            composeTokenExpr(value.name, ctx)
        }

        is MtValue.Binding -> {
            composeBindingExpr(value.path, ctx)
        }

        else -> {
            ctx.imports.add("androidx.compose.ui.graphics.Color")
            "Color.Unspecified"
        }
    }

/** Expression for a density pixel property, or null when absent. */
internal fun composeDpExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    vararg names: String,
): String? {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return composeDpValueExpr(value, ctx)
    }
    return null
}

/** Expression for a single density pixel value. */
internal fun composeDpValueExpr(
    value: MtValue,
    ctx: ComposeEmitContext,
): String =
    when (value) {
        is MtValue.Number -> {
            ctx.imports.add("androidx.compose.ui.unit.dp")
            composeFormatNumber(value.value) + ".dp"
        }

        is MtValue.Text -> {
            val numeric =
                value.value
                    .removeSuffix("dp")
                    .trim()
                    .toDoubleOrNull()
            if (numeric != null) {
                ctx.imports.add("androidx.compose.ui.unit.dp")
                composeFormatNumber(numeric) + ".dp"
            } else {
                composeTokenExpr(value.value, ctx)
            }
        }

        is MtValue.TokenRef -> {
            composeTokenExpr(value.name, ctx)
        }

        is MtValue.Binding -> {
            composeBindingExpr(value.path, ctx)
        }

        else -> {
            ctx.imports.add("androidx.compose.ui.unit.dp")
            "0.dp"
        }
    }

/** Expression for a scalable pixel property, or null when absent. */
internal fun composeSpExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    vararg names: String,
): String? {
    for (name in names) {
        val value = node.prop(name) ?: continue
        return when (value) {
            is MtValue.Number -> {
                ctx.imports.add("androidx.compose.ui.unit.sp")
                composeFormatNumber(value.value) + ".sp"
            }

            is MtValue.Text -> {
                val numeric =
                    value.value
                        .removeSuffix("sp")
                        .trim()
                        .toDoubleOrNull()
                if (numeric != null) {
                    ctx.imports.add("androidx.compose.ui.unit.sp")
                    composeFormatNumber(numeric) + ".sp"
                } else {
                    composeTokenExpr(value.value, ctx)
                }
            }

            is MtValue.TokenRef -> {
                composeTokenExpr(value.name, ctx)
            }

            is MtValue.Binding -> {
                composeBindingExpr(value.path, ctx)
            }

            else -> {
                composeValueExpr(value, ctx)
            }
        }
    }
    return null
}

/** Expression for a boolean property with a fallback. */
internal fun composeBoolExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    name: String,
    default: Boolean,
): String =
    when (val value = node.prop(name)) {
        is MtValue.Bool -> value.value.toString()
        is MtValue.Binding -> composeBindingExpr(value.path, ctx)
        is MtValue.Text -> (value.value.lowercase() == "true").toString()
        else -> default.toString()
    }

/** Expression for a float property with a fallback. */
internal fun composeFloatExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    name: String,
    default: Double,
): String =
    when (val value = node.prop(name)) {
        is MtValue.Number -> composeFloatLiteral(value.value)
        is MtValue.Binding -> composeBindingExpr(value.path, ctx)
        is MtValue.Text -> composeFloatLiteral(value.value.toDoubleOrNull() ?: default)
        else -> composeFloatLiteral(default)
    }

/** Expression for an integer property with a fallback. */
internal fun composeIntExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    name: String,
    default: Int,
): String =
    when (val value = node.prop(name)) {
        is MtValue.Number -> composeFormatNumber(value.value)
        is MtValue.Binding -> composeBindingExpr(value.path, ctx)
        is MtValue.Text -> (value.value.toIntOrNull() ?: default).toString()
        else -> default.toString()
    }

/** Font weight expression from a numeric or named property. */
internal fun composeFontWeightExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val value = node.prop("fontWeight") ?: return null
    ctx.imports.add("androidx.compose.ui.text.font.FontWeight")
    return when (value) {
        is MtValue.Number -> {
            when {
                value.value <= 150 -> "FontWeight.Thin"
                value.value <= 250 -> "FontWeight.ExtraLight"
                value.value <= 350 -> "FontWeight.Light"
                value.value <= 450 -> "FontWeight.Normal"
                value.value <= 550 -> "FontWeight.Medium"
                value.value <= 650 -> "FontWeight.SemiBold"
                value.value <= 750 -> "FontWeight.Bold"
                value.value <= 850 -> "FontWeight.ExtraBold"
                else -> "FontWeight.Black"
            }
        }

        is MtValue.Text -> {
            composeFontWeights[composeCatalogKey(value.value)] ?: "FontWeight.Normal"
        }

        is MtValue.Binding -> {
            composeBindingExpr(value.path, ctx)
        }

        is MtValue.TokenRef -> {
            composeTokenExpr(value.name, ctx)
        }

        else -> {
            "FontWeight.Normal"
        }
    }
}

/** Text alignment expression from the alignment properties. */
internal fun composeTextAlignExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val raw = node.composeFirstText("textAlign", "alignment") ?: return null
    val mapped = composeTextAlignments[composeCatalogKey(raw)] ?: return null
    ctx.imports.add("androidx.compose.ui.text.style.TextAlign")
    return mapped
}

/** Horizontal alignment expression for column children. */
internal fun composeHorizontalAlignmentExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val raw = node.composeFirstText("alignment", "horizontalAlignment") ?: return null
    val mapped = composeHorizontalAlignments[composeCatalogKey(raw)] ?: return null
    ctx.imports.add("androidx.compose.ui.Alignment")
    return mapped
}

/** Vertical alignment expression for row children. */
internal fun composeVerticalAlignmentExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val raw = node.composeFirstText("alignment", "verticalAlignment") ?: return null
    val mapped = composeVerticalAlignments[composeCatalogKey(raw)] ?: return null
    ctx.imports.add("androidx.compose.ui.Alignment")
    return mapped
}

/** Box content alignment expression. */
internal fun composeBoxAlignmentExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val raw = node.composeFirstText("alignment", "contentAlignment") ?: return null
    val mapped = composeBoxAlignments[composeCatalogKey(raw)] ?: return null
    ctx.imports.add("androidx.compose.ui.Alignment")
    return mapped
}

/** Arrangement expression, honoring a numeric gap as spaced arrangement. */
internal fun composeArrangementExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    vertical: Boolean,
): String? {
    val gap = node.composeNumberProp("gap")
    if (gap != null && gap > 0) {
        ctx.imports.add("androidx.compose.foundation.layout.Arrangement")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        val alignment = node.composeFirstText("alignment")
        val suffix =
            when {
                alignment == null -> ""
                vertical && composeCatalogKey(alignment) == "bottom" -> ", Alignment.Bottom"
                vertical && composeCatalogKey(alignment) == "center" -> ", Alignment.CenterVertically"
                !vertical && composeCatalogKey(alignment) == "end" -> ", Alignment.End"
                !vertical && composeCatalogKey(alignment) == "center" -> ", Alignment.CenterHorizontally"
                else -> ""
            }
        if (suffix.isNotEmpty()) ctx.imports.add("androidx.compose.ui.Alignment")
        return "Arrangement.spacedBy(" + composeFormatNumber(gap) + ".dp" + suffix + ")"
    }
    val raw = node.composeFirstText("arrangement") ?: return null
    val mapped = composeArrangements[composeCatalogKey(raw)] ?: return null
    if (vertical && mapped == "Arrangement.Start") return "Arrangement.Top"
    if (vertical && mapped == "Arrangement.End") return "Arrangement.Bottom"
    if (!vertical && mapped == "Arrangement.Top") return "Arrangement.Start"
    if (!vertical && mapped == "Arrangement.Bottom") return "Arrangement.End"
    ctx.imports.add("androidx.compose.foundation.layout.Arrangement")
    return mapped
}

/** Condition expression for conditional and visibility handling. */
internal fun composeConditionExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val condition = node.prop("condition")
    if (condition is MtValue.Binding) return composeBindingExpr(condition.path, ctx)
    if (condition is MtValue.Bool) return condition.value.toString()
    if (condition is MtValue.Text) {
        return if (composeIsValidBindingPath(condition.value)) {
            composeBindingExpr(condition.value, ctx)
        } else {
            composeKotlinStringLiteral(condition.value) + ".isNotEmpty()"
        }
    }
    val visible = node.prop("visible")
    if (visible is MtValue.Binding) return composeBindingExpr(visible.path, ctx)
    if (visible is MtValue.Bool && !visible.value) return "false"
    return null
}

/** Click lambda expression for onClick and route properties. */
internal fun composeClickLambda(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val route = node.composeFirstText("route")
    if (route != null) {
        return "{ onNavigate(" + composeKotlinStringLiteral(route) + ") }"
    }
    val action = node.composeFirstText("onClick", "action")
    if (action != null) {
        val method = composeSafeIdentifier(action, "onAction")
        return if (ctx.hasCallbacks) {
            "{ callbacks.$method() }"
        } else {
            "{ onAction(" + composeKotlinStringLiteral(action) +
                ") }"
        }
    }
    val binding = node.prop("onClick")
    if (binding is MtValue.Binding) {
        return "{ " + composeBindingExpr(binding.path, ctx) + "() }"
    }
    return null
}
