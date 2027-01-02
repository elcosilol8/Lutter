package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ProgressIndicatorSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The progress-indicator renderer: determinate when the document wrote a
 * progress, indeterminate when it did not, colours falling back to the theme.
 */
internal object ProgressIndicatorRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val progress = props[ProgressIndicatorSpec.progress]
        val color = props[ProgressIndicatorSpec.color]?.toCompose() ?: MaterialTheme.colorScheme.primary
        val track =
            props[ProgressIndicatorSpec.trackColor]?.toCompose()
                ?: MaterialTheme.colorScheme.surfaceVariant
        val cap =
            when (props[ProgressIndicatorSpec.strokeCap]) {
                "Butt" -> StrokeCap.Butt
                "Square" -> StrokeCap.Square
                else -> StrokeCap.Round
            }
        val gap = props[ProgressIndicatorSpec.gapSize]?.dp ?: ProgressIndicatorDefaults.LinearTrackGapSize
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = scope.modifierFor(node),
                color = color,
                trackColor = track,
                strokeCap = cap,
                gapSize = gap,
            )
        } else {
            LinearProgressIndicator(
                modifier = scope.modifierFor(node),
                color = color,
                trackColor = track,
                strokeCap = cap,
                gapSize = gap,
            )
        }
    }
}
