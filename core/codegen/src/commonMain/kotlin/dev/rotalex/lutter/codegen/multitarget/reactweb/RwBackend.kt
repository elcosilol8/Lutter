package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Options for the React web backend.
 *
 * Defaults target a Vite React TypeScript project with React Router,
 * CSS modules and a light/dark custom-property theme.
 */
public data class RwOptions(
    val appName: String = "lutter-app",
    val language: String = "en",
    val includePackageJson: Boolean = true,
    val includeReadme: Boolean = true,
    val includeGeneratedTests: Boolean = true,
    val includeStories: Boolean = true,
    val reactVersion: String = "^18.3.1",
    val routerVersion: String = "^6.23.1",
)

/**
 * React web TypeScript backend for Lutter multi-target documents.
 *
 * Generates semantic TSX screens and components with scoped CSS
 * modules, a custom-property theme, React Router routes, an index
 * document and Vite project metadata.
 */
public class ReactWebBackend(
    private val options: RwOptions = RwOptions(),
) : MtBackend {
    override val target: MtTarget = MtTarget.REACT_WEB

    /** Generates the full React web project file set. */
    override fun generate(document: MtDocument): MtGenerationResult {
        val diagnostics = RwLosses.validate(document).toMutableList()
        val losses = RwLosses.documentLosses(document).toMutableList()
        val files = mutableListOf<MtGeneratedFile>()

        fun collect(ctx: RwContext) {
            diagnostics += ctx.diagnostics
            for (loss in ctx.losses) {
                if (loss !in losses) losses += loss
            }
        }
        files += MtGeneratedFile("index.html", RwNavigation.indexHtml(document, options))
        files += MtGeneratedFile("src/main.tsx", RwNavigation.mainFile())
        files += MtGeneratedFile("src/App.tsx", RwNavigation.appFile(document))
        files += MtGeneratedFile("src/routes.tsx", RwNavigation.routesFile(document))
        files +=
            MtGeneratedFile(
                "src/theme/theme.css",
                RwTheme.themeCss(document.theme) + "\n" + RwNavigation.skipLinkCss(),
            )
        files +=
            MtGeneratedFile(
                "src/css-modules.d.ts",
                RwComponent.cssModuleDeclaration(),
            )
        if (document.screens.isEmpty()) {
            val placeholder = RwNavigation.placeholderScreen(document)
            files += MtGeneratedFile("src/screens/HomeScreen.tsx", placeholder.first)
            files +=
                MtGeneratedFile(
                    "src/screens/HomeScreen.module.css",
                    placeholder.second,
                )
        }
        val screenFiles = RwNameRegistry()
        for (screen in document.screens) {
            val base = screenFiles.claim(RwNames.screenComponent(screen.name))
            val generated =
                RwComponent.screenFiles(
                    document,
                    options,
                    screen,
                    ::collect,
                )
            files += MtGeneratedFile("src/screens/$base.tsx", generated.first)
            files += MtGeneratedFile("src/screens/$base.module.css", generated.second)
        }
        files +=
            MtGeneratedFile(
                "src/screens/index.ts",
                RwComponent.screensIndex(document),
            )
        val componentFiles = RwNameRegistry()
        for (component in document.components) {
            val base = componentFiles.claim(RwNames.pascal(component.name))
            val generated =
                RwComponent.reusableComponentFiles(
                    document,
                    options,
                    component,
                    ::collect,
                )
            files += MtGeneratedFile("src/components/$base.tsx", generated.first)
            files +=
                MtGeneratedFile(
                    "src/components/$base.module.css",
                    generated.second,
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
                "src/components/index.ts",
                RwComponent.componentsIndex(document),
            )
        if (options.includeGeneratedTests) {
            for (screen in document.screens) {
                val testName = RwNames.screenComponent(screen.name) + ".test.tsx"
                files +=
                    MtGeneratedFile(
                        "src/screens/__tests__/$testName",
                        RwGeneratedTests.screenTest(screen),
                    )
            }
            for (component in document.components) {
                val testName = RwNames.pascal(component.name) + ".test.tsx"
                files +=
                    MtGeneratedFile(
                        "src/components/__tests__/$testName",
                        RwGeneratedTests.componentTest(component),
                    )
            }
            files +=
                MtGeneratedFile(
                    "src/test/setup.ts",
                    RwGeneratedTests.vitestSetup(),
                )
        }
        if (options.includeStories) {
            for (screen in document.screens) {
                val storyName = RwNames.screenComponent(screen.name) + ".stories.tsx"
                files +=
                    MtGeneratedFile(
                        "src/stories/$storyName",
                        RwStories.screenStory(screen),
                    )
            }
            for (component in document.components) {
                val storyName = RwNames.pascal(component.name) + ".stories.tsx"
                files +=
                    MtGeneratedFile(
                        "src/stories/$storyName",
                        RwStories.componentStory(component),
                    )
            }
            files +=
                MtGeneratedFile(
                    ".storybook/main.ts",
                    RwStories.storybookMain(),
                )
            files +=
                MtGeneratedFile(
                    ".storybook/preview.tsx",
                    RwStories.storybookPreview(),
                )
        }
        if (options.includePackageJson) {
            files += MtGeneratedFile("package.json", packageJson(document))
            files += MtGeneratedFile("tsconfig.json", tsConfig())
            files += MtGeneratedFile("vite.config.ts", viteConfig())
        }
        val finalLosses = losses.distinct().sorted()
        if (options.includeReadme) {
            files += MtGeneratedFile("README.md", readme(document, finalLosses))
            files +=
                MtGeneratedFile(
                    "ACCESSIBILITY.md",
                    RwAccessibilityAudit.report(document),
                )
        }
        return MtGenerationResult(
            target = target,
            files = files.sortedBy { it.path },
            diagnostics = diagnostics.distinct(),
            losses = finalLosses,
        )
    }

    /** Runtime dependencies of the generated app. */
    public fun dependencies(): Map<String, String> =
        linkedMapOf(
            "react" to options.reactVersion,
            "react-dom" to options.reactVersion,
            "react-router-dom" to options.routerVersion,
        )

    /** package.json content. */
    public fun packageJson(document: MtDocument): String {
        val deps =
            dependencies().entries.sortedBy { it.key }.map {
                it.key to RwFormat.jsonString(it.value)
            }
        val devDeps =
            listOf(
                "@types/react" to "^18.3.3",
                "@types/react-dom" to "^18.3.0",
                "@storybook/addon-a11y" to "^8.2.9",
                "@storybook/addon-essentials" to "^8.2.9",
                "@storybook/react" to "^8.2.9",
                "@storybook/react-vite" to "^8.2.9",
                "@testing-library/jest-dom" to "^6.4.6",
                "@testing-library/react" to "^16.0.0",
                "@testing-library/user-event" to "^14.5.2",
                "@vitejs/plugin-react" to "^4.3.1",
                "jsdom" to "^24.1.0",
                "typescript" to "^5.5.3",
                "vite" to "^5.3.4",
                "vitest" to "^2.0.3",
            ).map { it.first to RwFormat.jsonString(it.second) }
        val scripts =
            listOf(
                "dev" to RwFormat.jsonString("vite"),
                "build" to RwFormat.jsonString("tsc --noEmit && vite build"),
                "preview" to RwFormat.jsonString("vite preview"),
                "typecheck" to RwFormat.jsonString("tsc --noEmit"),
                "test" to RwFormat.jsonString("vitest run"),
            )
        val entries =
            listOf(
                "name" to RwFormat.jsonString(RwNames.kebab(options.appName, "lutter-app")),
                "private" to "true",
                "version" to RwFormat.jsonString("0.0.1"),
                "type" to RwFormat.jsonString("module"),
                "scripts" to RwFormat.jsonObject(scripts, 1),
                "dependencies" to RwFormat.jsonObject(deps, 1),
                "devDependencies" to RwFormat.jsonObject(devDeps, 1),
            )
        return RwFormat.jsonObject(entries, 0) + "\n"
    }

    /** tsconfig.json content. */
    public fun tsConfig(): String {
        val compiler =
            listOf(
                "target" to RwFormat.jsonString("ES2022"),
                "useDefineForClassFields" to "true",
                "lib" to
                    RwFormat.jsonStringArray(
                        listOf("ES2022", "DOM", "DOM.Iterable"),
                        2,
                    ),
                "module" to RwFormat.jsonString("ESNext"),
                "skipLibCheck" to "true",
                "moduleResolution" to RwFormat.jsonString("bundler"),
                "allowImportingTsExtensions" to "true",
                "resolveJsonModule" to "true",
                "isolatedModules" to "true",
                "noEmit" to "true",
                "jsx" to RwFormat.jsonString("react-jsx"),
                "strict" to "true",
                "noUnusedLocals" to "true",
                "noUnusedParameters" to "true",
                "noFallthroughCasesInSwitch" to "true",
                "forceConsistentCasingInFileNames" to "true",
            )
        val entries =
            listOf(
                "compilerOptions" to RwFormat.jsonObject(compiler, 1),
                "include" to RwFormat.jsonStringArray(listOf("src", "vite.config.ts"), 1),
            )
        return RwFormat.jsonObject(entries, 0) + "\n"
    }

    /** vite.config.ts content. */
    public fun viteConfig(): String =
        RwFormat.fileHeader("Vite configuration.") + "\n\n" +
            """
            |import react from '@vitejs/plugin-react';
            |import { defineConfig } from 'vitest/config';
            |
            |export default defineConfig({
            |  plugins: [react()],
            |  test: {
            |    environment: 'jsdom',
            |    globals: true,
            |    setupFiles: ['./src/test/setup.ts'],
            |  },
            |});
            """.trimMargin() + "\n"

    /** README with routes, components, dependencies and losses. */
    public fun readme(
        document: MtDocument,
        losses: List<String>,
    ): String {
        val builder = StringBuilder()
        builder
            .append("# ")
            .append(RwNames.humanize(document.name).ifEmpty { document.name })
            .append(" (React web)\n\n")
        builder
            .append("Generated by Lutter multi-target codegen from document `")
            .append(document.id.value)
            .append("`.\n\n")
        builder.append("## Run\n\n")
        builder.append("Install dependencies, then start the Vite dev server ")
        builder.append("with the `dev` script. Build with the `build` script.\n\n")
        builder.append("## Structure\n\n")
        builder.append("- `index.html` document with theme bootstrap.\n")
        builder.append("- `src/App.tsx` shell with skip link and router.\n")
        builder.append("- `src/routes.tsx` React Router route table.\n")
        builder.append("- `src/theme/theme.css` custom-property theme, light and dark.\n")
        builder.append("- `src/screens/` TSX plus CSS module per screen.\n")
        builder.append("- `src/components/` TSX plus CSS module per component.\n\n")
        builder.append("## Routes\n\n")
        if (document.screens.isEmpty()) builder.append("- `/` placeholder\n")
        for ((screen, path) in RwNavigation.routePaths(document)) {
            builder
                .append("- `")
                .append(RwNavigation.routerPattern(path))
                .append("` ")
                .append(RwNavigation.screenTitle(document, screen))
                .append("\n")
        }
        builder.append("\n## Components\n\n")
        if (document.components.isEmpty()) builder.append("- None\n")
        for (component in document.components) {
            builder.append("- ").append(RwNames.pascal(component.name))
            if (component.params.isNotEmpty()) {
                builder
                    .append(" props: ")
                    .append(component.params.joinToString(", ") { it.name })
            }
            builder.append("\n")
        }
        builder.append("\n## Accessibility\n\n")
        builder.append("- Semantic landmarks: header, main, nav, article, dialog.\n")
        builder.append("- Labels are associated with form controls by id.\n")
        builder.append("- Focus-visible outlines and a skip link are included.\n")
        builder.append("- Reduced-motion preferences disable transitions.\n")
        builder.append("- Dark theme follows data-theme or prefers-color-scheme.\n")
        builder.append("\n## Dependencies\n\n")
        for ((name, version) in dependencies()) {
            builder
                .append("- `")
                .append(name)
                .append("` ")
                .append(version)
                .append("\n")
        }
        if (document.resources.isNotEmpty()) {
            builder.append("\n## Resources to place under public/\n\n")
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
        for (loss in losses) builder.append("- ").append(loss).append("\n")
        return builder.toString()
    }
}

/** Convenience entry point mirroring the backend class. */
public fun generateReactWeb(
    document: MtDocument,
    options: RwOptions = RwOptions(),
): MtGenerationResult = ReactWebBackend(options).generate(document)
