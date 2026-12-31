
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the TextField composable. Filled Material 3 text field.
 *
 * @property value Current text value.
 * @property onValueChange Value change handler name.
 * @property label Floating label text.
 * @property placeholder Placeholder shown while empty.
 * @property leadingIcon Optional leading icon name.
 * @property trailingIcon Optional trailing icon name.
 * @property supportingText Helper or error text below the field.
 * @property isError Whether the field shows its error state.
 * @property enabled Whether the field is enabled.
 * @property readOnly Whether the field is read only.
 * @property singleLine Whether the field is single line.
 * @property maxLines Maximum visible lines.
 * @property minLines Minimum visible lines.
 * @property keyboardType Keyboard type for the input.
 * @property imeAction IME action button.
 * @property visualTransformation Visual transformation such as password masking.
 * @property prefix Prefix text inside the field.
 * @property suffix Suffix text inside the field.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TextFieldDeepProps(
    val value: String,
    val onValueChange: String,
    val label: String = "",
    val placeholder: String = "",
    val leadingIcon: String = "",
    val trailingIcon: String = "",
    val supportingText: String = "",
    val isError: Boolean = false,
    val enabled: Boolean = true,
    val readOnly: Boolean = false,
    val singleLine: Boolean = false,
    val maxLines: Int = Int.MAX_VALUE,
    val minLines: Int = 1,
    val keyboardType: String = "",
    val imeAction: String = "",
    val visualTransformation: String = "",
    val prefix: String = "",
    val suffix: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for inputs components.
 *
 * Emitter for the TextField composable: Filled Material 3 text field.
 */
public object TextFieldDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TextField"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TextField"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TextField", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "value",
            "onValueChange",
            "label",
            "placeholder",
            "leadingIcon",
            "trailingIcon",
            "supportingText",
            "isError",
            "enabled",
            "readOnly",
            "singleLine",
            "maxLines",
            "minLines",
            "keyboardType",
            "imeAction",
            "visualTransformation",
            "prefix",
            "suffix",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TextFieldDeepProps =
        TextFieldDeepProps(
            value = "jessica@example.com",
            onValueChange = "onEmailChange",
            label = "Email",
            keyboardType = "KeyboardType.Email",
        )

    /** Emits the TextField composable call for [props]. */
    public fun emit(
        props: TextFieldDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TextFieldDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "value = " + (overrides["value"] ?: deepResolveTextExpression(props.value))
        args +=
            "onValueChange = " +
            (overrides["onValueChange"] ?: deepSanitizeIdentifier(props.onValueChange, "onValueChange"))
        if (props.label.isNotEmpty()) args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.placeholder.isNotEmpty()) {
            args +=
                "placeholder = { Text(" + deepResolveTextExpression(props.placeholder) + ") }"
        }
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.trailingIcon.isNotEmpty()) {
            args +=
                "trailingIcon = { Icon(" + deepIconExpression(props.trailingIcon) + ", contentDescription = null) }"
        }
        if (props.supportingText.isNotEmpty()) {
            args +=
                "supportingText = { Text(" + deepResolveTextExpression(props.supportingText) + ") }"
        }
        if (props.isError != false) args += "isError = " + props.isError.toString()
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.readOnly != false) args += "readOnly = " + props.readOnly.toString()
        if (props.singleLine != false) args += "singleLine = " + props.singleLine.toString()
        if (props.maxLines != Int.MAX_VALUE) args += "maxLines = " + props.maxLines.toString()
        if (props.minLines != 1) args += "minLines = " + props.minLines.toString()
        if (props.keyboardType.isNotEmpty() || props.imeAction.isNotEmpty()) {
            val keyboardParts = mutableListOf<String>()
            if (props.keyboardType.isNotEmpty()) keyboardParts += "keyboardType = " + props.keyboardType
            if (props.imeAction.isNotEmpty()) keyboardParts += "imeAction = " + props.imeAction
            args += "keyboardOptions = KeyboardOptions(" + keyboardParts.joinToString(", ") + ")"
        }
        if (props.visualTransformation.isNotEmpty()) args += "visualTransformation = " + props.visualTransformation
        if (props.prefix.isNotEmpty()) args += "prefix = { Text(" + deepResolveTextExpression(props.prefix) + ") }"
        if (props.suffix.isNotEmpty()) args += "suffix = { Text(" + deepResolveTextExpression(props.suffix) + ") }"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("TextField", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TextFieldDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.text.KeyboardOptions"
        if (props.value.isNotEmpty()) imports += deepResourceImports(props.value)
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.placeholder.isNotEmpty()) imports += deepResourceImports(props.placeholder)
        if (props.placeholder.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.trailingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.trailingIcon)
        }
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.supportingText.isNotEmpty()) imports += deepResourceImports(props.supportingText)
        if (props.supportingText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.keyboardType.isNotEmpty()) imports += "androidx.compose.ui.text.input.KeyboardType"
        if (props.imeAction.isNotEmpty()) imports += "androidx.compose.ui.text.input.ImeAction"
        if (props.visualTransformation.isNotEmpty()) {
            imports +=
                "androidx.compose.ui.text.input.PasswordVisualTransformation"
        }
        if (props.visualTransformation.isNotEmpty()) imports += "androidx.compose.ui.text.input.VisualTransformation"
        if (props.prefix.isNotEmpty()) imports += deepResourceImports(props.prefix)
        if (props.prefix.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.suffix.isNotEmpty()) imports += deepResourceImports(props.suffix)
        if (props.suffix.isNotEmpty()) imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TextFieldDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.keyboardType.isNotEmpty() &&
            props.keyboardType !in
            setOf(
                "KeyboardType.Text",
                "KeyboardType.Number",
                "KeyboardType.Email",
                "KeyboardType.Password",
                "KeyboardType.Phone",
                "KeyboardType.Uri",
                "KeyboardType.Decimal",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "textField.keyboardType.enum",
                    "TextField keyboardType must be one of the supported values",
                    prop = "keyboardType",
                )
        }
        if (props.imeAction.isNotEmpty() &&
            props.imeAction !in
            setOf(
                "ImeAction.Default",
                "ImeAction.Done",
                "ImeAction.Next",
                "ImeAction.Search",
                "ImeAction.Send",
                "ImeAction.Go",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "textField.imeAction.enum",
                    "TextField imeAction must be one of the supported values",
                    prop = "imeAction",
                )
        }
        if (props.visualTransformation.isNotEmpty() &&
            props.visualTransformation !in setOf("VisualTransformation.None", "PasswordVisualTransformation()")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "textField.visualTransformation.enum",
                    "TextField visualTransformation must be one of the supported values",
                    prop = "visualTransformation",
                )
        }
        if (props.maxLines <
            1
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "textField.maxLines.positive",
                    "TextField maxLines must be at least 1",
                    prop = "maxLines",
                )
        }
        if (props.singleLine &&
            props.maxLines != 1 &&
            props.maxLines != Int.MAX_VALUE
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "textField.singleLine.maxLines",
                    "Single line TextField should keep maxLines at 1",
                    prop = "singleLine",
                )
        }
        if (props.isError &&
            props.supportingText.isBlank()
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "textField.error.noMessage",
                    "Error TextField should explain the error in supporting text",
                    prop = "isError",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TextField. */
    public fun semanticsSpec(props: TextFieldDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TextFieldDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"TextField\", showBackground = true)\n@Composable\nprivate fun " +
                "TextFieldDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted TextField owning its value state locally. */
    public fun emitHoisted(
        props: TextFieldDeepProps,
        stateName: String = "value",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "String",
                initialValue = deepStringLiteral(props.value),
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
 * Properties for the OutlinedTextField composable. Outlined Material 3 text field.
 *
 * @property value Current text value.
 * @property onValueChange Value change handler name.
 * @property label Floating label text.
 * @property placeholder Placeholder shown while empty.
 * @property leadingIcon Optional leading icon name.
 * @property trailingIcon Optional trailing icon name.
 * @property supportingText Helper or error text below the field.
 * @property isError Whether the field shows its error state.
 * @property enabled Whether the field is enabled.
 * @property readOnly Whether the field is read only.
 * @property singleLine Whether the field is single line.
 * @property maxLines Maximum visible lines.
 * @property shape Field shape expression.
 * @property focusedBorderColor Border color while focused.
 * @property unfocusedBorderColor Border color while unfocused.
 * @property keyboardType Keyboard type for the input.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class OutlinedTextFieldDeepProps(
    val value: String,
    val onValueChange: String,
    val label: String = "",
    val placeholder: String = "",
    val leadingIcon: String = "",
    val trailingIcon: String = "",
    val supportingText: String = "",
    val isError: Boolean = false,
    val enabled: Boolean = true,
    val readOnly: Boolean = false,
    val singleLine: Boolean = false,
    val maxLines: Int = Int.MAX_VALUE,
    val shape: String = "MaterialTheme.shapes.small",
    val focusedBorderColor: String = "MaterialTheme.colorScheme.primary",
    val unfocusedBorderColor: String = "MaterialTheme.colorScheme.outline",
    val keyboardType: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the OutlinedTextField composable: Outlined Material 3 text field. */
public object OutlinedTextFieldDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "OutlinedTextField"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "OutlinedTextField"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.OutlinedTextField", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "value",
            "onValueChange",
            "label",
            "placeholder",
            "leadingIcon",
            "trailingIcon",
            "supportingText",
            "isError",
            "enabled",
            "readOnly",
            "singleLine",
            "maxLines",
            "shape",
            "focusedBorderColor",
            "unfocusedBorderColor",
            "keyboardType",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): OutlinedTextFieldDeepProps =
        OutlinedTextFieldDeepProps(value = "Kotlin", onValueChange = "onNameChange", label = "Name")

    /** Emits the OutlinedTextField composable call for [props]. */
    public fun emit(
        props: OutlinedTextFieldDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: OutlinedTextFieldDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "value = " + (overrides["value"] ?: deepResolveTextExpression(props.value))
        args +=
            "onValueChange = " +
            (overrides["onValueChange"] ?: deepSanitizeIdentifier(props.onValueChange, "onValueChange"))
        if (props.label.isNotEmpty()) args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.placeholder.isNotEmpty()) {
            args +=
                "placeholder = { Text(" + deepResolveTextExpression(props.placeholder) + ") }"
        }
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.trailingIcon.isNotEmpty()) {
            args +=
                "trailingIcon = { Icon(" + deepIconExpression(props.trailingIcon) + ", contentDescription = null) }"
        }
        if (props.supportingText.isNotEmpty()) {
            args +=
                "supportingText = { Text(" + deepResolveTextExpression(props.supportingText) + ") }"
        }
        if (props.isError != false) args += "isError = " + props.isError.toString()
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.readOnly != false) args += "readOnly = " + props.readOnly.toString()
        if (props.singleLine != false) args += "singleLine = " + props.singleLine.toString()
        if (props.maxLines != Int.MAX_VALUE) args += "maxLines = " + props.maxLines.toString()
        if (props.shape != "MaterialTheme.shapes.small") args += "shape = " + props.shape
        val colorParts = mutableListOf<String>()
        if (props.focusedBorderColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "focusedBorderColor = " + deepResolveColorExpression(props.focusedBorderColor)
        }
        if (props.unfocusedBorderColor !=
            "MaterialTheme.colorScheme.outline"
        ) {
            colorParts +=
                "unfocusedBorderColor = " + deepResolveColorExpression(props.unfocusedBorderColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = OutlinedTextFieldDefaults.colors(" + colorParts.joinToString(", ") + ")"
        }
        if (props.keyboardType.isNotEmpty()) {
            args +=
                "keyboardOptions = KeyboardOptions(keyboardType = " + props.keyboardType + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("OutlinedTextField", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: OutlinedTextFieldDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.text.KeyboardOptions"
        imports += "androidx.compose.material3.OutlinedTextFieldDefaults"
        if (props.value.isNotEmpty()) imports += deepResourceImports(props.value)
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.placeholder.isNotEmpty()) imports += deepResourceImports(props.placeholder)
        if (props.placeholder.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.trailingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.trailingIcon)
        }
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.supportingText.isNotEmpty()) imports += deepResourceImports(props.supportingText)
        if (props.supportingText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.shape != "MaterialTheme.shapes.small") imports += "androidx.compose.material3.MaterialTheme"
        if (props.focusedBorderColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            imports += deepColorImports(props.focusedBorderColor)
        }
        if (props.unfocusedBorderColor !=
            "MaterialTheme.colorScheme.outline"
        ) {
            imports += deepColorImports(props.unfocusedBorderColor)
        }
        if (props.keyboardType.isNotEmpty()) imports += "androidx.compose.ui.text.input.KeyboardType"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: OutlinedTextFieldDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.keyboardType.isNotEmpty() &&
            props.keyboardType !in
            setOf(
                "KeyboardType.Text",
                "KeyboardType.Number",
                "KeyboardType.Email",
                "KeyboardType.Password",
                "KeyboardType.Phone",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "outlinedTextField.keyboardType.enum",
                    "OutlinedTextField keyboardType must be one of the supported values",
                    prop = "keyboardType",
                )
        }
        if (props.maxLines <
            1
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "outlinedTextField.maxLines.positive",
                    "OutlinedTextField maxLines must be at least 1",
                    prop = "maxLines",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted OutlinedTextField. */
    public fun semanticsSpec(props: OutlinedTextFieldDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: OutlinedTextFieldDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"OutlinedTextField\", showBackground = true)\n@Composable\nprivate fun " +
                "OutlinedTextFieldDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted OutlinedTextField owning its value state locally. */
    public fun emitHoisted(
        props: OutlinedTextFieldDeepProps,
        stateName: String = "value",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "String",
                initialValue = deepStringLiteral(props.value),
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
 * Properties for the SearchBar composable. Material 3 search bar expanding to a full screen search view.
 *
 * @property query Current search query.
 * @property onQueryChange Query change handler name.
 * @property onSearch Search submit handler name.
 * @property active Whether the search view is expanded.
 * @property onActiveChange Active change handler name.
 * @property placeholder Placeholder shown while the query is empty.
 * @property leadingIcon Leading icon name.
 * @property trailingIcon Optional trailing icon name.
 * @property content Suggestion content shown while active.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SearchBarDeepProps(
    val query: String,
    val onQueryChange: String,
    val onSearch: String,
    val active: Boolean = false,
    val onActiveChange: String = "",
    val placeholder: String = "Search",
    val leadingIcon: String = "Search",
    val trailingIcon: String = "",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SearchBar composable: Material 3 search bar expanding to a full screen search view. */
public object SearchBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SearchBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SearchBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.SearchBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "query",
            "onQueryChange",
            "onSearch",
            "active",
            "onActiveChange",
            "placeholder",
            "leadingIcon",
            "trailingIcon",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SearchBarDeepProps =
        SearchBarDeepProps(query = "compose", onQueryChange = "onQueryChange", onSearch = "onSearch", active = true)

    /** Emits the SearchBar composable call for [props]. */
    public fun emit(
        props: SearchBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SearchBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "query = " + (overrides["query"] ?: deepResolveTextExpression(props.query))
        args +=
            "onQueryChange = " +
            (overrides["onQueryChange"] ?: deepSanitizeIdentifier(props.onQueryChange, "onQueryChange"))
        args += "onSearch = " + deepSanitizeIdentifier(props.onSearch, "onSearch")
        if (props.active != false) args += "active = " + props.active.toString()
        if (props.onActiveChange.isNotEmpty()) {
            args +=
                "onActiveChange = " + deepSanitizeIdentifier(props.onActiveChange, "onActiveChange")
        }
        if (props.placeholder !=
            "Search"
        ) {
            args += "placeholder = { Text(" + deepResolveTextExpression(props.placeholder) + ") }"
        }
        if (props.leadingIcon !=
            "Search"
        ) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.trailingIcon.isNotEmpty()) {
            args +=
                "trailingIcon = { Icon(" + deepIconExpression(props.trailingIcon) + ", contentDescription = null) }"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("SearchBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SearchBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.query.isNotEmpty()) imports += deepResourceImports(props.query)
        if (props.placeholder != "Search") imports += deepResourceImports(props.placeholder)
        if (props.placeholder != "Search") imports += "androidx.compose.material3.Text"
        if (props.leadingIcon != "Search") imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon !=
            "Search"
        ) {
            imports += "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon != "Search") imports += "androidx.compose.material3.Icon"
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.trailingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.trailingIcon)
        }
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SearchBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.placeholder.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "searchBar.placeholder.blank",
                    "SearchBar placeholder should hint what can be searched",
                    prop = "placeholder",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SearchBar. */
    public fun semanticsSpec(props: SearchBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SearchBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"SearchBar\", showBackground = true)\n@Composable\nprivate fun " +
                "SearchBarDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted SearchBar owning its query state locally. */
    public fun emitHoisted(
        props: SearchBarDeepProps,
        stateName: String = "query",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "String",
                initialValue = deepStringLiteral(props.query),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("query" to stateName, "onQueryChange" to "{ " + stateName + " = it }"),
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
 * Properties for the DockedSearchBar composable. Docked Material 3 search bar with a dropdown of suggestions.
 *
 * @property query Current search query.
 * @property onQueryChange Query change handler name.
 * @property onSearch Search submit handler name.
 * @property active Whether the suggestion dropdown is expanded.
 * @property onActiveChange Active change handler name.
 * @property placeholder Placeholder shown while the query is empty.
 * @property leadingIcon Leading icon name.
 * @property content Suggestion content shown while active.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class DockedSearchBarDeepProps(
    val query: String,
    val onQueryChange: String,
    val onSearch: String,
    val active: Boolean = false,
    val onActiveChange: String = "",
    val placeholder: String = "Search",
    val leadingIcon: String = "Search",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the DockedSearchBar composable: Docked Material 3 search bar with a dropdown of suggestions. */
public object DockedSearchBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "DockedSearchBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "DockedSearchBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.DockedSearchBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "query",
            "onQueryChange",
            "onSearch",
            "active",
            "onActiveChange",
            "placeholder",
            "leadingIcon",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DockedSearchBarDeepProps =
        DockedSearchBarDeepProps(query = "slider", onQueryChange = "onQueryChange", onSearch = "onSearch")

    /** Emits the DockedSearchBar composable call for [props]. */
    public fun emit(
        props: DockedSearchBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: DockedSearchBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "query = " + (overrides["query"] ?: deepResolveTextExpression(props.query))
        args +=
            "onQueryChange = " +
            (overrides["onQueryChange"] ?: deepSanitizeIdentifier(props.onQueryChange, "onQueryChange"))
        args += "onSearch = " + deepSanitizeIdentifier(props.onSearch, "onSearch")
        if (props.active != false) args += "active = " + props.active.toString()
        if (props.onActiveChange.isNotEmpty()) {
            args +=
                "onActiveChange = " + deepSanitizeIdentifier(props.onActiveChange, "onActiveChange")
        }
        if (props.placeholder !=
            "Search"
        ) {
            args += "placeholder = { Text(" + deepResolveTextExpression(props.placeholder) + ") }"
        }
        if (props.leadingIcon !=
            "Search"
        ) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("DockedSearchBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: DockedSearchBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.query.isNotEmpty()) imports += deepResourceImports(props.query)
        if (props.placeholder != "Search") imports += deepResourceImports(props.placeholder)
        if (props.placeholder != "Search") imports += "androidx.compose.material3.Text"
        if (props.leadingIcon != "Search") imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon !=
            "Search"
        ) {
            imports += "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon != "Search") imports += "androidx.compose.material3.Icon"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DockedSearchBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted DockedSearchBar. */
    public fun semanticsSpec(props: DockedSearchBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: DockedSearchBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"DockedSearchBar\", showBackground = true)\n@Composable\nprivate fun " +
                "DockedSearchBarDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted DockedSearchBar owning its query state locally. */
    public fun emitHoisted(
        props: DockedSearchBarDeepProps,
        stateName: String = "query",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "String",
                initialValue = deepStringLiteral(props.query),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("query" to stateName, "onQueryChange" to "{ " + stateName + " = it }"),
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
 * Properties for the ExposedDropdownMenuBox composable. Dropdown menu anchored to a text field.
 *
 * @property expanded Whether the menu is expanded.
 * @property onExpandedChange Expanded change handler name.
 * @property selectedText Currently selected option text.
 * @property label Field label text.
 * @property options Menu options in order.
 * @property onOptionSelected Option selection handler name.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ExposedDropdownMenuBoxDeepProps(
    val expanded: Boolean = false,
    val onExpandedChange: String = "",
    val selectedText: String = "",
    val label: String = "",
    val options: List<String> = emptyList(),
    val onOptionSelected: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ExposedDropdownMenuBox composable: Dropdown menu anchored to a text field. */
public object ExposedDropdownMenuBoxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ExposedDropdownMenuBox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ExposedDropdownMenuBox"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ExposedDropdownMenuBox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "expanded",
            "onExpandedChange",
            "selectedText",
            "label",
            "options",
            "onOptionSelected",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ExposedDropdownMenuBoxDeepProps =
        ExposedDropdownMenuBoxDeepProps(
            selectedText = "Kotlin",
            label = "Language",
            options = listOf("Kotlin", "Java", "Dart"),
            onOptionSelected = "onLanguageSelected",
        )

    /** Emits the ExposedDropdownMenuBox composable call for [props]. */
    public fun emit(
        props: ExposedDropdownMenuBoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ExposedDropdownMenuBoxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (overrides.containsKey("expanded") ||
            props.expanded != false
        ) {
            args += "expanded = " + (overrides["expanded"] ?: props.expanded.toString())
        }
        if (overrides.containsKey("onExpandedChange") ||
            props.onExpandedChange.isNotEmpty()
        ) {
            args +=
                "onExpandedChange = " +
                (
                    overrides["onExpandedChange"] ?: deepSanitizeIdentifier(
                        props.onExpandedChange,
                        "onExpandedChange",
                    )
                )
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val fieldArgs = mutableListOf<String>()
        fieldArgs += "value = " + deepStringLiteral(props.selectedText)
        fieldArgs += "onValueChange = {}"
        if (props.label.isNotEmpty()) fieldArgs += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        fieldArgs += "readOnly = true"
        fieldArgs += "modifier = Modifier.menuAnchor().fillMaxWidth()"
        val menuItems =
            props.options
                .mapIndexed { index, option ->
                    "DropdownMenuItem(text = { Text(" + deepStringLiteral(option) + ") }, onClick = { " +
                        deepSanitizeIdentifier(props.onOptionSelected, "onOptionSelected") +
                        "(" +
                        index +
                        ") })"
                }.joinToString("\n")
        val expandedValue = overrides["expanded"] ?: props.expanded.toString()
        val dropdownContent =
            deepFormatCall("OutlinedTextField", fieldArgs, "", options) + "\n" +
                deepFormatCall(
                    "ExposedDropdownMenu",
                    listOf(
                        "expanded = " + expandedValue,
                        "onDismissRequest = { " + deepSanitizeIdentifier(props.onExpandedChange, "onExpandedChange") +
                            "(false) }",
                    ),
                    menuItems,
                    options,
                )
        val code = deepFormatCall("ExposedDropdownMenuBox", args, dropdownContent, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ExposedDropdownMenuBoxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.DropdownMenuItem"
        imports += "androidx.compose.material3.ExposedDropdownMenu"
        imports += "androidx.compose.material3.OutlinedTextField"
        imports += "androidx.compose.material3.Text"
        if (props.selectedText.isNotEmpty()) imports += deepResourceImports(props.selectedText)
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ExposedDropdownMenuBoxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.options.isEmpty()) {
            diagnostics +=
                DeepDiagnostic("dropdown.options.empty", "Exposed dropdown needs at least one option", prop = "options")
        }
        if (props.selectedText.isNotEmpty() &&
            props.selectedText !in props.options &&
            props.options.isNotEmpty()
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "dropdown.selectedText.unknown",
                    "Selected text should be one of the options",
                    prop = "options",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ExposedDropdownMenuBox. */
    public fun semanticsSpec(props: ExposedDropdownMenuBoxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ExposedDropdownMenuBoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"ExposedDropdownMenuBox\", showBackground = true)\n@Composable\nprivate fun " +
                "ExposedDropdownMenuBoxDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted ExposedDropdownMenuBox owning its expanded state locally. */
    public fun emitHoisted(
        props: ExposedDropdownMenuBoxDeepProps,
        stateName: String = "expanded",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.expanded.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("expanded" to stateName, "onExpandedChange" to "{ " + stateName + " = it }"),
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
 * Properties for the DropdownMenu composable. Floating dropdown menu with selectable items.
 *
 * @property expanded Whether the menu is expanded.
 * @property onDismissRequest Dismiss handler name.
 * @property options Menu item labels in order.
 * @property onOptionSelected Option selection handler name.
 * @property offsetX Horizontal menu offset.
 * @property offsetY Vertical menu offset.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class DropdownMenuDeepProps(
    val expanded: Boolean = false,
    val onDismissRequest: String = "",
    val options: List<String> = emptyList(),
    val onOptionSelected: String = "",
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the DropdownMenu composable: Floating dropdown menu with selectable items. */
public object DropdownMenuDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "DropdownMenu"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "DropdownMenu"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.DropdownMenu", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "expanded",
            "onDismissRequest",
            "options",
            "onOptionSelected",
            "offsetX",
            "offsetY",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DropdownMenuDeepProps =
        DropdownMenuDeepProps(
            expanded = true,
            onDismissRequest = "onMenuDismiss",
            options = listOf("Edit", "Duplicate", "Delete"),
            onOptionSelected = "onMenuOptionSelected",
        )

    /** Emits the DropdownMenu composable call for [props]. */
    public fun emit(
        props: DropdownMenuDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: DropdownMenuDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (overrides.containsKey("expanded") ||
            props.expanded != false
        ) {
            args += "expanded = " + (overrides["expanded"] ?: props.expanded.toString())
        }
        if (overrides.containsKey("onDismissRequest") ||
            props.onDismissRequest.isNotEmpty()
        ) {
            args +=
                "onDismissRequest = " +
                (
                    overrides["onDismissRequest"] ?: deepSanitizeIdentifier(
                        props.onDismissRequest,
                        "onDismissRequest",
                    )
                )
        }
        if (props.offsetX != 0f ||
            props.offsetY != 0f
        ) {
            args +=
                "offset = DpOffset(" + deepDpLiteral(props.offsetX) + ", " + deepDpLiteral(props.offsetY) + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            props.options
                .mapIndexed { index, option ->
                    "DropdownMenuItem(text = { Text(" + deepStringLiteral(option) + ") }, onClick = { " +
                        deepSanitizeIdentifier(props.onOptionSelected, "onOptionSelected") +
                        "(" +
                        index +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("DropdownMenu", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: DropdownMenuDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.DropdownMenuItem"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.unit.DpOffset"
        imports += "androidx.compose.ui.unit.dp"
        if (props.offsetX != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.offsetY != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DropdownMenuDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.options.isEmpty()) {
            diagnostics +=
                DeepDiagnostic("dropdownMenu.options.empty", "DropdownMenu needs at least one option", prop = "options")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted DropdownMenu. */
    public fun semanticsSpec(props: DropdownMenuDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: DropdownMenuDeepProps,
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
            "@Preview(name = \"DropdownMenu\", showBackground = true)\n@Composable\nprivate fun " +
                "DropdownMenuDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted DropdownMenu owning its expanded state locally. */
    public fun emitHoisted(
        props: DropdownMenuDeepProps,
        stateName: String = "expanded",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.expanded.toString(),
                storage = DeepStateStorage.REMEMBER,
            )
        val body =
            emitInternal(
                props,
                mapOf("expanded" to stateName, "onDismissRequest" to "{ " + stateName + " = false }"),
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
 * Properties for the DropdownMenuItem composable. One item inside a dropdown menu.
 *
 * @property text Item label text.
 * @property onClick Click handler name.
 * @property leadingIcon Optional leading icon name.
 * @property trailingIcon Optional trailing icon name.
 * @property trailingText Optional trailing shortcut text.
 * @property enabled Whether the item is enabled.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class DropdownMenuItemDeepProps(
    val text: String,
    val onClick: String,
    val leadingIcon: String = "",
    val trailingIcon: String = "",
    val trailingText: String = "",
    val enabled: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the DropdownMenuItem composable: One item inside a dropdown menu. */
public object DropdownMenuItemDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "DropdownMenuItem"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "DropdownMenuItem"

    /** Category grouping this component in the catalog. */
    public val category: String = "Inputs"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.DropdownMenuItem", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "onClick",
            "leadingIcon",
            "trailingIcon",
            "trailingText",
            "enabled",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DropdownMenuItemDeepProps =
        DropdownMenuItemDeepProps(text = "Delete", onClick = "onDeleteClick", leadingIcon = "Delete")

    /** Emits the DropdownMenuItem composable call for [props]. */
    public fun emit(
        props: DropdownMenuItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: DropdownMenuItemDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "text = { Text(" + deepResolveTextExpression(props.text) + ") }"
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingIcon = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.trailingIcon.isNotEmpty()) {
            args +=
                "trailingIcon = { Icon(" + deepIconExpression(props.trailingIcon) + ", contentDescription = null) }"
        }
        if (props.trailingText.isNotEmpty()) {
            args +=
                "trailingText = { Text(" + deepResolveTextExpression(props.trailingText) + ") }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("DropdownMenuItem", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: DropdownMenuItemDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.text.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.trailingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.trailingIcon)
        }
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.trailingText.isNotEmpty()) imports += deepResourceImports(props.trailingText)
        if (props.trailingText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DropdownMenuItemDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.text.isBlank()) {
            diagnostics +=
                DeepDiagnostic("dropdownMenuItem.text.blank", "DropdownMenuItem text must not be blank", prop = "text")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted DropdownMenuItem. */
    public fun semanticsSpec(props: DropdownMenuItemDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: DropdownMenuItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.sizeIn(minHeightDp = 48f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"DropdownMenuItem\", showBackground = true)\n@Composable\nprivate fun " +
                "DropdownMenuItemDeepPreview() {\n    MaterialTheme {\n" +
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
