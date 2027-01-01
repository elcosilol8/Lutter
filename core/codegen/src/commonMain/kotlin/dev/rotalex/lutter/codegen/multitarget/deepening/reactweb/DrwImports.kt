package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

/**
 * Import assembly and project manifest fragments. Feature flags map to
 * the packages generated code may reference; nothing is declared that
 * the feature set does not require.
 */
public object DrwImports {
    private val versions =
        mapOf(
            "react" to "18.3.1",
            "react-dom" to "18.3.1",
            "react-router-dom" to "6.28.0",
            "clsx" to "2.1.1",
            "date-fns" to "4.1.0",
            "@tanstack/react-query" to "5.59.0",
            "zustand" to "5.0.1",
            "lucide-react" to "0.453.0",
        )

    private val featurePackages =
        mapOf(
            "routing" to "react-router-dom",
            "classes" to "clsx",
            "dates" to "date-fns",
            "query" to "@tanstack/react-query",
            "state" to "zustand",
            "icons" to "lucide-react",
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
        if ("Slider" in kinds) features += "state"
        if ("Image" in kinds || "Avatar" in kinds) features += "icons"
        if ("Tabs" in kinds || "BottomBar" in kinds) features += "routing"
        if ("TopBar" in kinds || "Scaffold" in kinds) features += "routing"
        if ("Dialog" in kinds) features += "state"
        if ("Grid" in kinds) features += "classes"
        if ("Icon" in kinds) features += "icons"
        if ("TextField" in kinds) features += "state"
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
        builder.appendLine("  \"name\": \"" + DrwNames.kebabCase(appName) + "\",")
        builder.appendLine("  \"version\": \"1.0.0\",")
        builder.appendLine("  \"private\": true,")
        builder.appendLine("  \"type\": \"module\",")
        builder.appendLine("  \"dependencies\": {")
        val deps = listOf("react", "react-dom") + dependenciesFor(features)
        deps.forEachIndexed { index, name ->
            val comma = if (index == deps.lastIndex) "" else ","
            builder.appendLine("    \"" + name + "\": \"" + versionOf(name) + "\"" + comma)
        }
        builder.appendLine("  },")
        builder.appendLine("  \"devDependencies\": {")
        builder.appendLine("    \"typescript\": \"5.6.0\",")
        builder.appendLine("    \"vite\": \"5.4.0\",")
        builder.appendLine("    \"@vitejs/plugin-react\": \"4.3.0\"")
        builder.appendLine("  }")
        builder.appendLine("}")
        return builder.toString()
    }

    /**
     * tsconfig fragment matching the generated code style.
     */
    public fun tsconfigFragment(): String =
        listOf(
            "{",
            "  \"compilerOptions\": {",
            "    \"target\": \"ES2022\",",
            "    \"module\": \"ESNext\",",
            "    \"jsx\": \"react-jsx\",",
            "    \"strict\": true,",
            "    \"moduleResolution\": \"bundler\"",
            "  }",
            "}",
        ).joinToString("\n") + "\n"
}
