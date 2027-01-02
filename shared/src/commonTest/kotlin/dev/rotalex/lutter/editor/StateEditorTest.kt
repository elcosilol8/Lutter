package dev.rotalex.lutter.editor

import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The state panel's rules, away from a host.
 *
 * The pane can only be reached through a Compose test on one of the four hosts, so the four
 * things that can be wrong here — how a declaration prints, what a committed field means, which
 * id a new declaration gets, and which page is being edited — are pinned directly. The last two
 * cases are the ones a host cannot express cleanly: reading the page of a selection is
 * `DocumentIndex`'s answer and this is the layer that must not re-derive it.
 */
class StateEditorTest {
    @Test
    fun `a row prints the declaration's type and opening value`() {
        val rows =
            StateEditor.rows(
                listOf(
                    StateDecl(id = StateId("s_count"), name = "count", type = TypeRef.Int32, initial = Value.Int32(3)),
                    StateDecl(id = StateId("s_derived"), name = "total", type = TypeRef.Int32),
                ),
            )

        assertEquals(listOf("count", "total"), rows.map { it.decl.name })
        assertEquals(listOf("i32", "i32"), rows.map { it.typeLabel })
        assertEquals(listOf("3", ""), rows.map { it.initialText })
    }

    @Test
    fun `a committed field is a literal, an absence, or a refusal`() {
        assertEquals(InitialEdit.Literal(Value.Bool(true)), initialEdit("true"))
        assertEquals(InitialEdit.Literal(Value.Int32(42)), initialEdit("42"))
        assertEquals(InitialEdit.Literal(Value.Str("Alpha")), initialEdit("\"Alpha\""))
        assertEquals(InitialEdit.Absent, initialEdit("   "))
        assertIs<InitialEdit.Unparseable>(initialEdit("count + 1"))
    }

    @Test
    fun `a computed opening value is refused rather than written as a literal`() {
        val parsed = assertIs<InitialEdit.Unparseable>(initialEdit("state.count"))

        assertTrue(parsed.message.contains("derived"), parsed.message)
    }

    @Test
    fun `a fresh id is derived from the name and never collides`() {
        assertEquals(StateId("s_count"), StateEditor.freshId("count", emptyList()))
        assertEquals(
            StateId("s_count_2"),
            StateEditor.freshId("count", listOf(StateId("s_count"))),
        )
        assertEquals(
            StateId("s_count_3"),
            StateEditor.freshId("count", listOf(StateId("s_count"), StateId("s_count_2"))),
        )
        assertEquals(StateId("s_state"), StateEditor.freshId("", emptyList()))
    }

    @Test
    fun `the panel edits the selection's page and falls back to the first`() {
        val document = editorDocument()

        assertEquals(HOME, StateEditor.page(document, LEAF)?.id)
        assertEquals(HOME, StateEditor.page(document, null)?.id)
        assertTrue(StateEditor.ownsSelection(document, LEAF, document.pages.getValue(HOME)))
        assertFalse(StateEditor.ownsSelection(document, null, document.pages.getValue(HOME)))
    }

    @Test
    fun `a declaration written through the session lands on the page and reverses`() {
        val session = session()
        val decl = StateDecl(id = StateId("s_count"), name = "count", type = TypeRef.Int32, initial = Value.Int32(0))

        assertIs<PropertyWrite.Applied>(session.putState(HOME, decl))
        assertEquals(listOf(decl), pageState(session))
        assertTrue(session.undo())
        assertTrue(pageState(session).isEmpty(), "undo must restore the page's empty list")
    }

    @Test
    fun `a declaration whose name a sibling holds is refused`() {
        val session = session()
        val first = StateDecl(id = StateId("s_count"), name = "count", type = TypeRef.Int32)
        assertIs<PropertyWrite.Applied>(session.putState(HOME, first))

        val second = StateDecl(id = StateId("s_other"), name = "count", type = TypeRef.Bool)
        val refused = assertIs<PropertyWrite.Refused>(session.putState(HOME, second))

        assertTrue(
            refused.reasons
                .single()
                .message
                .contains("count"),
            refused.reasons.single().message,
        )
    }

    @Test
    fun `a removed declaration leaves the page's others alone`() {
        val session = session()
        val count = StateDecl(id = StateId("s_count"), name = "count", type = TypeRef.Int32)
        val flag = StateDecl(id = StateId("s_flag"), name = "flag", type = TypeRef.Bool)
        session.putState(HOME, count)
        session.putState(HOME, flag)

        assertIs<PropertyWrite.Applied>(session.removeState(HOME, count.id))
        assertEquals(listOf(flag), pageState(session))
    }

    private fun pageState(session: EditorSession): List<StateDecl> =
        session.document.pages
            .getValue(HOME)
            .state

    @Test
    fun `a row names its source and only calculated rows carry expression text`() {
        val rows =
            StateEditor.rows(
                listOf(
                    StateDecl(StateId("s_a"), "a", TypeRef.Int32, initial = Value.Int32(1)),
                    StateDecl(
                        StateId("s_b"),
                        "b",
                        TypeRef.Int32,
                        derived = assertIs<DerivedEdit.Expression>(derivedEdit("state.s_a * 2")).expr,
                    ),
                    StateDecl(
                        StateId("s_c"),
                        "c",
                        TypeRef.Int32,
                        initial = Value.Int32(0),
                        external =
                            dev.rotalex.lutter.model.doc
                                .ExternalStateDecl("ticker"),
                    ),
                ),
            )

        assertEquals(
            listOf(StateSource.Held, StateSource.Calculated, StateSource.FromApp),
            rows.map { it.source },
        )
        assertEquals("", rows[0].derivedText)
        assertTrue(rows[1].derivedText.contains("a"), rows[1].derivedText)
        assertEquals("", rows[2].derivedText)
    }

    @Test
    fun `a draft writes exactly one producer per source`() {
        val held =
            stateDeclDraft(StateId("s_a"), "a", TypeRef.Int32, StateSource.Held, "3", "", "")
                .getOrThrow()
        assertEquals(Value.Int32(3), held.initial)
        assertNull(held.derived)
        assertNull(held.external)

        val calculated =
            stateDeclDraft(StateId("s_b"), "b", TypeRef.Int32, StateSource.Calculated, "3", "state.s_a * 2", "")
                .getOrThrow()
        assertNull(calculated.initial)
        assertTrue(calculated.derived != null)
        assertNull(calculated.external)

        val fromApp =
            stateDeclDraft(StateId("s_c"), "c", TypeRef.Int32, StateSource.FromApp, "0", "", " ticker ")
                .getOrThrow()
        assertEquals(Value.Int32(0), fromApp.initial)
        assertEquals("ticker", fromApp.external?.adapter)
        assertNull(fromApp.derived)

        assertTrue(
            stateDeclDraft(StateId("s_d"), "d", TypeRef.Int32, StateSource.FromApp, "0", "", " ")
                .isFailure,
        )
        assertTrue(
            stateDeclDraft(StateId("s_e"), "e", TypeRef.Int32, StateSource.Calculated, "", "3", "")
                .isFailure,
        )
    }

    @Test
    fun `a host function draft carries inputs, return type and suspend`() {
        val decl =
            hostFunctionDraft("load", "count:i32, label:str", TypeRef.Bool, suspend = true)
                .getOrThrow()
        assertEquals("load", decl.name)
        assertEquals(listOf("count", "label"), decl.params.map { it.name.value })
        assertEquals(listOf(TypeRef.Int32, TypeRef.Str), decl.params.map { it.type })
        assertEquals(TypeRef.Bool, decl.returns)
        assertTrue(decl.suspend)

        assertTrue(hostFunctionDraft("load", "count:nope", null, false).isFailure)
        assertTrue(hostFunctionDraft("load", "count", null, false).isFailure)
        assertTrue(hostFunctionDraft("load", "count:i32, count:str", null, false).isFailure)
        assertTrue(hostFunctionDraft(" ", "", null, false).isFailure)
        assertEquals(
            emptyList(),
            hostFunctionDraft("ping", "", null, false).getOrThrow().params,
        )
    }
}
