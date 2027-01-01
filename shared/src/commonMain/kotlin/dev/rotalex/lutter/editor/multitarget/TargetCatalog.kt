package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/** How the editor can preview a target. */
public enum class MtPreviewKind {
    /** The shared runtime renders the document directly. */
    LIVE_CANVAS,

    /** The editor emulates the target look with its own renderer. */
    EMULATED_CANVAS,

    /** A DOM tree is built and shown in an embedded web view. */
    DOM_PREVIEW,

    /** Only a static approximation is available until export. */
    STATIC_RENDER,
}

/** Static description of one generation target for editor surfaces. */
public data class MtTargetProfile(
    val target: MtTarget,
    val label: String,
    val shortLabel: String,
    val language: String,
    val fileExtension: String,
    val platforms: String,
    val previewKind: MtPreviewKind,
    val unitName: String,
    val designSystem: String,
    val minPreviewWidth: Double,
    val minPreviewHeight: Double,
    val navigationStyle: String,
    val stateStyle: String,
    val themeStyle: String,
    val supportsHotReload: Boolean,
    val exportDirectory: String,
    val entryFile: String,
) {
    /** True when the preview updates while editing without an export. */
    val hasLivePreview: Boolean
        get() =
            previewKind == MtPreviewKind.LIVE_CANVAS ||
                previewKind == MtPreviewKind.DOM_PREVIEW

    /** Smallest preview size this target should be shown at. */
    val minPreviewSize: MtSize get() = MtSize(minPreviewWidth, minPreviewHeight)

    /** One-line description for tooltips and the target picker. */
    public fun describe(): String = label + " (" + language + ") for " + platforms + ", unit: " + unitName

    /** File name for a generated screen, sanitized to the target convention. */
    public fun screenFileName(screenName: String): String {
        val base = screenName.trim().ifEmpty { "Screen" }
        return when (target) {
            MtTarget.ANDROID_XML -> {
                "screen_" +
                    base
                        .lowercase()
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .trim('_') + "." + fileExtension
            }

            MtTarget.HTML_CSS -> {
                base
                    .lowercase()
                    .replace(Regex("[^a-z0-9]+"), "-")
                    .trim('-') + "." + fileExtension
            }

            MtTarget.FLUTTER -> {
                base
                    .replace(Regex("([a-z])([A-Z])"), "$1_$2")
                    .lowercase()
                    .replace(Regex("[^a-z0-9]+"), "_") + "." + fileExtension
            }

            else -> {
                base
                    .replace(Regex("[^A-Za-z0-9]+"), "")
                    .replaceFirstChar { it.uppercase() } + "." + fileExtension
            }
        }
    }
}

/** Catalog of every target profile, in picker order. */
public object MtTargetCatalog {
    /** All profiles in display order. */
    public val profiles: List<MtTargetProfile> =
        listOf(
            MtTargetProfile(
                MtTarget.COMPOSE_MP,
                "Compose Multiplatform",
                "Compose",
                "Kotlin",
                "kt",
                "Android, iOS, Desktop, Web",
                MtPreviewKind.LIVE_CANVAS,
                "dp",
                "Material 3",
                280.0,
                400.0,
                "Navigation Compose",
                "StateFlow",
                "MaterialTheme",
                true,
                "composeApp/src/commonMain",
                "App.kt",
            ),
            MtTargetProfile(
                MtTarget.FLUTTER,
                "Flutter",
                "Flutter",
                "Dart",
                "dart",
                "Android, iOS, Web, Desktop",
                MtPreviewKind.LIVE_CANVAS,
                "logical pixel",
                "Material 3",
                280.0,
                400.0,
                "Navigator",
                "setState / Riverpod",
                "ThemeData",
                true,
                "lib",
                "main.dart",
            ),
            MtTargetProfile(
                MtTarget.REACT_NATIVE,
                "React Native",
                "React Native",
                "TypeScript",
                "tsx",
                "Android, iOS",
                MtPreviewKind.EMULATED_CANVAS,
                "dp",
                "Platform native",
                280.0,
                400.0,
                "React Navigation",
                "useState",
                "StyleSheet tokens",
                true,
                "src",
                "App.tsx",
            ),
            MtTargetProfile(
                MtTarget.REACT_WEB,
                "React Web",
                "React Web",
                "TypeScript",
                "tsx",
                "Web",
                MtPreviewKind.DOM_PREVIEW,
                "px",
                "CSS custom properties",
                320.0,
                400.0,
                "React Router",
                "useState",
                "CSS variables",
                true,
                "src",
                "App.tsx",
            ),
            MtTargetProfile(
                MtTarget.HTML_CSS,
                "HTML and CSS",
                "HTML",
                "HTML",
                "html",
                "Web",
                MtPreviewKind.DOM_PREVIEW,
                "px",
                "CSS custom properties",
                320.0,
                400.0,
                "Anchor links",
                "None",
                "CSS variables",
                false,
                "dist",
                "index.html",
            ),
            MtTargetProfile(
                MtTarget.SWIFTUI,
                "SwiftUI",
                "SwiftUI",
                "Swift",
                "swift",
                "iOS, macOS, watchOS",
                MtPreviewKind.EMULATED_CANVAS,
                "pt",
                "Human Interface",
                280.0,
                400.0,
                "NavigationStack",
                "@State",
                "Color assets",
                true,
                "Sources/App",
                "ContentView.swift",
            ),
            MtTargetProfile(
                MtTarget.ANDROID_XML,
                "Android XML",
                "Android XML",
                "XML",
                "xml",
                "Android",
                MtPreviewKind.STATIC_RENDER,
                "dp",
                "Material 3 XML",
                280.0,
                400.0,
                "Navigation Component",
                "ViewModel",
                "themes.xml",
                false,
                "res/layout",
                "activity_main.xml",
            ),
        )

    private val byTarget: Map<MtTarget, MtTargetProfile> = profiles.associateBy { it.target }

    /** Profile for [target]. Every enum entry has exactly one profile. */
    public fun profile(target: MtTarget): MtTargetProfile = byTarget.getValue(target)

    /** Display label for [target]. */
    public fun label(target: MtTarget): String = profile(target).label

    /** Short label for chips and tabs. */
    public fun shortLabel(target: MtTarget): String = profile(target).shortLabel

    /** Targets whose preview updates live while editing. */
    public fun livePreviewTargets(): List<MtTarget> = profiles.filter { it.hasLivePreview }.map { it.target }

    /** Targets grouped by preview kind, preserving picker order. */
    public fun byPreviewKind(): Map<MtPreviewKind, List<MtTarget>> = profiles.groupBy({ it.previewKind }, { it.target })

    /** Finds a target by label, short label or enum name, case-insensitive. */
    public fun find(query: String): MtTarget? {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return null
        return profiles
            .firstOrNull {
                it.label.lowercase() == q ||
                    it.shortLabel.lowercase() == q ||
                    it.target.name.lowercase() == q
            }?.target
    }

    /** Picker search: profiles whose label or platforms contain [query]. */
    public fun search(query: String): List<MtTargetProfile> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return profiles
        return profiles.filter {
            it.label.lowercase().contains(q) ||
                it.platforms.lowercase().contains(q) ||
                it.language.lowercase().contains(q)
        }
    }
}
