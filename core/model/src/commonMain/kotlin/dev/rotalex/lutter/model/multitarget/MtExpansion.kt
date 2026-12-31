package dev.rotalex.lutter.model.multitarget

/**
 * Failure while expanding component instances.
 */
public class MtExpansionException(
    message: String,
) : IllegalStateException(message)

/**
 * Component instance expansion: substitutes parameters, splices slot
 * content and detects recursive components. Backends that cannot emit
 * components natively run expansion first.
 */
public object MtExpansion {
    /**
     * Maximum nesting of component instances before giving up.
     */
    public const val MAX_DEPTH: Int = 32

    /**
     * Expands every component instance in a tree.
     */
    public fun expandTree(
        document: MtDocument,
        root: MtNode,
    ): MtNode = expandNode(document, root, emptyList())

    /**
     * Expands every screen of a document, dropping component definitions.
     */
    public fun expandDocument(document: MtDocument): MtDocument =
        document.copy(
            screens =
                document.screens.map { screen ->
                    screen.copy(root = expandTree(document, screen.root))
                },
            components = emptyList(),
        )

    private fun expandNode(
        document: MtDocument,
        node: MtNode,
        stack: List<String>,
    ): MtNode {
        if (node.kind != MtNodeKinds.COMPONENT_INSTANCE) {
            return node.copy(
                children = node.children.map { expandNode(document, it, stack) },
            )
        }
        val name = node.textProp("component")
        val component =
            document.componentByName(name)
                ?: throw MtExpansionException("Unknown component: " + name)
        if (name in stack) {
            throw MtExpansionException(
                "Recursive component: " + (stack + name).joinToString(" -> "),
            )
        }
        if (stack.size >= MAX_DEPTH) {
            throw MtExpansionException("Component nesting deeper than " + MAX_DEPTH)
        }
        val arguments = resolveArguments(component, node)
        val substituted = substitute(component.root, arguments, node.id)
        val withSlots = spliceSlots(substituted, node.children, document, stack + name)
        val expanded = expandNode(document, withSlots, stack + name)
        return expanded.copy(id = node.id, slot = node.slot)
    }

    private fun resolveArguments(
        component: MtComponent,
        instance: MtNode,
    ): Map<String, MtValue> {
        val arguments = LinkedHashMap<String, MtValue>()
        for (param in component.params) {
            val supplied = instance.prop(param.name)
            when {
                supplied != null -> arguments[param.name] = supplied

                param.default != null -> arguments[param.name] = param.default

                param.required -> throw MtExpansionException(
                    "Missing required argument " + param.name +
                        " for component " + component.name,
                )
            }
        }
        for (prop in instance.props) {
            if (prop.name != "component" && prop.name !in arguments) {
                arguments[prop.name] = prop.value
            }
        }
        return arguments
    }

    private fun substitute(
        root: MtNode,
        arguments: Map<String, MtValue>,
        instanceId: MtId,
    ): MtNode =
        MtTree.mapTopDown(root) { node ->
            node.copy(
                id = MtId(instanceId.value + "/" + node.id.value),
                props =
                    node.props.map { prop ->
                        MtProp(prop.name, substituteValue(prop.value, arguments))
                    },
            )
        }

    private fun substituteValue(
        value: MtValue,
        arguments: Map<String, MtValue>,
    ): MtValue =
        when (value) {
            is MtValue.Binding -> {
                val root = MtBindings.rootOf(value.path)
                val argument = root?.let { arguments[it] }
                when {
                    argument == null -> {
                        value
                    }

                    value.path == root -> {
                        argument
                    }

                    argument is MtValue.MapValue -> {
                        val rest = value.path.removePrefix(root + ".")
                        MtBindings.resolve(rest, argument.entries) ?: value
                    }

                    else -> {
                        value
                    }
                }
            }

            is MtValue.ListValue -> {
                MtValue.ListValue(value.items.map { substituteValue(it, arguments) })
            }

            is MtValue.MapValue -> {
                MtValue.MapValue(value.entries.mapValues { substituteValue(it.value, arguments) })
            }

            is MtValue.Text -> {
                val placeholders = MtBindings.placeholders(value.value)
                if (placeholders.isEmpty()) {
                    value
                } else {
                    MtValue.Text(MtBindings.interpolate(value.value, arguments))
                }
            }

            else -> {
                value
            }
        }

    private fun spliceSlots(
        expandedRoot: MtNode,
        slotChildren: List<MtNode>,
        document: MtDocument,
        stack: List<String>,
    ): MtNode {
        if (slotChildren.isEmpty()) return expandedRoot
        val bySlot = slotChildren.groupBy { it.slot ?: "content" }

        fun walk(node: MtNode): MtNode {
            val placeholder = node.prop("slotPlaceholder")?.display()
            if (placeholder != null) {
                val replacement = bySlot[placeholder]?.firstOrNull()
                if (replacement != null) {
                    return expandNode(document, replacement.copy(slot = node.slot), stack)
                }
            }
            val children = mutableListOf<MtNode>()
            for (child in node.children) {
                children.add(walk(child))
            }
            val content = bySlot["content"].orEmpty()
            if (node.id == expandedRoot.id &&
                content.isNotEmpty() &&
                MtKindCatalog.spec(node.kind)?.isContainer == true
            ) {
                for (child in content) {
                    children.add(expandNode(document, child.copy(slot = null), stack))
                }
            }
            return node.copy(children = children)
        }
        return walk(expandedRoot)
    }

    /**
     * Component dependency graph: component name to components it uses.
     */
    public fun dependencyGraph(document: MtDocument): Map<String, Set<String>> =
        document.components.associate { component ->
            component.name to
                MtTree
                    .preorder(component.root)
                    .filter { it.kind == MtNodeKinds.COMPONENT_INSTANCE }
                    .map { it.textProp("component") }
                    .filter { it.isNotEmpty() }
                    .toSet()
        }

    /**
     * Components involved in a dependency cycle, empty when acyclic.
     */
    public fun cyclicComponents(document: MtDocument): Set<String> {
        val graph = dependencyGraph(document)
        val cyclic = mutableSetOf<String>()
        for (start in graph.keys) {
            val visited = mutableSetOf<String>()
            val queue = ArrayDeque<String>()
            queue.addAll(graph[start].orEmpty())
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                if (current == start) {
                    cyclic.add(start)
                    break
                }
                if (visited.add(current)) queue.addAll(graph[current].orEmpty())
            }
        }
        return cyclic
    }

    /**
     * Components in dependency order, leaves first.
     */
    public fun topologicalOrder(document: MtDocument): List<String> {
        val graph = dependencyGraph(document)
        val result = mutableListOf<String>()
        val visited = mutableSetOf<String>()

        fun visit(
            name: String,
            stack: Set<String>,
        ) {
            if (name in visited || name in stack) return
            for (dependency in graph[name].orEmpty()) {
                visit(dependency, stack + name)
            }
            visited.add(name)
            result.add(name)
        }
        for (name in graph.keys) visit(name, emptySet())
        return result
    }
}

/**
 * Inherited property resolution along ancestor chains.
 */
public object MtInheritance {
    /**
     * Effective value of a prop on a node, walking up ancestors and
     * finally falling back to the catalog default.
     */
    public fun effectiveProp(
        root: MtNode,
        nodeId: MtId,
        name: String,
    ): MtValue? {
        val path = MtTree.pathTo(root, nodeId)
        if (path.isEmpty()) return null
        for (node in path.asReversed()) {
            node.prop(name)?.let { return it }
        }
        return MtPropCatalog.defaultOf(name)
    }

    /**
     * All effective inheritable props for a node.
     */
    public fun effectiveProps(
        root: MtNode,
        nodeId: MtId,
    ): Map<String, MtValue> {
        val result = LinkedHashMap<String, MtValue>()
        for (spec in MtPropCatalog.inheritableProps()) {
            effectiveProp(root, nodeId, spec.name)?.let { result[spec.name] = it }
        }
        val node = MtTree.find(root, nodeId)
        if (node != null) {
            for (prop in node.props) result[prop.name] = prop.value
        }
        return result
    }

    /**
     * Returns a tree where inheritable props are materialized on leaves.
     */
    public fun materialize(root: MtNode): MtNode {
        fun walk(
            node: MtNode,
            inherited: Map<String, MtValue>,
        ): MtNode {
            val effective = LinkedHashMap(inherited)
            for (spec in MtPropCatalog.inheritableProps()) {
                node.prop(spec.name)?.let { effective[spec.name] = it }
            }
            var props = node.props
            if (node.children.isEmpty()) {
                for ((name, value) in effective) {
                    if (!node.hasProp(name)) props = props + MtProp(name, value)
                }
            }
            return node.copy(
                props = props,
                children = node.children.map { walk(it, effective) },
            )
        }
        return walk(root, emptyMap())
    }

    /**
     * Removes props that merely repeat the inherited value.
     */
    public fun stripRedundant(root: MtNode): MtNode {
        fun walk(
            node: MtNode,
            inherited: Map<String, MtValue>,
        ): MtNode {
            val props =
                node.props.filter { prop ->
                    inherited[prop.name] != prop.value
                }
            val effective = LinkedHashMap(inherited)
            for (spec in MtPropCatalog.inheritableProps()) {
                node.prop(spec.name)?.let { effective[spec.name] = it }
            }
            return node.copy(
                props = props,
                children = node.children.map { walk(it, effective) },
            )
        }
        return walk(root, emptyMap())
    }
}
