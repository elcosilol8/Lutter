/**
 * Options controlling the Android Views XML backend.
 */
package dev.rotalex.lutter.codegen.multitarget.androidxml

/** Host strategy for generated Android screens. */
public enum class AndroidHostType {
    SINGLE_ACTIVITY_FRAGMENTS,
    ACTIVITY_PER_SCREEN,
    LAYOUTS_ONLY,
}

/**
 * Options for the Android Views XML backend.
 *
 * Layouts use Material Components views, values resources for theme tokens,
 * and generated Kotlin binding classes instead of relying on view binding
 * code generation inside the target project.
 */
public data class AndroidXmlBackendOptions(
    val packageName: String = "dev.rotalex.lutter.generated",
    val resourceRoot: String = "src/main/res",
    val sourceRoot: String = "src/main/java",
    val hostType: AndroidHostType = AndroidHostType.SINGLE_ACTIVITY_FRAGMENTS,
    val generateBinding: Boolean = true,
    val generateState: Boolean = true,
    val generateNavigation: Boolean = true,
    val generateTheme: Boolean = true,
    val generateReadme: Boolean = true,
    val useMaterialComponents: Boolean = true,
    val extractStrings: Boolean = true,
    val generateIconPlaceholders: Boolean = true,
    val minSdk: Int = 24,
    val themeName: String = "Theme.Lutter",
    val startScreenName: String? = null,
) {
    /** Returns a copy with normalized package and paths. */
    public fun normalized(): AndroidXmlBackendOptions =
        copy(
            packageName = packageName.trim().trim('.').ifBlank { "dev.rotalex.lutter.generated" },
            resourceRoot = resourceRoot.trim().trim('/').ifBlank { "src/main/res" },
            sourceRoot = sourceRoot.trim().trim('/').ifBlank { "src/main/java" },
            themeName = themeName.trim().ifBlank { "Theme.Lutter" },
            minSdk = minSdk.coerceIn(21, 35),
        )

    /** Directory holding generated Kotlin sources. */
    public fun packageDirectory(): String = sourceRoot.trim('/') + "/" + packageName.replace('.', '/')

    /** Package for one generated subpackage. */
    public fun subPackage(name: String): String = if (name.isBlank()) packageName else packageName + "." + name

    /** File path for a generated Kotlin file inside one subpackage. */
    public fun kotlinFilePath(
        subPackage: String,
        fileName: String,
    ): String {
        val directory = packageDirectory()
        return if (subPackage.isBlank()) {
            directory + "/" + fileName
        } else {
            directory + "/" + subPackage.replace('.', '/') + "/" + fileName
        }
    }

    /** File path for a generated resource file. */
    public fun resourcePath(
        directory: String,
        fileName: String,
    ): String = resourceRoot.trim('/') + "/" + directory + "/" + fileName

    /** Validates option combinations that cannot produce coherent output. */
    public fun validationProblems(): List<String> {
        val problems = mutableListOf<String>()
        if (!packageName.split('.').all { it.matches(Regex("[A-Za-z_][A-Za-z0-9_]*")) }) {
            problems.add("packageName is not a valid Kotlin package: $packageName")
        }
        if (resourceRoot.contains("..") || sourceRoot.contains("..")) {
            problems.add("resourceRoot and sourceRoot must not contain parent segments")
        }
        if (!useMaterialComponents) {
            problems.add("Framework views are not generated; Material Components views are always emitted")
        }
        if (generateNavigation && hostType == AndroidHostType.LAYOUTS_ONLY) {
            problems.add("navigation graph is generated without host classes in layouts only mode")
        }
        return problems
    }
}
