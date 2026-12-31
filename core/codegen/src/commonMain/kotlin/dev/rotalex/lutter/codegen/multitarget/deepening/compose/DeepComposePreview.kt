/**
 * Preview annotation and preview function emission for generated Compose code.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/** Device specifications usable in preview annotations. */
public val deepPreviewDevices: Map<String, String> =
    mapOf(
        "pixel7" to "spec:width=412dp,height=915dp,dpi=420",
        "pixelFold" to "spec:width=841dp,height=701dp,dpi=420",
        "tablet" to "spec:width=1280dp,height=800dp,dpi=240",
        "smallPhone" to "spec:width=320dp,height=640dp,dpi=320",
        "desktop" to "spec:width=1920dp,height=1080dp,dpi=160",
    )

/**
 * One preview variant to emit for a component.
 *
 * @property name preview display name.
 * @property darkMode whether the preview uses night ui mode.
 * @property fontScale font scale factor, 1.0 for the default.
 * @property device device specification key from [deepPreviewDevices], empty for default.
 * @property locale locale tag such as `es`, empty for default.
 * @property showBackground whether the preview draws a background.
 * @property widthDp explicit preview width in dp, 0 for wrap content.
 * @property heightDp explicit preview height in dp, 0 for wrap content.
 */
public data class DeepPreviewVariant(
    val name: String,
    val darkMode: Boolean = false,
    val fontScale: Float = 1f,
    val device: String = "",
    val locale: String = "",
    val showBackground: Boolean = true,
    val widthDp: Int = 0,
    val heightDp: Int = 0,
) {
    /** Emits the `@Preview` annotation for this variant. */
    public fun annotation(): String {
        val args = mutableListOf<String>()
        args += "name = " + deepStringLiteral(name)
        if (showBackground) args += "showBackground = true"
        if (darkMode) args += "uiMode = Configuration.UI_MODE_NIGHT_YES"
        if (fontScale != 1f) args += "fontScale = " + deepFloatLiteral(fontScale)
        val deviceSpec = deepPreviewDevices[device]
        if (deviceSpec != null) args += "device = " + deepStringLiteral(deviceSpec)
        if (locale.isNotEmpty()) args += "locale = " + deepStringLiteral(locale)
        if (widthDp > 0) args += "widthDp = $widthDp"
        if (heightDp > 0) args += "heightDp = $heightDp"
        return "@Preview(" + args.joinToString(", ") + ")"
    }

    /** Imports required by [annotation]. */
    public fun imports(): Set<String> {
        val imports = mutableSetOf("androidx.compose.ui.tooling.preview.Preview")
        if (darkMode) imports += "android.content.res.Configuration"
        return imports
    }
}

/** Standard preview variants covering light, dark, large font and a small device. */
public fun deepStandardPreviewVariants(componentName: String): List<DeepPreviewVariant> =
    listOf(
        DeepPreviewVariant(name = "$componentName light"),
        DeepPreviewVariant(name = "$componentName dark", darkMode = true),
        DeepPreviewVariant(name = "$componentName large font", fontScale = 1.3f),
        DeepPreviewVariant(name = "$componentName small phone", device = "smallPhone"),
        DeepPreviewVariant(name = "$componentName spanish", locale = "es"),
    )

/**
 * Emits one preview function per variant, each rendering [body] inside the app theme.
 *
 * Function names are derived from the component name and variant name and deduped, so the
 * emitted file always compiles even when variant names collide after sanitization.
 */
public fun deepEmitPreviews(
    componentName: String,
    body: String,
    variants: List<DeepPreviewVariant> = deepStandardPreviewVariants(componentName),
    themeName: String = "MaterialTheme",
): DeepSnippet {
    val baseName = deepSanitizeComposableName(componentName)
    val functionNames =
        deepDedupeNames(
            variants.map { variant ->
                baseName + deepToPascalCase(variant.name.removePrefix(componentName)) + "Preview"
            },
        )
    val builder = StringBuilder()
    val imports =
        mutableSetOf(
            "androidx.compose.runtime.Composable",
            "androidx.compose.material3.MaterialTheme",
        )
    variants.forEachIndexed { index, variant ->
        if (index > 0) builder.append("\n\n")
        builder.append(variant.annotation()).append("\n")
        builder.append("@Composable\n")
        builder.append("private fun ").append(functionNames[index]).append("() {\n")
        builder.append("    ").append(themeName).append(" {\n")
        builder.append(deepIndentLines(body.trim('\n'), 8)).append("\n")
        builder.append("    }\n")
        builder.append("}")
        imports += variant.imports()
    }
    return DeepSnippet(builder.toString(), imports)
}

/** Emits a multi preview annotation class combining several variants. */
public fun deepEmitMultiPreviewAnnotation(
    annotationName: String,
    variants: List<DeepPreviewVariant>,
): DeepSnippet {
    val safeName = deepSanitizeComposableName(annotationName)
    val builder = StringBuilder()
    val imports = mutableSetOf<String>()
    for (variant in variants) {
        builder.append(variant.annotation()).append("\n")
        imports += variant.imports()
    }
    builder.append("annotation class ").append(safeName)
    return DeepSnippet(builder.toString(), imports)
}

/** Emits a preview parameter provider with sample values. */
public fun deepEmitPreviewParameterProvider(
    providerName: String,
    valueType: String,
    sampleValues: List<String>,
): DeepSnippet {
    val safeName = deepSanitizeComposableName(providerName)
    val values = sampleValues.joinToString(",\n") { "        $it" }
    val code =
        buildString {
            append("class ").append(safeName)
            append(" : PreviewParameterProvider<").append(valueType).append("> {\n")
            append("    override val values: Sequence<").append(valueType).append("> = sequenceOf(\n")
            append(values).append(",\n")
            append("    )\n")
            append("}")
        }
    return DeepSnippet(
        code,
        setOf("androidx.compose.ui.tooling.preview.PreviewParameterProvider"),
    )
}

/** Emits a preview that renders a component in every state of a boolean property. */
public fun deepEmitBooleanStatePreviews(
    componentName: String,
    propName: String,
    bodyForState: (Boolean) -> String,
): DeepSnippet {
    val baseName = deepSanitizeComposableName(componentName)
    val propPascal = deepToPascalCase(propName)
    val builder = StringBuilder()
    for ((index, state) in listOf(true, false).withIndex()) {
        if (index > 0) builder.append("\n\n")
        val suffix = if (state) "On" else "Off"
        builder
            .append("@Preview(name = ")
            .append(deepStringLiteral("$componentName $propName $suffix"))
            .append(", showBackground = true)\n")
        builder.append("@Composable\n")
        builder
            .append("private fun ")
            .append(baseName)
            .append(propPascal)
            .append(suffix)
            .append("Preview() {\n")
        builder.append("    MaterialTheme {\n")
        builder.append(deepIndentLines(bodyForState(state).trim('\n'), 8)).append("\n")
        builder.append("    }\n")
        builder.append("}")
    }
    return DeepSnippet(
        builder.toString(),
        setOf(
            "androidx.compose.runtime.Composable",
            "androidx.compose.material3.MaterialTheme",
            "androidx.compose.ui.tooling.preview.Preview",
        ),
    )
}

/** Validates preview variants for unknown devices and unreasonable font scales. */
public fun deepValidatePreviewVariants(variants: List<DeepPreviewVariant>): List<DeepDiagnostic> {
    val diagnostics = mutableListOf<DeepDiagnostic>()
    for (variant in variants) {
        if (variant.device.isNotEmpty() && variant.device !in deepPreviewDevices) {
            diagnostics +=
                DeepDiagnostic(
                    code = "preview.unknownDevice",
                    message = "Unknown preview device '${variant.device}' in ${variant.name}",
                    prop = "device",
                )
        }
        if (variant.fontScale < 0.5f || variant.fontScale > 2f) {
            diagnostics +=
                DeepDiagnostic(
                    code = "preview.fontScaleRange",
                    message = "Preview font scale ${variant.fontScale} in ${variant.name} is outside 0.5 to 2.0",
                    severity = DeepSeverity.WARNING,
                    prop = "fontScale",
                )
        }
        if (variant.widthDp < 0 || variant.heightDp < 0) {
            diagnostics +=
                DeepDiagnostic(
                    code = "preview.negativeSize",
                    message = "Preview size must not be negative in ${variant.name}",
                    prop = "widthDp",
                )
        }
    }
    return diagnostics
}
