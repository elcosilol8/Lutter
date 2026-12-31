package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Flutter/Dart backend for the Lutter multi-target intermediate
 * representation.
 *
 * Generation is deterministic and total: the same document and options
 * always produce byte identical files, and every document produces a
 * complete project, with problems reported as diagnostics and fidelity
 * gaps reported as declared losses instead of failures.
 *
 * The generated project contains:
 * - `pubspec.yaml` with only the dependencies the code uses
 * - `lib/main.dart` and `lib/app.dart` wiring theme, state and navigation
 * - one file per screen under `lib/screens/`
 * - one file per component under `lib/widgets/`
 * - `lib/theme/` Material theme plus design tokens
 * - `lib/state/app_state.dart` when the document has bindings
 * - `lib/navigation/` route constants and router
 * - `lib/actions/app_actions.dart` when custom actions need host code
 * - `lib/resources/` string, asset and colour constants
 * - a generated widget test and README
 */
public class FlutterBackend(
    private val options: FlutterOptions = FlutterOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.FLUTTER

    /**
     * Generates the complete Flutter project for [document].
     */
    override fun generate(document: MtDocument): MtGenerationResult {
        val report = FlutterReport()
        FlutterValidation.validate(document, options, report)
        val context = FlutterEmitContext(document, options, report)
        FlutterLosses.detect(document, options, report)
        FlutterAccessibility.audit(document, report)
        FlutterLocalization.validate(document, report)

        val files = mutableListOf<MtGeneratedFile>()
        files += MtGeneratedFile("pubspec.yaml", FlutterProject.pubspec(context))
        if (options.generateAnalysisOptions) {
            files +=
                MtGeneratedFile(
                    "analysis_options.yaml",
                    FlutterProject.analysisOptions(options),
                )
        }
        if (options.generateGitignore) {
            files += MtGeneratedFile(".gitignore", FlutterProject.gitignore())
        }
        files += MtGeneratedFile("lib/main.dart", FlutterProject.mainDart(context))
        files += MtGeneratedFile("lib/app.dart", FlutterProject.appDart(context))
        files +=
            MtGeneratedFile(
                FlutterThemeGenerator.THEME_PATH,
                FlutterThemeGenerator.generateTheme(document.theme, options, report),
            )
        files +=
            MtGeneratedFile(
                FlutterResponsive.RESPONSIVE_PATH,
                FlutterResponsive.generate(),
            )
        files +=
            MtGeneratedFile(
                FlutterThemeGenerator.TOKENS_PATH,
                FlutterThemeGenerator.generateTokens(document.theme),
            )
        FlutterStateGenerator.generate(context.statePlan, options)?.let { state ->
            files += MtGeneratedFile(FlutterStateGenerator.STATE_PATH, state)
        }
        if (options.navigationStrategy == FlutterNavigationStrategy.NAMED_ROUTES &&
            document.screens.isNotEmpty()
        ) {
            files +=
                MtGeneratedFile(
                    FlutterNavigation.ROUTES_PATH,
                    FlutterNavigation.generateRoutes(context),
                )
            files +=
                MtGeneratedFile(
                    FlutterNavigation.ROUTER_PATH,
                    FlutterNavigation.generateRouter(context),
                )
        }
        FlutterActions.generateActionsFile(document, options)?.let { actions ->
            files += MtGeneratedFile(FlutterActions.ACTIONS_PATH, actions)
        }
        if (FlutterFormValidation.documentNeedsValidators(document)) {
            files +=
                MtGeneratedFile(
                    FlutterFormValidation.VALIDATORS_PATH,
                    FlutterFormValidation.generateValidators(),
                )
        }
        FlutterResources.generateStrings(document)?.let { strings ->
            files += MtGeneratedFile(FlutterResources.STRINGS_PATH, strings)
        }
        FlutterResources.generateAssets(document)?.let { assets ->
            files += MtGeneratedFile(FlutterResources.ASSETS_PATH, assets)
        }
        FlutterResources.generateColors(document, report)?.let { colors ->
            files += MtGeneratedFile(FlutterResources.COLORS_PATH, colors)
        }
        for (component in document.components) {
            files +=
                MtGeneratedFile(
                    context.componentPath(component),
                    FlutterComponents.generate(component, context),
                )
        }
        for (screen in document.screens) {
            files +=
                MtGeneratedFile(
                    context.screenPath(screen),
                    FlutterScreens.generate(screen, context),
                )
        }
        if (FlutterLocalization.needsLocalization(document)) {
            files +=
                MtGeneratedFile(
                    FlutterLocalization.L10N_YAML_PATH,
                    FlutterLocalization.generateL10nYaml(),
                )
            files +=
                MtGeneratedFile(
                    FlutterLocalization.ARB_PATH,
                    FlutterLocalization.generateArb(document),
                )
        }
        if (options.generateTests) {
            files +=
                MtGeneratedFile(
                    "test/widget_test.dart",
                    FlutterProject.widgetTest(context),
                )
        }
        if (options.generateReadme) {
            files += MtGeneratedFile("README.md", FlutterProject.readme(context))
        }

        val sortedFiles = files.sortedBy { it.path }
        checkGeneratedSources(sortedFiles, report)
        if (options.strictLosses) {
            for (loss in report.losses()) {
                report.error(
                    FlutterDiagnosticCode.DECLARED_LOSS,
                    "strict losses: $loss",
                )
            }
        }
        return MtGenerationResult(
            target = target,
            files = sortedFiles,
            diagnostics = report.diagnostics(),
            losses = report.losses(),
        )
    }

    private fun checkGeneratedSources(
        files: List<MtGeneratedFile>,
        report: FlutterReport,
    ) {
        for (file in files) {
            if (!file.path.endsWith(".dart")) continue
            for (problem in DartSourceCheck.check(file.content, options.lineLength)) {
                report.warning(
                    FlutterDiagnosticCode.GENERATED_SOURCE_INVALID,
                    "${file.path}:${problem.line}: ${problem.message}",
                )
            }
        }
    }

    public companion object {
        /**
         * Backend with dependency free options: value notifier state and
         * inline actions, so the generated pubspec needs no packages.
         */
        public fun dependencyFree(packageName: String = "lutter_app"): FlutterBackend =
            FlutterBackend(FlutterOptions.dependencyFree(packageName))

        /**
         * Backend with minimal options for single screen exports.
         */
        public fun minimal(packageName: String = "lutter_app"): FlutterBackend =
            FlutterBackend(FlutterOptions.minimal(packageName))
    }
}
