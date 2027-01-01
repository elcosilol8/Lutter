package dev.rotalex.lutter.codegen.multitarget.flutter

/**
 * Import computation for generated Dart files.
 *
 * Imports are derived from the emitted code itself: a file imports the
 * state holder only when it references `AppState`, the actions interface
 * only when it calls `appActions`, and so on. Deriving imports from the
 * final text keeps them correct no matter which emitter produced a
 * reference, and avoids unused import warnings in the generated project.
 */
public object FlutterImports {
    /**
     * One import rule: when [marker] appears in generated code, [import]
     * is required. Relative imports are computed from the importing file
     * location by the caller through [relativeImport].
     */
    public data class Rule(
        val marker: String,
        val targetPath: String,
    )

    /**
     * Rules for project internal files, keyed by the symbol that proves
     * the dependency.
     */
    public val internalRules: List<Rule> =
        listOf(
            Rule("AppState", FlutterStateGenerator.STATE_PATH),
            Rule("appState", FlutterStateGenerator.STATE_PATH),
            Rule("appActions", FlutterActions.ACTIONS_PATH),
            Rule("AppActions", FlutterActions.ACTIONS_PATH),
            Rule("AppTokens", FlutterThemeGenerator.TOKENS_PATH),
            Rule("AppTheme", FlutterThemeGenerator.THEME_PATH),
            Rule("AppStrings", FlutterResources.STRINGS_PATH),
            Rule("AppAssets", FlutterResources.ASSETS_PATH),
            Rule("AppColors", FlutterResources.COLORS_PATH),
            Rule("AppRoutes", FlutterNavigation.ROUTES_PATH),
            Rule("AppRouter", FlutterNavigation.ROUTER_PATH),
            Rule("AppValidators", FlutterFormValidation.VALIDATORS_PATH),
        )

    /**
     * Computes the relative import path from [fromFile] to [toFile], both
     * project relative paths such as `lib/screens/home_screen.dart`.
     */
    public fun relativeImport(
        fromFile: String,
        toFile: String,
    ): String {
        val fromDir = fromFile.split('/').dropLast(1)
        val toParts = toFile.split('/')
        var common = 0
        while (common < fromDir.size &&
            common < toParts.size - 1 &&
            fromDir[common] == toParts[common]
        ) {
            common++
        }
        val ups = fromDir.size - common
        val rest = toParts.drop(common).joinToString("/")
        return "../".repeat(ups) + rest
    }

    /**
     * Import lines for a file at [filePath] whose body is [code].
     * [extraTargets] forces imports for files whose dependency is
     * structural rather than textual, such as the app widget importing
     * every screen for the routes table.
     */
    public fun forFile(
        filePath: String,
        code: String,
        context: FlutterEmitContext,
        extraTargets: List<String> = emptyList(),
    ): List<String> {
        val imports = LinkedHashSet<String>()
        imports += "import 'package:flutter/material.dart';"
        if (code.contains("context.watch<AppState>") ||
            code.contains("context.read<AppState>") ||
            code.contains("ChangeNotifierProvider")
        ) {
            imports += "import 'package:provider/provider.dart';"
        }
        val targets = LinkedHashSet<String>()
        for (rule in internalRules) {
            if (containsSymbol(code, rule.marker)) targets += rule.targetPath
        }
        for (component in context.document.components) {
            if (containsSymbol(code, context.componentClass(component))) {
                targets += context.componentPath(component)
            }
        }
        targets += extraTargets
        targets.remove(filePath)
        for (target in targets.sorted()) {
            imports += "import '${relativeImport(filePath, target)}';"
        }
        return imports.toList()
    }

    /**
     * Import lines for a widget body whose final file path is not known
     * yet at emission time. Screen and component generators know their path
     * before writing, so this overload takes it explicitly through
     * [filePath] and exists for symmetry with emitter code.
     */
    public fun forCode(
        code: String,
        context: FlutterEmitContext,
        scope: FlutterScope,
        filePath: String = "lib/widgets/generated.dart",
    ): List<String> = forFile(filePath, code, context)

    /**
     * True when [symbol] appears in [code] as a whole identifier, so
     * `AppState` does not match inside `MyAppStateThing`.
     */
    public fun containsSymbol(
        code: String,
        symbol: String,
    ): Boolean {
        var index = code.indexOf(symbol)
        while (index >= 0) {
            val before = if (index == 0) ' ' else code[index - 1]
            val afterIndex = index + symbol.length
            val after = if (afterIndex >= code.length) ' ' else code[afterIndex]
            if (!before.isLetterOrDigit() &&
                before != '_' &&
                !after.isLetterOrDigit() &&
                after != '_'
            ) {
                return true
            }
            index = code.indexOf(symbol, index + 1)
        }
        return false
    }

    /**
     * Sorts import lines the way `dart format` and the
     * `directives_ordering` lint expect: package imports first, then
     * relative imports, each group alphabetical.
     */
    public fun sorted(imports: List<String>): List<String> {
        val packages = imports.filter { it.contains("package:") }.sorted()
        val relatives = imports.filter { !it.contains("package:") }.sorted()
        return packages + relatives
    }
}
