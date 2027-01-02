package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SegmentedButtonSpec
import dev.rotalex.lutter.interpreter.RuntimeDiagnostic
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The segmented button renderer: the document's selection drawn, the press dispatched with
 * no argument, and the corners cut from the segment's declared position.
 *
 * Material's `SegmentedButton` is a `RowScope` extension, so the renderer reads the row
 * scope the enclosing row's slot opened through [RenderScope.handle] and calls `with`
 * against it, exactly as [NavigationItemRenderer] does for its bar; a segment outside a row
 * has no row to answer, so it reports and draws nothing rather than composing against a
 * scope that is not there. The shape is `SegmentedButtonDefaults.itemShape` over the
 * spec's `index` and `count`, clamped into the row the document declared, because
 * `itemShape` refuses a position outside its count and a document mid-edit should draw a
 * segment rather than crash the preview. An empty icon slot keeps Material's own default,
 * the check mark on the selected segment, spelled through `SegmentedButtonDefaults.Icon`
 * so the empty slot and the absent parameter draw the same thing. The label reads through
 * `withScope`, because its lambda is a `RowScope` and a gated modifier on the label
 * resolves against that axis.
 */
internal object SegmentedButtonRenderer : ComponentRenderer {
    /** The key [SegmentedButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = SegmentedButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val selected = props[SegmentedButtonSpec.selected] ?: false
        val count = (props[SegmentedButtonSpec.count] ?: 1).coerceAtLeast(1)
        val index = (props[SegmentedButtonSpec.index] ?: 0).coerceIn(0, count - 1)
        when (val opened = scope.handle) {
            is ScopeHandle.SegmentedRow -> {
                with(opened.scope) {
                    SegmentedButton(
                        selected = selected,
                        onClick = { scope.Dispatch(node, ON_CLICK) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = count),
                        modifier = scope.modifierFor(node),
                        enabled = props[SegmentedButtonSpec.enabled] ?: true,
                        colors =
                            when {
                                props[SegmentedButtonSpec.containerColor] != null &&
                                    props[SegmentedButtonSpec.contentColor] != null -> {
                                    SegmentedButtonDefaults.colors(
                                        activeContainerColor =
                                            props[SegmentedButtonSpec.containerColor]!!.toCompose(),
                                        activeContentColor =
                                            props[SegmentedButtonSpec.contentColor]!!.toCompose(),
                                    )
                                }

                                props[SegmentedButtonSpec.containerColor] != null -> {
                                    SegmentedButtonDefaults.colors(
                                        activeContainerColor =
                                            props[SegmentedButtonSpec.containerColor]!!.toCompose(),
                                    )
                                }

                                props[SegmentedButtonSpec.contentColor] != null -> {
                                    SegmentedButtonDefaults.colors(
                                        activeContentColor =
                                            props[SegmentedButtonSpec.contentColor]!!.toCompose(),
                                    )
                                }

                                else -> {
                                    SegmentedButtonDefaults.colors()
                                }
                            },
                        border =
                            borderOf(
                                props[SegmentedButtonSpec.borderWidth],
                                props[SegmentedButtonSpec.borderColor],
                            ) ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding =
                            paddingOf(
                                props[SegmentedButtonSpec.paddingStart],
                                props[SegmentedButtonSpec.paddingTop],
                                props[SegmentedButtonSpec.paddingEnd],
                                props[SegmentedButtonSpec.paddingBottom],
                            ) ?: SegmentedButtonDefaults.ContentPadding,
                        icon =
                            if (node.slots[SegmentedButtonSpec.icon.name].isNullOrEmpty()) {
                                { SegmentedButtonDefaults.Icon(selected) }
                            } else {
                                { scope.RenderSlot(node, SegmentedButtonSpec.icon.name) }
                            },
                    ) {
                        scope.withScope(ScopeHandle.Row(this)) {
                            RenderSlot(node, SegmentedButtonSpec.label.name)
                        }
                    }
                }
            }

            else -> {
                scope.environment.diagnostics(
                    RuntimeDiagnostic(
                        "m3.SegmentedButton composes inside a m3.SegmentedButtonRow's " +
                            "row scope and found none",
                        node.id,
                    ),
                )
            }
        }
    }
}
