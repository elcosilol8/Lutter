
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Properties for the Text composable. Material 3 text with style, overflow and line limits.
 *
 * @property text Text to display, literal or string resource reference.
 * @property style Text style expression.
 * @property color Text color or theme role.
 * @property fontSize Font size override in scalable pixels, zero keeps the style size.
 * @property fontWeight Font weight override.
 * @property fontStyle Font style override.
 * @property letterSpacing Letter spacing override in scalable pixels.
 * @property lineHeight Line height override in scalable pixels.
 * @property textAlign Horizontal text alignment.
 * @property textDecoration Text decoration.
 * @property overflow Overflow behavior for long text.
 * @property softWrap Whether text wraps at soft line breaks.
 * @property maxLines Maximum number of lines.
 * @property minLines Minimum number of lines.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class TextDeepProps(
    val text: String,
    val style: String = "MaterialTheme.typography.bodyLarge",
    val color: String = "MaterialTheme.colorScheme.onSurface",
    val fontSize: Float = 0f,
    val fontWeight: String = "",
    val fontStyle: String = "",
    val letterSpacing: Float = 0f,
    val lineHeight: Float = 0f,
    val textAlign: String = "",
    val textDecoration: String = "",
    val overflow: String = "TextOverflow.Clip",
    val softWrap: Boolean = true,
    val maxLines: Int = Int.MAX_VALUE,
    val minLines: Int = 1,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/**
 * Deepening Compose emitters for textmedia components.
 *
 * Emitter for the Text composable: Material 3 text with style, overflow and line limits.
 */
public object TextDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Text"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Text"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Text", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "style",
            "color",
            "fontSize",
            "fontWeight",
            "fontStyle",
            "letterSpacing",
            "lineHeight",
            "textAlign",
            "textDecoration",
            "overflow",
            "softWrap",
            "maxLines",
            "minLines",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TextDeepProps = TextDeepProps(text = "Hello world")

    /** Emits the Text composable call for [props]. */
    public fun emit(
        props: TextDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: TextDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "text = " + deepResolveTextExpression(props.text)
        if (props.style != "MaterialTheme.typography.bodyLarge") args += "style = " + props.style
        if (props.color !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            args += "color = " + deepResolveColorExpression(props.color)
        }
        if (props.fontSize != 0f) args += "fontSize = " + deepSpLiteral(props.fontSize)
        if (props.fontWeight.isNotEmpty()) args += "fontWeight = " + props.fontWeight
        if (props.fontStyle.isNotEmpty()) args += "fontStyle = " + props.fontStyle
        if (props.letterSpacing != 0f) args += "letterSpacing = " + deepSpLiteral(props.letterSpacing)
        if (props.lineHeight != 0f) args += "lineHeight = " + deepSpLiteral(props.lineHeight)
        if (props.textAlign.isNotEmpty()) args += "textAlign = " + props.textAlign
        if (props.textDecoration.isNotEmpty()) args += "textDecoration = " + props.textDecoration
        if (props.overflow != "TextOverflow.Clip") args += "overflow = " + props.overflow
        if (props.softWrap != true) args += "softWrap = " + props.softWrap.toString()
        if (props.maxLines != Int.MAX_VALUE) args += "maxLines = " + props.maxLines.toString()
        if (props.minLines != 1) args += "minLines = " + props.minLines.toString()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("Text", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: TextDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.text.isNotEmpty()) imports += deepResourceImports(props.text)
        if (props.style != "MaterialTheme.typography.bodyLarge") imports += "androidx.compose.material3.MaterialTheme"
        if (props.color != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.color)
        if (props.fontSize != 0f) imports += "androidx.compose.ui.unit.sp"
        if (props.fontWeight.isNotEmpty()) imports += "androidx.compose.ui.text.font.FontWeight"
        if (props.fontStyle.isNotEmpty()) imports += "androidx.compose.ui.text.font.FontStyle"
        if (props.letterSpacing != 0f) imports += "androidx.compose.ui.unit.sp"
        if (props.lineHeight != 0f) imports += "androidx.compose.ui.unit.sp"
        if (props.textAlign.isNotEmpty()) imports += "androidx.compose.ui.text.style.TextAlign"
        if (props.textDecoration.isNotEmpty()) imports += "androidx.compose.ui.text.style.TextDecoration"
        if (props.overflow != "TextOverflow.Clip") imports += "androidx.compose.ui.text.style.TextOverflow"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TextDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.fontWeight.isNotEmpty() &&
            props.fontWeight !in
            setOf(
                "FontWeight.Light",
                "FontWeight.Normal",
                "FontWeight.Medium",
                "FontWeight.SemiBold",
                "FontWeight.Bold",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "text.fontWeight.enum",
                    "Text fontWeight must be one of the supported values",
                    prop = "fontWeight",
                )
        }
        if (props.fontStyle.isNotEmpty() &&
            props.fontStyle !in setOf("FontStyle.Normal", "FontStyle.Italic")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "text.fontStyle.enum",
                    "Text fontStyle must be one of the supported values",
                    prop = "fontStyle",
                )
        }
        if (props.textAlign.isNotEmpty() &&
            props.textAlign !in setOf("TextAlign.Start", "TextAlign.Center", "TextAlign.End", "TextAlign.Justify")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "text.textAlign.enum",
                    "Text textAlign must be one of the supported values",
                    prop = "textAlign",
                )
        }
        if (props.textDecoration.isNotEmpty() &&
            props.textDecoration !in
            setOf("TextDecoration.None", "TextDecoration.Underline", "TextDecoration.LineThrough")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "text.textDecoration.enum",
                    "Text textDecoration must be one of the supported values",
                    prop = "textDecoration",
                )
        }
        if (props.overflow !in
            setOf("TextOverflow.Clip", "TextOverflow.Ellipsis", "TextOverflow.Visible")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "text.overflow.enum",
                    "Text overflow must be one of the supported values",
                    prop = "overflow",
                )
        }
        if (props.maxLines <
            1
        ) {
            diagnostics +=
                DeepDiagnostic("text.maxLines.positive", "Text maxLines must be at least 1", prop = "maxLines")
        }
        if (props.minLines >
            props.maxLines
        ) {
            diagnostics +=
                DeepDiagnostic("text.minLines.exceedsMax", "Text minLines must not exceed maxLines", prop = "minLines")
        }
        if (props.fontSize <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic("text.fontSize.negative", "Text fontSize must not be negative", prop = "fontSize")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Text. */
    public fun semanticsSpec(props: TextDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: TextDeepProps,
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
            "@Preview(name = \"Text\", showBackground = true)\n@Composable\nprivate fun TextDeepPreview() " +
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
 * Properties for the Icon composable. Material icon glyph with tint and decorative handling.
 *
 * @property icon Material icon name such as Add or ArrowBack.
 * @property tint Icon tint color or theme role.
 * @property size Icon size in density pixels.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class IconDeepProps(
    val icon: String,
    val tint: String = "MaterialTheme.colorScheme.onSurface",
    val size: Float = 24f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Icon composable: Material icon glyph with tint and decorative handling. */
public object IconDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Icon"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Icon"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Icon", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> = listOf("icon", "tint", "size", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): IconDeepProps = IconDeepProps(icon = "Add", contentDescription = "Add item")

    /** Emits the Icon composable call for [props]. */
    public fun emit(
        props: IconDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: IconDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.tint !=
            "MaterialTheme.colorScheme.onSurface"
        ) {
            args += "tint = " + deepResolveColorExpression(props.tint)
        }
        args +=
            "contentDescription = " +
            if (props.contentDescription.isEmpty()) "null" else deepStringLiteral(props.contentDescription)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("Icon", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: IconDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.icon.isNotEmpty()) imports += "androidx.compose.material.icons.Icons"
        if (props.icon.isNotEmpty()) {
            imports +=
                "androidx.compose.material.icons.filled." + deepIconMemberName(props.icon)
        }
        if (props.tint != "MaterialTheme.colorScheme.onSurface") imports += deepColorImports(props.tint)
        if (props.size != 24f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: IconDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.size <=
            0f
        ) {
            diagnostics += DeepDiagnostic("icon.size.positive", "Icon size must be positive", prop = "size")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Icon. */
    public fun semanticsSpec(props: IconDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "image",
            contentDescription = "",
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: IconDeepProps,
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
            "@Preview(name = \"Icon\", showBackground = true)\n@Composable\nprivate fun IconDeepPreview() " +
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
 * Properties for the Image composable. Bitmap or painter image with content scale and alignment.
 *
 * @property src Painter expression or drawable resource reference.
 * @property contentScale How the image scales into its bounds.
 * @property alignment Alignment inside the bounds.
 * @property alpha Opacity from zero to one.
 * @property colorFilter Optional color filter expression.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class ImageDeepProps(
    val src: String,
    val contentScale: String = "ContentScale.Fit",
    val alignment: String = "Alignment.Center",
    val alpha: Float = 1f,
    val colorFilter: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Image composable: Bitmap or painter image with content scale and alignment. */
public object ImageDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Image"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Image"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.foundation.Image", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("src", "contentScale", "alignment", "alpha", "colorFilter", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ImageDeepProps =
        ImageDeepProps(src = "painterResource(R.drawable.logo)", contentDescription = "App logo")

    /** Emits the Image composable call for [props]. */
    public fun emit(
        props: ImageDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: ImageDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.contentScale != "ContentScale.Fit") args += "contentScale = " + props.contentScale
        if (props.alignment != "Alignment.Center") args += "alignment = " + props.alignment
        if (props.alpha != 1f) args += "alpha = " + deepFloatLiteral(props.alpha)
        if (props.colorFilter.isNotEmpty()) args += "colorFilter = " + props.colorFilter
        args +=
            "contentDescription = " +
            if (props.contentDescription.isEmpty()) "null" else deepStringLiteral(props.contentDescription)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("Image", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: ImageDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.contentScale != "ContentScale.Fit") imports += "androidx.compose.ui.layout.ContentScale"
        if (props.alignment != "Alignment.Center") imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ImageDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentScale !in
            setOf(
                "ContentScale.Fit",
                "ContentScale.Crop",
                "ContentScale.FillBounds",
                "ContentScale.FillWidth",
                "ContentScale.FillHeight",
                "ContentScale.Inside",
                "ContentScale.None",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "image.contentScale.enum",
                    "Image contentScale must be one of the supported values",
                    prop = "contentScale",
                )
        }
        if (props.alignment !in
            setOf(
                "Alignment.Center",
                "Alignment.TopStart",
                "Alignment.TopCenter",
                "Alignment.TopEnd",
                "Alignment.CenterStart",
                "Alignment.CenterEnd",
                "Alignment.BottomStart",
                "Alignment.BottomCenter",
                "Alignment.BottomEnd",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "image.alignment.enum",
                    "Image alignment must be one of the supported values",
                    prop = "alignment",
                )
        }
        if (props.alpha < 0f ||
            props.alpha > 1f
        ) {
            diagnostics +=
                DeepDiagnostic("image.alpha.range", "Image alpha must be between 0 and 1", prop = "alpha")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Image. */
    public fun semanticsSpec(props: ImageDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "image",
            contentDescription = "",
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: ImageDeepProps,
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
            "@Preview(name = \"Image\", showBackground = true)\n@Composable\nprivate fun ImageDeepPreview() " +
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
 * Properties for the AsyncImage composable. Coil asynchronous image loaded from a model such as a URL.
 *
 * @property model Image model such as a URL or file path.
 * @property placeholder Placeholder painter expression while loading.
 * @property error Error painter expression when loading fails.
 * @property fallback Fallback painter expression for a null model.
 * @property contentScale How the image scales into its bounds.
 * @property alignment Alignment inside the bounds.
 * @property alpha Opacity from zero to one.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class AsyncImageDeepProps(
    val model: String,
    val placeholder: String = "",
    val error: String = "",
    val fallback: String = "",
    val contentScale: String = "ContentScale.Crop",
    val alignment: String = "Alignment.Center",
    val alpha: Float = 1f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the AsyncImage composable: Coil asynchronous image loaded from a model such as a URL. */
public object AsyncImageDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "AsyncImage"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "AsyncImage"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("coil.compose.AsyncImage", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "model",
            "placeholder",
            "error",
            "fallback",
            "contentScale",
            "alignment",
            "alpha",
            "modifiers",
            "testTag",
            "contentDescription",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): AsyncImageDeepProps =
        AsyncImageDeepProps(model = "https://example.com/photo.jpg", contentDescription = "Profile photo")

    /** Emits the AsyncImage composable call for [props]. */
    public fun emit(
        props: AsyncImageDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: AsyncImageDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args += "model = " + deepResolveTextExpression(props.model)
        if (props.placeholder.isNotEmpty()) args += "placeholder = " + props.placeholder
        if (props.error.isNotEmpty()) args += "error = " + props.error
        if (props.fallback.isNotEmpty()) args += "fallback = " + props.fallback
        if (props.contentScale != "ContentScale.Crop") args += "contentScale = " + props.contentScale
        if (props.alignment != "Alignment.Center") args += "alignment = " + props.alignment
        if (props.alpha != 1f) args += "alpha = " + deepFloatLiteral(props.alpha)
        args +=
            "contentDescription = " +
            if (props.contentDescription.isEmpty()) "null" else deepStringLiteral(props.contentDescription)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("AsyncImage", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: AsyncImageDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.model.isNotEmpty()) imports += deepResourceImports(props.model)
        if (props.contentScale != "ContentScale.Crop") imports += "androidx.compose.ui.layout.ContentScale"
        if (props.alignment != "Alignment.Center") imports += "androidx.compose.ui.Alignment"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: AsyncImageDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.contentScale !in
            setOf("ContentScale.Fit", "ContentScale.Crop", "ContentScale.FillBounds", "ContentScale.Inside")
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "asyncImage.contentScale.enum",
                    "AsyncImage contentScale must be one of the supported values",
                    prop = "contentScale",
                )
        }
        if (props.alignment !in
            setOf(
                "Alignment.Center",
                "Alignment.TopStart",
                "Alignment.TopEnd",
                "Alignment.BottomStart",
                "Alignment.BottomEnd",
            )
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "asyncImage.alignment.enum",
                    "AsyncImage alignment must be one of the supported values",
                    prop = "alignment",
                )
        }
        if (props.model.isBlank()) {
            diagnostics +=
                DeepDiagnostic("asyncImage.model.blank", "AsyncImage model must not be blank", prop = "model")
        }
        if (props.alpha < 0f ||
            props.alpha > 1f
        ) {
            diagnostics +=
                DeepDiagnostic("asyncImage.alpha.range", "AsyncImage alpha must be between 0 and 1", prop = "alpha")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted AsyncImage. */
    public fun semanticsSpec(props: AsyncImageDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "image",
            contentDescription = "",
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: AsyncImageDeepProps,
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
            "@Preview(name = \"AsyncImage\", showBackground = true)\n@Composable\nprivate fun " +
                "AsyncImageDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Avatar composable. Circular avatar showing an image or initials fallback.
 *
 * @property image Optional avatar image painter expression.
 * @property initials Initials shown when no image is available.
 * @property size Avatar diameter in density pixels.
 * @property background Background color behind initials.
 * @property contentColor Initials color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class AvatarDeepProps(
    val image: String = "",
    val initials: String = "",
    val size: Float = 40f,
    val background: String = "MaterialTheme.colorScheme.primaryContainer",
    val contentColor: String = "MaterialTheme.colorScheme.onPrimaryContainer",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Avatar composable: Circular avatar showing an image or initials fallback. */
public object AvatarDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Avatar"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Box"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.Box", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("image", "initials", "size", "background", "contentColor", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): AvatarDeepProps = AvatarDeepProps(initials = "JR", contentDescription = "Jessica profile")

    /** Emits the Avatar composable call for [props]. */
    public fun emit(
        props: AvatarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: AvatarDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val avatarContent =
            when {
                props.image.isNotEmpty() -> {
                    "Image(painter = " + deepResolveImageExpression(props.image) +
                        ", contentDescription = " +
                        if (props.contentDescription.isEmpty()) {
                            "null"
                        } else {
                            deepStringLiteral(props.contentDescription) +
                                ", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())"
                        }
                }

                props.initials.isNotEmpty() -> {
                    "Text(" + deepStringLiteral(props.initials) + ", color = " +
                        deepResolveColorExpression(props.contentColor) +
                        ")"
                }

                else -> {
                    ""
                }
            }
        val code = deepFormatCall("Box", args, avatarContent, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: AvatarDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.foundation.layout.Box"
        imports += "androidx.compose.material3.Text"
        imports += "androidx.compose.foundation.Image"
        if (props.initials.isNotEmpty()) imports += deepResourceImports(props.initials)
        if (props.size != 40f) imports += "androidx.compose.ui.unit.dp"
        if (props.background !=
            "MaterialTheme.colorScheme.primaryContainer"
        ) {
            imports += deepColorImports(props.background)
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
    public fun validate(props: AvatarDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.size <=
            0f
        ) {
            diagnostics += DeepDiagnostic("avatar.size.positive", "Avatar size must be positive", prop = "size")
        }
        if (props.initials.length >
            3
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "avatar.initials.tooLong",
                    "Avatar initials should be at most 3 characters",
                    prop = "initials",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Avatar. */
    public fun semanticsSpec(props: AvatarDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "image",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: AvatarDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(props.size)
        builder.clip("CircleShape")
        builder.background(props.background)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Avatar\", showBackground = true)\n@Composable\nprivate fun " +
                "AvatarDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Badge composable. Small badge with an optional count, anchored by BadgedBox.
 *
 * @property count Count shown in the badge, zero shows a plain dot.
 * @property maxCount Counts above this render with a plus suffix.
 * @property containerColor Badge background color.
 * @property contentColor Badge text color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class BadgeDeepProps(
    val count: Int = 0,
    val maxCount: Int = 99,
    val containerColor: String = "MaterialTheme.colorScheme.error",
    val contentColor: String = "MaterialTheme.colorScheme.onError",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Badge composable: Small badge with an optional count, anchored by BadgedBox. */
public object BadgeDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Badge"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Badge"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.Badge", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("count", "maxCount", "containerColor", "contentColor", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): BadgeDeepProps = BadgeDeepProps(count = 3)

    /** Emits the Badge composable call for [props]. */
    public fun emit(
        props: BadgeDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: BadgeDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.containerColor !=
            "MaterialTheme.colorScheme.error"
        ) {
            args +=
                "containerColor = " + deepResolveColorExpression(props.containerColor)
        }
        if (props.contentColor !=
            "MaterialTheme.colorScheme.onError"
        ) {
            args +=
                "contentColor = " + deepResolveColorExpression(props.contentColor)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing =
            if (props.count >
                0
            ) {
                "Text(" +
                    deepStringLiteral(
                        if (props.count >
                            props.maxCount
                        ) {
                            props.maxCount.toString() + "+"
                        } else {
                            props.count.toString()
                        },
                    ) +
                    ")"
            } else {
                ""
            }
        val code = deepFormatCall("Badge", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: BadgeDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Text"
        if (props.containerColor != "MaterialTheme.colorScheme.error") imports += deepColorImports(props.containerColor)
        if (props.contentColor != "MaterialTheme.colorScheme.onError") imports += deepColorImports(props.contentColor)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: BadgeDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.count <
            0
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "badge.count.negative",
                    "Badge count must not be negative",
                    prop = "count",
                )
        }
        if (props.maxCount <
            1
        ) {
            diagnostics +=
                DeepDiagnostic("badge.maxCount.positive", "Badge maxCount must be positive", prop = "maxCount")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Badge. */
    public fun semanticsSpec(props: BadgeDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = if (props.count == 0) "New" else props.count.toString() + " unread",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: BadgeDeepProps,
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
            "@Preview(name = \"Badge\", showBackground = true)\n@Composable\nprivate fun BadgeDeepPreview() " +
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
 * Properties for the BadgedBox composable. Box anchoring a badge over its content, typically an icon.
 *
 * @property badgeCount Count shown in the anchored badge.
 * @property content Content the badge is anchored to.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class BadgedBoxDeepProps(
    val badgeCount: Int = 0,
    val content: String = "",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the BadgedBox composable: Box anchoring a badge over its content, typically an icon. */
public object BadgedBoxDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "BadgedBox"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "BadgedBox"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> = setOf("androidx.compose.material3.BadgedBox", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> = listOf("badgeCount", "content", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): BadgedBoxDeepProps =
        BadgedBoxDeepProps(badgeCount = 2, content = "Icon(Icons.Filled.Mail, contentDescription = null)")

    /** Emits the BadgedBox composable call for [props]. */
    public fun emit(
        props: BadgedBoxDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: BadgedBoxDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        args +=
            if (props.badgeCount >
                0
            ) {
                "badge = { Badge { Text(" + deepStringLiteral(props.badgeCount.toString()) + ") } }"
            } else {
                "badge = { Badge() }"
            }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = props.content
        val code = deepFormatCall("BadgedBox", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: BadgedBoxDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        imports += "androidx.compose.material3.Badge"
        imports += "androidx.compose.material3.Text"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: BadgedBoxDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.badgeCount <
            0
        ) {
            diagnostics +=
                DeepDiagnostic("badgedBox.count.negative", "BadgedBox count must not be negative", prop = "badgeCount")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted BadgedBox. */
    public fun semanticsSpec(props: BadgedBoxDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = true,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: BadgedBoxDeepProps,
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
            "@Preview(name = \"BadgedBox\", showBackground = true)\n@Composable\nprivate fun " +
                "BadgedBoxDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the HorizontalDivider composable. Hairline horizontal separator.
 *
 * @property thickness Divider thickness in density pixels.
 * @property color Divider color.
 * @property startIndent Indent from the start edge.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class HorizontalDividerDeepProps(
    val thickness: Float = 1f,
    val color: String = "MaterialTheme.colorScheme.outlineVariant",
    val startIndent: Float = 0f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the HorizontalDivider composable: Hairline horizontal separator. */
public object HorizontalDividerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "HorizontalDivider"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "HorizontalDivider"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.HorizontalDivider", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("thickness", "color", "startIndent", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): HorizontalDividerDeepProps = HorizontalDividerDeepProps()

    /** Emits the HorizontalDivider composable call for [props]. */
    public fun emit(
        props: HorizontalDividerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: HorizontalDividerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.thickness != 1f) args += "thickness = " + deepDpLiteral(props.thickness)
        if (props.color !=
            "MaterialTheme.colorScheme.outlineVariant"
        ) {
            args += "color = " + deepResolveColorExpression(props.color)
        }
        if (props.startIndent != 0f) args += "startIndent = " + deepDpLiteral(props.startIndent)
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("HorizontalDivider", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: HorizontalDividerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.thickness != 1f) imports += "androidx.compose.ui.unit.dp"
        if (props.color != "MaterialTheme.colorScheme.outlineVariant") imports += deepColorImports(props.color)
        if (props.startIndent != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: HorizontalDividerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.thickness <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "divider.thickness.negative",
                    "Divider thickness must not be negative",
                    prop = "thickness",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted HorizontalDivider. */
    public fun semanticsSpec(props: HorizontalDividerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: HorizontalDividerDeepProps,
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
            "@Preview(name = \"HorizontalDivider\", showBackground = true)\n@Composable\nprivate fun " +
                "HorizontalDividerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the VerticalDivider composable. Hairline vertical separator.
 *
 * @property thickness Divider thickness in density pixels.
 * @property color Divider color.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class VerticalDividerDeepProps(
    val thickness: Float = 1f,
    val color: String = "MaterialTheme.colorScheme.outlineVariant",
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the VerticalDivider composable: Hairline vertical separator. */
public object VerticalDividerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "VerticalDivider"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "VerticalDivider"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.material3.VerticalDivider", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> = listOf("thickness", "color", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): VerticalDividerDeepProps = VerticalDividerDeepProps()

    /** Emits the VerticalDivider composable call for [props]. */
    public fun emit(
        props: VerticalDividerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: VerticalDividerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        if (props.thickness != 1f) args += "thickness = " + deepDpLiteral(props.thickness)
        if (props.color !=
            "MaterialTheme.colorScheme.outlineVariant"
        ) {
            args += "color = " + deepResolveColorExpression(props.color)
        }
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("VerticalDivider", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: VerticalDividerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.thickness != 1f) imports += "androidx.compose.ui.unit.dp"
        if (props.color != "MaterialTheme.colorScheme.outlineVariant") imports += deepColorImports(props.color)
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: VerticalDividerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.thickness <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic(
                    "verticalDivider.thickness.negative",
                    "Divider thickness must not be negative",
                    prop = "thickness",
                )
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted VerticalDivider. */
    public fun semanticsSpec(props: VerticalDividerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: VerticalDividerDeepProps,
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
            "@Preview(name = \"VerticalDivider\", showBackground = true)\n@Composable\nprivate fun " +
                "VerticalDividerDeepPreview() {\n    MaterialTheme {\n" +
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
 * Properties for the Spacer composable. Fixed or weighted empty space.
 *
 * @property width Fixed width in density pixels.
 * @property height Fixed height in density pixels.
 * @property weight Layout weight inside a row or column, zero for fixed size.
 * @property modifiers Extra modifier expressions appended to the chain.
 * @property testTag Test tag applied through semantics.
 * @property contentDescription Accessibility content description.
 */
public data class SpacerDeepProps(
    val width: Float = 0f,
    val height: Float = 0f,
    val weight: Float = 0f,
    val modifiers: List<String> = emptyList(),
    val testTag: String = "",
    val contentDescription: String = "",
)

/** Emitter for the Spacer composable: Fixed or weighted empty space. */
public object SpacerDeepEmitter {
    /** Component name in the deepening catalog. */
    public val componentName: String = "Spacer"

    /** Compose function name emitted by this emitter. */
    public val composableName: String = "Spacer"

    /** Category grouping this component in the catalog. */
    public val category: String = "TextMedia"

    /** Imports every emission of this component requires. */
    public val baseImports: Set<String> =
        setOf("androidx.compose.foundation.layout.Spacer", "androidx.compose.ui.Modifier")

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf("width", "height", "weight", "modifiers", "testTag", "contentDescription")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SpacerDeepProps = SpacerDeepProps(height = 16f)

    /** Emits the Spacer composable call for [props]. */
    public fun emit(
        props: SpacerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): DeepSnippet = emitInternal(props, emptyMap(), options)

    private fun emitInternal(
        props: SpacerDeepProps,
        overrides: Map<String, String>,
        options: DeepEmitOptions,
    ): DeepSnippet {
        val args = mutableListOf<String>()
        val modifier = modifierChain(props, options)
        if (modifier.isNotEmpty()) args += "modifier = $modifier"
        val trailing = ""
        val code = deepFormatCall("Spacer", args, trailing, options)
        val pool = requiredImports(props) + deepComposeImportPool
        val imports = deepRemoveUnusedImports(pool, code).toSet()
        return DeepSnippet(code, imports, validate(props))
    }

    /** Imports required to compile the emission for [props] before optimization. */
    public fun requiredImports(props: SpacerDeepProps): Set<String> {
        val imports = baseImports.toMutableSet()
        if (props.width != 0f) imports += "androidx.compose.ui.unit.dp"
        if (props.height != 0f) imports += "androidx.compose.ui.unit.dp"
        imports += semanticsSpec(props).imports()
        return imports
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SpacerDeepProps): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        if (props.width < 0f ||
            props.height < 0f
        ) {
            diagnostics +=
                DeepDiagnostic("spacer.size.negative", "Spacer size must not be negative", prop = "width")
        }
        if (props.weight <
            0f
        ) {
            diagnostics +=
                DeepDiagnostic("spacer.weight.negative", "Spacer weight must not be negative", prop = "weight")
        }
        diagnostics += semanticsSpec(props).validate(componentName)
        return deepSortDiagnostics(deepDedupeDiagnostics(diagnostics))
    }

    /** Accessibility semantics applied to the emitted Spacer. */
    public fun semanticsSpec(props: SpacerDeepProps): DeepSemanticsSpec =
        DeepSemanticsSpec(
            role = "",
            contentDescription = props.contentDescription,
            stateDescription = "",
            mergeDescendants = false,
            testTag = props.testTag,
        )

    /** Modifier chain for [props] in canonical layout, draw, input order. */
    public fun modifierChain(
        props: SpacerDeepProps,
        options: DeepEmitOptions = DeepEmitOptions(),
    ): String {
        val builder = DeepModifierBuilder()
        builder.size(widthDp = props.width, heightDp = props.height)
        if (props.weight > 0f) builder.weight(props.weight)
        for (modifier in props.modifiers) builder.add(DeepModifierKind.CUSTOM, modifier)
        builder.semantics(semanticsSpec(props))
        return builder.build(options)
    }

    /** Emits a preview function rendering the sample properties. */
    public fun emitPreview(options: DeepEmitOptions = DeepEmitOptions()): DeepSnippet {
        val sample = emit(sampleProps(), options)
        val code =
            "@Preview(name = \"Spacer\", showBackground = true)\n@Composable\nprivate fun " +
                "SpacerDeepPreview() {\n    MaterialTheme {\n" +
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
