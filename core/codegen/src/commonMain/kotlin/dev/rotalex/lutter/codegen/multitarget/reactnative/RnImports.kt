package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Import analysis for generated React Native files.
 *
 * A tree walk collects the react-native primitives, React hooks and
 * third-party packages a file actually uses, so generated imports never
 * carry unused symbols and package.json lists exact dependencies.
 */
internal object RnImports {
    /** react-native primitives a node kind renders with. */
    fun primitivesFor(kind: String): Set<String> =
        when (kind) {
            "Column" -> setOf("View")
            "Row" -> setOf("View")
            "Box" -> setOf("View")
            "Text" -> setOf("Text")
            "Button" -> setOf("Pressable", "Text")
            "Image" -> setOf("Image")
            "Icon" -> emptySet()
            "TextField" -> setOf("TextInput", "View", "Text")
            "Switch" -> setOf("Switch", "View", "Text")
            "Checkbox" -> setOf("Pressable", "View", "Text")
            "Slider" -> emptySet()
            "Card" -> setOf("View", "Pressable")
            "List" -> setOf("View", "FlatList")
            "ListItem" -> setOf("Pressable", "View", "Text")
            "TopBar" -> setOf("View", "Text", "Pressable")
            "BottomBar" -> setOf("View", "Pressable", "Text")
            "Tabs" -> setOf("View", "Pressable", "Text")
            "Chip" -> setOf("Pressable", "Text")
            "Fab" -> setOf("Pressable", "Text")
            "Dialog" -> setOf("Modal", "View", "Text", "Pressable")
            "Spacer" -> setOf("View")
            "Divider" -> setOf("View")
            "Progress" -> setOf("View", "ActivityIndicator")
            "Avatar" -> setOf("View", "Text", "Image")
            "Badge" -> setOf("View", "Text")
            "Scaffold" -> setOf("View", "SafeAreaView")
            "Scroll" -> setOf("ScrollView")
            "Grid" -> setOf("View")
            "ComponentInstance" -> emptySet()
            "Conditional" -> emptySet()
            "Repeat" -> setOf("Fragment")
            else -> setOf("View", "Text")
        }

    /** Third-party package a node kind needs, when any. */
    fun packageFor(node: MtNode): String? =
        when (node.kind) {
            "Slider" -> {
                "@react-native-community/slider"
            }

            "Icon" -> {
                "react-native-vector-icons"
            }

            "Fab" -> {
                if (node.prop("icon") != null) "react-native-vector-icons" else null
            }

            "TopBar", "BottomBar" -> {
                if (node.prop("icon") != null) "react-native-vector-icons" else null
            }

            else -> {
                null
            }
        }

    /** Default import name for a third-party package. */
    fun packageImportName(pkg: String): String =
        when (pkg) {
            "@react-native-community/slider" -> "Slider"
            "react-native-vector-icons" -> "Icon"
            "@react-navigation/native" -> "NavigationContainer"
            "@react-navigation/native-stack" -> "createNativeStackNavigator"
            else -> RnNames.pascal(pkg.substringAfterLast('/'))
        }

    /** Subpath imported for icon fonts. */
    fun iconImportPath(iconSet: String): String =
        when (iconSet.lowercase()) {
            "material", "materialicons" -> "react-native-vector-icons/MaterialIcons"
            "materialcommunity" -> "react-native-vector-icons/MaterialCommunityIcons"
            "ionicons" -> "react-native-vector-icons/Ionicons"
            "feather" -> "react-native-vector-icons/Feather"
            "fontawesome" -> "react-native-vector-icons/FontAwesome"
            "antdesign" -> "react-native-vector-icons/AntDesign"
            else -> "react-native-vector-icons/MaterialIcons"
        }

    /** Walks a tree collecting every node, depth first. */
    fun walk(root: MtNode): List<MtNode> {
        val result = mutableListOf<MtNode>()

        fun visit(node: MtNode) {
            result += node
            for (child in node.children) visit(child)
        }
        visit(root)
        return result
    }

    /** True when any node in the tree has the given kind. */
    fun containsKind(
        root: MtNode,
        kind: String,
    ): Boolean = walk(root).any { it.kind == kind }

    /** Component names referenced by ComponentInstance nodes. */
    fun referencedComponents(root: MtNode): List<String> =
        walk(root)
            .filter { it.kind == "ComponentInstance" }
            .map { RnValue.nodeText(it, "component", "name", "text") }
            .filter { it.isNotEmpty() }
            .map { RnNames.pascal(it) }
            .distinct()
            .sorted()

    /** Action names referenced by onClick-like props in a tree. */
    fun referencedActions(root: MtNode): List<String> {
        val actions = mutableListOf<String>()
        for (node in walk(root)) {
            for (propName in listOf("onClick", "onPress", "onClose", "onSubmit", "onLongPress")) {
                val action = RnValue.textOrNull(node.prop(propName))
                if (!action.isNullOrBlank()) actions += action.trim()
            }
        }
        return actions.distinct().sorted()
    }

    /** True when the tree binds any value, needing no extra import. */
    fun usesBindings(root: MtNode): Boolean =
        walk(root).any { node ->
            node.props.any { it.value is dev.rotalex.lutter.model.multitarget.MtValue.Binding }
        }

    /** True when the tree references any theme token. */
    fun usesTokens(root: MtNode): Boolean =
        walk(root).any { node ->
            node.props.any { it.value is dev.rotalex.lutter.model.multitarget.MtValue.TokenRef }
        }
}

/**
 * Mutable import set for one generated file.
 *
 * Symbols are grouped by module and rendered sorted, with type imports
 * kept separate so verbatimModuleSyntax projects compile cleanly.
 */
internal class RnImportSet {
    private val named: MutableMap<String, MutableSet<String>> = mutableMapOf()
    private val typeNamed: MutableMap<String, MutableSet<String>> = mutableMapOf()
    private val defaults: MutableMap<String, String> = mutableMapOf()

    /** Adds a named import. */
    fun add(
        module: String,
        symbol: String,
    ): RnImportSet {
        named.getOrPut(module) { mutableSetOf() } += symbol
        return this
    }

    /** Adds several named imports from one module. */
    fun addAll(
        module: String,
        symbols: Collection<String>,
    ): RnImportSet {
        for (symbol in symbols) add(module, symbol)
        return this
    }

    /** Adds a type-only named import. */
    fun addType(
        module: String,
        symbol: String,
    ): RnImportSet {
        typeNamed.getOrPut(module) { mutableSetOf() } += symbol
        return this
    }

    /** Adds a default import. */
    fun addDefault(
        module: String,
        localName: String,
    ): RnImportSet {
        defaults[module] = localName
        return this
    }

    /** Adds every primitive and package a tree needs. */
    fun addForTree(
        root: MtNode,
        iconSet: String,
    ): RnImportSet {
        for (node in RnImports.walk(root)) {
            addAll("react-native", RnImports.primitivesFor(node.kind))
            when (node.kind) {
                "Slider" -> addDefault("@react-native-community/slider", "Slider")
                "Icon" -> addDefault(RnImports.iconImportPath(iconSet), "Icon")
                "Repeat" -> add("react", "Fragment")
            }
            if (node.kind == "Fab" && node.prop("icon") != null) {
                addDefault(RnImports.iconImportPath(iconSet), "Icon")
            }
        }
        return this
    }

    /** True when a symbol is imported from any module. */
    fun has(symbol: String): Boolean = named.values.any { symbol in it } || defaults.values.contains(symbol)

    /** Modules imported by this file, sorted. */
    fun modules(): List<String> = (named.keys + typeNamed.keys + defaults.keys).distinct().sorted()

    /** Renders import statements, react first, then alphabetical. */
    fun render(): String {
        val lines = mutableListOf<String>()
        val orderedModules =
            modules().sortedWith(
                compareBy<String> { module ->
                    when {
                        module == "react" -> 0
                        module == "react-native" -> 1
                        module.startsWith(".") -> 3
                        else -> 2
                    }
                }.thenBy { it },
            )
        for (module in orderedModules) {
            val defaultName = defaults[module]
            val symbols = named[module]?.sorted().orEmpty()
            val types = typeNamed[module]?.sorted().orEmpty()
            if (defaultName != null && symbols.isEmpty() && types.isEmpty()) {
                lines += "import $defaultName from " + RnFormat.stringLiteral(module) + ";"
                continue
            }
            val parts = mutableListOf<String>()
            if (defaultName != null) parts += defaultName
            if (symbols.isNotEmpty()) parts += "{ " + symbols.joinToString(", ") + " }"
            if (parts.isNotEmpty()) {
                lines += "import " + parts.joinToString(", ") + " from " +
                    RnFormat.stringLiteral(module) + ";"
            }
            if (types.isNotEmpty()) {
                lines += "import type { " + types.joinToString(", ") + " } from " +
                    RnFormat.stringLiteral(module) + ";"
            }
        }
        return lines.joinToString("\n")
    }
}
