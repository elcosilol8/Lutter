/**
 * Deepening Compose emitters for feedback components.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the AlertDialog composable. Modal alert dialog with confirm and dismiss actions.
 *
 * @property onDismissRequest Dismiss handler name.
 * @property confirmText Confirm button label.
 * @property onConfirm Confirm handler name.
 * @property dismissText Dismiss button label, empty hides the button.
 * @property onDismiss Dismiss button handler name.
 * @property title Dialog title text.
 * @property text Dialog body text.
 * @property icon Optional dialog icon name.
 * @property containerColor Dialog container color.
 * @property titleContentColor Title color.
 * @property textContentColor Body text color.
 * @property shape Dialog shape expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class AlertDialogDeepProps(
    val onDismissRequest: String,
    val confirmText: String,
    val onConfirm: String,
    val dismissText: String = "",
    val onDismiss: String = "",
    val title: String = "",
    val text: String = "",
    val icon: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainerHigh",
    val titleContentColor: String = "MaterialTheme.colorScheme.onSurface",
    val textContentColor: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val shape: String = "MaterialTheme.shapes.extraLarge",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the AlertDialog composable: Modal alert dialog with confirm and dismiss actions. */
public object AlertDialogDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "AlertDialog"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "AlertDialog"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.AlertDialog", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onDismissRequest",
            "confirmText",
            "onConfirm",
            "dismissText",
            "onDismiss",
            "title",
            "text",
            "icon",
            "containerColor",
            "titleContentColor",
            "textContentColor",
            "shape",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): AlertDialogDeepProps =
        AlertDialogDeepProps(
            onDismissRequest = "onDialogDismiss",
            confirmText = "Delete",
            onConfirm = "onDeleteConfirm",
            dismissText = "Cancel",
            title = "Delete file?",
            text = "This cannot be undone.",
        )

    /** Emits the AlertDialog composable call for [props]. */
    public fun emit(
        props: AlertDialogDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: AlertDialogDeepProps,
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
                "dismissButton = { TextButton(onClick = " + deepSanitizeIdentifier(props.onDismiss, "onDismiss") +
                ") { Text(" +
                deepResolveTextExpression(props.dismissText) +
                ") } }"
        }
        if (props.title.isNotEmpty()) args += "title = { Text(" + deepResolveTextExpression(props.title) + ") }"
        if (props.text.isNotEmpty()) args += "text = { Text(" + deepResolveTextExpression(props.text) + ") }"
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerHigh"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.titleContentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            args +=
                "titleContentColor = " + deepResolveColorExpression(props.titleContentColor)
        }
        if (props.textContentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            args +=
                "textContentColor = " + deepResolveColorExpression(props.textContentColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraLarge") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("AlertDialog", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: AlertDialogDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.TextButton"
        imports += "androidx.compose.material3.Text"
        if (props.confirmText.isNotEmpty()) imports += deepResourceImports(props.confirmText)
        if (props.dismissText.isNotEmpty()) imports += deepResourceImports(props.dismissText)
        if (props.title.isNotEmpty()) imports += deepResourceImports(props.title)
        if (props.title.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.text.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerHigh"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.titleContentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            imports += deepColorImports(props.titleContentColor)
        }
        if (props.textContentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            imports += deepColorImports(props.textContentColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraLarge") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: AlertDialogDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.confirmText.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "alertDialog.confirm.blank",
                    "AlertDialog confirm text must not be blank",
                    prop = "confirmText",
                )
        }
        if (props.title.isBlank() &&
            props.text.isBlank()
        ) {
            diagnostics +=
                DeepDiagnostic("alertDialog.content.missing", "AlertDialog needs a title or body text", prop = "title")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted AlertDialog. */
    public fun semanticsSpec(props: AlertDialogDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: AlertDialogDeepProps,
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
            "@Preview(name = \"AlertDialog\", showBackground = true)\n@Composable\nprivate fun " +
                "AlertDialogDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Dialog composable. Generic dialog window hosting custom content.
 *
 * @property onDismissRequest Dismiss handler name.
 * @property dismissOnBackPress Whether back press dismisses the dialog.
 * @property dismissOnClickOutside Whether outside clicks dismiss the dialog.
 * @property usePlatformDefaultWidth Whether the platform default width applies.
 * @property content Dialog content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class DialogDeepProps(
    val onDismissRequest: String,
    val dismissOnBackPress: Boolean = true,
    val dismissOnClickOutside: Boolean = true,
    val usePlatformDefaultWidth: Boolean = true,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Dialog composable: Generic dialog window hosting custom content. */
public object DialogDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Dialog"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Dialog"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.ui.window.Dialog", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onDismissRequest",
            "dismissOnBackPress",
            "dismissOnClickOutside",
            "usePlatformDefaultWidth",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DialogDeepProps =
        DialogDeepProps(onDismissRequest = "onDialogDismiss", content = "Surface { Text(\"Custom dialog\") }")

    /** Emits the Dialog composable call for [props]. */
    public fun emit(
        props: DialogDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: DialogDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onDismissRequest = " + deepSanitizeIdentifier(props.onDismissRequest, "onDismissRequest")
        if (!props.dismissOnBackPress ||
            !props.dismissOnClickOutside ||
            !props.usePlatformDefaultWidth
        ) {
            args +=
                "properties = DialogProperties(dismissOnBackPress = " + props.dismissOnBackPress +
                ", dismissOnClickOutside = " +
                props.dismissOnClickOutside +
                ", usePlatformDefaultWidth = " +
                props.usePlatformDefaultWidth +
                ")"
        }
        val trailing = props.content
        val code = deepFormatCall("Dialog", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: DialogDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.ui.window.DialogProperties"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DialogDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.content.isBlank()) {
            diagnostics +=
                DeepDiagnostic("dialog.content.missing", "Dialog needs content", prop = "content")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Dialog. */
    public fun semanticsSpec(props: DialogDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: DialogDeepProps,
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
            "@Preview(name = \"Dialog\", showBackground = true)\n@Composable\nprivate fun " +
                "DialogDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the ModalBottomSheet composable. Modal bottom sheet sliding from the bottom edge.
 *
 * @property onDismissRequest Dismiss handler name.
 * @property containerColor Sheet container color.
 * @property contentColor Sheet content color.
 * @property scrimColor Scrim color behind the sheet.
 * @property shape Sheet shape expression.
 * @property dragHandle Custom drag handle content, empty uses the default handle.
 * @property content Sheet content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ModalBottomSheetDeepProps(
    val onDismissRequest: String,
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainerLow",
    val contentColor: String = "MaterialTheme.colorScheme.onSurface",
    val scrimColor: String = "MaterialTheme.colorScheme.scrim",
    val shape: String = "MaterialTheme.shapes.extraLarge",
    val dragHandle: String = "",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ModalBottomSheet composable: Modal bottom sheet sliding from the bottom edge. */
public object ModalBottomSheetDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ModalBottomSheet"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ModalBottomSheet"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ModalBottomSheet", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onDismissRequest",
            "containerColor",
            "contentColor",
            "scrimColor",
            "shape",
            "dragHandle",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ModalBottomSheetDeepProps =
        ModalBottomSheetDeepProps(onDismissRequest = "onSheetDismiss", content = "Text(\"Sheet content\")")

    /** Emits the ModalBottomSheet composable call for [props]. */
    public fun emit(
        props: ModalBottomSheetDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ModalBottomSheetDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onDismissRequest = " + deepSanitizeIdentifier(props.onDismissRequest, "onDismissRequest")
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerLow"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (props.scrimColor !=
            "MaterialTheme.colorScheme.scrim"
        ) {
            args += "scrimColor = " + deepResolveColorExpression(props.scrimColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraLarge") args += "shape = " + props.shape
        if (props.dragHandle.isNotEmpty()) args += "dragHandle = { " + props.dragHandle + " }"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("ModalBottomSheet", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ModalBottomSheetDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerLow"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.contentColor)
        if (props.scrimColor != "MaterialTheme.colorScheme.scrim") imports += deepColorImports(props.scrimColor)
        if (props.shape != "MaterialTheme.shapes.extraLarge") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ModalBottomSheetDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.content.isBlank()) {
            diagnostics +=
                DeepDiagnostic("modalBottomSheet.content.missing", "ModalBottomSheet needs content", prop = "content")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ModalBottomSheet. */
    public fun semanticsSpec(props: ModalBottomSheetDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ModalBottomSheetDeepProps,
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
            "@Preview(name = \"ModalBottomSheet\", showBackground = true)\n@Composable\nprivate fun " +
                "ModalBottomSheetDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Snackbar composable. Snackbar message with an optional action.
 *
 * @property message Snackbar message text.
 * @property actionLabel Action label, empty hides the action.
 * @property onAction Action handler name.
 * @property withDismissAction Whether a dismiss icon is shown.
 * @property onDismiss Dismiss handler name.
 * @property containerColor Snackbar container color.
 * @property contentColor Message color.
 * @property actionContentColor Action label color.
 * @property shape Snackbar shape expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SnackbarDeepProps(
    val message: String,
    val actionLabel: String = "",
    val onAction: String = "",
    val withDismissAction: Boolean = false,
    val onDismiss: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.inverseSurface",
    val contentColor: String = "MaterialTheme.colorScheme.inverseOnSurface",
    val actionContentColor: String = "MaterialTheme.colorScheme.inversePrimary",
    val shape: String = "MaterialTheme.shapes.small",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Snackbar composable: Snackbar message with an optional action. */
public object SnackbarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Snackbar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Snackbar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Snackbar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "message",
            "actionLabel",
            "onAction",
            "withDismissAction",
            "onDismiss",
            "containerColor",
            "contentColor",
            "actionContentColor",
            "shape",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SnackbarDeepProps =
        SnackbarDeepProps(
            message = "Message sent",
            actionLabel = "Undo",
            onAction = "onUndoClick",
            withDismissAction = true,
        )

    /** Emits the Snackbar composable call for [props]. */
    public fun emit(
        props: SnackbarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SnackbarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.actionLabel.isNotEmpty()) {
            args +=
                "action = { TextButton(onClick = " + deepSanitizeIdentifier(props.onAction, "onAction") + ") { Text(" +
                deepResolveTextExpression(props.actionLabel) +
                ") } }"
        }
        if (props.withDismissAction) {
            args +=
                "dismissAction = { IconButton(onClick = " + deepSanitizeIdentifier(props.onDismiss, "onDismiss") +
                ") { Icon(Icons.Filled.Close, contentDescription = \"Dismiss\") } }"
        }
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
        if (props.actionContentColor !=
            "MaterialTheme.colorScheme.inversePrimary"
        ) {
            args +=
                "actionContentColor = " + deepResolveColorExpression(props.actionContentColor)
        }
        if (props.shape != "MaterialTheme.shapes.small") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Text(" + deepResolveTextExpression(props.message) + ")"
        val code = deepFormatCall("Snackbar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SnackbarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.TextButton"
        imports += "androidx.compose.material3.Text"
        if (props.message.isNotEmpty()) imports += deepResourceImports(props.message)
        if (props.actionLabel.isNotEmpty()) imports += deepResourceImports(props.actionLabel)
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
        if (props.actionContentColor !=
            "MaterialTheme.colorScheme.inversePrimary"
        ) {
            imports += deepColorImports(props.actionContentColor)
        }
        if (props.shape != "MaterialTheme.shapes.small") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SnackbarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.message.isBlank()) {
            diagnostics +=
                DeepDiagnostic("snackbar.message.blank", "Snackbar message must not be blank", prop = "message")
        }
        if (props.actionLabel.isNotEmpty() &&
            props.onAction.isEmpty()
        ) {
            diagnostics +=
                DeepDiagnostic("snackbar.action.noHandler", "Snackbar action needs a handler", prop = "actionLabel")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Snackbar. */
    public fun semanticsSpec(props: SnackbarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SnackbarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.padding(12f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Snackbar\", showBackground = true)\n@Composable\nprivate fun " +
                "SnackbarDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the SnackbarHost composable. Host displaying snackbars from a snackbar host state.
 *
 * @property hostStateName Snackbar host state expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SnackbarHostDeepProps(
    val hostStateName: String = "snackbarHostState",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SnackbarHost composable: Host displaying snackbars from a snackbar host state. */
public object SnackbarHostDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SnackbarHost"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SnackbarHost"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SnackbarHost", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> = listOf("hostStateName", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SnackbarHostDeepProps = SnackbarHostDeepProps()

    /** Emits the SnackbarHost composable call for [props]. */
    public fun emit(
        props: SnackbarHostDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SnackbarHostDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.hostStateName != "snackbarHostState") args += "hostState = " + props.hostStateName
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("SnackbarHost", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SnackbarHostDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SnackbarHostDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.hostStateName.isBlank()) {
            diagnostics +=
                DeepDiagnostic("snackbarHost.state.blank", "SnackbarHost needs a host state", prop = "hostStateName")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SnackbarHost. */
    public fun semanticsSpec(props: SnackbarHostDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SnackbarHostDeepProps,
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
            "@Preview(name = \"SnackbarHost\", showBackground = true)\n@Composable\nprivate fun " +
                "SnackbarHostDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LinearProgressIndicator composable. Linear progress indicator, determinate or indeterminate.
 *
 * @property progress Progress from zero to one, negative for indeterminate.
 * @property color Indicator color.
 * @property trackColor Track color.
 * @property strokeCap Stroke cap of the indicator ends.
 * @property gapSize Gap between the indicator and the track stop.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LinearProgressIndicatorDeepProps(
    val progress: Float = -1f,
    val color: String = "MaterialTheme.colorScheme.primary",
    val trackColor: String = "MaterialTheme.colorScheme.surfaceVariant",
    val strokeCap: String = "",
    val gapSize: Float = 4f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LinearProgressIndicator composable: Linear progress indicator, determinate or indeterminate. */
public object LinearProgressIndicatorDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LinearProgressIndicator"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LinearProgressIndicator"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.LinearProgressIndicator", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("progress", "color", "trackColor", "strokeCap", "gapSize", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LinearProgressIndicatorDeepProps = LinearProgressIndicatorDeepProps(progress = 0.65f)

    /** Emits the LinearProgressIndicator composable call for [props]. */
    public fun emit(
        props: LinearProgressIndicatorDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LinearProgressIndicatorDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.progress >= 0f) args += "progress = { " + deepFloatLiteral(props.progress) + " }"
        if (props.color !=
            "MaterialTheme.colorScheme.primary"
        ) {
            args += "color = " + deepResolveColorExpression(props.color)
        }
        if (props.trackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            args +=
                "trackColor = " + deepResolveColorExpression(props.trackColor)
        }
        if (props.strokeCap.isNotEmpty()) args += "strokeCap = " + props.strokeCap
        if (props.gapSize != 4f) args += "gapSize = " + deepDpLiteral(props.gapSize)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("LinearProgressIndicator", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LinearProgressIndicatorDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.color != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.color)
        if (props.trackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            imports += deepColorImports(props.trackColor)
        }
        if (props.strokeCap.isNotEmpty()) imports += "androidx.compose.ui.graphics.StrokeCap"
        if (props.gapSize != 4f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LinearProgressIndicatorDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.strokeCap.isNotEmpty() &&
            props.strokeCap !in setOf("StrokeCap.Round", "StrokeCap.Butt", "StrokeCap.Square")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "linearProgressIndicator.strokeCap.enum",
                    "LinearProgressIndicator strokeCap must be one of the supported values",
                    prop = "strokeCap",
                )
        }
        if (props.progress >
            1f
        ) {
            diagnostics +=
                DeepDiagnostic("linearProgress.progress.range", "Progress must not exceed 1", prop = "progress")
        }
        if (props.gapSize <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic("linearProgress.gap.negative", "Gap size must not be negative", prop = "gapSize")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LinearProgressIndicator. */
    public fun semanticsSpec(props: LinearProgressIndicatorDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = if (props.progress < 0f) "Loading" else deepProgressStateDescription(props.progress),
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LinearProgressIndicatorDeepProps,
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
            "@Preview(name = \"LinearProgressIndicator\", showBackground = true)\n@Composable\nprivate fun " +
                "LinearProgressIndicatorDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the CircularProgressIndicator composable. Circular progress indicator, determinate or indeterminate.
 *
 * @property progress Progress from zero to one, negative for indeterminate.
 * @property color Indicator color.
 * @property trackColor Track color.
 * @property strokeWidth Stroke width in density pixels.
 * @property strokeCap Stroke cap of the indicator ends.
 * @property size Indicator diameter in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class CircularProgressIndicatorDeepProps(
    val progress: Float = -1f,
    val color: String = "MaterialTheme.colorScheme.primary",
    val trackColor: String = "MaterialTheme.colorScheme.surfaceVariant",
    val strokeWidth: Float = 4f,
    val strokeCap: String = "",
    val size: Float = 48f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the CircularProgressIndicator composable: Circular progress indicator, determinate or indeterminate. */
public object CircularProgressIndicatorDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "CircularProgressIndicator"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "CircularProgressIndicator"

    /** Category grouping this component in the catalog. */
    public val category: String = "Feedback"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.CircularProgressIndicator", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "progress",
            "color",
            "trackColor",
            "strokeWidth",
            "strokeCap",
            "size",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CircularProgressIndicatorDeepProps = CircularProgressIndicatorDeepProps(progress = 0.3f)

    /** Emits the CircularProgressIndicator composable call for [props]. */
    public fun emit(
        props: CircularProgressIndicatorDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: CircularProgressIndicatorDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.progress >= 0f) args += "progress = { " + deepFloatLiteral(props.progress) + " }"
        if (props.color !=
            "MaterialTheme.colorScheme.primary"
        ) {
            args += "color = " + deepResolveColorExpression(props.color)
        }
        if (props.trackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            args +=
                "trackColor = " + deepResolveColorExpression(props.trackColor)
        }
        if (props.strokeWidth != 4f) args += "strokeWidth = " + deepDpLiteral(props.strokeWidth)
        if (props.strokeCap.isNotEmpty()) args += "strokeCap = " + props.strokeCap
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("CircularProgressIndicator", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: CircularProgressIndicatorDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.color != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.color)
        if (props.trackColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            imports += deepColorImports(props.trackColor)
        }
        if (props.strokeWidth != 4f) imports += "androidx.compose.ui.unit.dp"
        if (props.strokeCap.isNotEmpty()) imports += "androidx.compose.ui.graphics.StrokeCap"
        if (props.size != 48f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CircularProgressIndicatorDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.strokeCap.isNotEmpty() &&
            props.strokeCap !in setOf("StrokeCap.Round", "StrokeCap.Butt", "StrokeCap.Square")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "circularProgressIndicator.strokeCap.enum",
                    "CircularProgressIndicator strokeCap must be one of the supported values",
                    prop = "strokeCap",
                )
        }
        if (props.progress >
            1f
        ) {
            diagnostics +=
                DeepDiagnostic("circularProgress.progress.range", "Progress must not exceed 1", prop = "progress")
        }
        if (props.strokeWidth <=
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "circularProgress.stroke.positive",
                    "Stroke width must be positive",
                    prop = "strokeWidth",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted CircularProgressIndicator. */
    public fun semanticsSpec(props: CircularProgressIndicatorDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = if (props.progress < 0f) "Loading" else deepProgressStateDescription(props.progress),
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: CircularProgressIndicatorDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(props.size)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"CircularProgressIndicator\", showBackground = true)\n@Composable\nprivate " +
                "fun CircularProgressIndicatorDeepPreview() {\n    MaterialTheme {\n" +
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
