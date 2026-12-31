package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.codegen.GeneratedFile
import dev.rotalex.lutter.editor.CodeView
import dev.rotalex.lutter.editor.EditorPreview
import dev.rotalex.lutter.editor.EditorSession
import dev.rotalex.lutter.editor.PreviewState
import dev.rotalex.lutter.editor.codeFileShortName
import dev.rotalex.lutter.editor.codeLines
import dev.rotalex.lutter.editor.codeOutline
import dev.rotalex.lutter.editor.codeSearchMatches
import dev.rotalex.lutter.editor.generatedCode
import dev.rotalex.lutter.editor.nextCodeMatch
import dev.rotalex.lutter.editor.previousCodeMatch
import kotlinx.coroutines.launch

/**
 * The document as the Kotlin it becomes: read-only, one tab per file, navigable like an editor.
 *
 * ### Why it exists
 *
 * The editor's promise is that a document *is* an app. Until this screen there was no way to see
 * that from inside the editor — you had to run the CLI or read the acceptance test — so the
 * promise was true and invisible, which for a person holding a phone is the same as absent.
 *
 * ### Why tabs, an outline, and search
 *
 * A document of any size emits several files, and stacking them in one scroll made finding
 * anything a matter of luck. Each file now has its own tab, the active file lists its
 * declarations as an outline that jumps to the line, and a plain text search jumps between
 * matches — the three moves a reader makes in Android Studio, kept to what a projection needs.
 * The decisions behind them (what a declaration is, which lines match) live in the pure model
 * in `CodeOutline.kt`; this screen is layout and scrolling.
 *
 * ### What it is not
 *
 * It is not an editor of the generated code, and it must never become one: the document is the
 * source and the Kotlin is a projection of it. Text here is selectable so a reader can copy it
 * out; it is not editable, and there is nothing to save.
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
        Text("Generated Kotlin", style = MaterialTheme.typography.titleMedium)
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
                Text(
                    text =
                        when {
                            view.failure != null -> "The generator failed · package $packageName"
                            view.isEmpty -> "Nothing was generated · package $packageName"
                            else -> "${view.files.size} files · package $packageName · read-only"
                        },
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
                )

                view.failure?.let { reason ->
                    Text(
                        text = "This is a bug in the generator, not in your document: $reason",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.error,
                        modifier = Modifier.padding(bottom = 8.dp).testTag("code-failure"),
                    )
                }
                if (view.diagnostics.isNotEmpty()) {
                    Text(
                        text = view.diagnostics.joinToString("\n") { "${it.code.value}: ${it.message}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.error,
                        modifier = Modifier.padding(bottom = 8.dp).testTag("code-diagnostics"),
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
                    CodeBrowser(files = view.files, codeStyle = codeStyle, modifier = Modifier.weight(1f))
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
    codeStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val theme = MaterialTheme.colorScheme
    var selectedPath: String? by remember { mutableStateOf(null) }
    val activeIndex: Int =
        files
            .indexOfFirst { it.path == selectedPath }
            .takeIf { it >= 0 }
            ?: files.indexOfFirst { it.path.endsWith(".kt") }.coerceAtLeast(0)
    val active: GeneratedFile = files[activeIndex]

    Column(modifier.fillMaxWidth()) {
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
                        Column {
                            Text(
                                text = codeFileShortName(file.path),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                            Text(
                                text = file.path,
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    },
                )
            }
        }
        key(active.path) {
            CodeFileView(
                file = active,
                codeStyle = codeStyle,
                modifier = Modifier.weight(1f).padding(top = 8.dp),
            )
        }
    }
}

/**
 * One generated file: its outline, a text search, and its numbered lines.
 *
 * Keyed by path at the call site, so search text, highlight, and scroll belong to the file they
 * were made in and a tab switch starts the next file clean. A jump scrolls two lines above the
 * target, so the declaration is read in context instead of pinned to the top edge, and tints the
 * target line until the next jump.
 */
@Composable
private fun CodeFileView(
    file: GeneratedFile,
    codeStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val theme = MaterialTheme.colorScheme
    val lines: List<String> = remember(file.path, file.content) { codeLines(file.content) }
    val outline = remember(file.path, file.content) { codeOutline(file.content) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var query: String by remember { mutableStateOf("") }
    var highlightLine: Int? by remember { mutableStateOf(null) }
    var toolsOpen: Boolean by remember { mutableStateOf(false) }
    val matches: List<Int> = remember(lines, query) { codeSearchMatches(lines, query) }
    val matchedLines: Set<Int> = remember(matches) { matches.toSet() }

    fun jumpTo(lineIndex: Int) {
        highlightLine = lineIndex
        scope.launch { listState.scrollToItem(maxOf(0, lineIndex - CONTEXT_LINES)) }
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(theme.surface)
                .padding(10.dp)
                .testTag("code:${file.path}"),
    ) {
        Text(
            text = "${file.path} · ${lines.size} lines · read-only",
            style = MaterialTheme.typography.labelLarge,
            color = theme.primary,
            modifier = Modifier.testTag("code-active-path"),
        )
        TextButton(
            onClick = { toolsOpen = !toolsOpen },
            modifier = Modifier.testTag("code-tools-toggle"),
        ) {
            Text(if (toolsOpen) "Hide outline and search" else "Outline and search")
        }
        if (toolsOpen) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f).testTag("code-search"),
                    label = { Text("Search in file") },
                    singleLine = true,
                )
                TextButton(
                    onClick = { previousCodeMatch(matches, highlightLine ?: lines.size)?.let { jumpTo(it) } },
                    enabled = matches.isNotEmpty(),
                    modifier = Modifier.testTag("code-search-previous"),
                ) {
                    Text("Prev")
                }
                TextButton(
                    onClick = { nextCodeMatch(matches, highlightLine ?: -1)?.let { jumpTo(it) } },
                    enabled = matches.isNotEmpty(),
                    modifier = Modifier.testTag("code-search-next"),
                ) {
                    Text("Next")
                }
            }
            if (query.isNotBlank()) {
                Text(
                    text =
                        when (matches.size) {
                            0 -> "No matches in this file"
                            1 -> "1 match"
                            else -> "${matches.size} matches"
                        },
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp).testTag("code-search-count"),
                )
            }
            if (outline.isNotEmpty()) {
                Text(
                    text = "Outline",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth().testTag("code-outline"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(outline, key = { "${it.lineIndex}:${it.kind}:${it.name}" }) { declaration ->
                        FilterChip(
                            selected = highlightLine == declaration.lineIndex,
                            onClick = { jumpTo(declaration.lineIndex) },
                            modifier = Modifier.testTag("code-outline:${declaration.lineNumber}:${declaration.name}"),
                            label = {
                                Text(
                                    text =
                                        "› ".repeat(declaration.depth) +
                                            "${declaration.label} · ${declaration.lineNumber}",
                                )
                            },
                        )
                    }
                }
            }
        }
        if (lines.isEmpty()) {
            Text(
                text = "This file has no text to show.",
                style = MaterialTheme.typography.bodyMedium,
                color = theme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp).testTag("code"),
            )
        } else {
            val gutterWidth = maxOf(36, lines.size.toString().length * 10 + 12).dp
            SelectionContainer(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize().testTag("code")) {
                    itemsIndexed(lines, key = { index, _ -> index }) { index, line ->
                        val highlighted: Boolean = highlightLine == index
                        val matched: Boolean = index in matchedLines
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        when {
                                            highlighted -> theme.primaryContainer
                                            matched -> theme.secondaryContainer
                                            else -> Color.Transparent
                                        },
                                    ).padding(horizontal = 4.dp, vertical = 1.dp)
                                    .testTag("code-screen-line:${index + 1}"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = codeStyle,
                                fontFamily = FontFamily.Monospace,
                                color =
                                    when {
                                        highlighted -> theme.onPrimaryContainer
                                        matched -> theme.onSecondaryContainer
                                        else -> theme.onSurfaceVariant
                                    },
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(gutterWidth),
                            )
                            Text(
                                text = line.ifEmpty { " " },
                                style = codeStyle,
                                fontFamily = FontFamily.Monospace,
                                color =
                                    when {
                                        highlighted -> theme.onPrimaryContainer
                                        matched -> theme.onSecondaryContainer
                                        else -> theme.onSurface
                                    },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Lines of context kept above a jump target, so it is read in place rather than at the edge. */
private const val CONTEXT_LINES: Int = 2
