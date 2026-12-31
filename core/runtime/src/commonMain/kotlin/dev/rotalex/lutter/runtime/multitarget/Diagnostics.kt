package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Runtime diagnostics and snapshot persistence. Diagnostics
 * cross-check the resolved tree against the document: unknown kinds
 * and actions, unresolved routes, duplicate ids and missing tokens.
 * Snapshots encode state plus navigation in a stable line format.
 *
 * Static checks over a resolved tree in document context.
 * Severity strings match the IR diagnostic convention.
 */
public object MtRuntimeDiagnostics {
    /**
     * Runs every check and returns diagnostics in tree order.
     */
    public fun check(
        root: MtResolvedNode,
        document: MtDocument,
        theme: MtThemeResolver,
        actions: MtActionExecutor = MtActionExecutor(),
    ): List<MtDiagnostic> {
        val out = mutableListOf<MtDiagnostic>()
        val seenIds = mutableSetOf<String>()
        val componentNames = document.components.map { it.name }.toSet()
        val navigator = MtNavigator(document)
        for (node in root.flatten()) {
            if (!seenIds.add(node.id.value)) {
                out +=
                    MtDiagnostic(
                        "duplicate-id",
                        "error",
                        "Duplicate node id " + node.id.value,
                        node.id,
                    )
            }
            if (!MtKinds.isKnown(node.kind)) {
                out +=
                    MtDiagnostic(
                        "unknown-kind",
                        "warning",
                        "Unknown node kind " + node.kind,
                        node.id,
                    )
            }
            val action = node.onClick
            if (action.isNotEmpty()) {
                for (parsed in MtAction.parseChain(action)) {
                    if (!actions.isKnown(parsed.verb)) {
                        out +=
                            MtDiagnostic(
                                "unknown-action",
                                "warning",
                                "Unknown action verb " + parsed.verb,
                                node.id,
                            )
                    }
                    if ((
                            parsed.verb == "navigate" ||
                                parsed.verb == "push" ||
                                parsed.verb == "replace" ||
                                parsed.verb == "tab"
                        ) &&
                        parsed.args.isNotEmpty() &&
                        !navigator.canNavigateTo(parsed.arg(0))
                    ) {
                        out +=
                            MtDiagnostic(
                                "unknown-route",
                                "error",
                                "Route does not resolve: " + parsed.arg(0),
                                node.id,
                            )
                    }
                }
            }
            if (node.hasProp("route") && !navigator.canNavigateTo(node.text("route"))) {
                out +=
                    MtDiagnostic(
                        "unknown-route",
                        "error",
                        "Route does not resolve: " + node.text("route"),
                        node.id,
                    )
            }
            for ((name, value) in node.props) {
                if (value is MtValue.TokenRef && theme.resolveToken(value.name) == null) {
                    out +=
                        MtDiagnostic(
                            "missing-token",
                            "warning",
                            "Prop " + name + " references missing token " + value.name,
                            node.id,
                        )
                }
            }
            if (node.kind == "Image" && node.text("src").isEmpty()) {
                out +=
                    MtDiagnostic(
                        "missing-src",
                        "warning",
                        "Image has no src",
                        node.id,
                    )
            }
            if (node.kind == "TextField" &&
                node.text("bind").isEmpty() &&
                node.text("value").isEmpty()
            ) {
                out +=
                    MtDiagnostic(
                        "unbound-field",
                        "info",
                        "TextField has neither bind nor value",
                        node.id,
                    )
            }
            if (node.kind == "ComponentInstance" &&
                node.text("component") !in componentNames
            ) {
                out +=
                    MtDiagnostic(
                        "unknown-component",
                        "error",
                        "Unknown component " + node.text("component"),
                        node.id,
                    )
            }
            if (node.spec.interactive &&
                node.onClick.isEmpty() &&
                !node.hasProp("route") &&
                node.text("bind").isEmpty() &&
                node.kind !in setOf("TextField", "Slider", "Switch", "Checkbox")
            ) {
                out +=
                    MtDiagnostic(
                        "dead-control",
                        "info",
                        node.kind + " has no action, route or binding",
                        node.id,
                    )
            }
        }
        return out
    }

    /**
     * Counts diagnostics by severity.
     */
    public fun summarize(diagnostics: List<MtDiagnostic>): Map<String, Int> =
        diagnostics.groupingBy { it.severity }.eachCount()
}

/**
 * Snapshot of runtime state for process death and restore:
 * state tree, navigation stack, theme name and viewport, encoded as
 * versioned lines. Values use a tagged text encoding.
 */
public object MtSnapshotCodec {
    /**
     * Current snapshot format version.
     */
    public const val VERSION: Int = 1

    /**
     * Encodes a runtime into snapshot lines.
     */
    public fun encode(runtime: MtRuntime): String {
        val out = StringBuilder()
        out.append("mt-snapshot ").append(VERSION).append('\n')
        out
            .append("theme ")
            .append(escapeMtText(runtime.theme.name))
            .append(' ')
            .append(if (runtime.theme.dark) "dark" else "light")
            .append('\n')
        out
            .append("viewport ")
            .append(formatMtNumber(runtime.viewport.width))
            .append(' ')
            .append(formatMtNumber(runtime.viewport.height))
            .append('\n')
        for (line in runtime.navigator.saveStack()) {
            out.append("nav ").append(escapeMtText(line)).append('\n')
        }
        val state = runtime.state.snapshot()
        for (path in state.leafPaths().sorted()) {
            if (path.isEmpty()) continue
            out
                .append("state ")
                .append(path)
                .append(' ')
                .append(encodeValue(state.readPath(path)))
                .append('\n')
        }
        return out.toString().trimEnd()
    }

    /**
     * Decodes snapshot lines into a runtime. Returns false
     *     when the header or version does not match.
     */
    public fun decode(
        text: String,
        runtime: MtRuntime,
    ): Boolean {
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return false
        val header = lines.first().split(' ')
        if (header.size != 2 || header[0] != "mt-snapshot") return false
        if (header[1].toIntOrNull() != VERSION) return false
        val navLines = mutableListOf<String>()
        val stateValues = mutableMapOf<String, MtValue>()
        for (line in lines.drop(1)) {
            val space = line.indexOf(' ')
            if (space < 0) continue
            val tag = line.substring(0, space)
            val rest = line.substring(space + 1)
            when (tag) {
                "theme" -> {
                    val parts = rest.split(' ')
                    val dark = parts.getOrNull(1) == "dark"
                    runtime.setTheme(
                        dev.rotalex.lutter.model.multitarget.MtTheme(
                            unescapeMtText(parts[0]),
                            runtime.document.theme.tokens,
                            dark,
                        ),
                    )
                }

                "viewport" -> {
                    val parts = rest.split(' ')
                    val width = parts.getOrNull(0)?.toDoubleOrNull()
                    val height = parts.getOrNull(1)?.toDoubleOrNull()
                    if (width != null && height != null) {
                        runtime.resize(MtSize(width, height))
                    }
                }

                "nav" -> {
                    navLines += unescapeMtText(rest)
                }

                "state" -> {
                    val split = rest.indexOf(' ')
                    if (split > 0) {
                        stateValues[rest.substring(0, split)] =
                            decodeValue(rest.substring(split + 1))
                    }
                }
            }
        }
        var root: MtValue = MtValue.MapValue(emptyMap())
        for ((path, value) in stateValues) {
            root = root.writePath(path, value)
        }
        runtime.state.restore(root, "snapshot")
        if (navLines.isNotEmpty()) {
            runtime.navigator.restoreStack(navLines)
        }
        return true
    }

    /**
     * Tagged encoding of one leaf value.
     */
    public fun encodeValue(value: MtValue): String =
        when (value) {
            MtValue.Null -> "null"
            is MtValue.Text -> "text:" + escapeMtText(value.value)
            is MtValue.Number -> "number:" + formatMtNumber(value.value)
            is MtValue.Bool -> "bool:" + value.value
            is MtValue.Color -> "color:" + value.argb
            is MtValue.TokenRef -> "token:" + escapeMtText(value.name)
            is MtValue.Binding -> "binding:" + escapeMtText(value.path)
            is MtValue.ListValue -> "list:" + value.items.size
            is MtValue.MapValue -> "map:" + value.entries.size
        }

    /**
     * Decodes a tagged leaf value.
     */
    public fun decodeValue(text: String): MtValue {
        val colon = text.indexOf(':')
        if (colon < 0) return MtValue.Null
        val tag = text.substring(0, colon)
        val body = text.substring(colon + 1)
        return when (tag) {
            "text" -> MtValue.Text(unescapeMtText(body))
            "number" -> MtValue.Number(body.toDoubleOrNull() ?: 0.0)
            "bool" -> MtValue.Bool(body == "true")
            "color" -> MtValue.Color(body.toLongOrNull() ?: 0L)
            "token" -> MtValue.TokenRef(unescapeMtText(body))
            "binding" -> MtValue.Binding(unescapeMtText(body))
            else -> MtValue.Null
        }
    }
}

/**
 * Incremental invalidation analysis: given changed state
 * paths and the paths a frame read, decide whether relayout,
 * repaint or nothing is needed.
 */
public enum class MtInvalidation { None, Repaint, Relayout }

/**
 * Decides invalidation level for a batch of changes.
 */
public object MtInvalidationAnalyzer {
    /**
     * Layout-affecting reads are those bound to layout props;
     *     the caller passes both read sets from expansion.
     */
    public fun analyze(
        changedPaths: Collection<String>,
        layoutReadPaths: Set<String>,
        paintReadPaths: Set<String>,
    ): MtInvalidation {
        if (changedPaths.isEmpty()) return MtInvalidation.None
        if (changedPaths.any { it.isEmpty() }) return MtInvalidation.Relayout
        val layoutHit =
            changedPaths.any { changed ->
                layoutReadPaths.any { read -> changeAffectsRead(changed, read) }
            }
        if (layoutHit) return MtInvalidation.Relayout
        val paintHit =
            changedPaths.any { changed ->
                paintReadPaths.any { read -> changeAffectsRead(changed, read) }
            }
        return if (paintHit) MtInvalidation.Repaint else MtInvalidation.None
    }
}
