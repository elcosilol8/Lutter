package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.FloatingActionButton` spec: the round button that floats over a screen's corner.
 *
 * One content slot and one declared press, the [ButtonSpec] shape: `onClick` is bound because
 * Compose declares it with no default, so the generated call always carries a handler, empty
 * when the document left the press unbound. The content is exactly one, usually an icon, and
 * receiverless, so it provides no scope. Shape, container and content colours and elevation
 * stay with `MaterialTheme`: the document model has no value for a shape or a colour set in
 * this position, so those parameters are omitted rather than faked, and the generated call
 * takes Material's defaults. `FloatingActionButton` is a stable Material 3 API, so there is
 * no opt-in to spell.
 */
public object FloatingActionButtonSpec {
    /** What the button shows, exactly one; usually an icon. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The press, which a document names in the node's events and the binding receives. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.FloatingActionButton"), version = 1) {
            metadata(
                displayName = "Floating action button",
                category = Category.Basic,
                description =
                    "The round button that floats over the corner of the screen for the " +
                        "one main action, like adding something new. Give it something to " +
                        "do in Actions.",
                keywords = listOf("fab", "floating", "add", "create", "main action"),
            )
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "FloatingActionButton")) {
                event(onClick, "onClick")
                slot("content", LambdaTarget.Trailing)
            }
        }
}
