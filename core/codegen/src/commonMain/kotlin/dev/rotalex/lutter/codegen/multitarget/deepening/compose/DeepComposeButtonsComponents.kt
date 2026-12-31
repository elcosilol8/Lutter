
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the Button composable. Filled Material 3 button with optional leading icon.
 *
 * @property onClick Click handler name.
 * @property text Button label text.
 * @property icon Optional leading icon name.
 * @property enabled Whether the button is enabled.
 * @property shape Button shape expression.
 * @property containerColor Container color.
 * @property contentColor Content color.
 * @property elevationDp Resting elevation in density pixels.
 * @property contentPaddingHorizontal Horizontal content padding.
 * @property contentPaddingVertical Vertical content padding.
 * @property content Custom button content overriding text and icon.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ButtonDeepProps(
    val onClick: String,
    val text: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val shape: String = "MaterialTheme.shapes.small",
    val containerColor: String = "MaterialTheme.colorScheme.primary",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimary",
    val elevationDp: Float = 0f,
    val contentPaddingHorizontal: Float = 24f,
    val contentPaddingVertical: Float = 8f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for buttons components.
 *
 * Emitter for the Button composable: Filled Material 3 button with optional leading icon.
 */
public object ButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Button"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Button"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Button", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "text",
            "icon",
            "enabled",
            "shape",
            "containerColor",
            "contentColor",
            "elevationDp",
            "contentPaddingHorizontal",
            "contentPaddingVertical",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ButtonDeepProps = ButtonDeepProps(onClick = "onSaveClick", text = "Save")

    /** Emits the Button composable call for [props]. */
    public fun emit(
        props: ButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.shape != "MaterialTheme.shapes.small") args += "shape = " + props.shape
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimary"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = ButtonDefaults.buttonColors(" + colorParts.joinToString(", ") + ")"
        }
        if (props.elevationDp !=
            0f
        ) {
            args +=
                "elevation = ButtonDefaults.buttonElevation(defaultElevation = " + deepDpLiteral(props.elevationDp) +
                ")"
        }
        if (props.contentPaddingHorizontal != 24f ||
            props.contentPaddingVertical != 8f
        ) {
            args +=
                "contentPadding = PaddingValues(horizontal = " + deepDpLiteral(props.contentPaddingHorizontal) +
                ", vertical = " +
                deepDpLiteral(props.contentPaddingVertical) +
                ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.icon.isNotEmpty() && props.text.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) +
                        ", contentDescription = null)\nSpacer(Modifier.width(8.dp))\nText(" +
                        deepResolveTextExpression(props.text) +
                        ")"
                }

                props.icon.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
                }

                else -> {
                    "Text(" + deepResolveTextExpression(props.text) + ")"
                }
            }
        val code = deepFormatCall("Button", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Spacer"
        imports += "androidx.compose.foundation.layout.width"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.material3.Icon"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.ButtonDefaults"
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.shape != "MaterialTheme.shapes.small") imports += "androidx.compose.material3.MaterialTheme"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.onPrimary") imports += deepColorImports(props.contentColor)
        if (props.elevationDp != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.contentPaddingHorizontal != 24f) imports += "androidx.compose.ui.unit.dp"
        if (props.contentPaddingVertical != 8f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.text.isBlank() &&
            props.content.isBlank()
        ) {
            diagnostics +=
                DeepDiagnostic("button.label.missing", "Button needs a label or custom content", prop = "text")
        }
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "button.elevation.negative",
                    "Button elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Button. */
    public fun semanticsSpec(props: ButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ButtonDeepProps,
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
            "@Preview(name = \"Button\", showBackground = true)\n@Composable\nprivate fun " +
                "ButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the OutlinedButton composable. Outlined Material 3 button for medium emphasis actions.
 *
 * @property onClick Click handler name.
 * @property text Button label text.
 * @property icon Optional leading icon name.
 * @property enabled Whether the button is enabled.
 * @property borderWidth Outline stroke width.
 * @property borderColor Outline stroke color.
 * @property contentColor Content color.
 * @property shape Button shape expression.
 * @property content Custom button content overriding text and icon.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class OutlinedButtonDeepProps(
    val onClick: String,
    val text: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val borderWidth: Float = 1f,
    val borderColor: String = "MaterialTheme.colorScheme.outline",
    val contentColor: String = "MaterialTheme.colorScheme.primary",
    val shape: String = "MaterialTheme.shapes.small",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the OutlinedButton composable: Outlined Material 3 button for medium emphasis actions. */
public object OutlinedButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "OutlinedButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "OutlinedButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.OutlinedButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "text",
            "icon",
            "enabled",
            "borderWidth",
            "borderColor",
            "contentColor",
            "shape",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): OutlinedButtonDeepProps =
        OutlinedButtonDeepProps(onClick = "onCancelClick", text = "Cancel")

    /** Emits the OutlinedButton composable call for [props]. */
    public fun emit(
        props: OutlinedButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: OutlinedButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.borderWidth != 1f ||
            props.borderColor != "MaterialTheme.colorScheme.outline"
        ) {
            args +=
                "border = BorderStroke(" + deepDpLiteral(props.borderWidth) + ", " +
                deepResolveColorExpression(props.borderColor) +
                ")"
        }
        val colorParts = mutableListOf<String>()
        if (props.contentColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = ButtonDefaults.outlinedButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        if (props.shape != "MaterialTheme.shapes.small") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.icon.isNotEmpty() && props.text.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) +
                        ", contentDescription = null)\nSpacer(Modifier.width(8.dp))\nText(" +
                        deepResolveTextExpression(props.text) +
                        ")"
                }

                props.icon.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
                }

                else -> {
                    "Text(" + deepResolveTextExpression(props.text) + ")"
                }
            }
        val code = deepFormatCall("OutlinedButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: OutlinedButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.BorderStroke"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.material3.Icon"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.ButtonDefaults"
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.borderWidth != 1f) imports += "androidx.compose.ui.unit.dp"
        if (props.borderColor != "MaterialTheme.colorScheme.outline") imports += deepColorImports(props.borderColor)
        if (props.contentColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.contentColor)
        if (props.shape != "MaterialTheme.shapes.small") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: OutlinedButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.borderWidth <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "outlinedButton.border.negative",
                    "OutlinedButton border width must not be negative",
                    prop = "borderWidth",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted OutlinedButton. */
    public fun semanticsSpec(props: OutlinedButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: OutlinedButtonDeepProps,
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
            "@Preview(name = \"OutlinedButton\", showBackground = true)\n@Composable\nprivate fun " +
                "OutlinedButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the TextButton composable. Text only Material 3 button for low emphasis actions.
 *
 * @property onClick Click handler name.
 * @property text Button label text.
 * @property icon Optional leading icon name.
 * @property enabled Whether the button is enabled.
 * @property contentColor Content color.
 * @property content Custom button content overriding text and icon.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TextButtonDeepProps(
    val onClick: String,
    val text: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val contentColor: String = "MaterialTheme.colorScheme.primary",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TextButton composable: Text only Material 3 button for low emphasis actions. */
public object TextButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TextButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TextButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TextButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "text",
            "icon",
            "enabled",
            "contentColor",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TextButtonDeepProps =
        TextButtonDeepProps(onClick = "onLearnMoreClick", text = "Learn more")

    /** Emits the TextButton composable call for [props]. */
    public fun emit(
        props: TextButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TextButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.contentColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = ButtonDefaults.textButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.icon.isNotEmpty() && props.text.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) +
                        ", contentDescription = null)\nSpacer(Modifier.width(8.dp))\nText(" +
                        deepResolveTextExpression(props.text) +
                        ")"
                }

                props.icon.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
                }

                else -> {
                    "Text(" + deepResolveTextExpression(props.text) + ")"
                }
            }
        val code = deepFormatCall("TextButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TextButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.ButtonDefaults"
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.contentColor)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TextButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TextButton. */
    public fun semanticsSpec(props: TextButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TextButtonDeepProps,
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
            "@Preview(name = \"TextButton\", showBackground = true)\n@Composable\nprivate fun " +
                "TextButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the ElevatedButton composable. Elevated Material 3 button with shadow.
 *
 * @property onClick Click handler name.
 * @property text Button label text.
 * @property icon Optional leading icon name.
 * @property enabled Whether the button is enabled.
 * @property elevationDp Resting elevation in density pixels.
 * @property pressedElevationDp Elevation while pressed.
 * @property containerColor Container color.
 * @property content Custom button content overriding text and icon.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ElevatedButtonDeepProps(
    val onClick: String,
    val text: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val elevationDp: Float = 1f,
    val pressedElevationDp: Float = 0f,
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainerLow",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ElevatedButton composable: Elevated Material 3 button with shadow. */
public object ElevatedButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ElevatedButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ElevatedButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ElevatedButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "text",
            "icon",
            "enabled",
            "elevationDp",
            "pressedElevationDp",
            "containerColor",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ElevatedButtonDeepProps = ElevatedButtonDeepProps(onClick = "onOpenClick", text = "Open")

    /** Emits the ElevatedButton composable call for [props]. */
    public fun emit(
        props: ElevatedButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ElevatedButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.elevationDp != 1f ||
            props.pressedElevationDp != 0f
        ) {
            args +=
                "elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = " +
                deepDpLiteral(props.elevationDp) +
                ", pressedElevation = " +
                deepDpLiteral(props.pressedElevationDp) +
                ")"
        }
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerLow"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = ButtonDefaults.elevatedButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.icon.isNotEmpty() && props.text.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) +
                        ", contentDescription = null)\nSpacer(Modifier.width(8.dp))\nText(" +
                        deepResolveTextExpression(props.text) +
                        ")"
                }

                props.icon.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
                }

                else -> {
                    "Text(" + deepResolveTextExpression(props.text) + ")"
                }
            }
        val code = deepFormatCall("ElevatedButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ElevatedButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.ButtonDefaults"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.ButtonDefaults"
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.elevationDp != 1f) imports += "androidx.compose.ui.unit.dp"
        if (props.pressedElevationDp != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerLow"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ElevatedButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "elevatedButton.elevation.negative",
                    "ElevatedButton elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ElevatedButton. */
    public fun semanticsSpec(props: ElevatedButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ElevatedButtonDeepProps,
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
            "@Preview(name = \"ElevatedButton\", showBackground = true)\n@Composable\nprivate fun " +
                "ElevatedButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the FilledTonalButton composable. Filled tonal Material 3 button for secondary actions.
 *
 * @property onClick Click handler name.
 * @property text Button label text.
 * @property icon Optional leading icon name.
 * @property enabled Whether the button is enabled.
 * @property containerColor Container color.
 * @property contentColor Content color.
 * @property content Custom button content overriding text and icon.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FilledTonalButtonDeepProps(
    val onClick: String,
    val text: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.secondaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onSecondaryContainer",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FilledTonalButton composable: Filled tonal Material 3 button for secondary actions. */
public object FilledTonalButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FilledTonalButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FilledTonalButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.FilledTonalButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "text",
            "icon",
            "enabled",
            "containerColor",
            "contentColor",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FilledTonalButtonDeepProps =
        FilledTonalButtonDeepProps(onClick = "onShareClick", text = "Share")

    /** Emits the FilledTonalButton composable call for [props]. */
    public fun emit(
        props: FilledTonalButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FilledTonalButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.secondaryContainer"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSecondaryContainer"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = ButtonDefaults.filledTonalButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.icon.isNotEmpty() && props.text.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) +
                        ", contentDescription = null)\nSpacer(Modifier.width(8.dp))\nText(" +
                        deepResolveTextExpression(props.text) +
                        ")"
                }

                props.icon.isNotEmpty() -> {
                    "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
                }

                else -> {
                    "Text(" + deepResolveTextExpression(props.text) + ")"
                }
            }
        val code = deepFormatCall("FilledTonalButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FilledTonalButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.ButtonDefaults"
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.secondaryContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSecondaryContainer"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FilledTonalButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FilledTonalButton. */
    public fun semanticsSpec(props: FilledTonalButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FilledTonalButtonDeepProps,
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
            "@Preview(name = \"FilledTonalButton\", showBackground = true)\n@Composable\nprivate fun " +
                "FilledTonalButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the IconButton composable. Icon only button with a minimum touch target.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property enabled Whether the button is enabled.
 * @property tint Icon tint color.
 * @property size Touch target size in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class IconButtonDeepProps(
    val onClick: String,
    val icon: String,
    val enabled: Boolean = true,
    val tint: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val size: Float = 48f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the IconButton composable: Icon only button with a minimum touch target. */
public object IconButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "IconButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "IconButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.IconButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("onClick", "icon", "enabled", "tint", "size", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): IconButtonDeepProps =
        IconButtonDeepProps(onClick = "onCloseClick", icon = "Close", contentDescription = "Close")

    /** Emits the IconButton composable call for [props]. */
    public fun emit(
        props: IconButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: IconButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.tint !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.tint)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = IconButtonDefaults.iconButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("IconButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: IconButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.IconButtonDefaults"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.tint != "MaterialTheme.colorScheme.onSurfaceVariant") imports += deepColorImports(props.tint)
        if (props.size != 48f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: IconButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.size <
            48f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "iconButton.touchTarget.small",
                    "IconButton touch target should be at least 48dp",
                    prop = "size",
                )
        }
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "iconButton.contentDescription.missing",
                    "IconButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted IconButton. */
    public fun semanticsSpec(props: IconButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: IconButtonDeepProps,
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
            "@Preview(name = \"IconButton\", showBackground = true)\n@Composable\nprivate fun " +
                "IconButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the FilledIconButton composable. Filled icon button, optionally toggleable.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property enabled Whether the button is enabled.
 * @property containerColor Container color.
 * @property contentColor Icon color.
 * @property size Touch target size in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FilledIconButtonDeepProps(
    val onClick: String,
    val icon: String,
    val enabled: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.primary",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimary",
    val size: Float = 48f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FilledIconButton composable: Filled icon button, optionally toggleable. */
public object FilledIconButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FilledIconButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FilledIconButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.FilledIconButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "icon",
            "enabled",
            "containerColor",
            "contentColor",
            "size",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FilledIconButtonDeepProps =
        FilledIconButtonDeepProps(onClick = "onPlayClick", icon = "PlayArrow", contentDescription = "Play")

    /** Emits the FilledIconButton composable call for [props]. */
    public fun emit(
        props: FilledIconButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FilledIconButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimary"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = IconButtonDefaults.filledIconButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("FilledIconButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FilledIconButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.IconButtonDefaults"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.onPrimary") imports += deepColorImports(props.contentColor)
        if (props.size != 48f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FilledIconButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "filledIconButton.contentDescription.missing",
                    "FilledIconButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FilledIconButton. */
    public fun semanticsSpec(props: FilledIconButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FilledIconButtonDeepProps,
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
            "@Preview(name = \"FilledIconButton\", showBackground = true)\n@Composable\nprivate fun " +
                "FilledIconButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the FilledTonalIconButton composable. Filled tonal icon button.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property enabled Whether the button is enabled.
 * @property containerColor Container color.
 * @property contentColor Icon color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FilledTonalIconButtonDeepProps(
    val onClick: String,
    val icon: String,
    val enabled: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.secondaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onSecondaryContainer",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FilledTonalIconButton composable: Filled tonal icon button. */
public object FilledTonalIconButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FilledTonalIconButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FilledTonalIconButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.FilledTonalIconButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "icon",
            "enabled",
            "containerColor",
            "contentColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FilledTonalIconButtonDeepProps =
        FilledTonalIconButtonDeepProps(onClick = "onEditClick", icon = "Edit", contentDescription = "Edit")

    /** Emits the FilledTonalIconButton composable call for [props]. */
    public fun emit(
        props: FilledTonalIconButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FilledTonalIconButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.secondaryContainer"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSecondaryContainer"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = IconButtonDefaults.filledTonalIconButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("FilledTonalIconButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FilledTonalIconButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.IconButtonDefaults"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.secondaryContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSecondaryContainer"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FilledTonalIconButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "filledTonalIconButton.contentDescription.missing",
                    "FilledTonalIconButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FilledTonalIconButton. */
    public fun semanticsSpec(props: FilledTonalIconButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FilledTonalIconButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(48f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"FilledTonalIconButton\", showBackground = true)\n@Composable\nprivate fun " +
                "FilledTonalIconButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the OutlinedIconButton composable. Outlined icon button.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property enabled Whether the button is enabled.
 * @property borderWidth Outline stroke width.
 * @property borderColor Outline stroke color.
 * @property contentColor Icon color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class OutlinedIconButtonDeepProps(
    val onClick: String,
    val icon: String,
    val enabled: Boolean = true,
    val borderWidth: Float = 1f,
    val borderColor: String = "MaterialTheme.colorScheme.outline",
    val contentColor: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the OutlinedIconButton composable: Outlined icon button. */
public object OutlinedIconButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "OutlinedIconButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "OutlinedIconButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.OutlinedIconButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "icon",
            "enabled",
            "borderWidth",
            "borderColor",
            "contentColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): OutlinedIconButtonDeepProps =
        OutlinedIconButtonDeepProps(
            onClick = "onFavoriteClick",
            icon = "FavoriteBorder",
            contentDescription = "Favorite",
        )

    /** Emits the OutlinedIconButton composable call for [props]. */
    public fun emit(
        props: OutlinedIconButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: OutlinedIconButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.borderWidth != 1f ||
            props.borderColor != "MaterialTheme.colorScheme.outline"
        ) {
            args +=
                "border = BorderStroke(" + deepDpLiteral(props.borderWidth) + ", " +
                deepResolveColorExpression(props.borderColor) +
                ")"
        }
        val colorParts = mutableListOf<String>()
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = IconButtonDefaults.outlinedIconButtonColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("OutlinedIconButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: OutlinedIconButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.BorderStroke"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.IconButtonDefaults"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.borderWidth != 1f) imports += "androidx.compose.ui.unit.dp"
        if (props.borderColor != "MaterialTheme.colorScheme.outline") imports += deepColorImports(props.borderColor)
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: OutlinedIconButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.borderWidth <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "outlinedIconButton.border.negative",
                    "OutlinedIconButton border width must not be negative",
                    prop = "borderWidth",
                )
        }
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "outlinedIconButton.contentDescription.missing",
                    "OutlinedIconButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted OutlinedIconButton. */
    public fun semanticsSpec(props: OutlinedIconButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: OutlinedIconButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(48f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"OutlinedIconButton\", showBackground = true)\n@Composable\nprivate fun " +
                "OutlinedIconButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the FloatingActionButton composable. Floating action button for the primary screen action.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property containerColor Container color.
 * @property contentColor Icon color.
 * @property shape Fab shape expression.
 * @property elevationDp Resting elevation in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FloatingActionButtonDeepProps(
    val onClick: String,
    val icon: String,
    val containerColor: String = "MaterialTheme.colorScheme.primaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimaryContainer",
    val shape: String = "MaterialTheme.shapes.large",
    val elevationDp: Float = 6f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FloatingActionButton composable: Floating action button for the primary screen action. */
public object FloatingActionButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FloatingActionButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FloatingActionButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.FloatingActionButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "icon",
            "containerColor",
            "contentColor",
            "shape",
            "elevationDp",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FloatingActionButtonDeepProps =
        FloatingActionButtonDeepProps(onClick = "onCreateClick", icon = "Add", contentDescription = "Create")

    /** Emits the FloatingActionButton composable call for [props]. */
    public fun emit(
        props: FloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FloatingActionButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.large") args += "shape = " + props.shape
        if (props.elevationDp !=
            6f
        ) {
            args +=
                "elevation = FloatingActionButtonDefaults.elevation(defaultElevation = " +
                deepDpLiteral(props.elevationDp) +
                ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("FloatingActionButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FloatingActionButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.FloatingActionButtonDefaults"
        imports += "androidx.compose.ui.unit.dp"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.large") imports += "androidx.compose.material3.MaterialTheme"
        if (props.elevationDp != 6f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FloatingActionButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "fab.elevation.negative",
                    "FloatingActionButton elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "floatingActionButton.contentDescription.missing",
                    "FloatingActionButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FloatingActionButton. */
    public fun semanticsSpec(props: FloatingActionButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(56f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"FloatingActionButton\", showBackground = true)\n@Composable\nprivate fun " +
                "FloatingActionButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the ExtendedFloatingActionButton composable. Extended floating action button with icon and label.
 *
 * @property onClick Click handler name.
 * @property text Fab label text.
 * @property icon Optional leading icon name.
 * @property expanded Whether the label is expanded.
 * @property containerColor Container color.
 * @property contentColor Content color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ExtendedFloatingActionButtonDeepProps(
    val onClick: String,
    val text: String,
    val icon: String = "",
    val expanded: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.primaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimaryContainer",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ExtendedFloatingActionButton composable: Extended floating action button with icon and label. */
public object ExtendedFloatingActionButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ExtendedFloatingActionButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ExtendedFloatingActionButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ExtendedFloatingActionButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "text",
            "icon",
            "expanded",
            "containerColor",
            "contentColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ExtendedFloatingActionButtonDeepProps =
        ExtendedFloatingActionButtonDeepProps(onClick = "onComposeClick", text = "Compose", icon = "Edit")

    /** Emits the ExtendedFloatingActionButton composable call for [props]. */
    public fun emit(
        props: ExtendedFloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ExtendedFloatingActionButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        args += "text = { Text(" + deepResolveTextExpression(props.text) + ") }"
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.expanded != true) args += "expanded = " + props.expanded.toString()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("ExtendedFloatingActionButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ExtendedFloatingActionButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.text.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ExtendedFloatingActionButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.text.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "extendedFab.text.blank",
                    "ExtendedFloatingActionButton text must not be blank",
                    prop = "text",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ExtendedFloatingActionButton. */
    public fun semanticsSpec(props: ExtendedFloatingActionButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ExtendedFloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.sizeIn(minHeightDp = 56f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"ExtendedFloatingActionButton\", showBackground = true)\n@Composable\nprivate " +
                "fun ExtendedFloatingActionButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the SmallFloatingActionButton composable. Small floating action button.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property containerColor Container color.
 * @property contentColor Icon color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SmallFloatingActionButtonDeepProps(
    val onClick: String,
    val icon: String,
    val containerColor: String = "MaterialTheme.colorScheme.primaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimaryContainer",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SmallFloatingActionButton composable: Small floating action button. */
public object SmallFloatingActionButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SmallFloatingActionButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SmallFloatingActionButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SmallFloatingActionButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("onClick", "icon", "containerColor", "contentColor", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SmallFloatingActionButtonDeepProps =
        SmallFloatingActionButtonDeepProps(onClick = "onAddClick", icon = "Add", contentDescription = "Add")

    /** Emits the SmallFloatingActionButton composable call for [props]. */
    public fun emit(
        props: SmallFloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SmallFloatingActionButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("SmallFloatingActionButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SmallFloatingActionButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SmallFloatingActionButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "smallFloatingActionButton.contentDescription.missing",
                    "SmallFloatingActionButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SmallFloatingActionButton. */
    public fun semanticsSpec(props: SmallFloatingActionButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SmallFloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(40f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"SmallFloatingActionButton\", showBackground = true)\n@Composable\nprivate " +
                "fun SmallFloatingActionButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LargeFloatingActionButton composable. Large floating action button.
 *
 * @property onClick Click handler name.
 * @property icon Material icon name.
 * @property containerColor Container color.
 * @property contentColor Icon color.
 * @property shape Fab shape expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LargeFloatingActionButtonDeepProps(
    val onClick: String,
    val icon: String,
    val containerColor: String = "MaterialTheme.colorScheme.primaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimaryContainer",
    val shape: String = "MaterialTheme.shapes.extraLarge",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LargeFloatingActionButton composable: Large floating action button. */
public object LargeFloatingActionButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LargeFloatingActionButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LargeFloatingActionButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.LargeFloatingActionButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "icon",
            "containerColor",
            "contentColor",
            "shape",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LargeFloatingActionButtonDeepProps =
        LargeFloatingActionButtonDeepProps(
            onClick = "onCameraClick",
            icon = "CameraAlt",
            contentDescription = "Take photo",
        )

    /** Emits the LargeFloatingActionButton composable call for [props]. */
    public fun emit(
        props: LargeFloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LargeFloatingActionButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraLarge") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = "Icon(" + deepIconExpression(props.icon) + ", contentDescription = null)"
        val code = deepFormatCall("LargeFloatingActionButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LargeFloatingActionButtonDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onPrimaryContainer"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.extraLarge") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LargeFloatingActionButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentDescription.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "largeFloatingActionButton.contentDescription.missing",
                    "LargeFloatingActionButton is icon only and needs a content description",
                    DeepSeverity.WARNING,
                    "contentDescription",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LargeFloatingActionButton. */
    public fun semanticsSpec(props: LargeFloatingActionButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LargeFloatingActionButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(96f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"LargeFloatingActionButton\", showBackground = true)\n@Composable\nprivate " +
                "fun LargeFloatingActionButtonDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the SegmentedButton composable. One segment of a segmented button row.
 *
 * @property selected Whether this segment is selected.
 * @property onClick Click handler name.
 * @property label Segment label text.
 * @property icon Optional leading icon name shown when selected.
 * @property enabled Whether the segment is enabled.
 * @property shape Segment shape expression from the row item shape helper.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SegmentedButtonDeepProps(
    val selected: Boolean,
    val onClick: String,
    val label: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val shape: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SegmentedButton composable: One segment of a segmented button row. */
public object SegmentedButtonDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SegmentedButton"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SegmentedButton"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SegmentedButton", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("selected", "onClick", "label", "icon", "enabled", "shape", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SegmentedButtonDeepProps =
        SegmentedButtonDeepProps(selected = true, onClick = "onDayClick", label = "Day")

    /** Emits the SegmentedButton composable call for [props]. */
    public fun emit(
        props: SegmentedButtonDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SegmentedButtonDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        if (props.label.isNotEmpty()) args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.shape.isNotEmpty()) args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("SegmentedButton", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SegmentedButtonDeepProps): Set<String> {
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
    public fun validate(props: SegmentedButtonDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SegmentedButton. */
    public fun semanticsSpec(props: SegmentedButtonDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SegmentedButtonDeepProps,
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
            "@Preview(name = \"SegmentedButton\", showBackground = true)\n@Composable\nprivate fun " +
                "SegmentedButtonDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted SegmentedButton owning its selected state locally. */
    public fun emitHoisted(
        props: SegmentedButtonDeepProps,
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
 * Properties for the SingleChoiceSegmentedButtonRow composable. Row of segmented buttons with a single selection.
 *
 * @property options Segment labels in order.
 * @property selectedIndex Index of the selected segment.
 * @property onOptionSelected Selection handler name receiving the index.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SingleChoiceSegmentedButtonRowDeepProps(
    val options: List<String> = emptyList(),
    val selectedIndex: Int = 0,
    val onOptionSelected: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SingleChoiceSegmentedButtonRow composable: Row of segmented buttons with a single selection. */
public object SingleChoiceSegmentedButtonRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SingleChoiceSegmentedButtonRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SingleChoiceSegmentedButtonRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SingleChoiceSegmentedButtonRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("options", "selectedIndex", "onOptionSelected", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SingleChoiceSegmentedButtonRowDeepProps =
        SingleChoiceSegmentedButtonRowDeepProps(
            options = listOf("Day", "Week", "Month"),
            selectedIndex = 1,
            onOptionSelected = "onRangeSelected",
        )

    /** Emits the SingleChoiceSegmentedButtonRow composable call for [props]. */
    public fun emit(
        props: SingleChoiceSegmentedButtonRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SingleChoiceSegmentedButtonRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedIndex"] ?: props.selectedIndex.toString()
        val callbackOverride = overrides["onOptionSelected"]
        val trailing =
            props.options
                .mapIndexed { index, option ->
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onOptionSelected, "onOptionSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "SegmentedButton(selected = " + index + " == " + selectedValue + ", onClick = " + click +
                        ", shape = SegmentedButtonDefaults.itemShape(index = " +
                        index +
                        ", count = " +
                        props.options.size +
                        "), label = { Text(" +
                        deepStringLiteral(option) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("SingleChoiceSegmentedButtonRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SingleChoiceSegmentedButtonRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.SegmentedButton"
        imports += "androidx.compose.material3.SegmentedButtonDefaults"
        imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SingleChoiceSegmentedButtonRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.options.isEmpty()) {
            diagnostics +=
                DeepDiagnostic(
                    "segmentedRow.options.empty",
                    "Segmented button row needs at least one option",
                    prop = "options",
                )
        }
        if (props.selectedIndex !in props.options.indices &&
            props.options.isNotEmpty()
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "segmentedRow.selectedIndex.range",
                    "Selected index must be inside the options range",
                    prop = "options",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SingleChoiceSegmentedButtonRow. */
    public fun semanticsSpec(props: SingleChoiceSegmentedButtonRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SingleChoiceSegmentedButtonRowDeepProps,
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
            "@Preview(name = \"SingleChoiceSegmentedButtonRow\", showBackground = " +
                "true)\n@Composable\nprivate fun SingleChoiceSegmentedButtonRowDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted SingleChoiceSegmentedButtonRow owning its selectedIndex state locally. */
    public fun emitHoisted(
        props: SingleChoiceSegmentedButtonRowDeepProps,
        stateName: String = "selectedIndex",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Int",
                initialValue = props.selectedIndex.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selectedIndex" to stateName, "onOptionSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the MultiChoiceSegmentedButtonRow composable. Row of segmented buttons with multiple selections.
 *
 * @property options Segment labels in order.
 * @property selectedIndices Selected segment indices as text for emission.
 * @property onOptionToggled Toggle handler name receiving the index.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class MultiChoiceSegmentedButtonRowDeepProps(
    val options: List<String> = emptyList(),
    val selectedIndices: List<String> = emptyList(),
    val onOptionToggled: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the MultiChoiceSegmentedButtonRow composable: Row of segmented buttons with multiple selections. */
public object MultiChoiceSegmentedButtonRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "MultiChoiceSegmentedButtonRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "MultiChoiceSegmentedButtonRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Buttons"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.MultiChoiceSegmentedButtonRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("options", "selectedIndices", "onOptionToggled", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MultiChoiceSegmentedButtonRowDeepProps =
        MultiChoiceSegmentedButtonRowDeepProps(
            options = listOf("Bold", "Italic", "Underline"),
            selectedIndices = listOf("0", "2"),
            onOptionToggled = "onFormatToggled",
        )

    /** Emits the MultiChoiceSegmentedButtonRow composable call for [props]. */
    public fun emit(
        props: MultiChoiceSegmentedButtonRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: MultiChoiceSegmentedButtonRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            props.options
                .mapIndexed { index, option ->
                    val checked = props.selectedIndices.any { it.toIntOrNull() == index }
                    "SegmentedButton(checked = " + checked + ", onCheckedChange = { " +
                        deepSanitizeIdentifier(props.onOptionToggled, "onOptionToggled") +
                        "(" +
                        index +
                        ") }, shape = SegmentedButtonDefaults.itemShape(index = " +
                        index +
                        ", count = " +
                        props.options.size +
                        "), label = { Text(" +
                        deepStringLiteral(option) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("MultiChoiceSegmentedButtonRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: MultiChoiceSegmentedButtonRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.SegmentedButton"
        imports += "androidx.compose.material3.SegmentedButtonDefaults"
        imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MultiChoiceSegmentedButtonRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.options.size <
            2
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "multiSegmentedRow.options.tooFew",
                    "Multi choice segmented row needs at least two options",
                    prop = "options",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted MultiChoiceSegmentedButtonRow. */
    public fun semanticsSpec(props: MultiChoiceSegmentedButtonRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: MultiChoiceSegmentedButtonRowDeepProps,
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
            "@Preview(name = \"MultiChoiceSegmentedButtonRow\", showBackground = " +
                "true)\n@Composable\nprivate fun MultiChoiceSegmentedButtonRowDeepPreview() {\n    MaterialTheme {\n" +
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
