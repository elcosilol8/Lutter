package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.WebAsset
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import dev.rotalex.lutter.editing.choice.ActionFieldChoice
import dev.rotalex.lutter.editing.choice.ActionFieldKind
import dev.rotalex.lutter.editing.choice.ValueOption
import dev.rotalex.lutter.editing.choice.WindowActionChoice
import dev.rotalex.lutter.editing.choice.WindowChoice
import dev.rotalex.lutter.editing.choice.bindWindowCommands
import dev.rotalex.lutter.editing.choice.rememberedValueArg
import dev.rotalex.lutter.editing.choice.windowActionChoices
import dev.rotalex.lutter.editing.choice.windowChoices
import dev.rotalex.lutter.editing.command.Command
import dev.rotalex.lutter.editing.command.CommandResult
import dev.rotalex.lutter.editor.ActionChoice
import dev.rotalex.lutter.editor.ActionGraph
import dev.rotalex.lutter.editor.ActionNode
import dev.rotalex.lutter.editor.ActionRecipe
import dev.rotalex.lutter.editor.ActionRow
import dev.rotalex.lutter.editor.ArgField
import dev.rotalex.lutter.editor.ArgKind
import dev.rotalex.lutter.editor.EditorPreview
import dev.rotalex.lutter.editor.EditorSession
import dev.rotalex.lutter.editor.PropertyText
import dev.rotalex.lutter.editor.PropertyWrite
import dev.rotalex.lutter.editor.RecipeDraft
import dev.rotalex.lutter.editor.RecipeKind
import dev.rotalex.lutter.editor.RecipeResult
import dev.rotalex.lutter.editor.actionChoices
import dev.rotalex.lutter.editor.actionGraph
import dev.rotalex.lutter.editor.argFields
import dev.rotalex.lutter.editor.availableRecipes
import dev.rotalex.lutter.editor.buildRecipeStep
import dev.rotalex.lutter.editor.calleeName
import dev.rotalex.lutter.editor.findings
import dev.rotalex.lutter.editor.literalValue
import dev.rotalex.lutter.editor.positionalItems
import dev.rotalex.lutter.editor.positionalValue
import dev.rotalex.lutter.editor.recipeEventLabel
import dev.rotalex.lutter.editor.recipeStates
import dev.rotalex.lutter.editor.recipeValueHint
import dev.rotalex.lutter.editor.rows
import dev.rotalex.lutter.editor.stateNamed
import dev.rotalex.lutter.editor.stateReference
import dev.rotalex.lutter.editor.valueText
import dev.rotalex.lutter.editor.windowStatusLabel
import dev.rotalex.lutter.model.action.ActionSequence
import dev.rotalex.lutter.model.action.ActionStep
import dev.rotalex.lutter.model.diagnostic.Diagnostic
import dev.rotalex.lutter.model.diagnostic.Severity
import dev.rotalex.lutter.model.doc.Node
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.index.DocumentIndex
import dev.rotalex.lutter.model.index.NodeOwner
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.action.ActionSpec
import dev.rotalex.lutter.editing.choice.ActionChoice as CoreActionChoice
import dev.rotalex.lutter.editing.choice.actionChoices as coreActionChoices

/**
 * The selected node's handlers, one step per row, with a `+` wherever a step may go.
 *
 * ### Why rows and not a node-and-wire graph
 *
 * A handler is an ordered sequence with named branches, and the interpreter runs it in that order.
 * A free graph would draw edges the interpreter does not have and would need an execution model
 * invented to justify them — so the picture is the sequence: rows top to bottom, a branch's rows
 * indented under the step that owns them, and a `+` in every gap.
 *
 * ### Where the arithmetic lives
 *
 * `ActionGraph` flattens and addresses, `ActionGraph.rows` orders, and this composable only draws
 * and dispatches. Every edit is one of the engine's four step commands, dispatched through
 * [EditorSession.dispatch] like every other edit, so the undo entry, the patch and the refusal
 * message are the ones the rest of the editor already produces — the pane adds no mutation path.
 *
 * ### Why the event is picked here and not in the inspector
 *
 * A node declares which events it has (`ComponentSpec.events`), and the document may already bind
 * some of them. The chips are the union: what the component offers, plus any handler the document
 * carries for an event the schema does not list, so a document that binds `onLongClick` is still
 * editable rather than hidden.
 */
@Composable
internal fun ActionPane(
    session: EditorSession,
    preview: EditorPreview,
    selected: NodeId?,
    modifier: Modifier = Modifier,
) {
    val theme = MaterialTheme.colorScheme

    val state by session.controller.state.collectAsState()

    val previewState by preview.state.collectAsState()
    val document: UiDocument = state.document
    val node: Node? = selected?.let { document.nodes[it] }
    if (node == null) {
        Text(
            text = "Select a node to give it actions.",
            color = theme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = modifier.background(theme.surface).padding(12.dp),
        )
        return
    }

    val declared: List<EventKey> =
        session.schema.components[node.type]
            ?.events
            ?.map { it.key }
            .orEmpty()
    val events: List<EventKey> = (node.events.keys + declared).distinct()
    if (events.isEmpty()) {
        Text(
            text = "${node.type.value} declares no events.",
            color = theme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = modifier.background(theme.surface).padding(12.dp),
        )
        return
    }

    var chosen by remember(node.id) { mutableStateOf<EventKey?>(null) }
    val event: EventKey = chosen?.takeIf { it in events } ?: events.first()

    var picked by remember(node.id, event) { mutableStateOf<String?>(null) }
    val graph: ActionGraph =
        remember(node.id, event, document) {
            actionGraph(event, node.events[event] ?: ActionSequence(emptyList()))
        }.withSelection(picked)

    val findings: Map<String, List<Diagnostic>> = graph.findings(previewState.findings(), node.id)
    val choices: List<ActionChoice> = remember(session.schema) { actionChoices(session.schema) }
    val coreChoices: List<CoreActionChoice> =
        remember(document, session.schema, node.id) {
            coreActionChoices(document, session.schema, node.id)
        }
    var failure by remember(node.id, event) { mutableStateOf<String?>(null) }

    Column(
        modifier
            .background(theme.surface)
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Actions", style = MaterialTheme.typography.titleMedium)
        Text(node.type.value, style = MaterialTheme.typography.labelSmall, color = theme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            events.forEach { candidate ->
                FilterChip(
                    selected = candidate == event,
                    onClick = { chosen = candidate },
                    label = { Text(candidate.value) },
                    modifier = Modifier.testTag("action-event:${candidate.value}"),
                )
            }
        }

        graph.rows().forEach { row ->
            when (row) {
                is ActionRow.Branch -> {
                    Text(
                        text = row.name.value,
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.onSurfaceVariant,
                        modifier = Modifier.padding(start = (12 * row.depth).dp, top = 4.dp),
                    )
                }

                is ActionRow.Slot -> {
                    SlotRow(
                        slot = row,
                        choices = coreChoices,
                        onInsert = { choice ->
                            dispatch(
                                session,
                                Command.InsertStep(
                                    node.id,
                                    event,
                                    row.slot.path,
                                    row.slot.index,
                                    choice.seedStep,
                                ),
                                "Insert ${choice.label}",
                            ) { failure = it }
                        },
                    )
                }

                is ActionRow.Step -> {
                    StepRow(
                        row = row,
                        graph = graph,
                        choices = choices,
                        label =
                            coreChoices.firstOrNull { it.id == row.node.action }?.label
                                ?: row.node.action.value,
                        findings = findings[row.node.address].orEmpty(),
                        selected = graph.selection == row.node.address,
                        onSelect = { picked = if (picked == row.node.address) null else row.node.address },
                        onMove = { target ->
                            dispatch(
                                session,
                                Command.MoveStep(node.id, event, row.node.path, target.split('.')),
                                "Move step",
                            ) { failure = it }
                        },
                        onRemove = {
                            dispatch(session, Command.RemoveStep(node.id, event, row.node.path), "Remove step") {
                                failure = it
                            }
                        },
                        onWrap = { choice ->
                            val branch = choice.wrapBranch ?: return@StepRow
                            dispatch(
                                session,
                                Command.WrapInBranch(node.id, event, row.node.path, 1, choice.id, branch),
                                "Wrap in ${choice.title}",
                            ) { failure = it }
                        },
                    )
                }
            }
        }

        graph.selected()?.let { step ->

            session.schema.actions[step.action]?.let { spec ->
                ArgumentSection(
                    session = session,
                    document = document,
                    node = node,
                    event = event,
                    step = step,
                    spec = spec,
                    states = statesInScope(document, node.id),
                    coreChoice = coreChoices.firstOrNull { it.id == step.action },
                    onFailure = { failure = it },
                )
            }
        }

        WindowSection(
            session = session,
            document = document,
            node = node,
            event = event,
            onFailure = { failure = it },
        )

        RecipeSection(
            owner = node.id,
            recipes = availableRecipes(choices.map { it.id }.toSet()),
            event = event,
            pages = document.pages.values.sortedBy { it.name },
            states = statesInScope(document, node.id),
            onAdd = { step, summary ->
                val at = node.events[event]?.steps?.size ?: 0
                dispatch(session, Command.InsertStep(node.id, event, emptyList(), at, step), summary) {
                    failure = it
                }
            },
        )

        failure?.let { message ->
            Text(
                text = message,
                color = theme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("action-error").padding(top = 8.dp),
            )
        }
    }
}

/**
 * The selected step's arguments, one field per argument its action declares.
 *
 * ### Driven by the spec, never by a list of known actions
 *
 * `argFields` reads `ActionSpec.params` and `ActionSpec.argRules`, so a plugin action registered in
 * the schema gets its fields with no editor change — which is the test the registry-driven case in
 * `ActionArgumentsTest` asserts. What the spec cannot say is *which* declaration types a value, so
 * this composable supplies the document: the states in scope for the picker, the declaration a
 * `TargetValue` is typed by, and the callee signature a positional list is filled from.
 *
 * ### Why the fields commit on focus loss
 *
 * The same rule the inspector's property fields follow: an argument is an expression, and parsing
 * on every keystroke would report half of one as a refusal. A commit that changes nothing is
 * skipped, so leaving a field alone writes no undo entry.
 */
@Composable
private fun ArgumentSection(
    session: EditorSession,
    document: UiDocument,
    node: Node,
    event: EventKey,
    step: ActionNode,
    spec: ActionSpec,
    states: List<StateDecl>,
    coreChoice: CoreActionChoice?,
    onFailure: (String) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    val fields: List<ArgField> = remember(spec, step.args) { argFields(spec, step.args) }
    Text(
        text = "Arguments",
        style = MaterialTheme.typography.labelLarge,
        color = theme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )
    val missingBranches = spec.branches.filter { it.name !in step.branches }
    if (missingBranches.isNotEmpty()) {
        Text(
            text = "Branches",
            style = MaterialTheme.typography.labelLarge,
            color = theme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            missingBranches.forEach { branch ->
                FilterChip(
                    selected = false,
                    onClick = {
                        dispatch(
                            session,
                            Command.AddBranch(node.id, event, step.path, branch.name),
                            "Add ${branch.name.value} branch",
                        ) { onFailure(it) }
                    },
                    label = { Text("+ ${branch.name.value}") },
                    modifier = Modifier.testTag("action-add-branch:${step.address}:${branch.name.value}"),
                )
            }
        }
    }

    if (fields.isEmpty()) {
        Text(
            text = "${spec.metadata.displayName} takes no arguments.",
            style = MaterialTheme.typography.bodySmall,
            color = theme.onSurfaceVariant,
        )
        return
    }

    fields.forEach { field ->
        val address = step.address
        val tag = "action-arg:$address:${field.key.value}"
        val coreField: ActionFieldChoice? =
            coreChoice?.fields?.firstOrNull { it.key == field.key }
        val friendlyLabel: String =
            (coreField?.label ?: field.key.value) + if (field.required) " *" else ""
        if (coreField != null &&
            (
                coreField.kind == ActionFieldKind.Page ||
                    coreField.kind == ActionFieldKind.RememberedValue
            )
        ) {
            ChoiceArg(
                tag = tag,
                label = friendlyLabel,
                field = coreField,
                current = field.value,
                onPick = { option ->
                    val written: PropertyValue? =
                        when (coreField.kind) {
                            ActionFieldKind.Page -> {
                                PropertyValue.Const(option.value)
                            }

                            ActionFieldKind.RememberedValue -> {
                                rememberedValueArg(coreField, option)
                            }

                            else -> {
                                null
                            }
                        }
                    if (written != null && written != field.value) {
                        dispatch(
                            session,
                            Command.SetStepArg(node.id, event, step.path, field.key, written),
                            "Set ${coreField.label}",
                        ) { onFailure(it) }
                    }
                },
            )
        } else {
            when (field.kind) {
                ArgKind.Literal -> {
                    LiteralArg(
                        tag = tag,
                        label = friendlyLabel,
                        value = field.value,
                        clearable = !field.required && field.value != null,
                        onClear = {
                            dispatch(
                                session,
                                Command.SetStepArg(node.id, event, step.path, field.key, null),
                                "Clear argument",
                            ) {
                                onFailure(it)
                            }
                        },
                        onCommit = { text -> commit(session, node.id, event, step.path, field.key, text, onFailure) },
                    )
                }

                ArgKind.State -> {
                    StateArg(
                        tag = tag,
                        label = friendlyLabel,
                        states = states,
                        current = stateNamed(field.value),
                        onPick = { id ->
                            dispatch(
                                session,
                                Command.SetStepArg(node.id, event, step.path, field.key, stateReference(id)),
                                "Set ${field.key.value}",
                            ) { onFailure(it) }
                        },
                    )
                }

                ArgKind.Positional -> {
                    PositionalArgs(
                        session = session,
                        node = node,
                        event = event,
                        step = step,
                        field = field,
                        callee = field.callee?.let { calleeName(step.args, it) },
                        document = document,
                        onFailure = onFailure,
                    )
                }
            }
        }
        coreField?.doc?.takeIf { it.isNotBlank() }?.let { doc ->
            Text(
                text = doc,
                style = MaterialTheme.typography.bodySmall,
                color = theme.onSurfaceVariant,
            )
        }
    }
}

/** One literal argument: a text field, and a clear button when the argument is optional. */
@Composable
private fun LiteralArg(
    tag: String,
    label: String,
    value: PropertyValue?,
    clearable: Boolean,
    onClear: () -> Unit,
    onCommit: (String) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        CommitField(
            tag = tag,
            label = label,
            initial = value?.let { PropertyText.of(it) }.orEmpty(),
            modifier = Modifier.weight(1f),
            onCommit = onCommit,
        )
        if (clearable) {
            IconButton(onClick = onClear, modifier = Modifier.size(28.dp).testTag("$tag:clear")) {
                Icon(Icons.Filled.Close, contentDescription = "Clear $label", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/**
 * One argument that names a state: a picker, because a state reference is not text.
 *
 * The value written is `Computed(Expr.Ref(RefTarget.State(id)))` — a reference, never the state's
 * value, which is the difference `ArgShape.StateRef`'s KDoc is about. Writing the reference by hand
 * would be legal and unreadable, so the picker is the only way this pane offers.
 */
@Composable
private fun StateArg(
    tag: String,
    label: String,
    states: List<StateDecl>,
    current: StateId?,
    onPick: (StateId) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    var open by remember(tag) { mutableStateOf(false) }
    val chosen = states.firstOrNull { it.id == current }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        TextButton(
            onClick = { open = true },
            modifier = Modifier.weight(1f).testTag(tag),
        ) {
            Text(
                text = "$label: ${chosen?.name ?: "choose a state"}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (chosen == null) theme.error else theme.onSurface,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (states.isEmpty()) {
                DropdownMenuItem(text = { Text("This page declares no state") }, onClick = { open = false })
            }
            states.forEach { state ->
                DropdownMenuItem(
                    text = { Text(state.name) },
                    onClick = {
                        open = false
                        onPick(state.id)
                    },
                    modifier = Modifier.testTag("$tag:state:${state.id.value}"),
                )
            }
        }
    }
}

/**
 * A positional argument: one field per parameter of the callee the step names.
 *
 * The signature is the document's, not the schema's: `host.call` names a `HostFunctionDecl`, and
 * its parameter list is what types each position. A callee the document does not declare gets no
 * fields — the analysis reports the dangling name, and inventing positions here would type them
 * against a declaration that does not exist.
 */
@Composable
private fun PositionalArgs(
    session: EditorSession,
    node: Node,
    event: EventKey,
    step: ActionNode,
    field: ArgField,
    callee: String?,
    document: UiDocument,
    onFailure: (String) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    val declaration = callee?.let { name -> document.hostFunctions.firstOrNull { it.name == name } }
    if (declaration == null) {
        Text(
            text = "${field.key.value}: ${callee?.let {
                "'$it' is not declared by this document"
            } ?: "no callee named"}",
            style = MaterialTheme.typography.bodySmall,
            color = theme.error,
        )
        return
    }

    val items: List<Value>? = if (field.value == null) emptyList() else positionalItems(field.value)
    if (items == null) {
        Text(
            text = "${field.key.value} is written as an expression; clear it to fill its arguments one by one.",
            style = MaterialTheme.typography.bodySmall,
            color = theme.onSurfaceVariant,
        )
        return
    }

    declaration.params.forEachIndexed { index, param ->
        CommitField(
            tag = "action-arg:${step.address}:${field.key.value}:$index",
            label = "${field.key.value}.${param.name.value}",
            initial = items.getOrNull(index)?.let { valueText(it) }.orEmpty(),
            modifier = Modifier.fillMaxWidth(),
            onCommit = { text ->
                val written = literalValue(text)
                if (written == null) {
                    onFailure("'${param.name.value}' takes a literal value")
                } else if (items.size < index) {
                    onFailure("fill '${declaration.params[index - 1].name.value}' before '${param.name.value}'")
                } else {
                    val next =
                        (0..index).map { position ->
                            if (position == index) written else items[position]
                        }
                    dispatch(
                        session,
                        Command.SetStepArg(node.id, event, step.path, field.key, positionalValue(next)),
                        "Set ${field.key.value}",
                    ) { onFailure(it) }
                }
            },
        )
    }
}

/** Parses one argument's text and dispatches the write, reporting a refusal as a message. */
private fun commit(
    session: EditorSession,
    node: NodeId,
    event: EventKey,
    at: List<String>,
    key: PropertyKey,
    text: String,
    onFailure: (String) -> Unit,
) {
    when (val write = session.setStepArg(node, event, at, key, text)) {
        is PropertyWrite.Unparseable -> onFailure(write.message)
        is PropertyWrite.Refused -> onFailure(write.reasons.joinToString("; ") { it.message })
        is PropertyWrite.Applied -> Unit
    }
}

/** The states a step in [node] may name: its page's own, then the app's. */
private fun statesInScope(
    document: UiDocument,
    node: NodeId,
): List<StateDecl> {
    val owner = DocumentIndex(document).ownerOf(node)
    val local: List<StateDecl> =
        when (owner) {
            is NodeOwner.Page -> document.pages[owner.id]?.state.orEmpty()
            is NodeOwner.Component -> document.components[owner.id]?.state.orEmpty()
            null -> emptyList()
        }
    return local + document.appState
}

/** One insertion point: the `+`, and the picker it opens. */
@Composable
private fun SlotRow(
    slot: ActionRow.Slot,
    choices: List<CoreActionChoice>,
    onInsert: (CoreActionChoice) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = (12 * slot.depth).dp),
    ) {
        TextButton(
            onClick = { open = true },
            modifier = Modifier.testTag("action-slot:${slot.slot.address}"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add step", modifier = Modifier.size(16.dp))
            Text("Step", style = MaterialTheme.typography.labelMedium)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(choice.label)
                            if (choice.description.isNotBlank()) {
                                Text(
                                    choice.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    onClick = {
                        open = false
                        onInsert(choice)
                    },
                    modifier = Modifier.testTag("action-choice:${choice.id.value}"),
                )
            }
        }
    }
}

/**
 * One step: what it invokes, and the four things a row can do to it.
 *
 * The arrows are the move command with the sibling's address, so "up" and "down" are the same edit
 * as a drag onto the neighbouring gap — and they are disabled at the ends rather than refused,
 * because a button that cannot act should not offer to.
 */
@Composable
private fun StepRow(
    row: ActionRow.Step,
    graph: ActionGraph,
    choices: List<ActionChoice>,
    label: String,
    findings: List<Diagnostic>,
    selected: Boolean,
    onSelect: () -> Unit,
    onMove: (String) -> Unit,
    onRemove: () -> Unit,
    onWrap: (ActionChoice) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    val slot = graph.slot(row.node.address)
    val up: String? =
        slot?.takeIf { it.index > 0 }?.let { current ->
            graph.slots.firstOrNull { it.parent == current.parent && it.index == current.index - 1 }?.address
        }
    val down: String? =
        slot
            ?.let { current ->
                graph.slots.firstOrNull { it.parent == current.parent && it.index == current.index + 1 }?.address
            }?.takeIf { graph.node(it) != null }

    val wrapChoice: ActionChoice? =
        choices.firstOrNull { it.id.value == "flow.if" }
            ?: choices.firstOrNull { it.wrapBranch != null }

    val failed = findings.any { it.severity == Severity.Error }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(if (selected) theme.secondaryContainer else theme.surface),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSelect)
                    .padding(start = (12 * row.node.depth).dp)
                    .testTag("action-step:${row.node.address}"),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color =
                    when {
                        failed -> theme.error
                        findings.isNotEmpty() -> theme.tertiary
                        else -> LocalContentColor.current
                    },
                modifier =
                    Modifier
                        .weight(1f)
                        .clickable(onClick = onSelect)
                        .testTag("action-step-select:${row.node.address}"),
            )
            IconButton(
                onClick = { up?.let(onMove) },
                enabled = up != null,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Move up")
            }
            IconButton(
                onClick = { down?.let(onMove) },
                enabled = down != null,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Move down")
            }
            if (wrapChoice != null) {
                TextButton(
                    onClick = { onWrap(wrapChoice) },
                    modifier = Modifier.testTag("action-wrap:${row.node.address}"),
                ) {
                    Text(wrapChoice.title, style = MaterialTheme.typography.labelMedium)
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(28.dp).testTag("action-remove:${row.node.address}"),
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Remove step", tint = theme.error)
            }
        }

        if (findings.isNotEmpty()) {
            Text(
                text = findings.joinToString("; ") { it.message },
                color = if (failed) theme.error else theme.tertiary,
                style = MaterialTheme.typography.bodySmall,
                modifier =
                    Modifier
                        .padding(start = (12 * row.node.depth + 12).dp, bottom = 4.dp)
                        .testTag("action-step-finding:${row.node.address}"),
            )
        }
    }
}

/**
 * One argument picked from the core's options: a page by name, or a remembered value.
 *
 * The options and the exact value each writes come from the core choice, so this picker
 * cannot offer a page that does not exist or a remembered value an action may not write.
 * The current pick is read back from the step's own argument — a page reference, or the
 * state reference [stateNamed] recognises — never from local state that could drift.
 */
@Composable
private fun ChoiceArg(
    tag: String,
    label: String,
    field: ActionFieldChoice,
    current: PropertyValue?,
    onPick: (ValueOption) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    var open by remember(tag) { mutableStateOf(false) }
    val chosen: ValueOption? =
        field.options.firstOrNull { option ->
            when (field.kind) {
                ActionFieldKind.Page -> {
                    (current as? PropertyValue.Const)?.value == option.value
                }

                ActionFieldKind.RememberedValue -> {
                    stateNamed(current)?.value == (option.value as? Value.Str)?.v
                }

                else -> {
                    false
                }
            }
        }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        TextButton(
            onClick = { open = true },
            modifier = Modifier.weight(1f).testTag(tag),
        ) {
            Text(
                text = "$label: ${chosen?.label ?: "choose one"}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (chosen == null && field.required) theme.error else theme.onSurface,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (field.options.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            when (field.kind) {
                                ActionFieldKind.Page -> "This app has no pages yet"
                                else -> "No remembered values can be changed here yet"
                            },
                        )
                    },
                    onClick = { open = false },
                )
            }
            field.options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        open = false
                        onPick(option)
                    },
                    modifier = Modifier.testTag(optionTag(tag, field.kind, option)),
                )
            }
        }
    }
}

/**
 * The test tag one [ChoiceArg] option carries: the id it writes, never its label.
 *
 * A label is presentation — it gains a type suffix, a friendlier spelling, a translation —
 * and a tag spelled from it breaks every test that names the option the day the words
 * improve. The state and page ids are what the pick writes, so they are what the tag names,
 * in the shape the state picker used before the core's options replaced it.
 */
private fun optionTag(
    tag: String,
    kind: ActionFieldKind,
    option: ValueOption,
): String =
    when (kind) {
        ActionFieldKind.RememberedValue -> {
            "$tag:state:${(option.value as? Value.Str)?.v ?: option.label}"
        }

        ActionFieldKind.Page -> {
            "$tag:page:${(option.value as? Value.Ref)?.id ?: option.label}"
        }

        else -> {
            "$tag:option:${option.label}"
        }
    }

/**
 * Dialogs and sheets, linked to this handler in plain words.
 *
 * ### What the core decides and what this draws
 *
 * Which nodes are windows, whether each is already linked to a remembered on/off value,
 * and the exact step that shows, dismisses or toggles one are the core's answers
 * (`windowChoices`, `windowActionChoices`); no component type or action id is named here.
 * This section only draws them: a linked window offers its three actions as chips that
 * append one ordinary step to the chosen handler, and an unlinked one offers the single
 * link action, whose planned commands (declare the value, bind the guard, wire dismissal)
 * dispatch as one transaction — one tap, one undo. A window the core cannot link from
 * here says why instead of offering a button that would fail.
 */
@Composable
private fun WindowSection(
    session: EditorSession,
    document: UiDocument,
    node: Node,
    event: EventKey,
    onFailure: (String) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    val windows: List<WindowChoice> =
        remember(document, session.schema) { windowChoices(document, session.schema) }
    val actions: List<WindowActionChoice> =
        remember(document, session.schema) { windowActionChoices(document, session.schema) }

    Text(
        text = "Dialogs and sheets",
        style = MaterialTheme.typography.labelLarge,
        color = theme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp),
    )
    if (windows.isEmpty()) {
        Text(
            text =
                "None in this app yet. Add a dialog or sheet from the palette, " +
                    "then link it here so this can show it.",
            style = MaterialTheme.typography.bodySmall,
            color = theme.onSurfaceVariant,
            modifier = Modifier.testTag("window-none"),
        )
        return
    }
    windows.forEach { window ->
        ListItem(
            headlineContent = { Text(window.label) },
            supportingContent = { Text(windowStatusLabel(window)) },
            leadingContent = {
                Icon(Icons.Filled.WebAsset, contentDescription = null, tint = theme.primary)
            },
            modifier = Modifier.testTag("window:${window.node.value}"),
        )
        val mine: List<WindowActionChoice> = actions.filter { it.window.node == window.node }
        if (window.linked && mine.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
            ) {
                mine.forEach { choice ->
                    AssistChip(
                        onClick = {
                            val at = node.events[event]?.steps?.size ?: 0
                            dispatch(
                                session,
                                Command.InsertStep(node.id, event, emptyList(), at, choice.step),
                                choice.label,
                            ) { onFailure(it) }
                        },
                        label = { Text(choice.action.name.replace("Toggle", "Show or dismiss")) },
                        modifier =
                            Modifier.testTag(
                                "window-action:${window.node.value}:${choice.action.name}",
                            ),
                    )
                }
            }
        } else if (!window.linked) {
            val plan: List<Command> = bindWindowCommands(document, session.schema, window)
            if (plan.isEmpty()) {
                Text(
                    text = "It cannot be linked from here yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
                )
            } else {
                FilledTonalButton(
                    onClick = {
                        val result = session.dispatchAll(plan, "Link ${window.label}")
                        if (result is CommandResult.Rejected) {
                            onFailure(result.reasons.joinToString("; ") { it.message })
                        }
                    },
                    modifier =
                        Modifier
                            .padding(start = 16.dp, bottom = 4.dp)
                            .testTag("window-link:${window.node.value}"),
                ) {
                    Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Link it")
                }
            }
        }
    }
}

/**
 * The quick links: ready-made actions in plain words, above the steps they add to.
 *
 * ### Why this sits above the rows and not inside a slot
 *
 * A slot's `+` is where a step goes, and its picker names actions the way the engine does.
 * A recipe answers a different question — "what should happen when this is tapped?" — so it
 * is offered once, for the chosen event, and appends its step at the end of the handler.
 * The rows below remain the truth about order: the added step can be moved, wrapped or
 * removed there like any other, and its arguments edited in the section under them.
 *
 * ### The draft is the pane's, the step is the engine's
 *
 * Heading, message, page and value are held here while a person fills them in, and nothing
 * is written until Add. `buildRecipeStep` turns the draft into an ordinary step or says in
 * plain words what is missing; a ready step goes through [onAdd], which is the same
 * `Command.InsertStep` dispatch the slot picker uses. There is no recipe mutation path.
 */
@Composable
private fun RecipeSection(
    owner: NodeId,
    recipes: List<ActionRecipe>,
    event: EventKey,
    pages: List<Page>,
    states: List<StateDecl>,
    onAdd: (ActionStep, String) -> Unit,
) {
    if (recipes.isEmpty()) return
    val theme = MaterialTheme.colorScheme
    var draft by remember(owner, event) { mutableStateOf<RecipeDraft?>(null) }
    var problem by remember(owner, event) { mutableStateOf<String?>(null) }
    var open by remember(owner, event) { mutableStateOf(false) }

    TextButton(
        onClick = { open = !open },
        modifier = Modifier.padding(top = 8.dp).testTag("action-recipes-toggle"),
    ) {
        Text(if (open) "Hide quick links" else "Quick links: dialog, page, value…")
    }
    if (!open) return
    Text(
        text = "When ${recipeEventLabel(event.value)}, it can:",
        style = MaterialTheme.typography.bodySmall,
        color = theme.onSurfaceVariant,
    )

    recipes.forEach { recipe ->
        val selected = draft?.kind == recipe.kind
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(if (selected) theme.secondaryContainer else theme.surface)
                    .clickable {
                        problem = null
                        val current = draft ?: RecipeDraft(recipe.kind)
                        val eligible = recipeStates(recipe.kind, states).map { it.id }
                        draft =
                            current.copy(
                                kind = recipe.kind,
                                state = current.state?.takeIf { it in eligible },
                            )
                    }.padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("action-recipe:${recipe.kind.name}"),
        ) {
            Text(recipe.title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodySmall,
                color = theme.onSurfaceVariant,
            )
        }
    }

    val current = draft ?: return
    RecipeFields(
        draft = current,
        pages = pages,
        states = states,
        onDraft = {
            draft = it
            problem = null
        },
    )
    problem?.let { message ->
        Text(
            text = message,
            color = theme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.testTag("action-recipe-error").padding(top = 4.dp),
        )
    }
    TextButton(
        onClick = {
            when (val result = buildRecipeStep(current, pages, states)) {
                is RecipeResult.Ready -> {
                    problem = null
                    onAdd(result.step, result.summary)
                }

                is RecipeResult.Invalid -> {
                    problem = result.message
                }
            }
        },
        modifier = Modifier.testTag("action-recipe-add"),
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Text("Add this action")
    }
}

/**
 * The fields one recipe asks for, and only those.
 *
 * A dialog asks for its heading and message here, before the step exists, so the words are
 * written once in plain sight rather than hunted for in the arguments afterwards — where
 * they remain editable, since the step they land in is an ordinary one.
 */
@Composable
private fun RecipeFields(
    draft: RecipeDraft,
    pages: List<Page>,
    states: List<StateDecl>,
    onDraft: (RecipeDraft) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    when (draft.kind) {
        RecipeKind.ShowDialog, RecipeKind.ShowBottomSheet -> {
            RecipeTextField(
                tag = "action-recipe-title",
                label = "Heading",
                value = draft.title,
                onValue = { onDraft(draft.copy(title = it)) },
            )
            RecipeTextField(
                tag = "action-recipe-message",
                label = "Message",
                value = draft.message,
                onValue = { onDraft(draft.copy(message = it)) },
            )
        }

        RecipeKind.ShowMessage -> {
            RecipeTextField(
                tag = "action-recipe-message",
                label = "Message",
                value = draft.message,
                onValue = { onDraft(draft.copy(message = it)) },
            )
        }

        RecipeKind.GoToPage -> {
            if (pages.isEmpty()) {
                Text(
                    text = "This app has no pages to open yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.onSurfaceVariant,
                )
            } else {
                RecipePicker(
                    tag = "action-recipe-page",
                    label = "Page",
                    chosen = pages.firstOrNull { it.id == draft.page }?.name,
                    options =
                        pages.map { page ->
                            val suffix = if (page.params.any { it.required }) " (needs extra info)" else ""
                            page.id.value to page.name + suffix
                        },
                    onPick = { id -> onDraft(draft.copy(page = pages.first { it.id.value == id }.id)) },
                )
            }
        }

        RecipeKind.GoBack -> {
            Text(
                text = "Nothing else to choose: tapping goes back to the previous page.",
                style = MaterialTheme.typography.bodySmall,
                color = theme.onSurfaceVariant,
            )
        }

        RecipeKind.ChangeValue, RecipeKind.FlipOnOff -> {
            val eligible = recipeStates(draft.kind, states)
            if (eligible.isEmpty()) {
                Text(
                    text =
                        if (draft.kind == RecipeKind.FlipOnOff) {
                            "This page remembers no on/off values yet. Add one under " +
                                "\"Values this page remembers\", then come back."
                        } else {
                            "This page remembers no values that can be changed yet. Add one under " +
                                "\"Values this page remembers\", then come back."
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.onSurfaceVariant,
                    modifier = Modifier.testTag("action-recipe-no-values"),
                )
            } else {
                RecipePicker(
                    tag = "action-recipe-state",
                    label = "Value",
                    chosen = eligible.firstOrNull { it.id == draft.state }?.name,
                    options = eligible.map { it.id.value to it.name },
                    onPick = { id -> onDraft(draft.copy(state = eligible.first { it.id.value == id }.id)) },
                )
                if (draft.kind == RecipeKind.ChangeValue) {
                    val chosen = eligible.firstOrNull { it.id == draft.state }
                    if (chosen != null) {
                        Text(
                            text = recipeValueHint(chosen),
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.onSurfaceVariant,
                        )
                        if (chosen.type == TypeRef.Bool) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("on", "off").forEach { word ->
                                    FilterChip(
                                        selected = draft.valueText == word,
                                        onClick = { onDraft(draft.copy(valueText = word)) },
                                        label = { Text(word.replaceFirstChar { it.uppercase() }) },
                                        modifier = Modifier.testTag("action-recipe-value:$word"),
                                    )
                                }
                            }
                        } else {
                            RecipeTextField(
                                tag = "action-recipe-value",
                                label = "New value",
                                value = draft.valueText,
                                onValue = { onDraft(draft.copy(valueText = it)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One plain-words field of a recipe draft, held locally until Add. */
@Composable
private fun RecipeTextField(
    tag: String,
    label: String,
    value: String,
    onValue: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}

/**
 * One choice among named things — a page, a value — picked from a list, never typed.
 *
 * The options carry their ids beside their names because two pages or values may share a
 * name a person chose; the name is what is read, the id is what the step will name.
 */
@Composable
private fun RecipePicker(
    tag: String,
    label: String,
    chosen: String?,
    options: List<Pair<String, String>>,
    onPick: (String) -> Unit,
) {
    val theme = MaterialTheme.colorScheme
    var open by remember(tag) { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        TextButton(onClick = { open = true }, modifier = Modifier.weight(1f).testTag(tag)) {
            Text(
                text = "$label: ${chosen ?: "choose one"}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (chosen == null) theme.error else theme.onSurface,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        open = false
                        onPick(id)
                    },
                    modifier = Modifier.testTag("$tag:$id"),
                )
            }
        }
    }
}

/** Runs one step command and reports a refusal under the rows instead of swallowing it. */
private fun dispatch(
    session: EditorSession,
    command: Command,
    label: String,
    onFailure: (String) -> Unit,
) {
    when (val result = session.dispatch(command, label)) {
        is CommandResult.Ok -> Unit
        is CommandResult.Rejected -> onFailure(result.reasons.joinToString("; ") { it.message })
    }
}
