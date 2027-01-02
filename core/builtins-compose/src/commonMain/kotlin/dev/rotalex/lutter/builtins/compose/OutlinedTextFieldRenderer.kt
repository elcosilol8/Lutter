package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.OutlinedTextFieldSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The outlined text field renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [OutlinedTextFieldSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object OutlinedTextFieldRenderer : ComponentRenderer {
    /** The key [OutlinedTextFieldSpec] binds; read from the spec rather than repeated here. */
    private val ON_VALUE_CHANGE: EventKey = OutlinedTextFieldSpec.onValueChange.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        OutlinedTextField(
            value = props[OutlinedTextFieldSpec.value] ?: "",
            onValueChange = { value ->
                scope.Dispatch(node, ON_VALUE_CHANGE, mapOf("value" to Value.Str(value)))
            },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[OutlinedTextFieldSpec.shape],
                    props[OutlinedTextFieldSpec.cornerRadius],
                    OutlinedTextFieldDefaults.shape,
                ),
            colors =
                OutlinedTextFieldDefaults.colors().let { base ->
                    base.copy(
                        focusedContainerColor =
                            props[OutlinedTextFieldSpec.containerColor]?.toCompose() ?: base.focusedContainerColor,
                        focusedTextColor =
                            props[OutlinedTextFieldSpec.contentColor]?.toCompose() ?: base.focusedTextColor,
                    )
                },
            maxLines = props[OutlinedTextFieldSpec.maxLines] ?: Int.MAX_VALUE,
            minLines = props[OutlinedTextFieldSpec.minLines] ?: 1,
            isError = props[OutlinedTextFieldSpec.isError] ?: false,
            keyboardOptions =
                androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType =
                        when (props[OutlinedTextFieldSpec.keyboardType]) {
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
            enabled = props[OutlinedTextFieldSpec.enabled] ?: true,
            readOnly = props[OutlinedTextFieldSpec.readOnly] ?: false,
            label = optionalSlot(node, scope, OutlinedTextFieldSpec.label.name),
            placeholder = optionalSlot(node, scope, OutlinedTextFieldSpec.placeholder.name),
            leadingIcon = optionalSlot(node, scope, OutlinedTextFieldSpec.leadingIcon.name),
            trailingIcon = optionalSlot(node, scope, OutlinedTextFieldSpec.trailingIcon.name),
            supportingText = optionalSlot(node, scope, OutlinedTextFieldSpec.supportingText.name),
            singleLine = props[OutlinedTextFieldSpec.singleLine] ?: false,
        )
    }
}

/**
 * The slot's lambda, or null when the document left it empty.
 *
 * Passing an empty lambda instead would reserve the padding and size Material gives a present
 * part, so an absent part stays absent in both backends as far as the binding can spell it.
 */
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
