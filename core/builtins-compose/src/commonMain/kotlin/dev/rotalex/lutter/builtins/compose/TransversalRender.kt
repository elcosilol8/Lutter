package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.runtime.toCompose

/** The shape a shape choice and corner radius name; a radius wins, as in emission. */
internal fun shapeOf(
    shape: String?,
    cornerRadius: Float?,
): Shape =
    when {
        cornerRadius != null -> RoundedCornerShape(cornerRadius.dp)
        shape != null -> ShapeMaps.of(shape)
        else -> RectangleShape
    }

/** The border a width and colour name, or null when either is unwritten. */
internal fun borderOf(
    width: Float?,
    color: ColorArgb?,
): BorderStroke? =
    if (width != null && color != null) {
        BorderStroke(width.dp, color.toCompose())
    } else {
        null
    }

/** The padding four edge fields name, or null until all four are written. */
internal fun paddingOf(
    start: Float?,
    top: Float?,
    end: Float?,
    bottom: Float?,
): PaddingValues? =
    if (start != null && top != null && end != null && bottom != null) {
        PaddingValues(
            start = start.dp,
            top = top.dp,
            end = end.dp,
            bottom = bottom.dp,
        )
    } else {
        null
    }
