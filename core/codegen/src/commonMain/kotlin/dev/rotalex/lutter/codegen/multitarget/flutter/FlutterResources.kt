package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtResource

/**
 * Resource generation: document resources become typed constant classes
 * (`AppStrings`, `AppAssets`, `AppColors`) plus the pubspec asset and font
 * declarations Flutter needs to bundle them.
 *
 * Resource kinds understood here are `string`, `image`, `font`, `color`
 * and `icon`. Unknown kinds are kept as string constants with a warning
 * rather than dropped.
 */
public object FlutterResources {
    /** File path of generated string constants. */
    public const val STRINGS_PATH: String = "lib/resources/app_strings.dart"

    /** File path of generated asset constants. */
    public const val ASSETS_PATH: String = "lib/resources/app_assets.dart"

    /** File path of generated colour constants. */
    public const val COLORS_PATH: String = "lib/resources/app_colors.dart"

    /**
     * Resources of one [kind], sorted by name for stable output.
     */
    public fun ofKind(
        document: MtDocument,
        kind: String,
    ): List<MtResource> =
        document.resources
            .filter { it.kind.equals(kind, ignoreCase = true) }
            .sortedBy { it.name }

    /**
     * Generates `app_strings.dart`, or null when the document has no
     * string resources.
     */
    public fun generateStrings(document: MtDocument): String? {
        val strings = ofKind(document, "string")
        if (strings.isEmpty()) return null
        val writer = DartWriter()
        writer.doc(
            "String resources generated from the document. Keeping copy in one " +
                "class makes localisation a mechanical replacement later.",
        )
        writer.braced("abstract final class AppStrings") {
            val registry = DartNameRegistry()
            for (resource in strings) {
                val name = registry.claim(DartNames.identifier(resource.name))
                doc("The `${resource.name}` string.")
                line("static const String $name = ${DartLiteral.string(resource.value)};")
                line()
            }
        }
        return writer.build()
    }

    /**
     * Asset path for an image resource: its value when it already looks
     * like a path, otherwise `assets/images/<name>` with the extension
     * preserved from the value.
     */
    public fun assetPath(resource: MtResource): String {
        val value = resource.value.trim()
        if (value.contains('/')) return value
        val extension = value.substringAfterLast('.', "")
        val base = DartNames.fileBase(resource.name, "image")
        return if (extension.isNotEmpty() && extension.length <= 5) {
            "assets/images/$base.$extension"
        } else {
            "assets/images/$base.png"
        }
    }

    /**
     * Generates `app_assets.dart`, or null when the document has no image
     * or icon resources.
     */
    public fun generateAssets(document: MtDocument): String? {
        val images = ofKind(document, "image")
        val icons = ofKind(document, "icon")
        if (images.isEmpty() && icons.isEmpty()) return null
        val writer = DartWriter()
        writer.doc("Asset paths generated from the document resources.")
        writer.braced("abstract final class AppAssets") {
            val registry = DartNameRegistry()
            for (resource in images) {
                val name = registry.claim(DartNames.identifier(resource.name))
                doc("The `${resource.name}` image asset.")
                line("static const String $name = ${DartLiteral.string(assetPath(resource))};")
                line()
            }
            for (resource in icons) {
                val name = registry.claim(DartNames.identifier(resource.name))
                doc("The `${resource.name}` icon asset.")
                line("static const String $name = ${DartLiteral.string(resource.value)};")
                line()
            }
        }
        return writer.build()
    }

    /**
     * Generates `app_colors.dart`, or null when the document has no colour
     * resources.
     */
    public fun generateColors(
        document: MtDocument,
        report: FlutterReport,
    ): String? {
        val colors = ofKind(document, "color")
        if (colors.isEmpty()) return null
        val writer = DartWriter()
        writer.line("import 'package:flutter/material.dart';")
        writer.line()
        writer.doc("Colour resources generated from the document.")
        writer.braced("abstract final class AppColors") {
            val registry = DartNameRegistry()
            for (resource in colors) {
                val name = registry.claim(DartNames.identifier(resource.name))
                val argb = FlutterColors.parseColorText(resource.value)
                if (argb == null) {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "colour resource '${resource.name}' value '${resource.value}' " +
                            "is not a colour and was replaced with black",
                    )
                }
                doc("The `${resource.name}` colour.")
                line(
                    "static const Color $name = " +
                        "${DartLiteral.color(argb ?: 0xFF000000L)};",
                )
                line()
            }
        }
        return writer.build()
    }

    /**
     * Pubspec asset entries: one directory entry per asset folder used by
     * image resources, deduplicated and sorted.
     */
    public fun pubspecAssets(document: MtDocument): List<String> {
        val directories = LinkedHashSet<String>()
        for (resource in ofKind(document, "image")) {
            val path = assetPath(resource)
            val directory = path.substringBeforeLast('/', "")
            if (directory.isNotEmpty()) directories += "$directory/"
        }
        return directories.sorted()
    }

    /**
     * One font family declaration for the pubspec.
     */
    public data class FontDeclaration(
        val family: String,
        val asset: String,
        val weight: Int?,
    )

    /**
     * Font declarations parsed from font resources. The value is the font
     * asset path; a trailing weight in the resource name such as
     * `Inter-Bold` or `Inter700` becomes the pubspec weight.
     */
    public fun fontDeclarations(document: MtDocument): List<FontDeclaration> =
        ofKind(document, "font")
            .map { resource ->
                val weight = fontWeightOf(resource.name)
                val family =
                    resource.name
                        .replace(
                            Regex(
                                """[-_ ]?(Thin|ExtraLight|Light|Regular|Medium|SemiBold|Bold|ExtraBold|Black|\d{3})$""",
                                RegexOption.IGNORE_CASE,
                            ),
                            "",
                        ).ifEmpty { resource.name }
                FontDeclaration(
                    family = DartNames.titleCase(family).replace(" ", ""),
                    asset = resource.value,
                    weight = weight,
                )
            }.sortedBy { it.family }

    /**
     * Numeric font weight encoded in a font resource name, or null.
     */
    public fun fontWeightOf(name: String): Int? {
        val lower = name.lowercase()
        val named =
            listOf(
                "extralight" to 200,
                "semibold" to 600,
                "extrabold" to 800,
                "thin" to 100,
                "light" to 300,
                "regular" to 400,
                "medium" to 500,
                "bold" to 700,
                "black" to 900,
            )
        for ((suffix, weight) in named) {
            if (lower.endsWith(suffix)) return weight
        }
        val digits =
            Regex("""(\d{3})$""")
                .find(lower)
                ?.groupValues
                ?.get(1)
                ?.toIntOrNull()
        return digits?.takeIf { it in 100..900 }
    }

    /**
     * Reports resources whose kind this backend does not understand.
     */
    public fun validate(
        document: MtDocument,
        report: FlutterReport,
    ) {
        val known = setOf("string", "image", "font", "color", "icon")
        for (resource in document.resources) {
            if (resource.kind.lowercase() !in known) {
                report.warning(
                    FlutterDiagnosticCode.UNKNOWN_PROP,
                    "resource '${resource.name}' has unknown kind '${resource.kind}' " +
                        "and was not generated",
                )
            }
            if (resource.value.isBlank()) {
                report.warning(
                    FlutterDiagnosticCode.MISSING_RESOURCE,
                    "resource '${resource.name}' has an empty value",
                )
            }
        }
        val names = document.resources.map { it.name }
        val duplicates = names.groupBy { it }.filterValues { it.size > 1 }.keys
        for (duplicate in duplicates.sorted()) {
            report.error(
                FlutterDiagnosticCode.DUPLICATE_NAME,
                "resource name '$duplicate' is defined more than once",
            )
        }
    }
}
