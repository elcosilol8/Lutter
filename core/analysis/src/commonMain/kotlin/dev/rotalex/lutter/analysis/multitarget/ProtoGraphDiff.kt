package dev.rotalex.lutter.analysis.multitarget

/**
 * Difference between two prototype graphs.
 */
public data class ProtoGraphDiff(
    val addedScreens: List<String>,
    val removedScreens: List<String>,
    val addedEdges: List<String>,
    val removedEdges: List<String>,
    val changedEdges: List<String>,
    val addedVariables: List<String>,
    val removedVariables: List<String>,
    val entryChanged: Boolean,
) {
    /**
     * Returns true when graphs are equivalent.
     */
    public fun isEmpty(): Boolean =
        addedScreens.isEmpty() &&
            removedScreens.isEmpty() &&
            addedEdges.isEmpty() &&
            removedEdges.isEmpty() &&
            changedEdges.isEmpty() &&
            addedVariables.isEmpty() &&
            removedVariables.isEmpty() &&
            !entryChanged

    /**
     * Human readable summary lines.
     */
    public fun summary(): List<String> {
        val lines = mutableListOf<String>()
        for (id in addedScreens) lines += "screen added: " + id
        for (id in removedScreens) lines += "screen removed: " + id
        for (id in addedEdges) lines += "edge added: " + id
        for (id in removedEdges) lines += "edge removed: " + id
        for (id in changedEdges) lines += "edge changed: " + id
        for (name in addedVariables) lines += "variable added: " + name
        for (name in removedVariables) lines += "variable removed: " + name
        if (entryChanged) lines += "entry screen changed"
        return lines
    }
}

/**
 * Diffs two prototype graphs by screen, edge and variable identity.
 */
public fun diffProtoGraphs(
    old: ProtoGraph,
    new: ProtoGraph,
): ProtoGraphDiff {
    val oldScreens = old.screens.map { it.screenId }.toSet()
    val newScreens = new.screens.map { it.screenId }.toSet()
    val oldEdges = old.edges.associateBy { it.id }
    val newEdges = new.edges.associateBy { it.id }
    val changedEdges =
        (oldEdges.keys intersect newEdges.keys)
            .filter { oldEdges[it] != newEdges[it] }
            .sorted()
    val oldVariables = old.variables.map { it.name }.toSet()
    val newVariables = new.variables.map { it.name }.toSet()
    return ProtoGraphDiff(
        addedScreens = (newScreens - oldScreens).sorted(),
        removedScreens = (oldScreens - newScreens).sorted(),
        addedEdges = (newEdges.keys - oldEdges.keys).sorted(),
        removedEdges = (oldEdges.keys - newEdges.keys).sorted(),
        changedEdges = changedEdges,
        addedVariables = (newVariables - oldVariables).sorted(),
        removedVariables = (oldVariables - newVariables).sorted(),
        entryChanged = old.entryScreenId != new.entryScreenId,
    )
}

/**
 * Serializes a prototype graph to a stable line format.
 */
public fun ProtoGraph.serialize(): String {
    val builder = StringBuilder()
    builder.append("proto-graph v1\n")
    builder.append("document=").append(urlEncode(documentId)).append('\n')
    builder.append("name=").append(urlEncode(name)).append('\n')
    builder.append("entry=").append(urlEncode(entryScreenId)).append('\n')
    for (variable in variables.sortedBy { it.name }) {
        builder
            .append("variable=")
            .append(urlEncode(variable.name))
            .append('|')
            .append(encodeProtoValue(variable.initial))
            .append('|')
            .append(variable.persistent)
            .append('\n')
    }
    for (screen in screens.sortedBy { it.screenId }) {
        builder
            .append("screen=")
            .append(urlEncode(screen.screenId))
            .append('|')
            .append(urlEncode(screen.name))
            .append('|')
            .append(urlEncode(screen.route))
            .append('|')
            .append(screen.isEntry)
            .append('|')
            .append(screen.isTerminal)
            .append('|')
            .append(screen.nodeIds.joinToString(",") { urlEncode(it) })
            .append('\n')
    }
    for (edge in edges.sortedBy { it.id }) {
        builder
            .append("edge=")
            .append(urlEncode(edge.id))
            .append('|')
            .append(urlEncode(edge.fromScreenId))
            .append('|')
            .append(urlEncode(edge.toScreenId))
            .append('|')
            .append(edge.trigger.name)
            .append('|')
            .append(urlEncode(edge.sourceNodeId ?: ""))
            .append('|')
            .append(urlEncode(edge.actionName))
            .append('|')
            .append(urlEncode(edge.guard))
            .append('|')
            .append(edge.transition.name)
            .append('|')
            .append(edge.mode.name)
            .append('|')
            .append(urlEncode(edge.label))
            .append('\n')
    }
    return builder.toString()
}

/**
 * Parses a graph written by serialize; malformed input yields null.
 *
 * Edge actions are not persisted: they are re-derived from the document.
 */
public fun deserializeProtoGraph(text: String): ProtoGraph? {
    val lines = text.lines().filter { it.isNotEmpty() }
    if (lines.firstOrNull() != "proto-graph v1") return null
    var documentId = ""
    var name = ""
    var entry = ""
    val variables = mutableListOf<ProtoVariable>()
    val screens = mutableListOf<ProtoScreenNode>()
    val edges = mutableListOf<ProtoEdge>()
    for (line in lines.drop(1)) {
        when {
            line.startsWith("document=") -> {
                documentId = urlDecode(line.drop(9))
            }

            line.startsWith("name=") -> {
                name = urlDecode(line.drop(5))
            }

            line.startsWith("entry=") -> {
                entry = urlDecode(line.drop(6))
            }

            line.startsWith("variable=") -> {
                val parts = line.drop(9).split('|')
                if (parts.size < 3) return null
                variables +=
                    ProtoVariable(
                        name = urlDecode(parts[0]),
                        initial = decodeProtoValue(parts[1]),
                        persistent = parts[2] == "true",
                    )
            }

            line.startsWith("screen=") -> {
                val parts = line.drop(7).split('|')
                if (parts.size < 6) return null
                screens +=
                    ProtoScreenNode(
                        screenId = urlDecode(parts[0]),
                        name = urlDecode(parts[1]),
                        route = urlDecode(parts[2]),
                        isEntry = parts[3] == "true",
                        isTerminal = parts[4] == "true",
                        nodeIds = if (parts[5].isEmpty()) emptyList() else parts[5].split(',').map { urlDecode(it) },
                    )
            }

            line.startsWith("edge=") -> {
                val parts = line.drop(5).split('|')
                if (parts.size < 10) return null
                val trigger = ProtoTrigger.entries.firstOrNull { it.name == parts[3] } ?: return null
                val transition = ProtoTransitionKind.entries.firstOrNull { it.name == parts[7] } ?: return null
                val mode = ProtoNavMode.entries.firstOrNull { it.name == parts[8] } ?: return null
                edges +=
                    ProtoEdge(
                        id = urlDecode(parts[0]),
                        fromScreenId = urlDecode(parts[1]),
                        toScreenId = urlDecode(parts[2]),
                        trigger = trigger,
                        sourceNodeId = urlDecode(parts[4]).ifEmpty { null },
                        actionName = urlDecode(parts[5]),
                        guard = urlDecode(parts[6]),
                        transition = transition,
                        mode = mode,
                        label = urlDecode(parts[9]),
                    )
            }

            else -> {
                return null
            }
        }
    }
    return ProtoGraph(documentId, name, screens, edges, variables, entry)
}

/**
 * Merges two graphs, preferring the overlay on identity conflicts.
 *
 * Used when a designer layer adds flows over an extracted base graph.
 */
public fun mergeProtoGraphs(
    base: ProtoGraph,
    overlay: ProtoGraph,
): ProtoGraph {
    val screens = LinkedHashMap<String, ProtoScreenNode>()
    for (screen in base.screens) screens[screen.screenId] = screen
    for (screen in overlay.screens) screens[screen.screenId] = screen
    val edges = LinkedHashMap<String, ProtoEdge>()
    for (edge in base.edges) edges[edge.id] = edge
    for (edge in overlay.edges) edges[edge.id] = edge
    val variables = LinkedHashMap<String, ProtoVariable>()
    for (variable in base.variables) variables[variable.name] = variable
    for (variable in overlay.variables) variables[variable.name] = variable
    return ProtoGraph(
        documentId = base.documentId,
        name = overlay.name.ifEmpty { base.name },
        screens = screens.values.toList(),
        edges = edges.values.toList(),
        variables = variables.values.toList(),
        entryScreenId = overlay.entryScreenId.ifEmpty { base.entryScreenId },
    )
}

/**
 * Renames a screen everywhere it is referenced.
 */
public fun ProtoGraph.renameScreen(
    oldId: String,
    newId: String,
): ProtoGraph =
    copy(
        screens = screens.map { if (it.screenId == oldId) it.copy(screenId = newId) else it },
        edges =
            edges.map { edge ->
                edge.copy(
                    fromScreenId = if (edge.fromScreenId == oldId) newId else edge.fromScreenId,
                    toScreenId = if (edge.toScreenId == oldId) newId else edge.toScreenId,
                )
            },
        entryScreenId = if (entryScreenId == oldId) newId else entryScreenId,
    )

/**
 * Accessibility order of screens for keyboard and screen reader traversal.
 *
 * Entry first, then breadth first by edge declaration order.
 */
public fun accessibilityOrder(graph: ProtoGraph): List<String> {
    val entry = graph.entry() ?: return emptyList()
    val order = mutableListOf<String>()
    val seen = mutableSetOf(entry.screenId)
    val queue = ArrayDeque<String>()
    queue.addLast(entry.screenId)
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        order += current
        for (edge in graph.outgoing(current)) {
            if (seen.add(edge.toScreenId) && graph.screen(edge.toScreenId) != null) {
                queue.addLast(edge.toScreenId)
            }
        }
    }
    for (screen in graph.screens) {
        if (screen.screenId !in order) order += screen.screenId
    }
    return order
}
