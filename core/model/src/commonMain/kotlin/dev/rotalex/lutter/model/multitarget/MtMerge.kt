package dev.rotalex.lutter.model.multitarget

/**
 * One merge conflict needing a human decision.
 */
public data class MtMergeConflict(
    val nodeId: MtId?,
    val field: String,
    val baseValue: String,
    val oursValue: String,
    val theirsValue: String,
)

/**
 * Three way merge outcome.
 */
public data class MtMergeResult(
    val document: MtDocument,
    val conflicts: List<MtMergeConflict>,
) {
    /**
     * True when the merge completed without conflicts.
     */
    val clean: Boolean get() = conflicts.isEmpty()
}

/**
 * Three way merge of documents edited from a common base.
 * Non conflicting changes from both sides are kept; conflicting
 * prop values keep ours and are reported.
 */
public object MtMerger {
    /**
     * Merges two divergent documents against their base.
     */
    public fun merge(
        base: MtDocument,
        ours: MtDocument,
        theirs: MtDocument,
    ): MtMergeResult {
        val conflicts = mutableListOf<MtMergeConflict>()
        val name = mergeScalar(base.name, ours.name, theirs.name, null, "document.name", conflicts)
        val screens = mergeScreens(base, ours, theirs, conflicts)
        val components =
            mergeById(
                base.components,
                ours.components,
                theirs.components,
                { it.id },
                { it.name },
                conflicts,
            )
        val resources =
            mergeById(
                base.resources,
                ours.resources,
                theirs.resources,
                { it.id },
                { it.name },
                conflicts,
            )
        val theme = mergeTheme(base.theme, ours.theme, theirs.theme, conflicts)
        return MtMergeResult(
            document =
                ours.copy(
                    name = name,
                    screens = screens,
                    components = components,
                    resources = resources,
                    theme = theme,
                ),
            conflicts = conflicts,
        )
    }

    private fun mergeScalar(
        base: String,
        ours: String,
        theirs: String,
        nodeId: MtId?,
        field: String,
        conflicts: MutableList<MtMergeConflict>,
    ): String =
        when {
            ours == theirs -> {
                ours
            }

            ours == base -> {
                theirs
            }

            theirs == base -> {
                ours
            }

            else -> {
                conflicts.add(MtMergeConflict(nodeId, field, base, ours, theirs))
                ours
            }
        }

    private fun mergeScreens(
        base: MtDocument,
        ours: MtDocument,
        theirs: MtDocument,
        conflicts: MutableList<MtMergeConflict>,
    ): List<MtScreen> {
        val baseById = base.screens.associateBy { it.id }
        val oursById = ours.screens.associateBy { it.id }
        val theirsById = theirs.screens.associateBy { it.id }
        val result = mutableListOf<MtScreen>()
        val ids = LinkedHashSet<MtId>()
        ids.addAll(ours.screens.map { it.id })
        ids.addAll(theirs.screens.map { it.id })
        for (id in ids) {
            val baseScreen = baseById[id]
            val ourScreen = oursById[id]
            val theirScreen = theirsById[id]
            when {
                ourScreen != null && theirScreen != null && baseScreen != null -> {
                    result.add(
                        ourScreen.copy(
                            name =
                                mergeScalar(
                                    baseScreen.name,
                                    ourScreen.name,
                                    theirScreen.name,
                                    id,
                                    "screen.name",
                                    conflicts,
                                ),
                            route =
                                mergeScalar(
                                    baseScreen.route,
                                    ourScreen.route,
                                    theirScreen.route,
                                    id,
                                    "screen.route",
                                    conflicts,
                                ),
                            root = mergeTrees(baseScreen.root, ourScreen.root, theirScreen.root, conflicts),
                        ),
                    )
                }

                ourScreen != null && theirScreen != null -> {
                    if (ourScreen != theirScreen) {
                        conflicts.add(
                            MtMergeConflict(id, "screen.added-both", "", ourScreen.name, theirScreen.name),
                        )
                    }
                    result.add(ourScreen)
                }

                ourScreen != null -> {
                    if (baseScreen == null) {
                        result.add(ourScreen)
                    } else if (ourScreen != baseScreen) {
                        conflicts.add(
                            MtMergeConflict(id, "screen.deleted-theirs", baseScreen.name, ourScreen.name, ""),
                        )
                        result.add(ourScreen)
                    }
                }

                theirScreen != null -> {
                    if (baseScreen == null) {
                        result.add(theirScreen)
                    } else if (theirScreen != baseScreen) {
                        conflicts.add(
                            MtMergeConflict(id, "screen.deleted-ours", baseScreen.name, "", theirScreen.name),
                        )
                        result.add(theirScreen)
                    }
                }
            }
        }
        return result
    }

    private fun <T> mergeById(
        base: List<T>,
        ours: List<T>,
        theirs: List<T>,
        idOf: (T) -> MtId,
        nameOf: (T) -> String,
        conflicts: MutableList<MtMergeConflict>,
    ): List<T> {
        val baseById = base.associateBy(idOf)
        val oursById = ours.associateBy(idOf)
        val theirsById = theirs.associateBy(idOf)
        val result = mutableListOf<T>()
        val ids = LinkedHashSet<MtId>()
        ids.addAll(ours.map(idOf))
        ids.addAll(theirs.map(idOf))
        for (id in ids) {
            val baseItem = baseById[id]
            val ourItem = oursById[id]
            val theirItem = theirsById[id]
            when {
                ourItem != null && theirItem != null -> {
                    when {
                        ourItem == theirItem -> {
                            result.add(ourItem)
                        }

                        ourItem == baseItem -> {
                            result.add(theirItem)
                        }

                        theirItem == baseItem -> {
                            result.add(ourItem)
                        }

                        else -> {
                            conflicts.add(
                                MtMergeConflict(
                                    id,
                                    "item.changed-both",
                                    baseItem?.let(nameOf) ?: "",
                                    nameOf(ourItem),
                                    nameOf(theirItem),
                                ),
                            )
                            result.add(ourItem)
                        }
                    }
                }

                ourItem != null -> {
                    if (baseItem == null || ourItem != baseItem) result.add(ourItem)
                }

                theirItem != null -> {
                    if (baseItem == null || theirItem != baseItem) result.add(theirItem)
                }
            }
        }
        return result
    }

    private fun mergeTheme(
        base: MtTheme,
        ours: MtTheme,
        theirs: MtTheme,
        conflicts: MutableList<MtMergeConflict>,
    ): MtTheme {
        val tokens = LinkedHashMap<String, MtValue>()
        val names = LinkedHashSet<String>()
        names.addAll(base.tokens.keys)
        names.addAll(ours.tokens.keys)
        names.addAll(theirs.tokens.keys)
        for (name in names) {
            val baseValue = base.tokens[name]
            val ourValue = ours.tokens[name]
            val theirValue = theirs.tokens[name]
            val merged =
                when {
                    ourValue == theirValue -> {
                        ourValue
                    }

                    ourValue == baseValue -> {
                        theirValue
                    }

                    theirValue == baseValue -> {
                        ourValue
                    }

                    else -> {
                        conflicts.add(
                            MtMergeConflict(
                                null,
                                "token." + name,
                                baseValue?.display() ?: "",
                                ourValue?.display() ?: "",
                                theirValue?.display() ?: "",
                            ),
                        )
                        ourValue
                    }
                }
            if (merged != null) tokens[name] = merged
        }
        return ours.copy(tokens = tokens)
    }

    /**
     * Merges two divergent trees against their base tree.
     */
    public fun mergeTrees(
        base: MtNode,
        ours: MtNode,
        theirs: MtNode,
        conflicts: MutableList<MtMergeConflict> = mutableListOf(),
    ): MtNode {
        val baseNodes = MtTree.indexById(base)
        val ourNodes = MtTree.indexById(ours)
        val theirNodes = MtTree.indexById(theirs)
        var result = ours
        for ((id, theirNode) in theirNodes) {
            val baseNode = baseNodes[id]
            val ourNode = ourNodes[id]
            when {
                ourNode == null && baseNode == null -> {
                    val parentId = MtTree.parentOf(theirs, id)?.id
                    if (parentId != null &&
                        MtTree.contains(result, parentId) &&
                        !MtTree.contains(result, id)
                    ) {
                        val isTopAdded =
                            MtTree
                                .parentOf(theirs, parentId)
                                ?.let { it.id in baseNodes } ?: true
                        if (isTopAdded) {
                            result = MtTree.insert(result, parentId, theirNode)
                        }
                    }
                }

                ourNode != null && baseNode != null -> {
                    val mergedProps = mergeProps(id, baseNode, ourNode, theirNode, conflicts)
                    if (mergedProps != ourNode.props) {
                        result = MtTree.update(result, id) { it.copy(props = mergedProps) }
                    }
                    if (theirNode.kind != baseNode.kind && ourNode.kind == baseNode.kind) {
                        result = MtTree.update(result, id) { it.copy(kind = theirNode.kind) }
                    } else if (theirNode.kind != baseNode.kind &&
                        ourNode.kind != baseNode.kind &&
                        ourNode.kind != theirNode.kind
                    ) {
                        conflicts.add(
                            MtMergeConflict(id, "kind", baseNode.kind, ourNode.kind, theirNode.kind),
                        )
                    }
                }
            }
        }
        for ((id, baseNode) in baseNodes) {
            val deletedByTheirs = id !in theirNodes
            val ourNode = ourNodes[id]
            if (deletedByTheirs && ourNode != null) {
                if (ourNode.props == baseNode.props && ourNode.kind == baseNode.kind) {
                    result = MtTree.remove(result, id) ?: result
                } else {
                    conflicts.add(
                        MtMergeConflict(id, "node.deleted-theirs", baseNode.kind, ourNode.kind, ""),
                    )
                }
            }
        }
        return result
    }

    private fun mergeProps(
        nodeId: MtId,
        base: MtNode,
        ours: MtNode,
        theirs: MtNode,
        conflicts: MutableList<MtMergeConflict>,
    ): List<MtProp> {
        val baseProps = base.props.associate { it.name to it.value }
        val ourProps = ours.props.associate { it.name to it.value }
        val theirProps = theirs.props.associate { it.name to it.value }
        val names = LinkedHashSet<String>()
        names.addAll(ourProps.keys)
        names.addAll(theirProps.keys)
        val result = mutableListOf<MtProp>()
        for (name in names) {
            val baseValue = baseProps[name]
            val ourValue = ourProps[name]
            val theirValue = theirProps[name]
            val merged =
                when {
                    ourValue == theirValue -> {
                        ourValue
                    }

                    ourValue == baseValue -> {
                        theirValue
                    }

                    theirValue == baseValue -> {
                        ourValue
                    }

                    else -> {
                        conflicts.add(
                            MtMergeConflict(
                                nodeId,
                                "prop." + name,
                                baseValue?.display() ?: "",
                                ourValue?.display() ?: "",
                                theirValue?.display() ?: "",
                            ),
                        )
                        ourValue
                    }
                }
            if (merged != null) result.add(MtProp(name, merged))
        }
        return result
    }
}

/**
 * Referential integrity checks and automatic repairs.
 */
public object MtIntegrity {
    /**
     * One repair applied by the fixer.
     */
    public data class Repair(
        val code: String,
        val description: String,
        val nodeId: MtId? = null,
    )

    /**
     * Repairs a document: duplicate ids, missing required props with
     * defaults, out of range numbers, unknown slots and broken routes.
     */
    public fun repair(document: MtDocument): Pair<MtDocument, List<Repair>> {
        val repairs = mutableListOf<Repair>()
        var current = MtIds.repairDocument(document)
        if (current != document) {
            repairs.add(Repair("ids.repaired", "Reassigned duplicate or malformed node ids"))
        }
        current =
            MtDocumentOps.mapAllRoots(current) { root ->
                MtTree.map(root) { node -> repairNode(node, repairs) }
            }
        current =
            current.copy(
                screens =
                    current.screens.map { screen ->
                        val route = MtNormalization.normalizeRoute(screen.route)
                        if (route != screen.route) {
                            repairs.add(Repair("route.normalized", "Normalized route of " + screen.name))
                            screen.copy(route = route)
                        } else {
                            screen
                        }
                    },
            )
        val knownTokens = current.theme.tokens.keys
        val missingTokens = MtDocumentOps.tokenRefs(current) - knownTokens
        if (missingTokens.isNotEmpty()) {
            val defaults = MtTokens.defaultLight().tokens
            val added =
                missingTokens.associateWith { name ->
                    defaults[name] ?: MtValue.Color(MtColors.BLACK)
                }
            current =
                current.copy(
                    theme = current.theme.copy(tokens = current.theme.tokens + added),
                )
            for (name in missingTokens) {
                repairs.add(Repair("token.added", "Added missing token " + name))
            }
        }
        return current to repairs
    }

    private fun repairNode(
        node: MtNode,
        repairs: MutableList<Repair>,
    ): MtNode {
        val spec = MtKindCatalog.spec(node.kind) ?: return node
        var props = node.props
        val seen = mutableSetOf<String>()
        val deduped = props.filter { seen.add(it.name) }
        if (deduped.size != props.size) {
            repairs.add(Repair("prop.deduped", "Removed duplicate props on " + node.id, node.id))
            props = deduped
        }
        props =
            props.map { prop ->
                val propSpec = MtPropCatalog.spec(prop.name)
                if (propSpec != null && prop.value is MtValue.Number) {
                    val clamped = propSpec.clamped(prop.value)
                    if (clamped != prop.value) {
                        repairs.add(
                            Repair("prop.clamped", "Clamped " + prop.name + " on " + node.id, node.id),
                        )
                        MtProp(prop.name, clamped)
                    } else {
                        prop
                    }
                } else {
                    prop
                }
            }
        for (missing in spec.requiredProps) {
            if (props.none { it.name == missing }) {
                val default = MtPropCatalog.defaultOf(missing)
                if (default != null) {
                    props = props + MtProp(missing, default)
                    repairs.add(
                        Repair("prop.defaulted", "Added default " + missing + " to " + node.id, node.id),
                    )
                }
            }
        }
        val children =
            node.children.map { child ->
                if (!spec.acceptsSlot(child.slot)) {
                    repairs.add(
                        Repair("slot.cleared", "Cleared unknown slot " + child.slot, child.id),
                    )
                    child.copy(slot = null)
                } else {
                    child
                }
            }
        return node.copy(props = props, children = children)
    }

    /**
     * True when every reference in the document resolves.
     */
    public fun isIntact(document: MtDocument): Boolean = MtValidator.validate(document).errors.isEmpty()
}
