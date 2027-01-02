
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the Scaffold composable. Material 3 scaffold with bars, fab and content slots.
 *
 * @property topBar Top bar content code.
 * @property bottomBar Bottom bar content code.
 * @property floatingActionButton Floating action button content code.
 * @property snackbarHost Snackbar host content code.
 * @property containerColor Scaffold background color.
 * @property contentColor Default content color.
 * @property content Main content code receiving inner padding.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ScaffoldDeepProps(
    val topBar: String = "",
    val bottomBar: String = "",
    val floatingActionButton: String = "",
    val snackbarHost: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.background",
    val contentColor: String = "MaterialTheme.colorScheme.onBackground",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for navigation components.
 *
 * Emitter for the Scaffold composable: Material 3 scaffold with bars, fab and content slots.
 */
public object ScaffoldDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Scaffold"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Scaffold"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Scaffold", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "topBar",
            "bottomBar",
            "floatingActionButton",
            "snackbarHost",
            "containerColor",
            "contentColor",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ScaffoldDeepProps =
        ScaffoldDeepProps(
            topBar = "TopAppBar(title = { Text(\"Home\") })",
            content = "Text(\"Body\", Modifier.padding(innerPadding))",
        )

    /** Emits the Scaffold composable call for [props]. */
    public fun emit(
        props: ScaffoldDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ScaffoldDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.topBar.isNotEmpty()) args += "topBar = { " + props.topBar + " }"
        if (props.bottomBar.isNotEmpty()) args += "bottomBar = { " + props.bottomBar + " }"
        if (props.floatingActionButton.isNotEmpty()) {
            args +=
                "floatingActionButton = { " + props.floatingActionButton + " }"
        }
        if (props.snackbarHost.isNotEmpty()) args += "snackbarHost = { " + props.snackbarHost + " }"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.background"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onBackground"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("Scaffold", args, trailing, options, trailingParameter = "innerPadding")
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ScaffoldDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.background"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onBackground"
        ) {
            imports += deepColorImports(props.contentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ScaffoldDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Scaffold. */
    public fun semanticsSpec(props: ScaffoldDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ScaffoldDeepProps,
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
            "@Preview(name = \"Scaffold\", showBackground = true)\n@Composable\nprivate fun " +
                "ScaffoldDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the TopAppBar composable. Small Material 3 top app bar.
 *
 * @property title Bar title text.
 * @property navigationIcon Optional navigation icon name.
 * @property onNavigationClick Navigation icon click handler name.
 * @property actions Action icon names shown at the end.
 * @property containerColor Bar container color.
 * @property titleContentColor Title color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TopAppBarDeepProps(
    val title: String,
    val navigationIcon: String = "",
    val onNavigationClick: String = "",
    val actions: List<String> = emptyList(),
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val titleContentColor: String = "MaterialTheme.colorScheme.onSurface",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TopAppBar composable: Small Material 3 top app bar. */
public object TopAppBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TopAppBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TopAppBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TopAppBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "navigationIcon",
            "onNavigationClick",
            "actions",
            "containerColor",
            "titleContentColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TopAppBarDeepProps =
        TopAppBarDeepProps(
            title = "Home",
            navigationIcon = "Menu",
            onNavigationClick = "onMenuClick",
            actions = listOf("Search", "MoreVert"),
        )

    /** Emits the TopAppBar composable call for [props]. */
    public fun emit(
        props: TopAppBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TopAppBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "title = { Text(" + deepResolveTextExpression(props.title) + ") }"
        if (props.navigationIcon.isNotEmpty()) {
            args +=
                "navigationIcon = { IconButton(onClick = " +
                deepSanitizeIdentifier(props.onNavigationClick, "onNavigationClick") +
                ") { Icon(" +
                deepIconExpression(props.navigationIcon) +
                ", contentDescription = null) } }"
        }
        if (props.actions.isNotEmpty()) {
            args +=
                "actions = { " +
                props.actions.joinToString(" ") { action ->
                    "IconButton(onClick = {}) { Icon(" +
                        deepIconExpression(action) +
                        ", contentDescription = " +
                        deepStringLiteral(action) +
                        ") }"
                } +
                " }"
        }
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.titleContentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            colorParts +=
                "titleContentColor = " + deepResolveColorExpression(props.titleContentColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = TopAppBarDefaults.topAppBarColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("TopAppBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TopAppBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.TopAppBarDefaults"
        if (props.title.isNotEmpty()) imports += deepResourceImports(props.title)
        if (props.title.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.navigationIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.navigationIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.navigationIcon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.titleContentColor !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            imports += deepColorImports(props.titleContentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TopAppBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.title.isBlank()) {
            diagnostics +=
                DeepDiagnostic("topAppBar.title.blank", "TopAppBar title must not be blank", prop = "title")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TopAppBar. */
    public fun semanticsSpec(props: TopAppBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TopAppBarDeepProps,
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
            "@Preview(name = \"TopAppBar\", showBackground = true)\n@Composable\nprivate fun " +
                "TopAppBarDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the CenterAlignedTopAppBar composable. Top app bar with a centered title.
 *
 * @property title Bar title text.
 * @property navigationIcon Optional navigation icon name.
 * @property onNavigationClick Navigation icon click handler name.
 * @property actions Action icon names shown at the end.
 * @property containerColor Bar container color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class CenterAlignedTopAppBarDeepProps(
    val title: String,
    val navigationIcon: String = "",
    val onNavigationClick: String = "",
    val actions: List<String> = emptyList(),
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the CenterAlignedTopAppBar composable: Top app bar with a centered title. */
public object CenterAlignedTopAppBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "CenterAlignedTopAppBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "CenterAlignedTopAppBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.CenterAlignedTopAppBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "navigationIcon",
            "onNavigationClick",
            "actions",
            "containerColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CenterAlignedTopAppBarDeepProps =
        CenterAlignedTopAppBarDeepProps(
            title = "Profile",
            navigationIcon = "ArrowBack",
            onNavigationClick = "onBackClick",
        )

    /** Emits the CenterAlignedTopAppBar composable call for [props]. */
    public fun emit(
        props: CenterAlignedTopAppBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: CenterAlignedTopAppBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "title = { Text(" + deepResolveTextExpression(props.title) + ") }"
        if (props.navigationIcon.isNotEmpty()) {
            args +=
                "navigationIcon = { IconButton(onClick = " +
                deepSanitizeIdentifier(props.onNavigationClick, "onNavigationClick") +
                ") { Icon(" +
                deepIconExpression(props.navigationIcon) +
                ", contentDescription = null) } }"
        }
        if (props.actions.isNotEmpty()) {
            args +=
                "actions = { " +
                props.actions.joinToString(" ") { action ->
                    "IconButton(onClick = {}) { Icon(" +
                        deepIconExpression(action) +
                        ", contentDescription = " +
                        deepStringLiteral(action) +
                        ") }"
                } +
                " }"
        }
        val colorParts = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            colorParts +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (colorParts.isNotEmpty()) {
            args +=
                "colors = TopAppBarDefaults.centerAlignedTopAppBarColors(" + colorParts.joinToString(", ") + ")"
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("CenterAlignedTopAppBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: CenterAlignedTopAppBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.TopAppBarDefaults"
        if (props.title.isNotEmpty()) imports += deepResourceImports(props.title)
        if (props.title.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.navigationIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.navigationIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.navigationIcon)
        }
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CenterAlignedTopAppBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.title.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "centerAlignedTopAppBar.title.blank",
                    "CenterAlignedTopAppBar title must not be blank",
                    prop = "title",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted CenterAlignedTopAppBar. */
    public fun semanticsSpec(props: CenterAlignedTopAppBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: CenterAlignedTopAppBarDeepProps,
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
            "@Preview(name = \"CenterAlignedTopAppBar\", showBackground = true)\n@Composable\nprivate fun " +
                "CenterAlignedTopAppBarDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the MediumTopAppBar composable. Medium top app bar collapsing on scroll.
 *
 * @property title Bar title text.
 * @property navigationIcon Optional navigation icon name.
 * @property onNavigationClick Navigation icon click handler name.
 * @property actions Action icon names shown at the end.
 * @property collapsedHeight Height while collapsed.
 * @property expandedHeight Height while expanded.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class MediumTopAppBarDeepProps(
    val title: String,
    val navigationIcon: String = "",
    val onNavigationClick: String = "",
    val actions: List<String> = emptyList(),
    val collapsedHeight: Float = 64f,
    val expandedHeight: Float = 112f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the MediumTopAppBar composable: Medium top app bar collapsing on scroll. */
public object MediumTopAppBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "MediumTopAppBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "MediumTopAppBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.MediumTopAppBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "navigationIcon",
            "onNavigationClick",
            "actions",
            "collapsedHeight",
            "expandedHeight",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MediumTopAppBarDeepProps =
        MediumTopAppBarDeepProps(title = "Library", actions = listOf("Search"))

    /** Emits the MediumTopAppBar composable call for [props]. */
    public fun emit(
        props: MediumTopAppBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: MediumTopAppBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "title = { Text(" + deepResolveTextExpression(props.title) + ") }"
        if (props.navigationIcon.isNotEmpty()) {
            args +=
                "navigationIcon = { IconButton(onClick = " +
                deepSanitizeIdentifier(props.onNavigationClick, "onNavigationClick") +
                ") { Icon(" +
                deepIconExpression(props.navigationIcon) +
                ", contentDescription = null) } }"
        }
        if (props.actions.isNotEmpty()) {
            args +=
                "actions = { " +
                props.actions.joinToString(" ") { action ->
                    "IconButton(onClick = {}) { Icon(" +
                        deepIconExpression(action) +
                        ", contentDescription = " +
                        deepStringLiteral(action) +
                        ") }"
                } +
                " }"
        }
        if (props.collapsedHeight != 64f) args += "collapsedHeight = " + deepDpLiteral(props.collapsedHeight)
        if (props.expandedHeight != 112f) args += "expandedHeight = " + deepDpLiteral(props.expandedHeight)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("MediumTopAppBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: MediumTopAppBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.TopAppBarDefaults"
        if (props.title.isNotEmpty()) imports += deepResourceImports(props.title)
        if (props.title.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.navigationIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.navigationIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.navigationIcon)
        }
        if (props.collapsedHeight != 64f) imports += "androidx.compose.ui.unit.dp"
        if (props.expandedHeight != 112f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MediumTopAppBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.expandedHeight <
            props.collapsedHeight
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "mediumTopAppBar.heights.inverted",
                    "Expanded height must not be below collapsed height",
                    prop = "collapsedHeight",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted MediumTopAppBar. */
    public fun semanticsSpec(props: MediumTopAppBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: MediumTopAppBarDeepProps,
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
            "@Preview(name = \"MediumTopAppBar\", showBackground = true)\n@Composable\nprivate fun " +
                "MediumTopAppBarDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the LargeTopAppBar composable. Large top app bar collapsing on scroll.
 *
 * @property title Bar title text.
 * @property navigationIcon Optional navigation icon name.
 * @property onNavigationClick Navigation icon click handler name.
 * @property actions Action icon names shown at the end.
 * @property collapsedHeight Height while collapsed.
 * @property expandedHeight Height while expanded.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class LargeTopAppBarDeepProps(
    val title: String,
    val navigationIcon: String = "",
    val onNavigationClick: String = "",
    val actions: List<String> = emptyList(),
    val collapsedHeight: Float = 64f,
    val expandedHeight: Float = 152f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the LargeTopAppBar composable: Large top app bar collapsing on scroll. */
public object LargeTopAppBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "LargeTopAppBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "LargeTopAppBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.LargeTopAppBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "navigationIcon",
            "onNavigationClick",
            "actions",
            "collapsedHeight",
            "expandedHeight",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LargeTopAppBarDeepProps = LargeTopAppBarDeepProps(title = "Discover")

    /** Emits the LargeTopAppBar composable call for [props]. */
    public fun emit(
        props: LargeTopAppBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: LargeTopAppBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "title = { Text(" + deepResolveTextExpression(props.title) + ") }"
        if (props.navigationIcon.isNotEmpty()) {
            args +=
                "navigationIcon = { IconButton(onClick = " +
                deepSanitizeIdentifier(props.onNavigationClick, "onNavigationClick") +
                ") { Icon(" +
                deepIconExpression(props.navigationIcon) +
                ", contentDescription = null) } }"
        }
        if (props.actions.isNotEmpty()) {
            args +=
                "actions = { " +
                props.actions.joinToString(" ") { action ->
                    "IconButton(onClick = {}) { Icon(" +
                        deepIconExpression(action) +
                        ", contentDescription = " +
                        deepStringLiteral(action) +
                        ") }"
                } +
                " }"
        }
        if (props.collapsedHeight != 64f) args += "collapsedHeight = " + deepDpLiteral(props.collapsedHeight)
        if (props.expandedHeight != 152f) args += "expandedHeight = " + deepDpLiteral(props.expandedHeight)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("LargeTopAppBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: LargeTopAppBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.TopAppBarDefaults"
        if (props.title.isNotEmpty()) imports += deepResourceImports(props.title)
        if (props.title.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.navigationIcon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.navigationIcon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.navigationIcon)
        }
        if (props.collapsedHeight != 64f) imports += "androidx.compose.ui.unit.dp"
        if (props.expandedHeight != 152f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LargeTopAppBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.expandedHeight <
            props.collapsedHeight
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "largeTopAppBar.heights.inverted",
                    "Expanded height must not be below collapsed height",
                    prop = "collapsedHeight",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted LargeTopAppBar. */
    public fun semanticsSpec(props: LargeTopAppBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: LargeTopAppBarDeepProps,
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
            "@Preview(name = \"LargeTopAppBar\", showBackground = true)\n@Composable\nprivate fun " +
                "LargeTopAppBarDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the NavigationBar composable. Material 3 bottom navigation bar.
 *
 * @property destinations Destination labels in order.
 * @property icons Destination icon names in order.
 * @property selectedIndex Index of the selected destination.
 * @property onDestinationSelected Selection handler name receiving the index.
 * @property containerColor Bar container color.
 * @property tonalElevation Tonal elevation in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class NavigationBarDeepProps(
    val destinations: List<String> = emptyList(),
    val icons: List<String> = emptyList(),
    val selectedIndex: Int = 0,
    val onDestinationSelected: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surfaceContainer",
    val tonalElevation: Float = 0f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the NavigationBar composable: Material 3 bottom navigation bar. */
public object NavigationBarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "NavigationBar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "NavigationBar"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.NavigationBar", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "destinations",
            "icons",
            "selectedIndex",
            "onDestinationSelected",
            "containerColor",
            "tonalElevation",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationBarDeepProps =
        NavigationBarDeepProps(
            destinations = listOf("Home", "Search", "Profile"),
            icons = listOf("Home", "Search", "Person"),
            onDestinationSelected = "onDestinationSelected",
        )

    /** Emits the NavigationBar composable call for [props]. */
    public fun emit(
        props: NavigationBarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: NavigationBarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainer"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.tonalElevation != 0f) args += "tonalElevation = " + deepDpLiteral(props.tonalElevation)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedIndex"] ?: props.selectedIndex.toString()
        val callbackOverride = overrides["onDestinationSelected"]
        val trailing =
            props.destinations
                .mapIndexed { index, destination ->
                    val iconName = props.icons.getOrNull(index) ?: "Home"
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onDestinationSelected, "onDestinationSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "NavigationBarItem(selected = " + index + " == " + selectedValue + ", onClick = " + click +
                        ", icon = { Icon(" +
                        deepIconExpression(iconName) +
                        ", contentDescription = null) }, label = { Text(" +
                        deepStringLiteral(destination) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("NavigationBar", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: NavigationBarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.NavigationBarItem"
        imports += "androidx.compose.material3.Icon"
        imports += "androidx.compose.material3.Text"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surfaceContainer"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.tonalElevation != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationBarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.destinations.size < 3 ||
            props.destinations.size > 5
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "navigationBar.destinations.count",
                    "NavigationBar should hold between 3 and 5 destinations",
                    prop = "destinations",
                )
        }
        if (props.icons.isNotEmpty() &&
            props.icons.size != props.destinations.size
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "navigationBar.icons.mismatch",
                    "NavigationBar icons must match destinations one to one",
                    prop = "destinations",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted NavigationBar. */
    public fun semanticsSpec(props: NavigationBarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: NavigationBarDeepProps,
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
            "@Preview(name = \"NavigationBar\", showBackground = true)\n@Composable\nprivate fun " +
                "NavigationBarDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted NavigationBar owning its selectedIndex state locally. */
    public fun emitHoisted(
        props: NavigationBarDeepProps,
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
                mapOf("selectedIndex" to stateName, "onDestinationSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the NavigationBarItem composable. One destination inside a navigation bar.
 *
 * @property selected Whether this destination is selected.
 * @property onClick Click handler name selecting this destination.
 * @property icon Destination icon name.
 * @property label Destination label text.
 * @property badgeCount Badge count over the icon, zero hides the badge.
 * @property alwaysShowLabel Whether the label shows while unselected.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class NavigationBarItemDeepProps(
    val selected: Boolean,
    val onClick: String,
    val icon: String,
    val label: String = "",
    val badgeCount: Int = 0,
    val alwaysShowLabel: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the NavigationBarItem composable: One destination inside a navigation bar. */
public object NavigationBarItemDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "NavigationBarItem"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "NavigationBarItem"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.NavigationBarItem", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "icon",
            "label",
            "badgeCount",
            "alwaysShowLabel",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationBarItemDeepProps =
        NavigationBarItemDeepProps(selected = true, onClick = "onHomeClick", icon = "Home", label = "Home")

    /** Emits the NavigationBarItem composable call for [props]. */
    public fun emit(
        props: NavigationBarItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: NavigationBarItemDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        args += "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        if (props.label.isNotEmpty()) args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.badgeCount >
            0
        ) {
            args += "badge = { Badge { Text(" + deepStringLiteral(props.badgeCount.toString()) + ") } }"
        }
        if (props.alwaysShowLabel != true) args += "alwaysShowLabel = " + props.alwaysShowLabel.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("NavigationBarItem", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: NavigationBarItemDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Badge"
        imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationBarItemDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.badgeCount <
            0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "navigationBarItem.badge.negative",
                    "Badge count must not be negative",
                    prop = "badgeCount",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted NavigationBarItem. */
    public fun semanticsSpec(props: NavigationBarItemDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "tab",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: NavigationBarItemDeepProps,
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
            "@Preview(name = \"NavigationBarItem\", showBackground = true)\n@Composable\nprivate fun " +
                "NavigationBarItemDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted NavigationBarItem owning its selected state locally. */
    public fun emitHoisted(
        props: NavigationBarItemDeepProps,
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
 * Properties for the NavigationRail composable. Material 3 navigation rail for medium and large screens.
 *
 * @property destinations Destination labels in order.
 * @property icons Destination icon names in order.
 * @property selectedIndex Index of the selected destination.
 * @property onDestinationSelected Selection handler name receiving the index.
 * @property header Optional header content such as a fab.
 * @property containerColor Rail container color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class NavigationRailDeepProps(
    val destinations: List<String> = emptyList(),
    val icons: List<String> = emptyList(),
    val selectedIndex: Int = 0,
    val onDestinationSelected: String = "",
    val header: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the NavigationRail composable: Material 3 navigation rail for medium and large screens. */
public object NavigationRailDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "NavigationRail"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "NavigationRail"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.NavigationRail", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "destinations",
            "icons",
            "selectedIndex",
            "onDestinationSelected",
            "header",
            "containerColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationRailDeepProps =
        NavigationRailDeepProps(
            destinations = listOf("Home", "Mail", "Settings"),
            icons = listOf("Home", "Mail", "Settings"),
            onDestinationSelected = "onDestinationSelected",
        )

    /** Emits the NavigationRail composable call for [props]. */
    public fun emit(
        props: NavigationRailDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: NavigationRailDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.header.isNotEmpty()) args += "header = { " + props.header + " }"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedIndex"] ?: props.selectedIndex.toString()
        val callbackOverride = overrides["onDestinationSelected"]
        val trailing =
            props.destinations
                .mapIndexed { index, destination ->
                    val iconName = props.icons.getOrNull(index) ?: "Home"
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onDestinationSelected, "onDestinationSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "NavigationRailItem(selected = " + index + " == " + selectedValue + ", onClick = " + click +
                        ", icon = { Icon(" +
                        deepIconExpression(iconName) +
                        ", contentDescription = null) }, label = { Text(" +
                        deepStringLiteral(destination) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("NavigationRail", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: NavigationRailDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.NavigationRailItem"
        imports += "androidx.compose.material3.Icon"
        imports += "androidx.compose.material3.Text"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationRailDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.destinations.isEmpty()) {
            diagnostics +=
                DeepDiagnostic(
                    "navigationRail.destinations.empty",
                    "NavigationRail needs at least one destination",
                    prop = "destinations",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted NavigationRail. */
    public fun semanticsSpec(props: NavigationRailDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: NavigationRailDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.fillMaxHeight()
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"NavigationRail\", showBackground = true)\n@Composable\nprivate fun " +
                "NavigationRailDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted NavigationRail owning its selectedIndex state locally. */
    public fun emitHoisted(
        props: NavigationRailDeepProps,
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
                mapOf("selectedIndex" to stateName, "onDestinationSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the NavigationRailItem composable. One destination inside a navigation rail.
 *
 * @property selected Whether this destination is selected.
 * @property onClick Click handler name selecting this destination.
 * @property icon Destination icon name.
 * @property label Destination label text.
 * @property badgeCount Badge count over the icon, zero hides the badge.
 * @property alwaysShowLabel Whether the label shows while unselected.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class NavigationRailItemDeepProps(
    val selected: Boolean,
    val onClick: String,
    val icon: String,
    val label: String = "",
    val badgeCount: Int = 0,
    val alwaysShowLabel: Boolean = true,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the NavigationRailItem composable: One destination inside a navigation rail. */
public object NavigationRailItemDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "NavigationRailItem"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "NavigationRailItem"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.NavigationRailItem", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "icon",
            "label",
            "badgeCount",
            "alwaysShowLabel",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationRailItemDeepProps =
        NavigationRailItemDeepProps(
            selected = false,
            onClick = "onMailClick",
            icon = "Mail",
            label = "Mail",
            badgeCount = 4,
        )

    /** Emits the NavigationRailItem composable call for [props]. */
    public fun emit(
        props: NavigationRailItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: NavigationRailItemDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        args += "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        if (props.label.isNotEmpty()) args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        if (props.badgeCount >
            0
        ) {
            args += "badge = { Badge { Text(" + deepStringLiteral(props.badgeCount.toString()) + ") } }"
        }
        if (props.alwaysShowLabel != true) args += "alwaysShowLabel = " + props.alwaysShowLabel.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("NavigationRailItem", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: NavigationRailItemDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Badge"
        imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationRailItemDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.badgeCount <
            0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "navigationRailItem.badge.negative",
                    "Badge count must not be negative",
                    prop = "badgeCount",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted NavigationRailItem. */
    public fun semanticsSpec(props: NavigationRailItemDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "tab",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: NavigationRailItemDeepProps,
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
            "@Preview(name = \"NavigationRailItem\", showBackground = true)\n@Composable\nprivate fun " +
                "NavigationRailItemDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted NavigationRailItem owning its selected state locally. */
    public fun emitHoisted(
        props: NavigationRailItemDeepProps,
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
 * Properties for the ModalNavigationDrawer composable. Modal navigation drawer sliding over content.
 *
 * @property drawerContent Drawer sheet content code.
 * @property gesturesEnabled Whether swipe gestures open the drawer.
 * @property scrimColor Scrim color behind the drawer.
 * @property content Main content code behind the drawer.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ModalNavigationDrawerDeepProps(
    val drawerContent: String = "",
    val gesturesEnabled: Boolean = true,
    val scrimColor: String = "MaterialTheme.colorScheme.scrim",
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ModalNavigationDrawer composable: Modal navigation drawer sliding over content. */
public object ModalNavigationDrawerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ModalNavigationDrawer"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ModalNavigationDrawer"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ModalNavigationDrawer", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "drawerContent",
            "gesturesEnabled",
            "scrimColor",
            "content",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ModalNavigationDrawerDeepProps =
        ModalNavigationDrawerDeepProps(
            drawerContent = "ModalDrawerSheet { Text(\"Drawer\") }",
            content = "Text(\"Content\")",
        )

    /** Emits the ModalNavigationDrawer composable call for [props]. */
    public fun emit(
        props: ModalNavigationDrawerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ModalNavigationDrawerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.drawerContent.isNotEmpty()) args += "drawerContent = { " + props.drawerContent + " }"
        if (props.gesturesEnabled != true) args += "gesturesEnabled = " + props.gesturesEnabled.toString()
        if (props.scrimColor !=
            "MaterialTheme.colorScheme.scrim"
        ) {
            args += "scrimColor = " + deepResolveColorExpression(props.scrimColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("ModalNavigationDrawer", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ModalNavigationDrawerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.scrimColor != "MaterialTheme.colorScheme.scrim") imports += deepColorImports(props.scrimColor)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ModalNavigationDrawerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ModalNavigationDrawer. */
    public fun semanticsSpec(props: ModalNavigationDrawerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ModalNavigationDrawerDeepProps,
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
            "@Preview(name = \"ModalNavigationDrawer\", showBackground = true)\n@Composable\nprivate fun " +
                "ModalNavigationDrawerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the NavigationDrawerItem composable. One destination inside a navigation drawer.
 *
 * @property label Destination label text.
 * @property selected Whether this destination is selected.
 * @property onClick Click handler name selecting this destination.
 * @property icon Optional destination icon name.
 * @property badgeText Optional badge text at the end.
 * @property shape Item shape expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class NavigationDrawerItemDeepProps(
    val label: String,
    val selected: Boolean,
    val onClick: String,
    val icon: String = "",
    val badgeText: String = "",
    val shape: String = "MaterialTheme.shapes.extraLarge",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the NavigationDrawerItem composable: One destination inside a navigation drawer. */
public object NavigationDrawerItemDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "NavigationDrawerItem"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "NavigationDrawerItem"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.NavigationDrawerItem", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "label",
            "selected",
            "onClick",
            "icon",
            "badgeText",
            "shape",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationDrawerItemDeepProps =
        NavigationDrawerItemDeepProps(
            label = "Inbox",
            selected = true,
            onClick = "onInboxClick",
            icon = "Inbox",
            badgeText = "24",
        )

    /** Emits the NavigationDrawerItem composable call for [props]. */
    public fun emit(
        props: NavigationDrawerItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: NavigationDrawerItemDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "label = { Text(" + deepResolveTextExpression(props.label) + ") }"
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.badgeText.isNotEmpty()) args += "badge = { Text(" + deepResolveTextExpression(props.badgeText) + ") }"
        if (props.shape != "MaterialTheme.shapes.extraLarge") args += "shape = " + props.shape
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("NavigationDrawerItem", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: NavigationDrawerItemDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.label.isNotEmpty()) imports += deepResourceImports(props.label)
        if (props.label.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.badgeText.isNotEmpty()) imports += deepResourceImports(props.badgeText)
        if (props.badgeText.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.shape != "MaterialTheme.shapes.extraLarge") imports += "androidx.compose.material3.MaterialTheme"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationDrawerItemDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.label.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    "navigationDrawerItem.label.blank",
                    "NavigationDrawerItem label must not be blank",
                    prop = "label",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted NavigationDrawerItem. */
    public fun semanticsSpec(props: NavigationDrawerItemDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "button",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: NavigationDrawerItemDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.padding(horizontalDp = 12f, verticalDp = 0f)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"NavigationDrawerItem\", showBackground = true)\n@Composable\nprivate fun " +
                "NavigationDrawerItemDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted NavigationDrawerItem owning its selected state locally. */
    public fun emitHoisted(
        props: NavigationDrawerItemDeepProps,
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
 * Properties for the TabRow composable. Fixed tab row dividing the width evenly.
 *
 * @property tabs Tab labels in order.
 * @property selectedTabIndex Index of the selected tab.
 * @property onTabSelected Selection handler name receiving the index.
 * @property containerColor Row container color.
 * @property contentColor Selected tab content color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TabRowDeepProps(
    val tabs: List<String> = emptyList(),
    val selectedTabIndex: Int = 0,
    val onTabSelected: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val contentColor: String = "MaterialTheme.colorScheme.primary",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the TabRow composable: Fixed tab row dividing the width evenly. */
public object TabRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "TabRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "TabRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.TabRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tabs",
            "selectedTabIndex",
            "onTabSelected",
            "containerColor",
            "contentColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TabRowDeepProps =
        TabRowDeepProps(
            tabs = listOf("Overview", "Details", "Reviews"),
            selectedTabIndex = 1,
            onTabSelected = "onTabSelected",
        )

    /** Emits the TabRow composable call for [props]. */
    public fun emit(
        props: TabRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TabRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedTabIndex"] ?: props.selectedTabIndex.toString()
        val callbackOverride = overrides["onTabSelected"]
        val trailing =
            props.tabs
                .mapIndexed { index, tab ->
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onTabSelected, "onTabSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "Tab(selected = " + index + " == " + selectedValue + ", onClick = " + click + ", text = { Text(" +
                        deepStringLiteral(tab) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("TabRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TabRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Tab"
        imports += "androidx.compose.material3.Text"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        if (props.contentColor != "MaterialTheme.colorScheme.primary") imports += deepColorImports(props.contentColor)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TabRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.tabs.isEmpty()) {
            diagnostics +=
                DeepDiagnostic("tabRow.tabs.empty", "TabRow needs at least one tab", prop = "tabs")
        }
        if (props.selectedTabIndex !in props.tabs.indices &&
            props.tabs.isNotEmpty()
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "tabRow.selectedIndex.range",
                    "Selected tab index must be inside the tabs range",
                    prop = "tabs",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted TabRow. */
    public fun semanticsSpec(props: TabRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TabRowDeepProps,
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
            "@Preview(name = \"TabRow\", showBackground = true)\n@Composable\nprivate fun " +
                "TabRowDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted TabRow owning its selectedTabIndex state locally. */
    public fun emitHoisted(
        props: TabRowDeepProps,
        stateName: String = "selectedTabIndex",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Int",
                initialValue = props.selectedTabIndex.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selectedTabIndex" to stateName, "onTabSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the ScrollableTabRow composable. Scrollable tab row for many tabs.
 *
 * @property tabs Tab labels in order.
 * @property selectedTabIndex Index of the selected tab.
 * @property onTabSelected Selection handler name receiving the index.
 * @property edgePadding Padding at the start and end edges.
 * @property containerColor Row container color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ScrollableTabRowDeepProps(
    val tabs: List<String> = emptyList(),
    val selectedTabIndex: Int = 0,
    val onTabSelected: String = "",
    val edgePadding: Float = 52f,
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the ScrollableTabRow composable: Scrollable tab row for many tabs. */
public object ScrollableTabRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "ScrollableTabRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "ScrollableTabRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.ScrollableTabRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tabs",
            "selectedTabIndex",
            "onTabSelected",
            "edgePadding",
            "containerColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ScrollableTabRowDeepProps =
        ScrollableTabRowDeepProps(
            tabs = listOf("All", "Music", "Podcasts", "Live", "News"),
            onTabSelected = "onTabSelected",
        )

    /** Emits the ScrollableTabRow composable call for [props]. */
    public fun emit(
        props: ScrollableTabRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ScrollableTabRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.edgePadding != 52f) args += "edgePadding = " + deepDpLiteral(props.edgePadding)
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedTabIndex"] ?: props.selectedTabIndex.toString()
        val callbackOverride = overrides["onTabSelected"]
        val trailing =
            props.tabs
                .mapIndexed { index, tab ->
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onTabSelected, "onTabSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "Tab(selected = " + index + " == " + selectedValue + ", onClick = " + click + ", text = { Text(" +
                        deepStringLiteral(tab) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("ScrollableTabRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ScrollableTabRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Tab"
        imports += "androidx.compose.material3.Text"
        if (props.edgePadding != 52f) imports += "androidx.compose.ui.unit.dp"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ScrollableTabRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.edgePadding <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "scrollableTabRow.edgePadding.negative",
                    "Edge padding must not be negative",
                    prop = "edgePadding",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted ScrollableTabRow. */
    public fun semanticsSpec(props: ScrollableTabRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ScrollableTabRowDeepProps,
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
            "@Preview(name = \"ScrollableTabRow\", showBackground = true)\n@Composable\nprivate fun " +
                "ScrollableTabRowDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted ScrollableTabRow owning its selectedTabIndex state locally. */
    public fun emitHoisted(
        props: ScrollableTabRowDeepProps,
        stateName: String = "selectedTabIndex",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Int",
                initialValue = props.selectedTabIndex.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selectedTabIndex" to stateName, "onTabSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the PrimaryTabRow composable. Primary tab row with a full width indicator.
 *
 * @property tabs Tab labels in order.
 * @property selectedTabIndex Index of the selected tab.
 * @property onTabSelected Selection handler name receiving the index.
 * @property containerColor Row container color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class PrimaryTabRowDeepProps(
    val tabs: List<String> = emptyList(),
    val selectedTabIndex: Int = 0,
    val onTabSelected: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the PrimaryTabRow composable: Primary tab row with a full width indicator. */
public object PrimaryTabRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "PrimaryTabRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "PrimaryTabRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.PrimaryTabRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tabs",
            "selectedTabIndex",
            "onTabSelected",
            "containerColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): PrimaryTabRowDeepProps =
        PrimaryTabRowDeepProps(tabs = listOf("Flights", "Hotels"), onTabSelected = "onTabSelected")

    /** Emits the PrimaryTabRow composable call for [props]. */
    public fun emit(
        props: PrimaryTabRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: PrimaryTabRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedTabIndex"] ?: props.selectedTabIndex.toString()
        val callbackOverride = overrides["onTabSelected"]
        val trailing =
            props.tabs
                .mapIndexed { index, tab ->
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onTabSelected, "onTabSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "Tab(selected = " + index + " == " + selectedValue + ", onClick = " + click + ", text = { Text(" +
                        deepStringLiteral(tab) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("PrimaryTabRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: PrimaryTabRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Tab"
        imports += "androidx.compose.material3.Text"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: PrimaryTabRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.tabs.size <
            2
        ) {
            diagnostics +=
                DeepDiagnostic("primaryTabRow.tabs.tooFew", "PrimaryTabRow needs at least two tabs", prop = "tabs")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted PrimaryTabRow. */
    public fun semanticsSpec(props: PrimaryTabRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: PrimaryTabRowDeepProps,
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
            "@Preview(name = \"PrimaryTabRow\", showBackground = true)\n@Composable\nprivate fun " +
                "PrimaryTabRowDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted PrimaryTabRow owning its selectedTabIndex state locally. */
    public fun emitHoisted(
        props: PrimaryTabRowDeepProps,
        stateName: String = "selectedTabIndex",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Int",
                initialValue = props.selectedTabIndex.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selectedTabIndex" to stateName, "onTabSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the SecondaryTabRow composable. Secondary tab row with a thin indicator.
 *
 * @property tabs Tab labels in order.
 * @property selectedTabIndex Index of the selected tab.
 * @property onTabSelected Selection handler name receiving the index.
 * @property containerColor Row container color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SecondaryTabRowDeepProps(
    val tabs: List<String> = emptyList(),
    val selectedTabIndex: Int = 0,
    val onTabSelected: String = "",
    val containerColor: String = "MaterialTheme.colorScheme.surface",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the SecondaryTabRow composable: Secondary tab row with a thin indicator. */
public object SecondaryTabRowDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "SecondaryTabRow"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "SecondaryTabRow"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.SecondaryTabRow", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tabs",
            "selectedTabIndex",
            "onTabSelected",
            "containerColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SecondaryTabRowDeepProps =
        SecondaryTabRowDeepProps(
            tabs = listOf("Songs", "Albums", "Artists"),
            selectedTabIndex = 2,
            onTabSelected = "onTabSelected",
        )

    /** Emits the SecondaryTabRow composable call for [props]. */
    public fun emit(
        props: SecondaryTabRowDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SecondaryTabRowDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val selectedValue = overrides["selectedTabIndex"] ?: props.selectedTabIndex.toString()
        val callbackOverride = overrides["onTabSelected"]
        val trailing =
            props.tabs
                .mapIndexed { index, tab ->
                    val click =
                        if (callbackOverride !=
                            null
                        ) {
                            callbackOverride.replace("it", index.toString())
                        } else {
                            "{ " +
                                deepSanitizeIdentifier(props.onTabSelected, "onTabSelected") +
                                "(" +
                                index +
                                ") }"
                        }
                    "Tab(selected = " + index + " == " + selectedValue + ", onClick = " + click + ", text = { Text(" +
                        deepStringLiteral(tab) +
                        ") })"
                }.joinToString("\n")
        val code = deepFormatCall("SecondaryTabRow", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SecondaryTabRowDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Tab"
        imports += "androidx.compose.material3.Text"
        if (props.containerColor !=
            "MaterialTheme.colorScheme.surface"
        ) {
            imports += deepColorImports(props.containerColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SecondaryTabRowDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.tabs.size <
            2
        ) {
            diagnostics +=
                DeepDiagnostic("secondaryTabRow.tabs.tooFew", "SecondaryTabRow needs at least two tabs", prop = "tabs")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted SecondaryTabRow. */
    public fun semanticsSpec(props: SecondaryTabRowDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SecondaryTabRowDeepProps,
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
            "@Preview(name = \"SecondaryTabRow\", showBackground = true)\n@Composable\nprivate fun " +
                "SecondaryTabRowDeepPreview() {\n    MaterialTheme {\n" +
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

    /** Emits a state hoisted SecondaryTabRow owning its selectedTabIndex state locally. */
    public fun emitHoisted(
        props: SecondaryTabRowDeepProps,
        stateName: String = "selectedTabIndex",
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet {
        val spec =
            DeepStateSpec(
                name = stateName,
                type = "Int",
                initialValue = props.selectedTabIndex.toString(),
                storage = DeepStateStorage.REMEMBER_SAVEABLE,
            )
        val body =
            emitInternal(
                props,
                mapOf("selectedTabIndex" to stateName, "onTabSelected" to "{ " + stateName + " = it }"),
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
 * Properties for the Tab composable. One tab inside a tab row.
 *
 * @property selected Whether this tab is selected.
 * @property onClick Click handler name selecting this tab.
 * @property text Tab label text.
 * @property icon Optional tab icon name.
 * @property enabled Whether the tab is enabled.
 * @property selectedContentColor Content color while selected.
 * @property unselectedContentColor Content color while unselected.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TabDeepProps(
    val selected: Boolean,
    val onClick: String,
    val text: String = "",
    val icon: String = "",
    val enabled: Boolean = true,
    val selectedContentColor: String = "MaterialTheme.colorScheme.primary",
    val unselectedContentColor: String = "MaterialTheme.colorScheme.onSurfaceVariant",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Tab composable: One tab inside a tab row. */
public object TabDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Tab"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Tab"

    /** Category grouping this component in the catalog. */
    public val category: String = "Navigation"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Tab", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "selected",
            "onClick",
            "text",
            "icon",
            "enabled",
            "selectedContentColor",
            "unselectedContentColor",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TabDeepProps =
        TabDeepProps(selected = true, onClick = "onOverviewClick", text = "Overview")

    /** Emits the Tab composable call for [props]. */
    public fun emit(
        props: TabDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TabDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "selected = " + (overrides["selected"] ?: props.selected.toString())
        args += "onClick = " + (overrides["onClick"] ?: deepSanitizeIdentifier(props.onClick, "onClick"))
        if (props.text.isNotEmpty()) args += "text = { Text(" + deepResolveTextExpression(props.text) + ") }"
        if (props.icon.isNotEmpty()) {
            args +=
                "icon = { Icon(" + deepIconExpression(props.icon) + ", contentDescription = null) }"
        }
        if (props.enabled != true) args += "enabled = " + props.enabled.toString()
        if (props.selectedContentColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            args +=
                "selectedContentColor = " + deepResolveColorExpression(props.selectedContentColor)
        }
        if (props.unselectedContentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            args +=
                "unselectedContentColor = " + deepResolveColorExpression(props.unselectedContentColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("Tab", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TabDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.text.isNotEmpty()) imports += "androidx.compose.material3.Text"
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material3.Icon"
        if (props.selectedContentColor !=
            "MaterialTheme.colorScheme.primary"
        ) {
            imports += deepColorImports(props.selectedContentColor)
        }
        if (props.unselectedContentColor !=
            "MaterialTheme.colorScheme.onSurfaceVariant"
        ) {
            imports += deepColorImports(props.unselectedContentColor)
        }
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TabDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Tab. */
    public fun semanticsSpec(props: TabDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "tab",
            contentDescription = props.contentDescription,
            stateDescription = if (props.selected) "Selected" else "Not selected",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TabDeepProps,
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
            "@Preview(name = \"Tab\", showBackground = true)\n@Composable\nprivate fun TabDeepPreview() {\n " +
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

    /** Emits a state hoisted Tab owning its selected state locally. */
    public fun emitHoisted(
        props: TabDeepProps,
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
