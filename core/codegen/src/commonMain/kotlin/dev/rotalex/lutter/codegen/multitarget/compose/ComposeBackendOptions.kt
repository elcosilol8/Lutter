package dev.rotalex.lutter.codegen.multitarget.compose

/**
 * Options for the Compose Multiplatform backend.
 *
 * Generation is additive: files land in a dedicated generated package and the
 * existing hand written Compose code of a project is never modified.
 */
public data class ComposeBackendOptions(
    val packageName: String = "dev.rotalex.lutter.generated",
    val sourceRoot: String = "src/commonMain/kotlin",
    val generateTheme: Boolean = true,
    val generateNavigation: Boolean = true,
    val generateState: Boolean = true,
    val generatePreviews: Boolean = true,
    val generateReadme: Boolean = true,
    val useMaterial3: Boolean = true,
    val useNavigationCompose: Boolean = true,
    val extractStringResources: Boolean = true,
    val adaptiveWindowClasses: Boolean = false,
    val appFunctionName: String = "LutterApp",
    val themeFunctionName: String = "LutterTheme",
    val startScreenName: String? = null,
) {
    /**
     * Options controlling the additive Compose Multiplatform backend.
     *
     * Returns a copy with normalized package and path separators.
     */
    public fun normalized(): ComposeBackendOptions =
        copy(
            packageName = packageName.trim().trim('.').ifBlank { "dev.rotalex.lutter.generated" },
            sourceRoot = sourceRoot.trim().trim('/').ifBlank { "src/commonMain/kotlin" },
            appFunctionName = appFunctionName.trim().ifBlank { "LutterApp" },
            themeFunctionName = themeFunctionName.trim().ifBlank { "LutterTheme" },
        )

    /** Directory holding every generated Kotlin file. */
    public fun packageDirectory(): String = sourceRoot.trim('/') + "/" + packageName.replace('.', '/')

    /** Package for one generated subpackage such as screens or theme. */
    public fun subPackage(name: String): String = if (name.isBlank()) packageName else packageName + "." + name

    /** File path for a generated file inside one subpackage. */
    public fun filePath(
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

    /** Validates option combinations that cannot produce coherent output. */
    public fun validationProblems(): List<String> {
        val problems = mutableListOf<String>()
        if (!packageName.split('.').all { it.matches(Regex("[A-Za-z_][A-Za-z0-9_]*")) }) {
            problems.add("packageName is not a valid Kotlin package: $packageName")
        }
        if (sourceRoot.contains("..")) problems.add("sourceRoot must not contain parent segments")
        if (!useMaterial3) problems.add("Material 2 output is not generated; Material 3 is always emitted")
        if (generateNavigation && !useNavigationCompose) {
            problems.add("navigation without Navigation Compose falls back to a when based host")
        }
        return problems
    }
}
