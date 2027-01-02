package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * React Navigation generation: typed stack, deep linking and header
 * options derived from screens and their routes.
 *
 * Screens whose route looks like a tab destination still join the stack;
 * tab bars inside screens are generated as in-screen controls, which is
 * declared as a loss by the backend.
 */
internal object RnNavigation {
    /** Unique route names for screens, in document order. */
    fun routeNames(document: MtDocument): List<Pair<MtScreen, String>> {
        val registry = RnNameRegistry()
        return document.screens.map { screen ->
            screen to registry.claim(RnNames.routeName(screen.name, screen.route))
        }
    }

    /** Deep link path for a screen route. */
    fun linkPath(screen: MtScreen): String {
        val route = screen.route.trim().trim('/')
        if (route.isNotEmpty()) return route
        return RnNames.kebab(screen.name, "home")
    }

    /** RootStackParamList type declaration. */
    fun paramListType(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append("export type RootStackParamList = {")
        for ((screen, routeName) in routeNames(document)) {
            builder
                .append("\n  ")
                .append(routeName)
                .append(": ")
                .append(RnTypes.routeParamType(screen.route))
                .append(";")
        }
        if (document.screens.isEmpty()) {
            builder.append("\n  Home: undefined;")
        }
        builder.append("\n};")
        return builder.toString()
    }

    /** Linking configuration object literal. */
    fun linkingConfig(
        document: MtDocument,
        scheme: String,
    ): String {
        val builder = StringBuilder()
        builder.append("export const linking: LinkingOptions<RootStackParamList> = {\n")
        builder
            .append("  prefixes: [")
            .append(RnFormat.stringLiteral(scheme + "://"))
            .append("],\n")
        builder.append("  config: {\n")
        builder.append("    screens: {\n")
        for ((screen, routeName) in routeNames(document)) {
            builder
                .append("      ")
                .append(routeName)
                .append(": ")
                .append(RnFormat.stringLiteral(linkPath(screen)))
                .append(",\n")
        }
        if (document.screens.isEmpty()) {
            builder.append("      Home: 'home',\n")
        }
        builder.append("    },\n")
        builder.append("  },\n")
        builder.append("};")
        return builder.toString()
    }

    /** Header title for a screen, from its TopBar or name. */
    fun headerTitle(screen: MtScreen): String {
        for (node in RnImports.walk(screen.root)) {
            if (node.kind == "TopBar") {
                val title = RnValue.nodeText(node, "title", "text", "label")
                if (title.isNotEmpty()) return title
            }
        }
        return RnNames.humanize(screen.name).ifEmpty { screen.name }
    }

    /** True when a screen renders its own TopBar. */
    fun hasOwnTopBar(screen: MtScreen): Boolean = RnImports.walk(screen.root).any { it.kind == "TopBar" }

    /** Screen options object literal for one stack screen. */
    fun screenOptions(screen: MtScreen): String {
        val entries = mutableListOf<String>()
        entries += "title: " + RnFormat.stringLiteral(headerTitle(screen))
        if (hasOwnTopBar(screen)) {
            entries += "headerShown: false"
        }
        val headerBackground = "theme.colors.surface"
        entries += "headerStyle: { backgroundColor: $headerBackground }"
        entries += "headerTintColor: theme.colors.onSurface"
        entries += "headerTitleStyle: { fontWeight: '600' }"
        entries += "contentStyle: { backgroundColor: theme.colors.background }"
        return "{ " + entries.joinToString(", ") + " }"
    }

    /** Full RootNavigator.tsx file content. */
    fun navigatorFile(
        document: MtDocument,
        options: RnOptions,
    ): String {
        val routes = routeNames(document)
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Typed stack navigator."))
        builder.append("\n\n")
        builder.append("import { NavigationContainer } from '@react-navigation/native';\n")
        builder.append("import type { LinkingOptions } from '@react-navigation/native';\n")
        builder.append(
            "import { createNativeStackNavigator } from " +
                "'@react-navigation/native-stack';\n",
        )
        builder.append(
            "import type { NativeStackScreenProps } from " +
                "'@react-navigation/native-stack';\n",
        )
        for ((screen, _) in routes) {
            val component = RnNames.screenComponent(screen.name)
            builder
                .append("import ")
                .append(component)
                .append(" from '../screens/")
                .append(component)
                .append("';\n")
        }
        if (routes.isEmpty()) {
            builder.append("import HomeScreen from '../screens/HomeScreen';\n")
        }
        builder.append("import { theme } from '../theme/theme';\n\n")
        builder.append(paramListType(document)).append("\n\n")
        builder.append(
            "export type RootScreenProps<Route extends keyof RootStackParamList> =\n" +
                "  NativeStackScreenProps<RootStackParamList, Route>;\n\n",
        )
        builder.append(linkingConfig(document, options.deepLinkScheme)).append("\n\n")
        builder.append("const Stack = createNativeStackNavigator<RootStackParamList>();\n\n")
        builder.append("export function RootNavigator() {\n")
        builder.append("  return (\n")
        builder.append("    <NavigationContainer linking={linking}>\n")
        val initial = routes.firstOrNull()?.second ?: "Home"
        builder
            .append("      <Stack.Navigator initialRouteName=")
            .append(RnFormat.escapeJsxAttribute(initial).let { "\"$it\"" })
            .append(">\n")
        if (routes.isEmpty()) {
            builder.append(
                "        <Stack.Screen name=\"Home\" component={HomeScreen} " +
                    "options={{ headerShown: false }} />\n",
            )
        }
        for ((screen, routeName) in routes) {
            val component = RnNames.screenComponent(screen.name)
            builder.append("        <Stack.Screen\n")
            builder.append("          name=\"").append(routeName).append("\"\n")
            builder.append("          component={").append(component).append("}\n")
            builder.append("          options={").append(screenOptions(screen)).append("}\n")
            builder.append("        />\n")
        }
        builder.append("      </Stack.Navigator>\n")
        builder.append("    </NavigationContainer>\n")
        builder.append("  );\n")
        builder.append("}\n\n")
        builder.append("export default RootNavigator;\n")
        return builder.toString()
    }

    /** App.tsx entry wrapping the navigator in the theme provider. */
    fun appFile(
        document: MtDocument,
        options: RnOptions,
    ): String {
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Application entry for " + document.name + "."))
        builder.append("\n\n")
        builder.append("import { StatusBar } from 'react-native';\n")
        builder.append("import RootNavigator from './navigation/RootNavigator';\n")
        builder.append("import { ThemeProvider, theme } from './theme/theme';\n\n")
        builder.append("export default function App() {\n")
        builder.append("  return (\n")
        builder.append("    <ThemeProvider>\n")
        builder.append("      <StatusBar\n")
        builder.append("        barStyle={theme.dark ? 'light-content' : 'dark-content'}\n")
        builder.append("        backgroundColor={theme.colors.background}\n")
        builder.append("      />\n")
        builder.append("      <RootNavigator />\n")
        builder.append("    </ThemeProvider>\n")
        builder.append("  );\n")
        builder.append("}\n")
        return builder.toString()
    }

    /** Placeholder screen used when a document has no screens. */
    fun placeholderScreen(document: MtDocument): String {
        val title = RnNames.humanize(document.name).ifEmpty { "Home" }
        return RnFormat.fileHeader("Placeholder screen.") + "\n\n" +
            """
            |import { StyleSheet, Text, View } from 'react-native';
            |
            |import { theme } from '../theme/theme';
            |
            |export default function HomeScreen() {
            |  return (
            |    <View style={styles.container}>
            |      <Text style={styles.title}>__TITLE__</Text>
            |      <Text style={styles.body}>Add a screen in Lutter to replace this placeholder.</Text>
            |    </View>
            |  );
            |}
            |
            |const styles = StyleSheet.create({
            |  container: {
            |    flex: 1,
            |    alignItems: 'center',
            |    justifyContent: 'center',
            |    padding: 24,
            |    backgroundColor: theme.colors.background,
            |  },
            |  title: {
            |    fontSize: 24,
            |    fontWeight: '600',
            |    color: theme.colors.onSurface,
            |  },
            |  body: {
            |    marginTop: 8,
            |    fontSize: 14,
            |    color: theme.colors.onSurfaceVariant,
            |    textAlign: 'center',
            |  },
            |});
            """.trimMargin().replace("__TITLE__", RnFormat.escapeJsxText(title)) + "\n"
    }

    /** Navigation helper types re-exported for screen authors. */
    fun navigationTypesFile(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Navigation helper types."))
        builder.append("\n\n")
        builder.append(
            "import type { NativeStackNavigationProp } from " +
                "'@react-navigation/native-stack';\n",
        )
        builder.append("import type { RootStackParamList } from './RootNavigator';\n\n")
        builder.append("export type RootNavigationProp =\n")
        builder.append("  NativeStackNavigationProp<RootStackParamList>;\n\n")
        for ((screen, routeName) in routeNames(document)) {
            builder.append("export type ").append(routeName).append("NavigationProp =\n")
            builder
                .append("  NativeStackNavigationProp<RootStackParamList, '")
                .append(routeName)
                .append("'>;\n")
        }
        return builder.toString()
    }
}
