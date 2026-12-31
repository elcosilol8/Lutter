package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * Localisation generation from string resources.
 *
 * When a document carries string resources, the project gains an ARB
 * template (`lib/l10n/app_en.arb`), an `l10n.yaml` pointing Flutter's
 * generator at it, the `flutter_localizations` dependency and the
 * `MaterialApp` delegate wiring. The generated `AppStrings` constants stay
 * as the compile time fallback, so the app runs before localisation is
 * filled in for other locales.
 */
public object FlutterLocalization {
    /** File path of the localisation configuration. */
    public const val L10N_YAML_PATH: String = "l10n.yaml"

    /** File path of the English ARB template. */
    public const val ARB_PATH: String = "lib/l10n/app_en.arb"

    /** Default locale of the generated template. */
    public const val DEFAULT_LOCALE: String = "en"

    /**
     * True when the document has string resources to localise.
     */
    public fun needsLocalization(document: MtDocument): Boolean =
        FlutterResources.ofKind(document, "string").isNotEmpty()

    /**
     * Generates `l10n.yaml`.
     */
    public fun generateL10nYaml(): String {
        val writer = DartWriter()
        writer.line("arb-dir: lib/l10n")
        writer.line("template-arb-file: app_en.arb")
        writer.line("output-localization-file: app_localizations.dart")
        writer.line("output-dir: lib/l10n")
        writer.line("nullable-getter: false")
        return writer.build()
    }

    /**
     * Generates the ARB template: one entry per string resource with a
     * description metadata block, keys normalised to lowerCamelCase.
     */
    public fun generateArb(document: MtDocument): String {
        val strings = FlutterResources.ofKind(document, "string")
        val builder = StringBuilder()
        builder.append("{\n")
        builder.append("  \"@@locale\": \"$DEFAULT_LOCALE\"")
        val registry = DartNameRegistry()
        for (resource in strings) {
            val key = registry.claim(DartNames.identifier(resource.name))
            builder.append(",\n")
            builder.append("  \"$key\": ${jsonString(resource.value)},\n")
            builder.append("  \"@$key\": {\n")
            builder.append(
                "    \"description\": ${jsonString("Generated from the '${resource.name}' string resource")}\n",
            )
            builder.append("  }")
        }
        builder.append("\n}\n")
        return builder.toString()
    }

    /**
     * JSON string literal with the escapes JSON requires.
     */
    public fun jsonString(value: String): String {
        val builder = StringBuilder()
        builder.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> {
                    builder.append("\\\"")
                }

                '\\' -> {
                    builder.append("\\\\")
                }

                '\n' -> {
                    builder.append("\\n")
                }

                '\r' -> {
                    builder.append("\\r")
                }

                '\t' -> {
                    builder.append("\\t")
                }

                '\b' -> {
                    builder.append("\\b")
                }

                '\u000C' -> {
                    builder.append("\\f")
                }

                else -> {
                    if (ch.code < 0x20) {
                        builder.append("\\u")
                        builder.append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        builder.append(ch)
                    }
                }
            }
        }
        builder.append('"')
        return builder.toString()
    }

    /**
     * Placeholders inside a localised string, in order of appearance.
     * Strings such as `Hello {name}` declare a `name` placeholder in ARB
     * metadata; this extracts them for validation and documentation.
     */
    public fun placeholders(value: String): List<String> {
        val found = mutableListOf<String>()
        var index = 0
        while (index < value.length) {
            if (value[index] == '{') {
                val close = value.indexOf('}', index)
                if (close > index) {
                    val name = value.substring(index + 1, close).trim()
                    if (DartNames.isValidIdentifier(name) && name !in found) {
                        found += name
                    }
                    index = close
                }
            }
            index++
        }
        return found
    }

    /**
     * Reports string resources whose placeholders repeat or look malformed.
     */
    public fun validate(
        document: MtDocument,
        report: FlutterReport,
    ) {
        for (resource in FlutterResources.ofKind(document, "string")) {
            val open = resource.value.count { it == '{' }
            val close = resource.value.count { it == '}' }
            if (open != close) {
                report.warning(
                    FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                    "string resource '${resource.name}' has unbalanced placeholder braces",
                )
            }
        }
    }
}
