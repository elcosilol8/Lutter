package dev.rotalex.lutter.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.editor.EditorSession
import dev.rotalex.lutter.editor.ThemeResourceEditing
import dev.rotalex.lutter.model.doc.ColorRole
import dev.rotalex.lutter.model.doc.ColorSpec
import dev.rotalex.lutter.model.doc.ThemeDecl
import dev.rotalex.lutter.model.doc.TokenName
import dev.rotalex.lutter.model.ids.ThemeId
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.ui.OverflowMenuButton
import dev.rotalex.lutter.ui.SectionHeader

/**
 * Idea 4: the theme and token editor.
 *
 * One primary action per surface, destructive acts in overflow-free explicit
 * rows with their blocking reason visible, and every commit is one undo
 * step through the session. Unset roles show as inherited; unknown roles
 * already in the document stay visible and editable, never dropped.
 */
@Composable
internal fun ThemePane(
    session: EditorSession,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val state by session.controller.state.collectAsState()
    val document = state.document
    var editingId by remember { mutableStateOf<ThemeId?>(null) }
    var darkPreview by remember { mutableStateOf(false) }
    val editing: ThemeDecl? =
        editingId?.let { document.themes[it] }
            ?: document.theme?.let { document.themes[it] }
            ?: document.themes.values.firstOrNull()

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .testTag("theme-pane"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionHeader(title = "Themes") {}
        if (document.themes.isEmpty()) {
            Text("No themes yet. Create one to edit colour roles and tokens.")
        }
        document.themes.values.sortedBy { it.name }.forEach { theme ->
            val selected = document.theme == theme.id
            ListItem(
                headlineContent = { Text(theme.name) },
                supportingContent = {
                    Text(
                        when {
                            selected -> {
                                "Selected for this document"
                            }

                            document.theme == null && document.themes.size == 1 -> {
                                "Selected implicitly (only theme)"
                            }

                            else -> {
                                "Not selected"
                            }
                        },
                    )
                },
                trailingContent = {
                    OverflowMenuButton(
                        tag = "theme-actions-${theme.id.value}",
                        description = "Actions for ${theme.name}",
                    ) { close ->
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            enabled = enabled,
                            onClick = {
                                close()
                                editingId = theme.id
                            },
                            modifier = Modifier.testTag("theme-edit-${theme.id.value}"),
                        )
                        DropdownMenuItem(
                            text = { Text("Select for this document") },
                            enabled = enabled && !selected,
                            onClick = {
                                close()
                                session.selectTheme(theme.id)
                            },
                            modifier = Modifier.testTag("theme-select-${theme.id.value}"),
                        )
                    }
                },
                modifier =
                    Modifier
                        .clickable(enabled = enabled) { editingId = theme.id }
                        .testTag("theme-row-${theme.id.value}"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    var index = document.themes.size + 1
                    while (ThemeId("theme_$index") in document.themes) index++
                    val theme = ThemeDecl(ThemeId("theme_$index"), "Theme $index")
                    session.putTheme(theme)
                    editingId = theme.id
                },
                enabled = enabled,
                modifier = Modifier.testTag("theme-create"),
            ) { Text("New theme") }
            OutlinedButton(
                onClick = { session.selectTheme(null) },
                enabled = enabled && document.theme != null,
                modifier = Modifier.testTag("theme-select-none"),
            ) { Text("Select none") }
        }
        if (document.theme == null && document.themes.size > 1) {
            Text(
                "No theme is selected: custom tokens report token.unknown until one is.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("theme-none-warning"),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark preview", Modifier.weight(1f))
            Switch(
                checked = darkPreview,
                onCheckedChange = { darkPreview = it },
                modifier = Modifier.testTag("theme-dark-preview"),
            )
        }
        if (editing != null) {
            ThemeEditor(session, editing, darkPreview, enabled)
        }
    }
}

@Composable
private fun ThemeEditor(
    session: EditorSession,
    theme: ThemeDecl,
    darkPreview: Boolean,
    enabled: Boolean,
) {
    var name by remember(theme.id, theme.name) { mutableStateOf(theme.name) }
    var seedText by remember(theme.id) { mutableStateOf("#FF6750A4") }
    var confirmSeed by remember(theme.id) { mutableStateOf<Int?>(null) }
    val document = session.document
    val deleteBlocked = document.theme == theme.id

    SectionHeader(title = "Editing ${theme.name}") {}
    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Theme name") },
        singleLine = true,
        enabled = enabled,
        isError = name.isBlank(),
        supportingText = { if (name.isBlank()) Text("Name must not be blank") },
        modifier = Modifier.fillMaxWidth().testTag("theme-name"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { session.putTheme(theme.copy(name = name.trim())) },
            enabled = enabled && name.isNotBlank() && name.trim() != theme.name,
            modifier = Modifier.testTag("theme-rename"),
        ) { Text("Rename") }
        OutlinedButton(
            onClick = {
                var index = 2
                while (ThemeId("${theme.id.value}_$index") in document.themes) index++
                session.putTheme(
                    theme.copy(id = ThemeId("${theme.id.value}_$index"), name = "${theme.name} copy"),
                )
            },
            enabled = enabled,
            modifier = Modifier.testTag("theme-duplicate"),
        ) { Text("Duplicate") }
        TextButton(
            onClick = { session.removeTheme(theme.id) },
            enabled = enabled && !deleteBlocked,
            modifier = Modifier.testTag("theme-delete"),
        ) { Text("Delete") }
    }
    if (deleteBlocked) {
        Text(
            "Cannot delete the selected theme. Select another theme or none first.",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("theme-delete-blocked"),
        )
    }

    SectionHeader(title = "Seed colour") {}
    Text("Own tonal derivation, not Material Color Utilities (no HCT). Same seed, same roles.")
    OutlinedTextField(
        value = seedText,
        onValueChange = { seedText = it },
        label = { Text("Seed hex") },
        singleLine = true,
        enabled = enabled,
        isError = ThemeResourceEditing.parseHex(seedText) == null,
        supportingText = {
            if (ThemeResourceEditing.parseHex(seedText) == null) Text("Use #RRGGBB or #AARRGGBB")
        },
        modifier = Modifier.fillMaxWidth().testTag("theme-seed"),
    )
    Button(
        onClick = {
            val seed = ThemeResourceEditing.parseHex(seedText) ?: return@Button
            val differing = ThemeResourceEditing.seedDifferenceCount(theme, seed)
            if (theme.colors.isNotEmpty() && differing > 0) {
                confirmSeed = differing
            } else {
                session.putTheme(theme.copy(colors = ThemeResourceEditing.seedRoles(seed)))
            }
        },
        enabled = enabled && ThemeResourceEditing.parseHex(seedText) != null,
        modifier = Modifier.testTag("theme-seed-apply"),
    ) { Text("Generate roles from seed") }
    confirmSeed?.let { differing ->
        AlertDialog(
            onDismissRequest = { confirmSeed = null },
            title = { Text("Overwrite colour roles?") },
            text = { Text("$differing roles differ from the generated set and will be replaced.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val seed = ThemeResourceEditing.parseHex(seedText)
                        if (seed != null) {
                            session.putTheme(theme.copy(colors = ThemeResourceEditing.seedRoles(seed)))
                        }
                        confirmSeed = null
                    },
                    modifier = Modifier.testTag("theme-seed-confirm"),
                ) { Text("Overwrite") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSeed = null }) { Text("Cancel") }
            },
        )
    }

    SectionHeader(title = "Colour roles") {}
    val unknownRoles =
        theme.colors.keys
            .map { it.value }
            .filter { it !in ThemeResourceEditing.COLOR_ROLES }
    ThemeResourceEditing.COLOR_ROLES.forEach { role ->
        ColorRoleRow(session, theme, role, darkPreview, enabled, unknown = false)
    }
    unknownRoles.sorted().forEach { role ->
        ColorRoleRow(session, theme, role, darkPreview, enabled, unknown = true)
    }

    SectionHeader(title = "Contrast warnings") {}
    var anyWarning = false
    ThemeResourceEditing.CONTRAST_PAIRS.forEach { (foreground, background) ->
        val fg = resolved(theme, foreground, darkPreview)
        val bg = resolved(theme, background, darkPreview)
        if (fg != null && bg != null) {
            val ratio = ThemeResourceEditing.contrastRatio(fg, bg)
            if (ratio < 4.5) {
                anyWarning = true
                Text(
                    "$foreground on $background: ${formatRatio(ratio)}:1 (below 4.5:1)",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("contrast-$foreground-$background"),
                )
            }
        }
    }
    if (!anyWarning) Text("No contrast warnings for declared pairs.")

    TokenRows(session, theme, enabled)
}

private fun resolved(
    theme: ThemeDecl,
    role: String,
    dark: Boolean,
): ColorArgb? {
    val spec = theme.colors[ColorRole(role)] ?: return null
    return if (dark) spec.dark ?: spec.light else spec.light
}

private fun formatRatio(ratio: Double): String {
    val scaled = (ratio * 100).toInt()
    return "${scaled / 100}.${(scaled % 100).toString().padStart(2, '0')}"
}

@Composable
private fun ColorRoleRow(
    session: EditorSession,
    theme: ThemeDecl,
    role: String,
    darkPreview: Boolean,
    enabled: Boolean,
    unknown: Boolean,
) {
    val spec = theme.colors[ColorRole(role)]
    var lightText by remember(theme.id, role, spec?.light) {
        mutableStateOf(spec?.light?.toHexString() ?: "")
    }
    var darkText by remember(theme.id, role, spec?.dark) {
        mutableStateOf(spec?.dark?.toHexString() ?: "")
    }
    val shown = if (darkPreview) spec?.dark ?: spec?.light else spec?.light
    Column(Modifier.fillMaxWidth().testTag("role-$role")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).background(
                    shown?.let { Color(it.argb) } ?: MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(4.dp),
                ),
            )
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(role)
                Text(
                    when {
                        unknown -> "Unknown role: token.unknown, kept and editable"
                        spec == null -> "Inherited from Material 3 base"
                        else -> "Light ${spec.light} · Dark ${spec.dark ?: "same as light"}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (spec != null) {
                TextButton(
                    onClick = {
                        session.putTheme(theme.copy(colors = theme.colors - ColorRole(role)))
                    },
                    enabled = enabled,
                    modifier = Modifier.testTag("role-clear-$role"),
                ) { Text("Clear") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = lightText,
                onValueChange = { lightText = it },
                label = { Text("Light") },
                singleLine = true,
                enabled = enabled,
                isError = lightText.isNotBlank() && ThemeResourceEditing.parseHex(lightText) == null,
                modifier = Modifier.weight(1f).testTag("role-light-$role"),
            )
            OutlinedTextField(
                value = darkText,
                onValueChange = { darkText = it },
                label = { Text("Dark (optional)") },
                singleLine = true,
                enabled = enabled,
                isError = darkText.isNotBlank() && ThemeResourceEditing.parseHex(darkText) == null,
                modifier = Modifier.weight(1f).testTag("role-dark-$role"),
            )
            Button(
                onClick = {
                    val light = ThemeResourceEditing.parseHex(lightText) ?: return@Button
                    val dark = if (darkText.isBlank()) null else ThemeResourceEditing.parseHex(darkText)
                    if (darkText.isNotBlank() && dark == null) return@Button
                    session.putTheme(
                        theme.copy(colors = theme.colors + (ColorRole(role) to ColorSpec(light, dark))),
                    )
                },
                enabled =
                    enabled && ThemeResourceEditing.parseHex(lightText) != null &&
                        (darkText.isBlank() || ThemeResourceEditing.parseHex(darkText) != null),
                modifier = Modifier.testTag("role-apply-$role"),
            ) { Text("Apply") }
        }
    }
}

@Composable
private fun TokenRows(
    session: EditorSession,
    theme: ThemeDecl,
    enabled: Boolean,
) {
    var dimensionName by remember(theme.id) { mutableStateOf("") }
    var dimensionValue by remember(theme.id) { mutableStateOf("") }
    var customName by remember(theme.id) { mutableStateOf("") }
    var customValue by remember(theme.id) { mutableStateOf("") }
    val document = session.document

    SectionHeader(title = "Dimensions (dp)") {}
    theme.dimensions.entries.sortedBy { it.key.value }.forEach { (name, value) ->
        TokenRow(
            label = name.value,
            value = "${value.v} dp",
            referrers = ThemeResourceEditing.tokenReferrers(document, name.value).size,
            enabled = enabled,
            onRemove = { session.putTheme(theme.copy(dimensions = theme.dimensions - name)) },
            tag = "dimension-${name.value}",
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = dimensionName,
            onValueChange = { dimensionName = it },
            label = { Text("Name") },
            singleLine = true,
            enabled = enabled,
            isError = dimensionName.isNotBlank() && TokenName(dimensionName.trim()) in theme.dimensions,
            supportingText = {
                if (dimensionName.isNotBlank() && TokenName(dimensionName.trim()) in theme.dimensions) {
                    Text("Duplicate name")
                }
            },
            modifier = Modifier.weight(1f).testTag("dimension-name"),
        )
        OutlinedTextField(
            value = dimensionValue,
            onValueChange = { dimensionValue = it },
            label = { Text("dp") },
            singleLine = true,
            enabled = enabled,
            isError = dimensionValue.isNotBlank() && dimensionValue.toFloatOrNull() == null,
            modifier = Modifier.weight(1f).testTag("dimension-value"),
        )
        Button(
            onClick = {
                val parsed = dimensionValue.toFloatOrNull() ?: return@Button
                session.putTheme(
                    theme.copy(
                        dimensions = theme.dimensions + (TokenName(dimensionName.trim()) to Value.Dp(parsed)),
                    ),
                )
                dimensionName = ""
                dimensionValue = ""
            },
            enabled =
                enabled && dimensionName.isNotBlank() &&
                    TokenName(dimensionName.trim()) !in theme.dimensions &&
                    dimensionValue.toFloatOrNull() != null,
            modifier = Modifier.testTag("dimension-add"),
        ) { Text("Add") }
    }

    SectionHeader(title = "Custom tokens") {}
    theme.custom.entries.sortedBy { it.key.value }.forEach { (name, value) ->
        TokenRow(
            label = name.value,
            value = value.toString(),
            referrers = ThemeResourceEditing.tokenReferrers(document, name.value).size,
            enabled = enabled,
            onRemove = { session.putTheme(theme.copy(custom = theme.custom - name)) },
            tag = "custom-${name.value}",
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = customName,
            onValueChange = { customName = it },
            label = { Text("Name") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.weight(1f).testTag("custom-name"),
        )
        OutlinedTextField(
            value = customValue,
            onValueChange = { customValue = it },
            label = { Text("Text value") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.weight(1f).testTag("custom-value"),
        )
        Button(
            onClick = {
                session.putTheme(
                    theme.copy(custom = theme.custom + (TokenName(customName.trim()) to Value.Str(customValue))),
                )
                customName = ""
                customValue = ""
            },
            enabled =
                enabled && customName.isNotBlank() &&
                    TokenName(customName.trim()) !in theme.custom,
            modifier = Modifier.testTag("custom-add"),
        ) { Text("Add") }
    }
    Text(
        "Renaming a referenced token is blocked here: remove and re-add would orphan " +
            "references, so referenced rows show their count before removal.",
        style = MaterialTheme.typography.bodySmall,
    )
    if (theme.typography.isNotEmpty() || theme.shapes.isNotEmpty()) {
        SectionHeader(title = "Typography and shapes") {}
        theme.typography.keys
            .sortedBy { it.value }
            .forEach { Text("Typography: ${it.value}") }
        theme.shapes.keys
            .sortedBy { it.value }
            .forEach { Text("Shape: ${it.value}") }
        Text("Declared roles are preserved on every edit in this pane.")
    }
}

@Composable
private fun TokenRow(
    label: String,
    value: String,
    referrers: Int,
    enabled: Boolean,
    onRemove: () -> Unit,
    tag: String,
) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = {
            Text(if (referrers == 0) value else "$value · referenced by $referrers node(s)")
        },
        trailingContent = {
            TextButton(
                onClick = onRemove,
                enabled = enabled && referrers == 0,
                modifier = Modifier.testTag("$tag-remove"),
            ) { Text("Remove") }
        },
        modifier = Modifier.testTag(tag),
    )
    if (referrers > 0) {
        Text(
            "Removal blocked: $referrers node(s) reference $label.",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("$tag-blocked"),
        )
    }
}
