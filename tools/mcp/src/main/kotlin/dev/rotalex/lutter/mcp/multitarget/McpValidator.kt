package dev.rotalex.lutter.mcp.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/** One diagnostic produced by the MCP-side validator. */
public data class McpDiagnostic(
    /** Stable code shared with the CLI catalog, such as MT1003. */
    val code: String,
    /** Severity label: info, warning or error. */
    val severity: String,
    /** Human readable message. */
    val message: String,
    /** Document path of the offending element. */
    val path: String = "",
    /** Node id when applicable. */
    val nodeId: String? = null,
) {
    /** JSON form. */
    public fun toJson(): McpJson =
        mcpJsonObj(
            "code" to code.toMcpJson(),
            "severity" to severity.toMcpJson(),
            "message" to message.toMcpJson(),
            "path" to path.takeIf { it.isNotEmpty() }?.toMcpJson(),
            "nodeId" to nodeId?.toMcpJson(),
        )
}

/** Validation summary returned by validate and diagnose tools. */
public data class McpValidationReport(
    /** Diagnostics, errors first. */
    val diagnostics: List<McpDiagnostic>,
    /** Error count. */
    val errors: Int,
    /** Warning count. */
    val warnings: Int,
    /** Info count. */
    val infos: Int,
    /** Nodes inspected. */
    val nodeCount: Int,
) {
    /** True when the document passes under strict rules. */
    public fun passes(strict: Boolean): Boolean = errors == 0 && (!strict || warnings == 0)

    /** JSON summary without diagnostics. */
    public fun summaryJson(): McpJson =
        mcpJsonObj(
            "errors" to errors.toMcpJson(),
            "warnings" to warnings.toMcpJson(),
            "infos" to infos.toMcpJson(),
            "nodes" to nodeCount.toMcpJson(),
        )
}

/** Static description of a node kind for list_kinds. */
public data class McpKindInfo(
    /** Kind name. */
    val kind: String,
    /** Category. */
    val category: String,
    /** Whether children are allowed. */
    val container: Boolean,
    /** Required props. */
    val requiredProps: List<String>,
    /** Description. */
    val description: String,
) {
    /** JSON form. */
    public fun toJson(): McpJson =
        mcpJsonObj(
            "kind" to kind.toMcpJson(),
            "category" to category.toMcpJson(),
            "container" to container.toMcpJson(),
            "requiredProps" to mcpJsonStrings(requiredProps),
            "description" to description.toMcpJson(),
        )
}

/**
 * Self-contained document validator for the MCP server.
 *
 * It mirrors the CLI diagnostic codes for the checks that matter to an
 * agent deciding whether generation is safe: unknown kinds and props,
 * required props, leaf children, duplicate ids, token and component
 * references, routes, ranges and accessibility labels.
 */
public object McpValidator {
    /** Kinds that may contain children. */
    public val containerKinds: Set<String> =
        setOf(
            "Column",
            "Row",
            "Box",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Dialog",
            "Scaffold",
            "Scroll",
            "Grid",
            "Conditional",
            "Repeat",
        )

    /** Every known kind with its category and required props. */
    public val kinds: List<McpKindInfo> =
        listOf(
            McpKindInfo("Column", "layout", true, emptyList(), "Vertical stack of children."),
            McpKindInfo("Row", "layout", true, emptyList(), "Horizontal stack of children."),
            McpKindInfo("Box", "layout", true, emptyList(), "Overlapping stack."),
            McpKindInfo("Text", "content", false, listOf("text"), "Static or bound text."),
            McpKindInfo("Button", "action", false, listOf("label"), "Tappable button."),
            McpKindInfo("Image", "content", false, listOf("src"), "Image from a source."),
            McpKindInfo("Icon", "content", false, listOf("icon"), "Named icon glyph."),
            McpKindInfo("TextField", "input", false, emptyList(), "Text input."),
            McpKindInfo("Switch", "input", false, emptyList(), "Boolean switch."),
            McpKindInfo("Checkbox", "input", false, emptyList(), "Boolean checkbox."),
            McpKindInfo("Slider", "input", false, emptyList(), "Numeric range slider."),
            McpKindInfo("Card", "container", true, emptyList(), "Elevated surface."),
            McpKindInfo("List", "container", true, emptyList(), "Scrollable list."),
            McpKindInfo("ListItem", "container", true, emptyList(), "One list row."),
            McpKindInfo("TopBar", "chrome", true, emptyList(), "Top application bar."),
            McpKindInfo("BottomBar", "chrome", true, emptyList(), "Bottom navigation bar."),
            McpKindInfo("Tabs", "chrome", true, emptyList(), "Tab strip."),
            McpKindInfo("Chip", "action", false, listOf("label"), "Selectable chip."),
            McpKindInfo("Fab", "action", false, emptyList(), "Floating action button."),
            McpKindInfo("Dialog", "overlay", true, emptyList(), "Modal dialog."),
            McpKindInfo("Spacer", "layout", false, emptyList(), "Fixed empty space."),
            McpKindInfo("Divider", "content", false, emptyList(), "Separating line."),
            McpKindInfo("Progress", "content", false, emptyList(), "Progress indicator."),
            McpKindInfo("Avatar", "content", false, emptyList(), "Circular avatar."),
            McpKindInfo("Badge", "content", false, emptyList(), "Count or status badge."),
            McpKindInfo("Scaffold", "chrome", true, emptyList(), "Screen scaffold with slots."),
            McpKindInfo("Scroll", "container", true, emptyList(), "Scrollable region."),
            McpKindInfo("Grid", "layout", true, emptyList(), "Two dimensional grid."),
            McpKindInfo("ComponentInstance", "component", false, listOf("label"), "Declared component instance."),
            McpKindInfo("Conditional", "logic", true, emptyList(), "Conditional branch."),
            McpKindInfo("Repeat", "logic", true, emptyList(), "Repeated template."),
        )

    private val kindByName: Map<String, McpKindInfo> = kinds.associateBy { it.kind }

    /** Common props accepted on nodes. */
    public val knownProps: Set<String> =
        setOf(
            "text",
            "label",
            "placeholder",
            "color",
            "background",
            "fontSize",
            "fontWeight",
            "padding",
            "margin",
            "gap",
            "width",
            "height",
            "fillMaxWidth",
            "fillMaxHeight",
            "alignment",
            "arrangement",
            "cornerRadius",
            "elevation",
            "enabled",
            "visible",
            "contentDescription",
            "onClick",
            "route",
            "src",
            "icon",
            "checked",
            "value",
            "min",
            "max",
        )

    /** Validates a document, optionally for one target. */
    public fun validate(
        document: MtDocument,
        target: MtTarget? = null,
    ): McpValidationReport {
        val diagnostics = mutableListOf<McpDiagnostic>()
        if (document.id.value.isBlank()) {
            diagnostics += error("MT3010", "Document id must not be blank", "$")
        }
        if (document.name.isBlank()) {
            diagnostics += error("MT3011", "Document name must not be blank", "$")
        }
        if (document.screens.isEmpty()) {
            diagnostics += error("MT3013", "Document has no screens", "$")
        }
        val componentNames = document.components.map { it.name }.toSet()
        if (componentNames.size != document.components.size) {
            diagnostics += error("MT3041", "Duplicate component name", "components")
        }
        val screenIds = mutableSetOf<String>()
        val routes = mutableSetOf<String>()
        var nodeCount = 0
        document.screens.forEachIndexed { index, screen ->
            val path = "screens[$index]"
            if (!screenIds.add(screen.id.value)) {
                diagnostics += error("MT3001", "Duplicate screen id '${screen.id.value}'", path)
            }
            if (screen.route.isNotEmpty()) {
                if (!isRoute(screen.route)) {
                    diagnostics += error("MT3003", "Malformed screen route '${screen.route}'", path)
                }
                if (!routes.add(screen.route)) {
                    diagnostics += error("MT3004", "Duplicate route '${screen.route}'", path)
                }
            }
            nodeCount += checkTree(screen.root, "$path.root", document, componentNames, diagnostics)
        }
        document.components.forEachIndexed { index, component ->
            checkTree(
                component.root,
                "components[$index].root",
                document,
                emptySet(),
                diagnostics,
                checkComponentRefs = false,
            )
        }
        if (target != null) {
            val usedKinds = mutableSetOf<String>()

            fun collect(node: MtNode) {
                usedKinds += node.kind
                node.children.forEach { collect(it) }
            }
            document.screens.forEach { collect(it.root) }
            for (loss in McpTargets.lossesFor(target, usedKinds)) {
                diagnostics +=
                    McpDiagnostic(
                        "MT3070",
                        "warning",
                        "Target ${McpTargets.idOf(target)}: $loss",
                        "$",
                    )
            }
        }
        val sorted =
            diagnostics.sortedWith(
                compareBy<McpDiagnostic> { severityRank(it.severity) }
                    .thenBy { it.path }
                    .thenBy { it.code },
            )
        return McpValidationReport(
            diagnostics = sorted,
            errors = sorted.count { it.severity == "error" },
            warnings = sorted.count { it.severity == "warning" },
            infos = sorted.count { it.severity == "info" },
            nodeCount = nodeCount,
        )
    }

    private fun severityRank(severity: String): Int =
        when (severity) {
            "error" -> 0
            "warning" -> 1
            else -> 2
        }

    private fun error(
        code: String,
        message: String,
        path: String,
    ): McpDiagnostic = McpDiagnostic(code, "error", message, path)

    private fun warning(
        code: String,
        message: String,
        path: String,
    ): McpDiagnostic = McpDiagnostic(code, "warning", message, path)

    private fun checkTree(
        root: MtNode,
        rootPath: String,
        document: MtDocument,
        componentNames: Set<String>,
        out: MutableList<McpDiagnostic>,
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
            if (depth > 64) {
                out += McpDiagnostic("MT3050", "error", "Tree depth exceeds 64", path, node.id.value)
                return
            }
            if (node.id.value.isBlank()) {
                out += McpDiagnostic("MT3051", "error", "Node id must not be blank", path)
            } else if (!ids.add(node.id.value)) {
                out +=
                    McpDiagnostic(
                        "MT3052",
                        "error",
                        "Duplicate node id '${node.id.value}' in this tree",
                        path,
                        node.id.value,
                    )
            }
            val info = kindByName[node.kind]
            if (info == null) {
                out +=
                    McpDiagnostic(
                        "MT1001",
                        "error",
                        "Unknown node kind '${node.kind}'",
                        path,
                        node.id.value,
                    )
            } else {
                for (required in info.requiredProps) {
                    if (node.prop(required) == null) {
                        out +=
                            McpDiagnostic(
                                "MT1003",
                                "error",
                                "${node.kind} requires prop '$required'",
                                path,
                                node.id.value,
                            )
                    }
                }
                if (!info.container && node.children.isNotEmpty()) {
                    out +=
                        McpDiagnostic(
                            "MT1004",
                            "error",
                            "${node.kind} cannot contain children but has ${node.children.size}",
                            path,
                            node.id.value,
                        )
                }
                if (info.container && node.children.isEmpty()) {
                    out +=
                        McpDiagnostic(
                            "MT1007",
                            "warning",
                            "${node.kind} has no children and will render as empty space",
                            path,
                            node.id.value,
                        )
                }
                if (info.category in setOf("action", "input") &&
                    node.textProp("label").isBlank() &&
                    node.textProp("contentDescription").isBlank()
                ) {
                    out +=
                        McpDiagnostic(
                            "MT1009",
                            "warning",
                            "Interactive ${node.kind} has no label or contentDescription",
                            path,
                            node.id.value,
                        )
                }
            }
            val seenProps = mutableSetOf<String>()
            for (prop in node.props) {
                if (!seenProps.add(prop.name)) {
                    out +=
                        McpDiagnostic(
                            "MT2001",
                            "error",
                            "Duplicate prop '${prop.name}' on ${node.kind}",
                            path,
                            node.id.value,
                        )
                }
                if (prop.name !in knownProps) {
                    out +=
                        McpDiagnostic(
                            "MT2002",
                            "warning",
                            "Unknown prop '${prop.name}' on ${node.kind}",
                            path,
                            node.id.value,
                        )
                }
                checkValue(prop.name, prop.value, path, node, document, out)
            }
            checkRange(node, path, out)
            if (checkComponentRefs && node.kind == "ComponentInstance") {
                val name = node.textProp("label")
                if (name.isNotBlank() && name !in componentNames) {
                    out +=
                        McpDiagnostic(
                            "MT3053",
                            "error",
                            "ComponentInstance references unknown component '$name'",
                            path,
                            node.id.value,
                        )
                }
            }
            node.children.forEachIndexed { index, child ->
                visit(child, "$path.children[$index]", depth + 1)
            }
        }
        visit(root, rootPath, 1)
        return count
    }

    private fun checkRange(
        node: MtNode,
        path: String,
        out: MutableList<McpDiagnostic>,
    ) {
        val min = (node.prop("min") as? MtValue.Number)?.value
        val max = (node.prop("max") as? MtValue.Number)?.value
        val value = (node.prop("value") as? MtValue.Number)?.value
        if (min != null && max != null && min > max) {
            out +=
                McpDiagnostic(
                    "MT1011",
                    "error",
                    "${node.kind} min $min is greater than max $max",
                    path,
                    node.id.value,
                )
        }
        if (value != null && min != null && value < min) {
            out +=
                McpDiagnostic(
                    "MT1012",
                    "error",
                    "${node.kind} value $value is below min $min",
                    path,
                    node.id.value,
                )
        }
        if (value != null && max != null && value > max) {
            out +=
                McpDiagnostic(
                    "MT1012",
                    "error",
                    "${node.kind} value $value is above max $max",
                    path,
                    node.id.value,
                )
        }
    }

    private fun checkValue(
        name: String,
        value: MtValue,
        path: String,
        node: MtNode,
        document: MtDocument,
        out: MutableList<McpDiagnostic>,
    ) {
        when (value) {
            is MtValue.TokenRef -> {
                if (value.name.isBlank()) {
                    out +=
                        McpDiagnostic(
                            "MT2004",
                            "error",
                            "Prop '$name' has a blank token name",
                            path,
                            node.id.value,
                        )
                } else if (value.name !in document.theme.tokens) {
                    out +=
                        McpDiagnostic(
                            "MT3060",
                            "error",
                            "Token reference '${value.name}' is not defined in the theme",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.Binding -> {
                if (!isBindingPath(value.path)) {
                    out +=
                        McpDiagnostic(
                            "MT3061",
                            "error",
                            "Binding path '${value.path}' must be dotted identifiers",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.Number -> {
                if (!value.value.isFinite()) {
                    out +=
                        McpDiagnostic(
                            "MT2010",
                            "error",
                            "Prop '$name' must be a finite number",
                            path,
                            node.id.value,
                        )
                }
                if (name in setOf("padding", "margin", "gap", "width", "height", "cornerRadius", "elevation") &&
                    value.value < 0
                ) {
                    out +=
                        McpDiagnostic(
                            "MT2011",
                            "error",
                            "Prop '$name' value ${value.value} is below the minimum 0",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.Text -> {
                if (name == "onClick" && !isIdentifier(value.value)) {
                    out +=
                        McpDiagnostic(
                            "MT2006",
                            "error",
                            "Action name '${value.value}' must be an identifier",
                            path,
                            node.id.value,
                        )
                }
                if (name == "route" && !isRoute(value.value)) {
                    out +=
                        McpDiagnostic(
                            "MT2007",
                            "error",
                            "Route '${value.value}' must start with / and contain no spaces",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.Color -> {
                if (value.argb < 0 || value.argb > 0xFFFFFFFFL) {
                    out +=
                        McpDiagnostic(
                            "MT2013",
                            "error",
                            "Prop '$name' color is outside the ARGB range",
                            path,
                            node.id.value,
                        )
                }
            }

            is MtValue.ListValue -> {
                value.items.forEach {
                    checkValue(name, it, path, node, document, out)
                }
            }

            is MtValue.MapValue -> {
                value.entries.values.forEach {
                    checkValue(name, it, path, node, document, out)
                }
            }

            else -> {
                Unit
            }
        }
    }

    /** True when text is an identifier. */
    public fun isIdentifier(text: String): Boolean =
        text.isNotEmpty() &&
            (text.first().isLetter() || text.first() == '_') &&
            text.all { it.isLetterOrDigit() || it == '_' }

    /** True when text is an absolute route. */
    public fun isRoute(text: String): Boolean =
        text.startsWith("/") && text.none { it.isWhitespace() } &&
            (text.length == 1 || !text.endsWith("/"))

    /** True when a binding path is dotted identifiers. */
    public fun isBindingPath(path: String): Boolean =
        path.isNotEmpty() && path.split('.').all { isIdentifier(it.substringBefore('[')) }
}

/** Target catalog for the MCP server, independent of the CLI module. */
public object McpTargets {
    /** Static description of one target. */
    public data class Info(
        /** Target enum value. */
        val target: MtTarget,
        /** Stable kebab-case id. */
        val id: String,
        /** Display name. */
        val displayName: String,
        /** Primary output language. */
        val language: String,
        /** Typical file extensions. */
        val extensions: List<String>,
        /** Accepted aliases. */
        val aliases: List<String>,
        /** Description. */
        val description: String,
        /** Capabilities. */
        val capabilities: List<String>,
        /** Limitations. */
        val limitations: List<String>,
    ) {
        /** JSON form. */
        public fun toJson(registered: Boolean): McpJson =
            mcpJsonObj(
                "target" to target.name.toMcpJson(),
                "id" to id.toMcpJson(),
                "name" to displayName.toMcpJson(),
                "language" to language.toMcpJson(),
                "extensions" to mcpJsonStrings(extensions),
                "aliases" to mcpJsonStrings(aliases),
                "description" to description.toMcpJson(),
                "capabilities" to mcpJsonStrings(capabilities),
                "limitations" to mcpJsonStrings(limitations),
                "backendRegistered" to registered.toMcpJson(),
            )
    }

    /** Every target description. */
    public val all: List<Info> =
        listOf(
            Info(
                MtTarget.COMPOSE_MP,
                "compose-mp",
                "Compose Multiplatform",
                "Kotlin",
                listOf("kt", "kts"),
                listOf("compose", "kmp", "cmp"),
                "Shared Compose UI for Android, desktop and iOS.",
                listOf("state-hoisting", "material3", "preview"),
                listOf("ios-specific-gestures"),
            ),
            Info(
                MtTarget.FLUTTER,
                "flutter",
                "Flutter",
                "Dart",
                listOf("dart"),
                listOf("dart"),
                "Flutter widget tree with Material widgets.",
                listOf("material", "cupertino", "hot-reload"),
                listOf("platform-channels"),
            ),
            Info(
                MtTarget.REACT_NATIVE,
                "react-native",
                "React Native",
                "TypeScript",
                listOf("tsx", "ts"),
                listOf("rn", "reactnative"),
                "React Native components with StyleSheet.",
                listOf("hooks", "navigation", "flatlist"),
                listOf("native-modules"),
            ),
            Info(
                MtTarget.REACT_WEB,
                "react-web",
                "React Web",
                "TypeScript",
                listOf("tsx", "ts", "css"),
                listOf("react", "web"),
                "React DOM components with CSS modules.",
                listOf("dom", "css", "aria"),
                listOf("server-components"),
            ),
            Info(
                MtTarget.HTML_CSS,
                "html-css",
                "HTML and CSS",
                "HTML",
                listOf("html", "css"),
                listOf("html", "css"),
                "Static semantic HTML with a stylesheet.",
                listOf("semantic", "responsive", "print"),
                listOf("interactivity"),
            ),
            Info(
                MtTarget.SWIFTUI,
                "swiftui",
                "SwiftUI",
                "Swift",
                listOf("swift"),
                listOf("swift"),
                "SwiftUI views for Apple platforms.",
                listOf("previews", "dynamic-type", "dark-mode"),
                listOf("uikit-interop"),
            ),
            Info(
                MtTarget.ANDROID_XML,
                "android-xml",
                "Android XML",
                "XML",
                listOf("xml"),
                listOf("android", "xml"),
                "Android view layouts and resources.",
                listOf("resources", "themes", "data-binding"),
                listOf("compose-interop"),
            ),
        )

    /** Description for a target. */
    public fun infoOf(target: MtTarget): Info = all.first { it.target == target }

    /** Stable id for a target. */
    public fun idOf(target: MtTarget): String = infoOf(target).id

    /** Every stable target id. */
    public fun allIds(): List<String> = all.map { it.id }

    /** Parses an id, alias or enum name, or null. */
    public fun parseOrNull(text: String): MtTarget? {
        val normalized =
            text
                .trim()
                .lowercase()
                .replace('_', '-')
                .replace(' ', '-')
        if (normalized.isEmpty()) return null
        for (info in all) {
            if (normalized == info.id || normalized in info.aliases) return info.target
            if (normalized ==
                info.target.name
                    .lowercase()
                    .replace('_', '-')
            ) {
                return info.target
            }
        }
        return null
    }

    /** Parses a target or throws a typed invalid-params error. */
    public fun parse(text: String): MtTarget =
        parseOrNull(text) ?: throw McpException(
            McpErrorKind.INVALID_PARAMS,
            "Unknown target '$text'",
            mcpJsonObj("knownTargets" to mcpJsonStrings(allIds())),
        )

    private val losses: Map<MtTarget, Map<String, String>> =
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
            MtTarget.REACT_WEB to
                mapOf(
                    "Fab" to "floating action button becomes a fixed positioned button",
                    "BottomBar" to "bottom bar becomes a nav landmark",
                ),
        )

    /** Fidelity loss messages for used kinds on one target. */
    public fun lossesFor(
        target: MtTarget,
        kinds: Set<String>,
    ): List<String> {
        val table = losses[target] ?: return emptyList()
        return kinds.sorted().mapNotNull { kind -> table[kind]?.let { "$kind: $it" } }
    }
}

/** Document statistics shared by several tools. */
public object McpDocumentStats {
    /** Computes statistics JSON for a document. */
    public fun of(document: MtDocument): McpJson {
        val kinds = sortedMapOf<String, Int>()
        var nodes = 0
        var depth = 0

        fun visit(
            node: MtNode,
            currentDepth: Int,
        ) {
            nodes++
            kinds[node.kind] = (kinds[node.kind] ?: 0) + 1
            depth = maxOf(depth, currentDepth)
            node.children.forEach { visit(it, currentDepth + 1) }
        }
        document.screens.forEach { visit(it.root, 1) }
        return mcpJsonObj(
            "screens" to document.screens.size.toMcpJson(),
            "components" to document.components.size.toMcpJson(),
            "resources" to document.resources.size.toMcpJson(),
            "nodes" to nodes.toMcpJson(),
            "maxDepth" to depth.toMcpJson(),
            "kinds" to McpJson.Obj(kinds.mapValues { it.value.toMcpJson() }),
            "routes" to
                mcpJsonStrings(
                    document.screens.map { it.route }.filter { it.isNotEmpty() },
                ),
            "tokens" to
                document.theme.tokens.size
                    .toMcpJson(),
        )
    }

    /** Counts nodes in a tree. */
    public fun countNodes(node: MtNode): Int = 1 + node.children.sumOf { countNodes(it) }
}
