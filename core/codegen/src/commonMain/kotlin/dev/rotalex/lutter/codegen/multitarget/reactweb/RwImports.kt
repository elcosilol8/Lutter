package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Import analysis for generated React web files.
 *
 * Hooks, router symbols, component references and the CSS module import
 * are collected from the node tree so files import exactly what they use.
 */
internal object RwImports {
    /** Depth-first walk of a node tree. */
    fun walk(root: MtNode): List<MtNode> {
        val result = mutableListOf<MtNode>()

        fun visit(node: MtNode) {
            result += node
            for (child in node.children) visit(child)
        }
        visit(root)
        return result
    }

    /** True when a tree contains a kind. */
    fun containsKind(
        root: MtNode,
        kind: String,
    ): Boolean = walk(root).any { it.kind == kind }

    /** Component names referenced by instances. */
    fun referencedComponents(root: MtNode): List<String> =
        walk(root)
            .filter { it.kind == "ComponentInstance" }
            .map { RwValue.nodeText(it, "component", "name", "text") }
            .filter { it.isNotEmpty() }
            .map { RwNames.pascal(it) }
            .distinct()
            .sorted()

    /** Action names referenced by click-like props. */
    fun referencedActions(root: MtNode): List<String> {
        val actions = mutableListOf<String>()
        for (node in walk(root)) {
            for (propName in listOf("onClick", "onPress", "onClose", "onSubmit")) {
                val action = RwValue.textOrNull(node.prop(propName))
                if (!action.isNullOrBlank()) actions += action.trim()
            }
        }
        return actions.distinct().sorted()
    }

    /** True when a tree navigates through route props. */
    fun usesNavigation(root: MtNode): Boolean =
        walk(root).any { node ->
            node.prop("route") != null ||
                node.prop("href") != null ||
                RwValue.textOrNull(node.prop("onClick"))?.startsWith("navigate") == true
        }

    /** True when a tree contains a dialog needing an effect. */
    fun usesDialogEffect(root: MtNode): Boolean = containsKind(root, "Dialog")

    /** True when any prop value is a token reference. */
    fun usesTokens(root: MtNode): Boolean =
        walk(root).any { node ->
            node.props.any { it.value is MtValue.TokenRef }
        }

    /** Icon names referenced by a tree. */
    fun referencedIcons(root: MtNode): List<String> =
        walk(root)
            .mapNotNull { node ->
                RwValue.textOrNull(node.prop("icon"))?.takeIf { it.isNotBlank() }
            }.distinct()
            .sorted()
}

/** Mutable import set rendered react first, then alphabetical. */
internal class RwImportSet {
    private val named: MutableMap<String, MutableSet<String>> = mutableMapOf()
    private val typeNamed: MutableMap<String, MutableSet<String>> = mutableMapOf()
    private val defaults: MutableMap<String, String> = mutableMapOf()
    private val sideEffects: MutableSet<String> = mutableSetOf()

    /** Adds a named import. */
    fun add(
        module: String,
        symbol: String,
    ): RwImportSet {
        named.getOrPut(module) { mutableSetOf() } += symbol
        return this
    }

    /** Adds several named imports. */
    fun addAll(
        module: String,
        symbols: Collection<String>,
    ): RwImportSet {
        for (symbol in symbols) add(module, symbol)
        return this
    }

    /** Adds a type-only import. */
    fun addType(
        module: String,
        symbol: String,
    ): RwImportSet {
        typeNamed.getOrPut(module) { mutableSetOf() } += symbol
        return this
    }

    /** Adds a default import. */
    fun addDefault(
        module: String,
        localName: String,
    ): RwImportSet {
        defaults[module] = localName
        return this
    }

    /** Adds a side-effect import such as a stylesheet. */
    fun addSideEffect(module: String): RwImportSet {
        sideEffects += module
        return this
    }

    /** True when a symbol is imported. */
    fun has(symbol: String): Boolean = named.values.any { symbol in it } || defaults.values.contains(symbol)

    /** Renders import statements. */
    fun render(): String {
        val lines = mutableListOf<String>()
        val modules =
            (named.keys + typeNamed.keys + defaults.keys + sideEffects)
                .distinct()
                .sortedWith(
                    compareBy<String> { module ->
                        when {
                            module == "react" -> 0
                            module == "react-router-dom" -> 1
                            module.endsWith(".css") -> 4
                            module.startsWith(".") -> 3
                            else -> 2
                        }
                    }.thenBy { it },
                )
        for (module in modules) {
            if (module in sideEffects && module !in named && module !in defaults) {
                lines += "import " + RwFormat.stringLiteral(module) + ";"
                continue
            }
            val defaultName = defaults[module]
            val symbols = named[module]?.sorted().orEmpty()
            val types = typeNamed[module]?.sorted().orEmpty()
            val parts = mutableListOf<String>()
            if (defaultName != null) parts += defaultName
            if (symbols.isNotEmpty()) parts += "{ " + symbols.joinToString(", ") + " }"
            if (parts.isNotEmpty()) {
                lines += "import " + parts.joinToString(", ") + " from " +
                    RwFormat.stringLiteral(module) + ";"
            }
            if (types.isNotEmpty()) {
                lines += "import type { " + types.joinToString(", ") + " } from " +
                    RwFormat.stringLiteral(module) + ";"
            }
        }
        return lines.joinToString("\n")
    }
}
