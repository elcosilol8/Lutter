
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Accessibility semantics emission for generated Compose code.
 *
 * Semantics roles understood by the deepening emitters and their Compose member names.
 */
public val deepSemanticsRoles: Map<String, String> =
    mapOf(
        "button" to "Button",
        "checkbox" to "Checkbox",
        "switch" to "Switch",
        "radioButton" to "RadioButton",
        "tab" to "Tab",
        "image" to "Image",
        "dropdownList" to "DropdownList",
        "valuePicker" to "ValuePicker",
        "carousel" to "Carousel",
    )

/** Live region modes understood by the deepening emitters. */
public val deepLiveRegionModes: Set<String> = setOf("Polite", "Assertive")

/**
 * Full semantics description for one generated node.
 *
 * @property role semantics role key from [deepSemanticsRoles], empty for none.
 * @property contentDescription spoken description, empty to keep the node unlabeled.
 * @property stateDescription spoken state such as on, off or a percentage.
 * @property mergeDescendants whether children merge into one accessibility node.
 * @property heading whether the node is a heading for navigation by heading.
 * @property liveRegion live region mode name, empty for none.
 * @property testTag test tag applied alongside the semantics.
 * @property paneTitle title announced when the pane appears.
 * @property customActions labels of custom accessibility actions.
 */
public data class DeepSemanticsSpec(
    val role: String = "",
    val contentDescription: String = "",
    val stateDescription: String = "",
    val mergeDescendants: Boolean = false,
    val heading: Boolean = false,
    val liveRegion: String = "",
    val testTag: String = "",
    val paneTitle: String = "",
    val customActions: List<String> = emptyList(),
) {
    /** True when the spec would emit no modifier at all. */
    val isEmpty: Boolean
        get() =
            role.isEmpty() &&
                contentDescription.isEmpty() &&
                stateDescription.isEmpty() &&
                !mergeDescendants &&
                !heading &&
                liveRegion.isEmpty() &&
                testTag.isEmpty() &&
                paneTitle.isEmpty() &&
                customActions.isEmpty()

    /** Emits the semantics modifier expression, or empty when the spec is empty. */
    public fun emitModifier(): String {
        val lines = mutableListOf<String>()
        val roleMember = deepSemanticsRoles[role]
        if (roleMember != null) lines += "role = Role.$roleMember"
        if (contentDescription.isNotEmpty()) {
            lines += "contentDescription = " + deepStringLiteral(contentDescription)
        }
        if (stateDescription.isNotEmpty()) {
            lines += "stateDescription = " + deepStringLiteral(stateDescription)
        }
        if (heading) lines += "heading()"
        if (liveRegion in deepLiveRegionModes) {
            lines += "liveRegion = LiveRegionMode.$liveRegion"
        }
        if (paneTitle.isNotEmpty()) {
            lines += "paneTitle = " + deepStringLiteral(paneTitle)
        }
        if (customActions.isNotEmpty()) {
            val actions =
                customActions.joinToString(", ") { label ->
                    "CustomAccessibilityAction(" + deepStringLiteral(label) + ") { true }"
                }
            lines += "customActions = listOf($actions)"
        }
        val parts = mutableListOf<String>()
        if (lines.isNotEmpty() || mergeDescendants) {
            val mergeArg = if (mergeDescendants) "mergeDescendants = true" else ""
            val body = lines.joinToString("\n") { "    $it" }
            parts +=
                if (body.isEmpty()) {
                    "semantics($mergeArg) { }"
                } else {
                    "semantics($mergeArg) {\n$body\n}"
                }
        }
        if (testTag.isNotEmpty()) {
            parts += "testTag(" + deepStringLiteral(testTag) + ")"
        }
        return parts.joinToString("\n.")
    }

    /** Imports required by [emitModifier]. */
    public fun imports(): Set<String> {
        val imports = mutableSetOf<String>()
        if (role.isNotEmpty() ||
            contentDescription.isNotEmpty() ||
            stateDescription.isNotEmpty() ||
            mergeDescendants ||
            heading ||
            liveRegion.isNotEmpty() ||
            paneTitle.isNotEmpty() ||
            customActions.isNotEmpty()
        ) {
            imports += "androidx.compose.ui.semantics.semantics"
        }
        if (role in deepSemanticsRoles) imports += "androidx.compose.ui.semantics.Role"
        if (contentDescription.isNotEmpty()) {
            imports += "androidx.compose.ui.semantics.contentDescription"
        }
        if (stateDescription.isNotEmpty()) {
            imports += "androidx.compose.ui.semantics.stateDescription"
        }
        if (heading) imports += "androidx.compose.ui.semantics.heading"
        if (liveRegion in deepLiveRegionModes) {
            imports += "androidx.compose.ui.semantics.LiveRegionMode"
            imports += "androidx.compose.ui.semantics.liveRegion"
        }
        if (paneTitle.isNotEmpty()) imports += "androidx.compose.ui.semantics.paneTitle"
        if (customActions.isNotEmpty()) {
            imports += "androidx.compose.ui.semantics.CustomAccessibilityAction"
            imports += "androidx.compose.ui.semantics.customActions"
        }
        if (testTag.isNotEmpty()) imports += "androidx.compose.ui.platform.testTag"
        return imports
    }

    /** Validates the spec, reporting unknown roles and modes. */
    public fun validate(componentName: String): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (role.isNotEmpty() && role !in deepSemanticsRoles) {
            diagnostics +=
                DeepDiagnostic(
                    code = "semantics.unknownRole",
                    message = "Unknown semantics role '$role' on $componentName",
                    prop = "role",
                )
        }
        if (liveRegion.isNotEmpty() && liveRegion !in deepLiveRegionModes) {
            diagnostics +=
                DeepDiagnostic(
                    code = "semantics.unknownLiveRegion",
                    message = "Unknown live region mode '$liveRegion' on $componentName",
                    prop = "liveRegion",
                )
        }
        if (testTag.isNotEmpty() && testTag.any { it.isWhitespace() }) {
            diagnostics +=
                DeepDiagnostic(
                    code = "semantics.testTagWhitespace",
                    message = "Test tag '$testTag' on $componentName contains whitespace",
                    severity = DeepSeverity.WARNING,
                    prop = "testTag",
                )
        }
        return diagnostics
    }
}

/** Emits a `clearAndSetSemantics` modifier replacing all descendant semantics. */
public fun deepEmitClearAndSetSemantics(contentDescription: String): DeepSnippet {
    val code =
        "clearAndSetSemantics {\n" +
            "    contentDescription = " + deepStringLiteral(contentDescription) + "\n" +
            "}"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.ui.semantics.clearAndSetSemantics",
            "androidx.compose.ui.semantics.contentDescription",
        ),
    )
}

/** Emits collection info semantics for lazy lists and grids. */
public fun deepEmitCollectionInfo(
    rowCount: Int,
    columnCount: Int,
): DeepSnippet {
    val code =
        "semantics {\n" +
            "    collectionInfo = CollectionInfo(rowCount = $rowCount, columnCount = $columnCount)\n" +
            "}"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.ui.semantics.semantics",
            "androidx.compose.ui.semantics.CollectionInfo",
            "androidx.compose.ui.semantics.collectionInfo",
        ),
    )
}

/** Emits collection item info semantics for one cell of a lazy collection. */
public fun deepEmitCollectionItemInfo(
    rowIndex: Int,
    rowSpan: Int,
    columnIndex: Int,
    columnSpan: Int,
): DeepSnippet {
    val code =
        "semantics {\n" +
            "    collectionItemInfo = CollectionItemInfo(\n" +
            "        rowIndex = $rowIndex,\n" +
            "        rowSpan = $rowSpan,\n" +
            "        columnIndex = $columnIndex,\n" +
            "        columnSpan = $columnSpan,\n" +
            "    )\n" +
            "}"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.ui.semantics.semantics",
            "androidx.compose.ui.semantics.CollectionItemInfo",
            "androidx.compose.ui.semantics.collectionItemInfo",
        ),
    )
}

/** Emits selectable semantics with the given selected state and role. */
public fun deepEmitSelectableSemantics(
    selected: Boolean,
    role: String,
): DeepSnippet {
    val roleMember = deepSemanticsRoles[role] ?: "Tab"
    val code = "selectable(selected = $selected, role = Role.$roleMember) { }"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.foundation.selection.selectable",
            "androidx.compose.ui.semantics.Role",
        ),
    )
}

/** Emits toggleable semantics with the given checked state and role. */
public fun deepEmitToggleableSemantics(
    checked: Boolean,
    role: String,
): DeepSnippet {
    val roleMember = deepSemanticsRoles[role] ?: "Checkbox"
    val code = "toggleable(value = $checked, role = Role.$roleMember) { }"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.foundation.selection.toggleable",
            "androidx.compose.ui.semantics.Role",
        ),
    )
}

/** Emits tri state toggleable semantics for indeterminate checkboxes. */
public fun deepEmitTriStateToggleableSemantics(state: String): DeepSnippet {
    val safeState =
        when (state) {
            "On", "Off", "Indeterminate" -> state
            else -> "Indeterminate"
        }
    val code = "triStateToggleable(state = ToggleableState.$safeState, role = Role.Checkbox) { }"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.foundation.selection.triStateToggleable",
            "androidx.compose.ui.state.ToggleableState",
            "androidx.compose.ui.semantics.Role",
        ),
    )
}

/** Describes a percentage state for progress like components. */
public fun deepProgressStateDescription(fraction: Float): String {
    val clamped = fraction.coerceIn(0f, 1f)
    val percent = (clamped * 100f).toInt()
    return "$percent percent"
}

/** Describes a slider value state with its unit. */
public fun deepSliderStateDescription(
    value: Float,
    unit: String = "",
): String {
    val number =
        if (value == value.toLong().toFloat()) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    return if (unit.isEmpty()) number else "$number $unit"
}

/** Checks a set of semantics specs for duplicate test tags. */
public fun deepValidateTestTags(specs: Map<String, DeepSemanticsSpec>): List<DeepDiagnostic> {
    val diagnostics = mutableListOf<DeepDiagnostic>()
    val seen = mutableMapOf<String, String>()
    for ((component, spec) in specs.entries.sortedBy { it.key }) {
        if (spec.testTag.isEmpty()) continue
        val previous = seen.put(spec.testTag, component)
        if (previous != null) {
            diagnostics +=
                DeepDiagnostic(
                    code = "semantics.duplicateTestTag",
                    message = "Test tag '${spec.testTag}' used by both $previous and $component",
                    prop = "testTag",
                )
        }
    }
    return diagnostics
}
