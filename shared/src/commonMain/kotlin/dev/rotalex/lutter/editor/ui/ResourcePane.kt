package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.editor.EditorSelection
import dev.rotalex.lutter.editor.EditorSession
import dev.rotalex.lutter.editor.ThemeResourceEditing
import dev.rotalex.lutter.model.doc.PluralCategory
import dev.rotalex.lutter.model.doc.Qualifier
import dev.rotalex.lutter.model.doc.ResourceDecl
import dev.rotalex.lutter.model.doc.ResourceKind
import dev.rotalex.lutter.model.doc.ResourceSource
import dev.rotalex.lutter.model.doc.ResourceVariant
import dev.rotalex.lutter.model.ids.ResourceId
import dev.rotalex.lutter.ui.OverflowMenuButton
import dev.rotalex.lutter.ui.SectionHeader

/**
 * Idea 5: the resource declaration editor.
 *
 * Qualifiers are a predicate, not a priority list, so variant order is the
 * canonical declaration order and reorder is not offered. Embedded bytes
 * are shown read-only (hash and size); importing bytes needs a platform
 * file-picker decision and is not faked here.
 */
@Composable
internal fun ResourcePane(
    session: EditorSession,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val state by session.controller.state.collectAsState()
    val document = state.document
    var query by remember { mutableStateOf("") }
    var kindFilter by remember { mutableStateOf<ResourceKind?>(null) }
    var editingId by remember { mutableStateOf<ResourceId?>(null) }
    val editing: ResourceDecl? = editingId?.let { document.resources[it] }
    val visible =
        document.resources.values
            .filter { kindFilter == null || it.kind == kindFilter }
            .filter {
                query.isBlank() || it.name.contains(query, ignoreCase = true) ||
                    it.id.value.contains(query, ignoreCase = true)
            }.sortedBy { it.name }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .testTag("resource-pane"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionHeader(title = "Resources") {}
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search by name or id") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("resource-search"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(
                selected = kindFilter == null,
                onClick = { kindFilter = null },
                label = { Text("All") },
                modifier = Modifier.testTag("resource-kind-all"),
            )
            ResourceKind.entries.forEach { kind ->
                FilterChip(
                    selected = kindFilter == kind,
                    onClick = { kindFilter = kind },
                    label = { Text(kind.name) },
                    modifier = Modifier.testTag("resource-kind-${kind.name}"),
                )
            }
        }
        if (visible.isEmpty()) Text("No resources match.")
        visible.forEach { resource ->
            val referrers = ThemeResourceEditing.resourceReferrers(document, resource)
            ListItem(
                headlineContent = { Text(resource.name) },
                supportingContent = {
                    Text(
                        buildString {
                            append("${resource.kind.name} · ${resource.id.value} · ")
                            append(
                                if (referrers.isEmpty()) {
                                    "unreferenced"
                                } else {
                                    "${referrers.size} reference(s)"
                                },
                            )
                            if (!ThemeResourceEditing.kindIsEndToEnd(resource.kind)) {
                                append(" · modeled, not rendered end to end yet")
                            }
                        },
                    )
                },
                trailingContent = {
                    OverflowMenuButton(
                        tag = "resource-actions-${resource.id.value}",
                        description = "Actions for ${resource.name}",
                    ) { close ->
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            enabled = enabled,
                            onClick = {
                                close()
                                editingId = resource.id
                            },
                            modifier = Modifier.testTag("resource-edit-${resource.id.value}"),
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            enabled = enabled && referrers.isEmpty(),
                            onClick = {
                                close()
                                session.removeResource(resource.id)
                            },
                            modifier = Modifier.testTag("resource-delete-${resource.id.value}"),
                        )
                    }
                },
                modifier =
                    Modifier
                        .clickable(enabled = enabled) { editingId = resource.id }
                        .testTag("resource-row-${resource.id.value}"),
            )
            if (referrers.isNotEmpty()) {
                Text(
                    "Delete blocked: ${referrers.size} node(s) reference ${resource.id.value}.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("resource-delete-blocked-${resource.id.value}"),
                )
                referrers.sortedBy { it.value }.forEach { nodeId ->
                    TextButton(
                        onClick = { session.select(EditorSelection.Node(nodeId)) },
                        enabled = enabled,
                        modifier = Modifier.testTag("resource-usage-${resource.id.value}-${nodeId.value}"),
                    ) { Text("Used by ${nodeId.value} — select") }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    var index = document.resources.size + 1
                    while (ResourceId("resource_$index") in document.resources) index++
                    val decl =
                        ResourceDecl(
                            id = ResourceId("resource_$index"),
                            name = "Resource $index",
                            kind = ResourceKind.String,
                            variants =
                                listOf(
                                    ResourceVariant(emptySet(), ResourceSource.Text("")),
                                ),
                        )
                    session.putResource(decl)
                    editingId = decl.id
                },
                enabled = enabled,
                modifier = Modifier.testTag("resource-create"),
            ) { Text("New string") }
            OutlinedButton(
                onClick = {
                    var index = document.resources.size + 1
                    while (ResourceId("plural_$index") in document.resources) index++
                    val decl =
                        ResourceDecl(
                            id = ResourceId("plural_$index"),
                            name = "Plural $index",
                            kind = ResourceKind.Plural,
                            variants =
                                listOf(
                                    ResourceVariant(
                                        emptySet(),
                                        ResourceSource.Text(""),
                                        mapOf(PluralCategory.Other to ""),
                                    ),
                                ),
                        )
                    session.putResource(decl)
                    editingId = decl.id
                },
                enabled = enabled,
                modifier = Modifier.testTag("resource-create-plural"),
            ) { Text("New plural") }
        }
        if (editing != null) {
            ResourceEditor(session, editing, enabled)
        }
    }
}

@Composable
private fun ResourceEditor(
    session: EditorSession,
    resource: ResourceDecl,
    enabled: Boolean,
) {
    var name by remember(resource.id, resource.name) { mutableStateOf(resource.name) }
    var locale by remember(resource.id) { mutableStateOf("") }
    var text by remember(resource.id) { mutableStateOf("") }
    val error = ThemeResourceEditing.resourceError(resource.copy(name = name))

    SectionHeader(title = "Editing ${resource.name} (${resource.id.value})") {}
    Text("Renaming changes the label only; the id references use never changes.")
    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Name") },
        singleLine = true,
        enabled = enabled,
        isError = name.isBlank(),
        modifier = Modifier.fillMaxWidth().testTag("resource-name"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { session.putResource(resource.copy(name = name.trim())) },
            enabled = enabled && name.isNotBlank() && name.trim() != resource.name,
            modifier = Modifier.testTag("resource-rename"),
        ) { Text("Rename") }
        OutlinedButton(
            onClick = {
                val document = session.document
                var index = 2
                while (ResourceId("${resource.id.value}_$index") in document.resources) index++
                session.putResource(
                    resource.copy(
                        id = ResourceId("${resource.id.value}_$index"),
                        name = "${resource.name} copy",
                    ),
                )
            },
            enabled = enabled,
            modifier = Modifier.testTag("resource-duplicate"),
        ) { Text("Duplicate") }
    }

    SectionHeader(title = "Variants") {}
    resource.variants.forEachIndexed { index, variant ->
        VariantRow(session, resource, index, variant, enabled)
    }
    if (error != null) {
        Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("resource-error"))
    }

    if (resource.kind == ResourceKind.String || resource.kind == ResourceKind.Plural) {
        SectionHeader(title = "Add locale variant") {}
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = locale,
                onValueChange = { locale = it },
                label = { Text("Locale (BCP-47)") },
                singleLine = true,
                enabled = enabled,
                isError = locale.isNotBlank() && ThemeResourceEditing.localeError(locale) != null,
                supportingText = {
                    ThemeResourceEditing.localeError(locale)?.let {
                        if (locale.isNotBlank()) Text(it)
                    }
                },
                modifier = Modifier.weight(1f).testTag("resource-locale"),
            )
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(if (resource.kind == ResourceKind.Plural) "Other form" else "Text") },
                singleLine = true,
                enabled = enabled,
                modifier = Modifier.weight(1f).testTag("resource-variant-text"),
            )
            Button(
                onClick = {
                    val variant =
                        ResourceVariant(
                            qualifiers = setOf(Qualifier.Locale(locale.trim())),
                            source = ResourceSource.Text(text),
                            plurals =
                                if (resource.kind == ResourceKind.Plural) {
                                    mapOf(PluralCategory.Other to text)
                                } else {
                                    emptyMap()
                                },
                        )
                    session.putResource(resource.copy(variants = resource.variants + variant))
                    locale = ""
                    text = ""
                },
                enabled =
                    enabled && ThemeResourceEditing.localeError(locale) == null &&
                        resource.variants.none { variant ->
                            variant.qualifiers.any {
                                it is Qualifier.Locale && it.tag.equals(locale.trim(), ignoreCase = true)
                            }
                        },
                modifier = Modifier.testTag("resource-variant-add"),
            ) { Text("Add") }
        }
        val duplicateLocale =
            locale.isNotBlank() &&
                resource.variants.any { variant ->
                    variant.qualifiers.any {
                        it is Qualifier.Locale && it.tag.equals(locale.trim(), ignoreCase = true)
                    }
                }
        if (duplicateLocale) {
            Text(
                "Duplicate locale variant",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("resource-locale-duplicate"),
            )
        }
    }
}

@Composable
private fun VariantRow(
    session: EditorSession,
    resource: ResourceDecl,
    index: Int,
    variant: ResourceVariant,
    enabled: Boolean,
) {
    val qualifierText =
        if (variant.qualifiers.isEmpty()) {
            "default"
        } else {
            variant.qualifiers.joinToString(", ") { qualifier ->
                when (qualifier) {
                    is Qualifier.Locale -> "locale ${qualifier.tag}"
                    is Qualifier.Density -> "${qualifier.dpi} dpi"
                    is Qualifier.Theme -> "theme ${qualifier.variant}"
                }
            }
        }
    var draft by remember(resource.id, index, variant) {
        mutableStateOf(
            when (val source = variant.source) {
                is ResourceSource.Text -> source.value
                is ResourceSource.Bundled -> source.path
                is ResourceSource.Remote -> source.url
                is ResourceSource.Embedded -> ""
            },
        )
    }
    Column(Modifier.fillMaxWidth().testTag("resource-variant-$index")) {
        Text("Variant: $qualifierText", style = MaterialTheme.typography.titleSmall)
        when (val source = variant.source) {
            is ResourceSource.Embedded -> {
                Text(
                    "Embedded, read-only here: hash ${source.hash}, ${source.data.length} base64 chars. " +
                        "Importing bytes is a later file-picker decision.",
                    modifier = Modifier.testTag("resource-variant-embedded-$index"),
                )
            }

            else -> {
                val sourceError =
                    when (source) {
                        is ResourceSource.Bundled -> ThemeResourceEditing.bundledPathError(draft)
                        is ResourceSource.Remote -> ThemeResourceEditing.remoteUrlError(draft)
                        else -> null
                    }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = {
                        Text(
                            when (source) {
                                is ResourceSource.Text -> "Text"
                                is ResourceSource.Bundled -> "Bundled path (relative, contained)"
                                is ResourceSource.Remote -> "Remote URL (http/https)"
                                is ResourceSource.Embedded -> "Embedded"
                            },
                        )
                    },
                    singleLine = resource.kind != ResourceKind.String,
                    enabled = enabled,
                    isError = sourceError != null,
                    supportingText = { sourceError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth().testTag("resource-variant-source-$index"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val nextSource =
                                when (source) {
                                    is ResourceSource.Text -> ResourceSource.Text(draft)
                                    is ResourceSource.Bundled -> ResourceSource.Bundled(draft.trim())
                                    is ResourceSource.Remote -> ResourceSource.Remote(draft.trim())
                                    is ResourceSource.Embedded -> source
                                }
                            val variants = resource.variants.toMutableList()
                            variants[index] = variant.copy(source = nextSource)
                            session.putResource(resource.copy(variants = variants))
                        },
                        enabled = enabled && sourceError == null,
                        modifier = Modifier.testTag("resource-variant-apply-$index"),
                    ) { Text("Apply") }
                    if (resource.variants.size > 1) {
                        TextButton(
                            onClick = {
                                session.putResource(
                                    resource.copy(
                                        variants = resource.variants.filterIndexed { i, _ -> i != index },
                                    ),
                                )
                            },
                            enabled = enabled,
                            modifier = Modifier.testTag("resource-variant-remove-$index"),
                        ) { Text("Remove variant") }
                    }
                }
            }
        }
        if (resource.kind == ResourceKind.Plural) {
            PluralCategory.entries.forEach { category ->
                var form by remember(resource.id, index, category, variant.plurals[category]) {
                    mutableStateOf(variant.plurals[category] ?: "")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = form,
                        onValueChange = { form = it },
                        label = { Text(category.name.lowercase()) },
                        singleLine = true,
                        enabled = enabled,
                        isError = category == PluralCategory.Other && form.isBlank(),
                        supportingText = {
                            if (category == PluralCategory.Other && form.isBlank()) {
                                Text("Plural variant needs an 'other' form")
                            }
                        },
                        modifier =
                            Modifier
                                .weight(1f)
                                .testTag("resource-plural-$index-${category.name}"),
                    )
                    Button(
                        onClick = {
                            val variants = resource.variants.toMutableList()
                            variants[index] =
                                variant.copy(
                                    plurals = variant.plurals + (category to form),
                                )
                            session.putResource(resource.copy(variants = variants))
                        },
                        enabled = enabled && !(category == PluralCategory.Other && form.isBlank()),
                        modifier = Modifier.testTag("resource-plural-apply-$index-${category.name}"),
                    ) { Text("Apply") }
                }
            }
        }
        if (!ThemeResourceEditing.kindIsEndToEnd(resource.kind)) {
            Text(
                "Preview: no runtime preview for ${resource.kind.name} yet; declaration only.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("resource-variant-preview-$index"),
            )
        }
    }
}
