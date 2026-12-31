
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the LazyColumn composable. Vertically scrolling lazy list of items.
 *
 * @property items Item labels emitted as text rows for previews.
 * @property itemKey Stable key expression for item identity.
 * @property contentPadding Padding around the list content.
 * @property verticalArrangementGap Space between items.
 * @property reverseLayout Whether items lay out from the bottom.
 * @property userScrollEnabled Whether the user can scroll the list.
 * @property content Custom lazy list scope content overriding items.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LazyColumnDeepProps(
    val items: List<String> = emptyList(),
    val itemKey: String = "",
    val contentPadding: Float = 0f,
    val verticalArrangementGap: Float = 0f,
    val reverseLayout: Boolean = false,
    val userScrollEnabled: Boolean = true,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for lists components.
 *
 * Emitter for the LazyColumn composable: Vertically scrolling lazy list of items.
 */
public object LazyColumnDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LazyColumn"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LazyColumn"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.lazy.LazyColumn", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "items",
            "itemKey",
            "contentPadding",
            "verticalArrangementGap",
            "reverseLayout",
            "userScrollEnabled",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LazyColumnDeepProps =
        LazyColumnDeepProps(items = listOf("Alpha", "Beta", "Gamma"), contentPadding = 16f, verticalArrangementGap = 8f)

    /** Emits the LazyColumn composable call for [props]. */
    public fun emit(
        props: LazyColumnDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LazyColumnDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.contentPadding >
            0f
        ) {
            args += "contentPadding = PaddingValues(" + deepDpLiteral(props.contentPadding) + ")"
        }
        if (props.verticalArrangementGap >
            0f
        ) {
            args +=
                "verticalArrangement = Arrangement.spacedBy(" + deepDpLiteral(props.verticalArrangementGap) + ")"
        }
        if (props.reverseLayout != false) args += "reverseLayout = " + props.reverseLayout.toString()
        if (props.userScrollEnabled != true) args += "userScrollEnabled = " + props.userScrollEnabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.itemKey.isNotEmpty() -> {
                    "items(listOf(" + props.items.joinToString(", ") { deepStringLiteral(it) } +
                        "), key = { item -> " +
                        props.itemKey +
                        " }) { item -> Text(item) }"
                }

                else -> {
                    "items(listOf(" + props.items.joinToString(", ") { deepStringLiteral(it) } +
                        ")) { item -> Text(item) }"
                }
            }
        val code = deepFormatCall("LazyColumn", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LazyColumnDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.PaddingValues"
        imports += "androidx.compose.foundation.layout.Arrangement"
        imports += "androidx.compose.foundation.lazy.items"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.unit.dp"
        if (props.contentPadding != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.verticalArrangementGap != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LazyColumnDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentPadding <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyColumn.padding.negative",
                    "LazyColumn content padding must not be negative",
                    prop = "contentPadding",
                )
        }
        if (props.verticalArrangementGap <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyColumn.gap.negative",
                    "LazyColumn item gap must not be negative",
                    prop = "verticalArrangementGap",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LazyColumn. */
    public fun semanticsSpec(props: LazyColumnDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LazyColumnDeepProps,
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
            "@Preview(name = \"LazyColumn\", showBackground = true)\n@Composable\nprivate fun " +
                "LazyColumnDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LazyRow composable. Horizontally scrolling lazy row of items.
 *
 * @property items Item labels emitted as text cells for previews.
 * @property itemKey Stable key expression for item identity.
 * @property contentPadding Padding around the row content.
 * @property horizontalArrangementGap Space between items.
 * @property reverseLayout Whether items lay out from the end.
 * @property userScrollEnabled Whether the user can scroll the row.
 * @property content Custom lazy list scope content overriding items.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LazyRowDeepProps(
    val items: List<String> = emptyList(),
    val itemKey: String = "",
    val contentPadding: Float = 0f,
    val horizontalArrangementGap: Float = 0f,
    val reverseLayout: Boolean = false,
    val userScrollEnabled: Boolean = true,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LazyRow composable: Horizontally scrolling lazy row of items. */
public object LazyRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LazyRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LazyRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.lazy.LazyRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "items",
            "itemKey",
            "contentPadding",
            "horizontalArrangementGap",
            "reverseLayout",
            "userScrollEnabled",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LazyRowDeepProps =
        LazyRowDeepProps(items = listOf("One", "Two", "Three"), horizontalArrangementGap = 12f)

    /** Emits the LazyRow composable call for [props]. */
    public fun emit(
        props: LazyRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LazyRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.contentPadding >
            0f
        ) {
            args += "contentPadding = PaddingValues(" + deepDpLiteral(props.contentPadding) + ")"
        }
        if (props.horizontalArrangementGap >
            0f
        ) {
            args +=
                "horizontalArrangement = Arrangement.spacedBy(" + deepDpLiteral(props.horizontalArrangementGap) + ")"
        }
        if (props.reverseLayout != false) args += "reverseLayout = " + props.reverseLayout.toString()
        if (props.userScrollEnabled != true) args += "userScrollEnabled = " + props.userScrollEnabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            when {
                props.content.isNotEmpty() -> {
                    props.content
                }

                props.itemKey.isNotEmpty() -> {
                    "items(listOf(" + props.items.joinToString(", ") { deepStringLiteral(it) } +
                        "), key = { item -> " +
                        props.itemKey +
                        " }) { item -> Text(item) }"
                }

                else -> {
                    "items(listOf(" + props.items.joinToString(", ") { deepStringLiteral(it) } +
                        ")) { item -> Text(item) }"
                }
            }
        val code = deepFormatCall("LazyRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LazyRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.PaddingValues"
        imports += "androidx.compose.foundation.layout.Arrangement"
        imports += "androidx.compose.foundation.lazy.items"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.unit.dp"
        if (props.contentPadding != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.horizontalArrangementGap != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LazyRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.horizontalArrangementGap <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyRow.gap.negative",
                    "LazyRow item gap must not be negative",
                    prop = "horizontalArrangementGap",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LazyRow. */
    public fun semanticsSpec(props: LazyRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LazyRowDeepProps,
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
            "@Preview(name = \"LazyRow\", showBackground = true)\n@Composable\nprivate fun " +
                "LazyRowDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LazyVerticalGrid composable. Vertically scrolling lazy grid of cells.
 *
 * @property columns Fixed column count, or zero to use adaptive sizing.
 * @property minCellWidth Minimum cell width for adaptive columns.
 * @property items Cell labels emitted as text for previews.
 * @property contentPadding Padding around the grid content.
 * @property verticalArrangementGap Space between rows.
 * @property horizontalArrangementGap Space between columns.
 * @property content Custom lazy grid scope content overriding items.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LazyVerticalGridDeepProps(
    val columns: Int = 2,
    val minCellWidth: Float = 0f,
    val items: List<String> = emptyList(),
    val contentPadding: Float = 0f,
    val verticalArrangementGap: Float = 0f,
    val horizontalArrangementGap: Float = 0f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LazyVerticalGrid composable: Vertically scrolling lazy grid of cells. */
public object LazyVerticalGridDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LazyVerticalGrid"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LazyVerticalGrid"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.lazy.grid.LazyVerticalGrid", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "columns",
            "minCellWidth",
            "items",
            "contentPadding",
            "verticalArrangementGap",
            "horizontalArrangementGap",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LazyVerticalGridDeepProps =
        LazyVerticalGridDeepProps(columns = 3, items = listOf("A", "B", "C", "D"))

    /** Emits the LazyVerticalGrid composable call for [props]. */
    public fun emit(
        props: LazyVerticalGridDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LazyVerticalGridDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            if (props.columns >
                0
            ) {
                "columns = GridCells.Fixed(" + props.columns + ")"
            } else {
                "columns = GridCells.Adaptive(" +
                    deepDpLiteral(props.minCellWidth) +
                    ")"
            }
        if (props.contentPadding >
            0f
        ) {
            args += "contentPadding = PaddingValues(" + deepDpLiteral(props.contentPadding) + ")"
        }
        if (props.verticalArrangementGap >
            0f
        ) {
            args +=
                "verticalArrangement = Arrangement.spacedBy(" + deepDpLiteral(props.verticalArrangementGap) + ")"
        }
        if (props.horizontalArrangementGap >
            0f
        ) {
            args +=
                "horizontalArrangement = Arrangement.spacedBy(" + deepDpLiteral(props.horizontalArrangementGap) + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            if (props.content.isNotEmpty()) {
                props.content
            } else {
                "items(listOf(" +
                    props.items.joinToString(", ") { deepStringLiteral(it) } +
                    ")) { item -> Text(item) }"
            }
        val code = deepFormatCall("LazyVerticalGrid", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LazyVerticalGridDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.PaddingValues"
        imports += "androidx.compose.foundation.layout.Arrangement"
        imports += "androidx.compose.foundation.lazy.grid.GridCells"
        imports += "androidx.compose.foundation.lazy.grid.items"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.unit.dp"
        if (props.minCellWidth != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.contentPadding != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.verticalArrangementGap != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.horizontalArrangementGap != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LazyVerticalGridDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.columns <
            0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyGrid.columns.negative",
                    "LazyVerticalGrid columns must not be negative",
                    prop = "columns",
                )
        }
        if (props.columns == 0 &&
            props.minCellWidth <= 0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyGrid.columns.unset",
                    "LazyVerticalGrid needs fixed columns or a minimum cell width",
                    prop = "columns",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LazyVerticalGrid. */
    public fun semanticsSpec(props: LazyVerticalGridDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LazyVerticalGridDeepProps,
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
            "@Preview(name = \"LazyVerticalGrid\", showBackground = true)\n@Composable\nprivate fun " +
                "LazyVerticalGridDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LazyHorizontalGrid composable. Horizontally scrolling lazy grid of cells.
 *
 * @property rows Fixed row count, or zero to use adaptive sizing.
 * @property minCellHeight Minimum cell height for adaptive rows.
 * @property items Cell labels emitted as text for previews.
 * @property contentPadding Padding around the grid content.
 * @property content Custom lazy grid scope content overriding items.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LazyHorizontalGridDeepProps(
    val rows: Int = 2,
    val minCellHeight: Float = 0f,
    val items: List<String> = emptyList(),
    val contentPadding: Float = 0f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LazyHorizontalGrid composable: Horizontally scrolling lazy grid of cells. */
public object LazyHorizontalGridDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LazyHorizontalGrid"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LazyHorizontalGrid"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.lazy.grid.LazyHorizontalGrid", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "rows",
            "minCellHeight",
            "items",
            "contentPadding",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LazyHorizontalGridDeepProps =
        LazyHorizontalGridDeepProps(rows = 2, items = listOf("A", "B", "C"))

    /** Emits the LazyHorizontalGrid composable call for [props]. */
    public fun emit(
        props: LazyHorizontalGridDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LazyHorizontalGridDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            if (props.rows >
                0
            ) {
                "rows = GridCells.Fixed(" + props.rows + ")"
            } else {
                "rows = GridCells.Adaptive(" +
                    deepDpLiteral(props.minCellHeight) +
                    ")"
            }
        if (props.contentPadding >
            0f
        ) {
            args += "contentPadding = PaddingValues(" + deepDpLiteral(props.contentPadding) + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            if (props.content.isNotEmpty()) {
                props.content
            } else {
                "items(listOf(" +
                    props.items.joinToString(", ") { deepStringLiteral(it) } +
                    ")) { item -> Text(item) }"
            }
        val code = deepFormatCall("LazyHorizontalGrid", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LazyHorizontalGridDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.PaddingValues"
        imports += "androidx.compose.foundation.lazy.grid.GridCells"
        imports += "androidx.compose.foundation.lazy.grid.items"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.unit.dp"
        if (props.minCellHeight != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.contentPadding != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LazyHorizontalGridDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.rows <
            0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyHorizontalGrid.rows.negative",
                    "LazyHorizontalGrid rows must not be negative",
                    prop = "rows",
                )
        }
        if (props.rows == 0 &&
            props.minCellHeight <= 0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "lazyHorizontalGrid.rows.unset",
                    "LazyHorizontalGrid needs fixed rows or a minimum cell height",
                    prop = "rows",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LazyHorizontalGrid. */
    public fun semanticsSpec(props: LazyHorizontalGridDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LazyHorizontalGridDeepProps,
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
            "@Preview(name = \"LazyHorizontalGrid\", showBackground = true)\n@Composable\nprivate fun " +
                "LazyHorizontalGridDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LazyVerticalStaggeredGrid composable. Staggered vertical grid for masonry style content.
 *
 * @property columns Fixed column count, or zero to use adaptive sizing.
 * @property minCellWidth Minimum cell width for adaptive columns.
 * @property items Cell labels emitted as text for previews.
 * @property contentPadding Padding around the grid content.
 * @property verticalItemSpacing Space between items in a column.
 * @property content Custom staggered grid scope content overriding items.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LazyVerticalStaggeredGridDeepProps(
    val columns: Int = 2,
    val minCellWidth: Float = 0f,
    val items: List<String> = emptyList(),
    val contentPadding: Float = 0f,
    val verticalItemSpacing: Float = 0f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LazyVerticalStaggeredGrid composable: Staggered vertical grid for masonry style content. */
public object LazyVerticalStaggeredGridDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LazyVerticalStaggeredGrid"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LazyVerticalStaggeredGrid"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf(
            "androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid",
            "androidx.compose.ui.Modifier",
        )

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "columns",
            "minCellWidth",
            "items",
            "contentPadding",
            "verticalItemSpacing",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LazyVerticalStaggeredGridDeepProps =
        LazyVerticalStaggeredGridDeepProps(
            columns = 2,
            items = listOf("Tall", "Short", "Medium"),
            verticalItemSpacing = 8f,
        )

    /** Emits the LazyVerticalStaggeredGrid composable call for [props]. */
    public fun emit(
        props: LazyVerticalStaggeredGridDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LazyVerticalStaggeredGridDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            if (props.columns >
                0
            ) {
                "columns = StaggeredGridCells.Fixed(" + props.columns + ")"
            } else {
                "columns = StaggeredGridCells.Adaptive(" +
                    deepDpLiteral(props.minCellWidth) +
                    ")"
            }
        if (props.contentPadding >
            0f
        ) {
            args += "contentPadding = PaddingValues(" + deepDpLiteral(props.contentPadding) + ")"
        }
        if (props.verticalItemSpacing != 0f) args += "verticalItemSpacing = " + deepDpLiteral(props.verticalItemSpacing)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            if (props.content.isNotEmpty()) {
                props.content
            } else {
                "items(listOf(" +
                    props.items.joinToString(", ") { deepStringLiteral(it) } +
                    ")) { item -> Text(item) }"
            }
        val code = deepFormatCall("LazyVerticalStaggeredGrid", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LazyVerticalStaggeredGridDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.PaddingValues"
        imports += "androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells"
        imports += "androidx.compose.foundation.lazy.staggeredgrid.items"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.ui.unit.dp"
        if (props.minCellWidth != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.contentPadding != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.verticalItemSpacing != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LazyVerticalStaggeredGridDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.columns <
            0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "staggeredGrid.columns.negative",
                    "Staggered grid columns must not be negative",
                    prop = "columns",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LazyVerticalStaggeredGrid. */
    public fun semanticsSpec(props: LazyVerticalStaggeredGridDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LazyVerticalStaggeredGridDeepProps,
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
            "@Preview(name = \"LazyVerticalStaggeredGrid\", showBackground = true)\n@Composable\nprivate " +
                "fun LazyVerticalStaggeredGridDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the ListItem composable. Material 3 list item with headline, supporting text and slots.
 *
 * @property headline Headline text.
 * @property supportingText Supporting text below the headline.
 * @property overlineText Overline text above the headline.
 * @property leadingIcon Optional leading icon name.
 * @property trailingText Optional trailing text.
 * @property trailingIcon Optional trailing icon name.
 * @property containerColor Container color.
 * @property headlineColor Headline color.
 * @property onClick Optional click handler name making the row clickable.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ListItemDeepProps(
    val headline: String,
    val supportingText: String = "",
    val overlineText: String = "",
    val leadingIcon: String = "",
    val trailingText: String = "",
    val trailingIcon: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val headlineColor: String = "MaterialTheme.colorScheme.onSurface",
    val onClick: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ListItem composable: Material 3 list item with headline, supporting text and slots. */
public object ListItemDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ListItem"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ListItem"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.ListItem", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "headline",
            "supportingText",
            "overlineText",
            "leadingIcon",
            "trailingText",
            "trailingIcon",
            "containerColor",
            "headlineColor",
            "onClick",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ListItemDeepProps =
        ListItemDeepProps(
            headline = "Inbox",
            supportingText = "3 unread messages",
            leadingIcon = "Mail",
            trailingText = "9:41",
        )

    /** Emits the ListItem composable call for [props]. */
    public fun emit(
        props: ListItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ListItemDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "headlineContent = { Text(" + deepResolveTextExpression(props.headline) + ") }"
        if (props.supportingText.isNotEmpty()) {
            args +=
                "supportingContent = { Text(" + deepResolveTextExpression(props.supportingText) + ") }"
        }
        if (props.overlineText.isNotEmpty()) {
            args +=
                "overlineContent = { Text(" + deepResolveTextExpression(props.overlineText) + ") }"
        }
        if (props.leadingIcon.isNotEmpty()) {
            args +=
                "leadingContent = { Icon(" + deepIconExpression(props.leadingIcon) + ", contentDescription = null) }"
        }
        if (props.trailingText.isNotEmpty()) {
            args +=
                "trailingContent = { Text(" + deepResolveTextExpression(props.trailingText) + ") }"
        }
        if (props.trailingIcon.isNotEmpty()) {
            args +=
                "trailingContent = { Icon(" + deepIconExpression(props.trailingIcon) + ", contentDescription = null) }"
        }
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.headlineColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            colorParts +=
                "headlineColor = " + deepResolveColorExpression(props.headlineColor)
        }
        if (colorParts.isNotEmpty()) args += "colors = ListItemDefaults.colors(" + colorParts.joinToString(", ") + ")"
        if (props.onClick.isNotEmpty()) args += "onClick = " + deepSanitizeIdentifier(props.onClick, "onClick")
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("ListItem", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ListItemDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.ListItemDefaults"
        if (props.headline.isNotEmpty()) imports += deepResourceImports(props.headline)
        if (props.headline.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.supportingText.isNotEmpty()) imports += deepResourceImports(props.supportingText)
        if (props.supportingText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.overlineText.isNotEmpty()) imports += deepResourceImports(props.overlineText)
        if (props.overlineText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.leadingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.leadingIcon)
        }
        if (props.leadingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.trailingText.isNotEmpty()) imports += deepResourceImports(props.trailingText)
        if (props.trailingText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.trailingIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.trailingIcon)
        }
        if (props.trailingIcon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.headlineColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            imports += deepColorImports(props.headlineColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ListItemDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.headline.isBlank()) {
            diagnostics +=
                DeepDiagnostic("listItem.headline.blank", "ListItem headline must not be blank", prop = "headline")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ListItem. */
    public fun semanticsSpec(props: ListItemDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ListItemDeepProps,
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
            "@Preview(name = \"ListItem\", showBackground = true)\n@Composable\nprivate fun " +
                "ListItemDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the HorizontalPager composable. Horizontally paging container with snapping pages.
 *
 * @property pageCount Number of pages.
 * @property initialPage Initially visible page.
 * @property beyondViewportPageCount Pages composed beyond the viewport.
 * @property pageSpacing Space between pages.
 * @property userScrollEnabled Whether the user can swipe between pages.
 * @property content Page content code receiving the page index.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class HorizontalPagerDeepProps(
    val pageCount: Int = 1,
    val initialPage: Int = 0,
    val beyondViewportPageCount: Int = 0,
    val pageSpacing: Float = 0f,
    val userScrollEnabled: Boolean = true,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the HorizontalPager composable: Horizontally paging container with snapping pages. */
public object HorizontalPagerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "HorizontalPager"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "HorizontalPager"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.pager.HorizontalPager", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "pageCount",
            "initialPage",
            "beyondViewportPageCount",
            "pageSpacing",
            "userScrollEnabled",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): HorizontalPagerDeepProps =
        HorizontalPagerDeepProps(pageCount = 3, content = "Text(\"Page \" + page)")

    /** Emits the HorizontalPager composable call for [props]. */
    public fun emit(
        props: HorizontalPagerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: HorizontalPagerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "state = rememberPagerState(initialPage = " + props.initialPage + ") { " + props.pageCount + " }"
        if (props.beyondViewportPageCount !=
            0
        ) {
            args += "beyondViewportPageCount = " + props.beyondViewportPageCount.toString()
        }
        if (props.pageSpacing != 0f) args += "pageSpacing = " + deepDpLiteral(props.pageSpacing)
        if (props.userScrollEnabled != true) args += "userScrollEnabled = " + props.userScrollEnabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("HorizontalPager", args, trailing, options, trailingParameter = "page")
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: HorizontalPagerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.pager.rememberPagerState"
        if (props.pageSpacing != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: HorizontalPagerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.pageCount <
            1
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "pager.pageCount.positive",
                    "HorizontalPager pageCount must be positive",
                    prop = "pageCount",
                )
        }
        if (props.initialPage !in 0 until props.pageCount &&
            props.pageCount > 0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "pager.initialPage.range",
                    "Initial page must be inside the page range",
                    prop = "pageCount",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted HorizontalPager. */
    public fun semanticsSpec(props: HorizontalPagerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: HorizontalPagerDeepProps,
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
            "@Preview(name = \"HorizontalPager\", showBackground = true)\n@Composable\nprivate fun " +
                "HorizontalPagerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the VerticalPager composable. Vertically paging container with snapping pages.
 *
 * @property pageCount Number of pages.
 * @property initialPage Initially visible page.
 * @property beyondViewportPageCount Pages composed beyond the viewport.
 * @property pageSpacing Space between pages.
 * @property userScrollEnabled Whether the user can swipe between pages.
 * @property content Page content code receiving the page index.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class VerticalPagerDeepProps(
    val pageCount: Int = 1,
    val initialPage: Int = 0,
    val beyondViewportPageCount: Int = 0,
    val pageSpacing: Float = 0f,
    val userScrollEnabled: Boolean = true,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the VerticalPager composable: Vertically paging container with snapping pages. */
public object VerticalPagerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "VerticalPager"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "VerticalPager"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.pager.VerticalPager", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "pageCount",
            "initialPage",
            "beyondViewportPageCount",
            "pageSpacing",
            "userScrollEnabled",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): VerticalPagerDeepProps =
        VerticalPagerDeepProps(pageCount = 4, content = "Text(\"Page \" + page)")

    /** Emits the VerticalPager composable call for [props]. */
    public fun emit(
        props: VerticalPagerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: VerticalPagerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "state = rememberPagerState(initialPage = " + props.initialPage + ") { " + props.pageCount + " }"
        if (props.beyondViewportPageCount !=
            0
        ) {
            args += "beyondViewportPageCount = " + props.beyondViewportPageCount.toString()
        }
        if (props.pageSpacing != 0f) args += "pageSpacing = " + deepDpLiteral(props.pageSpacing)
        if (props.userScrollEnabled != true) args += "userScrollEnabled = " + props.userScrollEnabled.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("VerticalPager", args, trailing, options, trailingParameter = "page")
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: VerticalPagerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.pager.rememberPagerState"
        if (props.pageSpacing != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: VerticalPagerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.pageCount <
            1
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "verticalPager.pageCount.positive",
                    "VerticalPager pageCount must be positive",
                    prop = "pageCount",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted VerticalPager. */
    public fun semanticsSpec(props: VerticalPagerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: VerticalPagerDeepProps,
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
            "@Preview(name = \"VerticalPager\", showBackground = true)\n@Composable\nprivate fun " +
                "VerticalPagerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the PullToRefreshBox composable. Container adding pull to refresh over scrollable content.
 *
 * @property isRefreshing Whether a refresh is in progress.
 * @property onRefresh Refresh handler name.
 * @property contentAlignment Content alignment.
 * @property content Scrollable content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class PullToRefreshBoxDeepProps(
    val isRefreshing: Boolean,
    val onRefresh: String,
    val contentAlignment: String = "Alignment.TopStart",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the PullToRefreshBox composable: Container adding pull to refresh over scrollable content. */
public object PullToRefreshBoxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "PullToRefreshBox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "PullToRefreshBox"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.pulltorefresh.PullToRefreshBox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("isRefreshing", "onRefresh", "contentAlignment", "content", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): PullToRefreshBoxDeepProps =
        PullToRefreshBoxDeepProps(isRefreshing = false, onRefresh = "onRefresh", content = "LazyColumn { }")

    /** Emits the PullToRefreshBox composable call for [props]. */
    public fun emit(
        props: PullToRefreshBoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: PullToRefreshBoxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "isRefreshing = " + (overrides["isRefreshing"] ?: props.isRefreshing.toString())
        args += "onRefresh = " + (overrides["onRefresh"] ?: deepSanitizeIdentifier(props.onRefresh, "onRefresh"))
        if (props.contentAlignment != "Alignment.TopStart") args += "contentAlignment = " + props.contentAlignment
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("PullToRefreshBox", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: PullToRefreshBoxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.contentAlignment != "Alignment.TopStart") imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: PullToRefreshBoxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentAlignment !in
            setOf("Alignment.TopStart", "Alignment.Center", "Alignment.TopCenter")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "pullToRefreshBox.contentAlignment.enum",
                    "PullToRefreshBox contentAlignment must be one of the supported values",
                    prop = "contentAlignment",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted PullToRefreshBox. */
    public fun semanticsSpec(props: PullToRefreshBoxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = if (props.isRefreshing) "Refreshing" else "Pull to refresh",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: PullToRefreshBoxDeepProps,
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
            "@Preview(name = \"PullToRefreshBox\", showBackground = true)\n@Composable\nprivate fun " +
                "PullToRefreshBoxDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted PullToRefreshBox owning its isRefreshing state locally. */
    public fun emitHoisted(
        props: PullToRefreshBoxDeepProps,
        stateName: String = "isRefreshing",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Boolean",
                initialValue = props.isRefreshing.toString(),
                storage = DeepStateStorage.REMEMBER,
            )
        val body =
            emitInternal(
                props,
                mapOf("isRefreshing" to stateName, "onRefresh" to "{ " + stateName + " = true }"),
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
 * Properties for the SwipeToDismissBox composable. Container dismissing its content with a horizontal swipe.
 *
 * @property backgroundContent Background revealed while swiping.
 * @property enableDismissFromStartToEnd Whether start to end dismissal is enabled.
 * @property enableDismissFromEndToStart Whether end to start dismissal is enabled.
 * @property onDismiss Dismiss handler name.
 * @property content Dismissible content code.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SwipeToDismissBoxDeepProps(
    val backgroundContent: String = "",
    val enableDismissFromStartToEnd: Boolean = true,
    val enableDismissFromEndToStart: Boolean = true,
    val onDismiss: String = "",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SwipeToDismissBox composable: Container dismissing its content with a horizontal swipe. */
public object SwipeToDismissBoxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SwipeToDismissBox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SwipeToDismissBox"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SwipeToDismissBox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "backgroundContent",
            "enableDismissFromStartToEnd",
            "enableDismissFromEndToStart",
            "onDismiss",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SwipeToDismissBoxDeepProps =
        SwipeToDismissBoxDeepProps(
            backgroundContent = "Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer))",
            content = "ListItem(headlineContent = { Text(\"Swipe me\") })",
            onDismiss = "onDismissItem",
        )

    /** Emits the SwipeToDismissBox composable call for [props]. */
    public fun emit(
        props: SwipeToDismissBoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SwipeToDismissBoxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.enableDismissFromStartToEnd !=
            true
        ) {
            args += "enableDismissFromStartToEnd = " + props.enableDismissFromStartToEnd.toString()
        }
        if (props.enableDismissFromEndToStart !=
            true
        ) {
            args += "enableDismissFromEndToStart = " + props.enableDismissFromEndToStart.toString()
        }
        args +=
            "state = rememberSwipeToDismissBoxState(confirmValueChange = { value -> if (value != " +
            "SwipeToDismissBoxValue.Settled) " +
            (
                if (props.onDismiss.isEmpty()) {
                    "true"
                } else {
                    deepSanitizeIdentifier(
                        props.onDismiss,
                        "onDismiss",
                    ) + "()"
                }
            ) +
            " else false })"
        if (props.backgroundContent.isNotEmpty()) args += "backgroundContent = { " + props.backgroundContent + " }"
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("SwipeToDismissBox", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SwipeToDismissBoxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.rememberSwipeToDismissBoxState"
        imports += "androidx.compose.material3.SwipeToDismissBoxValue"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SwipeToDismissBoxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (!props.enableDismissFromStartToEnd &&
            !props.enableDismissFromEndToStart
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "swipeToDismiss.disabled",
                    "SwipeToDismissBox needs at least one dismiss direction",
                    prop = "enableDismissFromStartToEnd",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SwipeToDismissBox. */
    public fun semanticsSpec(props: SwipeToDismissBoxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SwipeToDismissBoxDeepProps,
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
            "@Preview(name = \"SwipeToDismissBox\", showBackground = true)\n@Composable\nprivate fun " +
                "SwipeToDismissBoxDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the HorizontalMultiBrowseCarousel composable. Material 3 multi browse carousel with variable item
 * widths.
 *
 * @property itemCount Number of carousel items.
 * @property preferredItemWidth Preferred width of the large items.
 * @property itemSpacing Space between items.
 * @property contentPadding Padding around the carousel content.
 * @property content Item content code receiving the index.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class HorizontalMultiBrowseCarouselDeepProps(
    val itemCount: Int = 1,
    val preferredItemWidth: Float = 186f,
    val itemSpacing: Float = 8f,
    val contentPadding: Float = 16f,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the HorizontalMultiBrowseCarousel composable: Material 3 multi browse carousel with variable item
 * widths. */
public object HorizontalMultiBrowseCarouselDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "HorizontalMultiBrowseCarousel"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "HorizontalMultiBrowseCarousel"

    /** Category grouping this component in the catalog. */
    public val category: String = "Lists"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "itemCount",
            "preferredItemWidth",
            "itemSpacing",
            "contentPadding",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): HorizontalMultiBrowseCarouselDeepProps =
        HorizontalMultiBrowseCarouselDeepProps(
            itemCount = 5,
            content = "Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant))",
        )

    /** Emits the HorizontalMultiBrowseCarousel composable call for [props]. */
    public fun emit(
        props: HorizontalMultiBrowseCarouselDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: HorizontalMultiBrowseCarouselDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "state = rememberCarouselState { " + props.itemCount + " }"
        if (props.contentPadding >
            0f
        ) {
            args += "contentPadding = PaddingValues(horizontal = " + deepDpLiteral(props.contentPadding) + ")"
        }
        if (props.preferredItemWidth != 186f) args += "preferredItemWidth = " + deepDpLiteral(props.preferredItemWidth)
        if (props.itemSpacing != 8f) args += "itemSpacing = " + deepDpLiteral(props.itemSpacing)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("HorizontalMultiBrowseCarousel", args, trailing, options, trailingParameter = "index")
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: HorizontalMultiBrowseCarouselDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.PaddingValues"
        imports += "androidx.compose.material3.carousel.rememberCarouselState"
        imports += "androidx.compose.ui.unit.dp"
        if (props.preferredItemWidth != 186f) imports += "androidx.compose.ui.unit.dp"
        if (props.itemSpacing != 8f) imports += "androidx.compose.ui.unit.dp"
        if (props.contentPadding != 16f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: HorizontalMultiBrowseCarouselDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.itemCount <
            1
        ) {
            diagnostics +=
                DeepDiagnostic("carousel.itemCount.positive", "Carousel itemCount must be positive", prop = "itemCount")
        }
        if (props.preferredItemWidth <=
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "carousel.itemWidth.positive",
                    "Carousel preferred item width must be positive",
                    prop = "preferredItemWidth",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted HorizontalMultiBrowseCarousel. */
    public fun semanticsSpec(props: HorizontalMultiBrowseCarouselDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: HorizontalMultiBrowseCarouselDeepProps,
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
            "@Preview(name = \"HorizontalMultiBrowseCarousel\", showBackground = " +
                "true)\n@Composable\nprivate fun HorizontalMultiBrowseCarouselDeepPreview() {\n    MaterialTheme {\n" +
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
