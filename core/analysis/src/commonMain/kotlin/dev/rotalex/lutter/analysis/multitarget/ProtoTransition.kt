package dev.rotalex.lutter.analysis.multitarget

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Easing curve applied to a transition timeline.
 */
public enum class ProtoEasing {
    LINEAR,
    EASE_IN,
    EASE_OUT,
    EASE_IN_OUT,
    EASE_OUT_BACK,
    EASE_OUT_BOUNCE,
    EASE_OUT_ELASTIC,
    SPRING,
}

/**
 * Evaluates an easing curve at a normalized time between zero and one.
 */
public fun ease(
    easing: ProtoEasing,
    t: Double,
): Double {
    val x = t.coerceIn(0.0, 1.0)
    return when (easing) {
        ProtoEasing.LINEAR -> {
            x
        }

        ProtoEasing.EASE_IN -> {
            x * x * x
        }

        ProtoEasing.EASE_OUT -> {
            1.0 - (1.0 - x).pow(3)
        }

        ProtoEasing.EASE_IN_OUT -> {
            if (x < 0.5) 4.0 * x * x * x else 1.0 - (-2.0 * x + 2.0).pow(3) / 2.0
        }

        ProtoEasing.EASE_OUT_BACK -> {
            val c1 = 1.70158
            val c3 = c1 + 1.0
            1.0 + c3 * (x - 1.0).pow(3) + c1 * (x - 1.0).pow(2)
        }

        ProtoEasing.EASE_OUT_BOUNCE -> {
            easeOutBounce(x)
        }

        ProtoEasing.EASE_OUT_ELASTIC -> {
            if (x == 0.0 || x == 1.0) {
                x
            } else {
                2.0.pow(-10.0 * x) * sin((x * 10.0 - 0.75) * (2.0 * PI / 3.0)) + 1.0
            }
        }

        ProtoEasing.SPRING -> {
            1.0 - cos(x * PI * 2.5) * (1.0 - x) * (1.0 - x)
        }
    }
}

private fun easeOutBounce(x: Double): Double {
    val n1 = 7.5625
    val d1 = 2.75
    return when {
        x < 1.0 / d1 -> {
            n1 * x * x
        }

        x < 2.0 / d1 -> {
            val y = x - 1.5 / d1
            n1 * y * y + 0.75
        }

        x < 2.5 / d1 -> {
            val y = x - 2.25 / d1
            n1 * y * y + 0.9375
        }

        else -> {
            val y = x - 2.625 / d1
            n1 * y * y + 0.984375
        }
    }
}

/**
 * Full specification of one screen transition.
 */
public data class ProtoTransitionSpec(
    val kind: ProtoTransitionKind = ProtoTransitionKind.SLIDE_LEFT,
    val durationMillis: Long = 300,
    val delayMillis: Long = 0,
    val easing: ProtoEasing = ProtoEasing.EASE_IN_OUT,
    val sharedElementId: String? = null,
    val dimBackground: Boolean = false,
    val interactive: Boolean = false,
) {
    /**
     * Total timeline length including delay.
     */
    public fun totalMillis(): Long = delayMillis + durationMillis

    /**
     * Returns a copy with duration clamped to a sane preview range.
     */
    public fun clamped(): ProtoTransitionSpec =
        copy(
            durationMillis = durationMillis.coerceIn(0, 5000),
            delayMillis = delayMillis.coerceIn(0, 5000),
        )

    /**
     * Reversed spec used when navigating back.
     */
    public fun reversed(): ProtoTransitionSpec = copy(kind = reverseKind(kind))

    /**
     * Samples the transition at an absolute millisecond offset.
     */
    public fun sampleAt(millis: Long): ProtoTransitionFrame {
        val local = (millis - delayMillis).coerceAtLeast(0)
        val progress = if (durationMillis <= 0) 1.0 else (local.toDouble() / durationMillis).coerceIn(0.0, 1.0)
        return frameFor(kind, ease(easing, progress), progress)
    }

    /**
     * Evenly spaced frames across the whole timeline, endpoints included.
     */
    public fun frames(count: Int): List<ProtoTransitionFrame> {
        if (count <= 1) return listOf(sampleAt(totalMillis()))
        return (0 until count).map { index ->
            sampleAt(totalMillis() * index / (count - 1))
        }
    }
}

/**
 * Reverse counterpart of a transition kind.
 */
public fun reverseKind(kind: ProtoTransitionKind): ProtoTransitionKind =
    when (kind) {
        ProtoTransitionKind.SLIDE_LEFT -> ProtoTransitionKind.SLIDE_RIGHT
        ProtoTransitionKind.SLIDE_RIGHT -> ProtoTransitionKind.SLIDE_LEFT
        ProtoTransitionKind.SLIDE_UP -> ProtoTransitionKind.SLIDE_DOWN
        ProtoTransitionKind.SLIDE_DOWN -> ProtoTransitionKind.SLIDE_UP
        else -> kind
    }

/**
 * Default duration per transition kind, in milliseconds.
 */
public fun defaultDurationMillis(kind: ProtoTransitionKind): Long =
    when (kind) {
        ProtoTransitionKind.NONE -> 0
        ProtoTransitionKind.FADE, ProtoTransitionKind.CROSS_FADE_THROUGH -> 200
        ProtoTransitionKind.DIALOG, ProtoTransitionKind.MODAL_SHEET -> 280
        ProtoTransitionKind.SHARED_ELEMENT -> 420
        ProtoTransitionKind.FLIP -> 450
        else -> 320
    }

/**
 * Builds the default spec for a kind.
 */
public fun defaultTransitionSpec(kind: ProtoTransitionKind): ProtoTransitionSpec =
    ProtoTransitionSpec(
        kind = kind,
        durationMillis = defaultDurationMillis(kind),
        dimBackground = kind == ProtoTransitionKind.DIALOG || kind == ProtoTransitionKind.MODAL_SHEET,
    )

/**
 * One sampled frame: transforms for the entering and leaving screens.
 */
public data class ProtoTransitionFrame(
    val progress: Double,
    val easedProgress: Double,
    val enteringAlpha: Double,
    val leavingAlpha: Double,
    val enteringOffsetX: Double,
    val enteringOffsetY: Double,
    val leavingOffsetX: Double,
    val leavingOffsetY: Double,
    val enteringScale: Double,
    val leavingScale: Double,
    val rotationYDegrees: Double,
    val backgroundDim: Double,
) {
    /**
     * Returns true when the transition has fully settled.
     */
    public fun isSettled(): Boolean = progress >= 1.0

    /**
     * Linear interpolation toward another frame.
     */
    public fun lerp(
        other: ProtoTransitionFrame,
        fraction: Double,
    ): ProtoTransitionFrame {
        val f = fraction.coerceIn(0.0, 1.0)

        fun mix(
            a: Double,
            b: Double,
        ): Double = a + (b - a) * f
        return ProtoTransitionFrame(
            progress = mix(progress, other.progress),
            easedProgress = mix(easedProgress, other.easedProgress),
            enteringAlpha = mix(enteringAlpha, other.enteringAlpha),
            leavingAlpha = mix(leavingAlpha, other.leavingAlpha),
            enteringOffsetX = mix(enteringOffsetX, other.enteringOffsetX),
            enteringOffsetY = mix(enteringOffsetY, other.enteringOffsetY),
            leavingOffsetX = mix(leavingOffsetX, other.leavingOffsetX),
            leavingOffsetY = mix(leavingOffsetY, other.leavingOffsetY),
            enteringScale = mix(enteringScale, other.enteringScale),
            leavingScale = mix(leavingScale, other.leavingScale),
            rotationYDegrees = mix(rotationYDegrees, other.rotationYDegrees),
            backgroundDim = mix(backgroundDim, other.backgroundDim),
        )
    }
}

/**
 * Computes frame transforms for a kind at an eased progress value.
 *
 * Offsets are fractions of the viewport so every target can scale them.
 */
public fun frameFor(
    kind: ProtoTransitionKind,
    eased: Double,
    progress: Double = eased,
): ProtoTransitionFrame {
    val remaining = 1.0 - eased
    return when (kind) {
        ProtoTransitionKind.NONE -> {
            settledFrame(progress)
        }

        ProtoTransitionKind.FADE -> {
            ProtoTransitionFrame(
                progress,
                eased,
                eased,
                remaining,
                0.0,
                0.0,
                0.0,
                0.0,
                1.0,
                1.0,
                0.0,
                0.0,
            )
        }

        ProtoTransitionKind.CROSS_FADE_THROUGH -> {
            ProtoTransitionFrame(
                progress,
                eased,
                eased,
                remaining,
                0.0,
                0.0,
                0.0,
                0.0,
                0.92 + 0.08 * eased,
                1.0 + 0.04 * eased,
                0.0,
                0.0,
            )
        }

        ProtoTransitionKind.SLIDE_LEFT -> {
            ProtoTransitionFrame(
                progress,
                eased,
                1.0,
                1.0,
                remaining,
                0.0,
                -0.3 * eased,
                0.0,
                1.0,
                1.0,
                0.0,
                0.0,
            )
        }

        ProtoTransitionKind.SLIDE_RIGHT -> {
            ProtoTransitionFrame(
                progress,
                eased,
                1.0,
                1.0,
                -remaining,
                0.0,
                0.3 * eased,
                0.0,
                1.0,
                1.0,
                0.0,
                0.0,
            )
        }

        ProtoTransitionKind.SLIDE_UP, ProtoTransitionKind.MODAL_SHEET -> {
            ProtoTransitionFrame(
                progress,
                eased,
                1.0,
                1.0,
                0.0,
                remaining,
                0.0,
                -0.05 * eased,
                1.0,
                1.0 - 0.05 * eased,
                0.0,
                0.4 * eased,
            )
        }

        ProtoTransitionKind.SLIDE_DOWN -> {
            ProtoTransitionFrame(
                progress,
                eased,
                1.0,
                1.0,
                0.0,
                -remaining,
                0.0,
                0.05 * eased,
                1.0,
                1.0,
                0.0,
                0.0,
            )
        }

        ProtoTransitionKind.SCALE, ProtoTransitionKind.DIALOG -> {
            ProtoTransitionFrame(
                progress,
                eased,
                eased,
                1.0,
                0.0,
                0.0,
                0.0,
                0.0,
                0.85 + 0.15 * eased,
                1.0,
                0.0,
                0.45 * eased,
            )
        }

        ProtoTransitionKind.SHARED_ELEMENT -> {
            ProtoTransitionFrame(
                progress,
                eased,
                eased,
                remaining,
                0.0,
                0.04 * remaining,
                0.0,
                -0.04 * eased,
                0.96 + 0.04 * eased,
                1.0 - 0.02 * eased,
                0.0,
                0.0,
            )
        }

        ProtoTransitionKind.FLIP -> {
            ProtoTransitionFrame(
                progress,
                eased,
                if (eased < 0.5) 0.0 else 1.0,
                if (eased < 0.5) 1.0 else 0.0,
                0.0,
                0.0,
                0.0,
                0.0,
                1.0,
                1.0,
                180.0 * remaining,
                0.0,
            )
        }
    }
}

/**
 * Identity frame of a settled transition.
 */
public fun settledFrame(progress: Double = 1.0): ProtoTransitionFrame =
    ProtoTransitionFrame(
        progress = progress,
        easedProgress = 1.0,
        enteringAlpha = 1.0,
        leavingAlpha = 0.0,
        enteringOffsetX = 0.0,
        enteringOffsetY = 0.0,
        leavingOffsetX = 0.0,
        leavingOffsetY = 0.0,
        enteringScale = 1.0,
        leavingScale = 1.0,
        rotationYDegrees = 0.0,
        backgroundDim = 0.0,
    )

/**
 * Infers a sensible transition from navigation mode and direction.
 */
public fun inferTransition(
    mode: ProtoNavMode,
    direction: ProtoDirection,
): ProtoTransitionKind =
    when {
        mode == ProtoNavMode.MODAL -> ProtoTransitionKind.MODAL_SHEET
        mode == ProtoNavMode.TAB -> ProtoTransitionKind.FADE
        mode == ProtoNavMode.RESET_TO -> ProtoTransitionKind.CROSS_FADE_THROUGH
        direction == ProtoDirection.BACKWARD -> ProtoTransitionKind.SLIDE_RIGHT
        direction == ProtoDirection.UPWARD -> ProtoTransitionKind.SLIDE_UP
        direction == ProtoDirection.LATERAL -> ProtoTransitionKind.FADE
        else -> ProtoTransitionKind.SLIDE_LEFT
    }

/**
 * Gesture driven interactive transition progress from a drag distance.
 */
public fun interactiveProgress(
    dragPixels: Double,
    viewportPixels: Double,
    velocityPixelsPerSecond: Double = 0.0,
): Double {
    if (viewportPixels <= 0) return 0.0
    val byDrag = dragPixels / viewportPixels
    val byVelocity = velocityPixelsPerSecond / 4000.0
    return (byDrag + byVelocity).coerceIn(0.0, 1.0)
}

/**
 * Decides whether an interactive transition commits or cancels on release.
 */
public fun interactiveCommits(
    progress: Double,
    velocityPixelsPerSecond: Double,
): Boolean = progress > 0.5 || velocityPixelsPerSecond > 800.0

/**
 * Validates a whole prototype graph, returning sorted diagnostics.
 */
public object ProtoValidation {
    /**
     * Runs every structural and semantic check over a graph.
     */
    public fun validate(graph: ProtoGraph): List<ProtoDiagnostic> {
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        diagnostics += checkScreens(graph)
        diagnostics += checkRoutes(graph)
        diagnostics += checkEdges(graph)
        diagnostics += checkVariables(graph)
        diagnostics += checkReachability(graph)
        return diagnostics.sortedWith(compareBy({ it.severity.ordinal }, { it.code }, { it.message }))
    }

    /**
     * Returns true when no blocking diagnostic exists.
     */
    public fun isValid(graph: ProtoGraph): Boolean = validate(graph).none { it.isBlocking() }

    private fun checkScreens(graph: ProtoGraph): List<ProtoDiagnostic> {
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        if (graph.screens.isEmpty()) {
            diagnostics += ProtoDiagnostic("PROTO_NO_SCREENS", ProtoSeverity.ERROR, "Prototype has no screens")
        }
        val seen = mutableSetOf<String>()
        for (screen in graph.screens) {
            if (!seen.add(screen.screenId)) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_DUPLICATE_SCREEN",
                        ProtoSeverity.ERROR,
                        "Duplicate screen id " + screen.screenId,
                        screenId = screen.screenId,
                    )
            }
            if (screen.name.isBlank()) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_UNNAMED_SCREEN",
                        ProtoSeverity.WARNING,
                        "Screen " + screen.screenId + " has no name",
                        screenId = screen.screenId,
                    )
            }
        }
        val entries = graph.screens.count { it.isEntry }
        if (entries > 1) {
            diagnostics +=
                ProtoDiagnostic(
                    "PROTO_MULTIPLE_ENTRIES",
                    ProtoSeverity.WARNING,
                    "Prototype declares " + entries + " entry screens",
                )
        }
        if (graph.entryScreenId.isNotEmpty() && graph.screen(graph.entryScreenId) == null) {
            diagnostics +=
                ProtoDiagnostic(
                    "PROTO_ENTRY_MISSING",
                    ProtoSeverity.ERROR,
                    "Entry screen " + graph.entryScreenId + " does not exist",
                )
        }
        return diagnostics
    }

    private fun checkRoutes(graph: ProtoGraph): List<ProtoDiagnostic> {
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        val byRoute =
            graph.screens
                .filter { it.route.isNotBlank() }
                .groupBy { normalizeRoute(it.route) }
        for ((route, screens) in byRoute) {
            if (screens.size > 1) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_DUPLICATE_ROUTE",
                        ProtoSeverity.ERROR,
                        "Route " + route + " is declared by " + screens.joinToString(", ") { it.screenId },
                    )
            }
        }
        for (screen in graph.screens) {
            val parameters = screen.routeParameters()
            if (parameters.size != parameters.distinct().size) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_ROUTE_DUPLICATE_PARAM",
                        ProtoSeverity.ERROR,
                        "Route " + screen.route + " repeats a parameter",
                        screenId = screen.screenId,
                    )
            }
            if (screen.route.isNotBlank() && !screen.route.startsWith("/")) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_ROUTE_NOT_ABSOLUTE",
                        ProtoSeverity.WARNING,
                        "Route " + screen.route + " should start with a slash",
                        screenId = screen.screenId,
                    )
            }
        }
        val patterns =
            graph.screens.map {
                it
                    .routeSegments()
                    .map { segment ->
                        if (segment.startsWith("{") || segment.startsWith(":")) "{}" else segment.lowercase()
                    }.joinToString("/")
            }
        val ambiguous = patterns.groupBy { it }.filter { it.key.isNotEmpty() && it.value.size > 1 }
        for ((pattern, group) in ambiguous) {
            val exact = graph.screens.count { normalizeRoute(it.route) == "/" + pattern }
            if (exact < group.size) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_ROUTE_AMBIGUOUS",
                        ProtoSeverity.WARNING,
                        "Route patterns collide after parameter erasure: /" + pattern,
                    )
            }
        }
        return diagnostics
    }

    private fun checkEdges(graph: ProtoGraph): List<ProtoDiagnostic> {
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        val declaredVariables = graph.variables.map { it.name }.toSet()
        val seenIds = mutableSetOf<String>()
        for (edge in graph.edges) {
            if (!seenIds.add(edge.id)) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_DUPLICATE_EDGE",
                        ProtoSeverity.ERROR,
                        "Duplicate edge id " + edge.id,
                        edgeId = edge.id,
                    )
            }
            if (graph.screen(edge.fromScreenId) == null) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_EDGE_FROM_MISSING",
                        ProtoSeverity.ERROR,
                        "Edge " + edge.id + " starts on missing screen " + edge.fromScreenId,
                        edgeId = edge.id,
                    )
            }
            if (graph.screen(edge.toScreenId) == null) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_EDGE_TO_MISSING",
                        ProtoSeverity.ERROR,
                        "Edge " + edge.id + " targets missing screen " + edge.toScreenId,
                        edgeId = edge.id,
                    )
            }
            diagnostics += validateGuard(edge.guard, declaredVariables, edge.id)
            val source = graph.screen(edge.fromScreenId)
            if (edge.sourceNodeId != null &&
                source != null &&
                source.nodeIds.isNotEmpty() &&
                edge.sourceNodeId !in source.nodeIds
            ) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_EDGE_NODE_MISSING",
                        ProtoSeverity.WARNING,
                        "Edge " + edge.id + " source node " + edge.sourceNodeId + " is not on screen " +
                            edge.fromScreenId,
                        screenId = edge.fromScreenId,
                        edgeId = edge.id,
                    )
            }
            for (action in edge.actions) {
                for (target in action.navigationTargets()) {
                    if (graph.screen(target) == null) {
                        diagnostics +=
                            ProtoDiagnostic(
                                "PROTO_ACTION_TARGET_MISSING",
                                ProtoSeverity.ERROR,
                                "Action on edge " + edge.id + " targets missing screen " + target,
                                edgeId = edge.id,
                            )
                    }
                }
            }
        }
        val duplicateEdges = graph.edges.groupBy { Triple(it.fromScreenId, it.toScreenId, it.sourceNodeId) }
        for ((key, group) in duplicateEdges) {
            if (group.size > 1 && key.third != null) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_EDGE_DUPLICATED",
                        ProtoSeverity.WARNING,
                        "Node " + key.third + " has " + group.size + " edges to " + key.second,
                    )
            }
        }
        return diagnostics
    }

    private fun checkVariables(graph: ProtoGraph): List<ProtoDiagnostic> {
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        val seen = mutableSetOf<String>()
        for (variable in graph.variables) {
            if (!variable.hasValidName()) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_VARIABLE_NAME",
                        ProtoSeverity.ERROR,
                        "Variable name is not a valid identifier: " + variable.name,
                    )
            }
            if (!seen.add(variable.name)) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_VARIABLE_DUPLICATE",
                        ProtoSeverity.ERROR,
                        "Duplicate variable " + variable.name,
                    )
            }
        }
        val used =
            graph.edges.flatMap { guardVariables(it.guard) }.toSet() +
                graph.edges.flatMap { edge -> edge.actions.flatMap { it.touchedVariables() } }.toSet()
        for (variable in graph.variables) {
            if (variable.name !in used) {
                diagnostics +=
                    ProtoDiagnostic(
                        "PROTO_VARIABLE_UNUSED",
                        ProtoSeverity.INFO,
                        "Variable " + variable.name + " is never read or written",
                    )
            }
        }
        return diagnostics
    }

    private fun checkReachability(graph: ProtoGraph): List<ProtoDiagnostic> {
        val diagnostics = mutableListOf<ProtoDiagnostic>()
        val report = ProtoGraphAnalysis.report(graph)
        for (screenId in report.unreachable.sorted()) {
            diagnostics +=
                ProtoDiagnostic(
                    "PROTO_SCREEN_UNREACHABLE",
                    ProtoSeverity.WARNING,
                    "Screen " + screenId + " is unreachable from the entry",
                    screenId = screenId,
                )
        }
        for (screenId in report.deadEnds.sorted()) {
            diagnostics +=
                ProtoDiagnostic(
                    "PROTO_SCREEN_DEAD_END",
                    ProtoSeverity.INFO,
                    "Screen " + screenId + " has no outgoing edge and is not terminal",
                    screenId = screenId,
                )
        }
        return diagnostics
    }
}

/**
 * Renders a graph as a Mermaid flowchart for documentation.
 */
public fun ProtoGraph.toMermaid(): String {
    val builder = StringBuilder()
    builder.append("flowchart TD\n")
    for (screen in screens) {
        builder
            .append("    ")
            .append(mermaidId(screen.screenId))
            .append("[\"")
            .append(screen.name.replace("\"", "'"))
            .append("\"]\n")
    }
    for (edge in edges) {
        builder.append("    ").append(mermaidId(edge.fromScreenId)).append(" -->")
        val label = edge.label.ifEmpty { edge.actionName }
        if (label.isNotEmpty() || edge.isGuarded()) {
            builder.append("|").append(label.replace("|", "/"))
            if (edge.isGuarded()) builder.append(" [").append(edge.guard.replace("|", "/")).append("]")
            builder.append("|")
        }
        builder.append(" ").append(mermaidId(edge.toScreenId)).append('\n')
    }
    return builder.toString()
}

/**
 * Renders a graph as Graphviz DOT.
 */
public fun ProtoGraph.toDot(): String {
    val builder = StringBuilder()
    builder.append("digraph prototype {\n")
    for (screen in screens) {
        builder
            .append("    \"")
            .append(screen.screenId)
            .append("\" [label=\"")
            .append(screen.name.replace("\"", "'"))
            .append("\"];\n")
    }
    for (edge in edges) {
        builder
            .append("    \"")
            .append(edge.fromScreenId)
            .append("\" -> \"")
            .append(edge.toScreenId)
            .append("\"")
        if (edge.label.isNotEmpty()) {
            builder.append(" [label=\"").append(edge.label.replace("\"", "'")).append("\"]")
        }
        builder.append(";\n")
    }
    builder.append("}\n")
    return builder.toString()
}

private fun mermaidId(id: String): String =
    id
        .map {
            if (it.isLetterOrDigit() ||
                it == '_'
            ) {
                it
            } else {
                '_'
            }
        }.joinToString("")
