
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the Card composable. Filled Material 3 card grouping content.
 *
 * @property onClick Optional click handler name making the card clickable.
 * @property enabled Whether a clickable card is enabled.
 * @property containerColor Card container color.
 * @property contentColor Card content color.
 * @property shape Card shape expression.
 * @property elevationDp Resting elevation in density pixels.
 * @property content Card content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class CardDeepProps(
    val onClick: String = "",
    val enabled: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.surfaceVariant",
    val contentColor: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val shape: String = "MaterialTheme.shapes.medium",
    val elevationDp: Float = 0f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for surfaces components.
 *
 * Emitter for the Card composable: Filled Material 3 card grouping content.
 */
public object CardDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Card"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Card"

    /** Category grouping this component in the catalog. */
    public val category: String = "Surfaces"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Card", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "enabled",
            "containerColor",
            "contentColor",
            "shape",
            "elevationDp",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CardDeepProps = CardDeepProps(content = "Text(\"Card body\", Modifier.padding(16.dp))")

    /** Emits the Card composable call for [props]. */
    public fun emit(
        props: CardDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: CardDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.onClick.isNotEmpty()) args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = CardDefaults.cardColors(" + colorParts.joinToString(", ") + ")"
        if (props.shape != "MaterialTheme.shapes.medium") args += "shape = " + props.shape
        if (props.elevationDp !=
            0f
        ) {
            args +=
                "elevation = CardDefaults.cardElevation(defaultElevation = " + deepDpLiteral(props.elevationDp) + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("Card", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: CardDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.CardDefaults"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.CardDefaults"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceVariant"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        if (props.shape != "MaterialTheme.shapes.medium") imports += "androidx.compose.material3.MaterialTheme"
        if (props.elevationDp != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CardDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic("card.elevation.negative", "Card elevation must not be negative", prop = "elevationDp")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Card. */
    public fun semanticsSpec(props: CardDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: CardDeepProps,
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
            "@Preview(name = \"Card\", showBackground = true)\n@Composable\nprivate fun CardDeepPreview() " +
                "{\n    MaterialTheme {\n" +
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
 * Properties for the ElevatedCard composable. Elevated Material 3 card with shadow.
 *
 * @property onClick Optional click handler name making the card clickable.
 * @property enabled Whether a clickable card is enabled.
 * @property containerColor Card container color.
 * @property contentColor Card content color.
 * @property shape Card shape expression.
 * @property elevationDp Resting elevation in density pixels.
 * @property content Card content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ElevatedCardDeepProps(
    val onClick: String = "",
    val enabled: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainerLow",
    val contentColor: String = "MaterialTheme.colorScheme.onSurface",
    val shape: String = "MaterialTheme.shapes.medium",
    val elevationDp: Float = 1f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ElevatedCard composable: Elevated Material 3 card with shadow. */
public object ElevatedCardDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ElevatedCard"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ElevatedCard"

    /** Category grouping this component in the catalog. */
    public val category: String = "Surfaces"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ElevatedCard", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "enabled",
            "containerColor",
            "contentColor",
            "shape",
            "elevationDp",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ElevatedCardDeepProps =
        ElevatedCardDeepProps(onClick = "onCardClick", content = "Text(\"Elevated\", Modifier.padding(16.dp))")

    /** Emits the ElevatedCard composable call for [props]. */
    public fun emit(
        props: ElevatedCardDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ElevatedCardDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.onClick.isNotEmpty()) args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerLow"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = CardDefaults.elevatedCardColors(" + colorParts.joinToString(", ") + ")"
        }
        if (props.shape != "MaterialTheme.shapes.medium") args += "shape = " + props.shape
        if (props.elevationDp !=
            1f
        ) {
            args +=
                "elevation = CardDefaults.elevatedCardElevation(defaultElevation = " +
                deepDpLiteral(
                    props.elevationDp,
                ) +
                ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("ElevatedCard", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ElevatedCardDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.CardDefaults"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.CardDefaults"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainerLow"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.contentColor)
        if (props.shape != "MaterialTheme.shapes.medium") imports += "androidx.compose.material3.MaterialTheme"
        if (props.elevationDp != 1f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ElevatedCardDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.elevationDp <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "elevatedCard.elevation.negative",
                    "ElevatedCard elevation must not be negative",
                    prop = "elevationDp",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ElevatedCard. */
    public fun semanticsSpec(props: ElevatedCardDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ElevatedCardDeepProps,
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
            "@Preview(name = \"ElevatedCard\", showBackground = true)\n@Composable\nprivate fun " +
                "ElevatedCardDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the OutlinedCard composable. Outlined Material 3 card with a border stroke.
 *
 * @property onClick Optional click handler name making the card clickable.
 * @property enabled Whether a clickable card is enabled.
 * @property containerColor Card container color.
 * @property contentColor Card content color.
 * @property borderWidth Border stroke width.
 * @property borderColor Border stroke color.
 * @property shape Card shape expression.
 * @property content Card content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class OutlinedCardDeepProps(
    val onClick: String = "",
    val enabled: Boolean = true,
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val contentColor: String = "MaterialTheme.colorScheme.onSurface",
    val borderWidth: Float = 1f,
    val borderColor: String = "MaterialTheme.colorScheme.outlineVariant",
    val shape: String = "MaterialTheme.shapes.medium",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the OutlinedCard composable: Outlined Material 3 card with a border stroke. */
public object OutlinedCardDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "OutlinedCard"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "OutlinedCard"

    /** Category grouping this component in the catalog. */
    public val category: String = "Surfaces"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.OutlinedCard", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "enabled",
            "containerColor",
            "contentColor",
            "borderWidth",
            "borderColor",
            "shape",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): OutlinedCardDeepProps =
        OutlinedCardDeepProps(content = "Text(\"Outlined\", Modifier.padding(16.dp))")

    /** Emits the OutlinedCard composable call for [props]. */
    public fun emit(
        props: OutlinedCardDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: OutlinedCardDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.onClick.isNotEmpty()) args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            colorParts +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = CardDefaults.outlinedCardColors(" + colorParts.joinToString(", ") + ")"
        }
        if (props.borderWidth != 1f ||
            props.borderColor != "MaterialTheme.colorScheme.outlineVariant"
        ) {
            args +=
                "border = BorderStroke(" + deepDpLiteral(props.borderWidth) + ", " +
                deepResolveColorExpression(props.borderColor) +
                ")"
        }
        if (props.shape != "MaterialTheme.shapes.medium") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("OutlinedCard", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: OutlinedCardDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.BorderStroke"
        imports += "androidx.compose.ui.unit.dp"
        imports += "androidx.compose.material3.CardDefaults"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.contentColor)
        if (props.borderWidth != 1f) imports += "androidx.compose.ui.unit.dp"
        if (props.borderColor !=
            "MaterialTheme.colorScheme.outlineVariant"
        ) {
            imports += deepColorImports(props.borderColor)
        }
        if (props.shape != "MaterialTheme.shapes.medium") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: OutlinedCardDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.borderWidth <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "outlinedCard.border.negative",
                    "OutlinedCard border width must not be negative",
                    prop = "borderWidth",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted OutlinedCard. */
    public fun semanticsSpec(props: OutlinedCardDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: OutlinedCardDeepProps,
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
            "@Preview(name = \"OutlinedCard\", showBackground = true)\n@Composable\nprivate fun " +
                "OutlinedCardDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Surface composable. Material 3 surface with color, elevation and optional click.
 *
 * @property onClick Optional click handler name making the surface clickable.
 * @property enabled Whether a clickable surface is enabled.
 * @property color Surface color.
 * @property contentColor Content color.
 * @property shape Surface shape expression, empty for a rectangle.
 * @property tonalElevation Tonal elevation in density pixels.
 * @property shadowElevation Shadow elevation in density pixels.
 * @property borderWidth Border stroke width, zero for no border.
 * @property borderColor Border stroke color.
 * @property content Surface content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SurfaceDeepProps(
    val onClick: String = "",
    val enabled: Boolean = true,
    val color: String = "MaterialTheme.colorScheme.surface",
    val contentColor: String = "MaterialTheme.colorScheme.onSurface",
    val shape: String = "",
    val tonalElevation: Float = 0f,
    val shadowElevation: Float = 0f,
    val borderWidth: Float = 0f,
    val borderColor: String = "MaterialTheme.colorScheme.outlineVariant",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Surface composable: Material 3 surface with color, elevation and optional click. */
public object SurfaceDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Surface"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Surface"

    /** Category grouping this component in the catalog. */
    public val category: String = "Surfaces"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Surface", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "onClick",
            "enabled",
            "color",
            "contentColor",
            "shape",
            "tonalElevation",
            "shadowElevation",
            "borderWidth",
            "borderColor",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SurfaceDeepProps =
        SurfaceDeepProps(tonalElevation = 2f, content = "Text(\"Surface\", Modifier.padding(16.dp))")

    /** Emits the Surface composable call for [props]. */
    public fun emit(
        props: SurfaceDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SurfaceDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.onClick.isNotEmpty()) args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.color !=
            "MaterialTheme.colorScheme.surface"
        ) {
            args += "color = " + deepResolveColorExpression(props.color)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        if (props.shape.isNotEmpty()) args += "shape = " + props.shape
        if (props.tonalElevation != 0f) args += "tonalElevation = " + deepDpLiteral(props.tonalElevation)
        if (props.shadowElevation != 0f) args += "shadowElevation = " + deepDpLiteral(props.shadowElevation)
        if (props.borderWidth >
            0f
        ) {
            args +=
                "border = BorderStroke(" + deepDpLiteral(props.borderWidth) + ", " +
                deepResolveColorExpression(props.borderColor) +
                ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("Surface", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SurfaceDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.BorderStroke"
        imports += "androidx.compose.ui.unit.dp"
        if (props.color != "MaterialTheme.colorScheme.surface") imports += deepColorImports(props.color)
        if (props.contentColor != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.contentColor)
        if (props.tonalElevation != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.shadowElevation != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.borderWidth != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.borderColor !=
            "MaterialTheme.colorScheme.outlineVariant"
        ) {
            imports += deepColorImports(props.borderColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SurfaceDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.tonalElevation < 0f ||
            props.shadowElevation < 0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "surface.elevation.negative",
                    "Surface elevation must not be negative",
                    prop = "tonalElevation",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Surface. */
    public fun semanticsSpec(props: SurfaceDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SurfaceDeepProps,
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
            "@Preview(name = \"Surface\", showBackground = true)\n@Composable\nprivate fun " +
                "SurfaceDeepPreview() {\n    MaterialTheme {\n" +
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
