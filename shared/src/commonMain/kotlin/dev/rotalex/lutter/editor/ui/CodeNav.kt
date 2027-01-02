package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.editor.CodeDeclaration
import dev.rotalex.lutter.editor.codeOutline
import dev.rotalex.lutter.editor.codeSearchMatches
import dev.rotalex.lutter.editor.nextCodeMatch
import dev.rotalex.lutter.editor.previousCodeMatch

/**
 * Outline and search for one generated file, above the code it navigates.
 *
 * The model is `CodeOutline.kt` — declarations, match lines, next/previous with wrap —
 * and this bar only draws it and reports the line a person picked through [onJump].
 * What jumping *does* is the caller's: the pane scrolls its line list there, the full
 * screen selects the node that owns the line. Keeping the jump in the caller is what
 * lets one bar serve both without either surface pretending to scroll a view it cannot.
 *
 * Search state is keyed by [fileKey]: switching tabs starts the next file with an empty
 * search and a closed outline, because a query typed against one file answering in
 * another would be a result nobody asked for. A blank query matches nothing, and the
 * count says so instead of highlighting the whole file.
 */
@Composable
internal fun CodeNavBar(
    fileKey: String,
    content: String,
    lines: List<String>,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "code-nav",
) {
    var query by remember(fileKey) { mutableStateOf("") }
    var outlineOpen by remember(fileKey) { mutableStateOf(false) }
    var lastJumped by remember(fileKey) { mutableStateOf(-1) }
    val matches: List<Int> = remember(lines, query) { codeSearchMatches(lines, query) }
    val outline: List<CodeDeclaration> = remember(content) { codeOutline(content) }

    fun jump(lineIndex: Int) {
        lastJumped = lineIndex
        onJump(lineIndex)
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search this file") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("$tagPrefix-clear"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("$tagPrefix-search"),
            )
            IconButton(
                onClick = { previousCodeMatch(matches, lastJumped)?.let { jump(it) } },
                enabled = matches.isNotEmpty(),
                modifier = Modifier.testTag("$tagPrefix-previous"),
            ) {
                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Previous match")
            }
            IconButton(
                onClick = { nextCodeMatch(matches, lastJumped)?.let { jump(it) } },
                enabled = matches.isNotEmpty(),
                modifier = Modifier.testTag("$tagPrefix-next"),
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Next match")
            }
            IconButton(
                onClick = { outlineOpen = !outlineOpen },
                modifier = Modifier.testTag("$tagPrefix-outline-toggle"),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.List,
                    contentDescription = if (outlineOpen) "Hide outline" else "Show outline",
                    tint =
                        if (outlineOpen) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }
        if (query.isNotBlank()) {
            Text(
                text =
                    when {
                        matches.isEmpty() -> "No matches in this file."
                        matches.size == 1 -> "1 match. Use the arrows to jump to it."
                        else -> "${matches.size} matches. Use the arrows to jump between them."
                    },
                style = MaterialTheme.typography.labelSmall,
                color =
                    if (matches.isEmpty()) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                modifier = Modifier.testTag("$tagPrefix-count"),
            )
        }
        if (outlineOpen) {
            if (outline.isEmpty()) {
                Text(
                    text = "This file declares nothing to outline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("$tagPrefix-outline-empty"),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).testTag("$tagPrefix-outline"),
                ) {
                    items(outline) { declaration ->
                        ListItem(
                            headlineContent = { Text(declaration.label) },
                            trailingContent = {
                                Text(
                                    "Line ${declaration.lineNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            modifier =
                                Modifier
                                    .clickable { jump(declaration.lineIndex) }
                                    .padding(start = (16 * declaration.depth).dp)
                                    .testTag("$tagPrefix-outline:${declaration.lineIndex}"),
                        )
                    }
                }
            }
        }
    }
}
