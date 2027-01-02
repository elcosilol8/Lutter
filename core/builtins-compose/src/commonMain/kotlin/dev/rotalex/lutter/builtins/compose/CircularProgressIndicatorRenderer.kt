package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.CircularProgressIndicatorSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The circular progress indicator renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [CircularProgressIndicatorSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object CircularProgressIndicatorRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val progress = props[CircularProgressIndicatorSpec.progress]
        val color =
            props[CircularProgressIndicatorSpec.color]?.toCompose()
                ?: MaterialTheme.colorScheme.primary
        val track =
            props[CircularProgressIndicatorSpec.trackColor]?.toCompose()
                ?: if (progress != null) {
                    ProgressIndicatorDefaults.circularDeterminateTrackColor
                } else {
                    ProgressIndicatorDefaults.circularIndeterminateTrackColor
                }
        val cap =
            when (props[CircularProgressIndicatorSpec.strokeCap]) {
                "Butt" -> StrokeCap.Butt
                "Square" -> StrokeCap.Square
                else -> StrokeCap.Round
            }
        val gap =
            props[CircularProgressIndicatorSpec.gapSize]?.dp
                ?: 4.dp
        val stroke =
            props[CircularProgressIndicatorSpec.strokeWidth]?.dp
                ?: ProgressIndicatorDefaults.CircularStrokeWidth
        if (progress != null) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = scope.modifierFor(node),
                color = color,
                trackColor = track,
                strokeWidth = stroke,
                strokeCap = cap,
                gapSize = gap,
            )
        } else {
            CircularProgressIndicator(
                modifier = scope.modifierFor(node),
                color = color,
                trackColor = track,
                strokeWidth = stroke,
                strokeCap = cap,
                gapSize = gap,
            )
        }
    }
}
