/**
 * Deepening Compose emitters for pickers components.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the DatePicker composable. Material 3 date picker with calendar and input modes.
 *
 * @property initialSelectedDateMillis Initially selected date in epoch milliseconds, zero for none.
 * @property showModeToggle Whether the calendar and input mode toggle shows.
 * @property title Picker title text.
 * @property headline Picker headline text.
 * @property containerColor Picker container color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class DatePickerDeepProps(
    val initialSelectedDateMillis: Long = 0L,
    val showModeToggle: Boolean = true,
    val title: String = "",
    val headline: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainerHigh",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the DatePicker composable: Material 3 date picker with calendar and input modes. */
public object DatePickerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "DatePicker"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "DatePicker"

    /** Category grouping this component in the catalog. */
    public val category: String = "Pickers"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.DatePicker", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "initialSelectedDateMillis",
            "showModeToggle",
            "title",
            "headline",
            "containerColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DatePickerDeepProps = DatePickerDeepProps(title = "Select date")

    /** Emits the DatePicker composable call for [props]. */
    public fun emit(
        props: DatePickerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: DatePickerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            "state = rememberDatePickerState(initialSelectedDateMillis = " +
            if (props.initialSelectedDateMillis >
                0L
            ) {
                props.initialSelectedDateMillis.toString() + "L"
            } else {
                "null" + ")"
            }
        if (props.showModeToggle != true) args += "showModeToggle = " + props.showModeToggle.toString()
        if (props.title.isNotEmpty()) args += "title = { Text(" + deepResolveTextExpression(props.title) + ") }"
        if (props.headline.isNotEmpty()) {
            args +=
                "headline = { Text(" + deepResolveTextExpression(props.headline) + ") }"
        }
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerHigh"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = DatePickerDefaults.colors(" + colorParts.joinToString(", ") + ")"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("DatePicker", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: DatePickerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.rememberDatePickerState"
        imports += "androidx.compose.material3.DatePickerDefaults"
        if (props.title.isNotEmpty()) imports += deepResourceImports(props.title)
        if (props.title.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.headline.isNotEmpty()) imports += deepResourceImports(props.headline)
        if (props.headline.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerHigh"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DatePickerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.initialSelectedDateMillis <
            0L
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "datePicker.date.negative",
                    "Selected date must not be negative",
                    prop = "initialSelectedDateMillis",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted DatePicker. */
    public fun semanticsSpec(props: DatePickerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: DatePickerDeepProps,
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
            "@Preview(name = \"DatePicker\", showBackground = true)\n@Composable\nprivate fun " +
                "DatePickerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the DatePickerDialog composable. Dialog hosting a date picker with confirm and dismiss.
 *
 * @property onDismissRequest Dismiss handler name.
 * @property confirmText Confirm button label.
 * @property onConfirm Confirm handler name.
 * @property dismissText Dismiss button label, empty hides the button.
 * @property initialSelectedDateMillis Initially selected date in epoch milliseconds.
 * @property shape Dialog shape expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class DatePickerDialogDeepProps(
    val onDismissRequest: String,
    val confirmText: String,
    val onConfirm: String,
    val dismissText: String = "",
    val initialSelectedDateMillis: Long = 0L,
    val shape: String = "MaterialTheme.shapes.extraLarge",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the DatePickerDialog composable: Dialog hosting a date picker with confirm and dismiss. */
public object DatePickerDialogDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "DatePickerDialog"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "DatePickerDialog"

    /** Category grouping this component in the catalog. */
    public val category: String = "Pickers"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.DatePickerDialog", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onDismissRequest",
            "confirmText",
            "onConfirm",
            "dismissText",
            "initialSelectedDateMillis",
            "shape",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DatePickerDialogDeepProps =
        DatePickerDialogDeepProps(
            onDismissRequest = "onDateDismiss",
            confirmText = "OK",
            onConfirm = "onDateConfirm",
            dismissText = "Cancel",
        )

    /** Emits the DatePickerDialog composable call for [props]. */
    public fun emit(
        props: DatePickerDialogDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: DatePickerDialogDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onDismissRequest = " + deepSanitizeIdentifier(props.onDismissRequest, "onDismissRequest")
        args +=
            "confirmButton = { TextButton(onClick = " + deepSanitizeIdentifier(props.onConfirm, "onConfirm") +
            ") { Text(" +
            deepResolveTextExpression(props.confirmText) +
            ") } }"
        if (props.dismissText.isNotEmpty()) {
            args +=
                "dismissButton = { TextButton(onClick = " +
                deepSanitizeIdentifier(props.onDismissRequest, "onDismissRequest") +
                ") { Text(" +
                deepResolveTextExpression(props.dismissText) +
                ") } }"
        }
        if (props.shape != "MaterialTheme.shapes.extraLarge") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            "DatePicker(state = rememberDatePickerState(initialSelectedDateMillis = " +
                if (props.initialSelectedDateMillis >
                    0L
                ) {
                    props.initialSelectedDateMillis.toString() + "L"
                } else {
                    "null" + "))"
                }
        val code = deepFormatCall("DatePickerDialog", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: DatePickerDialogDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.DatePicker"
        imports += "androidx.compose.material3.TextButton"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.material3.rememberDatePickerState"
        if (props.confirmText.isNotEmpty()) imports += deepResourceImports(props.confirmText)
        if (props.dismissText.isNotEmpty()) imports += deepResourceImports(props.dismissText)
        if (props.shape != "MaterialTheme.shapes.extraLarge") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DatePickerDialogDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.confirmText.isBlank()) {
            diagnostics +=
                DeepDiagnostic("datePickerDialog.confirm.blank", "Confirm text must not be blank", prop = "confirmText")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted DatePickerDialog. */
    public fun semanticsSpec(props: DatePickerDialogDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: DatePickerDialogDeepProps,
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
            "@Preview(name = \"DatePickerDialog\", showBackground = true)\n@Composable\nprivate fun " +
                "DatePickerDialogDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the TimePicker composable. Material 3 time picker dial.
 *
 * @property initialHour Initially selected hour from 0 to 23.
 * @property initialMinute Initially selected minute from 0 to 59.
 * @property is24Hour Whether the dial uses 24 hour format.
 * @property containerColor Picker container color.
 * @property clockDialColor Clock dial color.
 * @property selectorColor Selector color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TimePickerDeepProps(
    val initialHour: Int = 12,
    val initialMinute: Int = 0,
    val is24Hour: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainerHigh",
    val clockDialColor: String = "MaterialTheme.colorScheme.surfaceVariant",
    val selectorColor: String = "MaterialTheme.colorScheme.primary",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TimePicker composable: Material 3 time picker dial. */
public object TimePickerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TimePicker"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TimePicker"

    /** Category grouping this component in the catalog. */
    public val category: String = "Pickers"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TimePicker", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "initialHour",
            "initialMinute",
            "is24Hour",
            "containerColor",
            "clockDialColor",
            "selectorColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TimePickerDeepProps = TimePickerDeepProps(initialHour = 9, initialMinute = 41)

    /** Emits the TimePicker composable call for [props]. */
    public fun emit(
        props: TimePickerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TimePickerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            "state = rememberTimePickerState(initialHour = " + props.initialHour + ", initialMinute = " +
            props.initialMinute +
            ", is24Hour = " +
            props.is24Hour +
            ")"
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerHigh"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.clockDialColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            colorParts +=
                "clockDialColor = " + deepResolveColorExpression(props.clockDialColor)
        }
        if (props.selectorColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "selectorColor = " + deepResolveColorExpression(props.selectorColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = TimePickerDefaults.colors(" + colorParts.joinToString(", ") + ")"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("TimePicker", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TimePickerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.rememberTimePickerState"
        imports += "androidx.compose.material3.TimePickerDefaults"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerHigh"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.clockDialColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            imports += deepColorImports(props.clockDialColor)
        }
        if (props.selectorColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.selectorColor)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TimePickerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.initialHour !in
            0..23
        ) {
            diagnostics +=
                DeepDiagnostic("timePicker.hour.range", "Hour must be between 0 and 23", prop = "initialHour")
        }
        if (props.initialMinute !in
            0..59
        ) {
            diagnostics +=
                DeepDiagnostic("timePicker.minute.range", "Minute must be between 0 and 59", prop = "initialMinute")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TimePicker. */
    public fun semanticsSpec(props: TimePickerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TimePickerDeepProps,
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
            "@Preview(name = \"TimePicker\", showBackground = true)\n@Composable\nprivate fun " +
                "TimePickerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the TimeInput composable. Material 3 time input fields.
 *
 * @property initialHour Initially entered hour from 0 to 23.
 * @property initialMinute Initially entered minute from 0 to 59.
 * @property is24Hour Whether the fields use 24 hour format.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TimeInputDeepProps(
    val initialHour: Int = 12,
    val initialMinute: Int = 0,
    val is24Hour: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TimeInput composable: Material 3 time input fields. */
public object TimeInputDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TimeInput"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TimeInput"

    /** Category grouping this component in the catalog. */
    public val category: String = "Pickers"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TimeInput", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("initialHour", "initialMinute", "is24Hour", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TimeInputDeepProps = TimeInputDeepProps(initialHour = 18, initialMinute = 30)

    /** Emits the TimeInput composable call for [props]. */
    public fun emit(
        props: TimeInputDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TimeInputDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            "state = rememberTimePickerState(initialHour = " + props.initialHour + ", initialMinute = " +
            props.initialMinute +
            ", is24Hour = " +
            props.is24Hour +
            ")"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("TimeInput", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TimeInputDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.rememberTimePickerState"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TimeInputDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.initialHour !in
            0..23
        ) {
            diagnostics +=
                DeepDiagnostic("timeInput.hour.range", "Hour must be between 0 and 23", prop = "initialHour")
        }
        if (props.initialMinute !in
            0..59
        ) {
            diagnostics +=
                DeepDiagnostic("timeInput.minute.range", "Minute must be between 0 and 59", prop = "initialMinute")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TimeInput. */
    public fun semanticsSpec(props: TimeInputDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TimeInputDeepProps,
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
            "@Preview(name = \"TimeInput\", showBackground = true)\n@Composable\nprivate fun " +
                "TimeInputDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the TooltipBox composable. Box showing a tooltip for its content on long press or hover.
 *
 * @property tooltipText Tooltip text.
 * @property richTitle Rich tooltip title, empty for a plain tooltip.
 * @property richActionText Rich tooltip action label.
 * @property onRichAction Rich tooltip action handler name.
 * @property content Anchored content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TooltipBoxDeepProps(
    val tooltipText: String,
    val richTitle: String = "",
    val richActionText: String = "",
    val onRichAction: String = "",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TooltipBox composable: Box showing a tooltip for its content on long press or hover. */
public object TooltipBoxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TooltipBox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TooltipBox"

    /** Category grouping this component in the catalog. */
    public val category: String = "Pickers"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TooltipBox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tooltipText",
            "richTitle",
            "richActionText",
            "onRichAction",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TooltipBoxDeepProps =
        TooltipBoxDeepProps(
            tooltipText = "Add to favorites",
            content = "IconButton(onClick = {}) { Icon(Icons.Filled.Favorite, contentDescription = null) }",
        )

    /** Emits the TooltipBox composable call for [props]. */
    public fun emit(
        props: TooltipBoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TooltipBoxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider()"
        args += "state = rememberTooltipState()"
        args +=
            if (props.richTitle.isEmpty()) {
                "tooltip = { PlainTooltip { Text(" +
                    deepResolveTextExpression(props.tooltipText) +
                    ") } }"
            } else {
                "tooltip = { RichTooltip(title = { Text(" + deepResolveTextExpression(props.richTitle) +
                    ") }, action = { TextButton(onClick = " +
                    deepSanitizeIdentifier(props.onRichAction, "onRichAction") +
                    ") { Text(" +
                    deepResolveTextExpression(props.richActionText) +
                    ") } }) { Text(" +
                    deepResolveTextExpression(props.tooltipText) +
                    ") } }"
            }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("TooltipBox", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TooltipBoxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.ExperimentalMaterial3Api"
        imports += "androidx.compose.material3.PlainTooltip"
        imports += "androidx.compose.material3.RichTooltip"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.material3.TextButton"
        imports += "androidx.compose.material3.TooltipDefaults"
        imports += "androidx.compose.material3.rememberTooltipState"
        if (props.tooltipText.isNotEmpty()) imports += deepResourceImports(props.tooltipText)
        if (props.richTitle.isNotEmpty()) imports += deepResourceImports(props.richTitle)
        if (props.richActionText.isNotEmpty()) imports += deepResourceImports(props.richActionText)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TooltipBoxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.tooltipText.isBlank()) {
            diagnostics +=
                DeepDiagnostic("tooltipBox.text.blank", "Tooltip text must not be blank", prop = "tooltipText")
        }
        if (props.richActionText.isNotEmpty() &&
            props.onRichAction.isEmpty()
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "tooltipBox.action.noHandler",
                    "Rich tooltip action needs a handler",
                    prop = "richActionText",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TooltipBox. */
    public fun semanticsSpec(props: TooltipBoxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TooltipBoxDeepProps,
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
            "@Preview(name = \"TooltipBox\", showBackground = true)\n@Composable\nprivate fun " +
                "TooltipBoxDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the PlainTooltip composable. Plain Material 3 tooltip bubble.
 *
 * @property text Tooltip text.
 * @property containerColor Tooltip container color.
 * @property contentColor Tooltip text color.
 * @property shape Tooltip shape expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class PlainTooltipDeepProps(
    val text: String,
    val containerColor: String = "MaterialTheme.colorScheme.inverseSurface",
    val contentColor: String = "MaterialTheme.colorScheme.inverseOnSurface",
    val shape: String = "MaterialTheme.shapes.extraSmall",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the PlainTooltip composable: Plain Material 3 tooltip bubble. */
public object PlainTooltipDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "PlainTooltip"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "PlainTooltip"

    /** Category grouping this component in the catalog. */
    public val category: String = "Pickers"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.PlainTooltip", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("text", "containerColor", "contentColor", "shape", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): PlainTooltipDeepProps = PlainTooltipDeepProps(text = "Favorite")

    /** Emits the PlainTooltip composable call for [props]. */
    public fun emit(
        props: PlainTooltipDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: PlainTooltipDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.inverseSurface"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.inverseOnSurface"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraSmall") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Text(" + deepResolveTextExpression(props.text) + ")"
        val code = deepFormatCall("PlainTooltip", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: PlainTooltipDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.containerColor !=
            "MaterialTheme.colorScheme.inverseSurface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.inverseOnSurface"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraSmall") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: PlainTooltipDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.text.isBlank()) {
            diagnostics +=
                DeepDiagnostic("plainTooltip.text.blank", "Tooltip text must not be blank", prop = "text")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted PlainTooltip. */
    public fun semanticsSpec(props: PlainTooltipDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: PlainTooltipDeepProps,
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
            "@Preview(name = \"PlainTooltip\", showBackground = true)\n@Composable\nprivate fun " +
                "PlainTooltipDeepPreview() {\n    MaterialTheme {\n" +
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
