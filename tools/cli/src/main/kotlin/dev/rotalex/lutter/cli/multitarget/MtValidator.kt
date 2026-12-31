package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/** Options controlling document validation. */
public data class MtValidationOptions(
    /** Treat warnings as errors for the exit code. */
    val strict: Boolean = false,
    /** Target the document is validated for, when known. */
    val target: MtTarget? = null,
    /** Maximum nodes allowed in one document. */
    val maxNodes: Int = 10000,
    /** Maximum tree depth allowed. */
    val maxDepth: Int = 64,
    /** Require at least one screen. */
    val requireScreens: Boolean = true,
)

/** Summary counts derived from a validation run. */
public data class MtValidationReport(
    /** All diagnostics, errors first then warnings then info, stable by path. */
    val diagnostics: List<CliDiagnostic>,
    /** Number of error diagnostics. */
    val errors: Int,
    /** Number of warning diagnostics. */
    val warnings: Int,
    /** Number of info diagnostics. */
    val infos: Int,
    /** Total nodes inspected. */
    val nodeCount: Int,
    /** Screens inspected. */
    val screenCount: Int,
) {
    /** True when validation passes under [strict] rules. */
    public fun passes(strict: Boolean): Boolean = errors == 0 && (!strict || warnings == 0)

    /** JSON form of the report without the diagnostics list. */
    public fun summaryJson(): CliJson =
        cliJsonObj(
            "errors" to errors.toCliJson(),
            "warnings" to warnings.toCliJson(),
            "infos" to infos.toCliJson(),
            "nodes" to nodeCount.toCliJson(),
            "screens" to screenCount.toCliJson(),
        )
}

/**
 * Whole-document validation on top of the per-kind and per-prop rules:
 * identity uniqueness, screen and route sanity, theme token references,
 * component references, resource references, binding paths, size limits
 * and target specific losses that are knowable without a backend.
 */
public object MtValidator {
    /** Validates a document and returns the full report. */
    public fun validate(
        document: MtDocument,
        options: MtValidationOptions = MtValidationOptions(),
    ): MtValidationReport {
        val diagnostics = mutableListOf<CliDiagnostic>()
        checkDocumentHeader(document, options, diagnostics)
        checkTheme(document, diagnostics)
        checkResources(document, diagnostics)
        val componentNames = checkComponents(document, diagnostics)
        val screenIds = mutableSetOf<String>()
        val routes = mutableMapOf<String, String>()
        var nodeCount = 0
        document.screens.forEachIndexed { index, screen ->
            val path = "screens[$index]"
            if (!screenIds.add(screen.id.value)) {
                diagnostics += error("MT3001", "Duplicate screen id '${screen.id.value}'", path)
            }
            if (screen.name.isBlank()) {
                diagnostics += error("MT3002", "Screen name must not be blank", path)
            }
            if (screen.route.isNotEmpty()) {
                if (!MtPropRules.isRoute(screen.route)) {
                    diagnostics +=
                        error(
                            "MT3003",
                            "Screen route '${screen.route}' must start with / and contain no spaces",
                            path,
                        )
                }
                val previous = routes.put(screen.route, screen.name)
                if (previous != null) {
                    diagnostics +=
                        error(
                            "MT3004",
                            "Route '${screen.route}' is used by both '$previous' and '${screen.name}'",
                            path,
                        )
                }
            }
            nodeCount +=
                checkTree(
                    screen.root,
                    "$path.root",
                    document,
                    componentNames,
                    options,
                    diagnostics,
                )
        }
        if (nodeCount > options.maxNodes) {
            diagnostics +=
                error(
                    "MT3005",
                    "Document has $nodeCount nodes, over the limit of ${options.maxNodes}",
                    "$",
                )
        }
        options.target?.let { target ->
            checkTargetFit(document, target, diagnostics)
        }
        val sorted =
            diagnostics.sortedWith(
                compareBy<CliDiagnostic> { severityRank(it.severity) }
                    .thenBy { it.path }
                    .thenBy { it.code },
            )
        return MtValidationReport(
            diagnostics = sorted,
            errors = sorted.count { it.severity == CliSeverity.ERROR },
            warnings = sorted.count { it.severity == CliSeverity.WARNING },
            infos = sorted.count { it.severity == CliSeverity.INFO },
            nodeCount = nodeCount,
            screenCount = document.screens.size,
        )
    }

    private fun severityRank(severity: CliSeverity): Int =
        when (severity) {
            CliSeverity.ERROR -> 0
            CliSeverity.WARNING -> 1
            CliSeverity.INFO -> 2
        }

    private fun error(
        code: String,
        message: String,
        path: String,
    ): CliDiagnostic = CliDiagnostic(code, CliSeverity.ERROR, message, path)

    private fun warning(
        code: String,
        message: String,
        path: String,
    ): CliDiagnostic = CliDiagnostic(code, CliSeverity.WARNING, message, path)

    private fun checkDocumentHeader(
        document: MtDocument,
        options: MtValidationOptions,
        out: MutableList<CliDiagnostic>,
    ) {
        if (document.id.value.isBlank()) {
            out += error("MT3010", "Document id must not be blank", "$")
        }
        if (document.name.isBlank()) {
            out += error("MT3011", "Document name must not be blank", "$")
        }
        if (document.schemaVersion < 1) {
            out += error("MT3012", "Schema version must be at least 1", "$")
        }
        if (options.requireScreens && document.screens.isEmpty()) {
            out += error("MT3013", "Document has no screens", "$")
        }
        val screenNames = mutableSetOf<String>()
        for (screen in document.screens) {
            if (!screenNames.add(screen.name.lowercase())) {
                out += warning("MT3014", "Duplicate screen name '${screen.name}'", "$")
            }
        }
    }

    private fun checkTheme(
        document: MtDocument,
        out: MutableList<CliDiagnostic>,
    ) {
        if (document.theme.name.isBlank()) {
            out += warning("MT3020", "Theme name is blank", "theme")
        }
        for ((name, value) in document.theme.tokens) {
            if (!isTokenName(name)) {
                out +=
                    error(
                        "MT3021",
                        "Theme token name '$name' must be dotted camelCase such as color.onSurface",
                        "theme.tokens",
                    )
            }
            if (value is MtValue.TokenRef && value.name !in document.theme.tokens) {
                out +=
                    error(
                        "MT3022",
                        "Theme token '$name' references unknown token '${value.name}'",
                        "theme.tokens",
                    )
            }
            if (value is MtValue.Color && (value.argb < 0 || value.argb > 0xFFFFFFFFL)) {
                out += error("MT3023", "Theme token '$name' color is outside the ARGB range", "theme.tokens")
            }
        }
        val referenced = mutableSetOf<String>()

        fun collect(node: MtNode) {
            for (prop in node.props) collectTokens(prop.value, referenced)
            node.children.forEach { collect(it) }
        }
        document.screens.forEach { collect(it.root) }
        document.components.forEach { collect(it.root) }
        for (name in document.theme.tokens.keys) {
            if (name !in referenced) {
                out +=
                    CliDiagnostic(
                        "MT3024",
                        CliSeverity.INFO,
                        "Theme token '$name' is never referenced",
                        "theme.tokens",
                    )
            }
        }
    }

    private fun collectTokens(
        value: MtValue,
        into: MutableSet<String>,
    ) {
        when (value) {
            is MtValue.TokenRef -> into += value.name
            is MtValue.ListValue -> value.items.forEach { collectTokens(it, into) }
            is MtValue.MapValue -> value.entries.values.forEach { collectTokens(it, into) }
            else -> Unit
        }
    }

    /**
     * True when a theme token name is dotted camelCase segments, matching
     * the canonical token names of the model such as color.onSurface and
     * type.bodyLarge.size: every segment starts with a lowercase letter and
     * continues with letters, digits, '-' or '_'.
     */
    public fun isTokenName(name: String): Boolean {
        if (name.isEmpty()) return false
        return name.split('.').all { segment ->
            segment.isNotEmpty() &&
                segment.first().isLowerCase() &&
                segment.all { it.isLetterOrDigit() || it == '-' || it == '_' }
        }
    }

    private fun checkResources(
        document: MtDocument,
        out: MutableList<CliDiagnostic>,
    ) {
        val ids = mutableSetOf<String>()
        val names = mutableSetOf<String>()
        document.resources.forEachIndexed { index, resource ->
            val path = "resources[$index]"
            if (!ids.add(resource.id.value)) {
                out += error("MT3030", "Duplicate resource id '${resource.id.value}'", path)
            }
            if (!names.add(resource.name)) {
                out += warning("MT3031", "Duplicate resource name '${resource.name}'", path)
            }
            if (resource.kind.isBlank()) {
                out += error("MT3032", "Resource kind must not be blank", path)
            }
            if (resource.value.isBlank()) {
                out += error("MT3033", "Resource '${resource.name}' has a blank value", path)
            }
        }
    }

    private fun checkComponents(
        document: MtDocument,
        out: MutableList<CliDiagnostic>,
    ): Set<String> {
        val names = mutableSetOf<String>()
        val ids = mutableSetOf<String>()
        document.components.forEachIndexed { index, component ->
            val path = "components[$index]"
            if (!ids.add(component.id.value)) {
                out += error("MT3040", "Duplicate component id '${component.id.value}'", path)
            }
            if (!names.add(component.name)) {
                out += error("MT3041", "Duplicate component name '${component.name}'", path)
            }
            if (!MtPropRules.isIdentifier(component.name)) {
                out +=
                    warning(
                        "MT3042",
                        "Component name '${component.name}' is not an identifier; backends may rename it",
                        path,
                    )
            }
            val paramNames = mutableSetOf<String>()
            for (param in component.params) {
                if (!paramNames.add(param.name)) {
                    out +=
                        error(
                            "MT3043",
                            "Duplicate param '${param.name}' on component '${component.name}'",
                            path,
                        )
                }
                if (param.required && param.default != null) {
                    out +=
                        warning(
                            "MT3044",
                            "Param '${param.name}' is required but also has a default",
                            path,
                        )
                }
                if (param.type.isBlank()) {
                    out += error("MT3045", "Param '${param.name}' has a blank type", path)
                }
            }
            checkTree(
                component.root,
                "$path.root",
                document,
                emptySet(),
                MtValidationOptions(requireScreens = false),
                out,
                checkComponentRefs = false,
            )
        }
        return names
    }

    private fun checkTree(
        root: MtNode,
        rootPath: String,
        document: MtDocument,
        componentNames: Set<String>,
        options: MtValidationOptions,
        out: MutableList<CliDiagnostic>,
        checkComponentRefs: Boolean = true,
    ): Int {
        var count = 0
        val ids = mutableSetOf<String>()

        fun visit(
            node: MtNode,
            path: String,
            depth: Int,
        ) {
            count++
            if (depth > options.maxDepth) {
                out +=
                    CliDiagnostic(
                        "MT3050",
                        CliSeverity.ERROR,
                        "Tree depth exceeds ${options.maxDepth} at ${node.kind}",
                        path,
                        node.id.value,
                    )
                return
            }
            if (node.id.value.isBlank()) {
                out += CliDiagnostic("MT3051", CliSeverity.ERROR, "Node id must not be blank", path)
            } else if (!ids.add(node.id.value)) {
                out +=
                    CliDiagnostic(
                        "MT3052",
                        CliSeverity.ERROR,
                        "Duplicate node id '${node.id.value}' in this tree",
                        path,
                        node.id.value,
                    )
            }
            MtKindRules.check(node, path, out)
            MtPropRules.checkNode(node, path, out)
            for (prop in node.props) {
                checkValueRefs(prop.value, path, node, document, out)
            }
            if (checkComponentRefs && node.kind == "ComponentInstance") {
                val name = node.textProp("label")
                if (name.isNotBlank() && name !in componentNames) {
                    out +=
                        CliDiagnostic(
                            "MT3053",
                            CliSeverity.ERROR,
                            "ComponentInstance references unknown component '$name'",
                            path,
                            node.id.value,
                        )
                }
            }
            val route = node.textProp("route")
            if (route.isNotEmpty() && document.screens.none { it.route == route }) {
                out +=
                    CliDiagnostic(
                        "MT3054",
                        CliSeverity.WARNING,
                        "Route '$route' does not match any screen route",
                        path,
                        node.id.value,
                    )
            }
            node.children.forEachIndexed { index, child ->
                visit(child, "$path.children[$index]", depth + 1)
            }
        }
        visit(root, rootPath, 1)
        return count
    }

    private fun checkValueRefs(
        value: MtValue,
        path: String,
        node: MtNode,
        document: MtDocument,
        out: MutableList<CliDiagnostic>,
    ) {
        when (value) {
            is MtValue.TokenRef -> {
                if (value.name !in document.theme.tokens) {
                    out +=
                        CliDiagnostic(
                            "MT3060",
                            CliSeverity.ERROR,
                            "Token reference '${value.name}' is not defined in theme '${document.theme.name}'",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.Binding -> {
                if (!isBindingPath(value.path)) {
                    out +=
                        CliDiagnostic(
                            "MT3061",
                            CliSeverity.ERROR,
                            "Binding path '${value.path}' must be dotted identifiers such as user.name",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.ListValue -> {
                value.items.forEach { checkValueRefs(it, path, node, document, out) }
            }

            is MtValue.MapValue -> {
                value.entries.values.forEach {
                    checkValueRefs(it, path, node, document, out)
                }
            }

            else -> {
                Unit
            }
        }
    }

    /** True when a binding path is dotted identifiers with optional indexes. */
    public fun isBindingPath(path: String): Boolean {
        if (path.isEmpty()) return false
        return path.split('.').all { segment ->
            val name = segment.substringBefore('[')
            val indexPart = segment.removePrefix(name)
            MtPropRules.isIdentifier(name) &&
                (
                    indexPart.isEmpty() ||
                        (
                            indexPart.startsWith("[") &&
                                indexPart.endsWith("]") &&
                                indexPart.drop(1).dropLast(1).toIntOrNull() != null
                        )
                )
        }
    }

    private fun checkTargetFit(
        document: MtDocument,
        target: MtTarget,
        out: MutableList<CliDiagnostic>,
    ) {
        val kinds = mutableSetOf<String>()

        fun collect(node: MtNode) {
            kinds += node.kind
            node.children.forEach { collect(it) }
        }
        document.screens.forEach { collect(it.root) }
        val losses = MtTargetLosses.lossesFor(target, kinds)
        for (loss in losses) {
            out +=
                CliDiagnostic(
                    "MT3070",
                    CliSeverity.WARNING,
                    "Target ${MtTargets.idOf(target)}: $loss",
                    "$",
                )
        }
    }
}

/** Known fidelity losses per target, surfaced before generation. */
public object MtTargetLosses {
    private val byTarget: Map<MtTarget, Map<String, String>> =
        mapOf(
            MtTarget.HTML_CSS to
                mapOf(
                    "Fab" to "floating action button becomes a fixed positioned link",
                    "Dialog" to "dialog is rendered as a static section without modality",
                    "Tabs" to "tabs need JavaScript for switching; static output shows the first tab",
                    "Slider" to "slider is a plain range input without value bubble",
                    "Switch" to "switch is a styled checkbox",
                ),
            MtTarget.ANDROID_XML to
                mapOf(
                    "Grid" to "grid becomes a RecyclerView with a grid layout manager",
                    "Conditional" to "conditional branches become visibility toggles",
                    "Repeat" to "repeat becomes a RecyclerView adapter",
                    "Tabs" to "tabs require a TabLayout plus ViewPager2 wiring",
                ),
            MtTarget.SWIFTUI to
                mapOf(
                    "BottomBar" to "bottom bar becomes a TabView tab bar",
                    "Fab" to "floating action button becomes an overlay button",
                ),
            MtTarget.REACT_NATIVE to
                mapOf(
                    "Grid" to "grid becomes a FlatList with numColumns",
                    "Dialog" to "dialog becomes a Modal component",
                ),
            MtTarget.FLUTTER to
                mapOf(
                    "Scaffold" to "scaffold slots map to Scaffold parameters; extra slots are dropped",
                ),
            MtTarget.COMPOSE_MP to
                mapOf(
                    "Dialog" to "dialog uses AlertDialog on Android and Dialog on desktop",
                ),
            MtTarget.REACT_WEB to
                mapOf(
                    "Fab" to "floating action button becomes a fixed positioned button",
                    "BottomBar" to "bottom bar becomes a nav landmark",
                ),
        )

    /** Loss messages for the kinds present in a document for one target. */
    public fun lossesFor(
        target: MtTarget,
        kinds: Set<String>,
    ): List<String> {
        val table = byTarget[target] ?: return emptyList()
        return kinds.sorted().mapNotNull { kind -> table[kind]?.let { "$kind: $it" } }
    }

    /** Every documented loss for one target, kind to message. */
    public fun allFor(target: MtTarget): Map<String, String> = byTarget[target] ?: emptyMap()
}

/** Structural statistics about a document, used by show and stats commands. */
public data class MtDocumentStats(
    /** Number of screens. */
    val screens: Int,
    /** Number of components. */
    val components: Int,
    /** Number of resources. */
    val resources: Int,
    /** Total nodes across screens. */
    val nodes: Int,
    /** Deepest tree depth across screens. */
    val maxDepth: Int,
    /** Node count per kind, sorted by kind name. */
    val kinds: Map<String, Int>,
    /** Routes declared by screens. */
    val routes: List<String>,
    /** Theme token count. */
    val tokens: Int,
) {
    /** JSON form of the statistics. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "screens" to screens.toCliJson(),
            "components" to components.toCliJson(),
            "resources" to resources.toCliJson(),
            "nodes" to nodes.toCliJson(),
            "maxDepth" to maxDepth.toCliJson(),
            "kinds" to CliJson.Obj(kinds.mapValues { it.value.toCliJson() }),
            "routes" to cliJsonStrings(routes),
            "tokens" to tokens.toCliJson(),
        )

    /** Human key/value rendering. */
    public fun renderHuman(): String =
        CliTable.keyValues(
            listOf(
                "screens" to screens.toString(),
                "components" to components.toString(),
                "resources" to resources.toString(),
                "nodes" to nodes.toString(),
                "maxDepth" to maxDepth.toString(),
                "tokens" to tokens.toString(),
                "routes" to routes.joinToString(", ").ifEmpty { "-" },
                "kinds" to kinds.entries.joinToString(", ") { "${it.key}=${it.value}" }.ifEmpty { "-" },
            ),
        )

    /** Computes statistics for a document. */
    public companion object {
        /** Computes statistics for [document]. */
        public fun of(document: MtDocument): MtDocumentStats {
            val kinds = sortedMapOf<String, Int>()
            var nodes = 0
            var depth = 0

            fun visit(node: MtNode) {
                nodes++
                kinds[node.kind] = (kinds[node.kind] ?: 0) + 1
                node.children.forEach { visit(it) }
            }
            for (screen in document.screens) {
                visit(screen.root)
                depth = maxOf(depth, screen.root.maxDepth())
            }
            return MtDocumentStats(
                screens = document.screens.size,
                components = document.components.size,
                resources = document.resources.size,
                nodes = nodes,
                maxDepth = depth,
                kinds = kinds,
                routes = document.screens.map { it.route }.filter { it.isNotEmpty() },
                tokens = document.theme.tokens.size,
            )
        }
    }
}
