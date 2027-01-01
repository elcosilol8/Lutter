package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * React Router generation: route table, app shell with skip link,
 * entry point and index document with theme bootstrapping.
 */
internal object RwNavigation {
    /** Unique route paths for screens in document order. */
    fun routePaths(document: MtDocument): List<Pair<MtScreen, String>> {
        val seen = mutableSetOf<String>()
        return document.screens.map { screen ->
            var path = RwNames.routePath(screen.name, screen.route)
            if (!seen.add(path)) {
                var suffix = 2
                while (!seen.add(path + "-" + suffix)) suffix++
                path = path + "-" + suffix
            }
            screen to path
        }
    }

    /** React Router path pattern with parameter syntax preserved. */
    fun routerPattern(path: String): String =
        path.split('/').joinToString("/") { segment ->
            when {
                segment.startsWith("{") && segment.endsWith("}") -> {
                    ":" + RwNames.identifier(segment.trim('{', '}'))
                }

                else -> {
                    segment
                }
            }
        }

    /** Document title for a screen. */
    fun screenTitle(
        document: MtDocument,
        screen: MtScreen,
    ): String {
        for (node in RwImports.walk(screen.root)) {
            if (node.kind == "TopBar") {
                val title = RwValue.nodeText(node, "title", "text", "label")
                if (title.isNotEmpty()) return title
            }
        }
        val app = RwNames.humanize(document.name).ifEmpty { document.name }
        val name = RwNames.humanize(screen.name).ifEmpty { screen.name }
        return if (name == app) app else name + " | " + app
    }

    /** routes.tsx with the route table and not-found route. */
    fun routesFile(document: MtDocument): String {
        val routes = routePaths(document)
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader("Route table."))
        builder.append("\n\n")
        builder.append("import { Navigate, Route, Routes } from 'react-router-dom';\n")
        for ((screen, _) in routes) {
            val component = RwNames.screenComponent(screen.name)
            builder
                .append("import ")
                .append(component)
                .append(" from './screens/")
                .append(component)
                .append("';\n")
        }
        if (routes.isEmpty()) {
            builder.append("import HomeScreen from './screens/HomeScreen';\n")
        }
        builder.append("\n")
        builder.append("export interface RouteInfo {\n")
        builder.append("  path: string;\n")
        builder.append("  title: string;\n")
        builder.append("}\n\n")
        builder.append("export const routeInfos: ReadonlyArray<RouteInfo> = [\n")
        for ((screen, path) in routes) {
            builder
                .append("  { path: ")
                .append(RwFormat.stringLiteral(routerPattern(path)))
                .append(", title: ")
                .append(RwFormat.stringLiteral(screenTitle(document, screen)))
                .append(" },\n")
        }
        if (routes.isEmpty()) {
            builder
                .append("  { path: '/', title: ")
                .append(RwFormat.stringLiteral(RwNames.humanize(document.name)))
                .append(" },\n")
        }
        builder.append("];\n\n")
        builder.append("export function AppRoutes() {\n")
        builder.append("  return (\n")
        builder.append("    <Routes>\n")
        if (routes.isEmpty()) {
            builder.append("      <Route path=\"/\" element={<HomeScreen />} />\n")
        }
        routes.forEachIndexed { index, entry ->
            val screen = entry.first
            val path = entry.second
            val component = RwNames.screenComponent(screen.name)
            if (index == 0 && routerPattern(path) != "/") {
                builder
                    .append("      <Route path=\"/\" element={<Navigate to=")
                    .append(RwFormat.stringLiteral(routerPattern(path)))
                    .append(" replace />} />\n")
            }
            builder
                .append("      <Route path=")
                .append("\"" + RwFormat.escapeJsxAttribute(routerPattern(path)) + "\"")
                .append(" element={<")
                .append(component)
                .append(" />} />\n")
        }
        val fallback = routes.firstOrNull()?.second?.let { routerPattern(it) } ?: "/"
        builder
            .append("      <Route path=\"*\" element={<Navigate to=")
            .append(RwFormat.stringLiteral(fallback))
            .append(" replace />} />\n")
        builder.append("    </Routes>\n")
        builder.append("  );\n")
        builder.append("}\n")
        return builder.toString()
    }

    /** App.tsx shell with skip link and router. */
    fun appFile(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader("Application shell for " + document.name + "."))
        builder.append("\n\n")
        builder.append("import { BrowserRouter } from 'react-router-dom';\n\n")
        builder.append("import { AppRoutes } from './routes';\n")
        builder.append("import './theme/theme.css';\n\n")
        builder.append("export default function App() {\n")
        builder.append("  return (\n")
        builder.append("    <BrowserRouter>\n")
        builder.append("      <a href=\"#main-content\" className=\"skip-link\">\n")
        builder.append("        Skip to main content\n")
        builder.append("      </a>\n")
        builder.append("      <div id=\"main-content\">\n")
        builder.append("        <AppRoutes />\n")
        builder.append("      </div>\n")
        builder.append("    </BrowserRouter>\n")
        builder.append("  );\n")
        builder.append("}\n")
        return builder.toString()
    }

    /** main.tsx entry point. */
    fun mainFile(): String =
        RwFormat.fileHeader("React entry point.") + "\n\n" +
            """
            |import { StrictMode } from 'react';
            |import { createRoot } from 'react-dom/client';
            |
            |import App from './App';
            |
            |const container = document.getElementById('root');
            |if (!container) {
            |  throw new Error('Missing #root element in index.html');
            |}
            |
            |createRoot(container).render(
            |  <StrictMode>
            |    <App />
            |  </StrictMode>,
            |);
            """.trimMargin() + "\n"

    /** index.html with theme bootstrap before first paint. */
    fun indexHtml(
        document: MtDocument,
        options: RwOptions,
    ): String {
        val title =
            RwFormat.escapeHtml(
                RwNames.humanize(document.name).ifEmpty { document.name },
            )
        val lang = RwFormat.escapeJsxAttribute(options.language)
        return """
            |<!doctype html>
            |<html lang="__LANG__">
            |  <head>
            |    <meta charset="UTF-8" />
            |    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
            |    <meta name="color-scheme" content="light dark" />
            |    <title>__TITLE__</title>
            |    <script>
            |      try {
            |        var stored = localStorage.getItem('lutter-theme');
            |        if (stored === 'dark' || stored === 'light') {
            |          document.documentElement.dataset.theme = stored;
            |        }
            |      } catch (error) {
            |        void error;
            |      }
            |    </script>
            |  </head>
            |  <body>
            |    <div id="root"></div>
            |    <script type="module" src="/src/main.tsx"></script>
            |  </body>
            |</html>
            """.trimMargin()
            .replace("__LANG__", lang)
            .replace("__TITLE__", title) + "\n"
    }

    /** Placeholder screen for documents without screens. */
    fun placeholderScreen(document: MtDocument): Pair<String, String> {
        val title = RwNames.humanize(document.name).ifEmpty { "Home" }
        val tsx =
            RwFormat.fileHeader("Placeholder screen.") + "\n\n" +
                """
            |import styles from './HomeScreen.module.css';
            |
            |export default function HomeScreen() {
            |  return (
            |    <main className={styles['container']}>
            |      <h1 className={styles['title']}>__TITLE__</h1>
            |      <p className={styles['body']}>
            |        Add a screen in Lutter to replace this placeholder.
            |      </p>
            |    </main>
            |  );
            |}
                """.trimMargin().replace("__TITLE__", RwFormat.escapeJsxText(title)) + "\n"
        val css =
            RwFormat.cssHeader("Placeholder screen styles.") + "\n\n" +
                """
            |.container {
            |  flex: 1 1 auto;
            |  display: flex;
            |  flex-direction: column;
            |  align-items: center;
            |  justify-content: center;
            |  padding: 24px;
            |  background-color: var(--background);
            |  color: var(--on-background);
            |  text-align: center;
            |}
            |
            |.title {
            |  font-size: 24px;
            |  font-weight: 600;
            |  margin: 0;
            |}
            |
            |.body {
            |  margin: 8px 0 0;
            |  font-size: 14px;
            |  color: var(--on-surface-variant);
            |}
                """.trimMargin() + "\n"
        return tsx to css
    }

    /** Skip link styles appended to the theme stylesheet. */
    fun skipLinkCss(): String =
        """
            |.skip-link {
            |  position: absolute;
            |  left: 16px;
            |  top: -48px;
            |  z-index: 100;
            |  padding: 8px 16px;
            |  border-radius: 0 0 8px 8px;
            |  background-color: var(--primary);
            |  color: var(--on-primary);
            |  transition: top 160ms ease;
            |}
            |
            |.skip-link:focus-visible {
            |  top: 0;
            |}
        """.trimMargin() + "\n"
}
