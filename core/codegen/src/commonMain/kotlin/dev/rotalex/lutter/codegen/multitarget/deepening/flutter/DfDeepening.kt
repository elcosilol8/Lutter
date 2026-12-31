package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Dispatcher routing a node to its deepening emitter by kind.
 */
public object DfDeepening {
    /**
     * Emits any known kind, declaring a loss for unknown kinds instead
     * of failing generation.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult =
        when (node.kind) {
            "Column" -> {
                DfColumnEmitter.emit(node, ctx, children)
            }

            "Row" -> {
                DfRowEmitter.emit(node, ctx, children)
            }

            "Box" -> {
                DfBoxEmitter.emit(node, ctx, children)
            }

            "Text" -> {
                DfTextEmitter.emit(node, ctx, children)
            }

            "Button" -> {
                DfButtonEmitter.emit(node, ctx, children)
            }

            "Image" -> {
                DfImageEmitter.emit(node, ctx, children)
            }

            "Icon" -> {
                DfIconEmitter.emit(node, ctx, children)
            }

            "Spacer" -> {
                DfSpacerEmitter.emit(node, ctx, children)
            }

            "Divider" -> {
                DfDividerEmitter.emit(node, ctx, children)
            }

            "Progress" -> {
                DfProgressEmitter.emit(node, ctx, children)
            }

            "Avatar" -> {
                DfAvatarEmitter.emit(node, ctx, children)
            }

            "Badge" -> {
                DfBadgeEmitter.emit(node, ctx, children)
            }

            "Conditional" -> {
                DfConditionalEmitter.emit(node, ctx, children)
            }

            "Repeat" -> {
                DfRepeatEmitter.emit(node, ctx, children)
            }

            "ComponentInstance" -> {
                DfComponentInstanceEmitter.emit(node, ctx, children)
            }

            "Switch" -> {
                DfSwitchEmitter.emit(node, ctx, children)
            }

            "Checkbox" -> {
                DfCheckboxEmitter.emit(node, ctx, children)
            }

            "Slider" -> {
                DfSliderEmitter.emit(node, ctx, children)
            }

            "TextField" -> {
                DfTextFieldEmitter.emit(node, ctx, children)
            }

            "Chip" -> {
                DfChipEmitter.emit(node, ctx, children)
            }

            "Fab" -> {
                DfFabEmitter.emit(node, ctx, children)
            }

            "Card" -> {
                DfCardEmitter.emit(node, ctx, children)
            }

            "List" -> {
                DfListEmitter.emit(node, ctx, children)
            }

            "ListItem" -> {
                DfListItemEmitter.emit(node, ctx, children)
            }

            "TopBar" -> {
                DfTopBarEmitter.emit(node, ctx, children)
            }

            "BottomBar" -> {
                DfBottomBarEmitter.emit(node, ctx, children)
            }

            "Tabs" -> {
                DfTabsEmitter.emit(node, ctx, children)
            }

            "Dialog" -> {
                DfDialogEmitter.emit(node, ctx, children)
            }

            "Scaffold" -> {
                DfScaffoldEmitter.emit(node, ctx, children)
            }

            "Scroll" -> {
                DfScrollEmitter.emit(node, ctx, children)
            }

            "Grid" -> {
                DfGridEmitter.emit(node, ctx, children)
            }

            else -> {
                DfResult(
                    code = "SizedBox.shrink()",
                    losses =
                        listOf(
                            DfLoss(
                                "flutter.unknown.kind",
                                node.kind,
                                "kind",
                                DfLossSeverity.DROPPED,
                                "unknown component kind",
                                "register an emitter or replace the node",
                            ),
                        ),
                    widgetName = node.kind,
                )
            }
        }

    /**
     * Every kind the dispatcher can emit.
     */
    public fun kinds(): List<String> = DfCatalog.kinds()

    /**
     * True when the dispatcher knows the kind.
     */
    public fun supports(kind: String): Boolean = kind in kinds()
}
