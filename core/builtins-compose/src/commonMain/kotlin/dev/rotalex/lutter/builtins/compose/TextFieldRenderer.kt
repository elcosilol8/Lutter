package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TextFieldSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The text field renderer: the document's text and nothing else.
 *
 * No `readOnly` flag, because it is a second way to say what the inert handler already says and
 * a codegen binding would have to carry it too.
 */
internal object TextFieldRenderer : ComponentRenderer {
    /** The key [TextFieldSpec] binds; read from the spec rather than repeated here. */
    private val ON_VALUE_CHANGE: EventKey = TextFieldSpec.onValueChange.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        TextField(
            value = props[TextFieldSpec.value] ?: "",
            onValueChange = { value ->
                scope.Dispatch(node, ON_VALUE_CHANGE, mapOf("value" to Value.Str(value)))
            },
            modifier = scope.modifierFor(node),
            enabled = props[TextFieldSpec.enabled] ?: true,
            readOnly = props[TextFieldSpec.readOnly] ?: false,
            singleLine = props[TextFieldSpec.singleLine] ?: false,
            label = optionalSlot(node, scope, TextFieldSpec.label.name),
            placeholder = optionalSlot(node, scope, TextFieldSpec.placeholder.name),
            leadingIcon = optionalSlot(node, scope, TextFieldSpec.leadingIcon.name),
            trailingIcon = optionalSlot(node, scope, TextFieldSpec.trailingIcon.name),
            supportingText = optionalSlot(node, scope, TextFieldSpec.supportingText.name),
            shape = shapeOf(props[TextFieldSpec.shape], props[TextFieldSpec.cornerRadius], TextFieldDefaults.shape),
            colors =
                TextFieldDefaults.colors().let { base ->
                    base.copy(
                        focusedContainerColor =
                            props[TextFieldSpec.containerColor]?.toCompose() ?: base.focusedContainerColor,
                        focusedTextColor =
                            props[TextFieldSpec.contentColor]?.toCompose() ?: base.focusedTextColor,
                    )
                },
            maxLines = props[TextFieldSpec.maxLines] ?: Int.MAX_VALUE,
            minLines = props[TextFieldSpec.minLines] ?: 1,
            isError = props[TextFieldSpec.isError] ?: false,
            keyboardOptions =
                androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType =
                        when (props[TextFieldSpec.keyboardType]) {
                            "Number" -> {
                                androidx.compose.ui.text.input.KeyboardType.Number
                            }

                            "Phone" -> {
                                androidx.compose.ui.text.input.KeyboardType.Phone
                            }

                            "Uri" -> {
                                androidx.compose.ui.text.input.KeyboardType.Uri
                            }

                            "Email" -> {
                                androidx.compose.ui.text.input.KeyboardType.Email
                            }

                            "Password" -> {
                                androidx.compose.ui.text.input.KeyboardType.Password
                            }

                            "NumberPassword" -> {
                                androidx.compose.ui.text.input.KeyboardType.NumberPassword
                            }

                            "Decimal" -> {
                                androidx.compose.ui.text.input.KeyboardType.Decimal
                            }

                            "Ascii" -> {
                                androidx.compose.ui.text.input.KeyboardType.Ascii
                            }

                            else -> {
                                androidx.compose.ui.text.input.KeyboardType.Text
                            }
                        },
                ),
        )
    }
}

/** The slot's lambda, or null when the document left it empty. */
private fun optionalSlot(
    node: ResolvedNode,
    scope: RenderScope,
    name: dev.rotalex.lutter.model.ids.SlotName,
): (@Composable () -> Unit)? =
    if (node.slots[name].isNullOrEmpty()) {
        null
    } else {
        { scope.RenderSlot(node, name) }
    }
