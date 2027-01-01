package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/** Static description of one generation target. */
public data class MtTargetInfo(
    /** Target enum value. */
    val target: MtTarget,
    /** Stable kebab-case identifier used on the command line. */
    val id: String,
    /** Display name. */
    val displayName: String,
    /** Primary output language. */
    val language: String,
    /** File extensions the backend typically emits. */
    val extensions: List<String>,
    /** Alternative names accepted on the command line. */
    val aliases: List<String>,
    /** One line description. */
    val description: String,
    /** Notable capabilities. */
    val capabilities: List<String>,
    /** Known limitations to warn about. */
    val limitations: List<String>,
) {
    /** JSON form of this target description. */
    public fun toJson(registered: Boolean): CliJson =
        cliJsonObj(
            "target" to target.name.toCliJson(),
            "id" to id.toCliJson(),
            "name" to displayName.toCliJson(),
            "language" to language.toCliJson(),
            "extensions" to cliJsonStrings(extensions),
            "aliases" to cliJsonStrings(aliases),
            "description" to description.toCliJson(),
            "capabilities" to cliJsonStrings(capabilities),
            "limitations" to cliJsonStrings(limitations),
            "backendRegistered" to registered.toCliJson(),
        )
}

/** Catalog of every target the CLI knows about, independent of backends. */
public object MtTargets {
    /** Description of the Compose Multiplatform target. */
    public val COMPOSE_MP: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.COMPOSE_MP,
            id = "compose-mp",
            displayName = "Compose Multiplatform",
            language = "Kotlin",
            extensions = listOf("kt", "kts"),
            aliases = listOf("compose", "kmp", "cmp"),
            description = "Shared Compose UI for Android, desktop and iOS.",
            capabilities = listOf("state-hoisting", "material3", "preview"),
            limitations = listOf("ios-specific-gestures"),
        )

    /** Description of the Flutter target. */
    public val FLUTTER: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.FLUTTER,
            id = "flutter",
            displayName = "Flutter",
            language = "Dart",
            extensions = listOf("dart"),
            aliases = listOf("dart"),
            description = "Flutter widget tree with Material widgets.",
            capabilities = listOf("material", "cupertino", "hot-reload"),
            limitations = listOf("platform-channels"),
        )

    /** Description of the React Native target. */
    public val REACT_NATIVE: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.REACT_NATIVE,
            id = "react-native",
            displayName = "React Native",
            language = "TypeScript",
            extensions = listOf("tsx", "ts"),
            aliases = listOf("rn", "reactnative"),
            description = "React Native components with StyleSheet.",
            capabilities = listOf("hooks", "navigation", "flatlist"),
            limitations = listOf("native-modules"),
        )

    /** Description of the React Web target. */
    public val REACT_WEB: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.REACT_WEB,
            id = "react-web",
            displayName = "React Web",
            language = "TypeScript",
            extensions = listOf("tsx", "ts", "css"),
            aliases = listOf("react", "web"),
            description = "React DOM components with CSS modules.",
            capabilities = listOf("dom", "css", "aria"),
            limitations = listOf("server-components"),
        )

    /** Description of the HTML and CSS target. */
    public val HTML_CSS: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.HTML_CSS,
            id = "html-css",
            displayName = "HTML and CSS",
            language = "HTML",
            extensions = listOf("html", "css"),
            aliases = listOf("html", "css"),
            description = "Static semantic HTML with a stylesheet.",
            capabilities = listOf("semantic", "responsive", "print"),
            limitations = listOf("interactivity"),
        )

    /** Description of the SwiftUI target. */
    public val SWIFTUI: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.SWIFTUI,
            id = "swiftui",
            displayName = "SwiftUI",
            language = "Swift",
            extensions = listOf("swift"),
            aliases = listOf("swift"),
            description = "SwiftUI views for Apple platforms.",
            capabilities = listOf("previews", "dynamic-type", "dark-mode"),
            limitations = listOf("uikit-interop"),
        )

    /** Description of the Android XML target. */
    public val ANDROID_XML: MtTargetInfo =
        MtTargetInfo(
            target = MtTarget.ANDROID_XML,
            id = "android-xml",
            displayName = "Android XML",
            language = "XML",
            extensions = listOf("xml"),
            aliases = listOf("android", "xml"),
            description = "Android view layouts and resources.",
            capabilities = listOf("resources", "themes", "data-binding"),
            limitations = listOf("compose-interop"),
        )

    /** Every target description in enum order. */
    public val all: List<MtTargetInfo> =
        listOf(
            COMPOSE_MP,
            FLUTTER,
            REACT_NATIVE,
            REACT_WEB,
            HTML_CSS,
            SWIFTUI,
            ANDROID_XML,
        )

    /** Description for a target enum value. */
    public fun infoOf(target: MtTarget): MtTargetInfo = all.first { it.target == target }

    /** Stable identifier for a target enum value. */
    public fun idOf(target: MtTarget): String = infoOf(target).id

    /** Every stable target identifier. */
    public fun allIds(): List<String> = all.map { it.id }

    /** Parses an id, alias or enum name case-insensitively, or null. */
    public fun parseOrNull(text: String): MtTarget? {
        val normalized =
            text
                .trim()
                .lowercase()
                .replace("_", "-")
                .replace(" ", "-")
        if (normalized.isEmpty()) return null
        for (info in all) {
            if (normalized == info.id) return info.target
            if (normalized in info.aliases) return info.target
            if (normalized ==
                info.target.name
                    .lowercase()
                    .replace("_", "-")
            ) {
                return info.target
            }
        }
        return null
    }

    /** Parses a target name or fails with a usage error and a suggestion. */
    public fun parse(text: String): MtTarget =
        parseOrNull(text) ?: throw CliUsageException(
            "Unknown target '$text'",
            CliArgParser
                .closest(text.lowercase(), allIds() + all.flatMap { it.aliases })
                ?.let { "Did you mean '$it'? Known targets: ${allIds().joinToString(", ")}" }
                ?: "Known targets: ${allIds().joinToString(", ")}",
        )

    /** Parses a comma separated target list, rejecting duplicates. */
    public fun parseList(text: String): List<MtTarget> {
        val targets =
            text
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { parse(it) }
        if (targets.isEmpty()) throw CliUsageException("No target given")
        if (targets.distinct().size != targets.size) {
            throw CliUsageException("Duplicate target in list '$text'")
        }
        return targets
    }
}
