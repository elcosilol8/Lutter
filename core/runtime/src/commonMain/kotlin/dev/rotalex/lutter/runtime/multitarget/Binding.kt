package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Resolved node tree: the IR after state binding, expression
 * evaluation, conditional and repeat expansion and component
 * instantiation. Layout, painting and accessibility only ever see
 * resolved nodes, so every target renders the same tree.
 *
 * One node with concrete prop values. Binding and token
 * references are already resolved except tokens, which stay symbolic
 * until painting so a theme switch repaints without relayout.
 */
public data class MtResolvedNode(
    public val id: MtId,
    public val kind: String,
    public val props: Map<String, MtValue> = emptyMap(),
    public val children: List<MtResolvedNode> = emptyList(),
    public val slot: String? = null,
    public val sourceId: MtId = id,
) {
    /**
     * Raw prop value or null.
     */
    public fun prop(name: String): MtValue? = props[name]

    /**
     * True when the prop is present and not null.
     */
    public fun hasProp(name: String): Boolean {
        val value = props[name]
        return value != null && value != MtValue.Null
    }

    /**
     * Text prop with fallback.
     */
    public fun text(
        name: String,
        default: String = "",
    ): String = props[name]?.asDisplayText() ?: default

    /**
     * Numeric prop with fallback.
     */
    public fun number(
        name: String,
        default: Double = 0.0,
    ): Double = props[name]?.asDouble(default) ?: default

    /**
     * Boolean prop with fallback.
     */
    public fun bool(
        name: String,
        default: Boolean = false,
    ): Boolean = props[name]?.asBool(default) ?: default

    /**
     * Kind spec facts for this node.
     */
    public val spec: MtKindSpec get() = MtKinds.spec(kind)

    /**
     * False when visible is false; hidden nodes take no space.
     */
    public val visible: Boolean get() = bool("visible", true)

    /**
     * False when enabled is false; disabled nodes ignore input.
     */
    public val enabled: Boolean get() = bool("enabled", true)

    /**
     * Opacity clamped to zero to one.
     */
    public val opacity: Double get() = number("opacity", 1.0).coerceIn(0.0, 1.0)

    /**
     * Flex weight inside a row or column, zero when absent.
     */
    public val weight: Double get() = number("weight", 0.0).coerceAtLeast(0.0)

    /**
     * Action name for activation, empty when none.
     */
    public val onClick: String get() = text("onClick")

    /**
     * Padding insets from padding plus per-side overrides.
     *     Horizontal and vertical props sit between the two.
     */
    public fun padding(): MtInsets {
        val all = number("padding", 0.0)
        val horizontal = if (hasProp("paddingHorizontal")) number("paddingHorizontal") else all
        val vertical = if (hasProp("paddingVertical")) number("paddingVertical") else all
        return MtInsets(
            left = if (hasProp("paddingLeft")) number("paddingLeft") else horizontal,
            top = if (hasProp("paddingTop")) number("paddingTop") else vertical,
            right = if (hasProp("paddingRight")) number("paddingRight") else horizontal,
            bottom = if (hasProp("paddingBottom")) number("paddingBottom") else vertical,
        ).coerced()
    }

    /**
     * Margin insets, same override rules as padding.
     */
    public fun margin(): MtInsets {
        val all = number("margin", 0.0)
        val horizontal = if (hasProp("marginHorizontal")) number("marginHorizontal") else all
        val vertical = if (hasProp("marginVertical")) number("marginVertical") else all
        return MtInsets(
            left = if (hasProp("marginLeft")) number("marginLeft") else horizontal,
            top = if (hasProp("marginTop")) number("marginTop") else vertical,
            right = if (hasProp("marginRight")) number("marginRight") else horizontal,
            bottom = if (hasProp("marginBottom")) number("marginBottom") else vertical,
        ).coerced()
    }

    /**
     * Visible children only, in order.
     */
    public fun visibleChildren(): List<MtResolvedNode> = children.filter { it.visible }

    /**
     * First child with the given slot name.
     */
    public fun childInSlot(slotName: String): MtResolvedNode? =
        children.firstOrNull { it.slot == slotName && it.visible }

    /**
     * Children without a slot, the default content flow.
     */
    public fun unslottedChildren(): List<MtResolvedNode> = children.filter { it.slot == null && it.visible }

    /**
     * Depth-first walk including this node.
     */
    public fun walk(visit: (MtResolvedNode) -> Unit) {
        visit(this)
        for (child in children) child.walk(visit)
    }

    /**
     * All nodes in the subtree, depth-first.
     */
    public fun flatten(): List<MtResolvedNode> {
        val out = mutableListOf<MtResolvedNode>()
        walk { out += it }
        return out
    }

    /**
     * Finds a node by id in the subtree.
     */
    public fun findById(target: MtId): MtResolvedNode? {
        if (id == target) return this
        for (child in children) {
            val found = child.findById(target)
            if (found != null) return found
        }
        return null
    }

    /**
     * All nodes of one kind in the subtree.
     */
    public fun findByKind(targetKind: String): List<MtResolvedNode> = flatten().filter { it.kind == targetKind }

    /**
     * Total node count in the subtree.
     */
    public fun nodeCount(): Int = 1 + children.sumOf { it.nodeCount() }

    /**
     * Maximum depth below this node; a leaf is zero.
     */
    public fun depth(): Int = if (children.isEmpty()) 0 else 1 + children.maxOf { it.depth() }

    /**
     * Copy with one prop replaced; used by interaction state
     *     overlays such as pressed and focused.
     */
    public fun withProp(
        name: String,
        value: MtValue,
    ): MtResolvedNode = copy(props = props + (name to value))
}

/**
 * Context for expansion: state lookup, component registry,
 * diagnostics and the set of state paths read, which the runtime
 * uses for invalidation.
 */
public class MtExpansionContext(
    public val state: MtStateStore,
    public val components: Map<String, MtComponent> = emptyMap(),
    public val diagnostics: MutableList<String> = mutableListOf(),
    public val readPaths: MutableSet<String> = mutableSetOf(),
    public val maxDepth: Int = 64,
) {
    /**
     * Evaluation environment recording every path read.
     */
    public fun env(locals: Map<String, MtValue> = emptyMap()): MtEvalEnv =
        MtEvalEnv(
            lookup = { path ->
                readPaths += path
                state.get(path)
            },
            locals = locals,
            diagnostics = diagnostics,
        )

    public companion object {
        /**
         * Context over a document and a state store.
         */
        public fun of(
            document: MtDocument,
            state: MtStateStore,
        ): MtExpansionContext =
            MtExpansionContext(
                state = state,
                components = document.components.associateBy { it.name },
            )
    }
}

/**
 * Expands an IR node into resolved nodes. Most kinds yield
 * exactly one node; Conditional yields zero or its children, Repeat
 * yields one copy per item and ComponentInstance yields the expanded
 * component root. The list form is what parents consume.
 */
public object MtExpander {
    /**
     * Expands [node] under [locals] at expansion [depth].
     */
    public fun expand(
        node: MtNode,
        context: MtExpansionContext,
        locals: Map<String, MtValue> = emptyMap(),
        depth: Int = 0,
    ): List<MtResolvedNode> {
        if (depth > context.maxDepth) {
            context.diagnostics += "Expansion depth exceeded at node " + node.id.value
            return emptyList()
        }
        return when (node.kind) {
            "Conditional" -> expandConditional(node, context, locals, depth)
            "Repeat" -> expandRepeat(node, context, locals, depth)
            "ComponentInstance" -> expandComponent(node, context, locals, depth)
            else -> listOf(expandPlain(node, context, locals, depth))
        }
    }

    /**
     * Expands a screen root, wrapping multi-node results in a column.
     */
    public fun expandRoot(
        node: MtNode,
        context: MtExpansionContext,
    ): MtResolvedNode {
        val nodes = expand(node, context)
        return when (nodes.size) {
            0 -> MtResolvedNode(node.id, "Column", sourceId = node.id)
            1 -> nodes[0]
            else -> MtResolvedNode(node.id, "Column", children = nodes, sourceId = node.id)
        }
    }

    private fun expandConditional(
        node: MtNode,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
        depth: Int,
    ): List<MtResolvedNode> {
        val condition = node.prop("condition") ?: node.prop("visibleWhen") ?: MtValue.Bool(true)
        val value = resolveValue(condition, context, locals)
        val truthy =
            if (value is MtValue.Text && condition is MtValue.Text) {
                evaluateConditionText(value.value, context, locals)
            } else {
                value.isTruthy()
            }
        if (!truthy) return emptyList()
        return node.children.flatMap { expand(it, context, locals, depth + 1) }
    }

    private fun evaluateConditionText(
        text: String,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
    ): Boolean {
        val source = if (text.startsWith("=")) text.substring(1) else text
        val expr = MtExpressionParser.parseOrNull(source.trim())
        if (expr == null) {
            context.diagnostics += "Bad condition expression: " + text
            return false
        }
        context.readPaths += expr.readPaths()
        return expr.evaluate(context.env(locals)).isTruthy()
    }

    private fun expandRepeat(
        node: MtNode,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
        depth: Int,
    ): List<MtResolvedNode> {
        val itemsValue = node.prop("items")?.let { resolveValue(it, context, locals) }
        val items = (itemsValue as? MtValue.ListValue)?.items ?: emptyList()
        if (itemsValue != null && itemsValue !is MtValue.ListValue && itemsValue != MtValue.Null) {
            context.diagnostics += "Repeat items is not a list at node " + node.id.value
        }
        val itemName = node.textProp("itemName", "item").ifEmpty { "item" }
        val indexName = node.textProp("indexName", "index").ifEmpty { "index" }
        val limit = (node.prop("limit") as? MtValue.Number)?.value?.toInt()
        val selected = if (limit != null) items.take(limit.coerceAtLeast(0)) else items
        val out = mutableListOf<MtResolvedNode>()
        selected.forEachIndexed { index, item ->
            val childLocals =
                locals +
                    mapOf(
                        itemName to item,
                        indexName to MtValue.Number(index.toDouble()),
                    )
            for (child in node.children) {
                for (expanded in expand(child, context, childLocals, depth + 1)) {
                    out += suffixIds(expanded, "#" + index)
                }
            }
        }
        return out
    }

    private fun suffixIds(
        node: MtResolvedNode,
        suffix: String,
    ): MtResolvedNode =
        node.copy(
            id = MtId(node.id.value + suffix),
            children = node.children.map { suffixIds(it, suffix) },
        )

    private fun expandComponent(
        node: MtNode,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
        depth: Int,
    ): List<MtResolvedNode> {
        val name = node.textProp("component")
        val component = context.components[name]
        if (component == null) {
            context.diagnostics += "Unknown component: " + name
            return listOf(
                MtResolvedNode(
                    id = node.id,
                    kind = "Text",
                    props = mapOf("text" to MtValue.Text("Missing component: " + name)),
                    slot = node.slot,
                    sourceId = node.id,
                ),
            )
        }
        val paramLocals = locals.toMutableMap()
        for (param in component.params) {
            val passed = node.prop(param.name)
            val defaultValue = param.default
            when {
                passed != null -> {
                    paramLocals[param.name] = resolveValue(passed, context, locals)
                }

                defaultValue != null -> {
                    paramLocals[param.name] = defaultValue
                }

                param.required -> {
                    context.diagnostics += "Missing required param " + param.name +
                        " for component " + name
                    paramLocals[param.name] = MtValue.Null
                }
            }
        }
        for (prop in node.props) {
            if (prop.name != "component" && prop.name !in paramLocals) {
                paramLocals[prop.name] = resolveValue(prop.value, context, locals)
            }
        }
        val expanded = expand(component.root, context, paramLocals, depth + 1)
        return expanded.map { root ->
            root.copy(
                id = node.id,
                slot = node.slot ?: root.slot,
                props = root.props + overlayProps(node, context, locals),
                sourceId = node.id,
            )
        }
    }

    private fun overlayProps(
        node: MtNode,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
    ): Map<String, MtValue> {
        val overlayNames =
            setOf(
                "visible",
                "enabled",
                "opacity",
                "margin",
                "weight",
                "alignment",
                "onClick",
                "contentDescription",
            )
        return node.props
            .filter { it.name in overlayNames }
            .associate { it.name to resolveValue(it.value, context, locals) }
    }

    private fun expandPlain(
        node: MtNode,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
        depth: Int,
    ): MtResolvedNode {
        val props = LinkedHashMap<String, MtValue>()
        for (prop in node.props) {
            props[prop.name] = resolvePropValue(prop.name, prop.value, context, locals)
        }
        applyWhenProps(node, props, context, locals)
        val children = node.children.flatMap { expand(it, context, locals, depth + 1) }
        return MtResolvedNode(
            id = node.id,
            kind = node.kind,
            props = props,
            children = children,
            slot = node.slot,
            sourceId = node.id,
        )
    }

    private fun applyWhenProps(
        node: MtNode,
        props: MutableMap<String, MtValue>,
        context: MtExpansionContext,
        locals: Map<String, MtValue>,
    ) {
        val visibleWhen = node.prop("visibleWhen")
        if (visibleWhen is MtValue.Text) {
            props["visible"] = MtValue.Bool(evaluateConditionText(visibleWhen.value, context, locals))
        }
        val enabledWhen = node.prop("enabledWhen")
        if (enabledWhen is MtValue.Text) {
            props["enabled"] = MtValue.Bool(evaluateConditionText(enabledWhen.value, context, locals))
        }
        val checkedWhen = node.prop("checkedWhen")
        if (checkedWhen is MtValue.Text) {
            props["checked"] = MtValue.Bool(evaluateConditionText(checkedWhen.value, context, locals))
        }
    }

    /**
     * Resolves one prop value. Text props keep dynamic text
     *     evaluated; action and route props stay literal so handlers can
     *     parse them later.
     */
    public fun resolvePropValue(
        name: String,
        value: MtValue,
        context: MtExpansionContext,
        locals: Map<String, MtValue> = emptyMap(),
    ): MtValue {
        if (value is MtValue.Text && name !in LITERAL_TEXT_PROPS && mtTextIsDynamic(value.value)) {
            val env = context.env(locals)
            if (value.value.startsWith("=")) {
                val expr = MtExpressionParser.parseOrNull(value.value.substring(1).trim())
                if (expr != null) {
                    context.readPaths += expr.readPaths()
                    return expr.evaluate(env)
                }
                context.diagnostics += "Bad expression in prop " + name + ": " + value.value
                return MtValue.Text("")
            }
            return MtValue.Text(interpolateMtText(value.value, env))
        }
        return resolveValue(value, context, locals)
    }

    private val LITERAL_TEXT_PROPS: Set<String> =
        setOf(
            "onClick",
            "onChange",
            "onSubmit",
            "route",
            "src",
            "icon",
            "condition",
            "visibleWhen",
            "enabledWhen",
            "checkedWhen",
            "component",
            "itemName",
            "indexName",
        )

    /**
     * Resolves bindings and nested containers. Token refs
     *     pass through for the theme resolver; bindings read state and
     *     record the path.
     */
    public fun resolveValue(
        value: MtValue,
        context: MtExpansionContext,
        locals: Map<String, MtValue> = emptyMap(),
    ): MtValue =
        when (value) {
            is MtValue.Binding -> {
                context.readPaths += value.path
                context.env(locals).resolve(value.path)
            }

            is MtValue.ListValue -> {
                MtValue.ListValue(value.items.map { resolveValue(it, context, locals) })
            }

            is MtValue.MapValue -> {
                MtValue.MapValue(
                    value.entries.mapValues { resolveValue(it.value, context, locals) },
                )
            }

            is MtValue.Text -> {
                if (value.value.startsWith("=")) {
                    val expr = MtExpressionParser.parseOrNull(value.value.substring(1).trim())
                    if (expr == null) {
                        context.diagnostics += "Bad expression value: " + value.value
                        MtValue.Null
                    } else {
                        context.readPaths += expr.readPaths()
                        expr.evaluate(context.env(locals))
                    }
                } else {
                    value
                }
            }

            else -> {
                value
            }
        }
}

/**
 * Two-way binding helper: reads a value from state and writes
 * edits back, with an optional transform in each direction.
 */
public class MtTwoWayBinding(
    public val path: String,
    private val state: MtStateStore,
    private val readTransform: (MtValue) -> MtValue = { it },
    private val writeTransform: (MtValue) -> MtValue = { it },
) {
    /**
     * Current bound value after the read transform.
     */
    public fun read(): MtValue = readTransform(state.get(path))

    /**
     * Writes an edited value back through the write transform.
     */
    public fun write(
        value: MtValue,
        origin: String = "binding",
    ) {
        state.set(path, writeTransform(value), origin)
    }

    /**
     * Text view of the bound value for text fields.
     */
    public fun readText(): String = read().asDisplayText()

    /**
     * Writes text, parsing numbers when the stored value is numeric.
     */
    public fun writeText(
        text: String,
        origin: String = "binding",
    ) {
        val current = state.get(path)
        val parsed =
            if (current is MtValue.Number) {
                text.trim().toDoubleOrNull()?.let { MtValue.Number(it) } ?: return
            } else {
                MtValue.Text(text)
            }
        write(parsed, origin)
    }
}
