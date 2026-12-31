/**
 * Deepening Compose emitters for selection components.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the Checkbox composable. Material 3 checkbox with optional label row.
 *
 * @property checked Whether the box is checked.
 * @property onCheckedChange Checked change handler name, empty for a read only box.
 * @property label Optional label shown beside the box.
 * @property enabled Whether the checkbox is enabled.
 * @property checkedColor Color while checked.
 * @property uncheckedColor Color while unchecked.
 * @property checkmarkColor Checkmark color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class CheckboxDeepProps(
    val checked: Boolean,
    val onCheckedChange: String = "",
    val label: String = "",
    val enabled: Boolean = true,
    val checkedColor: String = "MaterialTheme.colorScheme.primary",
    val uncheckedColor: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val checkmarkColor: String = "MaterialTheme.colorScheme.onPrimary",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Checkbox composable: Material 3 checkbox with optional label row. */
public object CheckboxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Checkbox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Checkbox"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Checkbox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "checked",
            "onCheckedChange",
            "label",
            "enabled",
            "checkedColor",
            "uncheckedColor",
            "checkmarkColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CheckboxDeepProps =
        CheckboxDeepProps(checked = true, onCheckedChange = "onAgreeChange", label = "I agree")

    /** Emits the Checkbox composable call for [props]. */
    public fun emit(
        props: CheckboxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: CheckboxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "checked = " + (overrides["checked"] ?: props.checked.toString())
        if (overrides.containsKey("onCheckedChange") ||
            props.onCheckedChange.isNotEmpty()
        ) {
            args +=
                "onCheckedChange = " +
                (overrides["onCheckedChange"] ?: deepSanitizeIdentifier(props.onCheckedChange, "onCheckedChange"))
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.checkedColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "checkedColor = " + deepResolveColorExpression(props.checkedColor)
        }
        if (props.uncheckedColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            colorParts +=
                "uncheckedColor = " + deepResolveColorExpression(props.uncheckedColor)
        }
        if (props.checkmarkColor !=
            "MaterialTheme.colorScheme.onPrimary"
        ) {
            colorParts +=
                "checkmarkColor = " + deepResolveColorExpression(props.checkmarkColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = CheckboxDefaults.colors(" + colorParts.joinToString(", ") + ")"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val componentCode = deepFormatCall("Checkbox", args, trailing, options)
        val code =
            if (props.label.isEmpty()) {
                componentCode
            } else {
                "Row(verticalAlignment = Alignment.CenterVertically) {\n" +
                    deepIndentLines(componentCode, options.indentWidth) +
                    "\n" +
                    " ".repeat(options.indentWidth) +
                    "Text(" +
                    deepResolveTextExpression(props.label) +
                    ")\n}"
            }
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: CheckboxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Row"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.Alignment"
        imports += "androidx.compose.material3.CheckboxDefaults"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.checkedColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.checkedColor)
        if (props.uncheckedColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            imports += deepColorImports(props.uncheckedColor)
        }
        if (props.checkmarkColor !=
            "MaterialTheme.colorScheme.onPrimary"
        ) {
            imports += deepColorImports(props.checkmarkColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CheckboxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Checkbox. */
    public fun semanticsSpec(props: CheckboxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "checkbox",
            contentDescription = props.contentDescription,
            stateDescription = if (props.checked) "Checked" else "Not checked",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: CheckboxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.sizeIn(minWidthDp = 48f, minHeightDp = 48f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Checkbox\", showBackground = true)\n@Composable\nprivate fun " +
                "CheckboxDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted Checkbox owning its checked state locally. */
    public fun emitHoisted(
        props: CheckboxDeepProps,
        stateName: String = "checked",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.checked.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("checked" to stateName, "onCheckedChange" to "{ " + stateName + " = it }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the TriStateCheckbox composable. Checkbox with on, off and indeterminate states.
 *
 * @property state Current toggleable state.
 * @property onClick Click handler name cycling the state.
 * @property label Optional label shown beside the box.
 * @property enabled Whether the checkbox is enabled.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TriStateCheckboxDeepProps(
    val state: String,
    val onClick: String = "",
    val label: String = "",
    val enabled: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TriStateCheckbox composable: Checkbox with on, off and indeterminate states. */
public object TriStateCheckboxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TriStateCheckbox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TriStateCheckbox"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.TriStateCheckbox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("state", "onClick", "label", "enabled", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TriStateCheckboxDeepProps =
        TriStateCheckboxDeepProps(
            state = "ToggleableState.Indeterminate",
            onClick = "onSelectAllClick",
            label = "Select all",
        )

    /** Emits the TriStateCheckbox composable call for [props]. */
    public fun emit(
        props: TriStateCheckboxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TriStateCheckboxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "state = " + props.state
        if (props.onClick.isNotEmpty()) args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val componentCode = deepFormatCall("TriStateCheckbox", args, trailing, options)
        val code =
            if (props.label.isEmpty()) {
                componentCode
            } else {
                "Row(verticalAlignment = Alignment.CenterVertically) {\n" +
                    deepIndentLines(componentCode, options.indentWidth) +
                    "\n" +
                    " ".repeat(options.indentWidth) +
                    "Text(" +
                    deepResolveTextExpression(props.label) +
                    ")\n}"
            }
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TriStateCheckboxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Row"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.Alignment"
        imports += "androidx.compose.ui.state.ToggleableState"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TriStateCheckboxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.state !in
            setOf("ToggleableState.On", "ToggleableState.Off", "ToggleableState.Indeterminate")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "triStateCheckbox.state.enum",
                    "TriStateCheckbox state must be one of the supported values",
                    prop = "state",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TriStateCheckbox. */
    public fun semanticsSpec(props: TriStateCheckboxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "checkbox",
            contentDescription = props.contentDescription,
            stateDescription =
                when (props.state) {
                    "ToggleableState.On" -> "Checked"
                    "ToggleableState.Indeterminate" -> "Partially checked"
                    else -> "Not checked"
                },
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TriStateCheckboxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.sizeIn(minWidthDp = 48f, minHeightDp = 48f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"TriStateCheckbox\", showBackground = true)\n@Composable\nprivate fun " +
                "TriStateCheckboxDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }
}

/**
 * Properties for the RadioButton composable. Material 3 radio button with optional label row.
 *
 * @property selected Whether this option is selected.
 * @property onClick Click handler name selecting this option.
 * @property label Optional label shown beside the button.
 * @property enabled Whether the radio button is enabled.
 * @property selectedColor Color while selected.
 * @property unselectedColor Color while unselected.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class RadioButtonDeepProps(
    val selected: Boolean,
    val onClick: String = "",
    val label: String = "",
    val enabled: Boolean = true,
    val selectedColor: String = "MaterialTheme.colorScheme.primary",
    val unselectedColor: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the RadioButton composable: Material 3 radio button with optional label row. */
public object RadioButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "RadioButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "RadioButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.RadioButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "label",
            "enabled",
            "selectedColor",
            "unselectedColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RadioButtonDeepProps =
        RadioButtonDeepProps(selected = true, onClick = "onLightThemeClick", label = "Light")

    /** Emits the RadioButton composable call for [props]. */
    public fun emit(
        props: RadioButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: RadioButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        if (overrides.containsKey("onClick") ||
            props.onClick.isNotEmpty()
        ) {
            args +=
                "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.selectedColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "selectedColor = " + deepResolveColorExpression(props.selectedColor)
        }
        if (props.unselectedColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            colorParts +=
                "unselectedColor = " + deepResolveColorExpression(props.unselectedColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = RadioButtonDefaults.colors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val componentCode = deepFormatCall("RadioButton", args, trailing, options)
        val code =
            if (props.label.isEmpty()) {
                componentCode
            } else {
                "Row(verticalAlignment = Alignment.CenterVertically) {\n" +
                    deepIndentLines(componentCode, options.indentWidth) +
                    "\n" +
                    " ".repeat(options.indentWidth) +
                    "Text(" +
                    deepResolveTextExpression(props.label) +
                    ")\n}"
            }
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: RadioButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Row"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.Alignment"
        imports += "androidx.compose.material3.RadioButtonDefaults"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.selectedColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.selectedColor)
        if (props.unselectedColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            imports += deepColorImports(props.unselectedColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RadioButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted RadioButton. */
    public fun semanticsSpec(props: RadioButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "radioButton",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: RadioButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.sizeIn(minWidthDp = 48f, minHeightDp = 48f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"RadioButton\", showBackground = true)\n@Composable\nprivate fun " +
                "RadioButtonDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted RadioButton owning its selected state locally. */
    public fun emitHoisted(
        props: RadioButtonDeepProps,
        stateName: String = "selected",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.selected.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selected" to stateName, "onClick" to "{ " + stateName + " = true }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the Switch composable. Material 3 switch with optional thumb icon.
 *
 * @property checked Whether the switch is on.
 * @property onCheckedChange Checked change handler name.
 * @property label Optional label shown beside the switch.
 * @property enabled Whether the switch is enabled.
 * @property thumbIcon Optional icon shown inside the thumb.
 * @property checkedThumbColor Thumb color while on.
 * @property checkedTrackColor Track color while on.
 * @property uncheckedThumbColor Thumb color while off.
 * @property uncheckedTrackColor Track color while off.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SwitchDeepProps(
    val checked: Boolean,
    val onCheckedChange: String = "",
    val label: String = "",
    val enabled: Boolean = true,
    val thumbIcon: String = "",
    val checkedThumbColor: String = "MaterialTheme.colorScheme.onPrimary",
    val checkedTrackColor: String = "MaterialTheme.colorScheme.primary",
    val uncheckedThumbColor: String = "MaterialTheme.colorScheme.outline",
    val uncheckedTrackColor: String = "MaterialTheme.colorScheme.surfaceVariant",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Switch composable: Material 3 switch with optional thumb icon. */
public object SwitchDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Switch"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Switch"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Switch", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "checked",
            "onCheckedChange",
            "label",
            "enabled",
            "thumbIcon",
            "checkedThumbColor",
            "checkedTrackColor",
            "uncheckedThumbColor",
            "uncheckedTrackColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SwitchDeepProps =
        SwitchDeepProps(checked = true, onCheckedChange = "onWifiChange", label = "Wi-Fi")

    /** Emits the Switch composable call for [props]. */
    public fun emit(
        props: SwitchDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SwitchDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "checked = " + (overrides["checked"] ?: props.checked.toString())
        if (overrides.containsKey("onCheckedChange") ||
            props.onCheckedChange.isNotEmpty()
        ) {
            args +=
                "onCheckedChange = " +
                (overrides["onCheckedChange"] ?: deepSanitizeIdentifier(props.onCheckedChange, "onCheckedChange"))
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.thumbIcon.isNotEmpty()) {
            args +=
                "thumbContent = { Icon(" + deepIconExpression(props.thumbIcon) + ", contentDescription = null) }"
        }
        val colorParts = mutableListOf<String>()
        if (props.checkedThumbColor !=
            "MaterialTheme.colorScheme.onPrimary"
        ) {
            colorParts +=
                "checkedThumbColor = " + deepResolveColorExpression(props.checkedThumbColor)
        }
        if (props.checkedTrackColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "checkedTrackColor = " + deepResolveColorExpression(props.checkedTrackColor)
        }
        if (props.uncheckedThumbColor !=
            "MaterialTheme.colorScheme.outline"
        ) {
            colorParts +=
                "uncheckedThumbColor = " + deepResolveColorExpression(props.uncheckedThumbColor)
        }
        if (props.uncheckedTrackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            colorParts +=
                "uncheckedTrackColor = " + deepResolveColorExpression(props.uncheckedTrackColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = SwitchDefaults.colors(" + colorParts.joinToString(", ") + ")"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val componentCode = deepFormatCall("Switch", args, trailing, options)
        val code =
            if (props.label.isEmpty()) {
                componentCode
            } else {
                "Row(verticalAlignment = Alignment.CenterVertically) {\n" +
                    deepIndentLines(componentCode, options.indentWidth) +
                    "\n" +
                    " ".repeat(options.indentWidth) +
                    "Text(" +
                    deepResolveTextExpression(props.label) +
                    ")\n}"
            }
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SwitchDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Row"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.Alignment"
        imports += "androidx.compose.material3.SwitchDefaults"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.thumbIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.thumbIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.thumbIcon)
        }
        if (props.thumbIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.checkedThumbColor !=
            "MaterialTheme.colorScheme.onPrimary"
        ) {
            imports += deepColorImports(props.checkedThumbColor)
        }
        if (props.checkedTrackColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            imports += deepColorImports(props.checkedTrackColor)
        }
        if (props.uncheckedThumbColor !=
            "MaterialTheme.colorScheme.outline"
        ) {
            imports += deepColorImports(props.uncheckedThumbColor)
        }
        if (props.uncheckedTrackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            imports += deepColorImports(props.uncheckedTrackColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SwitchDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Switch. */
    public fun semanticsSpec(props: SwitchDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "switch",
            contentDescription = props.contentDescription,
            stateDescription = if (props.checked) "On" else "Off",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SwitchDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Switch\", showBackground = true)\n@Composable\nprivate fun " +
                "SwitchDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted Switch owning its checked state locally. */
    public fun emitHoisted(
        props: SwitchDeepProps,
        stateName: String = "checked",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.checked.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("checked" to stateName, "onCheckedChange" to "{ " + stateName + " = it }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the Slider composable. Material 3 slider for a continuous or stepped value.
 *
 * @property value Current slider value.
 * @property onValueChange Value change handler name.
 * @property onValueChangeFinished Handler name called when the gesture ends.
 * @property valueRange Value range expression.
 * @property steps Number of discrete steps between the ends.
 * @property enabled Whether the slider is enabled.
 * @property thumbColor Thumb color.
 * @property activeTrackColor Active track color.
 * @property inactiveTrackColor Inactive track color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SliderDeepProps(
    val value: Float,
    val onValueChange: String,
    val onValueChangeFinished: String = "",
    val valueRange: String = "0f..1f",
    val steps: Int = 0,
    val enabled: Boolean = true,
    val thumbColor: String = "MaterialTheme.colorScheme.primary",
    val activeTrackColor: String = "MaterialTheme.colorScheme.primary",
    val inactiveTrackColor: String = "MaterialTheme.colorScheme.surfaceVariant",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Slider composable: Material 3 slider for a continuous or stepped value. */
public object SliderDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Slider"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Slider"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Slider", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "value",
            "onValueChange",
            "onValueChangeFinished",
            "valueRange",
            "steps",
            "enabled",
            "thumbColor",
            "activeTrackColor",
            "inactiveTrackColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SliderDeepProps = SliderDeepProps(value = 0.4f, onValueChange = "onVolumeChange")

    /** Emits the Slider composable call for [props]. */
    public fun emit(
        props: SliderDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SliderDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "value = " + (overrides["value"] ?: deepFloatLiteral(props.value))
        args +=
            "onValueChange = " +
            (overrides["onValueChange"] ?: deepSanitizeIdentifier(props.onValueChange, "onValueChange"))
        if (props.onValueChangeFinished.isNotEmpty()) {
            args +=
                "onValueChangeFinished = " +
                deepSanitizeIdentifier(props.onValueChangeFinished, "onValueChangeFinished")
        }
        if (props.valueRange != "0f..1f") args += "valueRange = " + props.valueRange
        if (props.steps != 0) args += "steps = " + props.steps.toString()
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.thumbColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "thumbColor = " + deepResolveColorExpression(props.thumbColor)
        }
        if (props.activeTrackColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "activeTrackColor = " + deepResolveColorExpression(props.activeTrackColor)
        }
        if (props.inactiveTrackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            colorParts +=
                "inactiveTrackColor = " + deepResolveColorExpression(props.inactiveTrackColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = SliderDefaults.colors(" + colorParts.joinToString(", ") + ")"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("Slider", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SliderDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.SliderDefaults"
        if (props.thumbColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.thumbColor)
        if (props.activeTrackColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            imports += deepColorImports(props.activeTrackColor)
        }
        if (props.inactiveTrackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            imports += deepColorImports(props.inactiveTrackColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SliderDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.steps <
            0
        ) {
            diagnostics +=
                DeepDiagnostic("slider.steps.negative", "Slider steps must not be negative", prop = "steps")
        }
        if (props.value.isNaN()) {
            diagnostics +=
                DeepDiagnostic("slider.value.nan", "Slider value must not be NaN", prop = "value")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Slider. */
    public fun semanticsSpec(props: SliderDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "valuePicker",
            contentDescription = props.contentDescription,
            stateDescription = deepSliderStateDescription(props.value),
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SliderDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Slider\", showBackground = true)\n@Composable\nprivate fun " +
                "SliderDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted Slider owning its value state locally. */
    public fun emitHoisted(
        props: SliderDeepProps,
        stateName: String = "value",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Float",
                initialValue = deepFloatLiteral(props.value),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("value" to stateName, "onValueChange" to "{ " + stateName + " = it }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the RangeSlider composable. Material 3 slider selecting a value range with two thumbs.
 *
 * @property valueStart Start of the selected range.
 * @property valueEnd End of the selected range.
 * @property onValueChange Range change handler name.
 * @property onValueChangeFinished Handler name called when the gesture ends.
 * @property valueRange Value range expression.
 * @property steps Number of discrete steps between the ends.
 * @property enabled Whether the slider is enabled.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class RangeSliderDeepProps(
    val valueStart: Float,
    val valueEnd: Float,
    val onValueChange: String,
    val onValueChangeFinished: String = "",
    val valueRange: String = "0f..1f",
    val steps: Int = 0,
    val enabled: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the RangeSlider composable: Material 3 slider selecting a value range with two thumbs. */
public object RangeSliderDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "RangeSlider"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "RangeSlider"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.RangeSlider", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "valueStart",
            "valueEnd",
            "onValueChange",
            "onValueChangeFinished",
            "valueRange",
            "steps",
            "enabled",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RangeSliderDeepProps =
        RangeSliderDeepProps(valueStart = 0.2f, valueEnd = 0.8f, onValueChange = "onPriceRangeChange")

    /** Emits the RangeSlider composable call for [props]. */
    public fun emit(
        props: RangeSliderDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: RangeSliderDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "value = " + deepFloatLiteral(props.valueStart) + ".." + deepFloatLiteral(props.valueEnd)
        args += "onValueChange = " + deepSanitizeIdentifier(props.onValueChange, "onValueChange")
        if (props.onValueChangeFinished.isNotEmpty()) {
            args +=
                "onValueChangeFinished = " +
                deepSanitizeIdentifier(props.onValueChangeFinished, "onValueChangeFinished")
        }
        if (props.valueRange != "0f..1f") args += "valueRange = " + props.valueRange
        if (props.steps != 0) args += "steps = " + props.steps.toString()
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("RangeSlider", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: RangeSliderDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RangeSliderDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.valueStart >
            props.valueEnd
        ) {
            diagnostics +=
                DeepDiagnostic("rangeSlider.inverted", "RangeSlider start must not exceed its end", prop = "valueStart")
        }
        if (props.steps <
            0
        ) {
            diagnostics +=
                DeepDiagnostic("rangeSlider.steps.negative", "RangeSlider steps must not be negative", prop = "steps")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted RangeSlider. */
    public fun semanticsSpec(props: RangeSliderDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "valuePicker",
            contentDescription = props.contentDescription,
            stateDescription =
                deepSliderStateDescription(props.valueStart) + " to " + deepSliderStateDescription(props.valueEnd),
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: RangeSliderDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"RangeSlider\", showBackground = true)\n@Composable\nprivate fun " +
                "RangeSliderDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }
}

/**
 * Properties for the FilterChip composable. Filter chip toggling a filter on and off.
 *
 * @property selected Whether the filter is active.
 * @property onClick Click handler name toggling the filter.
 * @property label Chip label text.
 * @property leadingIcon Optional leading icon name.
 * @property enabled Whether the chip is enabled.
 * @property selectedContainerColor Container color while selected.
 * @property selectedLabelColor Label color while selected.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FilterChipDeepProps(
    val selected: Boolean,
    val onClick: String,
    val label: String,
    val leadingIcon: String = "",
    val enabled: Boolean = true,
    val selectedContainerColor: String = "MaterialTheme.colorScheme.secondaryContainer",
    val selectedLabelColor: String = "MaterialTheme.colorScheme.onSecondaryContainer",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FilterChip composable: Filter chip toggling a filter on and off. */
public object FilterChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FilterChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FilterChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.FilterChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "label",
            "leadingIcon",
            "enabled",
            "selectedContainerColor",
            "selectedLabelColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FilterChipDeepProps =
        FilterChipDeepProps(selected = true, onClick = "onFreeFilterClick", label = "Free")

    /** Emits the FilterChip composable call for [props]. */
    public fun emit(
        props: FilterChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FilterChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.selectedContainerColor !=
            "MaterialTheme.colorScheme.secondaryContainer"
        ) {
            colorParts +=
                "selectedContainerColor = " + deepResolveColorExpression(props.selectedContainerColor)
        }
        if (props.selectedLabelColor !=
            "MaterialTheme.colorScheme.onSecondaryContainer"
        ) {
            colorParts +=
                "selectedLabelColor = " + deepResolveColorExpression(props.selectedLabelColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = FilterChipDefaults.filterChipColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("FilterChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FilterChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.FilterChipDefaults"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.selectedContainerColor !=
            "MaterialTheme.colorScheme.secondaryContainer"
        ) {
            imports += deepColorImports(props.selectedContainerColor)
        }
        if (props.selectedLabelColor !=
            "MaterialTheme.colorScheme.onSecondaryContainer"
        ) {
            imports += deepColorImports(props.selectedLabelColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FilterChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.label.isBlank()) {
            diagnostics +=
                DeepDiagnostic("filterChip.label.blank", "FilterChip label must not be blank", prop = "label")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FilterChip. */
    public fun semanticsSpec(props: FilterChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "checkbox",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FilterChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"FilterChip\", showBackground = true)\n@Composable\nprivate fun " +
                "FilterChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted FilterChip owning its selected state locally. */
    public fun emitHoisted(
        props: FilterChipDeepProps,
        stateName: String = "selected",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.selected.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selected" to stateName, "onClick" to "{ " + stateName + " = !" + stateName + " }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the AssistChip composable. Assist chip suggesting a smart or automated action.
 *
 * @property onClick Click handler name.
 * @property label Chip label text.
 * @property leadingIcon Optional leading icon name.
 * @property enabled Whether the chip is enabled.
 * @property labelColor Label color.
 * @property iconColor Leading icon color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class AssistChipDeepProps(
    val onClick: String,
    val label: String,
    val leadingIcon: String = "",
    val enabled: Boolean = true,
    val labelColor: String = "MaterialTheme.colorScheme.onSurface",
    val iconColor: String = "MaterialTheme.colorScheme.primary",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the AssistChip composable: Assist chip suggesting a smart or automated action. */
public object AssistChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "AssistChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "AssistChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.AssistChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "label",
            "leadingIcon",
            "enabled",
            "labelColor",
            "iconColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): AssistChipDeepProps =
        AssistChipDeepProps(onClick = "onAddToCalendarClick", label = "Add to calendar", leadingIcon = "Event")

    /** Emits the AssistChip composable call for [props]. */
    public fun emit(
        props: AssistChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: AssistChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.labelColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            colorParts +=
                "labelColor = " + deepResolveColorExpression(props.labelColor)
        }
        if (props.iconColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "leadingIconContentColor = " + deepResolveColorExpression(props.iconColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = AssistChipDefaults.assistChipColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("AssistChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: AssistChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.AssistChipDefaults"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.labelColor != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.labelColor)
        if (props.iconColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.iconColor)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: AssistChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.label.isBlank()) {
            diagnostics +=
                DeepDiagnostic("assistChip.label.blank", "AssistChip label must not be blank", prop = "label")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted AssistChip. */
    public fun semanticsSpec(props: AssistChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: AssistChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"AssistChip\", showBackground = true)\n@Composable\nprivate fun " +
                "AssistChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }
}

/**
 * Properties for the InputChip composable. Input chip representing a discrete piece of user input.
 *
 * @property selected Whether the chip is selected.
 * @property onClick Click handler name.
 * @property label Chip label text.
 * @property leadingIcon Optional leading icon name.
 * @property trailingIcon Trailing icon name, usually a close affordance.
 * @property onTrailingIconClick Trailing icon click handler name.
 * @property enabled Whether the chip is enabled.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class InputChipDeepProps(
    val selected: Boolean,
    val onClick: String,
    val label: String,
    val leadingIcon: String = "",
    val trailingIcon: String = "Close",
    val onTrailingIconClick: String = "",
    val enabled: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the InputChip composable: Input chip representing a discrete piece of user input. */
public object InputChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "InputChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "InputChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.InputChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "label",
            "leadingIcon",
            "trailingIcon",
            "onTrailingIconClick",
            "enabled",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): InputChipDeepProps =
        InputChipDeepProps(
            selected = false,
            onClick = "onTagClick",
            label = "kotlin",
            onTrailingIconClick = "onRemoveTagClick",
        )

    /** Emits the InputChip composable call for [props]. */
    public fun emit(
        props: InputChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: InputChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.onTrailingIconClick.isEmpty() &&
            props.trailingIcon.isNotEmpty()
        ) {
            args +=
                "trailingIcon = { Icon(" + deepIconExpression(props.trailingIcon) + ", contentDescription = null) }"
        }
        if (props.onTrailingIconClick.isNotEmpty()) {
            args +=
                "trailingIcon = { IconButton(onClick = " +
                deepSanitizeIdentifier(props.onTrailingIconClick, "onTrailingIconClick") +
                ") { Icon(" +
                deepIconExpression(props.trailingIcon) +
                ", contentDescription = null) } }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("InputChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: InputChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.trailingIcon != "Close") imports += "androidx.compose.material.icons.Icons"
        if (props.trailingIcon !=
            "Close"
        ) {
            imports += "androidx.compose.material.icons.filled." + deepIconMemberName(props.trailingIcon)
        }
        if (props.trailingIcon != "Close") imports += "androidx.compose.material3.Icon"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: InputChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted InputChip. */
    public fun semanticsSpec(props: InputChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: InputChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"InputChip\", showBackground = true)\n@Composable\nprivate fun " +
                "InputChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted InputChip owning its selected state locally. */
    public fun emitHoisted(
        props: InputChipDeepProps,
        stateName: String = "selected",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.selected.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selected" to stateName, "onClick" to "{ " + stateName + " = !" + stateName + " }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the SuggestionChip composable. Suggestion chip offering a dynamically generated suggestion.
 *
 * @property onClick Click handler name accepting the suggestion.
 * @property label Chip label text.
 * @property icon Optional icon name.
 * @property enabled Whether the chip is enabled.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SuggestionChipDeepProps(
    val onClick: String,
    val label: String,
    val icon: String = "",
    val enabled: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SuggestionChip composable: Suggestion chip offering a dynamically generated suggestion. */
public object SuggestionChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SuggestionChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SuggestionChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SuggestionChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("onClick", "label", "icon", "enabled", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SuggestionChipDeepProps =
        SuggestionChipDeepProps(onClick = "onSuggestionClick", label = "Reply with thanks")

    /** Emits the SuggestionChip composable call for [props]. */
    public fun emit(
        props: SuggestionChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SuggestionChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("SuggestionChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SuggestionChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SuggestionChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.label.isBlank()) {
            diagnostics +=
                DeepDiagnostic("suggestionChip.label.blank", "SuggestionChip label must not be blank", prop = "label")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SuggestionChip. */
    public fun semanticsSpec(props: SuggestionChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SuggestionChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"SuggestionChip\", showBackground = true)\n@Composable\nprivate fun " +
                "SuggestionChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }
}

/**
 * Properties for the ElevatedFilterChip composable. Elevated filter chip with shadow instead of an outline.
 *
 * @property selected Whether the filter is active.
 * @property onClick Click handler name toggling the filter.
 * @property label Chip label text.
 * @property leadingIcon Optional leading icon name.
 * @property enabled Whether the chip is enabled.
 * @property elevationDp Resting elevation in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ElevatedFilterChipDeepProps(
    val selected: Boolean,
    val onClick: String,
    val label: String,
    val leadingIcon: String = "",
    val enabled: Boolean = true,
    val elevationDp: Float = 1f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ElevatedFilterChip composable: Elevated filter chip with shadow instead of an outline. */
public object ElevatedFilterChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ElevatedFilterChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ElevatedFilterChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ElevatedFilterChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "label",
            "leadingIcon",
            "enabled",
            "elevationDp",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ElevatedFilterChipDeepProps =
        ElevatedFilterChipDeepProps(selected = true, onClick = "onOpenNowClick", label = "Open now")

    /** Emits the ElevatedFilterChip composable call for [props]. */
    public fun emit(
        props: ElevatedFilterChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ElevatedFilterChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.elevationDp != 1f) args += "elevationDp = " + deepDpLiteral(props.elevationDp)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("ElevatedFilterChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ElevatedFilterChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.elevationDp != 1f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ElevatedFilterChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "elevatedFilterChip.elevation.negative",
                    "ElevatedFilterChip elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ElevatedFilterChip. */
    public fun semanticsSpec(props: ElevatedFilterChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "checkbox",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ElevatedFilterChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"ElevatedFilterChip\", showBackground = true)\n@Composable\nprivate fun " +
                "ElevatedFilterChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }

    /** Emits a state hoisted ElevatedFilterChip owning its selected state locally. */
    public fun emitHoisted(
        props: ElevatedFilterChipDeepProps,
        stateName: String = "selected",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.selected.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selected" to stateName, "onClick" to "{ " + stateName + " = !" + stateName + " }"),
                options,
            )
        return DeepSnippet(
            spec.declaration() + "\n" + body.code,
            spec.imports() + body.imports,
            body.diagnostics,
        )
    }
}

/**
 * Properties for the ElevatedAssistChip composable. Elevated assist chip with shadow instead of an outline.
 *
 * @property onClick Click handler name.
 * @property label Chip label text.
 * @property leadingIcon Optional leading icon name.
 * @property enabled Whether the chip is enabled.
 * @property elevationDp Resting elevation in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ElevatedAssistChipDeepProps(
    val onClick: String,
    val label: String,
    val leadingIcon: String = "",
    val enabled: Boolean = true,
    val elevationDp: Float = 1f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ElevatedAssistChip composable: Elevated assist chip with shadow instead of an outline. */
public object ElevatedAssistChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ElevatedAssistChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ElevatedAssistChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ElevatedAssistChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "label",
            "leadingIcon",
            "enabled",
            "elevationDp",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ElevatedAssistChipDeepProps =
        ElevatedAssistChipDeepProps(onClick = "onDirectionsClick", label = "Directions", leadingIcon = "Directions")

    /** Emits the ElevatedAssistChip composable call for [props]. */
    public fun emit(
        props: ElevatedAssistChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ElevatedAssistChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.elevationDp != 1f) args += "elevationDp = " + deepDpLiteral(props.elevationDp)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("ElevatedAssistChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ElevatedAssistChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.elevationDp != 1f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ElevatedAssistChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "elevatedAssistChip.elevation.negative",
                    "ElevatedAssistChip elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ElevatedAssistChip. */
    public fun semanticsSpec(props: ElevatedAssistChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ElevatedAssistChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"ElevatedAssistChip\", showBackground = true)\n@Composable\nprivate fun " +
                "ElevatedAssistChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }
}

/**
 * Properties for the ElevatedSuggestionChip composable. Elevated suggestion chip with shadow instead of an outline.
 *
 * @property onClick Click handler name accepting the suggestion.
 * @property label Chip label text.
 * @property icon Optional icon name.
 * @property enabled Whether the chip is enabled.
 * @property elevationDp Resting elevation in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ElevatedSuggestionChipDeepProps(
    val onClick: String,
    val label: String,
    val icon: String = "",
    val enabled: Boolean = true,
    val elevationDp: Float = 1f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ElevatedSuggestionChip composable: Elevated suggestion chip with shadow instead of an outline. */
public object ElevatedSuggestionChipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ElevatedSuggestionChip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ElevatedSuggestionChip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Selection"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ElevatedSuggestionChip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("onClick", "label", "icon", "enabled", "elevationDp", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ElevatedSuggestionChipDeepProps =
        ElevatedSuggestionChipDeepProps(onClick = "onSuggestionClick", label = "Sounds good")

    /** Emits the ElevatedSuggestionChip composable call for [props]. */
    public fun emit(
        props: ElevatedSuggestionChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ElevatedSuggestionChipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.elevationDp != 1f) args += "elevationDp = " + deepDpLiteral(props.elevationDp)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("ElevatedSuggestionChip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ElevatedSuggestionChipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.elevationDp != 1f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ElevatedSuggestionChipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "elevatedSuggestionChip.elevation.negative",
                    "ElevatedSuggestionChip elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ElevatedSuggestionChip. */
    public fun semanticsSpec(props: ElevatedSuggestionChipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ElevatedSuggestionChipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"ElevatedSuggestionChip\", showBackground = true)\n@Composable\nprivate fun " +
                "ElevatedSuggestionChipDeepPreview() {\n    MaterialTheme {\n" +
                deepIndentLines(sample.code, 8) + "\n    }\n}"
        val imports =
            sample.imports +
                setOf(
                    "androidx.compose.runtime.Composable",
                    "androidx.compose.material3.MaterialTheme",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
        return DeepSnippet(code, imports, sample.diagnostics)
    }
}
