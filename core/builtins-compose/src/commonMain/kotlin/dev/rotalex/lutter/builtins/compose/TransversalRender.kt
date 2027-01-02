package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.runtime.toCompose

/**
 * The shape a shape choice and corner radius name; a radius wins, as in emission.
 *
 * Unwritten means [defaultShape], the same default codegen keeps by omitting the
 * parameter, so the preview and the generated code agree on the usual shape
 * instead of the preview forcing a rectangle the code never spells.
 */
internal fun shapeOf(
    shape: String?,
    cornerRadius: Float?,
    defaultShape: Shape = RectangleShape,
): Shape =
    when {
        cornerRadius != null -> RoundedCornerShape(cornerRadius.dp)
        shape != null -> ShapeMaps.of(shape)
        else -> defaultShape
    }

/**
 * The border a width and colour name.
 *
 * Either unwritten means [defaultBorder], the same default codegen keeps by
 * omitting the parameter: a chip or outlined button draws its outline until
 * the document writes both halves of another one, in preview and generated
 * code alike.
 */
internal fun borderOf(
    width: Float?,
    color: ColorArgb?,
    defaultBorder: BorderStroke? = null,
): BorderStroke? =
    if (width != null && color != null) {
        BorderStroke(width.dp, color.toCompose())
    } else {
        defaultBorder
    }

/**
 * The padding four edge fields name, or null when none is written.
 *
 * An unwritten edge is zero once any edge is written, matching the emission
 * cases, so one written edge means exactly that edge on both sides.
 */
internal fun paddingOf(
    start: Float?,
    top: Float?,
    end: Float?,
    bottom: Float?,
): PaddingValues? =
    if (start != null || top != null || end != null || bottom != null) {
        PaddingValues(
            start = (start ?: 0f).dp,
            top = (top ?: 0f).dp,
            end = (end ?: 0f).dp,
            bottom = (bottom ?: 0f).dp,
        )
    } else {
        null
    }
