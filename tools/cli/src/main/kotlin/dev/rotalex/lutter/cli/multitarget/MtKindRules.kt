@file:Suppress("ktlint:standard:max-line-length")

package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** Static description of one node kind understood by the validator. */
public data class MtKindInfo(
    /** Kind name as stored in documents. */
    val kind: String,
    /** Coarse category: layout, content, action, input, container, chrome, overlay, logic, component. */
    val category: String,
    /** Whether the kind may contain children. */
    val container: Boolean,
    /** Props that must be present. */
    val requiredProps: List<String>,
    /** Props accepted in addition to the common layout props. */
    val extraProps: List<String>,
    /** Minimum child count. */
    val minChildren: Int,
    /** Maximum child count, or -1 for unbounded. */
    val maxChildren: Int,
    /** Prop carrying the visible text, or empty. */
    val textProp: String,
    /** One line description. */
    val description: String,
) {
    /** Every prop accepted on this kind. */
    public fun allowedProps(): Set<String> = MtKindRules.commonProps + extraProps + requiredProps

    /** JSON form of this kind description. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "kind" to kind.toCliJson(),
            "category" to category.toCliJson(),
            "container" to container.toCliJson(),
            "requiredProps" to cliJsonStrings(requiredProps),
            "extraProps" to cliJsonStrings(extraProps),
            "minChildren" to minChildren.toCliJson(),
            "maxChildren" to maxChildren.toCliJson(),
            "textProp" to textProp.toCliJson(),
            "description" to description.toCliJson(),
        )
}

/**
 * Per-kind validation rules.
 *
 * Each kind has a dedicated checker so diagnostics can name the exact rule
 * that failed: required props, unknown props, child count bounds, empty
 * visible text and accessibility labels on interactive kinds.
 */
public object MtKindRules {
    /** Layout props accepted on every kind. */
    public val commonProps: Set<String> =
        setOf(
            "padding",
            "margin",
            "width",
            "height",
            "fillMaxWidth",
            "fillMaxHeight",
            "alignment",
            "background",
            "cornerRadius",
            "elevation",
            "visible",
            "contentDescription",
            "enabled",
        )

    /** Every known kind description in declaration order. */
    public val all: List<MtKindInfo> =
        listOf(
            MtKindInfo(
                kind = "Column",
                category = "layout",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "gap",
                        "arrangement",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Vertical stack of children.",
            ),
            MtKindInfo(
                kind = "Row",
                category = "layout",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "gap",
                        "arrangement",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Horizontal stack of children.",
            ),
            MtKindInfo(
                kind = "Box",
                category = "layout",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "alignment",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Overlapping stack aligned inside a box.",
            ),
            MtKindInfo(
                kind = "Text",
                category = "content",
                container = false,
                requiredProps =
                    listOf(
                        "text",
                    ),
                extraProps =
                    listOf(
                        "color",
                        "fontSize",
                        "fontWeight",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "text",
                description = "Static or bound text.",
            ),
            MtKindInfo(
                kind = "Button",
                category = "action",
                container = false,
                requiredProps =
                    listOf(
                        "label",
                    ),
                extraProps =
                    listOf(
                        "color",
                        "onClick",
                        "route",
                        "icon",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Tappable button with a label.",
            ),
            MtKindInfo(
                kind = "Image",
                category = "content",
                container = false,
                requiredProps =
                    listOf(
                        "src",
                    ),
                extraProps =
                    listOf(
                        "cornerRadius",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "",
                description = "Raster or vector image from a source.",
            ),
            MtKindInfo(
                kind = "Icon",
                category = "content",
                container = false,
                requiredProps =
                    listOf(
                        "icon",
                    ),
                extraProps =
                    listOf(
                        "color",
                        "fontSize",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "",
                description = "Named icon glyph.",
            ),
            MtKindInfo(
                kind = "TextField",
                category = "input",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "placeholder",
                        "value",
                        "onClick",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Single or multi line text input.",
            ),
            MtKindInfo(
                kind = "Switch",
                category = "input",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "checked",
                        "onClick",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Boolean switch control.",
            ),
            MtKindInfo(
                kind = "Checkbox",
                category = "input",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "checked",
                        "onClick",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Boolean checkbox control.",
            ),
            MtKindInfo(
                kind = "Slider",
                category = "input",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "value",
                        "min",
                        "max",
                        "onClick",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "",
                description = "Numeric range slider.",
            ),
            MtKindInfo(
                kind = "Card",
                category = "container",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "onClick",
                        "route",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Elevated surface grouping children.",
            ),
            MtKindInfo(
                kind = "List",
                category = "container",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "gap",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Scrollable vertical list.",
            ),
            MtKindInfo(
                kind = "ListItem",
                category = "container",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "text",
                        "icon",
                        "onClick",
                        "route",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "label",
                description = "One row inside a list.",
            ),
            MtKindInfo(
                kind = "TopBar",
                category = "chrome",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "color",
                        "background",
                    ),
                minChildren = 0,
                maxChildren = 4,
                textProp = "label",
                description = "Top application bar.",
            ),
            MtKindInfo(
                kind = "BottomBar",
                category = "chrome",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "color",
                        "background",
                    ),
                minChildren = 0,
                maxChildren = 6,
                textProp = "",
                description = "Bottom navigation bar.",
            ),
            MtKindInfo(
                kind = "Tabs",
                category = "chrome",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "value",
                        "onClick",
                    ),
                minChildren = 1,
                maxChildren = 8,
                textProp = "label",
                description = "Tab strip selecting a section.",
            ),
            MtKindInfo(
                kind = "Chip",
                category = "action",
                container = false,
                requiredProps =
                    listOf(
                        "label",
                    ),
                extraProps =
                    listOf(
                        "color",
                        "checked",
                        "onClick",
                        "icon",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Compact selectable chip.",
            ),
            MtKindInfo(
                kind = "Fab",
                category = "action",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "icon",
                        "label",
                        "onClick",
                        "route",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Floating action button.",
            ),
            MtKindInfo(
                kind = "Dialog",
                category = "overlay",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "text",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "label",
                description = "Modal dialog surface.",
            ),
            MtKindInfo(
                kind = "Spacer",
                category = "layout",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "width",
                        "height",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "",
                description = "Fixed empty space.",
            ),
            MtKindInfo(
                kind = "Divider",
                category = "content",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "color",
                        "height",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "",
                description = "Thin separating line.",
            ),
            MtKindInfo(
                kind = "Progress",
                category = "content",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "value",
                        "min",
                        "max",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "",
                description = "Progress indicator.",
            ),
            MtKindInfo(
                kind = "Avatar",
                category = "content",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "src",
                        "label",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Circular user avatar.",
            ),
            MtKindInfo(
                kind = "Badge",
                category = "content",
                container = false,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "label",
                        "text",
                        "color",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Small count or status badge.",
            ),
            MtKindInfo(
                kind = "Scaffold",
                category = "chrome",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "background",
                    ),
                minChildren = 1,
                maxChildren = -1,
                textProp = "",
                description = "Screen scaffold with named slots.",
            ),
            MtKindInfo(
                kind = "Scroll",
                category = "container",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "gap",
                        "arrangement",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Scrollable region.",
            ),
            MtKindInfo(
                kind = "Grid",
                category = "layout",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "gap",
                        "arrangement",
                    ),
                minChildren = 0,
                maxChildren = -1,
                textProp = "",
                description = "Two dimensional grid.",
            ),
            MtKindInfo(
                kind = "ComponentInstance",
                category = "component",
                container = false,
                requiredProps =
                    listOf(
                        "label",
                    ),
                extraProps =
                    listOf(
                        "value",
                    ),
                minChildren = 0,
                maxChildren = 0,
                textProp = "label",
                description = "Instance of a declared component.",
            ),
            MtKindInfo(
                kind = "Conditional",
                category = "logic",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "value",
                    ),
                minChildren = 1,
                maxChildren = 2,
                textProp = "",
                description = "Renders a branch when a condition holds.",
            ),
            MtKindInfo(
                kind = "Repeat",
                category = "logic",
                container = true,
                requiredProps = emptyList(),
                extraProps =
                    listOf(
                        "value",
                        "gap",
                    ),
                minChildren = 1,
                maxChildren = 1,
                textProp = "",
                description = "Repeats a template for each item.",
            ),
        )

    private val byKind: Map<String, MtKindInfo> = all.associateBy { it.kind }

    /** Description for a kind name, or null when unknown. */
    public fun infoOf(kind: String): MtKindInfo? = byKind[kind]

    /** True when the kind name is known. */
    public fun isKnown(kind: String): Boolean = byKind.containsKey(kind)

    /** Every known kind name. */
    public fun knownKinds(): List<String> = all.map { it.kind }

    /** Kinds in one category. */
    public fun kindsInCategory(category: String): List<MtKindInfo> = all.filter { it.category == category }

    /** Validates one node against its kind rules, appending diagnostics. */
    public fun check(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        when (node.kind) {
            "Column" -> {
                checkColumn(node, path, out)
            }

            "Row" -> {
                checkRow(node, path, out)
            }

            "Box" -> {
                checkBox(node, path, out)
            }

            "Text" -> {
                checkText(node, path, out)
            }

            "Button" -> {
                checkButton(node, path, out)
            }

            "Image" -> {
                checkImage(node, path, out)
            }

            "Icon" -> {
                checkIcon(node, path, out)
            }

            "TextField" -> {
                checkTextField(node, path, out)
            }

            "Switch" -> {
                checkSwitch(node, path, out)
            }

            "Checkbox" -> {
                checkCheckbox(node, path, out)
            }

            "Slider" -> {
                checkSlider(node, path, out)
            }

            "Card" -> {
                checkCard(node, path, out)
            }

            "List" -> {
                checkList(node, path, out)
            }

            "ListItem" -> {
                checkListItem(node, path, out)
            }

            "TopBar" -> {
                checkTopBar(node, path, out)
            }

            "BottomBar" -> {
                checkBottomBar(node, path, out)
            }

            "Tabs" -> {
                checkTabs(node, path, out)
            }

            "Chip" -> {
                checkChip(node, path, out)
            }

            "Fab" -> {
                checkFab(node, path, out)
            }

            "Dialog" -> {
                checkDialog(node, path, out)
            }

            "Spacer" -> {
                checkSpacer(node, path, out)
            }

            "Divider" -> {
                checkDivider(node, path, out)
            }

            "Progress" -> {
                checkProgress(node, path, out)
            }

            "Avatar" -> {
                checkAvatar(node, path, out)
            }

            "Badge" -> {
                checkBadge(node, path, out)
            }

            "Scaffold" -> {
                checkScaffold(node, path, out)
            }

            "Scroll" -> {
                checkScroll(node, path, out)
            }

            "Grid" -> {
                checkGrid(node, path, out)
            }

            "ComponentInstance" -> {
                checkComponentInstance(node, path, out)
            }

            "Conditional" -> {
                checkConditional(node, path, out)
            }

            "Repeat" -> {
                checkRepeat(node, path, out)
            }

            else -> {
                out +=
                    CliDiagnostic(
                        code = "MT1001",
                        severity = CliSeverity.ERROR,
                        message = "Unknown node kind '${node.kind}'",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
    }

    /** Validates a Column node: Vertical stack of children. */
    public fun checkColumn(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "arrangement",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "gap",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Column and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Column has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Row node: Horizontal stack of children. */
    public fun checkRow(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "arrangement",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "gap",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Row and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Row has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Box node: Overlapping stack aligned inside a box. */
    public fun checkBox(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Box and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Box has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Text node: Static or bound text. */
    public fun checkText(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "fontSize",
                "fontWeight",
                "height",
                "margin",
                "padding",
                "text",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Text and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.prop("text") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1003",
                    severity = CliSeverity.ERROR,
                    message = "Text requires prop 'text'",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Text cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("text")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Text has blank 'text' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Button node: Tappable button with a label. */
    public fun checkButton(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "icon",
                "label",
                "margin",
                "onClick",
                "padding",
                "route",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Button and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.prop("label") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1003",
                    severity = CliSeverity.ERROR,
                    message = "Button requires prop 'label'",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Button cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Button has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive Button has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Image node: Raster or vector image from a source. */
    public fun checkImage(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "src",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Image and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.prop("src") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1003",
                    severity = CliSeverity.ERROR,
                    message = "Image requires prop 'src'",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Image cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.textProp("contentDescription").isBlank() && node.textProp("label").isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1010",
                    severity = CliSeverity.WARNING,
                    message = "Image should carry a contentDescription",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Icon node: Named icon glyph. */
    public fun checkIcon(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "fontSize",
                "height",
                "icon",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Icon and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.prop("icon") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1003",
                    severity = CliSeverity.ERROR,
                    message = "Icon requires prop 'icon'",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Icon cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a TextField node: Single or multi line text input. */
    public fun checkTextField(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "onClick",
                "padding",
                "placeholder",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by TextField and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "TextField cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "TextField has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive TextField has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Switch node: Boolean switch control. */
    public fun checkSwitch(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "checked",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "onClick",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Switch and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Switch cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Switch has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive Switch has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Checkbox node: Boolean checkbox control. */
    public fun checkCheckbox(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "checked",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "onClick",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Checkbox and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Checkbox cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Checkbox has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive Checkbox has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Slider node: Numeric range slider. */
    public fun checkSlider(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "max",
                "min",
                "onClick",
                "padding",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Slider and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Slider cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive Slider has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val min = (node.prop("min") as? MtValue.Number)?.value
        val max = (node.prop("max") as? MtValue.Number)?.value
        val value = (node.prop("value") as? MtValue.Number)?.value
        if (min != null && max != null && min > max) {
            out +=
                CliDiagnostic(
                    code = "MT1011",
                    severity = CliSeverity.ERROR,
                    message = "Slider min $min is greater than max $max",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value != null && min != null && value < min) {
            out +=
                CliDiagnostic(
                    code = "MT1012",
                    severity = CliSeverity.ERROR,
                    message = "Slider value $value is below min $min",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value != null && max != null && value > max) {
            out +=
                CliDiagnostic(
                    code = "MT1012",
                    severity = CliSeverity.ERROR,
                    message = "Slider value $value is above max $max",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Card node: Elevated surface grouping children. */
    public fun checkCard(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "onClick",
                "padding",
                "route",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Card and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Card has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a List node: Scrollable vertical list. */
    public fun checkList(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "gap",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by List and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "List has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a ListItem node: One row inside a list. */
    public fun checkListItem(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "icon",
                "label",
                "margin",
                "onClick",
                "padding",
                "route",
                "text",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by ListItem and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "ListItem has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "ListItem has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive ListItem has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a TopBar node: Top application bar. */
    public fun checkTopBar(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by TopBar and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.size > 4) {
            out +=
                CliDiagnostic(
                    code = "MT1006",
                    severity = CliSeverity.ERROR,
                    message = "TopBar allows at most 4 children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "TopBar has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "TopBar has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a BottomBar node: Bottom navigation bar. */
    public fun checkBottomBar(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by BottomBar and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.size > 6) {
            out +=
                CliDiagnostic(
                    code = "MT1006",
                    severity = CliSeverity.ERROR,
                    message = "BottomBar allows at most 6 children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "BottomBar has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Tabs node: Tab strip selecting a section. */
    public fun checkTabs(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "onClick",
                "padding",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Tabs and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.size < 1) {
            out +=
                CliDiagnostic(
                    code = "MT1005",
                    severity = CliSeverity.ERROR,
                    message = "Tabs requires at least 1 child(ren) but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.size > 8) {
            out +=
                CliDiagnostic(
                    code = "MT1006",
                    severity = CliSeverity.ERROR,
                    message = "Tabs allows at most 8 children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Tabs has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Chip node: Compact selectable chip. */
    public fun checkChip(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "checked",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "icon",
                "label",
                "margin",
                "onClick",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Chip and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.prop("label") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1003",
                    severity = CliSeverity.ERROR,
                    message = "Chip requires prop 'label'",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Chip cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Chip has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive Chip has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Fab node: Floating action button. */
    public fun checkFab(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "icon",
                "label",
                "margin",
                "onClick",
                "padding",
                "route",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Fab and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Fab cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Fab has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val hasLabel =
            node.textProp("label").isNotBlank() ||
                node.textProp("contentDescription").isNotBlank()
        if (!hasLabel) {
            out +=
                CliDiagnostic(
                    code = "MT1009",
                    severity = CliSeverity.WARNING,
                    message = "Interactive Fab has no label or contentDescription for accessibility",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Dialog node: Modal dialog surface. */
    public fun checkDialog(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "padding",
                "text",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Dialog and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Dialog has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Dialog has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Spacer node: Fixed empty space. */
    public fun checkSpacer(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Spacer and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Spacer cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Divider node: Thin separating line. */
    public fun checkDivider(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Divider and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Divider cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Progress node: Progress indicator. */
    public fun checkProgress(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "max",
                "min",
                "padding",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Progress and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Progress cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val min = (node.prop("min") as? MtValue.Number)?.value
        val max = (node.prop("max") as? MtValue.Number)?.value
        val value = (node.prop("value") as? MtValue.Number)?.value
        if (min != null && max != null && min > max) {
            out +=
                CliDiagnostic(
                    code = "MT1011",
                    severity = CliSeverity.ERROR,
                    message = "Progress min $min is greater than max $max",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value != null && min != null && value < min) {
            out +=
                CliDiagnostic(
                    code = "MT1012",
                    severity = CliSeverity.ERROR,
                    message = "Progress value $value is below min $min",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value != null && max != null && value > max) {
            out +=
                CliDiagnostic(
                    code = "MT1012",
                    severity = CliSeverity.ERROR,
                    message = "Progress value $value is above max $max",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Avatar node: Circular user avatar. */
    public fun checkAvatar(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "padding",
                "src",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Avatar and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Avatar cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Avatar has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.textProp("contentDescription").isBlank() && node.textProp("label").isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1010",
                    severity = CliSeverity.WARNING,
                    message = "Avatar should carry a contentDescription",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Badge node: Small count or status badge. */
    public fun checkBadge(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "color",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "padding",
                "text",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Badge and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "Badge cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "Badge has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Scaffold node: Screen scaffold with named slots. */
    public fun checkScaffold(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Scaffold and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.size < 1) {
            out +=
                CliDiagnostic(
                    code = "MT1005",
                    severity = CliSeverity.ERROR,
                    message = "Scaffold requires at least 1 child(ren) but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Scroll node: Scrollable region. */
    public fun checkScroll(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "arrangement",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "gap",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Scroll and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Scroll has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Grid node: Two dimensional grid. */
    public fun checkGrid(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "arrangement",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "gap",
                "height",
                "margin",
                "padding",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Grid and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.isEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1007",
                    severity = CliSeverity.WARNING,
                    message = "Grid has no children and will render as empty space",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a ComponentInstance node: Instance of a declared component. */
    public fun checkComponentInstance(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "label",
                "margin",
                "padding",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by ComponentInstance and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.prop("label") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1003",
                    severity = CliSeverity.ERROR,
                    message = "ComponentInstance requires prop 'label'",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.isNotEmpty()) {
            out +=
                CliDiagnostic(
                    code = "MT1004",
                    severity = CliSeverity.ERROR,
                    message = "ComponentInstance cannot contain children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        val visibleText = node.prop("label")
        if (visibleText is MtValue.Text && visibleText.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1008",
                    severity = CliSeverity.WARNING,
                    message = "ComponentInstance has blank 'label' text",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.textProp("label").isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT1013",
                    severity = CliSeverity.ERROR,
                    message = "ComponentInstance label must name a declared component",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Conditional node: Renders a branch when a condition holds. */
    public fun checkConditional(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "height",
                "margin",
                "padding",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Conditional and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.size < 1) {
            out +=
                CliDiagnostic(
                    code = "MT1005",
                    severity = CliSeverity.ERROR,
                    message = "Conditional requires at least 1 child(ren) but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.size > 2) {
            out +=
                CliDiagnostic(
                    code = "MT1006",
                    severity = CliSeverity.ERROR,
                    message = "Conditional allows at most 2 children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.prop("value") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1014",
                    severity = CliSeverity.WARNING,
                    message = "Conditional without a value binding always uses its default branch",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates a Repeat node: Repeats a template for each item. */
    public fun checkRepeat(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val allowed =
            setOf(
                "alignment",
                "background",
                "contentDescription",
                "cornerRadius",
                "elevation",
                "enabled",
                "fillMaxHeight",
                "fillMaxWidth",
                "gap",
                "height",
                "margin",
                "padding",
                "value",
                "visible",
                "width",
            )
        for (prop in node.props) {
            if (prop.name !in allowed) {
                out +=
                    CliDiagnostic(
                        code = "MT1002",
                        severity = CliSeverity.WARNING,
                        message = "Prop '${prop.name}' is not used by Repeat and will be ignored by backends",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
        if (node.children.size < 1) {
            out +=
                CliDiagnostic(
                    code = "MT1005",
                    severity = CliSeverity.ERROR,
                    message = "Repeat requires at least 1 child(ren) but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.children.size > 1) {
            out +=
                CliDiagnostic(
                    code = "MT1006",
                    severity = CliSeverity.ERROR,
                    message = "Repeat allows at most 1 children but has ${node.children.size}",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (node.prop("value") == null) {
            out +=
                CliDiagnostic(
                    code = "MT1014",
                    severity = CliSeverity.WARNING,
                    message = "Repeat without a value binding always uses its default branch",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }
}
