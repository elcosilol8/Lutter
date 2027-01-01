package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Why a node can never contribute pixels or behavior.
 */
public enum class DeepDeadReason {
    INVISIBLE,
    CONDITION_ALWAYS_FALSE,
    EMPTY_CONTAINER,
    EMPTY_TEXT,
    DISABLED_LEAF,
    ZERO_SIZE,
    UNREACHABLE_BRANCH,
    DUPLICATE_ID_SHADOWED,
    ;

    /**
     * Human readable explanation of the reason.
     */
    public val explanation: String
        get() =
            when (this) {
                INVISIBLE -> "visible is statically false"
                CONDITION_ALWAYS_FALSE -> "condition is statically false"
                EMPTY_CONTAINER -> "container has no children and paints nothing"
                EMPTY_TEXT -> "text is empty and no binding supplies it"
                DISABLED_LEAF -> "leaf is disabled and carries no information"
                ZERO_SIZE -> "width and height are both statically zero"
                UNREACHABLE_BRANCH -> "ancestor is dead, so this branch never renders"
                DUPLICATE_ID_SHADOWED -> "an earlier sibling reuses this identifier"
            }
}

/**
 * One dead node occurrence with the reason it is dead.
 */
public data class DeepDeadNode(
    val entry: DeepNodeEntry,
    val reason: DeepDeadReason,
    val subtreeNodes: Int,
) {
    /**
     * Finding form of this dead node.
     */
    public fun toFinding(): DeepFinding =
        DeepFinding(
            ruleId = "dead-node-" + reason.name.lowercase().replace('_', '-'),
            category = DeepCategory.DEAD_CODE,
            severity = if (subtreeNodes > 3) DeepSeverity.WARNING else DeepSeverity.INFO,
            message = entry.node.kind + " node is dead: " + reason.explanation,
            nodeId = entry.node.id,
            screenId = entry.screenId,
            componentId = entry.componentId,
            path = entry.path,
            evidence =
                mapOf(
                    "reason" to reason.name,
                    "subtreeNodes" to subtreeNodes.toString(),
                ),
            remediation =
                "Remove the node, or make its visibility dynamic if it is " +
                    "meant to appear under some state.",
            score = (subtreeNodes * 8).coerceAtMost(90).toDouble(),
        )
}

/**
 * Static dead-node detection over indexed trees.
 *
 * Only statically provable deadness is reported: a node hidden by a binding
 * is alive, a node hidden by a literal false is dead. Children of a dead
 * node are reported once as an unreachable branch at the dead root rather
 * than once per descendant, keeping reports actionable.
 */
public object DeepDeadNodes {
    /**
     * Dead roots in the document: dead nodes whose parent is not dead.
     */
    public fun deadRoots(index: DeepIrIndex): List<DeepDeadNode> {
        val result = mutableListOf<DeepDeadNode>()
        val deadOwnerPaths = mutableSetOf<String>()
        for (entry in index.entries) {
            val ownerPath = entry.ownerKey + "|" + entry.idPath
            val ancestorDead = deadOwnerPaths.any { ownerPath.startsWith(it + "/") }
            if (ancestorDead) continue
            val reason = deadReason(entry.node) ?: continue
            deadOwnerPaths.add(ownerPath)
            result.add(DeepDeadNode(entry, reason, index.subtreeSize(entry)))
        }
        return result
    }

    /**
     * Every node inside a dead subtree, including dead roots themselves.
     */
    public fun allDeadEntries(index: DeepIrIndex): List<DeepNodeEntry> {
        val roots = deadRoots(index)
        val result = mutableListOf<DeepNodeEntry>()
        for (dead in roots) {
            result.add(dead.entry)
            result.addAll(index.descendantsOf(dead.entry))
        }
        return result
    }

    /**
     * Reason [node] alone is dead, ignoring ancestors, or null when alive.
     */
    public fun deadReason(node: MtNode): DeepDeadReason? {
        val profile = DeepKindProfiles.profile(node.kind)
        if (node.prop("visible") == MtValue.Bool(false)) {
            return DeepDeadReason.INVISIBLE
        }
        if (node.kind == "Conditional") {
            val condition = node.prop("condition")
            if (condition == MtValue.Bool(false)) {
                return DeepDeadReason.CONDITION_ALWAYS_FALSE
            }
            if (condition is MtValue.Text && condition.value.trim() == "false") {
                return DeepDeadReason.CONDITION_ALWAYS_FALSE
            }
        }
        if (node.kind == "Text") {
            val text = node.prop("text")
            val emptyLiteral =
                text == null ||
                    (text is MtValue.Text && text.value.isEmpty())
            if (emptyLiteral && node.children.isEmpty()) {
                return DeepDeadReason.EMPTY_TEXT
            }
        }
        val width = node.prop("width")
        val height = node.prop("height")
        if (width is MtValue.Number &&
            height is MtValue.Number &&
            width.value == 0.0 &&
            height.value == 0.0
        ) {
            return DeepDeadReason.ZERO_SIZE
        }
        if (profile.isContainer &&
            node.children.isEmpty() &&
            !profile.paintsBackground &&
            node.prop("background") == null &&
            node.kind != "Spacer" &&
            node.kind != "Divider"
        ) {
            return DeepDeadReason.EMPTY_CONTAINER
        }
        if (profile.isLeaf &&
            profile.isInteractive &&
            node.prop("enabled") == MtValue.Bool(false) &&
            node.textProp("label").isEmpty() &&
            node.textProp("text").isEmpty() &&
            node.textProp("contentDescription").isEmpty()
        ) {
            return DeepDeadReason.DISABLED_LEAF
        }
        return null
    }

    /**
     * True when [node] or any ancestor in [index] is statically dead.
     */
    public fun isEffectivelyDead(
        index: DeepIrIndex,
        entry: DeepNodeEntry,
    ): Boolean {
        if (deadReason(entry.node) != null) return true
        return index.ancestorsOf(entry).any { deadReason(it.node) != null }
    }

    /**
     * Fraction of document nodes that are dead, zero to one.
     */
    public fun deadRatio(index: DeepIrIndex): Double {
        if (index.nodeCount == 0) return 0.0
        return allDeadEntries(index).size.toDouble() / index.nodeCount.toDouble()
    }

    /**
     * Document copy with every dead root removed from screens and components.
     *
     * A dead screen root is replaced by an empty box so the screen itself
     * survives; removing screens is a reachability decision, not pruning.
     */
    public fun prune(document: MtDocument): MtDocument {
        fun pruneTree(root: MtNode): MtNode {
            if (deadReason(root) != null) {
                return MtNode(root.id, "Box")
            }
            val kept = root.children.filter { deadReason(it) == null }
            return root.copy(children = kept.map { pruneTree(it) })
        }
        return document.copy(
            screens = document.screens.map { it.copy(root = pruneTree(it.root)) },
            components = document.components.map { it.copy(root = pruneTree(it.root)) },
        )
    }

    /**
     * Findings for every dead root in the document.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val dead = deadRoots(index)
        return DeepReport(
            findings = dead.map { it.toFinding() },
            analyzedNodes = index.nodeCount,
            analyzedScreens = index.document.screens.size,
        )
    }
}

/**
 * Navigation reachability between screens.
 *
 * Edges come from route targets inside a screen, expanded through the
 * components that screen instantiates, because a bottom bar component is
 * how most documents actually navigate.
 */
public object DeepReachability {
    /**
     * Directed navigation edges: screen identifier to reachable screen ids.
     */
    public fun navigationGraph(document: MtDocument): Map<MtId, Set<MtId>> {
        val routeToScreen =
            document.screens
                .filter { it.route.isNotEmpty() }
                .associateBy { it.route }
        val componentRoutes =
            document.components.associate { component ->
                component.name to DeepReferences.routesInSubtree(component.root)
            }
        val graph = mutableMapOf<MtId, Set<MtId>>()
        for (screen in document.screens) {
            val routes = DeepReferences.routesInSubtree(screen.root).toMutableSet()
            for (name in DeepReferences.componentNamesInSubtree(screen.root)) {
                routes.addAll(componentRoutes[name] ?: emptySet())
            }
            graph[screen.id] =
                routes
                    .mapNotNull { routeToScreen[it]?.id }
                    .filter { it != screen.id }
                    .toSet()
        }
        return graph
    }

    /**
     * Screens reachable from [entryScreenId] following navigation edges.
     */
    public fun reachableFrom(
        document: MtDocument,
        entryScreenId: MtId,
    ): Set<MtId> {
        val graph = navigationGraph(document)
        val seen = mutableSetOf<MtId>()
        val queue = ArrayDeque<MtId>()
        if (document.screen(entryScreenId) != null) {
            seen.add(entryScreenId)
            queue.add(entryScreenId)
        }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in graph[current] ?: emptySet()) {
                if (seen.add(next)) queue.add(next)
            }
        }
        return seen
    }

    /**
     * Entry screen heuristic: route "/" first, then "/home", then first screen.
     */
    public fun entryScreen(document: MtDocument): MtId? {
        document.screenByRoute("/")?.let { return it.id }
        document.screenByRoute("/home")?.let { return it.id }
        document.screens
            .firstOrNull { it.name.equals("Home", ignoreCase = true) }
            ?.let { return it.id }
        return document.screens.firstOrNull()?.id
    }

    /**
     * Screens not reachable from the entry screen.
     */
    public fun unreachableScreens(document: MtDocument): List<MtId> {
        val entry = entryScreen(document) ?: return emptyList()
        val reachable = reachableFrom(document, entry)
        return document.screens.map { it.id }.filter { it !in reachable }
    }

    /**
     * Shortest navigation distance in taps from entry to each screen.
     *
     * Unreachable screens are absent from the result rather than mapped to a
     * sentinel, so callers cannot mistake them for deep-but-reachable.
     */
    public fun distancesFromEntry(document: MtDocument): Map<MtId, Int> {
        val entry = entryScreen(document) ?: return emptyMap()
        val graph = navigationGraph(document)
        val distances = mutableMapOf(entry to 0)
        val queue = ArrayDeque<MtId>()
        queue.add(entry)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in graph[current] ?: emptySet()) {
                if (next !in distances) {
                    distances[next] = distances.getValue(current) + 1
                    queue.add(next)
                }
            }
        }
        return distances
    }

    /**
     * Screens with no outgoing navigation: potential dead ends.
     */
    public fun deadEndScreens(document: MtDocument): List<MtId> {
        val graph = navigationGraph(document)
        return document.screens
            .filter { (graph[it.id] ?: emptySet()).isEmpty() }
            .map { it.id }
    }

    /**
     * Routes targeted by navigation that no screen declares.
     */
    public fun danglingRoutes(index: DeepIrIndex): Set<String> {
        val declared =
            index.document.screens
                .map { it.route }
                .filter { it.isNotEmpty() }
                .toSet()
        return index.targetedRoutes() - declared
    }

    /**
     * Screens whose route is declared by more than one screen.
     */
    public fun duplicateRoutes(document: MtDocument): Map<String, List<MtId>> =
        document.screens
            .filter { it.route.isNotEmpty() }
            .groupBy { it.route }
            .filter { it.value.size > 1 }
            .mapValues { entry -> entry.value.map { it.id } }

    /**
     * Findings for unreachable screens, dangling routes and duplicate routes.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val document = index.document
        val findings = mutableListOf<DeepFinding>()
        val distances = distancesFromEntry(document)
        for (screenId in unreachableScreens(document)) {
            val screen = document.screen(screenId) ?: continue
            findings.add(
                DeepFinding(
                    ruleId = "unreachable-screen",
                    category = DeepCategory.REACHABILITY,
                    severity = DeepSeverity.WARNING,
                    message = "Screen " + screen.name + " is not reachable from the entry screen",
                    screenId = screenId,
                    path = screen.route,
                    evidence =
                        mapOf(
                            "route" to screen.route,
                            "nodes" to index.entriesOfScreen(screenId).size.toString(),
                        ),
                    remediation =
                        "Link to this screen from navigation, or remove it " +
                            "if the flow was abandoned.",
                    score = 60.0,
                ),
            )
        }
        for (route in danglingRoutes(index).sorted()) {
            findings.add(
                DeepFinding(
                    ruleId = "dangling-route",
                    category = DeepCategory.REACHABILITY,
                    severity = DeepSeverity.ERROR,
                    message = "Navigation targets route " + route + " but no screen declares it",
                    path = route,
                    evidence = mapOf("route" to route),
                    remediation = "Add a screen for the route or fix the navigation target.",
                    score = 85.0,
                ),
            )
        }
        for ((route, screens) in duplicateRoutes(document)) {
            findings.add(
                DeepFinding(
                    ruleId = "duplicate-route",
                    category = DeepCategory.REACHABILITY,
                    severity = DeepSeverity.ERROR,
                    message = "Route " + route + " is declared by " + screens.size + " screens",
                    path = route,
                    evidence =
                        mapOf(
                            "route" to route,
                            "screens" to screens.joinToString(",") { it.value },
                        ),
                    remediation = "Give each screen a unique route.",
                    score = 80.0,
                ),
            )
        }
        for ((screenId, distance) in distances) {
            if (distance >= 5) {
                val screen = document.screen(screenId) ?: continue
                findings.add(
                    DeepFinding(
                        ruleId = "deep-navigation",
                        category = DeepCategory.REACHABILITY,
                        severity = DeepSeverity.INFO,
                        message =
                            "Screen " + screen.name + " is " + distance +
                                " taps from the entry screen",
                        screenId = screenId,
                        path = screen.route,
                        evidence = mapOf("distance" to distance.toString()),
                        remediation = "Consider a shortcut, tab or deep link for this flow.",
                        score = (distance * 10).coerceAtMost(70).toDouble(),
                    ),
                )
            }
        }
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = document.screens.size,
        )
    }
}

/**
 * Unused declarations: tokens, resources, components and parameters.
 *
 * Token usage follows alias chains, so a token referenced only by another
 * used token counts as used; component usage follows instantiation through
 * other components, so a component used only by an unused component is
 * itself reported.
 */
public object DeepUnusedDeclarations {
    /**
     * Token names reachable from node references through theme aliases.
     */
    public fun usedTokens(index: DeepIrIndex): Set<String> {
        val theme = index.document.theme.tokens
        val used = index.referencedTokens().toMutableSet()
        val queue = ArrayDeque<String>()
        queue.addAll(used)
        while (queue.isNotEmpty()) {
            val name = queue.removeFirst()
            val value = theme[name] ?: continue
            for (referenced in DeepReferences.ofValue(value).tokenNames) {
                if (used.add(referenced)) queue.add(referenced)
            }
        }
        return used
    }

    /**
     * Declared theme tokens nothing reaches.
     */
    public fun unusedTokens(index: DeepIrIndex): List<String> {
        val used = usedTokens(index)
        return index.document.theme.tokens.keys
            .filter { it !in used }
            .sorted()
    }

    /**
     * Token names referenced but not declared in the theme.
     */
    public fun missingTokens(index: DeepIrIndex): List<String> =
        index
            .referencedTokens()
            .filter { it !in index.document.theme.tokens }
            .sorted()

    /**
     * Declared resources nothing references by name or identifier.
     */
    public fun unusedResources(index: DeepIrIndex): List<String> {
        val referenced = index.referencedResources()
        return index.document.resources
            .filter { it.name !in referenced && it.id.value !in referenced }
            .map { it.name }
            .sorted()
    }

    /**
     * Resource names referenced but not declared.
     */
    public fun missingResources(index: DeepIrIndex): List<String> {
        val declared =
            index.document.resources
                .flatMap { listOf(it.name, it.id.value) }
                .toSet()
        return index
            .referencedResources()
            .filter { it !in declared && !it.contains("://") && !it.startsWith("/") }
            .sorted()
    }

    /**
     * Component names reachable from screens through instantiation chains.
     */
    public fun usedComponentNames(document: MtDocument): Set<String> {
        val byName = document.components.associateBy { it.name }
        val used = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        for (screen in document.screens) {
            for (name in DeepReferences.componentNamesInSubtree(screen.root)) {
                if (used.add(name)) queue.add(name)
            }
        }
        while (queue.isNotEmpty()) {
            val component = byName[queue.removeFirst()] ?: continue
            for (name in DeepReferences.componentNamesInSubtree(component.root)) {
                if (used.add(name)) queue.add(name)
            }
        }
        return used
    }

    /**
     * Declared components no screen can reach.
     */
    public fun unusedComponents(document: MtDocument): List<String> {
        val used = usedComponentNames(document)
        return document.components
            .map { it.name }
            .filter { it !in used }
            .sorted()
    }

    /**
     * Instantiated component names with no matching declaration.
     */
    public fun missingComponents(index: DeepIrIndex): List<String> {
        val declared =
            index.document.components
                .map { it.name }
                .toSet()
        return index
            .instantiatedComponentNames()
            .filter { it !in declared }
            .sorted()
    }

    /**
     * Declared parameters of a component never read inside its own tree.
     *
     * A parameter counts as read when a binding path starts with its name or
     * a text value contains its placeholder form.
     */
    public fun unusedParams(document: MtDocument): Map<String, List<String>> {
        val result = mutableMapOf<String, List<String>>()
        for (component in document.components) {
            if (component.params.isEmpty()) continue
            val bindings = DeepReferences.bindingsInSubtree(component.root)
            val roots = bindings.map { DeepReferences.bindingRoot(it) }.toSet()
            val texts =
                DeepTreeTransforms
                    .preorder(component.root)
                    .flatMap { DeepReferences.ofNode(it).textValues }
            val unused =
                component.params.map { it.name }.filter { name ->
                    name !in roots && texts.none { it.contains("{" + name + "}") }
                }
            if (unused.isNotEmpty()) {
                result[component.name] = unused
            }
        }
        return result
    }

    /**
     * Findings for every unused or missing declaration family.
     */
    public fun analyze(index: DeepIrIndex): DeepReport {
        val document = index.document
        val findings = mutableListOf<DeepFinding>()
        for (token in unusedTokens(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "unused-token",
                    category = DeepCategory.DEAD_CODE,
                    severity = DeepSeverity.INFO,
                    message = "Theme token " + token + " is never referenced",
                    path = "theme/" + token,
                    evidence = mapOf("token" to token),
                    remediation = "Remove the token or reference it from a node.",
                    score = 20.0,
                ),
            )
        }
        for (token in missingTokens(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "missing-token",
                    category = DeepCategory.REFERENCES,
                    severity = DeepSeverity.ERROR,
                    message = "Token " + token + " is referenced but not declared in the theme",
                    path = "theme/" + token,
                    evidence = mapOf("token" to token),
                    remediation = "Declare the token in the theme or fix the reference.",
                    score = 85.0,
                ),
            )
        }
        for (resource in unusedResources(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "unused-resource",
                    category = DeepCategory.DEAD_CODE,
                    severity = DeepSeverity.INFO,
                    message = "Resource " + resource + " is never referenced",
                    path = "resources/" + resource,
                    evidence = mapOf("resource" to resource),
                    remediation = "Remove the resource to shrink the generated bundle.",
                    score = 25.0,
                ),
            )
        }
        for (resource in missingResources(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "missing-resource",
                    category = DeepCategory.REFERENCES,
                    severity = DeepSeverity.WARNING,
                    message = "Resource " + resource + " is referenced but not declared",
                    path = "resources/" + resource,
                    evidence = mapOf("resource" to resource),
                    remediation = "Declare the resource or fix the reference.",
                    score = 65.0,
                ),
            )
        }
        for (component in unusedComponents(document)) {
            val declared = document.componentByName(component)
            findings.add(
                DeepFinding(
                    ruleId = "unused-component",
                    category = DeepCategory.DEAD_CODE,
                    severity = DeepSeverity.WARNING,
                    message = "Component " + component + " is never instantiated from a screen",
                    componentId = declared?.id,
                    path = "components/" + component,
                    evidence =
                        mapOf(
                            "component" to component,
                            "nodes" to (declared?.let { DeepTreeTransforms.size(it.root) } ?: 0).toString(),
                        ),
                    remediation = "Instantiate the component or delete its definition.",
                    score = 55.0,
                ),
            )
        }
        for (component in missingComponents(index)) {
            findings.add(
                DeepFinding(
                    ruleId = "missing-component",
                    category = DeepCategory.REFERENCES,
                    severity = DeepSeverity.ERROR,
                    message = "Component " + component + " is instantiated but not declared",
                    path = "components/" + component,
                    evidence = mapOf("component" to component),
                    remediation = "Declare the component or fix the instance reference.",
                    score = 90.0,
                ),
            )
        }
        for ((component, params) in unusedParams(document)) {
            for (param in params) {
                findings.add(
                    DeepFinding(
                        ruleId = "unused-param",
                        category = DeepCategory.DEAD_CODE,
                        severity = DeepSeverity.INFO,
                        message =
                            "Parameter " + param + " of " + component +
                                " is never read inside the component",
                        componentId = document.componentByName(component)?.id,
                        path = "components/" + component + "/params/" + param,
                        evidence = mapOf("component" to component, "param" to param),
                        remediation = "Bind the parameter inside the component or drop it.",
                        score = 30.0,
                    ),
                )
            }
        }
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = document.screens.size,
        )
    }
}
