package dev.rotalex.lutter.editor

import dev.rotalex.lutter.editing.choice.BindingChoice
import dev.rotalex.lutter.editing.choice.BindingSource
import dev.rotalex.lutter.editing.choice.StateScope
import dev.rotalex.lutter.editing.choice.WindowChoice
import dev.rotalex.lutter.editing.command.Command
import dev.rotalex.lutter.editing.command.CommandResult
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.expr.RefTarget
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PageId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.value.Value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The plain-words layer over the core choices, and the atomic write a planned link rides.
 *
 * Labels are asserted as the exact words a person reads, because "page scope" creeping back
 * into the picker is the regression this layer exists to prevent. The dispatch tests assert
 * undo counts, not just final values: a link is one edit, and a refused link is no edit.
 */
class ChoiceLinksTest {
    private fun binding(
        source: BindingSource,
        scope: StateScope?,
        writable: Boolean,
    ): BindingChoice =
        BindingChoice(
            label = "Greeting",
            source = source,
            scope = scope,
            typeLabel = "Words",
            writable = writable,
            value = PropertyValue.Computed(Expr.Ref(RefTarget.State(StateId("s_greeting")))),
        )

    @Test
    fun `binding labels say where the value lives without jargon`() {
        assertEquals(
            "Remembered by this page · Words · actions can change it",
            bindingSupportingLabel(binding(BindingSource.State, StateScope.Page, writable = true)),
        )
        assertEquals(
            "Remembered by the whole app · Words · read-only",
            bindingSupportingLabel(binding(BindingSource.State, StateScope.App, writable = false)),
        )
        assertEquals(
            "Given to this page or component · Words · read-only",
            bindingSupportingLabel(binding(BindingSource.Input, null, writable = false)),
        )
        assertEquals(
            "Supplied by the app · Words · read-only",
            bindingSupportingLabel(binding(BindingSource.FromApp, null, writable = false)),
        )
    }

    @Test
    fun `a bound choice is recognised by its exact spelling only`() {
        val choice = binding(BindingSource.State, StateScope.Page, writable = true)
        assertSame(choice, boundChoice(listOf(choice), PropertyText.of(choice.value)))
        assertNull(boundChoice(listOf(choice), PropertyText.of(choice.value) + " + \"!\""))
        assertNull(boundChoice(listOf(choice), null))
        assertNull(boundChoice(emptyList(), PropertyText.of(choice.value)))
    }

    @Test
    fun `window status names the link state and the next step`() {
        fun window(
            bound: StateId?,
            page: PageId?,
        ): WindowChoice =
            WindowChoice(
                node = NodeId("n_dialog"),
                label = "Dialog",
                guardKey = PropertyKey("visible"),
                boundState = bound,
                literalShown = false,
                dismissEvent = EventKey("onDismiss"),
                dismissWired = false,
                page = page,
            )
        assertEquals(
            "Linked: actions can show and dismiss it",
            windowStatusLabel(window(StateId("s_dialogShown"), PageId("p_home"))),
        )
        assertEquals(
            "Not linked yet: link it once, then actions can show it",
            windowStatusLabel(window(null, PageId("p_home"))),
        )
        assertEquals(
            "Lives inside a component: link it from the page that uses it",
            windowStatusLabel(window(null, null)),
        )
    }

    @Test
    fun `dispatchAll is one undo step for the whole plan`() {
        val session = session()
        val result =
            session.dispatchAll(
                listOf(
                    Command.SetProperty(
                        LEAF,
                        TEXT,
                        PropertyValue.Const(Value.Str("Linked")),
                    ),
                    Command.SetProperty(
                        LEAF,
                        WEIGHT,
                        PropertyValue.Const(Value.Int32(3)),
                    ),
                ),
                "Link",
            )
        assertTrue(result is CommandResult.Ok)
        assertTrue(session.controller.state.value.canUndo)
        assertTrue(session.undo())
        assertEquals(
            HELLO,
            session.document.nodes
                .require(LEAF)
                .props[TEXT],
        )
        assertNull(
            session.document.nodes
                .require(LEAF)
                .props[WEIGHT],
        )
        assertFalse(session.controller.state.value.canUndo)
    }

    @Test
    fun `a refused command in dispatchAll applies nothing`() {
        val session = session()
        val before = session.document
        val result =
            session.dispatchAll(
                listOf(
                    Command.SetProperty(
                        LEAF,
                        TEXT,
                        PropertyValue.Const(Value.Str("Half a link")),
                    ),
                    Command.SetProperty(
                        ABSENT,
                        TEXT,
                        PropertyValue.Const(Value.Str("Nowhere")),
                    ),
                ),
                "Link",
            )
        assertTrue(result is CommandResult.Rejected)
        assertEquals(before, session.document)
        assertFalse(session.controller.state.value.canUndo)
    }

    @Test
    fun `dispatchAll with no commands dispatches nothing`() {
        val session = session()
        val result = session.dispatchAll(emptyList(), "Nothing")
        assertTrue(result is CommandResult.Ok)
        assertFalse(session.controller.state.value.canUndo)
    }
}
