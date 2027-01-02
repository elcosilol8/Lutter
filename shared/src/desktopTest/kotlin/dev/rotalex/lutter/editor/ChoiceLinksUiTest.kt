package dev.rotalex.lutter.editor

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.rotalex.lutter.analysis.Analyzer
import dev.rotalex.lutter.builtins.compose.BuiltinEngine
import dev.rotalex.lutter.editor.ui.ActionPane
import dev.rotalex.lutter.editor.ui.CodeNavBar
import dev.rotalex.lutter.editor.ui.InspectorPane
import dev.rotalex.lutter.model.doc.AppSpec
import dev.rotalex.lutter.model.doc.DocumentMeta
import dev.rotalex.lutter.model.doc.Node
import dev.rotalex.lutter.model.doc.NodeTable
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.expr.RefTarget
import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PageId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The core choices consumed by the editor surfaces, driven the way a person drives them:
 * link a dialog from the action pane and show it, bind a property to a remembered value
 * from the inspector's overflow menu, and jump by outline and search. Each assertion reads
 * the document back, so a surface that renders the choice but writes something else fails.
 */
@OptIn(ExperimentalTestApi::class)
class ChoiceLinksUiTest {
    private val home: PageId = PageId("p_home")
    private val root: NodeId = NodeId("n_root")
    private val button: NodeId = NodeId("n_button")
    private val dialog: NodeId = NodeId("n_dialog")
    private val label: NodeId = NodeId("n_label")

    private fun document(state: List<StateDecl> = emptyList()): UiDocument {
        val table: NodeTable =
            NodeTable.EMPTY
                .with(
                    Node(
                        id = root,
                        type = ComponentType("core.Column"),
                        slots = mapOf(SlotName("children") to listOf(button, dialog, label)),
                    ),
                ).with(Node(id = button, type = ComponentType("m3.Button")))
                .with(
                    Node(
                        id = dialog,
                        type = ComponentType("m3.Dialog"),
                        props =
                            mapOf(
                                PropertyKey("visible") to
                                    PropertyValue.Const(Value.Bool(false)),
                            ),
                    ),
                ).with(
                    Node(
                        id = label,
                        type = ComponentType("m3.Text"),
                        props =
                            mapOf(
                                PropertyKey("text") to
                                    PropertyValue.Const(Value.Str("Hello")),
                            ),
                    ),
                )
        return UiDocument(
            meta = DocumentMeta("ChoiceLinks"),
            app = AppSpec("com.example.choicelinks", home),
            pages =
                mapOf(
                    home to
                        Page(
                            id = home,
                            name = "Home",
                            route = "/home",
                            state = state,
                            root = root,
                        ),
                ),
            components = emptyMap(),
            nodes = table,
        )
    }

    @Test
    fun `linking a dialog is one edit and its show chip writes an ordinary step`() =
        runComposeUiTest {
            val schema = BuiltinEngine.schema()
            val session = EditorSession.open(document(), schema)
            val preview = EditorPreview(session, analyze = { Analyzer(schema).analyze(it) })
            setContent { MaterialTheme { ActionPane(session, preview, button) } }

            onNodeWithTag("window:$dialog").assertIsDisplayed()
            onNodeWithTag("window-link:$dialog").performScrollTo().performClick()
            waitForIdle()

            val linked = session.document
            val declared =
                linked.pages
                    .getValue(home)
                    .state
                    .single()
            assertEquals(TypeRef.Bool, declared.type)
            assertEquals(
                PropertyValue.Computed(Expr.Ref(RefTarget.State(declared.id))),
                linked.nodes.require(dialog).props[PropertyKey("visible")],
            )
            assertTrue(EventKey("onDismiss") in linked.nodes.require(dialog).events)

            onNodeWithTag("window-action:$dialog:Show").performScrollTo().performClick()
            waitForIdle()

            val step =
                session.document.nodes
                    .require(button)
                    .events
                    .getValue(EventKey("onClick"))
                    .steps
                    .single()
            assertTrue(
                step.args.values.any {
                    it == PropertyValue.Const(Value.Bool(true))
                },
                "show step writes the linked value on: $step",
            )

            assertTrue(session.undo())
            assertTrue(
                session.document.nodes
                    .require(button)
                    .events
                    .isEmpty(),
            )
            assertTrue(session.undo())
            assertTrue(
                session.document.pages
                    .getValue(home)
                    .state
                    .isEmpty(),
                "the whole link undoes as one edit",
            )
        }

    @Test
    fun `binding a property to a remembered value writes the reference`() =
        runComposeUiTest {
            val greeting =
                StateDecl(
                    id = StateId("s_greeting"),
                    name = "greeting",
                    type = TypeRef.Str,
                    initial = Value.Str("Hi"),
                )
            val session =
                EditorSession.open(document(state = listOf(greeting)), BuiltinEngine.schema())
            session.select(EditorSelection.Node(label))
            setContent {
                MaterialTheme { InspectorPane(session, session.selection.value) }
            }

            onNodeWithTag("inspector-menu:text").performScrollTo().performClick()
            onNodeWithTag("inspector-bind:text").performClick()
            onNodeWithTag("inspector-binding:text:Greeting").performClick()
            waitForIdle()

            assertEquals(
                PropertyValue.Computed(Expr.Ref(RefTarget.State(greeting.id))),
                session.document.nodes
                    .require(label)
                    .props[PropertyKey("text")],
            )
            onNodeWithTag("inspector-bound:text").assertIsDisplayed()
        }

    @Test
    fun `outline and search report the line to jump to`() =
        runComposeUiTest {
            val content =
                """
                package example

                fun HomeScreen() {
                    val title = "Home"
                }

                fun SettingsScreen() {
                }
                """.trimIndent()
            val jumped = mutableListOf<Int>()
            setContent {
                MaterialTheme {
                    CodeNavBar(
                        fileKey = "Home.kt",
                        content = content,
                        lines = content.split("\n"),
                        onJump = { jumped += it },
                    )
                }
            }

            onNodeWithTag("code-nav-outline-toggle").performClick()
            onNodeWithTag("code-nav-outline:6").performClick()
            assertEquals(listOf(6), jumped)

            onNodeWithTag("code-nav-search").performTextInput("title")
            onNodeWithTag("code-nav-count").assertIsDisplayed()
            onNodeWithTag("code-nav-next").performClick()
            assertEquals(listOf(6, 3), jumped)
        }
}
