
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the Column composable. Vertical stack of children with arrangement and alignment.
 *
 * @property verticalArrangement Main axis arrangement, or a spacedBy expression.
 * @property gap Space between children, emitted as spacedBy arrangement.
 * @property horizontalAlignment Cross axis alignment of children.
 * @property scrollable Whether the column scrolls vertically.
 * @property content Column children code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ColumnDeepProps(
    val verticalArrangement: String = "",
    val gap: Float = 0f,
    val horizontalAlignment: String = "",
    val scrollable: Boolean = false,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for layout components.
 *
 * Emitter for the Column composable: Vertical stack of children with arrangement and alignment.
 */
public object ColumnDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Column"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Column"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.Column", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "verticalArrangement",
            "gap",
            "horizontalAlignment",
            "scrollable",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ColumnDeepProps = ColumnDeepProps(gap = 8f, content = "Text(\"First\")\nText(\"Second\")")

    /** Emits the Column composable call for [props]. */
    public fun emit(
        props: ColumnDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ColumnDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.verticalArrangement.isNotEmpty()) args += "verticalArrangement = " + props.verticalArrangement
        if (props.verticalArrangement.isEmpty() &&
            props.gap > 0f
        ) {
            args += "verticalArrangement = Arrangement.spacedBy(" + deepDpLiteral(props.gap) + ")"
        }
        if (props.horizontalAlignment.isNotEmpty()) args += "horizontalAlignment = " + props.horizontalAlignment
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("Column", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ColumnDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Arrangement"
        imports += "androidx.compose.foundation.rememberScrollState"
        imports += "androidx.compose.foundation.verticalScroll"
        imports += "androidx.compose.ui.unit.dp"
        if (props.verticalArrangement.isNotEmpty()) imports += "androidx.compose.foundation.layout.Arrangement"
        if (props.gap != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.horizontalAlignment.isNotEmpty()) imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ColumnDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.verticalArrangement.isNotEmpty() &&
            props.verticalArrangement !in
            setOf(
                "Arrangement.Top",
                "Arrangement.Bottom",
                "Arrangement.Center",
                "Arrangement.SpaceBetween",
                "Arrangement.SpaceAround",
                "Arrangement.SpaceEvenly",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "column.verticalArrangement.enum",
                    "Column verticalArrangement must be one of the supported values",
                    prop = "verticalArrangement",
                )
        }
        if (props.horizontalAlignment.isNotEmpty() &&
            props.horizontalAlignment !in setOf("Alignment.Start", "Alignment.CenterHorizontally", "Alignment.End")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "column.horizontalAlignment.enum",
                    "Column horizontalAlignment must be one of the supported values",
                    prop = "horizontalAlignment",
                )
        }
        if (props.gap <
            0f
        ) {
            diagnostics += DeepDiagnostic("column.gap.negative", "Column gap must not be negative", prop = "gap")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Column. */
    public fun semanticsSpec(props: ColumnDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ColumnDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        builder.padding(16f)
        if (props.scrollable) builder.scroll(vertical = true)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Column\", showBackground = true)\n@Composable\nprivate fun " +
                "ColumnDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Row composable. Horizontal stack of children with arrangement and alignment.
 *
 * @property horizontalArrangement Main axis arrangement, or a spacedBy expression.
 * @property gap Space between children, emitted as spacedBy arrangement.
 * @property verticalAlignment Cross axis alignment of children.
 * @property scrollable Whether the row scrolls horizontally.
 * @property content Row children code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class RowDeepProps(
    val horizontalArrangement: String = "",
    val gap: Float = 0f,
    val verticalAlignment: String = "",
    val scrollable: Boolean = false,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Row composable: Horizontal stack of children with arrangement and alignment. */
public object RowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Row"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Row"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.Row", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "horizontalArrangement",
            "gap",
            "verticalAlignment",
            "scrollable",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RowDeepProps =
        RowDeepProps(
            gap = 12f,
            verticalAlignment = "Alignment.CenterVertically",
            content = "Text(\"Left\")\nText(\"Right\")",
        )

    /** Emits the Row composable call for [props]. */
    public fun emit(
        props: RowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: RowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.horizontalArrangement.isNotEmpty()) args += "horizontalArrangement = " + props.horizontalArrangement
        if (props.horizontalArrangement.isEmpty() &&
            props.gap > 0f
        ) {
            args += "horizontalArrangement = Arrangement.spacedBy(" + deepDpLiteral(props.gap) + ")"
        }
        if (props.verticalAlignment.isNotEmpty()) args += "verticalAlignment = " + props.verticalAlignment
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("Row", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: RowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Arrangement"
        imports += "androidx.compose.foundation.rememberScrollState"
        imports += "androidx.compose.foundation.horizontalScroll"
        imports += "androidx.compose.ui.unit.dp"
        if (props.horizontalArrangement.isNotEmpty()) imports += "androidx.compose.foundation.layout.Arrangement"
        if (props.gap != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.verticalAlignment.isNotEmpty()) imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.horizontalArrangement.isNotEmpty() &&
            props.horizontalArrangement !in
            setOf(
                "Arrangement.Start",
                "Arrangement.End",
                "Arrangement.Center",
                "Arrangement.SpaceBetween",
                "Arrangement.SpaceAround",
                "Arrangement.SpaceEvenly",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "row.horizontalArrangement.enum",
                    "Row horizontalArrangement must be one of the supported values",
                    prop = "horizontalArrangement",
                )
        }
        if (props.verticalAlignment.isNotEmpty() &&
            props.verticalAlignment !in setOf("Alignment.Top", "Alignment.CenterVertically", "Alignment.Bottom")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "row.verticalAlignment.enum",
                    "Row verticalAlignment must be one of the supported values",
                    prop = "verticalAlignment",
                )
        }
        if (props.gap <
            0f
        ) {
            diagnostics += DeepDiagnostic("row.gap.negative", "Row gap must not be negative", prop = "gap")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Row. */
    public fun semanticsSpec(props: RowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: RowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxWidth()
        if (props.scrollable) builder.scroll(vertical = false)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Row\", showBackground = true)\n@Composable\nprivate fun RowDeepPreview() {\n " +
                "   MaterialTheme {\n" +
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
 * Properties for the Box composable. Overlapping children aligned inside a box.
 *
 * @property contentAlignment Default alignment of children.
 * @property propagateMinConstraints Whether minimum constraints propagate to children.
 * @property content Box children code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class BoxDeepProps(
    val contentAlignment: String = "Alignment.TopStart",
    val propagateMinConstraints: Boolean = false,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Box composable: Overlapping children aligned inside a box. */
public object BoxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Box"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Box"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.Box", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("contentAlignment", "propagateMinConstraints", "content", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): BoxDeepProps =
        BoxDeepProps(contentAlignment = "Alignment.Center", content = "Text(\"Centered\")")

    /** Emits the Box composable call for [props]. */
    public fun emit(
        props: BoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: BoxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.contentAlignment != "Alignment.TopStart") args += "contentAlignment = " + props.contentAlignment
        if (props.propagateMinConstraints !=
            false
        ) {
            args += "propagateMinConstraints = " + props.propagateMinConstraints.toString()
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("Box", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: BoxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.contentAlignment != "Alignment.TopStart") imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: BoxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentAlignment !in
            setOf(
                "Alignment.TopStart",
                "Alignment.TopCenter",
                "Alignment.TopEnd",
                "Alignment.CenterStart",
                "Alignment.Center",
                "Alignment.CenterEnd",
                "Alignment.BottomStart",
                "Alignment.BottomCenter",
                "Alignment.BottomEnd",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "box.contentAlignment.enum",
                    "Box contentAlignment must be one of the supported values",
                    prop = "contentAlignment",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Box. */
    public fun semanticsSpec(props: BoxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: BoxDeepProps,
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
            "@Preview(name = \"Box\", showBackground = true)\n@Composable\nprivate fun BoxDeepPreview() {\n " +
                "   MaterialTheme {\n" +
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
 * Properties for the BoxWithConstraints composable. Box exposing its incoming constraints to decide layout.
 *
 * @property contentAlignment Default alignment of children.
 * @property content Children code receiving maxWidth and maxHeight in scope.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class BoxWithConstraintsDeepProps(
    val contentAlignment: String = "Alignment.TopStart",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the BoxWithConstraints composable: Box exposing its incoming constraints to decide layout. */
public object BoxWithConstraintsDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "BoxWithConstraints"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "BoxWithConstraints"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.BoxWithConstraints", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("contentAlignment", "content", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): BoxWithConstraintsDeepProps =
        BoxWithConstraintsDeepProps(content = "if (maxWidth > 600.dp) Text(\"Wide\") else Text(\"Narrow\")")

    /** Emits the BoxWithConstraints composable call for [props]. */
    public fun emit(
        props: BoxWithConstraintsDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: BoxWithConstraintsDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.contentAlignment != "Alignment.TopStart") args += "contentAlignment = " + props.contentAlignment
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("BoxWithConstraints", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: BoxWithConstraintsDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.contentAlignment != "Alignment.TopStart") imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: BoxWithConstraintsDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentAlignment !in
            setOf("Alignment.TopStart", "Alignment.Center", "Alignment.BottomEnd")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "boxWithConstraints.contentAlignment.enum",
                    "BoxWithConstraints contentAlignment must be one of the supported values",
                    prop = "contentAlignment",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted BoxWithConstraints. */
    public fun semanticsSpec(props: BoxWithConstraintsDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: BoxWithConstraintsDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxSize()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"BoxWithConstraints\", showBackground = true)\n@Composable\nprivate fun " +
                "BoxWithConstraintsDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the FlowRow composable. Row wrapping children onto following lines when space runs out.
 *
 * @property horizontalArrangement Arrangement inside each line.
 * @property verticalArrangement Arrangement of the lines themselves.
 * @property maxItemsInEachRow Maximum items per line.
 * @property maxLines Maximum number of lines.
 * @property content Flow children code, typically chips.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FlowRowDeepProps(
    val horizontalArrangement: String = "",
    val verticalArrangement: String = "",
    val maxItemsInEachRow: Int = Int.MAX_VALUE,
    val maxLines: Int = Int.MAX_VALUE,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FlowRow composable: Row wrapping children onto following lines when space runs out. */
public object FlowRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FlowRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FlowRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.FlowRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "horizontalArrangement",
            "verticalArrangement",
            "maxItemsInEachRow",
            "maxLines",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FlowRowDeepProps = FlowRowDeepProps(maxItemsInEachRow = 3, content = "Text(\"Tag\")")

    /** Emits the FlowRow composable call for [props]. */
    public fun emit(
        props: FlowRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FlowRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.horizontalArrangement.isNotEmpty()) args += "horizontalArrangement = " + props.horizontalArrangement
        if (props.verticalArrangement.isNotEmpty()) args += "verticalArrangement = " + props.verticalArrangement
        if (props.maxItemsInEachRow !=
            Int.MAX_VALUE
        ) {
            args += "maxItemsInEachRow = " + props.maxItemsInEachRow.toString()
        }
        if (props.maxLines != Int.MAX_VALUE) args += "maxLines = " + props.maxLines.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("FlowRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FlowRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.horizontalArrangement.isNotEmpty()) imports += "androidx.compose.foundation.layout.Arrangement"
        if (props.verticalArrangement.isNotEmpty()) imports += "androidx.compose.foundation.layout.Arrangement"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FlowRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.horizontalArrangement.isNotEmpty() &&
            props.horizontalArrangement !in
            setOf("Arrangement.Start", "Arrangement.Center", "Arrangement.End", "Arrangement.SpaceBetween")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "flowRow.horizontalArrangement.enum",
                    "FlowRow horizontalArrangement must be one of the supported values",
                    prop = "horizontalArrangement",
                )
        }
        if (props.verticalArrangement.isNotEmpty() &&
            props.verticalArrangement !in setOf("Arrangement.Top", "Arrangement.Center", "Arrangement.Bottom")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "flowRow.verticalArrangement.enum",
                    "FlowRow verticalArrangement must be one of the supported values",
                    prop = "verticalArrangement",
                )
        }
        if (props.maxItemsInEachRow <
            1
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "flowRow.maxItems.positive",
                    "FlowRow maxItemsInEachRow must be positive",
                    prop = "maxItemsInEachRow",
                )
        }
        if (props.maxLines <
            1
        ) {
            diagnostics +=
                DeepDiagnostic("flowRow.maxLines.positive", "FlowRow maxLines must be positive", prop = "maxLines")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FlowRow. */
    public fun semanticsSpec(props: FlowRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FlowRowDeepProps,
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
            "@Preview(name = \"FlowRow\", showBackground = true)\n@Composable\nprivate fun " +
                "FlowRowDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the FlowColumn composable. Column wrapping children onto following columns when space runs out.
 *
 * @property verticalArrangement Arrangement inside each column.
 * @property horizontalArrangement Arrangement of the columns themselves.
 * @property maxItemsInEachColumn Maximum items per column.
 * @property maxLines Maximum number of columns.
 * @property content Flow children code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class FlowColumnDeepProps(
    val verticalArrangement: String = "",
    val horizontalArrangement: String = "",
    val maxItemsInEachColumn: Int = Int.MAX_VALUE,
    val maxLines: Int = Int.MAX_VALUE,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the FlowColumn composable: Column wrapping children onto following columns when space runs out. */
public object FlowColumnDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "FlowColumn"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "FlowColumn"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.FlowColumn", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "verticalArrangement",
            "horizontalArrangement",
            "maxItemsInEachColumn",
            "maxLines",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FlowColumnDeepProps =
        FlowColumnDeepProps(maxItemsInEachColumn = 4, content = "Text(\"Item\")")

    /** Emits the FlowColumn composable call for [props]. */
    public fun emit(
        props: FlowColumnDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: FlowColumnDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.verticalArrangement.isNotEmpty()) args += "verticalArrangement = " + props.verticalArrangement
        if (props.horizontalArrangement.isNotEmpty()) args += "horizontalArrangement = " + props.horizontalArrangement
        if (props.maxItemsInEachColumn !=
            Int.MAX_VALUE
        ) {
            args += "maxItemsInEachColumn = " + props.maxItemsInEachColumn.toString()
        }
        if (props.maxLines != Int.MAX_VALUE) args += "maxLines = " + props.maxLines.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("FlowColumn", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: FlowColumnDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.verticalArrangement.isNotEmpty()) imports += "androidx.compose.foundation.layout.Arrangement"
        if (props.horizontalArrangement.isNotEmpty()) imports += "androidx.compose.foundation.layout.Arrangement"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FlowColumnDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.verticalArrangement.isNotEmpty() &&
            props.verticalArrangement !in
            setOf("Arrangement.Top", "Arrangement.Center", "Arrangement.Bottom", "Arrangement.SpaceBetween")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "flowColumn.verticalArrangement.enum",
                    "FlowColumn verticalArrangement must be one of the supported values",
                    prop = "verticalArrangement",
                )
        }
        if (props.horizontalArrangement.isNotEmpty() &&
            props.horizontalArrangement !in setOf("Arrangement.Start", "Arrangement.Center", "Arrangement.End")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "flowColumn.horizontalArrangement.enum",
                    "FlowColumn horizontalArrangement must be one of the supported values",
                    prop = "horizontalArrangement",
                )
        }
        if (props.maxItemsInEachColumn <
            1
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "flowColumn.maxItems.positive",
                    "FlowColumn maxItemsInEachColumn must be positive",
                    prop = "maxItemsInEachColumn",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted FlowColumn. */
    public fun semanticsSpec(props: FlowColumnDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: FlowColumnDeepProps,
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
            "@Preview(name = \"FlowColumn\", showBackground = true)\n@Composable\nprivate fun " +
                "FlowColumnDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the ConstraintLayout composable. Constraint based layout positioning children by references.
 *
 * @property content Children code creating references and constraining them.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ConstraintLayoutDeepProps(
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ConstraintLayout composable: Constraint based layout positioning children by references. */
public object ConstraintLayoutDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ConstraintLayout"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ConstraintLayout"

    /** Category grouping this component in the catalog. */
    public val category: String = "Layout"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.constraintlayout.compose.ConstraintLayout", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> = listOf("content", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ConstraintLayoutDeepProps =
        ConstraintLayoutDeepProps(
            content =
                "val title = createRef()\nText(\"Title\", Modifier.constrainAs(title) { " +
                    "top.linkTo(parent.top) })",
        )

    /** Emits the ConstraintLayout composable call for [props]. */
    public fun emit(
        props: ConstraintLayoutDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ConstraintLayoutDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("ConstraintLayout", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ConstraintLayoutDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ConstraintLayoutDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ConstraintLayout. */
    public fun semanticsSpec(props: ConstraintLayoutDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ConstraintLayoutDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxSize()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"ConstraintLayout\", showBackground = true)\n@Composable\nprivate fun " +
                "ConstraintLayoutDeepPreview() {\n    MaterialTheme {\n" +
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
