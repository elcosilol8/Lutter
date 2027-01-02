package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.codegen.GeneratedFile
import dev.rotalex.lutter.codegen.TracedFile
import dev.rotalex.lutter.editor.CodeView
import dev.rotalex.lutter.editor.EditorPreview
import dev.rotalex.lutter.editor.EditorSession
import dev.rotalex.lutter.editor.PreviewState
import dev.rotalex.lutter.editor.codeFileShortName
import dev.rotalex.lutter.editor.codeLineNodes
import dev.rotalex.lutter.editor.codeLines
import dev.rotalex.lutter.editor.generatedCode
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.ui.CodeDocument
import dev.rotalex.lutter.ui.CodeEditorView
import dev.rotalex.lutter.ui.CodeFramework

/**
 * The document as the Kotlin it becomes: read-only, one tab per file, navigable like an editor.
 *
 * ### Why it exists
 *
 * The editor's promise is that a document *is* an app. Until this screen there was no way to see
 * that from inside the editor — you had to run the CLI or read the acceptance test — so the
 * promise was true and invisible, which for a person holding a phone is the same as absent.
 *
 * ### Why tabs, and why the editor library renders the file
 *
 * A document of any size emits several files, and stacking them in one scroll made finding
 * anything a matter of luck, so each file has its own tab. The file itself is rendered by
 * the project's own editor library through `:core:ui`'s read-only code surface: syntax
 * highlighting, folding, selection and the library's built-in search, instead of a
 * hand-rolled line list. Outline and search are wired above the file ([CodeNavBar], over
 * the `CodeOutline.kt` model): picking a declaration or stepping through matches jumps
 * the code view to the line through the library's host goto
 * (`SweetEditorState.requestGoto`, forwarded by `:core:ui`) and selects the node that
 * owns the line, so the canvas and inspector follow the same jump. The library's own
 * Ctrl/Cmd+F search stays available inside the code as well.
 *
 * ### What it is not
 *
 * It is not an editor of the generated code, and it must never become one: the document is the
 * source and the Kotlin is a projection of it. Text here is selectable so a reader can copy it
 * out; it is not editable, and there is nothing to save. A click on a line a node owns selects
 * that node on the canvas — the trace knows which node each line belongs to, so reading the
 * code and pointing at the document are the same gesture — while lines no node owns (package,
 * imports) stay inert rather than clearing a selection made elsewhere.
 *
 * ### Why the files are generated here and not streamed
 *
 * Generation is a pure function of the resolved document and takes milliseconds on the documents
 * this editor is built for, so it runs once per document change, in `remember`. A document large
 * enough for that to be a dropped frame would be the signal to move it off the composition
 * thread, not a reason to build the machinery first.
 *
 * `FollowPreview` is called here too, not only by the panes: while this screen is shown the
 * panes are out of the composition, and a preview that stopped following would show code for a
 * document the author has already edited.
 *
 * [textScale] is the settings screen's code size, applied to the size *and* the line height so the
 * block keeps its rhythm instead of collapsing into a wall as it grows.
 */
@Composable
public fun CodeScreen(
    session: EditorSession,
    preview: EditorPreview,
    modifier: Modifier = Modifier,
    textScale: Float = 1f,
) {
    val theme = MaterialTheme.colorScheme
    val body = MaterialTheme.typography.bodySmall
    val codeStyle =
        body.copy(
            fontSize = body.fontSize * textScale,
            lineHeight = body.lineHeight * textScale,
        )
    val state: PreviewState by preview.state.collectAsState()

    FollowPreview(preview)

    Column(modifier.fillMaxSize().background(theme.surfaceVariant).padding(12.dp)) {
        when (val current = state) {
            PreviewState.Empty -> {
                Text(
                    text = "Nothing resolved yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            is PreviewState.Refused -> {
                Text(
                    text =
                        current.reason
                            ?: current.diagnostics.joinToString("\n") { "${it.code.value}: ${it.message}" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            is PreviewState.Rendered -> {
                val packageName: String = current.document.app.packageName
                val view: CodeView =
                    remember(current.resolved, packageName) {
                        generatedCode(session.schema, current.resolved, packageName)
                    }
                view.failure?.let { reason ->
                    Text(
                        text = "This is a bug in the generator, not in your document: $reason",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.error,
                        modifier =
                            Modifier
                                .padding(bottom = 8.dp)
                                .heightIn(max = 48.dp)
                                .verticalScroll(rememberScrollState())
                                .testTag("code-failure"),
                    )
                }
                if (view.diagnostics.isNotEmpty()) {
                    Text(
                        text = view.diagnostics.joinToString("\n") { "${it.code.value}: ${it.message}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.error,
                        modifier =
                            Modifier
                                .padding(bottom = 8.dp)
                                .heightIn(max = 48.dp)
                                .verticalScroll(rememberScrollState())
                                .testTag("code-diagnostics"),
                    )
                }
                if (view.isEmpty && view.failure == null) {
                    Text(
                        text =
                            "The generator cannot emit this document: the diagnostic above names " +
                                "the node that asks for something it has no strategy for. Change or " +
                                "remove that node and the code appears here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.onSurfaceVariant,
                        modifier = Modifier.testTag("code-refused"),
                    )
                } else if (!view.isEmpty) {
                    CodeBrowser(
                        files = view.files,
                        traces = view.traces,
                        onSelectNode = { node -> session.selectNodes(setOf(node)) },
                        codeStyle = codeStyle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/**
 * One tab per generated file, with the active file below.
 *
 * The selected tab is remembered by path, not by index, so regenerating after an edit keeps the
 * reader in the file they were reading even when the file set shifts around it; a path that no
 * longer exists falls back to the first file rather than to nothing.
 */
@Composable
private fun CodeBrowser(
    files: List<GeneratedFile>,
    traces: List<TracedFile>,
    onSelectNode: (NodeId) -> Unit,
    codeStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val theme = MaterialTheme.colorScheme
    var selectedPath: String? by remember { mutableStateOf(null) }
    val activeIndex: Int =
        files
            .indexOfFirst { it.path == selectedPath }
            .takeIf { it >= 0 }
            ?: files.indexOfFirst { it.content.contains("package ") }.coerceAtLeast(0)
    val active: GeneratedFile = files[activeIndex]

    Column(modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = activeIndex,
            modifier = Modifier.fillMaxWidth().testTag("code-tabs"),
            containerColor = theme.surfaceVariant,
            edgePadding = 0.dp,
        ) {
            files.forEach { file ->
                Tab(
                    selected = file.path == active.path,
                    onClick = { selectedPath = file.path },
                    modifier = Modifier.testTag("code-tab:${file.path}"),
                    text = {
                        Text(
                            text = codeFileShortName(file.path),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    },
                )
            }
        }
        CodeFileView(
            file = active,
            trace = traces.firstOrNull { it.path == active.path },
            onSelectNode = onSelectNode,
            codeStyle = codeStyle,
            modifier = Modifier.weight(1f).padding(top = 8.dp),
        )
    }
}

/**
 * One generated file in the read-only editor surface.
 *
 * Keyed by path at the call site, so editor state belongs to the file it was
 * made in and a tab switch starts the next file clean.
 */
@Composable
private fun CodeFileView(
    file: GeneratedFile,
    trace: TracedFile?,
    onSelectNode: (NodeId) -> Unit,
    codeStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val theme = MaterialTheme.colorScheme
    val lineOwners: List<NodeId?> =
        remember(trace) { trace?.let { codeLineNodes(it) } ?: emptyList() }
    var jumpedLine by remember(file.path) { mutableStateOf<Int?>(null) }
    var gotoNonce by remember { mutableIntStateOf(0) }
    val lines: List<String> = remember(file.content) { codeLines(file.content) }
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .background(theme.surface)
                .padding(10.dp)
                .testTag("code:${file.path}"),
    ) {
        if (file.content.isNotEmpty()) {
            CodeNavBar(
                fileKey = file.path,
                content = file.content,
                lines = lines,
                onJump = { line ->
                    jumpedLine = line
                    gotoNonce += 1
                    lineOwners.getOrNull(line)?.let(onSelectNode)
                },
                modifier = Modifier.padding(bottom = 8.dp),
            )
            jumpedLine?.let { line ->
                Text(
                    text =
                        "Line ${line + 1}" +
                            if (lineOwners.getOrNull(line) != null) {
                                ": its node is selected on the canvas."
                            } else {
                                ": no node owns this line."
                            },
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp).testTag("code-nav-jumped"),
                )
            }
        }
        if (file.content.isEmpty()) {
            Text(
                text = "This file has no text to show.",
                style = MaterialTheme.typography.bodyMedium,
                color = theme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp).testTag("code"),
            )
        } else {
            CodeEditorView(
                document =
                    CodeDocument(
                        path = file.path,
                        framework = CodeFramework.Compose,
                        text = file.content,
                    ),
                onSelectionChange = { range ->
                    val line: Int =
                        range?.let { file.content.take(it.start).count { c -> c == '\n' } }
                            ?: -1
                    lineOwners.getOrNull(line)?.let(onSelectNode)
                },
                modifier = Modifier.weight(1f).testTag("code"),
                fontSizeSp = codeStyle.fontSize.value.takeIf { it.isFinite() && it > 0f } ?: 14f,
                gotoLine = jumpedLine,
                gotoNonce = gotoNonce,
            )
        }
    }
}
