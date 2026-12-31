
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Builds the modifier expression for a node.
 *
 * Returns null when no modifier is needed so call sites stay clean. Margin is
 * approximated with outer padding and declared as a loss by the analyzer.
 */
internal fun composeModifierExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    base: List<String> = emptyList(),
    includeClick: Boolean = false,
): String? {
    val parts = mutableListOf<String>()
    parts.addAll(base)
    composeSizeParts(node, ctx, parts)
    composeSpacingParts(node, ctx, parts)
    composeAppearanceParts(node, ctx, parts)
    composeTransformParts(node, ctx, parts)
    composeSemanticsParts(node, ctx, parts)
    if (includeClick) {
        val click = composeClickLambda(node, ctx)
        if (click != null) {
            ctx.imports.add("androidx.compose.foundation.clickable")
            parts.add("clickable " + click)
        }
    }
    if (parts.isEmpty()) return null
    ctx.imports.add("androidx.compose.ui.Modifier")
    return parts.joinToString(".", "Modifier.")
}

/**
 * Modifier chain construction from layout and appearance properties.
 *
 * Adds fill, fixed size, weight and aspect ratio modifier parts.
 */
internal fun composeSizeParts(
    node: MtNode,
    ctx: ComposeEmitContext,
    parts: MutableList<String>,
) {
    val fillWidth = node.prop("fillMaxWidth")
    when (fillWidth) {
        is MtValue.Bool -> {
            if (fillWidth.value) {
                ctx.imports.add("androidx.compose.foundation.layout.fillMaxWidth")
                parts.add("fillMaxWidth()")
            }
        }

        is MtValue.Number -> {
            ctx.imports.add("androidx.compose.foundation.layout.fillMaxWidth")
            parts.add("fillMaxWidth(" + composeFloatLiteral(fillWidth.value.coerceIn(0.0, 1.0)) + ")")
        }

        is MtValue.Binding -> {
            ctx.imports.add("androidx.compose.foundation.layout.fillMaxWidth")
            parts.add("fillMaxWidth(if (" + composeBindingExpr(fillWidth.path, ctx) + ") 1f else 0f)")
        }

        else -> {
            Unit
        }
    }
    val fillHeight = node.prop("fillMaxHeight")
    when (fillHeight) {
        is MtValue.Bool -> {
            if (fillHeight.value) {
                ctx.imports.add("androidx.compose.foundation.layout.fillMaxHeight")
                parts.add("fillMaxHeight()")
            }
        }

        is MtValue.Number -> {
            ctx.imports.add("androidx.compose.foundation.layout.fillMaxHeight")
            parts.add("fillMaxHeight(" + composeFloatLiteral(fillHeight.value.coerceIn(0.0, 1.0)) + ")")
        }

        else -> {
            Unit
        }
    }
    val width = composeDpExpr(node, ctx, "width")
    if (width != null) {
        ctx.imports.add("androidx.compose.foundation.layout.width")
        parts.add("width($width)")
    }
    val height = composeDpExpr(node, ctx, "height")
    if (height != null) {
        ctx.imports.add("androidx.compose.foundation.layout.height")
        parts.add("height($height)")
    }
    val size = composeDpExpr(node, ctx, "size")
    if (size != null && node.kind in setOf("Icon", "Avatar", "Fab", "Progress", "Spacer")) {
        ctx.imports.add("androidx.compose.foundation.layout.size")
        parts.add("size($size)")
    }
    val minWidth = composeDpExpr(node, ctx, "minWidth")
    if (minWidth != null) {
        ctx.imports.add("androidx.compose.foundation.layout.widthIn")
        parts.add("widthIn(min = $minWidth)")
    }
    val maxWidth = composeDpExpr(node, ctx, "maxWidth")
    if (maxWidth != null) {
        ctx.imports.add("androidx.compose.foundation.layout.widthIn")
        parts.add("widthIn(max = $maxWidth)")
    }
    val weight = node.composeNumberProp("weight")
    if (weight != null && weight > 0) {
        parts.add("weight(" + composeFloatLiteral(weight) + ")")
    }
    val ratio = node.composeNumberProp("aspectRatio")
    if (ratio != null && ratio > 0) {
        ctx.imports.add("androidx.compose.foundation.layout.aspectRatio")
        parts.add("aspectRatio(" + composeFloatLiteral(ratio) + ")")
    }
}

/** Adds padding and margin modifier parts. */
internal fun composeSpacingParts(
    node: MtNode,
    ctx: ComposeEmitContext,
    parts: MutableList<String>,
) {
    val margin = composeInsetsExpr(node, ctx, "margin")
    if (margin != null) {
        ctx.imports.add("androidx.compose.foundation.layout.padding")
        parts.add("padding($margin)")
    }
    val padding = composeInsetsExpr(node, ctx, "padding")
    if (padding != null) {
        ctx.imports.add("androidx.compose.foundation.layout.padding")
        parts.add("padding($padding)")
    }
}

/**
 * Builds an insets argument from a number, a list or a map property.
 *
 * A single number pads every side, a two item list pads horizontally and
 * vertically, a four item list pads start, top, end and bottom, and a map
 * names individual sides.
 */
internal fun composeInsetsExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
    name: String,
): String? {
    val value = node.prop(name) ?: return null
    return composeInsetsValueExpr(value, ctx)
}

/** Builds an insets argument from one IR value. */
internal fun composeInsetsValueExpr(
    value: MtValue,
    ctx: ComposeEmitContext,
): String? =
    when (value) {
        is MtValue.Number -> {
            composeDpValueExpr(value, ctx)
        }

        is MtValue.TokenRef -> {
            composeTokenExpr(value.name, ctx)
        }

        is MtValue.Binding -> {
            composeBindingExpr(value.path, ctx)
        }

        is MtValue.ListValue -> {
            val items = value.items.map { composeDpValueExpr(it, ctx) }
            when (items.size) {
                0 -> {
                    null
                }

                1 -> {
                    items[0]
                }

                2 -> {
                    "horizontal = " + items[0] + ", vertical = " + items[1]
                }

                else -> {
                    "start = " + items[0] + ", top = " + items[1] +
                        ", end = " + items.getOrElse(2) { items[0] } +
                        ", bottom = " + items.getOrElse(3) { items[1] }
                }
            }
        }

        is MtValue.MapValue -> {
            val sides = listOf("start", "left", "top", "end", "right", "bottom", "horizontal", "vertical", "all")
            val present = sides.filter { value.entries.containsKey(it) }
            when {
                present.isEmpty() -> {
                    null
                }

                present == listOf("all") -> {
                    composeDpValueExpr(value.entries.getValue("all"), ctx)
                }

                else -> {
                    present.joinToString(", ") { side ->
                        val mapped =
                            when (side) {
                                "left" -> "start"
                                "right" -> "end"
                                else -> side
                            }
                        mapped + " = " + composeDpValueExpr(value.entries.getValue(side), ctx)
                    }
                }
            }
        }

        is MtValue.Text -> {
            val numeric =
                value.value
                    .removeSuffix("dp")
                    .trim()
                    .toDoubleOrNull()
            if (numeric != null) {
                composeDpValueExpr(MtValue.Number(numeric), ctx)
            } else {
                composeTokenExpr(value.value, ctx)
            }
        }

        else -> {
            null
        }
    }

/** Shape expression from corner radius or shape variant properties. */
internal fun composeShapeExpr(
    node: MtNode,
    ctx: ComposeEmitContext,
): String? {
    val variant = node.composeFirstText("shape")
    if (variant != null) {
        return when (composeCatalogKey(variant)) {
            "circle" -> {
                ctx.imports.add("androidx.compose.foundation.shape.CircleShape")
                "CircleShape"
            }

            "rectangle", "rect", "none" -> {
                ctx.imports.add("androidx.compose.ui.graphics.RectangleShape")
                "RectangleShape"
            }

            else -> {
                composeShapeRole(variant)?.let { role ->
                    ctx.imports.add("androidx.compose.material3.MaterialTheme")
                    "MaterialTheme.shapes.$role"
                }
            }
        }
    }
    val radius = composeDpExpr(node, ctx, "cornerRadius", "radius") ?: return null
    ctx.imports.add("androidx.compose.foundation.shape.RoundedCornerShape")
    return "RoundedCornerShape($radius)"
}

/** Adds background, clip, border, shadow and alpha modifier parts. */
internal fun composeAppearanceParts(
    node: MtNode,
    ctx: ComposeEmitContext,
    parts: MutableList<String>,
) {
    val shape = composeShapeExpr(node, ctx)
    val elevation = node.composeNumberProp("elevation")
    if (elevation != null && elevation > 0 && node.kind !in setOf("Card", "Fab", "Button")) {
        ctx.imports.add("androidx.compose.ui.draw.shadow")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        val shapeArgument = if (shape != null) ", $shape" else ""
        parts.add("shadow(" + composeFormatNumber(elevation) + ".dp" + shapeArgument + ")")
    }
    if (shape != null && node.kind !in setOf("Card", "Button", "Chip", "Fab")) {
        ctx.imports.add("androidx.compose.ui.draw.clip")
        parts.add("clip($shape)")
    }
    val background = composeColorExpr(node, ctx, "background", "backgroundColor")
    if (background != null && node.kind !in setOf("Card", "Button", "Chip", "Fab", "TopBar", "BottomBar", "Scaffold")) {
        ctx.imports.add("androidx.compose.foundation.background")
        val shapeArgument = if (shape != null) ", $shape" else ""
        parts.add("background($background$shapeArgument)")
    }
    val borderWidth = composeDpExpr(node, ctx, "borderWidth")
    val borderColor = composeColorExpr(node, ctx, "borderColor")
    if (borderWidth != null && borderColor != null) {
        ctx.imports.add("androidx.compose.foundation.border")
        val shapeArgument = if (shape != null) ", $shape" else ""
        parts.add("border($borderWidth, $borderColor$shapeArgument)")
    }
    val alpha = node.composeNumberProp("alpha")
    if (alpha != null) {
        ctx.imports.add("androidx.compose.ui.draw.alpha")
        parts.add("alpha(" + composeFloatLiteral(alpha.coerceIn(0.0, 1.0)) + ")")
    }
}

/** Adds offset, rotation and scale modifier parts. */
internal fun composeTransformParts(
    node: MtNode,
    ctx: ComposeEmitContext,
    parts: MutableList<String>,
) {
    val offsetX = composeDpExpr(node, ctx, "offsetX")
    val offsetY = composeDpExpr(node, ctx, "offsetY")
    if (offsetX != null || offsetY != null) {
        ctx.imports.add("androidx.compose.foundation.layout.offset")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        parts.add("offset(x = " + (offsetX ?: "0.dp") + ", y = " + (offsetY ?: "0.dp") + ")")
    }
    val rotation = node.composeNumberProp("rotation")
    if (rotation != null && rotation != 0.0) {
        ctx.imports.add("androidx.compose.ui.draw.rotate")
        parts.add("rotate(" + composeFloatLiteral(rotation) + ")")
    }
    val scale = node.composeNumberProp("scale")
    if (scale != null && scale != 1.0) {
        ctx.imports.add("androidx.compose.ui.draw.scale")
        parts.add("scale(" + composeFloatLiteral(scale) + ")")
    }
}

/** Adds semantics modifier parts for accessibility and testing. */
internal fun composeSemanticsParts(
    node: MtNode,
    ctx: ComposeEmitContext,
    parts: MutableList<String>,
) {
    val description = node.composeFirstText("contentDescription")
    val testTag = node.composeFirstText("testTag")
    if (description == null && testTag == null) return
    ctx.imports.add("androidx.compose.ui.semantics.semantics")
    if (description != null) ctx.imports.add("androidx.compose.ui.semantics.contentDescription")
    if (testTag != null) ctx.imports.add("androidx.compose.ui.platform.testTag")
    val statements = mutableListOf<String>()
    if (description != null) {
        statements.add("contentDescription = " + composeKotlinStringLiteral(description))
    }
    if (testTag != null) {
        statements.add("testTag = " + composeKotlinStringLiteral(testTag))
    }
    parts.add("semantics { " + statements.joinToString("; ") + " }")
}

/** Modifier argument line for a node, or an empty list when unneeded. */
internal fun composeModifierArgument(
    node: MtNode,
    ctx: ComposeEmitContext,
    base: List<String> = emptyList(),
    includeClick: Boolean = false,
): List<String> {
    val modifier = composeModifierExpr(node, ctx, base, includeClick) ?: return emptyList()
    return listOf("modifier = $modifier")
}
