package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtTarget

/** Severity of an editor diagnostic, ordered worst first by [rank]. */
public enum class MtSeverity(
    public val rank: Int,
    public val label: String,
) {
    ERROR(3, "Error"),
    WARNING(2, "Warning"),
    INFO(1, "Info"),
    ;

    public companion object {
        /** Parses the severity string carried by the IR diagnostic. */
        public fun parse(text: String): MtSeverity =
            when (text.lowercase()) {
                "error" -> ERROR
                "warning", "warn" -> WARNING
                else -> INFO
            }
    }
}

/** Catalog entry describing one diagnostic code and its fix hint. */
public data class MtDiagnosticInfo(
    val code: String,
    val severity: MtSeverity,
    val title: String,
    val fixHint: String,
)

/** Static catalog of diagnostic codes the editor can explain. */
public object MtDiagnosticCatalog {
    /** All known codes in numeric order. */
    public val all: List<MtDiagnosticInfo> =
        listOf(
            MtDiagnosticInfo(
                "MT001",
                MtSeverity.ERROR,
                "Unsupported node kind for target",
                "Replace with a supported kind or accept the placeholder",
            ),
            MtDiagnosticInfo(
                "MT002",
                MtSeverity.WARNING,
                "Node kind emulated from primitives",
                "Check spacing and elevation against the design",
            ),
            MtDiagnosticInfo(
                "MT003",
                MtSeverity.WARNING,
                "Property dropped on target",
                "Move the styling to a supported property",
            ),
            MtDiagnosticInfo(
                "MT004",
                MtSeverity.WARNING,
                "Property approximated on target",
                "Verify the visual result in preview",
            ),
            MtDiagnosticInfo(
                "MT005",
                MtSeverity.ERROR,
                "Missing required property",
                "Fill the property in the inspector",
            ),
            MtDiagnosticInfo("MT006", MtSeverity.ERROR, "Duplicate node id", "Rename one of the nodes"),
            MtDiagnosticInfo("MT007", MtSeverity.WARNING, "Empty container", "Add children or remove the container"),
            MtDiagnosticInfo(
                "MT008",
                MtSeverity.WARNING,
                "Text overflow risk at this width",
                "Shorten text or allow wrapping",
            ),
            MtDiagnosticInfo(
                "MT009",
                MtSeverity.INFO,
                "Fixed size may clip on small devices",
                "Prefer flexible sizing",
            ),
            MtDiagnosticInfo("MT010", MtSeverity.WARNING, "Touch target below 48 units", "Increase padding or size"),
            MtDiagnosticInfo(
                "MT011",
                MtSeverity.WARNING,
                "Contrast below WCAG AA",
                "Darken text or lighten background",
            ),
            MtDiagnosticInfo(
                "MT012",
                MtSeverity.INFO,
                "Missing content description",
                "Add a content description for accessibility",
            ),
            MtDiagnosticInfo(
                "MT013",
                MtSeverity.WARNING,
                "Image without size constraints",
                "Set width and height or an aspect ratio",
            ),
            MtDiagnosticInfo(
                "MT014",
                MtSeverity.ERROR,
                "Unknown component reference",
                "Create the component or fix the name",
            ),
            MtDiagnosticInfo("MT015", MtSeverity.ERROR, "Unknown token reference", "Define the token in the theme"),
            MtDiagnosticInfo(
                "MT016",
                MtSeverity.WARNING,
                "Hardcoded color instead of token",
                "Use a theme token for dark mode support",
            ),
            MtDiagnosticInfo(
                "MT017",
                MtSeverity.INFO,
                "Hardcoded text instead of resource",
                "Extract the text to resources for localization",
            ),
            MtDiagnosticInfo(
                "MT018",
                MtSeverity.WARNING,
                "Deep nesting hurts target performance",
                "Flatten the tree where possible",
            ),
            MtDiagnosticInfo(
                "MT019",
                MtSeverity.WARNING,
                "List without stable item identity",
                "Bind an id field for list items",
            ),
            MtDiagnosticInfo("MT020", MtSeverity.ERROR, "Binding path does not exist", "Fix the binding path"),
            MtDiagnosticInfo(
                "MT021",
                MtSeverity.WARNING,
                "Binding type mismatch",
                "Convert the value or change the property",
            ),
            MtDiagnosticInfo("MT022", MtSeverity.INFO, "Unused component parameter", "Remove the parameter or use it"),
            MtDiagnosticInfo(
                "MT023",
                MtSeverity.WARNING,
                "Required parameter without default",
                "Provide a value at every call site",
            ),
            MtDiagnosticInfo("MT024", MtSeverity.ERROR, "Route name collision", "Rename one of the routes"),
            MtDiagnosticInfo(
                "MT025",
                MtSeverity.WARNING,
                "Navigation target not found",
                "Create the destination screen",
            ),
            MtDiagnosticInfo(
                "MT026",
                MtSeverity.INFO,
                "Screen not reachable from start",
                "Link the screen or mark it as entry",
            ),
            MtDiagnosticInfo(
                "MT027",
                MtSeverity.WARNING,
                "Dialog without dismiss action",
                "Add a close or cancel action",
            ),
            MtDiagnosticInfo("MT028", MtSeverity.WARNING, "Form field without label", "Add a label or placeholder"),
            MtDiagnosticInfo("MT029", MtSeverity.INFO, "Switch without state binding", "Bind checked to state"),
            MtDiagnosticInfo("MT030", MtSeverity.WARNING, "Slider range inverted", "Swap min and max"),
            MtDiagnosticInfo(
                "MT031",
                MtSeverity.ERROR,
                "Grid column count must be positive",
                "Set columns to at least 1",
            ),
            MtDiagnosticInfo(
                "MT032",
                MtSeverity.WARNING,
                "Absolute position inside auto-layout",
                "Remove the position or use a Box",
            ),
            MtDiagnosticInfo(
                "MT033",
                MtSeverity.WARNING,
                "Fill inside scrollable parent",
                "Use a fixed or hug size instead",
            ),
            MtDiagnosticInfo(
                "MT034",
                MtSeverity.INFO,
                "Spacer with fixed size in flexible row",
                "Consider arrangement spacing",
            ),
            MtDiagnosticInfo(
                "MT035",
                MtSeverity.WARNING,
                "Elevation unsupported, shadow approximated",
                "Check the shadow in preview",
            ),
            MtDiagnosticInfo(
                "MT036",
                MtSeverity.WARNING,
                "Corner radius clipped differently",
                "Check clipping in preview",
            ),
            MtDiagnosticInfo(
                "MT037",
                MtSeverity.INFO,
                "Font weight bucketed to nearest available",
                "Choose a standard weight",
            ),
            MtDiagnosticInfo(
                "MT038",
                MtSeverity.WARNING,
                "Custom font not bundled for target",
                "Bundle the font or pick a system font",
            ),
            MtDiagnosticInfo(
                "MT039",
                MtSeverity.ERROR,
                "Resource file missing for target",
                "Add the resource to the target assets",
            ),
            MtDiagnosticInfo(
                "MT040",
                MtSeverity.WARNING,
                "Icon name unknown on target",
                "Pick an icon from the target set",
            ),
            MtDiagnosticInfo("MT041", MtSeverity.INFO, "RTL layout not verified", "Preview with RTL enabled"),
            MtDiagnosticInfo(
                "MT042",
                MtSeverity.WARNING,
                "Text scale 2x may overflow",
                "Preview with large text scale",
            ),
            MtDiagnosticInfo(
                "MT043",
                MtSeverity.WARNING,
                "Dark theme token missing",
                "Define the dark variant of the token",
            ),
            MtDiagnosticInfo("MT044", MtSeverity.ERROR, "Conditional without condition", "Set the condition binding"),
            MtDiagnosticInfo(
                "MT045",
                MtSeverity.ERROR,
                "Repeat without collection binding",
                "Bind the repeated collection",
            ),
            MtDiagnosticInfo("MT046", MtSeverity.WARNING, "Repeat item without key", "Bind a stable key per item"),
            MtDiagnosticInfo(
                "MT047",
                MtSeverity.INFO,
                "Generated handler stub needs implementation",
                "Implement the action in code",
            ),
            MtDiagnosticInfo(
                "MT048",
                MtSeverity.WARNING,
                "Accessibility order differs from visual order",
                "Reorder children or set traversal order",
            ),
            MtDiagnosticInfo(
                "MT049",
                MtSeverity.WARNING,
                "Focus order trap in dialog",
                "Ensure focus can leave the dialog",
            ),
            MtDiagnosticInfo(
                "MT050",
                MtSeverity.INFO,
                "Preview is static for this target",
                "Export to verify the real rendering",
            ),
            MtDiagnosticInfo("MT051", MtSeverity.WARNING, "Safe area overlap", "Add safe-area padding"),
            MtDiagnosticInfo(
                "MT052",
                MtSeverity.WARNING,
                "Bottom bar overlaps content",
                "Reserve bottom inset for content",
            ),
            MtDiagnosticInfo("MT053", MtSeverity.ERROR, "Theme token cycle", "Break the token reference cycle"),
            MtDiagnosticInfo(
                "MT054",
                MtSeverity.WARNING,
                "Component instance overrides unknown prop",
                "Remove the override or add the parameter",
            ),
            MtDiagnosticInfo("MT055", MtSeverity.INFO, "Loss accepted by user", "No action needed"),
            MtDiagnosticInfo(
                "MT056",
                MtSeverity.WARNING,
                "Generated file would overwrite manual edits",
                "Move manual code to a separate file",
            ),
            MtDiagnosticInfo(
                "MT057",
                MtSeverity.ERROR,
                "Schema version newer than editor",
                "Update the editor to open this document",
            ),
            MtDiagnosticInfo("MT058", MtSeverity.WARNING, "Deprecated node kind", "Migrate to the replacement kind"),
            MtDiagnosticInfo(
                "MT059",
                MtSeverity.INFO,
                "Node hidden on all targets",
                "Delete the node or make it visible",
            ),
            MtDiagnosticInfo(
                "MT060",
                MtSeverity.WARNING,
                "Margin converted to parent padding",
                "Check spacing between siblings",
            ),
        )

    private val byCode: Map<String, MtDiagnosticInfo> = all.associateBy { it.code }

    /** Catalog entry for [code], or null for backend-specific codes. */
    public fun info(code: String): MtDiagnosticInfo? = byCode[code]

    /** Title for [code], falling back to the code itself. */
    public fun title(code: String): String = byCode[code]?.title ?: code

    /** Fix hint for [code], empty when unknown. */
    public fun fixHint(code: String): String = byCode[code]?.fixHint ?: ""

    /** Codes of one severity. */
    public fun ofSeverity(severity: MtSeverity): List<MtDiagnosticInfo> = all.filter { it.severity == severity }
}

/**
 * One diagnostic as shown in the editor: the IR diagnostic plus the target
 * it came from, so the same node can carry different problems per target.
 */
public data class MtEditorDiagnostic(
    val target: MtTarget,
    val code: String,
    val severity: MtSeverity,
    val message: String,
    val nodeId: MtId? = null,
) {
    val info: MtDiagnosticInfo? get() = MtDiagnosticCatalog.info(code)
    val title: String get() = info?.title ?: message
    val fixHint: String get() = info?.fixHint ?: ""
    val isError: Boolean get() = severity == MtSeverity.ERROR

    /** Stable identity for suppression and deduplication. */
    val key: String get() = target.name + "|" + code + "|" + (nodeId?.value ?: "-")

    public fun describe(): String =
        MtTargetCatalog.shortLabel(target) + " " + severity.label + " " + code + ": " + message

    public companion object {
        /** Lifts an IR diagnostic into the editor model for [target]. */
        public fun from(
            target: MtTarget,
            diagnostic: MtDiagnostic,
        ): MtEditorDiagnostic =
            MtEditorDiagnostic(
                target = target,
                code = diagnostic.code,
                severity = MtSeverity.parse(diagnostic.severity),
                message = diagnostic.message,
                nodeId = diagnostic.nodeId,
            )
    }
}

/** Filter applied to the diagnostics panel. */
public data class MtDiagnosticFilter(
    val targets: Set<MtTarget> = emptySet(),
    val severities: Set<MtSeverity> = emptySet(),
    val query: String = "",
    val onlySelectedNode: Boolean = false,
    val showSuppressed: Boolean = false,
) {
    /** True when [diagnostic] passes every active criterion. */
    public fun matches(
        diagnostic: MtEditorDiagnostic,
        selectedNodeId: MtId?,
    ): Boolean {
        if (targets.isNotEmpty() && diagnostic.target !in targets) return false
        if (severities.isNotEmpty() && diagnostic.severity !in severities) return false
        if (onlySelectedNode && diagnostic.nodeId != selectedNodeId) return false
        val q = query.trim().lowercase()
        if (q.isNotEmpty()) {
            val haystack =
                (
                    diagnostic.code + " " + diagnostic.message + " " +
                        diagnostic.title
                ).lowercase()
            if (!haystack.contains(q)) return false
        }
        return true
    }

    val isActive: Boolean
        get() =
            targets.isNotEmpty() ||
                severities.isNotEmpty() ||
                query.isNotBlank() ||
                onlySelectedNode
}

/**
 * Aggregated diagnostics across targets (idea 41).
 *
 * Holds the latest diagnostics per target, user suppressions, and the
 * panel filter. Generation replaces one target slice at a time so a slow
 * backend never clears the others. Suppressions are keyed by
 * [MtEditorDiagnostic.key] and survive regeneration.
 */
public data class MtDiagnosticBoard(
    val byTarget: Map<MtTarget, List<MtEditorDiagnostic>> = emptyMap(),
    val suppressedKeys: Set<String> = emptySet(),
    val filter: MtDiagnosticFilter = MtDiagnosticFilter(),
    val selectedNodeId: MtId? = null,
) {
    /** Every diagnostic, worst severity first, then target, then code. */
    val all: List<MtEditorDiagnostic>
        get() =
            byTarget.values.flatten().sortedWith(
                compareByDescending<MtEditorDiagnostic> { it.severity.rank }
                    .thenBy { it.target.ordinal }
                    .thenBy { it.code }
                    .thenBy { it.nodeId?.value ?: "" },
            )

    /** Diagnostics after suppression and filter rules. */
    val visible: List<MtEditorDiagnostic>
        get() =
            all.filter { diagnostic ->
                (filter.showSuppressed || diagnostic.key !in suppressedKeys) &&
                    filter.matches(diagnostic, selectedNodeId)
            }

    val errorCount: Int get() = all.count { it.severity == MtSeverity.ERROR }
    val warningCount: Int get() = all.count { it.severity == MtSeverity.WARNING }
    val infoCount: Int get() = all.count { it.severity == MtSeverity.INFO }
    val suppressedCount: Int get() = all.count { it.key in suppressedKeys }
    val hasErrors: Boolean get() = errorCount > 0

    public fun countFor(target: MtTarget): Int = byTarget[target]?.size ?: 0

    public fun errorsFor(target: MtTarget): Int = byTarget[target]?.count { it.isError } ?: 0

    /** Worst severity present for [target], null when clean. */
    public fun worstFor(target: MtTarget): MtSeverity? = byTarget[target]?.maxByOrNull { it.severity.rank }?.severity

    /** Diagnostics attached to one node across targets. */
    public fun forNode(nodeId: MtId): List<MtEditorDiagnostic> = all.filter { it.nodeId == nodeId }

    /** Node ids carrying at least one error, for canvas badges. */
    public fun errorNodeIds(): Set<MtId> = all.filter { it.isError }.mapNotNull { it.nodeId }.toSet()

    /** Node ids carrying any visible diagnostic, for canvas badges. */
    public fun flaggedNodeIds(): Set<MtId> = visible.mapNotNull { it.nodeId }.toSet()

    /** Replaces the slice for [target] after a generation run. */
    public fun withTargetResult(
        target: MtTarget,
        diagnostics: List<MtDiagnostic>,
    ): MtDiagnosticBoard =
        copy(
            byTarget =
                byTarget + (
                    target to
                        diagnostics.map {
                            MtEditorDiagnostic.from(target, it)
                        }
                ),
        )

    /** Clears one target slice, for example when it is disabled. */
    public fun withoutTarget(target: MtTarget): MtDiagnosticBoard = copy(byTarget = byTarget - target)

    public fun suppress(diagnostic: MtEditorDiagnostic): MtDiagnosticBoard =
        copy(suppressedKeys = suppressedKeys + diagnostic.key)

    public fun unsuppress(diagnostic: MtEditorDiagnostic): MtDiagnosticBoard =
        copy(suppressedKeys = suppressedKeys - diagnostic.key)

    public fun toggleSuppressed(diagnostic: MtEditorDiagnostic): MtDiagnosticBoard =
        if (diagnostic.key in suppressedKeys) unsuppress(diagnostic) else suppress(diagnostic)

    public fun isSuppressed(diagnostic: MtEditorDiagnostic): Boolean = diagnostic.key in suppressedKeys

    public fun withFilter(newFilter: MtDiagnosticFilter): MtDiagnosticBoard = copy(filter = newFilter)

    public fun withSelectedNode(nodeId: MtId?): MtDiagnosticBoard = copy(selectedNodeId = nodeId)

    /** Visible diagnostics grouped by target for the panel sections. */
    public fun visibleByTarget(): Map<MtTarget, List<MtEditorDiagnostic>> = visible.groupBy { it.target }

    /** Visible diagnostics grouped by node for the outline badges. */
    public fun visibleByNode(): Map<MtId, List<MtEditorDiagnostic>> =
        visible.filter { it.nodeId != null }.groupBy { it.nodeId!! }

    /** One-line status for the status bar. */
    public fun statusLine(): String =
        when {
            all.isEmpty() -> {
                "No diagnostics"
            }

            hasErrors -> {
                errorCount.toString() + " errors, " +
                    warningCount.toString() + " warnings"
            }

            warningCount > 0 -> {
                warningCount.toString() + " warnings, " +
                    infoCount.toString() + " info"
            }

            else -> {
                infoCount.toString() + " info"
            }
        }

    /** True when export should be blocked: any unsuppressed error. */
    val blocksExport: Boolean
        get() = all.any { it.isError && it.key !in suppressedKeys }

    /** Targets that block export because of unsuppressed errors. */
    public fun blockingTargets(): List<MtTarget> =
        MtTarget.entries.filter { target ->
            byTarget[target]?.any { it.isError && it.key !in suppressedKeys } == true
        }
}
