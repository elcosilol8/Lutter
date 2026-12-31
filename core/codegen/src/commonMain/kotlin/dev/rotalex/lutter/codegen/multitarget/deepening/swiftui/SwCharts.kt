package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** Swift Charts generation from progress, grid and list data props. */
public object SwCharts {
    /** Chart kind names understood by the generator. */
    public val chartKinds: List<String> = listOf("bar", "line", "area", "point", "sector")

    /** Mark expression for a chart kind. */
    public fun markExpression(kind: String): String =
        when (kind) {
            "line" -> "LineMark"
            "area" -> "AreaMark"
            "point" -> "PointMark"
            "sector" -> "SectorMark"
            else -> "BarMark"
        }

    /** Data points declared as a numeric list prop. */
    public fun dataPoints(node: MtNode): List<Double> {
        val value = node.prop("data") as? MtValue.ListValue ?: return emptyList()
        return value.items.mapNotNull { (it as? MtValue.Number)?.value }
    }

    /** Chart view source for a node carrying chart props. */
    public fun chartSource(
        node: MtNode,
        indent: String,
    ): String {
        val kind = SwProps.text(node, "chartKind", "bar")
        val points = dataPoints(node)
        val title = SwProps.text(node, "title", "Chart")
        val lines = mutableListOf<String>()
        lines += indent + "Chart {"
        if (points.isEmpty()) {
            val binding = SwProps.bindingPath(node, "data")
            val source = if (binding != null) SwExpr.reference(binding) else "[]"
            lines += indent + "    ForEach(Array(" + source + ".enumerated()), id: \\.offset) { index, value in"
            lines += indent + "        " + markExpression(kind) +
                "(x: .value(\"Index\", index), y: .value(\"Value\", value))"
            lines += indent + "    }"
        } else {
            for ((index, point) in points.withIndex()) {
                lines += indent + "    " + markExpression(kind) +
                    "(x: .value(\"Index\", " + index + "), y: .value(\"Value\", " +
                    SwValues.number(point) + "))"
            }
        }
        lines += indent + "}"
        lines += indent + "    .chartXAxisLabel(\"Index\")"
        lines += indent + "    .chartYAxisLabel(\"Value\")"
        lines += indent + "    .accessibilityLabel(" + SwNames.stringLiteral(title) + ")"
        return lines.joinToString("\n")
    }

    /** Gauge view source for a progress node. */
    public fun gaugeSource(
        node: MtNode,
        indent: String,
    ): String {
        val min = SwProps.num(node, "min", 0.0)
        val max = SwProps.num(node, "max", 1.0)
        val value = SwProps.num(node, "value", min)
        val label = SwProps.text(node, "label", "Progress")
        val lines = mutableListOf<String>()
        lines += indent + "Gauge(value: " + SwValues.number(value) + ", in: " +
            SwValues.number(min) + "..." + SwValues.number(max) + ") {"
        lines += indent + "    Text(" + SwNames.stringLiteral(label) + ")"
        lines += indent + "} currentValueLabel: {"
        lines += indent + "    Text(" +
            SwNames.stringLiteral(
                ((value - min) / (max - min).coerceAtLeast(0.0001) * 100).toInt().toString() + "%",
            ) + ")"
        lines += indent + "}"
        lines += indent + ".gaugeStyle(.accessoryCircularCapacity)"
        return lines.joinToString("\n")
    }

    /** True when a node declares chart data. */
    public fun hasChart(node: MtNode): Boolean =
        SwProps.text(node, "chartKind").isNotBlank() || dataPoints(node).isNotEmpty()
}
