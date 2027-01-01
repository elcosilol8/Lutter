package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.editor.DerivedEdit
import dev.rotalex.lutter.editor.EditorSession
import dev.rotalex.lutter.editor.InitialEdit
import dev.rotalex.lutter.editor.PropertyWrite
import dev.rotalex.lutter.editor.StateEditor
import dev.rotalex.lutter.editor.StateSource
import dev.rotalex.lutter.editor.derivedEdit
import dev.rotalex.lutter.editor.friendlyTypeLabel
import dev.rotalex.lutter.editor.hostFunctionDraft
import dev.rotalex.lutter.editor.initialEdit
import dev.rotalex.lutter.editor.stateDeclDraft
import dev.rotalex.lutter.model.doc.ExternalStateDecl
import dev.rotalex.lutter.model.doc.HostFunctionDecl
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.Persistence
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.ui.SwitchRow

/**
 * The page's state declarations, with the opening value edited by the inspector's own literal
 * editor.
 *
 * ### What the panel is for, and what it is not
 *
 * state is the thing an action reads and writes, so a document whose handlers set a
 * value that nothing declares is a document nobody can run. This panel is where the declaration
 * is made: a name, a type from [StateEditor.types], and where its value comes from — held
 * here from an opening value, calculated by an expression, or supplied by the app through a
 * named adapter. The source is picked once in the add form and each row then edits only the
 * field its source owns, so a calculated declaration never shows an opening-value field
 * whose commit would give it a second producer.
 *
 * ### The page is the selection's, and the panel says so
 *
 * Which page is being edited is answered by [StateEditor.page] from the selection, and a
 * fallback heading is shown when nothing is selected — a panel whose heading named one screen
 * while it edited another would be worse than one with no heading at all.
 *
 * ### Every edit is a command
 *
 * Add, change the opening value and remove are [EditorSession.putState] and
 * [EditorSession.removeState], so undo, the patch and the refusal message come from the engine.
 * The only local state is the draft of the add form, which is not document state until the
 * button says it is.
 */
@Composable
internal fun StatePane(
    session: EditorSession,
    selected: NodeId?,
    modifier: Modifier = Modifier,
) {
    val theme = MaterialTheme.colorScheme

    val state by session.controller.state.collectAsState()
    val document: UiDocument = state.document
    val page: Page? = StateEditor.page(document, selected)
    if (page == null) {
        Text(
            text = "This document has no pages, so it has nowhere to declare state.",
            color = theme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = modifier.background(theme.surface).padding(12.dp),
        )
        return
    }

    val rows = StateEditor.rows(page.state)
    val fromSelection: Boolean = StateEditor.ownsSelection(document, selected, page)
    var name by remember(page.id) { mutableStateOf("") }
    var hostName by remember { mutableStateOf("") }
    var hostParams by remember { mutableStateOf("") }
    var hostReturns by remember { mutableStateOf<TypeRef?>(null) }
    var hostSuspend by remember { mutableStateOf(false) }
    var source by remember(page.id) { mutableStateOf(StateSource.Held) }
    var derived by remember(page.id) { mutableStateOf("") }
    var adapter by remember(page.id) { mutableStateOf("") }
    var initial by remember(page.id) { mutableStateOf("") }
    var type by remember(page.id) { mutableStateOf<TypeRef>(TypeRef.Int32) }
    var failure by remember(page.id) { mutableStateOf<String?>(null) }

    fun report(write: PropertyWrite) {
        when (write) {
            is PropertyWrite.Applied -> failure = null
            is PropertyWrite.Refused -> failure = write.reasons.joinToString("; ") { it.message }
            is PropertyWrite.Unparseable -> failure = write.message
        }
    }

    fun add() {
        val trimmed: String = name.trim()
        if (trimmed.isEmpty()) {
            failure = "a declaration needs a name"
            return
        }
        val taken: List<StateId> = page.state.map { it.id } + document.appState.map { it.id }
        val id: StateId = StateEditor.freshId(trimmed, taken)
        val draft =
            stateDeclDraft(
                id = id,
                name = trimmed,
                type = type,
                source = source,
                initialText = initial,
                derivedText = derived,
                adapter = adapter,
            )
        draft.fold(
            onSuccess = { decl ->
                report(session.putState(page.id, decl))
                name = ""
                initial = ""
                derived = ""
                adapter = ""
            },
            onFailure = { failure = it.message },
        )
    }

    Column(
        modifier
            .background(theme.surface)
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Values this page remembers", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "State: what actions change and properties can read.",
            style = MaterialTheme.typography.labelSmall,
            color = theme.onSurfaceVariant,
        )
        Text(
            text = if (fromSelection) page.name else "${page.name} (nothing is selected)",
            style = MaterialTheme.typography.labelSmall,
            color = theme.onSurfaceVariant,
        )

        failure?.let {
            Text(it, color = theme.error, style = MaterialTheme.typography.bodySmall)
        }

        if (rows.isEmpty()) {
            Text(
                text = "No state on this page yet.",
                color = theme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        rows.forEach { row ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = row.decl.name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("state-row:${row.decl.id}"),
                    )
                    Text(
                        text = friendlyTypeLabel(row.typeLabel) + " · " + row.typeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.onSurfaceVariant,
                    )
                    Text(
                        text =
                            when (row.source) {
                                StateSource.Held -> {
                                    "Held here"
                                }

                                StateSource.Calculated -> {
                                    "Calculated from other values"
                                }

                                StateSource.FromApp -> {
                                    "From the app · adapter " + (row.decl.external?.adapter ?: "")
                                }
                            },
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.onSurfaceVariant,
                        modifier = Modifier.testTag("state-source:${row.decl.id}"),
                    )
                    when (row.source) {
                        StateSource.Calculated -> {
                            CommitField(
                                tag = "state-derived:${row.decl.id}",
                                label = "calculated from",
                                initial = row.derivedText,
                                onCommit = { text ->
                                    when (val parsed = derivedEdit(text)) {
                                        is DerivedEdit.Expression -> {
                                            report(
                                                session.putState(
                                                    page.id,
                                                    row.decl.copy(initial = null, derived = parsed.expr),
                                                ),
                                            )
                                        }

                                        is DerivedEdit.Unparseable -> {
                                            failure = parsed.message
                                        }
                                    }
                                },
                            )
                        }

                        StateSource.Held, StateSource.FromApp -> {
                            if (row.source == StateSource.FromApp) {
                                CommitField(
                                    tag = "state-adapter:${row.decl.id}",
                                    label = "adapter name",
                                    initial =
                                        row.decl.external
                                            ?.adapter
                                            .orEmpty(),
                                    onCommit = { text ->
                                        val trimmed = text.trim()
                                        if (trimmed.isEmpty()) {
                                            failure = "a value from the app needs the adapter name"
                                        } else {
                                            report(
                                                session.putState(
                                                    page.id,
                                                    row.decl.copy(external = ExternalStateDecl(trimmed)),
                                                ),
                                            )
                                        }
                                    },
                                )
                            }
                            CommitField(
                                tag = "state-initial:${row.decl.id}",
                                label = "opening value",
                                initial = row.initialText,
                                onCommit = { text ->
                                    when (val parsed = initialEdit(text)) {
                                        is InitialEdit.Literal -> {
                                            report(session.putState(page.id, row.decl.copy(initial = parsed.value)))
                                        }

                                        InitialEdit.Absent -> {
                                            report(session.putState(page.id, row.decl.copy(initial = null)))
                                        }

                                        is InitialEdit.Unparseable -> {
                                            failure = parsed.message
                                        }
                                    }
                                },
                            )
                        }
                    }
                    SwitchRow(
                        label = "Keep after rotation",
                        consequence = "The value survives the screen being recreated.",
                        checked = row.decl.persistence == Persistence.Saveable,
                        onCheckedChange = { keep ->
                            report(
                                session.putState(
                                    page.id,
                                    row.decl.copy(
                                        persistence = if (keep) Persistence.Saveable else Persistence.None,
                                    ),
                                ),
                            )
                        },
                        switchTag = "state-saveable:${row.decl.id}",
                    )
                }
                IconButton(
                    onClick = { report(session.removeState(page.id, row.decl.id)) },
                    modifier = Modifier.testTag("state-remove:${row.decl.id}"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove ${row.decl.name}")
                }
            }
        }

        Text("New declaration", style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("state-new-name"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            StateEditor.types.forEach { candidate ->
                FilterChip(
                    selected = candidate == type,
                    onClick = { type = candidate },
                    label = { Text(friendlyTypeLabel(candidate.serialTag)) },
                    modifier = Modifier.testTag("state-type:${candidate.serialTag}"),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(
                StateSource.Held to "Held here",
                StateSource.Calculated to "Calculated",
                StateSource.FromApp to "From the app",
            ).forEach { (candidate, label) ->
                FilterChip(
                    selected = candidate == source,
                    onClick = { source = candidate },
                    label = { Text(label) },
                    modifier = Modifier.testTag("state-source-new:${candidate.name}"),
                )
            }
        }
        when (source) {
            StateSource.Calculated -> {
                OutlinedTextField(
                    value = derived,
                    onValueChange = { derived = it },
                    label = { Text("calculated from, e.g. count * 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("state-new-derived"),
                )
            }

            StateSource.Held, StateSource.FromApp -> {
                if (source == StateSource.FromApp) {
                    OutlinedTextField(
                        value = adapter,
                        onValueChange = { adapter = it },
                        label = { Text("adapter name the app provides") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("state-new-adapter"),
                    )
                }
                OutlinedTextField(
                    value = initial,
                    onValueChange = { initial = it },
                    label = { Text("opening value (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("state-new-initial"),
                )
            }
        }
        Button(onClick = { add() }, modifier = Modifier.testTag("state-add")) {
            Text("Add")
        }

        Text("Things the app provides", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Host functions: dependencies the document may call, supplied by the app.",
            style = MaterialTheme.typography.labelSmall,
            color = theme.onSurfaceVariant,
        )
        if (document.hostFunctions.isEmpty()) {
            Text(
                text = "No host functions declared.",
                color = theme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        document.hostFunctions.forEach { decl ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = decl.name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("hostfunction-row:${decl.name}"),
                    )
                    Text(
                        text = signatureOf(decl),
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { report(session.removeHostFunction(decl.name)) },
                    modifier = Modifier.testTag("hostfunction-remove:${decl.name}"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove ${decl.name}")
                }
            }
        }
        Text("New host function", style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(
            value = hostName,
            onValueChange = { hostName = it },
            label = { Text("name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("hostfunction-new-name"),
        )
        OutlinedTextField(
            value = hostParams,
            onValueChange = { hostParams = it },
            label = { Text("inputs, e.g. count:i32, label:str") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("hostfunction-new-params"),
        )
        Text("Returns", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(
                selected = hostReturns == null,
                onClick = { hostReturns = null },
                label = { Text("Nothing") },
                modifier = Modifier.testTag("hostfunction-returns:none"),
            )
            StateEditor.types.forEach { candidate ->
                FilterChip(
                    selected = candidate == hostReturns,
                    onClick = { hostReturns = candidate },
                    label = { Text(friendlyTypeLabel(candidate.serialTag)) },
                    modifier = Modifier.testTag("hostfunction-returns:${candidate.serialTag}"),
                )
            }
        }
        SwitchRow(
            label = "Waits for the app",
            consequence = "The supplied function suspends while it works.",
            checked = hostSuspend,
            onCheckedChange = { hostSuspend = it },
            switchTag = "hostfunction-suspend",
        )
        Button(
            onClick = {
                hostFunctionDraft(hostName, hostParams, hostReturns, hostSuspend).fold(
                    onSuccess = { decl ->
                        report(session.declareHostFunction(decl))
                        hostName = ""
                        hostParams = ""
                    },
                    onFailure = { failure = it.message },
                )
            },
            modifier = Modifier.testTag("hostfunction-add"),
        ) {
            Text("Add")
        }
    }
}

/** How a declaration reads as one line: its name, its parameters and what it returns. */
private fun signatureOf(decl: HostFunctionDecl): String {
    val params = decl.params.joinToString(", ") { "${it.name.value}: ${it.type.serialTag}" }
    val returns = decl.returns?.let { ": ${it.serialTag}" } ?: ""
    val suspend = if (decl.suspend) " (suspend)" else ""
    return "${decl.name}($params)$returns$suspend"
}
