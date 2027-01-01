package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

/**
 * Import assembly and project manifest fragments. Feature flags map to
 * the packages generated code may reference; nothing is declared that
 * the feature set does not require.
 */
public object DrnImports {
    private val versions =
        mapOf(
            "react" to "18.3.1",
            "react-native" to "0.76.0",
            "@react-native-community/slider" to "4.5.2",
            "react-native-svg" to "15.8.0",
            "react-native-safe-area-context" to "4.12.0",
            "@react-navigation/native" to "7.0.0",
            "@react-navigation/native-stack" to "7.0.0",
            "@react-navigation/bottom-tabs" to "7.0.0",
            "react-native-gesture-handler" to "2.20.0",
            "react-native-reanimated" to "3.16.0",
        )

    private val featurePackages =
        mapOf(
            "slider" to "@react-native-community/slider",
            "svg" to "react-native-svg",
            "safeArea" to "react-native-safe-area-context",
            "navigation" to "@react-navigation/native",
            "stack" to "@react-navigation/native-stack",
            "tabs" to "@react-navigation/bottom-tabs",
            "gestures" to "react-native-gesture-handler",
            "animation" to "react-native-reanimated",
        )

    /**
     * Package required by a feature, or null for unknown features.
     */
    public fun packageForFeature(feature: String): String? = featurePackages[feature]

    /**
     * Pinned version range for a known package.
     */
    public fun versionOf(packageName: String): String = versions[packageName] ?: "latest"

    /**
     * Sorted distinct dependencies for a feature set.
     */
    public fun dependenciesFor(features: Set<String>): List<String> =
        features.mapNotNull { featurePackages[it] }.distinct().sorted()

    /**
     * Features inferred from component kinds present in a document.
     */
    public fun featuresForKinds(kinds: Set<String>): Set<String> {
        val features = linkedSetOf<String>()
        if ("Slider" in kinds) features += "slider"
        if ("Image" in kinds || "Avatar" in kinds) features += "safeArea"
        if ("Tabs" in kinds || "BottomBar" in kinds) features += "tabs"
        if ("TopBar" in kinds || "Scaffold" in kinds) features += "navigation"
        if ("Dialog" in kinds) features += "gestures"
        if ("Grid" in kinds) features += "animation"
        if ("Icon" in kinds) features += "svg"
        if ("TextField" in kinds) features += "safeArea"
        return features
    }

    /**
     * Sorted import lines for a set of recorded imports, deduplicated
     * and grouped with framework imports first.
     */
    public fun importBlock(imports: Set<String>): String {
        val sorted =
            imports.filter { it.isNotBlank() }.distinct().sortedWith(
                compareBy<String> { importRank(it) }.thenBy { it },
            )
        return sorted.joinToString("\n") { it }
    }

    private fun importRank(import: String): Int =
        when {
            import.contains("flutter/material") || import.contains("from 'react'") -> 0
            import.contains("flutter/") || import.contains("react-native") -> 1
            import.startsWith("package:") || !import.startsWith(".") -> 2
            else -> 3
        }

    /**
     * Every feature name understood by this target, sorted.
     */
    public fun knownFeatures(): List<String> = featurePackages.keys.sorted()

    /**
     * Every package this target may declare, sorted.
     */
    public fun knownPackages(): List<String> = versions.keys.sorted()

    /**
     * package.json fragment declaring the packages the generated code
     * needs for the given feature set.
     */
    public fun packageJsonFragment(
        appName: String,
        features: Set<String>,
    ): String {
        val builder = StringBuilder()
        builder.appendLine("{")
        builder.appendLine("  \"name\": \"" + DrnNames.kebabCase(appName) + "\",")
        builder.appendLine("  \"version\": \"1.0.0\",")
        builder.appendLine("  \"private\": true,")
        builder.appendLine("  \"dependencies\": {")
        val deps = listOf("react", "react-native") + dependenciesFor(features)
        deps.forEachIndexed { index, name ->
            val comma = if (index == deps.lastIndex) "" else ","
            builder.appendLine("    \"" + name + "\": \"" + versionOf(name) + "\"" + comma)
        }
        builder.appendLine("  },")
        builder.appendLine("  \"devDependencies\": {")
        builder.appendLine("    \"typescript\": \"5.6.0\",")
        builder.appendLine("    \"@types/react\": \"18.3.0\"")
        builder.appendLine("  }")
        builder.appendLine("}")
        return builder.toString()
    }

    /**
     * Metro and Babel notes for the generated project fragment.
     */
    public fun metroNotes(): String =
        listOf(
            "Generated components target the new architecture by default.",
            "Keep react-native-safe-area-context at the app root.",
            "Slider imports come from @react-native-community/slider.",
        ).joinToString("\n") + "\n"
}
