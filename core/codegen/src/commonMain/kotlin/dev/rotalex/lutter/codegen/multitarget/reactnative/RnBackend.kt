package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Options for the React Native backend.
 *
 * Defaults target a bare React Native TypeScript project with React
 * Navigation native stack and Material vector icons.
 */
public data class RnOptions(
    val appName: String = "LutterApp",
    val deepLinkScheme: String = "lutter",
    val iconSet: String = "material",
    val includePackageJson: Boolean = true,
    val includeReadme: Boolean = true,
    val includeGeneratedTests: Boolean = true,
    val includeStories: Boolean = true,
    val reactNativeVersion: String = "0.76.0",
    val reactVersion: String = "18.3.1",
)

/**
 * React Native TypeScript backend for Lutter multi-target documents.
 *
 * Generates an App entry, a typed stack navigator with deep linking, a
 * theme module, one file per screen and component, and project metadata
 * listing the exact native dependencies the generated code needs.
 */
public class ReactNativeBackend(
    private val options: RnOptions = RnOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.REACT_NATIVE

    /** Generates the full React Native project file set. */
    override fun generate(document: MtDocument): MtGenerationResult {
        val diagnostics = RnLosses.validate(document).toMutableList()
        val losses = RnLosses.documentLosses(document).toMutableList()
        val files = mutableListOf<MtGeneratedFile>()

        fun collect(ctx: RnContext) {
            diagnostics += ctx.diagnostics
            for (loss in ctx.losses) {
                if (loss !in losses) losses += loss
            }
        }
        files += MtGeneratedFile("App.tsx", RnNavigation.appFile(document, options))
        files += MtGeneratedFile("theme/theme.ts", RnTheme.themeFile(document.theme))
        files +=
            MtGeneratedFile(
                "navigation/RootNavigator.tsx",
                RnNavigation.navigatorFile(document, options),
            )
        files +=
            MtGeneratedFile(
                "navigation/navigationTypes.ts",
                RnNavigation.navigationTypesFile(document),
            )
        if (document.screens.isEmpty()) {
            files +=
                MtGeneratedFile(
                    "screens/HomeScreen.tsx",
                    RnNavigation.placeholderScreen(document),
                )
        }
        val screenFiles = RnNameRegistry()
        for (screen in document.screens) {
            val fileName =
                screenFiles.claim(
                    RnNames.screenComponent(screen.name),
                ) + ".tsx"
            files +=
                MtGeneratedFile(
                    "screens/$fileName",
                    RnComponent.screenFile(document, options, screen, ::collect),
                )
        }
        files +=
            MtGeneratedFile(
                "screens/index.ts",
                RnComponent.screensIndex(document),
            )
        val componentFiles = RnNameRegistry()
        for (component in document.components) {
            val fileName = componentFiles.claim(RnNames.pascal(component.name)) + ".tsx"
            files +=
                MtGeneratedFile(
                    "components/$fileName",
                    RnComponent.reusableComponentFile(document, options, component, ::collect),
                )
            if (component.params.any { it.default != null }) {
                val loss =
                    "Component ${component.name} param defaults are " +
                        "declared in its props interface but not applied at runtime."
                if (loss !in losses) losses += loss
            }
        }
        files +=
            MtGeneratedFile(
                "components/index.ts",
                RnComponent.componentsIndex(document),
            )
        if (options.includeGeneratedTests) {
            for (screen in document.screens) {
                val testName = RnNames.screenComponent(screen.name) + ".test.tsx"
                files +=
                    MtGeneratedFile(
                        "__tests__/$testName",
                        RnGeneratedTests.screenTest(document, screen),
                    )
            }
            for (component in document.components) {
                val testName = RnNames.pascal(component.name) + ".test.tsx"
                files +=
                    MtGeneratedFile(
                        "__tests__/$testName",
                        RnGeneratedTests.componentTest(component),
                    )
            }
            files += MtGeneratedFile("jest.config.js", RnGeneratedTests.jestConfig())
            files +=
                MtGeneratedFile(
                    "jest.setup.js",
                    RnGeneratedTests.jestSetup(document),
                )
        }
        if (options.includeStories) {
            for (screen in document.screens) {
                val storyName = RnNames.screenComponent(screen.name) + ".stories.tsx"
                files +=
                    MtGeneratedFile(
                        "stories/$storyName",
                        RnStories.screenStory(screen),
                    )
            }
            for (component in document.components) {
                val storyName = RnNames.pascal(component.name) + ".stories.tsx"
                files +=
                    MtGeneratedFile(
                        "stories/$storyName",
                        RnStories.componentStory(component),
                    )
            }
            files +=
                MtGeneratedFile(
                    ".storybook/main.js",
                    RnStories.storybookMain(document),
                )
            files +=
                MtGeneratedFile(
                    ".storybook/preview.tsx",
                    RnStories.storybookPreview(),
                )
        }
        if (options.includePackageJson) {
            files += MtGeneratedFile("package.json", packageJson(document))
            files += MtGeneratedFile("tsconfig.json", tsConfig())
            files += MtGeneratedFile("babel.config.js", babelConfig())
            files += MtGeneratedFile("metro.config.js", metroConfig())
            files += MtGeneratedFile("index.js", indexJs(document))
            files += MtGeneratedFile("app.json", appJson(document))
        }
        val finalLosses = losses.distinct().sorted()
        if (options.includeReadme) {
            files += MtGeneratedFile("README.md", readme(document, finalLosses))
            files +=
                MtGeneratedFile(
                    "ACCESSIBILITY.md",
                    RnAccessibilityAudit.report(document),
                )
        }
        return MtGenerationResult(
            target = target,
            files = files.sortedBy { it.path },
            diagnostics = diagnostics.distinct(),
            losses = finalLosses,
        )
    }

    /** Third-party dependencies the generated code imports. */
    public fun dependencies(document: MtDocument): Map<String, String> {
        val deps =
            linkedMapOf(
                "react" to options.reactVersion,
                "react-native" to options.reactNativeVersion,
                "@react-navigation/native" to "^6.1.17",
                "@react-navigation/native-stack" to "^6.9.26",
                "react-native-safe-area-context" to "^4.10.1",
                "react-native-screens" to "^3.31.1",
            )
        val roots =
            document.screens.map { it.root } +
                document.components.map { it.root }
        val kinds = roots.flatMap { RnImports.walk(it) }.map { it.kind }.toSet()
        if ("Slider" in kinds) {
            deps["@react-native-community/slider"] = "^4.5.2"
        }
        if ("Icon" in kinds || "Fab" in kinds) {
            deps["react-native-vector-icons"] = "^10.1.0"
        }
        return deps
    }

    /** package.json content with scripts and dependencies. */
    public fun packageJson(document: MtDocument): String {
        val deps = dependencies(document)
        val depEntries =
            deps.entries.sortedBy { it.key }.map {
                it.key to RnFormat.jsonString(it.value)
            }
        val devDeps =
            listOf(
                "@babel/core" to "^7.24.0",
                "@react-native/babel-preset" to "^0.76.0",
                "@react-native/metro-config" to "^0.76.0",
                "@storybook/addon-ondevice-actions" to "^7.6.17",
                "@storybook/addon-ondevice-controls" to "^7.6.17",
                "@storybook/react-native" to "^7.6.17",
                "@testing-library/react-native" to "^12.5.1",
                "@types/jest" to "^29.5.12",
                "@types/react" to "^18.2.6",
                "jest" to "^29.7.0",
                "typescript" to "^5.0.4",
            ).map { it.first to RnFormat.jsonString(it.second) }
        val scripts =
            listOf(
                "android" to RnFormat.jsonString("react-native run-android"),
                "ios" to RnFormat.jsonString("react-native run-ios"),
                "start" to RnFormat.jsonString("react-native start"),
                "typecheck" to RnFormat.jsonString("tsc --noEmit"),
                "test" to RnFormat.jsonString("jest"),
            )
        val entries =
            listOf(
                "name" to RnFormat.jsonString(RnNames.kebab(options.appName, "lutter-app")),
                "version" to RnFormat.jsonString("0.0.1"),
                "private" to "true",
                "scripts" to RnFormat.jsonObject(scripts, 1),
                "dependencies" to RnFormat.jsonObject(depEntries, 1),
                "devDependencies" to RnFormat.jsonObject(devDeps, 1),
                "engines" to
                    RnFormat.jsonObject(
                        listOf("node" to RnFormat.jsonString(">=18")),
                        1,
                    ),
            )
        return RnFormat.jsonObject(entries, 0) + "\n"
    }

    /** tsconfig.json content for a React Native TypeScript project. */
    public fun tsConfig(): String {
        val compiler =
            listOf(
                "target" to RnFormat.jsonString("ESNext"),
                "module" to RnFormat.jsonString("ESNext"),
                "jsx" to RnFormat.jsonString("react-native"),
                "strict" to "true",
                "moduleResolution" to RnFormat.jsonString("bundler"),
                "allowImportingTsExtensions" to "true",
                "noEmit" to "true",
                "isolatedModules" to "true",
                "esModuleInterop" to "true",
                "skipLibCheck" to "true",
                "forceConsistentCasingInFileNames" to "true",
            )
        val entries =
            listOf(
                "compilerOptions" to RnFormat.jsonObject(compiler, 1),
                "include" to
                    RnFormat.jsonStringArray(
                        listOf("App.tsx", "components", "navigation", "screens", "theme"),
                        1,
                    ),
            )
        return RnFormat.jsonObject(entries, 0) + "\n"
    }

    /** babel.config.js content. */
    public fun babelConfig(): String =
        "module.exports = {\n" +
            "  presets: ['module:@react-native/babel-preset'],\n" +
            "};\n"

    /** metro.config.js content. */
    public fun metroConfig(): String =
        "const { getDefaultConfig, mergeConfig } = " +
            "require('@react-native/metro-config');\n\n" +
            "const config = {};\n\n" +
            "module.exports = mergeConfig(getDefaultConfig(__dirname), config);\n"

    /** index.js entry registering the root component. */
    public fun indexJs(document: MtDocument): String {
        val registered = RnNames.pascal(options.appName, "LutterApp")
        val builder = StringBuilder()
        builder.append("import { AppRegistry } from 'react-native';\n\n")
        builder.append("import App from './App';\n\n")
        builder.append("AppRegistry.registerComponent(")
        builder.append(RnFormat.stringLiteral(registered))
        builder.append(", () => App);\n")
        return builder.toString()
    }

    /** app.json content with the registered component name. */
    public fun appJson(document: MtDocument): String {
        val entries =
            listOf(
                "name" to RnFormat.jsonString(RnNames.pascal(options.appName, "LutterApp")),
                "displayName" to
                    RnFormat.jsonString(
                        RnNames.humanize(document.name).ifEmpty { options.appName },
                    ),
            )
        return RnFormat.jsonObject(entries, 0) + "\n"
    }

    /** README describing structure, dependencies and declared losses. */
    public fun readme(
        document: MtDocument,
        losses: List<String>,
    ): String {
        val builder = StringBuilder()
        builder.append("# ").append(RnNames.humanize(document.name).ifEmpty { document.name })
        builder.append(" (React Native)\n\n")
        builder
            .append("Generated by Lutter multi-target codegen from document `")
            .append(document.id.value)
            .append("`.\n\n")
        builder.append("## Structure\n\n")
        builder.append("- `App.tsx` entry with theme provider and status bar.\n")
        builder.append("- `navigation/RootNavigator.tsx` typed native stack with deep linking.\n")
        builder.append("- `theme/theme.ts` light and dark themes plus useTheme hook.\n")
        builder.append("- `screens/` one component per document screen.\n")
        builder.append("- `components/` one component per reusable component.\n\n")
        builder.append("## Screens\n\n")
        if (document.screens.isEmpty()) {
            builder.append("- HomeScreen (placeholder)\n")
        }
        for ((screen, routeName) in RnNavigation.routeNames(document)) {
            builder
                .append("- ")
                .append(routeName)
                .append(" deep link `")
                .append(options.deepLinkScheme)
                .append("://")
                .append(RnNavigation.linkPath(screen))
                .append("`\n")
        }
        builder.append("\n## Components\n\n")
        if (document.components.isEmpty()) builder.append("- None\n")
        for (component in document.components) {
            builder.append("- ").append(RnNames.pascal(component.name))
            if (component.params.isNotEmpty()) {
                builder
                    .append(" props: ")
                    .append(component.params.joinToString(", ") { it.name })
            }
            builder.append("\n")
        }
        builder.append("\n## Dependencies\n\n")
        for ((name, version) in dependencies(document)) {
            builder
                .append("- `")
                .append(name)
                .append("` ")
                .append(version)
                .append("\n")
        }
        if (document.resources.isNotEmpty()) {
            builder.append("\n## Resources to bundle manually\n\n")
            for (resource in document.resources) {
                builder
                    .append("- ")
                    .append(resource.kind)
                    .append(" `")
                    .append(resource.name)
                    .append("`: ")
                    .append(resource.value)
                    .append("\n")
            }
        }
        builder.append("\n## Declared losses\n\n")
        if (losses.isEmpty()) builder.append("- None\n")
        for (loss in losses) {
            builder.append("- ").append(loss).append("\n")
        }
        return builder.toString()
    }
}

/** Convenience entry point mirroring the backend class. */
public fun generateReactNative(
    document: MtDocument,
    options: RnOptions = RnOptions(),
): MtGenerationResult = ReactNativeBackend(options).generate(document)
