package dev.rotalex.lutter.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.Analyzer
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.editor.ui.CanvasPane
import dev.rotalex.lutter.editor.ui.EditorShell
import dev.rotalex.lutter.editor.ui.theme.LutterTheme
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.Implementations
import dev.rotalex.lutter.runtime.ModifierApplierRegistryBuilder
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.RendererRegistryBuilder
import dev.rotalex.lutter.runtime.UiRuntime
import dev.rotalex.lutter.schema.component.prop
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ThemeResourceRunUiTest {
    private companion object {
        val TextProp = prop<String>(TEXT.value, TypeRef.Str, required = true, doc = "The line.")
    }

    private object PanelRenderer : ComponentRenderer {
        @Composable
        override fun Render(
            node: ResolvedNode,
            scope: RenderScope,
        ) {
            Column { scope.RenderSlot(node, CHILDREN) }
        }
    }

    private object LabelRenderer : ComponentRenderer {
        @Composable
        override fun Render(
            node: ResolvedNode,
            scope: RenderScope,
        ) {
            Text(scope.props(node)[TextProp] ?: "")
        }
    }

    private fun runtime(
        schema: dev.rotalex.lutter.schema.SchemaView<
            dev.rotalex.lutter.schema.component.ComponentSpec,
            dev.rotalex.lutter.schema.modifier.ModifierSpec,
            dev.rotalex.lutter.schema.action.ActionSpec,
            dev.rotalex.lutter.schema.function.FunctionSpec,
            dev.rotalex.lutter.schema.types.TypeSpec,
        >,
    ): UiRuntime =
        UiRuntime(
            RendererRegistryBuilder()
                .apply {
                    register(PANEL, PanelRenderer)
                    register(LABEL, LabelRenderer)
                }.build(),
            ModifierApplierRegistryBuilder().build(),
            Implementations.None,
            schema,
        )

    @Test
    fun `theme and resource panes open from the shell and create declarations`() =
        runDesktopComposeUiTest(width = 1400, height = 850) {
            val schema = editorSchema()
            val session = session()
            val preview = EditorPreview(session, analyze = { Analyzer(schema).analyze(it) })
            setContent {
                LutterTheme {
                    Box(Modifier.size(1400.dp, 850.dp)) {
                        Surface { EditorShell(session, preview, runtime(schema), save = null) }
                    }
                }
            }
            onNodeWithTag("theme-toggle").assertIsDisplayed().performClick()
            waitUntil(timeoutMillis = 5_000L) {
                onAllNodesWithTag("theme-create").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("theme-pane").assertIsDisplayed()
            onNodeWithTag("theme-create").assertIsDisplayed().performClick()
            waitUntil(timeoutMillis = 5_000L) { session.document.themes.size == 1 }
            assertEquals(1, session.document.themes.size)

            onNodeWithTag("resources-toggle").assertIsDisplayed().performClick()
            waitUntil(timeoutMillis = 5_000L) {
                onAllNodesWithTag("resource-create").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("resource-pane").assertIsDisplayed()
            onNodeWithTag("resource-create").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5_000L) { session.document.resources.size == 1 }
            assertEquals(1, session.document.resources.size)
        }

    @Test
    fun `run mode shows why editing is disabled and disables page actions`() =
        runDesktopComposeUiTest(width = 1400, height = 850) {
            val schema = editorSchema()
            val session = session()
            val preview = EditorPreview(session, analyze = { Analyzer(schema).analyze(it) })
            setContent {
                LutterTheme {
                    Box(Modifier.size(1400.dp, 850.dp)) {
                        Surface { EditorShell(session, preview, runtime(schema), save = null) }
                    }
                }
            }
            onNodeWithTag("run-toggle").performClick()
            waitForIdle()
            onNodeWithTag("run-banner").assertIsDisplayed()
            onNodeWithText("Running — editing is disabled. Press Esc or Stop to edit again.")
                .assertIsDisplayed()
            onNodeWithTag("page-add").assertIsNotEnabled()
            onNodeWithTag("editing-disabled-overlay").assertExists()
            val pagesBefore = session.document.pages.size
            onNodeWithTag("page-add").performClick()
            waitForIdle()
            assertEquals(pagesBefore, session.document.pages.size)
        }

    @Test
    fun `desktop frame lays out at its real dp inside a narrower canvas`() =
        runDesktopComposeUiTest(width = 1400, height = 850) {
            val schema = editorSchema()
            val document = editorDocument()
            val session = session(document, schema)
            val resolved =
                Analyzer(schema).analyze(document).resolved
                    ?: error("fixture must resolve")
            val state = PreviewState.Rendered(document, resolved, PreviewOrigin.Session)
            setContent {
                LutterTheme {
                    Box(Modifier.size(900.dp, 700.dp)) {
                        CanvasPane(
                            session = session,
                            runtime = runtime(schema),
                            state = state,
                            previewConfig = PreviewConfiguration(device = PreviewDevice.Desktop),
                        )
                    }
                }
            }
            waitForIdle()
            val frame = onNodeWithTag("preview-frame").fetchSemanticsNode()
            assertTrue(
                frame.size.width >= 1200,
                "frame layout width is the real 1280dp, was ${frame.size}",
            )
        }
}
