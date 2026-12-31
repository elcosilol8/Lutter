package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtNodeKinds
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Structural inventory of a document, computed once and shared by the
 * consistency report and the capability matrix.
 *
 * The inventory records what the document asks for: which node kinds appear
 * and where, which properties are used, which bindings, actions, routes and
 * theme tokens are referenced. Cross-target coverage is then measured
 * against this demand instead of against a hand written expectation list.
 */
public data class MtDocumentInventory(
    val documentName: String,
    val screenNames: List<String>,
    val routes: List<String>,
    val componentNames: List<String>,
    val resourceNames: List<String>,
    val nodeCount: Int,
    val maxDepth: Int,
    val kindCounts: Map<String, Int>,
    val kindsByScreen: Map<String, Set<String>>,
    val unknownKinds: List<String>,
    val propCounts: Map<String, Int>,
    val bindingPaths: List<String>,
    val actionNames: List<String>,
    val referencedTokens: List<String>,
    val definedTokens: List<String>,
    val undefinedTokens: List<String>,
    val unusedTokens: List<String>,
    val componentInstances: List<String>,
    val duplicateNodeIds: List<String>,
    val interactiveNodeCount: Int,
    val labelledInteractiveCount: Int,
    val textValues: List<String>,
) {
    /**
     * Distinct known kinds used by the document, in catalog order.
     */
    val usedKinds: List<String>
        get() = MtNodeKinds.all.filter { (kindCounts[it] ?: 0) > 0 }

    /**
     * Known kinds the document never uses, in catalog order.
     */
    val unusedKinds: List<String>
        get() = MtNodeKinds.all.filter { (kindCounts[it] ?: 0) == 0 }

    /**
     * Screens whose tree contains at least one node of [kind].
     */
    public fun screensUsing(kind: String): List<String> =
        screenNames.filter { kind in (kindsByScreen[it] ?: emptySet()) }

    /**
     * Occurrences of [kind] across screens and components.
     */
    public fun countOf(kind: String): Int = kindCounts[kind] ?: 0

    /**
     * Occurrences of property [name] across every node.
     */
    public fun propCount(name: String): Int = propCounts[name] ?: 0

    /**
     * Fraction of interactive nodes carrying a label or description, in
     * the range 0.0 to 1.0; defined as 1.0 when nothing is interactive.
     */
    val accessibilityLabelRatio: Double
        get() =
            if (interactiveNodeCount == 0) {
                1.0
            } else {
                labelledInteractiveCount.toDouble() / interactiveNodeCount.toDouble()
            }

    /**
     * True when the document declares at least one screen.
     */
    val hasScreens: Boolean get() = screenNames.isNotEmpty()

    /**
     * True when any node binds to state.
     */
    val hasBindings: Boolean get() = bindingPaths.isNotEmpty()

    /**
     * True when any node declares a click action.
     */
    val hasActions: Boolean get() = actionNames.isNotEmpty()

    /**
     * True when the theme defines at least one token.
     */
    val hasThemeTokens: Boolean get() = definedTokens.isNotEmpty()

    /**
     * True when the document declares reusable components.
     */
    val hasComponents: Boolean get() = componentNames.isNotEmpty()

    /**
     * True when the document declares external resources.
     */
    val hasResources: Boolean get() = resourceNames.isNotEmpty()

    /**
     * True when more than one screen declares a route.
     */
    val hasNavigation: Boolean get() = routes.size > 1

    /**
     * Deterministic one line summary of the inventory.
     */
    public fun summaryLine(): String =
        "document=" + documentName +
            " screens=" + screenNames.size +
            " components=" + componentNames.size +
            " resources=" + resourceNames.size +
            " nodes=" + nodeCount +
            " kinds=" + usedKinds.size + "/" + MtNodeKinds.all.size +
            " maxDepth=" + maxDepth
}

/**
 * Computes [MtDocumentInventory] values by walking document trees.
 */
public object MtDocumentInventories {
    private val interactiveKinds: Set<String> =
        setOf(
            MtNodeKinds.BUTTON,
            MtNodeKinds.TEXT_FIELD,
            MtNodeKinds.SWITCH,
            MtNodeKinds.CHECKBOX,
            MtNodeKinds.SLIDER,
            MtNodeKinds.CHIP,
            MtNodeKinds.FAB,
            MtNodeKinds.TABS,
            MtNodeKinds.LIST_ITEM,
        )

    /**
     * Inventories [document]; the walk is iterative so deep trees are safe.
     */
    public fun of(document: MtDocument): MtDocumentInventory {
        val kindCounts = mutableMapOf<String, Int>()
        val propCounts = mutableMapOf<String, Int>()
        val bindings = sortedSetOf<String>()
        val actions = sortedSetOf<String>()
        val tokens = sortedSetOf<String>()
        val instances = sortedSetOf<String>()
        val texts = sortedSetOf<String>()
        val idCounts = mutableMapOf<String, Int>()
        var nodeCount = 0
        var maxDepth = 0
        var interactive = 0
        var labelled = 0

        fun collectValue(value: MtValue) {
            when (value) {
                is MtValue.TokenRef -> tokens.add(value.name)
                is MtValue.Binding -> bindings.add(value.path)
                is MtValue.ListValue -> value.items.forEach { collectValue(it) }
                is MtValue.MapValue -> value.entries.values.forEach { collectValue(it) }
                else -> Unit
            }
        }

        fun walk(
            root: MtNode,
            kindsOut: MutableSet<String>?,
        ) {
            val stack = mutableListOf(root to 1)
            while (stack.isNotEmpty()) {
                val (node, depth) = stack.removeAt(stack.lastIndex)
                nodeCount++
                if (depth > maxDepth) maxDepth = depth
                kindCounts[node.kind] = (kindCounts[node.kind] ?: 0) + 1
                kindsOut?.add(node.kind)
                idCounts[node.id.value] = (idCounts[node.id.value] ?: 0) + 1
                for (prop in node.props) {
                    propCounts[prop.name] = (propCounts[prop.name] ?: 0) + 1
                    collectValue(prop.value)
                    when (prop.name) {
                        "onClick" -> {
                            (prop.value as? MtValue.Text)?.let { actions.add(it.value) }
                        }

                        "component" -> {
                            (prop.value as? MtValue.Text)?.let { instances.add(it.value) }
                        }

                        "text", "label" -> {
                            (prop.value as? MtValue.Text)?.let {
                                if (it.value.isNotBlank()) texts.add(it.value)
                            }
                        }
                    }
                }
                if (node.kind == MtNodeKinds.COMPONENT_INSTANCE) {
                    val ref = node.textProp("component").ifEmpty { node.textProp("name") }
                    if (ref.isNotEmpty()) instances.add(ref)
                }
                if (node.kind in interactiveKinds) {
                    interactive++
                    val label =
                        node
                            .textProp("label")
                            .ifEmpty { node.textProp("text") }
                            .ifEmpty { node.textProp("contentDescription") }
                            .ifEmpty { node.textProp("placeholder") }
                    if (label.isNotBlank()) labelled++
                }
                for (child in node.children.asReversed()) {
                    stack.add(child to depth + 1)
                }
            }
        }

        val kindsByScreen = linkedMapOf<String, Set<String>>()
        for (screen in document.screens) {
            val kinds = mutableSetOf<String>()
            walk(screen.root, kinds)
            kindsByScreen[screen.name] = kinds
        }
        for (component in document.components) {
            walk(component.root, null)
            for (param in component.params) {
                param.default?.let { collectValue(it) }
            }
        }
        for (tokenValue in document.theme.tokens.values) {
            collectValue(tokenValue)
        }

        val defined =
            document.theme.tokens.keys
                .sorted()
        val referenced = tokens.toList()
        return MtDocumentInventory(
            documentName = document.name,
            screenNames = document.screens.map { it.name },
            routes =
                document.screens
                    .map { it.route }
                    .filter { it.isNotBlank() }
                    .distinct(),
            componentNames = document.components.map { it.name },
            resourceNames = document.resources.map { it.name },
            nodeCount = nodeCount,
            maxDepth = maxDepth,
            kindCounts = kindCounts.toMap(),
            kindsByScreen = kindsByScreen,
            unknownKinds = kindCounts.keys.filter { !MtNodeKinds.isKnown(it) }.sorted(),
            propCounts = propCounts.toMap(),
            bindingPaths = bindings.toList(),
            actionNames = actions.toList(),
            referencedTokens = referenced,
            definedTokens = defined,
            undefinedTokens = referenced.filter { it !in defined },
            unusedTokens = defined.filter { it !in referenced },
            componentInstances = instances.toList(),
            duplicateNodeIds = idCounts.filterValues { it > 1 }.keys.sorted(),
            interactiveNodeCount = interactive,
            labelledInteractiveCount = labelled,
            textValues = texts.toList(),
        )
    }

    /**
     * Every node of [document] in deterministic pre-order, screens first and
     * components after, matching the inventory walk order.
     */
    public fun nodes(document: MtDocument): List<MtNode> {
        val out = mutableListOf<MtNode>()

        fun walk(root: MtNode) {
            val stack = mutableListOf(root)
            while (stack.isNotEmpty()) {
                val node = stack.removeAt(stack.lastIndex)
                out.add(node)
                for (child in node.children.asReversed()) stack.add(child)
            }
        }
        for (screen in document.screens) walk(screen.root)
        for (component in document.components) walk(component.root)
        return out
    }
}
