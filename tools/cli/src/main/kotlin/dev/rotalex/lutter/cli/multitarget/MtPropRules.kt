package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** Static description of one common prop. */
public data class MtPropInfo(
    /** Prop name as stored in documents. */
    val name: String,
    /** Expected value type: text, number, bool, color, dimension, action, route or enum. */
    val type: String,
    /** Minimum numeric value, when bounded. */
    val min: Double?,
    /** Maximum numeric value, when bounded. */
    val max: Double?,
    /** Allowed text values for enum props. */
    val choices: List<String>,
    /** One line description. */
    val description: String,
) {
    /** JSON form of this prop description. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "name" to name.toCliJson(),
            "type" to type.toCliJson(),
            "min" to min?.toCliJson(),
            "max" to max?.toCliJson(),
            "choices" to cliJsonStrings(choices),
            "description" to description.toCliJson(),
        )
}

/**
 * Per-prop value validation: type, numeric range, enum choices, identifier
 * shape for actions, route shape and color range. Token references and
 * bindings are accepted wherever a literal is, because backends resolve
 * them at generation time.
 */
public object MtPropRules {
    /** Every known prop description in declaration order. */
    public val all: List<MtPropInfo> =
        listOf(
            MtPropInfo(
                name = "text",
                type = "text",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Visible text content.",
            ),
            MtPropInfo(
                name = "label",
                type = "text",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Short label shown to the user.",
            ),
            MtPropInfo(
                name = "placeholder",
                type = "text",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Hint shown while a field is empty.",
            ),
            MtPropInfo(
                name = "color",
                type = "color",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Foreground color.",
            ),
            MtPropInfo(
                name = "background",
                type = "color",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Background color.",
            ),
            MtPropInfo(
                name = "fontSize",
                type = "number",
                min = 6.0,
                max = 120.0,
                choices = emptyList(),
                description = "Font size in scale independent units.",
            ),
            MtPropInfo(
                name = "fontWeight",
                type = "enum",
                min = null,
                max = null,
                choices = listOf("thin", "light", "normal", "medium", "semibold", "bold", "extrabold"),
                description = "Font weight name.",
            ),
            MtPropInfo(
                name = "padding",
                type = "dimension",
                min = 0.0,
                max = 512.0,
                choices = emptyList(),
                description = "Inner spacing on all sides.",
            ),
            MtPropInfo(
                name = "margin",
                type = "dimension",
                min = 0.0,
                max = 512.0,
                choices = emptyList(),
                description = "Outer spacing on all sides.",
            ),
            MtPropInfo(
                name = "gap",
                type = "dimension",
                min = 0.0,
                max = 256.0,
                choices = emptyList(),
                description = "Spacing between children.",
            ),
            MtPropInfo(
                name = "width",
                type = "dimension",
                min = 0.0,
                max = 4096.0,
                choices = emptyList(),
                description = "Explicit width.",
            ),
            MtPropInfo(
                name = "height",
                type = "dimension",
                min = 0.0,
                max = 4096.0,
                choices = emptyList(),
                description = "Explicit height.",
            ),
            MtPropInfo(
                name = "fillMaxWidth",
                type = "bool",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Stretch to the available width.",
            ),
            MtPropInfo(
                name = "fillMaxHeight",
                type = "bool",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Stretch to the available height.",
            ),
            MtPropInfo(
                name = "alignment",
                type = "enum",
                min = null,
                max = null,
                choices =
                    listOf(
                        "start",
                        "center",
                        "end",
                        "stretch",
                        "topStart",
                        "topCenter",
                        "topEnd",
                        "centerStart",
                        "centerEnd",
                        "bottomStart",
                        "bottomCenter",
                        "bottomEnd",
                    ),
                description = "Alignment inside the parent.",
            ),
            MtPropInfo(
                name = "arrangement",
                type = "enum",
                min = null,
                max = null,
                choices = listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly"),
                description = "Distribution of children.",
            ),
            MtPropInfo(
                name = "cornerRadius",
                type = "dimension",
                min = 0.0,
                max = 256.0,
                choices = emptyList(),
                description = "Corner radius.",
            ),
            MtPropInfo(
                name = "elevation",
                type = "dimension",
                min = 0.0,
                max = 64.0,
                choices = emptyList(),
                description = "Shadow elevation.",
            ),
            MtPropInfo(
                name = "enabled",
                type = "bool",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Whether the node accepts input.",
            ),
            MtPropInfo(
                name = "visible",
                type = "bool",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Whether the node is rendered.",
            ),
            MtPropInfo(
                name = "contentDescription",
                type = "text",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Accessibility description.",
            ),
            MtPropInfo(
                name = "onClick",
                type = "action",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Named action invoked on tap.",
            ),
            MtPropInfo(
                name = "route",
                type = "route",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Navigation route.",
            ),
            MtPropInfo(
                name = "src",
                type = "text",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Resource source reference.",
            ),
            MtPropInfo(
                name = "icon",
                type = "text",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Icon name.",
            ),
            MtPropInfo(
                name = "checked",
                type = "bool",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Checked state of a toggle.",
            ),
            MtPropInfo(
                name = "value",
                type = "number",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Numeric value.",
            ),
            MtPropInfo(
                name = "min",
                type = "number",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Minimum numeric value.",
            ),
            MtPropInfo(
                name = "max",
                type = "number",
                min = null,
                max = null,
                choices = emptyList(),
                description = "Maximum numeric value.",
            ),
        )

    private val byName: Map<String, MtPropInfo> = all.associateBy { it.name }

    /** Description for a prop name, or null when unknown. */
    public fun infoOf(name: String): MtPropInfo? = byName[name]

    /** True when the prop name is known. */
    public fun isKnown(name: String): Boolean = byName.containsKey(name)

    /** Every known prop name. */
    public fun knownProps(): List<String> = all.map { it.name }

    /** Validates every prop of one node, appending diagnostics. */
    public fun checkNode(
        node: MtNode,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        val seen = mutableSetOf<String>()
        for (prop in node.props) {
            if (!seen.add(prop.name)) {
                out +=
                    CliDiagnostic(
                        code = "MT2001",
                        severity = CliSeverity.ERROR,
                        message = "Duplicate prop '${prop.name}' on ${node.kind}",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            check(node, prop.name, prop.value, path, out)
        }
    }

    /** Validates one prop value on one node. */
    public fun check(
        node: MtNode,
        name: String,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        when (name) {
            "text" -> {
                checkText(node, value, path, out)
            }

            "label" -> {
                checkLabel(node, value, path, out)
            }

            "placeholder" -> {
                checkPlaceholder(node, value, path, out)
            }

            "color" -> {
                checkColor(node, value, path, out)
            }

            "background" -> {
                checkBackground(node, value, path, out)
            }

            "fontSize" -> {
                checkFontSize(node, value, path, out)
            }

            "fontWeight" -> {
                checkFontWeight(node, value, path, out)
            }

            "padding" -> {
                checkPadding(node, value, path, out)
            }

            "margin" -> {
                checkMargin(node, value, path, out)
            }

            "gap" -> {
                checkGap(node, value, path, out)
            }

            "width" -> {
                checkWidth(node, value, path, out)
            }

            "height" -> {
                checkHeight(node, value, path, out)
            }

            "fillMaxWidth" -> {
                checkFillMaxWidth(node, value, path, out)
            }

            "fillMaxHeight" -> {
                checkFillMaxHeight(node, value, path, out)
            }

            "alignment" -> {
                checkAlignment(node, value, path, out)
            }

            "arrangement" -> {
                checkArrangement(node, value, path, out)
            }

            "cornerRadius" -> {
                checkCornerRadius(node, value, path, out)
            }

            "elevation" -> {
                checkElevation(node, value, path, out)
            }

            "enabled" -> {
                checkEnabled(node, value, path, out)
            }

            "visible" -> {
                checkVisible(node, value, path, out)
            }

            "contentDescription" -> {
                checkContentDescription(node, value, path, out)
            }

            "onClick" -> {
                checkOnClick(node, value, path, out)
            }

            "route" -> {
                checkRoute(node, value, path, out)
            }

            "src" -> {
                checkSrc(node, value, path, out)
            }

            "icon" -> {
                checkIcon(node, value, path, out)
            }

            "checked" -> {
                checkChecked(node, value, path, out)
            }

            "value" -> {
                checkValue(node, value, path, out)
            }

            "min" -> {
                checkMin(node, value, path, out)
            }

            "max" -> {
                checkMax(node, value, path, out)
            }

            else -> {
                out +=
                    CliDiagnostic(
                        code = "MT2002",
                        severity = CliSeverity.WARNING,
                        message = "Unknown prop '$name' on ${node.kind}",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
        }
    }

    private fun typeError(
        node: MtNode,
        name: String,
        expected: String,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        out +=
            CliDiagnostic(
                code = "MT2003",
                severity = CliSeverity.ERROR,
                message = "Prop '$name' on ${node.kind} expects $expected but found ${valueName(value)}",
                path = path,
                nodeId = node.id.value,
            )
    }

    /** Short name of a value variant for messages. */
    public fun valueName(value: MtValue): String =
        when (value) {
            is MtValue.Text -> "text"
            is MtValue.Number -> "number"
            is MtValue.Bool -> "bool"
            is MtValue.Color -> "color"
            is MtValue.TokenRef -> "token reference"
            is MtValue.Binding -> "binding"
            is MtValue.ListValue -> "list"
            is MtValue.MapValue -> "map"
            MtValue.Null -> "null"
        }

    private fun isDeferred(value: MtValue): Boolean = value is MtValue.TokenRef || value is MtValue.Binding

    /** Validates the text prop: Visible text content. */
    public fun checkText(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'text' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "text", "text", value, path, out)
            return
        }
    }

    /** Validates the label prop: Short label shown to the user. */
    public fun checkLabel(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'label' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "label", "text", value, path, out)
            return
        }
    }

    /** Validates the placeholder prop: Hint shown while a field is empty. */
    public fun checkPlaceholder(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'placeholder' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "placeholder", "text", value, path, out)
            return
        }
    }

    /** Validates the color prop: Foreground color. */
    public fun checkColor(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'color' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Color && value !is MtValue.Text) {
            typeError(node, "color", "color", value, path, out)
            return
        }
        if (value is MtValue.Color && (value.argb < 0 || value.argb > 0xFFFFFFFFL)) {
            out +=
                CliDiagnostic(
                    code = "MT2013",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'color' color ${value.argb} is outside the ARGB range",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value is MtValue.Text && MtDocumentCodec.parseColorString(value.value) == null) {
            out +=
                CliDiagnostic(
                    code = "MT2014",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'color' color '${value.value}' is not #RRGGBB or #AARRGGBB",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the background prop: Background color. */
    public fun checkBackground(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'background' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Color && value !is MtValue.Text) {
            typeError(node, "background", "color", value, path, out)
            return
        }
        if (value is MtValue.Color && (value.argb < 0 || value.argb > 0xFFFFFFFFL)) {
            out +=
                CliDiagnostic(
                    code = "MT2013",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'background' color ${value.argb} is outside the ARGB range",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value is MtValue.Text && MtDocumentCodec.parseColorString(value.value) == null) {
            out +=
                CliDiagnostic(
                    code = "MT2014",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'background' color '${value.value}' is not #RRGGBB or #AARRGGBB",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the fontSize prop: Font size in scale independent units. */
    public fun checkFontSize(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'fontSize' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "fontSize", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'fontSize' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 6.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'fontSize' value ${value.value} is below the minimum 6.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 120.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'fontSize' value ${value.value} exceeds the maximum 120.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the fontWeight prop: Font weight name. */
    public fun checkFontWeight(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'fontWeight' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "fontWeight", "text", value, path, out)
            return
        }
        if (value.value !in setOf("thin", "light", "normal", "medium", "semibold", "bold", "extrabold")) {
            out +=
                CliDiagnostic(
                    code = "MT2005",
                    severity = CliSeverity.ERROR,
                    message =
                        "Prop 'fontWeight' value '${value.value}' is not one of thin, light, normal, " +
                            "medium, semibold, bold, extrabold",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the padding prop: Inner spacing on all sides. */
    public fun checkPadding(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'padding' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "padding", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'padding' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'padding' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 512.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'padding' value ${value.value} exceeds the maximum 512.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the margin prop: Outer spacing on all sides. */
    public fun checkMargin(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'margin' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "margin", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'margin' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'margin' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 512.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'margin' value ${value.value} exceeds the maximum 512.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the gap prop: Spacing between children. */
    public fun checkGap(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'gap' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "gap", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'gap' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'gap' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 256.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'gap' value ${value.value} exceeds the maximum 256.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the width prop: Explicit width. */
    public fun checkWidth(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'width' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "width", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'width' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'width' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 4096.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'width' value ${value.value} exceeds the maximum 4096.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the height prop: Explicit height. */
    public fun checkHeight(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'height' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "height", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'height' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'height' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 4096.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'height' value ${value.value} exceeds the maximum 4096.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the fillMaxWidth prop: Stretch to the available width. */
    public fun checkFillMaxWidth(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'fillMaxWidth' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Bool) {
            typeError(node, "fillMaxWidth", "bool", value, path, out)
        }
    }

    /** Validates the fillMaxHeight prop: Stretch to the available height. */
    public fun checkFillMaxHeight(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'fillMaxHeight' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Bool) {
            typeError(node, "fillMaxHeight", "bool", value, path, out)
        }
    }

    /** Validates the alignment prop: Alignment inside the parent. */
    public fun checkAlignment(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'alignment' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "alignment", "text", value, path, out)
            return
        }
        if (value.value !in
            setOf(
                "start",
                "center",
                "end",
                "stretch",
                "topStart",
                "topCenter",
                "topEnd",
                "centerStart",
                "centerEnd",
                "bottomStart",
                "bottomCenter",
                "bottomEnd",
            )
        ) {
            out +=
                CliDiagnostic(
                    code = "MT2005",
                    severity = CliSeverity.ERROR,
                    message =
                        "Prop 'alignment' value '${value.value}' is not one of start, center, end, " +
                            "stretch, topStart, topCenter, topEnd, centerStart, centerEnd, bottomStart, " +
                            "bottomCenter, bottomEnd",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the arrangement prop: Distribution of children. */
    public fun checkArrangement(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'arrangement' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "arrangement", "text", value, path, out)
            return
        }
        if (value.value !in setOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")) {
            out +=
                CliDiagnostic(
                    code = "MT2005",
                    severity = CliSeverity.ERROR,
                    message =
                        "Prop 'arrangement' value '${value.value}' is not one of start, center, end, " +
                            "spaceBetween, spaceAround, spaceEvenly",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the cornerRadius prop: Corner radius. */
    public fun checkCornerRadius(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'cornerRadius' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "cornerRadius", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'cornerRadius' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'cornerRadius' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 256.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'cornerRadius' value ${value.value} exceeds the maximum 256.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the elevation prop: Shadow elevation. */
    public fun checkElevation(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'elevation' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "elevation", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'elevation' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
        if (value.value < 0.0) {
            out +=
                CliDiagnostic(
                    code = "MT2011",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'elevation' value ${value.value} is below the minimum 0.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
        if (value.value > 64.0) {
            out +=
                CliDiagnostic(
                    code = "MT2012",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'elevation' value ${value.value} exceeds the maximum 64.0",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the enabled prop: Whether the node accepts input. */
    public fun checkEnabled(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'enabled' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Bool) {
            typeError(node, "enabled", "bool", value, path, out)
        }
    }

    /** Validates the visible prop: Whether the node is rendered. */
    public fun checkVisible(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'visible' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Bool) {
            typeError(node, "visible", "bool", value, path, out)
        }
    }

    /** Validates the contentDescription prop: Accessibility description. */
    public fun checkContentDescription(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'contentDescription' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "contentDescription", "text", value, path, out)
            return
        }
        if (value.value.length > 200) {
            out +=
                CliDiagnostic(
                    code = "MT2009",
                    severity = CliSeverity.WARNING,
                    message = "contentDescription is ${value.value.length} characters; keep it under 200",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the onClick prop: Named action invoked on tap. */
    public fun checkOnClick(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'onClick' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "onClick", "text", value, path, out)
            return
        }
        if (!isIdentifier(value.value)) {
            out +=
                CliDiagnostic(
                    code = "MT2006",
                    severity = CliSeverity.ERROR,
                    message = "Action name '${value.value}' must be an identifier such as onSaveTap",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the route prop: Navigation route. */
    public fun checkRoute(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'route' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "route", "text", value, path, out)
            return
        }
        if (!isRoute(value.value)) {
            out +=
                CliDiagnostic(
                    code = "MT2007",
                    severity = CliSeverity.ERROR,
                    message = "Route '${value.value}' must start with / and contain no spaces",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the src prop: Resource source reference. */
    public fun checkSrc(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'src' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "src", "text", value, path, out)
            return
        }
        if (value.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT2008",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'src' must not be blank",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the icon prop: Icon name. */
    public fun checkIcon(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'icon' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Text) {
            typeError(node, "icon", "text", value, path, out)
            return
        }
        if (value.value.isBlank()) {
            out +=
                CliDiagnostic(
                    code = "MT2008",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'icon' must not be blank",
                    path = path,
                    nodeId = node.id.value,
                )
        }
    }

    /** Validates the checked prop: Checked state of a toggle. */
    public fun checkChecked(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'checked' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Bool) {
            typeError(node, "checked", "bool", value, path, out)
        }
    }

    /** Validates the value prop: Numeric value. */
    public fun checkValue(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'value' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "value", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'value' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
    }

    /** Validates the min prop: Minimum numeric value. */
    public fun checkMin(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'min' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "min", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'min' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
    }

    /** Validates the max prop: Maximum numeric value. */
    public fun checkMax(
        node: MtNode,
        value: MtValue,
        path: String,
        out: MutableList<CliDiagnostic>,
    ) {
        if (isDeferred(value)) {
            val deferredName =
                when (value) {
                    is MtValue.TokenRef -> value.name
                    is MtValue.Binding -> value.path
                    else -> ""
                }
            if (deferredName.isBlank()) {
                out +=
                    CliDiagnostic(
                        code = "MT2004",
                        severity = CliSeverity.ERROR,
                        message = "Prop 'max' on ${node.kind} has a blank token or binding name",
                        path = path,
                        nodeId = node.id.value,
                    )
            }
            return
        }
        if (value !is MtValue.Number) {
            typeError(node, "max", "number", value, path, out)
            return
        }
        if (!value.value.isFinite()) {
            out +=
                CliDiagnostic(
                    code = "MT2010",
                    severity = CliSeverity.ERROR,
                    message = "Prop 'max' must be a finite number",
                    path = path,
                    nodeId = node.id.value,
                )
            return
        }
    }

    /** True when text is a camelCase or snake_case identifier. */
    public fun isIdentifier(text: String): Boolean {
        if (text.isEmpty()) return false
        if (!text.first().isLetter() && text.first() != '_') return false
        return text.all { it.isLetterOrDigit() || it == '_' }
    }

    /** True when text looks like an absolute navigation route. */
    public fun isRoute(text: String): Boolean {
        if (!text.startsWith("/")) return false
        if (text.any { it.isWhitespace() }) return false
        return text.length == 1 || !text.endsWith("/")
    }
}
